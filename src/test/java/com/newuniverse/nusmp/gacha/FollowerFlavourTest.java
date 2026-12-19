package com.newuniverse.nusmp.gacha;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class FollowerFlavourTest {
    @Test void everyCardHasLinesAndAPerk() {
        assertTrue(FollowerFlavour.valid());
        assertEquals(GachaCards.ALL.size(), FollowerFlavour.LINES.size());
        assertEquals(GachaCards.ALL.size(), FollowerFlavour.PERKS.size());
    }
    @Test void linesAreCleanText() {
        for (var l : FollowerFlavour.LINES.values()) for (String t : new String[]{l.summon(), l.death()}) {
            assertFalse(t.isBlank()); assertTrue(t.length() < 80); assertTrue(t.chars().noneMatch(c -> c < 32 || c == 167));
        }
    }
    @Test void fenrirKeepsItsSlotAndThirtyFollow() {
        assertEquals(16, GachaCards.index("fenrir"));
        assertEquals(47, GachaCards.ALL.size());
        assertEquals(GachaRules.Rarity.SUR, GachaCards.ALL.get(GachaCards.index("fenrir")).rarity());
    }
    @Test void cooldownGate() { assertFalse(FollowerFlavour.ready(10, 11)); assertTrue(FollowerFlavour.ready(11, 11)); }
}
