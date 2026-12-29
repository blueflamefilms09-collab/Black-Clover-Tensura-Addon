package com.newuniverse.nusmp.vfx.client.follower;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The dragon and the wolf move like animals: the feet stay where they stand, nothing jumps, and they turn to the side they go to. */
class BeastMotionTest {
    private static final String[] FEET = {"leg_fr_foot", "leg_fl_foot", "leg_br_foot", "leg_bl_foot"};
    private final FollowerLookPose pose = new FollowerLookPose();
    private float[] head = new float[18];

    private static FollowerLookData look(String card) throws IOException {
        try (var in = Files.newInputStream(Path.of("src/main/resources/assets/anime_multiverse/follower_look/beast/" + card + ".look.gz"))) { return FollowerLookData.read(in); }
    }
    private void pose(FollowerLookData d, BeastMotion m, float partial) {
        Arrays.fill(pose.cast, 0f);
        Arrays.fill(pose.shift, 0f);
        if (m != null) m.apply(pose, partial, 1f);
        pose.set(d, head, 0f, 0f, false);
    }
    /** Where the point (x, y, z) of a group is now, in pixels: x, y up from the ground, z forward. */
    private float[] at(FollowerLookData d, String group, float x, float y, float z) {
        int o = d.find(group) * 12;
        float px = x / 16f, py = (24f - y) / 16f, pz = -z / 16f;
        float[] m = pose.m;
        return new float[]{16f * (m[o] * px + m[o + 1] * py + m[o + 2] * pz + m[o + 3]), 24f - 16f * (m[o + 4] * px + m[o + 5] * py + m[o + 6] * pz + m[o + 7]), -16f * (m[o + 8] * px + m[o + 9] * py + m[o + 10] * pz + m[o + 11])};
    }
    /** The sole under the ankle of a foot. */
    private float[] sole(FollowerLookData d, String foot) {
        float[] p = d.groups[d.find(foot)].pivot;
        return at(d, foot, p[0] * 16f, 0f, -p[2] * 16f);
    }

    @Test
    void aFootThatStandsStaysOnItsPlaceOfTheGround() throws IOException {
        for (String card : new String[]{"fenrir", "primordial_dragon"}) for (float speed : new float[]{0.08f, 0.12f, 0.27f}) {
            FollowerLookData d = look(card);
            BeastMotion m = new BeastMotion(d, 1);
            for (int i = 0; i < 80; i++) m.tick(speed, 0f, 0f, true, false, true);
            float[] before = new float[4];
            boolean[] stood = new boolean[4];
            int stands = 0, moves = 0;
            float slip = 0f, deep = 0f, high = 0f;
            for (int i = 0; i < 120; i++) {
                m.tick(speed, 0f, 0f, true, false, true);
                pose(d, m, 0f);
                for (int f = 0; f < 4; f++) {
                    float[] p = sole(d, FEET[f]);
                    boolean stand = p[1] < 0.12f;
                    deep = Math.min(deep, p[1]);
                    high = Math.max(high, p[1]);
                    if (stand && stood[f]) { stands++; slip = Math.max(slip, Math.abs(p[2] - before[f] + speed * 16f)); }
                    if (!stand) moves++;
                    before[f] = p[2];
                    stood[f] = stand;
                }
            }
            String what = card + " at " + speed + ": slips " + slip + ", sinks " + deep + ", lifts " + high + ", stands " + stands + ", in the air " + moves;
            assertTrue(stands > 40 && moves > 100, what);
            assertTrue(slip < 0.9f, what);
            assertTrue(deep > -1.2f, what);
            assertTrue(high > 2.5f, what);
        }
    }

    @Test
    void itTurnsAndLooksToTheSideItGoesTo() throws IOException {
        for (String card : new String[]{"fenrir", "primordial_dragon"}) {
            FollowerLookData d = look(card);
            float right = Math.signum(d.groups[d.find("leg_fr")].pivot[0]);
            head[FollowerFxData.HEAD * 3 + 1] = 0.8f;                                       // the player model's head turned to its right
            pose(d, null, 0f);
            assertTrue(at(d, "head", 0f, 32f, 26f)[0] * right > 3f, card + " looks away from what it looks at");
            head = new float[18];
            BeastMotion m = new BeastMotion(d, 1);
            for (int i = 0; i < 40; i++) m.tick(0.1f, 0f, 0.12f, true, false, true);
            pose(d, m, 0f);
            assertTrue(at(d, "head", 0f, 32f, 26f)[0] * right > 1f, card + " turns its head out of the curve");
        }
    }

