package com.techtools.app;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import org.junit.Test;
import org.junit.runner.RunWith;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.Espresso.pressBack;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.action.ViewActions.scrollTo;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.assertion.ViewAssertions.doesNotExist;
import static androidx.test.espresso.matcher.ViewMatchers.*;

@RunWith(AndroidJUnit4.class)
public class NavigationTest {
    @Test public void opensLevelAndReturnsToDashboardAfterRecreation() {
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            onView(withId(R.id.open_level)).perform(scrollTo(), click());
            onView(withId(R.id.angle_x)).check(matches(isDisplayed()));
            scenario.recreate();
            onView(withId(R.id.angle_y)).check(matches(isDisplayed()));
            java.util.concurrent.atomic.AtomicBoolean flat = new java.util.concurrent.atomic.AtomicBoolean();
            scenario.onActivity(activity -> flat.set(activity.findViewById(R.id.reset).getVisibility() == android.view.View.VISIBLE));
            if (flat.get()) {
                onView(withId(R.id.reset)).perform(scrollTo(), click());
            } else {
                onView(withId(R.id.horizon)).perform(scrollTo()).check(matches(isDisplayed()));
                onView(withId(R.id.label_x)).check(matches(org.hamcrest.Matchers.anyOf(
                        withText(R.string.edge_long), withText(R.string.edge_short))));
            }
            pressBack();
            onView(withId(R.id.open_level)).check(matches(isDisplayed()));
        }
    }
    @Test public void calculatesVoltageAndKeepsInputsAfterRecreation() {
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            onView(withText(R.string.calculator)).perform(scrollTo(), click());
            onView(withId(R.id.first)).perform(replaceText("2"));
            onView(withId(R.id.second)).perform(replaceText("6"));
            onView(withId(R.id.result)).check(matches(withText("12 V")));
            scenario.recreate();
            onView(withId(R.id.result)).check(matches(withText("12 V")));
        }
    }

    @Test public void sensorDetailsCanBeExpandedAndClosed() {
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            onView(withId(R.id.open_level)).perform(scrollTo(), click());
            onView(withId(R.id.toggle_details)).perform(scrollTo(), click());
            onView(withId(R.id.source)).perform(scrollTo()).check(matches(isDisplayed()));
            scenario.recreate();
            onView(withId(R.id.toggle_details)).perform(scrollTo()).check(matches(withText(R.string.hide_level_details)));
            onView(withId(R.id.toggle_details)).perform(click());
            onView(withId(R.id.details)).check(matches(withEffectiveVisibility(Visibility.GONE)));
        }
    }

    @Test public void switchesFormulaAndRestoresPowerResult() {
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            onView(withText(R.string.calculator)).perform(scrollTo(), click());
            onView(withId(R.id.power)).perform(scrollTo(), click());
            onView(withId(R.id.first)).perform(replaceText("12"));
            onView(withId(R.id.second)).perform(replaceText("2"));
            onView(withId(R.id.result)).check(matches(withText("24 W")));
            scenario.recreate();
            onView(withId(R.id.power)).check(matches(isChecked()));
            onView(withId(R.id.result)).check(matches(withText("24 W")));
        }
    }

    @Test public void filterSurvivesRecreationAndReturnFromTool() {
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            onView(withId(R.id.diagnose)).perform(click());
            onView(withText(R.string.compass)).check(doesNotExist());
            onView(withText(R.string.network)).check(matches(isDisplayed()));
            scenario.recreate();
            onView(withId(R.id.diagnose)).check(matches(isChecked()));
            onView(withText(R.string.gps)).perform(click());
            pressBack();
            onView(withId(R.id.diagnose)).check(matches(isChecked()));
            onView(withText(R.string.calculator)).check(doesNotExist());
            onView(withId(R.id.all_tools)).perform(click());
            onView(withId(R.id.open_level)).check(matches(isDisplayed()));
        }
    }

    @Test public void opensEachInstrumentAndReturnsToCatalog() {
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            int[] modules = {R.string.compass, R.string.sound, R.string.network, R.string.gps,
                    R.string.camera, R.string.flashlight, R.string.calculator};
            for (int title : modules) {
                onView(withText(title)).perform(scrollTo(), click());
                int reading = title == R.string.calculator ? R.id.result : R.id.reading;
                onView(withId(reading)).check(matches(isDisplayed()));
                scenario.recreate();
                onView(withId(reading)).check(matches(isDisplayed()));
                pressBack();
            }
        }
    }
}
