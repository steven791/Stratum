package org.stratum;

public class Chunk {
    public static final int CHUNK_SIZE = 16;
    public static final int MIN_Y = -64;
    public static final int MAX_Y = 320;
    public static final int CHUNK_HEIGHT = MAX_Y - MIN_Y;

    private final int chunkX;
    private final int chunkZ;

    private final byte[] blocks;
    private Mesh mesh;
    private boolean dirty = true;

    public Chunk(int chunkX, int chunkZ) {
        this.chunkX = chunkX;
        this.chunkZ = chunkZ;
        this.blocks = new byte[CHUNK_SIZE * CHUNK_HEIGHT * CHUNK_SIZE];
    }

    private int getIndex(int x, int y, int z) {
        int localY = y - MIN_Y;
        return x + (z * CHUNK_SIZE) + (localY * CHUNK_SIZE * CHUNK_SIZE);
    }

    private boolean isValid(int x, int y, int z) {
        return x >= 0 && x < CHUNK_SIZE &&
                y >= MIN_Y && y < MAX_Y &&
                z >= 0 && z < CHUNK_SIZE;
    }

    public byte getBlock(int x, int y, int z) {
        if (!isValid(x, y, z))
            return BlockRegistry.AIR;
        return blocks[getIndex(x, y, z)];
    }

    public void setBlock(int x, int y, int z, byte blockId) {
        if (!isValid(x, y, z))
            return;
        byte old = blocks[getIndex(x, y, z)];
        if (old != blockId) {
            blocks[getIndex(x, y, z)] = blockId;
            dirty = true;
        }
    }

    public void rebuildMesh() {
        if (mesh != null) {
            mesh.cleanup();
        }
        mesh = BlockMesher.generateMesh(this);
        dirty = false;
    }

    public void render() {
        if (dirty) {
            rebuildMesh();
        }
        if (mesh != null) {
            mesh.render();
        }
    }

    public void cleanup() {
        if (mesh != null) {
            mesh.cleanup();
        }
    }

    public int getChunkX() {
        return chunkX;
    }

    public int getChunkZ() {
        return chunkZ;
    }
}