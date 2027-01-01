package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;
import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Gravity Magic, one drawing for every spell: torn ground, stone pressed black, violet-red weight that comes down on everything. */
final class GravitySpells extends MagicArt {
    private static final String[] PAGES = {"heavy_infighting", "demon_king", "gravity_sphere", "gravity_well", "crushing_weight", "heavy_infighting_gladiator",
            "evil_gods_pressure_craft", "lightened_step", "weighted_blows", "gravity_jab", "ground_slam", "featherfall", "pressure_lane", "inward_pull",
            "anchor_weight", "weightless_burst", "gravity_singularity", "falling_weight"};
    private static final int BLACK = 0xFF07030F, NIGHT = 0xFF1B0B33, VIOLET = 0xFFB45AFF, PALE = 0xFFEBD3FF, WHITE = 0xFFFFFFFF,
            CRIM = 0xFFE0306E, DEEP = 0xFF7A1048, ROSE = 0xFFFF86B8, STONE = 0xFF2A2533, LIT = 0xFF9A8CB0;
    private static final int STONEB = 0, GRASS = 1, DARK = 2, VEIN = 3;

    private static final int KIT = NAMES.length - 1;
    private static final PaintFigure CHUNK = new PaintFigure("gravity_rubble", KIT), FIST = new PaintFigure("gravity_fist", KIT), SWORD = new PaintFigure("gravity_sword", KIT),
            ANCHOR = new PaintFigure("gravity_anchor", KIT), WEIGHT = new PaintFigure("gravity_weight", KIT), DEMON = new PaintFigure("gravity_demon", KIT);

    @Override String[] pages() { return PAGES; }

    // ------------------------------------------------------------------ shared pieces
    /** One thrown block of the ground, {@code s} blocks wide. */
    private static void chunk(MagicMesh m, int kind, float x, float y, float z, float s, float rx, float ry) {
        if (s < 0.03f) return;
        PaintFigure.rest(); PaintFigure.bend(kind, rx, ry, 0); CHUNK.part(m, kind, x, y, z, s / 8);
    }
    /** A block of the ground: the i-th of a mixed heap. */
    private static void rubble(MagicMesh m, int i, float x, float y, float z, float s, float turn) {
        chunk(m, i % 7 == 3 ? VEIN : i % 3 == 0 ? GRASS : i % 3 == 1 ? STONEB : DARK, x, y, z, s, turn * 0.7f, turn + i);
    }
    /** A line of light through the points from a to b. */
    private static void line(MagicMesh m, float ax, float ay, float az, float bx, float by, float bz, float wa, float wb, int ca, int cb, boolean light) {
        m.point(ax, ay, az, wa, ca); m.point(mix(ax, bx, 0.5f), mix(ay, by, 0.5f), mix(az, bz, 0.5f), (wa + wb) / 2, blend(ca, cb, 0.5f) & 0xFFFFFF | Math.max(ca >>> 24, cb >>> 24) << 24); m.point(bx, by, bz, wb, cb); m.ribbon(RIBBON, light, 0, 0.5f);
    }
    /** A thin ring round an axis: a black band with a burning edge. */
    private static void band(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float r, float wide, int edge, float left) {
        if (r < 0.05f || left < 0.03f) return;
        axes(nx, ny, nz); int n = Math.max(10, m.some(30, 10));
        for (int o = 0; o < 2; o++) {
            float q = o == 0 ? r : r * 1.05f + 0.4f * wide;
            for (int i = 0; i <= n; i++) { float a = TAU * i / n, c = cos(a) * q, s = sin(a) * q; m.point(x + F[3] * c + F[6] * s, y + F[4] * c + F[7] * s, z + F[5] * c + F[8] * s, o == 0 ? wide : wide * 0.45f, alpha(o == 0 ? BLACK : edge, left * (o == 0 ? 0.85f : 1))); }
            m.ribbon(RIBBON, o == 1, 0, 0.5f);
        }
    }
    /** A shock along the ground: a dark ring and a hot one just ahead of it, dust thrown at its front. */
    private static void shock(MagicMesh m, float x, float y, float z, float r, float e, int edge) {
        if (e <= 0 || e >= 1) return;
        float o = ease(e) * r, left = 1 - e * e;
        band(m, x, y + 0.06f, z, 0, 1, 0, o, 0.09f * r * left + 0.02f, edge, left);
        ripple(m, x, y + 0.1f, z, 0, 1, 0, r * 1.12f, e, PALE);
    }
    /** Cracks that run out from a middle, black with a red heart. */
    private static void cracks(MagicMesh m, float x, float y, float z, float r, int arms, int salt, float open, float left) {
        if (open <= 0 || left < 0.03f) return;
        for (int k = 0, n = m.some(arms, Math.max(4, arms / 2)); k < n; k++) {
            float a0 = k * TAU / n + rnd(k, salt) * 0.6f, len = r * (0.65f + 0.35f * rnd(k, salt + 1));
            for (int o = 0; o < 2; o++) {
                for (int i = 0; i <= 5; i++) { float f = i / 5f * open, a = a0 + (rnd(i + k * 7, salt + 2) - 0.5f) * 0.55f * (i == 0 ? 0 : 1); m.point(x + cos(a) * len * f, y + 0.03f + 0.012f * o, z + sin(a) * len * f, (o == 0 ? 0.075f : 0.022f) * Math.min(r, 2.8f) * (1 - 0.85f * i / 5f) + 0.01f, alpha(o == 0 ? BLACK : CRIM, left * (o == 0 ? 0.9f : 1))); }
                m.ribbon(RIBBON, o == 1, 0, 0.5f);
            }
        }
    }
    /** The dark dent the weight leaves. */
    private static void dent(MagicMesh m, float x, float y, float z, float r, float strength) {
        if (strength < 0.03f || r < 0.05f) return;
        m.sign(SOFT, false, x, y + 0.02f, z, 0, 1, 0, r * 1.3f, 0, alpha(BLACK, strength));
    }
    /** A mark of weight: a broad V that points the way the force goes ({@code up} = -1 down, 1 up), seen from any side. */
    private static void chevron(MagicMesh m, float x, float y, float z, float s, float up, int body, int edge, float left) {
        if (left < 0.04f || s < 0.03f) return;
        float dx = x - m.eye(0), dz = z - m.eye(2), l = Math.max(0.01f, len(dx, 0, dz)), ax = -dz / l * s, az = dx / l * s;
        for (int o = 0; o < 2; o++) {
            m.point(x - ax, y - up * s * 0.6f, z - az, o == 0 ? s * 0.12f : s * 0.05f, alpha(o == 0 ? body : edge, left * 0.3f));
            m.point(x, y + up * s * 0.25f, z, o == 0 ? s * 0.34f : s * 0.14f, alpha(o == 0 ? body : edge, left));
            m.point(x + ax, y - up * s * 0.6f, z + az, o == 0 ? s * 0.12f : s * 0.05f, alpha(o == 0 ? body : edge, left * 0.3f));
            m.ribbon(RIBBON, o == 1, 0, 0.5f);
        }
    }
    /** A hard star of light and dark where a blow lands. */
    private static void flash(MagicMesh m, float x, float y, float z, float r, float e) {
        if (e < 0 || e >= 1) return;
        float left = 1 - e;
        m.light(x, y, z, r * (0.7f + 0.5f * e), CRIM, left);
        for (int i = 0, n = m.some(10, 6); i < n; i++) { float a = way(i, n, 0), b = way(i, n, 1), c = way(i, n, 2), d0 = r * (0.3f + ease(e)), d1 = d0 + r * (0.8f + 0.7f * rnd(i, 3)) * left; line(m, x + a * d0, y + b * d0, z + c * d0, x + a * d1, y + b * d1, z + c * d1, 0.12f * r * left, 0.005f, alpha(i % 2 == 0 ? BLACK : ROSE, left), alpha(i % 2 == 0 ? BLACK : CRIM, left * 0.4f), i % 2 == 1); }
    }
    /** A black ball round which light is bent: the tilted disc of light runs behind and before it. */
    private static void hole(MagicMesh m, float x, float y, float z, float r, float t, float left) {
        if (r < 0.03f || left < 0.03f) return;
        m.halo(x, y, z, 0.7f * r, 2.6f * r, alpha(VIOLET, 0.5f * left)); disc(m, x, y, z, r, t, left, false);
        m.orb(MOON, false, x, y, z, r, 0, alpha(BLACK, left), EVEN, 20); m.orb(SOFT, true, x, y, z, r * 1.10f, 0, alpha(ROSE, left), RIM, 20);
        disc(m, x, y, z, r, t, left, true);
    }
    private static void disc(MagicMesh m, float x, float y, float z, float r, float t, float left, boolean near) {
        axes(0.30f, 1, 0.22f); float ex = m.eye(0) - x, ez = m.eye(2) - z, a0 = (float) Math.atan2(F[6] * ex + F[8] * ez, F[3] * ex + F[5] * ez) + (near ? 0 : PI); int n = Math.max(8, m.some(14, 8));
        for (int k = 0; k < 4; k++) for (int i = 0; i <= n; i++) {
            float a = a0 - PI / 2 + PI * i / n, q = r * (k == 0 ? 1.2f : k == 1 ? 1.5f : k == 2 ? 2.0f : 2.7f), c = cos(a) * q, s = sin(a) * q, lump = 0.6f + 0.4f * sin(a * 3 - t * 0.9f + k);
            m.node(x + F[3] * c + F[6] * s, y + F[4] * c + F[7] * s, z + F[5] * c + F[8] * s, 0.5f, 0.5f, alpha(k == 1 ? WHITE : k == 2 ? CRIM : PALE, left * lump * (k == 0 || k == 3 ? 0 : k == 1 ? 0.95f : 0.6f)));
        }
        m.net(SOFT, true, n + 1);
    }

