package com.newuniverse.nusmp.elf;

import com.newuniverse.nusmp.elf.ElfRules.Phase;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Why: the event's phases, waves and soul rules are pure numbers; this holds them to the bounds the event promises (caps, order, one-way soul steps). */
class ElfRulesTest {
    @Test
    void phasesRunInOrderAndEnd() {
        Phase p = Phase.IDLE;
        int steps = 0;
        do { p = ElfRules.next(p); steps++; assertTrue(steps < 20, "the phases loop forever"); } while (p != Phase.IDLE);
        assertEquals(8, steps);
        for (Phase q : Phase.values()) if (q != Phase.IDLE) assertTrue(ElfRules.seconds(q) > 0, q + " has a length");
        int sum = 0;
        for (Phase q : Phase.values()) sum += ElfRules.seconds(q);
        assertTrue(sum <= ElfRules.TOTAL_SECONDS, "every phase together fits in the 45 minutes: " + sum);
    }

    @Test
    void wavesNeverPassTheCap() {
        for (int w = 0; w <= 9; w++) for (int pl = 0; pl <= 40; pl++) {
            int n = ElfRules.waveSize(w, pl);
            assertTrue(n >= 1 && n <= ElfRules.HOST_CAP, w + "/" + pl + " -> " + n);
        }
        assertTrue(ElfRules.waveSize(5, 16) >= ElfRules.waveSize(1, 1));
    }

    @Test
    void joinWindowAndBosses() {
        assertTrue(ElfRules.canJoin(Phase.INVITE) && ElfRules.canJoin(Phase.DESCEND));
        assertFalse(ElfRules.canJoin(Phase.CASTLE) || ElfRules.canJoin(Phase.IDLE) || ElfRules.canJoin(Phase.TREE));
        assertEquals(3, ElfRules.bosses(Phase.CASTLE).size());
        assertEquals("zagred", ElfRules.bosses(Phase.FINALE).get(0));
        assertTrue(ElfRules.bosses(Phase.DESCEND).isEmpty());
    }

    @Test
    void soulStepsAreOneWay() {
        assertEquals(ElfRules.DORMANT, ElfRules.roll(0.08, 0.05));
        assertEquals(ElfRules.NONE, ElfRules.roll(0.08, 0.5));
        assertEquals(ElfRules.NONE, ElfRules.roll(0.0, 0.0));
        assertEquals(ElfRules.AWAKE, ElfRules.awaken(ElfRules.DORMANT));
        assertEquals(ElfRules.NONE, ElfRules.awaken(ElfRules.NONE));
        assertEquals(ElfRules.BONDED, ElfRules.bond(ElfRules.AWAKE));
        assertEquals(ElfRules.DORMANT, ElfRules.bond(ElfRules.DORMANT), "a sleeping soul cannot be bonded");
        assertEquals(ElfRules.RELEASED, ElfRules.release(ElfRules.AWAKE));
        assertEquals(ElfRules.BONDED, ElfRules.release(ElfRules.BONDED), "a bond is not undone");
    }

    @Test
    void pressureIsAShareOfHealth() {
        assertEquals(50.0, ElfRules.pressure(10, 20), 1e-9);
        assertEquals(0.0, ElfRules.pressure(-5, 20), 1e-9);
        assertEquals(0.0, ElfRules.pressure(5, 0), 1e-9);
    }
}
