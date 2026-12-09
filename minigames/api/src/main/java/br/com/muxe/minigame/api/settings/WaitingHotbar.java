package br.com.muxe.minigame.api.settings;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import org.bukkit.configuration.ConfigurationSection;

public record WaitingHotbar(Optional<HotbarItem> menu, HotbarItem leave) {

    public WaitingHotbar {
        Objects.requireNonNull(menu, "menu");
        Objects.requireNonNull(leave, "leave");
    }

    public WaitingHotbar(HotbarItem menu, HotbarItem leave) {
        this(Optional.of(menu), leave);
    }

    public static WaitingHotbar from(ConfigurationSection section) {
        Objects.requireNonNull(section, "Missing configuration section hotbar.waiting");
        Optional<HotbarItem> menu = Optional.ofNullable(section.getConfigurationSection("menu")).map(HotbarItem::from);
        return new WaitingHotbar(menu, HotbarItem.from(section.getConfigurationSection("leave")));
    }

    public boolean opensMenu(int slot) {
        return menu.filter(item -> item.slot() == slot).isPresent();
    }

    public List<HotbarItem> items() {
        List<HotbarItem> items = new ArrayList<>();
        menu.ifPresent(items::add);
        items.add(leave);
        return List.copyOf(items);
    }
}
