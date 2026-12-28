package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;
import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Wing Magic: blocky white feathers with sky blue tips on golden wing bones: great wings, feather blades, a white hawk, raptor feet, updrafts full of feathers. */
final class WingSpells extends MagicArt {
    private static final String[] PAGES = {"attribute_bolt", "attribute_cut", "attribute_field", "attribute_domain", "attribute_guard",
        "wing_dash", "feather_storm", "hawk_strike", "feather_flick", "wing_downbeat", "glide_grace", "wing_soaring_leap", "wing_talon_rake", "feather_mantle", "skyward_gale"};
    private static final int KIT = NAMES.length - 1;
    private static final PaintFigure FEATHER = new PaintFigure("wing_feather", KIT), BLADE = new PaintFigure("wing_blade", KIT), WING = new PaintFigure("wing_one", KIT),
        MAILWING = new PaintFigure("wing_mailwing", KIT), LITE = new PaintFigure("wing_lite", KIT), TINY = new PaintFigure("wing_tiny", KIT), HAWK = new PaintFigure("wing_hawk", KIT),
        TALON = new PaintFigure("wing_talon", KIT), DOWN = new PaintFigure("wing_down", KIT), MAIL = new PaintFigure("wing_mail", KIT), MANTLE = new PaintFigure("wing_mantle", KIT);
    private static final int WHITE = 0xFFFFFFFF, CREAM = 0xFFF4F8FF, SKY = 0xFF55B8F6, SKYP = 0xFFBDE7FF, DEEP = 0xFF2462B4, GOLD = 0xFFFFC43A, GOLDP = 0xFFFFE89A, GOLDD = 0xFF9A6410, DUST = 0xFFD8DEE8;
    private static final float[] EYE = new float[10];

    @Override String[] pages() { return PAGES; }

    // ------------------------------------------------------------------ pieces
    /** A feather or blade {@code len} blocks long, middle at x,y,z, pointing along yaw and tip (nose down), rolled about its own length. */
    private static void plume(MagicMesh m, PaintFigure f, float x, float y, float z, float len, float yaw, float tip, float roll) {
        if (len < 0.03f) return; PaintFigure.rest(); PaintFigure.bend(0, 0, 0, roll);
        f.draw(m, x, y, z, len / (f == BLADE ? 37f : 27f), yaw, tip, -99, 99, 0.1f, WHITE);
    }

    /**
     * One wing with its shoulder at x,y,z, {@code span} blocks to the point. {@code side} 1 or -1 picks which of the two; {@code face} is where the owner looks.
     * {@code sweep} draws it back, {@code raise} lifts it, {@code outer} bends the hand up further.
     */
    private static void wing(MagicMesh m, PaintFigure f, float x, float y, float z, float span, float face, int side, float sweep, float raise, float outer, float roll) {
        if (span < 0.05f) return; PaintFigure.rest(); PaintFigure.bend(1, 0, side * sweep, raise); if (f == WING || f == MAILWING) PaintFigure.bend(2, 0, side * sweep * 0.5f, outer);
        f.draw(m, x, y, z, span / (f == WING || f == MAILWING ? 45f : f == LITE ? 42f : 36f), face + (side > 0 ? 0 : PI), side * roll, -99, 99, 0.1f, WHITE);
    }

    private static void pair(MagicMesh m, PaintFigure f, float x, float y, float z, float half, float span, float face, float sweep, float raise, float outer) {
        pair(m, f, x, y, z, half, span, face, sweep, raise, outer, 0);
    }

    private static void pair(MagicMesh m, PaintFigure f, float x, float y, float z, float half, float span, float face, float sweep, float raise, float outer, float roll) {
        float ux = cos(face), uz = -sin(face);                       // where the first wing reaches
        wing(m, f, x + ux * half, y, z + uz * half, span, face, 1, sweep, raise, outer, roll);
        wing(m, f, x - ux * half, y, z - uz * half, span, face, -1, sweep, raise, outer, roll);
    }

    /** A solid white streak with a blue edge, from the point to its tail. */
    private static void trail(MagicMesh m, float x0, float y0, float z0, float x1, float y1, float z1, float half, float left) {
        if (left < 0.04f || half < 0.01f) return;
        float mx = mix(x0, x1, 0.6f), my = mix(y0, y1, 0.6f), mz = mix(z0, z1, 0.6f);
        m.point(x0, y0, z0, half * 0.15f, alpha(DEEP, 0)); m.point(mx, my, mz, half, alpha(SKY, left)); m.point(x1, y1, z1, half * 0.55f, alpha(SKY, left)); m.ribbon(STREAK, false, 1, 0);
        m.point(x0, y0, z0, half * 0.08f, alpha(WHITE, 0)); m.point(mx, my, mz, half * 0.45f, alpha(WHITE, left)); m.point(x1, y1, z1, half * 0.25f, alpha(WHITE, left)); m.ribbon(STREAK, false, 1, 0);
    }

    /**
     * A solid crescent cut: an arc round x,y,z in the plane of u and v, from angle a0 to a1, {@code wide} at the leading end a1 and thinning to the tail.
     * Dark blue rim, white body, gold heart.
     */
    private static void crescent(MagicMesh m, float x, float y, float z, float ux, float uy, float uz, float vx, float vy, float vz, float r, float a0, float a1, float wide, float left) {
        crescent(m, x, y, z, ux, uy, uz, vx, vy, vz, r, a0, a1, wide, DEEP, SKY, GOLDP, left);
    }

    private static void crescent(MagicMesh m, float x, float y, float z, float ux, float uy, float uz, float vx, float vy, float vz, float r, float a0, float a1, float wide, int rim, int body, int heart, float left) {
        if (left < 0.04f || Math.abs(a1 - a0) < 0.05f) return; int n = m.some(16, 8);
        for (int layer = 0; layer < 2; layer++) {
            for (int i = 0; i <= n; i++) {
                float g = i / (float) n, a = a0 + (a1 - a0) * g, c = cos(a), s = sin(a), w = wide * (0.1f + 0.9f * g) * smooth((1.02f - g) * 9), on = left * smooth(g * 3);
                float dx = ux * c + vx * s, dy = uy * c + vy * s, dz = uz * c + vz * s;
                if (layer == 0) {
                    m.node(x + dx * (r + 0.18f * w), y + dy * (r + 0.18f * w), z + dz * (r + 0.18f * w), 0.5f, 0.5f, alpha(rim, on));
                    m.node(x + dx * (r - 0.25f * w), y + dy * (r - 0.25f * w), z + dz * (r - 0.25f * w), 0.5f, 0.5f, alpha(body, on));
                    m.node(x + dx * (r - w), y + dy * (r - w), z + dz * (r - w), 0.5f, 0.5f, alpha(body, 0));
                } else {
                    float q = r + 0.01f;
                    m.node(x + dx * q, y + dy * q + 0.01f, z + dz * q, 0.5f, 0.5f, alpha(WHITE, on));
                    m.node(x + dx * (q - 0.18f * w), y + dy * (q - 0.18f * w) + 0.01f, z + dz * (q - 0.18f * w), 0.5f, 0.5f, alpha(WHITE, on));
                    m.node(x + dx * (q - 0.45f * w), y + dy * (q - 0.45f * w) + 0.01f, z + dz * (q - 0.45f * w), 0.5f, 0.5f, alpha(heart, 0));
                }
            }
            m.net(SOFT, false, 3);
        }
    }

