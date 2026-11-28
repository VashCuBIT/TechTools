package com.techtools.app.ui.tools;

import com.techtools.app.R;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.pm.PackageManager;
import android.media.AudioFormat;
import android.media.AudioRecord;
import android.media.MediaRecorder;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import com.techtools.app.databinding.SoundScaleBinding;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import java.util.Locale;

public final class SoundFragment extends InstrumentFragment {
    private static final int RATE = 16000;
    private final short[] samples = new short[2048];
    private final Handler handler = new Handler(Looper.getMainLooper());
    private AudioRecord recorder;
    private SoundScaleBinding scale;
    private boolean startWhenResumed;
    private final ActivityResultLauncher<String> permission = registerForActivityResult(
            new ActivityResultContracts.RequestPermission(), granted -> {
                startWhenResumed = granted;
                if (isResumed() && granted) start();
                else if (ui != null && !granted) ui.reading.setText(R.string.sound_permission_needed);
            });

    @Override protected void configure() {
        scale = SoundScaleBinding.inflate(getLayoutInflater(), ui.visualization, true);
        ui.detail.setText(R.string.sound_guide);
        idle();
    }

    private void idle() {
        ui.visualization.setVisibility(View.GONE);
        ui.reading.setText(R.string.sound_paused);
        action("Iniciar medição", () -> {
            if (requireContext().checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) start();
            else permission.launch(Manifest.permission.RECORD_AUDIO);
        });
    }

    @Override public void onResume() {
        super.onResume();
        if (startWhenResumed) start();
    }

    @SuppressLint("MissingPermission")
    private void start() {
        startWhenResumed = false;
        if (recorder != null) return;
        int min = AudioRecord.getMinBufferSize(RATE, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT);
        try {
            if (min <= 0) throw new IllegalStateException();
            recorder = new AudioRecord(MediaRecorder.AudioSource.MIC, RATE, AudioFormat.CHANNEL_IN_MONO,
                    AudioFormat.ENCODING_PCM_16BIT, Math.max(min, samples.length * 4));
            recorder.startRecording();
            if (recorder.getRecordingState() != AudioRecord.RECORDSTATE_RECORDING) throw new IllegalStateException();
            ui.reading.setText(R.string.sound_waiting);
            action("Pausar medição", this::stop);
            poll.run();
        } catch (IllegalArgumentException | IllegalStateException | SecurityException e) {
            stop();
            ui.reading.setText(R.string.sound_unavailable);
        }
    }

    private final Runnable poll = new Runnable() {
        @Override public void run() {
            int count = recorder.read(samples, 0, samples.length, AudioRecord.READ_NON_BLOCKING);
            if (count < 0) {
                stop();
                ui.reading.setText(R.string.sound_interrupted);
                return;
            }
            if (count > 0) {
                double power = 0;
                for (int i = 0; i < count; i++) power += (double) samples[i] * samples[i];
                double db = power == 0 ? Double.NEGATIVE_INFINITY : 10 * Math.log10(power / count / (32768.0 * 32768.0));
                scale.meter.setProgress((int) Math.round(90 + Math.max(-90, Math.min(0, db))));
                ui.visualization.setVisibility(View.VISIBLE);
                ui.reading.setText(power == 0 ? "Sem sinal" : String.format(Locale.getDefault(),
                        "%.1f dBFS", db));
            }
            handler.postDelayed(this, 100);
        }
    };

    private void stop() {
        handler.removeCallbacks(poll);
        if (recorder != null) {
            recorder.release();
            recorder = null;
        }
        if (ui != null) idle();
    }

    @Override public void onDestroyView() { scale = null; super.onDestroyView(); }

    @Override public void onPause() { stop(); super.onPause(); }
}
