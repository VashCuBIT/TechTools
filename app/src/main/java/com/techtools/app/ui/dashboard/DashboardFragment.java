package com.techtools.app.ui.dashboard;

import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.Space;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.graphics.ColorUtils;
import androidx.fragment.app.Fragment;
import com.techtools.app.MainActivity;
import com.techtools.app.R;
import com.techtools.app.data.model.ToolModule;
import com.techtools.app.databinding.FragmentDashboardBinding;
import com.techtools.app.databinding.ItemModuleBinding;

public class DashboardFragment extends Fragment {
    private int filter = R.id.all_tools;

    public DashboardFragment() { super(R.layout.fragment_dashboard); }

    @Override public void onCreate(@Nullable Bundle state) {
        super.onCreate(state);
        if (state != null) filter = state.getInt("filter", R.id.all_tools);
    }

    @Override public void onSaveInstanceState(@NonNull Bundle state) {
        super.onSaveInstanceState(state);
        state.putInt("filter", filter);
    }

    @Override public void onViewCreated(@NonNull View view, @Nullable Bundle state) {
        FragmentDashboardBinding ui = FragmentDashboardBinding.bind(view);
        ui.filters.check(filter);
        showModules(ui.moduleList);
        ui.filters.setOnCheckedStateChangeListener((group, checked) -> {
            if (checked.isEmpty() || checked.get(0) == filter) return;
            filter = checked.get(0);
            showModules(ui.moduleList);
            ui.getRoot().scrollTo(0, 0);
        });
    }

    private void showModules(LinearLayout list) {
        list.removeAllViews();
        Configuration config = getResources().getConfiguration();
        float usableWidth = config.screenWidthDp / Math.max(1f, config.fontScale);
        int columns = usableWidth >= 680 ? 3 : usableWidth >= 355 ? 2 : 1;
        int gap = getResources().getDimensionPixelSize(R.dimen.tile_gap);
        LinearLayout row = null;
        for (ToolModule tool : ToolModule.values()) {
            if (filter != R.id.all_tools && filter != tool.group.filterId) continue;
            if (row == null || row.getChildCount() == columns) {
                row = new LinearLayout(requireContext());
                row.setBaselineAligned(false);
                LinearLayout.LayoutParams size = new LinearLayout.LayoutParams(-1, -2);
                if (list.getChildCount() > 0) size.topMargin = gap;
                list.addView(row, size);
            }
            ItemModuleBinding tile = ItemModuleBinding.inflate(getLayoutInflater(), row, false);
            int accent = requireContext().getColor(tool.group.accent);
            tile.icon.setImageResource(tool.icon);
            tile.icon.setImageTintList(ColorStateList.valueOf(accent));
            int tint = ColorUtils.blendARGB(requireContext().getColor(R.color.tile), accent, 0.12f);
            tile.icon.setBackgroundTintList(ColorStateList.valueOf(tint));
            tile.title.setText(tool.title);
            tile.summary.setText(tool.summary);
            if (tool == ToolModule.LEVEL) tile.getRoot().setId(R.id.open_level);
            tile.getRoot().setContentDescription(getString(tool.title) + ". " + getString(tool.summary));
            tile.getRoot().setOnClickListener(v -> ((MainActivity) requireActivity()).openModule(tool));
            row.addView(tile.getRoot(), cellSize(row, gap));
        }
        while (row != null && row.getChildCount() < columns) {
            row.addView(new Space(requireContext()), cellSize(row, gap));
        }
    }

    private LinearLayout.LayoutParams cellSize(LinearLayout row, int gap) {
        LinearLayout.LayoutParams size = new LinearLayout.LayoutParams(0, -1, 1);
        if (row.getChildCount() > 0) size.setMarginStart(gap);
        return size;
    }
}
