package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;
import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Light Magic and Moonlight Magic, one drawing for every spell: golden-white solid light (swords, arrows, a king), and blue and red moons. */
final class LightSpells extends MagicArt {
    private static final String[] PAGES = {"judgment", "divine_punishment", "healing_ray", "lamp_of_avior", "light_speed", "bright_judgment_whip",
            "heaven_splitting_flash", "arrows_of_judgment", "avior_lamp", "absolute_monarch", "karna_crescent_cut", "karna_bewitching_moonlight",
            "karna_full_moon_shell", "karna_crescent_cut_full_moon", "karna_lunatic_crisis", "karna_gibbous_ray", "quintet_sword_of_judgment", "storm_of_light_imperial_swords"};
    private static final int KIT = NAMES.length - 1;
    private static final PaintFigure SWORD = new PaintFigure("light_sword", KIT), ARROW = new PaintFigure("light_arrow", KIT), IMPERIAL = new PaintFigure("light_imperial", KIT),
            STEP = new PaintFigure("light_step", KIT), KING = new PaintFigure("light_monarch", KIT);
    private static final int EDGE = 0xFFFFB81C, DEEP = 0xFFE08808, LEMON = 0xFFFFE458, WARM = 0xFFFFF3A0, CORE = 0xFFFFFFFF, GLOW = 0xFFFFD040, INK = 0xFF120E18;
    private static final int MDARK = 0xFF34449E, MTINT = 0xFF8FA6FF, MPALE = 0xFFF2F6FF, RDARK = 0xFF5A0616, RTINT = 0xFFE83C50, RPALE = 0xFFFFE0DC, NIGHT = 0xFF121A48;

    @Override String[] pages() { return PAGES; }

    // ------------------------------------------------------------------ shared pieces
    /** A modelled thing with its front along d, rolled round its own length. */
    private static void fig(MagicMesh m, PaintFigure f, float x, float y, float z, float dx, float dy, float dz, float size, float roll, float left) {
        if (left < 0.02f || size < 0.001f) return;
        PaintFigure.rest(); PaintFigure.bend(0, 0, 0, roll);
        f.draw(m, x, y, z, size, (float) Math.atan2(dx, dz), -(float) Math.asin(dy / Math.max(1e-4f, len(dx, dy, dz))), -999, 999, 0.1f, alpha(CORE, left));
    }
    /** A flat-coloured see-through ring of a turned body (set rings, then {@link #skin}). */
    private static void skin(MagicMesh m, boolean glow, float x, float y, float z, float ax, float ay, float az, int sides) { m.turned(SOFT, glow, x, y, z, ax, ay, az, sides, 0, 0, 0.5f, 0.5f, 0, EVEN); }
    /** A firm spike from its foot: gold, or any two colours. */
    private static void spike(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float half, int dark, int light, float left) {
        if (left > 0.04f) point3(m, x, y, z, dx, dy, dz, half, half * 0.7f, 0.22f, 0.6f, 4, 0.6f, dark, light, left);
    }
    /** A star-shaped glint: four thin rays turned to you and a small white heart. */
    private static void glint(MagicMesh m, float x, float y, float z, float r, float turn, int col, float left) {
        if (left < 0.04f || r < 0.03f) return;
        m.sprite(SOFT, true, x, y, z, r * 0.7f, 0, alpha(col, 0.8f * left)); m.sprite(SPARK, true, x, y, z, r, turn, alpha(CORE, left)); m.sprite(SPARK, true, x, y, z, r * 0.6f, turn + 0.78f, alpha(col, left));
    }
    /** A flat ring on the ground, with its glow. */
    private static void ground(MagicMesh m, float x, float y, float z, float r, float bar, float turn, int dark, int light, float left) {
        if (r < 0.05f || left < 0.04f) return; hoop(m, x, y, z, 0, 1, 0, r, bar, bar * 0.5f, turn, 30, dark, light, left);
        m.ring(0, r * 0.86f, alpha(light, 0)); m.ring(0, r, alpha(light, 0.45f * left)); m.ring(0, r * 1.14f, alpha(light, 0)); skin(m, true, x, y + 0.02f, z, 0, 1, 0, 30);
    }
    /** A crescent of hard light: u is the way its back looks, v the way its horns lie. */
    private static void crescent(MagicMesh m, float x, float y, float z, float ux, float uy, float uz, float vx, float vy, float vz, float r, int dark, int tint, int pale, float left) {
        if (r < 0.03f || left < 0.04f) return;
        float k = 1 / Math.max(1e-5f, len(ux, uy, uz)); ux *= k; uy *= k; uz *= k; k = ux * vx + uy * vy + uz * vz; vx -= ux * k; vy -= uy * k; vz -= uz * k; k = 1 / Math.max(1e-5f, len(vx, vy, vz)); vx *= k; vy *= k; vz *= k;
        float nx = uy * vz - uz * vy, ny = uz * vx - ux * vz, nz = ux * vy - uy * vx; int n = m.some(14, 7);
        for (int i = 0; i <= n; i++) {
            float a = (i * 2f / n - 1) * 1.95f, f = cos(a / 1.95f * PI / 2), c = cos(a), s = sin(a);
            for (int j = 0; j < 5; j++) {
                float q = r * (j == 0 || j == 4 ? 1 : j == 2 ? 1 - 0.62f * f : 1 - 0.26f * f), h = j == 1 ? 0.13f * r * f : j == 3 ? -0.13f * r * f : 0;
                int col = j == 2 ? blend(dark, tint, 0.4f * (1 - f)) : j == 0 || j == 4 ? pale : blend(tint, pale, 0.25f * f);
                m.node(x + (ux * c + vx * s) * q + nx * h - ux * 0.55f * r, y + (uy * c + vy * s) * q + ny * h - uy * 0.55f * r, z + (uz * c + vz * s) * q + nz * h - uz * 0.55f * r, 0.4f, 0.4f, alpha(col, left));
            }
        }
        m.net(MOON, false, 5);
        m.halo(x, y, z, 0.35f * r, 1.3f * r, alpha(tint, 0.38f * left));
    }
    private static final float[] CR = {0.5f, 0.6f, 0.62f, 0.34f, -0.6f, 0.3f, 0.74f, 0.24f, 0.1f, -0.5f, 0.86f, 0.30f, -0.85f, -0.3f, 0.43f, 0.22f, -0.2f, 0.85f, -0.48f, 0.26f, -0.75f, -0.35f, -0.55f, 0.28f, -0.9f, 0.2f, -0.3f, 0.36f};
    /** A moon with its craters; {@code shadeAt} -1 = full, towards 1 more of it lies in shadow (seen from the caster's side). */
    private static void moon(MagicMesh m, float x, float y, float z, float r, float spin, float shadeAt, int dark, int tint, int pale, float left) {
        if (r < 0.04f || left < 0.04f) return; int n = m.some(r > 0.8f ? 26 : 18, 9), rows = m.some(r > 0.8f ? 16 : 10, 6); float cs = cos(spin), sn = sin(spin);
        for (int i = 0; i <= rows; i++) for (int k = 0; k <= n; k++) {
            float a = PI * i / rows, b = TAU * (k % n) / n, px = sin(a) * cos(b), py = cos(a), pz = sin(a) * sin(b), hole = 0;
            for (int q = 0; q < CR.length; q += 4) { float d = len(px - CR[q], py - CR[q + 1], pz - CR[q + 2]) / CR[q + 3]; if (d < 1.25f) hole = Math.max(hole, d < 0.86f ? 1 : d < 1.0f ? 0.5f : -0.5f); }
            float wx = px * cs + pz * sn, wz = pz * cs - px * sn, q = r * (1 - 0.035f * hole);
            int col = blend(blend(tint, pale, 0.5f + 0.5f * py), hole < 0 ? pale : blend(dark, tint, 0.55f), Math.abs(hole) * 0.65f);
            col = blend(col, dark, smooth((shadeAt - (wz * 0.9f - py * 0.3f) - 1) * 4 + 0.5f));
            m.node(x + wx * q, y + py * q, z + wz * q, 0.4f, 0.4f, alpha(col, left));
        }
        m.net(MOON, false, n + 1); m.halo(x, y, z, 0.6f * r, 2.0f * r, alpha(tint, 0.55f * left));
    }
    /** A closing sphere of dark moon-mana: its wall only shows along its outline, so it never blinds the one inside. {@code up} 0..1 builds it from the ground. */
    private static void shell(MagicMesh m, float cy, float R, float up, int rim, boolean ribs, float t, float left) {
        if (up < 0.03f || left < 0.04f) return;
        boolean inside = FlowParts.len(m.eye(0), m.eye(1) - cy, m.eye(2)) < R;
        for (int pass = inside ? 1 : 0; pass < 2; pass++) {
            for (int i = 0; i <= 9; i++) { float a = -1.25f + (PI / 2 + 1.25f) * up * i / 9; m.ring(sin(a) * R * (pass == 0 ? 0.985f : 1), cos(a) * R * (pass == 0 ? 0.985f : 1) + 0.01f, alpha(pass == 0 ? NIGHT : blend(rim, NIGHT, 0.35f), left * (pass == 0 ? 0.24f : 0.95f))); }
            m.turned(SOFT, false, 0, cy, 0, 0, 1, 0, 30, 0, 0, 0.5f, 0.5f, 0, pass == 0 ? EVEN : RIM);
        }
        for (int k = 0; k < 3 && ribs && !inside; k++) { float a = k * PI / 3 + t * 0.03f; hoop(m, 0, cy, 0, cos(a), 0, sin(a), R, 0.035f, 0.035f, -PI / 2, 26, NIGHT, rim, left * smooth(up * 3 - 2)); }
    }