    @Test
    void nothingJumpsAndTheFeetHoldWhateverItDoes() throws IOException {
        for (String card : new String[]{"fenrir", "primordial_dragon"}) {
            FollowerLookData d = look(card);
            BeastMotion m = new BeastMotion(d, 5);
            float[] last = null, now = new float[d.groups() * 12];
            for (int i = 0; i < 1900; i++) {
                boolean runs = i > 1100 && i < 1160, walks = i > 1040 && i < 1260 && !runs, air = i > 1300 && i < 1330, swims = i > 1360 && i < 1410, fights = i > 1450 && i < 1600;
                if (fights && i % 20 == 0) m.strike();
                if (i == 1630) m.flinch();
                m.tick(runs ? 0.27f : walks ? 0.1f : 0f, air ? 0.4f - (i - 1300) * 0.027f : 0f, i > 1200 && i < 1250 ? 0.1f : 0f, !air && !swims, swims, !fights);
                for (int k = 0; k < 2; k++) {
                    pose(d, m, k * 0.5f);
                    System.arraycopy(pose.m, 0, now, 0, now.length);
                    for (float x : now) assertTrue(Float.isFinite(x), card + " tick " + i);
                    if (last != null) for (int j = 0; j < now.length; j++) if (j % 4 != 3) assertTrue(Math.abs(now[j] - last[j]) < (d.name(j / 12).startsWith("leg") ? 0.75f : d.name(j / 12).matches("(wing|hand|tail).*") ? 0.8f : 0.45f), card + ": " + d.name(j / 12) + " jumps at tick " + i + " by " + (now[j] - last[j]));
                    last = now.clone();
                }
                if (i < 1040) for (String f : FEET) { float y = sole(d, f)[1]; assertTrue(y > -1.6f && y < 11f, card + ": " + f + " at " + y + " in tick " + i); }
            }
        }
    }

    /** Every move of the two moves the whole body, without a jump, with the feet that stand on the ground, and is over when its magic is. */
    @Test
    void everyMoveIsActedByTheWholeBody() throws IOException {
        java.util.Set<String> files = new java.util.TreeSet<>();
        Path fx = Path.of("src/main/resources/assets/anime_multiverse/follower_fx");
        try (var all = Files.list(fx)) { all.map(f -> f.getFileName().toString().replace(".fx.gz", "")).filter(n -> n.matches("(gleipnir|primordial)_.*") && !n.endsWith("_idle")).forEach(files::add); }
        assertEquals(files, new java.util.TreeSet<>(BeastActs.moves()));
        for (String move : files) {
            FollowerLookData d = look(move.startsWith("gleipnir") ? "fenrir" : "primordial_dragon");
            FollowerFxData file;
            try (var in = Files.newInputStream(fx.resolve(move + ".fx.gz"))) { file = FollowerFxData.read(in); }
            for (float[] act : BeastActs.of(move)) assertTrue(act[1] >= 0 && act[1] < act[2] && act[2] <= file.ticks, move + " acts past its end");
            BeastMotion m = new BeastMotion(d, 3);
            pose(d, m, 0f);
            float[] rest = pose.m.clone(), last = null, now = new float[d.groups() * 12];
            float most = 0f;
            for (int i = 0; i <= file.ticks * 2; i++) {
                float t = i / 2f, free = 1f - Math.max(0f, Math.min(1f, Math.min(t, file.ticks - t) / 3f));
                if (i % 2 == 0) m.tick(0f, 0f, 0f, true, false, false);
                m.cast(move, t, file.lift(t));
                Arrays.fill(pose.cast, 0f);
                Arrays.fill(pose.shift, 0f);
                m.apply(pose, t % 1f, free);
                pose.set(d, head, 0f, 0f, false);
                System.arraycopy(pose.m, 0, now, 0, now.length);
                for (int j = 0; j < now.length; j++) {
                    assertTrue(Float.isFinite(now[j]), move);
                    if (j % 4 == 3) continue;
                    most = Math.max(most, Math.abs(now[j] - rest[j]));
                    float may = d.name(j / 12).matches("(leg|wing|hand|tail).*") ? 1.1f : 0.65f;
                    if (last != null) assertTrue(Math.abs(now[j] - last[j]) < may, move + ": " + d.name(j / 12) + " jumps at tick " + t + " by " + (now[j] - last[j]));
                }
                if (file.lift(t) <= 0f) for (String f : FEET) { float y = sole(d, f)[1] + 16f * file.lift(t); assertTrue(y > -2.5f, move + ": " + f + " is " + y + " under the ground at tick " + t); }
                last = now.clone();
            }
            assertTrue(most > 0.35f, move + " hardly moves: " + most);
        }
    }

    @Test
    void itDoesDifferentThingsWhileItStands() throws IOException {
        for (String card : new String[]{"fenrir", "primordial_dragon"}) {
            FollowerLookData d = look(card);
            java.util.Set<Integer> seen = new java.util.HashSet<>();
            for (int seed = 0; seed < 24; seed++) {
                BeastMotion m = new BeastMotion(d, seed * 7919);
                for (int i = 0; i < 230; i++) { m.tick(0f, 0f, 0f, true, false, true); seen.add(m.doing()); }
            }
            assertTrue(seen.size() >= 6, card + " " + seen);
        }
        assertEquals(9, BeastMotion.LASTS.length);
    }
}
