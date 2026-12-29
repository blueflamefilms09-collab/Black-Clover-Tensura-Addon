package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;
import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Iron Magic, one drawing for every spell: black forged iron, worked bands, rivets, spikes, anvils and chains, red-hot where it was struck, rust where it has been left. */
final class IronSpells extends MagicArt {
    private static final String[] PAGES = {"iron_strike", "iron_bullet", "iron_shrapnel", "iron_sword_rain", "iron_shackles", "iron_charge", "iron_fist", "iron_wall", "immovable_guardian_deity",
            "rust_field", "iron_god_of_war", "iron_anvil", "iron_filings", "magnetic_pull", "iron_curtain"};
    private static final int DARK = 0xFF10141E, IRON = 0xFF5C6E86, BAND0 = 0xFF222B3A, BAND1 = 0xFFA4BAD4, SHINE = 0xFFE4F0FF, HOT = 0xFFFFB040, HOTD = 0xFFC2300A, CORE = 0xFFFFF0C8,
            EARTH0 = 0xFF34261A, EARTH1 = 0xFFA08460, RUSTD = 0xFF3C1C0A, RUST = 0xFFD07C34, GILT = 0xFFF2C27A, SMOKE0 = 0xFF15161C, SMOKE1 = 0xFF5A5C68, WHITE = 0xFFFFFFFF, RUSTY = 0xFFE89A5C;

    private static final int KIT = NAMES.length - 1;
    private static final PaintFigure SPIKE = new PaintFigure("iron_spike", KIT), CASING = new PaintFigure("iron_casing", KIT), FIST = new PaintFigure("iron_gauntlet", KIT), BITS = new PaintFigure("iron_bits", KIT),
            SWORD = new PaintFigure("iron_sword", KIT), CUFF = new PaintFigure("iron_cuff", KIT), BALL = new PaintFigure("iron_ball", KIT), BELL_LO = new PaintFigure("iron_bell_lo", KIT), BELL_HI = new PaintFigure("iron_bell_hi", KIT),
            CROWN = new PaintFigure("iron_crown", KIT), GUARD = new PaintFigure("iron_guardian", KIT), ANVIL = new PaintFigure("iron_anvil", KIT), HAMMER = new PaintFigure("iron_hammer", KIT), STONE = new PaintFigure("iron_lodestone", KIT),
            GOD = new PaintFigure("iron_god", KIT);
    /** The loose pieces: four shards (0..3), a plate, a nail, a rust flake, a rust crust, a filing. */
    private static final int PLATE = 4, NAIL = 5, FLAKE = 6, CRUST = 7, FILING = 8;

    @Override String[] pages() { return PAGES; }

    // ------------------------------------------------------------------ shared pieces
    private static void fig(MagicMesh m, PaintFigure f, float x, float y, float z, float scale, float yaw, float tip, float left, int tone) {
        if (scale < 0.001f || left < 0.05f) return;
        f.draw(m, x, y, z, scale, yaw, tip, -99, 99, 0.1f, alpha(tone, left));
    }
    /** A figure with no joint bent. */
    private static void still(MagicMesh m, PaintFigure f, float x, float y, float z, float scale, float yaw, float tip, float left) { PaintFigure.rest(); fig(m, f, x, y, z, scale, yaw, tip, left, WHITE); }
    /** One loose piece, {@code s} blocks wide, turned. */
    private static void bit(MagicMesh m, int kind, float x, float y, float z, float s, float rx, float ry, float rz) {
        if (s < 0.03f) return;
        PaintFigure.rest(); PaintFigure.bend(kind, rx, ry, rz); BITS.part(m, kind, x, y, z, s / 13);
    }
    /** Splinters, plates and sparks thrown from a blow and falling to the ground at {@code floor}. */
    private static void scrap(MagicMesh m, float x, float y, float z, float reach, float size, float h, int n, int salt, float floor) {
        if (h <= 0 || h >= 1) return;
        for (int i = 0, k = m.some(n, n / 2); i < k; i++) {
            float a = i * 2.39996f + salt, v = 0.5f + 0.5f * rnd(i, salt), d = reach * v * ease(h), up = reach * (1.5f * v * h - 2.0f * h * h);
            bit(m, i % 5, x + cos(a) * d, Math.max(floor + 0.08f, y + up), z + sin(a) * d, size * (0.7f + 0.7f * rnd(i, salt + 1)) * (1 - smooth((h - 0.75f) / 0.25f)), 7 * h + i, 5 * h + i * 2, 6 * h);
        }
    }
    /** A struck-iron flash: a white-hot star, a wide spray of sparks. {@code e} 0..1. */
    private static void clang(MagicMesh m, float x, float y, float z, float r, float e, int salt) {
        if (e <= 0 || e >= 1) return;
        m.light(x, y, z, r * (0.5f + 0.5f * e), HOT, (1 - e) * (1 - e));
        for (int i = 0, k = m.some(10, 5); i < k; i++) {
            float a = i * TAU / k + salt, l = r * (0.7f + 0.6f * rnd(i, salt)), in = l * ease(e), out = l * ease(e * 1.8f), u = cos(a), v = sin(a);
            m.streak(STREAK, false, x, y + v * in, z + u * in, 0, v * (out - in + 0.1f), u * (out - in + 0.1f), 0.07f * r * (1 - e), alpha(HOTD, 1 - e), alpha(CORE, 1 - e));
        }
        sparks(m, x, y, z, r * 1.3f, e, 14, salt, CORE, HOT);
    }
    /** A shock along the ground: a skip of iron grit running outward and the dust it lifts. */
    private static void shock(MagicMesh m, float x, float y, float z, float r, float h) {
        if (h <= 0 || h >= 1) return;
        float o = r * ease(h), left = 1 - h * h;
        for (int i = 0, n = m.some(20, 10); i < n; i++) {
            float a = i * TAU / n + 0.3f * rnd(i, 3), d = o * (0.9f + 0.2f * rnd(i, 4)), c = cos(a), s = sin(a);
            m.streak(STREAK, false, x + c * d * 0.72f, y + 0.12f, z + s * d * 0.72f, c * d * 0.28f, 0.25f * sin(PI * h), s * d * 0.28f, 0.09f * left, alpha(0xFF2A3040, left), alpha(i % 3 == 0 ? HOT : BAND1, left));
            if (i % 2 == 0) rock(m, x + c * d, y + 0.1f + 0.5f * sin(PI * h) * rnd(i, 5), z + s * d, 0.13f * left + 0.02f, i + h * 5, EARTH0, EARTH1);
        }
        ripple(m, x, y + 0.14f, z, 0, 1, 0, r * 1.1f, h, 0xFFFFC070);
    }
    /** Cracks in the ground that glow like the forge. */
    private static void cracks(MagicMesh m, float x, float y, float z, float r, int arms, int salt, float open, float left) {
        if (open <= 0 || left < 0.03f) return;
        for (int k = 0, n = m.some(arms, arms / 2); k < n; k++) {
            float a0 = k * TAU / n + rnd(k, salt) * 0.6f, l = r * (0.7f + 0.3f * rnd(k, salt + 1));
            for (int o = 0; o < 2; o++) {
                for (int i = 0; i <= 5; i++) { float f = i / 5f * open, a = a0 + (rnd(i + k * 7, salt + 2) - 0.5f) * 0.9f * (i == 0 ? 0 : 1); m.point(x + cos(a) * l * f, y + 0.03f + 0.014f * o, z + sin(a) * l * f, (o == 0 ? 0.085f : 0.024f) * (1 - 0.8f * i / 5f) + 0.006f, alpha(o == 0 ? 0xFF140A06 : 0xFFFF7A1C, left)); }
                m.ribbon(RIBBON, false, 0, 0.5f);
            }
        }
    }
    /** Dark smoke of the forge that rolls out and up. */
    private static void smoke(MagicMesh m, float x, float y, float z, float r, float h, int n, int salt, float t) {
        if (h <= 0 || h >= 1) return;
        for (int i = 0, k = m.some(n, n / 2); i < k; i++) { float a = i * 2.39996f + salt, d = r * (0.25f + 0.7f * ease(h)) * (0.6f + 0.6f * rnd(i, salt)); FlowSoft.puff(m, x + cos(a) * d, y + r * 0.1f + r * 0.5f * h * rnd(i, salt + 2), z + sin(a) * d, r * 0.20f * (0.6f + h), SMOKE0, SMOKE1, 0.75f * (1 - h) * smooth(h * 8), i + salt, t); }
    }
    /** Slabs of the ground heaved up round a blow, leaning outward, the grass still on them. */
    private static void slabs(MagicMesh m, float x, float y, float z, float r, float h, int n, int salt) {
        if (h <= 0 || h >= 1) return;
        float k = ease(h * 3.5f), flat = 1 - smooth((h - 0.7f) / 0.3f);
        for (int i = 0, q = m.some(n, n / 2); i < q; i++) {
            float a = i * TAU / q + 0.2f * rnd(i, salt), d = r * (0.66f + 0.3f * rnd(i, salt + 1)), tilt = (0.6f + 0.4f * rnd(i, salt + 2)) * k, c = cos(a), s = sin(a), hw = r * (1.3f / q) * (0.8f + 0.4f * rnd(i, salt + 3)), lg = r * 0.11f * (0.8f + 0.5f * rnd(i, salt + 4)), th = r * 0.035f;
            float cx = x + c * d, cz = z + s * d, cy = y + (lg * sin(tilt) - th) * flat * k;
            if (len(m.eye(0) - cx, m.eye(1) - cy, m.eye(2) - cz) < 3.2f) continue;
            float ax = c * cos(tilt), ay = sin(tilt) * flat, az = s * cos(tilt), ux = -c * sin(tilt), uy = cos(tilt), uz = -s * sin(tilt);
            box(m, cx, cy, cz, ax * lg, ay * lg, az * lg, ux * th, uy * th, uz * th, -s * hw, 0, c * hw, EARTH0, EARTH1, k);
            box(m, cx + ux * th * 1.3f, cy + uy * th * 1.3f, cz + uz * th * 1.3f, ax * lg, ay * lg, az * lg, ux * th * 0.3f, uy * th * 0.3f, uz * th * 0.3f, -s * hw, 0, c * hw, 0xFF2C4A1C, 0xFF7EB04C, k);
        }
    }
    /** A spike of the forge standing out of the ground at x z, leaning by {@code lean} toward the angle {@code a} (0 = +z), {@code s} blocks long. */
    private static void stake(MagicMesh m, float x, float y, float z, float a, float lean, float s, float left) {
        if (s < 0.05f) return;
        still(m, SPIKE, x, y, z, s / 45, a, -PI / 2 + lean, left);
    }
    /** A chain that hangs a little between two points. */
    private static void tie(MagicMesh m, float ax, float ay, float az, float bx, float by, float bz, float sag, float s, int most, float left) {
        for (int i = 0; i <= 8; i++) { float f = i / 8f; X[i] = mix(ax, bx, f); Y[i] = mix(ay, by, f) - sag * 4 * f * (1 - f); Z[i] = mix(az, bz, f); }
        chain(m, 9, s, most, DARK, IRON, BAND1, -1, 0, left);
    }

