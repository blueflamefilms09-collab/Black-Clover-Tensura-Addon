package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;
import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Tree Magic: oak made of blocks. Dark bark, pale heartwood where it breaks, square logs and roots, leaf blocks, acorns, thorns, amber sap. Heavy, wooden, loud. */
final class TreeSpells extends MagicArt {
    private static final String[] PAGES = {"attribute_bolt", "attribute_cut", "attribute_field", "attribute_domain", "attribute_guard", "heartwood_guardian", "seedling_volley",
        "timber_wall", "verdant_canopy", "heartwood_fist", "acorn_barrage", "branch_snap", "sap_trap", "rooted_stance", "whirling_leaf_storm"};
    private static final int KIT = NAMES.length - 1;
    private static final PaintFigure SHAFT = fig("shaft"), SPLINTER = fig("splinter"), CHIP = fig("chip"), ACORN = fig("acorn"), CAP = fig("cap"), SEED = fig("seed"),
        LANCE = fig("lance"), SPROUT = fig("sprout"), PLATE = fig("plate"), FIST = fig("fist"), BRANCH = fig("branch");
    private static PaintFigure fig(String n) { return new PaintFigure("tree_" + n, KIT); }

    private static final int WHITE = 0xFFFFFFFF, AMBER = 0xFFFFA814, AMBER_DEEP = 0xFF8A4200, AMBER_PALE = 0xFFFFF0B0, GREEN = 0xFF4E9A28, GREEN_DARK = 0xFF1E4A10,
        GREEN_PALE = 0xFFCDEB7A, DUST = 0xFF9A7A52, SOIL0 = 0xFF2A1A0C, SOIL1 = 0xFF7A5632, WOOD = 0xFFE8CB8C;
    /** The flat swatches in the bottom rows of the kit picture (models.py), by their left edge in pixels. */
    private static final int BARK = 0, HEART = 64, LEAVES = 128, SAPW = 192, RINGS = 256, ONE_LEAF = 320;
    private static final float[] Q = new float[20];
    private static final int[] C = new int[4];
    private static final float[] AX = new float[10];

    @Override String[] pages() { return PAGES; }

    // ------------------------------------------------------------------ wood: textured blocks along any line
    private static int tone(float light, float left) { int g = Math.round(255 * clamp(light)); return Math.round(255 * clamp(left)) << 24 | g << 16 | g << 8 | g; }
    private static void corner(int i, float x, float y, float z, float u, float v) { Q[i * 5] = x; Q[i * 5 + 1] = y; Q[i * 5 + 2] = z; Q[i * 5 + 3] = u / 512f; Q[i * 5 + 4] = v / 512f; }
    private static void put(MagicMesh m, int col) { C[0] = C[1] = C[2] = C[3] = col; m.face(KIT, false, Q, C); }

    /** A square piece of wood from one point to another, {@code w0} wide at its foot and {@code w1} at its end, turned by {@code roll}; only the sides that face you, with the end grain if {@code cap}. At most 5 faces. */
    private static void beam(MagicMesh m, int sw, float x0, float y0, float z0, float x1, float y1, float z1, float w0, float w1, float roll, float left, boolean cap) {
        float dx = x1 - x0, dy = y1 - y0, dz = z1 - z0, l = len(dx, dy, dz);
        if (l < 0.01f || w0 < 0.005f || left < 0.02f) return;
        axes(dx, dy, dz); for (int i = 0; i < 9; i++) AX[i] = F[i];
        float c = cos(roll), s = sin(roll), ax = AX[3] * c + AX[6] * s, ay = AX[4] * c + AX[7] * s, az = AX[5] * c + AX[8] * s, bx = AX[6] * c - AX[3] * s, by = AX[7] * c - AX[4] * s, bz = AX[8] * c - AX[5] * s;
        float vl = Math.min(62, l * 16), ul = Math.max(3, Math.min(31, w0 * 16));
        for (int f = 0; f < 4; f++) {
            float nx = f == 0 ? ax : f == 1 ? bx : f == 2 ? -ax : -bx, ny = f == 0 ? ay : f == 1 ? by : f == 2 ? -ay : -by, nz = f == 0 ? az : f == 1 ? bz : f == 2 ? -az : -bz;
            float tx = f == 0 ? bx : f == 1 ? -ax : f == 2 ? -bx : ax, ty = f == 0 ? by : f == 1 ? -ay : f == 2 ? -by : ay, tz = f == 0 ? bz : f == 1 ? -az : f == 2 ? -bz : az;
            float h0 = w0 / 2, h1 = w1 / 2;
            if (nx * (m.eye(0) - x0 - nx * h0) + ny * (m.eye(1) - y0 - ny * h0) + nz * (m.eye(2) - z0 - nz * h0) <= 0) continue;
            float u = sw + 1 + f * 7 % 30;
            corner(0, x0 + nx * h0 - tx * h0, y0 + ny * h0 - ty * h0, z0 + nz * h0 - tz * h0, u, 449);
            corner(1, x0 + nx * h0 + tx * h0, y0 + ny * h0 + ty * h0, z0 + nz * h0 + tz * h0, u + ul, 449);
            corner(2, x1 + nx * h1 + tx * h1, y1 + ny * h1 + ty * h1, z1 + nz * h1 + tz * h1, u + ul, 449 + vl);
            corner(3, x1 + nx * h1 - tx * h1, y1 + ny * h1 - ty * h1, z1 + nz * h1 - tz * h1, u, 449 + vl);
            put(m, tone(0.66f + 0.34f * clamp(0.35f + ny * 0.75f + nx * 0.3f + nz * 0.2f), left));
        }
        if (cap) for (int e = 0; e < 2; e++) {
            float s2 = e == 0 ? -1 : 1, px = e == 0 ? x0 : x1, py = e == 0 ? y0 : y1, pz = e == 0 ? z0 : z1, h = (e == 0 ? w0 : w1) / 2;
            if (h < 0.02f || s2 * (AX[0] * (m.eye(0) - px) + AX[1] * (m.eye(1) - py) + AX[2] * (m.eye(2) - pz)) <= 0) continue;
            int cs = sw == LEAVES || sw == SAPW ? sw : RINGS;
            corner(0, px - ax * h - bx * h, py - ay * h - by * h, pz - az * h - bz * h, cs + 2, 450);
            corner(1, px + ax * h - bx * h, py + ay * h - by * h, pz + az * h - bz * h, cs + 62, 450);
            corner(2, px + ax * h + bx * h, py + ay * h + by * h, pz + az * h + bz * h, cs + 62, 510);
            corner(3, px - ax * h + bx * h, py - ay * h + by * h, pz - az * h + bz * h, cs + 2, 510);
            put(m, tone(0.72f + 0.28f * clamp(0.5f + s2 * AX[1]), left));
        }
    }
    /** A block of leaves with its holes, turned by {@code yaw}: 3 faces. */
    private static void leafBlock(MagicMesh m, float x, float y, float z, float size, float yaw, float left) {
        if (size > 0.03f) beam(m, LEAVES, x, y - size / 2, z, x, y + size / 2, z, size, size, yaw, left, true);
    }
    /** One oak leaf, a flat pixel shape that tumbles. */
    private static void leaf(MagicMesh m, float x, float y, float z, float s, float a, float b, float left) {
        if (s < 0.01f || left < 0.02f) return;
        float ux = cos(a), uz = sin(a), uy = 0.5f * sin(b), vx = -uz * cos(b), vz = ux * cos(b), vy = sin(b);
        corner(0, x - (ux + vx) * s, y - (uy + vy) * s, z - (uz + vz) * s, ONE_LEAF + 1, 449);
        corner(1, x + (ux - vx) * s, y + (uy - vy) * s, z + (uz - vz) * s, ONE_LEAF + 47, 449);
        corner(2, x + (ux + vx) * s, y + (uy + vy) * s, z + (uz + vz) * s, ONE_LEAF + 47, 497);
        corner(3, x - (ux - vx) * s, y - (uy - vy) * s, z - (uz - vz) * s, ONE_LEAF + 1, 497);
        put(m, tone(1.0f - 0.22f * (0.5f + 0.5f * sin(a + b)), left));
    }
    private static void figure(MagicMesh m, PaintFigure f, float x, float y, float z, float size, float yaw, float tip, float left) {
        if (size > 0.002f && left > 0.02f) f.draw(m, x, y, z, size, yaw, tip, -99, 99, 0.1f, tone(1, left));
    }
    /** Leaves thrown out from a point, that flutter down. */
    private static void leafBurst(MagicMesh m, float x, float y, float z, float reach, float e, int many, float size, float floor, int salt) {
        if (e <= 0 || e >= 1) return;
        for (int i = 0, n = m.some(many, many / 3); i < n; i++) {
            float d = reach * (0.35f + 0.75f * rnd(i, salt)) * ease(e * 1.4f), yy = Math.max(floor, y + way(i, n, 1) * d * 0.8f + 0.45f * reach * e - 1.1f * reach * e * e);
            leaf(m, x + way(i, n, 0) * d + 0.1f * sin(e * 14 + i), yy, z + way(i, n, 2) * d, size * (0.7f + 0.6f * rnd(i, salt + 1)), i + e * 9, i * 2 + e * 7, 1 - smooth((e - 0.7f) / 0.3f));
        }
    }
    /** Long pale splinters that fly from a point, point first, and drop. */
    private static void splinters(MagicMesh m, float x, float y, float z, float reach, float e, int many, float size, float floor, int salt) {
        if (e <= 0 || e >= 1) return;
        for (int i = 0, n = m.some(many, many / 2); i < n; i++) {
            float dx = way(i, n, 0), dy = Math.abs(way(i, n, 1)) * 0.85f + 0.12f, dz = way(i, n, 2), d = reach * (0.55f + 0.55f * rnd(i, salt)) * ease(e * 1.7f), l = size * (0.7f + 0.7f * rnd(i, salt + 1));
            float px = x + dx * d, py = Math.max(floor, y + dy * d - 1.0f * reach * e * e), pz = z + dz * d, gone = 1 - smooth((e - 0.62f) / 0.38f);
            beam(m, i % 3 == 0 ? BARK : HEART, px - dx * l * 0.5f, py - (dy - 1.4f * e) * l * 0.5f, pz - dz * l * 0.5f, px + dx * l * 0.5f, py + (dy - 1.4f * e) * l * 0.5f, pz + dz * l * 0.5f, l * 0.2f * gone, l * 0.04f * gone, i, gone, false);
        }
    }
    /** Clods and stones of the ground, flung up and falling. */
    private static void clods(MagicMesh m, float x, float y, float z, float r, float high, float e, int many, float size, int salt) {
        if (e <= 0 || e >= 1) return;
        for (int i = 0, n = m.some(many, many / 3); i < n; i++) {
            float a = i * 2.4f + salt, d = r * (0.35f + 0.75f * rnd(i, salt)) * (0.25f + 0.75f * ease(e)), h = high * (0.45f + 0.75f * rnd(i, salt + 1)) * 4 * e * (1 - e);
            rock(m, x + cos(a) * d, y + h, z + sin(a) * d, size * (0.6f + 0.8f * rnd(i, salt + 2)) * (1 - smooth((e - 0.75f) / 0.25f)), e * 8 + i, SOIL0, SOIL1);
        }
    }
    /** Dust rolled out over the ground. */
    private static void dust(MagicMesh m, float x, float y, float z, float r, float e, int many) {
        if (e <= 0 || e >= 1) return;
        for (int i = 0, n = m.some(many, many / 2); i < n; i++) {
            float a = i * 2.4f, q = r * (0.55f + 0.5f * rnd(i, 7)) * ease(e);
            m.sprite(SMOKE, false, x + cos(a) * q, y + 0.2f + 0.14f * r * e * (1 + rnd(i, 8)), z + sin(a) * q, r * (0.13f + 0.17f * e), a + e, alpha(DUST, 0.7f * (1 - e) * smooth(e * 9)));
        }
    }
    /** Motes of amber that rise inside a round. */
    private static void motes(MagicMesh m, float x, float y, float z, float r, float high, int many, float size, float t, float left) {
        for (int i = 0, n = m.some(many, many / 3); i < n; i++) {
            float f = frac(rnd(i, 6) + t * 0.022f * (0.7f + 0.6f * rnd(i, 7))), a = i * 2.4f + f * 2, q = r * (float) Math.sqrt(rnd(i, 8)), s = size * sin(PI * f) * (0.4f + 0.45f * rnd(i, 9));
            m.sprite(SOFT, false, x + cos(a) * q, y + high * f, z + sin(a) * q, s * 1.5f, 0, alpha(AMBER_DEEP, 0.55f * left));
            m.sprite(SPARK, true, x + cos(a) * q, y + high * f, z + sin(a) * q, s * 1.6f, 0.4f, alpha(i % 3 == 0 ? AMBER_PALE : AMBER, left));
        }
    }
    /**
     * A thick root over the ground: it leaves x, z, humps up to {@code high} and dives back, {@code grown} 0..1 of the way along {@code yaw}; {@code wind} bends it sideways. {@code pieces} blocks of wood.
     */
    private static void root(MagicMesh m, float x, float y, float z, float yaw, float reach, float high, float wind, float wide, float grown, float left, int pieces) {
        if (grown <= 0.03f || left < 0.02f) return;
        float dx = cos(yaw), dz = sin(yaw), px = x, py = y - 0.1f, pz = z;
        for (int i = 1; i <= pieces; i++) {
            float f = grown * i / pieces, side = wind * sin(PI * 2 * f), up = high * sin(PI * clamp(f * 1.02f)) * (1 - 0.35f * f);
            float nx = x + dx * reach * f - dz * side, ny = y + up - 0.12f * f, nz = z + dz * reach * f + dx * side;
            beam(m, BARK, px, py, pz, nx, ny, nz, wide * (1 - 0.72f * grown * (i - 1) / pieces), wide * (1 - 0.72f * grown * i / pieces), i * 0.5f, left, i == pieces);
            px = nx; py = ny; pz = nz;
        }
    }
    /** A young oak of blocks: a trunk, two boughs, leaf blocks. {@code g} 0..1 grown. At most about 45 faces. */
    private static void oak(MagicMesh m, float x, float y, float z, float high, float g, float t, int seed, float left) {
        if (g <= 0.02f || left < 0.02f) return;
        float h = high * ease(g * 1.25f), w = high * 0.15f, lean = 0.06f * high * sin(t * 0.06f + seed * 2.1f), leafy = back(clamp((g - 0.35f) / 0.65f)) * left, yaw = seed * 1.3f, sx = cos(yaw), sz = sin(yaw);
        beam(m, BARK, x, y - 0.1f, z, x + lean * 0.4f, y + h * 0.55f, z, w * 1.15f, w * 0.85f, yaw, left, false);
        beam(m, BARK, x + lean * 0.4f, y + h * 0.55f, z, x + lean, y + h, z, w * 0.85f, w * 0.6f, yaw, left, true);
        for (int k = -1; k <= 1; k += 2) beam(m, BARK, x + lean * 0.5f, y + h * (0.55f + 0.06f * k), z, x + lean + sx * k * high * 0.30f, y + h * (0.80f + 0.05f * k), z + sz * k * high * 0.30f, w * 0.55f, w * 0.3f, yaw, left, false);
        float b = high * 0.46f * leafy;
        leafBlock(m, x + lean, y + h + b * 0.18f, z, b * 1.1f, yaw, left);
        for (int k = -1; k <= 1; k += 2) leafBlock(m, x + lean + sx * k * high * 0.32f, y + h * (0.84f + 0.06f * k), z + sz * k * high * 0.32f, b * 0.72f, yaw + k * 0.4f, left);
        leafBlock(m, x + lean - sz * high * 0.16f, y + h + b * 0.72f, z + sx * high * 0.16f, b * 0.66f, yaw + 0.8f, left);
    }
    private static float back(float x) { x = clamp(x) - 1; return 1 + 2.2f * x * x * x + 1.2f * x * x; }
    /** The square growth rings of a felled tree, drawn in amber on the ground. */
    private static void growth(MagicMesh m, float x, float y, float z, float r, float turn, float open, float left) {
        if (open <= 0.02f || left < 0.03f) return;
        for (int k = 0; k < 3; k++) {
            float q = r * (0.42f + 0.29f * k) * ease(open * 1.5f - 0.2f * k), w = 0.05f + 0.022f * r * (k == 2 ? 1.6f : 1), a = turn * (k == 1 ? -1 : 1) + k * 0.4f;
            if (q < 0.1f) continue;
            for (int o = 0; o < 2; o++) {
                for (int i = 0; i <= 16; i++) { float g = i * PI / 8 + a, c = cos(g), s = sin(g), sq = 1 / (float) Math.pow(Math.abs(c) * Math.abs(c) * Math.abs(c) * Math.abs(c) + Math.abs(s) * Math.abs(s) * Math.abs(s) * Math.abs(s), 0.25), c2 = cos(a), s2 = sin(a), u = cos(i * PI / 8) * sq * q, v = sin(i * PI / 8) * sq * q;
                    m.point(x + u * c2 - v * s2, y + 0.04f + 0.012f * k + 0.01f * o, z + u * s2 + v * c2, o == 0 ? w * 2 : w * 0.8f, alpha(o == 0 ? AMBER_DEEP : AMBER, left * (o == 0 ? 0.6f : 1))); }
                m.blade(SOFT, false, 0, 0.5f, 1, 0, 1);
            }
        }
    }

