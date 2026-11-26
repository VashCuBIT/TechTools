package com.techtools.app;

import android.content.Context;
import android.hardware.Sensor;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import com.techtools.app.data.repository.CalibrationStore;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class CalibrationStoreTest {
    @Test public void persistsReferencePerSourceAndResetsAllOffsets() {
        Context context = ApplicationProvider.getApplicationContext();
        CalibrationStore store = new CalibrationStore(context);
        store.reset();
        try {
            store.save(Sensor.TYPE_GRAVITY, 12.5f, -4f);
            CalibrationStore reopened = new CalibrationStore(context);
            assertTrue(reopened.has(Sensor.TYPE_GRAVITY));
            assertEquals(12.5f, reopened.x(Sensor.TYPE_GRAVITY), 0.001f);
            assertEquals(-4f, reopened.y(Sensor.TYPE_GRAVITY), 0.001f);
            assertFalse(reopened.has(Sensor.TYPE_ACCELEROMETER));
            assertEquals(0f, reopened.x(Sensor.TYPE_ACCELEROMETER), 0.001f);
            reopened.reset();
            assertFalse(store.has(Sensor.TYPE_GRAVITY));
            assertEquals(0f, store.y(Sensor.TYPE_GRAVITY), 0.001f);
        } finally {
            store.reset();
        }
    }
}
