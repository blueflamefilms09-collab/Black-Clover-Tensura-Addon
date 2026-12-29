package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;
import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Black Oil Magic: thick glossy black oil with violet and orange sheen on every edge, tar strings, long nails, black candles on a ritual disk, and orange fire once it is lit. */
final class BlackOilSpells extends MagicArt {
    private static final String[] PAGES = {"black_oil_strike", "sticky_tar", "curse_filled_nails", "oil_slick", "ignite_oil", "oil_slide", "oil_soaked_arms", "viscous_coat", "tar_pit",
        "curse_candle_ritual_disk", "black_oil_eruption", "black_oil_sea", "oil_spray", "tar_chains", "oil_geyser"};
    private static final int KIT = NAMES.length - 1;
    private static final PaintFigure FIST = new PaintFigure("black_oil_fist", KIT), HAND = new PaintFigure("black_oil_hand", KIT), CANDLE = new PaintFigure("black_oil_candle", KIT), ARM = new PaintFigure("black_oil_arm", KIT),
        DIRT = new PaintFigure("black_oil_block", KIT), ROCK = new PaintFigure("black_oil_stone", KIT), SKULL = new PaintFigure("black_oil_skull", KIT), BONE = new PaintFigure("black_oil_bone", KIT),
        HEART = new PaintFigure("black_oil_heart", KIT), MANA = new PaintFigure("black_oil_mana", KIT), HEAT = new PaintFigure("black_oil_heat", KIT);

    private static final int BLACK = 0xFF08040C, BODY = 0xFF2E1B40, VIO = 0xFFA862FF, ORG = 0xFFFF9634, MAG = 0xFFFF2FA0, PINK = 0xFFFFA6E2, WHITE = 0xFFFFF6FF, FIRE = 0xFFE64A12, GOLD = 0xFFFFC23A;

    @Override String[] pages() { return PAGES; }

    // ------------------------------------------------------------------ the oil itself
    /** What glossy black oil shows: black where it faces you, violet on one side of its outline and orange on the other, a white glint of the sky. */
    private static int oil(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float left) {
        float l = Math.max(1e-5f, len(nx, ny, nz)); nx /= l; ny /= l; nz /= l;
        float vx = m.eye(0) - x, vy = m.eye(1) - y, vz = m.eye(2) - z; l = Math.max(1e-5f, len(vx, vy, vz)); vx /= l; vy /= l; vz /= l;
        float face = Math.abs(nx * vx + ny * vy + nz * vz), rim = 1 - face; rim *= rim;
        int c = blend(BLACK, BODY, clamp(ny * 0.8f + 0.1f)), hue = blend(ORG, VIO, smooth(0.5f + 1.3f * (ny * 0.6f + nz * 0.55f + nx * 0.2f)));
        c = blend(c, hue, clamp(rim * 1.5f - 0.08f));
        float hx = vx + 0.36f, hy = vy + 0.86f, hz = vz + 0.36f, h = Math.abs(nx * hx + ny * hy + nz * hz) / Math.max(1e-5f, len(hx, hy, hz)); h *= h; h *= h; h *= h; h *= h;
        return alpha(blend(c, WHITE, 0.9f * h), left);
    }

    /** A wobbling lump of oil, drawn out behind along v. */
    private static void blob(MagicMesh m, float x, float y, float z, float vx, float vy, float vz, float r, float out, float t, int seed, int sides, float left) {
        if (r < 0.02f || left < 0.04f) return;
        axes(vx, vy, vz); int n = m.some(r < 0.17f ? Math.min(sides, 5) : sides, 4), rows = n < 7 ? 3 : n * 2 / 3;
        for (int k = 0; k <= rows; k++) for (int i = 0; i <= n; i++) {
            float a = PI * k / rows, b = TAU * (i % n) / n, c = -cos(a), s = sin(a), wob = 1 + 0.12f * sin(b * 2 + t * 0.7f + seed) * s + 0.10f * sin(a * 3 - t * 0.5f + b + seed * 2), u = cos(b) * s, w = sin(b) * s, f = c * (c < 0 ? 1 + out : 1);
            float ox = F[0] * c + F[3] * u + F[6] * w, oy = F[1] * c + F[4] * u + F[7] * w, oz = F[2] * c + F[5] * u + F[8] * w;
            float px = x + (F[0] * f + F[3] * u + F[6] * w) * r * wob, py = y + (F[1] * f + F[4] * u + F[7] * w) * r * wob, pz = z + (F[2] * f + F[5] * u + F[8] * w) * r * wob;
            m.node(px, py, pz, 0.4f, 0.4f, oil(m, px, py, pz, ox, oy, oz, left));
        }
        m.net(MOON, false, n + 1);
    }

    /** A rope of oil through the first n points of X, Y, Z with the half widths W. */
    private static void rope(MagicMesh m, int n, int sides, float left) {
        if (left < 0.04f) return;
        float px = 0.31f, py = 0.2f, pz = 0.93f; sides = m.some(sides, 4);
        for (int i = 0; i < n; i++) {
            int a = Math.max(0, i - 1), b = Math.min(n - 1, i + 1); float dx = X[b] - X[a], dy = Y[b] - Y[a], dz = Z[b] - Z[a], l = Math.max(1e-5f, len(dx, dy, dz)); dx /= l; dy /= l; dz /= l;
            float k = px * dx + py * dy + pz * dz; px -= k * dx; py -= k * dy; pz -= k * dz; l = Math.max(1e-5f, len(px, py, pz)); px /= l; py /= l; pz /= l; float qx = dy * pz - dz * py, qy = dz * px - dx * pz, qz = dx * py - dy * px;
            for (int s = 0; s <= sides; s++) { float g = TAU * s / sides, c = cos(g), e = sin(g), nx = px * c + qx * e, ny = py * c + qy * e, nz = pz * c + qz * e, x = X[i] + nx * W[i], y = Y[i] + ny * W[i], z = Z[i] + nz * W[i]; m.node(x, y, z, 0.4f, 0.4f, oil(m, x, y, z, nx, ny, nz, left)); }
        }
        m.net(MOON, false, sides + 1);
    }

    /** The bright line of sheen along the first n points of X, Y, Z, lifted a little. */
    private static void gloss(MagicMesh m, int n, float lift, float half, int col, float left) {
        if (left < 0.04f) return;
        for (int i = 0; i < n; i++) m.point(X[i], Y[i] + W[i] * 0.9f + lift, Z[i], half * (i == 0 || i == n - 1 ? 0.2f : 1), alpha(col, left));
        m.ribbon(RIBBON, false, 0, 0.5f);
    }

    /** A torn sheet of oil that leaps out in a ring round n. {@code e} 0..1. */
    private static void crown(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float reach, float high, float e, int teeth, int salt, float left) {
        if (e <= 0 || e >= 1 || left < 0.04f) return;
        axes(nx, ny, nz); float g = ease(e * 1.5f), up = high * sin(PI * clamp(e * 1.05f + 0.04f)) * 1.4f, open = 0.35f + 0.65f * g;
        int rows = 3, cols = m.some(teeth * 4, teeth * 2);
        for (int i = 0; i <= rows; i++) for (int k = 0; k <= cols; k++) {
            float f = i == 2 ? 0.86f : i == 1 ? 0.45f : i / (float) rows, a = TAU * (k % cols) / cols, tooth = 0.5f + 0.5f * cos(a * teeth), wild = 0.75f + 0.25f * sin(a * 3 + salt), h = up * wild * (0.3f + 0.9f * tooth * tooth) * f, o = reach * open * (0.45f + 0.55f * f * (0.8f + 0.4f * tooth)) * (0.7f + 0.3f * g);
            float ox = F[3] * cos(a) + F[6] * sin(a), oy = F[4] * cos(a) + F[7] * sin(a), oz = F[5] * cos(a) + F[8] * sin(a), px = x + ox * o + F[0] * h, py = y + oy * o + F[1] * h, pz = z + oz * o + F[2] * h;
            int hue = blend(ORG, VIO, smooth(0.5f + 1.5f * sin(a * 2 + salt))), c = blend(BLACK, BODY, f);
            if (i > 0 && sin(a * teeth * 0.5f + salt + f * 2) > 0.85f) c = blend(c, hue, 0.4f);
            m.node(px, py, pz, 0.4f, 0.4f, alpha(i == rows ? hue : c, left));
        }
        m.net(MOON, false, cols + 1);
        for (int i = 0, n = m.some(teeth, teeth / 2); i < n; i++) { float a = i * TAU / n, o = reach * (0.9f + 0.7f * e), h = up * (0.9f + 0.5f * rnd(i, salt)); float ox = F[3] * cos(a) + F[6] * sin(a), oy = F[4] * cos(a) + F[7] * sin(a), oz = F[5] * cos(a) + F[8] * sin(a); blob(m, x + ox * o + F[0] * h, y + oy * o + F[1] * h, z + oz * o + F[2] * h, ox, oy, oz, reach * 0.07f * (1 - e * e), 1.2f, e * 20, i, 6, left); }
    }

    /** The colour of the skin of a pool: black, with bands of violet and orange that slowly swim across it. */
    private static int film(float x, float z, float t, float left) {
        float w = sin(x * 1.5f + 1.8f * sin(z * 1.1f + t * 0.03f) - t * 0.08f) + 0.7f * sin(z * 1.9f - x * 0.6f + 1.2f * sin(x * 0.8f - t * 0.02f) + t * 0.05f);
        int c = blend(BLACK, BODY, 0.45f + 0.35f * sin(x * 0.9f + z * 1.3f));
        if (w > 0.8f) c = blend(c, VIO, clamp((w - 0.8f) * 1.7f)); else if (w < -0.95f) c = blend(c, ORG, clamp((-w - 0.95f) * 1.9f));
        return alpha(c, left);
    }

    /** A flat pool of oil at height y: an uneven outline, the sheen swirling on it, a fat rim with a bright edge. sx, sz stretch it. */
    private static void pool(MagicMesh m, float cx, float y, float cz, float r, float sx, float sz, float t, int seed, float rim, float left) {
        if (r < 0.15f || left < 0.04f) return;
        boolean wide = r > 1.7f; int n = m.some(wide ? r > 7 ? 36 : 28 : 14, 10), rows = m.some(wide ? 5 : 2, 2);
        for (int k = 0; k <= rows; k++) for (int i = 0; i <= n; i++) {
            float f = k / (float) rows, a = TAU * (i % n) / n, q = r * f * (1 + f * (0.06f * sin(a * 3 + seed) + 0.04f * sin(a * 7 + seed * 2)));
            m.node(cx + cos(a) * q * sx, y + 0.02f + 0.01f * sin(q * 3 - t * 0.15f), cz + sin(a) * q * sz, 0.4f, 0.4f, film(cos(a) * q * (r > 7 ? 0.55f : 1), sin(a) * q * (r > 7 ? 0.55f : 1), t, left));
        }
        m.net(MOON, false, n + 1);
        int sides = m.some(wide ? 5 : 3, 3);
        for (int i = 0; i <= n; i++) {
            float a = TAU * (i % n) / n, q = r * (1 + 0.06f * sin(a * 3 + seed) + 0.04f * sin(a * 7 + seed * 2)), th = rim * (1 + 0.45f * sin(a * 5 + seed + t * 0.04f));
            for (int k = 0; k <= sides; k++) { float b = PI * k / sides, o = q + cos(b) * th, py = y + sin(b) * th * 0.9f, px = cx + cos(a) * o * sx, pz = cz + sin(a) * o * sz; m.node(px, py, pz, 0.4f, 0.4f, oil(m, px, py, pz, cos(a) * cos(b), sin(b), sin(a) * cos(b), left)); }
        }
        m.net(MOON, false, sides + 1);
        for (int side = 0; side < 2; side++) {                                                  // the two bright edges: violet outside, orange inside
            for (int i = 0, c = wide ? 32 : 16; i <= c; i++) { float a = TAU * i / c, q = r * (1 + 0.06f * sin(a * 3 + seed) + 0.04f * sin(a * 7 + seed * 2)) + (side == 0 ? rim * 1.05f : -rim * 1.05f); m.point(cx + cos(a) * q * sx, y + 0.06f, cz + sin(a) * q * sz, rim * 0.28f, alpha(side == 0 ? VIO : ORG, (0.55f + 0.45f * sin(a * 3 + t * 0.1f + side * 3)) * left)); }
            m.ribbon(RIBBON, false, 0, 0.5f);
        }
    }

