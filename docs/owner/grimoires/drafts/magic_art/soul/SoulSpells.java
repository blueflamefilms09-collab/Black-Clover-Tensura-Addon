package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/**
 * Soul Magic, one drawing for each spell: see-through blocky souls with hollow eyes, soul fire, soul chains, spirit hands, the reaper's scythe, ward shields and grimoire towers.
 * The pale fire and the colours are SoulFlow's; gold marks what is holy, pale blue what is cold.
 */
final class SoulSpells extends MagicArt {
    private static final String[] PAGES = {"attribute_bolt", "attribute_cut", "attribute_field", "attribute_domain", "attribute_guard", "soul_wisps", "soul_bind", "soul_harvest", "soul_ascension",
            "soul_chill", "soul_spirit_drain", "soul_ward", "soul_mend", "imprint_of_ideals", "grimoire_tower_link"};
    private static final int BOLT_ = 0, CUT = 1, VORTEX = 2, RELEASE = 3, MANTLE = 4, WISPS = 5, BIND = 6, HARVEST = 7, ASCEND = 8, CHILL = 9, DRAIN = 10, WARD = 11, MEND = 12, IMPRINT = 13, TOWER = 14;
    private static final int DEEP = 0xFF0E5868, TEAL = 0xFF2FBBB2, MINT = 0xFF84E8D2, PALE = 0xFFDCFFF4, WHITE = 0xFFFFFFFF, HOLLOW = 0xFF03141C, NIGHT = 0xFF0A2436,
            GOLD = 0xFFF2CC62, GILT = 0xFF9A7020, CREAM = 0xFFFFF3C8, ICE = 0xFFA8DCFF, FROST = 0xFF3A74C0, MURK = 0xFF2A1238, MURKLIT = 0xFF6A3A80, ROSE = 0xFFFF9AB8, RED = 0xFFB8305C;
    private static final int KIT = NAMES.length - 1;
    private static final PaintFigure HAND = new PaintFigure("soul_hand", KIT), SCYTHE = new PaintFigure("soul_scythe", KIT), SHIELD = new PaintFigure("soul_shield", KIT), SPIRE = new PaintFigure("soul_tower", KIT), TOME = new PaintFigure("soul_book", KIT), HOLY = new PaintFigure("soul_holy", KIT);
    private static final float[] V = new float[10];

    @Override String[] pages() { return PAGES; }

    // ------------------------------------------------------------------ parts
    /** A flat four-cornered patch in the plane of two half sides. */
    private static void patch(MagicMesh m, float x, float y, float z, float ax, float ay, float az, float bx, float by, float bz, int c) {
        m.node(x - ax - bx, y - ay - by, z - az - bz, 0.5f, 0.5f, c); m.node(x + ax - bx, y + ay - by, z + az - bz, 0.5f, 0.5f, c);
        m.node(x - ax + bx, y - ay + by, z - az + bz, 0.5f, 0.5f, c); m.node(x + ax + bx, y + ay + by, z + az + bz, 0.5f, 0.5f, c);
        m.net(SOFT, false, 2);
    }

    /** A hollow hole on the plane that looks along dx, dz: an oval, its outer side dropped by {@code droop}. 3 faces. */
    private static void hole(MagicMesh m, float x, float y, float z, float sx, float sz, float hx, float hy, float droop, int c) {
        for (int row = 0; row < 4; row++) for (int k = -1; k < 2; k += 2) {
            float w = hx * (row == 0 || row == 3 ? 0.5f : 1), v = hy * (row == 0 ? 1 : row == 1 ? 0.55f : row == 2 ? -0.55f : -1);
            m.node(x + sx * k * w, y + v - (k > 0 ? droop : -droop) * 0.5f, z + sz * k * w, 0.5f, 0.5f, c);
        }
        m.net(SOFT, false, 2);
    }

    /** The hollow face on a head with the half size h at x, y, z that looks along dx, dz: two mournful eyes and a mouth that wails. */
    private static void face(MagicMesh m, float x, float y, float z, float dx, float dz, float h, float gape, float a) {
        float fx = x + dx * h * 1.04f, fz = z + dz * h * 1.04f, sx = dz, sz = -dx;
        if ((m.eye(0) - fx) * dx + (m.eye(2) - fz) * dz <= 0) return;
        for (int k = -1; k < 2; k += 2) hole(m, fx + sx * k * h * 0.42f, y + h * 0.14f, fz + sz * k * h * 0.42f, sx, sz, h * 0.21f, h * 0.30f, k * h * 0.2f, alpha(HOLLOW, a));
        hole(m, fx, y - h * 0.52f, fz, sx, sz, h * (0.17f + 0.03f * gape), h * (0.16f + 0.24f * gape), 0, alpha(HOLLOW, a));
    }

    /** A thin bright line round the corners of a head, so the cube reads against the sky. */
    private static void rimBox(MagicMesh m, float x, float y, float z, float dx, float dz, float h, int c) {
        float sx = dz, sz = -dx, w = h * 0.085f;
        for (int up = -1; up < 2; up += 2) { for (int i = 0; i <= 4; i++) { float u = i == 0 || i == 3 || i == 4 ? -h : h, v = i < 2 || i == 4 ? h : -h; m.point(x + sx * u + dx * v, y + up * h, z + sz * u + dz * v, w, c); } m.ribbon(SOFT, false, 0, 0.5f); }
        for (int k = 0; k < 4; k++) { float u = k < 2 ? -h : h, v = k % 2 == 0 ? -h : h; m.point(x + sx * u + dx * v, y - h, z + sz * u + dz * v, w, c); m.point(x + sx * u + dx * v, y + h, z + sz * u + dz * v, w, c); m.ribbon(SOFT, false, 0, 0.5f); }
    }

    /** A tongue of soul fire that stands on x, y, z. 15 faces. */
    private static void flame(MagicMesh m, float x, float y, float z, float high, float half, float t, int seed, float a) {
        if (high < 0.05f || a < 0.03f) return;
        for (int o = 0; o < 3; o++) {
            float h = high * (o == 0 ? 1.12f : o == 1 ? 0.86f : 0.5f);
            for (int i = 0; i <= 5; i++) { float f = i / 5f, w = half * 0.9f * f * sin(t * 0.34f - f * 4 + seed * 1.9f), v = half * 0.6f * f * sin(t * 0.27f - f * 3 + seed); m.point(x + w, y + h * f, z + v, half * (o == 0 ? 1.55f : o == 1 ? 1f : 0.48f) * sin(PI * (0.20f + 0.79f * (float) Math.pow(f, 0.75f))), alpha(o == 0 ? DEEP : o == 1 ? TEAL : PALE, a * (o == 0 ? 0.75f : 0.95f) * (1 - 0.7f * f))); }
            m.ribbon(LICK, false, 1, -t * 0.05f + seed * 0.3f);
        }
    }

    /** Turns a face mostly toward whoever is looking, so that the hollow eyes read. */
    private static void toward(MagicMesh m, float x, float z, float dx, float dz) {
        float l = Math.max(1e-4f, len(dx, 0, dz)), ex = m.eye(0) - x, ez = m.eye(2) - z, e = Math.max(1e-4f, len(ex, 0, ez));
        float ax = dx / l * 0.55f + ex / e, az = dz / l * 0.55f + ez / e, a = Math.max(1e-4f, len(ax, 0, az));
        V[0] = ax / a; V[1] = az / a;
    }

    /**
     * A soul: the see-through blocky shape of a person, {@code high} blocks tall with its feet at x, y, z, that looks along dx, dz (and toward you). {@code arms} 0 hanging .. 1 thrown up;
     * {@code lean} blocks its head is dragged toward dx, dz. About 60 faces.
     */
    private static void soul(MagicMesh m, float x, float y, float z, float dx, float dz, float high, float arms, float lean, float a, float t) {
        if (high < 0.1f || a < 0.04f) return;
        float l = Math.max(1e-4f, len(dx, 0, dz)), mx = dx / l, mz = dz / l;
        toward(m, x, z, mx, mz); dx = V[0]; dz = V[1];
        float u = high / 32, c = dz, s = -dx, foot = y - 3 * u, top = y + 15 * u, sway = sin(t * 0.22f + x + z) * 0.6f * u;
        for (int k = -1; k < 2; k += 2) {
            float hx = x + c * k * 2.2f * u + mx * lean * 0.12f, hz = z + s * k * 2.2f * u + mz * lean * 0.12f;
            FlowSoft.ghost(m, hx + sway * k, y + 6 * u, hz, 1.9f * u, 6 * u, 2 * u, c, s, DEEP, TEAL, 0.82f * a, foot, top, 0);                            // legs, thinning into nothing
            float ax = x + c * k * 6.4f * u, az = z + s * k * 6.4f * u, reach = mx * (lean * 0.6f + arms * 2 * u), over = mz * (lean * 0.6f + arms * 2 * u);
            FlowSoft.ghost(m, ax + c * k * arms * 1.8f * u + reach, y + mix(18, 29, arms) * u, az + s * k * arms * 1.8f * u + over, 1.9f * u, 6 * u, 1.9f * u, c, s, DEEP, MINT, 0.82f * a, foot, top, 0);
        }
        FlowSoft.ghost(m, x + mx * lean * 0.45f, y + 18 * u, z + mz * lean * 0.45f, 4.1f * u, 6 * u, 2.3f * u, c, s, DEEP, TEAL, 0.88f * a, foot, top, 0);
        float hx = x + mx * lean, hz = z + mz * lean, hy = y + 28.6f * u;
        FlowSoft.ghost(m, hx, hy, hz, 4.5f * u, 4.5f * u, 4.5f * u, c, s, TEAL, MINT, 0.96f * a, hy - 30 * u, hy - 8 * u, 0);
        rimBox(m, hx, hy, hz, dx, dz, 4.55f * u, alpha(PALE, 0.65f * a));
        face(m, hx, hy, hz, dx, dz, 4.5f * u, 0.5f + 0.4f * sin(t * 0.3f + x), a);
    }

    /** A soul's head in flight: a blocky skull of light with a hollow face turned to you and a tail of soul fire that streams along bx, by, bz. About 50 faces. */
    private static void head(MagicMesh m, float x, float y, float z, float dx, float dz, float h, float bx, float by, float bz, float tail, float t, int seed, float a) {
        if (h < 0.02f || a < 0.04f) return;
        toward(m, x, z, dx, dz); dx = V[0]; dz = V[1];
        float bl = Math.max(1e-4f, len(bx, by, bz)); bx /= bl; by /= bl; bz /= bl;
        m.halo(x, y, z, h * 1.5f, h * 2.2f, alpha(DEEP, 0.55f * a));
        float sx = dz, sz = -dx;
        for (int o = 0; o < 4; o++) {
            float g = o * TAU / 4 + seed, cs = cos(g), sn = sin(g);
            for (int i = 0; i <= 7; i++) { float f = i / 7f, d = f * tail - 0.3f * h, q = h * (1.15f - 0.7f * f), w = h * 0.6f * f * sin(t * 0.4f - f * 6 + seed + o * 1.7f); m.point(x + bx * d + sx * (cs * q + w), y + by * d + sn * q + w * 0.6f, z + bz * d + sz * (cs * q + w), h * 0.75f * (1 - f) + 0.01f, alpha(o % 2 == 0 ? TEAL : DEEP, a * 0.95f * (1 - f * f))); }
            m.ribbon(LICK, false, 1, -t * 0.06f + o * 0.25f);
        }
        FlowSoft.ghost(m, x, y, z, h, h, h, dz, -dx, TEAL, MINT, 0.98f * a, y - 6 * h, y - 2 * h, 0);
        rimBox(m, x, y, z, dx, dz, h * 1.02f, alpha(PALE, 0.75f * a));
        face(m, x, y, z, dx, dz, h, 0.6f + 0.4f * sin(t * 0.5f + seed), a);
    }

