package com.newuniverse.nusmp.wizard;

import com.google.gson.JsonParser;
import com.newuniverse.nusmp.wizard.tower.TowerPlan;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/** 7.26.0: the great tower's file, its rooms and where the world puts it. */
class TowerPlanTest {
    private static final TowerPlan T = TowerPlan.get();

    private static boolean free(int x, int y, int z) {
        String n = T.name(x, y, z);
        return n.isEmpty() || n.equals("minecraft:air") || n.startsWith("minecraft:light") || n.contains("candle");
    }

    private static boolean stands(int x, int y, int z) { return free(x, y, z) && free(x, y + 1, z) && !free(x, y - 1, z); }

    @Test
    void theColumnsAndTheCellsAgree() {
        int[] seen = {0};
        for (int x = T.x0; x <= T.x1; x += 7) for (int z = T.z0; z <= T.z1; z += 5) {
            int cx = x, cz = z;
            T.column(x, z, (y, id) -> { seen[0]++; assertEquals(id, T.id(cx, y, cz)); });
        }
        assertTrue(seen[0] > 50_000);
        assertEquals(0, T.id(T.x1 + 1, 0, 0));
    }

    @Test
    void theWizardTheSecretAndTheCandlesAreWhereTheCodeLooks() {
        int[] w = TowerPlan.WIZARD, s = TowerPlan.SECRET;
        assertTrue(stands(w[0], w[1], w[2]), "the wizard has a floor and room");
        assertTrue(TowerPlan.onPlatform(w[0] + .5, w[1], w[2] + .5) && TowerPlan.inHall(w[0], w[1], w[2]));
        assertEquals(TowerPlan.CHEST, T.name(s[0], s[1], s[2]));
        int chests = 0;
        for (int x = T.x0; x <= T.x1; x++) for (int z = T.z0; z <= T.z1; z++) for (int y = T.y0; y <= T.y1; y++) if (T.name(x, y, z).equals(TowerPlan.CHEST)) chests++;
        assertEquals(1, chests, "one secret, one chest");
        assertTrue(T.candles().size() >= 50 && T.candles().size() <= 80, "candles: " + T.candles().size());
    }

    /** From the road, through the gate, up to the wizard and all the way to the hidden chest: on foot, one block up at most, two high. */
    @Test
    void everythingCanBeReachedOnFoot() {
        Set<Long> seen = new HashSet<>();
        ArrayDeque<int[]> open = new ArrayDeque<>();
        open.add(new int[]{0, 0, 80});
        boolean wizard = false, secret = false;
        while (!open.isEmpty()) {
            int[] c = open.poll();
            if (Math.abs(c[0]) <= 1 && c[1] == TowerPlan.PLATFORM && c[2] == TowerPlan.WIZARD[2] + 2) wizard = true;
            if (c[0] == 0 && c[1] == TowerPlan.STAR && c[2] == TowerPlan.SECRET[2] + 1) secret = true;
            for (int[] d : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) for (int dy = 1; dy >= -3; dy--) {
                int x = c[0] + d[0], y = c[1] + dy, z = c[2] + d[1];
                if (!T.inBox(x, y, z) || !stands(x, y, z) || dy == 1 && !free(c[0], c[1] + 2, c[2]) || T.name(x, y - 1, z).contains("fence")) continue;
                if (seen.add(((long) (x + 200) << 40) | ((long) (y + 200) << 20) | (z + 200))) open.add(new int[]{x, y, z});
                break;
            }
        }
        assertTrue(wizard, "the wizard can be reached");
        for (int[][] way : new int[][][]{TowerPlan.ROAD, TowerPlan.READING_SPOTS}) for (int[] c : way)
            assertTrue(seen.contains(((long) (c[0] + 200) << 40) | ((long) (c[1] + 200) << 20) | (c[2] + 200)), "the mages can walk to " + java.util.Arrays.toString(c));
        assertTrue(secret, "the hidden chest can be reached");
    }

    @Test
    void theTowerHoldsItselfAndNotTheLandBesideTheRoad() {
        assertTrue(T.holds(0, 50, 0) && T.holds(30, 5, 30) && T.holds(0, -1, 80));
        assertFalse(T.holds(40, 0, 80) || T.holds(0, T.y1 + 1, 0) || T.holds(0, T.y0 - 1, 0));
    }

