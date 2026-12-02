package com.techtools.app.ui.tools;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.google.android.material.textfield.TextInputLayout;
import com.techtools.app.R;
import com.techtools.app.databinding.FragmentCalculatorBinding;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.Locale;

public final class CalculatorFragment extends Fragment {
    private final DecimalFormat decimal = new DecimalFormat("0.######");
    private final DecimalFormat scientific = new DecimalFormat("0.######E0");
    private final NumberFormat reais = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR"));

    public CalculatorFragment() { super(R.layout.fragment_calculator); }

    @Override public void onViewCreated(@NonNull View view, @Nullable Bundle state) {
        FragmentCalculatorBinding ui = FragmentCalculatorBinding.bind(view);
        ui.modes.setOnCheckedStateChangeListener((group, ids) -> update(ui));
        ui.knownPower.setOnCheckedChangeListener((button, checked) -> update(ui));
        ui.formula.addOnButtonCheckedListener((group, id, checked) -> {
            if (checked) update(ui);
        });
        ui.association.addOnButtonCheckedListener((group, id, checked) -> {
            if (checked) update(ui);
        });
        TextWatcher watcher = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { update(ui); }
            @Override public void afterTextChanged(Editable text) { }
        };
        for (EditText input : new EditText[] {ui.first, ui.second, ui.watts, ui.hours, ui.days,
                ui.tariff, ui.rOne, ui.rTwo}) input.addTextChangedListener(watcher);
        update(ui);
    }

    @Override public void onViewStateRestored(@Nullable Bundle state) {
        super.onViewStateRestored(state);
        update(FragmentCalculatorBinding.bind(requireView()));
    }

    private void update(FragmentCalculatorBinding ui) {
        int mode = ui.modes.getCheckedChipId();
        boolean energy = mode == R.id.mode_energy;
        boolean resistors = mode == R.id.mode_resistors;
        ui.circuitPanel.setVisibility(energy || resistors ? View.GONE : View.VISIBLE);
        ui.energyPanel.setVisibility(energy ? View.VISIBLE : View.GONE);
        ui.resistorsPanel.setVisibility(resistors ? View.VISIBLE : View.GONE);
        ui.cost.setVisibility(View.GONE);
        ui.result.setText(R.string.no_value);
        if (energy) showEnergy(ui);
        else if (resistors) showResistance(ui);
        else showCircuit(ui);
    }

    private void showCircuit(FragmentCalculatorBinding ui) {
        int selected = ui.formula.getCheckedButtonId();
        ElectricalFormula formula = ElectricalFormula.VOLTAGE;
        if (selected == R.id.current) formula = ElectricalFormula.CURRENT;
        else if (selected == R.id.resistance) formula = ElectricalFormula.RESISTANCE;
        else if (selected == R.id.power) formula = ElectricalFormula.POWER;
        boolean supportsPowerInput = formula == ElectricalFormula.VOLTAGE || formula == ElectricalFormula.CURRENT;
        ui.knownPower.setVisibility(supportsPowerInput ? View.VISIBLE : View.GONE);
        if (supportsPowerInput && ui.knownPower.isChecked()) {
            formula = formula == ElectricalFormula.VOLTAGE
                    ? ElectricalFormula.VOLTAGE_FROM_POWER : ElectricalFormula.CURRENT_FROM_POWER;
        }
        ui.equation.setText(formula.toString());
        ui.firstLabel.setHint(formula.first);
        ui.secondLabel.setHint(formula.second);
        Double a = read(ui.firstLabel);
        Double b = read(ui.secondLabel);
        if (a == null || b == null) return;
        try {
            ui.result.setText(amount(formula.calculate(a, b), formula.unit));
        } catch (IllegalArgumentException e) {
            ui.secondLabel.setError(getString(R.string.calculator_invalid_values));
        }
    }

    private void showEnergy(FragmentCalculatorBinding ui) {
        ui.equation.setText(R.string.calc_energy_equation);
        Double watts = readNonnegative(ui.wattsLabel);
        Double hours = readNonnegative(ui.hoursLabel);
        Double days = read(ui.daysLabel);
        Double tariff = readNonnegative(ui.tariffLabel);
        if (hours != null && hours > 24) {
            ui.hoursLabel.setError(getString(R.string.calc_hours_error));
            hours = null;
        }
        if (days != null && (days < 1 || days > Integer.MAX_VALUE || days != Math.rint(days))) {
            ui.daysLabel.setError(getString(R.string.calc_days_error));
            days = null;
        }
        if (watts == null || hours == null || days == null) return;
        final double kwh;
        try {
            kwh = ElectricalEstimates.energyKwh(watts, hours, days.intValue());
        } catch (IllegalArgumentException e) {
            ui.wattsLabel.setError(getString(R.string.calc_range_error));
            return;
        }
        ui.result.setText(amount(kwh, "kWh"));
        if (tariff == null) return;
        try {
            ui.cost.setText(getString(R.string.calc_cost, reais.format(ElectricalEstimates.cost(kwh, tariff))));
            ui.cost.setVisibility(View.VISIBLE);
        } catch (IllegalArgumentException e) {
            ui.tariffLabel.setError(getString(R.string.calc_range_error));
        }
    }

    private void showResistance(FragmentCalculatorBinding ui) {
        boolean parallel = ui.association.getCheckedButtonId() == R.id.parallel;
        ui.equation.setText(parallel ? R.string.calc_parallel_equation : R.string.calc_series_equation);
        Double a = readNonnegative(ui.rOneLabel);
        Double b = readNonnegative(ui.rTwoLabel);
        if (a == null || b == null) return;
        try {
            ui.result.setText(amount(ElectricalEstimates.equivalentResistance(a, b, parallel), "Ω"));
        } catch (IllegalArgumentException e) {
            ui.rTwoLabel.setError(getString(R.string.calc_range_error));
        }
    }

    private Double readNonnegative(TextInputLayout field) {
        Double value = read(field);
        if (value != null && value < 0) {
            field.setError(getString(R.string.calc_positive_error));
            return null;
        }
        return value;
    }

    private Double read(TextInputLayout field) {
        String text = field.getEditText().getText().toString().trim().replace(',', '.');
        field.setError(null);
        if (text.isEmpty()) return null;
        try {
            double value = Double.parseDouble(text);
            if (Double.isFinite(value)) return value;
        } catch (NumberFormatException ignored) {
            // A partially typed decimal is handled like any other invalid input.
        }
        field.setError(getString(R.string.calc_number_error));
        return null;
    }

    private String amount(double value, String unit) {
        double abs = Math.abs(value);
        DecimalFormat format = abs != 0 && (abs < 0.000001 || abs >= 1e9) ? scientific : decimal;
        return format.format(value) + " " + unit;
    }
}
