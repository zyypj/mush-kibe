package br.com.muxe.minigame.duels.arena;

import br.com.muxe.minigame.engine.setup.Point;
import br.com.muxe.minigame.engine.world.map.ChunkData;
import br.com.muxe.minigame.engine.world.map.MapTemplate;
import br.com.muxe.minigame.engine.world.map.SectionData;
import java.util.ArrayList;
import java.util.List;

public final class BlockFinder {

    private static final int SECTION_HEIGHT = 16;
    private static final int CHUNK_WIDTH = 16;

    private BlockFinder() {
    }

    public static List<Point> find(MapTemplate map, int blockId) {
        List<Point> found = new ArrayList<>();
        if (map == null) {
            return found;
        }
        for (long key : map.keys()) {
            ChunkData chunk = map.chunk(ChunkData.keyX(key), ChunkData.keyZ(key)).orElse(null);
            if (chunk == null) {
                continue;
            }
            for (SectionData section : chunk.sections()) {
                for (int y = 0; y < SECTION_HEIGHT; y++) {
                    for (int z = 0; z < CHUNK_WIDTH; z++) {
                        for (int x = 0; x < CHUNK_WIDTH; x++) {
                            if (section.id(x, y, z) == blockId) {
                                found.add(Point.block(chunk.x() * CHUNK_WIDTH + x, section.y() * SECTION_HEIGHT + y, chunk.z() * CHUNK_WIDTH + z));
                            }
                        }
                    }
                }
            }
        }
        return found;
    }
}
