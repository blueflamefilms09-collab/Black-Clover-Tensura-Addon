package com.newuniverse.nusmp.vfx.client.follower;

import com.newuniverse.nusmp.vfx.client.follower.FollowerFxData.Track;

import java.util.Arrays;

/**
 * Turns one baked follower effect at one moment into faces, exactly as the approved pictures were drawn (docs/owner/art/follower_rework/_tool/preview.py, class Fx): same shapes, same light, faces that look away dropped,
 * sorted far to near. Everything happens in the caster's own frame. One shared scratch mesh, no allocation per frame. No Minecraft client class is named, so the tests can run it. Render thread only.
 */
public final class FollowerFxMesh {
    public static final int MAX_QUADS = 512, MAX_HALOS = 64, MARKS = 4;
    private static final float SX = 0.349396f, SY = 0.848533f, SZ = 0.399310f, PI = (float) Math.PI;      // the sun of the pictures: (.35, .85, .40), unit length

    public final float[] pos = new float[MAX_QUADS * 12];
    public final int[] col = new int[MAX_QUADS * 4];
    private final long[] order = new long[MAX_QUADS];
    private int count;
    /** Light spots and light lines: x, y, z, x2, y2, z2, size, strength. */
    public final float[] halo = new float[MAX_HALOS * 8];
    public final int[] haloCol = new int[MAX_HALOS];
    public final boolean[] haloLine = new boolean[MAX_HALOS];
    private int halos;

    private float ex, ey, ez, fade;
    private float[] from, to;
    private float target, rigid, dist, rise;
    private float[] places;
    /** Where each mark really is, in the caster's frame; {@code has} false = nobody there, its shapes are left out. */
    public final float[] foe = new float[MARKS * 3];
    public final boolean[] has = new boolean[MARKS];
    private final float[] v = new float[16];
    private final int[] c = new int[8];
    private final float[] fr = new float[9];
    private boolean gone;

    public int quads() { return count; }
    public int halos() { return halos; }

    public FollowerFxMesh begin(float eyeX, float eyeY, float eyeZ, float fade) {
        ex = eyeX; ey = eyeY; ez = eyeZ;
        this.fade = Math.max(0f, Math.min(1f, fade));
        count = halos = 0;
        from = to = null;
        return this;
    }

    /** Hangs the whole effect elsewhere, as one stiff piece: from the frame it was baked in to the one it has now (both: a point 0-2, right 3-5, up 6-8, forward 9-11). Call it between {@link #begin} and {@link #play}. */
    public FollowerFxMesh hang(float[] from, float[] to) { this.from = from; this.to = to; return this; }

    /** The point at {@code p[i]} from frame {@code a} to frame {@code b}. */
    private static void carry(float[] p, int i, float[] a, float[] b) {
        float x = p[i] - a[0], y = p[i + 1] - a[1], z = p[i + 2] - a[2], r = x * a[3] + y * a[4] + z * a[5], u = x * a[6] + y * a[7] + z * a[8], f = x * a[9] + y * a[10] + z * a[11];
        for (int k = 0; k < 3; k++) p[i + k] = b[k] + r * b[3 + k] + u * b[6 + k] + f * b[9 + k];
    }

    /** {@code dist} = how far the real target is (level), {@code rise} = how much higher it stands. */
    public void play(FollowerFxData d, float time, float dist, float rise) {
        if (time < 0 || time >= d.ticks + 1 || fade <= 0.01f) return;
        target = d.target; rigid = d.rigid; this.dist = dist; this.rise = rise; places = d.places;
        float x = ex, y = ey, z = ez;
        if (to != null) { put(x, y, z); carry(v, 12, to, from); ex = v[12]; ey = v[13]; ez = v[14]; }      // your eye as the baked piece sees it: what looks away and what lies in front stays right
        for (Track t : d.at[(int) time]) shape(t, time - t.start);
        if (to == null) return;
        ex = x; ey = y; ez = z;
        for (int i = 0; i < count * 12; i += 3) carry(pos, i, from, to);
        for (int i = 0; i < halos; i++) { carry(halo, i * 8, from, to); if (haloLine[i]) carry(halo, i * 8 + 3, from, to); }
    }

    /** Far to near: the n-th face to draw. Call {@link #sort} first. */
    public int nth(int n) { return (int) order[count - 1 - n]; }
    public void sort() { Arrays.sort(order, 0, count); }

