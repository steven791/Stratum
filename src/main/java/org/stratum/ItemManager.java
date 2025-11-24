package org.stratum;

import org.joml.Matrix4f;
import org.joml.Vector3f;
import java.util.*;

public class ItemManager {
    private final List<DroppedItem> items = new ArrayList<>();
    private final Map<Byte, Mesh> itemMeshes = new HashMap<>();
    private final float GRAVITY = 20.0f;
    private final float MERGE_DISTANCE = 1.5f;

    public void spawnItem(float x, float y, float z, byte blockId) {
        if (blockId == BlockRegistry.AIR)
            return;
        float vx = (float) (Math.random() * 2.0 - 1.0) * 2.0f;
        float vy = 4.0f;
        float vz = (float) (Math.random() * 2.0 - 1.0) * 2.0f;
        items.add(new DroppedItem(new Vector3f(x + 0.5f, y + 0.5f, z + 0.5f), new Vector3f(vx, vy, vz), blockId));
    }

    public void update(float dt, World world, Player player) {
        Iterator<DroppedItem> it = items.iterator();
        while (it.hasNext()) {
            DroppedItem item = it.next();
            if (item.isDead) {
                it.remove();
                continue;
            }

            // Pickup Logic
            if (item.age > 0.5f) { // Delay pickup slightly
                float dist = item.position.distance(player.getPosition());
                if (dist < 1.5f) {
                    if (player.getInventory().add(item.blockId, item.count)) {
                        item.isDead = true;
                        continue;
                    }
                }
            }

            item.update(dt);
            item.velocity.y -= GRAVITY * dt;
            item.position.add(item.velocity.x * dt, item.velocity.y * dt, item.velocity.z * dt);

            float feetY = item.position.y - item.scale;
            int bx = (int) Math.floor(item.position.x);
            int by = (int) Math.floor(feetY);
            int bz = (int) Math.floor(item.position.z);

            if (isSolid(world, bx, by, bz)) {
                if (item.velocity.y < 0) {
                    item.position.y = by + 1.0f + item.scale;
                    item.velocity.y = 0;
                    item.onGround = true;
                    item.velocity.x *= 0.9f;
                    item.velocity.z *= 0.9f;
                }
            } else {
                item.onGround = false;
            }

            if (item.onGround) {
                for (DroppedItem other : items) {
                    if (other != item && !other.isDead && other.onGround && other.blockId == item.blockId) {
                        if (item.position.distanceSquared(other.position) < MERGE_DISTANCE * MERGE_DISTANCE) {
                            if (item.count >= other.count) {
                                item.count += other.count;
                                other.isDead = true;
                                item.velocity.y = 2.0f;
                            }
                        }
                    }
                }
            }
        }
    }

    private boolean isSolid(World world, int x, int y, int z) {
        int chunkX = Math.floorDiv(x, Chunk.CHUNK_SIZE);
        int chunkZ = Math.floorDiv(z, Chunk.CHUNK_SIZE);
        Chunk chunk = world.getChunk(chunkX, chunkZ);
        if (chunk == null)
            return false;
        int localX = x - (chunkX * Chunk.CHUNK_SIZE);
        int localZ = z - (chunkZ * Chunk.CHUNK_SIZE);
        byte id = chunk.getBlock(localX, y, localZ);
        return id != BlockRegistry.AIR && BlockRegistry.get(id).isSolid();
    }

    public void render(Camera camera, Shader shader) {
        shader.bind();
        for (DroppedItem item : items) {
            Mesh mesh = getOrCreateMesh(item.blockId);
            if (mesh == null)
                continue;
            Matrix4f model = new Matrix4f();
            float bobOffset = (float) Math.sin(item.age * 3.0f) * 0.1f + 0.1f;
            float rotation = item.age * 50.0f;
            model.translate(item.position.x, item.position.y + bobOffset, item.position.z);
            model.rotate((float) Math.toRadians(rotation), 0, 1, 0);
            model.scale(item.scale);
            shader.setUniform("model", model);
            mesh.render();
        }
    }

    public Mesh getOrCreateMesh(byte blockId) {
        if (itemMeshes.containsKey(blockId))
            return itemMeshes.get(blockId);
        BlockRegistry.BlockType type = BlockRegistry.get(blockId);
        Mesh mesh = generateItemMesh(type);
        itemMeshes.put(blockId, mesh);
        return mesh;
    }

