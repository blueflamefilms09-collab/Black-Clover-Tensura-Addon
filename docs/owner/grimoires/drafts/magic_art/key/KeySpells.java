package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;
import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Key Magic, a drawing for every spell: keys of antique gold each with its own bow, keyholes of cyan light in the air, doors, locks that turn and spring. */
final class KeySpells extends MagicArt {
    private static final String[] PAGES = {"key_strike", "skeleton_keys", "janus_baptism", "keyhole_prison", "door_step", "master_key", "bolted_door", "unlock",
            "locked_domain", "key_armory", "janus_abigail", "doom_s_gate", "gate_of_keys", "key_guard", "lock_pick"};
    private static final int STRIKE = 0, SKELETON = 1, BAPTISM = 2, PRISON = 3, STEP = 4, MASTER = 5, BOLTED = 6, UNLOCK = 7, DOMAIN = 8, ARMORY = 9, ABIGAIL = 10, DOOM = 11, GATE = 12, GUARD = 13, PICK = 14;
    private static final int KIT = NAMES.length - 1;
    private static final PaintFigure SPIKE = new PaintFigure("key_spike", KIT), SKULL = new PaintFigure("key_skull", KIT), JANUS = new PaintFigure("key_janus", KIT), GREAT = new PaintFigure("key_master", KIT),
            SPEAR = new PaintFigure("key_spear", KIT), PICKF = new PaintFigure("key_pick", KIT), DOOR = new PaintFigure("key_door", KIT), GATEF = new PaintFigure("key_doom", KIT), VAULT = new PaintFigure("key_vault", KIT),
            WALL = new PaintFigure("key_wall", KIT), LOCK = new PaintFigure("key_lock", KIT), PLUG = new PaintFigure("key_plug", KIT), PINS = new PaintFigure("key_pins", KIT), BOOK = new PaintFigure("key_book", KIT),
            STONEBOOK = new PaintFigure("key_bookstone", KIT), MASK = new PaintFigure("key_mask", KIT);
    private static final int GOLD0 = 0xFFB06E10, GOLD1 = 0xFFFFD050, AMBER = 0xFFFFC440, GLINT = 0xFFFFF8D0, CYAN = 0xFF38F0E0, AQUA = 0xFFA8FFF6, DEEP = 0xFF0C6C88, WHITE = 0xFFFFFFFF, BLACK = 0xFF04060C,
            ABYSS = 0xFF081420, VIOLET = 0xFF8C3CE8, LILAC = 0xFFD8B8FF, PLUM = 0xFF24083E, ROSE = 0xFFFF4A9C, BONE = 0xFFEDE2C4, BONED = 0xFF6E5E46, STEEL = 0xFFBCC8DA, STEELD = 0xFF3A4456,
            STONE = 0xFF8E9298, STONED = 0xFF3C3E46, GREEN = 0xFF7CF08A;
    private static final float TAU = PI * 2;
    private static final float[] EYE = new float[10];
    @Override String[] pages() { return PAGES; }

    // ------------------------------------------------------------------ shared pieces
    /** A figure whose front looks along d, its own origin at x y z, {@code s} blocks a unit, turned {@code roll} round its front. */
    private static void fig(MagicMesh m, PaintFigure f, float x, float y, float z, float dx, float dy, float dz, float s, float roll, float left) {
        if (s < 0.004f || left < 0.04f) return;
        float l = Math.max(1e-4f, len(dx, dy, dz));
        PaintFigure.rest(); PaintFigure.bend(0, 0, 0, roll);
        f.draw(m, x, y, z, s, (float) Math.atan2(dx, dz), (float) -Math.asin(Math.max(-1, Math.min(1, dy / l))), -999, 999, 0.1f, alpha(WHITE, left));
    }
    /** A key with its point at x y z, {@code long_} blocks long, pointing along d. {@code tip} and {@code all}: how far its point lies before its middle and its whole length, in its own units. */
    private static void key(MagicMesh m, PaintFigure f, float tip, float all, float x, float y, float z, float dx, float dy, float dz, float long_, float roll, float left) {
        float l = Math.max(1e-4f, len(dx, dy, dz)), s = long_ / all, back = tip * s / l;
        fig(m, f, x - dx * back, y - dy * back, z - dz * back, dx, dy, dz, s, roll, left);
    }
    private static void spike(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float l, float roll, float left) { key(m, SPIKE, 24.5f, 45, x, y, z, dx, dy, dz, l, roll, left); }
    private static void skull(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float l, float roll, float left) { key(m, SKULL, 19, 36, x, y, z, dx, dy, dz, l, roll, left); }
    private static void janus(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float l, float roll, float left) { key(m, JANUS, 20.5f, 38, x, y, z, dx, dy, dz, l, roll, left); }
    private static void great(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float l, float roll, float left) { key(m, GREAT, 24.4f, 54, x, y, z, dx, dy, dz, l, roll, left); }
    private static void spear(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float l, float roll, float left) { key(m, SPEAR, 30, 52, x, y, z, dx, dy, dz, l, roll, left); }

    /** A keyhole of light in the air, seen along n: a broad edge, a white inner line and its heart. {@code h} about half its height. */
    private static void hole(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float h, float turn, int glow, int heart, float on) {
        if (h < 0.03f || on < 0.04f) return; axes(nx, ny, nz); float ux = -F[1] * F[0], uy = 1 - F[1] * F[1], uz = -F[1] * F[2], k = len(ux, uy, uz); if (k < 0.05f) { ux = F[3]; uy = F[4]; uz = F[5]; k = 1; } ux /= k; uy /= k; uz /= k;
        float sx = F[1] * uz - F[2] * uy, sy = F[2] * ux - F[0] * uz, sz = F[0] * uy - F[1] * ux, c = cos(turn), s = sin(turn), ax = ux * c + sx * s, ay = uy * c + sy * s, az = uz * c + sz * s, bx = sx * c - ux * s, by = sy * c - uy * s, bz = sz * c - uz * s;
        m.halo(x, y, z, -0.05f * h, 1.1f * h, alpha(glow, 0.3f * on));
        for (int o = 0; o < 2; o++) {
            float r = o == 0 ? 1 : 0.74f;
            for (int i = 0; i <= 12; i++) { float a, b; if (i < 10) { float g = -2.62f + i * 5.24f / 9; a = 0.42f + 0.40f * cos(g); b = 0.40f * sin(g); } else { a = i == 12 ? 0.07f : -0.95f; b = i == 10 ? 0.34f : i == 11 ? -0.34f : -0.20f; } float ca = a > 0 ? 0.42f : -0.4f; a = ca + (a - ca) * r; b *= r; m.point(x + (ax * a + bx * b) * h, y + (ay * a + by * b) * h, z + (az * a + bz * b) * h, h * (o == 0 ? 0.17f : 0.07f), alpha(o == 0 ? glow : blend(glow, WHITE, 0.55f), on * (o == 0 ? 0.9f : 1))); }
            m.ribbon(RIBBON, o == 1, 0, 0.5f);
        }
        for (int i = 0; i < 4; i++) { float a = i == 0 ? 0.72f : i == 1 ? 0.42f : i == 2 ? 0.05f : -0.92f; m.point(x + ax * a * h, y + ay * a * h, z + az * a * h, h * (i == 0 ? 0.20f : i == 1 ? 0.34f : i == 2 ? 0.17f : 0.30f), alpha(heart, 0.9f * on)); } m.ribbon(SOFT, false, 0, 0.5f);
    }
    /** A golden bar bent to a ring, firm, round n. */
    private static void gold(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float r, float bar, float turn, float left) {
        hoop(m, x, y, z, nx, ny, nz, r, bar, bar * 0.8f, turn, 24, GOLD0, GOLD1, left);
    }
    /** A flat band of light round the upright axis or any other: a dark under it, so it reads by day. */
    private static void band(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float r, float wide, int body, float left) {
        if (r < 0.05f || left < 0.04f) return; axes(nx, ny, nz); int n = Math.max(10, m.some(28, 10));
        for (int o = 0; o < 2; o++) {
            for (int i = 0; i <= n; i++) { float a = TAU * i / n, c = cos(a) * r, s = sin(a) * r; m.point(x + F[3] * c + F[6] * s, y + F[4] * c + F[7] * s, z + F[5] * c + F[8] * s, o == 0 ? wide : wide * 0.34f, alpha(o == 0 ? body : WHITE, left * (o == 0 ? 0.9f : 0.9f))); }
            m.ribbon(RIBBON, o == 1, 0, 0.5f);
        }
    }
    /** A trail behind something that flies along +x: a broad coloured band and a bright line in it. */
    private static void trail(MagicMesh m, float x, float y, float z, float back, float wide, int body, int core, float left) {
        if (left < 0.04f) return;
        for (int o = 0; o < 2; o++) {
            for (int i = 0; i < 6; i++) { float f = i / 5f; m.point(Math.max(1.2f, x - back * f), y, z, wide * (o == 0 ? 1 : 0.3f) * (1 - 0.9f * f), alpha(o == 0 ? body : core, left * (1 - f * f))); }
            m.ribbon(o == 0 ? FLAME : RIBBON, false, 1.2f, 0.2f);
        }
    }
    /** A line of light from a to b. */
    private static void line(MagicMesh m, float ax, float ay, float az, float bx, float by, float bz, float wa, float wb, int ca, int cb) {
        m.point(ax, ay, az, wa, ca); m.point((ax + bx) / 2, (ay + by) / 2, (az + bz) / 2, (wa + wb) / 2, blend(ca, cb, 0.5f)); m.point(bx, by, bz, wb, cb); m.ribbon(RIBBON, false, 0, 0.5f);
    }
    /** Bits of metal thrown from a point, turning, falling to the ground {@code floor}. */
    private static void bits(MagicMesh m, float x, float y, float z, float reach, float e, float s, int many, int salt, int dark, int light, float floor) {
        if (e <= 0 || e >= 1) return;
        for (int i = 0, n = m.some(many, many / 2); i < n; i++) {
            float d = reach * (0.45f + 0.7f * rnd(i, salt)) * ease(e), u = 1 - 2 * (i + 0.5f) / n, a = i * 2.39996f, q = (float) Math.sqrt(1 - u * u), Y = y + u * d + reach * (0.5f * e - 1.3f * e * e), g = e * 9 + i;
            float S = s * (0.6f + 0.6f * rnd(i, salt + 3)) * (1 - smooth((e - 0.7f) / 0.3f));
            box(m, x + cos(a) * q * d, Math.max(floor, Y), z + sin(a) * q * d, cos(g) * S, sin(g) * S, 0, -sin(g) * S * 0.45f, cos(g) * S * 0.45f, 0, 0, 0, S * 0.45f, dark, light, 1);
        }
    }
    /** Short bright spears of light out of a point across the plane with the normal n. */
    private static void clang(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float r0, float r1, float wide, int many, float spin, int glow, float left) {
        if (left < 0.04f) return; axes(nx, ny, nz); int n = m.some(many, many / 2);
        for (int i = 0; i < n; i++) { float a = spin + TAU * i / n, c = cos(a), s = sin(a), R = r1 * (i % 2 == 0 ? 1 : 0.68f), dx = F[3] * c + F[6] * s, dy = F[4] * c + F[7] * s, dz = F[5] * c + F[8] * s; m.streak(SPARK, false, x + dx * R, y + dy * R, z + dz * R, dx * (r0 - R), dy * (r0 - R), dz * (r0 - R), wide, alpha(glow, left), alpha(WHITE, left)); }
    }

