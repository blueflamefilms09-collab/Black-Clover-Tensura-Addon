package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;
import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Cherry Blossom Magic, one drawing for each spell: razor petals with a white edge, great fans and lances of them, clones, a grove. Same pinks as CherryFlow. */
final class CherryBlossomSpells extends MagicArt {
    private static final String[] PAGES = {"cherry_blossom_strike", "razor_petal_stream", "petal_fan", "blossom_snare", "petal_veil", "petal_step", "beautifying_bloom", "blossom_blessing",
        "clones_of_the_beautiful_me", "magic_cherry_blossom_blizzard", "dance_of_100_million_cherry_blossoms", "everlasting_sakura_grove", "petal_burst", "blossom_spring", "sakura_lance",
        "petal_cyclone", "scent_of_spring", "falling_petal_rain"};
    private static final int STRIKE = 0, STREAM = 1, FAN = 2, SNARE = 3, VEIL = 4, STEP = 5, BLOOM = 6, BLESS = 7, CLONES = 8, BLIZZARD = 9, DANCE = 10, GROVE = 11, BURST = 12, SPRING = 13, LANCE = 14, CYCLONE = 15, SCENT = 16, RAIN = 17;
    private static final int DEEP = 0xFFE0508C, PINK = 0xFFFFB6D2, PALE = 0xFFFFF2F6, GOLD = 0xFFFFD868, ROSE = 0xFFF08CB4, WINE = 0xFF9E1E5C, WHITE = 0xFFFFFFFF;
    private static final int KIT = NAMES.length - 1;
    private static final PaintFigure CLONE = new PaintFigure("cherry_blossom_clone", KIT), GREAT_FAN = new PaintFigure("cherry_blossom_fan", KIT), TREE = new PaintFigure("cherry_blossom_tree", KIT);
    @Override String[] pages() { return PAGES; }

    // ------------------------------------------------------------------ the petals
    /** A razor petal from its foot along d, face n: wine foot, pink body, a white edge all round and a notch at the tip. 20 faces. */
    private static void razor(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float nx, float ny, float nz, float len, float wide) {
        if (len < 0.03f) return;
        float l = Math.max(1e-4f, len(dx, dy, dz)); dx /= l; dy /= l; dz /= l;
        float ux = ny * dz - nz * dy, uy = nz * dx - nx * dz, uz = nx * dy - ny * dx; l = Math.max(1e-4f, len(ux, uy, uz)); ux /= l; uy /= l; uz /= l;
        nx = dy * uz - dz * uy; ny = dz * ux - dx * uz; nz = dx * uy - dy * ux;
        for (int v = 0; v < 6; v++) {
            float al = len * (v == 0 ? 0 : v == 1 ? 0.18f : v == 2 ? 0.42f : v == 3 ? 0.68f : v == 4 ? 0.90f : 1.05f), w = wide * 0.5f * (v == 0 ? 0.05f : v == 1 ? 0.55f : v == 2 ? 0.93f : v == 3 ? 1f : v == 4 ? 0.74f : 0.40f);
            for (int u = -2; u <= 2; u++) {
                float s = u == 0 ? 0 : Math.abs(u) == 1 ? 0.82f * Math.signum(u) : Math.signum(u), a = al - (v == 5 && u == 0 ? 0.22f * len : 0), up = wide * 0.24f * s * s;
                int body = v == 0 ? WINE : v == 1 ? DEEP : v == 2 ? blend(DEEP, PINK, 0.6f) : v == 3 ? blend(DEEP, PINK, 0.85f) : v == 4 ? PINK : blend(PINK, PALE, 0.4f);
                int c = Math.abs(u) == 2 ? WHITE : u == 0 ? blend(body, WINE, 0.30f * (1 - v / 5f)) : shade(blend(body, WINE, 0.35f), blend(body, PALE, 0.25f), nx + ux * s, ny + uy * s, nz + uz * s);
                m.node(x + dx * a + ux * w * s + nx * up, y + dy * a + uy * w * s + ny * up, z + dz * a + uz * w * s + nz * up, 0.4f, 0.4f, c);
            }
        }
        m.net(MOON, false, 5);
    }
    /** A plain petal of the crowd: two halves folded to each other with the notch between their tips. 6 faces. */
    private static void bit(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float nx, float ny, float nz, float s, float tint) {
        s *= smooth((len(m.eye(0) - x, m.eye(1) - y, m.eye(2) - z) - 1.2f) / 2.6f);                        // a petal in the face would fill the view
        if (s < 0.015f) return; float ux = ny * dz - nz * dy, uy = nz * dx - nx * dz, uz = nx * dy - ny * dx, l = Math.max(1e-4f, len(ux, uy, uz)); ux /= l; uy /= l; uz /= l; int light = blend(PINK, PALE, tint);
        for (int u = -1; u <= 1; u += 2) { int c = shade(blend(ROSE, light, 0.45f), light, nx + ux * u * 0.6f, ny + uy * u * 0.6f, nz + uz * u * 0.6f); for (int v = 0; v < 4; v++) { float al = s * (v == 0 ? 0 : v == 1 ? 0.60f : v == 2 ? 0.84f : 1.05f), w = u * s * (v == 1 ? 0.46f : v == 3 ? 0.27f : 0), up = s * (v % 2 == 0 ? 0 : 0.15f); m.node(x + dx * al + ux * w + nx * up, y + dy * al + uy * w + ny * up, z + dz * al + uz * w + nz * up, 0.4f, 0.4f, v == 0 ? DEEP : c); } m.net(MOON, false, 2); }
    }
    /** One that tumbles through the air. 6 faces. */
    private static void loose(MagicMesh m, float x, float y, float z, float s, float spin, int i) { if (s < 0.02f) return; float a = spin + i * 1.9f, b = spin * 0.63f + i, c = cos(a), d = sin(a), e = cos(b), f = sin(b); bit(m, x, y, z, c * e, f, d * e, -c * f, e, -d * f, s, rnd(i, 11)); }
    /** A whole blossom looking along n: five petals, gold in the middle; open 0 a bud .. 1 flat. */
    private static void blossom(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float r, float open, float spin) {
        if (r < 0.04f) return; axes(nx, ny, nz); float ax = F[0], ay = F[1], az = F[2], bx = F[3], by = F[4], bz = F[5], cx = F[6], cy = F[7], cz = F[8], g = 0.25f + 1.15f * open, co = cos(g), si = sin(g);
        for (int i = 0; i < 5; i++) { float a = spin + i * TAU / 5, c = cos(a), d = sin(a), ox = bx * c + cx * d, oy = by * c + cy * d, oz = bz * c + cz * d; razor(m, x, y, z, ox * si + ax * co, oy * si + ay * co, oz * si + az * co, ax * si - ox * co, ay * si - oy * co, az * si - oz * co, r, r * 0.9f); }
        for (int i = 0, n = m.some(5, 3); i < n; i++) { float a = spin + 0.6f + i * TAU / n, c = cos(a) * 0.35f, d = sin(a) * 0.35f; point3(m, x, y, z, (ax + bx * c + cx * d) * r * 0.45f, (ay + by * c + cy * d) * r * 0.45f, (az + bz * c + cz * d) * r * 0.45f, r * 0.05f, r * 0.03f, 0.85f, 1, 3, 0, DEEP, GOLD, 1); }
    }
    /** One billow of the petal cloud: bright above, rosy below. */
    private static void puff(MagicMesh m, float x, float y, float z, float r, float k) { if (r < 0.05f || k < 0.03f) return; float a = x * 1.7f + z * 2.3f; m.sprite(CLOUD, false, x, y - 0.22f * r, z, 1.3f * r, a, alpha(ROSE, 0.55f * k)); m.sprite(CLOUD, false, x, y + 0.12f * r, z, 1.1f * r, 1.3f - a, alpha(blend(PINK, PALE, 0.45f), 0.55f * k)); }
    /** A crescent cut in the plane of e1, e2 round c, from angle a0 to a1: wine inside, white razor edge outside, pointed ends. */
    private static void slash(MagicMesh m, float cx, float cy, float cz, float ax, float ay, float az, float bx, float by, float bz, float r, float a0, float a1, float wide, int n) {
        if (wide < 0.03f || a1 - a0 < 0.05f) return; n = m.some(n, 6);
        for (int i = 0; i <= n; i++) {
            float f = i / (float) n, a = mix(a0, a1, f), c = cos(a), s = sin(a), w = wide * (float) Math.pow(Math.max(0, sin(PI * f)), 0.55), ox = ax * c + bx * s, oy = ay * c + by * s, oz = az * c + bz * s;
            for (int k = 0; k < 4; k++) { float q = r - w * (k == 0 ? 1 : k == 1 ? 0.55f : k == 2 ? 0.16f : 0); m.node(cx + ox * q, cy + oy * q - w * (k == 0 ? 0.3f : k == 1 ? 0.18f : 0), cz + oz * q, 0.4f, 0.4f, k == 0 ? WINE : k == 1 ? DEEP : k == 2 ? PINK : WHITE); }
        }
        m.net(MOON, false, 4);
        for (int i = 0; i <= n; i++) { float a = mix(a0, a1, i / (float) n), c = cos(a), s = sin(a); m.point(cx + (ax * c + bx * s) * r, cy + (ay * c + by * s) * r, cz + (az * c + bz * s) * r, wide * 0.22f * (float) Math.pow(Math.max(0, sin(PI * i / n)), 0.5), 0xD0FFD0E4); }
        m.ribbon(STREAK, true, 1, 0);
    }
    /** A silk band through the first n points of X, Y, Z (half widths W): solid rose with a pale heart line. */
    private static void band(MagicMesh m, int n, float left) {
        if (left < 0.05f) return;
        for (int i = 0; i < n; i++) m.point(X[i], Y[i], Z[i], W[i] * left, alpha(DEEP, 0.85f * left)); m.ribbon(RIBBON, false, 1, 0.3f);
        for (int i = 0; i < n; i++) m.point(X[i], Y[i] + W[i] * 0.35f, Z[i], W[i] * 0.22f * left, alpha(PALE, 0.9f * left)); m.ribbon(RIBBON, false, 1, 0.6f);
    }
    /** Petals strung along the points of X, Y, Z, moving with run, scattered within spread times W. */
    private static void strew(MagicMesh m, int n, int petals, float size, float run, float spread, int salt, float left) {
        if (left < 0.04f) return; petals = m.some(petals, petals / 3);
        for (int i = 0; i < petals; i++) {
            float f = frac(rnd(i, salt) + run), g = f * (n - 1), k = smooth(f * 8) * smooth((1 - f) * 8) * left; int o = Math.min(n - 2, (int) g); g -= o;
            float a = i * 2.39996f + run * 9, v = (float) Math.sqrt(rnd(i, salt + 1)) * spread * mix(W[o], W[o + 1], g), dx = X[o + 1] - X[o], dy = Y[o + 1] - Y[o], dz = Z[o + 1] - Z[o]; axes(dx, dy, dz);
            float ox = F[3] * cos(a) + F[6] * sin(a), oy = F[4] * cos(a) + F[7] * sin(a), oz = F[5] * cos(a) + F[8] * sin(a);
            bit(m, mix(X[o], X[o + 1], g) + ox * v, mix(Y[o], Y[o + 1], g) + oy * v, mix(Z[o], Z[o + 1], g) + oz * v, F[0] + ox * 0.5f, F[1] + oy * 0.5f, F[2] + oz * 0.5f, ox, oy + 0.3f, oz, size * (0.7f + 0.6f * rnd(i, salt + 2)) * k, rnd(i, salt + 3));
        }
    }
    /** Petals drifting down inside the radius r from height high. */
    private static void snow(MagicMesh m, float cx, float cz, float r, float foot, float high, float s, int n, float t, float speed, float left) { n = m.some(n, n / 4); for (int i = 0; i < n; i++) { float f = frac(rnd(i, 21) + t * speed * (0.7f + 0.6f * rnd(i, 22))), a = i * 2.39996f + 0.5f * sin(t * 0.05f + i), q = r * (float) Math.sqrt(rnd(i, 23)); loose(m, cx + cos(a) * q + 0.3f * sin(t * 0.11f + i), foot + high * (1 - f), cz + sin(a) * q, s * left * smooth(f * 9) * (1 - smooth((f - 0.92f) / 0.08f)), t * 0.18f, i); } }

