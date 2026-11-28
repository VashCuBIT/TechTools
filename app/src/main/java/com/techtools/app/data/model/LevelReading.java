package com.techtools.app.data.model;

public final class LevelReading {
    public enum Status { WAITING, READY, UNAVAILABLE, NO_EVENTS, PAUSED }
    public final Status status;
    public final float x, y, planeTilt, naturalRoll;
    public final boolean onEdge;
    public final boolean stable, faceUp, gyroActive;
    public final int sensorType;
    public final long timestamp;

    public LevelReading(Status status, float x, float y, boolean stable, boolean faceUp,
                        int sensorType, boolean gyroActive, long timestamp,
                        float planeTilt, float naturalRoll, boolean onEdge) {
        this.status = status; this.x = x; this.y = y; this.stable = stable;
        this.faceUp = faceUp; this.sensorType = sensorType;
        this.planeTilt = planeTilt; this.naturalRoll = naturalRoll; this.onEdge = onEdge;
        this.gyroActive = gyroActive; this.timestamp = timestamp;
    }
    public static LevelReading status(Status status, int type, boolean gyro) {
        return new LevelReading(status, 0, 0, false, false, type, gyro, 0, 0, 0, false);
    }
}
