package br.com.muxe.minigame.duels.stats.domain;

public enum StatsScope {
    FAMILY("familia"),
    MODE("modo");

    private final String id;

    StatsScope(String id) {
        this.id = id;
    }

    public String id() {
        return id;
    }
}
