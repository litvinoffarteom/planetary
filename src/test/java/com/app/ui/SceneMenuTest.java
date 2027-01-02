package com.app.ui;

import com.app.object.SpaceObject;
import com.app.render.OrbitCamera;
import com.app.scene.SolarSystemScene;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class SceneMenuTest {
    @Test
    void startsFocusedOnEarth() {
        SolarSystemScene scene = new SolarSystemScene();

        SceneMenu menu = new SceneMenu(scene, new OrbitCamera());

        assertSame(scene.getEarth(), menu.getSelected());
    }

    @Test
    void nextVisitsEveryObjectAndWrapsAround() {
        SolarSystemScene scene = new SolarSystemScene();
        SceneMenu menu = new SceneMenu(scene, new OrbitCamera());
        int start = menu.getSelectedIndex();
        Set<String> visited = new LinkedHashSet<>();

        for (int step = 0; step < scene.getObjects().size(); step++) {
            menu.selectNext();
            visited.add(menu.getSelected().getName());
        }

        assertEquals(scene.getObjects().size(), visited.size());
        assertEquals(start, menu.getSelectedIndex());
    }

    @Test
    void previousVisitsEveryObjectAndWrapsAround() {
        SolarSystemScene scene = new SolarSystemScene();
        SceneMenu menu = new SceneMenu(scene, new OrbitCamera());
        int start = menu.getSelectedIndex();
        Set<String> visited = new LinkedHashSet<>();

        for (int step = 0; step < scene.getObjects().size(); step++) {
            menu.selectPrevious();
            visited.add(menu.getSelected().getName());
        }

        assertEquals(scene.getObjects().size(), visited.size());
        assertEquals(start, menu.getSelectedIndex());
    }

    @Test
    void selectingAnyObjectMovesTheCameraToIt() {
        SolarSystemScene scene = new SolarSystemScene();
        OrbitCamera camera = new OrbitCamera();
        SceneMenu menu = new SceneMenu(scene, camera);

        for (int index = 0; index < scene.getObjects().size(); index++) {
            SpaceObject expected = scene.getObjects().get(index);

            menu.select(index);

            assertSame(expected, menu.getSelected());
            assertSame(expected, camera.getFollowedObject());
            assertSame(expected.getPosition(), camera.getTarget());
        }
    }

    @Test
    void selectingAnUnknownIndexReleasesTheCamera() {
        SolarSystemScene scene = new SolarSystemScene();
        OrbitCamera camera = new OrbitCamera();
        SceneMenu menu = new SceneMenu(scene, camera);

        menu.select(scene.getObjects().size());

        assertNull(menu.getSelected());
        assertNull(camera.getFollowedObject());
    }

    @Test
    void clearingTheSelectionKeepsTheCameraWhereItWas() {
        SolarSystemScene scene = new SolarSystemScene();
        OrbitCamera camera = new OrbitCamera();
        SceneMenu menu = new SceneMenu(scene, camera);
        menu.select(0);
        double targetX = camera.getTarget().getX();

        menu.selectNone();

        assertNull(menu.getSelected());
        assertNull(camera.getFollowedObject());
        assertEquals(targetX, camera.getTarget().getX());
    }
}
