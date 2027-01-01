package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Sound Magic, one drawing for every spell: sound made solid. Hard-edged wave lines, pressed rings of air, equaliser blocks, tuning forks. */
final class SoundSpells extends MagicArt {
    private static final String[] PAGES = {"attribute_bolt", "attribute_cut", "attribute_field", "attribute_domain", "attribute_guard", "sound_speaker", "sound_silence", "sound_resonance", "sound_boom",
        "tuning_fork_strike", "piercing_shriek", "sonic_echolocation", "bass_drop", "subsonic_lance", "sound_barrier"};
    private static final int BOLT = 0, WAVE = 1, FIELD = 2, BOOM = 3, PLATE = 4, SPEAKER = 5, SILENCE = 6, SHATTER = 7, MACH = 8, FORK = 9, SHRIEK = 10, ECHO = 11, BASS = 12, SUB = 13, BARRIER = 14;
    private static final int KIT = NAMES.length - 1;
    private static final PaintFigure TFORK = new PaintFigure("sound_fork", KIT), MALLET = new PaintFigure("sound_mallet", KIT), MUTE = new PaintFigure("sound_mute", KIT);
    private static final int INK = 0xFF082038, DEEP = 0xFF0E4C78, BLUE = 0xFF1E86C8, CYAN = 0xFF70C8F0, PALE = 0xFFD6F6FF, WHITE = 0xFFFFFFFF, STEEL = 0xFF1C2A3A,
        NIGHT = 0xFF160C36, INDIGO = 0xFF35207A, VIOLET = 0xFF7A5CD0, LILAC = 0xFFC8B4FF, HUSH = 0xFF4A4660, ASH = 0xFF9A96AE;
    private static final float[] PX = new float[66], PY = new float[66], PZ = new float[66];

    @Override String[] pages() { return PAGES; }

    // ------------------------------------------------------------------ the materials
    private static void pt(int i, float x, float y, float z) { PX[i] = x; PY[i] = y; PZ[i] = z; }

    /** A solid flat band through the first n points, its width along s (all 0: turned to the eye). */
    private static void strip(MagicMesh m, int n, float half, int col, float sx, float sy, float sz) {
        if (half < 0.006f || n < 2) return;
        boolean face = sx == 0 && sy == 0 && sz == 0;
        for (int i = 0; i < n; i++) {
            float x = sx, y = sy, z = sz;
            if (face) {
                int a = Math.max(0, i - 1), b = Math.min(n - 1, i + 1); float dx = PX[b] - PX[a], dy = PY[b] - PY[a], dz = PZ[b] - PZ[a], vx = m.eye(0) - PX[i], vy = m.eye(1) - PY[i], vz = m.eye(2) - PZ[i];
                x = dy * vz - dz * vy; y = dz * vx - dx * vz; z = dx * vy - dy * vx;
            }
            float l = Math.max(1e-5f, len(x, y, z)), k = half * smooth(len(m.eye(0) - PX[i], m.eye(1) - PY[i], m.eye(2) - PZ[i]) / 2.2f - 0.2f) / l;
            m.node(PX[i] - x * k, PY[i] - y * k, PZ[i] - z * k, 0.4f, 0.4f, col); m.node(PX[i] + x * k, PY[i] + y * k, PZ[i] + z * k, 0.4f, 0.4f, col);
        }
        m.net(MOON, false, 2);
    }

    /** A soft coloured edge along the same points, so a line has a body before a bright sky. */
    private static void glow(MagicMesh m, int n, float half, int col) {
        for (int i = 0; i < n; i++) m.point(PX[i], PY[i], PZ[i], half * smooth(len(m.eye(0) - PX[i], m.eye(1) - PY[i], m.eye(2) - PZ[i]) / 2.5f - 0.2f), col);
        m.ribbon(SOFT, false, 0, 0.5f);
    }

    /** A wave line: a dark-blue bloom with a solid bright core. */
    private static void stroke(MagicMesh m, int n, float half, int col, float left) {
        if (left < 0.05f) return;
        glow(m, n, half * 3.2f, alpha(DEEP, 0.75f * left)); strip(m, n, half * smooth(left * 1.6f), col, 0, 0, 0);
    }

    /** A ring of pressed air round n: dark at its edges, a white lip. */
    private static void ring(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float r, float th, int dark, int mid, float left) {
        if (r < 0.05f || left < 0.04f) return; th = Math.min(th, r * 0.7f);
        m.ring(0, r - 1.6f * th, alpha(dark, 0)); m.ring(0, r - 0.8f * th, alpha(mid, 0.55f * left)); m.ring(0, r, alpha(WHITE, left)); m.ring(0, r + 0.3f * th, alpha(dark, 0.9f * left)); m.ring(0, r + 0.9f * th, alpha(dark, 0));
        m.turned(SOFT, false, x, y, z, nx, ny, nz, 30, 0, 0, 0.5f, 0.5f, 0, EVEN);
    }

    /** A ring that rings: its edge stands in {@code waves} waves. A solid wire in the plane across y (flat) or across x (upright). */
    private static void hum(MagicMesh m, float x, float y, float z, boolean flat, float r, float amp, int waves, float phase, float half, int col, float left) {
        if (r < 0.05f || left < 0.05f) return; int n = Math.max(24, m.some(Math.min(56, waves * 7), 24));
        for (int i = 0; i <= n; i++) {
            float a = TAU * i / n, q = r + amp * sin(a * waves + phase), c = cos(a) * q, s = sin(a) * q;
            if (flat) pt(i, x + c, y + amp * 0.6f * cos(a * waves + phase), z + s); else pt(i, x, y + s, z + c);
        }
        stroke(m, n + 1, half, col, left);
    }

    /** A jagged audio wave from a to b, swinging along s; loudest in the middle. */
    private static void audio(MagicMesh m, float ax, float ay, float az, float bx, float by, float bz, float sx, float sy, float sz, int n, float high, float t, int seed, float half, int col, float left) {
        if (left < 0.05f) return; n = Math.max(12, m.some(n, 12));
        for (int i = 0; i <= n; i++) {
            float f = i / (float) n, loud = sin(PI * f) * (0.35f + 0.65f * rnd(i + 3 * (int) (t * 0.5f), seed)), k = high * loud * (i % 2 == 0 ? 1 : -1);
            pt(i, ax + (bx - ax) * f + sx * k, ay + (by - ay) * f + sy * k, az + (bz - az) * f + sz * k);
        }
        stroke(m, n + 1, half, col, left);
    }

    /** One equaliser column: stacked solid blocks, dark below, bright above. */
    private static void column(MagicMesh m, float x, float y, float z, float w, float high, float yaw) {
        if (high < 0.06f || w < 0.02f) return;
        float c = cos(yaw) * w, s = sin(yaw) * w; int n = Math.max(1, Math.min(5, (int) (high / (w * 2.2f) + 0.5f))); float step = high / n;
        for (int i = 0; i < n; i++) {
            float f = (i + 1f) / n; boolean top = i == n - 1;
            box(m, x, y + step * (i + 0.45f), z, c, 0, s, 0, step * 0.38f, 0, -s, 0, c, top ? BLUE : blend(INK, DEEP, f), top ? WHITE : blend(BLUE, CYAN, f), 1);
        }
    }

    /** A clod of thrown earth; it shrinks away when it comes near the eye. */
    private static void clod(MagicMesh m, float x, float y, float z, float s, float turn) {
        s *= smooth(len(m.eye(0) - x, m.eye(1) - y, m.eye(2) - z) / 2.5f - 0.8f);
        if (s > 0.03f) rock(m, x, y, z, s, turn, 0xFF3A2A18, 0xFFA98A5A);
    }

    /** The mouth of a pressure wave: bent brackets ")))" standing at both sides, in the plane across x. */
    private static void brackets(MagicMesh m, float x, float y, float r, float open, float half, float left) {
        for (int side = -1; side <= 1; side += 2) for (int k = 0; k < 3; k++) {
            float b = clamp(open * 1.5f - 0.22f * k); if (b <= 0) continue;
            float q = r * (0.55f + 0.28f * k) * (0.6f + 0.4f * ease(b));
            for (int i = 0; i <= 10; i++) { float a = (i / 10f - 0.5f) * 1.5f; pt(i, x, y + sin(a) * q, side * cos(a) * q); }
            stroke(m, 11, half * (1 - 0.2f * k), k == 0 ? WHITE : CYAN, left * (1 - smooth((open - 0.6f - 0.1f * k) * 3)));
        }
    }

