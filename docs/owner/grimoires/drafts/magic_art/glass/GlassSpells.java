package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;

/** Glass Magic, one drawing for every spell: tinted panes with dark leading and bright cut edges, windows, and everything ending in shards. */
final class GlassSpells extends MagicArt {
    private static final String[] PAGES = {"glass_strike", "shard_volley", "glass_lance", "verre_epee", "pane_step", "verre_detection", "prism_barrier", "glass_shatter",
            "shard_rain", "verre_fleur", "le_chateau_de_verre", "crystal_carapace", "lens_flare", "glass_wall", "stained_glass_field"};
    private static final int DEEP = 0xFF1F6E73, PALE = 0xFFC9FBF0, CUT = 0xFF8CF5D8, LEAD = 0xFF0C2229, WHITE = 0xFFFFFFFF, SUN = 0xFFFFF2B8,
            RUBY = 0xFFD0263C, COBALT = 0xFF2350D8, AMBER = 0xFFF2A516, EMERALD = 0xFF18A25A, VIOLET = 0xFF8A34C8, AQUA = 0xFF2FC4C9;
    private static final int[] STAINED = {RUBY, COBALT, AMBER, EMERALD, VIOLET, AQUA};
    private static final float PI = (float) Math.PI, TAU = PI * 2;

    @Override String[] pages() { return PAGES; }

    // ------------------------------------------------------------------ faces
    private static final float[] Q = new float[20], X = new float[8], Y = new float[8], Z = new float[8];
    private static final int[] C = new int[4];

    private static void corner(int k, float x, float y, float z, int c) { Q[k * 5] = x; Q[k * 5 + 1] = y; Q[k * 5 + 2] = z; Q[k * 5 + 3] = 0.5f; Q[k * 5 + 4] = 0.5f; C[k] = c; }
    private static float len(float x, float y, float z) { return (float) Math.sqrt(x * x + y * y + z * z); }

    /** A straight strip between two places, turned to the eye: leading, a bright cut edge, a crack. 1 face. */
    private static void bar(MagicMesh m, float ax, float ay, float az, float bx, float by, float bz, float wa, float wb, int c) {
        if (c >>> 24 < 4) return;
        float dx = bx - ax, dy = by - ay, dz = bz - az, vx = m.eye(0) - ax, vy = m.eye(1) - ay, vz = m.eye(2) - az;
        float x = dy * vz - dz * vy, y = dz * vx - dx * vz, z = dx * vy - dy * vx, l = len(x, y, z); if (l < 1e-6f) return; x /= l; y /= l; z /= l;
        corner(0, ax - x * wa, ay - y * wa, az - z * wa, c); corner(1, ax + x * wa, ay + y * wa, az + z * wa, c); corner(2, bx + x * wb, by + y * wb, bz + z * wb, c); corner(3, bx - x * wb, by - y * wb, bz - z * wb, c);
        m.face(SOFT, false, Q, C);
    }
    /** Light: the same strip, added to what is behind it. */
    private static void ray(MagicMesh m, float ax, float ay, float az, float bx, float by, float bz, float wa, float wb, int ca, int cb) {
        float dx = bx - ax, dy = by - ay, dz = bz - az, vx = m.eye(0) - ax, vy = m.eye(1) - ay, vz = m.eye(2) - az;
        float x = dy * vz - dz * vy, y = dz * vx - dx * vz, z = dx * vy - dy * vx, l = len(x, y, z); if (l < 1e-6f) return; x /= l; y /= l; z /= l;
        corner(0, ax - x * wa, ay - y * wa, az - z * wa, ca); corner(1, ax + x * wa, ay + y * wa, az + z * wa, ca); corner(2, bx + x * wb, by + y * wb, bz + z * wb, cb); corner(3, bx - x * wb, by - y * wb, bz - z * wb, cb);
        m.face(SOFT, false, Q, C);
    }

    /** The tint of a pane at a corner: darker low, lighter high, lit by the way it looks. */
    private static int shade(int tint, float lit, float a) { int c = lit < 0.5f ? blend(0xFF06181C, tint, 0.45f + lit * 1.1f) : blend(tint, WHITE, (lit - 0.5f) * 1.3f); return (Math.min(255, (int) (255 * clamp(a))) << 24) | c & 0xFFFFFF; }

    /** A pane through the corners X, Y, Z (3 to 6 of them), tinted and lit, a band of light over it. 1 or 2 faces. */
    private static void pane(MagicMesh m, int n, int tint, float a, float gleam) {
        float ux = X[1] - X[0], uy = Y[1] - Y[0], uz = Z[1] - Z[0], vx = X[2] - X[0], vy = Y[2] - Y[0], vz = Z[2] - Z[0];
        float nx = uy * vz - uz * vy, ny = uz * vx - ux * vz, nz = ux * vy - uy * vx, l = Math.max(1e-6f, len(nx, ny, nz));
        float lit = 0.22f + 0.46f * Math.abs(nx * 0.45f + ny * 0.70f + nz * 0.55f) / l;
        for (int q = 1; q + 1 < n; q += 2) {
            for (int k = 0; k < 4; k++) {
                int i = k == 0 ? 0 : k == 1 ? q : k == 2 ? q + 1 : Math.min(n - 1, q + 2);
                float g = lit + (k == 1 ? -0.12f : k == 3 ? 0.14f : k == 2 ? 0.05f : 0) + 0.5f * clamp(1 - 3 * Math.abs(frac(gleam + 0.23f * k) - 0.5f));
                corner(k, X[i], Y[i], Z[i], shade(tint, g, a));
            }
            m.face(SOFT, false, Q, C);
        }
    }
    /** The leading round the corners just drawn. */
    private static void rim(MagicMesh m, int n, float half, int c) { for (int i = 0; i < n; i++) { int j = (i + 1) % n; bar(m, X[i], Y[i], Z[i], X[j], Y[j], Z[j], half, half, c); } }

    private static void at(int i, float x, float y, float z) { X[i] = x; Y[i] = y; Z[i] = z; }

    /** A thick three-cornered splinter: back, bright cut sides, tinted front, dark outline. 8 faces. */
    private static void shard(MagicMesh m, float ax, float ay, float az, float bx, float by, float bz, float cx, float cy, float cz, float thick, float left, float gleam) {
        if (left < 0.05f) return;
        float ux = bx - ax, uy = by - ay, uz = bz - az, vx = cx - ax, vy = cy - ay, vz = cz - az, nx = uy * vz - uz * vy, ny = uz * vx - ux * vz, nz = ux * vy - uy * vx, l = len(nx, ny, nz); if (l < 1e-6f) return;
        float k = thick / l; if (nx * (m.eye(0) - ax) + ny * (m.eye(1) - ay) + nz * (m.eye(2) - az) < 0) k = -k; nx *= k; ny *= k; nz *= k;      // toward the eye
        at(0, ax - nx, ay - ny, az - nz); at(1, bx - nx, by - ny, bz - nz); at(2, cx - nx, cy - ny, cz - nz); pane(m, 3, DEEP, 0.75f * left, gleam + 0.4f);
        for (int s = 0; s < 3; s++) {
            float px = s == 0 ? ax : s == 1 ? bx : cx, py = s == 0 ? ay : s == 1 ? by : cy, pz = s == 0 ? az : s == 1 ? bz : cz, qx = s == 0 ? bx : s == 1 ? cx : ax, qy = s == 0 ? by : s == 1 ? cy : ay, qz = s == 0 ? bz : s == 1 ? cz : az;
            corner(0, px - nx, py - ny, pz - nz, alpha(CUT, 0.9f * left)); corner(1, qx - nx, qy - ny, qz - nz, alpha(CUT, 0.9f * left)); corner(2, qx + nx, qy + ny, qz + nz, alpha(WHITE, 0.95f * left)); corner(3, px + nx, py + ny, pz + nz, alpha(WHITE, 0.95f * left)); m.face(SOFT, false, Q, C);
        }
        at(0, ax + nx, ay + ny, az + nz); at(1, bx + nx, by + ny, bz + nz); at(2, cx + nx, cy + ny, cz + nz); pane(m, 3, AQUA, 0.80f * left, gleam);
        rim(m, 3, 0.018f + thick * 0.35f, alpha(LEAD, 0.9f * left));
    }
    /** A splinter from its foot along d, wide along s. */
    private static void blade(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float sx, float sy, float sz, float left, float gleam) {
        float w = len(sx, sy, sz); shard(m, x - sx, y - sy, z - sz, x + dx, y + dy, z + dz, x + sx, y + sy, z + sz, 0.10f * w + 0.008f, left, gleam);
    }
    /** A small chip that only has a face and one bright edge. 2 faces. */
    private static void chip(MagicMesh m, float x, float y, float z, float s, float turn, float flip, float left, int tint) {
        float c = cos(turn), d = sin(turn), f = cos(flip), g = sin(flip);
        at(0, x + c * s, y + d * s * f, z + d * s * g); at(1, x - 0.55f * c * s - 0.6f * d * s, y + (-0.55f * d + 0.6f * c) * s * f, z + (-0.55f * d + 0.6f * c) * s * g); at(2, x - 0.4f * c * s + 0.5f * d * s, y + (-0.4f * d - 0.5f * c) * s * f, z + (-0.4f * d - 0.5f * c) * s * g);
        pane(m, 3, tint, 0.85f * left, flip * 0.2f);
        bar(m, X[0], Y[0], Z[0], X[1], Y[1], Z[1], 0.09f * s, 0.05f * s, alpha(frac(flip * 0.3f) < 0.5f ? WHITE : LEAD, left));
    }
    /** Chips that fly from a place, turn and fall; {@code e} 0..1. */
    private static void chips(MagicMesh m, float x, float y, float z, float reach, float size, float e, int many, int salt, float ground) {
        if (e <= 0 || e >= 1) return;
        for (int i = 0, n = m.some(many, many / 3); i < n; i++) {
            float u = 1 - 2 * (i + 0.5f) / n, a = i * 2.39996f + salt, s = (float) Math.sqrt(1 - u * u), d = reach * (0.35f + 0.75f * rnd(i, salt)) * ease(e * 1.2f);
            float py = Math.max(ground + 0.04f, y + u * d * 0.8f + 0.5f * reach * e - 1.7f * reach * e * e);
            chip(m, x + cos(a) * s * d, py, z + sin(a) * s * d, size * (0.6f + 0.8f * rnd(i, salt + 1)) * (1 - smooth((e - 0.7f) / 0.3f)), i + e * 7, i * 1.7f + e * 11, 1, i % 4 == 0 ? PALE : AQUA);
        }
    }
    /** A hard glint: four long points, one short cross. 4 faces. */
    private static void glint(MagicMesh m, float x, float y, float z, float r, float turn, float left) {
        if (r < 0.03f || left < 0.05f) return;
        for (int i = 0; i < 4; i++) { float a = turn + i * PI / 2, l = r * (i % 2 == 0 ? 1 : 0.62f);
            float vx = m.eye(0) - x, vz = m.eye(2) - z, k = Math.max(1e-4f, len(vx, vz, 0)), rx = vz / k, rz = -vx / k, c = cos(a) * l, s = sin(a) * l;
            ray(m, x, y, z, x + rx * c, y + s, z + rz * c, 0.09f * r, 0.002f, alpha(WHITE, left), alpha(CUT, 0.5f * left)); }
    }
    /** Cracks in a plane (u, v from a middle): jagged arms and two webs between them; dark with a white twin. */
    private static void web(MagicMesh m, float x, float y, float z, float ux, float uy, float uz, float vx, float vy, float vz, float r, float open, int arms, int salt, float wide, float left) {
        if (open <= 0 || left < 0.04f) return;
        for (int i = 0; i < arms; i++) {
            float px = x, py = y, pz = z, a0 = i * TAU / arms + 0.5f * rnd(i, salt), l = r * (0.7f + 0.3f * rnd(i, salt + 1));
            for (int k = 1; k <= 3; k++) {
                float f = Math.min(k / 3f, open), a = a0 + (rnd(i * 5 + k, salt + 2) - 0.5f) * 0.45f, c = cos(a) * l * f, s = sin(a) * l * f, qx = x + ux * c + vx * s, qy = y + uy * c + vy * s, qz = z + uz * c + vz * s;
                bar(m, px, py, pz, qx, qy, qz, wide * (1.3f - 0.33f * k), wide * (1.0f - 0.3f * k), alpha(LEAD, left));
                bar(m, px, py + wide * 0.7f, pz, qx, qy + wide * 0.7f, qz, wide * 0.45f, wide * 0.3f, alpha(WHITE, left));
                px = qx; py = qy; pz = qz;
                if (f < k / 3f) break;
            }
        }
        for (int w = 1; w <= 2; w++) for (int i = 0; i < arms; i++) {
            float f = w * 0.3f + 0.06f * rnd(i, salt + 3); if (f > open) continue;
            float a = i * TAU / arms + 0.5f * rnd(i, salt), b = (i + 1) * TAU / arms + 0.5f * rnd((i + 1) % arms, salt), c = cos(a) * r * f, s = sin(a) * r * f, d = cos(b) * r * f, e = sin(b) * r * f;
            bar(m, x + ux * c + vx * s, y + uy * c + vy * s, z + uz * c + vz * s, x + ux * d + vx * e, y + uy * d + vy * e, z + uz * d + vz * e, wide * 0.4f, wide * 0.4f, alpha(w == 1 ? WHITE : PALE, left));
        }
    }
    private static final float[] SEE = new float[10];
    /** A ring lying flat: a dark line with a bright one inside it. */
    private static void ring(MagicMesh m, float y, float r, float wide, int bright, float left) {
        if (left < 0.04f || r < 0.05f) return;
        int n = Math.max(10, m.some(32, 10));
        for (int i = 0; i < n; i++) {
            float a = i * TAU / n, b = (i + 1) * TAU / n, q = r - wide * 1.4f;
            bar(m, cos(a) * r, y, sin(a) * r, cos(b) * r, y, sin(b) * r, wide, wide, alpha(LEAD, left));
            bar(m, cos(a) * q, y + 0.01f, sin(a) * q, cos(b) * q, y + 0.01f, sin(b) * q, wide * 0.7f, wide * 0.7f, alpha(bright, left));
        }
    }
    /** The mark a glass cut leaves: thin bright slashes through the body, each spell its own stroke. */
    private static void cutMark(MagicMesh m, float t, float dur, int kind, float reach) {
        float e = clamp(t / dur), left = 1 - smooth((e - 0.45f) / 0.55f); m.facing(0, 0, 0, SEE);
        int n = kind == 2 ? 1 : kind == 3 ? 3 : 2;
        for (int i = 0; i < n; i++) {
            float a = kind == 0 ? (i == 0 ? 0.7f : -0.7f) : kind == 1 ? PI / 2 + (i - 0.5f) * 0.25f : kind == 2 ? 0.06f : 1.1f, off = kind == 3 ? (i - 1) * 0.45f : kind == 1 ? (i - 0.5f) * 0.6f : 0;
            float cx = cos(a), sy = sin(a), R = reach * 1.6f, l = R * ease(e * 3.5f), ox = -sy * off, oy = cx * off;
            float x0 = SEE[3] * (ox - cx * R), y0 = oy - sy * R, z0 = SEE[5] * (ox - cx * R), x1 = x0 + SEE[3] * cx * 2 * l, y1 = y0 + sy * 2 * l, z1 = z0 + SEE[5] * cx * 2 * l, mx = (x0 + x1) / 2, my = (y0 + y1) / 2, mz = (z0 + z1) / 2;
            bar(m, x0, y0, z0, mx, my, mz, 0.01f, 0.56f * left, alpha(LEAD, left)); bar(m, mx, my, mz, x1, y1, z1, 0.56f * left, 0.01f, alpha(LEAD, left));
            bar(m, x0, y0, z0, mx, my, mz, 0.005f, 0.32f * left, alpha(WHITE, left)); bar(m, mx, my, mz, x1, y1, z1, 0.32f * left, 0.005f, alpha(WHITE, left));
        }
        chips(m, 0, 0, 0, reach * 1.2f, 0.34f, e, 9, 3 + kind, -0.95f);
        for (int i = 0; i < 5; i++) { float a = i * TAU / 5 + kind * 0.7f + 0.3f, c = cos(a), d = sin(a), q = 0.5f + 1.2f * ease(e * 2), h = 1.4f * (1 - e); blade(m, SEE[3] * c * q, d * q, SEE[5] * c * q, SEE[3] * c * h, d * h, SEE[5] * c * h, -SEE[3] * d * 0.42f, c * 0.42f, -SEE[5] * d * 0.42f, left, e * 2 + i * 0.2f); }
        for (int i = -1; i <= 1; i++) { float o = i * 0.75f, h = (i == 0 ? 3.0f : 2.0f) * ease(e * 3); blade(m, SEE[3] * o, -0.95f, SEE[5] * o, SEE[3] * o * 0.7f, h, SEE[5] * o * 0.7f, SEE[3] * 0.34f, 0, SEE[5] * 0.34f, left, e + i * 0.3f); }
    }

