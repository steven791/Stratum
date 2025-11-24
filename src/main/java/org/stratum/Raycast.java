package org.stratum;

import org.joml.Vector3f;
import org.joml.Vector3i;

public class Raycast {
    public static class RaycastResult {
        public final Vector3i blockPos;
        public final Vector3i faceNormal;
        public final boolean hit;

        public RaycastResult(boolean hit, Vector3i blockPos, Vector3i faceNormal) {
            this.hit = hit;
            this.blockPos = blockPos;
            this.faceNormal = faceNormal;
        }

        public static RaycastResult miss() {
            return new RaycastResult(false, null, null);
        }
    }

    public static RaycastResult raycast(World world, Vector3f origin, Vector3f direction, float maxDistance) {
        // DDA algorithm for voxel traversal
        Vector3f pos = new Vector3f(origin);
        Vector3f dir = new Vector3f(direction).normalize();

        // Current voxel position
        int x = (int) Math.floor(pos.x);
        int y = (int) Math.floor(pos.y);
        int z = (int) Math.floor(pos.z);

        // Direction to step in (1 or -1)
        int stepX = dir.x > 0 ? 1 : -1;
        int stepY = dir.y > 0 ? 1 : -1;
        int stepZ = dir.z > 0 ? 1 : -1;

        // Distance to next voxel boundary
        float tMaxX = intbound(pos.x, dir.x);
        float tMaxY = intbound(pos.y, dir.y);
        float tMaxZ = intbound(pos.z, dir.z);

        // Distance delta per step
        float tDeltaX = stepX / dir.x;
        float tDeltaY = stepY / dir.y;
        float tDeltaZ = stepZ / dir.z;

        // Face normal of the block we hit
        Vector3i faceNormal = new Vector3i(0, 0, 0);

        float distance = 0;

        while (distance < maxDistance) {
            // Check current block
            if (isBlockSolid(world, x, y, z)) {
                return new RaycastResult(true, new Vector3i(x, y, z), faceNormal);
            }

            // Step to next voxel
            if (tMaxX < tMaxY) {
                if (tMaxX < tMaxZ) {
                    x += stepX;
                    distance = tMaxX;
                    tMaxX += tDeltaX;
                    faceNormal.set(-stepX, 0, 0);
                } else {
                    z += stepZ;
                    distance = tMaxZ;
                    tMaxZ += tDeltaZ;
                    faceNormal.set(0, 0, -stepZ);
                }
            } else {
                if (tMaxY < tMaxZ) {
                    y += stepY;
                    distance = tMaxY;
                    tMaxY += tDeltaY;
                    faceNormal.set(0, -stepY, 0);
                } else {
                    z += stepZ;
                    distance = tMaxZ;
                    tMaxZ += tDeltaZ;
                    faceNormal.set(0, 0, -stepZ);
                }
            }
        }

        return RaycastResult.miss();
    }

    private static float intbound(float s, float ds) {
        if (ds < 0) {
            return intbound(-s, -ds);
        } else {
            s = mod(s, 1);
            return (1 - s) / ds;
        }
    }

    private static float mod(float value, float modulus) {
        return (value % modulus + modulus) % modulus;
    }

    private static boolean isBlockSolid(World world, int x, int y, int z) {
        int chunkX = Math.floorDiv(x, Chunk.CHUNK_SIZE);
        int chunkZ = Math.floorDiv(z, Chunk.CHUNK_SIZE);
        Chunk chunk = world.getChunk(chunkX, chunkZ);

        if (chunk == null)
            return false;

        int localX = x - (chunkX * Chunk.CHUNK_SIZE);
        int localZ = z - (chunkZ * Chunk.CHUNK_SIZE);

        if (y < Chunk.MIN_Y || y >= Chunk.MAX_Y)
            return false;

        byte blockId = chunk.getBlock(localX, y, localZ);

        if (blockId == BlockRegistry.AIR)
            return false;

        BlockRegistry.BlockType type = BlockRegistry.get(blockId);
        return type.isSolid();
    }
}
