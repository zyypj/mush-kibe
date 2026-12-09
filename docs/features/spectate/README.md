**English** | [Português](README.pt-BR.md)

# Spectate

`/assistir <player>` (alias `/spec`) lets any player watch the match of another player, from any server of the network.

## User stories

- As a player, I want to watch a friend's match from the lobby, so that I can follow it without joining a queue.
- As a player, I want to turn spectators off, so that nobody watches my matches.
- As a staff member, I want to watch any match, so that I can check reports.

## How it works

- The command asks the proxy where the player is (`player.locate_request`). If the player is offline, it answers `spectate-offline`.
- If the player is on another server, it asks that server (`spectate.request`). The server answers with one of three results:
  - `ACCEPTED`: the player is playing a match there.
  - `NOT_PLAYING`: the player is not in a match, or is only watching one.
  - `DISABLED`: the game does not allow spectators for that player.
- On `ACCEPTED`, the server marks the viewer for that match for 30 seconds and the viewer is sent there (`spectate-sending`). When the viewer arrives, they watch the match with the spectator hotbar.
- If the player is on the same server, the viewer leaves any match they were in and starts watching at once.
- Watching yourself answers `spectate-self`. A failed request or connection answers `spectate-failed`.
- Each game decides who may be watched (`NetworkSpectators.allowWhen`). In Duels, a player who turned off the `Espectadores` preference cannot be watched. Staff with `muxe.spectate.bypass` ignore that rule.
- On a server without a game, every player counts as `NOT_PLAYING`.

## Commands

| Command | Description | Permission |
|---|---|---|
| `/assistir <jogador>`, `/spec <jogador>` | Watches the match of a player anywhere on the network. | None |

## Permissions

| Permission | Grants |
|---|---|
| `muxe.spectate.bypass` | Watches players who turned spectators off (default op). |

## Configuration

| Key | Default | Description |
|---|---|---|
| `messages.spectate-self`, `spectate-offline`, `spectate-not-playing`, `spectate-disabled`, `spectate-sending`, `spectate-failed` | Portuguese texts in the core `config.yml` | Answers of the command; `{player}` is the watched player. |

## Packets

| Id | Target | Policy | Purpose |
|---|---|---|---|
| `spectate.request` | the server of the watched player | standard, 5 s | Viewer id, watched player name and whether the viewer bypasses the preference. |
| `spectate.reply` | the requesting server | standard, 5 s | `ACCEPTED`, `NOT_PLAYING` or `DISABLED`. |

## Data

None. The viewer is marked in memory on the match server for 30 seconds.

## Metrics

None.

## Integrations

- Core: `SpectateService` (`MuxeCore.spectating()`), `SpectateCommand` and the `Spectatable` port.
- [Minigame API](../../architecture/minigame-api/README.md): `MatchServer` gives the core its `NetworkSpectators` and `MatchService.expectWatcher` keeps the viewer for the match.
- [Duels](../duels/README.md): the `Espectadores` preference.

## Acceptance criteria

- [x] A spectator from another server arrives watching the player's match (`MatchServiceTest`).
- [x] A player outside a match, or who turned spectators off, cannot be watched except by staff (`MatchServiceTest`).
- [x] The command routes to this server, another server or the offline answer (`SpectateRouteTest`).
- [x] The packets survive the wire and every server knows them (`SpectatePacketsTest`).

## Failures and recovery

If the proxy or the server does not answer in time, the viewer gets `spectate-failed` and nothing changes. If the viewer does not arrive in 30 seconds, the mark expires and they join the server normally.

## Known limitations

- The watched player's name must be exact; the lookup is by the proxy.
