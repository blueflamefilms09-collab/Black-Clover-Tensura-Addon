package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;
import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSoft.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Mud Magic: thick wet brown mud. Blocky clods and pixel mud surfaces, glinting ropes, crowns and globs, a great hand, a mud man, bog plates and a wall of packed mud. */
final class MudSpells extends MagicArt {
    private static final String[] PAGES = {"attribute_bolt", "attribute_cut", "attribute_field", "attribute_domain", "attribute_guard", "mud_golem", "mud_spout", "mud_wall", "mud_shackle", "mud_barrage",
        "mud_splash", "mud_slide", "grasping_mud", "mud_armor", "quagmire", "ultimate_mud"};
    private static final int KIT = picture("magic_kit_mud");
    private static final PaintFigure BALL = new PaintFigure("mud_ball", KIT), BITS = new PaintFigure("mud_bits", KIT), HAND = new PaintFigure("mud_hand", KIT), MAN = new PaintFigure("mud_man", KIT),
        PLATE = new PaintFigure("mud_plate", KIT), WALL = new PaintFigure("mud_wall", KIT), CUFF = new PaintFigure("mud_cuff", KIT), SPIKE = new PaintFigure("mud_spike", KIT);
    private static final int BROWN = 0xFFB4743C, WET = 0xFFF2F8FF, DARK = 0xFF4A2A12, TAN = 0xFFECC284, AMBER = 0xFFFFB238, WHITE = 0xFFFFFFFF, SHADE = 0xFF9C826C;
    /** The tiles of the sheet, and the loose things of mud_bits. */
    private static final int SOAKED = 0, SKIN = 1, CRACKED = 2, FOAM = 3, CLOD = 0, STONE = 1, TURF = 2, LOG = 4, REED = 5;
    private static final float[] Q = new float[20];
    private static final int[] C = new int[4];

    @Override String[] pages() { return PAGES; }
    @Override boolean turns(int spell) { return spell == 4; }
    @Override float blow(int spell, float dur) { return spell == 15 && dur > 180 + 20 ? 180 : -1; }
    static float dark(float t, float hit, float most) { float e = t - hit; return e < 0 || e > 8 ? 0 : most * smooth(e / 1.2f) * (1 - smooth((e - 2.5f) / 5.5f)); }

    // ------------------------------------------------------------------ parts
    /** A corner of the next pixel face. */
    private static void corner(int k, float x, float y, float z, int colour) { Q[k * 5] = x; Q[k * 5 + 1] = y; Q[k * 5 + 2] = z; C[k] = colour; }
    /** One face of one block of the sheet's mud (16 by 16 pixels); {@code cell} picks which. */
    private static void emit(MagicMesh m, int kind, int cell) {
        float u = kind / 8f + (cell & 3) / 32f + 0.0005f, v = 0.875f + (cell >> 2 & 3) / 32f + 0.0005f, d = 1 / 32f - 0.001f;
        Q[3] = u; Q[4] = v; Q[8] = u + d; Q[9] = v; Q[13] = u + d; Q[14] = v + d; Q[18] = u; Q[19] = v + d;
        m.face(KIT, false, Q, C);
    }
    private static int lit(float nx, float ny, float nz) { return shade(SHADE, WHITE, nx, ny, nz); }

    private static void clod(MagicMesh m, int what, float x, float y, float z, float size, float rx, float ry) {
        size *= 0.25f + 0.75f * smooth((len(m.eye(0) - x, m.eye(1) - y, m.eye(2) - z) - 1.5f) / 3.5f);      // a clod passing your eye does not fill the view
        if (size < 0.012f) return;
        PaintFigure.rest(); PaintFigure.bend(what, rx, ry, rx * 0.4f); BITS.part(m, what, x, y, z, size / 10);      // size: blocks across
    }

    private static void ball(MagicMesh m, float x, float y, float z, float wide, float yaw, float roll) {
        if (wide < 0.05f) return;
        PaintFigure.rest(); BALL.draw(m, x, y, z, wide / 16, yaw, roll, -99, 99, 0.1f, WHITE);
    }

    /** A corner of something round and wet: dark underneath, brown where the light falls, nearly white where it glints at you. */
    private static void slick(MagicMesh m, int k, float x, float y, float z, float nx, float ny, float nz) {
        float l = Math.max(1e-5f, len(nx, ny, nz)); nx /= l; ny /= l; nz /= l;
        float vx = m.eye(0) - x, vy = m.eye(1) - y, vz = m.eye(2) - z; l = Math.max(1e-5f, len(vx, vy, vz)); vx = vx / l + 0.36f; vy = vy / l + 0.86f; vz = vz / l + 0.36f; l = Math.max(1e-5f, len(vx, vy, vz));
        float s = Math.max(0, (nx * vx + ny * vy + nz * vz) / l); s *= s; s *= s; s *= s; s *= s;
        float rim = 1 - Math.abs(nx * (m.eye(0) - x) + ny * (m.eye(1) - y) + nz * (m.eye(2) - z)) / Math.max(1e-4f, len(m.eye(0) - x, m.eye(1) - y, m.eye(2) - z)); rim *= rim * rim;       // a wet bright edge
        corner(k, x, y, z, blend(blend(shade(0xFF4C2A10, 0xFFCC8C4C, nx, ny, nz), 0xFFF0C890, 0.75f * rim), 0xFFF2F8FF, 0.95f * s));
    }
    private static final float[] RP = new float[3 * 2 * 20], RN = new float[3 * 2 * 20];

    /** A rope of liquid mud through the first n points of X, Y, Z with the half widths W. */
    private static void mrope(MagicMesh m, int n, int sides, float left) {
        float px = 0.31f, py = 0.2f, pz = 0.93f; sides = Math.min(19, m.some(sides, 4));
        for (int i = 0; i < n; i++) {
            int a = Math.max(0, i - 1), b = Math.min(n - 1, i + 1); float dx = X[b] - X[a], dy = Y[b] - Y[a], dz = Z[b] - Z[a], l = Math.max(1e-5f, len(dx, dy, dz)); dx /= l; dy /= l; dz /= l;
            float k = px * dx + py * dy + pz * dz; px -= k * dx; py -= k * dy; pz -= k * dz; l = Math.max(1e-5f, len(px, py, pz)); px /= l; py /= l; pz /= l;
            float qx = dy * pz - dz * py, qy = dz * px - dx * pz, qz = dx * py - dy * px;
            int now = (i & 1) * 60, was = 60 - now;
            for (int s = 0; s <= sides; s++) { float g = TAU * s / sides, c = cos(g), e = sin(g), nx = px * c + qx * e, ny = py * c + qy * e, nz = pz * c + qz * e; int o = now + s * 3; RN[o] = nx; RN[o + 1] = ny; RN[o + 2] = nz; RP[o] = X[i] + nx * W[i] * left; RP[o + 1] = Y[i] + ny * W[i] * left; RP[o + 2] = Z[i] + nz * W[i] * left; }
            if (i == 0) continue;
            for (int s = 0; s < sides; s++) {
                ring(m, 0, was + s * 3); ring(m, 1, was + s * 3 + 3); ring(m, 2, now + s * 3 + 3); ring(m, 3, now + s * 3);
                half(m, 1, s * 3 + i * 5);
            }
        }
    }
    private static void ring(MagicMesh m, int k, int o) { slick(m, k, RP[o], RP[o + 1], RP[o + 2], RN[o], RN[o + 1], RN[o + 2]); }
    /** A face with a quarter of a block's pixels (8 by 8). */
    private static void half(MagicMesh m, int kind, int cell) {
        float u = kind / 8f + (cell & 7) / 64f + 0.0004f, v = 0.875f + (cell >> 3 & 7) / 64f + 0.0004f, d = 1 / 64f - 0.0008f;
        Q[3] = u; Q[4] = v; Q[8] = u + d; Q[9] = v; Q[13] = u + d; Q[14] = v + d; Q[18] = u; Q[19] = v + d;
        m.face(KIT, false, Q, C);
    }

    /** A lump of liquid mud that wobbles, drawn out along v. */
    private static void mglob(MagicMesh m, float x, float y, float z, float vx, float vy, float vz, float r, float out, float t, int seed, int sides, float left) {
        r *= left; if (r < 0.02f) return;
        axes(vx, vy, vz); int n = m.some(sides, 5), rows = Math.max(4, n * 2 / 3);
        for (int k = 0; k < rows; k++) for (int i = 0; i < n; i++) {
            for (int c = 0; c < 4; c++) {
                int ck = k + (c > 1 ? 1 : 0), ci = (i + (c == 1 || c == 2 ? 1 : 0)) % n;
                float a = PI * ck / rows, b = TAU * ci / n, up = -cos(a), s = sin(a), wob = 1 + 0.12f * sin(b * 2 + t * 0.7f + seed) * s + 0.10f * sin(a * 3 - t * 0.5f + b + seed * 2), u = cos(b) * s, w = sin(b) * s, f = up * (up < 0 ? 1 + out : 1 - 0.12f * out);
                float ox = F[0] * f + (F[3] * u + F[6] * w), oy = F[1] * f + (F[4] * u + F[7] * w), oz = F[2] * f + (F[5] * u + F[8] * w);
                slick(m, c, x + ox * r * wob, y + oy * r * wob, z + oz * r * wob, ox, oy, oz);
            }
            half(m, 1, i + k * 9 + seed);
        }
    }

    /** A splash: a torn ring of liquid mud that leaps up along n and out from a place. {@code e} 0..1, then it falls flat and is gone. */
    private static void splashRing(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float reach, float high, float e, int teeth, int salt, float left) {
        if (e <= 0 || e >= 1 || left < 0.05f) return;
        float l = Math.max(1e-5f, len(nx, ny, nz)); nx /= l; ny /= l; nz /= l;
        float ux = ny, uy = -nx, uz = 0; l = len(ux, uy, uz); if (l < 0.1f) { ux = 1; uy = 0; } else { ux /= l; uy /= l; }
        float wx = ny * uz - nz * uy, wy = nz * ux - nx * uz, wz = nx * uy - ny * ux;
        float up = high * sin(PI * clamp(e * 0.95f + 0.05f)) * left, out = reach * (0.4f + 0.6f * ease(e * 1.5f)); int cols = m.some(teeth, 5) * 3;
        for (int i = 0; i < 2; i++) for (int k = 0; k < cols; k++) {
            for (int c = 0; c < 4; c++) {
                int ci = i + (c > 1 ? 1 : 0), ck = (k + (c == 1 || c == 2 ? 1 : 0)) % cols;
                float f = ci / 2f, a = TAU * ck / cols + salt, tooth = ck % 3 == 0 ? 1.1f + 0.4f * rnd(ck + salt, 3) : ck % 3 == 1 ? 0.78f : 0.62f, q = out * (0.55f + 0.45f * f * f + (ci == 2 && ck % 3 == 0 ? 0.1f : 0)), h = up * f * (ci == 2 ? tooth : 1);
                float rx = ux * cos(a) + wx * sin(a), ry = uy * cos(a) + wy * sin(a), rz = uz * cos(a) + wz * sin(a);
                slick(m, c, x + rx * q + nx * h, y + ry * q + ny * h, z + rz * q + nz * h, rx + nx * (0.9f - f), ry + ny * (0.9f - f), rz + nz * (0.9f - f));
            }
            if (i == 1) for (int c = 2; c < 4; c++) C[c] = blend(C[c], TAN, 0.55f);
            half(m, 1, k + i * 8 + salt);
        }
        for (int k = 0, n = reach > 1.3f ? cols / 3 : 0; k < n; k++) {           // a bead on each lobe
            float a = TAU * (3 * k) / cols + salt, q = out * 1.1f, h = up * (1.1f + 0.4f * rnd(3 * k + salt, 3));
            float rx = ux * cos(a) + wx * sin(a), ry = uy * cos(a) + wy * sin(a), rz = uz * cos(a) + wz * sin(a);
            mglob(m, x + rx * q + nx * h, y + ry * q + ny * h, z + rz * q + nz * h, rx * 0.4f + nx, ry * 0.4f + ny, rz * 0.4f + nz, 0.035f + 0.028f * reach, 0.5f, e * 20, k, 5, left);
        }
        for (int k = 0, n = cols / 3; k < n; k++) {                              // drops torn off them
            float a = TAU * (3 * k + 1) / cols + salt, fly = clamp((e - 0.2f - 0.15f * rnd(k, salt)) / 0.7f); if (fly <= 0 || fly >= 1) continue;
            float q = out * (1.15f + 0.5f * fly), h = up * (0.9f + 0.9f * rnd(k + salt, 5)) + high * (0.5f * fly - 1.1f * fly * fly);
            float rx = ux * cos(a) + wx * sin(a), ry = uy * cos(a) + wy * sin(a), rz = uz * cos(a) + wz * sin(a);
            drop(m, x + rx * q + nx * h, y + ry * q + ny * h, z + rz * q + nz * h, rx * reach * 0.1f + nx * high * (0.12f - 0.4f * fly), ry * reach * 0.1f + ny * high * (0.12f - 0.4f * fly), rz * reach * 0.1f + nz * high * (0.12f - 0.4f * fly), 0.05f + 0.035f * reach, (1 - fly * fly) * left);
        }
    }

