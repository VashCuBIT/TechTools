package com.techtools.app;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import org.junit.Test;
import org.junit.runner.RunWith;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.Espresso.pressBack;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.scrollTo;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.*;

@RunWith(AndroidJUnit4.class)
public class NavigationTest {
    @Test public void opensLevelAndReturnsToDashboardAfterRecreation() {
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            onView(withId(R.id.open_level)).perform(scrollTo(), click());
            onView(withId(R.id.angle_x)).check(matches(isDisplayed()));
            scenario.recreate();
            onView(withId(R.id.angle_y)).check(matches(isDisplayed()));
            onView(withId(R.id.reset)).perform(scrollTo(), click());
            pressBack();
            onView(withId(R.id.open_level)).check(matches(isDisplayed()));
        }
    }
    @Test public void plannedModuleExplainsItsStatus() {
        try (ActivityScenario<MainActivity> ignored = ActivityScenario.launch(MainActivity.class)) {
            onView(withText(R.string.compass)).perform(scrollTo(), click());
            onView(withText(R.string.planned_detail)).check(matches(isDisplayed()));
            pressBack();
            onView(withId(R.id.open_level)).check(matches(isDisplayed()));
        }
    }
}
