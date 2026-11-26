package com.techtools.app.sensors;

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

    public static boolean isLevel(float x, float y) {
        return Math.abs(x) <= 1f && Math.abs(y) <= 1f;
    }
}
