package br.com.muxe.minigame.duels.game;

public record TimeLimit(int seconds) {

    public boolean over(int elapsed) {
        return seconds > 0 && elapsed >= seconds;
    }

    public int left(int elapsed) {
        return seconds > 0 ? Math.max(0, seconds - elapsed) : 0;
    }
}
