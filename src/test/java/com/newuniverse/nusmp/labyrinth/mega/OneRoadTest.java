package com.newuniverse.nusmp.labyrinth.mega;

import com.newuniverse.nusmp.labyrinth.mega.floors.AlignmentRules;
import com.newuniverse.nusmp.labyrinth.mega.floors.PlayerDungeonAlignment;
import com.newuniverse.nusmp.labyrinth.mega.goal.StairsGoal;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** The one road: every door leads to it, both sides' themes stand on it, a floor's family follows its theme, and nobody's old depth is lost. */
class OneRoadTest {
    @Test void everyDoorLeadsToTheOneRoadOnlyWhileItIsOn() {
        assertEquals(Polarity.ABYSSAL, OneRoad.road(Polarity.ABYSSAL), "two roads: the door's own");
        OneRoad.as(true, () -> {
            assertEquals(Polarity.HOLY, OneRoad.road(Polarity.ABYSSAL));
            assertEquals(Polarity.HOLY, OneRoad.road(Polarity.HOLY));
            assertNull(OneRoad.road(null), "the way home is no road");
            return null;
        });
        assertFalse(OneRoad.on(), "the switch is put back");
    }

    @Test void theOneRoadMixesTheThemesOfBothSides() {
        OneRoad.as(true, () -> {
            Set<Polarity> seen = EnumSet.noneOf(Polarity.class);
            int abyssal = 0;
            RegionTheme last = null;
            for (int decade = 0; decade < 200; decade++) {
                RegionTheme t = RegionTheme.pick(77L, decade, last, Polarity.HOLY);
                assertNotEquals(last, t);
                Polarity f = OneRoad.family(t, decade);
                if (t.favoursHoly()) assertEquals(Polarity.HOLY, f);
                if (t.favoursAbyss()) assertEquals(Polarity.ABYSSAL, f);
                if (f == Polarity.ABYSSAL) abyssal++;
                seen.add(f);
                last = t;
            }
            assertEquals(2, seen.size());
            assertTrue(abyssal > 60 && abyssal < 140, "neither side takes over: " + abyssal + " of 200");
            return null;
        });
    }

    @Test void twoRoadsStillKeepTheirThemesApart() {
        RegionTheme last = null;
        for (int i = 0; i < 100; i++) {
            RegionTheme t = RegionTheme.pick(77L, i, last, Polarity.HOLY);
            assertFalse(t.exclusive() && t.favoursAbyss(), t + " on the Holy road");
            last = t;
        }
    }

    @Test void anAbyssalFloorCountsAsAbyssalForBossesAndQuests() {
        assertEquals(-20, OneRoad.signed(20, Polarity.ABYSSAL));
        assertEquals(20, OneRoad.signed(20, Polarity.HOLY));
        assertEquals(-20, OneRoad.signed(-20, null));
        assertTrue(OneRoad.looksHoly("abyss", 5), "two roads: the sign decides");
        assertFalse(OneRoad.as(true, () -> OneRoad.looksHoly("abyss", 5)), "one road: the look decides");
    }

    @Test void joiningTheRoadsKeepsTheDeeperDepthAndOpensTheLock() {
        PlayerDungeonAlignment s = PlayerDungeonAlignment.of("abyssal", true, 3, 40, 99L);
        assertTrue(AlignmentRules.joinRoads(s));
        assertEquals(40, s.deepestHoly());
        assertEquals(40, s.deepestAbyssal(), "the old number stays written down");
        assertFalse(s.locked());
        assertEquals(Polarity.HOLY, s.chosen());
        assertFalse(AlignmentRules.joinRoads(s), "a second login changes nothing");
        PlayerDungeonAlignment holy = PlayerDungeonAlignment.of("holy", false, 60, 5, 0L);
        assertFalse(AlignmentRules.joinRoads(holy));
        assertEquals(60, holy.deepestHoly());
        assertFalse(AlignmentRules.joinRoads(new PlayerDungeonAlignment()), "a newcomer stays untouched");
    }

    @Test void theKeyIsOnEveryFloorThatHasAPlaceForIt() {
        for (long seed = 0; seed < 200; seed++) for (int floor : new int[] {1, 7, 55, 150}) {
            List<StairsGoal.Kind> before = StairsGoal.plan(seed, floor, EnumSet.allOf(StairsGoal.Kind.class));
            List<StairsGoal.Kind> now = StairsGoal.plan(seed, floor, EnumSet.allOf(StairsGoal.Kind.class), true);
            assertEquals(1, now.stream().filter(k -> k == StairsGoal.Kind.KEY).count());
            assertTrue(now.containsAll(before), "no goal is lost");
            assertTrue(now.size() <= before.size() + 1);
            assertEquals(before, StairsGoal.plan(seed, floor, EnumSet.allOf(StairsGoal.Kind.class), false));
        }
        assertFalse(StairsGoal.plan(1L, 5, EnumSet.of(StairsGoal.Kind.HOLD), true).contains(StairsGoal.Kind.KEY), "no place, no key");
    }
}