    @Test
    void theGroundIsTheMiddleHeightWithinTheWorld() {
        assertEquals(70, TowerPlan.ground(new int[]{40, 71, 70, 69, 200}, 63, 320));
        assertEquals(64, TowerPlan.ground(new int[]{63, 63, 63}, 63, 320));
        assertEquals(175, TowerPlan.ground(new int[]{250, 260, 240}, 63, 320));
        assertTrue(175 + T.y1 < 320);
    }

    /** Both ring sets draw their first angle and distance from the same numbers, so the tower lies behind the Gateway; each is then moved up to 112 blocks by the search for nice land. */
    @Test
    void theTowerAndTheGatewayDoNotMeet() throws Exception {
        int gate = distance("mega_gateway"), tower = distance("great_tower");
        Random r = new Random(7);
        int met = 0, n = 200_000;
        double far = 0;
        for (int i = 0; i < n; i++) {
            double f = r.nextDouble() - .5, a = r.nextDouble() * Math.PI * 2;
            int[] g = place(r, a, gate, f), t = place(r, a, tower, f);
            int dx = g[0] - t[0], dz = g[1] - t[1];
            if (Math.abs(dx) < 56 + 40 && dz > -56 - 40 && dz < 96 + 40) met++;
            far = Math.max(far, Math.hypot(t[0], t[1]));
        }
        assertTrue(met <= n / 5_000, met + " of " + n + " worlds");
        assertTrue(far < 1_300, "farthest " + far);
    }

    private static int[] place(Random r, double angle, int distance, double f) {
        double c = 4 * distance + f * distance * 2.5;
        return new int[]{(int) Math.round(Math.cos(angle) * c) * 16 + r.nextInt(225) - 112, (int) Math.round(Math.sin(angle) * c) * 16 + r.nextInt(225) - 112};
    }

    private static int distance(String set) throws Exception {
        var p = JsonParser.parseString(Files.readString(Path.of("src/main/resources/data/anime_multiverse/worldgen/structure_set/" + set + ".json"))).getAsJsonObject().getAsJsonObject("placement");
        assertEquals("minecraft:concentric_rings", p.get("type").getAsString());
        assertEquals(1, p.get("count").getAsInt(), "one per world");
        return p.get("distance").getAsInt();
    }

    @Test
    void theNamesAreBlockStates() {
        for (String n : T.names) assertTrue(n.isEmpty() || n.matches("minecraft:[a-z_]+(\\[[a-z_=,0-9]+])?"), n);
        assertEquals("", T.names.get(0));
        assertEquals(List.copyOf(new HashSet<>(T.names)).size(), T.names.size());
    }

    /** It was nearly black inside. With the lights every place a player can stand on is bright, and they are few enough to be put in within seconds. */
    @Test
    void theTowerIsBrightInside() {
        java.util.List<int[]> lights = com.newuniverse.nusmp.wizard.tower.TowerGlow.cells();
        System.out.println("tower lights: " + lights.size());
        assertTrue(lights.size() > 100 && lights.size() < 1200, "lights: " + lights.size());
        Set<String> places = new HashSet<>();
        java.util.Map<Long, Integer> chunk = new java.util.HashMap<>();
        for (int[] c : lights) {
            assertTrue(places.add(c[0] + "," + c[1] + "," + c[2]));
            assertTrue(T.name(c[0], c[1], c[2]).isEmpty() || T.name(c[0], c[1], c[2]).equals("minecraft:air"), "a light stands in " + T.name(c[0], c[1], c[2]));
            chunk.merge(((long) (c[0] >> 4) << 32) ^ (c[2] >> 4) & 0xFFFFFFFFL, 1, Integer::sum);
        }
        assertTrue(java.util.Collections.max(chunk.values()) <= 300, "in one step: " + java.util.Collections.max(chunk.values()));
        assertTrue(com.newuniverse.nusmp.wizard.tower.TowerGlow.darkest() >= 8, "the darkest place: " + com.newuniverse.nusmp.wizard.tower.TowerGlow.darkest());
    }
}
