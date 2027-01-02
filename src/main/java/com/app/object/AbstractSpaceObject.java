package com.app.object;

import com.app.utility.Constants;
import com.app.utility.Vector3D;

public class AbstractSpaceObject {
    private String name;
    private double mass; // in kilograms
    private double radius; // in meters
    private Vector3D position; // in meters
    private Vector3D velocity; // in meters per second
    private Vector3D acceleration; // in meters per second squared

    public AbstractSpaceObject(String name, double mass, double radius) {
        this.name = name;
        this.mass = mass;
        this.radius = radius;
        this.position = new Vector3D(0, 0, 0);
        this.velocity = new Vector3D(0, 0, 0);
        this.acceleration = new Vector3D(0, 0, 0);
    }

    public AbstractSpaceObject(String name, double mass, double radius, Vector3D position) {
        this.name = name;
        this.mass = mass;
        this.radius = radius;
        this.position = position;
        this.velocity = new Vector3D(0, 0, 0);
        this.acceleration = new Vector3D(0, 0, 0);
    }

    public AbstractSpaceObject(String name, double mass, double radius, Vector3D position, Vector3D velocity, Vector3D acceleration) {
        this.name = name;
        this.mass = mass;
        this.radius = radius;
        this.position = position;
        this.velocity = velocity;
        this.acceleration = acceleration;
    }

    public void applyForce(Vector3D force) {
        // F = m * a => a = F / m
        double ax = force.getX() / mass;
        double ay = force.getY() / mass;
        double az = force.getZ() / mass;
        this.acceleration = new Vector3D(ax, ay, az);
    }

    public void addForce(Vector3D force) {
        // Accumulate acceleration from multiple forces: a += F / m
        double ax = acceleration.getX() + force.getX() / mass;
        double ay = acceleration.getY() + force.getY() / mass;
        double az = acceleration.getZ() + force.getZ() / mass;
        this.acceleration = new Vector3D(ax, ay, az);
    }

    public void update(double deltaTime) {
        // Update velocity: v = v0 + a * dt
        double newVx = velocity.getX() + acceleration.getX() * deltaTime;
        double newVy = velocity.getY() + acceleration.getY() * deltaTime;
        double newVz = velocity.getZ() + acceleration.getZ() * deltaTime;
        this.velocity = new Vector3D(newVx, newVy, newVz);

        // Update position: s = s0 + v * dt
        double newPx = position.getX() + velocity.getX() * deltaTime;
        double newPy = position.getY() + velocity.getY() * deltaTime;
        double newPz = position.getZ() + velocity.getZ() * deltaTime;
        this.position = new Vector3D(newPx, newPy, newPz);
    }

    public void resetAcceleration() {
        this.acceleration = new Vector3D(0, 0, 0);
    }

    public void applyGravitationalForce(AbstractSpaceObject other) {
        // Calculate the gravitational force exerted by another object
        double dx = other.position.getX() - this.position.getX();
        double dy = other.position.getY() - this.position.getY();
        double dz = other.position.getZ() - this.position.getZ();
        double distanceSquared = dx * dx + dy * dy + dz * dz;
        double distance = Math.sqrt(distanceSquared);

        if (distance == 0) {
            return; // Avoid division by zero
        }

        double forceMagnitude = (Constants.GRAVITATIONAL_CONSTANT * this.mass * other.mass) / distanceSquared;

        // Calculate the direction of the force
        double fx = forceMagnitude * (dx / distance);
        double fy = forceMagnitude * (dy / distance);
        double fz = forceMagnitude * (dz / distance);

        // Accumulate the force on this object
        addForce(new Vector3D(fx, fy, fz));
    }

    public Vector3D getVelocity() {
        return velocity;
    }

    public Vector3D getAcceleration() {
        return acceleration;
    }

    public String getName() {
        return name;
    }

    public double getMass() {
        return mass;
    }

    public double getRadius() {
        return radius;
    }
    
    public Vector3D getPosition() {
        return position;
    }
}
