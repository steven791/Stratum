package org.stratum;

import java.util.HashMap;
import java.util.Map;

public class World {
    private final Map<Long, Chunk> chunks = new HashMap<>();
    private final int seed;

    public World(int seed) {
        this.seed = seed;
    }

    public Chunk getChunk(int chunkX, int chunkZ) {
        long key = getChunkKey(chunkX, chunkZ);
        return chunks.get(key);
    }

    public Chunk getOrCreateChunk(int chunkX, int chunkZ) {
        long key = getChunkKey(chunkX, chunkZ);
        if (chunks.containsKey(key)) {
            return chunks.get(key);
        }

        Chunk chunk = new Chunk(chunkX, chunkZ);
        WorldGenerator.generate(chunk);
        chunks.put(key, chunk);
        return chunk;
    }

    public void render() {
        for (Chunk chunk : chunks.values()) {
            chunk.render();
        }
    }

    public void cleanup() {
        for (Chunk chunk : chunks.values()) {
            chunk.cleanup();
        }
        chunks.clear();
    }

    private long getChunkKey(int x, int z) {
        return ((long) x << 32) | (z & 0xFFFFFFFFL);
    }

    public void setBlock(int x, int y, int z, byte blockId) {
        int chunkX = Math.floorDiv(x, Chunk.CHUNK_SIZE);
        int chunkZ = Math.floorDiv(z, Chunk.CHUNK_SIZE);

        Chunk chunk = getChunk(chunkX, chunkZ);

        if (chunk != null) {
            int localX = x - (chunkX * Chunk.CHUNK_SIZE);
            int localZ = z - (chunkZ * Chunk.CHUNK_SIZE);

            chunk.setBlock(localX, y, localZ, blockId);
        }
    }
}