package com.app.render;

import com.app.object.AbstractSpaceObject;
import com.app.utility.Matrix4;
import com.app.utility.Vector3D;

public class OrbitCamera {
    private static final double MIN_DISTANCE = 2.0e7;
    private static final double MAX_DISTANCE = 2.0e13;
    // Keeps a followed body inside the frustum: the distance is derived from the
    // body radius so switching focus never loses the object off screen.
    private static final double FRAMING_DISTANCE_FACTOR = 12.0;

    private double yaw = 0.6;
    private double pitch = 0.55;
    private double distance = 9.0e11;
    private Vector3D target = new Vector3D(0, 0, 0);
    private AbstractSpaceObject followedObject;

    public void rotate(double deltaYaw, double deltaPitch) {
        yaw += deltaYaw;
        pitch = Math.max(-1.45, Math.min(1.45, pitch + deltaPitch));
    }

    public void zoom(double factor) {
        distance = clampDistance(distance * factor);
    }

    public void setTarget(Vector3D target) {
        this.target = target;
        this.followedObject = null;
    }

    public void follow(AbstractSpaceObject object) {
        if (object == null) {
            stopFollowing();
            return;
        }
        followedObject = object;
        target = object.getPosition();
        distance = clampDistance(object.getRadius() * FRAMING_DISTANCE_FACTOR);
    }

    public void stopFollowing() {
        if (followedObject != null) {
            target = followedObject.getPosition();
            followedObject = null;
        }
    }

    public boolean isFollowing() {
        return followedObject != null;
    }

    public AbstractSpaceObject getFollowedObject() {
        return followedObject;
    }

    public Vector3D getTarget() {
        return followedObject != null ? followedObject.getPosition() : target;
    }

    public Vector3D getPosition() {
        Vector3D focus = getTarget();
        double horizontal = distance * Math.cos(pitch);
        return new Vector3D(
                focus.getX() + horizontal * Math.sin(yaw),
                focus.getY() + distance * Math.sin(pitch),
                focus.getZ() + horizontal * Math.cos(yaw)
        );
    }

    public Matrix4 getViewMatrix() {
        return Matrix4.lookAt(getPosition(), getTarget(), new Vector3D(0, 1, 0));
    }

    private static double clampDistance(double value) {
        return Math.max(MIN_DISTANCE, Math.min(MAX_DISTANCE, value));
    }
}
