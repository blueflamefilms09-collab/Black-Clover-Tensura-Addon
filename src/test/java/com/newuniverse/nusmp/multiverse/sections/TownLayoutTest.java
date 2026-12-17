package com.newuniverse.nusmp.multiverse.sections;

import com.newuniverse.nusmp.multiverse.sections.SectionRules.Section;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TownLayoutTest {
    private final Section town = SectionRules.byId("clover_town");

    @Test void thePlazaAndTheStreetsAreNeverBuiltOver() {
        for (int x = town.cx() - town.radius(); x <= town.cx() + town.radius(); x++)
            for (int z = town.cz() - town.radius(); z <= town.cz() + town.radius(); z++)
                if (TownLayout.plaza(town, x, z) || (TownLayout.street(town, x, z) && Math.abs(x - town.cx()) <= 2 || Math.abs(z - town.cz()) <= 2))
                    assertNull(TownLayout.house(town, x, z), x + "," + z);
    }

    @Test void housesStayInsideTheTownAndTheLandmarksExist() {
        int houses = 0; boolean hideout = false, hall = false;
        for (int x = town.cx() - town.radius() - 10; x <= town.cx() + town.radius() + 10; x++)
            for (int z = town.cz() - town.radius() - 10; z <= town.cz() + town.radius() + 10; z++) {
                int[] h = TownLayout.house(town, x, z);
                if (h == null) continue;
                assertTrue(SectionRules.inside(town, x, z, 0), "inside " + x + "," + z);
                if (h[2] == 3 && h[3] == 3) houses++;
                hideout |= TownLayout.isHideout(h);
                hall |= TownLayout.isKnights(h);
            }
        assertTrue(houses >= 12 && houses <= 60, "houses " + houses);
        assertTrue(hideout && hall, "both landmarks stand");
    }

    @Test void everyHouseHasExactlyOneDoorGap() {
        int gaps = 0;
        for (int x = town.cx() - 80; x <= town.cx() + 80; x++) for (int z = town.cz() - 80; z <= town.cz() + 80; z++) {
            int[] h = TownLayout.house(town, x, z);
            if (h != null && TownLayout.doorGap(h)) gaps++;
        }
        int houses = 0;
        for (int x = town.cx() - 80; x <= town.cx() + 80; x++) for (int z = town.cz() - 80; z <= town.cz() + 80; z++) {
            int[] h = TownLayout.house(town, x, z);
            if (h != null && h[2] == 3 && h[3] == 3) houses++;
        }
        assertEquals(houses, gaps);
    }

    @Test void theFolkPostsAreOnStreetsInsideTheTown() {
        for (int[] p : TownLayout.posts(town)) {
            assertTrue(SectionRules.inside(town, p[0], p[1], 0));
            assertNull(TownLayout.house(town, p[0], p[1]));
        }
    }
}
