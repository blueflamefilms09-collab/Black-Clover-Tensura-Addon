package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Shakudo Magic, one drawing for each spell: black-violet lacquered alloy with gold inlay (sword guards, dragons, cranes, waves, clouds, a kiln, armour). */
final class ShakudoSpells extends MagicArt {
    private static final String[] PAGES = {"attribute_bolt", "attribute_cut", "attribute_field", "attribute_domain", "attribute_guard", "shakudo_lance", "shakudo_golem", "shakudo_bulwark",
            "shakudo_plate_armor", "shakudo_colossus", "gilded_darts", "patina_step", "inlay_snare", "black_gold_wave", "gilded_kiln", "ultimate_shakudo"};
    private static final int KIT = picture("magic_kit_shakudo");
    private static final PaintFigure TSUBA = new PaintFigure("shakudo_tsuba", KIT), DRAGON = new PaintFigure("shakudo_dragon", KIT), SCALE = new PaintFigure("shakudo_scale", KIT),
            JACKAL = new PaintFigure("shakudo_jackal", KIT), CRANE = new PaintFigure("shakudo_crane", KIT), KILN = new PaintFigure("shakudo_kiln", KIT), FIST = new PaintFigure("shakudo_fist", KIT),
            SUIT = new PaintFigure("shakudo_suit", KIT), SPEAR = new PaintFigure("shakudo_spear", KIT), KNIFE = new PaintFigure("shakudo_knife", KIT), CLOUD = new PaintFigure("shakudo_cloud", KIT), MOUTH = new PaintFigure("shakudo_mouth", KIT);
    private static final int BLACK = 0xFF120B1A, VIOLET = 0xFF4A345C, SHEEN = 0xFF9A78BA, DEEP = 0xFF9A5E12, GOLD = 0xFFFFCE4A, PALE = 0xFFFFF2B8, WHITE = 0xFFFFFFFF, HOT = 0xFFFF8A1E, GREEN = 0xFF3E8A74;

    @Override String[] pages() { return PAGES; }
    @Override float blow(int spell, float dur) { return spell == 15 && dur > 150 + 20 ? 150 : -1; }
    static float dark(float t, float hit, float most) { float e = t - hit; return e < 0 || e > 8 ? 0 : most * smooth(e / 1.2f) * (1 - smooth((e - 2.5f) / 5.5f)); }

    // ------------------------------------------------------------------ helpers
    private static void fig(MagicMesh m, PaintFigure f, float x, float y, float z, float size, float yaw, float tip, float left) {
        if (left > 0.03f && size > 0.002f) f.draw(m, x, y, z, size, yaw, tip, -99, 99, 0.1f, alpha(WHITE, left));
    }
    /** A gold wire on a dark bed through the first {@code n} points of X, Y, Z. */
    private static void wire(MagicMesh m, int n, float half, int gold, float left) {
        if (left < 0.04f) return;
        for (int o = 0; o < 2; o++) { for (int i = 0; i < n; i++) m.point(X[i], Y[i], Z[i], half * (o == 0 ? 2.1f : 1), alpha(o == 0 ? BLACK : gold, left)); m.ribbon(RIBBON, false, 0, 0.5f); }
    }
    /** A flat ring on the ground from r0 to r1. */
    private static void floor(MagicMesh m, float y, float r0, float r1, int n, int inner, int outer) {
        if (r1 < 0.02f) return;
        for (int i = 0; i <= n; i++) { float a = i * TAU / n; m.node(cos(a) * r0, y, sin(a) * r0, 0.4f, 0.4f, inner); m.node(cos(a) * r1, y, sin(a) * r1, 0.4f, 0.4f, outer); }
        m.net(MOON, false, 2);
    }
    /** A flat gold ring on the ground. */
    private static void band(MagicMesh m, float y, float r, float wide, int c, float left) { if (left > 0.04f) floor(m, y, r - wide, r, 28, alpha(c, left), alpha(c, left)); }
    /** A wave scale of gold: a half ring standing in the plane of u (sideways) and up. */
    private static void arch(MagicMesh m, float x, float y, float z, float ux, float uz, float r, float half, int c, float left) {
        if (left < 0.04f || r < 0.05f) return;
        for (int i = 0; i <= 6; i++) { float a = PI * i / 6; m.point(x + ux * cos(a) * r, y + sin(a) * r, z + uz * cos(a) * r, half, alpha(c, left)); }
        m.ribbon(RIBBON, false, 0, 0.5f);
    }
    /** Flat scraps of gold leaf thrown from a point. */
    private static void leaves(MagicMesh m, float x, float y, float z, float reach, float e, int n, float size, float left) {
        if (e <= 0 || e >= 1 || left < 0.04f) return;
        for (int i = 0, k = m.some(n, n / 2); i < k; i++) {
            float d = reach * (0.5f + 0.7f * rnd(i, 5)) * ease(e), a = e * 9 + i, s = size * (1 - 0.5f * e), cx = x + way(i, k, 0) * d, cy = y + way(i, k, 1) * d * 0.8f - reach * 0.5f * e * e, cz = z + way(i, k, 2) * d;
            float ux = cos(a) * s, uz = sin(a) * s, uy = s * sin(a * 1.7f); int c = alpha(blend(DEEP, PALE, Math.abs(sin(a * 1.3f))), left * (1 - e * e));
            m.node(cx - ux, cy - uy, cz - uz, 0.4f, 0.4f, c); m.node(cx - uz, cy + s, cz + ux, 0.4f, 0.4f, c); m.node(cx + uz, cy - s, cz - ux, 0.4f, 0.4f, c); m.node(cx + ux, cy + uy, cz + uz, 0.4f, 0.4f, c); m.net(MOON, false, 2);
        }
    }
    /** A short ray of the alloy flying out: black sleeve, gold core. */
    private static void shard(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float from, float to, float half, float left) {
        if (left < 0.04f) return;
        for (int o = 0; o < 2; o++) {
            for (int i = 0; i < 3; i++) { float f = mix(from, to, i / 2f); m.point(x + dx * f, y + dy * f, z + dz * f, half * (o == 0 ? 1 : 0.45f) * (i == 1 ? 1 : 0.08f), alpha(o == 0 ? BLACK : GOLD, left)); }
            m.ribbon(RIBBON, false, 0, 0.5f);
        }
    }
    /** The short circle at a cast: it reaches only from the feet to the eye, along +x. A small guard ring of gold opens round the feet. */
    private static void chant(MagicMesh m, float t, float dur) {
        float g = ease(t / 6), left = 1 - smooth((t - 8) / Math.max(1, Math.min(dur, 16) - 8));
        hoop(m, 0.08f, 0, 0, 1, 0, 0, 1.15f * g, 0.05f, 0.03f, t * 0.1f, 20, DEEP, PALE, left);
        hoop(m, 0.1f, 0, 0, 1, 0, 0, 0.8f * g, 0.03f, 0.02f, -t * 0.1f, 16, BLACK, SHEEN, left);
    }

    /** The four lobed outline of a sword guard, standing across the line of flight. */
    private static void mokko(MagicMesh m, float x, float y, float z, float r, float half, float turnBy, int c, float left) {
        if (left < 0.04f || r < 0.05f) return;
        for (int o = 0; o < 2; o++) {
            for (int i = 0; i <= 28; i++) { float a = i * TAU / 28, q = r * (0.84f + 0.2f * Math.abs(cos(2 * a))), b = a + turnBy; m.point(x, y + sin(b) * q, z + cos(b) * q, half * (o == 0 ? 1.9f : 1), alpha(o == 0 ? BLACK : c, left)); }
            m.ribbon(RIBBON, false, 0, 0.5f);
        }
    }

