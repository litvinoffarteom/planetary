package com.app.scene;

import com.app.object.SpaceObject;
import com.app.utility.Vector3D;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SolarSystemSceneTest {
    private static double distance(Vector3D a, Vector3D b) {
        double dx = a.getX() - b.getX();
        double dy = a.getY() - b.getY();
        double dz = a.getZ() - b.getZ();
        return Math.sqrt(dx * dx + dy * dy + dz * dz);
    }

    @Test
    void sunIsPartOfSimulatedObjects() {
        SolarSystemScene scene = new SolarSystemScene();

        assertTrue(scene.getObjects().contains(scene.getSun()));
        assertEquals(9, scene.getObjects().size());
        assertEquals(8, scene.getPlanets().size());
        assertFalse(scene.getPlanets().contains(scene.getSun()));
    }

    @Test
    void objectsAreLookedUpByName() {
        SolarSystemScene scene = new SolarSystemScene();

        assertSame(scene.getEarth(), scene.getObject("Earth"));
        assertSame(scene.getSun(), scene.getObject("Sun"));
        assertSame(scene.getObjects().get(1), scene.getObject("Mercury"));
    }

    @Test
    void planetsStayBoundToTheSunWhileSimulating() {
        SolarSystemScene scene = new SolarSystemScene();
        double[] initialRadii = scene.getPlanets().stream()
                .mapToDouble(planet -> distance(planet.getPosition(), scene.getSun().getPosition()))
                .toArray();

        double deltaSeconds = 3.0e6 / 60.0;
        for (int frame = 0; frame < 60 * 60; frame++) {
            scene.update(deltaSeconds);
        }

        for (int i = 0; i < scene.getPlanets().size(); i++) {
            SpaceObject planet = scene.getPlanets().get(i);
            double radius = distance(planet.getPosition(), scene.getSun().getPosition());
            double drift = Math.abs(radius - initialRadii[i]) / initialRadii[i];
            assertTrue(drift < 0.2,
                    planet.getName() + " drifted " + drift + " from its initial orbit radius");
        }
    }
    @Test
    void sunReactsToPlanetsButStaysMuchSlowerThanMercury() {
        SolarSystemScene scene = new SolarSystemScene();
        double deltaSeconds = 3.0e6 / 60.0;

        for (int frame = 0; frame < 60 * 60; frame++) {
            scene.update(deltaSeconds);
        }

        Vector3D sunVelocity = scene.getSun().getVelocity();
        double sunSpeed = Math.sqrt(
                sunVelocity.getX() * sunVelocity.getX()
                        + sunVelocity.getY() * sunVelocity.getY()
                        + sunVelocity.getZ() * sunVelocity.getZ());
        Vector3D mercuryVelocity = scene.getObject("Mercury").getVelocity();
        double mercurySpeed = Math.sqrt(
                mercuryVelocity.getX() * mercuryVelocity.getX()
                        + mercuryVelocity.getY() * mercuryVelocity.getY()
                        + mercuryVelocity.getZ() * mercuryVelocity.getZ());

        assertTrue(sunSpeed > 0.0, "the sun should be accelerated by the planets");
        assertTrue(sunSpeed < mercurySpeed / 100.0,
                "sun speed " + sunSpeed + " m/s should stay far below Mercury's " + mercurySpeed + " m/s");
    }
}
