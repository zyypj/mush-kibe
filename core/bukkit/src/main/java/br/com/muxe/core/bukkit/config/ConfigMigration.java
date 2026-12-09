package br.com.muxe.core.bukkit.config;

import java.util.Objects;
import org.bukkit.configuration.ConfigurationSection;

public record ConfigMigration(String path, Object from, Object to) {

    public ConfigMigration {
        Objects.requireNonNull(path, "path");
        Objects.requireNonNull(from, "from");
        Objects.requireNonNull(to, "to");
    }

    public boolean apply(ConfigurationSection config) {
        if (!config.isSet(path) || !from.equals(config.get(path))) {
            return false;
        }
        config.set(path, to);
        return true;
    }
}
