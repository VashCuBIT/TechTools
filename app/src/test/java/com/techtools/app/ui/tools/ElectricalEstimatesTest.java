package com.techtools.app.ui.tools;

import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

public class ElectricalEstimatesTest {
    @Test public void convertsWattsAndUsageIntoEnergyAndCost() {
        double energy = ElectricalEstimates.energyKwh(1500, 0.5, 30);
        assertEquals(22.5, energy, 0);
        assertEquals(18, ElectricalEstimates.cost(energy, 0.8), 1e-9);
        assertEquals(0, ElectricalEstimates.energyKwh(1000, 0, 30), 0);
        assertEquals(24, ElectricalEstimates.energyKwh(1000, 24, 1), 0);
        assertEquals(0, ElectricalEstimates.cost(energy, 0), 0);
    }

    @Test public void rejectsImpossibleUsageAndUnrepresentableCost() {
        assertThrows(IllegalArgumentException.class, () -> ElectricalEstimates.energyKwh(60, 25, 1));
        assertThrows(IllegalArgumentException.class, () -> ElectricalEstimates.energyKwh(60, 1, 0));
        assertThrows(IllegalArgumentException.class, () -> ElectricalEstimates.energyKwh(-60, 1, 1));
        assertThrows(IllegalArgumentException.class, () -> ElectricalEstimates.cost(1, -1));
        assertThrows(IllegalArgumentException.class, () -> ElectricalEstimates.cost(Double.MAX_VALUE, 2));
    }

    @Test public void combinesTwoResistorsIncludingShortCircuits() {
        assertEquals(450, ElectricalEstimates.equivalentResistance(150, 300, false), 0);
        assertEquals(100, ElectricalEstimates.equivalentResistance(150, 300, true), 0);
        assertEquals(0, ElectricalEstimates.equivalentResistance(0, 100, true), 0);
        assertEquals(0, ElectricalEstimates.equivalentResistance(0, 0, true), 0);
        assertEquals(Double.MAX_VALUE/2, ElectricalEstimates.equivalentResistance(Double.MAX_VALUE, Double.MAX_VALUE, true), 0);
        assertThrows(IllegalArgumentException.class, () -> ElectricalEstimates.equivalentResistance(-1, 20, true));
    }
}