    // ------------------------------------------------------------------ flying
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        float out = 1 - smooth((t - dur + 3) / 3);
        switch (spell) {
            case 2 -> sphere(m, t, dur, len, p);
            case 5 -> fists(m, t, dur, len, out);
            case 6 -> launch(m, t, dur, len, out);
            case 9 -> jab(m, t, dur, len, out);
            case 14 -> anchor(m, t, dur, len);
            default -> { return false; }
        }
        return true;
    }

    /** Gravity Sphere: the singularity swells off the right hand, swings into line and flies, dragging blocks in spirals behind it and bending the air in rings. */
    private static void sphere(MagicMesh m, float t, float dur, float len, float p) {
        float x = Math.min(len, 0.6f + 1.2f * t), in = smooth(t / 3), left = 1 - smooth((t - dur + 2) / 2), off = 1 - smooth((x - 1) / 8);
        float y = -0.25f * off, z = 1.0f * off, r = 0.85f * (1 + 0.65f * smooth(x / 16)) * (0.35f + 0.65f * in) * Math.min(1.3f, 0.6f + 0.6f * p) * (1 + 0.06f * sin(t * 1.9f));
        if (t < 7) { float f = t / 7; band(m, 1.2f, y, z, 1, 0, 0, 0.5f + 1.7f * ease(f), 0.16f * (1 - f), CRIM, 1 - f); }
        for (int k = 0, n = m.some(3, 2); k < n; k++) { float xx = x - 2.2f - 2.6f * k - frac(t / 4) * 1.2f; if (xx < 1.5f) continue; band(m, xx, 0, 0, 1, 0, 0, r * (2.6f - 0.5f * k), 0.2f, k % 2 == 0 ? CRIM : VIOLET, left * (0.9f - 0.25f * k)); }
        for (int k = 0, n = m.some(5, 3); k < n; k++) {
            for (int i = 0; i <= 9; i++) { float f = i / 9f, xx = Math.max(0.5f, x - 5.5f * (1 - f)), a = k * TAU / n + t * 0.5f + 3.5f * f, q = r * (2.4f * (1 - f) + 0.9f * f); m.point(xx, y * f + cos(a) * q, z * f + sin(a) * q, 0.2f * f, alpha(k % 2 == 0 ? CRIM : PALE, left * in * f)); }
            m.ribbon(RIBBON, true, 0, 0.5f);
        }
        for (int i = 0, n = m.some(9, 5); i < n; i++) { float f = frac(rnd(i, 1) + t * 0.09f), a = i * 2.4f + t * 0.3f + 3 * f, q = r * mix(2.9f, 1.0f, f * f), xx = x - 4.5f * (1 - f); if (xx < 1.2f) continue; rubble(m, i, xx, y + cos(a) * q, z + sin(a) * q, (0.52f - 0.28f * f) * left, a); }
        hole(m, x, y, z, r, t, left);
    }

    /** Gladiator's opening: two great stone fists thrown from the shoulders that close on the foe. */
    private static void fists(MagicMesh m, float t, float dur, float len, float out) {
        float go = ease(t / (0.7f * dur)), x = 1.0f + (len - 1.5f) * go;
        for (int s = -1; s < 2; s += 2) {
            float z = s * (2.0f * (1 - go * go) + 1.0f), y = -0.2f + 0.2f * go;
            PaintFigure.rest(); FIST.draw(m, x, y, z, 0.13f, PI / 2 + s * 0.12f, 0, -99, 99, 0.1f, alpha(WHITE, out));
            for (int k = 0; k < 3; k++) line(m, Math.max(0, x - 3.2f - k * 0.3f), y + (k - 1) * 0.55f, z + s * 0.4f * (k - 1), x - 0.6f, y + (k - 1) * 0.38f, z, 0.03f, 0.22f, alpha(CRIM, 0), alpha(k == 1 ? PALE : CRIM, out), true);
        }
        band(m, 1.1f, -0.3f, 0, 1, 0, 0, 0.6f + 1.4f * ease(t / 6), 0.18f * (1 - t / 8), CRIM, 1 - t / 8);
    }

    /** The launch of the Pressure Craft: the rock sword, point first, breaking the air ring after ring, stone torn up in its wake. The server's line is 12 blocks, the blade flies 32. */
    private static void launch(MagicMesh m, float t, float dur, float len, float out) {
        float far = len * 2.66f, x = Math.min(far, 1.6f * t), y = 0;
        flash(m, 0.6f, y, 0, 1.4f, t / 6);
        band(m, x + 0.6f, y, 0, 1, 0, 0, 1.45f + 0.12f * sin(t * 1.7f), 0.2f, CRIM, out * smooth(t / 2));
        for (int k = 0; k < 2; k++) { for (int i = 0; i <= 14; i++) { float f = i / 14f, xx = Math.max(0.6f, x + 3.2f - 9 * (1 - f)), a = k * PI + xx * 0.9f - t * 0.6f, q = 2.1f * (1.25f - 0.6f * f); m.point(xx, y + cos(a) * q, sin(a) * q, 0.3f * sin(PI * clamp(f * 0.95f + 0.02f)), alpha(k == 0 ? CRIM : PALE, out * f)); } m.ribbon(RIBBON, true, 0, 0.5f); }
        PaintFigure.rest(); PaintFigure.bend(0, 0, 0, t * 1.1f); SWORD.draw(m, Math.max(-0.8f, x - 2.0f), y, 0, 0.17f, PI / 2, 0, -99, 99, 0.1f, alpha(WHITE, out));
        for (int k = 0; k < 4; k++) {
            float at = 1 + k * 5.5f, age = t - at / 1.6f; if (age < 0 || at > x) continue;
            band(m, at, y, 0, 1, 0, 0, 1.0f + 2.1f * ease(age / 7), 0.2f * (1 - age / 9), k % 2 == 0 ? CRIM : VIOLET, 1 - age / 9);
        }
        float open = smooth(t / 3) * out, root = Math.max(1.2f, x - 0.6f), back = Math.min(6.0f, root - 0.4f);
        for (int s = -1; s < 2; s += 2) for (int k = 0; k < 3; k++)                  // wings of crushed air, thrown wide of his shoulders
            point3(m, root - k * 0.4f, y + 0.1f * k, s * 0.7f, -back * (1 - 0.12f * k), (k - 0.4f) * 1.1f, s * (3.3f - 0.7f * k), 0.42f - 0.08f * k, 0.03f, 0.25f, 0.45f, 4, k + s, BLACK, k == 1 ? PALE : CRIM, open);
        for (int s = -1; s < 2; s += 2) for (int k = 0; k < 2; k++) line(m, Math.max(0, x - 7), y + k * 0.2f - 0.1f, s * (1.5f + k * 0.4f), x + 1.8f, y, s * (0.55f + k * 0.2f), 0.01f, 0.14f - k * 0.05f, alpha(CRIM, 0), alpha(k == 0 ? VIOLET : PALE, out), true);
        for (int i = 0, n = m.some(16, 8); i < n; i++) {
            float at = 0.5f + i * 1.7f, age = t - at / 1.6f; if (age < 0 || age > 9 || at > far) continue;
            float s = i % 2 == 0 ? 1 : -1; rubble(m, i, at, -0.8f + 1.6f * sin(PI * clamp(age / 9)) * rnd(i, 2), s * (0.5f + 0.18f * age + rnd(i, 3)), 0.65f * (1 - age / 10), age * 0.5f);
        }
    }

    /** Gravity Jab: one short heavy fist from the right shoulder, the air crushed into three rings where it goes. */
    private static void jab(MagicMesh m, float t, float dur, float len, float out) {
        float go = ease(t / 5), back = smooth((t - 10) / 4), x = 1.1f + (len - 2.2f) * go - 0.8f * back, z = 2.5f - 0.9f * go, y = -0.15f + 0.1f * go;
        PaintFigure.rest(); FIST.draw(m, x, y, z, 0.13f, PI / 2, 0, -99, 99, 0.1f, alpha(WHITE, out));
        for (int k = 0; k < 6; k++) { float a = k * TAU / 6 + 0.5f, q = 0.75f; line(m, Math.max(0, x - 2.6f - rnd(k, 1)), y + cos(a) * q * 1.3f, z + sin(a) * q * 1.3f, x - 0.3f, y + cos(a) * q, z + sin(a) * q, 0.01f, 0.09f, alpha(CRIM, 0), alpha(k % 2 == 0 ? CRIM : PALE, out * (1 - back)), true); }
        for (int k = 0; k < 3; k++) {
            float age = t - 1.5f - k * 1.6f; if (age < 0) continue;
            band(m, 1.2f + k * (len - 1.2f) / 2, -0.35f, 0.4f * (1 - k / 2f), 1, 0, 0, (0.8f + 0.35f * k) + 0.9f * ease(age / 7), 0.24f * Math.max(0, 1 - age / 8), k == 1 ? VIOLET : CRIM, 1 - age / 8);
        }
        flash(m, len, -0.3f, 0, 2.0f, (t - 4.5f) / 6);
        float hit = (t - 4.5f) / (dur - 4.5f);
        if (hit > 0) for (int k = 0, n = m.some(10, 7); k < n; k++) { float a = k * TAU / n + 0.2f, o = ease(hit * 1.8f); point3(m, len, -0.2f + cos(a) * 0.5f, sin(a) * 0.5f, -0.6f, cos(a) * 2.6f * o, sin(a) * 2.6f * o, 0.3f * (1 - hit * 0.6f), 0.03f, 0.3f, 0.6f, 4, a, BLACK, k % 2 == 0 ? CRIM : PALE, out * (1 - smooth((hit - 0.5f) * 2))); }
    }

    /** Pressure Lane (the server's line is 14 blocks; +x is where the caster looks): slab after slab of heavy air slams down along the ground, each leaving a black print with burning edges. */
    private static void lane(MagicMesh m, float t, float dur, float len, float out) {
        float ground = 0; int n = Math.max(4, (int) (len / 2));
        for (int i = 0; i < n; i++) {
            float x = 1.8f + i * (len - 2) / (n - 1), age = t - i * 0.8f; if (age < 0) continue;
            float fall = clamp(age / 2.2f), y = ground + 0.36f + 3.6f * (1 - fall * fall), left = out * (1 - smooth((age - 14) / 8));
            float hz = 1.5f, hx = 0.62f;
            dent(m, x, ground, 0, 1.0f, 0.55f * out * fall);
            if (fall >= 1) for (int s = -1; s < 2; s += 2) line(m, x - hx - 0.3f, ground + 0.05f, s * 1.55f, x + hx + 0.3f, ground + 0.05f, s * 1.55f, 0.07f, 0.07f, alpha(CRIM, out), alpha(CRIM, out), true);
            if (left < 0.04f) continue;
            box(m, x, y, 0, hx, 0, 0, 0, 0.55f * (age > 2.2f ? 1 - 0.4f * smooth((age - 2.2f) / 3) : 1), 0, 0, 0, hz, BLACK, 0xFF4A2458, left);
            for (int s = -1; s < 2; s += 2) { line(m, x - hx, y - 0.33f, s * hz, x + hx, y - 0.33f, s * hz, 0.06f, 0.06f, alpha(CRIM, left), alpha(CRIM, left), true); line(m, x + s * hx, y - 0.33f, -hz, x + s * hx, y - 0.33f, hz, 0.06f, 0.06f, alpha(ROSE, left), alpha(ROSE, left), true); }
            for (int s = -1; s < 2; s += 2) line(m, x + 0.45f, y + 0.36f, 0, x - 0.35f, y + 0.36f, s * 1.05f, 0.13f, 0.04f, alpha(CRIM, left), alpha(CRIM, left * 0.7f), true);
            chevron(m, x, y + 1.15f, 0, 1.15f, -1, BLACK, VIOLET, left);
            if (fall < 1) for (int s = -1; s < 2; s += 2) line(m, x, y + 2.2f, s * 1.1f, x, y + 0.2f, s * 1.1f, 0.01f, 0.09f, alpha(VIOLET, 0), alpha(PALE, left), true);
            else {
                float e = (age - 2.2f) / 7;
                if (e < 1) for (int s = -1; s < 2; s += 2) for (int k = -1; k < 2; k++) point3(m, x + 0.4f * k, ground, s * 1.6f, 0.25f * k, (k == 0 ? 3.0f : 1.8f) * sin(PI * clamp(e * 0.8f + 0.15f)), s * (0.9f + 0.3f * k * k), 0.24f, 0.2f, 0.2f, 1, 4, i + k, BLACK, k == 0 ? PALE : CRIM, left);
                for (int s = -1; s < 2; s += 2) if (e < 1) rubble(m, i + s, x + 0.2f * s, ground + 0.3f + 1.3f * sin(PI * e), s * (1.6f + 0.9f * e), 0.36f * (1 - e * 0.6f) * out, age * 0.4f);
                if (i % 2 == 0) cracks(m, x, ground, 0, 1.7f, 6, i, clamp(age / 4), left);
            }
        }
    }

    /** Anchor Weight: a chain whips out, a great iron anchor drops beside the foe, and the chain winds round and drags them down. */
    private static void anchor(MagicMesh m, float t, float dur, float len) {
        float out = 1 - smooth((t - dur + 6) / 6), go = ease(t / 5), ground = -0.95f, fall = clamp((t - 4) / 4f), az = 2.1f;
        float ay = ground - 0.15f + 6 * (1 - fall * fall), sq = fall >= 1 ? 1 - smooth((t - 8) / 3) : 0;
        if (t > 3) { PaintFigure.rest(); ANCHOR.draw(m, len, ay, az, 0.17f, -PI / 2, 0.06f * sq * sin(t * 2), -99, 99, 0.1f, alpha(WHITE, out)); }
        float ringY = ay + 5.2f, hx = len * go, hy = t < 4 ? -0.3f : mix(-0.3f, ringY, smooth((t - 4) / 4)), hz = az * smooth((t - 4) / 4);
        int n = m.some(24, 12);                                                      // the chain from the hand to the anchor's eye
        for (int i = 0; i < n; i++) {
            float a = i / (float) n, b = (i + 1) / (float) n, sagA = -0.6f * sin(PI * a) * fall * smooth((t - 8) / 6), sagB = -0.6f * sin(PI * b) * fall * smooth((t - 8) / 6);
            link(m, mix(0.5f, hx, a), mix(-0.55f, hy, a) + sagA, mix(0.5f, hz, a), mix(0.5f, hx, b), mix(-0.55f, hy, b) + sagB, mix(0.5f, hz, b), i % 2 == 1, 0.17f, 0xFF16121F, 0xFF6A6084, PALE, fall >= 1 ? 0.5f : 0, out);
        }
        line(m, 0.6f, -0.55f, 0.5f, hx, hy - 0.6f * fall * smooth((t - 8) / 6) * (t < 4 ? 0 : 0.3f), hz, 0.02f, 0.07f, alpha(CRIM, out * 0.3f), alpha(CRIM, out), true);
        if (fall < 1) { for (int s = -1; s < 2; s += 2) if (t > 4) line(m, len, ay + 4.5f, az + s * 0.8f, len, ay + 1, az + s * 0.8f, 0.01f, 0.12f, alpha(VIOLET, 0), alpha(PALE, 0.9f), true); return; }
        float age = t - 8;
        shock(m, len, ground, az * 0.5f, 3.2f, age / 9, CRIM); dent(m, len, ground, az, 1.3f, 0.6f * out); cracks(m, len, ground, az, 2.2f, 8, 5, clamp(age / 3), out);
        for (int k = 0; k < 3; k++) {                                                 // coils round the body, drawn tight
            float q = 0.7f + 0.8f * (1 - smooth((age - k) / 4)), y = ground + 0.45f + k * 0.65f, turn = k * 1.3f + age * 0.03f; if (age < k) continue;
            int c = m.some(14, 8);
            for (int i = 0; i < c; i++) { float a = turn + TAU * i / c, b = turn + TAU * (i + 1) / c; link(m, len + cos(a) * q, y + 0.12f * sin(a + k), sin(a) * q, len + cos(b) * q, y + 0.12f * sin(b + k), sin(b) * q, i % 2 == 1, 0.14f, 0xFF16121F, 0xFF6A6084, PALE, 0.3f, out); }
            band(m, len, y, 0, 0, 1, 0, q + 0.16f, 0.05f, CRIM, out * (0.6f + 0.4f * sin(t * 0.5f - k)));
        }
        for (int i = 0; i < 4; i++) { float f = frac(t / 14 + i / 4f); chevron(m, len, ground + 6.0f - 2.2f * f, (i % 2 == 0 ? -1.4f : 0.2f), 1.8f, -1, BLACK, CRIM, out * sin(PI * f) * (i < 2 ? 1 : 0)); }
    }

    // ------------------------------------------------------------------ on the ground / around
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        float out = 1 - smooth((t - dur + 8) / 8);
        switch (spell) {
            case 1 -> presence(m, t, dur, r, out);
            case 3 -> well(m, t, dur, r, out);
            case 4 -> crush(m, t, dur, r, out);
            case 6 -> forge(m, t, dur, r);
            case 7 -> lighten(m, t, dur, r, out);
            case 10 -> slam(m, t, dur, r, out);
            case 11 -> featherfall(m, t, dur, 1);
            case 12 -> lane(m, t, dur, 14, 1 - smooth((t - dur + 3) / 3));
            case 13 -> pull(m, t, dur, r, out);
            case 15 -> throwUp(m, t, dur, r, out);
            case 17 -> falling(m, t, dur, r, out);
            default -> { return false; }
        }
        return true;
    }

    /** Presence of the Demon King: his shade rises over the caster with its hands spread and pushes down; wave after wave of weight falls from the hands and the ground splits under it. */
    private static void presence(MagicMesh m, float t, float dur, float r, float out) {
        float in = smooth(t / 12), k = r / 8;
        dent(m, 0, 0, 0, r * 0.82f, 0.42f * in * out);
        cracks(m, 0, 0, 0, r, 10, 3, ease(t / 10), out * 0.8f);
        float beat = frac(t / 18), press = beat < 0.35f ? smooth(beat / 0.35f) : 1 - smooth((beat - 0.35f) / 0.65f);
        PaintFigure.rest();
        PaintFigure.bend(1, 0.28f + 0.06f * press, 0.05f * sin(t * 0.05f), 0);
        PaintFigure.bend(2, 0, 0, 0.16f - 0.24f * press); PaintFigure.bend(4, 0, 0, -0.16f + 0.24f * press);
        PaintFigure.bend(3, 0.35f * press, 0, 0); PaintFigure.bend(5, 0.35f * press, 0, 0);
        PaintFigure.bend(6, 0, 0.25f + 0.08f * sin(t * 0.09f), 0); PaintFigure.bend(7, 0, -0.25f - 0.08f * sin(t * 0.09f), 0);
        float size = 0.098f * (0.55f + 0.45f * k), dy = (3.55f - 0.35f * press) * (0.5f + 0.5f * k) - 2 * (1 - in), dx = 4.6f * k;
        DEMON.draw(m, dx, dy, 0, size, -PI / 2, 0, -99, 99, 0.1f, alpha(0xFFE8D8F4, (0.86f + 0.14f * press) * in * out));
        m.halo(dx, dy + 0.6f, 0, 1.0f, 3.6f * k, alpha(DEEP, 0.75f * in * out));
        for (int s = -1; s < 2; s += 2) m.light(dx - 1.6f * k, dy + 0.2f, s * 24 * size, 0.9f * k, CRIM, out * in * (0.4f + 0.6f * press));
        for (int w = 0; w < 2; w++) {                                               // the weight: ring after ring falls to the ground and spreads
            float f = frac(t / 18 + 0.5f * w), fall = clamp(f / 0.55f), q = r * (0.45f + 0.55f * fall), y = 3.4f * (1 - fall * fall), show = out * in * smooth(f * 7) * (1 - smooth((f - 0.6f) / 0.4f));
            band(m, 0, y + 0.1f, 0, 0, 1, 0, q, 0.12f + 0.08f * fall, w == 0 ? CRIM : VIOLET, show);
            if (f > 0.55f) shock(m, 0, 0, 0, r * 1.02f, (f - 0.55f) / 0.45f, DEEP);
        }
        for (int i = 0, n = m.some(22, 10); i < n; i++) {                           // the air itself coming down
            float a = i * 2.39996f, q = r * (0.3f + 0.7f * (float) Math.sqrt(rnd(i, 1))), f = frac(t / 11 + rnd(i, 2)), y = 4.6f * (1 - f * f);
            line(m, cos(a) * q, y + 1.7f, sin(a) * q, cos(a) * q, y, sin(a) * q, 0.01f, 0.09f, alpha(VIOLET, 0), alpha(i % 3 == 0 ? PALE : CRIM, out * in * sin(PI * f)), true);
        }
        for (int i = 0, n = m.some(10, 6); i < n; i++) { float a = i * TAU / n + 0.35f, q = r * 0.9f; chevron(m, cos(a) * q, 2.0f - 0.9f * press, sin(a) * q, 0.62f, -1, BLACK, CRIM, out * in); }
        for (int i = 0, n = m.some(18, 8); i < n; i++) { float a = i * 2.39996f + 1, q = r * (0.35f + 0.65f * rnd(i, 5)), b = frac(t / 18 + rnd(i, 6) * 0.2f); rubble(m, i, cos(a) * q, 0.08f + 0.3f * sin(PI * clamp((b - 0.55f) / 0.3f)) * rnd(i, 7), sin(a) * q, (0.25f + 0.3f * rnd(i, 8)) * in * out, i); }
    }

    /** Gravity Well: the floor sinks into a crater. A black lid hangs over it and drags the air down in threads, the rim of the ground breaks and tilts in. */
    private static void well(MagicMesh m, float t, float dur, float r, float out) {
        float in = smooth(t / 8), h = 0.7f * r;
        dent(m, 0, 0, 0, r * 0.95f, 0.75f * in * out);
        for (int k = 0; k < 3; k++) { float f = frac(t / 22 + k / 3f); band(m, 0, 0.05f, 0, 0, 1, 0, r * (1 - 0.85f * f), 0.13f * (1 - f) + 0.03f, VIOLET, out * in * sin(PI * Math.min(1, f * 1.15f))); }
        for (int i = 0, n = m.some(20, 10); i < n; i++) {                           // the broken lip, tipped inward
            float a = i * TAU / n, q = r * (0.98f + 0.08f * rnd(i, 1)), up = ease((t - rnd(i, 2) * 4) / 6), s = 0.2f * r * (0.7f + 0.5f * rnd(i, 3));
            chunk(m, i % 3 == 0 ? GRASS : i % 3 == 1 ? DARK : STONEB, cos(a) * q, s * (0.12f + 0.18f * up) - (1 - out) * s, sin(a) * q, s * in, 0.5f * up, -a - PI / 2);
        }
        cracks(m, 0, 0, 0, r * 1.15f, 10, 11, ease(t / 7), out);
        float lid = h * (1 + 0.1f * sin(t * 0.21f)) * (0.4f + 0.6f * ease(t / 10));
        for (int k = 0; k < 2; k++) band(m, 0, lid + k * 0.16f, 0, 0, 1, 0, r * (0.62f - 0.2f * k), 0.17f - 0.04f * k, k == 0 ? CRIM : VIOLET, out * in);
        m.sign(SOFT, false, 0, lid + 0.05f, 0, 0, 1, 0, r * 0.75f, 0, alpha(BLACK, 0.9f * in * out));
        for (int k = 0, n = m.some(6, 4); k < n; k++) {                             // the arms of the whirl in the lid
            for (int i = 0; i <= 8; i++) { float f = i / 8f, a = k * TAU / n + t * 0.13f + 2.6f * f, q = r * 0.85f * (1 - f) + 0.1f; m.point(cos(a) * q, lid + 0.1f - 0.5f * f * f, sin(a) * q, 0.04f + 0.11f * f, alpha(k % 2 == 0 ? CRIM : PALE, out * in * (0.3f + 0.7f * f))); }
            m.ribbon(RIBBON, true, 0, 0.5f);
        }
        for (int i = 0, n = m.some(34, 14); i < n; i++) {                           // threads of weight from the lid to the floor
            float a = i * 2.39996f, q = r * 0.92f * (float) Math.sqrt(rnd(i, 4)), f = frac(t / 8 + rnd(i, 5)), y = lid * (1 - f * f);
            line(m, cos(a) * q * 0.85f, Math.min(lid, y + 1.4f), sin(a) * q * 0.85f, cos(a) * q, y, sin(a) * q, 0.01f, 0.07f, alpha(VIOLET, 0), alpha(i % 4 == 0 ? PALE : i % 4 == 1 ? CRIM : VIOLET, out * in * smooth(f * 6)), true);
        }
        for (int i = 0, n = m.some(14, 7); i < n; i++) { float a = i * 2.39996f + 2, q = r * 0.8f * (float) Math.sqrt(rnd(i, 6)); rubble(m, i, cos(a) * q, 0.06f + 0.04f * sin(t * 0.9f + i), sin(a) * q, 0.3f * in * out, i); }
        hole(m, 0, lid + 0.15f, 0, 0.1f * r * in, t, out);
    }

    /** Crushing Weight: nothing is there, and then it is: a whole ceiling of weight drops in three ticks and prints a flat circle into the ground; great marks of force bear down on who stands in it. */
    private static void crush(MagicMesh m, float t, float dur, float r, float out) {
        float fall = clamp(t / 3.5f), hit = t - 3.5f, y = 0.18f + 6.5f * (1 - fall * fall);
        float ceil = hit < 0 ? y : 0.18f + 0.1f * sin(hit * 1.3f) * (1 - clamp(hit / 8));
        dent(m, 0, 0, 0, r * 0.85f, 0.55f * fall * out);
        for (int k = 0; k < 3; k++) { float left = out * (1 - 0.3f * k) * (hit < 0 ? 1 : 1 - smooth((hit - 2) / 10)); band(m, 0, ceil + k * 0.75f * (hit < 0 ? 1 : ease(hit / 5)), 0, 0, 1, 0, r * (1 - 0.12f * k), 0.24f - 0.05f * k, k == 1 ? VIOLET : CRIM, left); }
        band(m, 0, 0.05f, 0, 0, 1, 0, r, 0.2f, DEEP, out * fall);
        for (int i = 0; i < 9; i++) {                                               // the ceiling's spokes
            float a = i * TAU / 9 + 0.2f, left = out * (hit < 0 ? 0.9f : 1 - smooth((hit - 3) / 8));
            line(m, 0, ceil, 0, cos(a) * r, ceil, sin(a) * r, 0.04f, 0.11f, alpha(BLACK, left * 0.5f), alpha(BLACK, left), false);
        }
        if (hit >= 0) {
            flash(m, 0, 0.5f, 0, 2.0f, hit / 6); shock(m, 0, 0, 0, r * 1.25f, hit / 11, CRIM); cracks(m, 0, 0, 0, r, 12, 7, clamp(hit / 2), out);
            for (int i = 0, n = m.some(20, 10); i < n; i++) { float a = i * TAU / n, e = clamp(hit / 14), q = r * (0.95f + 0.4f * ease(e)); rubble(m, i, cos(a) * q, 0.15f + 1.7f * sin(PI * e) * rnd(i, 2), sin(a) * q, (0.3f + 0.3f * rnd(i, 3)) * out, hit * 0.3f); }
        }
        for (int i = 0, n = m.some(9, 6); i < n; i++) {                             // the marks of the weight, falling again and again
            float a = i * 2.39996f, q = i == 0 ? 0 : r * (0.3f + 0.6f * rnd(i, 4)), f = hit < 0 ? 0 : frac(hit / 11 + rnd(i, 5)), at = hit < 0 ? y + 1.8f : 5.0f - 3.4f * f * f;
            float left = out * (hit < 0 ? 1 : sin(PI * f));
            chevron(m, cos(a) * q, at, sin(a) * q, 1.85f, -1, BLACK, i % 2 == 0 ? CRIM : VIOLET, left); chevron(m, cos(a) * q, at + 1.15f, sin(a) * q, 1.3f, -1, BLACK, VIOLET, left * 0.65f);
        }
        for (int i = 0, n = m.some(18, 8); i < n; i++) { float a = i * TAU / n, f = frac(t / 7 + rnd(i, 8)), at = 5 * (1 - f); line(m, cos(a) * r, at + 1.6f, sin(a) * r, cos(a) * r, at, sin(a) * r, 0.01f, 0.1f, alpha(VIOLET, 0), alpha(PALE, out * (1 - smooth((hit - 6) / 12)) * sin(PI * f)), true); }
    }

    /** Evil God's Pressure Craft, the forging: the ground breaks open, blocks are torn up, crushed in from all sides into one point, and the great sword of rock rises out of the crush and turns. */
    private static void forge(MagicMesh m, float t, float dur, float r) {
        float out = 1 - smooth((t - 32) / 4), mid = 1.9f;
        dent(m, 0, 0, 0, r * 0.9f, 0.7f * smooth(t / 4) * (1 - smooth((t - dur + 6) / 6)));
        cracks(m, 0, 0, 0, r * 1.5f, 11, 2, ease(t / 6), 1 - smooth((t - dur + 6) / 6));
        for (int i = 0, n = m.some(26, 14); i < n; i++) {                           // the rock: up, round, and in
            float a = i * 2.39996f, born = 8 * rnd(i, 1), e = clamp((t - born) / (22 - born)), up = ease(e * 1.8f), in = smooth((e - 0.45f) / 0.55f), q = r * (0.5f + 0.6f * rnd(i, 2)) * (1 - in) + 0.1f * in;
            if (t < born || e >= 1) continue;
            float turn = a + t * 0.12f, y = mix(0.2f, mid + (rnd(i, 3) - 0.5f) * 3.0f, up) * (1 - in) + (mid + (rnd(i, 4) - 0.5f) * 2.4f) * in;
            rubble(m, i, cos(turn) * q, y, sin(turn) * q, (0.34f + 0.3f * rnd(i, 5)) * (1 - 0.5f * in), t * 0.2f);
        }
        for (int k = 0; k < 3; k++) { float f = clamp((t - 8 - k * 5) / 7f); if (f <= 0 || f >= 1) continue; band(m, 0, mid, 0, k == 1 ? 1 : 0, k == 0 ? 1 : 0.2f, k == 2 ? 1 : 0, r * (1.7f - 1.5f * ease(f)), 0.2f * f + 0.04f, k == 1 ? VIOLET : CRIM, smooth(f * 4)); }
        flash(m, 0, mid, 0, 1.5f, (t - 20) / 8);
        float born = ease((t - 18) / 6), turn = smooth((t - 24) / 8), high = mix(mid, 0.95f, turn);
        if (born > 0 && out > 0) {
            PaintFigure.rest(); PaintFigure.bend(0, 0, 0, 0.6f);
            float s = 0.105f * born, tip = -PI / 2 * (1 - turn), lift = high + 0.35f * sin((t - 18) * 0.12f) * (1 - turn);
            SWORD.draw(m, -20 * s * sin(turn * PI / 2), lift - 20 * s * (1 - turn), 0, s, PI / 2, tip, -99, 99, 0.1f, alpha(WHITE, out));
            for (int k = 0; k < 3; k++) { for (int i = 0; i <= 10; i++) { float f = i / 10f, a = k * TAU / 3 + t * 0.4f + f * 4, q = 1.0f * (1 - 0.4f * f); m.point(cos(a) * q * born, 0.1f + (mid + 2.4f) * f, sin(a) * q * born, 0.09f * sin(PI * f), alpha(k == 0 ? PALE : CRIM, out * born * (1 - turn))); } m.ribbon(RIBBON, true, 0, 0.5f); }
        }
    }

    /** Lightened Step: the ground lets go. Marks that point up climb round him, clods and little blocks float up slowly and hang turning. */
    private static void lighten(MagicMesh m, float t, float dur, float r, float out) {
        float in = smooth(t / 5);
        shock(m, 0, 0, 0, r * 0.7f, t / 14, VIOLET);
        for (int i = 0, n = m.some(22, 10); i < n; i++) {
            float a = i * 2.39996f, q = r * (0.38f + 0.3f * rnd(i, 1)), born = 7 * rnd(i, 2), up = ease((t - born) / (dur * 0.75f)); if (t < born) continue;
            float y = 0.15f + up * (0.8f + 2.0f * rnd(i, 3)) + 0.1f * sin(t * 0.14f + i), s = (0.2f + 0.3f * rnd(i, 4)) * (1 - 0.3f * up) * in * out;
            chunk(m, i % 2 == 0 ? GRASS : STONEB, cos(a) * q, y, sin(a) * q, s, up * (rnd(i, 5) - 0.5f) * 2, i + up * 1.5f);
            line(m, cos(a) * q, Math.max(0.05f, y - 1.3f), sin(a) * q, cos(a) * q, y - s * 0.7f, sin(a) * q, 0.005f, 0.06f, alpha(VIOLET, 0), alpha(PALE, out * 0.8f), true);
        }
        for (int i = 0, n = m.some(18, 9); i < n; i++) { float a = i * TAU / 9 + t * 0.06f + (i / 9) * 0.35f, f = frac(t / 18 + i / 18f + (i % 9) / 9f), q = Math.min(1.8f, r * 0.45f); chevron(m, cos(a) * q, 0.3f + 3.0f * f, sin(a) * q, 0.42f - 0.14f * f, 1, VIOLET, WHITE, out * in * sin(PI * f)); }
    }

    /** Ground Slam: a black blow into his own feet, and the ground heaves out round him in two waves of broken slabs. */
    private static void slam(MagicMesh m, float t, float dur, float r, float out) {
        float hit = t - 2;
        for (int s = 0; s < 6; s++) { float a = s * TAU / 6, f = clamp(t / 3), left = 1 - smooth((t - 3) / 4); line(m, cos(a) * 1.3f, 4.5f * (1 - f) + 1.2f, sin(a) * 1.3f, cos(a) * 1.2f, 3.2f * (1 - f), sin(a) * 1.2f, 0.02f, 0.3f, alpha(CRIM, 0), alpha(BLACK, left), false); line(m, cos(a) * 1.35f, 4.5f * (1 - f) + 1.2f, sin(a) * 1.35f, cos(a) * 1.25f, 3.2f * (1 - f), sin(a) * 1.25f, 0.01f, 0.09f, alpha(CRIM, 0), alpha(ROSE, left), true); }
        if (hit < 0) return;
        dent(m, 0, 0, 0, r * 0.6f, 0.6f * out);
        cracks(m, 0, 0, 0, r * 1.15f, 12, 17, clamp(hit / 3), out);
        shock(m, 0, 0, 0, r * 1.2f, hit / 9, CRIM); shock(m, 0, 0, 0, r, (hit - 4) / 10, VIOLET);
        for (int w = 0; w < 2; w++) {
            int n = m.some(w == 0 ? 10 : 16, w == 0 ? 7 : 9); float q = r * (w == 0 ? 0.46f : 0.76f), e = hit - w * 2.5f; if (e < 0) continue;
            for (int i = 0; i < n; i++) {
                float a = i * TAU / n + w * 0.3f, jump = sin(PI * clamp(e / 9)), stay = ease(e / 3) * (1 - smooth((e - dur + 12) / 8)), s = (w == 0 ? 0.46f : 0.38f) * (0.8f + 0.4f * rnd(i, w + 1));
                chunk(m, i % 2 == 0 ? GRASS : i % 4 == 1 ? DARK : STONEB, cos(a) * q, stay * s * 0.35f + jump * (w == 0 ? 0.55f : 0.4f) * (0.5f + rnd(i, w + 3)) - 0.3f * (1 - stay), sin(a) * q, s * stay, 0.7f * stay, -a + PI / 2);
            }
        }
        for (int i = 0, n = m.some(14, 7); i < n; i++) { float a = i * 2.39996f, e = hit / 12; if (e >= 1) break; float q = r * (0.5f + 0.8f * ease(e) * rnd(i, 9)); line(m, cos(a) * q * 0.8f, 0.2f, sin(a) * q * 0.8f, cos(a) * q, 0.3f + 2.4f * sin(PI * e) * rnd(i, 6), sin(a) * q, 0.02f, 0.11f * (1 - e), alpha(CRIM, 0), alpha(ROSE, 1 - e), true); }
    }

    /** Inward Pull: claws of force rake in along the ground, leaving furrows; everything skids to one point and is wound into a tight black knot. */
    private static void pull(MagicMesh m, float t, float dur, float r, float out) {
        float e = clamp(t / 10), in = ease(e);
        for (int k = 0, n = m.some(12, 8); k < n; k++) {                            // the claws: hooked furrows, from the rim to the knot
            float a0 = k * TAU / n + 0.2f, head = 1 - 0.9f * in, tail = Math.min(1.05f, head + 0.65f * (1 - smooth((t - 14) / 12)) + 0.1f);
            for (int o = 0; o < 2; o++) {
                for (int i = 0; i <= 9; i++) { float f = mix(tail, head, i / 9f), q = r * f, a = a0 + 1.1f * (1 - f) * (1 - f); m.point(cos(a) * q, 0.06f + 0.02f * o + 0.0f + (1 - f) * 0.1f + 1.5f * sin(PI * clamp(i / 9f * 1.1f - 0.1f)) * (1 - in) * 0.8f + 2.2f * (i / 9f) * (1 - f), sin(a) * q, (o == 0 ? 0.75f : 0.25f) * sin(PI * clamp(0.08f + i / 9f * 0.84f)), alpha(o == 0 ? BLACK : k % 2 == 0 ? CRIM : PALE, out)); }
                m.ribbon(RIBBON, o == 1, 0, 0.5f);
            }
        }
        for (int i = 0, n = m.some(20, 10); i < n; i++) {
            float a0 = i * 2.39996f, q = r * (0.55f + 0.5f * rnd(i, 1)) * (1 - ease(e * (0.8f + 0.4f * rnd(i, 2)))) + 0.55f + 0.5f * rnd(i, 3), a = a0 + 2.2f * in;
            rubble(m, i, cos(a) * q, 0.15f + 0.8f * sin(PI * e) * rnd(i, 4) + 1.0f * rnd(i, 5) * in, sin(a) * q, (0.24f + 0.28f * rnd(i, 6)) * out, t * 0.3f * (1 - e));
        }
        for (int k = 0; k < 3; k++) { float f = frac(t / 9 + k / 3f); if (t > 24) break; band(m, 0, 0.1f + 0.5f * f, 0, 0, 1, 0, r * (1 - f) + 0.6f, 0.08f, VIOLET, out * sin(PI * f)); }
        float knot = smooth((t - 4) / 6) * out, tight = 3.4f - 1.0f * smooth((t - 8) / 8);
        if (knot > 0.02f) {                                                          // the knot: black bands wound about one another
            float y = 2.3f;
            m.halo(0, y, 0, 1.8f, 6.0f, alpha(CRIM, 0.6f * knot));
            chunk(m, VEIN, 0, y, 0, 3.0f * knot, t * 0.21f, t * 0.17f);
            for (int k = 0; k < 4; k++) { float a = k * PI / 4 + t * 0.12f; band(m, 0, y, 0, cos(a) * (k % 2 == 0 ? 1 : 0.4f), sin(a * 1.7f), sin(a), tight * (0.8f + 0.12f * k) * knot, 0.18f, k % 2 == 0 ? CRIM : VIOLET, knot); }
        }
        flash(m, 0, 2.3f, 0, 3.8f, (t - 9) / 8);
    }

    /** Weightless Burst: up, not down. The ground round him is flung into the sky in blocks, on pillars of pale force. */
    private static void throwUp(MagicMesh m, float t, float dur, float r, float out) {
        float in = smooth(t / 3);
        shock(m, 0, 0, 0, r * 1.1f, t / 10, VIOLET);
        dent(m, 0, 0, 0, r * 0.7f, 0.3f * in * out);
        for (int i = 0, n = m.some(12, 8); i < n; i++) {                            // slabs torn up in a ring, each riding a spike of force; low behind him so he sees
            float a = i * TAU / n + 0.26f, q = r * (0.68f + 0.2f * (i % 2)), e = clamp((t - i % 3) / (dur - 5)), back = cos(a) < -0.3f ? 0.35f : cos(a) < 0.4f ? 0.65f : 1;
            float x = cos(a) * q, z = sin(a) * q, y = -0.6f * (1 - back) - 0.3f + (2.6f + 1.8f * rnd(i, 1)) * ease(e * 1.3f) * back;
            chunk(m, i % 3 == 0 ? STONEB : GRASS, x, y, z, (1.15f + 0.5f * rnd(i, 5)) * out * back, e * (rnd(i, 6) - 0.5f) * 2.5f, i + e * 2);
            if (y > 0.5f) point3(m, x, 0, z, 0, y - 0.5f * back, 0, 0.34f * back, 0.34f * back, 0.15f, 1, 4, i, NIGHT, i % 2 == 0 ? VIOLET : PALE, out * (1 - smooth((t - 16) / 10)));
        }
        for (int i = 0, n = m.some(18, 10); i < n; i++) {
            float a = i * 2.39996f, q = 1.8f + r * 0.3f * (float) Math.sqrt(rnd(i, 2)), e = clamp((t - 3 * rnd(i, 3)) / (dur - 3)), y = 0.2f + (2.2f + 2.4f * rnd(i, 4)) * sin(PI * 0.62f * ease(e * 1.15f));
            if (t < 3 * rnd(i, 3)) continue;
            chunk(m, i % 3 == 0 ? STONEB : GRASS, cos(a) * q, y, sin(a) * q, (0.3f + 0.35f * rnd(i, 5)) * out, e * (rnd(i, 6) - 0.5f) * 5, i + e * 3);
        }
        for (int k = 0; k < 3; k++) { float f = clamp((t - 2 - k * 4) / 16); if (f > 0 && f < 1) band(m, 0, 0.2f + 3.4f * ease(f), 0, 0, 1, 0, r * (0.95f - 0.15f * f), 0.24f * (1 - 0.6f * f), k == 1 ? PALE : VIOLET, sin(PI * f) * out); }
        for (int i = 0, n = m.some(8, 5); i < n; i++) { float a = i * TAU / n + 0.4f, f = clamp((t - 1 - i % 2 * 3) / 13); if (f <= 0 || f >= 1) continue; chevron(m, cos(a) * r * 0.55f, 0.6f + 4.2f * ease(f), sin(a) * r * 0.55f, 1.35f, 1, VIOLET, WHITE, sin(PI * f) * out); }
    }

    /** Falling Weight: an enormous weight of black iron falls out of the sky and strikes; the ground breaks, everything near is shoved off. */
    private static void falling(MagicMesh m, float t, float dur, float r, float out) {
        float fall = clamp(t / 4.5f), hit = t - 4.5f, y = 11 * (1 - fall * fall * fall), size = r / 6 * 0.165f;
        dent(m, 0, 0, 0, r * (0.3f + 0.45f * fall), (0.3f + 0.45f * fall) * out);
        float squash = hit < 0 ? 0 : sin(PI * clamp(hit / 4)) * 0.35f, sink = smooth((t - dur + 9) / 9);
        PaintFigure.rest(); WEIGHT.draw(m, 0, y - 0.15f - squash - sink * 31 * size, 0, size, 0.5f, hit < 0 ? 0.06f * (1 - fall) : 0, sink > 0 ? 0.01f : -99, 99, 0.1f, 0xFFFFFFFF);
        if (hit < 0) {
            for (int i = 0; i < 8; i++) { float a = i * TAU / 8, q = 2.4f * r / 6; line(m, cos(a) * q, y + 9, sin(a) * q, cos(a) * q, y + 1.5f, sin(a) * q, 0.01f, 0.2f, alpha(CRIM, 0), alpha(i % 2 == 0 ? PALE : CRIM, 1), true); }
            band(m, 0, 0.05f, 0, 0, 1, 0, r * (1 - 0.5f * fall), 0.14f, CRIM, smooth(t / 2));
            return;
        }
        shock(m, 0, 0, 0, r * 1.25f, hit / 9, CRIM); shock(m, 0, 0, 0, r, (hit - 3) / 11, VIOLET);
        cracks(m, 0, 0, 0, r * 1.2f, 13, 23, clamp(hit / 3), out);
        flash(m, 0, 0.6f, 0, r * 0.55f, hit / 6);
        for (int i = 0, n = m.some(24, 12); i < n; i++) {
            float a = i * TAU / n, e = clamp(hit / 15), q = 2.6f * r / 6 + (r * 0.55f) * ease(e) * (0.7f + 0.6f * rnd(i, 1));
            rubble(m, i, cos(a) * q, 0.15f + 3.0f * sin(PI * e) * rnd(i, 2), sin(a) * q, (0.35f + 0.45f * rnd(i, 3)) * out, hit * 0.35f);
        }
        for (int i = 0, n = m.some(12, 8); i < n; i++) { float a = i * TAU / n + 0.2f, e = hit / 14; if (e >= 1) break; float q = r * (0.55f + 0.55f * ease(e)); FlowSoft.puff(m, cos(a) * q, 0.3f + e * 0.6f, sin(a) * q, 0.5f + 0.8f * e, 0xFF5A4A52, 0xFF9C8A8E, 0.8f * (1 - e), i, t); }
    }

    // ------------------------------------------------------------------ where it hits
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        float out = 1 - smooth((t - dur + 6) / 6);
        switch (spell) {
            case 0 -> infighting(m, t, dur, p, out);
            case 2 -> implode(m, t, dur, p, out);
            case 5 -> gladiator(m, t, dur, p, out);
            case 6 -> shatter(m, t, dur, p, out);
            case 8 -> weights(m, t, dur, p, out);
            case 16 -> singularity(m, t, dur, p);
            default -> { return false; }
        }
        return true;
    }

    /** Heavy Infighting: a great stone fist drives him down, the ground leaps up in pillars to meet him, and then lets go of its weight and hangs in the air. */
    private static void infighting(MagicMesh m, float t, float dur, float p, float out) {
        float s = Math.min(1.8f, 1.35f * p), hit = t - 4, ground = -1;
        float f = clamp(t / 4), fy = 0.9f * s + 4.5f * (1 - f * f) + (hit > 0 ? 0.3f * smooth(hit / 8) : 0), fl = 1 - smooth((hit - 6) / 6);
        if (fl > 0.02f) { PaintFigure.rest(); FIST.draw(m, 0, fy + 0.4f, 0, 0.085f * s, 0.6f, PI / 2, -99, 99, 0.1f, alpha(WHITE, fl)); }
        for (int i = 0; i < 5; i++) { float a = i * TAU / 5, q = 0.75f * s; line(m, cos(a) * q, fy + 3.6f, sin(a) * q, cos(a) * q * 0.8f, fy + 0.6f, sin(a) * q * 0.8f, 0.01f, 0.12f * s, alpha(CRIM, 0), alpha(i % 2 == 0 ? PALE : CRIM, fl * (1 - clamp(hit / 4))), true); }
        dent(m, 0, ground, 0, 1.5f * s, 0.6f * out * f);
        if (hit < 0) return;
        flash(m, 0, 0.9f * s, 0, 1.3f * s, hit / 7); shock(m, 0, ground, 0, 3.0f * s, hit / 10, CRIM); cracks(m, 0, ground, 0, 2.4f * s, 9, 4, clamp(hit / 3), out);
        float rise = ease(hit / 4), hang = smooth((hit - 7) / (dur - 11));
        for (int i = 0; i < 7; i++) {                                                // seven stone teeth that rise, then drift loose
            float a = i * TAU / 7 + 0.25f, q = s * (1.55f - 0.25f * rise), high = s * (1.5f + 0.8f * rnd(i, 1));
            for (int k = 0; k < 3; k++) {
                float b = s * (0.62f - 0.13f * k), y = ground - 0.6f + rise * (0.6f + high * (k + 0.4f) / 3) + hang * (0.3f + 0.45f * k) * (0.6f + rnd(i + k, 2));
                float qq = q * (1 - 0.14f * k) + hang * 0.2f * k;
                chunk(m, k == 2 ? (i % 2 == 0 ? GRASS : VEIN) : k == 1 ? STONEB : DARK, cos(a) * qq, y, sin(a) * qq, b * out, (0.35f - 0.1f * k) + hang * (rnd(i, k + 3) - 0.5f) * 1.6f, -a + PI / 2 + hang * k);
            }
        }
        for (int k = 0; k < 2; k++) band(m, 0, 0.1f + k * 0.75f + 0.12f * sin(t * 0.25f + k * 2), 0, 0.15f * (k == 0 ? 1 : -1), 1, 0, s * (1.15f - 0.2f * k), 0.09f, k == 0 ? CRIM : VIOLET, smooth((hit - 4) / 4) * out);
    }

    /** Gravity Sphere's end: everything round is sucked in, the ball shrinks to a point, and it lets go in shells of force. */
    private static void implode(MagicMesh m, float t, float dur, float p, float out) {
        float s = Math.max(1.7f, Math.min(2.4f, 1.9f * p)), in = clamp(t / 7), go = t - 7;
        if (go < 0) {
            hole(m, 0, 0, 0, 1.15f * s * (1 - 0.65f * smooth(in)), t, 1);
            for (int i = 0, n = m.some(14, 8); i < n; i++) { float a = way(i, n, 0), b = way(i, n, 1), c = way(i, n, 2), q = 2.8f * s * (1 - in * in) + 0.2f; line(m, a * (q + 1), b * (q + 1) * 0.7f, c * (q + 1), a * q, b * q * 0.7f, c * q, 0.02f, 0.12f, alpha(CRIM, 0), alpha(i % 2 == 0 ? PALE : CRIM, smooth(in * 4)), true); rubble(m, i, a * q * 0.8f, b * q * 0.55f, c * q * 0.8f, 0.34f * s * (1 - 0.6f * in), t * 0.4f); }
            return;
        }
        float e = go / (dur - 7), up = ease(go / 4), thin = 1 - smooth((go - 5) / 9);
        flash(m, 0, 0, 0, 1.7f * s, go / 7);
        for (int o = 0; o < 2; o++) {
            float w = s * thin * (o == 0 ? 1 : 0.4f);
            m.point(0, -1, 0, 0.3f * w, alpha(o == 0 ? BLACK : CRIM, thin)); m.point(0, 0, 0, 1.2f * w, alpha(o == 0 ? BLACK : ROSE, thin)); m.point(0, 3.0f * up, 0, 0.65f * w, alpha(o == 0 ? BLACK : ROSE, thin)); m.point(0, 6.5f * up, 0, 0.02f, alpha(o == 0 ? BLACK : CRIM, thin * 0.5f));
            m.ribbon(RIBBON, o == 1, 0, 0.5f);
        }
        for (int k = 0; k < 3; k++) { float f = clamp((go - k) / 11); if (f <= 0 || f >= 1) continue; band(m, 0, 0, 0, k == 0 ? m.eye(0) : k == 1 ? 1 : 0.2f, k == 0 ? m.eye(1) : 0.15f, k == 0 ? m.eye(2) : k == 2 ? 1 : 0, 3.0f * s * ease(f), 0.5f * s * (1 - f), k == 1 ? VIOLET : CRIM, 1 - f * f); }
        float core = 1 - smooth(go / 9); if (core > 0.03f) { m.orb(MOON, false, 0, 0, 0, 0.9f * s * core * (1 + go * 0.08f), 0, BLACK, EVEN, 16); m.orb(SOFT, true, 0, 0, 0, 1.0f * s * core * (1 + go * 0.08f), 0, alpha(ROSE, core), RIM, 16); }
        for (int i = 0, n = m.some(16, 8); i < n; i++) { float d = 2.6f * s * ease(e) * (0.6f + 0.6f * rnd(i, 4)) + 0.2f; rubble(m, i, way(i, n, 0) * d, way(i, n, 1) * d * 0.8f - 1.1f * e * e, way(i, n, 2) * d, 0.46f * s * out, i + go * 0.3f); }
        shock(m, 0, -0.95f, 0, 2.8f * s, go / 12, CRIM); cracks(m, 0, -1, 0, 2.0f * s, 8, 31, clamp(go / 3), out);
    }

    /** Gladiator: three blows from three sides, five ticks apart; with each the arena wall of stone round the foe rises another step. */
    private static void gladiator(MagicMesh m, float t, float dur, float p, float out) {
        float s = Math.max(1.15f, Math.min(1.7f, 1.4f * p)), ground = -1;
        dent(m, 0, ground, 0, 1.9f * s, 0.6f * out * smooth(t / 3));
        int blows = t < 3 ? 0 : t < 8 ? 1 : t < 13 ? 2 : 3;
        for (int k = 0; k < 3; k++) {
            float age = t - k * 5, f = clamp(age / 3), hit = age - 3; if (age < 0) continue;
            float a = k == 0 ? -1.9f : k == 1 ? 1.9f : 0.2f, d = 2.8f * (1 - f * f) + 0.45f, fx = cos(a) * d * (k == 2 ? 0 : 1), fz = sin(a) * d * (k == 2 ? 0 : 1), fy = 0.6f + (k == 2 ? d * 1.6f : d * 0.9f);
            float left = 1 - smooth((hit - 2) / 4);
            if (left > 0.02f) {
                PaintFigure.rest(); FIST.draw(m, fx, fy, fz, 0.092f * s * (k == 2 ? 1.3f : 1), k == 2 ? 0.6f : (float) Math.atan2(-fx, -fz), k == 2 ? PI / 2 : 0.7f, -99, 99, 0.1f, alpha(WHITE, left));
                line(m, fx * 2.4f, fy + 2.0f, fz * 2.4f, fx * 1.25f, fy + 0.5f, fz * 1.25f, 0.02f, 0.3f * s, alpha(CRIM, 0), alpha(k == 1 ? VIOLET : CRIM, left), true);
            }
            if (hit >= 0) { flash(m, fx * 0.5f, 0.5f + 0.3f * k, fz * 0.5f, (1.0f + 0.3f * k) * s, hit / 6); shock(m, 0, ground, 0, (2.0f + 0.7f * k) * s, hit / 9, k == 1 ? VIOLET : CRIM); }
        }
        cracks(m, 0, ground, 0, 2.6f * s, 10, 41, clamp(t / 13), out);
        for (int i = 0, n = m.some(12, 8); i < n; i++) {
            float a = i * TAU / n, q = 2.2f * s;
            for (int k = 0; k < Math.min(blows, i % 2 == 0 ? 3 : 2); k++) {
                float born = t - 3 - k * 5, up = ease(born / 3); if (born < 0) continue;
                chunk(m, k == 2 ? VEIN : (i + k) % 3 == 0 ? DARK : STONEB, cos(a) * q, ground + 0.3f * s + k * 0.6f * s * up + 0.3f * sin(PI * clamp(born / 6)), sin(a) * q, 0.62f * s * out, 0, -a);
            }
        }
        if (t > 13) for (int i = 0; i < 4; i++) { float a = i * TAU / 4 + 0.6f, f = frac((t - 13) / 10 + i * 0.25f); chevron(m, cos(a) * 0.9f * s, 2.4f - 1.4f * f, sin(a) * 0.9f * s, 0.55f, -1, BLACK, CRIM, out * sin(PI * f)); }
    }

    /** The rock sword breaks on what it strikes: long stone splinters stab out of the middle, its halves and the rubble fly. */
    private static void shatter(MagicMesh m, float t, float dur, float p, float out) {
        float s = Math.max(1.4f, Math.min(2.2f, 1.45f * p)), e = clamp(t / dur), grow = ease(t / 4);
        flash(m, 0, 0, 0, 1.8f * s, t / 7);
        for (int i = 0, n = m.some(13, 9); i < n; i++) {                            // splinters of the blade, standing out of the wound
            float a = way(i, n, 0), b = Math.abs(way(i, n, 1)) * 0.9f - 0.1f, c = way(i, n, 2), L = s * (1.3f + 1.5f * rnd(i, 1)) * grow * out, d = s * 0.25f + s * 1.3f * smooth((t - 9) / (dur - 9));
            thorn(m, a * d, b * d, c * d, a * L * 0.75f, b * L * 0.75f, c * L * 0.75f, 0.17f * s * out, i % 4 == 0 ? 0xFF2A0618 : 0xFF100C16, i % 4 == 0 ? 0xFFA83464 : 0xFF746C88);
            if (i < 8) rubble(m, i + 3, a * (d + L), b * (d + L), c * (d + L), 0.27f * s * out, i + t * 0.2f);
        }
        shock(m, 0, -0.95f, 0, 3.0f * s, t / 11, CRIM); cracks(m, 0, -1, 0, 2.4f * s, 9, 13, clamp(t / 3), out); dent(m, 0, -1, 0, 1.6f * s, 0.5f * out);
        for (int k = 0; k < 2; k++) { float f = clamp((t - k * 2) / 10); if (f > 0 && f < 1) band(m, 0, 0, 0, 1, 0.3f - 0.6f * k, 0.5f * k, 2.4f * s * ease(f), 0.2f * (1 - f), k == 0 ? CRIM : VIOLET, 1 - f); }
        for (int i = 0, n = m.some(15, 9); i < n; i++) { float d = s * (0.2f + 2.3f * ease(e) * (0.5f + 0.7f * rnd(i, 2))); rubble(m, i, way(i, n, 0) * d, Math.max(-0.9f, way(i, n, 1) * d * 0.6f + 1.2f * sin(PI * e) - 1.6f * e * e), way(i, n, 2) * d, (0.22f + 0.3f * rnd(i, 3)) * s * out, t * 0.35f + i); }
    }

    /** Weighted Blows: two great weights drop into his hands, the ground sags under them, and the weight stays on as a red-violet ring at each fist. */
    private static void weights(MagicMesh m, float t, float dur, float p, float out) {
        float fall = clamp(t / 4.5f), hit = t - 4.5f, q = 1.25f, turn = 0.7f;
        for (int s = -1; s < 2; s += 2) {
            float x = cos(turn) * q * s, z = sin(turn) * q * s, y = -0.55f + 2.4f * (1 - fall * fall) - 0.25f * sin(PI * clamp(hit / 4)), gone = smooth((t - dur + 6) / 5);
            PaintFigure.rest(); WEIGHT.draw(m, x * (1 - 0.5f * gone), y, z * (1 - 0.5f * gone), 0.029f * (1 - 0.8f * gone), turn, 0, -99, 99, 0.1f, 0xFFFFFFFF);
            if (hit < 0) for (int k = -1; k < 2; k += 2) line(m, x + 0.25f * k, y + 3.2f, z, x + 0.25f * k, y + 0.9f, z, 0.01f, 0.11f, alpha(CRIM, 0), alpha(PALE, 1), true);
            else {
                shock(m, x, -1, z, 1.3f, hit / 8, CRIM); cracks(m, x, -1, z, 1.2f, 7, s + 3, clamp(hit / 3), out); dent(m, x, -1, z, 0.7f, 0.55f * out);
                m.halo(x, y + 0.4f, z, 0.6f, 1.3f, alpha(CRIM, 0.6f * out));
                for (int k = 0; k < 2; k++) band(m, x, y + 0.2f + 0.45f * k + 0.08f * sin(t * 0.7f + k), z, 0, 1, 0, 0.62f - 0.1f * k, 0.06f, k == 0 ? CRIM : VIOLET, out * smooth(hit / 3));
                for (int i = 0; i < 4; i++) { float a = i * TAU / 4 + s, e = hit / 9; if (e >= 1) break; rubble(m, i, x + cos(a) * (0.5f + e), -0.9f + 0.8f * sin(PI * e), z + sin(a) * (0.5f + e), 0.2f * (1 - e * 0.5f), e * 3); }
            }
        }
        if (hit >= 0) shock(m, 0, -1, 0, 2.6f, hit / 10, VIOLET);
    }

    /** Featherfall: his own weight comes off him. Two rings lift from the feet over his head, pebbles hang in the air and long pale feathers drift down round him, slowly, for as long as it lasts. */
    private static void featherfall(MagicMesh m, float t, float dur, float g) {
        float in = smooth(t / 4), out = 1 - smooth((t - dur + 12) / 12);
        for (int k = 0; k < 3; k++) { float f = (t - k * 3) / 14f; if (f <= 0 || f >= 1) continue; band(m, 0, g - 1 + 2.8f * ease(f), 0, 0, 1, 0, 1.35f - 0.3f * f, 0.11f * (1 - f) + 0.02f, VIOLET, 1 - f * f); ripple(m, 0, g - 1 + 2.8f * ease(f), 0, 0, 1, 0, 1.9f, f, WHITE); }
        for (int i = 0, n = m.some(9, 6); i < n; i++) {                             // feathers: a spine and a soft vane, rocking as they fall
            float f = frac(t / 46 + rnd(i, 1)), a = i * TAU / n + t * 0.025f, q = 1.6f + 0.45f * rnd(i, 2) + 0.18f * sin(t * 0.14f + i), y = g + 2.0f - 2.9f * f, rock = 0.6f * sin(t * 0.17f + i * 2);
            float x = cos(a) * q, z = sin(a) * q, dx = -sin(a) * cos(rock) * 0.46f, dz = cos(a) * cos(rock) * 0.46f, dy = sin(rock) * 0.4f, left = out * in * sin(PI * clamp(f * 1.1f));
            for (int o = 0; o < 2; o++) {
                for (int k = 0; k <= 5; k++) { float u = k / 5f * 2 - 1; m.point(x + dx * u, y + dy * u - 0.09f * u * u, z + dz * u, (o == 0 ? 0.19f : 0.03f) * sin(PI * clamp(0.04f + k / 5f * 0.9f)) + 0.004f, alpha(o == 0 ? (i % 3 == 0 ? VIOLET : PALE) : WHITE, left)); }
                m.ribbon(RIBBON, o == 1, 0, 0.5f);
            }
        }
        for (int i = 0, n = m.some(7, 5); i < n; i++) { float a = i * TAU / n + 0.3f - t * 0.018f, q = 1.15f, up = ease(t / 24); chunk(m, i % 2 == 0 ? STONEB : GRASS, cos(a) * q, g - 0.95f + up * (0.35f + 0.55f * rnd(i, 3)) + 0.09f * sin(t * 0.12f + i), sin(a) * q, 0.24f * in * out, t * 0.02f + i, t * 0.03f); }
        for (int i = 0, n = m.some(10, 6); i < n; i++) { float a = i * 2.39996f, f = frac(t / 22 + rnd(i, 4)); line(m, cos(a) * 1.05f, g - 1 + 2.2f * f, sin(a) * 1.05f, cos(a) * 1.05f, g - 0.65f + 2.2f * f, sin(a) * 1.05f, 0.005f, 0.035f, alpha(VIOLET, 0), alpha(WHITE, out * in * sin(PI * f)), true); }
        shock(m, 0, g - 1, 0, 2.2f, t / 16, VIOLET);
    }

    /** Gravity Singularity: a black hole with a broad disc hangs over the spot, tears the ground up block by block and winds it in; then it closes to a point and crushes everything at once. */
    private static void singularity(MagicMesh m, float t, float dur, float p) {
        float crush = 44, go = t - crush, R = Math.max(1.6f, Math.min(4, p)) * 2.5f, ground = -1.15f, y = 1.6f;
        float grow = ease(t / 10), shrink = 1 - smooth((t - crush + 6) / 6), r = 2.0f * grow * (0.2f + 0.8f * shrink);
        dent(m, 0, ground, 0, R * 0.85f, 0.65f * grow * (1 - smooth((t - dur + 6) / 6)));
        cracks(m, 0, ground, 0, R, 13, 19, ease(t / 30), 1 - smooth((t - dur + 6) / 6));
        if (go < 0) {
            float left = 1;
            for (int k = 0, n = m.some(7, 4); k < n; k++) {                          // the broad disc: spiral arms winding in, tipped
                for (int o = 0; o < 2; o++) {
                    for (int i = 0; i <= 11; i++) { float f = i / 11f, a = k * TAU / n + t * 0.19f + 3.6f * f, q = R * 0.82f * grow * (1 - f) * (1 - f) + r * 1.15f; m.point(cos(a) * q, y + 0.2f * cos(a) * q * 0.8f + 0.02f * o, sin(a) * q, (o == 0 ? 0.62f : 0.17f) * (0.2f + 0.8f * f), alpha(o == 0 ? NIGHT : k % 2 == 0 ? CRIM : PALE, left * smooth(f * 3) * (o == 0 ? 0.85f : 1))); }
                    m.ribbon(RIBBON, o == 1, 0, 0.5f);
                }
            }
            for (int i = 0, n = m.some(36, 16); i < n; i++) {                        // the ground going up into it
                float f = frac(t / 26 + rnd(i, 1)), a = i * 2.39996f + 4.2f * f * f + t * 0.04f, q = R * (0.45f + 0.55f * rnd(i, 2)) * (1 - f * f) + r, yy = mix(ground + 0.2f, y, f * f * f) + 0.9f * sin(PI * f) * rnd(i, 3);
                if (t / 26 + rnd(i, 1) < 1) continue;
                rubble(m, i, cos(a) * q, yy, sin(a) * q, (0.85f - 0.55f * f) * (0.7f + 0.5f * rnd(i, 4)) * shrink, t * 0.2f);
            }
            for (int i = 0, n = m.some(24, 12); i < n; i++) { float a = i * 2.39996f, f = frac(t / 9 + rnd(i, 5)), q = R * (1.05f - 0.85f * f * f); line(m, cos(a) * (q + 1.2f), y + way(i, n, 1) * 2 * (1 - f), sin(a) * (q + 1.2f), cos(a) * q, y + way(i, n, 1) * 1.5f * (1 - f), sin(a) * q, 0.01f, 0.08f, alpha(VIOLET, 0), alpha(PALE, smooth(f * 4) * (1 - f)), true); }
            hole(m, 0, y, 0, r, t, 1);
            m.streak(SOFT, true, 0, y - 1.4f, 0, 0, 2.8f, 0, 0.5f * shrink, alpha(CRIM, 0.3f * grow), alpha(CRIM, 0.3f * grow));
            return;
        }
        float e = go / (dur - crush), out = 1 - smooth((e - 0.5f) / 0.5f);
        flash(m, 0, y, 0, 3.6f, go / 5);
        shock(m, 0, ground, 0, R * 1.2f, go / 6, CRIM); shock(m, 0, ground, 0, R * 0.8f, (go - 1) / 6, VIOLET);
        for (int k = 0; k < 2; k++) { float f = clamp((go - k) / 6); if (f > 0 && f < 1) band(m, 0, y, 0, k, 1 - k, 0.2f, R * 0.9f * ease(f), 0.35f * (1 - f), CRIM, 1 - f * f); }
        for (int i = 0, n = m.some(28, 14); i < n; i++) { float a = i * TAU / n + rnd(i, 1), d = R * (0.15f + 0.9f * ease(e) * (0.6f + 0.5f * rnd(i, 2))); rubble(m, i, cos(a) * d, ground + 0.2f + 2.4f * sin(PI * clamp(e * 1.2f)) * rnd(i, 3), sin(a) * d, (0.3f + 0.35f * rnd(i, 4)) * out, go * 0.4f + i); }
        for (int i = 0, n = m.some(10, 6); i < n; i++) { float a = i * TAU / n; chevron(m, cos(a) * R * 0.45f, 2.8f - 3.0f * ease(e), sin(a) * R * 0.45f, 0.9f, -1, BLACK, CRIM, out); }
    }
}
