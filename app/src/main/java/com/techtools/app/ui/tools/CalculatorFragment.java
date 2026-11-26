package com.techtools.app.ui.tools;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.techtools.app.R;
import com.techtools.app.databinding.FragmentCalculatorBinding;
import java.text.DecimalFormat;
import java.util.Locale;

public final class CalculatorFragment extends Fragment {
    public CalculatorFragment() { super(R.layout.fragment_calculator); }

    @Override public void onViewCreated(@NonNull View view, @Nullable Bundle state) {
        FragmentCalculatorBinding ui = FragmentCalculatorBinding.bind(view);
        ArrayAdapter<ElectricalFormula> adapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item, ElectricalFormula.values());
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        ui.formula.setAdapter(adapter);
        ui.formula.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onNothingSelected(AdapterView<?> parent) { }
            @Override public void onItemSelected(AdapterView<?> parent, View item, int index, long id) { update(ui); }
        });
        TextWatcher watcher = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { update(ui); }
            @Override public void afterTextChanged(Editable text) { }
        };
        ui.first.addTextChangedListener(watcher);
        ui.second.addTextChangedListener(watcher);
        update(ui);
    }

    private void update(FragmentCalculatorBinding ui) {
        ElectricalFormula formula = (ElectricalFormula) ui.formula.getSelectedItem();
        if (formula == null) return;
        ui.firstLabel.setText(formula.first);
        ui.secondLabel.setText(formula.second);
        String a = ui.first.getText().toString().trim().replace(',', '.');
        String b = ui.second.getText().toString().trim().replace(',', '.');
        if (a.isEmpty() || b.isEmpty()) {
            ui.result.setText(R.string.calculator_enter_values);
            return;
        }
        try {
            double result = formula.calculate(Double.parseDouble(a), Double.parseDouble(b));
            double abs = Math.abs(result);
            DecimalFormat format = new DecimalFormat(abs != 0 && (abs < 0.000001 || abs >= 1e9) ? "0.######E0" : "0.######");
            ui.result.setText(String.format(Locale.getDefault(), "%s %s", format.format(result), formula.unit));
        } catch (IllegalArgumentException e) {
            ui.result.setText(R.string.calculator_invalid_values);
        }
    }
}
