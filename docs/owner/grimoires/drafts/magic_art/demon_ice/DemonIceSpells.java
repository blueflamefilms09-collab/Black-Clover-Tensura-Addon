package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;
import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Demon Ice Magic, one drawing for every spell: black glassy ice with royal light under it, horns, teeth, claws and eyes that open. */
final class DemonIceSpells extends MagicArt {
    private static final String[] PAGES = {"demon_ice_strike", "demon_ice_shards", "demon_ice_lance", "demon_ice_wave", "demon_ice_soul", "demon_ice_shatter", "demon_ice_wall",
            "demon_ice_slide", "demon_ice_body", "demon_ice_blizzard", "demon_ice_zero", "demon_ice_winter", "demon_ice_fangs", "demon_ice_chains", "demon_ice_comet"};
    private static final int STRIKE = 0, SHARDS = 1, LANCE = 2, WAVE = 3, SOUL = 4, SHATTER = 5, WALL = 6, SLIDE = 7, BODY = 8, BLIZZARD = 9, ZERO = 10, WINTER = 11, FANGS = 12, CHAINS = 13, COMET = 14;
    private static final int BLACK = 0xFF02030A, INK = 0xFF0A1030, NAVY = 0xFF152258, ROYAL = 0xFF3A6AFF, ICE = 0xFF86B8FF, RIME = 0xFFDCEEFF, WHITE = 0xFFFFFFFF;

    private static final int KIT = NAMES.length - 1;
    private static final float[] E = new float[10];
    private static final PaintFigure HEAD = new PaintFigure("demon_ice_head", KIT), SPLINTER = new PaintFigure("demon_ice_splinter", KIT), SPEAR = new PaintFigure("demon_ice_lance", KIT),
            JAW = new PaintFigure("demon_ice_jaw", KIT), FANG = new PaintFigure("demon_ice_fang", KIT), HAND = new PaintFigure("demon_ice_hand", KIT), ROCK = new PaintFigure("demon_ice_comet", KIT),
            TREE = new PaintFigure("demon_ice_tree", KIT), HORN = new PaintFigure("demon_ice_horn", KIT);

    @Override String[] pages() { return PAGES; }

    // ------------------------------------------------------------------ shared pieces
    /** A figure whose front looks along dx, dy, dz. */
    private static void aim(PaintFigure f, MagicMesh m, float x, float y, float z, float size, float dx, float dy, float dz) {
        if (size < 0.002f) return;
        f.draw(m, x, y, z, size, (float) Math.atan2(dx, dz), -(float) Math.atan2(dy, Math.sqrt(dx * dx + dz * dz)), -99, 99, 0.1f, 0xFFFFFFFF);
    }
    /** A spike of black ice from its foot along d: firm black body, a royal edge of light, a pale point. */
    private static void thorn3(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float half, float left) {
        float l = len(dx, dy, dz);
        if (l < 0.05f || half < 0.01f || left < 0.03f) return;
        point3(m, x, y, z, dx, dy, dz, half, half * 0.9f, 0.3f, 0.7f, 4, x * 3 + z * 5, BLACK, 0xFF2C4CB4, left);
        m.point(x + dx * 0.45f, y + dy * 0.45f, z + dz * 0.45f, half * 0.2f, alpha(ROYAL, left)); m.point(x + dx * 0.75f, y + dy * 0.75f, z + dz * 0.75f, half * 0.24f, alpha(ICE, left)); m.point(x + dx * 1.03f, y + dy * 1.03f, z + dz * 1.03f, 0.008f, alpha(WHITE, left));
        m.ribbon(RIBBON, false, 0, 0.5f);
    }
    /** A jagged band of black frost from a to b, with a lit heart. */
    private static void wake(MagicMesh m, float ax, float ay, float az, float bx, float by, float bz, float wide, float wild, int salt, float left) {
        if (left < 0.03f || len(bx - ax, by - ay, bz - az) < 0.1f) return;
        for (int o = 0; o < 3; o++) {
            for (int i = 0; i <= 10; i++) {
                float f = i / 10f, k = i == 0 || i == 10 ? 0 : wild, u = (rnd(i, salt) - 0.5f) * k, v = (rnd(i, salt + 5) - 0.5f) * k, w = wide * (0.15f + 0.85f * f) * (0.7f + 0.6f * rnd(i, salt + 2)) * (i == 10 ? 0.4f : 1);
                int c = o == 0 ? BLACK : o == 1 ? NAVY : ICE;
                m.point(mix(ax, bx, f), mix(ay, by, f) + u, mix(az, bz, f) + v, w * (o == 0 ? 1 : o == 1 ? 0.55f : 0.14f), alpha(c, left * smooth(f * 2.5f) * (o == 0 ? 0.85f : 0.9f)));
            }
            m.ribbon(o == 2 ? RIBBON : STREAK, o == 2, o == 2 ? 1 : 0.7f, salt * 0.13f);
        }
    }
    /** Black frost on the ground: a dark sheet, a star of rime on it, cracks. */
    private static void frost(MagicMesh m, float x, float y, float z, float r, float turn, float left) {
        if (r < 0.05f || left < 0.03f) return;
        m.sign(SOFT, false, x, y + 0.02f, z, 0, 1, 0, r * 1.25f, 0, alpha(BLACK, left * 0.9f));
        m.sign(SIGIL_FROST, false, x, y + 0.04f, z, 0, 1, 0, r, turn, alpha(NAVY, left));
        m.sign(SIGIL_FROST, true, x, y + 0.06f, z, 0, 1, 0, r * 0.92f, turn, alpha(ROYAL, left * 0.55f));
        m.sign(CRACK, false, x, y + 0.05f, z, 0, 1, 0, r * 1.1f, turn * 2 + 1, alpha(BLACK, left));
    }
    /** A ring that runs out: black, with a white-blue edge. */
    private static void shock(MagicMesh m, float x, float y, float z, float r, float e) {
        if (e <= 0 || e >= 1) return;
        float o = ease(e), left = 1 - e * e; int n = Math.max(10, m.some(28, 10));
        for (int k = 0; k < 2; k++) {
            for (int i = 0; i <= n; i++) { float a = TAU * i / n, q = r * o * (k == 0 ? 0.93f : 1); m.point(x + cos(a) * q, y + 0.08f + k * 0.05f, z + sin(a) * q, r * (k == 0 ? 0.075f : 0.028f) * left + 0.015f, alpha(k == 0 ? BLACK : ICE, left)); }
            m.ribbon(RIBBON, false, 0, 0.5f);
        }
    }
    /** Lumps of black ice thrown out from a middle, falling. */
    private static void debris(MagicMesh m, float x, float y, float z, float reach, float e, int many, float size, int salt, float ground) {
        if (e <= 0 || e >= 1) return;
        for (int i = 0, n = m.some(many, many / 3); i < n; i++) {
            float a = i * 2.39996f + salt, up = 0.2f + 1.1f * rnd(i, salt), d = reach * (0.35f + 0.65f * rnd(i, salt + 1)) * ease(e), h = Math.max(ground, y + up * reach * e - 1.5f * reach * e * e), s = size * (0.5f + rnd(i, salt + 2)) * (1 - e * e * e);
            float px = x + cos(a) * d, pz = z + sin(a) * d, ax = cos(a + e * 5) * s, ay = sin(e * 7 + i) * s, az = sin(a + e * 5) * s;
            thorn3(m, px - ax, h - ay, pz - az, ax * 2.4f, ay * 2.4f, az * 2.4f, s * 0.55f, 1);
        }
    }
    /** Cold black mist, low and heavy. */
    private static void mist(MagicMesh m, float x, float y, float z, float r, float turn, float left) {
        if (r < 0.05f || left < 0.03f) return;
        m.sprite(CLOUD, false, x, y, z, r, turn, alpha(INK, left * 0.7f));
        m.sprite(CLOUD, false, x, y + r * 0.2f, z, r * 0.6f, -turn * 1.3f, alpha(0xFF6C8CD0, left * 0.5f));
    }
    /** The impact of black ice: a star of long thorns, a flash in it. {@code r} its reach. */
    private static void star3(MagicMesh m, float x, float y, float z, float r, float t, float dur, int salt) {
        float out = ease(t / 3.5f), left = 1 - smooth((t - dur * 0.55f) / (dur * 0.45f));
        if (left < 0.03f) return;
        m.light(x, y, z, r * (0.5f + 0.4f * clamp(t / 4)), ROYAL, (1 - clamp(t / 9)));
        for (int i = 0, n = m.some(14, 8); i < n; i++) {
            float a = way(i, n, 0), b = way(i, n, 1), c = way(i, n, 2), l = r * (0.65f + 0.6f * rnd(i, salt)) * out;
            thorn3(m, x + a * r * 0.12f, y + b * r * 0.12f, z + c * r * 0.12f, a * l, b * l, c * l, r * 0.12f * left, left);
        }
    }
    /** An eye that opens: a black rim round a pale iris with a slit, facing n (level). */
    private static void demonEye(MagicMesh m, float x, float y, float z, float nx, float nz, float wide, float open, float left) {
        if (open < 0.02f || left < 0.03f) return;
        float l = Math.max(1e-4f, len(nx, 0, nz)); nx /= l; nz /= l;
        float ax = -nz, az = nx;
        m.halo(x, y, z, wide, wide * 0.9f, alpha(ROYAL, left * 0.8f * open));
        for (int k = 0; k < 4; k++) {
            float w = wide * (k == 0 ? 0.64f : k == 1 ? 0.52f : k == 2 ? 0.2f : 0.055f), h = wide * (k == 0 ? 0.36f : k == 1 ? 0.25f : k == 2 ? 0.22f : 0.2f) * open, lift = 0.012f * (k + 1) * wide;
            int c = k == 0 || k == 3 ? BLACK : k == 1 ? RIME : ROYAL;
            for (int i = 0; i <= 8; i++) {
                float f = i / 4f - 1, s = 1 - f * f, tilt = k < 2 ? 0.1f * f * f * wide : 0, q = k < 2 ? (float) Math.pow(s, 0.8) : (float) Math.sqrt(s);
                for (int e = -1; e < 2; e += 2) m.node(x + ax * f * w + nx * lift, y + tilt + e * h * q, z + az * f * w + nz * lift, 0.5f, 0.5f, alpha(c, left));
            }
            m.net(SOFT, false, 2);
        }
    }

