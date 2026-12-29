package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.len;
import static com.newuniverse.nusmp.vfx.client.flow.SlashSpells.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Sword Magic: the cuts of Licht and of a plain swordsman, made of the same edge as {@link SlashSpells}; and the swords of light it calls: seen for a moment, never in anybody's hand. */
final class SwordSpells extends MagicArt {
    private static final String[] PAGES = {"flying_blade", "thousand_swords", "blade_domain", "sovereign_blade", "blade_flurry", "sword_step", "crescent_wave", "rising_cleave", "light_edge", "light_thrust", "blade_ward", "sword_storm", "skyfall_blades", "summon_demon_dweller", "summon_demon_destroyer", "ultimate_sword"};
    private static final int[] NUMBER = {ORIGIN_FLASH, BARRAGE, EON, SOVEREIGN, BLADE_FLURRY, SWORD_STEP, CRESCENT_WAVE, RISING_CLEAVE};
    private static final int EDGE = 8, THRUST = 9, WARD = 10, STORM = 11, SKYFALL = 12, DWELLER = 13, DESTROYER = 14, ULTIMATE = 15;
    private static final float FALL = 150;

    @Override String[] pages() { return PAGES; }
    @Override float blow(int spell, float dur) { return spell < EDGE ? blows(NUMBER[spell], dur) : spell == ULTIMATE && dur > FALL ? FALL : -1; }
    @Override ScreenColours colours(int spell, float dur) { return spell < EDGE ? twoTones(NUMBER[spell], dur) : null; }
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        if (spell < EDGE) return SlashSpells.draw(m, NUMBER[spell], t, dur, len, p); if (spell > THRUST) return false;
        begin(m, -1.465f); low = -60; ink = STEEL; if (t > 0 && t < dur) { if (spell == EDGE) edge(m, t, dur, len); else thrust(m, t, dur, len, p < 0.6f); } met = false; return true;      // along the look: the ground may be anywhere
    }
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        if (spell < WARD) return false; begin(m, 0.015f); ink = STEEL; if (t <= 0 || t >= dur) return true;
        switch (spell) { case WARD -> ward(m, t, dur); case STORM -> { storm(m, t, dur, r); OwnEye.calm(m, t, dur); } case SKYFALL -> skyfall(m, t, dur, r); case ULTIMATE -> thousand(m, t, dur, r); default -> drawn(m, spell == DWELLER, t, dur); }
        met = false; return true;
    }

    // ------------------------------------------------------------------ a sword of light
    private static final float[] Q = new float[20];
    private static final int[] C = new int[4];
    private static void corner(int k, float x, float y, float z, int c) { k *= 5; Q[k] = x; Q[k + 1] = y; Q[k + 2] = z; Q[k + 3] = Q[k + 4] = 0.5f; C[k / 5] = c; }
    private static float ax, ay, az, sx, sy, sz, qx, qy, qz;
    /** Which way it points and which way its flat lies (both of length 1, square to each other). */
    /** Points straight down (or nearly) and shows its flat to who looks, a little turned, each one another way. */
    private static void falls(MagicMesh m, float x, float z, float lean, float off) { float ex = m.eye(0) - x, ez = m.eye(2) - z, l = Math.max(0.01f, len(ex, 0, ez)), c = cos(off), s = sin(off), ux = (-ez * c + ex * s) / l, uz = (ex * c + ez * s) / l, d = -(float) Math.sqrt(1 - lean * lean), e = lean * ux; float sx1 = ux - e * lean, sy1 = -e * d, n = Math.max(0.01f, len(sx1, sy1, uz)); lies(lean, d, 0, sx1 / n, sy1 / n, uz / n); }
    private static void lies(float dx, float dy, float dz, float bx, float by, float bz) { ax = dx; ay = dy; az = dz; sx = bx; sy = by; sz = bz; qx = ay * sz - az * sy; qy = az * sx - ax * sz; qz = ax * sy - ay * sx; }
    private static void at(int k, float x, float y, float z, float d, float s, float n, int c) { corner(k, x + ax * d + sx * s + qx * n, y + ay * d + sy * s + qy * n, z + az * d + sz * s + qz * n, c); }
    /** The sword: four ground faces that meet in a ridge and run out in a point, a narrow guard and a grip; its guard at x, y, z. on = how much of it is there: it grows out of the guard; left = how strong it still is. */
    private static void sword(MagicMesh m, float x, float y, float z, float length, float wide, float on, float left, boolean rich) {
        if (on <= 0.02f || left <= 0.02f) return; float L = length * on, w = wide * (0.4f + 0.6f * on), h = 0.42f * w, neck = (wide > 0.2f ? 0.52f : 0.84f) * L; int hilt = alpha(blend(ink[2], ink[3], 0.4f), left);
        for (int s = -1; s < 2; s += 2) for (int n = -1; n < 2; n += 2) { int c = alpha(s * n > 0 ? ink[0] : blend(ink[2], ink[3], 0.45f), left), tip = alpha(ink[0], left);
            at(0, x, y, z, 0, 0.82f * w * s, 0, c); at(1, x, y, z, neck, w * s, 0, c); at(2, x, y, z, neck, 0, h * n, c); at(3, x, y, z, 0, 0, h * n, c); m.face(SOFT, false, Q, C);
            at(0, x, y, z, neck, w * s, 0, c); at(1, x, y, z, L, 0, 0, tip); at(2, x, y, z, L, 0, 0, tip); at(3, x, y, z, neck, 0, h * n, c); m.face(SOFT, false, Q, C); }
        if (wide > 0.2f) for (int n = -1; n < 2; n += 2) needle(m, x + qx * n * 1.05f * h + ax * 0.03f * L, y + qy * n * 1.05f * h + ay * 0.03f * L, z + qz * n * 1.05f * h + az * 0.03f * L, ax * 0.60f * L, ay * 0.60f * L, az * 0.60f * L, 0.16f * w * left, 0.1f, hilt, hilt, false);      // the groove
        if (!rich) { needle(m, x - sx * 3 * w, y - sy * 3 * w, z - sz * 3 * w, sx * 6 * w, sy * 6 * w, sz * 6 * w, 0.55f * w, 0.5f, hilt, hilt, false); return; }
        for (int s = -1; s < 2; s += 2) for (int n = -1; n < 2; n += 2) { at(0, x, y, z, 0.55f * w, 0, 0, hilt); at(1, x, y, z, 0.5f * w, 3.2f * w * s, 0, alpha(ink[0], left)); at(2, x, y, z, -0.5f * w, 0, 0, hilt); at(3, x, y, z, 0, 0, 1.2f * h * n, alpha(ink[1], left)); m.face(SOFT, false, Q, C); }
        needle(m, x, y, z, -ax * 0.20f * length, -ay * 0.20f * length, -az * 0.20f * length, 0.34f * w, 0.7f, hilt, hilt, false);
        for (int i = 0; i < 5; i++) { float f = i / 4f, d = L * (1.08f * f - 0.04f), e = 2.6f * w * sin(PI * (0.06f + 0.88f * f)); for (int k = 0; k < 3; k++) { float b = (k - 1) * e; m.node(x + ax * d + sx * b, y + ay * d + sy * b, z + az * d + sz * b, 0.5f + 0.48f * (k - 1), 0.5f, alpha(ink[2], (k == 1 ? 0.05f : 0.30f) * left)); } } m.net(SOFT, true, 3);
    }
    /** It breaks: bright splinters along its length that fly on a little and are out. */
    private static void breaks(MagicMesh m, float x, float y, float z, float length, float k, float vx, float vy, float vz, int many, int salt) {
        if (k <= 0 || k > 8) return; float o = 1 - k / 8, go = 3 * (1 - (float) Math.exp(-0.3f * k)); for (int i = 0; i < many; i++) { float d = length * (i + rnd(i, salt)) / many, a = 0.5f * (rnd(i, salt + 1) - 0.5f), b = 0.5f * (rnd(i, salt + 2) - 0.4f), c = 0.5f * (rnd(i, salt + 3) - 0.5f), l = 0.16f + 0.22f * rnd(i, salt + 4);
            needle(m, x + ax * d + (vx + a) * go, Math.max(low, y + ay * d + (vy + b) * go - 0.02f * k * k), z + az * d + (vz + c) * go, l * (ax + a), l * (ay + b), l * (az + c), 0.030f * o, 0.4f, ink[2], i % 3 == 0 ? ink[1] : ink[0], false); }
    }

    // ------------------------------------------------------------------ Light Edge, Light Thrust
    /** One blade of light, no guard and no grip, long and thin: it is there in his hand, and it flies 1.6 blocks a tick, straight, turning once round itself on the way; what it meets it cuts, and breaks. */
    private static void edge(MagicMesh m, float t, float dur, float len) {
        float v = 1.6f, tip = v * t + 1.2f, stop = (len - 1.2f) / v, a = t - stop, roll = 0.6f + 0.22f * Math.min(t, stop), L = 3.9f * ease(t / 1.6f), x = Math.min(len, tip), side = own ? 1 - clamp(x / Math.max(3, len)) : 0, hx = 0.85f * side, hy = -0.45f * side, left = met(len, 24) ? a < 0 ? 1 : 0 : 1 - smooth((t - stop) / 3); boolean me = own; float back = me ? 1.4f : 0.5f;
        lies(1, 0, 0, 0, sin(roll), cos(roll)); if (left > 0) { float w = 0.42f; ax = 1; ay = own ? 0.45f / Math.max(3, len) : 0; az = own ? -0.85f / Math.max(3, len) : 0; for (int s = -1; s < 2; s += 2) for (int n = -1; n < 2; n += 2) { int c = alpha(s * n > 0 ? ink[0] : n > 0 ? ink[1] : ink[2], left); at(0, x, hy, hx, -L, 0, 0, alpha(ink[3], left)); at(1, x, hy, hx, -0.30f * L, w * s, 0, c); at(2, x, hy, hx, 0, 0, 0, alpha(ink[0], left)); at(3, x, hy, hx, -0.34f * L, 0, 0.35f * w * n, c); m.face(SOFT, false, Q, C); }
            for (int i = 0; i < 6; i++) { float f = i / 5f, d = -L * (1.1f - 1.15f * f), e = 0.80f * sin(PI * (0.05f + 0.9f * f)); for (int k = 0; k < 3; k++) { float b = (k - 1) * e; m.node(x + d, hy + ay * d + sy * b, hx + az * d + sz * b, 0.5f + 0.48f * (k - 1), 0.5f, alpha(ink[2], 0.5f * left)); } } m.net(SOFT, true, 3); }
        for (int i = 0, n = m.some(16, 8); i < n; i++) { float q = roll - 0.5f * rnd(i, 21) + (i % 2) * PI, r = 0.10f + 0.16f * rnd(i, 22), l = (1.2f + 2.6f * rnd(i, 23)) * Math.min(1, t / 4), x1 = x - 0.6f - 2.2f * rnd(i, 24) - 0.5f * Math.max(0, a), x0 = Math.max(back, x1 - l), o = 1 - smooth(a / 4); if (x1 - x0 > 0.2f) needle(m, x1, hy + r * sin(q), hx + r * cos(q), x0 - x1, 0.4f * r * sin(q - 0.6f) - (own ? 0.45f * l / Math.max(3, len) : 0), 0.4f * r * cos(q - 0.6f) + (own ? 0.85f * l / Math.max(3, len) : 0), 0.030f * o, 0.2f, ink[3], i % 3 == 0 ? ink[0] : ink[1], false); }
        met = met(len, 24); swing(0, 0, 0, 0, 1.57f - roll, -1, 1, 1); hit(m, len, 0, 0, 0.42f, a, 1, 30); if (met) breaks(m, len - 0.4f, 0, 0, 0.9f, a, 0.10f, 0, 0, 20, 60); if (a > -0.4f) { float X = before(len); slash(m, X, 0, 0, 0.9f, -1, 0.10f, 6.4f, 0.55f, a + 0.4f, 3.2f, 0.6f, 62); wire(m, X, 0, 0, 0.55f, 4.4f, 0.030f, a - 1.2f, 7); }
    }
    private static boolean met(float len, float far) { return len < far - 0.05f; }
    /** A thrust as thin as a needle: in a tick and a half it is nine blocks long, it stands for a moment, then it is gone from the hand outwards; the air it parted runs off to all sides. What stood in it has a hole of light no wider than a finger. */
    private static void thrust(MagicMesh m, float t, float dur, float len, boolean wound) {
        if (wound) { met = met(len, 9); float k = t - 0.5f - len / 6; swing(0, 0, 0, 0, 0.35f, -1, 1, 1); bite(m, len - 0.2f, 0, 0, k, 0.8f, 80); sparks(m, len, 0, 0, k, 26, 12, 0.45f, 81); if (k > 0 && k < 9) m.sprite(SOFT, true, len - 0.34f, 0, 0, 0.30f * (1 - k / 9), 0, ink[0]); return; }
        float hy = own ? -0.42f : 0, hz = own ? 0.62f : 0, tip = len * ease(t / 1.5f), tail = Math.max(own ? 1.1f : 0.5f, len * smooth((t - 3.2f) / 5)), left = 1 - smooth((t - 5) / 5); if (tip - tail > 0.3f) { float f0 = 1 - tail / len, f1 = 1 - tip / len, Y0 = hy * f0, Z0 = hz * f0, DY = hy * f1 - Y0, DZ = hz * f1 - Z0; needle(m, tail, Y0, Z0, tip - tail, DY, DZ, 0.42f * left, 0.75f, alpha(ink[3], 0.35f), alpha(ink[2], 0.45f), true); needle(m, tail, Y0, Z0, tip - tail, DY, DZ, 0.17f * left, 0.80f, ink[3], ink[2], false); needle(m, tail, Y0, Z0, tip - tail, DY, DZ, 0.105f * left, 0.85f, ink[1], ink[0], false); }
        float q0 = t - 1.2f; if (q0 > 0 && q0 < 9) { float o = 1 - q0 / 9, X = before(len); for (int i = 0; i < 18; i++) { float w = TAU * (i + 0.5f * rnd(i, 86)) / 18, r0 = 0.35f + 1.5f * ease(q0 / 6), l = (i % 3 == 0 ? 2.3f : 0.9f) * (0.6f + 0.6f * rnd(i, 87)) * o; needle(m, X, r0 * sin(w), r0 * cos(w), -0.5f * l, l * sin(w), l * cos(w), 0.050f * o, 0.25f, ink[3], i % 2 == 0 ? ink[0] : ink[1], false); } }
        for (int i = 0, n = m.some(54, 26); i < n; i++) { float f = (i + rnd(i, 71)) / n, x = mix(own ? 1.6f : 0.8f, len, f), q = (t - 0.4f - 1.2f * f) / (5 + 3 * rnd(i, 72)), w = TAU * rnd(i, 73), r = 0.08f + (0.25f + 0.65f * rnd(i, 74)) * ease(q), l = 0.5f + 0.9f * rnd(i, 75); if (q <= 0 || q >= 1) continue; needle(m, x + 0.8f * q, r * sin(w), r * cos(w), -l, -0.35f * l * r * sin(w), -0.35f * l * r * cos(w), 0.013f * (1 - q), 0.2f, ink[3], i % 3 == 0 ? ink[1] : ink[0], false); }
        for (int j = 0; j < 3; j++) { float x = 2.2f + 2.6f * j, q = (t - 0.7f - 0.4f * j) / 6; if (q <= 0 || q >= 1 || x > len) continue; float r = 0.25f + 1.0f * ease(q); for (int i = 0; i < 10; i++) { float w = TAU * (i + 0.6f * rnd(i, 76 + j)) / 10, d = 0.30f + 0.3f * rnd(i, 77 + j); needle(m, x - 0.2f * q, r * sin(w), r * cos(w), -0.05f, r * (sin(w + d) - sin(w)), r * (cos(w + d) - cos(w)), 0.020f * (1 - q), 0.5f, ink[2], ink[0], false); } }
    }

    // ------------------------------------------------------------------ Blade Ward, Sword Storm
    /** Seven swords come up out of the ground round him, one after the other, and stand on their guards in the air with their points up; they go round him slowly. When the time is over they spring outwards and break. */
    private static void ward(MagicMesh m, float t, float dur) {
        for (int i = 0; i < 7; i++) { float q = t - 1.1f * i, on = ease(q / 5), off = t - dur + 9 - 0.3f * i, a = TAU * i / 7 + 0.045f * t, r = 1.30f + (off > 0 ? 0.35f * ease(off / 4) : 0), c = cos(a), s = sin(a), y = low + (own ? 0.10f : 0.48f) * on + 0.05f * sin(0.13f * t + 2 * i), tilt = 0.14f + (off > 0 ? 0.5f * ease(off / 4) : 0); if (q <= 0) continue;
            float u = cos(tilt), o = sin(tilt); lies(o * c, u, o * s, -s, 0, c); float left = 1 - smooth((off - 1) / 3); sword(m, r * c, y, r * s, 1.15f, 0.075f, on, left, true); if (off > 1) breaks(m, r * c, y, r * s, 1.1f, off - 1, 0.12f * c, 0.02f, 0.12f * s, 8, 100 + 10 * i);
            if (q < 9) for (int j = 0; j < 5; j++) { float w = TAU * rnd(j, 90 + i), g = ease(q / 9); needle(m, r * c + 0.5f * g * cos(w), low + 0.05f + 0.35f * g * rnd(j, 91 + i), r * s + 0.5f * g * sin(w), 0.14f * cos(w), 0.14f, 0.14f * sin(w), 0.016f * (1 - q / 9), 0.4f, ink[3], ink[1], false); }
            float glint = (t * 0.045f + i * 0.37f) % 1; if (glint < 0.16f && left > 0.5f && on > 0.9f) { float f = glint / 0.16f; m.sprite(SOFT, true, r * c + ax * 1.1f * f, y + ay * 1.1f * f, r * s + az * 1.1f * f, 0.17f, 0, alpha(ink[0], sin(PI * f))); } }
    }
    /** Ten swords race round him, points ahead; every second they are thrown forward half a round, and the round they went stays in the air as a cut. */
    private static void storm(MagicMesh m, float t, float dur, float r) {
        float beat = t / 20, whole = (float) Math.floor(beat), run = 0.9f * (whole + ease((t - 20 * whole) / 6)) * 1.2f + 0.05f * t, off = smooth((t - dur + 8) / 7);
        for (int i = 0; i < 10; i++) { float q = t - 0.5f * i, on = ease(q / 4), a = TAU * i / 10 + run, d = r * (0.55f + 0.32f * rnd(i, 110)) * (0.5f + 0.5f * on), y = low + 0.55f + 1.7f * rnd(i, 111) + 0.12f * sin(0.2f * t + i), c = cos(a), s = sin(a); if (q <= 0) continue; if (own) y = Math.min(y, low + 1.25f); lies(-s, 0, c, c * 0.35f, 0.937f, s * 0.35f); sword(m, d * c, y, d * s, 1.35f, 0.10f, on, 1 - off, true);
            for (int j = 0; j < 3; j++) { float l = 0.10f + 0.16f * rnd(j + 3 * i, 112) + 0.3f * (1 - ease((t - 20 * whole) / 9)), g = 0.05f * (j - 1); float X0 = d * cos(a - 0.05f), Z0 = d * sin(a - 0.05f); needle(m, X0, y + g, Z0, d * cos(a - 0.05f - l) - X0, 0, d * sin(a - 0.05f - l) - Z0, 0.015f * on * (1 - off), 0.2f, ink[3], j == 1 ? ink[0] : ink[1], false); } }
        for (int b = 0; 20 * b < dur - 8; b++) { float k = t - 20 * b - 1; if (k <= 0 || k > 12) continue; for (int j = 0; j < 3; j++) { swing(0, low + 0.75f + 0.55f * j, 0, 2.1f * j + 1.3f * b, 0.10f * (j - 1), -1.7f, 1.6f, 3); stroke(m, k - 0.6f * j, r * (0.86f + 0.05f * j), 0.95f, -0.15f, own ? 0.3f : 0.5f, 3, 120 + 30 * j + b); } swing(0, low + 0.75f, 0, 1.3f * b, 0, -1.7f, 1.6f, 3); gust(m, k, 0.8f * r, 30, 14, 230 + b); }
    }

    // ------------------------------------------------------------------ Skyfall Blades
    /** The sky splits over the place, and five swords as long as two men fall out of the split, four ticks apart, each where the blow is; they stay in the ground a moment and break from the grip down. */
    private static void skyfall(MagicMesh m, float t, float dur, float r) {
        float top = 6.6f; line(-1.15f * r, top, -0.6f, 1.15f * r, top, 0.6f, -0.1f, 0, 1, 0, 1, 0); rift(m, 0, 1, 1, ease(t / 2), gape(t, 21), 1.35f, 0.5f, t, 18, 240); shards(m, 0, 1, 1, t - 0.5f, 0.8f, 10, 260); bent();
        for (int k = 0; k < 5; k++) { float land = Math.max(1, 4 * k), q = t - land, ring = r * 0.8f * (0.35f + 0.13f * k), a = 2.4f * k, x = cos(a) * ring, z = sin(a) * ring, L = 3.1f + 0.4f * (k % 2), deep = 0.35f, off = t - dur + 14 - 1.5f * k, lean = 0.12f * (rnd(k, 270) - 0.5f), up = Math.max(0, -q * 3.6f), y = low + L - deep + up; if (y > top + 0.4f) continue;
            float c = (float) Math.sqrt(1 - lean * lean), shake = q > 0 ? 0.05f * sin(3 * q) * (float) Math.exp(-q / 3) : 0; falls(m, x, z, lean + shake, 0.55f * (k % 3 - 1)); float left = 1 - smooth(off / 4); sword(m, x - (lean + shake) * L, y, z, L, 0.25f, 1, left, true);
            if (q < 4) for (int i = 0; i < 5; i++) { float w = TAU * i / 5, h0 = y + 0.6f, h1 = Math.min(top, h0 + 3.5f * (1 - smooth(q / 4))); if (h1 > h0 + 0.2f) needle(m, x + 0.16f * cos(w), h0, z + 0.16f * sin(w), 0, h1 - h0, 0, 0.040f * (1 - smooth(q / 4)), 0.15f, ink[3], ink[0], false); }
            if (off > 0) breaks(m, x, y, z, L - deep, off, 0, 0.05f, 0, 12, 280 + 7 * k); if (q <= 0) continue; strikes(m, x, z, q, 1.7f, smooth((t - dur + 10) / 8), 300 + 20 * k); }
    }
    /** A sword has gone into the ground here: cracks with light in them, clods and dust to all sides, sparks. */
    private static void strikes(MagicMesh m, float x, float z, float q, float big, float shut, int salt) {
        met = true; swing(x, low + 0.1f, z, TAU * rnd(salt, 1), 1.2f, -1, 1, 1); sparks(m, x, low + 0.12f, z, q, 20, 10, 0.42f, salt); float heat = 1 - smooth((q - 2) / 9); if (shut < 1) for (int i = 0; i < 5; i++) { float w = TAU * (i + 0.7f * rnd(i, salt + 1)) / 5, l = big * (0.5f + 0.6f * rnd(i, salt + 2)) * ease(q / 1.5f), e = 0.07f * big * (1 - shut); int c = blend(SOIL, ink[1], 0.85f * heat); m.node(x - e * sin(w), low + 0.008f, z + e * cos(w), .5f, .5f, c); m.node(x + e * sin(w), low + 0.008f, z - e * cos(w), .5f, .5f, c); m.node(x + l * cos(w), low + 0.008f, z + l * sin(w), .5f, .5f, SOIL); m.node(x + l * cos(w), low + 0.008f, z + l * sin(w), .5f, .5f, SOIL); m.net(SOFT, false, 2); }
        float d = q / 11; if (d < 1) for (int i = 0; i < 9; i++) { float w = TAU * (i + rnd(i, salt + 3)) / 9, o = big * ease(d) * (0.6f + 0.9f * rnd(i, salt + 4)), h = big * 0.8f * rnd(i, salt + 5) * 4 * d * (1 - d), c = cos(w), s = sin(w); if (i % 3 > 0) m.sprite(SMOKE, false, x + o * c, low + 0.15f + 0.4f * h, z + o * s, big * (0.18f + 0.38f * ease(d)), i + d, alpha(DUST, 0.7f * smooth(d * 9) * (1 - d * d))); else needle(m, x + o * c, low + 0.05f + h, z + o * s, 0.10f * c, 0.10f - 0.2f * d, 0.10f * s, 0.04f, 0.4f, SOIL, 0xFF7A5A3A, false); }
    }

    // ------------------------------------------------------------------ the two swords that are drawn from the grimoire: only the light of the drawing
    private static final float HIP_X = 0.15f, HIP_Y = 0.95f, HIP_Z = 0.5f, GIVE = 12;
    /** Nothing of the sword itself. The Dweller takes: light from all round runs into the book until the hilt comes. The Destroyer gives: the book splits, and splinters and a hard ring of dust are thrown out as the hilt comes. The hand's way from the hip up is one short cut of light. */
    private static void drawn(MagicMesh m, boolean dweller, float t, float dur) {
        float y = low + HIP_Y, k = t - GIVE, on = ease(t / 5) * (1 - smooth((k - 1) / 6)), shine = 0.75f + 0.25f * sin(1.7f * t);
        if (on > 0.02f) { float h = (dweller ? 0.34f : 0.42f) * on; needle(m, HIP_X, y - h, HIP_Z, 0, 2 * h, 0, 0.055f * on * shine, 0.5f, ink[3], ink[2], false); needle(m, HIP_X, y - h, HIP_Z, 0, 2 * h, 0, 0.026f * on, 0.5f, ink[1], ink[0], false); m.sprite(SOFT, true, HIP_X, y, HIP_Z, 0.42f * on, 0, alpha(ink[2], 0.6f * shine)); }
        if (dweller) { for (int i = 0, n = m.some(44, 20); i < n; i++) { float born = 9 * rnd(i, 401), q = (t - born) / (5 + 2 * rnd(i, 402)); if (q <= 0 || q >= 1) continue; float g = 1 - q * q, w = TAU * rnd(i, 403) + 1.8f * q, d = g * (0.8f + 1.3f * rnd(i, 404)), up = g * 1.5f * (rnd(i, 405) - 0.4f), c = cos(w), s = sin(w), l = 0.45f * (0.3f + 0.7f * g); needle(m, HIP_X + d * c, Math.max(low + 0.03f, y + up), HIP_Z + d * s, l * (c + 0.7f * s), l * up / Math.max(0.3f, d), l * (s - 0.7f * c), 0.020f * sin(PI * q), 0.3f, ink[3], i % 3 == 0 ? ink[1] : ink[0], false); } }
        else { line(HIP_X, y - 0.5f, HIP_Z, HIP_X, y + 0.5f, HIP_Z, 0.8f, 0, 0.6f, 0, 0, 0.4f); if (t > 4) rift(m, 0, 1, 1, ease((t - 4) / 3), gape(t - 4, GIVE), 0.16f, 0.3f, t, 10, 410); bent(); if (k > 0) { lies(0, 1, 0, 1, 0, 0); for (int i = 0; i < 3; i++) breaks(m, HIP_X, y - 0.4f, HIP_Z, 0.8f, k, 0.18f * cos(2.1f * i), 0.04f, 0.18f * sin(2.1f * i), 8, 420 + 9 * i); float d = k / 11; if (d < 1) for (int i = 0; i < 12; i++) { float w = TAU * (i + 0.5f * rnd(i, 450)) / 12, r = 0.5f + 1.3f * ease(d); m.sprite(SMOKE, false, r * cos(w), low + 0.14f + 0.2f * d, r * sin(w), 0.14f + 0.30f * ease(d), i + d, alpha(DUST, 0.6f * smooth(d * 8) * (1 - d * d))); } } }
        if (k > 0) { met = true; swing(0.05f, y + 0.05f, 0.25f, 0.45f, dweller ? 0.95f : 0.65f, -1.5f, 1.1f, 2.2f); stroke(m, k, dweller ? 1.25f : 1.45f, dweller ? 0.36f : 0.55f, -0.06f, 0.6f, 2.6f, 460); sparks(m, HIP_X, y, HIP_Z, k, dweller ? 14 : 26, 8, 0.24f, 470); }
    }

    // ------------------------------------------------------------------ Ultimate Sword Magic: Thousand Blades Heaven
    private static final int MANY = 76;
    /** How far the swords stand ready, a share of the radius; the three rains fall ten ticks apart, as the blows do. */
    private static float wave(int i) { return i % 9 < 4 ? 0 : i % 9 < 7 ? 10 : 20; }
    /** One after the other, faster and faster, swords light up high over the place, all with their points down, until the sky is full of them; last of all one as long as a tree over the middle. Then they come down in three rains. */
    private static void thousand(MagicMesh m, float t, float dur, float r) {
        float k = t - FALL, end = t - dur;
        for (int i = 0; i < MANY; i++) { float born = 8 + 118 * (float) Math.pow(i / (MANY - 1f), 0.62f), q = t - born; if (q <= 0) continue; float d = (float) Math.sqrt(mix(20, 0.9f * r * r, (i + 0.6f) / MANY)), a = 2.39996f * i, x = d * cos(a), z = d * sin(a), hang = 4.5f + 3.2f * rnd(i, 501) - 2.6f * d / r, L = 2.9f + 1.5f * rnd(i, 502), land = wave(i) + 0.8f + 2.0f * rnd(i, 503), f = k - land, up = f < 0 ? Math.min(hang, -f * 4.2f) : 0, w = 0.27f + 0.07f * rnd(i, 504), calm = smooth((k + 14) / 10);
            float lx = 0.10f * (rnd(i, 505) - 0.5f), y = low + up + L - 0.35f + (up >= hang ? 0.12f * (1 - calm) * sin(0.09f * t + i) + 0.5f * smooth((k + 8) / 8) * (k < land ? 1 : 0) : 0), off = end + 22 - 12 * rnd(i, 506); float left = 1 - smooth(off / 5); if (left <= 0) continue; falls(m, x, z, lx, 1.1f * (rnd(i, 507) - 0.5f)); sword(m, x - lx * L, y, z, L, w, ease(q / 5), left, false);
            if (q < 6) m.sprite(SOFT, true, x, y, z, 0.7f * (1 - q / 6), 0, ink[1]); if (f < 2 && up < hang) needle(m, x, y + 0.3f, z, 0, 3.2f * (1 - clamp(f / 2)), 0, 0.045f, 0.1f, ink[3], ink[0], false);
            if (f > 0 && f < 9) { float g = f / 9; for (int j = 0; j < 2; j++) { float o = 0.7f * ease(g), v = 2.4f * i + PI * j; m.sprite(SMOKE, false, x + o * cos(v), low + 0.25f + 0.3f * g, z + o * sin(v), 0.25f + 0.6f * ease(g), i + j + g, alpha(DUST, 0.7f * smooth(g * 9) * (1 - g * g))); } if (f < 3) m.sprite(SOFT, true, x, low + 0.25f, z, 0.9f * (1 - f / 3), 0, ink[1]); } }
        // the great one: it stands over the place a third of the way ahead of him, never over himself
        float q = t - 96, X0 = 0.72f * r, L = 8, up = k < -0.2f ? 4.6f : Math.max(0, 4.6f - 2.6f * (k + 0.2f)), f = k - 1.8f, y = low + up + L - 1.0f, left = 1 - smooth((end + 12) / 8); if (q > 0 && left > 0) { falls(m, X0, 0, 0, 0.25f); sword(m, X0, y, 0, L, 0.62f, ease(q / 30), left, true); if (f > 0) strikes(m, X0, 0, f, 2.6f, smooth((end + 12) / 10), 520); if (end > -10) breaks(m, X0, y, 0, L - 1, end + 10, 0, 0.05f, 0, 20, 540); }
        if (f > 0) { float shut = smooth((end + 11) / 10); for (int i = 0; i < 6; i++) { float a = TAU * (i + 0.5f * rnd(i, 551)) / 6, far = 5 + 5 * rnd(i, 552), v = 1.2f + 4 * f; crack(m, X0, a, Math.min(far, v), 0.22f, 1 - smooth((f - 4) / 16), shut, 560 + i); } }
        // light runs up from the ground to them while he stands there
        if (t > 12 && k < 0) for (int i = 0, n = m.some(30, 14); i < n; i++) { float per = 22 + 14 * rnd(i, 571), g = ((t + per * rnd(i, 572)) % per) / per, a = TAU * rnd(i, 573), d = r * (0.12f + 0.7f * rnd(i, 574)), s = sin(PI * g) * smooth((t - 12) / 20); needle(m, d * cos(a), low + 8 * g * g, d * sin(a), 0, 0.5f + 1.4f * g, 0, 0.022f * s, 0.7f, ink[3], i % 2 == 0 ? ink[0] : ink[1], false); }
    }
    /** A crack that runs out over the ground from the great sword. */
    private static void crack(MagicMesh m, float x0, float a, float far, float w, float hot, float shut, int salt) {
        if (shut >= 1 || far < 1.3f) return; float c = cos(a), s = sin(a); for (int pass = 0; pass < 2; pass++) { if (pass == 1 && hot < 0.02f) break; for (int i = 0; i <= 8; i++) { float f = i / 8f, d = mix(0.6f, far, f), b = w * (pass == 0 ? 1 : 0.4f * hot) * (1 - f) * (0.6f + 0.8f * rnd(i, salt)) * (1 - shut), j = 0.35f * (rnd(i, salt + 1) - 0.5f) * smooth(4 * f), X = x0 + c * d - s * j, Z = s * d + c * j, y = low + 0.006f + 0.006f * pass; int q = pass == 0 ? SOIL : blend(ink[3], ink[0], hot); m.node(X - s * b, y, Z + c * b, .5f, .5f, q); m.node(X + s * b, y, Z - c * b, .5f, .5f, q); } m.net(SOFT, false, 2); }
    }
}
