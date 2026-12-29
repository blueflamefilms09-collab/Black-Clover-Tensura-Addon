package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;
import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Sealing Magic: one drawing for every spell. Colours follow the sent seal colour (gold, or blue). */
final class SealingSpells extends MagicArt {
    private static final String[] PAGES = {"seal", "grand_seal", "sealing_chains", "trinity_seal", "seal_barrier", "inverse_release", "seal_stamp", "sealing_needles", "seal_ward_mark",
            "seal_rune_lattice", "seal_gate_closing", "protective_seal", "seal_sigil_burst", "seal_sigil_field", "seal_pillars", "forbidden_seal_art"};
    private static final int KIT = NAMES.length - 1;
    private static final PaintFigure BOOK = new PaintFigure("sealing_book", KIT), STAMP = new PaintFigure("sealing_stamp", KIT), GATE = new PaintFigure("sealing_gate", KIT),
            STAKE = new PaintFigure("sealing_stake", KIT), OFUDA = new PaintFigure("sealing_ofuda", KIT);
    private static final int WHITE = 0xFFFFFFFF, BLOOD = 0xFFC82438, INK_DARK = 0xFF14070C;
    /** The colours of this frame: light, deep light, pale light, metal in shade, metal in light, the dark body of a seal. */
    private static int GOLD, AMBER, CREAM, BRONZE, BRASS, DEEP, LOOK;

    @Override String[] pages() { return PAGES; }

