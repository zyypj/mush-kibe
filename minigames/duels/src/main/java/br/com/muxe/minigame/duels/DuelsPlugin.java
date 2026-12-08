package br.com.muxe.minigame.duels;

import br.com.muxe.minigame.duels.bootstrap.DuelsBootstrap;
import java.util.logging.Level;
import org.bukkit.plugin.java.JavaPlugin;

public final class DuelsPlugin extends JavaPlugin {

    private DuelsBootstrap bootstrap;

    @Override
    public void onEnable() {
        try {
            bootstrap = new DuelsBootstrap(this);
            bootstrap.enable();
        } catch (RuntimeException exception) {
            getLogger().log(Level.SEVERE, "Muxe-Duels failed to start", exception);
            getServer().getPluginManager().disablePlugin(this);
        }
    }

    @Override
    public void onDisable() {
        if (bootstrap != null) {
            bootstrap.disable();
        }
    }
}
