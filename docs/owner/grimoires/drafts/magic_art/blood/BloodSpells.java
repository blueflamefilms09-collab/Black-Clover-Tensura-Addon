package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Blood Magic, one drawing for every page: dark glossy crimson with bright rims, shaped into needles, lashes, crosses, beasts and a scythe. Nothing here is a body part or a wound. */
final class BloodSpells extends MagicArt {
    private static final String[] PAGES = {"blood_bullet", "crimson_rain", "blood_pact", "blood_whip", "hemorrhage", "red_beast", "herd_of_red_beasts", "jets_of_blood", "blood_spikes",
            "blood_surge", "scaffold_of_fresh_blood", "puppet_bloodflow", "curse_breaking_blood_cocoon", "lifeblood_scythe", "blood_frenzy", "thorn_sigil", "sanguine_eruption"};
    private static final int BULLET = 0, RAIN = 1, PACT = 2, WHIP = 3, DRAIN = 4, BEAST = 5, HERD = 6, JETS = 7, SPIKES = 8, SURGE = 9, SCAFFOLD = 10, PUPPET = 11, COCOON = 12, SCYTHE = 13, FRENZY = 14, THORNS = 15, ERUPTION = 16;
    private static final int KIT = NAMES.length - 1;                       // the solid figures of this magic (magic_kit_draft.png)
    private static final PaintFigure MONSTER = new PaintFigure("blood_beast", KIT), PUP = new PaintFigure("blood_pup", KIT), BLADE = new PaintFigure("blood_scythe", KIT),
            HAND = new PaintFigure("blood_hand", KIT), CROSS = new PaintFigure("blood_cross", KIT), SPIKE = new PaintFigure("blood_spike", KIT);
    private static final int DEEP = 0xFF220005, RED = 0xFF96091B, RIM = 0xFFEC2A44, GLOSS = 0xFFFFD6DC, PINK = 0xFFFF7E9A, HARD = 0xFF66040F, TIP = 0xFFFF5566;
    private static final int WHITE = 0xFFFFFFFF;

