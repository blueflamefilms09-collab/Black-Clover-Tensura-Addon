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
    @Test void compassPointsTheRightWay() {
        assertEquals("north", PathGuide.compass(0, -100));
        assertEquals("east", PathGuide.compass(100, 0));
        assertEquals("south", PathGuide.compass(0, 100));
        assertEquals("west", PathGuide.compass(-100, 0));
        assertEquals("north-east", PathGuide.compass(100, -100));
        assertEquals("south-west", PathGuide.compass(-100, 100));
    }
    @Test void distanceIsRoundedAndNeverExact() {
        assertEquals("less than 50", PathGuide.roughDistance(20));
        assertEquals("about 450", PathGuide.roughDistance(431));
        assertEquals("The nearest Gateway is about 150 blocks to the east.", PathGuide.gatewayHint(150, 5));
    }
    @Test void theTowerIsNamedByDirectionAndNeverExactly() {
        assertEquals("The Grimoire Tower is about 650 blocks to the north-west.", PathGuide.towerHint(-460, -460));
        assertEquals("You are at the Grimoire Tower. Walk in through the gate.", PathGuide.towerHint(30, 60));
        assertTrue(PathGuide.steps(0, false, false, 0, 0).get(2).how().contains("/multiverse path tower"));
    }
    @Test void gatewayStepPointsAtTheCommand() {
        assertTrue(PathGuide.steps(0, false, false, 0, 0).get(1).how().contains("/multiverse path gateway"));
    }
}
