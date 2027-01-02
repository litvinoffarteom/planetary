package com.app.scene;

import com.app.object.AbstractSpaceObject;
import com.app.object.SpaceObject;
import com.app.utility.Color;
import com.app.utility.Constants;
import com.app.utility.Vector3D;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class SolarSystemScene {
    private final List<SpaceObject> objects = new ArrayList<>();
    private final List<SpaceObject> planets = new ArrayList<>();
    private final Map<String, SpaceObject> objectsByName = new LinkedHashMap<>();
    private final SpaceObject sun;

    public SolarSystemScene() {
        sun = new SpaceObject("Sun", Constants.SOLAR_MASS, Constants.SOLAR_RADIUS, Color.SUN);
        register(sun);

        addPlanet("Mercury", 3.301e23, 2.440e6, 0.387, 47.87, Color.MERCURY);
        addPlanet("Venus", 4.867e24, 6.052e6, 0.723, 35.02, Color.VENUS);
        addPlanet("Earth", 5.972e24, 6.371e6, 1.000, 29.78, Color.EARTH);
        addPlanet("Mars", 6.417e23, 3.390e6, 1.524, 24.07, Color.MARS);
        addPlanet("Jupiter", 1.898e27, 6.991e7, 5.204, 13.07, Color.JUPITER);
        addPlanet("Saturn", 5.683e26, 5.823e7, 9.583, 9.68, Color.SATURN);
        addPlanet("Uranus", 8.681e25, 2.536e7, 19.191, 6.80, Color.URANUS);
        addPlanet("Neptune", 1.024e26, 2.462e7, 30.069, 5.43, Color.NEPTUNE);
    }

    private void addPlanet(String name, double mass, double radius, double distanceAu, double orbitalSpeedKmS, Color color) {
        double distance = distanceAu * Constants.ASTRONOMICAL_UNIT;
        double speed = orbitalSpeedKmS * 1000.0;
        SpaceObject planet = new SpaceObject(
                name, mass, radius,
                new Vector3D(distance, 0, 0),
                new Vector3D(0, 0, speed),
                color
        );
        planets.add(planet);
        register(planet);
    }

    private void register(SpaceObject object) {
        objects.add(object);
        objectsByName.put(object.getName(), object);
    }

    public void update(double deltaSeconds) {
        for (AbstractSpaceObject object : objects) {
            object.resetAcceleration();
        }
        for (AbstractSpaceObject object : objects) {
            for (AbstractSpaceObject other : objects) {
                if (object != other) {
                    object.applyGravitationalForce(other);
                }
            }
        }
        for (AbstractSpaceObject object : objects) {
            object.update(deltaSeconds);
        }
    }

    public List<SpaceObject> getObjects() {
        return Collections.unmodifiableList(objects);
    }

    public List<SpaceObject> getPlanets() {
        return Collections.unmodifiableList(planets);
    }

    public SpaceObject getSun() {
        return sun;
    }

    public SpaceObject getEarth() {
        return objectsByName.get("Earth");
    }

    public SpaceObject getObject(String name) {
        return objectsByName.get(name);
    }
}
