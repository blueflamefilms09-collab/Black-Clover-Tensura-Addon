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

    /** Nothing of the coliseum stands in the way of the flight, the wall and the marks. */
    @Test
    void theGateIsOpenAndTheGiftsAreThoseOfThePlan() throws Exception {
        TowerPlan plan = TowerPlan.read(ExamRules.PLACE);
        for (int x = -5; x <= 5; x++) for (int z = 48; z <= 61; z++) for (int y = ExamRules.FLOOR; y < ExamRules.FLOOR + 4; y++) {
            assertTrue(ExamRules.inGate(x, y, z));
            assertTrue(plan.name(x, y, z).endsWith("air"), "the gate is shut at " + x + " " + y + " " + z);
        }
        assertFalse(ExamRules.inGate(0, ExamRules.FLOOR, 72));
        for (int x = plan.x0; x <= plan.x1; x++) for (int z = plan.z0; z <= plan.z1; z++) if (!ExamRules.held(x, z)) assertEquals(0, plan.id(x, 0, z), "a stone outside the held ground");
        assertEquals(3, ExamRules.giftKills("silver_eagle", 1, true, 1, 1));
        assertEquals(2, ExamRules.giftKills("black_bull", 1, false, 0.4, 1));
        assertEquals(1, ExamRules.giftKills("black_bull", 1, false, 0.5, 1));
        assertEquals(2, ExamRules.giftKills("green_praying_mantis", 8, false, 1, 1));
        assertEquals(3, ExamRules.giftKills("green_praying_mantis", 8, false, 1, 2));
        for (ExamRules.Captain c : ExamRules.CAPTAINS) assertEquals(1, ExamRules.giftKills(c.squad(), 4, true, 0.1, 0));
        assertEquals(1, ExamRules.giftKills("golden_dawn", 4, true, 0.1, 1));
    }

    @Test
    void yamiTakesWhoWonWithoutASprout() {
        double[] won = {0, 0, 0, 0, 100}, lost = {100, 100, 100, 0, 40};
        assertEquals(1, ExamRules.hands(won, true) >> ExamRules.BLACK_BULL & 1);
        assertEquals(ExamRules.hands(lost), ExamRules.hands(lost, true));
        assertEquals(ExamRules.hands(won), ExamRules.hands(won, false));
    }

    @Test
    void theTestsHaveRoom() {
        TowerPlan t = TowerPlan.read(ExamRules.PLACE);
        double[] was = null;
        for (int i = 0; i <= ExamRules.RINGS; i++) {
            double[] r = ExamRules.flightRing(i % ExamRules.RINGS);
            for (int k = 0; was != null && k <= 40; k++) for (int up = -3; up <= 3; up++) {
                String n = t.name((int) Math.floor(was[0] + (r[0] - was[0]) * k / 40), (int) (ExamRules.FLOOR + was[1] + (r[1] - was[1]) * k / 40) + up, (int) Math.floor(was[2] + (r[2] - was[2]) * k / 40));
                assertTrue(n.isEmpty() || n.equals("minecraft:air"), n + " between the rings " + (i - 1) + " and " + i);
            }
            was = r;
        }
        for (int ring = 0; ring < ExamRules.MAX_PLAYERS; ring++) for (int m = 0; m < ExamRules.MARKS; m++) for (int s = 0; s < 900; s += 3) {
            double[] p = ExamRules.mark(m, s, ring), r = ExamRules.ring(ring);
            assertTrue(p[1] > 1.4 && Math.hypot(p[0], p[2]) < 15, "a mark flies too far or into the sand");
            String n = t.name((int) Math.floor(r[0] + p[0]), ExamRules.FLOOR + (int) p[1], (int) Math.floor(r[1] + p[2]));
            assertTrue(n.isEmpty() || n.equals("minecraft:air"), n + " in the way of a mark of ring " + ring);
        }
    }

    @Test
    void aRingIsFlownThroughAndNotJumped() {
        for (int i = 0; i < ExamRules.RINGS; i++) {
            double[] r = ExamRules.flightRing(i), a = {r[0] - r[3] / 2, r[1], r[2] - r[4] / 2}, b = {r[0] + r[3] / 2, r[1] + 1, r[2] + r[4] / 2};
            assertTrue(ExamRules.through(i, a, b, 1.6) && ExamRules.through(i, b, a, 1.6));
            assertFalse(ExamRules.through(i, a, b, 0.9));                                       // too far for one tick
            a[1] += 4; b[1] += 4;
            assertFalse(ExamRules.through(i, a, b, 1.6));                                       // over it
        }
    }

    @Test
    void theWallTheMarksAndTheSeed() {
        assertEquals(List.of(0, 1, 2, 3, 4, 5), java.util.stream.DoubleStream.of(59, 60, 99, 100, 129, 130).mapToObj(h -> ExamRules.wallRings(h, 100)).toList());
        assertEquals(0, ExamRules.wallRings(0, 0));
        assertEquals(10, ExamRules.leastPar(25000), 1e-9);
        double[] eye = {0, 1.6, 7}, m = ExamRules.mark(3, 200, 2), d = {m[0] - eye[0], m[1] - eye[1], m[2] - eye[2]};
        double l = Math.sqrt(d[0] * d[0] + d[1] * d[1] + d[2] * d[2]);
        double[] look = {d[0] / l, d[1] / l, d[2] / l};
        int only = (1 << ExamRules.MARKS) - 1 & ~(1 << 3);
        assertEquals(3, ExamRules.shot(eye, look, 200, 0, 2, only));
        assertEquals(3, ExamRules.shot(eye, look, 206, 6, 2, only));
        assertEquals(-1, ExamRules.shot(eye, look, 200, 0, 2, only | 1 << 3));
        assertEquals(-1, ExamRules.shot(eye, new double[]{0, 0, 1}, 200, 4, 2, 0));
        Random dice = new Random(3);
        ExamRules.Seed good = new ExamRules.Seed(dice::nextInt), greedy = new ExamRules.Seed(dice::nextInt);
        int ticks = 0;
        while (good.step < ExamRules.STEPS && ticks < 1200) { good.tick(good.thirsty); ticks++; }
        assertTrue(good.step == ExamRules.STEPS && ticks < 800, "a careful player needs " + ticks + " ticks");
        for (int i = 0; i < 1200; i++) greedy.tick(true);
        assertTrue(greedy.step <= 1, "who only pours stays small: " + greedy.step);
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