    // ------------------------------------------------------------------ casts
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        switch (spell) {
            case 0, 1, 5, 10, 11 -> { if (len < 1.9f) { chant(m, t, dur); return true; } }
            default -> { return false; }
        }
        if (spell == 0) bolt(m, t, dur, len, p); else if (spell == 1) dragon(m, t, dur, len, p); else if (spell == 5) lance(m, t, dur, len, p); else if (spell == 10) dart(m, t, dur, len, p); else step(m, t, dur, len);
        return true;
    }

    /** Shakudo Bolt: a great sword guard flies flat on, spinning; it stamps its own outline in the air behind it, gold wires peel off to both sides and cloud curls are left in its wake. */
    private void bolt(MagicMesh m, float t, float dur, float len, float p) {
        float x = Math.min(len, 1.6f + t * len / dur), grow = ease((t + 1.5f) / 4), left = 1 - smooth((t - dur + 3) / 3), k = 0.098f * grow, R = 1.6f * grow, spin = t * 0.55f, y = 1.2f * sin(PI * clamp((x - 1.6f) / (len - 1.6f)));
        PaintFigure.rest(); PaintFigure.bend(0, 0, 0, spin); fig(m, TSUBA, x, y, 0, k, PI / 2, 0, left);
        m.halo(x, y, 0, 0.7f, 2.3f * grow, alpha(GOLD, 0.35f * left));
        float tail = Math.min(x - 0.6f, 9);
        for (int o = 0; o < 3 && tail > 0.3f; o++) {
            for (int i = 0; i <= 18; i++) { float f = i / 18f, a = spin - f * 4.5f + o * TAU / 3, q = R * (0.95f - 0.35f * f); X[i] = x - 0.1f - tail * f; Y[i] = y * (1 - f) + cos(a) * q; Z[i] = sin(a) * q; }
            for (int s = 0; s < 2; s++) { for (int i = 0; i <= 18; i++) { float f = i / 18f; m.point(X[i], Y[i], Z[i], (s == 0 ? 0.55f : 0.26f) * (1 - f), alpha(s == 0 ? BLACK : blend(PALE, DEEP, f), left)); } m.ribbon(RIBBON, false, 0, 0.5f); }
        }
        for (int i = 0; i < 4; i++) {                                              // the stamped outlines
            float at = 1.7f + i * 3.6f, age = (x - at) / 16; if (age <= 0 || age >= 1 || at > len) continue;
            mokko(m, at, 0, 0, 1.6f + 1.2f * ease(age), 0.2f * (1 - age), PI / 4 * (i % 2), GOLD, (1 - age) * left);
        }
        for (int s = -1; s <= 1; s += 2) {                                          // wires peeling away to both sides
            float g = ease(t / 6), fade = (1 - smooth((t - 9) / 10)) * left;
            for (int i = 0; i <= 14; i++) { float f = i / 14f * g; X[i] = 0.9f + 5.5f * f; Y[i] = -0.35f + 0.9f * f * f; Z[i] = s * 2.5f * (float) Math.sin(f * 1.9f); }
            wire(m, 15, 0.075f * fade, GOLD, fade);
            if (g > 0.3f) { PaintFigure.rest(); PaintFigure.bend(0, 0, s > 0 ? 0 : PI, s * t * 0.04f); fig(m, CLOUD, X[14], Y[14], Z[14] + s * 0.3f, 0.07f * g, PI / 2, 0, fade); }
        }
        for (int i = 0; i < 6; i++) {
            float at = 6 + i * 4.2f, age = (x - at) / 14; if (age <= 0 || age >= 1 || at > len) continue;
            float side = i % 2 == 0 ? 1 : -1, g = ease(age * 5);
            PaintFigure.rest(); PaintFigure.bend(0, 0, side > 0 ? 0 : PI, side * age); fig(m, CLOUD, at, 0.2f * side - 0.3f + 0.6f * age, side * (1.5f + 0.8f * age), 0.06f * g, PI / 2 - side * 0.5f, 0, (1 - smooth((age - 0.55f) / 0.45f)) * left);
        }
        ripple(m, 1.3f, 0, 0, 1, 0, 0, 2.2f, t / 7, GOLD);
    }

    /** Shakudo Manifestation: a dragon drawn in gold line on black lacquer coils out over the shoulder and rushes down the line, its body winding after it, leaving two razor wires of gold. */
    private void dragon(MagicMesh m, float t, float dur, float len, float p) {
        float go = ease(t / 8), head = 2.2f + (len - 1.8f) * go, gone = smooth((t - dur + 7) / 7), left = 1 - smooth((t - dur + 4) / 4), tailAt = 0.6f + (head - 1.5f) * gone, k = 0.078f * ease((t + 1.5f) / 4);
        float ring = ease(t / 4) * (1 - smooth((t - 9) / 6));
        hoop(m, 0.9f, 0, 0, 1, 0, 0, 1.6f * ring, 0.11f, 0.06f, t * 0.1f, 20, BLACK, SHEEN, 1); hoop(m, 0.94f, 0, 0, 1, 0, 0, 1.36f * ring, 0.05f, 0.05f, -t * 0.1f, 20, DEEP, PALE, 1);
        for (int i = 0; i < 4; i++) { float a = i * PI / 2 + PI / 4; PaintFigure.rest(); PaintFigure.bend(0, 0, 0, a - PI / 2); fig(m, CLOUD, 0.85f, sin(a) * 1.75f * ring, cos(a) * 1.75f * ring, 0.06f * ring, PI / 2, 0, ring); }
        int n = (int) Math.min(19, Math.max(0, (head - tailAt) / 0.52f));
        for (int i = n; i >= 0; i--) {
            float x = head - 0.55f - 0.52f * i; if (i > 0 && x < tailAt) continue;
            float wave = smooth(i / 3f), out = 1 - smooth((x - 1) / (len - 2)), coil = x * 0.85f - t * 0.55f;
            float z = sin(coil) * 0.75f * wave + 1.5f * out, y = sin(coil + 1.7f) * 0.45f * wave + 1.0f * out;
            if (i == 0) {
                if (head > tailAt + 0.2f) { PaintFigure.rest(); PaintFigure.bend(1, 0.3f + 0.22f * sin(t * 0.9f), 0, 0); fig(m, DRAGON, head, y, z, k * 1.18f, PI / 2 - 0.12f, 0, left); }
            } else { PaintFigure.rest(); fig(m, SCALE, x, y, z, k * (1.12f - 0.62f * i / 20f), (float) Math.atan2(1, cos(coil) * 0.64f * wave - 0.1f), 0, left); }
        }
        float fade = 1 - smooth((t - 8) / (dur - 8));
        for (int o = -1; o <= 1; o += 2) { for (int i = 0; i <= 14; i++) { float f = i / 14f; X[i] = 0.9f + (head - 0.9f) * f; Y[i] = -0.6f + 0.1f * sin(f * 9 + o); Z[i] = o * (0.4f + 1.5f * sin(PI * f) * (1 - 0.5f * f)); } wire(m, 15, 0.065f * fade, GOLD, fade); }
        if (t > 6) { float h = (t - 6) / 8; ripple(m, len, 0, 0, 1, 0, 0, 2.2f, h, GOLD); sparks(m, len, 0, 0, 2.2f, h, 20, 3, PALE, GOLD); }
        leaves(m, head * 0.6f, 0.3f, 0.4f, 2.2f, (t - 7) / (dur - 7), 16, 0.11f, 1);
    }

    /** Gilded Inlay Lance: a cross spear of the alloy is thrust from the shoulder to the end of the line in a blink, stepped gold key lines run along both its sides. */
    private void lance(MagicMesh m, float t, float dur, float len, float p) {
        float go = ease((t + 0.6f) / 5), tip = 3.6f + (len - 3.6f) * go, left = 1 - smooth((t - dur + 6) / 6), k = 0.105f;
        float f = clamp((tip - 3.6f) / (len - 3.6f)), z = 1.15f * (1 - f) + 0.05f, up = 0.45f + 0.6f * f;
        PaintFigure.rest(); PaintFigure.bend(0, 0, 0, 0.25f + 1.2f * (1 - go)); fig(m, SPEAR, tip - 40 * k, up, z, k, PI / 2, 0, left);
        float fade = 1 - smooth((t - 9) / (dur - 9));
        for (int o = -1; o <= 1; o += 2) {
            int n = 0; float step = 0.55f;
            for (int i = 0; n < 38; i++) {
                float x = 0.8f + i * step; if (x > tip - 1.2f) break;
                float wide = o * ((1.45f - 0.75f * clamp(x / len)) + 0.4f * (1 - fade)), y = i % 2 == 0 ? -0.45f : 0.3f;
                X[n] = x; Y[n] = y; Z[n++] = wide; X[n] = x + step; Y[n] = y; Z[n++] = wide;
            }
            if (n > 1) wire(m, n, 0.15f * fade, blend(GOLD, PALE, clamp(1 - t / 6)), fade);
        }
        float open = ease((t + 1) / 4), shut = 1 - smooth((t - 6) / 7);             // the guard of the thrust: a cross flash at the shoulder
        for (int i = 0; i < 4; i++) { float a = i * PI / 2 + PI / 4; shard(m, 1.0f, 0, 0, 0, sin(a), cos(a), 0.5f, 0.6f + 1.9f * open, 0.3f * shut, shut); }
        hoop(m, 1.05f, 0, 0, 1, 0, 0, 1.3f * open, 0.09f * shut, 0.05f, 0, 4, BLACK, SHEEN, shut); hoop(m, 1.1f, 0, 0, 1, 0, 0, 1.0f * open, 0.05f * shut, 0.04f, 0, 4, DEEP, PALE, shut);
        for (int i = 1; i <= 3; i++) { float x = len * i / 3.6f, h = (t - 4f * i / 3.6f) / 9; if (h > 0 && h < 1) hoop(m, x, 0, 0, 1, 0, 0, 0.5f + 1.6f * ease(h), 0.11f * (1 - h), 0.05f, 0, 4, DEEP, PALE, 1 - h); }
        if (t < 8) { m.streak(STREAK, true, Math.max(0.8f, tip - 7), up, z, Math.min(7, tip - 0.8f), 0, 0, 0.24f, alpha(GOLD, 0), alpha(PALE, 0.7f * (1 - t / 8))); m.light(tip + 0.4f, up, z, 0.9f, GOLD, 1 - t / 8); }
        if (t > 4) { float h = (t - 4) / 9; sparks(m, len, 0, 0, 2.2f, h, 18, 7, PALE, GOLD); }
    }

    /** Gilded Darts: a knife of black alloy with a gold grip, rolling, with a broad band of gold after it and two thin fins that open out to the sides. Three are sent in a fan. */
    private void dart(MagicMesh m, float t, float dur, float len, float p) {
        float x = 2.6f + Math.min(len - 2.6f, t * 1.8f), left = 1 - smooth((t - dur + 3) / 3), k = 0.165f * ease((t + 1) / 3), roll = t * 0.8f, y = 1.3f * sin(PI * clamp((x - 2.6f) / (len - 2.6f)));
        PaintFigure.rest(); PaintFigure.bend(0, 0, 0, roll); fig(m, KNIFE, x, y, 0, k, PI / 2, 0, left);
        float tail = Math.min(x - 0.8f, 7);
        if (tail > 0.2f) {
            for (int o = 0; o < 2; o++) {
                for (int i = 0; i <= 12; i++) { float f = i / 12f, a = roll - f * 6; m.point(Math.max(0.8f, x - 1.9f - tail * f), y + sin(a) * 0.15f, cos(a) * 0.15f, (o == 0 ? 0.85f : 0.42f) * (1 - f), alpha(o == 0 ? BLACK : blend(PALE, DEEP, f * 1.2f), left)); }
                m.blade(RIBBON, false, 0, 0.5f, 0, cos(roll * 0.5f), sin(roll * 0.5f));
            }
            for (int s = -1; s <= 1; s += 2) { for (int i = 0; i <= 10; i++) { float f = i / 10f; X[i] = Math.max(0.8f, x - 1.5f - tail * f); Y[i] = y - 0.1f * f; Z[i] = s * (0.4f + 2.0f * (float) Math.sin(f * 2.0f)); } wire(m, 11, 0.13f * left, GOLD, left); }
        }
        m.halo(x + 0.6f, y, 0, 0.7f, 1.8f, alpha(GOLD, 0.5f * left));
        if (t < 11) { float g = ease((t + 1) / 4), shut = 1 - smooth((t - 5) / 6); for (int i = 0; i < 7; i++) { float a = -0.45f + (PI + 0.9f) * i / 6f * g; shard(m, 1.6f, -0.1f, 0, 0.12f, sin(a), cos(a), 0.7f, 0.9f + 2.1f * g, 0.45f * shut, shut); } hoop(m, 1.6f, -0.1f, 0, 1, 0, 0, 1.3f * g, 0.14f * shut, 0.03f, t * 0.1f, 16, DEEP, PALE, shut); }
    }

    /** Patina Step: dark figures of the walker stay behind on the way, filmed over with violet and verdigris, on a track of tarnish with gold footprints. */
    private void step(MagicMesh m, float t, float dur, float len) {
        for (int i = 0; i < 5; i++) {
            float x = len * i / 5.6f + 0.25f, born = i * 0.7f, age = (t - born) / (dur - born - 3); if (age < 0 || age >= 1) continue;
            if (Math.abs(m.eye(0) - x) < 1.2f && Math.abs(m.eye(2)) < 0.9f) continue;                               // nobody looks out from inside a shadow
            float a = (1 - smooth((age - 0.35f) / 0.65f)) * (0.55f + 0.11f * i), stride = (i % 2 == 0 ? 0.24f : -0.24f), sink = 0.55f * smooth((age - 0.4f) / 0.6f);
            int dark = blend(0xFF0E0A1E, 0xFF12302A, i % 2), light = blend(SHEEN, 0xFF62C4A0, 0.5f + 0.5f * sin(t * 0.6f + i * 2));
            float y = -sink;
            box(m, x, y + 0.72f, 0, 0.22f, 0, 0, 0, 0.21f, 0, 0, 0, 0.22f, dark, light, a);                                  // head
            box(m, x + 0.03f, y + 0.14f, 0, 0.12f, 0.03f, 0, -0.05f, 0.36f, 0, 0, 0, 0.23f, dark, light, a);                // chest
            for (int s = -1; s <= 1; s += 2) {
                box(m, x - s * stride * 0.6f, y + 0.14f, s * 0.33f, 0.09f, 0, 0, s * stride * 0.5f, 0.34f, 0, 0, 0, 0.09f, dark, light, a);
                box(m, x + s * stride, y - 0.58f, s * 0.12f, 0.1f, 0, 0, -s * stride * 0.45f, 0.36f, 0, 0, 0, 0.1f, dark, light, a);
                X[0] = x - 0.05f; Y[0] = y + 0.95f; Z[0] = s * 0.24f; X[1] = x - 0.05f; Y[1] = y + 0.5f; Z[1] = s * 0.26f; X[2] = x - 0.05f; Y[2] = y - 0.2f; Z[2] = s * 0.22f; wire(m, 3, 0.038f, GOLD, a);
            }
        }
        float fade = 1 - smooth((t - 10) / (dur - 10)), reach = len * ease(t / 6);
        for (int i = 0; i <= 16; i++) { float f = i / 16f, w = (0.7f - 0.35f * f) * (0.85f + 0.15f * sin(f * 21 - t)); m.node(reach * f, -0.93f, -w, 0.4f, 0.4f, alpha(i % 2 == 0 ? BLACK : 0xFF17322C, 0.92f * fade)); m.node(reach * f, -0.91f, 0, 0.4f, 0.4f, alpha(i % 3 == 0 ? GREEN : VIOLET, 0.9f * fade)); m.node(reach * f, -0.93f, w, 0.4f, 0.4f, alpha(BLACK, 0.92f * fade)); }
        m.net(MOON, false, 3);
        for (int i = 0; i < 6; i++) { float x = len * (i + 0.5f) / 7, z = i % 2 == 0 ? 0.3f : -0.3f; if (x < reach) box(m, x, -0.86f, z, 0.16f, 0, 0, 0, 0.015f, 0, 0, 0, 0.09f, DEEP, PALE, fade); }
        for (int o = 0; o < 3; o++) {                                             // tarnish and gold wind up round the one who lands
            float g = ease((t - 1) / 7);
            for (int i = 0; i <= 12; i++) { float f = i / 12f * g, a = o * TAU / 3 + f * 3.6f + t * 0.22f, q = 1.35f - 0.55f * f; X[i] = len + cos(a) * q; Y[i] = -0.85f + 1.5f * f; Z[i] = sin(a) * q; }
            wire(m, 13, 0.06f * fade, o == 1 ? 0xFF6CD0B0 : GOLD, fade);
        }
        ripple(m, len, -0.85f, 0, 0, 1, 0, 1.8f, (t - 3) / 10, GOLD); ripple(m, 0, -0.85f, 0, 0, 1, 0, 1.6f, t / 9, GREEN); ripple(m, 0, -0.8f, 0, 0, 1, 0, 1.1f, t / 11, GOLD);
        for (int i = 0, n = m.some(14, 6); i < n; i++) { float f = frac(t * 0.05f + rnd(i, 3)); m.sprite(SPARK, true, len * rnd(i, 4) * 0.9f, -0.9f + 1.7f * f, (rnd(i, 5) - 0.5f) * 1.3f, 0.09f * sin(PI * f), t * 0.2f, alpha(i % 3 == 0 ? 0xFF7CE0C0 : GOLD, fade)); }
    }

    // ------------------------------------------------------------------ zones
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        switch (spell) {
            case 2 -> jackals(m, t, dur, r);
            case 4 -> clouds(m, t, dur, r);
            case 6 -> crucible(m, t, dur, r);
            case 7 -> gate(m, t, dur, r);
            case 8 -> suit(m, t, dur);
            case 9 -> colossus(m, t, dur, r);
            case 12 -> snare(m, t, dur, r);
            case 13 -> wave(m, t, dur, r);
            case 14 -> kiln(m, t, dur, r);
            case 15 -> ultimate(m, t, dur, r);
            default -> { return false; }
        }
        return true;
    }

    /** Shakudo Field: a floor of lacquer with gold wave scales opens, and three jackals of the alloy rise from it and hunt round inside; every pulse they snap inward. */
    private void jackals(MagicMesh m, float t, float dur, float r) {
        float in = ease(t / 7), left = 1 - smooth((t - dur + 9) / 9), beat = frac(t / 16);
        floor(m, 0.03f, 0, r * in, 28, alpha(0xFF221538, 0.94f * left), alpha(BLACK, 0.94f * left));
        band(m, 0.06f, r * in, 0.16f, GOLD, left); band(m, 0.06f, r * in - 0.3f, 0.06f, DEEP, left); band(m, 0.06f, r * 0.26f * in, 0.1f, GOLD, left);
        for (int row = 0; row < 2; row++) { int n = row == 0 ? 9 : 14; float q = r * (row == 0 ? 0.45f : 0.72f);
            for (int i = 0; i < n; i++) { float a = i * TAU / n + row * 0.2f, c = cos(a), d = sin(a), hw = q * PI / n * 1.05f;
                for (int e = 0; e < 2; e++) { float rr = hw * (e == 0 ? 1 : 0.55f);
                    for (int j = 0; j <= 6; j++) { float b = PI * j / 6, side = cos(b) * rr, out = sin(b) * rr; m.point((c * (q + out) - d * side) * in, 0.07f, (d * (q + out) + c * side) * in, 0.05f, alpha(e == 0 ? GOLD : DEEP, left)); }
                    m.blade(RIBBON, false, 0, 0.5f, c, 0, d); }
            }
        }
        ripple(m, 0, 0.12f, 0, 0, 1, 0, r * 1.05f, beat * 1.5f, GOLD);
        for (int i = 0; i < 3; i++) {
            float a = i * TAU / 3 + t * 0.11f, snap = sin(PI * clamp((frac(t / 16 + 0.04f) - 0.0f) * 2.2f)), q = r * (0.7f - 0.14f * snap), c = cos(a), d = sin(a);
            float up = ease((t - 2 - i * 2) / 8), run = t * 0.95f + i * 2, hop = Math.abs(sin(run * 0.5f)) * 0.35f * (1 - snap) + 0.45f * sin(PI * clamp(snap));
            float k = 0.072f * Math.min(1.1f, 0.5f + r * 0.11f), y = hop - 2.3f * (1 - up);
            float tx = -d * (1 - snap) - c * snap * 0.8f, tz = c * (1 - snap) - d * snap * 0.8f;
            PaintFigure.rest(); PaintFigure.bend(2, sin(run) * 0.55f, 0, 0); PaintFigure.bend(3, sin(run + 0.7f) * 0.55f, 0, 0); PaintFigure.bend(4, -sin(run) * 0.55f, 0, 0); PaintFigure.bend(5, -sin(run + 0.7f) * 0.55f, 0, 0);
            PaintFigure.bend(1, 0.35f * snap + 0.08f * sin(run), 0, 0); PaintFigure.bend(6, 0.3f * sin(run * 0.8f), 0.25f * sin(run * 0.6f), 0);
            if (up > 0) JACKAL.draw(m, c * q, y, d * q, k, (float) Math.atan2(tx, tz), 0.12f * sin(run) * (1 - snap), 0.06f - y, 99, 0.2f, alpha(WHITE, left));
            for (int j = 0; j <= 9; j++) { float f = j / 9f, b = a - f * 1.5f; X[j] = cos(b) * q; Y[j] = 0.3f + 0.9f * (1 - f) * up; Z[j] = sin(b) * q; }
            for (int s = 0; s < 2; s++) { for (int j = 0; j <= 9; j++) m.point(X[j], Y[j], Z[j], (s == 0 ? 0.3f : 0.12f) * (1 - j / 9f), alpha(s == 0 ? VIOLET : GOLD, left * up)); m.ribbon(RIBBON, false, 0, 0.5f); }
            if (snap > 0.6f && t > 8) { float jx = c * r * 0.2f, jz = d * r * 0.2f; for (int cl = -1; cl <= 1; cl++) { for (int j = 0; j <= 6; j++) { float f = j / 6f; X[j] = jx - d * (f - 0.5f) * 2.6f - c * cl * 0.45f; Y[j] = 2.9f - 2.4f * f * f + cl * 0.35f; Z[j] = jz + c * (f - 0.5f) * 2.6f - d * cl * 0.45f; } wire(m, 7, 0.09f * sin(PI * clamp((snap - 0.6f) * 2.5f)), PALE, left); } }
        }
        for (int i = 0; i < 10; i++) { float a = i * TAU / 10 - t * 0.02f, c = cos(a), d = sin(a), g = ease((t - 3 - i * 0.5f) / 6) * (1 + 0.45f * (float) Math.pow(1 - beat, 3));
            for (int e = 0; e < 3; e++) arch(m, c * (r - 0.12f * e) * in, 0.08f, d * (r - 0.12f * e) * in, -d, c, (0.85f - 0.26f * e) * g, e == 0 ? 0.1f : 0.05f, e == 0 ? BLACK : e == 1 ? PALE : GOLD, left); }
        leaves(m, 0, 0.4f, 0, r * 0.8f, t / 12, 18, 0.12f, 1);
    }

    /** Shakudo Guard: gilded clouds of the alloy roil round the wearer in two turning rings, below the eyes. */
    private void clouds(MagicMesh m, float t, float dur, float r) {
        float in = ease(t / 9), left = 1 - smooth((t - dur + 12) / 12);
        for (int i = 0; i < 7; i++) {
            boolean low = i >= 4; float n = low ? 3 : 4, a = (low ? i - 4 : i) * TAU / n + (low ? -t * 0.07f : t * 0.055f), q = (low ? 1.2f : 1.38f) + 1.6f * (1 - in), c = cos(a), d = sin(a), y = low ? 0.32f + 0.07f * sin(t * 0.13f + i) : 1.02f + 0.13f * sin(t * 0.11f + i * 2);
            PaintFigure.rest(); PaintFigure.bend(0, 0, 0, 0.18f * sin(t * 0.09f + i)); fig(m, CLOUD, c * q, y, d * q, low ? 0.036f : 0.043f, (float) Math.atan2(c, d), 0, left);
            for (int j = 0; j <= 7; j++) { float f = j / 7f, b = a - (low ? -1 : 1) * f * 1.0f; X[j] = cos(b) * q; Y[j] = y - 0.14f + 0.1f * sin(f * 6 + t * 0.2f); Z[j] = sin(b) * q; }
            for (int s = 0; s < 2; s++) { for (int j = 0; j <= 7; j++) m.point(X[j], Y[j], Z[j], (s == 0 ? 0.13f : 0.045f) * (1 - j / 7f), alpha(s == 0 ? BLACK : GOLD, left * in)); m.ribbon(RIBBON, false, 0, 0.5f); }
        }
        floor(m, 0.04f, 0.85f * in, 1.35f * in, 24, alpha(BLACK, 0.75f * left), alpha(BLACK, 0.75f * left)); band(m, 0.07f, 1.36f * in, 0.07f, GOLD, left); band(m, 0.07f, 0.9f * in, 0.05f, DEEP, left);
        for (int i = 0; i < 10; i++) { float a = i * TAU / 10 - t * 0.04f, c = cos(a), d = sin(a); arch(m, c * 1.12f * in, 0.09f, d * 1.12f * in, -d, c, 0.2f, 0.035f, GOLD, left); }
        if (t < 14) { ripple(m, 0, 0.6f, 0, 0, 1, 0, 2.4f, t / 14, GOLD); m.light(0, 0.9f, 0, 1.2f, GOLD, 0.6f * (1 - t / 14)); }
        for (int i = 0, n = m.some(10, 5); i < n; i++) { float f = frac(t * 0.022f + rnd(i, 6)), a = i * 2.4f + f * 2; m.sprite(SPARK, true, cos(a) * 1.0f, 0.1f + 1.5f * f, sin(a) * 1.0f, 0.1f * sin(PI * f), t * 0.1f + i, alpha(PALE, left)); }
    }

    /** Shakudo Golem: a crucible of the alloy tips over the place and pours it in a molten stream; a pool boils up with gold in it, out of which the golem rises. */
    private void crucible(MagicMesh m, float t, float dur, float r) {
        float in = ease(t / 5), left = 1 - smooth((t - dur + 9) / 9), pour = span(t, 2, 6, 19, 26), tilt = 2.15f * smooth(t / 6) - 1.2f * smooth((t - 22) / 8), away = smooth((t - 24) / 14);
        floor(m, 0.04f, 0, 2.1f * in, 24, alpha(HOT, 0.9f * left * (1 - 0.6f * away)), alpha(BLACK, 0.95f * left));
        for (int i = 0; i < 9; i++) { float a = i * TAU / 9 + 0.4f, f = frac(t * 0.09f + rnd(i, 2)), q = 0.4f + 1.2f * rnd(i, 3); box(m, cos(a) * q, 0.06f + 0.3f * sin(PI * f) * pour, sin(a) * q, 0.16f * sin(PI * f), 0, 0, 0, 0.13f * sin(PI * f), 0, 0, 0, 0.16f * sin(PI * f), DEEP, PALE, left); }
        band(m, 0.09f, 2.15f * in, 0.17f, GOLD, left); seams(m, 0.07f, 3.6f, ease((t - 8) / 8), left);
        float s = 1.8f * (1 - 0.8f * away), cy = 4.9f + 1.6f * away, cz = 1.9f, az = -sin(tilt), ay = cos(tilt);
        profile(PALE); turn(-0.65f * s, 0.42f * s, BLACK, VIOLET); turn(-0.4f * s, 0.68f * s, BLACK, SHEEN); turn(0.15f * s, 0.78f * s, BLACK, SHEEN); turn(0.45f * s, 0.7f * s, DEEP, PALE); turn(0.62f * s, 0.9f * s, DEEP, PALE); turn(0.66f * s, 0.66f * s, HOT, PALE);
        lathe(m, 0, cy, cz, 0, ay, az, 10, 0.3f, left * in);
        hoop(m, 0, cy + ay * -0.1f * s, cz + az * -0.1f * s, 0, ay, az, 0.8f * s, 0.07f * s, 0.09f * s, 0, 14, DEEP, PALE, left * in);
        hoop(m, 0, cy + ay * -0.42f * s, cz + az * -0.42f * s, 0, ay, az, 0.7f * s, 0.04f * s, 0.05f * s, 0, 14, DEEP, PALE, left * in);
        for (int e = -1; e <= 1; e += 2) box(m, e * 1.0f * s, cy, cz, 0.22f * s, 0, 0, 0, 0.12f * s, 0, 0, 0, 0.12f * s, DEEP, PALE, left * in);
        if (pour > 0.02f) {
            float lz = cz + az * 0.62f * s - ay * 0.62f * s, ly = cy + ay * 0.62f * s + az * 0.62f * s;
            for (int o = 0; o < 3; o++) { for (int i = 0; i <= 12; i++) { float f = i / 12f * ease((t - 2) / 5); m.point(0.09f * sin(f * 9 - t * 1.3f) * o, ly - (ly - 0.1f) * f * f, mix(lz, 0, ease(f)), (o == 0 ? 0.62f : o == 1 ? 0.4f : 0.17f) * pour * (1 + 0.25f * sin(f * 17 - t * 2)), alpha(o == 0 ? DEEP : o == 1 ? HOT : PALE, left)); } m.ribbon(RIBBON, false, 0, 0.5f); }
            sparks(m, 0, 0.25f, 0, 2.6f, frac(t / 7), 18, 5, PALE, HOT); m.light(0, 0.4f, 0, 2.0f, HOT, 0.8f * pour);
        }
        for (int i = 0; i < 6; i++) { float a = i * TAU / 6 + 0.5f, g = ease((t - 6 - i) / 6), q = 2.1f + 1.3f * smooth((t - 26) / 12), c = cos(a), d = sin(a), hi = 1.25f * g * (1 - smooth((t - 27) / 10));
            if (hi > 0.03f) { box(m, c * q, hi * 0.6f, d * q, c * 0.16f, 0, d * 0.16f, 0, hi * 0.6f, 0, -d * 0.38f, 0, c * 0.38f, BLACK, VIOLET, left); box(m, c * q, hi * 1.2f, d * q, c * 0.21f, 0, d * 0.21f, 0, 0.09f, 0, -d * 0.43f, 0, c * 0.43f, DEEP, GOLD, left); arch(m, c * (q + 0.19f), hi * 0.4f, d * (q + 0.19f), -d, c, 0.28f * g, 0.05f, GOLD, left); arch(m, c * (q + 0.19f), hi * 0.4f, d * (q + 0.19f), -d, c, 0.15f * g, 0.04f, DEEP, left); } }
        if (t > 10) { ripple(m, 0, 0.15f, 0, 0, 1, 0, 3.6f, (t - 10) / 14, GOLD); leaves(m, 0, 1.4f, 0, 3.0f, (t - 12) / (dur - 12), 22, 0.16f, 1); }
    }

    /** Broken ground mended with gold: jagged seams running out from the middle. */
    private static void seams(MagicMesh m, float y, float r, float open, float left) {
        if (open <= 0 || left < 0.04f) return;
        for (int i = 0; i < 9; i++) { for (int j = 0; j <= 5; j++) { float f = j / 5f * open, a = i * TAU / 9 + (j == 0 ? 0 : 0.6f * (rnd(j + 9 * i, 3) - 0.5f)); X[j] = cos(a) * r * f; Y[j] = y; Z[j] = sin(a) * r * f; }
            for (int o = 0; o < 2; o++) { for (int j = 0; j <= 5; j++) m.point(X[j], Y[j] + o * 0.01f, Z[j], (o == 0 ? 0.13f : 0.045f) * (1 - j / 6f), alpha(o == 0 ? BLACK : GOLD, left)); m.blade(RIBBON, false, 0, 0.5f, -sin(i * TAU / 9), 0, cos(i * TAU / 9)); } }
    }

    /** Shakudo Bulwark: a gate of lacquer and gold slams up round the slab, two posts and a double beam, with a fan of wave scales swelling behind it and crests rolling off its foot. */
    private void gate(MagicMesh m, float t, float dur, float r) {
        float up = ease(t / 6), left = 1 - smooth((t - dur + 9) / 9), bounce = 0.15f * sin(PI * clamp((t - 6) / 5));
        for (int s = -1; s <= 1; s += 2) {
            float z = s * 1.45f, h = 3.5f * up + bounce;
            box(m, 0, h / 2, z, 0.34f, 0, 0, 0, h / 2, 0, 0, 0, 0.26f, BLACK, SHEEN, left);
            for (int i = 0; i < 3; i++) box(m, 0, h * (0.04f + 0.36f * i), z, 0.44f, 0, 0, 0, 0.1f, 0, 0, 0, 0.34f, DEEP, PALE, left);
            box(m, 0, h + 0.56f * up, s * 2.02f, 0.3f, 0, 0, 0, 0.11f, s * 0.07f, 0, -0.14f, 0.36f * up * s, DEEP, PALE, left);
        }
        float top = 3.5f * up + bounce;
        box(m, 0, top + 0.34f, 0, 0.28f, 0, 0, 0, 0.16f, 0, 0, 0, 1.72f * up, BLACK, SHEEN, left);
        box(m, 0, top + 0.56f, 0, 0.34f, 0, 0, 0, 0.07f, 0, 0, 0, 1.8f * up, DEEP, PALE, left);
        box(m, 0, top - 0.34f, 0, 0.17f, 0, 0, 0, 0.09f, 0, 0, 0, 1.45f * up, BLACK, VIOLET, left);
        box(m, -0.3f, top, 0, 0.07f, 0, 0, 0, 0.26f * up, 0, 0, 0, 0.26f * up, DEEP, PALE, left);
        for (int s = -1; s <= 1; s += 2) {                                        // braces raked back to the caster's side
            box(m, -0.75f * up, 0.85f * up, s * 1.45f, 0.12f, 0.1f, 0, 0.75f * up, -0.85f * up, 0, 0, 0, 0.13f, BLACK, VIOLET, left);
            box(m, -1.55f * up, 0.14f, s * 1.45f, 0.28f, 0, 0, 0, 0.14f, 0, 0, 0, 0.3f, DEEP, GOLD, left);
        }
        for (int row = 0; row < 5; row++) {
            int n = 8 - (row > 2 ? (row - 2) * 2 : 0); float g = ease((t - 1.5f - row * 1.6f) / 5), y = 0.05f + row * 0.62f;
            for (int i = 0; i < n; i++) { float z = (i - (n - 1) / 2f) * 0.92f; if (g < 0.03f) continue;
                for (int e = 0; e < 3; e++) arch(m, 0.5f + 0.04f * e + row * 0.04f, y, z, 0, 1, (0.56f - 0.17f * e) * g, e == 0 ? 0.085f : 0.045f, e == 0 ? BLACK : e == 1 ? GOLD : DEEP, left); }
        }
        for (int s = -1; s <= 1; s += 2) {
            float run = ease((t - 4) / 12), z = s * (1.5f + 1.5f * run);
            for (int e = 0; e < 3; e++) { for (int i = 0; i <= 9; i++) { float a = i / 9f * 4.6f, q = 0.75f * (1 - i / 13f) * (1 - 0.22f * e) * (1 - 0.3f * run); m.point(-0.1f + 0.05f * e, 0.1f + q + q * sin(a - 1.6f), z + s * q * cos(a - 1.6f), e == 0 ? 0.12f : 0.06f, alpha(e == 0 ? BLACK : e == 1 ? PALE : GOLD, left * smooth((t - 4) / 3))); } m.ribbon(RIBBON, false, 0, 0.5f); }
        }
        floor(m, 0.03f, 0, 2.1f * up, 20, alpha(BLACK, 0.85f * left), alpha(BLACK, 0.85f * left)); band(m, 0.06f, 2.1f * up, 0.11f, GOLD, left);
        if (t > 5) { ripple(m, 0, 0.1f, 0, 0, 1, 0, 3.0f, (t - 5) / 10, GOLD); sparks(m, 0, 0.2f, 0, 2.6f, (t - 5) / 14, 20, 11, PALE, GOLD); }
    }

    /** Shakudo Plate Armor: helm, plates and gauntlets of the alloy fly in from all round, lock on the body with a ring of gold, stay on as long as the hardening holds and burst into leaf. */
    @Override boolean caster(int spell) { return spell == 8; }

    private void suit(MagicMesh m, float t, float dur) {
        float body = PI / 2 - (SITE.caster ? SITE.body : 0), head = SITE.caster ? SITE.head : 0; boolean own = Math.abs(m.eye(0)) < 0.7f && Math.abs(m.eye(2)) < 0.6f;   // it turns with the wearer, who does not look out through the plates
        float shut = smooth((t - 3) / 15), turnBy = 2.6f * (1 - ease(t / 18)), out = smooth((t - dur + 26) / 18), left = 1 - smooth((t - dur + 22) / 20), far = 2.3f * (1 - shut) * (1 - 0.3f * shut) + 1.5f * out, k = 0.052f * ease(t / 4);
        for (int i = 0; i < 8; i++) {
            int j = i < 5 ? i : i == 5 ? 5 : i == 6 ? 5 : 4;
            float ang = i == 0 ? 0 : i == 1 ? 0 : i == 2 ? PI / 2 : i == 3 ? -PI / 2 : i == 4 ? PI : i == 5 ? PI / 2 + 0.3f : i == 6 ? -PI / 2 - 0.3f : 0;
            if (own && i < 4) continue;
            float a = ang + body - (i == 0 ? head : 0) + turnBy + out * 1.2f, q = (i == 0 || i == 4 || i == 7 ? 0 : i == 1 ? 0.18f : i < 4 ? 0.5f : 0.55f) + far * (i == 0 ? 0.35f : 1) + (i == 4 || i == 7 ? far : 0);
            float y = i == 0 ? 1.86f + 1.4f * (1 - shut) : i == 1 ? 1.14f : i < 4 ? 1.36f : i == 4 ? 0.68f : i < 7 ? 0.82f : 0.3f;
            PaintFigure.rest(); PaintFigure.bend(j, 0, a, 0);
            if (i == 1) {                                       // the cuirass is two faces of one plate, before and behind
                SUIT.part(m, j, sin(a) * far, y, cos(a) * far, k * left); if (far > 0.4f) SUIT.part(m, j, -sin(a) * far, y, -cos(a) * far, k * left);
            } else if (left > 0.05f) SUIT.part(m, j, sin(a) * q, y + out * (i == 0 ? 0.8f : 0.2f), cos(a) * q, k * left * (i == 0 ? 1.1f : i == 7 ? 0.9f : 1));
        }
        for (int i = 0; i < 6; i++) { float a = i * TAU / 6 + turnBy, q = 0.75f + 0.5f * far; if (t < 20) { for (int j = 0; j <= 6; j++) { float f = j / 6f, b = a + f * 0.9f; X[j] = sin(b) * (q + f * 0.3f); Y[j] = 0.3f + 0.28f * i; Z[j] = cos(b) * (q + f * 0.3f); } wire(m, 7, 0.016f, GOLD, 1 - smooth((t - 12) / 8)); } }
        float ring = (t - 17) / 12;
        if (ring > 0 && ring < 1) { ripple(m, 0, 1.0f, 0, 0, 1, 0, 2.8f, ring, GOLD); ripple(m, 0, 0.2f, 0, 0, 1, 0, 2.2f, ring * 1.2f, PALE); m.light(0, 1.1f, 0, 1.1f, GOLD, 0.8f * (1 - ring)); }
        hoop(m, 0, 0.07f, 0, 0, 1, 0, 1.3f * ease(t / 8), 0.07f, 0.02f, PI / 4, 8, DEEP, PALE, left); hoop(m, 0, 0.08f, 0, 0, 1, 0, 1.3f * ease(t / 8), 0.07f, 0.02f, 0, 8, BLACK, SHEEN, left);
        hoop(m, 0, 0.1f + 1.9f * smooth((t - 17) / 9), 0, 0, 1, 0, 0.62f, 0.035f, 0.05f, 0, 20, DEEP, PALE, span(t, 17, 18, 24, 28));
        if (!own) leaves(m, 0, 1.1f, 0, 2.3f, (t - dur + 26) / 26, 30, 0.11f, 1);
    }

    /** Shakudo Colossus: two fists as big as gatehouses come down on both sides, the ground splits and fills with gold, and a great crested ring rises behind the place. */
    private void colossus(MagicMesh m, float t, float dur, float r) {
        float fall = (float) Math.pow(clamp(t / 9), 2.2), h = clamp((t - 9) / (dur - 9)), left = 1 - smooth((t - dur + 10) / 10), lift = 3.2f * smooth((t - dur + 15) / 15);
        for (int s = -1; s <= 1; s += 2) {
            float z = s * 3.05f, y = 6.5f * (1 - fall) + lift + 0.25f * sin(PI * clamp((t - 9) / 5));
            PaintFigure.rest(); fig(m, FIST, -0.1f, y, z, 0.072f * ease((t + 1) / 4), -PI / 2 + s * 0.55f, 0, left);
            if (t < 9) for (int i = 0; i < 4; i++) { float a = i * PI / 2 + 0.6f; m.streak(STREAK, true, cos(a) * 0.9f, y + 4, z + sin(a) * 0.9f, 0, 2.5f, 0, 0.14f, alpha(GOLD, 0.8f), alpha(GOLD, 0)); }
            if (h > 0) { ripple(m, 0, 0.12f, z, 0, 1, 0, 2.6f, h * 2.4f, PALE); sparks(m, 0, 0.3f, z, 2.6f, h * 2, 18, 3 + s, PALE, GOLD);
                for (int i = 0; i < 6; i++) { float a = i * TAU / 6 + s, q = 1.35f + 0.8f * ease(h * 3), g = ease(h * 6) * (1 - smooth((h - 0.45f) * 2.5f)); box(m, cos(a) * q, 0.28f * g, z + sin(a) * q, cos(a) * 0.3f, 0.2f * g, sin(a) * 0.3f, -sin(a) * 0.24f, 0, cos(a) * 0.24f, -cos(a) * 0.08f, 0.09f, -sin(a) * 0.08f, BLACK, VIOLET, left * g); } }
        }
        seams(m, 0.06f, r * 1.25f, ease(h * 3), left);
        floor(m, 0.04f, 0, r * 0.55f * ease(t / 8), 24, alpha(DEEP, 0.55f * left), alpha(BLACK, 0.9f * left)); band(m, 0.08f, r * 0.55f * ease(t / 8), 0.16f, GOLD, left);
        float g = ease((t - 7) / 12), cx = 1.5f, cy = 0.6f + 4.4f * g;
        if (t > 7) {
            hoop(m, cx, cy, 0, 1, 0, 0, 2.5f * g, 0.2f, 0.1f, t * 0.02f, 28, BLACK, SHEEN, left); hoop(m, cx - 0.06f, cy, 0, 1, 0, 0, 2.1f * g, 0.08f, 0.08f, -t * 0.03f, 28, DEEP, PALE, left);
            for (int i = 0; i < 10; i++) { float a = i * TAU / 10 + t * 0.02f; shard(m, cx, cy, 0, 0, sin(a), cos(a), 2.55f * g, 3.6f * g, 0.3f, left); }
            for (int s = -1; s <= 1; s += 2) { for (int o = 0; o < 2; o++) { for (int i = 0; i <= 8; i++) { float f = i / 8f; m.point(cx - 0.15f - 0.02f * o, cy - 0.4f + 3.5f * g * f, s * (0.25f + 2.3f * g * (float) Math.sin(f * 1.7f)) * (1 - 0.12f * f), (o == 0 ? 0.34f : 0.19f) * (1 - 0.85f * f) * g, alpha(o == 0 ? BLACK : blend(GOLD, PALE, f), left)); } m.blade(RIBBON, false, 0, 0.5f, 0, 0.55f, -0.83f * s); } }
            box(m, cx - 0.2f, cy - 0.45f, 0, 0.09f, 0, 0, 0, 0.3f * g, 0.3f * g, 0, -0.3f * g, 0.3f * g, DEEP, PALE, left);
        }
        if (h > 0) { ripple(m, 0, 0.3f, 0, 0, 1, 0, r * 1.5f, h * 1.8f, GOLD); m.light(0, 0.8f, 0, 2.6f, GOLD, clamp(1 - h * 3)); leaves(m, 0, 1.5f, 0, r, h, 30, 0.17f, 1); }
    }

    /** Inlay Snare: tall stakes are driven in round the one held, gold wire leaps from each to the body, three loops close and are drawn tight, and a great guard seals them from above. */
    private void snare(MagicMesh m, float t, float dur, float r) {
        float in = ease(t / 8), snap = smooth((t - dur + 6) / 6), left = 1 - smooth((t - dur + 5) / 5), tug = 0.05f * sin(t * 0.7f) + 0.12f * sin(PI * clamp((t - 9) / 4));
        floor(m, 0.03f, 0.5f, r * 1.3f * in, 6, alpha(BLACK, 0.6f * left), alpha(BLACK, 0.85f * left)); band(m, 0.05f, r * 1.3f * in, 0.11f, GOLD, left);
        for (int i = 0; i < 6; i++) {
            float a = i * TAU / 6 + 0.3f, c = cos(a), d = sin(a), g = ease((t - i * 0.5f) / 4), q = r * 1.22f, high = 1.35f, drop = 2.2f * (1 - g), lean = 0.22f;
            box(m, c * (q + lean * 0.5f), high * 0.5f + drop, d * (q + lean * 0.5f), c * 0.11f, 0, d * 0.11f, c * lean * 0.5f, high * 0.5f, d * lean * 0.5f, -d * 0.11f, 0, c * 0.11f, BLACK, VIOLET, left);
            box(m, c * (q + lean), high + 0.07f + drop, d * (q + lean), c * 0.2f, 0, d * 0.2f, 0, 0.1f, 0, -d * 0.2f, 0, c * 0.2f, DEEP, PALE, left);
            box(m, c * (q + lean * 0.3f), high * 0.3f + drop, d * (q + lean * 0.3f), c * 0.15f, 0, d * 0.15f, 0, 0.06f, 0, -d * 0.15f, 0, c * 0.15f, DEEP, PALE, left);
            float hy = 0.55f + 0.55f * (i % 3), reach = ease((t - 2 - i * 0.6f) / 5), turnBy = 1.5f;
            for (int j = 0; j <= 10; j++) { float f = j / 10f * reach, qq = mix(q + lean, 0.5f - tug * 0.4f, f) + snap * 0.9f * f, b = a + turnBy * f * f; X[j] = cos(b) * qq; Y[j] = mix(high, hy, f) + 0.25f * sin(PI * f) * (1 - in) - snap * 0.7f * f; Z[j] = sin(b) * qq; }
            if (reach > 0.05f) wire(m, 11, 0.045f, blend(GOLD, WHITE, clamp(1 - Math.abs(frac(t * 0.06f + i * 0.17f) - 0.5f) * 5)), left);
        }
        for (int l = 0; l < 3; l++) {
            float g = ease((t - 4 - l * 1.5f) / 7), q = mix(r * 1.35f, 0.55f - tug * 0.5f, g) + snap * 1.4f, y = 0.45f + 0.6f * l, tx = 0.18f * sin(l * 2.4f + t * 0.05f), tz = 0.18f * cos(l * 2.4f + t * 0.05f);
            if (g < 0.05f) continue;
            for (int j = 0; j <= 20; j++) { float b = j * TAU / 20; X[j] = cos(b) * q; Y[j] = y + tx * cos(b) + tz * sin(b); Z[j] = sin(b) * q; }
            wire(m, 21, 0.075f, GOLD, left * g);
            for (int k = 0; k < 3; k++) { float b = t * (l % 2 == 0 ? 0.25f : -0.25f) + k * TAU / 3; m.sprite(SPARK, true, cos(b) * q, y + tx * cos(b) + tz * sin(b), sin(b) * q, 0.26f, b, alpha(PALE, left * g)); }
        }
        float ky = 2.85f + 1.6f * (1 - ease((t - 5) / 5)), k = 0.058f * ease((t - 4) / 5) * (1 + 0.6f * snap);
        if (t > 4) { PaintFigure.rest(); fig(m, TSUBA, 0, ky, 0, k, t * 0.06f, PI / 2 - 0.42f, left); hoop(m, 0, ky, 0, 0, 1, 0, 1.25f * ease((t - 5) / 6) + snap, 0.04f, 0.04f, -t * 0.06f, 20, DEEP, PALE, left); }
        if (t > 8 && t < 22) { float h = (t - 8) / 14; ripple(m, 0, 1.0f, 0, 0, 1, 0, 3.0f, h, PALE); sparks(m, 0, 1.1f, 0, 2.4f, h, 20, 9, PALE, GOLD); }
        leaves(m, 0, 1.0f, 0, 2.6f, (t - dur + 6) / 7, 20, 0.14f, 1);
    }

    private static final float[] WQ = {-2.1f, -1.25f, -0.55f, 0.05f, 0.6f, 1.0f, 0.9f}, WH = {0.0f, 0.4f, 1.05f, 1.72f, 2.0f, 1.75f, 1.2f};

    /** One point of the breaker: j along its section, a across it. */
    private static float waveR(int j, float a, float q, float edge) { return Math.max(0.7f, q + WQ[j] * (0.6f + 0.4f * edge)); }

    /** Black Gold Wave: a breaker of molten black gold rolls out in front, lined with gold water scales as in a woodcut, its lip curling over in claws of bright foam with drops thrown ahead. +x is the look. */
    private void wave(MagicMesh m, float t, float dur, float r) {
        float go = ease(t / 14) * 0.85f + 0.15f * clamp(t / dur), q = 1.5f + (r - 2.2f) * go, left = 1 - smooth((t - dur + 8) / 8), rise = ease((t + 1) / 5) * (1 - 0.6f * smooth((t - dur + 9) / 9));
        float half = 1.05f, high = 1.3f * rise * clamp(0.22f + (q - 1.2f) / 4.5f);
        int n = 18;
        for (int i = 0; i <= n; i++) {
            float f = i / (float) n, a = -half + 2 * half * f, edge = smooth(Math.min(f, 1 - f) * 6), roll = high * (0.3f + 0.7f * edge) * (0.66f + 0.46f * Math.abs(sin(a * 5.2f + t * 0.25f)));
            for (int j = 0; j < 7; j++) {
                float rr = waveR(j, a, q, edge);
                int col = j == 6 ? PALE : j == 5 ? GOLD : j == 4 ? blend(DEEP, BLACK, 0.35f) : j == 3 ? BLACK : j == 2 ? 0xFF1C1030 : j == 1 ? 0xFF2A1A44 : BLACK;
                m.node(cos(a) * rr, 0.04f + roll * WH[j], sin(a) * rr, 0.4f, 0.4f, alpha(col, left * (0.5f + 0.5f * edge)));
            }
        }
        m.net(MOON, false, 7);
        for (int l = 1; l <= 3; l++) {                                            // water lines of gold scales along the back of the breaker
            for (int i = 0; i <= 36; i++) { float f = i / 36f, a = -half + 2 * half * f, edge = smooth(Math.min(f, 1 - f) * 6), roll = high * (0.3f + 0.7f * edge) * (0.66f + 0.46f * Math.abs(sin(a * 5.2f + t * 0.25f))), sc = Math.abs(sin(a * 11 + l * 1.6f - t * 0.2f));
                float rr = waveR(l, a, q, edge) - 0.07f; m.point(cos(a) * rr, 0.08f + roll * (WH[l] + 0.2f * sc), sin(a) * rr, 0.05f * (0.4f + 0.6f * edge), alpha(l == 3 ? PALE : GOLD, left)); }
            m.ribbon(RIBBON, false, 0, 0.5f);
        }
        for (int o = 0; o < 2; o++) {                                             // the bright scalloped lip, and a second line of spume below it
            for (int i = 0; i <= 36; i++) { float f = i / 36f, a = -half + 2 * half * f, edge = smooth(Math.min(f, 1 - f) * 6), roll = high * (0.3f + 0.7f * edge) * (0.66f + 0.46f * Math.abs(sin(a * 5.2f + t * 0.25f))), sc = Math.abs(sin(a * 14 + o));
                float rr = waveR(o == 0 ? 5 : 3, a, q, edge) + 0.12f + 0.14f * sc; m.point(cos(a) * rr, 0.1f + roll * WH[o == 0 ? 5 : 3] + (o == 0 ? 0.14f * sc : -0.12f * sc), sin(a) * rr, (o == 0 ? 0.21f : 0.09f) * (0.4f + 0.6f * edge), alpha(o == 0 ? 0xFFFFF6D0 : GOLD, left)); }
            m.ribbon(RIBBON, false, 0, 0.5f);
        }
        float big = clamp(0.25f + (q - 1.2f) / 4.5f) * rise;
        for (int i = 0, k = m.some(11, 7); i < k; i++) {                          // the claws of foam, coiling like those of a woodcut
            float f = (i + 0.5f) / k, a = -half * 0.93f + 1.86f * half * f, c = cos(a), d = sin(a), top = high * (0.66f + 0.46f * Math.abs(sin(a * 5.2f + t * 0.25f))), curl = 0.8f + 0.2f * sin(t * 0.8f + i * 3), side = f < 0.5f ? -1 : 1;
            for (int j = 0; j <= 9; j++) { float g = j / 9f, w = g * 5.2f * curl - 1.3f, coil = 0.62f * big * (1 - 0.55f * g), rr = q + 0.75f + 0.5f * g * big, lat = side * coil * sin(w);
                X[j] = c * rr - d * lat; Y[j] = top * 1.95f + coil * cos(w) + 0.25f * big; Z[j] = d * rr + c * lat; }
            for (int s = 0; s < 2; s++) { for (int j = 0; j <= 9; j++) m.point(X[j], Y[j], Z[j], (s == 0 ? 0.25f : 0.14f) * big * (1 - j / 11f), alpha(s == 0 ? GOLD : 0xFFFFFDF0, left)); m.ribbon(RIBBON, false, 0, 0.5f); }
            m.sprite(SOFT, false, X[0] + 0.1f, Y[0] - 0.1f, Z[0], 0.34f * big, i, alpha(0xFFFFF4C8, 0.8f * left));
        }
        for (int i = 0, k = m.some(36, 14); i < k; i++) {                         // drops flung off the lip
            float f = frac(t * 0.07f + rnd(i, 2)), a = -half + 2 * half * rnd(i, 3), rr = q + 0.6f + 1.5f * f, y = 2.0f * high + 1.8f * f - 3.6f * f * f; if (rr > r + 1 || y < 0.1f) continue;
            float s = 0.13f * big * (1 - 0.6f * f) * (0.6f + rnd(i, 4)); box(m, cos(a) * rr, y, sin(a) * rr, s, 0, 0, 0, s, 0, 0, 0, s, i % 3 == 0 ? BLACK : DEEP, i % 3 == 0 ? SHEEN : PALE, left);
        }
        for (int o = 0; o < 3; o++) {                                             // the wake: lines of gold left on the ground
            float rr = q * (0.34f + 0.2f * o) - 0.5f;
            for (int i = 0; i <= 14; i++) { float a = -half * 0.9f + 1.8f * half * i / 14f; X[i] = cos(a) * (rr + 0.12f * sin(a * 11 + o * 2)); Y[i] = 0.05f; Z[i] = sin(a) * (rr + 0.12f * sin(a * 11 + o * 2)); }
            for (int i = 0; i <= 14; i++) m.point(X[i], Y[i], Z[i], 0.12f, alpha(o == 1 ? GOLD : DEEP, left * 0.85f)); m.blade(RIBBON, false, 0, 0.5f, 1, 0, 0);
        }
        m.light(q, high * 1.6f, 0, 1.6f, GOLD, 0.3f * left);
    }

    /** Gilded Kiln: the book is a kiln hanging over the caster; round them a gutter of molten alloy boils between lacquer kerbs, four small kilns stand in it and every half second a ring of heat runs out. */
    private void kiln(MagicMesh m, float t, float dur, float r) {
        float in = ease(t / 8), left = 1 - smooth((t - dur + 10) / 10), beat = frac(t / 10), q = r * in;
        for (int i = 0; i <= 32; i++) { float a = i * TAU / 32, c = cos(a), d = sin(a), hot = 0.5f + 0.5f * sin(a * 7 - t * 0.35f), hot2 = 0.5f + 0.5f * sin(a * 11 + t * 0.5f);
            m.node(c * (q - 0.75f), 0.07f, d * (q - 0.75f), 0.4f, 0.4f, alpha(blend(DEEP, HOT, hot), left)); m.node(c * (q - 0.4f), 0.12f, d * (q - 0.4f), 0.4f, 0.4f, alpha(blend(HOT, PALE, hot2), left)); m.node(c * (q - 0.05f), 0.07f, d * (q - 0.05f), 0.4f, 0.4f, alpha(blend(DEEP, HOT, 1 - hot), left)); }
        m.net(MOON, false, 3);
        hoop(m, 0, 0.14f, 0, 0, 1, 0, q - 0.85f, 0.13f, 0.13f, 0, 30, BLACK, VIOLET, left); hoop(m, 0, 0.14f, 0, 0, 1, 0, q + 0.08f, 0.13f, 0.13f, 0, 30, BLACK, VIOLET, left);
        hoop(m, 0, 0.3f, 0, 0, 1, 0, q + 0.08f, 0.05f, 0.03f, 0, 30, DEEP, PALE, left);
        for (int i = 0; i < 4; i++) {
            float a = i * PI / 2 + PI / 4, c = cos(a), d = sin(a), g = ease((t - 2 - i) / 7);
            PaintFigure.rest(); fig(m, MOUTH, c * (q - 0.4f), -2.2f * (1 - g) + 0.05f, d * (q - 0.4f), 0.075f, -a + PI / 2, 0, left);
            tongue(m, c * (q - 0.4f), d * (q - 0.4f), (1.4f + 1.0f * (1 - beat)) * g * left, 0.6f, t, i + 40, 0xFFD85408, 0xFFFFD040);
            m.halo(c * (q - 0.4f), 1.0f, d * (q - 0.4f), 0.8f, 1.2f, alpha(HOT, 0.4f * left * g));
        }
        for (int i = 0, k = m.some(30, 16); i < k; i++) { float a = i * TAU / k + 0.09f, h = (0.6f + 1.1f * rnd(i, 3)) * (0.55f + 0.75f * (float) Math.pow(1 - beat, 2)); tongue(m, cos(a) * (q - 0.4f), sin(a) * (q - 0.4f), h * in * left, 0.32f, t, i, 0xFFC2400C, 0xFFFFB02E); }
        if (t > 6) { float o = ease(beat * 1.3f); hoop(m, 0, 0.35f, 0, 0, 1, 0, 1.0f + (r - 1.0f) * o, 0.09f * (1 - beat), 0.05f, 0, 32, HOT, PALE, left * (1 - beat)); }
        float ky = 3.3f + 0.12f * sin(t * 0.2f) + 1.2f * (1 - in);
        PaintFigure.rest(); fig(m, KILN, 0, ky, 0, 0.033f * (in + 0.05f * (float) Math.pow(1 - beat, 3)), t * 0.04f, 0, left);
        hoop(m, 0, ky - 0.15f, 0, 0, 1, 0, 0.85f * in, 0.04f, 0.04f, -t * 0.08f, 20, DEEP, PALE, left);
        for (int i = 0; i < 4; i++) { float a = i * PI / 2 + PI / 4, c = cos(a), d = sin(a); for (int j = 0; j <= 10; j++) { float f = j / 10f; X[j] = c * mix(0.6f, q - 0.4f, f); Y[j] = mix(ky + 0.5f, 1.4f, f) + 0.9f * sin(PI * f); Z[j] = d * mix(0.6f, q - 0.4f, f); }
            for (int o = 0; o < 2; o++) { for (int j = 0; j <= 10; j++) m.point(X[j], Y[j], Z[j], (o == 0 ? 0.1f : 0.04f) * (0.7f + 0.6f * clamp(1 - Math.abs(j / 10f - beat) * 5)), alpha(o == 0 ? HOT : PALE, 0.9f * left * in)); m.ribbon(RIBBON, false, 0, 0.5f); } }
        for (int i = 0, k = m.some(26, 10); i < k; i++) { float f = frac(t * 0.03f + rnd(i, 6)), a = i * 2.4f, d = r * (0.55f + 0.4f * rnd(i, 7)); m.sprite(SPARK, true, cos(a) * d, 0.2f + 3 * f, sin(a) * d, 0.13f * sin(PI * f), a, alpha(i % 2 == 0 ? PALE : HOT, left)); }
    }

    // ------------------------------------------------------------------ bursts
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        switch (spell) {
            case 0 -> shatter(m, t, dur, p);
            case 3 -> domain(m, t, dur, p * 3);
            case 5 -> pierce(m, t, dur, p);
            case 6, 7, 9 -> blow(m, t, dur, p);
            case 10 -> stuck(m, t, dur, p);
            default -> { return false; }
        }
        return true;
    }

    /** What the golem, the colossus and the slab send later: 16 ticks the fists come down, 14 a shot stopped by the slab, 26 the thing falls apart; the 22 as it stands up are the zone's job. */
    private void blow(MagicMesh m, float t, float dur, float p) {
        if (dur > 21 && dur < 23) return;
        float e = t / dur, left = 1 - smooth((e - 0.55f) / 0.45f), g = -0.95f, o = ease(e * 2.2f);
        if (dur < 15) {
            ripple(m, 0, 0.1f, 0, 1, 0, 0, 1.3f, e * 1.2f, GOLD); ripple(m, 0, 0.1f, 0, 0, 0, 1, 1.3f, e * 1.2f, PALE);
            sparks(m, 0, 0.1f, 0, 1.4f, e, 12, 5, PALE, GOLD);
            return;
        }
        boolean falls = dur > 23; float s = Math.min(2.4f, p);
        seams(m, g + 0.06f, 2.6f * s, ease(e * 3), left);
        ripple(m, 0, g + 0.15f, 0, 0, 1, 0, 2.8f * s, e * 1.4f, GOLD);
        for (int i = 0; i < 9; i++) { float a = i * TAU / 9 + 0.3f, c = cos(a), d = sin(a), up = falls ? 0.9f : 0.45f; shard(m, 0, g + 0.2f, 0, c, up, d, s * (0.3f + 1.0f * o), s * (0.9f + 1.5f * o), 0.32f * s * (1 - e), left); }
        sparks(m, 0, g + 0.4f, 0, 2.4f * s, e * 1.3f, 16, 9, PALE, GOLD);
        if (falls) leaves(m, 0, 0.3f, 0, 2.2f * s, e, 20, 0.15f, 1);
    }

    /** The bolt breaks: the guard stands for a moment, its gold rim leaves it as two great outlines and lacquer splinters fly. */
    private void shatter(MagicMesh m, float t, float dur, float p) {
        float e = t / dur, left = 1 - smooth((e - 0.55f) / 0.45f), s = 0.66f * p, yaw = (float) Math.atan2(m.eye(0), m.eye(2)), hold = 1 - smooth((t - 9) / 8);
        PaintFigure.rest(); PaintFigure.bend(0, 0, 0, t * 0.12f); fig(m, TSUBA, 0, 0.75f, 0, 0.105f * s * (0.7f + 0.5f * ease(t / 3)), yaw, 0, hold);
        float nx = sin(yaw), nz = cos(yaw);
        for (int o = 0; o < 2; o++) {
            float q = s * (o == 0 ? 0.8f + 1.9f * ease(e * 1.7f) : 0.6f + 1.2f * ease(e * 1.4f)), b0 = o == 0 ? t * 0.03f : PI / 4 - t * 0.03f;
            for (int k = 0; k < 2; k++) { for (int i = 0; i <= 28; i++) { float a = i * TAU / 28, rr = q * (0.84f + 0.2f * Math.abs(cos(2 * a))), b = a + b0; m.point(cos(b) * rr * nz, 0.2f + sin(b) * rr, -cos(b) * rr * nx, (k == 0 ? 0.55f : 0.3f) * s * (1 - 0.7f * e), alpha(k == 0 ? BLACK : o == 0 ? GOLD : PALE, left)); } m.ribbon(RIBBON, false, 0, 0.5f); }
        }
        for (int i = 0; i < 9; i++) { float a = i * TAU / 9 + 0.2f, c = cos(a), d = sin(a), o = ease(e * 2.2f); shard(m, 0, 0.2f, 0, c * nz, d, -c * nx, s * (0.4f + 2.2f * o), s * (1.5f + 2.6f * o), 0.42f * s * (1 - e), left); }
        if (t < 8) m.light(0, 0.2f, 0, 2.0f * s, GOLD, 1 - t / 8);
        leaves(m, 0, 0.2f, 0, 2.8f * s, e, 24, 0.19f * s, 1); sparks(m, 0, 0.2f, 0, 2.6f * s, e * 1.4f, 20, 3, PALE, GOLD);
        if (t > 2) ripple(m, 0, -0.85f, 0, 0, 1, 0, 2.6f * s, (t - 2) / 12, GOLD);
    }

    /** Shakudo Domain: a sword guard as wide as a house slams flat on the place, the ground becomes lacquer, and gold cranes burst up and out from it. */
    private void domain(MagicMesh m, float t, float dur, float R) {
        float e = t / dur, fall = (float) Math.pow(clamp((t + 1) / 5), 2), left = 1 - smooth((t - dur + 12) / 12), floorY = -0.95f, hit = clamp((t - 4) / (dur - 4));
        PaintFigure.rest(); PaintFigure.bend(0, 0, 0, t * 0.025f); fig(m, TSUBA, 0, floorY + 0.35f + 5 * (1 - fall), 0, R * 0.031f, 0, PI / 2, left);
        floor(m, floorY + 0.05f, 0, R * ease(t / 7), 36, alpha(VIOLET, 0.6f * left), alpha(BLACK, 0.92f * left));
        band(m, floorY + 0.09f, R * ease(t / 7), 0.28f, GOLD, left); band(m, floorY + 0.09f, R * ease(t / 7) * 0.82f, 0.09f, DEEP, left);
        for (int i = 0; i < 16; i++) { float a = i * TAU / 16, c = cos(a), d = sin(a), g = ease((t - 4) / 6), q = R * ease(t / 7) * 0.94f; arch(m, c * q, floorY + 0.1f, d * q, -d, c, 1.25f * g * (1 - 0.6f * smooth(hit * 1.5f - 0.5f)), 0.08f, i % 2 == 0 ? GOLD : PALE, left); }
        if (t > 3) {
            ripple(m, 0, floorY + 0.3f, 0, 0, 1, 0, R * 1.1f, (t - 3) / 12, PALE); ripple(m, 0, floorY + 1.1f, 0, 0, 1, 0, R * 0.9f, (t - 5) / 12, GOLD);
            swirl(m, floorY, 6.5f * ease(hit * 2), 1.6f, 0.4f, 4, t * 0.2f, 0.4f * (1 - smooth(hit * 1.4f - 0.3f)), DEEP, GOLD, left);
            for (int i = 0, n = m.some(8, 6); i < n; i++) {
                float a = i * TAU / n + 1.9f * ease(hit) + 0.3f, go = ease(hit * 1.25f), q = 1.2f + (R * 0.95f - 1.2f) * go, y = floorY + 1.0f + (2.6f + 1.8f * (i % 2)) * ease(hit * 1.5f) , c = cos(a), d = sin(a);
                float flap = 0.75f * sin(t * 0.75f + i * 1.7f), tx = c - d * 0.8f, tz = d + c * 0.8f;
                PaintFigure.rest(); PaintFigure.bend(1, 0, 0, -flap); PaintFigure.bend(2, 0, 0, flap);
                fig(m, CRANE, c * q, y, d * q, 0.05f * ease((t - 3) / 4), (float) Math.atan2(tx, tz), -0.3f * (1 - go), left);
                for (int j = 0; j <= 6; j++) { float f = j / 6f * 0.3f; float aa = a - f * 1.6f, qq = Math.max(0.5f, q - f * R * 0.8f); X[j] = cos(aa) * qq; Y[j] = y - 0.2f - f * 2.5f; Z[j] = sin(aa) * qq; }
                for (int j = 0; j <= 6; j++) m.point(X[j], Y[j], Z[j], 0.11f * (1 - j / 6.5f), alpha(GOLD, left)); m.ribbon(RIBBON, false, 0, 0.5f);
            }
            seams(m, floorY + 0.12f, R * 1.05f, ease(hit * 3), left);
            sparks(m, 0, floorY + 0.4f, 0, R * 0.8f, hit * 1.6f, 30, 5, PALE, GOLD);
        }
        if (t > 3 && t < 12) m.light(0, floorY + 1, 0, 3.5f, GOLD, 1 - (t - 3) / 9);
        leaves(m, 0, floorY + 1.6f, 0, R * 0.9f, (t - 5) / (dur - 5), 40, 0.2f, 1);
    }

    /** The lance goes through a foe: a second spear drives down through the place and nails it to the ground, and a crown of pikes of the alloy jumps up round it. */
    private void pierce(MagicMesh m, float t, float dur, float p) {
        float e = t / dur, left = 1 - smooth((e - 0.6f) / 0.4f), s = 0.75f * p, go = ease((t + 1) / 4), floorY = -0.95f, k;
        float tipY = floorY + 0.1f + 3.4f * s * (1 - go); k = 0.082f * s;
        PaintFigure.rest(); PaintFigure.bend(0, 0, 0, t * 0.05f); fig(m, SPEAR, 0.12f, tipY + 40 * k, 0, k, 0, PI / 2, left);
        for (int i = 0; i < 8; i++) {
            float a = i * TAU / 8 + 0.3f, c = cos(a), d = sin(a), g = ease((t - (i % 2)) / 4), q = s * (i % 2 == 0 ? 1.5f : 1.15f), h = s * (i % 2 == 0 ? 2.3f : 1.4f) * g * (1 - 0.5f * smooth((e - 0.6f) / 0.4f));
            if (h > 0.05f) point3(m, c * q, floorY, d * q, c * 0.45f * h, h, d * 0.45f * h, 0.55f * s, 0.08f, 0.35f, 1, 4, a, BLACK, i % 2 == 0 ? GOLD : SHEEN, left);
        }
        hoop(m, 0, floorY + 0.06f, 0, 0, 1, 0, s * (0.4f + 1.6f * go), 0.12f * s * (1 - e), 0.03f, 0, 4, DEEP, PALE, left);
        hoop(m, 0, floorY + 0.09f, 0, 0, 1, 0, s * (0.3f + 1.0f * go), 0.08f * s, 0.03f, PI / 4, 4, BLACK, SHEEN, left);
        m.streak(STREAK, true, 0, tipY + 0.3f, 0, 0, 3.0f * s, 0, 0.18f * s, alpha(PALE, 0.8f * (1 - smooth(t / 7))), alpha(GOLD, 0));
        if (t < 6) m.light(0, 0.1f, 0, 1.3f * s, PALE, 1 - t / 6);
        sparks(m, 0, floorY + 0.3f, 0, 2.2f * s, e * 1.3f, 16, 9, PALE, GOLD); leaves(m, 0, 0.1f, 0, 2.2f * s, e, 14, 0.13f * s, 1);
    }

    /** A dart goes home: two long curved razor cuts cross over the place, knives stick in round it and gold splinters spring. */
    private void stuck(MagicMesh m, float t, float dur, float p) {
        float e = t / dur, left = 1 - smooth((e - 0.6f) / 0.4f), s = 0.75f * p, o = ease((t + 1) / 4), yaw = (float) Math.atan2(m.eye(0), m.eye(2)), nx = sin(yaw), nz = cos(yaw);
        for (int i = 0; i < 2; i++) { float a = i == 0 ? 0.62f : PI - 0.62f, c = cos(a), d = sin(a), g = ease((t + 1 - i * 2.5f) / 3), w = 1 - smooth((e - 0.45f) / 0.45f);
            if (g <= 0) continue;
            for (int k = 0; k < 3; k++) { for (int j = 0; j <= 10; j++) { float f = -1 + 2 * g * j / 10f, q = f * 2.9f * s, bow = 0.45f * s * (1 - f * f) * (i == 0 ? 1 : -1), u = c * q - d * bow, v = 0.8f + d * q + c * bow;
                    m.point(u * nz, v, -u * nx, (k == 0 ? 0.75f : k == 1 ? 0.48f : 0.18f) * s * Math.max(0.03f, 1 - f * f) * w, alpha(k == 0 ? BLACK : k == 1 ? GOLD : WHITE, left)); } m.ribbon(RIBBON, false, 0, 0.5f); } }
        for (int i = 0; i < 4; i++) {
            float a = i * TAU / 4 + 0.6f, c = cos(a), d = sin(a), q = s * (1.6f - 0.6f * o), y = 0.1f + 0.5f * (i % 2);
            PaintFigure.rest(); PaintFigure.bend(0, 0, 0, i); fig(m, KNIFE, c * q, y, d * q, 0.095f * s, (float) Math.atan2(-c, -d), 0.45f, left);
        }
        ripple(m, 0, 0.25f, 0, 0, 1, 0, 2.8f * s, e * 1.3f, GOLD); ripple(m, 0, -0.85f, 0, 0, 1, 0, 2.2f * s, e * 1.1f, PALE);
        if (t < 5) m.light(0, 0.3f, 0, 1.3f * s, PALE, 1 - t / 5);
        sparks(m, 0, 0.3f, 0, 2.6f * s, e * 1.2f, 18, 13, PALE, GOLD); leaves(m, 0, 0.3f, 0, 2.3f * s, e, 12, 0.15f * s, 1);
    }
    // ------------------------------------------------------------------ Ultimate: Black Gold Flame
    /** Black lacquer spreads over the field, great blades are drawn up out of it ring by ring (0..150), then all of them ignite in black and gold fire. */
    private void ultimate(MagicMesh m, float t, float dur, float r) {
        float age = t - 150, left = 1 - smooth((t - dur + 14) / 14), open = ease(t / 30), heat = smooth((t - 150 + 50) / 50);
        floor(m, 0.04f, 0, r * 0.95f * open, 32, alpha(BLACK, 0.5f * left), alpha(BLACK, 0.92f * left));
        band(m, 0.08f, r * 0.95f * open, 0.45f, GOLD, left); band(m, 0.1f, r * 0.62f * ease((t - 15) / 30), 0.2f, GOLD, left); band(m, 0.11f, r * 0.3f * ease((t - 25) / 30), 0.14f, PALE, left);
        for (int i = 0; i < 8; i++) {                                     // inlay lines from the middle out
            float a = i * TAU / 8 + 0.2f, g = ease((t - 20 - i * 3) / 40);
            for (int k = 0; k < 4; k++) { float q = r * 0.95f * g * k / 3, b = a + (k % 2 == 0 ? 0.07f : -0.07f); X[k] = cos(b) * q; Y[k] = 0.13f; Z[k] = sin(b) * q; }
            if (g > 0) wire(m, 4, 0.07f, GOLD, left);
        }
        for (int ring = 0; ring < 2; ring++) {
            int n = ring == 0 ? 6 : 10; float q = r * (ring == 0 ? 0.45f : 0.82f);
            for (int i = 0; i < n; i++) {                                 // the blades, drawn one after the other
                float a = i * TAU / n + ring * 0.3f, up = ease((t - 30 - ring * 40 - i * 6) / 14), x = cos(a) * q, z = sin(a) * q;
                if (up <= 0) continue;
                float k = ring == 0 ? 0.17f : 0.21f, tall = 33 * k;
                PaintFigure.rest(); PaintFigure.bend(0, -PI / 2 + 0.12f * sin(i * 2.6f), 0, 0); fig(m, KNIFE, x, -tall * 0.55f + tall * 0.9f * up, z, k, -a + PI / 2, 0, left);
                if (up < 1) hoop(m, 0.14f, x, z, 1, 0, 0, 1.2f * up, 0.06f, 0.03f, t * 0.2f, 12, DEEP, PALE, left * (1 - up * up));
                float lit = span(t, 150 - 40 + i * 2 + ring * 8, 150 - 24 + i * 2 + ring * 8, 150 + 24, 150 + 44) * (age >= 0 ? 1.7f : 0.7f);
                if (lit > 0.05f) { tongue(m, x, z, tall * 0.85f * lit, 0.75f * lit, t, i + ring * 20, BLACK, VIOLET); tongue(m, x + 0.15f, z - 0.15f, tall * 0.55f * lit, 0.45f * lit, t + 7, i + ring * 30, 0xFFD85408, 0xFFFFE060); }
            }
        }
        float high = 10 + 0.3f * sin(t * 0.08f), big = ease((t - 60) / 40) * (1 - smooth((age - 8) / 16));
        if (big > 0.02f) { PaintFigure.rest(); PaintFigure.bend(0, 0, 0, t * 0.04f); fig(m, TSUBA, 0, high, 0, 0.26f * big, 0, PI / 2, left); }
        if (age >= -40 && age < 0 && big > 0.02f) for (int i = 0; i < 6; i++) { float a = i * TAU / 6 + t * 0.05f; shard(m, 0, high, 0, cos(a), -0.3f, sin(a), 4.2f, 4.2f + 2.5f * heat, 0.22f, left); }
        if (age < 0) return;
        float h = clamp(age / 24);
        for (int i = 0, k = m.some(36, 18); i < k; i++) {                  // the ring of fire that runs out
            float a = i * TAU / k, q = r * ease(age / 20), x = cos(a) * q, z = sin(a) * q;
            if (h < 1 && q > 4.5f) tongue(m, x, z, (4.2f + 2 * rnd(i, 3)) * (1 - h), 0.8f * (1 - h * 0.5f), t, i + 60, i % 2 == 0 ? BLACK : 0xFFD85408, i % 2 == 0 ? VIOLET : 0xFFFFD040);
        }
        if (Math.abs(m.eye(0)) + Math.abs(m.eye(2)) > 4) for (int i = 0, k = m.some(5, 3); i < k; i++) { float a = i * TAU / k, q = i == 0 ? 0 : r * 0.22f; tongue(m, cos(a) * q, sin(a) * q, 9 * ease(age / 6) * (1 - smooth((age - 20) / 24)), 1.5f * (1 - h * 0.6f), t + i * 5, i + 90, i % 2 == 0 ? BLACK : 0xFFC2400C, i % 2 == 0 ? VIOLET : 0xFFFFD040); }
        leaves(m, 0, 6, 0, r, clamp(age / 34), 60, 0.5f, left);
        band(m, 0.2f, r * 1.02f * ease(age / 12), 1.6f * (1 - h) + 0.1f, PALE, 1 - h);
    }
}
