package br.com.muxe.core.bukkit.config;

import java.util.List;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

public final class PluginConfig {

    private PluginConfig() {
    }

    public static FileConfiguration load(JavaPlugin plugin) {
        return load(plugin, List.of());
    }

    public static FileConfiguration load(JavaPlugin plugin, List<ConfigMigration> migrations) {
        plugin.saveDefaultConfig();
        plugin.getConfig().options().copyDefaults(true);
        migrate(plugin.getConfig(), migrations);
        plugin.saveConfig();
        plugin.reloadConfig();
        return plugin.getConfig();
    }

    public static int migrate(ConfigurationSection config, List<ConfigMigration> migrations) {
        int changed = 0;
        for (ConfigMigration migration : migrations) {
            if (migration.apply(config)) {
                changed++;
            }
        }
        return changed;
    }

    public static YamlConfiguration completed(YamlConfiguration onDisk) throws InvalidConfigurationException {
        onDisk.options().copyDefaults(true);
        YamlConfiguration completed = new YamlConfiguration();
        completed.loadFromString(onDisk.saveToString());
        return completed;
    }
}
