package com.newuniverse.nusmp.arc.nameless;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/** The pure rules of Nameless, King of the Dead: phases, the Untouchable lock, the furnace, poise, threat, grudge, summons, the Last Grudge. */
class NamelessMathTest {
    @Test
    void phasesFollowTheLockAndHealthAndNeverGoBack() {
        assertEquals(NamelessMath.P_UNTOUCHABLE, NamelessMath.phaseOf(1.0f, true, false, 0));
        assertEquals(NamelessMath.P_KING, NamelessMath.phaseOf(1.0f, false, false, 0));
        assertEquals(NamelessMath.P_KING, NamelessMath.phaseOf(0.51f, false, false, 0));
        assertEquals(NamelessMath.P_GRUDGE, NamelessMath.phaseOf(0.5f, false, false, 0));
        assertEquals(NamelessMath.P_LAST, NamelessMath.phaseOf(0.3f, false, true, 0));
        assertEquals(NamelessMath.P_GRUDGE, NamelessMath.phaseOf(0.9f, false, false, NamelessMath.P_GRUDGE), "no phase is ever taken back");
        assertEquals(NamelessMath.PHASES, NamelessMath.PHASE_NAMES.length);
    }

    @Test
    void theBookHasUniqueIdsAndEveryMoveOpensInAKnownPhase() {
        assertEquals(8, NamelessMath.BOOK.size());
        assertEquals(NamelessMath.BOOK.size(), new java.util.HashSet<>(NamelessMath.BOOK).size());
        for (String m : NamelessMath.BOOK) {
            int p = NamelessMath.openingPhase(m);
            assertTrue(p >= 0 && p < NamelessMath.PHASES, m);
        }
        assertTrue(NamelessMath.ranged(NamelessMath.HELL_BLAST));
        assertFalse(NamelessMath.ranged(NamelessMath.BONE_FIST));
    }

    @Test
    void aHitNeverTakesMoreThanTheShareOfTheVictimsHealth() {
        assertEquals(10f, NamelessMath.capHit(40f, 20f, 0.5), 1e-4);
        assertEquals(5f, NamelessMath.capHit(5f, 20f, 0.5), 1e-4);
        assertEquals(0f, NamelessMath.capHit(-3f, 20f, 0.5), 1e-4);
        assertEquals(1f, NamelessMath.capHit(9f, 20f, 0.0), 1e-4, "the share is clamped to at least 5 percent");
    }

    @Test
    void theLockBreaksOnceAndStunsForFiveSeconds() {
        NamelessMath.Lock l = new NamelessMath.Lock();
        assertTrue(l.up());
        assertTrue(l.breakIt(NamelessMath.Cause.STEAL, 100));
        assertFalse(l.up());
        assertEquals(NamelessMath.Cause.STEAL, l.cause());
        assertTrue(l.stunned(150));
        assertFalse(l.stunned(100 + NamelessMath.STUN_TICKS));
        assertFalse(l.breakIt(NamelessMath.Cause.FURNACE, 200), "a second cause changes nothing");
        assertEquals(NamelessMath.Cause.STEAL, l.cause());
        l.reset();
        assertTrue(l.up());
    }

    @Test
    void theFurnaceBreaksTheLockOnlyWithAllThreeCoresAndEachCoreCountsOnce() {
        NamelessMath.Furnace f = new NamelessMath.Furnace();
        assertFalse(f.breakCore(0));
        assertFalse(f.breakCore(0), "the same core twice is nothing");
        assertFalse(f.breakCore(1));
        assertFalse(f.breakCore(7), "no such core");
        assertEquals(2, f.brokenCount());
        assertTrue(f.breakCore(2));
        assertTrue(f.allBroken());
        f.reset();
        assertEquals(0, f.brokenCount());
    }

    @Test
    void theSafetyNetOnlyActsWhenSwitchedOnAndTheLockIsUp() {
        assertFalse(NamelessMath.autoBreakDue(99999, 0, true), "0 = off");
        assertFalse(NamelessMath.autoBreakDue(99999, 600, false));
        assertFalse(NamelessMath.autoBreakDue(600 * 20 - 1, 600, true));
        assertTrue(NamelessMath.autoBreakDue(600 * 20, 600, true));
    }

    @Test
    void poiseBreaksOnAFullBarThenIsImmuneAndHyperArmourBlocksIt() {
        NamelessMath.Poise p = new NamelessMath.Poise(100f);
        assertFalse(p.hit(60f, 10, false));
        assertFalse(p.hit(500f, 11, true), "no poise damage while he winds up a heavy move");
        assertEquals(60f, p.value(), 1e-4);
        assertTrue(p.hit(50f, 12, false), "a full bar breaks his guard");
        assertEquals(0f, p.value(), 1e-4);
        assertTrue(p.immune(13));
        assertFalse(p.hit(500f, 14, false), "cannot be staggered again at once");
        assertFalse(p.immune(12 + NamelessMath.Poise.IMMUNE_TICKS));
        NamelessMath.Poise q = new NamelessMath.Poise(100f);
        q.hit(50f, 0, false);
        for (long t = 1; t < 400; t++) q.tick(t);
        assertEquals(0f, q.value(), 1e-4, "a quiet spell drains the bar");
        assertTrue(NamelessMath.poiseOf(10f, true) > NamelessMath.poiseOf(10f, false));
    }

