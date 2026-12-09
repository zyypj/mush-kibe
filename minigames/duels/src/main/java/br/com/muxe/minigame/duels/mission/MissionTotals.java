package br.com.muxe.minigame.duels.mission;

import java.util.LinkedHashMap;
import java.util.Map;

public final class MissionTotals {

    private static final double SECONDS_PER_MINUTE = 60.0;

    private MissionTotals() {
    }

    public static Map<String, Long> of(String family, Numbers numbers) {
        Map<String, Long> totals = new LinkedHashMap<>();
        long minutes = numbers.over() ? Math.round(numbers.seconds() / SECONDS_PER_MINUTE) : (long) (numbers.seconds() / SECONDS_PER_MINUTE);
        put(totals, DuelsGoal.WINS.id(family), numbers.won() ? 1 : 0);
        put(totals, DuelsGoal.KILLS.id(family), numbers.kills());
        put(totals, DuelsGoal.DAMAGE.id(family), numbers.damage());
        put(totals, DuelsGoal.GOALS.id(family), numbers.goals());
        put(totals, DuelsGoal.BEDS.id(family), numbers.beds());
        put(totals, DuelsGoal.BLOCKS.id(family), numbers.blocks());
        put(totals, DuelsGoal.ARROWS.id(family), numbers.arrows());
        put(totals, DuelsGoal.HITS.id(family), numbers.hits());
        put(totals, DuelsGoal.MINUTES.id(family), minutes);
        put(totals, DuelsGoal.MINUTES.id(DuelsGoal.ANY), minutes);
        if (numbers.over()) {
            put(totals, DuelsGoal.WIN_STREAK.id(DuelsGoal.ANY), numbers.won() ? numbers.streakBefore() + 1 : 0);
        }
        return totals;
    }

    private static void put(Map<String, Long> totals, String goal, long amount) {
        if (amount > 0) {
            totals.put(goal, amount);
        }
    }

    public record Numbers(boolean over, boolean won, long kills, long damage, long goals, long beds, long blocks, long arrows, long hits, long seconds,
                          long streakBefore) {
    }
}
