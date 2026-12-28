package br.com.muxe.minigame.duels.game.blocksumo;

import java.util.Collection;
import java.util.Optional;
import java.util.UUID;

public final class GoldHold {

    private static final int TICKS_PER_SECOND = 20;
    private static final int TICKS_PER_TENTH = 2;

    private final int totalTicks;
    private UUID holder;
    private int ticks;

    public GoldHold(int seconds) {
        this.totalTicks = seconds * TICKS_PER_SECOND;
    }

    public boolean enabled() {
        return totalTicks > 0;
    }

    public boolean tick(Collection<UUID> onGold) {
        if (holder == null || !onGold.contains(holder)) {
            holder = null;
            ticks = 0;
        }
        if (onGold.size() != 1) {
            return false;
        }
        holder = onGold.iterator().next();
        ticks++;
        return true;
    }

    public Optional<UUID> holder() {
        return Optional.ofNullable(holder);
    }

    public int heldTicks() {
        return ticks;
    }

    public boolean won() {
        return enabled() && holder != null && ticks >= totalTicks;
    }

    public String left(String decimalSeparator) {
        int tenths = Math.max(0, totalTicks - ticks) / TICKS_PER_TENTH;
        return tenths / 10 + decimalSeparator + tenths % 10;
    }
}