    // ------------------------------------------------------------------ casts
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        if (len < 1.9f) return windUp(m, spell, t, dur);                        // the casting circle of the page: sent from the feet to the eye
        switch (spell) {
            case BOLT -> sonicBolt(m, t, dur, len, p);
            case WAVE -> soundWave(m, t, dur, len, p / 1.5f);
            case MACH -> machStep(m, t, dur, len, p);
            case FORK -> forkStrike(m, t, dur, len, p / 0.9f);
            case SHRIEK -> shriek(m, t, dur, len, p / 1.5f);
            case SUB -> subsonic(m, t, dur, len, p / 1.2f);
            default -> { return false; }
        }
        return true;
    }

    /** A breath taken: two small rings run up the body. */
    private boolean windUp(MagicMesh m, int spell, float t, float dur) {
        if (spell != WAVE && spell != FORK && spell != SHRIEK && spell != SUB && spell != MACH) return false;
        for (int k = 0; k < 2; k++) { float e = clamp(t / 8 - 0.3f * k); if (e > 0 && e < 1) ring(m, 1.2f * e, 0, 0, 1, 0, 0, 0.95f - 0.35f * e, 0.09f, spell == SUB ? NIGHT : DEEP, spell == SUB ? VIOLET : CYAN, 1 - e); }
        return true;
    }

    /** Sonic Bolt (the fork itself is the flying prop): the two notes of its prongs run beside it as two strings, the sound leaves him as brackets. */
    private void sonicBolt(MagicMesh m, float t, float dur, float len, float p) {
        float go = clamp(t / dur), x = len * go, left = 1 - smooth((t - 0.8f * dur) / (0.2f * dur)), back = Math.max(1.6f, x - 13), big = 1 + 1.1f * clamp(x / 24);
        brackets(m, 1.0f, -0.2f, 2.1f * p, clamp(t / 7 + 0.2f), 0.065f * p, 1);
        brackets(m, 3.0f, -0.2f, 3.0f * p, clamp((t - 4) / 7), 0.085f * p, left);
        if (x > back + 0.3f) for (int side = -1; side <= 1; side += 2) {
            int n = Math.max(20, m.some(60, 20));
            for (int i = 0; i <= n; i++) { float f = i / (float) n, at = back + (x - back) * f, open = smooth((at - 1) / 3), a = at * 2.3f - t * 2.1f; pt(i, at, -0.35f + side * 0.7f * p * sin(a) * open, side * (0.35f + 0.85f * open + 0.25f * sin(a * 0.5f)) * p); }
            stroke(m, n + 1, 0.095f * p * big, side < 0 ? WHITE : CYAN, left * (0.6f + 0.4f * go));
        }
        for (int i = 0, n = m.some(7, 4); i < n; i++) { float f = (i + 0.5f) / n, at = 2 + (x - 2) * f, b = (t - dur * at / len) / (0.45f * dur); if (at < x && b > 0 && b < 1) ring(m, at, -0.3f, 0, 1, 0, 0, p * (0.7f + 1.4f * ease(b)), 0.24f * p, DEEP, CYAN, (1 - b) * left); }
        if (go < 1) {
            ring(m, x, -0.3f, 0, 1, 0, 0, 1.5f * p * big, 0.38f * p * big, DEEP, PALE, 1); ring(m, x - 0.9f, -0.3f, 0, 1, 0, 0, 1.0f * p * big, 0.24f * p * big, DEEP, CYAN, 0.8f); m.halo(x, -0.3f, 0, 0.6f, 0.9f * p * big, alpha(CYAN, 0.7f));
            float q = 1.9f * p * big * smooth(t / 3);                                                                                     // the two notes as great chevrons at its head, open to the eye
            for (int side = -1; side <= 1; side += 2) for (int k = 0; k < 2; k++) {
                float o = q * (1 - 0.28f * k);
                pt(0, x - 0.6f * k, -0.3f + 0.8f * o, side * 0.45f * o); pt(1, x - 0.6f * k + 0.4f, -0.3f, side * 1.25f * o); pt(2, x - 0.6f * k, -0.3f - 0.55f * o, side * 0.45f * o);
                stroke(m, 3, 0.13f * p * big * (1 - 0.3f * k), k == 0 ? WHITE : CYAN, smooth(t / 2));
            }
        }
    }

    /** Sound Wave: a great oscilloscope line, five blocks across, runs forward; the wave it writes stays along the way. */
    private void soundWave(MagicMesh m, float t, float dur, float len, float p) {
        float go = clamp(t / 9), x = 1.8f + (len - 1.8f) * go, left = 1 - smooth((t - dur + 6) / 6), grow = smooth(t / 3);
        audio(m, x, -0.2f, -3.8f * p * grow, x, -0.2f, 3.8f * p * grow, 0, 1, 0, 30, 2.1f * p, t, 3, 0.14f * p, WHITE, left);
        audio(m, x - 0.8f, -0.3f, -3.0f * p * grow, x - 0.8f, -0.3f, 3.0f * p * grow, 0, 1, 0, 24, 1.2f * p, t + 1, 8, 0.09f * p, CYAN, left * grow);
        if (x > 3) {
            audio(m, 1.6f, -0.9f, 0, x, -0.9f, 0, 0, 1, 0, 60, 0.8f * p, t, 11, 0.06f * p, CYAN, left);                                // the line it writes
            for (int side = -1; side <= 1; side += 2) audio(m, 0.8f, -0.6f, side * 1.2f * p, x, -0.6f, side * 2.9f * p, 0, 1, 0, 44, 0.55f * p, t, 17 + side, 0.055f * p, BLUE, left);
            for (int i = 1; i <= 4; i++) { float at = len * i / 4.6f; if (at >= x - 0.5f) break; float age = (t - 9 * (at - 1.8f) / (len - 1.8f)) / 9; if (age < 1) audio(m, at, -0.3f, -(2.4f + age) * p, at, -0.3f, (2.4f + age) * p, 0, 1, 0, 20, 1.4f * p * (1 - age), 0, i * 5, 0.09f * p * (1 - age), BLUE, left); }
        }
        if (t >= 9) { float e = clamp((t - 9) / (dur - 9)); ring(m, len, -0.2f, 0, 1, 0, 0, (1.6f + 2.0f * ease(e)) * p, 0.45f * p, DEEP, CYAN, 1 - e); }
    }

    /** Mach Step: a boom where he stood, then cones of torn vapour down the line he took. */
    private void machStep(MagicMesh m, float t, float dur, float len, float p) {
        float go = clamp(t / 4), left = 1 - smooth((t - 0.55f * dur) / (0.45f * dur)), e = clamp(t / dur);
        ring(m, 0.1f, -0.2f, 0, 1, 0, 0, p * (0.8f + 2.0f * ease(e * 1.4f)), 0.38f * p, DEEP, PALE, 1 - smooth(e));                      // the shock he leaves behind
        ring(m, 0.4f, -0.2f, 0, 1, 0, 0, p * (0.5f + 1.3f * ease(e * 1.2f)), 0.2f * p, DEEP, CYAN, 1 - smooth(e));
        for (int i = 0, n = 4; i < n; i++) {
            float at = len * (i + 1.0f) / n; if (at > len * go + 0.01f) break;
            float s = p * (0.75f + 0.16f * i) * (1 + 0.35f * e), w = left * (0.55f + 0.15f * i);
            m.ring(0, 0.05f, alpha(WHITE, w)); m.ring(-0.35f * s, 0.55f * s, alpha(PALE, 0.9f * w)); m.ring(-0.75f * s, 0.98f * s, alpha(CYAN, 0.75f * w)); m.ring(-1.25f * s, 1.45f * s, alpha(DEEP, 0.55f * w)); m.ring(-1.45f * s, 1.62f * s, alpha(DEEP, 0));
            m.turned(SOFT, false, at, -0.2f, 0, 1, 0, 0, 18, 0, 0, 0.5f, 0.5f, 0, EVEN);
            ring(m, at - 1.25f * s, -0.2f, 0, 1, 0, 0, 1.45f * s, 0.14f * s, DEEP, CYAN, w);
        }
        for (int k = 0; k < 3; k++) { float z = (k - 1) * 0.65f * p, y = -0.2f + (k == 1 ? 0.55f : -0.35f) * p; pt(0, 0.2f, y, z); pt(1, len * go * 0.5f + 0.1f, y, z); pt(2, len * go + 0.2f, y, z); stroke(m, 3, 0.05f * p, k == 1 ? WHITE : CYAN, left); }
        for (int i = 0, n = m.some(10, 5); i < n; i++) { float at = len * (i + 0.5f) / n; if (at < len * go) m.sprite(CLOUD, false, at, -1.25f + 0.5f * e, (i % 2 == 0 ? 1 : -1) * (0.5f + e) * p, (0.35f + 0.4f * e) * p, i, alpha(PALE, 0.6f * left)); }
    }

    /** Tuning Fork Strike: a great fork stands up beside him, a mallet hits it, and the ringing note flies off with a fork at its head. */
    private void forkStrike(MagicMesh m, float t, float dur, float len, float p) {
        float left = 1 - smooth((t - dur + 6) / 6), up = smooth(t / 2), hit = 3, shake = t > hit ? (1 - clamp((t - hit) / 9)) * sin(t * 4.6f) : 0;
        float fx = 1.3f, fy = -0.55f, fz = 1.7f, s = 0.052f * p * up * (1 - smooth((t - 12) / 5));
        if (s > 0.004f) {
            PaintFigure.rest(); PaintFigure.bend(1, 0, 0, 0.10f * shake); PaintFigure.bend(2, 0, 0, -0.10f * shake);
            TFORK.draw(m, fx, fy, fz, s, -PI / 2, 0, -99, 99, 0.1f, 0xFFFFFFFF);
            float swing = t < hit ? 1.2f * (1 - t / hit) : 1.2f * smooth((t - hit) / 4);
            PaintFigure.rest();
            MALLET.draw(m, fx - 0.1f, fy - 0.1f + 0.2f * swing, fz + 1.15f + 0.45f * swing, s * 0.85f, -PI / 2, -0.75f + 0.55f * swing, -99, 99, 0.1f, 0xFFFFFFFF);
        }
        if (t >= hit) {
            float b = (t - hit) / 9;
            for (int k = 0; k < 3; k++) { float q = clamp(b - 0.18f * k); if (q > 0 && q < 1) hum(m, fx, fy + 0.95f * p, fz, false, (0.45f + 1.25f * ease(q)) * p, 0.09f * p * (1 - q), 9, t * 2 + k, 0.04f * p, k == 0 ? WHITE : CYAN, 1 - q); }
            sparks(m, fx, fy + 1.1f * p, fz + 0.3f, 1.3f * p, clamp(b * 1.5f), m.some(12, 6), 7, WHITE, BLUE);
            float v = 1.6f, x = 1.6f + v * (t - hit);                                                                                   // the note itself
            for (int i = 1; i <= 5; i++) {                                                                                              // and the rings it leaves shivering
                float at = len * i / 6.5f, age = (t - hit - (at - 1.6f) / v) / 14; if (age <= 0 || age >= 1) continue;
                float mode = sin(t * 2.4f + i * PI / 2) * 0.35f * (1 - age), q = (1.0f + 1.0f * ease(age)) * p;
                for (int j = 0; j <= 20; j++) { float a = TAU * j / 20; pt(j, at, -0.35f + sin(a) * q * (1 - mode), cos(a) * q * (1 + mode)); }
                stroke(m, 21, 0.09f * p * (1 - age), i % 2 == 0 ? PALE : BLUE, left * (1 - age * age));
            }
            if (x < len) {
                float big = 1 + 1.4f * clamp(x / 38);
                PaintFigure.rest(); TFORK.draw(m, x, -0.35f + 0.6f * (big - 1), 0, 0.085f * p * big, PI / 2, PI / 2, -99, 99, 0.1f, 0xFFFFFFFF);
                m.halo(x, -0.35f, 0, 0.8f * p * big, 2.0f * p * big, alpha(CYAN, 0.6f));
                for (int i = 0; i < 7; i++) {                                                                                           // it rings: wide, then tall, then wide
                    float at = x - 1.5f - 1.6f * i; if (at < 1.6f) break;
                    float mode = sin(at * 1.5f) * 0.55f, q = (1.7f - 0.12f * i) * p * big;
                    for (int j = 0; j <= 20; j++) { float a = TAU * j / 20; pt(j, at, -0.35f + sin(a) * q * (1 - mode), cos(a) * q * (1 + mode)); }
                    stroke(m, 21, 0.085f * p * big * (1 - 0.09f * i), i % 2 == 0 ? WHITE : CYAN, left * (1 - 0.09f * i));
                }
                for (int side = -1; side <= 1; side += 2) { for (int i = 0; i <= 24; i++) { float f = i / 24f, at = Math.max(1.6f, x - 9) + (x - 1.1f - Math.max(1.6f, x - 9)) * f; pt(i, at, -0.35f, side * (0.7f + 0.9f * f * (float) Math.abs(sin(at * 1.5f))) * p); } stroke(m, 25, 0.055f * p * big, BLUE, left); }
            }
        }
    }

    /** Piercing Shriek: saw-toothed fronts of a note too high, fanning wide, with needles of sound between them. */
    private void shriek(MagicMesh m, float t, float dur, float len, float p) {
        float left = 1 - smooth((t - 0.65f * dur) / (0.35f * dur)), wide = 1.08f, far = len * 1.05f;
        for (int k = 0; k < 4; k++) {
            float e = clamp((t - 1.8f * k) / 8); if (e <= 0 || e >= 1) continue;
            float q = 1.4f + (far - 1.4f) * ease(e) , w = (1 - smooth((e - 0.55f) / 0.45f)) * left; int n = Math.max(30, m.some(44, 30)); n -= n % 2;
            float y = -0.35f, tall = (0.45f + 0.75f * ease(e)) * p;
            for (int i = 0; i <= n; i++) { float a = -wide + 2 * wide * i / n, z = i % 2 == 0 ? 1 : -1, r = q * (1 + 0.04f * z); pt(i, cos(a) * r, y + tall * z * (0.45f + 0.75f * rnd(i, k)), sin(a) * r); }
            stroke(m, n + 1, 0.075f * p * (0.4f + w * 0.6f), k % 2 == 0 ? WHITE : LILAC, w);
            for (int i = 0; i <= 20; i++) { float a = -wide + 2 * wide * i / 20; pt(i, cos(a) * q * 0.96f, y, sin(a) * q * 0.96f); }
            stroke(m, 21, 0.035f * p, CYAN, w);
        }
        for (int i = 0, n = m.some(16, 8); i < n; i++) {
            float a = -wide + 2 * wide * (i + 0.5f) / n, e = frac(t / 7 + rnd(i, 4)), q0 = 1.6f + (far - 2.4f) * e, q1 = q0 + 1.1f, y = -0.45f + (rnd(i, 5) - 0.5f) * 0.9f * p;
            m.point(cos(a) * q0, y, sin(a) * q0, 0.004f, alpha(CYAN, 0)); m.point(cos(a) * (q0 + q1) / 2, y, sin(a) * (q0 + q1) / 2, 0.055f * p, alpha(BLUE, left)); m.point(cos(a) * q1, y, sin(a) * q1, 0.004f, alpha(WHITE, left)); m.ribbon(SOFT, false, 0, 0.5f);
        }
        if (t > 5) for (int i = 0; i < 5; i++) {                                                                                        // the ringing left in their heads
            float a = -0.85f + 0.42f * i, q = far * (i % 2 == 0 ? 0.95f : 0.7f), turn = t * 0.8f + i * 2;
            for (int j = 0; j <= 16; j++) { float f = j / 16f, g = turn + f * TAU * 1.6f, r = 0.15f + 0.6f * f; pt(j, cos(a) * q + cos(g) * r * 0.5f, 1.2f + sin(g) * r * 0.45f, sin(a) * q + sin(g) * r); }
            stroke(m, 17, 0.06f, i % 2 == 0 ? LILAC : CYAN, left * smooth((t - 5) / 3));
        }
    }

    /** Subsonic Lance: a note below hearing: no light, only a heavy dark swell that bends the air, one slow wave and the dust it lifts. */
    private void subsonic(MagicMesh m, float t, float dur, float len, float p) {
        float go = clamp(t / 6), x = 1.5f + (len - 1.5f) * ease(go), left = 1 - smooth((t - 0.65f * dur) / (0.35f * dur));
        for (int pass = 0; pass < 2; pass++) {
            int n = Math.max(16, m.some(40, 16));
            for (int i = 0; i <= n; i++) {
                float f = i / (float) n, at = 1.5f + (x - 1.5f) * f, swell = 0.5f + 0.5f * sin(at * 1.45f - t * 0.9f), r = p * (0.3f + 1.2f * swell * swell) * smooth(f * 6 + 0.15f) * left * (pass == 0 ? 1 : 0.55f);
                m.ring(at, Math.max(0.01f, r), alpha(pass == 0 ? blend(NIGHT, INDIGO, swell) : LILAC, pass == 0 ? 0.9f : 0.5f * swell));
            }
            m.turned(SOFT, false, 0, -0.4f, 0, 1, 0, 0, 16, 0, 0, 0.5f, 0.5f, 0, pass == 0 ? EVEN : RIM);
        }
        for (int i = 0; i < 5; i++) { float at = 2.6f + 2.9f * i + frac(t / 12) * 2.9f; if (at > x) break; float g = 1 + 0.18f * sin(t * 0.9f + i); hum(m, at, -0.4f, 0, false, 2.1f * p * g * (0.7f + 0.3f * left), 0.05f, 3, t * 0.4f + i, 0.08f * p, i % 2 == 0 ? VIOLET : INDIGO, left); }
        for (int side = -1; side <= 1; side += 2) {
            for (int i = 0; i <= 40; i++) { float f = i / 40f, at = 1.5f + (x - 1.5f) * f; pt(i, at, -0.4f, side * (2.0f + 0.7f * sin(at * 0.8f - t * 0.7f)) * p * smooth(f * 4)); }
            glow(m, 41, 0.22f * p, alpha(NIGHT, 0.8f * left)); strip(m, 41, 0.06f * p * left, VIOLET, 0, 0, 0);
        }
        for (int i = 0, n = m.some(18, 8); i < n; i++) {                                                                                 // grit that dances under it
            float f = (i + rnd(i, 1)) / n, at = 2 + (len - 2) * f; if (at > x) continue;
            float hop = (float) Math.abs(sin(t * 0.7f + i * 2.1f)) * (1 - f * 0.3f), z = (rnd(i, 2) - 0.5f) * 2.6f * p;
            rock(m, at, -1.55f + 0.8f * hop * left, z, (0.1f + 0.1f * rnd(i, 3)) * left, t * 0.3f + i, 0xFF2A2018, 0xFF8A765C);
        }
        float big = 1 + 0.8f * clamp(x / 16);
        hum(m, x, -0.4f, 0, false, 1.5f * p * big, 0.2f * p, 6, t * 0.9f, 0.11f * p * big, LILAC, left);
        hum(m, x - 0.4f, -0.4f, 0, false, 2.5f * p * big, 0.3f * p, 8, -t * 0.7f, 0.08f * p * big, VIOLET, left);
        m.halo(x + 0.1f, -0.4f, 0, 0.35f * p * big, 0.9f * p * big, alpha(LILAC, 0.9f * left));
        if (t > 5) { float e = clamp((t - 5) / (dur - 5)); ring(m, len, -0.4f, 0, 1, 0, 0, (0.8f + 2.2f * ease(e)) * p, 0.45f * p, NIGHT, VIOLET, 1 - e); }
    }

    // ------------------------------------------------------------------ areas
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        switch (spell) {
            case FIELD -> field(m, t, dur, r);
            case PLATE -> plates(m, t, dur);
            case SILENCE -> silence(m, t, dur, r);
            case ECHO -> echo(m, t, dur, r);
            case BARRIER -> barrier(m, t, dur, r);
            default -> { return false; }
        }
        return true;
    }

    /** Resonance Field: two speakers, two sets of rings; where they cross the ground stands up and sings, and the sand on it jumps. */
    private void field(MagicMesh m, float t, float dur, float r) {
        float in = smooth(t / 6), left = 1 - smooth((t - dur + 10) / 10), k = in * left, beat = (float) Math.pow(0.5f + 0.5f * cos(t * TAU / 20), 6), src = 0.9f * r;
        if (k <= 0.02f) return;
        m.ring(0, 0.01f, alpha(INK, 0.5f * k)); m.ring(0, r * 0.7f, alpha(DEEP, 0.34f * k)); m.ring(0, r, alpha(INK, 0.55f * k)); m.ring(0, r * 1.06f, alpha(INK, 0));
        m.turned(SOFT, false, 0, 0.03f, 0, 0, 1, 0, 36, 0, 0, 0.5f, 0.5f, 0, EVEN);
        for (int side = -1; side <= 1; side += 2) for (int w = 0, waves = m.some(5, 3); w < waves; w++) {                                // the rings of each speaker, cut at the rim
            float q = (frac(t / 28 + w / (float) waves)) * 2 * src, c = src * side; if (q < 0.3f) continue;
            int n = 0, most = m.some(34, 18);
            float lim = Math.max(-1, Math.min(1, (r * r - c * c - q * q) / (2 * c * q))), wide = side > 0 ? PI - (float) Math.acos(lim) : (float) Math.acos(lim);
            float mid = side > 0 ? PI : 0, a0 = mid - wide, a1 = mid + wide;
            if (a1 - a0 < 0.05f) continue;
            for (int i = 0; i <= most; i++) { float a = a0 + (a1 - a0) * i / most; pt(n++, c + cos(a) * q, 0.12f + 0.1f * beat, sin(a) * q); }
            float fade = k * (1 - smooth((q / (2 * src) - 0.7f) / 0.3f)) * smooth(q / 1.5f);
            glow(m, n, 0.28f, alpha(DEEP, 0.7f * fade)); strip(m, n, 0.065f * fade, side > 0 ? CYAN : PALE, 0, 0, 0);
        }
        for (int i = -3; i <= 3; i++) for (int j = -2; j <= 2; j++) {                                                                    // where the two crests meet
            float x = i * r * 0.23f, z = j * r * 0.27f; if (x * x + z * z > r * r * 0.82f) continue;
            float a = len(x - src, 0, z), b = len(x + src, 0, z), lam = 2 * src / m.some(5, 3), up = (cos((a / lam - t / 28f * m.some(5, 3)) * TAU) + cos((b / lam - t / 28f * m.some(5, 3)) * TAU)) / 2;
            if (up > 0.15f) column(m, x, 0.05f, z, 0.13f * k, up * (0.6f + 0.8f * beat) * k * (1.3f - 0.5f * (x * x + z * z) / (r * r)), 0.8f);
        }
        hum(m, 0, 0.3f + 0.25f * beat, 0, true, r * in, 0.14f + 0.16f * beat, 22, t * 1.3f, 0.07f, WHITE, k);
        for (int i = 0, n = m.some(26, 10); i < n; i++) {
            float a = rnd(i, 11) * TAU, q = (float) Math.sqrt(rnd(i, 12)) * r * 0.9f, hop = (float) Math.abs(sin(t * 0.33f + i * 1.9f)) * (0.3f + 0.9f * beat);
            m.sprite(SPARK, true, cos(a) * q, 0.15f + hop, sin(a) * q, 0.13f, 0, alpha(PALE, 0.9f * k));
        }
        for (int o = 0; o < 2; o++) { float f = frac(t / 20 + o * 0.5f); ring(m, 0, 0.2f + 2.2f * f, 0, 0, 1, 0, r * (0.25f + 0.2f * f), 0.14f, DEEP, CYAN, (1 - f) * k * smooth(f * 5)); }
    }

    /** Echo Plate: panes of standing sound fly in and lock into a turning guard at his waist; each shows the wave it answers with. */
    private void plates(MagicMesh m, float t, float dur) {
        float left = 1 - smooth((t - dur + 10) / 10), settle = ease(t / 14), quiet = smooth((t - 30) / 20);
        if (left <= 0.02f) return;
        for (int i = 0; i < 6; i++) {
            float a = TAU * i / 6 + t * 0.07f, q = 3.2f - 1.7f * settle, c = cos(a), s = sin(a), y = 0.72f + 0.07f * sin(t * 0.2f + i * 2), h = (0.6f - 0.12f * quiet) * smooth((t - i) / 4) * left;
            if (h < 0.02f) continue;
            float cx = c * q, cz = s * q, ux = -s, uz = c, ring = (float) Math.pow(0.5f + 0.5f * cos((t - i * 3) * TAU / 24), 8);
            for (int layer = 0; layer < 2; layer++) {
                float k = layer == 0 ? 1 : 0.72f; int col = layer == 0 ? alpha(DEEP, (0.85f - 0.3f * quiet) * left) : alpha(blend(CYAN, WHITE, ring), (0.45f + 0.4f * ring - 0.2f * quiet) * left), off = 0;
                for (int j = 0; j < 7; j++) { float g = TAU * (j % 6) / 6 + PI / 6, u = cos(g) * h * k * 0.95f, v = sin(g) * h * k * 1.2f; m.node(cx + ux * u, y + v, cz + uz * u, 0.5f, 0.5f, col); }
                for (int j = 0; j < 7; j++) m.node(cx, y, cz, 0.5f, 0.5f, col);
                m.net(SOFT, false, 7);
            }
            for (int j = 0; j <= 6; j++) { float g = TAU * (j % 6) / 6 + PI / 6, u = cos(g) * h * 0.95f, v = sin(g) * h * 1.2f; pt(j, cx + ux * u, y + v, cz + uz * u); }
            strip(m, 7, 0.028f * left, ring > 0.5f ? WHITE : CYAN, 0, 0, 0);
            for (int j = 0; j <= 10; j++) { float f = j / 10f, u = (f - 0.5f) * h * 1.3f; pt(j, cx * 1.02f + ux * u, y + h * 0.6f * sin(PI * f) * (j % 2 == 0 ? 1 : -1) * (0.3f + 0.7f * rnd(j + (int) (t / 3), i)), cz * 1.02f + uz * u); }
            strip(m, 11, 0.017f * left, WHITE, 0, 0, 0);
            float b = frac(t / 20 + i / 6f), g2 = h * (0.9f + 0.8f * b);                                                                  // the echo that leaves the plate
            for (int j = 0; j <= 6; j++) { float g = TAU * (j % 6) / 6 + PI / 6; pt(j, cx * (1 + 0.16f * b) + ux * cos(g) * g2, y + sin(g) * g2 * 1.2f, cz * (1 + 0.16f * b) + uz * cos(g) * g2); }
            strip(m, 7, 0.02f * left * (1 - b), CYAN, 0, 0, 0);
            float a2 = a + TAU / 6, x2 = cos(a2) * q, z2 = sin(a2) * q;                                                                     // and the wave that runs on to the next
            audio(m, cx + (x2 - cx) * 0.2f, y, cz + (z2 - cz) * 0.2f, x2 - (x2 - cx) * 0.2f, y, z2 - (z2 - cz) * 0.2f, 0, 1, 0, 14, 0.34f * (1 - 0.5f * quiet), t, i, 0.028f, PALE, left * smooth((t - 8) / 6));
        }
        if (t < 16) { float e = t / 16; ring(m, 0, 0.1f, 0, 0, 1, 0, 0.5f + 2.6f * ease(e), 0.35f, DEEP, CYAN, 1 - e); hum(m, 0, 0.72f, 0, true, 1.5f, 0.12f * (1 - e), 12, t * 2, 0.03f, PALE, 1 - e); }
        for (int k = 0; k < 2; k++) { float f = frac(t / 36 + k * 0.5f); ring(m, 0, 0.12f, 0, 0, 1, 0, 0.4f + 1.3f * f, 0.1f, DEEP, CYAN, (1 - f) * 0.7f * left * smooth(f * 4)); }
    }

    /** Silence: a hush runs out; every waving line it passes falls flat and grey, the ground goes dull, and a struck-out speaker hangs overhead. */
    private void silence(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 9) / 9), front = r * ease(t / 18);
        if (left <= 0.02f) return;
        m.ring(0, 0.01f, alpha(HUSH, 0.3f * left)); m.ring(0, front * 0.6f, alpha(HUSH, 0.38f * left)); m.ring(0, front, alpha(NIGHT, 0.6f * left)); m.ring(0, front + 0.3f, alpha(NIGHT, 0));
        m.turned(SOFT, false, 0, 0.04f, 0, 0, 1, 0, 36, 0, 0, 0.5f, 0.5f, 0, EVEN);
        ring(m, 0, 0.2f, 0, 0, 1, 0, front, 0.6f, NIGHT, ASH, left * (1 - 0.5f * smooth((t - 18) / 8)));
        for (int k = 0; k < 2; k++) {                                                                                                    // the voices round him, and what is left of them
            float q = r * (k == 0 ? 0.45f : 0.8f); int many = k == 0 ? m.some(7, 4) : m.some(11, 6);
            for (int i = 0; i < many; i++) {
                float a = TAU * (i + 0.5f * k) / many, c = cos(a), s = sin(a), w = q * 2.1f / many, cx = c * q, cz = s * q, y = 0.9f + 0.25f * k;
                boolean dead = front > q; float flat = smooth((front - q) / 2.5f);
                if (!dead) { audio(m, cx + s * w, y, cz - c * w, cx - s * w, y, cz + c * w, 0, 1, 0, 14, 0.9f, t, i + k * 20, 0.055f, k == 0 ? WHITE : CYAN, smooth(t / 3)); continue; }
                pt(0, cx + s * w, y, cz - c * w); pt(1, cx, y - 0.45f * flat, cz); pt(2, cx - s * w, y, cz + c * w);
                for (int j = 0; j < 3; j++) PY[j] = y - 0.5f * flat;
                glow(m, 3, 0.16f, alpha(NIGHT, 0.6f * left)); strip(m, 3, 0.085f * left, blend(WHITE, ASH, flat), 0, 0, 0);
            }
        }
        float pop = smooth((t - 3) / 5), s = 0.085f * pop * (1 + 0.25f * (float) Math.sin(PI * clamp((t - 5) / 6))) * smooth(left * 1.5f), yaw = (float) Math.atan2(m.eye(0), m.eye(2));
        if (s > 0.004f) {
            PaintFigure.rest(); MUTE.draw(m, 0, 3.7f, 0, s, yaw, 0, -99, 99, 0.1f, 0xFFFFFFFF);
            m.halo(0, 3.7f, 0, 0.8f, 1.9f * pop, alpha(NIGHT, 0.45f * left));
        }
    }

    /** Echolocation: two pings roll out over the ground as far as it reaches, a sweep turns behind them, the echo comes back. */
    private void echo(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 8) / 8);
        if (left <= 0.02f) return;
        for (int o = 0; o < 3; o++) {
            float e = clamp((t - 8 * o) / 20); if (e <= 0) continue;
            float q = r * (e * 0.55f + 0.45f * ease(e)), w = (1 - 0.55f * smooth((e - 0.7f) / 0.3f)) * left * (o == 0 ? 1 : 0.8f);
            if (e >= 1) w *= 1 - smooth((t - 8 * o - 20) / 6);
            m.ring(0, Math.max(0.01f, q - 3.5f), alpha(BLUE, 0)); m.ring(0.05f, Math.max(0.02f, q - 0.9f), alpha(BLUE, 0.35f * w)); m.ring(0.5f, q, alpha(CYAN, 0.85f * w)); m.ring(0.05f, q + 0.25f, alpha(DEEP, 0));
            m.turned(SOFT, false, 0, 0.06f, 0, 0, 1, 0, 40, 0, 0, 0.5f, 0.5f, 0, EVEN);
            m.ring(0, q, alpha(CYAN, 0.5f * w)); m.ring(1.0f, q, alpha(BLUE, 0.22f * w)); m.ring(2.0f, q, alpha(BLUE, 0));                  // the wall of the ping
            m.turned(SOFT, false, 0, 0.05f, 0, 0, 1, 0, 40, 0, 0, 0.5f, 0.5f, 0, EVEN);
            hum(m, 0, 1.0f, 0, true, q, 0.3f, 12, t * 0.8f + o, 0.24f, WHITE, w);
            for (int i = 0, n = m.some(28, 14); i < n; i++) { float a = TAU * i / n; column(m, cos(a) * q, 0.05f, sin(a) * q, 0.24f * smooth(w * 2), (0.6f + 1.1f * (i % 2)) * w, a); }
        }
        for (int k = 0; k < 3; k++) {                                                                                                    // the cry itself: a dome of arches that opens over him
            float e = clamp((t - 2.5f * k) / 13); if (e <= 0 || e >= 1) continue;
            float g = 1.4f + 3.0f * ease(e), turn = k * PI / 3 + 0.4f;
            for (int i = 0; i <= 24; i++) { float a = PI * i / 24; pt(i, cos(turn) * cos(a) * g, sin(a) * g * 0.7f, sin(turn) * cos(a) * g); }
            stroke(m, 25, 0.065f, k == 0 ? WHITE : CYAN, (1 - e * e) * left);
            hum(m, 0, 0.3f + 0.9f * k, 0, true, g * (float) Math.sqrt(1 - k * k * 0.09f), 0.02f, 4, 0, 0.05f, CYAN, (1 - e * e) * left);
        }
        float sweep = t * 0.33f, q = r * ease(t / 20);                                                                                   // the sweep of the listening ear
        if (q > 1) {
            for (int i = 0; i <= 10; i++) { float a = sweep - 1.1f * (1 - i / 10f); m.node(cos(a) * 0.8f, 0.1f, sin(a) * 0.8f, 0.5f, 0.5f, alpha(CYAN, 0)); }
            for (int i = 0; i <= 10; i++) { float f = i / 10f, a = sweep - 1.1f * (1 - f); m.node(cos(a) * q, 0.12f, sin(a) * q, 0.5f, 0.5f, alpha(CYAN, 0.55f * f * f * left)); }
            m.net(SOFT, false, 11);
            pt(0, cos(sweep) * 0.8f, 0.18f, sin(sweep) * 0.8f); pt(1, cos(sweep) * q * 0.5f, 0.18f, sin(sweep) * q * 0.5f); pt(2, cos(sweep) * q, 0.18f, sin(sweep) * q); stroke(m, 3, 0.07f, PALE, left);
        }
        if (t > 24) { float e = clamp((t - 24) / 12); for (int i = 0; i < 4; i++) { float a = TAU * i / 4 + 0.4f, at = r * (1 - ease(e)) * 0.8f + 1.5f; for (int k = 0; k < 2; k++) { for (int j = 0; j <= 8; j++) { float g = a + (j / 8f - 0.5f) * 0.6f; pt(j, cos(g) * (at + 0.7f * k), 0.35f, sin(g) * (at + 0.7f * k)); } stroke(m, 9, 0.17f, k == 0 ? WHITE : CYAN, sin(PI * e) * left); } column(m, cos(a) * at, 0.05f, sin(a) * at, 0.22f * sin(PI * e), 1.6f * sin(PI * e) * left, a); } }
        ring(m, 0, 0.3f, 0, 0, 1, 0, 0.6f + 1.2f * frac(t / 8), 0.18f, DEEP, CYAN, (1 - frac(t / 8)) * left * (1 - smooth((t - 14) / 6)));
    }

    /** Sound Barrier: a fence of strings that stand in their own waves, joined above by a ringing wire. */
    private void barrier(MagicMesh m, float t, float dur, float r) {
        float in = ease(t / 6), left = 1 - smooth((t - dur + 9) / 9), k = in * left, high = 2.5f * in;
        if (k <= 0.02f) return;
        int many = m.some(18, 10);
        for (int i = 0; i < many; i++) {
            float a = TAU * i / many + t * 0.012f, c = cos(a), s = sin(a), sway = cos(t * 1.9f + (i % 2) * PI) * (0.34f + 0.1f * sin(t * 0.3f + i));
            for (int half = -1; half <= 1; half += 2) {                                                                                   // both sides of the standing wave
                for (int j = 0; j <= 12; j++) { float f = j / 12f, q = r + half * sway * sin(f * PI * 3), side = half * 0.16f * (float) Math.abs(sin(f * PI * 3)) * sway * 2; pt(j, c * q - s * side, 0.05f + high * f * smooth(left * 1.3f), s * q + c * side); }
                glow(m, 13, 0.11f, alpha(DEEP, 0.55f * k)); strip(m, 13, 0.034f * k, half > 0 ? CYAN : PALE, 0, 0, 0);
            }
            column(m, c * r, 0, s * r, 0.11f * k, 0.22f, a);
        }
        hum(m, 0, 0.08f + high, 0, true, r, 0.16f, 20, t * 1.6f, 0.06f, WHITE, k);
        hum(m, 0, 0.08f + high * 0.5f, 0, true, r * 1.02f, 0.08f, 14, -t * 1.2f, 0.028f, CYAN, k);
        m.ring(0, r, alpha(CYAN, 0.3f * k)); m.ring(high * 0.5f, r, alpha(BLUE, 0.07f * k)); m.ring(high, r, alpha(CYAN, 0.26f * k));                  // the pane between
        m.turned(SOFT, false, 0, 0.05f, 0, 0, 1, 0, 32, 0, 0, 0.5f, 0.5f, 0, EVEN);
        float f = (t % 20) / 10; if (f < 1) ring(m, 0, 0.12f, 0, 0, 1, 0, 0.8f + (r - 0.8f) * ease(f), 0.4f, DEEP, CYAN, (1 - f) * k);
    }

    // ------------------------------------------------------------------ hits and bursts
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        float e = clamp(t / dur);
        switch (spell) {
            case BOLT -> resonanceMark(m, t, e, p);
            case BOOM -> boom(m, t, e, p / 3.47f);
            case SPEAKER -> speakers(m, t, e);
            case SHATTER -> shatter(m, t, e, Math.max(0.9f, p));
            case MACH -> arrive(m, e, p);
            case FORK -> forkHit(m, t, e, p);
            case BASS -> bassDrop(m, t, e, p / 2);
            default -> { return false; }
        }
        return true;
    }

    /** The bolt lands: brackets of sound burst to both sides and a tall spike of the note stands through the foe. */
    private void resonanceMark(MagicMesh m, float t, float e, float p) {
        float left = 1 - smooth((e - 0.6f) / 0.4f);
        m.facing(0, 0, 0, FACE);
        for (int side = -1; side <= 1; side += 2) for (int k = 0; k < 3; k++) {
            float b = clamp(e * 2.1f - 0.25f * k); if (b <= 0 || b >= 1) continue;
            float q = p * (0.45f + 2.0f * ease(b));
            for (int i = 0; i <= 12; i++) { float a = (i / 12f - 0.5f) * 1.7f, u = side * cos(a) * q, v = sin(a) * q * 0.9f; pt(i, FACE[3] * u + FACE[6] * v, 0.1f + FACE[7] * v, FACE[5] * u + FACE[8] * v); }
            stroke(m, 13, 0.19f * p * (1 - b * 0.6f), k == 0 ? WHITE : CYAN, 1 - b * b);
        }
        float high = 4.0f * p * ease(e * 3);
        audio(m, 0, -1, 0, 0, -1 + high + 0.3f, 0, FACE[3], 0, FACE[5], 26, 1.1f * p * (1 - 0.6f * e), t, 21, 0.11f * p, WHITE, left);
        ring(m, 0, -0.92f, 0, 0, 1, 0, p * (0.4f + 2.1f * ease(e * 1.4f)), 0.35f * p, DEEP, CYAN, 1 - e);
        for (int k = 0; k < 3; k++) hum(m, 0, -0.45f + 0.75f * k, 0, true, p * (0.8f + 0.15f * sin(t + k)), 0.09f * p, 9, t * 2.3f + k, 0.03f * p, k == 1 ? PALE : CYAN, left * smooth((t - k) / 2));      // the mark: it is still ringing
        m.light(0, 0.1f, 0, 1.4f * p, CYAN, 1 - clamp(e * 4));
    }
    private static final float[] FACE = new float[10];

    /** Resonant Shatter: the mark rings higher and higher, the air round the foe shakes into rings, and it all breaks into glass. */
    private void shatter(MagicMesh m, float t, float e, float p) {
        float crack = 0.36f, pre = clamp(e / crack), post = clamp((e - crack) / (1 - crack));
        if (e < crack) {
            for (int k = 0; k < 5; k++) {
                float y = -0.9f + 0.85f * k, q = p * (2.3f - 0.75f * pre) * (k == 0 || k == 4 ? 0.7f : 1), jit = 0.16f * p * pre * sin(t * 5.5f + k * 2);
                hum(m, jit, y, -jit, true, q, 0.24f * p * pre, 8, t * 3 + k, 0.11f * p, WHITE, 1);
                hum(m, -jit, y + 0.06f, jit, true, q, 0.24f * p * pre, 8, -t * 3 + k, 0.065f * p, k % 2 == 0 ? BLUE : VIOLET, 1);
            }
            m.light(0, 0.2f, 0, 1.2f * p * pre, CYAN, pre);
        } else {
            m.light(0, 0.2f, 0, 2.2f * p, PALE, 1 - clamp(post * 3));
            for (int i = 0, n = m.some(30, 14); i < n; i++) {                                                                             // the shards
                float x = way(i, n, 0), y = way(i, n, 1) * 0.7f + 0.2f, z = way(i, n, 2), q = p * (0.6f + (2.2f + 1.1f * rnd(i, 1)) * ease(post)), s = p * (0.55f + 0.4f * rnd(i, 2)) * (1 - smooth((post - 0.55f) / 0.45f));
                if (s < 0.03f) continue;
                float tumble = t * 0.5f + i, ax = x + 0.7f * sin(tumble), ay = y + 0.7f * cos(tumble * 1.3f), az = z + 0.5f * cos(tumble), l = s / len(ax, ay, az);
                point3(m, x * q, 0.2f + y * q - 1.4f * p * post * post, z * q, ax * l, ay * l, az * l, s * 0.3f, 0, 0.34f, 0.3f, 3, tumble, BLUE, i % 3 == 0 ? WHITE : PALE, 1);
            }
            for (int i = 0; i < 7; i++) { float a = i * TAU / 7 + 0.3f, q = p * (0.3f + 3.2f * ease(post * 1.4f)); arc(m, 0, 0.2f, 0, cos(a) * q, 0.2f + (i % 2 == 0 ? 1.8f : -0.6f) * p * ease(post), sin(a) * q, 7, 0.4f * p, 0.06f * p, i * 13, 1, 1 - smooth(post * 1.7f), DEEP, CYAN, WHITE); }
            ring(m, 0, -0.92f, 0, 0, 1, 0, p * (0.5f + 2.6f * ease(post)), 0.4f * p, DEEP, CYAN, 1 - post);
        }
    }

    /** Sonic Boom: the air round him breaks: a collar of vapour, two thick rings racing out through the ground, torn earth after them. */
    private void boom(MagicMesh m, float t, float e, float p) {
        float left = 1 - smooth((e - 0.55f) / 0.45f), k = ease(e * 1.25f), R = 8.4f * p;
        if (e < 0.34f) {                                                                                                                  // the collar
            float c = e / 0.34f, s = p * (1.0f + 1.5f * ease(c)), w = 0.7f * (1 - c * c);
            m.ring(1.5f * p, s * 0.55f, alpha(WHITE, 0)); m.ring(0.95f * p, s * 0.85f, alpha(PALE, 0.4f * w)); m.ring(0.2f * p, s * 1.1f, alpha(CYAN, 0.5f * w)); m.ring(-0.5f, s * 1.35f, alpha(WHITE, 0.75f * w)); m.ring(-0.7f, s * 1.45f, alpha(DEEP, 0));
            m.turned(SOFT, false, 0, 0, 0, 0, 1, 0, 30, 0, 0, 0.5f, 0.5f, 0, RIM);
        }
        for (int o = 0; o < 3; o++) {
            float b = clamp(e * 1.55f - 0.14f * o); if (b <= 0 || b >= 1) continue;
            float q = R * (1 - 0.13f * o) * ease(b) + 1.2f * p, w = 1 - smooth((b - 0.5f) / 0.5f);
            ring(m, 0, -0.55f + 0.2f * o, 0, 0, 1, 0, q, (1.4f - 0.35f * o) * p, o == 0 ? INK : DEEP, o == 1 ? PALE : CYAN, w);
            if (o < 2) hum(m, 0, -0.35f + 0.55f * o, 0, true, q * 0.97f, 0.3f * p * (1 - b), 18, t * 1.4f + o * 3, 0.09f * p, o == 0 ? WHITE : CYAN, w);
        }
        for (int i = 0, n = m.some(36, 16); i < n; i++) { float a = TAU * i / n + 0.2f * rnd(i, 1), q = R * k * (0.82f + 0.2f * rnd(i, 3)) + p; m.sprite(CLOUD, false, cos(a) * q, -0.5f + 0.9f * e * rnd(i, 2), sin(a) * q, p * (0.6f + 0.9f * e), a + e, alpha(i % 3 == 0 ? blend(CYAN, PALE, 0.5f) : PALE, 0.55f * left * smooth(e * 8))); }
        for (int i = 0, n = m.some(18, 8); i < n; i++) {
            float a = TAU * (i + 0.4f * rnd(i, 7)) / n, q = R * 0.82f * ease(e * 1.2f) * (0.55f + 0.45f * rnd(i, 8)) + p, hop = sin(PI * clamp(e * 1.15f)) * (1.0f + 1.4f * rnd(i, 9)) * p;
            clod(m, cos(a) * q, -0.95f + hop, sin(a) * q, (0.2f + 0.2f * rnd(i, 10)) * p * left, t * 0.35f + i);
        }
        for (int i = 0; i < 10; i++) { float a = TAU * i / 10 + 0.15f; audio(m, cos(a) * R * 0.3f * k, -0.93f, sin(a) * R * 0.3f * k, cos(a) * (R * k + p), -0.93f, sin(a) * (R * k + p), -sin(a), 0, cos(a), 12, 0.4f * p, 0, i, 0.06f * p, BLUE, left * smooth(e * 6)); }
    }

    /** The two stacks come down: the ground jumps under each and their mouths bark forward once. The stacks themselves are the props. */
    private void speakers(MagicMesh m, float t, float e) {
        float left = 1 - smooth((e - 0.6f) / 0.4f);
        for (int side = -1; side <= 1; side += 2) {
            float x = 0.6f, z = 2.3f * side;
            ring(m, x, -0.9f, z, 0, 1, 0, 0.5f + 1.8f * ease(e * 1.3f), 0.32f, DEEP, CYAN, 1 - e);
            for (int h = 0; h < 2; h++) {
                float y = h == 0 ? -0.15f : 1.0f;
                for (int k = 0; k < 2; k++) { float b = clamp(e * 1.9f - 0.3f * k - 0.1f * h); if (b <= 0 || b >= 1) continue; ring(m, x + 0.5f + 2.2f * ease(b), y, z, 1, 0, 0, 0.25f + 0.85f * ease(b), 0.2f * (1 - 0.5f * b), DEEP, k == 0 ? PALE : CYAN, 1 - b * b); if (k == 0) hum(m, x + 0.5f + 2.2f * ease(b), y, z, false, 0.25f + 0.85f * ease(b), 0.08f * (1 - b), 5, t * 2, 0.04f, WHITE, 1 - b); }
            }
            for (int i = 0; i < 4; i++) { float a = i * TAU / 4 + side; float q = 0.85f + 0.5f * ease(e); column(m, x + cos(a) * q, -1, z + sin(a) * q, 0.11f * left, (0.3f + 0.8f * (float) Math.abs(sin(t * 0.9f + i * 1.7f))) * left, a); }
            for (int i = 0; i < 6; i++) { float a = i * TAU / 6; m.sprite(CLOUD, false, x + cos(a) * (0.7f + 1.1f * ease(e)), -0.8f, z + sin(a) * (0.7f + 1.1f * ease(e)), 0.3f + 0.25f * e, i, alpha(PALE, 0.55f * left)); }
        }
        audio(m, 0.1f, -0.9f, -2.3f, 0.1f, -0.9f, 2.3f, 1, 0, 0, 30, 0.6f, t, 5, 0.045f, CYAN, left);                                     // the two are wired
    }

    /** Where Mach Step ends: the air catches up in one low ring and a skid of dust. */
    private void arrive(MagicMesh m, float e, float p) {
        for (int k = 0; k < 3; k++) { float b = clamp(e * 1.8f - 0.2f * k); if (b > 0 && b < 1) ring(m, 0, -0.7f + 2.2f * ease(b), 0, 0, 1, 0, p * (1.5f - 0.6f * b), 0.22f * p, DEEP, k == 0 ? PALE : CYAN, 1 - b * b); }
        ring(m, 0, -0.9f, 0, 0, 1, 0, p * (0.6f + 2.4f * ease(e)), 0.4f * p, DEEP, PALE, 1 - e);
        hum(m, 0, -0.55f, 0, true, p * (0.9f + 1.5f * ease(e)), 0.14f * p * (1 - e), 10, e * 14, 0.05f * p, CYAN, 1 - e);
        for (int i = 0, n = m.some(14, 7); i < n; i++) { float a = TAU * i / n, q = p * (0.8f + 1.9f * ease(e)); m.sprite(CLOUD, false, cos(a) * q, -0.75f, sin(a) * q, p * (0.3f + 0.3f * e), a, alpha(PALE, 0.65f * (1 - e))); }
    }

    /** The struck fork drives into the ground where it lands and hums itself quiet. */
    private void forkHit(MagicMesh m, float t, float e, float p) {
        float left = 1 - smooth((e - 0.7f) / 0.3f), s = 0.1f * p * smooth(left * 1.4f), shake = sin(t * 4.2f) * (1 - e), drop = 1 - ease(t / 3);
        if (s > 0.005f) { PaintFigure.rest(); PaintFigure.bend(1, 0, 0, 0.14f * shake); PaintFigure.bend(2, 0, 0, -0.14f * shake); TFORK.draw(m, 0, -1 + 17 * s + 1.5f * drop, 0, s, (float) Math.atan2(m.eye(0), m.eye(2)), 0, -99, 99, 0.1f, 0xFFFFFFFF); }
        for (int k = 0; k < 4; k++) {
            float b = clamp((t - 2 - 2.2f * k) / 9); if (b <= 0 || b >= 1) continue;
            float q = p * (1.0f + 2.6f * ease(b)), mode = (k % 2 == 0 ? 0.28f : -0.28f) * (1 - b);
            for (int i = 0; i <= 28; i++) { float a = TAU * i / 28; pt(i, cos(a) * q * (1 + mode), -0.6f + 0.25f * k, sin(a) * q * (1 - mode)); }
            stroke(m, 29, 0.13f * p * (1 - b * 0.6f), k % 2 == 0 ? WHITE : CYAN, 1 - b * b);
        }
        for (int side = -1; side <= 1; side += 2) { m.facing(0, 0, 0, FACE); float u = side * 1.6f * p; audio(m, FACE[3] * u, -0.6f, FACE[5] * u, FACE[3] * u, 3.4f * p * ease(e * 2.5f), FACE[5] * u, FACE[3], 0, FACE[5], 22, 0.55f * p, t, 9 + side, 0.08f * p, PALE, left); }
        for (int k = 0; k < 3; k++) {                                                                                                // the fork's own shape of ringing: wide, then tall
            float b = clamp((t - 2 - 3 * k) / 10); if (b <= 0 || b >= 1) continue;
            float q = p * (0.8f + 2.4f * ease(b)), mode = (k % 2 == 0 ? 0.3f : -0.3f); m.facing(0, 0, 0, FACE);
            for (int i = 0; i <= 28; i++) { float a = TAU * i / 28, u = cos(a) * q * (1 + mode), v = sin(a) * q * (1 - mode); pt(i, FACE[3] * u + FACE[6] * v, 0.5f + FACE[7] * v, FACE[5] * u + FACE[8] * v); }
            stroke(m, 29, 0.11f * p * (1 - b * 0.6f), k == 1 ? CYAN : PALE, 1 - b * b);
        }
        sparks(m, 0, -0.7f, 0, 2.3f * p, clamp(e * 1.5f), m.some(16, 8), 3, WHITE, BLUE);
        for (int i = 0; i < 6; i++) { float a = i * TAU / 6 + 0.4f, q = p * (0.4f + 1.5f * ease(e * 1.8f)); clod(m, cos(a) * q, -0.95f + 0.9f * p * sin(PI * clamp(e * 1.6f)), sin(a) * q, 0.17f * p * left, t * 0.4f + i); }
    }

    /** Bass Drop: the weight of the note falls on him, the ground is a drum skin: a ring of blocks jumps and runs outward. */
    private void bassDrop(MagicMesh m, float t, float e, float p) {
        float fall = clamp(t / 4), left = 1 - smooth((e - 0.6f) / 0.4f), R = 5.2f * p;
        if (fall < 1) {
            float y = 3.6f - 4.4f * fall * fall;
            for (int k = 0; k < 2; k++) ring(m, 0, y + 0.55f * k, 0, 0, 1, 0, (1.6f - 0.35f * k) * p, 0.55f * p, NIGHT, k == 0 ? VIOLET : INDIGO, 1);
        }
        float hit = clamp((t - 3.5f) / Math.max(1, 0.7f * 24)); if (t < 3.5f) return;
        m.ring(0, 0.01f, alpha(NIGHT, 0.5f * left)); m.ring(0, R * 0.7f * ease(hit * 1.5f), alpha(INDIGO, 0.45f * left)); m.ring(0, R * ease(hit * 1.5f) + 0.2f, alpha(NIGHT, 0));
        m.turned(SOFT, false, 0, -0.95f, 0, 0, 1, 0, 32, 0, 0, 0.5f, 0.5f, 0, EVEN);
        for (int row = 0; row < 3; row++) {
            float b = clamp(hit * 1.5f - 0.16f * row); if (b <= 0 || b >= 1) continue;
            float q = (1.5f + (R - 1.5f) * ease(b)) * (1 - 0.06f * row); int n = m.some(30 - 5 * row, 12);
            for (int i = 0; i < n; i++) {
                float a = TAU * (i + 0.5f * row) / n, beat = 0.45f + 0.55f * rnd(i + row * 40, 2);
                column(m, cos(a) * q, -1, sin(a) * q, 0.17f * p * (1 - 0.3f * b), 2.0f * p * beat * sin(PI * Math.min(1, b * 1.15f)) * (1 - 0.25f * row), a);
            }
            ring(m, 0, -0.85f, 0, 0, 1, 0, q + 0.5f * p, 0.5f * p, NIGHT, row == 0 ? LILAC : VIOLET, 1 - b);
        }
        for (int i = 0, n = m.some(16, 8); i < n; i++) {
            float a = TAU * (i + rnd(i, 4)) / n, q = (1.2f + 2.8f * ease(hit * 1.3f) * (0.5f + 0.5f * rnd(i, 5))) * p, hop = sin(PI * clamp(hit * 1.5f)) * (0.6f + 1.1f * rnd(i, 6)) * p;
            clod(m, cos(a) * q, -0.95f + hop, sin(a) * q, (0.13f + 0.13f * rnd(i, 7)) * left, t * 0.4f + i);
        }
        for (int i = 0; i < 9; i++) { float a = TAU * i / 9 + 0.3f, q = R * ease(hit * 1.6f); audio(m, cos(a) * 0.8f, -0.92f, sin(a) * 0.8f, cos(a) * q, -0.92f, sin(a) * q, -sin(a), 0, cos(a), 10, 0.4f * p, 0, i + 50, 0.05f * p, INDIGO, left); }
    }
}
