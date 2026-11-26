package com.techtools.app.ui.tools;

import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

public class ElectricalFormulaTest {
    @Test public void solvesFourQuantitiesForResistiveLoad() {
        assertEquals(12, ElectricalFormula.VOLTAGE.calculate(0.5, 24), 0);
        assertEquals(0.5, ElectricalFormula.CURRENT.calculate(12, 24), 0);
        assertEquals(24, ElectricalFormula.RESISTANCE.calculate(12, 0.5), 0);
        assertEquals(6, ElectricalFormula.POWER.calculate(12, 0.5), 0);
    }

    @Test public void rejectsZeroDivisorsAndOverflow() {
        assertThrows(IllegalArgumentException.class, () -> ElectricalFormula.CURRENT.calculate(12, 0));
        assertThrows(IllegalArgumentException.class, () -> ElectricalFormula.RESISTANCE.calculate(0, 0));
        assertThrows(IllegalArgumentException.class, () -> ElectricalFormula.POWER.calculate(Double.MAX_VALUE, 2));
    }
}
