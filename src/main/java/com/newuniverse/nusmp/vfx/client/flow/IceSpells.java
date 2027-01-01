package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Ice Magic: masses of thin jagged splinters that all lean the way the blow went, cold light in their heart, a white-out of driven frost round them. */
final class IceSpells extends MagicArt {
    private static final String[] PAGES = {"heavenly_ice_fang", "endless_ice_fangs", "cage_of_infinite_hail", "ice_funeral", "ice_prison", "frost_lance", "frost_ball", "ice_needle", "ice_slicer", "icicle_bridge", "jotunns_ice_floe", "frozen_ground", "blizzard_crown", "dissolve", "crystal_ice_shield", "ultimate_ice"};
    private static final int SNOW = 0xFFFFFFFF, PALE = 0xFFD2EEFB, ICE_ = 0xFF8FD0F2, COLD = 0xFF3E93D2, DEEP = 0xFF0F4FA0, NIGHT = 0xFF061A3E, HEART = 0xFF38B8FF, EARTH = 0xFF4A3524, TURF = 0xFF4C7A34, KIT = picture("magic_kit_ice");
    private static final float[] RING = {0, 0.55f, 0.88f};
    private static final float[][] BODY = {{0, 1.78f, 0.27f, 0.27f}, {0, 1.12f, 0.27f, 0.40f}, {-0.42f, 1.22f, 0.13f, 0.38f}, {0.42f, 1.06f, 0.13f, 0.38f}, {-0.14f, 0.40f, 0.13f, 0.36f}, {0.15f, 0.40f, 0.13f, 0.36f}};
    private final float[] lump = new float[8 * 10 * 3];
    private final int[] corner = new int[4];

