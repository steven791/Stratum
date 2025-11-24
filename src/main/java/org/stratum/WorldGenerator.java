package org.stratum;

public class WorldGenerator {

    public static void generate(Chunk chunk) {
        for (int x = 0; x < Chunk.CHUNK_SIZE; x++) {
            for (int z = 0; z < Chunk.CHUNK_SIZE; z++) {
                // Bedrock at bottom
                chunk.setBlock(x, Chunk.MIN_Y, z, BlockRegistry.BEDROCK);

                // Dirt layers
                for (int y = Chunk.MIN_Y + 1; y < 0; y++) {
                    chunk.setBlock(x, y, z, BlockRegistry.DIRT);
                }

                // Grass on top
                chunk.setBlock(x, 0, z, BlockRegistry.GRASS);
            }
        }
    }
}
