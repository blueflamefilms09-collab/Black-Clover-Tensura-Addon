package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Briar Magic, a drawing for each spell. Two looks as in the grimoire: the cursed briar (pale straw canes, blue roses) and True Briar (dark green canes, red roses). */
final class BriarSpells extends MagicArt {
    private static final String[] PAGES = {"briar_strike", "thorn_lash", "creeping_vines", "bleeding_thorn_wall", "rose_scent", "thorn_reflect", "briar_leap", "briar_garden", "corpse_hunting_briar_tree",
            "queen_of_briars", "rose_garden_bloom", "blue_rose_paradise", "scarlet_braided_spear", "thorn_spike_row", "thorn_javelin", "bramble_cage", "briar_whirl", "healing_rose", "wild_rose_thicket"};
    private static final int BARK = 0xFF6E5A26, STRAW = 0xFFF2E49A, PALE = 0xFFFFFBE0, VEIN = 0xFF7FE8FF, BLUE = 0xFF1B49C8, SKY = 0xFFA6DBFF, WINE = 0xFF86081E, RED = 0xFFFF5C6E,
            TBARK = 0xFF10240F, TLIT = 0xFF5C8A34, TROOT = 0xFF3A0C16, TTIP = 0xFFF2B8AC, ROOT = 0xFF240E0A, WOOD = 0xFF7A4430, LEAFD = 0xFF2E5A1C, LEAFL = 0xFF98C456, SOIL = 0xFF3A2414, CLOD = 0xFF9A724A, GOLD = 0xFFFFD45A, PINK = 0xFFFF8AAE, NIGHT = 0xFF160A14;

