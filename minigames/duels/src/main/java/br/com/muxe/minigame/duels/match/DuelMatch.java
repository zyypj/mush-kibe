package br.com.muxe.minigame.duels.match;

import br.com.muxe.core.bukkit.hologram.SpawnedHologram;
import br.com.muxe.core.bukkit.hologram.TextHolograms;
import br.com.muxe.core.bukkit.mission.tracker.MissionTracker;
import br.com.muxe.core.bukkit.nms.PacketHologramTransport;
import br.com.muxe.core.bukkit.text.ActionBar;
import br.com.muxe.core.bukkit.text.Colors;
import br.com.muxe.core.bukkit.text.MessageCatalog;
import br.com.muxe.core.bukkit.text.Title;
import br.com.muxe.core.common.language.domain.Language;
import br.com.muxe.core.common.language.domain.Text;
import br.com.muxe.core.common.stats.domain.DuelsLevels;
import br.com.muxe.minigame.api.match.Match;
import br.com.muxe.minigame.api.match.MatchPhase;
import br.com.muxe.minigame.api.match.Participant;
import br.com.muxe.minigame.api.runtime.Death;
import br.com.muxe.minigame.api.runtime.MatchRuntime;
import br.com.muxe.minigame.api.runtime.MatchState;
import br.com.muxe.minigame.duels.arena.DuelsArena;
import br.com.muxe.minigame.duels.game.ArrowCooldown;
import br.com.muxe.minigame.duels.game.BlockFade;
import br.com.muxe.minigame.duels.game.GoalDots;
import br.com.muxe.minigame.duels.game.HealthPoints;
import br.com.muxe.minigame.duels.game.LevelBar;
import br.com.muxe.minigame.duels.game.LifeHearts;
import br.com.muxe.minigame.duels.game.Lives;
import br.com.muxe.minigame.duels.game.ScoreOrder;
import br.com.muxe.minigame.duels.game.TeamFormat;
import br.com.muxe.minigame.duels.game.TeamTally;
import br.com.muxe.minigame.duels.game.TimeLimit;
import br.com.muxe.minigame.duels.kit.Kit;
import br.com.muxe.minigame.duels.match.blocksumo.BlockArena;
import br.com.muxe.minigame.duels.mission.MissionTotals;
import br.com.muxe.minigame.duels.mode.DuelModes.DuelMode;
import br.com.muxe.minigame.duels.mode.DuelStyle;
import br.com.muxe.minigame.duels.mode.FamilyRules;
import br.com.muxe.minigame.duels.settings.DuelSounds;
import br.com.muxe.minigame.duels.settings.Objectives;
import br.com.muxe.minigame.duels.stats.application.command.RecordDuelCommand;
import br.com.muxe.minigame.duels.stats.application.query.FindDuelStatsQuery;
import br.com.muxe.minigame.duels.stats.domain.DuelOutcome;
import br.com.muxe.minigame.duels.stats.domain.DuelResult;
import br.com.muxe.minigame.engine.team.TeamColor;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.ToIntFunction;
import java.util.logging.Level;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.EnderPearl;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;

public final class DuelMatch implements MatchState {

    public static final String GAME = "duels";

    private static final String SCORE_SEPARATOR = "&7 - ";
    private static final int CAGE_FADE_IN = 0;
    private static final int CAGE_STAY = 25;
    private static final int CAGE_FADE_OUT = 15;
    private static final int WINNER_TITLE_TICKS = 20;
    private static final double GOAL_LABEL_GAP = 0.3;
    private static final int MISSION_CHECK_SECONDS = 5;
    private static final BlockFace[] SIDES = {BlockFace.NORTH, BlockFace.SOUTH, BlockFace.EAST, BlockFace.WEST};

    private final MatchRuntime<DuelMatch> runtime;
    private final DuelServices services;
    private final MessageCatalog messages;
    private final DuelsArena arena;
    private final Match match;
    private final DuelMode mode;
    private final FamilyRules rules;
    private final Kit kit;
    private final TimeLimit limit;
    private final BridgeCages cages = new BridgeCages();
    private final ReturningBlocks returningBlocks;
    private final Optional<BlockArena> blockArena;
    private final Map<UUID, Integer> goalsBy = new HashMap<>();
    private final Map<UUID, Integer> hits = new HashMap<>();
    private final Map<UUID, Integer> bedsBroken = new HashMap<>();
    private final Map<UUID, Integer> finalKills = new HashMap<>();
    private final Map<TeamColor, Location> beds = new EnumMap<>(TeamColor.class);
    private final Map<UUID, Long> storedXp = new ConcurrentHashMap<>();
    private final Map<UUID, Long> streaks = new ConcurrentHashMap<>();
    private final Map<UUID, Double> damage = new HashMap<>();
    private final Map<UUID, Integer> blocks = new HashMap<>();
    private final Map<UUID, Integer> arrows = new HashMap<>();
    private MissionTracker missions;
    private TeamTally goals = new TeamTally(List.of());
    private TeamTally teamHits = new TeamTally(List.of());
    private Lives lives = new Lives(1, List.of());
    private HealthPoints points;
    private int cageLeft;
    private Optional<String> lastScorer = Optional.empty();
    private Optional<Runnable> finalGoal = Optional.empty();
    private final List<DuelOutcome> outcomes = new ArrayList<>();
    private boolean cagesRemembered;
    private final Map<UUID, List<SpawnedHologram>> goalLabels = new HashMap<>();

