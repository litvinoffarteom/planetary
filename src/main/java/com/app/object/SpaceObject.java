package com.app.object;

import com.app.utility.Color;
import com.app.utility.Vector3D;

public class SpaceObject extends AbstractSpaceObject {
    private final Color color;
    private final double orbitRadius; // in meters, 0 for a body that does not orbit the sun

    public SpaceObject(String name, double mass, double radius, Color color) {
        this(name, mass, radius, new Vector3D(0, 0, 0), new Vector3D(0, 0, 0), color, 0.0);
    }

    public SpaceObject(String name, double mass, double radius, Vector3D position, Vector3D velocity, Color color) {
        this(name, mass, radius, position, velocity, color, orbitRadiusOf(position));
    }

    public SpaceObject(String name, double mass, double radius, Vector3D position, Vector3D velocity, Color color,
                       double orbitRadius) {
        super(name, mass, radius, position, velocity, new Vector3D(0, 0, 0));
        this.color = color;
        this.orbitRadius = orbitRadius;
    }

    public Color getColor() {
        return color;
    }

    public double getOrbitRadius() {
        return orbitRadius;
    }

    private static double orbitRadiusOf(Vector3D position) {
        return Math.sqrt(position.getX() * position.getX()
                + position.getY() * position.getY()
                + position.getZ() * position.getZ());
    }
}
