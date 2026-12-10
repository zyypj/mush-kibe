package br.com.muxe.core.bukkit.play.menu;

import br.com.muxe.core.bukkit.item.ItemBuilder;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import org.bukkit.configuration.ConfigurationSection;

public record PlayButton(int slot, PlayAction action, String mode, String menu, String group, String id, String value, String top, boolean amountPlayers,
                         ItemBuilder item) {

    public PlayButton {
        Objects.requireNonNull(action, "action");
        Objects.requireNonNull(mode, "mode");
        Objects.requireNonNull(menu, "menu");
        Objects.requireNonNull(group, "group");
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(value, "value");
        Objects.requireNonNull(top, "top");
        Objects.requireNonNull(item, "item");
        if (action == PlayAction.MENU && menu.isBlank()) {
            throw new IllegalArgumentException("A menu button needs the menu it opens");
        }
        if (action == PlayAction.GAME && group.isBlank()) {
            throw new IllegalArgumentException("A game button needs the group of its servers");
        }
        if (action == PlayAction.CUSTOM && id.isBlank()) {
            throw new IllegalArgumentException("A custom button needs the id of its action");
        }
    }

    static PlayButton from(ConfigurationSection section, Map<String, Template> templates) {
        Optional<Template> template = Optional.ofNullable(section.getString("template")).map(name -> {
            Template found = templates.get(name);
            if (found == null) {
                throw new IllegalArgumentException("Unknown template '" + name + "' at " + section.getCurrentPath());
            }
            return found;
        });
        ConfigurationSection icon = section.getConfigurationSection("item");
        ItemBuilder item = icon != null ? ItemBuilder.from(icon) : template.flatMap(Template::item)
            .orElseThrow(() -> new IllegalArgumentException("Missing item at " + section.getCurrentPath()));
        if (template.isPresent()) {
            item = template.get().fill(item);
        }
        return new PlayButton(section.getInt("slot"), PlayAction.parse(section.getString("action")), section.getString("mode", ""),
            section.getString("menu", ""), section.getString("group", ""), section.getString("id", ""), section.getString("value", ""),
            section.getString("top", ""), section.getBoolean("amount-players", false), item);
    }

    public String modeOr(Optional<String> context) {
        return mode.isBlank() ? context.orElse("") : mode;
    }

    public record Template(Optional<String> name, List<String> lore, Optional<ItemBuilder> item) {

        static Template from(ConfigurationSection section) {
            return new Template(Optional.ofNullable(section.getString("name")), section.getStringList("lore"),
                section.isSet("material") ? Optional.of(ItemBuilder.from(section)) : Optional.empty());
        }

        ItemBuilder fill(ItemBuilder item) {
            ItemBuilder filled = item;
            if (filled.name() == null && name.isPresent()) {
                filled = filled.name(name.get());
            }
            if (filled.lore().isEmpty() && !lore.isEmpty()) {
                filled = filled.lore(lore);
            }
            return filled;
        }
    }
}