    /** A bubble that swells on the oil and bursts. */
    private static void bubble(MagicMesh m, float x, float y, float z, float r, float f, int seed, float t, float left) {
        if (f < 0.8f) blob(m, x, y + r * f * 0.5f, z, 0, 1, 0, r * smooth(f * 1.3f), 0, t, seed, 8, left); else crown(m, x, y, z, 0, 1, 0, r * 2f, r * 1.6f, (f - 0.8f) / 0.2f, 5, seed, left);
    }

    /** Drops that spray from a point and fall. */
    private static void drops(MagicMesh m, float x, float y, float z, float reach, float up, float e, int many, int salt, float size, float floor, float t, float left) {
        if (e <= 0 || e >= 1) return;
        for (int i = 0, n = m.some(many, many / 3); i < n; i++) {
            float a = i * 2.4f + salt, v = 0.45f + 0.65f * rnd(i, salt), d = reach * v * ease(e), h = up * (2.6f * e * (0.5f + rnd(i, salt + 1)) - 2.6f * e * e); if (y + h < floor) continue;
            blob(m, x + cos(a) * d, y + h, z + sin(a) * d, cos(a), up * (1.2f - 3 * e) / Math.max(0.5f, reach), sin(a), size * (0.6f + 0.8f * rnd(i, salt + 2)) * (1 - 0.6f * e), 1.1f, t, i, 6, left);
        }
    }

    /** A candle flame: a white drop with magenta and violet light round it. */
    private static void candle(MagicMesh m, float x, float y, float z, float h, float t, int seed) {
        if (h < 0.05f) return; float lick = 1 + 0.12f * sin(t * 0.9f + seed * 2), b = 0.10f * h * sin(t * 0.45f + seed);
        m.halo(x, y + 0.4f * h, z, 0.3f * h, 1.5f * h, alpha(VIO, 0.8f)); m.halo(x, y + 0.35f * h, z, 0.2f * h, 0.8f * h, alpha(MAG, 0.85f));
        int n = 7, sides = m.some(7, 4);
        for (int i = 0; i < n; i++) for (int s = 0; s <= sides; s++) { float f = i / (n - 1f), q = h * 0.27f * (float) Math.pow(Math.max(0, sin(PI * (float) Math.pow(f * 0.98f + 0.01f, 0.55f))), 0.9f), a = TAU * (s % sides) / sides; m.node(x + cos(a) * q + b * f * f, y + h * lick * f, z + sin(a) * q, 0.4f, 0.4f, blend(blend(PINK, WHITE, smooth(f * 4)), MAG, smooth((f - 0.35f) * 1.8f)) | 0xFF000000); }
        m.net(MOON, false, sides + 1);
    }

    /** A block or a relic, turning. */
    private static void thing(MagicMesh m, PaintFigure f, float x, float y, float z, float size, float yaw, float tip) { PaintFigure.rest(); if (size > 0.004f) f.draw(m, x, y, z, size, yaw, tip, -99, 99, 0.1f, 0xFFFFFFFF); }