    public DuelMatch(MatchRuntime<DuelMatch> runtime, DuelServices services, DuelsArena arena) {
        this.runtime = runtime;
        this.services = services;
        this.messages = services.messages();
        this.arena = arena;
        this.match = runtime.match();
        this.mode = services.modes().require(match.mode().id());
        this.rules = services.modes().rules(mode.id());
        this.kit = services.kits().kit(mode.kit()).orElseGet(() -> Kit.empty(mode.kit()));
        this.points = new HealthPoints(rules.points());
        this.limit = new TimeLimit(rules.timeLimitSeconds());
        this.returningBlocks = new ReturningBlocks(services.plugin(), runtime, new BlockFade(rules.blockReturnTicks()), services.settings().sounds().blockBack());
        this.blockArena = rules.blockArena().enabled() ? Optional.of(new BlockArena(runtime, services, rules.blockArena(), arena.goldBlock())) : Optional.empty();
    }

    public MatchRuntime<DuelMatch> runtime() {
        return runtime;
    }

    public FamilyRules rules() {
        return rules;
    }

    public DuelsArena arena() {
        return arena;
    }

    public Optional<BlockArena> blockArena() {
        return blockArena;
    }

    public boolean caged() {
        return cageLeft > 0;
    }

    public boolean isCage(Block block) {
        return cages.isCage(block);
    }

    @Override
    public void arrived(UUID player) {
        restoreHealth(player);
        if (rules.style() == DuelStyle.BRIDGE && match.phase().beforeStart()) {
            rememberCages();
            cages.open();
        }
        services.core().queries().ask(new FindDuelStatsQuery(player)).whenComplete((stats, error) -> {
            if (error != null) {
                services.plugin().getLogger().log(Level.WARNING, "Could not load the Duels stats of " + player, error);
                return;
            }
            storedXp.put(player, stats.family(rules.id()).xp());
            streaks.put(player, stats.family(rules.id()).winstreak());
        });
    }

    @Override
    public void left(UUID player) {
        restoreHealth(player);
    }

    @Override
    public void starting() {
        if (!rules.respawns()) {
            match.teams().values().forEach(team -> team.stopRespawning(null));
        }
        goals = new TeamTally(match.teams().keySet());
        teamHits = new TeamTally(match.teams().keySet());
        lives = new Lives(rules.lives(), match.players().stream().map(Participant::id).toList());
        points = new HealthPoints(rules.points());
        arena.beds().forEach((team, point) -> beds.put(team, runtime.location(point)));
        missions = new MissionTracker(services.core(), GAME, services.missions(), "duel " + match.code(), services.plugin().getLogger());
        missions.begin(match.players().stream().filter(player -> match.ranked(player.id())).map(Participant::id).toList());
    }

    @Override
    public void spawned(Participant participant) {
        runtime.player(participant.id()).ifPresent(player -> KitDelivery.give(player, kit, services.profiles().layout(player.getUniqueId(), kit.id()),
            participant.team(), rules));
        if (rules.style() == DuelStyle.LIVES && lives.lastLife(participant.id()) && participant.team() != null) {
            match.team(participant.team()).stopRespawning(null);
        }
        markLastLife(participant);
        returningBlocks.forgetOwner(participant.id());
        showOwnHealth(participant);
        showPointsLeft(participant, 0);
    }

    @Override
    public void started() {
        returningBlocks.start();
        blockArena.ifPresent(BlockArena::start);
        switch (rules.style()) {
            case BRIDGE -> {
                closeCages();
                showGoalLabels();
            }
            case SKY_WARS -> ChestLoot.fill(runtime.world(), match.cell(), services.settings().loot(), ThreadLocalRandom.current());
            case BOXING -> runtime.announce("hits-target", "target", String.valueOf(rules.hits()));
            default -> {
            }
        }
    }

