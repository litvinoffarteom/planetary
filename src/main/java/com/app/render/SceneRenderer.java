package com.app.render;

import com.app.object.SpaceObject;
import com.app.scene.SolarSystemScene;
import com.app.utility.Color;
import com.app.utility.Matrix4;
import com.app.utility.Vector3D;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;
import org.lwjgl.system.MemoryStack;

import java.nio.FloatBuffer;
import java.util.Random;

public class SceneRenderer implements AutoCloseable {
    private static final String BODY_VERTEX_SHADER = """
            #version 330 core
            layout(location = 0) in vec3 aNormal;
            uniform mat4 uProjectionView;
            uniform mat4 uModel;
            out vec3 vNormal;
            void main() {
                vNormal = mat3(uModel) * aNormal;
                gl_Position = uProjectionView * uModel * vec4(aNormal, 1.0);
            }
            """;

    private static final String BODY_FRAGMENT_SHADER = """
            #version 330 core
            in vec3 vNormal;
            uniform vec3 uColor;
            uniform vec3 uLightDirection;
            uniform float uEmissive;
            out vec4 fragColor;
            void main() {
                vec3 normal = normalize(vNormal);
                float diffuse = max(dot(normal, normalize(uLightDirection)), 0.0);
                float ambient = 0.25;
                float brightness = mix(ambient + 0.88 * diffuse, 1.0, uEmissive);
                fragColor = vec4(uColor * brightness, 1.0);
            }
            """;

    private static final String LINE_VERTEX_SHADER = """
            #version 330 core
            layout(location = 0) in vec3 aPosition;
            uniform mat4 uProjectionView;
            void main() {
                gl_Position = uProjectionView * vec4(aPosition, 1.0);
            }
            """;

    private static final String LINE_FRAGMENT_SHADER = """
            #version 330 core
            uniform vec3 uColor;
            out vec4 fragColor;
            void main() {
                fragColor = vec4(uColor, 1.0);
            }
            """;

    private static final int ORBIT_SEGMENTS = 256;
    private static final int STAR_COUNT = 1200;
    private static final double STAR_RADIUS = 1.5e13;
    // Physical radii are tiny compared to orbital distances and span ~300x
    // (Sun vs Mercury). Compress with a fourth root so every body stays visible
    // while keeping the real size ordering (Sun > Jupiter > ... > Mercury).
    private static final double EARTH_RADIUS = 6.371e6;
    private static final double EARTH_VISUAL_RADIUS = 8.0e9;
    private static final double RADIUS_EXPONENT = 0.25;

    private final ShaderProgram bodyShader;
    private final ShaderProgram lineShader;
    private final SphereMesh sphere;
    private final int orbitVao;
    private final int orbitVbo;
    private final int starVao;
    private final int starVbo;
    private final int starCount;

    public SceneRenderer() {
        bodyShader = new ShaderProgram(BODY_VERTEX_SHADER, BODY_FRAGMENT_SHADER);
        lineShader = new ShaderProgram(LINE_VERTEX_SHADER, LINE_FRAGMENT_SHADER);
        sphere = new SphereMesh(48, 24);

        orbitVao = GL30.glGenVertexArrays();
        orbitVbo = GL15.glGenBuffers();
        GL30.glBindVertexArray(orbitVao);
        GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, orbitVbo);
        GL15.glBufferData(GL15.GL_ARRAY_BUFFER, (ORBIT_SEGMENTS + 1) * 3 * Float.BYTES, GL15.GL_DYNAMIC_DRAW);
        GL20.glVertexAttribPointer(0, 3, GL11.GL_FLOAT, false, 3 * Float.BYTES, 0);
        GL20.glEnableVertexAttribArray(0);
        GL30.glBindVertexArray(0);

        Random random = new Random(42);
        starCount = STAR_COUNT;
        float[] stars = new float[STAR_COUNT * 3];
        for (int i = 0; i < STAR_COUNT; i++) {
            double u = random.nextDouble() * 2.0 - 1.0;
            double theta = random.nextDouble() * 2.0 * Math.PI;
            double r = Math.sqrt(1.0 - u * u) * STAR_RADIUS;
            stars[i * 3] = (float) (r * Math.cos(theta));
            stars[i * 3 + 1] = (float) (u * STAR_RADIUS);
            stars[i * 3 + 2] = (float) (r * Math.sin(theta));
        }

