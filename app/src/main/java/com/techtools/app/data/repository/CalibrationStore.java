package com.techtools.app.data.repository;

import android.content.Context;
import android.content.SharedPreferences;

/** Offsets are saved in natural-device coordinates, independently for each sensor source. */
public final class CalibrationStore {
    private final SharedPreferences preferences;
    public CalibrationStore(Context context) {
        preferences = context.getSharedPreferences("level_calibration", Context.MODE_PRIVATE);
    }
    public float x(int source) { return preferences.getFloat(source + "_x", 0); }
    public float y(int source) { return preferences.getFloat(source + "_y", 0); }
    public boolean has(int source) { return preferences.contains(source + "_x"); }
    public void save(int source, float x, float y) {
        preferences.edit().putFloat(source + "_x", x).putFloat(source + "_y", y).apply();
    }
    public void reset() { preferences.edit().clear().apply(); }
}