    private Mesh generateItemMesh(BlockRegistry.BlockType type) {
        List<Float> pos = new ArrayList<>();
        List<Float> uvs = new ArrayList<>();
        List<Float> tids = new ArrayList<>();
        List<Float> norms = new ArrayList<>();
        List<Float> aos = new ArrayList<>(); // Added AO
        List<Integer> inds = new ArrayList<>();
        float min = -0.5f, max = 0.5f;
        int offset = 0;

        addFace(pos, uvs, tids, norms, aos, inds, offset, min, max, 0, type.topTex());
        offset += 4;
        addFace(pos, uvs, tids, norms, aos, inds, offset, min, max, 1, type.bottomTex());
        offset += 4;
        addFace(pos, uvs, tids, norms, aos, inds, offset, min, max, 2, type.sideTex());
        offset += 4;
        addFace(pos, uvs, tids, norms, aos, inds, offset, min, max, 3, type.sideTex());
        offset += 4;
        addFace(pos, uvs, tids, norms, aos, inds, offset, min, max, 4, type.sideTex());
        offset += 4;
        addFace(pos, uvs, tids, norms, aos, inds, offset, min, max, 5, type.sideTex());

        return new Mesh(
                listToArray(pos), listToArray(uvs), listToArray(tids), listToArray(norms), listToArray(aos),
                listToIntArray(inds));
    }

    private void addFace(List<Float> pos, List<Float> uvs, List<Float> tids, List<Float> norms, List<Float> aos,
            List<Integer> inds,
            int offset, float min, float max, int face, int texId) {
        float[] v = getFaceVertices(min, max, face);
        for (float f : v)
            pos.add(f);
        uvs.add(0f);
        uvs.add(0f);
        uvs.add(1f);
        uvs.add(0f);
        uvs.add(1f);
        uvs.add(1f);
        uvs.add(0f);
        uvs.add(1f);
        for (int i = 0; i < 4; i++) {
            tids.add((float) texId);
            aos.add(1.0f); // Default AO to 1.0
        }

        float[] n = getFaceNormal(face);
        for (int i = 0; i < 4; i++) {
            norms.add(n[0]);
            norms.add(n[1]);
            norms.add(n[2]);
        }

        inds.add(offset);
        inds.add(offset + 1);
        inds.add(offset + 2);
        inds.add(offset + 2);
        inds.add(offset + 3);
        inds.add(offset);
    }

    private float[] getFaceVertices(float min, float max, int face) {
        switch (face) {
            case 0:
                return new float[] { min, max, max, max, max, max, max, max, min, min, max, min };
            case 1:
                return new float[] { min, min, min, max, min, min, max, min, max, min, min, max };
            case 2:
                return new float[] { max, min, min, min, min, min, min, max, min, max, max, min };
            case 3:
                return new float[] { min, min, max, max, min, max, max, max, max, min, max, max };
            case 4:
                return new float[] { min, min, min, min, min, max, min, max, max, min, max, min };
            case 5:
                return new float[] { max, min, max, max, min, min, max, max, min, max, max, max };
            default:
                return new float[] {};
        }
    }

    private float[] getFaceNormal(int face) {
        switch (face) {
            case 0:
                return new float[] { 0, 1, 0 };
            case 1:
                return new float[] { 0, -1, 0 };
            case 2:
                return new float[] { 0, 0, -1 };
            case 3:
                return new float[] { 0, 0, 1 };
            case 4:
                return new float[] { -1, 0, 0 };
            case 5:
                return new float[] { 1, 0, 0 };
            default:
                return new float[] { 0, 1, 0 };
        }
    }

    private float[] listToArray(List<Float> list) {
        float[] arr = new float[list.size()];
        for (int i = 0; i < list.size(); i++)
            arr[i] = list.get(i);
        return arr;
    }

    private int[] listToIntArray(List<Integer> list) {
        int[] arr = new int[list.size()];
        for (int i = 0; i < list.size(); i++)
            arr[i] = list.get(i);
        return arr;
    }

    public void cleanup() {
        for (Mesh m : itemMeshes.values())
            m.cleanup();
    }
}