package br.com.muxe.minigame.duels.mission;

import br.com.muxe.core.bukkit.credit.CreditFormat;
import java.util.List;
import java.util.Locale;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.MemoryConfiguration;

public final class MissionTemplates {

    private static final List<String> CADENCES = List.of("daily", "weekly");
    private static final List<String> COPIED = List.of("daily-count", "weekly-count", "announce", "summary", "menu");
    private static final String ID_SEPARATOR = "-";

    private MissionTemplates() {
    }

    public static ConfigurationSection expand(ConfigurationSection root) {
        ConfigurationSection missions = root.getConfigurationSection("missions");
        MemoryConfiguration expanded = new MemoryConfiguration();
        if (missions == null) {
            return expanded;
        }
        for (String key : COPIED) {
            if (missions.contains(key)) {
                expanded.set(key, missions.get(key));
            }
        }
        ConfigurationSection templates = missions.getConfigurationSection("templates");
        for (String cadence : CADENCES) {
            ConfigurationSection pool = templates == null ? null : templates.getConfigurationSection(cadence);
            if (pool == null) {
                continue;
            }
            for (String id : pool.getKeys(false)) {
                ConfigurationSection template = pool.getConfigurationSection(id);
                for (String family : template.getStringList("families")) {
                    long target = template.getLong("targets." + family, template.getLong("target", 1));
                    String mode = root.getString("families." + family + ".name", family);
                    write(expanded.createSection(cadence + "." + family + ID_SEPARATOR + id), template, DuelsGoal.valueOf(goal(template)).id(family),
                        target, mode);
                }
            }
        }
        String anyMode = missions.getString("any-mode", DuelsGoal.ANY);
        ConfigurationSection general = missions.getConfigurationSection("general");
        if (general != null) {
            for (String cadence : CADENCES) {
                ConfigurationSection pool = general.getConfigurationSection(cadence);
                if (pool == null) {
                    continue;
                }
                for (String id : pool.getKeys(false)) {
                    ConfigurationSection template = pool.getConfigurationSection(id);
                    write(expanded.createSection(cadence + "." + id), template, DuelsGoal.valueOf(goal(template)).id(DuelsGoal.ANY),
                        template.getLong("target", 1), anyMode);
                }
            }
        }
        ConfigurationSection creditPath = missions.getConfigurationSection("credit-path");
        if (creditPath != null) {
            for (String id : creditPath.getKeys(false)) {
                ConfigurationSection template = creditPath.getConfigurationSection(id);
                write(expanded.createSection("credit-path." + id), template, template.getString("goal", ""), template.getLong("target", 1), anyMode);
            }
        }
        return expanded;
    }

    private static void write(ConfigurationSection mission, ConfigurationSection template, String goal, long target, String mode) {
        String targetText = CreditFormat.format(target);
        mission.set("goal", goal);
        mission.set("target", target);
        mission.set("xp", template.getLong("xp", 0));
        mission.set("credits", template.getLong("credits", 0));
        mission.set("mode", mode);
        mission.set("name", template.getString("name", mission.getName()));
        mission.set("description", template.getStringList("description").stream()
            .map(line -> line.replace("{mode}", mode).replace("{target}", targetText))
            .toList());
    }

    private static String goal(ConfigurationSection template) {
        return template.getString("goal", "").toUpperCase(Locale.ROOT);
    }
}
