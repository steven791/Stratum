package org.stratum;

import org.lwjgl.BufferUtils;
import org.lwjgl.stb.STBTTAlignedQuad;
import org.lwjgl.stb.STBTTBakedChar;
import org.lwjgl.stb.STBTruetype;
import org.lwjgl.system.MemoryStack;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.nio.file.Files;
import java.nio.file.Paths;

import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.opengl.GL30.glBindVertexArray; // Needed to unbind VAOs
import static org.lwjgl.stb.STBTruetype.*;

public class TextRenderer {
    private static final int BITMAP_W = 512;
    private static final int BITMAP_H = 512;
    private static final float FONT_HEIGHT = 24.0f;

    private int fontTexture;
    private STBTTBakedChar.Buffer charData;

    public TextRenderer() {
        try {
            ByteBuffer ttf = loadFont();
            charData = STBTTBakedChar.malloc(96);
            ByteBuffer bitmap = BufferUtils.createByteBuffer(BITMAP_W * BITMAP_H);

            STBTruetype.stbtt_BakeFontBitmap(ttf, FONT_HEIGHT, bitmap, BITMAP_W, BITMAP_H, 32, charData);

            fontTexture = glGenTextures();
            glBindTexture(GL_TEXTURE_2D, fontTexture);
            glTexImage2D(GL_TEXTURE_2D, 0, GL_ALPHA, BITMAP_W, BITMAP_H, 0, GL_ALPHA, GL_UNSIGNED_BYTE, bitmap);
            glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_LINEAR);
            glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_LINEAR);

            System.out.println("Font texture loaded successfully");
        } catch (Exception e) {
            System.err.println("Failed to load font: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private ByteBuffer loadFont() throws IOException {
        // Try to find a font that exists on the system
        String[] fontPaths = {
                "C:/Windows/Fonts/arial.ttf",
                "C:/Windows/Fonts/segoeui.ttf",
                "C:/Windows/Fonts/calibri.ttf",
                "/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf", // Linux fallback
                "/System/Library/Fonts/Helvetica.ttc" // Mac fallback
        };

        for (String path : fontPaths) {
            if (Files.exists(Paths.get(path))) {
                try {
                    byte[] fontData = Files.readAllBytes(Paths.get(path));
                    ByteBuffer buffer = BufferUtils.createByteBuffer(fontData.length);
                    buffer.put(fontData);
                    buffer.flip();
                    System.out.println("Loaded font from: " + path);
                    return buffer;
                } catch (IOException e) {
                    // Continue to next font
                }
            }
        }
        throw new IOException("No suitable font found on system.");
    }

    public void renderText(String text, float x, float y, int windowWidth, int windowHeight, org.joml.Vector4f color) {
        // Safety: Unbind VAO so modern GL doesn't interfere with legacy GL
        glBindVertexArray(0);

        glPushAttrib(GL_ENABLE_BIT | GL_TRANSFORM_BIT | GL_COLOR_BUFFER_BIT);

        // 1. Set up Legacy Projection Matrix (Ortho)
        glMatrixMode(GL_PROJECTION);
        glPushMatrix();
        glLoadIdentity();
        glOrtho(0, windowWidth, windowHeight, 0, -1, 1); // Top-left 0,0

        // 2. Set up ModelView Matrix
        glMatrixMode(GL_MODELVIEW);
        glPushMatrix();
        glLoadIdentity();

        // 3. Render Text
        glEnable(GL_TEXTURE_2D);
        glEnable(GL_BLEND);
        glBlendFunc(GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA);

        glBindTexture(GL_TEXTURE_2D, fontTexture);
        glColor4f(color.x, color.y, color.z, color.w);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            FloatBuffer xBuf = stack.floats(x);
            FloatBuffer yBuf = stack.floats(y);
            STBTTAlignedQuad quad = STBTTAlignedQuad.malloc(stack);

            glBegin(GL_QUADS);
            for (int i = 0; i < text.length(); i++) {
                char c = text.charAt(i);
                if (c < 32 || c >= 128)
                    continue;

                stbtt_GetBakedQuad(charData, BITMAP_W, BITMAP_H, c - 32, xBuf, yBuf, quad, true);

                glTexCoord2f(quad.s0(), quad.t0());
                glVertex2f(quad.x0(), quad.y0());
                glTexCoord2f(quad.s1(), quad.t0());
                glVertex2f(quad.x1(), quad.y0());
                glTexCoord2f(quad.s1(), quad.t1());
                glVertex2f(quad.x1(), quad.y1());
                glTexCoord2f(quad.s0(), quad.t1());
                glVertex2f(quad.x0(), quad.y1());
            }
            glEnd();
        }

        // 4. Restore Matrices and State
        glPopMatrix();
        glMatrixMode(GL_PROJECTION);
        glPopMatrix();
        glMatrixMode(GL_MODELVIEW);

        glPopAttrib();
    }

    public float getTextWidth(String text) {
        float width = 0;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c < 32 || c >= 128)
                continue;
            STBTTBakedChar charInfo = charData.get(c - 32);
            width += charInfo.xadvance();
        }
        return width;
    }

    public void cleanup() {
        if (charData != null)
            charData.free();
        if (fontTexture != 0)
            glDeleteTextures(fontTexture);
    }
}