    /** One six-sided pane of the broken ward, standing across x: dark glass, a lit half, a black rim with a white line. */
    private static void hexPane(MagicMesh m, float x, float y, float z, float r, float roll, float tilt, float left) {
        if (r < 0.05f || left < 0.03f) return;
        float ct = cos(tilt), st = sin(tilt);
        for (int k = 0; k < 6; k++) { float a = TAU * (k == 2 ? 5 : k == 3 ? 2 : k == 4 ? 4 : k == 5 ? 3 : k) / 6 + roll, v = cos(a) * r, w = sin(a) * r; m.node(x + w * st, y + v, z + w * ct, 0.5f, 0.5f, alpha(v > 0 ? ROYAL : NAVY, left * 0.88f)); }
        m.net(SOFT, false, 2);
        for (int o = 0; o < 2; o++) {
            for (int k = 0; k <= 6; k++) { float a = TAU * k / 6 + roll, q = r * (o == 0 ? 1 : 0.8f), v = cos(a) * q, w = sin(a) * q; m.point(x + w * st - (o == 0 ? 0 : 0.03f), y + v, z + w * ct, o == 0 ? 0.11f : 0.04f, alpha(o == 0 ? BLACK : RIME, left)); }
            m.ribbon(RIBBON, false, 0, 0.5f);
        }
    }

