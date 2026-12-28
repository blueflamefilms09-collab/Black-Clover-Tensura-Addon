package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSoft.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Ice Magic, one drawing for every spell: faceted blue-white ice with a bright ridge, frost on the ground, cold mist. */
final class IceSpells extends MagicArt {
    private static final String[] PAGES = {"frost_lance", "ice_prison", "frost_ball", "frozen_ground", "blizzard_crown", "heavenly_ice_fang", "icicle_bridge", "dissolve",
            "crystal_ice_shield", "ice_funeral", "ice_slicer", "ice_needle", "jotunns_ice_floe", "cage_of_infinite_hail", "endless_ice_fangs"};
    private static final int LANCE = 0, PRISON = 1, BALL = 2, GROUND = 3, CROWN_ = 4, FANG = 5, BRIDGE = 6, DISSOLVE = 7, SHIELD = 8, FUNERAL = 9, SLICER = 10, NEEDLE = 11, FLOE = 12, CAGE = 13, FANGS = 14;
    private static final int DARK = 0xFF23598F, DEEP = 0xFF4E93CC, MID = 0xFF8CC6EC, PALE = 0xFFF2FCFF, EDGE = 0xFFFFFFFF, COLD = 0xFFA8DCFA, FOG0 = 0xFF9FC2DC, FOG1 = 0xFFF4FBFF;
    /** Heavenly fang, hail cage and crystal shield were already approved in the shared ice drawing: those are used as they are. */
    private static final IceFlow OLD = new IceFlow();
    private static final float[] V = new float[3 * 100], H = new float[3 * 8 * 10];