    @Override String[] pages() { return PAGES; }
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) { if (spell == 0) fang(m, t, r); else if (spell == 2) cage(m, t, dur, r); else if (spell == 3) funeral(m, t, dur, r); else if (spell == 4) prison(m, t, dur, r); else if (spell == 10) floe(m, t, r); else if (spell == 11) ground(m, t, dur, r); else if (spell == 12) crown(m, t, r); else if (spell == 13) thaw(m, t, r); else if (spell == 14) shield(m, t, dur, r); else if (spell == 15) coffin(m, t, dur, r); else return false; return true; }
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) { switch (spell) { case 1 -> endless(m, t, len); case 5 -> lance(m, t, len); case 6 -> ball(m, t, len); case 7 -> needles(m, t, len); case 8 -> slicer(m, t, len); case 9 -> bridge(m, t, len); default -> { return false; } } return true; }

    /** The ticks of the blows in the films the owner approved; the prison breaks and the coffin is beaten open at their ends. */
    @Override float blow(int spell, float dur) { return spell == 4 ? dur - 14 : BLOW[spell]; }
    private static final float[] BLOW = {2.4f, 9, 11, 6, 0, 8, 9, 6.5f, 10, 9, 10, 2, 4, -1, 3, 34};

    // ---------------------------------------------------------------- the splinter

    /**
     * One splinter from x, y, z along dx, dy, dz: four hard faces, a chipped point. {@code out} 0..1 how far it has shot out. After {@code brk} it snaps in two, which fly and fall on {@code g}.
     */
    private void splinter(MagicMesh m, float t, float x, float y, float z, float dx, float dy, float dz, float len, float wide, float out, float brk, float g, int id) {
        if (out <= 0.01f) return; float l = (float) Math.sqrt(dx * dx + dy * dy + dz * dz); dx /= l; dy /= l; dz /= l; float b = t - brk - 1.5f * rnd(id, 1);
        if (b <= 0) { piece(m, x, y, z, dx, dy, dz, len * out, wide * Math.min(1, 0.4f + out), 0, 1, 0, 0, id, g); return; }
        float cut = 0.40f + 0.2f * rnd(id, 2);
        for (int s = 0; s < 2; s++) {
            float mid = len * (s == 0 ? cut / 2 : (cut + 1) / 2), cx = x + dx * mid, cy = y + dy * mid, cz = z + dz * mid, v = (s == 0 ? 0.05f : 0.16f) + 0.12f * rnd(id + s, 3), up = s == 0 ? 0.02f : 0.12f + 0.2f * rnd(id, 4), low = g + 0.12f + wide * 0.4f, high = Math.max(0, cy - low), land = (up + (float) Math.sqrt(up * up + 0.18f * high)) / 0.09f, fly = Math.min(b, land), away = 6.2832f * rnd(id + s * 7, 5);
            float small = 1 - smooth((b - land - 1) / 6); if (small <= 0.02f) continue;
            float ox = dx * v, oz = dz * v, drop = 0.045f; if (id >= 1040) { float q = (float) Math.sqrt(x * x + z * z) + 0.01f, far = 0.10f * len * (0.5f + 0.9f * rnd(id + s, 8)); ox = x / q * far; oz = z / q * far; drop = 0.09f; land = (up + (float) Math.sqrt(up * up + 0.36f * high)) / 0.18f; fly = Math.min(b, land); small = 1 - smooth((b - land - 1) / 6); if (small <= 0.02f) continue; }   // the coffin's great blocks are thrown out from the middle and fall like stone
            float X = x + (ox + cos(away) * 0.07f) * fly, Y = y + up * fly - drop * fly * fly, Z = z + (oz + sin(away) * 0.07f) * fly; small *= debris(m, X + dx * mid, Y + dy * mid, Z + dz * mid); if (small <= 0.02f) continue;
            piece(m, X, Y, Z, dx, dy, dz, len, wide * small, s == 0 ? 0 : cut, s == 0 ? cut : 1, fly * (0.05f + 0.10f * rnd(id + s, 6)) * (rnd(id, 7) > 0.5f ? 1 : -1), away, id, g);
        }
    }

    /** Part f0..f1 of a splinter, turned by {@code roll} about its own middle. */
    private void piece(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float len, float wide, float f0, float f1, float roll, float about, int id, float g) {
        float h = (float) Math.sqrt(dx * dx + dz * dz), sx, sy, sz; if (h < 0.05f) { sx = 1; sy = 0; sz = 0; } else { sx = -dz / h; sy = 0; sz = dx / h; }
        float wx = sy * dz - sz * dy, wy = sz * dx - sx * dz, wz = sx * dy - sy * dx, mid = len * (f0 + f1) / 2, cr = cos(roll), sr = sin(roll), ax = cos(about), az = sin(about), spin = 6.2832f * rnd(id, 10); int rows = f0 == 0 && f1 == 1 ? 3 : 2;
        for (int j = 0; j < rows; j++) for (int k = 0; k < 4; k++) {
            float tip = 0.80f + 0.20f * rnd(id * 5 + k, 11), f = rows == 3 ? (j == 0 ? 0 : j == 1 ? 0.30f + 0.22f * rnd(id * 5 + k, 12) : tip) : j == 0 ? f0 + (f0 > 0 ? 0.08f * (rnd(id + k, 13) - 0.5f) : 0) : f1 == 1 ? tip : f1 + 0.08f * (rnd(id + k, 13) - 0.5f);
            float a = spin + 1.5708f * k + 0.7f * (rnd(id * 5 + k, 14) - 0.5f), rr = wide * (0.75f + 0.5f * rnd(id * 5 + k, 15)) * (f < 0.40f ? mix(0.92f, 1, f / 0.40f) : mix(1, 0.05f, (f - 0.40f) / 0.60f)), p = cos(a) * rr, w = sin(a) * rr * 0.62f, along = len * f - mid;
            float px = dx * along + sx * p + wx * w, py = dy * along + sy * p + wy * w, pz = dz * along + sz * p + wz * w;
            if (roll != 0) { float d = ax * px + az * pz, ux = -az * py, uy = az * px - ax * pz, uz = ax * py; px = px * cr + ux * sr + ax * d * (1 - cr); py = py * cr + uy * sr; pz = pz * cr + uz * sr + az * d * (1 - cr); }
            int o = (j * 4 + k) * 3; if (o < 36) store(o, x + dx * mid + px, Math.max(g + 0.01f, y + dy * mid + py), z + dz * mid + pz);
        }
        boolean great = len > 3.6f; float u0 = great ? 0.5f + 0.125f * (id % 3) : (id % 4) / 16f, du = great ? 0.125f : 1 / 16f, v0 = great ? 0 : 0.5f * (id / 4 % 2), dv = great ? 1 : 0.5f;
        for (int j = 0; j < rows - 1; j++) for (int k = 0; k < 4; k++) {
            int a = (j * 4 + k) * 3, b = (j * 4 + (k + 1) % 4) * 3, c = a + 12, d = b + 12; float e1 = p(b) - p(a), e2 = p(b + 1) - p(a + 1), e3 = p(b + 2) - p(a + 2), i1 = p(c) - p(a), i2 = p(c + 1) - p(a + 1), i3 = p(c + 2) - p(a + 2);
            float nx = e2 * i3 - e3 * i2, ny = e3 * i1 - e1 * i3, nz = e1 * i2 - e2 * i1, nl = (float) Math.sqrt(nx * nx + ny * ny + nz * nz) + 1e-6f; float mx = (p(a) + p(d)) / 2 - (x + dx * mid), my = (p(a + 1) + p(d + 1)) / 2 - (y + dy * mid), mz = (p(a + 2) + p(d + 2)) / 2 - (z + dz * mid); if (nx * mx + ny * my + nz * mz < 0) nl = -nl;
            float sun = clamp(0.52f + (-0.50f * nx + 0.45f * ny - 0.42f * nz) / nl); int tint = sun < 0.45f ? blend(0xFF1F4F92, 0xFF6FAEDC, sun / 0.45f) : blend(0xFF6FAEDC, SNOW, smooth((sun - 0.45f) / 0.35f)), low = blend(tint, 0xFF3FA6E6, 0.45f), top = j == rows - 2 && f1 == 1 ? blend(tint, 0xFFC4E8F8, 0.75f) : tint;
            float fa = rows == 3 ? (j == 0 ? 0 : 0.42f) : f0, fb = rows == 3 ? (j == 0 ? 0.42f : 1) : f1, va = v0 + dv * (0.995f - 0.99f * fa), vb = v0 + dv * (0.995f - 0.99f * fb), ua = u0 + du * (k % 2 == 0 ? 0.01f : 0.99f), ub = u0 + du * (k % 2 == 0 ? 0.99f : 0.01f);
            m.node(p(a), p(a + 1), p(a + 2), ua, va, j == 0 ? low : tint); m.node(p(b), p(b + 1), p(b + 2), ub, va, j == 0 ? low : tint); m.node(p(c), p(c + 1), p(c + 2), ua, vb, top); m.node(p(d), p(d + 1), p(d + 2), ub, vb, top); m.net(KIT, false, 2);
        }
    }
    private final float[] at = new float[36];
    private void store(int o, float x, float y, float z) { at[o] = x; at[o + 1] = y; at[o + 2] = z; }
    private float p(int i) { return at[i]; }

    // ---------------------------------------------------------------- frost on the ground, driven frost, snow

    /** The ground freezes in plates with a ragged white edge; clods fly. */
    private void freeze(MagicMesh m, float t, float x, float g, float z, float r, float grow, float gone, float stretch, int clods) {
        if (grow <= 0.02f || gone <= 0.02f) return; int sides = 34;
        for (int j = 0; j < 3; j++) for (int i = 0; i <= sides; i++) { int k = i % sides; float a = 6.2832f * k / sides, far = r * grow * gone * edge(k) * RING[j], px = cos(a) * far * stretch, pz = sin(a) * far; m.node(x + px, g + 0.012f, z + pz, 0.25f + 0.25f * (0.5f + 0.49f * tri(px * 0.13f)), 0.5f + 0.5f * (0.5f + 0.49f * tri(pz * 0.13f)), SNOW); }
        m.net(KIT, false, sides + 1);
        int fine = 72; for (int j = 0; j < 3; j++) for (int i = 0; i <= fine; i++) { int k = i % fine; float a = 6.2832f * k / fine, w = k * sides / (float) fine, e = mix(edge((int) w), edge(((int) w + 1) % sides), frac(w)), far = r * grow * gone * e * (j == 0 ? 0.62f + 0.18f * rnd(k, 43) : j == 1 ? 0.90f : 0.98f + 0.26f * rnd(k, 42) * rnd(k, 44)); m.node(x + cos(a) * far * stretch, g + (j == 1 ? 0.06f : 0.02f), z + sin(a) * far, 0.88f + 0.115f * frac(k * 0.37f), 0.1f + 0.2f * j + 0.3f * frac(k * 0.21f), j == 2 ? PALE : SNOW); }
        m.net(KIT, false, fine + 1);
        for (int i = 0, c = m.some(34, 16); i < c; i++) { float a = 6.2832f * (i + rnd(i, 45)) / c, far = r * grow * gone * 0.74f, l = r * 0.22f * grow * gone + r * 0.26f * rnd(i, 47) * grow * gone; for (int j = 0; j < 2; j++) for (int k = -1; k <= 1; k += 2) m.node(x + (cos(a) * (far + l * j) - sin(a) * k * (1 - j) * 0.022f * r) * stretch, g + 0.024f, z + sin(a) * (far + l * j) + cos(a) * k * (1 - j) * 0.022f * r, 0.93f, 0.5f, SNOW); m.net(KIT, false, 2); }
        for (int i = 0; i < clods; i++) {
            float a = 6.2832f * rnd(i + (int) (x * 7), 50), v = 0.10f + 0.24f * rnd(i, 51), up = 0.26f + 0.36f * rnd(i, 52), s = 0.05f + 0.12f * rnd(i, 53), y = Math.max(s * 0.6f, up * t - 0.034f * t * t), fly = Math.min(t, up / 0.034f), from = 0.4f * r, sp = y > s * 0.7f ? t * 0.4f + i : i * 1.3f;
            if (t > 0) cube(m, x + cos(a) * (from + v * fly) * stretch, g + y, z + sin(a) * (from + v * fly), s * gone, sp, i % 3 == 0 ? TURF : i % 3 == 1 ? EARTH : ICE_);
        }
    }
    private static float edge(int k) { return 0.70f + 0.16f * rnd(k, 40) + 0.28f * rnd(k / 3, 41); }
    private static float tri(float x) { return Math.abs(frac(x) * 2 - 1) * 2 - 1; }

    private void cube(MagicMesh m, float x, float y, float z, float s, float turn, int argb) {
        s *= debris(m, x, y, z); if (s < 0.01f) return;
        float a = cos(turn), b = sin(turn), e = cos(turn * 0.7f), g = sin(turn * 0.7f);
        for (int f = 0; f < 6; f++) { int ax = f / 2; float sg = f % 2 == 0 ? 1 : -1; for (int j = 0; j < 4; j++) { float p = j < 2 ? -1 : 1, q = j % 2 == 0 ? -1 : 1, lx = ax == 0 ? sg : p, ly = ax == 1 ? sg : ax == 0 ? p : q, lz = ax == 2 ? sg : q, yy = ly * a - lz * b, zz = ly * b + lz * a, xx = lx * e + zz * g; zz = zz * e - lx * g; m.node(x + s * xx, y + s * yy, z + s * zz, 0.5f, 0.5f, blend(argb, ax == 1 && sg > 0 ? SNOW : NIGHT, ax == 1 ? sg > 0 ? 0.65f : 0.5f : ax == 0 ? 0.08f : 0.3f)); } m.net(SOFT, false, 2); }
    }

    /** Frost thrown outward from a point in a low, fast sheet; {@code k} 0..1 its life; dx leans it. */
    private void blast(MagicMesh m, float k, float x, float g, float z, float r, float high, float dx, int most, int salt) {
        if (k <= 0 || k >= 1) return;
        for (int i = 0, c = m.some(most, most / 2); i < c; i++) { float a = 6.2832f * (i + rnd(i, salt)) / c, e = ease(k * 1.25f) * (0.55f + 0.75f * rnd(i, salt + 1)), y = 0.15f + high * rnd(i, salt + 2) * rnd(i, salt + 3) * ease(k * 1.4f); m.sprite(CLOUD, false, x + (cos(a) * r + dx) * e, g + y, z + sin(a) * r * e, (0.16f + 0.20f * rnd(i, salt + 4)) * Math.min(r, 3.4f) * (0.45f + 0.75f * ease(k)), i * 1.7f + k, alpha(blend(SNOW, ICE_, 0.55f * k), 0.85f * smooth(k * 12) * (1 - k) * (1 - k * 0.5f))); }
        for (int i = 0, c = m.some(most, most / 2); i < c; i++) {                           // splinters of light in the blast: long, thin, gone at once
            float a = 6.2832f * rnd(i, salt + 5), up = 0.15f + 1.1f * rnd(i, salt + 6), e0 = ease(k * 1.7f) * (0.6f + 1.1f * rnd(i, salt + 7)), e1 = e0 * 0.78f - 0.05f; if (e1 <= 0 || k > 0.7f) continue;
            m.point(x + (cos(a) * r + dx) * e1, g + 0.2f + up * r * 0.8f * e1, z + sin(a) * r * e1, 0.004f, alpha(PALE, 0)); m.point(x + (cos(a) * r + dx) * e0, g + 0.2f + up * r * 0.8f * e0 - 1.2f * k * k, z + sin(a) * r * e0, 0.035f * (1 - k), SNOW); m.ribbon(SOFT, false, 0, 0.5f); }
    }

    /** Cold air that pours off the ice and crawls away over the ground, with ragged wisps in the wind. */
    private void vapour(MagicMesh m, float t, float x, float g, float z, float r, float k, int most) {
        if (k <= 0.02f) return;
        for (int i = 0, c = m.some(most, most / 2); i < c; i++) { float f = frac(t / (26 + 10 * rnd(i, 61)) + rnd(i, 62)), a = 6.2832f * (i + rnd(i, 63)) / c, far = r * (0.35f + 0.95f * f); m.sprite(CLOUD, false, x + cos(a) * far + 0.3f * r * f, g + 0.10f * r + 0.05f * r * sin(6 * f + i), z + sin(a) * far, r * (0.16f + 0.17f * f), i * 2.1f + 0.6f * f, alpha(blend(SNOW, PALE, f), 0.62f * k * smooth(f * 5) * (1 - f))); }
        for (int i = 0, c = m.some(most, most / 2); i < c; i++) {                           // driven snow: short dashes, all with the wind
            float f = frac(t / (9 + 7 * rnd(i, 64)) + rnd(i, 65)), px = x + r * (2.6f * f - 1.3f), pz = z + r * 2.0f * (rnd(i, 66) - 0.5f) + 0.25f * r * sin(5 * f + i), py = g + r * (0.1f + 1.5f * rnd(i, 67)) - 0.3f * r * f, d = 0.10f * r * (0.5f + rnd(i, 68)); m.point(px - d, py + d * 0.2f, pz, 0.003f, alpha(SNOW, 0)); m.point(px, py, pz, 0.022f + 0.015f * rnd(i, 69), alpha(SNOW, k * smooth(f * 6) * smooth((1 - f) * 6))); m.ribbon(SOFT, false, 0, 0.5f); }
    }

    /** The cold light in the heart of a mass of ice: shows between the splinters. */
    private void heart(MagicMesh m, float x, float y, float z, float r, float k) { if (k <= 0.02f) return; m.sprite(SOFT, true, x, y, z, r, 0, alpha(HEART, 0.55f * clamp(k))); m.sprite(SOFT, true, x, y - 0.2f * r, z, 0.5f * r, 0, alpha(0xFFBFF2FF, 0.60f * clamp(k))); }

    // ---------------------------------------------------------------- Heavenly Ice Fang: from below, all at once, like a wave that froze while it broke

    private void fang(MagicMesh m, float t, float r) {
        float end = 27, live = 1 - smooth((t - end - 6) / 8), flash = t < 0 ? 0 : (float) Math.exp(-t * 0.22f); int many = m.some(58, 30);
        freeze(m, t, 0, 0, 0, 2.5f * r, ease((t + 1) / 4), live, 1.15f, 18); heart(m, 0.3f * r, 1.3f * r, 0, 3.4f * r, (0.55f + 0.9f * flash) * (1 - smooth((t - end) / 4)));
        for (int i = 0; i < many; i++) {                                                    // it starts low behind and climbs towards the point; every splinter leans the same way
            float f = (float) Math.sqrt((i + 0.5f) / many), back = 1 - f, x = r * (-1.55f + 2.1f * f + 0.25f * (rnd(i, 20) - 0.5f)), z = r * (rnd(i, 21) - 0.5f) * (1.5f + 0.9f * back), mid = (float) Math.exp(-z * z / (0.13f * r * r)), h = r * (0.55f + 0.75f * rnd(i, 19) + 4.9f * f * f * mid * (0.55f + 0.5f * rnd(i, 22)));
            float when = 2.2f * f + 1.0f * rnd(i, 23), out = kick((t - when) / 1.6f); splinter(m, t, x, -0.12f * h, z, 0.62f - 0.20f * f + 0.22f * (rnd(i, 24) - 0.5f), 1, 0.62f * z / r + 0.16f * (rnd(i, 25) - 0.5f), h * 1.12f, r * (0.10f + 0.045f * h / r + 0.05f * rnd(i, 26)), out, end + 2.5f * (1 - f), 0, i);
        }
        for (int i = 0; i < 16; i++) { float a = 6.2832f * (i + 0.7f * rnd(i, 27)) / 16, far = r * (0.95f + 0.75f * rnd(i, 28)), h = r * (0.35f + 0.75f * rnd(i, 29)); splinter(m, t, cos(a) * far, -0.05f, sin(a) * far, cos(a) * 0.9f + 0.4f, 0.75f, sin(a) * 0.9f, h, r * (0.05f + 0.07f * rnd(i, 30)), kick((t - 0.6f - 1.5f * rnd(i, 31)) / 1.5f), end + 3 * rnd(i, 32), 0, i + 60); }
        blast(m, t / 13, 0, 0, 0, 3.0f * r, 2.2f * r, 1.0f * r, 40, 70); blast(m, (t - 2.5f) / 10, 0.7f * r, 0, 0, 1.7f * r, 4.8f * r, 0.6f * r, 22, 80); blast(m, (t - end) / 14, 0.5f * r, 0, 0, 2.7f * r, 5.6f * r, 0.7f * r, 50, 90);
        vapour(m, t, 0, 0, 0, 2.5f * r, smooth((t - 3) / 5) * live, 26);
    }
    /** Shoots out past its length and settles. */
    private static float kick(float f) { f = clamp(f); return f >= 1 ? 1 : ease(f) + 0.10f * sin(3.1416f * f) * f; }

    // ---------------------------------------------------------------- Endless Ice Fangs: a run of splinters tears along the ground, then the air opens round the foe and more of them stab in

    private void endless(MagicMesh m, float t, float len) {
        float g = -1.5f, foe = len - 0.4f, end = 25, live = 1 - smooth((t - end - 7) / 8);
        for (int s = 0; s < 4; s++) { float f = (s + 0.5f) / 4; freeze(m, t - 4.5f * f, 1.2f + (foe - 0.6f) * f, g + 0.002f * s, 0, 1.0f + 0.9f * f, ease((t - 4.5f * f + 1) / 3), live, 1.5f, 4); }
        for (int i = 0, c = m.some(44, 26); i < c; i++) {                                   // the run
            float f = (i + 0.6f * rnd(i, 100)) / c, x = 1.5f + (foe - 1.9f) * f, z = (i % 2 == 0 ? 1 : -1) * (0.05f + (0.35f + 0.65f * f) * rnd(i, 101)), h = (0.8f + 2.1f * f) * (0.45f + 0.9f * rnd(i, 102)); splinter(m, t, x, g - 0.05f, z, 0.95f + 0.4f * (rnd(i, 103) - 0.5f), 1, 0.75f * z, h, 0.08f + 0.09f * h, kick((t - 4.6f * f - 0.6f * rnd(i, 104)) / 1.3f), end + 2 * f, g, i);
        }
        for (int s = 0; s < 4; s++) { float f = (s + 0.5f) / 4; blast(m, (t - 4.6f * f) / 9, 1.5f + (foe - 1.9f) * f, g, 0, 1.0f + 0.6f * f, 0.9f, 0.5f, 9, 110 + 8 * s); }
        float open = ease((t - 5) / 2.6f) * (1 - smooth((t - end - 3) / 3)); freeze(m, t - 6.5f, foe, g + 0.01f, 0, 3.7f, ease((t - 6) / 3), live, 1.2f, 6); maw(m, foe + 1.5f, g + 4.7f, 5.2f, 1.15f, open);
        for (int i = 0, c = 17; i < c; i++) {                                               // one wide tear over the foe; its teeth stab down, the ground bites up against them
            float s = -1 + 2 * (i + 0.5f + 0.5f * (rnd(i, 143) - 0.5f)) / c, z = 4.7f * s, y = g + 4.7f - 0.55f * s * s, big = (i % 2 == 0 ? 1 : 0.42f) * (0.78f + 0.45f * rnd(i, 144)), tx = -1.55f - 0.5f * rnd(i, 145), ty = -3.6f, tz = -1.1f * s, h = 4.4f * (1 - 0.38f * s * s) * big;
            splinter(m, t, foe + 1.75f, y, z, tx, ty, tz, Math.min(h, (y - g) * 1.06f), 0.12f + 0.115f * h, kick((t - 7.6f - 1.6f * Math.abs(s) - 0.5f * rnd(i, 146)) / 1.2f), end + 1.5f * Math.abs(s), g, 60 + i);
        }
        for (int i = 0; i < 12; i++) { float s = -1 + 2 * (i + 0.5f) / 12, h = (i % 2 == 0 ? 2.7f : 1.4f) * (0.75f + 0.4f * rnd(i, 147)) * (1 - 0.25f * s * s); splinter(m, t, foe - 0.9f + 0.9f * s * s + 0.5f * rnd(i, 148), g - 0.05f, 4.0f * s, 0.35f, 1, -0.55f * s, h, 0.09f + 0.10f * h, kick((t - 7.2f - 1.4f * Math.abs(s)) / 1.2f), end + 1.5f * Math.abs(s), g, 90 + i); }
        heart(m, foe, g + 1, 0, 2.6f, smooth((t - 7) / 3) * (1 - smooth((t - end) / 3))); blast(m, (t - 8.5f) / 12, foe, g, 0, 2.1f, 2.4f, 0, 26, 150); blast(m, (t - end) / 13, foe, g, 0, 2.7f, 3.4f, 0, 40, 160); vapour(m, t, foe - 0.8f, g, 0, 2.3f, smooth((t - 7) / 4) * live, 18);
    }

    /** One wide torn mouth in the air, its corners hanging down: deep blue ice inside, paler above, a jagged rim of white frost. */
    private void maw(MagicMesh m, float x, float y, float wide, float high, float open) {
        if (open <= 0.02f) return; int n = 30;
        for (int o = 0; o < 3; o++) { for (int j = 0; j < 2; j++) for (int i = 0; i <= n; i++) {
            float s = -1 + 2f * i / n, e = (float) Math.pow(Math.max(0, 1 - s * s), 0.6f) * high * open, up = e * (0.75f + 0.5f * rnd(i, 140)), dn = -e * (0.75f + 0.5f * rnd(i, 141)), rim = 0.05f + 0.13f * rnd(i + 40 * o, 142), v = o == 0 ? (j == 0 ? dn : up) : o == 1 ? up + (j == 0 ? -0.02f : rim * open) : dn - (j == 0 ? -0.02f : rim * open);
            m.node(x - 0.30f * v - (o == 0 ? 0 : 0.02f), y - 0.55f * s * s + v, wide * s * (0.35f + 0.65f * open), o == 0 ? 0.26f + 0.23f * i / n : 0.5f, o == 0 ? 0.55f + 0.4f * j : 0.5f, o == 0 ? j == 0 ? DEEP : 0xFF7CC0EC : j == 0 ? SNOW : 0xFFBFE6FA); } m.net(o == 0 ? KIT : SOFT, false, n + 1); }
        m.sprite(SOFT, true, x - 0.4f, y - 0.4f, 0, wide * 0.9f * open, 0, 0x30A8DDF6);
    }

    // ---------------------------------------------------------------- Cage of Infinite Hail: the dome of the mod in frosted glass, hail inside

    private void cage(MagicMesh m, float t, float dur, float r) {
        float end = dur - 14, on = smooth((t - 5) / 6) * (1 - smooth((t - end + 2) / 6)), gone = 1 - smooth((t - end - 6) / 8), shut = ease((t - 1) / 11), left = 1 - smooth((t - end) / 4), cy = r * 0.30f, R = r * 1.02f, heat = (t > 11 ? (float) Math.exp(-(t - 11) * 0.35f) : 0) + 0.8f * smooth((t - end + 5) / 5), foot = (float) Math.sqrt(R * R - cy * cy);
        boolean in = m.eye(0) * m.eye(0) + (m.eye(1) - cy) * (m.eye(1) - cy) + m.eye(2) * m.eye(2) < R * R; freeze(m, t, 0, 0, 0, r * 1.22f, ease((t + 0.5f) / 9), gone, 1, 8);
        for (int i = 0, c = m.some(26, 12); i < c; i++) { float a = 6.2832f * rnd(i, 162) + t * 0.018f, far = r * (0.25f + 0.62f * rnd(i, 163)), k = smooth((t - 4 - 5 * rnd(i, 166)) / 7) * left; m.sprite(CLOUD, false, cos(a) * far, r * (0.05f + 0.10f * rnd(i, 164)), sin(a) * far, r * (0.15f + 0.10f * rnd(i, 168)), i * 1.7f, alpha(blend(PALE, SNOW, rnd(i, 169)), 0.55f * k)); }
        for (int i = 0, c = m.some(30, 14); i < c; i++) { float a = 6.2832f * rnd(i, 157) + t * 0.030f, w = (float) Math.sqrt(rnd(i, 158)), far = r * 0.60f * w, k = smooth((t - 9 - 4 * rnd(i, 159)) / 6) * left; m.sprite(CLOUD, false, cos(a) * far, cy + R * (0.80f - 0.22f * w * w), sin(a) * far, r * (0.17f + 0.08f * rnd(i, 160)), i * 2.3f, alpha(blend(COLD, PALE, 0.25f + 0.75f * rnd(i, 161)), 0.75f * k)); }
        for (int i = 0, c = m.some(46, 20); i < c; i++) {                                   // hail: jagged lumps, slanted and fast, bursting where they land
            float time = 7 + 4 * rnd(i, 170), w = (t - 7) / time + rnd(i, 171); int nth = (int) Math.floor(w); float f = w - nth; if (t < 7 || nth == 0 && (t - 7) / time < 1e-3f) continue; int id = i * 31 + nth * 7;
            float a = 6.2832f * rnd(id, 172), far = r * 0.80f * (float) Math.sqrt(rnd(id, 173)), x = cos(a) * far, z = sin(a) * far, s = (0.30f + 0.75f * rnd(id, 174) * rnd(id, 175)) * r / 4 * on, fall = f / 0.55f, high = cy + R * 0.72f * (float) Math.sqrt(Math.max(0.1f, 1 - far * far / (R * R))), sl = 0.22f; if (s < 0.02f) continue;
            if (fall < 1) { float y = high * (1 - fall * fall * 0.5f - fall * 0.5f); piece(m, x - sl * (y + s), y + s, z, sl, -1, 0, s, 0.30f * s, 0, 1, 0, 0, id & 1023, 0); m.point(x - sl * (y + s), y + s, z, 0.05f * r / 4, alpha(SNOW, 0.6f)); m.point(x - sl * (y + s + 1.6f), y + s + 1.6f, z, 0.01f, alpha(PALE, 0)); m.ribbon(SOFT, false, 0, 0.5f); }
            else { float e = (fall - 1) / 0.82f; if (e < 0.8f) m.sprite(CLOUD, false, x, 0.12f + 0.2f * e, z, s * (0.6f + 1.4f * e), id, alpha(SNOW, 0.7f * (1 - e / 0.8f))); for (int j = 0; j < 2; j++) { float b = 6.2832f * rnd(id * 3 + j, 176), v = (0.35f + 0.7f * rnd(id + j, 177)) * e, y = Math.max(0.05f, 1.6f * e * (1 - e) * (0.4f + rnd(id + j, 178))); cube(m, x + cos(b) * v, y, z + sin(b) * v, s * 0.14f * (1 - 0.6f * e), e * 5 + j, SNOW); } }
        }
        Dome.glass(m, cy, R, shut, clamp(heat), left, 0xFF63C1F2, in ? 0x12CDEBFA : 0x38A8DDF6, SNOW);
        for (int i = 0; i < 18 && left > 0; i++) {                                          // ferns of frost creep up over the glass
            float a = 6.2832f * (i + 0.8f * rnd(i, 150)) / 18, g0 = -0.30f + 0.06f * rnd(i, 151), g1 = g0 + (0.30f + 0.55f * rnd(i, 152) * rnd(i, 148)) * smooth((t - 7 - 3 * rnd(i, 153)) / 11), w = 0.55f * (g1 - g0), tip = 1.1f * (rnd(i, 147) - 0.5f) * (g1 - g0); if (g1 - g0 < 0.05f || in && i % 2 == 0) continue;
            for (int j = 0; j <= 4; j++) for (int k = 0; k <= 2; k++) { float e = mix(g0, g1, j / 4f), b = a + tip * j * j / 16f + w * (k - 1) / Math.max(0.3f, cos(e)), rr = R * 1.004f; m.node(cos(b) * cos(e) * rr, Math.max(0.02f, cy + sin(e) * rr), sin(b) * cos(e) * rr, 0.251f + 0.124f * k, 0.495f - 0.49f * j / 4f, SNOW); }
            m.net(KIT, false, 3);
        }
        for (int i = 0; i < 9; i++) { float a = 6.2832f * (i + 0.8f * (rnd(i, 137) - 0.5f)) / 9, big = 0.6f + 0.8f * rnd(i, 138) * rnd(i, 139) * 2; for (int j = 0; j < 4; j++) { int id = i * 4 + j; float b = a + 0.10f * (j - 1.5f) * big, far = foot * (1.03f + 0.10f * rnd(id, 154)), h = r * big * (j == 1 || j == 2 ? 0.34f : 0.17f) * (0.7f + 0.6f * rnd(id, 155)); splinter(m, t, cos(b) * far, -0.05f, sin(b) * far, cos(b) * 0.42f - 0.5f * sin(b), 1, sin(b) * 0.42f + 0.5f * cos(b), h, 0.06f + 0.10f * h, kick((t - 6 - 5 * rnd(i, 153) - 0.4f * j) / 1.8f), end + 2 + 3 * rnd(i, 149), 0, id); } }
        if (t > end) for (int i = 0, c = m.some(64, 26); i < c; i++) {                      // the glass gives way: panes of ice fall in a heap
            float w = t - end - 2 * rnd(i, 140), a = 6.2832f * rnd(i, 141), e = -0.2f + 1.6f * rnd(i, 142), y0 = cy + sin(e) * R; if (w <= 0) continue; float land = (float) Math.sqrt(Math.max(0.1f, y0) / 0.045f), y = Math.max(0.05f, y0 - 0.045f * w * w), far = cos(e) * R * (1 + 0.012f * Math.min(w, land)), s = (0.14f + 0.40f * rnd(i, 143) * rnd(i, 144)) * r / 4 * (1 - smooth((w - land - 1) / 5)), sp = Math.min(w, land) * (0.25f + 0.3f * rnd(i, 145)) + i; if (s < 0.01f) continue;
            float x = cos(a) * far, z = sin(a) * far, ca = cos(sp), sa = sin(sp), cb = cos(sp * 0.6f), sb = sin(sp * 0.6f); for (int k = 0; k < 4; k++) { float p = k == 0 ? -1 : k == 1 ? 0.3f : k == 2 ? -0.1f : 1.1f, u = k == 0 ? -0.4f : k == 1 ? -1.1f : k == 2 ? 1.2f : 0.5f; m.node(x + s * (p * ca - u * sa * cb), Math.max(0.03f, y + s * (p * sa + u * ca * cb)), z + s * u * sb, 0.02f + 0.06f * (k % 2), 0.05f + 0.2f * (k / 2), i % 3 == 0 ? SNOW : i % 3 == 1 ? PALE : ICE_); } m.net(KIT, false, 2);
        }
        blast(m, (t - end) / 14, 0, 0, 0, r * 1.2f, r, 0, 30, 180); vapour(m, t, 0, 0, 0, r * 1.25f, smooth((t - 6) / 6) * gone, 14);
    }

    // ---------------------------------------------------------------- Ice Funeral: rings of splinters burst outward round the caster, each ring later, higher, flatter

    private void funeral(MagicMesh m, float t, float dur, float r) {
        float end = dur - 14, live = 1 - smooth((t - end - 6) / 8); freeze(m, t, 0, 0, 0, r * 1.05f, ease((t + 0.3f) / 7), live, 1, 14);
        for (int ring = 0; ring < 3; ring++) { int c = m.some(22 + 6 * ring, 12); float when = 1.2f + 2.6f * ring;
            for (int i = 0; i < c; i++) { int id = ring * 60 + i; float a = 6.2832f * (i / 3 * 3 + 0.8f * (i % 3) + 1.4f * rnd(id / 3, 201)) / c, far = r * (0.34f + 0.24f * ring + 0.10f * rnd(id, 202)), big = i % 3 == 1 ? 1 : 0.35f + 0.4f * rnd(id, 203), h = r * (0.16f + 0.10f * ring) * big * (0.8f + 0.5f * rnd(id / 3, 208)), lean = 0.75f + 0.45f * ring + 0.5f * rnd(id, 204), tw = 0.5f * (rnd(id, 205) - 0.5f); splinter(m, t, cos(a) * far, -0.06f, sin(a) * far, cos(a + tw) * lean, 1, sin(a + tw) * lean, h * 1.25f, 0.07f + 0.10f * h, kick((t - when - rnd(id, 206)) / 1.4f), end + 1.3f * ring + rnd(id, 207), 0, id); }
            blast(m, (t - when) / 11, 0, 0, 0, r * (0.50f + 0.27f * ring), 1.2f + 0.4f * ring, 0, 22, 210 + 10 * ring); }
        blast(m, (t - end) / 14, 0, 0, 0, r * 1.25f, 3.4f, 0, 40, 245); vapour(m, t, 0, 0, 0, r, smooth((t - 4) / 5) * live, 26);
    }

    // ---------------------------------------------------------------- Ice Prison: splinters slam shut over the foe from all sides; it stands dark in the ice

    private void prison(MagicMesh m, float t, float dur, float r) {
        float end = dur - 14, live = 1 - smooth((t - end - 6) / 8), strain = smooth((t - end + 12) / 11), shake = 0.035f * strain * sin(t * 4.1f), whole = 1 - smooth((t - end) / 2); freeze(m, t, 0, 0, 0, 2.3f * r, ease((t + 0.6f) / 5), live, 1, 12);
        for (int i = 0, c = m.some(40, 24); i < c; i++) {                                   // they lean in, cross over the head and lock
            float a = 6.2832f * frac(i * 0.618f), lay = rnd(i, 220), far = r * (0.62f + 0.60f * lay), h = r * (3.5f - 1.9f * lay) * (0.72f + 0.38f * rnd(i, 221)), in = 0.24f + 0.12f * rnd(i, 222), tw = 0.5f * (rnd(i, 223) - 0.5f); splinter(m, t, cos(a) * far + shake, -0.08f, sin(a) * far - shake, -cos(a + tw) * in, 1, -sin(a + tw) * in, h, r * (0.20f + 0.10f * (1 - lay) + 0.06f * rnd(i, 224)), kick((t - 2.6f * lay) / 1.7f), end + rnd(i, 225), 0, i);
        }
        for (int i = 0; i < 18; i++) { float a = 6.2832f * (i + 0.8f * rnd(i, 226)) / 18, far = r * (1.10f + 0.35f * rnd(i, 227)), h = r * (0.35f + 0.85f * rnd(i, 228) * rnd(i, 229) * 1.6f); splinter(m, t, cos(a) * far, -0.05f, sin(a) * far, cos(a) * 0.85f, 0.8f, sin(a) * 0.85f, h, 0.05f + 0.10f * h, kick((t - 2.5f - 2 * rnd(i, 230)) / 1.6f), end + 2 * rnd(i, 231), 0, i + 60); }
        shadow(m, r, smooth((t - 3) / 5) * whole); heart(m, 0, 1.4f * r, 0, 2.6f * r, (0.45f + 0.9f * strain + 0.8f * (float) Math.exp(-Math.max(0, t) * 0.25f)) * whole);
        blast(m, t / 11, 0, 0, 0, 2.4f * r, 2.0f * r, 0, 30, 232); blast(m, (t - end) / 14, 0, 0, 0, 3.4f * r, 4.0f * r, 0, 60, 240); vapour(m, t, 0, 0, 0, 2.4f * r, smooth((t - 4) / 5) * live, 24);
    }

    /** The one inside: a dark blocky shape, always on the side the viewer looks at. */
    private void shadow(MagicMesh m, float r, float seen) {
        float ex = m.eye(0), ez = m.eye(2), d = (float) Math.sqrt(ex * ex + ez * ez); if (d < 2.4f * r || seen <= 0.02f) return; ex /= d; ez /= d;
        for (float[] b : BODY) { for (int j = 0; j < 4; j++) for (int k = 0; k < 4; k++) { float side = (b[0] * 0.86f + 0.86f * b[2] * (k == 0 ? -1.25f : k == 1 ? -0.95f : k == 2 ? 0.95f : 1.25f)) * r, y = (b[1] + b[3] * (j == 0 ? -1f : j == 1 ? -0.97f : j == 2 ? 0.97f : 1f)) * r, out = 1.5f * r; m.node(ex * out - ez * side, Math.max(0.03f, y), ez * out + ex * side, 0.5f, 0.5f, alpha(0xFF081A34, j % 3 == 0 || k % 3 == 0 ? 0 : 0.52f * seen)); } m.net(SOFT, false, 4); }
    }

    // ---------------------------------------------------------------- the small ones: Frost Lance, Frost Ball, Ice Needle, Ice Slicer

    /** Cold air torn along behind something that flies from x0 to x1 at height y. */
    private void wake(MagicMesh m, float t, float x0, float x1, float y, float z, float r, float k, int most, int salt) {
        if (k <= 0.02f || x1 - x0 < 0.2f) return;
        for (int i = 0, c = m.some(most, most / 2); i < c; i++) { float f = (i + rnd(i, salt)) / c, a = 6.2832f * rnd(i, salt + 1) + 0.25f * t, old = 1 - f, e = r * (0.25f + 0.9f * old); m.sprite(CLOUD, false, mix(x0, x1, f), y + sin(a) * e * 0.7f, z + cos(a) * e, r * (0.35f + 0.55f * old), i * 1.9f + 0.1f * t, alpha(blend(PALE, SNOW, rnd(i, salt + 2)), 0.6f * k * (0.25f + 0.75f * f))); }
        for (int i = 0, c = m.some(most, most / 2); i < c; i++) { float f = rnd(i, salt + 3), a = 6.2832f * rnd(i, salt + 4), e = r * (0.4f + 1.1f * rnd(i, salt + 5)), x = mix(x0, x1, f), l = 0.5f + 0.9f * rnd(i, salt + 6); m.point(x - l, y + sin(a) * e, z + cos(a) * e, 0.004f, alpha(PALE, 0)); m.point(x, y + sin(a) * e * 0.9f, z + cos(a) * e * 0.9f, 0.022f, alpha(SNOW, k)); m.ribbon(SOFT, false, 0, 0.5f); }
    }

    /** A bush of splinters that bursts out of what was struck, away from the blow. */
    private void bush(MagicMesh m, float t, float hit, float x, float y, float z, float r, float end, float g, int many, int id) {
        if (t < hit) return; for (int i = 0; i < many; i++) { float a = 6.2832f * (i + 0.7f * rnd(i + id, 180)) / many, w = 0.10f + 0.62f * rnd(i + id, 181), h = r * (0.55f + 0.85f * rnd(i + id, 182)) * (i % 3 == 0 ? 1.5f : 0.8f); splinter(m, t, x, y + 0.25f * w * sin(a), z + 0.25f * w * cos(a), 1, sin(a) * w + 0.25f, cos(a) * w, h, 0.05f + 0.085f * h, kick((t - hit - 0.6f * rnd(i + id, 183)) / 1.2f), end, g, id + i); }
    }

    /** Ice climbs up what was struck: tight round its feet, ragged and higher in the middle, all of it leaning with the blow. */
    private void climb(MagicMesh m, float t, float hit, float x, float g, float z, float high, float wide, float end, int many, int id) {
        if (t < hit) return; for (int i = 0; i < many; i++) { float a = 2.39996f * i, f = (float) Math.sqrt((i + 0.5f) / many), h = high * (1.1f - 0.75f * f) * (0.65f + 0.6f * rnd(i + id, 390)); splinter(m, t, x + cos(a) * f * wide, g - 0.05f, z + sin(a) * f * wide, 0.30f + 0.5f * f * cos(a), 1, 0.5f * f * sin(a), h, 0.07f + 0.10f * h, kick((t - hit - 1.6f * f) / 1.5f), end + f, g, id + i); }
    }

    private void lance(MagicMesh m, float t, float len) {
        float g = -1.5f, hit = 8, end = 30, fly = clamp((t - 3.5f) / (hit - 3.5f)), grow = ease(t / 3.2f), l = 3.4f, head = mix(1.7f + l * grow, len + 0.5f, fly * fly * 0.5f + fly * 0.5f), aim = 1 - smooth(fly * 2.2f), y = 0.05f - 0.62f * aim, side = 0.95f * aim, held = t < hit ? 0 : 1;
        if (t < end + 1) for (int i = 0; i < 7; i++) { float a = 6.2832f * i / 6, off = i == 0 ? 0 : 0.10f + 0.05f * rnd(i, 184), h = l * (i == 0 ? 1.12f : 0.50f + 0.35f * rnd(i, 185)); splinter(m, t, head - l * grow + (i == 0 ? 0 : 0.5f * rnd(i, 186)), y + sin(a) * off, side + cos(a) * off, 1, i == 0 ? 0 : sin(a) * 0.05f, i == 0 ? 0 : cos(a) * 0.05f, h, i == 0 ? 0.20f : 0.10f, grow, end, g, 200 + i); }
        heart(m, head - 0.8f, y, side, 0.9f, grow * (1 - held)); blast(m, t / 6, 2.4f, y - 0.3f, side, 0.9f, 0.6f, 0.4f, 8, 187); wake(m, t, Math.max(3.5f, head - 7), head - l * 0.6f, y, 0, 0.55f, fly * (1 - smooth((t - hit) / 5)), 26, 188);
        bush(m, t, hit, len - 0.1f, y, 0, 2.35f, end, g, 9, 210); climb(m, t, hit, len, g, 0, 2.3f, 1.3f, end, 24, 640); heart(m, len, y, 0, 2.2f, t < hit ? 0 : (float) Math.exp(-(t - hit) * 0.20f)); blast(m, (t - hit) / 11, len, g + 0.7f, 0, 1.9f, 1.8f, 1.6f, 26, 195); blast(m, (t - end) / 11, len, g + 0.5f, 0, 1.6f, 1.8f, 0.4f, 22, 200);
        freeze(m, t - hit, len + 0.4f, g, 0, 2.2f, ease((t - hit) / 3), 1 - smooth((t - end - 5) / 7), 1.5f, 5);
    }

    private void ball(MagicMesh m, float t, float len) {
        float g = -1.5f, hit = 9, end = 22, fly = clamp((t - 3.5f) / (hit - 3.5f)), x = mix(1.5f, len, fly), y = 0.05f + 0.7f * fly * (1 - fly), grow = ease(t / 3.4f), R = 0.42f * grow;
        if (t < hit) { for (int i = 0; i < 26; i++) { float b = (float) Math.acos(1 - 2 * (i + 0.5f) / 26), a = 2.39996f * i + 0.25f * t, dx = cos(b), dy = sin(b) * sin(a), dz = sin(b) * cos(a), turn = 0.35f * t, qx = dx * cos(turn) - dy * sin(turn), qy = dx * sin(turn) + dy * cos(turn); splinter(m, t, x + qx * R * 0.25f, y + qy * R * 0.25f, dz * R * 0.25f, qx, qy, dz, R * (0.95f + 0.75f * rnd(i, 215)), 0.16f * grow + 0.02f, 1, 99, g, 230 + i); } heart(m, x, y, 0, 1.3f, 1.2f * grow); }
        wake(m, t, Math.max(1.4f, x - 6), x, y, 0, 0.6f, fly * (1 - smooth((t - hit) / 5)), 30, 216);
        freeze(m, t - hit, len, g, 0, 2.7f, ease((t - hit) / 3.5f), 1 - smooth((t - end - 5) / 7), 1, 8); heart(m, len, g + 1.1f, 0, 2.9f, t < hit ? 0 : (float) Math.exp(-(t - hit) * 0.16f));
        for (int i = 0, c = m.some(30, 18); i < c && t >= hit; i++) { float a = 6.2832f * (i + 0.6f * rnd(i, 223)) / c, f = rnd(i, 224), far = 0.35f + 1.9f * f, h = (1.9f - 1.1f * f) * (0.7f + 0.6f * rnd(i, 225)); splinter(m, t, len + cos(a) * far, g - 0.05f, sin(a) * far, cos(a) * (0.5f + 0.8f * f), 1, sin(a) * (0.5f + 0.8f * f), h, 0.07f + 0.09f * h, kick((t - hit - 1.8f * f) / 1.3f), end + 2 * f, g, 260 + i); }
        blast(m, (t - hit) / 14, len, g + 0.2f, 0, 3.1f, 2.6f, 0, 44, 226); blast(m, (t - end) / 12, len, g, 0, 2.3f, 2.2f, 0, 26, 236); vapour(m, t, len, g, 0, 2.2f, smooth((t - hit - 1) / 4) * (1 - smooth((t - end - 4) / 7)), 16);
    }

    private void needles(MagicMesh m, float t, float len) {
        float g = -1.5f, end = 30;
        for (int s = 0; s < 2; s++) {
            float hit = 6.5f + 1.8f * s, sg = s == 0 ? -1 : 1, fly = clamp((t - 2.5f - 1.8f * s) / 4), x = mix(1.4f, len + 0.15f, fly), z = sg * (0.55f * (1 - fly) + 0.13f), y = 0.15f + (0.25f - 0.5f * s) * fly, l = 1.9f, grow = ease((t - 0.8f * s) / 2);
            splinter(m, t, x - l, y, z, 1, 0, -sg * 0.03f, l * 1.1f, 0.075f, grow, end + s, g, 300 + s); splinter(m, t, x - l + 0.3f, y + 0.05f, z + 0.04f, 1, 0.02f, 0, l * 0.6f, 0.045f, grow, end + s, g, 302 + s);
            if (t < hit + 5) { float k = clamp(fly * 4) * (1 - smooth((t - hit) / 5)); m.point(Math.max(1.2f, x - 7), y, z, 0.01f, alpha(PALE, 0)); m.point(x - l * 0.8f, y, z, 0.07f, alpha(SNOW, k)); m.point(x, y, z, 0.02f, alpha(SNOW, k)); m.ribbon(SOFT, false, 0, 0.5f); }
            wake(m, t, Math.max(1.3f, x - 4), x - 0.6f, y, z, 0.24f, clamp(fly * 3) * (1 - smooth((t - hit) / 4)), 14, 240 + 8 * s); bush(m, t, hit, len - 0.1f, y, z, 1.3f, end + s, g, 5, 310 + 10 * s); climb(m, t, hit + 0.5f, len + 0.1f, g, z * 3, 1.25f, 0.6f, end + s, 11, 670 + 12 * s); blast(m, (t - hit) / 8, len, y - 0.3f, z, 0.95f, 0.8f, 0.7f, 14, 256 + 8 * s); heart(m, len, y, z, 1.1f, t < hit ? 0 : (float) Math.exp(-(t - hit) * 0.3f));
        }
        blast(m, (t - end) / 9, len, 0, 0, 0.9f, 0.9f, 0, 12, 272);
    }

    /** One sharp icicle breaks out of the ground beside the caster, tips over and flies flat like a thrown blade; it cuts through and leaves a wall of frost where the cut ran. */
    private void slicer(MagicMesh m, float t, float len) {
        float g = -1.5f, hit = 10, end = 23, up = kick(t / 2.2f), tip = smooth((t - 3.2f) / 2.8f), fly = clamp((t - 5.5f) / (hit - 5.5f)); fly *= fly; float x = mix(1.9f, len + 3.4f, fly), y = mix(g, -0.25f, tip), spin = 9.5f * fly;
        freeze(m, t, 1.9f, g, 1.25f, 1.0f, ease((t + 0.5f) / 2), 1 - smooth((t - 9) / 6), 1, 5); blast(m, t / 9, 1.9f, g, 1.25f, 1.3f, 1.2f, 0, 14, 280);
        if (t < hit + 2) { float a = 1.5708f * (1 - tip) + 0.05f, l = 2.9f; for (int i = 0; i < 4; i++) { float s = i == 0 ? 0 : (i - 2) * 0.16f, h = l * (i == 0 ? 1.1f : 0.62f), c0 = cos(a + spin), s0 = sin(a + spin); if (tip < 1) { c0 = cos(a); s0 = sin(a); } float cx = x, cy = y + (tip < 1 ? 0 : 0.2f); splinter(m, t, cx - (tip < 1 ? 0 : c0 * h * 0.5f), cy + (tip < 1 ? 0.0f : 0), 1.25f * (1 - fly) + s * 0.4f - (tip < 1 ? 0 : s0 * h * 0.5f), c0, tip < 1 ? s0 : 0.04f, tip < 1 ? s * 0.3f : s0, h, i == 0 ? 0.24f : 0.13f, up, 99, g, 330 + i); } heart(m, x, y + 0.3f, 1.25f * (1 - fly), 1.4f, up * (0.5f + 0.5f * tip)); }
        wake(m, t, Math.max(1.9f, x - 6), x, 0.15f, 0, 0.75f, clamp(fly * 4) * (1 - smooth((t - hit) / 5)), 30, 288);
        for (int i = 0, c = 46; i < c; i++) {                                               // the crest: one ragged edge of ice across the way, highest where it cut
            float s = -1 + 2 * (i + 0.6f * rnd(i, 296)) / c, z = 3.4f * s, h = (3.1f * (float) Math.exp(-3.2f * s * s) + 0.55f) * (i % 3 == 0 ? 1.1f : 0.68f) * (0.75f + 0.4f * rnd(i, 297)); splinter(m, t, len + 0.35f + 0.6f * s * s + 0.35f * (rnd(i, 298) - 0.5f), g - 0.05f, z, 0.55f, 1, 0.55f * s, h, 0.07f + 0.075f * h, kick((t - hit + 0.6f - 2.0f * Math.abs(s)) / 1.2f), end + 2 * Math.abs(s), g, 340 + i); }
        heart(m, len + 0.4f, 0, 0, 2.6f, t < hit ? 0 : (float) Math.exp(-(t - hit) * 0.18f)); blast(m, (t - hit) / 12, len + 0.4f, g + 0.9f, 0, 2.6f, 1.5f, 1.6f, 34, 304); blast(m, (t - end) / 12, len + 0.8f, g + 0.6f, 0, 2.4f, 1.8f, 0.4f, 26, 312); freeze(m, t - hit, len + 1, g, 0, 2.4f, ease((t - hit) / 3), 1 - smooth((t - end - 5) / 7), 1.2f, 6);
    }

    // ---------------------------------------------------------------- Icicle Bridge: a jagged beam of ice grows from the hand towards the foe, block after block, and rams him

    private void bridge(MagicMesh m, float t, float len) {
        float g = -1.5f, hit = 9, end = 25, grow = clamp((t - 2) / (hit - 2)), reach = mix(0.8f, len + 0.6f, grow * (0.45f + 0.55f * grow)), live = 1 - smooth((t - end - 6) / 7);
        for (int i = 0, c = m.some(74, 44); i < c; i++) {                                   // the beam: long splinters laid over each other, all with the blow, thicker towards the foe
            float f = (i + 0.5f) / c, x = 1.2f + (len - 1.4f) * f, a = 2.39996f * i, w = (0.16f + 0.42f * f) * (float) Math.sqrt(rnd(i, 320)), h = 1.5f + 1.8f * f * (0.6f + 0.6f * rnd(i, 321)), arch = 0.25f * sin(3.1416f * f); if (x > reach) break;
            splinter(m, t, Math.max(1.1f, x - 0.5f * h), -1.05f + 0.75f * f + arch + sin(a) * w, cos(a) * w, 1, 0.35f * cos(3.1416f * f) * 0.5f + 0.22f * sin(a), 0.22f * cos(a), h, 0.12f + 0.10f * f + 0.05f * rnd(i, 322), kick((reach - x) / 1.5f), end + 4 * f, g, 380 + i); }
        for (int i = 0, c = m.some(26, 14); i < c; i++) { float f = (i + rnd(i, 323)) / c, x = 1.6f + (len - 2) * f, h = 0.5f + 1.0f * rnd(i, 324) * rnd(i, 325) * 1.6f, arch = 0.25f * sin(3.1416f * f); if (x > reach) continue; splinter(m, t, x, -1.05f + 0.75f * f + arch, 0.5f * (rnd(i, 326) - 0.5f), 0.18f, -1, 0.2f * (rnd(i, 327) - 0.5f), h, 0.05f + 0.06f * h, kick((reach - x - 1) / 2), end + 4 * f, g, 460 + i); }   // icicles under it
        for (int s = 0; s < 4; s++) { float f = (s + 0.5f) / 4; freeze(m, (reach - len * f) * 1.2f, len * f + 0.6f, g + 0.002f * s, 0, 0.8f + 0.5f * f, ease((reach - len * f) / 2.5f), live, 1.8f, 2); }
        if (t < hit) { heart(m, reach, -0.3f, 0, 1.6f, 0.9f * clamp((reach - 3) / 4)); blast(m, frac(t / 3), Math.max(2.6f, reach - 0.4f), -0.9f, 0, 1.0f, 0.8f, -0.6f, 12, 330); } wake(m, t, Math.max(1, reach - 6), reach, 0, 0, 0.9f, clamp(grow * 4) * (1 - smooth((t - hit) / 6)), 22, 338);
        bush(m, t, hit - 0.5f, len - 0.4f, -0.1f, 0, 2.6f, end + 4, g, 22, 500); heart(m, len, 0, 0, 3.0f, t < hit ? 0 : (float) Math.exp(-(t - hit) * 0.16f)); blast(m, (t - hit) / 13, len, g + 0.6f, 0, 2.7f, 2.4f, 1.5f, 36, 346); blast(m, (t - end - 3) / 12, len * 0.85f, g, 0, 2.4f, 2.4f, 0, 28, 354); vapour(m, t, len * 0.8f, g, 0, 2.4f, smooth((t - hit) / 4) * live, 16);
    }

    // ---------------------------------------------------------------- Jotunn's Ice Floe: a boulder of ice freezes together over the foe and is smashed down after ten ticks

    /** A lump of ice with hard broken faces, frosted white on top. */
    private void rock(MagicMesh m, float y, float R, float low) {
        int rows = 7, cols = 10; float[] v = lump;
        for (int j = 0; j <= rows; j++) for (int k = 0; k < cols; k++) { float b = 3.1416f * j / rows, a = 6.2832f * (k + (j % 2) * 0.5f) / cols + 0.35f * (rnd(j * 11 + k, 391) - 0.5f), e = R * (j == 0 || j == rows ? 0.86f : 0.80f + 0.34f * rnd(j * 11 + k, 392)); int o = (j * cols + k) * 3; v[o] = sin(b) * cos(a) * e; v[o + 1] = Math.max(low * 0.1f - y, cos(b) * e * 0.92f); v[o + 2] = sin(b) * sin(a) * e; }
        for (int j = 0; j < rows; j++) for (int k = 0; k < cols; k++) {
            int[] c = corner; c[0] = (j * cols + k) * 3; c[1] = (j * cols + (k + 1) % cols) * 3; c[2] = ((j + 1) * cols + k) * 3; c[3] = ((j + 1) * cols + (k + 1) % cols) * 3; float nx = 0, ny = 0, nz = 0; for (int i : c) { nx += v[i]; ny += v[i + 1]; nz += v[i + 2]; }
            float d = (float) Math.sqrt(nx * nx + ny * ny + nz * nz) + 1e-5f, bump = 0.55f * (rnd(j * 13 + k, 393) - 0.5f), sun = clamp(0.48f + bump + (-0.45f * nx + 0.50f * ny - 0.40f * nz) / d); int tint = sun < 0.45f ? blend(0xFF1F4F92, 0xFF6FAEDC, sun / 0.45f) : blend(0xFF6FAEDC, SNOW, smooth((sun - 0.45f) / 0.35f)); float u = 0.25f + 0.20f * rnd(j * 7 + k, 394), w = 0.5f + 0.40f * rnd(j * 5 + k, 395);
            for (int i = 0; i < 4; i++) m.node(v[c[i]], y + v[c[i] + 1], v[c[i] + 2], u + (i % 2) * 0.05f, w + (i / 2) * 0.10f, i < 2 ? blend(tint, SNOW, 0.25f) : tint); m.net(KIT, false, 2); }
    }

    private void floe(MagicMesh m, float t, float r) {
        float hit = 10, end = 26, grow = ease(t / 6), drop = clamp((t - 7) / 3); drop *= drop; float R = 0.50f * r, y = mix(r * 1.85f, R * 0.62f, drop), live = 1 - smooth((t - end - 6) / 8);
        m.sprite(SOFT, false, 0, 0.03f, 0, 0.01f, 0, 0); float dark = grow * (1 - smooth((t - end) / 5));
        for (int j = 0; j < 2; j++) for (int i = 0; i <= 24; i++) { float a = 6.2832f * i / 24; m.node(cos(a) * r * 0.62f * j, 0.02f, sin(a) * r * 0.62f * j, 0.5f, 0.5f, alpha(NIGHT, j == 0 ? 0.55f * dark * (0.4f + 0.6f * drop) : 0)); } m.net(SOFT, false, 25);   // its shadow tells where it comes down
        float brk = end; if (t < end) rock(m, y, R * (0.25f + 0.75f * grow) * 1.12f, 0.10f * r);
        for (int i = 0, c = 26; i < c; i++) {                                               // spikes frozen onto it, few and uneven; when it breaks they and the slabs fly
            float b = (float) Math.acos(1 - 2 * (i + 0.5f) / c), a = 2.39996f * i, dx = sin(b) * cos(a), dy = cos(b), dz = sin(b) * sin(a), h = R * (i % 4 == 0 ? 0.85f : 0.45f) * (0.7f + 0.6f * rnd(i, 360)); splinter(m, t, dx * R * 0.80f, y + dy * R * 0.80f, dz * R * 0.80f, dx + 0.5f * (rnd(i, 361) - 0.5f), dy, dz + 0.5f * (rnd(i, 359) - 0.5f), h, 0.05f * r * (0.8f + 0.7f * rnd(i, 362)), clamp((t - 2.5f - 3 * rnd(i, 363)) / 1.5f), brk, 0, 530 + i); }
        if (t >= end) for (int i = 0, c = m.some(34, 22); i < c; i++) { float b = (float) Math.acos(1 - 2 * (i + 0.5f) / c), a = 2.39996f * i; splinter(m, t, sin(b) * cos(a) * R * 0.3f, y + cos(b) * R * 0.3f, sin(b) * sin(a) * R * 0.3f, sin(b) * cos(a), cos(b), sin(b) * sin(a), R * (0.6f + 0.4f * rnd(i, 358)), R * 0.26f, 1, end - 1.5f, 0, 700 + i); }
        heart(m, 0, y, 0, r * 1.1f, grow * (0.7f + (t < hit ? 0 : 1.2f * (float) Math.exp(-(t - hit) * 0.18f))) * (1 - smooth((t - end) / 3)));
        if (t < hit) for (int i = 0, c = m.some(26, 14); i < c; i++) { float a = 6.2832f * rnd(i, 364) + 0.3f * t, far = r * (0.5f + 0.7f * rnd(i, 365)) * (1.3f - grow * 0.7f), up = y + r * 0.8f * (rnd(i, 366) - 0.5f); m.sprite(CLOUD, false, cos(a) * far, up, sin(a) * far, r * 0.12f * (0.7f + rnd(i, 367)), i, alpha(SNOW, 0.6f * grow * (1 - drop))); m.point(cos(a) * far, up + 0.5f + 3 * drop, sin(a) * far, 0.004f, alpha(SNOW, 0)); m.point(cos(a) * far, up, sin(a) * far, 0.03f, alpha(SNOW, 0.8f * drop + 0.2f)); m.ribbon(SOFT, false, 0, 0.5f); }
        freeze(m, t - hit, 0, 0, 0, r * 1.05f, ease((t - hit) / 3), live, 1, 16);
        for (int i = 0, c = m.some(34, 20); i < c && t >= hit; i++) { float a = 6.2832f * (i + 0.6f * rnd(i, 368)) / c, far = r * (0.52f + 0.30f * rnd(i, 369)), h = r * (0.22f + 0.32f * rnd(i, 370)); splinter(m, t, cos(a) * far, -0.05f, sin(a) * far, cos(a) * 1.1f, 0.8f, sin(a) * 1.1f, h, 0.06f + 0.10f * h, kick((t - hit - 0.8f * rnd(i, 371)) / 1.4f), end + 2 + 2 * rnd(i, 372), 0, 600 + i); }
        blast(m, (t - hit) / 14, 0, 0, 0, r * 1.25f, r * 0.7f, 0, 50, 374); blast(m, (t - end) / 14, 0, 0, 0, r, r * 0.9f, 0, 40, 384); vapour(m, t, 0, 0, 0, r, smooth((t - hit - 1) / 4) * live, 22);
    }

    // ---------------------------------------------------------------- Frozen Ground: the cold runs outward in cracks, blades of ice stand up where it caught, snow drives over it

    private void ground(MagicMesh m, float t, float dur, float r) {
        float end = dur - 14, live = 1 - smooth((t - end - 3) / 9), grow = ease(t / 7); freeze(m, t, 0, 0, 0, r * 1.05f, grow, live, 1, 8);
        for (int i = 0; i < 9 && live > 0.02f; i++) {                                        // cracks, dark blue with a cold glow, always the same path
            float a = 6.2832f * (i + 0.6f * rnd(i, 400)) / 9, x = 0, z = 0; for (int o = 0; o < 2; o++) { x = 0; z = 0; float b = a; for (int j = 0; j <= 7; j++) { float f = j / 7f, k = clamp(grow * 1.2f - f) > 0 ? 1 : 0; m.point(x, 0.035f + 0.004f * o, z, (o == 0 ? 0.10f : 0.035f) * r / 4 * (1.1f - f) * k, alpha(o == 0 ? COLD : NIGHT, live * (o == 0 ? 0.55f : 0.9f))); b = a + 0.9f * (rnd(i * 9 + j, 401) - 0.5f); x += cos(b) * r * 0.125f; z += sin(b) * r * 0.125f; } m.ribbon(SOFT, false, 0, 0.5f); } }
        for (int i = 0, c = m.some(60, 34); i < c; i++) { float a = 2.39996f * i, f = (float) Math.sqrt((i + 0.5f) / c), far = r * f * 0.98f, h = r * (0.09f + 0.24f * rnd(i, 402) * rnd(i, 403)) * (1 + 0.8f * (i % 7 == 0 ? 1 : 0)); splinter(m, t, cos(a) * far, -0.03f, sin(a) * far, 0.55f + 0.4f * cos(a), 1, 0.4f * sin(a), h, 0.05f + 0.09f * h, kick((t - 7 * f - 1.5f * rnd(i, 404)) / 1.5f), end + 5 * rnd(i, 405), 0, 740 + i); }
        blast(m, t / 13, 0, 0, 0, r * 1.05f, r * 0.35f, 0, 34, 406); vapour(m, t, 0, 0, 0, r * 0.95f, smooth((t - 4) / 5) * live, 34);
    }

    // ---------------------------------------------------------------- Blizzard Crown: a ring of blizzard bursts out from the caster and freezes in the air as a crown

    private void crown(MagicMesh m, float t, float r) {
        float end = 24, wave = ease(t / 8), far = r * (0.25f + 0.68f * wave), live = 1 - smooth((t - end - 4) / 8); freeze(m, t, 0, 0, 0, r * 1.02f, ease(t / 7), live, 1, 14);
        for (int i = 0, c = m.some(76, 48); i < c; i++) {                                   // the crown: points in unequal groups, all driven outward
            float a = 6.2832f * (i + 0.7f * rnd(i, 410)) / c, big = 0.45f + 0.75f * Math.abs(sin(a * 3.5f + 0.7f)) * (0.6f + 0.5f * rnd(i, 411)), ring = r * (0.80f + 0.16f * rnd(i, 412)), h = r * 0.42f * big * (i % 2 == 0 ? 1 : 0.6f); splinter(m, t, cos(a) * ring, -0.05f, sin(a) * ring, cos(a) * 0.95f - 0.35f * sin(a), 1, sin(a) * 0.95f + 0.35f * cos(a), h, 0.06f + 0.085f * h, kick((t - 4.2f - 1.3f * rnd(i, 413)) / 1.6f), end + 3 * rnd(i, 414), 0, 810 + i); }
        for (int l = 0; l < 3; l++) for (int i = 0, c = m.some(30, 18); i < c; i++) {       // the storm itself, turning as it goes
            float a = 6.2832f * (i + rnd(i + 40 * l, 415)) / c + 0.22f * t * (1 - 0.15f * l), k = smooth(t / 2) * (1 - smooth((t - 9 - 2 * l) / 9)), e = far * (0.92f + 0.22f * rnd(i + 40 * l, 416)), y = r * (0.06f + 0.13f * l + 0.10f * rnd(i + 40 * l, 417)); if (k <= 0.02f) continue;
            if (l < 2 || i % 2 == 0) m.sprite(CLOUD, false, cos(a) * e, y, sin(a) * e, Math.min(r, 5) * (0.12f + 0.08f * rnd(i, 418)), i + 0.2f * t, alpha(blend(PALE, SNOW, rnd(i, 419)), 0.6f * k));
            for (int j = 0; j < 4; j++) { float b = a - 0.10f * (3 - j), q = e * (0.90f + 0.035f * j); m.point(cos(b) * q, y + r * 0.10f * (rnd(i + 40 * l, 420) - 0.3f), sin(b) * q, 0.035f * j / 3f, alpha(SNOW, k * j / 3f)); } m.ribbon(SOFT, false, 0, 0.5f); }
        blast(m, t / 11, 0, 0, 0, r * 1.15f, r * 0.35f, 0, 40, 421); blast(m, (t - end) / 13, 0, 0, 0, r * 1.05f, r * 0.45f, 0, 40, 431); vapour(m, t, 0, 0, 0, r * 0.8f, smooth((t - 8) / 5) * live, 20);
    }

    // ---------------------------------------------------------------- Dissolve: every piece of ice near the raised hand lets go at once: it sweats, runs down as water and rises as warm mist

    private void thaw(MagicMesh m, float t, float r) {
        float w = ease((t - 6) / 10) * 1.15f;                                               // the warm edge that runs outward
        freeze(m, -1, 0, 0, 0, r * 0.95f, 1, 1 - smooth((t - 9) / 10), 1, 0);
        for (int i = 0, c = m.some(46, 30); i < c; i++) {
            float a = 2.39996f * i, f = (float) Math.sqrt((i + 1.5f) / (c + 1)), far = r * f * 0.92f, h = r * (0.14f + 0.22f * rnd(i, 440)), melt = clamp((w - f) * 2.8f), up = kick((t + 6) / 2); if (far < 1.1f) continue; float left = 1 - smooth(melt);
            if (left > 0.03f) splinter(m, t, cos(a) * far, -0.05f, sin(a) * far, 0.3f * cos(a) + 0.5f * melt * (rnd(i, 441) - 0.5f), 1, 0.3f * sin(a), h * (0.12f + 0.88f * left), (0.06f + 0.10f * h) * (0.6f + 0.4f * left + 0.5f * melt * left), up, 99, 0, 900 + i);
            if (melt > 0) { float k = smooth(melt * 3) * (1 - smooth((t - 24) / 8)); for (int j = 0; j < 3; j++) for (int n = 0; n <= 12; n++) { float b = 6.2832f * n / 12, e = r * 0.115f * (0.85f + 0.16f * sin(2 * b + i) + 0.10f * sin(3 * b + 2.3f * i)) * smooth(melt) * (j == 0 ? 0 : j == 1 ? 0.86f : 1); m.node(cos(a) * far + cos(b) * e, 0.028f, sin(a) * far + sin(b) * e, 0.5f, 0.5f, alpha(j < 2 ? 0xFF2F7FB4 : 0xFFD9F4FF, (j < 2 ? 0.38f : 0.75f) * k)); } m.net(SOFT, false, 13);
                float g0 = clamp((t - 7 - 9 * f) / 12); if (g0 > 0 && g0 < 1) m.sprite(CLOUD, false, cos(a) * far, 0.3f + h * 0.6f + 1.9f * g0, sin(a) * far, r * (0.07f + 0.09f * g0), i + g0, alpha(SNOW, 0.55f * smooth(g0 * 5) * (1 - g0)));
                for (int j = 0; j < 2; j++) { float d = frac((t - 6 - 9 * f) / 6 + rnd(i + j, 443)), y = h * left * (1 - d * d); if (left < 0.05f) break; float x = cos(a) * far + 0.12f * (j - 0.5f), z = sin(a) * far; m.point(x, y + 0.14f, z, 0.004f, 0xFFBFE9FF); m.point(x, y, z, 0.028f, 0xFF9ADBFF); m.ribbon(SOFT, false, 0, 0.5f); } } }
        float k = smooth((t - 4) / 3) * (1 - smooth((t - 18) / 6)); if (k > 0.02f) { float e = r * Math.min(1.05f, w); for (int j = 0; j < 3; j++) for (int i = 0; i <= 40; i++) { float a = 6.2832f * i / 40, q = Math.max(0, e - r * 0.16f * (2 - j) * (0.6f + 0.6f * rnd(i % 40, 444))); m.node(cos(a) * q, 0.05f, sin(a) * q, 0.5f, 0.5f, alpha(0xFFE2FAFF, j == 1 ? 0.65f * k : 0)); } m.net(SOFT, true, 41); }
        m.sprite(SOFT, true, 0.35f, 2.3f, 0.35f, 1.3f, 0, alpha(0xFFFFF1CF, 0.55f * smooth(t / 4) * (1 - smooth((t - 16) / 6))));   // warmth over the hand
    }

    // ---------------------------------------------------------------- Crystal Ice Shield: great slabs slam up round the caster, sink again to a low hedge, and the mod's own glass stays, frosted

    private void shield(MagicMesh m, float t, float dur, float r) {
        float end = dur - 13, cy = r * 0.42f, R = r * 1.02f, shut = ease((t - 3) / 8), left = 1 - smooth((t - end) / 4), heat = (t > 10 ? (float) Math.exp(-(t - 10) * 0.35f) : 0) + 0.8f * smooth((t - end + 5) / 5), foot = (float) Math.sqrt(R * R - cy * cy); boolean in = m.eye(0) * m.eye(0) + (m.eye(1) - cy) * (m.eye(1) - cy) + m.eye(2) * m.eye(2) < R * R;
        freeze(m, t, 0, 0, 0, r * 1.25f, ease((t + 0.5f) / 5), 1 - smooth((t - end - 5) / 7), 1, 8);
        for (int i = 0; i < 10; i++) for (int j = 0; j < 3; j++) { int id = i * 3 + j; float a = 6.2832f * (i + 0.5f * (rnd(i, 450) - 0.5f)) / 10 + 0.13f * (j - 1), h = r * (j == 1 ? 1.05f : 0.62f) * (0.75f + 0.45f * rnd(id, 451)), sink = 0.72f * h * smooth((t - 12) / 7), q = foot * (1.05f + 0.05f * rnd(id, 452)); splinter(m, t, cos(a) * q, -0.05f - sink, sin(a) * q, cos(a) * 0.12f, 1, sin(a) * 0.12f, h, 0.10f * r * (j == 1 ? 1.3f : 0.9f), kick((t - 0.35f * i % 2.4f - 0.3f * j) / 1.7f), end + 2 * rnd(id, 453), 0, 950 + id); }
        Dome.glass(m, cy, R, shut, clamp(heat), left, 0xFF63C1F2, in ? 0x10CDEBFA : 0x38A8DDF6, SNOW);
        for (int i = 0; i < 11 && left > 0; i++) { float a = 6.2832f * (i + 0.8f * rnd(i, 454)) / 11, g0 = -0.35f, g1 = g0 + (0.35f + 0.6f * rnd(i, 455)) * smooth((t - 6 - 3 * rnd(i, 456)) / 9), w = 0.55f * (g1 - g0); if (in) { g1 = Math.min(g1, 0.04f + 0.18f * rnd(i, 460)); w = 0.42f; } if (g1 - g0 < 0.05f) continue; for (int j = 0; j <= 4; j++) for (int k = 0; k <= 2; k++) { float e = mix(g0, g1, j / 4f), b = a + w * (k - 1) / Math.max(0.3f, cos(e)), q = R * 1.005f; m.node(cos(b) * cos(e) * q, Math.max(0.02f, cy + sin(e) * q), sin(b) * cos(e) * q, 0.251f + 0.124f * k, 0.495f - 0.49f * j / 4f, SNOW); } m.net(KIT, false, 3); }
        if (t > end) for (int i = 0, c = m.some(40, 20); i < c; i++) { float b = 1.35f * rnd(i, 457), a = 2.39996f * i, dx = cos(b) * cos(a), dy = sin(b), dz = cos(b) * sin(a); splinter(m, t, dx * R * 0.96f, cy + dy * R * 0.96f, dz * R * 0.96f, -dz + 0.4f * dx, 0.5f, dx + 0.4f * dz, r * (0.22f + 0.22f * rnd(i, 458)), 0.07f * r, 1, end - 1.5f, 0, 990 + i); }
        blast(m, t / 10, 0, 0, 0, r * 1.6f, r * 0.5f, 0, 26, 459); blast(m, (t - end) / 13, 0, 0, 0, r * 1.8f, r * 0.9f, 0, 34, 469); vapour(m, t, 0, 0, 0, r * 1.1f, smooth((t - 6) / 5) * left, 14);
    }

    // ---------------------------------------------------------------- Absolute Zero Coffin: silence, the field turns white, one coffin of ice shuts over everything in it and is beaten open in three blows

    private void coffin(MagicMesh m, float t, float dur, float r) {
        float shutAt = 24, end = shutAt + 34, live = 1 - smooth((t - end - 7) / 10); freeze(m, 0, 0, 0, 0, r * 1.04f, ease(t / 16), live, 1, 0); float hum = smooth(t / 12) * (1 - smooth((t - shutAt) / 3));
        for (int i = 0, c = m.some(40, 20); i < c && t < shutAt + 2; i++) { float a = 6.2832f * rnd(i, 470) + 0.05f * t, f = frac(t / 14 + rnd(i, 471)), q = r * (1.15f - 1.05f * f), y = r * (0.05f + 0.35f * rnd(i, 472) * f); for (int j = 0; j < 4; j++) { float b = a - 0.06f * (3 - j), e = q + r * 0.05f * (3 - j); m.point(cos(b) * e, y, sin(b) * e, 0.05f * j / 3f, alpha(SNOW, hum * j / 3f * smooth(f * 5) * smooth((1 - f) * 4))); } m.ribbon(SOFT, false, 0, 0.5f); }   // all cold is drawn in
        float pulse = 0; for (int n = 0; n < 3; n++) { float d = t - shutAt - 10 - 10 * n; if (d >= 0) pulse += (float) Math.exp(-d * 0.35f); }
        for (int s = 0; s < 3; s++) { int many = s == 0 ? 22 : s == 1 ? 26 : 20; float ring = r * (s == 0 ? 0.30f : s == 1 ? 0.55f : 0.82f), tall = r * (s == 0 ? 0.92f : s == 1 ? 0.52f : 0.24f), breaks = end - 10 * (2 - s) * 1f;   // three rings lean inward to one ridge; each blow bursts one, the outermost first. Right before your eyes they stay low, so that you see your own spell
            if (s == 0) breaks = end; else if (s == 1) breaks = end - 10; else breaks = end - 20;
            for (int i = 0; i < many; i++) { int id = s * 30 + i; float a = 6.2832f * (i + 0.5f * (rnd(id, 473) - 0.5f)) / many, q = ring * (0.9f + 0.2f * rnd(id, 474)), px = cos(a) * q - m.eye(0), pz = sin(a) * q - m.eye(2), h = tall * (0.75f + 0.45f * rnd(id, 475)) * (0.08f + 0.92f * smooth(((float) Math.sqrt(px * px + pz * pz) - 3) / 3.5f)), come = kick((t - shutAt + 5 - 2 * (2 - s) - 1.2f * rnd(id, 476)) / 2.2f), lean = s == 0 ? 0.30f : 0.22f; splinter(m, t, cos(a) * q, -0.06f * r, sin(a) * q, -cos(a) * lean + 0.12f * (rnd(id, 477) - 0.5f), 1, -sin(a) * lean, h, r * (s == 0 ? 0.075f : s == 1 ? 0.055f : 0.032f), come, breaks, 0, 1040 + id); } }
        heart(m, 0, r * 0.35f, 0, r * 0.95f, (0.25f * hum + smooth((t - shutAt + 3) / 4) * (0.45f + 0.8f * pulse)) * (1 - smooth((t - end) / 4)));
        blast(m, (t - shutAt + 1) / 13, 0, 0, 0, r * 0.9f, r * 0.45f, 0, 40, 480); for (int n = 0; n < 3; n++) blast(m, (t - shutAt - 14 - 10 * n) / 12, 0, 0.05f * r, 0, r * (1.15f - 0.12f * n), r * (0.3f + 0.25f * n), 0, 40, 490 + 10 * n); vapour(m, t, 0, 0, 0, r * 0.85f, smooth((t - 10) / 8) * live, 26);
    }
}
