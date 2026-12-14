package com.newuniverse.nusmp.skill;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ForgeRulesTest {
    @Test void anvilIsRequiredFirst() {
        assertEquals(ForgeRules.Verdict.NO_ANVIL, ForgeRules.canUse(false, true, true));
        assertEquals(ForgeRules.Verdict.NO_HAMMER, ForgeRules.canUse(true, false, true));
        assertEquals(ForgeRules.Verdict.NOT_OWNER, ForgeRules.canUse(true, true, false));
        assertEquals(ForgeRules.Verdict.OK, ForgeRules.canUse(true, true, true));
    }
    @Test void enchantingIsTheLongestCooldown() {
        assertTrue(ForgeRules.cooldownTicks(ForgeRules.ENGRAVE) <= 200, "5.82.0: at most ten seconds");
        assertTrue(ForgeRules.cooldownTicks(ForgeRules.REFINE) <= 200 && ForgeRules.cooldownTicks(ForgeRules.REFORGE) == 0);
        assertEquals(0, ForgeRules.cooldownTicks(ForgeRules.VAULT));
    }
    @Test void masteryCutsAtMostThirtyPercent() {
        assertEquals(1000, ForgeRules.masteredTicks(1000, 0));
        assertEquals(700, ForgeRules.masteredTicks(1000, 1));
        assertEquals(700, ForgeRules.masteredTicks(1000, 5));
    }
    @Test void modesWrap() {
        assertEquals(0, ForgeRules.nextMode(ForgeRules.MODES - 1, false));
        assertEquals(ForgeRules.MODES - 1, ForgeRules.nextMode(0, true));
    }
}
