package br.com.muxe.minigame.duels.kit;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.MemoryConfiguration;

public record Kit(String id, List<KitItem> armor, Optional<KitItem> fill, Map<Integer, KitItem> items) {

    public static final int MAIN_SLOTS = 27;
    public static final int HOTBAR_START = 36;
    public static final int HOTBAR_END = 44;
    public static final int HOTBAR_SIZE = 9;
    public static final int INVENTORY_SIZE = 36;

    private static final String ARMOR_PIECE = "piece";

    public Kit {
        armor = List.copyOf(armor);
        items = Map.copyOf(new TreeMap<>(items));
        for (int slot : items.keySet()) {
            if (!editable(slot)) {
                throw new IllegalArgumentException("Kit " + id + " has an item in slot " + slot + ", which is not part of the editor");
            }
        }
    }

    public static Kit empty(String id) {
        return new Kit(id, List.of(), Optional.empty(), Map.of());
    }

    public static Kit from(String id, ConfigurationSection section) {
        if (section == null) {
            return empty(id);
        }
        List<KitItem> armor = new ArrayList<>();
        for (Map<?, ?> piece : section.getMapList("armor")) {
            armor.add(KitItem.from(new MemoryConfiguration().createSection(ARMOR_PIECE, piece)));
        }
        ConfigurationSection fillSection = section.getConfigurationSection("fill");
        Map<Integer, KitItem> items = new LinkedHashMap<>();
        ConfigurationSection itemSection = section.getConfigurationSection("items");
        if (itemSection != null) {
            for (String slot : itemSection.getKeys(false)) {
                items.put(Integer.parseInt(slot), KitItem.from(itemSection.getConfigurationSection(slot)));
            }
        }
        return new Kit(id, armor, Optional.ofNullable(fillSection).map(KitItem::from), items);
    }

    public static boolean editable(int slot) {
        return slot >= 0 && slot < MAIN_SLOTS || slot >= HOTBAR_START && slot <= HOTBAR_END;
    }

    public static int inventorySlot(int editorSlot) {
        if (editorSlot >= HOTBAR_START && editorSlot <= HOTBAR_END) {
            return editorSlot - HOTBAR_START;
        }
        if (editorSlot >= 0 && editorSlot < MAIN_SLOTS) {
            return editorSlot + HOTBAR_SIZE;
        }
        throw new IllegalArgumentException("Slot " + editorSlot + " is not part of the kit editor");
    }

    public Map<Integer, KitItem> arranged(KitLayout layout) {
        KitLayout used = layout.fits(items.keySet()) ? layout : KitLayout.DEFAULT;
        Map<Integer, KitItem> arranged = new TreeMap<>();
        if (used.isDefault()) {
            items.forEach((slot, item) -> arranged.put(inventorySlot(slot), item));
        } else {
            used.sources().forEach((slot, source) -> arranged.put(inventorySlot(slot), items.get(source)));
        }
        fill.ifPresent(filler -> {
            for (int slot = 0; slot < INVENTORY_SIZE; slot++) {
                arranged.putIfAbsent(slot, filler);
            }
        });
        return arranged;
    }

    public boolean editable() {
        return !items.isEmpty();
    }
}
