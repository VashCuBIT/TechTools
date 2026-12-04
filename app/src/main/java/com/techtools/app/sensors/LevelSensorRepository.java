package com.techtools.app.sensors;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import com.techtools.app.data.model.LevelReading;
import static com.techtools.app.data.model.LevelReading.Status;
import com.techtools.app.data.model.LevelReading.Support;

/** Owns sensor lifecycle. All callbacks run on the main thread at at most 20 UI updates/s. */
public final class LevelSensorRepository implements SensorEventListener {
    public interface Listener { void onReading(LevelReading reading); }
    private static final int[] SOURCES = { Sensor.TYPE_GAME_ROTATION_VECTOR, Sensor.TYPE_GRAVITY,
            Sensor.TYPE_ROTATION_VECTOR, Sensor.TYPE_ACCELEROMETER };
    private final SensorManager manager;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Listener listener;
    private final float[] filtered = new float[3];
    private final float[] matrix = new float[9];
    private Sensor source;
    private boolean running, initialized, gyroActive;
    private Support support = Support.FACE;
    private int nextSource;
    private long lastEventMs, lastUiMs, stableSince, gyroTimestamp;
    private float previousX, previousY, gyroSpeed;
    private final Runnable watchdog = new Runnable() {
        @Override public void run() {
            if (!running) return;
            if (SystemClock.elapsedRealtime() - lastEventMs > 2500) {
                manager.unregisterListener(LevelSensorRepository.this);
                if (!registerNextSource()) {
                    running = false;
                    publishStatus(Status.NO_EVENTS);
                    return;
                }
            }
            handler.postDelayed(this, 1000);
        }
    };

    public LevelSensorRepository(Context context, Listener listener) {
        manager = (SensorManager) context.getApplicationContext().getSystemService(Context.SENSOR_SERVICE);
        this.listener = listener;
    }

    public void start() {
        if (running) return;
        nextSource = 0;
        running = true;
        if (manager == null || !registerNextSource()) {
            running = false;
            publishStatus(Status.UNAVAILABLE);
            return;
        }
        handler.postDelayed(watchdog, 1000);
    }

    private boolean registerNextSource() {
        initialized = false;
        support = Support.FACE;
        gyroActive = false;
        gyroTimestamp = 0;
        stableSince = 0;
        lastUiMs = 0;
        source = null;
        while (nextSource < SOURCES.length) {
            Sensor candidate = manager.getDefaultSensor(SOURCES[nextSource++]);
            if (candidate != null && manager.registerListener(this, candidate,
                    SensorManager.SENSOR_DELAY_GAME, handler)) {
                source = candidate;
                break;
            }
        }
        if (source == null) return false;
        Sensor gyro = manager.getDefaultSensor(Sensor.TYPE_GYROSCOPE);
        gyroActive = gyro != null && manager.registerListener(this, gyro,
                SensorManager.SENSOR_DELAY_GAME, handler);
        lastEventMs = SystemClock.elapsedRealtime();
        publishStatus(Status.WAITING);
        return true;
    }

    public void stop() {
        running = false;
        handler.removeCallbacks(watchdog);
        if (manager != null) manager.unregisterListener(this);
        publishStatus(Status.PAUSED);
    }

    private void publishStatus(Status status) {
        listener.onReading(LevelReading.status(status, source == null ? 0 : source.getType(), gyroActive));
    }

    @Override public void onSensorChanged(SensorEvent event) {
        if (!running || source == null) return;
        if (event.sensor.getType() == Sensor.TYPE_GYROSCOPE) {
            gyroSpeed = (float) Math.sqrt(event.values[0] * event.values[0]
                    + event.values[1] * event.values[1] + event.values[2] * event.values[2]);
            gyroTimestamp = event.timestamp;
            return;
        }
        if (event.sensor.getType() != source.getType()) return;
        int type = source.getType();
        float x, y, z;
        if (type == Sensor.TYPE_GAME_ROTATION_VECTOR || type == Sensor.TYPE_ROTATION_VECTOR) {
            SensorManager.getRotationMatrixFromVector(matrix, event.values);
            // Row 3 projects world-up onto device axes; independent of magnetic heading.
            x = matrix[6] * SensorManager.GRAVITY_EARTH;
            y = matrix[7] * SensorManager.GRAVITY_EARTH;
            z = matrix[8] * SensorManager.GRAVITY_EARTH;
        } else {
            x = event.values[0]; y = event.values[1]; z = event.values[2];
        }
        float[] instantaneous = LevelMath.angles(x, y, z);
        if (instantaneous == null) return;
        long now = SystemClock.elapsedRealtime();
        float norm = (float) Math.sqrt(x * x + y * y + z * z);
        boolean quiet = initialized && Math.abs(instantaneous[0] - previousX) < 0.4f
                && Math.abs(instantaneous[1] - previousY) < 0.4f
                && Math.abs(norm - SensorManager.GRAVITY_EARTH) < 0.8f;
        if (gyroActive && event.timestamp - gyroTimestamp < 500_000_000L) quiet &= gyroSpeed < 0.12f;
        previousX = instantaneous[0]; previousY = instantaneous[1];
        if (!quiet) stableSince = 0;
        else if (stableSince == 0) stableSince = now;
        float alpha = type == Sensor.TYPE_ACCELEROMETER ? 0.15f : 0.3f;
        filtered[0] = initialized ? filtered[0] + alpha * (x - filtered[0]) : x;
        filtered[1] = initialized ? filtered[1] + alpha * (y - filtered[1]) : y;
        filtered[2] = initialized ? filtered[2] + alpha * (z - filtered[2]) : z;
        initialized = true;
        lastEventMs = now;
        if (now - lastUiMs < 50) return;
        lastUiMs = now;
        float[] angles = LevelMath.angles(filtered[0], filtered[1], filtered[2]);
        if (angles == null) return;
        boolean settled = Math.abs(angles[0] - instantaneous[0]) < 0.3f
                && Math.abs(angles[1] - instantaneous[1]) < 0.3f;
        float tilt = LevelMath.planeTilt(filtered[0], filtered[1], filtered[2]);
        float roll = (float) Math.toDegrees(Math.atan2(filtered[0], filtered[1]));
        support = LevelMath.support(tilt, roll, support);
        listener.onReading(new LevelReading(Status.READY, angles[0], angles[1],
                stableSince != 0 && now - stableSince >= 700 && settled,
                filtered[2] > 0, type, gyroActive, now, tilt, roll, support));
    }

    @Override public void onAccuracyChanged(Sensor sensor, int accuracy) {
        // Gravity/accelerometer accuracy is vendor-specific; calibration uses observed stability.
    }
}
