package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSoft.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Storm Magic: every spell is weather. Black cloud, wind that shows because it carries cloud and rain, hail and lightning. */
final class StormSpells extends MagicArt {
    private static final String[] PAGES = {"storm_lance", "tempest_ring", "eye_of_the_storm", "thunder_sphere", "vortex_shield", "kaiser_area_helix", "gust_jab", "static_snap", "squall_step",
            "rain_curtain", "thunderhead_strike", "hailstone_volley", "squall_front", "downburst", "thundercloud", "tempest_barrage", "storm_maelstrom"};
    private static final int KIT = NAMES.length - 1;
    private static final PaintFigure HAIL = new PaintFigure("storm_hail", KIT), CLOD = new PaintFigure("storm_clod", KIT);
    private static final int LOW = 0xFF2C3442, HIGH = 0xFF97A6BC, MIST = 0xFFDCE8F4, WIND = 0xFFB4D2E8, RAIN = 0xFFA9D4F5, GLOW = 0xFF5FB2FF, CORE = 0xFFF2FBFF, ICE0 = 0xFF6C8FB2, ICE1 = 0xFFF2FAFF, ICE_DARK = 0xFF1B428F, ICE_BLUE = 0xFFB4E0FF, VOLT = 0xFF4FC4FF, NIGHT = 0xFF161C2A, DEEP = 0xFF1D5FC4;

