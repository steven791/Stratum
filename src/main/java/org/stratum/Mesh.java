package org.stratum;

import org.lwjgl.BufferUtils;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.opengl.GL15.*;
import static org.lwjgl.opengl.GL20.*;
import static org.lwjgl.opengl.GL30.*;

public class Mesh {
    private int vaoId;
    private int posVbo, uvVbo, texVbo, normVbo, aoVbo, idxVbo;
    private int vertexCount;

    // Constructor for Blocks (With Normals + AO)
    public Mesh(float[] positions, float[] uvs, float[] texIds, float[] normals, float[] aos, int[] indices) {
        init(positions, uvs, texIds, normals, aos, indices);
    }

    // Constructor for Items (With Normals, No AO)
    public Mesh(float[] positions, float[] uvs, float[] texIds, float[] normals, int[] indices) {
        init(positions, uvs, texIds, normals, null, indices);
    }

    // Constructor for UI (No Normals, No AO)
    public Mesh(float[] positions, float[] uvs, float[] texIds, int[] indices) {
        init(positions, uvs, texIds, null, null, indices);
    }

    private void init(float[] positions, float[] uvs, float[] texIds, float[] normals, float[] aos, int[] indices) {
        vertexCount = indices.length;

        vaoId = glGenVertexArrays();
        glBindVertexArray(vaoId);

        posVbo = storeData(0, 3, positions);
        uvVbo = storeData(1, 2, uvs);
        texVbo = storeData(2, 1, texIds);

        if (normals != null)
            normVbo = storeData(3, 3, normals);

        // 4: Ambient Occlusion
        if (aos != null)
            aoVbo = storeData(4, 1, aos);

        idxVbo = glGenBuffers();
        glBindBuffer(GL_ELEMENT_ARRAY_BUFFER, idxVbo);
        IntBuffer indicesBuffer = BufferUtils.createIntBuffer(indices.length);
        indicesBuffer.put(indices).flip();
        glBufferData(GL_ELEMENT_ARRAY_BUFFER, indicesBuffer, GL_STATIC_DRAW);

        glBindVertexArray(0);
    }

    private int storeData(int attributeNumber, int dimensions, float[] data) {
        int vboId = glGenBuffers();
        glBindBuffer(GL_ARRAY_BUFFER, vboId);
        FloatBuffer buffer = BufferUtils.createFloatBuffer(data.length);
        buffer.put(data).flip();
        glBufferData(GL_ARRAY_BUFFER, buffer, GL_STATIC_DRAW);
        glVertexAttribPointer(attributeNumber, dimensions, GL_FLOAT, false, 0, 0);
        glBindBuffer(GL_ARRAY_BUFFER, 0);
        return vboId;
    }

    public void render() {
        glBindVertexArray(vaoId);
        glEnableVertexAttribArray(0);
        glEnableVertexAttribArray(1);
        glEnableVertexAttribArray(2);
        if (normVbo != 0)
            glEnableVertexAttribArray(3);
        if (aoVbo != 0)
            glEnableVertexAttribArray(4);

        glDrawElements(GL_TRIANGLES, vertexCount, GL_UNSIGNED_INT, 0);

        glDisableVertexAttribArray(0);
        glDisableVertexAttribArray(1);
        glDisableVertexAttribArray(2);
        if (normVbo != 0)
            glDisableVertexAttribArray(3);
        if (aoVbo != 0)
            glDisableVertexAttribArray(4);
        glBindVertexArray(0);
    }

    public void cleanup() {
        glDeleteVertexArrays(vaoId);
        glDeleteBuffers(posVbo);
        glDeleteBuffers(uvVbo);
        glDeleteBuffers(texVbo);
        glDeleteBuffers(idxVbo);
        if (normVbo != 0)
            glDeleteBuffers(normVbo);
        if (aoVbo != 0)
            glDeleteBuffers(aoVbo);
    }
}