package com.app;

import com.app.render.OrbitCamera;
import com.app.render.SceneRenderer;
import com.app.scene.SolarSystemScene;
import org.lwjgl.Version;
import org.lwjgl.glfw.GLFWErrorCallback;
import org.lwjgl.opengl.GL;

import static org.lwjgl.glfw.GLFW.*;
import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.system.MemoryUtil.NULL;

public class Main {
    private static final int WIDTH = 1280;
    private static final int HEIGHT = 720;
    private static final double SIMULATION_SECONDS_PER_REAL_SECOND = 3.0e6;

    public static void main(String[] args) {
        System.out.println("LWJGL " + Version.getVersion());

        GLFWErrorCallback.createPrint(System.err).set();

        if (System.getenv("WAYLAND_DISPLAY") != null && System.getenv("DISPLAY") != null) {
            glfwInitHint(GLFW_PLATFORM, GLFW_PLATFORM_X11);
        }

        if (!glfwInit()) {
            throw new IllegalStateException("Unable to initialize GLFW");
        }

        glfwDefaultWindowHints();
        glfwWindowHint(GLFW_VISIBLE, GLFW_FALSE);
        glfwWindowHint(GLFW_RESIZABLE, GLFW_TRUE);
        glfwWindowHint(GLFW_CONTEXT_VERSION_MAJOR, 3);
        glfwWindowHint(GLFW_CONTEXT_VERSION_MINOR, 3);
        glfwWindowHint(GLFW_OPENGL_PROFILE, GLFW_OPENGL_CORE_PROFILE);
        glfwWindowHint(GLFW_OPENGL_FORWARD_COMPAT, GLFW_TRUE);

        long window = glfwCreateWindow(WIDTH, HEIGHT, "Planetary", NULL, NULL);
        if (window == NULL) {
            throw new IllegalStateException("Failed to create GLFW window");
        }

        SolarSystemScene scene = new SolarSystemScene();
        OrbitCamera camera = new OrbitCamera();
        boolean[] dragging = {false};
        double[] lastCursor = {0.0, 0.0};

        // Keys 1-9 attach the camera to a body (1 = Sun, 2 = Mercury, ...), 0 detaches it.
        glfwSetKeyCallback(window, (w, key, scancode, action, mods) -> {
            if (action != GLFW_PRESS) {
                return;
            }
            if (key == GLFW_KEY_ESCAPE) {
                glfwSetWindowShouldClose(w, true);
            } else if (key == GLFW_KEY_0) {
                camera.stopFollowing();
            } else if (key >= GLFW_KEY_1 && key <= GLFW_KEY_9) {
                camera.follow(scene.getObjects().get(key - GLFW_KEY_1));
            }
        });

        glfwSetMouseButtonCallback(window, (w, button, action, mods) -> {
            if (button == GLFW_MOUSE_BUTTON_LEFT) {
                dragging[0] = action == GLFW_PRESS;
            }
        });

        glfwSetCursorPosCallback(window, (w, xpos, ypos) -> {
            if (dragging[0]) {
                camera.rotate(-(xpos - lastCursor[0]) * 0.005, (ypos - lastCursor[1]) * 0.005);
            }
            lastCursor[0] = xpos;
            lastCursor[1] = ypos;
        });

        glfwSetScrollCallback(window, (w, xoffset, yoffset) -> {
            camera.zoom(yoffset > 0 ? 0.9 : 1.1);
        });

        glfwMakeContextCurrent(window);
        glfwSwapInterval(1);
        GL.createCapabilities();
        glfwShowWindow(window);

        SceneRenderer renderer = new SceneRenderer();
        camera.follow(scene.getEarth());

        double lastTime = glfwGetTime();
        while (!glfwWindowShouldClose(window)) {
            double now = glfwGetTime();
            double deltaSeconds = Math.min(now - lastTime, 0.1);
            lastTime = now;

            scene.update(deltaSeconds * SIMULATION_SECONDS_PER_REAL_SECOND);

            int[] framebufferWidth = new int[1];
            int[] framebufferHeight = new int[1];
            glfwGetFramebufferSize(window, framebufferWidth, framebufferHeight);
            glViewport(0, 0, framebufferWidth[0], framebufferHeight[0]);

            float aspect = framebufferHeight[0] > 0
                    ? (float) framebufferWidth[0] / framebufferHeight[0]
                    : 1.0f;
            renderer.render(scene, camera, aspect);

            glfwSwapBuffers(window);
            glfwPollEvents();
        }

        renderer.close();
        glfwDestroyWindow(window);
        glfwTerminate();
        glfwSetErrorCallback(null).free();
    }
}