    @Override String[] pages() { return PAGES; }

    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        switch (spell) {
            case 0 -> lance(m, t, dur, len, p); case 3 -> sphere(m, t, dur, len, p); case 6 -> jab(m, t, dur, len); case 7 -> snapFlight(m, t, dur, len); case 8 -> squallStep(m, t, dur, len);
            case 11 -> hailstone(m, t, dur, len); case 12 -> front(m, t, dur, len); case 15 -> skyBolt(m, t, dur, len);
            default -> { return false; }
        }
        return true;
    }
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        switch (spell) {
            case 1 -> ringOfGales(m, t, dur, r); case 2 -> eyewall(m, t, dur, r); case 4 -> shield(m, t, dur, r); case 5 -> helix(m, t, dur, r); case 9 -> curtain(m, t, dur, r);
            case 13 -> downburst(m, t, dur, r); case 14 -> cloudFriend(m, t, dur, r); case 15 -> gathering(m, t, dur, r); case 16 -> maelstrom(m, t, dur, r);
            default -> { return false; }
        }
        return true;
    }
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        switch (spell) {
            case 7 -> snap(m, t, dur, p); case 10 -> thunderhead(m, t, dur, p); case 11 -> shatter(m, t, dur, p);
            default -> { return false; }
        }
        return true;
    }

    // ------------------------------------------------------------------ the weather itself
    /** Lightning that strikes, jumps to another path and dies: {@code life} 0..1. */
    private static void strike(MagicMesh m, float x0, float y0, float z0, float x1, float y1, float z1, float size, float life, int seed) {
        if (life <= 0 || life >= 1) return; float on = life < 0.18f ? 1 : life < 0.30f ? 0.35f : 1 - smooth((life - 0.30f) / 0.70f); int s = seed + (life < 0.30f ? 0 : 7); float wild = 0.16f * len(x1 - x0, y1 - y0, z1 - z0);
        bolt(m, x0, y0, z0, x1, y1, z1, wild, size, s, on, GLOW, CORE);
    }
    /** A short crackle: a zigzag of four steps, cheap. */
    private static void zap(MagicMesh m, float x0, float y0, float z0, float x1, float y1, float z1, float half, int seed, float on) {
        if (on <= 0.03f) return; float w = 0.28f * len(x1 - x0, y1 - y0, z1 - z0);
        for (int o = 0; o < 2; o++) {
            for (int i = 0; i <= 4; i++) { float f = i / 4f, k = i == 0 || i == 4 ? 0 : w; m.point(mix(x0, x1, f) + (rnd(i, seed) - 0.5f) * k, mix(y0, y1, f) + (rnd(i, seed + 7) - 0.5f) * k, mix(z0, z1, f) + (rnd(i, seed + 13) - 0.5f) * k, half * (o == 0 ? 3.2f : 1) * (1 - 0.6f * f), alpha(o == 0 ? DEEP : CORE, on * (o == 0 ? 0.7f : 1))); }
            m.ribbon(o == 0 ? SOFT : RIBBON, o == 1, o == 0 ? 0 : 1.5f, 0.5f);
        }
    }
    /** Rain: drops in a ring q0..q1, from y1 down to y0, round cx, cz. */
    private static void rain(MagicMesh m, int n, float cx, float cz, float q0, float q1, float y0, float y1, float slant, float t, float on, float wide) {
        if (on < 0.03f) return;
        for (int i = 0; i < n; i++) { float f = frac(t * (0.085f + 0.02f * rnd(i, 3)) + rnd(i, 1)), a = i * 2.4f, q = mix(q0, q1, (float) Math.sqrt(rnd(i, 2))), l = Math.min(1.1f, (y1 - y0) * 0.17f), dx = -sin(a) * slant * l, dz = cos(a) * slant * l, y = mix(y1, y0 + l, f), k = (y1 - y) * slant; m.streak(SOFT, false, cx + cos(a) * q - sin(a) * k, y, cz + sin(a) * q + cos(a) * k, dx, -l, dz, wide, alpha(RAIN, 0.2f * on), alpha(RAIN, 0.95f * on)); }
    }
    /** A heavy cloud: one big heap and {@code n} round it, flat below. */
    private static void cloud(MagicMesh m, float x, float y, float z, float r, int n, int dark, int light, float on, int seed, float t) {
        puff(m, x, y + 0.18f * r, z, r * 0.78f, dark, light, on, seed, t);
        for (int i = 0, k = m.some(n, 4); i < k; i++) { float a = i * TAU / k + seed + t * 0.02f; puff(m, x + cos(a) * r * 0.82f, y + r * 0.20f * rnd(i, seed), z + sin(a) * r * 0.82f, r * (0.46f + 0.16f * rnd(i, seed + 1)), dark, light, on * 0.95f, seed + i, t); }
    }
    /** A hailstone as big as {@code wide} blocks, tumbling. */
    private static void hail(MagicMesh m, float x, float y, float z, float wide, float turn) {
        if (wide < 0.05f) return; PaintFigure.rest(); PaintFigure.bend(0, turn, turn * 0.7f, turn * 0.4f); HAIL.draw(m, x, y, z, wide / 11f, 0, 0, -99, 99, 0.1f, 0xFFFFFFFF);
    }
    private static void ice(MagicMesh m, float x, float y, float z, float s, float turn) { rock(m, x, y, z, s, turn, ICE0, ICE1); }
    /** A level ring of wind, thick as cloud, as an arc from angle a0 over {@code span}. */
    private static void arm(MagicMesh m, float cy, float q0, float q1, float rise, float a0, float span, float wide, int dark, int light, float on) {
        int n = m.some(14, 8);
        for (int i = 0; i < n; i++) { float f = i / (n - 1f), a = a0 + span * f, q = mix(q0, q1, f); X[i] = cos(a) * q; Y[i] = cy + rise * f; Z[i] = sin(a) * q; W[i] = wide * sin(PI * (0.06f + 0.9f * f)); A[i] = sin(PI * f); }
        tube(m, n, dark, light, on);
    }
    /** A bright hairline along the last arm drawn (the same points). */
    private static void edge(MagicMesh m, int n, float half, int argb, float on) {
        if (on < 0.03f) return;
        for (int i = 0; i < n; i++) { float f = i / (n - 1f); m.point(X[i], Y[i] + W[i] * 0.45f, Z[i], half * sin(PI * (0.05f + 0.9f * f)), alpha(argb, on * sin(PI * f))); }
        m.ribbon(RIBBON, false, 1, 0.3f);
    }

    // ------------------------------------------------------------------ the spells
    /** Storm Lance: a javelin of lightning with a barbed head, bored through two coils of black cloud; it goes off like a thunderclap. */
    private static void lance(MagicMesh m, float t, float dur, float L, float p) {
        float ta = Math.max(0.01f, (L - 1.6f) / 2.4f), x = Math.min(L, 1.6f + 2.4f * t), h = clamp((t - ta) / Math.max(6, dur - ta)), left = 1 - smooth(h * 4), back = Math.min(x - 1.2f, 10);
        float l = 1 - smooth((t - 6) / 8);
        if (l > 0) {                                                                              // the launch: a ring of gale round the thrower's arm
            ripple(m, 2.0f, 0, 0, 1, 0, 0, 2.6f, t / 9, MIST);
            for (int i = 0; i < 5; i++) { float a = i * TAU / 5 + 0.4f; zap(m, 2.0f, 0, 0, 2.2f, cos(a) * 2.1f, sin(a) * 2.1f, 0.05f, i + (int) (t / 2) * 9, l); }
            for (int s = -1; s <= 1; s += 2) puff(m, 2.0f + 0.1f * t, 0.1f, s * (1.0f + 0.16f * t), 0.55f + 0.04f * t, LOW, HIGH, 0.9f * l, 3 + s, t);
        }
        for (int i = 0; i < 5; i++) {                                                             // where it broke the air
            float at = 3.5f + i * 4.6f, age = (t - (at - 1.6f) / 2.4f) / 11; if (at > L - 1 || age <= 0 || age >= 1) continue;
            ripple(m, at, 0, 0, 1, 0, 0, (2.3f + 0.2f * i) * p, age, CORE);
            for (int k = 0; k < 5; k++) { float a = k * TAU / 5 + i * 1.3f, q = p * (0.9f + 1.3f * ease(age)); puff(m, at, cos(a) * q, sin(a) * q, p * 0.5f, LOW, HIGH, 0.8f * (1 - age), i * 5 + k, t); }
        }
        if (left > 0.03f) {
            point3(m, x, 0, 0, 2.0f * p, 0, 0, 0.46f * p, 0.5f * p, 0.3f, 0.45f, 4, t * 0.5f, DEEP, CORE, left);                       // the head
            for (int i = 0; i < 4; i++) { float a = i * PI / 2 + t * 0.5f; point3(m, x + 0.1f, cos(a) * 0.3f * p, sin(a) * 0.3f * p, -1.25f * p, cos(a) * 0.85f * p, sin(a) * 0.85f * p, 0.16f * p, 0.2f * p, 0.3f, 0.5f, 3, a, DEEP, MIST, left); }
            strike(m, x - back, 0, 0, x, 0, 0, 0.14f * p, 0.1f, (int) (t / 2) * 5 + 1);
            for (int c = 0; c < 2; c++) {
                for (int i = 0; i < 18; i++) { float f = i / 17f, a = c * PI + f * 8.5f - t * 0.9f, q = p * (0.22f + 1.45f * (1 - f)); X[i] = x - back * (1 - f) - 0.3f; Y[i] = cos(a) * q; Z[i] = sin(a) * q; W[i] = p * (0.42f - 0.22f * f); A[i] = smooth(f * 3) * (i == 17 ? 0.3f : 1); }
                tube(m, 18, c == 0 ? NIGHT : LOW, c == 0 ? HIGH : MIST, 0.95f * left);
            }
            for (int i = 0, k = m.some(11, 6); i < k; i++) { float f = (i + 0.3f) / k, a = i * 2.4f + t * 0.3f, q = p * (0.45f + 0.9f * (1 - f)), bx = x - 1.0f - back * (1 - f); if (bx > 1.8f) puff(m, bx, cos(a) * q, sin(a) * q, p * (0.75f - 0.3f * f), NIGHT, HIGH, 0.9f * left, i + 40, t * 2); }
            for (int i = 0, k = m.some(22, 8); i < k; i++) { float f = frac(rnd(i, 1) + t * 0.09f), a = i * 2.4f, q = 0.5f + 1.1f * rnd(i, 2); m.streak(SOFT, false, x - back * f, cos(a) * q, sin(a) * q, -0.9f, -0.18f, 0, 0.035f, alpha(RAIN, left), alpha(RAIN, 0)); }
        }
        if (h > 0) {
            float o = ease(h * 1.8f), fade = 1 - smooth((h - 0.55f) / 0.45f);
            m.light(L, 0, 0, 2.4f * p, GLOW, clamp(1 - h * 3));
            for (int i = 0; i < 7; i++) strike(m, L, 0, 0, L - 0.4f + way(i, 7, 0) * 1.0f, way(i, 7, 1) * 3.0f * p * o, way(i, 7, 2) * 3.0f * p * o, 0.15f * p, h * 1.6f - 0.02f * i, i * 5 + 3);
            strike(m, L, 9 * p, 0, L, 0, 0, 0.34f * p, h * 1.3f, 71); strike(m, L, 0, 0, L, -3 * p, 0, 0.11f * p, h * 1.4f, 73);       // and the sky answers
            ripple(m, L, 0, 0, 1, 0, 0, 4.4f * p, h * 1.5f, MIST);
            for (int i = 0, k = m.some(11, 6); i < k; i++) { float a = i * TAU / k, q = p * (0.6f + 2.6f * o); puff(m, L - 0.3f, cos(a) * q, sin(a) * q, p * (0.85f + 0.7f * o), NIGHT, HIGH, 0.95f * fade, i, t); }
            rain(m, m.some(30, 10), L, 0, 0, 2.2f * p, -2.0f, 1.2f, 0.1f, t, fade, 0.03f);
        }
    }

    /** Tempest Ring: a rolling wall of black cloud and wind runs out from your feet in a ring and throws the rain upwards. */
    private static void ringOfGales(MagicMesh m, float t, float dur, float r) {
        float o = ease(t / (0.42f * dur)), q = mix(1.6f, r, o), left = 1 - smooth((t - 0.6f * dur) / (0.4f * dur)), s = r / 5f;
        for (int i = 0, k = m.some(17, 9); i < k; i++) { float a = i * TAU / k + t * 0.07f, g = rnd(i, 3); puff(m, cos(a) * q, s * (0.55f + 0.25f * g), sin(a) * q, s * (1.25f + 0.35f * g) * (0.55f + 0.45f * o), NIGHT, HIGH, 0.98f * left, i, t); }
        for (int i = 0, k = m.some(12, 6); i < k; i++) { float a = i * TAU / k - t * 0.11f, g = q - 0.35f * s; puff(m, cos(a) * g, s * (1.45f + 0.3f * rnd(i, 5)), sin(a) * g, s * 0.85f * (0.5f + 0.5f * o), LOW, HIGH, 0.92f * left, i + 30, t); }
        for (int c = 0, k = m.some(7, 4); c < k; c++) { arm(m, 0.3f * s + 0.25f * s * (c % 3), q * 0.82f, q * 1.22f, s * 1.3f, c * TAU / k + t * 0.27f, 1.7f, 0.42f * s, c % 2 == 0 ? LOW : WIND, c % 2 == 0 ? HIGH : MIST, 0.9f * left); edge(m, m.some(14, 8), 0.035f * s, CORE, left); }
        for (int i = 0, k = m.some(30, 10); i < k; i++) { float f = frac(rnd(i, 1) + t * 0.07f), a = i * 2.4f, g = q * (0.9f + 0.25f * rnd(i, 2)); m.streak(SOFT, false, cos(a) * g, f * 3.0f * s, sin(a) * g, -sin(a) * 0.15f, 0.7f * s, cos(a) * 0.15f, 0.035f, alpha(RAIN, 0), alpha(RAIN, left * (1 - f * 0.6f))); }
        for (int i = 0; i < 3; i++) { int b = (int) (t / 4) * 3 + i; float a = b * 2.4f, a1 = a + 0.75f; zap(m, cos(a) * q, s * 0.9f, sin(a) * q, cos(a1) * q, s * (0.5f + rnd(b, 2)), sin(a1) * q, 0.07f * s, b, left * (1 - frac(t / 4) * 0.6f)); }
        ripple(m, 0, 0.06f, 0, 0, 1, 0, r * 1.2f, t / (0.55f * dur), MIST);
        ripple(m, 0, 0.1f, 0, 0, 1, 0, r * 0.85f, (t - 3) / (0.55f * dur), WIND);
    }

    /** Eye of the Storm: you stand in the calm eye; a tall wall of cloud, rain and lightning turns round you under a ring of sky left open. */
    private static void eyewall(MagicMesh m, float t, float dur, float r) {
        float on = smooth(t / 10) * (1 - smooth((t - dur + 12) / 11)), in = ease(t / 14), q = r * (0.55f + 0.45f * in), high = 1.6f + 0.7f * r, s = r / 5f;
        if (on < 0.02f) return;
        float own = m.eye(0) * m.eye(0) + m.eye(2) * m.eye(2) < q * q ? 0.45f : 1;                    // from inside the eye it is seen through
        int n = m.some(30, 16), rows = 6;                                                        // the wall: bands of cloud that climb, thin where you look through the near side
        for (int j = 0; j <= rows; j++) for (int i = 0; i <= n; i++) {
            float f = j / (float) rows, a = i % n * TAU / n, w = q * (1 + 0.04f * f * f), c = cos(a) * w, d = sin(a) * w, k = 0.5f + 0.5f * sin(a * 3 + f * 8 - t * 0.33f + 1.4f * sin(a * 2 - f * 5 + t * 0.1f)), near = (cos(a) * (m.eye(0) - c) + sin(a) * (m.eye(2) - d)) > 0 ? 0.35f : 0.9f * own;
            m.node(c, high * f, d, 0.5f, 0.5f, alpha(blend(NIGHT, HIGH, k * k * 0.9f), on * near * (0.35f + 0.63f * k) * smooth(f * 5 + 0.35f) * (1 - smooth((f - 0.75f) / 0.25f))));
        }
        m.net(SOFT, false, n + 1);
        for (int i = 0, k = m.some(16, 9); i < k; i++) { float a = i * TAU / k + t * 0.055f, g = rnd(i, 3); puff(m, cos(a) * q * 1.02f, high + s * (0.1f + 0.5f * g), sin(a) * q * 1.02f, s * (1.05f + 0.35f * g), NIGHT, HIGH, 0.96f * on, i, t); }
        for (int i = 0, k = m.some(10, 6); i < k; i++) { float a = i * TAU / k + t * 0.09f, g = rnd(i, 9); puff(m, cos(a) * q * 0.70f, high + s * (0.05f + 0.2f * g), sin(a) * q * 0.70f, s * (0.62f + 0.2f * g), LOW, MIST, 0.9f * on, i + 40, t); }
        for (int i = 0, k = m.some(22, 11); i < k; i++) { float a = i * TAU / k + t * (i % 2 == 0 ? 0.075f : 0.11f), g = rnd(i, 13), w = q * (1.0f + 0.06f * g), y = i % 3 == 0 ? high * 0.42f + 0.6f * g : 0.45f + 0.3f * g; boolean far = cos(a) * (m.eye(0) - cos(a) * w) + sin(a) * (m.eye(2) - sin(a) * w) <= 0; puff(m, cos(a) * w, y, sin(a) * w, s * (0.6f + 0.3f * g), LOW, HIGH, (far ? 0.92f : 0.5f) * on, i + 70, t); }        // heaps of it in the wall
        for (int c = 0, k = m.some(6, 4); c < k; c++) arm(m, high + 0.6f * s, q * 1.35f, q * 0.55f, 0.35f * s, c * TAU / k + t * 0.06f, 1.5f, 0.30f * s, LOW, HIGH, 0.85f * on);       // feeder bands that curl in from outside
        for (int c = 0, k = m.some(7, 4); c < k; c++) { float f = frac(t * 0.02f + c * 0.618f); arm(m, f * high * 0.8f, q * 0.98f, q * 1.02f, 0.7f * s, c * 2.4f + t * 0.20f, 1.9f, 0.20f * s, WIND, CORE, 0.8f * on * sin(PI * f)); edge(m, m.some(14, 8), 0.035f * s, CORE, on * sin(PI * f)); }
        rain(m, m.some(110, 36), 0, 0, q * 0.80f, q * 0.99f, 0.03f, high - 0.2f, 0.16f, t, on, 0.028f);
        for (int i = 0; i < 2; i++) { float beat = (t + i * 5) / 10f; int b = (int) beat * 2 + i; float a = b * 2.4f, a1 = a + 0.5f; strike(m, cos(a) * q * 0.98f, high - 0.1f, sin(a) * q * 0.98f, cos(a1) * q * 0.98f, 0.05f, sin(a1) * q * 0.98f, 0.06f * s, frac(beat) * 1.25f, b * 3); }
        ripple(m, 0, 0.05f, 0, 0, 1, 0, r * 0.45f, frac(t / 20f), CORE);
        ripple(m, 0, 0.04f, 0, 0, 1, 0, r, frac(t / 10f), MIST);                                    // each pulse that lifts
    }

    /** Thunder Sphere: a whole thunderstorm rolled into a ball as tall as you, lightning crawling over it, rain trailing out from under it. */
    private static void sphere(MagicMesh m, float t, float dur, float L, float p) {
        float ta = Math.max(0.01f, (L - 2.0f) / 1.2f), x = Math.min(L, 2.0f + 1.2f * t), h = clamp((t - ta) / Math.max(8, dur - ta)), left = 1 - smooth(h * 5), grow = smooth(t / 4), R = 1.5f * p * (0.4f + 0.6f * grow);
        if (left > 0.03f) {
            m.sprite(SOFT, false, x, 0, 0, R * 1.35f, 0, alpha(DEEP, 0.55f * left));
            for (int i = 0, k = m.some(14, 8); i < k; i++) { float a = i * 2.4f + t * 0.22f, u = way(i, k, 1), q = (float) Math.sqrt(1 - u * u) * R * 0.72f; puff(m, x + cos(a) * q, u * R * 0.72f, sin(a) * q, R * 0.66f, NIGHT, i % 3 == 0 ? HIGH : 0xFF45587C, 0.95f * left, i, t); }
            m.light(x, 0, 0, R * 1.3f, GLOW, 0.55f * left * (0.7f + 0.3f * sin(t * 1.7f)));
            for (int i = 0, k = m.some(6, 3); i < k; i++) { int b = (int) (t / 3) * 7 + i; float a = b * 2.4f, u = rnd(b, 1) * 1.6f - 0.8f, q = (float) Math.sqrt(1 - u * u), a1 = a + 1.6f, u1 = -u * 0.6f, q1 = (float) Math.sqrt(1 - u1 * u1); zap(m, x + cos(a) * q * R * 1.05f, u * R * 1.05f, sin(a) * q * R * 1.05f, x + cos(a1) * q1 * R * 1.3f, u1 * R * 1.3f, sin(a1) * q1 * R * 1.3f, 0.07f * p, b, left); }
            for (int c = 0; c < 2; c++) {                                                           // two bands of wind tipped against each other
                float tip = c == 0 ? 0.5f : -0.5f;
                for (int i = 0; i < 20; i++) { float f = i / 19f, a = f * 5.2f + t * 0.45f + c * PI, q = R * 1.45f; X[i] = x + cos(a) * q * 0.7f; Y[i] = sin(a) * q * sin(tip) + cos(a) * q * 0.22f; Z[i] = sin(a) * q * cos(tip); W[i] = 0.17f * p * sin(PI * (0.05f + 0.9f * f)); A[i] = sin(PI * f); }
                tube(m, 20, WIND, CORE, 0.85f * left);
            }
            rain(m, m.some(22, 8), x, 0, 0, R * 0.9f, -2.6f, -R * 0.6f, 0.05f, t, left, 0.028f);
            for (int i = 0, k = m.some(6, 3); i < k; i++) { float f = (i + 1f) / k, bx = x - R - f * 3.2f; if (bx > 1.6f) puff(m, bx, (rnd(i, 1) - 0.5f) * R, (rnd(i, 2) - 0.5f) * R * 1.4f, R * 0.45f * (1 - 0.5f * f), LOW, HIGH, 0.7f * left * (1 - 0.7f * f), i + 50, t); }
        }
        for (int i = 0; i < 6; i++) {                                                             // as it rolls it strikes the ground on either side
            float at = 3.0f + i * 3.4f, age = (t - (at - 2.0f) / 1.2f) / 16; if (at > L - 1 || age <= 0 || age >= 1) continue;
            float s = i % 2 * 2 - 1, z = s * p * (2.0f + 1.0f * rnd(i, 5));
            for (int k = 0; k < 2; k++) { float side = k == 0 ? z : -z * 0.7f; strike(m, at, 1.5f - 0.4f * k, side * 0.55f, at + 0.9f * k, -1.6f, side, (0.19f - 0.07f * k) * p, age * 0.8f + 0.02f, i * 13 + k); puff(m, at, 1.6f - 0.4f * k, side * 0.55f, p * 0.6f, NIGHT, HIGH, 0.92f * (1 - age), i * 3 + k, t); puff(m, at + 0.9f * k, -1.3f + 0.8f * age, side, p * (0.45f + 0.35f * age), LOW, MIST, 0.85f * (1 - age), i * 3 + k + 7, t); }
            ripple(m, at, -1.55f, z, 0, 1, 0, 1.4f * p, age * 1.3f, CORE);
        }
        float l = 1 - smooth((t - 4) / 8);
        if (l > 0) { ripple(m, 2.0f, 0, 0, 1, 0, 0, 2.4f, t / 10, MIST); for (int i = 0; i < 4; i++) { float a = i * PI / 2 + 0.8f; zap(m, 2.0f, cos(a) * 2.2f, sin(a) * 2.2f, 2.0f, cos(a) * 0.8f, sin(a) * 0.8f, 0.05f, i + (int) (t / 2) * 5, l); } }
        if (h > 0) {                                                                              // it bursts
            float o = ease(h * 1.7f), fade = 1 - smooth((h - 0.3f) / 0.65f);
            m.light(L, 0, 0, 4.2f * p, GLOW, clamp(1 - h * 2.6f));
            strike(m, L, 10 * p, 0, L, 0, 0, 0.22f * p, h * 1.25f, 83);
            for (int i = 0; i < 9; i++) strike(m, L, 0, 0, L + way(i, 9, 0) * 4.6f * p * o, way(i, 9, 1) * 4.6f * p * o, way(i, 9, 2) * 4.6f * p * o, 0.08f * p, h * 1.5f - 0.015f * i, i * 7 + 2);
            for (int i = 0, k = m.some(14, 8); i < k; i++) { float d = p * (0.6f + 3.0f * o) * (0.7f + 0.5f * rnd(i, 3)); puff(m, L + way(i, k, 0) * d, way(i, k, 1) * d, way(i, k, 2) * d, p * (0.55f + 0.55f * o), NIGHT, HIGH, 0.92f * fade, i, t); }
            ripple(m, L, -1.4f, 0, 0, 1, 0, 3.6f * p, h * 1.4f, CORE);
        }
    }

    /** Vortex Shield: the Kingdom's Ultimate Shield. Five great whirlpools stand round you and wheel; each is a shield that drinks what strikes it. */
    private void shield(MagicMesh m, float t, float dur, float r) {
        float on = smooth(t / 6) * (1 - smooth((t - dur + 12) / 11)), in = ease(t / 12), turn = t * 0.07f, q = r * 0.9f * (0.4f + 0.6f * in), R = 1.45f * (0.3f + 0.7f * in), cy = 1.25f;
        if (on < 0.02f) return;
        int hue = 0xFF000000 | tint, deep = blend(hue, 0xFF150A2E, 0.72f), mid = blend(hue, 0xFF4A1E9A, 0.45f), white = blend(hue, 0xFFFFFFFF, 0.65f);
        for (int d = 0; d < 5; d++) {
            float a = d * TAU / 5 + turn, nx = cos(a), nz = sin(a), cx = nx * q, cz = nz * q, y0 = cy + 0.15f * sin(t * 0.11f + d * 2);
            float near = nx * m.eye(0) + nz * m.eye(2) > q ? 0.4f : m.eye(0) * m.eye(0) + m.eye(2) * m.eye(2) < q * q ? 0.55f : 1;       // one between the eye and you, or round your own eyes, lets you through
            m.sign(SOFT, false, cx, y0, cz, nx, 0, nz, R * 1.5f, 0, alpha(deep, 0.95f * on * near)); m.sign(SOFT, false, cx + nx * 0.02f, y0, cz + nz * 0.02f, nx, 0, nz, R * 0.9f, 0, alpha(NIGHT, on * near));
            for (int c = 0; c < 3; c++) {                                                               // the arms of the whirl
                int n = m.some(12, 8);
                for (int i = 0; i < n; i++) { float f = i / (n - 1f), b = c * TAU / 3 + f * 4.6f - t * 0.55f, w = R * (0.08f + 0.98f * f); X[i] = cx - nz * cos(b) * w + nx * 0.12f * (1 - f); Y[i] = y0 + sin(b) * w; Z[i] = cz + nx * cos(b) * w + nz * 0.12f * (1 - f); W[i] = 0.30f * sin(PI * (0.12f + 0.74f * f)); A[i] = sin(PI * (0.1f + 0.86f * f)); }
                tube(m, n, deep, mid, on * near); edge(m, n, 0.04f, white, on * near);
            }
            float beat = (t + d * 3.4f) / 17f; int b = (int) beat * 5 + d; float e = frac(beat);
            if (e < 0.5f && t > 6) { sparks(m, cx + nx * 0.2f, y0, cz + nz * 0.2f, 1.5f, e * 2.2f, 10, b, white, CORE); ripple(m, cx + nx * 0.25f, y0, cz + nz * 0.25f, nx, 0, nz, R * 1.35f, e * 2, alpha(white, on * near)); }
        }
        for (int c = 0, k = m.some(5, 3); c < k; c++) arm(m, 0.14f, q * 1.02f, q * 1.02f, 0.05f, c * TAU / k - t * 0.2f, 1.0f, 0.24f, deep, white, 0.85f * on);       // the current that joins them at your feet
        for (int c = 0; c < 3; c++) arm(m, 2.9f, q * 0.95f, q * 0.95f, 0.3f, c * TAU / 3 - t * 0.24f, 1.3f, 0.15f, mid, white, 0.8f * on);                             // and over your head
        for (int i = 0, k = m.some(22, 10); i < k; i++) { float a = i * 2.4f + t * 0.2f, w = q * (1.0f + 0.12f * rnd(i, 2)), y = 0.2f + 2.6f * rnd(i, 3); m.streak(SOFT, false, cos(a) * w, y, sin(a) * w, sin(a) * 0.8f, 0, -cos(a) * 0.8f, 0.035f, alpha(white, 0.9f * on), alpha(hue, 0)); }
    }

    /** Area Helix: a sphere of violet helices, wider than a house, grinds round a knot at its middle and drags everything in. */
    private void helix(MagicMesh m, float t, float dur, float r) {
        float on = smooth(t / 8) * (1 - smooth((t - dur + 16) / 15)), in = ease(t / 16), R = r * (0.25f + 0.75f * in), cy = 0.42f * R, turn = t * 0.13f;
        if (on < 0.02f) return;
        int hue = 0xFF000000 | tint, deep = blend(hue, 0xFF12082A, 0.74f), pale = blend(hue, 0xFFFFFFFF, 0.2f), white = blend(hue, 0xFFFFFFFF, 0.7f);
        for (int c = 0, k = m.some(7, 5); c < k; c++) {                                              // the great helices, pole to ground
            int n = m.some(22, 14);
            for (int i = 0; i < n; i++) { float f = i / (n - 1f), lat = mix(-0.43f, 1.50f, f), a = c * TAU / k + f * 3.9f - turn, q = R * cos(lat); X[i] = cos(a) * q; Y[i] = Math.max(0.08f, cy + R * sin(lat)); Z[i] = sin(a) * q; float near = X[i] * m.eye(0) + Z[i] * m.eye(2) > 0 ? 0.6f : 1; W[i] = R * 0.15f * sin(PI * (0.12f + 0.80f * f)); A[i] = smooth(f * 6) * near * (1 - smooth((f - 0.88f) / 0.12f)); }
            tube(m, n, deep, pale, 0.97f * on); edge(m, n, R * 0.010f, white, on);
        }
        for (int c = 0; c < 3; c++) {                                                                // rings that run the other way
            float y = cy + R * (c - 0.8f) * 0.42f, q = (float) Math.sqrt(Math.max(0.1f, R * R - (y - cy) * (y - cy))) * 1.02f;
            for (int s = 0; s < 3; s++) { arm(m, y, q, q, R * 0.05f, s * TAU / 3 + turn * (1.8f + 0.3f * c), 1.35f, R * 0.055f, hue, white, 0.85f * on); edge(m, m.some(14, 8), R * 0.006f, white, on); }
        }
        float knot = R * 0.17f;                                                                     // the knot where they are dragged to
        m.light(0, 1.2f, 0, R * 0.42f, hue, on * (0.55f + 0.2f * sin(t * 0.6f)));
        for (int c = 0, k = m.some(6, 4); c < k; c++) { arm(m, 1.2f + (c - 2.5f) * knot * 0.22f, knot * 1.6f, 0.1f, 0, c * 2.4f + t * 0.5f, 4.2f, knot * 0.28f, deep, white, on); }
        for (int i = 0, k = m.some(44, 16); i < k; i++) { float f = frac(rnd(i, 1) + t * 0.035f), a = i * 2.4f - turn * 2 - f * 2.0f, u = rnd(i, 2) * 1.3f - 0.3f, q = R * (1.15f - f), y = Math.max(0.1f, mix(cy + u * R * 0.8f, 1.2f, f)); m.streak(SOFT, false, cos(a) * q, y, sin(a) * q, -cos(a) * R * 0.13f + sin(a) * R * 0.09f, (1.2f - y) * 0.1f, -sin(a) * R * 0.13f - cos(a) * R * 0.09f, 0.05f, alpha(white, 0), alpha(white, on * smooth(f * 4) * 0.95f)); }
        for (int i = 0, k = m.some(14, 7); i < k; i++) { float a = i * TAU / k + turn * 0.9f; puff(m, cos(a) * R * 0.92f, 0.5f, sin(a) * R * 0.92f, R * 0.12f, deep, pale, 0.75f * on, i, t); }
        for (int c = 0, k = m.some(4, 2); c < k; c++) arm(m, 0.12f, R * 1.02f, R * 0.22f, 0.1f, c * TAU / k + turn * 1.4f, 2.6f, R * 0.045f, deep, pale, 0.8f * on);
        ripple(m, 0, 0.06f, 0, 0, 1, 0, R * 1.2f, 1 - frac(t / 20f), pale);                             // drawn inwards
    }

    /** Gust Jab: the wind made into one punch. A blunt white ram with a collar of cloud slams out, rings of pressure behind it. */
    private static void jab(MagicMesh m, float t, float dur, float L) {
        float o = ease(t / (0.4f * dur)), x = mix(1.7f, L, o), left = 1 - smooth((t - 0.55f * dur) / (0.45f * dur)), R = mix(0.7f, 1.75f, o);
        for (int i = 0; i <= 8; i++) { float a = i / 8f * 1.45f; m.ring(cos(a) * R * 0.75f, sin(a) * R + 0.01f, alpha(blend(CORE, WIND, i / 8f), left * (i == 8 ? 0.15f : 0.55f + 0.35f * i / 8f))); }
        m.turned(SOFT, false, x - R * 0.45f, 0, 0, 1, 0, 0, 18, 0, 0, 0, 0, 0, EVEN);
        for (int i = 0, k = m.some(10, 7); i < k; i++) { float a = i * TAU / k + t * 0.1f; puff(m, x - R * 0.5f, cos(a) * R, sin(a) * R, R * 0.40f, LOW, MIST, 0.95f * left, i, t); }
        for (int s = -1; s <= 1; s += 2) for (int c = 0; c < 2; c++) {                                  // the air it shoves aside
            float q = R * (1.35f + 0.45f * c) + 0.5f * o;
            for (int i = 0; i < 9; i++) { float f = i / 8f, a = -0.85f + 1.7f * f; X[i] = x - 0.3f - 0.9f * (a * a) - 0.4f * c; Y[i] = sin(a) * q * 0.85f; Z[i] = s * cos(a) * q; W[i] = (0.30f - 0.1f * c) * sin(PI * (0.06f + 0.88f * f)); A[i] = sin(PI * (0.06f + 0.9f * f)); }
            tube(m, 9, c == 0 ? WIND : LOW, c == 0 ? CORE : MIST, 0.95f * left); if (c == 0) edge(m, 9, 0.05f, CORE, left);
        }
        for (int i = 0; i < 11; i++) { float a = i * TAU / 11 + 0.3f, q = R * (1.05f + 0.5f * rnd(i, 8) + 0.5f * o); m.streak(SPARK, true, x - 0.2f, cos(a) * q, sin(a) * q, 0, cos(a) * 1.1f, sin(a) * 1.1f, 0.14f, alpha(CORE, left), alpha(WIND, 0)); }
        for (int i = 0; i < 3; i++) { float at = mix(1.7f, x, i / 3f), e = (t - i) / (0.7f * dur); ripple(m, at, 0, 0, 1, 0, 0, 1.3f + 0.55f * i, e, i == 1 ? CORE : MIST); }
        for (int c = 0, k = m.some(6, 4); c < k; c++) {                                              // the fist's wind, streaming back
            float a = c * TAU / k + 0.5f; for (int i = 0; i < 8; i++) { float f = i / 7f, q = R * (0.35f + 0.75f * f), aa = a + (1 - f) * 0.9f; X[i] = mix(1.6f, x - 0.2f, f); Y[i] = cos(aa) * q; Z[i] = sin(aa) * q; W[i] = 0.20f * sin(PI * (0.05f + 0.85f * f)); A[i] = smooth(f * 2.5f); }
            tube(m, 8, WIND, CORE, 0.9f * left);
        }
        for (int i = 0, k = m.some(26, 10); i < k; i++) { float f = frac(rnd(i, 1) + t * 0.11f), a = i * 2.4f, q = (0.4f + 1.5f * rnd(i, 2)) * (0.4f + 0.6f * f), at = mix(1.6f, x + 0.8f, f); m.streak(SOFT, false, at, cos(a) * q, sin(a) * q, 0.9f, cos(a) * 0.22f, sin(a) * 0.22f, 0.03f, alpha(RAIN, 0), alpha(i % 2 == 0 ? RAIN : CORE, left)); }
    }

    /** Static Snap, flying: a spitting knot of black cloud and static, a zigzag thread behind it. */
    private static void snapFlight(MagicMesh m, float t, float dur, float L) {
        float x = Math.min(L, 1.6f + 1.6f * t), left = 1 - smooth((t - dur + 6) / 6); int b = (int) (t / 1.5f);
        if (left < 0.03f) return;
        puff(m, x, 0, 0, 1.15f, NIGHT, 0xFF56688A, 0.95f * left, 1, t * 3);
        m.light(x, 0, 0, 1.7f, GLOW, left * (0.7f + 0.3f * sin(t * 2.6f)));
        for (int i = 0; i < 8; i++) { float a = i * TAU / 8 + b * 0.55f, l = (i % 2 == 0 ? 2.0f : 1.25f) * (0.4f + 0.6f * ease(t / 2.5f)); point3(m, x, cos(a) * 0.35f, sin(a) * 0.35f, 0.2f, cos(a) * l, sin(a) * l, 0.24f, 0.2f, 0.2f, 0.6f, 4, a, DEEP, i % 2 == 0 ? CORE : VOLT, left); }        // the spiked ball of static
        for (int i = 0, k = m.some(9, 6); i < k; i++) { float l = 1.9f + 1.1f * rnd(i + b * 11, 2), dx = way(i, k, 0), dy = way(i, k, 1), dz = way(i, k, 2), a = b * 0.9f, c = cos(a), s = sin(a); zap(m, x, 0, 0, x + (dx * c - dz * s) * l * 0.7f, dy * l, (dx * s + dz * c) * l, 0.15f, i + b * 13, left); }
        float back = Math.max(1.6f, x - 6);
        if (x - back > 0.4f) { strike(m, back, 0, 0, x, 0, 0, 0.1f, 0.1f, b * 5 + 3); }
        for (int i = 0; i < 3; i++) { float at = x - 1.2f - i * 1.3f; if (at > 1.6f) puff(m, at, (rnd(i, b) - 0.5f) * 0.5f, (rnd(i, b + 1) - 0.5f) * 0.9f, 0.32f - 0.06f * i, LOW, HIGH, 0.65f * left, i + 4, t); }
        for (int i = 0, k = m.some(16, 9); i < k; i++) {                                           // static that stays crackling where it went
            float at = 2.6f + i * 1.9f, age = (t - (at - 1.6f) / 1.6f) / 9; if (at > L - 0.5f || age <= 0 || age >= 1) continue;
            int n = i * 7 + (int) (t / 2); float a = i * 2.4f, q = 1.3f + 0.9f * rnd(i, 4) + 1.6f * age;
            puff(m, at, cos(a) * q, sin(a) * q, 0.65f + 0.3f * age, NIGHT, 0xFF56688A, 0.85f * (1 - age), i, t);
            zap(m, at, cos(a) * q, sin(a) * q, at + 0.7f, cos(a + 1.3f) * (q + 0.9f), sin(a + 1.3f) * (q + 0.9f), 0.17f, n, 1 - age);
            zap(m, at, cos(a) * 0.3f, sin(a) * 0.3f, at, cos(a) * q, sin(a) * q, 0.11f, n + 3, (1 - age) * 0.8f);
        }
        float f = 1 - smooth((t - 9) / 9);
        if (f > 0) for (int i = 0; i < 4; i++) { float s = i < 2 ? -1 : 1, up = i % 2 == 0 ? 1.2f : -0.7f, reach = 2.0f + 1.6f * ease(t / 8); strike(m, 1.7f, 0, s * 0.3f, 4.5f + i, up, s * reach, 0.075f, frac(t / 6f + i * 0.27f), i * 11 + (int) (t / 6) * 5); puff(m, 4.5f + i, up, s * reach, 0.5f, NIGHT, 0xFF56688A, 0.85f * f, i + 60, t); }
        float l = 1 - smooth((t - 2) / 5);
        if (l > 0) { ripple(m, 1.8f, 0, 0, 1, 0, 0, 1.6f, t / 7, CORE); for (int i = 0; i < 6; i++) { float a = i * TAU / 6 + 0.2f; zap(m, 1.8f, cos(a) * 0.6f, sin(a) * 0.6f, 1.9f, cos(a) * 1.7f, sin(a) * 1.7f, 0.04f, i + b * 7, l); } }
    }
    /** Static Snap, on impact: a cage of static snaps shut over the spot and crawls on the ground round it. */
    private static void snap(MagicMesh m, float t, float dur, float p) {
        float R = 2.6f * p, o = ease(t / 3), left = 1 - smooth((t - 0.55f * dur) / (0.45f * dur)), g = -0.92f; int b = (int) (t / 2);
        m.light(0, 0, 0, 2.4f * p, GLOW, clamp(1 - t / 7));
        float star = ease(t / 2.5f) * (1 - smooth((t - 0.4f * dur) / (0.35f * dur)));
        if (star > 0.04f) {                                                                         // the snap itself
            axes(m.eye(0), m.eye(1), m.eye(2)); float ax = F[3], ay = F[4], az = F[5], ux = F[6], uy = F[7], uz = F[8], cy = 0.55f * p;
            puff(m, 0, cy, 0, 1.15f * p, NIGHT, 0xFF56688A, 0.9f * star, 9, t);
            for (int i = 0; i < 11; i++) {
                float a = i * TAU / 11 + 0.15f + (b % 2) * 0.14f, l = R * (i % 2 == 0 ? 1.15f : 0.68f) * star * (0.85f + 0.3f * rnd(i, b)), c = cos(a), d = sin(a), dx = ax * c + ux * d, dy = ay * c + uy * d, dz = az * c + uz * d;
                point3(m, dx * 0.35f * p, cy + dy * 0.35f * p, dz * 0.35f * p, dx * l, dy * l, dz * l, 0.27f * p * star, 0.2f * p, 0.18f, 0.35f, 4, a, DEEP, i % 2 == 0 ? CORE : VOLT, 1);
                if (i % 2 == 0) zap(m, dx * l * 0.45f, cy + dy * l * 0.45f, dz * l * 0.45f, dx * l * 1.2f - dy * 0.5f * p, cy + dy * l * 1.2f + dx * 0.5f * p, dz * l * 1.2f, 0.11f * p, i + b * 5, star);
            }
            m.light(0, cy, 0, 0.9f * p, CORE, star);
        }
        for (int i = 0; i < 9; i++) { float a = i * TAU / 9 + 0.2f * rnd(i, 1); strike(m, 0, g + 0.08f, 0, cos(a) * R * o, g + 0.08f, sin(a) * R * o, 0.05f * p, (t - 0.1f) / (0.55f * dur), i * 3 + b); }
        for (int i = 0; i < 3; i++) {                                                                // the cage: arches from rim to rim
            float a = i * PI / 3 + 0.3f;
            for (int k = 0; k < 2; k++) { float a0 = a + k * PI; zap(m, cos(a0) * R * o, g, sin(a0) * R * o, cos(a0) * R * 0.66f * o, g + 2.3f * p, sin(a0) * R * 0.66f * o, 0.08f * p, i * 9 + k + b * 17, left); zap(m, cos(a0) * R * 0.66f * o, g + 2.3f * p, sin(a0) * R * 0.66f * o, 0, g + 3.4f * p * o, 0, 0.08f * p, i * 9 + k + 50 + b * 17, left); }
        }
        ripple(m, 0, g + 0.05f, 0, 0, 1, 0, R * 1.1f, t / 9, CORE);
        for (int i = 0, k = m.some(7, 4); i < k; i++) { float a = i * TAU / k, q = R * (0.3f + 0.55f * o); puff(m, cos(a) * q, g + 0.2f, sin(a) * q, 0.42f * p, NIGHT, HIGH, 0.8f * left, i, t); }
        for (int i = 0, k = m.some(10, 5); i < k; i++) { int n = i + b * 11; float a = n * 2.4f, q = R * 0.75f * rnd(n, 3), y = g + 0.15f + 1.5f * rnd(n, 4); zap(m, cos(a) * q, y, sin(a) * q, cos(a + 1) * q, y + 0.5f * (rnd(n, 5) - 0.5f), sin(a + 1) * q, 0.035f * p, n, left); }
        sparks(m, 0, 0, 0, R, t / (0.6f * dur), 16, 3, GLOW, CORE);
    }

    /** Squall Step: a squall rips down your path, slanting rain and two rolls of cloud, and throws its wings open where you land. */
    private static void squallStep(MagicMesh m, float t, float dur, float L) {
        float o = ease(t / (0.3f * dur)), x = L * o, left = 1 - smooth((t - 0.5f * dur) / (0.5f * dur)), g = -1.0f;
        for (int s = -1; s <= 1; s += 2) for (int i = 0, k = m.some(7, 4); i < k; i++) { float f = i / (k - 1f), at = mix(0.2f, x, f); if (at <= x) puff(m, at, g + 0.55f + 0.2f * rnd(i, s + 3), s * (1.15f + 0.35f * sin(f * 9 + t * 0.4f)), 0.55f + 0.2f * f, LOW, HIGH, 0.9f * left * (0.35f + 0.65f * f), i + s * 9, t); }
        for (int i = 0, k = m.some(9, 6); i < k; i++) { float f = (i + 0.5f) / k, at = x * f; puff(m, at, 1.45f + 0.25f * sin(i * 2.7f + t * 0.5f), (i % 2 * 2 - 1) * (0.9f + 1.0f * rnd(i, 7)), 0.62f + 0.3f * f, LOW, MIST, 0.95f * left, i + 30, t * 2); for (int k2 = 0; k2 < 3; k2++) { float z2 = (i % 2 * 2 - 1) * (0.9f + 1.0f * rnd(i, 7)) + (k2 - 1) * 0.32f, fall = frac(t * 0.14f + rnd(i * 3 + k2, 9)); m.streak(SOFT, false, at + 0.2f * k2, 1.2f - 1.9f * fall, z2, 0.28f, -0.75f, 0, 0.03f, alpha(RAIN, 0.2f * left), alpha(RAIN, left)); } }      // the roll of cloud overhead
        for (int s = -1; s <= 1; s += 2) strike(m, x * 0.45f, 1.4f, s * 1.4f, x * 0.65f, g, s * 1.9f, 0.05f, t / (0.5f * dur) + 0.02f * s, s + 4);
        for (int i = 0, k = m.some(20, 10); i < k; i++) { float a = i * 2.4f, q = 0.95f + 0.85f * rnd(i, 4), at = x * frac(rnd(i, 5) + t * 0.06f); m.streak(SOFT, false, at, Math.max(g + 0.1f, cos(a) * q * 0.85f), sin(a) * q, -2.4f, 0, 0, 0.085f, alpha(CORE, left), alpha(WIND, 0)); }       // speed lines
        for (int i = 0, k = m.some(46, 14); i < k; i++) { float f = rnd(i, 1), at = x * f, z = (rnd(i, 2) - 0.5f) * 3.4f, y = mix(1.8f, g, frac(rnd(i, 3) + t * 0.13f)); if (Math.abs(z) < 0.5f && at > L - 2) continue; m.streak(SOFT, false, at, y, z, 0.75f, -0.45f, 0, 0.026f, alpha(RAIN, 0.1f * left), alpha(RAIN, left)); }
        float a = (t - 0.2f * dur) / (0.45f * dur);                                                   // the landing: wings of wind thrown out to both sides
        if (a > 0 && a < 1) for (int s = -1; s <= 1; s += 2) {
            float w = ease(a * 1.5f), fade = 1 - smooth((a - 0.45f) / 0.55f);
            for (int c = 0; c < 2; c++) { for (int i = 0; i < 12; i++) { float f = i / 11f; X[i] = L + 0.6f - 2.4f * f * f + 0.5f * c; Y[i] = g + 0.25f + (0.9f + 0.9f * c) * f * w; Z[i] = s * (1.2f + 2.4f * f * w); W[i] = (0.44f - 0.12f * c) * sin(PI * (0.1f + 0.82f * f)); A[i] = sin(PI * (0.08f + 0.9f * f)); } tube(m, 12, c == 0 ? LOW : WIND, c == 0 ? HIGH : CORE, 0.95f * fade); edge(m, 12, 0.055f, CORE, fade); }
            ripple(m, L, g + 0.05f, 0, 0, 1, 0, 2.8f, a * 1.3f, MIST);
        }
    }

    /** Rain Curtain: a ring of low cloud over your head lets down a curtain of rain all round you, and it splashes at your feet. */
    private static void curtain(MagicMesh m, float t, float dur, float r) {
        float on = smooth(t / 8) * (1 - smooth((t - dur + 14) / 13)), drop = ease(t / 12), high = 3.3f;
        if (on < 0.02f) return;
        float own = m.eye(0) * m.eye(0) + m.eye(2) * m.eye(2) < r * r ? 0.5f : 1;
        for (int i = 0, k = m.some(13, 8); i < k; i++) { float a = i * TAU / k + t * 0.025f, g = rnd(i, 3); puff(m, cos(a) * r, high + 0.12f + 0.2f * g, sin(a) * r, 0.62f + 0.18f * g, LOW, MIST, 0.96f * on, i, t); }
        for (int layer = 0; layer < 2; layer++) {                                                     // the sheets: folded like cloth, thicker in the folds
            int n = m.some(40, 20), rows = 4; float q = r - 0.14f * layer;
            for (int j = 0; j <= rows; j++) for (int i = 0; i <= n; i++) {
                float f = j / (float) rows, a = i % n * TAU / n, fold = sin(a * 9 + layer * 2 + t * (0.11f - 0.2f * layer) + f * 1.4f), w = q + 0.12f * fold * f, c = cos(a) * w, d = sin(a) * w, near = (cos(a) * (m.eye(0) - c) + sin(a) * (m.eye(2) - d)) > 0 ? 0.55f : 1;
                m.node(c, high - (high - 0.05f) * f * drop, d, 0.5f, 0.5f, alpha(blend(RAIN, CORE, clamp(fold * fold * fold)), on * own * near * (0.10f + 0.36f * clamp(fold * 0.5f + 0.5f)) * (1 - 0.25f * f)));
            }
            m.net(SOFT, false, n + 1);
        }
        rain(m, m.some(90, 30), 0, 0, r * 0.92f, r * 1.10f, 0.02f, high * drop + 0.02f, 0.02f, t * 1.3f, on, 0.026f);
        for (int i = 0, k = m.some(14, 6); i < k; i++) { float c = t * 0.11f + rnd(i, 5), f = frac(c); int o = (int) c * 5 + i; float a = o * 2.4f, q = r * (0.9f + 0.2f * rnd(o, 6)); ripple(m, cos(a) * q, 0.04f, sin(a) * q, 0, 1, 0, 0.45f, f, alpha(CORE, on)); if (f < 0.6f) for (int s = -1; s <= 1; s += 2) m.streak(SOFT, false, cos(a) * q, 0.05f, sin(a) * q, s * 0.12f, 0.45f * (1 - f), -s * 0.08f, 0.028f, alpha(RAIN, on), alpha(RAIN, 0)); }
        ripple(m, 0, 0.05f, 0, 0, 1, 0, r, frac(t / 24f), RAIN);
    }

    /** Thunderhead Strike: an anvil of black cloud towers up over the foe and drops one great bolt that cracks the ground. */
    private static void thunderhead(MagicMesh m, float t, float dur, float p) {
        float on = smooth(t / 2) * (1 - smooth((t - 0.66f * dur) / (0.34f * dur))), grow = ease(t / 5), g = -0.95f, high = 6.2f * p, hit = (t - 4) / (0.7f * dur), flash = hit > 0 ? clamp(1 - hit * 1.6f) : 0;
        int dark = blend(NIGHT, 0xFF7FA8DC, 0.6f * flash), pale = blend(HIGH, CORE, 0.8f * flash);
        cloud(m, 0, high, 0, 1.35f * p * grow, 6, dark, pale, 0.97f * on, 2, t);                        // the foot, the tower, the anvil
        cloud(m, 0, high + 1.25f * p, 0, 1.15f * p * grow, 6, dark, pale, 0.97f * on, 11, t);
        for (int i = 0, k = m.some(11, 7); i < k; i++) { float a = i * TAU / k + t * 0.015f; puff(m, cos(a) * 2.7f * p * grow, high + 2.35f * p, sin(a) * 2.7f * p * grow, 1.0f * p, LOW, blend(MIST, CORE, flash), 0.93f * on, i + 60, t); }
        cloud(m, 0, high + 2.25f * p, 0, 1.7f * p * grow, 7, LOW, blend(MIST, CORE, flash), 0.95f * on, 23, t);
        if (hit <= 0) { for (int i = 0; i < 4; i++) { float a = i * PI / 2 + 0.5f; zap(m, cos(a) * 0.9f * p, g + 0.1f, sin(a) * 0.9f * p, 0, g + 1.6f, 0, 0.035f, i + (int) t * 5, 1); } rain(m, m.some(24, 8), 0, 0, 0.2f, 2.0f * p, g, high, 0.05f, t, grow, 0.026f); return; }
        float life = hit * 1.25f;
        strike(m, 0, high, 0, 0, g, 0, 0.45f * p, life, 5); strike(m, 0.5f * p, high - 0.3f, 0.2f, 0, g, 0, 0.11f * p, life * 1.15f, 17); strike(m, -0.4f * p, high, -0.3f, 0.1f, g + 1.2f, 0, 0.08f * p, (hit - 0.18f) * 1.8f, 29);
        if (hit < 0.3f) { X[0] = 0; for (int i = 0; i < 2; i++) { Y[i] = i == 0 ? g : high; Z[i] = 0; X[i] = 0; m.point(X[i], Y[i], Z[i], 0.6f * p * (1 - hit * 3), alpha(CORE, 0.9f)); } m.ribbon(SOFT, true, 0, 0.5f); }
        m.light(0, g + 0.5f, 0, 3.0f * p, GLOW, clamp(1 - hit * 1.8f));
        float o = ease(hit * 2.0f), fade = 1 - smooth((hit - 0.75f) / 0.25f);
        for (int i = 0; i < 8; i++) { float a = i * TAU / 8 + 0.3f, l = 2.7f * p * o; strike(m, 0, g + 0.06f, 0, cos(a) * l, g + 0.05f, sin(a) * l, 0.05f * p, hit * 1.1f, i * 3 + 1); }
        m.sign(CRACK, false, 0, g + 0.03f, 0, 0, 1, 0, 2.8f * p * o, 0.4f, alpha(NIGHT, fade));
        ripple(m, 0, g + 0.1f, 0, 0, 1, 0, 3.4f * p, hit * 1.3f, CORE);
        for (int i = 0, k = m.some(9, 5); i < k; i++) { float a = i * TAU / k, q = p * (0.6f + 1.9f * o); puff(m, cos(a) * q, g + 0.3f + 0.9f * hit * rnd(i, 2), sin(a) * q, p * (0.4f + 0.35f * o), LOW, MIST, 0.82f * fade, i + 30, t); }
        for (int i = 0, k = m.some(10, 5); i < k; i++) { float a = i * 2.4f, d = p * (0.5f + 2.0f * rnd(i, 4)) * o, y = g + 2.6f * p * hit * (1 - hit) * (1 + rnd(i, 5)); rock(m, cos(a) * d, y + 0.1f, sin(a) * d, 0.17f * p * fade, i + t * 0.3f, 0xFF2A2620, 0xFF8A8478); }
        sparks(m, 0, g + 0.2f, 0, 3.0f * p, hit * 1.4f, 24, 7, GLOW, CORE);
    }

    /** Hailstone Volley: each shot is a lump of ice as big as your head and more, tumbling, trailing frost. */
    private static void hailstone(MagicMesh m, float t, float dur, float L) {
        float x = Math.min(L, 1.7f + 1.8f * t), left = x < L ? 1 - smooth((t - dur + 4) / 4) : 1 - smooth((t - (L - 1.7f) / 1.8f) / 2);
        float l = 1 - smooth((t - 6) / 9);
        if (l > 0) { puff(m, 1.9f, -0.1f, 0, 0.45f + 0.1f * t, ICE0, ICE1, 0.75f * l, 3, t); for (int i = 0, k = m.some(7, 4); i < k; i++) { float a = i * TAU / k + 0.3f; ice(m, 1.9f, cos(a) * (0.7f + 0.2f * t), sin(a) * (0.7f + 0.2f * t), 0.13f * l, i + t * 0.6f); } ripple(m, 1.8f, 0, 0, 1, 0, 0, 1.7f, t / 8, ICE1); }
        float spill = 1 - smooth((t - 13) / 5);
        if (spill > 0) for (int i = 0, k = m.some(7, 4); i < k; i++) { float f = clamp((t - i % 4 * 1.2f) / 11), s = i % 2 * 2 - 1, at = 2.2f + 3.6f * rnd(i, 4), z = s * (0.8f + 1.8f * rnd(i, 5)), y = 1.9f + 0.7f * rnd(i, 6) - 3.5f * f * f; if (t < i % 4 * 1.2f) continue; y = Math.max(-1.5f, y); hail(m, at, y, z, 0.85f * spill, i + t * 0.5f); if (y > -1.5f) m.streak(SOFT, false, at, y + 0.1f, z, -0.1f, 0.9f * f, 0, 0.05f, alpha(ICE1, spill), alpha(RAIN, 0)); else ripple(m, at, -1.52f, z, 0, 1, 0, 0.5f, frac(f * 3), alpha(ICE1, spill)); }
        for (int i = 0; i < 6; i++) {
            float at = 3.0f + i * 3.2f, age = (t - (at - 1.7f) / 1.8f) / 10; if (at > L - 0.5f || age <= 0 || age >= 1) continue;
            for (int k = 0; k < 3; k++) { float a = i * 2.4f + k * TAU / 3, q = 0.6f + 1.2f * ease(age); puff(m, at, cos(a) * q, sin(a) * q, 0.42f + 0.2f * age, ICE0, ICE1, 0.65f * (1 - age), i * 3 + k, t); ice(m, at + 0.4f, cos(a + 1) * (q + 0.3f), sin(a + 1) * (q + 0.3f) - 0.5f * age * age, 0.12f * (1 - age), i + k + t * 0.6f); }
        }
        if (left < 0.03f) return;
        hail(m, x, 0, 0, 2.3f * smooth(t / 2 + 0.3f) * left, t * 0.55f);
        float back = Math.min(x - 1.5f, 5);
        if (back > 0.2f) {
            for (int c = 0; c < 3; c++) { for (int i = 0; i < 9; i++) { float f = i / 8f, a = c * TAU / 3 + f * 4 - t * 0.6f, q = 0.90f * f + 0.05f; X[i] = x - 0.6f - back * (1 - f); Y[i] = cos(a) * q; Z[i] = sin(a) * q; W[i] = 0.14f + 0.30f * f; A[i] = smooth(f * 2); } tube(m, 9, ICE0, ICE1, 0.8f * left); }
            for (int i = 0, k = m.some(9, 4); i < k; i++) { float f = frac(rnd(i, 1) + t * 0.13f); ice(m, x - back * f, (rnd(i, 2) - 0.5f) * 2.2f - 0.5f * f, (rnd(i, 3) - 0.5f) * 2.2f, 0.24f * (1 - 0.6f * f) * left, i + t * 0.5f); }
        }
    }
    /** Hailstone Volley, on impact: the ice bursts to pieces and frosts the ground. */
    private static void shatter(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), o = ease(e * 2.2f), left = 1 - smooth((e - 0.55f) / 0.45f), R = 3.2f * p, g = -0.95f;
        m.light(0, 0, 0, 1.6f * p, ICE1, clamp(1 - e * 3.5f));
        for (int i = 0, k = m.some(12, 7); i < k; i++) { float dx = way(i, k, 0), dy = way(i, k, 1) * 0.6f + 0.45f, dz = way(i, k, 2), d = R * o * (0.6f + 0.5f * rnd(i, 1)), y = Math.max(g + 0.1f, dy * d - 2.2f * p * e * e); point3(m, dx * d, y, dz * d, dx * 0.95f * p, dy * 0.95f * p, dz * 0.95f * p, 0.33f * p * left, 0.3f * p, 0.4f, 0.6f, 4, i + t * 0.4f, ICE_DARK, ICE_BLUE, left); }
        for (int i = 0; i < 3; i++) { float a = i * 2.2f + 0.5f, d = R * 0.6f * o; hail(m, cos(a) * d, Math.max(g + 0.2f, 4.4f * p * o - 6.0f * p * e * e), sin(a) * d, 1.6f * p * left, t * 0.5f + i); }
        for (int i = 0; i < 4; i++) { float f = i / 3f; puff(m, (rnd(i, 4) - 0.5f) * p, g + (0.5f + 3.6f * f) * p * o, (rnd(i, 5) - 0.5f) * p, (1.15f - 0.45f * f) * p * (0.6f + 0.6f * o), 0xFF3F5F88, 0xFFD6EEFF, 0.85f * (1 - smooth((e - 0.35f - 0.1f * (1 - f)) / 0.5f)), i + 20, t); }
        for (int i = 0; i < 8; i++) { float a = i * TAU / 8 + 0.2f; point3(m, cos(a) * R * 0.45f * o, g, sin(a) * R * 0.45f * o, cos(a) * 1.0f * p, (i % 2 == 0 ? 3.3f : 2.1f) * p * o, sin(a) * 1.0f * p, 0.45f * p * left, 0.4f * p, 0.3f, 0.7f, 4, a, ICE_DARK, ICE_BLUE, left); }        // frost spikes
        for (int i = 0, k = m.some(7, 4); i < k; i++) { float a = i * TAU / k, q = R * 0.8f * o; puff(m, cos(a) * q, g + 0.25f, sin(a) * q, 0.55f * p, ICE0, ICE1, 0.7f * left, i, t); }
        ripple(m, 0, g + 0.05f, 0, 0, 1, 0, R * 1.2f, e * 1.8f, ICE1);
    }

    /** Squall Front: a wall of gale, a rolling shelf of black cloud above sheets of driven rain, ploughs straight ahead. */
    private static void front(MagicMesh m, float t, float dur, float L) {
        float o = ease(t / (0.45f * dur)), x = mix(1.8f, L, o), left = 1 - smooth((t - 0.62f * dur) / (0.38f * dur)), g = -1.55f, grow = smooth(t / 3 + 0.35f);
        for (int i = 0, k = m.some(9, 6); i < k; i++) { float u = i / (k - 1f) - 0.5f, z = u * 5.4f, back = 3.0f * u * u * 2; puff(m, x - back + 0.15f * sin(t * 0.7f + i * 2), 2.8f * grow + 0.15f * sin(i * 3 + t * 0.4f) - 1.2f * u * u, z, 1.25f * grow, NIGHT, HIGH, 0.97f * left, i, t * 2); puff(m, x - back - 0.9f, 3.2f * grow - 1.2f * u * u, z * 0.8f, 0.9f * grow, LOW, HIGH, 0.88f * left, i + 9, t); puff(m, x - back + 0.4f, g + 0.55f, z, 0.68f * grow, 0xFF5A6578, MIST, 0.88f * left, i + 21, t * 2); }
        for (int c = 0, k = m.some(7, 4); c < k; c++) {                                              // the face of the gale: curved ribs from the shelf to the ground
            float u = c / (k - 1f) - 0.5f, z = u * 4.6f;
            for (int i = 0; i < 10; i++) { float f = i / 9f; X[i] = x - 4 * u * u + 1.0f * sin(PI * f) - 0.1f; Y[i] = mix(2.6f * grow, g + 0.2f, f); Z[i] = z + 0.2f * sin(f * 6 + t * 0.6f + c); W[i] = 0.32f * sin(PI * (0.12f + 0.76f * f)); A[i] = sin(PI * (0.1f + 0.8f * f)); }
            tube(m, 10, c % 2 == 0 ? WIND : LOW, c % 2 == 0 ? CORE : HIGH, 0.85f * left); edge(m, 10, 0.05f, CORE, left);
        }
        for (int s = -1; s <= 1; s += 2) {                                                            // the lane it tears: two low rolls of spray down both flanks
            for (int i = 0; i < 16; i++) { float f = i / 15f; X[i] = mix(1.8f, x - 1.2f, f); Y[i] = g + 0.5f + 0.55f * f + 0.25f * sin(f * 11 - t * 0.8f); Z[i] = s * (1.5f + 0.75f * f + 0.15f * sin(f * 8 + t)); W[i] = 0.18f + 0.42f * f; A[i] = smooth(f * 3) * (i == 15 ? 0.2f : 1); }
            tube(m, 16, LOW, HIGH, 0.85f * left); edge(m, 16, 0.045f, CORE, left);
        }
        for (int i = 0, k = m.some(64, 20); i < k; i++) { float f = frac(rnd(i, 1) + t * 0.15f), z = (rnd(i, 2) - 0.5f) * 5.2f, y = mix(2.6f, g, f); m.streak(SOFT, false, x - 0.3f - 2.0f * rnd(i, 3) + 0.9f * f, y, z, 0.6f, -0.65f, 0, 0.038f, alpha(RAIN, 0.1f * left), alpha(RAIN, left)); }
        for (int i = 0, k = m.some(20, 8); i < k; i++) { float y = mix(g + 0.2f, 2.0f, rnd(i, 4)), z = (rnd(i, 5) - 0.5f) * 4.4f, at = x + frac(rnd(i, 6) + t * 0.14f) * 2.4f - 1.2f; m.streak(SOFT, false, at, y, z, 1.5f, 0, 0, 0.032f, alpha(CORE, 0), alpha(CORE, 0.95f * left)); }
        float beat = t / 5f; strike(m, x, 2.5f, (rnd((int) beat, 1) - 0.5f) * 3.6f, x + 0.6f, g, (rnd((int) beat, 2) - 0.5f) * 3.6f, 0.08f, frac(beat), (int) beat * 7 + 1);
        ripple(m, x, 0, 0, 1, 0, 0, 2.6f, t / 9, MIST);
    }

    /** Downburst: a heavy cloud drops a column of freezing air straight down; it hits the ground and rolls out as a ring of white. */
    private static void downburst(MagicMesh m, float t, float dur, float r) {
        float on = smooth(t / 2) * (1 - smooth((t - 0.7f * dur) / (0.3f * dur))), fall = clamp(t / (0.2f * dur)), high = 7.5f, s = r / 5f, foot = high * (1 - fall * fall), h = clamp((t - 0.2f * dur) / (0.55f * dur)), o = ease(h);
        cloud(m, 0, high, 0, 3.8f * s * smooth(t / 3 + 0.3f), 11, LOW, 0xFFC6E4F4, 0.96f * on, 4, t);
        int n = m.some(16, 10), rows = 6;                                                            // the column
        float col = 1 - smooth((h - 0.45f) / 0.45f);
        for (int j = 0; j <= rows; j++) for (int i = 0; i <= n; i++) {
            float f = j / (float) rows, a = i % n * TAU / n, w = s * (2.4f + 1.4f * (1 - f) * (1 - f) * (fall >= 1 ? 1 : 0)), y = mix(foot, high, f), k = 0.5f + 0.5f * sin(a * 5 + f * 9 + t * 1.6f);
            m.node(cos(a) * w, y, sin(a) * w, 0.5f, 0.5f, alpha(blend(0xFF5E86AC, 0xFFEFFCFF, k * k), on * col * (0.30f + 0.55f * k) * (1 - smooth((f - 0.8f) / 0.2f))));
        }
        m.net(SOFT, false, n + 1);
        for (int i = 0, k = m.some(40, 14); i < k; i++) { float f = frac(rnd(i, 1) + t * 0.16f), a = i * 2.4f, q = s * 2.6f * (float) Math.sqrt(rnd(i, 2)), y = mix(high, 0.9f, f); if (y > foot) m.streak(SOFT, false, cos(a) * q, y, sin(a) * q, 0, -1.3f, 0, 0.045f, alpha(CORE, 0), alpha(CORE, on * col)); }
        if (fall < 1) { puff(m, 0, foot + 0.5f, 0, 2.4f * s, 0xFF5E86AC, 0xFFF2FCFF, 0.95f, 8, t); return; }
        m.light(0, 0.4f, 0, 2.4f * s, 0xFFCDEFFF, clamp(1 - h * 3));
        float q = mix(1.1f * s, r * 0.93f, o), gone = 1 - smooth((t - 0.75f * dur) / (0.25f * dur));      // the outflow: a ring of cold mist rolling on the ground
        for (int i = 0, k = m.some(18, 10); i < k; i++) { float a = i * TAU / k + 0.2f * rnd(i, 1), g = rnd(i, 3); puff(m, cos(a) * q, s * (0.5f + 0.2f * g), sin(a) * q, s * (0.75f + 0.35f * g) * (0.6f + 0.4f * o), 0xFF6E9ABE, 0xFFF6FEFF, 0.92f * gone, i + 10, t + h * 30); }
        for (int c = 0, k = m.some(8, 5); c < k; c++) { float a = c * TAU / k; for (int i = 0; i < 9; i++) { float f = i / 8f, d = q * (0.25f + 0.95f * f); X[i] = cos(a + f * 0.35f) * d; Z[i] = sin(a + f * 0.35f) * d; Y[i] = 0.25f + s * 1.2f * sin(PI * f) * f; W[i] = 0.20f * s * sin(PI * (0.08f + 0.84f * f)); A[i] = sin(PI * f); } tube(m, 9, WIND, CORE, 0.9f * gone); edge(m, 9, 0.04f * s, CORE, gone); }
        for (int i = 0, k = m.some(14, 8); i < k; i++) { float a = i * 2.4f, d = r * (0.2f + 0.65f * rnd(i, 4)); point3(m, cos(a) * d, 0, sin(a) * d, cos(a) * 0.25f * s, (0.5f + 0.6f * rnd(i, 5)) * s * ease((h - 0.06f * d) * 4), sin(a) * 0.25f * s, 0.14f * s * (1 - smooth((t - 0.8f * dur) / (0.2f * dur))), 0.15f * s, 0.35f, 0.7f, 4, a, ICE0, ICE1, 1); }
        ripple(m, 0, 0.06f, 0, 0, 1, 0, r, h * 1.3f, CORE);
        m.sign(SIGIL_FROST, false, 0, 0.03f, 0, 0, 1, 0, r * 0.85f * o, 0.3f, alpha(0xFFCFEAFF, 0.75f * gone));
    }

    /** Thundercloud: your own little storm rides over your head and every second flings hail, rain and sparks at all that is near. */
    private static void cloudFriend(MagicMesh m, float t, float dur, float r) {
        float on = smooth(t / 6) * (1 - smooth((t - dur + 10) / 9)), high = 3.7f + 0.12f * sin(t * 0.16f), e = frac(t / 20f) * 20; int b = (int) (t / 20f);
        if (on < 0.02f) return;
        float flash = clamp(1 - e / 6), swell = 1 + 0.12f * clamp(1 - e / 5) - 0.08f * clamp((e - 14) / 6);
        cloud(m, 0, high, 0, 1.75f * swell, 9, blend(NIGHT, 0xFF7FA8DC, 0.6f * flash), blend(HIGH, CORE, 0.8f * flash), 0.97f * on, 7, t);
        for (int i = 0; i < 3; i++) { int n = (int) (t / 3) * 3 + i; float a = n * 2.4f; zap(m, cos(a) * 1.2f, high - 0.1f, sin(a) * 1.2f, cos(a + 1.4f) * 1.4f, high - 0.55f * rnd(n, 1), sin(a + 1.4f) * 1.4f, 0.04f, n, on * 0.9f); }
        rain(m, m.some(48, 14), 0, 0, 0.7f, 2.2f, 0.3f, high - 0.2f, 0.06f, t, on, 0.026f);
        float fly = clamp(e / 9f);
        for (int i = 0, k = m.some(11, 6); i < k; i++) {                                                // the pelting: ice on a falling arc to all sides
            int n = b * 13 + i; float a = i * TAU / k + rnd(n, 1), q = r * (0.45f + 0.5f * rnd(n, 2)), x = cos(a) * q, z = sin(a) * q;
            if (fly < 1) { float f = fly, px = x * f, py = mix(high - 0.3f, 0.15f, f * f), pz = z * f, g = Math.max(0, f - 0.22f); ice(m, px, py, pz, 0.24f * on, n + t); m.streak(SOFT, false, px, py, pz, x * g - px, mix(high - 0.3f, 0.15f, g * g) - py, z * g - pz, 0.16f, alpha(ICE1, 0.9f * on), alpha(RAIN, 0)); }
            else { float a2 = (e - 9) / 10f; ripple(m, x, 0.05f, z, 0, 1, 0, 1.2f, a2, alpha(CORE, on)); if (a2 < 1) { puff(m, x, 0.4f + 1.0f * a2, z, 0.55f + 0.3f * a2, LOW, MIST, 0.85f * (1 - a2) * on, n, t); for (int s = -1; s <= 1; s += 2) m.streak(SOFT, false, x + s * 0.2f, 0.1f + a2, z, 0, 0.7f * (1 - a2), 0, 0.035f, alpha(CORE, 0), alpha(CORE, on)); } }
        }
        for (int i = 0; i < 2; i++) { int n = b * 7 + i; float a = n * 2.4f, q = r * (0.35f + 0.4f * rnd(n, 3)); strike(m, cos(a) * 0.7f, high - 0.3f, sin(a) * 0.7f, cos(a) * q, 0.05f, sin(a) * q, 0.11f, (e - 2 - i * 5) / 11f, n * 3); }
        ripple(m, 0, 0.04f, 0, 0, 1, 0, r, e / 12f, RAIN);
    }

    /** Tempest Barrage, the call: a wheel of black cloud gathers high over you and flickers as it throws its bolts. */
    private static void gathering(MagicMesh m, float t, float dur, float r) {
        float on = smooth(t / 3) * (1 - smooth((t - 0.75f * dur) / (0.25f * dur))), grow = ease(t / 8), high = 3.9f, e = frac((t - 4) / 4f); int b = (int) ((t - 4) / 4f);
        for (int i = 0, k = m.some(13, 8); i < k; i++) { float a = i * TAU / k + t * 0.09f, g = rnd(i, 3); puff(m, cos(a) * r * grow, high + 0.3f * g, sin(a) * r * grow, 0.9f + 0.3f * g, NIGHT, t > 4 && (i + b) % 4 == 0 ? CORE : HIGH, 0.96f * on, i, t); }
        for (int c = 0, k = m.some(6, 4); c < k; c++) { arm(m, high, r * 1.15f * grow, 0.4f, 0.8f, c * TAU / k + t * 0.16f, 2.2f, 0.30f, LOW, HIGH, 0.9f * on); edge(m, m.some(14, 8), 0.045f, WIND, on); }
        for (int i = 0; i < 3; i++) { int n = b * 3 + i; float a = n * 2.4f; strike(m, 0, high + 0.6f, 0, cos(a) * r * 1.1f, high - 0.2f, sin(a) * r * 1.1f, 0.055f, t > 4 ? e : 1, n * 5); }
        zap(m, 0, high + 0.6f, 0, 0, high + 3.4f, 0, 0.09f, b * 7, on * (1 - e));
        m.light(0, high + 0.4f, 0, 1.6f, GLOW, on * (0.35f + 0.4f * clamp(1 - e * 2)));
        ripple(m, 0, 0.05f, 0, 0, 1, 0, r * 0.8f, t / 14, MIST);
    }
    /** Tempest Barrage, one bolt: a black knot of cloud high up, a forked bolt straight to the mark, the ground thrown open. The line runs from the cloud (0) to the mark ({@code len}). */
    private static void skyBolt(MagicMesh m, float t, float dur, float L) {
        float on = 1 - smooth((t - 0.6f * dur) / (0.4f * dur)), hit = clamp(t / (0.8f * dur));
        for (int i = 0, k = m.some(7, 5); i < k; i++) { float a = i * TAU / k + t * 0.1f; puff(m, i % 2 * 0.3f, cos(a) * 1.1f, sin(a) * 1.1f, 0.85f, NIGHT, t < 6 ? MIST : HIGH, 0.96f * on, i, t); }
        puff(m, 0.1f, 0, 0, 1.0f, NIGHT, t < 6 ? CORE : HIGH, 0.97f * on, 9, t);
        float life = clamp((t - 0.5f) / (0.75f * dur)) + 0.01f;
        strike(m, 0.4f, 0, 0, L, 0, 0, 0.2f, life, 3); strike(m, 0.6f, 0.7f, 0.3f, L, 0, 0, 0.07f, life * 1.2f, 41);
        if (life < 0.3f) { m.point(0.4f, 0, 0, 0.2f, alpha(CORE, 0.6f)); m.point(L, 0, 0, 0.55f, alpha(CORE, 0.8f)); m.ribbon(SOFT, true, 0, 0.5f); }
        float o = ease(hit * 2.2f), g = L - 0.12f;                                                        // at the mark: across the line is level ground
        m.light(L - 0.4f, 0, 0, 2.0f, GLOW, clamp(1 - hit * 2));
        ripple(m, g, 0, 0, 1, 0, 0, 2.6f, hit * 1.3f, CORE);
        for (int i = 0; i < 6; i++) { float a = i * TAU / 6 + 0.4f; zap(m, g, 0, 0, g - 0.1f, cos(a) * 2.1f * o, sin(a) * 2.1f * o, 0.07f, i + (int) (t / 3) * 9, on); }
        for (int i = 0, k = m.some(10, 6); i < k; i++) { float a = i * TAU / k, d = 0.4f + 1.5f * o, up = 1.6f * hit * (1 - hit) * (1 + rnd(i, 2)); m.streak(SPARK, true, L - up - 0.1f, cos(a) * d, sin(a) * d, -0.55f * (1 - hit), cos(a) * 0.4f, sin(a) * 0.4f, 0.07f, alpha(GLOW, 0), alpha(CORE, on)); puff(m, L - 0.35f - 0.5f * hit, cos(a + 0.4f) * d * 0.8f, sin(a + 0.4f) * d * 0.8f, 0.34f + 0.2f * o, LOW, MIST, 0.65f * on, i + 20, t); }
    }

    /** Storm Maelstrom: the whole sky winds itself into one whirl. Arms of storm as wide as a courtyard close in, a black funnel rises from the middle and hurls earth and all into the air. */
    private static void maelstrom(MagicMesh m, float t, float dur, float r) {
        float e = t / dur, on = smooth(t / 3) * (1 - smooth((e - 0.76f) / 0.24f)), in = ease(e / 0.3f), rise = ease((e - 0.1f) / 0.34f), s = r / 8f, high = 10.5f * s, turn = t * 0.34f, hurl = clamp((e - 0.3f) / 0.65f);
        if (on < 0.02f) return;
        for (int c = 0, k = m.some(6, 5); c < k; c++) {                                             // the arms on the ground, winding in
            int n = m.some(20, 12);
            for (int i = 0; i < n; i++) { float f = i / (n - 1f), a = c * TAU / k + f * 3.4f - turn, q = r * mix(1.08f - 0.25f * in, 0.14f, f); X[i] = cos(a) * q; Y[i] = 0.3f + 0.9f * s * f * f; Z[i] = sin(a) * q; W[i] = s * (0.35f + 0.75f * sin(PI * f)) * (0.6f + 0.4f * in); A[i] = smooth(f * 4) * (1 - smooth((f - 0.85f) / 0.15f)); }
            tube(m, n, NIGHT, c % 2 == 0 ? HIGH : MIST, 0.95f * on); edge(m, n, 0.09f * s, CORE, on * 0.8f);
        }
        if (rise > 0.02f) {
            int n = m.some(22, 14), rows = 8;                                                       // the funnel: narrow at the foot, wide at the top
            for (int j = 0; j <= rows; j++) for (int i = 0; i <= n; i++) {
                float f = j / (float) rows, a = i % n * TAU / n, q = s * (1.2f + 4.4f * f * f + 0.3f * sin(f * 11 - turn * 2)), k = 0.5f + 0.5f * sin(a * 2 - f * 7 + turn * 3 + sin(a + f * 9 - turn)), sway = sin(f * 3 + t * 0.2f) * 0.7f * s * f, x = cos(a) * q + sway, z = sin(a) * q, near = (cos(a) * (m.eye(0) - x) + sin(a) * (m.eye(2) - z)) > 0 ? 1 : 0.75f;
                m.node(x, high * f * rise, z, 0.5f, 0.5f, alpha(blend(NIGHT, HIGH, k * k * 0.4f), on * near * (0.86f + 0.14f * k) * (1 - smooth((f - 0.9f) / 0.1f))));
            }
            m.net(SOFT, false, n + 1);
            for (int i = 0, k = m.some(18, 10); i < k; i++) { float f = (i + 0.5f) / k, a = i * 2.4f - turn * 1.1f, q = s * (1.2f + 4.4f * f * f); puff(m, cos(a) * q + sin(f * 3 + t * 0.2f) * 0.7f * s * f, high * f * rise, sin(a) * q, s * (0.7f + 1.0f * f) * rise, NIGHT, HIGH, 0.85f * on, i + 80, t); }
            for (int c = 0, k = m.some(3, 2); c < k; c++) { int pts = m.some(22, 12); for (int i = 0; i < pts; i++) { float f = i / (pts - 1f), a = c * TAU / k + f * 10 - turn * 1.3f, q = s * (1.35f + 4.5f * f * f); X[i] = cos(a) * q + sin(f * 3 + t * 0.2f) * 0.7f * s * f; Y[i] = high * f * rise; Z[i] = sin(a) * q; W[i] = s * (0.3f + 0.55f * f); A[i] = sin(PI * (0.06f + 0.88f * f)); } tube(m, pts, WIND, CORE, 0.8f * on); }
            for (int i = 0, k = m.some(16, 9); i < k; i++) { float a = i * TAU / k - turn * 0.35f, g = rnd(i, 3), q = s * (4.4f + 1.6f * g); puff(m, cos(a) * q, high * rise + s * (0.2f + 0.6f * g), sin(a) * q, s * (1.6f + 0.5f * g) * rise, NIGHT, HIGH, 0.94f * on, i, t); }
            cloud(m, 0, high * rise + 0.3f * s, 0, 3.4f * s * rise, 7, NIGHT, HIGH, 0.95f * on, 5, t);
        }
        if (hurl > 0) for (int i = 0, k = m.some(15, 7); i < k; i++) {                                  // blocks of the ground torn up and thrown
            float a = i * 2.4f - turn * 0.8f - hurl * 2, h = clamp(hurl * (1.2f + 0.7f * rnd(i, 1)) - 0.2f * rnd(i, 2)), q = s * (1.6f + 1.4f * rnd(i, 3) + 3.6f * h * h), y = high * 0.85f * ease(h) * (0.45f + 0.55f * rnd(i, 4));
            if (h <= 0) continue; PaintFigure.rest(); PaintFigure.bend(0, t * 0.21f + i, t * 0.13f, i + t * 0.09f); CLOD.draw(m, cos(a) * q, y + 0.3f, sin(a) * q, s * (0.055f + 0.035f * rnd(i, 5)) * (1 - smooth((e - 0.85f) / 0.15f)), 0, 0, -99, 99, 0.1f, 0xFFFFFFFF);
        }
        for (int i = 0, k = m.some(28, 10); i < k; i++) { float f = frac(rnd(i, 1) + t * 0.03f), a = i * 2.4f - turn * 1.7f, q = s * (1.4f + 4.2f * f * f + 1.0f * rnd(i, 2)); m.streak(SOFT, false, cos(a) * q, high * f * rise, sin(a) * q, sin(a) * 1.3f * s, 0.25f * s, -cos(a) * 1.3f * s, 0.05f, alpha(RAIN, 0), alpha(RAIN, on)); }
        for (int i = 0; i < 2; i++) { float beat = (t + i * 3) / 7f; int b = (int) beat * 2 + i; float a = b * 2.4f, q = r * (0.45f + 0.45f * rnd(b, 2)); strike(m, cos(a) * s * 3.5f, high * rise, sin(a) * s * 3.5f, cos(a) * q, 0.05f, sin(a) * q, 0.12f * s, frac(beat) * 1.2f, b * 3); }
        float boom = (e - 0.34f) * 3;                                                                // the throw
        if (boom > 0) { strike(m, 0, high * rise, 0, 0, 0, 0, 0.3f * s, boom * 0.8f, 9); m.light(0, 1, 0, 4.0f * s, GLOW, clamp(1 - boom * 2)); ripple(m, 0, 0.12f, 0, 0, 1, 0, r * 1.15f, boom * 0.9f, CORE); }
        ripple(m, 0, 0.06f, 0, 0, 1, 0, r, 1 - frac(t / 12f), MIST);
    }
}
