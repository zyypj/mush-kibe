**English** | [Português](README.pt-BR.md)

# Duels

Duels for the Muxe network. Lives in `minigames:duels` (`Muxe-Duels`). The same plugin runs the Duels lobby (servers of the `duels-lobby` group, `lobby-group`) and the matches (servers of the `duels` group). Matches are built on the [Minigame API](../../architecture/minigame-api/README.md).

## User stories

- As a player, I want to pick a Duels mode from an NPC or a menu and be sent to a match of that mode.
- As a player, I want each mode to play its own way, with its own kit and knockback.
- As a player, I want to see my level, wins and winstreak in the two families where I am strongest.
- As a player, I want to see the best players of each mode on the lobby tops.
- As a VIP player, I want to choose the map of my match.
- As a staff member, I want to place the lobby parkour and cash register without editing the map.

## How it works

### Families and modes

A family groups the variants of one game. Stats, levels and tops are kept per family; daily and total stats are also kept per mode.

| Family | Style | Modes |
|---|---|---|
| The Bridge | `bridge`: score 5 goals, cages for 5 s | 1v1, 2v2, 3v3, 4v4, 1v1v1v1 |
| Sumô | `sumo`: no damage, fall off to lose | 1v1 |
| Boxing | `boxing`: no damage, 100 hits win, Speed II (`SPEED:1`) | 1v1 |
| Sky Wars | `sky-wars`: islands with chests (`sky-wars-loot`), the map can be broken | 1v1, 2v2 |
| UHC | build, no natural regeneration, golden heads | 1v1, 2v2, 4v4, Build |
| Classic | standard | 1v1, 2v2 |
| Bed Fight | `beds`: break the enemy bed, respawn in 3 s | 1v1, 2v2 |
| Fireball Fight | `beds` with fireballs | 1v1, 2v2 |
| Bed Rush | `beds` | 1v1 |
| Block Sumô | `lives`: 5 lives shown as hearts, no damage, endless wool, gold block, bonus and special items | Solo (2 to 8 players, everyone for themselves) |
| Pearl Fight | `lives`: 3 lives shown as hearts, no damage, pearls, wool that comes back | 1v1 |
| Block Fight | `points`: 50 points of health, one per hit and ten per fall, build | 1v1, 2v2 |
| No Debuff | standard | 1v1, 2v2 |
| Gladiator | build, soups | 1v1, 2v2, HG, HG 2v2 |
| Combo | hit delay of 3 ticks | 1v1 |
| Gapple | standard | 1v1 |
| Lava | soups | 1v1 |

