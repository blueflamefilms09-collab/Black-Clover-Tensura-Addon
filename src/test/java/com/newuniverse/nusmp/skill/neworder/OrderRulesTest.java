package com.newuniverse.nusmp.skill.neworder;

import com.newuniverse.nusmp.skill.neworder.OrderRules.BodyShape;
import com.newuniverse.nusmp.skill.neworder.OrderRules.Rule;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** The pure rules of New Order and Themis: seals, waits, limits, and the promise that Themis is never weaker. */
class OrderRulesTest {
    @Test
    void theOrderOfTheRulesNeverChanges() {
        // the ordinal is the skill mode, the row of the ribbon sheet and the cell of the seal sheet: append only
        assertEquals("[BODY, WEAPON, GIANT, VACUUM, BIND, VOLLEY, CATCH, WALL, REBEL, HAZARD, FOOTING, SLICK, SHOVE, HEAL_CUT, WORLD, GRAVITY, SANCTUARY, REFUSE]", java.util.Arrays.toString(Rule.values()));
        assertEquals(14, OrderRules.NEW_ORDER_MODES);
    }

    @Test
    void newOrderHasTwoSealsAndThemisHasSmallOnes() {
        boolean[] none = new boolean[4], two = {true, true, false, false};
        long[] rest = new long[4];
        assertTrue(OrderRules.slot(Rule.GIANT, none, rest, 100, 0) >= 0);
        assertEquals(-1, OrderRules.slot(Rule.SHOVE, two, rest, 100, 0), "New Order: two rules and no more");
        assertTrue(OrderRules.slot(Rule.SHOVE, two, rest, 100, 1) >= 2, "Themis: a small rule still fits");
        assertEquals(-1, OrderRules.slot(Rule.GIANT, two, rest, 100, 2), "a great rule never sits in a small seal");
        assertEquals(-2, OrderRules.slot(Rule.GIANT, none, new long[]{200, 200, 0, 0}, 100, 0), "resting seals are not free");
        assertEquals(0, OrderRules.smallSlots(false, 1.0));
        assertEquals(1, OrderRules.smallSlots(true, 0.0));
        assertEquals(2, OrderRules.smallSlots(true, 0.5));
    }

    @Test
    void onlyThemisSpeaksTheFourLaws() {
        for (Rule r : Rule.values()) {
            assertEquals(!r.themis, OrderRules.open(r, false, 1.0), r + " with a mastered New Order");
            if (!r.themis) assertTrue(OrderRules.open(r, true, 0.0), r + " must stay open after the evolution");
        }
    }

    @Test
    void themisIsNeverWeaker() {
        for (Rule r : Rule.values()) assertTrue(OrderRules.raw(r, true) >= OrderRules.raw(r, false), r.toString());
        assertTrue(OrderRules.THEMIS_STRONG >= OrderRules.body(BodyShape.STRONG, 1.0));
    }

    @Test
    void cutsStopAtFortyPercent() {
        assertEquals(0.60, OrderRules.left(0.9, true), 1e-9);
        assertEquals(0.90, OrderRules.left(0, true), 1e-9);
        assertEquals(1.0, OrderRules.left(0, false), 1e-9);
        for (double m = 0; m <= 1; m += 0.25) assertTrue(OrderRules.left(OrderRules.body(BodyShape.TOUGH, m), true) >= 0.60);
    }

    @Test
    void aTapTurnsOnlyToOpenShapes() {
        assertEquals(0, OrderRules.nextShape(Rule.WORLD, 0, 0.0), "at first the World has one ban");
        assertEquals(1, OrderRules.nextShape(Rule.WORLD, 0, 0.25));
        assertEquals(0, OrderRules.nextShape(Rule.WORLD, 1, 0.25));
        assertEquals(2, OrderRules.nextShape(Rule.WORLD, 1, 0.5));
        assertEquals(1, OrderRules.nextShape(Rule.BODY, 0, 0.0));
    }

    @Test
    void theWallKnowsWhoCrossesIt() {
        assertEquals(0, OrderRules.crosses(0, -1, 0, 1, 0, 0, 0, 1), 1e-9);
        assertEquals(1, Math.abs(OrderRules.crosses(1, -1, 1, 1, 0, 0, 0, 1)), 1e-9);
        assertTrue(Double.isNaN(OrderRules.crosses(0, 1, 0, 2, 0, 0, 0, 1)), "both on one side");
        assertTrue(Double.isNaN(OrderRules.crosses(0, 1, 3, 1, 0, 0, 0, 1)), "along it");
    }

    @Test
    void theSeedCarriesRulePhaseAndKey() {
        for (Rule r : Rule.values()) for (int phase = 0; phase < 4; phase++) for (long key : new long[]{0, 1, -1, Long.MIN_VALUE, 987654321L}) {
            long seed = OrderRules.fxSeed(key, r, phase);
            assertSame(r, OrderRules.fxRule(seed));
            assertEquals(phase, OrderRules.fxPhase(seed));
            assertEquals(OrderRules.fxKey(OrderRules.fxSeed(key, r, OrderRules.FX_START)), OrderRules.fxKey(OrderRules.fxSeed(key, r, OrderRules.FX_END)), "the end must find its start");
        }
    }
}
