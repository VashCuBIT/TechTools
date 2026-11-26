package com.techtools.app.ui.dashboard;

import android.os.Bundle;
import android.view.View;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.techtools.app.MainActivity;
import com.techtools.app.R;
import com.techtools.app.data.model.ToolModule;
import com.techtools.app.databinding.FragmentDashboardBinding;
import com.techtools.app.databinding.ItemModuleBinding;

public class DashboardFragment extends Fragment {
    public DashboardFragment() { super(R.layout.fragment_dashboard); }

    @Override public void onViewCreated(@NonNull View view, @Nullable Bundle state) {
        FragmentDashboardBinding binding = FragmentDashboardBinding.bind(view);
        binding.openLevel.setOnClickListener(v -> open(ToolModule.LEVEL));
        for (ToolModule module : ToolModule.values()) {
            if (module == ToolModule.LEVEL) continue;
            ItemModuleBinding item = ItemModuleBinding.inflate(getLayoutInflater(), binding.moduleList, false);
            item.getRoot().setText(module.title);
            if (module != ToolModule.COMPASS && module != ToolModule.SOUND && module != ToolModule.NETWORK && module != ToolModule.GPS && module != ToolModule.CAMERA && module != ToolModule.FLASHLIGHT) {
                item.getRoot().setContentDescription(getString(module.title) + ". " + getString(R.string.planned));
            }
            item.getRoot().setOnClickListener(v -> open(module));
            binding.moduleList.addView(item.getRoot());
        }
    }

    private void open(ToolModule module) { ((MainActivity) requireActivity()).openModule(module); }
}
