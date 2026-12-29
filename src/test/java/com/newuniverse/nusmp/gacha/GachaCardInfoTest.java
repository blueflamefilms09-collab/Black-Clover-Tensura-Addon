package com.newuniverse.nusmp.gacha;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class GachaCardInfoTest {
    @Test void everyCardHasASheet() {
        for (var c : GachaCards.ALL) {
            var l = GachaCardInfo.lines(c, 0);
            assertTrue(l.size() >= 5, c.id());
            assertTrue(l.get(0).text().contains(c.name()));
            for (var x : l) assertFalse(x.text().isBlank(), c.id());
        }
    }
    @Test void thirtyNewCardsAreSane() {
        var ids = new java.util.HashSet<String>();
        for (var c : GachaCards.ALL) assertTrue(ids.add(c.id()));
        assertEquals(47, GachaCards.ALL.size());
        for (var r : GachaRules.Rarity.values()) if (r.ordinal() >= GachaRules.FIRST_FOLLOWER.ordinal() && r != GachaRules.Rarity.EX) assertFalse(GachaCards.of(r).isEmpty(), r.name());
        for (var c : GachaCards.ALL) { assertTrue(c.role() >= 0 && c.role() <= 4); assertTrue(c.level() > 0); }
    }
}