    // ------------------------------------------------------------------ cast
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float L, float p) {
        float out = 1 - smooth((t - dur + 3) / 3);
        switch (spell) {
            case 0 -> strike(m, t, dur, L, out);
            case 1 -> volley(m, t, dur, L, out);
            case 2 -> lance(m, t, dur, L, out);
            case 4 -> step(m, t, dur, L, out);
            case 5 -> search(m, t, dur, L, out);
            case 8 -> fall(m, t, dur, L);
            case 13 -> wall(m, t, dur, L);
            default -> { return false; }
        }
        return true;
    }
    /** The wake of a thing that flew: splinters and bright dashes left along the path that drift out wide, so it shows round the caster. */
    private void wake(MagicMesh m, float t, float L, float tip, float speed, float wide, float gap, int many, float size, int salt, float out) {
        for (int k = 0; k < 7; k++) {
            float x = 2.6f + gap * k; if (x > Math.min(tip, L) - 0.5f) break;
            float age = t - (x - 2.6f) / speed, o = ease(age / 6), left = out * (1 - smooth((age - 6) / 6)); if (age <= 0 || left < 0.05f) continue;
            for (int i = 0; i < many; i++) {
                float a = i * TAU / many + k * 0.8f + salt, r = 0.3f + wide * o * (0.75f + 0.25f * rnd(i + k, salt)), c = cos(a), s = sin(a), q = size * (1 - 0.4f * o), spin = a + age * 0.25f;
                float cs = cos(spin), sn = sin(spin);
                shard(m, x + q * 0.6f, c * r + cs * q * 1.4f, s * r + sn * q * 1.4f, x, c * r - sn * q * 0.6f, s * r + cs * q * 0.6f, x - q * 0.5f, c * r + sn * q * 0.6f, s * r - cs * q * 0.6f, 0.015f, left, age * 0.1f + i * 0.2f);
                bar(m, x, c * r * 0.55f, s * r * 0.55f, x, c * r * 0.93f, s * r * 0.93f, 0.01f, 0.055f, alpha(WHITE, left * (1 - o * 0.6f)));
            }
        }
    }
    /** A solid cut crystal lying along x: eight tinted faces and their leading, so a shot seen from straight behind is a filled diamond, not a line. 20 faces. */
    private static void crystal(MagicMesh m, float back, float tip, float y, float z, float r, float turn, float left, float gleam) {
        if (left < 0.05f || r < 0.03f) return;
        float mid = back + (tip - back) * 0.3f;
        for (int k = 0; k < 4; k++) {
            float a = turn + k * PI / 2, c = cos(a) * r, d = sin(a) * r, e = -sin(a) * r, f = cos(a) * r;
            at(0, back, y, z); at(1, mid, y + c, z + d); at(2, mid, y + e, z + f); pane(m, 3, k % 2 == 0 ? AQUA : DEEP, 0.85f * left, gleam + k * 0.19f);
            bar(m, back, y, z, mid, y + c, z + d, 0.045f, 0.045f, alpha(k % 2 == 0 ? WHITE : LEAD, left));
            bar(m, mid, y + c, z + d, mid, y + e, z + f, 0.06f, 0.06f, alpha(LEAD, left));
            at(0, tip, y, z); at(1, mid, y + c, z + d); at(2, mid, y + e, z + f); pane(m, 3, k % 2 == 0 ? PALE : AQUA, 0.8f * left, gleam + k * 0.27f);
            bar(m, mid, y + c, z + d, tip, y, z, 0.045f, 0.01f, alpha(WHITE, left));
        }
    }
    /** Glass Strike: splinters snap together into one heavy spearhead of three fins that spins and flies, throwing slivers off to every side. */
    private void strike(MagicMesh m, float t, float dur, float L, float out) {
        float tip = Math.min(L, 2.6f + 1.6f * t), grow = ease((t + 1) / 3), l = 3.2f * grow, x = tip - l, turn = t * 0.45f + 0.4f;
        for (int k = 0; k < 3; k++) {
            float a = turn + k * TAU / 3, c = cos(a) * 0.82f * grow, s = sin(a) * 0.82f * grow, mid = x + l * 0.34f;
            shard(m, tip, 0, 0, mid - 0.5f, c, s, mid + 0.25f, c * 0.14f, s * 0.14f, 0.035f, out, t * 0.11f + 0.33f * k);
            shard(m, tip, 0, 0, mid + 0.25f, c * 0.14f, s * 0.14f, x, 0, 0, 0.035f, out, t * 0.11f);
        }
        crystal(m, x + 0.2f, tip, 0, 0, 0.55f * grow, turn, out, t * 0.11f);
        glint(m, tip, 0, 0, 0.95f, turn, out);
        wake(m, t, L, x, 1.6f, 2.3f, 3.0f, 4, 0.62f, 1, out);
        float born = clamp(t / 11);                                                                                          // the throw: splinters burst out round the hand
        if (born < 1) for (int i = 0, n = m.some(14, 7); i < n; i++) { float a = i * TAU / n + 0.3f, r = 0.5f + 2.1f * ease(born) * (0.7f + 0.3f * rnd(i, 1)), bx = 2.4f + 1.3f * born, c = cos(a), s = sin(a), w = 0.34f * (1 - 0.6f * born);
            shard(m, bx, c * r * 1.15f, s * r * 1.15f, bx - 0.4f, c * r * 0.55f - s * w, s * r * 0.55f + c * w, bx - 0.4f, c * r * 0.55f + s * w, s * r * 0.55f - c * w, 0.015f, 1 - born * born, born + i * 0.1f); }
        for (int i = 0, n = m.some(18, 8); i < n; i++) { float f = frac(t * 0.11f + rnd(i, 2)), a = i * 2.4f, r = 0.35f + 1.25f * f, px = x - 3.6f * f + 0.4f; if (px < 0.8f) continue; chip(m, px, cos(a) * r, sin(a) * r, 0.22f * (1 - f) * out, i + t * 0.5f, i * 2 + t * 0.4f, out, AQUA); }
        for (int k = 0; k < 3; k++) { float a = turn + k * TAU / 3, c = cos(a) * 0.7f, s = sin(a) * 0.7f; ray(m, x + 0.8f, c, s, Math.max(0.6f, x - 3.2f), c * 1.5f, s * 1.5f, 0.07f, 0.005f, alpha(WHITE, 0.75f * out), alpha(CUT, 0)); }
    }
    /** Shard Volley: one fistful of the fan, five cut splinters rolling as they fly, with glints. */
    private void volley(MagicMesh m, float t, float dur, float L, float out) {
        float head = Math.min(L, 1.4f + 1.7f * t), spread = 0.55f + 0.95f * ease(t / 5);
        wake(m, t, L, head - 1.2f, 1.7f, 2.0f, 2.6f, 3, 0.62f, 4, out);
        for (int i = 0, n = m.some(5, 3); i < n; i++) {
            float a = i * TAU / 4 + 0.5f + t * 0.06f, x = head - (i == 0 ? 0 : 0.45f * i), y = i == 0 ? 0 : cos(a) * spread, z = i == 0 ? 0 : sin(a) * spread, spin = t * 0.6f + i * 1.9f, q = i == 0 ? 1 : 0.72f;
            if (x < 0.9f) continue;
            crystal(m, Math.max(0.6f, x - 2.0f * q), x + 0.5f * q, y, z, 0.48f * q, spin, out, spin * 0.2f);
            if (((int) (t + i)) % 3 == 0) glint(m, x + 0.5f * q, y, z, 0.45f, spin, out);
            ray(m, x - 1.6f, y, z, Math.max(0.6f, x - 3.8f), y * 0.8f, z * 0.8f, 0.07f, 0.005f, alpha(WHITE, 0.75f * out), alpha(CUT, 0));
        }
    }
    /** Glass Lance: a very long flat needle with two cross blades, punching a line of diamond window frames that break behind it. */
    private void lance(MagicMesh m, float t, float dur, float L, float out) {
        float tip = Math.min(L, 3.5f + 2.2f * t), l = 6.0f * ease((t + 1) / 3), back = Math.max(0.6f, tip - l), turn = t * 0.12f + 0.75f;
        float sz0 = 1.9f * (1 - smooth(back / L * 2 - 1)), ay0 = sz0 * 0.4f;       // thrown from beside the shoulder, so it is seen past him, closing on the line
        for (int k = 0; k < 4; k++) { float a = turn + k * PI / 2, c = cos(a), s = sin(a), mid = back + (tip - back) * 0.22f, w = k % 2 == 0 ? 0.95f : 0.62f;
            shard(m, tip, ay0, sz0, mid, ay0 + c * w, sz0 + s * w, mid, ay0, sz0, 0.045f, out, t * 0.2f + k * 0.25f);
            shard(m, back, ay0, sz0, mid, ay0 + c * w, sz0 + s * w, mid, ay0, sz0, 0.045f, out, t * 0.2f); }
        float gx = back + l * 0.24f;
        for (int k = -1; k <= 1; k += 2) { float c = cos(turn) * k, s = sin(turn) * k; shard(m, gx - 1.2f, ay0 + c * 1.9f, sz0 + s * 1.9f, gx + 0.7f, ay0 + c * 0.2f, sz0 + s * 0.2f, gx - 0.2f, ay0 + c * 0.2f, sz0 + s * 0.2f, 0.03f, out, t * 0.15f); }
        crystal(m, back, tip, ay0, sz0, 0.90f * ease((t + 1) / 3), turn + PI / 4, out, t * 0.2f);
        wake(m, t, L, back, 2.2f, 2.0f, 3.4f, 3, 0.62f, 2, out);
        glint(m, tip, ay0, sz0, 1.0f, 0, out);
        for (int i = 0; i < 4; i++) {
            float fx = 3.6f + 6.2f * i; if (fx > L - 1) break;
            float since = (t + 3.5f / 2.2f - fx / 2.2f); if (since < -3) continue;
            float broke = clamp((since - 2) / 9), r = 2.1f, spin = i * 0.35f + 0.1f;
            if (broke >= 1) continue;
            for (int k = 0; k < 4; k++) {
                float a = spin + k * PI / 2, b = a + PI / 2, fly = 1 + 0.9f * ease(broke), c = cos(a) * r, s = sin(a) * r, d = cos(b) * r, e = sin(b) * r, ox = (c + d) * 0.5f * (fly - 1), oy = (s + e) * 0.5f * (fly - 1);
                float left = (1 - broke * broke) * out * smooth((since + 3) / 2);
                bar(m, fx, c + ox, s + oy, fx, d + ox, e + oy, 0.12f, 0.12f, alpha(LEAD, left)); bar(m, fx - 0.02f, c * 0.86f + ox, s * 0.86f + oy, fx - 0.02f, d * 0.86f + ox, e * 0.86f + oy, 0.07f, 0.07f, alpha(WHITE, left));
                if (broke <= 0) { at(0, fx, c, s); at(1, fx, d, e); at(2, fx, 0, 0); pane(m, 3, AQUA, 0.22f * left, i * 0.3f + k * 0.2f); }
                else chip(m, fx, (c + d) * 0.5f * fly, (s + e) * 0.5f * fly, 0.6f * (1 - broke), k + broke * 6, k * 2 + broke * 8, left, AQUA);
            }
        }
        ray(m, back, ay0, sz0, Math.max(0.5f, back - 9), ay0, sz0, 0.16f, 0.02f, alpha(WHITE, 0.85f * out), alpha(CUT, 0));
    }
    /** One standing door of glass across the path: a pointed frame, two leaves that swing apart. */
    private void door(MagicMesh m, float x, float open, float left, float gleam) {
        if (left < 0.04f) return;
        for (int k = -1; k <= 1; k += 2) {
            float in = 0.12f + 0.55f * open, outz = 1.05f;
            at(0, x, -0.95f, k * outz); at(1, x, -0.95f, k * in); at(2, x, 1.25f, k * in); at(3, x, 1.05f, k * outz); pane(m, 4, AQUA, 0.48f * left, gleam + k * 0.2f); rim(m, 4, 0.05f, alpha(LEAD, left));
            bar(m, x, 1.05f, k * outz, x, 1.75f, 0, 0.07f, 0.07f, alpha(LEAD, left)); bar(m, x - 0.02f, 1.0f, k * outz * 0.93f, x - 0.02f, 1.62f, 0, 0.03f, 0.03f, alpha(WHITE, left)); bar(m, x, -0.95f, k * outz, x, 1.05f, k * outz, 0.07f, 0.07f, alpha(LEAD, left));
            bar(m, x - 0.02f, -0.7f, k * (in + 0.1f), x - 0.02f, 0.9f, k * (outz - 0.1f), 0.028f, 0.01f, alpha(WHITE, 0.8f * left));
            at(0, x, 1.05f, k * outz); at(1, x, 1.25f, k * in); at(2, x, 1.75f, 0); pane(m, 3, PALE, 0.5f * left, gleam);
        }
    }
    /** Pane Step: a door of glass where he was, another where he is, and between them the thin upright cuts his passing leaves. */
    private void step(MagicMesh m, float t, float dur, float L, float out) {
        door(m, 0.25f, ease((t - 2) / 6), out, t * 0.1f); door(m, Math.max(0.6f, L - 0.2f), 1 - ease(t / 6), out, t * 0.1f + 0.5f);
        for (int i = 0, n = m.some(9, 5); i < n; i++) {
            float f = (i + 0.5f) / n, x = L * f, born = clamp((t - f * 3) / 2), left = born * out, z = (i % 2 == 0 ? 1 : -1) * (0.35f + 0.7f * rnd(i, 1)), h = 1.3f + 0.9f * rnd(i, 2);
            shard(m, x - 0.9f, -0.95f, z * 0.6f, x + 0.55f, -0.95f + h, z * 1.35f, x + 0.25f, -0.95f, z, 0.03f, left, t * 0.14f + i * 0.2f);
        }
        for (int k = -1; k <= 1; k++) ray(m, 0.3f, 0.35f * k + 0.1f, 0.55f * k, L, 0.35f * k + 0.1f, 0.55f * k, 0.02f, 0.075f, alpha(CUT, 0), alpha(WHITE, out));
    }
    /** Verre Detection's light: a thin bright ray that runs from a pane outward, a small mirror riding its head. */
    private void search(MagicMesh m, float t, float dur, float L, float out) {
        float head = L * ease(t / (0.7f * dur)), tail = L * ease((t - 4) / (0.8f * dur));
        for (int i = 1; i <= 5; i++) { // mirrors left standing round the ray, facing back to the caster
            float x = L * i / 6f, y = 1.25f * sin(i * 2.1f), z = 1.25f * cos(i * 2.1f), q = 0.75f * ease((head - x) / 3); if (q <= 0) break;
            at(0, x, y + q, z); at(1, x, y, z + q * 0.6f); at(2, x, y - q, z); at(3, x, y, z - q * 0.6f); pane(m, 4, AQUA, 0.65f * out, t * 0.05f + i * 0.2f); rim(m, 4, 0.06f, alpha(LEAD, out));
        }
        ray(m, tail, 0, 0, head, 0, 0, 0.04f, 0.36f, alpha(AQUA, 0.2f), alpha(AQUA, 0.8f * out)); ray(m, tail, 0.01f, 0, head, 0.01f, 0, 0.02f, 0.12f, alpha(WHITE, 0.4f), alpha(WHITE, out));
        float a = t * 0.35f, c = cos(a) * 0.55f, s = sin(a) * 0.55f;
        at(0, head, 0.7f, 0); at(1, head, c * 0.1f, s); at(2, head, -0.7f, 0); at(3, head, -c * 0.1f, -s); pane(m, 4, AQUA, 0.6f * out, t * 0.1f); rim(m, 4, 0.035f, alpha(LEAD, out));
        glint(m, head, 0, 0, 0.55f, t * 0.1f, out);
    }
    /** Shard Rain's drop: a long icicle-thin sliver that falls point first, faster and faster. */
    private void fall(MagicMesh m, float t, float dur, float L) {
        float e = clamp(t / dur), tip = L * e * (0.35f + 0.65f * e) + 0.2f, back = tip - 2.8f;
        for (int k = 0; k < 2; k++) { float a = k * PI / 2 + 0.4f, c = cos(a) * 0.52f, s = sin(a) * 0.52f; shard(m, tip, 0, 0, back + 0.7f, c, s, back, -c * 0.15f, -s * 0.15f, 0.015f, 1, e + k * 0.4f); shard(m, tip, 0, 0, back + 0.7f, -c, -s, back, c * 0.15f, s * 0.15f, 0.015f, 1, e + 0.2f); }
        ray(m, back, 0, 0, back - 2.2f, 0, 0, 0.07f, 0.005f, alpha(WHITE, 0.8f), alpha(CUT, 0));
        glint(m, tip, 0, 0, 0.35f, 0, 1);
    }
    /** Glass Wall: twelve leaded blocks of glass snap into place row by row, stand, and burst apart at the end. */
    private void wall(MagicMesh m, float t, float dur, float L) {
        float broke = clamp((t - dur + 9) / 9), w = L / 4;
        for (int i = 0; i < 4; i++) for (int j = 0; j < 3; j++) {
            float born = ease((t - j * 2 - i * 0.6f) / 5); if (born <= 0) continue;
            float cx = (i + 0.5f) * w, cy = j + 0.5f, cz = 0.52f, s = born * (1 - 0.45f * broke), gleam = t * 0.035f - (i + j) * 0.17f;
            cy -= (1 - born) * 1.2f;
            if (broke > 0) { float k = i * 3 + j; cx += (rnd((int) k, 1) - 0.5f) * 3 * broke; cy += (rnd((int) k, 2) * 1.5f - 0.2f) * broke - 2.5f * broke * broke; cz += (rnd((int) k, 3) - 0.3f) * 2.4f * broke; }
            float tl = broke * (rnd(i + j * 4, 4) - 0.5f) * 2, c = cos(tl) * w * 0.49f * s, d = sin(tl) * w * 0.49f * s;
            at(0, cx - c + d, cy - d - c, cz); at(1, cx + c + d, cy + d - c, cz); at(2, cx + c - d, cy + d + c, cz); at(3, cx - c - d, cy - d + c, cz);
            pane(m, 4, (i + j) % 2 == 0 ? AQUA : DEEP, 0.50f * (1 - broke), gleam); rim(m, 4, 0.045f, alpha(LEAD, 1 - broke));
            bar(m, cx - c * 0.65f, cy - c * 0.1f, cz + 0.02f, cx - c * 0.05f, cy + c * 0.62f, cz + 0.02f, 0.03f, 0.03f, alpha(WHITE, 0.9f * born * (1 - broke)));
            if (j == 2 && broke <= 0) { at(0, cx - w * 0.42f * s, cy + 0.5f, cz); at(1, cx + (i % 2 - 0.5f) * 0.2f, cy + 0.5f + (0.55f + 0.35f * rnd(i, 7)) * born, cz); at(2, cx + w * 0.42f * s, cy + 0.5f, cz); pane(m, 3, PALE, 0.6f, gleam); rim(m, 3, 0.04f, alpha(LEAD, born)); }
        }
        bar(m, 0, 0.02f, 0.55f, L * ease(t / 6), 0.02f, 0.55f, 0.09f, 0.09f, alpha(LEAD, 1 - broke));
        if (t < 7) for (int i = 0; i < 5; i++) glint(m, L * i / 4f, 3 * ease(t / 6), 0.55f, 0.5f * (1 - t / 7), i, 1);
    }

    // ------------------------------------------------------------------ burst
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        float e = clamp(t / dur);
        boolean cut = dur <= 14.5f && p < 0.45f;
        switch (spell) {
            case 0 -> broken(m, t, dur, e);
            case 1 -> cutMark(m, t, dur, 0, 1.5f);
            case 2 -> { if (cut) cutMark(m, t, dur, 2, 1.9f); else needles(m, t, e); }
            case 3 -> sword(m, t, dur, e);
            case 4 -> { if (cut) cutMark(m, t, dur, 1, 1.5f); else doorBreak(m, t, e); }
            case 5 -> found(m, t, e);
            case 6 -> { if (p > 0.75f) prismRise(m, t, e); else turnedBack(m, t, e); }
            case 7 -> { if (dur >= 24) note(m, t, e); else opened(m, t, e, p); }
            case 8 -> splash(m, t, dur, e);
            case 9 -> { if (cut) cutMark(m, t, dur, 1, 1.4f); else if (dur >= 24) tuft(m, t, e); else bloomWave(m, e, p); }
            case 10 -> { if (cut) cutMark(m, t, dur, 3, 1.5f); else if (p > 1.4f) founded(m, t, e); else wheel(m, t, e); }
            case 11 -> { if (cut) cutMark(m, t, dur, 0, 1.4f); else shell(m, t, dur, e); }
            case 12 -> glare(m, t, dur, e);
            default -> { return false; }
        }
        return true;
    }
    /** Glass Strike's end: the air itself breaks like a struck window, a hole in the middle, long pieces dropping out. */
    private void broken(MagicMesh m, float t, float dur, float e) {
        m.facing(0, 0, 0, SEE); float rx = SEE[3], rz = SEE[5], ux = SEE[6], uy = SEE[7], uz = SEE[8], open = ease(t / 3), left = 1 - smooth((e - 0.65f) / 0.35f), y = 0.25f;
        web(m, 0, y, 0, rx, 0, rz, ux, uy, uz, 3.2f, open, 9, 5, 0.15f, left);
        float fly = ease((t - 4) / 12), drop = 1.8f * clamp((t - 6) / 12) * clamp((t - 6) / 12);
        for (int i = 0; i < 9; i++) {
            float a = i * TAU / 9 + 0.3f, b = a + 0.5f, in = 0.3f + 1.0f * fly, out = in + (1.4f + 0.9f * rnd(i, 2)) * open, c = cos(a), s = sin(a), d = cos(b), f = sin(b);
            shard(m, rx * c * in, y + uy * s * in - drop, rz * c * in, rx * d * in, y + uy * f * in - drop, rz * d * in, rx * cos(a + 0.2f) * out, y + uy * sin(a + 0.2f) * out - drop * 1.3f, rz * cos(a + 0.2f) * out, 0.03f, left, e + i * 0.11f);
        }
        chips(m, 0, y, 0, 3.4f, 0.40f, e, 18, 7, -0.95f);
        if (t < 6) glint(m, 0, y, 0, 3.0f * (1 - t / 6), 0.2f, 1);
    }
    /** Glass Lance's end: the lance bursts into needles that stab out every way. */
    private void needles(MagicMesh m, float t, float e) {
        float go = ease(t / 4), left = 1 - smooth((e - 0.6f) / 0.4f), fall = 1.4f * clamp((e - 0.45f) / 0.55f) * clamp((e - 0.45f) / 0.55f);
        for (int i = 0, n = m.some(14, 9); i < n; i++) {
            float u = 1 - 2 * (i + 0.5f) / n, a = i * 2.39996f, s = (float) Math.sqrt(1 - u * u), dx = cos(a) * s, dy = u * 0.85f + 0.2f, dz = sin(a) * s, r0 = 0.2f + 0.9f * ease(e), l = (2.1f + 1.0f * rnd(i, 1)) * go;
            float wx = -dz * 0.62f, wz = dx * 0.62f; if (Math.abs(u) > 0.9f) { wx = 0.62f; wz = 0; }
            blade(m, dx * r0, dy * r0 - fall, dz * r0, dx * l, dy * l, dz * l, wx, 0.05f, wz, left, e * 2 + i * 0.13f);
        }
        ripple(m, 0, 0, 0, 0, 1, 0, 2.4f, e * 1.6f, PALE);
        chips(m, 0, 0, 0, 3.0f, 0.34f, e, 14, 11, -0.95f);
        if (t < 7) glint(m, 0, 0, 0, 2.6f * (1 - t / 7), 0.6f, 1);
    }
    /** A sword of glass in square pixels, like a Minecraft sword seen through: hilt at x, y, z, pointing along d, its flat along w. */
    private void pixelSword(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float wx, float wy, float wz, float px, int cells, float left, float gleam) {
        if (left < 0.04f) return;
        float nx = dy * wz - dz * wy, ny = dz * wx - dx * wz, nz = dx * wy - dy * wx, th = px * 0.55f;
        if (nx * (m.eye(0) - x) + ny * (m.eye(1) - y) + nz * (m.eye(2) - z) < 0) { nx = -nx; ny = -ny; nz = -nz; }
        for (int i = 0; i < Math.min(cells, 22); i++) {
            float h = half(i), h1 = i + 1 < Math.min(cells, 22) ? half(i + 1) : 0, x0 = i * px, x1 = x0 + px, w = h * px;
            float ax = x + dx * x0 + nx * th, ay = y + dy * x0 + ny * th, az = z + dz * x0 + nz * th, bx = x + dx * x1 + nx * th, by = y + dy * x1 + ny * th, bz = z + dz * x1 + nz * th;
            int body = i < 2 ? AMBER : i < 5 ? 0xFF3A2A5A : i < 7 ? AQUA : PALE;
            float a = i < 7 ? 0.92f : 0.70f;
            at(0, ax - wx * w, ay - wy * w, az - wz * w); at(1, bx - wx * w, by - wy * w, bz - wz * w); at(2, bx + wx * w, by + wy * w, bz + wz * w); at(3, ax + wx * w, ay + wy * w, az + wz * w);
            pane(m, 4, i >= 7 ? AQUA : body, a * left, gleam - i * 0.06f);
            if (i >= 7 && i < 19) { float q = px * 0.5f; at(0, ax - wx * q, ay - wy * q, az - wz * q); at(1, bx - wx * q, by - wy * q, bz - wz * q); at(2, bx + wx * q, by + wy * q, bz + wz * q); at(3, ax + wx * q, ay + wy * q, az + wz * q); pane(m, 4, PALE, 0.9f * left, gleam - i * 0.08f); }
            for (int k = -1; k <= 1; k += 2) {                                                                               // the dark pixel outline and its steps
                bar(m, ax + wx * w * k, ay + wy * w * k, az + wz * w * k, bx + wx * w * k, by + wy * w * k, bz + wz * w * k, px * 0.22f, px * 0.22f, alpha(LEAD, left));
                if (Math.abs(h1 - h) > 0.1f) bar(m, bx + wx * w * k, by + wy * w * k, bz + wz * w * k, bx + wx * h1 * px * k, by + wy * h1 * px * k, bz + wz * h1 * px * k, px * 0.22f, px * 0.22f, alpha(LEAD, left));
                if (i >= 7) bar(m, ax + wx * (w - px * 0.45f) * k, ay + wy * (w - px * 0.45f) * k, az + wz * (w - px * 0.45f) * k, bx + wx * (w - px * 0.45f) * k, by + wy * (w - px * 0.45f) * k, bz + wz * (w - px * 0.45f) * k, px * 0.14f, px * 0.14f, alpha(k > 0 ? WHITE : CUT, left));
            }
        }
    }
    private static float half(int i) { return i < 2 ? 1.4f : i < 5 ? 0.7f : i < 7 ? 4.2f : i < 18 ? 2.1f : i == 18 ? 1.6f : i == 19 ? 1.1f : i == 20 ? 0.65f : 0.25f; }
    /** Verre Epee, the moment it is made: splinters wind round the arm and the sword grows out of the hand, pixel row by pixel row. */
    private void sword(MagicMesh m, float t, float dur, float e) {
        int cells = Math.min(22, 4 + (int) (t * 1.6f)); float left = 1 - smooth((e - 0.82f) / 0.18f), px = 0.158f;
        float dx = 0.80f, dy = 0.56f, dz = 0.21f, l = len(dx, dy, dz); dx /= l; dy /= l; dz /= l;
        float wx = -0.54f, wy = 0.62f, wz = 0.57f, k = wx * dx + wy * dy + wz * dz; wx -= k * dx; wy -= k * dy; wz -= k * dz; l = len(wx, wy, wz); wx /= l; wy /= l; wz /= l;
        float hx = 0.5f, hy = -0.15f, hz = 0.75f;
        pixelSword(m, hx, hy, hz, dx, dy, dz, wx, wy, wz, px, cells, left, t * 0.07f);
        float tip = cells * px; glint(m, hx + dx * tip, hy + dy * tip, hz + dz * tip, 0.75f * (1 - 0.5f * e), t * 0.1f, left);
        for (int i = 0, n = m.some(16, 8); i < n; i++) {
            float f = frac(i / (float) n + t * 0.03f), a = i * 2.4f + t * 0.35f, r = 0.45f + 1.1f * (1 - ease(t / 12)) + 0.15f * rnd(i, 1), q = f * 3.0f;
            chip(m, hx + dx * q + cos(a) * r * wx, hy + dy * q + cos(a) * r * wy + sin(a) * r * 0.7f, hz + dz * q + cos(a) * r * wz + sin(a) * r * 0.5f, 0.14f * left, i + t * 0.4f, i + t * 0.3f, left, AQUA);
        }
    }
    /** Pane Step's two doorways break: an upright pointed frame whose glass flies out sideways, the middle left open. */
    private void doorBreak(MagicMesh m, float t, float e) {
        float left = 1 - smooth((e - 0.5f) / 0.5f), fly = ease(e); m.facing(0, 0, 0, SEE); float rx = SEE[3], rz = SEE[5];
        for (int k = -1; k <= 1; k += 2) {
            float s = 1.6f + 0.8f * fly; bar(m, rx * k * s, -0.95f, rz * k * s, rx * k * s, 1.6f, rz * k * s, 0.14f, 0.14f, alpha(LEAD, left)); bar(m, rx * k * s, 1.6f, rz * k * s, rx * k * 0.8f * fly, 2.9f, rz * k * 0.8f * fly, 0.14f, 0.14f, alpha(LEAD, left));
            bar(m, rx * k * (s - 0.2f), -0.9f, rz * k * (s - 0.2f), rx * k * (s - 0.2f), 1.55f, rz * k * (s - 0.2f), 0.08f, 0.08f, alpha(WHITE, left));
            for (int i = 0; i < 4; i++) { float y = -0.6f + 0.75f * i, o = (0.6f + 1.8f * fly * (0.6f + 0.6f * rnd(i + k, 2))) * k, d = y - 1.3f * e * e;
                shard(m, rx * o, d, rz * o, rx * (o + 1.0f * k), d + 0.66f, rz * (o + 1.0f * k), rx * (o + 0.8f * k), d - 0.45f, rz * (o + 0.8f * k), 0.04f, left, e + i * 0.2f); }
        }
    }
    /** Verre Detection finds somebody: four mirrors close into a diamond round them and a shaft of light marks the place from above. */
    private void found(MagicMesh m, float t, float e) {
        float lock = ease(t / 6), left = 1 - smooth((e - 0.7f) / 0.3f), r = 2.1f + 1.4f * (1 - lock), turn = (1 - lock) * 1.6f; m.facing(0, 0, 0, SEE); float rx = SEE[3], rz = SEE[5];
        for (int k = 0; k < 4; k++) {
            float a = turn + k * PI / 2, b = a + PI / 2, c = cos(a) * r, s = sin(a) * r, d = cos(b) * r, f = sin(b) * r;
            float mx = (c + d) * 0.5f, my = (s + f) * 0.5f;
            bar(m, rx * c * 0.95f, s * 0.95f, rz * c * 0.95f, rx * d * 0.95f, f * 0.95f, rz * d * 0.95f, 0.12f, 0.12f, alpha(LEAD, left)); bar(m, rx * c * 0.86f, s * 0.86f, rz * c * 0.86f, rx * d * 0.86f, f * 0.86f, rz * d * 0.86f, 0.07f, 0.07f, alpha(WHITE, left));
            at(0, rx * c * 1.35f, s * 1.35f, rz * c * 1.35f); at(1, rx * (c * 0.9f - s * 0.28f), s * 0.9f + c * 0.28f, rz * (c * 0.9f - s * 0.28f)); at(2, rx * c * 0.6f, s * 0.6f, rz * c * 0.6f); at(3, rx * (c * 0.9f + s * 0.28f), s * 0.9f - c * 0.28f, rz * (c * 0.9f + s * 0.28f));
            pane(m, 4, AQUA, 0.75f * left, e + k * 0.25f); rim(m, 4, 0.035f, alpha(LEAD, left));
        }
        ray(m, 0, 7.0f, 0, 0, 0.9f, 0, 0.9f, 0.25f, alpha(AQUA, 0), alpha(AQUA, 0.75f * left)); ray(m, 0, 6.0f, 0, 0, 0.9f, 0, 0.3f, 0.1f, alpha(WHITE, 0), alpha(WHITE, 0.9f * left));
        ring(m, -0.9f, 2.1f * ease(t / 8), 0.11f, CUT, left);
        glint(m, 0, 2.3f, 0, 1.0f, t * 0.15f, left);
    }
    /** The bright colours a prism throws. */
    private static int spectrum(int i) { return STAINED[i == 0 ? 0 : i == 1 ? 2 : i == 2 ? 3 : i == 3 ? 5 : i == 4 ? 1 : 4]; }
    /** Prism Barrier rising: a ring of rainbow light runs out on the ground and six slivers stab up round him. */
    private void prismRise(MagicMesh m, float t, float e) {
        float left = 1 - smooth((e - 0.55f) / 0.45f), o = 3.0f * ease(e * 1.4f);
        for (int k = 0; k < 6; k++) { float q = o - 0.17f * k; if (q > 0.1f) flat(m, -0.93f + 0.004f * k, q - 0.16f, q, spectrum(k), 0.85f * left); }
        for (int i = 0; i < 6; i++) { float a = i * PI / 3 + 0.5f, c = cos(a), s = sin(a), up = ease((t - i * 0.5f) / 5), r = 1.7f; blade(m, c * r, -0.95f, s * r, c * 0.3f, 2.6f * up, s * 0.3f, -s * 0.28f, 0, c * 0.28f, left, e * 2 + i * 0.17f); }
        chips(m, 0, 0, 0, 2.8f, 0.2f, e, 12, 17, -0.95f);
    }
    private static void flat(MagicMesh m, float y, float r0, float r1, int tint, float a) {
        if (a < 0.04f) return; int n = Math.max(10, m.some(28, 10)); int c = alpha(tint, a);
        for (int i = 0; i < n; i++) { float g = i * TAU / n, h = (i + 1) * TAU / n; corner(0, cos(g) * r0, y, sin(g) * r0, c); corner(1, cos(g) * r1, y, sin(g) * r1, c); corner(2, cos(h) * r1, y, sin(h) * r1, c); corner(3, cos(h) * r0, y, sin(h) * r0, c); m.face(SOFT, false, Q, C); }
    }
    /** A shot turned round: a six-sided mirror flashes where it was, light splits off it into colours. */
    private void turnedBack(MagicMesh m, float t, float e) {
        m.facing(0, 0, 0, SEE); float rx = SEE[3], rz = SEE[5], r = 1.9f * ease(t / 3), left = 1 - smooth((e - 0.5f) / 0.5f);
        for (int k = 0; k < 6; k++) { float a = k * PI / 3, b = a + PI / 3, c = cos(a) * r, s = sin(a) * r, d = cos(b) * r, f = sin(b) * r;
            at(0, 0, 0, 0); at(1, rx * c, s, rz * c); at(2, rx * d, f, rz * d); pane(m, 3, spectrum(k), 0.55f * left, e * 2 + k * 0.17f); rim(m, 3, 0.035f, alpha(LEAD, left)); bar(m, rx * c * 0.9f, s * 0.9f, rz * c * 0.9f, rx * d * 0.9f, f * 0.9f, rz * d * 0.9f, 0.03f, 0.03f, alpha(WHITE, left));
            ray(m, rx * c * 0.9f, s * 0.9f, rz * c * 0.9f, rx * c * (1.5f + e), s * (1.5f + e), rz * c * (1.5f + e), 0.03f, 0.22f, alpha(spectrum(k), left), alpha(spectrum(k), 0)); }
        glint(m, 0, 0, 0, 1.3f * (1 - e), 0.4f, 1);
    }
    /** Glass Shatter's one sharp note: a pane in the air rings, splits and flies apart while rings of sound run out. */
    private void note(MagicMesh m, float t, float e) {
        m.facing(0, 0, 0, SEE); float rx = SEE[3], rz = SEE[5], y = 0.7f, ring = 1.5f, broke = clamp((t - 7) / 14), left = 1 - smooth((e - 0.72f) / 0.28f);
        for (int w = 0; w < 3; w++) { float o = clamp((t - w * 3) / 14); if (o <= 0 || o >= 1) continue; float r = 0.3f + 3.2f * ease(o), a = (1 - o) * left;
            int n = m.some(28, 14); for (int i = 0; i < n; i++) { float g = i * TAU / n, h = (i + 1) * TAU / n; bar(m, rx * cos(g) * r, y + sin(g) * r, rz * cos(g) * r, rx * cos(h) * r, y + sin(h) * r, rz * cos(h) * r, 0.07f * (1 - o) + 0.015f, 0.07f * (1 - o) + 0.015f, alpha(w == 1 ? LEAD : WHITE, a)); } }
        float jit = t < 7 ? 0.04f * sin(t * 9) : 0;
        for (int i = 0; i < 8; i++) {
            float a = i * PI / 4, b = a + PI / 4, fly = 2.6f * ease(broke), mx = cos(a + PI / 8), my = sin(a + PI / 8), ox = mx * fly + jit, oy = my * fly - 2.0f * broke * broke;
            float c = cos(a) * ring + ox, s = sin(a) * ring + y + oy, d = cos(b) * ring + ox, f = sin(b) * ring + y + oy;
            float q = 0.45f + 0.2f * rnd(i, 3), g = a + PI / 8, ix = cos(g) * ring * q + ox * 0.6f, iy = sin(g) * ring * q + y + oy * 0.6f;
            shard(m, rx * ox * 0.6f, y + oy * 0.6f, rz * ox * 0.6f, rx * (cos(a) * ring * q + ox * 0.6f), sin(a) * ring * q + y + oy * 0.6f, rz * (cos(a) * ring * q + ox * 0.6f), rx * ix, iy, rz * ix, 0.03f, left * ease(t / 3), e * 2 + i * 0.13f);
            shard(m, rx * ix, iy, rz * ix, rx * c, s, rz * c, rx * (cos(a + 0.5f) * ring * 1.3f + ox), sin(a + 0.5f) * ring * 1.3f + y + oy, rz * (cos(a + 0.5f) * ring * 1.3f + ox), 0.04f, left * ease(t / 3), e * 2 + i * 0.29f);
        }
        if (t > 3 && t < 9) web(m, 0, y, 0, rx, 0, rz, 0, 1, 0, ring, ease((t - 3) / 3), 7, 9, 0.05f, 1);
        if (t >= 6 && t < 13) glint(m, 0, y, 0, 3.0f * (1 - (t - 6) / 7), 0.4f, 1);
    }
    /** A cut opens: slashes of light spread through the body and pieces of glass burst out of it; the more cuts, the wider. */
    private void opened(MagicMesh m, float t, float e, float p) {
        float s = 0.95f + p, left = 1 - smooth((e - 0.55f) / 0.45f); m.facing(0, 0, 0, SEE); float rx = SEE[3], rz = SEE[5];
        for (int i = 0; i < 4; i++) { float a = i * 0.83f + 0.35f, l = 1.45f * s * ease(t / 3), c = cos(a) * l, d = sin(a) * l, w = 0.24f * (1 - e);
            bar(m, -rx * c, -d, -rz * c, 0, 0, 0, 0.005f, w * 1.7f, alpha(LEAD, left)); bar(m, 0, 0, 0, rx * c, d, rz * c, w * 1.7f, 0.005f, alpha(LEAD, left));
            bar(m, -rx * c, -d, -rz * c, 0, 0, 0, 0.003f, w, alpha(WHITE, left)); bar(m, 0, 0, 0, rx * c, d, rz * c, w, 0.003f, alpha(WHITE, left)); }
        float go = ease((t - 2) / 8), fall = 1.6f * e * e;
        for (int i = 0, n = m.some(9, 6); i < n; i++) { float u = 1 - 2 * (i + 0.5f) / n, a = i * 2.39996f, q = (float) Math.sqrt(1 - u * u), dx = cos(a) * q, dz = sin(a) * q, r0 = 0.3f + 1.0f * s * go, l = (0.7f + 0.5f * rnd(i, 4)) * s * ease(t / 4);
            blade(m, dx * r0, u * r0 - fall, dz * r0, dx * l, u * l, dz * l, -dz * 0.24f * s, 0.08f, dx * 0.24f * s, left, e * 2 + i * 0.2f); }
    }
    /** A rain sliver strikes: a small crown of splinters jumps from the ground up. */
    private void splash(MagicMesh m, float t, float dur, float e) {
        float left = 1 - smooth((e - 0.5f) / 0.5f), r = 0.4f + 1.5f * ease(e);
        for (int i = 0; i < 6; i++) { float a = i * PI / 3 + 0.2f, c = cos(a), s = sin(a), h = 2.3f * sin(PI * Math.min(1, 0.2f + e * 0.8f)) * (i % 2 == 0 ? 1 : 0.6f); blade(m, c * r * 0.6f, -0.9f, s * r * 0.6f, c * 0.8f, h, s * 0.8f, -s * 0.28f, 0, c * 0.28f, left, e + i * 0.2f); }
        ring(m, -0.9f, 2.0f * ease(e), 0.09f, WHITE, 1 - e);
        bar(m, 0, 3.0f - 3.6f * e, 0, 0, -0.95f, 0, 0.02f, 0.2f, alpha(LEAD, left)); bar(m, 0, 3.0f - 3.6f * e, 0.0f, 0, -0.95f, 0, 0.01f, 0.11f, alpha(WHITE, left));
        if (t < 6) glint(m, 0, -0.4f, 0, 1.4f * (1 - t / 6), 0, 1);
    }
    /** Verre Fleur's spikes: a clump of blades, big and small, punches out of the earth. */
    private void tuft(MagicMesh m, float t, float e) {
        float left = 1 - smooth((e - 0.75f) / 0.25f);
        for (int i = 0; i < 6; i++) { float a = i * 2.39996f, c = cos(a), s = sin(a), up = ease((t - i * 0.6f) / 4) * (1 - 0.3f * smooth((e - 0.8f) * 5)), r = i == 0 ? 0 : 0.45f + 0.13f * i, h = (i == 0 ? 3.7f : 1.7f + 1.3f * rnd(i, 3)) * up;
            blade(m, c * r, -1.0f, s * r, c * 0.2f * i, h, s * 0.2f * i, -s * 0.42f, 0, c * 0.42f, left, t * 0.04f + i * 0.17f); }
        chips(m, 0, -0.7f, 0, 1.5f, 0.18f, e, 8, 23, -0.95f);
        if (t < 6) glint(m, 0, 1.6f * ease(t / 5), 0, 0.9f * (1 - t / 6), 0, 1);
    }
    private void bloomWave(MagicMesh m, float e, float p) {
        for (int i = 0; i < 8; i++) { float g = i * TAU / 8 + p * 5, c = cos(g), d = sin(g), q = 3.2f * p * ease(e) + 0.3f, h = (0.6f + 0.9f * p) * sin(PI * Math.min(1, 0.1f + e)); blade(m, c * q, -0.45f, d * q, c * 0.5f, h, d * 0.5f, -d * 0.2f, 0, c * 0.2f, 1 - smooth((e - 0.6f) / 0.4f), e + i * 0.2f); }
        ring(m, -0.45f, 4.6f * p * ease(e), 0.12f, WHITE, 1 - e);
        chips(m, 0, 0.3f, 0, 2.6f * p + 0.8f, 0.42f, e, 16, 29 + (int) (p * 7), -0.45f);
    }
    /** The castle is raised: walls of light climb round him. */
    private void founded(MagicMesh m, float t, float e) {
        float left = 1 - smooth((e - 0.5f) / 0.5f);
        for (int i = 0; i < 12; i++) { float a = i * PI / 6 + 0.26f, c = cos(a), s = sin(a), r = 2.4f + 3.2f * ease(e), h = 3.2f * ease((t - (i % 3)) / 7);
            blade(m, c * r, -0.5f, s * r, 0, h, 0, -s * 0.34f, 0, c * 0.34f, left, e * 2 + i * 0.1f); }
        ring(m, -0.45f, 6.5f * ease(e), 0.09f, SUN, 1 - e);
    }
    /** A floating glass flower strikes: it opens upright in front of you and spins like a saw. */
    private void wheel(MagicMesh m, float t, float e) {
        float left = 1 - smooth((e - 0.65f) / 0.35f), r = 2.1f * ease(t / 5), spin = t * 0.45f; m.facing(0, 0, 0, SEE); float rx = SEE[3], rz = SEE[5], ux = SEE[6], uy = SEE[7], uz = SEE[8];
        for (int i = 0; i < 6; i++) { float a = spin + i * TAU / 6, c = cos(a) * r, s = sin(a) * r, d = cos(a + 0.2f) * r * 0.72f, f = sin(a + 0.2f) * r * 0.72f, g = cos(a + 0.95f) * r * 0.62f, h = sin(a + 0.95f) * r * 0.62f;
            at(0, 0, 0, 0); at(1, rx * d + ux * f, uy * f, rz * d + uz * f); at(2, rx * c + ux * s, uy * s, rz * c + uz * s); at(3, rx * g + ux * h, uy * h, rz * g + uz * h);
            pane(m, 4, i % 2 == 0 ? VIOLET : AQUA, 0.78f * left, e * 2 + i * 0.17f); rim(m, 4, 0.06f, alpha(LEAD, left)); bar(m, X[1], Y[1], Z[1], X[2], Y[2], Z[2], 0.05f, 0.02f, alpha(WHITE, left)); }
        glint(m, 0, 0, 0, 0.9f * (1 - e * 0.5f), -spin, left);
        chips(m, 0, 0, 0, 2.6f, 0.28f, e, 10, 53, -1.4f);
    }
    /** Crystal Carapace: triangles of glass rush in and close into a shell round him, then the whole shell bursts outward. */
    private void shell(MagicMesh m, float t, float dur, float e) {
        float in = ease(t / 6), go = clamp((t - 9) / (dur - 9)), left = 1 - smooth((go - 0.55f) / 0.45f);
        float inside = len(m.eye(0), m.eye(1), m.eye(2)) < 1.7f ? 0.6f : 1;
        for (int row = 0; row < 4; row++) for (int i = 0; i < 16; i++) {
            float la0 = -1.2f + 0.6f * row, la1 = la0 + 0.6f, step = TAU / 8, lo = (i / 2) * step + (row % 2) * step / 2; boolean up = i % 2 == 0;
            float a0 = up ? lo : lo + step / 2, a1 = up ? lo + step : lo + step * 1.5f, a2 = up ? lo + step / 2 : lo + step;
            float l0 = up ? la0 : la1, l2 = up ? la1 : la0;
            int k = row * 16 + i; float R = 1.55f + 1.5f * (1 - in) + 3.6f * ease(go) * (0.7f + 0.6f * rnd(k, 1)), shrink = go > 0 ? 1 - 0.55f * go : 1;
            float cx = (cos(a0) * cos(l0) + cos(a1) * cos(l0) + cos(a2) * cos(l2)) / 3, cy = (sin(l0) * 2 + sin(l2)) / 3, cz = (sin(a0) * cos(l0) + sin(a1) * cos(l0) + sin(a2) * cos(l2)) / 3;
            float ox = cx * R, oy = cy * R * 1.05f + 0.1f - 1.4f * go * go, oz = cz * R, spin = go * (rnd(k, 2) - 0.5f) * 6, c = cos(spin), s = sin(spin);
            float a = left * ease(t / 3) * (go > 0 ? 1 : inside) * (go > 0 && inside < 1 ? smooth(go * 1.4f) : 1);
            if (a < 0.05f || inside < 1 && oy > 0) continue; // own eyes inside: only the lower half is drawn, the view stays free
            for (int v = 0; v < 3; v++) {
                float aa = v == 0 ? a0 : v == 1 ? a1 : a2, ll = v == 2 ? l2 : l0, px = (cos(aa) * cos(ll) - cx) * 1.55f * shrink, py = (sin(ll) - cy) * 1.63f * shrink, pz = (sin(aa) * cos(ll) - cz) * 1.55f * shrink;
                at(v, ox + px * c - pz * s, Math.max(-0.93f, oy + py), oz + px * s + pz * c);
            }
            pane(m, 3, k % 5 == 0 ? PALE : k % 3 == 0 ? DEEP : AQUA, (go > 0 ? 0.7f : 0.42f) * a, t * 0.05f + k * 0.07f); rim(m, 3, 0.035f, alpha(LEAD, a));
            if (k % 3 == 0) bar(m, X[0], Y[0], Z[0], X[2], Y[2], Z[2], 0.02f, 0.02f, alpha(WHITE, a));
        }
        if (go > 0) { ring(m, -0.9f, 5.0f * ease(go * 1.3f), 0.09f, WHITE, 1 - go);
            for (int i = 0; i < 14; i++) { float a = i * TAU / 14 + 0.1f, c = cos(a), s = sin(a), r = 1.2f + 3.4f * ease(go * 1.4f); blade(m, c * r, -0.95f, s * r, c * 0.8f, (1.0f + 0.9f * rnd(i, 3)) * ease(go * 5), s * 0.8f, -s * 0.18f, 0, c * 0.18f, left, go + i * 0.2f); } }
        if (t >= 7 && t < 13 && inside >= 1) glint(m, 0, 0.3f, 0, 3.0f * (1 - (t - 7) / 6), 0.3f, 1);
    }
    /** Lens Flare: a great lens hangs over him and catches the sun; spikes of glare, six-sided ghosts, and light swept over the ground. */
    private void glare(MagicMesh m, float t, float dur, float e) {
        float open = ease(t / 4), left = 1 - smooth((e - 0.62f) / 0.38f), y = 2.25f, R = 1.3f * open; m.facing(0, y, 0, SEE); float rx = SEE[3], rz = SEE[5], ux = SEE[6], uy = SEE[7], uz = SEE[8];
        int n = m.some(20, 12);
        for (int i = 0; i < n; i++) { float a = i * TAU / n, b = (i + 1) * TAU / n, c = cos(a), s = sin(a), d = cos(b), f = sin(b);
            at(0, 0, y, 0); at(1, (rx * c + ux * s) * R, y + uy * s * R, (rz * c + uz * s) * R); at(2, (rx * d + ux * f) * R, y + uy * f * R, (rz * d + uz * f) * R); pane(m, 3, SUN, 0.62f * left, i * 0.11f + t * 0.03f);
            bar(m, X[1], Y[1], Z[1], X[2], Y[2], Z[2], 0.11f, 0.11f, alpha(LEAD, left)); bar(m, X[1] * 0.82f, y + (Y[1] - y) * 0.82f, Z[1] * 0.82f, X[2] * 0.82f, y + (Y[2] - y) * 0.82f, Z[2] * 0.82f, 0.04f, 0.04f, alpha(i < n / 3 ? WHITE : AMBER, left)); }
        float flash = clamp(1 - Math.abs(t - 5) / 9) * 0.6f + 0.4f;
        for (int i = 0; i < 8; i++) { float a = i * PI / 4 + t * 0.012f, c = cos(a), s = sin(a), l = (i % 2 == 0 ? 3.8f : 2.2f) * open * (0.6f + 0.4f * flash), dx = rx * c + ux * s, dy = uy * s, dz = rz * c + uz * s;
            ray(m, dx * 0.4f, y + dy * 0.4f, dz * 0.4f, dx * l, y + dy * l, dz * l, 0.20f, 0.004f, alpha(SUN, left), alpha(AMBER, 0.35f * left)); ray(m, 0, y, 0, dx * l * 0.75f, y + dy * l * 0.75f, dz * l * 0.75f, 0.09f, 0.002f, alpha(WHITE, left), alpha(WHITE, 0.3f * left)); }
        m.sprite(SOFT, true, 0, y, 0, 1.5f * flash * open, 0, alpha(SUN, 0.6f * left)); m.sprite(SOFT, true, 0, y, 0, 0.6f * open, 0, alpha(WHITE, left));
        for (int k = 0; k < 5; k++) { float q = (k == 0 ? -2.6f : k == 1 ? -1.8f : k == 2 ? 1.5f : k == 3 ? 2.3f : 3.3f) * (0.6f + 0.4f * ease(t / 9)), r = (k == 1 ? 0.55f : k == 4 ? 0.7f : 0.34f) * open, gx = rx * q * 0.9f, gy = y - q * 0.42f, gz = rz * q * 0.9f; int tint = k % 3 == 0 ? AQUA : k % 3 == 1 ? AMBER : VIOLET;
            for (int i = 0; i < 6; i++) { float a = i * PI / 3, b = a + PI / 3; at(0, gx, gy, gz); at(1, gx + rx * cos(a) * r, gy + sin(a) * r, gz + rz * cos(a) * r); at(2, gx + rx * cos(b) * r, gy + sin(b) * r, gz + rz * cos(b) * r); pane(m, 3, tint, 0.45f * left, 0.5f); bar(m, X[1], Y[1], Z[1], X[2], Y[2], Z[2], 0.028f, 0.028f, alpha(WHITE, 0.85f * left)); } }
        float reach = 4.1f * ease(t / 6);
        for (int i = 0; i < 16; i++) { float a = i * PI / 8 + t * 0.02f, c = cos(a), s = sin(a), l = reach * (i % 2 == 0 ? 1 : 0.7f), w = i % 2 == 0 ? 0.36f : 0.2f;
            corner(0, c * 0.8f, -0.92f, s * 0.8f, alpha(SUN, 0.85f * left)); corner(1, c * l - s * w, -0.92f, s * l + c * w, alpha(AMBER, 0.55f * left)); corner(2, c * (l + 0.4f), -0.92f, s * (l + 0.4f), alpha(AMBER, 0.2f * left)); corner(3, c * l + s * w, -0.92f, s * l - c * w, alpha(AMBER, 0.55f * left)); m.face(SOFT, false, Q, C); }
        ring(m, -0.9f, reach, 0.07f, WHITE, left);
    }

    // ------------------------------------------------------------------ zone
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        float in = ease(t / 8), out = 1 - smooth((t - dur + 7) / 7);
        switch (spell) {
            case 3 -> worn(m, t, dur, in, out);
            case 5 -> panes(m, t, dur, r, out);
            case 6 -> prism(m, t, dur, out);
            case 7 -> cracked(m, t, dur, r);
            case 8 -> sky(m, t, dur, r);
            case 9 -> flower(m, t, dur, r);
            case 10 -> castle(m, t, dur, r);
            case 11 -> plates(m, t, dur, out);
            case 14 -> windows(m, t, dur, r);
            default -> { return false; }
        }
        return true;
    }
    /** Verre Epee while it lasts: the glass sword rides beside him, low, and slivers of glass whirl at his heels. */
    private void worn(MagicMesh m, float t, float dur, float in, float out) {
        float a = t * 0.07f + 1.2f, c = cos(a), s = sin(a), y = 0.22f + 0.07f * sin(t * 0.11f);
        pixelSword(m, c * 1.0f, y, s * 1.0f, c * 0.12f, 0.99f, s * 0.12f, -s, 0, c, 0.062f, 22, in * out, t * 0.03f);
        for (int k = 0; k < 3; k++) for (int i = 0; i < 3; i++) {
            float g = -t * 0.28f + k * TAU / 3 - i * 0.42f, q = 0.85f - 0.05f * i, x = cos(g) * q, z = sin(g) * q, f = 1 - i * 0.3f;
            shard(m, x, 0.12f + 0.14f * k, z, cos(g - 0.55f) * q, 0.07f + 0.14f * k, sin(g - 0.55f) * q, cos(g - 0.3f) * (q + 0.22f * f), 0.30f + 0.14f * k, sin(g - 0.3f) * (q + 0.22f * f), 0.015f, f * in * out, t * 0.05f + i * 0.3f);
        }
    }
    /** Verre Detection: six standing mirrors round him, light thrown from one to another, and a searching ring that runs out to the edge. */
    private void panes(MagicMesh m, float t, float dur, float r, float out) {
        for (int k = 0; k < 6; k++) {
            float a = k * PI / 3, c = cos(a), s = sin(a), up = ease((t - k) / 7), turn = 0.18f * sin(t * 0.09f + k * 2), tx = cos(a + PI / 2 + turn), tz = sin(a + PI / 2 + turn), x = c * 5, z = s * 5, y = 0.3f + 1.2f * up, w = 0.95f * up, h = 1.55f * up;
            if (up <= 0) continue;
            at(0, x - tx * w, y - h * 0.55f, z - tz * w); at(1, x, y - h, z); at(2, x + tx * w, y - h * 0.55f, z + tz * w); at(3, x + tx * w, y + h * 0.55f, z + tz * w); at(4, x, y + h, z); at(5, x - tx * w, y + h * 0.55f, z - tz * w);
            pane(m, 6, AQUA, 0.45f * out, t * 0.04f + k * 0.17f); rim(m, 6, 0.07f, alpha(LEAD, out));
            bar(m, x - tx * w * 0.6f, y - h * 0.2f, z - tz * w * 0.6f, x + tx * w * 0.1f, y + h * 0.7f, z + tz * w * 0.1f, 0.05f, 0.05f, alpha(WHITE, 0.9f * out));
            bar(m, x - tx * w * 0.3f, y - h * 0.45f, z - tz * w * 0.3f, x + tx * w * 0.45f, y + h * 0.4f, z + tz * w * 0.45f, 0.025f, 0.025f, alpha(WHITE, 0.8f * out));
            float go = ease((t - 6 - k * 1.5f) / 5); if (go <= 0) continue;
            float b = a + PI * 2 / 3, bx = cos(b) * 5, bz = sin(b) * 5, qx = x + (bx - x) * go, qz = z + (bz - z) * go;
            ray(m, x, 1.5f, z, qx, 1.5f + 0.5f * (k % 2 == 0 ? go : -go), qz, 0.09f, 0.09f, alpha(AQUA, 0.7f * out), alpha(AQUA, 0.7f * out)); ray(m, x, 1.5f, z, qx, 1.5f + 0.5f * (k % 2 == 0 ? go : -go), qz, 0.03f, 0.03f, alpha(WHITE, out), alpha(WHITE, out));
            glint(m, x, 1.5f, z, 0.5f + 0.2f * sin(t * 0.5f + k), t * 0.1f, out);
        }
        for (int w = 0; w < 2; w++) { float o = clamp((t - 4 - w * 10) / 24); if (o > 0 && o < 1) { ring(m, 0.12f, r * ease(o), 0.12f * (1 - o) + 0.03f, CUT, 1 - o * o); flat(m, 0.08f, Math.max(0, r * ease(o) - 1.6f), r * ease(o), AQUA, 0.22f * (1 - o)); } }
    }
    /** Prism Barrier: six tall pointed panes, each edged with its own colour, turn round him; white light strikes one and comes back as a rainbow. */
    private void prism(MagicMesh m, float t, float dur, float out) {
        float up = ease(t / 8), turn = t * 0.025f;
        for (int k = 0; k < 6; k++) {
            float a = turn + k * PI / 3, b = a + PI / 3 - 0.16f, c = cos(a) * 1.55f, s = sin(a) * 1.55f, d = cos(b) * 1.55f, f = sin(b) * 1.55f, mx = (c + d) / 2, mz = (s + f) / 2, top = 2.35f * up + 0.08f * sin(t * 0.1f + k);
            at(0, c, 0.12f, s); at(1, d, 0.12f, f); at(2, d, top, f); at(3, mx, top + 0.45f * up, mz); at(4, c, top, s);
            float see = clamp(1.0f);
            at(0, c, 0.12f, s); at(1, d, 0.12f, f); at(2, d, 1.15f, f); at(3, c, 1.15f, s); pane(m, 4, AQUA, 0.34f * out, t * 0.03f + k * 0.2f); rim(m, 4, 0.04f, alpha(LEAD, out));
            at(0, c, 1.95f * up, s); at(1, d, 1.95f * up, f); at(2, d, top, f); at(3, mx, top + 0.45f * up, mz); at(4, c, top, s); pane(m, 5, spectrum(k), 0.55f * out, t * 0.03f + k * 0.2f); rim(m, 5, 0.04f, alpha(LEAD, out));
            bar(m, c, 1.15f, s, c, 1.95f * up, s, 0.028f, 0.028f, alpha(spectrum(k), out)); bar(m, d, 1.15f, f, d, 1.95f * up, f, 0.028f, 0.028f, alpha(spectrum(k), out));
            bar(m, c * 0.99f, 0.17f, s * 0.99f, d * 0.99f, 0.17f, f * 0.99f, 0.05f, 0.05f, alpha(spectrum(k), out));
            bar(m, c * 0.9f + d * 0.1f, 0.3f, s * 0.9f + f * 0.1f, c * 0.45f + d * 0.55f, 1.05f, s * 0.45f + f * 0.55f, 0.03f, 0.03f, alpha(WHITE, out * see));
        }
        float cyc = frac(t / 26), hit = ((int) (t / 26)) * 2.2f + 0.5f, hx = cos(hit), hz = sin(hit);
        if (t > 8) {
            float go = ease(cyc / 0.35f), fade = (1 - smooth((cyc - 0.6f) / 0.4f)) * out;
            float sx = cos(hit - 0.5f) * 5, sz = sin(hit - 0.5f) * 5, ex = hx * 1.6f, ez = hz * 1.6f;
            ray(m, sx, 1.4f, sz, sx + (ex - sx) * go, 1.4f - 0.5f * go, sz + (ez - sz) * go, 0.03f, 0.09f, alpha(WHITE, fade * 0.6f), alpha(WHITE, fade));
            if (cyc > 0.3f) { float back = ease((cyc - 0.3f) / 0.35f);
                for (int i = 0; i < 6; i++) { float g = hit + 0.25f + 0.13f * i; ray(m, ex, 0.9f, ez, ex + cos(g) * 3.6f * back, 0.9f + 0.28f * i * back, ez + sin(g) * 3.6f * back, 0.04f, 0.13f, alpha(spectrum(i), fade), alpha(spectrum(i), 0.25f * fade)); }
                glint(m, ex, 0.9f, ez, 0.7f, t * 0.2f, fade); }
        }
        ring(m, 0.06f, 1.75f * up, 0.04f, PALE, out);
    }
    /** Glass Shatter: the ground across the whole reach cracks like a pane in one stroke and splinters jump out of the breaks. */
    private void cracked(MagicMesh m, float t, float dur, float r) {
        float open = ease(t / 7), left = 1 - smooth((t / dur - 0.6f) / 0.4f);
        flat(m, 0.03f, 0, r * open, DEEP, 0.16f * left);
        web(m, 0, 0.08f, 0, 1, 0, 0, 0, 0, 1, r, open, 11, 2, 0.15f, left);
        for (int i = 0, n = m.some(28, 14); i < n; i++) {
            float a = i * 2.39996f, q = r * (0.22f + 0.76f * rnd(i, 1)), c = cos(a) * q, s = sin(a) * q, since = t - 6 * q / r - 1, up = since <= 0 ? 0 : sin(PI * clamp(since / 17));
            if (up <= 0.02f) continue;
            float h = (1.0f + 1.8f * rnd(i, 2)) * up;
            blade(m, c, 0.02f, s, c / q * 0.3f * h, h, s / q * 0.3f * h, -s / q * 0.34f, 0, c / q * 0.34f, left, t * 0.06f + i * 0.13f);
        }
        float o = clamp(t / 16); if (o < 1) ring(m, 0.3f + 0.9f * o, r * ease(o), 0.10f * (1 - o) + 0.02f, WHITE, 1 - o * o);
    }
    /** Shard Rain: a roof of glass stands in the sky over the circle, breaks piece by piece and comes down; the ground fills with stuck splinters. */
    private void sky(MagicMesh m, float t, float dur, float r) {
        float born = ease(t / 9), end = clamp((t - dur + 12) / 12), H = 7.5f;
        for (int ring = 0; ring < 3; ring++) {
            int n = ring == 0 ? 6 : ring == 1 ? 12 : 16; float r0 = r * born * ring / 3f, r1 = r * born * (ring + 1) / 3f;
            for (int i = 0; i < n; i++) for (int h = 0; h < (ring == 0 ? 1 : 2); h++) {
                int k = ring * 40 + i * 2 + h; float a = i * TAU / n + ring * 0.2f, b = a + TAU / n, when = 12 + rnd(k, 3) * (dur * 1.5f), since = Math.max(0, t - when), drop = 0.045f * since * since, gone = clamp((drop - H + 1) / 1.5f);
                if (end > 0) { since = end * 12; drop = Math.max(drop, 0.045f * since * since * (0.5f + rnd(k, 5))); gone = Math.max(gone, smooth(end)); }
                if (gone >= 1) continue;
                float y = H + 0.35f * rnd(k, 1) - drop, tip = since * 0.05f * (rnd(k, 4) - 0.5f);
                if (h == 0) { at(0, cos(a) * r0, y - tip, sin(a) * r0); at(1, cos(a) * r1, y, sin(a) * r1); at(2, cos(b) * r1, y + tip, sin(b) * r1); }
                else { at(0, cos(a) * r0, y - tip, sin(a) * r0); at(1, cos(b) * r1, y + tip, sin(b) * r1); at(2, cos(b) * r0, y, sin(b) * r0); }
                pane(m, 3, k % 5 == 0 ? PALE : k % 7 == 0 ? COBALT : AQUA, 0.55f * (1 - gone), t * 0.02f + k * 0.11f); rim(m, 3, 0.04f, alpha(LEAD, 0.85f * (1 - gone)));
                if (k % 3 == 0) bar(m, X[1], Y[1] - 0.02f, Z[1], X[0], Y[0] - 0.02f, Z[0], 0.035f, 0.01f, alpha(WHITE, 1 - gone));
            }
        }
        if (end <= 0) for (int i = 0, n = m.some(26, 12); i < n; i++) {
            float f = frac(t * 0.055f + rnd(i, 7)), a = i * 2.39996f, q = r * (float) Math.sqrt(rnd(i, 8)) * 0.95f, x = cos(a) * q, z = sin(a) * q, y = H * (1 - f * f) + 0.2f, spin = i + t * 0.05f, w = 0.16f;
            if (t < 6 + rnd(i, 9) * 12) continue;
            blade(m, x, y + 1.0f, z, 0, -1.0f, 0, cos(spin) * w, 0, sin(spin) * w, 1, f + i * 0.1f);
            ray(m, x, y + 1.0f, z, x, y + 2.6f, z, 0.04f, 0.004f, alpha(WHITE, 0.6f), alpha(CUT, 0));
        }
        for (int i = 0, n = m.some(24, 10); i < n; i++) {
            float a = i * 2.39996f + 1, q = r * (float) Math.sqrt((i + 0.5f) / n), up = ease((t - 14 - rnd(i, 10) * 40) / 3), h = (0.45f + 0.7f * rnd(i, 11)) * up, lx = (rnd(i, 12) - 0.5f) * 0.7f, lz = (rnd(i, 13) - 0.5f) * 0.7f;
            if (up <= 0) continue;
            blade(m, cos(a) * q, -0.02f, sin(a) * q, lx * h, h, lz * h, 0.14f * cos(a * 3), 0, 0.14f * sin(a * 3), 1 - smooth(end), t * 0.01f + i * 0.2f);
        }
        ring(m, 0.07f, r * born, 0.06f, PALE, 1 - smooth(end));
    }
    /** A curved petal of glass, from its foot outward and up: tinted halves about a bright spine, dark outline. 4 faces a step. */
    private void petal(MagicMesh m, float a, float r0, float reach, float high, float wide, float grow, int tint, float left, float gleam) {
        if (grow <= 0.01f || left < 0.04f) return;
        float c = cos(a), s = sin(a), px = 0, py = 0, pz = 0, pw = 0;
        for (int k = 0; k <= 4; k++) {
            float f = k / 4f, q = r0 + reach * f * f * grow, y = high * (float) Math.sin(f * 1.75f) * grow, w = wide * grow * (k == 0 ? 0.45f : k == 1 ? 0.95f : k == 2 ? 1 : k == 3 ? 0.72f : 0.01f);
            float x = c * q, z = s * q;
            if (k > 0) {
                for (int side = -1; side <= 1; side += 2) {
                    at(0, px, py, pz); at(1, px - s * pw * side, py + 0.18f * pw, pz + c * pw * side); at(2, x - s * w * side, y + 0.18f * w, z + c * w * side); at(3, x, y, z);
                    pane(m, 4, tint, 0.62f * left, gleam - f * 0.5f + side * 0.12f);
                    bar(m, X[1], Y[1], Z[1], X[2], Y[2], Z[2], 0.05f, 0.05f, alpha(LEAD, left));
                }
                bar(m, px, py, pz, x, y, z, 0.05f * (1 - f * 0.6f) + 0.012f, 0.05f * (1 - f) + 0.012f, alpha(WHITE, left));
            }
            px = x; py = y; pz = z; pw = w;
        }
    }
    /** Verre Fleur: three crowns of blade-like glass burst from the earth one after another and open into one great flower. */
    private void flower(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 8) / 8), g0 = ease(t / 6), g1 = ease((t - 8) / 6), g2 = ease((t - 16) / 6), turn = 0.004f * t;
        for (int i = 0; i < 6; i++) petal(m, i * PI / 3 + turn, 0.12f * r, 0.26f * r, 0.90f * r, 0.13f * r, g0, i % 2 == 0 ? PALE : AQUA, left, t * 0.04f + i * 0.17f);
        for (int i = 0; i < 8; i++) petal(m, i * PI / 4 + 0.4f - turn, 0.26f * r, 0.56f * r, 0.62f * r, 0.17f * r, g1, i % 2 == 0 ? AQUA : DEEP, left, t * 0.04f + i * 0.13f);
        for (int i = 0; i < 10; i++) petal(m, i * PI / 5 + 0.15f, 0.42f * r, 0.66f * r, 0.32f * r, 0.17f * r, g2, i % 2 == 0 ? DEEP : AQUA, left, t * 0.04f + i * 0.11f);
        for (int i = 0, n = m.some(20, 10); i < n; i++) {                                                                    // the small spikes between them
            float a = i * TAU / n + 0.27f, c = cos(a), s = sin(a), q = r * (0.6f + 0.35f * rnd(i, 1)), up = ease((t - 4 - 12 * q / r) / 4), h = (0.5f + 0.9f * rnd(i, 2)) * up;
            if (up <= 0) continue;
            blade(m, c * q, -0.03f, s * q, c * 0.35f * h, h, s * 0.35f * h, -s * 0.13f, 0, c * 0.13f, left, t * 0.05f + i * 0.21f);
        }
        float heart = ease((t - 3) / 6);
        for (int i = 0; i < 5; i++) { float a = i * TAU / 5 + 0.1f * t; blade(m, cos(a) * 0.3f, 0, sin(a) * 0.3f, cos(a) * 0.25f, 0.3f * r * heart, sin(a) * 0.25f, -sin(a) * 0.2f, 0, cos(a) * 0.2f, left, i * 0.2f); }
        glint(m, 0, 0.42f * r * heart, 0, 1.2f * heart, t * 0.05f, left); m.light(0, 0.3f * r, 0, 1.2f * heart, SUN, 0.8f * left);
        if (left < 1) chips(m, 0, 1.6f, 0, r, 0.4f, 1 - left, 40, 31, 0);
    }
    /** A great glass flower that floats: two rows of petals looking along n. */
    private void bloom(MagicMesh m, float x, float y, float z, float nx, float nz, float R, float spin, int tint, float left) {
        if (R < 0.05f || left < 0.04f) return;
        float ux = -nz, uz = nx;                                                                                          // across
        for (int ring = 0; ring < 2; ring++) for (int i = 0; i < 6; i++) {
            float a = spin * (ring == 0 ? 1 : -1) + i * PI / 3 + ring * PI / 6, q = R * (ring == 0 ? 1 : 0.6f), c = cos(a), s = sin(a), d = cos(a - 0.52f), e = sin(a - 0.52f), f = cos(a + 0.52f), g = sin(a + 0.52f), o = (ring == 0 ? 0.28f : 0.5f) * R;
            at(0, x, y, z); at(1, x + ux * d * q * 0.80f + nx * o * 0.6f, y + e * q * 0.80f, z + uz * d * q * 0.80f + nz * o * 0.6f); at(2, x + ux * c * q + nx * o, y + s * q, z + uz * c * q + nz * o); at(3, x + ux * f * q * 0.80f + nx * o * 0.6f, y + g * q * 0.80f, z + uz * f * q * 0.80f + nz * o * 0.6f);
            pane(m, 4, ring == 0 ? tint : PALE, 0.80f * left, i * 0.17f + spin); rim(m, 4, 0.028f, alpha(LEAD, left)); bar(m, X[0], Y[0], Z[0], X[2], Y[2], Z[2], 0.028f, 0.01f, alpha(WHITE, left));
        }
        for (int i = 0; i < 6; i++) { float a = i * PI / 3 + spin, b = a + PI / 3, o = 0.55f * R, q = 0.26f * R;
            at(0, x + nx * o, y, z + nz * o); at(1, x + nx * o + ux * cos(a) * q, y + sin(a) * q, z + nz * o + uz * cos(a) * q); at(2, x + nx * o + ux * cos(b) * q, y + sin(b) * q, z + nz * o + uz * cos(b) * q); pane(m, 3, AMBER, 0.95f * left, 0.2f * i); }
        glint(m, x + nx * 0.6f * R, y, z + nz * 0.6f * R, 0.5f * R, spin * 2, left);
    }
    /** A round tower of six panes with a pointed roof. */
    private void tower(MagicMesh m, float x, float z, float R, float H, float grow, float gleam, float left) {
        float h = H * grow; if (h < 0.05f) return;
        for (int k = 0; k < 6; k++) {
            float a = k * PI / 3, b = a + PI / 3, c = cos(a) * R, s = sin(a) * R, d = cos(b) * R, f = sin(b) * R, mx = x + (c + d) / 2, mz = z + (s + f) / 2;
            if ((c + d) * (m.eye(0) - mx) + (s + f) * (m.eye(2) - mz) < 0) continue;
            at(0, x + c, 0, z + s); at(1, x + d, 0, z + f); at(2, x + d, h, z + f); at(3, x + c, h, z + s); pane(m, 4, k % 2 == 0 ? AQUA : DEEP, 0.55f * left, gleam + k * 0.21f); rim(m, 4, 0.05f, alpha(LEAD, left));
            bar(m, x + c, h * 0.55f, z + s, x + d, h * 0.55f, z + f, 0.045f, 0.045f, alpha(LEAD, left));
            if (k % 2 == 0) bar(m, mx - (d - c) * 0.3f, h * 0.62f, mz - (f - s) * 0.3f, mx + (d - c) * 0.2f, h * 0.92f, mz + (f - s) * 0.2f, 0.04f, 0.04f, alpha(WHITE, left));
            at(0, x + c * 1.35f, h, z + s * 1.35f); at(1, x + d * 1.35f, h, z + f * 1.35f); at(2, x, h + 2.2f * grow, z); pane(m, 3, COBALT, 0.82f * left, gleam + k * 0.4f); rim(m, 3, 0.05f, alpha(LEAD, left));
        }
        bar(m, x, h + 2.2f * grow, z, x, h + 3.0f * grow, z, 0.06f, 0.005f, alpha(WHITE, left)); glint(m, x, h + 3.0f * grow, z, 0.45f, gleam * 3, left);
    }
    /** Le Chateau de Verre: a castle of glass round him, towers and battlements with a gate before him, great glass flowers on its walls and floating over them. */
    private void castle(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 9) / 9), grow = ease(t / 14);
        int n = 30;
        for (int i = 0; i < n; i++) {
            float a = (i) * TAU / n, b = a + TAU / n, c = cos(a) * r, s = sin(a) * r, d = cos(b) * r, f = sin(b) * r;
            if (cos(a + PI / n) > 0.93f) continue;                                                                          // the gate
            float h = 3.3f * ease((t - (i % 6)) / 10);
            at(0, c, 0, s); at(1, d, 0, f); at(2, d, h, f); at(3, c, h, s); pane(m, 4, i % 2 == 0 ? AQUA : DEEP, 0.34f * left, t * 0.025f + i * 0.13f);
            bar(m, c, h, s, d, h, f, 0.10f, 0.10f, alpha(LEAD, left)); bar(m, c, h - 0.18f, s, d, h - 0.18f, f, 0.05f, 0.05f, alpha(WHITE, left)); bar(m, c, 0, s, c, h, s, 0.06f, 0.06f, alpha(LEAD, left));
            if (i % 2 == 0) { float mx = c * 0.7f + d * 0.3f, mz = s * 0.7f + f * 0.3f, qx = c * 0.3f + d * 0.7f, qz = s * 0.3f + f * 0.7f;
                at(0, mx, h, mz); at(1, qx, h, qz); at(2, qx, h + 0.7f, qz); at(3, mx, h + 0.7f, mz); pane(m, 4, PALE, 0.7f * left, i * 0.21f); rim(m, 4, 0.045f, alpha(LEAD, left)); }
            if (i % 5 == 2) bloom(m, c * 0.96f, h - 0.25f, s * 0.96f, -cos(a), -sin(a), 0.75f * ease((t - 14) / 10), t * 0.02f + i, i % 10 == 2 ? VIOLET : AQUA, left);
        }
        for (int k = 0; k < 6; k++) {
            float a = k == 0 ? 0.42f : k == 1 ? -0.42f : k == 2 ? 1.45f : k == 3 ? -1.45f : k == 4 ? 2.55f : -2.55f;
            tower(m, cos(a) * r, sin(a) * r, k < 2 ? 0.8f : 0.95f, k < 2 ? 5.0f : 4.6f, ease((t - 2 - k) / 12), t * 0.02f + k * 0.3f, left);
        }
        float c = cos(0.39f) * r, s = sin(0.39f) * r, up = ease((t - 8) / 8);                                              // the arch over the gate
        for (int i = 0; i < 6; i++) { float f = i / 6f, g = (i + 1) / 6f; bar(m, c, 3.4f + 1.5f * sin(PI * f) * up, -s + 2 * s * f, c, 3.4f + 1.5f * sin(PI * g) * up, -s + 2 * s * g, 0.16f, 0.16f, alpha(LEAD, left)); bar(m, c - 0.05f, 3.25f + 1.45f * sin(PI * f) * up, -s + 2 * s * f, c - 0.05f, 3.25f + 1.45f * sin(PI * g) * up, -s + 2 * s * g, 0.07f, 0.07f, alpha(WHITE, left)); }
        bloom(m, c, 5.2f, 0, -1, 0, 0.9f * up, t * 0.03f, RUBY, left);
        for (int k = 0; k < 4; k++) { float a = k * PI / 2 + 0.9f + t * 0.009f, q = r * 0.78f; bloom(m, cos(a) * q, 6.0f + 0.5f * sin(t * 0.06f + k * 1.6f), sin(a) * q, -cos(a), -sin(a), 1.35f * ease((t - 12 - 3 * k) / 10), t * 0.025f + k, k % 2 == 0 ? AQUA : VIOLET, left); }
        ring(m, 0.06f, r * grow, 0.08f, PALE, left);
        if (left < 1) chips(m, 0, 2.5f, 0, r * 1.2f, 0.5f, 1 - left, 40, 41, 0);
    }
    /** Crystal Carapace while it lasts: curved six-sided plates, like a turtle's back in glass, circle him below the eyes. */
    private void plates(MagicMesh m, float t, float dur, float out) {
        float in = ease(t / 10), turn = t * 0.02f;
        for (int row = 0; row < 2; row++) for (int i = 0; i < 6; i++) {
            float a = turn + i * PI / 3 + row * PI / 6, y = 0.45f + 0.62f * row, R = 1.15f - 0.08f * row + 0.8f * (1 - in), c = cos(a), s = sin(a), h = 0.38f;
            float cx = c * (R + 0.16f), cz = s * (R + 0.16f);
            for (int k = 0; k < 6; k++) {
                float g = k * PI / 3 + PI / 6, g2 = g + PI / 3;
                at(0, cx, y, cz); at(1, c * R - s * cos(g) * h, y + sin(g) * h, s * R + c * cos(g) * h); at(2, c * R - s * cos(g2) * h, y + sin(g2) * h, s * R + c * cos(g2) * h);
                pane(m, 3, k % 2 == 0 ? EMERALD : AQUA, 0.55f * out, t * 0.03f + k * 0.17f + i * 0.3f);
                bar(m, X[1], Y[1], Z[1], X[2], Y[2], Z[2], 0.035f, 0.035f, alpha(LEAD, out));
                if (k == 1 || k == 2) bar(m, X[1] * 0.99f, Y[1] - 0.04f, Z[1] * 0.99f, X[2] * 0.99f, Y[2] - 0.04f, Z[2] * 0.99f, 0.018f, 0.018f, alpha(WHITE, out));
            }
        }
        ring(m, 0.05f, 1.45f * in, 0.035f, CUT, out);
    }
    /** Stained Glass Field: eight tall leaded windows in ruby, cobalt, amber and emerald rise round the spot; their colours fall across a rose window on the ground. */
    private void windows(MagicMesh m, float t, float dur, float r) {
        float broke = clamp((t - dur + 9) / 9), left = 1 - smooth(broke);
        for (int i = 0; i < 12; i++) for (int ring = 0; ring < 2; ring++) {                                                  // the rose on the ground
            float a = i * PI / 6 + 0.008f * t, b = a + PI / 6, r0 = r * (ring == 0 ? 0.18f : 0.55f), r1 = r * (ring == 0 ? 0.55f : 0.88f) * ease(t / 9);
            int tint = STAINED[(i + ring * 3) % 6];
            corner(0, cos(a) * r0, 0.05f, sin(a) * r0, alpha(tint, 0.42f * left)); corner(1, cos(a) * r1, 0.05f, sin(a) * r1, alpha(tint, 0.62f * left)); corner(2, cos(b) * r1, 0.05f, sin(b) * r1, alpha(tint, 0.62f * left)); corner(3, cos(b) * r0, 0.05f, sin(b) * r0, alpha(tint, 0.42f * left)); m.face(SOFT, false, Q, C);
            bar(m, cos(a) * r0, 0.07f, sin(a) * r0, cos(a) * r1, 0.07f, sin(a) * r1, 0.045f, 0.045f, alpha(LEAD, left));
            bar(m, cos(a) * r1, 0.07f, sin(a) * r1, cos(b) * r1, 0.07f, sin(b) * r1, 0.055f, 0.055f, alpha(LEAD, left));
        }
        for (int w = 0; w < 8; w++) {
            float a = w * PI / 4 + 0.2f, c = cos(a), s = sin(a), up = ease((t - w * 0.7f) / 7), tx = -s, tz = c, half = r * 0.27f, H = 2.5f * up, top = 4.0f * up;
            if (up <= 0) continue;
            float R = r + 1.6f * ease(broke), x = c * R, z = s * R, drop = -2.4f * broke * broke;
            for (int i = 0; i < 2; i++) for (int j = 0; j < 3; j++) {                                                        // its lights
                float u0 = (i - 1) * half, u1 = i * half, y0 = j * H / 3 + drop, y1 = (j + 1) * H / 3 + drop, spin = broke * (rnd(w * 9 + i + j * 2, 1) - 0.5f) * 2.5f, out2 = broke * (rnd(w + j, 2) - 0.5f) * 1.5f;
                at(0, x + tx * u0 + c * out2, y0, z + tz * u0 + s * out2); at(1, x + tx * u1 + c * out2, y0 + spin * 0.2f, z + tz * u1 + s * out2); at(2, x + tx * u1 + c * (out2 + spin * 0.3f), y1 + spin * 0.2f, z + tz * u1 + s * (out2 + spin * 0.3f)); at(3, x + tx * u0 + c * (out2 + spin * 0.3f), y1, z + tz * u0 + s * (out2 + spin * 0.3f));
                pane(m, 4, STAINED[(w + i + j * 2) % 6], 0.78f * left, t * 0.02f + w * 0.13f + j * 0.2f); rim(m, 4, 0.06f, alpha(LEAD, left));
            }
            for (int k = -1; k <= 1; k += 2) {                                                                               // the pointed head
                at(0, x, H + drop, z); at(1, x + tx * half * k, H + drop, z + tz * half * k); at(2, x + tx * half * 0.72f * k, H + (top - H) * 0.62f + drop, z + tz * half * 0.72f * k); at(3, x, top + drop, z);
                pane(m, 4, STAINED[(w + (k > 0 ? 3 : 4)) % 6], 0.78f * left, t * 0.02f + k * 0.2f); rim(m, 4, 0.06f, alpha(LEAD, left));
                bar(m, x + tx * half * k, drop, z + tz * half * k, x + tx * half * k, H + drop, z + tz * half * k, 0.11f, 0.11f, alpha(LEAD, left));
                bar(m, x + tx * half * k, H + drop, z + tz * half * k, x + tx * half * 0.72f * k, H + (top - H) * 0.62f + drop, z + tz * half * 0.72f * k, 0.11f, 0.11f, alpha(LEAD, left));
                bar(m, x + tx * half * 0.72f * k, H + (top - H) * 0.62f + drop, z + tz * half * 0.72f * k, x, top + drop + 0.1f, z, 0.11f, 0.11f, alpha(LEAD, left));
            }
            glint(m, x, H + (top - H) * 0.35f + drop, z, 0.35f * (0.6f + 0.4f * sin(t * 0.25f + w)), 0, left);
            if (w % 2 == 0 && broke <= 0) {                                                                                   // the light it throws down toward the middle
                int tint = STAINED[w % 6]; float pulse = 0.6f + 0.4f * sin(t * 0.18f + w);
                corner(0, x - tx * half * 0.4f, H, z - tz * half * 0.4f, alpha(tint, 0.40f * pulse * up)); corner(1, x + tx * half * 0.4f, H, z + tz * half * 0.4f, alpha(tint, 0.40f * pulse * up)); corner(2, c * r * 0.3f + tx * half * 0.8f, 0.1f, s * r * 0.3f + tz * half * 0.8f, alpha(tint, 0)); corner(3, c * r * 0.3f - tx * half * 0.8f, 0.1f, s * r * 0.3f - tz * half * 0.8f, alpha(tint, 0)); m.face(SOFT, false, Q, C);
            }
        }
        if (broke > 0) chips(m, 0, 2, 0, r * 1.2f, 0.35f, broke, 36, 47, 0);
    }
}