    /** A flat band of rushing air on the ground: from radius in to out. */
    private static void airRing(MagicMesh m, float x, float y, float z, float in, float out, float lift, int body, float left) {
        if (left < 0.04f || out < 0.1f) return; int n = m.some(28, 14);
        for (int i = 0; i <= n; i++) {
            float a = i % n * TAU / n, c = cos(a), s = sin(a), ragged = 1 + 0.015f * sin(i % n * 2.7f), near = Math.max(in, out - 0.35f - 0.09f * out);
            m.node(x + c * near, y, z + s * near, 0.5f, 0.5f, alpha(body, 0)); m.node(x + c * out * ragged * 0.93f, y + lift * 0.6f, z + s * out * ragged * 0.93f, 0.5f, 0.5f, alpha(body, 0.85f * left));
            m.node(x + c * out * ragged, y + lift, z + s * out * ragged, 0.5f, 0.5f, alpha(WHITE, left)); m.node(x + c * out * ragged * 1.02f, y, z + s * out * ragged * 1.02f, 0.5f, 0.5f, alpha(DEEP, 0.8f * left));
        }
        m.net(SOFT, false, 4);
    }

    /** A wind ribbon that climbs round a column. */
    private static void helix(MagicMesh m, float x, float y, float z, float r0, float r1, float high, float a0, float turns, float from, float to, float half, int body, float left) {
        if (left < 0.04f || to - from < 0.03f) return; int n = m.some(20, 10);
        for (int i = 0; i <= n; i++) {
            float g = from + (to - from) * i / n, a = a0 + g * turns * TAU, r = mix(r0, r1, g), w = half * sin(PI * (0.06f + 0.88f * i / n));
            m.node(x + cos(a) * r, y + high * g - w, z + sin(a) * r, 0.5f, 0.5f, alpha(DEEP, 0.7f * left));
            m.node(x + cos(a) * r, y + high * g, z + sin(a) * r, 0.5f, 0.5f, alpha(body, left));
            m.node(x + cos(a) * r, y + high * g + w, z + sin(a) * r, 0.5f, 0.5f, alpha(WHITE, left));
        }
        m.net(SOFT, false, 3);
    }

    /** Small feathers flung from a point, tumbling and sinking. */
    private static void burstFeathers(MagicMesh m, float x, float y, float z, float reach, float e, float size, int many, int salt) {
        if (e <= 0 || e >= 1) return; float out = ease(e);
        for (int i = 0, n = m.some(many, many / 2); i < n; i++) {
            float a = i * 2.4f + rnd(i, salt), v = 0.55f + 0.45f * rnd(i, salt + 1), up = rnd(i, salt + 2);
            plume(m, FEATHER, x + cos(a) * reach * v * out, y + (up * 1.5f - 0.3f) * reach * v * out - reach * 0.6f * e * e, z + sin(a) * reach * v * out, size * (1 - smooth((e - 0.65f) / 0.35f)),
                -a + PI / 2, -0.7f * (up - 0.4f) + 0.8f * e, sin(e * 9 + i) * 1.2f);
        }
    }

    /** A short gold glint. */
    private static void glint(MagicMesh m, float x, float y, float z, float half, float left) {
        if (left < 0.04f) return; m.sprite(SPARK, true, x, y, z, half, 0.3f, alpha(GOLDP, left)); m.sprite(SPARK, true, x, y, z, half * 0.6f, 1.1f, alpha(WHITE, left));
    }