    @Override
    public void playing() {
        if (rules.style() == DuelStyle.BRIDGE) {
            showGoalLabels();
        }
        if (cageLeft > 0) {
            cageLeft--;
            if (cageLeft == 0) {
                cages.open();
                for (Player player : runtime.onlinePlayers()) {
                    DuelSounds.play(services.settings().sounds().cageOpen(), player);
                }
            } else {
                cageSecond();
            }
        }
        if (missions != null && match.elapsed() % MISSION_CHECK_SECONDS == 0) {
            missions.check(id -> missionTotals(id, false, Optional.empty()));
        }
        match.players().stream().filter(Participant::isAlive).forEach(player -> showPointsLeft(player, 0));
        blockArena.ifPresent(blocks -> blocks.second(match.elapsed()));
        if (limit.over(match.elapsed())) {
            runtime.announce("time-over");
            runtime.end(leader());
        }
    }

    @Override
    public void fastTick() {
        match.players().forEach(this::showOwnHealth);
    }

    @Override
    public int respawnProtectionSeconds(int standard) {
        return rules.respawnProtectionSeconds() < 0 ? standard : rules.respawnProtectionSeconds();
    }

    @Override
    public boolean announcesEliminations() {
        return rules.announceEliminations();
    }

    @Override
    public boolean showsHealthBelowName() {
        return !rules.livesAsHealth() || rules.livesBelowName();
    }

    @Override
    public OptionalInt healthPoints(Participant player) {
        if (rules.livesBelowName()) {
            return OptionalInt.of(lives.of(player.id()));
        }
        return usesPoints() ? OptionalInt.of(points.of(player.id())) : OptionalInt.empty();
    }

    @Override
    public int respawnSeconds(Participant player, int standard) {
        return rules.respawnSeconds();
    }

    @Override
    public void died(Death death) {
        if (death.cause() == Death.Cause.QUIT || death.cause() == Death.Cause.TIMEOUT) {
            return;
        }
        Participant victim = death.victim();
        if (usesPoints()) {
            boolean struckOut = points.of(victim.id()) == 0;
            int left = points.fall(victim.id());
            showPointsLeft(victim, struckOut ? 0 : rules.points().perFall());
            if (left == 0) {
                death.killer().ifPresent(killer -> finalKills.merge(killer.id(), 1, Integer::sum));
                restoreHealth(victim.id());
            }
        }
        if (rules.style() == DuelStyle.LIVES) {
            int left = lives.lose(victim.id());
            removePearls(victim.id());
            if (left == 0) {
                death.killer().ifPresent(killer -> finalKills.merge(killer.id(), 1, Integer::sum));
                restoreHealth(victim.id());
            } else if (left == 1 && !rules.livesAsHealth()) {
                runtime.announce("last-life", "player", runtime.coloredName(victim));
            } else if (!rules.livesAsHealth()) {
                runtime.announce("lives-left", "player", runtime.coloredName(victim), "lives", String.valueOf(left));
            }
        }
        death.killer().flatMap(killer -> runtime.player(killer.id())).ifPresent(killer -> DuelSounds.play(services.settings().sounds().kill(), killer));
    }

    @Override
    public void ending(Optional<TeamColor> winner) {
        returningBlocks.stop();
        blockArena.ifPresent(BlockArena::stop);
        match.players().forEach(player -> restoreHealth(player.id()));
        outcomes.clear();
        for (Participant participant : match.players()) {
            if (participant.team() == null || !match.ranked(participant.id())) {
                continue;
            }
            boolean won = winner.filter(participant.team()::equals).isPresent();
            DuelResult result = winner.isEmpty() ? DuelResult.DRAW : won ? DuelResult.WIN : DuelResult.LOSS;
            long scored = goalsBy.getOrDefault(participant.id(), 0);
            long beds = bedsBroken.getOrDefault(participant.id(), 0);
            long xp = services.settings().xp().of(won, participant.kills(), scored, beds);
            long objective = scored + beds + finalKills.getOrDefault(participant.id(), 0);
            outcomes.add(new DuelOutcome(participant.id(), mode.id(), rules.id(), participant.kills(), participant.deaths(), objective, result, xp));
            reward(participant.id(), xp, result);
        }
    }

