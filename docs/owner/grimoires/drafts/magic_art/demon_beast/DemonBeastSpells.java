package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Demon Beast Magic, one drawing for every spell: black-violet underworld beasts with crimson manes, bone fangs and a third eye; black flames with crimson edges; saw-toothed shocks; eyes that open. */
final class DemonBeastSpells extends MagicArt {
    private static final String[] PAGES = {"demon_beast_strike", "chimera_claw_rend", "demon_porcupine_stingers", "chimeras_roar", "chimera_fang_lunge", "terror_howl", "horned_spirit_rush",
            "chimera_hunting_ground", "demon_beast_mantle", "underworld_hide", "hydras_many_heads", "hydras_regrowth", "chimera_tail_lash", "cerberus_triple_bite", "underworld_stampede"};
    private static final int STRIKE = 0, CLAW = 1, STING = 2, ROAR = 3, FANG = 4, HOWL = 5, RUSH = 6, HUNT = 7, MANTLE = 8, HIDE = 9, HEADS = 10, REGROW = 11, LASH = 12, CERB = 13, STAMP = 14;
    private static final int KIT = NAMES.length - 1;
    private static final PaintFigure HOUND = fig("hound"), ELK = fig("elk"), BOAR = fig("boar"), LION = fig("lion"), MAW = fig("maw"), PAW = fig("paw"), DOG = fig("cerberus"), PIG = fig("porcupine"),
            SNAKE = fig("serpent"), HYDRA = fig("hydra"), PELT = fig("pelt"), SCUTE = fig("scute");
    private static PaintFigure fig(String n) { return new PaintFigure("demon_beast_" + n, KIT); }

    private static final int INK = 0xFF08030E, NIGHT = 0xFF1C0A2A, PLUM = 0xFF4A1668, VIOLET = 0xFF8A34C0, CRIM = 0xFFC8143E, ROSE = 0xFFFF4668, BLOOD = 0xFF6E0414, BONE = 0xFFF4EADC, ASH = 0xFF9A8894,
            GOLD = 0xFFFFC61E, PALE = 0xFFFFF2B0, VENOM = 0xFF8EE428, BOG = 0xFF1C5610, SCALE = 0xFF1C3A34, LEAF = 0xFF4E9A78, EARTH = 0xFF24141C, SOIL = 0xFF5E4048;

    @Override String[] pages() { return PAGES; }

    // ---------------------------------------------------------------- shared pieces
    private static int tone(float left) { return alpha(0xFFFFFFFF, left); }

    /** A tongue of black flame from a root along d: a torn crimson edge with a black core. 10 faces. */
    private static void flame(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float half, float t, int seed, int rim, float left) {
        if (left < 0.05f || half < 0.015f) return;
        float l = len(dx, dy, dz) * 0.17f;
        for (int o = 0; o < 2; o++) {
            for (int i = 0; i <= 5; i++) {
                float f = i / 5f, w = sin(f * 5f - t * 0.7f + seed * 1.9f) * l * f, v = cos(f * 4f - t * 0.55f + seed) * l * f, k = o == 0 ? 1 : 0.74f, q = half * (i == 0 ? 0.55f : 1.25f - 1.22f * f) * (o == 0 ? 1.15f : 0.55f);
                m.point(x + dx * f * k + w * k, y + dy * f * k + v * 0.6f * k, z + dz * f * k + v * k, q, alpha(o == 0 ? blend(rim, BLOOD, f) : INK, left * (1 - 0.45f * f * f)));
            }
            m.ribbon(RIBBON, false, 0.9f, -t * 0.08f + seed * 0.31f);
        }
    }

    /** The wound of one claw from a to b, bowed by s: a black cut with crimson lips. {@code g} how far it has come. 4 faces a step. */
    private static void gash(MagicMesh m, float ax, float ay, float az, float bx, float by, float bz, float sx, float sy, float sz, float half, float g, float left) {
        g = clamp(g); if (g <= 0.03f || left < 0.05f) return;
        int n = m.some(9, 5);
        for (int i = 0; i <= n; i++) {
            float e = i / (float) n, f = e * g, b = 4 * f * (1 - f), tx = bx - ax + sx * 4 * (1 - 2 * f), ty = by - ay + sy * 4 * (1 - 2 * f), tz = bz - az + sz * 4 * (1 - 2 * f);
            float cx = ax + (bx - ax) * f + sx * b, cy = ay + (by - ay) * f + sy * b, cz = az + (bz - az) * f + sz * b, vx = m.eye(0) - cx, vy = m.eye(1) - cy, vz = m.eye(2) - cz;
            float ux = ty * vz - tz * vy, uy = tz * vx - tx * vz, uz = tx * vy - ty * vx, q = half * sin(PI * (0.05f + 0.9f * e)) * (0.3f + 0.7f * left) / Math.max(1e-4f, len(ux, uy, uz));
            for (int k = -2; k <= 2; k++) { float o = k == 2 || k == -2 ? k * 0.5f : k * 0.6f; m.node(cx + ux * q * o, cy + uy * q * o, cz + uz * q * o, 0.4f, 0.4f, alpha(Math.abs(k) == 2 ? ROSE : INK, smooth(left * 1.6f))); }
        }
        m.net(MOON, false, 5);
    }

    /** A ragged saw-toothed ring across n, the sound of this magic: a thin crimson hoop with black teeth of uneven length. 2 faces a point. */
    private static void saw(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float r, int teeth, float deep, float turn, float left) {
        if (left < 0.04f || r < 0.05f) return;
        axes(nx, ny, nz);
        int n = m.some(teeth, teeth / 2) * 2;
        for (int i = 0; i <= n; i++) {
            float a = turn + TAU * i / n, c = cos(a), s = sin(a), r1 = i % 2 == 0 ? r + 0.02f : r + Math.min(0.45f, r * deep) * (0.4f + 1.2f * rnd(i % n, teeth));
            float ux = F[3] * c + F[6] * s, uy = F[4] * c + F[7] * s, uz = F[5] * c + F[8] * s;
            m.node(x + ux * (r - Math.min(0.24f, r * 0.12f)), y + uy * (r - Math.min(0.24f, r * 0.12f)), z + uz * (r - Math.min(0.24f, r * 0.12f)), 0.4f, 0.4f, alpha(ROSE, 0));
            m.node(x + ux * (r - Math.min(0.1f, r * 0.05f)), y + uy * (r - Math.min(0.1f, r * 0.05f)), z + uz * (r - Math.min(0.1f, r * 0.05f)), 0.4f, 0.4f, alpha(CRIM, left));
            m.node(x + ux * r1, y + uy * r1, z + uz * r1, 0.4f, 0.4f, alpha(INK, left));
        }
        m.net(MOON, false, 3);
    }

    /** A tear in the air: a tall ragged slit, black inside, crimson lips. */
    private static void rift(MagicMesh m, float x, float y, float z, float high, float wide, float t, float left) {
        if (left < 0.04f || high < 0.1f) return;
        for (int i = 0; i <= 10; i++) {
            float f = i / 10f, w = wide * sin(PI * f) * (0.55f + 0.9f * rnd(i, 31) + 0.15f * sin(t * 1.7f + i * 2)), yy = y + high * (f - 0.5f), o = 0.25f * wide * (rnd(i, 33) - 0.5f);
            m.node(x, yy, z + o - w * 1.45f, 0.4f, 0.4f, alpha(ROSE, 0)); m.node(x, yy, z + o - w, 0.4f, 0.4f, alpha(ROSE, left)); m.node(x, yy, z + o - w * 0.66f, 0.4f, 0.4f, alpha(INK, left)); m.node(x, yy, z + o + w * 0.66f, 0.4f, 0.4f, alpha(INK, left)); m.node(x, yy, z + o + w, 0.4f, 0.4f, alpha(ROSE, left)); m.node(x, yy, z + o + w * 1.45f, 0.4f, 0.4f, alpha(ROSE, 0));
        }
        m.net(MOON, false, 6);
    }

    /** A blocky serpent neck through the first {@code n} points of X, Y, Z with the half widths W: cube after cube, a pale belly and a crimson crest. About 8 faces a cube. */
    private static void neck(MagicMesh m, int n, float left) {
        for (int i = 0; i < n; i++) {
            int a = Math.max(0, i - 1), b = Math.min(n - 1, i + 1);
            float tx = X[b] - X[a], ty = Y[b] - Y[a], tz = Z[b] - Z[a], l = Math.max(1e-4f, len(tx, ty, tz)), half = l / (b - a) * 0.62f, w = W[i]; tx /= l; ty /= l; tz /= l;
            float sx = -tz, sz = tx, q = Math.max(1e-4f, (float) Math.sqrt(sx * sx + sz * sz)); sx /= q; sz /= q;
            float ux = -sz * ty, uy = sz * tx - sx * tz, uz = sx * ty;
            box(m, X[i], Y[i], Z[i], tx * half, ty * half, tz * half, ux * w, uy * w, uz * w, sx * w, 0, sz * w, 0xFF081410, i % 2 == 0 ? 0xFF4E8A68 : 0xFF33604C, 1);
            box(m, X[i] - ux * w * 0.85f, Y[i] - uy * w * 0.85f, Z[i] - uz * w * 0.85f, tx * half * 0.8f, ty * half * 0.8f, tz * half * 0.8f, ux * w * 0.35f, uy * w * 0.35f, uz * w * 0.35f, sx * w * 0.7f, 0, sz * w * 0.7f, 0xFF4A3040, 0xFFC8A8A4, 1);
            if (i > 0 && i < n - 1) point3(m, X[i] + ux * w * 0.8f, Y[i] + uy * w * 0.8f, Z[i] + uz * w * 0.8f, (ux - tx * 0.7f) * w * 1.6f, (uy - ty * 0.7f) * w * 1.6f, (uz - tz * 0.7f) * w * 1.6f, w * 0.42f, w * 0.4f, 0.15f, 0.4f, 4, 0, BLOOD, ROSE, left);
        }
    }

