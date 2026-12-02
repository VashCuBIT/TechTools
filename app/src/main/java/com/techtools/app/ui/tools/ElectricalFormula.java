package com.techtools.app.ui.tools;

public enum ElectricalFormula {
    VOLTAGE("Tensão · V = I × R", "Corrente (A)", "Resistência (Ω)", "V"),
    CURRENT("Corrente · I = V / R", "Tensão (V)", "Resistência (Ω)", "A"),
    RESISTANCE("Resistência · R = V / I", "Tensão (V)", "Corrente (A)", "Ω"),
    POWER("Potência · P = V × I", "Tensão (V)", "Corrente (A)", "W"),
    CURRENT_FROM_POWER("Corrente · I = P / V", "Potência (W)", "Tensão (V)", "A"),
    VOLTAGE_FROM_POWER("Tensão · V = P / I", "Potência (W)", "Corrente (A)", "V");

    private final String title;
    final String first, second, unit;
    ElectricalFormula(String title, String first, String second, String unit) {
        this.title = title;
        this.first = first;
        this.second = second;
        this.unit = unit;
    }

    @Override public String toString() { return title; }

    public double calculate(double a, double b) {
        double result = switch (this) {
            case VOLTAGE, POWER -> a * b;
            case CURRENT, RESISTANCE, CURRENT_FROM_POWER, VOLTAGE_FROM_POWER -> a / b;
        };
        if (!Double.isFinite(a) || !Double.isFinite(b) || !Double.isFinite(result))
            throw new IllegalArgumentException("Confira os valores e o divisor.");
        return result;
    }
}
