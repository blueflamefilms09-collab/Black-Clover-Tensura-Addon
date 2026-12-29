package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSoft.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Snow Magic, one drawing for each spell: soft powder, six-armed crystals, packed voxel snow, drifts and little snow friends. */
final class SnowSpells extends MagicArt {
    private static final String[] PAGES = {"attribute_bolt", "attribute_cut", "attribute_field", "attribute_domain", "attribute_guard", "snow_drift", "frost_crystal", "whiteout",
        "miniature_snow_garden", "snow_barrier", "snow_binding", "snow_powder_burst", "snowball_barrage", "frostbite_wind", "snow_avalanche"};
    private static final int LOW = 0xFF86A8DA, WHITE = 0xFFFFFFFF, PALE = 0xFFD6E9FC, ICE = 0xFF6FA8E6, DEEP = 0xFF4673BC, SHADE = 0xFF9FBCE4, RIM = 0xFFB9D2F2;
    private static final int KIT = NAMES.length - 1;
    private static final PaintFigure BALL = new PaintFigure("snow_ball", KIT), BLOCK = new PaintFigure("snow_block", KIT), PINE = new PaintFigure("snow_pine", KIT), FRIEND = new PaintFigure("snow_friend", KIT), HOUSE = new PaintFigure("snow_house", KIT);

