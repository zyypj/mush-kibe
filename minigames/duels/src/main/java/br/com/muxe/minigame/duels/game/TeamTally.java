package br.com.muxe.minigame.duels.game;

import br.com.muxe.minigame.engine.team.TeamColor;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;

public final class TeamTally {

    private final Map<TeamColor, Integer> values = new EnumMap<>(TeamColor.class);

    public TeamTally(Collection<TeamColor> teams) {
        teams.forEach(team -> values.put(team, 0));
    }

    public int add(TeamColor team, int amount) {
        return values.merge(team, amount, Integer::sum);
    }

    public int of(TeamColor team) {
        return values.getOrDefault(team, 0);
    }

    public Map<TeamColor, Integer> values() {
        return Collections.unmodifiableMap(values);
    }

    public Optional<TeamColor> leader() {
        TeamColor best = null;
        int bestValue = Integer.MIN_VALUE;
        boolean tied = false;
        for (Map.Entry<TeamColor, Integer> entry : values.entrySet()) {
            if (entry.getValue() > bestValue) {
                best = entry.getKey();
                bestValue = entry.getValue();
                tied = false;
            } else if (entry.getValue() == bestValue) {
                tied = true;
            }
        }
        return tied ? Optional.empty() : Optional.ofNullable(best);
    }
}