    // ------------------------------------------------------------------ flying
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        switch (spell) {
            case 0 -> strike(m, t, dur, len, p);
            case 1 -> bullet(m, t, dur, len, p);
            case 2 -> shrapnel(m, t, dur, len);
            case 3 -> blade(m, t, dur, len);
            case 4 -> cuffs(m, t, dur, len);
            case 5 -> charge(m, t, dur, len);
            case 11 -> falling(m, t, dur, len, p);
            case 12 -> filings(m, t, dur, len);
            default -> { return false; }
        }
        return true;
    }

    /** Iron Strike: a ring of red-hot iron spits where it is forged, then one long barbed spike flies from over the shoulder, ringing the air with iron, scale and splinters spiralling after it. */
    private void strike(MagicMesh m, float t, float dur, float len, float p) {
        float go = clamp(t / dur), s = len * go, k = 0.14f * p * (0.5f + 0.5f * ease(t / 2)) * (1 + s / 36), at = Math.max(2.4f, s - 30 * k), left = 1 - smooth((t - dur + 1) / 1), off = 1 - go, oy = 0.3f + 0.35f * off, oz = 0.7f + 0.4f * off;
        clang(m, 1.9f, oy, oz, 1.8f, (t + 0.6f) / 9, 3);
        for (int i = 0; i < 7 && t < 7; i++) { float a = i * TAU / 7 + 0.4f, d = 0.8f + 1.7f * ease(t / 6); bit(m, i % 4, 1.9f + 0.1f * t, oy + sin(a) * d, oz + cos(a) * d, 0.65f * (1 - t / 7), a, t, a); }
        for (int i = 1; i <= 4; i++) {                                                  // the air rings like a struck anvil where it passes
            float x = i * len / 4.8f, age = (s - x) / 11, oo = 1 - x / len;
            clang(m, x, 0.3f + 0.35f * oo, 0.7f + 0.4f * oo, 2.1f, age, i * 3);
        }
        for (int i = 0; i < 4; i++) {                                                   // lesser spikes that fly round the great one
            float a = i * TAU / 4 + t * 0.45f + 0.6f, q = 0.55f + 0.75f * ease(t / 4), x = Math.max(0.9f, at - 2.4f - 0.5f * (i % 2));
            still(m, SPIKE, x, oy + sin(a) * q * (1 + s / 30), oz + cos(a) * q * (1 + s / 30), k * 0.5f, PI / 2, 0, left);
        }
        PaintFigure.rest(); PaintFigure.bend(0, 0, 0, t * 0.9f); fig(m, SPIKE, at, oy, oz, k, PI / 2, 0, left, WHITE);
        if (t > 2) for (int i = 0; i < 2; i++) {                                         // the air round its head, hammered into rings
            float x = Math.max(1.2f, at - (3 + 9 * i) * k), r = (1.0f + 0.45f * i) * (0.6f + s / 22) + 0.12f * sin(t * 1.9f + i * 3);
            hoop(m, x, oy, oz, 1, 0, 0, r, 0.13f, 0.05f, t * (i == 0 ? 0.3f : -0.3f), 20, HOTD, HOT, left);
        }
        float tail = at - 20 * k;
        for (int q = 0; q < 3; q++) {                                                   // three tails of hot scale that wind round its path
            for (int i = 0; i <= 16; i++) { float f = i / 16f, x = Math.max(0.6f, tail - 11 * f), a = q * TAU / 3 + x * 0.8f - t * 0.5f, r = 0.2f + 1.7f * f; m.point(x, oy + sin(a) * r, oz + cos(a) * r, 0.20f * (1 - f) + 0.10f * sin(PI * f) + 0.02f, alpha(blend(CORE, HOTD, f * 1.5f), (1 - f * f * f) * left)); }
            m.ribbon(RIBBON, false, 1.5f, t * 0.1f);
        }
        for (int i = 0, n = m.some(20, 9); i < n; i++) {
            float x = tail - 0.6f * i - 0.3f, a = i * 2.39996f, age = (tail - x) / 7, r = 0.5f + 2.0f * age * rnd(i, 4);
            if (x > 1.2f) bit(m, i % 4, x, oy + sin(a) * r - age * age, oz + cos(a) * r, 0.55f * (1 - clamp(age / 2)) * left, i + t * 0.6f, i * 2, t * 0.4f);
        }
        for (int i = 0; i < 6; i++) { float a = i * TAU / 6; m.streak(STREAK, false, Math.max(0.6f, at - 6), oy + sin(a) * 0.9f, oz + cos(a) * 0.9f, Math.min(5.4f, at - 0.6f), 0, 0, 0.09f, 0x00D0E4FF, alpha(SHINE, 0.7f * left)); }
    }

    /** Iron Bullet: the casing snaps shut round the arm, is torn loose with a burst of forge smoke and flies, banded and spinning, on a tail of fire. */
    private void bullet(MagicMesh m, float t, float dur, float len, float p) {
        float go = clamp(t / dur), s = len * go, k = 0.115f * p * (0.55f + 0.45f * ease(t / 2.5f)) * (1 + s / 30), at = Math.max(2.4f, s - 14 * k), spin = t * 0.5f, left = 1 - smooth((t - dur + 1) / 1), off = 1 - go, oy = 0.3f + 0.25f * off, oz = 0.75f + 0.4f * off;
        for (int i = 0; i < 6; i++) {                                                   // the brace that held it flies apart
            float a = i * TAU / 6, d = 0.6f + 1.9f * ease(t / 9);
            bit(m, PLATE, 1.8f, oy + sin(a) * d, oz + cos(a) * d, 0.8f * (1 - smooth((t - 5) / 5)), a + t * 0.5f, t * 0.6f, a);
        }
        clang(m, 1.8f, oy, oz, 1.8f, (t + 0.5f) / 7, 5);
        smoke(m, 2.2f, -0.2f, 0.9f, 2.4f, clamp(t / 11), 9, 2, t);
        for (int i = 1; i <= 4; i++) {                                                  // the air it breaks, ring after ring
            float x = i * 5.5f - 2.5f, age = (s - x) / 10, ry = 0.3f + 0.25f * (1 - x / len), rz = 0.75f + 0.4f * (1 - x / len);
            if (age > 0 && age < 1 && x < len) { ripple(m, x, ry, rz, 1, 0, 0, 3.2f, age, 0xFFD8ECFF); hoop(m, x, ry, rz, 1, 0, 0, 1.0f + 1.6f * ease(age), 0.1f * (1 - age), 0.04f, i, 18, HOTD, HOT, 1); }
        }
        PaintFigure.rest(); PaintFigure.bend(0, 0, 0, spin); fig(m, CASING, at, oy, oz, k, PI / 2, 0, left, WHITE);
        if (t > 3) {                                                                    // the ring of forge fire it drags, and four clamps still spinning round it
            float r = 0.8f + s / 16;
            hoop(m, at - 8 * k, oy, oz, 1, 0, 0, r, 0.17f, 0.07f, -t * 0.3f, 22, HOTD, HOT, left);
            for (int i = 0; i < 4; i++) { float a = i * PI / 2 + t * 0.45f; bit(m, PLATE, at - 8 * k, oy + sin(a) * r, oz + cos(a) * r, (0.35f + s / 50) * left, a, t, a); }
        }
        float back = at - 15 * k;
        if (back > 0.7f) {
            float l = Math.min(back - 0.6f, 4.5f);
            for (int o = 0; o < 2; o++) {
                float r = (o == 0 ? 0.9f : 0.45f) * p;
                m.ring(0, 0.3f * r, alpha(o == 0 ? HOT : CORE, left)); m.ring(0.25f * l, r * (1 + 0.12f * sin(t * 2.1f)), alpha(o == 0 ? 0xFFE85010 : HOT, 0.9f * left)); m.ring(l * (o == 0 ? 1 : 0.6f), 0.05f, alpha(HOTD, 0));
                m.turned(FLAME, false, back, oy, oz, -1, 0, 0, 12, 3, 0.8f, -t * 0.2f + o * 0.4f, 0, 0.3f, EVEN);
            }
            m.light(back, oy, oz, 1.4f * p, HOT, left);
        }
        for (int o = -1; o < 2; o += 2) {                                               // two rails of forge fire left beside the path
            for (int i = 0; i <= 12; i++) { float f = i / 12f, x = Math.max(0.9f, back - 11 * f), z = oz * 0.4f + o * (0.4f + 1.3f * f) + 0.12f * sin(i * 2.7f + t * 2); m.point(x, oy - 0.2f + 0.1f * sin(i * 3.9f - t * 3), z, 0.26f * sin(PI * clamp(f * 0.72f + 0.1f)) + 0.03f, alpha(blend(CORE, HOTD, f * 1.3f), (1 - 0.35f * f) * left)); }
            m.ribbon(FLAME, false, 1.2f, -t * 0.25f);
        }
        for (int i = 0, n = m.some(14, 7); i < n; i++) {
            float x = back - 0.95f * i - 0.8f, a = i * 2.39996f, age = clamp((back - x) / 14);
            if (x > 1.5f) FlowSoft.puff(m, x, oy + sin(a) * 0.9f * (1 + age) + 0.8f * age, cos(a) * (1.2f + 1.6f * age), 0.55f + 0.8f * age, SMOKE0, SMOKE1, 0.7f * (1 - age), i, t);
        }
    }

    /** Iron Shrapnel: a great iron fist is made before the page, cracks white-hot and flies to pieces; the pieces tear out in a wide fan. */
    private void shrapnel(MagicMesh m, float t, float dur, float len) {
        float broke = 2.6f, h = clamp((t - broke) / (dur - broke));
        if (t < broke) {
            float g = ease(t / 1.6f), shake = 0.06f * sin(t * 17) * (t / broke);
            still(m, FIST, 2.3f, -0.15f + shake, 0.8f, 0.095f * g, PI / 2 + 1.25f, -0.25f, 1);
            for (int i = 0; i < 9; i++) { float a = i * 2.39996f, q = 1.0f * smooth((t - 1) / 1.6f); m.streak(STREAK, false, 2.3f, -0.15f, 0.8f, -0.2f, sin(a) * q, cos(a) * q, 0.07f, CORE, 0x00FF8420); }
            m.light(2.3f, -0.15f, 0.8f, 1.2f * smooth(t / broke), HOT, 1);
            return;
        }
        clang(m, 2.3f, 0, 0.4f, 1.9f, (t - broke) / 6, 9);
        for (int i = 0, n = m.some(46, 18); i < n; i++) {                               // the cone the server hurts: half angle near 55 degrees, 7 blocks
            float u = rnd(i, 11), a = i * 2.39996f, spread = (float) Math.sqrt(u) * 1.1f, go = ease(h * (1.25f + 0.5f * rnd(i, 12))), d = len * (0.72f + 0.32f * rnd(i, 13)) * go;
            float cx = cos(spread), cy = sin(spread) * sin(a) * 0.55f, cz = sin(spread) * cos(a), x = 2.2f + Math.max(0, d - 1.2f) * cx, y = d * cy - 0.9f * h * h, z = 0.25f + d * cz, fade = 1 - smooth((h - 0.72f) / 0.28f);
            bit(m, i % 4, x, y, z, (0.5f + 0.6f * rnd(i, 14)) * fade, i + t * 1.1f, i * 3 + t * 0.7f, t);
            float tl = Math.min(d, 2.4f * (1 - go) + 0.35f);
            m.streak(STREAK, false, x - cx * tl, y - cy * tl, z - cz * tl, cx * tl, cy * tl, cz * tl, 0.09f, 0x00C83C0A, alpha(i % 3 == 0 ? SHINE : HOT, 0.9f * fade));
        }
    }

    /** Iron Sword Rain, one blade falling: black iron, its edge lit, the air torn above it. */
    private void blade(MagicMesh m, float t, float dur, float len) {
        float fall = clamp(t / 5), k = 0.135f * (0.45f + 0.55f * ease(t / 3)), tip = mix(34 * k, len, fall * (0.35f + 0.65f * fall)), x = tip - 27 * k;
        PaintFigure.rest(); PaintFigure.bend(0, 0, 0, 0.4f + t * 0.05f); fig(m, SWORD, x, 0, 0, k, PI / 2, 0, 1 - smooth((t - 5) / 1), WHITE);
        for (int i = 0; i < 5; i++) { float a = i * TAU / 5, q = 0.9f + 0.3f * (i % 2); m.streak(STREAK, false, x - 4.0f, sin(a) * q, cos(a) * q, 4.2f, 0, 0, 0.13f, 0x00D0E4FF, alpha(SHINE, 0.85f * (1 - smooth((t - 4) / 2)))); }
        hoop(m, Math.max(0.5f, x - 1.5f), 0, 0, 1, 0, 0, 1.0f + 0.3f * fall, 0.12f, 0.06f, t * 0.4f, 18, HOTD, HOT, 1 - smooth((t - 4) / 2));
        m.streak(RIBBON, false, x - 3.2f, 0, 0, 2.4f, 0, 0, 0.45f, 0x00C83C0A, alpha(HOT, 0.6f * (1 - fall)));
        m.light(tip, 0, 0, 0.7f, HOT, 1);
    }

    /** Iron Shackles, thrown: four open cuffs spread wide on their chains and close in on the one aimed at. */
    private void cuffs(MagicMesh m, float t, float dur, float len) {
        float h = clamp(t / dur), go = ease(h * 1.1f), left = 1 - smooth((t - dur + 1) / 1);
        for (int i = 0; i < 4; i++) {
            float side = i % 2 == 0 ? 1 : -1, high = i < 2 ? 0.7f : -0.5f, spread = sin(PI * clamp(go)) * 1.7f + 0.45f * (1 - go), x = Math.max(2.0f, len * go), y = high * (0.35f + 0.65f * sin(PI * clamp(go * 0.9f + 0.05f))), z = side * (0.25f + spread);
            float open = 0.75f * (1 - smooth((h - 0.8f) / 0.2f));
            PaintFigure.rest(); PaintFigure.bend(0, 0, open, 0); PaintFigure.bend(1, 0, -open, 0); PaintFigure.bend(0, 0, open, 0);
            fig(m, CUFF, x, y, z, 0.072f, side * (0.7f - 0.7f * h) + t * 0.1f, PI / 2 - 0.6f, left, WHITE);
            tie(m, 0.6f, -0.3f, side * 0.35f, x - 0.5f, y, z, 0.35f * (1 - go), 1.25f, 10, left);
        }
        clang(m, 1.7f, -0.3f, 0, 1.1f, t / 5, 12);
    }

    /** Iron Charge: the caster is a spiked ball of iron that ploughs through; it splits open where he stops. */
    private void charge(MagicMesh m, float t, float dur, float len) {
        float arrive = 0.62f * dur, go = clamp(t / arrive), reach = Math.max(1.5f, len - 2.6f), x = reach * go * (0.6f + 0.4f * go), h = clamp((t - arrive) / (dur - arrive)), k = 0.08f, roll = x / 0.95f;
        if (h < 0.35f) {
            PaintFigure.rest(); PaintFigure.bend(0, roll, 0, 0); fig(m, BALL, x, 0.4f, 0, k * (0.7f + 0.3f * ease(t / 2)), PI / 2, 0, 1 - h * 2.8f, WHITE);
            m.light(x + 1.2f, -0.5f, 0, 1.6f, HOT, 1 - h * 3);
            ripple(m, x + 1.6f, 0.2f, 0, 1, 0, 0, 2.8f, frac(t * 0.3f), 0xFFD8ECFF);
        } else {                                                                        // the halves are thrown to the sides, never back at the eye
            float e = (h - 0.35f) / 0.65f;
            for (int i = 0; i < 12; i++) { float side = i % 2 == 0 ? 1 : -1, q = 1.0f + 2.2f * ease(e) * (0.6f + 0.6f * rnd(i, 3)); bit(m, i % 3 == 0 ? i % 4 : PLATE, x + 0.2f + 1.2f * e * rnd(i, 4), (rnd(i, 5) - 0.35f) * 2.2f * ease(e) - 1.4f * e * e, side * q, 0.6f * (1 - e * e), i + e * 7, i * 2 + e * 5, e * 3); }
            clang(m, x + 0.5f, 0, 0, 1.8f, e, 4);
        }
        for (int i = 0, n = m.some(22, 10); i < n; i++) {                               // the furrow it ploughs
            float px = len * (i + 0.5f) / n, age = clamp((x - px) / 5);
            if (px > x - 0.6f) continue;
            float side = i % 2 == 0 ? 1 : -1, up = sin(PI * clamp(age * 1.2f)) * (0.5f + rnd(i, 7));
            rock(m, px, -0.95f + up, side * (0.9f + 1.3f * age * (0.5f + rnd(i, 8))), 0.42f * (1 - smooth((h - 0.6f) / 0.4f)), i + age * 4, EARTH0, EARTH1);
        }
        float tail = x - 1.0f;
        for (int i = 0; i < 6; i++) { float side = i < 3 ? 1 : -1, y = (i % 3) * 0.55f - 0.5f, l = Math.min(3.6f, Math.max(0.1f, tail)); m.streak(STREAK, false, tail - l, y, side * (0.6f + 0.1f * (i % 3)), l, 0, 0, 0.08f, 0x00D0E4FF, alpha(SHINE, 0.8f * (1 - h))); }
        for (int o = -1; o < 2; o += 2) { for (int i = 0; i <= 8; i++) { float f = i / 8f, px = Math.max(0, x - 6 * f); m.point(px, -0.96f, o * 0.45f, 0.16f * (1 - f) + 0.02f, alpha(blend(CORE, HOTD, f * 1.8f), (1 - f) * (1 - h))); } m.ribbon(RIBBON, false, 1, 0.5f); }
        smoke(m, x - 1.6f, -0.8f, 0, 1.6f, clamp(t / dur), 8, 6, t);
        clang(m, 0.2f, -0.7f, 0, 1.4f, t / 6, 8); shock(m, 0.2f, -1.0f, 0, 2.0f, t / 9);
    }

    /** Colossus Anvil, falling: as big as a house, foot down, its foot glowing from the fall. In this frame +x is down. */
    private void falling(MagicMesh m, float t, float dur, float len, float p) {
        float f = clamp(t / dur), full = 0.052f * p * (0.7f + 0.3f * ease(t / 3)), foot = mix(40 * full + 1.2f, len, 0.12f * f + 0.88f * f * f);
        float near = smooth((len(m.eye(0) - foot + 20 * full, m.eye(1), m.eye(2)) - 5) / 9), k = full * (0.4f + 0.6f * near);
        PaintFigure.rest(); PaintFigure.bend(0, PI / 2, 0, 0); fig(m, ANVIL, foot, 0, 0, k, -PI / 2, 0, 1 - smooth((t - dur + 0.5f) / 0.5f), WHITE);
        float top = foot - 40 * k;
        for (int i = 0, n = m.some(14, 7); i < n; i++) {                                // the air screams past it
            float a = i * TAU / n, q = 11 * k * (1.3f + 0.7f * rnd(i, 2)), l = 3 + 4 * rnd(i, 3), from = top - l + 2.5f * frac(t * 0.21f + rnd(i, 4));
            m.streak(STREAK, false, from, sin(a) * q, cos(a) * q * 1.4f, l, 0, 0, 0.09f, 0x00D0E4FF, alpha(SHINE, 0.75f * smooth(f * 4)));
        }
        for (int i = 0; i < 8; i++) { float a = i * TAU / 8 + t * 0.15f, q = 17 * k; m.streak(LICK, false, foot + 0.3f, sin(a) * q * 0.7f, cos(a) * q, -(2 + 1.5f * rnd(i, 5)) * f, sin(a) * 0.4f, cos(a) * 0.4f, 0.55f * f, alpha(HOT, f), 0x00C2300A); }
        m.light(foot, 0, 0, 4.2f * f, HOT, f);
    }

    /** Iron Filings: a thick swirling gust of iron needles and black dust that fills the cone in front. */
    private void filings(MagicMesh m, float t, float dur, float len) {
        float e = clamp(t / dur), fade = 1 - smooth((e - 0.65f) / 0.35f);
        for (int i = 0, n = m.some(14, 7); i < n; i++) {                                // the dust cloud
            float u = rnd(i, 1), go = ease(e * (1.5f + 0.8f * u) - 0.02f * i % 0.2f), d = 0.9f + (len - 0.9f) * go * (0.3f + 0.7f * rnd(i, 2)), a = i * 2.39996f + e * 3, q = 0.6f + d * 0.5f * (0.45f + 0.55f * (float) Math.sqrt(rnd(i, 3)));
            FlowSoft.puff(m, d, sin(a) * q * 0.55f, cos(a) * q + 0.15f, 0.3f + d * 0.17f, SMOKE0, 0xFF7A8294, 0.72f * fade * smooth((d - 0.8f) / 2), i, t);
        }
        for (int i = 0, n = m.some(120, 40); i < n; i++) {
            float born = 3.5f * rnd(i, 21), age = (t - born) / (dur - born), go = ease(age * 1.9f);
            if (age <= 0 || age >= 1) continue;
            float d = 0.7f + (len - 0.4f) * go * (0.6f + 0.4f * rnd(i, 22)), a = i * 2.39996f + go * 2.6f + t * 0.12f, q = (0.45f + d * 0.62f * (float) Math.sqrt(rnd(i, 23))), x = d, y = sin(a) * q * 0.6f - 0.3f * age * age, z = cos(a) * q + 0.1f;
            bit(m, FILING, x, y, z, (0.48f + 0.3f * rnd(i, 24)) * (1 - smooth((age - 0.7f) / 0.3f)), sin(a) * 0.4f, PI / 2 + cos(a) * 0.4f, 0);
            if (i % 3 == 0) m.streak(STREAK, false, x - 0.75f * (1 - age), y, z, 0.75f * (1 - age), 0, 0, 0.028f, 0x00A8BCD8, alpha(i % 9 == 0 ? CORE : SHINE, 0.9f * (1 - age)));
        }
        for (int i = 0, n = m.some(30, 14); i < n; i++) {                               // lines of filings that stand along the field, as round a magnet
            float f = frac(rnd(i, 31) + t * 0.09f), d = 0.8f + (len - 0.8f) * f * ease(e * 2.2f), a = i * 2.39996f + f * 3 - t * 0.2f, r = 0.45f + d * 0.5f, d2 = d + 0.45f, a2 = a + 0.28f;
            m.streak(STREAK, false, d, sin(a) * r * 0.6f, cos(a) * r + 0.1f, d2 - d, (sin(a2) - sin(a)) * r * 0.6f, (cos(a2) - cos(a)) * r, 0.075f, alpha(0xFF141A26, fade * sin(PI * f)), alpha(i % 4 == 0 ? SHINE : 0xFF556074, fade * sin(PI * f)));
        }
    }

    // ------------------------------------------------------------------ on the ground
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        switch (spell) {
            case 3 -> armoury(m, t, dur, r);
            case 4 -> pinned(m, t, dur, r);
            case 7 -> rampart(m, t, dur, r);
            case 8 -> bell(m, t, dur, r);
            case 9 -> rustGround(m, t, dur, r);
            case 10 -> warGod(m, t, dur, r);
            case 11 -> target(m, t, dur, r);
            case 13 -> lodestone(m, t, dur, r);
            case 14 -> curtain(m, t, dur, r);
            default -> { return false; }
        }
        return true;
    }

    /** Iron Sword Rain, the field: eight blades hang point down nine blocks up and leave one by one; their marks glow on the ground. */
    private void armoury(MagicMesh m, float t, float dur, float r) {
        float end = 1 - smooth((t - dur + 6) / 6);
        for (int i = 0, n = m.some(24, 12); i < n; i++) { float a = i * TAU / n + t * 0.015f, q = r * ease(t / 6), b = a + 0.17f; m.streak(RIBBON, false, cos(a) * q, 0.05f, sin(a) * q, (cos(b) - cos(a)) * q, 0, (sin(b) - sin(a)) * q, 0.09f, alpha(i % 2 == 0 ? DARK : HOTD, end), alpha(i % 2 == 0 ? IRON : HOT, end)); }
        for (int i = 0, n = m.some(8, 5); i < n; i++) { float a = i * TAU / n + t * 0.02f; stake(m, cos(a) * r, -0.15f, sin(a) * r, PI / 2 - a, 0.35f, 1.2f * ease((t - i % 4) / 5) * end, 1); }
        for (int i = 0; i < 8; i++) {
            float a = i * 2.39996f, q = r * (float) Math.sqrt((i + 0.5f) / 8) * 0.9f, x = cos(a) * q, z = sin(a) * q, leaves = 2 + i * 3, in = ease((t - 0.3f * i) / 4);
            if (t < leaves) {
                float y = 8.9f + 0.18f * sin(t * 0.5f + i * 2) + 3 * (1 - in);
                PaintFigure.rest(); PaintFigure.bend(0, 0, 0, i * 0.8f + t * 0.06f); fig(m, SWORD, x, y, z, 0.075f * in, 0, PI / 2, 1, WHITE);
                m.light(x, y - 2.1f, z, 0.6f, HOT, in);
                hoop(m, x, y + 1.6f, z, 0, 1, 0, 0.55f * in, 0.06f, 0.04f, t * 0.1f, 14, HOTD, HOT, in);
            }
            float lit = smooth(t / 5) * (1 - smooth((t - leaves - 6) / 3));             // its shadow mark: a red cross-hair where it will come down
            for (int k = 0; k < 4; k++) { float b = k * PI / 2 + t * 0.08f; m.streak(RIBBON, false, x + cos(b) * 0.25f, 0.05f, z + sin(b) * 0.25f, cos(b) * 0.6f, 0, sin(b) * 0.6f, 0.07f, alpha(HOT, lit), alpha(HOTD, lit)); }
        }
    }

    /** Iron Shackles, closed: cuffs on wrists and ankles, chained to spikes driven into the ground, a ball of iron beside them. */
    private void pinned(MagicMesh m, float t, float dur, float r) {
        float q = Math.max(1, r / 1.6f), wide = Math.max(0.6f, r - 1), end = 1 - smooth((t - dur + 6) / 6), shut = smooth(t / 4), pull = 0.06f * sin(t * 1.9f) * (frac(t / 18f) < 0.25f ? 1 : 0);
        for (int i = 0; i < 4; i++) {
            float side = i % 2 == 0 ? 1 : -1, a = side * (i < 2 ? 1.05f : 2.15f), y = (i < 2 ? 1.12f : 0.24f) * q, cx = (i < 2 ? 0.05f : 0) * q, cz = side * wide * (i < 2 ? 0.75f : 0.4f) + side * pull;
            float open = 0.9f * (1 - shut);
            PaintFigure.rest(); PaintFigure.bend(0, 0, open, 0); PaintFigure.bend(1, 0, -open, 0);
            fig(m, CUFF, cx, y, cz, 0.052f * q, side > 0 ? 0 : PI, i < 2 ? 0.25f : 0, end, WHITE);
            float ex = sin(a) * r * 1.45f, ez = cos(a) * r * 1.45f;
            tie(m, cx, y, cz + side * 0.45f * q, ex, 0.3f * q, ez, (1 - shut) * 0.5f * q + pull, 1.2f * q, 8, end);
            stake(m, ex * 1.07f, 0.55f * q, ez * 1.07f, a + PI, PI - 0.45f, 1.7f * q * ease((t - 1) / 4), end);
            cracks(m, ex, 0, ez, 0.8f * q, 3, i * 3, shut, end);
            clang(m, cx, y, cz, 0.9f * q, (t - 3) / 6, i);
        }
        hoop(m, 0, 0.66f * q, 0, 0, 1, 0, (wide * 0.62f + 0.12f) * (2 - shut), 0.09f * q, 0.10f * q, 0, 20, DARK, BAND1, end);
        float drop = ease(t / 5);
        still(m, BALL, -r * 1.05f, 0.52f * q + 3 * (1 - drop * drop), 0.15f, 0.03f * q, 0.6f, 0.2f, end);
        tie(m, -r * 0.9f, 0.6f * q, 0.15f, -wide * 0.4f, 0.66f * q, 0, 0.15f, 1.1f * q, 6, end);
        shock(m, -r * 1.05f, 0, 0.15f, 1.6f * q, (t - 4) / 9);
    }

    /** Iron Wall: the rampart is riveted over as it stands, spikes along its crest, iron teeth burst out at its foot, a post at each end. +x is where the caster looks. */
    private void rampart(MagicMesh m, float t, float dur, float r) {
        float sink = 3.6f * smooth((t - dur + 12) / 12), h = t / 16;
        for (int c = 0; c < 4; c++) for (int row = 0; row < 3; row++) {
            float up = ease((t - 0.7f * c - 0.9f * row) / 4), z = -1.5f + c, y = 0.5f + row - 3.2f * (1 - up) - sink;
            if (y < -0.4f) continue;
            bit(m, PLATE, -0.56f, y, z, 0.93f, 0, PI / 2, 0); bit(m, PLATE, 0.56f, y, z, 0.93f, 0, PI / 2, 0);
        }
        for (int o = -1; o < 2; o += 2) {                                               // the posts at the ends, banded
            float up = ease((t - 1) / 5), y = -3.6f * (1 - up) - sink, z = o * 2.28f;
            box(m, 0, y + 1.65f, z, 0.34f, 0, 0, 0, 1.65f, 0, 0, 0, 0.26f, DARK, IRON, 1);
            for (int b = 0; b < 4; b++) box(m, 0, y + 0.2f + b * 1.02f, z, 0.42f, 0, 0, 0, 0.11f, 0, 0, 0, 0.33f, DARK, IRON, 1);
            for (int q = 0; q < 3; q++) { bit(m, PLATE, -0.40f, y + 0.72f + q * 1.02f, z, 0.62f, 0, PI / 2, 0); bit(m, PLATE, 0.40f, y + 0.72f + q * 1.02f, z, 0.62f, 0, PI / 2, 0); bit(m, PLATE, 0, y + 0.72f + q * 1.02f, z + o * 0.32f, 0.62f, 0, 0, 0); }
            stake(m, 0, y + 3.7f, z, 0, 0, 1.4f * up, 1);
        }
        for (int i = 0; i < 5; i++) stake(m, 0, 3.25f * ease((t - 3 - i % 2) / 4) - sink - 0.1f, -1.6f + 0.8f * i, i % 2 == 0 ? PI / 2 : -PI / 2, 0.12f, (i % 2 == 0 ? 1.15f : 0.85f) * ease((t - 3) / 4), 1);
        for (int i = 0; i < 9; i++) {                                                   // teeth at the foot, toward the foe
            float up = ease((t - 2 - 0.4f * i) / 4) * (1 - smooth(sink)), z = -2.2f + 0.55f * i;
            stake(m, 0.85f + 0.15f * (i % 2), -0.2f, z, PI / 2, 0.85f, (1.3f + 0.45f * rnd(i, 2)) * up, 1);
        }
        cracks(m, 0.4f, 0, 0, r * 1.5f, 12, 7, ease(t / 6), 1 - smooth((t - 40) / 20));
        for (int i = 0, n = m.some(14, 8); i < n; i++) {
            float e = clamp((t - 0.3f * i % 3) / 15), z = -2.4f + 4.8f * rnd(i, 3), side = i % 2 == 0 ? 1 : -1;
            if (e < 1) rock(m, side * (0.7f + 1.6f * ease(e) * rnd(i, 4)), 2.2f * e - 2.6f * e * e + 0.1f, z, 0.32f * (1 - e * e), i + e * 6, EARTH0, EARTH1);
        }
        clang(m, 0.7f, 1.0f, -1.2f, 1.6f, (t - 2) / 8, 2); clang(m, 0.7f, 2.0f, 1.3f, 1.6f, (t - 5) / 8, 6);
        for (int i = -1; i < 2; i++) smoke(m, 0.4f, 0, i * 1.6f, 1.5f, h, 5, i + 4, t);
        for (int i = -1; i < 2; i++) smoke(m, 0.3f, 0, i * 1.6f, 1.4f, (t - dur + 12) / 14, 5, i + 9, t);
    }

    /** Immovable Guardian Deity: a temple bell of black iron falls over the caster, the guardian king cast on its sides; the near wall is left open to look through. */
    private void bell(MagicMesh m, float t, float dur, float r) {
        float k = r / 58, fall = clamp(t / 6), end = smooth((t - dur + 10) / 10), y = 13 * (1 - fall * fall) + 0.25f * sin(PI * clamp((t - 6) / 4)) + 9 * end * end, left = 1 - smooth((end - 0.6f) / 0.4f);
        float ex = m.eye(0), ez = m.eye(2), far = len(ex, 0, ez);
        boolean inside = far < r * 1.45f;
        for (int i = 0; i < 12; i++) {
            float a = i * TAU / 12, sx = sin(a), cz = cos(a), near = (sx * ex + cz * ez) / Math.max(0.01f, far);
            boolean low = t > 7 && (inside || far < r * 2.4f && near > 0.30f), high = t > 7 && far < r * 1.75f && near > 0.20f;
            if (!low) still(m, BELL_LO, 0, y, 0, k, a, 0, left);
            if (!high) still(m, BELL_HI, 0, y, 0, k, a, 0, left);
        }
        for (int i = 0; i < 4; i++) {                                                   // the guardian: on the outside, and seen from within across the bell
            float a = i * PI / 2 + PI / 4, near = (sin(a) * ex + cos(a) * ez) / Math.max(0.01f, far), rr = 54.4f * k;
            PaintFigure.rest();
            if (near > 0.1f && !(far < r * 1.75f)) fig(m, GUARD, sin(a) * rr, y + 45.5f * k, cos(a) * rr, k * 0.98f, a, -0.03f, left, GILT);
            if (near < -0.45f && far < r * 2.4f) fig(m, GUARD, sin(a) * 46.5f * k, y + 43 * k, cos(a) * 46.5f * k, k * 0.95f, a + PI, -0.03f, left, GILT);
        }
        still(m, CROWN, 0, y + 97 * k, 0, k, 0, 0, left);
        hoop(m, 0, y + 0.12f, 0, 0, 1, 0, r * 1.09f, 0.11f, 0.12f, 0, 36, DARK, IRON, left);
        cracks(m, 0, 0, 0, r * 1.75f, 9, 3, smooth((t - 6) / 4), 1 - smooth((t - 50) / 30));
        shock(m, 0, 0, 0, r * 1.9f, (t - 6) / 12);
        slabs(m, 0, 0, 0, r * 1.55f, clamp((t - 6) / 34), 11, 4);
        smoke(m, 0, 0, 0, r * 1.45f, (t - 6) / 24, 9, 1, t);
        for (int i = 0, n = m.some(10, 6); i < n && t > 8; i++) { float f = frac(t * 0.014f * (0.7f + 0.6f * rnd(i, 1)) + rnd(i, 2)), a = i * 2.39996f, q = r * (1.08f + 0.12f * rnd(i, 3)); m.light(cos(a) * q, 3.2f * f, sin(a) * q, 0.14f * sin(PI * f), HOT, (1 - end) * 0.9f); }
    }
    /** Rust Field: a crust of rust creeps over the ground, what iron lies in it leans and flakes away. */
    private void rustGround(MagicMesh m, float t, float dur, float r) {
        float spread = ease(t / 18), end = 1 - smooth((t - dur + 16) / 16);
        for (int i = 0, n = m.some(46, 20); i < n; i++) {
            float a = i * 2.39996f, q = r * (float) Math.sqrt((i + 0.5f) / n) * 0.95f, g = smooth((spread * r - q) / 1.2f) * end;
            if (g > 0) bit(m, CRUST, cos(a) * q, 0.02f + 0.004f * (i % 5), sin(a) * q, (1.25f + 0.55f * rnd(i, 1)) * g, 0, i * 1.7f, 0);
        }
        hoop(m, 0, 0.05f, 0, 0, 1, 0, r * spread, 0.13f, 0.06f, 0, 34, RUSTD, RUST, end);
        for (int i = 0, n = m.some(20, 10); i < n; i++) {                               // jagged rust at the edge
            float a = i * TAU / n, h = (0.6f + 0.55f * rnd(i, 2)) * smooth((t - 10 - i % 4) / 8) * end;
            point3(m, cos(a) * r, 0, sin(a) * r, cos(a) * h * 0.3f, h * 1.15f, sin(a) * h * 0.3f, 0.1f * h, 0.08f * h, 0.35f, 0.5f, 4, a, RUSTD, RUST, 1);
        }
        for (int i = 0; i < 7; i++) {                                                   // old iron, sinking and leaning as it rots
            float a = i * TAU / 7 + 0.5f, q = r * (i % 2 == 0 ? 0.72f : 0.45f), x = cos(a) * q, z = sin(a) * q, rot = clamp((t - 20) / (dur - 20)), up = ease((t - 4 - i) / 8) * end;
            if (up < 0.05f) continue;
            if (i % 3 == 2) { PaintFigure.rest(); fig(m, ANVIL, x, -0.15f - 0.55f * rot - 1.5f * (1 - up), z, 0.036f, a * 2, 0.22f + 0.2f * rot, 1, RUSTY); }
            else { PaintFigure.rest(); PaintFigure.bend(0, 0, 0, (i % 2 == 0 ? 0.4f : -0.3f) * (1 + rot)); fig(m, SWORD, x, 1.6f - 0.6f * rot - 3.2f * (1 - up), z, 0.085f, a, PI / 2 + 0.3f - 0.4f * (i % 2) + 0.25f * rot, 1, RUSTY); }
        }
        tie(m, -r * 0.5f, 0.12f, -r * 0.3f, r * 0.15f, 0.12f, -r * 0.55f, -0.05f, 1.0f, 14, end);
        for (int i = 0, n = m.some(34, 12); i < n; i++) {                               // flakes that lift off and drift
            float f = frac(t * 0.022f * (0.7f + 0.6f * rnd(i, 3)) + rnd(i, 4)), a = i * 2.39996f + f, q = r * (float) Math.sqrt(rnd(i, 5));
            bit(m, FLAKE, cos(a) * q, 0.15f + 2.6f * f, sin(a) * q, 0.30f * sin(PI * f) * end * smooth(t / 10), f * 9 + i, f * 7, i);
        }
        for (int i = 0, n = m.some(10, 5); i < n; i++) { float a = i * 2.39996f + t * 0.01f, q = r * (0.3f + 0.65f * rnd(i, 7)); FlowSoft.puff(m, cos(a) * q, 0.25f, sin(a) * q, 0.9f, 0xFF4A2410, 0xFFB06C34, 0.33f * end * spread, i, t); }
    }

    /** Iron God of War: a war god of black iron ten blocks high rises astride the caster, lifts a foot and stamps each second, his great club held over the field. +x is where the caster looked. */
    private void warGod(MagicMesh m, float t, float dur, float r) {
        float k = 0.0135f * r, rise = ease(t / 9), end = smooth((t - dur + 14) / 14), y = -9.5f * (1 - rise) - 9 * end * end, beat = frac(t / 20f) * 20, step = (int) (t / 20) % 2;
        float lift = t > 8 && t < dur - 22 ? smooth((beat - 12) / 5) * (1 - smooth((beat - 18.4f) / 1.6f)) : 0;
        float club = t < 6 ? -1.25f * smooth(t / 5) : t < 10 ? -1.25f + 1.75f * smooth((t - 6) / 2.5f) : 0.5f * (1 - smooth((t - 12) / 12)) - 0.28f * lift;
        PaintFigure.rest();
        PaintFigure.bend(step < 0.5f ? 8 : 9, -0.55f * lift, 0, 0);
        PaintFigure.bend(1, 0.10f * smooth((club) / 0.5f) + 0.012f * sin(t * 0.14f), 0.07f * sin(t * 0.05f), 0); PaintFigure.bend(2, 0.08f, 0.18f * sin(t * 0.045f), 0);
        PaintFigure.bend(3, club * 0.75f, 0, -0.04f * sin(t * 0.14f)); PaintFigure.bend(4, club * 0.45f, 0, 0);
        PaintFigure.bend(5, 0.06f * sin(t * 0.14f) - 0.2f * lift, 0, 0.04f * sin(t * 0.14f)); PaintFigure.bend(6, -0.35f - 0.15f * sin(t * 0.14f), 0, 0);
        fig(m, GOD, 0, y, 0, k, PI / 2, 0, 1 - smooth((end - 0.7f) / 0.3f), WHITE);
        float hy = y + 98 * k, hx = 16 * k;
        m.light(hx, hy, 0, 1.3f + 0.25f * sin(t * 0.4f), HOT, rise * (1 - end));
        for (int o = -1; o < 2; o += 2) {
            float z = o * 30 * k;
            shock(m, 0.3f, 0, z, 3.6f, (t - 8) / 12);
            if (t < 30 || t > dur - 16) for (int i = 0; i < 6; i++) { float e = clamp(t > 30 ? (t - dur + 16) / 14 : (t - i) / 22), a = i * 2.39996f; if (e > 0 && e < 1) rock(m, cos(a) * 1.8f * ease(e), 3 * e - 3.2f * e * e + 0.1f, z + sin(a) * 1.8f * ease(e), 0.45f * (1 - e), i + e * 5, EARTH0, EARTH1); }
        }
        cracks(m, 0, 0, 0, r * 1.1f, 14, 5, ease((t - 7) / 6), 1 - smooth((t - 60) / 40));
        smoke(m, 0, 0, 0, r, t / 26, 14, 2, t); smoke(m, 0, 0, 0, r, (t - dur + 16) / 17, 14, 8, t);
        for (int i = 0, n = m.some(20, 8); i < n && t > 10; i++) { float f = frac(t * 0.012f * (0.7f + 0.6f * rnd(i, 1)) + rnd(i, 2)), a = i * 2.39996f, q = r * (0.45f + 0.5f * rnd(i, 3)); m.light(cos(a) * q, 5.0f * f, sin(a) * q, 0.13f * sin(PI * f), HOT, 1 - end); }
    }

    /** Colossus Anvil, the warning: its shadow grows on the ground inside a red-hot forge ring, two great hammers strike it into being overhead. */
    private void target(MagicMesh m, float t, float dur, float r) {
        float f = clamp(t / 20), end = 1 - smooth((t - 20) / 4);
        float half = r * (0.25f + 0.65f * f);
        for (int i = 0; i < 3; i++) m.sign(SOFT, false, 0, 0.03f + 0.005f * i, 0, 0, 1, 0, half * (1.15f - 0.3f * i), 0.4f * i, alpha(0xFF05060A, (0.35f + 0.45f * f) * end));
        hoop(m, 0, 0.06f, 0, 0, 1, 0, r, 0.14f, 0.05f, 0, 36, HOTD, HOT, end);
        hoop(m, 0, 0.07f, 0, 0, 1, 0, r * (1.45f - 0.6f * f), 0.07f, 0.04f, t * 0.1f, 30, DARK, BAND1, end);
        for (int i = 0; i < 8; i++) {                                                   // chevrons that close in
            float a = i * PI / 4 + t * 0.03f, q = r * (1.2f - 0.45f * frac(t * 0.11f)), c = cos(a), s = sin(a);
            for (int o = -1; o < 2; o += 2) m.streak(RIBBON, false, c * (q + 0.55f) - s * o * 0.6f, 0.08f, s * (q + 0.55f) + c * o * 0.6f, -c * 0.55f + s * o * 0.6f, 0, -s * 0.55f - c * o * 0.6f, 0.12f, alpha(HOTD, end), alpha(HOT, end));
        }
        for (int i = 0, n = m.some(16, 8); i < n; i++) { float e = frac(t * 0.09f + rnd(i, 1)), a = i * 2.39996f, q = r * rnd(i, 2); m.streak(SPARK, false, cos(a) * q, 2.5f * e, sin(a) * q, 0, 0.5f, 0, 0.07f, alpha(HOT, 0.0f), alpha(CORE, (1 - e) * end * f)); }
        if (t < 9) for (int o = -1; o < 2; o += 2) {                                    // the smith's two blows
            float hit = o < 0 ? 2.5f : 5, swing = 1 - smooth((t - hit + 2.5f) / 2.5f), back = smooth((t - hit - 1) / 3), a = o * (0.15f + 1.2f * Math.max(swing, back));
            float px = 0, py = 17.5f, pz = o * 6.0f;
            PaintFigure.rest(); PaintFigure.bend(0, a, 0, 0);
            fig(m, HAMMER, px, py - 2.5f * (1 - cos(a)), pz - o * 1.0f * (1 - Math.abs(a)), 0.17f, 0, 0, 1 - back, WHITE);
            clang(m, 0, 16.5f, o * 4.0f, 3.5f, (t - hit) / 5, o + 3);
        }
        cracks(m, 0, 0, 0, r * 0.9f, 9, 11, smooth((t - 12) / 8) * 0.5f, end);
    }

    /** Magnetic Pull: the grimoire is a lodestone that hangs in the air; its field stands round it in two colours and every scrap of iron runs to it. */
    private void lodestone(MagicMesh m, float t, float dur, float r) {
        float g = ease(t / 4), end = 1 - smooth((t - dur + 5) / 5), y = 1.5f + 0.1f * sin(t * 0.4f), size = 0.105f * g * end;
        still(m, STONE, 0, y, 0, size, t * 0.12f, 0, end);
        m.light(0, y, 0, 1.6f, HOT, 0.7f * end * (0.7f + 0.3f * sin(t * 1.3f)));
        for (int i = 0, n = m.some(10, 6); i < n; i++) {                                // field lines from pole to pole
            float a = i * TAU / n + t * 0.03f, wide = r * (i % 2 == 0 ? 0.92f : 0.6f) * ease((t - 1) / 7), c = cos(a), s = sin(a);
            for (int o = 0; o < 2; o++) {
                for (int q = 0; q <= 14; q++) { float f = q / 14f, b = PI * f, d = sin(b) * wide, h = cos(b) * (y - 0.1f) * (0.9f + 0.1f * (i % 2)); m.point(c * d, y + h * (o == 0 ? 1 : 1), s * d, (o == 0 ? 0.125f : 0.045f) * (0.4f + 0.6f * sin(b)), alpha(o == 0 ? (f < 0.5f ? 0xFFE0401C : 0xFF3868D8) : SHINE, end * (o == 0 ? 0.9f : 0.3f + 0.7f * smooth(1 - 6 * Math.abs(f - 1 + frac(t * 0.11f + i * 0.13f)))))); }
                m.ribbon(RIBBON, false, 2, t * 0.12f);
            }
        }
        for (int i = 0, n = m.some(34, 14); i < n; i++) {                               // the scraps: nails first, point to the stone
            float f = frac(t * 0.07f * (0.8f + 0.4f * rnd(i, 1)) + rnd(i, 2)), a = i * 2.39996f + f * 0.9f, q = r * (1.05f - f * f * 0.9f), x = cos(a) * q, z = sin(a) * q, h = 0.15f + (y - 0.15f) * f * f * f + 0.3f * sin(PI * f);
            float yaw = (float) Math.atan2(-x, -z), show = smooth(f * 6) * end * smooth((t - 1) / 4);
            if (i % 3 == 0) bit(m, i % 2 == 0 ? PLATE : i % 4, x, h, z, 0.65f * show, f * 8 + i, f * 6, i);
            else { bit(m, NAIL, x, h, z, 0.9f * show, 0, yaw, 0); m.streak(STREAK, false, x * 1.22f, h - 0.05f, z * 1.22f, -x * 0.2f, 0.05f, -z * 0.2f, 0.035f, 0x00D0E4FF, alpha(SHINE, 0.7f * show)); }
        }
        for (int i = 0, n = m.some(26, 12); i < n; i++) {                               // filings on the ground, drawn into arcs
            float a = i * TAU / n + 0.1f;
            for (int q = 0; q <= 5; q++) { float f = q / 5f, d = r * (1 - f * 0.8f), b = a + 0.55f * sin(f * PI) * (i % 2 == 0 ? 1 : -1); m.point(cos(b) * d, 0.04f, sin(b) * d, 0.06f * sin(PI * f) + 0.012f, alpha(0xFF161C28, end * smooth(t / 5))); }
            m.ribbon(RIBBON, false, 1, t * 0.1f);
        }
        for (int i = 0; i < 2; i++) { float f = frac(t * 0.08f + i * 0.5f); hoop(m, 0, 0.08f, 0, 0, 1, 0, r * (1.05f - f), 0.07f * sin(PI * f), 0.03f, 0, 32, HOTD, HOT, end * sin(PI * f)); }
        clang(m, 0, y, 0, 1.6f, t / 7, 7);
    }

    /** Iron Curtain: a ring of iron rail over the caster's head and curtains of lamellae and chain that rattle down from it; the side toward the eye stays drawn up. */
    private void curtain(MagicMesh m, float t, float dur, float r) {
        float end = smooth((t - dur + 9) / 9), ex = m.eye(0), ez = m.eye(2), far = len(ex, 0, ez), top = 2.85f;
        boolean inside = far < r * 1.1f;
        float left = 1 - smooth((end - 0.7f) / 0.3f);
        hoop(m, 0, top, 0, 0, 1, 0, r * (0.4f + 0.6f * ease(t / 3)), 0.11f, 0.11f, 0, 32, DARK, BAND1, left);
        int n = 16;
        for (int i = 0; i < n; i++) {
            float a = i * TAU / n + 0.19f, c = cos(a), s = sin(a), near = (c * ex + s * ez) / Math.max(0.01f, far), drop = ease((t - 0.5f * (i * 5 % n)) / 5) * (1 - end);
            if (i % 2 == 0) stake(m, c * r, top + 0.05f, s * r, PI / 2 - a, 0.5f, 0.8f * ease(t / 4) * left, 1);
            else bit(m, PLATE, c * r * 1.07f, top, s * r * 1.07f, 0.34f * ease(t / 4) * left, 0, PI / 2 - a, PI / 4);
            float most = inside ? 0.45f : near > 0.55f ? 0.45f : near > 0.2f ? 1.0f : 2.75f, long_ = Math.min(most, 2.75f) * drop, sway = 0.05f * sin(t * 0.35f + i) * drop;
            float low = most < 2 ? 0.05f : top - long_;                                  // a near one is only its hem, lying by the feet
            float hw = 0.135f * r / 1.8f;
            if (most >= 2) {
                for (int q = 0; q < 5; q++) {
                    float hi = top - q * 0.55f, lo = Math.max(top - long_, hi - 0.63f); if (lo >= hi) break;
                    float d = r + sway * q * 0.5f + (q % 2) * 0.035f, cy = (hi + lo) / 2;
                    box(m, c * d, cy, s * d, c * 0.035f, 0, s * 0.035f, 0, (hi - lo) / 2, 0, -s * hw, 0, c * hw, DARK, IRON, left);
                    box(m, c * d, lo + 0.04f, s * d, c * 0.055f, 0, s * 0.055f, 0, 0.04f, 0, -s * hw, 0, c * hw, BAND0, BAND1, left);
                }
                box(m, c * (r + sway * 3), low - 0.06f, s * (r + sway * 3), c * 0.07f, 0, s * 0.07f, 0, 0.08f, 0, -s * hw * 0.8f, 0, c * hw * 0.8f, HOTD, HOT, left * drop);
            } else if (drop > 0.2f) {
                box(m, c * r, 0.05f + 2 * (1 - drop), s * r, c * 0.09f, 0, s * 0.09f, 0, 0.12f, 0, -s * hw, 0, c * hw, DARK, IRON, left);
                box(m, c * r, 0.19f + 2 * (1 - drop), s * r, c * 0.10f, 0, s * 0.10f, 0, 0.025f, 0, -s * hw, 0, c * hw, HOTD, HOT, left);
            }
            if (i % 4 == 0 && most >= 2) tie(m, c * r * 1.06f, top, s * r * 1.06f, c * r * 1.16f + sway, Math.max(0.15f, top - long_ * 0.9f), s * r * 1.16f, 0.02f, 1.1f, 7, left);
            if (i % 3 == 0) clang(m, c * r, 0.1f, s * r, 0.8f, (t - 4 - 0.5f * (i * 5 % n)) / 6, i);
        }
        shock(m, 0, 0, 0, r * 1.7f, (t - 5) / 10);
    }

    // ------------------------------------------------------------------ blows
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        switch (spell) {
            case 0 -> spikeHit(m, t, dur, p);
            case 1 -> blast(m, t, dur, p);
            case 3 -> planted(m, t, dur, p);
            case 6 -> fists(m, t, dur, p);
            case 8 -> toll(m, t, dur, p);
            case 9 -> corrode(m, t, dur, p);
            case 10 -> stamp(m, t, dur, p);
            case 11 -> crash(m, t, dur, p);
            default -> { return false; }
        }
        return true;
    }

    /** Iron Strike lands: the spike splinters and a crown of spikes bursts up round the place. */
    private void spikeHit(MagicMesh m, float t, float dur, float p) {
        float h = t / dur, end = 1 - smooth((h - 0.72f) / 0.28f), up = ease(t / 3);
        clang(m, 0, 0, 0, 2.0f * p, t / 8, 1);
        for (int i = 0, n = m.some(9, 6); i < n; i++) { float a = i * TAU / n, c = sin(a), s = cos(a), q = 1.15f * p; stake(m, c * q, -1.25f - 1.4f * (1 - up) - (1 - end), s * q, a, 0.5f + 0.2f * (i % 2), (i % 2 == 0 ? 2.8f : 1.9f) * p * up, end); }
        stake(m, 0, -1.3f + 0.4f * up - (1 - end), 0, 0, 0.08f, 3.5f * p * up, end);
        shock(m, 0, -0.98f, 0, 2.4f * p, t / 11);
        cracks(m, 0, -1, 0, 1.9f * p, 9, 2, ease(t / 4), end);
        scrap(m, 0, 0.1f, 0, 2.6f * p, 0.34f * p, h, 18, 3, -1);
    }

    /** Iron Bullet bursts: the casing is torn into its plates, forge fire boils up in it and a ring of shock runs to the edge of the blow. */
    private void blast(MagicMesh m, float t, float dur, float p) {
        float h = clamp(t / dur), R = 2.5f * p;
        m.light(0, 0, 0, R * 1.3f, HOT, 1 - clamp(h * 4));
        for (int i = 0, n = m.some(26, 14); i < n; i++) {                               // forge fire: torn tongues every way
            float a = way(i, n, 0), b = way(i, n, 1) * 0.75f + 0.25f, c = way(i, n, 2), go = ease(h * 3.2f), l = R * (0.45f + 0.65f * rnd(i, 1)) * go, q = 1 - smooth((h - 0.3f) / 0.35f), in = R * 0.5f * smooth((h - 0.15f) / 0.4f);
            if (q > 0) m.streak(LICK, false, a * in, b * in + 0.5f * h, c * in, a * l, b * l + 0.6f * h, c * l, R * 0.17f * q, alpha(i % 4 == 0 ? CORE : HOT, q), alpha(HOTD, q * 0.6f));
        }
        for (int i = 0, n = m.some(14, 8); i < n; i++) {                                // and the black smoke it rolls into, climbing over the head
            float a = i * 2.39996f, u = (i + 0.5f) / n, q = R * 0.5f * ease(h * 2) * (1 - 0.5f * u);
            FlowSoft.puff(m, cos(a) * q, -0.3f + R * 1.15f * u * ease(h * 2.2f), sin(a) * q, R * 0.24f * ease(h * 4), SMOKE0, blend(0xFFFF8A30, SMOKE1, h * 3), 0.9f * (1 - smooth((h - 0.55f) / 0.45f)), i, t);
        }
        for (int i = 0, n = m.some(10, 6); i < n; i++) {                                // the plates of the casing
            float a = i * TAU / n, d = R * 1.25f * ease(h * 1.6f), y = R * (1.7f * h - 2.2f * h * h) + (i % 2) * 0.4f * ease(h * 3);
            bit(m, PLATE, cos(a) * d, Math.max(-0.9f, y), sin(a) * d, 0.65f * p * (1 - smooth((h - 0.75f) / 0.25f)), h * 9 + i, a, h * 6);
        }
        for (int i = 0, n = m.some(16, 8); i < n; i++) { float a = way(i, n, 0), b = Math.abs(way(i, n, 1)), c = way(i, n, 2), d = R * 1.35f * ease(h * 3), l = R * 0.5f * (1 - clamp(h * 2)); m.streak(STREAK, false, a * d, b * d * 0.8f, c * d, a * l, b * l * 0.8f, c * l, 0.11f * p * (1 - clamp(h * 2)), alpha(HOTD, 1 - h), alpha(CORE, 1 - h)); }
        shock(m, 0, -0.98f, 0, R * 1.2f, t / 12);
        cracks(m, 0, -1, 0, R, 11, 4, ease(t / 4), 1 - smooth((h - 0.7f) / 0.3f));
        scrap(m, 0, 0, 0, R * 1.1f, 0.4f * p, h, 18, 8, -1);
        smoke(m, 0, -0.3f, 0, R, (t - 4) / (dur - 4), 12, 5, t);
    }

    /** A sword of the rain stands where it struck, quivering, then falls to scraps. */
    private void planted(MagicMesh m, float t, float dur, float p) {
        float h = t / dur, broke = smooth((h - 0.72f) / 0.28f), quiver = 0.16f * sin(t * 2.6f) * (float) Math.exp(-t / 6);
        if (broke < 0.6f) { PaintFigure.rest(); PaintFigure.bend(0, 0, 0, 0.4f); fig(m, SWORD, quiver, -1.5f + 27 * 0.13f - 2.4f * broke, 0, 0.13f, 0.3f, PI / 2 + quiver * 0.5f, 1 - broke, WHITE); }
        for (int i = 0; i < 3; i++) { float e = clamp((t - i * 2) / 10); if (e > 0 && e < 1) hoop(m, 0, -0.95f, 0, 0, 1, 0, 0.4f + 1.4f * ease(e), 0.13f * (1 - e), 0.08f, i, 24, HOTD, HOT, 1 - e); }
        float pillar = 1 - smooth((t - 2) / 10);                                        // a column of struck light up the blade
        if (pillar > 0) for (int i = 0; i < 6; i++) { float a = i * TAU / 6; m.streak(SPARK, false, cos(a) * 0.5f, -1, sin(a) * 0.5f, cos(a) * 0.3f, 5.5f * ease(t / 3), sin(a) * 0.3f, 0.2f * pillar, alpha(HOTD, pillar), alpha(CORE, pillar)); }
        clang(m, 0, -0.7f, 0, 1.8f * p * 2, t / 7, 3);
        for (int i = 0; i < 5; i++) { float a = i * TAU / 5 + 0.3f; bit(m, i % 2 == 0 ? 1 : 3, sin(a) * 1.5f, -1.05f + 0.35f * ease(t / 3) - broke, cos(a) * 1.5f, (i % 2 == 0 ? 1.3f : 1.0f) * ease(t / 2) * (1 - broke), 0.15f, a, -0.5f + 0.2f * (i % 2)); }
        shock(m, 0, -0.98f, 0, 1.9f, t / 9);
        cracks(m, 0, -1, 0, 1.6f, 7, 6, ease(t / 3), 1 - broke);
        for (int i = 0; i < 7; i++) { float a = i * TAU / 7, e = clamp(t / 12); if (e < 1) rock(m, cos(a) * 1.5f * ease(e), -0.9f + 1.6f * e - 1.6f * e * e, sin(a) * 1.5f * ease(e), 0.26f * (1 - e), i + e * 5, EARTH0, EARTH1); }
        if (broke > 0) scrap(m, 0, 0, 0, 1.2f, 0.28f, clamp((h - 0.72f) / 0.28f), 8, 5, -1);
    }

    /** Iron Fist: the smith's hammer rings iron on to each knuckle; two red-knuckled gauntlets as big as a chest circle the body for as long as it lasts. */
    private void fists(MagicMesh m, float t, float dur, float p) {
        float end = smooth((t - dur + 12) / 12), turn = t * 0.045f + 0.4f;
        for (int o = 0; o < 2; o++) {
            float a = turn + o * PI, x = cos(a) * 1.12f, z = sin(a) * 1.12f, y = -0.22f + 0.07f * sin(t * 0.16f + o * 3), form = ease((t - 2) / 7), jolt = t > 9 && t < 13 ? -0.14f * sin(PI * (t - 9) / 4) : 0;
            if (t < 10) for (int i = 0; i < 7; i++) { float b = i * 2.39996f, d = 1.3f * (1 - ease(t / 9)); bit(m, i % 3 == 0 ? PLATE : i % 4, x + cos(b) * d, y + sin(b * 2) * d * 0.7f, z + sin(b) * d, 0.32f * (1 - smooth((t - 7) / 3)), t + i, t * 2, i); }
            still(m, FIST, x, y + jolt, z, 0.05f * p * form, -a, 0, 1 - end);
            float pulse = 0.55f + 0.35f * sin(t * 0.35f + o * PI);
            m.light(x - sin(a) * 0.38f * p, y + jolt, z + cos(a) * 0.38f * p, 0.55f, HOT, pulse * form * (1 - end));
            if (t < 16) { float swing = 1 - smooth((t - 5) / 4), back = smooth((t - 11) / 5); PaintFigure.rest(); PaintFigure.bend(0, 0, 0, (o == 0 ? 1 : -1) * (1.3f * Math.max(swing, back))); fig(m, HAMMER, x, y + 0.75f + 0.8f * Math.max(swing, back), z, 0.05f, -a, 0, 1 - back, WHITE); }
            clang(m, x, y + 0.35f, z, 1.1f, (t - 9) / 8, o * 5 + 1);
            float spark = frac(t / 34f + o * 0.5f) * 34; if (t > 20 && end <= 0) clang(m, x - sin(a) * 0.45f, y, z + cos(a) * 0.45f, 0.5f, spark / 8, o + 8);
            for (int i = 0; i <= 10; i++) { float f = i / 10f, b = a - f * 1.1f; m.point(cos(b) * 1.12f, y, sin(b) * 1.12f, 0.11f * (1 - f), alpha(blend(HOT, HOTD, f), 0.8f * (1 - f) * smooth((t - 10) / 8) * (1 - end))); }
            m.ribbon(RIBBON, false, 1, t * 0.08f);
            scrap(m, x, y, z, 1.0f, 0.26f, end, 6, o, -1);
        }
        hoop(m, 0, -0.96f, 0, 0, 1, 0, 1.12f, 0.05f, 0.03f, turn, 24, HOTD, HOT, smooth((t - 9) / 4) * (1 - smooth((t - 30) / 20)));
        shock(m, 0, -1, 0, 2.0f, (t - 9) / 10);
    }

    /** The bell tolls: waves of its voice go out one after another, gold over iron, and dust jumps where they pass. */
    private void toll(MagicMesh m, float t, float dur, float p) {
        for (int i = 0; i < 3; i++) {
            float e = clamp((t - 6 - 4 * i) / 11);
            if (e > 0 && e < 1) {
                float R = 3.2f * p + 2.4f * p * ease(e), y = i == 0 ? -0.6f : i == 1 ? 2.3f : -0.25f, left = 1 - e * e, high = (0.42f - 0.07f * i) * (1 - 0.5f * e);
                for (int o = 0; o < 3; o++) {                                             // dark gold edges round a bright body, scalloped like a struck bell's ring
                    for (int q = 0; q <= 32; q++) { float a = q * TAU / 32, wave = 0.1f * sin(a * 8 + t * 0.9f + i); m.point(cos(a) * R, y + wave + (o == 0 ? high : o == 1 ? -high : 0), sin(a) * R, (o == 2 ? high * 0.8f : 0.09f) * left + 0.004f, alpha(o == 2 ? GILT : 0xFF7A4A10, left * (o == 2 ? 0.85f : 1))); }
                    m.blade(RIBBON, false, 0, 0.5f, 0, 1, 0);
                }
                for (int q = 0; q < 8; q++) { float a = q * PI / 4 + i * 0.4f; box(m, cos(a) * R, y, sin(a) * R, cos(a) * 0.08f, 0, sin(a) * 0.08f, 0, high * 1.5f * left, 0, -sin(a) * 0.13f, 0, cos(a) * 0.13f, 0xFF8A5A14, 0xFFFFE0A0, left); }
            }
        }
        for (int i = 0, n = m.some(22, 10); i < n; i++) { float a = i * TAU / n, e = clamp((t - 6 - i % 3 * 2) / 13), q = 3.6f * p + 2.0f * p * ease(e); if (e > 0 && e < 1) { m.streak(SPARK, false, cos(a) * q, -0.8f + 0.9f * e, sin(a) * q, cos(a) * 0.7f, 0.15f, sin(a) * 0.7f, 0.13f * (1 - e), alpha(HOTD, 1 - e), alpha(CORE, 1 - e)); if (i % 2 == 0) rock(m, cos(a) * q, -0.95f + 0.8f * sin(PI * e), sin(a) * q, 0.16f * (1 - e), i + e * 4, EARTH0, EARTH1); } }
    }

    /** A pulse of rot: jagged crusted spikes thrust out of the ground ring after ring and crumble to red flakes. */
    private void corrode(MagicMesh m, float t, float dur, float p) {
        float R = 4 * p, h = t / dur;
        for (int ring = 0; ring < 3; ring++) {
            float e = clamp((t - 2 * ring) / (dur - 4)), q = R * (0.32f + 0.3f * ring), up = sin(PI * clamp(e * 1.15f));
            if (e <= 0 || up <= 0) continue;
            for (int i = 0, n = m.some(3 + 2 * ring, 3); i < n; i++) {
                float a = i * TAU / n + ring * 0.4f, hi = (2.2f + 0.9f * rnd(i, ring)) * up * p * 0.9f;
                PaintFigure.rest(); fig(m, SPIKE, cos(a) * q, -0.75f, sin(a) * q, hi / 45, PI / 2 - a, -PI / 2 + 0.5f - 0.2f * (i % 2), 1, RUSTY);
                bit(m, FLAKE, cos(a + 0.35f) * q * 1.05f, -1 + hi * 0.12f, sin(a + 0.35f) * q * 1.05f, hi * 0.45f, 0, -a, i % 2 - 0.5f);
            }
        }
        ripple(m, 0, -0.9f, 0, 0, 1, 0, R * 1.1f, h, 0xFFE08840);
        for (int i = 0, n = m.some(24, 10); i < n; i++) { float a = i * 2.39996f, q = R * (0.3f + 0.65f * rnd(i, 4)) * (0.7f + 0.3f * ease(h)); bit(m, FLAKE, cos(a) * q, -0.8f + 2.4f * h * (0.4f + rnd(i, 5)), sin(a) * q, 0.42f * sin(PI * clamp(h * 1.1f)), t * 0.6f + i, t * 0.4f, i); }
    }

    /** The war god's blows: the great one as he stands up, and the lighter one of each step, both breaking the ground to the edge of what they hurt. */
    private void stamp(MagicMesh m, float t, float dur, float p) {
        boolean great = dur > 24;
        float h = clamp(t / dur), R = great ? 6.0f : 4.0f * p, floor = -1.08f;
        shock(m, 0, floor, 0, R, t / (great ? 14 : 11));
        slabs(m, 0, floor, 0, R * 0.92f, h, great ? 22 : 15, great ? 3 : 7);
        cracks(m, 0, floor + 0.01f, 0, R, great ? 16 : 10, great ? 9 : 4, ease(t / 4), 1 - smooth((h - 0.6f) / 0.4f));
        for (int i = 0, n = m.some(great ? 26 : 16, 8); i < n; i++) { float a = i * 2.39996f, q = R * (0.25f + 0.65f * rnd(i, 2)) * (0.6f + 0.4f * ease(h)), e = clamp(h * 1.3f); if (e < 1) rock(m, cos(a) * q, floor + (great ? 4.6f : 2.6f) * (e - e * e) * (0.5f + rnd(i, 3)) + 0.1f, sin(a) * q, (great ? 0.42f : 0.3f) * (1 - e * e), i + e * 6, EARTH0, EARTH1); }
        if (great) {
            clang(m, 0, floor + 0.3f, 0, 2.6f, (t - 1) / 10, 2);
            for (int i = 0, n = m.some(9, 5); i < n; i++) {                             // swords of iron driven down round the blow
                float a = i * TAU / n + 0.2f, up = ease(t / 4) * (1 - smooth((h - 0.65f) / 0.35f)), sz = (i % 2 == 0 ? 2.8f : 2.0f) * up, x = cos(a) * R * 0.66f, z = sin(a) * R * 0.66f;
                if (len(m.eye(0) - x, 0, m.eye(2) - z) > 3) { PaintFigure.rest(); fig(m, SWORD, x, floor + sz * 0.8f, z, sz * 0.036f, PI / 2 - a, PI / 2 - 0.25f, 1, WHITE); }
            }
            smoke(m, 0, floor, 0, R * 0.9f, h, 16, 3, t);
        }
        else smoke(m, 0, floor, 0, R * 0.8f, h, 8, 3, t);
    }

    /** Colossus Anvil lands: the ground breaks in plates round it, the shock runs out to the edge of what it crushes, and it stands in its crater until it crumbles. */
    private void crash(MagicMesh m, float t, float dur, float p) {
        float h = clamp(t / dur), floor = -1.05f, broke = smooth((h - 0.78f) / 0.22f), R = 2.5f * p, jump = 0.55f * sin(PI * clamp(t / 4));
        float near = smooth((len(m.eye(0), 0, m.eye(2)) - 5) / 8), k = 0.056f * p * (0.55f + 0.45f * near);       // close by, it is smaller and sunk deeper so the eye looks over it
        if (broke < 0.7f) { still(m, ANVIL, 0, floor - 0.35f - 1.1f * (1 - near) + jump - 2.5f * broke, 0, k, 0.35f, 0, 1 - broke); }
        m.light(0, 0.5f, 0, R * 1.6f, HOT, (0.35f + 0.65f * near) * (1 - clamp(t / 6)));
        shock(m, 0, floor, 0, R * 1.35f, t / 13); shock(m, 0, floor, 0, R * 1.05f, (t - 3) / 13);
        slabs(m, 0, floor, 0, R * 1.08f, h, 24, 5);
        cracks(m, 0, floor + 0.01f, 0, R * 1.3f, 18, 1, ease(t / 4), 1 - broke);
        for (int i = 0, n = m.some(30, 12); i < n; i++) { float a = i * 2.39996f, e = clamp(t / 22), q = R * (0.6f + 0.75f * rnd(i, 1) * ease(e)); if (e < 1) rock(m, cos(a) * q, floor + 7 * (e - e * e) * (0.4f + rnd(i, 2)) + 0.15f, sin(a) * q, 0.5f * (1 - e * e), i + e * 7, EARTH0, EARTH1); }
        for (int i = 0, n = m.some(20, 10); i < n; i++) { float a = i * TAU / n, d = R * (0.75f + 0.8f * ease(t / 9)), l = 2.2f * (1 - clamp(t / 9)); m.streak(STREAK, false, cos(a) * d, floor + 0.6f, sin(a) * d, cos(a) * l, l * 0.35f, sin(a) * l, 0.16f * (1 - clamp(t / 9)), alpha(HOTD, 1), alpha(CORE, 1)); }
        smoke(m, 0, floor, 0, R * 1.15f, t / (dur * 0.8f), 18, 7, t);
        scrap(m, 0, 0, 0, R * 1.3f, 0.6f, clamp(t / 24), 18, 2, floor);
        if (broke > 0) { scrap(m, 0, 1.5f, 0, R * 0.9f, 0.9f, clamp((h - 0.78f) / 0.22f), 26, 12, floor); }
    }
}
