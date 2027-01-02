package com.app.ui;

import com.app.object.AbstractSpaceObject;
import com.app.object.SpaceObject;
import com.app.render.OrbitCamera;
import com.app.scene.SolarSystemScene;
import com.app.utility.Color;
import com.app.utility.Constants;
import com.app.utility.Vector3D;
import imgui.ImGui;
import imgui.ImVec4;
import imgui.flag.ImGuiCond;
import imgui.type.ImBoolean;

import java.util.List;
import java.util.Locale;

/**
 * ImGui front-end for the scene: lets the user switch the camera between every object of the
 * simulation and inspect the physical state of the selected one.
 */
public class SceneMenu {
    private static final int NO_SELECTION = -1;

    private final SolarSystemScene scene;
    private final OrbitCamera camera;
    private final List<SpaceObject> objects;
    private final ImBoolean inspectorVisible = new ImBoolean(true);

    private int selectedIndex = NO_SELECTION;

    public SceneMenu(SolarSystemScene scene, OrbitCamera camera) {
        this.scene = scene;
        this.camera = camera;
        this.objects = scene.getObjects();
        select(indexOf(scene.getEarth()));
    }

    /** Draws the menu bar and the object inspector. Call between {@link ImGuiLayer#newFrame()} and {@link ImGuiLayer#render}. */
    public void draw() {
        drawMenuBar();
        drawInspector();
    }

    /** Focuses the object with the given index, or releases the camera when the index is out of range. */
    public void select(int index) {
        if (index < 0 || index >= objects.size()) {
            selectNone();
            return;
        }
        selectedIndex = index;
        camera.follow(objects.get(index));
    }

    public void selectNext() {
        if (objects.isEmpty()) {
            return;
        }
        select(selectedIndex < 0 ? 0 : (selectedIndex + 1) % objects.size());
    }

    public void selectPrevious() {
        if (objects.isEmpty()) {
            return;
        }
        select(selectedIndex < 0 ? objects.size() - 1 : (selectedIndex - 1 + objects.size()) % objects.size());
    }

    public void selectNone() {
        selectedIndex = NO_SELECTION;
        camera.stopFollowing();
    }

    public void toggleInspector() {
        inspectorVisible.set(!inspectorVisible.get());
    }

    public int getSelectedIndex() {
        return selectedIndex;
    }

    public SpaceObject getSelected() {
        return selectedIndex == NO_SELECTION ? null : objects.get(selectedIndex);
    }

    private void drawMenuBar() {
        if (!ImGui.beginMainMenuBar()) {
            return;
        }

        if (ImGui.beginMenu("Objects")) {
            for (int i = 0; i < objects.size(); i++) {
                SpaceObject object = objects.get(i);
                if (ImGui.menuItem(object.getName(), i == selectedIndex)) {
                    select(i);
                }
            }
            ImGui.separator();
            if (ImGui.menuItem("Free camera", "", !camera.isFollowing())) {
                selectNone();
            }
            ImGui.endMenu();
        }

        if (ImGui.beginMenu("View")) {
            if (ImGui.menuItem("Objects panel", "F1", inspectorVisible.get())) {
                toggleInspector();
            }
            ImGui.endMenu();
        }

        ImGui.separator();
        SpaceObject selected = getSelected();
        ImGui.textDisabled(selected == null ? "Camera: free" : "Focus: " + selected.getName());

        ImGui.endMainMenuBar();
    }

    private void drawInspector() {
        if (!inspectorVisible.get()) {
            return;
        }

        ImGui.setNextWindowPos(12.0f, 40.0f, ImGuiCond.FirstUseEver);
        ImGui.setNextWindowSize(340.0f, 430.0f, ImGuiCond.FirstUseEver);
        if (!ImGui.begin("Objects", inspectorVisible)) {
            ImGui.end();
            return;
        }

        drawSwitcher();
        ImGui.separator();

        SpaceObject selected = getSelected();
        if (selected == null) {
            ImGui.textDisabled("Camera is not following any object.");
        } else {
            drawDetails(selected);
        }

        ImGui.end();
    }

