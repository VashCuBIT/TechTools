package com.techtools.app.data.model;

import androidx.annotation.StringRes;
import com.techtools.app.R;

/** Logical modules: one app module keeps the first academic milestone simple. */
public enum ToolModule {
    LEVEL(R.string.level_title), COMPASS(R.string.compass), SOUND(R.string.sound),
    NETWORK(R.string.network), GPS(R.string.gps), CAMERA(R.string.camera),
    FLASHLIGHT(R.string.flashlight), CALCULATOR(R.string.calculator);

    @StringRes public final int title;
    ToolModule(@StringRes int title) { this.title = title; }
}
