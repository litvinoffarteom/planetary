package com.app.render;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;
import org.lwjgl.system.MemoryStack;

import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.util.ArrayList;
import java.util.List;

public class SphereMesh implements AutoCloseable {
    private final int vao;
    private final int vbo;
    private final int ebo;
    private final int indexCount;

    public SphereMesh(int segments, int rings) {
        List<Float> vertices = new ArrayList<>();
        List<Integer> indices = new ArrayList<>();

        for (int ring = 0; ring <= rings; ring++) {
            float theta = (float) (Math.PI * ring / rings);
            float sinTheta = (float) Math.sin(theta);
            float cosTheta = (float) Math.cos(theta);
            for (int segment = 0; segment <= segments; segment++) {
                float phi = (float) (2.0 * Math.PI * segment / segments);
                float nx = sinTheta * (float) Math.cos(phi);
                float ny = cosTheta;
                float nz = sinTheta * (float) Math.sin(phi);
                vertices.add(nx);
                vertices.add(ny);
                vertices.add(nz);
            }
        }

        int stride = segments + 1;
        for (int ring = 0; ring < rings; ring++) {
            for (int segment = 0; segment < segments; segment++) {
                int first = ring * stride + segment;
                int second = first + stride;
                indices.add(first);
                indices.add(second);
                indices.add(first + 1);
                indices.add(first + 1);
                indices.add(second);
                indices.add(second + 1);
            }
        }

        indexCount = indices.size();

        vao = GL30.glGenVertexArrays();
        GL30.glBindVertexArray(vao);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            FloatBuffer vertexBuffer = stack.mallocFloat(vertices.size());
            for (float value : vertices) {
                vertexBuffer.put(value);
            }
            vertexBuffer.flip();

            IntBuffer indexBuffer = stack.mallocInt(indices.size());
            for (int value : indices) {
                indexBuffer.put(value);
            }
            indexBuffer.flip();

            vbo = GL15.glGenBuffers();
            GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, vbo);
            GL15.glBufferData(GL15.GL_ARRAY_BUFFER, vertexBuffer, GL15.GL_STATIC_DRAW);

            ebo = GL15.glGenBuffers();
            GL15.glBindBuffer(GL15.GL_ELEMENT_ARRAY_BUFFER, ebo);
            GL15.glBufferData(GL15.GL_ELEMENT_ARRAY_BUFFER, indexBuffer, GL15.GL_STATIC_DRAW);
        }

        GL20.glVertexAttribPointer(0, 3, GL11.GL_FLOAT, false, 3 * Float.BYTES, 0);
        GL20.glEnableVertexAttribArray(0);

        GL30.glBindVertexArray(0);
    }

    public void draw() {
        GL30.glBindVertexArray(vao);
        GL11.glDrawElements(GL11.GL_TRIANGLES, indexCount, GL11.GL_UNSIGNED_INT, 0);
        GL30.glBindVertexArray(0);
    }

    @Override
    public void close() {
        GL15.glDeleteBuffers(vbo);
        GL15.glDeleteBuffers(ebo);
        GL30.glDeleteVertexArrays(vao);
    }
}
