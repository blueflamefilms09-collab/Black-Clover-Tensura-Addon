package com.newuniverse.nusmp.guide;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import java.util.List;

class PathGuideTest {
    @Test void freshPlayerIsToldToGrowFirst() {
        var s = PathGuide.steps(0, false, false, 250_000, 1_000_000);
        assertEquals("Grow your soul (EP)", PathGuide.next(s).title());
    }
    @Test void skipsDoneStepsAndNamesTheNextOne() {
        var s = PathGuide.steps(30_000, false, true, 250_000, 1_000_000);
        assertEquals("Get your grimoire", PathGuide.next(s).title());
    }
    @Test void gateOffHidesRealmSteps() {
        var s = PathGuide.steps(5_000_000, true, true, 0, 0);
        assertEquals(4, s.size());
        assertNull(PathGuide.next(s));
    }
    @Test void realmStepsFollowEp() {
        List<PathGuide.Step> s = PathGuide.steps(300_000, true, true, 250_000, 1_000_000);
        assertEquals("Hidden Sea Temple (1000000 EP)", PathGuide.next(s).title());
    }
}
