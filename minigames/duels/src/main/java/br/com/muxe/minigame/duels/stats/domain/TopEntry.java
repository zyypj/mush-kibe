package br.com.muxe.minigame.duels.stats.domain;

import java.util.UUID;

public record TopEntry(int position, UUID playerId, String name, long value) {
}
