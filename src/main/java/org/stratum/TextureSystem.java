package org.stratum;

import org.lwjgl.stb.STBImage;
import org.lwjgl.system.MemoryStack;

import java.io.File;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.util.*;
import java.util.stream.Collectors;

import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.opengl.GL12.*;
import static org.lwjgl.opengl.GL13.*;
import static org.lwjgl.opengl.GL30.*;

public class TextureSystem {
    private static int textureArrayId;
    private static int crosshairTextureId;
    private static final Map<String, Integer> textureMap = new HashMap<>();
    private static final int TEXTURE_SIZE = 16;
    private static final String TEXTURE_DIR = "src/main/resources/textures/blocks";
    private static final String CROSSHAIR_PATH = "src/main/resources/textures/ui/crosshair.png";

    public static void init() {
        File dir = new File(TEXTURE_DIR);
        if (!dir.exists() || !dir.isDirectory()) {
            throw new RuntimeException("Texture directory not found: " + dir.getAbsolutePath());
        }

        File[] files = dir.listFiles((d, name) -> name.endsWith(".png"));
        if (files == null || files.length == 0) {
            throw new RuntimeException("No textures found in " + dir.getAbsolutePath());
        }

        // Sort files to ensure consistent ID assignment
        List<File> textureFiles = Arrays.stream(files)
                .sorted(Comparator.comparing(File::getName))
                .collect(Collectors.toList());

        int layerCount = textureFiles.size();
        System.out.println("Loading " + layerCount + " textures...");

        textureArrayId = glGenTextures();
        glActiveTexture(GL_TEXTURE0);
        glBindTexture(GL_TEXTURE_2D_ARRAY, textureArrayId);

        // Allocate storage
        glTexImage3D(GL_TEXTURE_2D_ARRAY, 0, GL_RGBA8, TEXTURE_SIZE, TEXTURE_SIZE, layerCount, 0, GL_RGBA,
                GL_UNSIGNED_BYTE, (ByteBuffer) null);

        // Texture parameters - NEAREST for pixel art
        glTexParameteri(GL_TEXTURE_2D_ARRAY, GL_TEXTURE_MIN_FILTER, GL_NEAREST);
        glTexParameteri(GL_TEXTURE_2D_ARRAY, GL_TEXTURE_MAG_FILTER, GL_NEAREST);
        glTexParameteri(GL_TEXTURE_2D_ARRAY, GL_TEXTURE_WRAP_S, GL_REPEAT);
        glTexParameteri(GL_TEXTURE_2D_ARRAY, GL_TEXTURE_WRAP_T, GL_REPEAT);

        STBImage.stbi_set_flip_vertically_on_load(true);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            IntBuffer w = stack.mallocInt(1);
            IntBuffer h = stack.mallocInt(1);
            IntBuffer channels = stack.mallocInt(1);

            for (int i = 0; i < layerCount; i++) {
                File file = textureFiles.get(i);
                String name = file.getName().replace(".png", "");

                ByteBuffer image = STBImage.stbi_load(file.getAbsolutePath(), w, h, channels, 4);
                if (image == null) {
                    throw new RuntimeException(
                            "Failed to load texture: " + file.getName() + " Reason: " + STBImage.stbi_failure_reason());
                }

                if (w.get(0) != TEXTURE_SIZE || h.get(0) != TEXTURE_SIZE) {
                    throw new RuntimeException(
                            "Texture " + file.getName() + " is not " + TEXTURE_SIZE + "x" + TEXTURE_SIZE);
                }

                glTexSubImage3D(GL_TEXTURE_2D_ARRAY, 0, 0, 0, i, TEXTURE_SIZE, TEXTURE_SIZE, 1, GL_RGBA,
                        GL_UNSIGNED_BYTE, image);
                STBImage.stbi_image_free(image);

                textureMap.put(name, i);
                System.out.println("Loaded texture: " + name + " -> ID " + i);
            }
        }

        glBindTexture(GL_TEXTURE_2D_ARRAY, 0);

        // Load crosshair texture
        loadCrosshair();
    }

    private static void loadCrosshair() {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            IntBuffer w = stack.mallocInt(1);
            IntBuffer h = stack.mallocInt(1);
            IntBuffer channels = stack.mallocInt(1);

            ByteBuffer image = STBImage.stbi_load(CROSSHAIR_PATH, w, h, channels, 4);
            if (image == null) {
                System.err.println("Failed to load crosshair: " + STBImage.stbi_failure_reason());
                return;
            }

            crosshairTextureId = glGenTextures();
            glBindTexture(GL_TEXTURE_2D, crosshairTextureId);
            glTexImage2D(GL_TEXTURE_2D, 0, GL_RGBA, w.get(0), h.get(0), 0, GL_RGBA, GL_UNSIGNED_BYTE, image);

            glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_NEAREST);
            glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_NEAREST);
            glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_S, GL_CLAMP_TO_EDGE);
            glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_T, GL_CLAMP_TO_EDGE);

            STBImage.stbi_image_free(image);
            glBindTexture(GL_TEXTURE_2D, 0);

            System.out.println("Loaded crosshair texture: " + w.get(0) + "x" + h.get(0));
        }
    }

    public static void bind() {
        glActiveTexture(GL_TEXTURE0);
        glBindTexture(GL_TEXTURE_2D_ARRAY, textureArrayId);
    }

    public static void bindCrosshair() {
        glActiveTexture(GL_TEXTURE1); // Use texture unit 1 for UI
        glBindTexture(GL_TEXTURE_2D, crosshairTextureId);
    }

    public static int getTextureId(String name) {
        return textureMap.getOrDefault(name, 0); // Default to 0 (usually first loaded texture) if not found
    }

    public static void cleanup() {
        glDeleteTextures(textureArrayId);
        if (crosshairTextureId != 0) {
            glDeleteTextures(crosshairTextureId);
        }
    }
}
