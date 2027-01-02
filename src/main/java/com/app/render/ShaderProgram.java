package com.app.render;

import org.lwjgl.opengl.GL20;

public class ShaderProgram implements AutoCloseable {
    private final int programId;

    public ShaderProgram(String vertexSource, String fragmentSource) {
        int vertexShader = compile(GL20.GL_VERTEX_SHADER, vertexSource);
        int fragmentShader = compile(GL20.GL_FRAGMENT_SHADER, fragmentSource);
        programId = GL20.glCreateProgram();
        GL20.glAttachShader(programId, vertexShader);
        GL20.glAttachShader(programId, fragmentShader);
        GL20.glLinkProgram(programId);
        GL20.glDeleteShader(vertexShader);
        GL20.glDeleteShader(fragmentShader);
        if (GL20.glGetProgrami(programId, GL20.GL_LINK_STATUS) != GL20.GL_TRUE) {
            String log = GL20.glGetProgramInfoLog(programId);
            GL20.glDeleteProgram(programId);
            throw new IllegalStateException("Failed to link shader program: " + log);
        }
    }

    private static int compile(int type, String source) {
        int shader = GL20.glCreateShader(type);
        GL20.glShaderSource(shader, source);
        GL20.glCompileShader(shader);
        if (GL20.glGetShaderi(shader, GL20.GL_COMPILE_STATUS) != GL20.GL_TRUE) {
            String log = GL20.glGetShaderInfoLog(shader);
            GL20.glDeleteShader(shader);
            throw new IllegalStateException("Failed to compile shader: " + log);
        }
        return shader;
    }

    public void use() {
        GL20.glUseProgram(programId);
    }

    public int getUniformLocation(String name) {
        return GL20.glGetUniformLocation(programId, name);
    }

    @Override
    public void close() {
        GL20.glDeleteProgram(programId);
    }
}