    private void drawSwitcher() {
        String preview = getSelected() == null ? "Free camera" : getSelected().getName();
        ImGui.setNextItemWidth(-1.0f);
        if (ImGui.beginCombo("##focus", preview)) {
            for (int i = 0; i < objects.size(); i++) {
                SpaceObject object = objects.get(i);
                if (ImGui.selectable(object.getName(), i == selectedIndex)) {
                    select(i);
                }
            }
            if (ImGui.selectable("Free camera", selectedIndex == NO_SELECTION)) {
                selectNone();
            }
            ImGui.endCombo();
        }

        float buttonWidth = (ImGui.getContentRegionAvailX() - ImGui.getStyle().getItemSpacingX()) * 0.5f;
        if (ImGui.button("< Prev", buttonWidth, 0.0f)) {
            selectPrevious();
        }
        ImGui.sameLine();
        if (ImGui.button("Next >", buttonWidth, 0.0f)) {
            selectNext();
        }
    }

    private void drawDetails(SpaceObject object) {
        Vector3D position = object.getPosition();
        Vector3D velocity = object.getVelocity();
        Vector3D acceleration = object.getAcceleration();
        Vector3D sunPosition = scene.getSun().getPosition();

        Color color = object.getColor();
        ImGui.colorButton("##color", new ImVec4(color.getR(), color.getG(), color.getB(), 1.0f));
        ImGui.sameLine();
        ImGui.textUnformatted(object.getName());
        if (object.getColor().isEmissive()) {
            ImGui.sameLine();
            ImGui.textDisabled("(emissive)");
        }

        ImGui.separator();
        ImGui.textUnformatted("Mass:  " + formatMass(object.getMass()));
        ImGui.textUnformatted("Radius: " + formatDistance(object.getRadius()));
        if (object.getOrbitRadius() > 0.0) {
            ImGui.textUnformatted("Orbit: " + formatAstronomical(object.getOrbitRadius()));
        }
        if (object != scene.getSun()) {
            ImGui.textUnformatted("Sun distance: " + formatAstronomical(distance(position, sunPosition)));
        }
        ImGui.textUnformatted("Speed: " + formatSpeed(length(velocity)));

        ImGui.separator();
        ImGui.textDisabled("Position (m)");
        ImGui.textUnformatted(formatVector(position));
        ImGui.textDisabled("Velocity (m/s)");
        ImGui.textUnformatted(formatVector(velocity));
        ImGui.textDisabled("Acceleration (m/s^2)");
        ImGui.textUnformatted(formatVector(acceleration));
    }

    private int indexOf(AbstractSpaceObject object) {
        return objects.indexOf(object);
    }

    private static double length(Vector3D vector) {
        return Math.sqrt(vector.getX() * vector.getX()
                + vector.getY() * vector.getY()
                + vector.getZ() * vector.getZ());
    }

    private static double distance(Vector3D a, Vector3D b) {
        double dx = a.getX() - b.getX();
        double dy = a.getY() - b.getY();
        double dz = a.getZ() - b.getZ();
        return Math.sqrt(dx * dx + dy * dy + dz * dz);
    }

    private static String formatVector(Vector3D vector) {
        return String.format(Locale.ROOT, "%.4e, %.4e, %.4e",
                vector.getX(), vector.getY(), vector.getZ());
    }

    private static String formatMass(double kilograms) {
        if (kilograms >= 1.0e27) {
            return String.format(Locale.ROOT, "%.3f solar masses", kilograms / Constants.SOLAR_MASS);
        }
        return String.format(Locale.ROOT, "%.4e kg", kilograms);
    }

    private static String formatDistance(double meters) {
        return String.format(Locale.ROOT, "%,.1f km", meters / 1000.0);
    }

    private static String formatAstronomical(double meters) {
        return String.format(Locale.ROOT, "%.4f au", meters / Constants.ASTRONOMICAL_UNIT);
    }

    private static String formatSpeed(double metersPerSecond) {
        return String.format(Locale.ROOT, "%.3f km/s", metersPerSecond / 1000.0);
    }
}
