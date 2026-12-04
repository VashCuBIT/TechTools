package com.techtools.app.ui.inclinometer;

import android.app.Application;
import android.os.SystemClock;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.techtools.app.data.model.LevelReading;
import com.techtools.app.data.repository.CalibrationStore;
import com.techtools.app.sensors.LevelMath;
import com.techtools.app.sensors.LevelSensorRepository;

public class LevelViewModel extends AndroidViewModel {
    private final MutableLiveData<LevelReading> readings = new MutableLiveData<>();
    private final CalibrationStore calibration;
    private final LevelSensorRepository repository;

    public LevelViewModel(@NonNull Application application) {
        super(application);
        calibration = new CalibrationStore(application);
        repository = new LevelSensorRepository(application, readings::setValue);
    }
    public LiveData<LevelReading> readings() { return readings; }
    public void start() { repository.start(); }
    public void stop() { repository.stop(); }
    public boolean canCalibrate(LevelReading reading) {
        return reading != null && reading.status == LevelReading.Status.READY
                && reading.support == LevelReading.Support.FACE && reading.stable && reading.faceUp
                && SystemClock.elapsedRealtime() - reading.timestamp < 500;
    }
    public boolean calibrate() {
        LevelReading current = readings.getValue();
        if (!canCalibrate(current)) return false;
        calibration.save(current.sensorType, current.x, current.y);
        readings.setValue(current);
        return true;
    }
    public void reset() {
        calibration.reset();
        if (readings.getValue() != null) readings.setValue(readings.getValue());
    }
    public boolean hasCalibration(int source) { return calibration.has(source); }
    public float[] displayAngles(LevelReading reading, int rotation) {
        return LevelMath.toScreen(reading.x - calibration.x(reading.sensorType),
                reading.y - calibration.y(reading.sensorType), rotation);
    }
    @Override protected void onCleared() { repository.stop(); }
}
