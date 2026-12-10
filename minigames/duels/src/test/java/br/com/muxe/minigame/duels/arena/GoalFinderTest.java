package br.com.muxe.minigame.duels.arena;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.muxe.minigame.engine.setup.Point;
import br.com.muxe.minigame.engine.team.TeamColor;
import br.com.muxe.minigame.engine.world.map.ChunkData;
import br.com.muxe.minigame.engine.world.map.MapTemplate;
import br.com.muxe.minigame.engine.world.map.SectionData;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class GoalFinderTest {

    private static final int PORTAL_Y = 93;
    private static final Map<TeamColor, Point> SPAWNS = Map.of(
        TeamColor.AZUL, new Point(41.5, 105, 8.5, 90, 0),
        TeamColor.VERMELHO, new Point(-24.5, 105, 8.5, 270, 0));

    @Test
    void everyPortalHoleBecomesTheGoalOfTheNearestTeamWithItsLabelAbove() {
        List<Point> portals = new ArrayList<>();
        portals.addAll(hole(-22, 7));
        portals.addAll(hole(36, 7));

        Map<TeamColor, BridgeGoal> goals = GoalFinder.find(template(portals), SPAWNS);

        assertThat(goals).containsOnlyKeys(TeamColor.AZUL, TeamColor.VERMELHO);
        assertThat(goals.get(TeamColor.AZUL).region()).isEqualTo(new Region(36, PORTAL_Y - 3, 7, 38, PORTAL_Y, 9));
        assertThat(goals.get(TeamColor.AZUL).label()).isEqualTo(new Point(37.5, PORTAL_Y + 3.3, 8.5, 0, 0));
        assertThat(goals.get(TeamColor.VERMELHO).region()).isEqualTo(new Region(-22, PORTAL_Y - 3, 7, -20, PORTAL_Y, 9));
        assertThat(goals.get(TeamColor.VERMELHO).label()).isEqualTo(new Point(-20.5, PORTAL_Y + 3.3, 8.5, 0, 0));
    }

    @Test
    void aTeamKeepsOnlyItsNearestHoleAndAMapWithoutPortalsHasNoGoals() {
        List<Point> portals = new ArrayList<>(hole(36, 7));
        portals.addAll(hole(10, 7));

        Map<TeamColor, BridgeGoal> goals = GoalFinder.assign(portals, Map.of(TeamColor.AZUL, SPAWNS.get(TeamColor.AZUL)));

        assertThat(goals.get(TeamColor.AZUL).region().minX()).isEqualTo(36);
        assertThat(GoalFinder.find(MapTemplate.empty(), SPAWNS)).isEmpty();
        assertThat(GoalFinder.assign(hole(36, 7), Map.of())).isEmpty();
    }

    private static List<Point> hole(int minX, int minZ) {
        List<Point> blocks = new ArrayList<>();
        for (int x = minX; x < minX + 3; x++) {
            for (int z = minZ; z < minZ + 3; z++) {
                blocks.add(Point.block(x, PORTAL_Y, z));
            }
        }
        return blocks;
    }

    private static MapTemplate template(List<Point> portals) {
        Map<Long, char[]> sections = new HashMap<>();
        for (Point portal : portals) {
            int chunkX = Math.floorDiv(portal.blockX(), 16);
            int chunkZ = Math.floorDiv(portal.blockZ(), 16);
            char[] blocks = sections.computeIfAbsent(ChunkData.key(chunkX, chunkZ), key -> new char[SectionData.BLOCKS]);
            blocks[SectionData.index(portal.blockX(), portal.blockY(), portal.blockZ())] = SectionData.block(GoalFinder.END_PORTAL, 0);
        }
        MapTemplate.Builder builder = MapTemplate.builder();
        sections.forEach((key, blocks) -> builder.put(new ChunkData(ChunkData.keyX(key), ChunkData.keyZ(key),
            List.of(new SectionData(PORTAL_Y / 16, blocks, new byte[SectionData.NIBBLES], new byte[SectionData.NIBBLES])),
            new byte[ChunkData.COLUMNS], new int[ChunkData.COLUMNS], List.of())));
        return builder.build();
    }
}
