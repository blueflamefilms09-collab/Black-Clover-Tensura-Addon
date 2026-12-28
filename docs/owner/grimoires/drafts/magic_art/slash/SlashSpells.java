package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;
import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Slash Magic: saw-toothed blades of green mana (dark back, bright teeth, a white-hot line), torn cuts that stay open in the air, square chips of mana. One drawing for each spell. */
final class SlashSpells extends MagicArt {
    private static final String[] PAGES = {"slash_wave", "forearm_blades", "ripper_dash", "death_scythe", "lunatic_slash", "adaptive_edge", "rending_cut", "cross_slash", "razor_flurry", "edge_guard",
        "crescent_salvo", "severing_line", "blade_cyclone", "hamstring_cut", "parrying_blades", "final_slash", "reaper_field"};
    private static final int DEEP = 0xFF052412, DARK = 0xFF0B5228, GLASS = 0xFF17A348, GREEN = 0xFF48FF7A, PALE = 0xFFC8FFD6, WHITE = 0xFFFFFFFF;
    private static final int KIT = NAMES.length - 1;
    private static final PaintFigure SCYTHE = new PaintFigure("slash_scythe", KIT);
    private static final int SCYTHE_HEAD = 1;

    @Override String[] pages() { return PAGES; }
    private static float len3(float x, float y, float z) { return (float) Math.sqrt(x * x + y * y + z * z); }

    // ------------------------------------------------------------------ the parts every spell is cut from
    /** A saw-toothed crescent round x y z: u is the way it cuts, v the way it spans (both unit); r the radius of its edge, open half its angle, w its widest. Teeth lean back toward the tips. */
    private static void fang(MagicMesh m, float x, float y, float z, float ux, float uy, float uz, float vx, float vy, float vz, float r, float open, float w, int teeth, float left) {
        if (left < 0.04f || r < 0.05f) return;
        float nx = uy * vz - uz * vy, ny = uz * vx - ux * vz, nz = ux * vy - uy * vx;
        int n = Math.min(30, m.some(teeth, Math.min(teeth, 4)) * 2);
        for (int side = -1; side < 2; side += 2) {
            for (int i = 0; i <= n; i++) {
                float f = 2f * i / n - 1; boolean tip = (i & 1) == 1;
                float k = (float) Math.pow(Math.max(0, cos(f * PI / 2)), 0.65f);
                for (int j = 0; j < 3; j++) {
                    float a = open * f + (j == 0 && tip ? Math.copySign(open * 1.1f / n, f) : 0);
                    float q = j == 0 ? r + (tip ? 0.55f * w * k : 0) : j == 1 ? r - 0.34f * w * k : r - w * k, up = j == 1 ? side * 0.17f * w * k : 0;
                    int col = j == 0 ? tip ? PALE : GREEN : j == 1 ? side > 0 ? GLASS : DARK : DEEP;
                    float c = cos(a) * q, s = sin(a) * q;
                    m.node(x + ux * c + vx * s + nx * up, y + uy * c + vy * s + ny * up, z + uz * c + vz * s + nz * up, 0.4f, 0.4f, alpha(col, left));
                }
            }
            m.net(MOON, false, 3);
        }
        int e = m.some(14, 6);
        for (int o = 0; o < 2; o++) {
            for (int i = 0; i <= e; i++) {
                float f = 2f * i / e - 1, k = Math.max(0, cos(f * PI / 2)), q = o == 0 ? r - 0.05f * w : r + 0.1f * w, c = cos(open * f) * q, s = sin(open * f) * q;
                m.point(x + ux * c + vx * s, y + uy * c + vy * s, z + uz * c + vz * s, (o == 0 ? 0.11f : 0.75f) * w * k + 0.004f, alpha(o == 0 ? WHITE : GREEN, left * (o == 0 ? 0.95f : 0.28f)));
            }
            m.ribbon(o == 0 ? RIBBON : SOFT, false, 0, 0.5f);
        }
    }

    /**
     * A thrown crescent at x y z of the way: it spans along (0, vy, vz) and its face is leaned {@code tilt} out of the flight, so that it reads as a crescent both from behind and from the side.
     * {@code wake} how far its two points trail behind it.
     */
    private static void thrown(MagicMesh m, float x, float y, float z, float vy, float vz, float tilt, float r, float open, float wide, int teeth, float wake, float left) {
        float c = cos(tilt), sn = sin(tilt), wy = vz * sn, wz = -vy * sn, k = r * 0.38f;
        fang(m, x - c * k, y - wy * k, z - wz * k, c, wy, wz, 0, vy, vz, r, open, wide, teeth, left);
        if (wake <= 0.2f) return;
        float along = r * cos(open) - k, side = r * sin(open) * 0.96f, tx = x + c * along, ty = y + wy * along, tz = z + wz * along, from = Math.max(1.2f, tx - wake);
        for (int e = -1; e < 2; e += 2) if (tx - from > 0.2f) wake(m, from, ty + e * vy * side, tz + e * vz * side, tx, ty + e * vy * side, tz + e * vz * side, 0.085f * r, left);
    }

    /** 1 far from the eye, 0 right in front of it: what wheels round the caster must not wall off the view. */
    private static float clear(MagicMesh m, float x, float y, float z) { return clamp((len3(m.eye(0) - x, m.eye(1) - y, m.eye(2) - z) - 2f) / 2.3f); }

    /** A long hooked blade from its root: d the way it points, s the way its teeth face (both unit), long, bow (how far the point hooks toward s), wide. */
    private static void claw(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float sx, float sy, float sz, float len, float bow, float wide, int teeth, float left) {
        if (left < 0.04f || len < 0.1f) return;
        float nx = dy * sz - dz * sy, ny = dz * sx - dx * sz, nz = dx * sy - dy * sx;
        int n = Math.min(28, m.some(teeth, Math.min(teeth, 4)) * 2);
        for (int side = -1; side < 2; side += 2) {
            for (int i = 0; i <= n; i++) {
                float f = i / (float) n; boolean tip = (i & 1) == 1;
                float w = wide * Math.min(1, 0.45f + f * 3) * (float) Math.pow(1 - f, 0.55f);
                for (int j = 0; j < 3; j++) {
                    float g = f - (j == 0 && tip ? 0.7f / n : 0), a = len * g, b = len * bow * g * g + (j == 0 ? 0.55f * w + (tip ? 0.5f * w : 0) : j == 1 ? 0.12f * w : -0.42f * w), up = j == 1 ? side * 0.2f * w : 0;
                    int col = j == 0 ? tip ? PALE : GREEN : j == 1 ? side > 0 ? GLASS : DARK : DEEP;
                    m.node(x + dx * a + sx * b + nx * up, y + dy * a + sy * b + ny * up, z + dz * a + sz * b + nz * up, 0.4f, 0.4f, alpha(col, left));
                }
            }
            m.net(MOON, false, 3);
        }
        for (int o = 0; o < 2; o++) {
            for (int i = 0; i <= 8; i++) {
                float f = i / 8f, w = wide * Math.min(1, 0.45f + f * 3) * (float) Math.pow(1 - f, 0.55f), b = len * bow * f * f + 0.5f * w;
                m.point(x + dx * len * f + sx * b, y + dy * len * f + sy * b, z + dz * len * f + sz * b, (o == 0 ? 0.11f : 0.8f) * w + 0.006f, alpha(o == 0 ? WHITE : GREEN, left * (o == 0 ? 0.95f : 0.28f)));
            }
            m.ribbon(o == 0 ? RIBBON : SOFT, false, 0, 0.5f);
        }
    }

