package br.com.muxe.minigame.duels.mode;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.bukkit.configuration.ConfigurationSection;

public record FamilyRules(String id, String name, DuelStyle style, boolean damage, boolean build, boolean breakMap, boolean naturalRegen, boolean fallDamage,
                          boolean instantGoldenApple, boolean soups,
                          boolean goldenHeads, boolean fireballs, boolean tnt, int hitDelayTicks, int arrowRegenTicks, int goals, int hits, int lives, boolean livesAsHealth, boolean livesBelowName, boolean hideLostLives, int blockReturnTicks,
                          boolean announceEliminations, int respawnProtectionSeconds, int respawnSeconds, int timeLimitSeconds, int cageSeconds, int buildHeight, int goalProtection, int spawnProtection, List<String> scoreOrder,
                          List<Effect> effects, Points points, BlockArenaRules blockArena) {

    public static final int STANDARD_HIT_DELAY = 20;
    public static final int STANDARD_PROTECTION = -1;

    public FamilyRules {
        scoreOrder = List.copyOf(scoreOrder);
        effects = List.copyOf(effects);
    }

    public static FamilyRules from(String id, ConfigurationSection section) {
        List<Effect> effects = new ArrayList<>();
        for (String effect : section.getStringList("effects")) {
            effects.add(Effect.parse(effect));
        }
        DuelStyle style = DuelStyle.find(section.getString("style", DuelStyle.LAST_STANDING.id()));
        return new FamilyRules(
            id,
            section.getString("name", id),
            style,
            section.getBoolean("damage", true),
            section.getBoolean("build", false),
            section.getBoolean("break-map", false),
            section.getBoolean("natural-regen", true),
            section.getBoolean("fall-damage", true),
            section.getBoolean("instant-golden-apple", false),
            section.getBoolean("soups", false),
            section.getBoolean("golden-heads", false),
            section.getBoolean("fireballs", false),
            section.getBoolean("tnt", false),
            section.getInt("hit-delay-ticks", STANDARD_HIT_DELAY),
            section.getInt("arrow-regen-ticks", 0),
            section.getInt("goals", 0),
            section.getInt("hits", 0),
            section.getInt("lives", 1),
            section.getBoolean("lives-as-health", false),
            section.getBoolean("lives-below-name", false),
            section.getBoolean("hide-lost-lives", false),
            section.getInt("block-return-ticks", 0),
            section.getBoolean("announce-eliminations", true),
            section.getInt("respawn-protection-seconds", STANDARD_PROTECTION),
            section.getInt("respawn-seconds", 5),
            section.getInt("time-limit-seconds", 0),
            section.getInt("cage-seconds", 0),
            section.getInt("build-height", 0),
            section.getInt("goal-protection-radius", 0),
            section.getInt("spawn-protection-radius", 0),
            section.getStringList("score-order"),
            effects,
            Points.from(section),
            BlockArenaRules.from(section.getConfigurationSection("block-arena"))
        );
    }

    public boolean respawns() {
        return style.respawns();
    }

    public record Points(int starting, int perHit, int perFall) {

        public static Points from(ConfigurationSection section) {
            return new Points(section.getInt("points", 0), section.getInt("points-per-hit", 1), section.getInt("points-per-fall", 0));
        }
    }

    public record Effect(String type, int amplifier) {

        public static Effect parse(String value) {
            String[] parts = value.split(":");
            int amplifier = parts.length > 1 ? Integer.parseInt(parts[1].trim()) : 0;
            return new Effect(parts[0].trim().toUpperCase(Locale.ROOT), amplifier);
        }
    }
}
