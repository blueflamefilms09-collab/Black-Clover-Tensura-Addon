package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/**
 * Anti-Magic after Asta. The stuff itself is black, ragged and dense with a dark red rim; it gives no light and does not glitter. What it breaks is the
 * other side's magic, drawn pale blue so that the break can be seen. The demon swords are the mod's own four, modelled in blocks.
 */
final class AntiMagicSpells extends MagicArt {
    private static final String[] PAGES = {"demon_slayer_slash", "black_divider", "black_meteorite", "black_hurricane", "bull_thrust", "infinite_slash", "infinite_slash_equinox",
            "dispelling_thrust", "black_sweep", "black_guard", "causality_break", "black_slash_barrage", "dweller_flight", "magic_negating_barrier"};
    private static final int SLASH = 0, DIVIDER = 1, METEORITE = 2, HURRICANE = 3, BULL = 4, INFINITE = 5, EQUINOX = 6, DISPEL = 7, SWEEP = 8, GUARD = 9, CAUSALITY = 10, BARRAGE = 11, FLIGHT = 12, BARRIER = 13;
    private static final int BLACK = 0xFF040104, RIM = 0xFF8C0A18, CRIMSON = 0xFF7E0A16, DARKRED = 0xFF3C030C, SPELL = 0xFF7FC4F0, PALE = 0xFFE4F6FF, DUST = 0xFF4A3A2E, DUSTLIGHT = 0xFF8C7660;
    private static final int RAG = NAMES.length - 2, KIT = NAMES.length - 1;              // the ragged band (magic_own_draft) and the swords and the bull
    private static final PaintFigure SLAYER = new PaintFigure("antimagic_slayer", KIT), DWELLER = new PaintFigure("antimagic_dweller", KIT), DESTROYER = new PaintFigure("antimagic_destroyer", KIT),
            SLASHER = new PaintFigure("antimagic_slasher", KIT), HEAD = new PaintFigure("antimagic_bull", KIT);
    @Override String[] pages() { return PAGES; }

    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        switch (spell) {
            case SLASH -> blackSlash(m, t, dur, len);
            case DIVIDER -> divider(m, t, dur, len);
            case METEORITE -> meteorite(m, t, dur, len);
            case BULL -> bull(m, t, dur, len);
            case INFINITE -> infinite(m, t, dur, len);
            case EQUINOX -> equinox(m, t, dur, len);
            case DISPEL -> dispel(m, t, dur, len);
            case SWEEP -> sweep(m, t, dur, len);
            case GUARD -> guard(m, t, dur);
            case CAUSALITY -> causality(m, t, dur, len);
            case BARRAGE -> barrage(m, t, dur, len);
            case FLIGHT -> flight(m, t, dur, len);
            default -> { return false; }
        }
        return true;
    }

    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        if (spell == HURRICANE) hurricane(m, t, dur, r);
        else if (spell == BARRIER) barrier(m, t, dur, r);
        else return false;
        return true;
    }

    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        if (spell != BARRAGE) return false;
        barrageHit(m, t, dur);
        return true;
    }

    // ------------------------------------------------------------------ the stuff itself
    /** Alpha of the ragged picture for what is left of it: below .55 even its heart is gone. */
    private static float worn(float left) { return left < 0.02f ? 0 : 0.56f + 0.44f * clamp(left); }

    /** A torn band through the first n points of X, Y, Z with the half widths W, turned to the eye: dark red first, black over it. */
    private static void band(MagicMesh m, int n, float repeat, float scroll, float left) { band(m, n, repeat, scroll, left, RIM); }

    private static void band(MagicMesh m, int n, float repeat, float scroll, float left, int rim) {
        float a = worn(left);
        if (a <= 0) return;
        for (int o = 0; o < 2; o++) {
            for (int i = 0; i < n; i++) m.point(X[i], Y[i], Z[i], W[i] * (o == 0 ? 1.34f : 1), alpha(o == 0 ? rim : BLACK, o == 0 ? a * 0.95f : a));
            m.ribbon(RAG, false, repeat, scroll);
        }
    }

    /** A torn tongue of it from a point along d, curling as it goes. */
    private static void tongue3(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float half, float t, int seed, float left) {
        if (left < 0.02f || len(dx, dy, dz) < 0.05f) return;
        float l = len(dx, dy, dz);
        for (int i = 0; i <= 6; i++) {
            float f = i / 6f, k = 0.13f * l * f * sin(t * 0.8f + seed * 2.3f - f * 4);
            X[i] = x + dx * f + k; Y[i] = y + dy * f + 0.5f * k; Z[i] = z + dz * f - k * (seed % 2 == 0 ? 1 : -1);
            W[i] = half * (i == 6 ? 0.02f : (0.55f + 2.0f * f) * (1 - f) + 0.08f);
        }
        band(m, 7, 0.55f + 0.12f * l, rnd(seed, 3) - t * 0.11f, left);
    }

    /**
     * A torn crescent: round c in the plane of u and v (u to the middle of the arc), from angle a0 to a1, {@code wide} at its belly. The outer edge is the cutting one and carries the thin crimson line.
     */
    private static void crescent(MagicMesh m, float cx, float cy, float cz, float ux, float uy, float uz, float vx, float vy, float vz, float r, float a0, float a1, float wide, float scroll, float left) {
        float al = worn(left);
        if (al <= 0 || r < 0.05f) return;
        int n = Math.max(6, m.some(18, 8));
        for (int o = 0; o < 2; o++) {
            for (int i = 0; i <= n; i++) {
                float f = i / (float) n, a = mix(a0, a1, f), c = cos(a), s = sin(a), w = wide * (float) Math.pow(Math.max(0.001f, sin(PI * f)), 0.6) * (o == 0 ? 1.16f : 1);
                float ox = ux * c + vx * s, oy = uy * c + vy * s, oz = uz * c + vz * s, in = r - w * (o == 0 ? 1.0f : 0.95f), out = r + w * (o == 0 ? 0.55f : 0.34f), col = o == 0 ? al * 0.95f : al;
                int k = alpha(o == 0 ? RIM : BLACK, col);
                m.node(cx + ox * in, cy + oy * in, cz + oz * in, 0, scroll + f * r * 0.42f, k); m.node(cx + ox * out, cy + oy * out, cz + oz * out, 1, scroll + f * r * 0.42f, k);
            }
            m.net(RAG, false, 2);
        }
        for (int i = 0; i <= n; i++) {                                            // the edge
            float f = i / (float) n, a = mix(a0, a1, f), c = cos(a), s = sin(a), q = r + wide * 0.2f * sin(PI * f);
            m.point(cx + (ux * c + vx * s) * q, cy + (uy * c + vy * s) * q, cz + (uz * c + vz * s) * q, 0.022f + wide * 0.05f * sin(PI * f), alpha(CRIMSON, 0.85f * left * sin(PI * Math.max(0.03f, f))));
        }
        m.ribbon(RIBBON, false, 1.4f, scroll);
    }

    /** Red-and-black crackle, the jagged lines that run over Anti-Magic. */
    private static void crackle(MagicMesh m, float x0, float y0, float z0, float x1, float y1, float z1, float half, int seed, float on) {
        if (on < 0.05f) return;
        for (int o = 0; o < 2; o++) {
            for (int i = 0; i <= 7; i++) {
                float f = i / 7f, k = i == 0 || i == 7 ? 0 : len(x1 - x0, y1 - y0, z1 - z0) * 0.22f;
                m.point(mix(x0, x1, f) + (rnd(i, seed) - 0.5f) * k, mix(y0, y1, f) + (rnd(i, seed + 5) - 0.5f) * k, mix(z0, z1, f) + (rnd(i, seed + 9) - 0.5f) * k, half * (o == 0 ? 2.1f : 0.7f) * (1.1f - f), alpha(o == 0 ? BLACK : CRIMSON, on));
            }
            m.ribbon(RIBBON, false, 0.8f, 0.2f);
        }
    }

    /** Angular black splinters with a red face, thrown out of a point; e 0..1. */
    private static void splinters(MagicMesh m, float x, float y, float z, float reach, float e, int many, int salt, float size, float ground) {
        if (e <= 0 || e >= 1) return;
        for (int i = 0, n = m.some(many, many / 3); i < n; i++) {
            float a = i * 2.39996f + salt, up = 0.2f + 0.9f * rnd(i, salt), d = reach * ease(e) * (0.35f + 0.65f * rnd(i, salt + 3)), dx = cos(a), dz = sin(a), s = size * (1 - 0.6f * e) * (0.6f + rnd(i, salt + 7));
            float py = Math.max(ground, y + reach * up * ease(e) * 0.8f - reach * 1.1f * e * e);
            point3(m, x + dx * d, py, z + dz * d, dx * s * 1.9f, (up - 1.4f * e) * s * 1.9f, dz * s * 1.9f, s * 0.6f, s, 0.3f, 0.5f, 3, i + e * 9, BLACK, 0xFF5A0812, 1);
        }
    }

    /** The shock of it: five torn arcs thrown out across n. */
    private static void shock(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float r, float open) {
        if (open <= 0 || open >= 1) return;
        axes(nx, ny, nz);
        for (int k = 0; k < 5; k++) {
            float q = r * ease(open) * (0.85f + 0.3f * rnd(k, 14)), w = (0.14f + 0.14f * r) * (1 - open);
            for (int i = 0; i <= 6; i++) {
                float a = k * TAU / 5 + i * TAU / 6 * 0.14f, out = q * (1 + 0.14f * sin(PI * i / 6f)), c = cos(a) * out, d = sin(a) * out;
                X[i] = x + F[3] * c + F[6] * d; Y[i] = y + F[4] * c + F[7] * d; Z[i] = z + F[5] * c + F[8] * d; W[i] = w * (0.1f + sin(PI * i / 6f));
            }
            band(m, 7, q * 0.6f, k * 0.23f - open, 1 - open * open, DARKRED);
        }
    }

    /** A split in the ground: a jagged flat line from a point, red along its lips. */
    private static void crack(MagicMesh m, float x, float y, float z, float dx, float dz, float length, float half, int seed, float left) {
        if (left < 0.04f || length < 0.1f) return;
        float px = -dz, pz = dx, l = len(px, pz, 0); px /= l; pz /= l;
        for (int o = 0; o < 2; o++) {
            for (int i = 0; i <= 8; i++) {
                float f = i / 8f, k = (rnd(i, seed) - 0.5f) * 0.22f * (i == 0 ? 0 : 1) * Math.min(3, length);
                m.point(x + dx * length * f + px * k, y + o * 0.02f, z + dz * length * f + pz * k, half * (1 - 0.85f * f) * (o == 0 ? 2 : 0.9f), alpha(o == 0 ? RIM : BLACK, worn(left) * (o == 0 ? 0.9f : 1)));
            }
            m.blade(RAG, false, length * 0.3f, rnd(seed, 2), px, 0, pz);
        }
    }

    // ------------------------------------------------------------------ what is broken: the other side's magic
    /** A ring of spellwork round n that breaks into six pieces; {@code broken} 0..1. */
    private static void spellRing(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float r, float spin, float broken, float left) {
        if (left < 0.04f) return;
        axes(nx, ny, nz);
        for (int k = 0; k < 6; k++) {
            float a = spin + TAU * k / 6, mid = a + TAU / 12, off = ease(broken) * r * (0.35f + 0.5f * rnd(k, 11)), tw = broken * (rnd(k, 5) - 0.5f) * 1.8f, drop = broken * broken * r * (0.2f + 0.7f * rnd(k, 3));
            float mx = F[3] * cos(mid) + F[6] * sin(mid), my = F[4] * cos(mid) + F[7] * sin(mid), mz = F[5] * cos(mid) + F[8] * sin(mid);
            for (int o = 0; o < 3; o++) {
                float rad = o == 2 ? r * 0.62f : r;
                for (int i = 0; i <= 4; i++) {
                    float q = a + TAU / 6 * (i / 4f) * (0.97f - 0.25f * broken), b = mid + (q - mid) * cos(tw), c = cos(b) * rad, s = sin(b) * rad;
                    m.point(x + F[3] * c + F[6] * s + mx * off + F[0] * (rad - r * 0.8f) * sin(tw), y + F[4] * c + F[7] * s + my * off - drop + (q - mid) * sin(tw) * r * 0.4f, z + F[5] * c + F[8] * s + mz * off,
                            r * (o == 0 ? 0.12f : o == 1 ? 0.05f : 0.035f), alpha(o == 0 ? 0xFF2E6CB0 : o == 1 ? PALE : SPELL, left));
                }
                m.ribbon(RIBBON, o == 1, 0.6f, 0.2f);
            }
        }
    }

    /** A bolt of someone's magic flying along d; {@code cut} 0..1: it comes apart in two halves across s. */
    private static void foeBolt(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float r, float cut, float sx, float sy, float sz) {
        float l = Math.max(0.01f, len(dx, dy, dz)), ux = dx / l, uy = dy / l, uz = dz / l, left = 1 - smooth((cut - 0.45f) / 0.55f);
        if (left < 0.04f) return;
        for (int h = -1; h <= 1; h += 2) {
            if (cut <= 0 && h > 0) continue;
            float k = cut * r * 4 * h, px = x + sx * k, py = y + sy * k, pz = z + sz * k, q = r * (cut > 0 ? 0.7f : 1);
            m.streak(RIBBON, false, px - ux * r * 4.5f - sx * k * 0.5f, py - uy * r * 4.5f - sy * k * 0.5f, pz - uz * r * 4.5f - sz * k * 0.5f, ux * r * 4.5f + sx * k * 0.5f, uy * r * 4.5f + sy * k * 0.5f, uz * r * 4.5f + sz * k * 0.5f, q * 0.9f, alpha(0xFF2E6CB0, 0), alpha(0xFF2E6CB0, left));
            point3(m, px, py, pz, ux * q * 1.6f, uy * q * 1.6f, uz * q * 1.6f, q * 0.75f, q * 0.9f, 0.45f, 1, 4, cut * 3, 0xFF3D86CC, PALE, left);
            m.sprite(SOFT, true, px, py, pz, q * 1.8f, 0, alpha(SPELL, 0.5f * left));
        }
    }

    // ------------------------------------------------------------------ the swords
    /** A demon sword with its hand at x, y, z: yaw as for any figure (PI/2 points along +x), tip below 0 raises the blade, roll turns it about its own length. */
    private static void sword(MagicMesh m, PaintFigure f, float x, float y, float z, float size, float yaw, float tip, float roll, float left) {
        if (left < 0.04f || size < 0.004f) return;
        PaintFigure.rest(); PaintFigure.bend(0, 0, 0, roll);
        f.draw(m, x, y, z, size, yaw, tip, -99, 99, 0.1f, alpha(0xFFFFFFFF, worn(left)));
    }

    // ================================================================== Black Slash
    /** Black Slash: a tall slanted crescent leaves the Demon-Dweller and flies; what magic hangs in its way falls in halves. */
    private static void blackSlash(MagicMesh m, float t, float dur, float len) {
        float gone = span(t, dur - 2.6f, dur - 0.2f, dur + 9, dur + 10), left = 1 - gone, x = 2.6f + (len - 2.6f) * clamp((t + 0.6f) / dur);
        float swing = ease(t / 3.5f);
        sword(m, DWELLER, 1.5f, mix(0.9f, -0.7f, swing), mix(1.2f, -0.2f, swing), 0.05f, mix(0.5f, 2.2f, swing), mix(-1.2f, 0.45f, swing), 0.4f, 1 - smooth((t - 3) / 2.5f));
        float uy = 0.72f, uz = 0.70f, fx = 0.72f, fy = -0.486f, fz = 0.50f;       // the blade of the wave leans like the cut, and is turned so its curve shows from behind
        for (int k = 2; k >= 0; k--) {
            float back = x - k * 1.7f, s = 1 - 0.2f * k;
            if (back < 1.2f) continue;
            float r = 2.6f * s * clamp(0.45f + t / 4);
            crescent(m, back - fx * r, 0.15f - fy * r, -fz * r, fx, fy, fz, 0, uy, uz, r, -1.45f, 1.45f, 1.15f * s, k * 0.37f - t * 0.12f, (k == 0 ? 1 : 0.62f - 0.18f * k) * left);
        }
        float r = 2.6f * clamp(0.45f + t / 4);
        for (int k = 0; k < 2; k++) {                                              // the two horns drag torn tails
            float s = k == 0 ? 1 : -1, hx = x - fx * r * 0.88f, hy = 0.15f - fy * r * 0.88f + uy * r * 0.95f * s, hz = -fz * r * 0.88f + uz * r * 0.95f * s;
            tongue3(m, hx, hy, hz, -Math.min(4.5f, x - 1), 0.35f * s, 0.4f * s, 0.34f, t, 3 + k, left);
            crackle(m, x - 0.1f, 0.15f, 0, hx - 1.6f, hy * 1.1f, hz * 1.1f, 0.06f, (int) t * 3 + k, left);
        }
        float cut = (x - len * 0.55f) / 5;                                         // the spell it goes through
        if (cut > -0.6f) spellRing(m, len * 0.55f, 0.15f, 0, 1, 0, 0, 1.7f, t * 0.1f, clamp(cut * 1.4f), clamp((cut + 0.6f) * 2) * left);
        splinters(m, x, 0.15f, 0, 2.6f, gone, 12, 5, 0.22f, -1.4f);
    }

    // ================================================================== Black Divider
    /** Black Divider: Anti-Magic piles onto the Demon-Slayer until the blade is as long as the reach, and the flat of it goes through everything in front. */
    private static void divider(MagicMesh m, float t, float dur, float len) {
        float f = ease((t + 0.6f) / 6), left = 1 - span(t, dur - 8, dur - 0.5f, dur + 9, dur + 10), a0 = 1.25f, at = mix(a0, -1.2f, f), grow = clamp(0.45f + t / 3), R = len * grow;
        // the wall the stroke leaves: from high on the right to low on the left
        for (int o = 0; o < 2; o++) for (int lay = 0; lay < 2; lay++) {
            int n = m.some(20, 10);
            float radius = R * (lay == 0 ? 0.93f : 0.7f), tall = (lay == 0 ? 1.55f : 0.8f) * grow;
            for (int i = 0; i <= n; i++) {
                float g = i / (float) n, a = mix(a0, at, g), y = mix(1.45f, -1.05f, (a0 - a) / 2.45f) + 0.2f * lay, h = tall * (float) Math.pow(g, 0.45) * (o == 0 ? 1.2f : 1) * (1 - 0.35f * smooth((g - 0.85f) / 0.15f)), al = worn(left * smooth(g * 3));
                int c = alpha(o == 0 ? RIM : BLACK, al);
                m.node(cos(a) * radius, y - h, sin(a) * radius, 0, i * 0.19f - t * 0.05f + lay, c); m.node(cos(a) * radius, y + h * 0.9f, sin(a) * radius, 1, i * 0.19f - t * 0.05f + lay, c);
            }
            m.net(RAG, false, 2);
        }
        // the grown blade itself, with its slanted head and the slot of the Demon-Slayer
        float dx = cos(at), dz = sin(at), y = mix(1.45f, -1.05f, (a0 - at) / 2.45f), stay = 1 - smooth((t - 7) / 5);
        if (stay > 0) {
            for (int o = 0; o < 2; o++) {
                for (int i = 0; i <= 8; i++) {
                    float g = i / 8f, r = mix(2.6f, R * 1.03f, g), h = (o == 0 ? 1.32f : 1.05f) * grow * (i == 8 ? 0.25f : 0.75f + 0.25f * g), al = worn(stay);
                    int c = alpha(o == 0 ? CRIMSON : BLACK, al);
                    m.node(dx * r, y * (0.35f + 0.65f * g) - h, dz * r, 0.04f, i * 0.33f, c); m.node(dx * (r + (i == 8 ? 0 : 0.5f)), y * (0.35f + 0.65f * g) + h * (i == 7 ? 1.25f : 1), dz * (r + (i == 8 ? 0 : 0.5f)), 0.96f, i * 0.33f, c);
                }
                m.net(RAG, false, 2);
            }
            for (int i = 0; i <= 8; i++) { float g = i / 8f, r = mix(3.4f, R * 0.72f, g); m.point(dx * r, y * (0.35f + 0.65f * mix(0.2f, 0.65f, g)), dz * r, 0.13f * grow, alpha(CRIMSON, stay)); }        // its slot
            m.ribbon(RIBBON, false, 2, t * 0.1f);
            sword(m, SLAYER, dx * 2.1f, y * 0.3f - 0.25f, dz * 2.1f, 0.085f, (float) Math.atan2(dx, dz), -(float) Math.atan2(y * 0.65f, R - 2.6f), 0, stay);
        }
        // spells batted back where they came from
        for (int k = 0; k < 3; k++) {
            float a = 0.55f - 0.55f * k, meet = 4.6f + 0.5f * k, hit = 2.4f + k * 1.1f, d = t < hit ? meet + (hit - t) * 1.5f : meet + (t - hit) * 1.7f, out = t < hit ? -1 : 1;
            float px = cos(a) * d, pz = sin(a) * d, py = 0.3f + 0.45f * k;
            if (d < len + 5) foeBolt(m, px, py, pz, out * cos(a), 0, out * sin(a), 0.34f, 0, 0, 0, 0);
            float e = (t - hit) / 6;
            if (e > 0 && e < 1) { shock(m, cos(a) * meet, py, sin(a) * meet, cos(a), 0, sin(a), 1.5f, e); splinters(m, cos(a) * meet, py, sin(a) * meet, 1.8f, e, 8, k, 0.18f, -1.4f); }
        }
        for (int i = 0, n = m.some(9, 5); i < n; i++) {                            // tatters rising off the whole arc
            float g = (i + 0.5f * rnd(i, 7)) / n, a = mix(a0, -1.2f, g), r = R * (0.65f + 0.35f * rnd(i, 1)), life = (t - 3 - g * 4) / 9;
            if (life <= 0 || life >= 1) continue;
            tongue3(m, cos(a) * r, mix(1.45f, -1.05f, g) + 0.5f + life * 1.6f + rnd(i, 5), sin(a) * r, (rnd(i, 2) - 0.5f) * 1.2f, (1.3f + 1.6f * rnd(i, 4)) * (1 - 0.6f * life), (rnd(i, 3) - 0.5f) * 1.2f, 0.55f * (1 - 0.5f * life), t, i, 1 - life * life);
        }
        for (int i = 0; i < 5; i++) { float a = 1.0f - 0.5f * i; crack(m, cos(a) * 2.4f, -1.42f, sin(a) * 2.4f, cos(a), sin(a), (len - 2.4f) * ease((t - 2) / 5), 0.3f, i * 7, left); }
    }

    // ================================================================== Black Meteorite
    /** Black Meteorite: coated whole in Anti-Magic he goes up and comes down on the mark as a black rock that bursts the ground. */
    private static void meteorite(MagicMesh m, float t, float dur, float len) {
        float land = 7, f = clamp((t + 0.8f) / (land + 0.8f)), out = 1 - span(t, dur - 4, dur - 0.3f, dur + 9, dur + 10);
        if (t < land) {
            float x = mix(1.2f, len, f), y = arcY(f), g = Math.max(0, f - 0.06f), vx = x - mix(1.2f, len, g), vy = y - arcY(g), l = Math.max(0.01f, len(vx, vy, 0));
            vx /= l; vy /= l;
            float r = 1.45f * clamp(0.5f + t / 3);
            for (int i = 0, n = m.some(10, 6); i < n; i++) {                        // the coat streams back
                float a = i * TAU / n, ox = -vy * cos(a), oy = vx * cos(a), oz = sin(a), back = 2.6f + 2.4f * rnd(i, 4) + sin(t * 2 + i);
                back = Math.min(back, x + 0.4f);
                tongue3(m, x + ox * r * 0.55f + vx * r * 0.45f, y + oy * r * 0.55f + vy * r * 0.45f, oz * r * 0.55f, -vx * back + ox * 1.3f, -vy * back + oy * 1.3f, oz * 1.3f, 0.66f, t * 1.4f, i, 1);
            }
            rock(m, x, y, 0, r * 0.95f, t * 0.7f, BLACK, 0xFF6A0A16); rock(m, x + vx * 0.3f, y + vy * 0.3f, 0, r * 0.75f, 2.4f - t * 0.9f, BLACK, 0xFF40060E);
            for (int i = 0; i < 4; i++) crackle(m, x, y, 0, x + (rnd(i, (int) t) - 0.5f) * 3, y + (rnd(i, (int) t + 2) - 0.5f) * 3, (rnd(i, (int) t + 4) - 0.5f) * 3, 0.08f, (int) t + i, 1);
            sword(m, SLAYER, x + vx * 0.5f, y + vy * 0.5f - 0.1f, 0.55f, 0.055f, PI / 2, -(float) Math.asin(clamp(vy * 0.5f + 0.5f) * 2 - 1), 0, 1);
        }
        for (int i = 0; i <= 16; i++) {                                            // the track it leaves in the air
            float g = Math.min(f, i / 16f);
            X[i] = mix(1.2f, len, g); Y[i] = arcY(g); Z[i] = 0; W[i] = 0.5f * (float) Math.sin(PI * clamp(i / 16f * 0.9f + 0.05f));
        }
        band(m, 17, len * 0.18f, -t * 0.2f, (1 - smooth((t - land) / 6)) * smooth(t / 2));
        float e = (t - land) / (dur - land);
        if (e < 0) return;
        float g = -1.0f, rise = ease(e * 2.6f);
        for (int i = 0, n = m.some(11, 6); i < n; i++) {                           // the eruption
            float a = i * TAU / n + 0.3f, rr = 2.3f + 1.6f * (i % 2) * ease(e * 2), h = (i % 2 == 0 ? 4.8f : 3.0f) * rise * (1 - 0.35f * e);
            tongue3(m, len + cos(a) * rr * 0.75f, g, sin(a) * rr * 0.75f, cos(a) * rr * 0.9f, h, sin(a) * rr * 0.9f, 0.62f, t, i, out);
        }
        for (int k = -1; k <= 1; k += 2) tongue3(m, len + 1.0f, g, k * 2.1f, 0.5f, 6.4f * rise * (1 - 0.3f * e), k * 0.9f, 1.1f, t, 17 + k, out);        // two tall ones, leaving his sight free
        for (int i = 0; i < 9; i++) { float a = i * TAU / 9; crack(m, len, g + 0.04f, 0, cos(a), sin(a), 4.2f * rise, 0.38f, i + 3, out); }
        shock(m, len, g + 0.15f, 0, 0, 1, 0, 4.6f, clamp(e * 2.2f));
        splinters(m, len, g + 0.3f, 0, 4.2f, clamp(e * 1.4f), 22, 9, 0.34f, g);
        for (int i = 0, n = m.some(8, 4); i < n; i++) { float a = i * TAU / n; FlowSoft.puff(m, len + cos(a) * 3.2f * ease(e * 2), g + 0.3f + e, sin(a) * 3.2f * ease(e * 2), 0.9f + e, DUST, DUSTLIGHT, 0.7f * (1 - e), i, t); }
    }

    private static float arcY(float f) { return mix(0.3f, -0.4f, f) + 3.4f * sin(PI * f) * (1 - 0.2f * f); }

    // ================================================================== Black Hurricane
    /** Black Hurricane: he spins with the Demon-Slayer out and a tall funnel of torn black winds up round him, wider the higher it goes; spells are dragged in and snuffed. */
    private static void hurricane(MagicMesh m, float t, float dur, float r) {
        float rise = ease((t + 1) / 9), left = 1 - span(t, dur - 9, dur - 0.3f, dur + 9, dur + 10), spin = t * 0.55f, tall = 6.2f * rise;
        for (int k = 0; k < 4; k++) {                                              // four arms corkscrew up the funnel
            int n = 20;
            for (int i = 0; i <= n; i++) {
                float f = i / (float) n, a = spin + k * TAU / 4 + f * 5.2f, q = r * (0.4f + 0.46f * f * f) * (0.75f + 0.25f * rise);
                X[i] = cos(a) * q; Z[i] = sin(a) * q; Y[i] = 0.05f + tall * f + 0.12f * sin(t * 0.9f + i);
                W[i] = (0.04f + 0.17f * sin(PI * Math.min(1, f * 0.9f + 0.05f)) + 0.08f * f) * rise * (r / 4);
            }
            band(m, n + 1, 3.4f, -t * 0.22f + k * 0.27f, left);
            for (int i = 0; i <= n; i++) m.point(X[i], Y[i] + W[i] * 0.8f, Z[i], 0.02f * sin(PI * i / n), alpha(CRIMSON, 0.85f * left));
            m.ribbon(RIBBON, false, 2, -t * 0.1f);
        }
        for (int k = 0; k < 3; k++) {                                              // torn rings of wind, wider and higher, turning faster than the arms
            float h = tall * (0.3f + 0.34f * k), f = 0.3f + 0.34f * k, q = r * (0.45f + 0.46f * f * f), a0 = spin * (1.5f + 0.2f * k) + k * 2.2f;
            for (int i = 0; i <= 16; i++) { float a = a0 + i / 16f * 4.0f; X[i] = cos(a) * q; Z[i] = sin(a) * q; Y[i] = h + 0.3f * sin(a - a0); W[i] = 0.3f * sin(PI * clamp(0.06f + i / 17f)) * rise; }
            band(m, 17, q * 1.2f, -t * 0.3f + k * 0.4f, left * 0.95f);
        }
        float a = t * 0.8f, sx = cos(a), sz = sin(a);                              // the Demon-Slayer whirls at the end of his arms, low
        crescent(m, 0, 0.25f, 0, sx, 0, sz, sz, 0, -sx, r * 0.55f, -0.15f, 2.3f, 0.24f * r / 4, -t * 0.2f, left * rise);
        sword(m, SLAYER, sx * 1.3f, 0.45f, sz * 1.3f, 0.065f * r / 4, (float) Math.atan2(sx, sz), 0, 0.1f, left);
        for (int i = 0, n = t < dur - 6 ? m.some(6, 3) : 0; i < n; i++) {          // magic drawn in from far out: it breaks at the wall of the storm
            float life = frac(t / 17 + i / (float) n), from = i * 2.39996f, q = r * (1.6f - 0.9f * ease(life)), b = from + life * life * 3.4f, y = 1.8f + 2.8f * rnd(i, 6);
            float px = cos(b) * q, pz = sin(b) * q;
            foeBolt(m, px, y, pz, -cos(b) - sin(b) * life, 0, -sin(b) + cos(b) * life, 0.13f, clamp((life - 0.55f) / 0.4f) * left, 0, 1, 0);
            if (life > 0.55f) splinters(m, px, y, pz, 0.9f, (life - 0.55f) / 0.45f, 5, i, 0.13f, 0);
        }
        for (int i = 0, n = m.some(9, 5); i < n; i++) {                            // the ground is scoured
            float b = -spin * 0.6f + i * TAU / n, q = r * (0.6f + 0.3f * rnd(i, 8));
            tongue3(m, cos(b) * q, 0.05f, sin(b) * q, -sin(b) * 1.4f, 0.4f + 0.4f * rnd(i, 2), cos(b) * 1.4f, 0.26f, t, i, left * rise);
        }
        for (int i = 0; i < 3; i++) { float b = spin * 1.3f + i * 2.1f, h = 1.6f + i * 1.3f; crackle(m, cos(b) * r * 0.5f, h - 0.8f, sin(b) * r * 0.5f, cos(b + 1.1f) * r * 0.8f, h + 0.8f, sin(b + 1.1f) * r * 0.8f, 0.04f, (int) (t / 2) + i, left * rise); }
    }

    // ================================================================== Bull Thrust
    /** Bull Thrust: both blades pointed ahead he goes through them like the bull of his squad: a great black head with red eyes, hoof dust behind. */
    private static void bull(MagicMesh m, float t, float dur, float len) {
        float run = 8, f = clamp((t + 0.8f) / (run + 0.8f)), x = mix(2.6f, len + 2.2f, f), e = clamp((t - run) / (dur - run)), left = 1 - smooth((e - 0.45f) / 0.55f), grow = clamp(0.55f + t / 4);
        float toss = e <= 0 ? 0.12f * sin(t * 2.4f) : -0.75f * ease(e * 2.2f), y = 0.7f + (e > 0 ? 0.8f * ease(e * 2) : 0.12f * Math.abs(sin(t * 1.7f)));
        PaintFigure.rest();
        HEAD.draw(m, x, y, 0, 0.17f * grow, PI / 2, toss, -99, 99, 0.1f, alpha(0xFFFFFFFF, worn(left)));
        sword(m, SLAYER, x - 0.2f, y - 1.45f + e * 1.8f, 1.9f * grow, 0.072f * grow, PI / 2 - 0.06f, -0.08f - e * 1.1f, 0, left);
        sword(m, DWELLER, x - 0.2f, y - 1.45f + e * 1.8f, -1.9f * grow, 0.062f * grow, PI / 2 + 0.06f, -0.08f - e * 1.1f, 0, left);
        for (int s = -1; s <= 1; s += 2) {
            m.sprite(SOFT, true, x + 0.75f, y + 0.28f, s * 0.78f * grow, 0.34f, 0, alpha(CRIMSON, 0.9f * left));
            tongue3(m, x - 1.3f, y - 0.5f, s * 1.0f * grow, -Math.min(5.5f, x - 1.4f), 0.1f, s * 0.7f, 0.5f, t * 1.5f, 2 + s, left);
            tongue3(m, x - 1.3f, y - 1.3f, s * 0.6f * grow, -Math.min(6.5f, x - 1.4f), -0.1f, s * 0.5f, 0.4f, t * 1.5f, 6 + s, left);
        }
        for (int i = 0, n = m.some(10, 5); i < n; i++) {                           // hoof dust and split ground along the way
            float at = mix(1.5f, len, (i + 0.5f) / n), age = (t - (at - 2.6f) / (len - 2.6f) * run) / 7;
            if (age <= 0 || age >= 1) continue;
            float s = i % 2 == 0 ? 1 : -1;
            FlowSoft.puff(m, at, -1.0f + 0.7f * age, s * (0.8f + age), 0.5f + 0.7f * age, DUST, DUSTLIGHT, 0.85f * (1 - age), i, t);
            crack(m, at, -1.45f, s * 0.5f, -0.5f, s, 1.4f, 0.24f, i, 1 - age);
        }
        if (e <= 0) return;
        for (int s = -1; s <= 1; s += 2) crescent(m, len + 1.6f, 0.0f, s * 1.4f, 0.5f, 0.87f, s * 0.0f, 0.87f, -0.5f, s * 0.35f, 2.6f * ease(e * 3), -1.2f, 1.0f, 0.75f, e * 2 + s, 1 - e);       // the horns throw upward
        shock(m, len, -0.9f, 0, 0, 1, 0, 3.4f, e);
        splinters(m, len + 2.4f, 0.2f, 0, 3.6f, e, 18, 4, 0.3f, -1.4f);
    }

    // ================================================================== Infinite Slash
    /** Infinite Slash: overhead and down. One standing blade, taller than a house, runs the line and leaves the air cut open from the ground up. */
    private static void infinite(MagicMesh m, float t, float dur, float len) {
        float drop = ease(t / 3), left = 1 - span(t, dur - 8, dur - 0.4f, dur + 9, dur + 10);
        sword(m, SLASHER, 1.5f, mix(1.5f, -0.3f, drop), mix(1.1f, 0.75f, drop), 0.05f, mix(PI / 2, PI / 2 + 0.05f, drop), mix(-2.1f, 0.25f, drop), 0, 1 - smooth((t - 6) / 4));
        if (t < 9) crescent(m, 1.8f, -0.5f, 0.3f, 0.6f, 0.48f, 0.64f, 0, 0.8f, -0.6f, 2.6f, -1.0f, 1.3f, 0.8f, -t * 0.2f, 1 - smooth((t - 3) / 6));
        float x = mix(2.5f, len, ease((t - 0.5f) / 8)), fly = 1 - smooth((t - 11) / 5);
        for (int k = 1; k >= 0; k--) {                                             // the standing blade: its belly leans to one side, so the whole bow of it shows from behind
            float back = x - k * 3.0f, r = 5.0f - 1.6f * k;
            if (back > 2 && t > 0.3f) crescent(m, back - 0.5f * r, 1.9f + 0.1f * r, -0.62f * r, 0.6f, 0, 0.8f, 0.06f, 0.93f, -0.36f, r, -1.45f, 1.45f, 1.5f - 0.5f * k, -t * 0.15f + k * 0.4f, fly * (k == 0 ? 1 : 0.6f));
        }
        float reach = x - 2;
        if (reach > 0.5f) {                                                        // the line it cut: a ragged upright wall leaning open, highest at the far end, drawing shut
            float shut = 1 - smooth((t - dur + 10) / 9), up = ease((t - 2) / 5);
            for (int w = -1; w <= 1; w += 2) for (int o = 0; o < 2; o++) {
                int n = m.some(16, 8);
                for (int i = 0; i <= n; i++) {
                    float g = i / (float) n, at = 2 + reach * g, h = (1.7f + 3.0f * (float) Math.pow(g, 0.7)) * (0.72f + 0.28f * rnd(i, 7 + w) + 0.14f * sin(i * 2.3f + t * 0.8f)) * up * shut * (o == 0 ? 1.14f : 1);
                    int c = alpha(o == 0 ? RIM : BLACK, worn(left));
                    m.node(at, -1.45f, 0.12f * w, 0.5f, i * 0.33f - t * 0.1f, c); m.node(at + 0.5f, -1.45f + h, w * h * 0.5f, 1, i * 0.33f - t * 0.1f, c);
                }
                m.net(RAG, false, 2);
            }
            for (int i = 0; i <= 12; i++) m.point(2 + reach * i / 12, -0.2f, 0, 0.11f * sin(PI * clamp(0.05f + i / 13f)), alpha(CRIMSON, left));
            m.ribbon(RIBBON, false, 4, -t * 0.2f);
            crack(m, 2, -1.42f, 0, 1, 0.001f, reach, 0.75f, 3, left);
            for (int i = 0; i < 3; i++) crackle(m, 2 + reach * (0.3f + 0.3f * i), -1.3f, 0, 2 + reach * (0.3f + 0.3f * i) + 0.8f, 2.4f, 1.4f, 0.08f, (int) t + i, left * fly);
        }
        splinters(m, x, 0.4f, 0, 3, clamp((t - 7) / 9), 14, 2, 0.26f, -1.4f);
    }

    // ================================================================== Infinite Slash Equinox
    /** Equinox: one level cut as wide as the sky. Nothing stands up from it: a flat horizon of black runs out of sight and spreads to both sides. */
    private static void equinox(MagicMesh m, float t, float dur, float len) {
        float left = 1 - span(t, dur - 7, dur - 0.4f, dur + 9, dur + 10), x = mix(3, len, smooth((t - 1.5f) / 12)), wind = 1 - smooth((t - 2) / 3);
        sword(m, SLASHER, 1.7f, -0.35f, mix(1.4f, -1.3f, ease((t - 1) / 3)), 0.052f, mix(2.7f, 0.3f, ease((t - 1) / 3)), 0, PI / 2, 1 - smooth((t - 5) / 4));
        if (wind > 0) {                                                            // the gathering: a level line drawn out to both sides of the edge
            float k = wind * clamp(t / 1.5f);
            for (int s = -1; s <= 1; s += 2) for (int i = 0; i < 3; i++) tongue3(m, 2.4f, 0.25f, s * (4.6f - i), 0.2f * i, 0, -s * (2.6f - 0.5f * i) * k, 0.3f * k, t, i + s + 2, 1);
        }
        float grow = clamp(0.35f + (t - 1) / 3.5f), R = 9.0f * grow;
        if (t > 1) {
            crescent(m, x - R * 0.62f, 0.25f, 0, 1, 0, 0, 0, 0.02f, 1, R, -1.5f, 1.5f, 2.2f * grow, -t * 0.16f, left);
            for (int o = 0; o < 2; o++) {                                          // the lip of the wave has a little height, or from behind it would be a hair
                int n = m.some(18, 9);
                for (int i = 0; i <= n; i++) {
                    float a = mix(-1.48f, 1.48f, i / (float) n), h = (o == 0 ? 1.15f : 0.85f) * grow * (float) Math.pow(Math.max(0.01f, cos(a)), 0.5), px = x - R * 0.62f + cos(a) * R, pz = sin(a) * R * 1.05f;
                    int c = alpha(o == 0 ? RIM : BLACK, worn(left));
                    m.node(px, 0.25f - h, pz, 0, i * 0.3f - t * 0.1f, c); m.node(px, 0.25f + h, pz, 1, i * 0.3f - t * 0.1f, c);
                }
                m.net(RAG, false, 2);
            }
            for (int i = 0; i <= 16; i++) { float a = mix(-1.48f, 1.48f, i / 16f); m.point(x - R * 0.62f + cos(a) * R + 0.1f, 0.25f, sin(a) * R * 1.05f, 0.12f * sin(PI * clamp(0.04f + i / 17f)), alpha(PALE, left)); }      // the day side: one pale line along the middle
            m.ribbon(RIBBON, false, 3, -t * 0.2f);
        }
        float reach = x - 3;
        if (reach > 1) {
            for (int k = 0; k < 3; k++) {                                          // the horizons it leaves behind: level torn bands right across, one after another
                float at = 3 + reach * (0.22f + 0.28f * k), w = R * (0.5f + 0.17f * k), up = ease((x - at) / 8), y = 0.25f;
                if (at > x - 1) continue;
                for (int i = 0; i <= 16; i++) { float f = i / 8f - 1; X[i] = at - 1.6f * f * f; Y[i] = y + 0.08f * sin(t * 0.6f + i + k); Z[i] = f * w * up; W[i] = 0.55f * (1 - f * f) + 0.02f; }
                band(m, 17, w * 0.5f, -t * 0.12f + k * 0.4f, left);
                for (int i = 0; i <= 16; i++) m.point(X[i], Y[i], Z[i], 0.05f * (1 - (i / 8f - 1) * (i / 8f - 1)), alpha(CRIMSON, left));
                m.ribbon(RIBBON, false, 5, -t * 0.2f);
            }
            for (int i = 0, n = m.some(12, 6); i < n; i++) {                       // and tatters torn level off both ends
                float s = i % 2 == 0 ? 1 : -1, at = 4 + reach * rnd(i, 3), life = frac(t * 0.06f + rnd(i, 1));
                tongue3(m, at, 0.25f, s * (2.6f + 6 * life), -0.8f, 0, s * (1.2f + 1.8f * rnd(i, 4)), 0.3f * (1 - life), t, i, left * (1 - life));
            }
        }
    }

    // ================================================================== Dispelling Thrust
    /** Dispelling Thrust: a straight stab of the Demon-Slayer through the spell that guards a foe; it bursts apart and is stripped off him in rags. */
    private static void dispel(MagicMesh m, float t, float dur, float len) {
        float push = ease((t + 0.7f) / 3.5f), left = 1 - span(t, dur - 4, dur - 0.3f, dur + 9, dur + 10), hand = mix(0.3f, len - 2.2f, push);
        sword(m, SLAYER, hand, -0.35f, 0.75f, 0.06f, (float) Math.atan2(len - hand, -0.75f), -(float) Math.atan2(0.45f, len - hand), 0, left);
        float tx = len, ty = 0.1f, e = clamp((t - 2.5f) / (dur - 2.5f));
        for (int i = 0, n = m.some(5, 3); i < n; i++) {                            // the drive of the stab
            float a = i * TAU / n + 0.6f, q = 0.55f;
            tongue3(m, tx - 0.4f, ty + sin(a) * q * 0.3f, cos(a) * q * 0.3f, -Math.min(3, len - 0.7f) * push, sin(a) * 0.9f, cos(a) * 0.9f, 0.3f, t * 1.6f, i, left * (1 - e));
        }
        spellRing(m, tx, ty, 0, 1, 0, 0, 1.6f * clamp(0.6f + t / 3), 0.2f + t * 0.03f, e, t < 2.5f ? 1 : 1 - smooth((e - 0.5f) / 0.5f));
        if (t < 2.5f) return;
        for (int i = 0, n = m.some(6, 4); i < n; i++) {                            // the magic comes off in rags and is pulled into the black
            float a = i * TAU / n + 0.3f, q = 2.1f * ease(e * 1.7f) * (1 - 0.55f * smooth((e - 0.5f) / 0.5f));
            for (int k = 0; k <= 6; k++) {
                float f = k / 6f, qq = q * f, tw = a + f * f * 1.6f * e;
                m.point(tx + 0.2f - 1.4f * e * f, ty + sin(tw) * qq, cos(tw) * qq, 0.2f * (1 - f) + 0.02f, alpha(k < 3 ? PALE : SPELL, (1 - e) * (0.95f - 0.4f * f)));
            }
            m.ribbon(FLAME, false, 0.7f, -t * 0.12f + i);
        }
        for (int i = 0; i < 6; i++) {                                              // black spines burst from the point
            float a = i * TAU / 6 + 0.9f, l = 1.6f * ease(e * 2.4f) * (i % 2 == 0 ? 1 : 0.6f);
            tongue3(m, tx + 0.1f, ty, 0, 0.6f * l, sin(a) * l, cos(a) * l, 0.27f, t, i + 20, left);
        }
        splinters(m, tx, ty, 0, 2, e, 12, 3, 0.2f, -1.4f);
        for (int i = 0; i < 3; i++) crackle(m, tx, ty, 0, tx + 0.4f, ty + (rnd(i, (int) t) - 0.4f) * 3, (rnd(i, (int) t + 3) - 0.5f) * 3, 0.07f, (int) t + i, left * (1 - e));
    }

    // ================================================================== Black Sweep
    /** Black Sweep: one level swing from right to left that empties the half circle before him; the wind of it shoves dust and stones away. */
    private static void sweep(MagicMesh m, float t, float dur, float len) {
        float f = ease((t + 0.8f) / 6.5f), a0 = 1.75f, at = mix(a0, -1.65f, f), left = 1 - span(t, dur - 7, dur - 0.4f, dur + 9, dur + 10);
        float dx = cos(at), dz = sin(at), y = -0.75f;
        sword(m, SLAYER, dx * 1.5f, y, dz * 1.5f, 0.09f, (float) Math.atan2(dx, dz), 0, 0.45f, 1 - smooth((t - 8) / 4));
        for (int o = 0; o < 2; o++) {                                              // the flat fan the edge passed through
            int n = m.some(20, 10);
            for (int i = 0; i <= n; i++) {
                float g = i / (float) n, a = mix(a0, at, g), tail = (float) Math.pow(g, 0.6), in = len * (1 - 0.46f * tail), out = len * (o == 0 ? 1.1f : 1.03f);
                int c = alpha(o == 0 ? RIM : BLACK, worn(left * smooth(g * 2.5f)));
                m.node(cos(a) * in, y - 0.15f, sin(a) * in, 0, i * 0.23f - t * 0.07f, c); m.node(cos(a) * out, y + 0.45f, sin(a) * out, 1, i * 0.23f - t * 0.07f, c);
            }
            m.net(RAG, false, 2);
            for (int i = 0; i <= n; i++) {                                         // and the low wall at its rim
                float g = i / (float) n, a = mix(a0, at, g), h = 0.75f * (float) Math.pow(g, 0.5) * (o == 0 ? 1.25f : 1);
                int c = alpha(o == 0 ? RIM : BLACK, worn(left * smooth(g * 2.5f)));
                m.node(cos(a) * len, y + 0.2f - h, sin(a) * len, 0, i * 0.27f, c); m.node(cos(a) * len, y + 0.2f + h, sin(a) * len, 1, i * 0.27f, c);
            }
            m.net(RAG, false, 2);
        }
        for (int i = 0, n = m.some(11, 6); i < n; i++) {                           // the shove outward
            float g = (i + 0.5f) / n, a = mix(a0, -1.65f, g), age = (t - 1 - g * 4) / 9;
            if (age <= 0 || age >= 1) continue;
            float q = len * (0.8f + 0.45f * ease(age)), c = cos(a), s = sin(a);
            FlowSoft.puff(m, c * q, -0.95f + 0.8f * age, s * q, 0.55f + 0.75f * age, DUST, DUSTLIGHT, 0.85f * (1 - age), i, t);
            tongue3(m, c * q * 0.92f, -0.4f, s * q * 0.92f, c * 1.5f, 0.6f, s * 1.5f, 0.34f, t, i, 1 - age);
            stone(m, c * (q + 0.3f), -1.2f + 2.2f * sin(PI * age) * (0.5f + rnd(i, 3)), s * (q + 0.3f), 0.13f, t * 0.5f + i, i, 0xFF2A211A, DUSTLIGHT);
        }
        for (int i = 0; i < 6; i++) { float a = mix(1.4f, -1.4f, i / 5f); crack(m, cos(a) * 2, -1.42f, sin(a) * 2, cos(a), sin(a), (len - 1.5f) * ease((t - 1 - i * 0.5f) / 4), 0.22f, i, left); }
    }

    // ================================================================== Black Guard
    /** Black Guard: the Demon-Slayer slapped across his body, Anti-Magic pouring up off it; what flies at him is split on the edge. */
    private static void guard(MagicMesh m, float t, float dur) {
        float up = ease((t + 0.7f) / 3), left = 1 - span(t, dur - 4, dur - 0.3f, dur + 9, dur + 10), tip = -0.55f * up + 0.5f * (1 - up);
        float x = 2.3f, y = mix(-2.1f, -1.55f, up), z = -1.35f, size = 0.07f, dy = -sin(tip), dz = cos(tip);
        sword(m, SLAYER, x, y, z, size, 0, tip, 0, left);
        for (int i = 0, n = m.some(10, 6); i < n; i++) {                           // the black standing off both edges
            float at = size * (4 + 34 * (i / 2) / (n / 2f - 0.5f)), s = i % 2 == 0 ? 1 : -1, bx = x + 0.15f, by = y + dy * at + s * dz * size * 5.5f, bz = z + dz * at - s * dy * size * 5.5f;
            tongue3(m, bx, by, bz, 0.25f, s > 0 ? 0.55f + 0.3f * rnd(i, 2) : -0.55f, -0.5f * s * dy, 0.26f, t, i, left * up);
        }
        for (int s = -1; s <= 1; s += 2) crescent(m, x + 0.3f, -0.55f, 0, 0, 0, s, 0, 1, 0, 2.1f * up, -1.15f, 1.0f, 0.5f * up, -t * 0.2f, left * 0.9f);        // two brackets of it shut round the sides
        for (int k = 0; k < 3; k++) {
            float hit = 4 + k * 3, side = k == 0 ? 0.25f : k == 1 ? 1.0f : -0.9f, high = k == 0 ? 0.35f : k == 1 ? 0.7f : -0.35f, d = Math.max(0, hit - t) * 1.1f, cut = clamp((t - hit) / 6);
            float px = x + 0.5f + d, py = high + d * 0.12f, pz = side + d * side * 0.35f;
            if (d < 7) foeBolt(m, px, py, pz, -1, -0.12f, -side * 0.35f, 0.3f, cut, 0, 0.8f, 0.6f);
            float e = (t - hit) / 6;
            if (e > 0 && e < 1) {
                shock(m, x + 0.35f, high, side, 1, 0, 0, 1.3f, e);
                crackle(m, x + 0.3f, high - 0.9f, side - 0.7f, x + 0.3f, high + 0.9f, side + 0.7f, 0.09f, k, 1 - e);
                splinters(m, x + 0.3f, high, side, 1.4f, e, 7, k + 2, 0.15f, -1.4f);
            }
        }
    }

    // ================================================================== Causality Break
    /** Causality Break: the Demon-Destroyer puts out black tendrils that find the links tying spells to their work and snap them. */
    private static void causality(MagicMesh m, float t, float dur, float len) {
        float out = ease((t + 0.5f) / 5.5f), back = smooth((t - dur + 6) / 6), left = 1 - span(t, dur - 3, dur - 0.2f, dur + 9, dur + 10);
        float hx = 1.5f, hy = -0.6f, hz = 0.95f, size = 0.042f, tx = hx + size * 39, ty = hy + 0.5f;
        sword(m, DESTROYER, hx, hy, hz, size, PI / 2 + 0.1f, -0.22f, 0, left);
        for (int k = 0; k < 6; k++) {
            float side = (k - 2.5f) / 2.5f, ex = len * (0.95f - 0.22f * side * side), ez = side * len * 0.55f, ey = 0.3f + (k % 2 == 0 ? 1.3f : -0.35f);
            float reach = out * (1 - back);
            if (reach > 0.04f) {
                for (int i = 0; i <= 12; i++) {
                    float f = reach * i / 12f, w = sin(f * 9 - t * 1.1f + k * 2) * 0.4f * sin(PI * f);
                    X[i] = mix(tx - 0.4f, ex, f) + 0.4f * w; Y[i] = mix(ty, ey, f) + w + 1.1f * sin(PI * f) * (k % 2 == 0 ? 1 : -0.4f); Z[i] = mix(hz - 0.1f, ez, f * f * (3 - 2 * f)) + w;
                    W[i] = 0.26f * (1 - 0.72f * i / 12f) + 0.03f;
                }
                band(m, 13, 2.2f, -t * 0.2f + k * 0.21f, left);
                for (int i = 0; i <= 12; i++) m.point(X[i], Y[i], Z[i], 0.022f * (1 - i / 13f), alpha(CRIMSON, left));
                m.ribbon(RIBBON, false, 2, -t * 0.3f);
            }
            // the link: a short chain hung in the air until the tendril takes it
            float snap = clamp((t - 6 - k * 0.5f) / 6), stay = (1 - smooth((snap - 0.45f) / 0.55f)) * clamp(t / 1.5f);
            if (stay > 0.03f) for (int i = -1; i <= 1; i++) {
                if (i == 0 && snap > 0.05f) continue;                                             // the middle one is what breaks
                float h = i > 0 ? 1 : -1, cy = ey + i * 0.62f + h * 0.75f * ease(snap) * (i == 0 ? 0 : 1) - 0.9f * snap * snap, cz = ez + h * snap * 0.8f * (1 + 0.3f * Math.abs(i)), lean = h * snap * 2.2f * rnd(i + 5, k);
                link(m, ex, cy, cz, 0, cos(lean), sin(lean), (i & 1) != 0, 2.6f, 0xFF2E6CB0, 0xFF8FD0FF, PALE, 0, stay);
                m.sprite(SOFT, true, ex, cy, cz, 0.5f, 0, alpha(SPELL, 0.25f * stay));
            }
            float e = (t - 6 - k * 0.5f) / 5;
            if (e > 0 && e < 1) { for (int s = -1; s <= 1; s += 2) crackle(m, ex, ey - 0.8f, ez - 0.45f * s, ex, ey + 0.8f, ez + 0.45f * s, 0.1f, k + s, 1 - e); splinters(m, ex, ey, ez, 1.3f, e, 6, k, 0.15f, -1.4f); }
        }
        for (int i = 0, n = m.some(8, 4); i < n; i++) {                            // what was laid on him is lifted off and ends
            float a = i * TAU / n + t * 0.12f, up = ease((t - i * 0.4f) / 9), q = 1.7f;
            float px = cos(a) * q, pz = sin(a) * q, py = -1.3f + 2.2f * up, al = (1 - smooth((up - 0.6f) / 0.4f)) * left;
            if (al <= 0.03f) continue;
            for (int j = 0; j <= 4; j++) { float g = j / 4f; m.point(px + 0.12f * sin(t + j * 2 + i), py - 0.6f * g, pz, 0.14f * sin(PI * (0.15f + 0.8f * g)), alpha(blend(0xFF7A9A30, 0xFF23300C, g), al)); }
            m.ribbon(FLAME, false, 0.7f, t * 0.1f + i);
        }
    }

    // ================================================================== Black Slash Barrage
    /** One of the five: a short crescent that rolls over as it flies, a saw of Anti-Magic. Drawn five times at once, so it is lean. */
    private static void barrage(MagicMesh m, float t, float dur, float len) {
        float x = 3.0f + (len - 3.0f) * clamp((t + 0.5f) / dur), left = 1 - span(t, dur - 3, dur - 0.2f, dur + 9, dur + 10), roll = 0.75f + t * 1.15f, r = 2.3f * clamp(0.5f + t / 3);
        float uy = cos(roll), uz = sin(roll), high = 1.3f * sin(PI * clamp((t + 0.5f) / dur * 0.85f));       // it rides up over the caster's head and comes down on its mark
        crescent(m, x - 0.35f * r, high + 0.94f * r * uz, -0.94f * r * uy, 0.35f, -0.94f * uz, 0.94f * uy, 0, uy, uz, r, -1.7f, 1.7f, 1.05f, -t * 0.2f, left);
        float vy = cos(roll - 1.2f), vz = sin(roll - 1.2f), q = r * 0.75f;                       // the ghost of the turn before
        crescent(m, x - 1.4f - 0.35f * q, high * 0.8f + 0.94f * q * vz, -0.94f * q * vy, 0.35f, -0.94f * vz, 0.94f * vy, 0, vy, vz, q, -1.4f, 1.4f, 0.55f, -t * 0.2f + 0.5f, left * 0.7f);
        tongue3(m, x - 0.6f, high, 0, -Math.min(3.6f, x - 2.2f), 0, 0, 0.3f, t * 1.7f, 4, left);
        if (t < 5) { crescent(m, 1.6f, -0.3f, 0, 0.5f, 0, 0.87f, 0, 1, 0, 2.3f, -1.1f, 1.1f, 0.75f, t * 0.2f, 1 - t / 5); shock(m, 2.2f, 0, 0, 1, 0, 0, 2.6f, t / 5); }
        for (int k = -1; k <= 1; k += 2) tongue3(m, x - 0.8f, high + k * r * 0.75f * uy, k * r * 0.75f * uz, -Math.min(3.4f, x - 2.3f), 0.25f * k, 0, 0.24f, t * 1.4f, k + 2, left);
    }

    /** Where one lands: two torn cuts crossed. */
    private static void barrageHit(MagicMesh m, float t, float dur) {
        float left = 1 - span(t, dur * 0.45f, dur - 0.3f, dur + 9, dur + 10), open = ease((t + 0.6f) / 3.5f);
        for (int s = -1; s <= 1; s += 2) {
            float d = s < 0 ? ease((t - 0.8f) / 3.5f) : open;
            for (int i = 0; i <= 8; i++) {
                float f = (i / 8f - 0.5f) * 2 * d;
                X[i] = 0; Y[i] = 0.35f + f * 1.95f; Z[i] = f * 1.75f * s + 0.25f * f * f; W[i] = 0.62f * (1 - (i / 4f - 1) * (i / 4f - 1)) + 0.02f;
            }
            band(m, 9, 1.4f, s * 0.3f - t * 0.04f, left);
            for (int i = 0; i <= 8; i++) m.point(X[i], Y[i], Z[i], 0.07f * (1 - (i / 4f - 1) * (i / 4f - 1)), alpha(CRIMSON, left));
            m.ribbon(RIBBON, false, 1, 0.1f);
        }
        float e = t / dur;
        shock(m, 0, 0.3f, 0, 1, 0, 0, 3.0f, e);
        splinters(m, 0, 0.3f, 0, 3.0f, e, 10, 6, 0.26f, -1);
    }

    // ================================================================== Demon-Dweller Flight
    /** Flight: the Demon-Dweller laid flat under his feet, two ragged black wings of Anti-Magic off its tail driving it on. */
    private static void flight(MagicMesh m, float t, float dur, float len) {
        float f = ease((t + 0.6f) / 8.5f), x = mix(0.4f, len, f), left = 1 - span(t, dur - 3.5f, dur - 0.2f, dur + 9, dur + 10), y = -1.0f + 0.2f * sin(t * 0.9f) + 0.25f * sin(PI * f);
        sword(m, DWELLER, x - 0.9f, y, 0, 0.078f, PI / 2, -0.08f, PI / 2, left);
        float back = Math.min(x + 0.3f, 6.5f);
        for (int s = -1; s <= 1; s += 2) {
            for (int k = 0; k < 3; k++) {                                          // a wing of three torn feathers each side
                for (int i = 0; i <= 8; i++) {
                    float g = i / 8f;
                    X[i] = x - 1.7f - back * (0.7f - 0.13f * k) * g; Y[i] = y + 0.1f + (1.7f - 0.6f * k) * (float) Math.sin(g * 2.2f) + 0.12f * sin(t * 1.6f - g * 6 + k); Z[i] = s * (0.25f + (1.8f + 0.6f * k) * (float) Math.sin(g * 1.9f));
                    W[i] = (0.55f - 0.08f * k) * (float) Math.sin(PI * (0.08f + 0.9f * g));
                }
                band(m, 9, 1.6f, -t * 0.25f + k * 0.3f + s, left);
            }
            tongue3(m, x - 1.2f, y - 0.1f, s * 0.3f, -back, -0.2f, s * 0.5f, 0.4f, t * 1.8f, 3 + s, left);
            crackle(m, x - 0.6f, y, s * 0.4f, x - 3.5f, y + 1.4f, s * 2.4f, 0.07f, (int) t + s, left);
        }
        for (int i = 0, n = m.some(8, 4); i < n; i++) {                            // the ground under the run
            float at = mix(0.8f, len, (i + 0.5f) / n), age = (t - (i + 0.5f) / n * 6) / 6;
            if (age <= 0 || age >= 1) continue;
            for (int s = -1; s <= 1; s += 2) FlowSoft.puff(m, at, -1.2f + 0.5f * age, s * (0.6f + 1.2f * age), 0.4f + 0.5f * age, DUST, DUSTLIGHT, 0.8f * (1 - age), i + s, t);
        }
        if (t < 6) { shock(m, 0.5f, -1.0f, 0, 0, 1, 0, 2.6f, t / 6); splinters(m, 0.5f, -0.9f, 0, 2.2f, t / 6, 10, 8, 0.2f, -1.4f); }
    }

    // ================================================================== Magic-Negating Barrier
    /** Magic-Negating Barrier: the Demon-Destroyer hangs point down overhead and lets black ribs down to the ground round him; what strikes them is nothing. */
    private static void barrier(MagicMesh m, float t, float dur, float r) {
        float grow = ease((t + 0.7f) / 9), left = 1 - span(t, dur - 10, dur - 0.3f, dur + 9, dur + 10), top = 4.6f;
        sword(m, DESTROYER, 0, top + 1.7f + 0.1f * sin(t * 0.15f), 0, 0.06f, t * 0.04f, PI / 2, 0, left);
        for (int i = 0; i < 4; i++) { float a = i * TAU / 4 + t * 0.06f; tongue3(m, cos(a) * 0.3f, top + 0.4f, sin(a) * 0.3f, cos(a) * 0.8f, 1.6f, sin(a) * 0.8f, 0.36f, t, i, left * grow); }
        for (int k = 0; k < 8; k++) {                                              // ribs
            float a = k * TAU / 8 + TAU / 16 + t * 0.006f;
            for (int i = 0; i <= 12; i++) {
                float g = grow * i / 12f * PI / 2, q = r * sin(g) + 0.16f * sin(i * 2.6f + k + t * 0.4f);
                X[i] = cos(a) * q; Z[i] = sin(a) * q; Y[i] = top * cos(g) + 0.05f; W[i] = 0.14f + 0.2f * sin(g);
            }
            band(m, 13, 3.0f, t * 0.09f + k * 0.13f, left);
            for (int i = 0; i <= 12; i++) m.point(X[i], Y[i], Z[i], 0.018f, alpha(CRIMSON, 0.75f * left));
            m.ribbon(RIBBON, false, 3, t * 0.14f);
        }
        float down = clamp((grow - 0.6f) / 0.4f);
        for (int ring = 0; ring < 2; ring++) {                                     // two torn hoops bind them
            float g = ring == 0 ? 0.62f : 1.12f, q = r * sin(g), y = top * cos(g);
            for (int i = 0; i <= 32; i++) { float a = i * TAU / 32 - t * (ring == 0 ? 0.04f : -0.03f); X[i] = cos(a) * q; Z[i] = sin(a) * q; Y[i] = y + 0.14f * sin(i * 2.1f + t * 0.3f); W[i] = 0.17f; }
            band(m, 33, q * 1.7f, t * 0.05f, left * down);
        }
        for (int i = 0, n = m.some(22, 12); i < n; i++) {                          // the foot of the wall
            float a = i * TAU / n + 0.15f, h = (0.9f + 0.8f * rnd(i, 3)) * (0.8f + 0.2f * sin(t * 0.5f + i * 2)) * down;
            tongue3(m, cos(a) * r, 0, sin(a) * r, -cos(a) * h * 0.35f, h, -sin(a) * h * 0.35f, 0.42f, t, i, left);
        }
        for (int i = 0; i < 6; i++) { float a = i * TAU / 6 + 0.4f; crack(m, cos(a) * r, 0.04f, sin(a) * r, -cos(a), -sin(a), 1.8f * down, 0.28f, i, left); }
        for (int k = 0; k < 4; k++) {                                              // magic thrown at it
            float when = t - 9 - k * 13, cyc = frac(Math.max(0, when) / 52) * 52, hit = 8;
            if (when < 0 || t > dur - 8) continue;
            float a = k * 1.9f + 0.55f + (float) Math.floor(when / 52) * 2.6f, y = 0.9f + 0.6f * (k % 3), q = r * (float) Math.sqrt(Math.max(0.05f, 1 - y * y / (top * top))), d = q + Math.max(0, hit - cyc) * 0.7f, cut = clamp((cyc - hit) / 6);
            if (cyc < hit + 6) foeBolt(m, cos(a) * d, y, sin(a) * d, -cos(a), 0, -sin(a), 0.3f, cut, -sin(a), 0.5f, cos(a));
            float e = (cyc - hit) / 7;
            if (e > 0 && e < 1) { shock(m, cos(a) * q, y, sin(a) * q, cos(a), 0, sin(a), 1.6f, e); crackle(m, cos(a) * q, y - 1, sin(a) * q, cos(a + 0.22f) * q, y + 1, sin(a + 0.22f) * q, 0.1f, k, 1 - e); }
        }
    }
}
