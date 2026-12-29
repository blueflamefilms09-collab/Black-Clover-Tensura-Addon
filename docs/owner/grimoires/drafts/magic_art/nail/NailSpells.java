package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Nail Magic, one drawing for each spell: forged iron nails with red hot heads for the thrown and driven ones, long pink-and-ivory fingernails for the grown ones. */
final class NailSpells extends MagicArt {
    private static final String[] PAGES = {"attribute_bolt", "attribute_cut", "attribute_field", "attribute_domain", "attribute_guard",
            "nail_barrage", "nail_driver", "nail_mail", "nail_pin", "nail_storm", "nail_claws", "nail_hook", "nail_lance", "nail_hardening", "nail_thicket"};
    private static final int BOLT_ = 0, MANIFEST = 1, FIELD = 2, DOMAIN = 3, GUARD = 4, BARRAGE = 5, DRIVER = 6, MAIL = 7, PIN = 8, STORM = 9, CLAWS = 10, HOOK_ = 11, LANCE = 12, HARDEN = 13, THICKET = 14;
    private static final int IRON = 0xFF1F2129, EDGE = 0xFFA9B0C2, EMBER = 0xFFFF7A22, RED = 0xFFD23A08, HOT = 0xFFFFE9A8, WHITE = 0xFFFFFFFF, DUST = 0xFFB9AFA0, DIRT = 0xFF2A201A, CLOD = 0xFF77624E,
            ROSE = 0xFFF2A294, IVORY = 0xFFFFF0DA, PLUM = 0xFF9A4A52, STEEL_ = 0xFFBFD0EA;
    private static final int KIT = NAMES.length - 1;
    private static final PaintFigure NAIL = new PaintFigure("nail_iron", KIT), HAMMER = new PaintFigure("nail_hammer", KIT), STAPLE = new PaintFigure("nail_staple", KIT), PLATE = new PaintFigure("nail_plate", KIT),
            HOOK = new PaintFigure("nail_hook", KIT), CLAW = new PaintFigure("nail_claw", KIT), STEEL = new PaintFigure("nail_steel", KIT), SPROUT = new PaintFigure("nail_sprout", KIT), TWIST = new PaintFigure("nail_lance", KIT);

