package br.com.muxe.minigame.duels.kit;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import org.bukkit.configuration.ConfigurationSection;

public final class Kits {

    private final Map<String, Kit> kits;

    public Kits(Map<String, Kit> kits) {
        this.kits = Map.copyOf(kits);
    }

    public static Kits from(ConfigurationSection section) {
        Map<String, Kit> kits = new LinkedHashMap<>();
        if (section != null) {
            for (String id : section.getKeys(false)) {
                kits.put(id, Kit.from(id, section.getConfigurationSection(id)));
            }
        }
        return new Kits(kits);
    }

    public Optional<Kit> kit(String id) {
        return Optional.ofNullable(kits.get(id));
    }

    public Kit require(String id) {
        return kit(id).orElseThrow(() -> new IllegalArgumentException("Unknown kit " + id));
    }
}
