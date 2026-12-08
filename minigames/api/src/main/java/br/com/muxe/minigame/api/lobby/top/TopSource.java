package br.com.muxe.minigame.api.lobby.top;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@FunctionalInterface
public interface TopSource {

    CompletableFuture<List<TopEntry>> load(String category, String mode, String period, int limit);
}
