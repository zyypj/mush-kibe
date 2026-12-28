package br.com.muxe.minigame.duels.kit;

import br.com.muxe.core.bukkit.item.ItemBuilder;
import java.util.List;
import org.bukkit.configuration.ConfigurationSection;

public record ArenaItems(List<ItemBuilder> bonus, List<ItemBuilder> special) {

    public ArenaItems {
        bonus = List.copyOf(bonus);
        special = List.copyOf(special);
    }

    public static ArenaItems from(ConfigurationSection section) {
        return section == null ? new ArenaItems(List.of(), List.of())
            : new ArenaItems(items(section.getConfigurationSection("bonus")), items(section.getConfigurationSection("special")));
    }

    private static List<ItemBuilder> items(ConfigurationSection section) {
        return section == null ? List.of()
            : section.getKeys(false).stream().map(section::getConfigurationSection).map(ItemBuilder::from).toList();
    }
}
