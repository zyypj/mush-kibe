package br.com.muxe.core.bukkit.title;

import br.com.muxe.core.bukkit.item.ItemBuilder;
import br.com.muxe.core.bukkit.menu.button.ConfiguredButton;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import org.bukkit.configuration.ConfigurationSection;

public record TitleSettings(TitleFormats formats, List<TitleCategory> categories, Main main, Page page) {

    public static final String SECTION = "titles";
    public static final String MAIN_MENU = "menus.titles";
    public static final String PAGE_MENU = "menus.title-page";

    public TitleSettings {
        Objects.requireNonNull(formats, "formats");
        categories = List.copyOf(categories);
        Objects.requireNonNull(main, "main");
        Objects.requireNonNull(page, "page");
    }

    public static TitleSettings from(ConfigurationSection root) {
        ConfigurationSection titles = section(root, SECTION);
        TitleFormats formats = formats(titles);
        List<TitleCategory> categories = new ArrayList<>();
        ConfigurationSection categorySection = section(titles, "categories");
        for (String id : categorySection.getKeys(false)) {
            ConfigurationSection category = section(categorySection, id);
            List<TitleDefinition> definitions = new ArrayList<>();
            ConfigurationSection titleSection = category.getConfigurationSection("titles");
            for (String titleId : titleSection == null ? Set.<String>of() : titleSection.getKeys(false)) {
                definitions.add(title(titleId, section(titleSection, titleId), formats));
            }
            categories.add(new TitleCategory(id, category.getInt("slot"), ItemBuilder.from(section(category, "item")), definitions));
        }
        return new TitleSettings(formats, categories, Main.from(section(root, MAIN_MENU)), Page.from(section(root, PAGE_MENU)));
    }

    public List<TitleDefinition> all() {
        return categories.stream().flatMap(category -> category.titles().stream()).toList();
    }

    public Optional<TitleDefinition> title(String id) {
        return all().stream().filter(title -> title.id().equals(id)).findFirst();
    }

    public Optional<TitleCategory> category(String id) {
        return categories.stream().filter(category -> category.id().equals(id)).findFirst();
    }

    private static TitleFormats formats(ConfigurationSection titles) {
        List<TitleFormats.PingColor> colors = new ArrayList<>();
        for (String entry : titles.getStringList("ping-colors")) {
            int separator = entry.indexOf(':');
            if (separator > 0) {
                colors.add(new TitleFormats.PingColor(Integer.parseInt(entry.substring(0, separator).trim()), entry.substring(separator + 1).trim()));
            }
        }
        return new TitleFormats(titles.getString("ping", "{color}{ping}ms"), colors, titles.getString("ping-worst", "&c"), titles.getString("hour", "{hours} hora"),
            titles.getString("hours", "{hours} horas"), titles.getString("no-clan", "&7..."), titles.getString("no-medal", "&7..."), titles.getDouble("height", 2.09375));
    }

    private static TitleDefinition title(String id, ConfigurationSection section, TitleFormats formats) {
        String animation = section.getString("animation");
        List<List<String>> frames = animation == null ? List.of() : TitleAnimations.bundled(animation);
        return new TitleDefinition(id, section.getInt("slot"), ItemBuilder.from(section(section, "item")),
            TitleAccess.parse(section.getString("access", "everyone")), Optional.ofNullable(section.getString("text")), section.getString("preview", ""), frames,
            section.getInt("frame-ticks", 4), section.getDouble("height", formats.height()), section.getDouble("spacing", 0.23));
    }

    static ConfigurationSection section(ConfigurationSection parent, String path) {
        return Objects.requireNonNull(parent.getConfigurationSection(path), "Missing configuration section " + parent.getCurrentPath() + "." + path);
    }

    public record Main(String title, int rows, List<String> categoryLore, ConfiguredButton back, Toggle ownTitle) {

        public Main {
            Objects.requireNonNull(title, "title");
            categoryLore = List.copyOf(categoryLore);
            Objects.requireNonNull(back, "back");
            Objects.requireNonNull(ownTitle, "ownTitle");
        }

        static Main from(ConfigurationSection section) {
            return new Main(section.getString("title", "Títulos"), section.getInt("rows", 5), section.getStringList("category-lore"),
                ConfiguredButton.from(section(section, "back")), Toggle.from(section(section, "own-title")));
        }
    }

    public record Toggle(int slot, ItemBuilder on, ItemBuilder off, List<String> lore, String enable, String disable) {

        public Toggle {
            Objects.requireNonNull(on, "on");
            Objects.requireNonNull(off, "off");
            lore = List.copyOf(lore);
            Objects.requireNonNull(enable, "enable");
            Objects.requireNonNull(disable, "disable");
        }

        static Toggle from(ConfigurationSection section) {
            return new Toggle(section.getInt("slot"), ItemBuilder.from(section(section, "shown")), ItemBuilder.from(section(section, "hidden")), section.getStringList("lore"),
                section.getString("enable", "&eClique para ativar."), section.getString("disable", "&eClique para desativar."));
        }
    }

    public record Page(String title, int rows, List<Integer> slots, ConfiguredButton previous, ConfiguredButton next, ConfiguredButton back, Texts texts) {

        public Page {
            Objects.requireNonNull(title, "title");
            slots = List.copyOf(slots);
            if (slots.isEmpty()) {
                throw new IllegalArgumentException("The title page needs at least one slot");
            }
            Objects.requireNonNull(previous, "previous");
            Objects.requireNonNull(next, "next");
            Objects.requireNonNull(back, "back");
            Objects.requireNonNull(texts, "texts");
        }

        static Page from(ConfigurationSection section) {
            return new Page(section.getString("title", "Títulos: {category} ({page}/{pages})"), section.getInt("rows", 5), section.getIntegerList("slots"),
                ConfiguredButton.from(section(section, "previous")), ConfiguredButton.from(section(section, "next")), ConfiguredButton.from(section(section, "back")),
                Texts.from(section(section, "texts")));
        }
    }

    public record Texts(String previewTitle, String preview, String select, String selected, String locked, Map<TitleAccess, String> access) {

        public Texts {
            Objects.requireNonNull(previewTitle, "previewTitle");
            Objects.requireNonNull(preview, "preview");
            Objects.requireNonNull(select, "select");
            Objects.requireNonNull(selected, "selected");
            Objects.requireNonNull(locked, "locked");
            access = Map.copyOf(access);
        }

        static Texts from(ConfigurationSection section) {
            Map<TitleAccess, String> access = new EnumMap<>(TitleAccess.class);
            ConfigurationSection accessSection = section.getConfigurationSection("access");
            for (TitleAccess tier : TitleAccess.values()) {
                if (accessSection != null && accessSection.isString(tier.key())) {
                    access.put(tier, accessSection.getString(tier.key()));
                }
            }
            return new Texts(section.getString("preview-title", "&7Prévia:"), section.getString("preview", "&f{preview}"),
                section.getString("select", "&eBotão esquerdo: &fSelecionar"), section.getString("selected", "&aSelecionado."),
                section.getString("locked", "&cBloqueado."), access);
        }
    }
}
