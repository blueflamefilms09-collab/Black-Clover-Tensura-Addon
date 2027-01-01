package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;
import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Butoh Magic, one drawing for each spell: the temple's sword dance. Water-blue silk that shines like a soap film along its edges, temple things in blocks, and the Sea God himself. */
final class ButohSpells extends MagicArt {
    private static final String[] PAGES = {"butoh_strike", "butoh_flowing_blade", "butoh_rhythm_wave", "butoh_sea_god_slash", "butoh_ebb_step", "butoh_trance_dance", "butoh_tidal_veil", "butoh_undertow",
        "butoh_metronome_field", "butoh_sea_god_descent", "butoh_seabed_hymn", "butoh_dance", "butoh_dash_deflect", "butoh_hand_sway", "butoh_heel_stamp", "butoh_mirror_step", "butoh_serpent_arm",
        "butoh_echo_step", "butoh_crescendo"};
    private static final int STRIKE = 0, BLADE = 1, RHYTHM = 2, SLASH = 3, EBB = 4, TRANCE = 5, VEIL = 6, UNDERTOW = 7, METRONOME = 8, DESCENT = 9, HYMN = 10, DANCE = 11, DEFLECT = 12, SWAY = 13, STAMP = 14, MIRROR = 15, SERPENT = 16, ECHO = 17, CRESCENDO = 18;
    private static final int KIT = picture("magic_kit_butoh");
    private static final PaintFigure DANCER = new PaintFigure("butoh_dancer", KIT), HAND = new PaintFigure("butoh_hand", KIT), SWORD = new PaintFigure("butoh_sword", KIT), FOOT = new PaintFigure("butoh_foot", KIT),
        METRO = new PaintFigure("butoh_metronome", KIT), PILLAR = new PaintFigure("butoh_pillar", KIT), GATE = new PaintFigure("butoh_gate", KIT), GOD = new PaintFigure("butoh_god", KIT);
    private static final int WHITE = 0xFFFFFFFF, DEEP = 0xFF0C3A9C, BLUE = 0xFF1878DC, AQUA = 0xFF35C4F4, PALE = 0xFFB8F2FF, VIOLET = 0xFF8C78F0, ROSE = 0xFFF08CD8, GOLD = 0xFFFFDC78, INK = 0xFF101C40, MINT = 0xFF96FFD8;
    private static final int[] FILM = {0xFF66F2FF, 0xFFB08CFF, 0xFFFFA6DC, 0xFFFFE9A0, 0xFFC8FFB0, 0xFF66F2FF};
    private static final float[] A = new float[40], B = new float[40], C = new float[40];
    private static int steps = 22;                                                        // points of the next sweeps

    @Override String[] pages() { return PAGES; }

    // ------------------------------------------------------------------ the shared cloth, water and figures
    private static int film(float f) { f = frac(f) * 5; int i = Math.min(4, (int) f); return blend(FILM[i], FILM[i + 1], smooth(f - i)); }
    private static float out(float e) { e = clamp(e); return 1 - (1 - e) * (1 - e); }

    /** Silk through the first n points of X, Y, Z (half widths W, lying along A, B, C): a water-blue body, soap-film flanks, white hems. */
    private static void silk(MagicMesh m, int n, float hue, int body, float left) {
        if (left < 0.04f || n < 2) return;
        for (int i = 0; i < n; i++) { float f = i / (n - 1f), fade = left * clamp(Math.min(i, n - 1 - i) * 0.45f + 0.1f);
            for (int k = 0; k < 5; k++) { float e = k / 2f - 1; int col = k == 0 || k == 4 ? blend(film(hue + f * 0.8f), WHITE, 0.55f) : k == 2 ? body : blend(body, film(hue + f * 0.8f + e * 0.2f), 0.55f);
                m.node(X[i] + A[i] * W[i] * e, Y[i] + B[i] * W[i] * e, Z[i] + C[i] * W[i] * e, 0.5f, 0.5f, alpha(col, fade * (k == 2 ? 0.80f : 0.94f))); } }
        m.net(SOFT, false, 5);
        if (m.some(100, 20) > 40) for (int k = -1; k < 2; k += 2) { for (int i = 0; i < n; i++) m.point(X[i] + A[i] * W[i] * k, Y[i] + B[i] * W[i] * k, Z[i] + C[i] * W[i] * k, 0.07f * W[i] + 0.014f, alpha(WHITE, left * clamp(Math.min(i, n - 1 - i) * 0.45f + 0.1f))); m.ribbon(SOFT, false, 1, 0); }
    }

    /** A sweep of silk on the circle round c in the plane of u and v, from angle a0 to a1; its width lies outwards, lifted a little. */
    private static void sweep(MagicMesh m, float cx, float cy, float cz, float ux, float uy, float uz, float vx, float vy, float vz, float r, float a0, float a1, float wide, float lift, float hue, int body, float left) {
        if (left < 0.04f || Math.abs(a1 - a0) < 0.03f) return; int n = m.some(steps, Math.min(steps, 12));
        for (int i = 0; i < n; i++) { float f = i / (n - 1f), a = mix(a0, a1, f), c = cos(a), s = sin(a), dx = ux * c + vx * s, dy = uy * c + vy * s, dz = uz * c + vz * s;
            X[i] = cx + dx * r; Y[i] = cy + dy * r; Z[i] = cz + dz * r; W[i] = wide * sin(PI * clamp(0.04f + 0.82f * f)); A[i] = dx * (1 - lift); B[i] = dy * (1 - lift) + lift; C[i] = dz * (1 - lift); }
        silk(m, n, hue, body, left);
    }

    /** A flat ring lying on the ground. */
    private static void ring(MagicMesh m, float x, float y, float z, float r, float wide, int col, float left) {
        if (r < 0.05f || left < 0.03f) return; int n = m.some(30, 14);
        for (int k = 0; k < 3; k++) { float q = Math.max(0.01f, r + (k - 1) * wide); for (int i = 0; i <= n; i++) { float a = TAU * (i % n) / n; m.node(x + cos(a) * q, y, z + sin(a) * q, 0.5f, 0.5f, alpha(k == 1 ? blend(col, WHITE, 0.3f) : col, k == 1 ? left : 0.15f * left)); } }
        m.net(SOFT, false, n + 1);
    }

    /** A pool on the ground: darker in the middle or at the rim as the two colours say. */
    private static void pool(MagicMesh m, float x, float y, float z, float r, int mid, int rim, float left) {
        if (r < 0.05f || left < 0.03f) return; int n = r < 0.75f ? 8 : m.some(24, 12);
        for (int k = 0; k < 3; k++) for (int i = 0; i <= n; i++) { float a = TAU * (i % n) / n, q = r * (k == 0 ? 0.02f : k == 1 ? 0.72f : 1); m.node(x + cos(a) * q, y, z + sin(a) * q, 0.5f, 0.5f, alpha(k == 2 ? rim : blend(mid, rim, k * 0.35f), left * (k == 2 ? 0.9f : 0.7f))); }
        m.net(SOFT, false, n + 1);
    }

    /** A round wall of water on the circle r: its foot dark, its crest foaming; {@code wave} shapes the crest into {@code peaks} points. */
    private static void wall(MagicMesh m, float r, float high, float wave, int peaks, float phase, int low, int top, float left) {
        if (r < 0.1f || left < 0.04f || high < 0.02f) return; int n = m.some(peaks * 4, peaks * 2);
        for (int k = 0; k < 3; k++) for (int i = 0; i <= n; i++) { float a = TAU * (i % n) / n, z = Math.abs(frac((i % n) * (float) peaks / n + phase) * 2 - 1), h = high * (1 - wave + wave * z), q = r + (k - 1) * 0.12f * high;
                m.node(cos(a) * q, 0.02f + h * k / 2f, sin(a) * q, 0.5f, 0.5f, alpha(k == 0 ? low : k == 1 ? blend(low, top, 0.6f) : top, left * (k == 0 ? 0.55f : k == 1 ? 0.62f : 0.95f))); }
        m.net(SOFT, false, n + 1);
        if (m.some(100, 20) > 40) { for (int i = 0; i <= 64 && i <= n; i++) { float a = TAU * (i % n) / n, z = Math.abs(frac((i % n) * (float) peaks / n + phase) * 2 - 1), q = r + 0.12f * high; m.point(cos(a) * q, 0.02f + high * (1 - wave + wave * z), sin(a) * q, 0.045f, alpha(WHITE, left)); } m.ribbon(SOFT, false, 1, 0); }
    }

    /** One drop of water, drawn out along its flight. */
    private static void drop(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float r, float left) {
        if (left < 0.04f || r < 0.01f) return; m.streak(SOFT, false, x - dx, y - dy, z - dz, dx, dy, dz, r * 1.3f, alpha(BLUE, 0), alpha(AQUA, left)); m.sprite(SOFT, false, x, y, z, r * 1.8f, 0, alpha(PALE, left)); m.sprite(SOFT, true, x, y, z, r, 0, alpha(WHITE, left));
    }

    /** Drops thrown up from a place: out to {@code reach}, up to {@code rise}, over e 0..1. */
    private static void splash(MagicMesh m, float x, float y, float z, float reach, float rise, float e, int many, int salt, float size) {
        if (e <= 0 || e >= 1) return;
        for (int i = 0, n = m.some(many, many / 3); i < n; i++) { float a = i * 2.39996f + salt, d = reach * (0.45f + 0.55f * rnd(i, salt)), h = rise * (0.35f + 0.65f * rnd(i, salt + 3)), o = out(e), px = x + cos(a) * d * o, pz = z + sin(a) * d * o, py = y + h * 4 * e * (1 - e);
            drop(m, px, py, pz, cos(a) * d * 0.14f * (1 - e), h * 0.5f * (1 - 2 * e) * 0.4f, sin(a) * d * 0.14f * (1 - e), size * (0.6f + 0.7f * rnd(i, salt + 7)), 1 - smooth((e - 0.65f) / 0.35f)); }
    }

    /** The temple dancer in a moment of the dance: {@code pose} turns him through it. */
    private static void dancer(MagicMesh m, float x, float y, float z, float size, float yaw, float pose, int tone, float from, float to) {
        float a = sin(pose), b = cos(pose); PaintFigure.rest();
        PaintFigure.bend(1, 0.12f * b, 0.45f * a, 0.10f * a); PaintFigure.bend(2, 0.10f, -0.35f * a, 0.18f * b);
        PaintFigure.bend(3, -0.3f - 0.9f * clamp(b), 0, -1.45f - 0.85f * a); PaintFigure.bend(4, -0.5f - 0.9f * clamp(-b), 0, 1.15f - 0.8f * a);
        PaintFigure.bend(5, 0.2f - 0.75f * clamp(a), 0, -0.12f); PaintFigure.bend(6, -0.2f - 0.75f * clamp(-a), 0, 0.12f); PaintFigure.bend(7, 0.4f + 0.3f * b, 0.3f * a, 0);
        DANCER.draw(m, x, y, z, size, yaw, 0, from, to, 0.25f, tone);
    }

    /** A treasure blade at x, y, z pointing along the direction d. */
    private static void blade(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float size, float left) {
        float h = (float) Math.sqrt(dx * dx + dz * dz); PaintFigure.rest(); SWORD.draw(m, x, y, z, size, (float) Math.atan2(dx, dz), (float) -Math.atan2(dy, h), -99, 99, 0.1f, alpha(WHITE, left));
    }

