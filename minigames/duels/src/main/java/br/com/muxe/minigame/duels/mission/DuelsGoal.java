package br.com.muxe.minigame.duels.mission;

import br.com.muxe.core.common.mission.domain.MissionGoal;
import java.util.Arrays;
import java.util.Locale;
import java.util.Optional;

public enum DuelsGoal {
    WINS(false),
    KILLS(false),
    DAMAGE(false),
    GOALS(false),
    BEDS(false),
    BLOCKS(false),
    ARROWS(false),
    HITS(false),
    MINUTES(false),
    WIN_STREAK(true);

    public static final String ANY = "ANY";

    private static final String SEPARATOR = ":";

    private final boolean best;

    DuelsGoal(boolean best) {
        this.best = best;
    }

    public String id(String scope) {
        return scope.toUpperCase(Locale.ROOT) + SEPARATOR + name();
    }

    public MissionGoal goal(String scope) {
        return new MissionGoal(id(scope), best);
    }

    public static Optional<MissionGoal> find(String id) {
        int split = id.lastIndexOf(SEPARATOR);
        if (split <= 0) {
            return Optional.empty();
        }
        String stat = id.substring(split + 1);
        return Arrays.stream(values()).filter(goal -> goal.name().equals(stat)).findFirst().map(goal -> goal.goal(id.substring(0, split)));
    }

    public static Optional<String> family(String goalId) {
        int split = goalId.lastIndexOf(SEPARATOR);
        if (split <= 0) {
            return Optional.empty();
        }
        String scope = goalId.substring(0, split);
        return scope.equals(ANY) ? Optional.empty() : Optional.of(scope.toLowerCase(Locale.ROOT));
    }
}
