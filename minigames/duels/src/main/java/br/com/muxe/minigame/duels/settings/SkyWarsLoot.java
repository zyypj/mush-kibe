package br.com.muxe.minigame.duels.settings;

import br.com.muxe.core.bukkit.item.ItemBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.random.RandomGenerator;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemStack;

public record SkyWarsLoot(int minRolls, int maxRolls, List<Entry> entries) {

    public static final SkyWarsLoot EMPTY = new SkyWarsLoot(0, 0, List.of());

    public SkyWarsLoot {
        entries = List.copyOf(entries);
        if (minRolls < 0 || maxRolls < minRolls) {
            throw new IllegalArgumentException("Sky Wars loot rolls must satisfy 0 <= min <= max");
        }
    }

    public static SkyWarsLoot from(ConfigurationSection section) {
        if (section == null) {
            return EMPTY;
        }
        List<Entry> entries = new ArrayList<>();
        ConfigurationSection items = section.getConfigurationSection("items");
        if (items != null) {
            for (String id : items.getKeys(false)) {
                ConfigurationSection item = items.getConfigurationSection(id);
                entries.add(new Entry(ItemBuilder.from(item), Math.max(1, item.getInt("weight", 1)), Math.max(1, item.getInt("amount-min", item.getInt("amount", 1))),
                    Math.max(1, item.getInt("amount-max", item.getInt("amount", 1)))));
            }
        }
        return new SkyWarsLoot(section.getInt("rolls-min", 0), section.getInt("rolls-max", section.getInt("rolls-min", 0)), entries);
    }

    public List<ItemStack> draw(RandomGenerator random) {
        return picks(random).stream().map(pick -> pick.entry().item().amount(pick.amount()).build()).toList();
    }

    public List<Pick> picks(RandomGenerator random) {
        if (entries.isEmpty()) {
            return List.of();
        }
        int total = entries.stream().mapToInt(Entry::weight).sum();
        int rolls = minRolls + random.nextInt(maxRolls - minRolls + 1);
        List<Pick> picks = new ArrayList<>(rolls);
        for (int roll = 0; roll < rolls; roll++) {
            int chosen = random.nextInt(total);
            for (Entry entry : entries) {
                chosen -= entry.weight();
                if (chosen < 0) {
                    picks.add(new Pick(entry, entry.minAmount() + random.nextInt(Math.max(1, entry.maxAmount() - entry.minAmount() + 1))));
                    break;
                }
            }
        }
        return picks;
    }

    public record Pick(Entry entry, int amount) {
    }

    public record Entry(ItemBuilder item, int weight, int minAmount, int maxAmount) {
    }
}