- Every family has its own time limit (`families.<id>.time-limit-seconds`). When it runs out (`time-over`), the team ahead wins in The Bridge (goals), Boxing (hits) and the `lives` families (lives left); a tie, or any other family, ends in a draw.
- Every mode names a knockback profile of the core in `knockback.modes.<mode>` (all the modes of a family share one), falling back to `knockback.default`.
- Kits live under `kits`. A mode uses the kit of its family unless it names one (`modes.<id>.kit`: the Gladiator HG modes use `gladiator_hg`). Sumô and Sky Wars have none (Sky Wars items come from the chests); Boxing is a diamond sword; Lava is soups only.
- Rules of the other families: in Sumô touching water kills; Boxing announces `hits-target` at the start; in the `lives` families the last death eliminates, and each one before it says `lives-left` (or `last-life`), except where the lives are the hearts (`lives-as-health`: Pearl Fight and Block Sumô); in the `beds` families breaking the enemy bed announces `bed-destroyed` and that team stops respawning, while one's own bed says `own-bed`. A soup (Gladiator, Lava) heals 3.5 hearts and leaves a bowl; a golden head (UHC, a player head) gives Regeneration II for 5 s and Absorption for 2 minutes; a fire charge (`fireballs`: Fireball Fight and Block Sumô) launches a fireball, and TNT lights up when placed where `tnt` is on (Block Sumô). Thrown eggs never hatch. Where building is on, only blocks placed in the match can be broken (`cannot-break`), except in Sky Wars (`break-map`); explosions spare beds and cages.
- Arenas are set up with `/arena` on a Duels lobby: waiting spawn and area, spectator spot, void height, an optional maximum build height (`limite`: a block above it says `build-limit`) and a spawn per team, plus a `jaula` per team in The Bridge modes and a `cama` per team in the bed modes. A world folder with an `arena.yml` inside is published when the lobby starts, without entering the game (see [Game engine](../../architecture/game-engine/README.md)).
- Sopa and HG Simulator are played on other servers and show as coming soon for now.
- Every duel starts 5 seconds after the room fills (`countdown.seconds`), and Block Sumô, which can start with two of its eight players, waits 30 seconds for the others (`countdown.modes.block_sumo`): `5...` to `1...` in green in the chat and as the subtitle, a pling that rises in pitch each second, then `VAI!` with the level-up sound.
- Deaths say `<victim> morreu para <killer>.` (or `<victim> morreu.`), the end says `<winner> venceu.` in the chat and plays the level-up sound, and `VITÓRIA`/`DERROTA` sweep with `<winner> venceu!` below. Players go back to the lobby 5 seconds after the end.
- Sumô has a board of its own (`scoreboard.variants.sumo`): the room code (with `(C)` in custom rooms), `Tempo` (time played), each player still standing in their team colour with their ping (`scoreboard.objectives.fighter`), `Winstreak` (the reader's in Sumô) and the site. The Bridge, Pearl Fight, Block Fight and Block Sumô have their own too (below); the other families keep the standard Duels board.
- **Pearl Fight** (`families.pearl_fight`, recorded on the reference): push the other player into the void three times.
  - The hearts are the lives (`lives-as-health: true`): three lives are three hearts, and each fall leaves one empty. Nothing else changes them: hits, falls (`fall-damage: false`) and the pearl's own landing hurt nobody, and there is no regeneration. The normal 10 hearts come back when the player is out, leaves or the match ends. The health below the name is hidden.
  - The kit is leather armour in the team colour, a Knockback I stick, 8 ender pearls, 16 wool in the team colour and shears; the armour and the shears are unbreakable.
  - A placed block cracks little by little and disappears after 10 seconds (`block-return-ticks: 200`), going back to the inventory of who placed it with the pickup sound (`sounds.block-back`). A block broken before that drops nothing and still comes back when its 10 seconds end. After a respawn the kit is new, so the blocks placed before it disappear without coming back.
  - A fall brings the player back after 3 seconds (`respawn-seconds`) with a new kit and 3 seconds of protection (`respawn-protection-seconds`). Their pearls still in the air are removed.
  - The chat says `<victim> foi jogado no void por <killer>.`, or `<victim> caiu no void.` with no killer, and the last life adds `KILL FINAL!` (`kill-pearl_fight`, `death-pearl_fight`, `final-kill-pearl_fight`, `final-death-pearl_fight`). `TIME ELIMINADO` is not said (`announce-eliminations: false`).
  - The board (`scoreboard.variants.pearl_fight`, `PEARL FIGHT`): the room code, each player in their team colour with a heart per life, red while they have it and grey once lost (`scoreboard.objectives.life-hearts`, red team first), `Winstreak` and the site.
- **Block Fight** (`families.block_fight`, recorded on the reference): wear the other player down to zero points, with hits and falls into the void.
  - Each player has 50 points (`points: 50`). A hit takes 1 whatever the weapon (`points-per-hit`) and a fall into the void takes 10 (`points-per-fall`). Falls on the ground hurt nobody (`fall-damage: false`) and nothing gives points back. The health bar shows the share of points left, and the number below the name is the points.
  - The action bar says `Sua vida: 50❤` every second and at each change (`points-left`); a fall adds what it took, `Sua vida: 18❤ (-10)` (`points-lost`).
  - While there are points left, a fall brings the player back after 3 seconds, with only the number in the title (`died-title-block_fight`), a fresh kit and 3 seconds of protection, which ends early if they attack. At zero the player is out, by a fall or by a hit; in 2v2 the teammate plays on.
  - Placed blocks stay until someone breaks them, and drop. Blocks of the map cannot be broken.
  - The kit is a leather helmet and chestplate in the team colour and iron leggings and boots, all with Protection IV; a wooden sword with Sharpness I, two stacks of team wool, 16 ladders, 12 end stone, a wooden pickaxe and axe with Efficiency I and shears. Armour and tools are unbreakable.
  - The chat uses the void messages of Pearl Fight under its own keys (`kill-block_fight`, `death-block_fight`, `final-kill-block_fight`, `final-death-block_fight`), and `struck-out-block_fight` when a hit takes the last point. `TIME ELIMINADO` is not said.
  - The board (`scoreboard.variants.block_fight`, `BLOCK FIGHT`): the room code, `Modo`, `Tempo` (time played), `Vida` with each player's points (`scoreboard.objectives.points-left`, red team first), `Winstreak` and the site. If the 10 minutes run out, the team with more points wins.
- **Block Sumô** (`families.block_sumo`, recorded on the reference): up to eight players, each alone on an island, push each other into the void five times or hold the gold block in the middle.
  - The hearts are the lives (`lives-as-health: true`), without empty hearts for the lost ones (`hide-lost-lives: true`), and the number below the name is the lives (`lives-below-name: true`). Nothing takes health: hits, falls, explosions and projectiles only push. A fall brings the player back after 3 seconds with a new kit and 3 seconds of protection, with only the number in the title; the items gained are lost.
  - The kit is unbreakable shears, a stack of wool that never ends and a leather chestplate, leggings and boots in the team colour, unbreakable. Nothing can be dropped (`cannot-drop`).
  - Half a second after being placed, a wool block takes a random colour (`block-arena.recolor-ticks`). Above the level of the gold block it cracks and disappears after 5 seconds (`fade-ticks: 100`); at that level or below, as in a bridge, it stays. Every second the wool under each player changes colour.
  - The gold block is found in the map: the one nearest to the middle of the spawns. Nothing can be placed above it. Whoever stands on it alone sees `OURO: 29,9s` going down (`gold-held`), with a ring of dust in their team colour; at zero they win the match (`gold-seconds: 30`). Leaving starts it over, and with someone else on the gold the time stops. An arena without a gold block has no gold win and no special items, and the server logs it.
  - Bonus item: `Item bônus` on the board counts down from 30 (`bonus-item-seconds`) and then each living player gets a random one of `arena-items.bonus` (fireball, TNT, a Knockback I sword that lasts two hits, 4 eggs or 8 snowballs).
  - Special item: every 60 seconds (`special-item-seconds`), announced at 15, 10 and 5 to 1 seconds, one of `arena-items.special` appears above the gold for whoever takes it first. The **Jackhammer** breaks the placed blocks in a 5x5x5 area around the one it punches, three times. **Bloqueio** closes the 5x5x5 area around the player for 10 seconds (`zone-ticks: 200`): the blocks placed there disappear within 1 second, and new ones within 2.
  - Fireballs and TNT break only placed blocks and push everyone near, the owner included.
  - The chat uses the void messages of Pearl Fight under its own keys (`kill-block_sumo`, `death-block_sumo`, `final-kill-block_sumo`, `final-death-block_sumo`) and the start warns that teaming is forbidden (`match-started-block_sumo`). `TIME ELIMINADO` is not said.
  - The board (`scoreboard.variants.block_sumo`, `BLOCK SUMÔ`): the room code, `Tempo restante` (out of 15 minutes), `Item bônus`, the lives of each player still in (`scoreboard.objectives.lives-left`) and the site. If the time runs out, whoever has more lives wins.
- **The Bridge** (`families.the_bridge`, recorded on the reference): it starts with a countdown of its own (`countdown.variants.the_bridge`): `O jogo inicia em <n> segundo(s)!` in the chat with the number in red as the title and a click each second, then a pling, without `VAI!`.
  - Every round starts in closed cages: `<scorer> marcou` as the title (blank on the first round) over `Cabines abrem em <n>s...` for 5 seconds, with a click (and fireworks after a goal); the cages open with the orb sound.
  - A goal sends a centred box to everyone: `<player> (<health>❤) marcou! (<n>º Ponto)` and the score (`families.the_bridge.score-order`: red, blue, green, yellow, in bold). Everyone goes back to the cages with a fresh kit. The fifth goal adds `<TEAM> GANHOU!` to the box and as the title, then the match ends.
  - The board (`scoreboard.variants.the_bridge`, `THE BRIDGE`): the room code, `Tempo restante` (out of 15 minutes), one line of dots per team (`scoreboard.objectives.goal-dots`: `[V] ⬤⬤⬤⬤⬤`, filled in the team colour per goal), `Kills`, `Pontos` (the reader's goals), `Modo` (`1v1` to `4v4`, `1v1v1v1`) and the site.
  - The kit has a stained glass helmet in the team colour (`armor-slot: helmet`), unbreakable tools (the pickaxe with Efficiency II) and leather armour, showing their enchantments and `Unbreakable` (`hide-flags: false`) as recorded. A shot arrow comes back after 70 ticks (`arrow-regen-ticks`): the XP bar empties and the level counts the seconds left, then the chicken plop plays.
  - No fall damage (`fall-damage: false`) and no natural regeneration (`natural-regen: false`). A golden apple heals to full at once and gives no Regeneration (`instant-golden-apple: true`).
  - Goals are found in the map: every group of end portal blocks is the goal of the team whose spawn is nearest, from the portal down to 3 blocks below it. A player scores when their feet enter the other team's goal; falling into their own goal does nothing, so they fall to the void as usual. Each goal gets a hologram 3.3 blocks above its centre, written for the reader: `Seu Objetivo` / `Defenda!` over their own goal, `Objetivo <team>` / `Pule para marcar!` over the others (`goal-hologram-own`, `goal-hologram-enemy`, `goal-hologram-watch` for spectators).
  - Nobody can place a block within 5 blocks of a goal (`goal-protection-radius`) or 3 blocks of a spawn (`spawn-protection-radius`), counted on every axis around the goal or the spawn block; such a block says `cannot-place`. Other modes have no such radius (0).
  - Arena setup: each team has an optional `jaula` region, marked with `[Pos 1]` and `[Pos 2]` like the waiting area (it goes to the team with the nearest spawn). The blocks inside the `jaula` are kept from the map, hidden while the room waits, put back when a round starts and removed when the cages open, and nobody can build there. A team without a `jaula` gets a small glass cage in its colour around the spawn.

### Levels

- Each family has its own level. Going from level `n` to `n + 1` takes `500 * ((n + 1) / 10 + 1)` XP (integer division): 500 XP per level up to level 9, 1000 up to 19, and so on.
- XP comes from `xp-rewards`: 5 per game played, 30 per win, 3 per kill, 10 per goal and 10 per bed.
- At the end of a match, in this order, as recorded on The Bridge: the XP earned (`xp-win`, `+<xp> XP (Vitória)`, for the winners; `xp` for the others), the level bar of the family (`level-progress`: the badge, 50 `|` filled in green by the progress, the next badge and `(<into>/<needed>)`) and `level-up` when the level went up, the result (`<winners> venceu.`), the last goal box on The Bridge, and the [missions](../missions/README.md) summary (`missions.summary`, with a blank line under the top border, bold headers and each mission on hover).
- The badge follows `levels.badges`, and from level 1000 the rainbow badge (`levels.rainbow`).

### Lobby

- **Scoreboard** (`lobby.scoreboard`): `DUELS`, the challenge hint `/duel <nome>`, then for the two families (`shown-families`) with the most XP (ties: more wins, then `default-families` first, then the order of `families`) the family name with its level badge, `Vitórias` and `Winstreak`, the player count and `muxe.com.br`. A player with fewer than two families played gets The Bridge and Bed Fight (`default-families`). Stats reload every 30 s.
- **Chat**: lobby messages start with the level badge of the family chosen in the player's settings, or of the family with the most XP. A new player shows level 0.
- **NPCs** (`lobby.npcs`): The Bridge, Sumô, Boxing, Sky Wars, UHC, Classic, Bed Fight, Fireball Fight, Bed Rush, Block Sumô, Pearl Fight, Block Fight and Gladiator (No Debuff, Combo, Gapple and Lava have none), plus `TODOS OS MODOS`, `MISSÕES`, and Sopa and HG Simulator, which do nothing on click (`action: nenhuma`). They have the captured skins and the players of the modes in `players`; Classic, Block Sumô and Block Fight also show a blinking `NOVO!` (`{blink}`, colours `lobby.blink-colors`). A click opens that family's menu; `TODOS OS MODOS` opens the menu of all modes.
- **Statistics NPC** (`lobby.stats-npc`): beside `MISSÕES`, at 46.5 62 30.5. Each player sees it as themselves (their own skin), with `SUAS ESTATÍSTICAS` / `Clique para ver!` above it. A click opens the core page `Suas estatísticas (Duels)` without `Voltar`, as it is opened directly.
- **Family menu** (core `play.games.duels.menus.<family>`, see [Play menus](../play-menus/README.md)): one button per mode, with the number of players in the lore, the top 3 daily winstreak of that mode and `Clique para entrar.`. A click joins the mode. Under each mode, the map button lets a player with `muxe.duels.map-select` choose the arena (paged map menu); others get `map-vip-only`. The anvil opens the kit editor (`custom` action `edit-kit`); outside the Duels lobby it sends the player there and opens the editor on arrival. The menu has `Voltar` only when opened from the menu of all modes. It opens on every server.
- **All modes** (core `play.games.duels.menus.all`): one item per family, with the number of players as the item amount (1 to 64). Most open the family menu (Sky Wars too, labelled `Modo separado.`); Bed Wars sends the player to the `bedwars` group; Sopa and HG Simulator say coming soon.
- **Game selector**: a button of the core game selector with `game: duels` and a family in `menu` (The Bridge has `menu: the_bridge`) opens that family's menu, without `Voltar`, on every server.
- **Duels menu**: the emerald `Menu do Duels` in hotbar slot 3 (`lobby.menu-item`) opens `lobby.duels-menu` with Missões, Cosméticos, Níveis (with the player's three strongest families), Editar inventários and Preferências.
- **Cosmetics**: Cosméticos in the Duels menu opens `Cosméticos do Duels` (`cosmetics.menus`, back to the Duels menu) with Efeito de Kill, Efeito de Vitória and Rastros de Projétil. They come from the shared Minigame API catalog, under the categories `duels-kill-final`, `duels-vitoria` and `duels-rastro`, so they are bought and selected apart from BedWars. The kill effect plays on the victim of a kill that eliminates them, the victory effect on the winner when the match ends, and the trail follows every projectile a player throws or shoots. Right click previews it in the lobby, in the worlds named by `victory-preview`, `final-kill-preview` and `projectile-trail-preview`; while those worlds are missing the preview is off and a warning is logged. The victory effect plays again from the start, around the winner wherever they stand and facing where they look, until the players are sent out of the match.
- **Duels-only cosmetics**: the effects below are in the shared catalog, but the BedWars config hides them (`hidden: true` under `cosmetics.<kind>.cosmetics`), so only Duels lists them. Duels adds `Explosão` in `cosmetics.final-kill` and sets two victory prices in `cosmetics.victory-effect`.
  - Kill effects: `Explosão` (`explosao`, free for everyone, a red firework and three lit TNT thrown from the victim), `Bigorna` (an anvil falls on a skeleton standing in for the victim), `Celestial` (a golden sword falls and sticks into the ground in a ring of flames), `Caveira` (a cackling skull rises facing the killer, circled by wither skulls, lunges and shatters into bones) and `Chuvoso` (a rain cloud pours over the victim with a rumble of thunder).
  - Victory effects: `Bigorna` (anvils rain over the whole map and dig craters, never within 3 blocks of the winner), `Celestial` (golden swords fall around the winner), `Caveira` (night falls and skeletons climb out of the ground around the winner, some exploding) and `Chuvoso` (rain and lightning around the winner). `Caveira` and `Chuvoso` cost 350 credits in Duels.
  - Projectile trail: `Passarinhos` (event, `Carnaval 2024`).
- **Levels** (`lobby.levels-menu`): every family, strongest first, with its badge and a 12-piece progress bar (`[▮▮▮▮▮▮▮▮▮▮▮▮] (1132/1500)`). A click makes that family the one shown in the chat (`chat-family-selected`); the family in use glows and says `Selecionado como padrão.`. `Resgatar XP` shows the XP stored from missions and opens `lobby.redeem-menu`, where a click on a family moves all of it into that family (`xp-redeemed`, or `xp-redeem-empty` with nothing stored). `Lista de Níveis` shows every badge.
- **Preferences** (`lobby.preferences-menu`): Espectadores, Jogar novamente rápido and Rastros de Projétil switch on and off; Intervalo de ping cycles Desligado, ±50, ±100, ±150 and ±200 ms. Each option has its item and a lime or grey dye under it, and a click on either changes it with a UI click sound (`change-sound`). The ping dye takes the colour of the selected range (lime ±50, green ±100, yellow ±150, red ±200, grey off), set in `ping.dyes`. Intervalo de ping only joins rooms whose players have an average ping within the range of the player ping (otherwise a new room is opened). With Jogar novamente rápido off, `Jogar novamente` opens the map menu of the mode for players with `muxe.duels.map-select` when it has more than one map; otherwise it joins the next match at once.
- **Kit editor** (`lobby.kit-editor`): `Editar inventários` lists the kits that have items; a click opens `Editar: <kit>`, a 6-row chest with the kit inventory above the glass row and the hotbar under it. Items move only inside those slots: clicks on the player's own inventory, shift clicks, number keys and drops are blocked, and an item left on the cursor is cleared when the menu closes. `Salvar inventário` saves the arrangement and goes back (`kit-saved`; `kit-invalid` when an item is missing or held on the cursor), `Redefinir inventário` goes back to the default and saves it (`kit-reset`), and `Voltar` goes back to the menu that opened it. The anvil of a family menu opens the kit of that family, or of its first mode with a kit. Equal items (several stacks of cocoa) are interchangeable. Matches already deliver each kit in the saved arrangement. The list also has `HG Simulator` (slot 21, `kits.hg_simulator`): the mode runs on another server, but its kit is edited here and saved with the other Duels kits. Sopa has no kit to edit.
- **Missions** (`missions`): the [missions](../missions/README.md) of the core, opened from `Missões` in the Duels menu (with `Voltar`) or from the missions NPC (without it). The catalog is written as templates: each template in `missions.templates.daily` or `.weekly` has a goal, a target (and `targets.<family>` overrides), XP, credits and the families it applies to, and becomes one mission per family (`the_bridge-bingo`), with `{mode}` and `{target}` filled in the name and description. Daily missions give 200 XP and weekly ones 800 XP and 15 credits to the family; the general missions (`Imparável!`, 5 wins in a row in one mode, and `Fanático`, 25 minutes in Duels) give 500 XP for any mode and 15 credits, and that XP is stored for `Resgatar XP`. The credit path is `Complecionista` (every weekly mission, 15 credits). Every family has at least 3 daily and 3 weekly missions of its own to draw from, 5 weekly with the general ones.
- Goals per family: `WINS`, `KILLS` (10 per day, 30 in modes with respawn), `DAMAGE` (damage dealt, capped at the victim's health), `GOALS`, `BEDS`, `BLOCKS` (blocks placed), `ARROWS` (arrows shot), `HITS` (Boxing) and `MINUTES`; general goals `ANY:MINUTES` and `ANY:WIN_STREAK`, which uses the win streak of the family. Matches report the totals every 5 seconds and at the end; draws and players who are not ranked count nothing.
- **Mode filter**: `Filtrar modos` (`missions.filter`, slot 36) shows the chosen modes, or `Todos`, and opens `Missões: Filtrar modos`, where a click adds or removes a family (the chosen ones glow). Daily and weekly missions are drawn only from the chosen families, plus the general missions; with nothing chosen every family counts. The choice is saved with the preferences (`mission_modes`).
- Sky Wars is left out of the levels, redeem and missions menus, as in the reference.
- **Tops** (`lobby.tops`): `VITÓRIAS`, `NÍVEL` (top 100, 10 pages) and `WINSTREAK` (top 10, one page) of the selected family, with Semanal, Mensal and Total (Total first on the level top). They work like the [BedWars tops](../bedwars/README.md): a click on the names turns the page, a click on the bottom changes the period. The `SELECIONAR MODO` stand cycles through `lobby.tops.mode-order`, starting at The Bridge.
- **Challenges** (`/duel <nome>`, alias `/duelo`): the challenger picks the mode in the menu of all modes (and the map, with `muxe.duels.map-select`). Bed Wars answers `challenge-mode-unavailable`, and Sopa and HG Simulator `coming-soon`. The target must be online (`duel-offline`), someone else (`duel-self`) and on a Duels lobby (`duel-not-in-lobby`). The target gets `duel-received` and a clickable `/duel aceitar <nome>` line, and the challenger gets `duel-sent`. A challenge lasts 60 seconds and is dropped when the target leaves. Accepting it creates a private room for the challenger and the target on the least busy Duels server that has the mode: it is a [custom room](../custom-room/README.md), unranked, that starts once both arrive. Both players are then sent there; with no server for the mode, or when the room is refused, the target gets `duel-unavailable`.
- **Custom rooms** (`custom-room`): the Duels room schema, used by the custom rooms of Ultra+ parties and by `/duel`. Its `Opções` page has `Tamanho do time` (from 1 up to the players of the mode, starting at the mode's team size) and `Knockback`, which opens `Alterar knockback` (texts in `custom-room.knockback`) with the fourteen values starting at the knockback profile of the mode.
- **Parkour and cash register**: Muxe-Core features. `minigames/duels/placements/import.yml` holds the captured parkour (start, 15 checkpoints, end) and the `duels` cash register; copy it to `plugins/Muxe-Core/import.yml` on one Duels lobby and run `/npc importar`.

## Commands

| Command | Description | Permission |
|---|---|---|
| `/duels entrar <modo>` | On a match server: moves the player to a room of that mode, while waiting (`unknown-mode` lists the modes). | |
| `/duel <jogador>`, `/duelo <jogador>` | On a Duels lobby: challenges a player of a Duels lobby to a private duel. | |
| `/duel aceitar <jogador>` | On a Duels lobby: accepts the challenge of that player. | |
| `/duels iniciar` | On a match server: starts the waiting room you are in without waiting for the minimum. | `muxe.duels.admin` |
| `/duels finalizar` | On a match server: ends the match you are in; the team left standing wins. | `muxe.duels.admin` |
| `/arena ...` | On a Duels lobby: creates and sets up arenas (Minigame API). | `muxe.minigame.setup` |

## Permissions

| Permission | Default | Description |
|---|---|---|
| `muxe.duels.admin` | op | `/duels iniciar` and `/duels finalizar`. |
| `muxe.minigame.setup` | op | `/arena`. |
| `muxe.duels.map-select` | op | Choose the map of a Duels match in the family menu. |
| `muxe.cosmetic.*` | see `plugin.yml` | Duels cosmetics. |

## Configuration

| Key | Default | Description |
|---|---|---|
| `lobby-group` | `duels-lobby` | Group whose servers run the lobby instead of matches. |
| `default-mode` | `the_bridge` | Mode of the room a player gets on reaching a match server with no room chosen. |
| `modes.<id>` | the modes above | `display-name`, `family`, `min-players`, `max-players`, `team-size`, `fixed-teams`, `kit` (default: the family). |
| `families.<id>` | the families above | `name`, `style` and the rules: `damage`, `build`, `break-map`, `natural-regen`, `fall-damage`, `instant-golden-apple`, `soups`, `golden-heads`, `fireballs`, `tnt`, `hit-delay-ticks`, `arrow-regen-ticks`, `goals`, `hits`, `lives`, `lives-as-health`, `hide-lost-lives`, `lives-below-name`, `points`, `points-per-hit`, `points-per-fall`, `block-return-ticks` (0: placed blocks stay), `announce-eliminations`, `respawn-protection-seconds` (default: `timings`), `respawn-seconds`, `time-limit-seconds`, `cage-seconds`, `goal-protection-radius`, `spawn-protection-radius`, `score-order`, `effects` (`TYPE:amplifier`), and `block-arena` (`fade-ticks`, `recolor-ticks`, `zone-ticks`, `gold-seconds`, `bonus-item-seconds`, `special-item-seconds`: the wool, gold and items of Block Sumô; 0 seconds turns the gold or the items off). |
| `arena-items.bonus`, `arena-items.special` | the items above | Items of the families with a `block-arena`: material, amount, name, lore and enchantments. The special ones act by material: a stone axe is the Jackhammer and a barrier is the Bloqueio. |
| `countdown.modes.<mode>.seconds`, `.full-seconds` | `block_sumo`: 30, 5 | Length of the start countdown of a mode that does not use the standard one. |
| `knockback.default`, `knockback.modes.<mode>` | `duels-classic`, one profile per mode | Knockback profile of each mode. |
| `kits.<id>` | | `armor` and `items` (by slot) of each kit, or `fill` (Lava). |
| `timings.*`, `countdown.*`, `sounds.*`, `hotbar.*`, `scoreboard.*`, `end-titles.*` | the reference | Match settings of the Minigame API; `countdown.variants.<family>` and `scoreboard.variants.<family>` override them for one family, and `scoreboard.objectives.*` holds the lines of each style. |
| `sky-wars-loot.*` | 4 to 7 rolls | Items drawn into each Sky Wars chest when the match starts. |
| `levels.badges`, `levels.rainbow` | | Level badges. |
| `xp-rewards.*` | see above | XP per action. |
| `lobby.scoreboard.*` | the capture | `title`, `lines` (`{families}`, `{players}`), `family-lines` (`{family}`, `{level}`, `{wins}`, `{winstreak}`), `default-families`, `shown-families`. |
| `lobby.npcs.<id>` | the capture | `location`, `skin`, `players` (groups counted), `lines`, `action`. |
| `lobby.stats-npc` | 46.5 62 30.5, yaw -146.25 | `location` and `lines` of the statistics NPC; the lines use `lobby.npc-labels`. |
| `lobby.npc-labels` | 2.35, then 0.28125 and 0.46875 | Height of the NPC lines. |
| `messages.kill-<family>`, `messages.death-<family>`, `messages.final-kill-<family>`, `messages.final-death-<family>` | only `pearl_fight` | Death messages of one family (`{victim}`, `{killer}`); without them the family uses `messages.kill` and `messages.death`. |
| `messages.duel-*` | Portuguese texts | Answers of `/duel`; `duel-received` is a list. |
| `custom-room` | the `options` page | Custom room schema of Duels (`pages.options`) and the texts of its knockback page (`knockback`). |
| `lobby.menu-item` | slot 3, emerald | The Duels menu item of the lobby hotbar. |
| `lobby.family-order`, `lobby.family-slots`, `lobby.family-icons.<family>` | the reference | Order, slots and icons of the families in the levels, redeem and missions menus. |
| `lobby.duels-menu.*`, `lobby.levels-menu.*`, `lobby.redeem-menu.*`, `lobby.preferences-menu.*` | the reference | Duels, levels, redeem XP and preferences menus. `{top}`, `{level}`, `{bar}`, `{into}`, `{needed}`, `{xp}`, `{value}`, `{click}`, `{ranges}`, `{next}`. |
| `missions.daily-count`, `missions.weekly-count` | 3, 5 | Missions drawn per day and per week. |
| `missions.templates.daily.<id>`, `missions.templates.weekly.<id>` | see above | `goal`, `target`, `targets.<family>`, `xp`, `credits`, `families`, `name`, `description` (`{mode}`, `{target}`, `{progress}`). |
| `missions.general.weekly.<id>`, `missions.credit-path.<id>`, `missions.any-mode` | see above | Missions for any mode and the text shown as their mode (`Qualquer modo`). |
| `missions.menu.*`, `missions.announce.*`, `missions.summary.*` | the reference | As in the core missions, with `{mode}` in the XP reward. |
| `missions.filter.*` | the reference | Filter button (`{selected}`), `selected`, `separator`, `every-mode`, menu title, rows, `name`, `add` and `remove` lore and back button. |
| `lobby.kit-editor.*` | the reference | Kit list (`kits.<kit>` with `slot`, `name` and `icon`), back button and the editor title, glass separator, reset, back (`{menu}`) and save buttons. |
| `lobby.tops.boards.<id>` | the three tops | `category` (`WINS`, `LEVEL`, `WINSTREAK`), `title`, `location`, `periods`, `pages` (default 10), `header` (default `lobby.tops.header`). |
| `lobby.tops.mode-order` | every family | Order of the mode selector; the first is the default. |
| `lobby.tops.*` | as in BedWars | Texts, spacing, refresh and the selector. |
| `cosmetics.menus.*`, `cosmetics.final-kill`, `cosmetics.victory-effect` | the reference | Cosmetics menus, the free `Explosão` and the Duels prices. |
| `victory-preview`, `final-kill-preview`, `projectile-trail-preview` | `previa_efeito_de_vitoria`, `previa_kill_final`, `previa_aura` | Worlds and layout of the lobby previews. |

Every readable text has its English version at the same path in `lang/en.yml`.

## Packets

Duels uses the room packets of the Minigame API to list its matches and send players to them, and `custom_room.create_request` to open the private duel rooms. It adds two packets of its own:

| Id | Target | Policy | Purpose |
|---|---|---|---|
| `duels.challenge` | the Duels lobby of the target | standard, 5 s | Challenger id and name, target name, mode and map (empty for any). |
| `duels.challenge_reply` | the challenger's lobby | standard, 5 s | `DELIVERED` or `NOT_FOUND`. |

## Data

Migrations in `db/migration/duels/`: `V1__create_stats_settings_and_kit_layouts.sql`, `V2__add_projectile_trails_and_stored_xp.sql` and `V3__add_mission_modes.sql`.

- `player_stats`: counters and XP per player, scope (family or mode), target and period (`DAILY`, `WEEKLY`, `MONTHLY`, `TOTAL`). A match updates every period of its family and the daily and total rows of its mode.
- `recorded_matches`: matches already counted, so a retry never counts twice.
- `player_stats.goals` holds the objective of the family: goals in The Bridge, beds broken in the bed modes and final kills in the modes with lives. The [statistics menu](../statistics/README.md) of the core reads the lifetime rows.
- `player_settings`: preferences: the chat family, spectators, quick play, ping range and projectile trails (V2), and the mission modes (`mission_modes`, comma separated, V3).
- `stored_xp`: XP stored from missions until it is redeemed (V2). `StoreXpCommand` adds to it; `RedeemStoredXpCommand` moves all of it into one family in one transaction, or fails with `duels.stored-xp.empty`.
- `kit_layouts`: the saved arrangement of each kit.

## Metrics

None of its own; the Minigame API metrics cover the matches.

## Integrations

- [Minigame API](../../architecture/minigame-api/README.md): matches, rooms and the shared lobby NPCs and tops.
- [Parkour](../parkour/README.md) and [Shop](../shop/README.md): lobby parkour and cash register.
- [Language](../language/README.md): every text in the reader's language.
- [Missions](../missions/README.md): catalog registered as `duels` with a filter by mode; the reward hook adds the XP to the family or stores it.
- [Custom room](../custom-room/README.md): the Duels room schema, with team size and knockback per mode.

## Acceptance criteria

- [x] Every mode belongs to a family with its own rules, kit and knockback.
- [x] The lobby scoreboard shows the two strongest families of the player.
- [x] The lobby NPCs open the family menus, with the players of each mode.
- [x] The family menus show the daily winstreak top 3 of each mode and join it on click.
- [x] Map choice is limited to `muxe.duels.map-select`.
- [x] The lobby tops show wins, level and winstreak per family, with the mode selector.
- [x] The lobby chat shows the chosen or strongest level badge.
- [x] A challenge is accepted once, by name, within 60 seconds (`ChallengesTest`), in a room on the least busy server with the mode (`ChallengeRoomsTest`).
- [x] Block Sumô is played by up to eight players with five lives; the bonus and special items come when recorded, and 30 seconds alone on the gold win (`DuelModesTest`, `BlockSumoLogicTest`, `GoldFinderTest`, `ArenaItemsTest`, `BlockSumoKitTest`).
- [x] Pearl Fight shows three lives as three hearts and gives placed wool back after 10 seconds (`PearlFightLogicTest`).
- [x] Block Fight takes one of the 50 points per hit and ten per fall, and shows them as the health (`HealthPointsTest`, `BlockFightKitTest`).

## Failures and recovery

- A failed stats load is logged as a warning, and the scoreboard keeps the last stats it had (or zero). A failed top load is logged as a warning, and the top shows `Ninguém`.

## Known limitations

- `/duel` works only between players on Duels lobbies. With Rastros de Projétil off, a player does not see the trails of other players' projectiles (their own still shows). The spectators preference decides who [`/assistir`](../spectate/README.md) may watch.
- The test arena stands in for the real maps.
