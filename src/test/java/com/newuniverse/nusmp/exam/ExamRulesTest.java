package com.newuniverse.nusmp.exam;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.newuniverse.nusmp.exam.ExamRules.Captain;
import com.newuniverse.nusmp.exam.ExamRules.Rival;
import com.newuniverse.nusmp.wizard.tower.TowerPlan;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/** The exam's numbers against the hand table of 04_EXAM.md, and the coliseum's file. */
class ExamRulesTest {
    private static void check(int points, String hands, double... percent) {
        assertEquals(points, ExamRules.points(percent));
        assertEquals(hands, String.join(" ", ExamRules.raised(ExamRules.hands(percent)).stream().map(Captain::squad).toList()));
    }

    @Test
    void theHandTable() {
        assertEquals(9, Integer.bitCount(ExamRules.hands(new double[]{100, 100, 90, 100, 100})));
        check(99, String.join(" ", ExamRules.CAPTAINS.stream().map(Captain::squad).toList()), 100, 100, 90, 100, 100);
        check(78, "crimson_lion_kings black_bull aqua_deer green_praying_mantis purple_orca coral_peacock", 75, 60, 60, 60, 100);
        check(59, "black_bull", 62.5, 60, 80, 60, 50);
        check(56, "black_bull", 37.5, 0, 10, 60, 100);
        check(57, "blue_rose_maidens aqua_deer coral_peacock", 75, 80, 60, 100, 25);
        check(67, "black_bull green_praying_mantis", 62.5, 80, 40, 0, 100);
        check(33, "", 37.5, 40, 60, 0, 30);
    }

    @Test
    void theNumbersAddUp() {
        for (Captain c : ExamRules.CAPTAINS) assertEquals(100, Arrays.stream(c.taste()).sum(), c.name());
        assertEquals(100, ExamRules.RIVALS.stream().mapToInt(Rival::weight).sum());
        assertEquals(100, Arrays.stream(ExamRules.Test.values()).mapToInt(t -> t.max).sum());
        assertEquals(100, ExamRules.duelPercent(true, 1));
        assertEquals(70, ExamRules.duelPercent(false, 0));                                      // 28 of 40 points
        assertEquals(List.of(0, 1, 2, 3, 5), java.util.stream.IntStream.of(0, 1, 4, 7, 9).mapToObj(ExamRules::stars).toList());
        Random dice = new Random(7);
        for (Rival last : ExamRules.RIVALS) for (int i = 0; i < 300; i++) assertNotEquals(last.id(), ExamRules.draw(last.id(), dice::nextInt).id());
    }

    @Test
    void theRulesFileSaysTheSame() throws Exception {
        JsonObject f = JsonParser.parseString(Files.readString(Path.of("docs/owner/wizard_tower_pack/data/exam_rules.json"))).getAsJsonObject();
        String all = f.toString();
        for (Captain c : ExamRules.CAPTAINS) assertTrue(all.contains(c.squad()), c.squad());
        for (Rival r : ExamRules.RIVALS) assertTrue(all.contains(r.name()) || all.contains(r.id()), r.id());
    }

    @Test
    void onlyTheTwoOfAPairAndNobodyDies() {
        UUID a = new UUID(1, 1), b = new UUID(1, 2), c = new UUID(1, 3);
        assertTrue(ExamRules.mayHurt(a, b, b, true) && ExamRules.mayHurt(a, b, null, true));
        assertFalse(ExamRules.mayHurt(a, b, c, true) || ExamRules.mayHurt(a, b, b, false));
        assertEquals(4, ExamRules.clamp(4, 20, 0));
        assertEquals(19 + 3, ExamRules.clamp(500, 20, 3));
        assertEquals(0, ExamRules.clamp(500, 1, 0));
    }

    @Test
    void theRingsAreFreeSandAndDoNotTouch() {
        TowerPlan t = TowerPlan.read(ExamRules.PLACE);
        for (int i = 0; i < ExamRules.MAX_PLAYERS; i++) {
            double[] r = ExamRules.ring(i);
            for (int j = 0; j < i; j++) assertTrue(Math.hypot(r[0] - ExamRules.ring(j)[0], r[1] - ExamRules.ring(j)[1]) >= 2 * ExamRules.RING_RADIUS, i + " and " + j);
            for (int dx = -12; dx <= 12; dx++) for (int dz = -12; dz <= 12; dz++) if (dx * dx + dz * dz <= 144) {
                int x = (int) Math.floor(r[0] + dx), z = (int) Math.floor(r[1] + dz);
                assertFalse(t.name(x, ExamRules.FLOOR - 1, z).isEmpty() || t.name(x, ExamRules.FLOOR - 1, z).equals("minecraft:air"), "no floor at " + x + " " + z);
                for (int y = 0; y < 3; y++) { String n = t.name(x, ExamRules.FLOOR + y, z); assertTrue(n.isEmpty() || n.equals("minecraft:air"), n + " at " + x + " " + (ExamRules.FLOOR + y) + " " + z); }
            }
        }
    }

    /** Each captain stands on something, with room for a body. */
    @Test
    void theCaptainsHaveAFloor() {
        TowerPlan t = TowerPlan.read(ExamRules.PLACE);
        for (int i = 0; i < 9; i++) {
            double[] c = ExamRules.captain(i);
            int x = (int) Math.floor(c[0] + 0.5), z = (int) Math.floor(c[1] + 0.5);
            StringBuilder s = new StringBuilder();
            for (int y = 12; y < 24; y++) s.append(y).append('=').append(t.name(x, y, z)).append(' ');
            String under = t.name(x, ExamRules.BALCONY - 1, z);
            assertFalse(under.isEmpty() || under.equals("minecraft:air"), i + " stands on nothing: " + s);
            for (int y = 0; y < 2; y++) { String n = t.name(x, ExamRules.BALCONY + y, z); assertTrue(n.isEmpty() || n.equals("minecraft:air"), i + " is in a block: " + s); }
        }
    }
}
