**English** | [Português](README.pt-BR.md)

# Statistics

A menu with a player's statistics in every game, opened from `Meu perfil` or with `/stats`, for any player on any server.

## User stories

- As a player, I open `Ver estatísticas` in my profile and see my statistics, then go back to the profile.
- As a player, I type `/stats Steve` and see Steve's statistics, even when Steve is offline or on another server.

## How it works

- **Games menu:** `Suas estatísticas` (or `Estatísticas de <name>` for another player), 4 rows, with the ten games of the reference: HG (slot 10), Duels (11), PvP (12), Sky Wars (13), Bed Wars (14), Quick Builders (15), CTF (16), Murder (19), Build Battle (20) and Hide and Seek (21). The games Muxe does not have yet show their lines with zeros; the HG mini mode is called Minimuxe. Sky Wars says `Clique para ver mais.` and answers `messages.statistics-soon` when clicked; Duels and Bed Wars open their pages. Opened from `Meu perfil`, it has `Voltar` at slot 31 (`Para Meu perfil`); opened by `/stats` it has none.
- **Bed Wars page:** clicking Bed Wars opens `Suas estatísticas (Bed Wars)` (or `Estatísticas de <name> (Bed Wars)`), 6 rows: `Geral` at slot 4 with the level badge, XP and every counter, and Solo, Duplas, Trios, Quartetos, 1v1, 2v2, 3v3, 4v4 and Mega (beds, slots 10 to 40) with the counters of that mode. Numbers use a dot every three digits. `Voltar` at slot 49 goes back to the games menu (`Para <title of the games menu>`).
- **Duels page:** clicking Duels opens `Suas estatísticas (Duels)`, 5 rows, with the 16 Duels families (slots 10 to 29): level badge, XP, games, wins, losses, kills, deaths, winstreak and best winstreak, plus the family objective where it has one (`Pontos` in The Bridge, `Camas quebradas` in Bed Fight, Fireball Fight and Bed Rush, `Kills finais` in Block Sumô). A family with more than one mode ends with `Clique para ver mais.` and opens `Suas estatísticas (<family>)`, 3 rows, with one item per mode (the amount is the team size) and `Voltar` at slot 22. `Voltar` at slot 40 goes back to the games menu.
- **Data:** the counters are the lifetime ones (`period = total`) of `bedwars.player_stats`, the table the BedWars plugin writes. The core reads it (`FindBedWarsTotalsQuery`), so the menu works on servers without the BedWars plugin, such as the main lobby. Duels works the same way with `duels.player_stats` (`FindDuelsTotalsQuery`, family and mode rows of `period = total`). A player with no row shows zeros.
- **Level:** the Duels level of a family uses the Duels formula, also in the core (`DuelsLevels`, used by the Duels plugin), and the badge from `menus.statistics.duels.level-badges`. The Bed Wars level comes from the total XP with the BedWars formula, now in the core (`BedWarsLevels`), and the badge from `menus.statistics.bedwars.level-badges` (`LevelBadges`, also in the core and used by the BedWars plugin).

## Commands

| Command | Aliases | Description |
|---|---|---|
| `/stats [player]` | `/estatisticas` | Opens the statistics of the player, or your own. A name nobody has used answers `messages.statistics-not-found`; a player who turned `Visibilidade de estatísticas` off in the [preferences](../preferences/README.md) answers `messages.statistics-hidden`. |

## Permissions

None.

## Configuration

Core `config.yml`, with English in `lang/en.yml`:

