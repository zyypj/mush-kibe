package br.com.muxe.core.bukkit.spectate;

import br.com.muxe.core.common.network.spectate.SpectateStatus;
import java.util.UUID;

@FunctionalInterface
public interface Spectatable {

    Spectatable NOTHING = (viewer, target, bypass, here) -> SpectateStatus.NOT_PLAYING;

    SpectateStatus prepare(UUID viewer, String target, boolean bypass, boolean here);
}