    @Override String[] pages() { return PAGES; }

    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        switch (spell) {
            case 0 -> bullet(m, t, dur, len, p);
            case 1 -> crescent(m, t, dur, len, p);
            case 5 -> drift(m, t, dur, len, p);
            case 12 -> barrage(m, t, dur, len, p);
            case 13 -> wind(m, t, dur, len, p);
            default -> { return false; }
        }
        return true;
    }
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        switch (spell) {
            case 2 -> blizzard(m, t, dur, r);
            case 3 -> golemBirth(m, t, dur, r);
            case 6 -> frostCrystal(m, t, dur, r);
            case 7 -> whiteout(m, t, dur, r);
            case 8 -> garden(m, t, dur, r);
            case 9 -> barrier(m, t, dur, r);
            case 10 -> binding(m, t, dur, r);
            case 11 -> powder(m, t, dur, r);
            case 14 -> avalanche(m, t, dur, r);
            default -> { return false; }
        }
        return true;
    }
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        switch (spell) {
            case 0 -> bloom(m, t, dur, p);
            case 4 -> armour(m, t, dur, p);
            case 12 -> splat(m, t, dur, p);
            default -> { return false; }
        }
        return true;
    }

    // ------------------------------------------------------------------ shared pieces
    /** A flake: six flat arms with side twigs, deep blue at the root and white at the tips. 18 faces, 6 when {@code small}. */
    private static void flake(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float r, float spin, float left, boolean small) {
        if (r * left < 0.02f) return; axes(nx, ny, nz); float ax = F[0], ay = F[1], az = F[2], bx = F[3], by = F[4], bz = F[5], cx = F[6], cy = F[7], cz = F[8];
        for (int i = 0; i < 6; i++) {
            float a = spin + i * TAU / 6, ux = bx * cos(a) + cx * sin(a), uy = by * cos(a) + cy * sin(a), uz = bz * cos(a) + cz * sin(a);
            arm(m, x, y, z, ux, uy, uz, ax, ay, az, r, 0.10f * r, left);
            if (!small) for (int k = -1; k <= 1; k += 2) { float o = a + k * 0.95f; arm(m, x + ux * r * 0.5f, y + uy * r * 0.5f, z + uz * r * 0.5f, bx * cos(o) + cx * sin(o), by * cos(o) + cy * sin(o), bz * cos(o) + cz * sin(o), ax, ay, az, r * 0.38f, 0.07f * r, left); }
        }
    }
    private static void arm(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float nx, float ny, float nz, float l, float w, float left) {
        float ux = ny * dz - nz * dy, uy = nz * dx - nx * dz, uz = nx * dy - ny * dx;
        for (int v = 0; v < 2; v++) for (int u = -1; u <= 1; u += 2) { float al = l * v, q = u * w * (v == 0 ? 1 : 0.55f); m.node(x + dx * al + ux * q, y + dy * al + uy * q, z + dz * al + uz * q, 0.4f, 0.4f, alpha(v == 0 ? ICE : u < 0 ? PALE : WHITE, left)); }
        m.net(MOON, false, 2);
    }
    /** A flake that looks at you. */
    private static void faceFlake(MagicMesh m, float x, float y, float z, float r, float spin, float left, boolean small) { flake(m, x, y, z, m.eye(0) - x, m.eye(1) - y, m.eye(2) - z, r, spin, left, small); }
    /** A lump of snow thrown out that falls back; {@code e} 0..1. */
    private static void chunks(MagicMesh m, float x, float y, float z, float r, float e, int many, int salt, float floor, float size) {
        if (e <= 0 || e >= 1) return;
        for (int i = 0, n = m.some(many, many / 3); i < n; i++) { float d = r * (0.45f + 0.75f * rnd(i, salt)) * ease(e * 1.3f), s = size * (0.6f + 0.8f * rnd(i, salt + 1)) * (1 - smooth((e - 0.65f) / 0.35f));
            float px = x + way(i, n, 0) * d, pz = z + way(i, n, 2) * d, py = Math.max(floor + s * 0.6f, y + Math.abs(way(i, n, 1)) * d + 0.5f * r * e - 1.8f * r * e * e);
            if (i % 2 == 0) heap(m, px, py, pz, s, 1, LOW, WHITE, i + salt); else stone(m, px, py, pz, s * 0.7f, e * 7 + i, e * 5 + i * 2, SHADE, WHITE); }
    }
    /** A voxel block of packed snow, {@code wide} blocks across, round its middle. */
    private static void block(MagicMesh m, float x, float y, float z, float wide, float yaw, float tip) { if (wide > 0.04f) BLOCK.draw(m, x, y, z, wide / 16, yaw, tip, -99, 99, 0.1f, 0xFFFFFFFF); }
    /** A flat ring of snow laid on the ground, uneven at both rims. */
    private static void drifted(MagicMesh m, float x, float y, float z, float in, float out, int sides, int inner, int outer, float left, int seed) {
        if (left < 0.04f || out < 0.1f) return; int n = m.some(sides, 14);
        for (int i = 0; i <= n; i++) { float a = i * TAU / n, w = 1 + 0.09f * sin(a * 5 + seed) + 0.06f * sin(a * 9 - seed), c = cos(a), s = sin(a), mid = in + (out - in) * 0.55f;
            m.node(x + c * in * w, y, z + s * in * w, 0.5f, 0.5f, alpha(inner, 0)); m.node(x + c * mid * w, y + 0.05f, z + s * mid * w, 0.5f, 0.5f, alpha(inner, left)); m.node(x + c * out * w, y, z + s * out * w, 0.5f, 0.5f, alpha(outer, left)); }
        m.net(SOFT, false, 3);
    }
    /** A band of wind round a centre: an arm of powder from angle a0 over {@code sweep}. */
    private static void band(MagicMesh m, float cx, float cy, float cz, float r0, float r1, float y1, float a0, float sweep, float half, float thick, int dark) {
        if (thick < 0.03f) return;
        for (int i = 0; i < 14; i++) { float f = i / 13f, a = a0 + sweep * f, r = mix(r0, r1, f); X[i] = cx + cos(a) * r; Y[i] = cy + (y1 - cy) * f + 0.12f * sin(f * 7 + a0); Z[i] = cz + sin(a) * r; W[i] = half * sin(PI * (0.06f + 0.9f * f)); A[i] = sin(PI * (0.08f + 0.86f * f)); }
        tube(m, 14, dark, WHITE, thick);
    }

    // ------------------------------------------------------------------ 0 Snow Bullet: a big packed voxel snowball with a comet tail and a spiral of flakes
    private static void bullet(MagicMesh m, float t, float dur, float len, float p) {
        float head = 1.6f + Math.max(0, len - 1.6f) * clamp(t / dur), left = 1 - smooth((t - dur + 3) / 3), far = clamp(head / Math.max(1, len)), d = 1.6f * p * (1 + 0.8f * far), back = Math.min(head - 1.2f, 5.5f), speed = Math.max(0.5f, (len - 1.6f) / dur);
        float open = t / 7;
        if (open < 1) { flake(m, 1.9f, 0, 0, 1, 0, 0, (0.6f + 1.5f * ease(open)) * p, t * 0.12f, 1 - open * open, false); m.wave(2.1f, 0, 0, 1, 0, 0, 2.2f * p, open, 0xFFBFE4FF); }
        for (int k = 0; k < 3; k++) { float x = 3.2f + 4.2f * k, age = (t - (x - 1.6f) / speed) / 9; if (x < len - 1 && age > 0 && age < 1) { hoop(m, x, 0, 0, 1, 0, 0, (0.7f + 1.0f * ease(age)) * p, 0.17f * p * (1 - age), 0.09f * (1 - age), t * 0.05f, 22, ICE, WHITE, 1);
                for (int i = 0; i < 8; i++) { float a = i * TAU / 8 + k, q = (0.9f + 1.1f * ease(age)) * p; heap(m, x, cos(a) * q, sin(a) * q, 0.14f * p * (1 - age), 1, LOW, WHITE, i); } } }
        BALL.draw(m, head, 0, 0, d / 16, PI / 2, t * 0.55f, -99, 99, 0.1f, 0xFFFFFFFF);
        for (int k = 0; k < 3; k++) { float a = k * TAU / 3 + t * 0.7f, q = p * (1.25f + 2.3f * far) * smooth(t / 3), x = head - 0.5f; if (x > 2.0f) BALL.draw(m, x, sin(a) * q, cos(a) * q, d * 0.52f / 16 * left, a, t * 0.8f, -99, 99, 0.1f, 0xFFFFFFFF);
            for (int i = 0; i <= 6; i++) { float f = i / 6f, b = a - 1.9f * f; m.point(Math.max(1.6f, x - 2.4f * f), sin(b) * q, cos(b) * q, 0.3f * p * (1 - f), alpha(i < 2 ? WHITE : PALE, (1 - f) * left)); } m.ribbon(SOFT, false, 0, 0.5f); }
        for (int i = 0, n = m.some(10, 5); i < n; i++) { float f = (i + frac(t * 0.21f)) / n, x = head - back * f - 0.45f * d; if (x > 1.3f) puff(m, x, 0.14f * p * sin(i * 2.1f + t * 0.3f), 0.14f * p * cos(i * 2.7f), p * (0.85f - 0.4f * f), LOW, WHITE, 0.85f * (1 - f) * left, i, t); }
        wake(m, t, 2.6f, Math.min(head - 1.5f, len - 1.5f), speed, p, 0.65f * left + 0.35f);
        for (int k = 0; k < 3; k++) for (int i = 0, n = m.some(7, 3); i < n; i++) { float f = (i + 0.3f) / n, x = head - back * 1.2f * f, a = k * TAU / 3 + x * 1.1f - t * 0.2f, q = d * (0.6f + 0.75f * f); if (x > 1.5f) faceFlake(m, x, cos(a) * q, sin(a) * q, 0.3f * p * (1 - 0.4f * f), t * 0.2f + i, left * (1 - f * 0.6f), true); }
        for (int k = 0; k < 4; k++) { float a = k * PI / 2 + 0.6f; for (int i = 0; i <= 8; i++) { float f = i / 8f, x = head - back * 1.4f * f, q = d * (0.45f + 0.75f * f); m.point(Math.max(1.4f, x), sin(a) * q * 0.7f, cos(a) * q, 0.28f * p * (1 - f), alpha(k % 2 == 0 ? PALE : WHITE, (1 - f) * left)); } m.ribbon(SOFT, false, 0, 0.5f); }
        if (head > 2.5f) star(m, head - 0.45f * d, (1.9f + 2.3f * far) * p * smooth(t / 3), t * 0.16f, left);
    }
    /** The crystal star the bullet rides in: six cut-ice arms with side twigs, deep blue in the shade so it stands against the sky. */
    private static void star(MagicMesh m, float x, float r, float spin, float left) {
        if (r * left < 0.05f) return;
        for (int i = 0; i < 6; i++) { float a = spin + i * TAU / 6, c = cos(a), s = sin(a);
            point3(m, x, c * r * 0.2f, s * r * 0.2f, -r * 0.4f, c * r * 0.85f, s * r * 0.85f, 0.19f * r * left, 0.2f, 0.3f, 0.45f, 4, a, DEEP, WHITE, 1);
            for (int k = -1; k <= 1; k += 2) { float o = a + k * 0.9f; point3(m, x - r * 0.21f, c * r * 0.55f, s * r * 0.55f, -r * 0.2f, cos(o) * r * 0.36f, sin(o) * r * 0.4f, 0.1f * r * left, 0.3f, 0.35f, 0.45f, 4, o, ICE, PALE, 1); } }
    }
    /** Snow left hanging where a shot has passed: it spreads wide of the path and thins away. */
    private static void wake(MagicMesh m, float t, float from, float to, float speed, float p, float left) {
        for (int i = 0, n = m.some(9, 5); i < n; i++) { float x = from + 1.6f * i; if (x > to) break; float age = (t - (x - 1.6f) / speed) / 16; if (age <= 0 || age >= 1) continue;
            for (int k = -1; k <= 1; k += 2) { float a = i * 0.9f + t * 0.05f, q = p * (0.8f + 1.7f * ease(age)), y = k * 0.45f * q * sin(a) - 0.5f * age * age, z = k * q * cos(a);
                puff(m, x, y, z, p * (0.4f + 0.35f * age), LOW, WHITE, (1 - age * age) * left, i + k, t);
                heap(m, x + 0.5f, y * 1.3f - 0.2f * q, z * 0.75f, 0.2f * p * (1 - age) * left, 1, LOW, WHITE, i * 2 + k);
                faceFlake(m, x + 0.9f, -k * 0.7f * q * cos(a), k * 1.15f * q * sin(a), 0.42f * p, t * 0.15f + i, (1 - age * age) * left, i % 2 == 0); } }
    }
    /** Its hit: a great six-pointed star of snow springs out of the ball, powder and lumps fly. */
    private static void bloom(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), g = ease(e * 3.2f), left = 1 - smooth((e - 0.6f) / 0.4f);
        float ex = m.eye(0), ey = m.eye(1), ez = m.eye(2), l = Math.max(0.1f, len(ex, ey, ez)); axes(ex / l, ey / l, ez / l); float bx = F[3], by = F[4], bz = F[5], cx = F[6], cy = F[7], cz = F[8];
        for (int i = 0; i < 6; i++) { float a = i * TAU / 6 + 0.5f, ux = bx * cos(a) + cx * sin(a), uy = by * cos(a) + cy * sin(a), uz = bz * cos(a) + cz * sin(a), s = 0.35f * p * g, reach = 1.3f * p * g * (0.6f + 0.4f * left);
            point3(m, ux * s, uy * s, uz * s, ux * reach, uy * reach, uz * reach, 0.24f * p * left, 0.45f, 0.45f, 0.7f, 5, a, LOW, WHITE, 1);
            float o = a + TAU / 12, vx = bx * cos(o) + cx * sin(o), vy = by * cos(o) + cy * sin(o), vz = bz * cos(o) + cz * sin(o);
            point3(m, vx * s, vy * s, vz * s, vx * reach * 0.55f, vy * reach * 0.55f, vz * reach * 0.55f, 0.15f * p * left, 0.5f, 0.45f, 0.7f, 4, o, LOW, PALE, 1); }
        heap(m, 0, 0, 0, 0.55f * p * g * left, 1, LOW, WHITE, 3);
        for (int i = 1; i <= 3; i++) puff(m, 0.15f * sin(i * 3), p * (0.55f * i + 0.35f * e) * g, 0.15f * cos(i * 3), p * (0.62f - 0.11f * i) * (0.7f + 0.5f * e), LOW, WHITE, 0.95f * left, i + 7, t);
        point3(m, 0, 0.3f * p, 0, 0, 2.2f * p * g * left, 0, 0.3f * p * left, 0.4f, 0.45f, 0.7f, 6, 0.3f, LOW, WHITE, 1);
        for (int i = 0, n = m.some(9, 4); i < n; i++) { float a = i * TAU / n, q = p * (0.55f + 0.85f * ease(e * 1.6f)); puff(m, cos(a) * q * 0.6f, q * 0.7f * sin(a * 1.7f + i), sin(a) * q, p * (0.34f + 0.3f * e), LOW, WHITE, 0.8f * (1 - e), i, t); }
        chunks(m, 0, 0, 0, 1.9f * p, e, 16, 5, -1.3f, 0.2f * p);
        flake(m, 0, -0.9f, 0, 0, 1, 0, 1.9f * p * ease(e * 2.5f), 0.3f, left, false);
        ripple(m, 0, -0.85f, 0, 0, 1, 0, 2.1f * p, e * 1.6f, WHITE);
    }

    // ------------------------------------------------------------------ 1 Snow Crescent: a tall tilted blade of hard snow that flies out and leaves a furrow with ice teeth
    private static void crescent(MagicMesh m, float t, float dur, float len, float p) {
        float go = ease(t / 8), x = 2.0f + (len - 2.0f) * go, left = 1 - smooth((t - 12) / 5), R = 1.85f * p * (0.55f + 0.45f * smooth(t / 4)), tilt = 0.55f;
        float ct = cos(tilt), st = sin(tilt);
        for (int copy = 2; copy >= 0; copy--) {
            float back = copy * 0.9f * p, fade = left * (copy == 0 ? 1 : copy == 1 ? 0.5f : 0.25f), cx = x - back; if (fade < 0.03f || cx < 1.7f) continue;
            for (int side = -1; side <= 1; side += 2) {
                for (int i = 0; i <= 16; i++) { float f = i / 16f, a = (f - 0.5f) * 3.6f, w = Math.max(0, cos((f - 0.5f) * PI)), fwd = cx + 0.9f * p * w - 0.5f;
                    float ou = sin(a) * R, ov = (cos(a) - 0.35f) * R, iu = ou * (1 - 0.34f * w), iv = ov - 1.15f * p * w, mu = (ou + iu) * 0.5f, mv = (ov + iv) * 0.5f;
                    m.node(fwd, ov * ct + ou * st, ou * ct - ov * st, 0.3f, 0.3f, alpha(copy == 0 ? DEEP : ICE, fade));
                    m.node(fwd + side * 0.24f * p * w, mv * ct + mu * st, mu * ct - mv * st, 0.4f, 0.4f, alpha(side > 0 ? PALE : WHITE, fade));
                    m.node(fwd, iv * ct + iu * st, iu * ct - iv * st, 0.6f, 0.6f, alpha(RIM, fade)); }
                m.net(copy == 0 ? MOON : SOFT, false, 3);
            }
        }
        for (int k = -1; k <= 1; k += 2) { float ou = sin(1.8f * k) * R, ov = (cos(1.8f) - 0.35f) * R; for (int i = 0; i <= 8; i++) { float f = i / 8f, fwd = Math.max(1.7f, x - 0.5f - 5.0f * f); m.point(fwd, ov * ct + ou * st, ou * ct - ov * st, 0.22f * p * (1 - f), alpha(f < 0.3f ? WHITE : PALE, left * (1 - f))); } m.ribbon(SOFT, false, 0, 0.5f); }
        for (int i = 0, n = m.some(18, 9); i < n; i++) { float f = (i + 0.5f) / n, a = (f - 0.5f) * 3.4f, q = rnd(i, 3), ou = sin(a) * R * (0.85f + 0.5f * q), ov = (cos(a) - 0.35f) * R * (0.85f + 0.5f * q), fwd = x - 0.5f - 2.2f * q * p; if (fwd > 1.8f) faceFlake(m, fwd, ov * ct + ou * st - 0.4f * q, ou * ct - ov * st, 0.2f * p, t * 0.3f + i, left, i % 3 != 0); }
        for (int i = 0, n = m.some(7, 4); i < n; i++) { float f = (i + 0.3f) / n, at = 2.0f + (len - 2.0f) * f, born = 8 * f * 0.6f, g = ease((t - born) / 5) * (1 - smooth((t - dur + 6) / 6)); if (g <= 0.02f) continue;
            for (int k = -1; k <= 1; k += 2) { heap(m, at, -1.55f, k * (0.55f + 0.25f * f) * p, 0.36f * p * g, 0.7f, LOW, WHITE, i + k * 9);
                point3(m, at + 0.3f, -1.55f, k * 0.42f * p, 0.35f * g, (0.55f + 0.5f * f) * p * g, k * 0.45f * g, 0.13f * p * g, 0.1f, 0.3f, 0.55f, 4, i, DEEP, WHITE, 1); } }
        if (t >= 6) ripple(m, len, 0, 0, 1, 0, 0, 1.6f * p, (t - 6) / 9, WHITE);
    }

    // ------------------------------------------------------------------ 2 Blizzard: a storm under its own snow cloud, bands of wind whirling out to drifts at the rim
    private static void blizzard(MagicMesh m, float t, float dur, float r) {
        float in = ease(t / 14), left = 1 - smooth((t - dur + 12) / 12), on = in * left; if (on < 0.02f) return;
        drifted(m, 0, 0.03f, 0, r * 0.45f, r * 1.04f * in, 34, PALE, SHADE, 0.85f * left, 3);
        for (int i = 0, n = m.some(22, 11); i < n; i++) { float a = i * TAU / n + 0.2f * rnd(i, 1), q = r * (0.93f + 0.12f * rnd(i, 2)); heap(m, cos(a) * q, 0.02f, sin(a) * q, (0.28f + 0.4f * rnd(i, 3)) * on, 0.75f, LOW, WHITE, i); }
        for (int k = 0, n = m.some(8, 5); k < n; k++) { float h = 0.45f + 0.34f * k, a0 = t * (0.20f - 0.008f * k) + k * 2.4f, f = frac(t * 0.018f + k * 0.37f); band(m, 0, h, 0, r * (0.30f + 0.25f * f), r * (0.75f + 0.33f * f), h + 0.5f, a0, 2.6f, 0.46f + 0.045f * k, on * (0.55f + 0.45f * sin(PI * f)), 0xFF6E90CC);
            for (int i = 0; i <= 10; i++) { float g = i / 10f, a = a0 + 0.3f + 2.4f * g, q = mix(r * (0.34f + 0.25f * f), r * (0.8f + 0.33f * f), g); m.point(cos(a) * q, h + 0.5f * g + 0.25f, sin(a) * q, 0.09f * sin(PI * g), alpha(WHITE, on * sin(PI * (0.1f + 0.85f * f)))); }
            m.ribbon(SOFT, false, 0, 0.5f); }
        for (int i = 0, n = m.some(70, 30); i < n; i++) { float f = frac(rnd(i, 4) + t * (0.030f + 0.02f * rnd(i, 5))), a = i * 2.39996f + t * 0.11f + 1.6f * f, q = r * (0.2f + 0.9f * f), h = 0.2f + 2.8f * rnd(i, 6) - 0.3f * f, k = sin(PI * f) * on;
            float vx = -sin(a) * 0.8f + cos(a) * 0.35f, vz = cos(a) * 0.8f + sin(a) * 0.35f; m.streak(SOFT, false, cos(a) * q, h, sin(a) * q, vx * 1.1f, -0.22f, vz * 1.1f, 0.12f, alpha(ICE, 0.1f * k), alpha(WHITE, k)); }
        for (int i = 0, n = m.some(34, 14); i < n; i++) { float f = frac(rnd(i, 11) + t * 0.028f), a = i * 2.39996f + t * 0.15f, q = r * (0.3f + 0.8f * f); faceFlake(m, cos(a) * q, 0.3f + 2.9f * rnd(i, 12) - 0.5f * f, sin(a) * q, 0.14f + 0.1f * rnd(i, 13), t * 0.3f + i, sin(PI * f) * on, true); }
        for (int i = 0, n = m.some(10, 5); i < n; i++) { float a = i * TAU / n + t * 0.09f, q = r * (0.55f + 0.45f * rnd(i, 7)), h = 0.7f + 2.1f * rnd(i, 8) + 0.3f * sin(t * 0.1f + i); flake(m, cos(a) * q, h, sin(a) * q, cos(a + t * 0.04f), 0.4f, sin(a + t * 0.04f), 0.5f + 0.2f * rnd(i, 9), t * 0.1f + i, on, false); }
        for (int i = 0, n = m.some(16, 8); i < n; i++) { float a = i * TAU / n - t * 0.025f, q = r * (i % 2 == 0 ? 0.8f : 0.45f), h = 3.7f + 0.35f * sin(i * 3.1f + t * 0.05f); puff(m, cos(a) * q, h, sin(a) * q, (0.95f + 0.4f * rnd(i, 10)) * in, 0xFF6C86B4, 0xFFE4F0FF, 0.88f * left, i, t); }
    }

    // ------------------------------------------------------------------ 3 Snow Golem: blocks of snow wind up out of the ground where the golem stands up
    private static void golemBirth(MagicMesh m, float t, float dur, float r) {
        float e = t / dur, left = 1 - smooth((e - 0.75f) / 0.25f);
        flake(m, 0, 0.06f, 0, 0, 1, 0, r * 1.25f * ease(t / 7), t * 0.03f, left, false);
        ripple(m, 0, 0.1f, 0, 0, 1, 0, r * 1.7f, t / 12, WHITE);
        for (int i = 0, n = m.some(22, 11); i < n; i++) { float f = i / (float) n, born = 9 * f, g = clamp((t - born) / 14), a = i * 2.39996f + t * 0.24f * (1 - 0.4f * f), h = 3.3f * ease(g) * (0.3f + 0.7f * f), q = r * (0.95f - 0.35f * sin(PI * g * 0.8f)) + r * 0.9f * smooth((t - 22 - 4 * f) / 8);
            float s = (0.34f + 0.2f * rnd(i, 1)) * smooth(g * 5) * left, fall = smooth((t - 22 - 4 * f) / 9); if (g > 0) block(m, cos(a) * q, h * (1 - fall * 0.85f) + 0.15f, sin(a) * q, s, a + t * 0.1f, t * 0.12f + i); }
        for (int i = 0, n = m.some(11, 6); i < n; i++) { float a = i * TAU / n + 0.3f, g = ease((t - i * 0.4f) / 7) * left; heap(m, cos(a) * r * 0.85f, 0, sin(a) * r * 0.85f, (0.33f + 0.2f * rnd(i, 3)) * g, 0.8f, LOW, WHITE, i); }
        for (int k = 0; k < 3; k++) band(m, 0, 0.2f, 0, r, r * 0.6f, 3.0f, k * TAU / 3 + t * 0.3f, 3.0f, 0.28f, 0.75f * span(t, 2, 7, 18, 27), LOW);
        float b = (t - 16) / (dur - 16);
        if (b > 0) { for (int i = 0, n = m.some(10, 5); i < n; i++) { float a = i * TAU / n, q = r * (0.8f + 0.9f * ease(b)); puff(m, cos(a) * q, 0.35f + 0.3f * rnd(i, 4), sin(a) * q, 0.45f + 0.35f * b, LOW, WHITE, 0.85f * (1 - b), i, t); }
            for (int i = 0; i < 6; i++) { float a = i * TAU / 6, q = r * (0.7f + 0.8f * ease(b)); faceFlake(m, cos(a) * q, 2.4f + 0.8f * ease(b) - b * b, sin(a) * q, 0.3f, t * 0.1f + i, 1 - b, false); } }
    }

    // ------------------------------------------------------------------ 4 Snow Armour: blocks fly in and freeze into four plates that turn round the body, over a ring of packed snow
    private static void armour(MagicMesh m, float t, float dur, float p) {
        float left = 1 - smooth((t - dur + 8) / 8), made = smooth((t - 10) / 5), R = 0.95f;
        if (t < 16) for (int i = 0, n = m.some(16, 9); i < n; i++) { float g = clamp((t - 0.35f * i) / 10), a = i * 2.39996f + 2.2f * g, q = mix(3.0f, R, ease(g)), h = mix(-0.95f + 2.4f * rnd(i, 1), -0.6f + 0.9f * rnd(i, 2), g); if (g < 1) block(m, cos(a) * q, h, sin(a) * q, 0.34f * smooth(g * 4), a, g * 6 + i); }
        float spin = t * 0.055f;
        for (int i = 0; i < 4; i++) { float a = spin + i * TAU / 4, c = cos(a), s = sin(a), g = made * left, y = -0.18f + 0.07f * sin(t * 0.11f + i * 1.6f), q = R + 1.2f * (1 - ease((t - 9) / 7)) + 1.3f * (1 - left);
            if (g < 0.03f) continue; float x = c * q, z = s * q;
            box(m, x, y, z, -s * 0.33f * g, 0, c * 0.33f * g, 0, 0.36f * g, 0, c * 0.075f, 0, s * 0.075f, LOW, WHITE, 1);
            box(m, x, y - 0.46f * g, z, -s * 0.19f * g, 0, c * 0.19f * g, 0, 0.12f * g, 0, c * 0.06f, 0, s * 0.06f, DEEP, PALE, 1);
            box(m, x, y + 0.42f * g, z, -s * 0.38f * g, 0, c * 0.38f * g, 0, 0.07f * g, 0, c * 0.11f, 0, s * 0.11f, SHADE, WHITE, 1);
            flake(m, c * (q + 0.09f), y, s * (q + 0.09f), c, 0, s, 0.27f * g, t * 0.02f, 1, false); }
        for (int i = 0, n = m.some(14, 7); i < n; i++) { float a = i * TAU / n - t * 0.012f, g = ease((t - 2 - 0.6f * i) / 7) * left; block(m, cos(a) * 1.35f, -0.9f + 0.09f * (i % 2), sin(a) * 1.35f, (0.32f + 0.12f * (i % 3)) * g, a, 0); }
        drifted(m, 0, -0.95f, 0, 0.7f, 1.95f * ease(t / 12), 24, WHITE, RIM, 0.75f * left, 1);
        for (int i = 0, n = m.some(12, 6); i < n; i++) { float f = frac(rnd(i, 5) + t * 0.014f), a = i * 2.39996f + t * 0.04f, q = 1.15f + 0.3f * rnd(i, 6); faceFlake(m, cos(a) * q, -0.9f + 2.2f * f, sin(a) * q, 0.11f + 0.04f * rnd(i, 7), t * 0.08f + i, sin(PI * f) * left, i % 3 != 0); }
        float flash = (t - 14) / 10;
        if (flash > 0 && flash < 1) { ripple(m, 0, -0.1f, 0, 0, 1, 0, 2.4f, flash, WHITE); ripple(m, 0, -0.9f, 0, 0, 1, 0, 2.8f, flash * 0.9f, PALE); for (int i = 0; i < 8; i++) { float a = i * TAU / 8; puff(m, cos(a) * (1.2f + flash), -0.5f, sin(a) * (1.2f + flash), 0.35f + 0.2f * flash, LOW, WHITE, 0.75f * (1 - flash), i, t); } }
        if (left < 1) chunks(m, 0, -0.2f, 0, 2.2f, 1 - left, 14, 9, -0.95f, 0.18f);
    }

    // ------------------------------------------------------------------ 5 Snow Drift: a curling wave of snow shoots along the path and leaves two banks behind
    private static void drift(MagicMesh m, float t, float dur, float len, float p) {
        float go = ease(t / 8), head = len * go, left = 1 - smooth((t - dur + 9) / 9), wave = 1 - smooth((t - 9) / 7);
        float end = Math.max(0.5f, Math.min(head, len - 1.3f));
        for (int k = -1; k <= 1; k += 2) {
            for (int i = 0, n = m.some(10, 7); i < n; i++) { float x = 1.4f + Math.max(0, end - 1.4f) * i / (n - 1f), g = ease((head - x) / 1.6f + 0.25f) * left, q = (0.52f + 0.4f * rnd(i, k + 3)) * p * g * (0.7f + 0.3f * smooth(i / 2f));
                heap(m, x, -1.0f + q * 0.15f, k * (1.15f + 0.16f * sin(x * 1.9f + k)) * p, q, 0.7f, LOW, WHITE, i * 2 + k);
                if (i % 3 == 0) heap(m, x + 0.55f, -0.98f, k * (1.65f + 0.25f * rnd(i, 5)) * p, q * 0.5f, 0.7f, SHADE, PALE, i * 5 + k);
                if (i % 4 == 2) stone(m, x + 0.4f, -1.0f + q, k * 1.1f * p, 0.16f * g, i + k, i * 2, SHADE, WHITE); }
        }
        for (int k = -1; k <= 1; k += 2) { for (int i = 0; i <= 10; i++) { float x = head * i / 10f; m.point(x, -0.96f, k * 0.3f * p, 0.09f, alpha(ICE, left * smooth(i / 3f))); } m.blade(SOFT, false, 0, 0.5f, 0, 0, 1); }
        if (wave > 0.03f) { for (int k = -1; k <= 1; k += 2) for (int i = 0, n = m.some(8, 5); i < n; i++) { float f = (i + 0.5f) / n, x = head - 3.8f * (1 - f), h = (0.25f + 1.35f * f * f) * p * wave, z = k * (0.75f + 0.75f * f + 0.25f * rnd(i, 8)) * p; if (x < 0.2f) continue;
                heap(m, x, -1.0f + h * 0.4f, z, (0.22f + 0.3f * f) * p * wave, 1, LOW, WHITE, i + k * 5); heap(m, x + 0.25f, -1.0f + h, z + k * 0.3f * p * f, (0.16f + 0.22f * f) * p * wave, 1, LOW, WHITE, i * 3 + k);
                if (i % 2 == 1) puff(m, x, -0.9f + h * 1.15f, z + k * 0.35f, (0.3f + 0.3f * f) * p, LOW, WHITE, 0.9f * wave, i + k, t);
                faceFlake(m, x - 0.3f, -0.7f + h + 0.6f * rnd(i, 9), z + k * (0.2f + 0.5f * rnd(i, 10)), 0.2f, t * 0.3f + i, wave, i % 3 != 0); }
            puff(m, head + 0.3f, -0.5f, 0, 0.7f * p, LOW, WHITE, 0.8f * wave, 3, t); }
        for (int i = 0, n = m.some(16, 8); i < n; i++) { float a = clamp((t - 8 * rnd(i, 1)) / 12), x = len * rnd(i, 1) * 0.92f, side = i % 2 == 0 ? 1 : -1; if (a > 0 && a < 1) { faceFlake(m, x + a, -0.3f + 1.7f * a - 1.3f * a * a, side * (1.1f + 1.0f * a) * p, 0.2f, t * 0.2f + i, 1 - a * a, i % 4 != 0); puff(m, x, -0.55f + 0.5f * a, side * (1.3f + 0.5f * a) * p, (0.3f + 0.4f * a) * p, LOW, WHITE, 0.7f * (1 - a), i, t); } }
        if (t > 6) ripple(m, len, -0.93f, 0, 0, 1, 0, 2.0f * p, (t - 6) / 10, WHITE);
    }

    // ------------------------------------------------------------------ 6 Frost Crystal: one huge ice-blue snow crystal grows over the ground and throws a six-cornered pulse each second
    private static void frostCrystal(MagicMesh m, float t, float dur, float r) {
        float grow = ease(t / 18), end = clamp((t - dur + 10) / 10), left = 1 - end; if (left < 0.02f) return;
        float beat = t >= 20 ? frac(t / 20f) : 1, hit = 1 - smooth(beat * 2.5f);
        for (int i = 0; i < 6; i++) { float a = i * TAU / 6, l = r * grow, lift = end * (0.6f + 0.8f * rnd(i, 1));
            petal(m, 0, 0.07f + lift, 0, a, l, 0.30f * (0.8f + 0.2f * hit), 0.24f, left);
            for (int k = 0; k < 2; k++) { float f = 0.36f + 0.28f * k, bl = r * (0.34f - 0.09f * k) * ease((t - 8 - 4 * k) / 10); for (int s = -1; s <= 1; s += 2) petal(m, cos(a) * r * f * grow, 0.06f + lift, sin(a) * r * f * grow, a + s * 0.95f, bl, 0.17f, 0.14f, left); }
            float tip = ease((t - 12 - i) / 7), h = (2.4f + 0.9f * hit) * tip * left;
            if (h > 0.03f) { float x = cos(a) * r * 0.96f, z = sin(a) * r * 0.96f; point3(m, x, 0, z, cos(a) * 0.28f * h, h * 1.1f, sin(a) * 0.28f * h, 0.55f * tip, 0.12f, 0.25f, 0.8f, 6, a, DEEP, WHITE, 1);
                for (int s = -1; s <= 1; s += 2) point3(m, x - sin(a) * s * 0.28f, 0, z + cos(a) * s * 0.28f, -sin(a) * s * 0.3f * h, h * 0.6f, cos(a) * s * 0.3f * h, 0.3f * tip, 0.12f, 0.25f, 0.8f, 4, a, ICE, PALE, 1); } }
        if (t >= 20 && beat < 0.8f) { float o = 0.8f + (r - 0.8f) * ease(beat * 1.4f), fade = (1 - smooth((beat - 0.35f) / 0.45f)) * left;
            for (int layer = 0; layer < 2; layer++) { for (int i = 0; i <= 6; i++) { float a = i * TAU / 6 + TAU / 12, q = o * (layer == 0 ? 1 : 0.86f);
                    m.node(cos(a) * q * 0.9f, 0.12f, sin(a) * q * 0.9f, 0.5f, 0.5f, alpha(ICE, 0)); m.node(cos(a) * q, 0.18f, sin(a) * q, 0.5f, 0.5f, alpha(layer == 0 ? WHITE : PALE, fade)); m.node(cos(a) * q, 1.25f - 0.5f * layer, sin(a) * q, 0.5f, 0.5f, alpha(DEEP, fade * 0.85f)); }
                m.net(SOFT, false, 3); }
            for (int i = 0; i < 6; i++) { float a = i * TAU / 6 + TAU / 12; faceFlake(m, cos(a) * o, 1.35f, sin(a) * o, 0.42f, t * 0.1f, fade, false); } }
        ripple(m, 0, 0.15f, 0, 0, 1, 0, r * 1.15f, t / 16, WHITE);
        for (int i = 0, n = m.some(18, 9); i < n; i++) { float f = frac(rnd(i, 2) + t * 0.012f), a = i * 2.39996f + t * 0.015f, q = r * (float) Math.sqrt(rnd(i, 3)); faceFlake(m, cos(a) * q, 0.2f + 2.6f * f, sin(a) * q, 0.14f + 0.08f * rnd(i, 4), t * 0.05f + i, sin(PI * f) * left * grow, i % 3 != 0); }
        float core = ease((t - 6) / 10) * left;
        if (core > 0.03f) { point3(m, 0, 0, 0, 0, 2.7f * core, 0, 0.55f * core, 0.3f, 0.45f, 0.8f, 6, t * 0.02f, DEEP, WHITE, 1); for (int i = 0; i < 4; i++) { float a = i * PI / 2 + 0.5f; point3(m, cos(a) * 0.3f, 0, sin(a) * 0.3f, cos(a) * 0.7f * core, 1.3f * core, sin(a) * 0.7f * core, 0.3f * core, 0.25f, 0.4f, 0.8f, 5, a, ICE, PALE, 1); } }
        faceFlake(m, 0, 3.5f + 0.15f * sin(t * 0.08f), 0, (1.6f + 0.4f * hit) * grow, t * 0.04f, left, false);
        if (end > 0) chunks(m, 0, 0.5f, 0, r, end, 24, 7, 0, 0.3f);
    }
    /** A flat tapered ray of ice lying on the ground with a raised spine. */
    private static void petal(MagicMesh m, float x, float y, float z, float a, float l, float half, float high, float left) {
        if (l < 0.08f) return; float c = cos(a), s = sin(a);
        for (int i = 0; i <= 3; i++) { float f = i == 0 ? 0 : i == 1 ? 0.12f : i == 2 ? 0.72f : 1, w = half * (i == 0 ? 0.6f : i == 1 ? 1 : i == 2 ? 0.75f : 0), px = x + c * l * f, pz = z + s * l * f;
            m.node(px + s * w, y, pz - c * w, 0.3f, 0.3f, alpha(DEEP, left)); m.node(px, y + high * (1 - 0.6f * f), pz, 0.5f, 0.5f, alpha(WHITE, left)); m.node(px - s * w, y, pz + c * w, 0.7f, 0.7f, alpha(ICE, left)); }
        m.net(MOON, false, 3);
    }

    // ------------------------------------------------------------------ 7 Whiteout: a solid wall of white bursts out from the caster and swallows the ground
    private static void whiteout(MagicMesh m, float t, float dur, float r) {
        float go = ease(t / 11), left = 1 - smooth((t / dur - 0.42f) / 0.55f), q = 0.8f + (r - 0.8f) * go;
        drifted(m, 0, 0.04f, 0, q * 0.3f, q, 36, PALE, WHITE, 0.9f * left, 5);
        for (int layer = 0; layer < 2; layer++) { float at = q * (layer == 0 ? 1 : 0.9f), high = (layer == 0 ? 1.1f : 1.4f) * smooth(t / 5) * (0.5f + 0.5f * left); int n = m.some(36, 18);
            for (int i = 0; i <= n; i++) { float a = i * TAU / n, c = cos(a), s = sin(a), wob = 1 + 0.18f * sin(a * 7 + t * 0.35f + layer * 2) + 0.14f * sin(a * 13 - t * 0.22f), h = high * wob;
                m.node(c * at, 0.02f, s * at, 0.5f, 0.5f, alpha(layer == 0 ? SHADE : PALE, 0.95f * left)); m.node(c * at * 1.04f, h * 0.45f, s * at * 1.04f, 0.5f, 0.5f, alpha(WHITE, 0.75f * left)); m.node(c * at * 0.98f, h * 0.78f, s * at * 0.98f, 0.5f, 0.5f, alpha(layer == 0 ? PALE : WHITE, 0.6f * left)); m.node(c * at * 0.92f, h, s * at * 0.92f, 0.5f, 0.5f, alpha(WHITE, 0)); }
            m.net(SOFT, false, 4); }
        for (int i = 0, n = m.some(26, 13); i < n; i++) { float a = i * TAU / n + t * 0.02f, h = 0.25f + 0.8f * rnd(i, 1); puff(m, cos(a) * q, h * smooth(t / 6), sin(a) * q, (0.45f + 0.4f * rnd(i, 2)) * (0.4f + 0.6f * go), LOW, WHITE, 0.85f * left, i, t); }
        for (int i = 0, n = m.some(34, 16); i < n; i++) { float a = i * 2.39996f + t * 0.07f, at = q * (0.55f + 0.55f * rnd(i, 3)), h = 0.2f + 2.4f * rnd(i, 4); faceFlake(m, cos(a) * at, h, sin(a) * at, 0.16f + 0.16f * rnd(i, 5), t * 0.2f + i, left, i % 4 != 0); }
        for (int i = 0, n = m.some(14, 8); i < n; i++) { float a = i * TAU / n + 0.1f, at = q * 1.02f, h = (0.55f + 0.5f * rnd(i, 6)) * left * smooth(t / 5); point3(m, cos(a) * at, 0, sin(a) * at, cos(a) * h * 0.75f, h, sin(a) * h * 0.75f, 0.34f * left, 0.1f, 0.3f, 0.7f, 5, a, LOW, WHITE, 1); }
        ripple(m, 0, 0.6f, 0, 0, 1, 0, r * 1.2f, t / 14, WHITE); ripple(m, 0, 1.2f, 0, 0, 1, 0, r, (t - 3) / 14, PALE);
    }

    // ------------------------------------------------------------------ 8 Miniature Garden of Illusory Snow: a toy winter village inside a snow globe
    private static void garden(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 10) / 10), in = ease(t / 12); if (left < 0.02f) return;
        drifted(m, 0, 0.03f, 0, 0, r * in, 34, WHITE, RIM, 0.95f * left, 2);
        for (int i = 0, n = 6; i < n; i++) { float a = i * TAU / n + 0.35f, q = r * (i % 2 == 0 ? 0.78f : 0.66f), g = ease((t - 3 - 1.6f * i) / 8), pop = g < 1 ? 1 + 0.25f * sin(PI * g) : 1, size = (0.040f + 0.016f * rnd(i, 1)) * r / 5 * g * pop * left;
            if (g > 0.02f && (m.detail() > 0.5f || i % 2 == 0)) PINE.draw(m, cos(a) * q, 0, sin(a) * q, size, a, 0, -99, 99, 0.1f, 0xFFFFFFFF); }
        float hg = ease((t - 6) / 10) * left; if (hg > 0.02f) HOUSE.draw(m, r * 0.30f, 0, -r * 0.36f, 0.060f * r / 5 * hg, -0.7f, 0, -99, 99, 0.1f, 0xFFFFFFFF);
        for (int i = 0; i < 3; i++) { float a = i * TAU / 3 + 1.4f + t * 0.012f, q = r * 0.50f, g = ease((t - 9 - 3 * i) / 8) * left; if (g < 0.02f) continue;
            PaintFigure.rest(); PaintFigure.bend(1, 0.18f * sin(t * 0.11f + i), 0.4f * sin(t * 0.07f + i * 2), 0.14f * sin(t * 0.09f + i)); PaintFigure.bend(2, 0, 0, 0.35f * sin(t * 0.3f + i)); PaintFigure.bend(3, 0, 0, -0.35f * sin(t * 0.3f + i * 1.7f));
            float hop = Math.abs(sin(t * 0.16f + i * 2)) * 0.22f; FRIEND.draw(m, cos(a) * q, hop, sin(a) * q, 0.040f * r / 5 * g, -a - PI / 2, 0, -99, 99, 0.1f, 0xFFFFFFFF); PaintFigure.rest(); }
        for (int i = 0, n = m.some(18, 9); i < n; i++) { float a = i * TAU / n, g = ease((t - 0.5f * i) / 7) * left; heap(m, cos(a) * r * 0.98f, 0, sin(a) * r * 0.98f, (0.24f + 0.16f * rnd(i, 2)) * g, 0.7f, LOW, WHITE, i); }
        for (int k = 0; k < 8; k++) { float a = k * TAU / 8 + t * 0.008f; for (int i = 0; i <= 8; i++) { float e = i / 8f * 1.5f, q = r * cos(e); m.point(cos(a) * q, r * 0.82f * sin(e) * in, sin(a) * q, 0.055f, alpha(blend(ICE, WHITE, i / 8f), 0.8f * left * in)); } m.ribbon(SOFT, false, 0, 0.5f); }
        hoop(m, 0, r * 0.82f * in, 0, 0, 1, 0, r * 0.09f, 0.07f, 0.07f, 0, 14, ICE, WHITE, left);
        faceFlake(m, 0, r * 0.82f * in + 0.5f, 0, 0.5f * in, t * 0.03f, left, false);
        for (int i = 0, n = m.some(44, 18); i < n; i++) { float f = frac(rnd(i, 3) + t * 0.008f * (0.6f + rnd(i, 4))), a = i * 2.39996f + 0.4f * sin(t * 0.04f + i), q = r * 0.92f * (float) Math.sqrt(rnd(i, 5)), h = (float) Math.sqrt(Math.max(0, r * r - q * q)) * 0.82f * (1 - f);
            if (i % 5 == 0) faceFlake(m, cos(a) * q, h, sin(a) * q, 0.17f, t * 0.04f + i, in * left * smooth(f * 6), true); else m.sprite(SOFT, false, cos(a) * q, h, sin(a) * q, 0.07f, 0, alpha(WHITE, in * left * smooth(f * 6))); }
        for (int k = 0; k < 3; k++) band(m, 0, 0.3f, 0, r * 0.55f, r * 0.2f, 2.8f, k * TAU / 3 - t * 0.05f, 2.6f, 0.2f, 0.38f * in * left, 0xFF9C9CE0);
    }

    // ------------------------------------------------------------------ 9 Snow Barrier: two courses of snow blocks rise like an igloo and bands of snow whirl over them into a dome
    private static void barrier(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 10) / 10); if (left < 0.02f) return;
        int n = m.some(26, 16); float wide = r * TAU / n * 0.86f;
        for (int row = 0; row < 1; row++) for (int i = 0; i < n; i++) { float a = (i + 0.5f * row) * TAU / n, g = ease((t - 0.3f * i - 3 * row) / 6) * left, y = wide * (0.22f + 0.18f * (i % 2)) - wide * 1.4f * (1 - g); if (g > 0.02f) block(m, cos(a) * r, y, sin(a) * r, wide * (i % 2 == 0 ? 0.85f : 0.72f), -a, 0); }
        for (int i = 0; i < n; i++) { float a = (i + 0.5f) * TAU / n, g = ease((t - 0.3f * i - 2) / 6) * left; heap(m, cos(a) * r * 1.02f, 0, sin(a) * r * 1.02f, 0.55f * g, 0.75f, LOW, WHITE, i); }
        float on = ease((t - 5) / 12) * left, top = r * 0.52f;
        for (int k = 0, b = m.some(5, 3); k < b; k++) { float a0 = k * TAU / b + t * 0.13f; for (int i = 0; i < 14; i++) { float f = i / 13f, e = f * 1.45f, a = a0 + f * 2.2f, q = r * cos(e); X[i] = cos(a) * q; Y[i] = 0.9f + (top - 0.3f) * sin(e) * smooth(on * 1.2f); Z[i] = sin(a) * q; W[i] = 0.3f * (1 - 0.6f * f); A[i] = sin(PI * (0.1f + 0.85f * f)); } tube(m, 14, LOW, WHITE, 0.7f * on); }
        for (int i = 0, c = m.some(40, 20); i < c; i++) { float f = rnd(i, 1), e = 0.08f + 1.35f * f, a = i * 2.39996f + t * (0.09f + 0.05f * rnd(i, 2)), q = r * cos(e) * 1.02f; faceFlake(m, cos(a) * q, 0.8f + top * sin(e), sin(a) * q, 0.18f + 0.18f * rnd(i, 3), t * 0.1f + i, on, i % 4 != 0); }
        for (int i = 0, c = m.some(14, 7); i < c; i++) { float a = i * TAU / c - t * 0.03f; puff(m, cos(a) * r * 0.96f, 1.0f + 0.25f * sin(i * 2.3f + t * 0.08f), sin(a) * r * 0.96f, 0.5f, LOW, WHITE, 0.5f * on, i, t); }
        flake(m, 0, 0.9f + top, 0, 0, 1, 0, 1.3f * on, t * 0.05f, 1, false);
        drifted(m, 0, 0.03f, 0, r * 0.75f, r * 1.25f * ease(t / 10), 34, PALE, SHADE, 0.85f * left, 7);
    }

    // ------------------------------------------------------------------ 10 Snow Binding: blocks of snow jump out of the drift and wall the held one in up to the neck
    private static void binding(MagicMesh m, float t, float dur, float r) {
        float end = clamp((t - dur + 9) / 9), left = 1 - end;
        drifted(m, 0, 0.03f, 0, 0.35f, 2.2f * r * ease(t / 8), 28, WHITE, RIM, 0.95f * left, 4);
        flake(m, 0, 0.09f, 0, 0, 1, 0, 1.8f * r * ease(t / 9), t * 0.02f, left, false);
        for (int i = 0, n = 10; i < n; i++) { float a = i * TAU / n, g = ease((t - 0.3f * i) / 7) * left; heap(m, cos(a) * 1.85f * r, 0, sin(a) * 1.85f * r, (0.42f + 0.24f * rnd(i, 1)) * g, 0.85f, LOW, WHITE, i); }
        for (int row = 0; row < 3; row++) for (int i = 0, n = row == 2 ? 5 : 6; i < n; i++) {
            float g = clamp((t - 2 - 2.4f * row - 0.45f * i) / 6), a = (i + 0.5f * row) * TAU / n + 0.3f, q = mix(1.7f * r, row == 2 ? 0.45f : 0.55f, ease(g)) + 2.0f * ease(end), y = 0.24f + 0.43f * row * ease(g) + sin(PI * g) * 0.6f + 0.9f * end - 2.2f * end * end;
            if (g > 0) block(m, cos(a) * q, Math.max(0.15f, y), sin(a) * q, (row == 0 ? 0.7f : row == 1 ? 0.6f : 0.5f) * (1 - 0.6f * end) * smooth(g * 3), -a + (1 - g) * 3 + end * 4, (1 - g) * 4 + end * 5); }
        for (int k = 0; k < 5; k++) { float a = k * TAU / 5 + 0.2f, ca = cos(a), sa = sin(a), grow = ease((t - 1 - 0.6f * k) / 9);
            if (grow > 0.02f && left > 0.04f) { for (int i = 0; i <= 10; i++) { float f = i / 10f * grow, q = mix(2.0f * r, 0.35f, f * f * f) + 0.45f * sin(PI * f) + 1.2f * ease(end) * f, y = 3.3f * f * (2 - f) * (1 - 0.35f * end), w = 0.34f * (1 - i / 10f) + 0.03f;
                    m.node(ca * q + sa * w, y, sa * q - ca * w, 0.4f, 0.4f, alpha(SHADE, left)); m.node(ca * (q + w * 0.8f), y + w * 0.3f, sa * (q + w * 0.8f), 0.5f, 0.5f, alpha(i % 3 == 0 ? PALE : WHITE, left)); m.node(ca * q - sa * w, y, sa * q + ca * w, 0.4f, 0.4f, alpha(RIM, left)); }
                m.net(MOON, false, 3); } }
        float hold = smooth((t - 12) / 5) * left;
        if (hold > 0.03f) { hoop(m, 0, 0.55f, 0, 0.12f, 1, 0, 0.86f, 0.07f, 0.06f, t * 0.05f, 20, DEEP, PALE, hold); hoop(m, 0, 1.02f, 0, -0.12f, 1, 0.08f, 0.76f, 0.065f, 0.055f, -t * 0.05f, 20, DEEP, PALE, hold);
            for (int i = 0; i < 6; i++) { float a = i * TAU / 6 + t * 0.03f; point3(m, cos(a) * 0.7f, 1.12f, sin(a) * 0.7f, cos(a) * 0.45f * hold, 0.45f * hold, sin(a) * 0.45f * hold, 0.11f, 0.2f, 0.35f, 0.6f, 4, a, ICE, WHITE, 1); } }
        for (int k = 0; k < 3; k++) band(m, 0, 3.4f, 0, 2.3f * r, 0.7f, 0.4f, k * TAU / 3 + t * 0.34f, 3.4f, 0.4f, span(t, 0, 3, 15, 25), LOW);
        for (int i = 0; i < 6; i++) { float a = i * TAU / 6 - t * 0.09f; faceFlake(m, cos(a) * 1.7f * r, 2.3f + 0.3f * sin(t * 0.1f + i), sin(a) * 1.7f * r, 0.36f, t * 0.1f + i, smooth(t / 5) * left, i % 2 == 0); }
        if (end > 0) { chunks(m, 0, 0.7f, 0, 2.2f, end, 16, 3, 0, 0.22f); ripple(m, 0, 0.4f, 0, 0, 1, 0, 2.6f * r, end, WHITE); }
    }

    // ------------------------------------------------------------------ 11 Powder Burst: a low fat ring of powder blows outward, spikes of snow at its front
    private static void powder(MagicMesh m, float t, float dur, float r) {
        float e = clamp(t / dur), go = ease(e * 1.7f), left = 1 - smooth((e - 0.55f) / 0.45f), q = 1.0f + (r - 1.0f) * go;
        drifted(m, 0, 0.04f, 0, q * 0.35f, q * 1.1f, 30, PALE, WHITE, 0.9f * left, 1);
        for (int i = 0, n = m.some(18, 10); i < n; i++) { float a = i * TAU / n + 0.15f * rnd(i, 1), s = (0.55f + 0.35f * rnd(i, 2)) * (0.45f + 0.75f * go), at = q * (0.93f + 0.12f * rnd(i, 3)); puff(m, cos(a) * at, s * 0.55f, sin(a) * at, s, LOW, WHITE, 0.95f * left, i, t); }
        for (int i = 0, n = m.some(12, 7); i < n; i++) { float a = i * TAU / n + 0.4f, at = q * 0.62f, s = 0.55f * (0.5f + 0.5f * go); puff(m, cos(a) * at, s * 0.4f, sin(a) * at, s, LOW, PALE, 0.7f * left, i + 30, t); }
        for (int i = 0, n = m.some(18, 10); i < n; i++) { float a = i * TAU / n + 0.2f, up = 0.25f + 0.65f * rnd(i, 4), l = (0.45f + 0.5f * rnd(i, 5)) * left, at = q * 1.02f; point3(m, cos(a) * at, 0.25f, sin(a) * at, cos(a) * l, up * l, sin(a) * l, 0.17f * left, 0.25f, 0.45f, 0.65f, 4, a, ICE, WHITE, 1); }
        for (int i = 0, n = m.some(16, 8); i < n; i++) { float a = i * 2.39996f, at = q * (0.6f + 0.5f * rnd(i, 6)), h = 0.3f + (2.2f + rnd(i, 7)) * e - 2.0f * e * e; faceFlake(m, cos(a) * at, Math.max(0.15f, h), sin(a) * at, 0.14f + 0.08f * rnd(i, 8), t * 0.25f + i, left, i % 3 != 0); }
        chunks(m, 0, 0.1f, 0, r * 0.75f, e, 16, 2, 0, 0.13f);
        ripple(m, 0, 0.5f, 0, 0, 1, 0, r * 1.25f, e * 1.5f, WHITE);
    }

    // ------------------------------------------------------------------ 12 Snowball Barrage: each shot is a tumbling clutch of voxel snowballs with dashed trails; each splats flat
    private static void barrage(MagicMesh m, float t, float dur, float len, float p) {
        float head = 1.7f + Math.max(0, len - 1.7f) * clamp(t / dur), left = 1 - smooth((t - dur + 3) / 3), far = clamp(head / Math.max(1, len)), d = 2.0f * p * (1 + 0.7f * far), speed = Math.max(0.5f, (len - 1.7f) / dur);
        BALL.draw(m, head, 0, 0, d / 16, PI / 2 + 0.3f, t * 0.9f, -99, 99, 0.1f, 0xFFFFFFFF);
        for (int k = 0; k < 4; k++) { float a = k * TAU / 4 + t * 0.35f + 0.4f, q = (0.9f + 1.5f * far) * smooth(t / 3), x = head - 0.5f - 0.45f * k, y = sin(a) * q * 0.75f, z = cos(a) * q; if (x < 2.0f) continue;
            BALL.draw(m, x, y, z, d * (0.72f - 0.05f * k) / 16 * left, a, t * 0.8f + k, -99, 99, 0.1f, 0xFFFFFFFF);
            for (int i = 0; i <= 5; i++) { float f = i / 5f; m.point(Math.max(1.6f, x - 0.4f - 2.6f * f), y, z, 0.26f * (1 - f), alpha(i < 2 ? WHITE : PALE, (1 - f) * left)); } m.ribbon(SOFT, false, 0, 0.5f); }
        for (int i = 1; i <= 4; i++) { float x = head - 0.8f * i - 0.2f; if (x > 1.5f) heap(m, x, 0.07f * sin(i * 2 + t), 0.07f * cos(i * 2 + t), d * (0.3f - 0.05f * i) * left, 1, LOW, WHITE, i); }
        for (int k = 0; k < 2; k++) { for (int i = 0; i <= 10; i++) { float f = i / 10f, x = head - 4.2f * f, a = k * PI + x * 1.5f; m.point(Math.max(1.4f, x), cos(a) * d * (0.55f + 0.55f * f), sin(a) * d * (0.55f + 0.55f * f), 0.3f * p * (1 - f), alpha(k == 0 ? WHITE : PALE, (1 - f) * left)); } m.ribbon(SOFT, false, 0, 0.5f); }
        for (int i = 0, n = m.some(6, 3); i < n; i++) { float f = (i + frac(t * 0.3f)) / n, x = head - 0.6f - 3.6f * f; if (x > 1.5f) puff(m, x, 0.3f * sin(i * 2.4f), 0.3f * cos(i * 2.4f), p * (0.75f - 0.3f * f), LOW, WHITE, 0.75f * (1 - f) * left, i, t); }
        for (int k = 0; k < 2; k++) { float x = 2.6f + 3.6f * k, age = (t - (x - 1.7f) / speed) / 7; if (x < len - 1 && age > 0 && age < 1) for (int i = 0; i < 6; i++) { float a = i * TAU / 6 + k, q = (0.45f + 0.8f * ease(age)); faceFlake(m, x, cos(a) * q, sin(a) * q, 0.2f * (1 - age * age), t * 0.2f, 1, true); } }
        wake(m, t, 2.4f, Math.min(head - 1.2f, len - 1.5f), speed, 1.15f * p, 0.65f * left + 0.35f);
        if (t < 6) { float e = t / 6; faceFlake(m, 2.0f, 0, 0, 0.5f + 0.7f * e, t * 0.2f, 1 - e * e, false); }
    }
    private static void splat(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), g = ease(e * 4), left = 1 - smooth((e - 0.55f) / 0.45f), sag = 0.4f * e * e; p *= 1.3f;
        float ex = m.eye(0), ey = m.eye(1), ez = m.eye(2), l = Math.max(0.1f, len(ex, ey, ez)); axes(ex / l, ey / l, ez / l); float nx = F[0], ny = F[1], nz = F[2], bx = F[3], by = F[4], bz = F[5], cx = F[6], cy = F[7], cz = F[8];
        for (int layer = 0; layer < 2; layer++) { float R = p * (layer == 0 ? 1.35f : 0.85f) * g, lift = 0.05f + 0.08f * layer;
            for (int i = 0; i <= 24; i++) { float a = i * TAU / 24, w = i % 3 == 0 ? 1.15f + 0.25f * rnd(i % 24, 2) : 0.55f + 0.12f * rnd(i % 24, 3), ux = bx * cos(a) + cx * sin(a), uy = by * cos(a) + cy * sin(a), uz = bz * cos(a) + cz * sin(a);
                m.node(nx * (lift + 0.12f), ny * (lift + 0.12f) - sag, nz * (lift + 0.12f), 0.5f, 0.5f, alpha(WHITE, left)); m.node(nx * lift + ux * R * w, ny * lift + uy * R * w - sag, nz * lift + uz * R * w, 0.5f, 0.5f, alpha(layer == 0 ? ICE : PALE, left)); }
            m.net(MOON, false, 2); }
        for (int i = 0, n = m.some(10, 5); i < n; i++) { float a = i * TAU / n + 0.3f, q = p * (0.8f + 1.2f * ease(e * 1.5f)), ux = bx * cos(a) + cx * sin(a), uy = by * cos(a) + cy * sin(a), uz = bz * cos(a) + cz * sin(a); heap(m, ux * q, uy * q - 1.2f * e * e, uz * q, 0.2f * p * left, 1, LOW, WHITE, i); }
        for (int i = 0; i < 5; i++) { float a = i * TAU / 5; puff(m, cos(a) * p * 0.8f * g, 0.4f * sin(a * 2), sin(a) * p * 0.8f * g, p * (0.45f + 0.3f * e), LOW, WHITE, 0.75f * (1 - e), i, t); }
        ripple(m, 0, 0, 0, nx, ny, nz, 1.8f * p, e * 1.6f, WHITE);
        chunks(m, 0, 0, 0, 1.8f * p, e, 10, 4, -1.3f, 0.2f * p);
    }

    // ------------------------------------------------------------------ 13 Frostbite Wind: a widening funnel of cutting wind, ice blades tumbling in it
    private static void wind(MagicMesh m, float t, float dur, float len, float p) {
        float front = 1.7f + (len - 1.7f) * ease(t / 9), left = 1 - smooth((t - dur + 8) / 8); if (left < 0.02f) return;
        for (int k = 0, n = m.some(9, 6); k < n; k++) { float a0 = k * TAU / n + t * 0.22f;
            for (int i = 0; i < 16; i++) { float f = i / 15f, x = 1.6f + (front - 1.6f) * f, a = a0 + x * 0.55f, q = 0.25f + (x - 1.6f) * 0.52f * (0.8f + 0.2f * (k % 3)); X[i] = x; Y[i] = cos(a) * q * 0.65f; Z[i] = sin(a) * q; }
            for (int i = 0; i < 16; i++) { float f = i / 15f; m.point(X[i], Y[i], Z[i], (0.1f + 0.4f * f) * sin(PI * (0.05f + 0.9f * f)), alpha(k % 3 == 0 ? ICE : k % 3 == 1 ? PALE : WHITE, 0.95f * left * smooth(f * 4))); }
            m.ribbon(SOFT, false, 0, 0.5f); }
        for (int i = 0, n = m.some(14, 8); i < n; i++) { float f = frac(rnd(i, 1) + t * 0.045f), x = 2.0f + (len - 2.0f) * f, a = i * 2.39996f + t * 0.12f, q = (x - 1.0f) * 0.42f * (0.4f + 0.6f * rnd(i, 2)), k = left * sin(PI * f) * smooth((front - x) + 1), s = 0.35f + 0.55f * f, spin = t * 0.7f + i;
            if (k > 0.03f) { float y = cos(a) * q * 0.65f, z = sin(a) * q, dy = cos(spin) * s * 1.4f, dz = sin(spin) * s * 1.4f;
                point3(m, x, y, z, 0.35f * s, dy, dz, 0.19f * k, 0.15f, 0.35f, 0.3f, 4, spin, DEEP, WHITE, 1); point3(m, x, y, z, 0.1f * s, -dy * 0.8f, -dz * 0.8f, 0.11f * k, 0.15f, 0.35f, 0.3f, 4, spin, ICE, PALE, 1); } }
        for (int i = 0, n = m.some(36, 16); i < n; i++) { float f = frac(rnd(i, 3) + t * (0.04f + 0.02f * rnd(i, 4))), x = 1.8f + (len - 1.4f) * f, a = i * 2.39996f + x * 0.4f, q = (x - 1.0f) * 0.5f * (0.25f + 0.8f * rnd(i, 5)), k = left * sin(PI * f) * smooth((front - x) + 1.5f);
            float y = cos(a) * q * 0.65f, z = sin(a) * q; if (i % 3 == 0) faceFlake(m, x, y, z, 0.13f + 0.18f * f, t * 0.2f + i, k, i % 2 == 0); else m.streak(SOFT, false, x, y, z, 0.8f, y * 0.12f, z * 0.12f, 0.06f, alpha(PALE, 0.1f * k), alpha(WHITE, k)); }
        for (int i = 0, n = m.some(14, 7); i < n; i++) { float f = (i + 0.5f) / n, x = 2.4f + (len - 2.4f) * f, a = i * 2.39996f - t * 0.1f, q = (x - 1.0f) * 0.42f; if (x < front) puff(m, x, cos(a) * q * 0.6f, sin(a) * q, 0.35f + 0.75f * f, LOW, WHITE, 0.6f * left, i, t); }
        for (int i = 0, n = m.some(12, 6); i < n; i++) { float f = frac(rnd(i, 8) + t * 0.05f), x = 2.2f + (len - 2.2f) * f, a = i * TAU / n + x * 0.5f + t * 0.2f, q = (x - 1.0f) * 0.55f; if (x < front) faceFlake(m, x, cos(a) * q * 0.65f, sin(a) * q, 0.25f + 0.3f * f, t * 0.3f + i, left * sin(PI * f), i % 2 == 0); }
        for (int k = 0; k < 3; k++) { float e = (t - 2 - 3 * k) / 11; if (e > 0 && e < 1) { float x = 2.4f + 2.4f * k + 1.5f * e; ripple(m, x, 0, 0, 1, 0, 0, (x - 1.0f) * 0.55f, 0.25f + 0.75f * e, WHITE); } }
    }

    // ------------------------------------------------------------------ 14 Snow Avalanche: a mountain of blocks drops out of the sky and rolls on as a great breaking front
    private static void avalanche(MagicMesh m, float t, float dur, float r) {
        float land = clamp(t / 5), left = 1 - smooth((t / dur - 0.68f) / 0.32f), roll = clamp((t - 4) / 16), x = -0.55f * r + 1.35f * r * ease(roll);
        float pour = span(t, 0, 2, 9, 17);
        if (pour > 0.03f) for (int layer = 0; layer < 2; layer++) { for (int i = 0; i <= 10; i++) { float f = i / 10f * 2 - 1, z = f * r * 0.6f, bx = -0.55f * r - 0.9f * layer - 0.8f * f * f, top = 9.0f - 1.2f * f * f + 0.6f * sin(f * 9 + layer * 2), jag = 0.25f * sin(f * 15 + t * 0.9f);
                m.node(bx - 2.2f, top, z, 0.5f, 0.5f, alpha(WHITE, 0)); m.node(bx - 1.0f + jag, top * 0.66f, z, 0.5f, 0.5f, alpha(layer == 0 ? PALE : SHADE, 0.85f * pour)); m.node(bx + jag, top * 0.3f, z, 0.5f, 0.5f, alpha(WHITE, pour)); m.node(bx + 0.6f, 0.1f, z, 0.5f, 0.5f, alpha(PALE, pour)); }
            m.net(SOFT, false, 4); }
        if (pour > 0.03f) for (int i = 0, n = m.some(16, 8); i < n; i++) { float f = rnd(i, 12) * 2 - 1, h = 9 * (1 - frac(rnd(i, 13) + t * 0.09f)); m.streak(SOFT, false, -0.55f * r - 0.1f * h, h + 1.6f, f * r * 0.6f, 0.2f, -1.6f, 0, 0.2f, alpha(ICE, 0.1f * pour), alpha(WHITE, pour)); }
        if (t < 7) { float h = 8.0f * (1 - land * land), bx = -0.55f * r * (1 - 0.3f * land) - 1.5f * (1 - land);
            for (int i = 0, n = m.some(16, 9); i < n; i++) { float ox = way(i, n, 0) * 1.6f, oy = way(i, n, 1) * 1.3f, oz = way(i, n, 2) * 2.8f; block(m, bx + ox, Math.max(0.4f, h + 1.0f + oy), oz, 0.8f + 0.7f * rnd(i, 1), t * 0.2f + i, t * 0.15f + i * 2); }
            for (int i = 0; i < 10; i++) puff(m, bx - 0.8f + way(i, 10, 0), h + 2.0f + rnd(i, 2) + 1.2f * land, way(i, 10, 2) * 3, 1.3f, LOW, WHITE, 0.85f * (1 - 0.3f * land), i, t); }
        if (t >= 4) {
            float wide = r * (0.55f + 0.4f * ease(roll)), high = (4.6f - 2.0f * roll) * ease((t - 4) / 4) * left;
            for (int i = 0; i <= 16; i++) { float f = i / 16f * 2 - 1, z = f * wide, bend = -1.6f * f * f, lump = 1 + 0.22f * sin(f * 11 + t * 0.4f) + 0.14f * sin(f * 23 - t * 0.3f), h = high * lump * (1 - 0.55f * f * f * f * f), fx = x + bend;
                int fold = i % 2 == 0 ? RIM : WHITE; m.node(fx + 1.0f, 0.02f, z, 0.3f, 0.3f, alpha(LOW, left)); m.node(fx + 1.25f + (i % 2) * 0.35f, h * 0.45f, z, 0.4f, 0.4f, alpha(blend(fold, SHADE, 0.35f), left)); m.node(fx + 0.7f, h, z, 0.5f, 0.5f, alpha(WHITE, left)); m.node(fx - 0.5f, h * 0.9f, z, 0.4f, 0.4f, alpha(fold, left)); m.node(fx - 2.2f, 0.02f, z, 0.3f, 0.3f, alpha(LOW, left)); }
            m.net(MOON, false, 5);
            for (int i = 0, n = m.some(14, 8); i < n; i++) { float f = (i + 0.5f) / n * 2 - 1, z = f * wide, up = i % 3 * 0.3f; heap(m, x - 1.6f * f * f + 1.3f - up * 0.6f, high * (0.12f + up) * (1 - f * f * 0.5f), z, (0.4f + 0.35f * rnd(i, 9)) * left * smooth((t - 4) / 4), 1, LOW, WHITE, i); }
            for (int i = 0, n = m.some(14, 7); i < n; i++) { float f = (i + 0.5f) / n * 2 - 1, z = f * wide, a = t * 0.45f + i * 1.7f, k = left; block(m, x - 1.6f * f * f + 0.4f + 1.1f * cos(a), Math.max(0.3f, high * 0.6f + high * 0.55f * sin(a)), z + 0.4f * sin(i * 3f), (0.6f + 0.55f * rnd(i, 3)) * k, a, a * 1.3f); }
            for (int i = 0, n = m.some(14, 7); i < n; i++) { float f = (i + 0.5f) / n * 2 - 1, z = f * wide; puff(m, x - 1.6f * f * f + 0.3f - 0.8f * rnd(i, 4), high * (0.95f + 0.4f * rnd(i, 5)), z, 0.6f + 0.55f * rnd(i, 6), LOW, WHITE, 0.85f * left, i, t); faceFlake(m, x - 1.6f * f * f + 1.0f * rnd(i, 7), high * 1.3f + rnd(i, 8), z, 0.28f, t * 0.2f + i, left, true); }
            drifted(m, 0, 0.04f, 0, 0, r * ease((t - 4) / 7), 34, WHITE, SHADE, 0.92f * left, 6);
            for (int i = 0, n = m.some(18, 10); i < n; i++) { float a = i * 2.39996f, q = r * (float) Math.sqrt((i + 0.5f) / n) * 0.95f, px = cos(a) * q, g = ease((x - px) / 1.5f) * left; if (g < 0.03f) continue; if (i % 2 == 0) heap(m, px, 0, sin(a) * q, (0.55f + 0.45f * rnd(i, 7)) * g, 0.65f, LOW, WHITE, i); else block(m, px, 0.25f * g, sin(a) * q, (0.55f + 0.4f * rnd(i, 8)) * g, a, 0.3f * sin(i * 2f)); }
            ripple(m, 0, 0.5f, 0, 0, 1, 0, r * 1.15f, (t - 4) / 14, WHITE);
            chunks(m, -0.4f * r, 0.8f, 0, r * 1.1f, clamp((t - 4) / 20), 12, 11, 0, 0.35f);
        }
    }
}
