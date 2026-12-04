package com.techtools.app.sensors;

import com.techtools.app.data.model.LevelReading.Support;

/** Pure Java geometry. Angles express each screen axis against the horizontal plane. */
public final class LevelMath {
    private LevelMath() { }

    public static float[] angles(float x, float y, float z) {
        double norm = Math.sqrt(x * x + y * y + z * z);
        if (!Double.isFinite(norm) || norm < 0.01) return null;
        return new float[] {
                (float) Math.toDegrees(Math.atan2(x, Math.hypot(y, z))),
                (float) Math.toDegrees(Math.atan2(y, Math.hypot(x, z)))
        };
    }

    /** Rotation values match Surface.ROTATION_0/90/180/270. Apply after calibration. */
    public static float[] toScreen(float x, float y, int rotation) {
        switch (rotation) {
            case 1: return new float[] { y, -x };
            case 2: return new float[] { -x, -y };
            case 3: return new float[] { -y, x };
            default: return new float[] { x, y };
        }
    }

    /** Acute angle between the screen plane and a horizontal surface, independent of face or display rotation. */
    public static float planeTilt(float gx, float gy, float gz) {
        return (float) Math.toDegrees(Math.atan2(Math.hypot(gx, gy), Math.abs(gz)));
    }

    public static boolean useEdgeMode(float tiltDegrees, boolean alreadyOnEdge) {
        return alreadyOnEdge ? tiltDegrees > 45f : tiltDegrees >= 60f;
    }

    public static Support support(float tilt, float roll, Support previous) {
        if (!useEdgeMode(tilt, previous != Support.FACE)) return Support.FACE;
        float fromX = Math.abs(horizonAngle(roll, 0));
        // Once an edge is selected, keep it through the 40–50° diagonal band.
        if (previous == Support.EDGE_X && fromX < 50f) return Support.EDGE_X;
        if (previous == Support.EDGE_Y && fromX > 40f) return Support.EDGE_Y;
        return fromX <= 45f ? Support.EDGE_X : Support.EDGE_Y;
    }

    /** Signed inclination of the supported edge, positive when it rises to the viewer's right. */
    public static float edgeSlope(float x, float y, Support support) {
        if (support == Support.EDGE_Y) return x >= 0 ? -y : y;
        return y >= 0 ? x : -x;
    }

    public static boolean verticalReference(Support support, int rotation) {
        boolean axesSwapped = (rotation % 2) != 0;
        return (support == Support.EDGE_Y) != axesSwapped;
    }

    /** Direction of the world horizon on the display. A line repeats every half turn. */
    public static float horizonAngle(float naturalRoll, int rotation) {
        float degrees = (naturalRoll + 90f * rotation) % 180f;
        if (degrees > 90f) degrees -= 180f;
        if (degrees < -90f) degrees += 180f;
        return degrees;
    }

    public static boolean isLevel(float x, float y) {
        return Math.abs(x) <= 1f && Math.abs(y) <= 1f;
    }
}
