package com.newuniverse.nusmp.shishou.system;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/** Lane shinso-ui: every cast has its own effect style, no two share a shape, and the numbers stay inside the budget. */
class SystemFxRulesTest {
    @Test
    void everyCastHasItsOwnShape() {
        Set<SystemFxRules.Shape> seen = new HashSet<>();
        for (SystemCastRules.Cast c : SystemCastRules.Cast.values()) {
            SystemFxRules.Style s = SystemFxRules.style(c.ordinal());
            assertNotNull(s, "no effect for " + c.english);
            assertTrue(seen.add(s.shape()), "two casts share the shape " + s.shape());
            assertTrue(s.life() > 0 && s.life() <= SystemFxRules.MAX_LIFE);
            assertTrue(s.size() > 0f);
        }
        assertNull(SystemFxRules.style(-1));
        assertNull(SystemFxRules.style(SystemCastRules.Cast.values().length));
    }

    @Test
    void progressAndFadeAreClamped() {
        assertEquals(0f, SystemFxRules.progress(-3f, 20));
        assertEquals(1f, SystemFxRules.progress(99f, 20));
        assertEquals(0f, SystemFxRules.fade(0f));
        assertEquals(1f, SystemFxRules.fade(0.5f));
        assertEquals(0f, SystemFxRules.fade(1f));
        assertTrue(SystemFxRules.MAX_LIVE * SystemFxRules.MAX_QUADS * 2 <= 1536, "both windings of every live quad fit one render buffer");
    }
}