    @Override String[] pages() { return PAGES; }

    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        switch (spell) {
            case 0 -> strike(m, t, dur, len, p);
            case 1 -> lash(m, t, dur, len, p);
            case 6 -> grapple(m, t, dur, len, p);
            case 8 -> hunt(m, t, dur, len, p);
            case 9 -> redLash(m, t, dur, len, p);
            case 12 -> spear(m, t, dur, len, p);
            case 14 -> javelin(m, t, dur, len, p);
            default -> { return false; }
        }
        return true;
    }

    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        switch (spell) {
            case 2 -> creeping(m, t, dur, r);
            case 5 -> dress(m, t, dur, r);
            case 9 -> queen(m, t, dur, r);
            case 16 -> whirl(m, t, dur, r);
            case 3 -> wall(m, t, dur, r);
            case 4 -> scent(m, t, dur, r);
            case 6 -> land(m, t, dur, r);
            case 7 -> garden(m, t, dur, r);
            case 8 -> tree(m, t, dur, r);
            case 10 -> wilderness(m, t, dur, r);
            case 11 -> paradise(m, t, dur, r);
            case 13 -> spikeRow(m, t, dur, r);
            case 15 -> cage(m, t, dur, r);
            case 17 -> healing(m, t, dur, r);
            case 18 -> thicket(m, t, dur, r);
            default -> { return false; }
        }
        return true;
    }

    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        switch (spell) {
            case 0 -> pierceHit(m, t, dur, p);
            case 14 -> sprout(m, t, dur, p);
            default -> { return false; }
        }
        return true;
    }

    // ================================================================ shared pieces

    /** The cane through X, Y, Z, W with thorns all round it; {@code every} = a thorn on each so many points. */
    private static void cane(MagicMesh m, int n, float size, int salt, int every, float glow, float t, boolean tru) {
        if (m.detail() < 0.7f) every *= 2;
        for (int q = 1; q < n - 1; q += every) {
            int a = q - 1, b = q + 1; float dx = X[b] - X[a], dy = Y[b] - Y[a], dz = Z[b] - Z[a], l = Math.max(1e-4f, len(dx, dy, dz)), g = q * 2.4f + salt, ux = cos(g), uy = sin(g * 1.3f), uz = sin(g), k = (ux * dx + uy * dy + uz * dz) / (l * l); ux -= dx * k; uy -= dy * k; uz -= dz * k;
            float e = Math.max(0.05f, len(ux, uy, uz)), s = size * (0.65f + 0.35f * rnd(q, salt + 3)); ux /= e; uy /= e; uz /= e; if (W[q] < 0.015f) continue;
            thorn(m, X[q] + ux * W[q] * 0.7f, Y[q] + uy * W[q] * 0.7f, Z[q] + uz * W[q] * 0.7f, ux * s + dx / l * 0.4f * s, uy * s + dy / l * 0.4f * s, uz * s + dz / l * 0.4f * s, 0.24f * s, tru ? TROOT : BARK, tru ? TTIP : PALE);
        }
        stem(m, n, 5, tru ? TBARK : BARK, tru ? TLIT : STRAW, tru ? LEAFL : VEIN, glow, t);
    }

    /** A long faceted thorn: dark at the root, pale to the point. */
    private static void spike(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float half, int dark, int light) {
        if (half < 0.008f) return;
        point3(m, x, y, z, dx, dy, dz, half, half * 0.85f, 0.22f, 0.8f, 4, 0.6f, dark, light, 1);
    }

    /** A rose that looks along n: rounds of cupped petals round a tight heart. {@code open} 0 a bud .. 1 in full bloom; {@code whorls} 2 or 3. */
    private static void rose(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float r, float open, boolean red, int whorls, float left) {
        r *= left; if (r < 0.03f) return; axes(nx, ny, nz); float ax = F[0], ay = F[1], az = F[2], bx = F[3], by = F[4], bz = F[5], cx = F[6], cy = F[7], cz = F[8]; int dark = red ? WINE : BLUE, light = red ? RED : SKY; whorls = m.some(10, 2) > 5 ? whorls : 2; float wider = whorls == 2 ? 1.6f : 1;
        for (int w = 0; w < whorls; w++) { int k = 3 + w; float o = 0.45f + 0.55f * open, tip = r * (0.30f + 0.33f * w) * o * wider, tall = r * (0.92f - 0.24f * w * o), wide = PI / k;
            for (int i = 0; i < k; i++) { float mid = i * TAU / k + w * 0.9f, tint = (i % 2) * 0.10f;
                for (int v = 0; v <= 2; v++) for (int u = -1; u <= 1; u++) {
                    float a = mid + u * wide * (v == 0 ? 0.8f : v == 1 ? 1.12f : 0.62f), out = v == 0 ? 0.10f * r : v == 1 ? tip * 0.86f + 0.06f * r : tip * (u == 0 ? 1.16f : 0.98f), up = v == 0 ? 0 : v == 1 ? tall * 0.50f : tall * (u == 0 ? 1.0f : 0.90f), c = cos(a) * out, d = sin(a) * out, sx = bx * cos(a) + cx * sin(a), sy = by * cos(a) + cy * sin(a), sz = bz * cos(a) + cz * sin(a);
                    int col = shade(blend(dark, light, 0.05f + tint), blend(dark, light, (v == 0 ? 0.10f : v == 1 ? 0.42f : 0.95f) + tint * 0.6f), sx * 0.7f + ax * 0.5f, sy * 0.7f + ay * 0.5f, sz * 0.7f + az * 0.5f); m.node(x + bx * c + cx * d + ax * up, y + by * c + cy * d + ay * up, z + bz * c + cz * d + az * up, 0.4f, 0.4f, v == 1 && u != 0 ? blend(col, dark, 0.55f) | 0xFF000000 : col);
                }
                m.net(MOON, false, 3); } }
        point3(m, x, y, z, ax * r * 0.85f, ay * r * 0.85f, az * r * 0.85f, r * 0.17f, r * 0.10f, 0.6f, 1, 5, 0.4f, dark, blend(dark, light, 0.55f), 1);
        for (int i = 0; i < 3 && r > 0.2f; i++) { float a = i * TAU / 3 + 0.5f, c = cos(a), d = sin(a), ox = bx * c + cx * d, oy = by * c + cy * d, oz = bz * c + cz * d; for (int k = 0; k <= 2; k++) { float f = k / 2f; m.point(x + ox * r * 1.3f * f - ax * r * 0.10f * f, y + oy * r * 1.3f * f - ay * r * 0.10f * f, z + oz * r * 1.3f * f - az * r * 0.10f * f, r * 0.30f * sin(PI * (0.1f + 0.88f * f)), blend(LEAFD, LEAFL, f)); } m.blade(MOON, false, 0, 0.5f, by * ox - bx * oy + 0.001f, bz * ox - bx * oz + 0.001f, cx); }
    }

    /** A wild rose: five broad flat petals and a gold heart, facing n. 14 faces. */
    private static void wildRose(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float r, int deep, int pale) {
        if (r < 0.03f) return; axes(nx, ny, nz); float ax = F[0], ay = F[1], az = F[2], bx = F[3], by = F[4], bz = F[5], cx = F[6], cy = F[7], cz = F[8];
        for (int i = 0; i < 5; i++) {
            for (int v = 0; v < 3; v++) for (int u = -1; u <= 1; u += 2) { float a = i * TAU / 5 + u * (v == 0 ? 0.12f : v == 1 ? 0.60f : 0.30f), q = r * (v == 0 ? 0.05f : v == 1 ? 0.78f : 1.08f), up = r * (v == 0 ? 0.02f : v == 1 ? 0.16f : 0.30f), c = cos(a) * q, d = sin(a) * q;
                m.node(x + bx * c + cx * d + ax * up, y + by * c + cy * d + ay * up, z + bz * c + cz * d + az * up, 0.4f, 0.4f, v == 0 ? deep : blend(deep, pale, (v == 1 ? 0.45f : 0.9f) + (i % 2) * 0.1f)); }
            m.net(MOON, false, 2);
        }
        point3(m, x, y, z, ax * r * 0.45f, ay * r * 0.45f, az * r * 0.45f, r * 0.26f, r * 0.22f, 0.5f, 1, 4, 0.3f, 0xFFB86A10, GOLD, 1);
    }

    /** A petal that turns as it falls. */
    private static void petal(MagicMesh m, float x, float y, float z, float s, float spin, boolean red) { if (s < 0.015f) return; float a = cos(spin), b = sin(spin); for (int k = 0; k <= 3; k++) { float f = k / 3f - 0.5f; m.point(x + a * 2 * s * f, y + s * (0.9f * f * b - 1.4f * f * f), z + b * 2 * s * f, s * 0.75f * cos(PI * f * 0.92f), blend(red ? WINE : BLUE, red ? RED : SKY, 0.35f + 0.6f * Math.abs(sin(spin * 1.3f)))); } m.blade(MOON, false, 0, 0.5f, -b * a, 0.4f + 0.6f * b, a * a); }

    /** A pointed leaf from a stalk along d. */
    private static void leaf(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float half) {
        if (half < 0.01f) return;
        for (int k = 0; k <= 3; k++) { float f = k / 3f; m.point(x + dx * f, y + dy * f - 0.25f * half * f * f, z + dz * f, half * sin(PI * (0.08f + 0.9f * f)), blend(LEAFD, LEAFL, f)); }
        m.blade(MOON, false, 0, 0.5f, -dz, 0.15f, dx + 0.001f);
    }

    /** Thin slivers of thorn thrown from a point; {@code e} 0..1. */
    private static void slivers(MagicMesh m, float x, float y, float z, float reach, float e, int many, int salt, boolean tru) {
        if (e <= 0 || e >= 1) return;
        for (int i = 0, n = m.some(many, many / 2); i < n; i++) {
            float u = 1 - 2 * (i + 0.5f) / n, a = i * 2.39996f + salt, s = (float) Math.sqrt(1 - u * u), dx = cos(a) * s, dz = sin(a) * s, d = reach * (0.35f + 0.65f * rnd(i, salt)) * ease(e), l = 0.34f * reach * (1 - e);
            spike(m, x + dx * d, y + u * d - 0.5f * reach * e * e, z + dz * d, dx * l, u * l, dz * l, 0.07f * reach * (1 - e * e), tru ? TROOT : BARK, tru ? TTIP : PALE);
        }
    }

    /** A jagged split in the ground from (x0,z0) to (x1,z1). */
    private static void split(MagicMesh m, float x0, float z0, float x1, float z1, float half, float grow, int seed, int glow, float lit) {
        if (grow < 0.03f) return;
        float dx = x1 - x0, dz = z1 - z0, l = Math.max(1e-3f, len(dx, 0, dz)), sx = -dz / l, sz = dx / l;
        for (int o = 0; o < 2; o++) {
            for (int i = 0; i <= 6; i++) { float f = i / 6f * grow, z = (rnd(i, seed) - 0.5f) * 0.55f * (i == 0 ? 0 : 1); m.point(x0 + dx * f + sx * z, 0.04f + 0.01f * o, z0 + dz * f + sz * z, half * (1 - 0.85f * i / 6f) * (o == 0 ? 1 : 0.3f), o == 0 ? SOIL : alpha(glow, lit)); }
            m.blade(MOON, o == 1, 0, 0.5f, sx, 0, sz);
        }
    }

    // ================================================================ the spells

    /** Briar Strike: a shoot shoots out of the open book in sharp zigzags, barbed, a long pale point and two back-hooks at its head; a fan of slivers at the book. */
    private void strike(MagicMesh m, float t, float dur, float len, float p) {
        float arrive = 0.42f * dur, go = clamp(t / arrive), h = clamp((t - arrive) / (dur - arrive)), x = len * go * (0.45f + 0.55f * go), tail = len * 0.95f * smooth((h - 0.35f) / 0.65f), left = 1 - smooth((h - 0.6f) / 0.4f);
        slivers(m, 1.9f, -0.2f, 1.1f, 2.0f * p, t / 9f, 14, 3, false);
        m.light(1.9f, -0.2f, 1.1f, 1.2f * p, VEIN, clamp(1 - t / 7));
        m.wave(2.0f, -0.2f, 1.0f, 1, 0, -0.1f, 1.8f * p, clamp(t / 8f), 0xFFD8F0A0);
        if (x - tail > 0.3f) {
            int n = 24;
            for (int i = 0; i < n; i++) { float f = i / (n - 1f), at = mix(tail, x, f), k = (float) Math.floor(at / 1.3f), q = at / 1.3f - k, side = 1 - smooth(at / Math.max(8, len)), sign = (int) k % 2 == 0 ? 1 : -1, ends = smooth((x - at) / 1.4f) * smooth(at / 0.8f);
                X[i] = at; Y[i] = sign * mix(0.95f, -0.95f, q) * p * ends - 0.2f * side; Z[i] = sign * mix(1.3f, -1.3f, q) * p * ends + 1.3f * side; W[i] = p * (0.2f + 0.24f * f) * left * smooth(0.2f + at / 3) + 0.004f; }
            cane(m, n, 1.15f * p * left, 5, 1, 0.55f * left, t, false);
            for (int i = 3, k = 0; i < n - 2; i += 3, k++) { float a = k * 2.4f + 0.3f, c = cos(a), d = sin(a), l = p * left * smooth(i / 5f); leaf(m, X[i], Y[i], Z[i], -0.35f * p, d * 0.7f * p, c * 0.7f * p, 0.3f * p * left); spike(m, X[i], Y[i], Z[i], 0.45f * l, -c * 1.15f * l, d * 1.15f * l, 0.13f * l, BARK, PALE); }
            for (int k = 0; k < 2; k++) for (int o = 0; o < 2; o++) { for (int j = 0; j <= 14; j++) { float f = j / 14f, at = mix(tail, x, f), a = at * 1.0f - t * 0.6f + k * PI, q = 1.25f * p * smooth(at / 2f), side = 1 - smooth(at / Math.max(8, len)); m.point(at, cos(a) * q - 0.2f * side, sin(a) * q + 1.3f * side, (o == 0 ? 0.2f : 0.05f) * f * p + 0.002f, alpha(o == 0 ? 0xFF2F7CF0 : 0xFFE8FAFF, f * left * (o == 0 ? 0.85f : 1))); } m.ribbon(RIBBON, false, 1, 0); }
        }
        for (int k = 0, c = m.some(4, 3); k < c; k++) {                                     // side shoots that fork off and curl out where the head has been
            float at = len * (0.18f + 0.62f * k / c), g = clamp((x - at) / 4) * left; int n = 9; if (g < 0.05f) continue;
            float way = k % 2 == 0 ? 1 : -1, side = 1 - smooth(at / Math.max(8, len));
            for (int j = 0; j < n; j++) { float f = j / (n - 1f) * g, curl = f * 3.4f; X[j] = at + 1.0f * p * sin(curl) * 0.8f; Z[j] = 1.3f * side + way * p * (2.2f * f - 0.7f * f * f * f); Y[j] = -0.2f * side + p * (k % 4 < 2 ? 1 : -0.6f) * (1.3f * sin(f * 2.2f)); W[j] = 0.13f * p * (1 - 0.75f * f) * left + 0.003f; }
            cane(m, n, 0.45f * p * left, k * 5 + 1, 2, 0.3f * left, t, false);
        }
        float head = 1 - smooth((h - 0.5f) / 0.4f);
        if (head > 0.03f) {
            float s = 1.55f * p * head * smooth(t / 3), side = 1 - smooth(x / Math.max(8, len)), y = -0.2f * side, z = 1.3f * side;
            spike(m, x - 0.15f * s, y, z, 1.9f * s, 0, 0, 0.42f * s, BARK, PALE);
            for (int i = 0; i < 4; i++) { float a = i * TAU / 4 + 0.6f + t * 0.45f, c = cos(a), d = sin(a); spike(m, x + 0.15f * s, y, z, -0.9f * s, c * 1.05f * s, d * 1.05f * s, 0.21f * s, BARK, PALE); }
            m.halo(x, y, z, 0.4f, 1.5f * s, alpha(VEIN, 0.65f));
        }
        for (int i = 0, k = m.some(10, 6); i < k; i++) { float at = len * (i + 0.5f) / k, e = clamp((t - arrive * (i + 0.5f) / k) / 14f), a = i * 2.4f; if (e > 0 && e < 1 && at < x && at > 1.6f) petal(m, at, sin(a) * (0.5f + e) - e * e, cos(a) * (0.5f + e) + 1.3f * (1 - at / Math.max(8, len)), 0.19f * p * (1 - e * e), t * 0.4f + i, false); }
    }

    /** Where it passes through: four long thorns stab out as a slanted cross, a ring and a few blue petals fly. */
    private void pierceHit(MagicMesh m, float t, float dur, float p) {
        float h = t / dur, out = ease(t / 3), left = 1 - smooth((h - 0.55f) / 0.45f); p *= 1.35f;
        m.light(0, 0, 0, 2.0f * p, BLUE, clamp(1 - h * 2));
        for (int i = 0; i < 4; i++) { float a = i * TAU / 4 + 0.62f, c = cos(a), d = sin(a), l = (i % 2 == 0 ? 2.4f : 1.9f) * p * out * left, q = 0.35f * p * out; spike(m, c * 0.1f * p, d * 0.1f * p, 0, c * l * 0.55f, d * l, c * -0.45f * l, 0.24f * p * left, BARK, PALE); spike(m, c * q * 1.3f, d * q * 2, c * -q, d * 0.6f * p * left, c * 0.3f * p * left, 0.45f * p * left, 0.09f * p * left, BARK, PALE); }
        m.wave(0, 0, 0, 0, 1, 0, 2.2f * p, clamp(t / 10f), 0xFF6AB8FF);
        for (int i = 0; i < 10; i++) { float a = i * 2.4f, d = p * (0.4f + 1.4f * ease(h * 1.6f)); petal(m, cos(a) * d, 0.3f * p - 1.2f * p * h * h + sin(a * 1.7f) * 0.8f * p, sin(a) * d, 0.2f * p * left * out, t * 0.4f + i, false); }
    }

    /** Thorn Lash: a great loop of briar whirls up over the shoulder, cracks forward, hooks sink in with a flash, and the taut whip drags back. */
    private void lash(MagicMesh m, float t, float dur, float len, float p) {
        float go = ease(t / 7f), crack = smooth((t - 1) / 6f), pull = smooth((t - 9) / 6f), wither = smooth((t - 17) / (dur - 17)), tip = Math.max(1.5f, len * go - 1.8f * pull * p);
        int n = 32; float c = mix(0.18f, 1.05f, crack), high = 3.0f * p * (1 - crack * 0.45f) * (1 - pull), ring = 1.3f * p * (1 - crack * 0.6f) * (1 - pull);
        for (int i = 0; i < n; i++) { float f = i / (n - 1f), g = (f - c) / 0.16f, bump = (float) Math.exp(-g * g), w = f * (1 - f) * 4;
            X[i] = 0.55f + f * (tip - 0.55f) - ring * sin(g * 2.2f) * bump; Y[i] = -0.4f * (1 - f) + high * bump * (1 + cos(g * 2.2f)) * 0.5f + 0.9f * p * w * (1 - go) + 1.1f * p * w * go * (1 - pull) + 0.05f * sin(f * 19 - t) * (1 - pull) * w - 0.55f * p * wither * w;
            Z[i] = 0.5f * (1 - f) + (2.0f * (1 - go) + 1.5f * (1 - pull * 0.6f)) * p * w + 0.6f * p * bump * (1 - pull) * sin(g * 1.9f); W[i] = p * (0.42f - 0.22f * f) * (1 - 0.9f * wither) * Math.min(1, 0.3f + f * 4) + 0.004f; }
        cane(m, n, 0.95f * p * (1 - wither), 2, 1, 0.3f * (1 - wither), t, false);
        float left = 1 - wither, hx = X[n - 1], hy = Y[n - 1], hz = Z[n - 1], bite = smooth((t - 5.5f) / 2);
        for (int i = 0; i < 4; i++) { float a = i * TAU / 4 + 0.75f, uy = cos(a), uz = sin(a), k = 2.3f * p * left * (0.55f + 0.45f * go), in = 1 - 0.55f * bite;     // the hooks: out, then curled back into the flesh
            spike(m, hx - 0.1f * k, hy, hz, 0.45f * k, uy * 0.75f * k, uz * 0.75f * k, 0.13f * k, BARK, STRAW); spike(m, hx + 0.32f * k, hy + uy * 0.7f * k, hz + uz * 0.7f * k, -0.75f * k, -uy * 0.55f * k * (1 - in), -uz * 0.55f * k * (1 - in), 0.11f * k, BARK, PALE); }
        for (int i = 6; i < n - 4; i += 6) leaf(m, X[i], Y[i], Z[i], 0.15f, 0.65f * p * cos(i), 0.65f * p * sin(i), 0.25f * p * left);
        float flash = span(t, 5.5f, 7, 8, 13);
        if (flash > 0) { m.light(len, 0, 0, 1.6f * p, VEIN, flash); m.sprite(SPARK, true, len, 0, 0, 2.2f * p * flash, 0.4f, alpha(PALE, flash)); }
        m.wave(len, 0, 0, 1, 0, 0, 1.8f * p, clamp((t - 6) / 7f), 0xFFBFE8A0);
        slivers(m, len, 0, 0, 2.2f * p, (t - 6) / 11f, 14, 9, false);
        if (pull > 0 && left > 0) for (int i = 0; i < 6; i++) { float x = len - rnd(i, 4) * (len - tip + 1) - pull * p; m.streak(STREAK, true, x, -0.5f + rnd(i, 5), rnd(i, 6) - 0.5f, -1.4f * p, 0, 0, 0.05f * p, alpha(PALE, 0.9f * left * pull), alpha(PALE, 0)); }
    }

    /** Creeping Vines: the ground splits in jagged cracks, vines snake out and screw themselves up round the legs in tight spirals, and twice they pull tight. */
    private void creeping(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 12) / 12), grip = span(t, 1, 4, 6, 14) + span(t, 20, 23, 25, 32) + span(t, 40, 43, 45, 52);
        for (int i = 0, n = m.some(9, 6); i < n; i++) { float a = i * TAU / n + 0.3f * rnd(i, 2), q = r * (0.85f + 0.3f * rnd(i, 3)); split(m, 0, 0, cos(a) * q, sin(a) * q, 0.24f, ease(t / 6f) * left, i + 3, 0xFFB8F27A, clamp(1 - t / 26f) + 0.8f * grip); }
        m.light(0, 0.2f, 0, r * 0.8f, 0xFF8AFF4A, 0.5f * clamp(1 - t / 12f) + 0.25f * grip);
        for (int i = 0, n = m.some(9, 6); i < n; i++) { float a = rnd(i, 7) * 6 + i, d = r * rnd(i, 8), e = clamp((t - 1) / 14f); rock(m, cos(a) * d * (0.5f + 0.5f * e), Math.max(0.05f, 1.6f * e * (1 - e) * (0.5f + rnd(i, 9))), sin(a) * d * (0.5f + 0.5f * e), 0.17f * (0.5f + rnd(i, 10)) * left * smooth(t / 3f), a + e * 5, SOIL, CLOD); }
        for (int i = 0, k = m.some(9, 6); i < k; i++) {
            float a = i * 2.39996f, d = r * (0.25f + 0.68f * (float) Math.sqrt((i + 0.5f) / k)), cx = cos(a) * d, cz = sin(a) * d, g = ease((t - 2 - 0.6f * i) / 12f), high = 2.4f + 1.1f * rnd(i, 1), way = i % 2 == 0 ? 1 : -1;
            if (g * left < 0.05f) continue;
            int n = 20; float tight = 1 - 0.38f * Math.min(1, grip);
            for (int j = 0; j < n; j++) { float f = j / (n - 1f) * g, s = clamp((f - 0.2f) / 0.8f), b = a + PI + way * s * TAU * 1.9f, q = mix(0.75f, 0.28f, s) * tight * smooth(f * 5), in = smooth(f / 0.2f), curl = clamp((f - 0.9f) * 10);
                X[j] = mix(cos(a) * d * 0.12f, cx, in) + cos(b) * q * (1 + 0.6f * curl); Z[j] = mix(sin(a) * d * 0.12f, cz, in) + sin(b) * q * (1 + 0.6f * curl); Y[j] = 0.06f + high * s * left - 0.25f * curl; W[j] = (0.31f - 0.2f * f) * left * Math.min(1, g * 3) * (j == n - 1 ? 0.3f : 1); }
            cane(m, n, 0.72f * left, i * 3, 2, 0.6f * Math.min(1, grip) * left, t, false);
            for (int j = 7; j < n - 2; j += 5) leaf(m, X[j], Y[j], Z[j], cos(j + i) * 0.55f, 0.15f, sin(j + i) * 0.55f, 0.2f * left * g);
        }
    }

    /** Bleeding Thorn Wall: a hedge of dark roots bursts out in a line, lattice across lattice, long thorns toward the enemy, red dripping from their points. */
    private void wall(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 16) / 16), beat = (float) Math.pow(Math.max(0, cos((t - 3) * TAU / 10)), 4);
        for (int i = 0, c = m.some(10, 7); i < c; i++) {                                     // the roots: each rises and crosses its neighbours
            float z0 = -r + 2 * r * i / (c - 1f), g = ease((t - 0.7f * Math.abs(z0)) / 7f) * left, lean = (i % 2 == 0 ? 1.7f : -1.7f) * (0.6f + 0.5f * rnd(i, 1)), high = 2.8f + 0.8f * rnd(i, 2), side = i % 2 == 0 ? 1 : -1;
            if (g < 0.04f) continue;
            int n = 14;
            for (int j = 0; j < n; j++) { float f = j / (n - 1f) * g; X[j] = side * 0.62f * cos(f * 5.4f + i) + 0.12f * sin(f * 13); Y[j] = -0.25f + (high + 0.25f) * f * (0.35f + 0.65f * left); Z[j] = Math.max(-r - 0.3f, Math.min(r + 0.3f, z0 + lean * f + 0.22f * sin(f * 9 + i))); W[j] = (0.27f - 0.19f * f) * Math.min(1, g * 2) * (j == n - 1 ? 0.2f : 1); }
            for (int j = 1; j < n - 1; j += m.some(10, 0) > 6 ? 2 : 3) { float s = (j + i) % 3 == 0 ? -1 : 1, up = sin(j * 2.3f + i), l = (0.5f + 0.35f * rnd(j, i)) * g; spike(m, X[j] + s * W[j] * 0.6f, Y[j], Z[j], s * l, up * 0.45f * l, cos(j * 1.7f + i) * 0.5f * l, 0.13f * g, ROOT, blend(TTIP, RED, beat)); }
            stem(m, n, 5, ROOT, WOOD, RED, 0.5f * beat * left, t);
        }
        for (int i = 0, c = m.some(12, 8); i < c; i++) { float z = -r + 2 * r * (i + 0.5f) / c, g = ease((t - 2 - 0.7f * Math.abs(z)) / 6f) * left, high = 2.6f + 0.5f * rnd(i, 5); spike(m, (i % 2 == 0 ? 0.25f : -0.25f), high * g - 0.3f, z, (rnd(i, 6) - 0.3f) * 0.7f, (0.75f + 0.55f * rnd(i, 7)) * g, (rnd(i, 8) - 0.5f) * 0.8f, 0.13f * g, ROOT, TTIP); }     // the crest
        for (int i = 0, c = m.some(6, 4); i < c; i++) { float z = -r * 0.85f + 1.7f * r * i / (c - 1f), y = 0.75f + 1.6f * ((i * 0.618f) % 1), o = smooth((t - 6 - i) / 8f); float s = i % 2 == 0 ? 1 : -1; rose(m, s * 0.82f, y, z, s, 0.35f, 0.2f * sin(i), 0.42f * o, o, true, 2, left); }
        for (int i = 0, c = m.some(16, 8); i < c; i++) {                                      // the blood that runs off it
            float k = frac(t * 0.045f + rnd(i, 11)), z = -r + 2 * r * rnd(i, 12), x = (i % 2 == 0 ? 0.78f : -0.78f) + 0.15f * sin(i), y0 = 0.9f + 1.9f * rnd(i, 13), y = y0 - y0 * k * k, s = 0.075f * smooth((t - 8) / 6f) * left * smooth(k * 6);
            if (s > 0.01f) point3(m, x, y, z, 0, 0.30f * (0.4f + k), 0, s, 0, 0.3f, 1, 4, 0.4f, 0xFF5A0410, 0xFFE0202C, 1);
        }
        for (int i = 0, c = m.some(11, 6); i < c; i++) { float z = -r + 2 * r * (i + 0.5f) / c, e = clamp((t - 0.7f * Math.abs(z)) / 14f); if (e > 0 && e < 1) rock(m, (rnd(i, 14) - 0.5f) * 3.2f * e, 2.2f * e * (1 - e), z, 0.26f * (1 - e * e), e * 6 + i, SOIL, CLOD);
            split(m, 0, z, (i % 2 == 0 ? 1 : -1) * (1.3f + rnd(i, 15)), z + rnd(i, 16) - 0.5f, 0.17f, ease((t - 0.7f * Math.abs(z)) / 5f) * left, i + 40, RED, 0.6f * beat); }
    }

    /** Rose Scent: roses open round your feet and breathe out; rose-coloured perfume rolls out in slow rings and winding threads, and petals drift in it. */
    private void scent(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 20) / 20), breath = 0.5f + 0.5f * sin(t * 0.3f);
        for (int i = 0, n = m.some(7, 5); i < n; i++) { float a = i * TAU / n + 0.45f, o = ease((t - 0.3f * i) / 7f), d = 2.5f; rose(m, cos(a) * d, 0.22f, sin(a) * d, cos(a) * 0.5f, 0.9f, sin(a) * 0.5f, (0.40f + 0.03f * breath) * smooth(o * 2), o, i % 3 != 2, 3, left);
            for (int k = 0; k < 2; k++) leaf(m, cos(a) * d, 0.12f, sin(a) * d, cos(a + 1.3f + k * 3.6f) * 0.8f, 0.05f, sin(a + 1.3f + k * 3.6f) * 0.8f, 0.22f * o * left); }
        FlowSoft.floor = 0;
        for (int w = 0; w < 3; w++) {                                                          // the perfume, ring after ring
            float e = clamp((t - 2 - 9 * w) / 30f); if (e <= 0) continue;
            float q = 2.0f + (r - 2.6f) * ease(e), thin = (1 - smooth((e - 0.6f) / 0.4f) * 0.7f) * left;
            for (int o = 0; o < 2; o++) { for (int i = 0; i <= 36; i++) { float a = i * TAU / 36 + w, d = q + 0.35f * sin(a * 7 + t * 0.2f) * (o == 0 ? 1 : -1); m.point(cos(a) * d, 0.2f + o * 0.35f + 0.25f * sin(a * 5 - t * 0.25f + w), sin(a) * d, (o == 0 ? 0.75f : 0.35f) * (0.4f + e), alpha(o == 0 ? 0xFFC82468 : 0xFFFFB0CC, thin * (o == 0 ? 0.65f : 0.55f))); }
                if (o == 0) m.blade(SOFT, false, 0, 0.5f, 0, 1, 0); else m.ribbon(RIBBON, false, 6, -t * 0.04f); }
            for (int i = 0, n = m.some(11 - w, 7); i < n; i++) { float a = i * TAU / n + w * 1.3f + 0.25f * e; FlowSoft.puff(m, cos(a) * (q + 0.3f * sin(i * 2.3f)), 0.4f + 0.5f * e * Math.abs(sin(i * 1.7f + t * 0.12f)), sin(a) * (q + 0.3f * sin(i * 2.3f)), (0.4f + 0.8f * e) * (0.7f + 0.6f * rnd(i, w)), 0xFFB0205C, 0xFFFFC4DA, 0.4f * thin, i + w * 20, t); }
        }
        FlowSoft.floor = FlowSoft.AIR;
        for (int k = 0, n = m.some(8, 5); k < n; k++) {                                        // threads of scent that curl away from the flowers
            float a0 = k * TAU / n + 0.1f, g = ease((t - 3) / 22f);
            for (int o = 0; o < 2; o++) { for (int i = 0; i <= 16; i++) { float f = i / 16f * g, a = a0 + 1.1f * f + 0.22f * sin(f * 9 - t * 0.25f + k), q = 2.2f + (r - 2.4f) * f; m.point(cos(a) * q, 0.55f + 0.9f * f + 0.45f * sin(f * 11 - t * 0.3f + k) * f, sin(a) * q, (o == 0 ? 0.22f : 0.04f) * sin(PI * Math.min(1, 0.08f + i / 17.5f)), alpha(o == 0 ? 0xFFD8306C : 0xFFFFA8C8, left * (o == 0 ? 0.55f : 0.8f) * (1 - 0.5f * f))); } m.ribbon(o == 0 ? SOFT : RIBBON, false, 1.5f, -t * 0.05f); }
        }
        for (int i = 0, n = m.some(34, 14); i < n; i++) { float k = frac(t * 0.012f + rnd(i, 3)), a = i * 2.4f + t * 0.03f, q = 2.0f + (r - 2) * rnd(i, 4) * ease(t / 18f); petal(m, cos(a) * q, 0.2f + 2.0f * k, sin(a) * q, 0.14f * smooth(k * 5) * (1 - smooth((k - 0.8f) / 0.2f)) * left * smooth(t / 6f), t * 0.14f + i, i % 4 != 3); }
    }

    /** Thorn Reflect: a gown of briar winds up round you, a bell of canes that bristles with long quills; now and then it rouses and the quills shoot out. */
    private void dress(MagicMesh m, float t, float dur, float p) {
        float grow = ease(t / 14f), left = 1 - smooth((t - dur + 14) / 14), foot = 0, rouse = span(t, 8, 11, 13, 20) + span(frac(t / 45f) * 45, 30, 33, 34, 42) * (t > 30 ? 1 : 0);
        if (left < 0.04f) return;
        for (int i = 0, c = m.some(9, 7); i < c; i++) {
            float a0 = i * TAU / c, side = i % 2 == 0 ? 1 : -1; int n = 12;
            for (int j = 0; j < n; j++) { float f = j / (n - 1f) * grow, y = 1.22f * f, waist = y < 0.78f ? mix(1.15f, 0.34f, smooth(y / 0.78f)) : mix(0.34f, 0.56f, (y - 0.78f) / 0.44f), a = a0 + side * 1.7f * f + 0.03f * sin(t * 0.1f);
                X[j] = cos(a) * waist * p; Z[j] = sin(a) * waist * p; Y[j] = (foot + y * left) * p; W[j] = p * (0.095f - 0.035f * f) * (j == n - 1 ? 0.3f : 1) * left; }
            stem(m, n, 4, BARK, STRAW, VEIN, 0.55f * rouse, t);
            for (int j = 1; j < n - 1; j += 2) { float a = (float) Math.atan2(Z[j], X[j]) + 0.2f * sin(j * 3 + i), c0 = cos(a), d0 = sin(a), f = j / (n - 1f), l = p * (j < 7 ? 0.38f + 0.16f * rnd(j, i) : j > 8 ? 0.72f : 0.16f) * (1 + 0.9f * rouse) * grow * left; spike(m, X[j], Y[j], Z[j], c0 * l, (j > 8 ? 0.55f : 0.25f) * l, d0 * l, 0.055f * p * left, BARK, PALE); }
        }
        for (int i = 0, c = m.some(12, 8); i < c; i++) { float a = i * TAU / c + 0.2f, g = ease((t - 4) / 10f) * left, q = 1.1f * p; leaf(m, cos(a) * q, (foot + 0.35f) * p, sin(a) * q, cos(a) * 0.35f * p, -0.33f * p, sin(a) * 0.35f * p, 0.17f * p * g); }
        for (int i = 0, c = m.some(6, 4); i < c; i++) { float a = i * TAU / c + 0.7f, o = smooth((t - 8 - i) / 9f), q = (i % 2 == 0 ? 1.08f : 0.66f) * p; rose(m, cos(a) * q, (foot + (i % 2 == 0 ? 0.26f : 0.66f)) * p, sin(a) * q, cos(a), 0.45f, sin(a), 0.25f * p * o, o, false, 2, left); }
        if (rouse > 0.02f) { float e = t < 25 ? (t - 8) / 14f : (frac(t / 45f) * 45 - 30) / 12f; m.wave(0, foot + 0.15f, 0, 0, 1, 0, 2.2f * p, clamp(e), 0xFFD8F0A0); }
    }

    /** Briar Leap, the throw: a thick vine whips out of the hand with a claw of three hooks, bites, and then coils like a spring as it hauls. */
    private void grapple(MagicMesh m, float t, float dur, float len, float p) {
        float go = ease(t / 6f), x = len * go, haul = smooth((t - 6) / 8f), left = 1 - smooth((t - dur + 8) / 8);
        if (left < 0.04f) return;
        int n = 38; float turns = Math.max(3, len * 0.45f), coil = 1.25f * p * haul * left;
        for (int i = 0; i < n; i++) { float f = i / (n - 1f), w = sin(PI * f), a = f * turns * TAU - t * 0.7f, sag = 2.2f * p * w * (1 - go) + 2.6f * p * w * (1 - haul * 0.55f);
            X[i] = 0.6f + f * (x - 0.6f); Y[i] = -0.45f * (1 - f) + sag + coil * cos(a) * Math.min(1, w * 3); Z[i] = 0.8f * (1 - f) * (1 - f) + 1.8f * p * w * (1 - haul * 0.5f) + coil * sin(a) * Math.min(1, w * 3); W[i] = p * 0.4f * left * Math.min(1, 0.3f + f * 4); }
        cane(m, n, 0.95f * p * left, 8, 2, 0.6f * haul * left, t, false);
        float open = 1 - 0.65f * smooth((t - 5) / 3f), k = 2.8f * p * left * (0.5f + 0.5f * go);
        for (int i = 0; i < 3; i++) { float a = i * TAU / 3 - PI / 2, uy = -sin(a), uz = cos(a), ox = x + 0.55f * k;       // the claw: out and forward, then the points turn in
            spike(m, x - 0.15f * k, 0, 0, 0.8f * k, uy * (0.35f + 0.65f * open) * k, uz * (0.35f + 0.65f * open) * k, 0.20f * k, BARK, STRAW);
            spike(m, ox, uy * (0.3f + 0.55f * open) * k, uz * (0.3f + 0.55f * open) * k, 0.65f * k, -uy * 0.55f * (1 - open * 0.6f) * k, -uz * 0.55f * (1 - open * 0.6f) * k, 0.14f * k, BARK, PALE); }
        m.wave(x, 0, 0, 1, 0, 0, 1.9f * p, clamp((t - 6) / 8f), 0xFFD8F0A0);
        slivers(m, x, 0, 0, 1.8f * p, (t - 6) / 10f, 12, 4, false);
        slivers(m, 1.8f, -0.4f, 0.5f, 1.2f * p, t / 7f, 8, 14, false);
        for (int i = 0; i < 5; i++) { float f = frac(t * 0.06f + i / 5f); leaf(m, 0.8f + f * x * 0.9f, -0.3f - 0.9f * f * (1 - f) + 0.7f * sin(i * 2.4f), 0.7f * cos(i * 2.4f), 0.2f, 0.25f * sin(t * 0.3f + i), 0.22f, 0.12f * haul * left); }
    }

    /** Briar Leap, the landing: the ground is driven through with long pale spikes that burst out all round like an urchin, and a ring of dirt. */
    private void land(MagicMesh m, float t, float dur, float r) {
        float out = ease(t / 3.5f), left = 1 - smooth((t - dur + 7) / 7), s = r / 3.2f;
        m.light(0, 0.6f, 0, 2.4f * s, VEIN, clamp(1 - t / 8f));
        for (int ring = 0; ring < 3; ring++) for (int i = 0, n = m.some(ring == 0 ? 12 : ring == 1 ? 10 : 7, 6); i < n; i++) {
            float a = i * TAU / n + ring * 0.33f, c = cos(a), d = sin(a), from = s * (ring == 0 ? 2.0f : ring == 1 ? 1.4f : 0.9f), tilt = ring == 0 ? 1.7f : ring == 1 ? 0.6f : 0.25f, l = s * (1.55f + 0.2f * ring) * (0.75f + 0.35f * rnd(i, ring)) * out * left;
            spike(m, c * from * out, 0, d * from * out, c * l * (ring == 0 ? 0.6f : 0.95f), l * tilt * 0.75f, d * l * (ring == 0 ? 0.6f : 0.95f), 0.28f * s * left * (1 - 0.12f * ring), BARK, PALE);
        }
        for (int i = 0, n = m.some(10, 6); i < n; i++) { float a = i * TAU / n + 0.15f; split(m, 0, 0, cos(a) * r * 1.05f, sin(a) * r * 1.05f, 0.17f * s, out * left, i + 70, VEIN, clamp(1 - t / 9f));
            float e = clamp(t / 14f), d = r * (0.5f + 0.6f * ease(e)); rock(m, cos(a + 0.3f) * d, Math.max(0.05f, 3.2f * e * (1 - e) * (0.5f + rnd(i, 2))), sin(a + 0.3f) * d, 0.24f * s * left, a + e * 7, SOIL, CLOD); }
        m.wave(0, 0.2f, 0, 0, 1, 0, r * 1.25f, clamp(t / 10f), 0xFFD8F0A0);
    }

    /** Briar Garden: the approved thicket (great loops that cross into a hedge, runners, blue roses that open one by one) with rose bushes standing inside it. */
    private void garden(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 9) / 9), s = 0.42f + 0.15f * r; if (left <= 0.03f) return; int c = m.some(8, 6), n = 15;
        for (int i = 0; i < c; i++) {                                                           // the loops of the hedge
            float a0 = i * TAU / c, g = ease((t - 0.4f * i) / 10) * left, wide = TAU / c * (1.55f + 0.4f * rnd(i, 1)), high = s * (1.65f + 0.75f * rnd(i, 2)), side = i % 2 == 0 ? 1 : -1; if (g < 0.05f) continue;
            for (int j = 0; j < n; j++) { float f = j / (n - 1f) * g, a = a0 + side * wide * (f + 0.30f * sin(f * TAU)), q = r * 0.98f + 0.22f * s * cos(f * PI) * side; X[j] = cos(a) * q; Z[j] = sin(a) * q; Y[j] = -0.30f * s + (high + 0.30f * s) * (float) Math.pow(clamp(sin(PI * f)), 0.85f) * (1 + 0.03f * sin(t * 0.12f + i)); W[j] = s * 0.20f * (1 - 0.35f * f) * (j == n - 1 ? 0.25f : 1) * Math.min(1, g * 2); }
            cane(m, n, 0.46f * s, i, 2, 0, t, false);
        }
        for (int i = 0, k = m.some(8, 5); i < k; i++) {                                          // the roses on the hedge
            float a = (i + 0.35f) * TAU / k, y = s * (0.55f + 1.05f * (i * 0.618f % 1)), q = r, o = smooth((t - 9 - 1.4f * i) / 9); rose(m, cos(a) * q, y, sin(a) * q, cos(a) * (i % 3 == 0 ? -0.6f : 0.9f), 0.65f, sin(a) * (i % 3 == 0 ? -0.6f : 0.9f), 0.50f * s * smooth(o * 2.5f), o, false, i % 2 == 0 ? 3 : 2, left);
        }
        for (int i = 0, k = m.some(6, 4); i < k; i++) {                                          // bushes inside
            float a = i * 2.39996f + 0.9f, d = r * (0.28f + 0.46f * i / k), g = ease((t - 6 - i) / 10f) * left, x = cos(a) * d, z = sin(a) * d, high = 0.8f + 0.55f * rnd(i, 4);
            if (g < 0.05f) continue;
            for (int b = 0; b < 2; b++) { int q = 8; for (int j = 0; j < q; j++) { float f = j / (q - 1f) * g, o = 0.7f * sin(f * 2.2f) * (b == 0 ? 1 : -1); X[j] = x + cos(a + 1.4f) * o; Z[j] = z + sin(a + 1.4f) * o; Y[j] = -0.1f + high * sin(f * 2.1f) * (b == 0 ? 1 : 0.7f); W[j] = 0.11f * (1 - 0.6f * f); } cane(m, q, 0.30f, i + b * 5, 2, 0, t, false); }
            float o = smooth((t - 12 - i) / 9f); rose(m, x + cos(a + 1.4f) * 0.55f, high, z + sin(a + 1.4f) * 0.55f, -cos(a) * 0.4f, 1, -sin(a) * 0.4f, 0.52f * o, o, false, 2, left);
        }
        for (int i = 0, k = m.some(12, 5); i < k; i++) { float f = frac(t * 0.011f + rnd(i, 3)), a = i * 2.4f + 1.4f * f, q = r * (0.95f - 0.6f * f * rnd(i, 4)); petal(m, cos(a) * q, s * (1.7f - 1.62f * f) + 0.1f * s * sin(t * 0.2f + i), sin(a) * q, 0.11f * s * smooth(f * 8) * (1 - smooth((f - 0.9f) / 0.1f)) * smooth((t - 14) / 6) * left, t * 0.16f + i, false); }
    }

    /** The start of the hunt, round the caster's feet: the blade comes apart into thick vines that whirl out round them. */
    private void unsheathe(MagicMesh m, float t) {
        if (t >= 22) return;
        for (int i = 0, c = m.some(3, 3); i < c; i++) {
            float a0 = i * TAU / c, head = ease(t / 11f), tail = smooth((t - 9) / 12f); int n = 12;
            if (head - tail < 0.05f) continue;
            for (int j = 0; j < n; j++) { float f = mix(tail, head, j / (n - 1f)), a = a0 + f * 4.4f, q = 0.6f + 1.7f * f; X[j] = cos(a) * q; Z[j] = sin(a) * q; Y[j] = 0.2f + 0.95f * sin(f * PI) * (0.7f + 0.3f * (i % 2)); W[j] = 0.13f * (1 - 0.6f * f) * sin(PI * (0.08f + 0.84f * j / (n - 1f))) + 0.01f; }
            cane(m, n, 0.36f, i * 7, 3, 0.4f, t, false);
        }
        slivers(m, 0, 1.0f, 0, 2.0f, t / 9f, 8, 21, false);
    }

    /** Corpse-Hunting Briar Tree, the hunt: the vines unwind round the caster, then two of them race over the ground, weaving, and rear up at the prey with hooked jaws of thorn. */
    private void hunt(MagicMesh m, float t, float dur, float len, float p) {
        float go = clamp(t / Math.max(6, Math.min(15, len / 1.3f))), left = 1 - smooth((t - dur + 12) / 12), x = len * go, tail = Math.max(0, len - 5) * smooth((t - 24) / 12f);
        unsheathe(m, t);
        if (left < 0.04f) return;
        for (int k = 0; k < 2; k++) {
            int n = 30; float side = k == 0 ? 1 : -1;
            for (int i = 0; i < n; i++) { float f = i / (n - 1f), at = mix(tail, x, f), rear = clamp((at - (len - 3.2f)) / 3.2f), wave = sin(at * 1.0f - t * 0.55f + k * PI);
                X[i] = at; Z[i] = side * (1.2f + 0.9f * wave * side) * (1 - rear) + side * 2.6f * rear * (1 - rear * 0.55f) + side * 0.25f; Y[i] = 0.2f + 0.7f * Math.max(0, sin(at * 1.1f - t * 0.6f + k)) * (1 - rear) + 3.4f * rear * rear * left; W[i] = (0.11f + 0.14f * f) * left; }
            cane(m, n, 0.56f * left, k * 11, 2, 0.45f * left, t, false);
            float hx = X[n - 1], hy = Y[n - 1], hz = Z[n - 1], bite = smooth((go - 0.75f) * 4);
            spike(m, hx, hy, hz, 1.2f, 0.1f * side, -0.45f * side, 0.27f * left, BARK, PALE);
            for (int j = -1; j <= 1; j += 2) spike(m, hx - 0.1f, hy, hz, 0.75f, j * (0.9f - 0.45f * bite), -0.55f * side * bite, 0.17f * left, BARK, PALE);
            m.halo(hx, hy, hz, 0.3f, 0.7f, alpha(VEIN, 0.5f * left));
        }
        for (int i = 0, n = m.some(8, 5); i < n; i++) { float f = i / (n - 1f), at = len * f, e = clamp((t - f * 12) / 12f); if (e > 0 && e < 1 && at > 1.5f) rock(m, at, 1.3f * e * (1 - e), (i % 2 == 0 ? 1 : -1) * (0.5f + e), 0.2f * (1 - e), e * 6 + i, SOIL, CLOD); }
    }

    /** Corpse-Hunting Briar Tree, the tree: vines crawl in from all sides, then a twisted trunk of thick canes tears up through the middle and throws its thorned crown wide, blue roses opening in it. */
    private void tree(MagicMesh m, float t, float dur, float r) {
        float s = r / 3, sink = smooth((t - 82) / (dur - 82)), up = ease((t - 19) / 9f), grow = up * (1 - 0.9f * sink), left = 1 - sink, in = ease(t / 17f);
        for (int i = 0, c = m.some(3, 3); i < c; i++) {                                        // the hunters converge
            float a = i * TAU / c + 0.5f, head = in, tail = smooth((t - 18) / 12f); int n = 12;
            if (head - tail < 0.05f) continue;
            for (int j = 0; j < n; j++) { float f = mix(tail, head, j / (n - 1f)), q = r * 1.7f * (1 - f) + 0.3f * s, b = a + 0.55f * sin(f * 6 + i) * (1 - f) + 0.8f * f * f; X[j] = cos(b) * q; Z[j] = sin(b) * q; Y[j] = 0.12f + 0.25f * Math.abs(sin(f * 9 + i)); W[j] = s * 0.11f * (0.4f + 0.6f * j / (n - 1f)); }
            cane(m, n, 0.34f * s, i * 5, 3, 0, t, false);
            split(m, cos(a) * r * 1.3f, sin(a) * r * 1.3f, 0, 0, 0.2f * s, smooth((t - 8) / 10f) * left, i + 9, VEIN, clamp(1 - (t - 18) / 16f) * smooth((t - 14) / 4f));
        }
        if (grow < 0.03f) return;
        m.light(0, 1.5f * s, 0, 3.2f * s, VEIN, clamp(1 - (t - 19) / 16f) * up);
        for (int i = 0, c = m.some(5, 4); i < c; i++) {
            float a0 = i * TAU / c, far = r * (0.95f + 0.45f * rnd(i, 1)), top = s * (4.4f + 1.1f * rnd(i, 2)), swing = 0.12f * sin(t * 0.16f + i) * s; int n = 13;
            for (int j = 0; j < n; j++) { float f = j / (n - 1f) * grow, trunk = smooth(f / 0.42f), arch = clamp((f - 0.46f) / 0.54f), a = a0 + 3.6f * Math.min(f, 0.55f), q = s * (1.15f - 0.65f * trunk) + far * arch * (1.25f - 0.25f * arch); X[j] = cos(a) * q; Z[j] = sin(a) * q; Y[j] = -0.2f + top * (f < 0.46f ? f / 0.46f * 0.80f : 0.80f + 0.34f * sin(arch * 2.2f) - 0.20f * arch * arch) + swing * arch; W[j] = s * 0.36f * (1 - 0.80f * f) * (j == n - 1 ? 0.15f : 1) * Math.min(1, grow * 3) * (1 - 0.5f * sink); }
            float ex = X[n - 1], ey = Y[n - 1], ez = Z[n - 1], bx = X[n * 3 / 4], by = Y[n * 3 / 4], bz = Z[n * 3 / 4];
            cane(m, n, 0.68f * s, i * 4, 2, 0, t, false);
            float o = smooth((t - 29 - i) / 9f); if (up > 0.6f) { rose(m, bx, by + 0.18f * s, bz, bx * 0.5f, s, bz * 0.5f, 0.85f * s * o, o, false, 2, left); if (i % 2 == 0) leaf(m, ex, ey, ez, ex * 0.3f, -0.1f, ez * 0.3f, 0.2f * s * left); }
        }
        for (int i = 0, c = m.some(3, 2); i < c; i++) {                                        // low boughs that rake outward, hooked
            float a = i * TAU / c + 1.1f, g = ease((t - 23 - i) / 9f) * left, far = r * (1.25f + 0.25f * rnd(i, 12)); int n = 11; if (g < 0.05f) continue;
            for (int j = 0; j < n; j++) { float f = j / (n - 1f) * g, b = a + 0.9f * f * f; X[j] = cos(b) * (0.4f * s + far * f); Z[j] = sin(b) * (0.4f * s + far * f); Y[j] = s * (1.6f + 0.35f * (i % 2) + 0.9f * sin(f * 3.6f) - 0.2f * f); W[j] = s * 0.17f * (1 - 0.75f * f) * (j == n - 1 ? 0.2f : 1); }
            cane(m, n, 0.55f * s, i * 7 + 2, 3, 0, t, false);
            if (g > 0.6f && i == 0) rose(m, X[n - 1], Y[n - 1] + 0.1f, Z[n - 1], cos(a), 1, sin(a), 0.45f * s * smooth((t - 33 - i) / 9f), 1, false, 2, left);
        }
        float e = clamp((t - 19) / 18f);
        for (int i = 0, k = m.some(7, 5); i < k; i++) { float a = i * TAU / k + 0.2f, d = s * (0.8f + 1.8f * ease(e)); if (e > 0 && e < 1) rock(m, cos(a) * d, Math.max(0.05f, 4.5f * e * (1 - e) * (0.4f + rnd(i, 5))) * s, sin(a) * d, 0.30f * s * (1 - e * e), a + e * 8, SOIL, CLOD);
            float g = ease((t - 20) / 5f) * left; spike(m, cos(a) * r * 0.55f, -0.1f, sin(a) * r * 0.55f, cos(a) * 0.45f * g * s, 1.2f * g * s * (0.6f + rnd(i, 6)), sin(a) * 0.45f * g * s, 0.17f * g * s, BARK, PALE); }
        m.wave(0, 0.2f, 0, 0, 1, 0, r * 1.6f, clamp((t - 20) / 12f), 0xFFD8F0A0);
        for (int i = 0, k = m.some(9, 6); i < k; i++) { float g = clamp((t - 36) / 60f), a = i * 2.4f + g * 2, d = s * (0.5f + 2.4f * rnd(i, 7)), y = s * (4.0f + rnd(i, 8)) - 5.2f * s * g * (0.6f + 0.6f * rnd(i, 9)); petal(m, cos(a) * d, Math.max(0.05f, y), sin(a) * d, 0.14f * s * smooth(g * 8) * (1 - smooth((g - 0.85f) / 0.15f)), t * 0.25f + i, false); }
    }

    /** Queen of Briars: a ring of natural mana where real roses open, briar winds into a gown of petals, red on her left and blue on her right, two great rose canes rise behind her shoulders, with a crown of thorns and a whip. +x is forward. */
    private void queen(MagicMesh m, float t, float dur, float p) {
        float left = 1 - smooth((t - dur + 20) / 20), grow = ease((t - 2) / 16f), show = 1 - smooth((t - 36) / 16f);
        if (left < 0.04f) return;
        if (show > 0.02f) {                                                                      // the mana array and the roses it makes
            float d = ease(t / 10f);
            m.sigil(SIGIL_NATURE, 0, 0.05f, 0, 0, 1, 0, 3.4f * d, t * 0.02f, 0.02f, clamp(t / 12f), 1 - show, alpha(0xFF2E9E3C, 0.95f), alpha(GOLD, 0.95f));
            m.light(0, 0.6f, 0, 2.4f, 0xFF9CF06A, show * clamp(t / 4f) * 0.7f);
            for (int i = 0, n = m.some(8, 6); i < n; i++) { float a = i * TAU / n + 0.3f, o = smooth((t - 4 - 0.8f * i) / 9f), x = cos(a) * 2.6f, z = sin(a) * 2.6f; boolean red = z < 0; rose(m, x, 0.2f, z, x * 0.2f, 1, z * 0.2f, 0.55f * o, o, red, 2, show); leaf(m, x, 0.1f, z, -x * 0.25f, 0.05f, -z * 0.25f, 0.2f * o * show); }
            for (int i = 0; i < 2; i++) { int n = 14; float head = ease(t / 18f), tail = smooth((t - 16) / 18f); if (head - tail < 0.05f) continue;
                for (int j = 0; j < n; j++) { float f = mix(tail, head, j / (n - 1f)), a = i * PI + f * 9; X[j] = cos(a) * (2.4f - 1.5f * f); Z[j] = sin(a) * (2.4f - 1.5f * f); Y[j] = 2.3f * f; W[j] = 0.09f * sin(PI * (0.1f + 0.8f * j / (n - 1f))); } cane(m, n, 0.28f, i * 9, 2, 0.6f, t, true); }
        }
        for (int layer = 0; layer < 3; layer++) {                                                // the gown: three rounds of pointed petals from the waist, the lowest trailing behind
            int c = layer == 0 ? 11 : layer == 1 ? 9 : 8;
            for (int i = 0; i < c; i++) {
                float a = i * TAU / c + layer * 0.33f + 0.1f, back = 0.5f - 0.5f * cos(a); boolean red = sin(a) < 0; int deep = red ? 0xFF3A020E : 0xFF081448, mid = red ? 0xFFB40E2E : 0xFF1E50D0, tip = red ? 0xFFFF7A84 : 0xFFA8D8FF;
                for (int v = 0; v <= 3; v++) for (int u = -1; u <= 1; u++) { float f = v / 3f, edge = u == 0 ? 0 : 1, b = a + u * PI / c * (v == 0 ? 0.7f : v == 1 ? 1.3f : v == 2 ? 1.25f : 0.2f),
                        low = layer == 0 ? 0.62f : layer == 1 ? 0.78f : 0.92f, q = (layer == 0 ? 0.36f + 0.62f * f * f + 0.7f * back * back * f * f : layer == 1 ? 0.37f + 0.40f * f * f : 0.38f + 0.22f * f * f) + 0.05f * edge * f + (v == 3 && u == 0 ? 0.14f : 0),
                        y = 1.02f - (1.02f - (layer == 0 ? 0.06f : layer == 1 ? 0.40f : 0.66f)) * f + edge * f * 0.16f + (v == 3 && u == 0 ? 0.05f : 0) + 0.012f * sin(t * 0.14f + i) * f;
                    m.node(cos(b) * q * grow * p, y * p, sin(b) * q * grow * p, 0.4f, 0.4f, v == 0 ? deep : u != 0 ? blend(deep, mid, 0.25f + 0.2f * v * low) : blend(mid, tip, v == 3 ? 1 : v == 2 ? 0.3f * low : 0)); }
                m.net(MOON, false, 3);
            }
        }
        for (int i = 0, c = m.some(7, 6); i < c; i++) {                                         // canes that run down the gown and out along the ground
            float a0 = (i + 0.5f) * TAU / c, back = 0.5f - 0.5f * cos(a0); int n = 9; boolean red = sin(a0) < 0;
            for (int j = 0; j < n; j++) { float f = j / (n - 1f) * grow, q = 0.36f + 0.95f * f * f + 0.9f * back * back * f * f * f, a = a0 + 0.45f * sin(f * 4 + i) * (i % 2 == 0 ? 1 : -1); X[j] = cos(a) * q * p; Z[j] = sin(a) * Math.min(q, 1.3f) * p; Y[j] = Math.max(0.06f, 1.0f - 1.15f * f) * p; W[j] = p * (0.04f + 0.012f * f) * left; }
            stem(m, n, 4, TBARK, TLIT, LEAFL, 0, t);
            for (int j = 3; j < n - 1; j += 2) spike(m, X[j], Y[j], Z[j], X[j] * 0.15f, 0.14f, Z[j] * 0.15f, 0.035f * left, TROOT, TTIP);
            float o = smooth((t - 10 - i * 0.6f) / 10f);
            rose(m, X[n - 1], Y[n - 1] + 0.08f, Z[n - 1], X[n - 1], 0.75f, Z[n - 1], (i % 2 == 0 ? 0.25f : 0.19f) * o * p, o, red, 2, left);
        }
        for (int i = 0; i < 2; i++) {                                                            // waist and breast
            int n = 15; float y = i == 0 ? 0.98f : 1.33f, q = i == 0 ? 0.36f : 0.37f;
            for (int j = 0; j < n; j++) { float a = TAU * j / (n - 1f) * grow + i; X[j] = cos(a) * q * p; Z[j] = sin(a) * q * p; Y[j] = (y + 0.05f * sin(a * 3 + i)) * p; W[j] = 0.04f * p * left; }
            cane(m, n, 0.13f * p * left, i + 40, 2, 0, t, true);
        }
        for (int i = -1; i <= 1; i += 2) {                                                      // two great canes curl up behind her shoulders, red on the left, blue on the right
            int n = 14; float g = ease((t - 8) / 16f) * left; if (g < 0.05f) continue;
            for (int j = 0; j < n; j++) { float f = j / (n - 1f) * g, curl = f * f * 4.2f; X[j] = (-0.25f - 0.55f * sin(f * 2.2f)) * p; Z[j] = i * (0.2f + 1.25f * sin(f * 2.0f) - 0.35f * (1 - cos(curl)) * f) * p; Y[j] = (0.55f + 2.3f * sin(f * 1.75f) - 0.45f * sin(curl) * f * f + 0.03f * sin(t * 0.11f + i)) * p; W[j] = (0.11f - 0.075f * f) * p * g; }
            cane(m, n, 0.36f * p * g, i + 8, 2, 0, t, true);
            rose(m, X[n - 1], Y[n - 1], Z[n - 1], 0.3f, 0.3f, i, 0.34f * p * g, g, i < 0, 2, left); rose(m, X[n / 2] + 0.05f, Y[n / 2], Z[n / 2] * 1.05f, -0.6f, 0.3f, i, 0.22f * p * g, g, i < 0, 2, left);
        }
        for (int i = -1; i <= 1; i += 2) { float o = smooth((t - 14) / 9f); rose(m, 0.05f, 1.37f * p, i * 0.42f * p, 0.2f, 0.7f, i, 0.19f * o * p, o, i < 0, 2, left); }     // the shoulders
        float crown = smooth((t - 12) / 10f) * left;                                            // the crown
        if (crown > 0.03f) {
            float y = 1.93f * p + 0.5f * (1 - smooth((t - 12) / 14f)); int n = 15;
            for (int j = 0; j < n; j++) { float a = TAU * j / (n - 1f); X[j] = cos(a) * 0.34f * p; Z[j] = sin(a) * 0.34f * p; Y[j] = y + 0.03f * sin(a * 4); W[j] = 0.035f * crown; }
            stem(m, n, 4, TBARK, TLIT, LEAFL, 0, t);
            for (int i = 0; i < 9; i++) { float a = i * TAU / 9, c = cos(a), d = sin(a), h = (i == 0 ? 0.42f : i % 2 == 0 ? 0.28f : 0.18f) * crown; spike(m, c * 0.34f * p, y, d * 0.34f * p, c * h * 0.35f, h, d * h * 0.35f, 0.045f * crown, TROOT, TTIP); }
            rose(m, 0.34f * p, y + 0.03f, 0, 1, 0.3f, 0, 0.13f * crown, 1, true, 2, 1);
        }
        {                                                                                        // the whip in her right hand, lying in a curl beside her
            int n = 26; float g = ease((t - 16) / 14f);
            if (g > 0.05f) { for (int j = 0; j < n; j++) { float f = j / (n - 1f) * g, a = f * 8.5f - t * 0.05f, q = 0.15f + 0.75f * f; X[j] = 0.45f + 0.5f * f + cos(a) * q * 0.55f; Z[j] = 0.55f + 0.55f * f + sin(a) * q * 0.45f; Y[j] = mix(1.0f, 0.18f, smooth(f * 1.5f)) + 0.35f * Math.max(0, sin(a)) * f; W[j] = (0.055f - 0.030f * f) * left; }
                cane(m, n, 0.17f * left, 60, 2, 0, t, true); rose(m, X[n - 1], Y[n - 1], Z[n - 1], 0, 1, 0, 0.17f * g, 1, true, 2, left); }
        }
        for (int i = 0, k = m.some(10, 5); i < k; i++) { float f = frac(t * 0.012f + rnd(i, 3)), a = i * 2.4f + t * 0.015f, q = 0.9f + 1.1f * rnd(i, 4); petal(m, cos(a) * q, 1.55f - 1.5f * f, sin(a) * q, 0.09f * smooth(f * 6) * (1 - smooth((f - 0.85f) / 0.15f)) * left * smooth((t - 10) / 8f), t * 0.12f + i, sin(a) < 0); }
    }

    /** The Queen's lash: a flat sweeping stroke of dark briar full of red roses that comes round from the left and cuts across the prey. */
    private void redLash(MagicMesh m, float t, float dur, float len, float p) {
        float go = ease(t / 8f), h = clamp((t - 9) / (dur - 9f)), left = 1 - smooth(h);
        int n = 30; float tail = smooth((t - 9) / 11f);
        for (int i = 0; i < n; i++) { float f = mix(tail, go, i / (n - 1f)), w = sin(PI * f);
            X[i] = 0.55f + f * (len - 0.55f) + 0.5f * w; Z[i] = -3.6f * p * sin(PI * f) * (1 - 0.35f * h) + 0.55f * (1 - f); Y[i] = -0.45f * (1 - f) + (1.7f * w + 0.4f * sin(TAU * f)) * p * (1 - 0.5f * h); W[i] = p * 0.20f * (1 - 0.3f * f) * left + 0.003f; }
        cane(m, n, 0.52f * p * left, 17, 1, 0.3f * left, t, true);
        for (int i = 0; i < 5; i++) { float f = 0.2f + 0.19f * i, q = (f - tail) / Math.max(0.01f, go - tail); if (q < 0.02f || q > 0.98f) continue; int j = (int) (q * (n - 1)); rose(m, X[j], Y[j] + 0.15f, Z[j], -0.6f, 0.6f, Z[j] > 0 ? 1 : -1, 0.55f * p * left, 0.6f + 0.4f * go, true, 2, 1); }
        for (int i = 0; i < 9; i++) { float f = go - 0.05f * i; if (f < 0.1f) break; float x = 0.55f + f * (len - 0.55f) + 0.5f * sin(PI * f); petal(m, x, 0.5f * p * sin(TAU * f) - 0.1f - 1.2f * h * h + 0.3f * sin(i * 2.3f), -3.0f * p * sin(PI * f) + 0.4f * cos(i * 1.9f), 0.15f * p * left, t * 0.4f + i, true); }
        float hit = span(t, 7, 8.5f, 10, 16);
        if (hit > 0) { m.light(len, 0, 0, 1.4f * p, RED, hit); m.sprite(SPARK, true, len, 0, 0, 2.0f * p * hit, 0.8f, alpha(0xFFFFD8D8, hit)); }
        float cut = ease((t - 7.5f) / 4f);                                                       // the cut it leaves: one long slash
        if (cut > 0 && left > 0) { for (int i = 0; i <= 10; i++) { float f = i / 10f * cut - 0.5f; m.point(len, -f * 2.2f * p, f * 2.4f * p, 0.20f * p * sin(PI * (i / 10f)) * left + 0.003f, blend(WINE, 0xFFFF9AA0, i / 10f)); } m.ribbon(RIBBON, false, 1, 0); }
        for (int i = 0; i < 8; i++) { float e = clamp((t - 8) / 12f), a = i * 2.4f, d = 1.8f * p * ease(e); if (e > 0 && e < 1) petal(m, len + 0.3f * cos(a * 3), sin(a) * d - 1.4f * e * e, cos(a) * d, 0.17f * p * (1 - e * e), t * 0.5f + i, true); }
    }

    /** Rose Garden Bloom: a wave runs out and the land turns to wilderness behind it: bramble mounds, giant red roses on tall stalks, great arches at the rim. */
    private void wilderness(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 20) / 20), run = ease(t / 26f), beat = frac(t / 20f);
        if (left < 0.04f) return;
        m.wave(0, 0.3f, 0, 0, 1, 0, r * 1.1f, clamp(t / 30f), 0xFF9CF06A);
        if (t > 20 && left > 0.5f) m.wave(0, 0.12f, 0, 0, 1, 0, r, beat, 0xFFFF5C6E);
        for (int i = 0, k = m.some(7, 5); i < k; i++) {                                        // the giant roses
            float a = i * TAU / k + 0.45f, d = r * (i % 2 == 0 ? 0.66f : 0.45f), g = ease((t - 6 - d) / 16f) * left, x = cos(a) * d, z = sin(a) * d, high = 2.4f + 1.4f * rnd(i, 1);
            if (g < 0.05f) continue;
            int n = 9; for (int j = 0; j < n; j++) { float f = j / (n - 1f); X[j] = x + 0.35f * sin(f * 4 + i) * (1 - f); Z[j] = z + 0.35f * cos(f * 3 + i) * (1 - f); Y[j] = high * f * g - 0.1f; W[j] = 0.15f * (1 - 0.45f * f) * Math.min(1, g * 2); }
            cane(m, n, 0.36f * g, i * 3, 3, 0, t, true);
            for (int j = 2; j < 7; j += 3) leaf(m, X[j], Y[j], Z[j], cos(a + j) * 0.8f, 0.2f, sin(a + j) * 0.8f, 0.3f * g);
            float o = smooth((t - 16 - d) / 18f); rose(m, x, high * g, z, -cos(a) * 0.55f, 1, -sin(a) * 0.55f, 1.05f * smooth(g * 1.5f) * (1 + 0.03f * sin(t * 0.2f + i)), o, true, 3, left);
        }
        for (int i = 0, k = m.some(8, 6); i < k; i++) {                                         // great arches of briar round the rim
            float a0 = i * TAU / k, g = ease((t - 16 - i * 0.8f) / 14f) * left, high = 2.0f + 1.3f * rnd(i, 2); int n = 10;
            if (g < 0.05f) continue;
            for (int j = 0; j < n; j++) { float f = j / (n - 1f) * g, a = a0 + TAU / k * 1.5f * f, q = r * (0.97f + 0.05f * sin(f * 6 + i)); X[j] = cos(a) * q; Z[j] = sin(a) * q; Y[j] = -0.3f + (high + 0.3f) * (float) Math.pow(clamp(sin(PI * f)), 0.8); W[j] = 0.20f * (1 - 0.45f * f) * (j == n - 1 ? 0.3f : 1); }
            cane(m, n, 0.52f, i + 20, 2, 0, t, true);
        }
        for (int i = 0, k = m.some(11, 7); i < k; i++) {                                        // the bramble mounds with their wild roses
            float a = i * 2.39996f, d = r * (float) Math.sqrt((i + 1.0f) / (k + 1.5f)) * 0.92f, g = ease((t - d * 2.4f) / 8f) * left, x = cos(a) * d, z = sin(a) * d; int n = 7;
            if (g < 0.05f) continue;
            for (int b = 0; b < 1 + i % 2; b++) { float a1 = a + b * 1.9f; for (int j = 0; j < n; j++) { float f = j / (n - 1f); X[j] = x + cos(a1) * (f - 0.5f) * 1.6f * g; Z[j] = z + sin(a1) * (f - 0.5f) * 1.6f * g; Y[j] = -0.08f + (0.55f + 0.35f * b) * sin(PI * f) * g; W[j] = 0.08f * g; } cane(m, n, 0.28f * g, i + b, 2, 0, t, true); }
            wildRose(m, x, 0.85f * g, z, sin(i), 1.4f, cos(i), 0.26f * g, WINE, RED);
        }
        for (int i = 0, k = m.some(30, 12); i < k; i++) { float f = frac(t * 0.009f + rnd(i, 3)), a = i * 2.4f + t * 0.008f, q = r * (float) Math.sqrt(rnd(i, 4)) * run, s = smooth(f * 5) * (1 - smooth((f - 0.8f) / 0.2f)) * left * smooth((t - 14) / 10f);
            if (i % 3 == 0) m.sprite(SPARK, true, cos(a) * q, 0.3f + 3.5f * f, sin(a) * q, 0.24f * s, 0, alpha(i % 2 == 0 ? GOLD : 0xFF9CF06A, s)); else petal(m, cos(a) * q, 0.3f + 4.0f * f, sin(a) * q, 0.17f * s, t * 0.12f + i, true); }
    }

    /** Blue Rose Paradise: two magic circles, one inside the other, turning against each other; briars grow up out of both, blue roses open, and the curse is drawn out of the air into them. */
    private void paradise(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 12) / 12), in = r * 0.52f, draw = clamp(t / 10f);
        m.sigil(SIGIL_THORN, 0, 0.07f, 0, 0, 1, 0, r * 1.04f, t * 0.018f, 0.015f, draw, smooth((t - dur + 10) / 10), 0xFF2A6CE8, 0x003FA0FF);
        m.sigil(SIGIL_HEAVEN, 0, 0.10f, 0, 0, 1, 0, in * 1.05f, -t * 0.035f, 0.015f, clamp((t - 2) / 10f), smooth((t - dur + 10) / 10), 0xFF66C8FF, 0xFFBCE8FF);
        m.wave(0, 0.2f, 0, 0, 1, 0, r, clamp(t / 12f), 0xFF5AA8FF);
        for (int ring = 0; ring < 2; ring++) {
            float q = ring == 0 ? r : in; int c = m.some(ring == 0 ? 8 : 5, ring == 0 ? 6 : 4);
            for (int i = 0; i < c; i++) {                                                        // the briars stand on the circle and bend with its turning
                float a0 = i * TAU / c + ring * 0.6f, way = ring == 0 ? 1 : -1, g = ease((t - 3 - i * 0.5f - ring * 3) / 11f) * left, high = ring == 0 ? 2.0f : 2.7f, lean = ring == 0 ? 0.25f : 0.5f; int n = 12;
                if (g < 0.05f) continue;
                for (int j = 0; j < n; j++) { float f = j / (n - 1f) * g, a = a0 + way * TAU / c * 1.25f * f, d = q * (1 - lean * f * f) + 0.16f * sin(f * 8 + i); X[j] = cos(a) * d; Z[j] = sin(a) * d; Y[j] = -0.15f + high * sin(f * 2.0f) + 0.12f * sin(f * 11 + i) * f; W[j] = 0.11f * (1 - 0.5f * f) * (j == n - 1 ? 0.35f : 1); }
                cane(m, n, 0.36f, i * 3 + ring, 2, 0.35f * left, t, false);
                float o = smooth((t - 12 - i - ring * 3) / 9f);
                rose(m, X[n - 1], Y[n - 1] + 0.05f, Z[n - 1], -X[n - 1] * 0.15f, 1, -Z[n - 1] * 0.15f, (ring == 0 ? 0.85f : 0.65f) * o, o, false, 2, left);
                for (int k = 0; k < 2; k++) {                                                    // the curse: dark wisps that wind down into the rose
                    float u = frac(t * 0.045f + rnd(i + k * 9, ring + 5)), a = a0 + k * 2.4f, sx = cos(a) * q * 0.35f, sz = sin(a) * q * 0.35f, sy = 3.4f + rnd(i, k), tx = X[n - 1], ty = Y[n - 1] + 0.15f, tz = Z[n - 1];
                    float on = smooth((t - 18) / 8f) * left * sin(PI * u);
                    if (on > 0.05f) { for (int j = 0; j <= 5; j++) { float f = clamp(u - 0.26f + 0.26f * j / 5f), e = f * f * (3 - 2 * f); m.point(mix(sx, tx, e) + 0.3f * sin(f * 12 + i) * (1 - f), mix(sy, ty, e * e), mix(sz, tz, e) + 0.3f * cos(f * 12 + i) * (1 - f), 0.13f * (0.2f + j / 5f * 0.8f), alpha(j == 5 ? 0xFF9A3CD8 : NIGHT, on * (0.3f + 0.7f * j / 5f))); } m.ribbon(RIBBON, false, 1, 0); }
                }
            }
        }
        float o = smooth((t - 14) / 12f), rise = ease((t - 6) / 16f) * left;                      // the great rose in the middle, lifted on three braided canes
        if (rise > 0.05f) for (int k = 0; k < 3; k++) { int n = 12; for (int j = 0; j < n; j++) { float f = j / (n - 1f), a = k * TAU / 3 + f * 5.5f, q = mix(1.1f, 0.14f, smooth(f * 2)) ; X[j] = cos(a) * q; Z[j] = sin(a) * q; Y[j] = -0.15f + 3.2f * f * rise; W[j] = 0.17f * (1 - 0.35f * f) * rise; } cane(m, n, 0.45f * rise, k + 7, 2, 0.4f * left, t, false); }
        rose(m, 0, 3.1f * rise, 0, 0.001f, 1, 0, 1.7f * o, o, false, 3, left);
        for (int i = 0; i < 5; i++) { float a = i * TAU / 5 + 0.4f; leaf(m, 0, 2.9f * rise, 0, cos(a) * 2.3f * o, 0.1f, sin(a) * 2.3f * o, 0.45f * o * left); }
        m.light(0, 3.2f, 0, 2.6f, 0xFF4A8CFF, 0.6f * o * left);
        for (int i = 0, k = m.some(16, 8); i < k; i++) { float f = frac(t * 0.012f + rnd(i, 3)), a = i * 2.4f + t * 0.03f, q = r * rnd(i, 4); petal(m, cos(a) * q, 3.0f - 2.9f * f, sin(a) * q, 0.13f * smooth(f * 6) * (1 - smooth((f - 0.85f) / 0.15f)) * left * smooth((t - 16) / 8f), t * 0.2f + i, false); }
    }

    /** Scarlet-Braided Beautiful Battle Spear: red strands wind in from all round and braid into a giant lance with a great rose at its butt; it is thrown through everything. */
    private void spear(MagicMesh m, float t, float dur, float len, float p) {
        float go = clamp((t - 2.5f) / 5f), fly = go * go * (1.4f - 0.4f * go), nose = mix(5.4f, len, fly), body = 3.6f * p, butt = Math.max(2.1f, nose - body), h = clamp((t - 9) / (dur - 9f)), left = 1 - smooth((h - 0.45f) / 0.55f), side = 1 - smooth((nose - 4.6f) / Math.max(4, len - 4.6f));
        float oy = 0.45f * side, oz = 1.6f * side * p, form = ease(t / 3.5f);
        if (t < 6) for (int k = 0; k < 4; k++) { int n = 10; float a0 = k * TAU / 4;                // the strands fly in and twist together
            for (int j = 0; j < n; j++) { float f = j / (n - 1f) * form, q = 1.7f * p * (1 - f) * (1 - smooth((t - 3) / 3f)) + 0.12f, a = a0 + f * 4.5f; X[j] = mix(1.8f, nose, f); Y[j] = oy + cos(a) * q; Z[j] = oz + sin(a) * q; W[j] = 0.07f * (1 - smooth((t - 4) / 2f)) + 0.003f; }
            stem(m, n, 4, WINE, RED, RED, 0.5f, t); }
        float thick = p * form * left;
        if (thick > 0.05f) {
            for (int k = 0; k < 3; k++) { int n = 20;                                                 // the braided shaft
                for (int j = 0; j < n; j++) { float f = j / (n - 1f), x = mix(butt, nose - 0.7f * p, f), a = k * TAU / 3 + f * 9 - t * 0.55f, q = 0.17f * thick * (0.7f + 0.3f * sin(PI * f)); X[j] = x; Y[j] = oy + cos(a) * q; Z[j] = oz + sin(a) * q; W[j] = 0.14f * thick * (0.75f + 0.25f * f); }
                for (int j = 1; j < n - 1; j += 3) { float a = k * TAU / 3 + j / (n - 1f) * 9 - t * 0.55f, c = cos(a), d = sin(a); spike(m, X[j], Y[j] + c * 0.08f, Z[j] + d * 0.08f, -0.32f * thick, c * 0.38f * thick, d * 0.38f * thick, 0.07f * thick, TROOT, TTIP); }
                stem(m, n, 5, 0xFF48040E, 0xFFD8283C, RED, 0.5f * left, t); }
            point3(m, nose - 0.9f * p, oy, oz, 2.3f * p * form, 0, 0, 0.55f * thick, 0.14f * thick, 0.28f, 0.42f, 4, t * 0.5f, 0xFF6A0818, 0xFFFF7A84, 1);      // the blade
            for (int i = 0; i < 4; i++) { float a = i * TAU / 4 + 0.78f + t * 0.5f, c = cos(a), d = sin(a); spike(m, nose - 0.55f * p, oy + c * 0.15f, oz + d * 0.15f, -0.85f * p, c * 0.75f * thick, d * 0.75f * thick, 0.13f * thick, 0xFF48040E, 0xFFFF9AA0); }
            rose(m, butt, oy, oz, -1, 0.12f, 0.25f, 0.85f * p * form, 0.75f + 0.25f * go, true, 3, left);
            for (int i = 0; i < 5; i++) { float a = i * TAU / 5 + t * 0.2f; leaf(m, butt + 0.15f, oy, oz, -0.35f, cos(a) * 1.0f, sin(a) * 1.0f, 0.22f * thick); }
        }
        if (go > 0) for (int k = 0; k < 2; k++) for (int o = 0; o < 2; o++) {                         // the scarlet wake that winds behind it
            int n = 30; float tail = 1.4f + (len - 1.4f) * smooth(h);
            for (int j = 0; j < n; j++) { float f = j / (n - 1f), x = mix(tail, Math.max(tail, butt), f), a = x * 1.1f - t * 0.5f + k * PI, q = (1.9f - 0.7f * f) * p; m.point(x, cos(a) * q, sin(a) * q, (o == 0 ? 0.30f : 0.08f) * sin(PI * Math.min(1, 0.05f + f * 0.93f)) * (1 - 0.8f * h) * p + 0.002f, alpha(o == 0 ? 0xFFC80C2C : 0xFFFFC8C8, (1 - smooth(h)) * (o == 0 ? 0.9f : 1))); }
            m.ribbon(RIBBON, false, 3, -t * 0.08f);
        }
        m.wave(2.0f, 0, 0.3f, 1, 0, 0, 2.6f * p, clamp((t - 2) / 8f), 0xFFFF5C6E);
        for (int k = 0; k < 3; k++) m.wave(len * (0.2f + 0.3f * k), 0, 0, 1, 0, 0, 2.8f * p, clamp((t - 3.5f - 1.5f * k) / 12f), 0xFFFF3048);
        float hit = span(t, 6.5f, 8, 9, 15);
        if (hit > 0) { m.light(len, 0, 0, 2.0f * p, RED, hit); }
        slivers(m, len, 0, 0, 2.6f * p, (t - 7) / 12f, 16, 31, true);
        float bloom = ease((t - 7) / 5f); if (bloom > 0) rose(m, len + 0.4f, 0.9f * p, 0, -1, 0.2f, 0.05f, 2.7f * p * bloom, bloom, true, 3, 1 - smooth((t - dur + 6) / 6f));
        for (int i = 0; i < 16; i++) { float e = clamp((t - 6 - i * 0.2f) / 13f), x = len * (i + 0.5f) / 16f, a = i * 2.4f; if (e > 0 && e < 1 && x > 1.6f) petal(m, x, cos(a) * (1.0f + 1.3f * e) - 0.9f * e * e, sin(a) * (1.0f + 1.3f * e), 0.28f * p * (1 - e * e), t * 0.4f + i, true); }
    }

    /** Thorn Spike Row: clusters of dark spikes drive up out of the ground one after another, each taller than the last, and leave the earth cracked. +x is forward. */
    private void spikeRow(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 12) / 12);
        for (int i = 0, c = m.some(9, 7); i < c; i++) {
            float f = i / (c - 1f), x = 0.2f + f * (r - 1), z = (i % 2 == 0 ? 1 : -1) * (0.35f + 0.85f * f), g = clamp((t - 0.8f * i) / 3f), up = (g < 1 ? ease(g) * 1.18f : 1 + 0.18f * (1 - smooth((t - 0.8f * i - 3) / 4f))) * left, high = (1.9f + 1.9f * f) * up;
            if (up < 0.04f) continue;
            spike(m, x - 0.2f, -0.2f, z, 0.75f, high * 1.15f, z * 0.45f, 0.40f * left, TBARK, TTIP);
            spike(m, x - 0.35f, -0.2f, z * 0.5f, -0.05f, high * 0.72f, -0.35f - 0.3f * f, 0.26f * left, TBARK, TLIT);
            spike(m, x - 0.1f, -0.2f, z * 1.4f, 0.55f, high * 0.62f, 0.9f * (i % 2 == 0 ? 1 : -1), 0.24f * left, TBARK, TTIP);
            spike(m, x, -0.1f, z, 0.95f, high * 0.28f, -z, 0.12f * left, TROOT, TTIP);
            for (int k = 0; k < 4; k++) { float u = 0.2f + 0.17f * k, a = k * 2.4f + i; spike(m, x - 0.2f + 0.75f * u, -0.2f + high * 1.15f * u, z + z * 0.45f * u, cos(a) * 0.36f * up, 0.12f * up, sin(a) * 0.36f * up, 0.06f * left, TROOT, TTIP); }
            { int n = 9; for (int j = 0; j < n; j++) { float u = j / (n - 1f), a = u * 8 + i; X[j] = x - 0.2f + 0.75f * u * 0.8f + cos(a) * 0.34f * (1 - u * 0.6f); Z[j] = z + z * 0.45f * u * 0.8f + sin(a) * 0.34f * (1 - u * 0.6f); Y[j] = high * u * 0.85f; W[j] = 0.08f * (1 - 0.7f * u) * left; } stem(m, n, 4, TBARK, TLIT, LEAFL, 0, t); }
            split(m, x, 0, x + 0.3f, z * 3.2f, 0.2f, ease(g) * left, i + 80, 0xFFFF8090, clamp(1 - (t - i) / 14f));
            float e = clamp((t - 0.8f * i) / 12f); if (e > 0 && e < 1) rock(m, x + e, 2.4f * e * (1 - e), z * (1.5f + 2 * e), 0.22f * (1 - e), e * 7 + i, SOIL, CLOD);
            if (i % 3 == 2) rose(m, x + 0.1f, high * 0.45f, z * 1.8f, 0.2f, 0.7f, z, 0.26f * smooth((t - 6 - i) / 8f), 1, true, 2, left);
        }
        m.light(r * 0.6f, 0.5f, 0, 2.6f, 0xFFFF6070, 0.5f * clamp(1 - t / 14f));
    }

    /** Thorn Javelin: strands twist into a slim straight javelin above the shoulder, a barbed head with long back-swept blades; it spins, flies and sticks, shivering. */
    private void javelin(MagicMesh m, float t, float dur, float len, float p) {
        p *= 1.6f; float arrive = Math.max(5, Math.min(18, len / 1.6f)), go = clamp((t - 1) / (arrive - 1)), stuck = clamp((t - arrive) / 4f), left = 1 - smooth((t - dur + 12) / 12f), body = 4.6f * p, nose = mix(Math.min(3.6f, len), len, go), butt = Math.max(0.9f, nose - body), side = 1 - smooth((nose - 3) / Math.max(3, len * 0.9f));
        float rise = 3.2f * p * clamp((len - 2) / 8), oy = 0.55f * side, oz = 1.45f * side, sway = 2.6f * p * go * clamp((len - 2) / 8), shiver = sin(t * 2.6f) * 0.3f * stuck * (1 - smooth((t - arrive - 1) / 10f)), form = smooth(t / 2.5f);
        if (left < 0.04f) return;
        for (int k = 0; k < 2; k++) { int n = 24;
            for (int j = 0; j < n; j++) { float f = j / (n - 1f), x = mix(butt, nose - 0.5f * p, f), a = k * PI + f * 11 - (go < 1 ? t * 0.8f : arrive * 0.8f), q = 0.13f * p; X[j] = x; Y[j] = oy + cos(a) * q + (rise + shiver) * (1 - f); Z[j] = oz * (1 - 0.6f * f * go) + sway * (1 - f) + sin(a) * q; W[j] = 0.24f * p * left * form; }
            stem(m, n, 4, BARK, STRAW, VEIN, 0, t); }
        float spin = go < 1 ? t * 0.8f : arrive * 0.8f, s = 1.3f * p * left * form, leafy = 0.4f + 0.6f * clamp((len - 4) / 10);
        float slant = rise / Math.max(1, nose - butt), hz = oz * (1 - 0.6f * go);
        spike(m, nose - 0.8f * p, oy + slant * 0.8f * p, hz, 2.0f * s, -slant * 2.0f * s, 0, 0.36f * s, BARK, PALE);
        for (int i = 0; i < 3; i++) { float a = i * TAU / 3 + spin, c = cos(a), d = sin(a);
            spike(m, nose - 0.4f * p, oy + slant * 0.4f * p, hz, -1.6f * s, c * 1.05f * s + slant * 1.6f * s, d * 1.05f * s, 0.22f * s, BARK, PALE);                              // the barbs
            spike(m, butt + 0.6f * p, oy + rise * 0.85f + shiver, oz + sway * 0.85f, -1.5f * s, c * 1.45f * s * leafy, d * 1.45f * s * leafy, 0.34f * s * leafy, LEAFD, LEAFL);
            spike(m, mix(butt, nose, 0.5f), oy + rise * 0.5f + c * 0.15f, mix(oz, hz, 0.5f) + sway * 0.5f + d * 0.15f, -0.4f * s, c * 0.55f * s, d * 0.55f * s, 0.1f * s, BARK, PALE); }
        m.halo(nose, oy, hz, 0.4f, 1.3f * p, alpha(VEIN, 0.6f * left));
        float wake = left * (1 - smooth((t - arrive - 3) / 10f));
        if (wake > 0.04f) for (int k = 0; k < 3; k++) for (int o = 0; o < 2; o++) { for (int j = 0; j <= 16; j++) { float f = j / 16f, x = mix(1.7f, butt + 0.5f, f), a = x * 1.3f - t * 0.9f + k * TAU / 3, q = 1.15f * p * (1 - 0.35f * f), sd = 1 - smooth((x - 3) / Math.max(3, len * 0.9f)); m.point(x, 0.55f * sd + cos(a) * q, 1.45f * sd + sin(a) * q, (o == 0 ? 0.17f : 0.05f) * f * p + 0.002f, alpha(o == 0 ? 0xFF8AC83C : 0xFFFFFFF0, f * wake * (o == 0 ? 0.85f : 1))); } m.ribbon(RIBBON, false, 1, 0); }
        for (int i = 0, k = m.some(18, 10); i < k; i++) { float at = 2 + (len - 3) * i / (k - 1f), e = clamp((t - 1 - (arrive - 1) * i / (k - 1f)) / 16f), a = i * 2.4f, c = cos(a), d = sin(a), q = p * (0.8f + 2.8f * ease(e)), l = 1.6f * p * (1 - e * e); if (e > 0 && e < 1) spike(m, at, c * q - 0.6f * e * e, d * q, -l * 0.5f, c * l * 0.85f, d * l * 0.85f, 0.26f * p * (1 - e * e), BARK, PALE); }
        m.wave(2.4f, 0.45f, 1.2f, 1, 0, 0, 2.4f * p, clamp(t / 9f), 0xFFD8F0A0);
        slivers(m, 2.4f, 0.55f, 1.45f, 1.7f * p, t / 8f, 9, 41, false);
    }

    /** Where the javelin sticks: thorns sprout out of the wound in three curling barbs, with a burst of slivers. */
    private void sprout(MagicMesh m, float t, float dur, float p) {
        float h = t / dur, g = ease(t / 6f), left = 1 - smooth((h - 0.6f) / 0.4f); p *= 1.7f;
        m.light(0, 0, 0, 1.6f * p, VEIN, clamp(1 - h * 2.5f));
        for (int k = 0; k < 3; k++) { int n = 14; float a0 = k * TAU / 3 + 0.4f;
            for (int j = 0; j < n; j++) { float f = j / (n - 1f) * g, q = p * 1.35f * sin(f * 2.3f), y = p * (f * 2.8f - 0.5f) + p * 0.3f * sin(f * 5) - p * 0.25f * k, a = a0 + 2.4f * f * f; X[j] = cos(a) * q; Z[j] = sin(a) * q; Y[j] = y; W[j] = 0.19f * p * (1 - 0.75f * f) * left + 0.004f; }
            cane(m, n, 0.6f * p * left, k * 3, 2, 0.3f, t, false); leaf(m, X[n - 1], Y[n - 1], Z[n - 1], X[n - 1] * 0.35f, 0.15f, Z[n - 1] * 0.35f, 0.2f * p * left); }
        for (int i = 0; i < 5; i++) { float a = i * TAU / 5 + 0.9f, l = p * g * left * (i % 2 == 0 ? 1 : 0.75f); spike(m, 0, 0.2f, 0, cos(a) * 1.0f * l, 1.75f * l, sin(a) * 1.0f * l, 0.2f * p * left, BARK, PALE); }
        m.wave(0, 0, 0, 0, 1, 0, 1.9f * p, clamp(t / 10f), 0xFFD8F0A0);
        slivers(m, 0, 0, 0, 2.0f * p, h * 1.6f, 10, 51, false);
    }

    /** Bramble Cage: ribs of bramble spring up in a ring, bend over like claws and meet above the head; two thorned bands cinch it shut. */
    private void cage(MagicMesh m, float t, float dur, float r) {
        float g = ease(t / 9f), cinch = 1 - 0.14f * span(t, 8, 11, 13, 19) - 0.06f * smooth((t - 11) / 8f), burst = smooth((t - dur + 9) / 9), R = 1.8f * r * (1 + 0.7f * burst), left = 1 - burst * burst;
        for (int i = 0, c = m.some(9, 7); i < c; i++) {
            float a0 = i * TAU / c; int n = 15;
            for (int j = 0; j < n; j++) { float f = j / (n - 1f) * g, q = R * (f < 0.12f ? 1.12f : (float) Math.cos((f - 0.12f) * 1.55f) * (1 + 0.25f * sin(PI * f))) * cinch, a = a0 + 0.9f * f + burst * 0.4f; X[j] = cos(a) * q; Z[j] = sin(a) * q; Y[j] = -0.2f + 4.1f * (float) Math.pow(f, 0.82) * (1 - 0.45f * burst); W[j] = 0.25f * (1 - 0.55f * f) * left * Math.min(1, g * 3); }
            for (int j = 2; j < n - 2; j += 3) { float l = 0.46f * g * left; spike(m, X[j], Y[j], Z[j], -X[j] * l * 0.8f, 0.05f, -Z[j] * l * 0.8f, 0.07f * left, BARK, PALE); spike(m, X[j], Y[j], Z[j], X[j] * l * 0.65f, 0.16f, Z[j] * l * 0.65f, 0.065f * left, BARK, PALE); }
            stem(m, n, 5, BARK, STRAW, VEIN, 0.5f * span(t, 8, 11, 13, 20), t);
        }
        for (int b = 0; b < 2; b++) {                                                            // the bands
            int n = 21; float y = b == 0 ? 1.0f : 2.6f, q = R * (b == 0 ? 1.13f : 0.86f) * cinch, on = ease((t - 6 - b * 2) / 6f) * left;
            if (on < 0.05f) continue;
            for (int j = 0; j < n; j++) { float a = TAU * j / (n - 1f) * on + b * 2 + t * 0.01f; X[j] = cos(a) * q; Z[j] = sin(a) * q; Y[j] = y + 0.14f * sin(a * 3 + b); W[j] = 0.2f * left; }
            cane(m, n, 0.6f, b + 33, 2, 0, t, false);
        }
        float knot = smooth((t - 8) / 6f) * left;                                               // the knot on top: a blue rose and three hooks
        rose(m, 0, 3.9f * (1 - 0.45f * burst), 0, 0.001f, 1, 0, 0.9f * knot, knot, false, 2, 1);
        for (int i = 0; i < 3; i++) { float a = i * TAU / 3; spike(m, 0, 3.75f, 0, cos(a) * 1.3f * knot, 1.0f * knot, sin(a) * 1.3f * knot, 0.2f * knot, BARK, PALE); }
        for (int i = 0, k = m.some(8, 5); i < k; i++) { float a = i * TAU / k + 0.2f; split(m, cos(a) * r * 2.0f, sin(a) * r * 2.0f, cos(a) * r, sin(a) * r, 0.14f, ease(t / 5f) * left, i + 90, VEIN, clamp(1 - t / 16f)); }
        m.wave(0, 1.2f, 0, 0, 1, 0, 2.4f * r, clamp((t - 9) / 9f), 0xFFD8F0A0);
        slivers(m, 0, 1.2f, 0, 3.0f * r, (t - dur + 9) / 9f, 16, 61, false);
    }

    /** Briar Whirl: four long arms of briar wheel out from you like a saw, thorns first, their points drawing bright arcs. */
    private void whirl(MagicMesh m, float t, float dur, float p) {
        float h = t / dur, out = ease(t / 9f), R = p, left = 1 - smooth((h - 0.65f) / 0.35f), turn = t * 0.30f + 1.6f * out, y = 0.65f;
        m.light(0, y, 0, 1.6f, VEIN, clamp(1 - h * 4));
        for (int k = 0; k < 4; k++) {
            float a0 = k * TAU / 4 + turn; int n = 20;
            for (int j = 0; j < n; j++) { float f = j / (n - 1f), q = 0.7f + (R - 0.7f) * out * f, a = a0 - 2.1f * f * (0.5f + 0.5f * out); X[j] = cos(a) * q; Z[j] = sin(a) * q; Y[j] = y + 0.28f * sin(f * 7 + k) * f; W[j] = 0.16f * (1 - 0.55f * f) * left + 0.004f; }
            cane(m, n, 0.46f * left, k * 9, 1, 0.3f * left, t, false);
            float ex = X[n - 1], ez = Z[n - 1], a = a0 - 2.1f * (0.5f + 0.5f * out), c = cos(a), d = sin(a), s = left * Math.min(1, out * 1.5f);
            spike(m, ex, y, ez, (c * 0.35f - d * 0.95f) * s, 0, (d * 0.35f + c * 0.95f) * s, 0.23f * s, BARK, PALE);                              // the blade at the end, leading
            spike(m, ex, y, ez, c * 0.75f * s, 0.15f, d * 0.75f * s, 0.12f * s, BARK, PALE);
            for (int o = 0; o < 2; o++) { for (int j = 0; j <= 12; j++) { float f = j / 12f, b = a - 1.5f * (1 - f) + 0.12f, q = 0.7f + (R - 0.7f) * out + 0.12f; m.point(cos(b) * q, y, sin(b) * q, (o == 0 ? 0.24f : 0.08f) * f * left + 0.002f, alpha(o == 0 ? 0xFFB8E858 : 0xFFFFFFF0, f * left * (o == 0 ? 0.8f : 1))); } m.ribbon(RIBBON, false, 1, 0); }
        }
        for (int i = 0, n = m.some(16, 8); i < n; i++) { float a = i * TAU / n + turn * 0.7f, q = R * out * (0.65f + 0.4f * rnd(i, 1)); leaf(m, cos(a) * q, y + rnd(i, 2) * 0.8f - 0.3f, sin(a) * q, -sin(a) * 0.3f, 0.06f, cos(a) * 0.3f, 0.13f * left); }
        m.wave(0, 0.15f, 0, 0, 1, 0, R * 1.1f, clamp(t / 14f), 0xFFD8F0A0);
    }

    /** Healing Rose: one great rose lies open under your feet, petal behind petal, and breathes gold and green light up round you; small buds mark how far it reaches. */
    private void healing(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 20) / 20), breath = 0.5f + 0.5f * sin(t * 0.21f);
        for (int w = 0; w < 3; w++) { int k = w == 0 ? 8 : w == 1 ? 6 : 5; float o = ease((t - 4 * (2 - w)) / 14f) * left, far = (w == 0 ? 2.5f : w == 1 ? 1.8f : 1.15f) * o, lift = w == 0 ? 0.32f : w == 1 ? 0.62f : 0.82f;      // the great petals, lying open
            if (o < 0.03f) continue;
            for (int i = 0; i < k; i++) { float a = i * TAU / k + w * 0.45f + 0.2f, c = cos(a), d = sin(a), wide = PI / k * 1.25f;
                for (int v = 0; v <= 3; v++) for (int u = -1; u <= 1; u++) { float f = v / 3f, q = 0.45f + far * f * (u == 0 ? 1 : 0.93f), b = a + u * wide * (v == 0 ? 0.35f : v == 1 ? 0.9f : v == 2 ? 1.05f : 0.55f), up = 0.05f + 0.05f * w + lift * f * f * (1.1f - 0.1f * breath) + (u == 0 ? 0 : 0.10f * f) + (v == 3 && u == 0 ? 0.08f : 0);
                    m.node(cos(b) * q, up, sin(b) * q, 0.4f, 0.4f, shade(blend(WINE, 0xFFE83A64, f), blend(0xFFD81E4C, 0xFFFFC0CC, f * f + (u == 0 ? 0 : 0.12f)), c * -0.4f, 0.9f, d * -0.4f)); }
                m.net(MOON, false, 3);
            }
        }
        for (int i = 0; i < 6; i++) { float a = i * TAU / 6, g = ease(t / 10f) * left; leaf(m, cos(a) * 0.8f, 0.05f, sin(a) * 0.8f, cos(a) * 2.6f * g, 0.02f, sin(a) * 2.6f * g, 0.45f * g); }
        m.sign(SOFT, true, 0, 0.5f, 0, 0, 1, 0, 2.2f, 0, alpha(GOLD, 0.35f * left * smooth(t / 8f)));
        for (int k = 0; k < 2; k++) { float e = clamp((t - 8 - k * 14) / 22f); if (e > 0 && e < 1) m.wave(0, 0.2f, 0, 0, 1, 0, r, e, k == 0 ? 0xFFFFE488 : 0xFF9CF06A); }
        for (int i = 0, n = m.some(7, 5); i < n; i++) {                                         // threads of light that climb round you, clear of the eyes
            float a0 = i * TAU / n + t * 0.035f, g = ease((t - 6) / 20f);
            for (int o = 0; o < 2; o++) { for (int j = 0; j <= 14; j++) { float f = j / 14f, a = a0 + f * 2.6f, q = 2.1f - 0.6f * f; m.point(cos(a) * q, 0.3f + 2.6f * f * g, sin(a) * q, (o == 0 ? 0.075f : 0.022f) * sin(PI * Math.min(1, 0.05f + f * 0.93f)), alpha(o == 0 ? (i % 2 == 0 ? 0xFFF2B022 : 0xFF4CC83C) : 0xFFFFFFE0, left * g * 0.85f)); } m.ribbon(RIBBON, false, 1, -t * 0.04f); }
        }
        for (int i = 0, n = m.some(22, 10); i < n; i++) { float f = frac(t * 0.018f + rnd(i, 3)), a = i * 2.4f, q = 0.8f + (r - 1.4f) * rnd(i, 4), s = smooth(f * 5) * (1 - smooth((f - 0.75f) / 0.25f)) * left * smooth((t - 8) / 8f);
            if (s < 0.03f) continue;
            if (i % 2 == 0) { float x = cos(a) * q, y = 0.3f + 2.6f * f, z = sin(a) * q; for (int k = 0; k < 2; k++) { float wx = k == 0 ? 0.17f : 0.055f, hy = k == 0 ? 0.055f : 0.17f; for (int v = -1; v <= 1; v += 2) for (int u = -1; u <= 1; u += 2) m.node(x + u * wx * s, y + v * hy * s, z, 0.4f, 0.4f, v > 0 ? 0xFFD8FF9A : 0xFF4CC83C); m.net(MOON, false, 2); } }       // small green crosses
            else petal(m, cos(a) * q, 0.2f + 2.4f * f, sin(a) * q, 0.14f * s, t * 0.1f + i, true); }
        for (int i = 0, n = m.some(10, 8); i < n; i++) { float a = i * TAU / n + 0.3f, o = smooth((t - 10 - i) / 10f) * left, q = r * 0.93f; wildRose(m, cos(a) * q, 0.35f, sin(a) * q, cos(a) * 0.2f, 1, sin(a) * 0.2f, 0.34f * o, PINK, 0xFFFFE8EE); for (int k = -1; k <= 1; k += 2) leaf(m, cos(a) * q, 0.15f, sin(a) * q, -sin(a) * 0.6f * k, 0.02f, cos(a) * 0.6f * k, 0.17f * o); }
    }

    /** Wild Rose Thicket: a tangle of upright bramble shoots springs up over the whole place, forked, crossing, hung with broad wild roses; each second they stab higher. */
    private void thicket(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 14) / 14), since = t % 20, stab = smooth(since / 2f) * (1 - smooth((since - 4) / 8f));
        for (int i = 0, c = m.some(14, 9); i < c; i++) {
            float a = i * 2.39996f, d = r * (float) Math.sqrt((i + 1.6f) / (c + 1.6f)) * 0.95f, g = ease((t - d * 0.9f) / 7f) * left, x = cos(a) * d, z = sin(a) * d, high = (2.1f + 1.5f * rnd(i, 1) + 0.6f * stab) * g, lx = (rnd(i, 2) - 0.5f) * 2.4f, lz = (rnd(i, 3) - 0.5f) * 2.4f; int n = 8;
            if (g < 0.05f) continue;
            for (int j = 0; j < n; j++) { float f = j / (n - 1f); X[j] = x + lx * f * f + 0.34f * sin(f * 7 + i); Z[j] = z + lz * f * f + 0.34f * cos(f * 6 + i); Y[j] = -0.15f + high * f; W[j] = 0.24f * (1 - 0.65f * f) * Math.min(1, g * 2) * (j == n - 1 ? 0.3f : 1); }
            float fx = X[4], fy = Y[4], fz = Z[4];
            cane(m, n, 0.60f * g, i * 3, 2, 0.4f * stab, t, true);
            wildRose(m, X[n - 1], Y[n - 1] + 0.05f, Z[n - 1], lx * 0.5f - x * 0.05f, 0.8f, lz * 0.5f, 0.66f * smooth((t - 6 - d) / 7f) * left, i % 3 == 0 ? PINK : WINE, i % 3 == 0 ? 0xFFFFF0F2 : RED);
            float bx = -lz * 0.8f + 0.5f, bz = lx * 0.8f - 0.5f, ex = fx + bx * g, ez = fz + bz * g, ey = fy + 0.8f * g;
            for (int j = 0; j < 5; j++) { float f = j / 4f; X[j] = mix(fx, ex, f); Z[j] = mix(fz, ez, f); Y[j] = mix(fy, ey, f) + 0.3f * sin(PI * f) * g; W[j] = 0.12f * (1 - 0.7f * f) * g; }
            cane(m, 5, 0.42f * g, i + 4, 2, 0, t, true);
            if (i % 2 == 0) wildRose(m, ex, ey, ez, bx, 0.7f, bz, 0.46f * smooth((t - 8 - d) / 7f) * left, WINE, RED); else leaf(m, ex, ey, ez, bx * 0.8f, 0.1f, bz * 0.8f, 0.34f * g);
        }
        for (int i = 0, k = m.some(9, 7); i < k; i++) { int n = 9; float a0 = i * TAU / k, g = ease((t - 3 - i * 0.4f) / 9f) * left;       // the low tangle at the rim
            if (g < 0.05f) continue;
            for (int j = 0; j < n; j++) { float f = j / (n - 1f) * g, a = a0 + TAU / k * 1.7f * f, q = r * (i % 2 == 0 ? 0.98f : 0.80f) + 0.4f * sin(f * 8 + i); X[j] = cos(a) * q; Z[j] = sin(a) * q; Y[j] = 0.05f + 1.15f * Math.abs(sin(f * 5 + i)); W[j] = 0.18f * (1 - 0.4f * f); }
            cane(m, n, 0.52f, i + 50, 2, 0, t, true); }
        for (int i = 0, k = m.some(14, 7); i < k; i++) { float f = frac(t * 0.02f + rnd(i, 5)), a = i * 2.4f + t * 0.02f, q = r * rnd(i, 6); petal(m, cos(a) * q, 3.4f - 3.3f * f, sin(a) * q, 0.18f * smooth(f * 6) * (1 - smooth((f - 0.85f) / 0.15f)) * left * smooth((t - 8) / 6f), t * 0.2f + i, i % 3 != 0); }
    }
}