    /** An eye that opens in the dark: black lids with a crimson rim, a gold iris and a slit; {@code open} 0..1. About 30 faces. */
    private static void eyeOpen(MagicMesh m, float x, float y, float z, float r, float open, float left) {
        if (left < 0.05f || r < 0.03f) return;
        m.facing(x, y, z, E);
        for (int layer = 0; layer < 3; layer++) {
            int n = layer == 0 ? m.some(8, 6) : layer == 1 ? 4 : 2;
            float w = layer == 0 ? r : layer == 1 ? r * 0.5f : r * 0.1f, h = r * (layer == 0 ? 0.56f : layer == 1 ? 0.5f : 0.46f) * Math.max(0.06f, open), o = layer * 0.02f;
            for (int i = 0; i <= n; i++) {
                float u = -1 + 2f * i / n, hh = h * (1 - u * u * (layer == 0 ? 1 : 0.7f)), edge = layer == 0 ? 0.11f * r : 0;
                float cx = x + E[3] * u * w + E[0] * o, cy = y + E[4] * u * w + E[1] * o + (layer == 0 ? 0.12f * r * u * u : 0), cz = z + E[5] * u * w + E[2] * o;
                for (int j = 0; j < 4; j++) {
                    float v = j == 0 ? hh * 1.35f + edge : j == 1 ? hh : j == 2 ? -hh : -hh * 1.35f - edge;
                    int col = layer == 0 ? j == 0 || j == 3 ? INK : j == 1 ? CRIM : BLOOD : layer == 1 ? j == 0 || j == 3 ? 0x00FFC61E : j == 1 ? PALE : GOLD : INK;
                    m.node(cx + E[6] * v, cy + E[7] * v, cz + E[8] * v, 0.4f, 0.4f, alpha(col, left));
                }
            }
            m.net(MOON, false, 4);
        }
        m.halo(x, y, z, 0.3f, r * 1.3f, alpha(CRIM, 0.5f * open * left));
    }
    private static final float[] E = new float[10];

    /** A pool of the underworld on the ground: black heart, violet body, a torn crimson rim. 2 faces a step. */
    private static void pool(MagicMesh m, float x, float y, float z, float r, float t, float left) {
        if (left < 0.04f || r < 0.05f) return;
        int n = m.some(22, 10);
        for (int i = 0; i <= n; i++) {
            int w = i % n; float a = TAU * w / n, q = r * (0.82f + 0.3f * rnd(w, 11) + 0.07f * sin(t * 0.3f + w * 2.1f)), c = cos(a), s = sin(a);
            m.node(x, y + 0.012f, z, 0.4f, 0.4f, alpha(INK, left));
            m.node(x + c * q * 0.72f, y + 0.02f, z + s * q * 0.72f, 0.4f, 0.4f, alpha(NIGHT, left));
            m.node(x + c * q * 0.92f, y + 0.026f, z + s * q * 0.92f, 0.4f, 0.4f, alpha(CRIM, left));
            m.node(x + c * q * 1.06f, y + 0.02f, z + s * q * 1.06f, 0.4f, 0.4f, alpha(INK, left * 0.8f));
        }
        m.net(MOON, false, 4);
    }

    /** A curved tusk of bone that stands out of the ground and leans toward its middle: a territory's fence. About 20 faces. */
    private static void tusk(MagicMesh m, float x, float y, float z, float inx, float inz, float high, float half, float left) {
        if (high < 0.1f || left < 0.05f) return;
        float mx = x + inx * high * 0.06f, my = y + high * 0.58f, mz = z + inz * high * 0.06f;
        point3(m, x, y - 0.1f, z, (mx - x) * 1.7f, (my - y) * 1.7f, (mz - z) * 1.7f, half, half * 0.9f, 0.3f, 0.8f, 4, 0.7f, ASH, BONE, left);
        point3(m, mx, my, mz, inx * high * 0.34f, high * 0.46f, inz * high * 0.34f, half * 0.6f, half * 0.55f, 0.15f, 0.8f, 4, 0.7f, ASH, BONE, left);
        point3(m, x, y - 0.1f, z, inx * 0.05f, high * 0.24f, inz * 0.05f, half * 1.35f, half * 1.35f, 0.3f, 1, 4, 0, INK, CRIM, left);
    }

    /** Clods of dark earth thrown from a ring. */
    private static void clods(MagicMesh m, float x, float y, float z, float reach, float e, int many, float size, int salt) {
        if (e <= 0 || e >= 1) return;
        for (int i = 0, n = m.some(many, many / 3); i < n; i++) {
            float a = i * 2.39996f + salt, d = reach * (0.3f + 0.7f * rnd(i, salt)) * ease(e), up = (0.4f + rnd(i, salt + 3)) * reach * 0.5f, s = size * (0.6f + rnd(i, salt + 5)) * (1 - smooth((e - 0.6f) / 0.4f));
            if (s > 0.02f) stone(m, x + cos(a) * d, y + up * 4 * e * (1 - e), z + sin(a) * d, s, e * 7 + i, e * 5 + i, EARTH, i % 3 == 0 ? CRIM : SOIL);
        }
    }

    /** Drops of blood that spring from a wound and fall. */
    private static void drops(MagicMesh m, float x, float y, float z, float reach, float e, int many, int salt) {
        if (e <= 0 || e >= 1) return;
        for (int i = 0, n = m.some(many, many / 3); i < n; i++) {
            float a = i * 2.4f + salt, d = reach * (0.3f + 0.8f * rnd(i, salt)) * ease(e), u = (rnd(i, salt + 1) - 0.25f) * reach, s = 0.1f * reach * (1 - e * e);
            point3(m, x + cos(a) * d * 0.5f, y + u * ease(e) - 0.9f * reach * e * e, z + sin(a) * d, cos(a) * s, s * (3.2f * e - 1.2f), sin(a) * s * 2, s * 0.7f, 0.001f, 0.75f, 1, 4, i, BLOOD, ROSE, 1);
        }
    }

    /** Legs of a running figure: joints first..first+3 (front right, front left, back right, back left). */
    private static void gallop(int first, float phase, float wide) {
        for (int k = 0; k < 4; k++) PaintFigure.bend(first + k, wide * sin(phase + (k < 2 ? 0 : 2.6f) + (k % 2) * 0.5f), 0, 0);
    }

