package com.techtools.app;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import org.junit.Test;
import org.junit.runner.RunWith;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.*;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.*;
import static org.hamcrest.Matchers.containsString;

@RunWith(AndroidJUnit4.class)
public class CalculatorModesTest {
    private void open(int mode) {
        onView(withText(R.string.calculator)).perform(scrollTo(), click());
        onView(withId(mode)).perform(scrollTo(), click());
    }

    private void enter(int field, String value) {
        onView(withId(field)).perform(scrollTo(), replaceText(value), closeSoftKeyboard());
    }

    @Test public void energyWorksWithoutATariffAndRestoresTheEstimate() {
        try (ActivityScenario<MainActivity> activity = ActivityScenario.launch(MainActivity.class)) {
            open(R.id.mode_energy);
            enter(R.id.watts, "1500");
            enter(R.id.hours, "2");
            onView(withId(R.id.result)).check(matches(withText("90 kWh")));
            onView(withId(R.id.cost)).check(matches(withEffectiveVisibility(Visibility.GONE)));
            enter(R.id.tariff, "0,80");
            onView(withId(R.id.cost)).check(matches(withText(containsString("72,00"))));
            activity.recreate();
            onView(withId(R.id.mode_energy)).check(matches(isChecked()));
            onView(withId(R.id.cost)).check(matches(withText(containsString("72,00"))));
            enter(R.id.hours, "25");
            onView(withId(R.id.result)).check(matches(withText(R.string.no_value)));
            onView(withId(R.id.cost)).check(matches(withEffectiveVisibility(Visibility.GONE)));
        }
    }

    @Test public void findsCurrentFromRatedWattsAndVoltage() {
        try (ActivityScenario<MainActivity> activity = ActivityScenario.launch(MainActivity.class)) {
            open(R.id.mode_circuit);
            onView(withId(R.id.current)).perform(scrollTo(), click());
            onView(withId(R.id.known_power)).perform(scrollTo(), click());
            enter(R.id.first, "1270");
            enter(R.id.second, "127");
            onView(withId(R.id.result)).check(matches(withText("10 A")));
        }
    }

    @Test public void seriesAndParallelKeepTheirInputsAcrossModesAndRotation() {
        try (ActivityScenario<MainActivity> activity = ActivityScenario.launch(MainActivity.class)) {
            open(R.id.mode_resistors);
            enter(R.id.r_one, "150");
            enter(R.id.r_two, "300");
            onView(withId(R.id.result)).check(matches(withText("450 Ω")));
            onView(withId(R.id.parallel)).perform(scrollTo(), click());
            onView(withId(R.id.result)).check(matches(withText("100 Ω")));
            onView(withId(R.id.mode_circuit)).perform(scrollTo(), click());
            onView(withId(R.id.mode_resistors)).perform(scrollTo(), click());
            activity.recreate();
            onView(withId(R.id.parallel)).check(matches(isChecked()));
            onView(withId(R.id.result)).check(matches(withText("100 Ω")));
        }
    }
}
