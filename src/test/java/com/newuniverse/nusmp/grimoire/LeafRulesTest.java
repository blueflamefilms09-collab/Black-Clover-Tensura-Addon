package com.newuniverse.nusmp.grimoire;

import com.newuniverse.nusmp.blackclover.GrimoireCover;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class LeafRulesTest {
    @Test
    void onlyDespairAddsTheFifthLeaf() {
        assertEquals(GrimoireCover.FIVE_LEAF, LeafRules.afterDeath(GrimoireCover.FOUR_LEAF, 0.15, 0.149));
        assertEquals(GrimoireCover.TRIPLE_SPADE, LeafRules.afterDeath(GrimoireCover.DOUBLE_SPADE, 0.15, 0.0));
        assertNull(LeafRules.afterDeath(GrimoireCover.FOUR_LEAF, 0.15, 0.15), "85 deaths in 100 change nothing");
        for (GrimoireCover c : GrimoireCover.values())
            if (c != GrimoireCover.FOUR_LEAF && c != GrimoireCover.DOUBLE_SPADE) assertNull(LeafRules.afterDeath(c, 1.0, 0.0), c.name());
    }
}