    // ------------------------------------------------------------------ casts
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        switch (spell) {
            case 0 -> featherShot(m, t, dur, len);
            case 1 -> wingSlash(m, t, dur, len);
            case 5 -> wingDash(m, t, dur, len);
            case 7 -> hawkDive(m, t, dur, len);
            case 8 -> featherFlick(m, t, dur, len);
            case 12 -> talonRake(m, t, dur, len);
            default -> { return false; }
        }
        return true;
    }

    /** Feather Shot: a fan of quills flares beside the shoulders and three great feathers race out, spreading, each on a white and blue wake. */
    private static void featherShot(MagicMesh m, float t, float dur, float len) {
        float gone = 1 - smooth((t - (dur - 3)) / 3);
        float flare = span(t, -2, 2, 9, 13.5f);
        for (int side = -1; side <= 1; side += 2) for (int i = 0; i < 3; i++) {                       // the hand of quills that opens to each side
            float a = 0.2f + i * 0.5f, r = 1.5f + 1.3f * ease(t / 11);
            plume(m, FEATHER, 0.3f + 0.12f * t, -0.55f + sin(a) * r, side * (0.6f + cos(a) * r), 1.5f * flare, side > 0 ? 0.0f : PI, -a, PI / 2);
        }
        float run = clamp(t / (dur - 3)), x = 0.6f + (len - 0.6f) * run;
        for (int k = -1; k <= 1; k++) {
            float side = k * 1.7f + k * 0.14f * x, y = -0.3f + Math.abs(k) * 0.08f * x + (k == 0 ? 0.55f : 0), z = side;
            float back = Math.max(0.3f, x - 7);
            trail(m, back, y - (x - back) * Math.abs(k) * 0.05f, side - k * (x - back) * 0.12f, x - 1.0f, y, z, 0.65f, gone * smooth(t / 2));
            plume(m, FEATHER, x, y, z, 3.3f * gone * (0.5f + 0.5f * smooth(t / 3)), PI / 2 - k * 0.12f, -0.12f, k * 0.8f + (k == 0 ? 1.0f : 0.35f * sin(t)));
            glint(m, x + 1.4f, y, z, 0.8f, gone * (1 - 0.3f * run));
        }
    }

    /** Wing Slash: one colossal wing sweeps out ten blocks from the right across the front, a cut of white behind its point, and the line is thrown up in feathers. */
    private static void wingSlash(MagicMesh m, float t, float dur, float len) {
        float go = ease(t / 10), gone = 1 - smooth((t - (dur - 5)) / 5);
        float a = mix(1.7f, -0.8f, go);                                                            // where it points, to the right first
        float rx = 1.6f, rz = 1.0f - 1.2f * go, ry = -0.2f - 0.7f * go, s = (len - 2.8f) * (0.5f + 0.5f * smooth(t / 3));
        PaintFigure.rest(); PaintFigure.bend(2, 0, 0, -0.25f * (1 - go));
        WING.draw(m, rx, ry, rz, s / 46f * gone, -a, 0.3f + 0.55f * go, -99, 99, 0.1f, WHITE);
        float tail = mix(1.65f, -0.2f, ease((t - 4) / 9));
        crescent(m, rx, ry + 0.3f, rz, 1, 0, 0, 0, 0.38f, 0.92f, len - 2.2f, Math.max(tail, a), a, 2.4f, gone);
        float wave = ease((t - 2) / 10), wx = 2.2f + (len - 3) * wave;                               // the cut itself, standing, running out
        crescent(m, wx, -0.3f, 0, 0, 0.5f, 0.866f, 0, 0.866f, -0.5f, 3.2f, -0.35f, 3.4f, 1.9f, DEEP, WHITE, SKY, span(t, 1, 2, 12, 17));
        trail(m, 1.8f, -1.45f, 0, wx, -1.45f, 0, 0.5f, gone * smooth(t - 2));
        for (int i = 0, n = m.some(9, 5); i < n; i++) {                                              // the line it cuts: thrown up
            float x = 1.8f + (len - 2) * (i + 0.5f) / n, e = (t - 1.5f - i * 0.45f) / 11f;
            if (e <= 0 || e >= 1) continue;
            float side = 0.55f * (i % 2 == 0 ? 1 : -1), y = -1.45f + 3.2f * ease(e) * (0.7f + 0.3f * rnd(i, 3));
            trail(m, x, -1.5f, side, x, y, side, 0.26f, 1 - e);
            plume(m, FEATHER, x, y, side, 0.95f * (1 - smooth((e - 0.6f) / 0.4f)), i * 1.7f + e * 3, -1.2f + e, e * 5 + i);
        }
        glint(m, len, -0.2f, 0, 1.2f, span(t, 2, 4, 8, 12));
    }

    /** Wing Dash: two wings swept back drive along the line, long wakes off their points, cuts opening to both sides of the path. */
    private static void wingDash(MagicMesh m, float t, float dur, float len) {
        float go = ease(t / 7), x = 0.4f + (len - 1.8f) * go, gone = 1 - smooth((t - (dur - 3)) / 3);
        float sweep = 0.75f, raise = 0.12f + 0.3f * sin(t * 0.9f);
        pair(m, WING, x, 0.45f, 0, 0.4f, 3.7f * gone, PI / 2, sweep, raise + 0.2f, 0.25f);
        for (int side = -1; side <= 1; side += 2) {
            float tx = x - 2.1f, tz = side * 3.2f, back = Math.max(0.2f, x - 9);
            trail(m, back, 0.8f, side * 1.6f, tx, 2.0f, tz, 0.65f, gone * smooth(t / 2));
            trail(m, back, -0.6f, side * 0.5f, x - 0.8f, -0.35f, side * 1.4f, 0.3f, gone * smooth(t / 2));
        }
        for (int i = 0; i < 4; i++) {                                                                // the cuts along the way
            float at = 1.8f + (len - 3) * i / 3.5f, on = span(t, i * 1.6f, i * 1.6f + 1.5f, i * 1.6f + 5, i * 1.6f + 9);
            if (on <= 0) continue;
            for (int side = -1; side <= 1; side += 2)
                crescent(m, at - 1.2f, -0.1f, side * 0.6f, 1, 0, 0, 0, 0.45f * (i % 2 == 0 ? 1 : -1), side, 1.7f, 0.1f, 2.0f, 0.75f, on);
            plume(m, FEATHER, at, -0.6f - (t - i * 1.6f) * 0.05f, (i % 2 == 0 ? 0.7f : -0.7f), 0.8f * on, i * 2f + t * 0.2f, 0.3f, t * 0.4f + i);
        }
        airRing(m, 0.5f, -0.9f, 0, 0.5f, 0.9f + t * 0.13f, 0.1f, SKY, 1 - t / dur);
        for (int side = -1; side <= 1; side += 2) {                                                  // the air parting where you left
            crescent(m, 1.6f, -0.1f, side * (0.3f + 0.12f * t), 0, 0, side, 0, 1, 0, 2.3f, -0.9f, 1.3f, 1.0f, gone * smooth(t / 2 + 0.3f));
            for (int i = 0; i < 3; i++) plume(m, FEATHER, 2.2f + i * 2.3f, 0.5f - 0.5f * i + 0.08f * t * (i - 1), side * (1.7f + 0.35f * i + 0.04f * t), 1.5f * gone * smooth((t - i) / 2), PI / 2 + side * 0.25f, 0.15f, side * (0.6f + t * 0.1f));
        }
    }

    /** Hawk Strike: a white hawk with a golden beak comes over your shoulder, folds into a dive onto the foe, strikes with its feet forward and climbs away. */
    private static void hawkDive(MagicMesh m, float t, float dur, float len) {
        float hit = 12;
        float x, y, z, tip, raise, size = 6.0f + 2.4f * smooth(t / hit);
        if (t < hit) {
            float g = t / hit, q = g * g * 0.55f + g * 0.45f;
            x = mix(1.6f, len - 0.9f, q); y = mix(1.2f, -0.2f, q) + 3.4f * sin(PI * g) * (1 - 0.3f * g); z = mix(3.0f, 0, ease(g));
            tip = mix(-0.25f, 0.75f, smooth((g - 0.3f) / 0.5f)) - 0.35f * smooth((g - 0.8f) * 5);
            raise = mix(0.55f * sin(t * 1.1f), 0.9f, smooth((g - 0.35f) * 3));
        } else {
            float g = (t - hit) / (dur - hit);
            x = len - 0.9f + 1.5f * g; y = -0.2f + 4.0f * g * g + 4.0f * g; z = -6.0f * ease(g);
            tip = -0.55f * smooth(g * 3); raise = 0.6f * sin(t * 1.2f);
            size *= 1 - smooth((g - 0.6f) / 0.4f);
        }
        size *= smooth(0.35f + t / 3);
        PaintFigure.rest(); PaintFigure.bend(1, 0, 0.1f, raise); PaintFigure.bend(2, 0, 0.15f, raise * 0.45f); PaintFigure.bend(3, 0, -0.1f, -raise); PaintFigure.bend(4, 0, -0.15f, -raise * 0.45f);
        float claws = span(t, hit - 5, hit - 2, hit + 2, hit + 6);
        PaintFigure.bend(5, -tip * 0.6f, 0, 0); PaintFigure.bend(7, -1.1f * claws, 0, 0);
        HAWK.draw(m, x, y, z, size / 70f, PI / 2, tip, -99, 99, 0.1f, WHITE);
        float wake = span(t, 1, 3, hit + 3, hit + 8);
        for (int side = -1; side <= 1; side += 2) {                                                  // the wakes off the points of its wings
            float g = Math.max(0, t / hit - 0.45f), q = g * g * 0.55f + g * 0.45f;
            float bx = mix(1.6f, len - 0.9f, q), by = mix(1.2f, -0.2f, q) + 3.4f * sin(PI * g) * (1 - 0.3f * g), bz = mix(3.0f, 0, ease(g));
            trail(m, bx, by + 0.5f, bz + side * 0.9f, x - 0.5f, y + sin(raise) * size * 0.42f, z + side * cos(raise) * size * 0.42f, 0.5f, wake);
        }
        for (int i = 0; i < 5; i++) { float e = (t - 1 - i * 1.7f) / 10f; if (e > 0 && e < 1) { float g = (1 + i * 1.7f) / hit, q = g * g * 0.55f + g * 0.45f;
            plume(m, FEATHER, mix(1.6f, len - 0.9f, q), mix(1.2f, -0.2f, q) + 3.4f * sin(PI * g) - e * 1.1f, mix(3.0f, 0, ease(g)) + 0.5f * sin(i * 3f), 0.6f * (1 - e), i * 2f + e * 4, 0.3f, e * 6); } }
    }

    /** Feather Flick: a gold-edged razor feather spins out like a thrown blade, a ring of its own turning round it, two thin threads behind. */
    private static void featherFlick(MagicMesh m, float t, float dur, float len) {
        float speed = len / (dur - 1), x = 1.0f + speed * t * ((len - 1) / len), gone = 1 - smooth((t - (dur - 3)) / 3);
        float y = flickY(x, len), z = flickZ(x, len), spin = t * 1.15f;
        PaintFigure.rest(); PaintFigure.bend(0, 0, 0, PI / 2);
        BLADE.draw(m, x, y, z, 5.4f / 37f * gone * (0.55f + 0.45f * smooth(t / 3)), 0, spin, -99, 99, 0.1f, WHITE);
        for (int k = 0; k < 2; k++)                                                                  // the edge of its spin
            crescent(m, x - 0.05f, y, z, 0, 0, 1, 0, 1, 0, 2.2f, -spin + k * PI - 2.4f, -spin + k * PI, 0.95f, gone * smooth(t / 2));
        float grown = gone * smooth(0.4f + t / 3);
        for (int j = 0; j < 3; j++) {                                                                // a wheel of quills round it: seen whole from behind
            float a = t * 0.75f + j * TAU / 3;
            plume(m, FEATHER, x - 0.2f, y - sin(a) * 1.35f * grown, z + cos(a) * 1.35f * grown, 2.5f * grown, -PI / 2, a, PI / 2);
            crescent(m, x - 0.3f, y, z, 0, 0, 1, 0, 1, 0, 2.55f, -a - 1.9f, -a, 0.8f, DEEP, WHITE, SKYP, grown * 0.9f);
        }
        for (int i = 0; i < 8; i++) {                                                                // the quills it sheds, hanging wide of its path
            float at = 4 + i * 3.6f, age = (x - at) / speed / 14f, a = i * 2.4f;
            if (at > len - 2 || age <= 0 || age >= 1) continue;
            float r = 0.6f + 1.5f * ease(age);
            plume(m, FEATHER, at, flickY(at, len) + sin(a) * r - age * age, flickZ(at, len) + cos(a) * r, 1.5f * (1 - smooth((age - 0.5f) * 2)), a + age * 3, 0.4f, age * 6 + i);
        }
        for (int k = 0; k < 3; k++) {
            int n = m.some(22, 11);
            for (int i = 0; i <= n; i++) { float g = i / (float) n, at = mix(x, 0.8f, g), a = at * 0.8f + k * PI, r = k == 2 ? 0 : 0.28f * Math.min(1, g * 3) + 0.08f;
                m.point(at, flickY(at, len) + sin(a) * r, flickZ(at, len) + cos(a) * r, (k == 2 ? 1.2f : 0.45f) * (1 - g * 0.75f),
                    alpha(k == 0 ? SKY : k == 1 ? GOLD : SKYP, gone * (1 - g * (k == 2 ? 0.8f : 0.4f)))); }
            m.ribbon(STREAK, false, 1, 0);
        }
        float snap = span(t, -1, 1, 6, 11);                                                          // the flick of the fingers
        crescent(m, 0.9f, -0.6f, 0.6f, 0, 0, 1, 0, 1, 0, 1.9f, -0.5f, -0.5f + 1.9f * ease(t / 4), 0.6f, snap);
        for (int i = 0; i < 3; i++) plume(m, FEATHER, 1.0f + i * 0.5f + t * 0.15f, 0.2f + i * 0.5f - t * 0.04f, 1.2f + i * 0.35f + t * 0.06f, 0.8f * span(t, i, i + 2, 9, 15), i + t * 0.2f, 0.3f, t * 0.4f + i);
        glint(m, x + 0.3f, y, z, 1.1f, gone * (0.6f + 0.4f * sin(t * 2.2f)));
    }

    private static float flickY(float x, float len) { return -0.3f + 0.4f * (1 - x / len) + 1.3f * sin(PI * clamp(x / len)); }
    private static float flickZ(float x, float len) { return 0.7f * (1 - clamp(x / len)) + 3.0f * sin(PI * clamp(x / len)); }

    /** Talon Rake: two great feathered raptor feet swoop in from either side and tear across each other, three claw marks behind each. */
    private static void talonRake(MagicMesh m, float t, float dur, float len) {
        float go = smooth(t / 7f), gone = 1 - smooth((t - (dur - 4)) / 4);
        for (int side = -1; side <= 1; side += 2) {
            float x = mix(2.6f, len - 0.5f, go), y = mix(1.7f, -0.55f, go), z = side * mix(3.2f, -0.9f, go);
            PaintFigure.rest(); PaintFigure.bend(0, mix(-0.5f, 0.5f, go), 0, side * mix(0.8f, 0.35f, go));
            TALON.draw(m, x + (side > 0 ? 0 : 0.35f), y, z, 3.8f / 24f * gone * (0.5f + 0.5f * smooth(t / 3)), PI / 2 + side * 0.45f, 0, -99, 99, 0.1f, WHITE);
            for (int k = 0; k < 3; k++) {                                                            // the three claws' marks
                float shift = (k - 1) * 0.62f, a1 = mix(1.15f, -1.05f, go), a0 = mix(1.3f, -0.75f, ease((t - 5) / 9));
                float uy = 0.33f, uz = side * 0.944f;                                                // the plane leans: outward and a little up
                crescent(m, len - 0.9f + k * 0.12f - 0.5f * Math.abs(k - 1), -1.6f + shift * 0.6f, -side * 1.0f + side * shift * 0.55f, 0, uy, uz, 0, 0.944f, -side * 0.33f, 3.1f,
                    PI / 2 - a0, PI / 2 - a1, 0.95f, GOLDD, k == 1 ? GOLD : WHITE, WHITE, (1 - smooth((t - 9) / 5)) * smooth(t / 2));
            }
        }
        float e = (t - 5) / 9f;
        burstFeathers(m, len - 0.6f, -0.2f, 0, 2.6f, e, 0.8f, 8, 5);
        glint(m, len - 0.5f, -0.3f, 0, 1.5f, span(t, 4, 6, 8, 11));
    }

    // ------------------------------------------------------------------ zones
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        switch (spell) {
            case 2 -> updraft(m, t, dur, r);
            case 3 -> skyward(m, t, dur, r);
            case 6 -> featherStorm(m, t, dur, r);
            case 9 -> downbeat(m, t, dur, r);
            case 10 -> glideGrace(m, t, dur, r);
            case 11 -> soaringLeap(m, t, dur, r);
            case 14 -> skywardGale(m, t, dur, r);
            default -> { return false; }
        }
        return true;
    }

    /** Updraft: a rosette of great feathers turns on the ground, and over it the air stands up in climbing ribbons full of rising feathers. */
    private static void updraft(MagicMesh m, float t, float dur, float r) {
        float on = span(t, -3, 9, dur - 12, dur), h = 6.2f;
        if (on <= 0) return;
        for (int i = 0; i < 9; i++) {                                                                // the rosette
            float a = i * TAU / 9 + t * 0.012f, d = r * 0.66f * ease(t / 9);
            plume(m, FEATHER, cos(a) * d, 0.09f + 0.004f * i, sin(a) * d, r * 0.62f * on, -a + PI / 2, 0, 0);
        }
        airRing(m, 0, 0.03f, 0, r * 0.82f, r * ease(t / 8), 0.5f, SKY, on * 0.9f);
        for (int k = 0; k < 8; k++) {                                                                // the climbing air
            float f = frac(t * 0.022f + k / 8f), from = clamp(f * 1.8f - 0.8f), to = clamp(f * 1.8f);
            helix(m, 0, 0.05f, 0, r * 0.93f, r * 0.6f, h, k * 0.79f + t * 0.05f, 0.8f, from, to, 0.24f, k % 2 == 0 ? SKY : SKYP, on);
        }
        for (int i = 0, n = m.some(26, 12); i < n; i++) {                                            // feathers borne up
            float f = frac(t * (0.016f + 0.008f * rnd(i, 1)) + rnd(i, 2)), a = i * 2.4f + f * 4 + t * 0.03f, d = r * (0.22f + 0.66f * rnd(i, 3));
            plume(m, FEATHER, cos(a) * d, 0.3f + f * h, sin(a) * d, (1.15f + 0.7f * rnd(i, 4)) * on * sin(PI * clamp(f * 0.92f + 0.04f)), -a, -0.95f + 0.25f * sin(t * 0.2f + i), t * 0.12f + i);
        }
        for (int i = 0, n = m.some(10, 5); i < n; i++) {
            float f = frac(t * 0.06f + rnd(i, 6)), a = i * 2.4f, d = r * 0.75f * (float) Math.sqrt(rnd(i, 7));
            m.streak(STREAK, false, cos(a) * d, f * h, sin(a) * d, 0, 1.3f, 0, 0.09f, alpha(SKY, 0), alpha(WHITE, on * (1 - f)));
        }
    }

    /** Skyward: two huge wings rise out of the ground where you stood and beat once, hard, and a tower of air and feathers follows you into the sky. */
    private static void skyward(MagicMesh m, float t, float dur, float r) {
        float on = 1 - smooth((t - (dur - 9)) / 9), beat = smooth((t - 6) / 7f), rise = ease((t - 6) / (dur - 6));
        float raise = mix(mix(-0.9f, 0.95f, ease(t / 6)), -0.42f, beat) + 0.2f * sin((t - 13) * 0.35f) * smooth((t - 13) / 4);
        float y = 1.2f + 1.2f * rise;
        pair(m, WING, -0.55f, y, 0, 0.3f, r * 0.66f * on * (0.45f + 0.55f * ease(t / 6)), PI / 2, 0.45f, raise, 0.35f * (1 - beat) - 0.2f * beat, 0.6f);
        float column = span(t, 4, 9, dur - 12, dur);
        for (int k = 0; k < 5; k++) {
            float f = clamp((t - 6 - k * 0.8f) / 13f);
            helix(m, 0, 0.05f, 0, r * 0.45f, r * 0.2f, 10.5f, k * TAU / 5 + t * 0.09f, 0.7f, clamp(f * 1.6f - 0.75f), clamp(f * 1.6f), 0.28f, k % 2 == 0 ? SKY : SKYP, column);
        }
        for (int i = 0, n = m.some(10, 6); i < n; i++) {
            float a = i * TAU / n, e = clamp((t - 6 - rnd(i, 2) * 4) / 15f), d = r * 0.35f * rnd(i, 3) + 0.4f;
            if (e > 0 && e < 1) m.streak(STREAK, false, cos(a) * d, e * 8, sin(a) * d, 0, 2.6f * (1 - e) + 0.4f, 0, 0.16f, alpha(SKY, 0), alpha(WHITE, 1 - e * e));
        }
        float e = (t - 6) / 16f;
        if (e > 0 && e < 1) { airRing(m, 0, 0.05f, 0, r * 0.35f * ease(e), r * 1.05f * ease(e) + 0.5f, 0.7f * (1 - e), SKY, 1 - e); dust(m, r, e); }
        burstFeathers(m, 0, 0.5f, 0, r * 0.75f, (t - 6) / (dur - 7f), 0.9f, 16, 11);
        for (int i = 0; i < 6; i++) { float a = i * TAU / 6 + 0.3f, grow = r * 0.3f * ease(t / 5) * (1 - beat); plume(m, FEATHER, cos(a) * grow * 2, 0.12f, sin(a) * grow * 2, 1.7f * (1 - smooth((t - 8) / 5)), -a + PI / 2, 0, 0); }
        glint(m, 0, y, 0, 1.6f, span(t, 5, 7, 9, 13));
    }

    /** Dust kicked up in a ring. */
    private static void dust(MagicMesh m, float r, float e) {
        for (int i = 0, n = m.some(14, 7); i < n; i++) {
            float a = i * 2.4f, d = r * (0.6f + 0.45f * rnd(i, 7)) * ease(e);
            m.sprite(SMOKE, false, cos(a) * d, 0.3f + e * 0.7f * rnd(i, 8), sin(a) * d, 0.35f + 0.55f * e, a + e, alpha(DUST, 0.75f * (1 - e)));
        }
    }

    /** Feather Storm: four long razor feathers drop out of the air round you, catch at shoulder height and wheel, each drawing its arc. */
    private static void featherStorm(MagicMesh m, float t, float dur, float r) {
        float on = 1 - smooth((t - (dur - 7)) / 7), land = ease(t / 11), R = r * 0.66f;
        float turn = t * 0.21f + 1.6f * ease(t / 14);
        for (int k = 0; k < 4; k++) {
            float a = k * PI / 2 + turn, y = mix(4.6f, 1.25f, land) + 0.12f * sin(t * 0.4f + k), x = cos(a) * R, z = sin(a) * R;
            float upright = 1 - smooth((t - 8) / 8);                                                 // point down as it falls, then lies to its path
            PaintFigure.rest(); PaintFigure.bend(0, 0, 0, 1.05f * (1 - upright));
            BLADE.draw(m, x, y, z, 2.3f / 37f * on * (0.5f + 0.5f * smooth(t / 3)), -a, mix(0, PI / 2 - 0.05f, upright), -99, 99, 0.1f, WHITE);
            if (land < 0.97f) trail(m, x, y + 3.0f * (1 - land) + 0.8f, z, x, y + 0.6f, z, 0.28f, (1 - land) * on);
            crescent(m, 0, y - 0.03f * k, 0, 1, 0, 0, 0, 0, 1, R + 0.45f, a - 1.35f * smooth((t - 5) / 8), a - 0.12f, 0.7f, on * smooth((t - 5) / 6));
            glint(m, x * 1.03f, y + 0.3f, z * 1.03f, 0.55f, span(t, 9 + k, 11 + k, 12 + k, 17 + k));
        }
        for (int i = 0, n = m.some(14, 7); i < n; i++) {
            float f = frac(t * 0.03f + rnd(i, 2)), a = i * 2.4f + t * 0.17f, d = R * (0.5f + 0.9f * rnd(i, 3));
            plume(m, FEATHER, cos(a) * d, 0.2f + 2.2f * f, sin(a) * d, 0.6f * on * sin(PI * f), -a, 0.3f, t * 0.3f + i);
        }
        airRing(m, 0, 0.04f, 0, 0.4f, r * (0.35f + 0.65f * ease(t / 12)), 0.25f, SKY, on * (1 - smooth((t - 10) / 18)));
    }

    /** Downbeat: your two great wings come up behind you and slam down, and the air they flatten bursts out in a low white ring with everything loose in it. */
    private static void downbeat(MagicMesh m, float t, float dur, float r) {
        float on = 1 - smooth((t - (dur - 6)) / 6), down = smooth((t - 4) / 4f);
        float raise = mix(mix(0.1f, 1.15f, ease(t / 4)), -0.4f, down) + 0.3f * smooth((t - 12) / 10);
        float sweep = mix(0.5f, 0.1f, down);
        pair(m, WING, -0.8f, 1.35f, 0, 0.3f, r * 0.72f * on * (0.55f + 0.45f * smooth(t / 3)), PI / 2, sweep, raise, mix(0.3f, -0.3f, down), mix(0.2f, 0.9f, down));
        for (int side = -1; side <= 1; side += 2)                                                    // the path the points come down
            crescent(m, -0.2f, 1.2f, side * 0.5f, 0, 0, side, 0, 1, 0, r * 0.9f, 1.1f - 0.2f * down, mix(1.1f, -0.35f, ease((t - 4) / 5)), 1.1f, span(t, 4, 5, 8, 13));
        float e = (t - 7) / 13f;
        if (e > 0 && e < 1) {
            airRing(m, 0, 0.06f, 0, r * 0.55f * ease(e), r * ease(e) + 0.4f, 0.95f * (1 - e), SKY, 1 - e * e);
            airRing(m, 0, 0.03f, 0, r * 0.2f * ease(e), r * 0.6f * ease(e) + 0.3f, 0.3f * (1 - e), SKYP, 1 - e);
            dust(m, r * 0.95f, e);
            for (int i = 0, n = m.some(14, 8); i < n; i++) {
                float a = i * TAU / n + 0.2f, d = r * ease(e);
                m.streak(STREAK, false, cos(a) * d * 0.45f, 0.35f + 0.5f * rnd(i, 1), sin(a) * d * 0.45f, cos(a) * d * 0.55f, 0.05f, sin(a) * d * 0.55f, 0.14f, alpha(SKY, 0), alpha(WHITE, 1 - e));
                if (i % 2 == 0) plume(m, FEATHER, cos(a) * d * 0.95f, 0.35f + 1.1f * sin(PI * e) * rnd(i, 4), sin(a) * d * 0.95f, 0.9f * (1 - smooth((e - 0.6f) / 0.4f)) * smooth(cos(a) + 1.2f), -a + PI / 2, 0.2f, e * 8 + i);
            }
        }
    }

    /** Glide Grace: a ring of light air spreads to all who stand near, and six small pairs of wings lift off it and climb, down drifting after them. */
    private static void glideGrace(MagicMesh m, float t, float dur, float r) {
        float on = 1 - smooth((t - (dur - 9)) / 9);
        float g = ease(t / 12);
        airRing(m, 0, 0.05f, 0, r * g - 1.1f, r * g + 0.1f, 0.3f, GOLD, on);
        airRing(m, 0, 0.04f, 0, r * g * 0.45f, r * g * 0.62f, 0.15f, SKY, on * 0.8f);
        for (int k = 0; k < 6; k++) {
            float a = (k - 2.5f) * 0.68f, d = r * 0.56f * (0.35f + 0.65f * ease(t / 14)), x = cos(a) * d, z = sin(a) * d;
            float y = 0.6f + 2.6f * ease((t - 3) / (dur - 6)) + 0.3f * sin(k * 2.1f), beat = 0.15f + 0.55f * sin(t * 0.42f + k);
            pair(m, TINY, x, y, z, 0.1f, 2.2f * on * (0.3f + 0.7f * smooth((t - k) / 6)), PI / 2, 0.15f, beat, 0);
            trail(m, x, 0.05f, z, x, y - 0.3f, z, 0.3f, on * smooth((t - 3) / 6) * 0.85f);
            glint(m, x, y + 0.15f, z, 0.4f, span(t, 4 + k, 6 + k, 9 + k, 14 + k));
        }
        for (int i = 0, n = m.some(20, 10); i < n; i++) {
            float f = frac(rnd(i, 2) + t * 0.014f), a = i * 2.4f, d = r * (0.12f + 0.3f * rnd(i, 3));
            plume(m, FEATHER, cos(a) * d + 0.3f * sin(f * 9 + i), 5.6f - 4.8f * f, sin(a) * d, 0.8f * on * smooth(t / 6) * sin(PI * f), a, 0.15f * sin(f * 11), 0.9f * sin(f * 14 + i));
        }
    }

    /** Soaring Leap: one great beat at the take-off, then the shapes of your wings left hanging up the arc you fly, each fainter. */
    private static void soaringLeap(MagicMesh m, float t, float dur, float r) {
        float on = 1 - smooth((t - (dur - 8)) / 8);
        float e = t / 14f;
        if (e < 1) { airRing(m, 0, 0.05f, 0, r * 0.4f * ease(e), r * 0.95f * ease(e) + 0.4f, 0.65f * (1 - e), SKY, 1 - e); dust(m, r * 0.8f, e); }
        for (int k = 0; k < 4; k++) {                                                                // the wings it left on the way up
            float born = k * 2.3f, age = t - born; if (age < 0) continue;
            float x = 0.1f + 2.0f * k, y = 1.3f + 2.1f * k - 0.22f * k * k, keep = 1 - smooth((age - 9) / 9);
            float raise = mix(1.0f, -0.55f, smooth(age / 6f));
            pair(m, k == 0 ? LITE : TINY, x - 0.3f, y, 0, 0.25f, (2.0f - 0.2f * k) * keep, PI / 2, 0.85f, raise, 0);
        }
        for (int side = -1; side <= 1; side += 2) {                                                  // two ribbons up the same arc
            float head = ease(t / 13) * 3.8f; int n = m.some(16, 8);
            for (int i = 0; i <= n; i++) { float g = i / (float) n, k = head * g, x = 2.0f * k, y = 0.15f + 2.55f * k - 0.27f * k * k;
                m.point(x - 0.4f, y, side * (0.6f + 0.5f * sin(g * PI)), 0.04f + 0.3f * g, alpha(g > 0.85f ? WHITE : SKY, on * (0.25f + 0.75f * g))); }
            m.ribbon(STREAK, false, 1, 0);
        }
        burstFeathers(m, 0, 0.35f, 0, r * 0.95f, t / (dur - 2), 0.7f, 14, 21);
        for (int i = 0; i < 3; i++) {                                                                // chevrons on the ground, the way you went
            float on2 = span(t, i * 2, i * 2 + 3, 14 + i * 2, 20 + i * 2), x = 0.9f + i * 1.35f;
            for (int side = -1; side <= 1; side += 2) plume(m, FEATHER, x - 0.45f, 0.1f, side * 0.62f, 1.6f * on2, PI / 2 + side * 0.72f, 0, 0);
        }
    }

    /** Skyward Gale: a crown of eight wings opens off the ground round you and flings the air up and outward, once each second. */
    private static void skywardGale(MagicMesh m, float t, float dur, float r) {
        float on = span(t, -2, 3, dur - 8, dur), up = ease(t / 17);
        for (int k = 0; k < 8; k++) {
            float a = k * TAU / 8 + TAU / 16 + t * 0.012f, d = r * mix(0.25f, 0.5f, up), back = smooth((cos(a) + 1) / 1.3f);     // the two behind you stay small
            wing(m, LITE, cos(a) * d, 0.35f + 0.7f * up * back, sin(a) * d, r * 0.45f * on * (0.45f + 0.55f * ease(t / 6)) * (0.4f + 0.6f * back), -a, 1, -0.3f, mix(0.05f, 0.95f, up), 0, 0);
        }
        for (int k = 0; k < 4; k++) helix(m, 0, 0.1f, 0, r * (0.18f + 0.18f * up), r * (0.25f + 0.23f * up), 4.6f, k * PI / 2 + t * 0.12f, 0.45f, clamp(t / 16f - 0.55f), clamp(t / 14f), 0.11f, k % 2 == 0 ? SKY : SKYP, on);
        float e = t / dur;
        airRing(m, 0, 0.05f, 0, 0.5f, r * ease(e * 1.3f) + 0.3f, 0.7f * (1 - e), SKY, 1 - e * e);
        for (int i = 0, n = m.some(14, 7); i < n; i++) {
            float a = i * 2.4f, v = 0.6f + 0.4f * rnd(i, 4), d = r * (0.35f + 0.7f * ease(e) * v) * (cos(a) < -0.3f ? 0.45f : 1), y = 0.4f + 5.0f * ease(e) * (0.4f + 0.6f * rnd(i, 5));
            plume(m, FEATHER, cos(a) * d, y, sin(a) * d, 1.0f * (1 - smooth((e - 0.65f) / 0.35f)), -a + PI / 2, -0.9f, t * 0.3f + i);
            if (i % 2 == 0 && cos(a) > 0) m.streak(STREAK, false, cos(a) * d, y - 1.6f, sin(a) * d, 0, 1.4f, 0, 0.11f, alpha(SKY, 0), alpha(WHITE, 1 - e));
        }
    }

    // ------------------------------------------------------------------ bursts
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        switch (spell) {
            case 0 -> featherPop(m, t, dur, p);
            case 4 -> wingArmour(m, t, dur, p);
            case 7 -> hawkHit(m, t, dur, p);
            case 8 -> downPuff(m, t, dur, p);
            case 13 -> mantle(m, t, dur, p);
            default -> { return false; }
        }
        return true;
    }

    /** Feather Shot's hit: the feather bursts, quills fly out, and a swirl of air lifts straight up off the foe. */
    private static void featherPop(MagicMesh m, float t, float dur, float p) {
        float e = t / dur, on = 1 - smooth((e - 0.6f) / 0.4f), R = 2.5f * p;
        for (int i = 0; i < 6; i++) {                                                                // a star of quills, flung out flat to the eye
            m.facing(0, 0.1f, 0, EYE);
            float a = i * TAU / 6 + 0.25f, d = R * (0.35f + 0.6f * ease(t / 7)), c = cos(a) * d, s = sin(a) * d;
            float x = EYE[3] * c + EYE[6] * s, y = EYE[4] * c + EYE[7] * s + 0.1f, z = EYE[5] * c + EYE[8] * s;
            trail(m, x * 0.15f, y * 0.15f, z * 0.15f, x, y, z, 0.75f * p, on);
            plume(m, BLADE, x, y, z, 2.1f * p * on, (float) Math.atan2(-z, x), -(float) Math.atan2(y - 0.1f, (float) Math.sqrt(x * x + z * z)), PI / 2);
        }
        burstFeathers(m, 0, 0.1f, 0, R * 1.05f, e, 1.6f * p, 12, 2);
        for (int k = 0; k < 4; k++) helix(m, 0, -0.95f, 0, 1.2f * p, 0.6f * p, 5.0f * p, k * PI / 2 + t * 0.2f, 0.65f, clamp(t / 12f - 0.6f), clamp(t / 9f), 0.2f * p, k % 2 == 0 ? SKY : GOLDP, on);
        for (int i = 0; i < 4; i++) { float a = i * PI / 2 + t * 0.15f, up = 0.6f + i * 0.45f + 2.6f * ease(t / dur);                  // what it lifts
            plume(m, FEATHER, cos(a) * 0.85f * p, up * p, sin(a) * 0.85f * p, 1.0f * p * on, -a, -PI / 2 + 0.2f, t * 0.2f + i); }
        airRing(m, 0, -0.9f, 0, R * 0.5f * ease(e), R * ease(e * 1.6f) + 0.2f, 0.3f * (1 - e), SKY, on);
        glint(m, 0, 0.1f, 0, 1.6f * p, 1 - smooth(t / 7));
    }

    /** Wing Armour: silver and gold pieces fly in one after another and lock on, then a pair of armoured wings unfolds behind and beats. */
    private static void wingArmour(MagicMesh m, float t, float dur, float p) {
        float off = smooth((t - (dur - 8)) / 8);
        for (int j = 0; j < 9; j++) {
            int piece = j == 0 ? 4 : j == 1 ? 5 : j == 2 ? 3 : j == 3 ? 0 : j == 4 ? 6 : j == 5 ? 7 : j == 6 ? 1 : j == 7 ? 2 : 8;
            float k = clamp((t - j * 1.6f) / 7f); if (k <= 0) continue;
            float far = (1 - ease(k)) * 2.6f, a = j * 2.3f + (1 - ease(k)) * 2;
            PaintFigure.rest(); PaintFigure.bend(piece, 0, PI / 2 + (1 - ease(k)) * 3, 0);
            if (off < 1) MAIL.part(m, piece, -Math.abs(cos(a)) * far, sin(j * 1.7f) * far * 0.6f, sin(a) * far, 1.04f / 16f * (1 - off));
            float flash = span(t, j * 1.6f + 5, j * 1.6f + 7, j * 1.6f + 7, j * 1.6f + 12);
            glint(m, 0.1f, piece == 4 || piece == 5 ? -0.75f : piece == 8 ? 0.75f : 0.2f, (j % 2 == 0 ? 0.4f : -0.4f), 0.55f, flash);
        }
        float open = ease((t - 9) / 10f);
        if (open > 0) {
            float raise = mix(-1.0f, 0.3f, open) + 0.28f * sin(t * 0.19f) * open;
            pair(m, MAILWING, -0.34f, 0.3f, 0, 0.12f, 2.35f * (0.35f + 0.65f * open) * (1 - off), PI / 2, mix(1.3f, 0.42f, open), raise, 0.1f);
        }
        float e = (t - 2) / 18f;
        if (e > 0 && e < 1) for (int k = 0; k < 3; k++) helix(m, 0, -1.0f, 0, 1.25f, 0.75f, 2.4f, k * TAU / 3 + t * 0.22f, 0.7f, clamp(e * 1.8f - 0.8f), clamp(e * 1.8f), 0.2f, k == 1 ? GOLD : SKYP, 1 - e * e);
        airRing(m, 0, -0.98f, 0, 0.55f, 1.15f, 0.06f, GOLD, span(t, 0, 4, 16, 26));
        for (int i = 0; i < 4; i++) {
            float f = frac(t * 0.012f + i * 0.25f);
            plume(m, FEATHER, -0.5f - 0.4f * sin(i * 2f), 0.4f - 1.3f * f, (i % 2 == 0 ? 1 : -1) * (0.9f + 0.4f * sin(f * 6 + i)), 0.4f * span(f, 0, 0.15f, 0.8f, 1) * (1 - off) * smooth((t - 14) / 8), i * 2f, 0.2f, sin(f * 12));
        }
    }

    /** Hawk Strike's hit: a ring of claw marks closes on the foe, then the talons cross over it in a great X and white feathers fly. */
    private static void hawkHit(MagicMesh m, float t, float dur, float p) {
        float hit = 11, on = 1 - smooth((t - (dur - 7)) / 7), R = 2.6f * p;
        for (int i = 0; i < 3; i++) {                                                                // the mark: three claws closing in on the ground
            float a = i * TAU / 3 + 0.5f, d = mix(2.3f, 1.0f, ease(t / hit)) * p, on1 = smooth(t / 2 + 0.4f) * (1 - smooth((t - hit - 2) / 5));
            plume(m, BLADE, cos(a) * d, 0.9f * p, sin(a) * d, 3.6f * p * on1, -a, PI / 2 - 0.35f, 0);
            trail(m, cos(a) * d * 1.3f, 4.6f * p, sin(a) * d * 1.3f, cos(a) * d, 2.0f * p, sin(a) * d, 0.6f * p, on1);
        }
        float stoop = ease(t / hit), clamped = 1 - smooth((t - hit - 6) / 6);                        // the hawk's feet, huge, out of the sky
        m.facing(0, 0.2f, 0, EYE);
        for (int side = -1; side <= 1; side += 2) {
            float d = side * mix(2.6f, 1.25f, stoop) * p, high = mix(6.5f, 1.7f, stoop * stoop) * p;
            PaintFigure.rest(); PaintFigure.bend(0, mix(-0.4f, 0.5f, stoop), 0, side * 0.35f);
            TALON.draw(m, EYE[3] * d, high, EYE[5] * d, 4.1f / 24f * p * clamped * smooth(t / 3 + 0.3f), (float) Math.atan2(EYE[5] * side, -EYE[3] * side), 0.5f, -99, 99, 0.1f, WHITE);
        }
        airRing(m, 0, -0.93f, 0, 0.6f * p, mix(2.4f, 1.3f, ease(t / hit)) * p, 0.08f, GOLD, 1 - smooth((t - hit) / 3));
        float e = (t - hit) / (dur - hit);
        if (t >= hit) {
            m.facing(0, 0.2f, 0, EYE);
            float go = ease((t - hit) / 4f), ux = EYE[3], uy = EYE[4], uz = EYE[5], vx = EYE[6], vy = EYE[7], vz = EYE[8];
            for (int side = -1; side <= 1; side += 2) for (int k = -1; k <= 1; k++) {
                float cx = side * (-3.2f * p) * ux + k * 0.6f * p * ux, cy = 0.8f - 2.5f * p * vy + k * 0.28f * p * side, cz = side * (-3.2f * p) * uz + k * 0.6f * p * uz;
                crescent(m, cx, cy, cz, side * ux, side * uy, side * uz, vx, vy, vz, 4.3f * p, 1.45f, mix(1.4f, 0.05f, go), 1.6f * p, GOLDD, GOLD, WHITE, on);
            }
            for (int k = -1; k <= 1; k++) {                                                          // the stoop's own strokes, from high up
                float drop = ease((t - hit + 2) / 4f), top = 6.0f * p, ox = k * 0.75f * p;
                trail(m, ox * ux + 1.2f * ux * p, mix(top, 1.0f, ease((t - hit) / 9f)), ox * uz + 1.2f * uz * p, ox * ux - 0.3f * ux * p, mix(top, -0.7f, drop), ox * uz - 0.3f * uz * p, 0.8f * p, 1 - smooth((t - hit - 3) / 7));
            }
            if (e < 1) airRing(m, 0, -0.9f, 0, R * 0.6f * ease(e), R * 1.1f * ease(e) + 0.4f, 0.55f * (1 - e), SKY, 1 - e);
            burstFeathers(m, 0, 0.6f, 0, R * 1.25f, e, 1.5f * p, 14, 31);
            for (int k = 0; k < 3; k++) helix(m, 0, -0.95f, 0, 1.6f * p, 0.9f * p, 4.8f * p, k * TAU / 3 + t * 0.25f, 0.7f, clamp(e * 2.4f - 0.9f), clamp(e * 2.4f), 0.3f * p, k == 1 ? GOLD : SKY, 1 - e * e);
            for (int i = 0; i < 5; i++) { float a = i * 2.4f, d = R * ease(e); PaintFigure.rest(); DOWN.draw(m, cos(a) * d * 0.8f, 0.2f + sin(i * 2f) * d * 0.4f - e, sin(a) * d * 0.8f, 0.05f * p * (1 - e), a + t * 0.2f, e * 3, -99, 99, 0.1f, WHITE); }
            glint(m, 0, 0.2f, 0, 2.0f * p, 1 - smooth((t - hit) / 6));
        }
    }

    /** Feather Flick's hit: a soft, fat puff of down, tufts bowling out and then sinking slowly. */
    private static void downPuff(MagicMesh m, float t, float dur, float p) {
        float e = t / dur, out = ease(t / (dur * 0.55f)), R = 2.15f * p, shrink = 1 - smooth((e - 0.6f) / 0.4f);
        for (int i = 0, n = m.some(9, 5); i < n; i++) {                                              // the soft heart of the puff
            float a = i * 2.4f, d = R * 0.45f * out * (0.4f + 0.6f * rnd(i, 1));
            m.sprite(SMOKE, false, cos(a) * d, 0.1f + (rnd(i, 2) - 0.4f) * R * 0.8f * out - e * 0.4f, sin(a) * d, R * (0.22f + 0.3f * out), a + e, alpha(CREAM, 0.95f * (1 - e)));
        }
        for (int i = 0, n = m.some(16, 9); i < n; i++) {
            float u = 1 - 2 * (i + 0.5f) / n, h = (float) Math.sqrt(1 - u * u), a = i * 2.39996f, v = R * (0.65f + 0.45f * rnd(i, 3)) * out;
            float x = cos(a) * h * v, y = Math.max(-0.85f, u * v * 0.85f + 0.15f - 1.1f * p * e * e), z = sin(a) * h * v;
            PaintFigure.rest(); PaintFigure.bend(0, e * 4 + i, i, e * 3);
            DOWN.draw(m, x, y, z, (0.07f + 0.035f * rnd(i, 4)) * p * shrink, a, 0, -99, 99, 0.1f, WHITE);
        }
        for (int i = 0; i < 6; i++) { float a = i * TAU / 6, d = R * 1.1f * out; plume(m, FEATHER, cos(a) * d, 0.5f * sin(i * 2.2f) * out - e * e, sin(a) * d, 0.8f * p * shrink, -a + PI / 2, 0.5f * e, e * 7 + i); }
        airRing(m, 0, -0.9f, 0, R * 0.55f * out, R * 0.95f * out + 0.2f, 0.12f, SKYP, 1 - e);
        glint(m, 0, 0.1f, 0, 1.1f * p, 1 - smooth(t / 5));
    }

    /** Feather Mantle: feathers gather onto your shoulders into a long cloak with a golden collar, and barbed quills stand guard round your waist. */
    private static void mantle(MagicMesh m, float t, float dur, float p) {
        float in = ease(t / 12f), off = smooth((t - (dur - 10)) / 10), sway = 0.05f * sin(t * 0.13f);
        PaintFigure.rest();
        PaintFigure.bend(1, mix(1.5f, 0.08f, in) + sway, 0, 0); PaintFigure.bend(2, 0.05f + sway, 0, 0); PaintFigure.bend(3, 0.05f + sway * 1.4f, 0, 0);
        MANTLE.draw(m, 0, 0, 0, 1 / 13f * (0.35f + 0.65f * in) * (1 - off), PI / 2, 0, -99, 99, 0.1f, WHITE);
        float R = mix(2.6f, 1.4f, in);
        for (int k = 0; k < 7; k++) {                                                                // the quills that prick whoever strikes
            float a = k * TAU / 7 + t * 0.085f;
            plume(m, BLADE, cos(a) * R, -0.3f + 0.12f * sin(t * 0.2f + k), sin(a) * R, 1.25f * (1 - off) * smooth(t / 4 + 0.3f), -a + PI / 2, 0.05f, PI / 2);
        }
        float e = t / 22f;
        if (e < 1) {
            for (int k = 0; k < 4; k++) helix(m, 0, -1.0f, 0, 1.6f, 0.65f, 2.3f, k * PI / 2 + t * 0.25f, 0.75f, clamp(e * 1.9f - 0.9f), clamp(e * 1.9f), 0.26f, k % 2 == 0 ? SKY : SKYP, 1 - e * e);
            burstFeathers(m, 0, 0.2f, 0, 2.3f, e, 0.8f, 12, 41);
        }
        airRing(m, 0, -0.98f, 0, 0.75f, 1.35f, 0.05f, SKY, (0.35f + 0.65f * span(t, 0, 3, 14, 24)) * (1 - off) * 0.75f);
    }
}
