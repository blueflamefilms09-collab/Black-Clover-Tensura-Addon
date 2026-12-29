package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Demon Water Magic: black water with a black outline, pale fangs, horns, and eyes that open. */
final class DemonWaterSpells extends MagicArt {
    private static final String[] PAGES = {"demon_water_strike", "tidal_push", "dark_tide_wave", "drowning_grasp", "healing_mist", "serpent_surge", "abyssal_ward", "abyssal_whirlpool",
            "hydra_of_darkneros", "tide_rebirth", "brine_lash", "drowned_chains", "abyssal_ambush", "black_deluge", "depth_pressure"};
    private static final int KIT = NAMES.length - 1;
    private static final PaintFigure HEAD = new PaintFigure("demon_water_hydran", KIT), SEG = new PaintFigure("demon_water_seg", KIT),
            SERPENT = new PaintFigure("demon_water_serpent", KIT), CLAW = new PaintFigure("demon_water_claw", KIT), SPEAR = new PaintFigure("demon_water_spear", KIT),
            FIN = new PaintFigure("demon_water_fin", KIT), JELLY = new PaintFigure("demon_water_jelly", KIT), PLATE = new PaintFigure("demon_water_plate", KIT);
    private static final int BLACK = 0xFF02080B, DEEP = 0xFF062B33, BODY = 0xFF0C4E52, TEAL = 0xFF1FB89A, PALE = 0xFFA8F5D8, FOAM = 0xFFEFFFF6, IVORY = 0xFF9CC8B8, VENOM = 0xFFDCF62A;

