package com.techtools.app.data.model;

import androidx.annotation.ColorRes;
import androidx.annotation.DrawableRes;
import androidx.annotation.StringRes;
import com.techtools.app.R;

public enum ToolModule {
    LEVEL(R.string.level_title, R.string.level_summary, R.drawable.ic_tool_level, R.drawable.plate_level, Group.MEASURE),
    COMPASS(R.string.compass, R.string.compass_summary, R.drawable.ic_tool_compass, R.drawable.plate_compass, Group.MEASURE),
    SOUND(R.string.sound, R.string.sound_summary, R.drawable.ic_tool_sound, R.drawable.plate_sound, Group.MEASURE),
    NETWORK(R.string.network, R.string.network_summary, R.drawable.ic_tool_network, R.drawable.plate_network, Group.DIAGNOSE),
    GPS(R.string.gps, R.string.gps_summary, R.drawable.ic_tool_gps, R.drawable.plate_gps, Group.DIAGNOSE),
    CAMERA(R.string.camera, R.string.photo_summary, R.drawable.ic_tool_camera, R.drawable.plate_camera, Group.UTILITIES),
    FLASHLIGHT(R.string.flashlight, R.string.flash_summary, R.drawable.ic_tool_flashlight, R.drawable.plate_flashlight, Group.UTILITIES),
    CALCULATOR(R.string.calculator, R.string.calc_summary, R.drawable.ic_tool_calculator, R.drawable.plate_calculator, Group.UTILITIES);

    public enum Group {
        MEASURE(R.id.measure, R.color.cyan),
        DIAGNOSE(R.id.diagnose, R.color.field_teal),
        UTILITIES(R.id.utilities, R.color.field_amber);

        public final int filterId;
        @ColorRes public final int accent;
        Group(int filterId, @ColorRes int accent) {
            this.filterId = filterId;
            this.accent = accent;
        }
    }

    @StringRes public final int title, summary;
    @DrawableRes public final int icon, illustration;
    public final Group group;

    ToolModule(int title, int summary, int icon, int illustration, Group group) {
        this.title = title;
        this.summary = summary;
        this.icon = icon;
        this.illustration = illustration;
        this.group = group;
    }
}