    /** A torn cut hanging in the air: from its middle along d both ways, bowed like the stroke that made it, ragged, dark rim, green body, white core. */
    private static void rent(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float half, int seed, float left) {
        if (left < 0.04f || half < 0.01f) return;
        float ex = m.eye(0) - x, ey = m.eye(1) - y, ez = m.eye(2) - z, px = dy * ez - dz * ey, py = dz * ex - dx * ez, pz = dx * ey - dy * ex, l = Math.max(1e-4f, len3(px, py, pz));
        float jag = ((seed & 1) == 0 ? 1 : -1) * Math.min(0.3f, 0.085f * len3(dx, dy, dz)) / l; px *= jag; py *= jag; pz *= jag;
        for (int o = 0; o < 4; o++) {
            for (int i = 0; i <= 10; i++) {
                float f = i / 5f - 1, w = 1 - f * f, k = w * (1 + 0.35f * ((i & 1) == 0 ? -rnd(i, seed) : rnd(i, seed)));
                m.point(x + dx * f + px * k, y + dy * f + py * k, z + dz * f + pz * k, half * w * (o == 0 ? 2.3f : o == 1 ? 1.35f : o == 2 ? 0.7f : 0.28f) + 0.003f, alpha(o == 0 ? DEEP : o == 1 ? GLASS : o == 2 ? GREEN : WHITE, left * (o == 0 ? 0.75f : 1)));
            }
            m.ribbon(o == 0 ? SOFT : RIBBON, false, 0, 0.5f);
        }
    }

    /** Square chips of mana flying out of x y z and falling: e 0..1 their life. */
    private static void chips(MagicMesh m, float x, float y, float z, float far, float size, float e, int n, int seed) {
        if (e <= 0 || e >= 1) return;
        float out = 1 - (1 - e) * (1 - e);
        for (int i = 0, c = m.some(n, 4); i < c; i++) {
            float d = far * out * (0.45f + 0.75f * rnd(i, seed)), s = size * (0.5f + rnd(i, seed + 1)) * (1 - e * e), a = e * 9 + i, u = cos(a) * s, v = sin(a) * s;
            box(m, x + way(i, c, 0) * d, y + way(i, c, 1) * d - far * 0.6f * e * e, z + way(i, c, 2) * d, u, v, 0, -v * 0.8f, u * 0.8f, 0.6f * s, 0, -0.6f * s, u, DARK, i % 3 == 0 ? PALE : GREEN, 1);
        }
    }

    /** A star of light where something is struck. */
    private static void flash(MagicMesh m, float x, float y, float z, float r, float e) {
        if (e <= 0 || e >= 1) return;
        float k = 1 - e;
        m.sprite(SOFT, false, x, y, z, r * (0.5f + e), 0, alpha(GREEN, 0.55f * k));
        m.sprite(SPARK, true, x, y, z, r * (0.7f + e), 0.5f + e, alpha(WHITE, k));
    }

    /** A thin fading wake between two places. */
    private static void wake(MagicMesh m, float x0, float y0, float z0, float x1, float y1, float z1, float half, float left) {
        if (left < 0.04f) return;
        m.point(x0, y0, z0, 0.004f, alpha(GREEN, 0)); m.point((x0 + x1) / 2, (y0 + y1) / 2, (z0 + z1) / 2, half * 0.6f, alpha(GREEN, left * 0.6f)); m.point(x1, y1, z1, half, alpha(PALE, left)); m.ribbon(SOFT, false, 0, 0.5f);
        m.point(x0, y0, z0, 0.004f, alpha(GREEN, 0)); m.point(x1, y1, z1, half * 0.3f, alpha(WHITE, left)); m.ribbon(RIBBON, false, 0, 0.5f);
    }