    /** A drop flung along v, drawn out, with a glint at its head. */
    private static void drop(MagicMesh m, float x, float y, float z, float vx, float vy, float vz, float half, float left) {
        if (left < 0.04f || half < 0.01f) return;
        m.streak(STREAK, false, x - vx * 1.3f, y - vy * 1.3f, z - vz * 1.3f, vx * 1.3f, vy * 1.3f, vz * 1.3f, half * 1.15f, alpha(DARK, 0), alpha(BROWN, left));
        m.sprite(SOFT, false, x, y, z, half * 1.2f, 0, alpha(DARK, 0.9f * left));
        m.sprite(SPARK, false, x + half * 0.2f, y + half * 0.45f, z, half * 0.55f, 0, alpha(WET, left));
    }

    /** Clods, stones and drops thrown out of one place; {@code e} 0..1, they fall back to {@code ground}. */
    private static void spray(MagicMesh m, float x, float y, float z, float reach, float up, float e, int many, int salt, float ground, float size) {
        if (e <= 0 || e >= 1) return;
        float left = 1 - smooth((e - 0.7f) / 0.3f);
        for (int i = 0, n = m.some(many, many / 2); i < n; i++) {
            float a = i * 2.4f + salt, v = 0.45f + 0.55f * rnd(i + salt, 1), d = reach * v * ease(e), h = up * (0.4f + 0.6f * rnd(i + salt, 2)), py = Math.max(ground + 0.08f, y + h * (3.2f * e - 3.4f * e * e)), px = x + cos(a) * d, pz = z + sin(a) * d;
            if (i % 2 == 0) clod(m, i % 10 == 0 ? STONE : CLOD, px, py, pz, size * (0.8f + 0.7f * rnd(i, 3)) * left, e * 6 + i, i);
            else drop(m, px, py, pz, cos(a) * reach * 0.13f, h * (3.2f - 6.8f * e) * 0.09f, sin(a) * reach * 0.13f, size * (0.22f + 0.2f * rnd(i, 4)), left);
        }
    }

    /** A flat blot of pixel mud lying on the ground, ragged at its rim. */
    private static void blot(MagicMesh m, float x, float y, float z, float r, int kind, int salt, float thick) {
        if (r < 0.1f) return;
        float cell = Math.max(0.55f, r / 2.6f); int n = (int) Math.ceil(r * 1.1f / cell);
        for (int i = -n; i < n; i++) for (int j = -n; j < n; j++) {
            float mx = (i + 0.5f) * cell, mz = (j + 0.5f) * cell, edge = r * (1 + 0.13f * sin((float) Math.atan2(mz, mx) * 5 + salt) + 0.09f * sin((float) Math.atan2(mz, mx) * 9 - salt));
            if (mx * mx + mz * mz > (edge + 0.3f * cell) * (edge + 0.3f * cell)) continue;
            for (int k = 0; k < 4; k++) {
                float px = (i + (k == 1 || k == 2 ? 1 : 0)) * cell, pz = (j + (k > 1 ? 1 : 0)) * cell, q = (float) Math.sqrt(px * px + pz * pz), most = r * (1 + 0.13f * sin((float) Math.atan2(pz, px) * 5 + salt) + 0.09f * sin((float) Math.atan2(pz, px) * 9 - salt)), h = y + thick * clamp(1.4f - 1.5f * q / r);
                if (q > most) { px *= most / q; pz *= most / q; h = y; }
                corner(k, x + px, h, z + pz, lit(-px * thick / r, 1, -pz * thick / r));
            }
            emit(m, kind, i * 7 + j * 13 & 15);
        }
    }

    /** A thick strand standing or stretched from one place to another, sagging by {@code sag}, thin in the middle. */
    private static void strand(MagicMesh m, float x0, float y0, float z0, float x1, float y1, float z1, float sag, float thick, float waist, float left) {
        if (thick < 0.02f) return;
        for (int i = 0; i < 6; i++) { float f = i / 5f, s = sin(PI * f); X[i] = mix(x0, x1, f); Y[i] = mix(y0, y1, f) - sag * s; Z[i] = mix(z0, z1, f); W[i] = thick * (1 - waist * s) * (1 + 0.16f * sin(f * 11)); }
        mrope(m, 6, 6, left);
    }

    /** A lumpy rim of mud lying in a ring, as round a crater. */
    private static void rim(MagicMesh m, float x, float y, float z, float r, float thick, int salt, float left) {
        if (r < 0.2f) return;
        for (int i = 0; i < 19; i++) { float a = i * TAU / 18; float w = sin(i % 18 * 2.45f + salt); X[i] = x + cos(a) * r * (1 + 0.09f * w); Y[i] = y + thick * 0.8f * Math.max(0, sin(i % 18 * 1.4f + salt)); Z[i] = z + sin(a) * r * (1 + 0.09f * w); W[i] = thick * (1 + 0.75f * w); }
        mrope(m, 19, 7, left);
    }

    /** A bubble that swells out of the mud, hangs and bursts. */
    private static void bubble(MagicMesh m, float x, float y, float z, float big, float f, int seed, float left) {
        if (f < 0.72f) mglob(m, x, y - big * 0.4f * (1 - f), z, 0, 1, 0, big * smooth(f / 0.6f) * left, -0.15f, f * 20, seed, 8, 1);
        else splashRing(m, x, y, z, 0, 1, 0, big * 1.6f, big * 1.8f, (f - 0.72f) / 0.28f, 6, seed, left);
    }

    /** The height and the shade of the mud of the three grounds at a place: 0 the pit, 1 the quagmire, 2 the bog domain. */
    private static float level(int style, float x, float z, float t, float r) {
        float d = (float) Math.sqrt(x * x + z * z) / r;
        if (d > 0.97f) return 0.025f;
        if (style == 0) { float a = (float) Math.atan2(z, x), rim = (d - 0.84f) / 0.11f; return 0.04f + 0.62f * (float) Math.exp(-rim * rim) + 0.10f * d * (1 + sin(a * 3 + d * 11 + t * 0.3f)); }
        if (style == 1) return 0.09f + 0.075f * sin(x * 1.9f + t * 0.08f) * sin(z * 1.6f - t * 0.06f) + 0.05f * sin((x + z) * 3.1f + t * 0.1f);
        return 0.12f + 0.11f * sin(x * 1.1f - t * 0.13f) * sin(z * 1.2f + t * 0.11f) + 0.20f * Math.max(0, sin(d * 9 - t * 0.28f)) * d;
    }
    private static int tone(int style, float x, float z, float t, float r, float h) {
        float d = (float) Math.sqrt(x * x + z * z) / r, g = 0.05f, dx = level(style, x + g, z, t, r) - level(style, x - g, z, t, r), dz = level(style, x, z + g, t, r) - level(style, x, z - g, t, r);
        int c = lit(-dx * 7, 1, -dz * 7);
        if (style == 0) { float a = (float) Math.atan2(z, x), swirl = 0.5f + 0.5f * sin(a * 3 + d * 11 + t * 0.3f); c = blend(0xFF3C2210, c, clamp(d * 1.25f - 0.18f) * (0.45f + 0.55f * swirl)); }
        if (style == 1) c = blend(shade(0xFF4A3818, 0xFFB89048, -dx * 7, 1, -dz * 7), 0xFF7E942C, clamp(0.35f + 0.6f * sin(x * 1.3f) * sin(z * 1.5f)));      // the green scum of a bog
        if (style == 2) c = blend(0xFF8A5C36, c, 0.35f + h * 1.9f);
        return c;
    }

    /** Ground turned to mud: blocks of it, round at the rim, heaving. */
    private static void pool(MagicMesh m, int style, int kind, float r, float t, float grow) {
        float full = r * grow; if (full < 0.3f) return;
        float cell = Math.max(0.62f, full / (m.some(6, 4) - (style == 0 ? 0 : 1)));
        int n = (int) Math.ceil(full / cell);
        for (int i = -n; i < n; i++) for (int j = -n; j < n; j++) {
            float mx = (i + 0.5f) * cell, mz = (j + 0.5f) * cell;
            if (mx * mx + mz * mz > (full + 0.3f * cell) * (full + 0.3f * cell)) continue;
            for (int k = 0; k < 4; k++) {
                float x = (i + (k == 1 || k == 2 ? 1 : 0)) * cell, z = (j + (k > 1 ? 1 : 0)) * cell, q = (float) Math.sqrt(x * x + z * z), a = (float) Math.atan2(z, x), most = full * (1 + 0.06f * sin(a * 5 + 1) + 0.04f * sin(a * 11));
                if (q > most) { x *= most / q; z *= most / q; }
                float h = level(style, x, z, t, full);
                corner(k, x, h, z, tone(style, x, z, t, full, h));
            }
            emit(m, kind, i * 7 + j * 13 & 15);
        }
    }

    /** A thick column of mud standing from the ground, twisted, with a heavy head. */
    private static void column(MagicMesh m, float x, float ground, float z, float high, float thick, float t, int seed, float left) {
        if (high < 0.15f || thick < 0.04f) return;
        for (int j = 0; j < 8; j++) { float f = j / 7f; X[j] = x + thick * 0.35f * sin(f * 6 + t * 0.4f + seed) * f; Y[j] = ground + high * f; Z[j] = z + thick * 0.35f * cos(f * 5 + t * 0.35f + seed) * f;
            W[j] = thick * (1.25f - 0.75f * smooth(f * 1.7f) + 0.28f * smooth((f - 0.72f) / 0.28f)) * (1 + 0.12f * sin(j * 2.2f - t * 0.8f + seed)); }
        W[7] = thick * 0.25f; mrope(m, 8, 9, left);
    }