    // ------------------------------------------------------------------ casts
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        switch (spell) {
            case 0 -> strike(m, t, dur, len, p); case 1 -> tarShot(m, t, dur, len, p); case 2 -> rake(m, t, dur, len, p); case 3 -> slick(m, t, dur, len, p);
            case 4 -> spark(m, t, dur, len, p); case 5 -> slide(m, t, dur, len, p); case 12 -> spray(m, t, dur, len, p); case 13 -> lash(m, t, dur, len, p);
            default -> { return false; }
        }
        return true;
    }

    /** Black Oil Strike: a great blocky fist of oil punches out of a ring of splash, two wings of oil torn along behind it. */
    private void strike(MagicMesh m, float t, float dur, float len, float p) {
        float left = 1 - smooth((t - dur + 4) / 4), x = Math.min(len, 1.7f + 1.6f * t), s = 0.19f * p * (0.45f + 0.55f * ease(t / 3)) * (0.3f + 0.7f * left);
        crown(m, 1.9f, -0.2f, 0, 1, 0, 0, 1.6f * p, 0.8f * p, t / 9, 9, 1, 1);
        for (int k = -2; k <= 2; k++) {                                                        // two pairs of wings and the keel
            int c = 12; float tail = Math.max(1.5f, x - 6.5f - (t * 1.6f - x + 1.7f));
            for (int i = 0; i < c; i++) { float f = i / (c - 1f), side = Math.signum(k) * ((Math.abs(k) == 2 ? 2.5f : 1.6f) - (Math.abs(k) == 2 ? 2.0f : 1.1f) * f * f) * p; X[i] = mix(Math.min(tail, x - 0.6f), x - 0.5f, f); Z[i] = side + 0.14f * sin(f * 9 - t + k) * (1 - f);
                Y[i] = (k == 0 ? -0.7f * (1 - f) : (Math.abs(k) == 2 ? 1.5f * sin(f * PI) : 0.25f * sin(f * PI)) - 0.45f * (1 - f)) * p; W[i] = p * (0.17f + 0.55f * f * f * (Math.abs(k) == 1 ? 1 : 0.75f)); }
            rope(m, c, 6, left); if (k != 0) gloss(m, c, 0.02f, 0.05f, k > 0 ? VIO : ORG, left);
        }
        thing(m, FIST, x, 0, 0, s, PI / 2, 0);
        m.halo(x + 0.6f, 0, 0, 0.6f, 1.6f * p, alpha(VIO, 0.45f * left));
        for (int i = 0, n = m.some(14, 7); i < n; i++) { float f = frac(t * 0.13f + i / (float) n), a = i * 2.4f, q = (0.55f + 1.0f * f) * p, at = x - 0.4f - 3.5f * f; if (at > 1.6f) blob(m, at, cos(a) * q * 0.7f - 0.5f * f * f, sin(a) * q, 1, 0, 0, 0.12f * p * (1 - f) * left, 1.6f, t, i, 6, 1); }
    }

    /** Sticky Tar: a fat wobbling glob lobbed out, sticky strings of tar stretching from it back round both sides of you until they snap. */
    private void tarShot(MagicMesh m, float t, float dur, float len, float p) {
        float left = 1 - smooth((t - dur + 3) / 3), x = Math.min(len, 1.7f + 1.3f * t), go = clamp((x - 1.7f) / Math.max(1, len - 1.7f)), y = 2.7f * sin(PI * go) * p, r = 1.05f * p * (0.6f + 0.4f * ease(t / 3));
        float snap = smooth((t - 6) / 5);
        for (int k = 0; k < 6; k++) {
            float a = k * TAU / 6 + 0.5f, az = cos(a) * 2.6f * p, ay = sin(a) * 1.5f * p; int c = 12; float reach = 1 - snap * 0.35f;
            for (int i = 0; i < c; i++) { float f = i / (c - 1f) * reach, g = 1 - f; X[i] = mix(x, 1.8f, f); Y[i] = mix(y, ay, f * f * (3 - 2 * f)) - 0.55f * sin(PI * f) * g - 0.8f * snap * f * f; Z[i] = az * smooth(f * 1.3f); W[i] = p * (0.17f + 0.22f * g * g * g + 0.15f * (float) Math.pow(f, 6) + 0.035f * sin(f * 23 + k)); }
            rope(m, c, 5, left); if (k % 2 == 0) gloss(m, c, 0, 0.025f, k % 4 == 0 ? VIO : ORG, left);
            if (snap < 0.6f) blob(m, X[c - 1], Y[c - 1], Z[c - 1], 0, 1, 0, 0.18f * p, 0, t, k, 7, left);
        }
        blob(m, x, y, 0, 1, 0.3f * (0.5f - go), 0, r, 0.5f, t, 2, 14, left);
        for (int i = 0; i < 3; i++) { float a = i * 2.1f + t * 0.5f; blob(m, x - 0.2f, y + cos(a) * r * 1.3f, sin(a) * r * 1.3f, 1, 0, 0, r * 0.28f, 0.9f, t, i, 7, left); }
    }

    /** Curse-Filled Nails: a hand of oil with five long nails sweeps in from your shoulder and rakes across to the target, five streaks of curse behind it. */
    private void rake(MagicMesh m, float t, float dur, float len, float p) {
        float left = 1 - smooth((t - dur + 4) / 4), go = ease(t / (0.55f * dur)), L = Math.max(2.6f, len);
        float hx = mix(1.8f, L - 0.9f, go), hz = mix(2.1f, 0.4f, go * go), hy = mix(0.7f, -0.15f, go) + 0.7f * sin(PI * go);
        for (int k = 0; k < 5; k++) {                                                          // the streaks the nails leave
            int c = 12; for (int pass = 0; pass < 2; pass++) {
                for (int i = 0; i < c; i++) { float f = i / (c - 1f), g = Math.max(0, go - 0.75f * (1 - f)); float nx = mix(1.8f, L - 0.9f, g) + 1.8f, nz = mix(2.1f, 0.4f, g * g) - 0.8f * g + (k - 2) * 0.55f * p, ny = mix(0.7f, -0.15f, g) + 0.7f * sin(PI * g) - 0.25f + (k - 2) * 0.34f;
                    m.point(Math.max(1.7f, nx), ny, nz, p * (pass == 0 ? 0.28f : 0.11f) * f, alpha(pass == 0 ? 0xFF22062A : MAG, left * f)); }
                m.ribbon(RIBBON, false, 0, 0.5f);
            }
        }
        PaintFigure.rest();
        for (int k = 1; k <= 4; k++) PaintFigure.bend(k, 0.28f * smooth(go * 1.6f - 0.4f), 0, 0);
        HAND.draw(m, hx, hy, hz, 0.097f * p * (0.6f + 0.4f * ease(t / 3)) * (0.4f + 0.6f * left), PI / 2 - 0.55f * go, 0.12f, -99, 99, 0.1f, 0xFFFFFFFF);
        m.halo(hx + 1.0f, hy, hz - 0.4f, 0.9f, 1.8f * p, alpha(MAG, 0.45f * left));
        for (int i = 0, n = m.some(8, 4); i < n; i++) { float f = frac(t * 0.17f + i / (float) n); blob(m, hx - f * 0.8f, hy - 0.2f - f * f * 0.9f, hz + (rnd(i, 3) - 0.5f) * 0.6f, 0, -1, 0, 0.08f * (1 - f) * left, 1, t, i, 6, 1); }
    }

    /** Oil Slick: a wide flat wave of oil flung from the palm, a fat crest rolling out in a fan and laying a shining sheet behind it. */
    private void slick(MagicMesh m, float t, float dur, float len, float p) {
        float left = 1 - smooth((t - dur + 6) / 6), go = ease(t / (0.7f * dur)), R = mix(2.0f, len, go), from = Math.max(1.8f, R - 3.4f), half = 0.82f;
        int cols = m.some(22, 12), rows = m.some(6, 4);
        for (int i = 0; i <= rows; i++) for (int k = 0; k <= cols; k++) {
            float f = i / (float) rows, a = mix(-half, half, k / (float) cols), q = mix(from, R, f), x = cos(a) * q, z = sin(a) * q, y = -0.5f - 0.85f * smooth((q - 2) / 5) * (0.4f + 0.6f * go) + 0.6f * f * f * f * (1 - 0.6f * go) + 0.05f * sin(a * 9 + q * 2);
            m.node(x, y, z, 0.4f, 0.4f, film(x, z, t * 2, left * smooth(f * 2.5f)));
        }
        m.net(MOON, false, cols + 1);
        int c = 30;                                                                             // the crest
        for (int i = 0; i < c; i++) { float f = i / (c - 1f), a = mix(-half - 0.04f, half + 0.04f, f), q = R + 0.14f * sin(f * 23 + t * 0.6f), h = -0.5f - 0.85f * smooth((q - 2) / 5) * (0.4f + 0.6f * go) + 0.6f * (1 - 0.6f * go);
            X[i] = cos(a) * q; Z[i] = sin(a) * q; Y[i] = h + 0.12f * sin(f * 31 - t); W[i] = p * (0.06f + 0.19f * (float) Math.sqrt(Math.max(0, sin(PI * f))) * (0.75f + 0.25f * sin(f * 40))) * (0.5f + 0.5f * left); }
        rope(m, c, 7, left); gloss(m, c, 0.02f, 0.05f, VIO, left);
        for (int k = 0; k < 9; k++) {                                                          // the teeth of the wave
            float a = mix(-half, half, (k + 0.5f) / 9), q = R, h = -0.5f - 0.85f * smooth((q - 2) / 5) * (0.4f + 0.6f * go) + 0.6f * (1 - 0.6f * go), tall = (0.9f + 0.9f * rnd(k, 8)) * sin(PI * clamp(t / dur * 1.05f)) * p;
            if (tall < 0.15f) continue; int n = 7;
            for (int i = 0; i < n; i++) { float f = i / (n - 1f), o = q + 0.8f * f * f; X[i] = cos(a) * o; Z[i] = sin(a) * o; Y[i] = h + tall * (1.5f * f - 0.6f * f * f); W[i] = p * (0.24f * (1 - f) * (1 - f) + 0.06f + (i == n - 2 ? 0.07f : 0) - (i == n - 1 ? 0.04f : 0)); }
            rope(m, n, 5, left); gloss(m, n, -0.05f, 0.03f, k % 2 == 0 ? VIO : ORG, left);
        }
        for (int i = 0, n = m.some(26, 10); i < n; i++) { float a = mix(-half, half, rnd(i, 1)), q = R + (0.2f + 1.1f * rnd(i, 2)) * clamp(t / 7), h = -0.4f + (rnd(i, 3) - 0.35f) * 1.6f * sin(PI * clamp(t / dur * (0.7f + rnd(i, 4)))) - 0.5f * go; blob(m, cos(a) * q, Math.max(-1.35f, h), sin(a) * q, cos(a), 0.2f, sin(a), p * (0.06f + 0.08f * rnd(i, 5)) * left, 1.4f, t, i, 6, 1); }
        for (int k = -1; k <= 1; k++) { int n = 8; for (int i = 0; i < n; i++) { float f = i / (n - 1f), q = mix(1.6f, R, f), a = k * 0.55f * smooth(f * 1.5f); X[i] = cos(a) * q; Z[i] = sin(a) * q; Y[i] = -0.45f - 0.7f * f * go + 0.2f * sin(f * 8 + k); W[i] = p * (0.04f + 0.12f * f); } rope(m, n, 5, left * (1 - go * go)); }
    }

    /** Ignite Oil: a snap that sets a ring of flame by your shoulder, and a burning fuse that races from it to the soaked target. */
    private void spark(MagicMesh m, float t, float dur, float len, float p) {
        float go = ease(t / (0.55f * dur)), left = 1 - smooth((t - dur + 4) / 4), x = mix(1.8f, Math.max(2f, len), go), snap = ease(t / 4) * (1 - smooth((t - 0.55f * dur) / (0.35f * dur)));
        sparks(m, 1.9f, 0, 0.3f, 2.0f, clamp(t / (0.8f * dur)), 24, 2, WHITE, ORG);
        for (int i = 0; i < 10; i++) { float a = i * TAU / 10 + t * 0.15f, q = 1.35f * (0.5f + 0.5f * snap); flare(m, 1.9f, cos(a) * q * 0.8f, sin(a) * q + 0.3f, -sin(a) * 0.3f + cos(a) * 0.5f, cos(a) * 0.3f + sin(a) * 0.5f, 0.9f * snap, 0.17f); }
        for (int o = 0; o < 3; o++) {                                                          // a jagged running flame: smoke, fire, white heart
            for (int i = 0; i <= 14; i++) { float f = i / 14f, at = mix(1.8f, x, f), k = (float) Math.sin(PI * f); m.point(at, (rnd(i, 7) - 0.5f) * 0.55f * k, 1.0f * (1 - f) * (1 - f) + (rnd(i, 9) - 0.5f) * 0.7f * k, p * (o == 0 ? 0.34f : o == 1 ? 0.2f : 0.07f) * (0.45f + 0.55f * f), alpha(o == 0 ? 0xFF7A1D0A : o == 1 ? ORG : 0xFFFFF2B0, left)); }
            m.ribbon(o == 0 ? FLAME : RIBBON, false, 2.5f, -t * 0.2f);
        }
        for (int i = 0; i < 6; i++) { float f = (i + 0.5f) / 6; tongueAt(m, mix(1.8f, x, f), 0, (1 - f) * (1 - f), 1.0f * p * left * clamp((go - f * 0.6f) * 3), 0.24f, t, i); }
        FlowSoft.lump(m, x, 0, 0, 0.42f * p * left, 0.85f, BLACK, 3, t); m.light(x, 0, 0, 1.6f * p, ORG, left);
    }
    /** A bush of flame: a small boiling core and long tongues thrown up and out of it, so it never reads as a ball. */
    private static void fireball(MagicMesh m, float x, float y, float z, float r, float hot, float t, int seed) {
        if (r < 0.05f) return;
        FlowSoft.lump(m, x, y, z, r * 0.45f, hot, 0xFF120A16, seed, t);
        for (int k = 0; k < 5; k++) { float a = seed * 1.7f + k * 1.257f + t * 0.1f, big = 0.75f + 0.6f * rnd(seed + k, 4), lick = 0.8f + 0.35f * sin(t * 0.8f + k * 2 + seed), up = k == 0 ? 1.2f : 0.2f + 0.65f * rnd(seed + k, 6), out = k == 0 ? 0.2f : 0.85f;
            m.streak(FLAME, false, x - cos(a) * r * 0.3f, y - r * 0.4f, z - sin(a) * r * 0.3f, cos(a) * r * out * 1.5f * big, r * up * 2.1f * big * lick, sin(a) * r * out * 1.5f * big, r * 0.75f, alpha(blend(FIRE, ORG, hot), clamp(hot * 1.8f)), alpha(0xFF7A1D0A, 0.5f * clamp(hot * 1.8f)));
            if (k < 3) m.streak(FLAME, false, x, y - r * 0.3f, z, cos(a) * r * out * 0.8f, r * up * 1.3f * lick, sin(a) * r * out * 0.8f, r * 0.45f, alpha(GOLD, clamp(hot * 1.8f - 0.4f)), alpha(ORG, 0)); }
    }
    /** A spike of flame from a point along d: orange skin, yellow heart. */
    private static void flare(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float half) {
        if (dx * dx + dy * dy + dz * dz < 0.01f) return;
        m.streak(FLAME, false, x, y, z, dx * 1.5f, dy * 1.5f, dz * 1.5f, half * 1.4f, FIRE, alpha(0xFF7A1D0A, 0.3f));
        m.streak(RIBBON, false, x, y, z, dx, dy, dz, half * 0.6f, GOLD, alpha(ORG, 0));
    }
    private static void tongueAt(MagicMesh m, float x, float y, float z, float high, float half, float t, int seed) {
        if (high < 0.08f) return;
        for (int o = 0; o < 2; o++) {
            for (int q = 0; q <= 5; q++) { float f = q / 5f, b = 0.2f * high * f * sin(t * 0.5f + seed * 1.7f - f * 3.2f); m.point(x + b, y + high * (o == 0 ? 1 : 0.65f) * f, z + 0.7f * b, half * (o == 0 ? 1 : 0.55f) * (0.8f + 1.0f * f - 1.75f * f * f), alpha(o == 0 ? blend(FIRE, 0xFF7A1D0A, f) : GOLD, 1 - 0.55f * f * f)); }
            m.ribbon(FLAME, false, 0.8f, t * 0.065f + seed * 0.37f);
        }
    }

    /** Oil Slide: a skater's spray, plumes of oil thrown up and out on both sides one after another, two shining tracks left on the ground. */
    private void slide(MagicMesh m, float t, float dur, float len, float p) {
        float left = 1 - smooth((t - dur + 5) / 5), at = len * ease(t / (0.72f * dur)), floor = -0.28f, nose = at + 1.1f;
        for (int side = -1; side <= 1; side += 2) {
            for (int k = 0; k < 6; k++) {                                                      // the plumes: the newest is the tallest
                float x = nose - 0.75f * k - (side > 0 ? 0.3f : 0), age = k / 5f, tall = (2.3f - 1.6f * age) * p * (0.85f + 0.15f * sin(t * 0.8f + k * 2 + side)), out = (0.8f + 1.3f * age) * p; int c = 8;
                if (x < -0.4f) continue;
                for (int i = 0; i < c; i++) { float f = i / (c - 1f); X[i] = x - (0.5f + 0.5f * age) * f * f * 1.4f; Y[i] = floor + tall * (2.1f * f - 1.45f * f * f); Z[i] = side * (0.45f + out * f); W[i] = p * ((0.42f * (1 - f) * (1 - f) + 0.08f) * (1 - 0.35f * age) + (i == c - 2 ? 0.07f : 0) - (i == c - 1 ? 0.02f : 0)); }
                rope(m, c, 5, left); gloss(m, c, -0.04f, 0.035f, side > 0 ? VIO : ORG, left);
                blob(m, X[c - 1] - 0.2f, Y[c - 1] - 0.1f, Z[c - 1] + side * 0.25f, -0.4f, -0.5f, side, 0.1f * p * left, 1.2f, t, k + side, 6, 1);
            }
            for (int i = 0; i < 12; i++) { X[i] = mix(-0.3f, Math.max(0, at), i / 11f); Y[i] = floor + 0.02f; Z[i] = side * 0.34f; W[i] = 0.11f; }
            rope(m, 12, 5, left); gloss(m, 12, 0.02f, 0.035f, side > 0 ? VIO : ORG, left);
        }
        pool(m, Math.max(0.2f, at - 0.3f), floor, 0, 0.8f * p * left, 1.5f, 0.9f, t * 2, 4, 0.1f, left);
        drops(m, nose - 0.3f, floor + 0.9f, 0, 3.0f * p, 1.6f, clamp(t / dur), 20, 4, 0.14f, floor, t, left);
    }

    /** Oil Spray: a blast of countless drops and jets that opens into a cone, a sickly violet and green blight hanging in it. */
    private void spray(MagicMesh m, float t, float dur, float len, float p) {
        float left = 1 - smooth((t - dur + 5) / 5), R = mix(1.8f, len, ease(t / (0.6f * dur)));
        for (int i = 0, n = m.some(8, 5); i < n; i++) { float f = (i + 0.7f) / n, q = mix(1.9f, R, f), a = i * 2.4f + t * 0.1f, o = q * 0.34f; FlowSoft.puff(m, q, cos(a) * o * 0.7f - 0.1f, sin(a) * o, 0.45f + q * 0.14f, 0xFF1C2410, i % 2 == 0 ? 0xFF7FA03A : 0xFF8A4CB0, 0.55f * left, i, t); }
        for (int k = 0; k < 7; k++) {                                                          // the jets
            float a = k * TAU / 7 + 0.3f, o = k == 0 ? 0 : 0.68f; int c = 9; float reach = R * (0.85f + 0.15f * rnd(k, 2)), tail = smooth((t - 0.45f * dur) / (0.4f * dur));
            for (int i = 0; i < c; i++) { float f = mix(tail, 1, i / (c - 1f)), q = mix(1.6f, reach, f); X[i] = q; Y[i] = -0.2f + cos(a) * o * (q - 1.4f) * 0.75f - 0.02f * (q - 1.6f) * (q - 1.6f) + 0.07f * sin(f * 13 - t + k); Z[i] = sin(a) * o * (q - 1.4f) + 0.07f * cos(f * 11 - t + k); W[i] = p * (0.022f + 0.085f * (i / (c - 1f)) * (i / (c - 1f))) * (1 + 0.5f * sin(f * 19 - t * 1.3f)); }
            rope(m, c, 5, left); blob(m, X[c - 1], Y[c - 1], Z[c - 1], 1, cos(a) * o, sin(a) * o, 0.19f * p * left, 0.7f, t, k, 8, 1);
        }
        for (int i = 0, n = m.some(10, 6); i < n; i++) { float f = clamp(t / dur * (1.1f + 0.5f * rnd(i, 7))), a = i * TAU / n + 0.5f; blob(m, 1.8f + 2.0f * f, -0.2f + (sin(a) * 2.6f + 0.6f) * f - 1.2f * f * f, cos(a) * 3.0f * f, 1, sin(a), cos(a), 0.2f * p * 0.6f * (1 - 0.5f * f) * left, 1.8f, t, i, 7, 1); }
        for (int i = 0, n = m.some(60, 20); i < n; i++) { float f = frac(rnd(i, 3) + t * 0.11f), q = mix(1.8f, R, f), a = rnd(i, 4) * TAU, o = (float) Math.sqrt(rnd(i, 5)) * 0.72f * (q - 1.4f); float y = -0.2f + cos(a) * o * 0.75f - 0.02f * (q - 1.6f) * (q - 1.6f), z = sin(a) * o; if (i % 7 == 0) m.sprite(SPARK, true, q, y, z, 0.13f * left, a, alpha(VIO, left)); blob(m, q, y, z, 1, cos(a) * o / q, sin(a) * o / q, (0.05f + 0.07f * rnd(i, 6)) * p * 0.6f * left, 2.2f, t, i, 5, 1); }
    }

    /** Tar Chains, on the way: a thick chain of tar flung out from the hand. */
    private void lash(MagicMesh m, float t, float dur, float len, float p) {
        float left = 1 - smooth((t - dur + 3) / 3), x = mix(1.8f, Math.max(2, len), ease(t / (0.6f * dur)));
        for (int k = -1; k <= 1; k += 2) {
            for (int i = 0; i < 24; i++) { float f = i / 23f; X[i] = mix(1.6f, x, f); Y[i] = -0.35f * (1 - f) + 1.3f * sin(PI * f) * (k > 0 ? 1 : 0.45f) + sin(f * 8 - t * 0.8f) * 0.25f * (1 - f); Z[i] = k * (2.2f * sin(PI * f) + 0.3f * (1 - f)); }
            chain(m, 24, 2.2f, 20, 0xFF140A20, 0xFF5A3A80, 0xFFD0A0FF, t * 0.05f, 0, left); W[0] = 0.02f;
        }
        blob(m, x, 0, 0, 1, 0, 0, 0.55f * left, 0.8f, t, 1, 12, 1);
        drops(m, 1.9f, -0.2f, 0, 1.8f, 0.8f, t / dur, 12, 3, 0.11f, -1.2f, t, 1);
    }

    // ------------------------------------------------------------------ on the ground
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        switch (spell) {
            case 1 -> tarSpot(m, t, dur, r); case 3 -> slickFilm(m, t, dur, r); case 5 -> skid(m, t, dur, r); case 7 -> coat(m, t, dur, r); case 8 -> pit(m, t, dur, r);
            case 9 -> ritual(m, t, dur, r); case 10 -> eruption(m, t, dur, r); case 11 -> sea(m, t, dur, r); case 13 -> chains(m, t, dur, r); case 14 -> geyser(m, t, dur, r);
            default -> { return false; }
        }
        return true;
    }

    /** Sticky Tar, where it lands: a puddle that keeps pulling up into stretching strands and lets them drop. */
    private void tarSpot(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 10) / 10), in = ease(t / 8), R = r * in * (0.35f + 0.65f * left);
        pool(m, 0, 0.02f, 0, R, 1, 1, t, 3, 0.16f, left);
        for (int i = 0, n = m.some(7, 4); i < n; i++) {
            float a = i * TAU / n + 0.4f * rnd(i, 1), q = R * (0.3f + 0.5f * rnd(i, 2)), f = frac(t * 0.032f + rnd(i, 3)), h = 1.25f * sin(PI * clamp(f * 1.15f)) * in * left, thin = 1 - 0.85f * smooth((f - 0.25f) / 0.5f);
            if (h < 0.12f) continue; int c = 9;
            for (int j = 0; j < c; j++) { float g = j / (c - 1f), waist = sin(PI * g); X[j] = cos(a) * q + 0.15f * h * g * g * sin(i * 3.0f); Z[j] = sin(a) * q; Y[j] = 0.02f + h * g; W[j] = (0.30f * (1 - g) * (1 - g) * (1 - g) + 0.11f * (float) Math.pow(g, 4) + 0.075f * thin - 0.05f * waist * (1 - thin)) * (j == c - 1 ? 0.3f : 1); }
            rope(m, c, 6, left); blob(m, X[c - 1], Y[c - 1] + 0.04f, Z[c - 1], 0, 1, 0, 0.12f, 0.2f, t, i, 7, left);
        }
        for (int i = 0; i < 4; i++) { float a = i * 1.7f + 0.3f, q = R * (0.2f + 0.55f * rnd(i, 4)); bubble(m, cos(a) * q, 0.05f, sin(a) * q, 0.22f, frac(t * 0.04f + i * 0.27f), i, t, left * in); }
    }

    /** Oil Slick on the ground: an uneven glossy film with the colours swimming in it, broken into splashes round its edge. */
    private void slickFilm(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 10) / 10), in = ease(t / 8), R = r * in;
        pool(m, 0, 0.02f, 0, R * 0.82f, 1.15f, 0.95f, t, 5, 0.07f, left);
        for (int i = 0, n = m.some(7, 4); i < n; i++) { float a = i * TAU / n + 0.6f * rnd(i, 1), q = R * (0.85f + 0.3f * rnd(i, 2)); pool(m, cos(a) * q, 0.03f, sin(a) * q, (0.22f + 0.35f * rnd(i, 3)) * in, 1, 1, t + i * 9, i, 0.05f, left); }
        for (int k = 0; k < 4; k++) {                                                          // glints that slide over it
            float a0 = k * 1.6f + t * 0.035f * (k % 2 == 0 ? 1 : -1), q = R * (0.25f + 0.17f * k);
            for (int i = 0; i <= 10; i++) { float a = a0 + i * 0.13f; m.point(cos(a) * q, 0.09f, sin(a) * q, 0.09f * (float) Math.sin(PI * i / 10f), alpha(k % 2 == 0 ? VIO : ORG, 0.85f * left * in)); }
            m.ribbon(RIBBON, false, 0, 0.5f);
        }
        for (int i = 0, n = m.some(7, 4); i < n; i++) { float f = frac(t * 0.07f + rnd(i, 5)); if (t < dur * 0.45f) blob(m, (rnd(i, 6) - 0.5f) * R * 1.3f, 1.5f * (1 - f * f), (rnd(i, 7) - 0.5f) * R * 1.3f, 0, -1, 0, 0.09f * in * (1 - smooth((t - dur * 0.3f) / 6)), 1.5f, t, i, 6, 1); }
    }

    /** Oil Slide, what stays: a long skid puddle with the two grooves of the skates in it. */
    private void skid(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 12) / 12), in = ease(t / 6);
        pool(m, 0, 0.02f, 0, r * 0.8f * in, 1.35f, 0.72f, t, 9, 0.11f, left);
        for (int side = -1; side <= 1; side += 2) {
            for (int i = 0; i < 12; i++) { float f = i / 11f; X[i] = mix(-1.35f, 1.35f, f) * r * in; Y[i] = 0.07f; Z[i] = side * 0.3f + 0.08f * sin(f * 6); W[i] = 0.035f + 0.07f * sin(PI * f); }
            rope(m, 12, 5, left); gloss(m, 12, 0.01f, 0.03f, side > 0 ? VIO : ORG, left);
            for (int k = 0; k < 3; k++) {
                float x = (k - 1) * 0.75f * r, tall = (0.55f + 0.2f * sin(k * 2 + t * 0.12f + side)) * in * left; int c = 7; if (tall < 0.1f) continue;
                for (int i = 0; i < c; i++) { float f = i / (c - 1f); X[i] = x + 0.45f * f - 0.6f * f * f * f; Y[i] = 0.05f + tall * (1.6f * f - 0.8f * f * f); Z[i] = side * (0.55f * r + 0.35f * f); W[i] = 0.2f * (1 - f) * (1 - f) + 0.045f + (i == c - 2 ? 0.045f : 0); }
                rope(m, c, 5, left); gloss(m, c, -0.03f, 0.025f, side > 0 ? VIO : ORG, left);
            }
        }
        for (int i = 0; i < 3; i++) bubble(m, (i - 1) * r * 0.55f, 0.05f, 0.3f * sin(i * 2.6f), 0.16f, frac(t * 0.035f + i * 0.33f), i, t, left * in);
    }

    /** Viscous Coat: three heavy belts of oil slung round you that turn and drip, over a puddle; out at three blocks drops hang that drag shots to a crawl. */
    private void coat(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 12) / 12), in = ease(t / 10);
        pool(m, 0, 0.02f, 0, 1.25f * in, 1, 1, t, 2, 0.12f, left);
        for (int k = 0; k < 3; k++) {
            float y = k == 0 ? 0.25f : k == 1 ? 0.62f : 0.98f, q = (k == 0 ? 1.05f : k == 1 ? 0.92f : 0.8f) * (1.5f - 0.5f * in), a0 = t * (k == 1 ? -0.11f : 0.085f) + k * 2.3f, tilt = 0.16f * sin(t * 0.04f + k * 2); int c = 28;
            for (int i = 0; i < c; i++) { float f = i / (c - 1f), a = a0 + f * 5.0f, q2 = q + 0.04f * sin(a * 6 + t * 0.2f); X[i] = cos(a) * q2; Z[i] = sin(a) * q2; Y[i] = y * in + tilt * sin(a - a0 * 0.5f) - 0.05f * (0.5f + 0.5f * sin(a * 5));
                W[i] = (0.025f + 0.10f * (float) Math.sqrt(Math.max(0, sin(PI * f))) * (1 + 0.25f * sin(a * 7 + k))) * (0.4f + 0.6f * left) * in; }
            rope(m, c, 7, left); gloss(m, c, -0.015f, 0.022f, k == 1 ? ORG : VIO, left);
            blob(m, X[c - 1], Y[c - 1], Z[c - 1], -sin(a0 + 5), 0, cos(a0 + 5), 0.14f * in, 0.6f, t, k, 8, left);
            for (int i = 0; i < 3; i++) { float f = frac(t * 0.045f + i * 0.33f + k * 0.2f), a = a0 + 1 + i * 1.4f; blob(m, cos(a) * q, Math.max(0.05f, y - f * f * 1.2f), sin(a) * q, 0, -1, 0, 0.065f * (1 - 0.5f * f) * in, 1.2f, t, i, 6, left); }
        }
        for (int i = 0, n = m.some(10, 6); i < n; i++) {                                       // the drag round you
            float a = i * TAU / n + t * 0.022f, q = r * 1.25f * in, y = 0.9f + 0.45f * sin(i * 2.7f + t * 0.05f);
            for (int j = 0; j < 6; j++) { float f = j / 5f, b = a - 0.42f * (1 - f); X[j] = cos(b) * q; Z[j] = sin(b) * q; Y[j] = y; W[j] = 0.01f + 0.07f * f * f; }
            rope(m, 6, 5, left); blob(m, X[5], y, Z[5], -sin(a), 0, cos(a), 0.11f, 0.3f, t, i, 7, left);
        }
    }

    /** Tar Pit: a broad black pit turning slowly inward, arms of tar dragged to its middle, hands of it rising to pull down, bones going under. */
    private void pit(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 14) / 14), in = ease(t / 12), R = r * in;
        pool(m, 0, 0.02f, 0, R, 1, 1, t * 2, 7, 0.3f, left);
        for (int k = 0; k < 6; k++) {                                                          // the drag to the middle
            int c = 16; float a0 = k * TAU / 6 - t * 0.035f;
            for (int i = 0; i < c; i++) { float f = i / (c - 1f), q = R * (0.94f - 0.84f * f), a = a0 - f * 3.0f; X[i] = cos(a) * q; Z[i] = sin(a) * q; Y[i] = 0.05f - 0.04f * f; W[i] = 0.04f + 0.17f * (float) Math.sin(PI * clamp(f * 0.9f + 0.05f)) * (0.8f + 0.2f * sin(f * 16 - t * 0.35f)); }
            rope(m, c, 5, left); gloss(m, c, -0.02f, 0.035f, k % 2 == 0 ? VIO : ORG, left * 0.9f);
        }
        for (int i = 0, n = m.some(7, 5); i < n; i++) {                                        // tar that reaches up and hooks inward
            float a = i * TAU / n + 0.35f, q = R * (0.62f + 0.2f * (i % 2)), beat = 0.5f + 0.5f * sin(t * 0.085f + i * 2.4f), h = (1.1f + 1.1f * beat) * in * left; int c = 10;
            for (int j = 0; j < c; j++) { float f = j / (c - 1f), inward = 1.5f * f * f * f * (0.5f + beat), y = h * (1.75f * f - 0.95f * f * f); X[j] = cos(a) * (q - inward) - sin(a) * 0.2f * sin(f * 5 + t * 0.12f + i) * f; Z[j] = sin(a) * (q - inward) + cos(a) * 0.2f * sin(f * 5 + t * 0.12f + i) * f; Y[j] = 0.02f + y; W[j] = 0.36f * (1 - f) * (1 - f) + 0.075f + (j == c - 2 ? 0.08f : 0) - (j == c - 1 ? 0.05f : 0); }
            rope(m, c, 6, left); gloss(m, c, -0.05f, 0.028f, i % 2 == 0 ? VIO : ORG, left);
        }
        for (int i = 0; i < 4; i++) {
            float f = frac(t * 0.006f + i * 0.25f), a = i * 1.9f - t * 0.035f - f * 2, q = R * (0.75f - 0.6f * f), y = 0.2f - 0.38f * f;
            thing(m, i % 2 == 0 ? SKULL : BONE, cos(a) * q, y, sin(a) * q, 0.07f * in * left * (1 - smooth((f - 0.85f) * 7)), a + i, 0.35f * sin(t * 0.1f + i) + 0.3f);
        }
        for (int i = 0, n = m.some(6, 4); i < n; i++) { float a = rnd(i, 1) * TAU, q = R * (0.15f + 0.75f * rnd(i, 2)); bubble(m, cos(a) * q, 0.05f, sin(a) * q, 0.2f + 0.18f * rnd(i, 3), frac(t * 0.028f + rnd(i, 4)), i, t, left * in); }
        blob(m, 0, -0.1f, 0, 0, 1, 0, 0.6f * in * left * (1 + 0.12f * sin(t * 0.2f)), 0, t, 5, 12, 1);
    }

    /** Curse Candle Ritual Disk: a disk of oil shaped into a map, hills and curse lines on it, and six black candles that burn high where the curse is. */
    private void ritual(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 14) / 14), in = ease(t / 14), R = r * in;
        pool(m, 0, 0.03f, 0, R * 0.97f, 1, 1, t * 0.4f, 0, 0.17f, left);
        for (int k = 0; k < 4; k++) {                                                          // the lines of the map
            float q = R * (0.2f + 0.19f * k); for (int i = 0; i <= 40; i++) { float a = TAU * i / 40, w = q + R * 0.035f * sin(a * 5 + k * 2) + R * 0.025f * sin(a * 9 + k); m.point(cos(a) * w, 0.09f, sin(a) * w, k == 3 ? 0.07f : 0.035f, alpha(k % 2 == 0 ? VIO : MAG, left * (0.65f + 0.35f * sin(t * 0.12f - k)))); }
            m.ribbon(RIBBON, false, 0, 0.5f);
        }
        float draw = clamp((t - 6) / 24);
        for (int tri = 0; tri < 2; tri++) for (int e = 0; e < 3; e++) {                       // the star of the ritual between the candles
            float a = (tri + e * 2) * PI / 3, b = (tri + (e + 1) * 2) * PI / 3, k = clamp(draw * 6 - tri * 3 - e); if (k <= 0) continue;
            for (int o = 0; o < 2; o++) { for (int i = 0; i <= 6; i++) { float f = k * i / 6f; m.point(mix(cos(a), cos(b), f) * R * 0.7f, 0.11f + o * 0.01f, mix(sin(a), sin(b), f) * R * 0.7f, o == 0 ? 0.11f : 0.035f, alpha(o == 0 ? MAG : WHITE, left * (o == 0 ? 0.9f : 0.8f))); } m.ribbon(RIBBON, false, 0, 0.5f); }
        }
        for (int i = 0, n = m.some(34, 16); i < n; i++) {                                      // hills of oil: the land in small
            float a = rnd(i, 1) * TAU, q = R * (float) Math.sqrt(rnd(i, 2)) * 0.62f; if (q < 1.0f) q += 1.0f; float h = (0.06f + 0.2f * rnd(i, 3)) * smooth((t - 6 - i * 0.4f) / 10) * left, s = 0.1f + 0.14f * rnd(i, 4), x = cos(a) * q, z = sin(a) * q;
            box(m, x, 0.06f + h, z, s, 0, 0, 0, h, 0, 0, 0, s, BLACK | 0xFF000000, i % 3 == 0 ? 0xFF9A55E0 : i % 3 == 1 ? 0xFF4A2A66 : 0xFF7A4422, left);
        }
        for (int i = 0; i < 6; i++) {
            float a = i * PI / 3, x = cos(a) * r * 0.7f, z = sin(a) * r * 0.7f, up = ease((t - 4 - i * 3) / 10), s = 0.085f * up * left, flare = 0.75f + 0.25f * sin(t * 0.13f + i * 1.9f) + 0.7f * clamp(sin(t * 0.045f + i * 2.6f) * 3 - 2);
            s *= 0.25f + 0.75f * smooth((len(x - m.eye(0), 1.2f - m.eye(1), z - m.eye(2)) - 1.2f) / 2f);
            thing(m, CANDLE, x, 0.05f - 1.6f * (1 - up), z, s, -a, 0);
            candle(m, x, 0.05f + 21.6f * s, z, 0.9f * flare * smooth((t - 14 - i * 3) / 5) * left * clamp(s * 14), t, i);
            m.sign(SOFT, true, x, 0.12f, z, 0, 1, 0, 1.1f, 0, alpha(MAG, 0.5f * up * left));
        }
        for (int i = 0, n = m.some(10, 5); i < n; i++) { float f = frac(t * 0.018f + rnd(i, 5)), a = rnd(i, 6) * TAU + f * 2, q = R * (0.3f + 0.65f * rnd(i, 7)); m.streak(FLAME, false, cos(a) * q, 0.1f + f * 1.9f, sin(a) * q, 0.15f * sin(f * 9), 0.7f, 0.15f * cos(f * 7), 0.14f, alpha(0xFF2A0A3A, 0), alpha(0xFF8A2AB0, (float) Math.sin(PI * f) * left)); }
    }

    /** Black Oil Eruption: a well of oil bursts from torn ground, and two seconds on the whole geyser catches and burns. */
    private void eruption(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 12) / 12), lit = t - 40, in = ease(t / 6);
        pool(m, 0, 0.02f, 0, r * (0.35f + 0.65f * ease(t / 14)) * (0.6f + 0.4f * left), 1, 1, t * 1.5f, 4, 0.28f, left);
        float up = ease((t - 1) / 9) * (1 - 0.4f * smooth((t - 24) / 16)) * (lit > 0 ? (1 - smooth((lit - 6) / 20)) : 1), H = 9f * up;
        if (H > 0.3f) for (int k = 0; k < 6; k++) {                                            // the well: a bundle of fat jets
            int c = 10; float a = k * TAU / 6 + t * 0.06f, spread = k % 2 == 0 ? 2.6f : 1.3f, hk = H * (k % 2 == 0 ? 0.68f : 1.0f);
            for (int i = 0; i < c; i++) { float f = i / (c - 1f), q = 0.55f + spread * f * f * f, b = a + f * 1.6f; X[i] = cos(b) * q; Z[i] = sin(b) * q; Y[i] = hk * (1.3f * f - 0.3f * f * f * f) * (k % 2 == 0 && f > 0.8f ? 1 - (f - 0.8f) * 1.2f : 1); W[i] = (0.7f * (1 - f) * (1 - f) + 0.3f + 0.26f * smooth((f - 0.75f) * 4) + 0.09f * sin(f * 17 - t * 0.9f + k)) * smooth(up * 3) * (i == c - 1 ? 0.3f : 1); }
            rope(m, c, 6, left); gloss(m, c, -0.1f, 0.07f, k % 2 == 0 ? VIO : ORG, left);
            blob(m, X[c - 1], Y[c - 1], Z[c - 1], 0, 1, 0, 0.5f * smooth(up * 3), 0.2f, t, k, 9, left);
        }
        blob(m, 0, H * 0.96f, 0, 0, 1, 0, 1.35f * smooth(up * 2) * (lit > 0 ? 0 : 1), 0.3f, t, 8, 14, 1);
        crown(m, 0, 0.05f, 0, 0, 1, 0, r * 0.95f, 1.6f, t / 22, 9, 3, 1);
        drops(m, 0, 6.2f, 0, r * 1.05f, 3.2f, clamp((t - 5) / 34), 20, 2, 0.3f, 0.05f, t, 1);
        for (int i = 0; i < 12; i++) {                                                         // the ground it tore out
            float a = i * TAU / 12 + 0.2f, e = clamp((t - 1) / 34), v = 0.6f + 0.5f * rnd(i, 3), q = 1.0f + r * 0.8f * v * e, y = 13 * v * e - 12.5f * e * e, rest = e >= 1 || y < 0.25f && e > 0.3f ? 1 : 0;
            thing(m, i % 3 == 0 ? ROCK : DIRT, cos(a) * q, rest > 0 ? 0.2f : Math.max(0.25f, y), sin(a) * q, (0.055f + 0.03f * rnd(i, 4)) * smooth(t / 4) * left, a + (rest > 0 ? 0 : t * 0.2f + i), rest > 0 ? 0.2f : t * 0.17f + i);
        }
        if (lit <= -7) return;
        if (lit <= 0) { float k = (lit + 7) / 7; sparks(m, 0, 0.5f + k * H, 0, 2.2f, frac(k * 2), 26, 6, GOLD, FIRE); m.light(0, 0.4f + k * H, 0, 1.6f, ORG, 0.9f); return; }
        float fire = 1 - smooth((lit - 44) / 16), flash = clamp(1 - lit / 7);
        m.light(0, 3, 0, 6f, ORG, flash); m.wave(0, 0.3f, 0, 0, 1, 0, r + 1.2f, clamp(lit / 14), GOLD);
        float rise = ease(lit / 8), die = 1 - smooth((lit - 22) / 24);
        for (int i = 0, n = m.some(12, 9); i < n; i++) {                                       // the column of fire that climbs the oil
            float f = (i + 0.5f) / n, a = i * 2.4f + lit * 0.1f, q = 0.4f + 1.3f * f * f + 0.3f * rnd(i, 5), y = 0.6f + 8.2f * f * rise + 1.2f * clamp(lit / 40) * f, x = cos(a) * q * rise, z = sin(a) * q * rise, half = (1.15f + 0.8f * f) * rise * die;
            fireball(m, x, y, z, half, 0.98f - 0.3f * f - 0.45f * clamp((lit - 12) / 34), t, i);
        }
        for (int i = 0, n = m.some(7, 5); i < n; i++) { float f = frac(t * 0.028f + i / (float) n), a = i * 2.4f; FlowSoft.puff(m, cos(a) * (0.8f + 2.0f * f), 8f + 3.0f * f, sin(a) * (0.8f + 2.0f * f), (1.2f + 1.6f * f) * clamp((lit - 6) / 8), 0xFF0C070E, 0xFF3A2440, 0.95f * (1 - f * f) * fire, i + 20, t); }
        for (int i = 0, n = m.some(22, 14); i < n; i++) {                                      // the ground burns
            float a = i * 2.39996f, q = r * (float) Math.sqrt((i + 0.6f) / n) * 0.98f, grow = smooth((lit - q * 1.1f) / 5) * fire;
            tongueAt(m, cos(a) * q, 0.05f, sin(a) * q, (0.9f + 0.9f * rnd(i, 8)) * grow, 0.34f, t, i);
        }
        for (int i = 0; i < 24; i++) { float a = i * TAU / 24, q = r * 0.97f; if (i % 2 == 0) tongueAt(m, cos(a) * q, 0.05f, sin(a) * q, 1.7f * smooth((lit - 4) / 6) * fire, 0.5f, t, i + 40); }
        sparks(m, 0, 2, 0, r, clamp(lit / 30), 40, 9, GOLD, FIRE);
    }

    /** Black Oil Sea: a wall of oil rolls out from where you stand and leaves a wide black lake, slow swells running over it and spouts at its shore. */
    private void sea(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 24) / 24), go = ease(t / 24), R = r * go;
        pool(m, 0, 0.02f, 0, R, 1, 1, t, 1, 0.3f, left);
        for (int k = 0; k < 3; k++) {                                                          // the swells
            float f = frac(t * 0.011f + k / 3f), q = 1.2f + (R - 1.5f) * f, h = 0.55f * sin(PI * f) * left * go; if (h < 0.04f || q < 1) continue; int n = m.some(28, 16), sides = 4;
            for (int i = 0; i <= n; i++) { float a = TAU * (i % n) / n, w = q + 0.35f * sin(a * 4 + k * 2 + t * 0.05f), th = h * (0.7f + 0.3f * sin(a * 7 + k + t * 0.09f));
                for (int j = 0; j <= sides; j++) { float b = PI * j / sides, o = w + cos(b) * th * 1.7f, x = cos(a) * o, z = sin(a) * o, y = 0.02f + sin(b) * th; m.node(x, y, z, 0.4f, 0.4f, oil(m, x, y, z, cos(a) * cos(b) * 0.7f, sin(b), sin(a) * cos(b) * 0.7f, left)); } }
            m.net(MOON, false, sides + 1);
            for (int i = 0; i <= 32; i++) { float a = TAU * i / 32, w = q + 0.35f * sin(a * 4 + k * 2 + t * 0.05f); m.point(cos(a) * w, 0.06f + h * (0.7f + 0.3f * sin(a * 7 + k + t * 0.09f)), sin(a) * w, 0.07f, alpha(k == 1 ? ORG : VIO, left * sin(PI * f) * (0.55f + 0.45f * sin(a * 3 - t * 0.07f)))); }
            m.ribbon(RIBBON, false, 0, 0.5f);
        }
        if (t < 34) crown(m, 0, 0.02f, 0, 0, 1, 0, r * 1.02f, 2.0f, t / 34, 11, 2, 1);
        for (int i = 0, n = m.some(8, 5); i < n; i++) {                                        // spouts round the shore
            float a = i * TAU / n + 0.3f, q = R * (0.86f + 0.08f * sin(i * 5.0f)), beat = 0.5f + 0.5f * sin(t * 0.07f + i * 2.3f), h = (0.7f + 1.9f * beat) * go * left; int c = 8; if (h < 0.15f) continue;
            for (int j = 0; j < c; j++) { float f = j / (c - 1f), b = a + 0.035f * sin(f * 6 + t * 0.15f + i); X[j] = cos(b) * q; Z[j] = sin(b) * q; Y[j] = 0.02f + h * f; W[j] = 0.45f * (1 - f) * (1 - f) + 0.11f + 0.12f * smooth((f - 0.7f) * 4) - (j == c - 1 ? 0.14f : 0); }
            rope(m, c, 5, left); gloss(m, c, -0.05f, 0.035f, i % 2 == 0 ? VIO : ORG, left); blob(m, cos(a) * q, h + 0.05f, sin(a) * q, 0, 1, 0, 0.3f * clamp(h), 0, t, i, 7, left); blob(m, cos(a) * q + 0.35f * cos(t * 0.3f + i), h + 0.35f, sin(a) * q + 0.35f * sin(t * 0.3f + i), 0, -1, 0, 0.12f, 1, t, i, 5, left);
        }
        for (int i = 0, n = m.some(6, 4); i < n; i++) { float a = rnd(i, 3) * TAU + t * 0.004f, q = R * (0.3f + 0.45f * rnd(i, 4)); thing(m, i % 3 == 0 ? BONE : i % 3 == 1 ? SKULL : DIRT, cos(a) * q, 0.14f + 0.07f * sin(t * 0.08f + i), sin(a) * q, 0.06f * go * left, a * 3, 0.3f * sin(t * 0.06f + i * 2)); }
        for (int i = 0, n = m.some(5, 4); i < n; i++) { float a = rnd(i, 5) * TAU, q = R * (float) Math.sqrt(rnd(i, 6)) * 0.92f; if (q > 1.2f) bubble(m, cos(a) * q, 0.05f, sin(a) * q, 0.18f + 0.22f * rnd(i, 7), frac(t * 0.025f + rnd(i, 8)), i, t, left * go); }
    }

    /** Tar Chains: chains of tar come up out of a puddle, wind round the one held and pull tight. */
    private void chains(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 8) / 8), in = ease(t / 8), R = Math.max(1.4f, r), jerk = (float) Math.exp(-Math.max(0, t - 9) * 0.25f) * clamp(t - 8);
        pool(m, 0, 0.02f, 0, R * 1.15f * in, 1, 1, t, 6, 0.17f, left);
        for (int k = 0; k < 4; k++) {
            float a = k * PI / 2 + PI / 4, wrap = 0.4f + 0.42f * k, tight = 0.62f - 0.18f * ease((t - 6) / 8) + 0.06f * jerk * sin(t * 2.2f + k);
            for (int i = 0; i < 30; i++) {
                float f = i / 29f, x, y, z;
                if (f < 0.45f) { float g = f / 0.45f; float q = mix(R * 1.7f, tight, g); x = cos(a) * q; z = sin(a) * q; y = 0.05f + wrap * smooth(g) + 1.25f * sin(PI * g) * (1 - 0.45f * ease((t - 8) / 8)); }
                else { float g = (f - 0.45f) / 0.55f, b = a + g * 4.4f * (k % 2 == 0 ? 1 : -1); x = cos(b) * tight; z = sin(b) * tight; y = 0.05f + wrap + 0.3f * g * (k % 2 == 0 ? 1 : -1); }
                X[i] = x; Y[i] = y * in; Z[i] = z;
            }
            int shown = Math.max(2, (int) (30 * clamp((t - k) / 10)));
            chain(m, shown, 2.9f, 15, 0xFF140A20, 0xFF5A3A80, 0xFFD0A0FF, t * 0.04f + k * 0.25f, 0.12f + 0.5f * jerk, left);
            crown(m, cos(a) * R * 1.7f, 0.05f, sin(a) * R * 1.7f, 0, 1, 0, 0.65f, 0.6f, (t - k) / 14, 6, k, left);
        }
        for (int i = 0, n = m.some(8, 4); i < n; i++) { float f = frac(t * 0.05f + rnd(i, 1)), a = rnd(i, 2) * TAU; blob(m, cos(a) * 0.65f, Math.max(0.05f, (0.6f + 0.9f * rnd(i, 3)) - f * f * 1.4f), sin(a) * 0.65f, 0, -1, 0, 0.07f * in, 1.2f, t, i, 6, left); }
        m.wave(0, 0.9f, 0, 0, 1, 0, 2.0f, clamp((t - 9) / 10), VIO);
    }

    /** Oil Geyser: cracks race out and a great dome of oil boils up, then it blows: a thick gusher that splits into a fountain and rains back over the whole trap. */
    private void geyser(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 9) / 9), seep = ease(t / 10), e = t - 16, after = 1 - smooth((e - 16) / 11);
        pool(m, 0, 0.02f, 0, mix(1.8f * seep, r * 0.55f, ease(e / 8)), 1, 1, t * 2, 8, 0.24f, left);
        for (int k = 0; k < 7; k++) {                                                          // the ground splitting: jagged flat cracks, no legs
            int c = 7; float a = k * TAU / 7 + 0.5f * rnd(k, 31);
            for (int i = 0; i < c; i++) { float f = i / (c - 1f), q = 0.5f + (r - 0.6f) * (0.7f + 0.3f * rnd(k, 32)) * f * seep, b = a + 0.75f * (rnd(i, k) - 0.5f) * f; X[i] = cos(b) * q; Z[i] = sin(b) * q; Y[i] = 0.03f; W[i] = 0.12f * (1 - f) + 0.03f; }
            rope(m, c, 3, left); gloss(m, c, 0, 0.07f, k % 2 == 0 ? VIO : ORG, left * (0.6f + 0.4f * sin(t * 0.6f - k)));
        }
        for (int i = 0; i <= 40; i++) { float a = TAU * i / 40; m.point(cos(a) * r * seep, 0.1f, sin(a) * r * seep, 0.14f, alpha(i % 4 < 2 ? VIO : ORG, 0.9f * (1 - smooth(e / 6)))); }
        m.ribbon(RIBBON, false, 0, 0.5f);
        if (e <= 0) {                                                                          // the dome swells and spits
            float g = smooth(t / 16), R = 1.7f * g;
            for (int k = 0; k < 7; k++) {                                                      // many boils of different size that heave in turn, not one ball
                float a = k * TAU / 6, q = k == 6 ? 0 : (1.2f + 0.5f * rnd(k, 33)) * g, beat = 0.75f + 0.25f * sin(t * 1.5f + k * 2.1f);
                blob(m, cos(a) * q, 0.05f, sin(a) * q, 0, 1, 0, (k == 6 ? R : (0.55f + 0.5f * rnd(k, 34)) * g) * beat, 0.35f, t * 2, 3 + k, k == 6 ? 14 : 9, 1);
            }
            crown(m, 0, 0.05f, 0, 0, 1, 0, 2.6f, 1.6f * g, frac(t / 8), 9, 3, 1);
            drops(m, 0, 1.2f, 0, 2.6f, 2.2f, frac(t / 9), 12, 4, 0.2f, 0.05f, t, 1);
            return;
        }
        float H = 7.5f * ease(e / 5) * (1 - 0.65f * smooth((e - 14) / 13)); int c = 18;
        for (int i = 0; i < c; i++) { float f = i / (c - 1f); X[i] = 0.1f * sin(f * 9 - t * 0.9f) * f; Z[i] = 0.1f * cos(f * 8 - t * 0.8f) * f; Y[i] = H * f; W[i] = (1.3f * (1 - f) * (1 - f) * (1 - f) + 1.0f + 0.22f * sin(f * 19 - t * 1.7f)) * after; }
        rope(m, c, 10, left);
        for (int k = 0; k < 5; k++) {                                                          // the sheen racing straight up it
            float a = k * TAU / 5;
            for (int i = 0; i < c; i++) { float f = i / (c - 1f), pulse = frac(f * 1.7f - t * 0.11f + k * 0.37f); m.point(X[i] + cos(a) * W[i] * 1.08f, Y[i], Z[i] + sin(a) * W[i] * 1.08f, 0.13f * sin(PI * pulse) * sin(PI * f), alpha(k % 2 == 0 ? ORG : VIO, left * after)); }
            m.ribbon(RIBBON, false, 0, 0.5f);
        }
        blob(m, 0, H, 0, 0, 1, 0, 1.45f * after, 0, t * 2, 2, 14, 1);
        float out = ease(e / 9);
        for (int k = 0, n = 8; k < n; k++) {                                                   // the fountain: the head tears into thick tongues, each throwing fat drops on down
            float a = k * TAU / n + 0.35f, reach = r * (0.8f + 0.18f * (k % 2)), lift = 1.8f + 1.2f * (k % 2), down = smooth((e - 17) / 10), c0 = cos(a), s0 = sin(a); int d = 6;
            for (int i = 0; i < d; i++) { float f = mix(0.6f * down, 0.78f * out, i / (d - 1f)), q = 0.4f + reach * f; X[i] = c0 * q; Z[i] = s0 * q; Y[i] = H * (1 - f * f * f) + lift * 4 * f * (1 - f);
                W[i] = (0.8f * (1 - f) * (1 - f) + 0.2f + (i == d - 2 ? 0.16f : 0) - (i == d - 1 ? 0.14f : 0)) * (1 - 0.7f * down); }
            rope(m, d, 5, left); gloss(m, d, 0.02f, 0.07f, k % 2 == 0 ? VIO : ORG, left);
            for (int j = 0; j < 2; j++) { float f = out * (0.88f + 0.14f * j) + 0.06f * sin(t * 0.7f + k * 2 + j), q = 0.4f + reach * f;
                blob(m, c0 * q, Math.max(0.2f, H * (1 - f * f * f) + lift * 4 * f * (1 - f)), s0 * q, c0, 1.0f - 3.2f * f, s0, (0.42f - 0.1f * j) * (1 - 0.7f * down) * smooth(out * 2), 1.1f, t, k + j, 5, left); }
            if (out > 0.9f && k % 2 == 1) m.wave(c0 * (0.4f + reach), 0.15f, s0 * (0.4f + reach), 0, 1, 0, 1.2f, frac((e - 7 - k % 3) / 9), VIO);
        }
        crown(m, 0, 0.05f, 0, 0, 1, 0, 3.4f, 1.7f, e / 17, 9, 4, 1);
        m.wave(0, 0.2f, 0, 0, 1, 0, r, clamp(e / 12), VIO);
        drops(m, 0, H * 0.75f + 0.8f, 0, r, 2.4f, clamp(e / 27), 6, 3, 0.34f, 0.05f, t, 1);
    }

    // ------------------------------------------------------------------ on a body
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        switch (spell) {
            case 0 -> punch(m, t, dur, p); case 1 -> splat(m, t, dur, p); case 2 -> gashes(m, t, dur, p); case 4 -> ignite(m, t, dur, p);
            case 6 -> arms(m, t, dur, p); case 7 -> slap(m, t, dur, p); case 11 -> wellUp(m, t, dur, p);
            default -> { return false; }
        }
        return true;
    }

    /** Black Oil Strike hits: the fist drives through and the oil bursts in a flat star round it, thrown forward. */
    private void punch(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), left = 1 - smooth((e - 0.65f) / 0.35f), g = ease(e * 3.2f);
        m.light(0, 0, 0, 2.0f * p, VIO, clamp(1 - e * 4));
        thing(m, FIST, 0.1f + 0.9f * g, 0, 0, 0.082f * p * (1 - smooth((e - 0.2f) / 0.35f)), PI / 2, 0);
        for (int k = 0, n = 9; k < n; k++) {                                                   // the star
            float a = k * TAU / n + 0.2f, l = p * (1.5f + 0.7f * rnd(k, 1)) * g, sag = 1.0f * smooth((e - 0.3f) / 0.7f); int c = 9;
            for (int i = 0; i < c; i++) { float f = i / (c - 1f), q = 0.3f * p + l * f; X[i] = 0.7f * p * f * f * g; Y[i] = cos(a) * q - sag * f * f; Z[i] = sin(a) * q; W[i] = p * (0.36f * (1 - f) + 0.06f + (i == c - 2 ? 0.12f : 0)) * (i == c - 1 ? 0.4f : 1) * (1 - 0.8f * smooth((e - 0.6f) / 0.4f)); }
            rope(m, c, 6, left); gloss(m, c, -0.03f, 0.04f * p, k % 2 == 0 ? VIO : ORG, left);
        }
        crown(m, 0, 0, 0, -1, 0.1f, 0, 1.5f * p, 0.9f * p, e * 1.6f, 9, 5, 1);
        m.wave(0, 0, 0, 1, 0, 0, 2.4f * p, e * 1.8f, ORG);
        drops(m, 0, 0, 0, 2.8f * p, 1.2f * p, e, 22, 1, 0.14f * p, -0.95f, t, 1);
    }

    /** Sticky Tar hits: a splat that throws out a sticky web, strands stretched from the middle down to the ground and ringed across. */
    private void splat(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), left = 1 - smooth((e - 0.7f) / 0.3f), g = ease(e * 2.8f);
        m.light(0, 0, 0, 1.5f * p, VIO, clamp(1 - e * 5));
        blob(m, 0, 0, 0, 0, 1, 0, 0.7f * p * (1 - 0.45f * g), 0, t * 2, 3, 14, left);
        for (int k = 0; k < 8; k++) {
            float a = k * TAU / 8 + 0.25f, q = p * (1.5f + 0.35f * (k % 2)) * g, high = k % 2 == 0 ? -0.95f : -0.95f + 1.5f * p; int c = 10;
            for (int i = 0; i < c; i++) { float f = i / (c - 1f); X[i] = cos(a) * q * f; Z[i] = sin(a) * q * f; Y[i] = high * f * g - 0.35f * sin(PI * f) * smooth(e * 2); W[i] = p * (0.22f * (1 - f) * (1 - f) + 0.075f + 0.11f * (float) Math.pow(f, 6)); }
            rope(m, c, 6, left); gloss(m, c, -0.02f, 0.03f, k % 2 == 0 ? VIO : ORG, left);
            blob(m, X[c - 1], Y[c - 1], Z[c - 1], 0, 1, 0, 0.19f * p * g, 0, t, k, 8, left);
        }
        for (int ring = 0; ring < 2; ring++) {                                                  // the threads across
            float f = ring == 0 ? 0.45f : 0.75f; int c = 33;
            for (int i = 0; i < c; i++) { float a = i * TAU / 32 + 0.25f, between = sin(i * PI / 4), k = i / 4 % 2, q = p * 1.67f * g * f * (1 - 0.16f * between * between), high = (-0.95f + 0.75f * p) * f * g - 0.2f * between * between; X[i] = cos(a) * q; Z[i] = sin(a) * q; Y[i] = high - 0.3f * sin(PI * f) * smooth(e * 2); W[i] = 0.065f * p; }
            rope(m, c, 4, left); if (ring == 1) gloss(m, c, 0, 0.022f * p, VIO, left);
        }
        drops(m, 0, 0, 0, 2.4f * p, 1.0f * p, e, 18, 4, 0.13f * p, -0.95f, t, 1);
    }

    /** Curse-Filled Nails hit: five long gashes torn across the body, and above it what the nails read: health, magicule, warmth. */
    private void gashes(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), left = 1 - smooth((e - 0.82f) / 0.18f), heal = 1 - 0.55f * smooth((t - 8) / 14);
        m.light(0, 0, 0, 1.8f * p, MAG, clamp(1 - t / 6));
        for (int k = 0; k < 5; k++) {
            float g = ease((t - k * 0.5f) / 4), off = (k - 2) * 0.36f * p; if (g <= 0) continue;
            for (int pass = 0; pass < 3; pass++) {
                for (int i = 0; i <= 12; i++) { float f = g * i / 12f, bend = sin(PI * f); m.point(-0.55f - 0.3f * bend - 0.02f * pass, p * (1.25f - 2.3f * f) + off * 0.55f + 0.2f * bend, p * (-1.15f + 2.3f * f) + off * 0.75f, p * (pass == 0 ? 0.26f : pass == 1 ? 0.15f : 0.045f) * (float) Math.sin(PI * clamp(i / 12f * 0.94f + 0.03f)) * heal, alpha(pass == 0 ? MAG : pass == 1 ? BLACK : WHITE, left * (pass == 2 ? clamp(1 - (t - 3) / 8) : 1))); }
                m.ribbon(RIBBON, false, 0, 0.5f);
            }
        }
        drops(m, 0, 0, 0, 1.9f * p, 0.9f * p, clamp(t / 18), 18, 2, 0.12f * p, -0.95f, t, 1);
        float beat = (float) Math.pow(Math.max(0, cos(t * TAU / 20)), 6);                      // the curse bites again each second
        for (int i = 0, n = m.some(7, 4); i < n; i++) { float f = frac(t * 0.05f + rnd(i, 3)), a = rnd(i, 4) * TAU; m.streak(FLAME, false, cos(a) * 0.55f * p, -0.6f + f * 1.5f, sin(a) * 0.55f * p, 0.12f * sin(f * 9), 0.5f * p, 0, 0.14f * p, alpha(0xFF2A0A3A, 0), alpha(0xFF9A2AB8, (float) Math.sin(PI * f) * left * smooth((t - 8) / 6))); }
        m.wave(0, 0, 0, -1, 0, 0, 1.6f * p, frac(t / 20), alpha(MAG, left * (t > 14 ? 1 : 0)));
        for (int i = 0; i < 3; i++) {                                                           // what they read
            float show = ease((t - 6 - i * 3) / 5) * left, z = (i - 1) * 0.95f * p, y = 1.75f * p - 0.2f * p * (i == 1 ? -1 : 0) + 0.06f * sin(t * 0.25f + i * 2);
            if (show <= 0.02f) continue;
            m.halo(0, y, z, 0.3f, 0.75f * p, alpha(i == 0 ? 0xFFFF3040 : i == 1 ? 0xFF3C9CFF : ORG, 0.6f * show));
            thing(m, i == 0 ? HEART : i == 1 ? MANA : HEAT, 0, y, z, 0.05f * p * show * (1 + (i == 0 ? 0.12f * beat : 0)), -PI / 2 + 0.3f * sin(t * 0.15f + i), 0);
        }
    }

    /** Ignite Oil: the soaked target goes up in a spiked blast of orange fire and black smoke, burning oil flung to the ground round it. */
    private void ignite(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), g = ease(e * 2.8f), die = 1 - smooth((e - 0.55f) / 0.45f), R = 2.5f * p;
        m.light(0, 0.2f, 0, 2.6f * p, ORG, clamp(1 - e * 4));
        m.wave(0, -0.8f, 0, 0, 1, 0, R * 1.15f, e * 1.8f, GOLD);
        float burst = g * (1 - smooth((e - 0.3f) / 0.4f));
        for (int i = 0, n = m.some(16, 9); i < n; i++) { float q = R * (0.45f + 0.25f * rnd(i, 1)) * burst, dx = way(i, n, 0), dy = way(i, n, 1) * 0.8f + 0.15f, dz = way(i, n, 2); flare(m, dx * q * 0.3f, dy * q * 0.3f, dz * q * 0.3f, dx * q, dy * q, dz * q, 0.2f * p * burst); }
        for (int i = 0, n = m.some(14, 9); i < n; i++) { float a = i * 2.4f, q = R * 0.6f * g * (0.6f + 0.6f * rnd(i, 1)), x = way(i, n, 0) * q, y = Math.max(-0.6f, way(i, n, 1) * q * 0.75f) + 1.4f * e, z = way(i, n, 2) * q, half = R * (0.19f + 0.12f * rnd(i, 2)) * (0.45f + 0.55f * g);
            if (i % 3 == 2) FlowSoft.puff(m, x * 1.2f, y + 1.0f * e, z * 1.2f, half * 1.3f * die, 0xFF0C070E, 0xFF3A2440, 0.9f, i, t); else fireball(m, x, y, z, half * die, 0.95f - 0.6f * e, t, i); }
        FlowSoft.lump(m, 0, 0.2f * e, 0, R * 0.3f * g * (1 - smooth((e - 0.2f) / 0.35f)), 1, 0xFF120A16, 30, t);
        for (int i = 0, n = m.some(14, 8); i < n; i++) { float a = i * TAU / n, q = R * 0.98f * ease(e * 2.2f) * (0.8f + 0.25f * (i % 2)); tongueAt(m, cos(a) * q, -0.95f, sin(a) * q, (1.0f + 0.9f * rnd(i, 4)) * p * die, 0.34f * p, t, i); }
        for (int i = 0, n = m.some(10, 6); i < n; i++) { float a = i * 2.4f + 1, v = 0.6f + 0.6f * rnd(i, 5), d = R * 1.25f * v * ease(e), y = 4.2f * v * e - 5.2f * e * e; if (y < -0.9f) continue; blob(m, cos(a) * d, y, sin(a) * d, cos(a), 2 - 5 * e, sin(a), 0.16f * p * (1 - e), 1.3f, t, i, 6, 1); tongueAt(m, cos(a) * d, y, sin(a) * d, 0.7f * (1 - e), 0.17f, t, i + 9); }
        sparks(m, 0, 0, 0, R * 1.3f, e, 30, 3, GOLD, FIRE);
    }

    /** Oil-Soaked Arms: oil winds up your body and sets on your arms as two heavy black gauntlets that drip. */
    private void arms(MagicMesh m, float t, float dur, float p) {
        float left = 1 - smooth((t - dur + 10) / 10), set = ease((t - 8) / 8), up = ease(t / 12);
        pool(m, 0, -0.98f, 0, 1.15f * ease(t / 8), 1, 1, t, 3, 0.11f, left);
        for (int side = -1; side <= 1; side += 2) {
            int c = 22; float head = up, tail = smooth((t - 7) / 12);
            if (tail < 0.98f) { for (int i = 0; i < c; i++) { float f = mix(tail, head, i / (c - 1f)), a = side * (f * 5.2f - 1.2f) + (side > 0 ? 0 : PI), q = 1.0f - 0.35f * f; X[i] = cos(a) * q * (1 - f * f); Z[i] = mix(sin(a) * q, side * 0.55f, f * f); Y[i] = -0.95f + 1.35f * f; W[i] = 0.04f + 0.13f * (float) Math.sin(PI * clamp(i / (c - 1f) * 0.8f + 0.18f)); } rope(m, c, 7, left); gloss(m, c, -0.02f, 0.03f, side > 0 ? VIO : ORG, left); }
            if (set <= 0) continue;
            float flex = ease((t - 12) / 8), swing = side * -(0.35f + 0.85f * flex);
            PaintFigure.rest(); PaintFigure.bend(1, -side * 1.35f * flex, 0, 0);
            ARM.draw(m, 0, 0.42f, side * 0.5f, 0.072f * (0.55f + 0.45f * set) * (1 + 0.25f * (1 - set) + 0.2f * sin(PI * clamp((t - 14) / 8))) * (0.4f + 0.6f * left), 0, swing, -99, 99, 0.1f, 0xFFFFFFFF);
            float fz = side * (1.6f + 0.15f * flex), fy = 0.2f + 0.45f * flex;
            m.sprite(SPARK, true, 0, fy + 0.35f, fz, 0.35f * set * left * (float) Math.pow(Math.max(0, sin(t * 0.4f + side)), 4), t * 0.1f, VIO);
            for (int i = 0; i < 4; i++) { float f = frac(t * 0.07f + i * 0.25f); blob(m, (i - 1.5f) * 0.09f, Math.max(-0.95f, fy - 0.25f - f * f * 1.4f), fz - side * 0.12f * i, 0, -1, 0, 0.065f * (1 - 0.4f * f) * set * left, 1.4f, t, i, 6, 1); }
        }
        crown(m, 0, -0.95f, 0, 0, 1, 0, 1.5f, 0.6f, (t - 10) / 12, 10, 2, 1);
        m.wave(0, 0.2f, 0, 0, 1, 0, 2.0f, clamp((t - 14) / 10), VIO);
    }

    /** Viscous Coat going on: a curtain of oil leaps up from the ground all round and slaps onto you. */
    private void slap(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), up = ease(e * 2.4f), shut = smooth((e - 0.35f) / 0.5f), left = 1 - smooth((e - 0.75f) / 0.25f);
        int n = m.some(32, 16), rows = 5;
        for (int i = 0; i <= rows; i++) for (int k = 0; k <= n; k++) {
            float f = i / (float) rows, a = TAU * (k % n) / n, tooth = 0.5f + 0.5f * sin(a * 7 + t * 0.2f), h = (0.75f + 0.4f * tooth) * up * f, q = mix(2.0f * p - 0.35f * f, 0.8f + 0.2f * sin(f * 3), shut) - 0.35f * shut * f;
            float x = cos(a) * q, z = sin(a) * q, y = -0.95f + h;
            int c = oil(m, x, y, z, cos(a), 0.2f + 0.3f * sin(f * 5 + a * 3), sin(a), left); if (sin(a * 11 + f * 2.5f - t * 0.3f) > 0.75f) c = blend(c, alpha(VIO, left), 0.45f);
            m.node(x, y, z, 0.4f, 0.4f, i == rows ? alpha(blend(VIO, ORG, 0.5f + 0.5f * sin(a * 3)), left) : c);
        }
        m.net(MOON, false, n + 1);
        for (int i = 0, c = m.some(14, 8); i < c; i++) { float a = i * TAU / c, q = mix(1.9f * p, 0.85f, shut), y = -0.95f + (1.15f + 0.25f * rnd(i, 1)) * up; blob(m, cos(a) * q, y, sin(a) * q, 0, 1, 0, 0.19f * left, 1.2f, t, i, 8, 1); }
        m.wave(0, -0.9f, 0, 0, 1, 0, 3.0f, e * 1.4f, VIO);
        drops(m, 0, -0.2f, 0, 2.6f, 0.8f, clamp((e - 0.45f) / 0.55f), 20, 5, 0.12f, -0.95f, t, 1);
    }

    /** Black Oil Sea rising: the oil heaves up in a ring of jets well out from you. */
    private void wellUp(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), up = ease(e * 2.6f) * (1 - smooth((e - 0.45f) / 0.55f)), foot = -0.5f, left = 1 - smooth((e - 0.8f) / 0.2f);
        for (int i = 0, n = m.some(10, 7); i < n; i++) {
            float a = i * TAU / n + 0.31f, q = p * (1.15f + 0.2f * (i % 2)), l = p * (0.8f + 0.45f * rnd(i, 2)) * up; int c = 9; if (l < 0.15f) continue;
            for (int j = 0; j < c; j++) { float f = j / (c - 1f), o = q + p * 0.4f * f * f; X[j] = cos(a) * o; Z[j] = sin(a) * o; Y[j] = foot + l * (1.35f * f - 0.4f * f * f * f); W[j] = p * (0.17f * (1 - f) * (1 - f) + 0.055f + 0.06f * smooth((f - 0.7f) * 4) - (j == c - 1 ? 0.07f : 0)) * smooth(up * 3); }
            rope(m, c, 6, left); gloss(m, c, -0.03f, 0.035f, i % 2 == 0 ? VIO : ORG, left);
        }
        crown(m, 0, foot, 0, 0, 1, 0, 1.7f * p, 0.5f * p, e * 1.3f, 12, 6, 1);
        drops(m, 0, foot + 0.8f * p, 0, 2.6f * p, 0.7f * p, clamp((e - 0.2f) / 0.8f), 24, 8, 0.09f * p, foot, t, 1);
        m.wave(0, foot, 0, 0, 1, 0, 3.6f * p, e * 1.2f, VIO);
    }
}