    // ------------------------------------------------------------------ casts
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        switch (spell) {
            case 0 -> slashWave(m, t, dur, len, p);
            case 2 -> dash(m, t, dur, len);
            case 4 -> flurry(m, t, dur, len, p);
            case 5 -> probe(m, t, dur, len);
            case 6 -> rending(m, t, dur, len, p);
            case 7 -> cross(m, t, dur, len);
            case 10 -> salvo(m, t, dur, len);
            case 11 -> severing(m, t, dur, len);
            case 13 -> hamstring(m, t, dur, len);
            case 15 -> finalSlash(m, t, dur, len);
            default -> { return false; }
        }
        return true;
    }

    /** Slash Wave: a forearm sweep, then one great toothed crescent leaning across the way, two echoes behind it, the air torn open where it passed. */
    private void slashWave(MagicMesh m, float t, float dur, float len, float p) {
        float fade = 1 - smooth((t - dur + 6) / 6), c = cos(0.62f), s = sin(0.62f);
        float head = Math.min(len + 0.4f, 1.8f + 2.4f * t), grow = 0.5f + 0.5f * smooth(t / 3);
        if (t < 6) { float a = -1.5f + 2.4f * ease(t / 3); claw(m, 0.7f, -0.5f, 1.5f, sin(a) * 0.55f + 0.35f, cos(a) * 0.7f, 0.55f, 0.9f, -0.2f, -0.35f, 2.4f, 0.4f, 0.45f, 6, 1 - smooth((t - 3) / 3)); }
        for (int k = 2; k >= 0; k--) {
            float at = head - k * 1.9f, big = p * grow * (1 - 0.18f * k), r = 2.5f * big;
            if (at < 1.6f) continue;
            thrown(m, at, 0, 0, c, s, 1.15f, r, 1.22f, 1.05f * big, k == 0 ? 10 : 6, k == 0 ? 5 : 0, fade * (k == 0 ? 1 : 0.64f - 0.2f * k) * (1 - 0.8f * smooth((t - (len - 1.8f) / 2.4f - 3) / 5)));
        }
        rent(m, (1.6f + head) / 2, -0.05f, 0, (head - 1.6f) / 2, 0, 0, 0.1f * p, 3, fade * 0.9f);
        thrown(m, 1.9f, 0, 0, c, s, 1.5f, p * (1.9f + 0.9f * ease(t / 8)), 1.15f, 0.6f * p * (1 - 0.7f * t / dur), 9, 0, fade * (1 - smooth((t - 10) / 8)));      // the cut of the arm itself, hanging round him
        float h = t - (len - 1.8f) / 2.4f;
        if (h > 0) {
            float e = clamp(h / 10);
            rent(m, len, 0, 0, 0.2f, c * 3.6f * p * ease(e * 4), s * 3.6f * p * ease(e * 4), 1.0f * p * (1 - 0.6f * e), 5, 1 - e * e * e);
            flash(m, len, 0, 0, 2.6f * p, e * 1.5f); chips(m, len, 0, 0, 3.4f * p, 0.22f * p, e, 16, 7);
        }
    }

    /** Ripper Dash: the way is cut across again and again as he passes, two low blades raking along both sides. */
    private void dash(MagicMesh m, float t, float dur, float len) {
        float fade = 1 - smooth((t - dur + 7) / 7), front = len * clamp((t + 0.6f) / 5);
        for (int e = -1; e < 2; e += 2) {
            float l = Math.min(front, 5.5f);
            if (front - l > -0.01f) claw(m, front - l, -0.3f, e * 2f, 1, 0.04f, 0, 0, 0.6f, e * 0.8f, l + 0.5f, 0.2f, 1.2f, 9, fade);
            wake(m, 0.8f, -0.3f, e * 2f, Math.max(0.9f, front - 3), -0.3f, e * 2f, 0.34f, fade * 0.8f);
        }
        for (int i = 0; i < 4; i++) {
            float at = len * (i + 0.75f) / 4.2f, age = t - at / len * 5 + 0.5f;
            if (age <= 0) continue;
            float open = ease(age / 3), left = fade * (1 - 0.3f * smooth((age - 6) / 6)), lean = (i & 1) == 0 ? 0.62f : 0.95f;
            for (int k = -1; k < 2; k += 2) rent(m, at + k * 0.18f, 0.15f, 0, k * 0.35f, cos(lean) * 2.4f * open, k * sin(lean) * 2.4f * open, (0.14f + 0.14f * clamp(1 - age / 4)), i * 3 + k + 9, left);
            flash(m, at, 0.15f, 0, 0.9f, age / 5);
            chips(m, at, 0, 0, 1.6f, 0.1f, age / 11, 6, i + 20);
        }
        rent(m, front / 2 + 0.6f, -0.92f, 0, Math.max(0, front / 2 - 0.6f), 0, 0, 0.14f, 11, fade);
    }

    /** Lunatic Slash: ten small wild sickles thrown in a second, every one at its own tilt, spinning, over a wide fan. */
    private void flurry(MagicMesh m, float t, float dur, float len, float p) {
        for (int i = 0; i < 10; i++) {
            float age = t - 2f * i;
            if (age < 0 || age > 13) continue;
            float yaw = (((i * 7) % 10) / 9f - 0.5f) * 1.35f, pitch = (rnd(i, 2) - 0.5f) * 0.42f, dx = cos(yaw) * cos(pitch), dy = sin(pitch), dz = sin(yaw) * cos(pitch);
            float go = 1.5f + 1.2f * Math.min(age, 8), x = dx * go, y = dy * go, z = dz * go, left = 1 - smooth((age - 8) / 5), roll = rnd(i, 3) * PI * 2 + age * 0.45f * ((i & 1) == 0 ? 1 : -1);
            float ax = -sin(yaw), az = cos(yaw), c = cos(roll), sn = sin(roll), vx = ax * sn, vy = c, vz = az * sn, r = 1.45f * p * (0.85f + 0.3f * rnd(i, 4)) * ease((age + 1) / 3);
            float wx = dy * vz - dz * vy, wy = dz * vx - dx * vz, wz = dx * vy - dy * vx, ux = dx * 0.6f + wx * 0.8f, uy = dy * 0.6f + wy * 0.8f, uz = dz * 0.6f + wz * 0.8f;
            if (age <= 8) fang(m, x - ux * r * 0.7f, y - uy * r * 0.7f, z - uz * r * 0.7f, ux, uy, uz, vx, vy, vz, r, 1.5f, 0.6f * r, 5, 1);
            else { rent(m, x, y, z, vx * 1.5f, vy * 1.5f, vz * 1.5f, 0.14f * left, i, left); chips(m, x, y, z, 1.1f, 0.1f, (age - 8) / 5, 5, i + 40); }
            float tail = Math.max(1.3f, go - 3.4f);
            if (go > 1.8f) wake(m, dx * tail, dy * tail, dz * tail, x - dx * 0.5f, y - dy * 0.5f, z - dz * 0.5f, 0.17f, left * 0.9f);
            if (age < 2) flash(m, dx * 1.6f, dy, dz * 1.6f, 0.8f, age / 2);
        }
    }

    /** Adaptive Edge: a long blade shoots from each forearm, bowing wide, and the two close on the foe like a mantis tasting it; three chevrons run in along them. */
    private void probe(MagicMesh m, float t, float dur, float len) {
        float reach = ease(t / 4), left = 1 - smooth((t - dur + 5) / 5);
        for (int e = -1; e < 2; e += 2) {
            float rx = 1f, rz = e * 2.3f, dx = len - rx - 0.3f, l = (float) Math.sqrt(dx * dx + rz * rz), bow = -0.55f;
            float zz = -rz / l - bow * 0.8f * e, xx = dx / l, yy = 1.6f / l - bow * 0.6f, n = len3(xx, yy, zz), h = len3(xx, 0, zz);
            claw(m, rx, -0.4f, rz, xx / n, yy / n, zz / n, -zz / h * e * 0.8f, 0.6f, xx / h * e * 0.8f, l * reach, bow, 1.4f, 13, left);
        }
        for (int i = 0; i < 3; i++) {
            float g = (t - 3 - 1.7f * i) / 5;
            if (g <= 0 || g >= 1) continue;
            float x = 1.4f + (len - 1.4f) * g;
            for (int k = -1; k < 2; k += 2) rent(m, x - 0.5f, k * 0.6f, 0, 0.5f, -k * 0.6f, 0, 0.17f, i + 60, 1);
            m.wave(x - 0.2f, 0, 0, 1, 0, 0, 1.5f, 0.35f + 0.3f * g, PALE);
        }
        flash(m, 1.6f, -0.3f, 0, 1.2f, t / 6);
    }

    /** Rending Cut: three hooked blades rake down together like a beast's claw, and leave three gashes. */
    private void rending(MagicMesh m, float t, float dur, float len, float p) {
        float go = ease(t / 4), left = 1 - smooth((t - dur + 6) / 6), x = Math.min(len * 0.75f, 2.2f + 0.3f * t);
        float dy = -0.74f, dz = -0.67f;                                    // the rake runs from high right to low left
        for (int i = -1; i < 2; i++) {
            float ox = x + 0.25f * i, oy = 1.45f - i * 0.72f, oz = 1.35f + i * 0.8f, l = 4.0f * p * (i == 0 ? 1.1f : 0.92f);
            if (t < 8) claw(m, ox, oy, oz, 0, dy, dz, 0.75f, 0.45f * -dz, 0.45f * dy, l * go, 0.24f, 0.55f * p, 9, 1 - smooth((t - 5) / 3));
            if (t > 3) rent(m, ox + 0.5f, oy + dy * l * 0.5f, oz + dz * l * 0.5f, 0, dy * l * 0.52f, dz * l * 0.52f, 0.2f * p * (1 - 0.6f * clamp((t - 6) / 10)), i + 70, left);
        }
        flash(m, x + 0.4f, 0, 0, 1.3f * p, (t - 3) / 5);
        chips(m, x + 0.4f, 0, 0, 2.3f * p, 0.11f * p, (t - 4) / 11, 14, 71);
        if (len > x + 0.6f) for (int i = -1; i < 2; i++) wake(m, x, -0.2f * i, 0.55f * i, x + (len - x) * ease((t - 2) / 5), -0.3f * i, 0.8f * i, 0.11f, left * clamp(t - 2));
    }

    /** Cross Slash: a crescent leaning one way, then one leaning the other; they meet on the foe as a great X. */
    private void cross(MagicMesh m, float t, float dur, float len) {
        float arrive = (len - 1.7f) / 1.8f, fade = 1 - smooth((t - dur + 6) / 6), off = 0.06f;
        for (int k = 0; k < 2; k++) {
            float age = t - 4 * k;
            if (age < 0) continue;
            float lean = k == 0 ? 0.82f : -0.82f, c = cos(lean), s = sin(lean), head = Math.min(len, 1.8f + 1.8f * age), r = 3.3f * (0.6f + 0.4f * smooth(age / 3));
            float grow = 3.6f * ease(age / 3);
            rent(m, 2.2f, 0.2f, off * 2.2f, 0, c * grow, s * grow, 0.42f * (1 - t / (dur * 1.6f)), 83 + k, fade * (1 - smooth((t - 9) / 7)));
            if (head > 5) rent(m, head * 0.55f, 0, off * head * 0.55f, 0, c * 2.4f, s * 2.4f, 0.2f, 87 + k, fade * 0.8f);
            thrown(m, head, 0, off * head, c, s, k == 0 ? 1.1f : -1.1f, r, 1.22f, 1.25f, 7, 5, fade * (age > arrive ? 1 - 0.85f * smooth((age - arrive) / 4) : 1) * (1 - clamp((age - arrive - 4) / 3)));
            if (age > arrive) {
                float e = ease((age - arrive) / 2);
                rent(m, len, 0, off * len, 0, c * 3.6f * e, s * 3.6f * e, 0.45f, 80 + k, fade);
                flash(m, len, 0, off * len, 2.2f + 0.6f * k, (age - arrive) / 6); chips(m, len, 0, off * len, 3.2f + 0.5f * k, 0.2f, (age - arrive) / 9, 10, 81 + k);
            }
        }
    }

    /**
     * Crescent Salvo: five tall thin fins standing upright, needle-pointed, fanned exactly as the server throws them. Only the first of the five casts is drawn (the leftmost, raised a little),
     * so the other four are turned from it.
     */
    private void salvo(MagicMesh m, float t, float dur, float len) {
        float fade = 1 - smooth((t - dur + 4) / 4), r = 2.3f * (0.55f + 0.45f * smooth(t / 3)), far = 1.8f + 1.8f * t;
        for (int k = 0; k < 5; k++) {
            float yaw = (float) Math.atan(0.12f * k - 0.24f) + 0.2355f, rise = 0.06f * Math.abs(k - 2) - 0.12f, c = cos(yaw), sn = sin(yaw), head = Math.min(len, far);
            float x = c * head, y = rise * head, z = sn * head, k0 = r * 0.4f, ux = c * 0.55f - sn * 0.83f * (k < 2 ? -1 : 1), uz = sn * 0.55f + c * 0.83f * (k < 2 ? -1 : 1);
            fang(m, x - ux * k0, y, z - uz * k0, ux, 0, uz, 0, 1, 0, r, 1.45f, 0.75f, 4, fade);
            if (head > 3) wake(m, c * Math.max(1.4f, head - 4), rise * Math.max(1.4f, head - 4), sn * Math.max(1.4f, head - 4), x, y, z, 0.22f, fade * 0.85f);
            float g = 1.7f + 0.6f * ease(t / 2.5f);                                                 // where it left the arm a slit stands open
            rent(m, c * g, rise * g + 0.5f, sn * g + (k - 2) * 0.95f, 0, 2.1f * ease(t / 3), (k - 2) * 0.3f, 0.3f * (1 - t / (dur * 1.5f)), 85 + k, fade * (1 - smooth((t - 9) / 7)));
        }
    }

    /** Severing Line: one straight cut runs the whole way and gapes open, its two lips full of teeth, with the edge that makes it at its head. */
    private void severing(MagicMesh m, float t, float dur, float len) {
        float front = 1.6f + (len - 1.6f) * clamp(t / 5), shut = smooth((t - dur + 7) / 7), left = 1 - shut * shut;
        float vy = sin(0.6f), vz = cos(0.6f), gape = (0.25f + 0.95f * ease((t - 1) / 6)) * (1 - shut);
        for (int side = -1; side < 2; side += 2) {
            int n = m.some(22, 8);
            for (int i = 0; i <= n; i++) {
                float f = i / (float) n, x = 1.6f + (front - 1.6f) * f, open = gape * Math.min(1, 0.25f + f * 4) * Math.min(1, 0.3f + (1 - f) * 5);
                boolean tooth = (i & 1) == 1;
                for (int j = 0; j < 3; j++) {
                    float o = side * (j == 0 ? open * (tooth ? 0.15f : 0.85f) : j == 1 ? open : open + (tooth ? 0.55f : 0.12f) * (1 - shut)), up = j == 2 ? (0.25f + 1.1f * rnd(i, 95 + side) * (tooth ? 1 : 0.4f)) * Math.min(1, open) : j == 1 ? 0.12f : 0;
                    m.node(x + (tooth && j == 0 ? -0.3f : 0), vy * o + vz * up, vz * o - vy * up, 0.4f, 0.4f, alpha(j == 0 ? PALE : j == 1 ? GLASS : DEEP, left));
                }
            }
            m.net(MOON, false, 3);
            for (int i = 0; i <= 12; i++) { float f = i / 12f, open = gape * Math.min(1, 0.25f + f * 4) * Math.min(1, 0.3f + (1 - f) * 5); m.point(1.6f + (front - 1.6f) * f, vy * open * side, vz * open * side, 0.07f, alpha(WHITE, left)); }
            m.ribbon(RIBBON, false, 0, 0.5f);
        }
        rent(m, (1.6f + front) / 2, 0, 0, (front - 1.6f) / 2, 0, 0, 0.1f, 90, left);
        if (t < 10) thrown(m, front, 0, 0, vy, vz, 1.1f, 2.4f, 1.2f, 0.95f, 8, 0, 1 - smooth((t - 6) / 4));
        if (t < 15) rent(m, 2f, 0, 0, 0, vy * 3f * ease(t / 2), vz * 3f * ease(t / 2), 0.26f * (1 - t / 18), 91, 1 - smooth((t - 9) / 6));
        for (int i = 1; i <= 3; i++) { float x = len * i / 3.4f, age = t - x / len * 5; flash(m, x, 0, 0, 1.0f, age / 6); chips(m, x, 0, 0, 1.8f, 0.1f, age / 12, 8, 92 + i); }
    }

    /** Hamstring Cut: a wide low arch of a blade skims over the ground and scores it. */
    private void hamstring(MagicMesh m, float t, float dur, float len) {
        float head = Math.min(len, 1.9f + 1.6f * t), fade = 1 - smooth((t - dur + 4) / 4), y = -1.15f * smooth((head - 1) / 3.5f), r = 3.2f * (0.6f + 0.4f * smooth(t / 3));
        thrown(m, head, y, 0, 0, 1, -0.95f, r, 1.38f, 1.5f, 9, 6, fade);
        if (head > 3.6f) thrown(m, head - 1.4f, y, 0, 0, 1, -0.95f, r * 0.75f, 1.32f, 0.45f, 6, 0, fade * 0.65f);
        if (t < 18) thrown(m, 2f, -0.6f, 0, 0, 1, -1.15f, 2.4f + 0.8f * ease(t / 9), 1.3f, 0.95f * (1 - t / 24), 11, 0, 1 - smooth((t - 12) / 6));
        float back = Math.max(1.4f, head - 8);
        for (int e = -1; e < 2; e += 2) if (head > 2.6f) rent(m, (back + head - 1) / 2, -1.5f, e * r * 0.6f, (head - 1 - back) / 2, 0, 0, 0.15f, 100 + e, fade);
        for (int e = -1; e < 2; e += 2) for (int i = 0, n = m.some(9, 5); i < n; i++) {
            float at = 2f + i * 2.3f * 9 / n, age = (head - at) / 1.6f; if (age <= 0 || at > len - 0.8f) continue;
            float g = ease(age / 2.5f), far = 1.7f + 0.5f * Math.min(1, i / 3f);
            claw(m, at + 0.9f, -1.5f, e * far, -0.55f, 0.8f, e * 0.25f, 0.8f, 0.55f, 0, 2.3f * g, 0.3f, 0.55f, 4, fade);
        }
        for (int i = 0; i < 6; i++) { float at = 2.5f + i * 2.6f, age = (head - at) / 1.6f; if (age > 0 && at < len) chips(m, at, -1.4f, (i & 1) == 0 ? 1.1f : -1.1f, 1.3f, 0.14f, age / 9, 5, 103 + i); }
    }

    /** Final Slash: two blades rise, one colossal edge taller than a house falls down the whole line, and the world stays cut in two, thrown aside. */
    private void finalSlash(MagicMesh m, float t, float dur, float len) {
        float fade = 1 - smooth((t - dur + 7) / 7), go = smooth((t - 4) / 9);
        if (t < 8) for (int e = -1; e < 2; e += 2) claw(m, 0.8f, -1.2f, e * 1.7f, 0.25f, 0.95f, e * 0.18f, 0.9f, -0.25f, -e * 0.35f, 4.2f * ease(t / 4), 0.35f, 0.75f, 9, 1 - smooth((t - 5) / 3));
        float head = 3.2f + (len - 3.2f) * go, r = 4.9f, lean = 0.32f, c = cos(lean), s = sin(lean);
        if (t > 3) {
            float big = ease((t - 3) / 3), gone = 1 - smooth((t - 17) / 6);
            thrown(m, head, 1.9f, 0, c, s, 1.1f, r * big, 1.3f, 1.7f * big, 13, 9, gone);
            thrown(m, head - 2.6f, 1f, 0, c, -s, -1.1f, r * 0.72f * big, 1.3f, 0.9f * big, 8, 0, gone * 0.75f);
            float front = head - 1;
            for (int e = -1; e < 2; e += 2) {                                   // the two lips of the trench, standing
                int n = m.some(20, 8);
                for (int i = 0; i <= n; i++) {
                    float f = i / (float) n, x = 1.6f + (front - 1.6f) * f, h = ((i & 1) == 1 ? 1.35f : 0.45f) * (0.6f + 0.8f * rnd(i, 110 + e)) * Math.min(1, 0.3f + f * 3) * fade, apart = e * (1.2f + 1.1f * ease((t - 4 - 8 * f) / 8));
                    m.node(x, -1.5f, apart - e * 0.5f, 0.4f, 0.4f, alpha(DEEP, fade)); m.node(x, -1.42f + 0.25f * h, apart, 0.4f, 0.4f, alpha(GLASS, fade)); m.node(x - 0.5f * h, -1.42f + h, apart + e * 0.45f * h, 0.4f, 0.4f, alpha(PALE, fade));
                }
                m.net(MOON, false, 3);
            }
            rent(m, (1.6f + front) / 2, -1.45f, 0, (front - 1.6f) / 2, 0, 0, 0.45f, 111, fade);
            for (int i = 0; i < 5; i++) { float x = 3 + i * (len - 3) / 4.4f, age = t - 4 - 9 * i / 5f; flash(m, x, 0, 0, 2f, age / 7); chips(m, x, -0.6f, 0, 4f, 0.2f, age / 15, 10, 112 + i); }
        }
        float h = t - 13;
        if (h > 0) rent(m, len, 1.6f, 0, 0, c * 5.8f * ease(h / 2), s * 5.8f * ease(h / 2), 0.6f * (1 - clamp(h / 14)), 119, fade);
    }

    // ------------------------------------------------------------------ zones
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        switch (spell) {
            case 2 -> dashExit(m, t, dur, r);
            case 3 -> deathScythe(m, t, dur, r);
            case 4 -> throwing(m, t, dur, r);
            case 8 -> razor(m, t, dur, r);
            case 12 -> cyclone(m, t, dur, r);
            case 14 -> parry(m, t, dur, r);
            case 16 -> reaper(m, t, dur, r);
            default -> { return false; }
        }
        return true;
    }

    /** The end of the dash: the two forearm blades fling out to the sides as he stops. */
    private void dashExit(MagicMesh m, float t, float dur, float r) {
        float go = ease(t / 4), left = 1 - smooth((t - dur + 6) / 6);
        for (int e = -1; e < 2; e += 2) {
            float a = e * (0.25f + 1.55f * go), dx = cos(a), dz = sin(a);
            claw(m, dx * 0.5f - 0.2f, 0.75f, e * 0.45f + dz * 0.5f, dx, 0.12f, dz, e * dz, 0.25f, -e * dx, r * 1.05f, 0.28f, 0.5f, 8, left);
        }
        m.wave(0, 0.08f, 0, 0, 1, 0, r * 1.2f, t / dur, GREEN);
    }

    /** Death Scythe: one scythe as long as the whole circle, reared back and then swung once all the way round, its wide green wake and the ground scored behind it. */
    private void deathScythe(MagicMesh m, float t, float dur, float r) {
        float size = r / 57f * (0.55f + 0.45f * ease(t / 3)), left = 1 - smooth((t - dur + 7) / 7);
        float swung = t < 3 ? -0.45f * sin(PI / 2 * t / 3) : -0.45f + 7.4f * smooth((t - 2) / 12), th = 1.75f - swung;    // the blade leads toward smaller angles
        float x = cos(th), z = sin(th);
        PaintFigure.rest(); PaintFigure.bend(SCYTHE_HEAD, 0, 0.72f, 0);
        SCYTHE.draw(m, x * 1.8f, 0.55f, z * 1.8f, size, PI / 2 - th, PI / 2 - 0.19f, -99, 99, 0.1f, alpha(WHITE, left));
        float trail = Math.min(4.2f, Math.max(0, swung + 0.3f)), tl = left * clamp((t - 3) / 2) * (1 - 0.6f * smooth((t - 14) / 6));
        if (trail > 0.1f && tl > 0.04f) {
            int n = m.some(30, 12);
            for (int i = 0; i <= n; i++) {
                float f = i / (float) n, a = th + 0.12f + trail * f, k = 1 - f;
                float out = r * (1.0f + ((i & 1) == 1 ? 0.09f : 0)), in = out - r * 0.5f * k;
                m.node(cos(a) * in, 1.0f, sin(a) * in, 0.5f, 0.5f, alpha(DEEP, 0));
                m.node(cos(a) * (in + (out - in) * 0.65f), 1.25f + 0.5f * k, sin(a) * (in + (out - in) * 0.65f), 0.5f, 0.5f, alpha(GLASS, 0.75f * tl * k));
                m.node(cos(a) * out, 1.35f + 1.2f * k, sin(a) * out, 0.5f, 0.5f, alpha((i & 1) == 1 ? PALE : GREEN, tl * k));
            }
            m.net(SOFT, false, 3);
            for (int o = 0; o < 2; o++) { for (int i = 0; i <= 24; i++) { float f = i / 24f, a = th + 0.12f + trail * f, q = r * (o == 0 ? 1.0f : 0.72f); m.point(cos(a) * q, 1.35f + (o == 0 ? 1.2f : 0.4f) * (1 - f), sin(a) * q, (o == 0 ? 0.13f : 0.07f) * (1 - f) * r / 7 + 0.004f, alpha(o == 0 ? WHITE : GREEN, tl * (1 - f))); } m.ribbon(RIBBON, false, 0, 0.5f); }
        }
        float done = Math.max(0, swung + 0.2f);                                  // what the edge has passed over lies cut
        for (int i = 0, n = m.some(14, 7); i < n; i++) {
            float a = 1.75f - i * PI * 2 / n, age = done - i * PI * 2 / n;
            if (age <= 0) continue;
            float q = r * 0.9f, open = ease(age / 0.8f);
            rent(m, cos(a) * q, 0.08f, sin(a) * q, -sin(a) * r * 0.2f * open, 0, cos(a) * r * 0.2f * open, 0.2f, 120 + i, left);
            float ft = clamp((t - 5 - i * 0.3f) / 9);
            chips(m, cos(a) * q, 0.6f, sin(a) * q, 1.4f, 0.15f, ft, 4, 130 + i);
        }
        m.sign(CRACK, false, 0, 0.03f, 0, 0, 1, 0, r * 0.7f, 0.4f, alpha(DEEP, 0.8f * left * clamp((t - 4) / 2)));
        m.wave(0, 0.15f, 0, 0, 1, 0, r * 1.05f, clamp((t - 3) / 12), GREEN);
    }

    /** Lunatic Slash at the caster: the forearms lash left and right in front, each throw a short crossing arc. */
    private void throwing(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 5) / 5);
        for (int i = 0; i < 10; i++) {
            float age = t - 2f * i;
            if (age < 0 || age > 4.5f) continue;
            float side = (i & 1) == 0 ? 1 : -1, go = ease(age / 3), a = side * (1.5f - 2.3f * go), dx = cos(a), dz = sin(a), tilt = 0.25f * side;
            fang(m, dx * r * 0.2f, 0.9f + tilt * go, dz * r * 0.2f, dx, 0, dz, -dz * side * 0.9f, 0.45f * side, dx * side * 0.9f, r * 0.75f, 0.85f, 0.55f, 6, left * (1 - smooth((age - 2) / 2.5f)));
        }
        for (int e = -1; e < 2; e += 2) claw(m, 0.5f, 0.75f, e * 1.15f, 0.75f, 0.1f + 0.25f * sin(t * 1.6f * e), e * 0.65f, -e * 0.3f, 0.9f, 0.3f, r * 0.6f, 0.3f, 0.3f, 6, left);
    }

    /** Razor Flurry: a buzzing ball of short cuts, popping all round him one after another, and small teeth spinning low. */
    private void razor(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 5) / 5), in = ease(t / 3);
        for (int i = 0, n = m.some(26, 12); i < n; i++) {
            float age = t - 0.75f * i;
            if (age < 0 || age > 6) continue;
            float a = i * 2.39996f, q = r * (0.55f + 0.45f * rnd(i, 140)), x = cos(a) * q, z = sin(a) * q, y = 0.35f + 1.7f * rnd(i, 141), roll = rnd(i, 142) * PI * 2;
            float tx = -sin(a) * cos(roll), ty = sin(roll), tz = cos(a) * cos(roll), l = (0.8f + 0.4f * rnd(i, 143)) * ease(age / 2);
            rent(m, x, y, z, tx * l, ty * l, tz * l, 0.13f * (1 - age / 7), 144 + i, left * (1 - smooth((age - 3) / 3)));
            if (age < 2.5f) flash(m, x, y, z, 0.55f, age / 2.5f);
        }
        for (int i = 0; i < 6; i++) {
            float a = i * PI / 3 + t * 0.6f, x = cos(a), z = sin(a), y = 0.45f + 0.3f * ((i & 1) == 0 ? 1 : -1) * sin(t * 0.5f), q = r * 0.72f * in;
            fang(m, x * (q - 0.7f), y, z * (q - 0.7f), -z, 0, x, x, 0.25f, z, 0.85f, 1.05f, 0.4f, 4, left);
        }
        m.wave(0, 0.1f, 0, 0, 1, 0, r * 1.05f, t / 10, PALE);
    }

    /** Blade Cyclone: blades climbing round him in a widening funnel that tears up the ground and carries the pieces up. */
    private void cyclone(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 6) / 6), in = ease(t / 5);
        for (int i = 0, n = m.some(15, 9); i < n; i++) {
            float f = (i / (float) n + t * 0.028f) % 1, a = i * 2.39996f + t * 0.42f, q = (0.42f + 0.42f * f) * r * in, y = 0.2f + 4.4f * f * in, x = cos(a), z = sin(a);
            float big = (0.6f + 0.35f * f) * Math.min(1, Math.min(f, 1 - f) * 7);
            fang(m, x * (q - big), y, z * (q - big), x, 0, z, -z * 0.93f, 0.36f, x * 0.93f, big * 1.15f, 1.3f, 0.52f * big, 5, left * clear(m, x * q, y, z * q));
        }
        for (int o = 0; o < 4; o++) {
            for (int i = 0; i <= 20; i++) {
                float f = i / 20f, a = o * PI / 2 + f * 4.6f + t * 0.42f, q = (0.35f + 0.62f * f) * r * in;
                m.point(cos(a) * q, 0.1f + 4.5f * f * in, sin(a) * q, 0.15f * sin(PI * f) + 0.01f, alpha(o % 2 == 0 ? GREEN : PALE, left * 0.55f * sin(PI * f) * clear(m, cos(a) * q, 0.1f + 4.5f * f * in, sin(a) * q)));
            }
            m.ribbon(SOFT, false, 0, 0.5f);
        }
        for (int i = 0, n = m.some(18, 8); i < n; i++) {
            float f = (rnd(i, 150) + t * 0.035f) % 1, a = i * 2.39996f + t * 0.35f, q = r * (0.4f + 0.5f * f) * in, s = 0.07f * (1 - f) + 0.03f, u = cos(t * 0.4f + i) * s, v = sin(t * 0.4f + i) * s;
            box(m, cos(a) * q, 0.2f + 4.6f * f, sin(a) * q, u, 0, v, 0, s, 0, -v, 0, u, i % 2 == 0 ? 0xFF3A2414 : DARK, i % 2 == 0 ? 0xFF8A6238 : GREEN, left);
        }
        m.wave(0, 0.08f, 0, 0, 1, 0, r * 1.05f, t / 12, GREEN);
        m.sign(CRACK, false, 0, 0.03f, 0, 0, 1, 0, r * 0.75f, t * 0.3f, alpha(DEEP, 0.6f * left * in));
    }

    /** Parrying Blades: long curved blades wheel round him on three leaning rings, and what comes near is knocked aside in sparks. */
    private void parry(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 8) / 8), in = ease(t / 5), q = r * 0.85f * in;
        for (int k = 0; k < 3; k++) {
            float tilt = k == 0 ? 0.42f : k == 1 ? -0.55f : 1.25f, head = k * 2.1f + t * 0.14f * (k == 1 ? -1 : 1);
            float ax = cos(head), az = sin(head), c = cos(tilt), s = sin(tilt), a = t * (0.55f - 0.07f * k) * (k == 1 ? -1 : 1) + k * 2;
            float e1x = ax, e1z = az, e2x = -az * c, e2y = s, e2z = ax * c;                 // the two ways that span the ring
            for (int b = 0; b < 2; b++) {
                float g = a + b * PI, cg = cos(g), sg = sin(g), ux = e1x * cg + e2x * sg, uy = e2y * sg, uz = e1z * cg + e2z * sg, vx = -e1x * sg + e2x * cg, vy = e2y * cg, vz = -e1z * sg + e2z * cg;
                fang(m, 0, 1.0f, 0, ux, uy, uz, vx, vy, vz, q, 0.62f, 0.42f, 6, left);
            }
            for (int i = 0; i <= 28; i++) { float g = i * 2 * PI / 28, cg = cos(g), sg = sin(g); m.point((e1x * cg + e2x * sg) * q, 1.0f + e2y * sg * q, (e1z * cg + e2z * sg) * q, 0.035f, alpha(GREEN, 0.55f * left)); }
            m.ribbon(RIBBON, false, 0, 0.5f);
        }
        for (int i = 0; i < 9; i++) {                                                         // an arrow or a bolt, cut in two at the edge
            float age = t - 4 - 6.3f * i;
            if (age < 0 || age > 7) continue;
            float a = i * 2.39996f, x = cos(a) * q * 1.08f, z = sin(a) * q * 1.08f, y = 0.6f + 1.4f * rnd(i, 160), e = age / 7;
            for (int h = -1; h < 2; h += 2) { float px = x + cos(a) * e * 1.2f - sin(a) * h * e, pz = z + sin(a) * e * 1.2f + cos(a) * h * e, py = y + h * 0.3f * e - 1.2f * e * e; box(m, px, py, pz, cos(a) * 0.3f, h * 0.18f * e, sin(a) * 0.3f, 0, 0.05f, 0, -sin(a) * 0.05f, 0, cos(a) * 0.05f, 0xFF5A4630, 0xFFD8C8A0, 1 - e * e); }
            flash(m, x, y, z, 1.0f, age / 4.5f);
            rent(m, x, y, z, -sin(a) * 0.7f, 0.55f, cos(a) * 0.7f, 0.09f * (1 - e), 161 + i, 1 - e);
        }
        m.wave(0, 0.08f, 0, 0, 1, 0, r * 1.15f, t / 10, PALE);
    }

    /** Reaper Field: four scythes stand round him and waltz, each spinning on its haft; every half second the ring of ground at their reach is cut. */
    private void reaper(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 8) / 8), in = ease(t / 6), size = 0.043f * (0.4f + 0.6f * in);
        for (int k = 0; k < 4; k++) {
            float a = k * PI / 2 + t * 0.11f, q = r * 0.74f * in, x = cos(a) * q, z = sin(a) * q, y = 0.2f + 0.15f * sin(t * 0.25f + k * 2), spin = t * 0.55f + k * 1.3f;
            PaintFigure.rest();
            float seen = left * clear(m, x, 1.6f, z);
            SCYTHE.draw(m, x, y, z, size, spin, 0, -99, 99, 0.1f, alpha(WHITE, seen));
            float bx = cos(spin), bz = -sin(spin);                                       // where its blade points
            int n = m.some(10, 5);
            for (int i = 0; i <= n; i++) { float f = i / (float) n, g = spin - f * 2.2f; m.point(x + cos(g) * 1.45f, y + 1.6f, z - sin(g) * 1.45f, 0.2f * (1 - f) + 0.005f, alpha(GREEN, seen * 0.8f * (1 - f))); }
            m.ribbon(SOFT, false, 0, 0.5f);
            wake(m, x - bx * 0.15f, y + 1.82f, z - bz * 0.15f, x + bx * 1.35f, y + 1.3f, z + bz * 1.35f, 0.09f, seen * 0.7f);
        }
        float beat = (t % 10) / 10, turn = (int) (t / 10) * 0.6f;
        for (int i = 0, n = m.some(10, 6); i < n; i++) {
            float a = i * PI * 2 / n + turn, c = cos(a), s = sin(a), l = r * 0.3f * ease(beat * 4);
            rent(m, c * r * 0.93f, 0.1f, s * r * 0.93f, -s * l, 0, c * l, 0.17f * (1 - beat), 170 + i, left * (1 - beat * beat));
            rent(m, c * r * 0.93f, 0.1f + 0.7f * beat, s * r * 0.93f, 0, 0.9f * ease(beat * 4), 0, 0.11f * (1 - beat), 180 + i, left * (1 - beat) * in);
        }
        m.wave(0, 0.07f, 0, 0, 1, 0, r, beat, GREEN);
    }

    // ------------------------------------------------------------------ bursts
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        switch (spell) {
            case 1 -> forge(m, t, dur, p);
            case 3 -> reaped(m, t, dur, p);
            case 5 -> marks(m, t, dur, p);
            case 7 -> crossHit(m, t, dur, p);
            case 9 -> guard(m, t, dur, p);
            case 10 -> salvoHit(m, t, dur, p);
            case 13 -> legs(m, t, dur, p);
            default -> { return false; }
        }
        return true;
    }

    /** Forearm Blades: a long saw-blade tears out along each arm, both swing wide and cross low in front, a mantis at the ready. */
    private void forge(MagicMesh m, float t, float dur, float p) {
        float grow = ease(t / 5), swing = smooth((t - 7) / 6), left = 1 - smooth((t - dur + 5) / 5);
        for (int e = -1; e < 2; e += 2) {
            float a = e * (1.05f - 1.65f * swing), dx = cos(a), dz = sin(a), dy = 0.42f - 0.5f * swing, l = (float) Math.sqrt(1 + dy * dy);
            claw(m, 0.1f, -0.25f, e * 0.6f, dx / l, dy / l, dz / l, -dy * dx / l, 1 / l, -dy * dz / l, 3.6f * p * grow, 0.2f, 0.6f * p, 11, left);
            claw(m, 0.1f, -0.3f, e * 0.6f, -dx * 0.6f, 0.45f, e * 0.66f, 0.5f, 0.85f, 0.15f, 1.3f * p * grow, 0.4f, 0.3f * p, 5, left);
            flash(m, 0.3f, -0.2f, e * 0.75f, 0.8f, t / 7);
        }
        if (t > 10) for (int e = -1; e < 2; e += 2) rent(m, 2.2f, -0.1f, 0, 0.1f, e * 0.75f * ease((t - 10) / 3), 1.5f * ease((t - 10) / 3), 0.1f, 190 + e, left);
        chips(m, 0, -0.3f, 0, 2.2f * p, 0.1f, t / dur, 14, 191);
        m.wave(0, -0.9f, 0, 0, 1, 0, 2.6f * p, t / 10, GREEN);
    }

    /** After the sweep of the Death Scythe the ring it passed opens: tall toothed blades of cut air stand up round him and fall apart. */
    private void reaped(MagicMesh m, float t, float dur, float p) {
        float left = 1 - smooth((t - dur + 7) / 7), far = 2.55f * p;
        for (int i = 0, n = m.some(10, 6); i < n; i++) {
            float a = i * PI * 2 / n + 0.25f, x = cos(a), z = sin(a), age = t - (i % 3), up = ease(age / 4);
            if (age <= 0) continue;
            claw(m, x * far, -1f, z * far, -x * 0.12f, 0.99f, -z * 0.12f, -z, 0, x, (2.2f + 1.3f * rnd(i, 200)) * up, 0.25f, 0.55f, 6, left);
            chips(m, x * far, 0.6f, z * far, 1.3f, 0.14f, age / dur, 4, 201 + i);
        }
        m.wave(0, -0.85f, 0, 0, 1, 0, 3.2f * p, t / dur, GLASS);
    }

    /** Adaptive Edge on the foe: three claw marks are stamped one by one, its barrier breaks into panes, and a jaw of teeth closes to jam its magic. */
    private void marks(MagicMesh m, float t, float dur, float p) {
        float left = 1 - smooth((t - dur + 6) / 6);
        for (int i = 0; i < 3; i++) {
            float age = t - 2 - 4 * i;
            if (age <= 0) continue;
            float open = ease(age / 2), o = (i - 1) * 0.85f * p;
            rent(m, 0, 0.45f - 0.64f * o, 0.77f * o, -0.4f * p * open, 1.9f * p * open, 1.6f * p * open, (0.3f + 0.2f * clamp(1 - age / 4)) * p, 210 + i, left);
            flash(m, 0, 0.45f - 0.64f * o, 0.77f * o, 1.3f * p, age / 6);
            fang(m, o * 0.55f, 2.6f * p, o * 0.55f, 0, 1, 0, 0.707f, 0, -0.707f, 0.42f * p * open, 1.2f, 0.24f * p, 4, left);       // the tally over its head
        }
        float e = clamp(t / 12);
        if (e < 1) for (int i = 0, n = m.some(12, 7); i < n; i++) {
            float a = i * 2.39996f, far = (1.2f + 1.6f * ease(e)) * p, y = way(i, n, 1) * far * 0.8f, x = cos(a) * far, z = sin(a) * far, spin = a + e * 4, s = 0.34f * p * (1 - e * 0.5f);
            m.shard(x, y, z, cos(spin) * s, s * 0.9f, sin(spin) * s, s * 0.45f, spin, alpha(PALE, 0.8f * (1 - e)));
        }
        float shut = smooth((t - 12) / 7);
        if (t > 10) for (int i = 0; i < 8; i++) {
            float a = i * PI / 4 + 0.4f * shut, x = cos(a), z = sin(a), q = (2.0f - 1.15f * shut) * p, y = (i & 1) == 0 ? -0.6f : 0.55f, d = (i & 1) == 0 ? 1 : -1;
            claw(m, x * q, y * p, z * q, -x * 0.55f, d * 0.83f, -z * 0.55f, -x * 0.83f, -d * 0.55f, -z * 0.83f, 0.85f * p, 0.35f, 0.3f * p, 4, left * clamp((t - 10) / 3));
        }
        m.wave(0, -0.9f, 0, 0, 1, 0, 2.4f * p, t / 14, GREEN);
    }

    /** Where the two crescents meet: an X taller than the foe. */
    private void crossHit(MagicMesh m, float t, float dur, float p) {
        float open = ease(t / 3), left = 1 - smooth((t - dur + 9) / 9);
        for (int e = -1; e < 2; e += 2) rent(m, 0, 0.4f, 0, 0, 2.7f * p * open, e * 2.5f * p * open, 0.46f * p * (1 - 0.5f * t / dur), 220 + e, left);
        flash(m, 0, 0.2f, 0, 1.8f * p, t / 8); chips(m, 0, 0.2f, 0, 2.4f * p, 0.13f, t / dur, 14, 222);
        m.wave(0, 0.2f, 0, 1, 0, 0, 2.2f * p, t / 10, PALE);
    }

    /** A crescent of the salvo striking: one upright split, taller than a man, with its two halves of light pushed apart. */
    private void salvoHit(MagicMesh m, float t, float dur, float p) {
        float open = ease(t / 3), left = 1 - smooth((t - dur + 8) / 8), gap = (0.3f + 1.1f * ease(t / 9)) * p;
        rent(m, 0, 0.35f, 0, 0, 2.1f * p * open, 0, 0.17f * p * (1 - 0.5f * t / dur), 230, left);
        for (int e = -1; e < 2; e += 2) fang(m, 0, 0.3f, e * (gap - 0.7f * p), 0, 0, e, 0, 1, 0, 1.75f * p * open, 1.2f, 0.8f * p, 5, left);
        flash(m, 0, 0.3f, 0, 1.1f * p, t / 6); chips(m, 0, 0.2f, 0, 1.8f * p, 0.1f, t / dur, 8, 231);
    }

    /** Hamstring Cut striking: two level cuts across the legs and hooked teeth that snap shut round them and stay. */
    private void legs(MagicMesh m, float t, float dur, float p) {
        float open = ease(t / 3), left = 1 - smooth((t - dur + 5) / 5), shut = ease((t - 2) / 4);
        for (int e = -1; e < 2; e += 2) rent(m, 0, -0.55f + 0.22f * e, 0, 0.3f * e, 0.1f * e, 2.4f * p * open, 0.3f * p * (1 - 0.6f * t / dur), 240 + e, left);
        for (int i = 0; i < 6; i++) {
            float a = i * PI / 3 + 0.3f, x = cos(a), z = sin(a), q = (1.8f - 1.1f * shut) * p;
            claw(m, x * q * 1.6f, -1.05f, z * q * 1.6f, -x * 0.2f, 0.98f, -z * 0.2f, -x * 0.98f, -0.2f, -z * 0.98f, 2.6f * p * open, 0.42f, 0.55f * p, 5, left);
        }
        flash(m, 0, -0.55f, 0, 1.3f * p, t / 7); chips(m, 0, -0.7f, 0, 1.9f * p, 0.1f, t / dur, 10, 242);
        m.wave(0, -0.95f, 0, 0, 1, 0, 2f * p, t / 9, GREEN);
    }

    /** Edge Guard: two blades snap crosswise before him, then four toothed guards wheel low round him, edges out, lashing now and then. */
    private void guard(MagicMesh m, float t, float dur, float p) {
        float left = 1 - smooth((t - dur + 10) / 10), in = ease(t / 6);
        if (t < 12) for (int e = -1; e < 2; e += 2) claw(m, 1.6f, -0.9f, e * 1.3f * p, 0, 0.62f, -e * 0.78f, 1, 0, 0, 3.0f * p * ease(t / 4), 0.18f, 0.55f * p, 9, 1 - smooth((t - 7) / 5));
        for (int k = 0; k < 4; k++) {
            float a = k * PI / 2 + t * 0.09f, x = cos(a), z = sin(a), q = 1.55f * p * (1.5f - 0.5f * in);
            float lash = Math.max(0, sin(t * 0.21f + k * 1.7f) - 0.8f) * 5, y = -0.12f;
            fang(m, x * (q - 0.85f * p), y, z * (q - 0.85f * p), x, 0, z, -z * 0.45f, 0.893f, x * 0.45f, 0.85f * p, 1.15f, 0.42f * p, 6, left * clamp((t - 3) / 4));
            if (lash > 0) rent(m, x * (q + 0.5f * lash), y, z * (q + 0.5f * lash), -z * 0.9f, 0.5f, x * 0.9f, 0.09f * lash, 250 + k, left * lash);
        }
        for (int i = 0; i <= 28; i++) { float a = i * 2 * PI / 28 + t * 0.09f; m.point(cos(a) * 1.55f * p, -0.85f, sin(a) * 1.55f * p, 0.06f, alpha((i & 1) == 0 ? GREEN : PALE, 0.8f * left * in)); }
        m.ribbon(RIBBON, false, 0, 0.5f);
        flash(m, 1.7f, 0, 0, 1.4f, t / 7);
        m.wave(0, -0.9f, 0, 0, 1, 0, 2.6f * p, t / 12, GREEN);
    }
}