    private void colours() {
        LOOK = (tint & 255) > (tint >> 16 & 255) + 40 ? 1 : 0; SealFlow.ink(LOOK);
        GOLD = SealFlow.GOLD; AMBER = SealFlow.AMBER; CREAM = SealFlow.CREAM; BRONZE = SealFlow.BRONZE; BRASS = SealFlow.BRASS; DEEP = blend(BRONZE, 0xFF000000, 0.55f);
    }

    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        colours();
        if (t < 0 || t >= dur) return spell == 2 || spell == 3 || spell == 6 || spell == 7 || spell == 9 || spell == 10 || spell == 14;
        switch (spell) {
            case 2 -> chainCast(m, t, dur, len);
            case 3 -> trinityCast(m, t, dur, len);
            case 6 -> stampCast(m, t, dur, len);
            case 7 -> needleCast(m, t, dur, len);
            case 9 -> lattice(m, t, dur, len);
            case 10 -> gate(m, t, dur, len);
            case 14 -> pillarLine(m, t, dur, len);
            default -> { return false; }
        }
        return true;
    }

    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        colours();
        boolean mine = spell == 0 || spell == 1 || spell == 2 || spell == 3 || spell == 4 || spell == 5 || spell == 8 || spell == 11 || spell == 12 || spell == 13 || spell == 14 || spell == 15;
        if (!mine) return false;
        if (t < 0 || t >= dur) return true;
        // a boss is bound far shorter than the binding takes to close: play it faster, never cut it off
        if (spell <= 3) { float k = Math.max(1, (spell == 1 ? 24 : spell == 3 ? 40 : 34) / dur); t *= k; dur *= k; }
        switch (spell) {
            case 0 -> seal(m, t, dur, r);
            case 1 -> grand(m, t, dur, r);
            case 2 -> chains(m, t, dur, r);
            case 3 -> trinity(m, t, dur, r);
            case 4 -> barrier(m, t, dur, r);
            case 5 -> release(m, t, dur, r);
            case 8 -> wardMark(m, t, dur);
            case 11 -> protect(m, t, dur, r);
            case 12 -> sigilBurst(m, t, dur, r);
            case 13 -> field(m, t, dur, r);
            case 14 -> pillar(m, 0, 0, 0, t - Math.max(0, Math.min(10, (dur - 18) * 0.9f)), dur - Math.max(0, Math.min(10, (dur - 18) * 0.9f)), 0);
            default -> forbidden(m, t, dur, r);
        }
        return true;
    }

    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        colours();
        if (spell != 1 && spell != 5 && spell != 6 && spell != 7) return false;
        if (t < 0 || t >= dur) return true;
        switch (spell) {
            case 1 -> grandWave(m, t, dur);
            case 5 -> freed(m, t, dur, p);
            case 6 -> stampHit(m, t, dur, p);
            default -> needleHit(m, t, dur, p);
        }
        return true;
    }

    // ------------------------------------------------------------------ shared pieces
    /** A round firm plate across n. */
    private static void disc(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float r, int centre, int rim) {
        if (r < 0.02f) return;
        m.ring(0, 0.001f, centre); m.ring(0, r * 0.6f, blend(centre, rim, 0.3f)); m.ring(0, r, rim);
        m.turned(MOON, false, x, y, z, nx, ny, nz, 20, 0, 0, 0.5f, 0.5f, 0, EVEN);
    }

    /** A seal as a solid thing: dark plate, metal rim, the figure of the seal lit on the side you see. */
    private static void plate(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float r, float turn, float left, float heat) {
        if (left < 0.04f || r < 0.05f) return;
        float l = len(nx, ny, nz); nx /= l; ny /= l; nz /= l;
        float side = (m.eye(0) - x) * nx + (m.eye(1) - y) * ny + (m.eye(2) - z) * nz >= 0 ? 1 : -1, o = 0.025f * side;
        disc(m, x, y, z, nx, ny, nz, r * 0.97f, alpha(blend(DEEP, AMBER, heat * 0.7f), left), alpha(blend(DEEP, BRONZE, 0.6f), left));
        hoop(m, x, y, z, nx, ny, nz, r, 0.055f * r, 0.05f * r, turn, 24, BRONZE, blend(BRASS, CREAM, heat), left);
        m.sign(SIGIL_SEAL, true, x + nx * o, y + ny * o, z + nz * o, nx * side, ny * side, nz * side, r * 0.96f, turn, alpha(blend(GOLD, CREAM, 0.4f + 0.6f * heat), left));
        m.sign(SIGIL_SEAL, false, x + nx * o * 1.3f, y + ny * o * 1.3f, z + nz * o * 1.3f, nx * side, ny * side, nz * side, r * 0.96f, turn, alpha(blend(GOLD, CREAM, 0.3f), left * 0.7f));
    }

    /** A thin firm ring of the seal's script lying on the ground. */
    private static void script(MagicMesh m, float y, float r, float half, float scroll, float left, float glow) {
        if (left < 0.04f || r < 0.1f) return;
        TimeFlow.strip(m, 0, RUNES_SEAL, true, 16, GOLD, AMBER, 0, y, 0, 0, 1, 0, r, r, 0, 0, 1, half, 36, scroll, left, glow);
    }

    /** Glow on the ground. */
    private static void pool(MagicMesh m, float x, float y, float z, float r, int argb) { m.sign(SOFT, false, x, y + 0.03f, z, 0, 1, 0, r, 0, argb); }

    /** A talisman slip that hangs, turned by yaw; {@code s} its height in blocks. */
    private static void slip(MagicMesh m, float x, float y, float z, float yaw, float sway, float s, float left) {
        if (left < 0.05f) return; PaintFigure.rest(); OFUDA.draw(m, x, y, z, s / 29f, yaw, sway, -99, 99, 0.1f, alpha(WHITE, left));
    }

    // ------------------------------------------------------------------ Seal: two great seals clap onto the foe, then its grimoire is shut and locked
    private static void seal(MagicMesh m, float t, float dur, float p) {
        float end = smooth((t - dur + 12) / 12), left = 1 - end, hit = 9, h = t - hit;
        float ex = m.eye(0), ez = m.eye(2), l = Math.max(0.01f, len(ex, 0, ez)); ex /= l; ez /= l;
        float go = clamp(t / hit); go = go * go * go;
        float dist = mix(2.6f, 0.46f, go) * p, grow = ease(t / 5), y = 1.05f * p;
        float shrink = smooth((t - 16) / 8), rad = mix(1.6f, 0.92f, shrink) * p * grow * (1 + (h >= 0 ? 0.12f * clamp(1 - h / 5) : 0));
        float heat = h < 0 ? 0.3f * go : clamp(1 - h / 10);
        for (int d = 1; d >= -1; d -= 2) plate(m, ex * dist * d, y, ez * dist * d, ex, 0, ez, rad, d * (t < 16 ? t * 0.16f * (1 - go) : 0.05f * sin(t * 0.1f)), left, heat);
        pool(m, 0, 0, 0, 2.2f * p, alpha(AMBER, 0.45f * smooth(t / 6) * left));
        m.sigil(SIGIL_SEAL, 0, 0.07f, 0, 0, 1, 0, 1.7f * p, t * 0.02f, 0.02f, clamp(t / 9), end, GOLD, alpha(CREAM, 0.9f));
        if (h >= 0 && h < 10) {
            float e = h / 10; ripple(m, 0, 0.1f, 0, 0, 1, 0, 3.0f * p, e, GOLD); ripple(m, 0, y, 0, ex, 0, ez, 2.9f * p, e, CREAM);
            m.light(ex * 0.7f * p, y, ez * 0.7f * p, 2.2f * p * (1 - e), GOLD, 0.9f * (1 - e)); sparks(m, 0, y, 0, 2.4f * p, e, 30, 11, CREAM, AMBER);
        }
        // the grimoire over its head: open, it claps shut, a chain and a lock go on
        float on = smooth((t - 11) / 5);
        if (on > 0.02f) {
            float close = clamp((t - 19) / 4); close *= close;
            float c = t - 23, bang = c < 0 ? 0 : clamp(1 - c / 6), by = (2.5f + 0.07f * sin(t * 0.2f) * (1 - bang)) * p, s = p / 16f * on, yaw = (float) Math.atan2(ex, ez);
            float shift = -6 * (1 - close) * s, ox = cos(yaw) * shift, oz = -sin(yaw) * shift;
            PaintFigure.rest(); PaintFigure.bend(1, 0, -PI * close, 0);
            BOOK.draw(m, ox - ex * 0.04f, by, oz - ez * 0.04f, s * (1 + 0.14f * bang), yaw, 0, -99, 99, 0.1f, alpha(WHITE, left));
            m.halo(0, by + 0.8f * p, 0, 0.6f, 1.7f * p, alpha(AMBER, 0.45f * on * left));
            if (c >= 0) {
                float cy = by + 15 * s, sx = ez, sz = -ex, f = 0.34f * p, grab = ease(c / 4), R = mix(1.5f, 0.48f, grab) * p;
                for (int k = 0; k < 2; k++) {
                    for (int i = 0; i < 12; i++) { float u = i / 11f * 2 - 1; X[i] = sx * u * R + ex * f; Y[i] = cy + u * (k == 0 ? 0.62f : -0.62f) * R * 1.4f; Z[i] = sz * u * R + ez * f; }
                    chain(m, 12, 0.6f * p, 12, BRONZE, BRASS, CREAM, frac(t * 0.03f), 0.6f * clamp(1 - c / 8), left);
                }
                if (left > 0.6f) SealFlow.lock(m, ex * (f + 0.2f), cy - 0.04f, ez * (f + 0.2f), 0.34f * p, 0.12f * sin(t * 0.6f) * bang, 1 - ease(c / 2), grab, 0.3f + 0.7f * bang);
                if (c < 9) { float e = c / 9; ripple(m, 0, cy, 0, ex, 0, ez, 1.7f * p, e, CREAM); sparks(m, ex * f, cy, ez * f, 1.3f * p, e, 16, 29, CREAM, AMBER); }
            }
        }
        if (end > 0) sparks(m, 0, y, 0, 1.5f * p, end, 24, 77, CREAM, AMBER);
    }

    // ------------------------------------------------------------------ Grand Seal: a ring of script rushes over the ground, a box shuts on every foe
    private static void grandWave(MagicMesh m, float t, float dur) {      // round the caster: his middle at 0, the ground one block under
        float u = t / dur, y = -0.98f, left = 1 - smooth((u - 0.65f) / 0.35f), r = mix(0.8f, 6, ease(u * 1.25f));
        script(m, y + 0.22f, r, 0.22f, t * 0.05f, left, 0.5f);
        hoop(m, 0, y + 0.06f, 0, 0, 1, 0, r + 0.32f, 0.06f, 0.05f, 0, 48, BRONZE, BRASS, left);
        m.sigil(SIGIL_SEAL, 0, y + 0.05f, 0, 0, 1, 0, Math.min(3.2f, r), t * 0.08f, 0.02f, clamp(u * 3), smooth((u - 0.7f) / 0.3f), GOLD, alpha(CREAM, 0.95f));
        for (int i = 0, n = m.some(8, 4); i < n; i++) {
            float a = i * TAU / n + 0.4f, x = cos(a) * r, z = sin(a) * r, h = 2.6f * sin(PI * clamp(u * 1.15f));
            if (h > 0.1f && r > 2) { m.streak(RIBBON, true, x, y, z, 0, h, 0, 0.16f, alpha(GOLD, left), alpha(AMBER, 0)); plate(m, x, y + h * 0.75f, z, cos(a), 0, sin(a), 0.42f, t * 0.1f, left, 0.3f); }
        }
    }
    private static void grand(MagicMesh m, float t, float dur, float p) {
        float end = smooth((t - dur + 10) / 10), left = 1 - end, h = t - 11;
        SealBoxes.one(m, t, dur, p, LOOK);
        // four chains from pins in the ground to the top of the box
        float shut = ease((t - 6) / 6);
        for (int k = 0; k < 4 && shut > 0.02f; k++) {
            float a = TAU * (k + 0.5f) / 4 + 0.35f, px = cos(a) * 2.5f * p, pz = sin(a) * 2.5f * p, tx = cos(a) * 1.0f * p, tz = sin(a) * 1.0f * p, sag = 0.5f * p * (1 - clamp((t - 10) / 3));
            for (int i = 0; i < 14; i++) { float f = i / 13f * shut; X[i] = mix(px, tx, f); Y[i] = Math.max(0.08f, mix(0.1f, 2.05f * p, f) - sag * sin(PI * f)); Z[i] = mix(pz, tz, f); }
            chain(m, 14, 1.2f * p, 9, BRONZE, BRASS, CREAM, frac(t * 0.025f + k * 0.25f), 0.6f * clamp(1 - (h < 0 ? 9 : h) / 8), left);
            point3(m, px, 0.75f * p, pz, cos(a) * 0.2f * p, -0.85f * p, sin(a) * 0.2f * p, 0.16f * p, 0.14f * p, 0.25f, 1, 4, a, BRONZE, BRASS, left);
        }
        // the great seal comes down on the lid
        float fall = clamp((t - 5) / 6); fall *= fall;
        if (t > 5) plate(m, 0, mix(4.6f, 2.18f, fall) * p, 0, 0, 1, 0, 0.85f * p, t * 0.03f, left, h < 0 ? 0 : clamp(1 - h / 9));
        if (h >= 0 && h < 10) { float e = h / 10; m.streak(RIBBON, true, 0, 2.2f * p, 0, 0, 3.2f * p * (1 - e), 0, 0.5f * p * (1 - e), alpha(GOLD, 0.9f * (1 - e)), alpha(AMBER, 0)); }
        // and a lock on the face you see
        float ex = m.eye(0), ez = m.eye(2), l = Math.max(0.01f, len(ex, 0, ez)); ex /= l; ez /= l;
        if (t > 13 && end < 0.4f) { float in = ease((t - 13) / 4); SealFlow.lock(m, ex * mix(2.6f, 1.55f, in) * p, 0.95f * p, ez * mix(2.6f, 1.55f, in) * p, 0.34f * p, 0.15f * sin(t * 0.5f) * clamp(1 - (t - 17) / 10), t < 18 ? 1 : 1 - ease((t - 18) / 1.5f), smooth((t - 13) / 3), 0.4f); }
    }

    // ------------------------------------------------------------------ Sealing Chains: chains fly from both sides of the caster; pins, seals and slips on the bound one
    private static void chainCast(MagicMesh m, float t, float dur, float len) {
        float u = t / dur, go = ease(u * 1.5f), left = 1 - smooth((u - 0.7f) / 0.3f); len = Math.min(len, 9);
        if (u < 0.6f) ripple(m, 1.8f, -0.2f, 0, 1, 0, 0, 2.6f, u / 0.6f, GOLD);
        for (int s = -1; s <= 1; s += 2) {
            for (int i = 0; i < 24; i++) {
                float f = i / 23f * go, bow = sin(PI * f);
                X[i] = mix(0.9f, len, f); Y[i] = -0.45f + 0.45f * f + bow * 1.9f + 0.16f * sin(f * 14 + t * 1.6f + s) * (1 - f); Z[i] = s * (1.3f * (1 - f) + 2.6f * bow);
            }
            float hx = X[23], hy = Y[23], hz = Z[23], dx = hx - X[22], dy = hy - Y[22], dz = hz - Z[22], k = 1 / Math.max(1e-4f, len(dx, dy, dz));
            for (int i = 0; i < 24; i += 2) m.point(X[i], Y[i], Z[i], 0.3f, alpha(AMBER, 0.5f * left * i / 23f)); m.ribbon(SOFT, true, 0, 0.5f);
            chain(m, 24, 2.0f, 24, BRONZE, BRASS, CREAM, frac(t * 0.08f), 0.3f, left);
            point3(m, hx, hy, hz, dx * k * 1.3f, dy * k * 1.3f, dz * k * 1.3f, 0.45f, 0.18f, 0.3f, 0.55f, 4, t * 0.3f, BRONZE, CREAM, left);
            plate(m, 1.6f, -0.3f, s * 2.0f, 1, 0, -s * 0.3f, 1.0f * ease(u * 4), t * 0.2f * s, left, 0.3f);
        }
    }
    private static void chains(MagicMesh m, float t, float dur, float p) {
        float end = smooth((t - dur + 11) / 11), left = 1 - end;
        float snap = 18, held = t - snap, kick = held < 0 ? 0 : clamp(1 - held / 9), tight = held < 0 ? 0 : ease(held / 2.5f), mid = 0.95f * p;
        pool(m, 0, 0, 0, 2.2f * p, alpha(AMBER, 0.45f * smooth(t / 6) * left));
        m.sigil(SIGIL_SEAL, 0, 0.06f, 0, 0, 1, 0, 1.9f * p, t * 0.02f, 0.02f, clamp(t / 10), end, GOLD, alpha(CREAM, 0.95f));
        for (int i = 0; i < 4; i++) {                              // out of the circle, once and a half round the body
            float side = i % 2 == 0 ? 1 : -1, a0 = 0.7f + TAU * i / 4, sx = cos(a0) * 1.62f * p, sz = sin(a0) * 1.62f * p, go = smooth((t - 5 - 0.9f * i) / 8);
            if (go <= 0.02f) continue;
            int n = 36; float R = p * mix(0.78f, 0.58f, tight) * (1 + 0.04f * sin(t * 0.3f + i) * (1 - tight)), base = p * (0.58f + 0.21f * i), slant = p * 0.06f * side, sag = 0.14f * p * (1 - tight);
            for (int q = 0; q < n; q++) {
                float f = q / (n - 1f) * go, x, y, z;
                if (f < 0.3f) { float g = f / 0.3f, w = smooth(g), tx = cos(a0 + side * 1.35f) * R, tz = sin(a0 + side * 1.35f) * R; x = mix(sx, tx, g); z = mix(sz, tz, g); y = mix(0.05f, base, w) - sag * 4 * g * (1 - g); }
                else { float g = (f - 0.3f) / 0.7f, a = a0 + side * (1.35f + TAU * 1.02f * g); x = cos(a) * R; z = sin(a) * R; y = base + slant * sin(a + i) + 0.04f * p * (g - 0.3f); }
                X[q] = x; Y[q] = y; Z[q] = z;
            }
            float run = frac(t * 0.045f + i * 0.25f);
            for (int q = 0; q < n; q++) m.point(X[q], Y[q], Z[q], 0.15f * p, alpha(AMBER, left * (0.10f + 0.40f * clamp(1 - Math.abs(q / (n - 1f) - run * 1.2f) * 9) + 0.45f * kick))); m.ribbon(SOFT, true, 0, 0.5f);
            chain(m, n, 0.66f * p, 22, BRONZE, BRASS, CREAM, run, 0.5f * kick, left);
            if (go < 1) m.light(X[n - 1], Y[n - 1], Z[n - 1], 0.45f * p, GOLD, 0.9f);
        }
        float y0 = mid + 0.10f * p + 0.03f * p * sin(t * 0.08f), band = p * mix(1.18f, 0.98f, tight) * (1 + 0.15f * end);
        TimeFlow.strip(m, 0, RUNES_SEAL, true, 16, GOLD, AMBER, 0, y0, 0, 0.10f * sin(t * 0.04f), 1, 0.10f * cos(t * 0.04f), band, band, 0, -t * 0.045f, Math.max(0.03f, smooth((t - 2) / 9)), 0.15f * p, 36, 0, 0.45f * left, 0.35f * kick);
        float ex = m.eye(0), ez = m.eye(2), l = Math.max(0.01f, len(ex, 0, ez)), out = mix(1.05f, 0.74f, tight) * p, in0 = ease((t - 9) / 6);
        if (t > 9 && end < 0.35f) { float x = ex / l * out, z = ez / l * out, ly = mid - 0.22f * p + 1.2f * p * (1 - in0); SealFlow.lock(m, x, ly, z, 0.27f * p * (1 + 0.15f * kick), 0.16f * sin(t * 0.55f) * (kick + 0.12f), held < 0 ? 1 : 1 - ease(held / 1.5f), smooth((t - 9) / 3), 0.35f + 0.65f * kick + 0.15f * sin(t * 0.25f)); m.halo(x, ly, z, 0.3f, 0.6f * p, alpha(AMBER, 0.3f * in0 + 0.4f * kick)); }
        // the verdict: the seal stands up over its head and stays while it is bound
        if (held >= 0 && left > 0.04f) plate(m, 0, (2.55f + 0.2f * (1 - ease(held / 5))) * p, 0, ex / l, 0, ez / l, 0.68f * p * ease(held / 4), t * 0.04f, left, clamp(1 - held / 10));
        if (held >= 0 && held < 11) { float e = held / 11; ripple(m, 0, 0.08f, 0, 0, 1, 0, 2.6f * p, e, GOLD); sparks(m, ex / l * out, mid, ez / l * out, 1.5f * p, e, 18, 51, CREAM, AMBER); }
        if (end > 0) { sparks(m, 0, mid, 0, p * 1.4f, end, 30, 77, CREAM, AMBER); m.light(0, mid, 0, 1.8f * p * (1 - end), GOLD, 0.8f * (1 - end)); }
        for (int i = 0; i < 4; i++) {
            float a = 0.7f + TAU * i / 4, d = 1.66f * p, in = clamp((t - 1 - i) / 5); if (in <= 0) continue;
            float drop = (1 - in * in) * 2.2f * p, x = cos(a) * d, z = sin(a) * d;
            point3(m, x + cos(a) * 0.32f * p, 1.0f * p + drop, z + sin(a) * 0.32f * p, -cos(a) * 0.36f * p, -1.1f * p, -sin(a) * 0.36f * p, 0.17f * p, 0.14f * p, 0.3f, 1, 4, a + 0.8f, BRONZE, BRASS, left);
        }
        // four slips are stuck to the ring of script and flutter
        for (int i = 0; i < 4; i++) {
            float a = 0.7f + TAU * (i + 0.5f) / 4, in = ease((t - 18 - i) / 6); if (in <= 0.02f) continue;
            float d = mix(2.4f, 1.18f, in) * p;
            tag(m, cos(a) * d, 0.82f * p, sin(a) * d, a, 0.16f * sin(t * 0.5f + i * 2) * (1.4f - in), 0.95f * p, left * in);
        }
        // the moment it pulls tight: light stands up out of the circle, over its head
        float h = t - 18;
        if (h >= 0 && h < 14) {
            float e = h / 14;
            for (int i = 0; i < 4; i++) { float a = 0.7f + TAU * i / 4, x = cos(a) * 1.5f * p, z = sin(a) * 1.5f * p; m.streak(RIBBON, true, x, 0.1f, z, -x * 0.7f * e, 4.2f * p * ease(e * 2), -z * 0.7f * e, 0.4f * p * (1 - e), alpha(GOLD, 1 - e), alpha(CREAM, 0)); }
            ripple(m, 0, 2.5f * p, 0, 0, 1, 0, 2.2f * p, e, CREAM); m.light(0, 2.3f * p, 0, 1.4f * p * (1 - e), GOLD, 0.8f * (1 - e));
        }
    }
    /** A cheap paper slip with its red mark: two faces and three strokes, hanging at the angle {@code a} round the middle. */
    private static void tag(MagicMesh m, float x, float y, float z, float a, float sway, float s, float left) {
        if (left < 0.05f) return;
        float ux = -sin(a) * s * 0.21f, uz = cos(a) * s * 0.21f, ox = cos(a), oz = sin(a), side = (m.eye(0) - x) * ox + (m.eye(2) - z) * oz >= 0 ? 1 : -1;
        for (int k = 0; k < 4; k++) {
            float top = k == 0 ? 0.5f : k == 1 ? 0.3f : k == 2 ? 0.0f : -0.2f, bot = k == 0 ? -0.5f : k == 1 ? 0.06f : k == 2 ? -0.08f : -0.28f, w = k == 0 ? 1 : k == 1 ? 0.62f : k == 2 ? 0.7f : 0.45f, off = k == 0 ? 0 : 0.012f * side;
            int c = alpha(k == 0 ? 0xFFF4EAD0 : k == 1 ? BLOOD : 0xFF3A1430, left);
            for (int i = 0; i < 2; i++) { float v = i == 0 ? top : bot, q = sway * (0.5f - v) * s; for (int j = -1; j <= 1; j += 2) m.node(x + ux * w * j + ox * (q + off), y + v * s, z + uz * w * j + oz * (q + off), 0.4f, 0.4f, i == 1 && k == 0 ? blend(c, 0xFFB09A70, 0.45f) : c); }
            m.net(MOON, false, 2);
        }
    }

    // ------------------------------------------------------------------ Trinity Seal: three seals fly in, boxes crush, the mana stands out as crystal
    private static void trinityCast(MagicMesh m, float t, float dur, float len) {
        float u = t / dur, go = ease(u * 0.95f), left = 1 - smooth((u - 0.8f) / 0.2f), far = Math.min(9, Math.max(2.4f, len - 0.6f)), x = mix(2.4f, far, go), R = mix(2.3f, 1.35f, go * go);
        if (u < 0.5f) { float e = u * 2; ripple(m, 2.4f, 0.1f, 0, 1, 0, 0, 3.0f, e, CREAM); sparks(m, 2.4f, 0.1f, 0, 2.2f, e, 18, 61, CREAM, AMBER); }
        for (int k = 0; k < 3; k++) {
            float a = PI / 2 + TAU * k / 3 + go * 1.6f, y = 0.1f + sin(a) * R, z = cos(a) * R;
            for (int i = 0; i <= 8; i++) { float f = i / 8f, g = go * f, b = PI / 2 + TAU * k / 3 + g * 1.6f, q = mix(2.3f, 1.35f, g * g); m.point(mix(1.2f, x, f), 0.1f + sin(b) * q, cos(b) * q, 0.34f * f, alpha(AMBER, left * f)); } m.ribbon(RIBBON, false, 0, 0.5f);
            plate(m, x, y, z, 1, 0, 0, 1.15f * ease(u * 4 + 0.35f), t * 0.25f, left, 0.35f);
        }
        for (int w = 0; w < 2; w++) {       // the triangle of light between the three: a broad amber band, a bright core
            for (int k = 0; k <= 3; k++) { float a = PI / 2 + TAU * k / 3 + go * 1.6f; m.point(x + 0.08f + 0.04f * w, 0.1f + sin(a) * R, cos(a) * R, w == 0 ? 0.2f : 0.07f, alpha(w == 0 ? AMBER : CREAM, left)); }
            m.ribbon(RIBBON, w == 1, 0, 0.5f);
        }
    }
    private static void trinity(MagicMesh m, float t, float dur, float p) {
        float hit = 24, h = t - hit;
        SealBoxes.trinity(m, t, dur, p, LOOK);
        float in = ease(t / 8), conv = clamp((t - 12) / 12); conv = conv * conv;
        float blast = h < 0 ? 0 : ease(h / 9), left = 1 - smooth((t - dur + 9) / 9);
        for (int k = 0; k < 3; k++) {
            float a = TAU * k / 3 + 0.5f + t * 0.02f, d = (h < 0 ? mix(3.0f, 1.45f, conv) : mix(1.45f, 3.6f, blast)) * p, y = (mix(-0.8f, 1.1f, in) + 0.4f * blast) * p, cx = cos(a) * d, cz = sin(a) * d;
            float see = h < 0 ? in : left;
            plate(m, cx, y, cz, cos(a), h < 0 ? 0 : blast * 1.2f, sin(a), 0.82f * p * in, t * 0.09f, see, h < 0 ? conv : clamp(1 - h / 8));
            if (h < 0 && t > 9) { float on = smooth((t - 9) / 5); for (int i = 0; i <= 6; i++) { float f = i / 6f; m.point(mix(cx, 0, f), mix(y, 1.0f * p, f) + 0.1f * p * sin(i * 2.3f + t * 1.7f + k), mix(cz, 0, f), 0.09f * p * (1 - f * 0.6f), alpha(i % 2 == 0 ? CREAM : GOLD, on)); } m.ribbon(RIBBON, true, 0, 0.5f); }
        }
        if (h < 0) return;
        // a third of its mana stands out of it as crystals, then they break
        float e = clamp(h / 12), crack = clamp((t - dur + 6) / 6);
        for (int i = 0, n = m.some(9, 6); i < n; i++) {
            float a = i * 2.39996f, lean = 0.35f + 0.8f * rnd(i, 4), s = (0.7f + 0.8f * rnd(i, 5)) * p * ease(h / 4) * (1 - crack), r = (0.2f + 0.95f * ease(e)) * p, y = (0.75f + 1.1f * rnd(i, 6) * ease(e) - 0.3f * e * e) * p;
            if (s < 0.05f) continue;
            float dx = cos(a) * sin(lean), dy = cos(lean), dz = sin(a) * sin(lean);
            point3(m, cos(a) * r, y, sin(a) * r, dx * s, dy * s, dz * s, 0.17f * s, 0.01f, 0.42f, 1, 4, a + t * 0.05f, i % 3 == 0 ? 0xFF6A2AA8 : 0xFF1A5AAA, i % 3 == 0 ? 0xFFF0B0FF : 0xFFA8F4FF, 1);
            m.halo(cos(a) * r + dx * s * 0.5f, y + dy * s * 0.5f, sin(a) * r + dz * s * 0.5f, 0.2f, 0.5f * s, alpha(i % 3 == 0 ? 0xFFB050F0 : 0xFF40C0FF, 0.55f * (1 - crack)));
        }
        if (crack > 0) sparks(m, 0, 1.3f * p, 0, 2.0f * p, crack, 30, 61, 0xFFE8FFFF, 0xFF4090FF);
    }

    /** A clear ball that closes upwards out of the ground: clear in the middle, coloured along its outline, a bright lip while it closes. */
    private static void glass(MagicMesh m, float cy, float r, float close, float lock, float left, boolean in) {
        float top = PI * close, foot = (float) Math.acos(clamp(cy / r)); if (top <= foot + 0.02f) return;
        for (int pass = in ? 1 : 0; pass < 2; pass++) {
            int n = pass == 0 ? m.some(10, 6) : 5; for (int i = 0; i <= n; i++) { float g = mix(foot, top, i / (float) n); m.ring(-cos(g) * r, Math.max(0.001f, sin(g) * r), pass == 0 ? alpha(GOLD, (0.80f + 0.2f * lock) * left) : alpha(blend(GOLD, CREAM, 0.5f), (0.15f + 0.12f * lock) * left)); }
            m.turned(SOFT, false, 0, cy, 0, 0, 1, 0, 26, 0, 0, 0.5f, 0.5f, 0, pass == 0 ? RIM : EVEN);
        }
        if (close < 0.98f) { float q = Math.max(0.02f, sin(top) * r), y = -cos(top) * r; m.ring(y - 0.10f, q * 1.004f, alpha(CREAM, 0)); m.ring(y, q, alpha(CREAM, left)); m.ring(y + 0.05f, q * 0.98f, alpha(CREAM, 0)); m.turned(SOFT, true, 0, cy, 0, 0, 1, 0, 30, 0, 0, 0.5f, 0.5f, 0, EVEN); }
        axes(m.eye(0), m.eye(1) - cy, m.eye(2)); float up = F[7] < 0 ? -1 : 1, lit = left * clamp((close - 0.75f) * 5), a = -0.40f, b = 0.44f * up, c = 0.80f;
        for (int k = 0; k < 2; k++) m.sprite(SOFT, true, (F[0] * c + F[3] * a + F[6] * b) * r, cy + (F[1] * c + F[4] * a + F[7] * b) * r, (F[2] * c + F[5] * a + F[8] * b) * r, r * (k == 0 ? 0.34f : 0.14f), 0, alpha(k == 0 ? CREAM : WHITE, lit * (k == 0 ? 0.35f : 0.8f)));
    }

    // ------------------------------------------------------------------ Barrier: the closed ball, and a chain fence on six posts where shots are caught
    private static void barrier(MagicMesh m, float t, float dur, float p) {
        float end = smooth((t - dur + 11) / 11), left = 1 - end;
        float close = ease(t / 11), lock = t < 19.5f ? 0 : clamp(1 - (t - 20) / 3), rr = 0.86f * p * (1 + 0.006f * sin(t * 0.13f)) * (1 + 0.10f * end), cy = 1.0f;
        pool(m, 0, 0, 0, 1.3f * p, alpha(AMBER, 0.4f * smooth(t / 6) * left));
        m.sigil(SIGIL_SEAL, 0, 0.06f, 0, 0, 1, 0, 1.0f * p, t * 0.012f, 0.02f, clamp(t / 10), end, GOLD, alpha(CREAM, 0.9f));
        boolean in = len(m.eye(0), m.eye(1) - cy, m.eye(2)) < rr;
        glass(m, cy, rr, close, lock, left, in);
        for (int k = 0; k < 3; k++) {
            float go = ease((t - 7 - 2.5f * k) / 9), a0 = 0.6f + TAU * k / 3, lean = 0.80f, R = rr * (1.05f + 0.25f * (1 - go) + 0.25f * end) + 0.02f * k; if (go < 0.05f || left < 0.03f) continue;
            axes(sin(lean) * cos(a0), cos(lean), sin(lean) * sin(a0)); int n = 40;
            for (int i = 0; i < n; i++) { float a = a0 + TAU * go * i / (n - 1), c = cos(a) * R, sn = sin(a) * R; X[i] = F[3] * c + F[6] * sn; Y[i] = Math.max(0.09f, cy + F[4] * c + F[7] * sn); Z[i] = F[5] * c + F[8] * sn; }
            if (lock > 0) { for (int i = 0; i < n; i += 2) m.point(X[i], Y[i], Z[i], 0.16f, alpha(AMBER, left * 0.55f * lock)); m.ribbon(SOFT, true, 0, 0.5f); }
            chain(m, n, 0.62f, 26, BRONZE, BRASS, CREAM, frac(t * 0.02f + k * 0.33f), 0.5f * lock, left);
        }
        float fall = 1 - ease((t - 15) / 5), o = 1.17f * rr;                // a lock hangs where two chains cross
        for (int k = 0; k < 3 && t > 15 && end < 0.5f; k++) {
            float a = 0.6f + TAU * (k + 0.5f) / 3, x = -cos(a) * 0.889f * o, z = -sin(a) * 0.889f * o; if (!in && x * m.eye(0) + z * m.eye(2) < 0 || len(m.eye(0) - x, m.eye(1) - cy - o * 0.458f, m.eye(2) - z) < 1.2f) continue;
            SealFlow.lock(m, x, cy + o * 0.458f - 0.34f + 0.8f * fall, z, 0.21f, 0.14f * sin(t * 0.5f + k) * (lock + 0.1f), t < 20 ? 1 : 1 - ease((t - 20) / 1.5f), smooth((t - 15) / 3), 0.35f + 0.65f * lock);
        }
        float w = (t - 20) / 9; if (w > 0 && w < 1) { ripple(m, 0, 0.08f, 0, 0, 1, 0, 4.9f, w, GOLD); sparks(m, 0, cy, 0, rr, w, 18, 51, CREAM, AMBER); }
        float R = 4.7f, up = ease((t - 6) / 10);
        script(m, 0.09f, R + 0.35f, 0.17f, -t * 0.012f, left * up, 0.3f);
        for (int k = 0; k < 6; k++) {
            float a = TAU * k / 6 + 0.3f, rise = ease((t - 5 - k) / 8) * left, x = cos(a) * R, z = sin(a) * R; if (rise < 0.03f) continue;
            float h = 1.15f * rise;
            box(m, x, h / 2, z, 0.11f, 0, 0, 0, h / 2, 0, 0, 0, 0.11f, DEEP, BRONZE, 1);
            box(m, x, 0.09f, z, 0.24f, 0, 0, 0, 0.09f, 0, 0, 0, 0.24f, BRONZE, BRASS, 1);
            point3(m, x, h, z, 0, 0.42f * rise, 0, 0.19f * rise, 0.14f * rise, 0.35f, 1, 4, a, BRONZE, CREAM, 1);
            m.light(x, h + 0.3f, z, 0.45f, GOLD, 0.5f * rise);
            tag(m, x * 1.04f, h - 0.4f, z * 1.04f, a, 0.1f * sin(t * 0.2f + k), 0.75f, rise);
            if (t > 11 + k) {
                float grow = ease((t - 11 - k) / 7), b = a + TAU / 6, x1 = cos(b) * R, z1 = sin(b) * R;
                for (int i = 0; i < 9; i++) { float f = i / 8f * grow; X[i] = mix(x, x1, f); Y[i] = 1.02f - 0.42f * sin(PI * f) + 0.03f * sin(t * 0.11f + k + i); Z[i] = mix(z, z1, f); }
                for (int row = 0; row < 2; row++) { for (int i = 0; i < 9; i++) m.point(X[i], Y[i] - row * 0.38f, Z[i], 0.13f, alpha(blend(BRASS, CREAM, frac(t * 0.012f + k / 6f - i / 30f) > 0.8f ? 0.8f : 0), left)); m.ribbon(CHAIN, false, Math.round(R * grow / 0.4f), 0); }
            }
        }
    }

    // ------------------------------------------------------------------ Inverse Release: the great lock springs open, the chains burst off, the circle unwinds backwards
    private static void release(MagicMesh m, float t, float dur, float r) {
        float u = t / dur, open = 0.3f, o = clamp((u - open) / (1 - open)), left = 1 - smooth((u - 0.8f) / 0.2f);
        float out = ease(o * 1.2f), R = mix(1.0f, r, out);
        script(m, 0.2f, R, 0.2f, t * 0.08f, left * smooth(u * 6), 0.5f);
        script(m, 0.55f, R * 0.66f, 0.13f, -t * 0.1f, left * smooth((u - 0.35f) * 6) * 0.9f, 0.3f);
        if (o > 0 && o < 1) { ripple(m, 0, 0.1f, 0, 0, 1, 0, r, o, CREAM); }
        m.sigil(SIGIL_SEAL, 0, 0.06f, 0, 0, 1, 0, 2.2f, -t * 0.12f, 0.02f, clamp(u * 5), smooth((u - 0.55f) / 0.35f), GOLD, alpha(CREAM, 0.95f));
        // the chain that was round you: whole, then in pieces
        for (int k = 0; k < 8; k++) {
            float a = TAU * k / 8 + 0.2f, fly = o <= 0 ? 0 : ease(o * 1.4f), rad = 0.85f + 3.4f * fly, y = 0.95f - 0.75f * fly * fly + 0.5f * sin(PI * fly), spin = fly * (k % 2 == 0 ? 2.5f : -2.5f);
            for (int i = 0; i < 6; i++) { float f = (i / 5f - 0.5f) * TAU / 8 * 0.95f, q = a + f * (1 - 0.6f * fly); X[i] = cos(q) * rad; Y[i] = Math.max(0.1f, y + sin(f * 6 + spin) * 0.3f * fly); Z[i] = sin(q) * rad; }
            chain(m, 6, 0.8f, 6, BRONZE, BRASS, CREAM, 0, u < open ? 0.6f * u / open : 0.3f * (1 - o), left * smooth(u * 8));
        }
        // the great lock over your head: it shakes, then the shackle springs up
        float on = smooth(u * 6) * (1 - smooth((u - 0.75f) / 0.25f)), shake = u < open ? 0.2f * sin(t * 2.4f) * (u / open) : 0, sprung = ease((u - open) / 0.14f), y = 2.75f + 0.25f * sprung;
        if (on > 0.05f) {
            m.halo(0, y, 0, 0.6f, 1.3f, alpha(AMBER, 0.5f * on));
            SealFlow.lock(m, 0, y, 0, 0.5f * on, shake, sprung, on, 0.35f + 0.65f * sprung);
        }
        if (o > 0 && u < 0.75f) {
            float e = (u - open) / (0.75f - open); m.light(0, y, 0, 1.8f * (1 - e), GOLD, 0.8f * (1 - e)); sparks(m, 0, y, 0, 2.2f, e, 26, 5, CREAM, AMBER);
            for (int k = 0, n = m.some(10, 6); k < n; k++) { float a = TAU * k / n, dx = cos(a), dz = sin(a), d = 0.7f + 2.4f * ease(e); m.streak(RIBBON, true, dx * d * 0.4f, y + 0.4f * dz * 0.4f, dz * d * 0.4f, dx * d * 0.6f, 0.4f * dz * d * 0.6f, dz * d * 0.6f, 0.07f, alpha(CREAM, 1 - e), alpha(AMBER, 0)); }
        }
        for (int i = 0, n = m.some(20, 8); i < n; i++) { float k = frac(t * 0.03f + rnd(i, 1)), a = i * 2.4f, d = R * (0.3f + 0.7f * rnd(i, 2)); m.streak(SPARK, true, cos(a) * d, 0.1f + 2.2f * k, sin(a) * d, 0, 0.3f, 0, 0.07f, alpha(AMBER, 0), alpha(CREAM, left * smooth(k * 5) * (1 - k))); }
    }
    /** An ally freed: a small lock over the head opens, a ring of bond breaks away. */
    private static void freed(MagicMesh m, float t, float dur, float p) {
        float u = t / dur, left = 1 - smooth((u - 0.7f) / 0.3f), sprung = ease((u - 0.3f) / 0.15f), y = 2.1f + 0.5f * sprung;
        float on = smooth(u * 6) * left, b = clamp((u - 0.3f) / 0.7f);
        m.halo(0, y, 0, 0.7f, 1.6f * p, alpha(AMBER, 0.5f * on));
        SealFlow.lock(m, 0, y, 0, 0.85f * p * on, u < 0.3f ? 0.2f * sin(t * 2.4f) : 0, sprung, on, 0.35f + 0.6f * sprung);
        m.streak(RIBBON, true, 0, -0.9f, 0, 0, 2.6f + 2.4f * sprung, 0, 0.55f * p * (1 - b), alpha(GOLD, 0.75f * on), alpha(CREAM, 0));
        script(m, -0.82f, 1.5f * p * ease(u * 5), 0.16f, t * 0.05f, left, 0.5f);
        for (int k = 0; k < 2; k++) hoop(m, 0, -0.1f - 0.75f * b * (1 - k) + 1.2f * b * k, 0, 0.2f * sin(t * 0.2f + k), 1, 0.2f, (0.8f + 1.5f * ease(b)) * p, 0.1f * p, 0.09f * p, t * 0.1f, 24, BRONZE, blend(BRASS, CREAM, 1 - b), left * smooth(u * 6));
        if (b > 0) {
            for (int i = 0, n = m.some(7, 4); i < n; i++) { float a = TAU * i / n + 0.3f, d = (0.6f + 1.9f * ease(b)) * p, yy = 0.2f + 1.5f * sin(PI * Math.min(1, b * 0.9f)) * (0.6f + 0.6f * rnd(i, 3)); link(m, cos(a) * d, yy, sin(a) * d, cos(a + t * 0.2f), sin(t * 0.3f + i), sin(a + t * 0.2f), i % 2 == 0, 1.5f * p, BRONZE, BRASS, CREAM, 0.3f, left); }
            sparks(m, 0, y, 0, 2.0f * p, b, 18, 8, CREAM, AMBER); ripple(m, 0, y, 0, 0, 1, 0, 2.2f * p, b, CREAM);
        }
    }

    // ------------------------------------------------------------------ Sealing Stamp: a brass signet flies face first, then comes down and leaves a square print
    private static void stampCast(MagicMesh m, float t, float dur, float len) {
        float u = t / dur, x = 1.8f + Math.max(0, len - 1.8f) * u, y = 0.25f + 1.5f * sin(PI * Math.min(1, u * 0.9f + 0.05f)), z = 1.2f * (1 - u), s = 2.0f / 18 * ease(u * 6 + 0.25f);
        PaintFigure.rest(); PaintFigure.bend(0, 0, 0, t * 0.42f);
        STAMP.draw(m, x, y, z, s, PI / 2, 0, -99, 99, 0.1f, 0xFFFFFFFF);
        m.halo(x, y, z, 0.6f, 1.3f, alpha(AMBER, 0.45f));
        if (x - 20 * s > 1.6f) plate(m, x - 20 * s, y, z, 1, 0, 0, 0.5f, t * 0.2f, smooth(u * 5) * 0.99f, 0.2f);
        for (int k = 0; k < 2; k++) { for (int i = 0; i <= 10; i++) { float f = i / 10f, a = t * 0.6f - f * 5 + k * PI, q = 0.85f * sin(PI * Math.min(1, f * 0.8f + 0.1f)); m.point(x - 0.6f - f * Math.min(4.5f, x - 0.8f), y - 1.0f * sin(PI * f) * 0.5f + sin(a) * q, z + cos(a) * q, 0.34f * (1 - f) + 0.02f, alpha(k == 0 ? BLOOD : GOLD, 1 - f)); } m.ribbon(RIBBON, k == 1, 0, 0.5f); }
        if (u < 0.45f) { float e = u / 0.45f; ripple(m, 1.8f, 0.25f, 0.6f, 1, 0, 0, 2.0f, e, CREAM); sparks(m, 1.8f, 0.25f, 0.9f, 1.4f, e, 14, 3, CREAM, AMBER); }
        for (int i = 0, n = m.some(10, 5); i < n; i++) { float k = frac(t * 0.09f + rnd(i, 1)); float bx = x - 0.5f - 3 * k; if (bx > 1.2f) m.streak(SPARK, true, bx, y + (rnd(i, 2) - 0.5f) * 1.4f, z + (rnd(i, 3) - 0.5f) * 1.4f, -0.4f, 0, 0, 0.06f, alpha(CREAM, 1 - k), alpha(AMBER, 0)); }
    }
    private static void stampHit(MagicMesh m, float t, float dur, float p) {
        float R = 2.5f * p, ground = -0.94f, hit = 5, h = t - hit, left = 1 - smooth((t - dur + 6) / 6);
        float fall = clamp(t / hit); fall *= fall * fall;
        float lift = h < 3 ? 0 : ease((h - 3) / 8), y = mix(3.6f, 0.75f, fall) + 1.8f * lift, s = R * 1.3f / 18 * (1 + (h >= 0 ? 0.12f * clamp(1 - h / 4) : 0)), see = 1 - smooth((h - 6) / 5);
        if (see > 0.03f) { PaintFigure.rest(); STAMP.draw(m, 0, y, 0, s, 0.4f, PI / 2, -99, 99, 0.1f, alpha(WHITE, see)); }
        if (h < 0) { m.streak(RIBBON, true, 0, y + 1.5f, 0, 0, 2.2f, 0, 0.5f * p, alpha(GOLD, 0.8f * fall), alpha(AMBER, 0)); return; }
        // the print: a red square frame with the seal in it, bright at first
        float in = ease(h / 2), side = R * 0.8f * (0.9f + 0.1f * in), hot = clamp(1 - h / 8);
        disc(m, 0, ground, 0, 0, 1, 0, side * 0.95f, alpha(blend(0xFF5A0A14, BLOOD, hot), left), alpha(0xFF4A0810, left));
        for (int k = 0; k < 4; k++) {
            float a = TAU * k / 4 + 0.4f, ux = cos(a), uz = sin(a), vx = -uz, vz = ux;
            box(m, ux * side, ground + 0.07f, uz * side, ux * 0.11f * R, 0, uz * 0.11f * R, 0, 0.07f, 0, vx * (side + 0.11f * R), 0, vz * (side + 0.11f * R), 0xFF6E0C1A, blend(BLOOD, CREAM, hot), left);
        }
        m.sign(SIGIL_SEAL, true, 0, ground + 0.05f, 0, 0, 1, 0, side * 0.92f, 0.4f, alpha(blend(GOLD, CREAM, hot), left));
        m.sign(SIGIL_SEAL, false, 0, ground + 0.07f, 0, 0, 1, 0, side * 0.92f, 0.4f, alpha(GOLD, left * 0.8f));
        if (h < 10) {
            float e = h / 10; ripple(m, 0, ground + 0.15f, 0, 0, 1, 0, R * 1.5f, e, CREAM); m.wave(0, 0.4f, 0, 0, 1, 0, R * 1.2f, e, alpha(GOLD, 0.8f));
            m.light(0, 0.2f, 0, R * (1 - e), GOLD, 0.8f * (1 - e)); sparks(m, 0, 0.4f, 0, R * 1.2f, e, 20, 17, CREAM, BLOOD);
        }
        for (int i = 0, n = m.some(6, 4); i < n; i++) {
            float a = i * 2.39996f + 0.7f, e = clamp(h / (dur - hit)), d = R * (0.4f + 0.75f * ease(e)), yy = ground + 0.4f + (1.6f + rnd(i, 2)) * sin(PI * Math.min(1, e * 0.85f));
            slip(m, cos(a) * d, yy, sin(a) * d, a + t * 0.3f, 0.6f * sin(t * 0.5f + i), 0.55f, left);
        }
    }

    // ------------------------------------------------------------------ Sealing Needles: long needles of light on a red thread; a seal knot is tied over the head
    private static void needle(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float length, float fat, float left) {
        float l = len(dx, dy, dz); if (l < 1e-4f || length < 0.05f) return; dx /= l; dy /= l; dz /= l;
        point3(m, x - dx * length, y - dy * length, z - dz * length, dx * length, dy * length, dz * length, fat, fat * 0.65f, 0.22f, 1, 4, 0.6f, BRONZE, CREAM, left);
        float fl = Math.max(0.01f, len(dz, 0, dx));
        hoop(m, x - dx * (length + fat), y - dy * (length + fat), z - dz * (length + fat), -dz / fl, 0, dx / fl, fat * 1.25f, fat * 0.4f, fat * 0.35f, 0, 10, BRONZE, BRASS, left);
        m.streak(RIBBON, true, x - dx * length, y - dy * length, z - dz * length, dx * length * 1.12f, dy * length * 1.12f, dz * length * 1.12f, fat * 0.55f, alpha(AMBER, left * 0.7f), alpha(WHITE, left));
    }
    private static void needleCast(MagicMesh m, float t, float dur, float len) {
        float u = t / dur, x = 3.2f + Math.max(0, len - 3.2f) * clamp(u * 1.05f), left = 1 - smooth((u - 0.85f) / 0.15f), bow = sin(PI * clamp(u * 0.82f + 0.12f)), y = 0.05f + 0.8f * bow, z = 1.4f * bow, grow = ease(u * 4 + 0.35f);
        float swing = smooth((u - 0.2f) / 0.5f), back = 1 - swing;       // they stand in a wide fan over the hand, then swing forward; in flight they keep a splay, so each shows from behind
        needle(m, x, mix(y + 1.7f, y + 0.55f, swing), z, 0.15f + 0.85f * swing, 0.99f * back + 0.4f * swing, 0, Math.min(x - 0.8f, 3.3f * grow), 0.32f, left);
        for (int k = -1; k <= 1; k += 2) needle(m, x - 0.6f, mix(y + 0.9f, y - 0.35f, swing), z + mix(2.6f, 1.2f, swing) * k, 0.15f + 0.85f * swing, 0.45f * back - 0.08f * swing, (0.9f * back + 0.55f * swing) * k, Math.min(x - 1.0f, 3.0f * grow), 0.28f, left);
        float tail = Math.min(x - 1.4f, 7);
        for (int k = 0; k < 2; k++) {
            for (int i = 0; i <= 14; i++) { float f = i / 14f, a = t * 1.1f - f * 8 + k * PI, q = 0.75f * sin(PI * Math.min(1, f * 0.9f + 0.1f)); m.point(x - 3.4f - f * Math.max(0, tail - 2), y + sin(a) * q, z * (1 - 0.6f * f) + cos(a) * q, 0.15f * (1 - 0.6f * f), alpha(k == 0 ? BLOOD : GOLD, left * (1 - f))); }
            m.ribbon(RIBBON, k == 1, 0, 0.5f);
        }
        if (u < 0.6f) { float e = u / 0.6f; ripple(m, 2.6f, 0.4f, 0, 1, 0, 0, 3.2f, e, GOLD); plate(m, 2.2f, 0.1f, 0, 1, 0, 0, 0.6f * ease(e * 2), t * 0.3f, 1 - e, 0.4f); }
        m.light(x, y, z, 0.45f, GOLD, 0.85f * left);
        for (int k = 0; k < 2; k++) m.streak(SPARK, true, x, y - (k == 0 ? 0.9f : 0), z - (k == 1 ? 0.9f : 0), 0, k == 0 ? 1.8f : 0, k == 1 ? 1.8f : 0, 0.08f, alpha(CREAM, 0), alpha(CREAM, left));
    }
    private static void needleHit(MagicMesh m, float t, float dur, float p) {
        float left = 1 - smooth((t - dur + 5) / 5), h = t - 3, in = clamp(t / 3), top = 2.5f * p;
        float ex = m.eye(0), ez = m.eye(2), l = Math.max(0.01f, len(ex, 0, ez)); ex /= l; ez /= l;
        float knot = h < 0 ? 0 : ease(h / 3);
        for (int i = 0; i < 4; i++) {                  // four needles come down out of the air round the head and stay stuck
            float a = TAU * i / 4 + 0.75f, dx = -cos(a), dz = -sin(a), up = i % 2 == 0 ? 0.95f : 0.45f, k = 1 / len(1, up, 0), back = mix(2.4f, 0.15f, in * in) * p;
            float tx = -dx * back * k, ty = up * back * k + 0.15f, tz = -dz * back * k, long_ = 2.3f * p;
            needle(m, tx, ty, tz, dx * k, -up * k, dz * k, long_, 0.21f * p, left);
            if (knot > 0) { float bx = tx - dx * k * long_, by = ty + up * k * long_, bz = tz - dz * k * long_;       // the thread from each eye to the knot
                for (int q = 0; q <= 6; q++) { float f = q / 6f * knot; m.point(mix(bx, 0, f), mix(by, top, f) - 0.45f * p * sin(PI * f), mix(bz, 0, f), 0.075f * p, alpha(BLOOD, left)); } m.ribbon(RIBBON, false, 0, 0.5f); }
        }
        if (h < 0) return;
        float e = clamp(h / 9), slam = clamp(1 - h / 5);
        plate(m, 0, top, 0, ex, 0, ez, 1.05f * p * knot * (1 + 0.3f * slam), t * 0.25f, left, clamp(1 - h / 7));
        disc(m, 0, -0.9f, 0, 0, 1, 0, 1.7f * p * knot, alpha(DEEP, left * 0.85f), alpha(blend(DEEP, BRONZE, 0.6f), left * 0.85f));
        m.sign(SIGIL_SEAL, true, 0, -0.84f, 0, 0, 1, 0, 1.75f * p * knot, t * 0.1f, alpha(GOLD, left));
        for (int k = 0; k < 2; k++) hoop(m, 0, 0.1f, 0, 0.35f * (k == 0 ? 1 : -1), 1, 0.25f, mix(2.0f, 0.65f, ease(h / 4)) * p, 0.07f * p, 0.07f * p, t * 0.3f * (k == 0 ? 1 : -1), 20, BRONZE, blend(BRASS, CREAM, 1 - e), left);
        m.light(0, top * 0.5f, 0, 1.8f * p * (1 - e), GOLD, 0.9f * (1 - e));
        m.streak(RIBBON, true, 0, -0.9f, 0, 0, (top + 2.0f * p) * ease(e * 2), 0, 0.42f * p * (1 - e), alpha(CREAM, 1 - e), alpha(AMBER, 0));
        ripple(m, 0, 0.1f, 0, ex, 0, ez, 2.3f * p, e, CREAM); sparks(m, 0, 0.6f, 0, 2.0f * p, e, 16, 23, CREAM, AMBER);
    }

    // ------------------------------------------------------------------ Ward Mark: a foreign chain snaps off, script winds up the skin, shields close on you
    private static void wardMark(MagicMesh m, float t, float dur) {
        float u = t / dur, left = 1 - smooth((u - 0.82f) / 0.18f), snap = 0.22f, o = clamp((u - snap) / 0.35f);
        // the seal another mage laid: a dark chain, broken
        if (o < 1) for (int k = 0; k < 5; k++) {
            float a = TAU * k / 5, fly = ease(o), rad = mix(1.0f, 0.62f, clamp(u / snap)) + 2.4f * fly;
            for (int i = 0; i < 6; i++) { float q = a + (i / 5f - 0.5f) * TAU / 5 * (1 - 0.4f * fly); X[i] = cos(q) * rad; Y[i] = Math.max(0.1f, 0.95f - 0.8f * fly * fly + 0.12f * sin(i * 2 + k) * fly); Z[i] = sin(q) * rad; }
            chain(m, 6, 0.8f, 7, 0xFF241430, 0xFF6A4A80, 0xFFB090D0, 0, 0, 1 - smooth((o - 0.6f) / 0.4f));
        }
        if (o > 0 && o < 1) { sparks(m, 0, 0.95f, 0, 1.8f, o, 18, 2, 0xFFE0C0FF, 0xFF7040A0); ripple(m, 0, 0.95f, 0, 0, 1, 0, 2.2f, o, CREAM); }
        // the mark is written on the skin from the feet up
        float w = clamp((u - 0.2f) / 0.35f);
        for (int k = 0; k < 3 && w > 0.02f; k++) {
            for (int i = 0; i <= 22; i++) { float f = i / 22f * w, a = TAU * k / 3 + f * 7 + t * 0.06f, q = 0.5f - 0.1f * sin(PI * f); m.point(cos(a) * q, 0.08f + 1.3f * f, sin(a) * q, 0.085f, alpha(blend(GOLD, CREAM, clamp(1 - (w - f) * 4)), left)); }
            m.blade(RUNES_SEAL, true, 3 * w, -t * 0.03f, 0, 1, 0);
        }
        script(m, 0.09f, 1.15f, 0.12f, t * 0.03f, left * smooth(u * 5), 0.4f);
        // four shields come in and press into you
        float in = ease((u - 0.34f) / 0.22f), press = ease((u - 0.7f) / 0.12f);
        for (int k = 0; k < 4 && in > 0.02f; k++) {
            float a = TAU * k / 4 + 0.4f + 1.6f * (1 - in) + t * 0.02f, d = mix(mix(2.4f, 1.15f, in), 0.55f, press), s = 0.6f * (1 - 0.45f * press);
            shield(m, cos(a) * d, 0.9f, sin(a) * d, cos(a), sin(a), s, left * in * (1 - smooth((u - 0.8f) / 0.1f)), press);
        }
        float f = (u - 0.8f) / 0.2f;
        if (f > 0 && f < 1) { m.light(0, 0.8f, 0, 2.0f * (1 - f), GOLD, 0.6f * (1 - f)); ripple(m, 0, 0.1f, 0, 0, 1, 0, 2.6f, f, GOLD); for (int i = 0; i < 8; i++) { float a = TAU * i / 8; m.streak(SPARK, true, cos(a) * 0.55f, 0.1f + 1.4f * ease(f), sin(a) * 0.55f, 0, 0.45f, 0, 0.07f, alpha(AMBER, 0), alpha(CREAM, 1 - f)); } }
    }
    /** A heater shield of light metal that faces out along dx, dz. */
    private static final float[] SU = {-1, -0.5f, 0, 0.5f, 1}, ST = {0.95f, 1.0f, 1.08f, 1.0f, 0.95f}, SB = {0.05f, -0.75f, -1.2f, -0.75f, 0.05f};
    private static void shield(MagicMesh m, float x, float y, float z, float dx, float dz, float s, float left, float hot) {
        if (left < 0.04f) return;
        float ux = -dz, uz = dx, side = (m.eye(0) - x) * dx + (m.eye(2) - z) * dz >= 0 ? 1 : -1;
        for (int layer = 0; layer < 2; layer++) {
            float k = layer == 0 ? 1 : 0.74f, o = layer == 0 ? 0 : 0.035f * side; int c = alpha(layer == 0 ? blend(BRASS, CREAM, hot) : blend(DEEP, AMBER, hot), left);
            for (int i = 0; i < 5; i++) { float u = SU[i] * s * k, bulge = (1 - SU[i] * SU[i]) * 0.2f * s; m.node(x + ux * u + dx * (bulge + o), y + ST[i] * s * k, z + uz * u + dz * (bulge + o), 0.4f, 0.4f, c); m.node(x + ux * u + dx * (bulge + o), y + SB[i] * s * k, z + uz * u + dz * (bulge + o), 0.4f, 0.4f, layer == 0 ? alpha(BRONZE, left) : c); }
            m.net(MOON, false, 2);
        }
        m.sign(SIGIL_SEAL, true, x + dx * 0.3f * s * side, y, z + dz * 0.3f * s * side, dx * side, 0, dz * side, s * 0.66f, 0, alpha(CREAM, left));
    }

    // ------------------------------------------------------------------ Protective Seal: a sacred rope closes round each one, paper slips hang from it
    private static void protect(MagicMesh m, float t, float dur, float r) {
        float u = t / dur, left = 1 - smooth((u - 0.8f) / 0.2f), close = ease(u * 3), tie = ease((u - 0.3f) / 0.12f), R = mix(2.1f, 0.95f, close), y = 1.02f + 0.04f * sin(t * 0.2f);
        for (int k = 0; k < 2; k++) {
            for (int i = 0; i < 37; i++) { float a = TAU * i / 36 * clamp(u * 4) + 0.3f, tw = a * 9 + k * PI + t * 0.1f, q = R + 0.06f * cos(tw); X[i] = cos(a) * q; Y[i] = y + 0.065f * sin(tw); Z[i] = sin(a) * q; W[i] = 0.07f * (1 + 0.3f * (1 - tie)); }
            rimmed(m, 37, 4, k == 0 ? blend(CREAM, WHITE, 0.3f) : GOLD, k == 0 ? BRASS : BRONZE, left);
        }
        for (int k = 0; k < 6; k++) {
            float a = TAU * k / 6 + 0.3f, in = ease((u - 0.06f - k * 0.02f) * 6), q = R + 0.1f; if (in <= 0.02f) continue;
            slip(m, cos(a) * q, y - 0.36f + 1.4f * (1 - in), sin(a) * q, PI / 2 - a, 0.22f * sin(t * 0.45f + k * 1.9f) * (1.3f - tie), 0.8f, left * smooth(in * 1.5f));
        }
        script(m, 0.1f, 1.1f, 0.12f, t * 0.04f, left * smooth(u * 5), 0.3f);
        float dome = span(u, 0.3f, 0.4f, 0.55f, 0.95f); if (dome > 0.02f) m.shell(SOFT, false, 0, 0.95f, 0, 1.35f, t * 0.05f, alpha(GOLD, 0.85f * dome), RIM);
        pool(m, 0, 0, 0, 1.6f, alpha(AMBER, 0.4f * left * smooth(u * 4)));
        float e = (u - 0.34f) / 0.4f;
        if (e > 0 && e < 1) {
            m.light(0, y, 0, 1.5f * (1 - e), GOLD, 0.45f * (1 - e)); sparks(m, 0, y, 0, 1.8f, e, 18, 33, CREAM, AMBER);
            for (int i = 0, n = m.some(8, 5); i < n; i++) { float a = TAU * i / n; m.streak(RIBBON, true, cos(a) * 1.05f, 0.1f, sin(a) * 1.05f, 0, 2.6f * ease(e), 0, 0.07f, alpha(GOLD, 0.8f * (1 - e)), alpha(AMBER, 0)); }
        }
        // for the caster the ring runs out to the edge of the team
        if (r > 1.5f) { float o = u / 0.6f; if (o < 1) { ripple(m, 0, 0.12f, 0, 0, 1, 0, 8, o, CREAM); script(m, 0.18f, mix(1.2f, 8, ease(o)), 0.16f, -t * 0.05f, 1 - smooth((o - 0.6f) / 0.4f), 0.3f); } }
    }

    // ------------------------------------------------------------------ Rune Lattice: a diamond net of script sweeps out over the cone
    private static void lattice(MagicMesh m, float t, float dur, float len) {
        float u = t / dur, D = mix(1.9f, Math.max(2.5f, len), ease(u * 1.25f)), open = ease(u * 3.2f), left = 1 - smooth((u - 0.75f) / 0.25f), half = 0.96f * (0.3f + 0.7f * open), H = 0.5f + 0.9f * open, mid = -0.05f;
        for (int way = -1; way <= 1; way += 2) for (int k = -3; k <= 3; k++) {
            float c = k / 3.5f * 2;
            for (int layer = 0; layer < 2; layer++) {             // a solid band, then the script burning on the near face of it
                float near = layer == 0 ? 1 : 0.992f; boolean any = false;
                for (int i = 0; i <= 10; i++) {
                    float v = i / 5f - 1, a = c + way * v * 0.95f; if (Math.abs(a) > 1.12f) continue;
                    a = Math.max(-1, Math.min(1, a));
                    m.point(near * D * cos(a * half), mid + v * H, near * D * sin(a * half), layer == 0 ? 0.075f + 0.008f * D : 0.055f + 0.007f * D, alpha(layer == 0 ? blend(BRONZE, BRASS, 0.3f) : GOLD, left)); any = true;
                }
                if (any) m.ribbon(layer == 0 ? MOON : RUNES_SEAL, layer == 1, 1.4f, way * t * 0.06f);
            }
        }
        // the knots where the strands cross, and the two rails
        for (int i = 0; i < 4; i++) for (int j = 0; j < 7; j++) {
            float a = (j - 3) / 3f * 0.9f, v = (i - 1.5f) / 1.7f; if ((i + j) % 2 != 0) continue;
            float x = D * cos(a * half), z = D * sin(a * half), s = (0.09f + 0.02f * D) * ease(u * 5 - 0.1f * (Math.abs(j - 3)));
            point3(m, x, mid + v * H, z, 0, s, 0, s * 0.7f, 0.001f, 0.01f, 1, 4, 0.8f, BRONZE, CREAM, left); point3(m, x, mid + v * H, z, 0, -s, 0, s * 0.7f, 0.001f, 0.01f, 1, 4, 0.8f, BRONZE, BRASS, left);
            m.sprite(SOFT, true, x, mid + v * H, z, s * 2.2f, 0, alpha(AMBER, 0.45f * left));
        }
        for (int s = -1; s <= 1; s += 2) {
            for (int i = 0; i <= 14; i++) { float a = i / 7f - 1; X[i] = D * cos(a * half); Y[i] = mid + s * (H + 0.08f); Z[i] = D * sin(a * half); W[i] = 0.03f + 0.011f * D; }
            rimmed(m, 15, 4, CREAM, BRONZE, left);
            for (int i = 0; i <= 14; i++) m.point(X[i], Y[i], Z[i], 0.12f + 0.04f * D, alpha(AMBER, 0.45f * left)); m.ribbon(SOFT, true, 0, 0.5f);
        }
        if (u < 0.4f) { float e = u / 0.4f; ripple(m, 1.8f, 0, 0, 1, 0, 0, 1.8f, e, CREAM); }
        for (int i = 0, n = m.some(16, 6); i < n; i++) { float a = (rnd(i, 1) * 2 - 1) * half, v = rnd(i, 2) * 2 - 1, d = D * (0.55f + 0.4f * rnd(i, 3)); if (d > 1.8f) m.streak(SPARK, true, d * cos(a), mid + v * H, d * sin(a), 0.5f * cos(a), 0, 0.5f * sin(a), 0.06f, alpha(AMBER, 0), alpha(CREAM, left * 0.9f)); }
    }

    // ------------------------------------------------------------------ Closing Gate: a great gate runs down the line and its doors slam
    private static void gate(MagicMesh m, float t, float dur, float len) {
        float u = t / dur, go = ease(u / 0.6f), x = mix(2.9f, Math.max(3, len - 0.5f), go), ground = -1.55f, s = 1f / 10.5f;
        float shut = clamp((u - 0.3f) / 0.3f); shut *= shut * shut;
        float h = u - 0.6f, bang = h < 0 ? 0 : clamp(1 - h / 0.25f), left = 1 - smooth((u - 0.82f) / 0.18f), rise = ease(u * 6);
        PaintFigure.rest(); PaintFigure.bend(1, 0, 1.75f * (1 - shut), 0); PaintFigure.bend(2, 0, -1.75f * (1 - shut), 0);
        GATE.draw(m, x + 0.12f * bang * sin(t * 6), ground - 2.5f * (1 - rise), 0, s, -PI / 2, 0, -99, 99, 0.1f, alpha(WHITE, left));
        float cy = ground + 18 * s;
        if (h < 0) m.halo(x, cy, 0, 0.8f, 1.8f, alpha(AMBER, 0.45f * smooth(u * 5)));
        // chain rails it leaves behind, and the prints of its feet
        for (int side = -1; side <= 1; side += 2) {
            for (int i = 0; i < 20; i++) { float f = i / 19f; X[i] = mix(1.6f, x, f); Y[i] = ground + 0.1f; Z[i] = side * 1.85f; }
            chain(m, 20, 0.9f, 24, BRONZE, BRASS, CREAM, frac(-t * 0.08f), 0.2f, left);
        }
        for (float d = 3.2f; d < x - 1.2f; d += 2.6f) m.sign(SIGIL_SEAL, true, d, ground + 0.06f, 0, 0, 1, 0, 0.9f, d, alpha(GOLD, left * 0.85f));
        if (h < 0) { for (int i = 0, n = m.some(14, 6); i < n; i++) { float k = frac(t * 0.11f + rnd(i, 1)); m.streak(SPARK, true, x - 0.3f - 2.5f * k, ground + 3.2f * rnd(i, 2), (rnd(i, 3) - 0.5f) * 4, -0.7f, 0, 0, 0.07f, alpha(CREAM, (1 - k) * go), alpha(AMBER, 0)); } return; }
        // the slam: the seal burns across the seam and a wall of force goes on
        m.sigil(SIGIL_SEAL, x - 0.4f, cy, 0, -1, 0, 0, 1.35f * ease(h / 0.08f), t * 0.05f, -0.03f, clamp(h / 0.08f), smooth((u - 0.86f) / 0.14f), GOLD, alpha(CREAM, 0.95f));
        float e = clamp(h / 0.35f);
        if (e < 1) {
            ripple(m, x - 0.5f, cy, 0, 1, 0, 0, 3.6f, e, CREAM); ripple(m, x, ground + 0.12f, 0, 0, 1, 0, 3.8f, e, GOLD);
            m.light(x - 0.5f, cy, 0, 2.4f * (1 - e), GOLD, 0.9f * (1 - e)); sparks(m, x - 0.4f, cy, 0, 3.0f, e, 36, 9, CREAM, AMBER);
            m.streak(RIBBON, true, x - 0.45f, ground, 0, 0, 4.6f, 0, 0.35f * (1 - e), alpha(CREAM, 1 - e), alpha(AMBER, 0.5f * (1 - e)));
        }
        if (u < 0.86f) SealFlow.lock(m, x - 0.75f, cy - 0.05f, 0, 0.42f, 0.15f * sin(t) * bang, u < 0.7f ? 1 : 1 - ease((u - 0.7f) / 0.06f), smooth(h / 0.08f), 0.4f + 0.6f * bang);
    }

    // ------------------------------------------------------------------ Sigil Burst: one great seal is laid down, then it breaks into petals of stone and throws all back
    private static void sigilBurst(MagicMesh m, float t, float dur, float r) {
        float u = t / dur, pop = 0.34f, o = clamp((u - pop) / (1 - pop)), left = 1 - smooth((u - 0.78f) / 0.22f);
        if (o <= 0) {
            float d = u / pop;
            disc(m, 0, 0.05f, 0, 0, 1, 0, r * ease(d * 1.6f), alpha(DEEP, 1), alpha(blend(DEEP, BRONZE, 0.7f), 1));
            m.sigil(SIGIL_SEAL, 0, 0.1f, 0, 0, 1, 0, r, t * 0.1f, 0.03f, clamp(d * 1.3f), 0, GOLD, alpha(CREAM, 1));
            script(m, 0.3f + 0.5f * d, r * 0.82f, 0.2f, -t * 0.07f, smooth(d * 2), d);
            m.light(0, 0.3f, 0, r * 0.5f * d * d, GOLD, 0.6f * d * d);
            keyhole(m, mix(0.6f, 3.2f, ease(d * 1.3f)), smooth(d * 3));
            for (int i = 0, n = m.some(24, 10); i < n; i++) { float a = i * 2.4f, k = frac(t * 0.12f + rnd(i, 1)), q = r * (1.1f - k); m.streak(SPARK, true, cos(a) * q, 0.2f, sin(a) * q, -cos(a) * 0.6f, 0.05f, -sin(a) * 0.6f, 0.07f, alpha(AMBER, 0), alpha(CREAM, d * k)); }
            return;
        }
        // eight pieces of the seal are thrown out and up, and the figure itself flies apart above them
        float e = ease(o * 1.5f), tilt = 0.8f * e, fly = r * 0.55f * e, hop = 1.3f * sin(PI * Math.min(1, o * 1.15f));
        for (int k = 0; k < 8; k++) {
            float a0 = TAU * k / 8 + 0.1f, a1 = TAU * (k + 1) / 8 - 0.1f, in = r * 0.3f;
            for (int side = 0; side < 2; side++) {
                for (int row = 0; row < 3; row++) for (int c = 0; c < 4; c++) {
                    float a = mix(a0, a1, c / 3f), q = row / 2f * r * 0.48f, rad = in + fly + q * cos(tilt), y = 0.08f + hop + q * sin(tilt) + (side == 1 ? 0.07f : 0);
                    int col = side == 0 ? (row == 2 ? BRASS : row == 1 ? blend(DEEP, BRONZE, 0.6f) : DEEP) : (row == 2 ? CREAM : GOLD);
                    m.node(cos(a) * rad, y, sin(a) * rad, side == 0 ? 0.4f : c / 1.5f, side == 0 ? 0.4f : row / 2f, alpha(col, side == 0 ? left : left * (row == 1 ? 0.9f : 0.3f)));
                }
                m.net(side == 0 ? MOON : RUNES_SEAL, side == 1, 4);
            }
        }
        m.sigil(SIGIL_SEAL, 0, 0.6f + 2.6f * ease(o), 0, 0, 1, 0, r * (0.75f + 0.25f * e), t * 0.2f, 0.5f, 1, clamp((o - 0.2f) / 0.8f), GOLD, alpha(CREAM, 1));
        for (int i = 0, n = m.some(14, 7); i < n && o < 0.8f; i++) { float a = TAU * i / n + 0.2f, q = r * (i % 2 == 0 ? 0.95f : 0.6f) * ease(o * 1.6f); m.streak(RIBBON, true, cos(a) * q, 0.1f, sin(a) * q, cos(a) * 0.4f, (i % 2 == 0 ? 2.6f : 4.2f) * sin(PI * o / 0.8f), sin(a) * 0.4f, 0.4f * (1 - o), alpha(GOLD, 1), alpha(CREAM, 0)); }
        if (o < 0.7f) { float q = 1 - o / 0.7f; m.streak(RIBBON, true, 0, 0.1f, 0, 0, 7.5f * ease(o * 4), 0, r * 0.22f * q, alpha(CREAM, q), alpha(AMBER, 0)); m.streak(SOFT, true, 0, 0.1f, 0, 0, 8.5f * ease(o * 4), 0, r * 0.45f * q, alpha(GOLD, 0.8f * q), alpha(AMBER, 0)); }
        float w = clamp(o / 0.6f);
        if (w < 1) {
            ripple(m, 0, 0.15f, 0, 0, 1, 0, r * 1.45f, w, CREAM); m.wave(0, 0.9f, 0, 0, 1, 0, r * 1.15f, w, GOLD); m.wave(0, 2.0f * w, 0, 0, 1, 0, r * 0.75f, w, AMBER);
            m.light(0, 1.0f, 0, r * 0.65f * (1 - w), GOLD, 0.9f * (1 - w)); sparks(m, 0, 0.8f, 0, r, w, 40, 13, CREAM, AMBER);
        }
        keyhole(m, 2.3f + 1.6f * ease(o), left);
    }
    /** The sign of a seal, a tall keyhole of light turned to the watcher; {@code ky} is the height of its round head less a little. */
    private static void keyhole(MagicMesh m, float ky, float shown) {
        if (shown < 0.03f) return;
        float ex = m.eye(0), ez = m.eye(2), l = Math.max(0.01f, len(ex, 0, ez)); ex /= l; ez /= l;
        for (int k = 0; k < 2; k++) {
            float g = k == 0 ? 1.9f : 1.05f, off = 0.04f * k; int c = alpha(k == 0 ? AMBER : CREAM, shown);
            disc(m, ex * off, ky + 0.85f, ez * off, ex, 0, ez, 0.48f * g, c, c);
            for (int s = 0; s <= 1; s++) { float w = (s == 0 ? 0.2f : 0.45f) * g, y = ky + (s == 0 ? 0.55f : -1.2f * (k == 0 ? 1 : 0.85f)); m.node(ex * off - ez * w, y, ez * off + ex * w, 0.4f, 0.4f, c); m.node(ex * off + ez * w, y, ez * off - ex * w, 0.4f, 0.4f, c); }
            m.net(MOON, false, 2);
        }
        m.halo(0, ky + 0.5f, 0, 0.5f, 2.4f, alpha(GOLD, 0.6f * shown));
    }

    // ------------------------------------------------------------------ Sigil Field: many small seals on the ground that jump up with every pulse
    private static void field(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 10) / 10), on = smooth(t / 8);
        script(m, 0.14f, r, 0.14f, t * 0.02f, left * on, 0.35f);
        hoop(m, 0, 0.05f, 0, 0, 1, 0, r + 0.2f, 0.05f, 0.04f, 0, 48, BRONZE, BRASS, left * on);
        pool(m, 0, -0.01f, 0, r * 1.05f, alpha(AMBER, 0.2f * left * on));
        for (int i = 0; i < 13; i++) {
            float a = i == 0 ? 0 : i < 6 ? TAU * (i - 1) / 5 + 0.3f : TAU * (i - 6) / 7, d = i == 0 ? 0 : (i < 6 ? 0.42f : 0.77f) * r, x = cos(a) * d, z = sin(a) * d, s = r * (i == 0 ? 0.22f : 0.165f);
            float born = ease((t - d * 1.0f) / 5); if (born <= 0.02f) continue;
            float beat = t - 8 - d * 0.6f, k = beat < 0 ? 1 : (beat % 10) / 10f, pulse = beat < 0 ? 0 : clamp(1 - k * 1.7f), y = 0.07f + born * (0.3f + 0.25f * sin(t * 0.22f + i * 1.7f)) + 1.35f * sin(PI * clamp(k / 0.6f)) * (beat < 0 ? 0 : 1);
            disc(m, x, 0.045f, z, 0, 1, 0, s * born, alpha(DEEP, left), alpha(blend(DEEP, BRONZE, 0.6f), left));
            m.sign(SIGIL_SEAL, true, x, 0.08f, z, 0, 1, 0, s * born, t * 0.04f * (i % 2 == 0 ? 1 : -1), alpha(blend(GOLD, CREAM, pulse), left));
            if (beat >= 0) {
                hoop(m, x, y, z, 0.12f * sin(t * 0.3f + i), 1, 0.12f * cos(t * 0.3f + i), s * 0.95f, 0.045f, 0.035f, t * 0.1f, 16, BRONZE, blend(BRASS, CREAM, pulse), left);
                float live = 0.35f + 0.65f * pulse;
                point3(m, x, 0.05f, z, 0, 2.4f * ease(beat / 3) * live, 0, 0.27f * live, 0.17f * live, 0.2f, 1, 4, i, BRASS, CREAM, left);
                m.streak(RIBBON, true, x, 0.1f, z, 0, 3.6f * ease(k * 3) * live, 0, 0.3f * live, alpha(GOLD, (0.3f + 0.7f * pulse) * left), alpha(AMBER, 0));
                if (pulse > 0.02f) m.sprite(SOFT, true, x, 0.6f, z, s * 1.2f, 0, alpha(GOLD, 0.35f * pulse * left));
            }
        }
        for (int i = 0; i < 5; i++) { float a = TAU * i / 5 + t * 0.012f, up = ease((t - 2 - i) / 6), y = -0.2f + 2.4f * up + 0.12f * sin(t * 0.2f + i);
            slip(m, cos(a) * r, y, sin(a) * r, PI / 2 - a, 0.12f * sin(t * 0.25f + i), 1.7f, left * up);
            m.streak(RIBBON, true, cos(a) * r, 0.1f, sin(a) * r, 0, y - 0.4f, 0, 0.13f, alpha(GOLD, left * up), alpha(AMBER, 0)); }
        for (int i = 0, n = m.some(12, 6); i < n; i++) { float k = frac(t * 0.03f + rnd(i, 1)), a = i * 2.4f, d = r * (float) Math.sqrt(rnd(i, 2)); m.streak(SPARK, true, cos(a) * d, 0.1f + 1.8f * k, sin(a) * d, 0, 0.18f, 0, 0.05f, alpha(AMBER, 0), alpha(CREAM, left * on * smooth(k * 5) * (1 - k))); }
    }

    // ------------------------------------------------------------------ Pillars of Seal: square pillars with script on them shoot out of the ground one after another
    private static void pillar(MagicMesh m, float x, float ground, float z, float t, float dur, float spin) {
        if (t < 0 || t >= dur) return;
        float left = 1 - smooth((t - dur + 6) / 6), rise = ease(t / 4), over = 1 + 0.1f * sin(PI * clamp((t - 2) / 5)), h = 4.2f * rise * over * (1 - 0.5f * (1 - left)), w = 0.44f, hot = clamp(1 - t / 8);
        disc(m, x, ground + 0.03f, z, 0, 1, 0, 0.95f * ease(t / 3), alpha(DEEP, left), alpha(blend(DEEP, BRONZE, 0.7f), left));
        m.sign(SIGIL_SEAL, true, x, ground + 0.07f, z, 0, 1, 0, 1.0f * ease(t / 3), t * 0.08f + spin, alpha(GOLD, left));
        if (h < 0.05f) return;
        float c = cos(spin + 0.78f), s = sin(spin + 0.78f);
        for (int f = 0; f < 4; f++) {
            float nx = f == 0 ? c : f == 1 ? -s : f == 2 ? -c : s, nz = f == 0 ? s : f == 1 ? c : f == 2 ? -s : -c, ux = -nz, uz = nx;
            if (nx * (m.eye(0) - x - nx * w) + nz * (m.eye(2) - z - nz * w) <= 0) continue;
            int body = shade(DEEP, blend(BRONZE, BRASS, 0.5f + 0.5f * hot), nx, 0, nz);
            for (int i = 0; i <= 2; i++) for (int k = -1; k <= 1; k += 2) m.node(x + nx * w + ux * w * k, ground + h * i / 2f, z + nz * w + uz * w * k, 0.4f, 0.4f, alpha(i == 0 ? DEEP : blend(body, AMBER, i * 0.25f + 0.5f * hot), left));
            m.net(MOON, false, 2);
            for (int i = 0; i <= 2; i++) for (int k = -1; k <= 1; k += 2) m.node(x + nx * (w + 0.02f) + ux * w * 0.62f * k, ground + h * i / 2f, z + nz * (w + 0.02f) + uz * w * 0.62f * k, i * h / 3.6f - t * 0.04f, k < 0 ? 0 : 1, alpha(blend(GOLD, CREAM, 0.5f + 0.5f * hot), left));
            m.net(RUNES_SEAL, true, 2);
            box(m, x + (nx - ux) * w, ground + h / 2, z + (nz - uz) * w, 0.045f, 0, 0, 0, h / 2, 0, 0, 0, 0.045f, BRASS, CREAM, left);
        }
        for (int i = 0; i < 2; i++) box(m, x, ground + (i == 0 ? 0.2f : h - 0.05f), z, c * (w + 0.1f), 0, s * (w + 0.1f), 0, 0.09f, 0, -s * (w + 0.1f), 0, c * (w + 0.1f), BRONZE, BRASS, left);
        point3(m, x, ground + h + 0.04f, z, 0, 0.62f * rise, 0, w * 1.0f, w * 0.9f, 0.01f, 1, 4, spin + 0.78f + PI / 4, BRASS, CREAM, left);
        m.halo(x, ground + h * 0.6f, z, 0.6f, 1.3f, alpha(AMBER, (0.3f + 0.4f * hot) * left));
        m.light(x, ground + h + 0.35f, z, 0.75f, GOLD, 0.8f * left);
        m.streak(RIBBON, true, x, ground + h + 0.4f, z, 0, 2.2f * rise, 0, 0.16f * (0.4f + hot), alpha(GOLD, 0.8f * left), alpha(AMBER, 0));
        if (t < 9) {
            float e = t / 9; ripple(m, x, ground + 0.1f, z, 0, 1, 0, 1.9f, e, CREAM);
            for (int i = 0, n = m.some(5, 3); i < n; i++) { float a = TAU * i / n + spin, d = 0.5f + 1.0f * e; rock(m, x + cos(a) * d, ground + 0.1f + 1.3f * sin(PI * e) * (0.5f + rnd(i, 7)), z + sin(a) * d, 0.14f * (1 - e * 0.5f), t * 0.6f + i, 0xFF3A2C22, 0xFF9A846A); }
            sparks(m, x, ground + 0.4f, z, 1.4f, e, 10, 41, CREAM, AMBER);
        }
    }
    private static void pillarLine(MagicMesh m, float t, float dur, float len) {
        for (int k = 1; k <= 6; k++) {
            float x = Math.max(1.8f, len * k / 6f), born = (k - 1) * dur * 0.07f;
            pillar(m, x, -1.5f, k % 2 == 0 ? 0.6f : -0.6f, t - born, dur - born, k * 0.35f);   // a zigzag, so every one shows from behind
        }
        float u = t / dur, go = clamp(u / 0.42f), left = 1 - smooth((u - 0.8f) / 0.2f);
        for (int side = -1; side <= 1; side += 2) { for (int i = 0; i <= 10; i++) { float f = i / 10f * go; m.point(mix(1.2f, len, f), -1.42f, side * 1.3f, 0.14f, alpha(GOLD, left)); } m.ribbon(RUNES_SEAL, true, len / 2.5f, -t * 0.05f); }
    }

    // ------------------------------------------------------------------ Forbidden Seal Art: five horned stakes fall, chains make a star, a black seal crushes down
    private static void forbidden(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 12) / 12), R = r * 0.86f, slam = 22, h = t - slam, on = smooth(t / 6);
        int red = blend(BLOOD, AMBER, LOOK == 0 ? 0.15f : 0.0f);
        disc(m, 0, 0.03f, 0, 0, 1, 0, r * ease(t / 9), alpha(INK_DARK, left), alpha(0xFF3A0C18, left));
        m.sign(SIGIL_SEAL, true, 0, 0.07f, 0, 0, 1, 0, r * 0.98f, -t * 0.015f, alpha(red, on * left));
        hoop(m, 0, 0.09f, 0, 0, 1, 0, r * ease(t / 9), 0.09f, 0.07f, 0, 48, 0xFF5A1020, red, left);
        // the star on the ground
        for (int k = 0; k < 5; k++) {
            float a = TAU * k / 5 + 0.25f, b = TAU * (k + 2) / 5 + 0.25f, g = ease((t - 8 - k) / 8); if (g <= 0.02f) continue;
            for (int i = 0; i <= 8; i++) { float f = i / 8f * g; m.point(mix(cos(a), cos(b), f) * R, 0.16f + 0.004f * k, mix(sin(a), sin(b), f) * R, 0.2f, alpha(blend(BRASS, CREAM, h < 0 ? 0 : clamp(1 - h / 10)), left)); }
            m.ribbon(CHAIN, false, Math.round(R * 1.9f / 0.6f), 0);
        }
        // five stakes out of the sky, then a chain from each to the middle
        for (int k = 0; k < 5; k++) {
            float a = TAU * k / 5 + 0.25f, f = clamp((t - k * 1.2f) / 6); if (t < k * 1.2f) continue;
            float x = cos(a) * R, z = sin(a) * R, y = mix(9, -0.35f, f * f);
            PaintFigure.rest(); STAKE.draw(m, x, y, z, r / 70f, PI / 2 - a, -0.14f * f, -99, 99, 0.1f, alpha(WHITE, left));
            if (f < 1) m.streak(RIBBON, true, x, y + 3.5f, z, 0, 3.5f, 0, 0.35f, alpha(red, 0.9f), alpha(red, 0));
            float g = t - k * 1.2f - 6;
            if (g >= 0 && g < 10) { ripple(m, x, 0.15f, z, 0, 1, 0, 2.0f, g / 10, CREAM); sparks(m, x, 0.3f, z, 1.6f, g / 10, 8, 50 + k, CREAM, red); for (int i = 0; i < 2; i++) rock(m, x + cos(a + i * 2.5f) * (0.5f + g * 0.1f), 0.2f + sin(PI * g / 10) * 0.9f, z + sin(a + i * 2.5f) * (0.5f + g * 0.1f), 0.18f, g + i, 0xFF2A1A18, 0xFF6A5048); }
            float c = ease((t - 12 - k) / 7);
            if (c > 0.02f) {
                float ty = 3.75f * r / 5, sag = 0.9f * (1 - clamp((t - 20) / 3));
                for (int i = 0; i < 14; i++) { float v = i / 13f * c; X[i] = mix(x, x * 0.12f, v); Y[i] = mix(ty, 2.55f, v) - sag * sin(PI * v); Z[i] = mix(z, z * 0.12f, v); }
                chain(m, 14, 1.65f, 10, 0xFF301418, BRONZE, red, frac(t * 0.02f + k * 0.2f), h < 0 ? 0 : 0.7f * clamp(1 - h / 12), left);
            }
        }
        // the black seal comes down on the foe
        if (t > 12) {
            float f = clamp((t - 14) / 8); f *= f * f;
            float y = mix(6.5f, 2.5f, f) + (h > 0 ? 0.05f * sin(t * 0.4f) : 0), s = r * 0.42f * ease((t - 12) / 5);
            disc(m, 0, y, 0, 0, 1, 0, s, alpha(INK_DARK, left), alpha(0xFF4A0E1C, left));
            disc(m, 0, y - 0.12f, 0, 0, 1, 0, s * 0.62f, alpha(0xFF2A0610, left), alpha(INK_DARK, left));
            hoop(m, 0, y, 0, 0, 1, 0, s, 0.14f, 0.16f, t * 0.05f, 30, BRONZE, BRASS, left);
            for (int d = -1; d <= 1; d += 2) m.sign(SIGIL_SEAL, true, 0, y + 0.14f * d, 0, 0, d, 0, s * 0.98f, t * 0.04f, alpha(blend(red, CREAM, h < 0 ? 0 : clamp(1 - h / 10)), left));
            float ex = m.eye(0), ez = m.eye(2), l = Math.max(0.01f, len(ex, 0, ez)); ex /= l; ez /= l;
            for (int k = 0; k < 8; k++) { float a = TAU * k / 8 + t * 0.03f, px = cos(a) * s, pz = sin(a) * s; point3(m, px, y - 0.1f, pz, -px * 0.2f, -0.75f, -pz * 0.2f, 0.13f, 0.11f, 0.15f, 1, 4, a, 0xFF4A0E1C, red, left); }
            if (t > 26) SealFlow.lock(m, ex * s * 1.02f, y - 0.5f, ez * s * 1.02f, 0.42f, 0.14f * sin(t * 0.5f) * clamp(1 - (t - 30) / 10), t < 29 ? 1 : 1 - ease((t - 29) / 2), smooth((t - 26) / 3) * left, 0.5f);
        }
        if (h >= 0) {
            float e = clamp(h / 14);
            if (e < 1) {
                ripple(m, 0, 0.2f, 0, 0, 1, 0, r * 1.4f, e, CREAM); m.wave(0, 1.0f, 0, 0, 1, 0, r * 1.1f, e, red);
                m.light(0, 1.4f, 0, r * 0.7f * (1 - e), GOLD, 0.9f * (1 - e)); sparks(m, 0, 1.4f, 0, r * 0.9f, e, 40, 71, CREAM, red);
            }
            // bars of light shut round the foe
            float bars = ease(h / 4);
            for (int k = 0; k < 8; k++) { float a = TAU * k / 8 + 0.2f, x = cos(a) * 1.15f, z = sin(a) * 1.15f; point3(m, x, 2.4f, z, 0, -2.4f * bars, 0, 0.085f, 0.085f, 0.5f, 1, 4, a, red, CREAM, left); }
        }
        for (int i = 0, n = m.some(28, 10); i < n; i++) { float k = frac(t * 0.022f + rnd(i, 1)), a = i * 2.4f, d = r * (0.2f + 0.8f * rnd(i, 2)); m.streak(SPARK, true, cos(a) * d, 0.1f + 3.4f * k, sin(a) * d, 0, 0.35f, 0, 0.08f, alpha(red, 0), alpha(i % 3 == 0 ? CREAM : red, left * on * smooth(k * 5) * (1 - k))); }
    }
}
