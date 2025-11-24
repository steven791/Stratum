package org.stratum;

import java.util.HashMap;
import java.util.Map;

public class BlockRegistry {
    public record BlockType(byte id, String name, boolean isSolid, boolean isTransparent,
            boolean isBreakable, boolean isGravityAffected, int topTex, int sideTex, int bottomTex) {
    }

    private static final BlockType[] blocks = new BlockType[256];
    private static final Map<String, Byte> nameToId = new HashMap<>();

    public static final byte AIR = 0;
    public static final byte GRASS = 1;
    public static final byte DIRT = 2;
    public static final byte STONE = 3;
    public static final byte SAND = 4;
    public static final byte BEDROCK = 5;

    public static void init() {
        // Air
        register(AIR, "air", false, true, false, false, -1, -1, -1);

        // Grass
        int grassTop = TextureSystem.getTextureId("grass_top");
        int grassSide = TextureSystem.getTextureId("grass_block");
        int dirt = TextureSystem.getTextureId("dirt");
        register(GRASS, "grass", true, false, true, false, grassTop, grassSide, dirt);

        // Dirt
        register(DIRT, "dirt", true, false, true, false, dirt, dirt, dirt);

        // Stone
        int stone = TextureSystem.getTextureId("stone");
        register(STONE, "stone", true, false, true, false, stone, stone, stone);

        // Sand - gravity affected!
        int sand = TextureSystem.getTextureId("sand");
        register(SAND, "sand", true, false, true, true, sand, sand, sand);

        // Bedrock - unbreakable!
        int bedrock = TextureSystem.getTextureId("bedrock");
        register(BEDROCK, "bedrock", true, false, false, false, bedrock, bedrock, bedrock);
    }

    private static void register(byte id, String name, boolean isSolid, boolean isTransparent,
            boolean isBreakable, boolean isGravityAffected, int top, int side, int bottom) {
        blocks[id] = new BlockType(id, name, isSolid, isTransparent, isBreakable, isGravityAffected, top, side,
                bottom);
        nameToId.put(name, id);
    }

    public static BlockType get(byte id) {
        return blocks[id & 0xFF];
    }

    public static byte getId(String name) {
        return nameToId.getOrDefault(name, (byte) 0);
    }
}