    @Override
    public void ended(Optional<TeamColor> winner) {
        finalGoal.ifPresent(Runnable::run);
        finalGoal = Optional.empty();
        if (missions != null) {
            missions.finish(id -> missionTotals(id, true, winner));
            missions = null;
        }
        if (outcomes.isEmpty() || match.matchId().isEmpty()) {
            return;
        }
        services.core().commands().dispatch(new RecordDuelCommand(match.matchId().get(), List.copyOf(outcomes))).whenComplete((result, error) -> {
            if (error != null || !result.isSuccess()) {
                services.plugin().getLogger().log(Level.WARNING, "Could not save the stats of duel " + match.code(), error);
            }
        });
    }

    @Override
    public void closed() {
        returningBlocks.stop();
        blockArena.ifPresent(BlockArena::stop);
        cages.open();
        goalLabels.values().forEach(labels -> labels.forEach(SpawnedHologram::remove));
        goalLabels.clear();
    }

    @Override
    public Optional<Text> deathText(Death death, String victimName, Optional<String> killerName) {
        String key = (death.finalKill() ? "final-" : "") + (killerName.isPresent() ? "kill-" : "death-") + rules.id();
        String struckOut = "struck-out-" + rules.id();
        if (usesPoints() && death.cause() == Death.Cause.DAMAGE && death.finalKill() && killerName.isPresent() && messages.has(struckOut)) {
            key = struckOut;
        }
        if (!death.whileOnline() || !messages.has(key)) {
            return Optional.empty();
        }
        return Optional.of(messages.text(key, "victim", victimName, "killer", killerName.orElse("")));
    }

    @Override
    public Map<String, String> placeholders(Optional<Participant> viewer, Language language) {
        int elapsed = match.elapsed();
        String time = MatchRuntime.clock(rules.timeLimitSeconds() > 0 ? limit.left(elapsed) : elapsed);
        Objectives objectives = services.objectives().in(language);
        Map<String, String> values = new HashMap<>();
        values.put("time-left", time);
        values.put("elapsed", MatchRuntime.clock(elapsed));
        values.put("objective", objective(viewer, objectives));
        values.put("winstreak", String.valueOf(viewer.map(player -> streaks.getOrDefault(player.id(), 0L)).orElse(0L)));
        values.put("fighters", FighterLines.of(fighters(), objectives.fighter()));
        values.put("life-hearts", lifeHearts(objectives.lifeHearts()));
        values.put("lives-left", livesLeft(objectives.livesLeft()));
        values.put("bonus-item", MatchRuntime.clock(blockArena.map(blocks -> blocks.bonusLeft(elapsed)).orElse(0)));
        values.put("points-left", pointsLeft(objectives.pointsLeft()));
        values.put("goal-dots", goalDots(objectives.goalDots(), language));
        values.put("goals", String.valueOf(viewer.map(player -> goalsBy.getOrDefault(player.id(), 0)).orElse(0)));
        values.put("teams-format", TeamFormat.of(match.teams().size(), match.mode().teamSize()));
        return values;
    }

    @Override
    public Optional<String> boardVariant() {
        return Optional.of(rules.id());
    }

    @Override
    public Optional<String> countdownVariant() {
        return Optional.of(rules.id());
    }

    public void ateGoldenApple(Player player) {
        services.plugin().getServer().getScheduler().runTask(services.plugin(), () -> {
            if (!player.isOnline() || !match.isAlive(player.getUniqueId())) {
                return;
            }
            player.removePotionEffect(PotionEffectType.REGENERATION);
            player.setHealth(player.getMaxHealth());
        });
    }

    public void regainArrow(Player player) {
        ArrowCooldown cooldown = new ArrowCooldown(rules.arrowRegenTicks());
        if (!cooldown.enabled()) {
            return;
        }
        new BukkitRunnable() {
            private int left = cooldown.ticks();

            @Override
            public void run() {
                boolean active = match.phase() == MatchPhase.PLAYING && match.isAlive(player.getUniqueId()) && player.isOnline();
                if (!active || player.getInventory().contains(Material.ARROW)) {
                    showCooldown(player, 0, 0f);
                    cancel();
                    return;
                }
                left--;
                if (left > 0) {
                    showCooldown(player, cooldown.level(left), cooldown.progress(left));
                    return;
                }
                showCooldown(player, 0, 0f);
                player.getInventory().addItem(new ItemStack(Material.ARROW));
                DuelSounds.play(services.settings().sounds().arrowBack(), player);
                cancel();
            }
        }.runTaskTimer(services.plugin(), 0L, 1L);
    }

    private static void showCooldown(Player player, int level, float progress) {
        player.setLevel(level);
        player.setExp(progress);
    }

