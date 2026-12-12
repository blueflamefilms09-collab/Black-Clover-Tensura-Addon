package com.newuniverse.nusmp.labyrinth.mega.rift.pocket;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class PocketBossMovesRulesTest {
    @Test
    void movesAreDistinctStableAndGrowInPhaseTwo() {
        Set<PocketBossMovesRules.Move> seen = new HashSet<>();
        for (long seed = -500; seed < 500; seed++) {
            var one = PocketBossMovesRules.setFor(seed, false);
            var two = PocketBossMovesRules.setFor(seed, true);
            assertEquals(2, one.length);
            assertEquals(3, two.length);
            assertNotEquals(one[0], one[1]);
            assertEquals(3, new HashSet<>(java.util.Arrays.asList(two)).size());
            assertArrayEquals(one, PocketBossMovesRules.setFor(seed, false));
            seen.add(one[0]);
        }
        assertEquals(5, seen.size(), "every move is somebody's first move");
    }

    @Test
    void damageIsBounded() {
        assertEquals(10.0, PocketBossMovesRules.damage(20, 100), 1e-9);
        assertEquals(7.0, PocketBossMovesRules.damage(500, 20), 1e-9);
        assertEquals(1.0, PocketBossMovesRules.damage(0, 20), 1e-9);
    }

    @Test
    void slashIsALineAndColoursDiffer() {
        assertTrue(PocketBossMovesRules.inSlash(0, 0, 1, 0, 5, 1));
        assertFalse(PocketBossMovesRules.inSlash(0, 0, 1, 0, 5, 3));
        assertFalse(PocketBossMovesRules.inSlash(0, 0, 1, 0, -1, 0));
        assertFalse(PocketBossMovesRules.inSlash(0, 0, 1, 0, 15, 0));
        assertNotEquals(PocketBossMovesRules.auraRgb(1), PocketBossMovesRules.auraRgb(2));
        assertTrue(PocketBossMovesRules.cooldown(true) < PocketBossMovesRules.cooldown(false));
    }
}
