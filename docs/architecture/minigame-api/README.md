**English** | [Português](README.pt-BR.md)

# Minigame API

The layer every game is built on. The [game engine](../game-engine/README.md) gives the low-level pieces (worlds, maps, cells, arena setup, modes, the countdown). The minigame API runs the matches with them: the lifecycle, joining and leaving, teams, deaths, respawns, spectators, the scoreboard, titles, chat, matchmaking, the server wiring and the [cosmetics](#cosmetics) shared by every game. A game declares its arena, its rules and the hooks for what only it does.

Code: `minigames/api/src/main/java/br/com/muxe/minigame/api`. Module `minigames:api`, bundled inside each game's jar together with the engine.

## Building a game

A game is made of these pieces:

| Piece | What the game writes |
|---|---|
| Arena schema | The steps of `/arena`, with `ArenaSchema.builder(modes)`. |
| Arena | Its typed arena (a `MatchArena`) read from the stored draft with `ArenaView`, or `StandardArena` when the standard steps are enough. |
| `Minigame<A, S>` | The id, the `MatchRules`, how to read an arena and how to open the state of a new match. |
| `MatchState` | What happens in one match that only this game does, through hooks. Every hook has a default. |
| `GameHandlers<S>` | Optional. The events of a match being played: blocks, interactions, explosions, damage, pickups. |

```java
public final class SkyWarsGame implements Minigame<StandardArena, SkyWarsMatch> {

    public String id() {
        return "skywars";
    }

    public MatchRules rules() {
        return MatchRules.defaults("mxsw").breakingAnything();
    }

    public StandardArena arena(LoadedArena loaded) {
        return StandardArena.from(loaded);
    }

    public SkyWarsMatch open(MatchRuntime<SkyWarsMatch> runtime, StandardArena arena) {
        return new SkyWarsMatch(runtime, arena);
    }
}
```

```java
ArenaSchema schema = ArenaSchema.builder(modes)
    .waiting()
    .spectator()
    .voidHeight()
    .teamSpawn()
    .step(CHESTS)
    .fixedTeams(modesSection)
    .build();
```

The bootstrap wires the rest:

```java
MinigameBootstrap minigame = new MinigameBootstrap(plugin, core, "skywars", modes, messages, commands, config);
if (minigame.isLobby()) {
    minigame.setup(schema);
    return;
}
MatchServer<StandardArena, SkyWarsMatch> server = minigame.matches(new SkyWarsGame(), MatchSettings.from(config), MatchEvents.NONE);
server.listen(new SkyWarsHandlers());
```

## Arena schema

`ArenaSchema` is the engine's `SetupSchema`, built declaratively:

| Builder | Adds |
|---|---|
| `waiting()` | `espera` (spawn of the waiting area) and `area-espera` (the region removed when the match starts). |
| `spectator()` | `espectador`, where the dead and spectators appear. |
| `voidHeight()` | `void`, the height below which a player dies. |
| `teamSpawn()` | `spawn` for each team, also the anchor that places the other team steps. |
| `step(...)` | The game's own steps, in the order of the checklist. |
| `stepsFor(modes, ...)` | Steps only some modes have. |
| `anchor(step)` | The team step that places the other team steps (`teamSpawn()` sets `spawn`). |
| `linked(...)` | Blocks found on their own around the anchor, such as a bed. |
| `deriving(...)` | Data computed from the map on `/arena salvar` and stored in the draft (`SetupSchema.derive`). |
| `fixedTeams(...)` | The fixed teams of a mode, by hand or from `modes.<id>.fixed-teams`. Their count must match the mode. |

`ArenaView` reads the stored draft with types: `point(step)`, `point(step, team)` (failing when missing), `points(...)`, `height(step)`, `optionalHeight(step)` and `perTeam(reader)`. `StandardArena` reads the standard steps for a game that needs nothing else.

## Match lifecycle

`WAITING → STARTING → PLAYING → ENDING`, then the match closes and frees its cell. The API runs every step; the game only fills the hooks.

| When | What the API does | Hooks |
|---|---|---|
| A player joins | Resets them to survival, says `room-joined` to the room, teleports them to the waiting spawn, gives the waiting hotbar, lets them fly if they have `muxe.pregame.fly` (`Stage.waitingFlight`, undone by the reset when the match starts), the scoreboard and the knockback profile of the mode (dropped when they leave the room). | `arrived` |
| The minimum is reached | Runs the [start countdown](../game-engine/README.md#start-countdown), with the titles of `countdown.titles` and the subtitles of `countdown.subtitles` (a blank title when a second has only a subtitle; no fade in, 20 ticks on screen, 20 ticks fade out), the `countdown` sound (at the pitch of `countdown.pitches` for that second, when set) and, on the same seconds, `countdown` in the chat (`countdown-one` on the last second). | |
| The countdown ends | Draws the teams (favourite colours from `Minigame.teamPreferences`), protects everyone, spawns each player on their team spawn, removes the waiting area, says `match-started`, shows the title and subtitle of second `0`, if any, and plays `match-start`. Teams nobody joined stop respawning and are out. | `starting`, `spawned`, `started` |
| Every second | Counts the time, updates the respawn countdown (`died-title` over `respawn-subtitle`, `respawn-subtitle-one` on the last second, without fading so only the number changes, and the same line in the chat), respawns players whose time is up (`respawned` in the chat and as the subtitle), eliminates players who did not return in time, refreshes the scoreboard. | `everySecond`, `playing` |
| Every 5 ticks | Shows the health below the name, or the points of `healthPoints` when the game gives them, unless `showsHealthBelowName` says no. | `fastTick` |
| A player dies | Finds the killer (last enemy hit within 15 seconds; for a final death, whoever took the team's respawn away), credits kills and assists, says the death message, turns the player into a spectator where they died and either schedules the respawn (with the `died` sound) or eliminates them. The player is not teleported: they are thrown up at 1.5 blocks per tick and float there (`Stage.knockUp`); a player who fell into the void is put back at the height of their team spawn, keeping x and z (`Stage.raiseTo`). `respawnSeconds` gives the respawn time of each death (`timings.respawn-seconds` by default); with 0 the player is never a spectator: they are put back on their team spawn at once, with spawn protection. | `died`, `deathMessage`, `respawnSeconds` |
| A team is out | Says `team-eliminated`, unless `announcesEliminations` says no. When one team is left (or none, in a match forced with one team) the match ends. | `standingsChanged` |
| The match ends | Plays the end sounds, gives the winners and spectators their hotbar, shows the victory or defeat title, draws a celebrant for the victory cosmetic, sends the centred result with the rankings. | `ending`, `ended`, `score`, `area` |
| `timings.restart-seconds` later | Sends everyone to `lobby-group`, and closes the match 3 seconds after. A [custom room](#custom-rooms) restarts instead (`RoomControl.restartsAtEnd`). | `closed` |

### Respawn and final kills

A team either respawns or not (`MatchTeam.respawns`). `MatchRules.respawning()` makes teams start respawning; a game turns it off for a team with `stopRespawning(takenBy)`, and whoever took it away gets the final kills nobody else earned. A death while the team respawns is a death; otherwise it is a final death and eliminates the player. In BedWars, breaking the bed stops the team respawning. `MatchRuntime.respawnAt(id)` puts a living player back on their team spawn (Duels: everyone after a goal in The Bridge).

### Leaving and returning

- Leaving before the start leaves the room (`room-left`) and may cancel the countdown.
- Leaving while the team respawns keeps the seat for `timings.rejoin-seconds` and stores `match:return:<player>` so `/retornar` works. Arriving again puts the player back as a spectator who respawns after `timings.respawn-seconds` (`reconnected`).
- Leaving while the team does not respawn is a final death credited to the last hitter.
- Not returning in time eliminates the player.
- Once a match is closed, nobody leaving it counts as leaving: closing teleports the players out of the match world, and that is not a death, an elimination or the end of the match.

### Stranded players

On a match server the default world (`level-name`, usually a flat `world`) is only where players stand for an instant: on arrival, before the match takes them, and when a closed match teleports them out on their way to the lobby. A player who stays there because something went wrong is rescued by `StrandedRescue`:

- A player who leaves the match world while their match is still open is rescued at once. That happens only by mistake, for example a teleport by another plugin.
- Any player outside the match world for 5 seconds (`StrandedPlayers.GRACE`) is rescued. For example: no arena for the mode, an arena that failed to load, or a match that crashed and was closed. If the player is still there, the rescue is tried again every 15 seconds (`StrandedPlayers.RETRY`).
- A rescue removes the player from their match without any statistics (`MatchService.rescue`):
  - During the match the player is unranked (`Match.unrank`), so the end of the match records nothing for them: no game, loss, streak reset, deaths or XP.
  - Nobody is credited for their departure.
  - With the bed alive the seat is kept as when leaving, and `/retornar` still works.
- The player is told `rescued-to-lobby` (core messages) and sent to `lobby-group`.
- A player who dies for real in a match (for example with `/kill`) respawns where they died, never at the default world spawn.

### Parties

See [Party](../../features/party/README.md) for the player side.

- **Queueing.** The core owns the client side of matchmaking (`br.com.muxe.core.bukkit.play`), so every server can send a player to any game: `MuxeCore.play().connector(game)` gives the `MatchConnector` of a game, and `MinigameBootstrap.connector()` returns that same one. `MatchConnector.join` asks `PartyCheck`: a party member who is not the leader gets `party-leader-only`; a leader whose online party does not fit the largest arena of the mode (`maxPlayers`, published with each arena) gets `party-too-big`. Otherwise `Matchmaker.plan(..., seats)` only picks rooms with a free seat for the leader and every online companion (`RoomInfo.hasRoom(seats)`), and creates a room when none fits. The request carries the companions; the game server reserves a seat for each one in the same room, and the lobby sends them all there. "Play again" on a match server uses the same connector: `MatchServer.playAgainConnector()` tells it to reserve the seat locally (`joinHereWith`) when the chosen room is on this server. The room messages (`room-requesting`, `room-sending`, `room-created`, `room-unavailable`) are Muxe-Core messages.
- **Teams.** `MatchEnvironment.parties` (`PartyGroups`, from `MuxeCore.parties()`) gives the parties present when the match starts, and `Match.start` hands them to `TeamAssigner`, which keeps each party on one team while it fits. `Match.splitParties` finds the parties that still ended on more than one team: their players are `Match.unrank`ed (`Match.ranked(id)` is `false`) and the match hears `party-split`. A game leaves unranked players out of its stats.
- **Teleport.** On a match server, `MatchServer` answers `MuxeCore.parties().onGather`: `MatchService.gather` reserves seats in the leader's room while it has not started and has room, or keeps a spectator seat for 30 seconds once it started. Members already on the server are moved at once; the others arrive through the proxy. A reservation or a spectator seat wins over returning to an old match.
- **Spectators.** `MatchRuntime.watch` adds a player who is not a participant: they look like a spectator, get the spectator hotbar and the board, receive the match messages and chat with everyone in it, never get an end title and are forgotten when they leave.

### Rules

`MatchRules` holds what changes from game to game, with defaults:

| Rule | Default | Meaning |
|---|---|---|
| `respawn` | off | Teams start respawning. |
| `breakOnlyPlaced` | on | Only blocks placed during the match can be broken or exploded. Trying to break another one says `cannot-break`. Water and lava never wash away a block of the map (`LiquidFlow`), a bucket cannot be filled from the map's liquid, and a poured bucket counts as a placed block; the game decides where a bucket may be poured (`GameHandlers.emptyBucket`). |
| `hunger` | off | Hunger changes. |
| `crafting` | off | Crafting is allowed. |
| `enterBeds` | off | Beds can be used in the match world. |
| `moveArmor` | off | Armour slots can be clicked. |
| `undroppable` | nothing | Items that cannot be dropped. |
| `nameTagPrefix` | | Prefix of the scoreboard teams of the name tags (BedWars: `mxbw`). |

Always on: friendly fire is off, players not alive cannot hit, the void kills, spawn protection ends when the player hits someone, spectators cannot touch their inventory.

## Pieces

| Package | Classes | Server? |
|---|---|---|
| `match` | `Match`, `Participant`, `MatchTeam`, `MatchPhase`, `TeamStatus`, `ChatView`, `Ranking`, `MatchArena` | No |
| `combat` | `KillCredit` | No |
| `timeline` | `Timeline<E>`: events at fixed seconds and the next one for the scoreboard | No |
| `arena` | `ArenaSchema`, `ArenaView`, `StandardArena` | No |
| `runtime` | `Minigame`, `MatchState`, `MatchRules`, `MatchRuntime`, `MatchService`, `Matches`, `Playing`, `MatchEnvironment`, `RoomControl`, `Stage`, `Cells`, `Death`, `MatchEvents`, `TeamPreferences`, `KnockbackLookup` | No static server calls |
| `settings` | `MatchSettings` and its parts (`StartLength`, `CountdownStyle`, `CountdownPitches`, `BoardVariant`...), read from the game's `config.yml` | Configuration only |
| `view` | `MatchBoard` (scoreboard), `NameTagStyle`, `EndTitles`, `TitleSweep`, `TitleRuns` | |
| `spectator` | `Ghosts`, `Spectating`, `TeleporterMenu`, `SpectatorTargets`, `NetworkSpectators` | |
| `listener` | `MatchListener`, `GameHandlers` | Yes |
| `network`, `matchmaking` | `RoomPublisher`, `RoomSource`, `Reservations`, `ScheduledJoins` (the packets, `MatchConnector`, `Matchmaker`, `RoomChoice`, `RoomDirectory`, `PingWindow`, `PartyCheck` and `JoinNotices` are in the core, `br.com.muxe.core.bukkit.play`) | Yes |
| `rescue` | `StrandedPlayers` (no server), `StrandedRescue` | Partly |
| `customroom` | `CustomRoom`, `CustomRooms`, `CustomRoomControl`, `KnockbackPage`, `RoomPort`; `customroom.bukkit`: `CustomRoomServer`, `RoomMenu`, `TeamMenu`, `RoomMenuCommand` | `customroom.bukkit`; `KnockbackPage` only for configuration |
| `bukkit` | `BukkitStage`, `MatchWorldCells`, `MatchTicker` | Yes |
| `bootstrap` | `MinigameBootstrap`, `MatchServer` | Yes |
| `command` | `GlobalChatCommand` (`/g`) | Yes |
| `cosmetic` | `GameCosmetics`, `CosmeticKind`, `CosmeticDefaults`, `CosmeticCatalog`, profiles, menus, previews, auras, trails, kill messages and the scene animations | Yes |
| `lobby`, `lobby.npc`, `lobby.top` | `Spot`, `LobbyMenuItem`, `LobbyNpcs`, `LobbyNpc`, `PersonalNpc`, `NpcLines`, `TopBoards`, `TopData`, `TopSource`, `TopEntry`, `TopView`, `TopTexts`, `TopBoardSettings`, `TopSelectorSettings` | Yes |

- **`MatchRuntime`** runs one match. It never calls the server directly: everything it does to players goes through the `Stage` port (`BukkitStage` on a server, a fake in the tests), so the whole lifecycle is tested without a server.
- **`MatchService`** keeps the matches of the server: creates them on a random ready arena, picks the fullest open room, holds reservations for 30 seconds, sends arriving players back to the match they can return to, keeps the chat views and the name tags, closes idle matches after `timings.empty-room-seconds` and closes a match whose logic throws. `openRoomsOnlyWhen` limits when a mode opens new rooms: `MatchServer` gives it the schedule of the core's scheduled games, so a scheduled mode (BedWars [Mega](../../features/bedwars/README.md#mega)) opens new rooms only while its schedule is open, while private rooms open at any time. `ScheduledJoins` puts players who asked for a scheduled game into a room of its mode. Games read it through `Matches<S>` (`of(player)`, `at(location)`, `all()`, `playing(player)`).
- **`MatchListener`** handles the events every game shares and calls `GameHandlers` only for a player alive in a match being played, so a game never repeats the phase and alive checks. It also handles the waiting hotbar (`menu`, `leave`), the spectator hotbar (teleporter, random player, player in combat, play again, leave), the lobby commands warning (`left-match`), the void, hunger, drops, crafting, beds, armour slots and the match chat with `/g`.
- **`MatchEvents`** tells cosmetics about victories and final kills.
- **`NetworkSpectators`** answers the core [`/assistir`](../../features/spectate/README.md): `MatchServer` gives it to `MuxeCore.spectating()`, `MatchService.expectWatcher` keeps the viewer for the match for 30 seconds, and a game limits who may be watched with `MatchServer.spectators().allowWhen(...)`.
- **Lobby pieces** are shared by the game lobbies. `LobbyNpcs` shows the mode NPCs with their player counts (from `RoomDirectory`), the `{blink}` colour and an optional `PersonalNpc` whose lines differ per viewer; a click runs the NPC action given by the game. Each game's lobby NPCs are listed by the core's `/npc listar` (`MuxeCore.npcDirectory()`), with their action and place. `TopBoards` shows the click-to-turn top holograms with periods and a mode selector; the game gives a `TopSource` that loads a top by category, mode, period and limit, and the level badge of an XP total. A board can set `pages` (1 to 10, default 10) and its own `header`, so a `TOP 10` board never turns the page. Categories and periods are plain names (`WINS`, `WEEKLY`...), so each game keeps its own enums. `LobbyMenuItem` gives the game menu item of a lobby hotbar (slot and item from the game config), gives it back after build mode and opens the game menu on a right click.

## Custom rooms

Package `customroom`. See [Custom room](../../features/custom-room/README.md) for the player side.

- **`CustomRoom`** (no server) keeps one room: code, leader, base mode, maps, options, team choices, spectators and the party members already known. From the options it gives the effective mode (`team-size` and the enabled teams), the active teams, the renamed teams and the team choices (`JOINED`, `SPECTATOR`, `FULL`, `UNAVAILABLE`).
- **`CustomRooms`** runs them on top of `MatchService`: `create` opens a private match (`MatchService.openPrivate`: own code, chosen maps, the room's mode and teams, hidden from matchmaking) and reserves the leader and companions; `start`, `pause`, `skipEvent`, `choose`, `changeOptions` (reshapes a waiting match with `Match.reshape`, renames teams, sets the knockback from the `knockback.*` options), `changeMaps`, `changeMode`, `restart` (closes the match and opens a new one with the same code, putting everyone back) and `close`. Every second it closes the room when the leader left or lost the party, pulls new party members (`RoomPort.pull`) and sends former ones to the lobby.
- **`RoomControl`** is how a match learns it is custom: `CustomRoomControl` gives the waiting items, no party grouping, the chosen teams as preferences, the spectators, `ranked() == false` (every player is unranked) and `restartsAtEnd()`. `MatchRuntime.control()` exposes it, and `control().options()` gives a game its `RoomOptions`.
- **`Match`** gained `manual` (a 30-second countdown from `MANUAL_PLAYERS` players, never shortened), `pause()` (holds a manual countdown until a forced start), `reshape(mode, teams)`, `label()` (the code shown on the board) and team names (`teamName`, `teamLetter`), used by the board and the result.
- **`MatchState`** gained `skipEvent()` and `optionsChanged()`.
- **`KnockbackPage`** writes the `Alterar knockback` page of the schema from a profile, the same for every game.
- **Wiring.** `MatchServer.customRooms(schemaYaml)` starts `CustomRoomServer`: it publishes `custom_room.catalog`, answers `custom_room.create_request`, ticks the rooms, gives `Selecionar time` and `Menu da sala (/menu)` and registers `/menu`. The menus come from `MuxeCore.customRooms()`.

## Cosmetics

Victory effects, final kill effects, auras, projectile trails and kill messages are shared by every game (`CosmeticKind`), together with the catalog, the ownership profiles, the cosmetic menus and the lobby previews. A game adds its own on top (BedWars: bed destruction and wood types). Duels uses the kill effect, the victory effect and the projectile trails.

The victory effect of a match plays again from the start each time it ends (`SceneCosmetics.playUntilLeft`, `AnimationPlayer.playUntilLeft`), so it lasts until the players are sent out of the match: it closes once nobody of its audience is left in the world. Each new run is staged where the winner stands and looks at that moment, so the effect follows the winner around the arena. Final kills and lobby previews play once.

| Kind | Key | Ownership category | Lobby preview section |
|---|---|---|---|
| `VICTORY_EFFECT` | `victory-effect` | `<game>-vitoria` | `victory-preview` |
| `FINAL_KILL` | `final-kill` | `<game>-kill-final` | `final-kill-preview` |
| `AURA` | `aura` | `<game>-aura` | `aura-preview` |
| `PROJECTILE_TRAIL` | `projectile-trail` | `<game>-rastro` | `projectile-trail-preview` |
| `KILL_MESSAGE` | `kill-message` | `<game>-mensagem-kill` | none |

- **One catalog.** `cosmetics.yml`, inside the api jar, declares every shared cosmetic once: name, icon, stars, tag, availability, description, the prices by stars and the kill message sets (`kill-messages`). A cosmetic with its own `price` costs that instead of the price of its stars; a game sets it in its own `cosmetics.<kind>.cosmetics.<id>.price` (Duels: the 2-star victories Caveira and Chuvoso cost 350).
- **Ownership by game.** A cosmetic bought in one game is not owned in another: each game keeps its cosmetics in `<game>-<kind>`, generated from the game id. BedWars keeps `bedwars-vitoria` and the others it had; a new game gets its own categories without any setup.
- **Overrides.** A game may override the catalog in its own `config.yml`, under `cosmetics.<key>`: `prices`, any field of a cosmetic, `hidden: true` to leave one out, or a cosmetic only that game has. `kill-messages` overrides the message sets. `CosmeticDefaults` merges both.
- **One call.** `GameCosmetics.start(setup)` takes the game id and the kinds it uses, and builds the catalogs, the profiles, the effects played in the match, the auras, the trails, the kill messages and, on the game's lobby, the previews (read from the preview sections above). It gives the game the menu category of each kind (`category(kind, menus)`) and is the game's `MatchEvents`.
- **Menus.** `CosmeticMenuSettings.from(menus, baseList, keys)` reads the categories menu of the game (`categories.soon`, items that only say coming soon, is optional), and `CosmeticMenus` shows it and the lists: buying, selecting, previews and a way back to the game's own menu.
- **Trails.** `TrailTask.start(plugin, rooms, trails, seesOthers)` plays the trails in the match; `seesOthers` decides who sees the trails of other players' projectiles (the shooter always sees their own).
- **Messages.** `cosmetic-selected`, `cosmetic-bought`, `cosmetic-not-enough`, `cosmetic-already-owned`, `cosmetic-unavailable`, `cosmetic-no-preview`, `cosmetic-failed`, `preview-only-lobby`, `preview-busy`.
- **A game's own cosmetics.** Their animations can use the api helpers (`Kit`, `Body`, `Flight`, `HeadLantern`...). The stage test helpers (`RecordingStage`, `TracedStage`, `FakeTrail`) are test fixtures of the api: `testImplementation(testFixtures(projects.minigames.api))`.

## Configuration

Read by `MatchSettings.from(config)` from the game's `config.yml` (`end-titles` by `EndTitles`):

| Key | Default | Description |
|---|---|---|
| `lobby-group` | `lobby` | Where players go after the match and with the leave items. |
| `default-mode` | `solo` | Mode of a player who arrives without a reservation. |
| `timings.respawn-seconds` | `5` | Time to respawn. |
| `timings.rejoin-seconds` | `180` | How long a player who left can return. |
| `timings.restart-seconds` | `30` | Seconds between the end and sending everyone to the lobby. |
| `timings.respawn-protection-seconds` | `3` | Spawn protection at the start and after a respawn. `MatchState.respawnProtectionSeconds(standard)` can change the one after a respawn. |
| `timings.empty-room-seconds` | `60` | An empty waiting match closes after this. |
| `countdown.titles` | | Title of each second of the countdown. |
| `countdown.subtitles` | | Subtitle of each second of the countdown; `0` is shown when the match starts. |
| `countdown.pitches` | | Pitch of the `countdown` sound on each second. |
| `countdown.variants.<id>.titles`, `.subtitles`, `.pitches`, `.sound`, `.start-sound` | the standard `countdown` and `match-start` sounds | A countdown of its own, used while `MatchState.countdownVariant()` names it: its titles, subtitles and pitches replace the standard ones, and the chat uses `countdown-<id>`, `countdown-one-<id>` and `match-started-<id>` when those messages exist. An unknown id keeps the standard countdown. |
| `countdown.seconds`, `countdown.full-seconds` | `30`, `10` (no more than `seconds`) | Length of the countdown at the minimum and when the room is full. |
| `countdown.modes.<mode>.seconds`, `.full-seconds` | the two above | The same lengths for one mode (Duels: Block Sumô). |
| `scoreboard.*` | | Title and lines of each phase (`waiting`, `starting`, `playing`, `playing-eight-teams`), the team line (`team`, `team-you`, `status-online`, `status-offline`, `status-players`, `status-eliminated`) and the next event (`event`, `no-event`). Placeholders: `{code}`, `{map}`, `{players}`, `{max}`, `{seconds}`, `{mode}`, `{winstreak}`, `{kills}`, `{final-kills}`, `{teams}`, `{event}` and the game's own (`MatchState.placeholders`). The game's own are filled first, so they win over the standard ones of the same name, and a value with line breaks becomes several lines. |
| `scoreboard.variants.<id>.title`, `scoreboard.variants.<id>.playing` | | A board of its own for the playing phase, used while `MatchState.boardVariant()` names it; an unknown id keeps the standard board. |
| `hotbar.waiting.menu`, `hotbar.waiting.leave` | | Waiting hotbar items. `menu` is optional (Duels has none). |
| `hotbar.spectator.*` | | Spectator items: `teleporter`, `random-player`, `player-in-combat`, `play-again`, `leave`. Each one is optional: spectators get only the items the game configures. |
| `hotbar.teleporter.title`, `hotbar.teleporter.entry-lore` | | Teleporter menu. |
| `sounds.countdown`, `sounds.match-start`, `sounds.died`, `sounds.eliminated`, `sounds.team-eliminated`, `sounds.match-end`, `sounds.match-end-firework` | | Match sounds. |
| `end-titles.victory`, `end-titles.defeat` | `VITÓRIA`, `DERROTA` | Word, colours and sound of the end titles. |
| `knockback.default` | none | Name of the [knockback profile](../../development/core-api/README.md#knockback) of every mode. Without it the server's own knockback is kept. |
| `knockback.modes.<mode>` | | Profile of one mode, over `knockback.default`. BedWars and SkyWars use `bedwars` and `skywars`. |

Messages, under `messages`: `room-joined`, `room-left`, `countdown`, `countdown-one`, `died-title`, `respawn-subtitle`, `respawn-subtitle-one`, `respawned`, `spectator-subtitle`, `cannot-break`, `reconnected`, `team-eliminated`, `match-started`, `result` (with `{top-<ranking>}` lines and `{winners}`, the winning players in their team colour), `end-subtitle` (optional: the subtitle under `VITÓRIA`/`DERROTA`, with `{winners}`, `{team-color}` and `{team}`), `result-draw`, `result-nobody`, `result-rank-1` to `result-rank-3`, `kill` and `death` (when the game has no death messages of its own), `no-arena`, `left-match`, `spectator-no-target`, `spectator-no-combat`, `global-prefix`, `global-usage`, `health-below-name`. Muxe-Core gives `party-leader-only`, `party-too-big`, `party-split`, `room-requesting`, `room-sending`, `room-created` and `room-unavailable` to every game.

## Languages

Everything the runtime shows goes out in the language of the player who reads it. See [Language](../../features/language/README.md).

- **Where the language comes from:**
  - `Stage.language(UUID)` gives the reader's language. `BukkitStage` reads `MuxeCore.languages()`, and `FakeStage` has a `languages` map that defaults to Portuguese.
  - `MatchServer` calls `MatchRuntime.refreshLanguage(id)` when a player switches: the hotbar is given again and the boards are redrawn.
- **Settings:**
  - `MatchEnvironment` holds `Localized<MatchSettings>`, built with `texts.map(MatchSettings::from)` from the game's `LocalizedConfig`.
  - `settings(Language)` and `runtime.settings(UUID)` give the reader's settings.
  - `modeName(GameMode)` and `runtime.modeName()` give the mode name as a `Text`.
- **Broadcasts:**
  - `runtime.broadcast(Text)`, `announce(key, placeholders...)`, `announceLines(key, ...)` and `announceCentered(key, ...)` (lines with `<center>` are centred in the chat) render once per reader. `announceLines` sends nothing when every line of the message is blank.
  - `runtime.message(UUID, key, ...)` sends one message in the reader's language.
  - `broadcast(String)` is only for text that is already plain.
  - Team names come from `match.teamText(color)`, a custom room name or `TeamColor.label()`. Event names are the `Text` label of `Timeline.Entry`.
- **Hooks a game overrides:**
  - `deathText(death, victim, killer)` and `skipEventText()` return a `Text`.
  - `placeholders(viewer, language)` gives the board values in the reader's language.
  - `boardVariant()` names the `scoreboard.variants` entry to show while playing (Duels: the family id).
  - `countdownVariant()` names the `countdown.variants` entry for the start countdown (Duels: the family id).
  - `respawnProtectionSeconds(standard)` changes the protection after a respawn, `announcesEliminations()` silences `team-eliminated` and `showsHealthBelowName()` hides the health below the names (Duels uses the three in Pearl Fight).
  - `healthPoints(player)` replaces the number below the name (Duels: the points of Block Fight and the lives of Block Sumô).
  - The countdown variant also picks the texts of the respawn when they exist: `died-title-<variant>` (with `{seconds}`), `respawn-subtitle-<variant>`, `respawn-subtitle-one-<variant>` and `respawned-<variant>`. A blank one is not sent to the chat.
  - `Match.lastLife(player)` stops one player from respawning while the rest of the team still does.
- **Cosmetics:**
  - `cosmetics.yml` has its English in `lang/cosmetics-en.yml`. This is not `lang/en.yml` because the api is shaded into each game's jar, where that path belongs to the game.
  - `KillAnnouncer` takes `Localized<MessageSets>` and returns `killText`, `deathText` and `bedText` as a `Text`. Each line is rendered in the killer's chosen set and the reader's language.
- **Knockback page of a custom room:**
  - `KnockbackPage.write(pages, profile, texts, 30, "options")` reads its title, entries and values from `custom-room.knockback` in the game's config.
  - `KnockbackPage.translate(...)` writes the English under the schema's `lang.en` section.
  - Without the section, the Portuguese defaults are used.
- **What stays Portuguese:** the arena setup, which only staff sees.

## Packets

Every game shares three packets of the core (`PlayPackets`), each carrying the game id:

| Packet | Delivery | What it carries |
|---|---|---|
| `play.rooms` | volatile, 10 s | Every 2 s, from each game server to every server: the game, the rooms (code, mode, arena, open, players, max, average ping of the players or unknown) and the ready arenas with the most players of their mode. Version 3 (the game and the arena size were added). |
| `play.join_request` | 5 s | From any server to a game server: the game and a seat in a mode, arena or room, plus one for each party companion. Version 3 (the game was added). A game server only answers requests of its own game. |
| `play.join_reply` | 5 s | Whether the seat was reserved, the room code and whether the room was created. |

**Ping range.** `MatchServer` measures the ping of each player (`MatchService.measurePingsWith`) so every room carries the average ping of its players. A game can give `MatchConnector.matchPingsWith` a `PingWindow` (the player ping and a range) per player: the matchmaker then skips rooms with players whose average ping is outside the range, and asks for a new room when none fits. Empty rooms and rooms with unknown ping always fit.

## How BedWars uses it

| BedWars class | On the API |
|---|---|
| `BedWarsGame` | The `Minigame`: respawning rules, the tools that cannot be dropped, `mxbw` name tags, favourite colours. |
| `BedWarsSchema` | The `ArenaSchema` with the generators, beds, shops, upgrades and the extra islands of `4s`. |
| `BedWarsArena` | The `MatchArena`, read with `ArenaView`. |
| `Room` | Wraps the `Match` with the beds (a broken bed stops the team respawning), team upgrades, tool tiers and mission counters, outcomes and the map area. |
| `BedWarsMatch` | The `MatchState`: forges, NPCs, island chests, ender chests, traps and heal pool, the timeline events, missions, levels, stats and the kill messages. |
| `BedWarsHandlers` | The `GameHandlers`: beds, foliage, TNT, fireballs, the slingshot, bedbugs, chest deposits and forge pickups. |
| `CosmeticFeatures` | `GameCosmetics` with the five shared kinds, plus the bed destruction (`BedBreakCosmetics`, its animations and preview), the wood types and the BedWars menu (`BedWarsMenu`: missions, quick buy, hotbar, preferences, cosmetics). |

## Tests

- `MatchTest`, `ChatViewTest`, `TeamStatusTest`, `KillCreditTest`, `TimelineTest`, `RankingTest`: the match rules.
- `MatchRuntimeLanguageTest`: joins, broadcasts, countdown, death titles and messages, boards and the result in each reader's language, and the redraw when a player switches.
- `MatchRuntimeTest`: the whole lifecycle with a fake `Stage` (joining, countdown, start, the countdown subtitles, pitches and variants, deaths in place and in the void, respawns (also with no wait and with `respawnAt`), final kills, breaking blocks, leaving, returning, timeouts, the end and closing, leaving a closed match, rescues without statistics).
- `CustomRoomsTest`, `KnockbackPageTest`, `CustomRoomServerTest`: private rooms, the 30-second countdown, pause and immediate start (`MatchRuntime.startNow`), team choices and spectators, reshaping and renaming, the restart after the end, closing when the leader leaves, the party sync and the groups the catalog is published to.
- `MatchKnockbackTest`: the knockback profile of the mode given on joining, dropped on leaving and changed for the whole room.
- `MatchServiceTest`: arriving, reservations, returning, chat, staff commands, idle matches, switching modes, rescues, the average ping of each room and spectators from another server.
- `StrandedPlayersTest`: the 5-second grace and the 15-second retry of stranded players.
- `CosmeticDefaultsTest`, `CosmeticMenuSettingsTest`, `CosmeticCatalogTest`, `TrailViewersTest`, `LifetimeTallyTest` and the tests of every scene animation, aura and trail: the cosmetics.
- `PartyMatchTest`: party seats, teams, the split warning, gathering and spectators.
- `ScheduledJoinsTest`: which rooms keep a scheduled game joinable.
- `LobbyNpcsListingTest`, `NpcLinesTest`, `TopViewTest`: the lobby NPCs, their lines and listing, and the top boards.
- `MatchBoardTest`, `StartLengthTest`, `WaitingHotbarTest`, `SpectatorHotbarTest`: board variants, the countdown length and the optional hotbar items.
- `ArenaSchemaTest`, `ReservationsTest`, `TitleSweepTest`, `TitleRunsTest`, `EndTitlesTest`, `NameTagStyleTest`, `LiquidFlowTest`, `SpectatorTargetsTest`, `BukkitStageTest`.
- The tests of the matchmaking client are in the core, under `br.com.muxe.core.bukkit.play`: `MatchmakerTest`, `PartyCheckTest`, `JoinNoticesTest`, `JoinMessagesTest`, `JoinRoomRequestTest` and `RoomsPacketTest`.
