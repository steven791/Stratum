package org.stratum;

import org.lwjgl.BufferUtils;

import java.nio.FloatBuffer;
import java.nio.IntBuffer;

import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.opengl.GL15.*;
import static org.lwjgl.opengl.GL20.*;
import static org.lwjgl.opengl.GL30.*;

public class BlockOutlineRenderer {
    private int vao;
    private int vbo;
    private int ebo;

    public BlockOutlineRenderer() {
        createOutlineMesh();
    }

    private void createOutlineMesh() {
        // Create a wireframe cube outline - 8 vertices, 12 edges (24 indices for line
        // list)
        float[] vertices = {
                // Bottom face
                0, 0, 0,
                1, 0, 0,
                1, 0, 1,
                0, 0, 1,
                // Top face
                0, 1, 0,
                1, 1, 0,
                1, 1, 1,
                0, 1, 1
        };

        // Line indices for the 12 edges of a cube
        int[] indices = {
                // Bottom face
                0, 1, 1, 2, 2, 3, 3, 0,
                // Top face
                4, 5, 5, 6, 6, 7, 7, 4,
                // Vertical edges
                0, 4, 1, 5, 2, 6, 3, 7
        };

        vao = glGenVertexArrays();
        glBindVertexArray(vao);

        vbo = glGenBuffers();
        glBindBuffer(GL_ARRAY_BUFFER, vbo);
        FloatBuffer vertexBuffer = BufferUtils.createFloatBuffer(vertices.length);
        vertexBuffer.put(vertices).flip();
        glBufferData(GL_ARRAY_BUFFER, vertexBuffer, GL_STATIC_DRAW);

        ebo = glGenBuffers();
        glBindBuffer(GL_ELEMENT_ARRAY_BUFFER, ebo);
        IntBuffer indexBuffer = BufferUtils.createIntBuffer(indices.length);
        indexBuffer.put(indices).flip();
        glBufferData(GL_ELEMENT_ARRAY_BUFFER, indexBuffer, GL_STATIC_DRAW);

        glVertexAttribPointer(0, 3, GL_FLOAT, false, 3 * Float.BYTES, 0);
        glEnableVertexAttribArray(0);

        glBindVertexArray(0);
    }

    public void render(int face) {
        glBindVertexArray(vao);
        // 4 lines per face * 2 indices per line = 8 indices
        // Offset in bytes = face * 8 * 4 (int size)
        glDrawElements(GL_LINES, 8, GL_UNSIGNED_INT, face * 8 * Integer.BYTES);
        glBindVertexArray(0);
    }

    public void cleanup() {
        glDeleteVertexArrays(vao);
        glDeleteBuffers(vbo);
        glDeleteBuffers(ebo);
    }
}