    /** A flat ring on the ground from the radius {@code in} to {@code out}, strongest in its middle. */
    private static void band(MagicMesh m, float x, float y, float z, float in, float out, int argb, float a, boolean light) {
        if (a < 0.02f || out <= 0.02f) return;
        int n = m.some(32, 14);
        for (int i = 0; i <= n; i++) { float g = TAU * i / n, c = cos(g), s = sin(g), mid = (in + out) / 2; m.node(x + c * in, y, z + s * in, 0.5f, 0.5f, alpha(argb, 0)); m.node(x + c * mid, y, z + s * mid, 0.5f, 0.5f, alpha(argb, a)); m.node(x + c * out, y, z + s * out, 0.5f, 0.5f, alpha(argb, 0)); }
        m.net(SOFT, light, 3);
    }

    /** A square seal turned by {@code turn}: a bar ring of four sides. */
    private static void square(MagicMesh m, float x, float y, float z, float r, float turn, float wide, int argb) {
        for (int i = 0; i <= 4; i++) { float g = turn + i * TAU / 4; m.point(x + cos(g) * r, y, z + sin(g) * r, wide, argb); }
        m.blade(SOFT, false, 0, 0.5f, 0, 0, 0);
        for (int i = 0; i < 4; i++) { float g = turn + i * TAU / 4, g2 = g + TAU / 4; float ax = x + cos(g) * r, az = z + sin(g) * r, bx = x + cos(g2) * r, bz = z + sin(g2) * r, nx = cos(g + TAU / 8) * wide, nz = sin(g + TAU / 8) * wide; patch(m, (ax + bx) / 2, y, (az + bz) / 2, (bx - ax) / 2 * 1.04f, 0, (bz - az) / 2 * 1.04f, nx, 0, nz, argb); }
    }

    /** A small pixel heart that faces you: life that flows back. 3 faces. */
    private static void heart(MagicMesh m, float x, float y, float z, float px, float a) {
        if (a < 0.04f) return;
        m.facing(x, y, z, V); float ax = V[3], az = V[5], bx = V[6], by = V[7], bz = V[8];
        for (int k = -1; k < 2; k += 2) patch(m, x + ax * k * 1.6f * px + bx * 1.5f * px, y + by * 1.5f * px, z + az * k * 1.6f * px + bz * 1.5f * px, ax * 1.4f * px, 0, az * 1.4f * px, bx * px, by * px, bz * px, alpha(ROSE, a));
        patch(m, x, y, z, ax * 3 * px, 0, az * 3 * px, bx * 0.75f * px, by * 0.75f * px, bz * 0.75f * px, alpha(ROSE, a));
        patch(m, x - bx * 1.5f * px, y - by * 1.5f * px, z - bz * 1.5f * px, ax * 1.8f * px, 0, az * 1.8f * px, bx * 0.75f * px, by * 0.75f * px, bz * 0.75f * px, alpha(RED, a));
        patch(m, x - bx * 2.8f * px, y - by * 2.8f * px, z - bz * 2.8f * px, ax * 0.6f * px, 0, az * 0.6f * px, bx * 0.6f * px, by * 0.6f * px, bz * 0.6f * px, alpha(RED, a));
    }

    /** A thread of life that waves from one place to another; {@code from} .. {@code to} is the part of it that is there. */
    private static void thread(MagicMesh m, float ax, float ay, float az, float bx, float by, float bz, float from, float to, float bow, float wide, float t, int seed, float a) {
        if (a < 0.03f || to - from < 0.02f) return;
        for (int pass = 0; pass < 2; pass++) {
            for (int i = 0; i <= 14; i++) { float f = mix(from, to, i / 14f), q = 4 * f * (1 - f), w = 0.18f * q * sin(f * 9 - t * 0.5f + seed); m.point(mix(ax, bx, f) + w, mix(ay, by, f) + bow * q, mix(az, bz, f) + w, wide * (pass == 0 ? 1 : 0.38f) * (0.25f + sin(PI * i / 14)), alpha(pass == 0 ? DEEP : PALE, a * (pass == 0 ? 0.85f : 0.95f))); }
            m.ribbon(pass == 0 ? LICK : RIBBON, false, 1.5f, -t * 0.07f + seed * 0.2f);
        }
    }

