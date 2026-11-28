package com.techtools.app.ui.tools;

import com.techtools.app.R;

import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.view.Surface;
import android.view.View;
import com.techtools.app.components.CompassDialView;
import java.util.Locale;

public final class CompassFragment extends InstrumentFragment implements SensorEventListener {
    private static final String[] POINTS = {"N", "NE", "L", "SE", "S", "SO", "O", "NO"};
    private final float[] rotation = new float[9], screen = new float[9], angles = new float[3];
    private float[] gravity, magnetic;
    private SensorManager sensors;
    private CompassDialView dial;

    @Override protected void configure() {
        dial = new CompassDialView(requireContext());
        ui.visualization.addView(dial, -1, getResources().getDimensionPixelSize(R.dimen.compass_dial_size));
        sensors = requireContext().getSystemService(SensorManager.class);
        ui.detail.setText(R.string.compass_guide);
    }

    @Override public void onResume() {
        super.onResume();
        gravity = magnetic = null;
        ui.visualization.setVisibility(View.GONE);
        ui.reading.setText(R.string.compass_waiting);
        if (listen(Sensor.TYPE_ROTATION_VECTOR)) return;
        if (listen(Sensor.TYPE_ACCELEROMETER) && listen(Sensor.TYPE_MAGNETIC_FIELD)) return;
        if (sensors != null) sensors.unregisterListener(this);
        ui.reading.setText(R.string.compass_unavailable);
    }

    private boolean listen(int type) {
        Sensor sensor = sensors == null ? null : sensors.getDefaultSensor(type);
        return sensor != null && sensors.registerListener(this, sensor, SensorManager.SENSOR_DELAY_UI);
    }

    @Override public void onSensorChanged(SensorEvent event) {
        if (ui == null) return;
        if (event.sensor.getType() == Sensor.TYPE_ROTATION_VECTOR) {
            SensorManager.getRotationMatrixFromVector(rotation, event.values);
        } else {
            if (event.sensor.getType() == Sensor.TYPE_ACCELEROMETER) gravity = event.values.clone();
            else magnetic = event.values.clone();
            if (gravity == null || magnetic == null || !SensorManager.getRotationMatrix(rotation, null, gravity, magnetic)) return;
        }
        int x = SensorManager.AXIS_X, y = SensorManager.AXIS_Y;
        switch (ui.getRoot().getDisplay().getRotation()) {
            case Surface.ROTATION_90: x = SensorManager.AXIS_Y; y = SensorManager.AXIS_MINUS_X; break;
            case Surface.ROTATION_180: x = SensorManager.AXIS_MINUS_X; y = SensorManager.AXIS_MINUS_Y; break;
            case Surface.ROTATION_270: x = SensorManager.AXIS_MINUS_Y; y = SensorManager.AXIS_X; break;
            default: break;
        }
        SensorManager.remapCoordinateSystem(rotation, x, y, screen);
        SensorManager.getOrientation(screen, angles);
        int degrees = Math.floorMod(Math.round((float) Math.toDegrees(angles[0])), 360);
        dial.setHeading(degrees);
        ui.visualization.setVisibility(View.VISIBLE);
        ui.reading.setText(String.format(Locale.getDefault(), "%03d°  %s", degrees, POINTS[((degrees + 22) / 45) % 8]));
    }

    @Override public void onDestroyView() {
        dial = null;
        super.onDestroyView();
    }

    @Override public void onAccuracyChanged(Sensor sensor, int accuracy) { }
    @Override public void onPause() {
        if (sensors != null) sensors.unregisterListener(this);
        super.onPause();
    }
}