    private void shape(Track t, float u) {
        int keys = t.key.length, i = keys - 1;
        while (i > 0 && t.key[i] > u) i--;
        int j = Math.min(keys - 1, i + 1);
        float f = j == i ? 0f : (u - t.key[i]) / (t.key[j] - t.key[i]);
        for (int n = 0; n < t.nums; n++) { int a = t.num[n * keys + i]; v[n] = (a + (t.num[n * keys + j] - a) * f) * t.scale; }
        for (int n = 0; n < t.cols; n++) {
            int out = 0;
            for (int s = 0; s < 4; s++) {
                int k = (n * 4 + s) * keys, a = t.col[k + i] & 255;
                float x = a + ((t.col[k + j] & 255) - a) * f;
                out = out << 8 | (int) ((s == 0 ? x * fade : x) + 0.5f);
            }
            c[n] = out;
        }
        gone = false;
        switch (t.kind) {
            case FollowerFxData.FACE -> { corners(4, t.mark); if (t.nums > 12) place(12, t.mark); if (!gone) face(0, t, false); }
            case FollowerFxData.FACE2 -> { corners(4, t.mark); if (!gone) face(0, t, true); }
            case FollowerFxData.PLATE -> { corners(4, t.mark); if (!gone) { if (!front(0)) c[0] = c[1]; face(0, t, true); } }
            case FollowerFxData.BOX -> { arms(t.mark); if (!gone) box(); }
            case FollowerFxData.GEM -> { arms(t.mark); if (!gone) gem(); }
            case FollowerFxData.RING -> { place(0, t.mark); if (!gone) ring(v[3], v[4], v[5], v[6], v[7], t.a, t.b != 0); }
            case FollowerFxData.EYE_RING -> { place(0, t.mark); if (!gone) ring(ex - v[0], ey - v[1], ez - v[2], v[3], v[4], t.a, false); }
            case FollowerFxData.BALL -> { place(0, t.mark); if (!gone) ball(v[0], v[1], v[2], v[3], v[4], v[5], t.b, t.a); }
            case FollowerFxData.RIM -> {
                place(0, t.mark);
                float x = v[0] - ex, y = v[1] - ey, z = v[2] - ez, far = len(x, y, z), r = v[3];
                if (!gone && far > 0.01f) ball(v[0] + x / far * r, v[1] + y / far * r, v[2] + z / far * r, r * (1.05f + r / far), 1f, 1f, 1, t.a);
            }
            case FollowerFxData.GLOW -> { place(0, t.mark); if (!gone) halo(false, v[3], v[4]); }
            case FollowerFxData.LINE -> { place(0, t.mark); place(3, t.mark); if (!gone) halo(true, v[6], v[7]); }
            default -> { }
        }
    }

    // ------------------------------------------------------------------ from the picture's target to the real one
    private void corners(int n, int mark) { for (int i = 0; i < n; i++) place(i * 3, mark); }

    /** A centre and its three half directions: both ends of every direction are placed, so a long bar still ends on the target. */
    private void arms(int mark) {
        if (mark == 0 && target == 0f && rise == 0f) return;
        float x = v[0], y = v[1], z = v[2];
        for (int a = 3; a < 12; a += 3) {
            float dx = v[a], dy = v[a + 1], dz = v[a + 2];
            put(x + dx, y + dy, z + dz); place(12, mark);
            float px = v[12], py = v[13], pz = v[14];
            put(x - dx, y - dy, z - dz); place(12, mark);
            v[a] = (px - v[12]) / 2; v[a + 1] = (py - v[13]) / 2; v[a + 2] = (pz - v[14]) / 2;
        }
        place(0, mark);
    }

    private void put(float x, float y, float z) { v[12] = x; v[13] = y; v[14] = z; }

    /** Moves the point at v[i] from where the picture had it to where it belongs in the world. */
    private void place(int i, int mark) {
        float x = v[i], z = v[i + 2];
        if (mark > 0) {
            int m = mark - 1;
            for (int k = 0; k < places.length / 2; k++) if (Math.abs(x - places[k * 2]) < 0.9f && Math.abs(z - places[k * 2 + 1]) < 0.9f) m = k;      // a thread between two foes ends on each
            if (m >= MARKS || !has[m]) { gone = true; return; }
            float px = places[m * 2], pz = places[m * 2 + 1], l2 = Math.max(0.01f, px * px + pz * pz);
            float w = clamp((x * px + z * pz) / l2 / Math.max(0.3f, 1f - 1.5f / (float) Math.sqrt(l2)));
            v[i] += (foe[m * 3] - px) * w; v[i + 1] += foe[m * 3 + 1] * w; v[i + 2] += (foe[m * 3 + 2] - pz) * w;
            return;
        }
        if (z <= 0f) return;
        if (target > 0f) {
            float room = Math.max(target - rigid, 1.6f);
            v[i + 1] += rise * clamp(z / room);
            v[i + 2] = z + (dist - target) * clamp((z - 1f) / (room - 1f));
        } else if (rise != 0f) v[i + 1] += rise * z / Math.max(1f, dist);
    }