    @Override String[] pages() { return PAGES; }

    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        wet = t;
        switch (spell) {
            case 0 -> spear(m, t, dur, len, p);
            case 1 -> push(m, t, dur, len);
            case 2 -> wall(m, t, dur, len);
            case 3 -> grasp(m, t, dur, len);
            case 5 -> surge(m, t, dur, len, p);
            case 8 -> serpent(m, t, dur, len, p);
            case 10 -> lash(m, t, dur, len, p);
            case 11 -> chains(m, t, dur, len);
            case 12 -> ambush(m, t, dur, len);
            default -> { return false; }
        }
        return true;
    }

    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        wet = t;
        switch (spell) {
            case 3 -> lung(m, t, dur, r);
            case 4 -> mist(m, t, dur, r);
            case 7 -> whirlpool(m, t, dur, r);
            case 8 -> sphere(m, t, dur, r);
            case 9 -> lotus(m, t, dur, r);
            case 13 -> deluge(m, t, dur, r);
            case 14 -> pressure(m, t, dur, r);
            default -> { return false; }
        }
        return true;
    }

    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        wet = t;
        switch (spell) {
            case 0 -> geyser(m, t, dur, p);
            case 5 -> coil(m, t, dur, p);
            case 6 -> ward(m, t, dur, p);
            case 8 -> bite(m, t, dur, p);
            case 9 -> rebirth(m, t, dur, p);
            default -> { return false; }
        }
        return true;
    }

    // ------------------------------------------------------------------ shared parts
    private static float wet;   // the running time of this drawing, for the ripples
    /** A rope of water through the first n points: deep body, sky at the glancing sides, hard glints, ripples and foam that run along it. */
    private static void rope(MagicMesh m, int n, int sides, float left) {
        if (left < 0.04f) return; float px = 0.31f, py = 0.2f, pz = 0.93f; sides = m.some(sides, 4);
        for (int i = 0; i < n; i++) {
            int a = Math.max(0, i - 1), b = Math.min(n - 1, i + 1); float dx = X[b] - X[a], dy = Y[b] - Y[a], dz = Z[b] - Z[a], l = Math.max(1e-5f, len(dx, dy, dz)); dx /= l; dy /= l; dz /= l;
            float k = px * dx + py * dy + pz * dz; px -= k * dx; py -= k * dy; pz -= k * dz; l = Math.max(1e-5f, len(px, py, pz)); px /= l; py /= l; pz /= l; float qx = dy * pz - dz * py, qy = dz * px - dx * pz, qz = dx * py - dy * px;
            for (int s = 0; s <= sides; s++) { float g = TAU * s / sides, c = cos(g), e = sin(g), nx = px * c + qx * e, ny = py * c + qy * e, nz = pz * c + qz * e, x = X[i] + nx * W[i], y = Y[i] + ny * W[i], z = Z[i] + nz * W[i]; m.node(x, y, z, 0.4f, 0.4f, alpha(water(m, x, y, z, nx, ny, nz, i * 1.9f + (s % sides) * 1.3f), left)); }
        }
        m.net(MOON, false, sides + 1);
    }
    private static int water(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float along) {
        float ex = m.eye(0) - x, ey = m.eye(1) - y, ez = m.eye(2) - z, edge = 1 - Math.abs(nx * ex + ny * ey + nz * ez) / Math.max(1e-5f, len(ex, ey, ez)), wave = sin(along - wet * 0.55f);
        if (ny > 0.55f && wave > 0.45f) return FOAM;
        int c = blend(DEEP, BODY, clamp(0.55f + 0.6f * ny));
        if (wave > 0.6f) c = TEAL; else if (wave < -0.75f) c = BLACK;
        c = blend(c, PALE, clamp((edge - 0.5f) * 1.8f));
        FlowWet.dye(c, c, FOAM); return FlowWet.wet(m, x, y, z, nx, ny, nz, 1);
    }
    /** A line of pale light along the same points (before {@link #rope}, which keeps X, Y, Z). */
    private static void gleam(MagicMesh m, int n, float up, float half, float scroll, int color, float left) {
        for (int i = 0; i < n; i++) m.point(X[i], Y[i] + W[i] * up, Z[i], half * sin(PI * (i + 0.5f) / n), alpha(color, left));
        m.ribbon(RIBBON, true, 1.5f, scroll);
    }
    private static void fang(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float half) { thorn(m, x, y, z, dx, dy, dz, half, IVORY, FOAM); }
    private static void barb(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float half) { thorn(m, x, y, z, dx, dy, dz, half, BLACK, BODY); }
    private static void splash(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float reach, float high, float e, int teeth, float left) {
        FlowWet.dye(DEEP, 0xFF1A8A80, FOAM); FlowWet.crown(m, x, y, z, nx, ny, nz, reach, high, e, teeth, teeth, left);
    }
    private static void drop(MagicMesh m, float x, float y, float z, float vx, float vy, float vz, float r, float t, int i, float left) {
        FlowWet.dye(DEEP, 0xFF1A8A80, FOAM); FlowWet.glob(m, x, y, z, vx, vy, vz, r, 0.7f, t, i, 7, left);
    }
    /** A bubble that is mostly air: a black skin, a pale glint. */
    private static void bubble(MagicMesh m, float x, float y, float z, float r, float left) {
        if (left < 0.05f || r < 0.02f) return;
        m.orb(MOON, false, x, y, z, r, 0, alpha(BLACK, 0.85f * left), RIM, 7);
        m.sprite(SOFT, true, x, y + r * 0.45f, z, r * 0.6f, 0, alpha(PALE, 0.9f * left));
    }
    /** A flat ring on the ground: black, with a teal thread inside it. */
    private static void rim(MagicMesh m, float x, float y, float z, float r, float wide, float left) {
        if (left < 0.04f || r < 0.05f) return;
        for (int k = 0; k < 2; k++) {
            float a = k == 0 ? r - wide : r - wide * 1.9f, b = k == 0 ? r : r - wide * 1.25f; int tc = k == 0 ? BLACK : TEAL; int n = m.some(36, 16);
            for (int i = 0; i <= n; i++) { float g = TAU * i / n, cs = cos(g), sn = sin(g); int c = alpha(k == 1 && sin(g * 9 + wet * 0.3f) > 0.35f ? FOAM : tc, left); m.node(x + cs * a, y + 0.02f * k, z + sn * a, 0.4f, 0.4f, c); m.node(x + cs * b, y + 0.02f * k, z + sn * b, 0.4f, 0.4f, c); }
            m.net(MOON, false, 2);
        }
    }
    /** A pool of black water with a ragged edge and teal eddies. */
    private static void pool(MagicMesh m, float x, float y, float z, float r, float t, float left) {
        if (left < 0.04f || r < 0.05f) return;
        int n = m.some(30, 14);
        for (int k = 0; k <= 7; k++) for (int i = 0; i <= n; i++) {
            float g = TAU * (i % n) / n, q = r * (k / 7f) * (1 + (k >= 6 ? 0.13f * sin(g * 7 + t * 0.2f) + 0.07f * sin(g * 13 - t * 0.3f) : 0)), wave = sin(k * 2.1f - t * 0.45f + sin(g * 3) * 0.9f);
            int c = k == 7 ? BLACK : k == 6 ? (sin(g * 8 + t * 0.25f) > 0.2f ? FOAM : TEAL) : wave > 0.8f ? PALE : wave > 0.3f ? TEAL : wave > -0.4f ? BODY : DEEP;
            m.node(x + cos(g) * q, y, z + sin(g) * q, 0.4f, 0.4f, alpha(c, left));
        }
        m.net(MOON, false, n + 1);
    }
    /** An eye of the deep facing n: black lids that part, a venom iris and a slit. */
    private static void eye(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float w, float open) {
        if (open <= 0.02f || w < 0.02f) return;
        axes(nx, ny, nz);
        float ax = F[3], ay = F[4], az = F[5], ux = F[6], uy = F[7], uz = F[8], fx = F[0], fy = F[1], fz = F[2];
        if (uy < 0) { ax = -ax; ay = -ay; az = -az; ux = -ux; uy = -uy; uz = -uz; }
        for (int layer = 0; layer < 3; layer++) {
            float wide = w * (layer == 0 ? 1.35f : layer == 1 ? 1 : 0.14f), high = w * (layer == 0 ? 0.74f : 0.5f) * open, out = w * 0.05f * layer, tilt = 0.22f;
            int c = layer == 1 ? VENOM : BLACK, n = 6;
            for (int i = 0; i <= n; i++) {
                float f = i * 2f / n - 1, h = layer == 2 ? high * (1 - Math.abs(f) * 0.6f) : high * (1 - f * f) + 0.02f * w, s = f * wide, lift = tilt * Math.abs(s) * (layer == 2 ? 0 : 1);
                m.node(x + ax * s + ux * (lift + h) + fx * out, y + ay * s + uy * (lift + h) + fy * out, z + az * s + uz * (lift + h) + fz * out, 0.4f, 0.4f, c);
                m.node(x + ax * s + ux * (lift - h) + fx * out, y + ay * s + uy * (lift - h) + fy * out, z + az * s + uz * (lift - h) + fz * out, 0.4f, 0.4f, c);
            }
            m.net(MOON, false, 2);
        }
        m.sprite(SOFT, true, x + fx * w * 0.4f, y + fy * w * 0.4f, z + fz * w * 0.4f, w * 1.3f * open, 0, alpha(VENOM, 0.28f));
    }
    /** An eye that turns to whoever looks. */
    private static void watch(MagicMesh m, float x, float y, float z, float w, float open) { eye(m, x, y, z, m.eye(0) - x, m.eye(1) - y, m.eye(2) - z, w, open); }
    /** A figure whose front looks along d. */
    private static void look(MagicMesh m, PaintFigure f, float x, float y, float z, float size, float dx, float dy, float dz) {
        f.draw(m, x, y, z, size, (float) Math.atan2(dx, dz), -(float) Math.atan2(dy, Math.sqrt(dx * dx + dz * dz)), -99, 99, 0.1f, 0xFFFFFFFF);
    }

    // ------------------------------------------------------------------ Demon Tide Strike: a barbed spear of black water, its wake flung out as two wings
    private void spear(MagicMesh m, float t, float dur, float len, float p) {
        float a = 1 - smooth((t - dur + 4) / 4), head = Math.min(len, 2.2f + 1.6f * t), s = 0.095f * p * smooth(0.35f + t / 3), back = Math.max(0.4f, head - 7.5f);
        splash(m, 1.9f, -1.45f, 0, 0, 1, 0, 1.8f * p, 1.1f, (t + 0.6f) / 9, 8, 1);
        PaintFigure.rest(); look(m, SPEAR, head - 2.0f, 0, 0, s * a, 1, 0, 0);
        watch(m, head - 2.6f, 0.8f * p, 0, 0.26f * p, smooth((t - 2) / 3) * a);
        for (int k = 0; k < 2; k++) {                          // the shaft: two strands wound round each other
            int n = 14;
            for (int i = 0; i < n; i++) { float f = i / (n - 1f), x = mix(back, head - 2.2f, f), g = x * 1.7f - t * 1.1f + k * PI, q = 0.34f * p * (1.3f - f);
                X[i] = x; Y[i] = sin(g) * q; Z[i] = cos(g) * q; W[i] = (0.04f + 0.16f * f) * p * a; }
            gleam(m, n, 1.1f, 0.05f, -t * 0.1f, TEAL, a); rope(m, n, 7, a);
        }
        for (int s2 = -1; s2 <= 1; s2 += 2) for (int k = 0; k < 4; k++) {          // the wake: hooked crests that peel off to both sides, each bigger than the one before, and stay
            float x = 2.0f + (len - 4) * (3 - k) / 4f, born = (x - 2.2f) / 1.6f, grow = ease((t - born) / 4) * a;
            if (x > head - 0.8f || grow < 0.05f) continue;
            float big = (0.8f + 0.22f * k) * p, out = 0.55f + (0.9f + 0.22f * k) * p * ease((t - born) / 7);
            for (int i = 0; i < 9; i++) { float f = i / 8f; X[i] = x + 0.9f * big - 1.65f * big * f * (1 - f) - 1.3f * big * f; Y[i] = -0.85f + big * grow * 1.85f * sin(f * PI * 0.8f); Z[i] = s2 * (out + big * (0.1f * f + 1.15f * f * f)); W[i] = 0.3f * (1 - f * 0.8f) * big * grow; }
            for (int r = 0; r < 3; r++) for (int i = 0; i < 9; i++) { float f = i / 8f;      // hollow under the hook, so it reads as a breaking wave
                m.node(X[i], r == 0 ? -0.9f : r == 1 ? mix(-0.9f, Y[i], 0.5f) : Y[i], r == 2 ? Z[i] : s2 * (out + big * (r == 0 ? 0.15f * f : 0.3f * f)), 0.4f, 0.4f, alpha(r == 0 ? BLACK : r == 1 ? (i % 2 == 0 ? TEAL : BODY) : i % 3 == 0 ? FOAM : PALE, grow)); }
            m.net(MOON, false, 9);
            for (int i = 5; i < 9; i += 1) fang(m, X[i], Y[i] - W[i] * 0.6f, Z[i], 0.12f * grow, -0.45f * big * grow, 0, 0.09f * big * grow);
            gleam(m, 9, 1.0f, 0.13f * big, -t * 0.1f, FOAM, grow); rope(m, 9, 6, grow);
        }
        for (int i = 0, n = m.some(14, 6); i < n; i++) { float k = frac(t * 0.09f + rnd(i, 3)), x = head - 1.5f - k * 5, g = rnd(i, 4) * TAU, q = 0.5f + 1.2f * k;
            if (x > 1) drop(m, x, sin(g) * q, cos(g) * q, 1, 0, 0, 0.09f * p * (1 - k), t, i, a); }
        m.light(head, 0, 0, 1.3f * p, TEAL, 0.6f * a);
    }

    /** Where the strike ends: three horns of water burst up, the middle one looking back at you. */
    private void geyser(MagicMesh m, float t, float dur, float p) {
        float g = ease(t / 6), a = 1 - smooth((t - dur + 6) / 6);
        pool(m, 0, -0.97f, 0, 2.6f * p * g, t, a);
        rim(m, 0, -0.94f, 0, 3.2f * p * g, 0.3f, a);
        splash(m, 0, -0.95f, 0, 0, 1, 0, 2.6f * p, 2.2f * p, t / (dur * 0.9f), 9, a);
        for (int k = 0; k < 3; k++) {
            float side = k == 0 ? 0 : k == 1 ? 1 : -1, high = (k == 0 ? 5.0f : 3.4f) * p * g * (1 - 0.3f * smooth((t - 12) / 8)), thick = (k == 0 ? 0.6f : 0.42f) * p * a;
            int n = 10;
            for (int i = 0; i < n; i++) { float f = i / (n - 1f); X[i] = 0.35f * side * sin(f * 3 + t * 0.2f) * p; Y[i] = -1 + high * f; Z[i] = side * p * (0.6f + 2.4f * f * f) * g + 0.1f * sin(f * 8 - t); W[i] = thick * (1.1f - 0.9f * f); }
            float tx = X[n - 1], ty = Y[n - 1], tz = Z[n - 1], lean = tz - Z[n - 2];
            gleam(m, n, 1.0f, 0.12f * p, -t * 0.12f, PALE, a * 0.9f);
            for (int i = 2; i < n - 2; i += 2) barb(m, X[i], Y[i], Z[i] + (k == 2 ? -W[i] : W[i]) * 0.8f, 0, 0.55f * p * a, (k == 2 ? -0.4f : 0.4f) * p * a, 0.13f * p * a);
            rope(m, n, 8, a);
            fang(m, tx, ty - 0.1f, tz, 0, 0.95f * p * g, lean * 1.5f, 0.2f * p * a);
            for (int q = -1; q <= 1; q += 2) barb(m, tx, ty - 0.2f, tz, 0, 0.3f * p * g, q * 0.75f * p * g, 0.15f * p * a);
        }
        watch(m, -0.55f * p, 0.55f * p, 0, 0.5f * p, span(t, 4, 7, dur - 7, dur - 3));
        m.wave(0, -0.9f, 0, 0, 1, 0, 2.8f * p, t / dur, alpha(TEAL, a));
        sparks(m, 0, 0, 0, 3 * p, t / 14, m.some(16, 6), 7, FOAM, TEAL);
    }

    // ------------------------------------------------------------------ Tidal Push: the water rears up into a great mouth and rolls forward in a fan
    private void push(MagicMesh m, float t, float dur, float len) {
        float a = 1 - smooth((t - dur + 6) / 6), run = 2.2f + (len - 2.2f) * ease(t / (dur * 0.62f)), up = smooth(t / 4) * (1 - 0.65f * smooth((t - dur + 9) / 9)), high = 2.45f * up, half = 0.82f, floor = -1.55f;
        int cols = m.some(22, 10);
        for (int r = 0; r < 7; r++) for (int i = 0; i <= cols; i++) {
            float f = i / (float) cols * 2 - 1, g = f * half, side = 1 - 0.45f * f * f * f * f, wob = 0.12f * sin(f * 9 + t * 0.8f);
            float[] o = CURL;
            float h = o[r * 2] * high * side * (1 + wob), q = run + o[r * 2 + 1] * (1 + 0.25f * wob);
            m.node(cos(g) * q, floor + h, sin(g) * q, 0.4f, 0.4f, alpha(r == 0 ? BLACK : r == 6 ? FOAM : sin(f * 14 + r * 2.2f - t * 0.8f) > 0.62f ? (r > 3 ? FOAM : TEAL) : r == 1 ? DEEP : r == 5 ? TEAL : BODY, a));
        }
        m.net(MOON, false, cols + 1);
        for (int i = 0; i <= 24; i++) { float f = i / 12f - 1, g = f * half, side = 1 - 0.45f * f * f * f * f, q = run + CURL[9]; X[i] = cos(g) * q; Y[i] = floor + CURL[8] * high * side * (1 + 0.12f * sin(f * 9 + t * 0.8f)) + 0.1f; Z[i] = sin(g) * q; W[i] = 0.09f * a * up * (i % 3 == 0 ? 1.7f : 0.8f); }
        for (int i = 0; i <= 24; i++) m.point(X[i], Y[i], Z[i], W[i], alpha(FOAM, a));
        m.ribbon(RIBBON, false, 3, -t * 0.1f);
        for (int i = 0, n = m.some(13, 7); i < n; i++) {        // the lip is an upper jaw, the foot a lower one
            float f = (i + 0.5f) / n * 2 - 1, g = f * half, side = 1 - 0.45f * f * f * f * f, h = CURL[12] * high * side * (1 + 0.12f * sin(f * 9 + t * 0.8f)), q = run + CURL[13], big = i % 2 == 0 ? 1 : 0.6f;
            fang(m, cos(g) * q, floor + h + 0.04f, sin(g) * q, cos(g) * 0.15f, -0.85f * up * big * a, sin(g) * 0.15f, 0.15f * a * up);
            fang(m, cos(g) * (run + 1.35f), floor, sin(g) * (run + 1.35f), -cos(g) * 0.1f, 0.62f * up * big * a, -sin(g) * 0.1f, 0.13f * a * up);
        }
        for (int s = -1; s <= 1; s += 2) {                       // two eyes on the back of the wave, and its horns
            float g = s * 0.3f, q = run - 0.45f, x = cos(g) * q, z = sin(g) * q;
            eye(m, x, floor + high * 0.66f, z, -1, 0.15f, 0, 0.52f * up, smooth((t - 3) / 3) * a);
            barb(m, cos(s * 0.55f) * run, floor + high * 0.95f, sin(s * 0.55f) * run, -0.5f * up, 1.25f * up * a, s * 0.55f * up, 0.24f * up * a);
        }
        rim(m, 0, floor + 0.03f, 0, Math.min(run, 2.2f + t), 0.25f, span(t, 0, 2, 6, 12));
        for (int i = 0, n = m.some(18, 8); i < n; i++) { float g = (rnd(i, 1) * 2 - 1) * half, k = frac(t * 0.07f + rnd(i, 2)), q = run + 0.3f + 1.6f * k;
            drop(m, cos(g) * q, floor + high * (0.6f + 0.7f * sin(PI * k)) * (0.6f + 0.4f * rnd(i, 5)), sin(g) * q, cos(g), 0.5f - k, sin(g), 0.1f * (1 - k) * up, t, i, a); }
    }
    /** The profile of the wave from foot to lip: height as part of the whole, and how far in front of the foot. */
    private static final float[] CURL = {0, -0.9f, 0.18f, -0.5f, 0.45f, -0.25f, 0.75f, -0.15f, 0.97f, 0.15f, 1f, 0.6f, 0.78f, 1.05f};

    // ------------------------------------------------------------------ Dark Tide Wave: a tall flat wall with a demon's face runs down a narrow lane
    private void wall(MagicMesh m, float t, float dur, float len) {
        float a = 1 - smooth((t - dur + 7) / 7), x = 2.2f + (len - 2.2f) * clamp(t / (dur * 0.62f)), up = ease(t / 5) * (1 - 0.8f * smooth((t - dur + 9) / 9)), floor = -1.55f, high = 3.3f * up, w = 1.9f;
        int cols = m.some(10, 6);
        for (int layer = 0; layer < 2; layer++) {
            for (int r = 0; r < 5; r++) for (int i = 0; i <= cols; i++) {
                float f = i / (float) cols * 2 - 1, jag = r == 4 ? (i % 2 == 0 ? 0.32f : -0.08f) : 0, h = high * (r / 4f) + jag * up + (r > 0 ? 0.06f * sin(i * 2 + t + r) : 0);
                float bow = layer == 0 ? 0 : 0.5f - 0.3f * r / 4f;
                m.node(x + bow + 0.22f * f * f * -1, floor + h, f * (w + 0.07f * r), 0.4f, 0.4f, alpha(r == 4 ? (i % 2 == 0 ? FOAM : PALE) : r == 0 || i == 0 || i == cols ? BLACK : sin(i * 1.7f + r * 2.3f - t * 0.7f) > 0.55f ? (r == 3 ? PALE : TEAL) : r == 3 ? BODY : DEEP, a));
            }
            m.net(MOON, false, cols + 1);
        }
        float open = smooth((t - 3) / 3) * a;
        for (int s = -1; s <= 1; s += 2) {                       // the face looks back at its master and forward at the prey
            eye(m, x - 0.34f, floor + high * 0.7f, s * 1.05f, -1, 0, 0, 0.55f * up, open);
            barb(m, x, floor + high * 0.98f, s * w, -0.55f * up, 1.3f * up * a, s * 0.8f * up, 0.3f * up * a);
            barb(m, x, floor + high * 0.55f, s * (w + 0.1f), -0.3f * up, 0.45f * up * a, s * 0.85f * up, 0.2f * up * a);
        }
        for (int i = 0; i < 7; i++) {                             // its mouth: two rows of teeth that do not meet
            float z = (i - 3) * 0.42f, y = floor + high * 0.33f + 0.05f * (i - 3) * (i - 3) * up;
            fang(m, x - 0.36f, y + 0.22f * up, z, -0.05f, -0.34f * up * a, 0, 0.15f * a);
            if (i < 6) fang(m, x - 0.36f, y - 0.3f * up, z + 0.21f, -0.05f, 0.3f * up * a, 0, 0.11f * a);
        }
        int n = m.some(14, 8);
        for (int r = 0; r < 5; r++) for (int i = 0; i < n; i++) {                  // the flood it leaves in the lane
            float f = i / (n - 1f), xx = mix(1.6f, x, f), z = (r - 2) * 0.72f * (0.75f + 0.3f * f);
            m.node(xx, floor + 0.04f + (r == 2 ? 0.08f : r % 4 == 0 ? 0.0f : 0.05f) + 0.07f * sin(xx * 2.4f - t * 0.9f + r), z, 0.4f, 0.4f, alpha(r % 4 == 0 ? BLACK : r == 2 ? (sin(xx * 1.9f - t) > 0.3f ? BODY : DEEP) : DEEP, a * smooth(f * 4)));
        }
        m.net(MOON, false, n);
        for (int s = -1; s <= 1; s += 2) {                        // and the rails of water at its sides
            for (int i = 0; i < 12; i++) { float f = i / 11f, xx = mix(1.8f, x, f); X[i] = xx; Y[i] = floor + (0.1f + 0.55f * f * f) * up + 0.12f * sin(xx * 2 - t + s); Z[i] = s * (w + 0.05f) * (0.8f + 0.2f * f); W[i] = (0.05f + 0.19f * f) * a * up; }
            gleam(m, 12, 1, 0.06f, -t * 0.15f, PALE, a * up); rope(m, 12, 7, a * up);
            for (int i = 1; i < 5; i++) { float xx = mix(1.8f, x, i / 5f); barb(m, xx, floor + 0.2f * up, s * w * (0.85f + i * 0.03f), -0.35f * a, 0.75f * up * a, s * 0.25f * a, 0.13f * a); }
        }
        splash(m, x + 0.6f, floor, 0, 0, 1, 0, 1.5f, 1.4f, (t - dur * 0.6f) / (dur * 0.38f), 8, 1);
    }

    // ------------------------------------------------------------------ Drowning Grasp: a clawed hand of the deep reaches out, then the lungs fill
    private void grasp(MagicMesh m, float t, float dur, float len) {
        float a = 1 - smooth((t - dur + 3) / 3), k = ease(t / (dur * 0.75f)), close = smooth((t - dur * 0.6f) / 4);
        for (int s = -1; s <= 1; s += 2) {
            float x = mix(1.8f, len - 0.9f, k), out = 2.5f * sin(PI * clamp(k * 0.82f + 0.12f)), z = s * (out + 0.55f * k), y = 0.3f * sin(PI * k) - 0.1f;
            claw(m, x, y, z, 0.1f * smooth(0.3f + t / 4) * a, PI / 2 + s * (0.55f * cos(PI * k) + 0.25f * close), -0.65f * (1 - close), 0.1f + 0.9f * close, t + s);
            int n = 13;
            for (int i = 0; i < n; i++) { float f = i / (n - 1f), q = k * f; X[i] = mix(0.7f, x - 1.3f, f); Y[i] = -0.45f + (y + 0.45f) * f + 0.2f * sin(f * 9 - t + s) * (1 - f); Z[i] = s * ((2.5f * sin(PI * clamp(q * 0.82f + 0.12f)) + 0.55f * q) * smooth(f * 2) + 0.55f * (1 - smooth(f * 2))) + 0.14f * cos(f * 11 - t * 1.3f); W[i] = (0.07f + 0.2f * f) * a; }
            gleam(m, n, 1, 0.07f, -t * 0.1f, TEAL, a); rope(m, n, 7, a);
            for (int i = 0, c = m.some(5, 3); i < c; i++) { float f = frac(rnd(i, 1 + s) + t * 0.05f); bubble(m, mix(0.8f, x, f), y + 0.5f + 0.8f * frac(t * 0.08f + rnd(i, 2)), z * f + (rnd(i, 3) - 0.5f), 0.1f + 0.1f * rnd(i, 4), a); }
        }
    }
    private static void claw(MagicMesh m, float x, float y, float z, float size, float yaw, float tip, float curl, float t) {
        PaintFigure.rest();
        for (int i = 0; i < 4; i++) { PaintFigure.bend(1 + i * 2, curl * 0.55f + 0.08f * sin(t * 0.8f + i), (i - 1.5f) * 0.16f * (1.2f - curl), 0); PaintFigure.bend(2 + i * 2, curl * 0.8f, 0, 0); }
        PaintFigure.bend(9, curl * 0.3f, curl * 0.5f, 0); PaintFigure.bend(10, curl * 0.4f, curl * 0.4f, 0);
        CLAW.draw(m, x, y, z, size, yaw, tip, -99, 99, 0.1f, 0xFFFFFFFF); PaintFigure.rest();
    }
    /** Round the victim: two claws rise from a black pool and a sphere of water closes over its head; the air leaves in bubbles. */
    private void lung(MagicMesh m, float t, float dur, float r) {
        float a = 1 - smooth((t - dur + 8) / 8), g = ease(t / 8), beat = frac(t / 10), squeeze = 1 - 0.13f * sin(PI * clamp(beat * 2.2f)), R = 0.92f * r * squeeze * g, cy = 1.5f;
        pool(m, 0, 0.03f, 0, 1.15f * r * g, t, a);
        rim(m, 0, 0.05f, 0, 1.3f * r * g, 0.12f * r, a);
        for (int s = -1; s <= 1; s += 2) claw(m, -0.9f * s * r * squeeze, 0.3f + 0.95f * g - 0.1f * (squeeze - 1), s * 1.65f * r * squeeze, 0.055f * r * a, s > 0 ? 2.53f : -0.61f, -0.95f - 0.25f * (1 - squeeze), 0.45f + 1.5f * (1 - squeeze), t);
        if (g * a > 0.05f) {                                        // a thin skin, so that the one inside is seen: black outline, three bands that turn
            m.shell(MOON, false, 0, cy, 0, R, t * 0.02f, alpha(BLACK, 0.95f * a), RIM);
            m.shell(SMOKE, false, 0, cy, 0, R * 0.96f, -t * 0.03f, alpha(TEAL, 0.7f * a), RIM);
            hoop(m, 0, cy, 0, 0.3f * sin(t * 0.07f), 1, 0.3f * cos(t * 0.07f), R, 0.05f, 0.03f, t * 0.1f, 28, BLACK, BODY, a);
            hoop(m, 0, cy, 0, cos(t * 0.11f), 0.35f, sin(t * 0.11f), R * 1.02f, 0.04f, 0.025f, 0, 28, BLACK, TEAL, a);
            for (int i = 0; i < 6; i++) { float q = i * TAU / 6 + t * 0.05f; barb(m, cos(q) * R, cy, sin(q) * R, cos(q) * 0.45f * r * g, 0.12f * sin(q * 3), sin(q) * 0.45f * r * g, 0.1f * r * a); }
        }
        watch(m, 0, cy + R + 0.65f, 0, 0.48f * r, span(t, 5, 10, dur - 10, dur - 3));
        for (int i = 0, n = m.some(14, 7); i < n; i++) { float k = frac(t * 0.045f + i / (float) n), q = i * 2.4f, o = 0.25f + 0.55f * rnd(i, 2) + 0.4f * k; bubble(m, cos(q) * o, cy + 0.2f + 2.2f * k, sin(q) * o, (0.08f + 0.09f * rnd(i, 3)) * r / 1.6f * (1 - 0.4f * k), a * g * (1 - k)); }
        splash(m, 0, 0.05f, 0, 0, 1, 0, 1.5f * r, 1.0f, t / 16, 9, 1);
    }

    // ------------------------------------------------------------------ Healing Mist: a low teal fog rolls out, small horned lanterns rise in it with their eyes shut
    private void mist(MagicMesh m, float t, float dur, float r) {
        float a = 1 - smooth((t - dur + 14) / 14), g = ease(t / 22);
        rim(m, 0, 0.04f, 0, r * g, 0.22f, a);
        m.wave(0, 0.25f, 0, 0, 1, 0, r, t / 30, alpha(TEAL, a));
        for (int i = 0, n = m.some(34, 14); i < n; i++) {
            float q = i * 2.39996f + t * 0.008f * (i % 2 * 2 - 1), o = (1.9f + (r - 2.4f) * (float) Math.sqrt((i + 0.5f) / n)) * g, s = 0.75f + 0.55f * rnd(i, 1);
            FlowSoft.puff(m, cos(q) * o, 0.35f + 0.25f * rnd(i, 2) + 0.12f * sin(t * 0.1f + i), sin(q) * o, s * g * a, i % 3 == 0 ? 0xFF0E5C5E : 0xFF1F9C88, i % 4 == 0 ? 0xFFE6FFF4 : 0xFF8FE8CC, 0.75f * a, i, t);
        }
        for (int i = 0; i < 7; i++) {
            float q = i * TAU / 7 + 0.45f + t * 0.006f, o = (i % 2 == 0 ? 0.56f * r : 0.82f * r), rise = smooth((t - i * 2.5f) / 20), y = 0.3f + rise * (1.5f + 0.9f * rnd(i, 3)) + 0.18f * sin(t * 0.14f + i * 2), x = cos(q) * o, z = sin(q) * o, s = (0.04f + 0.01f * rnd(i, 4)) * a * smooth((t - i * 2.5f) / 6);
            if (s < 0.005f) continue;
            PaintFigure.rest(); look(m, JELLY, x, y, z, s, m.eye(0) - x, 0, m.eye(2) - z);
            for (int k = 0; k < 4; k++) {
                float dx = (k % 2 * 2 - 1) * 5.5f * s, dz = (k / 2 * 2 - 1) * 5.5f * s;
                for (int j = 0; j < 6; j++) m.point(x + dx + 0.16f * sin(j * 1.3f - t * 0.3f + k) * j / 5f, y - 2 * s - j * 0.2f, z + dz + 0.16f * cos(j * 1.1f - t * 0.25f + k) * j / 5f, 0.075f * (1 - j / 7f) * a, alpha(j < 3 ? BODY : TEAL, a * (1 - j / 7f)));
                m.ribbon(RIBBON, false, 1, 0.5f);
            }
            m.halo(x, y + 0.3f, z, 0.4f, 0.75f, alpha(PALE, 0.45f * a));
        }
        for (int i = 0, n = m.some(26, 10); i < n; i++) { float k = frac(t * 0.03f + rnd(i, 5)), q = i * 2.4f, o = 1.6f + (r - 1.8f) * rnd(i, 6) * g, x = cos(q) * o, z = sin(q) * o, y = 0.2f + 2.8f * k, s = 0.1f * sin(PI * k) * a;
            m.streak(SPARK, true, x - s, y, z, 2 * s, 0, 0, s * 0.4f, PALE, PALE); m.streak(SPARK, true, x, y - s, z, 0, 2 * s, 0, s * 0.4f, PALE, PALE); }
    }

    // ------------------------------------------------------------------ Serpent Surge: the caster is a horned serpent for a moment
    private void surge(MagicMesh m, float t, float dur, float len, float p) {
        float a = 1 - smooth((t - dur + 5) / 5), lead = Math.max(2.4f, len - 1.4f), head = 2.4f + (lead - 2.4f) * ease(t / (dur * 0.6f)), s = 0.085f * p * smooth(0.3f + t / 4) * (1 - smooth((t - dur + 7) / 6));
        float ph = t * 0.8f;
        PaintFigure.rest(); PaintFigure.bend(1, 0.55f + 0.15f * sin(t), 0, 0);
        look(m, SERPENT, head, path(head, ph, 0), path(head, ph, 1), s, 1, 0.12f * cos(head * 1.1f - ph), 0.3f * cos(head * 0.8f - ph));
        PaintFigure.rest();
        int n = m.some(15, 8);
        for (int i = 1; i <= n; i++) {
            float x = head - i * 0.52f, q = 1 - i / (n + 4f);
            if (x < 0.2f) break;
            look(m, SEG, x, path(x, ph, 0), path(x, ph, 1), 0.082f * p * q * smooth(t / 3) * (1 - smooth((t - dur + 4 + (n - i) * 0.55f) / 4)), 1, 0.3f * cos(x * 1.1f - ph) * 0.4f, 0.7f * cos(x * 0.8f - ph) * 0.8f);
        }
        for (int k = -1; k <= 1; k += 2) {                       // the wake: two sheets of water that open behind it
            int c = 12;
            for (int i = 0; i < c; i++) { float f = i / (c - 1f), x = mix(head - 1, 0.3f, f); X[i] = x; Y[i] = -0.35f + 0.75f * sin(PI * f) + 0.15f * sin(x * 2 - t); Z[i] = path(x, ph, 1) + k * (0.6f + 1.7f * sin(PI * 0.72f * f)); W[i] = 0.24f * sin(PI * (0.08f + 0.9f * f)) * a * smooth(t / 3); }
            gleam(m, c, 1, 0.08f, -t * 0.16f, PALE, a); rope(m, c, 7, a);
            for (int i = 2; i < c - 2; i += 2) barb(m, X[i], Y[i], Z[i], -0.5f * a, 0.45f * a, k * 0.35f * a, 0.11f * a);
        }
        splash(m, 2.0f, -1.45f, 0, 0, 1, 0, 1.8f, 1.1f, t / 10, 8, 1);
        for (int i = 0, c = m.some(14, 6); i < c; i++) { float x = head * rnd(i, 1), k = frac(t * 0.07f + rnd(i, 2)); drop(m, x, 0.9f * sin(PI * k) - 0.4f + rnd(i, 3) - 0.5f, (rnd(i, 4) - 0.5f) * 3, 1, 0.5f - k, 0, 0.1f * (1 - k), t, i, a); }
    }
    private static float path(float x, float phase, int axis) { return axis == 0 ? -0.15f + 0.3f * sin(x * 1.1f - phase) : 0.7f * sin(x * 0.8f - phase) * smooth((x - 0.5f) / 2); }
    private void coil(MagicMesh m, float t, float dur, float p) {
        float a = 1 - smooth((t - dur + 7) / 7), g = ease(t / 6), turn = t * 0.32f;
        int n = m.some(17, 9);
        for (int i = 0; i <= n; i++) {
            float f = i / (float) n, q = turn - f * 4.6f, rr = (2.0f + 0.5f * f) * p * (0.7f + 0.3f * g), x = cos(q) * rr, z = sin(q) * rr, y = -0.7f + 0.85f * (1 - f) * g;
            float sz = (i == 0 ? 0.037f : 0.05f * (1 - f * 0.6f)) * p * g * (1 - smooth((t - dur + 9 + f * 3) / 7));
            if (i == 0) { PaintFigure.rest(); PaintFigure.bend(1, 0.6f, 0, 0); look(m, SERPENT, x, y + 0.1f, z, sz, -sin(q), 0.1f, cos(q)); PaintFigure.rest(); }
            else look(m, SEG, x, y, z, sz, -sin(q), 0.12f, cos(q));
        }
        for (int i = 0; i < 16; i++) { float q = turn * 1.4f + PI + i * 0.2f; X[i] = cos(q) * 2.6f * p * g; Y[i] = -0.8f + 0.15f * sin(q * 3); Z[i] = sin(q) * 2.6f * p * g; W[i] = 0.13f * sin(PI * (i + 0.5f) / 16) * p * a; }
        gleam(m, 16, 1, 0.07f, -t * 0.1f, TEAL, a); rope(m, 16, 6, a);
        splash(m, 0, -0.95f, 0, 0, 1, 0, 2.3f * p, 0.6f, t / 18, 9, 1);
        m.wave(0, -0.9f, 0, 0, 1, 0, 2.8f * p, t / 16, alpha(TEAL, a));
    }

    // ------------------------------------------------------------------ Abyssal Ward: the pressure closes as a ribbed shell, then four horned plates keep watch
    private void ward(MagicMesh m, float t, float dur, float p) {
        float a = 1 - smooth((t - dur + 20) / 20), shut = smooth(t / 11), fall = smooth((t - 15) / 10);
        float ribs = (1 - fall) * smooth(t / 2);
        if (ribs > 0.04f) for (int k = 0; k < 7; k++) {
            float q = k * TAU / 7 + 0.2f;
            for (int i = 0; i < 11; i++) { float f = i / 10f * shut * (1 - fall * 0.9f), g = f * 1.4f; X[i] = cos(q) * 1.75f * p * cos(g); Y[i] = -0.95f + 2.7f * p * sin(g); Z[i] = sin(q) * 1.75f * p * cos(g); W[i] = 0.17f * p * (1 - 0.75f * i / 10f) * ribs; }
            float tx = X[10], ty = Y[10], tz = Z[10];
            rope(m, 11, 6, ribs);
            fang(m, tx, ty, tz, -cos(q) * 0.3f * ribs, -0.1f, -sin(q) * 0.3f * ribs, 0.1f * ribs);
        }
        float set = smooth((t - 9) / 8);
        for (int k = 0; k < 4; k++) {
            float q = k * TAU / 4 + 0.4f + t * 0.045f + 1.6f * (1 - ease(t / 20)), o = (1.95f + 0.06f * sin(t * 0.17f + k)) * p, x = cos(q) * o, z = sin(q) * o, y = -0.32f + 0.08f * sin(t * 0.12f + k * 2);
            PaintFigure.rest(); look(m, PLATE, x, y - 0.6f * (1 - set), z, 0.036f * p * set * a, cos(q), -0.12f, sin(q));
        }
        rim(m, 0, -0.95f, 0, 2.15f * p * ease(t / 8), 0.18f, a);
        for (int k = 0; k < 2; k++) {                             // the pressure itself: two bands that run round at the waist and the knees
            for (int i = 0; i < 22; i++) { float q = (k == 0 ? 1 : -1) * t * 0.14f + k * 2 + i * 0.14f, o = (1.72f - 0.1f * k) * p; X[i] = cos(q) * o; Y[i] = -0.55f + 0.42f * k - 0.1f + 0.13f * sin(q * 2 + t * 0.1f); Z[i] = sin(q) * o; W[i] = 0.085f * sin(PI * (i + 0.5f) / 22) * set * a; }
            gleam(m, 22, 1, 0.05f, -t * 0.08f, TEAL, set * a); rope(m, 22, 5, set * a);
        }
        for (int k = 0; k < 3; k++) {                             // it lashes back: barbed whips that strike out from the ring
            float k2 = frac(t / 26f + k / 3f), out = span(k2, 0, 0.12f, 0.2f, 0.42f) * set * a, q = k * 2.3f + (int) (t / 26f + k / 3f) * 1.9f;
            if (out < 0.03f) continue;
            for (int i = 0; i < 9; i++) { float f = i / 8f, o = 1.6f * p + 1.7f * p * f * out; X[i] = cos(q + 0.3f * f * f) * o; Y[i] = -0.7f + 0.85f * sin(PI * f * 0.8f) * out; Z[i] = sin(q + 0.3f * f * f) * o; W[i] = 0.14f * (1 - 0.8f * f) * p; }
            float tx = X[8], ty = Y[8], tz = Z[8];
            rope(m, 9, 6, out);
            fang(m, tx, ty, tz, cos(q) * 0.5f * out, -0.2f * out, sin(q) * 0.5f * out, 0.11f * out);
        }
        for (int i = 0, n = m.some(7, 4); i < n; i++) { float k = frac(t * 0.025f + rnd(i, 1)), q = i * 2.4f; bubble(m, cos(q) * 1.6f * p, -0.9f + 1.7f * k, sin(q) * 1.6f * p, 0.07f + 0.05f * rnd(i, 2), a * sin(PI * k)); }
        splash(m, 0, -0.95f, 0, 0, 1, 0, 2.0f * p, 0.9f, t / 20, 8, 1);
    }

    // ------------------------------------------------------------------ Abyssal Whirlpool: a funnel of black water with a toothed maw and an eye at the bottom
    private void whirlpool(MagicMesh m, float t, float dur, float r) {
        float a = 1 - smooth((t - dur + 12) / 12), g = ease(t / 14);
        int sec = m.some(40, 20);
        for (int k = 0; k <= 8; k++) for (int i = 0; i <= sec; i++) {
            float f = k / 8f, q = TAU * (i % sec) / sec, o = r * g * (0.2f + 0.8f * f) * (k == 8 ? 1 + 0.06f * sin(q * 9 + t * 0.4f) : 1), y = 0.04f + (k == 7 ? 1.25f : k == 8 ? 0.45f : 1.1f * f * f) * g * a;
            float s = frac((q + t * 0.16f) * 5 / TAU + f * 1.9f);
            int c = k == 0 || k == 8 ? BLACK : s < 0.14f ? (k > 5 ? PALE : TEAL) : s < 0.4f ? BODY : s < 0.7f ? DEEP : BLACK;
            m.node(cos(q) * o, y, sin(q) * o, 0.4f, 0.4f, alpha(c, a));
        }
        m.net(MOON, false, sec + 1);
        for (int k = 0; k < 4; k++) {                             // the arms of the current, raised so that the turning is seen from afar
            for (int i = 0; i < 14; i++) { float f = i / 13f, q = k * TAU / 4 - t * 0.16f - f * 3.4f, o = r * g * (1.04f - 0.78f * f); X[i] = cos(q) * o; Y[i] = 0.3f + 0.9f * sin(PI * f) * g + 0.5f * f; Z[i] = sin(q) * o; W[i] = 0.22f * sin(PI * (0.05f + 0.93f * f)) * a * g; }
            gleam(m, 14, 1, 0.1f, -t * 0.1f, PALE, a); rope(m, 14, 6, a);
        }
        for (int i = 0, n = m.some(10, 6); i < n; i++) { float q = i * TAU / n - t * 0.03f, o = 0.27f * r * g, h = (i % 2 == 0 ? 2.0f : 1.3f) * ease((t - 8) / 8) * a;
            fang(m, cos(q) * o, 0.05f, sin(q) * o, -cos(q) * 0.42f * h, h, -sin(q) * 0.42f * h, 0.2f * a); }
        float open = span(t, 9, 16, dur - 14, dur - 6) * (1 - 0.9f * span(t, 52, 54, 55, 58));
        eye(m, 0, 0.3f, 0, 0.001f, 1, 0.0f, 0.95f * r / 5, open);
        watch(m, 0, 3.7f + 0.15f * sin(t * 0.1f), 0, 1.15f * r / 5, open);
        for (int i = 0; i < 11; i++) {                            // crests torn up at its brim, running round like the backs of something
            float q = i * TAU / 11 - t * 0.09f, h = (2.1f + 0.7f * sin(i * 2.7f + t * 0.2f)) * g * a, c = cos(q), d = sin(q), o = r * g * 0.9f;
            barb(m, c * o, 0.8f * g, d * o, d * 1.1f * a - c * 0.25f, h, -c * 1.1f * a - d * 0.25f, 0.34f * a);
            fang(m, c * o + d * 1.1f * a - c * 0.25f, 0.8f * g + h - 0.05f, d * o - c * 1.1f * a - d * 0.25f, d * 0.45f * a, -0.1f * h, -c * 0.45f * a, 0.09f * a);
        }
        for (int i = 0, n = m.some(16, 8); i < n; i++) { float k = frac(t * 0.022f + rnd(i, 1)), q = i * 2.4f - t * (0.08f + 0.14f * k), o = r * g * (1 - 0.82f * k), y = 0.4f + 0.9f * sin(PI * k) * rnd(i, 2), s = (0.1f + 0.14f * rnd(i, 3)) * smooth((1 - k) * 5) * a;
            if (i % 2 == 0) stone(m, cos(q) * o, y, sin(q) * o, s, t * 0.2f + i, t * 0.13f, 0xFF12181A, 0xFF4A5A58); else drop(m, cos(q) * o, y, sin(q) * o, -sin(q), -0.2f, cos(q), s, t, i, a); }
        splash(m, 0, 0.05f, 0, 0, 1, 0, r * 0.95f, 2.2f, t / 20, 10, 1);
    }

    // ------------------------------------------------------------------ Hydra of Darkneros: the sphere, the necks that leave it, the heads that hunt, the jaws
    private void sphere(MagicMesh m, float t, float dur, float r) {
        float a = 1 - smooth((t - dur + 10) / 10), g = ease(t / 10), cy = 0.5f * r, R = r * g;
        int sec = m.some(24, 14);
        for (int k = 0; k <= 4; k++) for (int i = 0; i <= sec; i++) {   // the bowl of the sphere: walls up to the chest, so the caster looks out over them
            float f = k / 4f, lat = -0.62f + 0.26f * f, q = TAU * (i % sec) / sec, wave = k == 4 ? 0.14f * sin(q * 7 + t * 0.5f) : 0, o = R * cos(lat), y = cy + R * sin(lat) + wave;
            float s = sin(q * 5 - t * 0.25f + k * 1.7f);
            m.node(cos(q) * o, y, sin(q) * o, 0.4f, 0.4f, alpha(k == 4 ? (sin(q * 11 + t * 0.6f) > 0 ? FOAM : TEAL) : s > 0.75f ? PALE : s > 0.1f ? TEAL : s > -0.6f ? BODY : DEEP, a * (k == 4 ? 1 : 0.95f)));
        }
        m.net(MOON, false, sec + 1);
        rim(m, 0, 0.04f, 0, R * 1.2f, 0.2f, a);
        
        for (int k = 0; k < 6; k++) {                             // the rest of the sphere: stubs of the bands that would close over the head, left open so the caster sees
            float q = k * PI / 3 + t * 0.03f;
            for (int i = 0; i < 8; i++) { float lat = -0.38f + 0.55f * i / 7f, o = R * cos(lat) * 0.99f; X[i] = cos(q) * o; Y[i] = cy + R * sin(lat); Z[i] = sin(q) * o; W[i] = 0.06f * (1 - 0.85f * i / 7f) * a; }
            rope(m, 8, 4, a);
        }
        for (int k = 0; k < 4; k++) {
            float q = (k < 2 ? 0.9f : 1.95f) * (k % 2 == 0 ? 1 : -1), grow = ease((t - 4 - k * 2.5f) / 12) * a, sway = 0.28f * sin(t * 0.2f + k * 2);
            if (grow < 0.05f) continue;
            float o0 = R * 0.98f, y0 = cy - R * 0.4f, o1 = o0 + 1.9f * grow, y1 = y0 + (1.5f + 0.8f * (k % 2)) * grow;
            int n = 11;
            for (int i = 0; i < n; i++) { float f = i / (n - 1f), o = mix(o0, o1, f * f * 0.6f + f * 0.4f), y = mix(y0, y1, sin(f * PI / 2)) + 0.4f * sin(f * PI * 2) * grow, aa = q + sway * sin(f * PI) * 1.4f; X[i] = cos(aa) * o; Y[i] = y; Z[i] = sin(aa) * o; }
            for (int i = 0; i < n; i++) W[i] = (0.27f - 0.011f * i) * grow;
            rope(m, n, 7, 1);                                        // a neck of water with a fang of spine on every other joint
            for (int i = 1; i < n - 1; i += 2) fang(m, X[i], Y[i] + W[i] * 0.9f, Z[i], -(X[i + 1] - X[i]) * 0.5f, 0.45f * grow, -(Z[i + 1] - Z[i]) * 0.5f, 0.1f * grow);
            PaintFigure.rest(); float jaw = 0.55f + 0.35f * sin(t * 0.45f + k * 1.9f); PaintFigure.bend(1, jaw, 0, 0); PaintFigure.bend(0, -jaw * 0.25f, 0, 0);
            look(m, HEAD, X[n - 1], Y[n - 1], Z[n - 1], 0.052f * grow, cos(q + sway * 0.4f + 0.5f), -0.2f + 0.15f * sin(t * 0.3f + k), sin(q + sway * 0.4f + 0.5f));
            PaintFigure.rest();
        }
        for (int i = 0, n = m.some(10, 5); i < n / 3; i++) { float k = frac(t * 0.04f + rnd(i, 1)), q = i * 2.4f; bubble(m, cos(q) * R, 0.2f + 2.5f * k, sin(q) * R, 0.09f + 0.08f * rnd(i, 2), a * sin(PI * k)); }
    }
    /** One head that hunts: blind, jaws open, on a long spined neck. */
    private void serpent(MagicMesh m, float t, float dur, float len, float p) {
        float a = 1 - smooth((t - dur + 4) / 4), head = Math.min(len, 2.8f + 1.3f * t), s = 0.085f * p * smooth(0.35f + t / 3) * a, ph = t * 0.55f;
        float jaw = 0.5f + 0.4f * sin(t * 0.9f);
        PaintFigure.rest(); PaintFigure.bend(1, jaw, 0, 0); PaintFigure.bend(0, -jaw * 0.3f, 0, 0);
        look(m, HEAD, head, weave(head, ph, 0), weave(head, ph, 1), s, 1, 0.25f * cos(head * 0.8f - ph), 0.55f * cos(head * 0.62f - ph));
        PaintFigure.rest();
        int n = m.some(8, 5);
        float gap = Math.max(0.6f, Math.min(1.5f, (head - 2.4f) / n));
        for (int i = 0; i < n; i++) {
            float x = head - 0.9f - i * gap, q = 1 - i / (n + 7f);
            if (x < 1.6f) break;
            look(m, SEG, x, weave(x, ph, 0), weave(x, ph, 1), 0.092f * p * q * a * smooth(t / 2), 1, 0.3f * cos(x * 0.8f - ph), 0.6f * cos(x * 0.62f - ph));
        }
        for (int s2 = -1; s2 <= 1; s2 += 2) {
            for (int i = 0; i < 16; i++) { float f = i / 15f, x = mix(0.9f, head - 1.2f, f), q = x * 0.9f - ph * 2 + s2 * PI / 2; X[i] = x; Y[i] = weave(x, ph, 0) + sin(q) * 0.5f * p - 0.2f; Z[i] = weave(x, ph, 1) + s2 * (0.8f + 1.25f * sin(PI * f) + 0.25f * cos(q)) * p; W[i] = 0.2f * sin(PI * (0.1f + 0.85f * f)) * p * a; }
            gleam(m, 16, 1, 0.08f, -t * 0.12f, PALE, a * 0.8f); rope(m, 16, 4, a);
        }
        for (int i = 0, c = m.some(5, 3); i < c; i++) { float k = frac(t * 0.08f + rnd(i, 2)), x = head - 1 - 5 * k; if (x > 1) drop(m, x, weave(x, ph, 0) + (rnd(i, 3) - 0.5f) * 1.6f, weave(x, ph, 1) + (rnd(i, 4) - 0.5f) * 1.6f, 1, 0, 0, 0.11f * (1 - k), t, i, a); }
    }
    private static float weave(float x, float phase, int axis) { float grow = smooth((x - 1) / 4); return axis == 0 ? 0.55f * sin(x * 0.8f - phase) * grow : 1.3f * sin(x * 0.55f - phase) * grow; }
    /** A head lunges in from your right side, gapes, and shuts on the prey. */
    private void bite(MagicMesh m, float t, float dur, float p) {
        float a = 1 - smooth((t - dur + 6) / 6), in = ease(t / 6), shut = smooth((t - 6) / 2.2f), jaw = 1.2f * (1 - shut) + 0.78f, s = 0.105f * p * smooth(0.45f + t / 5) * a;
        float dx = 0.55f, dy = 0.05f, dz = -0.83f, back = (2.5f + 2.6f * (1 - in) + 0.18f * sin(t * 2.6f) * span(t, 8, 9, 12, 16)) * p, hx = -dx * back, hy = 0.32f * p - dy * back, hz = -dz * back;
        pool(m, 0, -0.96f, 0, 2.6f * p * ease(t / 5), t, a);
        PaintFigure.rest(); PaintFigure.bend(1, jaw * 0.55f, 0, 0); PaintFigure.bend(0, -jaw * 0.45f, 0, 0);
        look(m, HEAD, hx, hy, hz, s, dx, dy, dz);
        PaintFigure.rest();
        float px = hx - dx * 0.8f, py = hy - 0.1f, pz = hz - dz * 0.8f;
        for (int i = 0; i < 9; i++) { float f = i / 8f; X[i] = px - dx * 1.6f * p * f; Y[i] = mix(py, -1.1f, f * f); Z[i] = pz - dz * 1.6f * p * f; W[i] = (0.5f - 0.18f * f) * p * a; }
        rope(m, 9, 8, a);                                        // its neck, down into the pool
        for (int i = 0; i < 8; i += 2) fang(m, X[i], Y[i] + W[i] * 0.9f, Z[i], dx * 0.3f * a, 0.65f * a, dz * 0.3f * a, 0.15f * a);
        for (int i = 0; i < 12; i++) { float f = i / 11f, q = f * 5 + t * 0.15f; X[i] = cos(q) * p * (2.3f - 1.0f * f); Y[i] = -0.9f + 1.2f * f * in; Z[i] = sin(q) * p * (2.3f - 1.0f * f); W[i] = 0.2f * (1 - f * 0.8f) * p * a; }
        gleam(m, 12, 1, 0.08f, -t * 0.12f, TEAL, a); rope(m, 12, 5, a);
        splash(m, 0, -0.95f, 0, 0, 1, 0, 2.8f * p, 2.0f * p, t / (dur * 0.85f), 7, a);
        if (t > 6) { sparks(m, 0, 0.5f, 0, 3.6f * p, (t - 6) / 9, m.some(14, 7), 3, FOAM, VENOM); m.wave(0, 0.3f, 0, dx, dy, dz, 3.0f * p, (t - 7) / 9, alpha(PALE, a)); }
        for (int i = 0, n = m.some(10, 5); i < n; i += 2) { float k = clamp((t - 7) / 12), q = i * 2.4f, o = 0.8f + 2.2f * k; drop(m, cos(q) * o, 0.5f + 1.6f * k - 2.6f * k * k + rnd(i, 1), sin(q) * o, cos(q), 1 - 2 * k, sin(q), 0.16f * (1 - k) * smooth((t - 6) / 2), t, i, a); }
    }

    // ------------------------------------------------------------------ Tide Rebirth: the water opens as a great flower and washes the dark out upwards
    private void lotus(MagicMesh m, float t, float dur, float r) {
        float a = 1 - smooth((t - dur + 10) / 10);
        for (int i = 0; i < 2; i++) m.wave(0, 0.08f, 0, 0, 1, 0, r, (t - i * 9) / 26, alpha(PALE, a));
        rim(m, 0, 0.03f, 0, r * ease(t / 10), 0.16f, a);
        for (int ring = 0; ring < 2; ring++) for (int k = 0; k < 8; k++) {
            float q = k * TAU / 8 + ring * PI / 8, open = ease((t - ring * 4 - k * 0.3f) / 16), reach = (ring == 0 ? 1f : 0.72f) * r, c = cos(q), d = sin(q);
            if (open < 0.02f) continue;
            float wide = reach * 0.19f, from = reach * 0.55f;
            int n = 7;
            for (int j = 0; j < 5; j++) for (int i = 0; i < n; i++) {
                float f = i / (n - 1f), side = PETAL[j], breadth = wide * sin(PI * Math.min(0.97f, 0.12f + f * 0.88f)) * open;
                float o = from + (reach - from) * f * (0.55f + 0.45f * open), y = (ring == 0 ? 0.3f : 0.55f) * f * f * (1.6f - 0.6f * open) * open + 0.08f + side * side * 0.14f * open;
                int col = j == 0 || j == 4 ? BLACK : j == 2 ? (f > 0.8f ? FOAM : f > 0.4f ? PALE : TEAL) : f > 0.6f ? TEAL : BODY;
                m.node(c * o - d * side * breadth, y, d * o + c * side * breadth, 0.4f, 0.4f, alpha(col, a));
            }
            m.net(MOON, false, n);
        }
        for (int i = 0, n = m.some(30, 12); i < n; i++) { float k = frac(t * 0.028f + rnd(i, 5)), q = i * 2.4f, o = 1.4f + (r - 1.4f) * rnd(i, 6), x = cos(q) * o, z = sin(q) * o;
            m.streak(SPARK, true, x, 0.2f + 3 * k, z, 0, 0.45f * (1 - k), 0, 0.07f * a * sin(PI * k), alpha(TEAL, 0.4f * a), alpha(FOAM, a)); }
    }
    private static final float[] PETAL = {-1, -0.8f, 0, 0.8f, 1};
    private void rebirth(MagicMesh m, float t, float dur, float p) {
        float a = 1 - smooth((t - dur + 8) / 8), g = ease(t / 16);
        for (int k = 0; k < 2; k++) {                             // two thin streams climb round the body, clear at the top
            int n = 22;
            for (int i = 0; i < n; i++) { float f = i / (n - 1f) * g, q = k * PI + f * 6.5f + t * 0.16f, o = (1.6f + 0.3f * sin(PI * f) - 0.3f * f) * p; X[i] = cos(q) * o; Y[i] = -0.95f + 1.6f * p * f; Z[i] = sin(q) * o; W[i] = 0.05f * p * sin(PI * (0.06f + 0.9f * i / (n - 1f))) * a; }
            for (int i = 0; i < n; i++) { float f = i / (n - 1f); m.point(X[i], Y[i] + W[i] * 0.6f, Z[i], W[i] * 0.75f, alpha(blend(TEAL, FOAM, f), a * f)); }
            m.ribbon(RIBBON, true, 1.5f, -t * 0.1f);
            rope(m, n, 7, a);
        }
        for (int i = 0, n = m.some(18, 8); i < n; i++) {           // what was wrong in the body leaves as black drops
            float k = clamp((t - 3 - rnd(i, 1) * 10) / 18), q = i * 2.4f, o = (1.4f + 2.2f * ease(k)) * p;
            if (k > 0 && k < 1) drop(m, cos(q) * o, -0.6f + 2.4f * k + 0.6f * rnd(i, 2), sin(q) * o, cos(q), 1, sin(q), 0.09f * (1 - k) * p, t, i, a);
        }
        float crown = span(t, 12, 18, dur - 8, dur);
        hoop(m, 0, 2.15f * p, 0, 0, 1, 0, 0.9f * p * ease((t - 12) / 8), 0.07f, 0.06f, t * 0.1f, 24, BODY, PALE, crown);
        for (int i = 0; i < 8; i++) { float q = i * TAU / 8 + t * 0.05f, o = 0.9f * p * ease((t - 12) / 8); fang(m, cos(q) * o, 2.15f * p, sin(q) * o, cos(q) * 0.15f, (i % 2 == 0 ? 0.65f : 0.35f) * crown, sin(q) * 0.15f, 0.09f * crown); }
        m.light(0, 2.15f * p, 0, 1.2f * p, TEAL, 0.5f * crown);
        for (int i = 0; i < 2; i++) m.wave(0, -0.9f, 0, 0, 1, 0, 2.6f * p, (t - i * 7) / 18, alpha(PALE, a));
        splash(m, 0, -0.95f, 0, 0, 1, 0, 1.2f * p, 0.35f, t / 18, 8, 1);
        sparks(m, 0, 1.2f, 0, 2.4f * p, (t - 18) / 16, m.some(20, 8), 4, FOAM, TEAL);
    }

    // ------------------------------------------------------------------ Brine Lash: a barbed whip swung from the shoulder that cracks at its end
    private void lash(MagicMesh m, float t, float dur, float len, float p) {
        float a = 1 - smooth((t - dur + 6) / 6), out = ease((t - 2) / 7), wind = 1 - smooth((t - 4) / 6), reach = 2.4f + (len - 2.4f) * out;
        int n = 24;
        for (int i = 0; i < n; i++) {
            float f = i / (n - 1f);
            X[i] = 0.5f + (reach - 0.5f) * f - 1.2f * wind * sin(PI * f) * 0.5f;
            Z[i] = 0.55f * (1 - f) + 3.2f * sin(PI * f) * (wind * 0.7f + 0.3f) + 0.75f * sin(f * TAU * 1.5f - t * 1.1f) * sin(PI * f) * (0.35f + 0.65f * (1 - smooth((t - 9) / 4)));
            Y[i] = -0.55f * (1 - f) + 1.15f * sin(PI * f) * wind + 0.3f * sin(f * TAU * 2 - t * 0.9f) * sin(PI * f);
            W[i] = (0.26f - 0.16f * f) * p * a * smooth(0.3f + t / 3);
        }
        for (int i = 3; i < n - 1; i += 2) { float dx = X[i + 1] - X[i - 1], dz = Z[i + 1] - Z[i - 1], l = Math.max(1e-4f, len(dx, dz, 0)), s = i % 4 == 1 ? 1 : -1;
            fang(m, X[i], Y[i], Z[i], (-dz / l * s - dx / l * 0.7f) * W[i] * 2.6f, W[i] * 1.6f, (dx / l * s - dz / l * 0.7f) * W[i] * 2.6f, W[i] * 0.6f); }
        float tx = X[n - 1], ty = Y[n - 1], tz = Z[n - 1];
        gleam(m, n, 1, 0.09f, -t * 0.15f, PALE, a); rope(m, n, 8, a);
        fang(m, tx, ty, tz, 1.0f * a, 0, 0, 0.18f * p * a);
        for (int s = -1; s <= 1; s += 2) barb(m, tx - 0.1f, ty, tz, -0.55f * a, 0.1f, s * 0.55f * a, 0.14f * p * a);
        float crack = (t - 9) / 8;
        if (crack > 0 && crack < 1) {
            float e = ease(crack), c = 1 - crack;
            for (int i = 0; i < 9; i++) { float q = i * TAU / 9 + 0.2f, o = (i % 2 == 0 ? 3.0f : 1.8f) * p * e, i0 = 0.4f * p * e;
                m.point(len, sin(q) * i0, cos(q) * i0, 0.17f * c, alpha(FOAM, c)); m.point(len + 0.1f, sin(q) * o, cos(q) * o, 0.01f, alpha(TEAL, c)); m.ribbon(RIBBON, true, 1, 0.3f); }
            for (int i = 0; i < 8; i++) { float q = i * TAU / 8, o = (0.5f + 1.3f * e) * p, h = (i % 2 == 0 ? 0.9f : 0.55f) * c * p; fang(m, len, sin(q) * o, cos(q) * o, 0.1f, sin(q) * h, cos(q) * h, 0.16f * c); }
            m.wave(len, 0, 0, 1, 0, 0, 2.3f * p, crack, alpha(TEAL, c)); m.light(len, 0, 0, 1.6f * p, PALE, c);
            for (int i = 0, k = m.some(10, 5); i < k; i++) drop(m, len - 0.5f * e, way(i, k, 1) * 1.8f * e, way(i, k, 2) * 1.8f * e, -0.3f, way(i, k, 1), way(i, k, 2), 0.13f * c, t, i, 1);
        }
        for (int i = 0, k = m.some(12, 6); i < k; i++) { int j = 2 + i * (n - 4) / k; float f = frac(t * 0.1f + rnd(i, 1)); drop(m, X[j], Y[j] - 1.1f * f, Z[j] + (rnd(i, 2) - 0.5f) * f, 0, -1, 0, 0.09f * (1 - f) * smooth(t / 5), t, i, a); }
    }

    // ------------------------------------------------------------------ Drowned Chains: chains of black water close from both sides and hold one to the pool
    private void chains(MagicMesh m, float t, float dur, float len) {
        float a = 1 - smooth((t - dur + 10) / 10), k = ease(t / 7), bite = 1 - ease((t - 6) / 6), strain = 0.07f * sin(t * 2.4f) * span(t, 7, 8, 12, 18) + 0.02f * sin(t * 0.9f);
        pool(m, len, -0.97f, 0, 2.0f * ease(t / 8), t, a);
        rim(m, len, -0.95f, 0, 2.3f * ease(t / 8), 0.16f, a);
        for (int s = -1; s <= 1; s += 2) {
            link(m, 0.6f, -0.45f, s * 1.5f, len - 0.35f, 0.15f * s, s * 0.5f, 0.75f, 1.9f * s + strain * 4, k, a, t);     // from your two sides
            link(m, len - 0.3f, -0.97f, s * 1.8f, len, 0.55f, s * 0.35f, -0.1f, s * 0.35f, ease((t - 5) / 6), a, t);             // and up out of the pool
        }
        for (int i = 0; i < 2; i++) {
            float grip = k >= 0.98f || t > 6 ? 1 : 0, y = i == 0 ? -0.15f : 0.62f, o = (0.62f - 0.1f * i + 1.1f * bite) + strain;
            if (grip > 0) {
                hoop(m, len, y, 0, 0.12f * (i * 2 - 1), 1, 0.08f, o, 0.1f, 0.11f, t * 0.06f * (i * 2 - 1), 24, BLACK, BODY, a);
                for (int j = 0; j < 7; j++) { float q = j * TAU / 7 + i + t * 0.06f * (i * 2 - 1); fang(m, len + cos(q) * o, y, sin(q) * o, cos(q) * 0.34f * a, 0.06f, sin(q) * 0.34f * a, 0.085f * a); }
            }
        }
        for (int s = -1; s <= 1; s += 2) watch(m, len + 0.1f, -0.55f, s * 1.45f, 0.28f, span(t, 9 + s * 2, 13 + s * 2, dur - 12, dur - 6));
        watch(m, len, 2.15f, 0, 0.55f, span(t, 8, 12, dur - 10, dur - 4));
        splash(m, len, -0.95f, 0, 0, 1, 0, 2.0f, 1.6f, (t - 5) / 14, 7, 1);
        for (int i = 0, n = m.some(8, 4); i < n; i++) { float f = frac(t * 0.04f + rnd(i, 1)), q = i * 2.4f; bubble(m, len + cos(q) * 1.1f, -0.9f + 2.6f * f, sin(q) * 1.1f, 0.08f + 0.08f * rnd(i, 2), a * sin(PI * f)); }
    }
    /** A chain from a to b that bows by rise and by side, grown as far as {@code got}. */
    private static void link(MagicMesh m, float x0, float y0, float z0, float x1, float y1, float z1, float rise, float side, float got, float a, float t) {
        if (got < 0.05f || a < 0.05f) return;
        float whole = len(x1 - x0, y1 - y0, z1 - z0) + Math.abs(rise) + Math.abs(side) * 0.5f;
        int n = Math.min(m.some(24, 14), Math.max(6, Math.round(whole / 0.56f)));
        for (int i = 0; i < n; i++) {
            float f = (i + 0.5f) / n, g = Math.min(1, f + 0.03f), e = Math.max(0, f - 0.03f);
            if (f > got) break;
            float x = mix(x0, x1, f), y = mix(y0, y1, f) + rise * sin(PI * f), z = mix(z0, z1, f) + side * sin(PI * f);
            float tx = (x1 - x0) * (g - e), ty = (y1 - y0) * (g - e) + rise * (sin(PI * g) - sin(PI * e)), tz = (z1 - z0) * (g - e) + side * (sin(PI * g) - sin(PI * e)), l = Math.max(1e-4f, len(tx, ty, tz));
            FlowSolids.link(m, x, y, z, tx / l, ty / l, tz / l, i % 2 == 0, 2.5f * a, BLACK, 0xFF17706A, PALE, 0, 1);
        }
    }

    // ------------------------------------------------------------------ Abyssal Ambush: down into black water, three fins race, jaws of water rise round the new place
    private void ambush(MagicMesh m, float t, float dur, float len) {
        float a = 1 - smooth((t - dur + 6) / 6), k = smooth(t / (dur * 0.55f)), x = mix(2.2f, len, k), floor = -1;
        pool(m, 1.4f, floor + 0.03f, 0, 1.7f * ease(t / 3) * (1 - smooth((t - 9) / 8)), t, 1);
        splash(m, 1.4f, floor, 0, 0, 1, 0, 1.6f, 1.8f, (t + 0.5f) / 12, 9, 1);
        float run = span(t, 0, 2, dur * 0.55f, dur * 0.72f);
        for (int i = 0; i < 3; i++) {
            float side = i == 0 ? 0 : i == 1 ? 1 : -1, fx = x - Math.abs(side) * 1.3f, z = side * 2.1f + 0.25f * sin(fx * 1.4f + i * 2), s = (i == 0 ? 0.08f : 0.058f) * run;
            if (fx < 1) continue;
            PaintFigure.rest(); look(m, FIN, fx, floor - 0.05f, z, s, 1, 0, 0.3f * cos(fx * 1.4f + i * 2));
            for (int w = -1; w <= 1; w += 2) {
                for (int j = 0; j < 8; j++) { float f = j / 7f, xx = fx + 0.4f - f * Math.min(4, fx - 0.8f); X[j] = xx; Y[j] = floor + 0.1f + 0.3f * sin(PI * f) * run; Z[j] = z + w * (0.12f + 0.95f * f); W[j] = 0.14f * (1 - f) * run * (i == 0 ? 1 : 0.7f); }
                gleam(m, 8, 1.2f, 0.08f, -t * 0.2f, PALE, run); rope(m, 8, 5, run);
            }
        }
        float rise = ease((t - dur * 0.45f) / 4), shut = smooth((t - dur * 0.62f) / 4);
        if (t > dur * 0.45f) {
            pool(m, len, floor + 0.04f, 0, 2.4f * rise, t, a);
            for (int i = 0, n = m.some(14, 8); i < n; i++) {        // the jaws: a ring of great teeth that lean in
                float q = i * TAU / n + 0.2f, o = 2.7f - 0.4f * shut, h = (i % 2 == 0 ? 3.6f : 2.2f) * rise * a, c = cos(q), d = sin(q);
                fang(m, len + c * o, floor, d * o, -c * h * (0.12f + 0.38f * shut), h, -d * h * (0.12f + 0.38f * shut), 0.32f * a);
                barb(m, len + c * (o + 0.25f), floor, d * (o + 0.25f), c * 0.3f * h, h * 0.55f, d * 0.3f * h, 0.3f * a);
            }
            splash(m, len, floor, 0, 0, 1, 0, 2.2f, 1.7f, (t - dur * 0.45f) / (dur * 0.55f), 11, 1);
            for (int s = -1; s <= 1; s += 2) watch(m, len - 0.3f, 2.7f, s * 1.3f, 0.55f, span(t, dur * 0.5f, dur * 0.62f, dur - 6, dur - 1));
            m.wave(len, floor + 0.1f, 0, 0, 1, 0, 3, (t - dur * 0.6f) / (dur * 0.4f), alpha(TEAL, a));
        }
    }

    // ------------------------------------------------------------------ Black Deluge: a sea hangs in the air with its eyes open and comes down in falls
    private void deluge(MagicMesh m, float t, float dur, float r) {
        float a = 1 - smooth((t - dur + 14) / 14), g = ease(t / 12), top = 6.2f;
        pool(m, 0, 0.05f, 0, r * ease(t / 24), t, a);
        rim(m, 0, 0.08f, 0, r * ease(t / 24), 0.3f, a);
        int sec = m.some(30, 16);
        for (int layer = 0; layer < 2; layer++) {                 // the sea overhead: two skins, lumped and turning
            for (int k = 0; k <= 4; k++) for (int i = 0; i <= sec; i++) {
                float f = k / 4f, q = TAU * (i % sec) / sec, swirl = q + f * 2 - t * 0.05f, o = r * 0.86f * g * f * (k == 4 ? 1 + 0.12f * sin(swirl * 7) : 1);
                float lump = 0.45f * sin(swirl * 5 + k * 2) * (k == 4 ? 0.3f : 1), y = top + (layer == 0 ? -0.55f * (1 - f * f) - 0.3f * Math.abs(lump) : 1.1f * (1 - f * f) + 0.3f * Math.abs(lump));
                int c = k == 4 ? BLACK : frac(swirl * 3 / TAU + f) < 0.16f ? (layer == 0 ? BODY : TEAL) : (k + i / 3) % 2 == 0 ? BLACK : DEEP;
                m.node(cos(q) * o, y, sin(q) * o, 0.4f, 0.4f, alpha(c, a));
            }
            m.net(MOON, false, sec + 1);
        }
        for (int i = 0; i < 8; i++) { float q = i * TAU / 8 - t * 0.05f, o = r * 0.83f * g; barb(m, cos(q) * o, top, sin(q) * o, cos(q) * 1.0f * a, -0.5f * a + (i % 2) * 0.9f, sin(q) * 1.0f * a, 0.3f * a); }
        float open = span(t, 8, 16, dur - 18, dur - 8);
        for (int s = -1; s <= 1; s += 2) { float ex = m.eye(0), ez = m.eye(2), l = Math.max(0.01f, len(ex, ez, 0)); ex /= l; ez /= l; float o = r * 0.9f * g;
            eye(m, ex * o - ez * s * 1.3f, top + 0.15f, ez * o + ex * s * 1.3f, ex, -0.25f, ez, 0.85f * r / 6, open); }
        for (int i = 0, n = m.some(11, 7); i < n; i++) {
            float life = t / 13f + i * 0.618f, k = frac(life); int turn = (int) life;
            float q = i * 2.39996f + turn * 1.7f, o = r * 0.85f * (float) Math.sqrt(frac(rnd(i, 1) + turn * 0.37f)) * g, x = cos(q) * o, z = sin(q) * o, head = ease(k * 2.2f), tail = smooth((k - 0.45f) / 0.55f), thick = 0.34f * a * smooth(t / 8);
            if (t < 6 || head - tail < 0.05f) continue;
            int c = 8;
            for (int j = 0; j < c; j++) { float f = mix(tail, head, j / (c - 1f)); X[j] = x * (0.8f + 0.2f * f) + 0.07f * sin(f * 9 + t); Y[j] = top - (top - 0.1f) * f; Z[j] = z * (0.8f + 0.2f * f); W[j] = thick * (0.45f + 0.55f * j / (c - 1f)) * (j == 0 ? 0.3f : 1); }
            float ly = Y[c - 1];
            for (int j = 0; j < c; j++) m.point(X[j] + W[j] * 0.3f, Y[j], Z[j], W[j] * 0.4f, alpha(PALE, a * 0.8f));
            m.ribbon(STREAK, true, 1.2f, t * 0.2f);
            rope(m, c, 6, a);
            if (ly < 0.5f) {
                float e = clamp((k - 0.4f) / 0.55f);
                m.wave(x, 0.15f, z, 0, 1, 0, 1.6f, e, alpha(TEAL, a));
                for (int j = 0; j < 6; j++) { float w = j * TAU / 6 + i, h = 1.1f * sin(PI * e) * a; fang(m, x + cos(w) * (0.3f + 0.7f * e), 0.05f, z + sin(w) * (0.3f + 0.7f * e), cos(w) * 0.5f * h, h, sin(w) * 0.5f * h, 0.13f * a); }
            }
        }
    }

    // ------------------------------------------------------------------ Depth Pressure: the weight of the deep comes down as rings, cracks the ground and throws all outward
    private void pressure(MagicMesh m, float t, float dur, float r) {
        float a = 1 - smooth((t - dur + 9) / 9), slam = 7;
        for (int i = 0; i < 4; i++) {                             // the rings that fall, one on the other, spreading as they sink
            float k = clamp((t - i * 1.4f) / 5.5f), y = mix(2.6f + 0.25f * i, 0.18f + 0.14f * i, k * k), o = r * (0.58f - 0.07f * i) * (1 + 0.35f * k) + (t > slam + i ? (t - slam - i) * 0.04f : 0), left = smooth(k * 4) * (1 - smooth((t - slam - 4) / 5));
            hoop(m, 0, y, 0, 0, 1, 0, o, 0.11f, 0.08f, i + t * 0.05f, 30, BLACK, i % 2 == 0 ? BODY : TEAL, left);
            if (i == 2) for (int j = 0; j < 8; j++) { float q = j * TAU / 8 + i * 0.4f; fang(m, cos(q) * o, y, sin(q) * o, -cos(q) * 0.12f, -0.4f * left, -sin(q) * 0.12f, 0.09f * left); }
        }
        for (int k = 0; k < 6; k++) {                             // walls of water squeezing down between them
            float q = k * TAU / 6 + 0.3f, k2 = clamp(t / slam), c = cos(q), d = sin(q), left = smooth(t / 2) * (1 - smooth((t - slam) / 5));
            if (left < 0.04f) continue;
            for (int i = 0; i < 8; i++) { float f = i / 7f, y = mix(2.6f, 0.05f, k2 * k2) * (1 - f) + 0.05f * f, o = r * (0.25f + 0.75f * sin(f * PI / 2)); X[i] = c * o; Y[i] = y; Z[i] = d * o; W[i] = 0.12f * sin(PI * (0.1f + 0.85f * f)) * left; }
            rope(m, 8, 6, left);
        }
        float e = (t - slam) / 16;
        if (e <= 0) return;
        float g = ease(e * 1.7f);
        for (int k = 0; k < 9; k++) {                             // cracks
            float q = k * TAU / 9 + 0.15f;
            for (int i = 0; i < 6; i++) { float f = i / 5f, o = 0.5f + (r - 0.5f) * f * g, w = q + (i % 2 == 0 ? 0.14f : -0.14f) * (i == 0 ? 0 : 1); m.node(cos(w) * o - sin(w) * 0.16f * (1 - f), 0.04f, sin(w) * o + cos(w) * 0.16f * (1 - f), 0.4f, 0.4f, alpha(BLACK, a)); m.node(cos(w) * o + sin(w) * 0.16f * (1 - f), 0.04f, sin(w) * o - cos(w) * 0.16f * (1 - f), 0.4f, 0.4f, alpha(BLACK, a)); }
            m.net(MOON, false, 2);
        }
        float o = 0.8f + (r - 0.6f) * g;                           // the shove: a low rim of water running out, teeth first
        for (int i = 0; i < 37; i++) { float q = i * TAU / 36; X[i] = cos(q) * o; Y[i] = 0.3f + 0.1f * sin(q * 9 + t); Z[i] = sin(q) * o; W[i] = 0.36f * (1 - 0.55f * g) * a; }
        gleam(m, 37, 0.9f, 0.1f, -t * 0.1f, PALE, a);
        for (int i = 0; i < 37; i++) { float q = i * TAU / 36; X[i] = cos(q) * o; Y[i] = 0.3f + 0.1f * sin(q * 9 + t); Z[i] = sin(q) * o; W[i] = 0.36f * (1 - 0.55f * g) * a; }
        rope(m, 37, 7, a);
        for (int i = 0, n = m.some(14, 8); i < n; i++) { float q = i * TAU / n; fang(m, cos(q) * o, 0.35f, sin(q) * o, cos(q) * 0.9f * a * (1 - 0.5f * g), 0.3f * a, sin(q) * 0.9f * a * (1 - 0.5f * g), 0.16f * a); }
        m.wave(0, 0.3f, 0, 0, 1, 0, r * 1.15f, e, alpha(TEAL, a));
        for (int i = 0, n = m.some(16, 8); i < n; i++) { float q = i * 2.4f, k = clamp(e * 1.4f), d = 1 + (r - 0.8f) * rnd(i, 1) * g, y = 0.1f + (1.4f + rnd(i, 2)) * sin(PI * Math.min(1, k * 0.8f));
            if (i % 2 == 0) stone(m, cos(q) * d, y * 0.65f, sin(q) * d, 0.07f + 0.07f * rnd(i, 3), t * 0.3f + i, t * 0.2f, 0xFF0E1618, 0xFF3A5452); else bubble(m, cos(q) * d, y + 0.3f, sin(q) * d, 0.1f + 0.1f * rnd(i, 4), a); }
        for (int k = 0; k < 3; k++) {                             // dizziness: small whirls left hanging
            float q = k * TAU / 3 + 0.2f, x = cos(q) * r * 0.75f, z = sin(q) * r * 0.75f, left = span(t, slam + 3, slam + 7, dur - 8, dur);
            if (left < 0.05f) continue;
            for (int i = 0; i < 12; i++) { float f = i / 11f, w = f * 9 - t * 0.5f, o2 = 0.35f * (1 - f * 0.75f); m.point(x + cos(w) * o2, 1.9f + 0.2f * f, z + sin(w) * o2, 0.035f * (1 - f * 0.6f), alpha(blend(PALE, TEAL, f), left * 0.85f)); }
            m.ribbon(RIBBON, true, 1, 0.4f);
        }
    }
}
