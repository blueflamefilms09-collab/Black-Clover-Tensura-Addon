package com.newuniverse.nusmp.labyrinth.mega.overstay;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.newuniverse.nusmp.labyrinth.mega.overstay.OverstayRules.Candidate;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class OverstayTimerTest {
    @Test
    void warnedTwiceThenHunted() {
        assertEquals(600, OverstayRules.at(1, 15, 10));
        assertEquals(780, OverstayRules.at(2, 15, 10));
        assertEquals(900, OverstayRules.at(3, 15, 10));
        assertEquals(840, OverstayRules.at(3, 15, 51));
        assertEquals(840, OverstayRules.at(3, 15, -100));
        assertEquals(0, OverstayRules.stage(599, 15, 10));
        assertEquals(1, OverstayRules.stage(600, 15, 10));
        assertEquals(2, OverstayRules.stage(899, 15, 10));
        assertEquals(3, OverstayRules.stage(900, 15, 10));
        for (int m = 1; m <= 120; m++) for (int floor : new int[] {1, 50, 51, 100}) {
            assertTrue(OverstayRules.at(1, m, floor) < OverstayRules.at(2, m, floor) && OverstayRules.at(2, m, floor) < OverstayRules.at(3, m, floor), m + " minutes, floor " + floor);
        }
        assertTrue(OverstayRules.applies(1) && OverstayRules.applies(-100));
        assertFalse(OverstayRules.applies(0) || OverstayRules.applies(101));
    }

    @Test
    void restIsLimitedAndSteppingOutDoesNotRefillIt() {
        OverstayRules.Clock c = new OverstayRules.Clock();
        for (int i = 0; i < 120; i++) c.second(true);
        assertEquals(0, c.seconds);
        for (int i = 0; i < 60; i++) c.second(true);
        assertEquals(60, c.seconds);
        c.second(false);
        c.second(true);
        assertEquals(61, c.seconds);
        for (int i = 0; i < 100; i++) c.second(true);
        assertEquals(161, c.seconds);
    }

    @Test
    void asStrongAsTheFloor() {
        assertEquals(4980, OverstayRules.health(400, 0.35, 10), 1);
        assertEquals(38, OverstayRules.hit(0.12, 10), 1);
        assertTrue(OverstayRules.health(400, 0.35, 100) > 5 * OverstayRules.health(400, 0.35, 10));
    }

    @Test
    void huntsWhoStayedLongestThenTheWeakest() {
        UUID a = new UUID(0, 1), b = new UUID(0, 2), c = new UUID(0, 3);
        assertEquals(b, OverstayRules.prey(List.of(new Candidate(a, 900, 20), new Candidate(b, 880, 6), new Candidate(c, 100, 1))));
        assertNull(OverstayRules.prey(List.of()));
    }

    @Test
    void theSameWordsEverywhere() throws Exception {
        JsonObject fragment = json("tools/lang/overstay.json"), en = json("src/main/resources/assets/anime_multiverse/lang/en_us.json");
        for (Map.Entry<String, String> e : OverstayText.all().entrySet()) {
            assertEquals(e.getValue(), fragment.get(e.getKey()).getAsString());
            assertEquals(e.getValue(), en.get(e.getKey()).getAsString());
        }
    }

    private static JsonObject json(String path) throws Exception { return JsonParser.parseString(Files.readString(Path.of(path))).getAsJsonObject(); }
}
