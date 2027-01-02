package com.app.render;

import com.app.object.AbstractSpaceObject;
import com.app.utility.Vector3D;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OrbitCameraTest {
    private static final double EPS = 1e-3;

    private static void assertVectorEquals(double x, double y, double z, Vector3D actual, double delta) {
        assertEquals(x, actual.getX(), delta);
        assertEquals(y, actual.getY(), delta);
        assertEquals(z, actual.getZ(), delta);
    }

    private static AbstractSpaceObject bodyAt(Vector3D position, Vector3D velocity) {
        return new AbstractSpaceObject("Body", 5.97e24, 6.371e6, position, velocity, new Vector3D(0, 0, 0));
    }

    private static Vector3D offsetFromTarget(OrbitCamera camera) {
        Vector3D position = camera.getPosition();
        Vector3D target = camera.getTarget();
        return new Vector3D(
                position.getX() - target.getX(),
                position.getY() - target.getY(),
                position.getZ() - target.getZ());
    }

    @Test
    void followTracksMovingObject() {
        OrbitCamera camera = new OrbitCamera();
        AbstractSpaceObject body = bodyAt(new Vector3D(0, 0, 0), new Vector3D(0, 0, 1000));

        camera.follow(body);
        assertVectorEquals(0, 0, 0, camera.getTarget(), EPS);
        Vector3D before = camera.getPosition();

        body.update(1.0);

        assertTrue(camera.isFollowing());
        assertVectorEquals(0, 0, 1000, camera.getTarget(), EPS);
        assertVectorEquals(before.getX(), before.getY(), before.getZ() + 1000, camera.getPosition(), EPS);
    }

    @Test
    void followKeepsRelativeOffsetAcrossSeveralUpdates() {
        OrbitCamera camera = new OrbitCamera();
        AbstractSpaceObject body = bodyAt(new Vector3D(-5, 2, 0), new Vector3D(30, -4, 6));
        camera.follow(body);
        Vector3D initialOffset = offsetFromTarget(camera);

        body.update(2.0);
        body.update(2.0);

        assertVectorEquals(115, -14, 24, camera.getTarget(), EPS);
        assertVectorEquals(initialOffset.getX(), initialOffset.getY(), initialOffset.getZ(),
                offsetFromTarget(camera), EPS);
    }

    @Test
    void followFramesObjectWithinZoomLimits() {
        OrbitCamera camera = new OrbitCamera();
        AbstractSpaceObject body = bodyAt(new Vector3D(0, 0, 0), new Vector3D(0, 0, 0));

        camera.follow(body);

        Vector3D position = camera.getPosition();
        double distance = Math.sqrt(
                position.getX() * position.getX()
                        + position.getY() * position.getY()
                        + position.getZ() * position.getZ());
        assertTrue(distance >= 2.0e7, "distance should stay above the minimum zoom");
        assertTrue(distance <= 2.0e13, "distance should stay below the maximum zoom");
        assertTrue(distance > body.getRadius(),
                "camera should sit outside the body's visual radius");
    }

    @Test
    void stopFollowingKeepsLastTargetPosition() {
        OrbitCamera camera = new OrbitCamera();
        AbstractSpaceObject body = bodyAt(new Vector3D(10, 20, 30), new Vector3D(1, 1, 1));
        camera.follow(body);

        camera.stopFollowing();
        body.update(1.0);

        assertFalse(camera.isFollowing());
        assertNull(camera.getFollowedObject());
        assertVectorEquals(10, 20, 30, camera.getTarget(), EPS);
    }

    @Test
    void followWithNullObjectStopsFollowing() {
        OrbitCamera camera = new OrbitCamera();
        camera.follow(bodyAt(new Vector3D(1, 2, 3), new Vector3D(0, 0, 0)));

        camera.follow(null);

        assertFalse(camera.isFollowing());
        assertVectorEquals(1, 2, 3, camera.getTarget(), EPS);
    }

    @Test
    void setTargetDetachesFromFollowedObject() {
        OrbitCamera camera = new OrbitCamera();
        camera.follow(bodyAt(new Vector3D(0, 0, 0), new Vector3D(0, 0, 0)));

        camera.setTarget(new Vector3D(5, 6, 7));

        assertFalse(camera.isFollowing());
        assertVectorEquals(5, 6, 7, camera.getTarget(), EPS);
    }
}