| Key | Default | Description |
|---|---|---|
| `menus.statistics.title`, `title-other`, `rows` | `Suas estatísticas`, `Estatísticas de {name}`, `4` | Games menu titles and height. |
| `menus.statistics.back` | slot 31, arrow | `Voltar` when opened from the profile. |
| `menus.statistics.games.<id>` | the ten games | `slot`, `item` and `opens` (`nothing`, `soon`, `bedwars` or `duels`). |
| `menus.statistics.bedwars.title`, `title-other`, `rows`, `back` | `Suas estatísticas (Bed Wars)`, `Estatísticas de {name} (Bed Wars)`, `6`, slot 49 | Bed Wars page; `{parent}` in the back lore is the games menu title. |
| `menus.statistics.bedwars.general`, `lore`, `modes.<mode>` | the reference | `Geral`, the mode lines and each mode slot and bed; placeholders `{level}`, `{xp}`, `{games}`, `{beds-broken}`, `{beds-lost}`, `{kills}`, `{deaths}`, `{assists}`, `{final-kills}`, `{final-deaths}`, `{final-assists}`, `{wins}`, `{losses}`, `{winstreak}`, `{best-winstreak}`. |
| `menus.statistics.bedwars.level-badges` | the BedWars badges | Badge per level and the rainbow from level 1000; keep it equal to `levels` of the BedWars `config.yml`. |
| `menus.statistics.duels.title`, `title-other`, `rows`, `back`, `lore`, `objective`, `more` | `Suas estatísticas (Duels)`, 5 rows, slot 40 | Duels page; `lore` takes `{level}`, `{xp}`, `{games}`, `{wins}`, `{losses}`, `{kills}`, `{deaths}`, `{winstreak}`, `{best-winstreak}`; `objective` takes `{label}` and `{value}`. |
| `menus.statistics.duels.families.<family>` | the 16 families | `slot`, `name`, `item`, `objective` (the label, empty for none) and `modes.<mode>` (`slot` and `item`). |
| `menus.statistics.duels.modes-page` | `Suas estatísticas ({family})`, 3 rows, slot 22 | Mode page of a family. |
| `menus.statistics.duels.level-badges` | the Duels badges | Keep it equal to `levels` of the Duels `config.yml`. |
| `messages.statistics-soon`, `messages.statistics-not-found` | `&cEm breve.`, `&cO jogador &f{player} &cnunca entrou no servidor.` | Answers of the menu and of `/stats`. |

## Packets

None.

## Data

Reads `bedwars.player_stats` (owned by the BedWars plugin, see [BedWars](../bedwars/README.md)) and `duels.player_stats` (owned by the Duels plugin, see [Duels](../duels/README.md)); writes nothing.

## Metrics

None.

## Integrations

- [Hotbar](../hotbar/README.md): `Ver estatísticas` of `Meu perfil`.
- [BedWars](../bedwars/README.md): the counters, the level formula and the badges.
- [Duels](../duels/README.md): the counters per family and mode and the badges.
- `MuxeCore.statistics()` opens the menus from another plugin (`openHub`, `openBedWars`, `openDuels`).

## Acceptance criteria

- [x] The games menu lists the ten games in the reference slots, with `Voltar` only when opened from the profile (`StatsPagesTest`).
- [x] The Bed Wars page shows the lifetime counters with dotted thousands and the level badge (`StatsPagesTest`).
- [x] The lifetime counters are read per mode and the shorter periods are ignored (`PostgresBedWarsTotalsRepositoryIntegrationTest`).
- [x] The Duels page shows every family with its level and objective, and a family with several modes opens a page with one item per mode (`StatsPagesTest`).
- [x] The Duels lifetime counters are read per family and mode and the shorter periods are ignored (`PostgresDuelsTotalsRepositoryIntegrationTest`); the Duels level formula matches the levels menu (`DuelsLevelsTest`).
- [x] `Ver estatísticas` opens the statistics with a way back to the profile (`ProfileMenuTest`).
- [ ] Checked in game.

## Failures and recovery

If the counters cannot be read, the Bed Wars or Duels page opens with zeros and the error is logged.

## Known limitations

- Only Bed Wars and Duels have real statistics; the other games show zeros until they exist.
- The badges are configured twice, in the core and in the BedWars and Duels plugins.
