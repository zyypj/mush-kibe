package br.com.muxe.minigame.duels.game;

import br.com.muxe.minigame.engine.team.TeamColor;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public final class ScoreOrder {

    private ScoreOrder() {
    }

    public static List<TeamColor> of(Collection<TeamColor> teams, List<String> order) {
        List<TeamColor> sorted = new ArrayList<>();
        for (String id : order) {
            TeamColor.find(id).filter(teams::contains).filter(team -> !sorted.contains(team)).ifPresent(sorted::add);
        }
        teams.stream().filter(team -> !sorted.contains(team)).forEach(sorted::add);
        return sorted;
    }
}