    // ---------------------------------------------------------------- casts
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        float e = clamp(t / dur);
        switch (spell) {
            case STRIKE -> strike(m, t, e, len, p / 0.9f);
            case CLAW -> claws(m, t, e, len);
            case STING -> stingers(m, t, e, len);
            case ROAR -> roar(m, t, e, len);
            case FANG -> lunge(m, t, e, len);
            case RUSH -> rush(m, t, e, len);
            case LASH -> lash(m, t, e, len);
            case CERB -> cerberus(m, t, e, len);
            case STAMP -> stampede(m, t, e, len);
            case HEADS -> strikeHead(m, t, e, len);
            default -> { return false; }
        }
        return true;
    }

    /** Underworld Beast Strike: a tear opens beside him with an eye in it, and a hound of the underworld lunges out the whole way, a black-violet bolt with crimson lightning and two great wings of black flame. */
    private static void strike(MagicMesh m, float t, float e, float len, float p) {
        float go = clamp(e / 0.8f), x = 3.0f + (len - 3.0f) * go * (0.3f + 0.7f * go), left = 1 - smooth((e - 0.82f) / 0.18f), grow = ease(e * 7), z = 1.2f * (1 - smooth(go * 2f)), y = 0.45f;
        float r = span(e, 0, 0.1f, 0.3f, 0.6f) * p;
        if (r > 0.03f) { rift(m, 1.9f, 0.2f, 2.3f, 3.2f * r, 0.6f * r, t, r); eyeOpen(m, 1.8f, 0.4f, 2.3f, 0.6f * r, ease(e * 6), r); }
        PaintFigure.rest(); PaintFigure.bend(3, -1.0f, 0, 0); PaintFigure.bend(4, -1.15f, 0, 0); PaintFigure.bend(5, 0.95f, 0, 0); PaintFigure.bend(6, 0.8f, 0, 0); PaintFigure.bend(2, 0.75f, 0, 0); PaintFigure.bend(1, -0.12f, 0, 0); PaintFigure.bend(7, 0.2f * sin(t * 1.4f), 0, 0);
        HOUND.draw(m, x, y - 1.3f * p, z, 0.12f * p * grow, PI / 2 + 0.4f * (1 - smooth(go * 2)), 0.05f, -99, 99, 0.1f, tone(left));
        m.halo(x, y + 0.2f, z, 1.8f, 3.2f * p, alpha(PLUM, 0.65f * left)); m.halo(x + 2.0f, y, z, 1.0f, 1.5f * p, alpha(CRIM, 0.6f * left));
        float tail = Math.min(x - 0.8f, 7f);
        for (int s = -1; s < 2; s += 2) {
            for (int i = 0, n = m.some(5, 3); i < n; i++) flame(m, x - 0.6f - 0.35f * i, y - 0.2f + 0.34f * i, z + s * 0.9f * p, -tail * (0.75f - 0.07f * i), 0.3f * i - 0.3f, s * (1.5f + 0.4f * i - 0.1f * i * i) * (1 + 0.8f * go) * p, (0.72f - 0.08f * i) * p, t, i + s * 3, i % 2 == 0 ? CRIM : VIOLET, left);
            bolt(m, x + 0.8f, y + 0.2f, z + s * 0.7f, Math.max(1.6f, x - tail), y + s * 0.5f, z + s * 1.8f * p, 1.1f, 0.07f * p, (int) (t / 2) * 3 + s + 2, left, CRIM, PALE);
            clods(m, x - 3.5f, -1.4f, z + s * 1.4f, 1.6f, frac(t * 0.07f + s * 0.2f), 5, 0.16f * left, s + 2);
        }
    }

    /** Chimera Claw Rend: the chimera's paw swipes three times, from the right, from the left and from above, each leaving three black cuts across the target. */
    private static void claws(MagicMesh m, float t, float e, float len) {
        float fade = 1 - smooth((t - 14) / 6);
        for (int k = 0; k < 3; k++) {
            float a = t - k * 4; if (a < 0) continue;
            float g = ease(a / 3.2f), dirz = k == 0 ? 1 : k == 1 ? -1 : 0;
            // from, to
            float ax = len - 0.55f, ay = k == 2 ? 2.7f : 1.7f, az = dirz * 2.2f, bx = len - 0.25f, by = k == 2 ? -1.0f : -0.9f, bz = -dirz * 1.6f;
            float tx = by - ay, lat = bz - az, l = Math.max(0.1f, len(0, tx, lat)), sy = lat / l, sz = -tx / l;      // across the stroke, in the plane facing him
            for (int i = -1; i < 2; i++) gash(m, ax + 0.1f * k, ay + sy * i * 0.55f, az + sz * i * 0.55f, bx, by + sy * i * 0.55f, bz + sz * i * 0.55f, -0.3f, sy * 0.25f, sz * 0.25f, 0.3f - 0.04f * Math.abs(i), g - 0.05f * (i + 1), fade * (1 - smooth((a - 10) / 5)));
            float alive = 1 - smooth((a - 3.5f) / 3.5f);
            if (alive > 0.05f) {
                float f = clamp(g), px = mix(ax - 0.5f, bx - 0.4f, f), py = mix(ay, by, f) + 0.15f, pz = mix(az, bz, f);
                PaintFigure.rest(); PaintFigure.bend(1, 0.55f - 0.2f * f, 0, 0);
                float yaw = PI / 2 + dirz * 0.55f, tip = k == 2 ? 0.35f + 0.6f * f : 0.3f + 0.25f * f, size = 0.092f * (0.7f + 0.3f * ease(a));
                PAW.draw(m, px - cos(yaw - PI / 2) * 17 * size, py + 17 * size * sin(tip) * 0.7f, pz + sin(yaw - PI / 2) * 17 * size, size, yaw, tip, -99, 99, 0.1f, tone(alive));
                flame(m, px - 1.0f, py + 0.2f, pz, -0.9f, (ay - by) * 0.35f, (az - bz) * 0.35f, 0.4f, t, k, CRIM, alive);
            }
        }
        m.halo(len, 0.3f, 0, 0.8f, 2.4f, alpha(CRIM, 0.45f * span(t, 0, 2, 11, 18)));
    }

    /** Demon Porcupine's Stingers: the demon porcupine crouches at his side and bristles; seven great quills stand in an arc over his head and shoulders, then fly out as a fan, each trailing poison. */
    private static void stingers(MagicMesh m, float t, float e, float len) {
        float up = ease(t / 3), left = 1 - smooth((e - 0.82f) / 0.18f), flare = 0.35f * sin(Math.min(PI, t * 0.55f));
        PaintFigure.rest(); PaintFigure.bend(2, -flare - 0.1f * sin(t * 2), 0, 0); PaintFigure.bend(3, -flare, 0, -flare); PaintFigure.bend(4, -flare, 0, flare); PaintFigure.bend(1, 0.15f, 0.25f, 0);
        PIG.draw(m, 0.9f, -1.6f - 0.7f * (1 - up), -2.3f, 0.07f * (0.6f + 0.4f * up), PI / 2 + 0.3f, 0, -99, 99, 0.1f, tone(left));
        m.halo(0.9f, -0.9f, -2.3f, 0.8f, 1.4f, alpha(CRIM, 0.45f * left * up));
        for (int k = 0; k < 7; k++) {
            float th = (k - 3) * 0.44f, off = (k - 3) * 0.09f, fly = Math.max(0, t - 4 - 0.4f * Math.abs(k - 3)), x = Math.min(len, 1.3f + 1.7f * fly), w = smooth((x - 1.3f) / 13f);
            float y = mix(1.75f * cos(th) - 0.2f, -0.1f, w), z = mix(2.3f * sin(th), off * (x + 2), w), grow = ease((t - 0.3f * k) / 3), k2 = left * grow;
            if (k2 < 0.05f) continue;
            float far = 1 + x / 13f; grow *= far;
            float dx = 1, dz = mix(sin(th) * 0.35f, off, w), dy = (1 - w) * (cos(th) * 0.12f), l = 1 / len(dx, dy, dz); dx *= l; dy *= l; dz *= l;
            point3(m, x - 1.0f * dx, y - 1.0f * dy, z - 1.0f * dz, 2.0f * dx, 2.0f * dy, 2.0f * dz, 0.2f * grow, 0.1f, 0.25f, 1, 5, t + k, NIGHT, VIOLET, k2);
            point3(m, x + 0.55f * dx, y + 0.55f * dy, z + 0.55f * dz, 1.1f * dx, 1.1f * dy, 1.1f * dz, 0.13f * grow, 0.12f, 0.1f, 1, 5, t + k, ASH, BONE, k2);
            for (int f = 0; f < 3; f++) { float a = f * 2.0944f + k; point3(m, x - 0.95f * dx, y - 0.95f * dy, z - 0.95f * dz, -0.45f, 0.46f * cos(a), 0.46f * sin(a), 0.14f * grow, 0.02f, 0.4f, 0.3f, 4, 0, BLOOD, ROSE, k2); }
            float back = Math.min(x - 1.3f, 4.5f);
            if (back > 0.2f) { m.streak(RIBBON, false, x - 0.9f - back, y, off * (x - back + 2), back, 0, off * back, 0.18f * far, alpha(PLUM, 0), alpha(VIOLET, left)); m.streak(SPARK, true, x - back, y - 0.08f, off * (x - back + 2), back * 0.8f, 0, off * back * 0.8f, 0.13f, alpha(BOG, 0), alpha(VENOM, left)); }
        }
    }

    /** Chimera's Roar: two magic circles open behind him, the horned head of a chimera lion forms round his arm, and it roars: saw-toothed waves widen down the cone, black fire with them, and the ground is torn. */
    private static void roar(MagicMesh m, float t, float e, float len) {
        float up = ease(t / 5), left = 1 - smooth((e - 0.76f) / 0.24f), open = smooth((t - 2) / 4) * (1 - 0.35f * smooth((t - 22) / 5)), shake = 0.05f * open * sin(t * 4.1f);
        for (int s = -1; s < 2; s += 2) {                                       // the two magic circles behind him
            float g = ease(t / 6); if (left < 0.05f) break;
            m.sigil(SIGIL_ECLIPSE, -0.7f, 0.75f, s * 2.0f, 1, 0, s * 0.18f, 0.95f * g, s * t * 0.09f, 0.12f, clamp(t / 6), smooth((e - 0.78f) / 0.22f), alpha(CRIM, left), alpha(PLUM, left));
        }
        float x = 2.7f + 0.55f * ease((t - 4) / 5), y = 1.05f;
        PaintFigure.rest(); PaintFigure.bend(0, -0.12f * open + shake, shake, 0); PaintFigure.bend(1, 0.8f * open, 0, 0);
        LION.draw(m, x, y, 0.9f + shake, 0.1f * up, PI / 2 + 0.75f, 0, -99, 99, 0.1f, tone(left));
        m.halo(x, 0.7f, 0, 1.8f, 3.4f, alpha(PLUM, 0.65f * left * up));
        for (int i = 0, n = m.some(8, 5); i < n; i++) { float a = TAU * (i + 0.5f) / n; flame(m, x - 0.7f, y + 0.3f + 1.35f * sin(a), 1.35f * cos(a), -1.3f, 0.7f * sin(a), 0.8f * cos(a), 0.34f, t, i, CRIM, left * up); }
        for (int i = 0; i < 4; i++) {                                           // the roar
            float f = (t - 3 - 3.2f * i) / 11f; if (f <= 0 || f >= 1) continue;
            float at = x + 1.2f + (len - x - 1.0f) * f, r = 0.9f + 3.3f * f, k = 1 - smooth((f - 0.6f) / 0.4f);
            saw(m, at, 0.2f, 0, 1, 0, 0, r, 13, 0.3f, i * 0.7f + f, k);
            ripple(m, at - 0.4f, 0.2f, 0, 1, 0, 0, r * 1.15f, 0.3f + 0.55f * f, alpha(VIOLET, 1 - f));
        }
        float h = clamp((t - 3) / 18f);
        if (h > 0 && h < 1) {
            for (int i = 0, n = m.some(10, 6); i < n; i++) {
                float a = i * 2.39996f, q = frac(h * 1.6f + rnd(i, 3)), d = x + 1.0f + (len - x - 1.0f) * q, spread = 0.5f + 2.8f * q;
                flame(m, d, 0.2f + sin(a) * spread * 0.55f, cos(a) * spread, 1.6f, sin(a) * 0.5f, cos(a) * 0.8f, 0.3f * (1 - q), t, i, VIOLET, left);
            }
            for (int i = -1; i < 2; i++) gash(m, x, -1.45f, i * 0.5f, len, -1.45f, i * 3.4f, 0, 0.03f, i * 0.5f, 0.3f, ease(h * 2), left);
            for (int i = 0, n = m.some(12, 6); i < n; i++) { float a = (rnd(i, 4) - 0.5f) * 1.3f, d = 3.5f + (len - 3.5f) * rnd(i, 5), k = span(h, d / len * 0.5f, d / len * 0.5f + 0.15f, 0.7f, 1); if (k > 0.05f) stone(m, cos(a) * d, -1.5f + 1.6f * k * rnd(i, 6), sin(a) * d, 0.2f * k, i + h * 4, i, EARTH, i % 3 == 0 ? CRIM : SOIL); }
        }
    }

    /** Chimera Fang Lunge: the chimera's head pounces in one high arc to the prey, its claw marks torn behind it. */
    private static void lunge(MagicMesh m, float t, float e, float len) {
        float go = clamp(e / 0.66f), x = mix(1.6f, Math.max(2.0f, len + 0.2f), go * (0.4f + 0.6f * go)), left = 1 - smooth((e - 0.68f) / 0.32f), y = 0.5f + 1.3f * sin(PI * go) - 0.3f * go, z = 1.7f * (1 - smooth(go * 1.5f));
        PaintFigure.rest(); PaintFigure.bend(1, 0.75f * (1 - smooth((e - 0.55f) / 0.12f)), 0, 0); PaintFigure.bend(0, 0.45f * (go - 0.5f), 0, 0);
        LION.draw(m, x, y, z, 0.074f * ease(e * 6), PI / 2 + 0.3f + 0.7f * (1 - go), 0, -99, 99, 0.1f, tone(left));
        m.halo(x, y, z, 1.2f, 2.0f, alpha(CRIM, 0.55f * left));
        for (int s = -1; s < 2; s += 2) {
            for (int i = 0; i < 2; i++) flame(m, x - 0.6f, y + 0.6f * i - 0.3f, z + s * 0.7f, -Math.min(4.0f, x), -0.45f * sin(PI * go) + 0.3f * i, s * (0.9f + 0.3f * i), 0.4f, t, i + s, CRIM, left);
            for (int c = -1; c < 2; c++) gash(m, 0.8f, -1.46f, s * (1.0f + 0.26f * c), Math.max(1.2f, x - 0.5f), -1.45f, s * (1.5f + 0.4f * c), 0, 0.02f, s * 0.07f, 0.12f, 1, 1 - smooth((e - 0.7f) / 0.3f));
            PaintFigure.rest(); PaintFigure.bend(1, 0.5f, 0, 0); PAW.draw(m, x - 0.4f, y - 0.8f, z + s * 1.5f, 0.05f * ease(e * 6), PI / 2 + s * 0.25f, 0.2f, -99, 99, 0.1f, tone(left));
        }
    }

    /** Horned Spirit Beast Rush: a demon stag with antlers of black thorn charges through him to the far end, its head down, and the ground breaks and stands up behind it. */
    private static void rush(MagicMesh m, float t, float e, float len) {
        float go = clamp(e / 0.6f), x = mix(1.8f, len + 2.2f, go * (0.5f + 0.5f * go)), left = 1 - smooth((e - 0.72f) / 0.28f), z = 0.7f + 1.0f * (1 - smooth(go * 1.8f));
        PaintFigure.rest(); gallop(3, t * 1.7f, 0.85f); PaintFigure.bend(1, 0.55f + 0.08f * sin(t * 1.7f), 0, 0); PaintFigure.bend(0, 0.07f * sin(t * 1.7f + 1), 0, 0);
        ELK.draw(m, x, -1.5f + 0.22f * Math.abs(sin(t * 1.7f)), z, 0.1f * ease(e * 8), PI / 2 + 0.4f * (1 - smooth(go * 1.6f)), 0, -99, 99, 0.1f, tone(left));
        m.halo(x, 0.4f, z, 1.6f, 3.0f, alpha(PLUM, 0.6f * left)); m.halo(x + 1.4f, 0.8f, z, 1.0f, 1.6f, alpha(CRIM, 0.45f * left));
        for (int s = -1; s < 2; s += 2) {
            for (int i = 0, n = m.some(6, 4); i < n; i++) {                       // the ground it leaves standing
                float at = 0.6f + (len + 0.6f) * (i + 0.5f) / n; if (at > x - 0.8f) continue;
                float k = ease((x - at - 0.8f) / 1.6f) * (1 - smooth((e - 0.74f) / 0.26f)), side = s * (1.1f + 0.45f * rnd(i, s + 2));
                if (k < 0.05f) continue;
                point3(m, at, -1.75f, side, 0.45f * k, (0.85f + 0.7f * rnd(i, 3 + s)) * k, s * 0.55f * k, 0.36f * k, 0.3f * k, 0.3f, 0.55f, 5, i, EARTH, SOIL, 1);
                flame(m, at, -1.4f, side, -0.7f, (1.1f + rnd(i, 5)) * k, s * 0.4f, 0.26f, t, i + s, CRIM, left);
            }
            bolt(m, x - 0.6f, -1.45f, z + s * 0.5f, Math.max(0.6f, x - 6), -1.45f, s * 0.9f, 0.7f, 0.05f, (int) (t / 2) + s, left, CRIM, PALE);
            flame(m, x - 1.2f, 0.2f, z + s * 0.8f, -Math.min(3.6f, x - 0.8f), 0.3f, s * 0.9f, 0.45f, t, s + 7, VIOLET, left);
        }
        if (e > 0.5f) { float h = (e - 0.5f) / 0.5f; clods(m, len + 1.0f, -1.4f, 0, 2.6f, h, 12, 0.25f, 4); }
    }

    /** Chimera Tail Lash: a serpent's tail, thick as a trunk, sweeps out from behind his side in a wide arc and its viper head cracks the air ahead. */
    private static void lash(MagicMesh m, float t, float e, float len) {
        float go = smooth(clamp((e - 0.04f) / 0.5f)), left = 1 - smooth((e - 0.72f) / 0.28f), a = mix(2.1f, -0.22f, go), r = mix(2.4f, len, ease(go * 1.1f));
        float hx = cos(a) * r, hz = sin(a) * r, hy = 0.15f + 0.9f * sin(PI * go) - 0.35f * go;
        float rx = -0.9f, ry = -1.3f, rz = 1.5f, a1 = a + 0.95f * (1 - 0.3f * go), c1x = cos(a1) * r * 0.66f, c1z = sin(a1) * r * 0.66f + 0.6f, c1y = 0.2f + 0.9f * sin(PI * go);
        int n = m.some(17, 9);
        for (int i = 0; i < n; i++) { float f = i / (n - 1f), g = 1 - f; X[i] = g * g * rx + 2 * f * g * c1x + f * f * hx; Y[i] = g * g * ry + 2 * f * g * c1y + f * f * hy + 0.12f * sin(f * 9 - t * 1.3f) * g; Z[i] = g * g * rz + 2 * f * g * c1z + f * f * hz; W[i] = (0.34f - 0.15f * f) * (0.4f + 0.6f * ease(e * 6)) * left + 0.005f; }
        neck(m, n, left);
        float tx = hx - X[n - 3], tz = hz - Z[n - 3];
        PaintFigure.rest(); PaintFigure.bend(1, 0.7f * (1 - smooth((e - 0.62f) / 0.12f)), 0, 0);
        SNAKE.draw(m, hx, hy, hz, 0.07f * (0.4f + 0.6f * ease(e * 6)), (float) Math.atan2(tx, tz), 0, -99, 99, 0.1f, tone(left));
        // the cut the sweep leaves in the air
        for (int k = 0; k < 2; k++) {
            int q = m.some(14, 8); float from = 2.0f, to = a;
            for (int i = 0; i <= q; i++) { float f = i / (float) q, b = mix(from, to, f), d = mix(2.5f, len, ease(smooth((from - b) / (from + 0.22f)) * 1.1f)) - 0.7f - k * 0.9f, w = (0.55f - 0.2f * k) * sin(PI * Math.min(1, f * 0.8f + 0.1f)), y = -0.2f - 0.5f * k;
                float c = cos(b), s = sin(b);
                m.node(c * (d - w), y, s * (d - w), 0.4f, 0.4f, alpha(INK, 0)); m.node(c * d, y + 0.02f, s * d, 0.4f, 0.4f, alpha(INK, left * f)); m.node(c * (d + w * 0.45f), y + 0.02f, s * (d + w * 0.45f), 0.4f, 0.4f, alpha(CRIM, left * f)); m.node(c * (d + w * 0.62f), y, s * (d + w * 0.62f), 0.4f, 0.4f, alpha(ROSE, left * f * 0.8f)); }
            m.net(MOON, false, 4);
        }
        if (e > 0.45f) { float h = (e - 0.45f) / 0.55f; float cx = cos(-0.22f) * len, cz = sin(-0.22f) * len;
            m.light(cx, 0.1f, cz, 1.6f, ROSE, 1 - smooth(h * 2)); for (int i = 0; i < 5; i++) { float b = i * 1.2566f + 0.3f, q = 1.0f + 1.4f * ease(h * 2); bolt(m, cx, 0.1f, cz, cx + 0.2f, 0.1f + sin(b) * q, cz + cos(b) * q, 0.5f, 0.07f, i + (int) t, 1 - smooth(h), CRIM, PALE); } sparks(m, cx, 0.1f, cz, 2.2f, h, 18, 5, BONE, CRIM); drops(m, cx, 0.1f, cz, 1.5f, h, 8, 3); }
    }

    /** Cerberus Triple Bite: three heads of Cerberus shoot out on iron chains from his side, part wide and close on the prey from left, right and above. */
    private static void cerberus(MagicMesh m, float t, float e, float len) {
        float go = clamp(e / 0.62f), run = go * (0.35f + 0.65f * go), left = 1 - smooth((e - 0.75f) / 0.25f), shut = smooth((e - 0.56f) / 0.1f);
        for (int h = 0; h < 3; h++) {
            float side = h == 0 ? 1 : h == 1 ? -1 : 0, up = h == 2 ? 1 : 0, L = Math.max(2.5f, len - 0.4f);
            float x = mix(1.8f, L, run), bow = sin(PI * Math.min(1, 0.12f + run * 0.88f)), z = side * (1.7f * bow + 1.05f), y = 0.05f + up * (1.4f * bow + 1.15f) - 0.15f * Math.abs(side);
            float yaw = PI / 2 + side * (0.75f * run - 0.15f);
            PaintFigure.rest(); PaintFigure.bend(1, 0.75f * (1 - shut), 0, 0); PaintFigure.bend(0, 0.1f * sin(t * 2 + h), 0, 0);
            DOG.draw(m, x, y, z, 0.066f * ease(e * 7), yaw, up * 0.45f * run, -99, 99, 0.1f, tone(left));
            m.halo(x, y, z, 0.9f, 1.3f, alpha(CRIM, 0.55f * left));
            int n = 9; float nx = x - cos(yaw - PI / 2) * 0.75f, nz = z + sin(yaw - PI / 2) * 0.75f;
            for (int i = 0; i < n; i++) { float f = i / (n - 1f), b = 4 * f * (1 - f); X[i] = mix(0.3f, nx, f); Y[i] = mix(-0.75f, y, f) - 0.25f * b * (1 - run) + up * 0.5f * b; Z[i] = mix(side * 0.6f, nz, f) + side * 0.5f * b; }
            chain(m, n, 0.95f * left, 11, 0xFF1A141E, 0xFF8A8494, 0xFFFF6A80, frac(t * 0.12f + h * 0.3f), 0, left);
            flame(m, nx, y - 0.2f, nz, -1.8f, 0.25f * up, side * 0.5f, 0.32f, t, h, CRIM, left);
        }
        if (e > 0.55f) { float k = (e - 0.55f) / 0.45f; m.light(len, 0, 0, 1.4f, ROSE, 1 - smooth(k * 2)); drops(m, len - 0.2f, 0, 0, 2.2f, k, 12, 4); }
    }

    /** Underworld Stampede: boars, hounds and a horned stag of the underworld thunder down a lane three wide, from behind him to the far end, the ground breaking under them. */
    private static void stampede(MagicMesh m, float t, float e, float len) {
        for (int k = 0, n = m.some(5, 3); k < n; k++) {
            float delay = k == 0 ? 0 : k == 1 ? 0.04f : k == 2 ? 0.1f : k == 3 ? 0.17f : 0.24f, go = (e - delay) / 0.68f; if (go <= 0) continue;
            float run = Math.min(1, go), x = mix(k == 0 ? 2.4f : 0.6f, len + 2.5f - k * 0.7f, run), left = (1 - smooth((e - 0.78f - delay * 0.4f) / 0.18f)) * ease(go * 8);
            float z = k == 0 ? -0.1f : k == 1 ? 2.0f : k == 2 ? -2.05f : k == 3 ? 1.2f : -1.25f, hop = 0.3f * Math.abs(sin(t * 1.5f + k * 1.9f));
            if (left < 0.05f) continue;
            PaintFigure.rest();
            if (k == 0) { gallop(3, t * 1.6f, 0.8f); PaintFigure.bend(1, 0.55f, 0, 0); ELK.draw(m, x, -1.5f + hop, z, 0.08f, PI / 2, 0, -99, 99, 0.1f, tone(left)); }
            else if (k == 1 || k == 2) { gallop(2, t * 1.9f + k, 0.85f); PaintFigure.bend(1, 0.2f, 0, 0); BOAR.draw(m, x, -1.5f + hop, z, 0.092f, PI / 2, -0.07f * sin(t * 1.5f + k), -99, 99, 0.1f, tone(left)); }
            else { gallop(3, t * 1.7f + k, 0.9f); PaintFigure.bend(2, 0.5f, 0, 0); HOUND.draw(m, x, -1.5f + hop, z, 0.084f, PI / 2, 0, -99, 99, 0.1f, tone(left)); }
            m.halo(x, -0.3f, z, 1.0f, 1.7f, alpha(k % 2 == 0 ? CRIM : PLUM, 0.5f * left));
            flame(m, x - 1.0f, -0.3f, z, -2.4f, 1.3f, z * 0.3f, 0.55f, t, k, k % 2 == 0 ? CRIM : VIOLET, left);
            for (int i = 0; i < 3; i++) { float f = frac(t * 0.13f + i / 3f + k * 0.21f), d = x - 0.8f - 2.6f * f; if (d > 1) stone(m, d, -1.4f + 1.4f * f * (1 - f) * (1 + rnd(i, k)), z + (rnd(i, k + 3) - 0.5f) * 1.5f, 0.17f * (1 - f) * left, t * 0.4f + i, i, EARTH, i == 0 ? CRIM : SOIL); }
        }
        float reach = mix(1.5f, len, ease(e / 0.6f)), k2 = 1 - smooth((e - 0.75f) / 0.25f);
        for (int i = 0, n = m.some(8, 4); i < n; i++) { float at = 2.0f + 1.6f * i; int s = i % 2 == 0 ? 1 : -1; if (at < reach) flame(m, at, -1.45f, s * 2.6f, -0.6f, (1.4f + rnd(i, 2)) * clamp((reach - at) / 2), s * 0.2f, 0.26f, t, i, CRIM, k2); }
        for (int s = -1; s < 2; s += 2) { bolt(m, 1.0f, -1.45f, s * 0.6f, reach, -1.45f, s * 0.9f, 1.0f, 0.06f, (int) (t / 2) + s, k2, CRIM, PALE); }
        if (e > 0.6f) { float h = (e - 0.6f) / 0.4f; clods(m, len, -1.4f, 0, 3.4f, h, 16, 0.28f, 9); ripple(m, len, -1.4f, 0, 0, 1, 0, 3.0f, h, ROSE); }
    }

    /** One head of the hydra strikes: its scaled neck shoots out to the prey, the jaws snap, the neck draws back. */
    private static void strikeHead(MagicMesh m, float t, float e, float len) {
        float out = ease(e / 0.55f) * (1 - 0.6f * smooth((e - 0.72f) / 0.28f)), left = 1 - smooth((e - 0.8f) / 0.2f), x = Math.max(0.6f, len * out - 0.5f);
        int n = m.some(11, 7);
        for (int i = 0; i < n; i++) { float f = i / (n - 1f), b = sin(PI * f); X[i] = x * f; Y[i] = 0.75f * b * (1.3f - out * 0.6f); Z[i] = 1.2f * sin(PI * f) * (1 - out * 0.5f) + 0.55f * sin(f * 6.3f - t * 1.2f) * f * (1 - f) * 2; W[i] = (0.27f - 0.04f * f) * left + 0.005f; }
        neck(m, n, left);
        PaintFigure.rest(); PaintFigure.bend(3, -0.25f, 0, 0); PaintFigure.bend(4, 0.9f * (1 - smooth((e - 0.45f) / 0.15f)), 0, 0);
        float s = 0.066f; HYDRA.draw(m, x, -28 * s, 0, s, PI / 2, 0, 20.5f * s, 99, 0.15f, tone(left));
        m.halo(x, 0, 0, 0.8f, 1.2f, alpha(VENOM, 0.4f * left));
        if (e > 0.45f) { float h = (e - 0.45f) / 0.55f; sparks(m, len, 0, 0, 1.4f, h, 10, 3, PALE, VENOM); }
    }

    // ---------------------------------------------------------------- zones
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        switch (spell) {
            case HOWL -> howl(m, t, dur, r);
            case HUNT -> hunt(m, t, dur, r);
            case HEADS -> heads(m, t, dur);
            default -> { return false; }
        }
        return true;
    }

    /** Terror Howl: the ground before him opens into the underworld, a colossal hound head rises from it and howls at the sky; saw-toothed waves of sound run out, and all round, eyes open in the dark. */
    private static void howl(MagicMesh m, float t, float dur, float r) {
        float up = ease(t / (0.3f * dur)), left = 1 - smooth((t / dur - 0.76f) / 0.24f), shake = sin(t * 3.7f) * 0.04f * up;
        float hx = 5.5f, hz = 2.0f;
        pool(m, hx, 0, hz, 4.0f * ease(t / 6) * left, t, left);
        float hy = mix(-4.2f, 2.8f, up);
        PaintFigure.rest(); PaintFigure.bend(1, 0.85f * smooth((t - 6) / 5) + shake, 0, 0);
        DOG.draw(m, hx + shake, hy, hz, 0.24f, 0.6f, -1.05f * smooth((t - 3) / 7), -hy + 0.02f, 99, 0.3f, tone(left));
        m.halo(hx, hy + 0.5f, hz, 2.5f, 4.0f, alpha(PLUM, 0.6f * left * up));
        for (int i = 0, n = m.some(12, 7); i < n; i++) { float a = TAU * i / n; flame(m, hx + cos(a) * 2.3f * up, 0.05f, hz + sin(a) * 2.3f * up, -cos(a) * 0.4f, (2.0f + 1.5f * rnd(i, 4)) * up, -sin(a) * 0.4f, 0.5f, t, i, i % 2 == 0 ? CRIM : VIOLET, left); }
        for (int i = 0; i < 3; i++) {                                           // the howl itself, spreading over the whole ground
            float f = (t - 7 - 5f * i) / 18f; if (f <= 0 || f >= 1) continue;
            saw(m, 0, 0.12f + 0.3f * i, 0, 0, 1, 0, 1.0f + (r - 1.0f) * ease(f), 30, 0.07f, i + f, 1 - smooth((f - 0.55f) / 0.45f));
        }
        for (int i = 0; i < 2; i++) { float f = (t - 8 - 5f * i) / 13f; if (f > 0 && f < 1) saw(m, hx + 0.8f, 5.6f + 2.2f * f, hz, 0.2f, 1, 0, 1.0f + 2.4f * f, 14, 0.14f, f, 1 - f); }
        for (int i = 0, n = m.some(11, 6); i < n; i++) {                          // eyes that open all round
            float a = -2.0f + 4.0f * i / (n - 1), d = r * (0.66f + 0.3f * rnd(i, 2)), open = ease((t - 5 - rnd(i, 7) * 9) / 3) * (1 - smooth((t - dur + 7) / 6));
            if (open > 0.03f) eyeOpen(m, cos(a) * d, 1.2f + 2.0f * rnd(i, 5), sin(a) * d, 0.55f + 0.3f * rnd(i, 9), open, 1);
        }
        for (int i = 0; i < 7; i++) { float a = TAU * i / 7 + 0.45f; bolt(m, cos(a) * 1.2f, 0.05f, sin(a) * 1.2f, cos(a) * r * ease(t / 9), 0.05f, sin(a) * r * ease(t / 9), 1.0f, 0.05f, i, left, CRIM, ROSE); }
    }

    /** Chimera Hunting Ground: the chimera marks its ground with a fence of curved tusks; inside, claws rake the floor again and again, a hunting hound circles, and three eyes watch from above. */
    private static void hunt(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 16) / 16), up = ease(t / 10);
        for (int i = 0; i < 6; i++) { float a = TAU * i / 6 + 0.2f, q = r * 0.93f * ease(t / 7); gash(m, cos(a) * q, 0.06f, sin(a) * q, cos(a + 1.25f) * q, 0.06f, sin(a + 1.25f) * q, cos(a + 0.62f) * q * 0.19f, 0, sin(a + 0.62f) * q * 0.19f, 0.22f, 1, left); }
        for (int i = 0, n = m.some(14, 9); i < n; i++) { float a = TAU * i / n, c = cos(a), s = sin(a), k = ease((t - i * 0.5f) / 7); tusk(m, c * r, 0, s * r, -c, -s, (i % 2 == 0 ? 3.2f : 1.9f) * k, (i % 2 == 0 ? 0.34f : 0.23f), left); }
        for (int i = 0; i < 2; i++) {                                           // the rake of this pulse and the one before
            int k = (int) (t / 10) - i; if (k < 0) continue; float a = t - k * 10, ang = k * 2.39996f, c = cos(ang), s = sin(ang), ox = cos(k * 4.1f) * r * 0.22f, oz = sin(k * 4.1f) * r * 0.22f, g = ease(a / 4), f = (1 - smooth((a - 11) / 8)) * left;
            for (int w = -1; w < 2; w++) gash(m, ox - c * r * 0.68f - s * w * 1.1f, 0.14f, oz - s * r * 0.68f + c * w * 1.1f, ox + c * r * 0.68f - s * w * 1.1f, 0.14f, oz + s * r * 0.68f + c * w * 1.1f, -s * 1.2f, 0.25f, c * 1.2f, 0.36f - 0.07f * Math.abs(w), g - 0.07f * (w + 1), f);
            if (i == 0 && a < 5) { float q = clamp(g), px = ox + c * r * 0.68f * (2 * q - 1), pz = oz + s * r * 0.68f * (2 * q - 1);
                PaintFigure.rest(); PaintFigure.bend(1, 0.45f, 0, 0); PAW.draw(m, px - c * 2, 2.6f - 1.6f * q, pz - s * 2, 0.11f, (float) Math.atan2(c, s), 0.6f, -99, 99, 0.1f, tone(f * (1 - smooth((a - 3) / 2)))); }
        }
        float a = t * 0.085f, d = r * 0.66f;                                      // the hunter pacing round the rim
        PaintFigure.rest(); gallop(3, t * 0.9f, 0.55f); PaintFigure.bend(1, 0.18f, -0.4f, 0); PaintFigure.bend(2, 0.25f + 0.2f * sin(t * 0.35f), 0, 0); PaintFigure.bend(7, 0, 0.35f * sin(t * 0.3f), 0);
        HOUND.draw(m, cos(a) * d, 0.05f - 1.6f * (1 - up), sin(a) * d, 0.082f, -a, 0, 0, 99, 0.1f, tone(left));
        float ex = 0, ey = 4.3f + 0.15f * sin(t * 0.1f);
        float open = up * (1 - 0.9f * span(t % 46, 36, 39, 40, 43));
        eyeOpen(m, ex, ey, -1.15f, 0.85f, open, left); eyeOpen(m, ex, ey, 1.15f, 0.85f, open, left); eyeOpen(m, ex, ey + 1.0f, 0, 0.62f, ease((t - 6) / 8), left);
        for (int i = 0, n = m.some(10, 6); i < n; i++) { float b = TAU * (i + 0.5f) / n; flame(m, cos(b) * r * 0.97f, 0.02f, sin(b) * r * 0.97f, -cos(b) * 0.5f, 1.3f * up, -sin(b) * 0.5f, 0.34f, t, i, CRIM, left); }
    }

    /** Hydra's Many Heads: a black pool opens under him and three heads of the hydra rise from it on long necks, weave round him and lunge; each breathes its own gift: poison, a slowing violet, blood. */
    private static void heads(MagicMesh m, float t, float dur) {
        float left = 1 - smooth((t - dur + 10) / 10);
        pool(m, 0, 0, 0, 3.1f * ease(t / 6) * left, t, left);
        for (int h = 0; h < 3; h++) {
            float a = t * 0.05f + h * 2.0944f, grow = ease((t - h * 2) / 12) * left, lunge = span((t + h * 3.3f) % 10, 0, 2, 3.5f, 8), x = cos(a) * 2.2f, z = sin(a) * 2.2f;
            if (grow < 0.05f) continue;
            PaintFigure.rest();
            PaintFigure.bend(0, -0.18f + 0.12f * sin(t * 0.19f + h * 2) + 0.2f * lunge, 0, 0.1f * sin(t * 0.14f + h)); PaintFigure.bend(1, -0.16f + 0.2f * lunge, 0, 0.14f * sin(t * 0.17f + h * 3)); PaintFigure.bend(2, 0.3f + 0.22f * lunge, 0, 0); PaintFigure.bend(3, 0.05f - 0.3f * lunge, 0, 0);
            PaintFigure.bend(4, 0.25f + 0.5f * lunge, 0, 0);
            float s = 0.105f;
            HYDRA.draw(m, x, -36 * s * (1 - grow), z, s, PI / 2 - a, 0, 36 * s * (1 - grow), 99, 0.15f, tone(left));
            int col = h == 0 ? VENOM : h == 1 ? VIOLET : ROSE;
            float mx = cos(a) * (3.4f + 0.8f * lunge), mz = sin(a) * (3.4f + 0.8f * lunge), my = 3.0f - 0.7f * lunge;
            m.halo(x, 3.0f, z, 1.0f, 1.9f, alpha(col, 0.55f * grow));
            for (int i = 0, n = m.some(4, 2); i < n; i++) { float f = frac(t * 0.09f + i / 4f + h * 0.3f); m.streak(SPARK, true, mx + cos(a) * f * 0.8f, my - 1.9f * f * f, mz + sin(a) * f * 0.8f, 0, 0.45f * (1 - f) + 0.15f, 0, 0.1f * (1 - f), alpha(col, 0), alpha(col, grow)); }
            for (int i = 0; i < 2; i++) flame(m, cos(a + i - 0.5f) * 2.0f, 0.03f, sin(a + i - 0.5f) * 2.0f, 0, (1.0f + rnd(h, i)) * grow, 0, 0.3f, t, h * 2 + i, i == 0 ? CRIM : BOG, left);
        }
    }

    // ---------------------------------------------------------------- bursts
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        float e = clamp(t / dur);
        switch (spell) {
            case STRIKE -> bitten(m, t, e, p / 0.5f);
            case CLAW -> { if (p < 0.6f) bleed(m, t, e); else wound(m, t, e); }
            case STING -> { if (p < 0.6f) stuck(m, t, e); }
            case ROAR -> roarEnd(m, t, e, p);
            case FANG -> { if (p < 0.6f) bleed(m, t, e); else bite(m, t, e); }
            case RUSH -> thickHide(m, t, e);
            case HUNT -> { if (p < 0.45f) bleed(m, t, e); else nick(m, t, e); }
            case MANTLE -> mantle(m, t, e);
            case HIDE -> hide(m, t, e);
            case HEADS -> { if (p < 0.5f) bleed(m, t, e); else if (p < 0.9f) venom(m, t, e); else rising(m, t, e); }
            case REGROW -> regrow(m, t, e);
            case CERB -> snap(m, t, e, p / 0.35f);
            default -> { return false; }
        }
        return true;
    }

    /** The bolt's end: three black cuts tear down the air, great curved horns of the underworld stab up out of the ground all round, black fire stands among them. */
    private static void bitten(MagicMesh m, float t, float e, float p) {
        float g = ease(e * 4), left = 1 - smooth((e - 0.5f) / 0.5f);
        m.light(0, 0.2f, 0, 2.0f, ROSE, 1 - smooth(e * 4));
        pool(m, 0, -0.97f, 0, 1.9f * g, t, left);
        for (int i = 0, n = m.some(7, 5); i < n; i++) {
            float a = TAU * i / n + 0.5f, c = cos(a), s = sin(a), k = g * left, d = 1.1f + 0.8f * g, high = (i % 2 == 0 ? 2.3f : 1.5f) * k;
            point3(m, c * d, -1.1f, s * d, c * 0.7f * k, high * 0.75f, s * 0.7f * k, 0.3f * k, 0.26f * k, 0.25f, 0.8f, 5, i, INK, i % 2 == 0 ? CRIM : VIOLET, 1);
            point3(m, c * (d + 0.55f * k), -1.1f + high * 0.6f, s * (d + 0.55f * k), -c * 0.15f * k, high * 0.62f, -s * 0.15f * k, 0.14f * k, 0.13f * k, 0.15f, 0.8f, 4, i, ASH, BONE, 1);
        }
        for (int i = 0; i < 3; i++) gash(m, -0.3f, 2.4f - 0.15f * i, -1.6f + 1.0f * i, -0.3f, -0.9f, -0.6f + 1.0f * i, -0.2f, 0, 0.65f, 0.3f, ease((e - 0.04f * i) * 4), left);
        for (int i = 0, n = m.some(6, 4); i < n; i++) { float a = TAU * i / n; flame(m, cos(a) * 0.8f * g, -0.9f, sin(a) * 0.8f * g, cos(a) * 0.5f, (1.8f + 1.4f * rnd(i, 3)) * g, sin(a) * 0.5f, 0.42f, t, i, i % 2 == 0 ? CRIM : VIOLET, left); }
        drops(m, 0, 0, 0, 1.8f, e, 10, 4); clods(m, 0, -0.9f, 0, 2.2f, e, 9, 0.17f, 5);
    }

    /** Claw Rend's third blow: the wound opens, a great ragged cross hangs in the air and blood falls from it. */
    private static void wound(MagicMesh m, float t, float e) {
        float h = e;
        float left = 1 - smooth((h - 0.5f) / 0.5f), g = ease(h * 5);
        m.light(0, 0.3f, 0, 1.6f, ROSE, 1 - smooth(h * 4));
        for (int s = -1; s < 2; s += 2) gash(m, -0.3f, 1.8f, s * 1.5f, -0.3f, -0.9f, -s * 1.5f, -0.25f, 0.25f * s, 0.2f, 0.34f, g, left);
        drops(m, 0, 0.4f, 0, 2.0f, h, 16, 7);
        pool(m, 0, -1.0f, 0, 1.4f * ease(h * 2) * left, t, left * 0.9f);
    }

    /** A bleeding wound that ticks: a small torn cut and drops. */
    private static void bleed(MagicMesh m, float t, float e) {
        float left = 1 - smooth((e - 0.5f) / 0.5f);
        for (int i = 0; i < 2; i++) gash(m, -0.4f, 1.1f - 0.45f * i, -0.75f + 0.55f * i, -0.4f, -0.2f - 0.45f * i, 0.25f + 0.55f * i, -0.1f, 0.15f, 0, 0.17f, ease(e * 4), left);
        drops(m, 0, 0.2f, 0, 1.7f, e, 9, 2);
    }

    /** A pulse of the hunting ground on one prey: a snare of great bone fangs snaps up out of a black pool and closes over its head, three rakes tear it, an eye marks it. */
    private static void nick(MagicMesh m, float t, float e) {
        float left = 1 - smooth((e - 0.6f) / 0.4f), up = ease(e * 6), shut = smooth((e - 0.1f) / 0.22f);
        pool(m, 0, -0.97f, 0, 1.9f * up, t, left);
        for (int i = 0; i < 6; i++) { float a = TAU * i / 6 + 0.4f, c = cos(a), s = sin(a); tusk(m, c * 1.65f, -1.0f, s * 1.65f, -c * (1.1f * shut - 0.25f), -s * (1.1f * shut - 0.25f), (i % 2 == 0 ? 3.6f : 3.0f) * up, 0.36f, left); }
        for (int i = -1; i < 2; i++) gash(m, -0.5f, 2.0f, 0.9f + 0.6f * i, -0.5f, -0.7f, -0.9f + 0.6f * i, -0.2f, 0.15f, 0.2f, 0.22f, ease((e - 0.18f) * 4) - 0.06f * (i + 1), left);
        eyeOpen(m, 0, 3.1f, 0, 0.75f, ease((t - 2) / 3), left);
        m.light(0, 0.3f, 0, 1.6f, ROSE, span(e, 0.15f, 0.3f, 0.3f, 0.6f));
        drops(m, 0, 0.3f, 0, 1.6f, e, 10, 5);
    }

    /** A quill has struck: the prey bristles with a great burr of black and bone quills, poison leaping from it. */
    private static void stuck(MagicMesh m, float t, float e) {
        float left = 1 - smooth((e - 0.6f) / 0.4f), in = 0.9f * (1 - ease(t / 2));
        for (int i = 0, n = m.some(11, 9); i < n; i++) {
            float a = i * 2.39996f, dy = mix(-0.35f, 0.95f, (i + 0.5f) / n), q = (float) Math.sqrt(1 - dy * dy), dx = cos(a) * q, dz = sin(a) * q, k = i % 3 == 0 ? 1.2f : 1, far = 2.1f * k + in, mid = 0.95f * k + in;
            point3(m, dx * mid, 0.2f + dy * mid, dz * mid, dx * (far - mid), dy * (far - mid), dz * (far - mid), 0.17f, 0.09f, 0.3f, 1, 5, i, NIGHT, VIOLET, left);
            point3(m, dx * mid, 0.2f + dy * mid, dz * mid, -dx * 0.85f, -dy * 0.85f, -dz * 0.85f, 0.14f, 0.13f, 0.1f, 1, 5, i, ASH, BONE, left);
            point3(m, dx * far, 0.2f + dy * far, dz * far, dx * 0.4f, dy * 0.4f, dz * 0.4f, 0.11f, 0.02f, 0.4f, 0.6f, 4, i, BLOOD, ROSE, left);
        }
        m.halo(0, 0.2f, 0, 0.5f, 1.5f, alpha(VENOM, 0.55f * left));
        sparks(m, 0, 0.2f, 0, 2.2f, e, 14, 8, PALE, VENOM);
        ripple(m, 0, -0.92f, 0, 0, 1, 0, 2.0f, e, VENOM);
    }

    /** The end of the roar, far down the cone: the wave breaks on the ground in a great saw-toothed ring with fangs of bone. */
    private static void roarEnd(MagicMesh m, float t, float e, float p) {
        float h = e;
        float left = 1 - smooth((h - 0.45f) / 0.55f), g = ease(h * 3);
        saw(m, 0, -0.9f, 0, 0, 1, 0, 0.6f + 2.8f * g, 22, 0.12f, -h, left);
        m.light(0, 0.2f, 0, 2.0f, ROSE, 1 - smooth(h * 3));
        for (int i = 0, n = m.some(10, 6); i < n; i++) { float a = TAU * i / n, d = 2.6f * g; tusk(m, cos(a) * d, -1.0f, sin(a) * d, cos(a), sin(a), 1.5f * g * left, 0.2f, left); }
        for (int i = 0, n = m.some(7, 4); i < n; i++) { float a = i * 2.4f; flame(m, cos(a) * 1.4f, -0.9f, sin(a) * 1.4f, 0, 2.4f * g, 0, 0.45f, t, i, VIOLET, left); }
        clods(m, 0, -0.9f, 0, 3.0f, h, 12, 0.22f, 3);
    }

    /** The bite: jaws as large as a door shut on the prey from above and below, then the life taken flows back to him. */
    private static void bite(MagicMesh m, float t, float e) {
        float shut = smooth((t - 3) / 2.5f), left = 1 - smooth((e - 0.62f) / 0.28f), open = (1 - shut) * 1.6f + 0.15f, s = 0.14f * (0.6f + 0.4f * ease(t / 3));
        float x = 13 * s;                                                           // the middle of the jaws on the prey, teeth toward him
        PaintFigure.rest(); PaintFigure.bend(1, -0.55f * (1 - shut), 0, 0); PaintFigure.bend(2, 0.55f * (1 - shut), 0, 0);
        MAW.draw(m, x, open, 0, s, -PI / 2, 0, open - 0.1f, 99, 0.1f, tone(left));
        MAW.draw(m, x, -open, 0, s, -PI / 2, 0, -99, -open - 0.1f, 0.1f, tone(left));
        m.halo(0, 0.2f, 0, 1.6f, 3.0f, alpha(CRIM, 0.55f * left));
        for (int i = 0, n = m.some(8, 5); i < n; i++) { float a = TAU * i / n; flame(m, 1.3f, 0.2f + sin(a) * (1.1f + open), cos(a) * 1.7f, 1.0f, sin(a) * 1.1f, cos(a) * 1.8f, 0.42f, t, i, i % 2 == 0 ? CRIM : VIOLET, left); }
        if (t > 5) {
            float h = clamp((t - 5) / 15f);
            m.light(-0.4f, 0.1f, 0, 1.7f, ROSE, 1 - smooth(h * 4)); drops(m, -0.3f, 0, 0, 2.6f, h, 22, 6); pool(m, 0, -0.97f, 0, 2.0f * ease(h * 2) * left, t, left);
            for (int i = 0, n = m.some(6, 4); i < n; i++) { float f = clamp(h * 1.5f - i * 0.08f); if (f <= 0 || f >= 1) continue; float a = i * 2.4f; m.streak(RIBBON, true, -0.5f - 2.6f * f, 0.2f + sin(a) * 1.3f * sin(PI * f), cos(a) * 1.3f * sin(PI * f), 0.8f, 0, 0, 0.12f * (1 - f), alpha(0xFF6AE86A, 0), alpha(0xFFC8FFB0, 1 - f * f)); }
        }
    }

    /** The end of the rush, round him: thick hide settles (a ring of black thorns) and the speed of the beast streams off him. */
    private static void thickHide(MagicMesh m, float t, float e) {
        float g = ease(e * 3.5f), left = 1 - smooth((e - 0.55f) / 0.45f);
        ripple(m, 0, -0.92f, 0, 0, 1, 0, 3.0f, 0.15f + 0.8f * e, CRIM);
        for (int i = 0, n = m.some(10, 6); i < n; i++) {
            float a = TAU * i / n + 0.3f, c = cos(a), s = sin(a), k = g * left, d = 1.25f + 0.25f * (i % 2);
            point3(m, c * d, -1.05f, s * d, c * 0.55f * k, (1.0f + 0.45f * (i % 2)) * k, s * 0.55f * k, 0.22f * k, 0.18f * k, 0.3f, 0.6f, 5, i, INK, i % 2 == 0 ? CRIM : VIOLET, 1);
            point3(m, c * (d + 0.3f * k), -1.05f + 0.6f * k, s * (d + 0.3f * k), c * 0.6f * k, 0.3f * k, s * 0.6f * k, 0.08f * k, 0.07f * k, 0.2f, 1, 4, i, ASH, BONE, 1);
        }
        for (int i = 0, n = m.some(6, 4); i < n; i++) { float a = TAU * i / n; flame(m, cos(a) * 1.0f, -0.9f + 1.6f * e, sin(a) * 1.0f, -cos(a) * 0.3f, 1.1f, -sin(a) * 0.3f, 0.24f, t, i, i % 2 == 0 ? CRIM : VIOLET, left); }
        swirl(m, -0.95f, 1.5f, 1.6f, 1.1f, 3, t * 0.45f, 0.12f, CRIM, ROSE, left);
    }

    /** Demon Beast Mantle: black fire climbs from the ground and the beast's pelt closes on him: horned hood with its eyes, spiked shoulders, claws over his hands, a barbed tail. */
    private static void mantle(MagicMesh m, float t, float e) {
        float rise = ease(t / 12), left = 1 - smooth((e - 0.82f) / 0.18f), s = 0.067f;
        PaintFigure.rest(); PaintFigure.bend(2, 0, 0, 0.55f * (1 - rise) + 0.12f); PaintFigure.bend(3, 0, 0, -0.55f * (1 - rise) - 0.12f); PaintFigure.bend(5, 0.12f * sin(t * 0.35f), 0.35f * sin(t * 0.27f), 0); PaintFigure.bend(4, 0.12f + 0.08f * sin(t * 0.5f), 0, 0);
        PELT.draw(m, 0, -1.05f - 0.25f * (1 - rise), 0, s, PI / 2, 0, -99, -0.2f + 2.9f * rise, 0.35f, tone(left));
        for (int i = 0, n = m.some(10, 6); i < n; i++) {
            float a = TAU * i / n + t * 0.05f, f = frac(t * 0.06f + rnd(i, 2));
            flame(m, cos(a) * 1.15f, -0.98f + 1.5f * f, sin(a) * 1.15f, -cos(a) * 0.3f, (0.5f + 0.8f * rnd(i, 3)) * (1 - 0.5f * f), -sin(a) * 0.3f, 0.3f * (1 - 0.6f * f), t, i, i % 2 == 0 ? CRIM : VIOLET, left * (1 - smooth((t - 26) / 14) * 0.6f));
        }
        pool(m, 0, -0.98f, 0, 1.9f * ease(t / 8) * (1 - smooth((t - 22) / 16)), t, left);
        swirl(m, -0.95f, 2.6f * rise, 1.5f, 0.8f, 3, t * 0.4f, 0.16f, CRIM, ROSE, span(t, 0, 3, 12, 20));
        float flash = span(t, 11, 13, 14, 20);
        if (flash > 0) { eyeOpen(m, -0.7f, 2.1f, 0, 0.62f, ease((t - 11) / 3), flash); }
        for (int k = -1; k < 2; k += 2) m.halo(0, -0.25f, k * 0.6f, 0.4f, 0.55f, alpha(CRIM, 0.45f * rise * left));
    }

    /** Underworld Hide: plates of hydra hide with thorns burst from the ground in a ring, turn round him and lock into a shell, their thorns outward. */
    private static void hide(MagicMesh m, float t, float e) {
        float left = 1 - smooth((e - 0.8f) / 0.2f), lock = smooth((t - 8) / 8), spin = (1 - lock) * (1 - lock) * 2.4f, sink = smooth((e - 0.82f) / 0.18f);
        for (int i = 0, n = m.some(6, 5); i < n; i++) {
            float a = TAU * i / n + spin + 0.52f, k = ease((t - i * 0.7f) / 7), d = mix(2.5f, 1.5f, lock) - 0.6f * sink, y = -0.3f - 1.5f * (1 - k);
            if (k < 0.04f) continue;
            PaintFigure.rest();
            SCUTE.draw(m, cos(a) * d, y, sin(a) * d, 0.072f * k, PI / 2 - a, 0, -y - 1.0f, 99, 0.2f, tone(left));
            m.halo(cos(a) * d, y, sin(a) * d, 0.4f, 0.8f, alpha(VENOM, 0.3f * left * k));
        }
        ripple(m, 0, -0.92f, 0, 0, 1, 0, 3.0f, t / 14, VENOM);
        float shock = (t - 16) / 14f;
        if (shock > 0 && shock < 1) { ripple(m, 0, -0.3f, 0, 0, 1, 0, 3.2f, 0.2f + 0.7f * shock, ROSE); for (int i = 0, n = m.some(10, 6); i < n; i++) { float a = TAU * i / n; point3(m, cos(a) * (1.6f + shock), -0.3f, sin(a) * (1.6f + shock), cos(a) * 0.7f, 0, sin(a) * 0.7f, 0.1f * (1 - shock), 0.08f * (1 - shock), 0.2f, 1, 4, i, ASH, BONE, 1); } }
        for (int i = 0, n = m.some(6, 4); i < n; i++) { float a = TAU * i / n; flame(m, cos(a) * 1.6f, -0.98f, sin(a) * 1.6f, 0, 0.9f * ease(t / 8), 0, 0.26f, t, i, BOG, left); }
    }

    /** The venom bite of a hydra head on the prey: two rows of fangs and a splash of poison. */
    private static void venom(MagicMesh m, float t, float e) {
        float left = 1 - smooth((e - 0.5f) / 0.5f), g = ease(e * 5);
        for (int s = -1; s < 2; s += 2) for (int i = -2; i < 3; i++) {
            float y = s * mix(2.3f, 0.75f, g) + 0.2f;
            point3(m, -0.75f + 0.2f * i * i, y - s * 0.08f * i * i, i * 0.58f, 0, -s * (i == -2 || i == 2 ? 1.25f : 0.8f), 0, 0.24f, 0.2f, 0.15f, 1, 4, 0, ASH, BONE, left);
            if (i < 2) { float y2 = y - s * 0.08f * (i + 1) * (i + 1); m.node(-0.75f + 0.2f * i * i, y - s * 0.08f * i * i, i * 0.58f, 0.4f, 0.4f, alpha(VENOM, left)); m.node(-0.75f + 0.2f * i * i, y - s * 0.08f * i * i + s * 0.42f, i * 0.58f, 0.4f, 0.4f, alpha(INK, left)); m.node(-0.75f + 0.2f * (i + 1) * (i + 1), y2, (i + 1) * 0.58f, 0.4f, 0.4f, alpha(VENOM, left)); m.node(-0.75f + 0.2f * (i + 1) * (i + 1), y2 + s * 0.42f, (i + 1) * 0.58f, 0.4f, 0.4f, alpha(INK, left)); m.net(MOON, false, 2); }
        }
        ripple(m, 0, -0.92f, 0, 0, 1, 0, 2.4f, e, VENOM);
        sparks(m, 0, 0.2f, 0, 2.4f, e, 16, 3, PALE, VENOM);
        for (int i = 0, n = m.some(5, 3); i < n; i++) { float a = i * 2.4f; flame(m, cos(a) * 0.55f, -0.9f, sin(a) * 0.55f, 0, 1.7f * g, 0, 0.26f, t, i, BOG, left); }
    }

    /** The hydra wakes: black water leaps up round him as the heads break out. */
    private static void rising(MagicMesh m, float t, float e) {
        float g = ease(e * 2.5f), left = 1 - smooth((e - 0.45f) / 0.55f);
        ripple(m, 0, -0.92f, 0, 0, 1, 0, 3.4f, e, VENOM);
        for (int i = 0, n = m.some(9, 6); i < n; i++) { float a = -2.1f + 4.2f * i / (n - 1); flame(m, cos(a) * 2.8f, -0.98f, sin(a) * 2.8f, cos(a) * 0.3f, 2.1f * sin(PI * Math.min(1, e * 1.4f)), sin(a) * 0.3f, 0.28f, t, i, i % 2 == 0 ? CRIM : VIOLET, left); }
        clods(m, 0, -0.95f, 0, 2.8f, e, 9, 0.11f, 11);
    }

    /** Hydra's Regrowth: two magic circles open beside him; from each a hydra neck grows, is cut, and grows two heads for one; sinews of the same magic stitch him whole. */
    private static void regrow(MagicMesh m, float t, float e) {
        float left = 1 - smooth((e - 0.82f) / 0.18f), cut = smooth((t - 16) / 3), grown = ease((t - 19) / 11);
        for (int s = -1; s < 2; s += 2) {
            float g = ease(t / 7), z = s * 2.1f;
            m.sigil(SIGIL_NATURE, 0, 0.45f, s * 2.35f, 0.15f, 0, -s, 1.45f * g, s * t * 0.08f, 0.1f, clamp(t / 9), smooth((e - 0.84f) / 0.16f), alpha(ROSE, left), alpha(VENOM, left));
            float sc = 0.062f, tall = 36 * sc;
            if (cut < 1) {                                                        // the first neck, then its head is taken
                PaintFigure.rest(); PaintFigure.bend(0, 0, 0, 0); PaintFigure.bend(2, 0.2f, 0, 0); PaintFigure.bend(4, 0.5f, 0, 0);
                HYDRA.draw(m, 0, -1.0f, z, sc, PI / 2 - s * 0.35f, 0, 0, tall * ease(t / 12) * (1 - 0.42f * cut), 0.2f, tone(left));
            }
            if (cut > 0) {
                for (int k = -1; k < 2; k += 2) {
                    PaintFigure.rest(); PaintFigure.bend(0, 0, 0, 0); PaintFigure.bend(1, k * 0.38f, 0, k * 0.25f); PaintFigure.bend(2, -k * 0.18f, 0, 0); PaintFigure.bend(3, 0.1f, 0, 0); PaintFigure.bend(4, 0.35f + 0.3f * sin(t * 0.6f + k), 0, 0);
                    HYDRA.draw(m, 0, -1.0f, z, sc, PI / 2 - s * 0.2f, 0, 0, tall * (0.55f + 0.5f * grown), 0.2f, tone(left));
                }
                float burst = (t - 16) / 10f;
                if (burst > 0 && burst < 1) { drops(m, 0, 0.3f, z, 1.4f, burst, 8, 3 + s); m.light(0, 0.3f, z, 1.0f, 0xFFB8FF90, 1 - burst); }
            }
        }
        for (int k = 0; k < 4; k++) {                                             // the sinews that stitch
            int n = m.some(16, 9); float phase = k * TAU / 4, reach = clamp((t - 3 - k) / 14);
            for (int i = 0; i <= n; i++) { float f = i / (float) n * reach, a = phase + f * 7 + t * 0.12f, d = mix(2.1f, 0.5f, f); m.point(cos(a) * d * (1 - f * 0.2f), -0.9f + 1.9f * f + 0.1f * sin(f * 20 + k), sin(a) * d, 0.065f * sin(PI * Math.min(1, 0.08f + 0.9f * f / Math.max(0.05f, reach))) + 0.01f, alpha(k % 2 == 0 ? BLOOD : NIGHT, left)); }
            m.ribbon(RIBBON, false, 1.5f, -t * 0.1f);
        }
        for (int i = 0, n = m.some(14, 8); i < n; i++) { float f = frac(t * 0.045f + rnd(i, 1)), a = i * 2.4f, d = 0.7f + 0.8f * rnd(i, 2), q = 0.11f * sin(PI * f) * left; if (q < 0.015f) continue; float x = cos(a) * d, y = -0.9f + 1.6f * f, z = sin(a) * d;
            m.streak(RIBBON, false, x - q, y, z, 2 * q, 0, 0, q * 0.42f, 0xFFB8FF90, 0xFFB8FF90); m.streak(RIBBON, false, x, y - q, z, 0, 2 * q, 0, q * 0.42f, 0xFFB8FF90, 0xFFB8FF90); }
        pool(m, 0, -0.98f, 0, 1.5f * ease(t / 8) * left, t, left);
    }

    /** A head of Cerberus closes on its prey: two arcs of fangs snap shut, and a mote of life goes back. */
    private static void snap(MagicMesh m, float t, float e, float p) {
        float left = 1 - smooth((e - 0.55f) / 0.45f), shut = smooth(e * 5), r = 1.7f;
        for (int s = -1; s < 2; s += 2) for (int i = 0; i < 7; i++) {
            float a = (i - 3) * 0.36f, y = 0.15f + s * (mix(2.1f, 0.7f, shut) - 0.6f * (1 - cos(a))), z = sin(a) * r;
            point3(m, 0.3f - cos(a), y, z, 0, -s * (i == 1 || i == 5 ? 0.9f : 0.55f), -z * 0.1f, 0.16f, 0.14f, 0.15f, 1, 4, 0, ASH, BONE, left);
            if (i < 6) { float b = (i - 2) * 0.36f, y2 = 0.15f + s * (mix(2.1f, 0.7f, shut) - 0.6f * (1 - cos(b)));
                m.node(0.3f - cos(a), y + s * 0.02f, z, 0.4f, 0.4f, alpha(CRIM, left)); m.node(0.3f - cos(a), y + s * 0.4f, z, 0.4f, 0.4f, alpha(INK, left)); m.node(0.3f - cos(b), y2 + s * 0.02f, sin(b) * r, 0.4f, 0.4f, alpha(CRIM, left)); m.node(0.3f - cos(b), y2 + s * 0.4f, sin(b) * r, 0.4f, 0.4f, alpha(INK, left)); m.net(MOON, false, 2); }
        }
        eyeOpen(m, -0.3f, 1.75f, 0, 0.42f, ease(e * 4), left);
        m.light(0, 0.2f, 0, 1.5f, ROSE, 1 - smooth(e * 3));
        drops(m, 0, 0.2f, 0, 2.0f, e, 12, 8);
    }
}
