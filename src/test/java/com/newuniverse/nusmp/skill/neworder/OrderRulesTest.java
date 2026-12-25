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
            assertEquals(!r.themis && !OrderRules.passive(r), OrderRules.open(r, false, 1.0), r + " with a mastered New Order");
            if (!r.themis && !OrderRules.passive(r)) assertTrue(OrderRules.open(r, true, 0.0), r + " must stay open after the evolution");
        }
    }

    @Test
    void themisIsNeverWeaker() {
        for (Rule r : Rule.values()) {
            assertTrue(OrderRules.raw(r, true) >= OrderRules.raw(r, false), r.toString());
            if (!r.themis) assertTrue(OrderRules.ticks(r, true, 0, false) >= OrderRules.ticks(r, false, 1, false), r + " stands shorter after the evolution");
        }
        assertTrue(OrderRules.vacuumRadius(true, 0) > OrderRules.vacuumRadius(false, 1));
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
        for (Rule r : Rule.values()) for (int phase = 0; phase <= OrderRules.FX_STAY; phase++) for (long key : new long[]{0, 1, -1, Long.MIN_VALUE, 987654321L}) {
            long seed = OrderRules.fxSeed(key, r, phase);
            assertSame(r, OrderRules.fxRule(seed));
            assertEquals(phase, OrderRules.fxPhase(seed));
            for (int shape = 0; shape < 4; shape++) assertEquals(shape, OrderRules.fxShape(OrderRules.fxSeed(OrderRules.shaped(key, shape), r, phase)));
            assertEquals(OrderRules.fxKey(OrderRules.fxSeed(key, r, OrderRules.FX_START)), OrderRules.fxKey(OrderRules.fxSeed(key, r, OrderRules.FX_END)), "the end must find its start");
        }
    }

    @Test
    void theRulesGrowWithMastery() {
        assertEquals(15 * 20, OrderRules.ticks(Rule.VACUUM, false, 0, false));
        assertEquals(45 * 20, OrderRules.ticks(Rule.VACUUM, false, 1, false));
        assertEquals(60 * 20, OrderRules.ticks(Rule.VACUUM, true, 0, false));
        assertEquals(120 * 20, OrderRules.ticks(Rule.WORLD, true, 1, false));
        assertEquals(OrderRules.ticks(Rule.BIND, false, 0, false), OrderRules.ticks(Rule.BIND, true, 1, false), "a hold never grows");
        assertEquals(0, OrderRules.ticks(Rule.BODY, true, 1, false), "a Body stands until it is dropped");
        assertEquals(48, OrderRules.worldRadius(40, 1), 1e-9, "never wider than one scan for foes");
        for (double m = 0; m < 1; m += 0.25) {
            assertTrue(OrderRules.vacuumRadius(false, m + 0.25) > OrderRules.vacuumRadius(false, m));
            assertTrue(OrderRules.sword(false, m + 0.25) > OrderRules.sword(false, m) && OrderRules.armour(false, m + 0.25) > OrderRules.armour(false, m) && OrderRules.toughness(false, m + 0.25) > OrderRules.toughness(false, m));
            assertTrue(OrderRules.healthCut(false, m + 0.25, false) >= OrderRules.healthCut(false, m, false));
        }
        assertFalse(OrderRules.flies(false, 0.99));
        assertTrue(OrderRules.flies(false, 1) && OrderRules.flies(true, 0));
    }

    @Test
    void everyRuleSaysWhatItGives() {
        java.util.Set<Integer> rows = new java.util.HashSet<>();
        for (Rule r : Rule.values()) {
            int n = OrderRules.shapes(r).length;
            assertTrue(n <= 4, "the effect packet has two bits for the shape");
            for (int k = 0; k < Math.max(1, n); k++) {
                Object[] numbers = OrderRules.numbers(r, k, false, 0.5, 1, true);
                String text = OrderRules.gives(r, k);
                assertEquals(text.replace("%%", "").split("%s", -1).length - 1, numbers.length, r + " " + k + ": " + text);
                assertFalse(String.format(text, numbers).isBlank());
                assertFalse(OrderRules.spoken(r, k).isBlank());
                assertTrue(OrderRules.row(r, k) < 31, "the last row is plain white");
                if (OrderRules.manyWords(r)) assertTrue(rows.add(OrderRules.row(r, k)), r + " " + k + " shares its writing");
            }
        }
    }

    @Test
    void onlyAFittingSealMakesRoom() {
        assertTrue(OrderRules.frees(Rule.GIANT, 0));
        assertFalse(OrderRules.frees(Rule.GIANT, 2), "a great rule cannot use a small seal");
        assertTrue(OrderRules.frees(Rule.SHOVE, 2));
    }

    /** Regeneration I heals when its time left is a multiple of 50. Renewed by the Sanctuary, it must heal as often as one that runs on: twice in 100 ticks. */
    @Test
    void sanctuaryDoesNotSpeedUpRegeneration() {
        int heals = 0, left = OrderRules.BLESS_TICKS;
        for (int t = 1; t <= 1000; t++) {
            if (left % 50 == 0) heals++;
            left--;
            if (t % 20 == 0 && left <= OrderRules.BLESS_RENEW_TICKS) left = OrderRules.BLESS_TICKS;
        }
        assertEquals(20, heals);
    }

    @Test
    void theFlagSwordsGrowAsAgreed() {
        assertEquals(1, OrderRules.swordCount(false, 0.5)); assertEquals(3, OrderRules.swordCount(false, 1.0)); assertEquals(5, OrderRules.swordCount(true, 0));
        assertEquals(900, OrderRules.swordTicks(false, 0.5)); assertEquals(1200, OrderRules.swordTicks(false, 1.0)); assertEquals(1800, OrderRules.swordTicks(true, 0));
        assertEquals(0.20, OrderRules.swordShare(false, 0.5)); assertEquals(0.25, OrderRules.swordShare(false, 1.0)); assertEquals(0.30, OrderRules.swordShare(true, 0));
        for (int n = 1; n <= 5; n++) assertTrue(OrderRules.swordGap(n) * n >= 20, "a sword strikes more than once a second");
    }

    @Test
    void theFirstKeyIsTheWheelAndTheRulesFollowIt() {
        int last = OrderRules.NEW_ORDER_MODES;                                   // mode 0 = wheel, 1..n = rules
        org.junit.jupiter.api.Assertions.assertEquals(1, OrderRules.nextKey(0, false, false, 1.0));
        org.junit.jupiter.api.Assertions.assertEquals(0, OrderRules.nextKey(1, true, false, 1.0));
        org.junit.jupiter.api.Assertions.assertEquals(last, OrderRules.nextKey(0, true, false, 1.0));
        org.junit.jupiter.api.Assertions.assertEquals(0, OrderRules.nextKey(last, false, false, 1.0));
    }
}
