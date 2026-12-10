package com.newuniverse.nusmp.realm;

import static org.junit.jupiter.api.Assertions.*;

import com.newuniverse.nusmp.realm.fight.WitchFightRules;
import com.newuniverse.nusmp.realm.game.TempleGameRules;
import org.junit.jupiter.api.Test;

class FightAndGameRulesTest {
    @Test void blood_hits_are_capped_and_water_halves_them() {
        assertEquals(12f, WitchFightRules.damage(18f, 20f), 1e-4);
        assertEquals(18f, WitchFightRules.damage(18f, 200f), 1e-4);
        assertEquals(9f, WitchFightRules.wet(18f, true), 1e-4);
        assertEquals(18f, WitchFightRules.wet(18f, false), 1e-4);
    }
    @Test void phases_fire_once_and_the_cocoon_respects_water() {
        assertTrue(WitchFightRules.releaseDue(0.49, false));
        assertFalse(WitchFightRules.releaseDue(0.49, true));
        assertFalse(WitchFightRules.cocoonDue(0.4, false));
        assertTrue(WitchFightRules.cocoonDue(0.29, false));
        assertEquals(250f, WitchFightRules.cocoonHeal(1000f, false), 1e-3);
        assertEquals(80f, WitchFightRules.cocoonHeal(1000f, true), 1e-3);
    }
    @Test void arenas_cycle_and_seal() {
        assertEquals(4, TempleGameRules.ARENAS.length);
        assertSame(TempleGameRules.ARENAS[0], TempleGameRules.arenaFor(4));
        assertSame(TempleGameRules.ARENAS[3], TempleGameRules.arenaFor(7));
        assertFalse(TempleGameRules.outside(TempleGameRules.ARENAS[0], 5, 5));
        assertTrue(TempleGameRules.outside(TempleGameRules.ARENAS[0], 30, 0));
    }
    @Test void despair_roll_and_priest_health_are_bounded() {
        assertEquals(-1, TempleGameRules.despairAt(0.9, 0.5));
        int at = TempleGameRules.despairAt(0.1, 1.0);
        assertTrue(at >= TempleGameRules.DESPAIR_FROM && at <= TempleGameRules.DESPAIR_FROM + TempleGameRules.DESPAIR_SPAN);
        assertEquals(120f, TempleGameRules.priestHealth(1), 1e-4);
        assertEquals(300f, TempleGameRules.priestHealth(99), 1e-4);
        assertTrue(TempleGameRules.stones(true) > TempleGameRules.stones(false));
        assertTrue(TempleGameRules.MAX_PLAYERS <= 8);
    }
}