    // ------------------------------------------------------------------ casts
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        switch (spell) {
            case STRIKE: strike(m, t, dur, len, p); return true;
            case BLADE: flowingBlade(m, t, dur, len, p); return true;
            case SLASH: seaGodSlash(m, t, dur, len, p); return true;
            case EBB: ebb(m, t, dur, len, p); return true;
            case DEFLECT: deflect(m, t, dur, len, p); return true;
            case SWAY: sway(m, t, dur, len, p); return true;
            case MIRROR: { int q = m.quads(); mirrorStep(m, t, dur, len, p); OwnEye.ahead(m, q, len, 7 - len); return true; }      // the glass stands 5.5 blocks before who stepped through it
            case SERPENT: serpentArm(m, t, dur, len, p); return true;
            default: return false;
        }
    }

    /** Dance Strike: a great hand of water is thrown out from the shoulder and flies, two sleeves winding after it through hoops of pushed air. */
    private void strike(MagicMesh m, float t, float dur, float len, float p) {
        float k = p / 0.9f, go = clamp(t / (dur - 1.5f)), front = 3.0f + (len - 3.0f) * go * (0.6f + 0.4f * go), left = 1 - smooth((t - dur + 3) / 3), side = 0.6f + 1.1f * (1 - smooth(t / 7)), grow = out((t + 1) / 4);
        float wind = clamp(t / 4), gone = 1 - smooth((t - 4) / 4);                                     // the turn of the wrist round the caster
        sweep(m, 1.9f, -0.15f, 0, 0, 0, 1, 0, 1, 0, 1.9f * k, -0.6f + 4.4f * smooth((t - 3) / 5), 0.2f + 6.0f * out(wind), 0.42f * k, 0, t * 0.05f, BLUE, gone);
        int n = m.some(24, 12);
        for (int s = 0; s < 2; s++) { for (int i = 0; i < n; i++) { float f = i / (n - 1f), x = mix(Math.max(1.9f, front - 8), front - 0.2f, f), a = s * PI + x * 0.75f - t * 0.5f, q = k * (1.05f - 0.55f * f * f);
                X[i] = x; Y[i] = cos(a) * q * 0.8f - 0.1f; Z[i] = sin(a) * q + side * f; W[i] = 0.48f * k * sin(PI * clamp(0.05f + 0.85f * f)); A[i] = 0; B[i] = -sin(a); C[i] = cos(a); } silk(m, n, 0.1f + s * 0.45f, s == 0 ? BLUE : AQUA, left); }
        sweep(m, front - 1.5f, -0.1f, side, 1, 0, 0, 0, 0, 1, 2.1f * k * grow, -1.45f, 1.45f, 0.75f * k, 0.8f, 0.55f + t * 0.03f, BLUE, left * smooth((t - 1) / 3));
        float size = 0.092f * k * grow;
        PaintFigure.rest(); PaintFigure.bend(1, 0.12f, 0, 0); PaintFigure.bend(2, 0, 0, 0.35f);
        HAND.draw(m, front, -13 * size - 0.1f, side, size, PI / 2, 0.22f, -99, 99, 0.1f, alpha(WHITE, left));
        m.wave(front + 0.55f * k, 0, side, 1, 0, 0, 1.45f * k, 0.25f + 0.35f * frac(t * 0.18f), alpha(PALE, 0.7f * left));
        m.halo(front, 0, side, 0.6f, 1.6f * k, alpha(AQUA, 0.55f * left));
        for (int i = 0, c = m.some(4, 2); i < c; i++) { float at = 3 + (len - 4) * i / c, e = clamp((front - at) / 11); if (front <= at || e >= 1) continue; steps = 16; sweep(m, at, 0, 0, 0, 1, 0, 0, 0, 1, k * (1.5f + 1.3f * out(e)), i * 1.7f + e * 2, i * 1.7f + e * 2 + 5.6f, 0.28f * k * (1 - 0.6f * e), 0, i / 4f, i % 2 == 0 ? AQUA : BLUE, left * (1 - e * e)); steps = 22; }
        for (int i = 0, c = m.some(12, 4); i < c; i++) { float f = (i + 0.5f) / c, e = (t - dur * 0.75f * f) / 8; if (e <= 0 || e >= 1) continue; drop(m, len * f, (rnd(i, 2) - 0.5f) * 1.6f * k - e * e, (rnd(i, 3) - 0.5f) * 2.2f * k, 0.25f, 0.1f * e, 0, 0.09f * k, 1 - e); }
    }

    /** Flowing Water Blade: the dancer turns and a blade turns with him; a low-to-high arc from the right, then a second one back the other way. */
    private void flowingBlade(MagicMesh m, float t, float dur, float len, float p) {
        for (int s = 0; s < 2; s++) {
            float u = (t - s * 8) / (dur - 8); if (u <= 0 || u >= 1) continue;
            float head = out(u / 0.45f), tail = smooth((u - 0.32f) / 0.66f), way = s == 0 ? -1 : 1, from = s == 0 ? 1.75f : -1.75f, to = -from, a1 = mix(from, to, head), a0 = mix(from, to, tail), left = 1 - smooth((u - 0.7f) / 0.3f);
            float vy = s == 0 ? 0.34f : -0.30f, vz = (float) Math.sqrt(1 - vy * vy), r = len * (s == 0 ? 0.80f : 0.92f), cy = s == 0 ? -0.55f : 0.05f;
            sweep(m, 0, cy, 0, 1, 0, 0, 0, vy, vz, r, a0, a1, 1.45f, 0.58f, s * 0.35f, s == 0 ? BLUE : AQUA, left);
            sweep(m, 0, cy - 0.15f, 0, 1, 0, 0, 0, vy, vz, r * 0.66f, mix(from, to, smooth((u - 0.12f) / 0.6f)), mix(from, to, out(u / 0.55f)), 0.8f, 0.6f, 0.2f + s * 0.35f, DEEP, left);
            float c = cos(a1), d = sin(a1), dx = c, dy = vy * d, dz = vz * d;
            blade(m, dx * (r - 0.7f), cy + dy * (r - 0.7f), dz * (r - 0.7f), dx + way * d * 0.35f, dy - way * vy * c * 0.35f, dz - way * vz * c * 0.35f, 0.06f, left);
            for (int i = 0, n = m.some(14, 6); i < n; i++) { float f = (i + 0.5f) / n, a = mix(from, to, f), born = f * 0.4f, e = (u - born) / 0.55f; if (a0 * way > a * way + 2 || e <= 0 || e >= 1 || mix(from, to, head) * way < a * way) continue; float q = r + 0.2f + 1.1f * e, x = cos(a) * q, z = vz * sin(a) * q; drop(m, x, cy + vy * sin(a) * q + 0.7f * e - 1.6f * e * e, z, cos(a) * 0.3f, 0.1f, sin(a) * 0.3f, 0.08f, 1 - e); }
        }
    }

    /** A flying crescent: its horns lie along the roll, it bulges forward, and it is broad to the eye behind it. */
    private static void moon(MagicMesh m, float x, float y, float z, float r, float roll, float wide, float hue, int body, float left) {
        float cr = cos(roll), sr = sin(roll); int n = m.some(18, 10);
        for (int i = 0; i < n; i++) { float f = i / (n - 1f), a = mix(-1.45f, 1.45f, f), q = sin(a) * r, bow = cos(a) * r * 0.75f;
            X[i] = x + bow - r * 0.5f; Y[i] = y + cr * q + sr * (1 - cos(a)) * r * 0.25f; Z[i] = z + sr * q - cr * (1 - cos(a)) * r * 0.25f; W[i] = wide * sin(PI * clamp(0.03f + 0.94f * f)); A[i] = 0.55f; B[i] = -sr * 0.84f; C[i] = cr * 0.84f; }
        silk(m, n, hue, body, left);
    }

    /** Union Magic, Sea God Slash: two great treasure blades wreathed in the song's aura cut down on both sides, and three crescents of the sea fly off in a fan. */
    private void seaGodSlash(MagicMesh m, float t, float dur, float len, float p) {
        float left = 1 - smooth((t - dur + 4) / 4), chop = smooth((t - 1) / 5), held = 1 - smooth((t - 11) / 5);
        for (int s = -1; s < 2; s += 2) { if (held < 0.05f) break;
            float z = s * (1.95f - 0.5f * chop), el = 1.25f - 1.65f * chop, x = 0.55f + 0.8f * chop, y = 0.15f - 0.35f * chop, dx = cos(el), dy = sin(el), dz = -s * 0.22f * chop + s * 0.1f;
            blade(m, x, y, z, dx, dy, dz, 0.064f, held);
            sweep(m, x + 0.2f, y - 0.2f, z + s * 0.1f, 1, 0, 0, 0, 1, 0, 2.3f, 1.55f, el, 0.62f, 0, 0.1f + 0.3f * s, s < 0 ? VIOLET : AQUA, held);   // the cut it leaves
            int n = m.some(16, 8);
            for (int w = 0; w < 2; w++) { for (int i = 0; i < n; i++) { float f = i / (n - 1f), a = w * PI + f * 8 - t * 0.6f, q = 0.45f * (1 - 0.5f * f), along = 0.3f + 2.4f * f;
                    X[i] = x + dx * along - dy * cos(a) * q; Y[i] = y + dy * along + dx * cos(a) * q; Z[i] = z + dz * along + sin(a) * q; W[i] = 0.13f * sin(PI * clamp(0.05f + 0.9f * f)); A[i] = dx; B[i] = dy; C[i] = dz; } silk(m, n, w * 0.5f, PALE, held * 0.85f); }
            m.light(x + dx * 1.2f, y + dy * 1.2f, z, 1.1f, AQUA, 0.6f * held);
        }
        if (t < 9) m.wave(1.6f, -0.2f, 0, 1, 0, 0, 3.4f, t / 9, alpha(PALE, 0.8f));
        for (int k = -1; k < 2; k++) {
            float a = k * 0.21f, d = Math.min(len, 3.2f + 1.8f * Math.max(0, t - 3)), seen = t < 3 ? 0 : left, ca = cos(a), sa = sin(a), roll = k * 0.66f, cr = cos(roll), sr = sin(roll);
            if (seen < 0.04f) continue;
            float cx = ca * d, cz = sa * d + k * 1.3f, grow = out((t - 3) / 5), r = (k == 0 ? 3.7f : 2.8f) * (0.55f + 0.45f * grow);
            moon(m, cx, 0, cz, r, roll, 0.95f * r / 2, 0.3f * k + t * 0.03f, k == 0 ? BLUE : AQUA, seen);
            moon(m, cx - ca * 1.1f, 0, cz - sa * 1.1f, r * 0.82f, roll, 0.4f * r / 2, 0.5f + 0.3f * k, DEEP, seen * 0.9f);
            for (int i = 0; i < 2; i++) { float side = i == 0 ? 0.92f : -0.92f, ex = cx - ca * r * 0.6f, ey = cr * r * side, ez = cz - sa * r * 0.6f + sr * r * side; m.streak(STREAK, true, ex - ca * Math.min(6, d - 1), ey, ez - sa * Math.min(6, d - 1), ca * Math.min(6, d - 1), 0, sa * Math.min(6, d - 1), 0.1f, alpha(AQUA, 0), alpha(WHITE, 0.8f * seen)); }
        }
        for (int i = 0, c = m.some(8, 3); i < c; i++) { float born = i * 1.6f, e = (t - born) / 11; if (e <= 0 || e >= 1) continue; float x = 1.5f + born * 1.3f, z = (i % 2 == 0 ? 1 : -1) * (1.6f + 0.9f * rnd(i, 1)), y = -0.2f + 1.6f * e + 0.5f * rnd(i, 2); int col = alpha(i % 3 == 0 ? GOLD : i % 3 == 1 ? PALE : ROSE, 1 - e * e);
            m.sprite(SOFT, false, x, y, z, 0.17f, 0, col); m.streak(SOFT, false, x, y, z + 0.12f, 0, 0.55f, 0, 0.045f, col, col); m.streak(SOFT, false, x, y + 0.55f, z + 0.12f, 0, -0.18f, 0.26f, 0.045f, col, col); }   // the notes of the song
    }

    /** Ebb Step: the tide draws back with the dancer: a low sheet of water rushes along the way he went, a curling lip at its head. */
    private void ebb(MagicMesh m, float t, float dur, float len, float p) {
        float head = len * out(t / (dur * 0.5f)), tail = len * smooth((t - dur * 0.25f) / (dur * 0.7f)), left = 1 - smooth((t - dur + 5) / 5), y = -0.95f; int n = m.some(16, 8);
        if (head - tail > 0.15f) {
            for (int i = 0; i < n; i++) { float f = i / (n - 1f), x = mix(tail, head, f), w = 2.0f * (0.45f + 0.55f * f);
                for (int k = 0; k < 5; k++) { float e = k / 2f - 1; m.node(x - 0.35f * e * e, y + 0.04f + (1 - e * e) * 0.22f * f + 0.06f * sin(x * 3 + t * 0.6f + e * 2), e * w, 0.5f, 0.5f, alpha(k == 0 || k == 4 ? PALE : k == 2 ? DEEP : BLUE, left * (0.15f + 0.75f * f))); } }
            m.net(SOFT, false, 5);
            for (int i = 0; i < 9; i++) { float a = -PI / 2 + PI * i / 8f, c = cos(a), s = sin(a); for (int k = 0; k < 4; k++) { float g = k / 3f * 3.6f, h = 1.35f * (0.4f + 0.6f * c) * (1 - 0.5f * smooth(t / dur)); m.node(head + 0.55f * c - h * 0.55f * (1 - cos(g)) , y + 0.05f + h * 0.6f * sin(g * 0.8f) + h * 0.25f * k / 3f, s * 2.25f, 0.5f, 0.5f, alpha(k == 0 ? DEEP : k == 3 ? WHITE : AQUA, left * (k == 0 ? 0.5f : 0.95f))); } }
            m.net(SOFT, false, 4);
        }
        for (int s = -1; s < 2; s += 2) { for (int i = 0; i < n; i++) { float f = i / (n - 1f), x = mix(tail, head, f); X[i] = x; Y[i] = -0.35f + 0.35f * sin(x * 1.3f - t * 0.4f + s); Z[i] = s * (1.9f + 0.3f * sin(x * 0.9f + t * 0.3f)); W[i] = 0.45f * sin(PI * clamp(0.05f + 0.9f * f)); A[i] = 0; B[i] = 1; C[i] = 0; } if (head - tail > 0.3f) silk(m, n, 0.3f + 0.2f * s, AQUA, left); }
        for (int i = 0, c = m.some(14, 5); i < c; i++) { float f = (i + 0.5f) / c, e = (t - dur * 0.45f * f) / 9; if (e <= 0 || e >= 1) continue; drop(m, len * f - 0.8f * e, y + 1.5f * e * (1 - e) * (1 + rnd(i, 1)), (rnd(i, 2) - 0.5f) * 3, -0.3f, 0.12f * (1 - 2 * e), 0, 0.09f, 1 - e * e); }
    }

    /** Deflect Dash: the twin blades cross along the way, and at its end a wheel of water crescents whirls round him for the twelve ticks that turn arrows back. */
    private void deflect(MagicMesh m, float t, float dur, float len, float p) {
        float go = out(t / 4), fade = 1 - smooth((t - 5) / 5), y = -0.3f, left = 1 - smooth((t - dur + 4) / 4);
        int n = m.some(18, 10);
        for (int s = -1; s < 2; s += 2) { for (int i = 0; i < n; i++) { float f = i / (n - 1f), x = mix(0, len * go, f); X[i] = x; Z[i] = s * 2.0f * cos(f * PI * go); Y[i] = y + s * 0.8f * cos(f * PI) + 0.1f; W[i] = 0.75f * sin(PI * clamp(0.05f + 0.9f * f)); A[i] = 0; B[i] = 0.7f; C[i] = s * 0.7f; } silk(m, n, 0.2f + 0.3f * s, s < 0 ? BLUE : AQUA, fade); }
        for (int i = 0, c = m.some(10, 4); i < c; i++) { float a = i * 2.4f, q = 0.5f + 1.2f * rnd(i, 1), x = len * go * rnd(i, 2); m.streak(STREAK, true, x - 2.2f, y + sin(a) * q * 0.7f, cos(a) * q, 2.2f, 0, 0, 0.045f, alpha(AQUA, 0), alpha(WHITE, 0.9f * fade)); }
        float g = smooth((t - 1.5f) / 2.5f) * left; if (g < 0.04f) return;
        float spin = t * 0.75f, r = 2.3f * (0.6f + 0.4f * out((t - 1.5f) / 4));
        for (int k = 0; k < 3; k++) { float a0 = spin + k * TAU / 3; sweep(m, len, y, 0, 1, 0, 0, 0, 0.3f, 0.954f, r, a0, a0 + 1.75f, 0.75f, 0.6f, k * 0.33f, k == 1 ? BLUE : AQUA, g); }
        for (int k = 0; k < 2; k++) { float a = spin * 1.0f + k * PI + 1.75f, c = cos(a), s = sin(a); blade(m, len + c * r, y + 0.3f * s * r + 0.1f, s * r * 0.954f, -s, 0.1f, c, 0.048f, g); }
        ring(m, len, -0.95f, 0, r * 1.1f, 0.14f, AQUA, g);
        m.shell(SOFT, false, len, y, 0, r * 0.95f, spin, alpha(PALE, 0.32f * g), RIM);
    }

    /** Swaying Hand: a great hand of water drawn across the air in one slow arc, and the water fans out from it over the whole cone. */
    private void sway(MagicMesh m, float t, float dur, float len, float p) {
        float u = clamp(t / (dur * 0.72f)), head = smooth(u * 0.95f + 0.05f), tail = smooth((t - dur * 0.45f) / (dur * 0.5f)), a1 = mix(1.3f, -1.3f, head), a0 = mix(1.3f, -1.3f, tail), left = 1 - smooth((t - dur + 5) / 5), y = -0.35f;
        int n = m.some(20, 10);
        if (Math.abs(a1 - a0) > 0.05f) {                                            // the fan of water left behind the hand
            for (int i = 0; i < n; i++) { float f = i / (n - 1f), a = mix(a0, a1, f), c = cos(a), s = sin(a);
                for (int k = 0; k < 5; k++) { float g = k / 4f, q = mix(1.9f, len, g), wave = 0.28f * sin(g * 12 - t * 1.1f) * g; m.node(c * q, y - 0.35f * g + wave + 0.25f * sin(f * 9 + t * 0.4f) * g, s * q, 0.5f, 0.5f, alpha(k == 4 ? WHITE : k == 2 ? PALE : k == 0 ? DEEP : BLUE, left * (0.4f + 0.55f * f) * (k == 0 ? 0.55f : 0.95f))); } }
            m.net(SOFT, false, 5);
        }
        sweep(m, 0, 0.15f, 0, 1, 0, 0, 0, 0, 1, 2.9f, a0, a1, 0.5f, 0.75f, 0.15f, AQUA, left);
        sweep(m, 0, -0.45f, 0, 1, 0, 0, 0, 0, 1, len, mix(1.3f, -1.3f, smooth((u - 0.1f) * 1.1f) * 0.2f + tail * 0.8f), mix(1.3f, -1.3f, head * 0.96f), 0.42f, 0.55f, 0.55f, BLUE, left);
        float c = cos(a1), s = sin(a1), size = 0.063f * out(t / 3);
        PaintFigure.rest(); PaintFigure.bend(1, 0.25f + 0.25f * sin(u * PI), 0, 0); PaintFigure.bend(3, 0.3f * sin(u * 5), 0, 0); PaintFigure.bend(2, 0, 0, 0.3f * sin(u * PI));
        HAND.draw(m, c * 3.0f, y - 8 * size, s * 3.0f, size, (float) Math.atan2(c, s), 0.2f, -99, 99, 0.1f, alpha(WHITE, 1 - smooth((t - dur * 0.7f) / (dur * 0.25f))));
        for (int i = 0, k = m.some(14, 6); i < k; i++) { float f = (i + 0.5f) / k, a = mix(1.3f, -1.3f, f), e = (t - dur * 0.72f * f) / 8; if (e <= 0 || e >= 1) continue; float q = 3.2f + (len - 2.8f) * out(e); drop(m, cos(a) * q, y + 1.1f * e * (1 - e) * 2 - 0.5f * e, sin(a) * q, cos(a) * 0.35f * (1 - e), 0, sin(a) * 0.35f * (1 - e), 0.11f, 1 - e * e); }
    }

    /** Mirror Step: a tall mirror of still water stands where the foe is; the dancer goes into it and comes out the far side as his own reflection. */
    private void mirrorStep(MagicMesh m, float t, float dur, float len, float p) {
        float at = len - 1.5f, open = out(t / 3), left = 1 - smooth((t - dur + 5) / 5), hw = 2.3f * open, hh = 2.5f * open, cy = 0.8f, hit = dur * 0.35f;
        if (hw > 0.05f && left > 0.03f) {
            float sx = 0.45f, sz = 0.89f;                                          // turned a little, so the glass shows from behind and from the side
            for (int i = 0; i <= 10; i++) { float f = i / 10f * 2 - 1, narrow = f > 0.3f ? (float) Math.sqrt(Math.max(0.02f, 1 - (f - 0.3f) * (f - 0.3f) / 0.49f)) : 1;
                for (int k = 0; k <= 6; k++) { float g = (k / 3f - 1) * narrow, q = (float) Math.sqrt(f * f + g * g), wave = 0.09f * sin(q * 9 - t * 0.9f) * clamp((t - hit) / 3);
                    int facet = (i + k) % 2 == 0 ? blend(PALE, AQUA, clamp(q)) : (k % 3 == 0 ? DEEP : BLUE);
                    m.node(at + sx * g * hw + wave, cy + f * hh, sz * g * hw, 0.5f, 0.5f, alpha(blend(facet, WHITE, clamp(1 - Math.abs(f * 0.8f + g - 0.3f * sin(t * 0.3f)) * 3)), left * 0.8f)); } }
            m.net(SOFT, false, 7);
            for (int i = 0; i < 2; i++) { float f = -0.25f + 0.6f * i, long_ = 0.55f - 0.2f * i; m.streak(SOFT, false, at - sx * hw * 0.6f - 0.06f, cy + f * hh, -sz * hw * 0.6f, sx * hw * long_, hh * long_ * 0.7f, sz * hw * long_, 0.12f - 0.04f * i, alpha(WHITE, 0), alpha(WHITE, left)); }
            for (int i = 0; i < 16; i++) {                                         // the frame: sides, foot and the arch over it
                float y0, g0, y1, g1;
                if (i < 12) { float a0 = PI * i / 12f, a1 = PI * (i + 1) / 12f; g0 = cos(a0); y0 = 0.3f + 0.7f * sin(a0); g1 = cos(a1); y1 = 0.3f + 0.7f * sin(a1); }
                else { g0 = i == 12 ? -1 : i == 13 ? 1 : i == 14 ? -1 : 0; y0 = i < 14 ? 0.3f : -1; g1 = i == 12 ? -1 : i == 13 ? 1 : i == 14 ? 0 : 1; y1 = -1; }
                float px = at + sx * g0 * hw - 0.07f, py = cy + y0 * hh, pz = sz * g0 * hw, dx = sx * (g1 - g0) * hw, dy = (y1 - y0) * hh, dz = sz * (g1 - g0) * hw;
                m.streak(SOFT, false, px, py, pz, dx, dy, dz, 0.27f, alpha(DEEP, left), alpha(DEEP, left));
                m.streak(SOFT, false, px - 0.04f, py, pz, dx, dy, dz, 0.17f, alpha(AQUA, left), alpha(AQUA, left));
                m.streak(SOFT, false, px - 0.08f, py, pz, dx, dy, dz, 0.055f, alpha(WHITE, left), alpha(WHITE, left));
            }
            for (int i = 0; i < 5; i++) { float a0 = PI * i / 4f, g = cos(a0), y = 0.3f + 0.7f * sin(a0), dg = cos(a0), dy = sin(a0), l = (i == 2 ? 1.0f : 0.6f) * open;
                point3(m, at + sx * g * hw, cy + y * hh, sz * g * hw, sx * dg * l, dy * l, sz * dg * l, 0.2f * open * left, 0.001f, 0.35f, 1, 4, i, DEEP, PALE, left); }
            for (int i = -1; i < 2; i += 2) box(m, at + sx * i * hw, cy - hh, sz * i * hw, 0.24f, 0, 0, 0, 0.24f, 0, 0, 0, 0.24f, DEEP, PALE, left);
        }
        float go = smooth(t / hit), x = mix(0.6f, at - 0.35f, go), in = 1 - smooth((t - hit + 1.5f) / 3);
        if (in > 0.05f) { for (int i = 2; i >= 1; i--) dancer(m, x - i * 1.25f * clamp(go * 2), -1.5f, 0.95f, 0.058f, PI / 2, 1.3f + i * 0.5f, alpha(AQUA, in * (0.55f - 0.18f * i)), -99, 99); dancer(m, x, -1.5f, 0.95f * (1 - go * 0.9f), 0.058f, PI / 2, 1.3f, alpha(WHITE, in), -99, 99); }
        float u = (t - hit) / (dur - hit); if (u <= 0 || u >= 1) return;
        float o = out(u * 2.2f), away = 1 - smooth((u - 0.55f) / 0.45f);
        dancer(m, at + 0.3f + 1.5f * o, -1.5f, -0.95f * o, 0.058f, -PI / 2, -1.3f, alpha(PALE, away), -99, 99);       // the reflection: the same pose turned about
        for (int i = 0; i < 2; i++) { float e = clamp(u * 2.4f - i * 0.35f); if (e > 0 && e < 1) m.wave(at, cy, 0, 1, 0, 0, 3.2f + i, e, alpha(i == 0 ? WHITE : AQUA, 0.95f)); }
        for (int s = -1; s < 2; s += 2) sweep(m, at - 0.15f, cy, 0, 0, 0.7f, s * 0.714f, 0, -s * 0.714f * s, 0.7f * s, 2.8f, -1.4f, -1.4f + 2.8f * out(u * 3), 0.6f, 0, 0.3f * s, s < 0 ? ROSE : AQUA, 1 - smooth((u - 0.25f) / 0.4f));
        splash(m, at, cy - 0.3f, 0, 2.4f, 1.2f, u * 1.4f, 14, 5, 0.1f);
    }

    /** Serpent Arm: the arm and its long sleeve wind out like a water snake, the hand held as the snake's head; it loops round what it finds and drags back. */
    private void serpentArm(MagicMesh m, float t, float dur, float len, float p) {
        float go = out(t / (dur * 0.34f)), back = smooth((t - dur * 0.56f) / (dur * 0.4f)), reach = len * go * (1 - back), left = 1 - smooth((t - dur + 3) / 3); if (t > dur * 0.5f) { left *= smooth((reach - 1.8f) / 2); if (left < 0.03f) return; }
        int n = 34; float phase = t * 0.55f;
        for (int i = 0; i < n; i++) { float f = i / (n - 1f), x = 0.3f + reach * f, bend = sin(PI * clamp(f * 1.05f)), a = x * 1.15f - phase;
            X[i] = x; Z[i] = 2.4f * (float) Math.sqrt(1 - f) + 1.0f * sin(a) * bend; Y[i] = -0.4f + 1.15f * cos(a) * bend + 0.45f * f; W[i] = (0.14f + 0.2f * sin(PI * clamp(f * 0.9f + 0.05f))) * clamp(f * 5 + 0.3f); A[i] = 0; B[i] = 1; C[i] = 0; }
        for (int i = 0; i < n; i++) W[i] *= 1.8f;
        silk(m, n, 0.05f + t * 0.02f, BLUE, left);
        for (int i = 0; i < n; i++) W[i] *= 0.45f;
        FlowWet.dye(DEEP, AQUA, WHITE); FlowWet.rope(m, n, 6, left);
        for (int i = 2; i < n - 2; i += 4) box(m, X[i], Y[i], Z[i], 0.13f, 0, 0, 0, 0.13f, 0, 0, 0, 0.13f, 0xFF9A6410, GOLD, left);   // bangles along the arm
        float dx = X[n - 1] - X[n - 4], dy = Y[n - 1] - Y[n - 4], dz = Z[n - 1] - Z[n - 4], size = 0.115f, bite = smooth((t - dur * 0.34f) / 3);
        float yaw = (float) Math.atan2(dx, dz), tip = PI / 2 - (float) Math.atan2(dy, Math.max(0.1f, len(dx, 0, dz)));
        PaintFigure.rest(); PaintFigure.bend(1, 0.75f - 0.35f * bite + 0.2f * sin(t), 0, 0); PaintFigure.bend(3, 0.7f, 0, 0); PaintFigure.bend(2, -0.9f + 0.4f * bite, 0, 0.5f);
        HAND.draw(m, X[n - 1], Y[n - 1], Z[n - 1], size, yaw, tip, -99, 99, 0.1f, alpha(WHITE, left));
        float coil = smooth((t - dur * 0.32f) / 3) * (1 - smooth((t - dur * 0.62f) / 4)), x = 0.3f + reach;
        if (coil > 0.04f) { sweep(m, x + 0.3f, 0, 0, 0, 1, 0, 0, 0, 1, 2.0f, t * 0.6f, t * 0.6f + 5.4f * coil, 0.5f, 0, 0.4f, AQUA, coil); sweep(m, x - 0.2f, 0, 0, 0, 1, 0, 0.25f, 0, 0.968f, 1.4f, -t * 0.6f, -t * 0.6f - 4.5f * coil, 0.38f, 0, 0.75f, BLUE, coil); m.wave(x, 0, 0, 1, 0, 0, 2.8f, clamp((t - dur * 0.32f) / 7), alpha(PALE, 0.9f)); }
        if (back > 0.03f && back < 0.98f) for (int i = 0, c = m.some(10, 4); i < c; i++) { float a = i * 2.4f, q = 0.7f + rnd(i, 1), bx = reach + 0.5f + 2.5f * rnd(i, 2); m.streak(STREAK, true, bx + 2.4f, -0.2f + sin(a) * q * 0.6f, cos(a) * q, -2.4f, 0, 0, 0.07f, alpha(AQUA, 0), alpha(WHITE, sin(PI * back))); }
        if (t < 7) m.wave(1.6f, -0.2f, 0.4f, 1, 0, 0, 1.8f, t / 7, alpha(PALE, 0.7f));
    }

    // ------------------------------------------------------------------ on the ground
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        switch (spell) {
            case RHYTHM: rhythm(m, t, dur, r); return true;
            case EBB: afterTide(m, t, dur, r); return true;
            case TRANCE: trance(m, t, dur, r); return true;
            case VEIL: veil(m, t, dur, r); OwnEye.calm(m, t, dur); return true;
            case UNDERTOW: if (r < 3) surge(m, t, dur, r); else undertow(m, t, dur, r); return true;
            case METRONOME: metronome(m, t, dur, r); return true;
            case DESCENT: if (r < 4) godFalls(m, t, dur, r); else godComes(m, t, dur, r); return true;
            case HYMN: hymn(m, t, dur, r); return true;
            case DANCE: if (r < 2) step(m, t, dur, r); else dance(m, t, dur, r); return true;
            case STAMP: stamp(m, t, dur, r); return true;
            case ECHO: echo(m, t, dur, r); return true;
            case CRESCENDO: crescendo(m, t, dur, r); OwnEye.calm(m, t, dur); return true;
            default: return false;
        }
    }

    /** Rhythm Wave: each beat a wall of sound in water races out, its crest a waveform; the second beat has two rings, the third three and breaks their casting. */
    private void rhythm(MagicMesh m, float t, float dur, float r) {
        int beat = Math.max(0, Math.min(2, Math.round(r - 5))); float e = out(t / (dur * 0.62f)), left = 1 - smooth((t - dur * 0.6f) / (dur * 0.4f));
        int low = beat == 0 ? BLUE : beat == 1 ? 0xFF5A48D8 : 0xFFB040B8, top = beat == 0 ? PALE : beat == 1 ? 0xFFD0C0FF : 0xFFFFC0EC;
        for (int k = 0; k <= beat; k++) { float q = mix(1.2f, r, out((t - k * 2.2f) / (dur * 0.62f))); if (t < k * 2.2f) continue; wall(m, q, (1.45f - k * 0.35f) * (1 - 0.45f * e) * out(t / 2), 0.72f, 14, k * 0.5f + t * 0.09f, low, top, left * (1 - 0.15f * k)); }
        for (int i = 0; i < 3; i++) ring(m, 0, 0.03f, 0, r * clamp(e - 0.14f * (i + 1)), 0.13f, top, left * (0.8f - 0.2f * i));
        if (t < 6) { pool(m, 0, 0.02f, 0, 1.7f * out(t / 3), top, low, 1 - smooth((t - 2) / 4)); ring(m, 0, 0.05f, 0, 1.8f * out(t / 4), 0.22f, WHITE, 1 - t / 6); }
        for (int i = 0, n = 6 + 3 * beat; i < n; i++) { float a = i * TAU / n + beat * 0.3f, q = mix(1.2f, r, e) * 0.86f, x = cos(a) * q, z = sin(a) * q, y = 0.9f + 1.3f * e, up = sin(PI * clamp((t - 1) / (dur - 2))); if (up < 0.05f) continue;
            if (beat < 2) { m.sprite(SOFT, false, x, y, z, 0.2f * up, 0, alpha(top, up)); m.streak(SOFT, false, x, y, z, 0, 0.55f * up, 0, 0.055f, alpha(top, up), alpha(low, up)); }
            else { float c = -sin(a) * 0.5f * up, d = cos(a) * 0.5f * up, h = 0.55f * up; for (int s = -1; s < 2; s += 2) { m.streak(SOFT, false, x - c, y - h * s, z - d, 2 * c, 2 * h * s, 2 * d, 0.11f, alpha(0xFF7A1070, up), alpha(0xFF7A1070, up)); m.streak(SOFT, false, x - c, y - h * s, z - d, 2 * c, 2 * h * s, 2 * d, 0.045f, alpha(WHITE, up), alpha(WHITE, up)); } } }   // the casting broken: crossed out
    }

    /** Ebb Step, the place he left: a wet after-image of the dancer that runs away into its own puddle, with the shove going out round it. */
    private void afterTide(MagicMesh m, float t, float dur, float r) {
        float e = clamp(t / dur), gone = 1 - smooth((e - 0.45f) / 0.55f), sink = 1.3f * smooth((e - 0.35f) / 0.65f);
        dancer(m, 0, -sink * 0.5f, 0, 0.105f, PI / 2, 1.3f, alpha(0xFF90F0FF, 0.95f * gone), sink * 0.55f, 99);
        petals(m, 10, 1.7f * r, 1.7f * r, 0.38f * r, e, gone);
        pool(m, 0, 0.03f, 0, 1.6f * out(t / 4), DEEP, AQUA, gone);
        for (int i = 0; i < 3; i++) { float o = clamp(e * 1.9f - i * 0.22f); if (o > 0 && o < 1) ring(m, 0, 0.05f + i * 0.01f, 0, 2.8f * r * out(o), 0.2f, i == 1 ? AQUA : PALE, 1 - o); }
        if (t < 10) wall(m, 2.8f * r * out(t / 8), 0.75f * (1 - t / 10), 0.6f, 10, t * 0.1f, BLUE, PALE, 1 - smooth((t - 5) / 5));
        splash(m, 0, 0.3f, 0, 2.1f, 1.5f, t / (dur * 0.8f), 18, 9, 0.11f);
        for (int i = 0, n = m.some(10, 4); i < n; i++) { float f = frac(t * 0.06f + rnd(i, 1)), a = i * 2.4f; drop(m, cos(a) * 0.45f, 1.9f * (1 - f) * gone + 0.05f, sin(a) * 0.45f, 0, -0.25f, 0, 0.055f, gone); }
    }

    /** Trance Dance: his own after-images dance round him, never wholly there, over a slow spiral on the floor. */
    private void trance(MagicMesh m, float t, float dur, float r) {
        float g = out(t / 10), left = 1 - smooth((t - dur + 14) / 14), full = 1 - smooth((t - 18) / 10), show = g * left * full, R = r * 0.86f;      // loud for a second, then only the floor tells that it holds
        if (full > 0.02f) for (int k = 0; k < 3; k++) {
            float a = t * 0.045f + k * TAU / 3, here = 0.5f + 0.5f * sin(t * 0.11f + k * 2.1f), x = cos(a) * R, z = sin(a) * R;
            float near = smooth((len(m.eye(0) - x, m.eye(1) - 1, m.eye(2) - z) - 2.2f) / 2.2f);
            if (near > 0.05f) dancer(m, x, 0.1f + 0.1f * sin(t * 0.13f + k), z, 0.045f, -a, t * 0.14f + k * 2, alpha(k == 0 ? 0xFF8CF0FF : k == 1 ? 0xFFC8B0FF : 0xFFFFC0E8, show * near * (0.3f + 0.45f * here)), -99, 99);
            sweep(m, 0, 0.95f + 0.25f * sin(t * 0.1f + k * 2), 0, 1, 0, 0, 0, 0, 1, R, a - 1.55f, a - 0.15f, 0.3f, 0.85f, k * 0.33f + t * 0.01f, k == 0 ? AQUA : k == 1 ? VIOLET : ROSE, show);
            ring(m, x, 0.04f, z, 0.45f + 0.5f * frac(t * 0.05f + k * 0.33f), 0.07f, PALE, show * (1 - frac(t * 0.05f + k * 0.33f)));
        }
        for (int s = 0; s < 3; s++) { int n = m.some(30, 16); for (int i = 0; i < n; i++) { float f = i / (n - 1f), a = s * TAU / 3 + f * 4.4f - t * 0.06f, q = r * (0.18f + 0.82f * f) * g; X[i] = cos(a) * q; Z[i] = sin(a) * q; Y[i] = 0.035f + 0.004f * s; W[i] = 0.17f * sin(PI * clamp(0.08f + 0.86f * f)); A[i] = cos(a); B[i] = 0; C[i] = sin(a); } silk(m, n, s * 0.33f + t * 0.008f, s == 1 ? VIOLET : AQUA, (0.3f + 0.45f * full) * left); }
        ring(m, 0, 0.03f, 0, r * g, 0.09f, PALE, left * (0.5f + 0.5f * full));
    }

    /** Tidal Veil: two curtains of falling water swing round him like the sleeves of the dance. */
    private void veil(MagicMesh m, float t, float dur, float r) {
        float g = out(t / 8), left = 1 - smooth((t - dur + 12) / 12), R = r * 0.74f; int n = m.some(20, 12);
        for (int s = 0; s < 2; s++) {
            float a0 = t * 0.075f + s * PI, span = 2.05f;
            for (int i = 0; i < n; i++) { float f = i / (n - 1f), a = a0 + span * f, top = (1.55f + 0.3f * sin(f * 8 - t * 0.28f + s * 2)) * g * (0.55f + 0.45f * sin(PI * clamp(0.08f + 0.84f * f))), fold = 0.17f * sin(f * 17 + t * 0.2f);
                for (int k = 0; k < 4; k++) { float h = k / 3f, q = R + fold + 0.35f * (1 - h) * (1 - h); m.node(cos(a) * q, 0.05f + top * h, sin(a) * q, 0.5f, 0.5f, alpha(k == 0 ? DEEP : k == 1 ? BLUE : k == 2 ? AQUA : PALE, left * clamp(Math.min(i, n - 1 - i) * 0.4f + 0.15f) * (k == 3 ? 0.9f : i % 2 == 0 ? 0.42f : 0.62f))); } }
            m.net(SOFT, false, 4);
            for (int i = 0; i < n; i++) { float f = i / (n - 1f), a = a0 + span * f, top = (1.55f + 0.3f * sin(f * 8 - t * 0.28f + s * 2)) * g * (0.55f + 0.45f * sin(PI * clamp(0.08f + 0.84f * f))), q = R + 0.17f * sin(f * 17 + t * 0.2f); X[i] = cos(a) * q; Z[i] = sin(a) * q; Y[i] = 0.05f + top; W[i] = 0.17f * sin(PI * clamp(0.06f + 0.88f * f)); A[i] = 0; B[i] = 1; C[i] = 0; }
            silk(m, n, s * 0.5f + t * 0.01f, PALE, left);
            for (int i = 0, c = m.some(9, 4); i < c; i++) { float f = (i + 0.5f) / c, fall = frac(t * 0.07f + rnd(i, s + 1)), a = a0 + span * f, q = R + 0.45f * fall; drop(m, cos(a) * q, 1.6f * g * (1 - fall * fall), sin(a) * q, 0, -0.3f * fall, 0, 0.065f, left); }
        }
        ring(m, 0, 0.04f, 0, R + 0.35f, 0.2f, AQUA, left * g); ring(m, 0, 0.05f, 0, (R + 0.35f) * (1 + 0.45f * frac(t * 0.05f)), 0.09f, PALE, left * g * (1 - frac(t * 0.05f)));
        if (t < 12) { wall(m, r * 1.15f * out(t / 9), 0.9f * (1 - t / 12), 0.55f, 12, t * 0.1f, BLUE, PALE, 1 - smooth((t - 6) / 6)); splash(m, 0, 0.2f, 0, r * 1.2f, 1.4f, t / 12, 16, 4, 0.1f); }
    }

    /** Undertow: a whirlpool drawn on the floor, long arms of water coiling down into its dark eye, foam dragged round with them. */
    private void undertow(MagicMesh m, float t, float dur, float r) {
        float g = out(t / 10), left = 1 - smooth((t - dur + 10) / 10), R = r * g;
        pool(m, 0, 0.02f, 0, R, 0xFF06205A, BLUE, 0.85f * left);
        int n = m.some(26, 14);
        for (int s = 0; s < 6; s++) {
            for (int i = 0; i < n; i++) { float f = i / (n - 1f), a = s * TAU / 6 + 3.9f * f + t * 0.14f, q = R * (1 - 0.86f * f); X[i] = cos(a) * q; Z[i] = sin(a) * q; Y[i] = 0.08f + 1.9f * sin(PI * f) * g * (s % 2 == 0 ? 1 : 0.55f); W[i] = 0.5f * sin(PI * clamp(0.1f + 0.8f * f)) * g; A[i] = cos(a) * 0.72f; B[i] = 0.7f; C[i] = sin(a) * 0.72f; }
            silk(m, n, s * 0.17f, s % 2 == 0 ? AQUA : BLUE, left * 0.95f);
        }
        wall(m, R * 0.98f, 1.15f * g, 0.6f, 9, -t * 0.08f, BLUE, PALE, left * 0.85f);
        pool(m, 0, 0.09f, 0, 0.95f * g, 0xFF020A24, 0xFF0C3A9C, left);
        ring(m, 0, 0.1f, 0, 1.0f * g, 0.14f, PALE, left); ring(m, 0, 0.05f, 0, R, 0.2f, PALE, left);
        for (int i = 0; i < 2; i++) { float e = frac(t * 0.035f + i * 0.5f); ring(m, 0, 0.06f, 0, R * (1.05f - 0.9f * e), 0.11f, WHITE, left * sin(PI * e)); }   // the pull: rings that close in
        for (int i = 0, c = m.some(26, 10); i < c; i++) { float f = frac(t * 0.022f * (0.8f + 0.5f * rnd(i, 1)) + rnd(i, 2)), a = i * 2.4f + t * 0.12f + 3.5f * f, q = R * (1.05f - 0.95f * f), y = 0.2f + 0.5f * sin(PI * f) + (i % 4 == 0 ? 0.9f * sin(PI * f) : 0); drop(m, cos(a) * q, y, sin(a) * q, -sin(a) * 0.45f, 0, cos(a) * 0.45f, 0.085f, left * sin(PI * f)); }
        for (int s = 0; s < 2; s++) { int c = m.some(20, 10); for (int i = 0; i < c; i++) { float f = i / (c - 1f), a = s * PI + f * 7 + t * 0.3f, q = 0.3f + 1.4f * f; X[i] = cos(a) * q; Z[i] = sin(a) * q; Y[i] = 0.1f + 4.8f * f * g; W[i] = 0.42f * sin(PI * clamp(0.1f + 0.85f * f)); A[i] = cos(a); B[i] = 0.3f; C[i] = sin(a); } silk(m, c, 0.4f + s * 0.3f, AQUA, left * 0.85f); }
    }

    /** Undertow's surge: a water spout that leaps out of the eye and opens into a torn crown. */
    private void surge(MagicMesh m, float t, float dur, float r) {
        float e = clamp(t / dur), up = out(e * 2.2f), left = 1 - smooth((e - 0.55f) / 0.45f), H = 3.4f * r * up; int n = m.some(12, 8);
        for (int s = 0; s < 3; s++) { for (int i = 0; i < n; i++) { float f = i / (n - 1f), a = s * TAU / 3 + f * 4.5f - t * 0.5f, q = r * (0.3f + 0.25f * f * f); X[i] = cos(a) * q; Z[i] = sin(a) * q; Y[i] = H * f; W[i] = r * 0.4f * sin(PI * clamp(0.2f + 0.75f * f)); A[i] = -sin(a); B[i] = 0.2f; C[i] = cos(a); } silk(m, n, s * 0.33f, s == 0 ? BLUE : AQUA, left); }
        petals(m, 11, 1.25f * r, 0.7f * r, 0.26f * r, e, left);
        for (int k = 0; k < 2; k++) { float o = clamp(e * 1.8f - k * 0.3f); if (o > 0 && o < 1) ring(m, 0, 0.06f, 0, 2.5f * r * out(o), 0.2f * r, PALE, 1 - o); }
        splash(m, 0, H * 0.75f, 0, 1.4f * r, 1.1f * r, e, 10, 11, 0.075f * r);
    }

    /** Metronome Field: four great metronomes of the temple stand round a stage and beat together; with every beat a ring goes out and the next slice of the floor lights. */
    private void metronome(MagicMesh m, float t, float dur, float r) {
        float g = out(t / 10), left = 1 - smooth((t - dur + 12) / 12), e = frac(t / 20), swing = 0.55f * sin(PI * t / 20);
        ring(m, 0, 0.03f, 0, r * g, 0.26f, BLUE, left); ring(m, 0, 0.04f, 0, r * 0.9f * g, 0.07f, GOLD, left); ring(m, 0, 0.035f, 0, r * 0.42f * g, 0.12f, AQUA, left);
        for (int i = 0; i < 16; i++) { float a = i * TAU / 16, c = cos(a), s = sin(a), q = i % 2 == 0 ? 0.42f : 0.8f; m.streak(SOFT, false, c * r * q * g, 0.05f, s * r * q * g, c * r * (0.9f - q) * g, 0, s * r * (0.9f - q) * g, i % 2 == 0 ? 0.11f : 0.06f, alpha(i % 2 == 0 ? BLUE : PALE, left), alpha(GOLD, left)); }
        int lit = (int) (t / 20) % 8, n = 6;
        for (int k = 0; k < 2; k++) { float a0 = (lit + k * 4) * TAU / 8; for (int i = 0; i <= n; i++) { float a = a0 + TAU / 8 * i / n; for (int j = 0; j < 3; j++) { float q = r * (0.42f + 0.24f * j) * g; m.node(cos(a) * q, 0.025f, sin(a) * q, 0.5f, 0.5f, alpha(j == 1 ? PALE : AQUA, left * (0.65f - 0.4f * e))); } } m.net(SOFT, false, 3); }
        wall(m, r * out(e), 0.55f * (1 - e), 0.4f, 12, 0, AQUA, PALE, left * (1 - e) * clamp(t / 5));
        for (int k = 0; k < 4; k++) {
            float a = k * PI / 2 + PI / 4, x = cos(a) * (r - 0.9f), z = sin(a) * (r - 0.9f), size = 0.076f, sink = (1 - out((t - k * 2) / 9)) * 3.6f + (1 - left) * 3.6f;
            if (sink < 3.55f) { PaintFigure.rest(); PaintFigure.bend(1, 0, 0, swing); METRO.draw(m, x, -sink, z, size * (1 + 0.04f * (1 - e)), (float) Math.atan2(-x, -z), 0, sink, 99, 0.1f, 0xFFFFFFFF); }
            ring(m, x, 0.05f, z, 0.6f + 1.2f * e, 0.1f, GOLD, left * (1 - e));
            float nx = x * 0.9f, nz = z * 0.9f, up = 1.8f + 1.9f * e; if (t > 4) { int col = alpha(k % 2 == 0 ? GOLD : PALE, left * sin(PI * e)); m.sprite(SOFT, false, nx, up, nz, 0.17f, 0, col); m.streak(SOFT, false, nx, up, nz, 0, 0.45f, 0, 0.05f, col, col); }
        }
    }

    /** Sea God's Descent, the mark: a great ring of waves on the floor, a column of light from far above, and the Sea God sinking down it. */
    private void godComes(MagicMesh m, float t, float dur, float r) {
        float g = out(t / 7), arrive = smooth(t / (dur - 4)), left = 1 - smooth((t - dur + 5) / 3);
        ring(m, 0, 0.04f, 0, r * g, 0.3f, AQUA, 1); ring(m, 0, 0.05f, 0, r * 0.82f * g, 0.1f, PALE, 1); pool(m, 0, 0.02f, 0, r * 0.8f * g, DEEP, BLUE, 0.35f + 0.45f * arrive);
        for (int i = 0; i < 20; i++) { float a = i * TAU / 20 + t * 0.02f, c = cos(a), s = sin(a), q = r * g; for (int k = -1; k < 2; k += 2) m.point(cos(a + k * 0.13f) * q, 0.06f, sin(a + k * 0.13f) * q, 0.03f, alpha(WHITE, 0.9f)); m.point(c * (q - 1.1f * (0.5f + 0.5f * sin(t * 0.5f + i))), 0.06f, s * (q - 1.1f * (0.5f + 0.5f * sin(t * 0.5f + i))), 0.2f, alpha(PALE, 0.9f)); m.ribbon(SOFT, false, 1, 0); }
        int n = m.some(16, 10);
        for (int k = 0; k < 3; k++) for (int i = 0; i <= n; i++) { float a = TAU * (i % n) / n, q = (k == 0 ? 3.2f : k == 1 ? 2.4f : 2.0f) * g; m.node(cos(a) * q, k * 7f, sin(a) * q, 0.5f, 0.5f, alpha(i % 2 == 0 ? WHITE : AQUA, (k == 2 ? 0 : 0.42f) * g * (i % 2 == 0 ? 1 : 0.5f))); }
        m.net(SOFT, false, n + 1);
        float y = mix(13, 4.6f, arrive);
        if (left > 0.03f) { PaintFigure.rest(); PaintFigure.bend(2, 0, 0, -2.3f); PaintFigure.bend(3, 0, 0, -0.5f); PaintFigure.bend(4, 0, 0, 2.3f); PaintFigure.bend(5, 0, 0, 0.5f); PaintFigure.bend(6, -0.1f + 0.08f * sin(t * 0.4f), 0, 0);
            GOD.draw(m, 0, y, 0, 0.13f, (float) Math.atan2(m.eye(0), m.eye(2)), 0, -99, 99, 0.1f, alpha(WHITE, out(t / 6) * left)); m.halo(0, y + 5, 0, 2.5f, 5.5f, alpha(AQUA, 0.6f * left)); }
        for (int s = 0; s < 2; s++) sweep(m, 0, mix(10, 1.5f, arrive) + s * 1.6f, 0, 1, 0, 0, 0, 0, 1, 4.2f - s * 0.9f, t * 0.25f + s * PI, t * 0.25f + s * PI + 3.8f, 0.6f, 0.55f, s * 0.4f, s == 0 ? AQUA : VIOLET, g);
        for (int i = 0, c = m.some(12, 5); i < c; i++) { float a = i * 2.4f, q = r * (0.3f + 0.65f * rnd(i, 1)), f = frac(t * 0.03f + rnd(i, 2)); drop(m, cos(a) * q, 4 * f, sin(a) * q, 0, 0.45f, 0, 0.1f, g * sin(PI * f)); }
    }

    /** Sea God's Descent, the landing: he comes down with both arms, the sea stands up round the ring, a second wave runs further, and he melts upward into light. */
    private void godFalls(MagicMesh m, float t, float dur, float r) {
        float R = r * 2.5f, hit = 4, fall = clamp(t / hit), u = clamp((t - hit) / (dur - hit)), y = mix(4.6f, -0.1f, fall * fall), melt = smooth((u - 0.5f) / 0.5f), arm = smooth((t - 2) / 3);
        PaintFigure.rest(); PaintFigure.bend(2, -1.3f * arm, 0, mix(-2.3f, -0.55f, arm)); PaintFigure.bend(3, -0.4f * arm, 0, -0.3f); PaintFigure.bend(4, -1.3f * arm, 0, mix(2.3f, 0.55f, arm)); PaintFigure.bend(5, -0.4f * arm, 0, 0.3f); PaintFigure.bend(0, 0.16f * arm * (1 - u), 0, 0); PaintFigure.bend(6, -0.5f * arm * (1 - u), 0, 0);
        float yaw = (float) Math.atan2(m.eye(0), m.eye(2));
        if (melt < 0.97f) GOD.draw(m, 0, y + 2.2f * melt, 0, 0.13f, yaw, 0, Math.max(-y - 2.2f * melt, 9.4f * melt), 99, 0.6f, 0xFFFFFFFF);
        m.halo(0, 4.5f, 0, 2.5f, 6, alpha(AQUA, 0.6f * (1 - u)));
        if (melt > 0 && melt < 1) for (int i = 0, c = m.some(26, 10); i < c; i++) { float a = i * 2.4f, q = 0.4f + 2.6f * rnd(i, 3), f = frac(melt * 1.4f + rnd(i, 1)); drop(m, cos(a) * q, 9.4f * melt + 3 * f - 1 + 2 * rnd(i, 2), sin(a) * q, 0, -0.7f, 0, 0.14f * (1 - f), 1 - smooth((melt - 0.7f) / 0.3f)); }
        if (t < hit) return;
        float o = out(u * 2.6f), left = 1 - smooth((u - 0.45f) / 0.4f);
        wall(m, R * (0.35f + 0.65f * o), (1.1f + 2.2f * smooth((len(m.eye(0), 0, m.eye(2)) - R) / 6)) * sin(PI * clamp(u * 1.5f)) + 0.2f, 0.45f, 16, u, DEEP, PALE, left);
        for (int i = 0; i < 2; i++) ring(m, 0, 0.05f + i * 0.01f, 0, R * out(u * 2.2f - i * 0.25f), 0.45f, i == 0 ? PALE : AQUA, left);
        float echo = clamp((t - 9) / 14); if (echo > 0 && echo < 1) { wall(m, R * (0.5f + 0.9f * out(echo)), 1.4f * (1 - echo), 0.6f, 18, echo, BLUE, WHITE, 1 - echo * echo); ring(m, 0, 0.08f, 0, R * 1.4f * out(echo), 0.3f, PALE, 1 - echo); }
        petals(m, 16, R * 0.6f, 2.0f, 0.75f, clamp(u * 1.6f), left);
        for (int k = 0; k < 8; k++) { float a = k * TAU / 8 + 0.2f, q = R * 0.8f, x = cos(a) * q, z = sin(a) * q, h = 4.2f * sin(PI * clamp(u * 1.9f - 0.08f * (k % 3))); if (h < 0.1f) continue; m.streak(SOFT, false, x, 0, z, 0, h, 0, 0.42f, alpha(BLUE, 0.9f * left), alpha(PALE, 0.1f)); m.streak(STREAK, true, x, 0, z, 0, h * 0.9f, 0, 0.17f, alpha(WHITE, left), alpha(AQUA, 0)); drop(m, x, h, z, 0, 0.5f, 0, 0.22f, left); }
        splash(m, 0, 0.5f, 0, R, 3.6f, u * 1.5f, 22, 13, 0.2f);
        if (t < hit + 6) m.light(0, 1.4f, 0, 4.5f, PALE, 1 - (t - hit) / 6);
    }

    /** Seabed Hymn: the temple under the sea rises round him, its gate ahead and lanterns lit, while the hymn sweeps out and pearls of healing go up. */
    private void hymn(MagicMesh m, float t, float dur, float r) {
        float g = out(t / 14), left = 1 - smooth((t - dur + 12) / 12), R = r * 0.88f;
        ring(m, 0, 0.03f, 0, r * g, 0.3f, AQUA, left); ring(m, 0, 0.04f, 0, R * 0.55f * g, 0.14f, GOLD, left); ring(m, 0, 0.035f, 0, R * g, 0.1f, PALE, left);
        if (t < 18) wall(m, r * out(t / 14), 1.5f * (1 - t / 18) + 0.2f, 0.6f, 12, t * 0.07f, BLUE, WHITE, 1 - smooth((t - 9) / 9));   // the sweeping back
        for (int k = 0; k < 8; k++) {
            float a = k * TAU / 8 + TAU / 16, x = cos(a) * R, z = sin(a) * R, sink = (1 - out((t - (k % 4) * 1.5f) / 14)) * 4.6f + (1 - left) * 4.6f;
            if (sink < 4.5f) { PaintFigure.rest(); PILLAR.draw(m, x, -sink, z, 0.09f, a, 0, sink, 99, 0.15f, 0xFFFFFFFF); }
            m.light(x, 3.9f - sink, z, 1.3f, k % 2 == 0 ? PALE : GOLD, 0.7f * g * left);
            pool(m, x, 0.05f, z, 0.45f + 0.25f * frac(t * 0.04f + k * 0.13f), PALE, AQUA, left * g * (1 - frac(t * 0.04f + k * 0.13f)));
            steps = 12; sweep(m, 0, 3.3f + 0.4f * sin(t * 0.12f + k), 0, 1, 0, 0, 0, 0, 1, R * 0.97f, a + 0.06f, a + TAU / 8 - 0.06f, 0.33f, 0.75f, k * 0.125f + t * 0.01f, k % 2 == 0 ? AQUA : VIOLET, smooth((t - 8) / 8) * left); steps = 22;
        }
        float sink = (1 - out((t - 3) / 16)) * 7.5f + (1 - left) * 7.5f;
        if (sink < 7.4f) { PaintFigure.rest(); GATE.draw(m, r * 1.02f, -sink, 0, 0.12f, -PI / 2, 0, sink, 99, 0.2f, 0xFFFFFFFF); }
        for (int i = 0, c = m.some(24, 10); i < c; i++) { float f = frac(t * 0.02f * (0.7f + 0.6f * rnd(i, 1)) + rnd(i, 2)), a = i * 2.4f, q = R * (0.28f + 0.6f * rnd(i, 3)), x = cos(a) * q, z = sin(a) * q, y = 0.2f + 3.4f * f, s = 0.17f * sin(PI * f) * left * g;
            if (i % 3 == 0) { m.streak(SOFT, false, x, y - s * 1.5f, z, 0, s * 3, 0, s * 0.45f, alpha(MINT, 0.95f), alpha(MINT, 0.95f)); m.streak(SOFT, false, x + sin(a) * s * 1.5f, y, z - cos(a) * s * 1.5f, -sin(a) * s * 3, 0, cos(a) * s * 3, s * 0.45f, alpha(MINT, 0.95f), alpha(MINT, 0.95f)); }   // mending
            else { m.sprite(SOFT, false, x, y, z, s * 1.4f, 0, alpha(PALE, 0.55f)); m.sprite(SOFT, true, x - 0.03f, y + 0.04f, z, s * 0.6f, 0, WHITE); } }
        steps = 16; for (int s = 0; s < 2; s++) sweep(m, 0, 0.3f + 0.25f * s, 0, 1, 0, 0, 0, 0, 1, R * (0.3f + 0.17f * s), (s % 2 == 0 ? 1 : -1) * t * 0.09f + s * 2, (s % 2 == 0 ? 1 : -1) * t * 0.09f + s * 2 + 2.6f * (s % 2 == 0 ? 1 : -1), 0.55f, 0.35f, s * 0.3f, s == 1 ? BLUE : AQUA, g * left); steps = 22;
    }

    /** Butoh Dance: the eight moves write their footfalls round him one after another, and a ribbon winds up out of them. */
    private void dance(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 10) / 10), R = r * 0.72f;
        for (int k = 0; k < 8; k++) {
            float born = k * 2.6f; if (t < born) continue; float a = ((k * 3) % 8) * TAU / 8, x = cos(a) * R, z = sin(a) * R, c = -sin(a), s = cos(a), e = clamp((t - born) / 4), fl = left * (0.75f + 0.25f * (1 - e));
            int edge = k % 2 == 0 ? DEEP : 0xFF4632B0, mid = k % 2 == 0 ? AQUA : VIOLET; float q = 0.6f + 0.4f * out(e);
            print(m, x, z, c, s, q, 0.035f, edge, fl); print(m, x, z, c, s, q * 0.68f, 0.05f, mid, fl);
            if (e < 1) { ring(m, x, 0.06f, z, 0.35f + 1.0f * out(e), 0.11f, PALE, 1 - e); splash(m, x, 0.1f, z, 0.7f, 0.9f, e, 6, k, 0.07f); }
        }
        for (int s = 0; s < 2; s++) { int n = m.some(26, 14); float head = out(t / (dur * 0.6f)); for (int i = 0; i < n; i++) { float f = i / (n - 1f) * head, a = s * PI + f * 8.5f + t * 0.16f, q = R * (1.3f - 0.13f * f); X[i] = cos(a) * q; Z[i] = sin(a) * q; Y[i] = 0.12f + 1.05f * f + 0.12f * sin(f * 14 - t * 0.3f); W[i] = 0.28f * sin(PI * clamp(0.05f + 0.9f * i / (n - 1f))); A[i] = 0.25f * cos(a); B[i] = 0.95f; C[i] = 0.25f * sin(a); } silk(m, n, s * 0.5f + t * 0.015f, s == 0 ? AQUA : VIOLET, left); }
        ring(m, 0, 0.03f, 0, r * out(t / 8), 0.09f, PALE, left);
    }

    /** The dance goes on: at each new move two footprints, a ring that opens and one low sleeve of water; it may run for minutes, so it stays at his feet. */
    private void step(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 7) / 7), g = out(t / 6);
        for (int k = 0; k < 2; k++) { float e = clamp((t - 5 * k) / 14); if (e > 0 && e < 1) ring(m, 0, 0.03f + 0.01f * k, 0, r * (0.35f + 1.1f * out(e)), 0.1f, k == 0 ? PALE : AQUA, 1 - e); }
        for (int s = -1; s < 2; s += 2) print(m, 0.35f * s * r, 0.3f * s, cos(r * 9), sin(r * 9), 0.75f * g, 0.03f, s < 0 ? AQUA : VIOLET, left * (1 - smooth((t - 6) / 14)));
        sweep(m, 0, 0.22f, 0, 1, 0, 0, 0, 0, 1, r * 0.95f, t * 0.12f, t * 0.12f + 2.1f * g, 0.13f, 0.6f, 0.2f, AQUA, left * 0.8f);
    }

    /** One foot of the dance printed on the floor in blocks: ball, heel and toes, going the way c, s. */
    private static void print(MagicMesh m, float x, float z, float c, float s, float q, float y, int col, float left) {
        slab(m, x, z, c, s, 0.14f * q, 0, 0.19f * q, 0.17f * q, y, col, left); slab(m, x, z, c, s, -0.26f * q, 0, 0.11f * q, 0.13f * q, y, col, left);
        for (int i = -1; i < 2; i++) slab(m, x, z, c, s, 0.43f * q - 0.03f * q * i * i, i * 0.12f * q, 0.055f * q, 0.045f * q, y, col, left);
    }
    private static void slab(MagicMesh m, float x, float z, float c, float s, float ahead, float aside, float hl, float hw, float y, int col, float left) {
        for (int i = -1; i < 2; i += 2) for (int j = -1; j < 2; j += 2) m.node(x + c * (ahead + hl * i) - s * (aside + hw * j), y, z + s * (ahead + hl * i) + c * (aside + hw * j), 0.5f, 0.5f, alpha(col, left));
        m.net(SOFT, false, 2);
    }

    /** A ring of water petals that curl over outwards and let their drops go; low where they would stand in the eyes. */
    private static void petals(MagicMesh m, int count, float R, float high, float wide, float u, float left) {
        for (int k = 0, c = m.some(count, count * 2 / 3); k < c; k++) { float a = k * TAU / c + 0.26f, x = cos(a), z = sin(a), near = 0.3f + 0.7f * smooth((len(m.eye(0) - x * R, m.eye(1), m.eye(2) - z * R) - 2.5f) / 3);
            float h = high * (1 + 0.45f * rnd(k, 1)) * near * sin(PI * clamp(u * 1.25f + 0.08f)); if (h < 0.1f) continue;
            for (int i = 0; i < 6; i++) { float f = i / 5f, q = R * (0.82f + 0.4f * f * f), py = h * sin(f * 2.1f), half = wide * (1 - f) + 0.02f;
                for (int j = -1; j < 2; j++) m.node(x * q - z * j * half, 0.03f + py * (j == 0 ? 1.06f : 1), z * q + x * j * half, 0.5f, 0.5f, alpha(j == 0 ? blend(AQUA, WHITE, f) : blend(DEEP, PALE, f), left * (j == 0 ? 0.6f : 0.95f))); }
            m.net(SOFT, false, 3);
            drop(m, x * R * 1.27f, h * 0.72f, z * R * 1.27f, x * 0.14f, -0.24f, z * 0.14f, 0.13f * near, left); }
    }

    /** Heel Stamp: a great heel with its anklet of bells drops out of the air; the floor cracks and water bursts up in a ring round him. */
    private void stamp(MagicMesh m, float t, float dur, float r) {
        float hit = 4, fall = clamp(t / hit), u = clamp((t - hit) / (dur - hit)), y = 3.6f * (1 - fall * fall) + 0.04f, rise = smooth((u - 0.3f) / 0.5f), fx = 2.7f, fz = 2.0f;
        PaintFigure.rest();
        if (rise < 0.97f) FOOT.draw(m, fx, y + 2.6f * rise, fz, 0.082f, PI / 2, -0.38f * (1 - smooth((t - hit) / 2.5f)), -99, 99, 0.1f, alpha(WHITE, 1 - smooth((rise - 0.3f) / 0.7f)));
        if (t < hit) { ring(m, fx, 0.04f, fz, 1.4f - 0.5f * fall, 0.09f, PALE, fall); return; }
        float left = 1 - smooth((u - 0.55f) / 0.45f), o = out(u * 2.6f);
        m.sign(CRACK, false, 0, 0.035f, 0, 0, 1, 0, r * 0.95f * out(u * 4), 0.3f, alpha(0xFF0A3A70, left));
        m.sign(CRACK, true, 0, 0.045f, 0, 0, 1, 0, r * 0.95f * out(u * 4), 0.3f, alpha(AQUA, left * (1 - u)));
        pool(m, fx, 0.04f, fz, 1.0f * o, DEEP, AQUA, left * 0.8f);
        float R = r * (0.45f + 0.55f * o);
        petals(m, 14, R, 1.7f, 0.46f, u, left);
        wall(m, R * 0.92f, 0.8f * (1 - u), 0.5f, 12, 0, BLUE, PALE, left);
        for (int i = 0; i < 3; i++) { float e = clamp(u * 2 - i * 0.28f); if (e > 0 && e < 1) ring(m, 0, 0.06f, 0, r * 1.15f * out(e), 0.19f, PALE, 1 - e); }
        splash(m, 0, 0.2f, 0, r * 1.25f, 1.8f, u * 1.3f, 24, 2, 0.11f);
    }

    /** Echo of the Dancer: an ink figure of him holds its pose where he stood, inside two brush circles, and lifts away in drops of ink. */
    private void echo(MagicMesh m, float t, float dur, float r) {
        float e = clamp(t / dur), far = smooth((len(m.eye(0), 0, m.eye(2)) - r) / 2), lift = smooth((e - 0.42f) / 0.58f), size = 0.105f;
        if (lift < 0.98f && far > 0.05f) { dancer(m, 0, 0.04f, 0, size, PI / 2, 1.3f, alpha(0xFF7C98E8, 1 - 0.6f * lift), -99, 2.35f * (1 - lift)); dancer(m, -0.3f * out(t / 8), 0.04f, 1.9f * out(t / 8), size, PI / 2, 1.3f, alpha(0xFF26346C, 0.6f * (1 - e)), -99, 2.35f * (1 - lift)); }
        for (int k = 0; k < 2; k++) {                                             // two strokes of a brush, heavy where it lands, thin where it lifts
            float q = r * (k == 0 ? 0.82f : 1.3f), pen = out((t - k * 4) / 9), left = 1 - smooth((e - 0.6f) / 0.4f), a0 = k * 2.6f + 0.4f; int n = m.some(36, 18); if (pen < 0.03f) continue;
            for (int i = 0; i < n; i++) { float f = i / (n - 1f), a = a0 + 5.7f * f * pen * (k == 0 ? 1 : -1), w = (k == 0 ? 0.3f : 0.2f) * (1 - 0.82f * f) * smooth(f * 14 + 0.2f) * (0.85f + 0.3f * rnd(i, k + 2)), c = cos(a), s = sin(a);
                for (int j = -1; j < 2; j++) m.node(c * (q + j * w), 0.04f + k * 0.01f, s * (q + j * w), 0.5f, 0.5f, alpha(j == 0 ? 0xFF060A1C : INK, left * (j == 0 ? 0.95f : 0.75f))); }
            m.net(SOFT, false, 3);
        }
        for (int k = 0; k < 2; k++) { int n = m.some(30, 16); float pen = out((t - 1 - k * 2) / 10), left = 1 - smooth((e - 0.55f) / 0.45f); if (pen < 0.03f) continue;
            for (int i = 0; i < n; i++) { float f = i / (n - 1f), a = k * PI + 1.2f + 6.0f * f * pen + t * 0.04f, q = r * (1.45f - 0.45f * far - 0.2f * f * far); X[i] = cos(a) * q; Z[i] = sin(a) * q; Y[i] = 0.1f + (0.7f + 3.0f * far) * f * pen + 0.6f * lift * far; W[i] = (0.3f + 0.32f * far) * sin(PI * clamp(0.06f + 0.9f * f)) * (1 - 0.5f * f) * (0.85f + 0.3f * rnd(i, k)); }
            for (int i = 0; i < n; i++) m.point(X[i], Y[i], Z[i], W[i] * 1.7f, alpha(INK, left)); m.ribbon(SOFT, false, 1, 0);
            for (int i = 0; i < n; i++) m.point(X[i], Y[i], Z[i], W[i] * 0.8f, alpha(0xFF05081A, left)); m.ribbon(SOFT, false, 1, 0); }
        for (int i = 0, c = m.some(28, 10); i < c; i++) { float born = dur * (0.1f + 0.55f * rnd(i, 1)), u = (t - born) / (dur * 0.4f); if (u <= 0 || u >= 1) continue; float a = i * 2.4f, q = 0.15f + 0.6f * rnd(i, 2) + 0.7f * u, x = cos(a) * q, z = sin(a) * q, y = 2.1f * rnd(i, 3) + 1.2f * u; m.streak(SOFT, false, x, y - 0.3f, z, 0, 0.3f, 0, 0.07f, alpha(INK, 0), alpha(INK, 1 - u)); m.sprite(SOFT, false, x, y, z, 0.14f * (1 - 0.5f * u), 0, alpha(i % 5 == 0 ? BLUE : INK, 1 - u * u)); }
        if (t < 8) ring(m, 0, 0.06f, 0, 1.4f * r * out(t / 8), 0.16f, PALE, 1 - t / 8);
    }

    /** Crescendo: a ring of water bars round him leaps higher on every beat, more sleeves join the turn each time, and the last beat breaks outward. */
    private void crescendo(MagicMesh m, float t, float dur, float r) {
        int beat = Math.min(7, (int) (t / 10)); float e = frac(t / 10), loud = (beat + 1) / 8f, left = 1 - smooth((t - dur + 6) / 6), pop = out(e * 4) * (1 - 0.45f * smooth((e - 0.35f) / 0.65f)), R = r * 0.92f;
        int bars = 28;
        for (int i = 0, c = m.some(bars, 14); i < c; i++) {
            float a = i * TAU / c + beat * 0.11f, x = cos(a) * R, z = sin(a) * R, h = (0.4f + 2.7f * loud) * pop * (0.45f + 0.55f * Math.abs(sin(i * 1.7f + beat * 2.3f))) + 0.15f, tx = -sin(a) * 0.3f, tz = cos(a) * 0.3f; int low = blend(BLUE, 0xFF7030C8, loud), top = blend(PALE, 0xFFFFB8EC, loud);
            float lean = 0.16f * sin(t * 0.7f + i * 2.1f), bw = 0.8f + 0.7f * loud;
            for (int k = 0; k < 5; k++) { float f = k / 4f, sway = lean * sin(f * PI * 1.5f) * 3, half = bw * (1 - 0.88f * f);
                for (int j = -1; j < 2; j++) m.node(x + tx * (sway + j * half), 0.03f + h * f * (j == 0 ? 1.1f : 1), z + tz * (sway + j * half), 0.5f, 0.5f, alpha(j == 0 ? blend(top, WHITE, f * 0.6f) : blend(low, top, f * f), left * (j == 0 ? 0.9f : 0.95f))); }
            m.net(SOFT, false, 3);
            drop(m, x + tx * lean * -3, h + 0.28f, z + tz * lean * -3, 0, 0.22f * pop, 0, 0.085f + 0.04f * loud, left);
        }
        ring(m, 0, 0.04f, 0, R, 0.14f + 0.2f * loud, AQUA, left);
        ring(m, 0, 0.06f, 0, R * out(e * 1.5f), 0.1f + 0.2f * loud, PALE, left * (1 - e));
        for (int k = 0, c = 1 + beat / 2; k < c; k++) { float a = t * (0.14f + 0.02f * beat) * (k % 2 == 0 ? 1 : -1) + k * 2.4f; sweep(m, 0, 0.3f + 0.42f * k, 0, 1, 0, 0, 0, 0, 1, R * (0.72f - 0.07f * k), a, a + (k % 2 == 0 ? 2.3f : -2.3f), 0.3f + 0.25f * loud, 0.45f, k * 0.23f, k % 2 == 0 ? AQUA : beat > 4 ? ROSE : VIOLET, left * smooth((t - k * 20) / 4 + 0.3f)); }
        if (beat == 7) { wall(m, R * (1 + 0.15f * out(e)), 1.2f * (1 - e), 0.7f, 20, e, 0xFFB040B8, WHITE, left); splash(m, 0, 2.2f, 0, R, 1.6f, e * 1.3f, 26, 8, 0.14f); }
        if (beat >= 3) for (int i = 0, c = m.some(12, 5); i < c; i++) { float a = i * 2.4f + beat, q = R * (0.5f + 0.45f * rnd(i, beat)); drop(m, cos(a) * q, 0.3f + 2.8f * loud * e + 0.4f * rnd(i, 3), sin(a) * q, 0, 0.3f, 0, 0.08f, left * sin(PI * e)); }
    }

    // ------------------------------------------------------------------ round a body
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        switch (spell) {
            case STRIKE: knot(m, t, dur, p * 1.25f); return true;
            case SLASH: cross(m, t, dur, p); return true;
            case DEFLECT: parry(m, t, dur, p * 1.35f); return true;
            case DANCE: dodge(m, t, dur, p); return true;
            default: return false;
        }
    }

    /** Dance Strike arrives: three loops of silk draw a knot round the spot and snap open. */
    private void knot(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), shut = out(e * 3.5f), snap = smooth((e - 0.3f) / 0.45f), left = 1 - smooth((e - 0.55f) / 0.45f), r = p * (mix(3.0f, 1.6f, shut) + 1.3f * snap);
        sweep(m, 0, 0.1f * p, 0, 1, 0, 0, 0, 0.34f, 0.94f, r, t * 0.45f, t * 0.45f + 5.2f, 0.82f * p, 0.45f, 0, BLUE, left);
        sweep(m, 0, 0.1f * p, 0, 0.5f, 0.866f, 0, 0, 0, 1, r * 0.95f, 2 - t * 0.5f, 7.2f - t * 0.5f, 0.72f * p, 0, 0.35f, AQUA, left);
        sweep(m, 0, 0.1f * p, 0, -0.5f, 0.866f, 0, 0.7f, 0.4f, 0.6f, r * 0.9f, 4 + t * 0.4f, 9.2f + t * 0.4f, 0.65f * p, 0, 0.7f, VIOLET, left);
        if (e > 0.2f) petals(m, 9, 1.5f * p, 2.3f * p, 0.42f * p, (e - 0.2f) / 0.8f, left);
        m.light(0, 0, 0, 1.8f * p, PALE, clamp(1 - e * 3));
        if (e > 0.25f) { splash(m, 0, 0, 0, 3.2f * p, 2.8f * p, (e - 0.25f) / 0.75f, 22, 1, 0.13f * p); ring(m, 0, -0.95f, 0, 2.5f * p * out((e - 0.25f) * 1.6f), 0.18f * p, PALE, left); m.wave(0, 0, 0, 1, 0, 0, 2.4f * p, clamp((e - 0.25f) * 1.6f), alpha(AQUA, 0.95f)); }
    }

    /** Sea God Slash lands: a great cross of two cuts and a shock that rolls out. */
    private void cross(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), o = out(e * 3), left = 1 - smooth((e - 0.45f) / 0.55f);
        float yaw = (float) Math.atan2(m.eye(0), m.eye(2)), rx = cos(yaw), rz = -sin(yaw);
        for (int s = -1; s < 2; s += 2) {                                        // the two cuts, drawn corner to corner facing you
            float ux = rx * 0.8f * s, uy = 0.6f, uz = rz * 0.8f * s, wx = -rx * 0.6f * s, wy = 0.8f, wz = -rz * 0.6f * s; int n = 20; float head = out(e * 4 - (s + 1) * 0.25f), h = 3.1f * p;
            if (head <= 0.05f) continue;
            for (int i = 0; i < n; i++) { float f = i / (n - 1f) * head, q = mix(h, -h * 0.55f, f), bow = sin(PI * f) * 0.55f * p; X[i] = ux * q + wx * bow; Y[i] = 0.55f * p + uy * q * 0.8f + wy * bow * 0.5f; Z[i] = uz * q + wz * bow; W[i] = 0.65f * p * sin(PI * clamp(0.03f + 0.94f * i / (n - 1f))) * (1 - 0.6f * smooth((e - 0.4f) * 2)); A[i] = wx; B[i] = wy; C[i] = wz; }
            silk(m, n, 0.3f * s, s < 0 ? BLUE : AQUA, left);
        }
        for (int k = 0; k < 2; k++) { float w = clamp(e * 1.7f - k * 0.25f); if (w > 0 && w < 1) { ring(m, 0, -0.9f + 0.2f * k, 0, 2.8f * p * out(w), 0.28f * p, k == 0 ? PALE : AQUA, 1 - w); m.wave(0, 0.2f, 0, rz, 0, rx, 2.6f * p, w, alpha(k == 0 ? WHITE : AQUA, 0.9f)); } }
        m.light(0, 0.55f * p, 0, 2.0f * p, PALE, clamp(1 - e * 3.5f));
        splash(m, 0, 0.3f, 0, 2.6f * p, 2.0f * p, e, 18, 6, 0.12f * p);
    }

    /** A missile turned back: the two blades snap into a cross and fling it off the way it came. */
    private void parry(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), o = out(e * 3), left = 1 - smooth((e - 0.5f) / 0.5f);
        float yaw = (float) Math.atan2(m.eye(0), m.eye(2)), rx = cos(yaw), rz = -sin(yaw);
        for (int s = -1; s < 2; s += 2) blade(m, -rx * 1.15f * s * p, -0.85f * p, -rz * 1.15f * s * p, rx * 0.72f * s, 0.7f, rz * 0.72f * s, 0.052f * p, left);
        sweep(m, 0, -0.2f * p, 0, rx, 0, rz, 0, 1, 0, p * (1.5f + 0.8f * o), -0.25f, -0.25f + 3.65f * o, 0.42f * p, 0, 0.2f, AQUA, left);
        m.light(0, 0, 0, 1.7f * p, PALE, clamp(1 - e * 2.5f));
        for (int k = 0; k < 2; k++) { float w = clamp(e * 1.5f - k * 0.2f); if (w > 0 && w < 1) m.wave(0, 0, 0, rz, 0, rx, (1.7f + 0.7f * k) * p, w, alpha(k == 0 ? WHITE : AQUA, 0.95f)); }
        for (int i = 0, n = m.some(10, 5); i < n; i++) { float a = i * 2.4f, c = cos(a), s = sin(a), d = 0.4f + 2.2f * o; m.streak(STREAK, true, rx * c * d * p, s * d * p, rz * c * d * p, rx * c * 0.8f * p * (1 - e), s * 0.8f * p * (1 - e), rz * c * 0.8f * p * (1 - e), 0.07f * p, alpha(AQUA, 0), alpha(WHITE, left)); }
        splash(m, 0, 0, 0, 1.8f * p, 1.0f * p, e, 12, 4, 0.09f * p);
    }

    /** A blow finds nobody: ink figures of him slide off both ways and a ripple stays behind. */
    private void dodge(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), o = out(e * 1.6f), yaw = (float) Math.atan2(m.eye(0), m.eye(2)), rx = cos(yaw), rz = -sin(yaw);
        float off = smooth((len(m.eye(0), 0, m.eye(2)) - 1.4f) / 1.2f);                            // he himself stands beside it: nothing before his own eyes
        if (off > 0.05f) dancer(m, 0, -1, 0, 0.06f, PI / 2, 0.6f, alpha(0xFF2A3A68, 0.9f * off * (1 - smooth(e * 1.2f))), -99, 2.4f * (1 - 0.6f * e));
        for (int s = -1; s < 2; s += 2) dancer(m, rx * s * 1.3f * o, -1, rz * s * 1.3f * o, 0.06f, PI / 2, 0.6f + s * 1.4f * o, alpha(s < 0 ? AQUA : PALE, 0.6f * off * (1 - e)), -99, 99);
        ring(m, 0, -0.95f, 0, 2.6f * p * o, 0.15f, PALE, 1 - e);
        sweep(m, 0, 0.1f, 0, 1, 0, 0, 0, 0, 1, 1.4f * p, e * 5, e * 5 + 4.2f * (1 - e), 0.25f * p, 0.55f, 0.2f, AQUA, 1 - e);
    }
}
