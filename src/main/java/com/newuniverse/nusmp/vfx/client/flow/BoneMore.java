package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.BoneSpells.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** The other pages of Bone Magic, out of the same hard staves: sprouts, the blade, the branching stem, thorns, the long spike, the wall, splinters, what knits, the forest, the ribs, the grave and the cathedral. */
final class BoneMore extends MagicArt {
    private static final String[] PAGES = {};
    private static final int SPROUT = 0, BLADE = 1, BRANCH = 2, THICKET = 3, EXTEND = 4, WALL = 5, SPLINTER = 6, REGROW = 7, FOREST = 8, RIBS = 9, GRAVE = 10, CHURCH = 11;
    /** The pages lie in {@link BoneSpells}. */
    @Override String[] pages() { return PAGES; }
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) { G = -1.5f; switch (spell) { case SPROUT -> sprout(m, t, dur, len); case BLADE -> blade(m, t, dur, len); case BRANCH -> branch(m, t, dur, len); case EXTEND -> extend(m, t, dur, len); default -> { return false; } } return true; }
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) { G = 0.02f; switch (spell) { case THICKET -> thicket(m, t, dur, r); case WALL -> wall(m, t, dur); case SPLINTER -> splinter(m, t, dur, r); case FOREST -> forest(m, t, dur, r); case RIBS -> ribs(m, t, dur, r); case GRAVE -> grave(m, t, dur, r); case CHURCH -> church(m, dur > 99 ? t + VAULT - dur : t + VAULT, dur > 99 ? VAULT : VAULT + dur, r); default -> { return false; } } return true; }
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) { G = -0.97f; if (spell != REGROW) return false; regrow(m, t, dur); return true; }
    @Override float blow(int spell, float dur) { return switch (spell) { case SPROUT, BLADE, EXTEND, SPLINTER, RIBS -> 1.5f; case THICKET, FOREST, GRAVE -> 2; case CHURCH -> dur > 99 ? -1 : 0.5f; default -> -1; }; }
    @Override float seek(int spell, int part, float size) { return switch (spell) { case SPROUT -> 7; case BLADE -> 4.5f; case EXTEND -> 15; case THICKET, SPLINTER, FOREST, RIBS, GRAVE -> size; case CHURCH -> size; default -> 0; }; }

    /** Everybody it struck, at most four: dry splinters and dust fly off them. {@code wide} = half the way across it reaches (0 = all round), {@code beat} = again every so many ticks (0 = once). */
    private static void foes(MagicMesh m, float t, float wide, float far, float slow, float beat, float until) {
        for (int i = 0, k = Math.min(SITE.foes, 4); i < k; i++) { float x = SITE.x[i], z = SITE.z[i]; if (SITE.friend[i] || wide > 0 && (x < 0 || Math.abs(z) > wide || x > far + 0.8f)) continue; float e = t - 1.4f - slow * Math.max(0, x); if (beat > 0) { if (e > until) continue; e = e < 0 ? e : e % beat; } if (e > 0 && e < 10) struck(m, x, SITE.y[i] + 0.55f * SITE.high[i], z, SITE.high[i] / 2, e, i); }
    }
    private static void struck(MagicMesh m, float x, float y, float z, float s, float e, int salt) {
        for (int i = 0; i < 7; i++) { float a = TAU * (i + rnd(i, 400 + salt)) / 7, c = cos(a), q = sin(a); fling(m, x, y, z, c * 0.13f * s, 0.05f + 0.08f * rnd(i, 401), q * 0.13f * s, e, 6, 0.10f * s, i + salt); if (e < 3) { float r0 = (0.25f + 0.22f * e) * s, r1 = r0 + 0.5f * s * ease(e / 1.2f); pull(m, x + c * r0, y + (rnd(i, 402) - 0.4f) * r0, z + q * r0, x + c * r1, y + (rnd(i, 402) - 0.4f) * r1, z + q * r1, 0.04f * (1 - e / 3), CHALK, i % 2 == 0 ? CHALK : INK); } }
        for (int i = 0; i < 3; i++) dust(m, x + (rnd(i, 403) - 0.5f) * s, y + (rnd(i, 404) - 0.5f) * s, z + (rnd(i, 405) - 0.5f) * s, (0.14f + 0.03f * e) * s, i, 0.8f * (1 - e / 9));
    }

    // ------------------------------------------------------------------ Bone Sprout
    /** Short spikes come up one after the other along the ground, each a little taller and all of them leaning on ahead. */
    private static void sprout(MagicMesh m, float t, float dur, float len) {
        for (int i = 0; i < 9; i++) { float f = i / 8f, e = t + 1.3f - 0.22f * i, x = mix(1.1f, len - 0.2f, f), z = (i % 2 == 0 ? 0.26f : -0.26f) * (0.6f + 0.6f * rnd(i, 410)), h = mix(0.75f, 1.75f, f) * (0.85f + 0.3f * rnd(i, 411)), off = dur - 13 + 0.5f * i + 1.3f - 0.22f * i;
            fang(m, x, G - 0.25f, z, x + 0.55f * h, G + h, z * 1.6f, 0.10f + 0.05f * f, e, 1.5f, off, 3, 412 + 5 * i); split(m, x - 0.3f, z * 0.5f, 0.35f * (rnd(i, 413) - 0.5f), 0.9f * ease(e / 1.5f) * (1 - smooth((t - dur + 5) / 5)), 0.12f, 0.004f + 0.001f * i);
            clods(m, x, z, 0.4f, 0.9f, 0.09f, e, 1 - smooth((t - dur + 7) / 5), 3, 460 + i); if (i % 2 == 0) ring(m, x, z, 0.35f, 0.24f, e - 0.3f, 8, 3, 470 + i); if (e < 5) { float k = ease(e / 1.6f), q = clamp((e - 1) / 2.4f); if (q < 1) pull(m, x + 0.55f * h * q, G + h * 1.3f * q, z, x + 0.55f * h * k, G + h * 1.3f * k, z, 0.045f, INK, CHALK); } }
        foes(m, t, 1.3f, len, 0.2f, 0, 0);
    }

    // ------------------------------------------------------------------ Bone Blade
    /** A flat blade of bone as long as the reach, bent backwards like a sabre: a thick spine, a pale hollow-ground edge with nicks. It is swung once from the right to the left and splinters. */
    private static void blade(MagicMesh m, float t, float dur, float len) {
        float sw = ease((t + 0.8f) / 3.4f), a = mix(1.30f, -1.15f, sw) - 0.12f * ease((t - 2.4f) / 5), off = t - 9, L = len - 0.45f, X0 = 0.60f * cos(a), Z0 = 0.60f * sin(a) + 0.12f, tilt = 0.34f, y = -0.42f;
        if (off < 0) {
            int N = 7; for (int i = 0; i <= N; i++) { float f = i / (float) N, b = a + 0.42f * f * f, r = L * f; to(X0 + cos(b) * r, y + tilt * sin(b) * r, Z0 + sin(b) * r, i == N ? 0 : 0.10f * (i % 2 == 0 ? 1.15f : 0.86f) * (1 - 0.45f * f)); } stave(m, 4, 480, WHITE);
            // the flat of it stands half upright, the edge ahead and low
            for (int i = 0; i <= N; i++) { float f = i / (float) N, b = a + 0.42f * f * f, r = L * f, w = (0.74f - 0.12f * f) * (float) Math.pow(clamp((1 - f) * 2.6f), 0.7) * clamp(0.35f + f * 5) - (i % 3 == 1 ? 0.08f : 0), nx = sin(b) * 0.66f, ny = -0.75f, nz = -cos(b) * 0.66f, x = X0 + cos(b) * r, z = Z0 + sin(b) * r, h = y + tilt * sin(b) * r, v = (386 + 58 * f) / 512; m.node(x, h, z, 18 / 512f, v, 0xFFC4BCAC); m.node(x + nx * w * 0.6f, h + ny * w * 0.6f, z + nz * w * 0.6f, 26 / 512f, v, 0xFFE6E0D2); m.node(x + nx * w, h + ny * w, z + nz * w, 31 / 512f, v, WHITE); w += 0.045f; m.node(x + nx * w, h + ny * w, z + nz * w, 460 / 512f, 388 / 512f, INK); } m.net(KIT, false, 4);
            for (int i = 0; i < 4; i++) if (place(X0 + cos(a) * L * (0.08f + 0.17f * i), y + tilt * sin(a) * L * (0.08f + 0.17f * i), Z0 + sin(a) * L * (0.08f + 0.17f * i), cos(a), 0.02f, sin(a), 0.3f, 0.06f, 0, 484 + i)) spur(m, 0.2f, i % 2 == 0 ? 1.6f : -0.9f, 0.40f - 0.06f * i, 0.055f, 1, true, 484 + i);
        } else for (int i = 0; i < 5; i++) { float f = (i + 0.05f) / 5, b = a + 0.42f * f * f, r = L * f; if (place(X0 + cos(b) * r, y + tilt * sin(b) * r, Z0 + sin(b) * r, cos(b), 0.03f, sin(b), L * 0.19f, 0.09f, off - 0.5f * (4 - i) + 0.6f, 490 + i)) { run(m, 1, 0.12f, 0.10f, i == 4, 490 + i); hollow(m, 0, 0.11f); if (i < 4) hollow(m, 1, 0.10f); } fling(m, X0 + cos(b) * r, y, Z0 + sin(b) * r, 0.05f * (rnd(i, 491) - 0.5f), 0.06f, 0.05f * (rnd(i, 492) - 0.5f), off, 8, 0.16f, i); fling(m, X0 + cos(b) * r, y - 0.3f, Z0 + sin(b) * r, 0.07f * (rnd(i, 493) - 0.5f), 0.04f, 0.07f * (rnd(i, 494) - 0.5f), off, 8, 0.20f, i + 1); }
        // the way it went, slanting down from the right: a broad pale cut with ink on both sides, dust behind it
        float eat = clamp((t - 2.6f) / 6), lead = a + 0.38f; if (t > -0.4f && eat < 1 && lead < 1.55f) { for (int i = 0; i <= 12; i++) { float q = mix(eat, 1, i / 12f), b = mix(1.60f, lead, q), r = 0.6f + L, w = (0.10f + 0.95f * q) * (1 - eat) * sin(PI * clamp(0.03f + 0.95f * i / 12f)), c = cos(b), s = sin(b); for (int k = 0; k < 4; k++) { float d = r - (k == 0 ? 0 : k == 1 ? 0.10f : k == 2 ? 0.55f : 1) * w; m.node(c * d, y + tilt * s * d - 0.05f * k * w, Z0 + s * d, 0.5f, 0.5f, k == 0 ? INK : k == 1 ? WHITE : k == 2 ? alpha(CHALK, 0.75f) : 0x00F4F1E8); } } m.net(SOFT, false, 4);
            for (int k = 0; k < 3; k++) { float r = L * (0.80f - 0.20f * k); for (int i = 0; i <= 10; i++) { float q = mix(eat, 1, i / 10f), b = mix(1.5f, lead - 0.1f * k, q); m.point(cos(b) * r, y + tilt * sin(b) * r, Z0 + sin(b) * r, 0.055f * sin(PI * clamp(0.04f + 0.96f * i / 10f)), k == 1 ? CHALK : INK); } m.ribbon(SOFT, false, 0, 0.5f); } }
        for (int i = 0; i < 8; i++) { float f = (i + 0.5f) / 8, e = t + 0.4f - 2.6f * f, b = mix(1.3f, -1.1f, f), r = len * 0.85f; if (e > 0 && e < 9) dust(m, cos(b) * r, y + tilt * sin(b) * r + 0.02f * e, sin(b) * r, 0.15f + 0.04f * e, i, 0.7f * (1 - e / 9)); }
        foes(m, t, 3.4f, len, 0.05f, 0, 0);
    }

    // ------------------------------------------------------------------ Branching Bone
    /** One stem shoots from the palm and forks into four, and each of the four throws spurs of its own on the way to its point. */
    private static void branch(MagicMesh m, float t, float dur, float len) {
        float hx = hand[0], hy = hand[1], hz = hand[2], S = Math.min(3.0f, len * 0.3f), off = 12, e = t + 1.2f; int near = len < 6 ? 2 : 3;
        for (int k = 0; k < 2; k++) if (place(hx + k * S * 0.48f, hy + 0.06f * k, hz - 0.05f * k, 1, k == 0 ? 0.05f : -0.03f, k == 0 ? -0.05f : 0.02f, S * 0.54f, 0.15f, t - off - 2 + k, 500 + k)) { run(m, jerk(e / 1.4f - k * 0.5f, 2), 0.105f + 0.025f * k, 0.115f + 0.01f * k, false, 500 + k); spur(m, 0.55f, 0.8f + 2.2f * k, 0.5f, 0.07f, ease(t - 0.5f * k), true, 502 + k); if (t > off) hollow(m, 1, 0.13f); }
        for (int k = 0; k < 4; k++) { float o = (k - 1.5f) * 0.12f, out = Math.max(2.2f, len / 3.2f), x = hx + S, ex = len * (0.94f + 0.08f * (k % 2)), ey = Math.abs(o) * 0.5f * len + (k % 2 == 0 ? 0.10f : -0.15f), ez = o * len;
            fang(m, x - 0.1f, hy + 0.03f, hz - 0.03f, ex, ey, ez, 0.105f + 0.02f * (k % 2), t - 0.2f, out, off + 0.8f * k - 0.2f, near, 510 + 5 * k); float at = t - out + 0.4f; if (at > 0 && at < 9) { for (int i = 0; i < 4; i++) fling(m, ex, ey, ez, -0.05f - 0.10f * rnd(i, 511), 0.10f * (rnd(i, 512) - 0.2f), 0.16f * (rnd(i, 513) - 0.5f), at, 6, 0.09f, i + k); dust(m, ex - 0.2f, ey, ez, 0.16f + 0.04f * at, k, 0.8f * (1 - at / 9)); }
            if (t < 6) { float a = ease(t / out), b = clamp((t - 1.5f) / 4); pull(m, mix(x, ex, b), mix(hy, ey, b), mix(hz, ez, b), mix(x, ex, a), mix(hy, ey, a), mix(hz, ez, a), 0.06f, INK, CHALK); } }
        for (int i = 0; i < 5; i++) { float a = TAU * i / 5; if (e > 0 && e < 8) fling(m, hx + 0.1f, hy, hz, 0.12f, sin(a) * 0.09f + 0.04f, cos(a) * 0.09f, e, 6, 0.06f, i); }
    }

    // ------------------------------------------------------------------ Bone Thicket
    /** A low bed of thorns: short staves that lean over each other every way, and at every beat (12 ticks) they jerk up and rake again. */
    private static void thicket(MagicMesh m, float t, float dur, float r) {
        float off = dur - 12; int k = m.some(26, 13);
        for (int i = 0; i < k; i++) { float a = i * 2.39996f, d = r * 0.93f * (float) Math.sqrt((i + 0.4f) / k), x = cos(a) * d, z = sin(a) * d, b = a + 1.2f + 2.4f * rnd(i, 530), h = 0.6f + 0.65f * rnd(i, 531), beat = t < 3 ? 0 : frac((t - 0.6f * rnd(i, 532)) / 12) * 12, up = t < off ? 0.28f * ease(beat / 1.2f) * (1 - smooth((beat - 2) / 6)) : 0, l = 0.55f + 0.5f * rnd(i, 533);
            fang(m, x, G - 0.3f, z, x + cos(b) * l, G + h + up, z + sin(b) * l, 0.075f + 0.03f * rnd(i, 534), t + 1.5f - 0.5f * d / r, 1.6f, off + 2 * rnd(i, 535) + 1.5f - 0.5f * d / r, 2, 540 + 5 * i); if (i % 3 == 0) split(m, x, z, b, 1.1f * ease(t / 2) * (1 - smooth((t - dur + 5) / 5)), 0.11f, 0.004f + 0.0007f * i); }
        for (int b = 0; b * 12 < off; b++) { float e = t - b * 12 + (b == 0 ? 0.6f : 0); if (e > 0 && e < 12) { ring(m, 0, 0, r * 0.55f, 0.26f, e, 9, b == 0 ? 14 : 8, 536 + b); clods(m, 0, 0, r * 0.7f, b == 0 ? 1.1f : 0.6f, 0.09f, e, 1 - smooth((e - 8) / 4), b == 0 ? 12 : 6, 538 + b); } }
        foes(m, t, 0, 0, 0, 12, off);
    }

    // ------------------------------------------------------------------ Extending Bone
    /** One long jointed spike: it is shot out of the palm in a single jerk, its whole length, stands a moment, and is drawn back in joint by joint. */
    private static void extend(MagicMesh m, float t, float dur, float len) {
        float hx = hand[0] + 0.1f, hy = hand[1], hz = hand[2], L = (len - hx) * jerk((t + 1.0f) / 2.2f, 2) * (1 - smooth((t - 9) / (dur - 12))), s = (len - hx) / 7, vyy = (0.04f - hy) / (len - hx), vzz = -hz / (len - hx); if (L < 0.1f && t > 5) return;
        for (int i = 0; i < 7; i++) { float b = L - i * s, a = Math.max(0, b - s); if (b <= 0.05f) break; float o = 0.055f * (i % 2 == 0 ? 1 : -1), w = 0.085f - 0.004f * i; if (!place(hx + a, hy + vyy * a + (i == 0 ? 0 : o * 0.5f), hz + vzz * a - o, 1, vyy, vzz + 2 * o / s, b - a, w, 0, 700 + i)) continue; run(m, 1, w * 1.1f, w, i == 0, 700 + i); if (b - a > s * 0.7f && i > 0) spur(m, 0.80f, 1.57f * i + 0.5f, 0.32f, w * 0.6f, 1, i % 2 == 0, 710 + i); if (a > 1.5f && b - a > s * 0.95f) hollow(m, 0, w * 1.2f); }
        float X = hx + L; if (t < 7) { float q = clamp((t - 1) / 5); for (int d = 0; d < 3; d++) { float a = TAU * d / 3 + 0.4f; pull(m, mix(hx, X, q), hy + vyy * L * q + 0.16f * sin(a), hz + vzz * L * q + 0.16f * cos(a), X - 0.6f, hy + vyy * L + 0.10f * sin(a), hz + vzz * L + 0.10f * cos(a), 0.035f, INK, CHALK); } }
        for (int k = 0; k < 7; k++) { float e = t + 0.4f - 0.2f * k, x = mix(1.3f, len, k / 6f); if (e > 0 && e < 8 && x < X + 1) { dust(m, x, hy + vyy * x, hz + vzz * x, 0.10f + 0.045f * e, k, 0.65f * (1 - e / 8)); if (k % 2 == 1) fling(m, x, hy, hz + vzz * x, 0.05f, 0.05f, 0.12f * (k % 4 == 1 ? 1 : -1), e, 7, 0.08f, k); } }
        float at = t - 1.2f; if (at > 0 && at < 9) for (int i = 0; i < 7; i++) { float a = TAU * i / 7; fling(m, len, 0, 0, -0.05f - 0.10f * rnd(i, 720), sin(a) * 0.12f + 0.04f, cos(a) * 0.12f, at, 7, 0.11f, i); if (at < 3) pull(m, len, sin(a) * 0.2f, cos(a) * 0.2f, len - 0.4f * at, sin(a) * (0.4f + 0.3f * at), cos(a) * (0.4f + 0.3f * at), 0.04f * (1 - at / 3), CHALK, i % 2 == 0 ? CHALK : INK); }
        foes(m, t, 1.3f, len, 0.06f, 0, 0);
    }

    // ------------------------------------------------------------------ Ossuary Wall
    /** Sent from the left end of the wall. Upright shafts, grown together shoulder to shoulder on both faces of the wall, tied by short bars; at the end they crack off from the top down. */
    private static void wall(MagicMesh m, float t, float dur) {
        float off = dur - 13; for (int i = 0; i < 14; i++) { int s = i % 2 == 0 ? 1 : -1; float f = (i / 2 + (s < 0 ? 0.5f : 0)) / 6.5f, z = mix(-0.15f, 4.15f, f), x = s * 0.60f, h = 3.0f + 0.55f * rnd(i, 730) - 0.5f * Math.abs(f - 0.5f), late = 0.5f * Math.abs(i - 7) * 0.3f; fang(m, x * 1.12f, G - 0.3f, z, x * 0.86f, h, z + 0.16f * (rnd(i, 731) - 0.5f), 0.19f + 0.05f * rnd(i, 732), t + 1.3f - late, 2.2f, off + 2.2f * rnd(i, 733) + 1.3f - late, i % 3 == 0 ? 3 : 2, 740 + 5 * i); if (i % 2 == 0) clods(m, x * 1.5f, z, 0.35f, 0.9f, 0.09f, t + 1 - late, 1 - smooth((t - 22) / 6), 3, 815 + i); }
        for (int i = 0; i < 6; i++) { int s = i % 2 == 0 ? 1 : -1; float z = 0.3f + 0.95f * (i / 2) + 0.2f * (s + 1), y = 0.75f + 0.8f * (i * 2 % 3), g = jerk((t - 2.2f - 0.35f * i) / 1.3f, 2); if (g > 0 && place(s * 0.80f, y, z, 0, 0.18f * s, 1, 1.25f, 0.075f, t - off - 1.2f * (3 - y), 820 + i)) run(m, g, 0.080f, 0.070f, false, 820 + i); }
        ring(m, 0.5f, 2, 1.6f, 0.34f, t + 0.7f, 10, 12, 830); ring(m, 0, 2, 1.6f, 0.38f, t - off - 6, 10, 11, 831);
    }

    // ------------------------------------------------------------------ Splinter Burst
    /** A hoop of slivers bursts off the caster, flat, every one straight outwards; they stick in the ground at the rim, slanting, and crumble. */
    private static void splinter(MagicMesh m, float t, float dur, float r) {
        int k = m.some(28, 16); float fly = ease((t + 0.8f) / 3.2f);
        for (int i = 0; i < k; i++) { float a = TAU * (i + 0.6f * rnd(i, 840)) / k, c = cos(a), s = sin(a), far = r * (0.80f + 0.24f * rnd(i, 841)), l = 0.75f + 0.55f * rnd(i, 842), d = mix(0.45f, far, fly), sink = smooth((t - 1.6f) / 1.8f), y = mix(1.05f + 0.35f * (rnd(i, 843) - 0.5f), G + 0.42f * l, sink), dip = mix(0.02f, -0.75f, sink); if (Math.abs(a > PI ? a - TAU : a) < 0.5f) y -= 0.25f * (1 - sink); 
            if (!place(c * (d - l * 0.6f), y - dip * l * 0.4f, s * (d - l * 0.6f), c, dip, s, l, 0.06f, t - dur + 13 - 2 * rnd(i, 844), 850 + i)) continue; float w = 0.052f + 0.022f * rnd(i, 845); to(bx, by, bz, w * 0.7f * left); to(bx + dx * l * 0.28f, by + dy * l * 0.28f, bz + dz * l * 0.28f, w * 1.25f * left); to(bx + dx * l, by + dy * l, bz + dz * l, 0); stave(m, 4, 850 + i, WHITE);
            if (t < 5) { float b = clamp((t - 0.6f) / 3.6f); pull(m, c * mix(0.5f, d, b), mix(1.05f, y, b), s * mix(0.5f, d, b), c * (d - 0.3f), y, s * (d - 0.3f), 0.05f, INK, CHALK); } float hit = t - 2.6f; if (hit > 0 && hit < 9 && i % 2 == 0) { dust(m, c * far, G + 0.16f, s * far, 0.15f + 0.04f * hit, i, 0.75f * (1 - hit / 9)); fling(m, c * far, G + 0.1f, s * far, c * 0.05f, 0.13f, s * 0.05f, hit, 5, 0.08f, i); } if (i % 4 == 0) split(m, c * (far - 0.2f), s * (far - 0.2f), a, 0.7f * ease(hit / 1.5f) * (1 - smooth((t - dur + 5) / 5)), 0.09f, 0.004f + 0.0008f * i); }
        ring(m, 0, 0, 0.9f, 0.32f, t + 0.6f, 9, 12, 885); ring(m, 0, 0, r * 0.6f, 0.28f, t - 0.8f, 9, 14, 886); foes(m, t, 0, 0, 0, 0, 0);
    }

    // ------------------------------------------------------------------ Bone Regrowth
    /** What is broken knits: pale slips rise round the body, and three times a hoop of short pieces, all at odds, jerks together, end to end, close to it; then it sinks in as dust. */
    private static void regrow(MagicMesh m, float t, float dur) {
        boolean own = m.eye(0) * m.eye(0) + m.eye(2) * m.eye(2) < 0.5f;
        for (int h = 0; h < 3; h++) { float e = t - 7 * h, y = G + 0.42f + 0.44f * h, in = jerk((e - 1) / 6, 3), R = mix(1.25f, own ? 0.95f : 0.50f, in), gone = clamp((e - 13) / 5); if (e <= 0 || gone >= 1) continue; if (own && h == 2) y -= 0.18f; int k = 7; float l = TAU * R / k * mix(0.5f, 0.92f, in) * ease(e / 1.5f);
            for (int i = 0; i < k; i++) { float a = TAU * i / k + 0.9f * (1 - in) + 0.35f * h, c = cos(a), s = sin(a), odd = (1 - in) * (i % 2 == 0 ? 1 : -1), z = 1 - gone; if (!place(c * R + s * l / 2, y - odd * 0.28f, s * R - c * l / 2, -s - c * 0.4f * odd, odd * 0.9f, c - s * 0.4f * odd, l, 0.05f, 0, 890 + i + 9 * h)) continue; run(m, 1, 0.048f * z, 0.044f * z, false, 890 + i + 9 * h); if (in < 1) hollow(m, 0, 0.055f); float snap = e - 7; if (snap > 0 && snap < 7) { if (i % 2 == 0) dust(m, c * (R + 0.05f * snap), y, s * (R + 0.05f * snap), 0.07f + 0.02f * snap, i, 0.7f * (1 - snap / 7)); if (i % 3 == 0) fling(m, c * R, y, s * R, c * 0.05f, 0.07f, s * 0.05f, snap, 6, 0.05f, i); } if (gone > 0) dust(m, c * R * (1 - 0.5f * gone), y + 0.1f * gone, s * R * (1 - 0.5f * gone), 0.10f, i, sin(PI * gone)); } }
        // the slips: thin pale threads that go up round the body and are wound in
        for (int d = 0; d < 6; d++) { float q = (t - 2.2f * d) / 16; if (q <= 0 || q >= 1.35f) continue; for (int i = 0; i <= 12; i++) { float f = mix(Math.max(0, q - 0.45f), Math.min(1, q), i / 12f), a = TAU * (d / 6f + 0.75f * f), R = mix(1.35f, own ? 0.95f : 0.42f, smooth(f * 1.3f)); m.point(cos(a) * R, G + 0.05f + 1.65f * f, sin(a) * R, 0.026f * sin(PI * clamp(0.05f + 0.9f * i / 12f)), d % 3 == 2 ? 0xFFCFC6B4 : CHALK); } m.ribbon(SOFT, false, 0, 0.5f); }
        ring(m, 0, 0, 1.2f, 0.20f, t + 0.5f, 9, 8, 920); for (int i = 0; i < 5; i++) { float a = TAU * i / 5 + 0.3f; split(m, cos(a) * 0.75f, sin(a) * 0.75f, a, 0.55f * ease(t / 2) * (1 - smooth((t - 18) / 8)), 0.08f, 0.004f + 0.001f * i); }
    }

    // ------------------------------------------------------------------ Bone Forest
    /** Trunks as high as a house shoot up, one stand after the other, and throw out branches at right angles until they reach into each other; at every beat (10 ticks) something new breaks through between them. */
    private static void forest(MagicMesh m, float t, float dur, float r) {
        float off = dur - 14; int k = m.some(11, 6);
        for (int i = 0; i < k; i++) { float a = i * 2.39996f + 0.5f, d = r * 0.92f * (float) Math.sqrt((i + 0.5f) / k), x = cos(a) * d, z = sin(a) * d, late = i * 1.5f * 11 / k - 1.5f, h = (4.6f + 2.4f * rnd(i, 930)) * (1 - 0.18f * d / r), b = a + 1.8f * rnd(i, 931), lean = 0.35f + 0.6f * rnd(i, 932), wide = 0.23f + 0.07f * rnd(i, 933);
            fang(m, x, G - 0.4f, z, x + cos(b) * lean, h, z + sin(b) * lean, wide * r / 5, t - late, 2.6f, off + 1.1f * (i % 4) - late, 7, 940 + 5 * i); split(m, x, z, b + 2, 1.6f * ease((t - late) / 2) * (1 - smooth((t - dur + 5) / 5)), 0.18f, 0.004f + 0.0009f * i); clods(m, x, z, 0.6f, 1.3f, 0.11f, t - late, 1 - smooth((t - late - 24) / 6), 4, 1000 + i); if (i % 2 == 0) ring(m, x, z, 0.6f, 0.34f, t - late, 9, 4, 1012 + i);
            float e = t - late; if (e > 0 && e < 6) { float q = clamp((e - 1) / 3); pull(m, x, h * q, z, x + cos(b) * lean, h * ease(e / 2.2f), z + sin(b) * lean, 0.09f, INK, CHALK); } }
        for (int b = 1; b * 10 < off; b++) { float e = t - b * 10 + 1; if (e <= 0 || e > 18) continue; for (int i = 0, n = m.some(4, 2); i < n; i++) { float a = TAU * rnd(i + 5 * b, 1025), d = r * (0.25f + 0.65f * rnd(i + 5 * b, 1026)), x = cos(a) * d, z = sin(a) * d, c = a + 2; fang(m, x, G - 0.3f, z, x + 0.6f * cos(c), 1.5f + 0.9f * rnd(i, 1027), z + 0.6f * sin(c), 0.13f, e, 1.5f, 8 + i, 2, 1030 + i + 5 * b); ring(m, x, z, 0.4f, 0.26f, e - 0.3f, 8, 3, 1090 + i); } }
        for (int f = 0; f < 4; f++) ring(m, 0, 0, r * (0.3f + 0.2f * f), 0.42f, t - off - 6 - 1.5f * f, 10, 6, 1095 + f); foes(m, t, 0, 0, 0, 10, off);
    }

    // ------------------------------------------------------------------ Bone Cage
    /** A bone bent in straight pieces from a foot on the ground over a knee to a point. {@code g} = how much of it is there. */
    private static void arch(MagicMesh m, float x, float y, float z, float kx, float ky, float kz, float ex, float ey, float ez, float w, float g, int salt) {
        if (g <= 0.03f) return; for (int i = 0; i <= 6; i++) { float u = g * i / 6, a = (1 - u) * (1 - u), b = 2 * u * (1 - u), c = u * u; to(a * x + b * kx + c * ex, a * y + b * ky + c * ey, a * z + b * kz + c * ez, i == 6 ? 0 : w * (i % 2 == 0 ? 1.18f : 0.86f) * (1 - 0.55f * u)); } stave(m, 4, salt, WHITE);
    }
    /** Two rows of ribs, facing each other, bigger than a house, come up on both sides, close over the place, and a spine grows along where they meet. */
    private static void ribs(MagicMesh m, float t, float dur, float r) {
        float off = dur - 14, H = r * 0.86f, R = r * 0.88f; int k = 6;
        for (int i = 0; i < 2 * k; i++) { int s = i % 2 == 0 ? 1 : -1; float f = (i / 2 + 0.5f) / k * 2 - 1, x = f * r * 0.80f, big = 1 - 0.30f * f * f, late = 0.30f * (i / 2) - 1.3f, e = t - late, back = clamp((t - off - 0.7f * (i / 2)) / 6), g = jerk(e / 2.6f, 4) * (1 - back), z = s * R * big, tight = t < off ? 0.05f * sin(t * 0.12f + i) : 0; if (g <= 0) continue;
            arch(m, x, G - 0.4f, z, x * 1.04f, H * big * 1.30f, z * 1.12f, x * 0.94f, H * big * (0.92f + tight), -s * 0.10f * r * 0.4f, 0.20f * r / 5, g, 1100 + i);
            split(m, x, z * 0.92f, s * 1.57f, 1.3f * ease(e / 2) * (1 - smooth((t - dur + 5) / 5)), 0.17f, 0.004f + 0.001f * i); clods(m, x, z, 0.5f, 1.2f, 0.11f, e, 1 - smooth((e - 22) / 6), 3, 1115 + i); if (i % 2 == 0 || back > 0) ring(m, x, z * 0.9f, 0.5f, 0.32f, back > 0 ? 9 * back : e, 9, 3, 1130 + i);
            if (g > 0.5f && place(x, H * big * 0.42f, z * 1.02f, 0.3f, 0.2f, s, 0.3f, 0.1f, 0, 1140 + i)) spur(m, 0, s > 0 ? 0.3f : 2.8f, 0.55f, 0.085f, ease((g - 0.5f) * 4), true, 1140 + i); if (back > 0 && back < 1) for (int j = 0; j < 3; j++) { float u = 1 - back; fling(m, x, H * big * u, z * (1 - 0.6f * u), 0.06f * (rnd(j, 1141) - 0.5f), 0.04f, 0.10f * (rnd(j, 1142) - 0.5f), 6 * back + j * 0.6f, 9, 0.16f, i + j); } }
        for (int i = 0; i < 7; i++) { float f = (i + 0.02f) / 7 * 2 - 1, x = f * r * 0.86f, n = f + 1 / 7f, y = H * 0.93f * (1 - 0.30f * n * n), g = jerk((t - 1.8f - 0.25f * Math.abs(i - 3)) / 1.2f, 2); if (g > 0 && place(x, y, 0, 1, -0.32f * n, 0, r * 0.26f, 0.15f, t - off - 0.8f * i, 1160 + i)) { run(m, g, 0.17f, 0.15f, false, 1160 + i); spur(m, 0.5f, 1.57f, 0.5f, 0.09f, g, false, 1170 + i); if (t > off) hollow(m, 0, 0.17f); } }
        ring(m, 0, 0, r * 0.6f, 0.40f, t - off - 8, 10, 12, 1180); foes(m, t, 0, 0, 0, 0, 0);
    }

    // ------------------------------------------------------------------ Thousand Bone Grave
    /** The ground heaves: at every beat (10 ticks) another thicket of long shafts thrusts out of it all over the place, across the ones before, and in the middle a heap of crossed bones is pushed higher each time. */
    private static void grave(MagicMesh m, float t, float dur, float r) {
        float off = dur - 14; int beat = (int) Math.min(t / 10, (off - 1) / 10); float high = 0; for (int b = 0; b <= beat; b++) high += ease((t + 1 - b * 10) / 1.4f);
        for (int i = 0, k = m.some(9, 5); i < k; i++) { float a = TAU * i / k + 0.4f * rnd(i, 1190), h = (0.9f + 0.42f * high) * (0.75f + 0.5f * rnd(i, 1191)) * r / 7, d = 0.35f * r * (0.5f + 0.6f * rnd(i, 1192)), b = a + PI + 1.1f * (rnd(i, 1193) - 0.5f); fang(m, cos(a) * d, G - 0.5f, sin(a) * d, cos(a) * d + cos(b) * h * 0.55f, h, sin(a) * d + sin(b) * h * 0.55f, 0.19f * r / 7 + 0.05f, t + 1.4f - 0.2f * i, 2, off + 0.8f * i, 4, 1200 + 5 * i); }
        for (int b = 0; b <= beat; b++) { float e = t + 1 - b * 10; if (e <= 0 || e > 24) continue; ring(m, 0, 0, r * (0.45f + 0.12f * (b % 3)), 0.42f, e - 0.5f, 9, 9, 1250 + b);
            for (int i = 0, k = m.some(8, 4); i < k; i++) { int q = i + 9 * b; float a = TAU * (i + 0.5f * (b % 2) + 0.35f * rnd(q, 1255)) / k + b * 0.4f, d = r * (0.42f + 0.50f * rnd(q, 1256)), x = cos(a) * d, z = sin(a) * d, c = a + (i % 2 == 0 ? 0.9f : -1.1f), h = (1.7f + 1.9f * rnd(q, 1257)) * r / 7, l = h * (0.35f + 0.5f * rnd(q, 1258)); fang(m, x, G - 0.35f, z, x + cos(c) * l, h, z + sin(c) * l, 0.16f, e - 0.35f * (i % 3), 1.5f, 12 + 3 * rnd(q, 1259), 2, 1260 + 3 * q); if (i % 2 == 0) { clods(m, x, z, 0.5f, 1.3f, 0.12f, e, 1 - smooth((e - 15) / 5), 3, 1500 + q); split(m, x, z, c, 1.3f * ease(e / 2) * (1 - smooth((e - 17) / 5)), 0.15f, 0.004f + 0.0008f * (q % 20)); } } }
        for (int f = 0; f < 3; f++) ring(m, 0, 0, r * (0.25f + 0.25f * f), 0.45f, t - off - 5 - 2 * f, 10, 8, 1600 + f); foes(m, t, 0, 0, 0, 10, off);
    }

    // ------------------------------------------------------------------ Ossuary Cathedral
    /** The tick of its blow. It is sent twice: for the wind-up, as long as that lasts, and with the release. */
    private static final float VAULT = 180;
    /** Bay by bay a cathedral of bone grows round the caster: a ring of slender spires outside, pillars inside that arch over and meet far above, ties between them. At the end the roof shuts, all its points shoot down, and the floor answers from below. Then it falls. */
    private static void church(MagicMesh m, float t, float dur, float r) {
        float after = t - VAULT, H = r * 0.95f, fall = after - 26, still = dur > VAULT ? 1 - smooth((t - dur + 6) / 6) : 1; int k = 8;
        for (int i = 0; i < k; i++) { float a = TAU * (i + 0.5f) / k, c = cos(a), s = sin(a), late = 4 + 11 * (i * 3 % k), g = jerk((t - late) / 9, 6), back = clamp((fall - 1.2f * (i * 3 % k)) / 7); g *= 1 - back; if (g > 0) { arch(m, c * r * 0.72f, G - 0.6f, s * r * 0.72f, c * r * 0.76f, H * 0.72f, s * r * 0.76f, c * r * 0.02f, H * 1.12f, s * r * 0.02f, 0.42f * r / 15, g, 1620 + i);
                if (back > 0) for (int j = 0; j < 3; j++) fling(m, c * r * (0.1f + 0.62f * back), H * (1 - back), s * r * (0.1f + 0.62f * back), 0.1f * (rnd(j, 1621) - 0.5f), 0, 0.1f * (rnd(j, 1622) - 0.5f), 7 * back + j, 16, 0.42f, i + j); }
            float e = t - late; if (e > 0 && e < 14) { clods(m, c * r * 0.72f, s * r * 0.72f, 0.9f, 2.2f, 0.20f, e, 1, 4, 1630 + i); ring(m, c * r * 0.72f, s * r * 0.72f, 0.8f, 0.55f, e, 11, 4, 1640 + i); } if (e > 0) split(m, c * r * 0.62f, s * r * 0.62f, a + PI, r * 0.30f * ease(e / 8) * still, 0.13f, 0.004f + 0.001f * i); if (back > 0.8f) ring(m, c * r * 0.66f, s * r * 0.66f, 1.0f, 0.7f, (back - 0.8f) * 40, 10, 4, 1650 + i);
            // ties: a bar from pillar to pillar at two heights, and a pointed arch in between
            float b = TAU * (i + 1.5f) / k, f = r * 0.690f; for (int j = 0; j < 2; j++) { float y = H * (0.30f + 0.26f * j), q = jerk((t - 96 - 4 * i - 14 * j) / 5, 3); if (j == 1) f = r * 0.565f; if (q <= 0) continue; float X = c * f, Z = s * f, ex = cos(b) * f, ez = sin(b) * f; if (place(X, y, Z, ex - X, 0, ez - Z, (float) Math.sqrt((ex - X) * (ex - X) + (ez - Z) * (ez - Z)), 0.2f, fall - 1.2f * (i * 3 % k) + 3, 1660 + i + 9 * j)) run(m, q, 0.17f * r / 15, 0.15f * r / 15, false, 1660 + i + 9 * j); } }
        for (int i = 0, n = m.some(12, 6); i < n; i++) { float a = TAU * i / n, late = 20 + 9 * (i * 5 % n) * 12f / n, h = r * (0.42f + 0.16f * (i % 2)), x = cos(a) * r * 0.97f, z = sin(a) * r * 0.97f; fang(m, x, G - 0.5f, z, x * 0.965f, h, z * 0.965f, 0.30f * r / 15, t - late, 5, VAULT + 24 + i * 0.7f - late, 5, 1700 + 5 * i); }
        // the roof's points: they hang down from the vault, and are shot into the floor
        for (int i = 0, n = m.some(14, 8); i < n; i++) { float a = i * 2.39996f, d = r * 0.60f * (float) Math.sqrt((i + 0.7f) / n), x = cos(a) * d, z = sin(a) * d, l = r * 0.17f, hang = jerk((t - 128 - 2 * i) / 8, 4), q = clamp((after + 1.5f - 0.12f * i) / 1.6f), top = H * (1 - 0.32f * d / r) - 0.4f; if (hang <= 0) continue; float y = mix(top, G + l * 0.80f, q * q); if (place(x, y, z, 0.05f * cos(a), -1, 0.05f * sin(a), l, 0.2f, after - 17 - 3 * rnd(i, 1760), 1765 + i)) { run(m, hang, 0.24f * r / 15, 0.18f * r / 15, true, 1765 + i); spur(m, 0.2f, a, 0.7f, 0.11f, hang, true, 1780 + i); } if (q > 0 && after < 3) pull(m, x, Math.min(top, y + 5), z, x, y, z, 0.14f, INK, CHALK); float hit = after - 0.1f * i; if (hit > 0 && hit < 12) { dust(m, x + 0.1f * hit, G + 0.3f + 0.05f * hit, z, 0.4f + 0.07f * hit, i, 0.8f * (1 - hit / 12)); clods(m, x, z, 0.6f, 1.6f, 0.18f, hit, 1 - hit / 12, 2, 1790 + i); } }
        if (after > -1.2f) { for (int i = 0, n = m.some(13, 7); i < n; i++) { float a = i * 2.39996f + 1.1f, d = r * (0.24f + 0.70f * (float) Math.sqrt((i + 0.4f) / n)), x = cos(a) * d, z = sin(a) * d, h = r * (0.16f + 0.12f * rnd(i, 1800)), b = a + 0.8f * (rnd(i, 1801) - 0.5f); fang(m, x, G - 0.4f, z, x + cos(b) * h * 0.45f, h, z + sin(b) * h * 0.45f, 0.28f * r / 15, after + 1.2f - 0.08f * i, 1.6f, 21 + 5 * rnd(i, 1802), 3, 1810 + 5 * i); }
            for (int w = 0; w < 3; w++) ring(m, 0, 0, r * (0.25f + 0.28f * w), 0.75f, after - 1.2f * w, 12, 11, 1880 + w); foes(m, after, 0, 0, 0, 0, 0); }
    }
}