    // ------------------------------------------------------------------ cast
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        PaintFigure.rest();                                                  // the pose is shared: never inherit another figure's
        switch (spell) {
            case STRIKE -> strike(m, t, dur, len);
            case SHARDS -> shards(m, t, dur, len);
            case LANCE -> lance(m, t, dur, len);
            case WAVE -> wave(m, t, dur, len);
            case SOUL -> soulReach(m, t, dur, len);
            case SLIDE -> slide(m, t, dur, len);
            case FANGS -> fangs(m, t, dur, len);
            case CHAINS -> chains(m, t, dur, len);
            default -> { return false; }
        }
        return true;
    }

    /** Demon Frost Strike: the frost skull of a horned beast tears out of the book, and black thorns rise under its path. */
    private static void strike(MagicMesh m, float t, float dur, float len) {
        float fly = clamp((t + 1) / (dur * 0.78f)), x = mix(1.6f, len, fly), gone = 1 - smooth((t - dur * 0.82f) / (dur * 0.18f));
        float open = span(t, -1, 1, 3, 7);                                    // the mouth of the dark at the book: a ring of thorns round it
        for (int i = 0, n = 10; i < n; i++) { float a = TAU * i / n + t * 0.12f, r0 = 0.5f + t * 0.12f; thorn3(m, 1.7f, sin(a) * r0, cos(a) * r0, -0.5f * open, sin(a) * 1.3f * open, cos(a) * 1.3f * open, 0.17f * open, open); }
        for (int k = 0; k < 3; k++) { float a = TAU * k / 3 + t * 0.9f; wake(m, Math.max(1.2f, x - 11), sin(a) * 0.5f, cos(a) * 0.7f, x - 0.6f, 1.3f * sin(PI * fly) + sin(a) * 0.35f, cos(a) * 0.5f, 0.55f, 0.8f, 11 + k, gone); }
        PaintFigure.rest(); PaintFigure.bend(1, 0.45f + 0.2f * sin(t), 0, 0);
        float high = 1.3f * sin(PI * fly);
        aim(HEAD, m, x, 0.15f + high, 0, 0.14f * smooth((t + 2) / 4) * gone, 1, 0, 0);
        m.halo(x + 0.6f, 0.15f + high, 0, 1.4f, 2.4f, alpha(ROYAL, 0.85f * gone));
        for (int side = -1; side < 2; side += 2) for (int k = 0; k < 2; k++) wake(m, Math.max(1.6f, x - 7), 0.5f + k * 0.9f, side * (3.0f - k * 1.0f), x - 0.5f, 0.3f, side * 1.3f, 0.45f, 0.35f, 90 + k + side, gone);   // ragged wings of frost that spread round the book
        for (int i = 0, n = m.some(18, 8); i < n; i++) {                       // the ground it passes freezes black
            float px = 2 + i * (len - 2) / n, born = (px - 1.6f) / Math.max(1, len - 1.6f) * dur * 0.78f, up = ease((t - born) / 3f) * gone, side = i % 2 == 0 ? 1 : -1, z = side * (1.1f + 0.9f * rnd(i, 4));
            if (up <= 0) continue;
            thorn3(m, px, -1.55f, z, 0.45f * up, (1.2f + 1.0f * rnd(i, 7)) * up, side * 0.6f * up, 0.3f * up, gone);
            if (i % 3 == 0) frost(m, px, -1.5f, 0, 1.2f * up, i, 0.75f * gone);
        }
    }

    /** Frost Shards: seven barbed splinters leave a fan of black frost. */
    private static void shards(MagicMesh m, float t, float dur, float len) {
        float fan = span(t, -1, 2, 13, 16);
        for (int o = 0; o < 2; o++) {
            for (int i = 0; i <= 14; i++) { float a = -1.25f + 2.5f * i / 14, r = 2.5f * (0.75f + 0.25f * ease(t / 4)); m.point(1.7f, cos(a) * r * 0.62f - 0.35f, sin(a) * r, (o == 0 ? 0.3f : 0.07f) * fan * sin(PI * (i + 0.6f) / 15.2f), alpha(o == 0 ? BLACK : ICE, fan)); }
            m.ribbon(RIBBON, false, 0, 0.5f);
        }
        for (int i = 0; i < 9; i++) { float a = -1.2f + 0.3f * i, r = 2.5f * (0.75f + 0.25f * ease(t / 4)), h = (i % 2 == 0 ? 1.1f : 0.65f) * fan; thorn3(m, 1.7f, cos(a) * r * 0.62f - 0.35f, sin(a) * r, 0.1f, cos(a) * h, sin(a) * h, 0.2f * fan, 1); }   // the icy bow they are loosed from
        float gone = 1 - smooth((t - dur * 0.8f) / (dur * 0.2f));
        for (int k = 0; k < 7; k++) {
            float off = (k - 3) * 0.12f, dy = Math.abs(off) * 0.5f, l = len(1, dy, off), dx = 1 / l, uy = dy / l, dz = off / l;
            float d = 1.9f + Math.max(0, t - 1.2f - (k % 2) * 0.5f) * len / (dur * 0.72f), x = d * dx, y = d * uy + (1 - clamp(d / 5)) * 0.15f, z = d * dz + (k - 3) * 0.3f * (1 - clamp(d / 6));
            float back = Math.max(1.3f, d - 8.5f);
            wake(m, back * dx, back * uy, back * dz, x - dx * 0.6f, y - uy * 0.6f, z - dz * 0.6f, 0.48f, 0.2f, 30 + k, gone * clamp((d - 2) / 3));
            aim(SPLINTER, m, x, y, z, 0.125f * gone, dx, uy, dz);
            m.halo(x, y, z, 0.5f, 0.6f, alpha(ROYAL, 0.6f * gone));
        }
    }

    /** Piercing Lance: a horned spear of black ice that is already at the far end, and the air cracked all along its way. */
    private static void lance(MagicMesh m, float t, float dur, float len) {
        float go = ease((t + 0.6f) / 3.5f), tip = Math.max(7.0f, len * go), left = 1 - smooth((t - dur * 0.55f) / (dur * 0.45f));
        for (int o = 0; o < 3; o++) {                                          // the shaft of dark it leaves
            for (int i = 0; i <= 8; i++) { float f = i / 8f, x = mix(1.3f, tip - 3, f); m.point(x, 0, 0, (o == 0 ? 0.8f : o == 1 ? 0.4f : 0.1f) * left * (0.35f + 0.65f * f), alpha(o == 0 ? BLACK : o == 1 ? ROYAL : WHITE, left * (o == 0 ? 0.75f : 0.9f))); }
            m.ribbon(o == 1 ? STREAK : RIBBON, false, 3, -t * 0.3f);
        }
        for (int k = 0, n = m.some(7, 4); k < n; k++) {                        // collars of thorns where it broke through
            float x = 2.4f + k * (len - 4) / n, age = t - (x / len) * 3, out = ease(age / 3), fade = left * (1 - smooth((age - 7) / 8));
            if (out <= 0 || x > tip) continue;
            float r = (1.75f + 0.35f * (k % 2)) * (0.45f + 0.55f * out);
            for (int i = 0; i < 6; i++) { float a = TAU * i / 6 + k * 0.6f; thorn3(m, x, sin(a) * r * 0.55f, cos(a) * r * 0.55f, -0.55f * out, sin(a) * r * 0.9f, cos(a) * r * 0.9f, 0.42f * fade, fade); }
            for (int i = 0; i <= 12; i++) { float a = TAU * i / 12 + k * 0.6f; m.point(x, sin(a) * r * 0.62f, cos(a) * r * 0.62f, 0.15f * fade, alpha(BLACK, fade)); }
            m.ribbon(RIBBON, false, 0, 0.5f);
            for (int i = 0; i <= 12; i++) { float a = TAU * i / 12 + k * 0.6f; m.point(x - 0.05f, sin(a) * r * 0.62f, cos(a) * r * 0.62f, 0.05f * fade, alpha(ICE, fade)); }
            m.ribbon(RIBBON, false, 0, 0.5f);
            if (k % 2 == 0) for (int i = 0; i < 3; i++) { float a = TAU * i / 3 + k; arc(m, x, sin(a) * 0.4f, cos(a) * 0.4f, x + 0.6f * (rnd(i + k, 2) - 0.5f), sin(a) * 1.9f * out, cos(a) * 1.9f * out, 4, 0.45f, 0.035f, k * 5 + i, 1, fade, BLACK, ICE, WHITE); }
        }
        aim(SPEAR, m, Math.max(6.2f, tip - 4.4f), 0, 0, 0.13f * smooth((t + 2) / 3) * (0.4f + 0.6f * left), 1, 0, 0);
        shock(m, len, -1.45f, 0, 2.5f, (t - 2.5f) / 10);
    }

    /** Frostbite Wave: a rolling crest of black ice fans out of the book, fangs hanging from its lip, thorns left behind it. */
    private static void wave(MagicMesh m, float t, float dur, float len) {
        float roll = ease(t / (dur * 0.5f)), R = mix(2.2f, len, roll), left = 1 - smooth((t - dur * 0.68f) / (dur * 0.32f)), high = (1.4f + 2.2f * roll) * left;
        float ground = -1.5f; int n = m.some(20, 10);
        for (int i = 0; i <= n; i++) {                                         // the frozen floor behind it
            float a = -1.15f + 2.3f * i / n;
            m.node(1.0f * cos(a), ground + 0.03f, 1.0f * sin(a), 0.5f, 0.5f, alpha(BLACK, 0.2f * left)); m.node((R - 0.5f) * cos(a), ground + 0.05f, (R - 0.5f) * sin(a), 0.5f, 0.5f, alpha(BLACK, 0.75f * left));
        }
        m.net(SOFT, false, 2);
        for (int band = 0; band < 3; band++) {                                 // the crest: a wall of water that froze as it curled
            for (int i = 0; i <= n; i++) {
                float a = -1.15f + 2.3f * i / n, end = sin(PI * (i + 0.5f) / (n + 1)), h = high * (0.45f + 0.55f * end) * (0.82f + 0.3f * rnd(i, 3) + 0.08f * sin(t * 0.9f + i));
                float r0 = R + (band == 0 ? -0.9f : band == 1 ? -0.15f : 0.35f), y0 = ground + h * (band == 0 ? 0 : band == 1 ? 0.72f : 1), r1 = R + (band == 0 ? -0.15f : band == 1 ? 0.35f : 0.95f), y1 = ground + h * (band == 0 ? 0.72f : band == 1 ? 1 : 0.7f);
                m.node(r0 * cos(a), y0, r0 * sin(a), 0.5f, 0.5f, alpha(band == 0 ? BLACK : band == 1 ? NAVY : ROYAL, left * 0.96f)); m.node(r1 * cos(a), y1, r1 * sin(a), 0.5f, 0.5f, alpha(band == 0 ? NAVY : band == 1 ? ROYAL : RIME, left * 0.96f));
            }
            m.net(SOFT, false, 2);
        }
        for (int i = 1; i < n; i++) {                                          // ridges of rime down its face, blades standing out of its back
            float a = -1.15f + 2.3f * i / n, end = sin(PI * (i + 0.5f) / (n + 1)), h = high * (0.45f + 0.55f * end) * (0.82f + 0.3f * rnd(i, 3) + 0.08f * sin(t * 0.9f + i)), c = cos(a), sn = sin(a);
            m.point((R - 0.98f) * c, ground, (R - 0.98f) * sn, 0.02f, alpha(ICE, left)); m.point((R - 0.24f) * c, ground + h * 0.73f, (R - 0.24f) * sn, 0.09f * left, alpha(RIME, left)); m.point((R + 0.34f) * c, ground + h * 1.02f, (R + 0.34f) * sn, 0.02f, alpha(WHITE, left));
            m.ribbon(RIBBON, false, 0, 0.5f);
            if (i % 2 == 0) thorn3(m, (R - 0.2f) * c, ground + h * 0.85f, (R - 0.2f) * sn, -0.3f * c * h * 0.3f, h * (0.45f + 0.3f * rnd(i, 12)), -0.3f * sn * h * 0.3f, 0.3f * left, left);
        }
        for (int i = 0; i < n; i++) {                                          // the fangs on its lip
            float a = -1.1f + 2.2f * (i + 0.5f) / n, end = sin(PI * (i + 1f) / (n + 1)), h = high * (0.45f + 0.55f * end) * (0.82f + 0.3f * rnd(i, 3)), r = R + 0.9f, l = (0.45f + 0.55f * rnd(i, 8)) * left;
            thorn3(m, r * cos(a), ground + h * 0.72f, r * sin(a), 0.65f * l * cos(a), -0.6f * l, 0.65f * l * sin(a), 0.16f * left, left);
        }
        for (int ring = 0; ring < 4; ring++) for (int i = 0, k = m.some(5 + ring * 2, 4); i < k; i++) {
            float r = 2.3f + ring * 1.75f, a = -1.05f + 2.1f * (i + 0.5f + 0.4f * (rnd(i, ring) - 0.5f)) / k, up = ease((R - r) / 1.2f) * (1 - smooth((t - dur * 0.8f - ring) / (dur * 0.16f))), h = (0.8f + 0.45f * ring + 0.6f * rnd(i + 9, ring)) * up;
            if (up <= 0 || r > R - 0.4f) continue;
            thorn3(m, r * cos(a), ground - 0.1f, r * sin(a), cos(a) * h * 0.55f, h, sin(a) * h * 0.55f, 0.26f * up, 1);
        }
        for (int i = 0, k = m.some(10, 5); i < k; i++) { float a = -1.2f + 2.4f * (i + 0.5f) / k; mist(m, (R + 1) * cos(a), ground + 0.3f, (R + 1) * sin(a), 0.9f * left * roll, i + t * 0.1f, 0.8f * left); }
        debris(m, 2.2f, -0.2f, 0, 3, t / (dur * 0.5f), 10, 0.14f, 5, ground);
    }

    /** Frozen Soul, the reaching: an eye opens over the book and a clawed arm of black frost goes out to take the soul. */
    private static void soulReach(MagicMesh m, float t, float dur, float len) {
        float f = ease(t / (dur * 0.8f)), left = 1 - smooth((t - dur * 0.82f) / (dur * 0.18f));
        demonEye(m, 1.7f, 1.35f, 0, -1, 0, 1.9f, smooth((t + 1) / 3), left);
        float hx = mix(2.0f, len - 0.9f, f), hz = sin(PI * f) * 2.7f, hy = sin(PI * f) * 1.7f, dx = len - 0.9f - 2, dz = cos(PI * f) * 2 * PI / 2;
        m.halo(hx + 0.8f, hy, hz, 1.0f, 2.0f, alpha(ROYAL, 0.8f * left));
        float curl = smooth((t - dur * 0.55f) / (dur * 0.25f));
        PaintFigure.rest();
        for (int i = 0; i < 4; i++) { PaintFigure.bend(1 + i * 2, 0.15f + curl * 0.65f, (i - 1.5f) * (0.22f - 0.2f * curl), 0); PaintFigure.bend(2 + i * 2, curl * 0.9f, 0, 0); }
        PaintFigure.bend(9, curl * 0.3f, -0.3f + curl * 0.7f, 0);
        aim(HAND, m, hx, hy, hz, 0.15f * (0.55f + 0.45f * f) * smooth((t + 2) / 4) * left, dx, 0, dz);
        for (int k = 0; k < 3; k++) {                                          // the arm behind it
            for (int i = 0; i <= 12; i++) { float g = f * i / 12f, x = mix(1.4f, hx - 1.0f, i / 12f); m.point(x, sin(PI * g) * 1.7f + sin(i * 0.9f - t + k * 2) * 0.2f, sin(PI * g) * 2.7f + cos(i * 0.9f - t + k * 2) * 0.2f, (k == 2 ? 0.1f : 0.48f) * (0.3f + 0.7f * i / 12f) * left, alpha(k == 0 ? BLACK : k == 1 ? NAVY : ICE, left * smooth(i / 4f))); }
            m.ribbon(k == 2 ? RIBBON : STREAK, false, 1.2f, -t * 0.2f);
        }
    }

    /** Glacier Slide: a road of black ice under the feet with two tall curved fins thrown up behind the skater. */
    private static void slide(MagicMesh m, float t, float dur, float len) {
        float go = ease(t / (dur * 0.22f)), head = Math.max(2.5f, len * go), left = 1 - smooth((t - dur * 0.6f) / (dur * 0.4f)), ground = -1.45f;
        for (int k = 0; k < 2; k++) {
            for (int i = 0; i <= 10; i++) { float x = head * i / 10f; m.node(x, ground + 0.03f + k * 0.02f, -(k == 0 ? 1.15f : 0.55f), 0.5f, 0.5f, alpha(k == 0 ? BLACK : ROYAL, left * (k == 0 ? 0.85f : 0.55f))); m.node(x, ground + 0.03f + k * 0.02f, k == 0 ? 1.15f : 0.55f, 0.5f, 0.5f, alpha(k == 0 ? BLACK : NAVY, left * (k == 0 ? 0.85f : 0.55f))); }
            m.net(SOFT, false, 2);
        }
        for (int side = -1; side < 2; side += 2) {
            for (int i = 0, n = m.some(9, 5); i <= n; i++) {                   // the fins, the tallest where he passed last
                float x = 0.6f + (head - 1.2f) * i / n, up = ease((go * len - x + 2.4f) / 2.5f) * (1 - smooth((t - dur * 0.55f - i * 0.6f) / (dur * 0.3f))), h = (0.9f + 1.5f * i / n + 0.3f * rnd(i, side + 3)) * up;
                thorn3(m, x, ground - 0.1f, side * 1.15f, -h * 0.55f, h, side * h * 0.45f, 0.27f * up, 1);
                thorn3(m, x + 0.7f, ground - 0.1f, side * 0.95f, -h * 0.25f, h * 0.45f, side * h * 0.2f, 0.16f * up, 1);
            }
            for (int o = 0; o < 2; o++) {                                      // the edge of the blade
                for (int i = 0; i <= 10; i++) { float x = head * i / 10f; m.point(x, ground + 0.1f + o * 0.05f, side * 1.2f, (o == 0 ? 0.14f : 0.05f) * left, alpha(o == 0 ? BLACK : RIME, left * smooth(i / 3f))); }
                m.ribbon(RIBBON, false, 0, 0.5f);
            }
            for (int i = 0, n = m.some(8, 4); i < n; i++) { float e = frac(rnd(i, side + 9) + t * 0.09f); m.streak(SPARK, true, head - e * 3.5f, ground + 0.2f + e * 2 - e * e * 1.6f, side * (1.2f + e * 1.6f), -0.6f, 0.1f, side * 0.25f, 0.08f, 0, alpha(RIME, left * (1 - e))); }
        }
        for (int i = 0; i < 6; i++) mist(m, head * (i + 0.5f) / 6f, ground + 0.25f, (i % 2 == 0 ? 0.9f : -0.9f), 0.8f * left, i + t * 0.1f, 0.6f * left * go);
    }

    /** Frost Fangs: a horned maw opens at the hand and spits three great fangs. */
    private static void fangs(MagicMesh m, float t, float dur, float len) {
        float maw = span(t, -2, 1.5f, dur * 0.5f, dur * 0.78f), gape = ease((t + 0.5f) / 3);
        PaintFigure.rest(); PaintFigure.bend(0, -0.55f * gape, 0, 0); PaintFigure.bend(1, 0.55f * gape, 0, 0);
        aim(JAW, m, 2.8f, -0.25f, 0, 0.115f * maw, 1, 0, 0);
        PaintFigure.rest();
        float gone = 1 - smooth((t - dur * 0.82f) / (dur * 0.18f));
        for (int k = 0; k < 3; k++) {
            float off = (k - 1) * 0.12f, l = len(1, Math.abs(off) * 0.5f, off), dx = 1 / l, uy = Math.abs(off) * 0.5f / l, dz = off / l;
            float d = 2.4f + Math.max(0, t - 2 - Math.abs(k - 1)) * len / (dur * 0.6f), x = d * dx, y = d * uy + (k == 1 ? 0.55f * (1 - clamp(d / 8)) : -0.1f), z = d * dz + (k - 1) * 2.0f * ease(d / 7);
            if (t < 2 + Math.abs(k - 1)) continue;
            float back = Math.max(2.2f, d - 5);
            wake(m, back * dx, y - (d - back) * uy, z, x - 1.3f, y, z, 0.6f, 0.6f, 50 + k, gone);
            aim(FANG, m, x, y, z, 0.165f * gone, dx, uy, dz);
            m.halo(x, y, z, 0.8f, 1.4f, alpha(ROYAL, 0.5f * gone));
        }
    }

    /** Frozen Chains: two chains of black ice lash round from both sides, coil the foe and lock on it under an open eye. */
    private static void chains(MagicMesh m, float t, float dur, float len) {
        float out = ease(t / 7f), left = 1 - smooth((t - dur + 7) / 7), cy = -0.25f;
        for (int side = -1; side < 2; side += 2) {
            int n = 14;
            for (int i = 0; i <= n; i++) { float f = out * i / n, bend = sin(PI * f); X[i] = mix(1.3f, len - 0.2f, f); Y[i] = mix(-0.1f, cy + side * 0.35f, f) + bend * (side > 0 ? 1.5f : 0.8f); Z[i] = side * (mix(1.5f, 0.95f, f) + bend * 2.6f); }
            for (int i = 0; i <= n; i++) m.point(X[i], Y[i], Z[i], 0.45f * sin(PI * (0.05f + 0.9f * i / n)), alpha(ROYAL, 0.45f * left)); m.ribbon(SOFT, false, 0, 0.5f);
            chain(m, n + 1, 2.7f, 20, BLACK, 0xFF3660E0, ICE, frac(t * 0.05f), 0.04f, left);
        }
        if (out > 0.92f) {
            float wrap = ease((t - 6) / 7f);
            for (int c = 0; c < 2; c++) {
                int n = 26;
                for (int i = 0; i <= n; i++) { float f = i / (float) n * wrap, a = f * TAU * 1.5f + c * PI + t * 0.03f, q = 1.0f - 0.14f * smooth((t - 12) / 5); X[i] = len + cos(a) * q; Z[i] = sin(a) * q; Y[i] = cy + (c == 0 ? -1.0f + 1.8f * f : 0.8f - 1.8f * f); }
                chain(m, n + 1, 2.0f, 18, BLACK, 0xFF3660E0, ICE, frac(t * 0.07f), 0.06f, left);
            }
            demonEye(m, len - 0.4f, cy + 2.7f, 0, -1, 0, 2.6f, smooth((t - 11) / 4), left);
            for (int i = 0; i < 9; i++) { float a = TAU * i / 9 + 0.3f, up = ease((t - 8 - i % 3) / 4f) * left, h = (1.7f + 1.3f * rnd(i, 61)) * up; thorn3(m, len + cos(a) * 1.45f, -1.55f, sin(a) * 1.45f, cos(a) * h * 0.5f, h, sin(a) * h * 0.5f, 0.34f * up, 1); }
            frost(m, len, -1.5f, 0, 1.9f * wrap, 0.5f, left);
            shock(m, len, -1.45f, 0, 2.6f, (t - 7) / 9f);
        }
    }

    // ------------------------------------------------------------------ zones
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        PaintFigure.rest();                                                  // the pose is shared: never inherit another figure's
        switch (spell) {
            case SOUL -> iceBlock(m, t, dur, r);
            case WALL -> wall(m, t, dur);
            case SLIDE -> floorEye(m, t, dur, r);
            case BLIZZARD -> blizzard(m, t, dur, r);
            case ZERO -> zero(m, t, dur, r);
            case WINTER -> winter(m, t, dur, r);
            case COMET -> comet(m, t, dur, r);
            default -> { return false; }
        }
        return true;
    }

    /** One see-through face of the block of ice. */
    private static void pane(MagicMesh m, float x0, float z0, float x1, float z1, float high, int low, int top) {
        m.node(x0, 0, z0, 0.5f, 0.5f, low); m.node(x1, 0, z1, 0.5f, 0.5f, low); m.node(x0 * 0.94f, high, z0 * 0.94f, 0.5f, 0.5f, top); m.node(x1 * 0.94f, high, z1 * 0.94f, 0.5f, 0.5f, top);
        m.net(SOFT, false, 2);
    }
    /** Frozen Soul: a tall block of ice shut round the foe, black at the edges, an eye on every side, the soul beating inside. */
    private static void iceBlock(MagicMesh m, float t, float dur, float r) {
        float up = ease(t / 4f), w = Math.max(1.3f, r * 1.05f), high = 3.2f * up, left = 1 - smooth((t - dur + 3) / 3);
        frost(m, 0, 0, 0, w * 2.6f * up, 0.3f, left);
        for (int k = 0; k < 3; k++) {                                          // the soul inside
            for (int i = 0; i <= 10; i++) { float f = i / 10f, a = f * 5 - t * 0.35f + k * 2.1f; m.point(cos(a) * w * 0.45f * sin(PI * f), 0.25f + f * high * 0.8f, sin(a) * w * 0.45f * sin(PI * f), 0.1f * sin(PI * (0.1f + 0.85f * f)) * up, alpha(k == 0 ? WHITE : ICE, left)); }
            m.ribbon(RIBBON, false, 0, 0.5f);
        }
        for (int k = 0; k < 4; k++) {
            float a = PI / 4 + k * PI / 2, b = a + PI / 2, x0 = cos(a) * w * 1.3f, z0 = sin(a) * w * 1.3f, x1 = cos(b) * w * 1.3f, z1 = sin(b) * w * 1.3f;
            float nx = cos(a + PI / 4), nz = sin(a + PI / 4); boolean near = nx * (m.eye(0) - nx * w) + nz * (m.eye(2) - nz * w) > 0;
            if (near) {
                pane(m, x0, z0, x1, z1, high, alpha(NAVY, 0.82f * left), alpha(ROYAL, 0.62f * left));
                for (int s = 0; s < 2; s++) { float f = 0.2f + 0.2f * s; m.point(mix(x0, x1, f) * 1.01f, high * (0.25f + 0.1f * s), mix(z0, z1, f) * 1.01f, 0.05f, alpha(RIME, 0)); m.point(mix(x0, x1, f + 0.28f) * 1.01f, high * (0.55f + 0.2f * s), mix(z0, z1, f + 0.28f) * 1.01f, 0.07f - 0.03f * s, alpha(WHITE, 0.8f * left)); m.point(mix(x0, x1, f + 0.42f) * 1.01f, high * (0.7f + 0.2f * s), mix(z0, z1, f + 0.42f) * 1.01f, 0.01f, alpha(RIME, 0)); m.ribbon(RIBBON, false, 0, 0.5f); }
            }
            m.node(x0 * 0.94f, high, z0 * 0.94f, 0.5f, 0.5f, alpha(ROYAL, 0.7f * left)); m.node(x1 * 0.94f, high, z1 * 0.94f, 0.5f, 0.5f, alpha(NAVY, 0.85f * left)); m.node(0, high + 1.35f * up, 0, 0.5f, 0.5f, alpha(RIME, 0.85f * left)); m.node(0, high + 1.35f * up, 0, 0.5f, 0.5f, alpha(RIME, 0.85f * left));
            m.net(SOFT, false, 2);                                             // its pointed cap
            m.point(x0 * 0.94f, high, z0 * 0.94f, 0.09f, alpha(BLACK, left)); m.point(0, high + 1.38f * up, 0, 0.03f, alpha(WHITE, left)); m.ribbon(RIBBON, false, 0, 0.5f);
            m.point(x0, 0, z0, 0.11f, alpha(BLACK, left)); m.point(x0 * 0.94f, high, z0 * 0.94f, 0.09f, alpha(BLACK, left)); m.ribbon(RIBBON, false, 0, 0.5f);
            m.point(x0 * 0.94f, high, z0 * 0.94f, 0.09f, alpha(BLACK, left)); m.point(x1 * 0.94f, high, z1 * 0.94f, 0.09f, alpha(BLACK, left)); m.ribbon(RIBBON, false, 0, 0.5f);
            thorn3(m, x0 * 0.9f, high * 0.94f, z0 * 0.9f, cos(a) * 0.55f * up, 0.95f * up, sin(a) * 0.55f * up, 0.2f * up, left);       // horns on its corners
            thorn3(m, x0, -0.1f, z0, cos(a) * 0.8f * up, 1.2f * up, sin(a) * 0.8f * up, 0.3f * up, left);
            thorn3(m, nx * w * 1.05f, -0.1f, nz * w * 1.05f, nx * 0.6f * up, 0.6f * up, nz * 0.6f * up, 0.2f * up, left);
            if (near) demonEye(m, nx * w * 0.98f, high * 0.72f, nz * w * 0.98f, nx, nz, w * 1.15f, smooth((t - 7) / 5) * (1 - 0.9f * span(t, 30, 32, 33, 35)), left);
        }
    }

    /** Glacier Wall (turned: +x is where the caster looks): the wall of blue ice is the game's own; horns, fangs, eyes and black veins make a face of it. */
    private static void wall(MagicMesh m, float t, float dur) {
        float left = 1 - smooth((t - dur + 10) / 10);
        for (int i = 0, n = m.some(12, 7); i < n; i++) {
            float z = -3.1f + 6.2f * (i + 0.5f) / n, up = ease((t - Math.abs(z)) / 4f) * left, side = i % 2 == 0 ? 1 : -1;
            for (int f = -1; f < 2; f += 2) {
                float h = (0.75f + 0.85f * rnd(i * 2 + f, 5)) * up;
                thorn3(m, f * 0.65f, -0.1f, z, f * h * 0.7f, h, side * 0.2f * h, 0.26f * up, 1);              // thorns torn up along its foot
                thorn3(m, f * 0.56f, 4.05f, z, f * 0.15f, -(0.55f + 0.4f * rnd(i + f, 9)) * up, 0, 0.19f * up, left);    // the upper teeth
                if (i % 2 == 0) thorn3(m, f * 0.5f, 4f, z + 0.25f, f * 0.3f, (0.5f + 0.6f * rnd(i, 11 + f)) * up, 0, 0.2f * up, left);
            }
        }
        for (int f = -1; f < 2; f += 2) {
            for (int k = 0; k < 6; k++) {                                        // black veins climbing its faces
                float z = -2.6f + k * 1.05f, grow = ease((t - 2 - k % 3 * 2) / 10f);
                for (int i = 0; i <= 6; i++) { float g = i / 6f * grow; m.point(f * 0.53f, g * 3.3f, z + (rnd(i + k * 7, 3 + f) - 0.5f) * 0.6f, 0.11f * (1 - i / 8f) * left, alpha(BLACK, 0.9f * left)); }
                m.ribbon(RIBBON, false, 0, 0.5f);
            }
            if (f * m.eye(0) < 0 && Math.abs(m.eye(0)) < 0.6f) continue;
            float open = smooth((t - 9) / 6) * (1 - 0.92f * span(t % 60, 40, 43, 44, 47));
            for (int s = -1; s < 2; s += 2) demonEye(m, f * 0.6f, 2.75f + 0.04f, s * 1.45f, f, 0, 1.75f, open, left);
            for (int s = -1; s < 2; s += 2) { m.point(f * 0.62f, 3.55f, s * 0.35f, 0.04f, alpha(BLACK, left * open)); m.point(f * 0.62f, 3.45f, s * 1.3f, 0.2f, alpha(BLACK, left * open)); m.point(f * 0.62f, 3.75f, s * 2.5f, 0.03f, alpha(BLACK, left * open)); m.ribbon(RIBBON, false, 0, 0.5f); }   // the heavy brow
        }
        for (int s = -1; s < 2; s += 2) {                                        // two great horns at the ends
            float up = ease((t - 4) / 8f) * left;
            HORN.draw(m, 0, 2.6f, s * 3.25f, 0.14f * up, s > 0 ? 0 : PI, 0, -99, 99, 0.1f, 0xFFFFFFFF);
            HORN.draw(m, 0, 0.4f, s * 3.2f, 0.095f * up, s > 0 ? 0 : PI, 0.25f, -99, 99, 0.1f, 0xFFFFFFFF);
        }
        shock(m, 0, 0, 0, 4.2f, t / 12f);
        for (int i = 0, n = m.some(8, 4); i < n; i++) mist(m, (i % 2 == 0 ? -1.1f : 1.1f), 0.2f, -2.8f + i * 0.8f, 0.9f * ease(t / 6f), i + t * 0.03f, 0.7f * left);
        debris(m, 0, 0.3f, 0, 3.2f, t / 16f, 12, 0.18f, 3, 0.05f);
    }

    /** Glacier Slide, the frost left behind: an eye in a black floor, ringed by hooked thorns that snap inward. */
    private static void floorEye(MagicMesh m, float t, float dur, float r) {
        float up = ease(t / 6f), left = 1 - smooth((t - dur + 8) / 8);
        frost(m, 0, 0, 0, r * 1.1f * up, t * 0.01f, left);
        float open = smooth((t - 4) / 7) * left, w = r * 0.62f;
        for (int k = 0; k < 4; k++) {                                            // the eye lies flat
            float wx = w * (k == 0 ? 1.15f : k == 1 ? 1 : k == 2 ? 0.42f : 0.11f), h = w * (k == 0 ? 0.66f : k == 1 ? 0.5f : k == 2 ? 0.43f : 0.4f) * open;
            int c = k == 0 || k == 3 ? BLACK : k == 1 ? ICE : ROYAL;
            for (int i = 0; i <= 8; i++) { float f = i / 4f - 1, q = (float) Math.pow(1 - f * f, k < 2 ? 0.8 : 0.5); for (int e = -1; e < 2; e += 2) m.node(e * h * q, 0.09f + k * 0.012f, f * wx, 0.5f, 0.5f, alpha(c, left)); }
            m.net(SOFT, false, 2);
        }
        for (int i = 0, n = m.some(11, 7); i < n; i++) {
            float a = TAU * i / n + 0.2f, snap = span(t % 20, 0, 3, 5, 9), h = (1.45f + 0.5f * rnd(i, 2)) * up * left, lean = -0.3f - 0.3f * snap;
            thorn3(m, cos(a) * r, -0.05f, sin(a) * r, cos(a) * lean * h, h, sin(a) * lean * h, 0.28f * up, left);
            thorn3(m, cos(a) * r * (1 + lean * 0.8f), h * 0.85f, sin(a) * r * (1 + lean * 0.8f), -cos(a) * h * 0.45f, -h * 0.15f, -sin(a) * h * 0.45f, 0.09f * up, left);
        }
        shock(m, 0, 0, 0, r * 1.3f, t / 10f);
    }

    /** Blizzard: a black funnel of snow and blades, and in it the head of a horned frost demon that howls. */
    private static void blizzard(MagicMesh m, float t, float dur, float r) {
        float up = ease(t / 14f), left = 1 - smooth((t - dur + 12) / 12);
        frost(m, 0, 0, 0, r * up, t * 0.006f, left);
        int n = m.some(24, 12);
        for (int band = 0; band < 5; band++) {                                   // the arms of the storm
            float a0 = band * TAU / 5 + t * 0.19f;
            for (int o = 0; o < 2; o++) {
                for (int i = 0; i <= n; i++) { float f = i / (float) n, a = a0 + f * 3.6f, q = r * (0.98f - 0.55f * f) * up; m.point(cos(a) * q, 0.15f + f * f * 9f * up, sin(a) * q, (o == 0 ? 1.25f : 0.28f) * sin(PI * (0.08f + 0.88f * f)), alpha(o == 0 ? (band % 2 == 0 ? INK : NAVY) : RIME, left * (o == 0 ? 0.62f : 0.6f) * smooth(f * 5))); }
                m.ribbon(o == 0 ? STREAK : RIBBON, false, 2, -t * 0.12f + band);
            }
        }
        for (int i = 0, k = m.some(70, 24); i < k; i++) {                         // snow, white and black, driven sideways
            float e = frac(rnd(i, 1) + t * 0.008f), q = r * (0.25f + 0.75f * rnd(i, 2)) * up, a = rnd(i, 3) * TAU + t * (0.14f + 0.1f * rnd(i, 4)) + e, y = 0.3f + 6 * rnd(i, 5) * rnd(i, 7) - e * 0.6f;
            m.streak(SOFT, false, cos(a) * q, y, sin(a) * q, sin(a) * 0.9f, 0.12f, -cos(a) * 0.9f, 0.07f, alpha(i % 3 == 0 ? BLACK : WHITE, 0), alpha(i % 3 == 0 ? BLACK : WHITE, left * 0.95f));
        }
        for (int i = 0, k = m.some(14, 7); i < k; i++) {                          // the blades it carries
            float a = TAU * i / k + t * (0.17f + 0.05f * (i % 3)), q = r * (0.35f + 0.55f * rnd(i, 9)) * up, y = 0.8f + 3.4f * rnd(i, 10) + 0.4f * sin(t * 0.2f + i);
            aim(SPLINTER, m, cos(a) * q, y, sin(a) * q, 0.14f * left * up, -sin(a), -0.15f, cos(a));
        }
        for (int i = 0, k = m.some(12, 7); i < k; i++) { float a = TAU * i / k + 0.2f, h = (1 + 1.2f * rnd(i, 14)) * ease((t - i % 4 * 3) / 10f) * left; thorn3(m, cos(a) * r * 0.93f, -0.1f, sin(a) * r * 0.93f, -sin(a) * h * 0.6f, h, cos(a) * h * 0.6f, 0.3f * Math.min(1, h), 1); }
        float howl = 0.35f + 0.3f * (0.5f + 0.5f * sin(t * 0.3f)) * smooth((t - 14) / 6), hs = 0.31f * ease((t - 6) / 12f) * left;
        PaintFigure.rest(); PaintFigure.bend(1, howl, 0, 0);
        HEAD.draw(m, 0, 6.8f + 0.25f * sin(t * 0.11f), 0, hs, -PI / 2, 0.18f, -99, 99, 0.1f, 0xFFFFFFFF);
        for (int s = -1; s < 2; s += 2) m.light(-4.3f * hs * 5, 7.4f + 0.25f * sin(t * 0.11f), s * 0.75f * hs * 5, 0.7f * hs * 5, ROYAL, smooth((t - 14) / 6) * left);
        for (int k = 0; k < 3; k++) {                                              // its breath
            for (int i = 0; i <= 8; i++) { float f = i / 8f; m.point(-2.6f - f * 2.6f, 5.6f - f * f * 5.2f, (k - 1) * f * 2.2f + sin(f * 7 - t * 0.6f + k) * 0.25f * f, 0.12f + 0.55f * f, alpha(k == 1 ? RIME : ICE, 0.75f * (1 - f) * left * smooth((t - 16) / 6))); }
            m.ribbon(STREAK, false, 1, -t * 0.18f);
        }
        for (int i = 0, k = m.some(9, 5); i < k; i++) { float a = TAU * i / k - t * 0.05f; mist(m, cos(a) * r * 0.8f * up, 0.6f, sin(a) * r * 0.8f * up, 1.5f, i + t * 0.05f, 0.65f * left * up); }
    }

    /** Absolute Zero: the air stops. Snow and blades hang dead still, jaws of ice stand round the ring, eyes open, and then all of it breaks. */
    private static void zero(MagicMesh m, float t, float dur, float r) {
        float shatter = clamp((t - dur * 0.83f) / (dur * 0.17f)), left = 1 - smooth((shatter - 0.6f) / 0.4f), snap = ease(t / 5f);
        frost(m, 0, 0, 0, r * ease(t / 7f), 0.2f, left);
        shock(m, 0, 0, 0, r * 1.05f, t / 11f);
        shock(m, 0, 1.0f, 0, r, (t - 2) / 12f);
        float blast = ease(shatter);
        for (int i = 0, k = m.some(46, 20); i < k; i++) {                          // frozen where it was: nothing here moves
            float a = i * 2.39996f, q = 3.2f + (r - 3.6f) * rnd(i, 1), y = 0.35f + 4.2f * rnd(i, 2) * rnd(i, 4), on = smooth((t - q * 0.45f) / 2) * left;
            float x = cos(a) * q * (1 + 0.45f * blast), z = sin(a) * q * (1 + 0.45f * blast);
            y += blast * (rnd(i, 6) - 0.3f) * 1.5f;
            PaintFigure.rest();
            if (i % 3 == 0) aim(SPLINTER, m, x, y, z, 0.055f * on, cos(a * 3), sin(a * 5) * 0.6f, sin(a * 3));
            else if (i % 3 == 1) { float s = (0.28f + 0.24f * rnd(i, 3)) * on; for (int j = 0; j < 3; j++) { float g = j * PI / 3, dx = -sin(a) * cos(g) * s, dz = cos(a) * cos(g) * s, dy = sin(g) * s; for (int o = 0; o < 2; o++) { m.point(x - dx, y - dy, z - dz, o == 0 ? 0.085f : 0.035f, alpha(o == 0 ? NAVY : WHITE, on)); m.point(x + dx, y + dy, z + dz, o == 0 ? 0.085f : 0.035f, alpha(o == 0 ? NAVY : WHITE, on)); m.ribbon(RIBBON, false, 0, 0.5f); } } }
            else thorn3(m, x, y, z, 0.05f, -0.55f * on, 0.03f, 0.1f * on, on);
        }
        for (int i = 0, k = m.some(14, 8); i < k; i++) {                            // the standing jaws
            float a = TAU * i / k + 0.11f, up = ease((t - 2 - i % 3) / 5f) * (1 - smooth(shatter / 0.35f)), h = (2.4f + 1.6f * rnd(i, 12)) * up;
            float x = cos(a) * r * 0.92f, z = sin(a) * r * 0.92f;
            thorn3(m, x, -0.15f, z, -cos(a) * h * 0.35f, h, -sin(a) * h * 0.35f, 0.55f * up, 1);
            thorn3(m, x * 1.06f, -0.15f, z * 1.06f, cos(a) * h * 0.15f - sin(a) * h * 0.3f, h * 0.55f, sin(a) * h * 0.15f + cos(a) * h * 0.3f, 0.32f * up, 1);
            if (shatter > 0) debris(m, x, 1.4f, z, 2.6f, shatter, 4, 0.3f, i, 0.1f);
        }
        float open = smooth((t - 10) / 7) * (1 - smooth(shatter / 0.3f));
        for (int k = 0; k < 4; k++) { float a = k * PI / 2; demonEye(m, cos(a) * r * 0.8f, 3.9f, sin(a) * r * 0.8f, -cos(a), -sin(a), 3.0f, open, 1); }
        if (shatter > 0) { shock(m, 0, 0.2f, 0, r * 1.15f, shatter); shock(m, 0, 2.0f, 0, r * 0.9f, shatter * 0.9f); }
    }

    /** Eternal Winter: a dead wood of black ice grows round, a crown of icicles closes the sky, and the snow never stops. */
    private static void winter(MagicMesh m, float t, float dur, float r) {
        float up = ease(t / 24f), left = 1 - smooth((t - dur + 20) / 20);
        frost(m, 0, 0, 0, r * ease(t / 14f), t * 0.002f, left * 0.85f);
        shock(m, 0, 0, 0, r, frac(t / 20f) * 0.999f);
        for (int i = 0; i < 8; i++) {
            float a = TAU * i / 8 + 0.35f, q = r * (i % 2 == 0 ? 0.82f : 0.6f), x = cos(a) * q, z = sin(a) * q, grow = ease((t - i * 1.6f) / 14f) * left;
            if (grow <= 0) continue;
            TREE.draw(m, x, -0.1f, z, 0.18f * (0.8f + 0.35f * rnd(i, 3)) * grow, a * 2.3f, 0, -99, 99, 0.1f, 0xFFFFFFFF);
            demonEye(m, x * 0.91f, 3.6f, z * 0.91f, -x, -z, 1.45f, smooth((t - 26 - i * 3) / 6) * (1 - 0.9f * span((t + i * 13) % 70, 50, 53, 54, 57)), left);
        }
        for (int i = 0, k = m.some(6, 4); i < k; i++) {                              // great stars of ice hang in a shut sky, each with its icicles
            float a = TAU * i / k + t * 0.004f, q = r * (0.45f + 0.25f * (i % 2)) * up, y = 9.2f + 0.8f * (i % 3), x = cos(a) * q, z = sin(a) * q;
            for (int j = 0; j < 4; j++) { float g = j * TAU / 4 + i + t * 0.01f, l = (j % 2 == 0 ? 2.4f : 1.5f) * up; thorn3(m, x, y + 0.3f, z, cos(g) * l, 0.35f, sin(g) * l, 0.34f * up, left); }
            thorn3(m, x, y, z, 0.3f, -4.4f * up, 0.2f, 0.75f * up, left);
            for (int j = 0; j < 3; j++) { float g = j * TAU / 3 + i; thorn3(m, x + cos(g) * 1.1f, y + 0.2f, z + sin(g) * 1.1f, cos(g) * 0.4f, -(1.6f + rnd(i + j, 5)) * up, sin(g) * 0.4f, 0.36f * up, left); }
        }
        for (int i = 0, k = m.some(70, 30); i < k; i++) {                           // the snow
            float e = frac(rnd(i, 1) + t * (0.008f + 0.006f * rnd(i, 4))), a = rnd(i, 2) * TAU, q = r * (float) Math.sqrt(rnd(i, 3)), y = 6.8f * (1 - e), x = cos(a) * q + sin(t * 0.05f + i) * 0.4f + e * 1.2f, z = sin(a) * q;
            float dx = x - m.eye(0), dz = z - m.eye(2); if (dx * dx + dz * dz < 6) continue;
            m.streak(SOFT, false, x, y, z, -0.1f, 0.28f, 0, i % 4 == 0 ? 0.09f : 0.065f, alpha(i % 4 == 0 ? BLACK : WHITE, left * up), alpha(i % 4 == 0 ? BLACK : WHITE, 0));
        }
        for (int i = 0, k = m.some(24, 14); i < k; i++) { float a = i * 2.39996f, q = 3 + (r - 3.5f) * rnd(i, 21), h = (0.5f + 1.1f * rnd(i, 22)) * ease((t - q * 1.2f) / 8f) * left; thorn3(m, cos(a) * q, -0.1f, sin(a) * q, (rnd(i, 23) - 0.5f) * h, h, (rnd(i, 24) - 0.5f) * h, 0.22f * Math.min(1, h), 1); }
        for (int i = 0, k = m.some(12, 6); i < k; i++) { float a = TAU * i / k + t * 0.01f, q = r * (0.45f + 0.4f * (i % 2)) * up; mist(m, cos(a) * q, 0.5f, sin(a) * q, 2.2f, i + t * 0.02f, 0.5f * left * up); }
    }

    /** Black Comet: a horned boulder of black ice comes down the sky onto a ring of teeth. */
    private static void comet(MagicMesh m, float t, float dur, float r) {
        float land = 20, fall = clamp(t / land), left = 1 - smooth((t - dur + 6) / 6), up = ease(t / 6f);
        frost(m, 0, 0, 0, r * up, t * 0.05f, left * 0.9f);
        int n = m.some(30, 16);
        for (int o = 0; o < 2; o++) {                                               // the mark: a ring that tightens as the rock comes
            float q = o == 0 ? r : r * (1 - 0.75f * fall);
            for (int i = 0; i <= n; i++) { float a = TAU * i / n; m.point(cos(a) * q, 0.12f + o * 0.04f, sin(a) * q, o == 0 ? 0.2f : 0.11f, alpha(o == 0 ? BLACK : ICE, left * up * (o == 0 ? 1 : 1 - smooth((t - land) / 3)))); }
            m.ribbon(RIBBON, false, 0, 0.5f);
        }
        for (int i = 0, k = m.some(16, 9); i < k; i++) { float a = TAU * i / k, h = (i % 2 == 0 ? 1.5f : 0.9f) * ease((t - i * 0.4f) / 5f) * left; thorn3(m, cos(a) * r, -0.05f, sin(a) * r, -cos(a) * h * 0.75f, h * 0.75f, -sin(a) * h * 0.75f, 0.27f * Math.min(1, h), 1); }
        if (t < land + 0.5f) {
            float k = 1 - (0.3f * fall + 0.7f * fall * fall), x = -5.5f * k, y = 1.2f + 9.5f * k, s = 0.17f * ease(t / 4f);
            wake(m, x - 3.8f, y + 9.5f, 0, x - 0.8f, y + 1.8f, 0, 2.1f, 0.6f, 70, smooth(t / 5f));                  // one broad black tail
            for (int s2 = -1; s2 < 2; s2 += 2) wake(m, x - 3.0f, y + 6.5f, s2 * 2.6f, x - 0.4f, y + 1.0f, s2 * 1.4f, 0.8f, 0.6f, 71 + s2, smooth(t / 5f));
            PaintFigure.rest(); PaintFigure.bend(0, t * 0.21f, t * 0.13f, t * 0.17f);
            ROCK.draw(m, x, y, 0, s, 0, 0, -99, 99, 0.1f, 0xFFFFFFFF);
            m.halo(x, y, 0, 2.4f, 3.6f, alpha(ROYAL, 0.8f * up));
            demonEye(m, x - 2.2f * ease(t / 4f), y - 0.1f, 0, -1, 0, 2.0f, smooth((t - 3) / 5), 1);
        }
    }

    // ------------------------------------------------------------------ bursts
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        PaintFigure.rest();                                                  // the pose is shared: never inherit another figure's
        float R = 2.5f * p, left = 1 - smooth((t - dur * 0.6f) / (dur * 0.4f));
        switch (spell) {
            case STRIKE -> {                                                     // the bite of the frost: a great black star, thorns torn up round it
                star3(m, 0, 0.1f, 0, Math.max(1.7f, R), t, dur, 3);
                thorns(m, t, dur, Math.max(1.4f, R * 0.75f), 9, 1.9f, 13);
                frost(m, 0, -1, 0, Math.max(1.8f, R) * ease(t / 4), 1, left);
                shock(m, 0, -0.9f, 0, Math.max(2.4f, R * 1.3f), t / (dur * 0.7f));
            }
            case SHARDS -> {                                                     // a splinter stuck fast: a great six-armed snowflake of black ice opens on the foe and breaks
                float out = ease(t / 3.5f), s = Math.max(1.5f, R) * 0.95f, fly = ease((t - dur * 0.6f) / (dur * 0.4f)), roll = 0.5f * (1 - out), cy = 0.45f;
                m.facing(0, cy, 0, E);                                          // it stands toward whoever looks
                for (int i = 0; i < 6; i++) {
                    float a = TAU * i / 6 + roll, ux = E[6] * cos(a) + E[3] * sin(a), uy = E[7] * cos(a) + E[4] * sin(a), uz = E[8] * cos(a) + E[5] * sin(a), from = s * 0.7f * fly, l = s * out;
                    thorn3(m, ux * from, cy + uy * from, uz * from, ux * l, uy * l, uz * l, 0.2f * s * left, left);
                    for (int k = 0; k < 2; k++) for (int q = -1; q < 2; q += 2) {
                        float at = from + l * (0.34f + 0.27f * k), b = a + q * 0.9f, bl = l * (0.42f - 0.12f * k), bx = E[6] * cos(b) + E[3] * sin(b), by = E[7] * cos(b) + E[4] * sin(b), bz = E[8] * cos(b) + E[5] * sin(b);
                        thorn3(m, ux * at, cy + uy * at, uz * at, bx * bl, by * bl, bz * bl, 0.11f * s * left, left);
                    }
                    float o = 0.24f * s * left;                                   // the white spine of the arm
                    m.point(E[0] * o, cy + E[1] * o, E[2] * o, 0.12f * left, alpha(WHITE, left)); m.point(ux * (from + l) + E[0] * o, cy + uy * (from + l) + E[1] * o, uz * (from + l) + E[2] * o, 0.02f, alpha(ICE, left));
                    m.ribbon(RIBBON, false, 0, 0.5f);
                }
                m.halo(0, cy, 0, s * 0.3f, s * 1.5f, alpha(ROYAL, 0.6f * left));
                for (int i = 0; i < 3; i++) { float a = TAU * i / 3 + p * 7; aim(SPLINTER, m, cos(a) * 0.35f - 0.3f, 0.3f * (i - 1), sin(a) * 0.35f, 0.07f * left * out, -cos(a), -0.3f * (i - 1), -sin(a)); }
                m.light(0, 0, 0, s * 0.7f, ROYAL, 1 - clamp(t / 6));
                shock(m, 0, -0.9f, 0, s * 1.5f, t / (dur * 0.7f));
                debris(m, 0, 0, 0, s, t / dur, 6, 0.1f, 2, -0.9f);
            }
            case LANCE -> {                                                      // the barrier it breaks: a ward of six-sided panes stands up, the lance goes through it, it flies apart
                float e = clamp((t - 3) / (dur - 3)), on = smooth((t + 1) / 2) * (1 - smooth((e - 0.6f) / 0.4f));
                for (int i = 0, n = 7; i < n; i++) {
                    float a = TAU * i / 6 + 0.5236f, d = i == 6 ? 0 : 1.55f, go = ease(e), q = d * (1 + 0.9f * go);
                    float x = (i == 6 ? 2.2f : (rnd(i, 4) - 0.3f) * 1.8f) * go, y = 0.45f + cos(a) * q - 1.4f * e * e, z = sin(a) * q, turn = (rnd(i, 7) - 0.5f) * 3 * go, size = i == 6 ? 0.9f * (1 - go) : 0.86f;
                    hexPane(m, x, Math.max(-0.6f, y), z, size, turn, (i % 2 == 0 ? 1 : -1) * 0.9f * go, on);
                }
                for (int i = 0; i < 6; i++) { float a = TAU * i / 6; arc(m, 0, 0.45f, 0, 0, 0.45f + cos(a) * 2.5f, sin(a) * 2.5f, 5, 0.4f, 0.05f, i * 7, ease((t - 1) / 3), 1 - smooth((t - 8) / 6), BLACK, ICE, WHITE); }
                aim(SPEAR, m, mix(-2.6f, 1.2f, ease(t / 3)), 0.45f, 0, 0.12f * (1 - smooth((t - dur * 0.65f) / (dur * 0.35f))), 1, 0, 0);
                star3(m, 0, 0.45f, 0, Math.max(1.4f, R * 0.55f), t - 2, dur - 2, 7);
                shock(m, 0, -0.95f, 0, 3, t / (dur * 0.7f));
                debris(m, 0, 0.3f, 0, 2.8f, (t - 3) / (dur - 3), 10, 0.13f, 6, -0.9f);
            }
            case SOUL -> {                                                       // the block cracks open and the pale soul tears upward
                for (int i = 0; i < 6; i++) { float a = TAU * i / 6; arc(m, 0, 0, 0, cos(a) * 1.3f, (rnd(i, 2) - 0.4f) * 2.2f, sin(a) * 1.3f, 6, 0.5f, 0.05f, i * 3, ease(t / 3), 1 - smooth((t - 6) / 5), BLACK, ICE, WHITE); }
                float e = clamp((t - 3) / (dur - 3));
                if (t > 2.5f) for (int i = 0, n = m.some(14, 7); i < n; i++) {       // cubes of ice
                    float a = i * 2.39996f, d = 0.5f + 2.6f * ease(e) * (0.5f + rnd(i, 3)), y = (rnd(i, 4) - 0.3f) * 1.6f + 2.4f * e * rnd(i, 5) - 2.8f * e * e, s = (0.11f + 0.16f * rnd(i, 6)) * (1 - e * e), c = cos(e * 6 + i), sn = sin(e * 6 + i);
                    box(m, cos(a) * d, Math.max(-0.9f, y), sin(a) * d, c * s, sn * s, 0, -sn * s, c * s, 0, 0, 0, s, i % 3 == 0 ? BLACK : INK, i % 3 == 0 ? NAVY : ICE, 1);
                }
                else for (int i = 0; i < 4; i++) { float a = PI / 4 + i * PI / 2; thorn3(m, cos(a) * 0.9f, -1, sin(a) * 0.9f, 0, 2.6f, 0, 0.22f, 1); }
                for (int k = 0; k < 3; k++) {
                    for (int i = 0; i <= 10; i++) { float f = i / 10f, a = f * 4 + t * 0.4f + k * 2.1f, q = 0.55f * sin(PI * f); m.point(cos(a) * q, -0.5f + f * 2.0f + e * 2.2f, sin(a) * q, 0.14f * sin(PI * (0.1f + 0.85f * f)) * left, alpha(k == 0 ? WHITE : ICE, left * smooth(t / 3))); }
                    m.ribbon(RIBBON, false, 0, 0.5f);
                }
                frost(m, 0, -1, 0, 2.0f, 0.3f, left);
                star3(m, 0, 0, 0, 1.9f, t - 2.5f, dur - 2.5f, 23);
                shock(m, 0, -0.9f, 0, 3.2f, (t - 2) / (dur * 0.65f));
                m.light(0, 0, 0, 1.8f, ROYAL, span(t, 1, 3, 5, 10));
            }
            case SHATTER -> {                                                    // a demon's hand comes down and closes: the frozen one breaks
                float come = ease(t / 6), grip = smooth((t - 3.5f) / 3), gone = 1 - smooth((t - 10) / 6);
                for (int side = -1; side < 2; side += 2) {
                    PaintFigure.rest(); PaintFigure.bend(0, 0, 0, side * PI / 2);
                    for (int i = 0; i < 4; i++) { float in = side * grip * 0.55f; PaintFigure.bend(1 + i * 2, 0, (i - 1.5f) * 0.7f * (1 - grip) + in, 0); PaintFigure.bend(2 + i * 2, 0, in * 1.3f, 0); }
                    float z = side * mix(6.2f, 3.0f, come) * p;
                    HAND.draw(m, 0, 0.35f, z, 0.155f * gone * p * smooth((t + 2) / 3), side > 0 ? PI : 0, 0, -99, 99, 0.1f, 0xFFFFFFFF);
                    m.halo(0, 0.35f, z - side * 1.4f * p, 1.0f, 2.2f * p, alpha(ROYAL, 0.8f * gone));
                    for (int k = 0; k < 3; k++) wake(m, 0, 0.35f + (k - 1) * 0.8f * p, z + side * 5.5f * p, 0, 0.35f + (k - 1) * 0.3f * p, z + side * 2.6f * p, 0.4f * p, 0.35f, 100 + k + side, gone);
                }
                if (t > 6) {
                    float e = (t - 6) / (dur - 6);
                    for (int i = 0, n = m.some(16, 8); i < n; i++) {                  // the statue, in blocks
                        float a = i * 2.39996f, d = 0.25f + 2.6f * ease(e) * (0.4f + rnd(i, 8)) * p, y = -0.8f + 1.8f * (i % 6) / 6f + 2.2f * e * rnd(i, 9) - 2.6f * e * e, s = (0.14f + 0.18f * rnd(i, 10)) * (1 - e * e) * p, c = cos(e * 7 + i), sn = sin(e * 7 + i);
                        box(m, cos(a) * d, Math.max(-0.9f, y), sin(a) * d, c * s, sn * s, 0, -sn * s, c * s, 0, 0, 0, s, NAVY, i % 3 == 0 ? WHITE : ICE, 1);
                    }
                    for (int i = 0, n = 9; i < n; i++) { float a = way(i, n, 0), b = way(i, n, 1), c = way(i, n, 2), o = ease(e * 2.5f); thorn3(m, a * o * p, b * o * p, c * o * p, a * 1.3f * p, b * 1.3f * p, c * 1.3f * p, 0.16f * (1 - e) * p, 1 - e); }
                    m.light(0, 0, 0, 2.0f * p, ROYAL, 1 - clamp(e * 2.5f));
                    frost(m, 0, -1, 0, 2.2f * p * ease(e * 3), 0.7f, left);
                    shock(m, 0, -0.9f, 0, 3.0f * p, e);
                }
            }
            case SLIDE -> {                                                      // the stop: a heel of ice thrown up in a fan
                for (int i = 0, n = m.some(14, 8); i < n; i++) { float a = TAU * i / n + 0.2f, o = ease((t - i % 3) / 4) * left, h = (1.2f + 1.1f * rnd(i, 3)) * o; thorn3(m, cos(a) * 1.3f, -1.05f, sin(a) * 1.3f, cos(a) * h, h * 0.9f, sin(a) * h, 0.34f * o, 1); }
                shock(m, 0, -0.9f, 0, 3.2f, t / (dur * 0.6f));
                debris(m, 0, -0.6f, 0, 2.8f, t / dur, 14, 0.15f, 7, -0.95f);
                for (int i = 0; i < 6; i++) { float a = TAU * i / 6; mist(m, cos(a) * 1.9f * ease(t / 6), -0.6f, sin(a) * 1.9f * ease(t / 6), 0.8f, i + t * 0.1f, 0.6f * left); }
            }
            case BODY -> body(m, t, dur);
            case ZERO -> {                                                       // a bloom of black ice: petals of blades from the floor, clear of the eyes
                float s = Math.max(0.9f, p);
                for (int ring = 0; ring < 2; ring++) for (int i = 0, n = m.some(10, 6); i < n; i++) {
                    float a = TAU * i / n + ring * 0.31f, o = ease((t - ring * 2) / 5) * left, q = (0.9f + ring * 0.55f) * s, h = (1.9f - ring * 0.7f) * s * o;
                    if (p > 1.2f) thorn3(m, cos(a) * q, -1.05f, sin(a) * q, cos(a) * h * (0.55f + 0.35f * ring), h * 0.26f, sin(a) * h * (0.55f + 0.35f * ring), 0.26f * o, 1);
                    else thorn3(m, cos(a) * q * 0.8f, -1.05f, sin(a) * q * 0.8f, cos(a) * h * (0.35f + 0.5f * ring), h, sin(a) * h * (0.35f + 0.5f * ring), 0.3f * s * o, 1);
                }
                shock(m, 0, -0.9f, 0, 3.2f * s, t / (dur * 0.6f));
                debris(m, 0, p > 1.2f ? -0.8f : -0.3f, 0, p > 1.2f ? 2.4f : 3.0f * s, t / dur, 14, p > 1.2f ? 0.1f : 0.17f * s, 9, -0.95f);
            }
            case FANGS -> {                                                      // the jaws shut on what the fang reached
                float shut = ease((t - 2) / 4), s = Math.max(0.75f, Math.min(1.3f, p)), gone = 1 - smooth((t - dur * 0.62f) / (dur * 0.38f));
                PaintFigure.rest(); PaintFigure.bend(0, -0.95f * (1 - shut) - 0.08f, 0, 0); PaintFigure.bend(1, 0.95f * (1 - shut) + 0.08f, 0, 0);
                JAW.draw(m, 0, 0.15f, 0, 0.19f * s * smooth((t + 2) / 3) * gone, PI / 2, 0, -99, 99, 0.1f, 0xFFFFFFFF);
                if (t > 5) { for (int i = 0; i < 7; i++) { float a = -PI / 2 + i * 0.52f; arc(m, 0, 0.15f, 0, 0, 0.15f + sin(a) * 2 * s, cos(a) * 2.2f * s * (i % 2 == 0 ? 1 : -1), 5, 0.3f, 0.04f, i * 9, ease((t - 5) / 3), gone, BLACK, ICE, WHITE); } }
                m.light(0, 0.15f, 0, 1.6f * s, ROYAL, span(t, 4, 6, 7, 13));
                debris(m, 0, 0.1f, 0, 2.4f * s, (t - 5) / (dur - 5), 10, 0.15f * s, 4, -0.95f);
                shock(m, 0, -0.9f, 0, 2.6f * s, (t - 5) / (dur * 0.6f));
            }
            case COMET -> {                                                      // the landing: a crown of black ice as wide as the blast
                float out = ease(t / 4);
                for (int ring = 0; ring < 3; ring++) for (int i = 0, n = m.some(7 + ring * 4, 5); i < n; i++) {
                    float a = TAU * i / n + ring * 0.4f, q = R * (0.18f + 0.32f * ring) * out, o = ease((t - ring) / 3) * left, h = (4.6f - ring * 1.15f) * (0.75f + 0.5f * rnd(i, ring)) * o * p / 1.67f;
                    thorn3(m, cos(a) * q, -1.15f, sin(a) * q, cos(a) * h * (0.15f + 0.28f * ring), h, sin(a) * h * (0.15f + 0.28f * ring), (0.6f - ring * 0.12f) * o, 1);
                }
                m.light(0, 0.3f, 0, R * 0.8f, ROYAL, 1 - clamp(t / 8));
                star3(m, 0, 0.4f, 0, R * 0.55f, t, 9, 11);
                shock(m, 0, -0.9f, 0, R * 1.35f, t / (dur * 0.7f));
                debris(m, 0, 0, 0, R, t / dur, 26, 0.3f, 12, -0.95f);
                for (int i = 0; i < 9; i++) { float a = TAU * i / 9; mist(m, cos(a) * R * 0.8f * ease(t / 8), -0.3f, sin(a) * R * 0.8f * ease(t / 8), 1.4f, i + t * 0.08f, 0.7f * left); }
                frost(m, 0, -1, 0, R * out, 2, left);
            }
            default -> { return false; }
        }
        return true;
    }

    /** Thorns torn out of the ground in a ring round a burst. */
    private static void thorns(MagicMesh m, float t, float dur, float r, int n, float high, int salt) {
        for (int i = 0, k = m.some(n, 6); i < k; i++) {
            float a = TAU * i / k + rnd(i, salt) * 0.5f, o = ease((t - i % 3) / 3.5f) * (1 - smooth((t - dur * 0.65f) / (dur * 0.35f))), h = high * (0.6f + 0.6f * rnd(i, salt + 1)) * o;
            thorn3(m, cos(a) * r, -1.1f, sin(a) * r, cos(a) * h * 0.45f, h, sin(a) * h * 0.45f, 0.26f * o, 1);
        }
    }

    /** Frost Body: ice climbs over you and breaks, leaving a crown of horns, blades at the shoulders, two ragged wings of ice and a barbed tail that coils round. */
    private static void body(MagicMesh m, float t, float dur) {
        float left = 1 - smooth((t - dur + 8) / 8), grow = ease((t - 7) / 8f), spin = t * 0.045f;
        if (t < 20) {
            float climb = ease(t / 8f), burst = smooth((t - 10) / 8f);
            for (int i = 0; i < 9; i++) {
                float a = TAU * i / 9, q = 0.62f + burst * 2.2f, h = (1.2f + 0.4f * rnd(i, 4)) * climb;
                thorn3(m, cos(a) * q, -1.05f + burst * rnd(i, 5), sin(a) * q, -cos(a) * 0.25f * (1 - burst) + cos(a) * burst, h, -sin(a) * 0.25f * (1 - burst) + sin(a) * burst, 0.27f * (1 - burst), 1 - burst);
            }
            shock(m, 0, -0.9f, 0, 2.8f, (t - 9) / 10f);
        }
        frost(m, 0, -1, 0, 1.5f * ease(t / 8), spin * 0.3f, left * 0.9f);
        for (int i = 0; i < 4; i++) {                                              // the crown of horns over your head
            float a = spin + i * PI / 2 + PI / 4;
            HORN.draw(m, cos(a) * 0.42f, 1.08f, sin(a) * 0.42f, (i % 2 == 0 ? 0.031f : 0.023f) * grow * left, (float) Math.atan2(cos(a), sin(a)), 0.45f, -99, 99, 0.1f, 0xFFFFFFFF);
        }
        for (int s = 0; s < 2; s++) {                                              // two wings of blades that wheel behind each other
            float a = -spin * 1.3f + s * PI, cx = cos(a) * 1.3f, cz = sin(a) * 1.3f, flap = 0.12f * sin(t * 0.18f);
            for (int k = 0; k < 5; k++) {
                float up = 1.15f - k * 0.34f + flap, l = (1.55f - 0.18f * k) * grow;
                thorn3(m, cx, 0.3f - k * 0.1f, cz, cos(a) * l * 0.75f, up * l * 0.75f, sin(a) * l * 0.75f, 0.13f * grow, left);
            }
            for (int o = 0; o < 2; o++) { m.point(cx, 0.3f, cz, o == 0 ? 0.11f : 0.035f, alpha(o == 0 ? BLACK : ICE, left * grow)); m.point(cx + cos(a) * 0.75f * grow, 0.3f + (0.95f + flap) * grow, cz + sin(a) * 0.75f * grow, o == 0 ? 0.08f : 0.025f, alpha(o == 0 ? BLACK : ICE, left * grow)); m.point(cx + cos(a) * 1.25f * grow, 0.3f + (1.35f + flap) * grow, sin(a) * 1.25f * grow + cz, 0.01f, alpha(BLACK, left)); m.ribbon(RIBBON, false, 0, 0.5f); }
        }
        for (int i = 0; i < 6; i++) {                                              // blades at the shoulders
            float a = spin * 2 + i * TAU / 6, y = 0.3f + 0.12f * sin(t * 0.14f + i * 2);
            aim(SPLINTER, m, cos(a) * 1.15f, y - 0.1f, sin(a) * 1.15f, 0.033f * grow * left, -sin(a), 0.1f, cos(a));
        }
        int n = m.some(22, 14);
        float tx = 0, ty = 0, tz = 0, px = 0, py = 0, pz = 0;
        for (int i = 0; i <= n; i++) {                                             // the tail
            float f = i / (float) n, a = spin * 2.4f - f * 7.2f, q = (0.5f + 0.75f * f) * grow, x = cos(a) * q, y = -0.05f - 0.8f * smooth(f * 1.3f) + 0.55f * smooth((f - 0.75f) * 4) + 0.08f * sin(t * 0.3f - f * 9), z = sin(a) * q;
            px = tx; py = ty; pz = tz; tx = x; ty = y; tz = z;
            m.point(x, y, z, (0.16f - 0.11f * f) * grow, alpha(BLACK, left));
        }
        m.ribbon(RIBBON, false, 0, 0.5f);
        for (int i = 1; i <= n; i += 2) { float f = i / (float) n, a = spin * 2.4f - f * 7.2f, q = (0.5f + 0.75f * f) * grow; thorn3(m, cos(a) * q, -0.05f - 0.8f * smooth(f * 1.3f) + 0.55f * smooth((f - 0.75f) * 4) + 0.08f * sin(t * 0.3f - f * 9), sin(a) * q, cos(a) * 0.14f, 0.3f * (1 - f * 0.5f) * grow, sin(a) * 0.14f, 0.065f * grow, left); }
        aim(SPLINTER, m, tx, ty, tz, 0.045f * grow * left, tx - px, ty - py, tz - pz);
        for (int i = 0, k = m.some(10, 5); i < k; i++) { float e = frac(rnd(i, 1) + t * 0.025f), a = rnd(i, 2) * TAU + spin; m.sprite(SPARK, true, cos(a) * 0.9f, -1 + e * 2.2f, sin(a) * 0.9f, 0.09f * (1 - e) * grow, e * 3, alpha(RIME, left)); }
    }
}