    // ------------------------------------------------------------------ casts
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        switch (spell) {
            case STRIKE -> strike(m, t, dur, len);
            case STREAM -> stream(m, t, dur, len);
            case FAN -> fan(m, t, dur, len);
            case SNARE -> lash(m, t, dur, len);
            case STEP -> wake(m, t, dur, len);
            case CLONES -> handful(m, t, dur, len);
            case DANCE -> river(m, t, dur, len);
            case SPRING -> spring(m, t, dur, len);
            case LANCE -> lance(m, t, dur, len);
            default -> { return false; }
        }
        return true;
    }

    /** Sakura Strike: one great razor petal thrown like a blade, spinning, two smaller ones wheeling round it. */
    private void strike(MagicMesh m, float t, float dur, float len) {
        float head = len * clamp((t + 0.6f) / dur), left = 1 - smooth((t - dur + 3) / 3), in = smooth((t + 1) / 3), roll = t * 1.15f;
        float flash = span(t, 0, 2, 8, 12);                                                                  // a wheel of petals opens round the shoulder as it leaves
        if (flash > 0.04f) for (int i = 0; i < 7; i++) { float a = i * TAU / 7 + t * 0.22f, q = 0.4f + 1.25f * ease(t / 9); razor(m, 2.0f, cos(a) * q - 0.1f, sin(a) * q, 0.35f, cos(a), sin(a), 1, -0.35f * cos(a), -0.35f * sin(a), 1.25f * flash, 0.85f * flash); }
        float c = cos(roll), s = sin(roll), L = 3.4f * in * left, x0 = head - L * 0.75f;
        razor(m, x0, 0, 0, 1, 0, 0, 0, c, s, L, 2.6f * in * left);
        razor(m, x0 + 0.2f, 0, 0, 1, 0, 0, 0, -s, c, L * 0.8f, 1.0f * in * left);
        for (int k = 0; k < 2; k++) { float a = roll * 0.8f + k * PI; razor(m, head - 1.6f, cos(a) * 1.7f, sin(a) * 1.7f, 0.8f, -sin(a) * 0.6f, cos(a) * 0.6f, 0.3f, cos(a), sin(a), 1.4f * in * left, 1.0f * in * left); }
        float tail = Math.max(0.4f, head - 9);
        for (int k = 0; k < 2; k++) {                                                                       // two thin cuts wind behind it
            for (int i = 0; i < 14; i++) { float f = i / 13f, x = mix(tail, head - 1.2f, f), a = k * PI + x * 0.55f - roll; m.point(x, cos(a) * 1.3f * f, sin(a) * 1.3f * f, 0.3f * sin(PI * f * 0.9f) * left, alpha(k == 0 ? DEEP : PALE, left * f)); }
            m.ribbon(RIBBON, false, 2, t * 0.1f);
        }
        for (int i = 0; i < 12; i++) { X[i] = mix(tail, head - 1, i / 11f); Y[i] = 0; Z[i] = 0; W[i] = 0.45f + 0.9f * i / 11f; }
        strew(m, 12, 56, 0.46f, t * 0.05f, 1.3f, 3, left * in);
    }

    /** Razor Petal Stream: a braid of petals that corkscrews to its mark behind a three-bladed dart. */
    private void stream(MagicMesh m, float t, float dur, float len) {
        float head = Math.min(len, 3.2f * (t + 0.4f)), left = 1 - smooth((t - dur + 5) / 5), grow = smooth((t + 1) / 3); int n = 20;
        float tail = Math.max(0.3f, Math.min(len - 1.5f, head - 11 + Math.max(0, t - len / 3.2f) * 1.8f));
        for (int i = 0; i < n; i++) { float x = mix(tail, head, i / (n - 1f)), f = x / Math.max(1, len), a = x * 0.75f - t * 0.55f, q = 1.25f * sin(PI * clamp(f * 0.96f)); X[i] = x; Y[i] = cos(a) * q; Z[i] = sin(a) * q; W[i] = 0.12f + 0.34f * i / (n - 1f); }
        band(m, n, left * grow);
        strew(m, n, 56, 0.45f, t * 0.06f, 1.9f, 7, left * grow);
        float a = head * 0.75f - t * 0.55f, q = 1.25f * sin(PI * clamp(head / Math.max(1, len) * 0.96f)), y = cos(a) * q, z = sin(a) * q;
        for (int k = 0; k < 3; k++) { float b = t * 0.9f + k * TAU / 3, c = cos(b), s = sin(b); razor(m, X[n - 4], Y[n - 4] + c * 0.22f, Z[n - 4] + s * 0.22f, 1, c * 0.2f, s * 0.2f, 0, -s, c, 1.8f * grow * left, 0.85f * grow * left); }
        for (int k = 0; k < 6; k++) { float b = k * TAU / 6 + t * 0.15f, c = cos(b), s = sin(b), e = clamp((t + 0.5f) / 14.5f), o = 0.4f + 1.4f * ease(e), hold = 1 - e * e * e * e; if (e < 1) razor(m, 1.8f + 0.8f * e, c * o, s * o, 0.6f, c, s, -1, 0.5f * c, 0.5f * s, 1.15f * hold, 0.65f * hold); }
        if (head >= len) { float e = clamp((t - len / 3.2f) / 5); for (int k = 0; k < 5; k++) { float b = k * TAU / 5 + t * 0.2f, c = cos(b), s = sin(b), r = 1.3f - 0.8f * ease(e); razor(m, len - 0.3f, y + c * r, z + s * r, 0.35f, -c, -s, 1, 0.3f * c, 0.3f * s, 1.5f * left, 0.7f * left); } }
    }

    /** Petal Fan: the fan snaps open at the hand, then one huge crescent sweeps left to right and runs out nine blocks. */
    private void fan(MagicMesh m, float t, float dur, float len) {
        float left = 1 - smooth((t - dur + 4) / 4), open = ease(t / 3), sweep = ease((t + 0.5f) / 7), reach = 2.6f + (len - 2.6f) * ease((t - 1) / (dur - 3));
        float held = span(t, 0, 2, 6, 10);                                                                  // the fan itself, low before the hand
        if (held > 0.04f) for (int i = 0; i < 9; i++) { float a = (i - 4) * 0.27f * open + 1.1f * (sweep - 0.5f); razor(m, 1.7f, -0.8f, 0, cos(a) * 0.4f, 0.8f, sin(a) * 1.2f, -1, 0.4f, 0, 2.2f * held, 0.65f * held); }
        float a0 = -1.15f, a1 = a0 + 2.3f * sweep, wide = left * smooth((t + 1) / 3);
        slash(m, 0, -0.35f, 0, 1, 0, 0, 0, 0.2f, 0.98f, reach, a0, a1, 2.3f * wide, 22);
        slash(m, 0, -0.75f, 0, 1, 0, 0, 0, 0.2f, 0.98f, reach * 0.78f, a0, a0 + 2.3f * ease((t - 1) / 7), 1.0f * wide, 16);
        for (int i = 0; i < 13; i++) {                                                                      // the ribs of the fan: tall petals that stand up behind the edge as it passes
            float a = -1.15f + 2.3f * i / 12f, up = smooth((a1 - a) * 3) * wide; if (up < 0.04f) continue;
            float c = cos(a), s = sin(a), q = reach * 0.9f, high = (i % 2 == 0 ? 2.4f : 1.8f) * up;
            razor(m, c * q, -0.8f + 0.2f * s * q, s * q, c * 0.25f, 1, s * 0.25f, -c, 0.2f, -s, high, high * 0.55f);
        }
        for (int i = 0, n = m.some(70, 24); i < n; i++) { float f = rnd(i, 4), a = a0 + 2.3f * f; if (a > a1) continue; float q = reach * (0.55f + 0.5f * rnd(i, 5)), y = -0.35f + 0.2f * sin(a) * q + (rnd(i, 6) - 0.5f) * 1.5f - 0.05f * t * rnd(i, 7); loose(m, cos(a) * q, y, sin(a) * q, 0.34f * wide, t * 0.45f, i); }
    }

    /** Blossom Snare, the throw: two cords of petals whip out from the hand, winding round each other, to the one they take. */
    private void lash(MagicMesh m, float t, float dur, float len) {
        float head = len * ease((t + 0.5f) / (dur * 0.55f)), left = 1 - smooth((t - dur + 3) / 3); int n = 22;
        for (int k = 0; k < 2; k++) {
            for (int i = 0; i < n; i++) { float x = mix(0.5f, head, i / (n - 1f)), f = x / len, a = k * PI + f * 9 - t * 0.5f, q = 0.25f + 1.0f * sin(PI * clamp(f * 0.85f)); X[i] = x; Y[i] = cos(a) * q - 0.3f * (1 - f); Z[i] = sin(a) * q; W[i] = 0.1f + 0.12f * f; }
            band(m, n, left);
            strew(m, n, 26, 0.3f, t * 0.04f, 1.6f, 9 + k, left);
            razor(m, X[n - 3], Y[n - 3], Z[n - 3], X[n - 1] - X[n - 3], Y[n - 1] - Y[n - 3] + 0.001f, Z[n - 1] - Z[n - 3], 0, 1, 0, 0.9f * left, 0.6f * left);
        }
        float got = smooth((head / len - 0.8f) * 5) * left;
        if (got > 0.05f) for (int i = 0; i < 8; i++) { float a = i * TAU / 8 + t * 0.6f, r = 1.9f - 0.9f * ease((t - 4) / 6); razor(m, len + cos(a) * r, -0.2f + 0.3f * sin(a * 2), sin(a) * r, -sin(a), 0.15f, cos(a), cos(a), 0.3f, sin(a), 0.85f * got, 0.4f * got); }
    }

    /** Petal Step: the road the mage rode: two low banks of petals and a row of crossing cuts that flash one after another. */
    private void wake(MagicMesh m, float t, float dur, float len) {
        float left = 1 - smooth((t - dur + 5) / 5), in = smooth((t + 1) / 2);
        for (int k = -1; k <= 1; k += 2) {
            for (int i = 0; i < 16; i++) { float f = i / 15f; X[i] = mix(-0.5f, len - 0.3f, f); Y[i] = -0.8f + 0.5f * sin(PI * f) * (0.5f + 0.5f * sin(f * 9 - t)); Z[i] = k * (1.25f - 0.55f * f * f); W[i] = 0.12f + 0.3f * sin(PI * f); }
            band(m, 16, left * in);
            strew(m, 16, 38, 0.36f, t * 0.04f, 1.9f, 13 + k, left * in);
        }
        for (int i = 0; i < 5; i++) {                                                                       // the cuts, left high and right high in turn
            float x = len * (i + 0.6f) / 5.3f, at = i * 1.1f, e = clamp((t - at) / 3), gone = 1 - smooth((t - at - 4) / 4), s = i % 2 == 0 ? 1 : -1;
            if (e > 0 && gone > 0.05f) slash(m, x, -0.2f, 0, 0, 0.55f * s, 0.83f, 0.5f, 0.69f, -0.52f * s, 1.45f, PI / 2 - 1.5f, PI / 2 - 1.5f + 3.0f * ease(e), 0.55f * gone, 10);
        }
        razor(m, len - 1.6f, -0.1f, 0, 1, 0, 0, 0, 1, 0, 1.8f * left, 1.3f * left);
    }

    /** A clone's handful: three broad blades spread wide and drawn together on the foe. */
    private void handful(MagicMesh m, float t, float dur, float len) {
        float f = clamp((t + 0.5f) / (dur - 1)), left = 1 - smooth((t - dur + 2) / 2), head = len * f;
        for (int k = -1; k <= 1; k++) {
            float q = 1.6f * sin(PI * f), y = (k == 0 ? q : -0.25f * q), z = k * q;
            razor(m, head - 1.4f, y, z, 1, 0, 0, -0.35f, cos(t * 0.6f + k) * 0.5f + 0.8f, sin(t * 0.6f + k) * 0.5f + 0.4f * k, 2.2f * left, 1.3f * left);
            for (int i = 0; i < 7; i++) { float g = mix(Math.max(0, f - 0.5f), f, i / 6f), r = 1.6f * sin(PI * g); m.point(len * g - 0.9f, k == 0 ? r : -0.25f * r, k * r, 0.22f * i / 6f, alpha(k == 0 ? ROSE : DEEP, left * i / 6f)); }
            m.ribbon(RIBBON, false, 1, 0.3f);
        }
        for (int i = 0; i < 10; i++) loose(m, head - 0.5f - rnd(i, 2) * 2.4f, (rnd(i, 3) - 0.3f) * 2.0f, (rnd(i, 4) - 0.5f) * 2.4f, 0.34f * left, t * 0.5f, i);
    }

    /** One of the Dance's streams: it pours down from the fan into the line of sight and drives on, a broad river with blades at its head. */
    private void river(MagicMesh m, float t, float dur, float len) {
        float head = len * ease((t + 1) / (dur * 0.75f)), left = 1 - smooth((t - dur + 5) / 5); int n = 18;
        float tail = Math.max(0.6f, len * smooth((t - 3) / (dur - 3)) - 1);
        for (int i = 0; i < n; i++) { float x = mix(tail, Math.max(tail + 0.5f, head), i / (n - 1f)), d = 1 - clamp(x / 6); X[i] = x; Y[i] = 2.6f * d * d + 0.7f * sin(x * 0.75f - t * 0.8f); Z[i] = 1.1f * cos(x * 0.75f - t * 0.8f) * clamp(x / 3); W[i] = (0.25f + 0.65f * clamp(x / 8)) * (1 - 0.4f * smooth((i / (n - 1f) - 0.85f) * 7)); }
        band(m, n, left * 0.8f);
        strew(m, n, 64, 0.58f, t * 0.05f, 1.6f, 17, left);
        for (int k = 0; k < 3; k++) { float a = t * 0.8f + k * TAU / 3, c = cos(a), s = sin(a); razor(m, X[n - 3] - 0.4f, Y[n - 3] + c * 0.6f, Z[n - 3] + s * 0.6f, 1, c * 0.1f, s * 0.1f, 0, -s, c, 2.0f * left, 0.95f * left); }
    }

    /** Blossom Spring: a great blossom opens underfoot and a coil of petals springs up and forward, throwing the mage with it. */
    private void spring(MagicMesh m, float t, float dur, float len) {
        float left = 1 - smooth((t - dur + 4) / 4), open = ease(t / 4);
        for (int i = 0; i < 5; i++) { float a = i * TAU / 5 + 0.3f, lift = 0.15f + 0.6f * smooth((t - 3) / 5); razor(m, cos(a) * 0.3f, 0.06f, sin(a) * 0.3f, cos(a), lift, sin(a), -cos(a) * lift, 1, -sin(a) * lift, 2.0f * open * left, 1.6f * open * left); }
        float up = ease((t + 0.5f) / (dur * 0.6f));
        for (int k = 0; k < 2; k++) {
            int n = 26;
            for (int i = 0; i < n; i++) { float f = i / (n - 1f) * up, a = k * PI + f * 13 - t * 0.4f, q = 1.35f - 0.75f * f; X[i] = len * f * f + cos(a) * q; Y[i] = 0.15f + 2.4f * sin(f * 1.9f) + 0.1f * k; Z[i] = sin(a) * q; W[i] = 0.2f * (1 - 0.4f * f); }
            band(m, n, left);
            strew(m, n, 24, 0.34f, t * 0.05f, 1.7f, 23 + k, left);
        }
        for (int i = 0; i < 6; i++) { float a = i * TAU / 6 + t * 0.3f, f = up, q = 0.9f; razor(m, len * f * f + cos(a) * q, 2.4f * sin(f * 1.9f) - 0.2f, sin(a) * q, cos(a) * 0.4f + 0.5f, 0.8f, sin(a) * 0.4f, cos(a), 0, sin(a), 0.9f * left * smooth(t / 4), 0.55f * left); }
    }

    /** Sakura Lance: three cords of petals braid into a long lance behind a great four-edged point; a blossom guard spins at its foot. */
    private void lance(MagicMesh m, float t, float dur, float len) {
        float thrust = ease((t - 1) / 5), head = 2.5f + (len - 2.5f) * thrust, left = 1 - smooth((t - dur + 5) / 5), in = smooth((t + 1) / 3); int n = 30;
        for (int k = 0; k < 3; k++) {
            for (int i = 0; i < n; i++) { float f = i / (n - 1f), x = mix(2.0f, head - 1.6f, f), a = k * TAU / 3 + x * 0.95f - t * 0.6f, q = 0.7f * (1 - 0.5f * f) * (1 + 0.8f * (1 - in)); X[i] = x; Y[i] = cos(a) * q; Z[i] = sin(a) * q; W[i] = 0.32f * in; }
            band(m, n, left);
        }
        for (int i = 0; i < n; i++) { X[i] = mix(2.0f, head - 1.6f, i / (n - 1f)); Y[i] = Z[i] = 0; W[i] = 0.55f; }
        strew(m, n, 60, 0.3f, t * 0.04f, 1.8f, 29, left * in);
        for (int k = 0; k < 4; k++) { float a = k * PI / 2 + 0.4f + t * 0.08f, c = cos(a), s = sin(a); razor(m, head - 3.0f, c * 0.14f, s * 0.14f, 1, -c * 0.03f, -s * 0.03f, 0, c, s, 3.9f * in * left, 1.25f * in * left); }
        for (int k = 0; k < 4; k++) { float a = k * PI / 2 + 1.18f + t * 0.08f, c = cos(a), s = sin(a); razor(m, head - 2.0f, c * 0.1f, s * 0.1f, -0.6f, c * 0.8f, s * 0.8f, 1, 0.5f * c, 0.5f * s, 1.8f * in * left, 0.9f * in * left); }     // the barbs
        float guard = ease(t / 4) * left;                                                                   // the guard: a ring of long petals wider than the man
        for (int k = 0; k < 8; k++) { float a = k * TAU / 8 - t * 0.14f, c = cos(a), s = sin(a); razor(m, 2.3f, c * 0.45f, s * 0.45f, 0.35f, c, s, 1, -0.3f * c, -0.3f * s, (k % 2 == 0 ? 1.75f : 1.15f) * guard, 0.8f * guard); }
        float run = clamp((t - 3) / 9); if (run > 0 && run < 1) ripple(m, mix(3, len, run * 0.7f), 0, 0, 1, 0, 0, 1.6f, run, PALE);
    }

    // ------------------------------------------------------------------ zones
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        switch (spell) {
            case SNARE -> cocoon(m, t, dur, r);
            case VEIL -> veil(m, t, dur, r);
            case BLOOM -> bloom(m, t, dur, r);
            case BLESS -> blessing(m, t, dur);
            case CLONES -> clones(m, t, dur);
            case BLIZZARD -> { if (dur < 40) gust(m, t, dur, r); else blizzard(m, t, dur, r); }
            case DANCE -> dance(m, t, dur, r);
            case GROVE -> { if (dur < 60) wave(m, t, dur, r); else grove(m, t, dur, r); }
            case BURST -> knives(m, t, dur, r);
            case CYCLONE -> cyclone(m, t, dur, r);
            case SCENT -> scent(m, t, dur, r);
            case RAIN -> rain(m, t, dur, r);
            default -> { return false; }
        }
        return true;
    }

    /** Blossom Snare, the hold: five long petals close over the foe like a bud while petal cords wind tight and bite every half second. */
    private void cocoon(MagicMesh m, float t, float dur, float r) {
        float close = ease(t / 9), left = 1 - smooth((t - dur + 7) / 7), bite = 1 - frac(t / 10), R = r * (1.05f - 0.12f * bite * bite);
        for (int i = 0; i < 6; i++) {                                                                       // the bud: each petal in two lengths, up and then over the head
            float a = i * TAU / 6 + 0.05f * t, c = cos(a), s = sin(a), out = R * (1.55f - 0.45f * close);
            razor(m, c * out * 0.55f, 0.05f, s * out * 0.55f, c * 0.32f, 1, s * 0.32f, c, -0.3f, s, 1.75f * left * close, 0.75f * left);
            razor(m, c * out, 1.6f, s * out, -c * (0.1f + 0.75f * close), 1, -s * (0.1f + 0.75f * close), c, 0.8f * close, s, 1.7f * left * close, 0.7f * left);
        }
        for (int k = 0; k < 2; k++) {
            int n = 28;
            for (int i = 0; i < n; i++) { float f = i / (n - 1f), a = k * PI + f * 8.5f * close + t * 0.22f, q = R * 0.72f; X[i] = cos(a) * q; Y[i] = 0.2f + 1.75f * f; Z[i] = sin(a) * q; W[i] = 0.14f; }
            band(m, n, left);
        }
        for (int i = 0, n = m.some(36, 12); i < n; i++) { float f = frac(rnd(i, 3) + t * 0.01f), a = i * 2.4f + t * 0.16f, q = R * (1.0f + 0.5f * rnd(i, 4)); loose(m, cos(a) * q, 0.1f + 2.6f * f, sin(a) * q, 0.3f * left * smooth(f * 6) * smooth((1 - f) * 6), t * 0.3f, i); }
        for (int i = 0; i < 9; i++) { float a = i * TAU / 9, q = R * 1.5f; razor(m, cos(a) * q * 0.6f, 0.05f, sin(a) * q * 0.6f, cos(a), 0.08f, sin(a), 0, 1, 0, 0.9f * close * left, 0.6f * close * left); }
    }

    /** Petal Veil: a round wall of falling petals round the mage, thick at the feet and over the head, torn open at the eyes. */
    private void veil(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 12) / 12), in = ease(t / 12) * left, R = r * (0.35f + 0.65f * ease(t / 12));
        for (int i = 0, n = m.some(250, 80); i < n; i++) {                                                  // the sheet of petals
            float f = frac(rnd(i, 2) + t * (0.012f + 0.01f * rnd(i, 3))), y = 4.0f * (1 - f), a = i * 2.39996f + t * (0.05f + 0.02f * (i % 3)), q = R * (0.82f + 0.2f * rnd(i, 4)), thin = y > 1.2f && y < 2.2f && i % 3 != 0 ? 0 : 1;
            bit(m, cos(a) * q, y + 0.05f, sin(a) * q, -sin(a), -0.5f + 0.4f * sin(t * 0.1f + i), cos(a), cos(a), 0.3f, sin(a), 0.42f * in * thin * smooth(f * 8) * smooth((1 - f) * 8), rnd(i, 5));
        }
        for (int k = 0; k < 5; k++) {                                                                       // wide cords that wheel round, three low, two high
            int n = 22; float high = k < 3 ? 0.35f + 0.3f * k : 2.6f + 0.55f * (k - 3), way = k % 2 == 0 ? 1 : -1;
            for (int i = 0; i < n; i++) { float f = i / (n - 1f), a = k * 1.9f + way * (t * 0.085f + f * 3.4f); X[i] = cos(a) * R; Y[i] = high + 0.35f * sin(f * 5 + t * 0.1f + k); Z[i] = sin(a) * R; W[i] = 0.3f * sin(PI * (0.05f + 0.9f * f)); }
            band(m, n, in);
        }
        for (int i = 0, n = m.some(16, 8); i < n; i++) { float a = i * TAU / n - t * 0.03f; puff(m, cos(a) * R, 0.35f, sin(a) * R, 0.85f * in, 0.9f); if (i % 2 == 0) puff(m, cos(a + 0.2f) * R * 0.9f, 3.5f, sin(a + 0.2f) * R * 0.9f, 0.8f * in, 0.8f); }
        for (int i = 0; i < 6; i++) { float a = i * TAU / 6 + t * 0.11f; razor(m, cos(a) * R, 1.0f + 0.6f * sin(t * 0.08f + i * 2), sin(a) * R, -sin(a), 0.3f * cos(t * 0.1f + i), cos(a), cos(a), 0, sin(a), 1.1f * in, 0.75f * in); }
    }

    /** Beautifying Bloom: one giant blossom unfolds flat under everyone's feet, gold in its heart, and petals fall on it like a blessing. */
    private void bloom(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 10) / 10), open = ease(t / 14), R = Math.min(r, 8);
        for (int i = 0; i < 5; i++) { float a = i * TAU / 5 + 0.25f * (1 - open), c = cos(a), s = sin(a); razor(m, c * 0.35f, 0.06f, s * 0.35f, c, 0.55f * (1 - open) + 0.02f, s, -c * 0.6f * (1 - open), 1, -s * 0.6f * (1 - open), R * 0.32f * open * left, R * 0.26f * open * left); float v = R * 0.23f * open; m.point(c * 0.5f, 0.2f, s * 0.5f, 0.11f * left, alpha(WINE, left)); m.point(c * (0.5f + v * 0.5f), 0.22f, s * (0.5f + v * 0.5f), 0.07f * left, alpha(DEEP, left)); m.point(c * (0.5f + v), 0.2f, s * (0.5f + v), 0.01f, alpha(DEEP, 0)); m.ribbon(RIBBON, false, 1, 0.3f); }
        for (int i = 0; i < 5; i++) { float a = i * TAU / 5 + PI / 5, c = cos(a), s = sin(a), lift = 0.45f + 0.9f * (1 - open); razor(m, c * 0.6f, 0.1f, s * 0.6f, c, lift, s, -c * lift, 1, -s * lift, R * 0.22f * open * left, R * 0.19f * open * left); }
        for (int i = 0; i < 10; i++) { float a = i * TAU / 10 + 0.15f, q = 1.15f, h = ease((t - 4) / 10) * (1 + 0.25f * (i % 2)) * left; point3(m, cos(a) * q * 0.7f, 0.08f, sin(a) * q * 0.7f, cos(a) * q * 0.45f, 1.25f * h, sin(a) * q * 0.45f, 0.055f, 0.03f, 0.9f, 1, 4, 0, 0xFFC89018, GOLD, 1); if (h > 0.1f) m.light(cos(a) * q * 1.15f, 0.08f + 1.3f * h, sin(a) * q * 1.15f, 0.22f * h, GOLD, 0.9f); }
        float out = ease((t - 6) / 18);
        for (int i = 0, n = m.some(10, 6); i < n; i++) { float a = i * TAU / n + 0.3f, q = R * (i % 2 == 0 ? 0.6f : 0.92f) * (0.6f + 0.4f * out); blossom(m, cos(a) * q, 0.15f, sin(a) * q, 0, 1, 0, 0.8f * out * left * (t > 6 ? 1 : 0), 0.9f, a); }
        ripple(m, 0, 0.1f, 0, 0, 1, 0, R, clamp((t - 2) / 22), GOLD);
        snow(m, 0, 0, R * 0.9f, 0.1f, 5.2f, 0.42f, 80, t, 0.022f, left * smooth(t / 8));
    }

    /** Blossom Blessing: petals close in from a wide wreath onto the fists; then each fist wheels as a great blossom gauntlet, with petal wakes at the heels. */
    private void blessing(MagicMesh m, float t, float dur) {
        float left = 1 - smooth((t - dur + 15) / 15), in = ease(t / 8), gather = 1 - ease(t / 20);
        float wreath = span(t, 0, 3, 16, 28);                                                              // the petals gather: ten blades closing in, tips to the body
        if (wreath > 0.04f) {
            for (int i = 0; i < 10; i++) { float a = i * TAU / 10 + t * 0.09f, c = cos(a), s = sin(a), q = 1.5f + 1.8f * gather; razor(m, c * q, 0.3f + 1.3f * gather * (i % 2), s * q, -c, 0.15f, -s, c * 0.3f, 1, s * 0.3f, 1.3f * wreath, 0.85f * wreath); }
            ripple(m, 0, 0.1f, 0, 0, 1, 0, 2.6f, clamp(t / 22), PINK);
        }
        for (int k = 0; k < 2; k++) {
            float a = k * PI + t * 0.12f, q = 1.3f + 1.6f * gather, x = cos(a) * q, z = sin(a) * q, y = 0.78f + 0.1f * sin(t * 0.2f + k * 3), tx = -sin(a), tz = cos(a);
            blossom(m, x, y, z, cos(a), 0.55f, sin(a), 0.58f * in * left, 0.8f, t * 0.22f);
            for (int i = -1; i <= 1; i++) razor(m, x, y + 0.2f * i, z, -tx, 0.25f * i, -tz, cos(a), 0.3f, sin(a), (i == 0 ? 1.25f : 0.95f) * in * left, 0.5f * in * left);      // blades swept back off the fist
            for (int i = 0; i < 14; i++) { float f = i / 13f, b = a - 2.2f * (1 - f); m.point(cos(b) * q, y - 0.3f * (1 - f), sin(b) * q, 0.26f * f * in, alpha(k == 0 ? DEEP : ROSE, left * f)); }
            m.ribbon(RIBBON, false, 1, 0.3f);
            for (int i = 0; i < 14; i++) { float f = i / 13f, b = a - 2.2f * (1 - f); m.point(cos(b) * q, y - 0.3f * (1 - f) + 0.09f * f, sin(b) * q, 0.06f * f * in, alpha(PALE, left * f)); }
            m.ribbon(RIBBON, false, 1, 0.6f);
            float h = a + PI / 2;                                                                           // the stride: a low crescent of petals at each heel
            slash(m, 0, 0.14f, 0, 1, 0, 0, 0, 0, 1, 1.15f, h - 0.9f, h + 0.7f, 0.34f * in * left, 10);
            for (int i = 0; i < 4; i++) { float b = a - 0.5f - 0.45f * i; loose(m, cos(b) * q, y - 0.12f * i + 0.15f * sin(t * 0.3f + i), sin(b) * q, 0.3f * left * in, t * 0.3f, i + k * 4); }
        }
        for (int i = 0, n = m.some(18, 8); i < n; i++) { float f = frac(rnd(i, 3) + t * 0.03f), a = i * 2.4f + t * 0.05f, q = 0.7f + 0.8f * f; loose(m, cos(a) * q, 0.08f + 1.1f * f, sin(a) * q, 0.28f * left * smooth(f * 5) * smooth((1 - f) * 4), t * 0.4f, i + 9); }
    }

    /** Clones of the Beautiful Me: three of the mage, made of petals, striking a pose while they fly round him. */
    private void clones(MagicMesh m, float t, float dur) {
        float left = 1 - smooth((t - dur + 10) / 10), in = smooth(t / 10);
        for (int k = 0; k < 3; k++) {
            float a = t * 0.012f + k * TAU / 3, x = cos(a) * 2.6f, z = sin(a) * 2.6f, y = 0.55f + 0.25f * sin(t * 0.2f + k);
            PaintFigure.rest(); float w = sin(t * 0.11f + k * 2);
            PaintFigure.bend(1, -0.16f, 0.25f, 0.14f); PaintFigure.bend(2, -0.25f, 0, -1.95f - 0.15f * w); PaintFigure.bend(3, -1.0f, -0.5f, -0.55f); PaintFigure.bend(4, 0.18f, 0, -0.07f); PaintFigure.bend(5, -0.35f, 0, 0.1f);
            CLONE.draw(m, x, y, z, 0.058f * (0.8f + 0.2f * in), PI / 2 - a, 0, -99, in * 3 - (1 - left) * 3.2f + 0.2f, 0.35f, WHITE);
            for (int i = 0, n = m.some(16, 6); i < n; i++) { float f = frac(rnd(i, k + 2) + t * 0.022f), b = i * 2.4f + t * 0.1f, q = 0.25f + 0.75f * f * f; loose(m, x + cos(b) * q, Math.max(0.05f, y + 1.3f - 1.7f * f), z + sin(b) * q, 0.24f * left * smooth(f * 5) * smooth((1 - f) * 4), t * 0.25f, i); }
            for (int i = 0; i < 14; i++) { float f = i / 13f, b = a - 1.5f * (1 - f); m.point(cos(b) * 2.6f, y + 0.35f + 0.2f * sin(f * 6 + t * 0.2f), sin(b) * 2.6f, 0.11f * f * in, alpha(DEEP, 0.85f * left * f)); }
            m.ribbon(RIBBON, false, 1, 0.3f);
            if (t < 12) puff(m, x, y + 1.0f, z, 0.9f * (1 - t / 12) + 0.2f, 1 - t / 12);
        }
    }

    /** Magic Cherry Blossom Blizzard: a sea of petals wheels in, a wall of them climbs round the field and closes over it in a pink sky. */
    private void blizzard(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 14) / 14), in = ease(t / 14) * left;
        for (int i = 0, n = m.some(70, 30); i < n; i++) {                                                   // the ground sea, drawn to the eye of it
            float f = frac(rnd(i, 2) + t * 0.008f), a = i * 2.39996f + t * 0.06f + f * 3, q = r * (1.0f - 0.85f * f);
            bit(m, cos(a) * q, 0.1f + 0.55f * rnd(i, 3) * Math.abs(sin(t * 0.1f + i)), sin(a) * q, -sin(a), 0.3f, cos(a), 0.3f * cos(a), 1, 0.3f * sin(a), 0.62f * in * smooth(f * 6) * smooth((1 - f) * 6), rnd(i, 5));
        }
        for (int k = 0; k < 4; k++) {                                                                       // four walls of petals climbing and closing
            int n = 16; float b = k * TAU / 4 + t * 0.075f;
            for (int i = 0; i < n; i++) { float f = i / (n - 1f), a = b + f * 2.9f, q = r * (1.02f - 0.5f * f * f); X[i] = cos(a) * q; Z[i] = sin(a) * q; Y[i] = 0.3f + 6.4f * sin(f * 1.75f) * in; W[i] = (0.14f + 0.16f * sin(PI * f)) * in; }
            band(m, n, in * 0.9f);
            for (int i = 0; i < n; i++) W[i] *= 2.8f;
            strew(m, n, 68, 0.66f, t * 0.022f, 1.5f, 31 + k, in);
            for (int i = 1; i < n; i += 2) puff(m, X[i], Y[i], Z[i], W[i] * 1.15f, 0.75f);
        }
        for (int i = 0, n = m.some(22, 10); i < n; i++) {                                                   // the sky turned pink
            float a = i * 2.39996f - t * 0.028f, q = r * (0.25f + 0.75f * (float) Math.sqrt((i + 0.5f) / n)); puff(m, cos(a) * q, 6.4f + 0.7f * rnd(i, 6), sin(a) * q, 1.45f * in, 0.9f);
        }
        for (int i = 0, n = m.some(70, 30); i < n; i++) { float a = i * 2.39996f - t * 0.05f, q = r * (float) Math.sqrt(rnd(i, 11)); loose(m, cos(a) * q, 5.3f + 2.2f * rnd(i, 12) - 1.0f * q / r, sin(a) * q, 0.75f * in, t * 0.3f, i); }
        for (int i = 0, n = m.some(14, 7); i < n; i++) {                                                    // blades that whip through it
            float a = i * 2.39996f + t * (0.16f + 0.05f * rnd(i, 8)), q = r * (0.35f + 0.6f * rnd(i, 9)), y = 0.7f + 4.2f * rnd(i, 10);
            razor(m, cos(a) * q, y, sin(a) * q, -sin(a), 0.12f * sin(t * 0.1f + i), cos(a), 0.4f * cos(a), 1, 0.4f * sin(a), 1.5f * in, 0.75f * in);
            for (int j = 0; j < 7; j++) { float g = a - 0.75f * (1 - j / 6f); m.point(cos(g) * q, y, sin(g) * q, 0.1f * j / 6f, alpha(PALE, in * j / 6f)); }
            m.ribbon(RIBBON, false, 1, 0.3f);
        }
        snow(m, 0, 0, r, 0.1f, 6, 0.42f, 40, t, 0.016f, in);
    }

    /** A gust inside the blizzard: two crescent cuts spin flat through whoever stands there. */
    private void gust(MagicMesh m, float t, float dur, float r) {
        float e = t / dur, left = 1 - smooth((e - 0.6f) / 0.4f), a = e * 5;
        for (int k = 0; k < 2; k++) slash(m, 0, 0.6f + 1.2f * k, 0, 1, 0, 0.3f, 0, k == 0 ? 0.3f : -0.3f, 1, r * (0.6f + 0.5f * ease(e)), a + k * PI, a + k * PI + 3.4f * ease(e * 2 + 0.2f), 0.75f * left, 14);
        slash(m, 0, 1.2f, 0, 0, 1, 0, cos(a), 0, sin(a), r * 0.8f, -1.3f, -1.3f + 2.6f * ease(e * 2), 0.5f * left, 12);
        for (int i = 0; i < 8; i++) { float b = i * TAU / 8 + a, q = r * (0.3f + ease(e)); loose(m, cos(b) * q, 0.4f + 1.6f * e * rnd(i, 2) + 0.3f, sin(b) * q, 0.35f * left, t * 0.4f, i); }
    }

    /** Dance of 100 Million Cherry Blossoms: the great fan of blossoms opens over the mage and swings, petals wheeling off it. */
    private void dance(MagicMesh m, float t, float dur, float r) {
        float open = ease((t + 1) / 9), left = 1 - smooth((t - dur + 7) / 7), sway = sin(t * 0.2f), turn = sway * 0.45f;
        float c = cos(turn), s = sin(turn), size = 0.1f * (0.7f + 0.3f * ease(t / 6));
        PaintFigure.rest();
        for (int i = 0; i < 10; i++) PaintFigure.bend(1 + i, 0, 0, (-81 + 18 * i) * DEG * (1 - open * left));
        float x = 0.9f, y = 2.25f;
        GREAT_FAN.draw(m, x, y, 0, size, PI / 2 - turn, 0.30f + 0.18f * Math.abs(cos(t * 0.2f)), -99, 99, 0.1f, alpha(WHITE, left < 1 ? left : 1));
        float fast = Math.abs(cos(t * 0.2f)), way = cos(t * 0.2f) > 0 ? 1 : -1;                              // the cut of the swing over it
        slash(m, x + 0.5f * c, y, 0.5f * s, 0, 1, 0, -s, 0, c, 4.6f * open, -1.4f, 1.4f, 0.75f * fast * left, 18);
        for (int i = 0, n = m.some(110, 40); i < n; i++) {                                                  // petals shed by it, driven forward
            float f = frac(rnd(i, 2) + t * 0.05f), a = (rnd(i, 3) - 0.5f) * 2.8f, q = 2.0f + 2.9f * rnd(i, 4), px = x + 0.3f + f * 4.5f, pz = sin(a) * q * (1 + 0.3f * f) + s * f * 4, py = y + cos(a) * q * (1 - 0.6f * f);
            if (i % 2 == 0) pz += way * 1.2f * f;
            loose(m, px, py, pz, 0.36f * open * left * smooth(f * 6) * smooth((1 - f) * 4), t * 0.45f, i);
        }
        for (int k = 0; k < 2; k++) {                                                                       // the wheel at his feet
            int n = 24; for (int i = 0; i < n; i++) { float f = i / (n - 1f), a = k * PI + t * 0.19f + f * 3.0f; X[i] = cos(a) * r * 0.72f; Y[i] = 0.12f + 0.3f * f; Z[i] = sin(a) * r * 0.72f; W[i] = 0.32f * sin(PI * (0.05f + 0.9f * f)); }
            band(m, n, left * open); strew(m, n, 34, 0.38f, t * 0.04f, 1.7f, 43 + k, left * open);
        }
    }

    /** Everlasting Sakura Grove: a great spectral sakura grows out of the middle and its petals never stop falling on the whole field. */
    private void grove(MagicMesh m, float t, float dur, float r) {
        float grow = ease(t / 24), left = 1 - smooth((t - dur + 24) / 24);
        PaintFigure.rest();
        TREE.draw(m, 0, 0, 0, 0.34f * (0.25f + 0.75f * grow), 0.6f, 0, -99, 99, 0.6f, alpha(WHITE, left));
        for (int i = 0, n = m.some(14, 8); i < n; i++) { float a = i * 2.39996f + t * 0.006f, q = 1.6f + 3.9f * rnd(i, 4); puff(m, cos(a) * q, (6.6f + 3.6f * rnd(i, 5)) * grow, sin(a) * q, 1.4f * grow, 0.55f * left); }
        snow(m, 0, 0, r * 0.95f, 0.05f, 9.0f * grow, 0.55f, 130, t, 0.0085f, left * grow);
        for (int i = 0, n = m.some(28, 16); i < n; i++) { float a = i * TAU / n + t * 0.008f, q = r * grow * (0.95f + 0.05f * sin(i * 3.1f)); razor(m, cos(a) * q, 0.06f, sin(a) * q, -sin(a) + 0.3f * cos(a), 0.12f, cos(a) + 0.3f * sin(a), 0, 1, 0, 1.9f * grow * left, 1.1f * grow * left); }
        for (int i = 0, n = m.some(8, 5); i < n; i++) { float a = i * 2.39996f, q = r * (0.3f + 0.6f * rnd(i, 6)); blossom(m, cos(a) * q, 0.12f, sin(a) * q, 0, 1, 0, 0.8f * smooth((t - 8 - i) / 12) * left, 0.85f, a); }
        for (int i = 0, n = m.some(24, 10); i < n; i++) { float f = frac(rnd(i, 7) + t * 0.012f), a = i * 2.39996f, q = r * (float) Math.sqrt(rnd(i, 8)); m.light(cos(a) * q, 0.2f + 2.6f * f, sin(a) * q, 0.2f * sin(PI * f) * left, GOLD, 0.8f); }
    }

    /** The grove's pulse: a ring of blossoms springs open on the ground, running outward. */
    private void wave(MagicMesh m, float t, float dur, float r) {
        float e = t / dur, out = ease(e * 1.3f), left = 1 - smooth((e - 0.65f) / 0.35f), q = r * (0.15f + 0.82f * out);
        for (int i = 0, n = m.some(12, 8); i < n; i++) { float a = i * TAU / n + 0.2f; blossom(m, cos(a) * q, 0.45f + 1.4f * sin(PI * e), sin(a) * q, cos(a) * 0.3f, 1, sin(a) * 0.3f, 1.6f * left * smooth(e * 6), 0.3f + 0.6f * e, a + t * 0.1f); }
        ripple(m, 0, 0.15f, 0, 0, 1, 0, r, e, PINK);
    }

    /** Petal Burst: the petals round the mage are flung out flat like knives, each on a straight white streak. */
    private void knives(MagicMesh m, float t, float dur, float r) {
        float e = t / dur, out = ease(e * 1.7f), left = 1 - smooth((e - 0.6f) / 0.4f), q = 0.5f + (r - 0.9f) * out;
        for (int i = 0; i < 10; i++) {
            float a = i * TAU / 10 + 0.15f, c = cos(a), s = sin(a), y = i % 2 == 0 ? 0.75f : 1.35f, len = (i % 2 == 0 ? 1.3f : 0.9f) * left * smooth((t + 1) / 3);
            razor(m, c * q, y, s * q, c, 0, s, -s * 0.5f, 1, c * 0.5f, len, len * 0.62f);
            m.point(c * 0.3f, y, s * 0.3f, 0.01f, alpha(DEEP, 0)); m.point(c * (q * 0.6f + 0.2f), y, s * (q * 0.6f + 0.2f), 0.12f * left, alpha(DEEP, left)); m.point(c * (q + 0.2f), y, s * (q + 0.2f), 0.17f * left, alpha(PALE, left)); m.ribbon(RIBBON, false, 1, 0.3f);
        }
        ripple(m, 0, 0.12f, 0, 0, 1, 0, r, e * 1.4f, PINK);
        for (int i = 0, n = m.some(40, 16); i < n; i++) { float a = i * 2.4f, v = 0.5f + 0.5f * rnd(i, 2); loose(m, cos(a) * r * v * out, 0.4f + 1.5f * rnd(i, 3) - 0.9f * e * e, sin(a) * r * v * out, 0.32f * left, t * 0.4f, i); }
    }

    /** Petal Cyclone: one spinning funnel, a wall of petals narrow at the foot and five blocks wide at the top, that flies apart as it breaks. */
    private void cyclone(MagicMesh m, float t, float dur, float r) {
        float e = t / dur, in = ease(t / 5), left = 1 - smooth((e - 0.72f) / 0.28f), fling = smooth((e - 0.55f) / 0.45f), wide = r * in * (1 + 0.4f * fling), high = 4.6f * in;
        for (int i = 0, n = m.some(270, 90); i < n; i++) {                                                  // the wall of it: every petal lies along the spin
            float f = frac(rnd(i, 2) + t * 0.018f), a = i * 2.39996f + t * (0.62f - 0.22f * f), q = wide * (0.28f + 0.72f * (float) Math.sqrt(f)) * (0.86f + 0.22f * rnd(i, 3)), c = cos(a), s = sin(a);
            bit(m, c * q, 0.1f + high * f, s * q, -s, 0.3f, c, c, -0.5f, s, 0.55f * left * smooth(f * 7) * smooth((1 - f) * 5), rnd(i, 4));
        }
        for (int i = 0, n = m.some(30, 14); i < n; i++) {                                                   // the wind: thin streaks that whip round
            float f = (i + 0.5f) / n, a = i * 2.39996f + t * 0.66f, q = wide * (0.28f + 0.72f * (float) Math.sqrt(f)), y = 0.15f + high * f;
            for (int j = 0; j < 7; j++) { float g = a - 1.0f * (1 - j / 6f) * Math.min(1.4f, 3 / Math.max(0.5f, q)); m.point(cos(g) * q, y + 0.12f * j / 6f, sin(g) * q, 0.09f * sin(PI * j / 6.4f), alpha(i % 3 == 0 ? PALE : DEEP, left * j / 6f)); }
            m.ribbon(RIBBON, false, 1, 0.3f);
        }
        for (int i = 0, n = m.some(14, 8); i < n; i++) { float a = i * TAU / n + t * 0.4f; puff(m, cos(a) * wide * 0.95f, high * 0.95f, sin(a) * wide * 0.95f, 0.9f * in, 0.65f * left); }
        for (int k = 0; k < 4; k++) slash(m, 0, 3.1f + 0.45f * k, 0, cos(k * PI / 2 + t * 0.5f), 0.12f, sin(k * PI / 2 + t * 0.5f), -sin(k * PI / 2 + t * 0.5f), 0.1f, cos(k * PI / 2 + t * 0.5f), wide * (0.82f + 0.07f * k), 0, 0.9f, 0.45f * left * in, 10);
        for (int k = 0; k < 2; k++) ripple(m, 0, 0.1f + 0.05f * k, 0, 0, 1, 0, r * 1.1f, clamp(e * 1.6f - 0.5f * k), PALE);
    }

    /** Scent of Spring: sweet air rising in slow pink and white wisps from a ring round the friends, small blossoms riding up them. */
    private void scent(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 9) / 9), rise = ease(t / 18);
        for (int k = 0; k < 9; k++) {
            float a = k * TAU / 9 + 0.2f, q = r * (k % 3 == 0 ? 0.34f : 0.56f) * (0.7f + 0.3f * ease(t / 12)), high = (2.6f + 1.2f * rnd(k, 2)) * rise; int n = 14;
            for (int i = 0; i < n; i++) { float f = i / (n - 1f), b = a + 0.9f * f + 0.01f * t, w = 0.55f * sin(f * 6.5f - t * 0.28f + k) * f; X[i] = cos(b) * q - sin(b) * w; Y[i] = 0.05f + high * f; Z[i] = sin(b) * q + cos(b) * w; W[i] = 0.04f + 0.22f * sin(PI * f); }
            for (int i = 0; i < n; i++) m.point(X[i], Y[i], Z[i], W[i] * 1.7f, alpha(k % 2 == 0 ? DEEP : ROSE, left * 0.55f * smooth((1 - i / (n - 1f)) * 3)));
            m.ribbon(SMOKE, false, 1.4f, -t * 0.04f + k);
            puff(m, X[5], Y[5], Z[5], 0.42f * rise, 0.6f * left); puff(m, X[10], Y[10], Z[10], 0.55f * rise, 0.45f * left);
            for (int i = 0; i < n; i++) W[i] *= 1.5f;
            strew(m, n, 26, 0.27f, t * 0.018f, 1.0f, 91 + k, left * rise);
            blossom(m, X[n - 3], Y[n - 3], Z[n - 3], -cos(a) * 0.4f, 1, -sin(a) * 0.4f, 0.68f * left * smooth((t - 3) / 8), 0.8f, t * 0.12f + k);
        }
        ripple(m, 0, 0.1f, 0, 0, 1, 0, r, clamp(t / 20), PINK);
        for (int i = 0, n = m.some(36, 14); i < n; i++) { float f = frac(rnd(i, 4) + t * 0.02f), a = i * 2.4f + t * 0.03f, q = r * (float) Math.sqrt(rnd(i, 5)); loose(m, cos(a) * q, 0.1f + 3.0f * f, sin(a) * q, 0.26f * left * smooth(f * 5) * smooth((1 - f) * 4) * rise, t * 0.2f, i); }
    }

    /** Falling Petal Rain: a low cloud of blossom lets its petals down hard and straight, and they splash where they land. */
    private void rain(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 9) / 9), in = ease(t / 8) * left;
        for (int i = 0, n = m.some(24, 12); i < n; i++) { float a = i * 2.39996f + t * 0.012f, q = r * 0.92f * (float) Math.sqrt((i + 0.5f) / n); puff(m, cos(a) * q, 5.6f + 0.5f * rnd(i, 2) + 0.4f * (1 - q / r), sin(a) * q, 1.35f * in, 1); }
        for (int i = 0, n = m.some(110, 40); i < n; i++) {                                                  // each a blade point down, with a streak above it
            float f = frac(rnd(i, 3) + t * (0.075f + 0.02f * rnd(i, 4))), a = i * 2.39996f, q = r * (float) Math.sqrt(rnd(i, 5)), x = cos(a) * q, z = sin(a) * q, y = 5.4f * (1 - f) + 0.1f, c = cos(i * 1.7f), s = sin(i * 1.7f);
            float on = in * smooth(f * 6) * smooth(t / 6 - rnd(i, 6));
            bit(m, x, y + 0.5f, z, 0, -1, 0, c, 0, s, 0.8f * on, rnd(i, 7));
            if (i % 2 == 0) m.streak(STREAK, false, x, y + 1.6f, z, 0, -1.1f, 0, 0.055f, alpha(DEEP, 0), alpha(i % 4 == 0 ? PALE : DEEP, 0.9f * on));
            if (i % 3 == 0 && f > 0.86f) { float e = (f - 0.86f) / 0.14f; for (int j = 0; j < 3; j++) { float b = j * TAU / 3 + i; bit(m, x + cos(b) * 0.5f * e, 0.1f + 0.35f * sin(PI * e), z + sin(b) * 0.5f * e, cos(b), 0.6f - e, sin(b), 0, 1, 0, 0.3f * in * (1 - e), 0.8f); } }
        }
        for (int i = 0, n = m.some(40, 18); i < n; i++) { float a = i * 2.39996f + 0.4f, q = r * (float) Math.sqrt((i + 0.5f) / n); bit(m, cos(a) * q, 0.06f + 0.02f * rnd(i, 8), sin(a) * q, cos(a * 3), 0.05f, sin(a * 3), 0, 1, 0, 0.6f * smooth(t / 12 - rnd(i, 9) * 1.5f) * left, rnd(i, 10)); }
        ripple(m, 0, 0.08f, 0, 0, 1, 0, r, frac(t / 20), PINK);
    }

    // ------------------------------------------------------------------ bursts
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        switch (spell) {
            case STRIKE -> crossCut(m, t, dur);
            case STREAM -> puncture(m, t, dur);
            case SNARE -> bite(m, t, dur);
            case VEIL -> swarm(m, t, dur, p);
            case STEP -> skirt(m, t, dur);
            case BLOOM -> crown(m, t, dur);
            case CLONES -> flourish(m, t, dur, p);
            default -> { return false; }
        }
        return true;
    }

    /** Sakura Strike's end: two great cuts cross where the petal stopped, standing over the head and turned to whoever looks. */
    private void crossCut(MagicMesh m, float t, float dur) {
        float e = t / dur, left = 1 - smooth((e - 0.55f) / 0.45f);
        float fx = m.eye(0), fz = m.eye(2), l = Math.max(0.01f, len(fx, 0, fz)); fx /= l; fz /= l; float sx = -fz, sz = fx;
        for (int k = 0; k < 2; k++) {
            float s = k == 0 ? 1 : -1, g = ease((t - 2 * k + 0.5f) / 5), hx = sx * 0.707f * s, hz = sz * 0.707f * s;
            for (int q = -1; q <= 1; q += 2) razor(m, q * hx * 3.7f * g, 0.9f + q * 0.707f * 3.7f * g, q * hz * 3.7f * g, -q * hx, -q * 0.707f, -q * hz, fx, 0, fz, 4.5f * g * left, 1.5f * left);
        }
        ripple(m, 0, 0.9f, 0, fx, 0, fz, 2.6f, e, PALE);
        float flash = 1 - clamp(e * 3); if (flash > 0) m.light(0, 0.9f, 0, 1.8f * flash, PINK, 0.9f);
        for (int i = 0, n = m.some(24, 10); i < n; i++) { float a = i * 2.4f, q = 3.0f * ease(e) * (0.4f + rnd(i, 2)); loose(m, sx * cos(a) * q + (rnd(i, 3) - 0.5f) * q * fx, 0.9f + sin(a) * q - 0.8f * e * e, sz * cos(a) * q + (rnd(i, 3) - 0.5f) * q * fz, 0.4f * left, t * 0.4f, i); }
    }

    /** A stream's end: six blades fall from a wide crown overhead and pin the foe under a cone of petals. */
    private void puncture(MagicMesh m, float t, float dur) {
        float e = t / dur, in = ease(t / 4), left = 1 - smooth((e - 0.65f) / 0.35f), drop = 1.6f * (1 - in);
        for (int k = 0; k < 6; k++) { float a = k * TAU / 6 + 0.5f, c = cos(a), s = sin(a); razor(m, c * 2.0f, 3.1f + drop, s * 2.0f, -c * 0.52f, -0.85f, -s * 0.52f, c * 0.85f, 0.52f, s * 0.85f, 3.5f * left * smooth((t + 1) / 2), 1.15f * left); }
        ripple(m, 0, -0.85f, 0, 0, 1, 0, 2.0f, clamp(e * 1.5f - 0.15f), DEEP);
        for (int i = 0, n = m.some(14, 6); i < n; i++) { float a = i * 2.4f, q = 2.1f * ease(e); loose(m, cos(a) * q, -0.6f + 0.9f * rnd(i, 3) * (1 - e), sin(a) * q, 0.3f * left, t * 0.4f, i); }
    }

    /** The snare biting: three broad cuts whip right round the one held, low, middle and over the head. */
    private void bite(MagicMesh m, float t, float dur) {
        float e = t / dur, left = 1 - smooth((e - 0.5f) / 0.5f);
        for (int k = 0; k < 3; k++) {
            float a = k * 2.1f + 0.4f, g = ease((t - k + 0.5f) / 4), c = cos(a), s = sin(a), tip = k == 1 ? -0.3f : 0.3f;
            slash(m, 0, -0.35f + 0.8f * k, 0, c, tip, s, -s, 0, c, 1.9f, -2.2f + e, -2.2f + e + 4.6f * g, 0.75f * left, 18);
        }
        for (int i = 0, n = m.some(10, 6); i < n; i++) { float a = i * 2.4f, q = 1.4f + 1.1f * ease(e); loose(m, cos(a) * q, -0.4f + 2.2f * rnd(i, 3), sin(a) * q, 0.3f * left, t * 0.4f, i); }
    }

    /** Petal Veil rising (and shredding what flies into it): a double whirl of petals bursts from the body and opens. */
    private void swarm(MagicMesh m, float t, float dur, float p) {
        float e = t / dur, out = ease(e * 1.4f), left = 1 - smooth((e - 0.6f) / 0.4f), s = Math.max(0.6f, p);
        for (int k = 0; k < 3; k++) {
            int n = 20;
            for (int i = 0; i < n; i++) { float f = i / (n - 1f) * ease(e * 2), a = k * TAU / 3 + f * 6.5f + t * 0.35f, q = s * (0.55f + 2.0f * out * (0.4f + 0.6f * f)); X[i] = cos(a) * q; Y[i] = -0.8f + 3.2f * s * f; Z[i] = sin(a) * q; W[i] = 0.2f * s * sin(PI * (0.05f + 0.9f * f)); }
            band(m, n, left);
            strew(m, n, 34, 0.4f * s, t * 0.05f, 2.0f, 61 + k, left);
        }
        if (p > 0.8f) for (int i = 0; i < 6; i++) { float a = i * TAU / 6 + t * 0.3f, q = 0.8f + 1.8f * out; razor(m, cos(a) * q, 0.2f + 0.25f * (i % 3), sin(a) * q, -sin(a), 0.2f, cos(a), cos(a), 0.4f, sin(a), 1.0f * left, 0.6f * left); }
    }

    /** Petal Step's arrival: a skirt of petals whirls up round the legs and the speed stays in it. */
    private void skirt(MagicMesh m, float t, float dur) {
        float e = t / dur, left = 1 - smooth((e - 0.6f) / 0.4f), out = ease(e * 2);
        for (int k = 0; k < 4; k++) {
            int n = 14;
            for (int i = 0; i < n; i++) { float f = i / (n - 1f), a = k * TAU / 4 + f * 3.0f + t * 0.45f, q = 0.55f + 1.25f * out * (1 - 0.5f * f); X[i] = cos(a) * q; Y[i] = -0.92f + 1.5f * f * ease(e * 2.5f); Z[i] = sin(a) * q; W[i] = 0.2f * sin(PI * (0.05f + 0.9f * f)); }
            band(m, n, left); strew(m, n, 14, 0.34f, t * 0.06f, 2.0f, 71 + k, left);
        }
        for (int i = 0; i < 8; i++) { float a = i * TAU / 8 + t * 0.2f, q = 0.7f + 1.4f * out; razor(m, cos(a) * q, -0.85f, sin(a) * q, cos(a) - sin(a), 0.25f, sin(a) + cos(a), 0, 1, 0, 0.8f * left, 0.55f * left); }
    }

    /** Beautifying Bloom on each friend: a blossom crown opens over the head and lets gold and petals down round the body. */
    private void crown(MagicMesh m, float t, float dur) {
        float e = t / dur, open = ease(t / 8), left = 1 - smooth((e - 0.7f) / 0.3f);
        blossom(m, 0, 1.75f + 0.25f * open, 0, 0, 1, 0, 1.6f * open * left, 0.35f + 0.6f * open, t * 0.04f);
        for (int k = 0; k < 2; k++) { int n = 24; for (int i = 0; i < n; i++) { float f = i / (n - 1f), a = k * PI + f * 7 + t * 0.2f, y = 1.6f - 2.5f * f * ease(e * 2.2f); X[i] = cos(a) * (0.55f + 0.45f * f); Y[i] = y; Z[i] = sin(a) * (0.55f + 0.45f * f); } for (int i = 0; i < n; i++) m.point(X[i], Y[i], Z[i], 0.07f * sin(PI * i / (n - 1f)), alpha(GOLD, left)); m.ribbon(RIBBON, false, 1, 0.3f); }
        snow(m, 0, 0, 1.4f, -0.9f, 3.0f, 0.3f, 26, t, 0.035f, left * open);
        for (int i = 0; i < 7; i++) { float f = frac(rnd(i, 2) + t * 0.04f), a = i * 2.4f; m.light(cos(a) * 0.9f, -0.6f + 2.2f * f, sin(a) * 0.9f, 0.17f * sin(PI * f) * left, GOLD, 0.9f); }
    }

    /** The clones: at the start a great flourish of petals, later a small one as a clone throws. */
    private void flourish(MagicMesh m, float t, float dur, float p) {
        float e = t / dur, out = ease(e * 1.5f), left = 1 - smooth((e - 0.55f) / 0.45f), s = p > 0.8f ? 1 : 0.5f;
        if (p > 0.8f) for (int k = 0; k < 3; k++) {
            int n = 18;
            for (int i = 0; i < n; i++) { float f = i / (n - 1f) * ease(e * 2.2f), a = k * TAU / 3 + f * 2.2f + t * 0.05f, q = 2.7f * f; X[i] = cos(a) * q; Y[i] = -0.6f + 2.6f * sin(PI * f * 0.85f); Z[i] = sin(a) * q; W[i] = 0.35f * sin(PI * (0.05f + 0.9f * f)); }
            band(m, n, left); strew(m, n, 36, 0.42f, t * 0.04f, 1.8f, 81 + k, left);
            blossom(m, X[n - 1], Y[n - 1], Z[n - 1], X[n - 1], 1, Z[n - 1], 0.6f * left, 0.8f, t * 0.2f);
        }
        for (int i = 0, n = m.some(p > 0.8f ? 30 : 14, 8); i < n; i++) loose(m, way(i, n, 0) * 2.0f * s * out, way(i, n, 1) * 1.6f * s * out + 0.2f, way(i, n, 2) * 2.0f * s * out, 0.36f * left, t * 0.35f, i);
        if (p <= 0.8f) puff(m, 0, 0.2f, 0, 0.6f * out, left * 0.8f);
    }
    private static final float DEG = PI / 180;
}
