package br.com.muxe.minigame.bedwars.room;

import br.com.muxe.core.bukkit.text.MessageCatalog;
import br.com.muxe.core.bukkit.text.Title;
import br.com.muxe.minigame.api.match.Match;
import br.com.muxe.minigame.api.match.Participant;
import br.com.muxe.minigame.api.runtime.MatchRuntime;
import br.com.muxe.minigame.bedwars.arena.BedWarsArena;
import br.com.muxe.minigame.bedwars.arena.BedWarsArena.TeamBase;
import br.com.muxe.minigame.bedwars.game.IslandArea;
import br.com.muxe.minigame.bedwars.game.IslandShape;
import br.com.muxe.minigame.bedwars.game.MagicMilk;
import br.com.muxe.minigame.bedwars.settings.IslandRules;
import br.com.muxe.minigame.engine.setup.Point;
import br.com.muxe.minigame.engine.team.TeamColor;
import java.time.Clock;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import java.util.logging.Logger;
import org.bukkit.Bukkit;
import org.bukkit.Effect;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

final class IslandEffects {

    static final int BLINDNESS_TICKS = 160;
    static final int FATIGUE_TICKS = 140;
    static final int STRONG_FATIGUE_TICKS = 200;
    static final float TRAP_PITCH = 0.5f;
    static final int TITLE_FADE_IN = 10;
    static final int TITLE_STAY = 20;
    static final int TITLE_FADE_OUT = 10;

    private static final String BLINDNESS = "trap-blindness";
    private static final String FATIGUE = "trap-fatigue";

    private final MatchRuntime<BedWarsMatch> runtime;
    private final Match match;
    private final Room room;
    private final MagicMilk milk;
    private final MessageCatalog messages;
    private final Clock clock;
    private final IslandRules rules;
    private final Map<TeamColor, IslandArea> areas;

    IslandEffects(MatchRuntime<BedWarsMatch> runtime, Room room, MagicMilk milk, MessageCatalog messages, Clock clock, IslandRules rules, int fallbackRadius,
                  Logger logger) {
        this.runtime = runtime;
        this.match = runtime.match();
        this.room = room;
        this.milk = milk;
        this.messages = messages;
        this.clock = clock;
        this.rules = rules;
        this.areas = areas(room.arena(), fallbackRadius, logger);
    }

    void tick(int seconds) {
        boolean particles = seconds % rules.healPool().particleEverySeconds() == 0;
        List<Player> online = runtime.onlinePlayers();
        for (RoomTeam team : room.teams().values()) {
            IslandArea area = areas.get(team.color());
            if (area == null || match.status(team.color()).isEliminated()) {
                continue;
            }
            boolean heal = team.level(RoomTeam.Upgrade.HEAL_POOL) > 0;
            if (heal && particles) {
                healParticles(area);
            }
            if (heal || team.level(RoomTeam.Upgrade.TRAP_BLINDNESS) > 0 || team.level(RoomTeam.Upgrade.TRAP_FATIGUE) > 0) {
                online.forEach(player -> visit(team, area, heal, player));
            }
        }
    }

    private void visit(RoomTeam team, IslandArea area, boolean heal, Player player) {
        Participant participant = match.player(player.getUniqueId()).orElse(null);
        Location at = player.getLocation();
        if (participant == null || !participant.isAlive() || !at.getWorld().equals(runtime.world()) || !area.contains(at.getX(), at.getY(), at.getZ())) {
            return;
        }
        if (participant.team() == team.color()) {
            if (heal) {
                player.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, rules.healPool().regenTicks(), 0, true, false), true);
            }
            return;
        }
        if (!room.bedAlive(team.color()) || milk.shields(player.getUniqueId(), clock.instant())) {
            return;
        }
        if (team.level(RoomTeam.Upgrade.TRAP_BLINDNESS) > 0) {
            team.upgrade(RoomTeam.Upgrade.TRAP_BLINDNESS, 0);
            player.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, BLINDNESS_TICKS, 0, false, false), true);
            player.addPotionEffect(new PotionEffect(PotionEffectType.SLOW, BLINDNESS_TICKS, 0, false, false), true);
            player.sendMessage(messages.get(player, BLINDNESS + "-victim"));
            player.playSound(at, Sound.ENDERMAN_TELEPORT, 1f, TRAP_PITCH);
            alert(team, BLINDNESS);
        }
        int fatigue = team.level(RoomTeam.Upgrade.TRAP_FATIGUE);
        if (fatigue > 0) {
            team.upgrade(RoomTeam.Upgrade.TRAP_FATIGUE, 0);
            player.addPotionEffect(new PotionEffect(PotionEffectType.SLOW_DIGGING, fatigue == 1 ? FATIGUE_TICKS : STRONG_FATIGUE_TICKS, 0, false, false), true);
            alert(team, FATIGUE);
        }
    }

    private void healParticles(IslandArea area) {
        World world = runtime.world();
        ThreadLocalRandom random = ThreadLocalRandom.current();
        IslandRules.HealPool heal = rules.healPool();
        for (int index = 0; index < heal.particles(); index++) {
            IslandArea.Spot spot = area.random(random, heal.particleHeight());
            world.spigot().playEffect(new Location(world, spot.x(), spot.y(), spot.z()), Effect.HAPPY_VILLAGER, 0, 0, 0f, 0f, 0f, 0f, 1, heal.particleRange());
        }
    }

    private void alert(RoomTeam team, String trap) {
        for (Participant member : match.members(team.color())) {
            Player player = Bukkit.getPlayer(member.id());
            if (player == null) {
                continue;
            }
            player.sendMessage(messages.get(player, trap + "-alert"));
            Title.builder().title(messages.get(player, trap + "-title")).subtitle(messages.get(player, trap + "-subtitle"))
                .timings(TITLE_FADE_IN, TITLE_STAY, TITLE_FADE_OUT).build().send(player);
            player.playSound(player.getLocation(), Sound.ENDERMAN_TELEPORT, 1f, TRAP_PITCH);
        }
    }

    private Map<TeamColor, IslandArea> areas(BedWarsArena arena, int fallbackRadius, Logger logger) {
        Location origin = runtime.location(new Point(0, 0, 0, 0, 0));
        int offsetX = (int) Math.floor(origin.getX());
        int offsetZ = (int) Math.floor(origin.getZ());
        Map<TeamColor, IslandArea> found = new LinkedHashMap<>();
        for (Map.Entry<TeamColor, TeamBase> entry : arena.teams().entrySet()) {
            IslandShape shape = arena.islands().get(entry.getKey());
            if (shape == null) {
                Point spawn = entry.getValue().spawn();
                logger.warning("Arena " + arena.name() + " has no saved island for " + entry.getKey().id() + "; using a circle of " + fallbackRadius
                    + " blocks. Save the arena again with /arena salvar to detect it.");
                shape = IslandShape.circle(spawn.blockX(), spawn.blockY(), spawn.blockZ(), fallbackRadius);
            }
            found.put(entry.getKey(), IslandArea.of(shape, rules.bounds(), offsetX, offsetZ));
        }
        return Map.copyOf(found);
    }
}