    // ------------------------------------------------------------------ shapes (v = the numbers, c = the colours)
    private boolean front(int p) {
        float ax = v[p + 6] - v[p], ay = v[p + 7] - v[p + 1], az = v[p + 8] - v[p + 2], bx = v[p + 9] - v[p + 3], by = v[p + 10] - v[p + 4], bz = v[p + 11] - v[p + 5];
        float mx = (v[p] + v[p + 3] + v[p + 6] + v[p + 9]) / 4, my = (v[p + 1] + v[p + 4] + v[p + 7] + v[p + 10]) / 4, mz = (v[p + 2] + v[p + 5] + v[p + 8] + v[p + 11]) / 4;
        return (ay * bz - az * by) * (ex - mx) + (az * bx - ax * bz) * (ey - my) + (ax * by - ay * bx) * (ez - mz) > 0f;
    }

    private void face(int p, Track t, boolean both) {
        if (!both && !front(p)) return;
        boolean four = t.cols == 4;
        if (!add(v[p], v[p + 1], v[p + 2], v[p + 3], v[p + 4], v[p + 5], v[p + 6], v[p + 7], v[p + 8], v[p + 9], v[p + 10], v[p + 11], c[0], four ? c[1] : c[0], four ? c[2] : c[0], four ? c[3] : c[0])) return;
        if (t.nums > 12) { float x = v[12] - ex, y = v[13] - ey, z = v[14] - ez; key(Math.max(0f, x * x + y * y + z * z - 0.01f * v[15])); }      // plates that lie on each other keep the order they were given
    }

    private void box() {
        for (int i = 0; i < 3; i++) {
            int n = 3 + i * 3, u = 3 + (i + 1) % 3 * 3, w = 3 + (i + 2) % 3 * 3;
            for (int s = 1; s >= -1; s -= 2) {
                float nx = v[n] * s, ny = v[n + 1] * s, nz = v[n + 2] * s, mx = v[0] + nx, my = v[1] + ny, mz = v[2] + nz;
                if (nx * (ex - mx) + ny * (ey - my) + nz * (ez - mz) <= 0f) continue;
                int k = c[i * 2 + (s > 0 ? 0 : 1)];
                add(mx - v[u] - v[w], my - v[u + 1] - v[w + 1], mz - v[u + 2] - v[w + 2], mx + v[u] - v[w], my + v[u + 1] - v[w + 1], mz + v[u + 2] - v[w + 2],
                        mx + v[u] + v[w], my + v[u + 1] + v[w + 1], mz + v[u + 2] + v[w + 2], mx - v[u] + v[w], my - v[u + 1] + v[w + 1], mz - v[u + 2] + v[w + 2], k, k, k, k);
            }
        }
    }

    /** A double pyramid: centre, half its height, two half widths. The thick part a third of the way up. */
    private void gem() {
        float cx = v[0], cy = v[1], cz = v[2], bx = cx - v[3] / 3, by = cy - v[4] / 3, bz = cz - v[5] / 3;
        for (int s = 0; s < 2; s++) {
            float g = s == 0 ? 1f : -1f, tx = cx + v[3] * g, ty = cy + v[4] * g, tz = cz + v[5] * g;
            for (int k = 0; k < 4; k++) {
                int a = 6 + (k & 1) * 3, b = 6 + (k + 1 & 1) * 3;
                float ga = k < 2 ? 1f : -1f, gb = (k + 1) % 4 < 2 ? 1f : -1f;
                float px = bx + v[a] * ga, py = by + v[a + 1] * ga, pz = bz + v[a + 2] * ga, qx = bx + v[b] * gb, qy = by + v[b + 1] * gb, qz = bz + v[b + 2] * gb;
                float ux = qx - px, uy = qy - py, uz = qz - pz, wx = tx - px, wy = ty - py, wz = tz - pz;
                float nx = uy * wz - uz * wy, ny = uz * wx - ux * wz, nz = ux * wy - uy * wx;
                if (nx * ((px + qx) / 2 - cx) + ny * ((py + qy) / 2 - cy) + nz * ((pz + qz) / 2 - cz) <= 0f) { nx = -nx; ny = -ny; nz = -nz; }
                if (nx * (ex - (px + qx + tx + tx) / 4) + ny * (ey - (py + qy + ty + ty) / 4) + nz * (ez - (pz + qz + tz + tz) / 4) <= 0f) continue;
                int q = c[s * 4 + k];
                add(px, py, pz, qx, qy, qz, tx, ty, tz, tx, ty, tz, q, q, q, q);
            }
        }
    }