    @Override String[] pages() { return PAGES; }

    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        if (spell == BOLT_) bolt(m, t, dur, len);
        else if (spell == MANIFEST) manifest(m, t, dur, len);
        else if (spell == BARRAGE) barrage(m, t, dur, len);
        else if (spell == CLAWS) claws(m, t, dur);
        else if (spell == HOOK_) hook(m, t, dur, len);
        else if (spell == LANCE) lance(m, t, dur, len);
        else return false;
        return true;
    }

    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        if (spell == FIELD) field(m, t, dur, r);
        else if (spell == DOMAIN) domain(m, t, dur, r);
        else if (spell == GUARD) guard(m, t, dur);
        else if (spell == DRIVER) driver(m, t, dur, r);
        else if (spell == MAIL) mail(m, t, dur);
        else if (spell == PIN) pin(m, t, dur);
        else if (spell == STORM) storm(m, t, dur, r);
        else if (spell == HARDEN) hardening(m, t, dur);
        else if (spell == THICKET) thicket(m, t, dur, r);
        else return false;
        return true;
    }

    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        if (spell != BOLT_) return false;
        nailBomb(m, t, dur, p);
        return true;
    }

    // ------------------------------------------------------------------ shared pieces
    /** A figure with its foot at x, y, z, its up along d and its face (+z) as near n as it can be; {@code size} blocks for a unit, painted between {@code from} and {@code to} over y. */
    private static void put(MagicMesh m, PaintFigure f, float x, float y, float z, float dx, float dy, float dz, float nx, float ny, float nz, float size, float from, float to) {
        float l = len(dx, dy, dz); if (size < 0.0015f || l < 1e-5f) return;
        float tip = (float) Math.acos(Math.max(-1, Math.min(1, dy / l))), yaw = (float) Math.atan2(dx, dz), c = cos(yaw), s = sin(yaw), ct = cos(tip), st = sin(tip);
        PaintFigure.rest(); PaintFigure.bend(0, 0, (float) Math.atan2(nx * c - nz * s, nx * ct * s - ny * st + nz * ct * c), 0);
        f.draw(m, x, y, z, size, yaw, tip, from, to, 0.04f, 0xFFFFFFFF);
    }

    private static void put(MagicMesh m, PaintFigure f, float x, float y, float z, float dx, float dy, float dz, float nx, float ny, float nz, float size) { put(m, f, x, y, z, dx, dy, dz, nx, ny, nz, size, -99, 99); }

    /** A forged nail {@code l} long: its point at x, y, z, its head back along d; {@code roll} turns it, {@code hot} the glow of the head. 46 faces. */
    private static void nail(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float l, float roll, float hot) {
        float n = len(dx, dy, dz); if (l < 0.05f || n < 1e-5f) return;
        dx /= n; dy /= n; dz /= n;
        put(m, NAIL, x, y, z, dx, dy, dz, cos(roll), 0.001f, sin(roll), l / 42);
        if (hot > 0.03f) m.halo(x + dx * l * 0.93f, y + dy * l * 0.93f, z + dz * l * 0.93f, l * 0.16f, l * 0.28f, alpha(EMBER, 0.75f * hot));
    }

    /** A wire of hot iron: dark body with a burning thread in it, through the points a to b with a bow s. */
    private static void wire(MagicMesh m, float ax, float ay, float az, float bx, float by, float bz, float sx, float sy, float sz, float half, float on) {
        if (on <= 0.02f) return;
        for (int o = 0; o < 2; o++) {
            for (int i = 0; i <= 8; i++) { float f = i / 8f, b = 4 * f * (1 - f); m.point(mix(ax, bx, f) + sx * b, mix(ay, by, f) + sy * b, mix(az, bz, f) + sz * b, o == 0 ? half : half * 0.45f, alpha(o == 0 ? RED : HOT, on)); }
            m.ribbon(RIBBON, false, 0, 0.5f);
        }
    }

    /** Ground broken open where something went in, from the moment {@code from}. */
    private static void broken(MagicMesh m, float x, float y, float z, float r, float t, float from, int salt, float left) {
        float u = t - from; if (u < 0 || left < 0.04f) return;
        m.sign(CRACK, false, x, y + 0.03f, z, 0, 1, 0, r * ease(u / 3), salt * 1.7f, alpha(DIRT, left));
        float e = u / 11; if (e >= 1) return;
        for (int i = 0, n = m.some(4, 2); i < n; i++) { float a = i * 1.7f + salt, v = r * (0.3f + 0.8f * e) * (0.6f + 0.5f * rnd(i, salt)), h = r * ((1.5f + rnd(i, salt + 3)) * e - 2.1f * e * e); stone(m, x + cos(a) * v, y + Math.max(0.05f, h), z + sin(a) * v, r * (0.08f + 0.06f * rnd(i, salt + 5)) * (1 - e * e), a + u * 0.4f, u * 0.3f + i, DIRT, CLOD); }
    }

    /** A ring of light on the ground or across a direction, drawn as a band so that it shows by day; {@code n} corners (4 = a square). */
    private static void loop(MagicMesh m, float x, float y, float z, int axis, float r, float turn, int n, float half, int argb) {
        if (r < 0.03f || argb >>> 24 < 6) return;
        for (int i = 0; i <= n; i++) { float a = turn + i * TAU / n, c = cos(a) * r, s = sin(a) * r; m.point(x + (axis == 0 ? 0 : c), y + (axis == 0 ? c : axis == 2 ? s : 0), z + (axis == 2 ? 0 : s), half, argb); }
        m.ribbon(RIBBON, false, 0, 0.5f);
    }

    /** A burst of light and sparks. */
    private static void flash(MagicMesh m, float x, float y, float z, float r, float e, int salt) {
        if (e < 0 || e >= 1) return;
        m.light(x, y, z, r * (0.5f + 0.7f * e), EMBER, 1 - e);
        sparks(m, x, y, z, r * 1.2f, e, 10, salt, HOT, RED);
    }

    // ------------------------------------------------------------------ Nail Bolt
    /** One great nail that spins like a drill, three small ones corkscrewing with it in a twisted wake. */
    private static void bolt(MagicMesh m, float t, float dur, float L) {
        float left = 1 - smooth((t - dur + 3) / 3), x = Math.min(L, 2.6f + 1.8f * t), l = Math.min(6.0f * smooth((t + 2) / 4), x - 1.4f);
        if (t < 18) {                                                                             // four nails pinwheel out of the hand and a square forge seal opens round him
            float e = t / 18;
            for (int k = 0; k < 4; k++) { float a = k * TAU / 4 + t * 0.3f, r = 1.0f + 1.3f * ease(e), c = cos(a), s = sin(a); nail(m, 1.9f, c * r, s * r, 0, -c + s * 0.7f, -s - c * 0.7f, 1.6f * (1 - smooth((e - 0.7f) / 0.3f)), a, 0.8f); }
            loop(m, 1.9f, 0, 0, 0, 0.8f + 1.8f * ease(e), t * 0.2f, 4, 0.34f * (1 - e * e), alpha(RED, 1 - e * e));
            loop(m, 1.9f, 0, 0, 0, 0.8f + 1.8f * ease(e), t * 0.2f, 4, 0.13f * (1 - e * e), alpha(HOT, 1 - e * e));
            flash(m, 1.9f, 0, 0, 0.9f, t / 7, 3);
        }
        for (int o = 0; o < 3; o++) {                                                             // the wake: three twisted bands that widen behind the head
            for (int i = 0; i <= 14; i++) { float f = i / 14f, q = Math.max(1.3f, x - 1.8f - 9 * (1 - f)), back = x - q, a = o * TAU / 3 + back * 0.9f - t * 1.1f, r = 0.5f + 0.24f * Math.min(6f, back); m.point(q, cos(a) * r, sin(a) * r, 0.34f * f + 0.03f, alpha(blend(RED, HOT, f * f * f), left * (0.4f + 0.6f * f))); }
            m.ribbon(RIBBON, false, 0, 0.5f);
        }
        for (int k = 0; k < 3; k++) { float a = k * TAU / 3 + t * 0.5f, r = 2.1f, q = Math.max(1.8f, x - 2.2f); nail(m, q, cos(a) * r, sin(a) * r, -1, cos(a) * 0.25f, sin(a) * 0.25f, 3.4f * left, a, 0.7f); }
        float quiver = x >= L ? 0.08f * sin(t * 3) : 0;
        nail(m, x, quiver, 0, -1, quiver * 0.3f, 0, l * left, t * 0.9f, 1);
        m.light(x, 0, 0, 0.45f, HOT, left);
        if (x >= L) flash(m, L - 0.2f, 0, 0, 1.8f, (t - (L - 2.6f) / 1.8f) / 8, 9);
    }

    /** Where it strikes: a nail hammered in from above, and a bomb of nails bursting out of the place. */
    private static void nailBomb(MagicMesh m, float t, float dur, float p) {
        float left = 1 - smooth((t - 0.7f * dur) / (0.3f * dur)), g = ease(t / 7), R = 2.3f * p, down = ease(t / 3);
        for (int i = 0, n = m.some(18, 9); i < n; i++) {
            float dx = way(i, n, 0), dy = 0.25f + 0.75f * Math.abs(way(i, n, 1)) - (i % 4 == 0 ? 0.25f : 0), dz = way(i, n, 2), q = len(dx, dy, dz); dx /= q; dy /= q; dz /= q;
            float d = R * g * (0.75f + 0.35f * rnd(i, 4)) + 0.3f, drop = 1.2f * smooth((t - 9) / 10);
            nail(m, dx * (d + 0.5f * p), dy * (d + 0.5f * p) - drop, dz * (d + 0.5f * p), -dx, -dy, -dz, 1.15f * p * left, i, 0.6f * left);
        }
        float quiver = t > 3 ? 0.12f * sin((t - 3) * 2.6f) * (float) Math.exp(-(t - 3) * 0.3f) : 0;
        nail(m, quiver, -0.9f + 3.5f * (1 - down), 0, -quiver * 0.3f, 1, 0, 3.0f * p * left, 0.4f, left);
        flash(m, 0, 0, 0, 1.4f * p, t / 9, 11);
        if (t < 11) for (int o = 0; o < 2; o++) loop(m, 0, 0, 0, o * 2, 2.4f * p * ease(t / 9), PI / 4 + t * 0.08f, 4, 0.14f * (1 - t / 11), alpha(blend(HOT, RED, t / 9), 1 - t / 11));
        loop(m, 0, -0.9f, 0, 1, R * 1.4f * ease(t / 8), 0.4f, 4, 0.16f * (1 - t / dur), alpha(EMBER, 1 - t / 10));
        broken(m, 0, -0.95f, 0, 1.2f * p, t, 1, 5, left);
    }

    // ------------------------------------------------------------------ Nail Manifestation
    /** A red hot wire snaps out along the line and nails break out of it on every side, a saw of nails nine blocks long. */
    private static void manifest(MagicMesh m, float t, float dur, float L) {
        float left = 1 - smooth((t - dur + 5) / 5), front = 1.2f + (L - 1.2f) * ease(t / 3);
        wire(m, 1.2f, 0, 0, front, 0, 0, 0, 0, 0, 0.42f, left);
        for (int i = 0, n = m.some(24, 12); i < n; i++) {
            float f = (i + 0.5f) / n, x = 1.7f + (L - 1.9f) * f, at = 0.6f + 3.5f * f, g = ease((t - at) / 2.5f); if (g <= 0) continue;
            float a = i * 2.39996f + 0.6f, c = cos(a), s = sin(a), r = (i % 4 == 0 ? 3.1f : 2.4f) * g, drop = 1.4f * smooth((t - dur + 7) / 7) * (0.4f + rnd(i, 2));
            nail(m, x + 0.4f * r, c * r - drop, s * r, -0.3f, -c, -s, 2.9f * g * left, a, (1 - smooth((t - at - 4) / 8)) * left);
            if (i % 4 == 1) flash(m, x + 0.4f * r, c * r, s * r, 0.7f, (t - at - 1) / 6, i);
        }
        for (int k = 0; k < 3; k++) { float e = (t - k * 1.6f) / 9; if (e > 0 && e < 1) loop(m, 1.6f + (L - 1.6f) * k / 3f, 0, 0, 0, 0.6f + 2.4f * ease(e), k, 8, 0.24f * (1 - e), alpha(blend(HOT, RED, e), 1 - e * e)); }
        nail(m, front + 1.4f, 0, 0, -1, 0, 0, 3.2f * left * smooth(t), t * 0.7f, left);
        m.light(front, 0, 0, 0.7f, EMBER, left * (1 - smooth((t - 3) / 6)));
    }

    // ------------------------------------------------------------------ Nail Field
    /** A bed of nails: rusty plates thrown over the ground, their nails points up, that jab higher with every pulse. */
    private static void field(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 8) / 8), in = smooth(t / 8), beat = t < 10 ? 0 : (t - 10) % 16, jab = t < 10 ? 0 : (float) Math.sin(PI * clamp(beat / 6));
        m.sign(SOFT, false, 0, 0.02f, 0, 0, 1, 0, r * 1.35f, 0, alpha(0xFF3A1C0C, 0.6f * in * left));
        for (int i = 0, n = m.some(11, 6); i < n; i++) {
            float q = r * 0.78f * (float) Math.sqrt((i + 0.4f) / n), a = i * 2.39996f, x = cos(a) * q, z = sin(a) * q, g = ease((t - q * 1.1f) / 4) * left, turn = i * 0.9f, c = cos(turn) * 0.62f, s = sin(turn) * 0.62f; if (g <= 0) continue;
            box(m, x, 0.07f, z, c * g, 0, s * g, -s * g, 0, c * g, 0, 0.07f, 0, 0xFF3A1E10, 0xFF9A5A30, 1);
            for (int k = 0; k < 3; k++) {
                float b = turn + k * TAU / 3, bx = cos(b) * 0.34f, bz = sin(b) * 0.34f, h = (1.15f + 0.45f * rnd(i, k)) * g * (1 + 0.45f * jab);
                nail(m, x + bx * 1.7f, 0.05f + h, z + bz * 1.7f, -bx * 0.7f, -1, -bz * 0.7f, h, b, 0);
            }
            if (jab > 0.05f && i % 2 == 0) sparks(m, x, 0.9f, z, 0.8f, beat / 7, 6, i, HOT, EMBER);
        }
        for (int i = 0, n = m.some(10, 6); i < n; i++) {                                          // tall stakes mark its edge
            float a = i * TAU / n + 0.2f, c = cos(a), s = sin(a), g = ease((t - 3 - i * 0.4f) / 4) * left, h = 2.1f * g;
            nail(m, c * (r + 0.5f * g), h, s * (r + 0.5f * g), -c * 0.22f, -1, -s * 0.22f, h, a, 0);
        }
        loop(m, 0, 0.09f, 0, 1, r * in, 0, 36, 0.09f, alpha(blend(RED, HOT, jab), left));
    }

    // ------------------------------------------------------------------ Nail Domain
    /** A colossal nail comes down in the middle and the ground answers with two crowns of giant nails that burst outward and throw all back. */
    private static void domain(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 9) / 9), sink = 1.8f * (1 - left), down = ease(t / 4), k = r / 7;
        float quiver = t > 4 ? 0.3f * k * sin((t - 4) * 2.4f) * (float) Math.exp(-(t - 4) * 0.25f) : 0;
        nail(m, quiver, -0.4f + 8 * k * (1 - down) - sink, 0, -quiver * 0.1f, 1, 0, 6.6f * k * smooth(t / 2 + 0.3f), 0.4f, left);
        flash(m, 0, 0.6f, 0, 3.2f * k, (t - 4) / 10, 2);
        for (int o = 0; o < 2; o++) {
            float g = ease((t - 4 - o * 2.5f) / 4); if (g <= 0) continue;
            for (int i = 0, n = o == 0 ? m.some(9, 6) : m.some(14, 8); i < n; i++) {
                float a = i * TAU / n + o * 0.25f, c = cos(a), s = sin(a), far = (o == 0 ? 1.7f : 4.4f) * k, l = (o == 0 ? 4.6f : 3.3f) * k * g, lean = o == 0 ? 0.62f : 0.95f, up = o == 0 ? 0.8f : 0.6f;
                nail(m, c * (far + l * lean), l * up + 0.1f - sink, s * (far + l * lean), -c * lean, -up, -s * lean, l * 1.08f, a, 0.5f * (1 - smooth((t - 12) / 10)));
                if (i % 2 == o) broken(m, c * far, 0, s * far, 1.1f * k, t, 4 + o * 2.5f, i, left);
            }
        }
        for (int o = 0; o < 2; o++) { float e = (t - 3 - o * 4) / 12; if (e > 0 && e < 1) { m.wave(0, 0.15f + 0.3f * o, 0, 0, 1, 0, r * 1.1f, e, alpha(EMBER, 0.9f)); loop(m, 0, 0.25f, 0, 1, r * ease(e), o, 28, 0.3f * (1 - e), alpha(o == 0 ? HOT : DUST, 1 - e)); } }
        if (t > 4) sparks(m, 0, 0.5f, 0, r * 0.9f, (t - 4) / 16, 26, 7, HOT, RED);
    }

    // ------------------------------------------------------------------ Nail Guard
    /** A coil of nails winds round the body from the feet up, every point outward. */
    private static void guard(MagicMesh m, float t, float dur) {
        float left = 1 - smooth((t - dur + 10) / 10), fly = 1.6f * (1 - left);
        int n = m.some(22, 11);
        for (int i = 0; i < n; i++) {
            float f = (i + 0.5f) / n, at = 0.5f + 9 * f, g = ease((t - at) / 4); if (g <= 0) continue;
            float a = f * TAU * 2.6f + t * 0.07f, c = cos(a), s = sin(a), r = 0.48f + 2.2f * (1 - g) + fly, y = 0.12f + 1.18f * f;
            nail(m, c * (r + 0.72f), y + 0.16f, s * (r + 0.72f), -c, -0.22f, -s, 0.8f, a, i % 3 == 0 ? (0.4f + 0.5f * sin(t * 0.2f + i)) * left : 0);
        }
        for (int i = 0; i <= 40; i++) { float f = i / 40f, a = f * TAU * 2.6f + t * 0.07f; m.point(cos(a) * 0.55f, 0.12f + 1.18f * f, sin(a) * 0.55f, 0.055f, alpha(blend(RED, HOT, frac(f * 3 - t * 0.06f)), left * clamp(t / 9 - f))); }
        m.ribbon(RIBBON, false, 0, 0.5f);
        if (t < 26) { float g = ease(t / 5), fade = 1 - smooth((t - 18) / 8); for (int i = 0, q = m.some(12, 7); i < q; i++) { float a = i * TAU / q, c = cos(a), s = sin(a); nail(m, c * (0.9f + 1.2f * g), 0.55f * g, s * (0.9f + 1.2f * g), -c, -0.45f, -s, 1.1f * g * fade, a, fade); } loop(m, 0, 0.06f, 0, 1, 1.9f * g, 0, 24, 0.08f * fade, alpha(EMBER, fade)); }
    }

    // ------------------------------------------------------------------ Nail Barrage
    /** Three great nails leap out from over and beside the shoulders, heads cocked high and outward so all three show, each dragging a broad hot trail; they stand quivering where they end. */
    private static void barrage(MagicMesh m, float t, float dur, float L) {
        float left = 1 - smooth((t - dur + 4) / 4), x = Math.min(L, 3.2f + 1.6f * t), wide = 1 - smooth(t / 8);
        for (int k = -1; k < 2; k++) {
            float z = k * (1.7f + 0.05f * x + 1.0f * wide), y = k == 0 ? 1.0f : -0.2f, quiver = x >= L ? 0.1f * sin(t * 3.2f + k) : 0;
            float dx = -1, dy = quiver * 0.2f + (k == 0 ? 0.42f : 0.12f), dz = k * 0.4f, q0 = len(dx, dy, dz);
            float l = Math.min(5.8f * smooth((t + 2) / 4), x - 1.2f) * left;
            nail(m, x, y + quiver, z, dx, dy, dz, l, k + 0.3f, 1);
            for (int o = 0; o < 2; o++) {
                for (int i = 0; i <= 8; i++) { float f = i / 8f, q = Math.max(1.6f, x - 2.4f - 9 * (1 - f)), back = x - q; m.point(q, y + dy / q0 * Math.min(back, l * 0.9f), k * (1.7f + 0.05f * q + 1.0f * wide) + dz / q0 * Math.min(back, l * 0.9f) * 0.5f, (o == 0 ? 0.62f : 0.22f) * f, alpha(o == 0 ? RED : HOT, left * f)); }
                m.ribbon(RIBBON, false, 0, 0.5f);
            }
            loop(m, x + 0.4f, y, z, 0, 1.15f, t * 0.35f + k, 4, 0.13f, alpha(blend(RED, HOT, 0.3f), left * (x >= L ? 1 - clamp((t - (L - 3.2f) / 1.6f) / 6) : 1)));
            if (x >= L) { float e = (t - (L - 3.2f) / 1.6f) / 8; flash(m, L - 0.2f, y, z, 1.7f, e, 4 + k); if (e > 0 && e < 1) loop(m, L - 0.1f, y, z, 0, 1.8f * ease(e), k, 4, 0.2f * (1 - e), alpha(HOT, 1 - e)); }
        }
        if (t < 19) {                                                                             // the forge arc they are flung from
            float e = t / 19;
            for (int o = 0; o < 2; o++) { for (int i = 0; i <= 16; i++) { float f = i / 16f, a = -1.9f + 3.8f * f, r = (2.1f - 0.4f * o) * (0.6f + 0.6f * ease(e)); m.point(2.2f, -0.5f + cos(a) * r, sin(a) * r * 1.3f, (o == 0 ? 0.36f : 0.14f) * sin(PI * f) * (1 - e * e), alpha(o == 0 ? EMBER : HOT, 1 - e * e * e)); } m.ribbon(RIBBON, false, 0, 0.5f); }
            sparks(m, 2.2f, 0, 0, 2.0f, e, 16, 21, HOT, RED);
        }
    }

    // ------------------------------------------------------------------ Nail Driver
    /** The spectral forge hammer comes down with the server's, drives iron clamps in over its own head and holds the foe under them. */
    private static void driver(MagicMesh m, float t, float dur, float r) {
        float fall = smooth((t - 3) / 11), drop = (1 - fall * fall) * 1.76f, gone = smooth((t - dur + 9) / 9), size = 0.1f * smooth(t / 3 + 0.2f) * (1 - smooth((t - 44) / 8)), since = t - 14, jolt = since > 0 ? 0.14f * (float) (Math.abs(Math.sin(since * 1.6f)) * Math.exp(-since * 0.35f)) : 0;
        put(m, HAMMER, 0, drop + jolt, 0, 0, 1, 0, 1, 0, 0, size);
        float hot = since < 0 ? 0.5f : 0.45f + 0.55f * (1 - smooth(since / 14));
        m.halo(0, drop + 0.65f, 0, 1.3f, 2.3f, alpha(EMBER, hot * (1 - smooth((t - 44) / 8)) * 0.8f));
        if (since < 3) for (int k = -1; k < 2; k += 2) for (int o = 0; o < 2; o++) {                // what it drags behind it on the way down
            float on = fall * (1 - clamp(since / 3));
            for (int i = 0; i <= 6; i++) { float f = i / 6f; m.point(o == 0 ? 0 : 0.5f * k, drop + 0.9f + 4.2f * f, k * (o == 0 ? 1.4f : 0.9f), 0.4f * (1 - f), alpha(blend(HOT, RED, f), on * (1 - f))); }
            m.ribbon(RIBBON, false, 0, 0.5f);
        }
        if (since < 0) { loop(m, 0, 0.05f, 0, 1, r * (1.4f - 0.4f * t / 14), t * 0.12f, 4, 0.08f, alpha(EMBER, 0.9f)); loop(m, 0, 0.05f, 0, 1, r, -t * 0.12f, 28, 0.04f, alpha(RED, 0.8f)); return; }
        float left = 1 - gone;
        for (int k = 0; k < 2; k++) {                                                              // two clamps slam in crosswise
            float g = ease((since - 20 - k * 2) / 3), a = PI / 4 + k * PI / 2; if (g <= 0) continue;
            put(m, STAPLE, 0, -0.15f + 2.5f * (1 - g), 0, 0, 1, 0, cos(a), 0, sin(a), (k == 0 ? 0.15f : 0.135f) * left);
            flash(m, cos(a + PI / 2) * 1.45f, 0.2f, sin(a + PI / 2) * 1.45f, 1.1f, (since - 22 - k * 2) / 6, k);
        }
        float e = since / 10;
        if (e < 1) { m.wave(0, 0.1f, 0, 0, 1, 0, r * 1.25f, e, alpha(EMBER, 0.9f)); loop(m, 0, 0.15f, 0, 1, r * ease(e), 0, 28, 0.26f * (1 - e), alpha(HOT, 1 - e)); sparks(m, 0, 0.3f, 0, r * 1.3f, e, 24, 5, HOT, RED); m.light(0, 0.4f, 0, 2.2f, HOT, 1 - e); }
        broken(m, 0, 0, 0, r * 1.05f, t, 14, 3, left);
        loop(m, 0, 0.07f, 0, 1, r, 0, 28, 0.09f, alpha(RED, left));
        for (int i = 0, n = m.some(8, 5); i < n; i++) { float a = i * TAU / n + 0.4f, g = ease(since / 5) * left, c = cos(a), s = sin(a), l = (i % 2 == 0 ? 2.7f : 1.9f) * g; nail(m, c * r * 1.05f, 0.02f, s * r * 1.05f, c * 0.45f, 1, s * 0.45f, l, a, (1 - smooth(since / 16)) * g); }   // nails jolted up out of the ground, heads high
    }

    // ------------------------------------------------------------------ Nail Mail
    /** Studded plates fly in and clang shut round the body with a wheel of nails at the back; later the wheel lies down and turns round the feet. */
    private static void mail(MagicMesh m, float t, float dur) {
        float left = 1 - smooth((t - dur + 12) / 12), drop = 1.0f * (1 - left);
        for (int row = 0; row < 2; row++) for (int i = 0; i < 5; i++) {
            float at = row * 3 + i * 0.6f, g = ease((t - at) / 7), a = (i + 0.5f * row) * TAU / 5 + t * (row == 0 ? 0.022f : -0.022f), c = cos(a), s = sin(a), far = (row == 0 ? 0.62f : 0.55f) + 2.4f * (1 - g), y = (row == 0 ? 0.62f : 1.14f) - drop * (0.6f + rnd(i, row)); if (g <= 0) continue;
            put(m, PLATE, c * far, y, s * far, 0, 1, 0, c, 0, s, 0.034f * left);
            if (g < 0.95f) m.streak(STREAK, true, c * (far + 0.9f), y, s * (far + 0.9f), -c * 0.8f, 0, -s * 0.8f, 0.09f, alpha(EMBER, 0), alpha(HOT, 1 - g));
        }
        float clang = (t - 14) / 10;
        if (clang > 0 && clang < 1) { loop(m, 0, 0.9f, 0, 1, 0.7f + 1.5f * ease(clang), 0, 20, 0.1f * (1 - clang), alpha(HOT, 1 - clang)); sparks(m, 0, 0.9f, 0, 1.8f, clang, 20, 4, HOT, RED); }
        float grown = ease((t - 5) / 9), lie = smooth((t - 50) / 14), turn = t * 0.11f;                  // the wheel: upright behind him, then flat on the ground
        float cx = -0.6f * (1 - lie), cy = mix(1.25f, 0.16f, lie), rim = mix(0.95f, 1.15f, lie) * grown;
        for (int i = 0, n = m.some(10, 7); i < n; i++) {
            float a = i * TAU / n + turn, c = cos(a), s = sin(a), uy = c * (1 - lie), ux = c * lie, uz = s, q = len(ux, uy, uz); ux /= q; uy /= q; uz /= q;
            nail(m, cx + ux * (rim + 0.45f * grown), cy + uy * (rim + 0.45f * grown), uz * (rim + 0.45f * grown), -ux, -uy, -uz, 1.0f * grown * left, a, i % 2 == 0 ? 0.5f * left * (1 - 0.5f * lie) : 0);
        }
        for (int o = 0; o < 2; o++) {
            for (int i = 0; i <= 24; i++) { float a = i * TAU / 24, c = cos(a), s = sin(a), q = o == 0 ? rim * 0.98f : rim * 0.58f; m.point(cx + c * q * lie, cy + c * q * (1 - lie), s * q, o == 0 ? 0.07f : 0.05f, alpha(o == 0 ? RED : EDGE, left * grown)); }
            m.ribbon(RIBBON, false, 0, 0.5f);
        }
    }

    // ------------------------------------------------------------------ Pinning Nails
    /** Three tall nails slam into the ground round the foe one after another, leaning out, and hot wire is wound between them about its legs. */
    private static void pin(MagicMesh m, float t, float dur) {
        float left = 1 - smooth((t - dur + 8) / 8), sink = 1 - left;
        for (int k = 0; k < 3; k++) {
            float a = TAU * k / 3 + 0.5f, c = cos(a), s = sin(a), at = 1 + 3 * k, g = ease((t - at) / 3), back = 4.5f * (1 - g) - 1.6f * sink, ux = c * 0.5f, uz = s * 0.5f, q = len(ux, 1, uz); if (t < at - 0.5f) continue;
            float quiver = t > at + 3 ? 0.09f * sin((t - at) * 2.7f) * (float) Math.exp(-(t - at - 3) * 0.3f) : 0;
            nail(m, c * 0.72f + ux / q * back, -0.15f + back / q, s * 0.72f + uz / q * back, ux - s * quiver, 1, uz + c * quiver, 3.7f, a, (1 - 0.6f * smooth((t - at - 5) / 12)) * left);
            flash(m, c * 0.72f, 0.15f, s * 0.72f, 0.9f, (t - at - 2.5f) / 7, k);
            broken(m, c * 0.72f, 0, s * 0.72f, 0.85f, t, at + 2.5f, k * 3, left);
        }
        for (int w = 0; w < 3; w++) {
            float h = 0.4f + 0.55f * w, out = 0.72f + 0.42f * (h + 0.15f);
            for (int k = 0; k < 3; k++) {
                float a = TAU * k / 3 + 0.5f, b = a + TAU / 3, on = clamp((t - 10 - w * 3 - k * 1.5f) / 3), bx = cos(b) * out, bz = sin(b) * out, mx = cos(a + TAU / 6), mz = sin(a + TAU / 6);
                if (on > 0) wire(m, cos(a) * out, h, sin(a) * out, mix(cos(a) * out, bx, on), h + 0.12f * (w - 1), mix(sin(a) * out, bz, on), -mx * 0.22f * on, 0, -mz * 0.22f * on, 0.075f, left);
            }
        }
        float e = (t - 9) / 10;
        loop(m, 0, 0.06f, 0, 1, 1.75f * ease(t / 6), 0.5f, 3, 0.09f, alpha(RED, left));
        if (e > 0 && e < 1) loop(m, 0, 0.1f, 0, 1, 2.4f * ease(e), 0.5f, 3, 0.2f * (1 - e), alpha(HOT, 1 - e));
    }

    // ------------------------------------------------------------------ Nail Storm
    /** A wheel of nails hangs in a forge cloud over the field and nails pour out of it, each standing where it lands until the next. */
    private static void storm(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 9) / 8), in = smooth(t / 8), top = 7.2f;
        m.sign(SOFT, false, 0, 0.03f, 0, 0, 1, 0, r * 1.3f, 0, alpha(0xFF241A14, 0.5f * in * left));
        for (int i = 0, n = m.some(12, 6); i < n; i++) { float a = i * TAU / n - t * 0.03f, q = r * (0.3f + 0.45f * (i % 2)); FlowSoft.puff(m, cos(a) * q, top + 0.6f + 0.3f * (i % 2), sin(a) * q, 1.7f, 0xFF231C20, 0xFF6E5A54, 0.85f * in * left, i, t); }
        for (int i = 0, n = m.some(10, 6); i < n; i++) { float a = i * TAU / n + t * 0.05f, c = cos(a), s = sin(a), q = r * 0.62f * in; nail(m, c * q, top - 1.8f, s * q, c * 0.2f, 1, s * 0.2f, 2.0f * left * in, a, left); }
        loop(m, 0, top - 0.1f, 0, 1, r * 0.62f * in, 0, 28, 0.1f, alpha(EMBER, left));
        for (int i = 0, n = r < 2 ? 0 : m.some(22, 9); i < n; i++) {
            float life = 22 + 8 * rnd(i, 1), at = t - 2 - 0.9f * i; if (at < 0) continue; int turn = (int) (at / life) * 23 + i; float f = at % life, a = turn * 2.39996f, q = r * 0.92f * (float) Math.sqrt(rnd(turn, 2)), x = cos(a) * q, z = sin(a) * q, lx = 0.35f * (rnd(turn, 3) - 0.5f), lz = 0.35f * (rnd(turn, 4) - 0.5f), big = 2.1f + 0.9f * rnd(turn, 5), fall = clamp(f / 5), gone = 1 - smooth((f - life + 5) / 5);
            float y = (top - 2) * (1 - fall * fall) - 0.25f;
            nail(m, x - lx * y, y, z - lz * y, lx, 1, lz, big * (0.3f + 0.7f * gone) * left, a, 0.8f * (1 - smooth((f - 5) / 10)) * left);
            if (fall < 1) m.streak(STREAK, true, x - lx * (y + big + 2.5f), y + big + 2.5f, z - lz * (y + big + 2.5f), lx * 2.5f, -2.5f, lz * 2.5f, 0.16f, alpha(RED, 0), alpha(HOT, left));
            else { float e = (f - 5) / 8; broken(m, x, 0, z, 0.8f, f, 5, turn, gone * left); if (e < 1) { sparks(m, x, 0.15f, z, 1.1f, e, 8, turn, HOT, RED); loop(m, x, 0.07f, z, 1, 1.4f * ease(e), 0, 10, 0.09f * (1 - e), alpha(DUST, (1 - e) * left)); } }
        }
        loop(m, 0, 0.08f, 0, 1, r * in, 0, 40, 0.07f, alpha(RED, left));
    }

    // ------------------------------------------------------------------ Elongated Nails
    /** Five fingernails shoot out long and rake across in front, leaving five parallel cuts. */
    private static void claws(MagicMesh m, float t, float dur) {
        float left = 1 - smooth((t - dur + 5) / 5), s = ease((t - 1) / 8), grow = ease((t + 1) / 3), a = mix(1.3f, -1.1f, s);
        for (int k = 0; k < 5; k++) {
            float off = (k - 2), b = a + 0.14f * (2 - Math.abs(off)) - 0.05f * off, c = cos(b), d = sin(b), base = 1.5f, l = (2.3f - 0.14f * Math.abs(off)) * grow * left;
            float y = -0.3f + off * 0.56f + 0.3f * d;                                                // the hand comes down aslant from high right to low left
            put(m, CLAW, c * base, y, d * base, c, 0.14f, d, -d * 0.4f, 0.9f, c * 0.4f, l / 42);
            for (int o = 0; o < 2; o++) {
                for (int i = 0; i <= 12; i++) { float f = i / 12f, g = mix(Math.min(1.3f, a + 1.9f), a, f), R = base + l * 0.95f; m.point(cos(g) * R, -0.3f + off * 0.56f + 0.3f * sin(g), sin(g) * R, (o == 0 ? 0.24f : 0.09f) * f, alpha(o == 0 ? PLUM : WHITE, clamp(f * 1.6f) * left)); }
                m.ribbon(RIBBON, false, 0, 0.5f);
            }
        }
        float e = (t - 4) / 8;
        if (e > 0 && e < 1) { sparks(m, 3.0f, -0.2f, 0, 2.0f, e, 18, 8, WHITE, PLUM); m.light(3.0f, -0.2f, 0, 1.4f, ROSE, (1 - e) * 0.8f); }
    }

    // ------------------------------------------------------------------ Nail Hook
    /** A great bent nail is slung out from beside the right shoulder on a heavy twisted wire, swings in to the mark, bites, and the wire winds in behind the caster's pull. */
    private static void hook(MagicMesh m, float t, float dur, float L) {
        float left = 1 - smooth((t - dur + 4) / 4), go = ease(t / 6), tip = 4.4f + Math.max(0, L - 4.4f) * go, near = mix(1.2f, Math.max(1.2f, L - 4.5f), smooth((t - 9) / 13)), tail = Math.max(near, tip - 3.6f), off = hookSide(tip, L);
        put(m, HOOK, tip - 3.9f, 0.1f, off, 1, 0, (off - hookSide(tip - 3, L)) / 3, 0, 1, 0, 0.14f * left * smooth(t / 2 + 0.3f));
        m.halo(tip - 3.4f, 0.1f, off, 0.6f, 1.2f, alpha(EMBER, 0.7f * left));
        for (int o = 0; o < 2; o++) {                                                              // the wire: two heavy strands wound round each other, drawing tight
            for (int i = 0; i <= 30; i++) { float f = i / 30f, x = mix(near, tail, f), a = o * PI + x * 1.7f - t * 0.6f, q = mix(0.55f, 0.3f, smooth((t - 6) / 10)); m.point(x, cos(a) * q - 0.4f * (1 - f), hookSide(x, L) + sin(a) * q, 0.2f, alpha(o == 0 ? RED : EDGE, left)); }
            m.ribbon(RIBBON, false, 0, 0.5f);
        }
        if (t < 12) {                                                                              // the spare coil whipping round off the shoulder
            float e = t / 12;
            for (int i = 0; i <= 40; i++) { float f = i / 40f, a = f * TAU * 2 + t * 0.8f, q = (1.6f - 0.6f * f) * (0.5f + 0.5f * ease(t / 3)) * (1 - 0.4f * e); m.point(2.2f + f * 0.9f, cos(a) * q - 0.2f, hookSide(2.2f, L) + sin(a) * q, 0.24f * (1 - e * e), alpha(blend(RED, HOT, frac(f * 4 - t * 0.2f)), 1 - e * e)); }
            m.ribbon(RIBBON, false, 0, 0.5f);
            flash(m, 2.2f, -0.2f, hookSide(2.2f, L), 1.0f, t / 7, 2);
        }
        float e = (t - 5) / 12;
        if (e > 0) {
            m.sign(CRACK, false, L - 0.05f, 0, 0, -1, 0, 0, 2.6f * ease(e * 3), 1.2f, alpha(DIRT, left));
            for (int i = 0, n = m.some(7, 5); i < n; i++) { float a = i * TAU / n + 0.4f, c = cos(a), d = sin(a), g = ease(e * 3) * left; nail(m, L - 0.15f, c * 0.6f, d * 0.6f, -0.45f, c, d, 2.4f * g, a, (1 - clamp(e)) * g); }
            if (e < 1) { flash(m, L - 0.2f, 0, 0, 2.6f, e, 6); loop(m, L - 0.15f, 0, 0, 0, 3.0f * ease(e), 0.8f, 6, 0.3f * (1 - e), alpha(HOT, 1 - e)); }
        }
    }
    /** How far to the right of the line the hook and its wire are at x: wide at the hand, on the line at the mark. */
    private static float hookSide(float x, float L) { float f = clamp(x / L); return 2.4f * (1 - f * f); }

    // ------------------------------------------------------------------ Nail Lance
    /** The five nails of a hand come round, twist into one lance and drive the whole line. */
    private static void lance(MagicMesh m, float t, float dur, float L) {
        float left = 1 - smooth((t - dur + 5) / 5), close = ease(t / 4), go = ease((t - 2.5f) / 5), tip = 4.6f + Math.max(0, L - 4.6f) * go, root = Math.max(1.3f, tip - 8.2f);
        if (t < 6) for (int k = 0; k < 5; k++) { float a = k * TAU / 5 + 0.3f + t * 0.25f, c = cos(a), d = sin(a), q = 2.2f * (1 - close) + 0.3f; put(m, CLAW, 1.5f, c * q, d * q, 1, -c * 0.5f * close, -d * 0.5f * close, 0, c, d, 2.8f / 42 * smooth(t / 2 + 0.4f) * (1 - smooth((t - 4) / 2))); }
        else put(m, CLAW, -9, 0, 0, 1, 0, 0, 0, 1, 0, 0);
        put(m, TWIST, root, 0, 0, 1, 0, 0, 0, cos(t * 0.8f), sin(t * 0.8f), (tip - root) / 76 * left * smooth((t - 1) / 3));
        for (int k = 0; k < 5; k++) {                                                              // the nails stretched out from the fingers to the lance
            for (int i = 0; i <= 12; i++) { float f = i / 12f, x = mix(1.2f, root + 0.8f, f), a = k * TAU / 5 + x * 0.75f - t * 0.55f, q = mix(2.6f, 0.9f, f) * (1 - 0.2f * go); m.point(x, cos(a) * q, sin(a) * q, 0.26f * (0.4f + f), alpha(blend(PLUM, IVORY, f), left * smooth(t / 3) * (1 - smooth((t - 8) / 6)))); }
            m.ribbon(RIBBON, false, 0, 0.5f);
        }
        for (int k = 0; k < 4; k++) { float e = (t - 3 - k * 2.2f) / 7; if (e > 0 && e < 1) loop(m, 2.5f + (L - 3) * k / 4f, 0, 0, 0, 1.0f + 2.2f * ease(e), k, 5, 0.3f * (1 - e), alpha(blend(ROSE, PLUM, e), 1 - e * e)); }
        float e = (t - 6) / 9;
        if (e > 0 && e < 1) { for (int i = 0, n = m.some(10, 6); i < n; i++) { float a = i * TAU / n, c = cos(a), d = sin(a), q = 0.3f + 1.4f * ease(e); thorn(m, tip - 0.5f, c * q, d * q, 0.5f * (1 - e), c * 1.0f * (1 - e * e), d * 1.0f * (1 - e * e), 0.13f * (1 - e), PLUM, IVORY); } sparks(m, tip - 0.2f, 0, 0, 1.8f, e, 16, 12, WHITE, ROSE); m.light(tip, 0, 0, 1.3f, ROSE, 1 - e); }
    }

    // ------------------------------------------------------------------ Hardened Nails
    /** Ten long nails rise round the caster, a shine sweeps up them and leaves steel, then they draw in to two sets of five steel claws that circle at the hips. */
    private static void hardening(MagicMesh m, float t, float dur) {
        float left = 1 - smooth((t - dur + 12) / 12), up = ease(t / 6), sweep = 2.4f * smooth((t - 9) / 11), in = smooth((t - 24) / 14);
        for (int k = 0; k < 10; k++) {
            float hand = (k < 5 ? 0 : PI) + t * 0.045f, off = k % 5 - 2, ring = k * TAU / 10 + 0.3f, hc = cos(hand), hs = sin(hand), fan = off * 0.36f, l = mix(1.75f, 1.15f - 0.13f * Math.abs(off), in) * up * left;
            float c = mix(cos(ring), hc, in), d = mix(sin(ring), hs, in), q = mix(1.7f, 0.78f, in), y = mix(-0.1f, 0.5f, in), px = c * q - hs * off * 0.09f * in, pz = d * q + hc * off * 0.09f * in;
            float dx = (-hs * sin(fan) + hc * 0.25f) * in, dy = mix(1, cos(fan), in), dz = (hc * sin(fan) + hs * 0.25f) * in;
            if (sweep < 2.39f) put(m, CLAW, px, y, pz, dx, dy, dz, c, 0, d, l / 42, sweep - 0.02f - y, 99);
            if (sweep > 0.02f) put(m, STEEL, px, y, pz, dx, dy, dz, c, 0, d, l / 42, -99, sweep >= 2.39f ? 99 : sweep - y);
            if (in > 0.6f && k % 5 == 2) box(m, hc * 0.74f, y - 0.06f, hs * 0.74f, -hs * 0.24f * in, 0, hc * 0.24f * in, 0, 0.13f * in * left, 0, hc * 0.07f, 0, hs * 0.07f, 0xFF1E2636, 0xFF9EACC4, 1);
            float glint = frac(t * 0.028f + k * 0.37f);
            if (in > 0.5f && glint < 0.2f) m.sprite(SPARK, true, px + dx * l * 0.7f, y + dy * l * 0.7f, pz + dz * l * 0.7f, 0.28f * sin(PI * glint / 0.2f), t * 0.2f, alpha(WHITE, left));
        }
        if (t < 8) for (int k = 0; k < 5; k++) broken(m, cos(k * TAU / 5) * 1.7f, 0, sin(k * TAU / 5) * 1.7f, 0.5f, t, 0.5f, k, 1);
        if (t > 9 && t < 22) { float e = (t - 9) / 13; loop(m, 0, sweep, 0, 1, 1.8f, 0, 28, 0.08f, alpha(STEEL_, 1 - e * e)); loop(m, 0, sweep, 0, 1, 1.8f, 0, 28, 0.03f, alpha(WHITE, 1 - e * e)); for (int k = 0; k < 5; k++) { float a = k * TAU / 5 + t * 0.2f; m.sprite(SPARK, true, cos(a) * 1.8f, sweep, sin(a) * 1.8f, 0.35f, t * 0.3f, alpha(WHITE, 1 - e)); } }
        float ring = (t - 20) / 10;
        if (ring > 0 && ring < 1) { loop(m, 0, 0.1f, 0, 1, 0.5f + 2 * ease(ring), 0, 28, 0.14f * (1 - ring), alpha(STEEL_, 1 - ring)); sparks(m, 0, 1.0f, 0, 2.0f, ring, 18, 3, WHITE, STEEL_); }
    }

    // ------------------------------------------------------------------ Nail Thicket
    /** A thicket of curved nails breaks up out of the ground, pink to white, and a fresh wave of them jabs with every pulse. */
    private static void thicket(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 9) / 9), in = smooth(t / 8), beat = t < 8 ? 0 : (t - 8) % 10, jab = t < 8 ? 0 : (float) Math.sin(PI * clamp(beat / 6)); int wave = t < 8 ? 0 : (int) ((t - 8) / 10) % 3;
        m.sign(SOFT, false, 0, 0.02f, 0, 0, 1, 0, r * 1.25f, 0, alpha(0xFF2A1612, 0.55f * in * left));
        for (int i = 0, n = m.some(24, 12); i < n; i++) {
            float q = r * 0.93f * (float) Math.sqrt((i + 0.5f) / n), a = i * 2.39996f, x = cos(a) * q, z = sin(a) * q, g = ease((t - q * 0.9f - 2 * rnd(i, 3)) / 4) * left; if (g <= 0) continue;
            float h = (1.0f + 1.1f * rnd(i, 1) + 0.5f * q / r) * g * (i % 3 == wave ? 1 + 0.4f * jab : 1), lx = 0.7f * (rnd(i, 5) - 0.5f), lz = 0.7f * (rnd(i, 6) - 0.5f), face = a + 2.5f * (rnd(i, 7) - 0.5f);
            put(m, SPROUT, x, -0.12f, z, lx, 1, lz, cos(face), 0, sin(face), h / 34);
            if (i % 4 == 0) broken(m, x, 0, z, 0.55f, t, q * 0.9f, i, left);
        }
        for (int k = 0; k < 5; k++) {
            float a = k * TAU / 5 + 0.6f, c = cos(a), s = sin(a), g = ease((t - 3 - k) / 5) * left; if (g <= 0) continue;
            put(m, CLAW, c * r * 0.72f, -0.2f, s * r * 0.72f, c * 0.3f, 1, s * 0.3f, c, 0, s, (2.9f + (k % 3 == wave ? 0.5f * jab : 0)) * g / 42);
        }
        if (t > 8 && beat < 7) { loop(m, 0, 0.1f, 0, 1, r * ease(beat / 6), 0, 30, 0.12f * (1 - beat / 7), alpha(ROSE, (1 - beat / 7) * left)); for (int i = wave; i < 15; i += 3) { float q = r * 0.93f * (float) Math.sqrt((i + 0.5f) / 24), a = i * 2.39996f; m.sprite(SPARK, true, cos(a) * q, 1.4f + 0.8f * rnd(i, 1), sin(a) * q, 0.28f * jab, t * 0.3f + i, alpha(WHITE, left)); } }
    }
}
