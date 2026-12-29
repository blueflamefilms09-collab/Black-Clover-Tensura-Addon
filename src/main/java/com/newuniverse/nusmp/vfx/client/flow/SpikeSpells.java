package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Spike Magic, one drawing for each spell: the steel-grey faceted points of SpikeFlow, breaking out of the ground, the body and the air, with torn earth where they come up. */
final class SpikeSpells extends MagicArt {
    private static final String[] PAGES = {"attribute_bolt", "attribute_cut", "attribute_field", "attribute_domain", "attribute_guard",
            "spike_eruption", "spike_wall", "spike_urchin", "spike_armor", "spike_impaling_field", "spike_jab", "spike_vault", "spike_lance", "spike_snare", "spike_garden"};
    private static final int BOLT = 0, MANIFEST = 1, FIELD = 2, DOMAIN = 3, GUARD = 4, ERUPTION = 5, WALL = 6, URCHIN = 7, ARMOR = 8, IMPALE = 9, JAB = 10, VAULT = 11, LANCE = 12, SNARE = 13, GARDEN = 14;
    private static final int DARK = 0xFF14171D, STEEL = 0xFFA3AFC2, WHITE = 0xFFFFFFFF, COLD = 0xFFBFD8FF, DUST = 0xFF9A948A, STONE = 0xFF2B2926,
            SOIL = 0xFF21170F, BAR = 0xFF5C6577, CLAY = 0xFF9C8062, CRACKC = 0xFF17120E;