    /** What a shot leaves beside its first blocks: pieces that peel off its path, swing wide and hang there, so it shows round the caster. 0 splinters and bark, 1 leaves and green shoots, 2 acorn caps and leaves. */
    private void wake(MagicMesh m, float t, float dur, float len, int many, float wide, int kind, int salt) {
        float end = 1 - smooth((t - dur + 4) / 4), far = Math.min(len, 13);
        for (int i = 0, n = m.some(many, many / 2); i < n; i++) {
            float x = 1.5f + (far - 1.5f) * i / n, age = t - dur * (x - 1.1f) / Math.max(1, len - 1) + 0.8f, gone = end * (1 - smooth((age - 24) / 8));
            if (age <= 0 || gone <= 0.02f) continue;
            float out = ease(age / 9), q = 0.3f + wide * out * (0.65f + 0.45f * rnd(i, salt)), a = i * 2.39996f + salt + age * 0.04f, cy = cos(a) * q * 0.75f, cz = sin(a) * q;
            if (kind == 0) beam(m, i % 3 == 0 ? BARK : HEART, x - 0.8f, cy * 0.7f, cz * 0.7f, x + 1.1f, cy, cz, 0.55f * gone, 0.02f, a, gone, false);
            else if (kind == 1 && i % 3 == 1) figure(m, SEED, x, cy, cz, 0.06f * gone, a + age * 0.3f, age * 0.2f, gone);
            else if (kind == 1) { leaf(m, x, cy, cz, 0.7f * gone, a + age * 0.3f, age * 0.25f + i, gone); beam(m, LEAVES, x - 0.9f, cy * 0.5f, cz * 0.5f, x, cy, cz, 0.08f, 0.34f * gone, a, gone, false); }
            else if (i % 2 == 0) figure(m, CAP, x, cy, cz, 0.095f * gone, a + age * 0.3f, age * 0.3f, gone);
            else leaf(m, x, cy, cz, 0.62f * gone, a + age * 0.4f, age * 0.3f + i, gone);
        }
    }

    /** Two thick cords of wood or vine wound round the path behind a shot, block by block, widest at the tail, so it is seen round the caster. */
    private static void braid(MagicMesh m, float head, float t, float dur, float wide, float thick, int sw0, int sw1, float left) {
        float from = Math.max(1.1f, head - 9);
        if (head - from < 0.6f || left < 0.03f) return;
        int n = m.some(16, 8);
        for (int k = 0; k < 2; k++) {
            float px = 0, py = 0, pz = 0;
            for (int i = 0; i <= n; i++) {
                float f = i / (float) n, x = mix(from, head, f), a = k * PI + x * 0.85f - t * 0.35f, q = wide * (1 - 0.7f * f) * smooth(f * 5 + 0.3f), y = cos(a) * q * 0.8f, z = sin(a) * q;
                if (i > 0) beam(m, k == 0 ? sw0 : sw1, px, py, pz, x, y, z, thick * (0.25f + 0.75f * f), thick * (0.3f + 0.75f * f), a, left, false);
                if (i % 3 == 1 && sw0 == BARK && sw1 == HEART && thick > 0.3f) beam(m, HEART, x, y, z, x + 0.5f, y * 1.5f, z * 1.5f, thick * 0.7f, 0.01f, a, left, false);     // barbs on the great shot
                else if (i % 3 == 1) leaf(m, x, y * 1.2f, z * 1.2f, thick * 1.5f, a * 2, i + t * 0.2f, left);
                px = x; py = y; pz = z;
            }
        }
    }

