package com.newuniverse.nusmp.modeladder;

import static org.junit.jupiter.api.Assertions.*;

import com.newuniverse.nusmp.skill.summon.hell.HellRules;
import org.junit.jupiter.api.Test;

class LadderRulesTest {
    @Test
    void everyStepIsHarderAndPaysMore() {
        for (int s = 1; s <= LadderRules.TOP; s++) {
            assertTrue(LadderRules.taken(s) > LadderRules.taken(s - 1), "foes hit harder at " + s);
            assertTrue(LadderRules.dealt(s) < LadderRules.dealt(s - 1), "own hits weaker at " + s);
            assertTrue(LadderRules.dropChance(s) > LadderRules.dropChance(s - 1), "more drops at " + s);
            assertTrue(LadderRules.weakSeconds(s) > LadderRules.weakSeconds(s - 1), "longer weakness at " + s);
        }
        assertEquals(1.0, LadderRules.taken(LadderRules.NORMAL));
        assertEquals(1.0, LadderRules.dealt(LadderRules.NORMAL));
        assertEquals(0.0, LadderRules.dropChance(LadderRules.NORMAL));
        assertEquals(LadderRules.taken(LadderRules.TOP), LadderRules.taken(99), "out of range is clamped");
    }

    @Test
    void normalIsTheOldGameAndGrowthIsSlowThenFast() {
        LadderRules.State n = LadderRules.State.FRESH;
        assertEquals(1.0, LadderRules.growth(n));
        assertEquals(n, LadderRules.add(n, 1e6), "Normal keeps no bar");
        for (int step = 1; step < LadderRules.HELL; step++) {
            LadderRules.State s = new LadderRules.State(step, 1, 0, false, 0);
            assertTrue(LadderRules.growth(s) < 1, "slow start " + step);
            LadderRules.State full = LadderRules.add(s, 1e9 - 1);
            assertEquals(1.0, LadderRules.part(full));
            assertTrue(LadderRules.growth(full) > 1, "fast end " + step);
            assertTrue(LadderRules.growth(LadderRules.add(s, 100)) >= LadderRules.growth(s), "never down " + step);
        }
        LadderRules.State hell = new LadderRules.State(LadderRules.HELL, 1, 0, false, 0);
        assertEquals(HellRules.growth(1), LadderRules.growth(hell), 1e-12);
        assertTrue(LadderRules.add(hell, 1e7).level() > 100, "Hell has no last level");
        assertEquals(hell, LadderRules.add(hell, Double.NaN));
        assertEquals(hell, LadderRules.add(hell, -5));
    }

    @Test
    void climbNeedsASealAndTheCapAndDownWaitsADay() {
        LadderRules.State s = LadderRules.State.FRESH;
        assertFalse(LadderRules.canClimb(s, 4), "no seal");
        assertFalse(LadderRules.earnsSeal(s, false, 1e9, 10), "not a boss");
        assertFalse(LadderRules.earnsSeal(s, true, 4, 10), "too weak");
        assertTrue(LadderRules.earnsSeal(s, true, 5, 10));
        s = new LadderRules.State(0, 1, 0, true, 0);
        assertFalse(LadderRules.canClimb(s, 0), "admin cap");
        assertTrue(LadderRules.canClimb(s, 4));
        s = LadderRules.enter(s, LadderRules.above(s.step(), false, false), 0);
        assertEquals(1, s.step());
        assertFalse(s.seal(), "the seal is spent");
        assertFalse(LadderRules.earnsSeal(new LadderRules.State(4, 1, 0, false, 0), true, 1e9, 1), "nothing above Hell");

        long now = 1_000_000_000L;
        assertTrue(LadderRules.canDown(s, now));
        LadderRules.State d = LadderRules.down(LadderRules.add(s, 500), now);
        assertEquals(0, d.step());
        assertEquals(0, d.points());
        LadderRules.State up = new LadderRules.State(2, 1, 0, false, now);
        assertFalse(LadderRules.canDown(up, now + 1000));
        assertTrue(LadderRules.canDown(up, now + LadderRules.DOWN_COOLDOWN_MS));
        assertFalse(LadderRules.canDown(LadderRules.State.FRESH, now), "nothing below Normal");
    }

    @Test
    void summonerHellAndTheLadderNeverMultiply() {
        assertEquals(0.0, LadderRules.modifier(1.0, false, 0), 1e-12);
        assertEquals(0.2, LadderRules.modifier(1.2, false, 0), 1e-12);
        // Summoner at 0.2, ladder at 0.8: total stays 0.2
        assertEquals(0.2, 0.2 * (1 + LadderRules.modifier(0.8, true, 0.2)), 1e-12);
        // Summoner at 1.5, ladder at 0.6: total becomes 0.6
        assertEquals(0.6, 1.5 * (1 + LadderRules.modifier(0.6, true, 1.5)), 1e-12);
        assertEquals(0.0, LadderRules.modifier(Double.NaN, false, 0), 1e-12);
    }