    // ------------------------------------------------------------------ casts
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        switch (spell) {
            case 0 -> mudBall(m, t, dur, len, p);
            case 1 -> wave(m, t, dur, len, p);
            case 2 -> pour(m, t, dur, len, p);
            case 8 -> thrownCuff(m, t, dur, len, p);
            case 11 -> slide(m, t, dur, len);
            case 12 -> grasp(m, t, dur, len, p);
            default -> { return false; }
        }
        return true;
    }

    /** Mud Ball: a lumpy blocky ball of mud tumbles off inside two thick coils of liquid mud, shedding drops; a splash ring leaps round the hand. */
    private static void mudBall(MagicMesh m, float t, float dur, float len, float p) {
        float x = 1.6f + Math.max(0, len - 1.6f) * clamp(t / (dur - 1)), grow = ease(t / 3f), end = 1 - smooth((t - dur + 5) / 5), wide = 1.55f * p * (0.55f + 0.45f * grow) * end;
        if (end < 0.04f) return;
        ball(m, x, 0, 0, wide, PI / 2, t * 0.55f);
        splashRing(m, x - 0.1f, 0, 0, -1, 0, 0, 1.5f * p, 0.9f * p, frac(t * 0.11f) * 0.8f + 0.1f, 8, 5, end);      // the air peels it back
        for (int k = 0; k < 4; k++) {                                        // where it has been it leaves a star of flung mud
            float u = 2.4f + k * Math.max(1.2f, (len - 2.4f) / 4), passed = (len - 1.6f > 0.1f) ? (u - 1.6f) / (len - 1.6f) * (dur - 1) : 99, a = (t - passed) / 14f;
            if (a <= 0 || a >= 1) continue;
            float q = p * (1.0f + 2.0f * ease(a)), sag = 1.1f * a * a, l = (1 - a) * end;
            for (int i = 0, n = m.some(9, 6); i < n; i++) {
                float an = i * TAU / n + k * 0.7f, qq = q * (0.75f + 0.4f * rnd(i + k * 11, 3));
                drop(m, u, sin(an) * qq - sag, cos(an) * qq, 0, sin(an) * 0.7f * p, cos(an) * 0.7f * p, 0.24f * p, l);
                if (i % 3 == 0) clod(m, CLOD, u - 0.3f, sin(an) * qq * 0.8f - sag, cos(an) * qq * 0.8f, 0.55f * p * l, a * 6 + i, i);
            }
        }
        for (int k = 0; k < m.some(3, 2); k++) {
            for (int i = 0; i < 14; i++) { float f = i / 13f, u = Math.max(1.4f, x - (1 - f) * 8f), a = u * 0.75f - t * 0.5f + k * TAU / 3, q = p * (0.7f + 1.5f * (1 - f)); X[i] = u; Y[i] = cos(a) * q; Z[i] = sin(a) * q; W[i] = p * (0.08f + 0.36f * f) * end; }
            mrope(m, 14, 6, 1);
        }
        for (int i = 0, n = m.some(14, 7); i < n; i++) {                        // shed as it goes: they sag
            float f = (i + 0.5f) / n, born = (len - 1.6f > 0.1f) ? f * (dur - 1) : 0, a = t - born; if (a < 0 || a > 11 || f * len > x) continue;
            float u = 1.6f + (len - 1.6f) * f, an = i * 2.4f, q = p * (0.5f + 0.09f * a);
            if (i % 2 == 0) clod(m, CLOD, u, sin(an) * q - 0.014f * a * a, cos(an) * q, 0.34f * p * (1 - a / 12), i + a * 0.4f, i);
            else mglob(m, u, sin(an) * q - 0.014f * a * a, cos(an) * q, 0.4f, -0.08f * a, 0, 0.17f * p * (1 - a / 12), 0.9f, t, i, 7, 1);
        }
        splashRing(m, 1.9f, 0, 0, 1, 0, 0, 1.7f * p, 0.9f * p, t / 9f, 10, 2, 1);
        spray(m, 1.9f, 0, 0, 2.0f * p, 0.9f * p, t / 11f, 12, 4, -1.4f, 0.2f * p);
    }

    /** The cross section of the breaker, from its tail to the lip that hangs over: how far ahead, how high. */
    private static final float[] WX = {-2.5f, -1.4f, -0.75f, -0.35f, 0.25f, 1.35f, 2.3f, 2.05f}, WY = {0, 0.2f, 0.7f, 1.65f, 2.4f, 2.5f, 1.8f, 0.85f};

    /** Mud Wave: a curling breaker of mud, taller than a knee and wider than three blocks, rolls down the line with a pale lip and leaves the ground coated. */
    private static void wave(MagicMesh m, float t, float dur, float len, float p) {
        float go = clamp(t / (dur * 0.62f)), at = mix(2.4f, len - 0.6f, go * (0.55f + 0.45f * go)), up = ease(t / 4f), fall = smooth((t - dur * 0.64f) / (dur * 0.36f)), s = 1.0f * p / 1.2f;
        float high = up * (1 - 0.9f * fall) * s * 0.78f, ground = -1.6f, wide = 2.3f * s * (0.75f + 0.25f * go) * (1 + 0.25f * fall);
        int cols = m.some(11, 7), rows = 7;
        for (int j = 0; j < cols; j++) for (int i = 0; i < rows; i++) {
            for (int k = 0; k < 4; k++) {
                int ci = i + (k > 1 ? 1 : 0), cj = j + (k == 1 || k == 2 ? 1 : 0);
                float g = cj / (float) cols * 2 - 1, side = 1 - g * g * g * g * g * g * g * g, wob = 1 + 0.13f * sin(cj * 2.1f + t * 0.9f) + 0.08f * sin(cj * 5.3f - t * 0.6f);
                float x = at + WX[ci] * s * (0.5f + 0.5f * up) - 0.6f * s * g * g + 0.16f * sin(cj * 3f + ci + t), y = ground + WY[ci] * high * (0.68f + 0.32f * side) * wob;
                float nx = -(WY[Math.min(rows, ci + 1)] - WY[Math.max(0, ci - 1)]), ny = WX[Math.min(rows, ci + 1)] - WX[Math.max(0, ci - 1)], l = Math.max(0.01f, len(nx, ny, 0));
                corner(k, x, Math.max(ground + 0.03f, y), g * wide, ci >= rows - 2 ? blend(lit(nx / l, ny / l, g * 0.4f), 0xFFF6FAFF, 0.75f) : blend(lit(nx / l, ny / l, g * 0.4f), 0xFF70481E, 0.55f * (1 - ci / (float) rows)));
            }
            emit(m, i >= rows - 3 ? FOAM : SOAKED, j * 3 + i);
        }
        for (int j = 0, n = m.some(8, 5); j < n; j++) {                          // the lip breaks into fat drops
            float g = (j + 0.5f) / n * 2 - 1, side = 1 - g * g * g * g, x = at + WX[7] * s - 0.6f * s * g * g, y = ground + WY[7] * high * side, f = frac(t * 0.13f + rnd(j, 3));
            mglob(m, x + 0.8f * f * s, y - 1.1f * f * f * s, g * wide, 1, -2 * f, g, s * (0.17f + 0.08f * rnd(j, 2)) * (1 - 0.6f * f) * up * (1 - fall), 0.9f, t, j, 7, 1);
        }
        for (int i = 0, n = m.some(18, 9); i < n; i++) {                        // froth torn up off the crest
            float g = (i + 0.5f) / n * 2 - 1, f = frac(t * 0.17f + rnd(i, 6)), x = at + (0.7f - 1.1f * f) * s - 0.6f * s * g * g, y = ground + high * (2.45f + 0.8f * sin(PI * f));
            drop(m, x, y, g * wide, -0.15f, 0.3f - 0.6f * f, 0, 0.14f * s, up * (1 - fall));
        }
        for (int i = 0, n = m.some(10, 6); i < n; i++) {                        // lumps riding in its foot
            float g = (i + 0.5f) / n * 2 - 1, f = frac(t * 0.11f + rnd(i, 4));
            clod(m, i % 4 == 0 ? STONE : CLOD, at + (-0.2f + 0.9f * f) * s - 0.9f * s * g * g, ground + 0.15f + 0.7f * sin(PI * f) * high, g * (wide + 0.25f), 0.42f * s * up * (1 - fall * 0.6f), f * 6 + i, i);
        }
        for (int i = 0, n = m.some(8, 4); i < n; i++) { float x = 1.5f + (len - 2) * (i + 0.5f) / n; if (x < at - 0.4f) blot(m, x, ground + 0.02f + 0.003f * i, (rnd(i, 8) - 0.5f) * 1.6f * s, s * (0.8f + 0.45f * rnd(i, 9)) * (1 - fall * 0.5f), SOAKED, i * 3, 0.06f); }
        spray(m, at + s, ground + 1.3f * high, 0, 2.6f * s, 1.3f * s, clamp((t - 3) / (dur - 3)), 20, 7, ground, 0.24f * s);
    }

    /** Mud Pit, the throw: a heavy hose of mud arches from the hand to the chosen ground and slaps down there. */
    private static void pour(MagicMesh m, float t, float dur, float len, float p) {
        float go = clamp(t / (dur * 0.72f)), h = clamp((t - dur * 0.72f) / (dur * 0.28f)), head = ease(go), tail = smooth((t - dur * 0.35f) / (dur * 0.6f)), high = Math.min(2.4f, 0.16f * len);
        if (head - tail > 0.03f) {
            for (int c = -1; c <= 1; c += 2) {
                for (int i = 0; i < 16; i++) { float f = mix(tail, head, i / 15f); X[i] = 1.4f + (len - 1.4f) * f; Y[i] = 4 * high * f * (1 - f); Z[i] = c * 1.7f * p * sin(PI * clamp(f * 0.85f + 0.15f)) + 0.12f * sin(f * 17 - t * 1.3f); W[i] = p * (0.2f + 0.36f * (i / 15f)) * (1 + 0.28f * sin(i * 1.9f - t * 1.7f + c)); }
                mrope(m, 16, 7, 1);
                float z = c * 1.7f * p * sin(PI * clamp(head * 0.85f + 0.15f));
                ball(m, 1.4f + (len - 1.4f) * head, 4 * high * head * (1 - head), z, 1.25f * p * (1 - h), PI / 2, t * 0.6f + c);
            }
            for (int i = 0, n = m.some(14, 7); i < n; i++) { float g = mix(tail, head, rnd(i, 3)), a = i * 2.4f; drop(m, 1.4f + (len - 1.4f) * g, 4 * high * g * (1 - g) + sin(a) * 1.0f * p - 0.4f * h, cos(a) * 2.2f * p, 0.4f, -0.25f, 0, 0.12f * p, 1); }
        }
        spray(m, 1.4f, -0.1f, 0, 2.4f * p, 0.9f * p, t / (dur * 0.8f), 14, 3, -1.4f, 0.2f * p);
        splashRing(m, len, 0, 0, 0, 1, 0, 2.4f * p, 1.7f * p, h, 11, 6, 1);
    }

    /** Mud Shackle, the throw: a spinning cuff of hardened mud, wider than a man, on two ropes of mud. */
    private static void thrownCuff(MagicMesh m, float t, float dur, float len, float p) {
        float go = clamp(t / (dur * 0.8f)), x = mix(1.5f, len, go), snap = smooth((t - dur * 0.8f) / (dur * 0.2f)), s = p * (0.19f - 0.10f * snap) * ease(t / 2.5f + 0.2f) * (1 + x / 45);
        PaintFigure.rest(); CUFF.draw(m, x, 0, 0, s, t * 0.9f, PI / 2 - 0.35f, -99, 99, 0.1f, WHITE);
        PaintFigure.rest(); CUFF.draw(m, x - 1.1f * (1 - snap), 0, 0, s * 0.72f, -t * 1.1f, PI / 2 + 0.3f, -99, 99, 0.1f, WHITE);
        for (int c = -1; c <= 1; c += 2) {
            for (int i = 0; i < 12; i++) { float f = i / 11f, u = 0.8f + (x - 0.8f) * f, a = sin(PI * f); X[i] = u; Y[i] = -0.35f * (1 - f) + 0.3f * a * sin(f * 10 - t + c) - 0.25f * a; Z[i] = c * (0.55f * (1 - f) + 10 * s * f + 0.45f * a); W[i] = p * (0.17f + 0.11f * f) * (1 + 0.3f * sin(i * 2.6f - t)); }
            mrope(m, 12, 6, 1);
        }
        for (int i = 0, n = m.some(8, 4); i < n; i++) { float a = i * TAU / n + t * 0.6f, q = 9 * s + 0.35f; clod(m, i % 3 == 0 ? STONE : CLOD, x - 0.6f, sin(a) * (q + 0.3f), cos(a) * (q + 0.3f), 0.45f * p * (1 - snap), t * 0.4f + i, i); }
        splashRing(m, len, 0, 0, -1, 0, 0, 1.4f * p, 0.8f * p, (t - dur * 0.78f) / (dur * 0.22f), 9, 4, 1);
    }

    /** Mud Slide: a rushing tongue of mud carries you; it throws up a wake to both sides and leaves a wet track with raised banks. Sent from where you were to where you are. */
    private static void slide(MagicMesh m, float t, float dur, float len) {
        float go = ease(t / (dur * 0.36f)), head = len * go, gone = smooth((t - dur * 0.6f) / (dur * 0.4f)), ground = -1.0f, left = 1 - gone;
        for (int i = 0, n = m.some(12, 6); i < n; i++) { float x = len * (i + 0.5f) / n; if (x < head + 0.3f) blot(m, x, ground + 0.02f + 0.004f * (i % 3), 0.3f * sin(i * 2.4f), (0.95f + 0.3f * rnd(i, 1)) * (1 - 0.6f * gone), SOAKED, i * 3, 0.07f); }
        if (head < 0.3f) return;
        int cols = m.some(8, 5);
        for (int c = -1; c <= 1; c += 2) for (int i = 0; i < cols; i++) for (int v = 0; v < 2; v++) {   // the wake: two standing sheets of mud, curled outward
            for (int k = 0; k < 4; k++) {
                int ci = i + (k == 1 || k == 2 ? 1 : 0), cv = v + (k > 1 ? 1 : 0);
                float f = ci / (float) cols, x = Math.max(0.2f, head + 0.5f - 5.5f * (1 - f)), g = cv / 2f, high = (0.4f + 0.9f * f * f + 0.18f * sin(ci * 2.6f + t * 0.5f)) * left * (ci == cols ? 0.5f : 1);
                float z = c * (0.6f + 0.7f * (1 - f) + 1.0f * g * g);
                corner(k, x - 0.5f * g, ground + 0.04f + high * sin(g * 1.9f), z, blend(lit(0.3f, 1 - 0.5f * g, -c * (g - 0.3f)), 0xFF704622, 0.45f * (1 - g)));
            }
            emit(m, v == 1 ? FOAM : SOAKED, i * 3 + v + c);
        }
        for (int i = 0, n = m.some(4, 3); i < n; i++) {                         // gouts kicked out to both sides as it passes
            float x = len * (i + 0.6f) / n, born = dur * 0.36f * (i + 0.6f) / n;
            spray(m, x, ground + 0.3f, 0, 2.0f, 1.3f, (t - born) / 15f, 14, i * 5 + 1, ground, 0.22f);
        }
        float s = left * (0.7f + 0.3f * go);                                         // the tongue of mud under the feet
        for (int i = 0; i < 7; i++) { float f = i / 6f; X[i] = Math.max(0, head - 3.2f * (1 - f) + 0.9f * f); Y[i] = ground + 0.12f + 0.5f * f * f * s; Z[i] = 0; W[i] = (0.1f + 0.36f * sin(PI * clamp(f * 0.82f + 0.05f))) * s; }
        mrope(m, 7, 9, 1);
        spray(m, head, ground + 0.4f, 0, 2.4f, 1.5f, clamp((t - dur * 0.25f) / (dur * 0.6f)), 16, 9, ground, 0.24f);
        spray(m, 0.3f, ground + 0.2f, 0, 1.6f, 1.0f, t / (dur * 0.45f), 10, 2, ground, 0.22f);
    }

    /** Grasping Mud: a great mud hand flies out on a thick arm from beside you, spread; it closes round the foe and hauls back. */
    private static void grasp(MagicMesh m, float t, float dur, float len, float p) {
        float out = ease(t / (dur * 0.42f)), shut = smooth((t - dur * 0.38f) / (dur * 0.13f)), back = smooth((t - dur * 0.52f) / (dur * 0.44f)), gone = smooth((t - dur * 0.86f) / (dur * 0.14f));
        float x = mix(1.6f, len + 0.35f, out) - (len - 2.3f) * back * 0.93f, s = 0.094f * p * (0.45f + 0.55f * out) * (1 - 0.75f * gone), y = -0.95f * p * (1 - 0.3f * shut), z = 0.25f * sin(PI * out) * (1 - back);
        PaintFigure.rest();
        for (int f = 0; f < 4; f++) { float open = -0.22f + 0.05f * sin(t * 0.8f + f * 1.7f); PaintFigure.bend(1 + f * 2, mix(open, 1.15f, shut), 0, (f - 1.5f) * -0.16f * (1 - shut)); PaintFigure.bend(2 + f * 2, mix(0.05f, 1.35f, shut), 0, 0); }
        PaintFigure.bend(9, 0.9f * shut, -0.2f * shut, -0.25f * (1 - shut) + 0.5f * shut); PaintFigure.bend(10, 0.8f * shut, 0, 0.4f * shut);
        HAND.draw(m, x, y, z, s, PI / 2, 0, -99, 99, 0.1f, WHITE);
        for (int i = 0; i < 14; i++) { float f = i / 13f, a = sin(PI * f); X[i] = mix(0.5f, x - 0.1f, f); Y[i] = mix(-1.25f, y - 4 * s, f) + 0.55f * a * (1 - back); Z[i] = mix(1.15f, z, f) + 0.28f * a * sin(f * 8 - t * 0.9f); W[i] = p * (0.3f + 0.12f * f) * (1 - 0.6f * gone) * (1 + 0.22f * sin(i * 2.1f - t * 1.2f * (back > 0 ? -1 : 1))); }
        mrope(m, 14, 8, 1);
        for (int i = 0, n = m.some(10, 5); i < n; i++) { float f = frac(t * 0.07f + rnd(i, 1)); drop(m, mix(0.8f, x, rnd(i, 2)), y * rnd(i, 2) - 1.4f * f * f, z + (rnd(i, 3) - 0.5f) * 1.3f, 0.05f, -0.45f * f - 0.1f, 0, 0.09f * p, 1 - gone); }
        splashRing(m, 0.6f, -1.3f, 1.1f, 0, 1, 0, 1.2f * p, 0.8f * p, t / 12f, 8, 1, 1);
        splashRing(m, len, 0, 0, -1, 0, 0, 1.9f * p, 1.0f * p, (t - dur * 0.46f) / (dur * 0.35f), 10, 8, 1);
    }

    // ------------------------------------------------------------------ grounds
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        if (Math.abs(dur - 22) < 0.5f && spell != 7) { muster(m, t, dur, r); return true; }      // the book's own cast circle, which has the same shape
        switch (spell) {
            case 2 -> pit(m, t, dur, r);
            case 3 -> domain(m, t, dur, r);
            case 7 -> { if (dur < 40) shove(m, t, dur, 0); else wall(m, t, dur); }
            case 8 -> shackle(m, t, dur, r);
            case 9 -> rainCloud(m, t, dur, r);
            case 14 -> quagmire(m, t, dur, r);
            case 15 -> ultimate(m, t, dur, r);
            default -> { return false; }
        }
        return true;
    }

    /** The cast itself: mud wells up round your feet in a lumpy ring and a few drops leap. */
    private static void muster(MagicMesh m, float t, float dur, float r) {
        float e = clamp(t / dur), left = 1 - smooth((e - 0.6f) / 0.4f), q = 0.9f + 0.5f * ease(e);
        rim(m, 0, 0.1f, 0, q, 0.14f * left, 3, left);
        spray(m, 0, 0.1f, 0, 1.8f, 0.9f, e, 14, 5, 0, 0.2f);
    }

    /** Mud Pit: a round maw with a raised lip that winds into a black throat; turf, stones and a log ride the spiral down and go under. */
    private static void pit(MagicMesh m, float t, float dur, float r) {
        float in = ease(t / 9f), left = 1 - smooth((t - dur + 12) / 12f), live = in * left; if (live < 0.02f) return;
        pool(m, 0, SOAKED, r, t, live);
        for (int i = 0, n = m.some(9, 5); i < n; i++) {                        // the things it swallows: round and round, inward and down
            float f = frac(t * 0.0075f + i * 0.618f), a = i * 2.4f - t * 0.028f - f * 3.2f, q = r * (0.82f - 0.68f * f), x = cos(a) * q, z = sin(a) * q, g = smooth(f * 8) * live, y = level(0, x, z, t, r * live) + 0.5f - 1.05f * f * f;
            clod(m, i == 0 ? LOG : i % 3 == 1 ? STONE : TURF, x, y, z, (i == 0 ? 2.4f : 0.95f + 0.35f * rnd(i, 7)) * g, 0.5f * sin(t * 0.09f + i) + f * 1.7f, i + f * 4);
        }
        for (int k = 0, n = m.some(5, 3); k < n; k++) {                        // tongues that reach over from the lip and drag inward
            float a = k * TAU / n + 0.5f - t * 0.006f, g = 0.5f + 0.5f * sin(t * 0.13f + k * 1.9f);
            for (int j = 0; j < 9; j++) { float f = j / 8f, q = r * (0.9f - 0.55f * f * (0.35f + 0.65f * g)), an = a - 0.9f * f; X[j] = cos(an) * q; Z[j] = sin(an) * q; Y[j] = (0.4f + 1.6f * g * f * (1.25f - f)) * live; W[j] = r * 0.07f * (1 - 0.8f * f) * live; }
            mrope(m, 9, 7, 1);
        }
        for (int i = 0, n = m.some(12, 6); i < n; i++) { float a = i * TAU / n, q = r * (0.94f + 0.07f * rnd(i, 2)); clod(m, i % 3 == 0 ? STONE : CLOD, cos(a) * q, (0.3f + 0.2f * sin(t * 0.1f + i)) * live, sin(a) * q, (0.55f + 0.4f * rnd(i, 3)) * live, i, i * 1.7f); }
        for (int i = 0; i < 3; i++) { float life = 30 + 11 * i, f = frac(t / life + 0.3f * i); int turn = (int) (t / life + 0.3f * i) * 5 + i; float a = rnd(turn, 3) * TAU, q = r * (0.2f + 0.45f * rnd(turn, 4)); bubble(m, cos(a) * q, 0.2f, sin(a) * q, 0.45f, f, turn, live); }
        splashRing(m, 0, 0.1f, 0, 0, 1, 0, r * 0.95f, 1.3f, t / 18f, 14, 9, 1);      // the ground gives way
    }

    /** Bog Domain: the ground round the point is a heaving mire ringed by standing fingers of mud, and a mud man as tall as a house hauls himself out of its middle and beats it. */
    private static void domain(MagicMesh m, float t, float dur, float r) {
        float in = ease(t / 12f), left = 1 - smooth((t - dur + 16) / 16f), live = in * left; if (live < 0.02f) return;
        pool(m, 2, SOAKED, r, t, in * (0.4f + 0.6f * left));
        for (int i = 0, n = m.some(8, 6); i < n; i++) {                        // the ring of the domain
            float a = i * TAU / n + 0.3f, q = r * (0.93f + 0.05f * sin(i * 3f)), rise = ease((t - 8 - i % 3 * 2) / 14f) * left, high = (2.3f + 1.6f * rnd(i, 1)) * rise * (1 + 0.1f * sin(t * 0.14f + i * 2));
            if (i % 4 != 3) column(m, cos(a) * q, 0, sin(a) * q, high, 0.34f * r / 7f + 0.1f, t * 0.5f, i, 1);
            float f = frac(t * 0.045f + rnd(i, 2)); drop(m, cos(a) * q * 0.97f, high * (1 - f * f), sin(a) * q * 0.97f, 0, -0.5f * f - 0.1f, 0, 0.13f, rise);
        }
        float up = ease((t - 12) / 20f), down = smooth((t - dur + 34) / 30f), size = r * 0.0175f, sink = -44 * size * (1 - up) - 46 * size * down;
        if (up > 0 && down < 1) {                                               // the mud man
            float beat = frac((t - 34) / 26f), lift = t < 34 ? 0 : beat < 0.62f ? smooth(beat / 0.62f) : 1 - smooth((beat - 0.62f) / 0.12f), breathe = sin(t * 0.17f);
            PaintFigure.rest(); PaintFigure.bend(0, 0.10f - 0.22f * lift, 0.14f * sin(t * 0.05f), 0.04f * breathe); PaintFigure.bend(1, 0.16f + 0.1f * breathe - 0.2f * lift, 0.25f * sin(t * 0.07f), 0);
            PaintFigure.bend(2, -0.3f - 1.25f * lift, 0, 0.35f + 0.75f * lift); PaintFigure.bend(3, -0.55f + 0.15f * lift, 0, 0.5f * lift); PaintFigure.bend(4, -0.3f - 1.25f * lift, 0, -0.35f - 0.75f * lift); PaintFigure.bend(5, -0.55f + 0.15f * lift, 0, -0.5f * lift);
            MAN.draw(m, 0, sink + 6 * size, 0, size, -PI / 2, 0, -sink - 6 * size - 0.05f, 99, 0.2f, WHITE);
            splashRing(m, 0, 0.1f, 0, 0, 1, 0, 17 * size, 12 * size, 0.18f + 0.5f * frac(t / 22f), 7, 4, up * (1 - down) * 0.9f);
            if (t > 34 && beat > 0.72f) for (int c = -1; c <= 1; c += 2) splashRing(m, -17 * size, 0.1f, c * 18 * size, 0, 1, 0, 2.2f, 2.3f, (beat - 0.72f) / 0.28f, 5, c + 3, 1);
        }
        for (int i = 0, n = m.some(3, 2); i < n; i++) {                        // hands of lesser ones
            float a = i * TAU / n + 1.1f, q = r * (0.48f + 0.22f * rnd(i, 4)), g = span(t, 20 + i * 4, 32 + i * 4, dur - 26, dur - 8), w = sin(t * 0.2f + i);
            if (g < 0.03f) continue;
            PaintFigure.rest(); for (int f = 0; f < 4; f++) { PaintFigure.bend(1 + f * 2, 0.45f + 0.45f * w, 0, (f - 1.5f) * -0.2f); PaintFigure.bend(2 + f * 2, 0.5f + 0.4f * w, 0, 0); }
            HAND.draw(m, cos(a) * q, -1.7f * (1 - g) + 0.2f, sin(a) * q, r * 0.0062f, (float) Math.atan2(-cos(a), -sin(a)), 0.15f * w, -0.3f + 1.7f * (1 - g), 99, 0.15f, WHITE);
            blot(m, cos(a) * q, 0.34f, sin(a) * q, 0.8f * g, SOAKED, i, 0.14f);
        }
        for (int i = 0; i < 4; i++) { float f = frac(t / (26 + 7 * i) + 0.2f * i), a = i * 2.3f + (int) (t / (26 + 7 * i)) * 1.9f, q = r * (0.35f + 0.4f * rnd(i, 6)); bubble(m, cos(a) * q, 0.22f, sin(a) * q, 0.55f, f, i + 20, live); }
    }

    /** Mud Wall: seven bulging columns of packed mud heave up one after the other, sheeting wet mud down the side the foes are on; at the end they slump. */
    private static void wall(MagicMesh m, float t, float dur) {
        float melt = smooth((t - dur + 18) / 18f);
        for (int i = 0; i < 7; i++) {
            float z = i - 3, up = ease((t - Math.abs(z) * 1.2f) / 9f), slump = smooth((t - dur + 18 - rnd(i, 3) * 5) / 13f), y = -3.3f * (1 - up) - 2.9f * slump + 0.22f * sin(PI * clamp((t - Math.abs(z) * 1.2f - 7) / 5f));
            if (up > 0 && slump < 1) { PaintFigure.rest(); WALL.part(m, (i * 5 + 1) % 3, 0, y, z, 1 / 16f); }
            float f = frac(t * 0.035f + rnd(i, 5));                              // running mud
            if (up > 0.95f && slump < 0.2f) {
                drop(m, 0.82f, y + 2.9f - 2.7f * f * f, z + (rnd(i, 6) - 0.5f) * 0.6f, 0, -0.25f - 0.5f * f, 0, 0.12f, 1 - smooth((f - 0.85f) / 0.15f));
                mglob(m, 0.62f, y + 3.0f + 0.05f * sin(t * 0.2f + i), z + 0.2f * sin(i * 2f), 0, -1, 0, 0.27f + 0.05f * sin(t * 0.13f + i * 2), 0.5f, t * 0.4f, i, 9, 1);
            }
            float e = (t - Math.abs(z) * 1.2f) / 17f;
            splashRing(m, 0.5f, 0.03f, z, 0.4f, 1, 0, 1.0f, 2.4f, e, 6, i, 1);        // it breaks the ground
        }
        for (int c = -1; c <= 1; c += 2) {                                      // the heap at its foot, both sides
            float g = ease(t / 8f) * (1 + 0.5f * melt) * (1 - smooth((t - dur + 6) / 6f));
            for (int i = 0; i < 15; i++) { float z = -3.7f + i * 7.4f / 14; X[i] = c * (0.75f + 0.12f * sin(z * 4 + c) + 0.6f * melt); Y[i] = 0.09f; Z[i] = z; W[i] = (0.14f + 0.13f * sin(PI * i / 14f) + 0.07f * sin(i * 2.3f)) * g; }
            mrope(m, 15, 7, 1);
        }
        for (int i = 0, n = m.some(10, 5); i < n; i++) blot(m, 1.2f + 0.4f * rnd(i, 1), 0.015f + 0.003f * (i % 4), -3.4f + 6.8f * i / (n - 1), 0.75f * ease(t / 12f) * (1 - smooth((t - dur + 8) / 8f)), SOAKED, i, 0.05f);
    }

    /** Mud Shackle: two cuffs of hardened mud clamp the legs, chained with clods to four spikes driven in round them. */
    private static void shackle(MagicMesh m, float t, float dur, float r) {
        float shut = ease(t / 6f), left = 1 - smooth((t - dur + 9) / 9f), jerk = 0.04f * sin(t * 2.3f) * (1 - smooth((t - 6) / 16f));
        if (left < 0.03f) return;
        blot(m, 0, 0.02f, 0, r * 0.82f * shut * left, SOAKED, 3, 0.09f);
        for (int k = 0; k < 2; k++) {
            float y = (0.42f + 0.8f * k) * shut * left, s = mix(0.2f, 0.084f, shut) * (0.45f + 0.55f * left) * (1 - 0.08f * k);
            PaintFigure.rest(); CUFF.draw(m, jerk, y, 0, s, 0.39f * k + 0.5f * (1 - shut), 0.12f * (k - 0.5f), -99, 99, 0.1f, WHITE);
        }
        for (int i = 0; i < 4; i++) {
            float a = i * TAU / 4 + PI / 4, ox = cos(a) * r, oz = sin(a) * r, up = ease((t - 2 - i) / 6f) * left, ix = cos(a) * 0.8f, iz = sin(a) * 0.8f;
            PaintFigure.rest(); PaintFigure.bend(0, sin(a) * 0.45f, 0, -cos(a) * 0.45f); SPIKE.part(m, 0, ox, 0.1f - 1.2f * (1 - up), oz, 0.15f * (0.4f + 0.6f * up));
            if (up < 0.5f) continue;
            float tight = 0.22f * (1 - smooth((t - 9) / 6f));
            for (int j = 0, n = m.some(6, 4); j < n; j++) { float f = (j + 0.5f) / n, y = mix(1.1f, i % 2 == 0 ? 1.3f : 0.55f, 1 - f) - tight * sin(PI * f) * 2 + jerk; clod(m, j % 2 == 0 ? CLOD : STONE, mix(ix, ox, f), y * left, mix(iz, oz, f), (0.44f - 0.06f * (j % 2)) * left, a + j * 0.9f, j * 1.3f); }
            strand(m, ix, 0.6f * left, iz, ox, 1.3f * left, oz, tight * 2, 0.19f * left, 0.2f, 1);
            splashRing(m, ox, 0.05f, oz, 0, 1, 0, 0.55f, 0.75f, (t - 2 - i) / 13f, 5, i, 1);
        }
        splashRing(m, 0, 0.1f, 0, 0, 1, 0, r, 1.5f, t / 15f, 10, 5, 1);
        for (int i = 0, n = m.some(6, 4); i < n; i++) { float a = i * 1.047f + 0.3f, f = frac(t * 0.03f + rnd(i, 4)); strand(m, cos(a) * 1.3f, 0.05f, sin(a) * 1.3f, cos(a) * 0.7f, (0.9f + 1.1f * sin(PI * f)) * shut * left, sin(a) * 0.7f, 0, 0.16f * left, 0.55f, 1); }
    }

    /** Mud Barrage: a churning brown cloud gathers over the whole aimed ground and sheds mud; each strike is a burst of its own. */
    private static void rainCloud(MagicMesh m, float t, float dur, float r) {
        float in = ease(t / 9f), left = 1 - smooth((t - dur + 12) / 12f), live = in * left, high = 6.2f; if (live < 0.02f) return;
        for (int i = 0, n = m.some(14, 8); i < n; i++) {                        // heaps of hanging mud
            float a = i * 2.4f + t * 0.025f * (i % 2 == 0 ? 1 : 0.6f), q = r * 0.78f * (float) Math.sqrt((i + 0.5f) / n), y = high + 0.5f * rnd(i, 1) + 0.18f * sin(t * 0.11f + i);
            mglob(m, cos(a) * q, y, sin(a) * q, -sin(a), -0.15f, cos(a), r * (0.15f + 0.07f * rnd(i, 2)) * live, 0.35f, t * 0.6f, i, 9, 1);
        }
        for (int k = 0; k < 3; k++) {                                            // arms of it that wind round
            for (int i = 0; i < 14; i++) { float f = i / 13f, a = k * TAU / 3 + f * 3.6f - t * 0.07f, q = r * (0.95f - 0.75f * f); X[i] = cos(a) * q; Y[i] = high - 0.25f + 0.3f * sin(f * 7 + t * 0.2f); Z[i] = sin(a) * q; W[i] = r * (0.01f + 0.05f * sin(PI * clamp(f * 0.85f + 0.1f))) * live * (1 + 0.45f * sin(i * 2.3f + k)); }
            mrope(m, 14, 8, 1);
        }
        for (int i = 0, n = m.some(26, 12); i < n; i++) {                       // the drizzle
            float a = i * 2.4f, q = r * (float) Math.sqrt(rnd(i, 3)), f = frac(t * 0.09f + rnd(i, 4)), y = (high - 0.4f) * (1 - f * f);
            drop(m, cos(a) * q, y, sin(a) * q, 0.05f, -0.25f - 0.8f * f, 0, 0.11f, live);
        }
        for (int i = 0, n = m.some(8, 5); i < n; i++) { float a = i * TAU / n + 0.5f, q = r * (0.25f + 0.65f * rnd(i, 6)); blot(m, cos(a) * q, 0.02f + 0.004f * i, sin(a) * q, 1.1f * smooth((t - 6 - i * 4) / 10f) * left, SOAKED, i * 3, 0.06f); }
    }

    /** Quagmire: a flat green-scummed marsh with cattails and a drowned log; sticky strings of mud pull up out of it and little hands clutch at whoever stands there. */
    private static void quagmire(MagicMesh m, float t, float dur, float r) {
        float in = ease(t / 11f), left = 1 - smooth((t - dur + 12) / 12f), live = in * left; if (live < 0.02f) return;
        pool(m, 1, SKIN, r, t, in * (0.45f + 0.55f * left));
        for (int i = 0, n = m.some(6, 4); i < n; i++) {                        // cattails round the edge
            float a = i * TAU / n + 0.35f * sin(i * 4f), q = r * (0.80f + 0.15f * rnd(i, 1)), g = ease((t - 3 - i) / 9f) * left;
            if (g < 0.03f) continue;
            PaintFigure.rest(); PaintFigure.bend(REED, 0.08f * sin(t * 0.09f + i), i * 1.9f, 0.08f * sin(t * 0.11f + i * 2)); BITS.part(m, REED, cos(a) * q, 0.05f - 1.6f * (1 - g), sin(a) * q, 0.058f + 0.016f * rnd(i, 2));
        }
        clod(m, LOG, r * 0.38f, 0.16f + 0.05f * sin(t * 0.07f) - 0.6f * (1 - live), -r * 0.42f, 2.7f, 0.12f * sin(t * 0.05f), 0.8f);
        for (int i = 0, n = m.some(7, 5); i < n; i++) {                        // strings that stretch, thin and snap back
            float a = i * 2.4f + 0.7f, q = r * (0.18f + 0.58f * rnd(i, 3)), f = frac(t * 0.024f + rnd(i, 4)), x = cos(a) * q, z = sin(a) * q, high = 1.5f * sin(PI * smooth(f)) * live, waist = smooth(f * 1.2f) * 0.85f;
            strand(m, x, 0, z, x + 0.3f * sin(a * 3), high, z + 0.3f * cos(a * 2), 0, 0.22f * live, waist, 1);
            mglob(m, x + 0.3f * sin(a * 3), high, z + 0.3f * cos(a * 2), 0, 1, 0, 0.19f * live * sin(PI * f), 0.2f, t, i, 8, 1);
        }
        for (int i = 0, n = m.some(6, 4); i < n; i++) {                        // the clutching hands
            float a = i * TAU / n + 0.9f, q = r * (i % 2 == 0 ? 0.6f : 0.3f), g = span(t, 6 + i * 3, 16 + i * 3, dur - 16, dur - 3), w = sin(t * 0.3f + i * 2.1f);
            if (g < 0.03f) continue;
            PaintFigure.rest(); for (int f = 0; f < 4; f++) { PaintFigure.bend(1 + f * 2, 0.5f + 0.55f * w, 0, (f - 1.5f) * -0.2f); PaintFigure.bend(2 + f * 2, 0.55f + 0.55f * w, 0, 0); }
            HAND.draw(m, cos(a) * q, -1.2f * (1 - g) + 0.16f, sin(a) * q, 0.034f, (float) Math.atan2(-cos(a), -sin(a)), 0.2f * w, -0.15f + 1.2f * (1 - g), 99, 0.12f, WHITE);
            splashRing(m, cos(a) * q, 0.12f, sin(a) * q, 0, 1, 0, 0.75f, 0.6f, (t - 6 - i * 3) / 13f, 6, i, 1);
        }
        for (int i = 0; i < 3; i++) { float life = 22 + 8 * i, f = frac(t / life + 0.27f * i); int turn = (int) (t / life + 0.27f * i) * 7 + i; float a = rnd(turn, 3) * TAU, q = r * 0.8f * (float) Math.sqrt(rnd(turn, 4)); bubble(m, cos(a) * q, 0.14f, sin(a) * q, 0.3f, f, turn, live); }
        splashRing(m, 0, 0.1f, 0, 0, 1, 0, r, 0.9f, t / 14f, 16, 2, 1);
    }

    // ------------------------------------------------------------------ bursts (ground about one block under the middle)
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        switch (spell) {
            case 0 -> splat(m, t, dur, p);
            case 3 -> erupt(m, t, dur, p);
            case 4 -> bogplate(m, t, dur, p);
            case 5 -> { if (dur > 23 && dur < 25) strike(m, t + 3.5f, dur + 3.5f, p); else golemRise(m, t, dur, p); }      // 24 ticks: its fists land, or it falls apart
            case 6 -> { if (dur < 10) swell(m, t, dur); else if (dur < 21 || dur > 23) spout(m, t, dur, p); }              // 8 ticks: the warning; the page's own 22 are drawn by the spout that stands there
            case 9 -> strike(m, t, dur, p);
            case 10 -> splash(m, t, dur, p);
            case 13 -> crustArmour(m, t, dur, p);
            default -> { return false; }
        }
        return true;
    }

    /** Mud Ball's hit: the ball bursts into blocks over a tall crown, and sticky strings hold what it covered down to the ground. */
    private static void splat(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), left = 1 - smooth((e - 0.75f) / 0.25f), ground = -1, R = 2.5f * p; if (left <= 0) return;
        if (t < 3) ball(m, 0, 0.1f, 0, 1.6f * p * (1 + t * 0.2f), 0.6f, t * 0.4f);
        blot(m, 0, ground + 0.03f, 0, R * ease(e * 3) * (1 - 0.3f * smooth((e - 0.6f) / 0.4f)), SOAKED, 1, 0.12f * left);
        for (int i = 0, n = m.some(11, 7); i < n; i++) {                        // arms of it thrown every way, sagging
            float a = i * 2.4f + 0.3f, el = i % 3 == 0 ? 1.2f : 0.3f + 0.6f * rnd(i, 8), far = R * (0.65f + 0.45f * rnd(i, 9)) * (i % 3 == 0 ? 0.85f : 1) * ease(e * 3.2f), dx = cos(a) * cos(el), dy = sin(el), dz = sin(a) * cos(el), sag = 2.3f * p * e * e, from = smooth((e - 0.45f) / 0.5f) * 0.8f;
            for (int k = 0; k < 6; k++) { float f = mix(from, 1, k / 5f); X[k] = dx * far * f; Y[k] = Math.max(ground + 0.1f, 0.1f + dy * far * f - sag * f * f); Z[k] = dz * far * f; W[k] = p * (0.46f - 0.36f * f + (k == 5 ? 0.12f : 0)) * left; }
            mrope(m, 6, 6, 1);
            float tx = X[5], ty = Y[5], tz = Z[5]; mglob(m, tx, ty, tz, dx, dy, dz, 0.2f * p, 0.5f, t, i, 7, left);
        }
        spray(m, 0, 0.1f, 0, R * 1.35f, 2.6f * p, e, 30, 2, ground, 0.36f * p);
        float grip = ease(e * 4);
        for (int i = 0, n = m.some(7, 4); i < n; i++) { float a = i * TAU / n + 0.4f, q = R * (0.6f + 0.25f * rnd(i, 1)) * grip; strand(m, 0, 0.35f * p - 0.5f * p * e, 0, cos(a) * q, ground, sin(a) * q, 0.35f * p * e, 0.13f * p * left, 0.45f + 0.4f * e, 1); }
        mglob(m, 0, 0.3f * p - 0.9f * p * e * e, 0, 0, 1, 0, 0.62f * p * ease(e * 5) * left, -0.4f, t, 3, 14, 1);
    }

    /** Bog Domain's blow: the ground bursts, a ring of thick geysers shoots up higher than a house and a flower of mud opens in the middle. */
    private static void erupt(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), left = 1 - smooth((e - 0.8f) / 0.2f), ground = -1, R = 2.5f * p; if (left <= 0) return;
        for (int i = 0, n = m.some(8, 6); i < n; i++) {
            float a = i * TAU / n + 0.2f, q = R * (i % 2 == 0 ? 0.82f : 0.48f), f = clamp((t - (i % 2 == 0 ? 3 : 0)) / (dur - 3)), high = (3.6f + 2.2f * rnd(i, 1)) * ease(f * 3.5f) * (1 - smooth((f - 0.45f) / 0.5f)), x = cos(a) * q, z = sin(a) * q;
            column(m, x, ground, z, high, 0.42f * p / 3 + 0.2f, t, i, left);
            spray(m, x, ground + high * 0.9f, z, 1.3f, 1.1f, (f - 0.15f) / 0.75f, 6, i, ground, 0.28f);
        }
        float roll = 1.2f + (R - 1.0f) * ease(e * 1.3f), tall = 2.9f * sin(PI * clamp(e * 0.9f + 0.1f)) * left;      // a wave that rolls outward from the middle
        for (int j = 0, cols = m.some(26, 20); j < cols; j++) for (int i = 0; i < 4; i++) {
            if (rnd(j, 7) < (e - 0.6f) * 2.4f) continue;
            for (int k = 0; k < 4; k++) {
                int ci = i + (k > 1 ? 1 : 0), cj = (j + (k == 1 || k == 2 ? 1 : 0)) % cols;
                float f = ci / 4f, a = cj * TAU / cols, w = roll - 0.9f + 1.4f * f * f + 0.35f * sin(PI * f), h = tall * sin(f * 2.3f) * (1 + 0.3f * sin(cj * 2.7f + t * 0.6f) + (cj % 3 == 0 ? 0.25f : 0) * f);
                corner(k, cos(a) * w, ground + 0.04f + h, sin(a) * w, blend(lit(-cos(a) * (f - 0.5f), 1 - 0.5f * f, -sin(a) * (f - 0.5f)), 0xFF704622, 0.45f * (1 - f)));
            }
            emit(m, i == 3 ? FOAM : SOAKED, j * 3 + i);
        }
        spray(m, 0, ground + 0.6f, 0, R * 1.15f, 3.2f, e, 24, 6, ground, 0.55f);
        for (int i = 0, n = m.some(10, 6); i < n; i++) { float a = i * TAU / n, q = R * ease(e * 2.2f); clod(m, i % 2 == 0 ? TURF : STONE, cos(a) * q, ground + 0.25f + 2.2f * sin(PI * clamp(e * 1.3f)) * rnd(i, 4), sin(a) * q, 0.95f * left, e * 5 + i, i); }
        ripple(m, 0, ground + 0.08f, 0, 0, 1, 0, R * 1.1f, e * 2.0f, TAN);
    }

    private static void plate(MagicMesh m, int piece, float x, float y, float z, float s, float ry, float t, float born, float ground) {
        float f = clamp((t - born) / 8f); if (f <= 0) return;
        float fall = (1 - f) * (1 - f) * 2.6f, squash = 1 + 0.28f * sin(PI * clamp((t - born - 8) / 5f));
        PaintFigure.rest(); PaintFigure.bend(piece, (1 - f) * 3, ry, (1 - f) * 2); PLATE.part(m, piece, x * (1 + (1 - f) * 0.8f), y + fall, z * (1 + (1 - f) * 0.8f), s * squash);
        float e = (t - born - 8) / 9f; splashRing(m, x, y, z, x, 0.7f, z, 0.46f, 0.38f, e, 5, piece + (int) (x * 7), 1);
    }

    /** Mud Armor of the first pages: the Bogplate drops on you piece by piece (breast, back, shoulders, fists, shins, a crown of clods), then breaks into plates that circle your waist while it holds. */
    private static void bogplate(MagicMesh m, float t, float dur, float p) {
        float ground = -1, left = 1 - smooth((t - dur + 12) / 12f); if (left <= 0) return;
        float worn = Math.min(46, dur - 14), off = smooth((t - worn) / 9f), s = 1 / 16f * 1.12f;
        blot(m, 0, ground + 0.025f, 0, 1.5f * ease(t / 8f) * left * (1 - 0.35f * off), SOAKED, 4, 0.05f);
        if (off < 1) {
            float k = s * (1 - off); boolean own = Math.abs(m.eye(0)) < 0.7f && Math.abs(m.eye(2)) < 0.6f;      // the wearer does not look out through breast, shoulders and crown
            plate(m, 3, 0, -0.6f - off * 0.3f, -0.20f - off, k, 0, t, 1, ground); plate(m, 3, 0, -0.6f - off * 0.3f, 0.20f + off, k, 0, t, 3, ground);
            if (!own) plate(m, 0, 0.12f + off, 0.18f, 0, k * 1.1f, PI / 2, t, 5, ground); plate(m, 5, -0.22f - off, 0.24f, 0, k, -PI / 2, t, 7, ground);
            plate(m, 2, 0, -0.22f - off * 0.4f, -0.56f - off, k, 0, t, 9, ground); plate(m, 2, 0, -0.22f - off * 0.4f, 0.56f + off, k, 0, t, 11, ground);
            if (!own) { plate(m, 1, 0, 0.52f, -0.52f - off, k * 1.1f, 0, t, 13, ground); plate(m, 1, 0, 0.52f, 0.52f + off, k * 1.1f, PI, t, 15, ground); }
            if (!own) plate(m, 4, 0, 1.22f + off, 0, k, 0, t, 18, ground);
            for (int i = 0, n = m.some(14, 7); i < n; i++) { float a = i * 2.4f, f = clamp((t - i * 1.1f) / 9f); if (f <= 0 || f >= 1) continue; clod(m, CLOD, cos(a) * (0.35f + 0.9f * (1 - f)), mix(3.4f, -0.7f + 1.4f * rnd(i, 1), f * f), sin(a) * (0.35f + 0.9f * (1 - f)), 0.34f, t * 0.4f + i, i); }
        }
        if (off > 0) {                                                          // what guards you for the rest of the time: plates on a ring
            float g = off * left;
            for (int i = 0; i < 4; i++) {
                float a = i * TAU / 4 + t * 0.09f, q = 0.5f + 0.95f * ease(off), y = -0.28f + 0.1f * sin(t * 0.15f + i * 2);
                PaintFigure.rest(); PaintFigure.bend(i % 2 == 0 ? 0 : 5, 0, PI / 2 - a, 0); PLATE.part(m, i % 2 == 0 ? 0 : 5, cos(a) * q, y, sin(a) * q, s * 0.95f * g);
                for (int j = 0; j < 10; j++) { float b = a - 0.15f - j * 0.12f; X[j] = cos(b) * q; Z[j] = sin(b) * q; Y[j] = y - 0.02f * j; W[j] = 0.13f * (1 - j / 10f) * g; }
                mrope(m, 10, 6, 1);
                drop(m, cos(a) * q, y - 0.3f - 0.4f * frac(t * 0.05f + i * 0.25f), sin(a) * q, 0, -0.2f, 0, 0.07f, g);
            }
        }
        splashRing(m, 0, ground, 0, 0, 1, 0, 1.7f, 1.0f, (t - 9) / 15f, 10, 2, 1);
    }

    /** Mud Golem: the ground boils and opens like a bud: thick petals of mud rear up higher than the golem's knees, peel outward and fall while it climbs out. */
    private static void golemRise(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), left = 1 - smooth((e - 0.78f) / 0.22f), ground = -1, R = 2.2f * p; if (left <= 0) return;
        blot(m, 0, ground + 0.03f, 0, R * ease(e * 4), SOAKED, 2, 0.14f * left);
        float up = ease(e * 3.2f), open = smooth((e - 0.3f) / 0.55f);
        for (int i = 0, n = m.some(6, 5); i < n; i++) {                        // slabs of ground
            float a = i * TAU / n + 0.3f, high = (2.9f + 0.9f * rnd(i, 1)) * p * 0.75f * up * (1 - 0.75f * smooth((e - 0.55f) / 0.45f));
            for (int s = 0; s < 4; s++) for (int w = 0; w < 2; w++) {
                for (int k = 0; k < 4; k++) {
                    int cs = s + (k > 1 ? 1 : 0), cw = w + (k == 1 || k == 2 ? 1 : 0);
                    float f = cs / 4f, out = R * (0.55f + 0.3f * sin(PI * f) - 0.3f * f * (1 - open) + 0.8f * f * f * open), an = a + (cw - 1) * 0.46f * (1 - 0.7f * f) + 0.05f * sin(cs * 4f + i), y = ground + 0.05f + high * (f - 0.5f * open * f * f * f) * (cw == 1 ? 1.08f : 0.92f);
                    corner(k, cos(an) * out, y, sin(an) * out, blend(lit(cos(an), 0.7f - f * 0.5f, sin(an)), 0xFF704622, 0.45f * (1 - f)));
                }
                emit(m, SOAKED, i * 5 + s * 2 + w);
            }
            float f = 1, out = R * (0.55f - 0.3f * (1 - open) + 0.8f * open);
            if (up > 0.3f) clod(m, TURF, cos(a) * out, ground + 0.1f + high * (f - 0.5f * open), sin(a) * out, 0.75f * p * left * up, open * 2.2f, a);
        }
        for (int i = 0, n = m.some(12, 7); i < n; i++) {                       // clods torn up, riding the rise in a slow turn
            float a = i * 2.4f + t * 0.11f, f = frac(e * 1.3f + rnd(i, 3)), q = R * (0.75f + 0.45f * rnd(i, 4));
            clod(m, i % 4 == 0 ? TURF : i % 4 == 1 ? STONE : CLOD, cos(a) * q, ground + 3.6f * p * f, sin(a) * q, 0.55f * p * sin(PI * f) * left, t * 0.2f + i, i);
        }
        spray(m, 0, ground + 0.5f, 0, R * 1.3f, 2.4f * p, e * 1.15f, 22, 8, ground, 0.3f * p);
        m.halo(0, ground + 0.5f, 0, 0.7f, 1.4f * p, alpha(AMBER, 0.35f * span(e, 0, 0.12f, 0.4f, 0.7f)));
    }

    /** Mud Spout, the warning: the ground swells and bubbles where it is about to burst. */
    private static void swell(MagicMesh m, float t, float dur) {
        float e = clamp(t / dur), ground = -1;
        blot(m, 0, ground + 0.03f, 0, 1.6f * ease(e * 2), SOAKED, 5, 0.12f);
        rim(m, 0, ground + 0.12f, 0, 1.5f - 0.6f * e, 0.12f + 0.12f * e, 3, 1);
        mglob(m, 0, ground + 0.1f, 0, 0, 1, 0, 0.75f * ease(e), -0.4f, t, 5, 9, 1);
        spray(m, 0, ground + 0.2f, 0, 1.4f, 0.8f, 0.6f * e, 12, 3, ground, 0.18f);
    }

    /** Mud Spout: three braided streams of mud roar out of the ground into one tall head that bursts and rains clods. */
    private static void spout(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), up = ease(e * 3.6f), sink = smooth((e - 0.55f) / 0.45f), left = 1 - smooth((e - 0.82f) / 0.18f), ground = -1, high = 1.75f * p * up * (1 - 0.85f * sink); if (left <= 0) return;
        blot(m, 0, ground + 0.03f, 0, 1.3f * p * ease(e * 4), SOAKED, 5, 0.12f * left);
        if (high > 0.3f) {
            int sides = m.some(10, 6), run = (int) (t * 1.6f);
            for (int s = 0; s < 8; s++) for (int w = 0; w < sides; w++) {
                for (int k = 0; k < 4; k++) {
                    int cs = s + (k > 1 ? 1 : 0), cw = w + (k == 1 || k == 2 ? 1 : 0);
                    float f = cs / 8f, a = cw * TAU / sides + f * 1.8f - t * 0.25f, q = p * (0.3f + 0.45f * (1 - f) * (1 - f) * (1 - f) + 0.16f * smooth((f - 0.7f) / 0.3f)) * (1 + 0.18f * sin(cs * 2.3f - t * 1.1f + (cw % sides) * 2.5f)) * (1 - 0.4f * sink);
                    corner(k, cos(a) * q, ground + high * f, sin(a) * q, blend(lit(cos(a), 0.35f, sin(a)), WET, f > 0.7f && cw % 3 == 0 ? 0.35f : 0));
                }
                emit(m, w % 3 == 0 ? FOAM : SOAKED, w * 3 + ((s - run) & 3) * 4);
            }
        }
        float top = ground + high, head = up * (1 - sink);
        mglob(m, 0, top, 0, 0, 1, 0, 0.66f * p * head * (1 + 0.08f * sin(t)), -0.3f, t, 5, 12, left);
        for (int i = 0, n = m.some(7, 5); i < n; i++) {                        // fat drops slopping over the edge of the head
            float a = i * TAU / n + 0.4f, f = frac(t * 0.07f + rnd(i, 3)), q = p * (0.5f + 0.75f * f), y = top + p * (0.55f * f - 1.5f * f * f);
            mglob(m, cos(a) * q, Math.max(ground + 0.1f, y), sin(a) * q, cos(a) * 0.5f, 0.55f - 3 * f, sin(a) * 0.5f, 0.19f * p * head * (1 - 0.5f * f), 1.1f, t, i, 7, left);
        }
        spray(m, 0, ground + 1.55f * p, 0, 1.6f * p, 1.0f * p, clamp((e - 0.18f) / 0.8f), 24, 3, ground, 0.26f * p);
        for (int i = 0, n = m.some(8, 5); i < n; i++) { float a = i * TAU / n + 0.3f, f = clamp(e * 2.4f); clod(m, i % 2 == 0 ? TURF : STONE, cos(a) * 1.3f * p * ease(f), ground + 0.2f + 1.3f * p * sin(PI * f) * rnd(i, 1), sin(a) * 1.3f * p * ease(f), 0.3f * p * left, f * 7 + i, i); }
        ripple(m, 0, ground + 0.07f, 0, 0, 1, 0, 2.2f * p, e * 2.2f, TAN);
    }

    /** Mud Wall's shove: a half moon of mud leaps off the wall's face towards the foes (+x is where you look). */
    private static void shove(MagicMesh m, float t, float dur, float ground) {
        float e = clamp(t / dur), go = ease(e * 1.4f), left = 1 - smooth((e - 0.65f) / 0.35f), far = 0.7f + 3.6f * go, high = 2.7f * sin(PI * clamp(e * 0.9f + 0.1f)) * left; if (left <= 0) return;
        int cols = m.some(12, 7);
        for (int j = 0; j < cols; j++) for (int i = 0; i < 4; i++) {
            for (int k = 0; k < 4; k++) {
                int ci = i + (k > 1 ? 1 : 0), cj = j + (k == 1 || k == 2 ? 1 : 0);
                float f = ci / 4f, g = cj / (float) cols * 2 - 1, q = far - 1.1f * go * g * g + 0.55f * f * f - 0.3f * f, teeth = 1 + 0.32f * sin(cj * 2.7f + 1) + 0.15f * sin(cj * 6.1f + t);
                corner(k, q, ground + high * f * (1 - 0.5f * g * g) * (f > 0.7f ? teeth : 1), g * (1.8f + 1.9f * go), blend(lit(1 - f, f, g * 0.3f), 0xFF7C4E26, 0.5f * (1 - f)));
            }
            emit(m, i == 3 ? FOAM : SOAKED, j * 5 + i);
        }
        for (int i = 0, n = m.some(16, 8); i < n; i++) { float g = rnd(i, 1) * 2 - 1, v = 0.5f + rnd(i, 2), x = 0.9f + 3.8f * v * ease(e), y = ground + 0.15f + 2.6f * rnd(i, 3) * sin(PI * clamp(e * 1.1f)), z = g * (2 + 2 * go);
            if (i % 3 == 0) clod(m, STONE, x, y, z, 0.3f * left, e * 8 + i, i); else drop(m, x, y, z, 0.75f * (1 - e), 0.3f * (0.5f - e), 0.15f * g, 0.13f, left); }
        for (int i = 0, n = m.some(7, 4); i < n; i++) { float g = (i + 0.5f) / n * 2 - 1; blot(m, far - 0.5f - 1.1f * go * g * g, ground + 0.03f + 0.003f * i, g * (1.8f + 1.6f * go), 0.9f * go * left, SOAKED, i * 2, 0.05f); }
    }

    /** One strike of the Mud Barrage: a lumpy ball drops out of the sky and slaps flat into a ring of mud. */
    private static void strike(MagicMesh m, float t, float dur, float p) {
        float fall = 3.5f, ground = -1, e = clamp((t - fall) / (dur - fall)), left = 1 - smooth((e - 0.7f) / 0.3f), R = 2.5f * p; if (left <= 0) return;
        if (t < fall) {
            float f = t / fall, y = mix(6.5f, ground + 0.5f, f * f);
            ball(m, 0, y, 0, 1.25f * p, t * 0.5f, t * 0.6f);
            strand(m, 0, y + 0.4f, 0, 0, y + 3.0f, 0, 0, 0.3f * p, -0.3f, 1);
            m.wave(0, ground + 0.06f, 0, 0, 1, 0, R * 0.7f, 1 - f, 0xFFF0C080);
            return;
        }
        blot(m, 0, ground + 0.03f, 0, R * 0.78f * ease(e * 3), SOAKED, 6, 0.13f * left);
        rim(m, 0, ground + 0.16f, 0, R * 0.72f * ease(e * 2.2f), p * (0.3f - 0.18f * e), 4, left);
        float jet = 2.6f * p * sin(PI * clamp(e * 1.35f));                        // the middle jumps back up in one thick drop
        column(m, 0, ground, 0, jet, 0.24f * p, t, 3, left);
        mglob(m, 0, ground + jet + 0.15f, 0, 0, 1, 0, 0.42f * p * ease(e * 5), 0.2f, t, 2, 10, left);
        spray(m, 0, ground + 0.3f, 0, R * 1.05f, 1.9f * p, e, 16, 9, ground, 0.32f * p);
        for (int i = 0, n = m.some(7, 5); i < n; i++) { float a = i * TAU / n, q = R * 0.7f * ease(e * 2.5f); clod(m, i % 2 == 0 ? CLOD : STONE, cos(a) * q, ground + 0.15f, sin(a) * q, 0.4f * p * left, i, i * 2); }
    }

    /** Mud Splash: a wall of splashing mud jumps up in a ring round you and runs outward, flinging blobs at head height into the eyes round about. */
    private static void splash(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), go = ease(e * 1.35f), left = 1 - smooth((e - 0.68f) / 0.32f), ground = -1, R = 2.5f * p; if (left <= 0) return;
        float q = 0.9f + (R - 0.9f) * go, high = 0.9f * p * sin(PI * clamp(e * 0.92f + 0.08f));
        int cols = m.some(24, 15);
        for (int j = 0; j < cols; j++) for (int i = 0; i < 3; i++) {
            for (int k = 0; k < 4; k++) {
                int ci = i + (k > 1 ? 1 : 0), cj = (j + (k == 1 || k == 2 ? 1 : 0)) % cols;
                float f = ci / 3f, a = cj * TAU / cols, teeth = cj % 3 == 0 ? 1.1f : cj % 3 == 1 ? 0.85f : 0.65f, w = q * (1 + 0.14f * f * f), h = high * f * (ci == 3 ? teeth * (0.8f + 0.4f * rnd(cj, 2)) : 1);
                corner(k, cos(a) * w, ground + 0.03f + h, sin(a) * w, blend(lit(cos(a) * (ci == 3 ? 0.4f : 1), 0.3f + f, sin(a)), 0xFF704622, 0.45f * (1 - f)));
            }
            emit(m, SOAKED, j * 3 + i);
        }
        for (int i = 0, n = m.some(12, 7); i < n; i++) { float a = i * TAU / n + 0.3f, d = 1.0f + (R * 1.3f - 1.0f) * ease(e * (1.1f + 0.3f * rnd(i, 1))), y = -0.1f + 0.75f * sin(PI * clamp(e * 1.3f)) - 0.8f * e * e; mglob(m, cos(a) * d, y, sin(a) * d, cos(a), 0.3f - e, sin(a), 0.13f * p * left * ease(e * 6), 1.6f, t, i, 7, 1); }
        spray(m, 0, ground + 0.6f, 0, R * 1.35f, 1.4f * p, e, 26, 4, ground, 0.25f * p);
        ripple(m, 0, ground + 0.07f, 0, 0, 1, 0, R * 1.15f, e * 1.6f, TAN);
    }

    /** Mud Armor, the hard crust: cracked slabs of baked mud climb from your feet to your chest and stand out in spikes; now and then the spikes jab. It crumbles when the time is over. */
    private static void crustArmour(MagicMesh m, float t, float dur, float p) {
        float grow = ease(t / 14f), crumble = smooth((t - dur + 16) / 16f), ground = -1; if (crumble >= 1) return;
        int around = m.some(8, 6);
        for (int ring = 0; ring < 4; ring++) {
            float g = ease((t - ring * 3) / 8f); if (g <= 0) continue;
            float y0 = ground + 0.02f + ring * 0.33f, y1 = y0 + 0.36f, r0 = 0.78f - 0.07f * ring + (1 - g) * 0.8f, r1 = r0 - 0.11f;
            for (int i = 0; i < around; i++) {
                if (ring == 3 && i % 2 == 0) continue;                            // ragged at the top
                float a = i * TAU / around + ring * 0.39f, b = a + TAU / around * 0.82f, mid = (a + b) / 2, out = crumble * (0.5f + rnd(i, ring)), sink = -crumble * crumble * (1.2f + ring * 0.3f);
                float ox = cos(mid) * out, oz = sin(mid) * out, jag = 0.1f * rnd(i + ring * 9, 4);
                corner(0, cos(a) * r0 + ox, Math.max(ground, y0 + sink), sin(a) * r0 + oz, lit(cos(a), 0.2f, sin(a)));
                corner(1, cos(b) * r0 + ox, Math.max(ground, y0 + sink), sin(b) * r0 + oz, lit(cos(b), 0.2f, sin(b)));
                corner(2, cos(b) * r1 + ox, Math.max(ground, y1 + sink - jag) * g + y0 * (1 - g), sin(b) * r1 + oz, lit(cos(b), 0.6f, sin(b)));
                corner(3, cos(a) * r1 + ox, Math.max(ground, y1 + sink + jag) * g + y0 * (1 - g), sin(a) * r1 + oz, lit(cos(a), 0.6f, sin(a)));
                emit(m, CRACKED, i + ring * 5);
            }
        }
        float jab = Math.max(0, sin(t * 0.21f)); jab = jab * jab * jab * jab * jab * jab;
        for (int i = 0, n = m.some(10, 6); i < n; i++) {                       // the thorns of the crust
            float a = i * 2.4f, y = ground + 0.22f + 0.85f * rnd(i, 1), q = 0.66f + 0.24f * jab + crumble * (0.6f + rnd(i, 2)), g = ease((t - 8 - i) / 6f) * (1 - crumble);
            if (g < 0.05f) continue;
            PaintFigure.rest(); PaintFigure.bend(0, sin(a) * 1.25f, 0, -cos(a) * 1.25f); SPIKE.part(m, 0, cos(a) * q, Math.max(ground, y - crumble * crumble), sin(a) * q, (0.033f + 0.012f * rnd(i, 3)) * g * (1 + 0.35f * jab) * p);
        }
        for (int i = 0, n = m.some(8, 5); i < n; i++) { float a = i * TAU / n + t * 0.05f, f = frac(t * 0.02f + rnd(i, 6)), q = 1.05f + 0.15f * sin(t * 0.1f + i); clod(m, i % 2 == 0 ? CLOD : STONE, cos(a) * q, ground + 0.1f + 0.75f * f, sin(a) * q, 0.24f * sin(PI * f) * grow * (1 - crumble), a, i); }
        blot(m, 0, ground + 0.02f, 0, 1.25f * grow * (1 - crumble * 0.6f), SOAKED, 8, 0.05f);
        splashRing(m, 0, ground, 0, 0, 1, 0, 1.6f, 1.2f, t / 18f, 10, 3, 1);
        if (crumble > 0) spray(m, 0, -0.2f, 0, 1.8f, 0.8f, crumble, 20, 5, ground, 0.26f);
    }
    // ------------------------------------------------------------------ Ultimate: Swamp of Despair
    /** The field turns to bog, great hands and two mud giants drag themselves up out of it (0..170); at 180 the swamp heaves up in a ring and everything sinks. */
    private static void ultimate(MagicMesh m, float t, float dur, float r) {
        float age = t - 180, left = 1 - smooth((t - dur + 16) / 16f), in = ease(t / 40f), R = r * 0.8f, under = smooth((age - 14) / 30f);
        pool(m, 1, SKIN, R, t, in * (0.45f + 0.55f * left));
        boolean me = len(m.eye(0), 0, m.eye(2)) < 4;
        for (int i = 0, n = m.some(5, 3); i < n; i++) {                        // great hands that clutch up out of it
            float a = i * TAU / n + 0.5f, q = R * (i % 2 == 0 ? 0.82f : 0.5f), g = span(t, 24 + i * 14, 48 + i * 14, 170, 181), w = sin(t * 0.16f + i * 2.1f);
            if (g < 0.03f || age >= 0) continue;                                    // the columns take their place at the strike
            PaintFigure.rest(); for (int f = 0; f < 4; f++) { PaintFigure.bend(1 + f * 2, 0.4f + 0.5f * w + (age > 0 ? 0.6f : 0), 0, (f - 1.5f) * -0.2f); PaintFigure.bend(2 + f * 2, 0.45f + 0.5f * w, 0, 0); }
            HAND.draw(m, cos(a) * q, -3.6f * (1 - g) + 0.3f, sin(a) * q, 0.1f, (float) Math.atan2(-cos(a), -sin(a)), 0.2f * w, -1.5f, 99, 0.12f, WHITE);
            splashRing(m, cos(a) * q, 0.14f, sin(a) * q, 0, 1, 0, 2.2f, 1.6f, (t - 24 - i * 14) / 20f, 4, i, 1);
        }
        for (int k = -1; k <= 1; k += 2) {                                  // two giants of mud
            float g = span(t, 80 + 16 * k, 130 + 16 * k, 180 + 12, 180 + 50), size = 0.2f, sink = -46 * size * (1 - g), x = R * 0.55f, z = k * R * 0.6f, lift = smooth((t - 180 + 40) / 30f) * (1 - smooth((age + 2) / 5f));
            if (g < 0.03f) continue;
            PaintFigure.rest(); PaintFigure.bend(2, -0.4f - 1.9f * lift, 0, 0.35f + 0.4f * lift); PaintFigure.bend(4, -0.4f - 1.9f * lift, 0, -0.35f - 0.4f * lift); PaintFigure.bend(3, -0.5f, 0, 0); PaintFigure.bend(5, -0.5f, 0, 0); PaintFigure.bend(1, 0.2f * sin(t * 0.08f + k), 0.2f * sin(t * 0.05f), 0);
            MAN.draw(m, x, sink + 6 * size, z, size, (float) Math.atan2(-x, -z), 0, -sink - 6 * size - 0.05f, 99, 0.2f, WHITE);
        }
        for (int i = 0, n = m.some(3, 3); i < n && age < 0; i++) { float life = 24 + 3 * i, f = frac(t / life + 0.21f * i); int turn = (int) (t / life + 0.21f * i) * 7 + i; float a = rnd(turn, 3) * TAU, q = R * 0.9f * (float) Math.sqrt(rnd(turn, 4)); bubble(m, cos(a) * q, 0.15f, sin(a) * q, 0.9f * in, f, i, 1); }
        for (int i = 0, n = m.some(6, 3); i < n; i++) {                      // cattails round the edge
            float a = i * TAU / n, q = R * 0.93f, g = ease((t - 6 - i) / 9f) * left;
            if (g < 0.03f || age >= 0 && age < 16) continue;
            PaintFigure.rest(); PaintFigure.bend(REED, 0.08f * sin(t * 0.09f + i), i * 1.9f, 0); BITS.part(m, REED, cos(a) * q, 0.05f - 2.4f * (1 - g) - 2.4f * under, sin(a) * q, 0.1f);
        }
        if (age < 0) return;
        float h = age / 34f;
        for (int i = 0, n = m.some(4, 4); i < n; i++) {                      // the ring of columns that drags everything down
            float a = i * TAU / n + 0.2f, q = R * 0.68f * (1 - 0.3f * under), up = ease(age / 8f) * (1 - smooth((age - 16) / 24f));
            column(m, cos(a) * q, 0, sin(a) * q, 8.5f * up, 1.25f * up, t + i * 3, i, 1);
        }
        if (!me) column(m, 0, 0, 0, 13 * ease(age / 7f) * (1 - smooth((age - 14) / 24f)), 2.3f, t, 9, 1);
        splashRing(m, 0, 0.1f, 0, 0, 1, 0, R * 1.05f, 5.0f, h, m.some(12, 8), 4, 1);
        spray(m, 0, 1, 0, R * 1.1f, 6.0f, h, 12, 8, 0.1f, 0.9f);
    }
}
