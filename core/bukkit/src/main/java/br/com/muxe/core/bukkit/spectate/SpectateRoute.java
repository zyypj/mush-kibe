package br.com.muxe.core.bukkit.spectate;

import br.com.muxe.core.common.network.player.PlayerLocateResponse;

public enum SpectateRoute {
    OFFLINE,
    HERE,
    REMOTE;

    public static SpectateRoute of(String serverId, PlayerLocateResponse located) {
        if (!located.online() || located.serverId() == null) {
            return OFFLINE;
        }
        return located.serverId().equals(serverId) ? HERE : REMOTE;
    }
}
