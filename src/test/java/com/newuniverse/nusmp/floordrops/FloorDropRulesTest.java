package com.newuniverse.nusmp.floordrops;

import com.newuniverse.nusmp.labyrinth.mega.RegionTheme;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class FloorDropRulesTest {
    @Test
    void everyFloorTypeHasItsOwnKeepsake() {
        Set<String> names = new HashSet<>();
        for (RegionTheme t : RegionTheme.values()) {
            FloorDropRules.Table tab = FloorDropRules.TABLES.get(t.name().toLowerCase(Locale.ROOT));
            assertNotNull(tab, "no table for " + t);
            assertTrue(names.add(tab.keepsake().name()), "keepsake name repeats: " + tab.keepsake().name());
            assertFalse(tab.drops().isEmpty());
            for (FloorDropRules.Drop d : tab.drops()) {
                assertTrue(d.chance() > 0 && d.chance() <= 1 && d.min() >= 1 && d.max() >= d.min() && d.max() <= 32, t + " " + d);
                assertTrue(d.item().matches("[a-z_]+:[a-z0-9_]+"), d.item());
            }
        }
    }

    @Test
    void unknownThemeFallsBackToDefault() {
        assertSame(FloorDropRules.DEFAULT, FloorDropRules.forTheme("nope"));
        assertSame(FloorDropRules.DEFAULT, FloorDropRules.forTheme(null));
    }
}
