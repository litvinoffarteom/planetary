package com.app.object;

import com.app.utility.Color;
import com.app.utility.Vector3D;

public class SpaceObject extends AbstractSpaceObject {
    private final Color color;

    public SpaceObject(String name, double mass, double radius, Color color) {
        super(name, mass, radius);
        this.color = color;
    }

    public SpaceObject(String name, double mass, double radius, Vector3D position, Vector3D velocity, Color color) {
        super(name, mass, radius, position, velocity, new Vector3D(0, 0, 0));
        this.color = color;
    }

    public Color getColor() {
        return color;
    }
}
