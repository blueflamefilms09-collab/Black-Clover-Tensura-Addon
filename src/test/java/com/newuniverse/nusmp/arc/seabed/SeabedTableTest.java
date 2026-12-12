package com.newuniverse.nusmp.arc.seabed;

import com.newuniverse.nusmp.arc.early.MoveRow;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Why (5.49.0): Zarick's and Zuta's tables obey the early bosses' house rules, and the two characters are consistent. */
class SeabedTableTest {
    @Test
    void tablesKeepTheHouseRules() {
        assertEquals(List.of(), MoveRow.problems(SeabedTable.zarickRows()));
        assertEquals(List.of(), MoveRow.problems(SeabedTable.zutaRows()));
    }

    @Test
    void charactersAreConsistent() {
        for (var c : List.of(SeabedTable.ZARICK, SeabedTable.ZUTA)) {
            assertTrue(c.floorMax() >= 10 && c.floorMax() % 10 == 0, c.id() + " reaches a boss floor");
            assertFalse(c.opening().isBlank() || c.gates().isBlank() || c.death().isBlank(), c.id() + " has three lines");
            assertTrue(c.health() > 0 && c.attack() > 0);
        }
        assertNotEquals(SeabedTable.ZARICK_ID, SeabedTable.ZUTA_ID);
    }

    @Test
    void wishesAndYieldAreSane() {
        assertTrue(com.newuniverse.nusmp.realm.game.TempleGameRules.validWish("stones"));
        assertFalse(com.newuniverse.nusmp.realm.game.TempleGameRules.validWish("op_item"));
        assertTrue(com.newuniverse.nusmp.realm.fight.WitchFightRules.YIELD_BELOW < 0.3, "she yields before the cocoon at 30% matters less than a kill");
    }

    @Test
    void witchCountersFreeAndStrip() {
        var r = com.newuniverse.nusmp.realm.fight.WitchFightRules.class;
        assertTrue(com.newuniverse.nusmp.realm.fight.WitchFightRules.freed(true, 20, 20));
        assertTrue(com.newuniverse.nusmp.realm.fight.WitchFightRules.freed(false, 20, 15));
        assertFalse(com.newuniverse.nusmp.realm.fight.WitchFightRules.freed(false, 20, 20));
        assertTrue(com.newuniverse.nusmp.realm.fight.WitchFightRules.waterStripDue(0, 120));
        assertFalse(com.newuniverse.nusmp.realm.fight.WitchFightRules.waterStripDue(100, 150));
        assertNotNull(r);
    }
}
