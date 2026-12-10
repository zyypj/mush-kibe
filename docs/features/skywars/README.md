**English** | [Português](README.pt-BR.md)

# SkyWars

SkyWars for the Muxe network. Lives in `minigames:skywars` (`Muxe-SkyWars`) and runs on servers of the `skywars` group.

## User stories

- As a player, I want to fight other players on floating islands until only my team survives.

## How it works

The plugin is still only a skeleton (`SkyWarsPlugin` and `SkyWarsBootstrap`). It loads its game modes from configuration and creates the [minigame API](../../architecture/minigame-api/README.md) bootstrap, which creates the [game engine](../../architecture/game-engine/README.md) for SkyWars and registers its metrics. It stops there: it has no arena schema, so `/arena` is not registered and no arena can be set up, and it never starts the match server, so it opens no rooms, publishes no rooms (`play.rooms`) and plays no match. Gameplay (islands, chests, kits, kills, victory) is not implemented yet.

## Commands

None yet.

## Permissions

None yet.

## Configuration

`plugins/Muxe-SkyWars/config.yml`:

| Key | Default | Description |
|---|---|---|
| `knockback.default` | `skywars` | [Knockback profile](../../development/core-api/README.md#knockback) of the matches, the same values as BedWars for now. |
| `modes.<id>.display-name` | `SkyWars Solo`, `SkyWars Duplas` | Name shown to players. |
| `modes.<id>.min-players` | `2` (solo), `4` (duo) | Players needed to start the countdown. |
| `modes.<id>.max-players` | `12` (solo), `24` (duo) | Players per match. |
| `modes.<id>.team-size` | `1` (solo), `2` (duo) | Players per team. |

The English mode names (`SkyWars Solo`, `SkyWars Doubles`) are in `lang/en.yml`.

## Packets

None yet.

## Data

None yet.

## Metrics

`muxe_matches_active{game="skywars"}` and `muxe_arenas_available{game="skywars"}`. Both stay at `0` while no match server reports to the engine.

## Integrations

- [Lobby](../lobby/README.md): `/jogar skywars`.
- [Hotbar](../hotbar/README.md): the `SKY WARS` item of the game selector sends players to the `skywars` group.
- [Custom room](../custom-room/README.md): `Sky Wars` is listed in `Selecionar modo` and does nothing.
- [Game engine](../../architecture/game-engine/README.md).
- [Minigame API](../../architecture/minigame-api/README.md): how the gameplay will be built.

## Acceptance criteria

- [x] Modes are loaded from configuration (engine tests).
- [ ] Gameplay criteria will be written with the gameplay stories.

## Failures and recovery

The plugin depends on Muxe-Core (`depend`), so the server does not enable it without Muxe-Core. If the bootstrap fails, the plugin logs `Muxe-SkyWars failed to start` and disables itself.

## Known limitations

Gameplay is not implemented: no arena setup, no rooms and no matches, so a player sent to a `skywars` server has nothing to play. Mode policies (reconnection, leaving before start, shutdown and crash compensation) will be documented here when they are.