    @Override String[] pages() { return PAGES; }

    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        switch (spell) {
            case LANCE -> lance(m, t, dur, len, p);
            case BALL -> ball(m, t, dur, len, p);
            case BRIDGE -> bridge(m, t, dur, len, p);
            case SLICER -> slicer(m, t, dur, len, p);
            case NEEDLE -> needle(m, t, dur, len, p);
            case FANGS -> fangs(m, t, dur, len, p);
            default -> { return false; }
        }
        return true;
    }

    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        switch (spell) {
            case PRISON -> prison(m, t, dur, r);
            case GROUND -> ground(m, t, dur, r);
            case CROWN_ -> crownRing(m, t, dur, r);
            case FANG -> heavenly(m, t, dur, r);
            case DISSOLVE -> dissolve(m, t, dur, r);
            case SHIELD -> OLD.armour(m, t, dur, r);
            case FUNERAL -> funeral(m, t, dur, r);
            case FLOE -> floe(m, t, dur, r);
            case CAGE -> OLD.zone(m, t, dur, r);
            default -> { return false; }
        }
        return true;
    }

    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        switch (spell) {
            case LANCE -> pierced(m, t, dur, p);
            case PRISON -> { if (dur < 24) snapShut(m, t, dur, p); else shatter(m, t, dur, p); }          // the page sends 20 ticks as it closes and 28 as it breaks
            case BALL -> flower(m, t, dur, p);
            case BRIDGE -> ramHit(m, t, dur, p);
            case SLICER -> slashed(m, t, dur, p);
            case NEEDLE -> pinned(m, t, dur, p);
            case FLOE -> floeBreak(m, t, dur, p);
            default -> { return false; }
        }
        return true;
    }

    // ------------------------------------------------------------------ ice pieces
    /** A hard five-faced fang from its foot along d, with a bright ridge toward the eye. */
    private static void fang(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float half, int i, float left) {
        if (left < 0.03f || len(dx, dy, dz) < 0.03f) return;
        point3(m, x, y, z, dx, dy, dz, half, half * 0.62f, 0.30f, 0.72f, 5, i * 1.3f, DEEP, PALE, left);
        axes(dx, dy, dz); float ex = m.eye(0) - x, ey = m.eye(1) - y, ez = m.eye(2) - z, u = ex * F[3] + ey * F[4] + ez * F[5], v = ex * F[6] + ey * F[7] + ez * F[8], l = Math.max(0.01f, (float) Math.sqrt(u * u + v * v)); u = u / l * half * 0.95f; v = v / l * half * 0.72f;
        for (int k = 0; k < 3; k++) { float f = k == 0 ? 0.05f : k == 1 ? 0.30f : 1, r = k == 0 ? 0.70f : k == 1 ? 1.03f : 0; m.point(x + dx * f + (F[3] * u + F[6] * v) * r, y + dy * f + (F[4] * u + F[7] * v) * r, z + dz * f + (F[5] * u + F[8] * v) * r, 0.006f + half * 0.10f, alpha(EDGE, left * (k == 0 ? 0 : 0.9f))); }
        m.ribbon(RIBBON, false, 0, 0.5f);
    }
    /** Splinters that fly off and fall. */
    private static void splinters(MagicMesh m, float x, float y, float z, float r, float e, int many, int salt) {
        if (e <= 0 || e >= 1) return;
        for (int i = 0, n = m.some(many, many / 3); i < n; i++) { float d = r * (0.4f + 0.8f * rnd(i, salt)) * ease(e * 1.3f), a = i * 2.1f + e * 9 * (rnd(i, salt + 1) - 0.3f), l = r * (0.10f + 0.16f * rnd(i, salt + 2)) * (1 - e * e); point3(m, x + way(i, n, 0) * d, y + way(i, n, 1) * d + 0.3f * r * e - 1.3f * r * e * e, z + way(i, n, 2) * d, cos(a) * l, sin(a * 0.8f) * l, sin(a) * l, l * 0.30f, l * 0.12f, 0.4f, 0.6f, 4, i, DEEP, PALE, 1); }
    }
    /** One flat face of ice with its own light, four corners in V from place a; turned away from the middle cx cy cz it is skipped. */
    private static void face(MagicMesh m, int a, int b, int c, int d, float cx, float cy, float cz, int dark, int light, float left) {
        float ux = V[c] - V[a], uy = V[c + 1] - V[a + 1], uz = V[c + 2] - V[a + 2], wx = V[d] - V[b], wy = V[d + 1] - V[b + 1], wz = V[d + 2] - V[b + 2], nx = uy * wz - uz * wy, ny = uz * wx - ux * wz, nz = ux * wy - uy * wx;
        float mx = (V[a] + V[b] + V[c] + V[d]) / 4, my = (V[a + 1] + V[b + 1] + V[c + 1] + V[d + 1]) / 4, mz = (V[a + 2] + V[b + 2] + V[c + 2] + V[d + 2]) / 4, l = len(nx, ny, nz); if (l < 1e-7f) return;
        if (nx * (mx - cx) + ny * (my - cy) + nz * (mz - cz) < 0) l = -l; nx /= l; ny /= l; nz /= l;
        if (nx * (m.eye(0) - mx) + ny * (m.eye(1) - my) + nz * (m.eye(2) - mz) < 0) return;
        int col = alpha(shade(dark, light, nx, ny, nz), left);
        m.node(V[a], V[a + 1], V[a + 2], 0.4f, 0.4f, col); m.node(V[b], V[b + 1], V[b + 2], 0.4f, 0.4f, col); m.node(V[d], V[d + 1], V[d + 2], 0.4f, 0.4f, col); m.node(V[c], V[c + 1], V[c + 2], 0.4f, 0.4f, col); m.net(MOON, false, 2);
    }
    /** A faceted block of ice, rough like a broken floe: half sizes rx ry rz, turned by spin. rows x cols faces, half of them seen. */
    private static void floeRock(MagicMesh m, float x, float y, float z, float rx, float ry, float rz, float spin, int seed, int rows, int cols, float left) {
        if (left < 0.04f || rx < 0.02f) return;
        float cs = cos(spin), sn = sin(spin);
        for (int i = 0; i <= rows; i++) for (int k = 0; k < cols; k++) {
            float la = PI * i / rows - PI / 2, lo = TAU * (k + 0.5f * (i % 2)) / cols, q = i == 0 || i == rows ? 1 : 0.80f + 0.42f * rnd(i * 17 + k, seed), a = cos(la) * cos(lo) * rx * q, b = sin(la) * ry * q, c = cos(la) * sin(lo) * rz * q; int o = (i * cols + k) * 3;
            V[o] = x + a * cs - c * sn; V[o + 1] = y + b; V[o + 2] = z + a * sn + c * cs;
        }
        for (int i = 0; i < rows; i++) for (int k = 0; k < cols; k++) { int a = i * cols + k, b = i * cols + (k + 1) % cols; face(m, a * 3, b * 3, (b + cols) * 3, (a + cols) * 3, x, y, z, rnd(a, seed + 1) < 0.3f ? DARK : DEEP, rnd(a, seed + 2) < 0.25f ? EDGE : rnd(a, seed + 2) < 0.6f ? PALE : COLD, left); }
    }
    /** A curved, tapering fang: from its foot through the bend c to the tip, {@code grown} 0..1 of the way. 4 rows of {@code sides} faces and a bright edge. */
    private static void horn(MagicMesh m, float x, float y, float z, float cx, float cy, float cz, float tx, float ty, float tz, float half, float grown, int sides, int seed, float left) {
        if (grown < 0.04f || left < 0.04f) return;
        int rows = sides >= 7 ? 7 : 4;
        axes(tx - x, ty - y, tz - z); float ax = F[3], ay = F[4], az = F[5], bx = F[6], by = F[7], bz = F[8];
        for (int i = 0; i <= rows; i++) {
            float f = grown * i / rows, g = 1 - f, qx = g * g * x + 2 * g * f * cx + f * f * tx, qy = g * g * y + 2 * g * f * cy + f * f * ty, qz = g * g * z + 2 * g * f * cz + f * f * tz, r = half * (i == rows ? 0 : (float) Math.pow(1 - (float) i / rows, 0.9f) * (i == 0 ? 0.9f : i % 2 == 1 ? 1.1f : 0.92f));
            for (int k = 0; k < sides; k++) { float a = TAU * k / sides + seed + i * 0.25f; int o = (i * sides + k) * 3; V[o] = qx + (ax * cos(a) + bx * sin(a)) * r; V[o + 1] = qy + (ay * cos(a) + by * sin(a)) * r; V[o + 2] = qz + (az * cos(a) + bz * sin(a)) * r; }
            H[i * 3] = qx; H[i * 3 + 1] = qy; H[i * 3 + 2] = qz; H[i * 3 + 24] = r;
        }
        for (int i = 0; i < rows; i++) for (int k = 0; k < sides; k++) { int a = i * sides + k, b = i * sides + (k + 1) % sides; face(m, a * 3, b * 3, (b + sides) * 3, (a + sides) * 3, (H[i * 3] + H[i * 3 + 3]) / 2, (H[i * 3 + 1] + H[i * 3 + 4]) / 2, (H[i * 3 + 2] + H[i * 3 + 5]) / 2, k % 2 == 0 ? DEEP : DARK, i >= rows - 2 ? EDGE : k % 3 == 0 ? PALE : COLD, left); }
        float ex = m.eye(0) - x, ey = m.eye(1) - y, ez = m.eye(2) - z, u = ex * ax + ey * ay + ez * az, v = ex * bx + ey * by + ez * bz, l = Math.max(0.01f, (float) Math.sqrt(u * u + v * v)); u /= l; v /= l;
        for (int i = 0; i <= rows; i++) { float r = H[i * 3 + 24] * 1.02f; m.point(H[i * 3] + (ax * u + bx * v) * r, H[i * 3 + 1] + (ay * u + by * v) * r, H[i * 3 + 2] + (az * u + bz * v) * r, 0.008f + half * 0.035f, alpha(PALE, left * (i == 0 ? 0 : 0.85f))); }
        m.ribbon(RIBBON, false, 0, 0.5f);
    }
    /** One flat triangle-like piece of frost on the ground between two radii and two angles, its corners torn. */
    private static void patch(MagicMesh m, float x, float y, float z, float r0, float r1, float a0, float a1, int c0, int c1, int tex) {
        float q0 = 1 + 0.22f * (rnd((int) (a0 * 97), 3) - 0.5f), q1 = 1 + 0.22f * (rnd((int) (a1 * 97), 3) - 0.5f);
        m.node(x + cos(a0) * r0 * q0, y, z + sin(a0) * r0 * q0, 0.4f, 0.4f, c0); m.node(x + cos(a1) * r0 * q1, y, z + sin(a1) * r0 * q1, 0.4f, 0.4f, c0);
        m.node(x + cos(a0) * r1 * q0, y, z + sin(a0) * r1 * q0, 0.4f, 0.4f, c1); m.node(x + cos(a1) * r1 * q1, y, z + sin(a1) * r1 * q1, 0.4f, 0.4f, c1); m.net(tex, false, 2);
    }
    /** Six arms of rime lying on the ground, growing out from the middle. */
    private static void rime(MagicMesh m, float x, float y, float z, float r, float turn, float grown, int argb) {
        if (grown < 0.05f || argb >>> 24 < 3) return;
        for (int i = 0; i < 6; i++) { float a = turn + i * TAU / 6, dx = cos(a), dz = sin(a); m.point(x, y, z, r * 0.28f, argb); m.point(x + dx * r, y, z + dz * r, r * 0.28f, argb); m.blade(RIME, false, grown, 0, -dz, 0, dx); }
    }
    /** A burst of spikes from one place, all ways or only upward. */
    private static void star(MagicMesh m, float x, float y, float z, float inner, float reach, float half, boolean up, int many, int salt, float left) {
        for (int i = 0, n = m.some(many, many / 2); i < n; i++) { float a = way(i, n, 0), b = way(i, n, 1), c = way(i, n, 2); if (up) b = Math.abs(b) * 0.9f + 0.08f; float l = reach * (0.55f + 0.6f * rnd(i, salt)); fang(m, x + a * inner, y + b * inner, z + c * inner, a * l, b * l, c * l, half * (0.7f + 0.6f * rnd(i, salt + 1)), i + salt, left); }
    }
    private static void mist(MagicMesh m, float x, float y, float z, float r, float size, float thick, int many, float t) {
        for (int i = 0, n = m.some(many, many / 2); i < n; i++) { float a = i * TAU / n + 0.4f * rnd(i, 61), q = r * (0.8f + 0.4f * rnd(i, 62)); puff(m, x + cos(a) * q, y, z + sin(a) * q, size * (0.8f + 0.4f * rnd(i, 63)), FOG0, FOG1, thick, i, t); }
    }

    // ------------------------------------------------------------------ Frost Lance
    /** A long lance with a broad barbed head, frost winding round its shaft, flies from before the hand and leaves rime rings behind. */
    private static void lance(MagicMesh m, float t, float dur, float L, float p) {
        p *= 1.55f; float arrive = 0.62f * dur, go = clamp(t / arrive), head = mix(2.6f, L, go), size = smooth(0.35f + t / 3), left = 1 - smooth((t - dur + 2.5f) / 2.5f), long_ = Math.min(2.9f * p, head - 1.5f) * size, tail = head - long_, hp = head - 1.0f * p * size;
        if (left < 0.03f) return;
        fang(m, tail, 0, 0, hp - tail + 0.2f, 0, 0, 0.19f * p * size, 2, left);
        for (int s = -1; s <= 1; s += 2) {                                   // two swept wings of ice off the head
            horn(m, hp, 0, s * 0.15f * p, Math.max(1.5f, hp - 0.3f * p), 0.15f * p, s * 1.2f * p * size, Math.max(1.5f, hp - 1.8f * p), 0.55f * p * size, s * 1.75f * p * size, 0.27f * p, size, 5, 3 + s, left);
            horn(m, hp - 0.4f * p, 0, s * 0.1f * p, Math.max(1.5f, hp - 0.8f * p), -0.3f * p, s * 0.7f * p * size, Math.max(1.5f, hp - 1.9f * p), -0.55f * p * size, s * 0.95f * p * size, 0.17f * p, size, 4, 6 + s, left);
        }
        float flash = 1 - smooth((t - 3) / 4), open = ease((t + 1) / 3);
        if (flash > 0.03f) for (int i = 0; i < 6; i++) { float a = i * TAU / 6 + PI / 6, c = cos(a), d = sin(a); fang(m, 1.9f, c * 0.55f * open, d * 0.55f * open, 0.25f, c * 1.6f * open, d * 1.6f * open, 0.2f * flash, i + 20, flash); }
        point3(m, hp, 0, 0, (head - hp) * 1.15f, 0, 0, 0.36f * p * size, 0.10f * p * size, 0.28f, 0.34f, 4, 0, DEEP, PALE, left);
        point3(m, hp, 0, 0, (head - hp) * 0.9f, 0, 0, 0.24f * p * size, 0.10f * p * size, 0.28f, 0.34f, 4, PI / 2, DARK, PALE, left);
        for (int i = 0; i < 4; i++) { float a = i * TAU / 4 + 0.8f; fang(m, hp + 0.15f * p, 0, 0, -0.75f * p * size, cos(a) * 0.5f * p * size, sin(a) * 0.5f * p * size, 0.09f * p, i, left); }
        fang(m, tail + 0.25f * p, 0, 0, -0.45f * p * size, 0, 0, 0.17f * p * size, 9, left);
        for (int k = 0; k < 2; k++) {
            for (int i = 0; i <= 14; i++) { float f = i / 14f, a = f * 8 + k * PI - t * 1.4f, q = 0.27f * p * size * sin(PI * clamp(f * 0.85f + 0.08f)); m.point(tail + (hp - tail) * f, cos(a) * q, sin(a) * q, 0.055f * p * sin(PI * f), alpha(k == 0 ? EDGE : COLD, left * 0.95f)); }
            m.ribbon(RIBBON, false, 1, 0);
        }
        for (int i = 1; i <= 3; i++) { float at = mix(2.6f, L, i / 4f), age = (t - arrive * i / 4f) / 7; if (age > 0 && age < 1) { ripple(m, at - 0.6f, 0, 0, 1, 0, 0, 1.3f * p, age, PALE); for (int k = 0; k < 6; k++) { float a = k * TAU / 6, q = p * (0.55f + 0.7f * ease(age)), l = 0.5f * p * (1 - age); fang(m, at - 0.6f, cos(a) * q, sin(a) * q, 0, cos(a) * l, sin(a) * l, 0.09f * p * (1 - age), k + i * 7, 1); } } }
        for (int i = 0, n = m.some(14, 6); i < n; i++) { float f = rnd(i, 4), at = mix(2.2f, L - 1, f), age = (t - arrive * f) / 9; if (age <= 0 || age >= 1) continue; float a = i * 2.4f, q = p * (0.2f + 0.5f * age), l = 0.28f * p * (1 - age); point3(m, at, cos(a) * q, sin(a) * q - 0, l * 0.3f, sin(a) * l, cos(a) * l, l * 0.3f, l * 0.15f, 0.4f, 0.6f, 4, i, DEEP, PALE, 1); }
        for (int i = 0; i < 4; i++) { float f = (i + 0.5f) / 4, at = mix(1.8f, head - long_ * 0.5f, f); if (at > 1.6f) puff(m, at, -0.1f, 0, 0.22f * p * (0.6f + f), FOG0, FOG1, 0.4f * left * go, i, t); }
        m.light(head, 0, 0, 0.6f * p, COLD, 0.6f * left);
    }
    /** The wound: rime splits outward in a flower of blades around the lance's way, then breaks. */
    private static void pierced(MagicMesh m, float t, float dur, float p) {
        p *= 1.8f; float e = clamp(t / dur), g = ease(t / 3), left = 1 - smooth((e - 0.65f) / 0.25f);
        for (int i = 0; i < 9; i++) { float a = i * TAU / 9, l = p * (1.3f + 0.7f * rnd(i, 1)) * g; fang(m, 0, 0.2f, 0, -0.35f * l, cos(a) * l, sin(a) * l, 0.22f * p, i, left); }
        fang(m, -0.3f * p, 0.2f, 0, 2.0f * p * g, 0, 0, 0.28f * p, 3, left);
        for (int s = -1; s <= 1; s += 2) horn(m, 0.2f * p, -1.0f, s * 0.35f * p, 0.5f * p, 0.9f * p, s * 0.9f * p, 1.1f * p, 2.3f * p, s * 1.2f * p, 0.3f * p, g, 6, s + 2, left);
        rime(m, 0, -0.95f, 0, 1.7f * p * g, 0.2f, g, alpha(COLD, 0.9f * left));
        ripple(m, 0, 0, 0, 1, 0, 0, 2.2f * p, e * 1.6f, PALE); splinters(m, 0, 0, 0, 1.8f * p, (e - 0.55f) / 0.45f, 24, 7);
        mist(m, 0, -0.3f * p, 0, 0.7f * p, 0.45f * p, 0.5f * (1 - e), 6, t); m.light(0, 0, 0, 1.3f * p, COLD, clamp(1 - e * 3));
    }

    // ------------------------------------------------------------------ Ice Prison
    /** Claws of frost grip the ground, a six-sided block of clear ice climbs over the one it holds, then white cracks run through it. */
    private static void prison(MagicMesh m, float t, float dur, float r) {
        float g = ease((t - 1) / 7), crack = smooth((t - dur + 18) / 14), left = 1 - smooth((t - dur + 2) / 2), R = r * 1.02f, high = r * 2.85f * g, shake = crack * 0.025f * sin(t * 2.7f);
        if (left < 0.03f) return;
        float grow = ease(t / 6);
        for (int i = 0; i < 12; i++) patch(m, 0, 0.025f, 0, 0, r * 1.9f * grow, i * TAU / 12, (i + 1) * TAU / 12, alpha(PALE, 0.95f * left), alpha(MID, 0.85f * left), MOON);
        rime(m, 0, 0.05f, 0, r * 2.6f, 0.3f, grow, alpha(EDGE, left));
        for (int i = 0; i < 9; i++) { float a = i * TAU / 9 + 0.2f, q = R * (1.05f + 0.25f * rnd(i, 2)), h = r * (0.55f + 0.75f * rnd(i, 3)) * ease((t - 2 - rnd(i, 4) * 3) / 5); fang(m, cos(a) * q, -0.05f, sin(a) * q, cos(a) * 0.35f * h, h, sin(a) * 0.35f * h, 0.2f * r, i, left); }
        for (int i = 0; i < 4; i++) { float a = i * TAU / 4 + 0.8f, c = cos(a), sn = sin(a), h = r * (i % 2 == 0 ? 4.6f : 3.8f) * ease((t - 3 - i) / 6); if (h > 0.05f) horn(m, c * R * 1.25f, -0.05f, sn * R * 1.25f, c * R * 2.1f, h * 0.55f, sn * R * 2.1f, c * R * 1.2f, h, sn * R * 1.2f, 0.3f * r, ease(t / 5), 5, i, left); }     // four great thorns that close over the block
        if (g < 0.02f) return;
        float ex = m.eye(0), ez = m.eye(2);
        for (int pass = 0; pass < 2; pass++) for (int s = 0; s < 6; s++) {
            float a = s * TAU / 6 + 0.35f, b = a + TAU / 6, c = a + TAU / 12; boolean near = cos(c) * (ex - cos(c) * R) + sin(c) * (ez - sin(c) * R) > 0; if (near != (pass == 1)) continue;
            float lit = 0.5f + 0.5f * (cos(c) * -0.6f + sin(c) * 0.8f); int col = blend(DARK, PALE, clamp(0.2f + 0.7f * lit)); float al = (near ? 0.36f : 0.55f) * left;
            for (int k = 0; k < 3; k++) {
                float y0 = k == 0 ? 0 : k == 1 ? 0.16f : 0.78f, y1 = k == 0 ? 0.16f : k == 1 ? 0.78f : 1, q0 = R * (k == 0 ? 1.14f : k == 1 ? 0.98f : 0.90f), q1 = R * (k == 0 ? 0.98f : k == 1 ? 0.90f : 0.40f);
                for (int j = 0; j < 4; j++) { float an = (j & 1) == 0 ? a : b, q = j < 2 ? q0 : q1, y = (j < 2 ? y0 : y1) * high; m.node(cos(an) * q + shake, y, sin(an) * q, 0.5f, 0.5f, alpha(j < 2 ? col : blend(col, EDGE, 0.25f), al)); }
                m.net(SOFT, false, 2);
            }
        }
        for (int s = 0; s < 6; s++) {
            float a = s * TAU / 6 + 0.35f, c = cos(a), d = sin(a); float near = c * (ex - c * R) + d * (ez - d * R) > -R ? 1 : 0.4f;
            m.point(c * R * 1.14f + shake, 0, d * R * 1.14f, 0.03f * r, alpha(PALE, left * near)); m.point(c * R * 0.98f + shake, 0.16f * high, d * R * 0.98f, 0.05f * r, alpha(EDGE, left * near)); m.point(c * R * 0.9f + shake, 0.78f * high, d * R * 0.9f, 0.05f * r, alpha(EDGE, left * near)); m.point(c * R * 0.4f + shake, high, d * R * 0.4f, 0.03f * r, alpha(EDGE, left * near)); m.ribbon(RIBBON, false, 0, 0.5f);
            fang(m, c * R * 0.55f + shake, high * 0.9f, d * R * 0.55f, c * 0.35f * r * g, (0.55f + 0.4f * rnd(s, 8)) * r * g, d * 0.35f * r * g, 0.13f * r, s + 20, left);
        }
        fang(m, shake, high * 0.95f, 0, 0, 0.9f * r * g, 0, 0.2f * r, 33, left);
        for (int i = 0; i < 4; i++) { float f = frac(t * 0.04f + i * 0.25f), a = i * 1.9f + 1; m.sprite(SPARK, true, cos(a) * R * 1.05f, high * (0.2f + 0.7f * rnd(i + (int) (t * 0.04f + i * 0.25f) * 5, 9)), sin(a) * R * 1.05f, 0.3f * r * sin(PI * f) * left, f, EDGE); }
        float vx = m.eye(0), vz = m.eye(2), vl = Math.max(0.1f, len(vx, 0, vz)), fx = vx / vl, fz = vz / vl;
        if (crack > 0) for (int k = 0; k < 3; k++) {
            float side = (k - 1) * 0.6f;
            for (int i = 0; i <= 7; i++) { float f = i / 7f * crack, w = side + (rnd(i, k + 40) - 0.5f) * 0.6f, q = R * 1.02f; m.point((fx * cos(w) - fz * sin(w)) * q + shake, high * (k == 1 ? f : 0.85f - f * (k == 0 ? 0.7f : 0.55f)), (fz * cos(w) + fx * sin(w)) * q, 0.045f * r * (1 - 0.6f * i / 7f), alpha(EDGE, left)); }
            m.ribbon(RIBBON, false, 0, 0.5f);
        }
        if (crack > 0) m.light(0, high * 0.5f, 0, 1.6f * r, COLD, 0.6f * crack * left);
        mist(m, 0, 0.1f, 0, R * 1.5f, 0.45f * r, 0.4f * grow * left, 7, t);
    }
    /** The break: whole plates of the block burst out with a hard flash and two rings. */
    private static void shatter(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), out = ease(t / 9), fall = e * e, k = p * 0.75f, left = 1 - smooth((e - 0.55f) / 0.4f);
        for (int i = 0, n = m.some(12, 8); i < n; i++) {
            float a = i * TAU / n + (i % 2) * 0.3f, q = k * (0.3f + 1.9f * out * (0.7f + 0.5f * rnd(i, 1))), y = (i % 3 - 1) * 0.55f * k + 1.1f * k * out * (rnd(i, 2) - 0.2f) - 2.0f * k * fall, s = k * (0.26f + 0.2f * rnd(i, 3)) * (1 - 0.6f * smooth((e - 0.6f) / 0.4f));
            floeRock(m, cos(a) * q, Math.max(y, -0.9f + s * 0.4f), sin(a) * q, s * 0.32f, s * 1.45f, s * 1.25f, -a + t * 0.12f, i + 3, 3, 5, left);
        }
        splinters(m, 0, 0, 0, 2.6f * k, e * 1.15f, 54, 11); splinters(m, 0, 0.4f * k, 0, 1.5f * k, e * 1.5f, 24, 31);
        star(m, 0, 0, 0, 0.3f * k, 2.4f * k * ease(t / 3), 0.16f * k, false, 16, 5, 1 - smooth((e - 0.14f) / 0.18f));
        ripple(m, 0, -0.92f, 0, 0, 1, 0, 3.0f * k, e * 1.4f, PALE); ripple(m, 0, 0, 0, 0, 1, 0, 2.2f * k, e * 2.2f, EDGE);
        m.light(0, 0, 0, 2.2f * k, COLD, clamp(1 - e * 3.5f)); mist(m, 0, -0.75f, 0, k * (0.8f + 1.6f * out), 0.6f * k, 0.55f * (1 - e), 9, t);
    }

    /** The prison takes hold: shards rush in from all round and clap together on the one inside. */
    private static void snapShut(MagicMesh m, float t, float dur, float p) {
        float in = ease(t / 7), left = 1 - smooth((t - 8) / (dur - 9));
        for (int i = 0, n = m.some(16, 10); i < n; i++) { float a = way(i, n, 0), b = way(i, n, 1), c = way(i, n, 2), q = p * mix(2.3f, 0.55f, in), l = p * (0.8f + 0.5f * rnd(i, 3)); fang(m, a * (q + l), b * (q + l) * 0.8f, c * (q + l), -a * l, -b * l * 0.8f, -c * l, 0.17f * p, i, left); }
        ripple(m, 0, -0.9f, 0, 0, 1, 0, 2.2f * p, 1 - clamp(t / 8), PALE); if (t > 5) ripple(m, 0, 0, 0, 0, 1, 0, 1.6f * p, (t - 5) / 9, EDGE);
        m.light(0, 0, 0, 1.4f * p, COLD, clamp(1 - Math.abs(t - 7) / 4));
    }

    // ------------------------------------------------------------------ Frost Ball
    /** A ball of hard frost inside a turning snow crystal, cold smoke pouring behind it. */
    private static void ball(MagicMesh m, float t, float dur, float L, float p) {
        p *= 1.25f; float go = clamp((t - 2) / (dur - 4)), x = mix(2.1f, L, go), grow = ease((t + 1) / 4), left = 1 - smooth((t - dur + 2) / 2), R = 0.55f * p * grow;
        if (left < 0.03f) return;
        floeRock(m, x, 0, 0, R, R, R, t * 0.45f, 5, 6, 8, left);
        m.shell(SOFT, false, x, 0, 0, R * 1.32f, t * 0.2f, alpha(PALE, 0.55f * left), RIM);
        float arm = 1.85f * p * grow * (0.5f + 0.5f * smooth(t / 5));
        for (int i = 0; i < 6; i++) {
            float a = i * TAU / 6 + t * 0.16f, c = cos(a), s = sin(a);
            fang(m, x - 0.1f, c * R * 0.7f, s * R * 0.7f, -0.2f * p, c * (arm - R * 0.7f), s * (arm - R * 0.7f), 0.17f * p * grow, i, left);
            for (int k = -1; k <= 1; k += 2) { float b = a + k * 0.85f; fang(m, x - 0.2f, c * arm * 0.55f, s * arm * 0.55f, -0.05f, cos(b) * arm * 0.38f, sin(b) * arm * 0.38f, 0.085f * p * grow, i + k + 7, left); }
        }
        FlowSolids.hoop(m, x - 0.15f, 0, 0, 1, 0, 0, arm * 0.62f, 0.09f * p, 0.05f * p, t * 0.16f, m.some(12, 6), DARK, PALE, left * grow);
        for (int k = 0; k < 3; k++) {
            for (int i = 0; i <= 14; i++) { float f = i / 14f, a = t * 0.8f + k * TAU / 3 - f * 4.2f, q = R * (1.5f + 0.6f * f); m.point(Math.max(1.6f, x - f * 2.6f * p), cos(a) * q, sin(a) * q, 0.09f * p * sin(PI * clamp(0.08f + f * 0.92f)), alpha(k == 0 ? EDGE : COLD, left * (1 - f * 0.7f))); }
            m.ribbon(RIBBON, false, 1, 0.3f);
        }
        for (int i = 0, n = m.some(9, 5); i < n; i++) { float f = (i + 1f) / n, at = x - f * 3.0f * p; if (at > 1.5f) puff(m, at, 0.12f * sin(i * 2 + t * 0.3f), 0.12f * cos(i * 3 + t * 0.2f), p * (0.22f + 0.28f * f) * grow, FOG0, FOG1, 0.55f * (1 - f * 0.6f) * left, i, t); }
        for (int i = 0, n = m.some(10, 4); i < n; i++) { float f = frac(t * 0.07f + rnd(i, 1)), at = x - f * 3.4f * p, a = i * 2.4f; if (at > 1.5f) m.sprite(SPARK, true, at, cos(a) * p * (0.8f + f), sin(a) * p * (0.8f + f), 0.2f * p * (1 - f), a, alpha(EDGE, left)); }
        m.halo(x, 0, 0, R, R * 3, alpha(COLD, 0.45f * left));
    }
    /** It breaks into a standing frost flower: a great snow crystal on the ground and a knot of blunt crystals. */
    private static void flower(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), g = ease(t / 5), left = 1 - smooth((e - 0.65f) / 0.35f);
        rime(m, 0, -0.93f, 0, 2.3f * p, 0.26f, g, alpha(EDGE, left)); rime(m, 0, -0.94f, 0, 1.4f * p, 0.78f, g, alpha(COLD, left));
        for (int i = 0; i < 6; i++) { float a = i * TAU / 6 + 0.26f, h = p * (i % 2 == 0 ? 2.7f : 1.9f) * ease((t - i * 0.3f) / 4) * (1 - 0.5f * smooth((e - 0.7f) / 0.3f)); horn(m, cos(a) * 0.8f * p, -1.05f, sin(a) * 0.8f * p, cos(a) * 1.25f * p, -1.0f + h * 0.6f, sin(a) * 1.25f * p, cos(a) * 1.55f * p, -1.0f + h, sin(a) * 1.55f * p, 0.3f * p, ease(t / 4), 5, i, left); }
        for (int i = 0; i < 14; i++) patch(m, 0, -0.96f, 0, 0, 1.2f * p * g, i * TAU / 14, (i + 1) * TAU / 14, alpha(PALE, 0.9f * left), alpha(MID, 0.7f * left), MOON);
        floeRock(m, 0, 0, 0, 0.5f * p * g, 0.5f * p * g, 0.5f * p * g, t * 0.1f, 8, 4, 7, left * (1 - smooth((e - 0.3f) / 0.1f)));
        for (int i = 0, n = m.some(14, 9); i < n; i++) { float a = way(i, n, 0), b = way(i, n, 1), c = way(i, n, 2), l = p * (0.9f + 0.4f * rnd(i, 3)) * g * (1 - smooth((e - 0.6f) / 0.3f)); point3(m, a * 0.2f * p, b * 0.2f * p, c * 0.2f * p, a * l, b * l, c * l, 0.2f * p, 0.10f * p, 0.75f, 0.9f, 5, i, DEEP, PALE, left); }
        splinters(m, 0, 0, 0, 1.8f * p, (e - 0.3f) / 0.7f, 26, 9); ripple(m, 0, -0.9f, 0, 0, 1, 0, 2.8f * p, e * 1.5f, PALE);
        mist(m, 0, -0.6f, 0, p * (0.6f + 1.2f * g), 0.55f * p, 0.55f * (1 - e), 8, t); m.light(0, 0, 0, 1.5f * p, COLD, clamp(1 - e * 3));
    }

    // ------------------------------------------------------------------ Frozen Ground
    /** The ground itself turns to a plated sheet of ice from the middle out; at every pulse a fresh crop of teeth snaps up through it. */
    private static void ground(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 10) / 10); if (left < 0.03f) return;
        int n = m.some(18, 10);
        for (int k = 0; k < 4; k++) {
            float g = ease((t - k * 2.2f) / 5); if (g < 0.02f) continue;
            float r0 = r * k / 4 * 0.82f, r1 = r * (k + g) / 4;
            for (int i = 0; i < n; i++) { float a0 = (i + 0.5f * (k % 2)) * TAU / n, a1 = a0 + TAU / n, q = rnd(i + k * 31, 1); int c = q < 0.3f ? 0xFF75B4E0 : q < 0.6f ? 0xFF9FD2F2 : q < 0.85f ? 0xFFC6E8FB : 0xFFEAF8FF; patch(m, 0, 0.05f - 0.009f * k + 0.002f * (i % 3), 0, r0, r1, a0, a1, alpha(c, left), alpha(blend(c, EDGE, k == 3 ? 0.6f : 0.15f), left), MOON); }
        }
        float front = r * ease(t / 11);
        for (int i = 0; i < 9; i++) {
            float a = i * TAU / 9 + 0.25f;
            for (int j = 0; j <= 5; j++) { float f = j / 5f, w = a + (rnd(j, i + 4) - 0.5f) * 0.45f; m.point(cos(w) * front * f, 0.09f, sin(w) * front * f, 0.07f * (1 - f * 0.8f), alpha(EDGE, left)); }
            m.ribbon(RIBBON, false, 0, 0.5f);
        }
        rime(m, 0, 0.11f, 0, r * 0.62f, 0, ease((t - 3) / 10), alpha(EDGE, left));
        for (int i = 0, k = m.some(22, 12); i < k; i++) { float a = i * TAU / k + 0.15f, q = front * (0.93f + 0.07f * rnd(i, 7)), h = (0.35f + 0.55f * rnd(i, 8)) * ease((t - 9 - 3 * rnd(i, 9)) / 4) * left; fang(m, cos(a) * q, 0, sin(a) * q, cos(a) * h * 0.55f, h, sin(a) * h * 0.55f, 0.16f, i, 1); }
        int pulse = (int) (t / 20); float age = t - pulse * 20;
        if (pulse >= 1 && pulse <= 4) {
            for (int i = 0, k = m.some(15, 8); i < k; i++) { int s = i + pulse * 41; float a = s * 2.39996f, q = r * (0.2f + 0.68f * (float) Math.sqrt(rnd(s, 3))), h = (0.55f + 0.6f * rnd(s, 4)) * ease(age / 3) * (1 - smooth((age - 8) / 7)) * left, x = cos(a) * q, z = sin(a) * q; if (h < 0.05f) continue; fang(m, x, 0, z, (rnd(s, 5) - 0.5f) * 0.5f * h, h, (rnd(s, 6) - 0.5f) * 0.5f * h, 0.19f, s, 1); fang(m, x + 0.2f, 0, z + 0.1f, 0.3f * h, 0.55f * h, 0.1f * h, 0.11f, s + 1, 1); }
            ripple(m, 0, 0.12f, 0, 0, 1, 0, r * 1.05f, age / 10, EDGE);
        }
        mist(m, 0, 0.12f, 0, r * 0.75f * ease(t / 14), 0.7f, 0.32f * left, 10, t);
        for (int i = 0, k = m.some(14, 6); i < k; i++) { float f = frac(t * 0.025f + rnd(i, 11)), a = i * 2.4f, q = r * (float) Math.sqrt(rnd(i, 12)); m.sprite(SPARK, true, cos(a) * q, 0.1f + 0.7f * f, sin(a) * q, 0.14f * sin(PI * f) * left, f * 2, EDGE); }
    }

    // ------------------------------------------------------------------ Blizzard Crown
    /** A crown of ice points stands round you, then flies outward in one ring, a blizzard wheeling behind it. */
    private static void crownRing(MagicMesh m, float t, float dur, float r) {
        float up = ease((t + 1) / 4), run = ease((t - 4) / 10), R = mix(1.5f, r, run), left = 1 - smooth((t - dur + 7) / 6), high = mix(1.05f, 2.4f, smooth(run * 1.5f)) * up, broke = clamp((t - 15) / 9);
        int n = 14; int m2 = m.some(n * 3, n * 2);
        for (int i = 0; i < n * 2; i++) { float a0 = i * TAU / (n * 2), a1 = a0 + TAU / (n * 2), h0 = high * 0.30f, al = 1 - smooth((t - 15) / 4); if (al < 0.05f) break;
            m.node(cos(a0) * R, 0.05f, sin(a0) * R, 0.4f, 0.4f, alpha(DARK, al)); m.node(cos(a1) * R, 0.05f, sin(a1) * R, 0.4f, 0.4f, alpha(DARK, al)); m.node(cos(a0) * R * 1.06f, h0, sin(a0) * R * 1.06f, 0.4f, 0.4f, alpha(i % 2 == 0 ? PALE : COLD, al)); m.node(cos(a1) * R * 1.06f, h0, sin(a1) * R * 1.06f, 0.4f, 0.4f, alpha(i % 2 == 0 ? PALE : COLD, al)); m.net(MOON, false, 2); }
        for (int i = 0; i < n; i++) {
            float a = i * TAU / n + t * 0.035f, c = cos(a), s = sin(a), h = high * (i % 2 == 0 ? 1 : 0.62f) * (1 - smooth(broke * 1.4f)), lean = 0.15f + 0.55f * run;
            fang(m, c * R, 0.1f, s * R, c * h * lean, h, s * h * lean, 0.17f + 0.15f * run, i, left);
            fang(m, c * R, 0.2f, s * R, c * h * 0.7f, h * 0.08f, s * h * 0.7f, 0.08f + 0.05f * run, i + 30, left * run);
            if (broke > 0) splinters(m, c * R * 1.05f, 0.5f, s * R * 1.05f, 0.9f, broke, 5, i + 3);
        }
        if (t > 3 && left > 0.03f) for (int k = 0; k < 5; k++) {
            float y = 0.15f + 0.19f * k, q = Math.max(1.6f, R * (0.62f + 0.11f * k));
            for (int i = 0; i <= 14; i++) { float f = i / 14f, a = t * (0.34f + 0.02f * k) + k * 1.7f + f * 2.4f; m.point(cos(a) * q, y + 0.25f * f * up, sin(a) * q, (0.02f + 0.09f * f) * up * (i == 14 ? 0.2f : 1), alpha(k % 2 == 0 ? EDGE : COLD, left * smooth(f * 2) * 0.75f)); }
            m.ribbon(RIBBON, false, 1, t * 0.04f);
        }
        for (int i = 0, k = m.some(16, 9); i < k; i++) { float a = i * TAU / k - t * 0.05f; puff(m, cos(a) * R * 0.86f, 0.35f, sin(a) * R * 0.86f, 0.35f + 0.6f * run, FOG0, FOG1, 0.45f * up * left, i, t); }
        if (left > 0.03f) for (int i = 0, k = m.some(44, 18); i < k; i++) { float a = i * 2.39996f + t * 0.22f, q = R * (0.55f + 0.6f * rnd(i, 3)); if (q < 1.7f) continue; float y = 0.15f + 1.2f * rnd(i, 4), l = 0.09f + 0.1f * rnd(i, 5); point3(m, cos(a) * q, y, sin(a) * q, -sin(a) * l * 1.8f, l * 0.4f, cos(a) * l * 1.8f, l * 0.35f * left, l * 0.2f * left, 0.6f, 0.6f, 4, i + t, DEEP, PALE, left); }
        if (run > 0.1f) for (int i = 0, k = m.some(20, 12); i < k; i++) patch(m, 0, 0.02f, 0, R * 0.55f, R * 0.98f, i * TAU / k, (i + 1) * TAU / k, alpha(EDGE, 0), alpha(PALE, 0.7f * left), SOFT);
        ripple(m, 0, 0.3f, 0, 0, 1, 0, r * 1.15f, (t - 4) / 14, EDGE);
    }

    // ------------------------------------------------------------------ Heavenly Ice Fang
    /** One enormous curved fang of ice tears up out of the ground under the foe, taller than a house, smaller ones at its root; then it breaks. */
    private static void heavenly(MagicMesh m, float t, float dur, float r) {
        float g = ease(t / 4), left = 1 - smooth((t - dur + 3) / 3), broke = clamp((t - dur + 7) / 7), R = r * 1.0f; if (left < 0.03f) return;
        m.sign(CRACK, false, 0, 0.02f, 0, 0, 1, 0, 2.6f * R * ease(t / 3), 0.4f, alpha(0xFF10324F, 0.9f * left));
        for (int i = 0; i < 14; i++) patch(m, 0, 0.03f, 0, 0, 1.5f * R * ease(t / 4), i * TAU / 14, (i + 1) * TAU / 14, alpha(blend(MID, COLD, rnd(i, 73)), 0.95f * left), alpha(blend(COLD, PALE, rnd(i, 74)), 0.8f * left), MOON);
        rime(m, 0, 0.06f, 0, 2.5f * R, 0.2f, ease(t / 5), alpha(COLD, 0.85f * left));
        horn(m, -0.55f * R, -0.3f, 0, -1.55f * R, 3.6f * R, 0, 1.75f * R, 4.9f * R, 0.3f * R, 1.2f * R, g * (1 - 0.75f * smooth(broke * 1.6f - 0.6f)), 7, 0, left);
        horn(m, 0.75f * R, -0.3f, 0.45f * R, 1.45f * R, 1.9f * R, 0.8f * R, 0.55f * R, 3.0f * R, 0.3f * R, 0.45f * R, ease((t - 1.5f) / 4), 6, 3, left);
        for (int i = 0; i < 6; i++) { float a = i * TAU / 6 + 0.5f, c = cos(a), s = sin(a), k = ease((t - 0.5f - rnd(i, 2)) / 4), h = R * (1.1f + 1.1f * rnd(i, 3)); horn(m, c * 0.75f * R, -0.15f, s * 0.75f * R, c * 0.9f * R, h * 0.75f, s * 0.9f * R, c * 1.7f * R, h, s * 1.7f * R, 0.26f * R, k, 5, i + 1, left); }
        float up = ease(t / 8);
        for (int i = 0, n = m.some(10, 6); i < n; i++) { float a = i * TAU / n + 0.2f, q = R * (1.0f + 1.2f * up), y = 1.6f * R * sin(PI * clamp(t / 11)) * (0.5f + rnd(i, 5)), s = R * (0.12f + 0.13f * rnd(i, 6)); if (t < 13) floeRock(m, cos(a) * q, Math.max(s * 0.5f, y), sin(a) * q, s, s * 0.8f, s, t * 0.3f + i, i, 2, 5, left); }
        for (int k = 0; k < 3; k++) { float y0 = 4.2f * R * clamp(t / 6 - k * 0.22f); if (t < 9 && y0 > 0.2f) ripple(m, 0, y0, 0, 0, 1, 0, 1.7f * R, (t - 2 - k) / 7, EDGE); }
        for (int i = 0; i < 4; i++) splinters(m, 0.2f * R * i - 0.3f * R, R * (0.7f + 1.2f * i), 0, 1.6f * R, broke, 14, 12 + i);
        mist(m, 0, 0.15f, 0, R * (0.9f + up), 0.6f * R, 0.5f * left, 9, t); m.light(0, 0.6f * R, 0, 1.6f * R, COLD, clamp(1 - t / 6));
    }

    // ------------------------------------------------------------------ Icicle Bridge
    /** A great jagged beam of ice is gathered before the hands, then shoots out as a span, icicles under it and piers down to the ground. */
    private static void bridge(MagicMesh m, float t, float dur, float L, float p) {
        float wind = ease(t / 3), go = ease((t - 3) / 5), front = mix(3.4f, L, go), broke = clamp((t - dur + 6) / 6), w = 0.95f * p, y = -1.05f, arch = 1.6f;
        if (broke >= 1) return;
        if (t < 5) for (int i = 0, n = m.some(16, 8); i < n; i++) { float a = i * 2.39996f, q = 1.8f * (1 - wind) + 0.2f, l = 0.55f * (1 - 0.5f * wind); fang(m, 2.6f + cos(a) * q * 0.4f, y + 0.3f + sin(a * 1.7f) * q * 0.5f, sin(a) * q, -cos(a) * 0.2f, -sin(a * 1.7f) * l, -sin(a) * l, 0.11f, i, 1 - smooth((t - 3.5f) / 1.5f)); }
        int n = Math.min(14, (int) (L / 1.1f) + 1); float step = (L - 2.2f) / n;
        for (int i = 0; i < n; i++) {
            float x = 2.2f + (i + 0.5f) * step; if (x > front + 0.4f) break;
            float k = smooth((front - x + 0.6f) / 1.2f) * wind, drop = smooth(broke * 1.4f - 0.25f * rnd(i, 1)), yy = y + arch * sin(PI * clamp((x - 2) / (L - 2))) + 0.06f * sin(i * 2.1f) - 0.6f * drop, big = 1 - 0.55f * drop;
            floeRock(m, x, yy, 0.16f * sin(i * 1.3f), step * 1.02f * big, (0.28f + 0.08f * rnd(i, 9)) * k * big, w * (1.0f + 0.35f * rnd(i, 2)) * k * big, (rnd(i, 3) - 0.5f) * (0.3f + drop * 2), i + 7, 3, 7, 1);
            if (drop > 0.1f) { splinters(m, x, yy, 0, 0.9f, broke, 5, i + 50); continue; }
            for (int s = -1; s <= 1; s += 2) { float h = (0.6f + 0.8f * rnd(i * 2 + s, 4)) * k; fang(m, x, yy + 0.08f, s * w * 0.95f * k, h * 0.7f, h * 0.75f, s * h * 0.55f, 0.24f, i * 3 + s, 1); }
            fang(m, x + 0.2f, yy - 0.18f, (rnd(i, 5) - 0.5f) * w, 0.08f, -(0.6f + 0.55f * rnd(i, 6)) * k, 0, 0.2f, i + 60, 1);
            if (i == n / 4 || i == n * 3 / 4 || i == n / 2) { float tall = (yy + 1.55f) * k; fang(m, x, -1.55f, 0.35f * w, 0.15f, tall, -0.1f, 0.45f, i + 70, 1); fang(m, x + 0.1f, -1.55f, -0.35f * w, -0.1f, tall, 0.1f, 0.4f, i + 71, 1); }
        }
        for (int s = -1; s <= 1; s += 2) { for (int i = 0; i <= 14; i++) { float f = i / 14f, x = mix(2.2f, front, f); m.point(x, y + arch * sin(PI * clamp((x - 2) / (L - 2))) + 0.42f + 0.05f * sin(f * 17), s * w * 0.55f * wind + 0.06f * sin(f * 23), 0.035f, alpha(EDGE, (1 - broke * 3) * smooth(f * 6))); } m.ribbon(RIBBON, false, 0, 0.5f); }
        if (go > 0.02f) for (int i = 0; i < 7; i++) { float a = i * TAU / 7, c = i == 0 ? 0 : cos(a), s = i == 0 ? 0 : sin(a); fang(m, front - 0.2f, y + arch * sin(PI * clamp((front - 2) / (L - 2))) + c * 0.2f, s * w * 0.6f, (i == 0 ? 2.2f : 1.3f), c * 0.75f, s * 0.85f, i == 0 ? 0.42f : 0.24f, i + 80, 1 - smooth(broke * 2)); }
        for (int i = 0, k = m.some(14, 7); i < k; i++) { float x = mix(2.4f, front, (i + 0.5f) / k); puff(m, x, -1.3f, (i % 2 == 0 ? 1 : -1) * w * 1.3f, 0.45f + 0.2f * rnd(i, 8), FOG0, FOG1, 0.45f * wind * (1 - broke), i, t); }
        for (int i = 0; i < 10; i++) { float x0 = mix(2, front, i / 10f), x1 = mix(2, front, (i + 1) / 10f); m.node(x0, -1.48f, -w * 1.5f, 0.5f, 0.5f, alpha(PALE, 0)); m.node(x0, -1.48f, 0, 0.5f, 0.5f, alpha(PALE, 0.8f * (1 - broke))); m.node(x1, -1.48f, -w * 1.5f, 0.5f, 0.5f, alpha(PALE, 0)); m.node(x1, -1.48f, 0, 0.5f, 0.5f, alpha(PALE, 0.8f * (1 - broke))); m.net(SOFT, false, 2); m.node(x0, -1.48f, 0, 0.5f, 0.5f, alpha(PALE, 0.8f * (1 - broke))); m.node(x0, -1.48f, w * 1.5f, 0.5f, 0.5f, alpha(PALE, 0)); m.node(x1, -1.48f, 0, 0.5f, 0.5f, alpha(PALE, 0.8f * (1 - broke))); m.node(x1, -1.48f, w * 1.5f, 0.5f, 0.5f, alpha(PALE, 0)); m.net(SOFT, false, 2); }
        if (go > 0 && go < 1) m.light(front + 1, -0.6f, 0, 1.2f, COLD, 0.8f);
    }
    /** Where the span rams in: a thicket of points driven up out of the ground. */
    private static void ramHit(MagicMesh m, float t, float dur, float p) {
        p *= 1.3f; float e = clamp(t / dur), g = ease(t / 4), left = 1 - smooth((e - 0.6f) / 0.3f);
        for (int i = 0; i < 9; i++) { float a = i * TAU / 9, h = p * (1.5f + 1.0f * rnd(i, 1)) * g, o = 0.35f + 0.5f * rnd(i, 2); fang(m, cos(a) * 0.4f * p, -1.05f, sin(a) * 0.4f * p, cos(a) * h * o, h, sin(a) * h * o, 0.3f * p, i, left); }
        fang(m, 0, -1.05f, 0, 0.4f * p * g, 3.2f * p * g, 0, 0.45f * p, 13, left);
        floeRock(m, 0, -0.8f, 0, 0.8f * p * g, 0.55f * p * g, 0.8f * p * g, 1, 4, 3, 8, left);
        splinters(m, 0, -0.2f, 0, 2.6f * p, e * 1.2f, 30, 3); ripple(m, 0, -0.92f, 0, 0, 1, 0, 3.0f * p, e * 1.5f, PALE); mist(m, 0, -0.7f, 0, p * (0.7f + 1.3f * g), 0.55f * p, 0.5f * (1 - e), 8, t);
    }

    // ------------------------------------------------------------------ Dissolve
    /** The frost round you loses its edge and turns to water: ice lumps melt into falling drops and steam, and a low ring of meltwater sweeps out. */
    private static void dissolve(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 4) / 4); if (left < 0.03f) return;
        FlowWet.dye(0xFF1F63B8, 0xFF7CCBF6, 0xFFFFFFFF);
        for (int i = 0, n = m.some(11, 7); i < n; i++) {
            float a = i * 2.39996f, q = 1.5f + 1.5f * rnd(i, 1), h = 0.45f + 0.75f * rnd(i, 2), melt = clamp((t - 4 - 3 * rnd(i, 3)) / 7), s = (0.4f + 0.25f * rnd(i, 4)) * ease((t + 1) / 3), x = cos(a) * q, z = sin(a) * q;
            if (melt < 0.85f) { float k = s * (1 - melt); fang(m, x, h - k * 0.4f, z, (rnd(i, 5) - 0.5f) * k, k, (rnd(i, 6) - 0.5f) * k, 0.24f * k / s + 0.02f, i, 1); fang(m, x, h - k * 0.3f, z, 0.3f * k, -0.45f * k, 0.2f * k, 0.12f * k / s, i + 9, 1); }
            if (melt > 0.3f) { float wet = smooth(melt * 1.6f - 0.4f); for (int k = 0; k < 7; k++) patch(m, x, 0.02f, z, 0, 0.55f * wet, k * TAU / 7, (k + 1) * TAU / 7, alpha(0xFF3F9BE0, 0.85f * left), alpha(0xFF9AD6FA, 0.55f * left), SOFT); }
            if (melt > 0.05f) { float f = clamp(melt * 1.25f - 0.15f), y = mix(h, 0.09f, f * f), R = 0.2f * smooth(melt * 2.5f) * (1 - smooth((f - 0.85f) / 0.15f)); FlowWet.glob(m, x, y, z, 0, -1, 0, R, 0.2f + f, t, i, 6, left); if (f >= 0.9f) { float e = clamp((t - 9 - 3 * rnd(i, 3)) / 7); ripple(m, x, 0.06f, z, 0, 1, 0, 0.75f, e, 0xFFBFE8FF); } }
            float steam = clamp((t - 6 - 3 * rnd(i, 3)) / 11); if (steam > 0 && steam < 1) puff(m, x, h + 1.0f * steam, z, 0.22f + 0.4f * steam, 0xFFC4D6E4, 0xFFFFFFFF, 0.75f * sin(PI * steam), i, t);
        }
        float e = clamp((t - 2) / (dur - 4)), R = mix(1.2f, r, ease(e)), tall = 0.75f * sin(PI * clamp(e * 0.9f + 0.1f));
        if (e > 0 && e < 1) {
            int n = m.some(30, 18);
            for (int k = 0; k <= n; k++) { float a = k % n * TAU / n, w = 1 + 0.35f * sin(a * 7 + t * 0.6f), c = cos(a), s = sin(a); m.node(c * R * 0.86f, 0.03f, s * R * 0.86f, 0.5f, 0.5f, alpha(0xFF5BB4EE, 0)); m.node(c * R, tall * w, s * R, 0.5f, 0.5f, alpha(0xFFE8F8FF, left * 0.9f * (1 - e * 0.5f))); }
            m.net(SOFT, false, 2);
            for (int k = 0; k <= n; k++) { float a = k % n * TAU / n, c = cos(a), s = sin(a); m.node(c * R * 0.72f, 0.02f, s * R * 0.72f, 0.5f, 0.5f, alpha(0xFF4FA6E8, 0)); m.node(c * R, 0.05f, s * R, 0.5f, 0.5f, alpha(0xFF6FC0F4, left * 0.75f * (1 - e * 0.5f))); }
            m.net(SOFT, false, 2);
            for (int i = 0, k = m.some(14, 8); i < k; i++) { float a = i * TAU / k + 0.1f, h = tall * (1.2f + 0.5f * rnd(i, 7)); FlowWet.glob(m, cos(a) * R, h, sin(a) * R, cos(a), 0.6f - 1.4f * e, sin(a), 0.11f, 0.8f, t, i, 5, left * (1 - smooth((e - 0.75f) / 0.25f))); }
        }
        ripple(m, 0, 0.08f, 0, 0, 1, 0, r * 1.05f, (t - 7) / 10, EDGE);
        for (int k = 0; k < 3; k++) { for (int i = 0; i <= 14; i++) { float f = i / 14f, a = t * 0.45f + k * TAU / 3 + f * 3.4f; m.point(cos(a) * 1.7f, 0.1f + 1.0f * f * ease(t / 8), sin(a) * 1.7f, 0.04f * sin(PI * f), alpha(k == 0 ? 0xFFCDEBFF : 0xFF6FC0F4, left)); } m.ribbon(RIBBON, false, 1, 0); }
    }

    // ------------------------------------------------------------------ Ice Funeral
    /** Ice closes round you as a vast flower of spikes: two tiers of great curved points thrusting out and up, dark at the root, and a low crown about your own body. */
    private static void funeral(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 6) / 6), broke = clamp((t - dur + 11) / 11); if (left < 0.03f) return;
        for (int i = 0, n = m.some(24, 16); i < n; i++) { patch(m, 0, 0.02f + 0.003f * (i % 3), 0, 0.9f, r * 0.62f * ease(t / 6), i * TAU / n, (i + 1) * TAU / n, alpha(blend(DARK, DEEP, rnd(i, 71)), 0.8f * left), alpha(blend(DEEP, COLD, rnd(i, 72)), 0.6f * left), MOON); }
        m.sign(CRACK, false, 0, 0.05f, 0, 0, 1, 0, r * 1.1f * ease(t / 5), 1.3f, alpha(0xFF0E2A45, 0.8f * left));
        for (int i = 0, n = 8; i < n; i++) {
            float a = i * TAU / n + 0.15f, c = cos(a), s = sin(a), g = ease((t - 2 - 2.5f * rnd(i, 1)) / 4), R = r * (0.78f + 0.25f * rnd(i, 2)) * (1 - 0.15f * broke), hi = (i % 2 == 0 ? 3.3f : 1.8f) + 0.4f * rnd(i, 3);
            horn(m, c * R * 0.55f, -0.2f, s * R * 0.55f, c * R * 1.05f, hi * 0.35f, s * R * 1.05f, c * R * 0.74f, hi, s * R * 0.74f, 0.32f, g * (1 - 0.8f * smooth(broke * 1.3f - 0.2f * rnd(i, 4))), 6, i, left);
            float b = a + TAU / n / 2, k = ease((t - 4 - 2 * rnd(i, 5)) / 4) * (1 - smooth(broke * 1.6f)), q = r * (0.45f + 0.1f * rnd(i, 6));
            fang(m, cos(b) * q, -0.1f, sin(b) * q, cos(b) * 0.8f * k, (1.2f + 0.8f * rnd(i, 7)) * k, sin(b) * 0.8f * k, 0.26f, i + 20, left);
            splinters(m, c * R * 0.8f, 1.2f, s * R * 0.8f, 1.6f, broke, 6, i + 5);
        }
        for (int i = 0; i < 12; i++) { float a = i * TAU / 12, g = ease((t - 1) / 5) * (1 - smooth(broke * 1.5f)), h = (i % 2 == 0 ? 1.15f : 0.75f) * g; fang(m, cos(a) * 1.25f, 0, sin(a) * 1.25f, cos(a) * 0.3f * h, h, sin(a) * 0.3f * h, 0.17f, i + 40, left); }
        ripple(m, 0, 0.3f, 0, 0, 1, 0, r * 1.2f, t / 12, EDGE); ripple(m, 0, 0.1f, 0, 0, 1, 0, r * 1.3f, broke * 1.2f, PALE);
        mist(m, 0, 0.2f, 0, r * 0.7f * ease(t / 9), 0.75f, 0.42f * left, 12, t);
        for (int i = 0, n = m.some(24, 10); i < n; i++) { float f = frac(t * 0.03f + rnd(i, 9)), a = i * 2.4f + t * 0.03f, q = 1.6f + (r - 1.6f) * rnd(i, 10); m.sprite(SPARK, true, cos(a) * q, 3.4f * (1 - f), sin(a) * q, 0.13f * sin(PI * f) * left, f, EDGE); }
    }

    // ------------------------------------------------------------------ Ice Slicer
    /** A crescent of ice in the plane of ax/ay/az (forward) and bx/by/bz (across): thick in the middle, two sharp horns, its cutting edge white. */
    private static void crescent(MagicMesh m, float x, float y, float z, float ax, float ay, float az, float bx, float by, float bz, float R, float sweep, float left) {
        if (left < 0.04f || R < 0.05f) return;
        int n = m.some(12, 7);
        for (int i = 0; i <= n; i++) {
            float f = i / (float) n, a = (f - 0.5f) * 2 * sweep, c = cos(a), s = sin(a), th = (float) Math.sqrt(Math.max(0, sin(PI * f))), ox = ax * c + bx * s, oy = ay * c + by * s, oz = az * c + bz * s, in = R * (1 - 0.62f * th);
            m.node(x + ox * R - ax * R * 0.5f, y + oy * R - ay * R * 0.5f, z + oz * R - az * R * 0.5f, 0.4f, 0.4f, alpha(PALE, left)); m.node(x + ox * in - ax * R * 0.5f, y + oy * in - ay * R * 0.5f + 0.02f, z + oz * in - az * R * 0.5f, 0.4f, 0.4f, alpha(i % 2 == 0 ? DEEP : DARK, left));
        }
        m.net(MOON, false, 2);
        for (int i = 0; i <= n; i++) { float f = i / (float) n, a = (f - 0.5f) * 2 * sweep, c = cos(a), s = sin(a), q = R * 1.02f; m.point(x + (ax * c + bx * s) * q - ax * R * 0.5f, y + (ay * c + by * s) * q - ay * R * 0.5f, z + (az * c + bz * s) * q - az * R * 0.5f, 0.02f + 0.06f * R * sin(PI * f), alpha(EDGE, left)); }
        m.ribbon(RIBBON, false, 0, 0.5f);
    }
    /** An icicle stabs up out of the ground, tips forward into a broad crescent blade and scythes away, two thin wakes from its horns. */
    private static void slicer(MagicMesh m, float t, float dur, float L, float p) {
        float go = clamp((t - 1.5f) / (dur - 3)), x = mix(2.7f, L, go), rise = ease(t / 2.5f), y = mix(-1.15f, 0, rise), left = 1 - smooth((t - dur + 2) / 2), tip = smooth((t - 1) / 2.5f), R = 2.5f * p * (0.4f + 0.6f * rise);
        if (left < 0.03f) return;
        float root = 1 - smooth((t - 2.5f) / 4);
        if (root > 0.03f) { fang(m, 2.5f, -1.5f, 0, 0.25f, 1.5f * rise * root, 0, 0.24f * root, 1, 1); for (int i = 0; i < 5; i++) { float a = i * TAU / 5; fang(m, 2.5f + cos(a) * 0.25f, -1.5f, sin(a) * 0.25f, cos(a) * 0.4f, 0.55f * rise * root, sin(a) * 0.4f, 0.11f * root, i + 2, 1); } splinters(m, 2.5f, -1.2f, 0, 0.9f, t / 7, 10, 4); }
        float roll = 0.34f + 0.1f * sin(t * 1.1f), sx = 0, sy = sin(roll), sz = cos(roll), fx = tip, fy = 1 - tip + 0.42f * tip, fl = len(fx, fy, 0); fx /= fl; fy /= fl;
        crescent(m, x, y, 0, fx, fy, 0, sx, sy, sz, R, 1.95f, left);
        crescent(m, x - 0.12f, y - 0.16f * p, 0, fx, fy, 0, sx, sy, sz, R * 0.93f, 1.9f, left);                        // its thickness
        for (int i = 1; i < 6; i++) { float a = (i / 6f - 0.5f) * 3.4f, c = cos(a), s = sin(a), ox = fx * c + sx * s, oy = fy * c + sy * s, oz = sz * s; fang(m, x + ox * R * 0.95f - fx * R * 0.5f, y + oy * R * 0.95f - fy * R * 0.5f, oz * R * 0.95f, ox * 0.55f * p * tip, oy * 0.55f * p * tip, oz * 0.55f * p * tip, 0.13f * p, i, left); }
        crescent(m, x - 0.65f * p, y, 0, fx, fy, 0, sx, sy, sz, R * 0.6f, 1.8f, left * tip);
        for (int s = -1; s <= 1; s += 2) {
            float tx = x + (cos(1.95f) - 0.5f) * R, ty = y + sy * s * sin(1.95f) * R, tz = sz * s * sin(1.95f) * R, back = Math.min(3.4f * p, tx - 2);
            if (back > 0.1f) { for (int i = 0; i <= 8; i++) { float f = i / 8f; m.point(tx - back * f, ty * (1 - 0.15f * f), tz * (1 - 0.15f * f), 0.10f * p * (1 - f), alpha(i < 3 ? EDGE : COLD, left * (1 - f * 0.6f))); } m.ribbon(STREAK, false, 1, t * 0.1f); }
        }
        for (int i = 0, n = m.some(8, 4); i < n; i++) { float f = frac(t * 0.11f + rnd(i, 3)), at = x - 0.4f - f * 3 * p, l = 0.2f * p * (1 - f); if (at > 2 && t > 2) point3(m, at, y + (rnd(i, 4) - 0.5f) * p, (rnd(i, 5) - 0.5f) * 1.6f * p, -l, 0.3f * l, 0.2f * l, l * 0.3f, l * 0.2f, 0.4f, 0.5f, 4, i + t, DEEP, PALE, 1); }
        m.light(x, y, 0, 0.7f * p, COLD, 0.5f * left);
    }
    /** The cut: two long slashes cross through the body, and frost takes its legs where it stands. */
    private static void slashed(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), left = 1 - smooth((e - 0.65f) / 0.3f), R = 2.8f * p;
        float a = ease(t / 3), flash = 1 - smooth((t - 8) / 6);
        float vx = m.eye(0), vz = m.eye(2), vl = Math.max(0.1f, len(vx, 0, vz)), sx = vz / vl, sz = -vx / vl;
        if (flash > 0.03f) for (int k = 0; k < 2; k++) { float s = k == 0 ? 1 : -1, g = ease((t - k * 2) / 3);
            for (int i = 0; i <= 12; i++) { float f = i / 12f * g, u = (f - 0.5f) * 2 * R, bow = 0.35f * R * sin(PI * i / 12f); m.point(sx * u * s + vx / vl * bow, u * 0.75f, sz * u * s + vz / vl * bow, 0.34f * p * sin(PI * i / 12f) * flash, alpha(i % 2 == 0 ? EDGE : PALE, flash)); }
            m.ribbon(RIBBON, false, 0, 0.5f);
            for (int i = 0; i <= 12; i++) { float f = i / 12f * g, u = (f - 0.5f) * 2 * R, bow = 0.33f * R * sin(PI * i / 12f); m.point(sx * u * s + vx / vl * bow, u * 0.75f - 0.05f, sz * u * s + vz / vl * bow, 0.9f * p * sin(PI * i / 12f) * flash, alpha(DARK, 0.9f * flash)); }
            m.ribbon(SOFT, false, 0, 0.5f);
        }
        for (int i = 0; i < 9; i++) { float w = i * TAU / 9, h = (1.3f + 0.9f * rnd(i, 1)) * p * ease((t - 3 - 2 * rnd(i, 2)) / 5); fang(m, cos(w) * 0.75f * p, -1.05f, sin(w) * 0.75f * p, -cos(w) * 0.12f * h, h, -sin(w) * 0.12f * h, 0.26f * p, i, left); }
        rime(m, 0, -0.93f, 0, 1.9f * p, 0.1f, a, alpha(EDGE, left));
        splinters(m, 0, 0, 0, 1.6f * p, e * 1.5f, 24, 3); mist(m, 0, -0.75f, 0, 0.8f, 0.4f, 0.45f * (1 - e), 6, t); m.light(0, 0, 0, p, COLD, clamp(1 - e * 3));
    }

    // ------------------------------------------------------------------ Ice Needle
    /** One long needle, pointed at both ends, white in the middle; it punches rings of frost in the air as it goes. */
    private static void needle(MagicMesh m, float t, float dur, float L, float p) {
        p *= 1.9f; float go = clamp(t / (dur - 2)), head = mix(3.2f, L, go), size = smooth(0.4f + t / 2.5f), left = 1 - smooth((t - dur + 2) / 2), long_ = Math.min(2.4f * p, head - 1.5f) * size;
        if (left < 0.03f) return;
        float mid = head - long_ * 0.4f, flash = 1 - smooth((t - 2) / 4);
        for (int s = -1; s <= 1; s += 2) {                                   // the two needles of the page, one past each shoulder
            float z = s * mix(1.1f, 1.35f, go), y = s * 0.15f;
            m.point(2.0f, y - 0.35f, z * 1.5f, 0.02f, alpha(COLD, 0)); m.point(mix(2.0f, head, 0.3f), y - 0.1f, z * 1.15f, 0.2f * p, alpha(DEEP, 0.85f * left)); m.point(head - long_ * 0.5f, y, z, 0.12f * p, alpha(PALE, left)); m.ribbon(SOFT, false, 0, 0.5f);       // the frost it drags
            for (int i = 0, n = m.some(9, 5); i < n; i++) { float at = mix(2.4f, head - long_, (i + 0.5f) / n); if (at < 2.2f) continue; float h = 0.55f * p * (1 - 0.5f * clamp((head - at) / L)); fang(m, at, y - 0.25f, z, -h, h * (0.5f + 0.5f * rnd(i, 3)), s * h * 0.7f, 0.12f * p, i + 40, left); }
            point3(m, mid, y, z, head - mid, 0, 0, 0.3f * p, 0.3f * p, 0.04f, 1, 6, 0.3f, DEEP, EDGE, left);
            point3(m, mid, y, z, -long_ * 0.6f, 0, 0, 0.3f * p, 0.3f * p, 0.04f, 1, 6, 0.3f, DARK, COLD, left);
            for (int i = 0; i < 4; i++) { float a = i * TAU / 4 + t * 0.9f * s; fang(m, mid - 0.15f, y, z, -0.6f * p, cos(a) * 0.8f * p, sin(a) * 0.8f * p, 0.14f * p, i, left); }
            for (int i = 0; i <= 16; i++) { float f = i / 16f, a = f * 11 - t * 1.5f * s, q = 0.62f * p * size * sin(PI * clamp(f * 0.8f + 0.15f)); m.point(Math.max(1.6f, head - f * (long_ + 2.0f * p)), y + cos(a) * q, z + sin(a) * q, 0.09f * p * (1 - 0.5f * f), alpha(i % 3 == 0 ? EDGE : DARK, left * (1 - f * 0.5f))); }
            m.ribbon(RIBBON, false, 1, 0);
            m.point(Math.max(1.6f, head - long_ - 2.2f * p), y, z, 0.07f * p, alpha(COLD, 0)); m.point(mid, y, z, 0.42f * p, alpha(MID, 0.75f * left)); m.point(head + 0.1f, y, z, 0.02f, alpha(EDGE, left)); m.ribbon(SOFT, false, 0, 0.5f);
            if (flash > 0.03f) for (int i = 0; i < 4; i++) { float a = i * TAU / 4, c = cos(a), d = sin(a); fang(m, 2.1f, y + c * 0.25f, z + d * 0.25f, 0, c * 0.85f * flash, d * 0.85f * flash, 0.11f * flash, i + 30, flash); }
            for (int i = 1; i <= 3; i++) { float at = mix(3.2f, L, i / 3.6f), age = (t - (dur - 2) * i / 3.6f) / 6; if (age > 0 && age < 1) { ripple(m, at - 0.8f, y, z, 1, 0, 0, 0.95f * p, age, DEEP); puff(m, at - 1.1f, y, z, 0.18f * p + 0.18f * age, FOG0, FOG1, 0.4f * (1 - age), i + s, t); } }
            m.sprite(SPARK, true, head, y, z, 0.4f * p * left, t * 0.6f, EDGE);
        }
    }
    /** The needle stands in the wound, a tight cross of frost round it. */
    private static void pinned(MagicMesh m, float t, float dur, float p) {
        p *= 1.45f; float e = clamp(t / dur), g = ease(t / 2.5f), left = 1 - smooth((e - 0.6f) / 0.35f);
        point3(m, -1.7f * p, 0.1f, 0, 2.6f * p, 0, 0, 0.19f * p, 0.05f * p, 0.55f, 1, 6, 0, DEEP, EDGE, left);
        for (int i = 0; i < 5; i++) { float a = i * TAU / 5 + 0.4f, up = ease((t - i * 0.4f) / 2.5f), q = (i == 0 ? 0.45f : 1.15f) * p, x = cos(a) * q, z = sin(a) * q, tall = (i % 2 == 0 ? 3.3f : 2.4f) * p * up; horn(m, x, -1.05f, z, x * 0.9f, -1.05f + tall * 0.55f, z * 0.9f, -x * 0.35f, -1.05f + tall, -z * 0.35f, 0.27f * p, up, 5, i, left); }
        rime(m, 0, -0.96f, 0, 1.8f * p, 0.3f, g, alpha(COLD, 0.85f * left));
        ripple(m, 0, 0, 0, 1, 0, 0, 1.6f * p, e * 1.5f, EDGE); splinters(m, 0, 0, 0, 1.4f * p, e * 1.3f, 18, 5); m.light(0, 0, 0, p, COLD, clamp(1 - e * 3));
    }

    // ------------------------------------------------------------------ Jotunn's Ice Floe
    /** Splinters gather high above the mark into a boulder of ice the size of a house, bristling underneath; it drops like a giant's fist. */
    private static void floe(MagicMesh m, float t, float dur, float r) {
        float form = ease(t / 6.5f), fall = clamp((t - 8) / 4), hit = clamp((t - 12) / (dur - 12)), left = 1 - smooth((t - dur + 2) / 2), R = r * 0.56f, high = 2.7f + r * 0.5f, y = mix(high, R * 0.62f, fall * fall) + 0.1f * sin(t * 1.3f) * (1 - fall), squash = 1 - 0.18f * sin(PI * clamp((t - 12) / 4));
        if (left < 0.03f) return;
        float mark = ease(t / 8);
        for (int i = 0, n = m.some(24, 14); i < n; i++) { patch(m, 0, 0.02f, 0, 0, R * (1 + 0.5f * fall), i * TAU / n, (i + 1) * TAU / n, alpha(0xFF0C2438, 0.55f * mark * left), alpha(0xFF0C2438, 0.30f * mark * left), SOFT); patch(m, 0, 0.04f, 0, r * 0.975f * mark, r * 1.02f * mark, i * TAU / n, (i + 1) * TAU / n, alpha(MID, left), alpha(COLD, left), MOON); }
        rime(m, 0, 0.06f, 0, r * 0.93f, 0.2f, mark, alpha(COLD, left));
        if (t < 8) for (int i = 0, n = m.some(22, 10); i < n; i++) { float a = i * 2.39996f + t * 0.14f, v = way(i, n, 1), q = R * mix(2.7f, 0.9f, form), h = (float) Math.sqrt(Math.max(0.05f, 1 - v * v)), x = cos(a) * q * h, z = sin(a) * q * h, yy = high + v * q * 0.8f, l = R * 0.45f * (1 - smooth((t - 6) / 2)); fang(m, x, yy, z, -x / q * l, -(yy - high) / q * l, -z / q * l, 0.09f * R, i, 1); }
        float k = form * (1 - smooth(hit * 2.4f - 0.9f));
        floeRock(m, 0, y * (1 - 0.25f * hit), 0, R * k * (2 - squash), R * 0.85f * k * squash, R * k * (2 - squash), 0.35f * t * (1 - fall) + 0.6f, 12, 6, 10, 1 - smooth(hit * 3 - 1.2f));
        for (int i = 0, n = m.some(15, 9); i < n; i++) { float a = way(i, n, 0), b = way(i, n, 1), c = way(i, n, 2), l = R * (0.55f + 0.5f * rnd(i, 3)) * k * (b < -0.2f ? 1.35f : 0.8f) * (1 - smooth(hit * 3)); fang(m, a * R * 0.72f * k, y + b * R * 0.62f * k, c * R * 0.72f * k, a * l, b * l, c * l, R * 0.17f * k, i + 5, 1); }
        if (fall > 0 && fall < 1) for (int i = 0, n = m.some(10, 6); i < n; i++) { float a = i * TAU / n, q = R * (0.5f + 0.55f * rnd(i, 4)); m.streak(STREAK, false, cos(a) * q, y + R * 0.4f, sin(a) * q, 0, R * (1.3f + rnd(i, 5)) * fall, 0, 0.12f, alpha(EDGE, 0.85f), alpha(COLD, 0)); }
        if (t < 12) m.halo(0, y, 0, R, R * 2.2f * form, alpha(DEEP, 0.3f));
        if (hit > 0) { for (int i = 0, n = m.some(16, 9); i < n; i++) { float a = i * TAU / n + 0.3f, q = r * (0.5f + 0.5f * ease(hit * 1.6f)), h = R * (0.6f + 0.7f * rnd(i, 7)) * ease(hit * 3); fang(m, cos(a) * q, -0.1f, sin(a) * q, cos(a) * h * 0.75f, h * 0.85f, sin(a) * h * 0.75f, R * 0.14f, i, left); } ripple(m, 0, 0.3f, 0, 0, 1, 0, r * 1.35f, hit * 1.3f, EDGE); mist(m, 0, 0.3f, 0, r * (0.4f + 0.6f * hit), 0.75f, 0.55f * left, 12, t); m.light(0, 0.8f, 0, r * 0.8f, COLD, clamp(1 - hit * 3)); }
    }
    /** The floe breaks apart: great slabs tip up out of the ground in a ring and boulders tumble away. */
    private static void floeBreak(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), g = ease(t / 6), left = 1 - smooth((e - 0.65f) / 0.35f), k = p * 0.72f;
        for (int i = 0, n = m.some(9, 6); i < n; i++) { float a = i * TAU / n + 0.2f, q = k * (0.9f + 1.3f * g), h = k * (0.8f + 0.6f * rnd(i, 1)) * g * (1 - 0.5f * smooth((e - 0.6f) / 0.4f)); horn(m, cos(a) * q * 0.75f, -1.15f, sin(a) * q * 0.75f, cos(a) * q, h - 1.0f, sin(a) * q, cos(a) * (q + h * 0.75f), h * 1.2f - 0.9f, sin(a) * (q + h * 0.75f), k * 0.34f, 1, 4, i, left); }
        for (int i = 0, n = m.some(9, 6); i < n; i++) { float a = i * 2.39996f, q = k * (0.4f + 2.3f * ease(e * 1.2f) * (0.6f + 0.6f * rnd(i, 2))), s = k * (0.2f + 0.2f * rnd(i, 3)), y = -0.9f + s * 0.6f + k * 2.4f * (0.4f + rnd(i, 4)) * Math.max(0, sin(PI * clamp(e * 1.5f))); floeRock(m, cos(a) * q, y, sin(a) * q, s, s * 0.75f, s * 0.9f, t * 0.3f + i, i, 3, 6, left); }
        floeRock(m, 0, -0.75f, 0, k * 0.85f, k * 0.45f, k * 0.85f, 1.1f, 3, 3, 8, left);
        star(m, 0, -0.9f, 0, k * 0.4f, k * 1.7f * g, 0.15f * k, true, 12, 9, 1 - smooth((e - 0.4f) / 0.25f));
        splinters(m, 0, -0.3f, 0, 2.6f * k, e * 1.15f, 36, 13); ripple(m, 0, -0.9f, 0, 0, 1, 0, 3.4f * k, e * 1.3f, PALE); mist(m, 0, -0.6f, 0, k * (0.9f + 1.5f * g), 0.7f * k, 0.55f * (1 - e), 12, t);
    }

    // ------------------------------------------------------------------ Endless Ice Fangs
    /** A dark rift runs out along the ground and pairs of great curved fangs snap up out of it, one pair after the other, like a jaw that never ends. */
    private static void fangs(MagicMesh m, float t, float dur, float L, float p) {
        float broke = clamp((t - dur + 5) / 5), left = 1 - smooth((t - dur + 2) / 2), front = mix(1.6f, L + 0.6f, clamp(t / (0.34f * dur))), y = -1.5f, w = 0.72f * p; if (left < 0.03f) return;
        for (int s = -1; s <= 1; s += 2) {
            for (int i = 0; i <= 14; i++) { float f = i / 14f, x = mix(1.6f, front, f), j = 0.14f * sin(f * 31 + s); m.node(x, y + 0.03f, j * 0.6f, 0.5f, 0.5f, alpha(0xFF12123A, left)); m.node(x, y + 0.02f, s * (w * 1.45f + j) * sin(PI * clamp(f * 0.92f + 0.04f)), 0.5f, 0.5f, alpha(0xFF2C3C8C, 0)); }
            m.net(SOFT, false, 2);
        }
        int n = Math.min(6, (int) ((L - 1.6f) / 1.6f) + 1); float step = (L - 1.9f) / Math.max(1, n - 1);
        for (int i = 0; i < n; i++) {
            float x = 2.2f + i * step * 0.98f; if (x > front) break;
            float g = ease((front - x) / 3.0f + 0.1f), size = p * (0.62f + 0.55f * Math.min(1, i / 3f) + (i % 2 == 1 ? 0.22f : -0.05f) + (i == n - 1 ? 0.2f : 0)), h = (i % 2 == 0 ? 0.85f : 1.25f) * size * (1 - 0.6f * smooth(broke * 1.3f - 0.3f * rnd(i, 1)));
            for (int s = -1; s <= 1; s += 2) horn(m, x - 0.15f, y - 0.2f, s * w * (1 + 0.1f * rnd(i, 2)), x + 0.1f, y + h * 0.95f, s * w * 1.55f, x + 0.9f * size, y + h * 1.42f, s * w * 0.42f, 0.44f * size, g, 7, i * 2 + s, left);
            for (int s = -1; s <= 1; s += 2) fang(m, x + step * 0.5f, y - 0.05f, s * w * 0.55f, 0.2f * g, 0.55f * size * g * (1 - broke), -s * 0.12f, 0.12f * size, i + s + 30, left);
            puff(m, x, y + 0.18f, 0, 0.45f * size, FOG0, FOG1, 0.45f * g * left, i, t);
            splinters(m, x, y + h * 0.6f, 0, 1.1f * size, broke, 7, i + 3);
            if (t < dur * 0.55f) splinters(m, x, y + 0.2f, 0, 1.0f, (front - x) / 6, 5, i + 40);
        }
        if (front < L + 0.5f) m.light(front, y + 0.6f, 0, 1.2f, COLD, 0.9f);
    }
}
