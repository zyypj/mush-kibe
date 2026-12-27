package br.com.muxe.minigame.engine.setup.session;

import br.com.muxe.minigame.engine.setup.SetupBlocks;
import br.com.muxe.minigame.engine.world.map.ChunkData;
import br.com.muxe.minigame.engine.world.map.MapTemplate;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

final class MapBlocks implements SetupBlocks {

    private final MapTemplate map;
    private final Map<Long, Optional<ChunkData>> chunks = new HashMap<>();

    MapBlocks(MapTemplate map) {
        this.map = map;
    }

    @Override
    public boolean solid(int x, int y, int z) {
        return chunks.computeIfAbsent(ChunkData.key(x >> 4, z >> 4), key -> map.chunk(x >> 4, z >> 4))
            .flatMap(chunk -> chunk.section(y >> 4))
            .filter(section -> section.id(x & 15, y & 15, z & 15) != 0)
            .isPresent();
    }
}
