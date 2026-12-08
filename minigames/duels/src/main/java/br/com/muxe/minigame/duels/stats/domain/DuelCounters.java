package br.com.muxe.minigame.duels.stats.domain;

public record DuelCounters(long games, long wins, long losses, long kills, long deaths, long goals, long winstreak, long bestWinstreak, long xp) {

    public static final DuelCounters ZERO = new DuelCounters(0, 0, 0, 0, 0, 0, 0, 0, 0);

    public DuelCounters plus(DuelOutcome outcome) {
        long streak = switch (outcome.result()) {
            case WIN -> winstreak + 1;
            case LOSS -> 0;
            case DRAW -> winstreak;
        };
        return new DuelCounters(
            games + 1,
            wins + (outcome.result() == DuelResult.WIN ? 1 : 0),
            losses + (outcome.result() == DuelResult.LOSS ? 1 : 0),
            kills + outcome.kills(),
            deaths + outcome.deaths(),
            goals + outcome.goals(),
            streak,
            Math.max(bestWinstreak, streak),
            xp + outcome.xp()
        );
    }

    public DuelCounters plusXp(long added) {
        return new DuelCounters(games, wins, losses, kills, deaths, goals, winstreak, bestWinstreak, xp + added);
    }
}
