package br.com.muxe.core.bukkit.config;

import java.util.List;

public final class CoreConfigMigrations {

    public static final List<ConfigMigration> ALL = List.of(
        new ConfigMigration("menus.statistics.games.duels.opens", "soon", "duels"));

    private CoreConfigMigrations() {
    }
}
