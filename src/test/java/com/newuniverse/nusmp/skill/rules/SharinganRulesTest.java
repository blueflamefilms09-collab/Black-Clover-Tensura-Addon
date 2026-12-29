package com.newuniverse.nusmp.skill.rules;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

class SharinganRulesTest {
    @Test void stagesAndNumbers() {
        assertEquals(1, SharinganRules.stage(0.1, false));
        assertEquals(2, SharinganRules.stage(0.5, false));
        assertEquals(3, SharinganRules.stage(1.0, true));
        assertEquals(0.20, SharinganRules.dodge(1), 1e-9);
        assertEquals(0.25, SharinganRules.dodge(2), 1e-9);
        assertEquals(0.50, SharinganRules.dodge(3), 1e-9);
        assertEquals(0.25, SharinganRules.masteryGain(3), 1e-9);
        assertEquals(0.0, SharinganRules.dodge(0), 1e-9);
    }
    @Test void passiveGivesTwoTomoeFreeOnlyWhenMastered() {
        assertEquals(2, SharinganRules.effectiveStage(3, false, true));
        assertEquals(0, SharinganRules.effectiveStage(2, false, true));
        assertEquals(0, SharinganRules.effectiveStage(3, false, false));
        assertEquals(3, SharinganRules.effectiveStage(3, true, true));
    }
    @Test void drainIsPointTwoFourFourPercent() { assertEquals(2.44, SharinganRules.drain(1000), 1e-9); assertEquals(0.0, SharinganRules.drain(-5), 1e-9); }
}