    private List<FighterLines.Fighter> fighters() {
        List<FighterLines.Fighter> fighters = new ArrayList<>();
        for (TeamColor team : match.teams().keySet()) {
            for (Participant participant : match.players()) {
                if (team.equals(participant.team()) && match.isAlive(participant.id())) {
                    OptionalInt ping = runtime.player(participant.id()).map(services.pings()).orElse(OptionalInt.empty());
                    fighters.add(new FighterLines.Fighter(runtime.coloredName(participant), ping));
                }
            }
        }
        return fighters;
    }

    @Override
    public int score(String ranking, Participant player) {
        return switch (ranking) {
            case "goals" -> goalsBy.getOrDefault(player.id(), 0);
            case "hits" -> hits.getOrDefault(player.id(), 0);
            default -> MatchState.super.score(ranking, player);
        };
    }

    @Override
    public String chatBadge(UUID player) {
        Long xp = storedXp.get(player);
        return xp == null ? "" : services.badges().of(DuelsLevels.of(xp).level()) + " ";
    }

    public void moved(Player player, Location to) {
        if (match.phase() != MatchPhase.PLAYING || !match.isAlive(player.getUniqueId())) {
            return;
        }
        Optional<Participant> participant = match.player(player.getUniqueId());
        if (participant.isEmpty() || participant.get().team() == null) {
            return;
        }
        if (rules.style() == DuelStyle.SUMO && isWater(to.getBlock().getType())) {
            runtime.die(player.getUniqueId(), true);
            return;
        }
        if (rules.style() != DuelStyle.BRIDGE || caged()) {
            return;
        }
        Optional<TeamColor> goal = arena.goalAt(mapX(to.getX()), to.getBlockY(), mapZ(to.getZ()));
        if (goal.isEmpty()) {
            return;
        }
        if (goal.get() != participant.get().team()) {
            score(participant.get());
        }
    }

    public void dealt(Participant attacker, double amount) {
        if (amount > 0) {
            damage.merge(attacker.id(), amount, Double::sum);
        }
    }

    public void placed(UUID player, Block block, ItemStack item) {
        blocks.merge(player, 1, Integer::sum);
        returningBlocks.placed(player, block, item);
    }

    public boolean crush(Player breaker, Block block) {
        return returningBlocks.crush(breaker, block);
    }

    public void shot(UUID player) {
        arrows.merge(player, 1, Integer::sum);
    }

    public boolean mayBuild(Block block) {
        return !isProtected(block) && arena.buildLimit().stream().allMatch(limit -> block.getY() <= limit);
    }

    public boolean isProtected(Block block) {
        int x = mapX(block.getX() + 0.5);
        int z = mapZ(block.getZ() + 0.5);
        int y = block.getY();
        return arena.goalAt(x, y, z).isPresent() || arena.inCage(x, y, z)
            || arena.nearGoal(x, y, z, rules.goalProtection()) || arena.nearSpawn(x, y, z, rules.spawnProtection());
    }

    public void hit(Participant attacker) {
        if (rules.style() != DuelStyle.BOXING || attacker.team() == null) {
            return;
        }
        int landed = hits.merge(attacker.id(), 1, Integer::sum);
        teamHits.add(attacker.team(), 1);
        runtime.refreshBoards();
        if (rules.hits() > 0 && landed >= rules.hits()) {
            later(() -> runtime.end(Optional.of(attacker.team())));
        }
    }

    public Optional<TeamColor> bedOwner(Block block) {
        if (block.getType() != Material.BED_BLOCK) {
            return Optional.empty();
        }
        for (Map.Entry<TeamColor, Location> bed : beds.entrySet()) {
            Block head = bed.getValue().getBlock();
            if (head.equals(block)) {
                return Optional.of(bed.getKey());
            }
            for (BlockFace side : SIDES) {
                if (head.getRelative(side).equals(block)) {
                    return Optional.of(bed.getKey());
                }
            }
        }
        return Optional.empty();
    }

    public void breakBed(Player breaker, Block block, TeamColor owner) {
        Optional<Participant> participant = match.player(breaker.getUniqueId());
        if (participant.isEmpty()) {
            return;
        }
        if (participant.get().team() == owner) {
            breaker.sendMessage(messages.get(breaker, "own-bed"));
            return;
        }
        removeBed(block);
        beds.remove(owner);
        match.team(owner).stopRespawning(breaker.getUniqueId());
        bedsBroken.merge(breaker.getUniqueId(), 1, Integer::sum);
        runtime.announce("bed-destroyed", "team-color", Colors.translate(owner.color()), "team", match.teamText(owner), "player",
            runtime.coloredName(participant.get()));
        DuelSounds.play(services.settings().sounds().bedDestroyed(), breaker);
        for (Participant member : match.members(owner)) {
            runtime.player(member.id()).ifPresent(player -> {
                Title.of(messages.get(player, "bed-destroyed-title"), messages.get(player, "bed-destroyed-subtitle")).send(player);
                DuelSounds.play(services.settings().sounds().bedLost(), player);
            });
        }
        runtime.refreshBoards();
    }

