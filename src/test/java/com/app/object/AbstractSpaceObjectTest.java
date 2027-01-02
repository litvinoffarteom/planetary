package com.app.object;

import com.app.utility.Constants;
import com.app.utility.Vector3D;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AbstractSpaceObjectTest {
    private static final double EPS = 1e-12;
    private static final double GRAVITY_EPS = 1e-20;

    private static void assertVectorEquals(double x, double y, double z, Vector3D actual, double delta) {
        assertEquals(x, actual.getX(), delta);
        assertEquals(y, actual.getY(), delta);
        assertEquals(z, actual.getZ(), delta);
    }

    @Test
    void constructorWithoutVectorsInitializesZeroKinematics() {
        AbstractSpaceObject object = new AbstractSpaceObject("Earth", 5.97e24, 6.37e6);

        assertEquals("Earth", object.getName());
        assertEquals(5.97e24, object.getMass());
        assertEquals(6.37e6, object.getRadius());
        assertVectorEquals(0, 0, 0, object.getPosition(), EPS);
        assertVectorEquals(0, 0, 0, object.getVelocity(), EPS);
        assertVectorEquals(0, 0, 0, object.getAcceleration(), EPS);
    }

    @Test
    void constructorWithPositionInitializesZeroVelocityAndAcceleration() {
        Vector3D position = new Vector3D(1, -2, 3);
        AbstractSpaceObject object = new AbstractSpaceObject("Mars", 6.42e23, 3.39e6, position);

        assertEquals("Mars", object.getName());
        assertEquals(6.42e23, object.getMass());
        assertEquals(3.39e6, object.getRadius());
        assertVectorEquals(1, -2, 3, object.getPosition(), EPS);
        assertVectorEquals(0, 0, 0, object.getVelocity(), EPS);
        assertVectorEquals(0, 0, 0, object.getAcceleration(), EPS);
    }

    @Test
    void constructorWithAllVectorsPreservesThem() {
        Vector3D position = new Vector3D(10, 20, 30);
        Vector3D velocity = new Vector3D(-1, 2.5, 0);
        Vector3D acceleration = new Vector3D(0.25, -0.5, 1);
        AbstractSpaceObject object = new AbstractSpaceObject("Comet", 1000, 5, position, velocity, acceleration);

        assertEquals("Comet", object.getName());
        assertEquals(1000, object.getMass());
        assertEquals(5, object.getRadius());
        assertVectorEquals(10, 20, 30, object.getPosition(), EPS);
        assertVectorEquals(-1, 2.5, 0, object.getVelocity(), EPS);
        assertVectorEquals(0.25, -0.5, 1, object.getAcceleration(), EPS);
    }

    @Test
    void applyForceDividesForceByMassAndReplacesAcceleration() {
        AbstractSpaceObject object = new AbstractSpaceObject("Probe", 4, 1,
                new Vector3D(0, 0, 0), new Vector3D(0, 0, 0), new Vector3D(9, 9, 9));

        object.applyForce(new Vector3D(8, -12, 0));

        assertVectorEquals(2, -3, 0, object.getAcceleration(), EPS);
    }

    @Test
    void addForceAccumulatesAcceleration() {
        AbstractSpaceObject object = new AbstractSpaceObject("Probe", 4, 1);

        object.addForce(new Vector3D(8, -12, 0));
        object.addForce(new Vector3D(4, 4, 8));

        assertVectorEquals(3, -2, 2, object.getAcceleration(), EPS);
    }

    @Test
    void gravitationalForcesFromMultipleBodiesAccumulate() {
        AbstractSpaceObject object = new AbstractSpaceObject("A", 2, 1);
        AbstractSpaceObject b = new AbstractSpaceObject("B", 5, 1, new Vector3D(10, 0, 0));
        AbstractSpaceObject c = new AbstractSpaceObject("C", 5, 1, new Vector3D(-10, 0, 0));

        object.applyGravitationalForce(b);
        object.applyGravitationalForce(c);

        assertVectorEquals(0, 0, 0, object.getAcceleration(), GRAVITY_EPS);
    }

    @Test
    void applyZeroForceProducesZeroAcceleration() {
        AbstractSpaceObject object = new AbstractSpaceObject("Probe", 2, 1);

        object.applyForce(new Vector3D(0, 0, 0));

        assertVectorEquals(0, 0, 0, object.getAcceleration(), EPS);
    }

    @Test
    void updateUsesUpdatedVelocityForPosition() {
        AbstractSpaceObject object = new AbstractSpaceObject("Ship", 10, 1,
                new Vector3D(1, 2, 3),
                new Vector3D(4, 5, 6),
                new Vector3D(0.5, -1, 2));

        object.update(2);

        assertVectorEquals(5, 3, 10, object.getVelocity(), EPS);
        assertVectorEquals(11, 8, 23, object.getPosition(), EPS);
    }

    @Test
    void updateWithZeroDeltaTimeLeavesStateUnchanged() {
        AbstractSpaceObject object = new AbstractSpaceObject("Ship", 10, 1,
                new Vector3D(1, 2, 3),
                new Vector3D(4, 5, 6),
                new Vector3D(0.5, -1, 2));

        object.update(0);

        assertVectorEquals(4, 5, 6, object.getVelocity(), EPS);
        assertVectorEquals(1, 2, 3, object.getPosition(), EPS);
    }

    @Test
    void updateWithZeroAccelerationMovesAtConstantVelocity() {
        AbstractSpaceObject object = new AbstractSpaceObject("Ship", 10, 1,
                new Vector3D(0, 0, 0),
                new Vector3D(3, -2, 1),
                new Vector3D(0, 0, 0));

        object.update(4);

        assertVectorEquals(3, -2, 1, object.getVelocity(), EPS);
        assertVectorEquals(12, -8, 4, object.getPosition(), EPS);
    }

    @Test
    void resetAccelerationSetsAllComponentsToZero() {
        AbstractSpaceObject object = new AbstractSpaceObject("Ship", 10, 1,
                new Vector3D(1, 2, 3),
                new Vector3D(4, 5, 6),
                new Vector3D(7, -8, 9));

        object.resetAcceleration();

        assertVectorEquals(0, 0, 0, object.getAcceleration(), EPS);
        assertVectorEquals(4, 5, 6, object.getVelocity(), EPS);
        assertVectorEquals(1, 2, 3, object.getPosition(), EPS);
    }

    @Test
    void applyGravitationalForceAcceleratesTowardsOtherObject() {
        AbstractSpaceObject object = new AbstractSpaceObject("A", 2, 1);
        AbstractSpaceObject other = new AbstractSpaceObject("B", 5, 1, new Vector3D(10, 0, 0));

        object.applyGravitationalForce(other);

        double expected = Constants.GRAVITATIONAL_CONSTANT * other.getMass() / 100;
        assertVectorEquals(expected, 0, 0, object.getAcceleration(), GRAVITY_EPS);
    }

    @Test
    void applyGravitationalForceUsesThreeDimensionalDirection() {
        AbstractSpaceObject object = new AbstractSpaceObject("A", 3, 1, new Vector3D(1, 2, 3));
        AbstractSpaceObject other = new AbstractSpaceObject("B", 10, 1, new Vector3D(4, 6, 3));

        object.applyGravitationalForce(other);

        double factor = Constants.GRAVITATIONAL_CONSTANT * other.getMass() / 25;
        assertVectorEquals(factor * 3.0 / 5.0, factor * 4.0 / 5.0, 0, object.getAcceleration(), GRAVITY_EPS);
    }

    @Test
    void applyGravitationalForceInOppositeDirectionForNegativeAxes() {
        AbstractSpaceObject object = new AbstractSpaceObject("A", 2, 1, new Vector3D(0, 0, 0));
        AbstractSpaceObject other = new AbstractSpaceObject("B", 4, 1, new Vector3D(-2, 0, -2));

        object.applyGravitationalForce(other);

        double factor = Constants.GRAVITATIONAL_CONSTANT * other.getMass() / 8;
        double component = -factor / Math.sqrt(2);
        assertVectorEquals(component, 0, component, object.getAcceleration(), GRAVITY_EPS);
    }

    @Test
    void applyGravitationalForceAtSamePositionDoesNothing() {
        AbstractSpaceObject object = new AbstractSpaceObject("A", 2, 1,
                new Vector3D(5, 5, 5), new Vector3D(0, 0, 0), new Vector3D(1, -2, 3));
        AbstractSpaceObject other = new AbstractSpaceObject("B", 5, 1, new Vector3D(5, 5, 5));

        object.applyGravitationalForce(other);

        assertVectorEquals(1, -2, 3, object.getAcceleration(), EPS);
    }

    @Test
    void subclassInheritsBehavior() {
        Planet planet = new Planet("Venus", 4.87e24, 6.05e6);

        planet.applyForce(new Vector3D(4.87e24, 0, 0));
        planet.update(1);

        assertEquals("Venus", planet.getName());
        assertVectorEquals(1, 0, 0, planet.getAcceleration(), EPS);
        assertVectorEquals(1, 0, 0, planet.getVelocity(), EPS);
        assertVectorEquals(1, 0, 0, planet.getPosition(), EPS);
    }
}
