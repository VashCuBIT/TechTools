package com.techtools.app.ui.inclinometer;

import android.hardware.Sensor;
import android.os.Bundle;
import android.view.Display;
import android.view.View;
import android.widget.LinearLayout;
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
    private boolean showDetails;
    public LevelFragment() { super(R.layout.fragment_level); }

    @Override public void onViewCreated(@NonNull View view, @Nullable Bundle state) {
        binding = FragmentLevelBinding.bind(view);
        if (state != null) showDetails = state.getBoolean("levelDetails");
        updateDetails();
        binding.toggleDetails.setOnClickListener(v -> {
            showDetails = !showDetails;
            updateDetails();
        });
        android.content.res.Configuration config = getResources().getConfiguration();
        if (config.screenWidthDp / config.fontScale < 300) {
            binding.axes.setOrientation(LinearLayout.VERTICAL);
            for (int i = 0; i < binding.axes.getChildCount(); i++) {
                binding.axes.getChildAt(i).setLayoutParams(new LinearLayout.LayoutParams(-1, -2));
            }
        }
        model = new ViewModelProvider(this).get(LevelViewModel.class);
        model.readings().observe(getViewLifecycleOwner(), this::render);
        binding.calibrate.setOnClickListener(v -> {
            if (!model.calibrate()) Snackbar.make(v, R.string.calibration_blocked, Snackbar.LENGTH_SHORT).show();
        });
        binding.reset.setOnClickListener(v -> model.reset());
    }

    private void updateDetails() {
        binding.details.setVisibility(showDetails ? View.VISIBLE : View.GONE);
        binding.toggleDetails.setText(showDetails ? R.string.hide_level_details : R.string.show_level_details);
    }

    @Override public void onSaveInstanceState(@NonNull Bundle state) {
        super.onSaveInstanceState(state);
        state.putBoolean("levelDetails", showDetails);
    }

    @Override public void onResume() { super.onResume(); model.start(); }
    @Override public void onPause() { model.stop(); super.onPause(); }
    @Override public void onDestroyView() { binding = null; super.onDestroyView(); }

    private void showEdgeMode(boolean edge) {
        binding.bubble.setVisibility(edge ? View.GONE : View.VISIBLE);
        binding.horizon.setVisibility(edge ? View.VISIBLE : View.GONE);
        int calibrationVisibility = edge ? View.GONE : View.VISIBLE;
        binding.calibrate.setVisibility(calibrationVisibility);
        binding.reset.setVisibility(calibrationVisibility);
        binding.calibration.setVisibility(calibrationVisibility);
        if (!edge) binding.labelX.setText(R.string.axis_x);
        binding.labelY.setText(edge ? R.string.edge_plane : R.string.axis_y);
        binding.instructions.setText(edge ? R.string.edge_instructions : R.string.level_instructions);
        binding.scaleNote.setText(edge ? R.string.edge_note : R.string.level_note);
    }

    private String angleLabel(float degrees) {
        // Measurements within half a display step round to zero from either side.
        return getString(R.string.angle_value, Math.abs(degrees) < 0.05f ? 0f : degrees);
    }

    private void render(LevelReading reading) {
        if (binding == null) return;
        boolean ready = reading.status == LevelReading.Status.READY;
        boolean edge = ready && reading.support != LevelReading.Support.FACE;
        if (edge != (binding.horizon.getVisibility() == View.VISIBLE)) showEdgeMode(edge);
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
            binding.status.setTextColor(requireContext().getColor(R.color.cyan));
            binding.status.setText(message);
            return;
        }
        Display display = binding.getRoot().getDisplay();
        if (display == null) return;
        int rotation = display.getRotation();
        if (edge) {
            Display.Mode mode = display.getMode();
            boolean naturalPortrait = mode.getPhysicalHeight() >= mode.getPhysicalWidth();
            boolean longEdge = (reading.support == LevelReading.Support.EDGE_Y) == naturalPortrait;
            binding.labelX.setText(longEdge ? R.string.edge_long : R.string.edge_short);
            float slope = LevelMath.edgeSlope(reading.x, reading.y, reading.support);
            boolean level = reading.stable && Math.abs(slope) <= 1f;
            binding.horizon.setReading(LevelMath.horizonAngle(reading.naturalRoll, rotation),
                    LevelMath.verticalReference(reading.support, rotation), level);
            binding.angleX.setText(angleLabel(slope));
            binding.angleY.setText(angleLabel(reading.planeTilt));
            binding.status.setText(!reading.stable ? R.string.edge_moving : level ? R.string.edge_level : R.string.edge_title);
            binding.status.setTextColor(requireContext().getColor(level ? R.color.success : R.color.cyan));
            return;
        }
        float[] angles = model.displayAngles(reading, rotation);
        binding.angleX.setText(angleLabel(angles[0]));
        binding.angleY.setText(angleLabel(angles[1]));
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
