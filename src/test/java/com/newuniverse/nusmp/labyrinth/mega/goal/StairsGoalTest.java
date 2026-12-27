package com.newuniverse.nusmp.labyrinth.mega.goal;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.newuniverse.nusmp.labyrinth.mega.goal.StairsGoal.Kind;
import com.newuniverse.nusmp.labyrinth.mega.goal.StairsGoal.Seal;
import com.newuniverse.nusmp.labyrinth.mega.lockdown.SquadRooms;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class StairsGoalTest {
    @Test
    void squadsAndElitesGrowWithTheFloor() {
        assertEquals(3, SquadRooms.squads(1));
        assertEquals(3, SquadRooms.squads(-10));
        assertEquals(4, SquadRooms.squads(11));
        assertEquals(7, SquadRooms.squads(1000));
        assertEquals(1, SquadRooms.elites(1));
        assertEquals(4, SquadRooms.elites(701));
        for (int f = 1; f <= 1000; f++) assertTrue(SquadRooms.elites(f) <= SquadRooms.squads(f));
    }

    @Test
    void theSameRoomsEveryTime() {
        List<Integer> ids = List.of(4, 9, 12, 20, 31), back = List.of(31, 20, 12, 9, 4);
        assertEquals(SquadRooms.pick(77L, ids, 3), SquadRooms.pick(77L, back, 3));
        assertEquals(3, new HashSet<>(SquadRooms.pick(77L, ids, 3)).size());
        assertEquals(5, SquadRooms.pick(77L, ids, 7).size());
        assertTrue(SquadRooms.pick(77L, List.of(), 3).isEmpty());
    }

    @Test
    void onlyGoalsTheFloorCanOffer() {
        Set<Kind> seen = EnumSet.noneOf(Kind.class);
        for (long seed = 0; seed < 200; seed++) {
            List<Kind> all = StairsGoal.plan(seed, 1, EnumSet.allOf(Kind.class));
            assertEquals(1, all.size());
            seen.addAll(all);
            assertEquals(List.of(Kind.KEY), StairsGoal.plan(seed, 900, EnumSet.of(Kind.KEY)));
            assertEquals(3, StairsGoal.plan(seed, 900, EnumSet.allOf(Kind.class)).size());
        }
        assertEquals(EnumSet.allOf(Kind.class), seen);
        assertTrue(StairsGoal.plan(1L, 1, Set.of()).isEmpty());
        assertEquals(2, StairsGoal.count(55));
        assertEquals(1, StairsGoal.count(56));
    }

    @Test
    void earnedOrWornOut() {
        List<Kind> plan = List.of(Kind.KEY, Kind.HUNT);
        assertEquals(Seal.CLOSED, StairsGoal.seal(plan, Kind.KEY.bit(), 599, 600));
        assertEquals(Seal.TIME, StairsGoal.seal(plan, Kind.KEY.bit(), 600, 600));
        assertEquals(Seal.EARNED, StairsGoal.seal(plan, Kind.KEY.bit() | Kind.HUNT.bit(), 600, 600));
        assertEquals(Seal.EARNED, StairsGoal.seal(List.of(), 0, 0, 600));
        assertEquals(Kind.HUNT, StairsGoal.next(plan, Kind.KEY.bit()));
    }

    @Test
    void directions() {
        assertEquals("n", StairsGoal.direction(0, -5));
        assertEquals("e", StairsGoal.direction(5, 0));
        assertEquals("sw", StairsGoal.direction(-5, 5));
        assertEquals("nw", StairsGoal.direction(-5, -5));
    }

    @Test
    void theWordsAreInTheLanguageFile() throws Exception {
        JsonObject frag = JsonParser.parseString(Files.readString(Path.of("tools/lang/stairs_goal.json"))).getAsJsonObject();
        JsonObject lang = JsonParser.parseString(Files.readString(Path.of("src/main/resources/assets/anime_multiverse/lang/en_us.json"))).getAsJsonObject();
        GoalText.all().forEach((k, v) -> assertEquals(v, frag.get(k) == null ? null : frag.get(k).getAsString(), k));
        for (String k : frag.keySet()) assertEquals(frag.get(k), lang.get(k), k);
    }

    @Test
    void theKeyMovesAndNeverStaysPut() {
        for (long seed : new long[]{0L, 7L, -99L}) {
            assertEquals(0, StairsGoal.keyPlace(seed, 0, 5));
            assertEquals(0, StairsGoal.keyPlace(seed, 4, 1));
            for (int h = 0; h < 40; h++) {
                int a = StairsGoal.keyPlace(seed, h, 5), b = StairsGoal.keyPlace(seed, h + 1, 5);
                assertTrue(a >= 0 && a < 5 && a != b, "hop " + h + ": " + a + " then " + b);
            }
        }
    }
}