    @Override String[] pages() { return PAGES; }

    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        FlowWet.dye(DEEP, RED, GLOSS);
        switch (spell) {
            case BULLET -> bullet(m, t, dur, len);
            case WHIP -> whip(m, t, dur, len);
            case BEAST -> claws(m, t, dur, len);
            case HERD -> pounce(m, t, dur, len);
            case JETS -> jets(m, t, dur, len);
            case SPIKES -> spikes(m, t, dur, len);
            case SURGE -> surge(m, t, dur, len);
            case PUPPET -> puppet(m, t, dur, len);
            case SCYTHE -> scythe(m, t, dur, len);
            default -> { return false; }
        }
        return true;
    }

    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        FlowWet.dye(DEEP, RED, GLOSS);
        switch (spell) {
            case RAIN -> rain(m, t, dur, r);
            case PACT -> pact(m, t, dur, r);
            case DRAIN -> drain(m, t, dur, r);
            case HERD -> herd(m, t, dur, r);
            case SCAFFOLD -> scaffold(m, t, dur, r);
            case COCOON -> cocoon(m, t, dur, r);
            case THORNS -> thorns(m, t, dur, r);
            case ERUPTION -> eruption(m, t, dur, r);
            default -> { return false; }
        }
        return true;
    }

    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        FlowWet.dye(DEEP, RED, GLOSS);
        switch (spell) {
            case BULLET -> splat(m, t, dur, p);
            case BEAST -> beast(m, t, dur, p);
            case FRENZY -> frenzy(m, t, dur, p);
            default -> { return false; }
        }
        return true;
    }

    // ------------------------------------------------------------------ the liquid
    /** Painted liquid at a place that looks along n: dark body, a hard bright rim where it turns away, a sharp gloss. */
    private static int paint(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float left) {
        float l = Math.max(1e-5f, len(nx, ny, nz)); nx /= l; ny /= l; nz /= l;
        float vx = m.eye(0) - x, vy = m.eye(1) - y, vz = m.eye(2) - z; l = Math.max(1e-5f, len(vx, vy, vz)); vx /= l; vy /= l; vz /= l;
        float face = Math.abs(nx * vx + ny * vy + nz * vz);
        int c = blend(DEEP, RED, clamp(0.42f + 0.30f * nx + 0.62f * ny + 0.25f * nz));
        if (face < 0.5f) c = blend(c, RIM, smooth((0.5f - face) / 0.32f));
        float g = clamp((nx * (vx + 0.36f) + ny * (vy + 0.86f) + nz * (vz + 0.36f)) / Math.max(1e-4f, len(vx + 0.36f, vy + 0.86f, vz + 0.36f))); g *= g; g *= g; g *= g; g *= g;
        return alpha(blend(c, GLOSS, g), left);
    }

    /** A rope of it through the first n points of X, Y, Z with the half widths W. */
    private static void tube(MagicMesh m, int n, int sides, float left) {
        if (n < 2 || left < 0.04f) return;
        float px = 0.31f, py = 0.2f, pz = 0.93f; sides = m.some(sides, 4);
        for (int i = 0; i < n; i++) {
            int a = Math.max(0, i - 1), b = Math.min(n - 1, i + 1); float dx = X[b] - X[a], dy = Y[b] - Y[a], dz = Z[b] - Z[a], l = Math.max(1e-5f, len(dx, dy, dz)); dx /= l; dy /= l; dz /= l;
            float k = px * dx + py * dy + pz * dz; px -= k * dx; py -= k * dy; pz -= k * dz; l = Math.max(1e-5f, len(px, py, pz)); px /= l; py /= l; pz /= l; float qx = dy * pz - dz * py, qy = dz * px - dx * pz, qz = dx * py - dy * px;
            for (int s = 0; s <= sides; s++) { float g = TAU * s / sides, c = cos(g), e = sin(g), nx = px * c + qx * e, ny = py * c + qy * e, nz = pz * c + qz * e, x = X[i] + nx * W[i], y = Y[i] + ny * W[i], z = Z[i] + nz * W[i]; m.node(x, y, z, 0.4f, 0.4f, paint(m, x, y, z, nx, ny, nz, left)); }
        }
        m.net(MOON, false, sides + 1);
    }

    /** A wobbling lump of it, drawn out behind along -v. */
    private static void blob(MagicMesh m, float x, float y, float z, float vx, float vy, float vz, float r, float out, float t, int seed, int sides, float left) {
        if (r < 0.015f || left < 0.04f) return;
        FlowParts.axes(vx, vy, vz); int n = m.some(sides, 4), rows = Math.max(3, n * 2 / 3);
        for (int k = 0; k <= rows; k++) for (int i = 0; i <= n; i++) {
            float a = PI * k / rows, b = TAU * (i % n) / n, c = -cos(a), s = sin(a), wob = 1 + 0.10f * sin(b * 2 + t * 0.7f + seed) * s + 0.09f * sin(a * 3 - t * 0.5f + b + seed * 2), u = cos(b) * s, w = sin(b) * s, f = c * (c < 0 ? 1 + out : 1);
            float ox = F[0] * f + (F[3] * u + F[6] * w), oy = F[1] * f + (F[4] * u + F[7] * w), oz = F[2] * f + (F[5] * u + F[8] * w), px = x + ox * r * wob, py = y + oy * r * wob, pz = z + oz * r * wob;
            m.node(px, py, pz, 0.4f, 0.4f, paint(m, px, py, pz, ox, oy, oz, left));
        }
        m.net(MOON, false, n + 1);
    }

    /** A hard point of it from x, y, z along d. */
    private static void needle(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float half, float turn, float left) {
        if (len(dx, dy, dz) > 0.03f && left > 0.04f) FlowSolids.point3(m, x, y, z, dx, dy, dz, half, half * 0.7f, 0.25f, 0.85f, 4, turn, HARD, TIP, left);
    }

    /** A pool lying on the ground: dark in the middle, a bright lip round a ragged edge. */
    private static void pool(MagicMesh m, float x, float y, float z, float r, float t, int seed, float left) {
        if (r < 0.05f || left < 0.04f) return;
        int n = m.some(28, 12);
        for (int k = 0; k <= 4; k++) for (int i = 0; i <= n; i++) {
            float a = TAU * (i % n) / n, f = k == 0 ? 0 : k == 1 ? 0.55f : k == 2 ? 0.86f : k == 3 ? 0.95f : 1f, q = r * f * (1 + 0.09f * sin(a * 3 + seed) + 0.06f * sin(a * 7 + seed * 2 + t * 0.06f));
            int c = k == 3 ? RIM : k == 4 ? 0xFF8E0A18 : k == 2 ? 0xFF8A0818 : blend(DEEP, 0xFF6A0612, f + 0.25f * sin(a * 2 + f * 9 - t * 0.2f));
            m.node(x + cos(a) * q, y + (k == 3 ? 0.05f : 0.025f), z + sin(a) * q, 0.4f, 0.4f, alpha(c, left));
        }
        m.net(MOON, false, n + 1);
    }

    /** A flat band on the ground, a bright ring of it that runs outward; e 0..1. */
    private static void ring(MagicMesh m, float x, float y, float z, float r, float e, float wide) {
        if (e <= 0 || e >= 1 || wide < 0.12f) return;
        float q = r * ease(e), w = wide * (1 - 0.7f * e); int n = m.some(30, 14);
        for (int k = 0; k <= 2; k++) for (int i = 0; i <= n; i++) { float a = TAU * (i % n) / n, o = Math.max(0.02f, q - (2 - k) * w * 0.5f); m.node(x + cos(a) * o, y + (k == 1 ? 0.14f * (1 - e) : 0.03f), z + sin(a) * o, 0.4f, 0.4f, alpha(k == 2 ? RIM : k == 1 ? RED : DEEP, 1 - e * e)); }
        m.net(MOON, false, n + 1);
    }

    /** Drops thrown from a point that fall in arcs; e 0..1. */
    private static void drops(MagicMesh m, float x, float y, float z, float reach, float high, float r, float e, int many, int salt, float floor, float t) {
        if (e <= 0 || e >= 1) return;
        for (int i = 0, n = m.some(many, many / 3); i < n; i++) {
            float a = i * 2.39996f + salt, v = 0.45f + 0.65f * rnd(i, salt), d = reach * v * ease(e), h = y + high * (2.8f * v * e - 3.2f * e * e); if (h < floor) continue;
            blob(m, x + cos(a) * d, h, z + sin(a) * d, cos(a) * reach, high * (2.8f * v - 6.4f * e), sin(a) * reach, r * (0.6f + 0.8f * rnd(i, salt + 1)) * (1 - 0.6f * e), 1.4f, t, i, 5, 1);
        }
    }

    /** A splash: one torn sheet that leaps out in a ring round n and lies down again, dark at its foot, a bright lip, points that fly off its teeth. {@code e} 0..1. */
    private static void splash(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float reach, float high, float e, int teeth, int salt, float left) {
        if (e <= 0 || e >= 1 || left < 0.04f) return;
        FlowParts.axes(nx, ny, nz); float ax = F[0], ay = F[1], az = F[2], bx = F[3], by = F[4], bz = F[5], cx = F[6], cy = F[7], cz = F[8];
        float g = ease(e * 1.5f), up = high * sin(PI * clamp(e * 1.02f + 0.05f)) * 1.4f, fade = left * (1 - smooth((e - 0.75f) / 0.25f)); int t2 = m.some(teeth, 5) * 2;
        for (int i = 0; i <= 3; i++) for (int k = 0; k <= t2; k++) {
            int j = k % t2; float f = i / 3f, a = TAU * j / t2 + salt, c = cos(a), d = sin(a), tooth = j % 2 == 0 ? 1 : 0.5f, o = reach * (0.3f + 0.7f * g) * (0.45f + 0.55f * f * f), h = up * f * (0.3f + 0.7f * f) * (i == 3 ? tooth : 0.8f) * (0.8f + 0.4f * rnd(j, salt));
            float ox = bx * c + cx * d, oy = by * c + cy * d, oz = bz * c + cz * d;
            m.node(x + ox * o + ax * h, y + oy * o + ay * h, z + oz * o + az * h, 0.4f, 0.4f, alpha(i == 3 ? (j % 4 == 2 ? PINK : RIM) : i == 2 ? (j % 4 == 0 ? 0xFF5A0410 : RED) : i == 1 ? (j % 3 == 0 ? DEEP : 0xFF8A0818) : DEEP, fade));
        }
        m.net(MOON, false, t2 + 1);
        for (int k = 0, n = t2 / 2; k < n; k++) { float a = TAU * (2 * k) / t2 + salt, c = cos(a), d = sin(a), o = reach * (0.8f + 0.8f * e), h = high * (0.7f + 2.2f * e - 3.0f * e * e) * (0.7f + 0.6f * rnd(k, salt)), s = reach * 0.075f * (1 - e); float ox = bx * c + cx * d, oy = by * c + cy * d, oz = bz * c + cz * d; needle(m, x + ox * o + ax * h, y + oy * o + ay * h, z + oz * o + az * h, ox * s * 3 + ax * s * 3 * (1 - 2 * e), oy * s * 3 + ay * s * 3 * (1 - 2 * e), oz * s * 3 + az * s * 3 * (1 - 2 * e), s, k, left); }
    }

    // ------------------------------------------------------------------ Blood Bullet
    /** Drops snap together in a wide ring at the right shoulder, a fat hardened bullet of blood leaves it with two swept wings of blood behind, rings of splash left hanging in the air. */
    private void bullet(MagicMesh m, float t, float dur, float L) {
        float go = clamp(t / dur), x = L * go + 0.6f, off = (1 - go) * (1 - go), z = 1.2f * off, y = 0.15f * off, left = 1 - smooth((t - dur + 3) / 3), draw = clamp(t / 4);
        if (draw < 1) for (int i = 0, n = m.some(10, 6); i < n; i++) { float a = i * TAU / n + 2 * draw, q = 1.9f * (1 - draw * draw) + 0.2f; blob(m, 0.5f, y + cos(a) * q, z + sin(a) * q, 0.2f, -cos(a), -sin(a), 0.2f, 1.8f, t, i, 6, 1); }
        splash(m, 0.9f, 0.1f, 0.6f, 1, 0, 0, 1.6f, 0.7f, t / 10, 11, 2, 1);
        for (int k = 1; k <= 3; k++) { float at = L * k / 4f, age = (t - dur * k / 4f) / 8; if (at > 1.5f) splash(m, at, 0, 0, 1, 0, 0, 2.5f - 0.15f * k, 0.55f, age * 0.8f, 11, k, 1); }
        float born = 0.35f + 0.65f * clamp(t / 4); blob(m, x, y, z, 1, 0, 0, 0.78f * born * left, 0.9f, t, 1, 14, 1);
        needle(m, x + 0.25f, y, z, 2.1f * born * left, 0, 0, 0.6f * born * left, t * 0.6f, 1);
        for (int i = 0; i < 4; i++) { float a = i * TAU / 4 + t * 0.5f; needle(m, x - 0.1f, y + cos(a) * 0.4f, z + sin(a) * 0.4f, -1.4f, cos(a) * 0.75f, sin(a) * 0.75f, 0.2f * left, a, 1); }
        float back = Math.min(4.2f, x - 0.3f);
        if (back > 0.4f) for (int k = -1; k <= 1; k += 2) {                                          // the swept wings of its wake
            int n = 12; for (int i = 0; i < n; i++) { float f = i / (n - 1f); X[i] = x - back * f; Y[i] = y + 0.55f * f * f + 0.1f * sin(f * 9 - t); Z[i] = z + k * (0.35f * sin(f * PI * 0.5f) + 1.75f * f); W[i] = (0.27f * (1 - f) + 0.015f) * left; }
            tube(m, n, 6, left);
            for (int i = 3; i < n - 1; i += 3) needle(m, X[i], Y[i], Z[i], -0.65f, 0.15f, k * 0.3f, W[i] * 0.8f, i, left);
        }
        for (int k = 0; k < 2; k++) {                                                              // the two strands wound round its whole flight
            int n = 24; float fade = 1 - smooth((t - dur + 7) / 7); for (int i = 0; i < n; i++) { float f = i / (n - 1f), at = mix(0.6f, x - 0.4f, f), a = at * 1.15f - t * 0.55f + k * PI, q = 1.45f - 0.75f * f; X[i] = at; Y[i] = y * f + cos(a) * q; Z[i] = z * f + sin(a) * q; W[i] = (0.03f + 0.12f * f) * fade * (0.6f + 0.4f * sin(PI * f)); }
            if (x > 2) tube(m, n, 5, fade);
        }
        for (int i = 0, n = m.some(14, 6); i < n; i++) { float f = (i + 0.5f) / n, age = (t - dur * f) / 8; if (age <= 0 || age >= 1) continue; blob(m, L * f, (rnd(i, 1) - 0.5f) * 1.2f - 1.4f * age * age, (rnd(i, 2) - 0.5f) * 2.0f, 0.3f, -2 * age, 0, 0.13f * (1 - age * age), 1, t, i, 5, 1); }
    }

    /** It bursts where it hits: a wide ring of splash standing toward the caster, a great star of hard points over the head, a cone of spray out of the back. */
    private void splat(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), out = ease(e * 4), melt = smooth((e - 0.58f) / 0.42f), foot = -0.95f;
        m.light(0, 0, 0, 1.6f * p, PINK, clamp(1 - e * 4));
        splash(m, 0, 0.2f, 0, -1, 0.1f, 0, 2.1f * p, 1.1f * p, 0.04f + e, 13, 3, 1);
        splash(m, 0, foot, 0, 0, 1, 0, 1.2f * p, 1.7f * p, e * 1.3f, 9, 1, 1);
        for (int i = 0, n = m.some(10, 7); i < n; i++) { float a = i * TAU / n + 0.3f, l = p * (2.3f + 1.2f * (i % 2)) * out * (1 - melt), dy = sin(a), dz = cos(a); needle(m, -0.15f, 0.2f + dy * 0.3f * p - 1.3f * melt * melt, dz * 0.3f * p, -0.35f * l, dy * l, dz * l, 0.27f * p * (1 - 0.5f * melt), i, 1); }
        for (int i = -1; i <= 1; i++) needle(m, 0, 0.2f, i * 0.8f * p, 0.1f, p * (4.2f - 1.4f * Math.abs(i)) * out * (1 - melt), i * p * 1.3f * out, 0.55f * p * (1 - melt), i, 1);
        blob(m, 0, 0.2f - 1.0f * melt, 0, 1, 0.2f, 0, 0.62f * p * out * (1 - melt), 0.2f, t, 4, 12, 1);
        for (int i = 0, n = m.some(16, 8); i < n; i++) { float a = i * 2.4f, q = 0.2f + 0.55f * rnd(i, 1), d = p * (0.5f + 3.0f * ease(e * 1.4f) * (0.5f + 0.5f * rnd(i, 2))); blob(m, d, 0.2f + sin(a) * q * d - 1.8f * e * e, cos(a) * q * d, 1, sin(a) * q - 2 * e, cos(a) * q, p * 0.15f * (1 - e), 2.2f, t, i, 5, 1); }
        pool(m, 0.4f, foot, 0, p * 1.8f * ease((e - 0.1f) * 3), t, 3, 1 - smooth((e - 0.8f) / 0.2f));
    }

    // ------------------------------------------------------------------ Crimson Rain
    /** A heavy clot hangs over the ground and a rain of long needles of blood falls out of it for as long as it lasts, each ending in a little crown in a spreading pool. */
    private void rain(MagicMesh m, float t, float dur, float r) {
        float in = ease(t / 10), left = 1 - smooth((t - dur + 10) / 10), high = 5.6f;
        pool(m, 0, 0, 0, r * ease(t / 16), t, 7, left);
        for (int i = 0, n = m.some(9, 6); i < n; i++) {
            float a = i * 2.39996f + t * 0.025f, q = i == 0 ? 0 : r * (0.28f + 0.45f * rnd(i, 1)), s = r * (i == 0 ? 0.36f : 0.19f + 0.08f * rnd(i, 2)) * in * left;
            float x = cos(a) * q, z = sin(a) * q, y = high + 0.3f * sin(i + t * 0.09f) + (i == 0 ? 0.25f : 0);
            for (int k = 0; k <= 5; k++) for (int c = 0; c <= 10; c++) { float v = PI * k / 5, b = TAU * (c % 10) / 10, nx = cos(b) * sin(v), ny = -cos(v), nz = sin(b) * sin(v), w = 1 + 0.16f * sin(b * 3 + t * 0.2f + i), px = x + nx * s * 1.25f * w, py = y + ny * s * (ny < 0 ? 0.35f : 0.75f), pz = z + nz * s * 1.25f * w; m.node(px, py, pz, 0.4f, 0.4f, paint(m, px, py, pz, nx, ny, nz, left)); }
            m.net(MOON, false, 11);
            if (s > 0.2f) needle(m, x, y - 0.2f * s, z, 0, -s * (0.8f + 0.5f * sin(t * 0.2f + i)), 0, s * 0.22f, i, left);
        }
        if (t < 5) return;
        for (int i = 0, n = m.some(46, 18); i < n; i++) {
            float per = 9 + 4 * rnd(i, 3), f = frac(t / per + rnd(i, 4)), a = i * 2.39996f, q = r * (float) Math.sqrt((i + 0.5f) / n), x = cos(a) * q, z = sin(a) * q, born = t - f * per;
            if (born < 4 || born > dur - 14) continue;
            float fall = f / 0.78f;
            if (fall < 1) needle(m, x, high - 0.3f - (high - 1.9f) * fall * fall, z, 0, -1.7f, 0, 0.16f, i, left);
            else splash(m, x, 0.04f, z, 0, 1, 0, 0.45f, 0.4f, (f - 0.78f) / 0.22f, i % 3 == 0 ? 6 : 5, i, left);
        }
    }

    // ------------------------------------------------------------------ Blood Pact
    /** A pact is drawn round the caster: a six-pointed seal of blood on the ground, a tall stake at every point, and from each stake a cord that carries what it takes back to the middle. */
    private void pact(MagicMesh m, float t, float dur, float r) {
        float e = clamp(t / dur), draw = ease(t / 7), melt = smooth((e - 0.72f) / 0.28f), left = 1 - smooth((e - 0.88f) / 0.12f), R2 = r * 0.93f;
        for (int k = 0; k < 6; k++) {                                                              // two triangles
            float a = TAU * k / 6 + 0.26f, b = a + TAU / 3; int n = 7;
            for (int i = 0; i < n; i++) { float f = i / (n - 1f) * draw; X[i] = mix(cos(a), cos(b), f) * R2; Z[i] = mix(sin(a), sin(b), f) * R2; Y[i] = 0.06f; W[i] = 0.13f * (1 - melt) + 0.01f; }
            tube(m, n, 5, left);
        }
        { int n = 37; for (int i = 0; i < n; i++) { float a = TAU * i / (n - 1f) * draw + 0.26f; X[i] = cos(a) * R2; Z[i] = sin(a) * R2; Y[i] = 0.07f; W[i] = 0.17f * (1 - melt) + 0.01f; } tube(m, n, 5, left); }
        ring(m, 0, 0, 0, r, (t - 6) / 12, 0.9f);
        float up = ease((t - 6) / 5) * (1 - melt);
        for (int k = 0; k < 6; k++) {
            float a = TAU * k / 6 + 0.26f, c = cos(a), s = sin(a), x = c * R2, z = s * R2, tall = c < -0.3f ? 0.5f : 1, tipX = x - c * 0.7f * up, tipY = 3.1f * up * tall, tipZ = z - s * 0.7f * up;
            needle(m, x, 0, z, -c * 0.7f * up, tipY, -s * 0.7f * up, 0.45f * up, k, left);
            needle(m, x - s * 0.55f, 0, z + c * 0.55f, -s * 0.45f * up, 1.4f * up, c * 0.45f * up, 0.24f * up, k, left);
            needle(m, x + s * 0.55f, 0, z - c * 0.55f, s * 0.45f * up, 1.4f * up, -c * 0.45f * up, 0.24f * up, k, left);
            splash(m, x, 0.05f, z, 0, 1, 0, 0.8f, 0.7f, (t - 6) / 16, 7, k, 1);
            float go = ease((t - 11) / 7); if (go <= 0) continue;
            int n = 14;
            for (int i = 0; i < n; i++) { float f = i / (n - 1f) * go, q = mix(1, 0.1f, f), twist = 0.55f * sin(f * PI) ; float an = a + twist; X[i] = cos(an) * R2 * q - c * 0.7f * up * (1 - f); Z[i] = sin(an) * R2 * q - s * 0.7f * up * (1 - f); Y[i] = mix(tipY * 0.6f, 0.2f, ease(f)) + 0.08f; float bead = clamp(1 - Math.abs(frac(f * 2 - t * 0.09f + k * 0.17f) - 0.5f) * 5); W[i] = (0.035f + 0.11f * bead * sin(PI * f) + 0.03f * f) * (1 - melt); }
            tube(m, n, 6, left);
        }
        float gem = ease((t - 15) / 8) * (1 - melt) * (1 + 0.12f * sin(t * 1.1f));
        if (gem > 0.02f) { needle(m, 0, 2.75f, 0, 0, 0.9f * gem, 0, 0.34f * gem, t * 0.12f, 1); needle(m, 0, 2.75f, 0, 0, -0.55f * gem, 0, 0.34f * gem, t * 0.12f, 1); for (int i = 0; i <= 16; i++) { float a = TAU * i / 16 + t * 0.2f; m.point(cos(a) * 0.62f * gem, 2.75f + 0.14f * sin(a + t * 0.3f), sin(a) * 0.62f * gem, 0.07f, alpha(i % 4 < 2 ? RIM : PINK, 1)); } m.ribbon(RIBBON, false, 0, 0.5f); }
        drops(m, 0, 0.3f, 0, r * 0.95f, 1.6f, 0.11f, (t - 7) / 22, 20, 5, 0.05f, t);
    }

    // ------------------------------------------------------------------ Blood Whip
    private static float wx, wy, wz;
    /** A place on the lash, {@code f} 0 at the hand .. 1 at its tip: a wide sweep from the right, and a tall loop that runs out along it to crack at the end. */
    private static void lash(float f, float t, float L) {
        float reach = L * ease(t / 4), swing = 1 - 1.85f * smooth((t - 4.5f) / 9f), at = t / 8f, q = (f - at) / 0.22f;
        wx = 0.25f + f * reach; wy = -0.35f + 0.35f * f + 0.25f * sin(f * 9 - t * 0.9f) * f + 0.9f * sin(f * PI) * (1 - smooth((t - 4) / 8)); wz = 0.55f * (1 - f) + sin(f * PI * 0.92f) * 3.3f * swing;
        if (Math.abs(q) < 1 && at < 1.1f) { float a = q * PI, big = 1.25f * (1 - 0.4f * at) * smooth(t / 2.5f); wx -= sin(a) * big * 0.75f; wy += (1 + cos(a)) * big; wz += sin(a) * big * 0.35f; }
    }
    /** One long barbed lash of blood; what it takes runs back along it as beads. */
    private void whip(MagicMesh m, float t, float dur, float L) {
        float e = clamp(t / dur), left = 1 - smooth((e - 0.8f) / 0.2f);
        int n = 34;
        for (int i = 0; i < n; i++) { float f = i / (n - 1f); lash(f, t, L); X[i] = wx; Y[i] = wy; Z[i] = wz; W[i] = (0.34f * (1 - f) + 0.11f) * smooth(f * 7 + 0.2f) * (0.35f + 0.65f * left) * (1 + 0.14f * sin(f * 26 - t * 1.4f)); }
        tube(m, n, 8, left);
        for (int i = 3; i < n - 2; i += 3) { float s = i % 2 == 0 ? 1 : -1, l = 0.75f - 0.3f * i / n; needle(m, X[i], Y[i], Z[i], -0.3f * l, l * 0.6f, s * l, 0.13f, i, left); }
        float x = X[n - 1], y = Y[n - 1], z = Z[n - 1];
        for (int i = 0; i < 3; i++) { float a = TAU * i / 3 + 0.5f; needle(m, x, y, z, 0.75f, cos(a) * 0.65f, sin(a) * 0.65f, 0.18f, a, left); }
        needle(m, x, y, z, 1.3f, 0, 0, 0.24f, 0.3f, left);
        if (t > 2 && t < 13) {                                                                       // the air it has cut
            int c = 17; float fade = (1 - smooth((t - 9) / 4)) * smooth((t - 2) / 2);
            for (int k = 0; k < 2; k++) for (int i = 0; i < c; i++) { float f = i / (c - 1f); lash(f, t - k * 1.7f, L); m.node(wx, wy, wz, 0.4f, 0.4f, alpha(k == 0 ? RIM : 0xFF5A0412, (k == 0 ? 0.55f : 0) * fade * f)); }
            m.net(SOFT, false, c);
        }
        float crack = (t - 7.5f) / 8;
        if (crack > 0 && crack < 1) {
            splash(m, L, 0, 0, -1, 0.1f, 0, 2.5f, 1.0f, crack, 11, 5, 1);
            for (int i = 0; i < 8; i++) { float a = TAU * i / 8, o = 0.4f + 1.8f * ease(crack * 1.6f), l = 2.0f * (1 - crack); needle(m, L, sin(a) * o, cos(a) * o, l * 0.2f, sin(a) * l, cos(a) * l, 0.22f * (1 - crack), a, 1); }
            m.light(L, 0, 0, 1.7f, PINK, 1 - crack * 2);
        }
        for (int i = 0, k = m.some(7, 4); i < k; i++) { float f = 1 - ((t - 8) / 8f + i * 0.13f); if (f <= 0 || f >= 1 || t < 8) continue; int a = (int) (f * (n - 1)); blob(m, X[a], Y[a], Z[a], -1, 0, 0, 0.3f * left, 0.8f, t, i, 7, 1); }
        drops(m, L, 0, 0, 2.2f, 1.1f, 0.15f, (t - 7.5f) / 10, 14, 2, -1.4f, t);
    }

    /** Veins spread over the ground and beat; loose strands of blood twist up out of the whole area into a great whirl overhead, and the whirl is drawn off toward the caster. */
    private void drain(MagicMesh m, float t, float dur, float r) {
        float e = clamp(t / dur), left = 1 - smooth((e - 0.84f) / 0.16f), grow = ease(t / 9), pull = smooth((e - 0.62f) / 0.3f), beat = Math.max(0, sin(t * 0.62f)); beat *= beat;
        pool(m, 0, 0, 0, r * 0.3f * grow * (1 + 0.12f * beat), t, 4, left);
        for (int k = 0, n = m.some(8, 6); k < n; k++) {                                             // the veins
            float a = TAU * k / n + 0.3f * rnd(k, 1); int c = 9;
            for (int i = 0; i < c; i++) { float f = i / (c - 1f) * grow, b = a + 0.28f * sin(f * 8 + k * 2) * f; X[i] = cos(b) * r * f; Z[i] = sin(b) * r * f; Y[i] = 0.07f; W[i] = (0.36f - 0.3f * i / (c - 1f)) * (1 + 0.8f * clamp(1 - Math.abs(f - frac(t * 0.07f)) * 6)) * left; }
            tube(m, c, 5, left);
        }
        for (int k = 0; k < 2; k++) ring(m, 0, 0, 0, r, (t - 3 - k * 11) / 13f, 0.9f);
        for (int k = 0, n = m.some(11, 7); k < n; k++) {                                            // strands torn upward, each one loose
            float a = k * 2.39996f, q = r * (float) Math.sqrt((k + 0.6f) / n) * 0.95f, g = ease((t - 3 - 7 * rnd(k, 3)) / 8), climb = 0.9f * smooth((t - 8 - 7 * rnd(k, 3)) / 16); int c = 10;
            if (g < 0.1f) continue;
            for (int i = 0; i < c; i++) { float h = i / (c - 1f), f = h * g, up = climb + f * (1.9f + 0.9f * rnd(k, 4)), tw = f * 7 - t * 0.55f + k, in = 1 - 0.55f * clamp(up / 3.6f); X[i] = cos(a) * q * in + 0.36f * cos(tw) * f - 0.45f * up * pull; Z[i] = sin(a) * q * in + 0.36f * sin(tw) * f; Y[i] = 0.05f + up * (i == 0 ? Math.min(1, climb * 3 + 0.05f) : 1); W[i] = (0.38f * sin(PI * Math.min(1, h * 0.85f + 0.08f))) * left + 0.006f; }
            tube(m, c, 5, left);
            needle(m, X[c - 1], Y[c - 1], Z[c - 1], (X[c - 1] - X[c - 2]) * 2, (Y[c - 1] - Y[c - 2]) * 2, (Z[c - 1] - Z[c - 2]) * 2, 0.16f * g * left, k, left);
        }
        float hx = -1.0f, hy = 4.3f, size = ease((t - 8) / 14) * (1 - pull) * left;
        if (size > 0.05f) {                                                                         // the whirl
            for (int k = 0; k < 3; k++) { int c = 16; for (int i = 0; i < c; i++) { float f = i / (c - 1f), a = TAU * k / 3 + t * 0.45f - f * 4.6f, o = 3.2f * f * size + 0.12f; X[i] = hx + cos(a) * o; Z[i] = sin(a) * o; Y[i] = hy - 1.3f + 2.2f * f * f + 0.12f * sin(a * 2); W[i] = (0.85f * (1 - f) + 0.05f) * size; } tube(m, c, 6, left); needle(m, X[c - 1], Y[c - 1], Z[c - 1], (X[c - 1] - X[c - 2]) * 2, -0.1f, (Z[c - 1] - Z[c - 2]) * 2, 0.1f * size, k, left); }
            blob(m, hx, hy - 1.1f, 0, 0, 1, 0, 0.62f * size * (1 + 0.2f * beat), 0.7f, t, 5, 14, 1);
        }
        if (pull > 0) {                                                                             // off to the caster
            int c = 14; for (int i = 0; i < c; i++) { float f = i / (c - 1f), x = hx - f * 6f * pull; X[i] = x; Y[i] = hy - 2.6f * f * f * pull + 0.18f * sin(f * 12 - t); Z[i] = 0.25f * sin(f * 9 - t * 0.8f); W[i] = (0.55f * (1 - f) + 0.06f) * (1 - smooth((e - 0.9f) / 0.1f)) * (1 + 0.3f * sin(f * 15 - t * 1.6f)) * Math.min(1, pull * 3); }
            tube(m, c, 8, 1);
        }
        for (int i = 0, n = m.some(26, 10); i < n; i++) { float f = frac(t * 0.035f + rnd(i, 6)), a = i * 2.39996f, q = r * (float) Math.sqrt((i + 0.5f) / n) * (1 - 0.3f * f); blob(m, cos(a) * q - 1.4f * f * f, 0.15f + 3.2f * f, sin(a) * q, -0.4f * f, -1, 0, 0.11f * sin(f * PI) * left * grow, 1.3f, t, i, 5, 1); }
    }

    // ------------------------------------------------------------------ Red Beast
    /** The Red Beast rises over the caster's right shoulder out of a pool, tied to him by cords of blood: upper body only, no eyes, a mouth that gapes, and its great claws rake round him. */
    private void beast(MagicMesh m, float t, float dur, float p) {
        float rise = ease(t / 12), melt = smooth((t - dur + 16) / 16), grow = rise * (1 - melt), foot = -0.98f, s = 0.047f * p * (0.35f + 0.65f * grow);
        float bx = 0.4f, bz = 2.8f, by = 0.35f - 2.2f * (1 - rise) - 1.8f * melt + 0.1f * sin(t * 0.21f);
        pool(m, 0.1f, foot, 0.7f, 2.3f * ease(t / 8) * (1 - smooth((t - dur + 6) / 6)), t, 2, 1);
        for (int k = 0; k < 3; k++) {                                                               // cords: from the pool and from his back into it
            int c = 10; for (int i = 0; i < c; i++) { float f = i / (c - 1f), sx = k == 0 ? -0.25f : bx + (k == 1 ? 0.4f : -0.5f), sy = k == 0 ? 0.1f : foot, sz = k == 0 ? 0.2f : bz - (k == 1 ? 0.5f : -0.3f); X[i] = mix(sx, bx, f) - 0.3f * sin(f * PI); Y[i] = mix(sy, by + 0.45f, f) + (k == 0 ? 0.3f * sin(f * PI) : 0); Z[i] = mix(sz, bz, f) + 0.12f * sin(f * 7 + t * 0.25f + k) * (1 - f); W[i] = (k == 0 ? 0.13f : 0.24f - 0.1f * sin(f * PI)) * (0.3f + 0.7f * grow) * (1 + 0.15f * sin(f * 14 - t * 0.8f)); }
            tube(m, c, 6, 1 - smooth((t - dur + 8) / 8));
        }
        float phase = frac(t / 20f) * 2, swipeA = smooth(clamp(phase) * 1.3f), swipeB = smooth(clamp(phase - 1) * 1.3f), wind = smooth((t - 6) / 8);
        float ya = (phase < 1 ? mix(1.3f, -0.85f, swipeA) : mix(-0.85f, 1.3f, smooth(phase - 1))) * wind, yb = (phase >= 1 ? mix(-1.5f, 0.55f, swipeB) : mix(0.55f, -1.5f, smooth(phase))) * wind;
        float roar = 0.35f + 0.25f * sin(t * 0.33f) + 0.3f * Math.max(0, sin(t * PI / 10));
        PaintFigure.rest();
        PaintFigure.bend(0, 0.10f + 0.06f * sin(t * PI / 10), (ya + yb) * 0.12f, 0);
        PaintFigure.bend(1, -0.12f, -(ya + yb) * 0.15f, 0.06f * sin(t * 0.17f)); PaintFigure.bend(2, roar, 0, 0);
        PaintFigure.bend(3, -0.85f - 0.25f * sin(phase * PI), ya, 0.45f); PaintFigure.bend(4, -0.55f, 0, -0.15f); PaintFigure.bend(5, -0.25f, 0, 0);
        PaintFigure.bend(6, -0.75f - 0.3f * sin((phase - 1) * PI), yb, -0.6f); PaintFigure.bend(7, -0.5f, 0, 0.2f); PaintFigure.bend(8, -0.25f, 0, 0);
        MONSTER.draw(m, bx, by, bz, s, PI / 2 + 0.22f, 0.06f, -99, 99, 0.1f, alpha(WHITE, 1 - smooth((t - dur + 9) / 9)));
        for (int i = 0, n = m.some(10, 5); i < n; i++) { float f = frac(t * 0.045f + rnd(i, 1)); blob(m, bx + 2.0f * (rnd(i, 2) - 0.5f), by + 2.2f - 3.4f * f * f, bz + 2.6f * (rnd(i, 3) - 0.5f), 0, -1, 0, 0.11f * grow * (1 - f), 1.2f, t, i, 5, 1); }
        if (t > 10 && melt < 0.5f) {                                                                // the rake: three claw lines on the ground side of him, right then left
            float q = phase < 1 ? phase : phase - 1, way = phase < 1 ? 1 : -1, head = way * mix(2.2f, -1.6f, smooth(q * 1.3f)), show = 1 - smooth((q - 0.55f) / 0.45f);
            for (int k = 0; k < 3; k++) {
                int c = 14; float o = (1.45f + 0.24f * k) * p, y = -0.35f - 0.2f * k;
                for (int i = 0; i < c; i++) { float f = i / (c - 1f), a = head + way * 2.1f * (1 - f); m.point(cos(a) * o, y + 0.25f * (1 - f), sin(a) * o, (0.02f + 0.17f * sin(PI * Math.min(1, f * 0.9f + 0.06f))) * show, alpha(blend(HARD, TIP, f * f), show * f * 1.6f)); }
                m.ribbon(RIBBON, false, 0, 0.5f);
            }
        }
        if (t < 14) splash(m, bx, foot, bz, 0, 1, 0, 2.0f, 1.6f, t / 14, 10, 4, 1);
        if (melt > 0) splash(m, bx, foot, bz, 0, 1, 0, 1.8f, 1.2f, melt * 0.96f, 9, 6, 1);
    }

    /** The beast's long reach, every two seconds: three claw cuts of blood that fly out the way the caster looks. */
    private void claws(MagicMesh m, float t, float dur, float L) {
        float e = clamp(t / dur), x = 1.4f + (L - 1.4f) * ease(e * 1.5f), left = 1 - smooth((e - 0.6f) / 0.4f), grow = ease(e * 4);
        for (int k = -1; k <= 1; k++) {
            int c = 13;
            for (int i = 0; i < c; i++) { float f = i / (c - 1f), u = f * 2 - 1; X[i] = x - 1.5f * u * u - 0.25f * k * k + 0.4f * (f - 0.5f); Y[i] = (-u * 1.7f) * grow + 0.2f; Z[i] = (k * 0.95f + u * 0.9f) * grow; W[i] = 0.34f * sin(PI * f) * (1 - 0.6f * e) + 0.01f; }
            tube(m, c, 6, left);
            needle(m, X[c - 1], Y[c - 1], Z[c - 1], 0.45f, -0.6f * grow, 0.35f * grow, 0.1f, k, left);
            for (int i = 0; i < c; i++) { float f = i / (c - 1f); m.point(X[i] - 0.55f, Y[i], Z[i], W[i] * 1.5f, alpha(0xFF7A0614, 0.75f * left)); }
            m.ribbon(SOFT, false, 0, 0.5f);
        }
        drops(m, x, 0, 0, 1.4f, 0.8f, 0.09f, (e - 0.3f) / 0.7f, 10, 8, -1.4f, t);
    }

    // ------------------------------------------------------------------ Herd of Red Beasts
    /** A great pool, and out of it five small beasts that lope round and across it on their claws, a smear of blood behind each. */
    private void herd(MagicMesh m, float t, float dur, float r) {
        float melt = smooth((t - dur + 12) / 12), left = 1 - smooth((t - dur + 6) / 6);
        pool(m, 0, 0, 0, r * ease(t / 14), t, 9, left);
        splash(m, 0, 0.05f, 0, 0, 1, 0, r * 0.3f, 2.2f, t / 20, 11, 1, 1);
        for (int k = 0; k < 2; k++) ring(m, 0, 0.04f, 0, r * 1.02f, frac(t / 24f + k * 0.5f), 0.8f * left);
        int herd = m.some(6, 4);
        for (int k = 0; k < herd; k++) {
            float born = 3 + k * 2.2f, g = ease((t - born) / 8) * (1 - melt); if (g <= 0.02f) continue;
            float o = r * (0.3f + 0.62f * ((k * 5 + 2) % herd + 0.5f) / herd), way = k % 2 == 0 ? 1 : -1, w = way * 0.30f / Math.max(1.5f, o) * 1.0f, a = k * TAU / herd * 1.0f + 0.4f + w * t;
            float x = cos(a) * o, z = sin(a) * o, step = t * 0.85f + k * 1.7f, hop = Math.abs(sin(step)) * 0.7f;
            float yaw = (float) Math.atan2(-sin(a) * way, cos(a) * way), s = 0.19f * (0.5f + 0.5f * g) * (r / 7f);
            int c = 11; for (int i = 0; i < c; i++) { float f = i / (c - 1f), b = a - way * f * 3.6f / o; X[i] = cos(b) * o; Z[i] = sin(b) * o; m.point(X[i], 0.09f, Z[i], (0.55f * (1 - f) + 0.04f) * g, alpha(f < 0.35f ? 0xFFC41228 : 0xFF7A0716, 1 - f * 0.7f)); }
            m.blade(RIBBON, false, 0, 0.5f, cos(a), 0, sin(a));
            PaintFigure.rest(); PaintFigure.bend(1, 0.25f + 0.3f * Math.max(0, sin(step * 0.7f)), 0, 0); PaintFigure.bend(2, -0.85f * sin(step), 0, 0.12f); PaintFigure.bend(3, -0.85f * sin(step + 1.2f), 0, -0.12f); PaintFigure.bend(4, 0.15f * sin(step), 0.45f * sin(step * 0.8f), 0);
            PUP.draw(m, x, hop - 1.5f * (1 - g), z, s, yaw, 0.12f * cos(step), 0, 99, 0.15f, alpha(WHITE, clamp(g * 2.5f)));
            splash(m, x, 0.05f, z, 0, 1, 0, 1.8f, 2.0f, (t - born) / 13, 8, k, 1);
            float land = frac(step / PI); if (t > born + 6) drops(m, x, 0.1f, z, 0.9f, 0.6f, 0.09f, land, 5, k, 0.02f, t);
        }
    }

    /** Now and then one of them leaps down on a spot out of the air. */
    private void pounce(MagicMesh m, float t, float dur, float L) {
        float e = clamp(t / dur), go = clamp(e / 0.62f), x = L * go * go * 0.6f + L * go * 0.4f, hit = clamp((e - 0.62f) / 0.38f);
        for (int k = -1; k <= 1; k++) { int c = 10; for (int i = 0; i < c; i++) { float f = i / (c - 1f), at = x * f; X[i] = at; Y[i] = k == 0 ? 0.15f * sin(at * 2 - t) : -0.1f; Z[i] = k * (0.35f + 0.7f * sin(f * PI)); W[i] = (0.03f + (k == 0 ? 0.34f : 0.13f) * f) * (1 - hit); } tube(m, c, 6, 1); }
        if (hit < 0.7f) { PaintFigure.rest(); PaintFigure.bend(1, 0.7f, 0, 0); PaintFigure.bend(2, -1.4f, 0, 0.4f); PaintFigure.bend(3, -1.4f, 0, -0.4f); PUP.draw(m, x - 0.3f, -0.9f, 0, 0.15f * (1 - hit * 0.7f), PI / 2, 0, -99, 99, 0.1f, WHITE); }
        if (hit > 0) { splash(m, L, 0, 0, -1, 0, 0, 2.3f, 1.5f, hit, 11, 2, 1); drops(m, L, 0, 0, 2.2f, 1.4f, 0.12f, hit, 10, 3, -2, t); }
    }

    // ------------------------------------------------------------------ Jets of Blood
    /** Three hard streams under pressure, from either side and over the head, that draw together down the lane; rings of force run out along them and they break in spray at the end. */
    private void jets(MagicMesh m, float t, float dur, float L) {
        float e = clamp(t / dur), head = 0.4f + (L - 0.4f) * ease(t / 6), tail = (L - 1) * smooth((e - 0.68f) / 0.32f), left = 1 - smooth((e - 0.9f) / 0.1f);
        for (int k = 0; k < 3; k++) {
            float z0 = k == 2 ? 0 : (k * 2 - 1) * 1.35f, y0 = k == 2 ? 1.25f : -0.25f, z1 = k == 2 ? 0 : (k * 2 - 1) * 0.85f, y1 = k == 2 ? 0.75f : -0.1f;
            int n = 20;
            for (int i = 0; i < n; i++) {
                float f = i / (n - 1f), at = mix(Math.max(-0.1f, tail), head, f), q = smooth(at / L * 1.4f);
                X[i] = at; Y[i] = mix(y0, y1, q) + 0.04f * sin(at * 2.6f - t * 2 + k); Z[i] = mix(z0, z1, q) + 0.04f * cos(at * 2.2f - t * 2 + k);
                W[i] = (0.11f + 0.19f * at / L) * (1 + 0.28f * Math.max(0, sin(at * 2.4f - t * 1.9f + k * 2))) * smooth(f * 5 + 0.3f) * (i == n - 1 ? 0.5f : 1) * left;
            }
            if (head - tail > 0.3f) tube(m, n, 7, 1);
            float a = X[n - 1], b = Y[n - 1], c = Z[n - 1];
            if (e < 0.75f) needle(m, a, b, c, 0.8f, 0, 0, 0.3f, t + k, 1);
            splash(m, 0.15f, y0, z0, 1, 0, 0, 0.5f, 0.35f, (t - k * 0.6f) / 8, 7, k, 1);
            for (int j = 0; j < 2; j++) {                                                           // rings of force
                float at = frac(t / 7f + j * 0.5f + k * 0.17f) * L, q = smooth(at / L * 1.4f), y = mix(y0, y1, q), z = mix(z0, z1, q), rr = 0.34f + 0.2f * at / L;
                if (at < 0.8f || at > head || at < tail) continue;
                for (int i = 0; i <= 12; i++) { float an = TAU * i / 12; m.point(at, y + cos(an) * rr, z + sin(an) * rr, 0.05f, alpha(PINK, 0.9f * left)); }
                m.ribbon(RIBBON, false, 0, 0.5f);
            }
        }
        float h = (t - 6) / (dur - 6);
        if (h > 0 && h < 1) {
            splash(m, L, 0, 0, -1, 0.1f, 0, 2.4f, 1.1f, h, 12, 7, 1);
            for (int i = 0, n = m.some(22, 10); i < n; i++) { float a = i * 2.39996f, f = frac(t * 0.11f + rnd(i, 1)), q = 1.5f * f * (0.4f + rnd(i, 2)); blob(m, L + f * 2.2f, sin(a) * q - f * f, cos(a) * q, 1, sin(a) * 0.6f - f, cos(a) * 0.6f, 0.13f * (1 - f) * left, 2, t, i, 5, 1); }
        }
    }

    // ------------------------------------------------------------------ Blood Spikes (from the feet, along the ground)
    /** Spikes of hardened blood stab up one after another along a lane, leaning forward and out, each bigger than the last. */
    private void spikes(MagicMesh m, float t, float dur, float L) {
        float e = clamp(t / dur), melt = smooth((e - 0.76f) / 0.24f), left = 1 - smooth((e - 0.9f) / 0.1f), run = 0.5f + (L - 0.5f) * clamp(t / 7);
        int c = 14; for (int i = 0; i < c; i++) { float f = i / (c - 1f); m.point(mix(0.3f, run, f), 0.06f, 0.12f * sin(f * 17), (0.2f + 0.75f * f) * (1 - melt), alpha(i % 2 == 0 ? 0xFF8A0818 : 0xFF66040F, left)); }
        m.blade(RIBBON, false, 0, 0.5f, 0, 0, 1);
        int n = m.some(11, 8);
        PaintFigure.rest();
        for (int i = 0; i < n; i++) {
            float f = (i + 0.5f) / n, born = 0.3f + 6.5f * f, g = ease((t - born) / 2.6f) * (1 - melt); if (g <= 0.02f) continue;
            float side = i % 2 == 0 ? 1 : -1, x = 0.7f + (L - 0.9f) * f, z = side * (0.55f + 0.35f * rnd(i, 1) + 0.25f * (1 - f)), s = (0.055f + 0.065f * f) * (i == n - 1 ? 1.2f : 1);
            SPIKE.draw(m, x, -0.1f - 1.2f * (1 - g), z, s * (0.6f + 0.4f * g), (float) Math.atan2(1, side * 0.9f), 0.42f, 0, 99, 0.05f, alpha(WHITE, left));
            if (i % 2 == 1 || i == n - 1) SPIKE.draw(m, x - 0.35f, -0.1f - 1.0f * (1 - g), -z * 1.5f, s * 0.6f * (0.6f + 0.4f * g), (float) Math.atan2(0.3f, -side), 0.55f, 0, 99, 0.05f, alpha(WHITE, left));
            splash(m, x, 0.05f, z, 0, 1, 0, 0.55f + 0.5f * f, 0.5f, (t - born) / 9, 6, i, 1);
        }
        drops(m, L, 0.6f, 0, 1.6f, 1.2f, 0.11f, (t - 7) / (dur - 7), 14, 4, 0.05f, t);
    }

    // ------------------------------------------------------------------ Blood Surge (from the middle of the body, ground at -1)
    private static final float[] CURL_X = {-3.3f, -2.0f, -1.1f, -0.45f, 0.2f, 0.9f, 1.45f, 1.55f, 1.2f}, CURL_Y = {0.02f, 0.3f, 0.95f, 1.8f, 2.35f, 2.15f, 1.55f, 1.12f, 1.18f};
    private static final float[] CLAW_X = {-3.1f, -2.4f, -1.6f, -0.7f, 0.25f, 1.1f, 1.7f, 1.95f, 1.8f}, CLAW_Y = {0, 0.2f, 0.53f, 0.85f, 1, 0.94f, 0.76f, 0.56f, 0.4f},
            CLAW_W = {0.08f, 0.2f, 0.29f, 0.36f, 0.4f, 0.37f, 0.29f, 0.18f, 0.08f};
    private static float part(float u) { return 0.55f + 0.45f * clamp(u * u * 2.4f); }          // the wave parts round him, so he sees ahead
    /** A breaking wave of blood rolls along the dash and carries him: curled crest, bright lip, foam of drops, a slick behind. */
    private void surge(MagicMesh m, float t, float dur, float L) {
        float e = clamp(t / dur), at = 0.3f + (L - 0.6f) * ease(t / (0.6f * dur)), g = ease(t / 3) * (1 - smooth((e - 0.62f) / 0.38f)), left = 1 - smooth((e - 0.88f) / 0.12f), foot = -1;
        int n = m.some(15, 10);
        for (int j = 0; j < CURL_X.length; j++) for (int i = 0; i <= n; i++) {
            float u = i / (float) n * 2 - 1, fall = 1 - u * u * u * u, x = at + CURL_X[j] * (0.6f + 0.4f * fall) - 0.9f * u * u, y = foot + 0.8f * CURL_Y[j] * g * part(u) * (1 + 0.09f * sin(u * 9 + t * 0.9f)), z = u * (2.0f + 0.25f * (CURL_X[j] < -1 ? 1 : 0));
            int col = j == 0 ? 0xFF4A030C : j == 1 ? 0xFF7A0716 : j == 2 ? RED : j == 3 ? 0xFFC0122A : j == 4 ? RIM : j == 5 ? PINK : j == 6 ? RIM : DEEP;
            if (j > 0 && j < 4 && sin(u * 14 + j * 0.8f - t * 0.6f) > 0.55f) col = blend(col, DEEP, 0.7f);
            if (j == 5 && i % 2 == 0) col = GLOSS;
            m.node(x, y, z, 0.4f, 0.4f, alpha(col, left));
        }
        m.net(MOON, false, n + 1);
        for (int i = 0; i <= n; i++) { float u = i / (float) n * 2 - 1, fall = 1 - u * u * u * u; m.point(at + CURL_X[4] * (0.6f + 0.4f * fall) - 0.9f * u * u, foot + (0.8f * CURL_Y[4] * part(u) * (1 + 0.09f * sin(u * 9 + t * 0.9f)) + 0.12f + 0.22f * sin(u * 13 - t * 1.3f)) * g, u * 2.1f, 0.2f * g, alpha(i % 3 == 0 ? GLOSS : PINK, left)); }
        m.ribbon(RIBBON, false, 0, 0.5f);
        drops(m, at, foot + 2.2f * g, 0, 2.6f, 1.3f, 0.17f * g, t / (0.8f * dur), 18, 9, foot, t);
        for (int i = 1, c = m.some(9, 7); i < c; i++) {                                              // the hooked foam on its lip
            float u = i / (float) c * 2 - 1, fall = 1 - u * u * u * u, x = at + 1.2f * (0.6f + 0.4f * fall) - 0.9f * u * u, y = foot + 1.55f * g * part(u), z = u * 2.0f, h = 0.6f + 0.4f * sin(i * 2.3f + t * 0.8f);
            needle(m, x - 0.45f, y + 0.55f * g, z, 0.85f * g * h, 0.12f, u * 0.2f, 0.2f * g, i, left); needle(m, x, y, z, 0.6f * g * h, -0.55f * g * h, u * 0.15f, 0.14f * g, i, left);
        }
        for (int k = -1; k <= 1; k += 2) {                                                          // the slick and the two curls at its ends
            int c = 9; for (int i = 0; i < c; i++) { float f = i / (c - 1f); m.point(mix(0.2f, at - 0.8f, f), foot + 0.08f, k * (0.3f + 0.9f * f), 0.75f * f * (0.3f + 0.7f * g) + 0.05f, alpha(f > 0.6f ? 0xFFB00E22 : 0xFF55040E, left)); }
            m.blade(RIBBON, false, 0, 0.5f, 0, 0, 1);
        }
        for (int k = -2; k <= 2; k++) {                                                             // its claws: up from behind, over, and hooking down in front
            float high = (k == 0 ? 3.8f : k % 2 == 0 ? 2.9f : 2.3f) * g * (1 + 0.1f * sin(t * 0.9f + k * 2)), fat = (0.3f + 0.7f * g) * (k == 0 ? 0.85f : k % 2 == 0 ? 0.7f : 0.52f); int c = CLAW_X.length;
            for (int i = 0; i < c; i++) { X[i] = at + CLAW_X[i] - 0.55f * Math.abs(k) + (k % 2 == 0 ? 0 : 0.8f); Y[i] = foot + 0.05f + CLAW_Y[i] * high; Z[i] = k * (1.0f + 0.09f * i); W[i] = CLAW_W[i] * fat; }
            tube(m, c, 6, left);
            needle(m, X[c - 1], Y[c - 1], Z[c - 1], 0.45f * g, -0.55f * g, k * 0.15f, 0.17f * fat, k, left);
            for (int i = 2; i < c - 1; i += 2) needle(m, X[i], Y[i], Z[i], -0.6f * g, 0.45f * g, k * 0.12f, 0.15f * fat, i, left);
            for (int i = 1; i < c; i++) m.point(X[i], Y[i] + W[i] * 1.1f, Z[i], (0.05f + 0.07f * sin(PI * i / c)) * g, alpha(i % 3 == 0 ? GLOSS : PINK, left));
            m.ribbon(RIBBON, false, 0, 0.5f);
        }
        pool(m, at - 0.6f, foot, 0, 1.7f * g, t, 5, left);
        for (int i = 0, k = m.some(18, 8); i < k; i++) { float f = frac(t * 0.09f + rnd(i, 1)), u = rnd(i, 2) * 2 - 1; blob(m, at + 0.8f - 2.6f * f, foot + (2.0f + 0.9f * sin(PI * f)) * g * (1 - u * u * 0.5f) - 1.6f * f * f, u * 2.1f, -1, 0.7f - 2 * f, u * 0.3f, 0.13f * g * (1 - f), 1.5f, t, i, 5, 1); }
        float h = (t - 0.55f * dur) / (0.45f * dur);
        if (h > 0 && h < 1) { splash(m, L + 0.6f, foot, 0, 0, 1, 0, 1.9f, 0.9f, h, 11, 3, 1); drops(m, L + 0.8f, foot + 0.5f, 0, 2.2f, 1.1f, 0.12f, h, 14, 6, foot, t); }
    }

    // ------------------------------------------------------------------ Scaffold of Fresh Blood
    /** A flood soaks the ground, crosses of blood rise out of it all round and throw bands about whoever stands among them. */
    private void scaffold(MagicMesh m, float t, float dur, float r) {
        float sink = smooth((t - dur + 12) / 12), left = 1 - smooth((t - dur + 6) / 6);
        pool(m, 0, 0, 0, r * ease(t / 9), t, 1, left);
        for (int k = 0; k < 2; k++) ring(m, 0, 0.02f, 0, r, (t - k * 7) / 14, 1.0f);
        int n = 5; float o = r * 0.8f, s = 0.128f * (r / 4f);
        PaintFigure.rest();
        for (int k = 0; k < n; k++) {
            float a = TAU * k / n + 0.62f, born = 3 + k * 1.3f, g = ease((t - born) / 7) * (1 - sink), x = cos(a) * o, z = sin(a) * o;
            if (g <= 0.02f) continue;
            CROSS.draw(m, x, -36 * s * (1 - g), z, s * (k % 2 == 0 ? 1.08f : 0.94f), (float) Math.atan2(-x, -z), 0.1f, 0, 99, 0.05f, alpha(WHITE, left * clamp(g * 3)));
            splash(m, x, 0.05f, z, 0, 1, 0, 0.9f, 0.8f, (t - born) / 14, 8, k, 1);
            float drip = frac(t * 0.03f + rnd(k, 1)); blob(m, x + 0.8f * s * 8 * sin(a), Math.max(0.1f, 19 * s * g - 2.2f * drip * drip), z - 0.8f * s * 8 * cos(a), 0, -1, 0, 0.11f * g * (1 - drip * 0.5f), 1.3f, t, k, 6, 1);
            float bind = ease((t - 12 - k) / 7) * (1 - sink); if (bind <= 0) continue;
            float b = a + TAU / n; int c = 9;                                                       // a chain of blood to the next, and a band thrown inward
            for (int i = 0; i < c; i++) { float f = i / (c - 1f) * bind; X[i] = mix(x, cos(b) * o, f); Z[i] = mix(z, sin(b) * o, f); Y[i] = 9 * s - 0.55f * sin(f * PI); W[i] = 0.075f * (1 + 0.5f * clamp(1 - Math.abs(frac(f * 3 - t * 0.04f) - 0.5f) * 5)); }
            tube(m, c, 5, left);
            if (k % 2 == 0) { c = 10; for (int i = 0; i < c; i++) { float f = i / (c - 1f) * bind, q = mix(o, 0.55f, f), an = a + f * 1.2f + t * 0.02f; X[i] = cos(an) * q; Z[i] = sin(an) * q; Y[i] = mix(20 * s, 0.5f + 0.3f * k, f); W[i] = 0.12f - 0.05f * f; } tube(m, c, 5, left); }
        }
        float hold = ease((t - 16) / 8) * (1 - sink);
        for (int k = 0; k < 1; k++) if (hold > 0) { int c = 17; for (int i = 0; i < c; i++) { float a = TAU * i / (c - 1f) * hold + t * (k == 0 ? 0.08f : -0.06f) + k * 2; X[i] = cos(a) * 0.62f; Z[i] = sin(a) * 0.62f; Y[i] = 0.7f + 0.65f * k + 0.1f * sin(a * 2); W[i] = 0.085f; } tube(m, c, 5, left); }
        drops(m, 0, 0.1f, 0, r, 1.8f, 0.12f, t / 18, 22, 2, 0.02f, t);
    }

    // ------------------------------------------------------------------ Puppet Bloodflow
    /** A great hand of blood hangs over the foe, a string from every finger to head, wrists and knees, and jerks them; the caster's own threads run up into it from either side. */
    private void puppet(MagicMesh m, float t, float dur, float L) {
        float in = ease(t / 7), left = 1 - smooth((t - dur + 7) / 7), jerk = sin(t * 0.55f) * sin(t * 0.17f + 1);
        float s = 0.21f, hx = L + 0.2f, hy = 3.65f + 1.2f * (1 - in) + 0.14f * jerk, hz = 0.14f * sin(t * 0.21f), tx = L, floor = -1.55f;
        PaintFigure.rest();
        for (int k = 0; k < 4; k++) PaintFigure.bend(k + 1, -0.2f + 0.32f * sin(t * 0.55f + k * 1.6f), (k - 1.5f) * 0.24f, 0);
        PaintFigure.bend(5, 0.15f * jerk, 0, 0.1f * sin(t * 0.4f));
        HAND.draw(m, hx, hy, hz, s * (0.5f + 0.5f * in) * (0.4f + 0.6f * left), -PI / 2 + 0.3f, 1.35f, -99, 99, 0.1f, alpha(WHITE, left));
        float cy = cos(-PI / 2 + 0.3f), sn = sin(-PI / 2 + 0.3f), ct = cos(1.35f), st = sin(1.35f);
        for (int k = 0; k < 5; k++) {                                                               // finger to limb
            float mxx, myy, mzz;
            if (k < 4) { float ln = k == 1 || k == 2 ? 1 : 0.82f, a = -0.2f + 0.32f * sin(t * 0.55f + k * 1.6f), ry = -7 * ln - 3.5f, rz = 7 * ln; float out = ry * sin(a) + rz * cos(a), splay = (k - 1.5f) * 0.24f; mxx = (k < 1 ? -6.3f : k < 2 ? -2.1f : k < 3 ? 2.1f : 6.3f) + out * sin(splay); myy = -0.5f + ry * cos(a) - rz * sin(a); mzz = 5 + out * cos(splay); }
            else { mxx = -12f; myy = -10; mzz = 2.4f; }
            float y2 = myy * ct - mzz * st, z2 = myy * st + mzz * ct, ax = hx + (mxx * cy + z2 * sn) * s, ay = hy + y2 * s, az = hz + (-mxx * sn + z2 * cy) * s;
            float bx = tx, by = k == 0 ? -0.35f : k == 1 ? 0.45f : k == 2 ? -0.25f : k == 3 ? -0.35f : -1.15f, bz = k == 0 ? -0.45f : k == 1 ? 0 : k == 2 ? 0.1f : k == 3 ? 0.45f : -0.2f;
            by += 0.18f * jerk * (k % 2 == 0 ? 1 : -1); float grow = ease((t - 3 - k * 0.8f) / 6); int c = 9;
            for (int i = 0; i < c; i++) { float f = i / (c - 1f) * grow; X[i] = mix(ax, bx, f); Y[i] = mix(ay, by, f) - 0.1f * sin(f * PI) * (0.5f + 0.5f * sin(t * 0.8f + k)); Z[i] = mix(az, bz, f); W[i] = 0.035f + 0.075f * clamp(1 - Math.abs(f - frac(t * 0.05f + k * 0.21f)) * 7); }
            tube(m, c, 5, left);
            if (grow > 0.95f) { for (int i = 0; i <= 10; i++) { float a = TAU * i / 10 + t * 0.1f; m.point(bx + cos(a) * 0.19f, by + 0.05f * sin(a * 2), bz + sin(a) * 0.19f, 0.07f, alpha(i % 2 == 0 ? RIM : RED, left)); } m.ribbon(RIBBON, false, 0, 0.5f); }
        }
        pool(m, tx, floor, 0, 1.5f * ease(t / 10), t, 6, left);
        for (int k = 0; k < 2; k++) {                                                               // bands that run round the one it holds
            float g = ease((t - 8 - 3 * k) / 7); if (g <= 0) continue;
            int c = 15; for (int i = 0; i < c; i++) { float f = i / (c - 1f), a = f * TAU * g + t * (0.14f - 0.28f * k); X[i] = tx + cos(a) * 0.62f; Z[i] = sin(a) * 0.62f; Y[i] = -0.95f + 0.75f * k + 0.22f * sin(a); W[i] = 0.075f * sin(PI * Math.min(1, f * 0.9f + 0.05f)); }
            tube(m, c, 5, left);
        }
        float w = ease(t / 9);                                                                      // his threads
        for (int k = 0; k < 5; k++) {
            float u = (k - 2) / 2f; int c = 18; float z0 = 0.45f + u * 0.55f, y0 = -0.45f + 0.2f * (1 - u * u);
            for (int i = 0; i < c; i++) { float f = i / (c - 1f) * w; X[i] = mix(0.35f, hx + 1.6f, f); Z[i] = mix(z0, hz, f) + u * 2.0f * sin(f * PI); Y[i] = mix(y0, hy, f) + (1.3f - 0.7f * u * u) * sin(f * PI) + 0.08f * sin(f * 14 - t + k); W[i] = 0.022f + 0.055f * clamp(1 - Math.abs(f - frac(t * 0.055f + k * 0.33f)) * 8) + 0.02f * (1 - f); }
            tube(m, c, 4, left);
        }
        if (t > 8 && t < 22) splash(m, tx, floor, 0, 0, 1, 0, 1.1f, 1.0f, (t - 8) / 14, 8, 2, 1);
    }

    // ------------------------------------------------------------------ Curse-Breaking Blood Cocoon
    /** Veins climb out of a pool and weave a dark orb round him; it beats twice with light inside, then opens and lets the curse go off as pale motes. */
    private void cocoon(MagicMesh m, float t, float dur, float r) {
        float R2 = 0.95f * r, cyy = 1.1f, climb = ease(t / (0.28f * dur)), shut = smooth((t - 0.2f * dur) / (0.16f * dur)), open = smooth((t - 0.68f * dur) / (0.3f * dur)), left = 1 - smooth((open - 0.45f) / 0.55f);
        float beat = (float) (Math.exp(-sq((t - 0.45f * dur) / 2f)) + Math.exp(-sq((t - 0.6f * dur) / 2f)));
        float near = len(m.eye(0), m.eye(1) - cyy, m.eye(2)) < R2 * 1.4f ? 0.12f : 1;
        pool(m, 0, 0, 0, r * 1.45f * ease(t / 7), t, 3, 1 - smooth((t - dur + 8) / 8));
        float q = R2 * (1 + 0.09f * beat + 0.55f * open);
        for (int k = 0, v = m.some(8, 5); k < v; k++) {                                             // veins
            int c = 17; float a0 = TAU * k / v;
            for (int i = 0; i < c; i++) { float f = i / (c - 1f) * climb, th = f * PI * 0.97f, a = a0 + f * (k % 2 == 0 ? 2.6f : -2.2f) + open * 0.8f * f, rr = sin(th) * q + (1 - f) * (1 - f) * r * 0.5f; X[i] = cos(a) * rr; Z[i] = sin(a) * rr; Y[i] = cyy - cos(th) * q * (f < 0.3f ? mix(cyy / q, 1, f / 0.3f) : 1) + 0.04f; if (Y[i] < 0.04f) Y[i] = 0.04f; W[i] = (0.125f - 0.075f * i / (c - 1f)) * (1 + 0.5f * clamp(1 - Math.abs(f - frac(t * 0.05f + k * 0.13f)) * 6)) * (1 - open * 0.7f); }
            tube(m, c, 6, left * (near < 1 ? 0.6f : 1));
        }
        float skin = shut * (1 - open) * near;
        if (skin > 0.03f) {
            int n = m.some(18, 10), rows = m.some(10, 6);
            for (int k = 0; k <= rows; k++) for (int i = 0; i <= n; i++) {
                float a = PI * k / rows * shut, b = TAU * (i % n) / n, nx = cos(b) * sin(a), ny = -cos(a), nz = sin(b) * sin(a), x = nx * q * 0.97f, y = cyy + ny * q * 0.97f, z = nz * q * 0.97f;
                float vx = m.eye(0) - x, vy = m.eye(1) - y, vz = m.eye(2) - z, face = Math.abs(nx * vx + ny * vy + nz * vz) / Math.max(1e-4f, len(vx, vy, vz));
                int col = blend(0xFF30000A, 0xFF8A0618, clamp(0.3f + 0.5f * ny + beat)); if (face < 0.45f) col = blend(col, RIM, smooth((0.45f - face) / 0.4f));
                m.node(x, y, z, 0.5f, 0.5f, alpha(col, (0.36f + 0.45f * (1 - face) + 0.3f * clamp(beat)) * (1 - open)));
            }
            m.net(SOFT, false, n + 1);
            for (int k = 0, c = m.some(12, 6); k < c; k++) { float a = k * 2.39996f, u = -0.8f + 1.6f * (k + 0.5f) / c; for (int i = 0; i <= 8; i++) { float f = i / 8f, v = clamp(0.5f + 0.5f * u + 0.4f * (f - 0.5f)) * PI, b = a + (rnd(k, 3) - 0.5f) * 2.4f * f + 0.18f * sin(f * 8 + k), s = sin(v) * q; m.point(cos(b) * s, cyy - cos(v) * q, sin(b) * s, q * 0.035f * sin(PI * clamp(f * 0.96f + 0.02f)) + 0.004f, alpha(k % 3 == 0 ? GLOSS : PINK, skin * (0.55f + 0.45f * beat))); } m.ribbon(RIBBON, false, 0, 0.5f); }
            m.light(0, cyy, 0, q * 1.2f, PINK, clamp(beat) * near);
        }
        ring(m, 0, 0, 0, r * 2.2f, (t - 0.45f * dur) / 10, 0.45f); ring(m, 0, 0, 0, r * 2.6f, (t - 0.68f * dur) / 12, 0.6f);
        float free = (t - 0.68f * dur) / (0.32f * dur);
        if (free > 0 && free < 1) for (int i = 0, n = m.some(26, 10); i < n; i++) { float a = i * 2.39996f, o = R2 * (0.4f + 1.1f * rnd(i, 1)) * (1 + 0.5f * free), y = 0.2f + 1.6f * rnd(i, 2) + 2.2f * free; m.streak(SOFT, true, cos(a) * o, y - 0.3f, sin(a) * o, 0, 0.45f, 0, 0.09f, alpha(PINK, 0), alpha(i % 3 == 0 ? GLOSS : PINK, 1 - free)); }
    }
    private static float sq(float x) { return x * x; }

    // ------------------------------------------------------------------ Lifeblood Scythe
    private static float kx, ky, kz;
    /** A place on the leaning disc the scythe is swung in: angle {@code a} from straight up (+ to the right), {@code o} from the grip. */
    private static void arc(float a, float o, float grip) { float c = cos(a), n = sin(a); kx = grip + c * o * 0.65f; ky = Math.max(-1.42f, -0.35f + c * o * 0.76f); kz = 0.15f + n * o; }
    /** A scythe far taller than a man, shaped out of blood, swung in one great reaping arc from the right, overhead and down to the left, moving out as it goes; a crescent hangs where its edge has been. */
    private void scythe(MagicMesh m, float t, float dur, float L) {
        float e = clamp(t / dur), sw = smooth((t - 1.5f) / (0.5f * dur)), gone = smooth((e - 0.76f) / 0.24f), left = 1 - smooth((e - 0.82f) / 0.18f), R2 = L * 0.9f;
        float phi = 1.3f - 3.0f * sw, grip = 1.5f + 1.2f * sw, size = (0.55f + 0.45f * ease(t / 2.5f)) * (1 - 0.8f * gone);
        float c = cos(phi), n = sin(phi), dx = c * 0.65f, dy = c * 0.76f, dz = n, l = len(dx, dy, dz); dx /= l; dy /= l; dz /= l;
        float tip = (float) Math.acos(dy), yaw = (float) Math.atan2(dx, dz), mx = n * 0.65f, my = n * 0.76f, mz = -c;          // the way it is moving: the blade leads
        float e1 = mx * cos(yaw) - mz * sin(yaw), e3 = mx * cos(tip) * sin(yaw) - my * sin(tip) + mz * cos(tip) * cos(yaw);
        PaintFigure.rest(); PaintFigure.bend(0, 0, (float) Math.atan2(e1, e3), 0);
        if (e < 0.97f) BLADE.draw(m, grip, -0.35f, 0.15f, R2 / 50f * size, yaw, tip, -99, 99, 0.1f, WHITE);
        float back = Math.min(2.1f, 3.0f * sw) * (1 - 0.6f * smooth((e - 0.55f) / 0.4f));
        if (back > 0.05f) {
            int q = m.some(26, 14);
            for (int k = 0; k <= 4; k++) for (int i = 0; i <= q; i++) {
                float f = i / (float) q, u = k / 4f; arc(phi + back * (1 - f), mix(R2 - R2 * 0.34f * f, R2 + 0.15f, u), grip);
                int col = k == 4 ? PINK : k == 3 ? RIM : k == 2 ? RED : k == 1 ? 0xFF5C0410 : DEEP;
                m.node(kx, ky, kz, 0.4f, 0.4f, alpha(col, left * clamp(f * 1.8f) * (k == 0 ? 0 : k == 1 ? 0.7f : 1)));
            }
            m.net(MOON, false, q + 1);
            for (int i = 0; i <= 20; i++) { float f = i / 20f; arc(phi + back * (1 - f), R2 + 0.3f, grip); m.point(kx, ky, kz, 0.11f * f, alpha(GLOSS, left * f)); }
            m.ribbon(RIBBON, false, 0, 0.5f);
        }
        if (t > 4) for (int i = 0, q = m.some(20, 9); i < q; i++) {
            float f = (i + 0.5f) / q, a = 1.3f - 3.0f * f, age = (t - 4 - 6 * f) / 9; if (age <= 0 || age >= 1) continue;
            arc(a, R2 * (1.02f + 0.35f * age), 1.5f + 1.2f * f); blob(m, kx, ky - 1.5f * age * age + 0.5f * age, kz, 0.3f, cos(a) - 2 * age, sin(a), 0.2f * (1 - age), 1.6f, t, i, 5, 1);
        }
        splash(m, 1.5f, -0.35f, 0.15f, 1, 0, 0, 0.8f, 0.45f, t / 7, 8, 3, 1);
        if (sw > 0.04f && left > 0.04f) {                                                          // where it reaps
            int q = m.some(24, 12); float R3 = L * (0.8f + 0.2f * ease(t / 8)), to = 1.5f - 3.0f * sw;
            for (int k = 0; k <= 3; k++) for (int i = 0; i <= q; i++) {
                float f = i / (float) q, a = mix(1.5f, to, f), o = k == 0 ? R3 - 0.2f - 0.9f * f : k == 1 ? R3 - 0.2f - 0.4f * f : k == 2 ? R3 : R3 + 0.2f, h = k == 2 ? 0.45f * f * (1 - gone) : k == 1 ? 0.2f * f : 0;
                m.node(cos(a) * o, -1.38f + h, sin(a) * o, 0.4f, 0.4f, alpha(k == 0 ? DEEP : k == 1 ? RED : k == 2 ? (i % 4 == 0 ? PINK : RIM) : DEEP, left * clamp(f * 2.5f + 0.15f)));
            }
            m.net(MOON, false, q + 1);
            for (int i = 2; i < q; i += 3) { float f = i / (float) q, a = mix(1.5f, to, f); needle(m, cos(a) * R3, -1.38f + 0.4f * f, sin(a) * R3, cos(a) * 0.8f * f, 0.55f * f * (1 - gone), sin(a) * 0.8f * f, 0.17f * f, i, left); }
        }
    }

    // ------------------------------------------------------------------ Blood Frenzy (round him for twelve seconds)
    /** The blood runs hot: a ring bursts from him and drops rush back in; then four curved fangs of blood wheel round his middle and the ground beats like a heart. */
    private void frenzy(MagicMesh m, float t, float dur, float p) {
        float left = 1 - smooth((t - dur + 16) / 16), foot = -0.97f, start = clamp(t / 16);
        ring(m, 0, foot, 0, 3.2f * p, t / 16, 1.1f);
        splash(m, 0, foot, 0, 0, 1, 0, 1.3f * p, 1.7f * p, t / 18, 10, 2, 1);
        if (start < 1) for (int i = 0, n = m.some(18, 9); i < n; i++) { float a = i * 2.39996f, o = 2.8f * (1 - start * start) + 0.45f, y = foot + 0.2f + 1.3f * rnd(i, 1); blob(m, cos(a) * o, y, sin(a) * o, -cos(a), 0, -sin(a), 0.14f * sin(PI * Math.min(1, start * 0.9f + 0.1f)), 2.2f, t, i, 5, 1); }
        float beat = (t % 16 < 8 ? t % 16 : t % 16 - 4) / 9f; if (t > 14) ring(m, 0, foot, 0, 1.7f, beat, 0.35f * left);
        for (int k = 0; k < 4; k++) {
            float a0 = t * 0.27f + TAU * k / 4, g = ease((t - 6) / 10) * left; int c = 11; if (g <= 0.02f) continue;
            for (int i = 0; i < c; i++) { float f = i / (c - 1f), a = a0 - 1.25f * (1 - f), o = (0.98f + 0.14f * sin(f * PI)) * p; X[i] = cos(a) * o; Z[i] = sin(a) * o; Y[i] = -0.55f + 0.34f * (k % 2) + 0.55f * f * f - 0.1f; W[i] = (0.17f * sin(PI * Math.min(1, f * 0.82f + 0.02f)) + 0.008f) * g; }
            tube(m, c, 5, left);
            needle(m, X[c - 1], Y[c - 1], Z[c - 1], (X[c - 1] - X[c - 2]) * 1.6f, 0.34f, (Z[c - 1] - Z[c - 2]) * 1.6f, 0.085f * g, k, left);
        }
        for (int k = 0; k < 2; k++) {                                                               // two hot strands that climb him
            int c = 14; for (int i = 0; i < c; i++) { float f = i / (c - 1f), a = -t * 0.2f + f * 4.6f + PI * k, o = 0.68f * p - 0.12f * f; m.point(cos(a) * o, foot + 1.35f * f, sin(a) * o, 0.06f * sin(PI * f) * ease(t / 12), alpha(blend(RIM, PINK, f), 0.9f * left)); }
            m.ribbon(RIBBON, false, 0, 0.5f);
        }
        for (int i = 0, n = m.some(8, 4); i < n; i++) { float f = frac(t * 0.05f + rnd(i, 2)), a = i * 2.4f; if (t > 12) blob(m, cos(a) * 0.8f, foot + 1.5f * f, sin(a) * 0.8f, 0, -1, 0, 0.07f * sin(PI * f) * left, 1.6f, t, i, 5, 1); }
        pool(m, 0, foot, 0, 1.25f * ease(t / 9), t, 8, left);
    }

    // ------------------------------------------------------------------ Crimson Thorn Sigil
    /** A sigil of blood is written on the ground (two rings and a seven-pointed star); briars of blood, hooked and barbed, lash up out of it wave after wave. */
    private void thorns(MagicMesh m, float t, float dur, float r) {
        float draw = ease(t / 10), left = 1 - smooth((t - dur + 9) / 9), turn = t * 0.012f;
        for (int k = 0; k < 2; k++) { int n = k == 0 ? 37 : 25; float o = r * (k == 0 ? 0.97f : 0.46f); for (int i = 0; i < n; i++) { float a = TAU * i / (n - 1f) * draw * (k == 0 ? 1 : -1) + turn; X[i] = cos(a) * o; Z[i] = sin(a) * o; Y[i] = 0.07f; W[i] = (k == 0 ? 0.16f : 0.11f) * left + 0.01f; } tube(m, n, 5, left); }
        for (int k = 0; k < 7; k++) {                                                               // the star
            float a = TAU * k / 7 + turn, b = TAU * (k + 3) / 7 + turn; int c = 5;
            for (int i = 0; i < c; i++) { float f = i / (c - 1f) * draw; m.point(mix(cos(a), cos(b), f) * r * 0.95f, 0.055f, mix(sin(a), sin(b), f) * r * 0.95f, 0.11f, alpha(0xFFD0142C, left)); }
            m.blade(RIBBON, false, 0, 0.5f, -sin((a + b) / 2) , 0, cos((a + b) / 2));
            needle(m, cos(a) * r * 0.97f, 0, sin(a) * r * 0.97f, cos(a) * 0.3f * draw, 1.1f * draw * left, sin(a) * 0.3f * draw, 0.2f, k, left);
        }
        int w = (int) (t / 10);
        for (int wave = Math.max(0, w - 1); wave <= w; wave++) {
            for (int k = 0, n = m.some(7, 5); k < n; k++) {
                float born = wave * 10 + 1.5f * rnd(k, wave), age = t - born, g = ease(age / 3.5f) * (1 - smooth((age - 9) / 5)) * left; if (age <= 0 || g <= 0.03f || born > dur - 10) continue;
                float a = TAU * k / n + wave * 2.1f, o = r * (0.2f + 0.68f * ((k + wave * 3) % n + 0.5f) / n), x = cos(a) * o, z = sin(a) * o, h = (2.9f + 1.4f * rnd(k, wave + 3)) * g, lean = a + (rnd(k, wave + 5) - 0.5f) * 3 + PI * 0.5f, lx = cos(lean), lz = sin(lean);
                int c = 11;
                for (int i = 0; i < c; i++) { float f = i / (c - 1f), bend = f * 3.6f * g, out = 0.55f * (1 - cos(bend)) + 0.18f * sin(f * 6) * (1 - f); X[i] = x + lx * out; Z[i] = z + lz * out; Y[i] = h * sin(Math.min(bend, 2.2f) * 0.71f) - (bend > 2.2f ? (bend - 2.2f) * 0.35f * h : 0); W[i] = 0.48f * (1 - f) * (0.4f + 0.6f * g) + 0.012f; }
                tube(m, c, 5, left);
                for (int i = 2; i < 9; i += 3) { float s = i % 2 == 0 ? 1 : -1; needle(m, X[i], Y[i], Z[i], -lz * s * 0.9f * g, 0.45f * g, lx * s * 0.9f * g, 0.17f, i, left); }
                splash(m, x, 0.05f, z, 0, 1, 0, 0.7f, 0.55f, age / 9, 6, k, left);
            }
        }
        for (int i = 0, n = m.some(16, 7); i < n; i++) { float f = frac(t * 0.04f + rnd(i, 7)), a = i * 2.39996f, o = r * (float) Math.sqrt((i + 0.5f) / n); blob(m, cos(a) * o * (1 - 0.4f * f), 0.1f + 1.8f * f, sin(a) * o * (1 - 0.4f * f), 0, -1, 0, 0.085f * sin(PI * f) * left * draw, 1.2f, t, i, 5, 1); }
    }

    // ------------------------------------------------------------------ Sanguine Eruption
    /** The ground swells and a geyser of blood as thick as a house post bursts up to the height of one, mushrooms out and falls back over the whole area. */
    private void eruption(MagicMesh m, float t, float dur, float r) {
        float e = clamp(t / dur), up = ease((t - 3) / (0.2f * dur)), fall = smooth((e - 0.58f) / 0.4f), left = 1 - smooth((e - 0.88f) / 0.12f), H = 8.2f * up * (1 - 0.8f * fall), thick = r * 0.27f * (1 - 0.75f * fall);
        pool(m, 0, 0, 0, r * ease(t / 8), t, 2, left);
        float boil = 1 - smooth((t - 3) / 4);
        if (boil > 0) for (int i = 0; i < 6; i++) { float a = i * 2.4f, o = i == 0 ? 0 : 1.1f; blob(m, cos(a) * o, 0.25f * ease(t / 3), sin(a) * o, 0, 1, 0, (i == 0 ? 1.1f : 0.55f) * ease(t / 3) * boil, 0, t, i, 10, 1); }
        if (H > 0.3f) {
            int n = m.some(16, 10), rows = 12;
            for (int k = 0; k <= rows; k++) for (int i = 0; i <= n; i++) {
                float f = k / (float) rows, b = TAU * (i % n) / n, flare = 1 + 0.75f * (1 - f) * (1 - f) * (1 - f) + 0.55f * smooth((f - 0.72f) / 0.28f), wob = 1 + 0.17f * sin(b * 3 + f * 9 - t * 1.1f) + 0.11f * sin(b * 5 - f * 14 + t * 0.8f), q = thick * flare * wob * (k == rows ? 0.7f : 1), x = cos(b) * q, z = sin(b) * q, y = H * f;
                int col = paint(m, x, y, z, cos(b), 0.15f, sin(b), 1); if (sin(b * 4 - f * 11 + t * 1.3f) > 0.72f) col = blend(col, RIM, 0.75f);
                m.node(x, y, z, 0.4f, 0.4f, alpha(col, left));
            }
            m.net(MOON, false, n + 1);
            for (int k = 0; k < 3; k++) { int c = 16; for (int i = 0; i < c; i++) { float f = i / (c - 1f), a = f * 4.6f - t * 0.45f + TAU * k / 3, q = thick * (1.9f - 0.6f * sin(f * PI)); X[i] = cos(a) * q; Z[i] = sin(a) * q; Y[i] = H * f * 0.92f; W[i] = 0.2f * sin(PI * Math.min(1, f * 0.88f + 0.06f)) * (1 - fall) + 0.01f; } tube(m, c, 5, left); }
            blob(m, 0, H, 0, 0, 1, 0, thick * 1.6f, 0, t, 3, 14, left);
            for (int i = 0, c = m.some(9, 6); i < c; i++) { float a = TAU * i / c + 0.3f, o = thick * (1.7f + 0.5f * sin(t * 0.3f + i)); needle(m, cos(a) * thick, H - 0.3f, sin(a) * thick, cos(a) * o, 1.3f - 2.4f * fall + 0.4f * (i % 2), sin(a) * o, thick * 0.34f, i, left); }
        }
        splash(m, 0, H * 0.96f, 0, 0, 1, 0, r * 0.52f, 1.4f, (t - 8) / 17, 11, 4, 1);
        splash(m, 0, 0.05f, 0, 0, 1, 0, r * 0.72f, 2.0f, (t - 3) / 22, 13, 6, 1);
        ring(m, 0, 0.02f, 0, r * 1.02f, (t - 4) / 15, 1.3f);
        float h = (t - 9) / (dur - 9);
        if (h > 0 && h < 1) for (int i = 0, n = m.some(34, 12); i < n; i++) {
            float a = i * 2.39996f, v = 0.3f + 0.7f * rnd(i, 1), k = clamp(h * (0.9f + 0.3f * rnd(i, 2))), o = r * v * ease(k), y = 7.6f + 2.4f * k * rnd(i, 3) - 9.5f * k * k; if (y < 0.1f) { if (i % 3 == 0) splash(m, cos(a) * o, 0.04f, sin(a) * o, 0, 1, 0, 0.55f, 0.5f, clamp((0.1f - y) * 0.6f), 5, i, left); continue; }
            blob(m, cos(a) * o, y, sin(a) * o, cos(a) * 0.4f, -2 * k, sin(a) * 0.4f, 0.2f * (0.6f + 0.6f * rnd(i, 4)), 1.3f, t, i, 5, left);
        }
    }
}
