package br.com.muxe.minigame.duels.arena;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.muxe.minigame.engine.setup.Point;
import br.com.muxe.minigame.engine.world.map.ChunkData;
import br.com.muxe.minigame.engine.world.map.MapTemplate;
import br.com.muxe.minigame.engine.world.map.SectionData;
import java.util.List;
import org.junit.jupiter.api.Test;

class GoldFinderTest {

    private static final List<Point> SPAWNS = List.of(new Point(8.5, 37, -4.5, 0, 0), new Point(8.5, 37, 21.5, 180, 0));

    @Test
    void theGoldBlockNearestToTheMiddleOfTheSpawnsIsTheCentreOfTheArena() {
        assertThat(GoldFinder.find(map(Point.block(1, 36, 1), Point.block(8, 36, 8)), SPAWNS)).contains(Point.block(8, 36, 8));
    }

    @Test
    void aMapWithoutGoldOrWithoutSpawnsHasNoCentre() {
        assertThat(GoldFinder.find(MapTemplate.empty(), SPAWNS)).isEmpty();
        assertThat(GoldFinder.find(map(Point.block(8, 36, 8)), List.of())).isEmpty();
    }

    private static MapTemplate map(Point... gold) {
        char[] blocks = new char[SectionData.BLOCKS];
        for (Point block : gold) {
            blocks[SectionData.index(block.blockX(), block.blockY(), block.blockZ())] = SectionData.block(GoldFinder.GOLD_BLOCK, 0);
        }
        return MapTemplate.builder().put(new ChunkData(0, 0, List.of(new SectionData(2, blocks, new byte[SectionData.NIBBLES], new byte[SectionData.NIBBLES])),
            new byte[ChunkData.COLUMNS], new int[ChunkData.COLUMNS], List.of())).build();
    }
}
