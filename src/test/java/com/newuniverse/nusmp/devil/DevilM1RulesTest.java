package com.newuniverse.nusmp.devil;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DevilM1RulesTest {
    @Test void everyAttributeHasABoundedPlan() {
        for (DevilAttribute a : DevilAttribute.values()) {
            var p = DevilM1Rules.plan(a);
            assertNotNull(p, a.name());
            assertTrue(p.extras() >= 0 && p.extras() <= DevilM1Rules.MAX_EXTRAS, a.name());
            assertTrue(p.radius() >= 0 && p.radius() <= 6.0, a.name());
            assertTrue(p.magic() >= 0 && p.magic() <= 0.5, a.name());
        }
    }

    @Test void timeStopsAndDecaysAndCurseCurses() {
        var t = DevilM1Rules.plan(DevilAttribute.TIME);
        assertTrue(t.freeze());
        assertTrue(t.parts().stream().anyMatch(x -> x.id().equals("minecraft:slowness") && x.amp() >= 5));
        assertTrue(t.parts().stream().anyMatch(x -> x.id().equals("minecraft:wither")));
        var c = DevilM1Rules.plan(DevilAttribute.CURSE);
        assertTrue(c.parts().stream().anyMatch(x -> x.id().equals("minecraft:unluck")));
        assertTrue(DevilM1Rules.custom(DevilAttribute.TIME) && DevilM1Rules.custom(DevilAttribute.CURSE));
        assertFalse(DevilM1Rules.custom(DevilAttribute.NONE));
    }

    @Test void boostIsBoundedAndZeroWithoutAPower() {
        assertEquals(0.0, DevilM1Rules.boost(0.0));
        assertEquals(0.0, DevilM1Rules.boost(-1.0));
        assertEquals(DevilM1Rules.MAX_BOOST, DevilM1Rules.boost(100.0));
        assertEquals(0.0, DevilM1Rules.spellShare(0.0));
        assertEquals(DevilM1Rules.MAX_SPELL_SHARE, DevilM1Rules.spellShare(100.0));
    }

    @Test void magicDamageIsBounded() {
        var p = DevilM1Rules.plan(DevilAttribute.SPATIAL);
        assertEquals(0f, DevilM1Rules.magicDamage(0f, p, 1.0, 1.0));
        assertEquals(0f, DevilM1Rules.magicDamage(10f, p, 0.0, 1.0));
        assertTrue(DevilM1Rules.magicDamage(10f, p, 1.5, 10.0) <= 30f);
        assertTrue(DevilM1Rules.magicDamage(10f, p, 1.0, 1.0) > 0f);
    }

    @Test void ticksShrinkWithAWeakDevilAndNeverVanish() {
        assertTrue(DevilM1Rules.ticks(100, 0.1) < DevilM1Rules.ticks(100, 1.0));
        assertTrue(DevilM1Rules.ticks(1, 0.0) >= 10);
    }
}