        starVao = GL30.glGenVertexArrays();
        starVbo = GL15.glGenBuffers();
        GL30.glBindVertexArray(starVao);
        GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, starVbo);
        try (MemoryStack stack = MemoryStack.stackPush()) {
            FloatBuffer buffer = stack.mallocFloat(stars.length);
            buffer.put(stars).flip();
            GL15.glBufferData(GL15.GL_ARRAY_BUFFER, buffer, GL15.GL_STATIC_DRAW);
        }
        GL20.glVertexAttribPointer(0, 3, GL11.GL_FLOAT, false, 3 * Float.BYTES, 0);
        GL20.glEnableVertexAttribArray(0);
        GL30.glBindVertexArray(0);
    }

    public void render(SolarSystemScene scene, OrbitCamera camera, float aspect) {
        Matrix4 projection = Matrix4.perspective((float) Math.toRadians(50.0), aspect, 1.0e7f, 1.0e14f);
        Matrix4 projectionView = projection.multiply(camera.getViewMatrix());

        GL11.glClearColor(0.02f, 0.03f, 0.07f, 1.0f);
        GL11.glClear(GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT);
        GL11.glEnable(GL11.GL_DEPTH_TEST);

        lineShader.use();
        int linePv = lineShader.getUniformLocation("uProjectionView");
        int lineColor = lineShader.getUniformLocation("uColor");
        try (MemoryStack stack = MemoryStack.stackPush()) {
            FloatBuffer pv = stack.mallocFloat(16);
            projectionView.writeTo(pv);
            GL20.glUniformMatrix4fv(linePv, false, pv);
        }

        drawOrbits(scene, lineColor);
        drawStars(lineColor);
        drawBodies(scene, projectionView);
    }

    private void drawOrbits(SolarSystemScene scene, int colorUniform) {
        Vector3D sunPosition = scene.getSun().getPosition();
        GL20.glUniform3f(colorUniform, Color.ORBIT.getR() * 1.6f, Color.ORBIT.getG() * 1.6f, Color.ORBIT.getB() * 1.6f);
        GL30.glBindVertexArray(orbitVao);
        GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, orbitVbo);

        for (SpaceObject planet : scene.getPlanets()) {
            Vector3D position = planet.getPosition();
            double radius = Math.sqrt(
                    (position.getX() - sunPosition.getX()) * (position.getX() - sunPosition.getX())
                            + (position.getY() - sunPosition.getY()) * (position.getY() - sunPosition.getY())
                            + (position.getZ() - sunPosition.getZ()) * (position.getZ() - sunPosition.getZ())
            );
            if (radius <= 0.0) {
                continue;
            }

            try (MemoryStack stack = MemoryStack.stackPush()) {
                FloatBuffer buffer = stack.mallocFloat((ORBIT_SEGMENTS + 1) * 3);
                for (int i = 0; i <= ORBIT_SEGMENTS; i++) {
                    double angle = 2.0 * Math.PI * i / ORBIT_SEGMENTS;
                    buffer.put((float) (sunPosition.getX() + radius * Math.cos(angle)));
                    buffer.put((float) sunPosition.getY());
                    buffer.put((float) (sunPosition.getZ() + radius * Math.sin(angle)));
                }
                buffer.flip();
                GL15.glBufferSubData(GL15.GL_ARRAY_BUFFER, 0, buffer);
            }
            GL11.glDrawArrays(GL11.GL_LINE_STRIP, 0, ORBIT_SEGMENTS + 1);
        }
        GL30.glBindVertexArray(0);
    }

    private void drawStars(int colorUniform) {
        GL20.glUniform3f(colorUniform, Color.STAR.getR(), Color.STAR.getG(), Color.STAR.getB());
        GL30.glBindVertexArray(starVao);
        GL11.glDrawArrays(GL11.GL_POINTS, 0, starCount);
        GL30.glBindVertexArray(0);
    }

    private void drawBodies(SolarSystemScene scene, Matrix4 projectionView) {
        bodyShader.use();
        int pvUniform = bodyShader.getUniformLocation("uProjectionView");
        int modelUniform = bodyShader.getUniformLocation("uModel");
        int colorUniform = bodyShader.getUniformLocation("uColor");
        int lightUniform = bodyShader.getUniformLocation("uLightDirection");
        int emissiveUniform = bodyShader.getUniformLocation("uEmissive");

        Vector3D sunPosition = scene.getSun().getPosition();
        try (MemoryStack stack = MemoryStack.stackPush()) {
            FloatBuffer pv = stack.mallocFloat(16);
            projectionView.writeTo(pv);
            GL20.glUniformMatrix4fv(pvUniform, false, pv);
        }

        for (SpaceObject object : scene.getObjects()) {
            Vector3D position = object.getPosition();
            Vector3D toSun = new Vector3D(
                    sunPosition.getX() - position.getX(),
                    sunPosition.getY() - position.getY(),
                    sunPosition.getZ() - position.getZ()
            );
            double length = Math.sqrt(toSun.getX() * toSun.getX() + toSun.getY() * toSun.getY() + toSun.getZ() * toSun.getZ());
            if (length == 0.0) {
                toSun = new Vector3D(0, 0, 1);
                length = 1.0;
            }

            Color color = object.getColor();
            GL20.glUniform3f(colorUniform, color.getR(), color.getG(), color.getB());
            GL20.glUniform3f(lightUniform,
                    (float) (toSun.getX() / length),
                    (float) (toSun.getY() / length),
                    (float) (toSun.getZ() / length));
            GL20.glUniform1f(emissiveUniform, color.isEmissive() ? 1.0f : 0.0f);

            double visualRadius = object.getRadius();
            Matrix4 model = Matrix4.identity()
                    .translate((float) position.getX(), (float) position.getY(), (float) position.getZ())
                    .scale((float) visualRadius);
            try (MemoryStack stack = MemoryStack.stackPush()) {
                FloatBuffer modelBuffer = stack.mallocFloat(16);
                model.writeTo(modelBuffer);
                GL20.glUniformMatrix4fv(modelUniform, false, modelBuffer);
            }
            sphere.draw();
        }
    }

    @Override
    public void close() {
        sphere.close();
        GL15.glDeleteBuffers(orbitVbo);
        GL30.glDeleteVertexArrays(orbitVao);
        GL15.glDeleteBuffers(starVbo);
        GL30.glDeleteVertexArrays(starVao);
        lineShader.close();
        bodyShader.close();
    }
}
