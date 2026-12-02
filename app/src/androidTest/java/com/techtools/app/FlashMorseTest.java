package com.techtools.app;

import android.hardware.camera2.CameraManager;
import android.os.Handler;
import android.os.Looper;
import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import org.junit.Test;
import org.junit.runner.RunWith;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.Espresso.pressBack;
import static androidx.test.espresso.action.ViewActions.*;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.*;
import static org.hamcrest.Matchers.not;
import static org.junit.Assert.*;
import static org.junit.Assume.assumeTrue;

@RunWith(AndroidJUnit4.class)
public class FlashMorseTest {
    private void open(String message) {
        onView(withText(R.string.flashlight)).perform(scrollTo(), click());
        onView(withId(R.id.message)).perform(scrollTo(), replaceText(message), closeSoftKeyboard());
    }

    @Test public void previewsAndRestoresTextEvenWithoutFlash() {
        try (ActivityScenario<MainActivity> activity = ActivityScenario.launch(MainActivity.class)) {
            open("SOS 2");
            onView(withId(R.id.preview)).check(matches(withText("... --- ... / ..---")));
            activity.recreate();
            onView(withId(R.id.preview)).check(matches(withText("... --- ... / ..---")));
            onView(withId(R.id.message)).perform(scrollTo(), replaceText("OK#"));
            onView(withId(R.id.transmit)).check(matches(not(isEnabled())));
        }
    }

    @Test public void sendsTwoPulsesAndStopsTheFlashWhenCancelledOrLeaving() throws Exception {
        try (ActivityScenario<MainActivity> activity = ActivityScenario.launch(MainActivity.class)) {
            open("ET");
            AtomicBoolean available = new AtomicBoolean();
            activity.onActivity(a -> available.set(a.findViewById(R.id.transmit).isEnabled()));
            assumeTrue("Hardware de flash indisponível", available.get());
            CameraManager camera = ApplicationProvider.getApplicationContext().getSystemService(CameraManager.class);
            CountDownLatch completed = new CountDownLatch(4);
            CountDownLatch ready = new CountDownLatch(1);
            List<Boolean> pulses = new ArrayList<>();
            CameraManager.TorchCallback observer = new CameraManager.TorchCallback() {
                String emittingId;
                @Override public void onTorchModeChanged(String id, boolean on) {
                    synchronized (pulses) {
                        ready.countDown();
                        if (emittingId == null && on) emittingId = id;
                        if (!id.equals(emittingId)) return;
                        if (pulses.isEmpty() || pulses.get(pulses.size() - 1) != on) {
                            pulses.add(on);
                            completed.countDown();
                        }
                    }
                }
            };
            camera.registerTorchCallback(observer, new Handler(Looper.getMainLooper()));
            try {
                assertTrue(ready.await(3, TimeUnit.SECONDS));
                onView(withId(R.id.transmit)).perform(scrollTo(), click());
                assertTrue(completed.await(6, TimeUnit.SECONDS));
                onView(withId(R.id.transmission_status)).check(matches(withText(R.string.morse_done)));
                synchronized (pulses) { assertEquals(Arrays.asList(true, false, true, false), pulses); }
                onView(withId(R.id.message)).perform(scrollTo(), replaceText("TTTTTT"), closeSoftKeyboard());
                onView(withId(R.id.transmit)).perform(scrollTo(), click());
                onView(withText(R.string.morse_stop)).perform(click());
                onView(withId(R.id.transmission_status)).check(matches(withText(R.string.morse_cancelled)));
                onView(withId(R.id.transmit)).perform(click());
                pressBack();
                // No pending pulse may relight the torch after onPause.
                Thread.sleep(250);
                int count;
                synchronized (pulses) {
                    count = pulses.size();
                    assertFalse(pulses.get(count - 1));
                }
                Thread.sleep(1100);
                synchronized (pulses) { assertEquals(count, pulses.size()); }
            } finally {
                camera.unregisterTorchCallback(observer);
            }
        }
    }
}
