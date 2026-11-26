package com.techtools.app.ui.dashboard;

import android.os.Bundle;
import android.view.View;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.techtools.app.R;
import com.techtools.app.data.model.ToolModule;
import com.techtools.app.databinding.FragmentPlannedBinding;

public class PlannedFragment extends Fragment {
    public PlannedFragment() { super(R.layout.fragment_planned); }
    public static PlannedFragment create(ToolModule module) {
        PlannedFragment fragment = new PlannedFragment();
        Bundle args = new Bundle();
        args.putString("module", module.name());
        fragment.setArguments(args);
        return fragment;
    }
    @Override public void onViewCreated(@NonNull View view, @Nullable Bundle state) {
        ToolModule module = ToolModule.valueOf(requireArguments().getString("module"));
        FragmentPlannedBinding.bind(view).moduleTitle.setText(module.title);
    }
}
