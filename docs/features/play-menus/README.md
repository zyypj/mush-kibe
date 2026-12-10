**English** | [Português](README.pt-BR.md)

# Play menus

The menus that start a game: a game's mode menus, its map menu and the menu of all its modes. They live in Muxe-Core, so they open the same way on every server: the main lobby, a game lobby or a game server.

## User stories

- As a player, I click the The Bridge button of the game selector on any lobby and choose the mode right there, without first going to the Duels lobby.
- As a player, I see how many people play each mode and the daily winstreak top before I join.
- As a VIP, I choose the map, keep my favourite maps and find a map by name, on any server.
- As a player, I click `Editar inventário` in a Duels menu outside the Duels lobby and arrive there with the kit editor open.

## How it works

- **Menus per game** (`play.games.<game>.menus.<id>`): each menu has a title, rows, an optional back slot and its buttons. A menu opened from another menu has `Voltar` (`play.games.<game>.back`, `{back}` is the title of the menu it goes back to); a menu opened directly has none.
- **Buttons** (`buttons.<id>`): `slot`, `item` and an `action`:
  - `play`: joins the mode (`mode`) through matchmaking, in a room of any server of the game; on a game server it joins a room of that server first.
  - `maps`: opens the map menu of the mode, for players with the game's `map-permission` (`map-vip-only` for the others, `map-none` when the mode has no arena).
  - `menu`: opens another menu of the same game (`menu`), optionally for one mode (`mode`), as the BedWars duels menu opens the mode menu.
  - `game`: sends the player to the servers of another game (`group`).
  - `soon`: answers `coming-soon`.
  - `custom`: runs an action the game registers (`id`, `value`). When the server does not have it, the player is sent to the game, and the action runs there once they arrive. Duels registers `edit-kit`, which opens the kit editor of the family in `value`.