    public boolean bedAlive(TeamColor team) {
        return beds.containsKey(team);
    }

    private void score(Participant scorer) {
        TeamColor team = scorer.team();
        int teamGoals = goals.add(team, 1);
        goalsBy.merge(scorer.id(), 1, Integer::sum);
        String score = scoreText();
        String name = runtime.coloredName(scorer);
        String health = String.valueOf(runtime.player(scorer.id()).map(player -> (int) Math.ceil(player.getHealth())).orElse(0));
        String color = Colors.translate(team.color());
        Text upper = language -> match.teamText(team).in(language).toUpperCase(Locale.ROOT);
        boolean won = rules.goals() > 0 && teamGoals >= rules.goals();
        Runnable box = () -> runtime.announceCentered(won ? "goal-final" : "goal-scored", "player", name, "health", health, "goal", String.valueOf(teamGoals),
            "score", score, "team-color", color, "team", upper);
        if (won) {
            finalGoal = Optional.of(box);
            for (Player player : runtime.onlinePlayers()) {
                Title.builder().title(messages.get(player, "winner-title", "team-color", color, "team", upper))
                    .subtitle(messages.get(player, "winner-subtitle", "score", score))
                    .timings(WINNER_TITLE_TICKS, WINNER_TITLE_TICKS, WINNER_TITLE_TICKS).build().send(player);
            }
            later(() -> runtime.end(Optional.of(team)));
            return;
        }
        box.run();
        lastScorer = Optional.of(name);
        later(this::nextRound);
    }

    private void nextRound() {
        if (match.phase() != MatchPhase.PLAYING) {
            return;
        }
        for (Participant participant : match.players()) {
            runtime.respawnAt(participant.id());
        }
        closeCages();
        runtime.refreshBoards();
    }

    private void closeCages() {
        cageLeft = rules.cageSeconds();
        if (cageLeft <= 0) {
            return;
        }
        rememberCages();
        cages.restore();
        for (TeamColor team : match.teams().keySet()) {
            if (arena.cage(team).isEmpty()) {
                cages.build(runtime.location(arena.spawn(team)), team.woolData());
            }
        }
        cageSecond();
    }

    private void showGoalLabels() {
        Set<UUID> online = new HashSet<>();
        for (Player viewer : runtime.onlinePlayers()) {
            online.add(viewer.getUniqueId());
            if (goalLabels.containsKey(viewer.getUniqueId())) {
                continue;
            }
            Optional<TeamColor> own = match.player(viewer.getUniqueId()).map(Participant::team);
            List<SpawnedHologram> shown = new ArrayList<>();
            arena.goals().forEach((team, goal) -> {
                String key = own.isEmpty() ? "goal-hologram-watch" : own.get() == team ? "goal-hologram-own" : "goal-hologram-enemy";
                List<String> lines = messages.lines(viewer, key, "team-color", Colors.translate(team.color()), "team", match.teamText(team));
                shown.add(PacketHologramTransport.instance().spawn(viewer,
                    TextHolograms.standard(GOAL_LABEL_GAP).layout(runtime.location(goal.label()), lines)));
            });
            goalLabels.put(viewer.getUniqueId(), shown);
        }
        goalLabels.entrySet().removeIf(entry -> {
            if (online.contains(entry.getKey())) {
                return false;
            }
            entry.getValue().forEach(SpawnedHologram::remove);
            return true;
        });
    }

    private void rememberCages() {
        if (cagesRemembered) {
            return;
        }
        cagesRemembered = true;
        for (TeamColor team : arena.teamColors()) {
            arena.cage(team).ifPresent(cage -> cages.remember(cage.blocks().stream().map(point -> runtime.location(point).getBlock()).toList()));
        }
    }

    private void cageSecond() {
        for (Player player : runtime.onlinePlayers()) {
            String title = lastScorer.map(name -> messages.get(player, "goal-title", "player", name)).orElse("");
            Title.builder().title(title).subtitle(messages.get(player, "cage-opens", "seconds", String.valueOf(cageLeft)))
                .timings(CAGE_FADE_IN, CAGE_STAY, CAGE_FADE_OUT).build().send(player);
            DuelSounds.play(services.settings().sounds().cageCountdown(), player);
            if (lastScorer.isPresent()) {
                DuelSounds.play(services.settings().sounds().goal(), player);
            }
        }
    }