    // ------------------------------------------------------------------ cast
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        switch (spell) {
            case 0 -> judgment(m, t, dur, len, p);
            case 2 -> healThread(m, t, dur, len, p);
            case 4 -> lightSpeed(m, t, dur, len, p);
            case 5 -> whips(m, t, dur, len, p);
            case 6 -> flash(m, t, dur, len, p);
            case 8 -> lamp(m, t, dur, len, p);
            case 9 -> blow(m, t, dur, len, p);
            case 10 -> crescentCut(m, t, dur, len, p);
            case 11 -> bewitchWave(m, t, dur, len, p);
            case 13 -> erratic(m, t, dur, len, p);
            case 14 -> lunatic(m, t, dur, len, p);
            case 15 -> gibbous(m, t, dur, len, p);
            case 16 -> quintet(m, t, dur, len, p);
            case 17 -> imperial(m, t, dur, len, p);
            default -> { return false; }
        }
        return true;
    }

    /** Light Sword of Judgment: shards rise in an arc beside you, leave one after another, and each ends in a golden cross-slash. */
    private void judgment(MagicMesh m, float t, float dur, float len, float p) {
        int n = m.some(6, 4); float s = 0.056f * p;
        for (int k = 0; k < n; k++) {
            float f = (k / (n - 1f)) * 2 - 1, x0 = 2.4f, y0 = 0.3f + 0.6f * (1 - f * f), z0 = f * 2.3f * p, go = 3 + k, d = Math.max(0.1f, FlowParts.len(len - x0, y0, z0)), fly = d / 5.5f;
            float dx = (len - x0) / d, dy = -y0 / d, dz = -z0 / d, rise = ease((t + 1) / 4), u = t - go;
            if (u < fly) {
                float q = Math.max(0, u) * 5.5f, x = x0 + dx * q, y = y0 + dy * q - (1 - rise) * 0.9f, z = z0 + dz * q, tilt = u < 0 ? 0.22f : 0;
                fig(m, SWORD, x, y, z, dx, dy + tilt, dz, s * (0.55f + 0.45f * rise), f * 0.5f, rise);
                m.halo(x, y, z, 0.4f, 0.8f * p, alpha(GLOW, 0.6f * rise));
                if (u > 0) { float back = Math.min(q, 5); m.streak(SOFT, false, x - dx * back, y - dy * back, z - dz * back, dx * back, dy * back, dz * back, 0.16f * p, alpha(EDGE, 0), alpha(GLOW, 0.85f)); m.streak(SOFT, true, x - dx * back * 0.6f, y - dy * back * 0.6f, z - dz * back * 0.6f, dx * back * 0.6f, dy * back * 0.6f, dz * back * 0.6f, 0.07f * p, alpha(CORE, 0), CORE); }
                else glint(m, x + dx * 1.2f, y + dy * 1.2f, z + dz * 1.2f, 0.35f * p * sin(PI * clamp(t / go)), t * 0.3f, GLOW, 1);
            } else {
                float age = u - fly; if (age > 14 || k > 3) continue;
                float left = 1 - smooth((age - 8) / 6), L = p * (2.7f + 0.4f * (k % 2)) * ease(age / 2), a = 0.7f + 0.55f * k;
                for (int e = 0; e < 2; e++) {
                    float g = a + e * PI / 2, cy = cos(g) * L, cz = sin(g) * L, w = 0.26f * p * left;
                    for (int side = -1; side < 2; side += 2) { spike(m, len - 0.05f * k, 0, 0, 0, cy * side, cz * side, w, DEEP, LEMON, left); m.streak(SOFT, true, len, 0, 0, 0, cy * side * 1.15f, cz * side * 1.15f, w * 1.1f, alpha(CORE, left), alpha(GLOW, 0)); }
                }
                glint(m, len - 0.2f, 0, 0, 0.9f * p * (1 - smooth(age / 6)), a, GLOW, left); ripple(m, len, 0, 0, 1, 0, 0, 2.8f * p, age / 8, WARM);
            }
        }
    }

    /** Healing Ray of Light (the throw): a soft ray arches to the one you heal, a bead of white light riding it. */
    private void healThread(MagicMesh m, float t, float dur, float len, float p) {
        float go = ease(t / (dur * 0.55f)), left = 1 - smooth((t - dur * 0.6f) / (dur * 0.4f));
        for (int o = 0; o < 3; o++) {
            for (int i = 0; i <= 14; i++) { float f = i / 14f * go, x = 0.8f + (len - 0.8f) * f, y = -0.35f * (1 - f) + 1.3f * sin(PI * f) * p; m.point(x, y, 1.2f * sin(PI * f) * p, (o == 0 ? 0.6f : o == 1 ? 0.24f : 0.09f) * p * (0.5f + f), alpha(o == 0 ? GLOW : o == 1 ? WARM : CORE, left * (o == 0 ? 0.6f : 1))); }
            m.ribbon(o == 1 ? MOON : SOFT, o != 1, 0, 0.5f);
        }
        ripple(m, 1.6f, -0.2f, 0, 1, 0, 0, 2.6f * p, t / (dur * 0.8f), WARM);
        for (int i = 0, n = m.some(8, 4); i < n; i++) { float a = i * TAU / n, q = (0.7f + 1.1f * go) * p; plus(m, 1.6f, -0.2f + sin(a) * q, cos(a) * q, 0.24f * p * (1 - smooth(t / dur)), left); }
        float x = 0.8f + (len - 0.8f) * go, y = -0.35f * (1 - go) + 1.3f * sin(PI * go) * p;
        glint(m, x, y, 1.2f * sin(PI * go) * p, 1.4f * p, t * 0.2f, GLOW, left);
        for (int i = 0, n = m.some(8, 4); i < n; i++) { float f = rnd(i, 3) * go, w = t * 0.05f + i; m.sprite(SPARK, true, 0.8f + (len - 0.8f) * f, -0.35f * (1 - f) + 1.3f * sin(PI * f) * p + 0.25f * sin(w * 4), 1.2f * sin(PI * f) * p + 0.25f * cos(w * 3), 0.1f * p, w, alpha(WARM, left)); }
    }

    /** Light Speed: you go as a jagged blade of light, your own shape left standing at every turn of it, cuts where you passed. */
    private void lightSpeed(MagicMesh m, float t, float dur, float len, float p) {
        float go = ease(t / 2.5f), fade = smooth((t - 4) / (dur - 4)), x0 = 1.8f;
        for (int i = 0; i < 4; i++) {                                                        // the shapes left behind, each one going out later than the one before
            float x = len * (0.2f * i + 0.2f), z = turnZ(i + 1) * p, left = (t > 0.5f * i ? 1 : 0) * (1 - smooth((t - 3 - 1.8f * i) / 6));
            if (x < x0 || left <= 0) continue;
            fig(m, STEP, x, -1.35f, z, len * 0.2f, 0, turnZ(i + 2) - turnZ(i + 1), 0.066f * p, 0, left * (0.6f + 0.13f * i));
            m.sprite(SOFT, true, x, -0.3f, z, 1.1f * p, 0, alpha(GLOW, 0.4f * left));
        }
        float w = 0.34f * p * (1 - fade);
        for (int i = 0; i < 5 && w > 0.01f && i < go * 5; i++) {
            float a = len * 0.2f * i, b = len * 0.2f * (i + 1), za = turnZ(i) * p, zb = turnZ(i + 1) * p; if (b <= x0) continue; if (a < x0) { a = x0; za = zb * 0.5f; }
            m.streak(SOFT, false, a, -0.3f, za, b - a, 0, zb - za, w * 2.1f, alpha(GLOW, 0.8f), alpha(GLOW, 0.8f)); m.streak(MOON, false, a, -0.3f, za, b - a, 0, zb - za, w * 0.55f, WARM, WARM); m.streak(SOFT, true, a, -0.3f, za, b - a, 0, zb - za, w, CORE, CORE);
            glint(m, b, -0.3f, zb, 0.8f * p * (1 - fade), i, GLOW, 1);
        }
        for (int i = 0, n = m.some(10, 5); i < n && w > 0.01f; i++) { float y = -1.2f + 1.7f * rnd(i, 4), z = 2.0f * (rnd(i, 5) - 0.5f), a = x0 + (len - x0) * rnd(i, 6) * go; m.streak(SOFT, true, a, y, z, Math.min(len - a, 4), 0, 0, 0.05f * p * (1 - fade), alpha(GLOW, 0), alpha(CORE, 1)); }
        if (t > 2) fig(m, STEP, len, -1.35f, 0, 1, 0, 0, 0.075f * p, 0, 1 - smooth((t - 8) / (dur - 8)));
        for (int k = 0; k < 3; k++) {                                                        // the cuts
            float x = len * (0.3f + 0.2f * k), age = t - 2 - k, left = 1 - smooth((age - 3) / 5); if (age < 0 || x < x0) continue;
            float a = (k % 2 == 0 ? 0.75f : -0.75f), L = 1.8f * p * ease(age / 2);
            spike(m, x, -0.3f, 0, 0, cos(a) * L, sin(a) * L, 0.14f * p * left, DEEP, WARM, left); spike(m, x, -0.3f, 0, 0, -cos(a) * L, -sin(a) * L, 0.14f * p * left, DEEP, WARM, left);
        }
        glint(m, len, -0.3f, 0, 2.4f * p * ease((t - 2) / 3), t * 0.15f, GLOW, t > 2 ? 1 - smooth((t - 4) / 7) : 0);
        ripple(m, len, -1.3f, 0, 0, 1, 0, 2.6f * p, (t - 2) / (dur - 2), WARM);
    }
    /** How far to the side the i-th turn of the light-step lies. */
    private static float turnZ(int i) { return i <= 0 || i >= 5 ? 0 : i % 2 == 1 ? 0.95f : -0.95f; }

    /** Bright Judgment Whip: three long curling lashes unroll from the hand, one after another, and crack at their tips. */
    private void whips(MagicMesh m, float t, float dur, float len, float p) {
        for (int w = 0; w < 3; w++) {
            float u = t - w * 3.5f; if (u < 0) continue;
            float grow = ease(u / 4.5f), left = 1 - smooth((u - 8) / 4); if (left < 0.04f) continue;
            float yaw = (w - 1) * 0.42f, c = cos(yaw), s = sin(yaw), lash = sin(u * 0.45f) * (w == 1 ? -1 : 1);
            int n = m.some(24, 14);
            for (int o = 0; o < 3; o++) {
                for (int i = 0; i <= n; i++) {
                    float f = i / (float) n * grow, d = 1.6f + (len - 1.6f) * f, curl = 2.0f * p * f * (1 - 0.45f * grow) + 0.8f * p * f, a = f * 9 - u * 0.75f + w * 2.1f;
                    float x = d * c + 0.25f * curl * cos(a), y = -0.45f + 0.35f * f + curl * sin(a) * 0.8f + (w == 1 ? 0.6f * sin(PI * f) : 0), z = d * s + curl * cos(a) * 0.7f + lash * f * f * 1.2f;
                    float half = (0.06f + 0.22f * smooth(f * 5)) * p * (1 - 0.6f * f);
                    m.point(x, y, z, half * (o == 0 ? 3.2f : o == 1 ? 1.25f : 0.42f), alpha(o == 0 ? GLOW : o == 1 ? (i % 4 < 2 ? EDGE : LEMON) : CORE, o == 0 ? 0.55f * left : left));
                    if (o == 2) { X[0] = x; Y[0] = y; Z[0] = z; if (i % 5 == 3 && i < n) spike(m, x, y, z, -0.3f * p * sin(a), 0.3f * p * cos(a), 0.18f * p, 0.07f * p * left, DEEP, WARM, left); }
                }
                m.ribbon(o == 1 ? MOON : SOFT, o != 1, 0, 0.5f);
            }
            glint(m, X[0], Y[0], Z[0], (0.3f + 1.1f * sin(PI * clamp((u - 3.5f) / 5))) * p, u * 0.3f + w, GLOW, left);
            ripple(m, X[0], Y[0], Z[0], 1, 0, 0, 1.3f * p, (u - 4) / 6, WARM);
        }
    }

    /** Heaven-Splitting Flash: light is drawn to one point, then a huge beam with bright stars along it cuts the sky open. */
    private void flash(MagicMesh m, float t, float dur, float len, float p) {
        float charge = 8;
        if (t < charge + 1) {
            float g = ease(t / charge);
            m.orb(MOON, false, 2.2f, -0.35f, 0, 0.34f * p * g, 0, WARM, EVEN, 12); m.halo(2.2f, -0.35f, 0, 0.3f, 1.2f * p * g, alpha(GLOW, 0.9f)); glint(m, 2.2f, -0.35f, 0, 1.0f * p * g, t * 0.35f, GLOW, 1);
            hoop(m, 2.2f, -0.35f, 0, 1, 0, 0, p * (2.5f - 1.7f * g), 0.07f, 0.06f, t * 0.3f, 20, DEEP, LEMON, g); hoop(m, 2.2f, -0.35f, 0, 0.3f, 1, 0, p * (2.9f - 2.0f * g), 0.06f, 0.06f, -t * 0.3f, 20, DEEP, LEMON, g);
            for (int i = 0, n = m.some(14, 7); i < n; i++) { float f = frac(rnd(i, 1) + t * 0.13f), q = 2.4f * p * (1 - f), a = i * 2.4f; m.streak(SOFT, true, 2.2f + 1.2f * q * (rnd(i, 2) - 0.3f), -0.35f + sin(a) * q, cos(a) * q, 0, -sin(a) * q * 0.35f, -cos(a) * q * 0.35f, 0.05f * p, alpha(GLOW, 0), alpha(CORE, g)); }
        }
        float u = t - charge; if (u < 0) return;
        ripple(m, 2.2f, -0.35f, 0, 1, 0, 0, 3.4f * p, u / 8, WARM);
        float open = ease(u / 1.8f), left = 1 - smooth((u - 9) / (dur - charge - 9)), end = 2.2f + (len - 2.2f) * open, R = 1.6f * p * left * (1 + 0.07f * sin(t * 2.1f)) * (0.7f + 0.3f * open);
        if (left < 0.03f) return;
        float x7 = Math.min(end, 8.5f);
        m.ring(2.2f, 0.12f * p, alpha(EDGE, 0.9f)); m.ring(x7 * 0.6f + 1, 0.75f * R, alpha(GLOW, 0.72f * left)); m.ring(x7, R, alpha(GLOW, 0.62f * left)); m.ring(end, R, alpha(GLOW, 0.62f * left)); m.ring(end + 0.6f * R, 0.05f, alpha(CORE, left)); skin(m, false, 0, -0.75f, 0, 1, 0, 0, 20);
        m.ring(2.2f, 0.08f * p, CORE); m.ring(x7, 0.42f * R, alpha(CORE, left)); m.ring(end, 0.42f * R, alpha(CORE, left)); m.ring(end + 0.4f * R, 0.02f, CORE); skin(m, false, 0, -0.75f, 0, 1, 0, 0, 12);
        for (int k = 0; k < 2; k++) { for (int i = 0; i <= 24; i++) { float x = 2.6f + (end - 2.6f) * i / 24f, a = x * 0.55f - t * 1.1f + k * PI, q = R * 1.18f * smooth((x - 2) / 5); m.point(x, -0.75f + sin(a) * q, cos(a) * q, 0.14f * p * left, alpha(k == 0 ? EDGE : LEMON, left)); } m.ribbon(MOON, false, 0, 0.5f); }
        for (int i = 0, n = m.some(9, 5); i < n; i++) {                                      // the bright points that run along it
            float x = 5 + (len - 5) * frac(i / (float) n + u * 0.045f); if (x > end) continue; float a = i * 2.2f + t * 0.2f, q = R * 1.05f;
            float y = -0.75f + sin(a) * q * 0.4f, z = cos(a) * q * 0.4f, L = (1.2f + 0.6f * (i % 2)) * p * left;
            for (int e = -1; e < 2; e += 2) { spike(m, x, y, z, 0, L * 1.9f * e, 0, 0.13f * p * left, DEEP, WARM, left); spike(m, x, y, z, 0, 0, L * 1.9f * e, 0.13f * p * left, DEEP, WARM, left); }
            glint(m, x, y, z, 0.85f * p, t * 0.25f + i, GLOW, left);
        }
        float split = ease((u - 0.5f) / 3) * left;                                           // heaven splits: a wall of light rises straight up off the whole length of the beam
        for (int o = 0; o < 2 && split > 0.02f; o++) {
            for (int i = 0; i <= 16; i++) { float f = i / 16f, x = 5 + (end - 5) * f, top = (1.5f + 7.5f * f * f) * split; m.node(x, -0.75f, 0, 0.5f, 0.5f, alpha(o == 0 ? GLOW : CORE, (o == 0 ? 0.75f : 0.9f) * left)); m.node(x, -0.75f + R + top * (o == 0 ? 1 : 0.55f), 0, 0.5f, 0.5f, alpha(o == 0 ? EDGE : WARM, 0.1f * left)); }
            m.net(SOFT, o == 1, 2);
        }
        for (int e = -1; e < 2; e += 2) spike(m, len, -0.75f, 0, 0, e * (e > 0 ? 12 : 3.5f) * split, 0, 0.45f * p * split, DEEP, WARM, left);
        glint(m, len, -0.75f, 0, 3.6f * p * open, t * 0.1f, GLOW, left); ripple(m, len, -0.75f, 0, 1, 0, 0, 4.6f * p, u / 9, WARM); sparks(m, len, -0.75f, 0, 3.2f * p, u / 11, 18, 4, CORE, GLOW);
    }

    /** The lamp: a white heart in a golden cage of two hoops, a little crown of points. */
    private void lantern(MagicMesh m, float x, float y, float z, float r, float t, float left) {
        m.orb(MOON, false, x, y, z, 0.6f * r, 0, alpha(WARM, left), EVEN, 12);
        hoop(m, x, y, z, cos(t * 0.35f), 0.3f, sin(t * 0.35f), r, 0.09f * r, 0.09f * r, 0, 14, DEEP, LEMON, left);
        hoop(m, x, y, z, 0.2f, sin(t * 0.3f), cos(t * 0.3f), r * 1.12f, 0.08f * r, 0.08f * r, 0, 14, DEEP, LEMON, left);
        for (int e = -1; e < 2; e += 2) { spike(m, x, y + e * r, z, 0, e * r * 1.1f, 0, 0.2f * r, DEEP, WARM, left); spike(m, x, y, z + e * r, 0, 0, e * r * 0.9f, 0.17f * r, DEEP, WARM, left); }
        m.halo(x, y, z, 0.3f, 2.6f * r, alpha(GLOW, 0.8f * left)); glint(m, x, y, z, 1.4f * r, -t * 0.12f, GLOW, left);
    }
    /** Lamp of Avior: the light gathers into a small lamp, which is then thrown. */
    private void lamp(MagicMesh m, float t, float dur, float len, float p) {
        float g = ease(t / 7), u = Math.max(0, t - 8), x = Math.min(len, 2.1f + u * 2.6f), y = -0.1f + 0.45f * (1 - clamp(u / 4)), r = 0.9f * p * (0.3f + 0.7f * g);
        if (t > dur - 1) return;
        if (u <= 0) for (int i = 0, n = m.some(14, 7); i < n; i++) { float f = frac(rnd(i, 1) + t * 0.11f), q = 2.0f * p * (1 - f), a = i * 2.4f; m.streak(SOFT, true, 2.1f + q * (rnd(i, 2) - 0.5f), y + sin(a) * q, cos(a) * q, 0, -sin(a) * q * 0.4f, -cos(a) * q * 0.4f, 0.05f * p, alpha(GLOW, 0), CORE); }
        else {
            float back = Math.min(x - 1.6f, 7);
            m.streak(SOFT, false, x - back, y, 0, back, 0, 0, 0.85f * p, alpha(EDGE, 0), alpha(GLOW, 0.85f)); m.streak(SOFT, true, x - back * 0.8f, y, 0, back * 0.8f, 0, 0, 0.3f * p, alpha(CORE, 0), CORE);
            for (int k = 0; k < 2; k++) { for (int i = 0; i <= 12; i++) { float f = i / 12f, a = f * 6 - t * 1.2f + k * PI, q = 0.85f * p * f; m.point(x - back * (1 - f), y + sin(a) * q, cos(a) * q, 0.07f * p * f, alpha(LEMON, f)); } m.ribbon(MOON, false, 0, 0.5f); }
        }
        ripple(m, 2.1f, y, 0, 1, 0, 0, 2.6f * p, u <= 0 ? 0 : u / 6, WARM);
        lantern(m, x, y, 0, r * (1 + 0.3f * clamp(u / 3)), t, 1);
    }

    /** The Monarch's blow: a great sword of light falls from the giant's height onto the foe. */
    private void blow(MagicMesh m, float t, float dur, float len, float p) {
        float go = smooth(t / 3.5f), left = 1 - smooth((t - 5) / (dur - 5)), tx = len * go, ty = 1.8f * (1 - go), d = FlowParts.len(len, -1.8f, 0), dx = len / d, dy = -1.8f / d, s = 0.12f * p;
        fig(m, IMPERIAL, tx - dx * 29 * s, ty - dy * 29 * s, 0, dx, dy, 0, s, 0, left);
        m.halo(tx - dx * 1.6f, ty - dy * 1.6f, 0, 0.6f, 1.7f * p, alpha(GLOW, 0.6f * left));
        float back = Math.min(len, 6) * (1 - smooth((t - 3) / 4));
        if (back > 0.1f) { m.streak(SOFT, false, tx - dx * back, ty - dy * back, 0, dx * back, dy * back, 0, 0.6f * p, alpha(EDGE, 0), alpha(GLOW, 0.8f)); m.streak(SOFT, true, tx - dx * back, ty - dy * back, 0, dx * back, dy * back, 0, 0.18f * p, alpha(CORE, 0), CORE); }
        float u = t - 3.5f; if (u < 0) return;
        glint(m, len, 0, 0, 1.6f * p * ease(u / 2), 0.4f, GLOW, left); ripple(m, len, -1, 0, 0, 1, 0, 2.6f * p, u / (dur - 3.5f), WARM); sparks(m, len, 0, 0, 2.0f * p, u / (dur - 3.5f), 14, 7, CORE, EDGE);
    }

    /** Crescent Cut: three great crescents leave the hand in a fan, the middle one blue, the two beside it red. */
    private void crescentCut(MagicMesh m, float t, float dur, float len, float p) {
        float go = ease(t / 6), left = 1 - smooth((t - dur + 6) / 6);
        glint(m, 1.8f, -0.2f, 0, 0.9f * p * (1 - smooth(t / 4)), 0.3f, MTINT, 1);
        for (int k = -1; k <= 1; k++) {
            float yaw = k * 0.245f, c = cos(yaw), s = sin(yaw), d = 1.9f + (len - 1.9f) * go * (k == 0 ? 1 : 0.95f), x = c * d, z = s * d, r = (k == 0 ? 2.7f : 2.3f) * p * ease((t + 1) / 3);
            int dk = k == 0 ? MDARK : RDARK, tn = k == 0 ? MTINT : RTINT, pl = k == 0 ? MPALE : RPALE;
            float side = k == 0 ? 0.75f : -k * 0.78f;
            crescent(m, x, -0.1f, z, 0.4f, 0.12f * k, side, -0.12f * k, 1, k == 0 ? 0 : -0.3f * k, r, dk, tn, pl, left);
            float back = Math.min(d - 1.6f, 6) * (1 - smooth((t - 4) / 7));
            if (back > 0.1f) for (int e = -1; e <= 1; e++) m.streak(SOFT, false, x - c * back, -0.1f + e * 0.75f * r, z - s * back, c * back, 0, s * back, (e == 0 ? 0.30f : 0.10f) * p, alpha(tn, 0), alpha(e == 0 ? tn : pl, 0.8f * left));
            float u = t - 6; if (u < 0) continue;
            ripple(m, c * len, -0.1f, s * len, c, 0, s, 1.6f * p, u / 9, tn);
            for (int i = 0, n = m.some(6, 3); i < n; i++) { float a = i * 1.1f + k, q = 1.9f * p * ease(u / 8); m.sprite(SPARK, true, c * len, -0.1f + sin(a) * q, s * len + cos(a) * q, 0.22f * p * (1 - smooth(u / 9)), a, alpha(pl, left)); }
        }
    }

    /** Bewitching Moonlight (the reach): a small moon drifts to the foe, a waving veil of moonlight behind it. */
    private void bewitchWave(MagicMesh m, float t, float dur, float len, float p) {
        float go = ease(t / (dur * 0.7f)), left = 1 - smooth((t - dur * 0.7f) / (dur * 0.3f)), x = 1.8f + (len - 1.8f) * go;
        for (int k = 0; k < 3; k++) {
            for (int i = 0; i <= 18; i++) { float f = i / 18f, a = f * 9 - t * 0.9f + k * TAU / 3, q = 2.0f * p * sin(PI * f); m.point(1.4f + (x - 1.4f) * f, -0.3f * (1 - f) + 0.6f * sin(PI * f) + sin(a) * q, cos(a) * q, (0.1f + 0.3f * f) * p, alpha(k == 0 ? MPALE : k == 1 ? MTINT : MDARK, left * smooth(f * 3))); }
            m.ribbon(MOON, false, 0, 0.5f);
        }
        ripple(m, 1.6f, -0.2f, 0, 1, 0, 0, 2.4f * p, t / (dur * 0.8f), MTINT);
        moon(m, x, 0.1f * sin(t), 0, 1.1f * p * ease(t / 3), t * 0.2f, -1, MDARK, MTINT, MPALE, left);
    }

    /** One of the crescents the shell throws out: flat, spinning, with rings of red light behind it. */
    private void erratic(MagicMesh m, float t, float dur, float len, float p) {
        float go = ease(t / 6), left = 1 - smooth((t - dur + 4) / 4), x = 2.4f + (len - 2.4f) * go, a = t * 1.35f, r = 2.7f * p, c = cos(a), d = sin(a);
        crescent(m, x, -0.1f, 0, 0.6f * d, 0.8f * d, c, 0.6f * c, 0.8f * c, -d, r, RDARK, RTINT, RPALE, left);
        crescent(m, x, -0.1f, 0, -0.6f * d, -0.8f * d, -c, -0.6f * c, -0.8f * c, d, r * 0.65f, MDARK, MTINT, MPALE, left);
        hoop(m, x, -0.1f, 0, 0.8f, -0.6f, 0, r * 1.05f, 0.035f * p, 0.035f * p, a, 18, RDARK, RTINT, 0.7f * left);
        float back = Math.min(x - 2.4f, 6) * (1 - smooth((t - 4) / 5));
        if (back > 0.1f) for (int e = -1; e <= 1; e++) m.streak(SOFT, false, x - back, -0.1f, e * 0.7f * r, back, 0, 0, (e == 0 ? 0.32f : 0.10f) * p, alpha(RTINT, 0), alpha(e == 0 ? RTINT : RPALE, 0.8f));
        ripple(m, len, -0.1f, 0, 1, 0, 0, 1.7f * p, (t - 6) / (dur - 6), RTINT);
    }

    /** Lunatic Crisis: the red moon rises over you and drinks in the mana; then one enormous ray of moonlight. */
    private void lunatic(MagicMesh m, float t, float dur, float len, float p) {
        float rise = ease(t / 12), hold = 30, u = t - hold, gone = smooth((t - dur + 6) / 6), my = 1.5f + 2.6f * rise, mr = 1.7f * p * (0.35f + 0.65f * ease(t / hold)) * (1 - gone);
        moon(m, 3.0f, my, 0, mr, 0.4f + t * 0.015f, -1, RDARK, RTINT, RPALE, 1);
        if (u < 0) {
            for (int k = 0; k < 6; k++) {                                                    // the mana winding in
                for (int i = 0; i <= 10; i++) { float f = i / 10f, q = mr + 3.6f * p * (1 - f) * (1 - 0.5f * t / hold), a = k * TAU / 6 + f * 2.8f + t * 0.13f; m.point(3.0f + sin(a * 2) * 0.3f, my + sin(a) * q, cos(a) * q, 0.13f * p * f * smooth(t / 5), alpha(k % 2 == 0 ? RTINT : MPALE, f)); }
                m.ribbon(SOFT, false, 0, 0.5f);
            }
            float c = smooth((t - 14) / 16);
            crescent(m, 3.0f, my, 0, 0, -1, 0, 0, 0, 1, mr * 1.9f * c, RDARK, RTINT, RPALE, c);
            return;
        }
        float open = ease(u / 3), left = 1 - smooth((u - 16) / (dur - hold - 16)), end = 2.4f + (len - 2.4f) * open, R = 2.5f * p * left * (1 + 0.06f * sin(t * 1.9f));
        if (left < 0.03f) return;
        float x8 = Math.min(end, 11), y = -0.9f;
        for (int i = 0; i <= 8; i++) { float f = i / 8f; m.point(mix(3.0f, 5.5f, f), mix(my, y, smooth(f)), 0, mix(mr * 0.55f, R * 0.5f, f) * left, alpha(MTINT, 0.6f * left)); } m.ribbon(SOFT, false, 0, 0.5f);
        m.ring(2.4f, 0.2f * p, alpha(RTINT, left)); m.ring(x8 * 0.55f, R * 0.6f, alpha(RTINT, 0.6f * left)); m.ring(x8, R, alpha(RTINT, 0.5f * left)); m.ring(end, R, alpha(RTINT, 0.5f * left)); m.ring(end + 0.7f * R, 0.05f, alpha(RPALE, left)); skin(m, false, 0, y, 0, 1, 0, 0, 22);
        m.ring(2.4f, 0.16f * p, MTINT); m.ring(x8, R * 0.68f, alpha(MTINT, 0.9f * left)); m.ring(end, R * 0.68f, alpha(MTINT, 0.9f * left)); m.ring(end + 0.5f * R, 0.04f, MPALE); skin(m, false, 0, y, 0, 1, 0, 0, 18);
        m.ring(2.4f, 0.1f * p, CORE); m.ring(x8, R * 0.34f, alpha(MPALE, left)); m.ring(end, R * 0.34f, alpha(MPALE, left)); m.ring(end + 0.3f * R, 0.02f, CORE); skin(m, false, 0, y, 0, 1, 0, 0, 12);
        for (int i = 0, n = m.some(7, 4); i < n; i++) {                                      // moons' edges riding the ray
            float x = 7 + (len - 7) * frac(i / (float) n + u * 0.07f); if (x > end) continue; float a = i * 2.4f + t * 0.25f;
            crescent(m, x, y + sin(a) * R * 1.05f, cos(a) * R * 1.05f, 1, sin(a) * 0.6f, cos(a) * 0.6f, 0, cos(a), -sin(a), 1.4f * p * left, RDARK, RTINT, RPALE, left);
        }
        for (int i = 0; i < 3; i++) { float x = 6 + i * 6 + frac(u * 0.11f) * 6; if (x < end) { hoop(m, x, y, 0, 1, 0, 0, R * 1.18f, 0.07f * p * left, 0.07f * p * left, t * 0.2f, 24, RDARK, RTINT, left); } }
        glint(m, len, y, 0, 4.0f * p * open, t * 0.1f, RTINT, left); ripple(m, len, y, 0, 1, 0, 0, 5.0f * p, u / 12, MPALE); sparks(m, len, y, 0, 4.0f * p, u / 15, 20, 6, MPALE, RTINT);
    }

    /** Gibbous Ray: a swelling, lopsided moon rides the head of a ray that grows wider as it goes. */
    private void gibbous(MagicMesh m, float t, float dur, float len, float p) {
        float x = Math.min(len, 1.8f + t * 1.6f), arrive = (len - 1.8f) / 1.6f, gone = smooth((t - arrive) / Math.max(1, dur - arrive)), r = (1.1f + 1.1f * clamp((x - 1.8f) / Math.max(1, len - 1.8f))) * p * (1 + 0.3f * gone);
        float back = Math.min(x - 1.5f, 10) * (1 - gone);
        for (int o = 0; o < 3 && back > 0.1f; o++) {
            for (int i = 0; i <= 10; i++) { float f = i / 10f; m.point(x - back * (1 - f), -0.3f, 0, r * f * (o == 0 ? 1.25f : o == 1 ? 0.75f : 0.28f), alpha(o == 0 ? MDARK : o == 1 ? MTINT : CORE, smooth(f * 2.2f) * (o == 0 ? 0.85f : 1))); }
            m.ribbon(SOFT, false, 0, 0.5f);
        }
        for (int i = 0; i < 4; i++) { float f = frac(i / 4f + t * 0.09f), at = x - back * (1 - f); if (back > 1) hoop(m, at, -0.3f, 0, 1, 0, 0, r * (0.5f + 0.9f * f), 0.035f * p, 0.035f * p, 0, 16, MDARK, MTINT, f * (1 - gone)); }
        float off = 1 - smooth((t - 3) / 6);
        for (int e = -1; e < 2; e += 2) { float q = (1.1f + 1.2f * ease(t / 6)) * p; crescent(m, 1.9f, -0.2f, e * q, 0.2f, 0, e, 0, 1, 0, 1.1f * p * off, MDARK, MTINT, MPALE, off); }
        ripple(m, 1.6f, -0.3f, 0, 1, 0, 0, 2.8f * p, t / 8, MPALE);
        moon(m, x, -0.3f, 0, r * (1 - smooth(gone * 2 - 1)), 0.5f, -0.35f, NIGHT, MTINT, MPALE, 1);
        crescent(m, x + 0.1f, -0.3f, 0, 0.5f, 0, -0.85f, 0, 1, 0, r * 1.55f * (1 - gone), MDARK, MTINT, MPALE, 1 - gone);
    }

    /** One element winding behind the great sword: 0 fire, 1 water, 2 wind, 3 lightning. */
    private void stream(MagicMesh m, int kind, float x0, float x1, float t, float R, float left) {
        if (left < 0.04f || x1 - x0 < 0.3f) return;
        float phase = kind * PI / 2; int dark = kind == 0 ? 0xFFD83A10 : kind == 1 ? 0xFF1656C8 : kind == 2 ? 0xFF2EA860 : 0xFF7A34C8, light = kind == 0 ? 0xFFFFC840 : kind == 1 ? 0xFF9AE4FF : kind == 2 ? 0xFFE0FFE8 : 0xFFF0D8FF;
        for (int o = 0; o < 2; o++) {
            for (int i = 0; i <= 24; i++) {
                float f = i / 24f, x = mix(x0, x1, f), a = phase + f * 6.5f - t * 0.55f, q = R * (1.3f - 0.55f * f);
                if (kind == 3) { a += 0.7f * (rnd(i + (int) t, 3) - 0.5f); q *= 0.8f + 0.45f * rnd(i + (int) t, 5); }
                float w = (kind == 2 ? 0.07f : kind == 3 ? 0.09f : 0.17f) * R * smooth(f * 3) * (1.15f - 0.55f * f);
                m.point(x, 0.4f + sin(a) * q, cos(a) * q, o == 0 ? w : w * 0.38f, alpha(o == 0 ? dark : light, left));
            }
            m.ribbon(o == 0 ? MOON : SOFT, o == 1, 0, 0.5f);
        }
        for (int i = 0, n = m.some(9, 5); i < n; i++) {
            float f = frac(rnd(i, 40 + kind) + t * 0.05f), x = mix(x0, x1, f), a = phase + f * 6.5f - t * 0.55f, q = R * (1.3f - 0.55f * f), y = 0.4f + sin(a) * q, z = cos(a) * q, s = 0.22f * R * smooth(f * 3);
            if (kind == 0) m.sprite(LICK, true, x, y + s, z, s * 1.9f, 0.3f * sin(t + i), alpha(i % 2 == 0 ? light : dark, left));
            else if (kind == 1) m.orb(MOON, false, x, y + 0.3f * sin(i + t * 0.4f), z, s * 0.55f, 0, alpha(light, left), EVEN, 8);
            else if (kind == 2) m.streak(SOFT, false, x, y, z, 1.4f, 0.25f * sin(a), 0.25f * cos(a), 0.07f * R, alpha(light, 0), alpha(light, left));
            else spike(m, x, y, z, 0.3f * R * (rnd(i, (int) t) - 0.5f), 0.6f * R * (rnd(i, 2 + (int) t) - 0.5f), 0.6f * R * (rnd(i, 4 + (int) t) - 0.5f), 0.05f * R, dark, light, left);
        }
    }
    /** Elemental Quintet: a giant Sword of Judgment, and behind it fire, water, wind and lightning winding after it. */
    private void quintet(MagicMesh m, float t, float dur, float len, float p) {
        float form = ease(t / 3), go = smooth((t - 2.5f) / 5.5f), left = 1 - smooth((t - dur + 8) / 8), s = 0.25f * p, tip = mix(10.5f, len + 0.8f, go), R = 2.8f * p;
        fig(m, SWORD, tip - 28 * s, 0.4f, 0, 1, 0, 0, s * (0.5f + 0.5f * form), t * 0.12f, form * left);
        m.halo(tip - 3.5f, 0.4f, 0, 1.2f, 4.2f * p * form, alpha(GLOW, 0.55f * left));
        for (int e = -1; e < 2; e += 2) spike(m, tip - 6.5f, 0.4f, 0, 0, 0, e * 2.6f * p * form, 0.3f * p * left, DEEP, WARM, left);      // the cross guard, seen from behind
        float x0 = Math.max(3.6f, tip - 13), x1 = tip - 4.5f, flow = form * (1 - smooth((t - 14) / (dur - 16)));
        for (int k = 0; k < 4; k++) stream(m, k, x0, x1, t, R, flow);
        float u = t - 7.5f; if (u < 0) return;
        glint(m, len, 0.2f, 0, 3.6f * p * ease(u / 3), 0.4f, GLOW, left);
        for (int k = 0; k < 4; k++) ripple(m, len, 0.2f, 0, 1, 0, 0, (2.2f + 0.7f * k) * p, (u - k) / 10, k == 0 ? 0xFFFF8A30 : k == 1 ? 0xFF60B8FF : k == 2 ? 0xFF70F098 : 0xFFD090FF);
        ripple(m, len, -1.3f, 0, 0, 1, 0, 4.5f * p, u / 12, WARM); sparks(m, len, 0.3f, 0, 3.6f * p, u / 14, 24, 9, CORE, EDGE);
    }

    /** One Imperial Sword of Conviction: it comes out of a golden mirror, arcs, and finds its foe. */
    private void imperial(MagicMesh m, float t, float dur, float len, float p) {
        float way = rnd((int) (len * 37), 2) < 0.5f ? -1 : 1, total = Math.max(1, len - 2.6f), q = Math.min(total, t * 1.8f), f = q / total, left = 1 - smooth((t - dur + 2) / 2);
        float x = 2.6f + q, y = 1.5f * sin(PI * f) - 0.1f * f, z = way * (1.1f * sin(PI * f) + 1.7f * (1 - f)), dx = 1, dy = 1.5f * PI * cos(PI * f) / total, dz = way * (1.1f * PI * cos(PI * f) - 1.7f) / total;
        float mirror = 1 - smooth((t - 4) / 5), mz = way * 1.7f;
        if (mirror > 0.03f) {
            float r = 1.3f * p * ease((t + 1) / 3) * mirror;
            hoop(m, 2.6f, 0, mz, 1, 0, way * 0.25f, r, 0.07f * p, 0.07f * p, PI / 8, 8, DEEP, LEMON, mirror);
            m.ring(0, 0.01f, alpha(CORE, 0.85f * mirror)); m.ring(0, r * 0.95f, alpha(0xFFB8E8FF, 0.6f * mirror)); skin(m, false, 2.6f, 0, mz, 1, 0, way * 0.25f, 8);
        }
        float s = 0.15f * p, l = FlowParts.len(dx, dy, dz);
        fig(m, IMPERIAL, x - dx / l * 0.5f, y - dy / l * 0.5f, z - dz / l * 0.5f, dx, dy, dz, s, 0.3f * way, left);
        m.halo(x, y, z, 0.4f, 1.0f * p, alpha(GLOW, 0.65f * left));
        for (int o = 0; o < 2 && q > 0.5f; o++) {
            for (int i = 0; i <= 12; i++) { float g = f * (0.25f + 0.75f * i / 12f) ; m.point(2.6f + total * g, 1.5f * sin(PI * g) - 0.1f * g, way * (1.1f * sin(PI * g) + 1.7f * (1 - g)), (o == 0 ? 0.75f : 0.26f) * p * i / 12f * (1 - smooth((t - 8) / 6)), alpha(o == 0 ? EDGE : CORE, i / 12f)); }
            m.ribbon(SOFT, o == 1, 0, 0.5f);
        }
        if (f >= 1) glint(m, len, 0, 0, 1.2f * p * left, 0.3f, GLOW, 1);
    }

    // ------------------------------------------------------------------ zone
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        switch (spell) {
            case 1 -> shaft(m, t, dur, r);
            case 3 -> gloria(m, t, dur, r);
            case 7 -> arrows(m, t, dur, r);
            case 9 -> monarch(m, t, dur, r);
            case 12 -> moonShell(m, t, dur, r);
            case 13 -> redShell(m, t, dur, r);
            default -> { return false; }
        }
        return true;
    }

    /** Light Shaft of Divine Punishment: a ring closes on the ground (14 ticks), then a giant column falls and beats three times. */
    private void shaft(MagicMesh m, float t, float dur, float r) {
        float mark = ease(t / 8), left = 1 - smooth((t - dur + 8) / 8), u = t - 14;
        ground(m, 0, 0.06f, 0, r * (1.5f - 0.5f * mark), 0.09f, t * 0.06f, DEEP, LEMON, left * mark);
        ground(m, 0, 0.07f, 0, r * 0.6f, 0.05f, -t * 0.1f, DEEP, LEMON, left * mark);
        for (int i = 0, n = 8; i < n; i++) { float a = i * TAU / n + t * 0.04f, c = cos(a), d = sin(a), q = r * (1.45f - 0.45f * mark); spike(m, c * q, 0.1f, d * q, -c * r * 0.42f * mark, 0, -d * r * 0.42f * mark, 0.13f * left, DEEP, WARM, left); }
        float H = 20;
        if (u < 1.5f) {                                                                      // high up, the light gathers
            float g = mark; hoop(m, 0, 11, 0, 0, 1, 0, r * 1.3f * g, 0.12f, 0.12f, -t * 0.12f, 30, DEEP, LEMON, g); hoop(m, 0, 11.6f, 0, 0, 1, 0, r * 0.7f * g, 0.09f, 0.09f, t * 0.16f, 22, DEEP, LEMON, g);
            m.halo(0, 11, 0, 0.5f, r * 1.8f * g, alpha(GLOW, 0.9f)); glint(m, 0, 11, 0, r * 1.4f * g, t * 0.2f, GLOW, 1);
            for (int i = 0, n = m.some(10, 5); i < n; i++) { float a = i * 2.4f, q = r * 0.9f * (float) Math.sqrt(rnd(i, 1)); m.streak(SOFT, true, cos(a) * q, 0.1f, sin(a) * q, 0, 2.5f * frac(t * 0.09f + rnd(i, 2)) + 0.5f, 0, 0.05f, alpha(CORE, g), alpha(GLOW, 0)); }
        }
        if (u < 0) return;
        float beat = 0; for (int k = 0; k < 3; k++) { float a = u - 6 * k; if (a >= 0 && a < 6) beat = Math.max(beat, 1 - a / 6); }
        float foot = H * (1 - ease((u + 0.6f) / 1.6f)), wide = r * (0.88f + 0.2f * beat) * (1 - 0.85f * smooth((t - dur + 9) / 9));
        for (int o = 0; o < 3; o++) {
            float q = wide * (o == 0 ? 1 : o == 1 ? 0.66f : 0.3f); int c = o == 0 ? EDGE : o == 1 ? LEMON : CORE; float a = (o == 0 ? 0.42f : o == 1 ? 0.55f : 0.95f) * left;
            m.ring(foot, q * 1.22f, alpha(c, a)); m.ring(foot + 1.6f, q, alpha(c, a)); m.ring(Math.max(foot + 2, H * 0.7f), q, alpha(c, a)); m.ring(H, q * 1.3f, alpha(c, 0));
            skin(m, false, 0, 0, 0, 0, 1, 0, 26);
        }
        for (int i = 0; i < 8; i++) {                                                        // the ribs of the shaft
            float a = i * TAU / 8 + u * 0.09f, c = cos(a) * wide * 1.02f, d = sin(a) * wide * 1.02f;
            m.point(c * 1.25f, foot + 0.02f, d * 1.25f, 0.20f * left, alpha(DEEP, left)); m.point(c, foot + 2, d, 0.14f * left, alpha(EDGE, left)); m.point(c, H * 0.55f, d, 0.11f * left, alpha(LEMON, left)); m.point(c, H, d, 0.02f, alpha(LEMON, 0)); m.ribbon(MOON, false, 0, 0.5f);
        }
        if (u < 1) return;
        for (int k = 0; k < 3; k++) { float a = u - 6 * k; if (a < 0 || a > 7) continue; hoop(m, 0, 0.3f + 7 * (1 - ease(a / 6)), 0, 0, 1, 0, r * 1.25f, 0.14f, 0.1f, a * 0.2f, 30, DEEP, WARM, 1 - a / 7); ripple(m, 0, 0.12f, 0, 0, 1, 0, r * 2.1f, a / 7, WARM); }
        for (int i = 0, n = m.some(14, 7); i < n; i++) {                                     // what it lifts
            float f = frac(rnd(i, 3) + u * 0.055f), a = i * 2.4f, q = r * (0.35f + 0.85f * rnd(i, 4)), s = 0.16f * (1 - f) * left;
            box(m, cos(a) * q, 0.1f + 6 * f, sin(a) * q, s, 0, 0, 0, s, 0, 0, 0, s, EDGE, CORE, left);
        }
        glint(m, 0, 0.3f, 0, r * 1.5f * (1 - smooth(u / 8)), 0.3f, GLOW, 1);
    }

    /** Lamp of Avior Gloria: a black and white burst drawn like ink swells over you, then it goes off in a blinding flash. */
    private void gloria(MagicMesh m, float t, float dur, float r) {
        float u = t - 26, cy = 5.6f, left = 1 - smooth((t - dur + 9) / 9), jit = (float) Math.floor(t / 2) * 0.13f;
        float g = ease(t / 24), go = ease(u / 4), core = u < 0 ? 0.35f + 1.55f * g : 1.9f * (1 - go) + 0.3f;
        for (int layer = 0; layer < 2; layer++) {
            int n = m.some(layer == 0 ? 26 : 20, layer == 0 ? 14 : 10);
            for (int i = 0; i < n; i++) {
                float dx = way(i, n, 0), dy = way(i, n, 1), dz = way(i, n, 2), a = jit + layer * 0.9f, c = cos(a), s = sin(a), wx = dx * c + dz * s, wz = dz * c - dx * s;
                float l = (layer == 0 ? 1.0f : 0.66f) * (0.55f + 0.75f * rnd(i, 5 + layer + (int) (t / 2) % 3));
                float out = l * (u < 0 ? core * 2.6f : mix(4.9f, r, go)); if (dy < -0.1f) out = Math.min(out, 2.4f / -dy);
                float from = core * 0.55f + (u < 0 || dy < -0.1f ? 0 : r * 0.35f * ease((u - 3) / 12)), w = (u < 0 ? 0.20f * core : 0.75f - 0.5f * go) * (layer == 0 ? 1.15f : 0.8f) * left;
                if (out > from) spike(m, wx * from, cy + dy * from, wz * from, wx * (out - from), dy * (out - from), wz * (out - from), w, layer == 0 ? INK : 0xFFE8E4F0, layer == 0 ? 0xFF2A2436 : CORE, left);
            }
        }
        float ball = core * (1 - smooth((u - 2) / 6));
        if (ball > 0.05f) {
            m.orb(MOON, false, 0, cy, 0, ball * 1.14f, 0, INK, EVEN, 20);
            m.orb(MOON, false, 0, cy, 0, ball * 0.94f, 0, CORE, EVEN, 20);
            hoop(m, 0, cy, 0, m.eye(0), m.eye(1) - cy, m.eye(2), ball * 1.6f, 0.07f * ball, 0.02f, jit * 3, 28, INK, INK, 1);
        }
        if (u < 0) {                                                                         // ink lines rushing in along the ground
            for (int i = 0, n = m.some(36, 18); i < n; i++) { float a = i * TAU / n + 0.1f * rnd(i, 2), f = frac(t * 0.07f + rnd(i, 7)), q = 9 * (1 - f) + 2.5f; m.streak(SOFT, false, cos(a) * q, 0.08f, sin(a) * q, -cos(a) * 2.6f, 0, -sin(a) * 2.6f, 0.11f * g, alpha(INK, 0), i % 2 == 0 ? INK : CORE); }
            return;
        }
        m.halo(0, cy, 0, 1.0f, 4 + r * 0.55f * go, alpha(CORE, 1 - smooth(u / 7)));
        for (int k = 0; k < 2; k++) {
            float a = u - 6 * k; if (a < 0) continue; float o = ease(a / 9) * r * (k == 0 ? 1 : 0.8f), f = 1 - smooth((a - 5) / 6);
            ground(m, 0, 0.1f, 0, o, 0.28f * f, a * 0.1f, INK, k == 0 ? 0xFF453C55 : INK, f); ground(m, 0, 0.14f, 0, o * 0.88f, 0.16f * f, 0, 0xFFE8E4F0, CORE, f);
        }
        for (int i = 0, n = m.some(26, 12); i < n; i++) { float v = 0.5f + 0.5f * rnd(i, 14), q = r * v * ease(u / 12), s = 0.24f * (1 - smooth((u - 6) / 10)); box(m, way(i, n, 0) * q, cy + way(i, n, 1) * q * 0.5f, way(i, n, 2) * q, s, 0, 0, 0, s, 0, 0, 0, s, i % 2 == 0 ? INK : 0xFFE8E4F0, i % 2 == 0 ? 0xFF3A3248 : CORE, left); }
    }

    /** Arrows of Judgment: a ring marks the place, a ball of light flattens into a sky of blades, and arrows of light rain down. */
    private void arrows(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 6) / 6), mark = ease(t / 6), up = 12;
        ground(m, 0, 0.06f, 0, r * mark, 0.09f, t * 0.03f, DEEP, LEMON, left);
        float open = ease((t - 4) / 6), sky = left * (1 - smooth((t - 22) / 8)), ball = smooth((t + 1) / 4) * (1 - smooth((t - 4) / 4));
        if (ball > 0.03f) { m.orb(MOON, false, 0, up, 0, 1.6f * ball, 0, WARM, EVEN, 18); m.halo(0, up, 0, 0.6f, 4.5f * ball, alpha(GLOW, 0.9f)); glint(m, 0, up, 0, 3.5f * ball, t * 0.2f, GLOW, 1); }
        if (open > 0.02f && sky > 0.03f) {
            float R = r * 0.95f * open; hoop(m, 0, up, 0, 0, 1, 0, R, 0.14f, 0.1f, 0, 40, DEEP, LEMON, sky);
            m.ring(0, 0.01f, alpha(GLOW, 0.55f * sky)); m.ring(0, R, alpha(GLOW, 0.12f * sky)); skin(m, false, 0, up, 0, 0, 1, 0, 30);
            for (int i = 0, n = m.some(24, 12); i < n; i++) { float a = i * TAU / n + t * 0.02f, c = cos(a), d = sin(a), l = (i % 2 == 0 ? 2.2f : 1.2f) * open; spike(m, c * R, up, d * R, c * l, 0, d * l, 0.18f, DEEP, WARM, sky); }
        }
        int n = m.some(20, 12); float s = 0.066f;
        for (int k = 0; k < n; k++) {
            float delay = 6 + (k % 3) * 6 + (k / 3) % 3, a = k * 2.3999632f, q = 8 * (float) Math.sqrt((k + 0.5f) / n) * r / 8, x = cos(a) * q, z = sin(a) * q, f = t - delay;
            if (f < 0) continue;
            if (f < 10) {
                float y = up * (1 - f / 10f) + 23 * s;
                fig(m, ARROW, x, y, z, 0, -1, 0, s, 0.78f, 1);
                m.streak(SOFT, false, x, y + 0.6f, z, 0, Math.min(up + 1 - y, 3.6f), 0, 0.17f, alpha(GLOW, 0.9f), alpha(EDGE, 0));
            } else {
                float age = f - 10, g = 1 - smooth((age - 5) / 4); if (g <= 0) continue;
                fig(m, ARROW, x, 0.8f, z, 0.12f * sin(k * 3f), -1, 0.12f * cos(k * 5f), s, 0.78f, g);
                if (age < 7) { ripple(m, x, 0.09f, z, 0, 1, 0, 1.7f, age / 7, k % 2 == 0 ? GLOW : WARM); if (k % 2 == 0) glint(m, x, 0.35f, z, 1.0f * (1 - age / 7), k, GLOW, 1); }
            }
        }
    }

    /** Absolute Monarch of Divine Brilliance: a crowned giant of golden light stands behind you; every 30 ticks it lifts its arm and strikes. */
    private void monarch(MagicMesh m, float t, float dur, float r) {
        float in = ease(t / 14), gone = smooth((t - dur + 12) / 12), left = 1 - gone, x = -3.6f, s = 0.1f;
        float c = t % 30, strike = t < 27 ? 0 : c > 24 ? smooth((c - 24) / 6) : t >= 30 && c < 8 ? 1 - smooth((c - 2) / 6) : 0, fall = t >= 30 && c < 8 ? 1 - smooth((c - 3) / 5) : 0;
        float breathe = sin(t * 0.09f), rise = (in - 1) * 6.5f;
        PaintFigure.rest();
        PaintFigure.bend(1, 0.12f + 0.03f * breathe, 0, 0);
        PaintFigure.bend(2, -0.2f - 1.9f * strike * (1 - fall) - 0.9f * fall, 0, 0.16f + 0.03f * breathe); PaintFigure.bend(3, -0.7f + 0.3f * fall, 0, 0); PaintFigure.bend(4, 0.3f * fall, 0, 0);
        PaintFigure.bend(5, -0.25f, 0, -0.22f - 0.04f * breathe); PaintFigure.bend(6, -0.5f - 0.3f * strike, 0, 0);
        boolean behind = m.eye(0) < x + 1.5f && Math.abs(m.eye(2)) < 4;                       // whoever looks from behind him sees only what stands above their eyes, never a wall before the caster
        float cut = behind ? Math.max(0, m.eye(1) + 1.7f) : 0;
        KING.draw(m, x, rise, 0, s, PI / 2, 0, cut - rise, 99, 0.3f, alpha(CORE, left));
        if (behind && left > 0.04f && in > 0.5f) ground(m, x, cut, 0, 1.6f, 0.07f, -t * 0.05f, DEEP, LEMON, left);
        float head = rise + 5.3f;
        if (in > 0.5f && left > 0.04f) {
            float a = (in - 0.5f) * 2 * left;
            hoop(m, x - 0.8f, head, 0, 1, 0, 0, 1.55f, 0.09f, 0.09f, t * 0.02f, 34, DEEP, LEMON, a);
            for (int i = 0; i < 12; i++) { float q = i * TAU / 12 + t * 0.012f, l = i % 2 == 0 ? 1.5f : 0.8f; spike(m, x - 0.8f, head + cos(q) * 1.7f, sin(q) * 1.7f, 0, cos(q) * l, sin(q) * l, 0.14f, DEEP, WARM, a); }
            m.halo(x, rise + 3.2f, 0, 1.6f, 4.6f, alpha(GLOW, 0.5f * a));
        }
        ground(m, x, 0.06f, 0, 2.6f * in, 0.1f, t * 0.03f, DEEP, LEMON, left);
        ground(m, 0, 0.05f, 0, 9.0f * ease((t - 4) / 12), 0.04f, -t * 0.01f, DEEP, LEMON, 0.7f * left);
        for (int i = 0, n = m.some(16, 8); i < n; i++) { float f = frac(rnd(i, 1) + t * 0.012f), a = i * 2.4f, q = 1.2f + 4.5f * rnd(i, 2); m.sprite(SPARK, true, x * 0.6f + cos(a) * q, 0.1f + 4 * f, sin(a) * q, 0.13f, i, alpha(i % 2 == 0 ? CORE : GLOW, left * in * sin(PI * f))); }
        if (strike > 0.5f && fall < 0.6f) glint(m, x + 0.8f, head + 1.4f, 1.6f, 1.2f * strike, t * 0.3f, GLOW, left);
    }

    /** Full Moon Shell: a dark sphere of moon-mana closes round you, a full moon on its crown, crescents on its wall, a ring that shoves every half second. */
    private void moonShell(MagicMesh m, float t, float dur, float r) {
        float up = ease(t / 9), left = 1 - smooth((t - dur + 9) / 9), R = r * 0.76f, cy = 1.0f;
        shell(m, cy, R, up, MTINT, true, t, left);
        moon(m, 0, cy + R + 0.55f, 0, 0.65f * ease((t - 5) / 8) * left, t * 0.015f, -1, MDARK, MTINT, MPALE, 1);
        for (int i = 0, n = m.some(6, 4); i < n; i++) {
            float a = i * TAU / n + t * 0.055f, c = cos(a), d = sin(a), h = cy - 0.35f + 0.75f * sin(t * 0.07f + i * 2.1f) * (i % 2 == 0 ? 1 : -1), q = (float) Math.sqrt(Math.max(0.3f, R * R - (h - cy) * (h - cy))) * 1.04f;
            crescent(m, c * q, h, d * q, c, 0, d, -d * 0.5f, 0.87f, c * 0.5f, 0.75f * up * left * (FlowParts.len(m.eye(0), m.eye(1) - cy, m.eye(2)) < R ? 0.6f : 1), MDARK, MTINT, MPALE, 1);
        }
        ground(m, 0, 0.06f, 0, R * 0.92f, 0.07f, t * 0.05f, NIGHT, MTINT, left * up);
        float k = t % 10; ripple(m, 0, 0.12f, 0, 0, 1, 0, r * 1.04f, t < 8 ? 0 : k / 9, MPALE); if (t > 8) ripple(m, 0, cy, 0, 0, 1, 0, r, k / 7, MTINT);
    }

    /** Crescent Cut Full Moon: a smaller shell under a red moon, crescents racing round its wall before they are flung out. */
    private void redShell(MagicMesh m, float t, float dur, float r) {
        float up = ease(t / 6), left = 1 - smooth((t - dur + 8) / 8), R = r * 0.9f, cy = 1.0f;
        shell(m, cy, R, up, RTINT, false, t * 3, left);
        for (int k = 0; k < 3; k++) hoop(m, 0, cy, 0, sin((k - 1) * 0.55f), cos((k - 1) * 0.55f), 0.12f * (k - 1), R * 1.12f, 0.016f, 0.016f, t * 0.36f, 26, RDARK, RTINT, left * up);
        moon(m, 0, cy + R + 1.0f, 0, 1.0f * ease(t / 9) * left, t * 0.04f, -1, RDARK, RTINT, RPALE, 1);
        for (int i = 0, n = m.some(10, 5); i < n; i++) {                                     // on three tilted orbits
            float a = i * TAU / n + t * 0.36f, c = cos(a), d = sin(a), tilt = (i % 3 - 1) * 0.55f, q = R * 1.12f, y = cy + d * sin(tilt) * q;
            crescent(m, c * q, y, d * cos(tilt) * q, c, d * sin(tilt), d * cos(tilt), -d, c * sin(tilt), c * cos(tilt), 0.6f * up * left * (FlowParts.len(m.eye(0), m.eye(1) - cy, m.eye(2)) < R ? 0.55f : 1), i % 2 == 0 ? RDARK : MDARK, i % 2 == 0 ? RTINT : MTINT, RPALE, 1);
        }
        for (int k = 0; k < 5; k++) { float a = t - 8 * k; if (a >= 0 && a < 8) { ripple(m, 0, cy, 0, 0, 1, 0, r * 1.7f, a / 8, RPALE); glint(m, cos(k * 2.6f) * R, cy, sin(k * 2.6f) * R, 1.1f * (1 - a / 8), k, RTINT, left); } }
        ground(m, 0, 0.06f, 0, R * 0.95f, 0.07f, -t * 0.12f, RDARK, RTINT, left * up);
    }

    // ------------------------------------------------------------------ burst
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        switch (spell) {
            case 2 -> heal(m, t, dur, p);
            case 8 -> starburst(m, t, dur, p);
            case 11 -> bewitched(m, t, dur, p);
            case 15 -> moonBurst(m, t, dur, p);
            case 17 -> planted(m, t, dur, p);
            default -> { return false; }
        }
        return true;
    }

    /** A blocky plus of healing light, turned to you. */
    private void plus(MagicMesh m, float x, float y, float z, float s, float left) {
        if (s < 0.02f) return; float a = m.eye(0) - x, b = m.eye(2) - z, l = Math.max(1e-3f, (float) Math.sqrt(a * a + b * b)), sx = -b / l * s, sz = a / l * s;
        box(m, x, y, z, sx, 0, sz, 0, s * 0.32f, 0, a / l * s * 0.2f, 0, b / l * s * 0.2f, 0xFF7ACC50, 0xFFF4FFC0, left);
        box(m, x, y, z, sx * 0.32f, 0, sz * 0.32f, 0, s, 0, a / l * s * 0.22f, 0, b / l * s * 0.22f, 0xFF7ACC50, 0xFFF4FFC0, left);
    }
    /** Healing Ray of Light: a white sphere with a halo settles over the body and three times sends a ring of light down it. */
    private void heal(MagicMesh m, float t, float dur, float p) {
        float in = ease(t / 6), left = 1 - smooth((t - dur + 8) / 8), y = 2.0f + 1.0f * (1 - in) + 0.06f * sin(t * 0.2f), beat = 0;
        for (int k = 0; k < 3; k++) { float a = t - 2 - 12 * k; if (a >= 0 && a < 8) beat = Math.max(beat, 1 - a / 8); }
        float orb = (0.34f + 0.09f * beat) * p * left * (0.4f + 0.6f * in);
        m.orb(MOON, false, 0, y, 0, orb, 0, CORE, EVEN, 16); m.halo(0, y, 0, 0.4f, orb * 3.4f, alpha(GLOW, 0.9f * left));
        hoop(m, 0, y + 0.02f, 0, 0.16f * sin(t * 0.1f), 1, 0.16f * cos(t * 0.1f), orb * 2.2f, 0.05f * p, 0.035f * p, t * 0.05f, 24, DEEP, LEMON, left);
        for (int k = 0; k < 3; k++) {
            float a = t - 2 - 12 * k; if (a < 0 || a > 11) continue; float f = a / 11, h = mix(0.35f, -0.9f, smooth(f * 1.25f));
            hoop(m, 0, h, 0, 0, 1, 0, 0.82f * p * (0.7f + 0.5f * f), 0.06f * p, 0.045f * p, a * 0.2f, 26, EDGE, CORE, (1 - smooth((f - 0.6f) * 2.5f)));
            m.ring(0, 0.75f * p, alpha(WARM, 0.4f * (1 - f))); m.ring(0.45f - h, 0.2f * p, alpha(GLOW, 0)); skin(m, false, 0, h, 0, 0, 1, 0, 20);
            ripple(m, 0, -0.9f, 0, 0, 1, 0, 3.5f * p, a / 11, WARM);
        }
        for (int i = 0, n = m.some(9, 5); i < n; i++) { float f = frac(rnd(i, 1) + t * 0.035f), a = i * 2.4f + t * 0.03f, q = (1.2f + 0.5f * rnd(i, 2)) * p; plus(m, cos(a) * q, -0.85f + 1.25f * f, sin(a) * q, 0.2f * p * sin(PI * f) * in, left); }
        ground(m, 0, -0.93f, 0, 1.05f * p * in, 0.045f, t * 0.04f, DEEP, LEMON, left);
    }

    /** Lamp of Avior going off: a golden starburst of long uneven spikes and a blinding white heart. */
    private void starburst(MagicMesh m, float t, float dur, float p) {
        float go = ease(t / 3.5f), left = 1 - smooth((t - dur * 0.5f) / (dur * 0.5f)), R = 2.5f * p;
        int n = m.some(28, 14);
        for (int i = 0; i < n; i++) {
            float dx = way(i, n, 0), dy = way(i, n, 1), dz = way(i, n, 2), l = R * go * (i % 4 == 0 ? 1.2f : 0.45f + 0.4f * rnd(i, 2)), q = 0.12f * R * go;
            spike(m, dx * q, dy * q, dz * q, dx * l, dy * l, dz * l, R * (i % 4 == 0 ? 0.085f : 0.06f) * left, DEEP, i % 2 == 0 ? LEMON : CORE, left);
        }
        float core = R * 0.26f * (1 - smooth((t - 3) / 8));
        if (core > 0.05f) m.orb(MOON, false, 0, 0, 0, core, 0, CORE, EVEN, 18);
        m.halo(0, 0, 0, 1.0f, R * (0.5f + 0.9f * go), alpha(GLOW, 0.9f * left)); glint(m, 0, 0, 0, R * 1.3f * go, t * 0.08f, GLOW, left);
        ripple(m, 0, -0.9f, 0, 0, 1, 0, R * 1.6f, t / 11, WARM); sparks(m, 0, 0, 0, R * 1.3f, t / dur, 22, 5, CORE, EDGE);
    }

    /** Bewitching Moonlight holding a body: a crescent hangs above it, strings of moonlight run to it like a puppet's, rings shackle it. */
    private void bewitched(MagicMesh m, float t, float dur, float p) {
        float in = ease(t / 8), left = 1 - smooth((t - dur + 7) / 7), tug = sin(t * 0.25f), y = 2.7f;
        crescent(m, 0, y, 0, 0.6f, 0.45f + 0.06f * tug, -0.66f, 0, 0.83f, 0.56f, 1.55f * p * in, MDARK, MTINT, MPALE, left);
        moon(m, 0, y - 0.05f, 0, 0.2f * p * in, t * 0.05f, -1, MDARK, MTINT, MPALE, left);
        for (int i = 0; i < 4; i++) {
            float side = i < 2 ? -1 : 1, low = i % 2, ex = side * (low == 0 ? 0.55f : 0.22f) * p, ey = low == 0 ? 0.15f : -0.55f, snap = smooth((t - dur + 7) / 5);
            float hx = side * 0.9f * p, hy = y + 0.3f - 0.4f * p * in;
            float ax = side * (low == 0 ? 0.4f : 0.15f) * p, az = side * (low == 0 ? 0.4f : 0.3f) * p, bx = side * (low == 0 ? 0.95f : 0.45f) * p;
            for (int o = 0; o < 2; o++) {
                for (int j = 0; j <= 8; j++) { float f = j / 8f * in * (1 - snap); m.point(mix(bx, ax, f) + 0.07f * sin(f * 9 + t * 0.3f + i), mix(hy, ey, f), mix(side * 0.8f * p * (1 - 0.4f * low), az, f), (o == 0 ? 0.075f : 0.028f) * p, alpha(o == 0 ? MTINT : CORE, left)); }
                m.ribbon(o == 0 ? MOON : SOFT, o == 1, 0, 0.5f);
            }
            hoop(m, ax, ey, az, 0.2f * side, 1, 0.3f * side, 0.2f * p * in, 0.045f * p, 0.05f * p, t * 0.1f, 12, MDARK, MPALE, left);
        }
        for (int k = 0; k < 2; k++) hoop(m, 0, 0.35f - 0.5f * k, 0, 0.25f * sin(t * 0.09f + k * 3), 1, 0.25f * cos(t * 0.09f + k * 3), p * (0.62f + 0.5f * (1 - in) + 0.04f * tug), 0.05f * p, 0.06f * p, t * (k == 0 ? 0.08f : -0.08f), 22, MDARK, MTINT, left);
        ground(m, 0, -0.93f, 0, 1.25f * p * in, 0.05f, -t * 0.03f, NIGHT, MTINT, left);
        m.ring(0, 0.45f * p, alpha(MPALE, 0.05f)); m.ring(y + 0.6f, 1.05f * p, alpha(MTINT, 0.02f)); m.ring(y + 0.9f, 0.6f * p, alpha(MTINT, 0.16f * left * in)); skin(m, true, 0, -0.9f, 0, 0, 1, 0, 18);
        for (int i = 0, n = m.some(10, 5); i < n; i++) { float f = frac(rnd(i, 1) - t * 0.016f), a = i * 2.4f; m.sprite(SPARK, true, cos(a) * 0.8f * p, -0.9f + 3 * f, sin(a) * 0.8f * p, 0.09f * p, i, alpha(MPALE, left * in * sin(PI * f))); }
    }

    /** A gibbous moon cut in facets and turned to you: the lit part with its craters, the rest of the disc in shadow, a dark rim. */
    private void gibbousFace(MagicMesh m, float x, float y, float z, float r, float left) {
        if (r < 0.05f || left < 0.04f) return; float a = m.eye(0) - x, b = m.eye(2) - z, l = Math.max(1e-3f, (float) Math.sqrt(a * a + b * b)), sx = b / l, sz = -a / l;
        for (int part = 0; part < 2; part++) {
            for (int i = 0; i <= 10; i++) {
                float v = -PI / 2 + PI * i / 10, w = cos(v), from = part == 0 ? -1 : -0.4f, to = part == 0 ? -0.4f : 1;
                for (int k = 0; k <= 4; k++) {
                    float q = mix(from, to, k / 4f) * w * r; int col = part == 0 ? blend(NIGHT, MDARK, 0.55f) : (i * 7 + k * 5) % 9 == 0 ? MDARK : blend(MTINT, MPALE, k / 4f + ((i + k) % 2) * 0.2f);
                    m.node(x + sx * q, y + sin(v) * r, z + sz * q, 0.4f, 0.4f, alpha(col, (part == 0 ? 0.75f : 1) * left));
                }
            }
            m.net(MOON, false, 5);
        }
        hoop(m, x, y, z, a / l, 0, b / l, r * 1.04f, 0.09f * r, 0.06f * r, 0, 24, NIGHT, MPALE, left);
        m.halo(x, y, z, 0.8f * r, 1.8f * r, alpha(MTINT, 0.6f * left));
    }
    /** Gibbous Ray bursting: shards of moonlight stand up from the ground, a gibbous moon rises over the foe, crescents fly off. */
    private void moonBurst(MagicMesh m, float t, float dur, float p) {
        float go = ease(t / 5), left = 1 - smooth((t - dur * 0.6f) / (dur * 0.4f)), R = 2.5f * p;
        gibbousFace(m, 0, 0.6f + 1.3f * p * go, 0, R * 0.52f * go, left);
        for (int i = 0, n = m.some(14, 8); i < n; i++) {
            float a = i * 2.4f, c = cos(a), d = sin(a), q = R * (0.35f + 0.6f * rnd(i, 1)) * go, h = R * (0.7f + 0.9f * rnd(i, 2)) * ease((t - i % 3) / 4) * left;
            spike(m, c * q, -0.95f, d * q, c * h * 0.45f, h, d * h * 0.45f, 0.17f * p * left, MDARK, i % 2 == 0 ? MPALE : MTINT, left);
        }
        int n = m.some(8, 5);
        for (int i = 0; i < n; i++) {
            float a = i * TAU / n + t * 0.09f, dx = cos(a), dz = sin(a), q = R * (0.4f + 0.9f * ease(t / 11));
            crescent(m, dx * q, -0.1f + 0.5f * (i % 2), dz * q, dx, 0, dz, -dz, 0.5f, dx, 1.0f * p * left * smooth(t / 3), MDARK, MTINT, MPALE, left);
        }
        glint(m, 0, 0, 0, R * (1 - smooth(t / 9)), 0.3f, MTINT, 1);
        ripple(m, 0, -0.9f, 0, 0, 1, 0, R * 1.6f, t / 12, MPALE); sparks(m, 0, 0, 0, R * 1.3f, t / dur, 18, 11, MPALE, MTINT);
    }

    /** An Imperial Sword where it struck: it stands in the ground taller than the foe, golden blades round it, a cross of light above. */
    private void planted(MagicMesh m, float t, float dur, float p) {
        float in = ease(t / 2), left = 1 - smooth((t - dur * 0.6f) / (dur * 0.4f)), s = 0.12f * p;
        fig(m, IMPERIAL, 0, -1 + (29 - 7) * s + 1.5f * (1 - in), 0, 0.14f, -1, 0.08f, s, 0.3f, left);
        ground(m, 0, -0.93f, 0, 1.9f * p * ease(t / 4), 0.11f, t * 0.08f, DEEP, LEMON, left);
        ripple(m, 0, -0.9f, 0, 0, 1, 0, 3.6f * p, t / 9, WARM); glint(m, 0, 2.3f * p, 0, 2.2f * p * (1 - smooth(t / 10)), 0.3f, GLOW, 1);
        for (int i = 0, n = m.some(7, 5); i < n; i++) { float a = i * TAU / n, q = 1.4f * p * ease(t / 5), h = 2.0f * p * ease(t / 4) * left; spike(m, cos(a) * q, -0.95f, sin(a) * q, cos(a) * 0.35f * h, h, sin(a) * 0.35f * h, 0.16f * p * left, DEEP, WARM, left); }
    }
}