    @Test
    void namesParse() {
        assertEquals(LadderRules.HELL, LadderRules.parse("hell"));
        assertEquals(LadderRules.TRIAL, LadderRules.parse("1"));
        assertEquals(-1, LadderRules.parse("limbo"));
        assertEquals("Purgatory", LadderRules.name(2));
    }

    @Test
    void threeDifficultiesAndTheSkillsThatPush() {
        assertEquals(LadderRules.EXTRA, LadderRules.as(LadderRules.ABYSS, true), "an old step becomes Extra");
        assertEquals(LadderRules.HELL, LadderRules.as(LadderRules.HELL, true));
        assertEquals(LadderRules.EXTRA, LadderRules.above(LadderRules.NORMAL, true, true));
        assertEquals(LadderRules.HEAVEN, LadderRules.above(LadderRules.EXTRA, true, true));
        assertEquals(LadderRules.HELL, LadderRules.above(LadderRules.EXTRA, true, false));
        assertEquals(-1, LadderRules.above(LadderRules.HEAVEN, true, false));
        assertEquals(LadderRules.EXTRA, LadderRules.below(LadderRules.HEAVEN));
        assertEquals(LadderRules.NORMAL, LadderRules.below(LadderRules.EXTRA));
        assertEquals(LadderRules.EXTRA, LadderRules.pushed(0, true, false, false, 4));
        assertEquals(LadderRules.HELL, LadderRules.pushed(LadderRules.EXTRA, false, true, true, 4));
        assertEquals(LadderRules.HEAVEN, LadderRules.pushed(LadderRules.HEAVEN, false, true, false, 4), "who is up there stays");
        assertEquals(LadderRules.EXTRA, LadderRules.pushed(0, false, true, false, 3), "the admin cap holds");
        assertEquals(0, LadderRules.pushed(0, true, true, true, 0));
        assertEquals(0, LadderRules.pushed(0, false, false, false, 4));
    }

    @Test
    void newNumbersComeInSlowlyAndHeavenCharges() {
        long now = 1_000_000L;
        LadderRules.State s = LadderRules.enter(LadderRules.State.FRESH, LadderRules.HELL, now);
        assertEquals(1.0, LadderRules.taken(s, now), 1e-9);
        assertEquals(1.75, LadderRules.taken(s, now + LadderRules.EASE_MS / 2), 1e-9);
        assertEquals(2.5, LadderRules.taken(LadderRules.add(s, 50), now + LadderRules.EASE_MS * 2), 1e-9);
        assertEquals(2.5, LadderRules.taken(new LadderRules.State(LadderRules.HELL, 1, 0, false, 0), now), 1e-9, "an old save has the full numbers at once");
        assertEquals(50, LadderRules.death(new LadderRules.State(LadderRules.HEAVEN, 1, 100, false, 0)).points());
        assertEquals(100, LadderRules.death(new LadderRules.State(LadderRules.EXTRA, 1, 100, false, 0)).points());
    }

    /** 7.67.0: what the hall says about each difficulty is what climb and down allow. */
    @Test void theDoorsOfTheHall() {
        long now = 1_000_000_000_000L; var n = LadderRules.State.FRESH; var sealed = n.sealed(true); int top = LadderRules.TOP;
        assertEquals("here", LadderRules.door(n, LadderRules.NORMAL, top, now)); assertEquals("seal", LadderRules.door(n, LadderRules.EXTRA, top, now)); assertEquals("step", LadderRules.door(sealed, LadderRules.HELL, top, now));
        assertEquals("open", LadderRules.door(sealed, LadderRules.EXTRA, top, now)); assertEquals("top", LadderRules.door(sealed, LadderRules.EXTRA, LadderRules.NORMAL, now));
        var x = new LadderRules.State(LadderRules.EXTRA, 1, 0, true, now - 1000);
        assertEquals("open", LadderRules.door(x, LadderRules.HELL, top, now)); assertEquals("open", LadderRules.door(x, LadderRules.HEAVEN, top, now)); assertEquals("wait", LadderRules.door(x, LadderRules.NORMAL, top, now));
        var h = new LadderRules.State(LadderRules.HEAVEN, 1, 0, true, 0);
        assertEquals("step", LadderRules.door(h, LadderRules.HELL, top, now)); assertEquals("open", LadderRules.door(h, LadderRules.EXTRA, top, now)); assertEquals("step", LadderRules.door(h, LadderRules.NORMAL, top, now));
        for (int step : LadderRules.DOORS) for (int max = 0; max <= top; max++) for (boolean seal : new boolean[]{false, true}) {
            var s = new LadderRules.State(step, 1, 0, seal, 0); boolean up = false; for (int to : LadderRules.DOORS) up |= LadderRules.height(to) > LadderRules.height(step) && LadderRules.door(s, to, max, now).equals("open");
            assertEquals(LadderRules.canClimb(s, max), up, step + " " + max + " " + seal);
        }
    }
}