    private String goalDots(String format, Language language) {
        if (format.isBlank() || rules.style() != DuelStyle.BRIDGE) {
            return "";
        }
        List<String> lines = new ArrayList<>();
        for (TeamColor team : ScoreOrder.of(match.teams().keySet(), rules.scoreOrder())) {
            char letter = match.teamText(team).in(language).charAt(0);
            lines.add(GoalDots.line(format, team.color(), letter, goals.of(team), rules.goals()));
        }
        return String.join("\n", lines);
    }

    private String lifeHearts(String format) {
        if (format.isBlank() || rules.style() != DuelStyle.LIVES) {
            return "";
        }
        return playerLines(player -> LifeHearts.line(format, runtime.coloredName(player), lives.of(player.id()), rules.lives()));
    }

    private String livesLeft(String format) {
        if (format.isBlank() || rules.style() != DuelStyle.LIVES) {
            return "";
        }
        return playerLines(player -> lives.of(player.id()) > 0,
            player -> format.replace("{player}", runtime.coloredName(player)).replace("{lives}", String.valueOf(lives.of(player.id()))));
    }

    private String pointsLeft(String format) {
        if (format.isBlank() || !usesPoints()) {
            return "";
        }
        return playerLines(player -> format.replace("{player}", runtime.coloredName(player)).replace("{points}", String.valueOf(points.of(player.id()))));
    }

    private String playerLines(Function<Participant, String> line) {
        return playerLines(player -> true, line);
    }

    private String playerLines(Predicate<Participant> shown, Function<Participant, String> line) {
        List<String> lines = new ArrayList<>();
        for (TeamColor team : ScoreOrder.of(match.teams().keySet(), rules.scoreOrder())) {
            match.players().stream().filter(player -> team == player.team()).filter(shown).map(line).forEach(lines::add);
        }
        return String.join("\n", lines);
    }

    public boolean lastPointTaken(Participant victim) {
        if (!usesPoints() || victim.team() == null) {
            return false;
        }
        int left = points.hit(victim.id());
        markLastLife(victim);
        showOwnHealth(victim);
        showPointsLeft(victim, 0);
        runtime.refreshBoards();
        return left == 0;
    }

    private boolean usesPoints() {
        return rules.style() == DuelStyle.POINTS;
    }

    private void markLastLife(Participant participant) {
        if (usesPoints() && points.nextFallIsTheLast(participant.id())) {
            match.lastLife(participant);
        }
    }

    private void showPointsLeft(Participant participant, int lost) {
        if (!usesPoints() || participant.team() == null) {
            return;
        }
        String text = runtime.message(participant.id(), lost > 0 ? "points-lost" : "points-left", "points", String.valueOf(points.of(participant.id())),
            "lost", String.valueOf(lost));
        runtime.player(participant.id()).ifPresent(player -> ActionBar.send(player, text));
    }

    private void showOwnHealth(Participant participant) {
        if (usesPoints() && participant.team() != null && participant.isAlive()) {
            runtime.player(participant.id()).ifPresent(player -> setHealth(player, LifeHearts.STANDARD_HEALTH, points.health(participant.id())));
            return;
        }
        showLivesAsHealth(participant);
    }

    private void showLivesAsHealth(Participant participant) {
        int left = lives.of(participant.id());
        if (!rules.livesAsHealth() || participant.team() == null || left == 0) {
            return;
        }
        runtime.player(participant.id()).ifPresent(player -> setHealth(player, LifeHearts.health(rules.hideLostLives() ? left : rules.lives()), LifeHearts.health(left)));
    }

    private void restoreHealth(UUID id) {
        if (rules.livesAsHealth() || usesPoints()) {
            Optional.ofNullable(services.plugin().getServer().getPlayer(id))
                .ifPresent(player -> setHealth(player, LifeHearts.STANDARD_HEALTH, LifeHearts.STANDARD_HEALTH));
        }
    }

    private static void setHealth(Player player, double maximum, double health) {
        if (player.isDead()) {
            return;
        }
        if (player.getMaxHealth() != maximum) {
            player.setMaxHealth(maximum);
        }
        if (player.getHealth() != health) {
            player.setHealth(health);
        }
    }

    private void removePearls(UUID thrower) {
        for (EnderPearl pearl : runtime.world().getEntitiesByClass(EnderPearl.class)) {
            if (pearl.getShooter() instanceof Player player && player.getUniqueId().equals(thrower)) {
                pearl.remove();
            }
        }
    }