    /** fr = n, then two directions square to it. */
    private void frame(float x, float y, float z) {
        float l = Math.max(1e-6f, len(x, y, z));
        x /= l; y /= l; z /= l;
        float ax, ay, az;
        if (Math.abs(y) > 0.95f) { ax = 0; ay = -z; az = y; } else { ax = z; ay = 0; az = -x; }
        l = len(ax, ay, az);
        ax /= l; ay /= l; az /= l;
        fr[0] = x; fr[1] = y; fr[2] = z; fr[3] = ax; fr[4] = ay; fr[5] = az;
        fr[6] = y * az - z * ay; fr[7] = z * ax - x * az; fr[8] = x * ay - y * ax;
    }

    /** A thick closed ring with a square body, round the direction given. */
    public void ring(float nx, float ny, float nz, float r, float thick, int segs, boolean lit) {
        frame(nx, ny, nz);
        float cx = v[0], cy = v[1], cz = v[2], h = thick * 0.70710678f;
        int base = c[0];
        for (int i = 0; i < segs; i++) {
            float a = 2 * PI * i / segs, b = 2 * PI * (i + 1) / segs, m = (a + b) / 2;
            float ax = out(0, a), ay = out(1, a), az = out(2, a), bx = out(0, b), by = out(1, b), bz = out(2, b), mx = out(0, m), my = out(1, m), mz = out(2, m);
            for (int s = 0; s < 4; s++) {
                float qa = s == 0 ? 1 : s == 2 ? -1 : 0, qb = s == 1 ? 1 : s == 3 ? -1 : 0, pa = s == 3 ? 1 : s == 1 ? -1 : 0, pb = s == 0 ? 1 : s == 2 ? -1 : 0;      // cos and sin of this corner of the body and of the next
                float ma = (qa + pa) * 0.70710678f, mb = (qb + pb) * 0.70710678f;
                float n0 = mx * ma + fr[0] * mb, n1 = my * ma + fr[1] * mb, n2 = mz * ma + fr[2] * mb;
                float half = (float) Math.cos(PI / segs), rr = r * half + h * half * ma, hh = h * mb;
                if (n0 * (ex - cx - mx * rr - fr[0] * hh) + n1 * (ey - cy - my * rr - fr[1] * hh) + n2 * (ez - cz - mz * rr - fr[2] * hh) <= 0f) continue;
                int k = lit ? shade(base, 0.46f + 0.54f * Math.max(0f, n0 * SX + n1 * SY + n2 * SZ)) : base;
                float q = r + thick * qa, w = thick * qb, p = r + thick * pa, u = thick * pb;
                add(cx + ax * q + fr[0] * w, cy + ay * q + fr[1] * w, cz + az * q + fr[2] * w, cx + bx * q + fr[0] * w, cy + by * q + fr[1] * w, cz + bz * q + fr[2] * w,
                        cx + bx * p + fr[0] * u, cy + by * p + fr[1] * u, cz + bz * p + fr[2] * u, cx + ax * p + fr[0] * u, cy + ay * p + fr[1] * u, cz + az * p + fr[2] * u, k, k, k, k);
            }
        }
    }

    private float out(int i, float a) { return fr[3 + i] * (float) Math.cos(a) + fr[6 + i] * (float) Math.sin(a); }

    /** A plain ring for an effect that is far away. */
    public void far(float r, float thick, int argb) { v[0] = 0; v[1] = 0.3f; v[2] = 0; c[0] = shade(argb, 1f) & 0xFFFFFF | (int) ((argb >>> 24) * fade) << 24; ring(0, 1, 0, r, thick, 20, true); }

