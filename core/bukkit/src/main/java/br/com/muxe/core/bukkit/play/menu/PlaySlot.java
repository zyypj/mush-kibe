package br.com.muxe.core.bukkit.play.menu;

import br.com.muxe.core.bukkit.item.ItemBuilder;
import java.util.Objects;
import java.util.Optional;
import org.bukkit.configuration.ConfigurationSection;

public record PlaySlot(int slot, ItemBuilder item) {

    public PlaySlot {
        Objects.requireNonNull(item, "item");
    }

    static PlaySlot from(ConfigurationSection section) {
        return new PlaySlot(section.getInt("slot"), ItemBuilder.from(PlaySettings.required(section, "item")));
    }

    static Optional<PlaySlot> optional(ConfigurationSection parent, String path) {
        ConfigurationSection section = parent.getConfigurationSection(path);
        return section == null ? Optional.empty() : Optional.of(from(section));
    }
}