- **Mode menus**: when a menu is opened for a mode (`mode` menu of BedWars), `{mode}` in its title and the buttons without their own `mode` use that mode.
- **Texts**: `{mode}` is the mode name, `{variant}` the mode name without the family (`2v2` in `The Bridge 2v2`), `{players}` the players in the rooms of the mode (for `menu` buttons, of every mode the menu plays; for `game` buttons, of that game's servers), and a lore line `{top}` becomes the daily winstreak top. `amount-players: true` shows the players as the item amount (1 to 64).
- **Templates** (`templates.<id>`): a button with `template` takes the template's name and lore when its item has none, and its whole item when it has no `item`.
- **Daily winstreak top** (`top`): the core reads it from each game's tables (`bedwars.player_stats`, `duels.player_stats`), with the day of `America/Sao_Paulo`, through `FindPlayTopQuery`. The key of a `play` button is `top-key` with its mode (`{mode}` for BedWars, `modo:{mode}` for Duels); other buttons set `top` (a Duels family). Tops are kept for `play.tops.refresh-seconds` (60) and reloaded when a menu opens after that. `nobody` fills the missing places; with `empty`, only the players in the top are shown, or the `empty` line when there are none. Names are coloured with the player's highest tag.
- **Map menu** (`maps`): the arenas of the mode that the game servers publish, paged in `slots`, each with its available and total rooms. With `favourite` set (BedWars), favourites come first and are saved per game in `core.favourite_maps`: right click adds or removes one, `random` joins a random favourite (`map-no-favourites` without any) and `search` filters by a name typed in the chat (accents ignored; `map-search`, `map-search-none`). Duels has neither. The map menu has `Voltar` when opened from a mode menu.
- **Challenges**: `/duel` opens the Duels menu of all modes; a mode or map chosen there challenges the player instead of joining, and `game` buttons answer `challenge-mode-unavailable`.
- **Jogar novamente**: on a game server, `Jogar novamente` opens the BedWars mode menu, and the Duels map menu when the player chooses the map again.
- **Game selector and NPCs**: a game selector button with `game` and `menu` (`menu: the_bridge`, or `menu: mode:solo` for a mode menu) opens that menu on every server; without `menu`, or with a menu the game does not have, it sends the player to the game. The NPCs of the BedWars and Duels lobbies open the same menus, and so does a main lobby NPC whose action names a menu (`duels:the_bridge`, see [NPCs](../npcs-and-holograms/README.md)).

## Commands

None.

## Permissions

| Permission | Grants |
|---|---|
| `muxe.bedwars.map-select` | Choosing the map in the BedWars menus (`play.games.bedwars.map-permission`). |
| `muxe.duels.map-select` | Choosing the map in the Duels menus (`play.games.duels.map-permission`). |

## Configuration

Core `config.yml`, with the English texts at the same paths in `lang/en.yml`.

| Key | Default | Description |
|---|---|---|
| `play.tops.refresh-seconds` | `60` | How long a daily top is kept before it is read again. |
| `play.games.<game>.map-permission` | `muxe.<game>.map-select` | Permission to choose the map. |
| `play.games.<game>.top-key` | `{mode}` | Top key of a `play` button. |
| `play.games.<game>.top` | | `lines` (`{name}`, `{value}`), `nobody` or `empty`. |
| `play.games.<game>.modes.<mode>` | | `name` and `variant` of each mode, also used by the room messages. |
| `play.games.<game>.back` | arrow | The `Voltar` item; `{back}` is the menu it goes back to. |
| `play.games.<game>.templates.<id>` | | Shared name, lore or item of buttons. |
| `play.games.<game>.menus.<id>` | BedWars `mode` and `duels`; Duels `all` and one per family | `title`, `rows`, `back-slot` and `buttons.<id>` (`slot`, `action`, `mode`, `menu`, `group`, `id`, `value`, `top`, `amount-players`, `template`, `item`). |
| `play.games.<game>.maps` | | `title` (`{mode}`, `{page}`, `{pages}`), `rows`, `slots`, `back-slot`, `map` and `favourite` (`{map}`, `{available}`, `{total}`), `random`, `search`, `previous`, `next`. |
| `messages.map-*`, `messages.coming-soon`, `messages.challenge-mode-unavailable` | Portuguese texts | Answers of the menus. |

## Packets

None of its own. The player counts and arenas come from `play.rooms`, which every game server sends to every server, and joining uses `play.join_request` (see [Minigame API](../../architecture/minigame-api/README.md)).

## Data

- `core.favourite_maps` (core migration V25): `player_id`, `game`, `arena`, `created_at`. `ToggleFavouriteMapCommand` and `FindFavouriteMapsQuery`.
- Redis key `play.arrival:<player id>` (60 s): the `custom` action waiting for the player on the game they were sent to (`Arrival`, `PlayArrivals`).
- The tops are read from the game tables, never written.

## Metrics

None.

## Integrations

- [Hotbar](../hotbar/README.md): game selector buttons with `menu`.
- [NPCs and holograms](../npcs-and-holograms/README.md): game NPCs whose action names a menu.
- [Duels](../duels/README.md) and [BedWars](../bedwars/README.md): NPCs, `/duel`, the kit editor and `Jogar novamente` open these menus.
- [Minigame API](../../architecture/minigame-api/README.md): matchmaking (`MatchConnector`, `RoomDirectory`).

## Acceptance criteria

- [x] The menus keep the layout of the old BedWars and Duels menus, in Portuguese and English (`PlaySettingsTest`, Duels `CorePlayMenusTest`).
- [x] Every Duels mode is in the core menu of its family, and the kit editor buttons open the kit of their family (`CorePlayMenusTest`).
- [x] Buttons show the mode name, variant, players and daily top; `menu` buttons count every mode of the menu and `game` buttons their servers (`PlayRendererTest`, `TopLinesTest`).
- [x] Tops are read once per refresh and per game (`PlayTopsTest`); the query uses the São Paulo day and each game's table (`PlayHandlersTest`, `PostgresPlayRepositoriesIntegrationTest`).
- [x] Favourite maps are saved per game, and the old BedWars favourites are kept (`PlayHandlersTest`, `PostgresPlayRepositoriesIntegrationTest`); favourites come first and the search ignores accents (`MapOrderTest`).
- [x] A game selector button opens the menu it names, and sends the player to the game without one (`ButtonActionsTest`, `MenuTargetTest`).
- [x] A `custom` action survives the trip to the game (`ArrivalTest`).

## Failures and recovery

- A top that fails to load is logged as a warning, and the menu shows it empty.
- A failed favourites load shows the map menu without favourites.
- When the player cannot be sent to the game of a `custom` action, they get `connect-failed`; the stored action expires after 60 s.
