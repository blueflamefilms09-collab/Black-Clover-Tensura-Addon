package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Bronze Magic, one drawing for each spell: old bronze with squared-spiral relief, verdigris, worn golden edges and turquoise light (a giant's arm, a great gong with its bells). */
final class BronzeSpells extends MagicArt {
    private static final String[] PAGES = {"bronze_strike", "bronze_gong"};
    private static final int KIT = NAMES.length - 1;
    private static final PaintFigure FIST = new PaintFigure("bronze_fist", KIT), BRACE = new PaintFigure("bronze_brace", KIT), ELBOW = new PaintFigure("bronze_elbow", KIT), GONG = new PaintFigure("bronze_gong", KIT),
            FRAME = new PaintFigure("bronze_frame", KIT), MALLET = new PaintFigure("bronze_mallet", KIT), BELL = new PaintFigure("bronze_bell", KIT), STAMP = new PaintFigure("bronze_stamp", KIT), STAND = new PaintFigure("bronze_stand", KIT), SHOULDER = new PaintFigure("bronze_shoulder", KIT), TILE = new PaintFigure("bronze_tile", KIT);
    private static final int DARK = 0xFF24160C, BRONZE = 0xFF9A7434, WORN = 0xFFFFD484, GREEN = 0xFF2F8478, AQUA = 0xFF48F0EA, SKY = 0xFFB8FFFB, WHITE = 0xFFFFFFFF;

    @Override String[] pages() { return PAGES; }

    // ------------------------------------------------------------------ helpers
    private static void fig(MagicMesh m, PaintFigure f, float x, float y, float z, float size, float yaw, float tip, float left) {
        if (left > 0.03f && size > 0.002f) f.draw(m, x, y, z, size, yaw, tip, -99, 99, 0.1f, alpha(WHITE, left));
    }
    /** A flat strap through the first {@code n} points of X, Y, Z: dark edge, bronze middle. */
    private static void strap(MagicMesh m, int n, float half, int mid, float left) {
        if (left < 0.04f) return;
        for (int o = 0; o < 2; o++) { for (int i = 0; i < n; i++) m.point(X[i], Y[i], Z[i], half * (o == 0 ? 1 : 0.55f) * (1 - 0.8f * i / (n - 1f)), alpha(o == 0 ? DARK : mid, left)); m.ribbon(RIBBON, false, 0, 0.5f); }
    }
    /** Small flying flakes of bronze and verdigris. */
    private static void flake(MagicMesh m, float x, float y, float z, float s, float a, int i, float left) {
        if (left < 0.04f) return; float c = cos(a) * s, d = sin(a) * s;
        box(m, x, y, z, c, d, 0, -d * 0.7f, c * 0.7f, s * 0.3f * sin(a * 1.7f), 0, -s * 0.07f, s * 0.22f, i % 3 == 0 ? 0xFF17453A : DARK, i % 3 == 0 ? 0xFF62C0A4 : i % 3 == 1 ? WORN : BRONZE, left);
    }

    // ------------------------------------------------------------------ Bronze Strike
    /** Where the arm runs: it comes out beside the right shoulder and climbs as it goes, well right of the line and above it, so the whole fist stays clear of the caster's head. */
    private static float side(float x) { float k = clamp(1 - (x - 1.6f) / 14); return 2.7f - 0.4f * k * k; }
    private static float rise(float x) { float k = clamp(1 - (x - 1.6f) / 14); return 2.0f - 2.1f * k * k; }
    private static float along(float x) { return (float) Math.atan2(1, side(x + 0.5f) - side(x - 0.5f)); }

    /** A rope of jade with a dark edge through the first {@code n} points of X, Y, Z, thinning to its end. */
    private static void jade(MagicMesh m, int n, float half, float left) {
        if (left < 0.04f) return;
        for (int o = 0; o < 2; o++) { for (int i = 0; i < n; i++) m.point(X[i], Y[i], Z[i], half * (o == 0 ? 1 : 0.42f) * (1 - 0.85f * i / (n - 1f)), alpha(o == 0 ? 0xFF0E7A80 : SKY, left * (1 - 0.6f * i / (n - 1f)))); m.ribbon(RIBBON, false, 0, 0.5f); }
    }

    /** A giant's arm of bronze: its shoulder comes out of jade light beside the caster and a huge gauntlet punches forward from it, fist, forearm and elbow, jade fire behind, two ropes of jade winding back, relief plates shed to both sides. It flies at the speed of the hitbox. */
    private void strikeCast(MagicMesh m, float t, float dur, float L, float p) {
        float x = Math.min(L, 2.0f + 1.6f * t), arrive = (L - 2.0f) / 1.6f, gone = smooth((t - arrive) / 4), left = 1 - gone, s = p;
        float u = 0.135f * s * (1 + 0.8f * smooth((x - 3) / 12));
        m.light(2.3f, rise(2.3f), side(2.3f), 1.5f * s, AQUA, 1 - smooth(t / 6));      // the shoulder comes out of jade light
        if (left > 0.03f) {
            fig(m, FIST, x, rise(x), side(x), u, along(x) + 0.3f, -0.62f, left);      // tipped up as an uppercut, so the four knuckles show from behind
            // plates of relief that wheel round the wrist, a guard as wide as two men
            float cx = x - 10 * u, wheel = smooth((x - 2.5f) / 3);
            for (int i = 0; i < 6; i++) {
                float a = i * TAU / 6 + t * 0.35f, q = (17 + 2 * sin(t * 1.3f + i)) * u;
                if (wheel > 0.05f) fig(m, TILE, cx, rise(x) + sin(a) * q, side(x) + cos(a) * q, u * 0.55f * wheel, PI / 2, PI / 2 + a, left);
                m.point(cx - 4 * u, rise(x) + sin(a - 0.9f) * q, side(x) + cos(a - 0.9f) * q, 0.01f, alpha(AQUA, 0)); m.point(cx - 0.5f * u, rise(x) + sin(a - 0.45f) * q, side(x) + cos(a - 0.45f) * q, 2 * u, alpha(AQUA, 0.7f * left * wheel)); m.point(cx, rise(x) + sin(a) * q, side(x) + cos(a) * q, 2.6f * u, alpha(SKY, 0.9f * left * wheel)); m.ribbon(RIBBON, false, 0, 0.5f);
            }
            // the forearm behind the wrist and the elbow that ends it
            float bx = x - 17.5f * u;
            for (int i = 0; i < 3 && bx > 1.5f; i++) {
                float k = u * (0.78f - 0.1f * i);
                fig(m, BRACE, bx, rise(bx), side(bx), k, along(bx), 0.08f, left);
                m.light(bx - 6.4f * k, rise(bx), side(bx), 9 * k, AQUA, 0.6f * left);
                bx -= 12.6f * k;
            }
            bx += 1.5f * u;
            if (bx > 1.5f) fig(m, ELBOW, bx, rise(bx), side(bx), u * 0.62f, along(bx), 0, left);
            float from = Math.max(1.5f, bx - 5 * u);
            for (int i = 0; i < 3; i++) {      // jade fire out of the elbow
                float a = i * TAU / 3 + t * 0.6f, len = (1.8f + 0.6f * sin(t * 2 + i * 2)) * s;
                for (int j = 0; j < 5; j++) { float f = j / 4f; X[j] = Math.max(1.3f, from - len * f); Y[j] = rise(from) + sin(a) * 4.5f * u * (1 - f) + 0.1f * sin(f * 9 - t + i); Z[j] = side(from) + cos(a) * 4.5f * u * (1 - f); }
                jade(m, 5, 3.4f * u, left);
            }
            // the arm goes all the way back to a giant's shoulder beside the caster: thick at the root, bracer on bracer with jade in the joints; this is what is seen from straight behind
            float link = from + 0.6f, root = 2.3f;
            for (int i = 0; i < 11 && link > root + 0.4f; i++) {
                float thick = 0.048f * s * (1 + 0.9f * clamp(1 - (link - root) / 14)), next = link - Math.max(12.2f * thick, (from - root) / 11);
                fig(m, BRACE, link - 6 * thick, rise(link - 6 * thick), side(link - 6 * thick), thick, along(link), 0, left);
                m.light(next, rise(next), side(next), 8 * thick, AQUA, 0.55f * left);
                link = next;
            }
            fig(m, SHOULDER, root, rise(root), side(root), 0.058f * s * ease((t + 1) / 3), along(root), 0, left);
            // two ropes of jade that wind round the way it came
            for (int e = 0; e < 2; e++) {
                float wide = smooth((x - 6) / 6) * s;
                for (int i = 0; i < 14; i++) { float f = i / 13f, px = Math.max(1.4f, x - 8 * u - 11 * f), a = px * 0.9f + e * PI - t * 0.2f, q = (0.65f + 0.95f * sin(f * PI * 0.9f)) * wide; X[i] = px; Y[i] = rise(px) + sin(a) * q * 0.8f; Z[i] = side(px) + cos(a) * q; }
                jade(m, 14, 0.26f * s, left * smooth((x - 8) / 4));
            }
        }
        // plates of relief shed to both sides along the way, turned to the caster
        for (int i = 0, n = m.some(14, 7); i < n; i++) {
            float at = 3 + i * 1.45f; if (at > L - 1) break;
            float age = t - (at - 2.0f) / 1.6f; if (age < 0 || age > 11) continue;
            float e = i % 2 == 0 ? 1 : -1, f = age / 11, k = 1 - smooth((f - 0.6f) / 0.4f);
            fig(m, TILE, at + 0.3f * age, rise(at) + (rnd(i, 1) - 0.3f) * 1.4f * s + 0.09f * age - 0.014f * age * age, side(at) + e * (1.1f + 1.3f * ease(f)) * s * (0.7f + 0.5f * rnd(i, 2)), (0.03f + 0.014f * rnd(i, 3)) * s, PI / 2 + e * 0.4f, PI / 2 + age * 0.2f * e, k);
            flake(m, at, rise(at) - 0.5f * f * s, side(at) - e * (0.8f + f) * s, 0.16f * s, age * 0.6f + i, i, 1 - f * f);
        }
        if (t < 5) sparks(m, 2.3f, rise(2.3f), side(2.3f), 1.4f * s, t / 5, 14, 4, WORN, AQUA);
    }

    /** The blow lands: the fist slams through, a broken ring of relief plates is stamped into the air, jade cracks and two rings spread, plates fly and fall. */
    private void strikeHit(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), gone = smooth((e - 0.55f) / 0.45f), slam = ease(t / 2.2f);
        fig(m, FIST, (-1.1f + 1.3f * slam) * p + 0.06f * sin(t * 3) * (1 - slam), 0, 1.5f * p * (1 - slam), 0.105f * p * (1 + 0.12f * sin(PI * clamp((t - 1) / 4))), PI / 2 + 0.5f, -0.65f, 1 - smooth((t - 8) / 4));      // it drives through from the right, knuckles up
        fig(m, STAMP, 0.55f * p, 0, 0, 0.092f * p * (0.45f + 0.75f * slam + 0.22f * ease((t - 3) / (dur - 3))), PI / 2, 0, (1 - gone) * smooth((t - 0.5f) / 1.5f));
        m.light(0.3f * p, 0, 0, 2.6f * p, AQUA, clamp(1 - t / 7));
        m.sprite(SPARK, true, -0.4f * p, 0, 0, 3.6f * p * clamp(1 - t / 7), t * 0.15f, alpha(SKY, clamp(1 - t / 7)));
        float shoot = ease(t / 3.5f), pull = smooth((t - 8) / 8);
        for (int i = 0, n = m.some(10, 6); i < n; i++) {      // great teeth of bronze burst out all round the blow
            float a = i * TAU / n + 0.3f, c = cos(a), d = sin(a), from = (0.9f + 1.0f * shoot + 1.2f * pull) * p, high = (i % 2 == 0 ? 2.1f : 1.3f) * p * shoot * (1 - pull);
            if (high > 0.05f) point3(m, 0.35f * p, c * from, d * from, 0.15f * high, c * high, d * high, 0.26f * p * (1 - pull), 0.2f, 0.3f, 0.6f, 4, a, i % 2 == 0 ? BRONZE : 0xFF25705E, i % 2 == 0 ? 0xFFFFF4CC : SKY, 1);
        }
        for (int k = 0; k < 2; k++) {
            float f = clamp((t - 1 - 3 * k) / 10); if (f <= 0 || f >= 1) continue;
            float r = (0.7f + (3.4f - 0.7f * k) * ease(f)) * p;
            hoop(m, 0.3f * p - 0.5f * k * p, 0, 0, 1, 0, 0, r, 0.17f * p * (1 - f), 0.09f * p * (1 - f), k * 0.4f + t * 0.05f, 24, k == 0 ? 0xFFC09046 : 0xFF3A9A80, k == 0 ? 0xFFFFF4CC : SKY, 1 - f * f);
            ripple(m, 0.2f * p, 0, 0, 1, 0, 0, r * 1.3f, f, AQUA);
        }
        float on = (1 - smooth((t - 6) / 8));
        for (int i = 0, n = m.some(8, 5); i < n; i++) { float a = i * TAU / n + 0.3f, r = (2.5f + 1.0f * rnd(i, 2)) * p; arc(m, 0.45f * p, cos(a) * 0.4f * p, sin(a) * 0.4f * p, 0.45f * p, cos(a) * r, sin(a) * r, 5, 0.28f * p, 0.028f * p, i * 7 + 3, ease(t / 4), on, 0xFF0B4A50, AQUA, SKY); }
        float fly = clamp((t - 1) / (dur - 1));
        if (t > 1) for (int i = 0, n = m.some(12, 6); i < n; i++) {
            float a = i * 2.4f, d = (0.9f + 2.8f * ease(fly) * (0.5f + rnd(i, 4))) * p;
            PaintFigure.rest();
            fig(m, TILE, (-0.2f + 1.6f * rnd(i, 5) * ease(fly)) * p, cos(a) * d + (0.9f * fly - 2.6f * fly * fly) * p, sin(a) * d, (0.03f + 0.025f * rnd(i, 6)) * p, a + t * 0.3f, t * (0.25f + 0.2f * rnd(i, 7)) + i, 1 - smooth((fly - 0.6f) / 0.4f));
        }
        sparks(m, 0.3f, 0, 0, 3.0f * p, clamp(t / 12), 22, 9, WORN, AQUA);
    }

    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        if (spell != 0) return false;
        PaintFigure.rest(); strikeCast(m, t, dur, len, p); return true;
    }
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        if (spell != 0) return false;
        PaintFigure.rest(); strikeHit(m, t, dur, p); return true;
    }

    // ------------------------------------------------------------------ Bronze Gong
    private static final float GX = 4.3f, GY = 3.2f, U = 0.086f, HIT = 3;

    /** The great gong rises in its frame before the caster, a mallet swings round from the right and strikes it: the disc rocks and rings, rings of sound leap off its face, a ring of bronze plates is thrown up all round to the edge of what is hurt, temple bells answer, green rust sifts down. */
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        if (spell != 1) return false;
        PaintFigure.rest();
        float up = ease((t + 0.6f) / 3), gone = smooth((t - dur + 9) / 9), left = 1 - gone, after = t - HIT, ring = after > 0 ? (float) Math.exp(-after / 9) : 0;
        float sink = 5.5f * gone * gone, gy = GY - 2.6f * (1 - up) - sink, rock = 0.26f * sin(after * 1.15f) * ring, gx = GX + 0.3f * sin(after * 1.15f) * ring;
        // the frame, its chains and the disc
        fig(m, FRAME, GX, gy, 0, U, -PI / 2, 0, left);
        for (int e = -1; e < 2; e += 2) for (int i = 0; i < 4; i++) { float f = (i + 0.5f) / 4, cx = mix(GX, gx, f), cy = gy + mix(26, 17.5f, f) * U, cz = e * 11 * U; box(m, cx, cy, cz, 0.035f, 0, 0, 0, 0.1f, 0, 0, 0, i % 2 == 0 ? 0.09f : 0.025f, DARK, WORN, left); }
        float shiver = 0.05f * sin(after * 5.3f) * ring;
        fig(m, GONG, gx, gy + shiver, shiver, U * (1 + 0.05f * sin(PI * clamp(after / 4))), -PI / 2, rock, left);
        // the mallet: wound back beside the caster, swung in, thrown back
        float th = t < 1 ? -1.3f : t < HIT ? -1.3f * (1 - ((t - 1) / (HIT - 1)) * ((t - 1) / (HIT - 1))) : -0.75f * ease((t - HIT) / 6) - 0.25f * smooth((t - HIT - 6) / 8);
        float held = (1 - smooth((t - 13) / 5)) * up, hx = GX - 1.15f + 3 * sin(th), hz = 3 - 3 * cos(th), mu = U * 1.08f;
        fig(m, MALLET, hx, gy, hz, mu, PI / 2 - th, 0, held);
        if (t > 1 && t < HIT + 3) {      // the path of the swing
            for (int i = 0; i < 9; i++) { float a = th + (-1.35f - th) * i / 8f; m.point(GX - 1.15f + 3 * sin(a), gy, 3 - 3 * cos(a), 0.5f * (1 - i / 8.5f), alpha(i < 3 ? WORN : AQUA, 0.75f * (1 - smooth((t - HIT) / 3)) * (1 - i / 9f))); }
            m.ribbon(SOFT, false, 0, 0);
        }
        if (after >= 0) {
            float face = gx - 0.42f, flash = clamp(1 - after / 6);
            m.light(face - 0.1f, gy, 0, 2.3f, AQUA, flash);
            m.sprite(SPARK, true, face - 0.2f, gy, 0, 2.6f * flash, after * 0.2f, alpha(SKY, flash));
            float glow = left * (0.35f + 0.65f * ring) * (0.75f + 0.25f * sin(after * 1.9f));
            hoop(m, face + 0.1f, gy, 0, 1, 0, 0, 13.2f * U, 0.025f, 0.02f, 0, 24, AQUA, SKY, glow);
            for (int e = -1; e < 2; e += 2) m.light(face, gy + 0.14f, e * 3.7f * U, 0.26f, AQUA, glow);
            // rings of sound off the face of the gong
            for (int k = 0; k < 3; k++) {
                float age = after - 4.5f * k, f = age / 13; if (age <= 0 || f >= 1) continue;
                float q = 1.9f + (2.5f - 0.4f * k) * ease(f), w = (0.2f - 0.045f * k) * (1 - f);
                hoop(m, face - 0.1f * age, gy, 0, 1, 0, 0, q, w, w * 0.6f, age * 0.07f + k, 24, k == 1 ? 0xFF3A9A80 : 0xFFC09046, k == 1 ? SKY : 0xFFFFF4CC, 1 - f * f * f);
                if (k == 0) ripple(m, face - 0.1f * age, gy, 0, 1, 0, 0, q * 1.28f, f, AQUA);
            }
            // the shock round the caster: relief plates thrown up in a ring that runs out to the edge
            float run = ease(after / 7), rad = mix(1.3f, r, run), fall = smooth((after - 10) / 6), rise = smooth(after / 1.5f);
            int n = m.some(24, 12); float su = Math.min(TAU * rad / n * 0.84f, 1.25f) / 14;
            if (after < 19) for (int i = 0; i < n; i++) {
                float a = i * TAU / n + 0.13f, tall = (i % 2 == 0 ? 1 : 0.8f) * rise;
                fig(m, TILE, cos(a) * rad, 7 * su * tall * (1 - fall) + 0.1f, sin(a) * rad, su * (0.6f + 0.4f * rise), PI / 2 - a, PI / 2 * (1 - fall) + 0.14f * sin(after * 2 + i) * (1 - fall), 1 - smooth((after - 14) / 5));
            }
            // and the sound itself, three pulses low over the ground
            for (int k = 0; k < 3; k++) {
                float age = after - 5.5f * k; if (age <= 0 || age > 14) continue;
                float q = mix(0.8f, r * (1.04f - 0.03f * k), ease(age / 8)), high = (1.35f - 0.4f * k) * (1 - smooth((age - 4) / 10)), a0 = 1 - smooth((age - 7) / 7);
                int c = m.some(28, 16);
                for (int i = 0; i <= c; i++) { float a = i * TAU / c, wave = 1 + 0.3f * sin(a * 8 + k * 2 + after); m.node(cos(a) * q * 0.9f, 0.04f, sin(a) * q * 0.9f, 0.4f, 0.4f, alpha(DARK, 0)); m.node(cos(a) * q * 1.02f, 0.05f + high * 0.55f * wave, sin(a) * q * 1.02f, 0.4f, 0.4f, alpha(AQUA, 0.55f * a0)); }
                m.net(SOFT, false, 2);
                for (int i = 0; i <= c; i++) { float a = i * TAU / c, wave = 1 + 0.3f * sin(a * 8 + k * 2 + after); m.point(cos(a) * q * 1.02f, 0.05f + high * 0.55f * wave, sin(a) * q * 1.02f, 0.055f, alpha(k == 0 ? SKY : AQUA, a0)); }
                m.ribbon(SOFT, true, 0, 0);
                if (k == 0) hoop(m, 0, 0.06f, 0, 0, 1, 0, q, 0.13f, 0.035f, 0, 28, DARK, WORN, a0);
            }
            // temple bells that wake as the sound reaches them
            for (int i = 0; i < 4; i++) {
                float a = (i < 2 ? 1 : -1) * (i % 2 == 0 ? 1.0f : 2.0f), age = after - 2.5f - 1.6f * (i % 2); if (age <= 0) continue;
                float g = ease(age / 4), bx = cos(a) * r * 0.9f, bz = sin(a) * r * 0.9f, by = 2.95f * g - 0.06f - sink, sw = 0.75f * sin(age * 0.75f) * (float) Math.exp(-age / 14);
                fig(m, STAND, bx, 2.95f * g - sink, bz, 0.067f, PI / 2 - a, 0, left);
                fig(m, BELL, bx, by, bz, 0.062f * g, PI / 2 - a, sw, left);
                float f = frac(age / 8); if (age < 17) ripple(m, bx, by - 1.15f, bz, 0, 1, 0, 1.3f, f, AQUA);
            }
            // the weakness: green rust sifting down inside the ring
            for (int i = 0, c = m.some(26, 10); i < c; i++) {
                float age = after - 4 - 9 * rnd(i, 1); if (age <= 0 || age > 16) continue;
                float a = i * 2.39996f, q = r * (0.2f + 0.75f * rnd(i, 2));
                flake(m, cos(a) * q + 0.2f * sin(age * 0.5f + i), 2.6f + rnd(i, 3) - 0.15f * age, sin(a) * q, 0.065f + 0.04f * rnd(i, 4), age * 0.5f + i, i, (1 - smooth((age - 11) / 5)) * left);
            }
        }
        // it goes back to the grimoire in flakes
        if (gone > 0) for (int i = 0, n = m.some(24, 10); i < n; i++) { float a = i * 2.39996f, q = 1.9f * (float) Math.sqrt(rnd(i, 7)); flake(m, gx - 0.4f - rnd(i, 8) * gone, gy + sin(a) * q - 2.2f * gone * gone * rnd(i, 9), cos(a) * q * (1 + 0.5f * gone), 0.2f * (1 - gone), t * 0.4f + i, i, smooth(gone * 3)); }
        return true;
    }
}
