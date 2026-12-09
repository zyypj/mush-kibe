package br.com.muxe.core.bukkit.stats;

import br.com.muxe.core.bukkit.menu.button.ConfiguredButton;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import org.bukkit.configuration.ConfigurationSection;

public record StatsSettings(Hub hub, BedWars bedwars, Duels duels) {

    public static StatsSettings from(ConfigurationSection section) {
        return new StatsSettings(Hub.from(section), BedWars.from(section(section, "bedwars")), Duels.from(section(section, "duels")));
    }

    public record Hub(String title, String titleOther, int rows, ConfiguredButton back, List<Game> games) {

        public Hub {
            games = List.copyOf(games);
        }

        static Hub from(ConfigurationSection section) {
            List<Game> games = new ArrayList<>();
            ConfigurationSection list = section(section, "games");
            for (String id : list.getKeys(false)) {
                ConfigurationSection game = section(list, id);
                games.add(new Game(ConfiguredButton.from(game), Opens.from(game.getString("opens", "nothing"))));
            }
            return new Hub(section.getString("title", ""), section.getString("title-other", ""), section.getInt("rows", 4),
                ConfiguredButton.from(section(section, "back")), games);
        }

        public String title(Target target) {
            return target.self() ? title : titleOther.replace("{name}", target.name());
        }
    }

    public record Game(ConfiguredButton button, Opens opens) {
    }

    public enum Opens {
        NOTHING,
        SOON,
        BEDWARS,
        DUELS;

        static Opens from(String value) {
            return Opens.valueOf(value.toUpperCase(Locale.ROOT).replace('-', '_'));
        }
    }

    public record BedWars(String title, String titleOther, int rows, ConfiguredButton back, ConfiguredButton general, List<String> lore, List<ConfiguredButton> modes,
                          LevelBadges badges) {

        public BedWars {
            lore = List.copyOf(lore);
            modes = List.copyOf(modes);
        }

        static BedWars from(ConfigurationSection section) {
            return new BedWars(section.getString("title", ""), section.getString("title-other", ""), section.getInt("rows", 6),
                ConfiguredButton.from(section(section, "back")), ConfiguredButton.from(section(section, "general")), section.getStringList("lore"),
                ConfiguredButton.list(section(section, "modes")), LevelBadges.from(section(section, "level-badges")));
        }

        public String title(Target target) {
            return target.self() ? title : titleOther.replace("{name}", target.name());
        }
    }

    public record Duels(String title, String titleOther, int rows, ConfiguredButton back, List<String> lore, String objective, List<String> more,
                        List<Family> families, ModesPage modes, LevelBadges badges) {

        public Duels {
            lore = List.copyOf(lore);
            more = List.copyOf(more);
            families = List.copyOf(families);
        }

        static Duels from(ConfigurationSection section) {
            List<Family> families = new ArrayList<>();
            ConfigurationSection list = section(section, "families");
            for (String id : list.getKeys(false)) {
                ConfigurationSection family = section(list, id);
                families.add(new Family(ConfiguredButton.from(family), family.getString("name", id), family.getString("objective", ""),
                    ConfiguredButton.list(family.getConfigurationSection("modes"))));
            }
            ConfigurationSection modes = section(section, "modes-page");
            return new Duels(section.getString("title", ""), section.getString("title-other", ""), section.getInt("rows", 5),
                ConfiguredButton.from(section(section, "back")), section.getStringList("lore"), section.getString("objective", ""), section.getStringList("more"),
                families, new ModesPage(modes.getString("title", ""), modes.getString("title-other", ""), modes.getInt("rows", 3),
                    ConfiguredButton.from(section(modes, "back")), modes.getStringList("lore")), LevelBadges.from(section(section, "level-badges")));
        }

        public String title(Target target) {
            return target.self() ? title : titleOther.replace("{name}", target.name());
        }

        public Optional<Family> family(String id) {
            return families.stream().filter(family -> family.button().id().equals(id)).findFirst();
        }
    }

    public record Family(ConfiguredButton button, String name, String objective, List<ConfiguredButton> modes) {

        public Family {
            modes = List.copyOf(modes);
        }

        public boolean opens() {
            return modes.size() > 1;
        }
    }

    public record ModesPage(String title, String titleOther, int rows, ConfiguredButton back, List<String> lore) {

        public ModesPage {
            lore = List.copyOf(lore);
        }

        public String title(Target target, String family) {
            return (target.self() ? title : titleOther.replace("{name}", target.name())).replace("{family}", family);
        }
    }

    private static ConfigurationSection section(ConfigurationSection parent, String path) {
        return Objects.requireNonNull(parent.getConfigurationSection(path), "Missing configuration section " + parent.getCurrentPath() + "." + path);
    }
}