    // ------------------------------------------------------------------ attacks and drains: from the hand along +x
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        if (dur <= 12.5f && len < 3f) return true;                                             // the book's little circle at every cast: each drawing has its own wind-up
        switch (spell) {
            case BOLT_ -> bolt(m, t, dur, len, p);
            case CUT -> sever(m, t, dur, len, p);
            case BIND -> { if (p > 0.85f) lash(m, t, dur, len); else pulse(m, t, dur, len); }
            case CHILL -> chill(m, t, dur, len);
            case DRAIN -> drain(m, t, dur, len, p);
            default -> { return false; }
        }
        return true;
    }

    /** Soul Flame Bolt: a ring of soul fire springs round you, then a skull of soul fire races out; its wake opens into a V of flame and leaves soul fires standing along both sides (it rides on the flying orb: 1.5 blocks a tick). */
    private void bolt(MagicMesh m, float t, float dur, float len, float p) {
        float left = 1 - smooth((t - dur + 5) / 5), x = Math.min(len, 0.6f + 1.5f * t), open = ease(t / 4);
        float w = 1 - smooth((t - 4) / 7);
        for (int i = 0; i < 8 && w > 0; i++) { float g = i * TAU / 8 + 0.4f, q = 0.9f + 1.4f * open, y = -0.35f + sin(g) * q * 0.7f, z = cos(g) * q; thread(m, 1.4f, y, z, 3.0f + 0.6f * open, y * 0.3f, z * 0.3f, 0, open, 0, 0.26f * w, t, i, w); flame(m, 1.4f, y - 0.3f, z, 1.15f * w, 0.28f, t, i, w); }
        for (int side = -1; side < 2; side += 2) flame(m, 1.5f, -1.4f, side * 2.0f, 2.2f * smooth(t / 3) * left, 0.45f, t, side + 5, left);
        for (int side = -1; side < 2; side += 2) {
            float back = Math.max(1.6f, x - 10);
            for (int pass = 0; pass < 2; pass++) {                                                  // the two wings of the wake
                for (int i = 0; i <= 16; i++) { float f = i / 16f, at = mix(back, x, f), out = 2.0f * (1 - f) * smooth((at - 1.2f) / 3); m.point(at, -0.25f + 0.8f * (1 - f) * out + 0.15f * sin(at * 2 - t * 0.9f), side * (out + 0.12f), (pass == 0 ? 0.6f : 0.16f) * sin(PI * (0.1f + 0.85f * f)), alpha(pass == 0 ? TEAL : PALE, left * (0.95f - 0.25f * f))); }
                m.blade(pass == 0 ? LICK : SOFT, false, 1.6f, -t * 0.1f, 0, 0.5f, side * 0.87f);
            }
            for (int i = 0, n = m.some(5, 3); i < n; i++) {                                     // the fires it leaves standing beside its path
                float at = 2.6f + 3.2f * i + (side > 0 ? 1.6f : 0); if (at > x || at > len) continue;
                float age = t - (at - 0.6f) / 1.5f, hi = 2.4f * smooth(age / 2) * (1 - smooth((age - 8) / 8)) * left;
                flame(m, at, -1.5f, side * (1.5f + 0.1f * i), hi, 0.48f, t, i * 2 + side, smooth(hi * 2));
            }
        }
        if (x < len - 0.1f || t * 1.5f < len + 4) {
            float far = clamp(x / Math.max(1, len)), h = (0.7f + 0.85f * far) * smooth(t / 2);
            head(m, x, -0.25f + 1.9f * sin(PI * far), 0, -1, 0.3f, h, -1, 0, 0, 3.0f + 3.0f * far, t, 1, left);
            for (int i = 0; i < 5 && x > 2.5f; i++) { float g = i * TAU / 5 + t * 0.45f, q = h * 2.1f; flame(m, x - 0.6f, -0.25f + 1.9f * sin(PI * far) + sin(g) * q - 0.6f * h, cos(g) * q, 2.0f * h, 0.65f * h, t, i + 7, left); }
        }
        m.wave(1.3f, -0.2f, 0, 1, 0, 0, 2.6f, t / 8, TEAL);
    }

    /** Soul Sever: a tall crescent of soul tears down the line, leaving its shape hanging three times behind it, and the halves of the souls it cut drift off to both sides. */
    private void sever(MagicMesh m, float t, float dur, float len, float p) {
        float go = ease(t / 6), x = 1.6f + (len - 1.6f) * go, left = 1 - smooth((t - 8) / (dur - 8)), in = smooth(t / 1.2f), big = 1 - smooth((t - 10) / 6);
        for (int c = 0; c < 4; c++) {                                                           // the blade and the three shapes it leaves: low on the left, high on the right, bowed forward
            float cx = c == 0 ? x : 1.6f + (len - 1.6f) * (c * 0.27f), born = c == 0 ? 1 : smooth((x - cx) / 1.5f) * (1 - smooth((t - 9 - c) / 6)) * 0.95f, fade = c == 0 ? big : born;
            if (fade <= 0.03f) continue;
            float k = c == 0 ? 1 : 0.55f + 0.1f * c;
            for (int pass = c == 0 ? 0 : 1; pass < (c == 0 ? 3 : 2); pass++) {
                for (int i = 0; i <= 18; i++) { float f = i / 18f, u = 2 * f - 1, q = 1 - u * u, back = pass == 0 ? 0.7f : pass == 1 ? 0.28f : -0.02f; m.point(cx + 1.8f * q - 0.9f - back * q, (u * 2.9f + 0.4f) * k, u * 2.3f * k, (pass == 0 ? 1.4f : pass == 1 ? 0.85f : 0.36f) * (float) Math.pow(q, 0.4f) * k + 0.01f, alpha(pass == 0 ? DEEP : pass == 1 ? TEAL : WHITE, in * fade)); }
                m.blade(SOFT, false, 0, 0.5f, 0.45f, 0.55f, -0.7f);
            }
        }
        for (int pass = 0; pass < 2; pass++) {                                                  // the wound: dark between two ragged pale lips
            for (int i = 0; i <= 24; i++) { float f = i / 24f, at = mix(1.7f, x, f), jag = (rnd(i, 3) - 0.5f) * 0.3f, w = sin(PI * (0.04f + 0.92f * f)) * left; m.point(at, -0.15f + jag, jag * 0.6f, (pass == 0 ? 0.55f : 0.3f) * w + 0.005f, alpha(pass == 0 ? MINT : HOLLOW, in * left)); }
            m.blade(SOFT, false, 0, 0.5f, 0, 0.82f, -0.57f);
        }
        for (int i = 0, n = m.some(7, 4); i < n; i++) {
            float at = 2.6f + (len - 3.4f) * i / (n - 1f), when = 5 * i / (n + 1f), e = clamp((t - when) / (dur - when)); if (e <= 0) continue;
            int side = i % 2 == 0 ? -1 : 1; float out = 0.4f + 2.2f * ease(e), a = 1 - smooth((e - 0.5f) / 0.5f), y = side < 0 ? 0.3f + 1.8f * ease(e) : -0.1f - 0.7f * ease(e);       // the halves part across the cut
            head(m, at, y, side * out, -0.8f, -side * 0.5f, 0.36f, 0, -0.55f, -side, 1.5f, t, i, a);
            thread(m, at, -0.15f, 0, at, y, side * out, 0.1f, 0.85f, 0.3f, 0.18f, t, i, a * 0.9f);
        }
        float e = clamp((t - 5) / (dur - 5)); if (t > 5) { m.wave(len, 0, 0, 1, 0, 0, 3f, e, PALE); sparks(m, len, 0, 0, 3f, e, m.some(20, 8), 4, WHITE, TEAL); for (int i = -1; i < 2; i += 2) flame(m, len, -1.5f, i * 1.3f, 2.4f * (1 - e), 0.45f, t, i + 2, 1 - e); }
    }

    /** Soul Bind, the grip: two heavy chains of soul fly out from both shoulders and clamp on the foe. */
    private void lash(MagicMesh m, float t, float dur, float len) {
        float go = ease(t / 3.5f), left = 1 - smooth((t - dur + 4) / 4);
        for (int o = -1; o < 2; o += 2) {
            int n = 0; for (int i = 0; i <= 24; i++) { float f = go * i / 24f, q = sin(PI * f); X[n] = 0.6f + (len - 0.6f) * f; Y[n] = -0.55f + 0.35f * f + 0.9f * q * o + 0.08f * sin(f * 14 - t * 0.9f) * q; Z[n] = o * (1.3f * (1 - f) + 1.6f * q); W[n] = 0.34f; n++; }
            thread(m, 0.8f, -0.55f, o * 1.3f, len, -0.2f, 0, 0, go, 0.7f * o, 0.5f, t, o + 1, left * 0.6f);
            chain(m, n, 1.6f, 16, HOLLOW, DEEP, TEAL, frac(t * 0.08f), 0.3f, left);
            flame(m, 0.7f, -1.1f, o * 1.3f, 1.6f * (1 - smooth(t / 10)), 0.4f, t, o + 2, left);
            point3(m, X[n - 1], Y[n - 1], Z[n - 1], 0.55f, 0, -o * 0.4f, 0.2f, 0.8f, 0.3f, 1, 4, o, NIGHT, MINT, left);
        }
        if (go > 0.9f) { float e = clamp((t - 3) / (dur - 3)); hoop(m, len, -0.2f, 0, 1, 0, 0, mix(2.0f, 0.8f, ease(e * 3)), 0.2f, 0.24f, t * 0.3f, 12, NIGHT, MINT, left); m.wave(len, -0.2f, 0, 1, 0, 0, 2.6f, e * 1.6f, PALE); sparks(m, len, -0.2f, 0, 2.2f, e, m.some(16, 6), 7, WHITE, TEAL); }
    }

    /** Soul Bind, each pulse: a piece of the foe's soul is ripped out of it and flows back to you, and turns into life. */
    private void pulse(MagicMesh m, float t, float dur, float len) {
        float end = Math.max(0.5f, len - 1.7f), e = clamp(t / (dur * 0.75f)), at = end * ease(e), left = 1 - smooth((t - dur + 4) / 4), arc = 2.2f * sin(PI * clamp(at / len)), side = 1.4f * sin(PI * clamp(at / len));
        thread(m, 0, 0, 0, at, arc, side, 0, 1, 0.4f, 0.75f, t, 2, left);
        thread(m, 0, 0, 0, at, arc, side, 0, 1, -0.5f, 0.45f, t, 5, left * 0.8f);
        head(m, at, arc, side, -1, -0.45f, 0.75f + 0.45f * clamp(at / len), -1, -0.15f, 0, 2.8f, t, 3, left * (1 - smooth((e - 0.82f) / 0.18f)));
        for (int i = 1; i <= 3; i++) { float f = 1 - 0.24f * i, q = 4 * f * (1 - f); if (at * f > 1.6f) hoop(m, at * f, arc * f + 0.4f * q, side * f, 1, 0.25f * sin(t * 0.4f + i), 0.3f * cos(t * 0.3f + i), 0.55f + 0.35f * f, 0.13f, 0.1f, t * 0.2f, 14, DEEP, MINT, left); }
        for (int i = 0; i < 2; i++) sparks(m, 0, 0, 0, 1.8f, clamp((t - i * 2) / 9f), m.some(10, 4), 11 + i, PALE, TEAL);
        float h = clamp((t - dur * 0.55f) / (dur * 0.45f));
        if (h > 0) for (int i = 0; i < 4; i++) heart(m, end + 0.2f * i - 0.3f, -0.5f + 1.2f * h + 0.2f * i, (i - 1.5f) * 0.8f, 0.09f, 1 - smooth((h - 0.6f) / 0.4f));
    }

    /** Soul Chill: three cold spirit hands reach out of a breath of pale fire and close; frost stands up from the ground in their wake. */
    private void chill(MagicMesh m, float t, float dur, float len) {
        float reach = ease(t / 6), clutch = smooth((t - 6) / 5), left = 1 - smooth((t - dur + 7) / 7), a = smooth(t / 1.5f) * left;
        for (int k = -1; k < 2; k++) {
            float g = k * 0.85f, dx = cos(g), dz = sin(g), q = 1.0f + (len - 2.2f) * reach * (k == 0 ? 1 : 0.8f), big = (k == 0 ? 0.08f : 0.058f) * (0.5f + 0.5f * reach), x = dx * q, z = dz * q + k * 0.9f, y = k == 0 ? -0.8f : -0.05f;
            PaintFigure.rest(); float curl = -0.25f + 0.9f * clutch;
            for (int f = 1; f <= 8; f++) PaintFigure.bend(f, (f % 2 == 1 ? curl * 0.6f : curl) + 0.08f * sin(t * 0.5f + f), f % 2 == 1 ? (f - 4) * -0.06f : 0, 0);
            if (left > 0.05f) HAND.draw(m, x, y, z, big, (float) Math.atan2(dx, dz), -0.15f - 0.2f * clutch, -99, 99, 0.1f, alpha(0xFF8CCBFF, 0.86f * left));
            for (int pass = 0; pass < 2; pass++) {                                              // the cold trail behind each hand
                for (int i = 0; i <= 12; i++) { float f = i / 12f; m.point(mix(0.8f, x, f), mix(-0.8f, y, f) + 0.14f * sin(f * 8 - t * 0.6f + k), mix(k * 0.9f, z, f), (pass == 0 ? 0.34f : 0.1f) * (0.2f + f), alpha(pass == 0 ? FROST : ICE, a * (0.3f + 0.6f * f))); }
                m.ribbon(pass == 0 ? LICK : RIBBON, false, 2, -t * 0.07f);
            }
            flame(m, x - dx * 0.8f, y - 0.5f, z - dz * 0.8f, 1.2f * a, 0.3f, t, k + 2, a * 0.85f);
        }
        for (int i = 0, n = m.some(28, 12); i < n; i++) {                                       // rime standing up from the ground, in the cone
            float g = (rnd(i, 1) - 0.5f) * 2.0f, q = 1.4f + (len - 1.2f) * (i + 0.5f) / n, grow = ease((t - q * 0.9f) / 4) * left, h = (0.55f + 0.9f * rnd(i, 2)) * grow;
            if (h > 0.03f) point3(m, cos(g) * q, -1.5f, sin(g) * q, 0.4f * cos(g) * h, h, 0.4f * sin(g) * h, 0.19f * grow, 0.8f, 0.2f, 0.9f, 4, i, FROST, PALE, 1);
        }
        for (int i = 0; i < 3; i++) {                                                           // the cold breath: arcs that run out across the cone
            float e = clamp((t - i * 2.4f) / 10), q = 1.4f + (len - 1.2f) * ease(e); if (e <= 0 || e >= 1) continue;
            for (int k = 0; k <= 14; k++) { float g = (k / 14f - 0.5f) * 2.3f; m.point(cos(g) * q, -0.7f - 0.3f * e + 0.25f * sin(k * 1.9f + i), sin(g) * q, 0.55f * sin(PI * k / 14f) * (1 - e) + 0.01f, alpha(i == 1 ? PALE : ICE, (1 - e) * 0.9f)); }
            m.ribbon(LICK, false, 2, -t * 0.05f);
        }
        for (int i = 0, n = m.some(18, 8); i < n; i++) { float e = frac(t / 14f + rnd(i, 5)), g = (rnd(i, 6) - 0.5f) * 2f, q = 1.3f + (len - 1) * e; m.sprite(SPARK, false, cos(g) * q, -0.7f + 2f * (rnd(i, 7) - 0.4f), sin(g) * q, 0.17f, i + t * 0.1f, alpha(ICE, a * (1 - e))); }
    }

    /** Spirit Drain: a little winged soul slips out from beside your shoulder and flaps ahead (1.6 blocks a tick), trailing two cords that will haul back what it takes. */
    private void drain(MagicMesh m, float t, float dur, float len, float p) {
        float x = Math.min(len, 0.9f + 1.6f * t), gone = clamp((t * 1.6f - len) / 4), left = (1 - smooth((t - dur + 6) / 6)) * (1 - gone);
        float far = clamp(x / Math.max(1, len)), sc = 1.3f + 2.3f * far, side = 1.2f * (1 - smooth(x / 8)), y = -0.2f + 0.25f * sin(t * 0.8f) + 2.6f * sin(PI * far);
        for (int o = -1; o < 2; o += 2) {                                                       // two tethers that lead home, bowed wide the whole flight
            for (int pass = 0; pass < 2; pass++) {
                for (int i = 0; i <= 24; i++) { float f = i / 24f, at = mix(0.9f, x, f), q = sin(PI * f), wide = smooth((x - 1) / 7); m.point(at, -0.55f + 0.35f * f + (y + 0.2f) * f * f + 1.2f * q * wide + 0.25f * q * sin(at * 0.9f - t * 0.9f + o), o * (0.8f + 2.5f * q * wide) * (1 - f) + side * f + o * 0.12f, (pass == 0 ? 0.52f : 0.15f) * (0.45f + 0.55f * f) * (1 + far * f), alpha(pass == 0 ? (o < 0 ? DEEP : TEAL) : MINT, left * 0.95f)); }
                m.ribbon(pass == 0 ? LICK : RIBBON, false, 3, -t * 0.12f);
            }
            float flap = 0.45f * sin(t * 1.5f), span = (0.3f + 1.1f * sc) * smooth(t / 2);                     // its wings: a filled sweep of three scallops on each side, bright along the leading edge
            for (int i = 0; i <= 6; i++) {
                float f = i / 6f, out = o * (0.2f + span * f), up = y + 0.2f + span * (0.55f * sin(PI * f * 0.75f) + 0.45f * sin(flap) * f), bx = x - 0.2f - 0.55f * span * f * f, deep = span * (i % 2 == 0 ? 0.5f : 0.3f) * (1 - f * f);
                m.node(bx, up, side + out, 0.5f, 0.5f, alpha(MINT, 0.95f * left)); m.node(bx - 0.25f * span * (1 - f), up - deep, side + out, 0.5f, 0.5f, alpha(DEEP, 0.8f * left));
            }
            m.net(SOFT, false, 2);
            for (int i = 0; i <= 6; i++) { float f = i / 6f; m.point(x - 0.2f - 0.55f * span * f * f, y + 0.2f + span * (0.55f * sin(PI * f * 0.75f) + 0.45f * sin(flap) * f), side + o * (0.2f + span * f), 0.09f * sc * (1 - 0.7f * f), alpha(PALE, left)); }
            m.ribbon(SOFT, false, 0, 0.5f);
        }
        head(m, x, y, side, -0.8f, 0.6f, (0.6f + 1.0f * far) * smooth(t / 2), -1, 0, 0, 2.4f + 2 * far, t, 4, left);
        for (int i = 0, n = m.some(12, 6); i < n; i++) {                                        // what it draws home along the cords: little squares of essence
            float f = frac(rnd(i, 2) - t / 9f), at = 1.4f + (x - 1.4f) * f, o = i % 2 == 0 ? 1 : -1, s = 0.09f + 0.06f * rnd(i, 3), al = left * smooth(f * 6) * (1 - smooth((f - 0.75f) / 0.25f));
            if (al > 0.04f && x > 2.5f) box(m, at, -0.45f + 0.9f * rnd(i, 4), o * (0.2f + 1.6f * (1 - f)), s, 0, 0, 0, s, 0, 0, 0, s, TEAL, PALE, al);
        }
        float w = 1 - smooth((t - 3) / 8);
        for (int o = -1; o < 2 && w > 0; o += 2) { flame(m, 1.3f, -1.0f, o * 1.6f, 1.6f * w * ease(t / 3), 0.36f, t, o + 3, w); thread(m, 1.3f, -0.4f, o * 1.6f, 3.2f, y, side, 0, ease(t / 4), 0.3f * o, 0.28f, t, o + 1, w); }
    }

    // ------------------------------------------------------------------ on the ground
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        switch (spell) {
            case VORTEX -> vortex(m, t, dur, r);
            case MANTLE -> mantle(m, t, dur);
            case WISPS -> wisps(m, t, dur);
            case BIND -> bound(m, t, dur);
            case HARVEST -> harvest(m, t, dur);
            case ASCEND -> ascension(m, t, dur);
            case WARD -> ward(m, t, dur);
            case MEND -> mend(m, t, dur);
            case IMPRINT -> imprint(m, t, dur);
            case TOWER -> towers(m, t, dur, r);
            default -> { return false; }
        }
        return true;
    }

    /** Soul Vortex: a dark whirlpool on the ground, a funnel of soul fire in its eye, and five souls dragged up out of the earth toward it; it wrenches once a second. */
    private void vortex(MagicMesh m, float t, float dur, float r) {
        float in = smooth(t / 8), left = 1 - smooth((t - dur + 10) / 9), a = in * left, beat = 1 - clamp((t % 20) / 8);
        m.sign(SOFT, false, 0, 0.03f, 0, 0, 1, 0, r * 1.5f, 0, alpha(HOLLOW, 0.85f * a));
        band(m, 0, 0.05f, 0, r * 0.45f, r * 1.04f, DEEP, a * 0.85f, false);
        for (int o = 0; o < 6; o++) for (int pass = 0; pass < 2; pass++) {                      // the arms of the whirl, flat on the ground
            for (int i = 0; i <= 18; i++) { float f = i / 18f, g = o * TAU / 6 + f * 3.6f - t * 0.11f, q = r * (1 - 0.88f * f); m.point(cos(g) * q, 0.07f + 0.25f * f * f, sin(g) * q, (pass == 0 ? 1.0f : 0.3f) * (0.3f + sin(PI * f)), alpha(pass == 0 ? (o % 2 == 0 ? TEAL : DEEP) : PALE, a * (pass == 0 ? 0.85f : 0.9f) * smooth(f * 5))); }
            m.blade(pass == 0 ? LICK : RIBBON, false, 2, -t * 0.06f + o * 0.17f, 0, 0, 0);
        }
        for (int o = 0; o < 5; o++) {                                                           // the funnel: cords that wind up and open
            for (int i = 0; i <= 18; i++) { float f = i / 18f, g = o * TAU / 5 + f * 5.5f - t * 0.24f, q = 0.3f + 2.3f * f * f; m.point(cos(g) * q, 5.4f * f * in, sin(g) * q, 0.55f * (0.3f + sin(PI * f)), alpha(o % 2 == 0 ? DEEP : TEAL, a * (1 - f * 0.75f))); }
            m.ribbon(LICK, false, 2, -t * 0.08f + o * 0.2f);
        }
        for (int i = 0; i < 5; i++) {
            float g = i * TAU / 5 - t * 0.02f, rise = smooth((t - 2 * i) / 16), q = r * (0.70f - 0.06f * beat + 0.04f * sin(t * 0.1f + i)), x = cos(g) * q, z = sin(g) * q, y = -0.9f + 0.95f * rise + 0.12f * sin(t * 0.13f + i * 2);
            soul(m, x, y, z, -x, -z, 2.9f, 0.6f + 0.4f * beat, 0.7f + 0.3f * beat, a * rise, t + i * 7);
            thread(m, x * 0.82f, y + 1.9f, z * 0.82f, 0, 2.6f, 0, 0, 0.95f, 0.8f, 0.26f + 0.1f * beat, t, i, a * rise);
            flame(m, x * 1.04f, 0.02f, z * 1.04f, 1.3f * a * rise, 0.36f, t, i, a);
        }
        for (int i = 0, n = m.some(24, 12); i < n; i++) { float g = TAU * (i + 0.4f * rnd(i, 1)) / n; flame(m, cos(g) * r, 0.02f, sin(g) * r, (0.9f + 0.8f * rnd(i, 2) + 0.6f * beat) * a, 0.32f, t, i, a); }
        if (t % 20 < 10) { m.wave(0, 0.12f, 0, 0, 1, 0, r, (t % 20) / 10f, PALE); }
        head(m, 0, 5.9f * in, 0, cos(t * 0.14f), sin(t * 0.14f), 0.75f, 0, -1, 0, 2.6f, t, 9, a);
    }

    /** Spirit Mantle (turned to where you look): a cloak of spirits falls from your shoulders and flares wide, a high collar of soul fire stands beside your head, the faces of the spirits woven into it look out, and a pale ring crowns you. +x is where you look. */
    private void mantle(MagicMesh m, float t, float dur) {
        float open = ease(t / 9), left = 1 - smooth((t - dur + 10) / 10), a = smooth(t / 3) * left;
        for (int side = -1; side < 2; side += 2) {
            for (int row = 0; row <= 5; row++) for (int k = 0; k <= 7; k++) {
                float f = k / 7f, v = row / 5f, wave = sin(t * 0.25f - f * 4 - v * 3 + side) * 0.14f * v;
                float zTop = 0.3f + 1.45f * f * open, zLow = 0.45f + 2.05f * f * open, top = 1.6f + 0.95f * f * f * open, low = 0.08f + 0.45f * f * f + 0.28f * (k % 2);
                float x = -0.28f - 0.85f * v - 0.35f * sin(PI * f) * v - (k % 2) * 0.42f * v + wave;
                m.node(x, mix(top, low, v), side * mix(zTop, zLow, v), 0.5f, 0.5f, alpha(row == 0 ? PALE : row == 1 ? MINT : blend(TEAL, NIGHT, (v - 0.2f) * 0.9f + 0.6f * (k % 2)), a * (row == 5 ? 0.55f : 0.94f)));
            }
            m.net(SOFT, false, 8);
            for (int i = 0; i < 6; i++) {                                                       // the high collar: flames that stand on the shoulders, and tongues off the hem
                float f = (i + 0.5f) / 6f, z = side * (0.3f + 1.55f * f * open);
                flame(m, -0.3f, 1.5f + 0.95f * f * f * open, z, (0.5f + 1.15f * f) * a, 0.2f + 0.08f * f, t, i + side * 3, a);
                for (int j = 0; j <= 4; j++) { float g = j / 4f; m.point(-1.2f - 0.25f * g, 0.5f * f - 0.05f - 0.0f * g + 0.25f * (1 - g), side * (0.45f + 2.05f * f * open + 0.55f * g) + 0.1f * sin(t * 0.3f + i - g * 4), 0.26f * sin(PI * (0.3f + 0.65f * g)), alpha(i % 2 == 0 ? TEAL : DEEP, a * (1 - g * 0.6f))); }
                m.ribbon(LICK, false, 1, t * 0.04f + i * 0.2f);
            }
            for (int i = 0; i <= 8; i++) { float f = i / 8f; m.point(-0.28f, 1.62f + 0.95f * f * f * open, side * (0.3f + 1.55f * f * open), 0.11f, alpha(CREAM, a)); }
            m.ribbon(SOFT, false, 0, 0.5f);
            for (int i = 0; i < 2; i++) {                                                       // the spirits in the weave
                float z = side * (i == 0 ? 0.95f : 1.75f) * (0.4f + 0.6f * open), y = i == 0 ? 1.05f : 0.95f + 0.45f * open, x = -1.3f - 0.1f * i + 0.06f * sin(t * 0.2f + i + side);
                head(m, x, y + 0.06f * sin(t * 0.25f + i * 2 + side), z, -1, 0, i == 0 ? 0.24f : 0.2f, 0.25f, -1, side * 0.3f, 0.9f, t, i + side * 2, a * open);
            }
        }
        hoop(m, 0, 2.6f, 0, 0, 1, 0, 0.55f * open, 0.11f, 0.08f, t * 0.12f, 14, GILT, CREAM, left);
        for (int i = 0, n = m.some(12, 8); i < n; i++) { float g = i * TAU / n + t * 0.05f, up = ease((t - i * 0.5f) / 6) * left; flame(m, cos(g) * 1.7f, 0, sin(g) * 1.7f, 0.85f * up, 0.22f, t, i, up); }
        band(m, 0, 0.05f, 0, 0.8f, 2.3f, TEAL, a * 0.8f, false);
        m.wave(0, 0.1f, 0, 0, 1, 0, 3.4f, t / 14, PALE);
    }

    /** Soul Wisps: your own soul stands up out of you and splits into three spirits that wheel out to the places they will guard (2.2 blocks round). */
    private void wisps(MagicMesh m, float t, float dur) {
        float left = 1 - smooth((t - dur + 9) / 9), go = ease((t - 4) / 12), a = smooth(t / 3) * left;
        float ghost = smooth(t / 3) * (1 - smooth((t - 6) / 8));
        if (ghost > 0.04f) soul(m, 0, 0.35f + 2.1f * ease(t / 8), 0, 1, 0, 2.1f, 1, 0, ghost, t);
        for (int k = 0; k < 3; k++) {
            float end = k * TAU / 3 + t * 0.03f, g = end - 2.6f * (1 - go), q = 2.2f * go, x = cos(g) * q, z = sin(g) * q, y = mix(2.4f, 0.7f + 0.2f * sin(t * 0.09f + k), go);
            for (int pass = 0; pass < 2; pass++) {
                for (int i = 0; i <= 14; i++) { float f = i / 14f, gg = end - 2.6f * (1 - ease((t - 4 - (1 - f) * 8) / 12)), qq = 2.2f * ease((t - 4 - (1 - f) * 8) / 12); m.point(cos(gg) * qq, mix(2.4f, 0.7f, qq / 2.2f), sin(gg) * qq, (pass == 0 ? 0.55f : 0.14f) * f + 0.01f, alpha(pass == 0 ? DEEP : PALE, a * f * (1 - smooth((t - 18) / 8)))); }
                m.ribbon(pass == 0 ? LICK : RIBBON, false, 2, -t * 0.08f);
            }
            head(m, x, y, z, cos(g), sin(g), 0.27f * smooth((t - 3) / 5), 0.35f * sin(g), 1, -0.35f * cos(g), 1.5f, t, k, a * smooth((t - 4) / 4));
            flame(m, x, 0.02f, z, 0.75f * a * go, 0.2f, t, k + 6, a * go);
            float land = clamp((t - 14) / 12);
            if (land > 0 && land < 1) { m.wave(x, 0.08f, z, 0, 1, 0, 1.3f, land, PALE); for (int i = 0; i < 3; i++) flame(m, x + cos(i * TAU / 3) * 0.45f, 0, z + sin(i * TAU / 3) * 0.45f, 1.9f * (1 - land), 0.32f, t, i + k, 1 - land); }
            for (int i = 0; i <= 14; i++) { float f = i / 14f, gg = k * TAU / 3 + t * 0.03f + f * TAU / 3 * go * 0.92f; m.point(cos(gg) * 2.2f, 0.06f, sin(gg) * 2.2f, 0.2f * sin(PI * f) + 0.02f, alpha(MINT, a)); }
            m.blade(SOFT, false, 0, 0.5f, 0, 0, 0);
        }
        band(m, 0, 0.04f, 0, 1.6f, 2.85f, DEEP, a * 0.85f, false);
    }

    /** Soul Bind on the foe: three chains out of the ground hold it, a cuff turns round its chest, and its soul is being drawn out over its head. */
    private void bound(MagicMesh m, float t, float dur) {
        float in = ease(t / 5), left = 1 - smooth((t - dur + 8) / 8), beat = t < 44 ? 1 - clamp((t % 20) / 9) : 0;
        for (int k = 0; k < 3; k++) {
            float g = k * TAU / 3 + 0.5f, ax = cos(g) * 2.5f, az = sin(g) * 2.5f; int n = 0;
            for (int i = 0; i <= 14; i++) { float f = i / 14f * in, sag = sin(PI * f) * 0.2f * (1 - beat); X[n] = mix(ax, cos(g) * 0.45f, f); Y[n] = mix(0.12f, 1.1f, f) - sag + 0.05f * sin(t + f * 12) * beat; Z[n] = mix(az, sin(g) * 0.45f, f); n++; }
            chain(m, n, 2.0f, 12, NIGHT, TEAL, PALE, frac(t * 0.06f + k * 0.3f), 0.3f + 0.6f * beat, left);
            box(m, ax, 0.16f * in, az, 0.3f, 0, 0, 0, 0.16f * in, 0, 0, 0, 0.3f, NIGHT, DEEP, left); box(m, ax, 0.42f * in, az, 0.16f, 0, 0, 0, 0.12f * in, 0, 0, 0, 0.16f, DEEP, TEAL, left);
            flame(m, ax, 0.55f, az, (1.1f + 0.6f * beat) * in, 0.3f, t, k, left);
        }
        hoop(m, 0, 1.1f, 0, 0, 1, 0, mix(1.3f, 0.56f, in) - 0.06f * beat, 0.16f, 0.24f, t * 0.12f, 12, NIGHT, MINT, left);
        float up = ease((t - 2) / 16), strain = 0.07f * sin(t * 1.1f) * (0.4f + beat);
        soul(m, strain, 0.8f + 1.7f * up + 0.2f * beat, -strain, -1, 0.25f, 2.5f, 0.85f, 0.15f, left * smooth((t - 1) / 5), t);
        for (int i = -1; i < 2; i += 2) thread(m, i * 0.15f, 1.3f, 0, strain + i * 0.3f, 1.4f + 1.7f * up, -strain, 0, 1, 0, 0.36f, t, 4 + i, left * up);
        for (int i = 0; i < 2; i++) { float e = clamp((t - 20 * i - 20) / 10); if (e > 0 && e < 1) m.wave(0, 1.1f, 0, 0, 1, 0, 2.6f, e, PALE); }
        m.sign(SOFT, false, 0, 0.03f, 0, 0, 1, 0, 2.8f, 0, alpha(HOLLOW, 0.65f * in * left));
        square(m, 0, 0.06f, 0, 1.5f, t * 0.04f, 0.12f, alpha(TEAL, in * left));
    }

    /** Soul Harvest: the reaper's scythe sweeps one great circle round you and stays wheeling above, six empty soul lamps stand about you, and the edge of the reach (16 blocks) smoulders. */
    private void harvest(MagicMesh m, float t, float dur) {
        float left = 1 - smooth((t - dur + 16) / 16), a = smooth(t / 4) * left;
        float sweep = ease(t / 18), settle = smooth((t - 16) / 14), g = -2.4f + TAU * 1.0f * sweep + settle * 0.4f + Math.max(0, t - 30) * 0.035f;
        float q = mix(3.4f, 2.1f, settle), y = mix(1.7f, 2.9f, settle) + 0.12f * sin(t * 0.08f), x = cos(g) * q, z = sin(g) * q;
        PaintFigure.rest();
        if (left > 0.05f) SCYTHE.draw(m, x, y, z, mix(0.08f, 0.06f, settle) * smooth(t / 4 + 0.3f), (float) Math.atan2(-sin(g), cos(g)), mix(1.35f, 0.42f, settle), -99, 99, 0.1f, alpha(0xFFFFFFFF, left));
        float trail = 1 - smooth((t - 16) / 12) * 0.6f;
        for (int pass = 0; pass < 2; pass++) {
            for (int i = 0; i <= 28; i++) { float f = i / 28f, gg = g - 3.4f * (1 - f), qq = mix(q + 0.6f, q + 1.6f, f); m.point(cos(gg) * qq, mix(1.7f, 3.3f, settle), sin(gg) * qq, (pass == 0 ? 0.9f : 0.2f) * f * f + 0.01f, alpha(pass == 0 ? TEAL : WHITE, trail * f * a)); }
            m.blade(pass == 0 ? LICK : SOFT, false, 1, -t * 0.05f, 0, 0, 0);
        }
        m.sign(SOFT, false, 0, 0.03f, 0, 0, 1, 0, 4.4f, 0, alpha(HOLLOW, 0.55f * a));
        for (int o = 0; o < 3; o++) {                                                           // the reaper's mark: three hooked blades of light turning on the ground
            for (int i = 0; i <= 12; i++) { float f = i / 12f, gg = o * TAU / 3 - t * 0.05f + f * 2.2f, qq = 3.6f - 2.2f * f * f; m.point(cos(gg) * qq, 0.08f, sin(gg) * qq, 0.55f * sin(PI * (0.08f + 0.9f * f)) * (1 - f * 0.5f), alpha(o == 0 ? MINT : TEAL, a)); }
            m.blade(LICK, false, 1, 0, 0, 0, 0);
        }
        float e = clamp(t / 22);
        if (e < 1) { band(m, 0, 0.1f, 0, 16 * ease(e) - 2.2f, 16 * ease(e) + 0.4f, TEAL, (1 - e) * 0.95f, false); band(m, 0, 0.12f, 0, 16 * ease(e) - 0.4f, 16 * ease(e) + 0.3f, PALE, 1 - e, false); }
        for (int i = 0; i < 6; i++) {                                                           // six lamps: the first six souls
            float gg = i * TAU / 6 - t * 0.012f, on = smooth((t - 8 - i * 2) / 6) * left, lx = cos(gg) * 2.9f, lz = sin(gg) * 2.9f, ly = 0.9f + 0.14f * sin(t * 0.11f + i);
            if (on <= 0.03f) continue;
            for (int k = 0; k < 4; k++) box(m, lx + (k < 2 ? -0.11f : 0.11f), ly, lz + (k % 2 == 0 ? -0.11f : 0.11f), 0.018f, 0, 0, 0, 0.18f, 0, 0, 0, 0.018f, GILT, GOLD, on);
            for (int k = -1; k < 2; k += 2) box(m, lx, ly + k * 0.2f, lz, 0.14f, 0, 0, 0, 0.03f, 0, 0, 0, 0.14f, GILT, GOLD, on);
            box(m, lx, ly + 0.27f, lz, 0.06f, 0, 0, 0, 0.045f, 0, 0, 0, 0.06f, GILT, GOLD, on);
            box(m, lx, ly - 0.06f, lz, 0.075f, 0, 0.02f, 0, 0.09f, 0, -0.02f, 0, 0.075f, TEAL, PALE, on);
            flame(m, lx, ly - 0.15f, lz, 0.75f * on, 0.19f, t, i, on);
            flame(m, lx, 0, lz, 0.6f * on, 0.16f, t, i + 8, on * 0.8f);
        }
        for (int i = 0, n = m.some(30, 14); i < n; i++) {                                       // the edge of the reach
            float gg = TAU * i / n, on = smooth((t - 14) / 8) * left, pop = 0.6f + 0.4f * sin(t * 0.13f + i * 2.4f);
            flame(m, cos(gg) * 16, 0, sin(gg) * 16, 2.6f * pop * on, 0.65f, t, i, on);
        }
        for (int i = 0, n = m.some(14, 6); i < n; i++) {                                        // what is drawn in
            float e2 = frac(t * 0.014f + rnd(i, 3)), gg = TAU * rnd(i, 4) + e2 * 1.6f, qq = 2.4f + 13.6f * (1 - e2), px = cos(gg) * qq, pz = sin(gg) * qq, py = 0.4f + 2.2f * e2 * e2, on = a * smooth((t - 20) / 10) * sin(PI * e2);
            if (on < 0.05f) continue;
            for (int k = 0; k <= 6; k++) { float b = k / 6f, e3 = e2 - 0.09f * (1 - b), g3 = TAU * rnd(i, 4) + e3 * 1.6f, q3 = 2.4f + 13.6f * (1 - e3); m.point(cos(g3) * q3, 0.4f + 2.2f * e3 * e3, sin(g3) * q3, 0.3f * b + 0.01f, alpha(MINT, on * b)); }
            m.ribbon(LICK, false, 1, 0);
            flame(m, px, py - 0.2f, pz, 0.8f, 0.2f, t, i, on);
        }
    }

    /** Soul Ascension: under each of the three wisps a soul climbs inside a tall blocky column of light with its arms raised; at two seconds all three go off (6 blocks each). */
    private void ascension(MagicMesh m, float t, float dur) {
        float charge = clamp(t / 40), h = t - 40, after = clamp(h / (dur - 40)), in = smooth(t / 6);
        for (int k = 0; k < 3; k++) {
            float g = k * TAU / 3 + Math.min(t, 40) * 0.03f, x = cos(g) * 2.2f, z = sin(g) * 2.2f;
            if (h < 3) {
                float a = in * (1 - smooth(h / 3)), tall = 6.2f * ease(t / 16), spin = t * 0.06f + k;
                for (int o = 0; o < 2; o++) { float half = o == 0 ? 0.62f - 0.12f * charge : 0.3f + 0.1f * charge, turn = o == 0 ? spin : -spin * 1.7f; FlowSoft.ghost(m, x, tall / 2, z, half, tall / 2, half, cos(turn), sin(turn), o == 0 ? DEEP : TEAL, o == 0 ? TEAL : PALE, a * (o == 0 ? 0.3f : 0.34f + 0.3f * charge), tall * 0.3f, tall, 16); }
                for (int o = 0; o < 2; o++) {
                    for (int i = 0; i <= 12; i++) { float f = i / 12f, gg = o * PI + f * 7 + t * (0.12f + 0.2f * charge), qq = 0.85f - 0.3f * charge; m.point(x + cos(gg) * qq, 0.1f + tall * f, z + sin(gg) * qq, 0.14f * (0.3f + sin(PI * f)), alpha(o == 0 ? PALE : GOLD, a)); }
                    m.ribbon(SOFT, false, 0, 0.5f);
                }
                soul(m, x, 0.2f + 3.4f * charge * charge, z, cos(g), sin(g), 1.75f, ease(t / 25), 0, a * smooth(t / 10), t + k * 9);
                hoop(m, x, 2.6f + 3.4f * charge * charge, z, 0, 1, 0, 0.5f, 0.1f, 0.07f, t * 0.2f, 10, GILT, CREAM, a);
                hoop(m, x, 0.1f, z, 0, 1, 0, mix(2.4f, 0.7f, ease(frac(t / 13f))), 0.09f, 0.06f, t * 0.1f, 12, DEEP, PALE, a * charge);
                square(m, x, 0.05f, z, 1.0f, -t * 0.1f, 0.11f, alpha(TEAL, a));
            }
            if (h >= 0) {
                float e = ease(after * 1.5f), a = 1 - smooth((after - 0.4f) / 0.6f), tall = 7.5f * ease(after * 4);
                band(m, x, 0.1f + 0.02f * k, z, 6 * e - 1.3f, 6 * e + 0.2f, k == 1 ? MINT : TEAL, a, false);
                FlowSoft.ghost(m, x, tall / 2, z, 0.75f * a + 0.05f, tall / 2, 0.75f * a + 0.05f, cos(g), sin(g), DEEP, MINT, 0.7f * a, tall * 0.4f, tall, 16);
                for (int i = 0, n = m.some(9, 5); i < n; i++) { float gg = i * TAU / n + k; flame(m, x + cos(gg) * 3.8f * e, 0, z + sin(gg) * 3.8f * e, 1.9f * a, 0.4f * a, t, i + k * 4, a); }
                head(m, x, 1.6f + 5.8f * ease(after * 1.3f), z, cos(g), sin(g), 0.55f, 0, -1, 0, 3f, t, k, a);
                sparks(m, x, 1, z, 4.5f, after * 1.2f, m.some(12, 5), k + 3, WHITE, TEAL);
            }
        }
    }

    /** Soul Ward: six tall shields that bear a soul's face stand up round you, a lattice of pale light closes over your head, and its reach (8 blocks) runs along the ground. */
    private void ward(MagicMesh m, float t, float dur) {
        float left = 1 - smooth((t - dur + 9) / 9), a = smooth(t / 3) * left, close = ease((t - 7) / 12);
        for (int i = 0; i < 6; i++) {
            float g = i * TAU / 6 + 0.52f + 0.006f * t, up = ease((t - i * 0.8f) / 8), x = cos(g) * 2.4f, z = sin(g) * 2.4f;
            PaintFigure.rest();
            if (left > 0.05f && up > 0.02f) SHIELD.draw(m, x, -1.6f * (1 - up) + 0.06f * sin(t * 0.2f + i), z, 0.05f, PI / 2 - g, 0, Math.max(0, -0.05f), 99, 0.1f, alpha(0xFFFFFFFF, left));
            flame(m, cos(g) * 2.75f, 0, sin(g) * 2.75f, 0.9f * up * left, 0.2f, t, i, left);
            for (int k = 0; k <= 10; k++) { float f = k / 10f * close, q = 2.35f * cos(f * PI / 2), y = 1.45f + 2.2f * sin(f * PI / 2); m.point(cos(g) * q, y, sin(g) * q, 0.07f, alpha(PALE, a)); }
            m.ribbon(SOFT, false, 0, 0.5f);
            for (int row = 0; row <= 3; row++) for (int k = 0; k <= 3; k++) { float f = row / 3f * close, gg = g + k * TAU / 18, q = 2.35f * cos(f * PI / 2), y = 1.45f + 2.2f * sin(f * PI / 2); m.node(cos(gg) * q, y, sin(gg) * q, 0.5f, 0.5f, alpha(row % 2 == 0 ? TEAL : MINT, a * (0.07f + 0.17f * f + 0.25f * (1 - clamp((t - 19) / 6)) * f))); }
            m.net(SOFT, false, 4);
        }
        for (int k = 1; k < 3; k++) hoop(m, 0, 1.45f + 2.2f * sin(k * 0.4f * close * PI / 2 / 0.8f) * close, 0, 0, 1, 0, 2.35f * cos(k * 0.4f * PI / 2 / 0.8f * close), 0.06f, 0.06f, t * 0.05f, 18, DEEP, PALE, a * close);
        hoop(m, 0, 0.3f, 0, 0, 1, 0, 2.42f * ease(t / 8), 0.08f, 0.09f, -t * 0.03f, 24, GILT, CREAM, a * smooth((t - 8) / 6));
        head(m, 0, 3.75f, 0, cos(t * 0.12f), sin(t * 0.12f), 0.3f * close, 0, 1, 0, 0.9f, t, 2, a * close);
        float e = clamp(t / 18);
        if (e < 1) band(m, 0, 0.08f, 0, 8 * ease(e) - 0.9f, 8 * ease(e) + 0.2f, CREAM, 1 - e, false);
        band(m, 0, 0.05f, 0, 7.6f, 8.1f, GOLD, a * 0.55f * smooth((t - 10) / 8), false);
        band(m, 0, 0.04f, 0, 1.5f, 3.3f, DEEP, a * 0.65f, false);
    }

    /** Soul Mend: the broken pieces of a soul fly in from all sides and click together over your head, the dark is thrown out, and the whole soul rains light on everyone near. */
    private void mend(MagicMesh m, float t, float dur) {
        float left = 1 - smooth((t - dur + 9) / 9), a = smooth(t / 3) * left, whole = smooth((t - 12) / 5), fade = 1 - smooth((t - 30) / 10);
        for (int i = 0, n = m.some(26, 16); i < n && whole < 1; i++) {                          // the pieces: they land where the soul's limbs will be
            float u = 2.5f / 32, lx, ly; int part = i % 6;
            lx = part == 0 || part == 1 ? 0 : part == 2 ? -6 : part == 3 ? 6 : part == 4 ? -2 : 2; ly = part == 0 ? 28 : part == 1 ? 18 : part < 4 ? 18 : 6;
            float tx = (rnd(i, 1) - 0.5f) * 4 * u, ty = 2.7f + (ly + (rnd(i, 2) - 0.5f) * 10) * u, tz = (lx + (rnd(i, 3) - 0.5f) * 4) * u;
            float g = TAU * rnd(i, 4), far = 3.5f + 2 * rnd(i, 5), k = ease((t - 3 * rnd(i, 6)) / 12), x = mix(cos(g) * far, tx, k), y = mix(0.2f + 3 * rnd(i, 7), ty, k), z = mix(sin(g) * far, tz, k), s = 0.15f, sp = (1 - k) * 6 + i, c = cos(sp), sn = sin(sp);
            box(m, x, y, z, s * c, 0, s * sn, 0, s, 0, -s * sn, 0, s * c, TEAL, PALE, a * (1 - whole));
            if (k < 0.9f) thread(m, mix(cos(g) * far, tx, k * 0.4f), mix(0.2f + 3 * rnd(i, 7), ty, k * 0.4f), mix(sin(g) * far, tz, k * 0.4f), x, y, z, 0, 1, 0, 0.075f, t, i, a * (1 - whole) * 0.8f);
        }
        float tall = 9 * ease((t - 10) / 6);
        if (tall > 0.1f) FlowSoft.ghost(m, 0, 2.3f + tall / 2, 0, 0.85f, tall / 2, 0.85f, cos(t * 0.04f), sin(t * 0.04f), GILT, CREAM, 0.28f * fade * left, 2.3f + tall * 0.3f, 2.3f + tall, 16);
        soul(m, 0, 2.7f + 0.12f * sin(t * 0.15f), 0, -1, 0, 2.5f, 0.25f, 0, whole * fade * left, t);
        hoop(m, 0, 5.65f, 0, 0, 1, 0, 0.8f * whole, 0.14f, 0.09f, t * 0.12f, 14, GILT, CREAM, fade * left);
        for (int i = 0; i < 8; i++) { float g = i * TAU / 8 + t * 0.03f, q = whole * fade * left; for (int k = 0; k <= 4; k++) { float f = k / 4f; m.point(cos(g) * (1.0f + 1.6f * f), 4.3f + sin(g) * (1.0f + 1.6f * f), 0, 0.16f * (1 - f) + 0.01f, alpha(GOLD, q * (1 - f * 0.6f))); } m.ribbon(SOFT, false, 0, 0.5f); }
        for (int i = 0, n = m.some(10, 6); i < n; i++) {                                        // what harms is thrown out
            float e = clamp((t - 8 - (i % 3) * 2) / 18), g = i * TAU / n + 0.3f, q = 0.7f + 4.5f * ease(e), y = 1.1f + 1.0f * rnd(i, 8) + 0.6f * e, al = smooth(e * 6) * (1 - e);
            if (al < 0.04f) continue;
            float x = cos(g) * q, z = sin(g) * q, s = 0.11f;
            FlowSoft.puff(m, x, y, z, 0.28f, MURK, MURKLIT, al, i, t);
            box(m, x, y, z, s * cos(t * 0.3f), 0, s * sin(t * 0.3f), 0, s, 0, -s * sin(t * 0.3f), 0, s * cos(t * 0.3f), MURK, MURKLIT, al);
            thread(m, cos(g) * q * 0.45f, y - 0.2f, sin(g) * q * 0.45f, x, y, z, 0, 1, 0, 0.12f, t, i, al * 0.6f);
        }
        float e = clamp((t - 16) / 16);
        if (e > 0 && e < 1) { band(m, 0, 0.1f, 0, 8 * ease(e) - 1.4f, 8 * ease(e) + 0.2f, MINT, 1 - e, false); band(m, 0, 0.12f, 0, 8 * ease(e) - 0.4f, 8 * ease(e) + 0.1f, GOLD, 1 - e, false); }
        for (int i = 0, n = m.some(22, 10); i < n; i++) {                                       // the rain of small crosses of light
            float f = clamp((t - 17 - 6 * rnd(i, 9)) / 18), g = TAU * rnd(i, 10), q = 0.9f + 5.5f * rnd(i, 11) * ease(f * 2), y = 4.4f - 4.1f * f, al = smooth(f * 8) * (1 - smooth((f - 0.7f) / 0.3f)) * left, x = cos(g) * q, z = sin(g) * q;
            if (al < 0.04f) continue;
            int col = i % 3 == 0 ? CREAM : MINT; m.facing(x, y, z, V);
            patch(m, x, y, z, V[3] * 0.22f, 0, V[5] * 0.22f, V[6] * 0.07f, V[7] * 0.07f, V[8] * 0.07f, alpha(col, al)); patch(m, x, y, z, V[3] * 0.07f, 0, V[5] * 0.07f, V[6] * 0.22f, V[7] * 0.22f, V[8] * 0.22f, alpha(col, al));
        }
        for (int i = 0; i < 6; i++) { float g = i * TAU / 6 + t * 0.02f; flame(m, cos(g) * 1.8f, 0, sin(g) * 1.8f, 1.2f * a, 0.28f, t, i, a); }
        band(m, 0, 0.05f, 0, 0.9f, 2.4f, GOLD, a * 0.6f, false);
    }

    /** Imprint of Ideals: a great pale hand comes down out of a shaft of gold on the head and presses a seal into the soul; the seal stays, turning round the head, and the mind spins. */
    private void imprint(MagicMesh m, float t, float dur) {
        float left = 1 - smooth((t - dur + 9) / 9), down = ease(t / 6), lift = smooth((t - 28) / 14), hit = t - 6;
        float y = mix(mix(6f, 3.1f, down), 5.2f, lift), ha = smooth(t / 3) * (1 - lift);
        PaintFigure.rest();
        for (int f = 1; f <= 8; f++) PaintFigure.bend(f, 0.16f + 0.34f * smooth((t - 6) / 4) * (f % 2 == 1 ? 0.7f : 1), f % 2 == 1 ? (f - 4) * -0.05f : 0, 0);
        toward(m, 0, 0, 0, 1); float cx = V[1], cz = -V[0];                                         // the hand lies across the view, so that its fingers show
        if (ha > 0.04f) HOLY.draw(m, -cx * 0.9f, y, -cz * 0.9f, 0.135f, (float) Math.atan2(cx, cz), 0.3f, -99, 99, 0.1f, alpha(0xFFFFFFFF, ha));
        float tall = 6 * (1 - lift);
        if (tall > 0.1f) FlowSoft.ghost(m, -cx * 1.2f, y + 0.2f + tall / 2, -cz * 1.2f, 0.45f, tall / 2, 0.45f, cz, -cx, GOLD, CREAM, 0.6f * ha, y + tall * 0.3f, y + 0.2f + tall, 16);
        for (int i = 0; i < 6; i++) {
            float g = i * TAU / 6 + t * 0.05f;
            for (int k = 0; k <= 6; k++) { float f = k / 6f; m.point(-cx * 1.2f + cos(g) * (0.5f + 0.5f * f), y + 0.15f + 3.0f * f, -cz * 1.2f + sin(g) * (0.5f + 0.5f * f), 0.2f * (1 - f) + 0.01f, alpha(i % 2 == 0 ? GOLD : CREAM, ha * (1 - f))); }
            m.ribbon(LICK, false, 1, t * 0.06f);
        }
        float seal = smooth((t - 5) / 3) * left, stamp = 1 - ease(hit / 6), crown = smooth((t - 6) / 5) * left;
        if (crown > 0.03f) {                                                                    // the ideal that now hangs over the mind: a broad golden crown, seen from far off
            hoop(m, 0, 4.3f, 0, 0, 1, 0, 1.9f * ease((t - 6) / 8), 0.13f, 0.2f, t * 0.06f, 18, GILT, GOLD, crown);
            for (int i = 0; i < 8; i++) { float g = i * TAU / 8 + t * 0.06f, q = 1.9f * ease((t - 6) / 8); point3(m, cos(g) * q, 4.45f, sin(g) * q, cos(g) * 0.25f, 0.75f * crown, sin(g) * 0.25f, 0.16f, 0.7f, 0.2f, 1, 4, g, GILT, CREAM, crown); }
        }
        square(m, 0, 2.3f, 0, 1.35f + 1.2f * stamp, t * 0.05f, 0.11f, alpha(GOLD, seal));
        square(m, 0, 2.33f, 0, 1.35f + 1.2f * stamp, t * 0.05f + TAU / 8, 0.11f, alpha(CREAM, seal));
        hoop(m, 0, 1.75f, 0, 0, 1, 0, 0.8f + 1.4f * stamp, 0.1f, 0.18f, -t * 0.1f, 14, GILT, GOLD, seal);
        for (int i = 0; i < 6; i++) { float g = i * TAU / 6 - t * 0.09f, q = 1.6f + 0.7f * stamp; box(m, cos(g) * q, 1.9f + 0.2f * sin(t * 0.2f + i), sin(g) * q, 0.19f * cos(g), 0, 0.19f * sin(g), 0, 0.27f, 0, -0.05f * sin(g), 0, 0.05f * cos(g), GILT, CREAM, seal); }
        for (int i = 0; i < 3; i++) { float g = i * TAU / 3 + t * 0.32f; if (t > 9) head(m, cos(g) * 1.15f, 2.85f + 0.2f * sin(g * 2), sin(g) * 1.15f, -sin(g), cos(g), 0.19f, sin(g), 0, -cos(g), 1.3f, t, i, left * smooth((t - 9) / 5)); }
        if (hit > 0) {
            float e = clamp(hit / 14);
            m.wave(0, 2.2f, 0, 0, 1, 0, 3.4f, e, CREAM); m.wave(0, 0.1f, 0, 0, 1, 0, 3.6f, e, GOLD);
            sparks(m, 0, 2.1f, 0, 2.6f, clamp(hit / 18), m.some(20, 9), 8, WHITE, GOLD);
            for (int o = 0; o < 2; o++) square(m, 0, 0.06f + 0.01f * o, 0, 2.3f * ease(hit / 5), o * TAU / 8 - t * 0.03f, 0.17f, alpha(o == 0 ? GOLD : GILT, left));
            thread(m, 0, 2.3f, 0, 0, 0.3f, 0, 0, clamp(hit / 4), 0, 0.5f, t, 1, (1 - e) * left);
            for (int i = 0; i < 6; i++) { float g = i * TAU / 6 + 0.5f; flame(m, cos(g) * 1.9f, 0, sin(g) * 1.9f, 1.5f * left, 0.3f, t, i, left * (1 - e * 0.5f)); }
        }
        m.sign(SOFT, false, 0, 0.03f, 0, 0, 1, 0, 2.8f, 0, alpha(HOLLOW, 0.55f * seal));
    }

    /** Grimoire Tower Link: four grimoire towers break out of the ground, their open books pour light into one point over your head, and it comes down as judgement on all round you (6 blocks). */
    private void towers(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 10) / 10), a = smooth(t / 3) * left, sink = smooth((t - dur + 14) / 14), link = smooth((t - 2) / 4) * (1 - smooth((t - 30) / 12));
        float R = r * 0.9f, high = 3.95f, sky = 5.6f;
        for (int i = 0; i < 4; i++) {
            float g = i * TAU / 4 + TAU / 8, up = ease(t / 8 - i * 0.04f), x = cos(g) * R, z = sin(g) * R, y = -4.3f * (1 - up) - 4.3f * sink;
            PaintFigure.rest();
            if (up > 0.02f) SPIRE.draw(m, x, y, z, 0.066f, PI / 2 - g + PI, 0, 0, 99, 0.2f, 0xFFFFFFFF);
            PaintFigure.bend(1, 0, 0, 0.35f + 0.08f * sin(t * 0.4f + i)); PaintFigure.bend(2, 0, 0, -0.35f - 0.08f * sin(t * 0.4f + i));
            float by = high + 1.05f * up + 0.1f * sin(t * 0.15f + i);
            if (up > 0.5f && sink < 0.6f) TOME.draw(m, x * 0.93f, by, z * 0.93f, 0.042f, PI / 2 - g + PI, -0.55f, -99, 99, 0.1f, 0xFFFFFFFF);
            for (int pass = 0; pass < 2 && link > 0; pass++) {
                for (int k = 0; k <= 10; k++) { float f = k / 10f; m.point(x * 0.93f * (1 - f), mix(by + 0.2f, sky, f) + 0.6f * sin(PI * f), z * 0.93f * (1 - f), (pass == 0 ? 0.3f : 0.09f) * (0.7f + 0.3f * sin(t * 1.1f - f * 9)), alpha(pass == 0 ? TEAL : WHITE, link * (pass == 0 ? 0.8f : 1))); }
                m.ribbon(pass == 0 ? LICK : RIBBON, false, 3, -t * 0.12f);
            }
            for (int k = 0; k < 3; k++) { float f = frac(t / 18f + k / 3f), gg = g * 3 + k * 2 + t * 0.2f; patch(m, x * (0.93f - 0.93f * f * f), by + 0.4f + (sky - by) * f, z * (0.93f - 0.93f * f * f), 0.17f * cos(gg), 0.05f, 0.17f * sin(gg), 0, 0.22f, 0, alpha(CREAM, a * sin(PI * f))); }
            flame(m, x + cos(g) * 0.75f, 0, z + sin(g) * 0.75f, 1.3f * up * a, 0.3f, t, i, a);
        }
        float core = smooth((t - 3) / 4) * (1 - smooth((t - 26) / 12));
        head(m, 0, sky, 0, -1, 0, 0.55f * core, 0, 1, 0, 1.4f, t, 5, core);
        hoop(m, 0, sky, 0, 0.3f, 1, 0.2f, 1.2f * core, 0.1f, 0.1f, t * 0.16f, 18, GILT, CREAM, core);
        hoop(m, 0, sky, 0, -0.4f, 1, -0.3f, 1.55f * core, 0.07f, 0.07f, -t * 0.12f, 20, DEEP, PALE, core);
        float strike = t - 3;
        if (strike > 0) {
            float e = clamp(strike / 14), al = 1 - smooth((strike - 6) / 9);
            for (int i = 0; i < 8; i++) {                                                       // eight strokes: eight foes
                float g = i * TAU / 8 + 0.2f, q = r * (i % 2 == 0 ? 0.92f : 0.62f), x = cos(g) * q, z = sin(g) * q, f = ease(strike / 3);
                if (al <= 0) continue;
                for (int pass = 0; pass < 2; pass++) { for (int k = 0; k <= 8; k++) { float u = k / 8f * f, j = k == 0 || k == 8 ? 0 : (rnd(i * 9 + k, 2) - 0.5f) * 0.5f; m.point(x * u + j, mix(sky, 0.05f, u * u) + 0.9f * sin(PI * u), z * u - j, (pass == 0 ? 0.22f : 0.07f) * al, alpha(pass == 0 ? GOLD : WHITE, al)); } m.ribbon(SOFT, false, 0, 0.5f); }
                if (strike > 2) { flame(m, x, 0, z, 2.3f * al, 0.4f * al, t, i, al); square(m, x, 0.08f, z, 0.9f * ease((strike - 2) / 4), i + t * 0.1f, 0.09f, alpha(CREAM, al)); }
            }
            if (e < 1) { band(m, 0, 0.1f, 0, r * ease(e) - 1.2f, r * ease(e) + 0.15f, CREAM, 1 - e, false); sparks(m, 0, 0.6f, 0, r * 0.8f, e, m.some(20, 8), 6, WHITE, GOLD); }
        }
        band(m, 0, 0.05f, 0, r - 0.5f, r + 0.15f, GOLD, a * 0.85f, false);
        band(m, 0, 0.04f, 0, r * 0.45f, r * 0.55f, TEAL, a * 0.7f, false);
        m.sign(SOFT, false, 0, 0.03f, 0, 0, 1, 0, r * 1.15f, 0, alpha(HOLLOW, 0.45f * a));
    }

    // ------------------------------------------------------------------ hits: round the middle of a body, the ground one block lower
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        switch (spell) {
            case BOLT_ -> boltHit(m, t, dur, p);
            case RELEASE -> { if (p < 1) torn(m, t, dur, p); else release(m, t, dur, p); }
            case DRAIN -> drainHit(m, t, dur, p);
            default -> { return false; }
        }
        return true;
    }

    /** The flame bolt's hit: a huge hollow-eyed soul skull bursts up out of the blow in a crown of soul fire, and the foe's magicules stream off in small squares. */
    private void boltHit(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), a = 1 - smooth((e - 0.6f) / 0.4f), up = ease(t / 5), s = p / 1.4f;
        m.shell(FLAME, false, 0, 0, 0, (0.6f + 1.5f * ease(t / 6)) * s, t * 0.1f, alpha(DEEP, 1 - smooth(e * 1.6f)), MagicMesh.RIM);
        for (int i = 0, n = m.some(12, 7); i < n; i++) { float g = i * TAU / n, q = (0.6f + 1.7f * ease(t / 7)) * s; flame(m, cos(g) * q, -0.98f, sin(g) * q, (2.1f + 1.0f * (i % 2)) * s * up * a, 0.55f * s, t, i, a); }
        for (int o = 0; o < 3; o++) flame(m, 0.5f * cos(o * TAU / 3), -0.98f, 0.5f * sin(o * TAU / 3), (3.6f + o * 0.6f) * s * up * a, 0.65f * s, t, 30 + o, a);
        float hy = 1.0f + 1.6f * ease(e * 1.4f);
        head(m, 0, hy * s, 0, -1, 0.35f, 0.9f * s * ease(t / 4), 0, -1, 0, 2.4f * s, t, 2, a);
        for (int i = 0, n = m.some(16, 8); i < n; i++) { float f = clamp((t - 2 - (i % 4)) / 14f), g = i * 2.4f, q = (0.5f + 2.2f * ease(f)) * s, y = -0.2f + 2.8f * f * s, al = smooth(f * 7) * (1 - f); if (al > 0.04f) box(m, cos(g) * q, y, sin(g) * q, 0.14f * cos(t * 0.4f + i), 0, 0.14f * sin(t * 0.4f + i), 0, 0.14f, 0, -0.14f * sin(t * 0.4f + i), 0, 0.14f * cos(t * 0.4f + i), FROST, ICE, al); }
        band(m, 0, -0.9f, 0, 2.9f * s * ease(e * 2) - 0.8f, 2.9f * s * ease(e * 2) + 0.2f, TEAL, a, false);
        m.wave(0, -0.9f, 0, 0, 1, 0, 3.0f * s, e * 1.5f, PALE); sparks(m, 0, 0, 0, 2.8f * s, e * 1.4f, m.some(22, 9), 2, WHITE, TEAL);
    }

    /** Soul Release on one foe: its soul is knocked straight up out of its body, arms thrown high. */
    private void torn(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), a = 1 - smooth((e - 0.55f) / 0.45f), y = -0.7f + 2.6f * ease(e * 1.3f);
        soul(m, 0, y, 0, -1, 0.2f, 2.7f, ease(t / 4), 0, a * smooth(t / 2), t);
        for (int i = -1; i < 2; i++) thread(m, i * 0.2f, -0.1f, 0, i * 0.3f, y + 1.2f, 0, 0, 1, 0, 0.34f, t, 3 + i, a * (1 - e * 0.7f));
        for (int i = 0; i < 6; i++) { float g = i * TAU / 6; flame(m, cos(g) * 1.2f, -0.98f, sin(g) * 1.2f, 1.6f * a * ease(t / 3), 0.34f, t, i, a); }
        m.wave(0, -0.9f, 0, 0, 1, 0, 2.4f, e * 1.4f, PALE); sparks(m, 0, 0.2f, 0, 2f, e * 1.5f, m.some(12, 5), 9, WHITE, TEAL);
    }

    /** Soul Release: every soul in you bursts out at once: a double ring races to 8 blocks and a host of souls flies out over it and up. */
    private void release(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), left = 1 - smooth((e - 0.65f) / 0.35f), R = p * 2.3f, run = ease(t / 13), g0 = -0.95f;
        band(m, 0, g0 + 0.08f, 0, R * run - 1.9f, R * run + 0.3f, TEAL, left, false);
        band(m, 0, g0 + 0.1f, 0, R * run - 0.5f, R * run + 0.15f, PALE, left, false);
        band(m, 0, g0 + 0.06f, 0, R * run * 0.35f, R * run * 0.62f, DEEP, left * 0.9f, false);
        m.sign(SOFT, false, 0, g0 + 0.03f, 0, 0, 1, 0, R * run * 1.15f, 0, alpha(HOLLOW, 0.45f * left));
        for (int i = 0, n = m.some(10, 6); i < n; i++) {
            float g = i * TAU / n + 0.3f, k = ease((t - (i % 3)) / (dur - 8)), q = 2.6f + (R - 2.6f) * k, y = g0 - 0.2f + 3.6f * k * k * (i % 2 == 0 ? 1 : 0.45f), x = cos(g) * q, z = sin(g) * q, a = left * smooth((t - 3) / 6);
            soul(m, x, y, z, cos(g), sin(g), 2.3f, 0.4f + 0.6f * k, 0.5f * (1 - k), a, t + i * 5);
            thread(m, x * 0.45f, g0 + 0.3f, z * 0.45f, x * 0.92f, y + 0.9f, z * 0.92f, clamp(k - 0.25f), 0.95f, 0.4f, 0.17f, t, i, smooth((t - 4) / 4) * left * (1 - e) * 0.8f);
        }
        for (int i = 0, n = m.some(16, 9); i < n; i++) { float g = i * TAU / n, q = R * run; flame(m, cos(g) * q, g0, sin(g) * q, (1.8f + rnd(i, 4)) * left, 0.5f, t, i, left); }
        for (int i = 0; i < 6; i++) {                                                           // the column over you, open so your eyes stay free
            float g = i * TAU / 6 + t * 0.08f;
            for (int k = 0; k <= 10; k++) { float f = k / 10f, gg = g + f * 2.2f, q = 2.7f + 0.9f * f * f; m.point(cos(gg) * q, g0 + 7.0f * f * ease(t / 8), sin(gg) * q, 0.17f * (0.3f + sin(PI * f)), alpha(i % 2 == 0 ? TEAL : DEEP, smooth((t - 5) / 5) * (1 - smooth(e * 1.4f)) * (1 - f * 0.6f))); }
            m.ribbon(LICK, false, 2, -t * 0.1f + i * 0.13f);
        }
        hoop(m, 0, 4.4f + 1.2f * run, 0, 0, 1, 0, 1.2f + 2.4f * run, 0.14f, 0.1f, t * 0.06f, 24, GILT, CREAM, left);
        head(m, 0, 4.6f + 2.2f * run, 0, -1, 0, 0.9f * ease(t / 5), 0, -1, 0, 3f, t, 7, left);
        sparks(m, 0, 0.5f, 0, R * 0.55f, e * 1.3f, m.some(24, 10), 5, CREAM, TEAL);
    }

    /** Spirit Drain's hit: the soul is hauled halfway out of the body back toward you (-x), and what it gives up flies home as little hearts. */
    private void drainHit(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), a = 1 - smooth((e - 0.65f) / 0.35f), pull = ease(t / 9), s = p / 1.5f;
        m.shell(FLAME, false, 0, 0, 0, (0.6f + 1.6f * ease(t / 5)) * s, t * 0.1f, alpha(DEEP, 1 - smooth(e * 1.7f)), MagicMesh.RIM);
        soul(m, -1.7f * pull * s, -0.75f + 0.9f * pull, 0, 1, 0.4f, 2.9f * s, 0.9f, 0.9f * pull, a * smooth(t / 2), t);
        for (int i = 0; i < 3; i++) thread(m, 0.1f, -0.2f + 0.5f * i, (i - 1) * 0.3f, -4.2f * s, 0.8f + 0.6f * i, (i - 1) * 2.0f * s, clamp((e - 0.45f) * 1.8f), clamp(t / 7f), 0.6f, 0.34f, t, i, a);
        for (int i = 0, n = m.some(5, 3); i < n; i++) { float f = clamp((t - 3 - i * 1.6f) / 11), al = smooth(f * 6) * (1 - smooth((f - 0.7f) / 0.3f)); heart(m, -0.2f - 3.8f * ease(f) * s, 0.7f + 1.6f * f + 0.4f * (i % 2), (i - n / 2f) * 0.8f * s, 0.11f * s, al); }
        for (int i = 0, n = m.some(9, 6); i < n; i++) { float g = i * TAU / n + 0.3f; flame(m, cos(g) * 1.9f * s, -0.98f, sin(g) * 1.9f * s, 2.0f * a * ease(t / 4) * s, 0.45f * s, t, i, a); }
        head(m, 0.3f, (1.3f + 1.6f * ease(e * 1.5f)) * s, 0, -1, -0.3f, 0.5f * s * ease(t / 4), 0, -1, 0, 1.8f, t, 8, a);
        band(m, 0, -0.92f, 0, 2.6f * s * ease(e * 2) - 0.7f, 2.6f * s * ease(e * 2) + 0.2f, TEAL, a, false);
        m.wave(0, -0.9f, 0, 0, 1, 0, 2.8f * s, e * 1.6f, PALE); sparks(m, 0, 0, 0, 2.4f * s, e * 1.5f, m.some(18, 8), 3, WHITE, TEAL);
    }
}
