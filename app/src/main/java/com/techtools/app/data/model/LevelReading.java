package com.techtools.app.data.model;

public final class LevelReading {
    public enum Status { WAITING, READY, UNAVAILABLE, NO_EVENTS, PAUSED }
    /** Edges run parallel to a sensor axis in the device's natural orientation. */
    public enum Support { FACE, EDGE_X, EDGE_Y }
    public final Status status;
    public final float x, y, planeTilt, naturalRoll;
    public final Support support;
    public final boolean stable, faceUp, gyroActive;
    public final int sensorType;
    public final long timestamp;

    public LevelReading(Status status, float x, float y, boolean stable, boolean faceUp,
                        int sensorType, boolean gyroActive, long timestamp,
                        float planeTilt, float naturalRoll, Support support) {
        this.status = status; this.x = x; this.y = y; this.stable = stable;
        this.faceUp = faceUp; this.sensorType = sensorType;
        this.planeTilt = planeTilt; this.naturalRoll = naturalRoll; this.support = support;
        this.gyroActive = gyroActive; this.timestamp = timestamp;
    }
    public static LevelReading status(Status status, int type, boolean gyro) {
        return new LevelReading(status, 0, 0, false, false, type, gyro, 0, 0, 0, Support.FACE);
    }
}