    /** A real ball: rings round the line of sight, so its outline is round from every side. */
    private void ball(float cx, float cy, float cz, float r, float middle, float rim, int rings, int segs) {
        float dx = ex - cx, dy = ey - cy, dz = ez - cz, d = len(dx, dy, dz);
        if (d <= r * 1.02f || r <= 0.01f) return;
        frame(dx, dy, dz);
        float edge = (float) Math.sqrt(1f - r * r / d / d);
        int base = c[0];
        for (int i = 0; i < rings; i++) {
            float t0 = i / (float) rings, t1 = (i + 1) / (float) rings, a0 = bend(edge, t0), a1 = bend(edge, t1), c0 = (float) Math.cos(a0), s0 = (float) Math.sin(a0), c1 = (float) Math.cos(a1), s1 = (float) Math.sin(a1);
            for (int s = 0; s < segs; s++) {
                float b0 = 2 * PI * s / segs, b1 = 2 * PI * (s + 1) / segs, m = (b0 + b1) / 2;
                int k0 = tint(base, c0, s0, m, middle + (rim - middle) * t0 * t0 * t0), k1 = tint(base, c1, s1, m, middle + (rim - middle) * t1 * t1 * t1);
                float x0 = out(0, b0), y0 = out(1, b0), z0 = out(2, b0), x1 = out(0, b1), y1 = out(1, b1), z1 = out(2, b1);
                add(cx + (fr[0] * c0 + x0 * s0) * r, cy + (fr[1] * c0 + y0 * s0) * r, cz + (fr[2] * c0 + z0 * s0) * r, cx + (fr[0] * c0 + x1 * s0) * r, cy + (fr[1] * c0 + y1 * s0) * r, cz + (fr[2] * c0 + z1 * s0) * r,
                        cx + (fr[0] * c1 + x1 * s1) * r, cy + (fr[1] * c1 + y1 * s1) * r, cz + (fr[2] * c1 + z1 * s1) * r, cx + (fr[0] * c1 + x0 * s1) * r, cy + (fr[1] * c1 + y0 * s1) * r, cz + (fr[2] * c1 + z0 * s1) * r, k0, k0, k1, k1);
            }
        }
    }

    private static float bend(float edge, float t) { return (float) Math.asin(Math.min(1f, edge * (float) Math.sin(t * PI / 2))); }

    private int tint(int argb, float ca, float sa, float b, float alpha) {
        float l = Math.max(0f, (fr[0] * ca + out(0, b) * sa) * SX + (fr[1] * ca + out(1, b) * sa) * SY + (fr[2] * ca + out(2, b) * sa) * SZ), shine = Math.max(0f, l - 0.9f) * 5f, w = Math.min(0.9f, shine), k = 0.5f + 0.5f * l;
        int out = (int) ((argb >>> 24) * Math.min(1f, alpha + shine));
        for (int s = 16; s >= 0; s -= 8) { float x = argb >> s & 255; out = out << 8 | (int) ((x + (255 - x) * w) * k); }
        return out;
    }

    private static int shade(int argb, float k) { return argb & 0xFF000000 | (int) ((argb >> 16 & 255) * k) << 16 | (int) ((argb >> 8 & 255) * k) << 8 | (int) ((argb & 255) * k); }

    private void halo(boolean line, float size, float strength) {
        if (halos >= MAX_HALOS) return;
        int k = halos * 8;
        System.arraycopy(v, 0, halo, k, 3);
        if (line) System.arraycopy(v, 3, halo, k + 3, 3);
        halo[k + 6] = size; halo[k + 7] = strength;
        haloCol[halos] = c[0];
        haloLine[halos++] = line;
    }

    private boolean add(float x0, float y0, float z0, float x1, float y1, float z1, float x2, float y2, float z2, float x3, float y3, float z3, int c0, int c1, int c2, int c3) {
        if (count >= MAX_QUADS) return false;
        int k = count * 12, q = count * 4;
        pos[k] = x0; pos[k + 1] = y0; pos[k + 2] = z0; pos[k + 3] = x1; pos[k + 4] = y1; pos[k + 5] = z1; pos[k + 6] = x2; pos[k + 7] = y2; pos[k + 8] = z2; pos[k + 9] = x3; pos[k + 10] = y3; pos[k + 11] = z3;
        col[q] = c0; col[q + 1] = c1; col[q + 2] = c2; col[q + 3] = c3;
        float x = (x0 + x1 + x2 + x3) / 4 - ex, y = (y0 + y1 + y2 + y3) / 4 - ey, z = (z0 + z1 + z2 + z3) / 4 - ez;
        count++;
        key(x * x + y * y + z * z);
        return true;
    }

    private void key(float dist) { order[count - 1] = (long) Float.floatToIntBits(dist) << 32 | count - 1; }

    private static float clamp(float x) { return Math.max(0f, Math.min(1f, x)); }
    private static float len(float x, float y, float z) { return (float) Math.sqrt(x * x + y * y + z * z); }
}
