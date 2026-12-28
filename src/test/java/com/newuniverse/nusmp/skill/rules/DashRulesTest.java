package com.newuniverse.nusmp.skill.rules;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DashRulesTest {
    @Test
    void aDashLandsOnTheFeetNotTheEyes() {
        assertEquals(64.0, DashRules.footY(65.62, 1.62, 64), 1e-9, "level look stays level");
        assertEquals(64.0, DashRules.footY(64, 1.62, 64), 1e-9, "looking down at flat ground does not sink");
        assertEquals(54.0, DashRules.footY(54, 1.62, 64), 1e-9, "down into a valley");
        assertEquals(70.38, DashRules.footY(72, 1.62, 64), 1e-9, "up a slope or into the air");
    }
}
