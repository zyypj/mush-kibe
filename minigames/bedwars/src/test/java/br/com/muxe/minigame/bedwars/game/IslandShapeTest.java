package br.com.muxe.minigame.bedwars.game;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.muxe.minigame.engine.setup.SetupBlocks;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

class IslandShapeTest {

    @Test
    void theIslandIsTheGroundConnectedToTheSpawnAndNotTheIslandsAcrossTheVoid() {
        Set<String> blocks = new HashSet<>();
        floor(blocks, -60, -35, 19, -31, -12);
        floor(blocks, 0, 10, 19, -5, 5);
        blocks.add(key(-40, 20, -22));
        blocks.add(key(-40, 21, -22));

        IslandShape shape = IslandShape.scan(solid(blocks), scan(-55, 20, -19, 40, List.of())).orElseThrow();

        assertThat(shape.minX()).isEqualTo(-60);
        assertThat(shape.minZ()).isEqualTo(-31);
        assertThat(shape.width()).isEqualTo(26);
        assertThat(shape.depth()).isEqualTo(20);
        assertThat(shape.floor()).isEqualTo(19);
        assertThat(shape.columns()).isEqualTo(26 * 20);
        assertThat(shape.top(0, 0)).isEqualTo(19);
        assertThat(shape.top(20, 9)).isEqualTo(21);
    }

    @Test
    void aBridgeIsSplitHalfwayToTheNextSpawnAndTheScanStopsAtItsRadius() {
        Set<String> blocks = new HashSet<>();
        floor(blocks, -20, 20, 19, 0, 0);

        IslandShape halfway = IslandShape.scan(solid(blocks), scan(-20, 20, 0, 40, List.of(new IslandShape.Spot(20.5, 0.5)))).orElseThrow();
        IslandShape near = IslandShape.scan(solid(blocks), scan(-20, 20, 0, 15, List.of())).orElseThrow();

        assertThat(halfway.minX()).isEqualTo(-20);
        assertThat(halfway.width()).isEqualTo(20);
        assertThat(near.width()).isEqualTo(16);
    }

    @Test
    void aSpawnOverTheVoidHasNoIslandAndTheBlockLimitStopsTheScan() {
        Set<String> blocks = new HashSet<>();
        floor(blocks, 0, 30, 19, 0, 30);

        assertThat(IslandShape.scan(solid(Set.of()), scan(0, 64, 0, 40, List.of()))).isEmpty();
        assertThat(IslandShape.scan(solid(blocks), new IslandShape.Scan(0, 20, 0, 40, List.of(), 10, 8)).orElseThrow().columns()).isLessThanOrEqualTo(10);
    }

    @Test
    void theShapeIsSavedAsTextAndReadBackAndBrokenTextIsIgnored() {
        Set<String> blocks = new HashSet<>();
        floor(blocks, 3, 9, 30, -4, 2);
        blocks.add(key(5, 31, 0));
        IslandShape shape = IslandShape.scan(solid(blocks), scan(5, 31, 0, 40, List.of())).orElseThrow();

        String text = shape.encode();

        assertThat(text).startsWith("1:3:-4:7:7:30:");
        assertThat(IslandShape.decode(text)).contains(shape);
        assertThat(IslandShape.decode(null)).isEmpty();
        assertThat(IslandShape.decode("2:3:-4:7:7:30:AA==")).isEmpty();
        assertThat(IslandShape.decode("1:x:-4:7:7:30:AA==")).isEmpty();
        assertThat(IslandShape.decode("1:3:-4:7:7:30:AA==")).isEmpty();
    }

    @Test
    void theCircleIsTheFallbackForAnArenaSavedBeforeTheDetection() {
        IslandShape circle = IslandShape.circle(10, 64, 10, 3);

        assertThat(circle.columns()).isEqualTo(29);
        assertThat(circle.floor()).isEqualTo(63);
        assertThat(circle.minX()).isEqualTo(7);
    }

    static IslandShape.Scan scan(int x, int y, int z, int radius, List<IslandShape.Spot> others) {
        return new IslandShape.Scan(x, y, z, radius, others, 400_000, 8);
    }

    static void floor(Set<String> blocks, int fromX, int toX, int y, int fromZ, int toZ) {
        for (int x = fromX; x <= toX; x++) {
            for (int z = fromZ; z <= toZ; z++) {
                blocks.add(key(x, y, z));
            }
        }
    }

    static SetupBlocks solid(Set<String> blocks) {
        return (x, y, z) -> blocks.contains(key(x, y, z));
    }

    static String key(int x, int y, int z) {
        return x + "," + y + "," + z;
    }
}