    private Optional<TeamColor> leaderBy(ToIntFunction<UUID> amount) {
        TeamTally left = new TeamTally(match.teams().keySet());
        match.players().stream().filter(player -> player.team() != null && player.isPlaying())
            .forEach(player -> left.add(player.team(), amount.applyAsInt(player.id())));
        return left.leader();
    }

    private Optional<TeamColor> leader() {
        return switch (rules.style()) {
            case BRIDGE -> goals.leader();
            case BOXING -> teamHits.leader();
            case LIVES -> leaderBy(lives::of);
            case POINTS -> leaderBy(points::of);
            default -> Optional.empty();
        };
    }

    private String objective(Optional<Participant> viewer, Objectives objectives) {
        Optional<TeamColor> team = viewer.map(Participant::team);
        return switch (rules.style()) {
            case BRIDGE -> objectives.bridge().replace("{goals}", String.valueOf(team.map(goals::of).orElse(0)))
                .replace("{target}", String.valueOf(rules.goals()));
            case BOXING -> objectives.boxing().replace("{hits}", String.valueOf(viewer.map(player -> hits.getOrDefault(player.id(), 0)).orElse(0)))
                .replace("{target}", String.valueOf(rules.hits()));
            case LIVES -> objectives.lives().replace("{lives}", String.valueOf(viewer.map(player -> lives.of(player.id())).orElse(0)));
            case BEDS -> team.filter(this::bedAlive).isPresent() ? objectives.bedAlive() : objectives.bedBroken();
            default -> "";
        };
    }

    private String scoreText() {
        List<String> parts = new ArrayList<>();
        for (TeamColor team : ScoreOrder.of(arena.teamColors(), rules.scoreOrder())) {
            parts.add(team.color() + "&l" + goals.of(team));
        }
        return Colors.translate(String.join(SCORE_SEPARATOR, parts));
    }

    private void reward(UUID id, long xp, DuelResult result) {
        String key = result == DuelResult.WIN ? "xp-win" : "xp";
        runtime.player(id).ifPresent(player -> player.sendMessage(messages.get(player, key, "xp", String.valueOf(xp), "family", familyName(player))));
        Long before = storedXp.get(id);
        if (before == null) {
            return;
        }
        long after = before + xp;
        storedXp.put(id, after);
        DuelsLevels.Progress progress = DuelsLevels.of(after);
        runtime.player(id).ifPresent(player -> player.sendMessage(messages.get(player, "level-progress", "level", services.badges().of(progress.level()),
            "next", services.badges().of(progress.level() + 1), "bar", LevelBar.of(progress), "into", String.valueOf(progress.into()),
            "needed", String.valueOf(progress.needed()))));
        int level = progress.level();
        if (level > DuelsLevels.of(before).level()) {
            runtime.player(id).ifPresent(player -> player.sendMessage(messages.get(player, "level-up", "level", services.badges().of(level), "family",
                familyName(player))));
        }
    }

    private String familyName(Player player) {
        return services.names().in(runtime.language(player.getUniqueId())).family(rules.id()).map(FamilyRules::name).orElse(rules.name());
    }

    private Optional<Map<String, Long>> missionTotals(UUID id, boolean over, Optional<TeamColor> winner) {
        return match.player(id).filter(participant -> match.ranked(id)).map(participant -> MissionTotals.of(rules.id(), new MissionTotals.Numbers(
            over,
            participant.team() != null && winner.filter(participant.team()::equals).isPresent(),
            participant.kills(),
            Math.round(damage.getOrDefault(id, 0.0)),
            goalsBy.getOrDefault(id, 0),
            bedsBroken.getOrDefault(id, 0),
            blocks.getOrDefault(id, 0),
            arrows.getOrDefault(id, 0),
            hits.getOrDefault(id, 0),
            match.elapsed(),
            streaks.getOrDefault(id, 0L))));
    }

    private void removeBed(Block block) {
        for (BlockFace side : SIDES) {
            Block other = block.getRelative(side);
            if (other.getType() == Material.BED_BLOCK) {
                other.setType(Material.AIR, false);
            }
        }
        block.setType(Material.AIR, false);
    }

    private int mapX(double worldX) {
        return (int) Math.floor(match.cell().toMapX(worldX));
    }

    private int mapZ(double worldZ) {
        return (int) Math.floor(match.cell().toMapZ(worldZ));
    }

    private void later(Runnable action) {
        services.plugin().getServer().getScheduler().runTask(services.plugin(), () -> {
            if (match.phase() == MatchPhase.PLAYING) {
                action.run();
            }
        });
    }

    private static boolean isWater(Material type) {
        return type == Material.WATER || type == Material.STATIONARY_WATER;
    }
}
