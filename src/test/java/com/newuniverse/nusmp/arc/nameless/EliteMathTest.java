package com.newuniverse.nusmp.arc.nameless;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class EliteMathTest {
    @Test void everyFloorHasOneElite() {
        Set<Integer> floors = new HashSet<>();
        for (EliteMath.Spec s : EliteMath.SPECS) assertTrue(floors.add(s.floor()), "two elites on floor " + s.floor());
        assertEquals(Set.of(1, 3, 4, 5, 6, 7), floors);
    }

    @Test void idsAreUniqueAndEachHasTwoDistinctMoves() {
        Set<String> ids = new HashSet<>();
        for (EliteMath.Spec s : EliteMath.SPECS) {
            assertTrue(ids.add(s.id()));
            assertTrue(ids.add(s.first().id()), s.first().id());
            assertTrue(ids.add(s.second().id()), s.second().id());
            assertNotEquals(s.first().id(), s.second().id());
        }
    }

    @Test void numbersAreSane() {
        int last = 0;
        for (EliteMath.Spec s : EliteMath.SPECS) {
            assertTrue(s.health() >= 3000 && s.health() <= 9000, s.id());
            assertTrue(s.health() >= last, "health rises with the floor");
            last = s.health();
            for (EliteMath.Attack a : new EliteMath.Attack[]{s.first(), s.second()}) {
                assertTrue(a.wind() >= 12 && a.wind() <= 40, a.id());
                assertTrue(a.reach() > 0 && a.reach() <= 14, a.id());
                assertTrue(a.damage() > 0 && a.damage() <= 3.0, a.id());
            }
        }
    }

    @Test void enrageAndRunDistance() {
        assertFalse(EliteMath.enraged(0.41f));
        assertTrue(EliteMath.enraged(0.40f));
        assertTrue(EliteMath.damageFactor(true) > EliteMath.damageFactor(false));
        assertEquals(3.0, EliteMath.runDistance(0, 9), 1e-9);
        assertEquals(9.0, EliteMath.runDistance(50, 9), 1e-9);
        assertNull(EliteMath.byId("nope"));
    }
}