    @Test
    void theThreatTableIsBoundedAndPicksTheTopValidPlayer() {
        NamelessMath.Threat t = new NamelessMath.Threat();
        UUID[] ids = new UUID[12];
        for (int i = 0; i < ids.length; i++) { ids[i] = UUID.randomUUID(); t.add(ids[i], 10 + i, 0); }
        assertEquals(NamelessMath.MAX_TRACKED, t.size(), "never more than eight are tracked");
        assertEquals(ids[11], t.top(id -> true, 0));
        assertEquals(ids[10], t.top(id -> !id.equals(ids[11]), 0), "a player who left is skipped");
        t.forget(ids[11]);
        assertNotEquals(ids[11], t.top(id -> true, 0));
        assertTrue(t.of(ids[10], 20 * 3600) < t.of(ids[10], 0), "threat decays");
        assertNull(new NamelessMath.Threat().top(id -> true, 0));
        t.clear();
        assertEquals(0, t.size());
    }

    @Test
    void habitsAreNoticedAfterTheirTimeAndForgottenOnChange() {
        NamelessMath.Habit h = new NamelessMath.Habit();
        for (int i = 0; i < NamelessMath.Habit.KITE_TICKS - 1; i++) h.observe(20, true);
        assertFalse(h.kiting());
        h.observe(20, true);
        assertTrue(h.kiting());
        h.observe(5, true);
        assertFalse(h.kiting(), "coming close ends it");
        for (int i = 0; i < NamelessMath.Habit.HIDE_TICKS; i++) h.observe(5, false);
        assertTrue(h.hiding());
        h.observe(5, true);
        assertFalse(h.hiding());
    }

    @Test
    void jitterStaysInItsBand() {
        Random r = new Random(5);
        for (int i = 0; i < 200; i++) { int j = NamelessMath.jitter(r, 4, 12); assertTrue(j >= 4 && j <= 16); }
        assertEquals(7, NamelessMath.jitter(r, 7, 0));
        for (int i = 0; i < 50; i++) { int j = NamelessMath.jitter(3, 5, r::nextInt); assertTrue(j >= 3 && j <= 8); }
        assertEquals(4, NamelessMath.jitter(4, 0, r::nextInt));
    }

    @Test
    void theGrudgeNeverPassesTenAndTheFurnaceHalvesWhatHeGains() {
        assertEquals(10, NamelessMath.grudgeAfter(8, 12, false));
        assertEquals(6, NamelessMath.grudgeAfter(0, 6, false));
        assertEquals(3, NamelessMath.grudgeAfter(0, 6, true));
        assertEquals(2, NamelessMath.grudgeAfter(2, -4, false), "nothing is taken away by a negative count");
        assertEquals(1.4f, NamelessMath.grudgeFactor(10), 1e-4);
        assertEquals(1.0f, NamelessMath.grudgeFactor(-3), 1e-4);
    }

    @Test
    void summonsNeverPassTheCapWithThoseAlreadyStanding() {
        assertEquals(4, NamelessMath.summonCount(1, 0, 10));
        assertEquals(6, NamelessMath.summonCount(3, 0, 10));
        assertEquals(2, NamelessMath.summonCount(3, 8, 10));
        assertEquals(0, NamelessMath.summonCount(5, 10, 10));
        assertEquals(10, NamelessMath.summonCount(30, 0, 99), "the hard cap is ten whatever the setting says");
        assertEquals(0, NamelessMath.summonCount(2, 50, 10));
    }

    @Test
    void theLastGrudgeNeverKillsAFullHealthPlayerOrOneInALight() {
        assertEquals(0f, NamelessMath.lastBlast(20f, 20f, true), 1e-4);
        assertEquals(16f, NamelessMath.lastBlast(10f, 20f, false), 1e-4, "a hurt player outside a light takes 80 percent");
        float onFull = NamelessMath.lastBlast(20f, 20f, false);
        assertTrue(onFull < 20f, "a player at full health survives");
        assertEquals(16f, onFull, 1e-4);
        assertEquals(3.2f, NamelessMath.lastBlast(3f, 4f, false), 1e-4, "a hurt player is not protected by the full-health rule");
        assertEquals(0.5f, NamelessMath.lastBlast(1.5f, 1.5f, false), 1e-4, "a full tiny pool: health minus one at most");
        assertEquals(3, NamelessMath.lights(1));
        assertEquals(4, NamelessMath.lights(10));
        assertTrue(NamelessMath.lightSeats(NamelessMath.lights(8)) >= 8, "every player of a group of eight has a seat");
    }

    @Test
    void theLastGrudgeBeginsOnceInsteadOfDeathAndLeavesOneHealth() {
        NamelessMath.Last last = new NamelessMath.Last();
        assertEquals(50f, NamelessMath.beforeDeath(100f, 50f, last, 0, true), 1e-4, "an ordinary hit is untouched");
        assertFalse(last.used());
        assertEquals(99f, NamelessMath.beforeDeath(100f, 500f, last, 10, true), 1e-4, "a lethal hit leaves 1 health");
        assertTrue(last.used());
        assertTrue(last.active(11));
        assertFalse(last.active(10 + NamelessMath.LAST_TICKS));
        assertTrue(last.due(10 + NamelessMath.LAST_TICKS));
        assertEquals(500f, NamelessMath.beforeDeath(1f, 500f, last, 20, true), 1e-4, "the second time he can die");
        NamelessMath.Last off = new NamelessMath.Last();
        assertEquals(500f, NamelessMath.beforeDeath(100f, 500f, off, 0, false), 1e-4, "switched off: he simply dies");
        assertFalse(off.used());
    }

    @Test
    void trimKeepsTheNewestEntries() {
        assertEquals(List.of(3, 4, 5), NamelessMath.trim(List.of(1, 2, 3, 4, 5), 3));
        assertEquals(List.of(1, 2), NamelessMath.trim(List.of(1, 2), 3));
    }
}
