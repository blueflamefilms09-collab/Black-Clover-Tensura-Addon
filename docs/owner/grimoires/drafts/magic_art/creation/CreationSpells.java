package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Creation Magic: things made out of mana from nothing. Every one is first drawn as a glowing plan, then filled from the foot up into a solid blocky thing, and unmade back into cubes of mana. */
final class CreationSpells extends MagicArt {
    private static final String[] PAGES = {"created_blade", "created_wall", "arsenal", "painted_menagerie", "created_crystal_armor", "wind_hawk", "climbing_coelacanth", "created_spear",
            "created_shield", "created_arrows", "created_chains", "created_hammer", "created_steed", "created_cage", "created_repairs", "created_colossus"};
    private static final int KIT = NAMES.length - 1;
    private static final int LINE = 0xFF22E6CC, BRIGHT = 0xFFC8FFF4, DEEP = 0xFF0A5668, GOLD = 0xFFF2BC38, IVORY = 0xFFF4EEDC, TAN = 0xFF9C8E6C, HEAL = 0xFF5CF08A;

    private static final Made BLADE = fig("blade"), SPEAR = fig("spear"), AXE = fig("axe"), HAMMER = fig("hammer"), BOW = fig("bow"), SHIELD = fig("shield"), ARROW = fig("arrow"), STEED = fig("steed"),
            HAWK = fig("hawk"), FISH = fig("coelacanth"), WALL = fig("wall"), BAR = fig("bar"), LOCK = fig("lock"), ANVIL = fig("anvil"), BENCH = fig("bench"), FURNACE = fig("furnace"), MALLET = fig("mallet"),
            COLOSSUS = fig("colossus"), CANVAS = fig("canvas"), WOLF = fig("wolf"), CUIRASS = fig("cuirass"), PAULDRON = fig("pauldron"), GREAVE = fig("greave");
    private static Made fig(String n) { return new Made("creation_" + n); }

    @Override String[] pages() { return PAGES; }

    // ------------------------------------------------------------------ a thing that can be made
    /** A blocky model that knows its own plan: its faces can be cut at any height (the part not yet made), and its edges drawn as lines. Joints as in PaintFigure. */
    private static final class Made {
        private static final float[] RX = new float[16], RY = new float[16], RZ = new float[16], M = new float[16 * 12], L = new float[12], O = new float[3];
        private static final float[] P = new float[40], Q = new float[20], CUT = new float[12], SEAM = new float[64 * 3];
        private static final int[] C = {-1, -1, -1, -1};
        static void tone(int argb) { C[0] = C[1] = C[2] = C[3] = argb; }
        private static int seams;
        private float[] at, pivot, edges; private int[] joint, parent; private int faces, joints, lines;
        float low = 1e9f, high = -1e9f;

