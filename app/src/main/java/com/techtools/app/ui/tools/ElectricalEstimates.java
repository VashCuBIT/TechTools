package com.techtools.app.ui.tools;

final class ElectricalEstimates {
    private ElectricalEstimates() { }

    static double energyKwh(double watts, double hoursPerDay, int days) {
        if (hoursPerDay > 24 || days < 1) throw new IllegalArgumentException();
        return nonnegative(nonnegative(watts) / 1000 * nonnegative(hoursPerDay) * days);
    }

    static double cost(double energyKwh, double tariff) {
        return nonnegative(nonnegative(energyKwh) * nonnegative(tariff));
    }

    static double equivalentResistance(double first, double second, boolean parallel) {
        double smaller = Math.min(nonnegative(first), nonnegative(second));
        double larger = Math.max(first, second);
        if (!parallel) return nonnegative(smaller + larger);
        if (smaller == 0) return 0;
        // Equivalent to R1 × R2 / (R1 + R2), without overflowing the intermediate product.
        return smaller / (1 + smaller / larger);
    }

    private static double nonnegative(double value) {
        if (!Double.isFinite(value) || value < 0) throw new IllegalArgumentException();
        return value;
    }
}