    // ------------------------------------------------------------------ casts
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        float q = p / 0.9f;
        switch (spell) {
            case STRIKE -> strikeCast(m, t, dur, len, q);
            case SKELETON -> skeletonCast(m, t, dur, len, p / 0.6f);
            case BAPTISM -> baptismCast(m, t, dur, len, p);
            case PRISON -> prisonCast(m, t, dur, len, p);
            case STEP -> stepCast(m, t, dur, len, p / 0.8f);
            case ARMORY -> armoryCast(m, t, dur, len, p / 1.2f);
            case ABIGAIL -> abigailCast(m, t, dur, len, p / 0.9f);
            case DOOM -> doomCast(m, t, dur, len, p / 1.8f);
            case PICK -> pickCast(m, t, dur, len, q);
            default -> { return false; }
        }
        return true;
    }

    /** Key Strike: a ring of light is drawn at the hand, the spike of gold leaves it, winding two golden lines and stamping rings on the air. */
    private void strikeCast(MagicMesh m, float t, float dur, float len, float q) {
        float go = clamp(t / (dur - 4)), x = 3.6f + (len - 3.6f) * go, fade = 1 - smooth((t - dur + 4) / 4), l = 4.0f * q;
        float ring = clamp(t / 6);
        if (ring < 1) { gold(m, 1.9f, 0, 0, 1, 0, 0, (0.5f + 1.3f * ease(ring)) * q, 0.09f * q * (1 - ring), t * 0.4f, 1); clang(m, 1.9f, 0, 0, 1, 0, 0, 0.7f * q, (1.2f + 1.5f * ring) * q, 0.14f * q, 12, t * 0.2f, AMBER, 1 - ring); }
        spike(m, x, 0, 0, 1, 0, 0, l * ease(t / 2), t * 0.7f, fade);
        trail(m, x - l * 0.7f, 0, 0, 5 * q * go + 0.5f, 0.34f * q, AMBER, GLINT, fade);
        for (int s = 0; s < 2; s++) { for (int i = 0; i < 14; i++) { float f = i / 13f, X = x - l * 0.6f - f * 6 * q, a = X * 1.5f + s * PI, r = (0.3f + 1.25f * smooth(f * 2)) * q; m.point(Math.max(0.6f, X), cos(a) * r, sin(a) * r, 0.17f * q * (1 - f), alpha(s == 0 ? AMBER : GLINT, fade * (1 - f))); } m.ribbon(RIBBON, false, 0, 0.5f); }
        for (int s = -1; s < 2; s += 2) { for (int i = 0; i < 9; i++) { float f = i / 8f, X = x - l * 0.62f - f * 3.4f * q; m.point(Math.max(0.8f, X), (0.15f + 1.0f * f * f) * q, s * (0.25f + 2.3f * sin(f * PI * 0.62f)) * q * ease(t / 3), (0.06f + 0.66f * sin(PI * Math.min(1, f * 1.05f))) * q, alpha(blend(GLINT, AMBER, f * 2), fade * (1 - f * f))); } m.ribbon(FLAME, false, 1, t * 0.1f); }
        for (int i = 0; i < 4; i++) { float at = 3.5f + 5 * i, age = (x - l * 0.5f - at) / 7f; if (at < len && age > 0 && age < 1) gold(m, at, 0, 0, 1, 0, 0, (0.55f + 1.1f * ease(age)) * q, 0.08f * q * (1 - age), i, 1); }
    }

    /** Skeleton Keys: an iron ring of thin keys swings open at the hand; three skull keys leave it, fan out wide and close on the one they hunt. */
    private void skeletonCast(MagicMesh m, float t, float dur, float len, float q) {
        float fade = 1 - smooth((t - dur + 4) / 4), ring = 1 - smooth((t - 5) / 5);
        if (ring > 0) {
            float R = 1.5f * q * ease(t / 3), spin = t * 0.16f;
            hoop(m, 1.9f, 0.15f, 0, 1, 0, 0, R, 0.07f * q, 0.07f * q, 0, 24, STONED, STEEL, ring);
            for (int i = 0; i < 7; i++) { float a = spin + i * TAU / 7; skull(m, 2.0f, 0.15f + sin(a) * R * 1.75f, cos(a) * R * 1.75f, 0, sin(a), cos(a), R * 0.85f * ring, PI / 2, 1); }
        }
        float go = clamp((t - 1) / (dur - 5));
        for (int k = 0; k < 3; k++) {
            float side = k - 1, f = go, x = 3.0f + (len - 3.0f) * f, bow = sin(PI * f), z = side * 2.6f * q * bow, y = (k == 1 ? 1.3f : -0.1f) * q * bow;
            float g = Math.min(1, f + 0.04f), dx = (len - 3.0f) * 0.04f, dz = side * 2.6f * q * sin(PI * g) - z, dy = (k == 1 ? 1.3f : -0.1f) * q * sin(PI * g) - y;
            skull(m, x, y, z, Math.max(0.05f, dx), dy, dz, 3.4f * q * ease(t / 2), t * 0.9f + k * 2, fade);
            for (int o = 0; o < 2; o++) { for (int i = 0; i < 9; i++) { float h = Math.max(0, f - i * 0.045f), b = sin(PI * h), w = sin(i * 1.7f - t * 1.3f + k) * 0.09f * q * i / 4f; m.point(Math.max(1.2f, 3.0f + (len - 3.0f) * h - 0.9f * q), (k == 1 ? 1.3f : -0.1f) * q * b + w, side * 2.6f * q * b + w * side, (o == 0 ? 0.55f : 0.13f) * q * (1 - i / 9f), alpha(o == 0 ? VIOLET : BONE, fade * (1 - i / 9f))); } m.ribbon(o == 0 ? FLAME : RIBBON, false, 1, t * 0.05f); }
        }
    }

    /** Janus Baptism: the key of two faces slides out past the shoulder, one face gold, one stone, and goes to the mage it will lock. */
    private void baptismCast(MagicMesh m, float t, float dur, float len, float p) {
        float go = ease(clamp(t / (dur * 0.6f))), end = len - 1.7f * p, x = 3.2f + (end - 3.2f) * go, z = 1.5f * p * sin(PI * go), fade = 1 - smooth((t - dur + 2) / 2);
        for (int s = -1; s < 2; s += 2) {
            for (int i = 0; i < 14; i++) { float f = i / 13f, h = clamp(go - f * 0.6f), X = 3.2f + (end - 3.2f) * h, a = X * 1.2f - t * 0.2f + (s > 0 ? PI : 0), r = 2.0f * p * sin(PI * Math.min(1, 0.12f + f * 0.9f)); m.point(X, 1.5f * p * sin(PI * h) + cos(a) * r, 1.5f * p * sin(PI * h) + sin(a) * r, 0.62f * p * (1 - f * 0.7f), alpha(s > 0 ? AMBER : STONE, fade * (1 - f * f))); }
            m.ribbon(RIBBON, false, 0, 0.5f);
        }
        float y = 1.5f * p * sin(PI * go);
        janus(m, x, y, z, 1, 0, -0.1f * cos(PI * go), 4.6f * p * ease(t / 2), PI * 0.5f * smooth((t - dur * 0.6f) / 3), fade);
        m.halo(x - 1.7f * p, y, z, 0.1f, 1.0f * p, alpha(AQUA, 0.5f * fade));
        if (t < 8) { float k = 1 - t / 8; gold(m, 1.8f, 0, 0, 1, 0, 0, 1.6f * p * ease(t / 3), 0.16f * p * k, 0, 1); band(m, 1.85f, 0, 0, 1, 0, 0, 2.4f * p * ease(t / 4), 0.3f * p * k, STONE, 1); clang(m, 1.9f, 0, 0, 1, 0, 0, 1.0f * p, (1.6f + 1.6f * ease(t / 6)) * p, 0.3f * p * k, 8, 0.4f, AQUA, k); }
    }

    /** Keyhole Prison: the outline of a keyhole flies at the foe and grows as it goes. */
    private void prisonCast(MagicMesh m, float t, float dur, float len, float p) {
        float go = clamp(t / (dur * 0.75f)), fade = 1 - smooth((t - dur * 0.75f) / (dur * 0.25f)), x = 2.5f + (len - 2.5f) * go, h = (1.3f + 2.2f * go) * p, y = 0.1f + 2.1f * p * sin(PI * go);
        if (t < 9) { float g = ease(t / 6), k = 1 - smooth((t - 4) / 5); for (int i = 0; i < 6; i++) { float a = i * TAU / 6 + t * 0.08f, R = (0.8f + 1.9f * g) * p; hole(m, 2.2f, sin(a) * R, cos(a) * R, -1, 0, 0, 0.6f * p * g, a - PI / 2, i % 2 == 0 ? AMBER : CYAN, DEEP, k); } band(m, 2.25f, 0, 0, 1, 0, 0, (0.8f + 1.9f * g) * p, 0.14f * p, AMBER, k); }
        hole(m, x, y, 0, -1, 0, 0, h, 0, AMBER, BLACK, fade);
        for (int i = 1; i < 4; i++) { float g = go - 0.13f * i; if (g > 0) hole(m, 2.5f + (len - 2.5f) * g, 0.1f + 2.1f * p * sin(PI * g), 0, -1, 0, 0, (1.0f + 2.2f * g) * p * (1 - 0.1f * i), 0, i == 2 ? CYAN : GOLD1, ABYSS, fade * (1 - i / 4f)); }
        for (int s = -1; s < 2; s += 2) { line(m, Math.max(1.4f, x - 4 * p), 0.1f, s * 2.8f * p * go, x, y, s * 0.45f * h, 0.05f, 0.55f * p, alpha(CYAN, 0), alpha(AQUA, fade)); line(m, Math.max(1, x - 3 * p), 1.3f * p, s * 0.6f * p, x, y + 0.6f * h, 0, 0.02f, 0.24f * p, alpha(GOLD1, 0), alpha(AMBER, fade)); }
    }

    /** Door Step: the way from one door to the other: a threshold of light on the ground, three small arches along it and keys that run beside. */
    private void stepCast(MagicMesh m, float t, float dur, float len, float q) {
        float go = ease(clamp(t / (dur * 0.6f))), fade = 1 - smooth((t - dur * 0.55f) / (dur * 0.45f));
        for (int o = 0; o < 2; o++) { for (int s = -1; s < 2; s += 2) { m.point(0.3f, -0.92f, s * 0.75f * q, 0.02f, alpha(o == 0 ? CYAN : WHITE, 0)); m.point(0.3f + len * go * 0.5f, -0.92f, s * 0.8f * q, (o == 0 ? 0.2f : 0.05f) * q, alpha(o == 0 ? CYAN : WHITE, fade)); m.point(0.3f + len * go, -0.92f, s * 0.75f * q, (o == 0 ? 0.2f : 0.05f) * q, alpha(o == 0 ? CYAN : WHITE, fade)); m.ribbon(RIBBON, false, 0, 0.5f); } }
        for (int i = 1; i < 4; i++) {
            float x = len * i / 4f, on = smooth((len * go - x) / 2 + 0.4f) * fade, r = 1.8f * q; if (on <= 0.04f) continue;
            for (int k = 0; k <= 12; k++) { float g = PI * (k - 1) / 10, u = k == 0 ? r : k == 12 ? -r : cos(g) * r, v = k == 0 || k == 12 ? -0.95f : 0.35f + sin(g) * r; m.point(x, v + (k == 0 || k == 12 ? 0 : 0.35f * q), u, 0.34f * q, alpha(AMBER, on)); }
            m.ribbon(RIBBON, false, 0, 0.5f);
            band(m, x, -0.9f, 0, 0, 1, 0, 0.8f * q, 0.1f * q, CYAN, on);
            for (int k = 0; k <= 12; k++) { float g = PI * (k - 1) / 10, u = k == 0 ? r * 0.82f : k == 12 ? -r * 0.82f : cos(g) * r * 0.82f, v = k == 0 || k == 12 ? -0.95f : 0.35f + sin(g) * r * 0.82f; m.point(x, v + (k == 0 || k == 12 ? 0 : 0.2f * q), u, 0.22f * q, alpha(AQUA, on * 0.9f)); }
            m.ribbon(RIBBON, false, 0, 0.5f);
        }
        for (int s = -1; s < 2; s += 2) { float x = len * go * (s > 0 ? 1 : 0.8f); spike(m, x, 0.1f, s * 1.35f * q, 1, 0, 0, 1.3f * q, t * 0.6f * s, fade); trail(m, x - 1.0f * q, 0.1f, s * 1.35f * q, 2.5f, 0.14f * q, AMBER, GLINT, fade); }
    }

    /** Key Armory: one great key-spear out of the crown, a gold streak and two cross-rings behind it. */
    private void armoryCast(MagicMesh m, float t, float dur, float len, float q) {
        float go = clamp(t / (dur - 4)), x = 1.5f + (len - 1.5f) * go, fade = 1 - smooth((t - dur + 4) / 4), l = 3.8f * q;
        for (int i = 0; i < 3; i++) { float at = 4 + 4.5f * i, age = (x - at) / 8f; if (at < len && age > 0 && age < 1) gold(m, at, 0, 0, 1, 0, 0, (0.5f + 1.0f * ease(age)) * q, 0.08f * q * (1 - age), PI / 4, 1); }
        spear(m, x, 0, 0, 1, 0, 0, l * ease(t / 1.5f), 0.9f + t * 0.25f, fade);
        trail(m, x - l * 0.8f, 0, 0, 4.5f * q * go + 0.4f, 0.4f * q, AMBER, WHITE, fade);
        for (int s = 0; s < 4; s++) { float a = s * PI / 2 + PI / 4; for (int i = 0; i < 9; i++) { float f = i / 8f, R = (0.15f + 2.2f * smooth(f * 1.3f)) * q; m.point(Math.max(0.3f, x - l * 0.7f - f * 4 * q), sin(a) * R * 0.7f, cos(a) * R, (0.3f - 0.18f * f) * q, alpha(blend(GLINT, AMBER, f * 2), fade * (1 - f * f * f))); } m.ribbon(RIBBON, false, 0, 0.5f); }
        if (t < 5) hole(m, 1.6f, 0, 0, 1, 0, 0, 0.9f * q * (1 - t / 6), 0, AMBER, CYAN, 1 - t / 5);
    }

    /** Janus Abigail: a stolen spell let out: a golden key at its head, fire, ice, lightning and wind braided round it. */
    private void abigailCast(MagicMesh m, float t, float dur, float len, float q) {
        float go = clamp(t / (dur - 4)), x = 0.6f + (len - 0.6f) * go, fade = 1 - smooth((t - dur + 4) / 4);
        spike(m, x, 0, 0, 1, 0, 0, 3.0f * q, t * 0.5f, fade);
        m.halo(x, 0, 0, 0.3f, 1.4f * q, alpha(LILAC, 0.55f * fade));
        for (int e = 0; e < 4; e++) {
            for (int i = 0; i < 12; i++) {
                float f = i / 11f, X = x - 0.3f - f * 6 * q, a = e * PI / 2 + X * 0.55f - t * 0.25f, r = (0.2f + 1.7f * smooth(f * 1.8f)) * q, j = e == 2 ? (rnd(i + (int) (t / 2), 7) - 0.5f) * 0.6f * q : 0;
                int c = e == 0 ? blend(0xFFFFB02E, 0xFFD02A06, f) : e == 1 ? blend(WHITE, 0xFF58B8FF, f) : e == 2 ? blend(WHITE, 0xFFFFE030, f * 2) : blend(0xFFD8FFD0, 0xFF2FBF6A, f);
                m.point(Math.max(0.2f, X), cos(a) * r + j, sin(a) * r - j, (e == 2 ? 0.24f : 0.62f) * q * (1 - f * 0.85f) * smooth(f * 5 + 0.3f), alpha(c, fade * (1 - f * f * f)));
            }
            m.ribbon(e == 0 ? FLAME : e == 3 ? SMOKE : RIBBON, false, 1.4f, t * 0.08f);
        }
        crystal(m, x - 1.2f * q, 0.55f * q * cos(t * 0.6f), 0.55f * q * sin(t * 0.6f), 0.7f * q, 0, 0, 0.14f * q, t, 0xFF2E78C8, 0xFFE8FAFF, fade);
    }

    /** Doom's Gate: the one gargantuan attack: a beam three blocks wide of violet night with a white-gold heart, golden rings riding it and keys wound round it. */
    private void doomCast(MagicMesh m, float t, float dur, float len, float q) {
        float out = len * ease(clamp(t / 5f)), fade = 1 - smooth((t - dur + 7) / 7), R = 1.7f * q * (0.3f + 0.7f * ease(t / 4)) * (0.35f + 0.65f * fade);
        if (fade <= 0.02f) return;
        // a dark body with a violet rim, then the bright heart laid over it
        for (int o = 0; o < 3; o++) {
            int n = 14;
            for (int i = 0; i <= n; i++) {
                float x = 0.2f + (out - 0.2f) * i / n, w = R * (o == 0 ? 1.0f : o == 1 ? 0.66f : 0.3f) * (i == 0 ? 0.35f : i == 1 ? 0.75f : i == n ? 0.6f : 1) * (1 + 0.1f * sin(i * 2.1f - t * 1.7f + o));
                m.point(x, 0, 0, w, alpha(o == 0 ? VIOLET : o == 1 ? PLUM : WHITE, fade * (o == 0 ? 0.85f : o == 1 ? 0.95f : 0.95f)));
            }
            m.ribbon(o == 2 ? RIBBON : FLAME, false, o == 2 ? 2 : 4, -t * (0.12f + 0.05f * o) + o * 0.3f);
        }
        for (int s = 0; s < 2; s++) {                                                        // lines of power wound round the beam
            for (int i = 0; i <= 34; i++) { float x = 3 + Math.max(0, out - 3) * i / 34f, a = s * PI + x * 0.14f - t * 0.4f, r = R * 1.12f; m.point(x, cos(a) * r, sin(a) * r, (i < 3 ? 0.08f * i : 0.24f) * q, alpha(s == 0 ? ROSE : GOLD1, fade)); }
            m.ribbon(RIBBON, false, 0, 0.5f);
        }
        for (int i = 0; i < 3; i++) { float x = 2 + frac(t * 0.05f + i / 3f) * (len - 3); if (x < out) { band(m, x, 0, 0, 1, 0, 0, R * 0.82f, R * 0.3f * fade, i == 1 ? ROSE : VIOLET, fade); } }
        for (int i = 0; i < 5; i++) { float x = frac(t * 0.07f + i / 5f) * len; if (x < out && x > 0.8f) gold(m, x, 0, 0, 1, 0, 0, R * 1.25f, 0.11f * q * fade, i + t * 0.1f, 1); }
        for (int i = 0, n = m.some(6, 3); i < n; i++) { float x = 3 + frac(t * 0.05f + i / (float) n) * (len - 3), a = i * 2.4f + t * 0.3f; if (x < out) spike(m, x, cos(a) * R * 1.3f, sin(a) * R * 1.3f, 1, 0, 0, 2.2f * q, t + i, fade); }
        hoop(m, 0.3f, 0, 0, 1, 0, 0, R * 1.5f, 0.09f * q * fade, 0.09f * q * fade, -t * 0.2f, 28, PLUM, VIOLET, 1); clang(m, 0.4f, 0, 0, 1, 0, 0, R, R * 2.3f, 0.3f * q, 14, t * 0.25f, VIOLET, fade * (1 - smooth(t / 14f)));
        m.light(out, 0, 0, R * 1.8f, VIOLET, 0.8f * fade); m.halo(out, 0, 0, 0.4f, R * 0.9f, alpha(WHITE, fade));
    }

    /** Lock Pick: a thin pick of steel spins off the hand among loose pins and springs, drawing a fine silver thread. */
    private void pickCast(MagicMesh m, float t, float dur, float len, float q) {
        float go = clamp(t / (dur - 2)), x = 3.2f + (len - 3.2f) * go, fade = 1 - smooth((t - dur + 3) / 3);
        key(m, PICKF, 20, 38, x, 0, 0, 1, 0, 0, 3.6f * q * ease(t / 2), t * 0.85f, fade);
        trail(m, x - 1.7f * q, 0, 0, 7 * q * go + 0.3f, 0.12f * q, STEEL, WHITE, fade);
        for (int k = 0; k < 2; k++) { for (int i = 0; i < 16; i++) { float f = i / 15f, X = x - 1.0f - f * 6 * q, a = X * 1.3f + k * PI - t * 0.3f, r = (0.3f + 1.5f * smooth(f * 2)) * q; m.point(Math.max(1.4f, X), cos(a) * r, sin(a) * r, 0.34f * q * (1 - f * 0.5f), alpha(k == 0 ? AQUA : AMBER, fade * (1 - f * f * f))); } m.ribbon(RIBBON, false, 0, 0.5f); }
        if (t < 10) {
            float e = t / 10f;
            for (int i = 0; i < 8; i++) { float a = i * TAU / 8 + 0.3f, r = (0.8f + 1.7f * ease(e)) * q, y = sin(a) * r, z = cos(a) * r, g = e * 4 + i; if (i % 2 == 0) box(m, 2.0f + e, y, z, 0, cos(g) * 0.4f * q * (1 - e), sin(g) * 0.4f * q * (1 - e), 0, -sin(g) * 0.13f * q, cos(g) * 0.13f * q, 0.13f * q, 0, 0, GOLD0, GOLD1, 1); else hoop(m, 2.0f + e, y, z, cos(g), 0.3f, sin(g), 0.24f * q * (1 - e), 0.06f * q, 0.05f * q, 0, 10, STEELD, STEEL, 1); }
        }
        for (int i = 0; i < 3; i++) { float at = 6 + 8 * i, age = (x - at) / 8f; if (at < len && age > 0 && age < 1) { hoop(m, at, 0, 0, 1, 0, 0, (0.6f + 1.2f * ease(age)) * q, 0.07f * q * (1 - age), 0.07f * q, i, 20, STEELD, STEEL, 1); } }
    }

    // ------------------------------------------------------------------ zones
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        switch (spell) {
            case PRISON -> prison(m, t, dur, r);
            case STEP -> stepDoor(m, t, dur, r);
            case MASTER -> masterAura(m, t, dur, r);
            case BOLTED -> bolted(m, t, dur, r);
            case UNLOCK -> unlockDial(m, t, dur, r);
            case DOMAIN -> domain(m, t, dur, r);
            case ARMORY -> armory(m, t, dur, r);
            default -> { return false; }
        }
        return true;
    }

    /** The outline of a keyhole {@code h} high standing at x z and facing along (nx, nz): point k of 16 round it, shrunk by {@code in}. */
    private static void knot(float[] o, int k, float h, float in) {
        float u, v;                                                                          // v up 0..1, u sideways
        if (k < 12) { float g = -0.87f + k * (PI + 1.74f) / 11; u = cos(g) * 0.29f; v = 0.70f + sin(g) * 0.29f; }
        else { u = k == 12 ? -0.15f : k == 13 ? -0.27f : k == 14 ? 0.27f : 0.15f; v = k == 12 || k == 15 ? 0.45f : 0; }
        o[0] = u * h * in; o[1] = (0.48f + (v - 0.48f) * in) * h;
    }
    private static final float[] K = new float[2], K2 = new float[2];
    /** A standing keyhole: a black heart that swirls, a thick gold rim with depth, seen from the side you stand on. */
    private void slab(MagicMesh m, float x, float y, float z, float ax, float az, float h, float t, float left) {
        if (h < 0.1f || left < 0.04f) return; float nx = -az, nz = ax;
        for (int k = 0; k < 16; k++) {                                                        // the dark: a fan of faces
            knot(K, k, h, 0.92f); knot(K2, (k + 1) % 16, h, 0.92f); int in = alpha(ABYSS, left), rim = alpha(k % 2 == 0 ? DEEP : BLACK, left);
            m.node(x, y + 0.5f * h, z, 0.5f, 0.5f, alpha(BLACK, left)); m.node(x, y + 0.5f * h, z, 0.5f, 0.5f, alpha(BLACK, left)); m.node(x + ax * K[0], y + K[1], z + az * K[0], 0.4f, 0.4f, rim); m.node(x + ax * K2[0], y + K2[1], z + az * K2[0], 0.4f, 0.4f, rim); m.net(MOON, false, 2);
        }
        for (int s = -1; s < 2; s += 2) for (int k = 0; k < 16; k++) {                                        // the rim: two faces to a side
            knot(K, k, h, 1); knot(K2, (k + 1) % 16, h, 1); float dx = K2[0] - K[0], dy = K2[1] - K[1]; int c = shade(GOLD0, GOLD1, ax * dy, -dx, az * dy);
            knot(K, k, h, 0.88f); knot(K2, (k + 1) % 16, h, 0.88f); float u0 = K[0], v0 = K[1], u1 = K2[0], v1 = K2[1]; knot(K, k, h, 1.03f); knot(K2, (k + 1) % 16, h, 1.03f); float d = 0.07f * h * s;
            m.node(x + ax * K[0] + nx * d, y + K[1], z + az * K[0] + nz * d, 0.4f, 0.4f, alpha(c, left)); m.node(x + ax * u0 + nx * d, y + v0, z + az * u0 + nz * d, 0.4f, 0.4f, alpha(blend(c, GOLD0, 0.4f), left)); m.node(x + ax * K2[0] + nx * d, y + K2[1], z + az * K2[0] + nz * d, 0.4f, 0.4f, alpha(c, left)); m.node(x + ax * u1 + nx * d, y + v1, z + az * u1 + nz * d, 0.4f, 0.4f, alpha(blend(c, GOLD0, 0.4f), left)); m.net(MOON, false, 2);
            if (s > 0) { m.node(x + ax * K[0] + nx * d, y + K[1], z + az * K[0] + nz * d, 0.4f, 0.4f, alpha(GOLD0, left)); m.node(x + ax * K[0] - nx * d, y + K[1], z + az * K[0] - nz * d, 0.4f, 0.4f, alpha(GOLD1, left)); m.node(x + ax * K2[0] + nx * d, y + K2[1], z + az * K2[0] + nz * d, 0.4f, 0.4f, alpha(GOLD0, left)); m.node(x + ax * K2[0] - nx * d, y + K2[1], z + az * K2[0] - nz * d, 0.4f, 0.4f, alpha(GOLD1, left)); m.net(MOON, false, 2); }
        }
    }

    /** Keyhole Prison: a great keyhole stands where the foe was, chains drag down into it and light drains inward; at the end the key goes in and turns. */
    private void prison(MagicMesh m, float t, float dur, float r) {
        float up = ease(t / 5), left = 1 - smooth((t - dur + 2) / 2), h = 2.7f * r * (0.4f + 0.6f * up);
        m.facing(0, 1.2f * r, 0, EYE); float ax = EYE[3], az = EYE[5], nx = EYE[0], nz = EYE[2], nl = Math.max(0.01f, len(nx, 0, nz)); nx /= nl; nz /= nl;
        slab(m, 0, 0.12f, 0, ax, az, h, t, left);
        for (int s = 0; s < 2; s++) { for (int i = 0; i < 24; i++) { float f = i / 23f, a = f * 8 - t * 0.35f + s * PI, q = 0.25f * h * (1 - f), cy = 0.12f + 0.70f * h; m.point(ax * cos(a) * q + nx * 0.12f, cy + sin(a) * q, az * cos(a) * q + nz * 0.12f, 0.055f * h * (1 - f * 0.7f), alpha(blend(CYAN, WHITE, f), left * up)); } m.ribbon(RIBBON, false, 0, 0.5f); }
        for (int i = 0; i < 4; i++) {                                                          // chains from the ground that hold the door
            float a = i * PI / 2 + PI / 4, ex = cos(a) * r * 1.75f, ez = sin(a) * r * 1.75f;
            for (int k = 0; k < 7; k++) { float f = k / 6f * up; X[k] = ex * (1 - f * 0.9f); Y[k] = 0.05f + h * 0.66f * f - 0.35f * sin(PI * f); Z[k] = ez * (1 - f * 0.9f); }
            chain(m, 7, 0.95f * r, 14, 0xFF2A2430, 0xFFA89880, GLINT, frac(t * 0.05f + i * 0.3f), 0, left);
            line(m, ex, 0.1f, ez, ex, 0.7f, ez, 0.14f, 0.01f, alpha(AMBER, left), alpha(AMBER, 0));
        }
        band(m, 0, 0.06f, 0, 0, 1, 0, r * 1.7f * up, 0.09f * r, AMBER, left); band(m, 0, 0.07f, 0, 0, 1, 0, r * 1.25f * up, 0.05f * r, CYAN, left);
        for (int i = 0, n = m.some(14, 7); i < n; i++) { float f = frac(t / 16f + i / (float) n), a = i * 2.4f, q = r * 2.4f * (1 - f), y = 1.3f * r + (rnd(i, 3) - 0.5f) * 2.4f * r * (1 - f); m.streak(SPARK, false, cos(a) * q, y, sin(a) * q, -cos(a) * 0.5f * r, 0.3f * (1.3f * r - y), -sin(a) * 0.5f * r, 0.06f * r, alpha(CYAN, 0), alpha(AQUA, left * sin(PI * f) * up)); }
        float key = clamp((t - dur + 20) / 8), tw = smooth((t - dur + 10) / 5);
        if (key > 0) { float d = (1 - ease(key)) * 2.5f + 0.15f; great(m, nx * d, 0.12f + 0.68f * h, nz * d, -nx, 0, -nz, 1.9f * r * ease(key * 2), tw * PI / 2, left); if (tw > 0.9f) clang(m, nx * 0.3f, 0.12f + 0.68f * h, nz * 0.3f, nx, 0, nz, 0.3f * r, 1.6f * r, 0.12f * r, 10, t * 0.3f, AMBER, left); }
    }

    /** Door Step: an arched door stands up out of the ground and swings open; the one you step out of slams and throws back who stood at it. */
    private void stepDoor(MagicMesh m, float t, float dur, float r) {
        boolean exit = dur >= 26;
        float up = ease(t / 5), left = 1 - smooth((t - dur + 6) / 6), s = 0.064f * r, open = exit ? smooth((t - 1) / 5) - smooth((t - 12) / 3) * 0.9f : smooth((t - 3) / 8);
        float thin = exit ? 1 - 0.75f * smooth((t - 3) / 3) * (1 - smooth((t - 11) / 2)) : 1;
        float back = exit ? -0.85f : 0;
        door(m, back, 0, 0, PI / 2, s * (0.6f + 0.4f * up), open * 1.75f, -999, 40 * s * up, left, thin);
        if (open > 0.05f && !exit) { m.light(-0.1f, 1.4f, 0, 1.3f * open, CYAN, 0.8f * left); for (int i = 0; i < 3; i++) hole(m, 0.05f + i * 0.02f, 1.35f, 0, 1, 0, 0, (0.45f + 0.3f * frac(t * 0.05f + i / 3f)) * open, 0, AQUA, DEEP, left * (1 - frac(t * 0.05f + i / 3f))); }
        band(m, back, 0.05f, 0, 0, 1, 0, 1.4f * up, 0.09f, AMBER, left);
        for (int i = 0, n = m.some(10, 5); i < n; i++) { float f = frac(t * 0.04f + i / (float) n); line(m, back + (rnd(i, 1) - 0.5f) * 0.6f, 0.2f + 2.6f * f, (rnd(i, 2) - 0.5f) * 2.4f, back + (rnd(i, 1) - 0.5f) * 0.6f, 0.55f + 2.6f * f, (rnd(i, 2) - 0.5f) * 2.4f, 0.01f, 0.06f, alpha(CYAN, 0), alpha(AQUA, left * sin(PI * f))); }
        if (exit && t > 12) {                                                                // the slam: everything within three blocks
            float e = (t - 12) / 12f;
            ripple(m, 0, 0.1f, 0, 0, 1, 0, 3.0f, e, AQUA); band(m, 0, 0.08f, 0, 0, 1, 0, 3.0f * ease(e * 1.3f), 0.22f * (1 - e), AMBER, 1 - smooth(e));
            gold(m, 0, 0.3f, 0, 0, 1, 0, 0.4f + 2.6f * ease(e * 1.3f), 0.13f * (1 - e), 0, 1);
            bits(m, 0.3f, 0.8f, 0, 3.0f, e * 1.2f, 0.26f, 14, 4, GOLD0, GOLD1, 0.06f);
            clang(m, 0.25f, 1.6f, 0, 1, 0, 0, 0.8f, 3.2f, 0.36f, 14, 0.2f, AMBER, 1 - smooth(e * 1.6f));
        }
    }
    /** The door figure: frame and two leaves swung by {@code swing}; painted only between {@code from} and {@code to}; {@code thin} makes the leaves see-through. */
    private static void door(MagicMesh m, float x, float y, float z, float yaw, float s, float swing, float from, float to, float left, float thin) {
        if (s < 0.004f || left < 0.04f) return;
        PaintFigure.rest(); PaintFigure.bend(1, 0, -swing, 0); PaintFigure.bend(2, 0, swing, 0);
        DOOR.draw(m, x, y, z, s, yaw, 0, from, to, 0.15f, alpha(WHITE, left * thin));
    }

    /** Master Key: while it lasts, the master key turns over your head, three little keys race round your hips and a dial turns under your feet. */
    private void masterAura(MagicMesh m, float t, float dur, float r) {
        float on = ease(t / 10), left = 1 - smooth((t - dur + 12) / 12), a = t * 0.06f, y = 3.0f + 0.12f * sin(t * 0.1f);
        great(m, cos(a) * 1.1f, y, sin(a) * 1.1f, cos(a), 0, sin(a), 2.2f * on, t * 0.04f, left);
        gold(m, 0, y, 0, 0, 1, 0, 0.55f * on, 0.035f, -a * 2, left); m.halo(0, y, 0, 0, 0.9f, alpha(AMBER, 0.35f * left));
        for (int i = 0; i < 3; i++) {
            float g = t * 0.22f + i * TAU / 3, h = 0.85f + 0.2f * sin(t * 0.17f + i * 2);
            spike(m, cos(g) * r * 0.82f, h, sin(g) * r * 0.82f, -sin(g), 0, cos(g), 0.95f * on, t * 0.3f, left);
            for (int k = 0; k < 7; k++) { float q = g - k * 0.15f - 0.55f; m.point(cos(q) * r * 0.82f, h, sin(q) * r * 0.82f, 0.09f * (1 - k / 7f), alpha(AMBER, left * on * (1 - k / 7f))); }
            m.ribbon(RIBBON, false, 0, 0.5f);
        }
        band(m, 0, 0.05f, 0, 0, 1, 0, r * 0.95f * on, 0.07f, AMBER, left);
        for (int i = 0; i < 12; i++) { float g = -t * 0.03f + i * TAU / 12, q = r * 0.95f * on; box(m, cos(g) * (q + 0.17f), 0.05f, sin(g) * (q + 0.17f), cos(g) * 0.13f, 0, sin(g) * 0.13f, -sin(g) * 0.07f, 0, cos(g) * 0.07f, 0, 0.035f, 0, GOLD0, GOLD1, left); }
        for (int i = 0; i < 4; i++) { float f = frac(t * 0.07f + i * 0.25f), g = i * 2.4f + a; line(m, cos(g) * r * 0.7f, f * 1.4f, sin(g) * r * 0.7f, cos(g) * r * 0.7f, f * 1.4f + 0.5f, sin(g) * r * 0.7f, 0.01f, 0.05f, alpha(GOLD1, 0), alpha(GLINT, left * on * sin(PI * f))); }
    }

    /** Bolted Door: six heavy doors fall shut around you, their bolts slide home one after the other, and again each time the lock is tried. */
    private void bolted(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 10) / 10), s = 0.084f * (0.6f + 0.4f * r / 3.5f);
        for (int i = 0; i < 6; i++) {
            float a = i * TAU / 6 + PI / 6, cx = cos(a) * r, cz = sin(a) * r, fall = clamp((t - i * 0.7f) / 6f), y = 4.5f * (1 - fall * fall), yaw = (float) Math.atan2(-cx, -cz), sink = -(1 - left) * 2.8f;
            float sx = cos(yaw), sz = -sin(yaw), tick = t > 30 ? frac((t - 10) / 40f) : 1;
            PaintFigure.rest(); PaintFigure.bend(0, 0, yaw, 0); VAULT.part(m, 0, cx, y + sink, cz, s);
            for (int k = 0; k < 3; k++) {
                float slide = 1 - ease((t - 7 - i * 0.7f - k * 2.5f) / 4f), again = tick < 0.2f ? sin(PI * tick * 5) * 0.55f : 0, off = (slide * 1.5f + again) * (k == 1 ? -1 : 1);
                PaintFigure.bend(k + 1, 0, yaw, 0); VAULT.part(m, k + 1, cx + sx * off, y + sink, cz + sz * off, s);
            }
            float slam = (t - 6 - i * 0.7f) / 9f;
            if (slam > 0 && slam < 1) { line(m, cx - sx * 1.2f, 0.1f, cz - sz * 1.2f, cx + sx * 1.2f, 0.1f, cz + sz * 1.2f, 0.35f * (1 - slam), 0.35f * (1 - slam), alpha(STONE, 1 - slam), alpha(STONE, 1 - slam)); bits(m, cx, 0.3f, cz, 1.5f, slam, 0.12f, 6, i, STONED, STONE, 0.05f); }
        }
        float push = frac(t / 22f);
        ripple(m, 0, 0.5f, 0, 0, 1, 0, r * 1.05f, push, AMBER); band(m, 0, 0.05f, 0, 0, 1, 0, r * ease(t / 8), 0.1f, AMBER, left);
        for (int i = 0; i < 6; i++) { float a = i * TAU / 6, on = smooth((t - 12) / 5) * left; if (on > 0.04f) hole(m, cos(a) * r, 2.45f, sin(a) * r, -cos(a), 0, -sin(a), 0.42f * on * (1 + 0.3f * sin(t * 0.16f + i)), 0, AMBER, CYAN, on); }
    }

    /** Unlock: a great key lies in the ground and turns like the hand of a dial, and every small lock round the rim springs as it passes. */
    private void unlockDial(MagicMesh m, float t, float dur, float r) {
        float up = ease(t / 6), left = 1 - smooth((t - dur + 9) / 9), a = -0.5f + TAU * 0.75f * smooth((t - 4) / (dur * 0.55f));
        great(m, cos(a) * r * 0.9f, 0.22f, sin(a) * r * 0.9f, cos(a), 0, sin(a), r * 0.6f * up, PI / 2, left);
        band(m, 0, 0.07f, 0, 0, 1, 0, r * 0.97f * up, 0.14f, AMBER, left); band(m, 0, 0.08f, 0, 0, 1, 0, r * 0.22f * up, 0.09f, CYAN, left);
        for (int i = 0; i < 8; i++) {
            float g = i * TAU / 8 + 0.3f, open = smooth((t - 6 - i * 1.3f) / 4), x = cos(g) * r * 0.88f, z = sin(g) * r * 0.88f, y = 0.55f + 0.5f * open;
            padlock(m, x, y, z, 0.052f * up, (float) Math.atan2(-x, -z), open, left);
            if (open > 0.1f) { line(m, x, 0.1f, z, x, 0.1f + 3.2f * ease(open), z, 0.3f * (1 - open * 0.6f), 0.02f, alpha(i % 2 == 0 ? CYAN : GREEN, left * (1 - 0.5f * open)), alpha(AQUA, 0)); }
            line(m, cos(g) * r * 0.26f, 0.06f, sin(g) * r * 0.26f, cos(g) * r * 0.8f * up, 0.06f, sin(g) * r * 0.8f * up, 0.04f, 0.04f, alpha(GOLD1, left), alpha(GOLD1, left));
        }
        ripple(m, 0, 0.15f, 0, 0, 1, 0, r * 1.05f, (t - 8) / 18f, GREEN);
    }
    /** A padlock, its shackle lifted and thrown back by {@code open}. */
    private static void padlock(MagicMesh m, float x, float y, float z, float s, float yaw, float open, float left) {
        if (s * left < 0.004f) return;
        PaintFigure.rest(); PaintFigure.bend(0, 0, yaw, 0); LOCK.part(m, 0, x, y, z, s * left);
        PaintFigure.bend(1, 0, yaw + 1.2f * smooth((open - 0.4f) / 0.6f), 0); LOCK.part(m, 1, x, y + 4.5f * s * smooth(open * 2), z, s * left);
    }

    /** Locked Domain: a room with no door: walls of keyholes that all look inward rise round the spot, golden bars close over it, and the walls cut. */
    private void domain(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 10) / 10), s = 0.150f * r / 5.5f;
        for (int i = 0; i < 8; i++) {
            float a = i * TAU / 8, cx = cos(a) * r, cz = sin(a) * r, up = ease((t - i * 0.5f) / 9);
            if (up <= 0) continue;
            PaintFigure.rest();
            WALL.draw(m, cx, -(1 - up) * 28 * s, cz, s, (float) Math.atan2(-cx, -cz), 0, 0, 999, 0.1f, alpha(WHITE, left));
            float kx = cx * 0.97f, kz = cz * 0.97f, ky = 15.4f * s - (1 - up) * 28 * s, beat = frac((t - 10) / 20f);
            if (up > 0.9f) {
                m.halo(kx, ky, kz, -0.1f, 0.9f, alpha(CYAN, (0.35f + 0.45f * (1 - beat)) * left));
                line(m, kx, ky + 0.35f, kz, kx, ky - 0.75f, kz, 0.1f, 0.23f, alpha(AQUA, left), alpha(CYAN, left * 0.8f));
                line(m, cx, 27 * s, cz, cx * 0.16f, 34 * s, cz * 0.16f, 0.11f, 0.06f, alpha(GOLD1, left * ease((t - 10) / 8)), alpha(AMBER, left * ease((t - 10) / 8)));
                if (t > 10 && beat < 0.35f) { float e = beat / 0.35f, b = a + (i % 2 == 0 ? 0.55f : -0.55f); line(m, mix(kx, cos(b) * r * 0.15f, clamp(e * 1.6f - 0.6f)), mix(ky, 0.9f, clamp(e * 1.6f - 0.6f)), mix(kz, sin(b) * r * 0.15f, clamp(e * 1.6f - 0.6f)), mix(kx, -cos(b) * r * 0.7f, ease(e) * 0.8f), mix(ky, 1.0f, ease(e)), mix(kz, -sin(b) * r * 0.7f, ease(e) * 0.8f), 0.02f, 0.16f * (1 - e * 0.5f), alpha(CYAN, 0), alpha(WHITE, left * (1 - e))); }
            }
        }
        float lid = ease((t - 10) / 8) * left;
        if (lid > 0.04f) { gold(m, 0, 34 * s, 0, 0, 1, 0, r * 0.16f, 0.09f, t * 0.04f, lid); hole(m, 0, 34 * s, 0, 0.2f, 1, 0, r * 0.15f, t * 0.04f, AMBER, CYAN, lid); }
        band(m, 0, 0.05f, 0, 0, 1, 0, r * 0.92f * ease(t / 9), 0.14f, AMBER, left); band(m, 0, 0.06f, 0, 0, 1, 0, r * 0.55f * ease(t / 9), 0.09f, CYAN, left);
        for (int i = 0; i < 8; i++) { float g = i * TAU / 8 + TAU / 16 + t * 0.012f; line(m, cos(g) * r * 0.55f, 0.06f, sin(g) * r * 0.55f, cos(g) * r * 0.9f * ease(t / 9), 0.06f, sin(g) * r * 0.9f * ease(t / 9), 0.05f, 0.05f, alpha(DEEP, left), alpha(CYAN, left)); }
    }

    /** Key Armory: keys of every size rise in a crown behind you, point first, and hang there waiting for a lock. */
    private void armory(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 10) / 10);
        for (int i = 0; i < 9; i++) {
            float a = (i - 4) * 0.43f, up = ease((t - Math.abs(i - 4) * 1.4f) / 9), bob = 0.12f * sin(t * 0.11f + i * 1.9f);
            float x = -0.2f - cos(a) * r * 0.28f, z = sin(a) * r * 1.2f, y = 1.3f + (1.2f + 1.5f * cos(a)) * up + bob;
            if (up <= 0.02f) continue;
            float l = (i % 2 == 0 ? 1.9f : 1.25f) * up, beat = frac(t / 12f), mine = (int) (t / 12f) * 4 % 9 == i ? 1 : 0, go = mine * smooth(beat * 3) * 0.5f;
            float tx = x + l * 0.55f + go, ty = y - l * 0.14f;
            if (i % 3 == 0) spear(m, tx, ty, z, 1, -0.24f, 0, l, 0.2f, left); else if (i % 3 == 1) spike(m, tx, ty, z, 1, -0.24f, 0, l, 0.2f, left); else skull(m, tx, ty, z, 1, -0.24f, 0, l, 0.2f, left);
            m.halo(x, y, z, 0.3f, 0.45f * l, alpha(AMBER, 0.3f * left * up));
            line(m, x - l * 0.45f, y + l * 0.1f, z, x - l * 1.1f, y + l * 0.26f, z, 0.1f, 0.01f, alpha(GOLD1, 0.8f * left * up), alpha(GOLD1, 0));
            if (mine > 0 && beat < 0.7f) clang(m, tx, ty, z, 1, 0, 0, 0.15f, 0.9f, 0.09f, 8, t * 0.2f, AMBER, (1 - beat / 0.7f) * left);
        }
        for (int i = 0; i <= 14; i++) { float a = (i / 14f - 0.5f) * 3.7f; m.point(-0.2f - cos(a) * r * 0.36f, 1.15f + (1.2f + 1.5f * cos(a)) * ease(t / 9), sin(a) * r * 1.36f, 0.06f, alpha(GOLD1, 0.85f * left)); }
        m.ribbon(RIBBON, false, 0, 0.5f);
        band(m, 0, 0.05f, 0, 0, 1, 0, r * 0.7f * ease(t / 9), 0.06f, AMBER, left);
    }

    // ------------------------------------------------------------------ bursts
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        switch (spell) {
            case STRIKE -> strikeHit(m, t, dur, p / 1.5f);
            case SKELETON -> skeletonHit(m, t, dur, p / 1.2f);
            case BAPTISM -> baptismHit(m, t, dur, p / 1.2f);
            case PRISON -> prisonBreak(m, t, dur, p / 1.2f);
            case MASTER -> masterRise(m, t, dur, p);
            case UNLOCK -> unlockHit(m, t, dur, p / 1.1f);
            case DOMAIN -> domainKey(m, t, dur, p / 1.3f);
            case ARMORY -> armoryHit(m, t, dur, p / 1.1f);
            case ABIGAIL -> { if (p > 2) abigailOpen(m, t, dur, p / 3.5f); else if (p < 1.1f) abigailDoor(m, t, dur, p / 0.8f); else abigailHit(m, t, dur, p / 1.4f); }
            case DOOM -> { if (p > 2.5f) doomGate(m, t, dur, p / 3.2f); else if (p > 1.75f) doomBlast(m, t, dur, p / 2); else doomMouth(m, t, dur, p / 1.5f); }
            case GATE -> gateRise(m, t, dur, p / 1.3f);
            case GUARD -> guardCall(m, t, dur, p / 1.2f);
            case PICK -> pickHit(m, t, dur, p / 1.2f);
            default -> { return false; }
        }
        return true;
    }

    /** Where the spike ends it sticks and rings: the key shivers in the air while three golden rings clang off it. */
    private void strikeHit(MagicMesh m, float t, float dur, float q) {
        float e = t / dur, left = 1 - smooth((e - 0.72f) / 0.28f), shiver = 0.14f * sin(t * 3.4f) * (1 - e) * q;
        spike(m, 0.35f * q, shiver, 0, 1, -shiver * 0.4f, 0, 3.6f * q, 0.25f * sin(t * 3.4f) * (1 - e), left);
        for (int i = 0; i < 3; i++) { float g = (t - i * 3.2f) / 11f; if (g > 0 && g < 1) { gold(m, 0.3f, 0, 0, 1, 0, 0, (0.4f + 2.5f * ease(g)) * q, 0.24f * q * (1 - g * g), i * 0.7f, 1); band(m, 0.15f, 0, 0, 1, 0, 0, (0.4f + 2.5f * ease(g)) * q, 0.2f * q * (1 - g * g), AMBER, 1); ripple(m, 0.2f, 0, 0, 1, 0, 0, 3.2f * q * ease(g), g, AMBER); } }
        clang(m, -0.1f, 0, 0, 1, 0, 0, 0.3f * q, (2.2f + 2.6f * ease(e * 3)) * q, 0.75f * q * (1 - e), 10, 0.3f, AMBER, 1 - smooth(e * 1.5f));
        hole(m, 0.3f, (1.2f + 1.3f * ease(t / 5)) * q, 0, -1, 0, 0, 1.5f * q * ease(t / 4), 0, AMBER, BLACK, left);
        bits(m, 0, 0, 0, 3.2f * q, e * 1.15f, 0.28f * q, 16, 2, GOLD0, GOLD1, -0.95f);
        m.light(0, 0, 0, 1.6f * q, AMBER, 1 - smooth(e * 4));
    }

    /** A skeleton key arrives from three sides, drives in and turns: something in the flesh clicks open. */
    private void skeletonHit(MagicMesh m, float t, float dur, float q) {
        float e = t / dur, in = ease(t / 4), tw = smooth((t - 5) / 4), left = 1 - smooth((e - 0.7f) / 0.3f);
        for (int i = 0; i < 3; i++) {
            float a = i * TAU / 3 + 0.5f, y = i == 0 ? 0.75f : -0.05f, c = cos(a), d = sin(a), back = (0.3f + 1.6f * (1 - in) + 1.2f * smooth((e - 0.65f) / 0.35f)) * q;
            skull(m, c * back, (y + back * 0.55f) * q, d * back, -c, -y * 0.5f - 0.5f, -d, 3.4f * q, tw * PI, left);
        }
        if (t < 11) { m.facing(0, 0.6f, 0, EYE); clang(m, 0, 0.6f, 0, EYE[0], EYE[1], EYE[2], 0.5f * q, (1.4f + 2.2f * ease(t / 6)) * q, 0.5f * q * (1 - t / 11), 8, 0.6f, LILAC, 1 - smooth((t - 4) / 7)); }
        if (t > 8) {
            float g = (t - 8) / (dur - 8);
            m.facing(0, 0.3f, 0, EYE); clang(m, 0, 0.3f, 0, EYE[0], EYE[1], EYE[2], 0.4f * q, 3.0f * q * ease(g * 2), 0.24f * q * (1 - g), 12, 0.2f, VIOLET, 1 - smooth(g));
            hole(m, 0, 1.0f + 1.4f * q, 0, EYE[0], 0, EYE[2], 1.7f * q * ease(g * 4), 0, VIOLET, BLACK, 1 - smooth((g - 0.6f) / 0.4f));
            bits(m, 0, 0.3f, 0, 3.0f * q, g, 0.2f * q, 14, 7, BONED, BONE, -0.95f);
        }
        ripple(m, 0, -0.9f, 0, 0, 1, 0, 2.6f * q, e * 1.4f, LILAC); band(m, 0, -0.92f, 0, 0, 1, 0, 1.8f * q * ease(t / 5), 0.16f, VIOLET, left);
    }

    /** The key of Janus turns before the foe: their grimoire is raised, turns to stone from the foot up, cold stone closes on them and their magic is drawn back to you. */
    private void baptismHit(MagicMesh m, float t, float dur, float q) {
        float e = t / dur, left = 1 - smooth((e - 0.8f) / 0.2f), in = smooth((t - 4) / 4), tw = smooth((t - 9) / 3);
        if (t >= 5) {
            janus(m, -0.75f * q + 0.35f * in * q, 0.1f, 0, 1, 0, 0, 2.7f * q, PI * 0.5f + tw * PI * 0.5f, 1 - smooth((t - 17) / 4));
            hole(m, -0.55f * q, 0.8f, 0, -1, 0, 0, (1.4f + 0.6f * smooth((t - 12) / 3)) * q, tw * PI / 2, t < 12 ? CYAN : STONE, BLACK, (t < 5 ? 0 : 1) * (1 - smooth((t - 18) / 5)));
            if (t > 11 && t < 19) clang(m, -0.6f * q, 0.1f, 0, 1, 0, 0, 0.4f * q, 2.2f * q * ease((t - 11) / 5f), 0.14f * q, 12, 0.26f, STONE, 1 - (t - 11) / 8f);
        }
        float rise = ease((t - 3) / 5), stone = smooth((t - 11) / 9), y = 1.0f + 1.15f * rise, h = 1.6f * q, s = h / 17.4f;
        if (t > 3) {
            float front = y - h * 0.62f + h * 1.25f * stone;
            PaintFigure.rest(); if (stone < 1) BOOK.draw(m, 0.2f, y, 0, s, -PI / 2 + 0.25f * sin(t * 0.1f), 0, front, 999, 0.05f, alpha(WHITE, left));
            if (stone > 0) STONEBOOK.draw(m, 0.2f, y, 0, s, -PI / 2 + 0.25f * sin(t * 0.1f), 0, -999, front, 0.05f, alpha(WHITE, left));
            if (stone < 1 && stone > 0) line(m, 0.0f, front, -0.7f * q, 0.0f, front, 0.7f * q, 0.09f, 0.09f, alpha(WHITE, 0.9f), alpha(WHITE, 0.9f));
            for (int k = 0; k < 17; k++) { float a = k * TAU / 16; X[k] = 0.2f + cos(a) * 1.3f * q; Y[k] = y + sin(a) * 0.35f * q; Z[k] = sin(a) * 1.3f * q; }
            chain(m, 17, 0.8f * q, 18, STONED, STONE, WHITE, frac(t * 0.03f), 0, left * smooth((t - 14) / 4));
        }
        for (int i = 0; i < 9; i++) {                                                        // the stone that creeps up them
            float a = i * TAU / 9 + 0.2f, g = ease((t - 9 - (i % 3)) / 7), R = 1.45f * q;
            if (g > 0) point3(m, cos(a) * R, -1.0f, sin(a) * R, -cos(a) * 0.25f * R * g, (2.0f + 1.5f * rnd(i, 5)) * q * g * left, -sin(a) * 0.25f * R * g, 0.34f * q * g, 0.3f * q * g, 0.35f, 0.7f, 4, a, STONED, STONE, 1);
        }
        for (int i = 0, n = m.some(16, 8); i < n; i++) {                                       // the magic drawn back to the one who locked it
            float f = (t - 12 - i * 0.5f) / 11f; if (f <= 0 || f >= 1) continue;
            float a = i * 2.4f, r = 0.9f * q * sin(PI * f) + 0.15f, x = -f * 3.6f * q;
            m.streak(SPARK, false, x + 0.7f * q, sin(a) * r + 0.3f, cos(a) * r, -0.7f * q, 0, 0, 0.12f * q, alpha(CYAN, 0), alpha(i % 2 == 0 ? AQUA : AMBER, sin(PI * f)));
        }
        ripple(m, 0, -0.9f, 0, 0, 1, 0, 3.2f * q, (t - 10) / 14f, STONE); band(m, 0, -0.93f, 0, 0, 1, 0, 1.9f * q * smooth((t - 8) / 6), 0.14f, STONE, left);
    }

    /** The key turns and the keyhole breaks apart: black and gold pieces burst out and the key is flung away. */
    private void prisonBreak(MagicMesh m, float t, float dur, float q) {
        float e = t / dur, left = 1 - smooth((e - 0.7f) / 0.3f);
        m.facing(0, 0, 0, EYE); float ax = EYE[3], az = EYE[5];
        if (t < 4) slab(m, 0, -1.0f, 0, ax, az, 3.2f * q * (1 + 0.12f * t), t, 1 - smooth(t / 4f));
        for (int i = 0, n = m.some(18, 9); i < n; i++) {                                       // pieces of the door
            float a = i * 2.39996f, u = 1 - 2 * (i + 0.5f) / n, c = (float) Math.sqrt(1 - u * u), d = (0.3f + 2.9f * ease(e * 1.4f) * (0.6f + 0.6f * rnd(i, 1))) * q, g = e * 8 + i, S = (0.42f + 0.32f * rnd(i, 2)) * q * left;
            float x = cos(a) * c * d, y = Math.max(-0.9f, 0.3f + u * d + 1.2f * e - 3.4f * e * e), z = sin(a) * c * d;
            if (i % 2 == 0) { box(m, x, y, z, cos(g) * S, sin(g) * S, 0, -sin(g) * S * 0.55f, cos(g) * S * 0.55f, 0, 0, 0, S * 0.22f, BLACK, 0xFF10283A, 1); box(m, x - sin(g) * S * 0.62f, y + cos(g) * S * 0.62f, z, cos(g) * S * 1.05f, sin(g) * S * 1.05f, 0, -sin(g) * S * 0.12f, cos(g) * S * 0.12f, 0, 0, 0, S * 0.27f, GOLD0, GOLD1, 1); }
            else box(m, x, y, z, cos(g) * S * 1.4f, sin(g) * S * 1.4f, 0, -sin(g) * S * 0.22f, cos(g) * S * 0.22f, 0, 0, 0, S * 0.22f, GOLD0, GOLD1, 1);
        }
        great(m, ax * 2.5f * ease(e) * q, 1.0f + 2.6f * e - 3 * e * e, az * 2.5f * ease(e) * q, cos(e * 9), sin(e * 9), 0.2f, 1.8f * q, e * 6, left);
        for (int s = 0; s < 2; s++) hole(m, 0, 0.5f, 0, s == 0 ? EYE[0] : ax, 0, s == 0 ? EYE[2] : az, (0.6f + 2.4f * ease(e * 1.8f)) * q, 0, CYAN, alpha(DEEP, 0), 1 - smooth(e * 2));
        clang(m, 0, 0.5f, 0, EYE[0], EYE[1], EYE[2], 0.5f * q, (1.6f + 2.4f * ease(e * 2)) * q, 0.3f * q * (1 - e), 14, 0.1f, CYAN, 1 - smooth(e * 1.6f));
        ripple(m, 0, -0.9f, 0, 0, 1, 0, 3.4f * q, e * 1.5f, AMBER); m.light(0, 0.3f, 0, 2.2f * q, CYAN, 1 - smooth(e * 4));
    }

    /** The master key comes down over your head, turns once in a crown of light and is yours. */
    private void masterRise(MagicMesh m, float t, float dur, float p) {
        float e = t / dur, down = ease(t / 9), left = 1 - smooth((e - 0.75f) / 0.25f), y = 2.0f - 0.9f * down;
        great(m, 0, y, 0, 0, -1, 0.001f, 2.1f * p * ease(t / 4), TAU * smooth((t - 6) / 12), left);
        for (int i = 0, n = 14; i < n; i++) { float a = i * TAU / n + t * 0.02f, R = (1.2f + 1.3f * ease((t - 8) / 10f)) * p * (i % 2 == 0 ? 1 : 0.75f), on = smooth((t - 8) / 4) * left; line(m, cos(a) * 0.55f, y + 1.3f + sin(a) * 0.1f, sin(a) * 0.55f, cos(a) * R, y + 1.3f + 0.45f * sin(i * 2.1f), sin(a) * R, 0.12f, 0.01f, alpha(AMBER, on), alpha(GOLD1, 0)); }
        gold(m, 0, y + 1.6f, 0, 0, 1, 0, 0.9f * p * down, 0.08f, t * 0.1f, left); ripple(m, 0, -0.9f, 0, 0, 1, 0, 2.6f * p, (t - 6) / 16f, AMBER);
        for (int i = 0; i < 2; i++) swirl(m, -1, 2.8f * ease(t / 12), 1.15f, 0.7f, 2, t * 0.2f + i, 0.17f, AMBER, AMBER, left * 0.9f);
    }

    /** A padlock over the head springs open, the chains about the body break and fall, and green-gold light rises off them. */
    private void unlockHit(MagicMesh m, float t, float dur, float q) {
        float e = t / dur, left = 1 - smooth((e - 0.75f) / 0.25f), open = smooth((t - 6) / 5), fall = clamp((t - 9) / 14f);
        m.facing(0, 1.9f, 0, EYE); float yaw = (float) Math.atan2(EYE[0], EYE[2]);
        padlock(m, 0, 1.75f * q - fall * fall * 0.6f, 0, 0.078f * q * ease(t / 4), yaw, open, left);
        if (t > 3 && t < 9) spike(m, EYE[0] * 0.35f, 1.6f * q, EYE[2] * 0.35f, -EYE[0], 0, -EYE[2], 1.3f * q, (t - 3) * 0.3f, 1);
        for (int c = 0; c < 2; c++) {
            float y = c == 0 ? 0.35f : -0.35f;
            for (int half = 0; half < 2; half++) {
                float fly = ease(fall) * 1.8f * q, a0 = c * 0.8f + half * PI, mid = a0 + PI / 2;
                for (int k = 0; k < 8; k++) { float a = a0 + k * (PI - 0.16f) / 7; X[k] = cos(a) * 0.72f * q + cos(mid) * fly; Y[k] = y + (c == 0 ? 0.22f : -0.22f) * sin(a * 2) * (1 - fall) - fall * fall * (1.2f + k * 0.04f); Y[k] = Math.max(-0.92f, Y[k]); Z[k] = sin(a) * 0.72f * q + sin(mid) * fly; }
                chain(m, 8, 0.62f * q, 9, 0xFF2A2430, 0xFFB0A690, GLINT, frac(t * 0.05f), 0, left);
            }
        }
        if (t > 8) {
            float g = (t - 8) / (dur - 8);
            clang(m, 0, 1.9f * q, 0, EYE[0], EYE[1], EYE[2], 0.4f * q, 1.8f * q * ease(g * 2), 0.11f * q, 12, 0, GREEN, 1 - smooth(g * 1.5f));
            for (int i = 0, n = m.some(9, 5); i < n; i++) { float f = clamp(g * 1.4f - 0.04f * i), a = i * 2.4f, R = 1.15f * q, x = cos(a) * R, z = sin(a) * R, y = -0.7f + 2.8f * f, sz = 0.17f * q * sin(PI * f); if (sz > 0.01f) { box(m, x, y, z, 0, sz, 0, EYE[3] * sz * 0.33f, 0, EYE[5] * sz * 0.33f, EYE[0] * 0.05f, 0, EYE[2] * 0.05f, 0xFF1C8A3A, GREEN, 1); box(m, x, y, z, 0, sz * 0.33f, 0, EYE[3] * sz, 0, EYE[5] * sz, EYE[0] * 0.05f, 0, EYE[2] * 0.05f, 0xFF1C8A3A, GREEN, 1); } }
            ripple(m, 0, -0.9f, 0, 0, 1, 0, 2.2f * q, g, GREEN);
        }
    }

    /** Locked Domain is closed: a great key drops from above into the middle of the room, stands in its keyhole and turns. */
    private void domainKey(MagicMesh m, float t, float dur, float q) {
        float e = t / dur, down = smooth(t / 9), left = 1 - smooth((e - 0.75f) / 0.25f), y = 8.0f - 8.8f * down * down;
        great(m, 0, y, 0, 0, -1, 0.001f, 6.4f * q, smooth((t - 12) / 7) * PI / 2, left);
        hole(m, 0, -0.9f, 0, 0, 1, 0.001f, 2.8f * q * ease(t / 6), smooth((t - 12) / 7) * PI / 2, AMBER, BLACK, left);
        if (t > 9) { float g = (t - 9) / (dur - 9); ripple(m, 0, -0.85f, 0, 0, 1, 0, 4.5f * q, g, AMBER); gold(m, 0, -0.75f, 0, 0, 1, 0, (0.6f + 3.2f * ease(g)) * q, 0.14f * (1 - g), 0, 1); bits(m, 0, -0.6f, 0, 2.6f * q, g, 0.16f, 14, 9, STONED, STONE, -0.95f); }
        for (int i = 0; i < 2; i++) line(m, 0, y + 6.0f + i, 0, 0, y + 9 + i, 0, 0.5f - 0.18f * i, 0.01f, alpha(i == 0 ? AMBER : WHITE, 1 - smooth((t - 8) / 6)), alpha(GOLD1, 0));
    }

    /** A key-spear drops into its mark from above and pins it: a square of gold snaps shut round its feet. */
    private void armoryHit(MagicMesh m, float t, float dur, float q) {
        float e = t / dur, in = ease(t / 3), left = 1 - smooth((e - 0.65f) / 0.35f);
        spear(m, -0.15f * in, 0.6f - 0.9f * in, 0, 0.32f, -1, 0.1f, 4.4f * q, t * 0.1f, left);
        float s = (2.5f - 1.0f * smooth((t - 3) / 4)) * q, on = smooth((t - 2) / 3) * left;
        for (int i = 0; i < 4; i++) { float a = i * PI / 2 + 0.4f, b = a + PI / 2; line(m, cos(a) * s, -0.9f, sin(a) * s, cos(b) * s, -0.9f, sin(b) * s, 0.2f * q, 0.2f * q, alpha(AMBER, on), alpha(AMBER, on)); box(m, cos(a) * s, -1 + 0.6f * q * on, sin(a) * s, 0.17f * q, 0, 0, 0, 0.6f * q * on, 0, 0, 0, 0.17f * q, GOLD0, GOLD1, on); line(m, cos(a) * s, 0, sin(a) * s, cos(a) * s, 2.2f * q * on, sin(a) * s, 0.16f * q, 0.01f, alpha(AMBER, on * (1 - e)), alpha(GOLD1, 0)); }
        if (t > 2) { float g = (t - 2) / (dur - 2); clang(m, 0, -0.1f, 0, 0.2f, 1, 0.1f, 0.25f * q, 3.0f * q * ease(g * 2), 0.3f * q * (1 - g), 10, 0.4f, AMBER, 1 - smooth(g * 1.5f)); bits(m, 0, -0.2f, 0, 2.6f * q, g, 0.18f * q, 10, 12, GOLD0, GOLD1, -0.95f); }
    }

    /** The space behind the doors opens: a ring of violet light stands behind you and the two-faced watcher looks out of it, both ways. */
    private void abigailOpen(MagicMesh m, float t, float dur, float q) {
        float up = ease(t / 9), left = 1 - smooth((t - dur + 10) / 10);
        fig(m, MASK, -0.5f, 1.3f + 0.7f * up + 0.1f * sin(t * 0.1f), 0, 0, 0, 1, 0.075f * q * up, 0, left);
        float cy = 1.2f, R = 2.5f * q * up;
        gold(m, -0.7f, cy, 0, 1, 0, 0, R, 0.09f, t * 0.03f, left); hoop(m, -0.75f, cy, 0, 1, 0, 0, R * 1.14f, 0.05f, 0.04f, -t * 0.05f, 32, PLUM, VIOLET, left);
        for (int s = 0; s < 4; s++) { for (int i = 0; i < 14; i++) { float f = i / 13f, a = s * PI / 2 - t * 0.13f + f * 3.4f, rr = R * (1 - f * 0.85f); int c = s == 0 ? 0xFFFF7A20 : s == 1 ? 0xFF8CD8FF : s == 2 ? 0xFFFFE040 : 0xFF58E090; m.point(-0.68f, cy + sin(a) * rr, cos(a) * rr, 0.15f * q * sin(PI * Math.min(1, 0.1f + f)), alpha(c, left * up * 0.85f)); } m.ribbon(RIBBON, false, 0, 0.5f); }
        for (int i = 0; i < 6; i++) { float a = i * TAU / 6 + t * 0.03f; spike(m, -0.6f, cy + sin(a) * R * 1.3f, cos(a) * R * 1.3f, 0, sin(a), cos(a), 1.0f * q * up, PI / 2, left); }
        band(m, 0, -0.93f, 0, 0, 1, 0, 3.4f * q * up, 0.14f, VIOLET, left); band(m, 0, -0.92f, 0, 0, 1, 0, 2.4f * q * up, 0.08f, AMBER, left);
        ripple(m, 0, -0.85f, 0, 0, 1, 0, 4.2f * q, t / 20f, LILAC);
    }

    /** One of the doors in the air: it swings open on the stolen magic and lets it go. */
    private void abigailDoor(MagicMesh m, float t, float dur, float q) {
        float up = ease(t / 4), left = 1 - smooth((t - dur + 7) / 7), open = smooth((t - 3) / 5), s = 0.047f * q * (0.5f + 0.5f * up);
        door(m, 0, -19 * s, 0, PI / 2, s, open * 1.8f, -999, 999, left, 1);
        int c = (int) (t / 4) % 4 == 0 ? 0xFFFF7A20 : (int) (t / 4) % 4 == 1 ? 0xFF8CD8FF : (int) (t / 4) % 4 == 2 ? 0xFFFFE040 : 0xFF58E090;
        if (open > 0.05f) {
            for (int k = 0; k < 2; k++) { for (int i = 0; i < 12; i++) { float f = i / 11f, a = k * PI + f * 6 - t * 0.4f, rr = 0.55f * q * open * (1 - f); m.point(-0.08f, sin(a) * rr * 1.25f, cos(a) * rr, 0.14f * q * (1 - f * 0.5f), alpha(blend(c, WHITE, f), left)); } m.ribbon(RIBBON, false, 0, 0.5f); }
            m.halo(0, 0, 0, -0.2f, 1.1f * q * open, alpha(c, 0.6f * left));
        }
        gold(m, -0.2f, 0, 0, 1, 0, 0, 1.15f * q * up, 0.045f, t * 0.12f, left);
        ripple(m, 0.2f, 0, 0, 1, 0, 0, 1.7f * q, (t - 4) / 10f, LILAC);
    }

    /** All four at once: flame licks up, ice spikes out, lightning cracks and a ring of wind turns round the mark. */
    private void abigailHit(MagicMesh m, float t, float dur, float q) {
        float e = t / dur, g = ease(e * 2.4f), left = 1 - smooth((e - 0.6f) / 0.4f);
        for (int i = 0; i < 4; i++) { float a = -0.9f + i * 0.6f; tongue(m, cos(a) * 1.0f * q, sin(a) * 1.0f * q, (2.6f + 1.2f * rnd(i, 1)) * q * g * left, 0.65f * q, t, i, 0xFFD02A06, 0xFFFFB02E); }
        for (int i = 0; i < 5; i++) { float a = 2.2f + i * 0.45f, c = cos(a), d = sin(a); point3(m, c * 0.3f, -0.6f, d * 0.3f, c * 2.4f * q * g, (0.9f + 2.0f * rnd(i, 4)) * q * g * left, d * 2.4f * q * g, 0.42f * q * left, 0.1f, 0.3f, 1, 4, i, 0xFF2E78C8, 0xFFE8FAFF, 1); }
        for (int i = 0; i < 3; i++) if (((int) t + i) % 3 != 0) { float a = i * TAU / 3 + 1; FlowParts.bolt(m, 0, 4.0f * q, 0, cos(a) * 2.4f * q, -0.9f, sin(a) * 2.4f * q, 0.9f * q, 0.13f * q, i * 7 + (int) t, left, 0xFFFFD820, WHITE); }
        swirl(m, -0.9f, 3.2f * q * g, 2.7f * q, 1.7f * q, 3, t * 0.45f, 0.3f * q, 0xFF3FCF78, 0xFFE8FFE8, left);
        m.facing(0, 0.3f, 0, EYE); hole(m, 0, 1.4f, 0, EYE[0], 0, EYE[2], 1.6f * q * g, 0, AMBER, alpha(PLUM, 0), 1 - smooth(e * 2));
        ripple(m, 0, -0.9f, 0, 0, 1, 0, 2.6f * q, e * 1.4f, LILAC);
    }

    /** Doom's Gate: the great gate stands, a key as tall as a man turns in its lock, the leaves swing back and the night behind them gathers. */
    private void doomGate(MagicMesh m, float t, float dur, float q) {
        float up = ease(t / 12), left = 1 - smooth((t - dur + 9) / 9), s = 0.125f * q, foot = -1.65f, y = foot - (1 - up) * 7, open = smooth((t - 27) / 14);
        PaintFigure.rest(); PaintFigure.bend(1, 0, -1.95f * open, 0); PaintFigure.bend(2, 0, 1.95f * open, 0);
        GATEF.draw(m, 0, y, 0, s, PI / 2, 0, foot - 0.3f, 999, 0.3f, alpha(WHITE, left));
        float kin = ease((t - 8) / 12), tw = smooth((t - 20) / 6);
        if (t > 8 && t < 34) great(m, -0.15f - 1.9f * (1 - kin), y + 21 * s, 0, 1, 0, 0, 2.3f * q, tw * PI, 1 - smooth((t - 28) / 6));
        if (t > 20 && t < 34) clang(m, -0.5f, y + 21 * s, 0, 1, 0, 0, 0.4f, 0.6f + 2.2f * ease((t - 22) / 8), 0.13f, 12, 0.3f, ROSE, 1 - smooth((t - 24) / 10));
        if (open > 0.05f) {                                                                  // the night behind: wound rings that draw to a bright core
            float charge = smooth((t - 32) / 18), cy = y + 15 * s;
            for (int k = 0; k < 4; k++) { for (int i = 0; i < 18; i++) { float f = i / 17f, a = k * PI / 2 + f * 5 - t * 0.28f, rr = 13.5f * s * open * (1 - f * 0.9f); m.point(0.25f, cy + sin(a) * rr * 1.3f, cos(a) * rr, 0.34f * q * (1 - f * 0.6f), alpha(k % 2 == 0 ? VIOLET : f > 0.6f ? ROSE : PLUM, left * open * 0.9f)); } m.ribbon(RIBBON, false, 0, 0.5f); }
            if (charge > 0) { m.orb(MOON, false, 0.1f, cy, 0, 0.75f * q * charge * left, t * 0.2f, alpha(PLUM, left), EVEN, 8); m.halo(0, cy, 0, 0.2f, 1.9f * q * charge, alpha(VIOLET, 0.7f * left)); m.halo(-0.6f * q, cy, 0, 0, 0.55f * q * charge, alpha(WHITE, left));
                for (int i = 0, n = m.some(14, 7); i < n; i++) { float f = frac(t / 9f + i / (float) n), a = i * 2.4f, rr = 4.2f * q * (1 - f); m.streak(SPARK, false, -0.4f - 1.5f * (1 - f), cy + sin(a) * rr, cos(a) * rr, 0.2f, -sin(a) * 0.7f * q, -cos(a) * 0.7f * q, 0.09f * q, alpha(VIOLET, 0), alpha(LILAC, charge * sin(PI * f) * left * (1 - smooth((t - 50) / 4)))); }
            }
        }
        band(m, 0, foot + 0.07f, 0, 0, 1, 0, 3.4f * q * up, 0.18f, VIOLET, left); ripple(m, 0, foot + 0.15f, 0, 0, 1, 0, 5.5f * q, t / 16f, VIOLET);
        for (int sd = -1; sd < 2; sd += 2) { for (int k = 0; k < 9; k++) { float f = k / 8f; X[k] = -1.2f * sin(PI * f) * 0 - 1.9f * f; Y[k] = foot + 34 * s * (1 - f) * up + 0.1f - 0.5f * sin(PI * f); Z[k] = sd * (18.5f * s + 1.3f * f); } chain(m, 9, 1.2f, 16, 0xFF18141E, 0xFF6A6478, LILAC, frac(t * 0.04f), 0, left * up); }
        if (t > 49 && t < 62) clang(m, -0.1f, y + 15 * s, 0, 1, 0, 0, 0.8f, 2.0f + 4 * ease((t - 49) / 8f), 0.28f, 16, 0.2f, VIOLET, 1 - smooth((t - 52) / 10));
    }

    /** The mouth of the beam: rings of violet and gold are thrown off the doorway as it fires. */
    private void doomMouth(MagicMesh m, float t, float dur, float q) {
        float e = t / dur;
        for (int i = 0; i < 3; i++) { float g = (t - i * 4) / 16f; if (g > 0 && g < 1) { gold(m, 0.4f + 1.5f * g, 0, 0, 1, 0, 0, (1.2f + 2.6f * ease(g)) * q, 0.18f * q * (1 - g), i, 1); ripple(m, 0.2f, 0, 0, 1, 0, 0, 4.8f * q * ease(g), g, VIOLET); } }
        bits(m, 0.5f, 0, 0, 3.6f * q, e * 1.2f, 0.22f * q, 16, 5, PLUM, VIOLET, -1.65f);
    }

    /** Where the beam ends: a seven-block burst: night swells out of a great keyhole, black spikes and gold shards fly, the ground rings. */
    private void doomBlast(MagicMesh m, float t, float dur, float q) {
        float e = t / dur, g = ease(t / 9), left = 1 - smooth((e - 0.55f) / 0.45f), R = 6.6f * q;
        m.facing(0, 1, 0, EYE); float nx = EYE[0], nz = EYE[2], nl = Math.max(0.01f, len(nx, 0, nz)); nx /= nl; nz /= nl;
        if (t < 14) { float k = 1 - smooth((t - 6) / 8); m.shell(FLAME, false, 0, 0.5f, 0, R * 0.75f * g, t * 0.1f, alpha(VIOLET, 0.95f * k), RIM); m.shell(FLAME, false, 0, 0.5f, 0, R * 0.45f * g, -t * 0.14f, alpha(PLUM, 0.9f * k), EVEN); m.light(0, 0.5f, 0, R * 0.55f * g, WHITE, k * (1 - smooth(t / 9f))); }
        hole(m, nx * 0.5f, 1.8f * q, nz * 0.5f, nx, 0, nz, 3.4f * q * ease(t / 6) * (1 + 0.15f * e), 0, ROSE, BLACK, left);
        for (int i = 0, n = m.some(18, 10); i < n; i++) {                                      // towers of night out of the ground
            float a = i * 2.39996f, d = R * (0.2f + 0.75f * rnd(i, 3)) * g, h = (4.0f + 5 * rnd(i, 4)) * q * ease((t - 1 - i % 4) / 6f) * left;
            if (h > 0.05f) point3(m, cos(a) * d, -1, sin(a) * d, cos(a) * h * 0.4f, h, sin(a) * h * 0.4f, 0.42f * q * left, 0.5f * q * left, 0.2f, 1, 4, a, PLUM, i % 3 == 0 ? ROSE : VIOLET, 1);
        }
        bits(m, 0, 0.6f, 0, R, e * 1.15f, 0.34f * q, 20, 11, GOLD0, GOLD1, -0.95f);
        ripple(m, 0, -0.85f, 0, 0, 1, 0, 7.4f * q, t / 16f, VIOLET); ripple(m, 0, -0.8f, 0, 0, 1, 0, 6.0f * q, (t - 5) / 18f, AMBER); band(m, 0, -0.9f, 0, 0, 1, 0, R * g, 0.35f * left, VIOLET, left);
    }

    /** Gate of Keys rises: the ground breaks, a tall keyhole of light stands behind it and the four stolen elements take up their rounds. */
    private void gateRise(MagicMesh m, float t, float dur, float q) {
        float e = t / dur, g = ease(t / 8), left = 1 - smooth((e - 0.72f) / 0.28f), foot = -1.4f;
        for (int i = 0; i < 10; i++) { float a = i * TAU / 10 + 0.2f, d = 1.7f * q, h = (0.7f + 1.0f * rnd(i, 2)) * q * g * left; point3(m, cos(a) * d, foot - 0.1f, sin(a) * d, cos(a) * h * 0.55f, h, sin(a) * h * 0.55f, 0.28f * q * left, 0.3f * q * left, 0.3f, 0.8f, 4, a, PLUM, 0xFF9060C8, 1); }
        bits(m, 0, foot + 0.3f, 0, 3.0f * q, e * 1.1f, 0.2f * q, 14, 6, 0xFF2A1248, 0xFF7A50B0, foot);
        m.facing(0, 1, 0, EYE); float nx = EYE[0], nz = EYE[2];
        hole(m, -nx * 1.0f, 1.2f * q + 0.2f, -nz * 1.0f, nx, 0, nz, 2.6f * q * g, 0, AMBER, alpha(VIOLET, 0.55f), left);
        for (int i = 0; i < 4; i++) {
            float a = i * PI / 2 + t * 0.17f, R = 2.3f * q * g, x = cos(a) * R, z = sin(a) * R, y = 0.2f + 0.5f * sin(t * 0.2f + i * 2);
            int c = i == 0 ? 0xFFFF6A10 : i == 1 ? 0xFF70C8FF : i == 2 ? 0xFFFFDC20 : 0xFF30D070;
            if (i == 0) lumpFire(m, x, y, z, 0.34f * q * left, t); else if (i == 1) crystal(m, x, y - 0.35f * q, z, 0, 0.8f * q, 0, 0.2f * q, t * 0.2f, 0xFF2E78C8, 0xFFE8FAFF, left); else if (i == 2) { m.orb(MOON, false, x, y, z, 0.16f * q * left, 0, c, EVEN, 8); for (int k = 0; k < 3; k++) FlowParts.bolt(m, x, y, z, x + way(k, 3, 0) * 0.65f * q, y + way(k, 3, 1) * 0.65f * q, z + way(k, 3, 2) * 0.65f * q, 0.25f * q, 0.035f * q, k + (int) (t / 2) * 5, left, c, WHITE); } else for (int k = 0; k < 2; k++) band(m, x, y + 0.1f - k * 0.2f, z, sin(t * 0.3f) * 0.3f, 1, 0, (0.3f - k * 0.08f) * q, 0.08f * q, c, left);
            for (int k = 0; k < 8; k++) { float b = a - k * 0.14f; m.point(cos(b) * R, y, sin(b) * R, 0.16f * q * (1 - k / 8f), alpha(c, left * (1 - k / 8f))); }
            m.ribbon(RIBBON, false, 0, 0.5f);
        }
        for (int i = 0; i < 4; i++) { float f = clamp((t - 2 - i * 2) / 16f); if (f > 0 && f < 1) { float a = i * PI / 2 + 0.8f; spike(m, cos(a) * 1.2f * q, foot + 4.8f * ease(f) * q, sin(a) * 1.2f * q, 0, 1, 0.001f, 1.2f * q, f * 7, 1 - smooth((f - 0.6f) / 0.4f)); } }
        ripple(m, 0, foot + 0.1f, 0, 0, 1, 0, 3.3f * q, e * 1.5f, VIOLET); band(m, 0, foot + 0.06f, 0, 0, 1, 0, 2.2f * q * g, 0.11f, AMBER, left);
    }
    private static void lumpFire(MagicMesh m, float x, float y, float z, float r, float t) {
        if (r < 0.02f) return; FlowSoft.lump(m, x, y, z, r, 0.85f, 0xFF4A1A10, 3, t);
    }

    /** Key Guard is called: the lock on your back shows, a dial opens under you and three blades of light sweep out to where the great keys will ride. */
    private void guardCall(MagicMesh m, float t, float dur, float q) {
        float e = t / dur, g = ease(t / 10), left = 1 - smooth((e - 0.72f) / 0.28f), R = 1.9f * q * g;
        hole(m, -0.6f, 2.15f, 0, 1, 0, 0, 0.85f * q * g, 0, VIOLET, PLUM, left);
        gold(m, -0.65f, 2.2f, 0, 1, 0, 0, 1.0f * q * g, 0.06f, t * 0.12f, left);
        for (int i = 0; i < 3; i++) {
            float a = i * TAU / 3 + t * 0.25f;
            for (int o = 0; o < 2; o++) { for (int k = 0; k < 12; k++) { float f = k / 11f, b = a - f * 1.8f; m.point(cos(b) * R, 0.45f + 0.35f * sin(b * 2), sin(b) * R, (o == 0 ? 0.34f : 0.11f) * q * (1 - f), alpha(o == 0 ? (i % 2 == 0 ? VIOLET : AMBER) : WHITE, left * (1 - f * f))); } m.ribbon(RIBBON, false, 0, 0.5f); }
            spike(m, cos(a + 0.45f) * R, 0.45f + 0.35f * sin((a + 0.45f) * 2), sin(a + 0.45f) * R, -sin(a), 0, cos(a), 1.3f * q, a * 2, (1 - smooth((t - 12) / 8)));
        }
        band(m, 0, -0.93f, 0, 0, 1, 0, R * 1.2f, 0.12f, VIOLET, left); band(m, 0, -0.92f, 0, 0, 1, 0, R * 0.7f, 0.06f, AMBER, left);
        for (int i = 0; i < 6; i++) { float a = i * TAU / 6 - t * 0.04f; line(m, cos(a) * R * 0.7f, -0.9f, sin(a) * R * 0.7f, cos(a) * R * 1.2f, -0.9f, sin(a) * R * 1.2f, 0.05f, 0.05f, alpha(AMBER, left), alpha(VIOLET, left)); }
        ripple(m, 0, -0.85f, 0, 0, 1, 0, 3.0f * q, e * 1.5f, LILAC);
    }

    /** The pick finds the lock on them: a brass lock springs, pin after pin jumps, and the blessing that was round them shatters like glass. */
    private void pickHit(MagicMesh m, float t, float dur, float q) {
        float e = t / dur, left = 1 - smooth((e - 0.75f) / 0.25f), in = ease(t / 4), tw = smooth((t - 9) / 4), s = 0.17f * q * (0.6f + 0.4f * in);
        float y = 1.7f;
        PaintFigure.rest(); PaintFigure.bend(0, 0, 0, -tw * PI / 2);
        PLUG.draw(m, -0.55f, y, 0, s, -PI / 2, 0, -999, 999, 0.1f, alpha(WHITE, left));
        for (int i = 0; i < 5; i++) { float pop = smooth((t - 4 - i * 1.3f) / 3) - 0.35f * smooth((t - 12 - i * 1.3f) / 4); PaintFigure.bend(i, 0, -PI / 2, 0); PINS.part(m, i, -0.55f, y + pop * 6 * s, 0, s * left); }
        key(m, PICKF, 20, 38, -0.9f + 0.45f * in - 0.35f, y - 0.05f + 0.06f * sin(t * 2.6f) * (1 - tw), 0, 1, 0.12f, 0, 4.2f * q, tw * PI, left);
        float g = clamp((t - 9) / (dur - 9)), R = 2.6f * q;
        if (g <= 0) { m.shell(SOFT, false, 0, 0.3f, 0, R * in, t * 0.1f, alpha(0xFFFFD878, 0.85f), RIM); }
        else for (int i = 0, n = m.some(20, 10); i < n; i++) {                                 // the shell breaks: flat pieces of gold glass fall
            float u = 1 - 2 * (i + 0.5f) / n, a = i * 2.39996f, c = (float) Math.sqrt(1 - u * u), d = R * (1 + 1.1f * ease(g)), x = cos(a) * c * d, z = sin(a) * c * d, Y = Math.max(-0.92f, 0.1f + u * R + u * R * ease(g) - 2.6f * g * g), k = 0.8f * q * (1 - g), gg = g * 7 + i;
            m.point(x - cos(gg) * k, Y - sin(gg) * k, z, 0.01f, alpha(GLINT, 1 - g)); m.point(x, Y, z, k * 0.62f, alpha(i % 3 == 0 ? CYAN : AMBER, 1 - g)); m.point(x + cos(gg) * k, Y + sin(gg) * k, z, 0.01f, alpha(GLINT, 1 - g)); m.ribbon(RIBBON, false, 0, 0.5f);
        }
        if (t > 9) { clang(m, -0.6f, y, 0, 1, 0, 0, 0.5f * q, 3.2f * q * ease(g * 2), 0.26f * q * (1 - g), 12, 0.2f, AQUA, 1 - smooth(g * 1.8f)); ripple(m, 0, -0.9f, 0, 0, 1, 0, 2.2f * q, g, STEEL); }
    }
}