    // ------------------------------------------------------------------ casts
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        float e = clamp(t / dur);
        PaintFigure.rest();
        switch (spell) {
            case 0: splinterShot(m, t, dur, len, p, e); return true;
            case 1: rootLance(m, t, dur, len, p); return true;
            case 6: seedShot(m, t, dur, len, p, e); return true;
            case 9: charge(m, t, dur, len, p, e); return true;
            case 10: acornShot(m, t, dur, len, p, e); return true;
            case 11: snap(m, t, dur, len, e); return true;
            case 12: if (dur == 22 && Math.abs(len - 1.5f) < 0.001f) ripple(m, 0.05f, 0, 0, 1, 0, 0, 1.4f, t / dur, AMBER); else sap(m, t, dur, len); return true;     // the chant circle of this page comes with the same shape, sent straight up
            default: return false;
        }
    }

    /** Splinter Shot: a trunk sharpened to a pale point, splinters standing off it, shavings spiralling behind. */
    private void splinterShot(MagicMesh m, float t, float dur, float len, float p, float e) {
        float s = p / 12f, head = Math.min(len, len * e), born = smooth((t + 1.2f) / 4), end = 1 - smooth((t - dur + 2) / 2), x = Math.max(head, 1.5f + 33 * s * (0.55f + 0.45f * born));                        // its broken end never reaches back into his eyes
        PaintFigure.bend(0, 0, 0, t * 0.55f);
        figure(m, SHAFT, x, -0.15f, 0, s * (0.55f + 0.45f * born), PI / 2, 0, end);
        float tail = x - 30 * s;
        for (int k = 0; k < 2; k++) {                                                     // two lesser shafts that wheel round it, so it is seen past him
            float a = k * PI + t * 0.3f + 0.2f, q = 2.3f * p * smooth((t + 1) / 4), lx = Math.max(2.2f, x - 1.4f);
            PaintFigure.rest(); PaintFigure.bend(0, 0, 0, a); figure(m, SHAFT, lx, -0.15f + sin(a) * q * 0.6f, cos(a) * q, s * 0.62f, PI / 2, 0, end);
        }
        PaintFigure.rest();
        braid(m, tail + 1, t, dur, 2.1f * p, 0.46f * p, BARK, HEART, end);
        wake(m, t, dur, len, 20, 2.3f * p, 0, 7);
        for (int k = 0; k < 2; k++) {                                                    // two cords of sap-light wound round its wake
            float from = Math.max(1.2f, tail - 7 * p), to = tail + 2 * p;
            if (to - from < 0.3f) break;
            for (int o = 0; o < 2; o++) {
                for (int i = 0; i <= 14; i++) { float f = i / 14f, a = k * PI + f * 7 - t * 0.8f, q = 0.75f * p * (1 - 0.4f * f); m.point(mix(from, to, f), -0.15f + cos(a) * q, sin(a) * q, (o == 0 ? 0.20f : 0.07f) * p * f, alpha(o == 0 ? AMBER_DEEP : AMBER_PALE, end * f * (o == 0 ? 0.75f : 1))); }
                m.ribbon(RIBBON, o == 1, 1, -t * 0.1f);
            }
        }
        for (int i = 0, n = m.some(16, 7); i < n; i++) {                                 // shavings and leaves it sheds
            float f = frac(i * 0.618f + t * 0.06f), px = tail - f * 7 * p, a = i * 2.4f + f * 6, q = p * (0.5f + 0.9f * f), gone = end * (1 - f * f);
            if (px < 1.3f) continue;
            float cx = px, cy = -0.15f + cos(a) * q, cz = sin(a) * q;
            if (i % 2 == 0) leaf(m, cx, cy, cz, 0.20f * p * gone, a, a * 2, gone);
            else beam(m, HEART, cx - 0.22f * p, cy, cz, cx + 0.22f * p, cy + 0.14f * p * sin(a), cz + 0.14f * p * cos(a), 0.085f * p * gone, 0.02f, a, gone, false);
        }
        float flash = clamp(t / 9);                                                       // the start: a ring of splinters torn off round the caster's hand
        if (flash < 1) {
            for (int i = 0, n = m.some(14, 8); i < n; i++) { float a = i * TAU / n, r0 = 0.5f + 1.7f * ease(flash), r1 = r0 + 0.95f * (1 - flash) + 0.2f, ca = cos(a), sa = sin(a); beam(m, i % 2 == 0 ? HEART : BARK, 1.3f + 0.5f * flash, ca * r0, sa * r0, 1.7f + 0.9f * flash, ca * r1, sa * r1, 0.17f * (1 - flash), 0.02f, a, 1, false); }
            ripple(m, 1.5f, 0, 0, 1, 0, 0, 2.4f, flash, AMBER);
        }
    }

    /** Root Lance: a root races under the ground, and great pointed roots spear up out of it one after another. */
    private void rootLance(MagicMesh m, float t, float dur, float len, float p) {
        int n = Math.max(1, Math.min(7, Math.round(len / 2f))); float end = 1 - smooth((t - dur + 7) / 7);
        len = Math.min(len, 14); float run = Math.min(len, 1.2f + len * t / Math.max(4, 2 + n * 2));
        float px = 0.8f, pz = 0;
        for (int i = 0; i < n * 2 && px < run; i++) {                                     // the running root: a crooked seam of wood that breaks the earth
            float nx = Math.min(run, 0.8f + i + 1), nz = (i % 2 == 0 ? 0.28f : -0.28f) * (nx < len - 0.5f ? 1 : 0), gy = -0.4f * (1 - px / len);
            beam(m, BARK, px, gy + 0.02f, pz, nx, -0.4f * (1 - nx / len) + 0.10f + 0.08f * (i % 2), nz, 0.34f * end, 0.3f * end, 0.6f, end, i % 2 == 0);
            px = nx; pz = nz;
        }
        for (int k = 0; k < n; k++) {
            float age = t - 2 - k * 2, x = 2f * (k + 1), gy = -0.4f * (1 - x / len);
            if (age < -1) continue;
            float up = back((age + 1) / 4), sink = smooth((age - 26) / 8), hi = up * (1 - sink), side = k % 2 == 0 ? 1 : -1;
            float zz = 1.05f * side * (n > 2 ? 1 : 0);
            if (hi > 0.03f) {
                PaintFigure.rest(); PaintFigure.bend(1, 0.10f, 0, -0.07f * side); PaintFigure.bend(2, 0.14f, 0, -0.09f * side + 0.03f * sin(t * 0.3f + k));
                LANCE.draw(m, x, gy - (1 - hi) * 3.2f, zz, 0.066f * (1 + 0.16f * k), 0.6f * side + k, 0, gy, 99, 0.12f, tone(1, end));
                for (int w = -1; w <= 1; w += 2) {                                        // two tusks of root beside every lance, so the line is wide
                    float bx = x - 0.5f, bz = zz + w * 0.55f, mx = x - 0.15f, mz = zz + w * 1.25f, my = gy + 0.95f * hi, tx = x + 0.55f, tz = zz + w * 1.55f, ty = gy + (1.55f + 0.25f * ((k + w) & 1)) * hi;
                    beam(m, BARK, bx, gy - 0.1f, bz, mx, my, mz, 0.34f * hi, 0.24f * hi, 0.3f, end, false);
                    beam(m, BARK, mx, my, mz, tx - 0.2f, ty - 0.2f, tz, 0.24f * hi, 0.15f * hi, 0.3f, end, false);
                    beam(m, HEART, tx - 0.2f, ty - 0.2f, tz, tx + 0.12f, ty + 0.22f, tz - w * 0.08f, 0.15f * hi, 0.01f, 0.3f, end, false);
                }
            }
            float burst = clamp(age / 14);
            if (age >= 0 && burst < 1) {
                m.light(x, gy + 0.3f, zz, 0.9f, AMBER, 0.5f * (1 - burst));
                clods(m, x, gy, zz, 1.4f, 1.6f, burst, 6, 0.2f, k * 7);
                if (burst < 0.6f) dust(m, x, gy, zz, 1.4f, burst / 0.6f, 5);
                leafBurst(m, x, gy + 1.2f, zz, 1.5f, burst, 5, 0.16f, gy, k);
                m.wave(x, gy + 0.06f, zz, 0, 1, 0, 1.5f, burst, alpha(0xFFD8A048, 0.8f));
            }
        }
    }

    /** Seedling Volley, in flight: a winged seed that whirls, a green shoot winding out behind it. */
    private void seedShot(MagicMesh m, float t, float dur, float len, float p, float e) {
        float s = p * 0.22f, born = smooth((t + 1) / 3), x = mix(2.0f, len, e), end = 1 - smooth((t - dur + 2) / 2);
        PaintFigure.bend(0, 0, 0, t * 0.75f); PaintFigure.bend(1, 0, 0.2f * sin(t * 0.9f), 0);
        figure(m, SEED, x, 0, 0, s * born, PI / 2, 0, end);
        float from = Math.max(0.9f, x - 4.2f * p);
        if (x - from > 0.3f) for (int o = 0; o < 2; o++) {
            for (int i = 0; i <= 14; i++) { float f = i / 14f, a = f * 9 - t * 0.9f, q = 0.36f * p * (1 - f); m.point(mix(from, x - 12 * s, f), cos(a) * q, sin(a) * q, (o == 0 ? 0.15f : 0.06f) * p * (0.3f + 0.7f * f), alpha(o == 0 ? GREEN_DARK : GREEN_PALE, end * smooth(f * 3))); }
            m.ribbon(RIBBON, false, 1, -t * 0.1f);
        }
        for (int i = 0, n = m.some(6, 3); i < n; i++) { float f = frac(i * 0.37f + t * 0.09f), px = x - 0.6f - f * 3.6f * p; if (px > 0.9f) leaf(m, px, 0.5f * p * sin(i * 2.1f + f * 5), 0.5f * p * cos(i * 1.7f + f * 4), 0.17f * p * (1 - f), i + t * 0.3f, i + t * 0.4f, end); }
        braid(m, x - 8 * s, t, dur, 1.35f, 0.26f, LEAVES, SAPW, end);
        leafBlock(m, x - 9 * s, 0, 0, 0.55f * born, t * 0.4f, end);
        wake(m, t, dur, len, 10, 2.2f, 1, 2);
        if (t < 7) { leafBurst(m, 1.3f, 0, 0, 2.2f, t / 7, 9, 0.22f, -2, 3); ripple(m, 1.3f, 0, 0, 1, 0, 0, 1.7f, t / 7, 0xFF9AD040); }
    }

    /** Heartwood Charge: a fist of heartwood as big as a man drives past the shoulder, tearing roots out of the path, and lands ahead. */
    private void charge(MagicMesh m, float t, float dur, float len, float p, float e) {
        float go = ease(t / 6), x = mix(1.0f, len + 2.2f, go), end = 1 - smooth((t - dur + 6) / 6), s = 0.11f * Math.min(1.15f, p) * (0.6f + 0.4f * smooth((t + 1) / 3));
        float z = 1.85f;
        figure(m, FIST, x - 9 * s, 0.75f, z, s, PI / 2 - 0.22f, 0, end);
        for (int k = 0; k < 6; k++) {                                                    // speed lines of amber along the arm
            float a = k * TAU / 6 + 0.4f, q = 0.75f + 0.12f * (k % 2), from = Math.max(0.2f, x - 34 * s - 4.5f * (1 - e)), to = x - 12 * s;
            if (to - from < 0.3f) continue;
            m.streak(SOFT, false, from, 0.05f + cos(a) * q + 0.7f, z + sin(a) * q, to - from, 0, 0, 0.11f, alpha(AMBER_DEEP, 0), alpha(k % 2 == 0 ? AMBER : AMBER_DEEP, end * 0.75f));
        }
        float along = Math.min(len, x - 1.5f);
        for (int i = 0, n = m.some(9, 5); i < n; i++) {                                   // the ground ripped open under it: roots and splinters on both sides
            float f = (i + 0.4f) / n, rx = f * len, w = i % 2 == 0 ? 1 : -1, hi = smooth((along - rx) * 1.2f + 0.3f) * end;
            if (hi <= 0.03f) continue;
            beam(m, BARK, rx - 0.45f, -1.05f, w * 0.75f, rx + 0.25f, -1.0f + 0.75f * hi, w * 1.45f, 0.36f * hi, 0.2f * hi, 0.5f, end, false);
            beam(m, HEART, rx + 0.25f, -1.0f + 0.75f * hi, w * 1.45f, rx + 0.62f, -1.0f + 1.05f * hi, w * 1.8f, 0.2f * hi, 0.01f, 0.5f, end, false);
        }
        clods(m, len * 0.45f, -1, 0, 2.0f, 1.1f, clamp(t / 14), 8, 0.16f, 5);
        float hit = clamp((t - 4.5f) / (dur - 4.5f)), bx = len + 2.9f;                    // the blow lands
        if (hit > 0 && hit < 1) {
            splinters(m, bx, 0, z * 0.5f, 2.7f, hit, 18, 0.8f, -1, 11);
            leafBurst(m, bx, 0.2f, z * 0.5f, 2.6f, hit, 16, 0.2f, -1, 4);
            ripple(m, bx, 0.05f, z * 0.7f, 1, 0, 0, 2.3f, hit * 1.6f, AMBER_PALE);
            m.wave(bx - 0.2f, 0.05f, z * 0.7f, 1, 0, 0, 2.6f, hit, alpha(AMBER, 0.9f));
            m.wave(bx - 0.4f, -0.9f, 0, 0, 1, 0, 2.6f, hit, alpha(0xFFC89040, 0.8f));
        }
    }

    /** Acorn Barrage, in flight: a fat acorn, cap last, spinning, a brown and gold wake. */
    private void acornShot(MagicMesh m, float t, float dur, float len, float p, float e) {
        float s = p * 0.25f, born = smooth((t + 1.2f) / 3), x = mix(1.8f, len, e), end = 1 - smooth((t - dur + 2) / 2);
        PaintFigure.bend(0, 0, t * 0.9f, 0);
        figure(m, ACORN, x, 0.06f * sin(t * 1.3f), 0, s * born, PI / 2 + 0.18f * sin(t * 0.8f), -PI / 2, end);
        float from = Math.max(0.9f, x - 3.6f * p);
        if (x - from > 0.3f) {
            for (int o = 0; o < 3; o++) {                                                 // three blunt lines of speed, not a beam
                float oy = o == 0 ? 0.42f : -0.3f, oz = o == 0 ? 0 : o == 1 ? 0.44f : -0.44f;
                m.streak(RIBBON, false, from + 0.5f * o, oy * p, oz * p, x - 0.6f * p - from - 0.5f * o, 0, 0, 0.10f * p, alpha(SOIL1, 0), alpha(o == 0 ? AMBER : WOOD, 0.95f * end));
            }
        }
        for (int i = 0, n = m.some(5, 3); i < n; i++) { float f = frac(i * 0.41f + t * 0.1f), px = x - 0.8f - f * 3.2f * p; if (px > 0.9f) leaf(m, px, 0.55f * p * sin(i * 2.6f + f * 4), 0.55f * p * cos(i * 2.6f), 0.15f * p * (1 - f), i + t * 0.35f, i * 3 + t * 0.2f, end); }
        braid(m, x - 6 * s, t, dur, 1.25f, 0.22f, BARK, HEART, end);
        for (int k = 0; k < 2; k++) { float a = k * PI + t * 0.55f, q = 1.35f * born, cx = Math.max(1.9f, x - 0.9f); figure(m, ACORN, cx, cos(a) * q * 0.8f, sin(a) * q, s * 0.45f, PI / 2 + a, -PI / 2, end); }
        wake(m, t, dur, len, 10, 1.6f, 2, 4);
        if (t < 7) { ripple(m, 1.3f, 0, 0, 1, 0, 0, 2.0f, t / 7, AMBER); splinters(m, 1.4f, 0, 0, 1.8f, t / 7, 8, 0.4f, -2, 6); }
    }

    /** Branch Snap: a great oak bough swings across the cone and snaps off at its joint. */
    private void snap(MagicMesh m, float t, float dur, float len, float e) {
        float swing = smooth(t / 6.5f), broke = clamp((t - 6) / (dur - 6)), end = 1 - smooth((t - dur + 5) / 5), s = len / 54f;
        float yaw = mix(-1.15f, 0.62f, swing) + 0.06f * sin(broke * PI), ox = 1.9f, oz = 0.25f * (1 - swing) - 0.15f;
        PaintFigure.bend(1, 0, 1.25f * ease(broke * 3) * (1 - 0.2f * broke), -0.55f * broke);
        figure(m, BRANCH, ox, -0.6f, oz, s * (0.7f + 0.3f * smooth((t + 1) / 3)), yaw, 0, end);
        for (int k = 0; k < 3; k++) {                                                     // the air it cuts: three arcs behind the bough
            float trail = 1 - smooth((t - 6) / 5); if (trail <= 0.02f || swing <= 0.02f) break;
            float r = len * (0.55f + 0.22f * k), head = yaw, tail = Math.max(-1.25f, head - 1.3f);
            for (int i = 0; i <= 14; i++) { float f = i / 14f, a = mix(tail, head, f); m.point(ox + cos(a) * r, -0.3f + 0.12f * k, oz - sin(a) * r, (0.1f + 0.3f * f) * (k == 1 ? 1.5f : 1), alpha(k == 1 ? GREEN_PALE : GREEN, trail * f * f)); }
            m.blade(RIBBON, false, 1, 0, 0.15f, 1, 0.15f);
        }
        for (int i = 0, n = m.some(34, 14); i < n; i++) {                                  // leaves torn off it, thrown through the whole cone
            float born = 1.5f + 6 * rnd(i, 61), a = (t - born) / (dur - born); if (a <= 0 || a >= 1) continue;
            float ang = mix(-0.95f, 0.95f, rnd(i, 62)), d = len * (0.35f + 0.5f * rnd(i, 63)) + 1.6f * ease(a);
            leaf(m, ox + cos(ang) * d, -0.2f + 0.9f * (rnd(i, 64) - 0.3f) + 0.7f * a - 1.3f * a * a, -sin(ang) * d - 0.8f * a, 0.19f, i + t * 0.4f, i * 2 + t * 0.3f, 1 - smooth((a - 0.6f) / 0.4f));
        }
        if (broke > 0) {
            float bd = 24 * s, bx = ox + cos(yaw) * bd, bz = oz - sin(yaw) * bd;
            splinters(m, bx, -0.3f, bz, 2.2f, clamp(broke * 1.2f), 16, 0.75f, -1.1f, 23);
            if (broke < 0.4f) { m.light(bx, -0.2f, bz, 1.2f, AMBER, 1 - broke / 0.4f); ripple(m, bx, -0.2f, bz, cos(yaw), 0, -sin(yaw), 1.8f, broke / 0.4f, AMBER_PALE); }
        }
    }

    /** Sap Trap: a gob of amber is flung, bursts over the foe and holds him in a cone of thick sap with strands up to his chest. */
    private void sap(MagicMesh m, float t, float dur, float len) {
        float fly = Math.min(6, 2 + len * 0.25f), f = clamp(t / fly), end = 1 - smooth((t - dur + 9) / 9);
        FlowWet.dye(0xFF7A3200, 0xFFF29A10, 0xFFFFF6C0);
        if (t < fly + 2) {
            float x = mix(1.7f, len, f), y = 2.3f * sin(PI * f) - 0.1f * f;
            if (t < fly) FlowWet.glob(m, x, y, 0, len, 2.3f * PI * cos(PI * f), 0, 0.55f * smooth((t + 1.5f) / 3), 0.9f, t, 3, 12, 1);
            int n = 10; for (int i = 0; i < n; i++) { float g = f - (1 - i / (n - 1f)) * Math.min(f, 0.6f); X[i] = mix(1.7f, len, g); Y[i] = 2.3f * sin(PI * g) - 0.1f * g; Z[i] = 0.16f * sin(g * 17); W[i] = 0.02f + 0.17f * i / (n - 1f) * (1 - smooth((t - fly) / 2)); }
            FlowWet.rope(m, n, 6, 1);
            for (int i = 0, k = m.some(9, 5); i < k; i++) { float g = f * rnd(i, 71); FlowWet.glob(m, mix(1.7f, len, g), 2.3f * sin(PI * g) - 0.35f - 0.9f * clamp((t - g * fly) / 8), 0.6f * (rnd(i, 72) - 0.5f), 0, -1, 0, 0.09f, 0.9f, t, i, 6, 1 - smooth((t - fly) / 2)); }
        }
        if (t < 9) {                                                                       // the throw: gobs of it fly off his hand all round
            ripple(m, 1.3f, 0, 0, 1, 0, 0, 1.7f, t / 9, AMBER);
            for (int i = 0, k = m.some(9, 5); i < k; i++) { float g = i * TAU / k, q = 0.5f + 1.5f * ease(t / 9); FlowWet.glob(m, 1.4f + 1.4f * ease(t / 9), cos(g) * q * 0.8f, sin(g) * q, 1, cos(g), sin(g), 0.15f * (1 - smooth((t - 4) / 5)), 1.1f, t, i, 6, 1); }
        }
        if (t < fly) return;
        float a = t - fly, out = ease(a / 5), ground = -1.02f, hold = back(a / 8) * (1 - 0.5f * smooth((t - dur + 9) / 9));
        if (a < 12) FlowWet.crown(m, len, ground, 0, 0, 1, 0, 2.0f, 2.3f, a / 12, 9, 5, 1);
        for (int k = 0; k < 3; k++) {                                                     // the pool: flat lumps of it, three blocks across
            int n = k == 0 ? 7 : k == 1 ? 6 : 4;
            for (int i = 0; i < (k == 0 ? 1 : n); i++) {
                float g = i * TAU / n + k, q = k == 0 ? 0 : (k == 1 ? 1.35f : 0.75f) * out, r = (k == 0 ? 1.45f : 0.55f) * out * (0.8f + 0.3f * rnd(i + 9 * k, 73)) * end;
                pool(m, len + cos(g) * q, ground + 0.02f + 0.02f * k, sin(g) * q, r, k == 0 ? 0.24f : 0.20f, t, i + 9 * k);
            }
        }
        pool(m, len, ground + 0.05f, 0, 0.92f * back(a / 6) * end, 0.95f + 0.04f * sin(t * 0.2f), t, 41);              // a mound of it that swallows his legs
        for (int k = 0; k < 6; k++) {                                                     // strands drawn up out of the mound, thin in the middle, a fat drop at each end
            float g = k * TAU / 6 + 0.3f, rise = clamp((a - 1 - 0.4f * k) / 6); if (rise <= 0.03f || end <= 0.03f) continue;
            int n = 8; float top = k % 2 == 0 ? 2.5f : 1.75f;
            for (int i = 0; i < n; i++) { float h = rise * i / (n - 1f), q = mix(1.05f, k % 2 == 0 ? 0.62f : 0.95f, ease(h)), w = g + h * 0.7f + 0.08f * sin(t * 0.1f + k); X[i] = len + cos(w) * q; Y[i] = ground + 0.1f + top * h; Z[i] = sin(w) * q; W[i] = (0.24f - 0.17f * sin(PI * clamp(h * 0.9f))) * end * hold; }
            FlowWet.rope(m, n, 6, end);
            FlowWet.glob(m, X[n - 1], Y[n - 1], Z[n - 1], 0, -1, 0, 0.19f * end * hold, 0.7f, t, k, 8, end);
        }
        if (a > 2) {                                                                       // one band that cinches round his chest
            float q = mix(1.5f, 0.5f, back((a - 2) / 7)); int n = 17;
            for (int i = 0; i < n; i++) { float g = i * TAU / 16; X[i] = len + cos(g) * q; Y[i] = -0.02f + 0.16f * sin(g); Z[i] = sin(g) * q; W[i] = (0.12f + 0.04f * sin(g * 3 + t * 0.15f)) * end; }
            FlowWet.rope(m, n, 5, end);
        }
        for (int i = 0, n = m.some(6, 3); i < n; i++) { float g = frac(t * 0.05f + rnd(i, 75)), w = i * 2.4f; FlowWet.glob(m, len + cos(w) * 0.55f, 0.35f - 1.3f * g * g, sin(w) * 0.55f, 0, -1, 0, 0.085f * end * (1 - g * 0.4f), 1.2f, t, i, 6, end); }
        m.light(len, -0.5f, 0, 1.5f, AMBER, 0.35f * end);
    }
    /** A flat lump of sap lying on the ground. */
    private static void pool(MagicMesh m, float x, float y, float z, float r, float high, float t, int seed) {
        if (r < 0.04f) return;
        int n = m.some(11, 7);
        for (int row = 0; row <= 3; row++) for (int k = 0; k <= n; k++) {
            float a = TAU * (k % n) / n, q = row / 3f, wob = 1 + 0.17f * sin(a * 3 + seed * 1.9f) + 0.05f * sin(a * 2 + t * 0.12f), o = r * q * wob, h = high * r * (float) Math.sqrt(Math.max(0, 1 - q * q * q)) * 1.3f;
            float px = x + cos(a) * o, py = y + h, pz = z + sin(a) * o;
            m.node(px, py, pz, 0.4f, 0.4f, FlowWet.wet(m, px, py, pz, cos(a) * q * q, 1 - 0.6f * q * q, sin(a) * q * q, 1));
        }
        m.net(MOON, false, n + 1);
    }

    // ------------------------------------------------------------------ on the ground and around
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        PaintFigure.rest();
        switch (spell) {
            case 2: if (chant(m, t, dur, r)) return true; grove(m, t, dur, r); return true;
            case 3: if (chant(m, t, dur, r)) return true; holding(m, t, dur, r); return true;
            case 4: barkArmor(m, t, dur, r); return true;
            case 7: if (chant(m, t, dur, r)) return true; palisade(m, t, dur, r); return true;
            case 8: if (chant(m, t, dur, r)) return true; canopy(m, t, dur, r); return true;
            case 13: rooted(m, t, dur, r); return true;
            case 14: leafStorm(m, t, dur, r); return true;
            default: return false;
        }
    }

    /** The circle every cast opens under the caster arrives as the same shape as these zones: small growth rings, not a second grove. */
    private static boolean chant(MagicMesh m, float t, float dur, float r) {
        if (r >= 1.9f || dur > 23) return false;
        growth(m, 0, 0, 0, 1.5f, t * 0.05f, clamp(t / 8), 1 - smooth((t - dur + 7) / 7));
        return true;
    }

    /** Grove: young oaks shoot up all over the ground, roots arch round the rim and catch at the legs, sap light rises. */
    private void grove(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 10) / 10), sink = smooth((t - dur + 16) / 16);
        m.sign(CRACK, false, 0, 0.03f, 0, 0, 1, 0, r * 0.95f, 0.4f, alpha(0xFF2A1A0A, 0.85f * left * smooth(t / 6)));
        int trees = m.some(9, 6);
        for (int i = 0; i < trees; i++) {
            float a = i * 2.39996f + 0.5f, q = r * (0.26f + 0.66f * (float) Math.sqrt((i + 0.5f) / trees)), high = (1.9f + 1.5f * rnd(i, 81)) * (0.7f + 0.3f * Math.min(1.6f, r / 5.5f)), g = clamp((t - i * 1.1f) / 13);
            oak(m, cos(a) * q, -sink * high * 1.3f, sin(a) * q, high, g, t, i, left);
            if (g > 0 && g < 1) { clods(m, cos(a) * q, 0, sin(a) * q, 0.9f, 0.9f, g, 4, 0.13f, i * 3); }
            root(m, cos(a) * q, 0, sin(a) * q, a + PI + 0.7f, q * 0.55f, 0.45f, 0.5f * (i % 2 == 0 ? 1 : -1), 0.26f, ease((t - 6 - i) / 10) * (1 - sink), left, 5);
        }
        int arches = Math.max(8, m.some(Math.round(r * 2.6f), 10));
        for (int i = 0; i < arches; i++) {                                                // the rim: roots humping out of the earth, one after the other all round
            float a = i * TAU / arches, snag = 0.82f + 0.18f * sin(t * 0.3f + i * 2);
            root(m, cos(a) * r * 0.97f, 0, sin(a) * r * 0.97f, a + PI / 2 + 0.25f, r * TAU / arches * 1.15f, (0.55f + 0.35f * (i % 2)) * snag, i % 2 == 0 ? 0.3f : -0.3f, 0.30f, ease((t - i * 0.35f) / 8) * (1 - sink), left, 4);
        }
        for (int i = 0, n = m.some(18, 8); i < n; i++) { float a = i * 2.4f, q = r * (float) Math.sqrt(rnd(i, 82)), f = frac(t * 0.012f + rnd(i, 83)); leaf(m, cos(a + f) * q, 3.4f * (1 - f) + 0.05f, sin(a + f) * q, 0.18f, i + t * 0.15f, i * 2 + t * 0.1f, left * sin(PI * f)); }
        motes(m, 0, 0.1f, 0, r * 0.9f, 2.6f, 30, 0.17f, t, left * smooth(t / 20));
        float beat = (t % 20) / 20f; if (t > 10) m.wave(0, 0.08f, 0, 0, 1, 0, r, beat, alpha(0xFFC89A30, 0.45f * left));
    }

    /** Great Tree Rising, on the ground: it splits with light, then thick roots rear up round the rim and bend in to hold. */
    private void holding(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 12) / 12), sink = smooth((t - dur + 18) / 18);
        float open = ease(t / 9);
        m.sign(CRACK, false, 0, 0.04f, 0, 0, 1, 0, r * open, 1.1f, alpha(0xFF1E1206, 0.95f * left));
        if (t < 24) m.sign(CRACK, true, 0, 0.06f, 0, 0, 1, 0, r * open * 0.92f, 1.1f, alpha(AMBER, (1 - smooth((t - 10) / 14))));
        growth(m, 0, 0, 0, r * 0.62f, t * 0.02f, clamp(t / 12), 1 - smooth((t - 12) / 16));
        for (int i = 0, n = m.some(8, 6); i < n; i++) {
            float a = i * TAU / n + 0.3f, x = cos(a) * r * 0.86f, z = sin(a) * r * 0.86f, g = back((t - 10 - (i % 3)) / 8) * (1 - sink); if (g <= 0.03f) continue;
            float wr = 0.10f * sin(t * 0.25f + i * 2), hi = (2.3f + 0.6f * (i % 2)) * g, in = 1 + wr;
            float x1 = x * 1.02f, y1 = hi * 0.7f, z1 = z * 1.02f, x2 = x * (1 - 0.16f * g * in), y2 = hi, z2 = z * (1 - 0.16f * g * in), x3 = x * (1 - 0.34f * g * in), y3 = hi * 0.68f, z3 = z * (1 - 0.34f * g * in);
            beam(m, BARK, x, -0.2f, z, x1, y1, z1, 1.0f * g, 0.75f * g, a, left, false);
            beam(m, BARK, x1, y1, z1, x2, y2, z2, 0.75f * g, 0.55f * g, a, left, false);
            beam(m, BARK, x2, y2, z2, x3, y3, z3, 0.55f * g, 0.32f * g, a, left, false);
            beam(m, HEART, x3, y3, z3, x3 * 0.94f, y3 - 0.5f * g, z3 * 0.94f, 0.32f * g, 0.02f, a, left, false);
            root(m, x, 0, z, a + PI + 0.5f, r * 0.45f, 0.4f, 0.4f, 0.4f, g, left, 4);
            if (i % 2 == 0) leafBlock(m, x2, y2 + 0.25f, z2, 0.55f * g, a, left);
        }
        if (t >= 9 && t < 26) clods(m, 0, 0, 0, r * 0.95f, 1.8f, (t - 9) / 17, 18, 0.26f, 9);
    }

    /** Bark Armor: slabs of bark burst up, slam shut about the body, then ride round it at the hips until they shatter off. */
    private void barkArmor(MagicMesh m, float t, float dur, float r) {
        float shatter = clamp((t - dur + 12) / 12), in = smooth((t - 3) / 6), open = smooth((t - 14) / 10);
        int n = 5;
        for (int i = 0; i < n; i++) {
            float a = i * TAU / n + t * 0.028f * open + 0.35f, rise = back((t + 1 - i * 0.5f) / 7), q = mix(mix(1.75f, 0.62f, in), 1.28f, open) + 2.0f * ease(shatter);
            float y = mix(-0.6f, 0.55f, clamp(rise)) - 0.14f * open + 0.05f * sin(t * 0.09f + i * 2) - 1.0f * shatter * shatter, x = cos(a) * q, z = sin(a) * q, s = mix(0.062f, 0.052f, open) * (0.6f + 0.4f * clamp(rise)) * (1 - shatter);
            figure(m, PLATE, x, y, z, s, PI / 2 - a, 0.45f * shatter * (i % 2 == 0 ? 1 : -1), 1 - smooth((shatter - 0.6f) / 0.4f));
        }
        for (int i = 0; i < 6; i++) { float a = i * TAU / 6, g = ease((t - 1) / 8) * (1 - shatter); root(m, cos(a) * 1.55f, 0, sin(a) * 1.55f, a + PI + 0.35f, 1.0f, 0.3f, 0.2f, 0.22f, g, 1, 3); }
        float grown = back((t - 3) / 10) * (1 - smooth(shatter * 1.6f));
        for (int i = 0; i < 4; i++) {                                                     // four great ribs that climb from the ground and hook in over the shoulders
            float a = i * PI / 2 + PI / 4 + t * 0.012f * open, c = cos(a), sn = sin(a), g = grown * (1 + 0.02f * sin(t * 0.15f + i));
            if (g <= 0.03f) continue;
            float q0 = 1.6f, q1 = 1.8f, q2 = 1.6f, q3 = 1.2f, y1 = 0.95f * g, y2 = 1.85f * g, y3 = 2.15f * g;
            beam(m, BARK, c * q0, -0.15f, sn * q0, c * q1, y1, sn * q1, 0.44f * g, 0.36f * g, a, 1, false);
            beam(m, BARK, c * q1, y1, sn * q1, c * q2, y2, sn * q2, 0.36f * g, 0.27f * g, a, 1, false);
            beam(m, BARK, c * q2, y2, sn * q2, c * q3, y3, sn * q3, 0.27f * g, 0.18f * g, a, 1, false);
            beam(m, HEART, c * q3, y3, sn * q3, c * 0.98f, y3 - 0.3f, sn * 0.98f, 0.18f * g, 0.01f, a, 1, false);
            beam(m, HEART, c * q1, y1, sn * q1, c * 2.35f, y1 + 0.35f, sn * 2.35f, 0.2f * g, 0.01f, a, 1, false);                // a thorn out of each
            leafBlock(m, c * (q2 + 0.12f), y2 + 0.12f, sn * (q2 + 0.12f), 0.62f * g, a, 1);
            leafBlock(m, c * (q1 + 0.2f), y1 * 0.55f, sn * (q1 + 0.2f), 0.36f * g, a + 0.6f, 1);
            m.sprite(SOFT, false, c * (q1 - 0.05f), y1, sn * (q1 - 0.05f), 0.42f * g, 0, alpha(AMBER_DEEP, 0.6f));
            m.sprite(SPARK, true, c * (q1 - 0.05f), y1, sn * (q1 - 0.05f), 0.34f * g * (0.7f + 0.3f * sin(t * 0.2f + i * 1.7f)), 0.4f, AMBER_PALE);
        }
        growth(m, 0, 0, 0, 2.5f, -t * 0.01f, clamp(t / 12), 0.85f * (1 - shatter));
        if (t < 16) { clods(m, 0, 0, 0, 1.9f, 0.9f, t / 16, 12, 0.14f, 3); }
        if (t > 7 && t < 20) { float k = (t - 7) / 13; m.light(0, 0.8f, 0, 1.4f, AMBER, 0.55f * (1 - k)); m.wave(0, 0.75f, 0, 0, 1, 0, 2.3f, k, alpha(AMBER, 0.9f)); }
        for (int k = 0; k < 2; k++) {                                                     // thin seams of sap light that run between the slabs
            float left = (1 - smooth(shatter * 2)) * smooth((t - 8) / 6); if (left <= 0.02f) break;
            for (int i = 0; i <= 24; i++) { float f = i / 24f, a = f * TAU + t * (k == 0 ? 0.07f : -0.05f), q = mix(0.95f, 1.2f, open); m.point(cos(a) * q, (k == 0 ? 0.28f : 0.95f) + 0.09f * sin(a * 3 + t * 0.1f), sin(a) * q, 0.035f, alpha(AMBER, left * (0.25f + 0.75f * (float) Math.pow(0.5f + 0.5f * cos(a * 2 - t * 0.2f), 3)))); }
            m.ribbon(SOFT, false, 0, 0.5f);
        }
        motes(m, 0, 0.1f, 0, 1.2f, 1.4f, 10, 0.10f, t, smooth(t / 6) * (1 - shatter));
        if (shatter > 0) { splinters(m, 0, 0.7f, 0, 3.0f, shatter, 18, 0.5f, 0.02f, 31); leafBurst(m, 0, 0.8f, 0, 2.6f, shatter, 14, 0.17f, 0.05f, 8); }
    }

    /** Timber Wall, its foot and crown (+x is where the caster looks): sharpened tops over every trunk, buttress roots, sprigs of leaves. The trunks themselves are real logs. */
    private void palisade(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 10) / 10), g = back((t + 1) / 6);
        for (int w = -2; w <= 2; w++) {
            float z = w * 1.0f, late = back((t + 1 - Math.abs(w)) / 5), hi = (0.85f + 0.3f * ((w + 2) % 2)) * late * left;
            beam(m, BARK, 0, 3.0f, z, 0, 3.0f + 0.28f * clamp(late), z, 0.92f * left, 0.82f * left, 0, left, false);
            beam(m, HEART, 0, 3.0f + 0.28f * clamp(late), z, 0, 3.28f + hi, z, 0.8f * left, 0.04f, 0, left, false);
            for (int side = -1; side <= 1; side += 2) {                                    // roots that grip the foot, front and back
                float zz = z + 0.28f * side * (w % 2 == 0 ? 1 : -1);
                beam(m, BARK, side * 0.5f, 1.05f * g, z, side * (1.05f + 0.15f * (w & 1)), 0.42f * g, zz, 0.36f * left, 0.3f * left, 0.6f, left, false);
                beam(m, BARK, side * (1.05f + 0.15f * (w & 1)), 0.42f * g, zz, side * (1.75f + 0.3f * ((w + side) & 1)), -0.1f, zz + 0.2f * side, 0.3f * left, 0.07f, 0.6f, left, false);
            }
        }
        for (int i = 0; i < 6; i++) {                                                      // sprigs: a twig and a tuft of leaves out of the sides and the top
            float a = (i - 2.5f) * 1.0f, side = i % 2 == 0 ? 1 : -1, y = i % 3 == 0 ? 3.05f : 2.1f + 0.35f * (i % 3), grow = back((t - 4 - i) / 7) * left; if (grow <= 0.03f) continue;
            beam(m, BARK, side * 0.45f, y - 0.25f, a, side * (0.45f + 0.45f * grow), y + 0.05f, a, 0.16f, 0.1f, 0, left, false);
            leafBlock(m, side * (0.55f + 0.45f * grow), y + 0.2f, a, 0.55f * grow, i, left);
        }
        for (int w = -1; w <= 1; w += 2) leafBlock(m, 0, 2.7f, w * 2.75f, 0.6f * clamp(g) * left, 0.2f * w, left);
        if (t < 18) { float k = t / 18; for (int w = -2; w <= 2; w++) clods(m, 0, 0, w, 1.3f, 1.6f, k, 4, 0.2f, w * 5 + 17); dust(m, 0, 0, 0, 3.4f, k, 14); }
        motes(m, 0, 0.1f, 0, 2.6f, 3.4f, 9, 0.11f, t, left);
    }

    /** Verdant Canopy: four leaning trunks grow at the rim and roof the ground with leaf blocks, open in the middle; sap drips and light falls through. */
    private void canopy(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 14) / 14), sink = smooth((t - dur + 20) / 20), high = 3.8f + 0.2f * r, g = ease((t + 1) / 16) * (1 - 0.6f * sink);
        for (int k = 0; k < 4; k++) {
            float a = k * PI / 2 + PI / 4, x = cos(a) * r * 0.92f, z = sin(a) * r * 0.92f, w = 0.45f + 0.035f * r;
            float mx = x * 0.93f, mz = z * 0.93f, my = high * 0.62f * g, tx = x * 0.70f, tz = z * 0.70f, ty = high * g;
            beam(m, BARK, x, -0.2f, z, mx, my, mz, w * 1.3f, w, a, left, false);
            beam(m, BARK, mx, my, mz, tx, ty, tz, w, w * 0.7f, a, left, false);
            beam(m, BARK, tx, ty, tz, x * 0.38f, (high + 0.5f) * g, z * 0.38f, w * 0.7f, w * 0.3f, a, left, false);
            for (int s = -1; s <= 1; s += 2) beam(m, BARK, mx, my + 0.5f * s * g, mz, cos(a + s * 0.62f) * r * 0.82f, ty + 0.25f * s, sin(a + s * 0.62f) * r * 0.82f, w * 0.55f, w * 0.25f, a, left * smooth((g - 0.4f) * 3), false);
            for (int s = -1; s <= 1; s += 2) root(m, x, 0, z, a + s * 1.1f, r * 0.24f, 0.4f, 0.2f, w * 0.8f, g, left, 3);
        }
        float block = 0.9f + 0.09f * r;
        int rim = m.some(22, 14);
        for (int i = 0; i < rim; i++) {                                                    // the roof: a broken ring of leaf blocks, two thick in places
            float a = i * TAU / rim, q = r * (0.80f + 0.12f * sin(i * 2.7f)), grow = back((t - 8 - (i % 5) * 1.5f) / 9) * left * (1 - sink); if (grow <= 0.03f) continue;
            float y = high + 0.25f * sin(i * 1.9f) + 0.06f * sin(t * 0.07f + i);
            leafBlock(m, cos(a) * q, y, sin(a) * q, block * (0.85f + 0.4f * rnd(i, 91)) * grow, a, left);
            if (i % 2 == 0) leafBlock(m, cos(a + 0.12f) * q * 0.78f, y + 0.35f, sin(a + 0.12f) * q * 0.78f, block * 0.75f * grow, a + 0.5f, left);
            if (i % 3 == 0) leafBlock(m, cos(a) * q * 0.9f, y + block * 0.62f, sin(a) * q * 0.9f, block * 0.6f * grow, a + 0.9f, left);
        }
        for (int i = 0, n = m.some(9, 5); i < n; i++) { float a = i * 2.39996f, q = r * (0.12f + 0.45f * rnd(i, 92)), grow = back((t - 12 - i) / 9) * left * (1 - sink); if (grow > 0.03f) leafBlock(m, cos(a) * q, high + 0.6f + 0.2f * sin(i * 3f), sin(a) * q, block * 0.55f * grow, a, left); }
        float lit = smooth((t - 14) / 12) * (1 - sink);
        for (int i = 0, n = m.some(16, 8); i < n; i++) {                                   // amber drops that fall from the leaves and mend, leaves that drift
            float a = i * 2.4f, q = r * (0.15f + 0.75f * (float) Math.sqrt(rnd(i, 93))), f = frac(t * 0.020f * (0.8f + 0.4f * rnd(i, 94)) + rnd(i, 95)), x = cos(a) * q, z = sin(a) * q, y = (high - 0.4f) * (1 - f * f);
            if (i % 2 == 0) { m.streak(SOFT, false, x, y + 0.45f, z, 0, -0.45f, 0, 0.09f, alpha(AMBER_DEEP, 0), alpha(AMBER_DEEP, lit)); m.sprite(SPARK, true, x, y, z, 0.20f, 0, alpha(AMBER, lit)); if (f > 0.9f) m.wave(x, 0.06f, z, 0, 1, 0, 0.8f, (f - 0.9f) * 10, alpha(AMBER, 0.9f * lit)); }
            else leaf(m, x + 0.3f * sin(t * 0.1f + i), y + 0.1f, z, 0.17f, i + t * 0.12f, i * 2 + t * 0.09f, lit);
        }
        motes(m, 0, 0.05f, 0, r * 0.85f, 2.0f, 22, 0.14f, t, lit);
        growth(m, 0, 0, 0, r * 0.9f, t * 0.008f, clamp(t / 18), 0.7f * left);
    }

    /** Rooted Stance: the caster's feet become the foot of an old tree: a collar of bark slabs, great roots gripping the ground, thorns pointing out. */
    private void rooted(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 10) / 10), g = back((t + 1) / 8) * (1 - smooth((t - dur + 14) / 14) * 0.7f), k = r / 1.6f;
        for (int i = 0; i < 7; i++) {
            float a = i * TAU / 7 + 0.2f, c = cos(a), s = sin(a), late = back((t + 1 - (i % 3)) / 8) * g;
            float x0 = c * 0.40f * k, z0 = s * 0.40f * k, x1 = c * 1.0f * k, z1 = s * 1.0f * k, b = a + (i % 2 == 0 ? 0.28f : -0.28f), x2 = cos(b) * 1.75f * k, z2 = sin(b) * 1.75f * k, x3 = cos(a) * 2.55f * k, z3 = sin(a) * 2.55f * k;
            beam(m, BARK, x0, 0.95f * late, z0, x1, 0.36f * late, z1, 0.34f * k * left, 0.33f * k * left, 0.5f, left, false);
            beam(m, BARK, x1, 0.36f * late, z1, x2, 0.20f * clamp(late), z2, 0.33f * k * left, 0.22f * k * left, 0.5f, left, false);
            beam(m, BARK, x2, 0.20f * clamp(late), z2, x3, -0.05f, z3, 0.22f * k * left, 0.08f, 0.5f, left, false);
            float prick = 1 + 0.12f * sin(t * 0.22f + i * 2.2f);
            beam(m, HEART, x1, 0.40f * late, z1, c * 1.5f * k * prick, (0.95f + 0.12f * (i % 2)) * late * prick, s * 1.5f * k * prick, 0.17f * left, 0.01f, a, left, false);
            beam(m, HEART, x2, 0.24f * late, z2, x2 * 1.2f - s * 0.3f, 0.66f * late, z2 * 1.2f + c * 0.3f, 0.12f * left, 0.01f, a, left, false);
        }
        for (int i = 0; i < 9; i++) {                                                      // the collar: slabs of bark to the knee, ragged at the top
            float a = i * TAU / 9 + 0.55f, c = cos(a), s = sin(a), hi = (0.62f + 0.34f * ((i * 5) % 3) * 0.5f) * clamp(g);
            beam(m, BARK, c * 0.70f * k, -0.1f, s * 0.70f * k, c * 0.54f * k, hi, s * 0.54f * k, 0.36f * left, 0.26f * left, -a, left, true);
        }
        growth(m, 0, 0, 0, r * 1.45f, 0.3f, clamp(t / 12), 0.85f * left);
        float beat = (t % 40) / 40f; if (beat < 0.5f) m.wave(0, 0.1f, 0, 0, 1, 0, r * 1.7f, beat * 2, alpha(AMBER, 0.6f * left));
        if (t < 16) { clods(m, 0, 0, 0, r * 1.3f, 0.8f, t / 16, 10, 0.13f, 13); dust(m, 0, 0, 0, r * 1.5f, t / 16, 10); }
        for (int i = 0, n = m.some(6, 3); i < n; i++) { float f = frac(t * 0.011f + rnd(i, 97)), a = i * 2.4f + f * 3; leaf(m, cos(a) * r * 0.9f, 1.7f * (1 - f), sin(a) * r * 0.9f, 0.14f, i + t * 0.1f, i + t * 0.13f, left * sin(PI * f) * smooth(t / 10)); }
    }

    /** Whirling Leaf Storm: thick streams of oak leaves and twigs wheel round the caster out to six blocks, a new gust each second. */
    private void leafStorm(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 10) / 10), in = ease((t + 2) / 14);
        int streams = 6, each = m.some(36, 12);
        for (int k = 0; k < streams; k++) {
            float q = r * (0.40f + 0.58f * ((k * 2) % streams) / (streams - 1f)) * (0.35f + 0.65f * in), base = 0.3f + ((k * 2) % streams) * (0.12f + 0.055f * r), speed = 0.34f - 0.022f * k, head = k * 2.4f + t * speed;
            for (int o = 0; o < 2; o++) {                                                 // the wind itself: a dark green band with a pale edge
                for (int i = 0; i <= 16; i++) { float f = i / 16f, a = head - (1 - f) * 2.2f, qq = q * (1 + 0.06f * sin(a * 3 + k)); m.point(cos(a) * qq, base + 0.35f * sin(a * 1.3f + k) + 0.12f * o, sin(a) * qq, (o == 0 ? 0.20f : 0.045f) * f * (0.5f + 0.5f * r / 6), alpha(o == 0 ? GREEN_DARK : GREEN_PALE, left * f * (o == 0 ? 0.5f : 0.9f))); }
                m.blade(RIBBON, false, 1, -t * 0.12f, 0, 1, 0);
            }
            for (int i = 0; i < each; i++) {
                float f = i / (float) each, a = head - f * 2.6f + 0.1f * rnd(i + k * 40, 98), qq = q + (rnd(i + k * 40, 99) - 0.5f) * 1.2f * (0.3f + f), y = base + 0.35f * sin(a * 1.3f + k) + (rnd(i + k * 40, 100) - 0.5f) * 0.9f * (0.3f + f);
                leaf(m, cos(a) * qq, Math.max(0.05f, y), sin(a) * qq, 0.25f * (1 - 0.55f * f) * (0.6f + 0.4f * in), a * 2 + i + t * 0.3f, i * 1.7f + t * 0.5f, left * (1 - smooth((f - 0.75f) / 0.25f)));
            }
            leafBlock(m, cos(head) * q, base + 0.35f * sin(head * 1.3f + k), sin(head) * q, 0.42f * in * left, head, left);
        }
        for (int i = 0; i < 6; i++) { float a = i * TAU / 6 + t * 0.27f, q = r * (0.62f + 0.22f * (i % 2)) * in, y = 0.3f + 0.8f * frac(i * 0.37f + t * 0.013f); beam(m, BARK, cos(a) * q, y, sin(a) * q, cos(a + 0.2f) * q, y + 0.15f, sin(a + 0.2f) * q, 0.14f * left, 0.05f, a, left, false); }
        float beat = (t % 20) / 14f; if (beat < 1) m.wave(0, 0.12f, 0, 0, 1, 0, r, beat, alpha(0xFF8AC040, 0.75f * left));
        dust(m, 0, 0, 0, r * 0.8f, frac(t / 20f), 10);
    }

    // ------------------------------------------------------------------ hits
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        PaintFigure.rest();
        float e = clamp(t / dur);
        switch (spell) {
            case 0: shatterHit(m, t, p, e); return true;
            case 3: greatTree(m, t, dur, p, e); return true;
            case 5: summon(m, t, p, e); return true;
            case 6: thornSapling(m, t, dur, p, e); return true;
            case 7: shove(m, t, p, e); return true;
            case 10: acornCrack(m, t, p, e); return true;
            default: return false;
        }
    }

    /** Splinter Shot lands: the shaft bursts into long spears of wood that stab out every way. */
    private void shatterHit(MagicMesh m, float t, float p, float e) {
        float gone = 1 - smooth((e - 0.65f) / 0.35f), out = back(t / 4), R = Math.max(2.6f, 3.9f * p), k = R / 2.5f;
        for (int i = 0, n = m.some(16, 10); i < n; i++) {                                   // the crown of splinters that stays standing a moment
            float dx = way(i, n, 0), dy = way(i, n, 1) * 0.8f + 0.35f, dz = way(i, n, 2), l = R * (0.6f + 0.45f * rnd(i, 101)) * out, fly = 0.35f * R * smooth((e - 0.4f) / 0.6f);
            float x = dx * fly, y = dy * fly, z = dz * fly;
            beam(m, i % 4 == 0 ? BARK : HEART, x + dx * l * 0.18f, y + dy * l * 0.18f, z + dz * l * 0.18f, x + dx * l, Math.max(-0.95f, y + dy * l), z + dz * l, 0.34f * k * gone, 0.01f, i, gone, false);
        }
        if (e < 0.35f) { m.light(0, 0, 0, R * 0.8f, AMBER, 1 - e / 0.35f); ripple(m, 0, 0, 0, m.eye(0), m.eye(1), m.eye(2), R * 1.2f, e / 0.35f, AMBER_PALE); }
        splinters(m, 0, 0, 0, R * 1.35f, e, 14, 0.65f * k, -0.95f, 103);
        leafBurst(m, 0, 0.5f, 0, R, e, 10, 0.2f * k, -0.95f, 104);
        for (int i = 0; i < 6; i++) { float a = i * TAU / 6 + 0.4f, d = R * 0.7f * ease(e * 1.8f); figure(m, CHIP, cos(a) * d, 0.3f * p + 1.1f * p * e - 2.2f * p * e * e + 0.3f * sin(i * 2f), sin(a) * d, 0.11f * k * gone, a + e * 9, e * 8 + i, gone); }
        dust(m, 0, -0.95f, 0, R, e, 8);
    }

    /** Great Tree Rising: a trunk wider than a doorway tears up out of the ground, throws its boughs out and crowns itself, then sinks. */
    private void greatTree(MagicMesh m, float t, float dur, float p, float e) {
        float k = p / 3f, ground = -1.0f, up = back((t + 1.5f) / 9), sink = smooth((e - 0.74f) / 0.26f), left = 1 - smooth((e - 0.86f) / 0.14f), drop = ground - sink * 8.5f * k;
        float h1 = drop + 3.2f * k * up, h2 = drop + 6.0f * k * up, h3 = drop + 8.2f * k * up;
        float cut = Math.max(ground - 0.2f, drop);
        if (h1 > ground) beam(m, BARK, 0, cut, 0, 0.15f * k, h1, 0, 2.9f * k, 2.2f * k, 0.3f, left, false);
        if (h2 > ground) beam(m, BARK, 0.15f * k, Math.max(ground, h1), 0, -0.1f * k, h2, 0.1f * k, 2.2f * k, 1.7f * k, 0.55f, left, false);
        if (h3 > ground) beam(m, BARK, -0.1f * k, Math.max(ground, h2), 0.1f * k, 0, h3, 0, 1.7f * k, 1.2f * k, 0.3f, left, true);
        for (int i = 0; i < 4; i++) { float a = i * PI / 2 + 0.55f, r0 = 1.4f * k, g = clamp(up) * (1 - sink); if (g > 0.03f) beam(m, HEART, cos(a) * r0, ground, sin(a) * r0, cos(a) * r0 * 0.66f, ground + 4.6f * k * g, sin(a) * r0 * 0.66f, 0.3f * k * left, 0.02f, a, left, false); }        // pale splits up the bark
        for (int i = 0, n = m.some(7, 5); i < n; i++) {                                    // buttress roots that heave the ground away
            float a = i * TAU / n + 0.2f, g = back((t - 0.5f * i % 3) / 8) * (1 - sink);
            float x1 = cos(a) * 2.3f * k, z1 = sin(a) * 2.3f * k, x2 = cos(a + 0.2f) * 3.8f * k, z2 = sin(a + 0.2f) * 3.8f * k;
            beam(m, BARK, cos(a) * 1.0f * k, ground + 2.4f * k * g, sin(a) * 1.0f * k, x1, ground + 0.9f * k * g, z1, 1.1f * k * g, 0.75f * k * g, a, left, false);
            beam(m, BARK, x1, ground + 0.9f * k * g, z1, x2, ground - 0.15f, z2, 0.75f * k * g, 0.2f * k * g, a, left, true);
        }
        float br = back((t - 4) / 9) * (1 - sink), crown = back((t - 6) / 10) * (1 - sink);
        for (int i = 0; i < 5; i++) {
            float a = i * TAU / 5 + 0.9f, y0 = Math.max(ground, drop + (5.0f + 0.5f * (i % 3)) * k * up), q = 3.3f * k * br, y1 = y0 + (1.5f + 0.3f * (i % 2)) * k * br;
            if (br > 0.03f) { beam(m, BARK, cos(a) * 0.5f * k, y0, sin(a) * 0.5f * k, cos(a) * q, y1, sin(a) * q, 0.8f * k, 0.3f * k, a, left, false); }
            leafBlock(m, cos(a) * q, y1 + 0.4f * k, sin(a) * q, 2.0f * k * crown, a, left);
            leafBlock(m, cos(a + 0.65f) * q * 0.62f, y1 + 1.2f * k, sin(a + 0.65f) * q * 0.62f, 1.6f * k * crown, a + 0.5f, left);
        }
        leafBlock(m, 0, Math.max(ground, h3) + 0.7f * k, 0, 2.6f * k * crown, 0.3f, left);
        leafBlock(m, 0.5f * k, Math.max(ground, h3) + 2.0f * k, -0.3f * k, 1.5f * k * crown, 0.9f, left);
        clods(m, 0, ground, 0, 6.0f * k, 4.5f * k, clamp(t / 24), 24, 0.42f * k, 41);
        dust(m, 0, ground, 0, 6.5f * k, clamp(t / 28), 16);
        if (e < 0.4f) { m.wave(0, ground + 0.15f, 0, 0, 1, 0, 6.5f * k, e / 0.4f, alpha(AMBER, 1)); m.light(0, ground + 1.0f, 0, 3.5f * k, AMBER, 0.55f * (1 - e / 0.4f)); }
        for (int i = 0, n = m.some(26, 10); i < n; i++) { float f = clamp((t - 9 - 6 * rnd(i, 111)) / (dur - 16)), a = i * 2.4f, q = 4.2f * k * (float) Math.sqrt(rnd(i, 112)); if (f > 0 && f < 1) leaf(m, cos(a) * q + 0.5f * sin(f * 9 + i), ground + 7.5f * k * (1 - f * f), sin(a) * q, 0.28f * k, i + f * 12, i * 2 + f * 9, 1 - smooth((f - 0.8f) / 0.2f)); }
    }

    /** Heartwood Guardian wakes: square growth rings light the ground, roots cradle up round the spot, the amber heart climbs into the treant. */
    private void summon(MagicMesh m, float t, float p, float e) {
        float k = p / 1.3f, ground = -1.0f, left = 1 - smooth((e - 0.82f) / 0.18f), sink = smooth((e - 0.68f) / 0.32f);
        growth(m, 0, ground, 0, 2.9f * k, t * 0.03f, clamp(t / 12), left);
        for (int i = 0, n = m.some(8, 6); i < n; i++) {
            float a = i * TAU / n + 0.4f, g = back((t + 1 - (i % 2) * 2) / 10) * (1 - sink); if (g <= 0.03f) continue;
            float tw = a + 0.5f * g, x0 = cos(a) * 2.5f * k, z0 = sin(a) * 2.5f * k, x1 = cos(tw) * 2.25f * k, z1 = sin(tw) * 2.25f * k, x2 = cos(tw + 0.3f) * 1.45f * k, z2 = sin(tw + 0.3f) * 1.45f * k, h = (i % 2 == 0 ? 3.0f : 2.0f) * k * g;
            beam(m, BARK, x0, ground - 0.2f, z0, x1, ground + h * 0.7f, z1, 0.65f * k * g, 0.45f * k * g, a, left, false);
            beam(m, BARK, x1, ground + h * 0.7f, z1, x2, ground + h, z2, 0.45f * k * g, 0.24f * k * g, a, left, false);
            beam(m, HEART, x2, ground + h, z2, cos(tw + 0.5f) * 0.85f * k, ground + h + 0.3f * g, sin(tw + 0.5f) * 0.85f * k, 0.24f * k * g, 0.02f, a, left, false);
            if (i % 2 == 0) leafBlock(m, x1 * 1.06f, ground + h * 0.75f, z1 * 1.06f, 0.6f * k * g, a, left);
        }
        float heart = smooth(t / 14), hy = ground + 0.3f + 2.1f * k * heart, hot = 1 - smooth((e - 0.55f) / 0.25f);
        if (hot > 0.02f) {
            float s = 0.55f * k * back((t + 1) / 6) * hot;
            beam(m, SAPW, 0, hy - s / 2, 0, 0, hy + s / 2, 0, s, s, t * 0.25f, 1, true);
            m.halo(0, hy, 0, s, s * 3.2f, alpha(AMBER, 0.6f * hot)); m.sprite(SPARK, true, 0, hy, 0, s * 2.6f, t * 0.1f, alpha(AMBER_PALE, hot));
        }
        for (int i = 0, n = m.some(34, 14); i < n; i++) { float f = clamp((t - 8 * rnd(i, 121)) / 26), a = i * 2.4f + f * 5, q = (2.4f - 1.0f * f + 0.6f * rnd(i, 122)) * k; if (f > 0 && f < 1) leaf(m, cos(a) * q, ground + 4.6f * k * f, sin(a) * q, 0.2f * k, a * 2, i + t * 0.4f, sin(PI * f)); }
        clods(m, 0, ground, 0, 3.2f * k, 2.0f * k, clamp(t / 22), 16, 0.28f * k, 51);
        dust(m, 0, ground, 0, 3.6f * k, clamp(t / 26), 12);
        if (e < 0.45f) m.wave(0, ground + 0.1f, 0, 0, 1, 0, 3.8f * k, e / 0.45f, alpha(AMBER, 1));
    }

    /** A seed lands: a sapling of thorns unfolds out of it, its arms clawing outward, and spikes break the ground round it. */
    private void thornSapling(MagicMesh m, float t, float dur, float p, float e) {
        float ground = -1.0f, g = back((t + 1.5f) / 6), sink = smooth((e - 0.75f) / 0.25f), R = Math.max(2.9f, 4.6f * p);
        p = R / 2.1f;
        float s = 0.12f * p;
        for (int k = 0; k < 4; k++) {                                                      // the arms start folded up and fall open
            float fold = 1.0f * (1 - ease((t - 1) / 7)) - 0.08f * sin(t * 0.35f + k);
            PaintFigure.bend(1 + k, k == 1 ? -fold : k == 3 ? fold : 0, 0, k == 0 ? fold : k == 2 ? -fold : 0);
        }
        SPROUT.draw(m, 0, ground - sink * 2.2f * p, 0, s * (0.35f + 0.65f * g), 0.7f, 0, ground - 0.2f, 99, 0.15f, tone(1, 1 - smooth((e - 0.9f) / 0.1f)));
        for (int i = 0, n = m.some(9, 6); i < n; i++) {
            float a = i * TAU / n + 1.1f, late = back((t - 1 - (i % 3)) / 6) * (1 - sink), q = R * (0.78f + 0.16f * (i % 2)); if (late <= 0.03f) continue;
            beam(m, BARK, cos(a) * q * 0.82f, ground - 0.1f, sin(a) * q * 0.82f, cos(a) * q, ground + 0.55f * p * late, sin(a) * q, 0.3f * p * late, 0.18f * p * late, a, 1, false);
            beam(m, HEART, cos(a) * q, ground + 0.55f * p * late, sin(a) * q, cos(a) * q * 1.14f, ground + 1.15f * p * late, sin(a) * q * 1.14f, 0.18f * p * late, 0.01f, a, 1, false);
            root(m, 0, ground, 0, a, q * 0.8f, 0.18f * p, 0.3f * p, 0.2f * p, late, 1, 3);
        }
        float tuft = back((t - 3) / 7) * (1 - sink);                                        // and a young crown on top of it
        if (tuft > 0.03f) { beam(m, BARK, 0, ground, 0, 0.1f, ground + 2.7f * p * tuft, 0, 0.3f * p, 0.16f * p, 0.4f, 1, false); leafBlock(m, 0.1f, ground + 3.0f * p * tuft, 0, 1.0f * p * tuft, 0.7f, 1); leafBlock(m, 0.55f * p, ground + 2.5f * p * tuft, 0.3f * p, 0.55f * p * tuft, 0.2f, 1); }
        leafBurst(m, 0, ground + 1.6f, 0, R, clamp(t / (dur * 0.9f)), 12, 0.21f, ground, 131);
        if (t < 10) { m.wave(0, ground + 0.08f, 0, 0, 1, 0, R, t / 10, alpha(0xFF8CC83C, 1)); clods(m, 0, ground, 0, R * 0.8f, 1.2f * p, t / 10, 7, 0.15f * p, 61); m.light(0, ground + 0.8f, 0, 1.3f * p, 0xFF9AD040, 0.45f * (1 - t / 10)); }
    }

    /** Timber Wall throws them back (+x is where the caster looks): a bow of earth and splinters runs forward from the trunks. */
    private void shove(MagicMesh m, float t, float p, float e) {
        float ground = -1.0f, out = ease(e * 1.2f), gone = 1 - smooth((e - 0.6f) / 0.4f);
        for (int i = 0, n = m.some(13, 8); i < n; i++) {
            float a = (i / (n - 1f) - 0.5f) * 2.2f, q = 0.6f + 3.4f * out, x = cos(a) * q, z = sin(a) * q * 1.25f, hi = (1.3f + 1.4f * rnd(i, 141)) * sin(PI * clamp(e * 1.1f + 0.08f)) * gone;
            beam(m, i % 3 == 0 ? HEART : BARK, x - 0.3f, ground - 0.1f, z, x + 0.35f, ground + hi, z * 1.04f, 0.34f * gone, 0.02f, a, gone, false);
        }
        for (int o = 0; o < 2; o++) {
            for (int i = 0; i <= 16; i++) { float a = (i / 16f - 0.5f) * 2.4f, q = 0.8f + 3.6f * out; m.point(cos(a) * q, ground + 0.25f + 0.5f * o, sin(a) * q * 1.25f, (o == 0 ? 0.55f : 0.22f) * sin(PI * i / 16f), alpha(o == 0 ? DUST : SOIL1, gone * 0.7f)); }
            m.blade(SOFT, false, 2, -e * 2, 0.3f, 1, 0);
        }
        for (int i = 0, n = m.some(12, 6); i < n; i++) { float a = (rnd(i, 142) - 0.5f) * 2.2f, q = 4.6f * ease(e) * (0.45f + 0.55f * rnd(i, 143)); rock(m, cos(a) * q, ground + 3.0f * e * (1 - e) * (0.5f + rnd(i, 144)), sin(a) * q, 0.2f * gone, e * 9 + i, SOIL0, SOIL1); }
        leafBurst(m, 1.4f, 0.6f, 0, 3.0f, e, 12, 0.19f, ground, 145);
    }

    /** An acorn strikes: it cracks, the cap leaps off, the shell flies, a hard knock. */
    private void acornCrack(MagicMesh m, float t, float p, float e) {
        float gone = 1 - smooth((e - 0.65f) / 0.35f), R = Math.max(3.1f, 7.5f * p), out = ease(e * 2.2f);
        p = R / 2.2f;
        for (int i = 0, n = m.some(7, 5); i < n; i++) {                                     // great splinters of shell that stab up past the head
            float a = i * TAU / n + 0.5f, q = 0.35f + 0.9f * out, hi = (2.0f + 1.1f * (i % 2)) * p * back(t / 4) * gone;
            beam(m, i % 2 == 0 ? HEART : BARK, cos(a) * q * 0.4f, -0.9f, sin(a) * q * 0.4f, cos(a) * q, -0.9f + hi, sin(a) * q, 0.4f * p * gone, 0.02f, a, gone, false);
        }
        figure(m, CAP, 0.6f * p * out, 2.2f * p * out - 2.6f * p * e * e, 0.5f * p * out, 0.11f * p * gone, e * 5, e * 11, gone);
        for (int k = -1; k <= 1; k += 2) {                                                 // the two halves of the shell
            float x = k * (0.15f + 1.2f * out) * p, y = 0.25f * p - 1.8f * p * e * e, tilt = k * (0.3f + 1.9f * e);
            beam(m, HEART, x - sin(tilt) * 0.3f * p, y - cos(tilt) * 0.45f * p, 0, x + sin(tilt) * 0.3f * p, y + cos(tilt) * 0.45f * p, 0, 1.0f * p * gone, 0.55f * p * gone, k, gone, true);
        }
        if (e < 0.5f) {
            float f = e / 0.5f;
            for (int i = 0; i < 8; i++) { float a = i * PI / 4 + 0.2f, r0 = R * (0.25f + 0.75f * ease(f)), r1 = r0 + R * 0.45f * (1 - f); m.facing(0, 0, 0, AX); float dx = AX[3] * cos(a) + AX[6] * sin(a), dy = AX[4] * cos(a) + AX[7] * sin(a), dz = AX[5] * cos(a) + AX[8] * sin(a);
                m.streak(RIBBON, false, dx * r0, dy * r0, dz * r0, dx * (r1 - r0), dy * (r1 - r0), dz * (r1 - r0), 0.14f * p * (1 - f), alpha(i % 2 == 0 ? AMBER : WOOD, 1 - f), alpha(AMBER_PALE, 1 - f * f)); }
            m.light(0, 0, 0, R * 0.55f, AMBER, 1 - f);
        }
        splinters(m, 0, 0, 0, R, e, 11, 0.6f * p, -0.95f, 151);
        if (e < 0.6f) m.wave(0, -0.9f, 0, 0, 1, 0, R, e / 0.6f, alpha(AMBER, 0.9f));
        leafBurst(m, 0, 0.8f, 0, R, e, 9, 0.22f * p, -0.95f, 152);
        dust(m, 0, -0.95f, 0, R * 0.9f, e, 7);
    }
}
