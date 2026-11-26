package com.techtools.app.ui.inclinometer;

import android.hardware.Sensor;
import android.os.Bundle;
import android.view.View;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.google.android.material.snackbar.Snackbar;
import com.techtools.app.R;
import com.techtools.app.data.model.LevelReading;
import com.techtools.app.databinding.FragmentLevelBinding;
import com.techtools.app.sensors.LevelMath;

public class LevelFragment extends Fragment {
    private FragmentLevelBinding binding;
    private LevelViewModel model;
    public LevelFragment() { super(R.layout.fragment_level); }

    @Override public void onViewCreated(@NonNull View view, @Nullable Bundle state) {
        binding = FragmentLevelBinding.bind(view);
        model = new ViewModelProvider(this).get(LevelViewModel.class);
        model.readings().observe(getViewLifecycleOwner(), this::render);
        binding.calibrate.setOnClickListener(v -> {
            if (!model.calibrate()) Snackbar.make(v, R.string.calibration_blocked, Snackbar.LENGTH_SHORT).show();
        });
        binding.reset.setOnClickListener(v -> model.reset());
    }

    @Override public void onResume() { super.onResume(); model.start(); }
    @Override public void onPause() { model.stop(); super.onPause(); }
    @Override public void onDestroyView() { binding = null; super.onDestroyView(); }

    private void render(LevelReading reading) {
        if (binding == null) return;
        boolean ready = reading.status == LevelReading.Status.READY;
        binding.calibrate.setEnabled(model.canCalibrate(reading));
        binding.calibration.setText(model.hasCalibration(reading.sensorType)
                ? R.string.calibration_saved : R.string.calibration_default);
        binding.source.setText(getString(R.string.sensor_detail, getString(sourceLabel(reading.sensorType)),
                getString(reading.gyroActive ? R.string.present : R.string.absent)));
        if (!ready) {
            binding.angleX.setText(R.string.no_value);
            binding.angleY.setText(R.string.no_value);
            binding.bubble.setReading(0, 0, false, false);
            int message = R.string.waiting;
            if (reading.status == LevelReading.Status.UNAVAILABLE) message = R.string.unavailable;
            if (reading.status == LevelReading.Status.NO_EVENTS) message = R.string.no_events;
            if (reading.status == LevelReading.Status.PAUSED) message = R.string.paused;
            binding.status.setText(message);
            return;
        }
        int rotation = binding.getRoot().getDisplay() == null ? 0 : binding.getRoot().getDisplay().getRotation();
        float[] angles = model.displayAngles(reading, rotation);
        binding.angleX.setText(getString(R.string.angle_value, angles[0]));
        binding.angleY.setText(getString(R.string.angle_value, angles[1]));
        boolean level = LevelMath.isLevel(angles[0], angles[1]) && reading.faceUp && reading.stable;
        binding.bubble.setReading(angles[0], angles[1], reading.faceUp, level);
        binding.status.setText(!reading.faceUp ? R.string.face_down : !reading.stable ? R.string.moving
                : level ? R.string.leveled : R.string.inclined);
        binding.status.setTextColor(requireContext().getColor(level ? R.color.success : R.color.cyan));
    }

    private int sourceLabel(int type) {
        switch (type) {
            case Sensor.TYPE_GAME_ROTATION_VECTOR: return R.string.sensor_game;
            case Sensor.TYPE_GRAVITY: return R.string.sensor_gravity;
            case Sensor.TYPE_ROTATION_VECTOR: return R.string.sensor_rotation;
            case Sensor.TYPE_ACCELEROMETER: return R.string.sensor_accel;
            default: return R.string.sensor_none;
        }
    }
}
