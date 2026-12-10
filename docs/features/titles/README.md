**English** | [Português](README.pt-BR.md)

# Titles and lobby cosmetics

The `Cosméticos` menu of the lobby hotbar chest and the titles: a line or an animation that floats above the player in the lobbies. Titles exist only on lobby servers (server kind `LOBBY`); games, the auth server and the AFK server never show them.

## User stories

- As a player, I open the chest of the hotbar and see the lobby collectibles.
- As an Ultra+ player, I choose a title (my ping, my time played, the year I joined, my medal or the Nyan Cat) and everyone near me in the lobby sees it above my head.
- As a player, I choose whether I see my own title.

## How it works

- **`Cosméticos` menu** (5 rows, opened by the chest of the hotbar): `Chapéus` (slot 11), `Capas` (13), `Efeitos` (15), `Gadgets` (28), `Títulos` (30), `Mensagem de entrada` (32) and `Efeitos de entrada` (34). Only `Títulos` works: its lore shows the titles owned (`1/6 (16%)`), `Um título que aparece em cima de você.`, `Selecionado: <title>` (or `Nenhuma`) and it glows while a title is chosen. The other buttons say `Em breve.`.
- **`Títulos` menu** (5 rows): one button per category with `owned/total (percent%)`, `Voltar` at slot 39 (`Para Cosméticos`) and `Ver próprio título` at slot 44 (lime dye when on, grey when off; saved as the `show-own-title` preference).
- **Category page** `Títulos: <category> (<page>/<pages>)`: up to 21 titles on slots 10 to 16, 19 to 25 and 28 to 34, with `Página anterior` (18) and `Próxima página` (26) when there are more, `Voltar` (39, `Para Títulos`) and `Ver próprio título` (44). Each title shows `Prévia:` with the player's own values, who includes it (`Incluso no ULTRA+`) and `Botão esquerdo: Selecionar`, `Selecionado.` (glowing) or `Bloqueado.`. Clicking the chosen title removes it; clicking a locked one says `messages.title-locked`.
- **`Geral` titles**, all `Incluso no ULTRA+`:

| Title | Above the player |
|---|---|
| Ping | `&ePing: &a<colour><ms>ms`, green below 80 ms, yellow below 150, gold below 300, red above |
| Clan | `&eMembro de &7...` (clans do not exist yet) |
| Tempo jogado | `&eTempo jogado: &b<hours> horas` (`hora` for one hour) |
| Desde | `&eDesde &b<year of the first login>` |
| Sua medalha | The chosen medal in bold (`&6&l℧`); nothing while the player has none |
| Nyan Cat | The animated Nyan Cat: 21 rows of 34 pixels, 4 frames, one every 4 ticks |

- **Above the head:** each line is an invisible marker armor stand sent only as packets. A one-line title has its text 2.59 blocks above the feet; the Nyan Cat starts 2.84 blocks above the feet with 0.23 between rows. The stands follow the player every tick (teleports only when the player moved, renames only when a line changed) and are sent to players in the same world within 48 blocks who can see the player (the hotbar visibility toggle hides them too), each in the viewer's language. The player sees their own title only with `Ver próprio título` on.
- **Why the Nyan Cat never splits:** name tags in 1.8 always turn to face the viewer around their own point. The recorded Nyan Cat used two columns of half rows, which only line up from the angle they were placed; seen from anywhere else the halves overlap or drift apart. Here every row holds the whole image width in one name tag on one vertical axis, so it always faces each viewer whole. Name tags are sent as packets, so the 64-character limit of the Bukkit API does not apply, and runs of the same colour share one colour code (rows have at most 72 characters).
- **Ownership:** a title's `access` (`everyone`, `vip`, `ultra`, `ultra-plus`) is granted by `muxe.cosmetic.vip`, `muxe.cosmetic.ultra`, `muxe.cosmetic.ultraplus` or `muxe.cosmetic.all`; a title granted as a cosmetic (category `lobby-title`) is owned too. Migration V24 gives `muxe.cosmetic.ultraplus` to the `ultra+` group. The choice is saved as the selected cosmetic of `lobby-title` (`nenhum` for none).
- **Time played:** every server adds the time a player spent on it to `core.player_playtime`, every 5 minutes and when the player leaves (`PlaytimeTracker`, `AddPlaytimeCommand`, `FindPlaytimeQuery`). The title shows the saved total plus the current session.

