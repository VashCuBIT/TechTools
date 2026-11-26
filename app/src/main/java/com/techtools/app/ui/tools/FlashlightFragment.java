package com.techtools.app.ui.tools;

import com.techtools.app.R;

import android.hardware.camera2.CameraAccessException;
import android.hardware.camera2.CameraCharacteristics;
import android.hardware.camera2.CameraManager;
import android.os.Handler;
import android.os.Looper;

public final class FlashlightFragment extends InstrumentFragment {
    private CameraManager manager;
    private String flashId;
    private boolean owned;
    private boolean registered;

    @Override protected void configure() {
        manager = requireContext().getSystemService(CameraManager.class);
        ui.detail.setText(R.string.flashlight_guide);
    }

    @Override public void onResume() {
        super.onResume();
        flashId = null;
        ui.reading.setText(R.string.flashlight_unavailable);
        ui.action.setEnabled(false);
        try {
            for (String id : manager.getCameraIdList()) {
                if (Boolean.TRUE.equals(manager.getCameraCharacteristics(id).get(CameraCharacteristics.FLASH_INFO_AVAILABLE))) {
                    flashId = id;
                    break;
                }
            }
            if (flashId != null) {
                manager.registerTorchCallback(callback, new Handler(Looper.getMainLooper()));
                registered = true;
            }
        } catch (CameraAccessException | SecurityException e) {
            ui.reading.setText(R.string.flashlight_access_failed);
        }
    }

    private final CameraManager.TorchCallback callback = new CameraManager.TorchCallback() {
        @Override public void onTorchModeChanged(String id, boolean enabled) {
            if (!registered || !id.equals(flashId) || ui == null) return;
            if (!enabled) owned = false;
            ui.reading.setText(enabled ? "Lanterna ligada" : "Lanterna desligada");
            ui.action.setEnabled(true);
            action(enabled ? "Desligar" : "Ligar", () -> toggle(!enabled));
        }
        @Override public void onTorchModeUnavailable(String id) {
            if (!registered || !id.equals(flashId) || ui == null) return;
            owned = false;
            ui.reading.setText(R.string.flashlight_busy);
            ui.action.setEnabled(false);
        }
    };

    private void toggle(boolean enabled) {
        try {
            manager.setTorchMode(flashId, enabled);
            owned = enabled;
        } catch (CameraAccessException | SecurityException | IllegalArgumentException e) {
            ui.reading.setText(R.string.flashlight_unavailable_now);
        }
    }

    @Override public void onPause() {
        if (registered) manager.unregisterTorchCallback(callback);
        registered = false;
        if (owned) toggle(false);
        owned = false;
        super.onPause();
    }
}
