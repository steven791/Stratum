package org.stratum;

import java.util.ArrayList;
import java.util.List;

public class BlockMesher {

    public static Mesh generateMesh(Chunk chunk) {
        List<Float> positions = new ArrayList<>();
        List<Float> uvs = new ArrayList<>();
        List<Float> texIds = new ArrayList<>();
        List<Integer> indices = new ArrayList<>();

        for (int x = 0; x < Chunk.CHUNK_SIZE; x++) {
            for (int y = Chunk.MIN_Y; y < Chunk.MAX_Y; y++) {
                for (int z = 0; z < Chunk.CHUNK_SIZE; z++) {

                    byte blockId = chunk.getBlock(x, y, z);
                    if (blockId == BlockRegistry.AIR) continue;

                    BlockRegistry.BlockType type = BlockRegistry.get(blockId);

                    // Positions relative to the chunk origin
                    // Note: We use the absolute 'y' because the chunk stores absolute Y coordinates
                    // but the rendering translation in Window.java is (chunkX, 0, chunkZ).
                    float px = x;
                    float py = y;
                    float pz = z;

                    // --- Check Neighbors (Face Culling) ---
                    // If a neighbor is AIR (or transparent), we draw the face.
                    // If a neighbor is SOLID, we hide the face.

                    // TOP (Y + 1)
                    if (shouldRenderFace(chunk, x, y + 1, z)) {
                        addFace(positions, uvs, texIds, indices,
                                px, py + 1, pz,           // Top-Left
                                px, py + 1, pz + 1,       // Bottom-Left
                                px + 1, py + 1, pz + 1,   // Bottom-Right
                                px + 1, py + 1, pz,       // Top-Right
                                type.topTex());
                    }

                    // BOTTOM (Y - 1)
                    if (shouldRenderFace(chunk, x, y - 1, z)) {
                        addFace(positions, uvs, texIds, indices,
                                px, py, pz + 1,
                                px, py, pz,
                                px + 1, py, pz,
                                px + 1, py, pz + 1,
                                type.bottomTex());
                    }

                    // NORTH (Z - 1) - "Back" face in OpenGL usually
                    if (shouldRenderFace(chunk, x, y, z - 1)) {
                        addFace(positions, uvs, texIds, indices,
                                px + 1, py, pz,
                                px, py, pz,
                                px, py + 1, pz,
                                px + 1, py + 1, pz,
                                type.sideTex());
                    }

                    // SOUTH (Z + 1) - "Front" face
                    if (shouldRenderFace(chunk, x, y, z + 1)) {
                        addFace(positions, uvs, texIds, indices,
                                px, py, pz + 1,
                                px + 1, py, pz + 1,
                                px + 1, py + 1, pz + 1,
                                px, py + 1, pz + 1,
                                type.sideTex());
                    }

                    // WEST (X - 1)
                    if (shouldRenderFace(chunk, x - 1, y, z)) {
                        addFace(positions, uvs, texIds, indices,
                                px, py, pz,
                                px, py, pz + 1,
                                px, py + 1, pz + 1,
                                px, py + 1, pz,
                                type.sideTex());
                    }

                    // EAST (X + 1)
                    if (shouldRenderFace(chunk, x + 1, y, z)) {
                        addFace(positions, uvs, texIds, indices,
                                px + 1, py, pz + 1,
                                px + 1, py, pz,
                                px + 1, py + 1, pz,
                                px + 1, py + 1, pz + 1,
                                type.sideTex());
                    }
                }
            }
        }

        return new Mesh(listToArray(positions), listToArray(uvs), listToArray(texIds), listToIntArray(indices));
    }

    private static boolean shouldRenderFace(Chunk chunk, int x, int y, int z) {
        // If it's outside this chunk's bounds, draw it (simple boundary handling)
        // A more advanced engine would check the neighbor chunk!
        if (x < 0 || x >= Chunk.CHUNK_SIZE || z < 0 || z >= Chunk.CHUNK_SIZE || y < Chunk.MIN_Y || y >= Chunk.MAX_Y) {
            return true;
        }

        byte neighborId = chunk.getBlock(x, y, z);
        if (neighborId == BlockRegistry.AIR) return true;

        BlockRegistry.BlockType type = BlockRegistry.get(neighborId);
        return type.isTransparent();
    }

    private static void addFace(List<Float> pos, List<Float> uvs, List<Float> texIds, List<Integer> inds,
                                float x1, float y1, float z1,
                                float x2, float y2, float z2,
                                float x3, float y3, float z3,
                                float x4, float y4, float z4,
                                int textureId) {

        int startIndex = pos.size() / 3;

        // Vertices (4 points for a quad)
        pos.add(x1); pos.add(y1); pos.add(z1);
        pos.add(x2); pos.add(y2); pos.add(z2);
        pos.add(x3); pos.add(y3); pos.add(z3);
        pos.add(x4); pos.add(y4); pos.add(z4);

        // UV Coordinates (Standard mapping)
        uvs.add(0.0f); uvs.add(0.0f); // Bottom-Left (relative to face)
        uvs.add(1.0f); uvs.add(0.0f); // Bottom-Right
        uvs.add(1.0f); uvs.add(1.0f); // Top-Right
        uvs.add(0.0f); uvs.add(1.0f); // Top-Left

        // Texture ID (Same for all 4 verts of the face)
        float tId = (float) textureId;
        texIds.add(tId);
        texIds.add(tId);
        texIds.add(tId);
        texIds.add(tId);

        // Indices (2 triangles to make a quad)
        inds.add(startIndex);
        inds.add(startIndex + 1);
        inds.add(startIndex + 2);
        inds.add(startIndex + 2);
        inds.add(startIndex + 3);
        inds.add(startIndex);
    }

    private static float[] listToArray(List<Float> list) {
        float[] arr = new float[list.size()];
        for (int i = 0; i < list.size(); i++) arr[i] = list.get(i);
        return arr;
    }

    private static int[] listToIntArray(List<Integer> list) {
        int[] arr = new int[list.size()];
        for (int i = 0; i < list.size(); i++) arr[i] = list.get(i);
        return arr;
    }
}