    @Override String[] pages() { return PAGES; }

    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        if (spell == BOLT) bolt(m, t, dur, len);
        else if (spell == MANIFEST) manifest(m, t, dur, len);
        else if (spell == URCHIN) urchin(m, t, dur, len);
        else if (spell == JAB) jab(m, t, dur, len);
        else if (spell == LANCE) lance(m, t, dur, len);
        else return false;
        return true;
    }

    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        if (spell == FIELD) field(m, t, dur, r);
        else if (spell == DOMAIN) domain(m, t, dur, r);
        else if (spell == GUARD) guard(m, t, dur);
        else if (spell == ERUPTION) eruption(m, t, dur);
        else if (spell == WALL) wall(m, t, dur);
        else if (spell == ARMOR) armor(m, t, dur);
        else if (spell == IMPALE) impale(m, t, dur, r);
        else if (spell == VAULT) vault(m, t, dur);
        else if (spell == SNARE) snare(m, t, dur, r);
        else if (spell == GARDEN) garden(m, t, dur, r);
        else return false;
        return true;
    }

    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        if (spell == BOLT) boltHit(m, t, dur, p);
        else if (spell == URCHIN) urchinBurst(m, t, dur, p);
        else if (spell == ERUPTION || spell == IMPALE) pop(m, t, dur, p);
        else return false;
        return true;
    }

    // ------------------------------------------------------------------ shared pieces
    /** One spike as SpikeFlow cuts it: flat sides, a bright edge towards the eye. About 10 faces. */
    private static void spike(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float half, float turn, float left) {
        float l = len(dx, dy, dz); if (l < 0.04f || half < 0.006f || left < 0.04f) return;
        point3(m, x, y, z, dx, dy, dz, half, half * 0.86f, 0.24f, 1, 5, turn, DARK, STEEL, left);
        axes(dx, dy, dz); float best = -9; int at = 0; for (int k = 0; k < 5; k++) { float a = turn + TAU * k / 5, w = (F[3] * cos(a) + F[6] * sin(a)) * (m.eye(0) - x) + (F[4] * cos(a) + F[7] * sin(a)) * (m.eye(1) - y) + (F[5] * cos(a) + F[8] * sin(a)) * (m.eye(2) - z); if (w > best) { best = w; at = k; } }
        float a = turn + TAU * at / 5, c = cos(a) * half * 1.04f, s = sin(a) * half * 1.04f, u = F[3] * c + F[6] * s, v = F[4] * c + F[7] * s, w = F[5] * c + F[8] * s;
        m.point(x + u * 0.86f, y + v * 0.86f, z + w * 0.86f, half * 0.05f, alpha(COLD, 0.2f * left)); m.point(x + dx * 0.24f + u, y + dy * 0.24f + v, z + dz * 0.24f + w, half * 0.11f, alpha(WHITE, 0.85f * left)); m.point(x + dx, y + dy, z + dz, half * 0.03f, alpha(WHITE, left)); m.ribbon(RIBBON, false, 0, 0.5f);
    }

    /** A great spike with smaller ones grown out of its foot. About 40 faces. */
    private static void grown(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float half, float turn, float left) {
        float l = len(dx, dy, dz); if (l < 0.08f) return;
        spike(m, x, y, z, dx, dy, dz, half, turn, left);
        axes(dx, dy, dz);
        float ax = F[0], ay = F[1], az = F[2], ux = F[3], uy = F[4], uz = F[5], vx = F[6], vy = F[7], vz = F[8];
        for (int k = 0; k < 3; k++) {
            float a = turn * 1.3f + k * TAU / 3, c = cos(a), s = sin(a), ox = ux * c + vx * s, oy = uy * c + vy * s, oz = uz * c + vz * s, q = l * (0.30f + 0.09f * k);
            spike(m, x + ax * l * 0.05f * k, y + ay * l * 0.05f * k, z + az * l * 0.05f * k, (ax * 0.8f + ox * 0.75f) * q, (ay * 0.8f + oy * 0.75f) * q, (az * 0.8f + oz * 0.75f) * q, half * 0.52f, a, left);
        }
    }

    /** A block of torn ground, tipped up on its outer side. 3 faces. */
    private static void slab(MagicMesh m, float x, float y, float z, float a, float tilt, float hx, float hz, float left) {
        if (hx < 0.02f) return;
        float c = cos(a), s = sin(a), ct = cos(tilt), st = sin(tilt), hy = 0.36f * hx;
        box(m, x, y, z, c * ct * hx, st * hx, s * ct * hx, -c * st * hy, ct * hy, -s * st * hy, -s * hz, 0, c * hz, SOIL, CLAY, left);
    }

    /** A ring of torn ground round a place: {@code n} slabs at the radius r, raised by g. */
    private static void heave(MagicMesh m, float x, float y, float z, float r, int n, int salt, float g, float left) {
        for (int i = 0, c = m.some(n, 3); i < c; i++) {
            float a = i * TAU / c + salt * 1.3f + 0.35f * rnd(i, salt), q = r * (0.85f + 0.3f * rnd(i, salt + 2)), s = r * (0.24f + 0.12f * rnd(i, salt + 4)) * smooth(g * 2);
            slab(m, x + cos(a) * q, y + s * 0.45f * g, z + sin(a) * q, a, (0.45f + 0.5f * rnd(i, salt + 6)) * g, s, s * 0.85f, left);
        }
    }

    /** Clods of earth thrown up and falling back; {@code e} 0..1. */
    private static void clods(MagicMesh m, float x, float y, float z, float reach, float e, int n, int salt) {
        if (e <= 0 || e >= 1) return;
        for (int i = 0, c = m.some(n, 3); i < c; i++) {
            float a = i * 2.39996f + salt, v = 0.55f + 0.7f * rnd(i, salt), d = reach * (0.15f + 0.8f * v * e), h = reach * v * (3.2f * e - 3.4f * e * e), s = reach * (0.05f + 0.06f * rnd(i, salt + 1)) * (1 - e * e * e), q = a + e * 7;
            if (h < -0.05f || s < 0.01f) continue;
            box(m, x + cos(a) * d, y + h + s, z + sin(a) * d, cos(q) * s, sin(q) * s * 0.6f, sin(q) * s * 0.8f, -sin(q) * s * 0.6f, cos(q) * s * 0.8f, 0, -cos(q) * s * 0.8f, -sin(q) * s * 0.5f, cos(q) * s * 0.6f, SOIL, CLAY, 1);
        }
    }

    private static void dust(MagicMesh m, float x, float y, float z, float r, float e, int n, int salt) {
        if (e <= 0 || e >= 1) return;
        for (int i = 0, c = m.some(n, 3); i < c; i++) { float a = i * TAU / c + salt, q = r * (0.35f + 0.75f * ease(e)); m.sprite(SMOKE, false, x + cos(a) * q, y + r * (0.12f + 0.3f * e), z + sin(a) * q, r * (0.28f + 0.3f * e), i * 1.7f, alpha(DUST, 0.6f * (1 - e))); }
    }

    /** Ground broken open: a dark crack and shadow. */
    private static void crack(MagicMesh m, float x, float y, float z, float r, int salt, float left) {
        if (r < 0.05f || left < 0.04f) return;
        m.sign(SOFT, false, x, y + 0.02f, z, 0, 1, 0, r * 1.15f, 0, alpha(CRACKC, 0.55f * left));
        m.sign(CRACK, false, x, y + 0.035f, z, 0, 1, 0, r * 1.25f, salt * 1.7f, alpha(CRACKC, left));
    }

    private static void flash(MagicMesh m, float x, float y, float z, float r, float e, int salt) {
        if (e < 0 || e >= 1) return;
        m.light(x, y, z, r * (0.45f + 0.5f * e), COLD, 1 - e);
        sparks(m, x, y, z, r * 1.3f, e, 12, salt, WHITE, COLD);
    }

    /** A flat band through two points, for trails and streaks of dark steel. */
    private static void band(MagicMesh m, float ax, float ay, float az, float bx, float by, float bz, float half, int tail, int head) {
        for (int i = 0; i <= 4; i++) { float f = i / 4f; m.point(mix(ax, bx, f), mix(ay, by, f), mix(az, bz, f), half * (0.15f + 0.85f * f), blend(tail, head, f)); }
        m.ribbon(RIBBON, false, 0, 0.5f);
    }

    // ------------------------------------------------------------------ Spike Bolt
    /** A crown of spikes snaps open round the hand and a barbed two-pointed spike drills away, leaving stars of spikes hanging in the air behind it. */
    private static void bolt(MagicMesh m, float t, float dur, float L) {
        float left = 1 - smooth((t - dur + 3) / 3), x = Math.min(L, 1.4f + 1.8f * t), g = smooth((t + 0.6f) / 3) * left;
        if (t < 11) {
            float e = t / 11, l = 1.6f * ease(t / 2.5f + 0.25f) * (1 - smooth((e - 0.6f) / 0.4f)), q = 0.55f + 0.7f * ease(e);
            for (int i = 0; i < 9; i++) { float a = i * TAU / 9 + 0.2f + t * 0.06f, c = cos(a), s = sin(a); spike(m, 1.9f, c * q * 1.35f, s * q * 1.35f, 0.55f * l, c * l, s * l, 0.2f, a, 1); }
            ripple(m, 1.9f, 0, 0, 1, 0, 0, 3.4f, e, STEEL);
            flash(m, 1.9f, 0, 0, 0.8f, t / 8, 3);
        }
        spike(m, x - 0.5f, 0, 0, 3.6f * g, 0, 0, 0.6f * g, t * 0.8f, 1);                          // the head, and its second point behind
        spike(m, x - 0.5f, 0, 0, -1.7f * g, 0, 0, 0.48f * g, t * 0.8f + 0.6f, 1);
        for (int k = 0; k < 5; k++) { float a = k * TAU / 5 + t * 0.75f, c = cos(a), s = sin(a); spike(m, x - 0.4f, c * 0.3f, s * 0.3f, -1.3f * g, c * 1.75f * g, s * 1.75f * g, 0.27f * g, a, 1); }
        for (int o = 0; o < 3; o++) {                                                              // the wake: three twisted dark bands
            for (int i = 0; i <= 12; i++) { float f = i / 12f, q = Math.max(1.6f, x - 1.2f - 9 * (1 - f)), a = o * TAU / 3 + q * 0.75f - t * 0.6f, r = 1.15f + 0.1f * (x - q); m.point(q, cos(a) * r, sin(a) * r, 0.04f + 0.24f * f, alpha(blend(0xFF5C6577, COLD, f * f), left * f)); }
            m.ribbon(RIBBON, false, 0, 0.5f);
        }
        int last = (int) ((x - 4.6f) / 3.1f);
        for (int i = Math.max(0, last - 5); i <= last; i++) {                                      // stars of spikes left in the air
            float q = 3 + i * 3.1f, age = t - (q - 1.2f) / 1.8f, s = 1.55f * ease(age / 2.5f + 0.2f) * (1 - smooth((age - 14) / 7)) * left, a = i * 2.3f + 0.7f, r = 2.0f, y = cos(a) * r, z = sin(a) * r;
            if (s > 0.05f) star(m, q, y, z, s, a + age * 0.15f, 0.15f * s);
        }
        m.light(x + 1.6f, 0, 0, 0.55f, COLD, left);
        if (t < dur - 3) sparks(m, x - 1.2f, 0, 0, 1.3f, frac(t / 6), 9, (int) (t / 6), WHITE, COLD);
    }

    /** Four points from one heart (the shape of a caltrop). About 40 faces. */
    private static void star(MagicMesh m, float x, float y, float z, float s, float turn, float half) {
        float c = cos(turn), d = sin(turn);
        spike(m, x, y, z, 0, s, 0, half, turn, 1);
        for (int k = 0; k < 3; k++) { float a = k * TAU / 3 + turn, u = cos(a) * 0.943f * s, w = sin(a) * 0.943f * s; spike(m, x, y, z, u, -0.333f * s, w, half, a, 1); }
    }

    /** Where the bolt strikes: long spikes stab in from the empty air on every side, meet in the middle and shatter. */
    private static void boltHit(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), in = ease(t / 3.2f), over = smooth((e - 0.62f) / 0.38f);
        for (int i = 0, n = m.some(10, 7); i < n; i++) {
            float dx = way(i, n, 0) * 0.5f, dy = way(i, n, 1) * 0.8f + 0.12f, dz = way(i, n, 2), q = len(dx, dy, dz); dx /= q; dy /= q; dz /= q;
            float l = (2.3f + 0.7f * rnd(i, 2)) * p * (0.35f + 0.65f * smooth(t / 2)), far = mix(2.6f, 0.12f, in) * p + 0.9f * p * over, quiver = t > 3 ? 0.05f * p * sin(t * 3 + i) * (float) Math.exp(-(t - 3) * 0.3f) : 0, drop = 1.3f * p * over * over;
            float ox = dx * (far + l), oy = dy * (far + l) + quiver - drop, oz = dz * (far + l);
            spike(m, ox, oy, oz, -dx * l, -dy * l, -dz * l, 0.32f * p * (1 - over * 0.8f), i * 1.3f, 1);
            spike(m, ox, oy, oz, dx * l * 0.4f, dy * l * 0.4f, dz * l * 0.4f, 0.28f * p * (1 - over * 0.8f), i * 1.3f, 1);
            if (in < 0.98f) band(m, ox + dx * 1.3f * p, oy + dy * 1.3f * p, oz + dz * 1.3f * p, ox, oy, oz, 0.13f * p, alpha(COLD, 0), alpha(WHITE, 1 - in));
        }
        float h = (t - 3) / (dur - 3);
        flash(m, 0, 0, 0, 1.4f * p, (t - 2.5f) / 8, 7);
        if (h > 0) { ripple(m, 0, 0, 0, 1, 0.3f, 0, 2.6f * p, h * 1.7f, COLD); ripple(m, 0, 0, 0, 0.2f, 1, 0.3f, 2.2f * p, h * 1.5f, STEEL); }
        if (over > 0) for (int i = 0, n = m.some(8, 4); i < n; i++) { float a = i * 2.4f, d = p * (0.3f + 1.4f * over) * (0.6f + 0.6f * rnd(i, 5)); rock(m, cos(a) * d, p * (0.6f * rnd(i, 3) - 0.2f) - 1.2f * p * over * over, sin(a) * d, 0.17f * p * (1 - over), a + t * 0.4f, STONE, STEEL); }
    }

    // ------------------------------------------------------------------ Spike Manifestation
    /** SpikeFlow's chain, spikes bursting out of spikes, swinging in from beside the shoulder and ending in a long point through the far end. */
    private static void manifest(MagicMesh m, float t, float dur, float L) {
        float arrive = 0.36f * dur, over = clamp((t - 0.70f * dur) / (0.30f * dur)), left = 1 - smooth(over); if (left <= 0) return;
        int n = Math.max(4, Math.min(m.some(9, 6), Math.round(L / 0.95f))); float step = (L - 1.3f) / n, p = 1.45f;
        float px = 1.3f, py = -0.75f, pz = 2.0f;
        for (int i = 0; i < n; i++) {
            float t0 = t + 2 - arrive * i / n, g = ease(t0 / 3.0f); if (t0 <= 0) continue; boolean tip = i == n - 1;
            float f = (i + 1f) / n, in = 1 - smooth(f / 0.85f), x = 1.3f + step * (i + 1), y = -0.75f * in, z = 2.0f * in, a = i * 2.4f, drop = 1.6f * over * over;
            float dx = x - px, dy = y - py, dz = z - pz, k = (tip ? 1.9f : 1.45f) * g;
            spike(m, px, py - drop, pz, dx * k, dy * k, dz * k, p * (tip ? 0.30f : 0.20f + 0.05f * rnd(i, 1)), a, left);
            for (int s = 0, sides = m.some(4, 3); s < sides; s++) { float b = a + s * TAU / sides, c = cos(b), d = sin(b), o = ease((t0 - 1 - s * 0.3f) / 2.5f), q = p * (0.9f + 0.6f * rnd(i * 7 + s, 2)) * o * (tip ? 0.7f : 1); spike(m, mix(px, x, 0.45f) + c * 0.08f, mix(py, y, 0.45f) - drop, mix(pz, z, 0.45f) + d * 0.08f, q * 0.75f, c * q, d * q, 0.12f * p, b, left); }
            if (t0 < 6) sparks(m, x, y, z, 1.1f, t0 / 6, 7, i, WHITE, COLD);
            px = x; py = y; pz = z;
        }
        if (t < 9) { ripple(m, 1.3f, -0.75f, 2.0f, 1, 0, 0, 1.6f, t / 9, COLD); flash(m, 1.3f, -0.75f, 2.0f, 0.5f, t / 8, 2); }
        float h = t - arrive; if (h > 0) { float e = clamp(h / (0.45f * dur)); ripple(m, L, 0, 0, 1, 0, 0, 2.0f, e * 1.2f, COLD); flash(m, L, 0, 0, 1.2f, h / 8, 5); for (int i = 0; i < 6; i++) { float a = i * TAU / 6 + 0.4f, q = 1.6f * ease(h / 3) * left; spike(m, L - 0.3f, 0, 0, -0.45f * q, cos(a) * q, sin(a) * q, 0.14f, a, left); } }
        if (over > 0) for (int i = 0, c = m.some(10, 5); i < c; i++) { float x = 1.3f + (L - 1.3f) * (i + 0.5f) / c, b = i * 2.4f, q = 0.6f * over; rock(m, x, cos(b) * q - 1.2f * over * over, sin(b) * q, 0.18f * (1 - over), b + t * 0.3f, STONE, STEEL); }
    }

    // ------------------------------------------------------------------ Spike Lance
    /** One colossal ridged spike thrust from beside the shoulder to the far end, three crowns of back-swept barbs breaking out of it; then it cracks apart. */
    private static void lance(MagicMesh m, float t, float dur, float L) {
        float over = clamp((t - 0.68f * dur) / (0.32f * dur)), left = 1 - smooth(over); if (left <= 0.02f) return;
        float ax = 1.3f, ay = -0.95f, az = 1.9f, f = ease((t + 1.2f) / 4.5f), dx = (L + 0.8f - ax) * f, dy = (0.1f - ay) * f, dz = -az * f, l = len(dx, dy, dz), w = left;
        w *= 1.3f; float ux = dx / l, uy = dy / l, uz = dz / l;
        profile(); turn(0, 0.06f * w, DARK, STEEL); turn(l * 0.08f, 0.22f * w, DARK, STEEL); turn(l * 0.32f, 0.50f * w, DARK, STEEL); turn(l * 0.335f, 0.33f * w, DARK, STEEL); turn(l * 0.53f, 0.45f * w, DARK, STEEL);
        turn(l * 0.545f, 0.29f * w, DARK, STEEL); turn(l * 0.73f, 0.36f * w, DARK, STEEL); turn(l * 0.745f, 0.23f * w, DARK, STEEL); turn(l, 0.01f, STEEL, WHITE);
        lathe(m, ax, ay, az, dx, dy, dz, 7, 0.4f + t * 0.06f, 1);
        axes(dx, dy, dz); float sx = F[3], sy = F[4], sz = F[5], tx = F[6], ty = F[7], tz = F[8];
        for (int o = 0; o < 2; o++) {                                                              // the light that runs along its two edges
            for (int i = 0; i <= 8; i++) { float g = i / 8f, q = (g < 0.32f ? 0.06f + 1.38f * g : 0.55f * (1 - g) / 0.68f + 0.02f) * w, side = o == 0 ? 1 : -1; m.point(ax + dx * g + tx * q * side, ay + dy * g + ty * q * side, az + dz * g + tz * q * side, 0.05f * w, alpha(o == 0 ? WHITE : COLD, left)); }
            m.ribbon(RIBBON, false, 0, 0.5f);
        }
        for (int k = 0; k < 3; k++) {
            float at = 0.33f + 0.205f * k, g = ease((t - 1.5f - 1.2f * k) / 3); if (g <= 0 || f < at) continue;
            float bx = ax + dx * at, by = ay + dy * at, bz = az + dz * at, q = (2.15f - 0.25f * k) * g * left;
            for (int i = 0; i < 6; i++) {
                float a = i * TAU / 6 + k * 0.5f, c = cos(a), s = sin(a), ox = sx * c + tx * s, oy = sy * c + ty * s, oz = sz * c + tz * s;
                spike(m, bx + ox * 0.25f, by + oy * 0.25f - 1.5f * over * over, bz + oz * 0.25f, (ox - ux * 0.75f) * q, (oy - uy * 0.75f) * q, (oz - uz * 0.75f) * q, 0.24f, a, left);
            }
            ripple(m, bx, by, bz, ux, uy, uz, 3.0f - 0.3f * k, (t - 1.5f - 1.2f * k) / 8, COLD);
        }
        if (t < 8) { ripple(m, ax, ay, az, ux, uy, uz, 1.5f, t / 8, WHITE); flash(m, ax, ay, az, 0.6f, t / 7, 2); for (int i = 0; i < 6; i++) { float a = i * TAU / 6, q = 0.9f * ease(t / 3 + 0.3f) * (1 - smooth((t - 4) / 4)); spike(m, ax, ay, az, -ux * q * 0.6f, (sy * cos(a) + ty * sin(a)) * q, (sz * cos(a) + tz * sin(a)) * q, 0.11f, a, 1); } }
        float h = (t - 3) / 9;
        if (h > 0 && h < 1.4f) { flash(m, L, 0, 0, 1.5f, h, 9); ripple(m, L, 0, 0, 1, 0, 0, 2.6f, h, WHITE);
            for (int i = 0, n = m.some(10, 6); i < n; i++) { float a = i * TAU / n + 0.2f, q = (1.2f + 0.7f * rnd(i, 4)) * ease(h * 2) * left; spike(m, L, 0, 0, -0.35f * q, cos(a) * q, sin(a) * q, 0.14f, a, left); } }
        if (over > 0) for (int i = 0, c = m.some(14, 7); i < c; i++) { float g = (i + 0.5f) / c, b = i * 2.4f, q = 0.9f * over; rock(m, ax + dx * g, ay + dy * g + cos(b) * q - 1.6f * over * over, az + dz * g + sin(b) * q, 0.3f * (1 - over) * (1 - 0.6f * g), b + t * 0.3f, STONE, STEEL); }
    }

    // ------------------------------------------------------------------ Spike Field
    /** A bed of caltrops: four-pointed iron scattered over the ground, that leaps and lands again with every pulse. */
    private static void field(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 8) / 8), beat = t < 8 ? 99 : (t - 8) % 16; if (left <= 0) return;
        m.sign(SOFT, false, 0, 0.02f, 0, 0, 1, 0, r * 1.3f, 0, alpha(CRACKC, 0.6f * left * smooth(t / 6)));
        for (int i = 0, n = m.some(24, 14); i < n; i++) {
            boolean big = i % 5 == 2;
            float q = r * 0.93f * (float) Math.sqrt((i + 0.6f) / n), a = i * 2.39996f, x = cos(a) * q, z = sin(a) * q, at = t - q * 0.9f, fall = clamp(at / 5), s = (big ? 2.5f : 1.3f + 0.35f * rnd(i, 3)) * smooth((at + 2) / 3) * left;
            if (s < 0.05f) continue;
            float hop = beat < 8 ? (0.6f + 0.9f * rnd(i, 8)) * (float) Math.sin(PI * beat / 8) * (at > 6 ? 1 : 0) : 0, y = 0.33f * s + (1 - fall * fall) * 3.0f + hop, turn = i * 1.9f + hop * 2.5f + (1 - fall) * 5;
            star(m, x, y, z, s, turn, (big ? 0.34f : 0.21f) * s / (big ? 2.5f : 1.45f));
            if (big) crack(m, x, 0, z, 0.8f * s * fall, i, left);
        }
        for (int i = 0, n = m.some(10, 7); i < n; i++) { float a = i * TAU / n + 0.2f, g = ease((t - 2 - 0.4f * i) / 3) * left; if (g <= 0) continue; float c = cos(a), s = sin(a), h = (2.2f + 0.6f * (i % 2)) * g; spike(m, c * r, -0.05f, s * r, c * h * 0.4f, h, s * h * 0.4f, 0.27f, a, 1); slab(m, c * r * 0.92f, 0.08f, s * r * 0.92f, a, 0.5f * g, 0.3f * g, 0.24f * g, left); }
        for (int i = 0; i < 3; i++) {                                                               // three giant irons that stand over the bed
            float a = i * TAU / 3 + 0.5f, g = ease((t - 4 - 2 * i) / 4), drop = 1 - g, s = 4.2f * smooth((t - 3 - 2 * i) / 3) * left, hop = beat < 8 && t > 14 ? 0.5f * (float) Math.sin(PI * beat / 8) : 0;
            if (s > 0.05f) star(m, cos(a) * r * 0.55f, 0.33f * s + drop * drop * 3 + hop, sin(a) * r * 0.55f, s, i * 2.1f + drop * 4, 0.34f * s / 4.2f * 1.4f);
        }
        if (beat < 9 && t > 8) { ripple(m, 0, 0.12f, 0, 0, 1, 0, r * 1.1f, beat / 9, COLD); for (int i = 0; i < 6; i++) { float a = i * 2.4f + (int) (t / 16), q = r * 0.7f * (float) Math.sqrt(rnd(i, (int) (t / 16))); sparks(m, cos(a) * q, 0.4f, sin(a) * q, 0.9f, beat / 9, 5, i, WHITE, COLD); } }
    }

    // ------------------------------------------------------------------ Spike Domain
    /** A colossal crown breaks out in the middle, and three rows of spikes run outward from it over the ground like a breaking wave. */
    private static void domain(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 9) / 9), sink = 1 - left, k = r / 7; if (left <= 0) return;
        float g = ease((t - 1) / 3.5f);
        grown(m, 0, -0.2f - 3 * sink, 0, 0.05f, 6.2f * k * g, 0.05f, 0.75f * k, 0.3f, 1);
        for (int i = 0, n = m.some(6, 5); i < n; i++) { float a = i * TAU / n + 0.3f, c = cos(a), s = sin(a), h = (4.0f + 0.9f * rnd(i, 1)) * k * ease((t - 2 - 0.3f * i) / 3.5f); spike(m, c * 0.6f * k, -0.2f - 2 * sink, s * 0.6f * k, c * h * 0.75f, h * 0.75f, s * h * 0.75f, 0.46f * k, a, 1); }
        crack(m, 0, 0, 0, r * 0.55f * ease(t / 5), 3, left);
        for (int row = 0; row < 3; row++) {
            float at = t - 3 - 3.5f * row; if (at <= 0) continue;
            float up = ease(at / 3), back = row < 2 ? smooth((at - 11) / 8) : 0, q = r * (0.34f + 0.31f * row), hi = (1.9f + 0.55f * row) * k * up * (1 - 0.6f * back) * left;
            for (int i = 0, n = m.some(9 + 4 * row, 7 + 2 * row); i < n; i++) {
                float a = (i + 0.5f * row) * TAU / n + 0.12f * (rnd(i, row) - 0.5f), c = cos(a), s = sin(a), h = hi * (0.75f + 0.5f * rnd(i, row + 3)), far = q * (0.95f + 0.1f * rnd(i, row + 7));
                spike(m, c * (far - 0.35f * k), -0.1f, s * (far - 0.35f * k), c * h * 0.8f, h, s * h * 0.8f, (0.24f + 0.04f * row) * k, a, 1);
                if (i % 2 == 0) spike(m, c * far, -0.1f, s * far, c * h * 0.9f - s * h * 0.35f, h * 0.45f, s * h * 0.9f + c * h * 0.35f, 0.15f * k, a + 1, left);
                if (i % 2 == 1) slab(m, c * (far - 0.8f * k), 0.12f * k, s * (far - 0.8f * k), a, 0.6f * up, 0.5f * k * left, 0.42f * k, 1);
            }
            clods(m, 0, 0, 0, q * 0.55f, at / 14, 9, row * 5);
            dust(m, 0, 0, 0, q, at / 16, 9, row);
        }
        float e = (t - 2) / 16;
        if (e > 0 && e < 1) { ripple(m, 0, 0.3f, 0, 0, 1, 0, r * 1.2f, e, WHITE); flash(m, 0, 1.2f * k, 0, 2.2f * k, e * 1.6f, 9); }
    }

    // ------------------------------------------------------------------ Spike Guard
    /** A hedgehog of stakes thrusts up in a ring about the caster and leans outward; a low ring of blades turns inside it. */
    private static void guard(MagicMesh m, float t, float dur) {
        float left = 1 - smooth((t - dur + 9) / 9); if (left <= 0) return;
        float pulse = t > 14 ? 0.16f * (float) Math.max(0, Math.sin(t * 0.21f)) : 0;
        for (int i = 0, n = m.some(14, 9); i < n; i++) {
            float g = ease((t - 0.35f * i) / 3.5f) * left; if (g <= 0) continue;
            float a = i * TAU / n + 0.1f, c = cos(a), s = sin(a), h = (i % 2 == 0 ? 1.55f : 0.95f) * g * (1 + pulse), lean = i % 2 == 0 ? 0.62f : 1.35f, q = 0.95f;
            spike(m, c * q, -0.1f, s * q, c * h * lean, h * 0.8f, s * h * lean, i % 2 == 0 ? 0.19f : 0.14f, a, 1);
            if (i % 2 == 0) slab(m, c * 1.15f, 0.07f, s * 1.15f, a, 0.55f * g, 0.25f * g, 0.2f * g, left);
        }
        float turn = t * 0.11f, y = 0.55f;
        hoop(m, 0, y, 0, 0, 1, 0, 0.8f * ease(t / 6), 0.04f, 0.07f, turn, 20, DARK, STEEL, left);
        for (int i = 0, n = m.some(8, 6); i < n; i++) { float a = i * TAU / n + turn, c = cos(a), s = sin(a), l = 0.75f * ease((t - 4) / 5) * left; spike(m, c * 0.8f, y, s * 0.8f, (c * 0.8f - s * 0.6f) * l, 0.1f * l, (s * 0.8f + c * 0.6f) * l, 0.085f, a, 1); }
        if (t < 12) { ripple(m, 0, 0.08f, 0, 0, 1, 0, 3.0f, t / 12, COLD); clods(m, 0, 0, 0, 1.6f, t / 12, 10, 3); dust(m, 0, 0, 0, 1.6f, t / 12, 8, 1); }
    }

    // ------------------------------------------------------------------ Spike Eruption
    /** A fissure races ahead and six pillars burst out of it one after the other, each taller than the last, at the server's places and ticks. +x is the look. */
    private static void eruption(MagicMesh m, float t, float dur) {
        float left = 1 - smooth((t - dur + 9) / 9); if (left <= 0) return;
        float run = 0.8f + 10.2f * clamp((t + 2) / 14);
        for (int o = 0; o < 2; o++) { for (int i = 0; i <= 20; i++) { float x = 0.6f + (run - 0.6f) * i / 20f; m.point(x, 0.04f + 0.01f * o, 0.22f * sin(x * 4.1f) * (o == 0 ? 1 : -0.6f), (o == 0 ? 0.2f : 0.1f), alpha(CRACKC, left)); } m.blade(RIBBON, false, 0, 0.5f, 0, 0, 1); }
        for (int i = 0; i < 6; i++) {
            float x = 1.5f + 1.8f * i, t0 = t - 2 * i, g = ease((t0 - 5) / 3.2f), h = (1.5f + 0.85f * i) * g, sink = (1 - left) * h; if (t0 <= 0) continue;
            float side = i % 2 == 0 ? 1 : -1;
            crack(m, x, 0, 0, 1.1f * ease(t0 / 5), i, left);
            if (g <= 0) { for (int k = 0; k < 3; k++) slab(m, x + 0.25f * (k - 1), 0.1f * t0 / 5, side * 0.2f * (k - 1), k * 2.1f, 0.35f, 0.22f, 0.2f, 1); continue; }
            grown(m, x - 0.25f, -0.15f - sink, side * 0.6f, 0.15f * h, h, side * 0.55f * h, 0.34f + 0.035f * i, i * 1.1f, 1);      // leaning out, turn about, so each shows past the one before
            float q = h * 0.45f;
            spike(m, x + 0.1f, -0.1f - sink, -side * 0.45f, 0.1f * q, q * 0.8f, -side * q * 0.7f, 0.2f, i, 1);
            slab(m, x + 0.3f, 0.12f, side * 1.0f, side * PI / 2, 0.6f * g, 0.34f * left, 0.3f, 1);
            heave(m, x, -sink * 0.2f, 0, 1.25f, 6, i, g, left);
            clods(m, x, 0.1f, 0, 1.8f, (t0 - 5) / 15, 7, i);
            dust(m, x, 0, 0, 1.0f, (t0 - 5) / 14, 4, i);
            if (t0 > 5 && t0 < 12) { float e = (t0 - 5) / 7; sparks(m, x, 0.5f, 0, 1.4f, e, 8, i, WHITE, COLD); ripple(m, x, 0.08f, 0, 0, 1, 0, 1.6f, e, DUST); }
        }
    }

    /** One pillar breaking out (or crumbling): a tight crown of splinters and thrown earth. The ground is one block down. */
    private static void pop(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), g = ease(t / 3), left = 1 - smooth((e - 0.6f) / 0.4f), k = 0.75f + 0.65f * p, y = -1;
        for (int i = 0, n = m.some(7, 5); i < n; i++) { float a = i * TAU / n + 0.3f, c = cos(a), s = sin(a), h = (1.25f + 0.6f * rnd(i, 2)) * k * g * left; spike(m, c * 0.4f * k, y - 0.1f, s * 0.4f * k, c * h * 0.85f, h, s * h * 0.85f, 0.17f * k, a, 1); }
        crack(m, 0, y, 0, 1.4f * k * g, 2, 1 - e);
        heave(m, 0, y, 0, 0.95f * k, 6, 4, g, left);
        clods(m, 0, y, 0, 1.4f * k, e * 1.1f, 8, 6);
        dust(m, 0, y, 0, 1.2f * k, e, 6, 2);
        ripple(m, 0, y + 0.1f, 0, 0, 1, 0, 2.2f * k, e * 1.4f, DUST);
        flash(m, 0, y + 0.6f, 0, 0.7f * k, t / 8, 8);
    }

    // ------------------------------------------------------------------ Spike Wall
    /** A barricade across the way: long stakes crossed like a row of great X, more of them levelled at whoever comes, on a ridge of torn earth. +x is the look; the pillars stand on x = 0. */
    private static void wall(MagicMesh m, float t, float dur) {
        float left = 1 - smooth((t - dur + 12) / 12); if (left <= 0) return;
        float poke = t > 14 ? (float) Math.max(0, 1 - ((t - 8) % 10) / 3f) : 0;
        for (int i = -3; i <= 3; i++) {
            float z = i * 1.2f, at = t - 1.2f * Math.abs(i), g = ease((at - 3) / 4) * left, k = 1 + 0.1f * poke * (i % 2 == 0 ? 1 : 0); if (at <= 0) continue;
            crack(m, 0, 0, z, 0.85f * ease(at / 4), i + 4, left);
            float h = (i % 2 == 0 ? 3.2f : 2.8f) * g * k;
            if (g > 0) {
                spike(m, -0.8f, -0.15f, z - 0.7f, 0.42f * h, h, 0.5f * h, 0.27f, i, 1);          // the X, seen from the end an A
                spike(m, 0.8f, -0.15f, z + 0.7f, -0.42f * h, h, -0.5f * h, 0.27f, i + 2, 1);
                float q = 2.3f * g * k;
                spike(m, 0.1f, 0.85f * g, z, q, 0.12f * q, 0, 0.2f, i + 4, 1);                    // one level row of points at the foe
            }
            if (i < 3) { float on = ease((t - 6) / 4) * left; if (on > 0) band(m, 0, 1.3f, z, 0, 1.3f, z + 1.2f * on, 0.16f, 0xFF5C6577, STEEL); }
            slab(m, 0.65f, 0.1f * g + 0.04f, z, 0, 0.62f * g, 0.34f * smooth(at / 3) * left, 0.5f, 1);
            slab(m, -0.6f, 0.1f * g + 0.04f, z + 0.55f, PI, 0.5f * g, 0.27f * smooth(at / 3) * left, 0.36f, 1);
            if (at > 3 && at < 16) { clods(m, 0, 0.1f, z, 1.1f, (at - 3) / 13, 4, i + 9); dust(m, 0, 0, z, 0.9f, (at - 3) / 14, 3, i); }
        }
        if (poke > 0 && t < dur - 12) for (int k = 0; k < 4; k++) { int c = (int) (t / 10) * 3 + k; sparks(m, 1.3f * rnd(c, 2), 0.7f + 1.3f * rnd(c, 3), (rnd(c, 4) - 0.5f) * 7, 0.7f, 1 - poke, 5, c, WHITE, COLD); }
    }

    // ------------------------------------------------------------------ Spike Urchin
    /** A dark ball unfolds its spikes before the hand and flies, spinning, at the pace of the server's urchin (0.55 a tick). */
    private static void urchin(MagicMesh m, float t, float dur, float L) {
        float left = 1 - smooth((t - dur + 2) / 2), x = Math.min(L, 0.55f * t + 0.7f), g = ease((t + 1) / 7), r = 0.78f * g;
        ball(m, x, 0.25f, 0, r, 1.55f * g, t * 0.22f, left);
        for (int o = 0; o < 4; o++) {                                                              // what it winds through the air behind it
            for (int i = 0; i <= 10; i++) { float f = i / 10f, q = Math.max(1.0f, x - 4.5f * (1 - f)), a = o * TAU / 4 + t * 0.55f - (x - q) * 1.1f, d = (1.7f + 0.12f * (x - q)) * g; m.point(q, cos(a) * d, sin(a) * d, 0.02f + 0.11f * f, alpha(blend(0xFF5C6577, COLD, f * f), left * f)); }
            m.ribbon(RIBBON, false, 0, 0.5f);
        }
        for (int i = 0; i < 9; i++) {                                                              // needles it sheds, left turning in the air
            float q = 1.6f + i * 0.95f, age = t - (q - 1.2f) / 0.55f; if (age <= 0 || q > L) continue;
            float a = i * 2.39996f + age * 0.18f, c = cos(a), e = sin(a), d = 0.8f + 1.1f * ease(age / 6), l = 1.25f * (1 - smooth((age - 8) / 7)) * left;
            spike(m, q, c * d, e * d, l * 0.4f, c * l, e * l, 0.15f * l, a, 1);
        }
        if (t < 10) {                                                                              // needles torn from the hand spiral out round it
            float e = t / 10, q = 0.8f + 2.0f * ease(e), l = 1.15f * (1 - e * e);
            for (int i = 0; i < 10; i++) { float a = i * TAU / 10 + e * 2.2f, c = cos(a), s = sin(a); spike(m, 2.0f, c * q, s * q, -s * l + c * 0.3f * l, c * l + s * 0.3f * l, 0, 0.14f, a, 1); spike(m, 2.0f, c * q, s * q, 0.2f * l, -s * l * 0.5f, c * l * 0.5f, 0.1f, a, 1); }
            flash(m, 2.0f, 0, 0, 0.7f, e, 4);
        }
    }

    /** The urchin itself: a faceted dark heart with long points every way. */
    private static void ball(MagicMesh m, float x, float y, float z, float r, float reach, float spin, float left) {
        if (r < 0.02f) return;
        float c = cos(spin), s = sin(spin);
        for (int i = 0; i < 12; i++) { float dx = way(i, 12, 0), dy = way(i, 12, 1), dz = way(i, 12, 2); point3(m, x, y, z, (dx * c - dy * s) * r * 1.15f, (dx * s + dy * c) * r * 1.15f, dz * r * 1.15f, r * 0.7f, r * 0.7f, 0.3f, 1, 5, i, DARK, 0xFF667086, left); }
        for (int i = 0, n = m.some(22, 14); i < n; i++) {
            float dx = way(i, n, 0), dy = way(i, n, 1), dz = way(i, n, 2), ex = dx * c - dy * s, ey = dx * s + dy * c, l = reach * (i % 3 == 0 ? 1.15f : 0.75f);
            spike(m, x + ex * r * 0.5f, y + ey * r * 0.5f, z + dz * r * 0.5f, ex * l, ey * l, dz * l, r * 0.26f, i, left);
        }
    }

    /** The urchin bursts: its heart splits, its spikes fly out every way and stick in the ground round about. */
    private static void urchinBurst(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), fly = ease(t / 6.5f), left = 1 - smooth((e - 0.7f) / 0.3f), R = 2.7f * p;
        if (t < 3.5f) ball(m, 0, 0, 0, 0.55f * p * (1 + t * 0.25f), 1.0f * p, t * 0.6f, 1);
        for (int i = 0, n = m.some(34, 20); i < n; i++) {
            float dx = way(i, n, 0), dy = way(i, n, 1) * 0.75f + 0.14f, dz = way(i, n, 2), q = len(dx, dy, dz); dx /= q; dy /= q; dz /= q;
            float v = 0.7f + 0.45f * rnd(i, 3), d = R * v * fly, l = (i % 3 == 0 ? 1.45f : 0.9f) * p * smooth(t / 1.5f + 0.2f) * (1 - smooth((e - 0.82f) / 0.18f)), y = dy * d - 0.6f * p * e * e;
            if (y < -0.9f) { float k = -0.9f / y; spike(m, dx * d * k, -0.9f - 0.15f, dz * d * k, -dx * l * 0.55f, l * 0.85f, -dz * l * 0.55f, 0.14f * p, i, left); continue; }   // stuck in the ground
            spike(m, dx * d, y, dz * d, dx * l, dy * l, dz * l, 0.21f * p, i, left); spike(m, dx * d, y, dz * d, -dx * l * 0.45f, -dy * l * 0.45f, -dz * l * 0.45f, 0.18f * p, i, left);
            if (i % 2 == 0 && t < 8) band(m, dx * d * 0.3f, y * 0.3f, dz * d * 0.3f, dx * d, y, dz * d, 0.09f * p, alpha(COLD, 0), alpha(WHITE, 1 - t / 8));
        }
        flash(m, 0, 0, 0, 1.8f * p, t / 10, 5);
        float h = t / (dur * 0.6f);
        ripple(m, 0, 0, 0, 0, 1, 0, R * 1.3f, h, WHITE); ripple(m, 0, 0, 0, 1, 0, 0.4f, R, h * 1.2f, COLD); ripple(m, 0, -0.9f, 0, 0, 1, 0, R * 1.2f, h * 0.9f, DUST);
        for (int i = 0, n = m.some(7, 4); i < n; i++) { float a = i * 2.4f, d = R * 0.55f * fly; m.sprite(SMOKE, false, cos(a) * d * 0.6f, 0.3f * p * (rnd(i, 1) - 0.4f), sin(a) * d * 0.6f, p * (0.35f + 0.5f * e), i, alpha(0xFF4A4C55, 0.6f * (1 - e))); }
    }

    // ------------------------------------------------------------------ Spike Armor
    /** Gun-metal plates fly in out of the dust and clamp round the body, and spikes burst out of each; they stay while the armour holds. */
    private static void armor(MagicMesh m, float t, float dur) {
        float over = clamp((t - dur + 12) / 12), left = 1 - smooth((over - 0.5f) / 0.5f), turn = 0.008f * t; if (left <= 0) return;
        for (int row = 0; row < 2; row++) for (int i = 0, n = 6; i < n; i++) {
            float at = t - 1.2f * i - 2 * row, g = ease(at / 5), a = (i + 0.5f * row) * TAU / n + turn, c = cos(a), s = sin(a), far = 0.47f + 1.7f * (1 - g) + 1.2f * over * over, y = (row == 0 ? 0.86f : 1.24f) - 0.7f * over * over; if (at <= 0) continue;
            float hw = row == 0 ? 0.16f : 0.19f, hh = 0.17f;
            box(m, c * far, y, s * far, c * 0.055f, 0, s * 0.055f, -s * hw, 0, c * hw, c * 0.05f * (row == 0 ? -1 : 1), hh, s * 0.05f * (row == 0 ? -1 : 1), DARK, 0xFF8791A6, left);
            box(m, c * (far + 0.06f), y + (row == 0 ? -hh : hh) * 0.95f, s * (far + 0.06f), c * 0.02f, 0, s * 0.02f, -s * hw * 1.05f, 0, c * hw * 1.05f, 0, 0.022f, 0, STEEL, WHITE, left);   // a bright rim
            float o = ease((at - 5) / 3), l = (row == 0 ? 0.46f : 0.85f) * o * (1 - 0.5f * over), up = row == 0 ? -0.18f : 0.32f;
            if (o <= 0) continue;
            spike(m, c * (far + 0.02f), y, s * (far + 0.02f), c * l, up * l, s * l, row == 0 ? 0.09f : 0.12f, a, left);
            if (row == 1) for (int k = -1; k < 2; k += 2) { float b = a + 0.25f * k; spike(m, cos(b) * far, y + 0.06f, sin(b) * far, cos(b) * l * 0.45f, l * 0.52f, sin(b) * l * 0.45f, 0.055f, b, left); }
        }
        for (int i = 0; i < 4; i++) { float a = i * PI / 2 + PI / 4 + turn, c = cos(a), s = sin(a), o = ease((t - 12 - i) / 4) * (1 - over); if (o > 0) grown(m, c * 0.55f, 1.18f - 0.7f * over * over, s * 0.55f, c * 0.9f * o, 0.32f * o, s * 0.9f * o, 0.14f, a, left); }
        hoop(m, 0, 0.62f - 0.5f * over, 0, 0, 1, 0, 0.4f, 0.045f, 0.06f, -turn, 18, DARK, STEEL, left * smooth(t / 6));
        if (t < 22) {                                                                            // the forge: a ring of spikes from the ground, gone when the plates are on
            float g = ease(t / 4) * (1 - smooth((t - 14) / 8));
            for (int i = 0; i < 10; i++) { float a = i * TAU / 10 + 0.3f, c = cos(a), s = sin(a), h = (0.9f + 0.4f * (i % 2)) * g; spike(m, c * 1.25f, -0.1f, s * 1.25f, -c * h * 0.3f, h, -s * h * 0.3f, 0.15f, a, 1); }
            heave(m, 0, 0, 0, 1.45f, 9, 2, smooth(t / 4), 1 - smooth((t - 14) / 8));
            dust(m, 0, 0, 0, 1.5f, t / 22, 9, 5);
            ripple(m, 0, 0.1f, 0, 0, 1, 0, 3.0f, t / 14, COLD);
        }
        if (t > 9 && t < 20) sparks(m, 0, 1.1f, 0, 1.4f, (t - 9) / 11, 14, 8, WHITE, COLD);
        if (over > 0) clods(m, 0, 0.2f, 0, 1.3f, over, 8, 4);
    }

    // ------------------------------------------------------------------ Impaling Field
    /** A web of cracks spreads from the caster and tall barbed stakes shoot up out of it, here and there, without end. */
    private static void impale(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 10) / 10), in = ease(t / 7); if (left <= 0) return;
        for (int k = 0, n = m.some(9, 6); k < n; k++) {                                            // the web: jagged cracks, each with two forks
            float mx = 0, mz = 0;
            for (int i = 0; i <= 10; i++) { float f = i / 10f, q = 0.8f + (r - 0.8f) * f * in, a = k * TAU / n + (rnd(i, k) - 0.5f) * 1.6f / (q + 1), x = cos(a) * q, z = sin(a) * q; if (i == 4) { mx = x; mz = z; } m.point(x, 0.04f, z, 0.13f * (1 - 0.85f * f), alpha(CRACKC, 0.9f * left)); }
            m.blade(RIBBON, false, 0, 0.5f, -sin(k * TAU / n), 0, cos(k * TAU / n));
            for (int o = -1; o < 2; o += 2) { float a = k * TAU / n + o * 0.75f, l = r * 0.27f * in;
                for (int i = 0; i <= 4; i++) { float f = i / 4f, j = (rnd(i, k + o + 9) - 0.5f) * 0.45f * f; m.point(mx + cos(a + j) * l * f, 0.042f, mz + sin(a + j) * l * f, 0.075f * (1 - 0.9f * f), alpha(CRACKC, 0.85f * left)); }
                m.blade(RIBBON, false, 0, 0.5f, -sin(a), 0, cos(a)); }
        }
        m.sign(SOFT, false, 0, 0.02f, 0, 0, 1, 0, r * 1.25f, 0, alpha(CRACKC, 0.4f * left * in));
        for (int i = 0, n = m.some(17, 9); i < n; i++) {
            float life = 22, at = t - 2 - 1.25f * i; if (at < 0) continue;
            int turn = (int) (at / life) * 17 + i; float f = at % life, a = turn * 2.39996f, q = r * (0.34f + 0.62f * rnd(turn, 2)), x = cos(a) * q, z = sin(a) * q;
            float up = f < 6 ? 0.06f * f / 6 : ease((f - 6) / 2.5f), down = 1 - smooth((f - life + 6) / 6), h = (3.3f + 1.3f * rnd(turn, 5)) * up * down * left, lx = 0.22f * (rnd(turn, 3) - 0.5f), lz = 0.22f * (rnd(turn, 4) - 0.5f);
            crack(m, x, 0, z, 0.9f * ease(f / 6), turn, down * left);
            if (f < 6) { ripple(m, x, 0.07f, z, 0, 1, 0, 1.0f, 1 - f / 6.5f, COLD); continue; }
            stake(m, x, z, lx, lz, h, a);
            heave(m, x, 0, z, 0.55f, 4, turn, smooth(up), down * left);
            clods(m, x, 0.1f, z, 1.1f, (f - 6) / 13, 5, turn);
            if (f < 14) { sparks(m, x, 0.5f, z, 1.2f, (f - 6) / 8, 7, turn, WHITE, COLD); }
        }
        float beat = t % 10;
        if (t > 8 && beat < 7) ripple(m, 0, 0.1f, 0, 0, 1, 0, r * 1.1f, beat / 7, DUST);
    }

    /** One impaling stake: a long thin point out of the ground with barbs that hook downwards. */
    private static void stake(MagicMesh m, float x, float z, float lx, float lz, float h, float turn) {
        if (h < 0.1f) return;
        spike(m, x, -0.15f, z, lx * h, h, lz * h, 0.3f, turn, 1);
        for (int k = 0; k < 3; k++) { float a = turn + k * TAU / 3, f = 0.62f - 0.1f * k, q = h * 0.17f; spike(m, x + lx * h * f, h * f, z + lz * h * f, cos(a) * q, -q * 0.6f, sin(a) * q, 0.13f, a, 1); }
        spike(m, x + 0.2f, -0.1f, z, 0.6f, h * 0.27f, 0.15f, 0.15f, turn, 1);
        spike(m, x - 0.15f, -0.1f, z + 0.1f, -0.45f, h * 0.33f, 0.4f, 0.15f, turn + 1, 1);
    }

    // ------------------------------------------------------------------ Spike Jab
    /** Three quick thrusts of long needles that jut from the arm, fanned across the cone. */
    private static void jab(MagicMesh m, float t, float dur, float L) {
        float left = 1 - smooth((t - dur + 3) / 3), ax = 1.3f, ay = -0.55f, az = 1.1f; if (left <= 0) return;
        for (int i = 0; i < 12; i++) {
            int wave = i % 3; float t0 = t + 1.5f - 2.6f * wave, ext = t0 <= 0 ? 0 : ease(t0 / 2.6f) * (1 - 0.45f * smooth((t0 - 6) / 4)), fan = (i / 11f - 0.5f); if (ext <= 0) continue;
            float tx = (L + 0.4f) * (0.76f + 0.26f * rnd(i, 1)) * (1 - 0.35f * fan * fan), ty = (i % 4 - 1.3f) * 0.65f + 0.35f * rnd(i, 2), tz = fan * L * 1.3f + 0.3f;
            float dx = (tx - ax) * ext, dy = (ty - ay) * ext, dz = (tz - az) * ext;
            spike(m, ax + 0.12f * rnd(i, 3), ay + 0.3f * (rnd(i, 4) - 0.5f), az + 0.5f * fan, dx, dy, dz, 0.21f, i, left);
            if (i % 2 == 0) spike(m, ax + dx * 0.4f, ay + dy * 0.4f, az + dz * 0.4f, dx * 0.22f, dy * 0.22f + 0.45f * ext, dz * 0.22f, 0.07f, i, left);       // a thorn off the needle
            if (t0 > 1.5f && t0 < 7) flash(m, ax + dx, ay + dy, az + dz, 0.4f, (t0 - 1.5f) / 5.5f, i);
        }
        float g = ease(t / 2.5f + 0.3f) * left;
        for (int i = 0; i < 9; i++) { float a = i * TAU / 9 + 0.3f, l = 0.9f * g; spike(m, ax + 0.1f, ay, az, 0.25f * l, cos(a) * l, sin(a) * l, 0.1f, a, left); }
        rock(m, ax + 0.05f, ay, az, 0.24f * g, 1.3f, DARK, STEEL);
        for (int k = 0; k < 3; k++) { float e = (t - 2.6f * k) / 7; if (e <= 0 || e >= 1) continue;
            for (int i = 0; i <= 14; i++) { float a = -0.95f + 1.9f * i / 14f, q = L * (0.45f + 0.6f * ease(e)); m.point(cos(a) * q, -0.25f, sin(a) * q, 0.16f * sin(PI * i / 14f) * (1 - e), alpha(WHITE, 1 - e)); } m.ribbon(RIBBON, false, 0, 0.5f); }
    }

    // ------------------------------------------------------------------ Spike Vault
    /** A great spike drives up and forward from behind his heels and flings him into the air; two more splay at the sides and the ground bursts backwards. */
    private static void vault(MagicMesh m, float t, float dur) {
        float g = ease((t + 0.8f) / 4), left = 1 - smooth((t - dur + 7) / 7), sink = 1.6f * (1 - left); if (left <= 0) return;
        grown(m, -2.3f, -0.3f - sink, 0, 2.4f * g, 2.45f * g, 0, 0.5f, 0.7f, 1);
        for (int s = -1; s < 2; s += 2) {
            spike(m, -0.6f, -0.2f - sink, s * 0.9f, 0.6f * g, 2.9f * g, s * 1.2f * g, 0.34f, s, 1);
            spike(m, 0.3f, -0.15f - sink, s * 0.65f, 1.15f * g, 1.0f * g, s * 0.8f * g, 0.18f, s + 2, 1);
            spike(m, -1.5f, -0.15f - sink, s * 0.8f, -0.8f * g, 1.2f * g, s * 0.85f * g, 0.19f, s + 3, 1);
        }
        crack(m, -0.6f, 0, 0, 2.0f * ease(t / 4), 5, left);
        heave(m, -0.4f, -sink * 0.15f, 0, 1.25f, 7, 1, g, left);
        clods(m, -1.0f, 0.1f, 0, 2.2f, t / 16, 14, 7);
        dust(m, -0.5f, 0, 0, 1.8f, t / 16, 9, 3);
        for (int k = 0; k < 2; k++) ripple(m, -0.2f + 0.6f * k, 1.0f + 0.9f * k, 0, 0.6f, 0.8f, 0, 1.9f - 0.4f * k, (t - 2 - 2 * k) / 10, COLD);
        for (int i = 0; i < 6; i++) { float a = i * TAU / 6, on = clamp(1 - (t - 3) / 9) * smooth(t / 2); band(m, cos(a) * 0.55f, 0.2f, sin(a) * 0.55f, 0.6f + cos(a) * 0.75f, 2.6f, sin(a) * 0.75f, 0.07f, alpha(COLD, 0), alpha(WHITE, on)); }
    }

    // ------------------------------------------------------------------ Spike Snare
    /** Eight jointed spikes rise round the foe and hook over its head into a cage, barbs turned inward; they snap shut and hold. */
    private static void snare(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 7) / 7), up = ease(t / 4), shut = ease((t - 3) / 3.5f), sink = 1.2f * (1 - left); if (left <= 0) return;
        float R = Math.max(1.55f, r * 1.1f), squeeze = t > 10 ? 0.04f * (float) Math.max(0, Math.sin(t * 0.42f)) : 0;
        crack(m, 0, 0, 0, R * 1.5f * ease(t / 4), 6, left);
        for (int i = 0; i < 8; i++) {
            float a = i * TAU / 8 + 0.39f, c = cos(a), s = sin(a), h = 2.9f * up, open = mix(R * 1.45f, R * (0.98f - squeeze), shut);
            float mx = c * open, mz = s * open, my = h - sink;
            float bl = len(mx - c * R, h, mz - s * R);
            profile(); turn(0, 0.42f, DARK, 0xFF8791A6); turn(bl * 0.36f, 0.22f, DARK, 0xFF8791A6); turn(bl * 0.4f, 0.37f, DARK, STEEL); turn(bl * 0.72f, 0.18f, DARK, 0xFF8791A6); turn(bl * 0.76f, 0.32f, DARK, STEEL); turn(bl * 1.04f, 0.2f, DARK, 0xFF8791A6);
            lathe(m, c * R, -0.1f - sink, s * R, mx - c * R, h, mz - s * R, 5, a, 1);
            float tx = mix(c * R * 1.2f, -c * 0.16f, shut), ty = mix(4.8f, 4.4f + 0.2f * (i % 2), shut) * up - sink, tz = mix(s * R * 1.2f, -s * 0.16f, shut);
            spike(m, mx, my, mz, tx - mx, ty - my, tz - mz, 0.27f, a, 1);
            float b = ease((t - 6 - 0.3f * i) / 3) * left, l = 0.85f * b;
            spike(m, mix(c * R, mx, 0.72f), h * 0.72f - sink, mix(s * R, mz, 0.72f), -c * l, 0.1f * l, -s * l, 0.1f, a, 1);
            spike(m, mix(c * R, mx, 0.4f), h * 0.4f - sink, mix(s * R, mz, 0.4f), c * l - s * l * 0.7f, 0.25f * l, s * l + c * l * 0.7f, 0.1f, a, 1);
            spike(m, mx, my, mz, c * 0.9f * up, (i % 2 == 0 ? 0.9f : 0.3f) * up, s * 0.9f * up, 0.23f, a, left);
            spike(m, c * (R + 0.45f), -0.1f - sink, s * (R + 0.45f), c * 0.5f * up, 0.8f * up, s * 0.5f * up, 0.13f, a, 1);
            if (i % 2 == 0) slab(m, c * (R + 0.35f), 0.08f, s * (R + 0.35f), a, 0.55f * up, 0.3f * up, 0.25f, left);
        }
        float e = (t - 6) / 9;
        if (e > 0 && e < 1) { flash(m, 0, 4.4f - sink, 0, 1.3f, e, 3); ripple(m, 0, 4.4f, 0, 0, 1, 0, 2.2f, e, WHITE); ripple(m, 0, 0.12f, 0, 0, 1, 0, R * 2.2f, e, DUST); }
        clods(m, 0, 0.1f, 0, R * 1.3f, t / 14, 10, 2);
        dust(m, 0, 0, 0, R * 1.2f, t / 14, 8, 4);
    }

    // ------------------------------------------------------------------ Spike Garden
    /** A garden of spikes: agave-like rosettes, tall stalks that bloom into urchins, and between them points that stab up again and again. */
    private static void garden(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 10) / 10), k = Math.min(1.15f, 0.4f + 0.13f * r); if (left <= 0) return;
        m.sign(SOFT, false, 0, 0.02f, 0, 0, 1, 0, r * 1.3f, 0, alpha(0xFF10161A, 0.55f * left * smooth(t / 8)));
        float beat = t % 10;
        for (int i = 0, n = m.some(10, 7); i < n; i++) {                                            // the border of rosettes
            float a = i * TAU / n, g = ease((t - 0.5f * i) / 4) * left; if (g <= 0) continue;
            rosette(m, cos(a) * r * 0.92f, sin(a) * r * 0.92f, 1.75f * k * g, i, m.some(6, 5));
        }
        for (int i = 0, n = m.some(6, 4); i < n; i++) {                                             // the flowers
            float a = i * TAU / n + 0.55f, q = r * (i % 2 == 0 ? 0.62f : 0.38f), x = cos(a) * q, z = sin(a) * q, g = ease((t - 4 - 1.5f * i) / 6) * left; if (g <= 0) continue;
            float h = (4.0f + 1.8f * rnd(i, 2)) * k * g, sway = 0.12f * sin(t * 0.12f + i * 2), bloom = ease((t - 9 - 1.5f * i) / 5) * left * (1 + 0.18f * (float) Math.max(0, Math.sin(PI * beat / 4)) * (beat < 4 ? 1 : 0));
            spike(m, x, -0.1f, z, sway * 1.2f, h * 1.2f, sway * 0.6f, 0.28f * k, i, 1);
            float hx = x + sway, hz = z + sway * 0.5f;
            rock(m, hx, h, hz, 0.58f * k * bloom, i + t * 0.02f, DARK, STEEL);
            for (int j = 0, c = m.some(12, 9); j < c; j++) { float dx = way(j, c, 0), dy = way(j, c, 1), dz = way(j, c, 2), l = 1.75f * k * bloom; spike(m, hx + dx * 0.1f, h + dy * 0.1f, hz + dz * 0.1f, dx * l, dy * l, dz * l, 0.22f * k, j, 1); }
            rosette(m, x, z, 0.62f * k * g, i + 20, 4);
        }
        for (int i = 0, n = r < 2 ? 0 : m.some(9, 5); i < n; i++) {                                 // the stabbing points
            float life = 20, at = t - 4 - 2.1f * i; if (at < 0) continue;
            int turn = (int) (at / life) * 29 + i; float f = at % life, a = turn * 2.39996f, q = r * 0.82f * (float) Math.sqrt(rnd(turn, 2)), x = cos(a) * q, z = sin(a) * q;
            float up = f < 3 ? 0.1f * f / 3 : ease((f - 3) / 2.2f), down = 1 - smooth((f - life + 6) / 6), h = (3.1f + 1.1f * rnd(turn, 5)) * k * up * down * left;
            spike(m, x, -0.1f, z, 0.35f * (rnd(turn, 3) - 0.5f) * h, h, 0.35f * (rnd(turn, 4) - 0.5f) * h, 0.3f * k, a, 1);
            slab(m, x + 0.35f, 0.07f, z, 0, 0.6f, 0.22f * up * down * left, 0.18f, 1);
            slab(m, x - 0.3f, 0.07f, z + 0.2f, 2.6f, 0.5f, 0.19f * up * down * left, 0.16f, 1);
            if (f > 3 && f < 12) { float e = (f - 3) / 9; sparks(m, x, 0.3f, z, 1.0f, e, 7, turn, WHITE, COLD); ripple(m, x, 0.08f, z, 0, 1, 0, 1.1f, e, DUST); }
        }
        if (t > 8 && beat < 8) ripple(m, 0, 0.1f, 0, 0, 1, 0, r, beat / 8, COLD);
    }

    /** A low plant of blades: broad flat points that splay out and up from one root. */
    private static void rosette(MagicMesh m, float x, float z, float s, int seed, int n) {
        if (s < 0.05f) return;
        for (int j = 0; j < n; j++) { float a = j * TAU / n + seed, c = cos(a), d = sin(a), rise = j % 2 == 0 ? 0.55f : 1.0f, l = s * (j % 2 == 0 ? 1.0f : 0.85f); spike(m, x, -0.08f, z, c * l * (1.25f - rise), l * rise, d * l * (1.25f - rise), 0.14f * s, a, 1); }
        spike(m, x, -0.08f, z, 0.05f, s * 1.25f, 0.05f, 0.1f * s, seed, 1);
    }
}