## Commands

None. The menus open from the hotbar chest.

## Permissions

| Permission | Default | Description |
|---|---|---|
| `muxe.cosmetic.ultraplus` | `ultra+` group | Owns the `Incluso no ULTRA+` titles. |
| `muxe.cosmetic.all` | false | Owns every title. |

## Configuration

Core `config.yml`, with English in `lang/en.yml`:

| Key | Default | Description |
|---|---|---|
| `titles.ping`, `ping-colors`, `ping-worst` | `{color}{ping}ms`, `80:&a`, `150:&e`, `300:&6`, `&c` | How `{ping}` is written and coloured. |
| `titles.hour`, `hours`, `no-clan`, `no-medal`, `height` | `{hours} hora`, `{hours} horas`, `&7...`, `&7...`, `2.09375` | `{played}`, the placeholders without a value and the height of one-line titles above the feet. |
| `titles.categories.<id>` | `geral` | `slot`, `item` and `titles.<id>` with `slot`, `access`, `item` and either `text` (`{ping}`, `{clan}`, `{played}`, `{year}`, `{medal}`) or `animation` (a bundled `titles/<name>.yml` with `frames`), `preview`, `height`, `spacing` and `frame-ticks`. |
| `menus.collectibles` | see the file | Title, rows, the `count`, `selected`, `none` and `click` lines and `entries.<id>` with `slot`, `item`, `description` and `opens: titles`. |
| `menus.titles` | see the file | Title, rows, `category-lore`, `back` and `own-title` (`slot`, `shown`, `hidden`, `lore`, `enable`, `disable`). |
| `menus.title-page` | see the file | Title, rows, `slots`, `previous`, `next`, `back` and `texts` (`preview-title`, `preview`, `select`, `selected`, `locked`, `access.<tier>`). |
| `messages.title-locked`, `collectibles-soon` | `&cVocê não possui este título.`, `&cEm breve.` | Answers of the menus. |

## Packets

None between servers. Above the head, only the 1.8 entity packets of the armor stands.

## Data

- `core.player_playtime` (migration V24): `player_id`, `seconds` and `updated_at`.
- The chosen title is the selected cosmetic of category `lobby-title` (`core.selected_cosmetics`).

## Metrics

None.

## Integrations

- [Hotbar](../hotbar/README.md): the chest of slot 5 opens `Cosméticos`.
- [Preferences](../preferences/README.md): `show-own-title`.
- [Ranks and tags](../ranks-and-tags/README.md): the medal of `Sua medalha`.

## Acceptance criteria

- [x] The menus follow the exports, in Portuguese and English (`TitlePagesTest`).
- [x] Each title renders its values and the Nyan Cat is 4 frames of 21 full rows (`TitleTextTest`).
- [x] The tag is one column per title, teleports only on movement, renames only changed lines and follows each viewer (`TitleTagTest`).
- [x] Time played adds up sessions without counting twice (`PlaytimeTrackerTest`, `AddPlaytimeHandlerTest`, `PostgresPlaytimeRepositoryIntegrationTest`).
- [ ] Checked in game, with several players looking at a title from different sides.

## Failures and recovery

If the titles or the account cannot be loaded, the player has no title until they join again; a failed save is logged. Time not yet saved is lost if the server crashes, at most 5 minutes.

## Known limitations

- Only the `Geral` category exists; the other categories need their exports.
- `Clan` shows `...` until clans exist.
- The other buttons of `Cosméticos` are not in yet.
