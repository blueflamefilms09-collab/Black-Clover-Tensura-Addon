package com.newuniverse.nusmp.multiverse.sections;

import com.newuniverse.nusmp.multiverse.sections.SectionRules.Section;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SectionRulesTest {
    @Test void sectionsDoNotTouchEachOtherOrTheHub() {
        for (Section a : SectionRules.ALL) {
            assertTrue(Math.hypot(a.cx(), a.cz()) - a.radius() > 200, a.id() + " stays out of the hub's reach");
            for (Section b : SectionRules.ALL) if (a != b) assertTrue(Math.hypot(a.cx() - b.cx(), a.cz() - b.cz()) > a.radius() + b.radius() + 50, a.id() + " vs " + b.id());
        }
    }

    @Test void theDoorIsInsideItsSectionAndFarFromTheMiddleOfTheWoods() {
        for (Section s : SectionRules.ALL) {
            int[] d = SectionRules.door(s);
            assertTrue(SectionRules.inside(s, d[0], d[1], 0), s.id());
            if (!s.moonGated() && !s.town()) assertTrue(Math.hypot(d[0] - s.cx(), d[1] - s.cz()) >= s.radius() * 0.4, "hidden away from the middle");
        }
    }

    @Test void noTreeStandsOnTheDoorOrOutsideTheCircle() {
        Section w = SectionRules.byId("witches_woods");
        int[] d = SectionRules.door(w);
        int trees = 0;
        for (int x = w.cx() - w.radius(); x <= w.cx() + w.radius(); x++)
            for (int z = w.cz() - w.radius(); z <= w.cz() + w.radius(); z++)
                if (SectionRules.tree(w, x, z)) {
                    trees++;
                    assertTrue(Math.hypot(x - d[0], z - d[1]) > 5, "no tree at the door");
                    assertTrue(SectionRules.inside(w, x, z, 0));
                }
        assertTrue(trees > 100 && trees < 600, "a forest, not a wall: " + trees);
    }

    @Test void fullMoonOnlyOnTheEighthNightAfterDusk() {
        assertTrue(SectionRules.fullMoon(13000));
        assertTrue(SectionRules.fullMoon(23000));
        assertFalse(SectionRules.fullMoon(6000));
        assertFalse(SectionRules.fullMoon(24000L + 14000));
        assertTrue(SectionRules.fullMoon(8 * 24000L + 15000));
    }

    @Test void theSeaDoorNeedsTheMoonButTheWoodsDoNot() {
        Section sea = SectionRules.byId("seabed_shore"), woods = SectionRules.byId("witches_woods");
        assertFalse(SectionRules.doorOpens(sea, 6000, false));
        assertTrue(SectionRules.doorOpens(sea, 13500, false));
        assertTrue(SectionRules.doorOpens(sea, 6000, true));
        assertTrue(SectionRules.doorOpens(woods, 6000, false));
    }

    @Test void lookupsAndCooldown() {
        assertNotNull(SectionRules.nearest(0, -420, 0));
        assertNull(SectionRules.nearest(0, 0, SectionRules.WAKE));
        assertTrue(SectionRules.atDoor(SectionRules.byId("seabed_shore"), 0.5, 420.5));
        assertFalse(SectionRules.cooledDown(50, 0));
        assertTrue(SectionRules.cooledDown(100, 0));
    }
}
