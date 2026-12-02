package com.techtools.app.ui.tools;

import android.hardware.camera2.CameraAccessException;
import android.hardware.camera2.CameraCharacteristics;
import android.hardware.camera2.CameraManager;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import com.techtools.app.R;
import com.techtools.app.databinding.FlashMorseBinding;

public final class FlashlightFragment extends InstrumentFragment {
    private static final int DOT_MS = 250;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable nextPulse = this::advance;
    private CameraManager manager;
    private CameraManager.TorchCallback callback;
    private FlashMorseBinding morse;
    private String flashId;
    private MorseMessage draft, playing;
    private int step;
    private boolean available, lit, owned;

    @Override protected void configure() {
        manager = requireContext().getSystemService(CameraManager.class);
        ui.detail.setText(R.string.flashlight_guide);
        morse = FlashMorseBinding.inflate(getLayoutInflater(), ui.panel, false);
        ui.panel.addView(morse.getRoot());
        action(getString(R.string.flash_enable), () -> {
            if (!setTorch(!lit)) ui.reading.setText(R.string.flashlight_unavailable_now);
        });
        morse.transmit.setOnClickListener(v -> {
            if (playing != null) finish(R.string.morse_cancelled);
            else startMessage();
        });
        morse.message.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { updateDraft(s.toString()); }
            @Override public void afterTextChanged(Editable text) { }
        });
        updateDraft(morse.message.getText().toString());
    }

    private void updateDraft(String text) {
        morse.messageLabel.setError(null);
        morse.transmissionStatus.setText(null);
        try {
            draft = MorseMessage.encode(text);
            morse.preview.setText(draft.preview.isEmpty() ? getString(R.string.morse_example) : draft.preview);
        } catch (IllegalArgumentException e) {
            draft = null;
            morse.preview.setText(null);
            morse.messageLabel.setError(getString(R.string.morse_invalid, e.getMessage()));
        }
        updateControls();
    }

    private void updateControls() {
        boolean sending = playing != null;
        ui.action.setEnabled(available && !sending);
        ui.action.setText(lit && !sending ? R.string.flash_disable : R.string.flash_enable);
        morse.message.setEnabled(!sending);
        morse.transmit.setEnabled(sending || (available && draft != null && !draft.durations.isEmpty()));
        morse.transmit.setText(sending ? R.string.morse_stop : R.string.morse_send);
        morse.getRoot().setKeepScreenOn(sending);
    }

    @Override public void onResume() {
        super.onResume();
        flashId = null;
        available = false;
        ui.reading.setText(R.string.flashlight_unavailable);
        updateControls();
        if (manager == null) return;
        try {
            for (String id : manager.getCameraIdList()) {
                CameraCharacteristics info = manager.getCameraCharacteristics(id);
                if (!Boolean.TRUE.equals(info.get(CameraCharacteristics.FLASH_INFO_AVAILABLE))) continue;
                if (flashId == null) flashId = id;
                if (Integer.valueOf(CameraCharacteristics.LENS_FACING_BACK).equals(info.get(CameraCharacteristics.LENS_FACING))) {
                    flashId = id;
                    break;
                }
            }
            if (flashId != null) {
                callback = createCallback();
                manager.registerTorchCallback(callback, handler);
            }
        } catch (CameraAccessException | SecurityException | IllegalArgumentException e) {
            callback = null;
            ui.reading.setText(R.string.flashlight_access_failed);
        }
    }

    private CameraManager.TorchCallback createCallback() {
        return new CameraManager.TorchCallback() {
            @Override public void onTorchModeChanged(String id, boolean enabled) {
                if (this != callback || !id.equals(flashId)) return;
                available = true;
                // Pulse callbacks can lag behind commands. The sequencer owns the state while sending.
                if (playing != null) return;
                if (!enabled) owned = false;
                lit = enabled;
                ui.reading.setText(enabled ? R.string.flash_on : R.string.flash_off);
                updateControls();
            }

            @Override public void onTorchModeUnavailable(String id) {
                if (this != callback || !id.equals(flashId)) return;
                available = false;
                owned = false;
                lit = false;
                if (playing != null) finish(R.string.morse_cancelled);
                ui.reading.setText(R.string.flashlight_busy);
                updateControls();
            }
        };
    }

    private boolean setTorch(boolean enabled) {
        try {
            manager.setTorchMode(flashId, enabled);
            owned = enabled;
            lit = enabled;
            return true;
        } catch (CameraAccessException | SecurityException | IllegalArgumentException e) {
            return false;
        }
    }

    private void startMessage() {
        if (!available || draft == null || draft.durations.isEmpty()) return;
        playing = draft;
        step = 0;
        morse.transmissionStatus.setText(null);
        ui.reading.setText(R.string.morse_active);
        updateControls();
        if (lit) {
            if (!setTorch(false)) finish(R.string.flashlight_unavailable_now);
            else handler.postDelayed(nextPulse, 3L * DOT_MS);
        } else {
            advance();
        }
    }

    private void advance() {
        if (playing == null) return;
        if (step == playing.durations.size()) {
            finish(R.string.morse_done);
        } else if (setTorch(step % 2 == 0)) {
            handler.postDelayed(nextPulse, (long) DOT_MS * playing.durations.get(step++));
        } else {
            finish(R.string.flashlight_unavailable_now);
        }
    }

    private void finish(int message) {
        handler.removeCallbacks(nextPulse);
        playing = null;
        if (owned && !setTorch(false)) message = R.string.flashlight_unavailable_now;
        morse.transmissionStatus.setText(message);
        ui.reading.setText(lit ? R.string.flash_on : R.string.flash_off);
        updateControls();
    }

    @Override public void onPause() {
        if (callback != null) manager.unregisterTorchCallback(callback);
        callback = null;
        available = false;
        if (playing != null) finish(R.string.morse_cancelled);
        else if (owned) setTorch(false);
        super.onPause();
    }

    @Override public void onDestroyView() {
        morse = null;
        super.onDestroyView();
    }
}
