package com.app.ui;

import imgui.ImGui;
import imgui.ImGuiIO;
import imgui.gl3.ImGuiImplGl3;
import imgui.glfw.ImGuiImplGlfw;

/**
 * Wires Dear ImGui to the application's GLFW window and OpenGL context.
 */
public class ImGuiLayer implements AutoCloseable {
    private final ImGuiImplGlfw imGuiGlfw = new ImGuiImplGlfw();
    private final ImGuiImplGl3 imGuiGl3 = new ImGuiImplGl3();
    private final long window;

    public ImGuiLayer(long window) {
        this.window = window;
    }

    /**
     * Creates the ImGui context and hooks it up to the GLFW window. Must be called while the
     * window's OpenGL context is current.
     */
    public void init() {
        ImGui.createContext();

        ImGuiIO io = ImGui.getIO();
        // Nothing worth persisting between runs, and a stray imgui.ini in the working directory is noise.
        io.setIniFilename(null);
        // Keyboard navigation is deliberately left off: the application keeps Tab, the number row and
        // F-keys for scene shortcuts, and ImGui then only claims the keyboard while a text field or a
        // popup is active (see ImGuiLayer.isKeyboardCaptured).

        imGuiGlfw.init(window, true);
        imGuiGl3.init("#version 330 core");

        ImGui.styleColorsDark();
        ImGui.getStyle().setWindowRounding(6.0f);
        ImGui.getStyle().setFrameRounding(4.0f);
    }

    public void newFrame() {
        imGuiGlfw.newFrame();
        imGuiGl3.newFrame();
        ImGui.newFrame();
    }

    /**
     * Draws the UI recorded since {@link #newFrame()}. ImGui takes its display size from the scene's
     * framebuffer, so the scene has to be rendered first.
     */
    public void render(int framebufferWidth, int framebufferHeight) {
        ImGui.getIO().setDisplaySize(framebufferWidth, framebufferHeight);
        ImGui.render();
        imGuiGl3.renderDrawData(ImGui.getDrawData());
    }

    /** Whether the UI owns the mouse this frame, in which case the camera must ignore it. */
    public boolean isMouseCaptured() {
        return ImGui.getIO().getWantCaptureMouse();
    }

    /**
     * Whether the UI owns the keyboard this frame. Only an active text field claims it, so scene
     * shortcuts keep working while the mouse merely hovers over the UI.
     */
    public boolean isKeyboardCaptured() {
        return ImGui.getIO().getWantCaptureKeyboard();
    }

    @Override
    public void close() {
        imGuiGl3.shutdown();
        imGuiGlfw.shutdown();
        ImGui.destroyContext();
    }
}