        Made(String name) {
            List<float[]> f = new ArrayList<>(), b = new ArrayList<>(), e = new ArrayList<>();
            try (InputStream in = CreationSpells.class.getResourceAsStream("/assets/anime_multiverse/paint_figures/" + name + ".txt")) {
                for (String row : new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8)).lines().toList()) {
                    String[] s = row.split(" "); boolean bone = s[0].equals("b"); int skip = bone ? 2 : 1; float[] v = new float[s.length - skip];
                    for (int i = 0; i < v.length; i++) v[i] = Float.parseFloat(s[i + skip]);
                    (bone ? b : f).add(v);
                }
            } catch (Exception x) { org.slf4j.LoggerFactory.getLogger(CreationSpells.class).warn("created figure {} could not be read", name, x); f.clear(); }
            faces = f.size(); joints = Math.min(16, b.size()); at = new float[faces * 20]; joint = new int[faces]; parent = new int[joints]; pivot = new float[joints * 3];
            HashSet<String> seen = new HashSet<>();
            for (int i = 0; i < faces; i++) {
                joint[i] = (int) f.get(i)[0]; System.arraycopy(f.get(i), 1, at, i * 20, 20);
                for (int k = 0; k < 4; k++) { float y = at[i * 20 + k * 5 + 1]; low = Math.min(low, y); high = Math.max(high, y); }
                for (int k = 0; k < 4; k++) {
                    int p = i * 20 + k * 5, q = i * 20 + (k + 1) % 4 * 5;
                    String one = Math.round(at[p] * 4) + "," + Math.round(at[p + 1] * 4) + "," + Math.round(at[p + 2] * 4), two = Math.round(at[q] * 4) + "," + Math.round(at[q + 1] * 4) + "," + Math.round(at[q + 2] * 4);
                    if (seen.add(joint[i] + ":" + (one.compareTo(two) < 0 ? one + ";" + two : two + ";" + one))) e.add(new float[]{joint[i], at[p], at[p + 1], at[p + 2], at[q], at[q + 1], at[q + 2]});
                }
            }
            lines = e.size(); edges = new float[lines * 7];
            for (int i = 0; i < lines; i++) System.arraycopy(e.get(i), 0, edges, i * 7, 7);
            for (int i = 0; i < joints; i++) { parent[i] = (int) b.get(i)[0]; System.arraycopy(b.get(i), 1, pivot, i * 3, 3); }
        }

        static void rest() { for (int i = 0; i < 16; i++) RX[i] = RY[i] = RZ[i] = 0; }
        static void bend(int j, float x, float y, float z) { RX[j] = x; RY[j] = y; RZ[j] = z; }

        private float X, Y, Z, S, cr, sr, ct, st, cy, sy;
        private void pose(float x, float y, float z, float s, float yaw, float tip, float roll) {
            X = x; Y = y; Z = z; S = s; cr = cos(roll); sr = sin(roll); ct = cos(tip); st = sin(tip); cy = cos(yaw); sy = sin(yaw);
            for (int j = 0; j < joints; j++) {
                int o = j * 12, p = j * 3; float a = cos(RX[j]), b = sin(RX[j]), c = cos(RY[j]), d = sin(RY[j]), e = cos(RZ[j]), f = sin(RZ[j]);
                L[0] = e * c; L[1] = e * d * b - f * a; L[2] = e * d * a + f * b; L[4] = f * c; L[5] = f * d * b + e * a; L[6] = f * d * a - e * b; L[8] = -d; L[9] = c * b; L[10] = c * a;
                for (int r = 0; r < 12; r += 4) L[r + 3] = pivot[p + r / 4] - L[r] * pivot[p] - L[r + 1] * pivot[p + 1] - L[r + 2] * pivot[p + 2];
                if (parent[j] < 0) { System.arraycopy(L, 0, M, o, 12); continue; }
                int q = parent[j] * 12;
                for (int r = 0; r < 12; r += 4) for (int k = 0; k < 4; k++) M[o + r + k] = M[q + r] * L[k] + M[q + r + 1] * L[4 + k] + M[q + r + 2] * L[8 + k] + (k == 3 ? M[q + r + 3] : 0);
            }
        }
        /** A point of joint j (model units) to the world, into O. */
        private void to(int j, float a, float b, float c) {
            int o = j * 12;
            float x = (M[o] * a + M[o + 1] * b + M[o + 2] * c + M[o + 3]) * S, y = (M[o + 4] * a + M[o + 5] * b + M[o + 6] * c + M[o + 7]) * S, z = (M[o + 8] * a + M[o + 9] * b + M[o + 10] * c + M[o + 11]) * S;
            float x2 = x * cr - y * sr, y2 = x * sr + y * cr, y3 = y2 * ct - z * st, z3 = y2 * st + z * ct;
            O[0] = X + x2 * cy + z3 * sy; O[1] = Y + y3; O[2] = Z - x2 * sy + z3 * cy;
        }

        /**
         * Foot (the model's own 0) at x y z, {@code size} blocks a pixel, rolled round z, tipped round x, turned by yaw (front +z). {@code fill} 0..1: made up to there, from the foot up.
         * {@code plan} 0..1: how much of the plan's lines is drawn over what is not made yet; {@code ink} their strength.
         */
        void draw(MagicMesh m, float x, float y, float z, float size, float yaw, float tip, float roll, float fill, float plan, float ink) {
            if (size < .001f) return;
            pose(x, y, z, size, yaw, tip, roll);
            float tall = high - low, cut = fill >= 1 ? high + 1 : low + tall * fill; seams = 0;
            if (fill > 0) for (int i = 0; i < faces; i++) {
                int o = i * 20, n = 0, cross = 0;
                for (int k = 0; k < 4; k++) {
                    int a = o + k * 5, b = o + (k + 1) % 4 * 5; boolean in = at[a + 1] <= cut, next = at[b + 1] <= cut;
                    if (in) { System.arraycopy(at, a, P, n * 5, 5); n++; }
                    if (in != next) {
                        float f = (cut - at[a + 1]) / (at[b + 1] - at[a + 1]);
                        for (int c = 0; c < 5; c++) P[n * 5 + c] = at[a + c] + (at[b + c] - at[a + c]) * f;
                        if (cross < 2) { CUT[cross * 3] = P[n * 5]; CUT[cross * 3 + 1] = P[n * 5 + 1]; CUT[cross * 3 + 2] = P[n * 5 + 2]; cross++; }
                        n++;
                    }
                }
                if (n < 3) continue;
                emit(m, joint[i], 0, 1, 2, n > 3 ? 3 : 2);
                if (n > 4) emit(m, joint[i], 0, 3, 4, 4);
                if (cross == 2 && fill < 1) {                                                  // the edge that is being written
                    to(joint[i], CUT[0], CUT[1], CUT[2]); float ax = O[0], ay = O[1], az = O[2]; to(joint[i], CUT[3], CUT[4], CUT[5]);
                    float w = Math.max(.025f, size * .55f);
                    m.point(ax, ay, az, w, BRIGHT); m.point(O[0], O[1], O[2], w, BRIGHT); m.ribbon(RIBBON, false, 0, .5f);
                    if (seams < 64 && i % 2 == 0) { SEAM[seams * 3] = O[0]; SEAM[seams * 3 + 1] = O[1]; SEAM[seams * 3 + 2] = O[2]; seams++; }
                }
            }
            if (plan > 0 && ink > .04f && fill < 1) {
                float w = Math.max(.016f, size * .34f), reach = low + tall * Math.min(1.25f, plan * 1.25f);
                for (int i = 0; i < lines; i++) {
                    int o = i * 7; float ax = edges[o + 1], ay = edges[o + 2], az = edges[o + 3], bx = edges[o + 4], by = edges[o + 5], bz = edges[o + 6];
                    if (ay > by) { float s = ax; ax = bx; bx = s; s = ay; ay = by; by = s; s = az; az = bz; bz = s; }
                    if (ay > reach || by < cut) continue;
                    if (ay < cut && by > ay) { float f = (cut - ay) / (by - ay); ax += (bx - ax) * f; az += (bz - az) * f; ay = cut; }
                    to((int) edges[o], ax, ay, az); float px = O[0], py = O[1], pz = O[2]; to((int) edges[o], bx, by, bz);
                    m.point(px, py, pz, w, alpha(LINE, ink)); m.point(O[0], O[1], O[2], w, alpha(LINE, ink)); m.ribbon(RIBBON, false, 0, .5f);
                }
            }
            if (fill > 0 && fill < 1) for (int k = 0, n = Math.min(seams, m.some(7, 3)); k < n; k++) {      // cubes of mana coming off the writing edge
                int i = k * seams / n * 3; float up = frac(fill * 3 + k * .37f);
                mote(m, SEAM[i] + (rnd(k, 3) - .5f) * size * 6, SEAM[i + 1] + up * size * 9, SEAM[i + 2] + (rnd(k, 4) - .5f) * size * 6, size * 1.3f * (1 - up) + .012f, fill * 9 + k, 1);
            }
        }
        private void emit(MagicMesh m, int j, int a, int b, int c, int d) {
            vertex(j, a, 0); vertex(j, b, 1); vertex(j, c, 2); vertex(j, d, 3);
            m.face(KIT, false, Q, C);
        }
        private void vertex(int j, int from, int k) { to(j, P[from * 5], P[from * 5 + 1], P[from * 5 + 2]); Q[k * 5] = O[0]; Q[k * 5 + 1] = O[1]; Q[k * 5 + 2] = O[2]; Q[k * 5 + 3] = P[from * 5 + 3]; Q[k * 5 + 4] = P[from * 5 + 4]; }
        /** Where a point of joint j stands, after a draw: 0 x, 1 y, 2 z. */
        float where(int j, float a, float b, float c, int axis) { to(j, a, b, c); return O[axis]; }
    }

    // ------------------------------------------------------------------ parts of them all
    /** How much of a thing is made: nothing before a, whole from b to c, unmade again at d. */
    private static float made(float t, float a, float b, float c, float d) { return t < b ? clamp((t - a) / (b - a)) : t < c ? 1 : 1 - clamp((t - c) / (d - c)); }
    /** The plan's lines: written from t0 on over {@code over} ticks, faded out at the end of the drawing. */
    private static float plan(float t, float t0, float over) { return clamp((t - t0 + 1) / over); }
    private static float ink(float t, float dur) { return clamp((dur - t) / 4); }
    private static void make(MagicMesh m, Made f, float x, float y, float z, float s, float yaw, float tip, float roll, float t, float t0, float t1, float t2, float t3) {
        if (t < t0 - 1 || t > t3) return;
        f.draw(m, x, y, z, s, yaw, tip, roll, made(t, t0 + (t1 - t0) * .25f, t1, t2, t3), plan(t, t0, Math.max(1, (t1 - t0) * .5f)), clamp((t3 - t) / 3));
    }
    /** A cube of mana. */
    private static void mote(MagicMesh m, float x, float y, float z, float s, float turn, float left) {
        float c = cos(turn) * s, n = sin(turn) * s;
        box(m, x, y, z, c, 0, n, 0, s, 0, -n, 0, c, DEEP, BRIGHT, left);
    }
    /** Cubes of mana blown out of a point that rise and shrink; {@code e} 0..1. */
    private static void motes(MagicMesh m, float x, float y, float z, float reach, float up, float e, int many, int salt, float s) {
        if (e <= 0 || e >= 1) return;
        for (int i = 0, n = m.some(many, many / 3); i < n; i++) {
            float a = i * 2.39996f + salt, d = reach * (.3f + .7f * rnd(i, salt)) * ease(e);
            mote(m, x + cos(a) * d, y + up * rnd(i, salt + 1) * e, z + sin(a) * d, s * (.6f + rnd(i, salt + 2)) * (1 - e * e), a + e * 5, 1);
        }
    }
    /** A drafted line from one point to another: deep under, bright over; {@code drawn} of it so far. */
    private static void draft(MagicMesh m, float x0, float y0, float z0, float x1, float y1, float z1, float wide, float drawn, float left) {
        if (drawn <= 0 || left < .04f) return;
        float k = clamp(drawn), ax = x0 + (x1 - x0) * k, ay = y0 + (y1 - y0) * k, az = z0 + (z1 - z0) * k;
        m.point(x0, y0, z0, wide, alpha(DEEP, left)); m.point(ax, ay, az, wide, alpha(DEEP, left)); m.ribbon(RIBBON, false, 0, .5f);
        m.point(x0, y0, z0, wide * .55f, alpha(LINE, left)); m.point(ax, ay, az, wide * .55f, alpha(LINE, left)); m.ribbon(RIBBON, false, 0, .5f);
        if (drawn < 1) m.sprite(SPARK, true, ax, ay, az, wide * 4, drawn * 6, BRIGHT);
    }
    /** The drafting square under a thing: its frame, the lines of its grid, a cube at each corner. */
    private static void grid(MagicMesh m, float x, float y, float z, float half, float turn, int cells, float drawn, float left) {
        if (left < .04f || drawn <= 0) return;
        float c = cos(turn) * half, s = sin(turn) * half, w = .03f + half * .014f;
        for (int i = 0; i <= cells; i++) {
            float f = -1 + 2f * i / cells, wide = i == 0 || i == cells ? w * 1.7f : w * .55f;
            draft(m, x + c * f + s, y, z + s * f - c, x + c * f - s, y, z + s * f + c, wide, drawn * 1.6f - f * .25f - .25f, left);
            draft(m, x - c - s * f, y, z - s + c * f, x + c - s * f, y, z + s + c * f, wide, drawn * 1.6f - f * .25f - .25f, left);
        }
        for (int i = 0; i < 4; i++) { float u = i < 2 ? 1.1f : -1.1f, v = i % 2 == 0 ? 1.1f : -1.1f; mote(m, x + c * u - s * v, y + .09f, z + s * u + c * v, (.04f + half * .025f) * clamp(drawn * 2) * left, turn, 1); }
    }
    /** The frame that locks round a thing the moment it is whole. */
    private static void done(MagicMesh m, float x, float y, float z, float r, float k) {
        if (k <= 0 || k >= 1) return;
        float q = r * (1.45f - .45f * ease(k)), a = 1 - k * k, fx = m.eye(0) - x, fz = m.eye(2) - z, h = Math.max(.01f, len(fx, 0, fz)), rx = fz / h, rz = -fx / h;
        for (int i = 0; i < 4; i++) {
            float u = i < 2 ? 1 : -1, v = i % 2 == 0 ? 1 : -1, cx = x + rx * q * u, cy = y + q * v, cz = z + rz * q * u;
            m.point(cx - rx * q * .45f * u, cy, cz - rz * q * .45f * u, r * .055f, alpha(BRIGHT, a)); m.point(cx, cy, cz, r * .055f, alpha(LINE, a)); m.point(cx, cy - q * .45f * v, cz, r * .055f, alpha(LINE, a)); m.ribbon(RIBBON, false, 0, .5f);
        }
        m.sprite(SPARK, true, x, y, z, r * 1.1f * (1 - k), k * 3, alpha(BRIGHT, a));
    }
    /** A ribbon trail along x behind a flying thing, waving. */
    private static void wake(MagicMesh m, float from, float to, float y, float z, float wave, float phase, float wide, int colour, float left) {
        if (left < .04f || to - from < .1f) return;
        for (int i = 0; i <= 14; i++) { float f = i / 14f; m.point(mix(from, to, f), y + sin(f * 5 + phase) * wave * (1 - f), z + cos(f * 4 + phase) * wave * (1 - f), wide * f + .01f, alpha(colour, left * f)); }
        m.ribbon(STREAK, false, 1, -phase * .2f);
    }

    /** A ruled polygon standing across the line (facing x): the plan of a mould, or the seal of a lock. */
    private static void seal(MagicMesh m, float x, float y, float z, float r, int n, float turn, float wide, float drawn, float left) {
        for (int i = 0; i < n; i++) {
            float a = turn + i * PI * 2 / n, b = turn + (i + 1) * PI * 2 / n;
            draft(m, x, y + sin(a) * r, z + cos(a) * r, x, y + sin(b) * r, z + cos(b) * r, wide, drawn * n - i, left);
            mote(m, x, y + sin(a) * r, z + cos(a) * r, wide * 1.6f * clamp(drawn * n - i) * left, turn * 3, 1);
        }
    }

    // ------------------------------------------------------------------ casts
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        switch (spell) {
            case 0 -> blade(m, t, dur, len);
            case 1 -> wall(m, t, dur, len);
            case 5 -> hawks(m, t, dur, len);
            case 6 -> coelacanth(m, t, dur, len);
            case 7 -> spear(m, t, dur, len);
            case 9 -> arrows(m, t, dur, len);
            case 10 -> chains(m, t, dur, len);
            case 12 -> steed(m, t, dur, len);
            default -> { return false; }
        }
        return true;
    }

    /** Creation: Blade. A sword is written at the shoulder and swung; the cut it throws is a great crescent built of cubes. */
    private void blade(MagicMesh m, float t, float dur, float len) {
        float left = ink(t, dur), swing = ease((t - 4) / 4f);
        make(m, BLADE, 1.3f + swing * .8f, -1.0f - swing * .1f, 1.8f, .08f, PI / 2, .25f + .35f * swing, .45f - swing * 1.25f, t, 0, 4, 13, 21);
        done(m, 1.4f, .3f, 1.7f, 1.2f, (t - 4) / 5);
        float x = Math.min(len, .8f + 2f * t), grow = ease(t / 3f) * left, R = 3.3f * (.55f + .45f * grow);
        float sweep = ease((t - 3) / 4f), gone = clamp((16 - t) / 7f);
        if (sweep > 0 && gone > 0) for (int k = 0; k < 3; k++) {                                // the arc the swing leaves, from over the right shoulder to under the left
            float rad = 2.75f - k * .42f;
            for (int i = 0; i <= 16; i++) { float f = i / 16f * sweep, a = .75f + f * 3.9f; m.point(2.0f + sin(f * PI) * .9f, sin(a) * rad * .8f - .35f, cos(a) * rad, (k == 0 ? .34f : .17f) * sin(PI * clamp(i / 16f * .9f + .05f)) * gone + .004f, alpha(k == 0 ? 0xFF0E8A86 : k == 1 ? BRIGHT : LINE, gone)); }
            m.ribbon(RIBBON, false, 0, .5f);
        }
        int n = m.some(21, 11);
        for (int layer = 0; layer < 3; layer++) {                                              // the crescent, pixel by pixel: bright edge, body, dark back
            for (int i = 0; i < n; i++) {
                float f = -1 + 2f * i / (n - 1), a = f * 1.9f, thick = 1 - f * f * .75f;
                if (layer > 0 && thick < .45f) continue;
                float cx = x - (1 - cos(a)) * R * .9f - layer * .42f, cy = sin(a) * R * .66f - .1f, cz = sin(a) * R * .8f + (1 - cos(a)) * .2f, s = (layer == 0 ? .25f : .33f) * (.45f + .55f * thick) * grow;
                if (layer == 0) box(m, cx, cy, cz, s, 0, 0, 0, s, 0, 0, 0, s, LINE, 0xFFFFFFFF, 1);
                else box(m, cx, cy, cz, s, 0, 0, 0, s, 0, 0, 0, s, layer == 1 ? DEEP : 0xFF062A38, layer == 1 ? LINE : 0xFF0E8490, 1);
            }
        }
        for (int i = 0; i <= 16; i++) { float f = -1 + i / 8f, a = f * 1.95f; m.point(x + .3f - (1 - cos(a)) * R * .9f, sin(a) * R * .66f - .1f, sin(a) * R * .8f + (1 - cos(a)) * .2f, .17f * (1 - f * f) * grow + .01f, alpha(BRIGHT, left)); }
        m.ribbon(RIBBON, true, 0, .5f);
        for (int w = -1; w <= 1; w++) wake(m, Math.max(.8f, x - 8), x - .9f - Math.abs(w), w * R * .5f - .1f, w * R * .62f, .12f, t + w, .3f * grow, w == 0 ? BRIGHT : LINE, left);
        motes(m, x - 1.5f, 0, 0, 2.2f, .8f, frac(t / 9f), 10, 3, .09f * left);
        m.wave(1.6f, 0, .2f, 1, 0, 0, 2.4f, t / 8f, LINE);
    }

    /** Creation: Wall. Its plan is ruled out on the ground and in the air, then it is printed course by course over the blocks. */
    private void wall(MagicMesh m, float t, float dur, float len) {
        float w = Math.max(2, len), s = w / 64f, left = ink(t, dur), end = dur - 12;
        make(m, WALL, w / 2, 0, 0, s, 0, 0, 0, t, 0, 14, end, dur);
        for (int side = -1; side <= 1; side += 2) {                                             // the ruled plan round it
            float z = side * 1.05f, l = left * clamp((end - t) / 8 + .2f);
            draft(m, -.7f, .04f, z, w + .7f, .04f, z, .06f, t / 4, l);
            draft(m, -.5f, 0, z, -.5f, 66 * s, z, .045f, (t - 2) / 5, l * clamp((16 - t) / 5));
            draft(m, w + .5f, 0, z, w + .5f, 66 * s, z, .045f, (t - 2) / 5, l * clamp((16 - t) / 5));
            draft(m, -.5f, 66 * s, z, w + .5f, 66 * s, z, .045f, (t - 5) / 5, l * clamp((16 - t) / 5));
        }
        for (int i = 0; i < 4; i++) { float x = (i + .5f) * w / 4; motes(m, x, 0, i % 2 == 0 ? .9f : -.9f, .8f, 2.6f, (t - 1 - i) / 14f, 6, i, .1f); motes(m, x, 3.2f, 0, 1, 1.6f, (t - end - i) / 9f, 7, i + 9, .12f); }
        done(m, w / 2, 1.6f, 0, 2.4f, (t - 14) / 7);
        m.wave(w / 2, .05f, 0, 0, 1, 0, w * .9f, (t - 13) / 9f, LINE);
    }

    /** Creation: Wind Hawk. Two hawks of wind are written at the shoulders, climb, and stoop on the foe. */
    private void hawks(MagicMesh m, float t, float dur, float len) {
        float left = ink(t, dur), go = Math.max(0, t - 3), k = clamp((1.2f + go * 1.8f) / Math.max(2, len));
        for (int side = -1; side <= 1; side += 2) {
            float x = mix(1.1f, len, k), lift = sin(PI * Math.min(1, k * 1.15f)) * 2.1f, y = .35f + side * .25f + lift * (1 + side * .12f) - .35f * k, z = side * (2.6f * (1 - k * k) + 1.1f + .9f * sin(PI * k));
            float k2 = clamp(k + .06f), dy = (sin(PI * Math.min(1, k2 * 1.15f)) - sin(PI * Math.min(1, k * 1.15f))) * 2.1f, tip = -(float) Math.atan2(dy, Math.max(.2f, (k2 - k) * len));
            float flap = sin(t * 1.25f + side) * .55f;
            Made.rest(); Made.bend(1, 0, 0, flap); Made.bend(2, 0, 0, flap * .8f); Made.bend(3, 0, 0, -flap); Made.bend(4, 0, 0, -flap * .8f);
            float f = made(t, 0, 4, dur - 4, dur);
            HAWK.draw(m, x, y, z, .11f * (.75f + .25f * left), PI / 2 - side * .12f, tip, side * .12f, f, plan(t, 0, 2), left);
            for (int w = -1; w <= 1; w += 2) {                                                  // the wind it is made of streams off its wing tips and tail
                for (int i = 0; i <= 16; i++) {
                    float q = i / 16f, back = Math.max(.6f, x - 11), X = mix(back, x - .6f, q), a = (X * 1.7f - t * 1.4f) * w;
                    m.point(X, y - (1 - q) * (y - .3f) * .45f + sin(a) * .28f * (1 - q * .5f), z + w * (.5f + .9f * q) + cos(a) * .2f, .17f * q + .01f, alpha(w < 0 ? 0xFF7CF0C8 : 0xFFEFFFF8, q * left * f));
                }
                m.ribbon(STREAK, false, 1, -t * .3f);
            }
            if (t > 3) m.wave(Math.max(1.1f, x - 1.4f), y, z, 1, 0, 0, 1.1f, frac(t / 6f + side * .25f), alpha(0xFFB8FFE4, left));
        }
        m.wave(1.3f, .1f, 0, 1, 0, 0, 2.3f, t / 8f, BRIGHT);
    }

    /** Creation: Climbing Coelacanth. A great coelacanth of mana swims up out of the ground along the line, carrying the water of its own mana with it. */
    private void coelacanth(MagicMesh m, float t, float dur, float len) {
        float left = ink(t, dur), k = ease(t / Math.max(1, dur - 5) * .8f), x = mix(2.2f, len, k), y = -.9f + 3.6f * smooth(k), z = 2.6f * (1 - smooth(k)) + .5f * sin(k * 7);
        float beat = sin(t * 1.05f), s = .115f * (.8f + .2f * left);
        for (int i = 0; i < 3; i++) {                                                          // the water of mana it breaks through, ring on ring
            float e = (t - 1 - i * 3) / 13f;
            if (e <= 0 || e >= 1) continue;
            m.wave(2.2f + i * 2.6f, -.2f + i * .4f, 0, 1, 0, 0, 3.4f, .35f + .65f * e, alpha(i == 1 ? 0xFF1A74C8 : 0xFF46D8F0, 1 - e * e));
            motes(m, 2.2f + i * 2.6f, -.8f, 0, 2.6f, 2.8f, e, 8, i + 20, .13f);
        }
        Made.rest(); Made.bend(1, 0, .3f * beat, 0); Made.bend(2, 0, .45f * sin(t * 1.05f - 1.1f), 0); Made.bend(3, 0, 0, .35f * beat); Made.bend(4, 0, 0, -.35f * beat);
        FISH.draw(m, x, y, z, s, PI / 2 - .55f + .12f * beat, -.42f * (1 - k * .6f), .1f * beat, made(t, -1, 4, dur - 6, dur), plan(t, 0, 2), left);
        for (int w = 0; w < 3; w++) {                                                          // the current it climbs
            for (int i = 0; i <= 20; i++) {
                float q = i / 20f, qk = clamp(k - (1 - q) * .75f), X = mix(1.7f, len, qk) - 1.8f, Y = -.9f + 3.6f * smooth(qk) + (w - 1) * 1.0f, Z = 2.6f * (1 - smooth(qk)) + .5f * sin(qk * 7) + sin(q * 9 - t * .9f + w * 2) * .85f;
                m.point(X, Y + sin(q * 7 - t + w) * .3f, Z, (w == 1 ? .42f : .2f) * q + .01f, alpha(w == 1 ? 0xFF1A74C8 : w == 0 ? 0xFF46D8F0 : BRIGHT, q * left));
            }
            m.ribbon(RIBBON, false, 0, .5f);
        }
        for (int i = 0; i < 4; i++) {                                                          // rings of mana rising where it passed: what it hits is lifted
            float at = (i + .6f) / 4.4f, born = at * (dur - 6) * .7f, e = (t - born) / 10f;
            if (e <= 0 || e >= 1) continue;
            float X = mix(1.7f, len, at);
            m.wave(X, -1.2f + e * 2.6f, 0, 0, 1, 0, 1.5f, .35f + .65f * e, alpha(0xFF46D8F0, 1 - e));
            motes(m, X, -1.1f, 0, 1.2f, 3.4f, e, 7, i * 3, .11f);
        }
        m.wave(1.4f, -.6f, .9f, 1, .3f, 0, 2f, t / 8f, BRIGHT);
    }

    /** Creation: Spear. A very long spear is written beside the caster, then driven down the whole line. */
    private void spear(MagicMesh m, float t, float dur, float len) {
        float left = ink(t, dur), s = .13f, long_ = 60 * s, push = ease((t - 4) / 5f), back = -.6f * smooth(t / 4) * (1 - push);
        float x = mix(.3f, Math.max(.3f, len - long_), push) + back, z = mix(2.0f, 1.35f, push), y = .15f;
        m.wave(1.4f, y, z * .5f, 1, 0, 0, 2.8f, t / 9f, BRIGHT);
        for (int w = 0; w < 2; w++) {                                                        // the drill of mana round the line
            for (int i = 0; i <= 40; i++) { float q = i / 40f, X = mix(.8f, Math.max(1, x + long_ - 1), q), a = X * 1.15f - t * 1.6f + w * PI; float wide = 2.4f - 1.3f * q; m.point(X, y + sin(a) * wide, z + cos(a) * wide, .3f + .14f * q, alpha(w == 0 ? LINE : GOLD, clamp((t - 3) / 2f) * clamp((dur - t) / 6f) * (.5f + .5f * q))); }
            m.ribbon(RIBBON, false, 0, .5f);
        }
        SPEAR.draw(m, x, y, z, s, PI / 2, PI / 2, 0, made(t, -1, 4, dur - 6, dur), plan(t, 0, 2), left);
        float point = x + long_;
        done(m, x + long_ * .5f, y, z, 1.1f, t / 5f);
        if (t > 4) {
            for (int w = 0; w < 4; w++) {                                                       // the lines of the thrust, spread round the shaft
                float a = w * PI / 2 + .6f, r = .65f + .3f * (w % 2);
                wake(m, Math.max(.4f, point - 9), point - .4f, y + sin(a) * r, z + cos(a) * r, 0, t, .13f, w % 2 == 0 ? BRIGHT : LINE, left * clamp((dur - 5 - t) / 5));
            }
            m.point(Math.max(.3f, point - 11), y, z, .02f, alpha(LINE, 0)); m.point(point - long_ * .7f, y, z, .34f, alpha(LINE, left * .9f)); m.point(point - .5f, y, z, .1f, alpha(BRIGHT, left)); m.ribbon(FLAME, false, 1.5f, -t * .4f);
            for (int i = 1; i <= 5; i++) { float at = len * i / 5.6f, e = (t - 4 - 5f * i / 6) / 8f; if (e > 0 && e < 1 && at > 1) { m.wave(at, y, z, 1, 0, 0, 2.3f, e, alpha(i % 2 == 0 ? GOLD : LINE, 1 - e)); motes(m, at, y, z, 1.1f, .7f, e, 6, i, .09f); } }
            float e = (t - 8) / 10f;
            if (e > 0 && e < 1) { for (int k = 0; k < 2; k++) seal(m, len - .2f - .5f * k, y, z, (1.3f + 1.1f * ease(e)) * (1 - .3f * k), 4, PI / 4 * k, .17f * (1 - e), 1, 1 - e * e);
                m.sprite(SPARK, true, len, y, z, 2.2f * (1 - e), e * 2, alpha(BRIGHT, 1 - e)); for (int i = 0; i < 6; i++) { float a = i * PI / 3 + .5f, q = 1.8f * ease(e); draft(m, len - .3f, y + sin(a) * q * .4f, z + cos(a) * q * .4f, len + .4f, y + sin(a) * q, z + cos(a) * q, .09f * (1 - e), 1, 1 - e); } }
        }
    }

    /** Creation: Arrow Volley. Four arrows are written in a fan round the caster and curve in on their mark. */
    private void arrows(MagicMesh m, float t, float dur, float len) {
        float left = ink(t, dur);
        for (int i = 0; i < 4; i++) {
            float side = i < 2 ? -1 : 1, high = i % 2 == 0 ? 1.9f : .1f, wide = i % 2 == 0 ? 2.0f : 3.1f;
            float start = 3 + i * .7f, k = clamp((t - start) * 1.8f / Math.max(3, len)), k2 = clamp(k + .04f);
            float x = arrowX(k, len), y = arrowY(k, high), z = arrowZ(k, side * wide), dx = arrowX(k2, len) - x, dy = arrowY(k2, high) - y, dz = arrowZ(k2, side * wide) - z;
            if (k >= .96f) {
                float e = (t - start - len / 1.8f) / 6f, fade = clamp((dur - 2 - t) / 8f);
                motes(m, len, y, z, 1.4f, 1.2f, e, 6, i, .13f);
                if (fade > 0) { for (int j = 0; j <= 14; j++) { float q = j / 14f; m.point(arrowX(q, len), arrowY(q, high), arrowZ(q, side * wide), .28f * fade * (.4f + q), alpha(i % 2 == 0 ? LINE : 0xFF7CF4E0, fade)); } m.ribbon(RIBBON, false, 0, .5f); }
                continue;
            }
            float yaw = (float) Math.atan2(dx, dz), tip = (float) Math.atan2(Math.sqrt(dx * dx + dz * dz), dy), s = .14f, half = 14 * s;
            float ux = dx, uy = dy, uz = dz, l = Math.max(.001f, len(ux, uy, uz)); ux /= l; uy /= l; uz /= l;
            ARROW.draw(m, x - ux * half, y - uy * half, z - uz * half, s, yaw, tip, 0, made(t, i * .7f - 1, i * .7f + 3, 999, 1000), plan(t, i * .7f, 2), left);
            if (k > 0) {
                for (int j = 0; j <= 12; j++) { float q = clamp(k - .55f * (1 - j / 12f)); m.point(arrowX(q, len), arrowY(q, high), arrowZ(q, side * wide), .6f * j / 12f + .01f, alpha(i % 2 == 0 ? LINE : 0xFF7CF4E0, left * j / 12f)); }
                m.ribbon(STREAK, false, 1, -t * .25f);
            } else done(m, x, y, z, .95f, (t - 1.5f - i * .7f) / 4f);
        }
        m.wave(1.1f, .5f, 0, 1, 0, 0, 2.5f, t / 9f, BRIGHT);
    }
    private static float arrowX(float k, float len) { return mix(1.1f, len - .2f, k * k * .35f + k * .65f); }
    private static float arrowY(float k, float high) { return high * (1 - k) + sin(PI * k) * (high * .5f + .25f); }
    private static float arrowZ(float k, float wide) { return wide * (1 - k) + sin(PI * k) * wide * .75f; }

    /** Creation: Chains. Real chains run from the hand and from four made pegs, wind round the one foe and are locked with a made padlock. */
    private void chains(MagicMesh m, float t, float dur, float len) {
        float left = ink(t, dur), out = ease(t / 5f), wrap = ease((t - 4) / 6f), squeeze = 1 + .5f * (1 - ease((t - 8) / 5f));
        int dark = 0xFF135C68, light = 0xFF9CE8DA, shine = 0xFFFFFFFF;
        float run = frac(t / 14f);
        for (int i = 0; i <= 16; i++) { float f = i / 16f * out; X[i] = f * len; Y[i] = -.25f * (1 - f) - sin(PI * f / Math.max(.01f, out)) * .6f * (1.3f - wrap); Z[i] = 1.1f * (1 - f) + sin(f * 9 + t * .4f) * .2f * (1 - wrap); }
        chain(m, 17, 2.4f, 22, dark, light, shine, run, .1f, left);
        for (int c = 0; c < 3; c++) {                                                           // the coils round the body
            float w = clamp(wrap * 1.5f - c * .25f); if (w <= 0) continue;
            float r = .62f * squeeze, y = -.55f + c * .55f;
            for (int i = 0; i <= 14; i++) { float a = PI + i / 14f * PI * 2 * w * (c == 1 ? -1 : 1), tilt = (c - 1) * .22f + .12f; X[i] = len + cos(a) * r; Y[i] = y + sin(a) * r * tilt; Z[i] = sin(a) * r; }
            chain(m, 15, 2.0f, 13, dark, light, shine, frac(run + c * .3f), .15f + .6f * clamp(1 - Math.abs(t - 11) / 3), left);
        }
        for (int i = 0; i < 4; i++) {                                                           // pegs made in the ground, their chains pulled taut
            float a = i * PI / 2 + PI / 4, px = len + cos(a) * 2.6f, pz = sin(a) * 3.7f, pull = ease((t - 3 - i * .6f) / 5f), foot = cos(a) < 0 ? 2.3f : -.9f;
            float peg = .24f * clamp((t - i * .6f) / 3f) * left;
            if (peg > .01f) {                                                                  // a made anchor: a dark block in two gold bands, its eye of mana on top
                box(m, px, foot, pz, peg, 0, 0, 0, peg * 1.5f, 0, 0, 0, peg, 0xFF14202A, 0xFF5A7480, 1);
                for (int b = -1; b <= 1; b += 2) box(m, px, foot + b * peg * .95f, pz, peg * 1.3f, 0, 0, 0, peg * .34f, 0, 0, 0, peg * 1.3f, 0xFF7A5008, GOLD, 1);
                mote(m, px, foot + peg * 2.1f, pz, peg * .55f, t * .1f, 1);
            }
            done(m, px, foot, pz, .85f, (t - i * .6f) / 6f);
            if (pull <= 0) continue;
            for (int j = 0; j <= 8; j++) { float f = j / 8f * pull; X[j] = mix(px, len + cos(a) * .55f, f); Y[j] = mix(foot, .25f - (i % 2) * .5f, f) - sin(PI * f) * .25f * (1 - wrap); Z[j] = mix(pz, sin(a) * .55f, f); }
            chain(m, 9, 1.9f, 8, dark, light, shine, frac(run + i * .21f), .05f, left);
        }
        if (t > 5) {
            LOCK.draw(m, len - .85f, 1.45f - .25f * ease((t - 11) / 2f), 0, .11f * (1 + .25f * clamp(1 - Math.abs(t - 12) / 2)), -PI / 2, 0, .08f * sin(t * .7f), made(t, 5, 11, dur - 5, dur), plan(t, 5, 3), left);
            done(m, len - .9f, 1.3f, 0, 2.0f, (t - 11) / 8f);
        }
        float shut = (t - 9) / 6f;
        if (shut > 0) seal(m, len + .5f, .3f, 0, 2.5f - .4f * ease(shut), 6, .52f + .5f * ease(shut), .09f, shut, left * clamp((dur - 9 - t) / 8f + .001f) );
        float e = (t - 10) / 10f;
        if (e > 0 && e < 1) { m.wave(len, 0, 0, 1, 0, 0, 3f, e, alpha(LINE, 1 - e)); m.wave(len, 0, 0, 0, 1, 0, 2.2f, e, alpha(BRIGHT, 1 - e)); motes(m, len, .2f, 0, 1.6f, 1.4f, e, 14, 5, .09f); }
        motes(m, len, -.4f, 0, 1.8f, 2.6f, (t - dur + 9) / 9f, 18, 8, .17f);
        m.wave(.9f, 0, .5f, 1, 0, 0, 2.2f, t / 8f, LINE);
    }

    /** Creation: Steed. A steed of mana is written under the caster's start and gallops to where the rush ends. */
    private void steed(MagicMesh m, float t, float dur, float len) {
        float left = ink(t, dur), run = smooth((t - 1) / 10f), x = mix(.8f, Math.max(1, len), run), g = t * 1.7f, rear = span(t, 9, 12, 14, 18);
        float s = .094f, y = -1 + .22f * Math.abs(sin(g)) * (1 - rear);
        Made.rest(); Made.bend(1, .22f * sin(g * 2) - .3f * rear, 0, 0);
        float a = .85f * sin(g) * (1 - rear), b = .85f * sin(g + 1.9f) * (1 - rear);
        Made.bend(2, a - 1.0f * rear, 0, 0); Made.bend(3, b - 1.3f * rear, 0, 0); Made.bend(4, -b + .45f * rear, 0, 0); Made.bend(5, -a + .45f * rear, 0, 0); Made.bend(6, .9f - .3f * sin(g), 0, 0);
        STEED.draw(m, x, y + rear * .5f, 0, s, PI / 2, -.45f * rear, 0, made(t, -1, 3, dur - 7, dur), plan(t, 0, 2), left);
        for (int w = -1; w <= 1; w += 2) {                                                      // the rush: two broad streamers from the saddle and speed ruled on the ground
            for (int i = 0; i <= 14; i++) { float q = i / 14f, X = mix(.6f, Math.max(.7f, x - 1.3f), q); m.point(X, .5f + sin(q * 8 - t * 1.3f + w) * .25f * (1 - q), w * (1.0f + 1.0f * (1 - q)), (.16f + .26f * q) * clamp((dur - t) / 9f), alpha(w < 0 ? LINE : BRIGHT, q * left)); }
            m.ribbon(STREAK, false, 1, -t * .3f);
            draft(m, Math.max(0, x - 6), -.96f, w * 1.25f, x + .5f, -.96f, w * 1.25f, .075f, 1, left * clamp((14 - t) / 6f));
        }
        float wing = made(t, -1, 4, dur - 9, dur), flap = sin(t * .8f) * .45f;
        for (int w = -1; w <= 1; w += 2) for (int f = 0; f < 5; f++) {                            // wings: five long blades a side, fanned
            float u = f / 4f, up = 2.7f - 2.1f * u + flap * (1.3f - u), out = (3.4f - .9f * u * u) * wing, back = .5f + 2.2f * u;
            for (int i = 0; i <= 8; i++) { float q = i / 8f; m.point(x - .3f - back * q * q, .1f - .3f * u + up * sin(q * PI * .62f), w * (.45f + out * q), (.34f - .12f * u) * sin(PI * clamp(.12f + q * .86f)) + .01f, alpha(q > .8f ? BRIGHT : f % 2 == 0 ? LINE : 0xFF1AA898, wing * left)); }
            m.ribbon(RIBBON, false, 0, .5f);
        }
        for (int i = 0; i < 7; i++) {                                                           // hoof marks, ruled squares that stay a moment
            float at = .8f + i * Math.max(.5f, len - 1) / 7f; if (at > x) break;
            float fade = left * clamp((x - at) * .8f) * clamp((dur - 3 - t) / 6f), h = .36f, z = i % 2 == 0 ? .62f : -.62f;
            draft(m, at - h, -.97f, z - h, at + h, -.97f, z - h, .05f, 1, fade); draft(m, at + h, -.97f, z - h, at + h, -.97f, z + h, .05f, 1, fade); draft(m, at + h, -.97f, z + h, at - h, -.97f, z + h, .05f, 1, fade); draft(m, at - h, -.97f, z + h, at - h, -.97f, z - h, .05f, 1, fade);
            motes(m, at, -.9f, z, .7f, .9f, frac((t - i) / 11f), 4, i, .09f * left);
        }
        m.wave(.8f, -.2f, 0, 1, 0, 0, 2.3f, t / 7f, BRIGHT);
        for (int i = 1; i < 4; i++) m.wave(mix(.8f, len, i / 4f), .1f, 0, 1, 0, 0, 2.6f, (t - 1 - i * 2.4f) / 8f, alpha(i % 2 == 0 ? BRIGHT : LINE, .9f));
        m.wave(Math.max(1, len), -.96f, 0, 0, 1, 0, 3.2f, (t - 10) / 8f, LINE);
        motes(m, Math.max(1, len), -.6f, 0, 1.8f, 3.4f, (t - dur + 8) / 8f, 20, 6, .16f);
    }

    // ------------------------------------------------------------------ on the ground
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        switch (spell) {
            case 2 -> arsenal(m, t, dur, r);
            case 3 -> menagerie(m, t, dur, r);
            case 4 -> crystalArmour(m, t, dur);
            case 8 -> shield(m, t, dur, r);
            case 11 -> hammer(m, t, dur, r);
            case 13 -> cage(m, t, dur, r);
            case 14 -> repairs(m, t, dur, r);
            case 15 -> colossus(m, t, dur, r);
            default -> { return false; }
        }
        return true;
    }

    /** Creation: Arsenal. Six different weapons, written one after another, ride round the caster and cut. */
    private void arsenal(MagicMesh m, float t, float dur, float r) {
        float ring = Math.max(2, r * .56f), left = ink(t, dur), turn = t * .085f + .5f;
        for (int i = 0; i < 6; i++) {
            float born = i * 2.2f, a = turn + i * PI / 3, x = cos(a) * ring, z = sin(a) * ring, bob = .14f * sin(t * .19f + i * 2), chop = span(frac((t + i * 9) / 34f), .0f, .18f, .2f, .5f) * clamp((t - 18) / 6);
            Made f = i == 0 ? BLADE : i == 1 ? AXE : i == 2 ? SPEAR : i == 3 ? HAMMER : i == 4 ? BOW : SHIELD;
            float s = i == 0 ? .038f : i == 1 ? .042f : i == 2 ? .029f : i == 3 ? .033f : i == 4 ? .042f : .048f;
            Made.rest();
            f.draw(m, x, .12f + bob, z, s, PI / 2 - a, i == 5 ? 0 : .25f + 1.15f * chop, 0, made(t, born, born + 9, dur - 14 + i, dur - 6 + i), plan(t, born, 5), clamp((dur - t) / 5));
            done(m, x, .9f, z, .8f, (t - born - 9) / 6f);
            float live = clamp((t - born - 8) / 6) * left;
            if (live > .04f) {
                for (int j = 0; j <= 10; j++) { float q = j / 10f, b = a - .95f * (1 - q); m.point(cos(b) * ring, .85f + bob + sin(b * 3 + i) * .08f, sin(b) * ring, .2f * q + .01f, alpha(i % 2 == 0 ? LINE : BRIGHT, q * .85f * live)); }
                m.ribbon(STREAK, false, 1, -t * .2f);
            }
            if (t < born + 9) grid(m, x, .04f, z, .7f, a, 2, (t - born) / 6, left);
        }
        draftRing(m, ring + .95f, .04f, 36, t / 10f, left * .9f, turn * -.4f);
    }
    /** A ring ruled with straight strokes, a tick at every other one: the compass of the plan. */
    private static void draftRing(MagicMesh m, float r, float y, int n, float drawn, float left, float turn) {
        n = m.some(n, n / 2);
        for (int i = 0; i < n; i++) {
            float a = turn + i * PI * 2 / n, b = turn + (i + 1) * PI * 2 / n;
            draft(m, cos(a) * r, y, sin(a) * r, cos(b) * r, y, sin(b) * r, .045f, drawn * n - i, left);
            if (i % 3 == 0) draft(m, cos(a) * r, y, sin(a) * r, cos(a) * (r + .35f), y, sin(a) * (r + .35f), .045f, drawn * n - i, left);
        }
    }

    /** Painted Menagerie. Easels are made, a beast is on each canvas, then it comes off it in a splash of paint. */
    private void menagerie(MagicMesh m, float t, float dur, float r) {
        float left = ink(t, dur);
        for (int i = 0; i < 3; i++) {
            float a = i * PI * 2 / 3, x = cos(a) * 3.3f, z = sin(a) * 3.3f, yaw = (float) Math.atan2(-x, -z);
            Made.rest(); CANVAS.draw(m, x, 0, z, .045f, yaw, 0, 0, made(t, -1, 8, dur - 8, dur), plan(t, 0, 4), left);
            float leap = clamp((t - 10 - i) / 11f);
            int paint = i == 0 ? 0xFFE8303C : i == 1 ? 0xFF2F6CE8 : 0xFFF8C423, other = i == 0 ? 0xFFF8C423 : i == 1 ? 0xFF2FB86A : 0xFFE8303C;
            if (leap > 0) {
                float d = mix(3.0f, 1.5f, ease(leap)), bx = cos(a) * d, bz = sin(a) * d, hop = sin(PI * leap) * .9f;
                Made.rest(); float stretch = sin(PI * leap);
                Made.bend(1, -.3f * stretch, 0, 0); Made.bend(2, -1.0f * stretch, 0, 0); Made.bend(3, -1.0f * stretch, 0, 0); Made.bend(4, 1.0f * stretch, 0, 0); Made.bend(5, 1.0f * stretch, 0, 0); Made.bend(6, .4f * sin(t * .8f), 0, 0);
                Made.tone(i == 0 ? 0xFFFF7A70 : i == 1 ? 0xFF70A8FF : 0xFFFFD850);
                WOLF.draw(m, bx, hop, bz, .07f, yaw, -.35f * cos(PI * leap), 0, made(t, 9 + i, 14 + i, dur - 8, dur - 2), 0, 0);
                Made.tone(-1);
                for (int s = 0; s < 2; s++) {                                                   // the wet paint it drags off the canvas
                    for (int j = 0; j <= 10; j++) { float q = j / 10f, e = clamp(leap - .6f * (1 - q)), dd = mix(3.2f, 1.6f, ease(e)); m.point(cos(a) * dd - sin(a) * (s - .5f) * .7f, sin(PI * e) * .9f + .65f + (s - .5f) * .25f, sin(a) * dd + cos(a) * (s - .5f) * .7f, .24f * q + .02f, alpha(s == 0 ? paint : other, left * clamp((1 - leap) * 3))); }
                    m.ribbon(RIBBON, false, 0, .5f);
                }
            }
            float splash = clamp((t - 10 - i) / 5f);
            if (splash > 0) m.sign(PAINT_SPLASH, false, cos(a) * 2.1f, .05f + i * .006f, sin(a) * 2.1f, 0, 1, 0, 1.4f * ease(splash), i * 2, alpha(paint, left));
            float e = (t - 10 - i) / 12f;
            if (e > 0 && e < 1) for (int j = 0, n = m.some(10, 5); j < n; j++) {                  // drops of paint flung off
                float b = j * 2.4f + i, d = 1.6f * ease(e) * (.4f + rnd(j, i)), dx = cos(b) * d, dz = sin(b) * d, up = 2.4f * e * (1.6f - e * 2) * (.5f + rnd(j, i + 4)), q = .1f * (1 - e) + .02f;
                box(m, cos(a) * 2.9f + dx, .9f + up, sin(a) * 2.9f + dz, q, 0, 0, 0, q, 0, 0, 0, q, j % 2 == 0 ? paint : other, 0xFFFFFFFF, 1);
            }
            done(m, x, 1.0f, z, .9f, (t - 7) / 6f);
        }
        draftRing(m, 1.5f, .04f, 18, t / 8f, left, 0);
    }

    /** Creation: Crystal Armor. Plates of crystal are made in the air and close on the body; a crown of crystal points grows from the ground. */
    private void crystalArmour(MagicMesh m, float t, float dur) {
        float left = ink(t, dur), in = ease((t - 3) / 9f), away = 1 - in;
        float fill = made(t, -1, 8, dur - 7, dur), plan = plan(t, 0, 4), s = .064f;
        Made.rest();
        CUIRASS.draw(m, away * 2.0f, .74f, 0, s, PI / 2 + away * 2, 0, 0, fill, plan, left);
        for (int side = -1; side <= 1; side += 2) {                                             // the front faces +x
            PAULDRON.draw(m, 0, 1.3f + away * .25f, side * (.44f + away * 1.8f), s, side > 0 ? -PI / 2 : PI / 2, 0, 0, fill, plan, left);
            GREAVE.draw(m, away * -1.4f, .02f, side * (.14f + away * 1.3f), s * .93f, PI / 2 - side * away * 2, 0, 0, fill, plan, left);
        }
        done(m, 0, .95f, 0, 1.2f, (t - 12) / 9f);
        for (int i = 0, n = 8; i < n; i++) {
            float a = i * PI * 2 / n + .39f, grow = ease((t - 2 - i % 3) / 7f) * made(t, -1, 1, dur - 8, dur), h = (i % 2 == 0 ? 1.25f : .75f) * grow, d = 1.75f;
            if (h < .03f) continue;
            float x = cos(a) * d, z = sin(a) * d;
            crystal(m, x, -.05f, z, cos(a) * h * .45f, h, sin(a) * h * .45f, .19f * (.5f + .5f * grow), a, i % 2 == 0 ? 0xFF1E6CB0 : 0xFF6C48C8, i % 2 == 0 ? 0xFF9CF4FF : 0xFFE0C8FF, 1);
            crystal(m, x + cos(a + 1.4f) * .3f, -.05f, z + sin(a + 1.4f) * .3f, cos(a + .5f) * h * .35f, h * .5f, sin(a + .5f) * h * .35f, .11f * grow, -a, 0xFF1E6CB0, 0xFF9CF4FF, 1);
        }
        draftRing(m, 1.75f, .04f, 8, t / 8f, left, .39f);
        for (int i = 0; i < 6; i++) {                                                           // shards that fly in to it
            float a = i * PI / 3 + t * .12f, d = 2.6f * away + .62f, y = .45f + .2f * i + .2f * sin(t * .2f + i);
            if (t < 16) crystal(m, cos(a) * d, y, sin(a) * d, -cos(a) * .3f * away, .3f, -sin(a) * .3f * away, .08f * clamp((16 - t) / 4), a, 0xFF1E6CB0, 0xFFD8FCFF, 1);
        }
        float e = (t - 12) / 14f;
        if (e > 0 && e < 1) { m.wave(0, .1f, 0, 0, 1, 0, 2.6f, e, alpha(0xFF9CF4FF, 1 - e)); motes(m, 0, .5f, 0, 1.4f, 1.6f, e, 14, 2, .08f); }
        motes(m, 0, .3f, 0, 1.2f, 2f, (t - dur + 10) / 10f, 16, 7, .1f);
    }

    /** Creation: Shield. A great shield is written and then rides round the caster. */
    private void shield(MagicMesh m, float t, float dur, float r) {
        float left = ink(t, dur), ring = Math.max(1.25f, r), a = .5f + Math.max(0, t - 8) * .12f;
        float x = cos(a) * ring, z = sin(a) * ring, y = .07f + .06f * sin(t * .16f);
        Made.rest();
        SHIELD.draw(m, x, y, z, .056f, PI / 2 - a, 0, 0, made(t, 0, 10, dur - 10, dur), plan(t, 0, 5), left);
        done(m, x, y + .65f, z, 1.1f, (t - 10) / 8f);
        float again = frac(t / 40f);
        if (t > 20 && again < .2f) done(m, x, y + .65f, z, .9f, again * 5);
        for (int k = 0; k < 3; k++) {                                                           // the road it keeps, at its foot, its middle and its head
            for (int i = 0; i <= 18; i++) { float q = i / 18f, b = a - .45f - 2.6f * (1 - q); m.point(cos(b) * ring, y + .08f + k * .55f, sin(b) * ring, (k == 1 ? .1f : .055f) * q + .008f, alpha(k == 1 ? GOLD : LINE, q * left * clamp((t - 8) / 6f))); }
            m.ribbon(STREAK, false, 1, -t * .15f);
        }
        for (int i = 0; i < 3; i++) { float b = a - 1 - i * .9f; mote(m, cos(b) * ring, y + .3f + .35f * i + .15f * sin(t * .3f + i), sin(b) * ring, .055f * clamp((t - 9) / 5f) * left, t * .2f + i, 1); }
        if (t < 16) grid(m, x, .04f, z, .8f, a, 3, t / 8f, clamp((16 - t) / 6f));
        m.wave(0, .06f, 0, 0, 1, 0, ring + 1, (t - 9) / 10f, LINE);
    }

    /** Creation: Hammer. A hammer as tall as a house is written over the mark and brought down on it. */
    private void hammer(MagicMesh m, float t, float dur, float r) {
        float left = ink(t, dur), s = .135f, L = 48 * s, lift = smooth((t - 3) / 3f), fall = clamp((t - 6) / 3f); fall *= fall;
        float th = .35f - .85f * lift + (PI / 2 - .35f + .85f) * fall;                            // the angle of the shaft from upright, towards +x
        float px = -L, py = mix(1.6f, 2.1f, fall);
        if (t > 9) th = PI / 2 - .05f * Math.max(0, sin((t - 9) * 1.6f)) * clamp((16 - t) / 6f);
        Made.rest();
        HAMMER.draw(m, 0, py, px, s, -PI / 2, 0, -th, made(t, -2, 5, dur - 9, dur), plan(t, 0, 2), left);
        float hz = px + sin(th) * L, hy = py + cos(th) * L;
        done(m, 0, hy, hz, 2.9f, t / 7f);
        if (t > 5 && t < 12) for (int w = -1; w <= 1; w++) {                                     // the arc of the blow
            for (int i = 0; i <= 12; i++) { float q = i / 12f, b = th - 1.6f * (1 - q), l = L + w * 1.3f; m.point(w * .45f, py + cos(b) * l, px + sin(b) * l, .5f * q + .01f, alpha(w == 0 ? BRIGHT : LINE, q * clamp((12 - t) / 3f))); }
            m.ribbon(RIBBON, false, 0, .5f);
        }
        grid(m, 0, .05f, 0, r * .68f, 0, 6, t / 6f, left * clamp((dur - 6 - t) / 8f));
        float e = (t - 9) / 14f;
        if (e > 0 && e < 1) {
            m.wave(.3f, .4f, 0, 1, 0, 0, r * .95f, e * 1.2f, alpha(BRIGHT, 1 - e)); m.wave(0, .12f, 0, 0, 1, 0, r * 1.15f, e, alpha(BRIGHT, 1 - e)); m.wave(0, .5f, 0, 0, 1, 0, r * .8f, e * 1.4f, alpha(LINE, 1 - e)); m.light(0, .8f, 0, 2.6f * (1 - e), LINE, 1 - e);
            for (int i = 0; i < 10; i++) { float a = i * PI / 5 + .3f, d = r * (.45f + .3f * (i % 2)), h = (3.5f + 3 * rnd(i, 9)) * ease(e * 2.5f); draft(m, cos(a) * d, h * e, sin(a) * d, cos(a) * d * 1.08f, h, sin(a) * d * 1.08f, .11f * (1 - e), 1, 1 - e); }
            for (int i = 0, n = m.some(26, 12); i < n; i++) {                                    // the ground thrown up
                float a = i * 2.39996f, d = (1.4f + r * .75f * rnd(i, 5)) * ease(e), up = (1.4f + 4.2f * rnd(i, 6)) * e * (1.5f - e * 1.5f) * 1.6f, q = (.16f + .26f * rnd(i, 7)) * (1 - e * e);
                float c = cos(a + e * 4) * q, sn = sin(a + e * 4) * q;
                box(m, cos(a) * d, q + up, sin(a) * d, c, 0, sn, 0, q, 0, -sn, 0, c, i % 3 == 0 ? DEEP : 0xFF5A4630, i % 3 == 0 ? BRIGHT : 0xFFC8B48C, 1);
            }
        }
        if (t > 8.5f) m.sign(CRACK, false, 0, .03f, 0, 0, 1, 0, r * .9f * ease((t - 8.5f) / 4f), .4f, alpha(0xFF2A2018, left * clamp((dur - t) / 10f)));
        motes(m, 0, .4f, hz, 2.4f, 4, (t - dur + 11) / 11f, 22, 4, .18f);
    }

    /** Creation: Cage. Bars are written round the mark, close in, and are roofed and locked. */
    private void cage(MagicMesh m, float t, float dur, float r) {
        float left = ink(t, dur), in = smooth((t - 4) / 6f), ring = mix(r * 1.3f, r, in), s = .066f, top = 55 * s;
        int n = 14; float fill = made(t, -1, 9, dur - 12, dur);
        Made.rest();
        for (int i = 0; i < n; i++) {
            float a = i * PI * 2 / n + .11f;
            BAR.draw(m, cos(a) * ring, 0, sin(a) * ring, s, -a, 0, 0, fill, plan(t, i * .15f, 2), left);
        }
        float shut = ease((t - 7) / 5f), gone = made(t, 6, 7, dur - 10, dur - 2);
        if (gone > 0) {
            float hi = mix(top + 2, 48 * s, shut);
            hoop(m, 0, hi, 0, 0, 1, 0, ring, .09f * gone, .11f, .11f, 42, 0xFF7A5008, GOLD, 1);
            hoop(m, 0, mix(-.2f, .12f, shut), 0, 0, 1, 0, ring + .12f, .1f * gone, .09f, .11f, 42, 0xFF7A5008, GOLD, 1);
            float roof = ease((t - 10) / 6f) * gone;
            if (roof > 0) for (int i = 0; i < n; i += 2) {                                       // the ribs of its roof
                float a = i * PI * 2 / n + .11f;
                for (int j = 0; j <= 7; j++) { float q = j / 7f * roof, d = ring * cos(q * PI / 2); X[j] = cos(a) * d; Y[j] = hi + sin(q * PI / 2) * 1.5f; Z[j] = sin(a) * d; W[j] = .09f * gone; }
                rimmed(m, 8, 4, IVORY, TAN, 1);
            }
            if (roof > .9f) { mote(m, 0, hi + 1.65f, 0, .3f * gone, t * .1f, 1); done(m, 0, hi + 1.65f, 0, 1.1f, (t - 16) / 8f); }
        }
        float e = (t - 10) / 10f;
        if (e > 0 && e < 1) { m.wave(0, .1f, 0, 0, 1, 0, r * 1.2f, e, alpha(BRIGHT, 1 - e)); }
        draftRing(m, r, .05f, 28, t / 5f, left, .11f);
        for (int i = 0; i < n; i += 2) { float a = i * PI * 2 / n + .11f; draft(m, cos(a) * r, .05f, sin(a) * r, cos(a + PI) * r, .05f, sin(a + PI) * r, .025f, (t - 2 - i * .2f) / 5f, left * .6f); }
        for (int i = 0; i < 4; i++) { float a = i * PI / 2 + .7f; motes(m, cos(a) * r, .2f, sin(a) * r, .7f, 3.6f, (t - dur + 12 - i) / 10f, 8, i, .14f); }
    }

    /** Creation: Field Repairs. A little workshop is made round the caster: anvil, bench, furnace, mallets; green crosses rise where it mends. */
    private void repairs(MagicMesh m, float t, float dur, float r) {
        float left = ink(t, dur), end = dur - 9;
        Made.rest();
        for (int i = 0; i < 3; i++) {                                                            // +x is where the caster looks
            float a = i == 0 ? .8f : i == 1 ? -.8f : -2.25f, x = cos(a) * 2.7f, z = sin(a) * 2.7f, yaw = (float) Math.atan2(-x, -z);
            Made f = i == 0 ? ANVIL : i == 1 ? BENCH : FURNACE;
            float s = i == 0 ? .07f : .056f;
            f.draw(m, x, 0, z, s, i == 0 ? yaw : yaw, 0, 0, made(t, i, 8 + i, end, dur), plan(t, i, 4), left);
            grid(m, x, .04f, z, .85f, -a, 2, (t - i) / 6f, left);
            done(m, x, .6f, z, .9f, (t - 8 - i) / 7f);
            float blow = frac((t + i * 3) / 8f), up = blow < .7f ? smooth(blow / .7f) : 1 - (blow - .7f) / .3f, rest = i == 0 ? 16 * s : 16 * s;
            MALLET.draw(m, x + sin(a) * .75f, rest + .25f, z - cos(a) * .75f, .05f, -a, 0, .35f + 1.2f * (1 - up), made(t, 5 + i, 11 + i, end - 2, dur - 3), plan(t, 5 + i, 3), left);
            if (t > 12 && blow > .9f || t > 12 && blow < .12f) { sparks(m, x, rest + .15f, z, .9f, frac(blow + .1f) * 3, 9, i, GOLD, BRIGHT); }
        }
        for (int i = 0, n = m.some(16, 9); i < n; i++) {                                          // the mending: crosses of light that rise, out to the reach of the work
            float a = i * 2.39996f, d = 1.3f + (r * .8f - 1.3f) * rnd(i, 3), e = (t - 6 - rnd(i, 4) * 10) / 18f;
            if (e <= 0 || e >= 1) continue;
            float x = cos(a) * d, z = sin(a) * d, y = .25f + e * 2.6f, q = .125f * (1 - e * e * e) * clamp(e * 5);
            float fx = m.eye(0) - x, fz = m.eye(2) - z, h = Math.max(.01f, len(fx, 0, fz)), rx = fz / h, rz = -fx / h;
            box(m, x, y, z, rx * q * 3, 0, rz * q * 3, 0, q, 0, -rz * q, 0, rx * q, 0xFF127A3C, HEAL, 1);
            box(m, x, y, z, rx * q, 0, rz * q, 0, q * 3, 0, -rz * q * 1.1f, 0, rx * q * 1.1f, 0xFF127A3C, HEAL, 1);
        }
        draftRing(m, r, .05f, 44, t / 12f, left * clamp((end + 4 - t) / 6f), .2f);
        m.wave(0, .12f, 0, 0, 1, 0, r, (t - 6) / 16f, HEAL);
        for (int i = 0; i < 2; i++) m.wave(0, .1f + i * .1f, 0, 0, 1, 0, 3.6f, (t - 2 - i * 9) / 14f, i == 0 ? LINE : HEAL);
    }

    /** Creation: Colossus. A colossus is written round the caster, raises both fists and crashes them down ahead. */
    private void colossus(MagicMesh m, float t, float dur, float r) {
        float left = ink(t, dur), s = .072f, up = smooth((t - 5) / 6f), slam = clamp((t - 12) / 3f); slam *= slam;
        float lean = -.18f * up + 1.08f * slam, arm = -2.85f * up + (2.85f - 1.35f) * slam;          // the arm's own angle: raised straight up, then forward and down
        float x = 1.7f;
        Made.rest();
        Made.bend(1, lean, 0, 0); Made.bend(2, arm, 0, .1f * up - .06f * slam); Made.bend(3, -.25f * up * (1 - slam), 0, 0); Made.bend(4, arm, 0, -.1f * up + .06f * slam); Made.bend(5, -.25f * up * (1 - slam), 0, 0);
        COLOSSUS.draw(m, x, 0, 0, s, PI / 2, 0, 0, made(t, -2, 10, dur - 14, dur), plan(t, 0, 4), left);
        float hit = 5.4f;
        if (t < 14) grid(m, 0, .05f, 0, 3.2f, 0, 4, t / 6f, clamp((14 - t) / 4f));
        if (t > 12 && t < 19) for (int side = -1; side <= 1; side += 2) {                         // the sweep of the fists
            for (int i = 0; i <= 10; i++) { float q = i / 10f, b = mix(3.0f, .5f, q * clamp((t - 12) / 3f)); m.point(x + .6f + cos(b) * 4.4f * q - (1 - q) * 1.5f, 1 + sin(b) * 6.2f, side * 2.8f, .75f * q + .02f, alpha(q > .6f ? BRIGHT : LINE, q * clamp((19 - t) / 4f))); }
            m.ribbon(RIBBON, false, 0, .5f);
        }
        float e = (t - 15) / 16f;
        if (e > 0 && e < 1) {
            for (int side = -1; side <= 1; side += 2) { m.wave(hit, .2f, side * 2.3f, 0, 1, 0, 3.6f, e * 1.5f, alpha(BRIGHT, 1 - e)); m.light(hit, 1, side * 2.3f, 2.6f * (1 - e), LINE, 1 - e); }
            m.wave(0, .15f, 0, 0, 1, 0, r * 1.15f, e, alpha(LINE, 1 - e)); m.wave(0, .7f, 0, 0, 1, 0, r * .8f, e * 1.25f, alpha(BRIGHT, 1 - e));
            for (int i = 0, n = m.some(40, 18); i < n; i++) {                                    // stone thrown out to the whole reach
                float a = i * 2.39996f, from = i % 2 == 0 ? 2.3f : -2.3f, d = (.5f + 2.8f * rnd(i, 5)) * ease(e * 1.3f), y = (1 + 3.4f * rnd(i, 6)) * e * (1.4f - e * 1.4f) * 2, q = (.12f + .2f * rnd(i, 7)) * (1 - e * e * e);
                float c = cos(a + e * 3) * q, sn = sin(a + e * 3) * q;
                box(m, hit + Math.abs(cos(a)) * d - .8f, q + Math.max(0, y), from + sin(a) * d, c, 0, sn, 0, q, 0, -sn, 0, c, i % 4 == 0 ? DEEP : 0xFF4E4A40, i % 4 == 0 ? BRIGHT : 0xFFD0CAB8, 1);
            }
        }
        if (t > 14.5f) for (int side = -1; side <= 1; side += 2) m.sign(CRACK, false, hit, .03f + side * .004f, side * 2.2f, 0, 1, 0, 3.2f * ease((t - 14.5f) / 4f), side, alpha(0xFF2A2018, left * clamp((dur - t) / 12f)));
        for (int i = 0; i < 6; i++) motes(m, x + (i % 2 == 0 ? 1 : -1) * .6f, .5f + i * 1.2f, (i % 3 - 1) * 2.4f, 1.8f, 2.5f, (t - dur + 15 - i) / 12f, 9, i, .22f);
        m.wave(0, .1f, 0, 0, 1, 0, 4, t / 10f, LINE);
    }

    // ------------------------------------------------------------------ where they land
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        float left = ink(t, dur), e = t / dur, q = Math.max(1.3f, p * 1.3f);
        if (spell == 5) {                                                                        // the hawk strikes: a burst of wind, feathers of mana and two ripping talon cuts
            m.wave(0, 0, 0, 1, 0, 0, 2.6f * q, e * 1.5f, 0xFFEFFFF8); m.wave(0, 0, 0, 1, 0, 0, 1.8f * q, e * 1.1f, 0xFF1E9C84); m.wave(0, -.85f, 0, 0, 1, 0, 2.2f * q, e, 0xFF7CF0C8);
            for (int c = -1; c <= 1; c++) for (int o = 0; o < 2; o++) {                          // three claw cuts across it
                for (int i = 0; i <= 10; i++) { float f = i / 10f * clamp(t / 4f), bow = sin(PI * f); m.point(-.45f - bow * .5f, (2.2f - 3.0f * f) * q + c * .5f * q + bow * .25f, (-1.6f + 3.2f * f) * q - c * .95f * q, (o == 0 ? .42f : .17f) * q * sin(PI * clamp(.04f + i / 10f * .92f)) * left, o == 0 ? 0xFF0E7C74 : 0xFFF4FFFC); }
                m.ribbon(RIBBON, false, 0, .5f);
            }
            float stoop = ease(t / 6f);
            for (int side = -1; side <= 1; side += 2) {                                          // the two that made the cuts, wings up, over the mark
                float flap = .5f + .45f * sin(t * 1.1f + side), hy = mix(5.0f, 1.9f, stoop) * q + .8f * smooth((e - .55f) / .45f), hz = side * mix(2.6f, 1.25f, stoop) * q;
                Made.rest(); Made.bend(1, 0, 0, flap); Made.bend(2, 0, 0, flap * .8f); Made.bend(3, 0, 0, -flap); Made.bend(4, 0, 0, -flap * .8f);
                HAWK.draw(m, -.2f, hy, hz, .085f * q, side > 0 ? PI : 0, .5f, 0, made(t, -2, 1, dur - 7, dur), 0, left);
            }
            swirl(m, -.9f, 3.2f * q * ease(t / 6f), .5f * q, 1.5f * q, 3, t * .6f, .16f, 0xFF7CF0C8, 0xFFFFFFFF, left);
            for (int i = 0, n = m.some(10, 6); i < n; i++) {                                      // feathers drifting down
                float a = i * 2.4f, d = (.4f + 1.5f * rnd(i, 2)) * q * ease(e * 2), y = 2.2f * q * rnd(i, 3) + .2f - 1.6f * e * e, sway = sin(t * .5f + i) * .5f, l = .6f * q * left;
                float X = cos(a) * d * .5f, Z = sin(a) * d, ux = cos(a + sway) * l, uy = sin(sway) * l;
                m.point(X - ux * .5f, y - uy, Z - l * .5f, .01f, alpha(0xFF7CF0C8, left)); m.point(X, y, Z, l * .3f, alpha(0xFFDFFFF2, left)); m.point(X + ux * .5f, y + uy, Z + l * .5f, .01f, alpha(0xFF7CF0C8, left)); m.ribbon(LEAF == 13 ? RIBBON : LEAF, false, 0, .5f);
            }
            m.light(0, 0, 0, 1.6f * q * (1 - e), 0xFF9CFFDC, 1 - e);
            return true;
        }
        if (spell == 9) {                                                                        // the arrows strike: they stand in the ground round the mark, a ruled cross on it
            Made.rest();
            for (int i = 0, n = 4; i < n; i++) {
                float a = i * PI * 2 / n + .78f, d = 1.3f * q, x = cos(a) * d, z = sin(a) * d, fly = ease((t - i * .6f) / 4f);
                float yy = mix(3.2f, -.95f, fly), out = 1.7f - .7f * fly;
                ARROW.draw(m, x * out, yy + 2.1f * q, z * out, .095f * q, (float) Math.atan2(-x, -z), PI - .55f, 0, made(t, -2, 0, dur - 7, dur), 0, 0);
                if (t < 10) { m.point(x * out * 1.9f, yy + 5f, z * out * 1.9f, .01f, alpha(LINE, 0)); m.point(x * out, yy + 2.1f * q, z * out, .2f * q, alpha(i % 2 == 0 ? BRIGHT : LINE, clamp((10 - t) / 5f))); m.ribbon(STREAK, false, 1, -t * .3f); }
            }
            grid(m, 0, -.93f, 0, 1.65f * q, .78f, 2, t / 4f, left);
            seal(m, 0, .2f, 0, 1.3f * q + .5f * q * ease(e), 4, PI / 4 + e * 1.2f, .1f, t / 3f, clamp((1 - e) * 1.6f));
            m.wave(0, -.7f, 0, 0, 1, 0, 2.3f * q, e * 1.4f, LINE); m.sprite(SPARK, true, 0, .1f, 0, 1.9f * q * clamp(1 - e * 2), e * 3, alpha(BRIGHT, 1 - e));
            motes(m, 0, -.5f, 0, 1.6f * q, 2.2f * q, e, 16, 6, .11f * q);
            return true;
        }
        return false;
    }
}
