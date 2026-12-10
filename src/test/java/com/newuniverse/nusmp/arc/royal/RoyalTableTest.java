package com.newuniverse.nusmp.arc.royal;

import com.newuniverse.nusmp.arc.early.MoveRow;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Why: the two tables are held to the early bosses' house rules, and the characters must be consistent (ids, floors reaching a boss floor, three lines, a chain). */
class RoyalTableTest {
    @Test
    void tablesKeepTheHouseRules() {
        assertEquals(List.of(), MoveRow.problems(RoyalTable.examinerRows()));
        assertEquals(List.of(), MoveRow.problems(RoyalTable.megiculaRows()));
    }

    @Test
    void charactersAreConsistent() {
        for (var c : List.of(RoyalTable.EXAMINER, RoyalTable.MEGICULA)) {
            assertTrue(c.floorMax() >= 10 && c.floorMax() % 10 == 0, c.id() + " reaches a boss floor");
            assertFalse(c.opening().isBlank() || c.gates().isBlank() || c.death().isBlank(), c.id() + " has intro, mid-fight and defeat lines");
            assertTrue(c.health() > 0 && c.attack() > 0);
        }
        assertEquals(RoyalTable.EXAMINER_ID, RoyalTable.MEGICULA.prerequisites().get(0));
        assertTrue(RoyalTable.MEGICULA.health() > RoyalTable.EXAMINER.health());
    }

    @Test
    void curseGrowsWithPower() {
        assertTrue(RoyalTable.curseDps(4) > RoyalTable.curseDps(1));
        assertEquals(RoyalTable.curseDps(1), RoyalTable.curseDps(0), 1e-6);
        assertEquals(6, RoyalTable.blades(9) );
    }
}
