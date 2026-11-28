package com.techtools.app.sensors;

import org.junit.Test;
import static org.junit.Assert.*;

public class LevelMathTest {
    private static final float EPSILON = 0.001f;
    @Test public void horizontalSurfaceIsZero() {
        assertArrayEquals(new float[] {0, 0}, LevelMath.angles(0, 0, 9.81f), EPSILON);
    }
    @Test public void thirtyDegreeSlopeIsMeasuredOnEachAxis() {
        assertArrayEquals(new float[] {30, 0}, LevelMath.angles(4.905f, 0, 8.495709f), EPSILON);
        assertArrayEquals(new float[] {0, -30}, LevelMath.angles(0, -4.905f, 8.495709f), EPSILON);
    }
    @Test public void verticalEdgesStayFinite() {
        assertArrayEquals(new float[] {90, 0}, LevelMath.angles(9.81f, 0, 0), EPSILON);
        assertArrayEquals(new float[] {0, -90}, LevelMath.angles(0, -9.81f, 0), EPSILON);
    }
    @Test public void rejectsFreeFallAndInvalidValues() {
        assertNull(LevelMath.angles(0, 0, 0));
        assertNull(LevelMath.angles(Float.NaN, 0, 1));
        assertNull(LevelMath.angles(Float.POSITIVE_INFINITY, 1, 1));
    }
    @Test public void anglesDoNotDependOnVectorMagnitude() {
        assertArrayEquals(LevelMath.angles(1, 2, 3), LevelMath.angles(3, 6, 9), EPSILON);
    }
    @Test public void landscapeAxesFollowDisplayRotation() {
        assertArrayEquals(new float[] {20, -10}, LevelMath.toScreen(10, 20, 1), EPSILON);
        assertArrayEquals(new float[] {-20, 10}, LevelMath.toScreen(10, 20, 3), EPSILON);
    }
    @Test public void upsideDownDisplayReversesAxes() {
        assertArrayEquals(new float[] {-10, -20}, LevelMath.toScreen(10, 20, 2), EPSILON);
        assertArrayEquals(new float[] {10, 20}, LevelMath.toScreen(10, 20, 0), EPSILON);
    }
    @Test public void diagonalSlopeUsesBothRemainingComponents() {
        assertArrayEquals(new float[] {35.26439f, 35.26439f}, LevelMath.angles(1, 1, 1), EPSILON);
    }
    @Test public void poseUsesScreenPlaneRegardlessOfFaceAndOrientation() {
        assertEquals(0, LevelMath.planeTilt(0, 0, -9.8f), EPSILON);
        assertEquals(90, LevelMath.planeTilt(0, 9.8f, 0), EPSILON);
        assertEquals(90, LevelMath.planeTilt(-9.8f, 0, 0), EPSILON);
        assertEquals(60, LevelMath.planeTilt(0, (float) Math.sqrt(3), -1), EPSILON);
    }

    @Test public void intermediateTiltsKeepThePreviousInstrument() {
        assertFalse(LevelMath.useEdgeMode(59.9f, false));
        assertTrue(LevelMath.useEdgeMode(60f, false));
        assertTrue(LevelMath.useEdgeMode(50f, true));
        assertFalse(LevelMath.useEdgeMode(50f, false));
        assertFalse(LevelMath.useEdgeMode(45f, true));
    }

    @Test public void horizonFollowsDisplayAndInvertedPhone() {
        assertEquals(30, LevelMath.horizonAngle(30, 0), EPSILON);
        assertEquals(-60, LevelMath.horizonAngle(30, 1), EPSILON);
        assertEquals(30, LevelMath.horizonAngle(-150, 0), EPSILON);
        assertEquals(30, LevelMath.horizonAngle(30, 2), EPSILON);
        assertEquals(-60, LevelMath.horizonAngle(30, 3), EPSILON);
    }

    @Test public void levelToleranceIncludesBothAxes() {
        assertTrue(LevelMath.isLevel(1, -1));
        assertFalse(LevelMath.isLevel(1.01f, 0));
        assertFalse(LevelMath.isLevel(0, -1.01f));
    }
}
