package com.newuniverse.nusmp.labyrinth.mega.path;

import com.newuniverse.nusmp.labyrinth.mega.path.PathRules.Curse;
import com.newuniverse.nusmp.labyrinth.mega.path.PathRules.Path;
import com.newuniverse.nusmp.labyrinth.mega.path.PathRules.State;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PathRulesTest {
    @Test
    void aPathCountsOnItsOwnFloorAndItsPenaltyUntilTheBoss() {
        State s = State.NONE.take(Path.HARD, null, 12);
        assertEquals(Path.HARD, s.on(12, false));
        assertTrue(s.on(20, false) == Path.HARD && s.on(-13, false) == Path.HARD);
        assertTrue(s.on(11, false) == Path.SAFE && s.on(21, false) == Path.SAFE && s.on(13, true) == Path.SAFE && s.on(12, true) == Path.HARD);
        assertEquals(Path.SAFE, State.NONE.on(0, false));
        assertTrue(s.weak(12) && s.weak(20));
        assertFalse(s.weak(21) || s.weak(0));
        State c = s.take(Path.CURSED, Curse.DRAINED, 13).take(Path.SAFE, null, 14);
        assertEquals(Path.SAFE, c.on(14, false));
        assertTrue(c.weak(14) && c.cursed(20, Curse.DRAINED));
        assertFalse(c.cursed(21, Curse.DRAINED) || c.cursed(14, Curse.WOUNDS) || State.NONE.cursed(5, Curse.WOUNDS));
        assertEquals(Curse.WATCHED, c.take(Path.CURSED, Curse.WATCHED, 15).curse());
    }

    @Test
    void theQuestionComesOnlyAfterABoss() {
        assertTrue(PathRules.forks(10, 11, false) && PathRules.forks(-20, -21, false));
        for (int f = 1; f <= 9; f++) assertFalse(PathRules.forks(f, f + 1, false));
        assertTrue(PathRules.forks(1, 2, true) && PathRules.forks(-11, -12, true));
        assertFalse(PathRules.forks(9, 10, true) || PathRules.forks(10, 11, true));
        assertEquals(0, Path.SAFE.luck() + Path.SAFE.armour() + Path.SAFE.damage());
        assertTrue(Path.HARD.luck() < Path.CURSED.luck() && Path.HARD.damage() < Path.CURSED.damage() && Path.CURSED.damage() <= 0.2);
        assertEquals(10, PathRules.bossFloor(1));
        assertEquals(20, PathRules.bossFloor(-20));
        assertEquals(30, PathRules.bossFloor(21));
    }

    @Test
    void cursedPathsAreRareAndNeverRolledAgain() {
        int all = 0, deep = 0;
        boolean[] seen = new boolean[Curse.values().length];
        for (int f = 1; f <= 4000; f++) {
            boolean a = PathRules.offersCursed(77L, f, false), d = PathRules.offersCursed(77L, f, true);
            assertEquals(a, PathRules.offersCursed(77L, f, false));
            assertTrue(d || !a, "Hell and Heaven see every cursed path the others see");
            if (a) all++;
            if (d) deep++;
            seen[PathRules.curse(77L, f).ordinal()] = true;
        }
        assertEquals(0.25, all / 4000.0, 0.03);
        assertEquals(0.50, deep / 4000.0, 0.03);
        for (boolean b : seen) assertTrue(b);
    }
}
