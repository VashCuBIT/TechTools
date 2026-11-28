package com.techtools.app.ui.tools;

import android.os.Bundle;
import android.content.res.ColorStateList;
import com.techtools.app.data.model.ToolModule;
import android.view.View;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.techtools.app.R;
import com.techtools.app.databinding.FragmentInstrumentBinding;

public abstract class InstrumentFragment extends Fragment {
    protected FragmentInstrumentBinding ui;

    protected InstrumentFragment() { super(R.layout.fragment_instrument); }

    @Override public void onViewCreated(@NonNull View view, @Nullable Bundle state) {
        ui = FragmentInstrumentBinding.bind(view);
        ToolModule tool = ToolModule.valueOf(java.util.Objects.requireNonNull(getTag()));
        int accent = requireContext().getColor(tool.group.accent);
        ui.instrumentIcon.setImageResource(tool.icon);
        ui.instrumentIcon.setImageTintList(ColorStateList.valueOf(accent));
        ui.reading.setTextColor(accent);
        configure();
    }

    protected abstract void configure();

    protected void setLoading(int message) {
        if (ui == null) return;
        if (message != 0) ui.loadingLabel.setText(message);
        ui.loading.setVisibility(message == 0 ? View.GONE : View.VISIBLE);
    }

    protected void action(String label, Runnable listener) {
        ui.action.setText(label);
        ui.action.setVisibility(View.VISIBLE);
        ui.action.setOnClickListener(v -> listener.run());
    }

    @Override public void onDestroyView() {
        super.onDestroyView();
        ui = null;
    }
}
