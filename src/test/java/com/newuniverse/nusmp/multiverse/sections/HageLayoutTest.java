package com.newuniverse.nusmp.multiverse.sections;

import com.newuniverse.nusmp.multiverse.sections.SectionRules.Section;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HageLayoutTest {
    private final Section v = SectionRules.byId("hage_village");

    @Test void everythingStandsInsideTheVillageAndNothingOverlaps() {
        int cottages = 0, plots = 0, church = 0;
        for (int x = v.cx() - v.radius() - 12; x <= v.cx() + v.radius() + 12; x++)
            for (int z = v.cz() - v.radius() - 12; z <= v.cz() + v.radius() + 12; z++) {
                int[] c = HageLayout.church(v, x, z), h = HageLayout.house(v, x, z), p = HageLayout.plot(v, x, z);
                int kinds = (c != null ? 1 : 0) + (h != null ? 1 : 0) + (p != null ? 1 : 0) + (HageLayout.well(v, x, z) ? 1 : 0);
                assertTrue(kinds <= 1, "overlap at " + x + "," + z);
                if (c != null || h != null || p != null) assertTrue(SectionRules.inside(v, x, z, 0), "outside at " + x + "," + z);
                if (h != null && h[2] == 3 && h[3] == 3) cottages++;
                if (p != null && p[0] == 4 && p[1] == 0) plots++;
                if (c != null) church++;
            }
        assertEquals(6, cottages);
        assertEquals(4, plots);
        assertEquals(HageLayout.CH_W * HageLayout.CH_D, church);
    }

    @Test void theChurchDoorFacesThePathAndTheTowerIsTaller() {
        int[] door = {5, HageLayout.CH_D - 1};
        assertTrue(HageLayout.churchDoor(door));
        assertTrue(HageLayout.churchHeight(new int[]{5, 1}) > HageLayout.churchHeight(new int[]{1, 6}));
        int[] edge = HageLayout.church(v, v.cx(), v.cz() - 6 - 1);
        assertNotNull(edge);
        assertTrue(HageLayout.churchDoor(edge), "the door is on the well side");
    }
}
