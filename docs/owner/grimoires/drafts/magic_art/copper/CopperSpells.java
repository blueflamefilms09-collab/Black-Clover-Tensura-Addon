package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;
import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowWet.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Copper Magic, one drawing for every spell: blocky copper in its four ages, wire and coils, and a gold charge that runs wherever two pieces of it come close. */
final class CopperSpells extends MagicArt {
    private static final String[] PAGES = {"copper_strike", "conduction_arc", "red_shine_mace", "copper_wire_bind", "verdigris_blight", "rail_dash", "galvanic_edge", "copper_plating",
            "copper_bulwark", "conduction_field", "copper_tempest", "plating_restoration", "spark_coil", "voltaic_pulse", "lightning_rod"};
    private static final int DARK = 0xFF84300E, COPPER = 0xFFFFA66A, SUN = 0xFFFFF4DE, RUSTD = 0xFF1F6E5C, RUST = 0xFF86DCBE, DEEP = 0xFFB04A08, GOLD = 0xFFFFC23A, CORE = 0xFFFFFCE0,
            RED = 0xFFFF4A1E, BLOODRED = 0xFF8A1204, HOT = 0xFFFFB070, WHITE = 0xFFFFFFFF, EARTH = 0xFF4A3424, DUST = 0xFF9A7A60;

    private static final int KIT = NAMES.length - 1;
    private static final PaintFigure BITS = new PaintFigure("copper_bits", KIT), CLAPPER = new PaintFigure("copper_clapper", KIT), MACE = new PaintFigure("copper_mace", KIT),
            ROD = new PaintFigure("copper_rod", KIT), MAST = new PaintFigure("copper_mast", KIT), COIL = new PaintFigure("copper_coil", KIT), HAMMER = new PaintFigure("copper_hammer", KIT),
            JAW = new PaintFigure("copper_jaw", KIT), PYLON = new PaintFigure("copper_pylon", KIT);
    /** The joints of the loose pieces: a plate in each age (0..3), a block in each age (4..7), an ingot, a floor plate, a green floor plate. */
    private static final int PLATE = 0, BLOCK = 4, INGOT = 8, SLAB = 9, SLABG = 10;

    @Override String[] pages() { return PAGES; }

    // ------------------------------------------------------------------ shared pieces
    private static void copper() { dye(DARK, COPPER, SUN); }
    /** One loose piece, {@code s} blocks wide, turned. */
    private static void bit(MagicMesh m, int kind, float x, float y, float z, float s, float rx, float ry, float rz) {
        if (s < 0.03f) return;
        PaintFigure.rest(); PaintFigure.bend(kind, rx, ry, rz); BITS.part(m, kind, x, y, z, s / 16);
    }
    private static void figure(MagicMesh m, PaintFigure f, float x, float y, float z, float scale, float yaw, float tip, float alpha) {
        if (scale < 0.002f || alpha < 0.04f) return;
        f.draw(m, x, y, z, scale, yaw, tip, -99, 99, 0.1f, alpha(WHITE, alpha));
    }
    private static void spark(MagicMesh m, float x0, float y0, float z0, float x1, float y1, float z1, float wild, float half, int seed, float on) {
        arc(m, x0, y0, z0, x1, y1, z1, 7, wild, half, seed, 1, on, DEEP, GOLD, CORE);
    }
    private static void line(MagicMesh m, float ax, float ay, float az, float bx, float by, float bz, float wa, float wb, int ca, int cb, boolean light) {
        m.point(ax, ay, az, wa, ca); m.point(mix(ax, bx, 0.5f), mix(ay, by, 0.5f), mix(az, bz, 0.5f), (wa + wb) / 2, blend(ca, cb, 0.5f) & 0xFFFFFF | Math.max(ca >>> 24, cb >>> 24) << 24); m.point(bx, by, bz, wb, cb); m.ribbon(RIBBON, light, 0, 0.5f);
    }
    /** A bar of solid copper from one point to another. */
    private static void bar(MagicMesh m, float ax, float ay, float az, float bx, float by, float bz, float half, int dark, int light, float left) {
        float dx = bx - ax, dy = by - ay, dz = bz - az, l = len(dx, dy, dz); if (l < 0.02f || half < 0.004f) return;
        axes(dx, dy, dz);
        box(m, (ax + bx) / 2, (ay + by) / 2, (az + bz) / 2, dx / 2, dy / 2, dz / 2, F[3] * half, F[4] * half, F[5] * half, F[6] * half, F[7] * half, F[8] * half, dark, light, left);
    }
    /** Chips of copper thrown up from a blow and falling again. */
    private static void chips(MagicMesh m, float x, float y, float z, float reach, float h, int n, float size, int salt, int age) {
        if (h <= 0 || h >= 1) return;
        for (int i = 0, k = m.some(n, n / 2); i < k; i++) {
            float a = i * 2.4f + salt, v = 0.55f + 0.45f * rnd(i, salt), up = reach * (1.9f * v * h - 2.4f * h * h), d = reach * (0.2f + 0.9f * v * ease(h));
            int kind = i % 3 == 0 ? INGOT : PLATE + (age < 0 ? i % 4 : age);
            bit(m, kind, x + cos(a) * d, y + Math.max(0, up), z + sin(a) * d, size * (0.7f + 0.6f * rnd(i, salt + 1)) * (1 - smooth((h - 0.75f) / 0.25f)), 5 * h + i, 3 * h + i * 2, 4 * h);
        }
    }
    private static void dust(MagicMesh m, float x, float y, float z, float r, float h, int n, int salt, float t) {
        if (h <= 0 || h >= 1) return;
        for (int i = 0, k = m.some(n, n / 2); i < k; i++) { float a = i * 2.4f + salt, d = r * (0.4f + 0.6f * ease(h)) * (0.7f + 0.5f * rnd(i, salt)); FlowSoft.puff(m, x + cos(a) * d, y + 0.18f + 0.5f * h, z + sin(a) * d, r * 0.20f * (0.6f + h), EARTH, DUST, 0.5f * (1 - h), i + salt, t); }
    }
    /** Cracks in the ground with the charge showing in them. */
    private static void cracks(MagicMesh m, float x, float y, float z, float r, int arms, int salt, float open, float left, int glow) {
        if (open <= 0 || left < 0.03f) return;
        for (int k = 0, n = m.some(arms, arms / 2); k < n; k++) {
            float a0 = k * TAU / n + rnd(k, salt) * 0.6f, long_ = r * (0.7f + 0.3f * rnd(k, salt + 1));
            for (int o = 0; o < 2; o++) {
                for (int i = 0; i <= 4; i++) { float f = i / 4f * open, a = a0 + (rnd(i + k * 7, salt + 2) - 0.5f) * 0.7f * (i == 0 ? 0 : 1); m.point(x + cos(a) * long_ * f, y + 0.03f + 0.012f * o, z + sin(a) * long_ * f, (o == 0 ? 0.13f : 0.045f) * (1 - 0.8f * i / 4f) + 0.008f, alpha(o == 0 ? 0xFF1A0A04 : glow, left)); }
                m.ribbon(RIBBON, o == 1, 0, 0.5f);
            }
        }
    }
    /** A flat ring of copper lying or standing: a tolling stroke. */
    private static void toll(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float r, float bar, float left) {
        if (left < 0.04f || r < 0.05f) return;
        hoop(m, x, y, z, nx, ny, nz, r, bar * left, bar * 0.45f * left, 0, 22, DARK, COPPER, 1);
        axes(nx, ny, nz); int n = Math.max(12, m.some(24, 12));
        for (int i = 0; i <= n; i++) { float a = TAU * i / n, c = cos(a) * (r + bar * 1.5f), s = sin(a) * (r + bar * 1.5f); m.point(x + F[3] * c + F[6] * s, y + F[4] * c + F[7] * s, z + F[5] * c + F[8] * s, bar * 0.7f, alpha(GOLD, 0.85f * left)); }
        m.ribbon(RIBBON, true, 0, 0.5f);
    }

    // ------------------------------------------------------------------ flying
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        switch (spell) {
            case 0 -> strike(m, t, dur, len, p);
            case 1 -> conduct(m, t, dur, len);
            case 2 -> swing(m, t, dur, len, p);
            case 3 -> wire(m, t, dur, len);
            case 5 -> rail(m, t, dur, len);
            case 8 -> lash(m, t, dur, len);
            case 9 -> link(m, t, dur, len);
            case 10 -> { if (p > 1) skybolt(m, t, dur, len); else feed(m, t, dur, len); }
            case 11 -> patch(m, t, dur, len);
            case 12 -> ball(m, t, dur, len, p);
            default -> { return false; }
        }
        return true;
    }

    /** Copper Strike: a great bell clapper is flung from the right hand, swinging as it goes, and tolls the air open behind itself. */
    private static void strike(MagicMesh m, float t, float dur, float len, float p) {
        float x = 0.9f + (len - 0.9f) * t / dur, off = 1 - smooth((x - 2) / 17), z = 1.8f * off, y = 0.3f * off, s = Math.min(1.5f, p * 1.6f) * (0.55f + 0.45f * smooth(t / 2.5f)), out = 1 - smooth((t - dur + 2) / 2);
        if (t < 7) { float f = t / 7; toll(m, 1.3f, -0.1f, 0.5f, 1, 0, 0, 0.5f + 1.6f * ease(f), 0.14f, 1 - f); for (int i = 0; i < 8; i++) { float a = i * TAU / 8, q = 0.5f + 1.7f * ease(f); bit(m, INGOT, 1.3f, -0.1f + cos(a) * q, 0.5f + sin(a) * q, 0.34f * (1 - f * f), a, t, a); } }
        for (int k = 0; k < 4; k++) { float born = 2.5f + 3 * k, age = (t - born * 1f) / 7f, at = 0.9f + (len - 0.9f) * born / dur; if (age <= 0 || age >= 1) continue; float o = 1 - smooth((at - 2) / 17); toll(m, at, 0.3f * o, 1.8f * o, 1, 0, 0, 1.0f + 1.6f * ease(age), 0.36f, (1 - age) * out); }
        for (int i = 0; i < 8; i++) { float a = i * TAU / 8 + t * 0.35f, q = s * (1.75f + 0.15f * sin(t + i)), cx = Math.max(0.9f, x - 0.3f); bit(m, i % 2 == 0 ? BLOCK : BLOCK + 1, cx, y + cos(a) * q, z + sin(a) * q, 0.85f * s * out, a, t * 0.2f, a); if (i % 2 == 0) line(m, cx, y + cos(a) * q, z + sin(a) * q, Math.max(0.7f, cx - 3.5f), y + cos(a - 0.7f) * q * 1.15f, z + sin(a - 0.7f) * q * 1.15f, 0.30f * s, 0.01f, alpha(GOLD, 0.9f * out), alpha(DEEP, 0), true); }
        PaintFigure.rest(); PaintFigure.bend(0, 0.22f * sin(t * 1.1f), 0.18f * sin(t * 0.8f + 1), t * 0.5f);
        figure(m, CLAPPER, x, y, z, 0.085f * s, PI / 2, 0, out);
        for (int i = 0, n = m.some(6, 4); i < n; i++) { float f = frac(t * 0.13f + i / (float) n), a = i * TAU / n + t * 0.55f, q = s * (1.15f + 0.9f * f), xx = x - 0.6f - 3.4f * f; if (xx < 0.8f) continue; bit(m, i % 2 == 0 ? INGOT : PLATE + i % 4, xx, y + cos(a) * q, z + sin(a) * q, 0.5f * s * (1 - f * 0.7f) * out, t * 0.6f + i, a, t * 0.3f); }
        for (int k = -1; k <= 1; k += 2) { for (int i = 0; i <= 8; i++) { float f = i / 8f, xx = Math.max(0.6f, x - 6 * (1 - f)); m.point(xx, y - 0.25f + 0.2f * (1 - f), z + k * (0.6f + 1.2f * (1 - f)) * s, 0.34f * f * s, alpha(f > 0.6f ? GOLD : DEEP, f * out)); } m.ribbon(RIBBON, true, 0, 0.5f); }
        for (int q = 0; q < 2; q++) { float a = t * 0.9f + q * PI; spark(m, x + 0.3f, y + cos(a) * s, z + sin(a) * s, x - 1.8f, y + cos(a + 1.6f) * 1.4f * s, z + sin(a + 1.6f) * 1.4f * s, 0.7f * s, 0.035f * s, (int) t + q * 9, out * 0.9f); }
    }

    /** Conduction Arc: a stepped busbar of copper snaps from one body to the next like a circuit being closed, and a gold charge rides it. */
    private static void conduct(MagicMesh m, float t, float dur, float len) {
        float grow = clamp((t + 0.6f) / (dur * 0.34f)), left = 1 - smooth((t - dur + 3) / 3), arch = 0.8f + Math.min(1.3f, len * 0.16f);
        float px = 0, py = 0, pz = 0; int n = 8;
        for (int i = 1; i <= n; i++) {
            float f = i / (float) n, step = i == n ? 0 : (i % 2 == 0 ? 0.28f : -0.28f), qx = len * f, qy = sin(PI * f) * arch + step, qz = sin(PI * f) * 2.0f;
            if ((i - 1) / (float) n > grow) break;
            float g = clamp(grow * n - (i - 1)), ex = mix(px, qx, g), ey = mix(py, qy, g), ez = mix(pz, qz, g);
            bar(m, px, py, pz, ex, ey, ez, 0.15f, DARK, COPPER, left);
            if (i < n && g >= 1) bit(m, BLOCK + (i % 4 == 2 ? 3 : 0), qx, qy, qz, 0.46f * left, 0.6f, t * 0.4f + i, 0.4f);
            line(m, px, py + 0.13f, pz, ex, ey + 0.13f, ez, 0.045f, 0.045f, alpha(GOLD, left), alpha(GOLD, left), true);
            if (i % 2 == 0) spark(m, px, py, pz, ex, ey, ez, 0.55f, 0.03f, (int) t * 7 + i, left);
            px = qx; py = qy; pz = qz;
        }
        float f = clamp(t / (dur * 0.6f)); if (f > 0 && left > 0) { float x = len * f, y = sin(PI * f) * arch, z = sin(PI * f) * 2.0f; m.light(x, y, z, 1.3f, GOLD, left); bit(m, BLOCK, x, y, z, 0.42f * left, t, t * 1.3f, t * 0.7f); for (int q = 0; q < 3; q++) { float a = q * 2.1f + (int) t; spark(m, x, y, z, x + cos(a) * 0.5f, y + sin(a * 1.7f) * 0.8f, z + sin(a) * 0.8f, 0.3f, 0.025f, (int) t * 3 + q, left); } }
        if (t < 5) toll(m, 1.2f, 0, 0, 1, 0, 0, 0.3f + 1.0f * t / 5, 0.09f, 1 - t / 5);
    }

    /** The mace's long shaft: a square bar of dark copper with bands round it and a butt. */
    private static void shaft(MagicMesh m, float ax, float ay, float az, float bx, float by, float bz, float p) {
        bar(m, ax, ay, az, bx, by, bz, 0.13f * p, BLOODRED, COPPER, 1);
        float dx = bx - ax, dy = by - ay, dz = bz - az;
        for (int i = 0; i < 5; i++) { float f = i == 0 ? 0 : 0.16f + 0.2f * i, h = (i == 0 ? 0.25f : 0.19f) * p, l = len(dx, dy, dz), k = (i == 0 ? 0.2f : 0.08f) * p / Math.max(0.1f, l); if (f > 0.95f) continue; bar(m, ax + dx * f, ay + dy * f, az + dz * f, ax + dx * (f + k), ay + dy * (f + k), az + dz * (f + k), h, DARK, i == 0 ? HOT : COPPER, 1); }
    }
    /** Red Shine Mace: the glowing polearm rises over the right shoulder and comes down, a red crescent of light behind its head. */
    private static void swing(MagicMesh m, float t, float dur, float len, float p) {
        float k = clamp(t / (dur - 1.5f)), e = k * k * (1.4f - 0.4f * k), grow = smooth((t + 1) / 3), s = 0.062f * p * grow, gx = 0.5f, gy = -0.7f, gz = 1.7f;
        for (int i = 8; i >= 0; i--) {                                                       // the red shine behind the head: where it has just been
            float q = clamp(e - i * 0.055f), hx = mix(1.0f, len, q), hy = mix(2.1f, -0.7f, q * q) + sin(PI * q) * 1.3f, hz = mix(2.5f, 0, q);
            X[i] = hx; Y[i] = hy; Z[i] = hz;
        }
        for (int o = 0; o < 3; o++) { for (int i = 8; i >= 0; i--) m.point(X[i], Y[i] - 0.1f * o, Z[i], (o == 0 ? 0.95f : o == 1 ? 0.5f : 0.16f) * p * (1 - i / 9f), alpha(o == 0 ? BLOODRED : o == 1 ? RED : HOT, (1 - i / 10f) * (o == 0 ? 0.85f : 1))); m.ribbon(o == 0 ? FLAME : RIBBON, o != 0, o == 0 ? 1 : 0, o == 0 ? t * 0.1f : 0.5f); }
        float hx = X[0], hy = Y[0], hz = Z[0], dx = hx - gx, dy = hy - gy, dz = hz - gz, l = len(dx, dy, dz); dx /= l; dy /= l; dz /= l;
        float grip = 0.9f * s / 0.05f;
        shaft(m, gx - dx * 0.4f, gy - dy * 0.4f, gz - dz * 0.4f, hx - dx * grip * 0.5f, hy - dy * grip * 0.5f, hz - dz * grip * 0.5f, p * grow);
        line(m, gx, gy, gz, hx, hy, hz, 0.05f, 0.34f * p, alpha(RED, 0), alpha(RED, 0.8f), true);
        float roll = (float) Math.asin(dz), tilt = (float) Math.atan2(-dx, dy);
        m.halo(hx, hy, hz, p, 2.4f * p * grow, alpha(RED, 0.7f));
        PaintFigure.rest(); PaintFigure.bend(0, roll, 0, tilt); figure(m, MACE, hx, hy, hz, s, 0, 0, 1);
        for (int i = 0, n = m.some(8, 5); i < n; i++) { float a = i * 2.4f + t, q = p * (1.4f + 0.5f * rnd(i, (int) t)); m.streak(RIBBON, true, hx + cos(a) * q * 0.5f, hy + sin(a * 1.3f) * q * 0.5f, hz + sin(a) * q * 0.5f, cos(a) * q * 0.6f, sin(a * 1.3f) * q * 0.6f, sin(a) * q * 0.6f, 0.07f, alpha(RED, 0.3f), alpha(HOT, 1)); }
    }

    /** Copper Wire Bind: wire whips out from the fingers, winds itself tight round the foe and pegs itself to the ground on four little reels. */
    private static void wire(MagicMesh m, float t, float dur, float len) {
        float go = ease(t / 6), left = 1 - smooth((t - dur + 6) / 6), tight = ease((t - 4) / 9), x = len * go; copper();
        int n = 24; for (int i = 0; i < n; i++) { float f = i / (n - 1f), w = 0.55f * sin(PI * f) * (1 - 0.7f * tight); X[i] = 0.4f + (x - 1.0f) * f; Y[i] = -0.3f * (1 - f) + sin(f * 14 - t * 1.4f) * w * 0.5f; Z[i] = 0.9f * (1 - f) * (1 - f) + sin(PI * f) * 0.5f + cos(f * 14 - t * 1.4f) * w; W[i] = 0.1f * left; }
        if (x > 1.4f) { rope(m, n, 4, 1); float run = frac(t / 9f); int a = (int) (run * (n - 2)); m.light(X[a], Y[a], Z[a], 0.55f, GOLD, left); if (t % 3 < 2) spark(m, X[a], Y[a], Z[a], X[Math.min(n - 1, a + 5)], Y[Math.min(n - 1, a + 5)], Z[Math.min(n - 1, a + 5)], 0.5f, 0.03f, (int) t, left); }
        if (go < 0.95f) { toll(m, x, 0, 0, 1, 0, 0, 0.5f, 0.06f, 1); return; }
        float wind = ease((t - 4) / 8), r = mix(1.7f, 0.68f, tight) * (1 + 0.03f * sin(t * 2.3f));
        for (int c = 0; c < 2; c++) {                                                          // two wires crossing round the body
            for (int i = 0; i < 40; i++) { float f = i / 39f * wind, a = (c == 0 ? 1 : -1) * f * 3.4f * TAU + c * PI + t * 0.02f; X[i] = len + cos(a) * r * (1 - 0.12f * sin(PI * f)); Z[i] = sin(a) * r * (1 - 0.12f * sin(PI * f)); Y[i] = c == 0 ? mix(-1.05f, 1.25f, f) : mix(1.25f, -1.05f, f); W[i] = 0.12f * left; }
            rope(m, 40, 4, 1);
        }
        for (int i = 0; i < 4; i++) {                                                          // the pegs
            float a = i * TAU / 4 + 0.6f, g = ease((t - 6 - i) / 5) * left, qx = len + cos(a) * 2.7f, qz = sin(a) * 2.7f; if (g < 0.05f) continue;
            bar(m, qx, -1.5f, qz, qx, -1.5f + 3.2f * g, qz, 0.17f * g, DARK, COPPER, 1); bit(m, BLOCK + 1, qx, -1.45f, qz, 0.6f * g, 0, a, 0); bit(m, BLOCK, qx, -1.45f + 3.3f * g, qz, 0.46f * g, 0, a + t * 0.1f, 0); m.halo(qx, -1.45f + 3.3f * g, qz, 0.35f, 0.7f, alpha(GOLD, 0.5f * g));
            for (int j = 0; j < 8; j++) { float f = j / 7f; X[j] = mix(qx, len + cos(a) * r, f); Y[j] = mix(1.75f, i % 2 == 0 ? 1.1f : 0.5f, f) - 0.2f * sin(PI * f); Z[j] = mix(qz, sin(a) * r, f); W[j] = 0.09f * g; }
            rope(m, 8, 4, 1);
            if (((int) (t / 3) + i) % 4 == 0 && t > 12) spark(m, qx, 1.75f, qz, len + cos(a) * r, i % 2 == 0 ? 1.1f : 0.5f, sin(a) * r, 0.7f, 0.06f, (int) t + i, left);
        }
        for (int i = 0; i < 24; i++) { float f = i / 23f, a = f * 2 * TAU + t * 0.25f, q = r * (1 - 0.8f * f); X[i] = len + cos(a) * q; Z[i] = sin(a) * q; Y[i] = 1.25f + 1.3f * f * wind; W[i] = 0.07f * left * (1 - 0.7f * f); }
        rope(m, 24, 4, 1); m.halo(len, 2.55f, 0, 0.3f, 0.8f, alpha(GOLD, wind * left));
        if (t > 11 && t < 22) { float f = (t - 11) / 11; toll(m, len, 0, 0, 0, 1, 0, r + 1.2f * ease(f), 0.1f, 1 - f); m.light(len, 0.2f, 0, 1.8f, GOLD, 1 - f); }
    }

    /** Rail Dash: two copper rails unroll with their sleepers, the current runs down them and throws arcs off to both sides. */
    private static void rail(MagicMesh m, float t, float dur, float len) {
        float lay = ease(t / 5), left = 1 - smooth((t - dur + 7) / 7), x = len * lay, floor = -1.0f, run = len * ease(t / 9);
        for (int i = 0, n = Math.max(2, (int) (x / 0.8f)); i <= n; i++) {
            float at = i * 0.8f + 0.2f; if (at > x) break; float pop = 1 - smooth((lay * len - at) / 2);
            bit(m, i % 3 == 2 ? SLABG : SLAB, at, floor + 0.05f + 0.5f * pop, 0, 0.42f * left, 0, pop * 2, 0);
            bar(m, at, floor + 0.1f + 0.4f * pop, -0.95f, at, floor + 0.1f + 0.4f * pop, 0.95f, 0.09f * left, DARK, COPPER, 1);
        }
        for (int k = -1; k <= 1; k += 2) {
            bar(m, 0, floor + 0.28f, k * 0.62f, x, floor + 0.28f, k * 0.62f, 0.11f * left, DARK, COPPER, 1);
            line(m, 0, floor + 0.43f, k * 0.62f, x, floor + 0.43f, k * 0.62f, 0.06f, 0.06f, alpha(GOLD, left), alpha(GOLD, left), true);
            line(m, Math.max(0, run - 4), floor + 0.5f, k * 0.62f, run, floor + 0.5f, k * 0.62f, 0.02f, 0.26f, alpha(GOLD, 0), alpha(CORE, left), true);
        }
        for (int i = 0, n = m.some(8, 5); i < n; i++) { float f = (i + 0.5f) / n, at = len * f, on = left * smooth((run - at) / 1.5f); if (on <= 0) continue; int side = i % 2 == 0 ? 1 : -1; spark(m, at, floor + 0.3f, side * 0.65f, at - 0.6f, floor + 1.0f + rnd(i, (int) t) * 0.9f, side * (1.6f + rnd(i, (int) t + 3) * 0.7f), 0.7f, 0.045f, (int) t * 5 + i, on * (((int) t + i) % 3 == 0 ? 0.4f : 1)); }
        for (int i = 0, n = m.some(9, 5); i < n; i++) { float f = frac(rnd(i, 2) + t * 0.09f), at = len * f, side = i % 2 == 0 ? 1 : -1; bit(m, i % 3 == 0 ? INGOT : PLATE + i % 4, at, floor + 0.3f + 1.5f * sin(PI * clamp((t - f * 6) / 14)), side * (1.0f + 0.9f * clamp((t - f * 6) / 14)), 0.3f * left * smooth((run - at) / 1.5f), t * 0.6f + i, t * 0.4f, i); }
    }

    /** Copper Bulwark's shock: a short whip of wire from the wall to whoever presses on it. */
    private static void lash(MagicMesh m, float t, float dur, float len) {
        float go = ease(t / 2), left = 1 - smooth((t - dur + 2) / 2); copper();
        for (int i = 0; i < 12; i++) { float f = i / 11f * go; X[i] = len * f; Y[i] = sin(PI * f) * 0.7f; Z[i] = sin(f * 19 + t * 2) * 0.2f * sin(PI * f); W[i] = 0.06f * left; }
        rope(m, 12, 4, 1); spark(m, 0, 0, 0, len * go, 0, 0, 0.6f, 0.05f, (int) t * 5, left);
        if (go > 0.9f) { toll(m, len, 0, 0, 1, 0.3f, 0, 0.4f + 0.5f * t / dur, 0.07f, left); m.light(len, 0, 0, 0.8f, GOLD, left); }
    }

    /** Conduction Field's links: a slack double cable thrown from foe to foe, beads of charge running both ways on it. */
    private static void link(MagicMesh m, float t, float dur, float len) {
        float go = clamp((t + 0.5f) / 2), left = 1 - smooth((t - dur + 2) / 2); copper();
        for (int c = -1; c <= 1; c += 2) {
            for (int i = 0; i < 14; i++) { float f = i / 13f * go; X[i] = len * f; Y[i] = -0.55f * sin(PI * f) + 0.3f; Z[i] = c * (0.05f + 0.28f * sin(PI * f)); W[i] = 0.055f * left; }
            rope(m, 14, 4, 1);
            float f = frac(t / dur * 1.3f); if (c < 0) f = 1 - f;
            float x = len * f, y = -0.55f * sin(PI * f) + 0.3f, z = c * (0.05f + 0.28f * sin(PI * f)); bit(m, BLOCK, x, y, z, 0.3f * left, t, t * 1.4f, 0); m.light(x, y, z, 0.6f, GOLD, left);
        }
        for (int q = 0; q < 3; q++) { float f = (q + 0.5f) / 3 * go; spark(m, len * f - 0.3f, 0.3f - 0.55f * sin(PI * f), -0.3f, len * f + 0.3f, 0.3f - 0.55f * sin(PI * f), 0.3f, 0.6f, 0.035f, (int) t * 3 + q, left); }
    }

    /** Copper Tempest's answer from the sky: a thick forked bolt down on the rod, hoops of copper light stacked round its way. */
    private static void skybolt(MagicMesh m, float t, float dur, float len) {
        float go = clamp((t + 1) / 2), left = 1 - smooth((t - dur + 4) / 4), x = len * go; int k = (int) t;
        line(m, 0, 0, 0, x, 0, 0, 0.9f, 0.55f, alpha(DEEP, 0.55f * left), alpha(GOLD, 0.7f * left), true);
        arc(m, 0, 0, 0, x, 0, 0, 14, 2.4f, 0.20f, k * 7, 1, left, DEEP, GOLD, CORE);
        for (int q = 0; q < 2; q++) arc(m, len * 0.2f * q, 0, 0, x, 0, 0, 11, 4.0f, 0.085f, k * 11 + q * 5 + 1, 1, left, DEEP, GOLD, CORE);
        for (int i = 1; i < 5; i++) { float at = len * i / 5.3f + t * 0.5f; if (at < x) toll(m, at, 0, 0, 1, 0, 0, 0.6f + 0.2f * i + 0.12f * t, 0.14f, left * (1 - 0.12f * i)); }
    }

    /** The current that runs out from the rod to each foe: two thin live wires and the charge jumping between them. */
    private static void feed(MagicMesh m, float t, float dur, float len) {
        float go = clamp((t + 0.5f) / 2), left = 1 - smooth((t - dur + 3) / 3); copper();
        for (int i = 0; i < 12; i++) { float f = i / 11f * go; X[i] = len * f; Y[i] = sin(PI * f) * 1.0f; Z[i] = 0; W[i] = 0.05f * left; }
        rope(m, 12, 4, 1);
        arc(m, 0, 0, 0, len * go, 0, 0, 10, 1.1f, 0.07f, (int) t * 5, 1, left, DEEP, GOLD, CORE);
        if (go >= 1) { m.light(len, 0, 0, 1.1f, GOLD, left); toll(m, len, -0.6f, 0, 0, 1, 0, 0.5f + 0.6f * t / dur, 0.07f, left); }
    }

    /** Plating Restoration for a friend: a polished plate sails over, lies against them and gleams. */
    private static void patch(MagicMesh m, float t, float dur, float len) {
        float go = smooth(t / (dur * 0.65f)), left = 1 - smooth((t - dur + 4) / 4), x = mix(1.6f, len, go), y = sin(PI * go) * 1.8f, z = 1.4f * (1 - go);
        for (int i = 0; i <= 10; i++) { float f = Math.max(0, go - 0.35f * (1 - i / 10f)); m.point(mix(1.6f, len, f), sin(PI * f) * 1.8f, 1.4f * (1 - f), 0.5f * i / 10f, alpha(i > 6 ? CORE : GOLD, i / 10f * left)); }
        m.ribbon(RIBBON, true, 0, 0.5f);
        bit(m, PLATE, x, y, z, 1.35f * smooth((t + 1) / 4) * left, 0, PI / 2 + (1 - go) * 9, 0);
        for (int i = 0; i < 4; i++) { float a = i * TAU / 4 + t * 0.3f; bit(m, INGOT, x + 0.1f, y + cos(a) * 1.3f, z + sin(a) * 1.3f, 0.4f * left, a, t * 0.5f, 0); }
        if (go >= 1) { float f = (t - dur * 0.65f) / (dur * 0.35f); toll(m, len, -0.9f + 2.0f * f, 0, 0, 1, 0, 0.75f, 0.08f, left); m.light(len, 0.2f, 0, 1.5f, CORE, left * 0.8f); }
    }

    /** Spark Coil: a standing coil at the right shoulder throws a caged ball of sparks: three hoops of copper turning round a white heart. */
    private static void ball(MagicMesh m, float t, float dur, float len, float p) {
        float go = Math.min(len, 1.0f + 1.6f * Math.max(0, t - 2)), off = 1 - smooth((go - 1) / 10), z = 1.25f * off, s = 0.55f + 0.45f * smooth(t / 3), r = 1.5f * s * Math.min(1.3f, 0.6f + 0.55f * p), left = 1 - smooth((t - dur + 2) / 2); int k = (int) (t * 1.3f);
        if (t > 3) { copper(); float from = Math.max(0.8f, go - 14), far = go - from; if (far > 0.5f) { for (int c = 0; c < 2; c++) { for (int i = 0; i < 40; i++) { float f = i / 39f, a = f * 3.2f * TAU + c * PI - t * 0.7f, q = mix(1.9f, 0.5f, f); X[i] = from + far * f; Y[i] = cos(a) * q; Z[i] = z * f + sin(a) * q; W[i] = 0.16f * left * (0.35f + 0.65f * f); } rope(m, 40, 4, 1); }
            for (int i = 0; i < 5; i++) { float xx = from + far * (i + 0.5f) / 5f, a = i * 2.4f + k; spark(m, xx, 0, z, xx - 0.8f, cos(a) * 2.3f, z + sin(a) * 2.3f, 0.8f, 0.07f, k * 5 + i, left); } } }
        if (t < 23) { float g = smooth(t / 3) * (1 - smooth((t - 17) / 6)); figure(m, COIL, 0.9f, -1.2f, 1.7f, 0.046f * g, t * 0.4f, 0, 1); if (t < 9) { spark(m, 0.9f, 0.1f, 1.7f, go, 0, z, 0.9f, 0.05f, k, g); toll(m, 0.9f, 0.0f, 1.7f, 0, 1, 0, 0.4f + t * 0.07f, 0.07f, g); } }
        if (t < 8) { float f = t / 8; for (int i = 0; i < 8; i++) { float a = i * TAU / 8 + 0.3f, q = 1.2f + 1.6f * ease(f); spark(m, 0.9f, 0.1f, 1.7f, 1.4f, 0.1f + cos(a) * q, 1.7f + sin(a) * q, 0.6f, 0.07f, k * 3 + i, 1 - f); } }
        m.halo(go, 0, z, 0.8f * r, 2.6f * r, alpha(GOLD, 0.55f * left));
        for (int i = 0; i < 3; i++) { float a = t * (0.55f + 0.14f * i) + i * 2.1f; hoop(m, go, 0, z, i == 0 ? cos(a) : sin(a) * 0.4f, i == 1 ? cos(a) : sin(a), i == 2 ? cos(a) : sin(a * 1.3f) * 0.6f, r * (1 - 0.1f * i), 0.14f * s, 0.085f * s, t, 16, DARK, COPPER, left); }
        bit(m, BLOCK, go, 0, z, 0.42f * r * left, t * 0.9f, t * 1.2f, t * 0.7f); m.light(go, 0, z, 1.1f * r, CORE, left);
        for (int q = 0; q < 6; q++) { float a = q * 2.4f + k * 1.9f, b = q * 1.3f + k; spark(m, go, 0, z, go + cos(a) * r * 1.8f, sin(a) * cos(b) * r * 1.8f, z + sin(a) * sin(b) * r * 1.8f, 0.6f * r, 0.035f, k * 7 + q, left); }
        for (int i = 0, n = m.some(12, 6); i < n; i++) { float f = frac(rnd(i, 1) + t * 0.11f), xx = go - 5 * f, a = i * 2.4f + t * 0.2f; if (xx < 0.8f) continue; float c = (1 - f) * left; m.sprite(SPARK, true, xx, cos(a) * r * (0.6f + f), z + sin(a) * r * (0.6f + f), 0.28f * c, t + i, alpha(GOLD, c)); bit(m, INGOT, xx, cos(a + 2) * r * (1 + f), z + sin(a + 2) * r * (1 + f), 0.22f * c, t + i, a, 0); }
    }

    // ------------------------------------------------------------------ on the ground
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        switch (spell) {
            case 2 -> crater(m, t, dur, r);
            case 4 -> blight(m, t, dur, r);
            case 8 -> wall(m, t, dur, r);
            case 9 -> board(m, t, dur, r);
            case 10 -> tempest(m, t, dur, r);
            case 11 -> polish(m, t, dur, r);
            case 14 -> rod(m, t, dur, r);
            default -> { return false; }
        }
        return true;
    }

    /** The ground under the mace: it splits red, and slabs of copper heave up all round the blow. */
    private static void crater(MagicMesh m, float t, float dur, float r) {
        float h = clamp(t / dur), left = 1 - smooth((h - 0.65f) / 0.35f), o = ease(t / 6);
        cracks(m, 0, 0, 0, r * 1.05f, 11, 5, o, left, RED);
        for (int i = 0, n = m.some(14, 8); i < n; i++) { float a = i * TAU / n + 0.2f, q = r * (i % 2 == 0 ? 0.92f : 0.66f), up = sin(PI * clamp(h * 1.25f - 0.02f * (i % 3))); bit(m, i % 4 == 3 ? BLOCK + 2 : i % 2 == 0 ? BLOCK : SLAB, cos(a) * q * o, 0.1f + up * (i % 2 == 0 ? 1.4f : 0.7f), sin(a) * q * o, (0.8f + 0.35f * rnd(i, 1)) * left, sin(a) * 0.7f * up, a, -cos(a) * 0.7f * up); }
        if (h < 0.6f) toll(m, 0, 0.12f, 0, 0, 1, 0, r * ease(h * 1.8f), 0.18f, 1 - h / 0.6f);
        dust(m, 0, 0, 0, r, h * 1.1f, 9, 3, t);
    }

    /** Verdigris Blight: the ground ages under it patch by patch, green growths of rust shoot up, and a green ring goes out with each pulse. */
    private static void blight(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 10) / 10), out = ease(t / 16);
        for (int i = 0, n = m.some(58, 24); i < n; i++) {                                     // the floor turns: each patch goes through the ages
            float q = (float) Math.sqrt((i + 0.5f) / n) * r * 0.97f, a = i * 2.39996f; if (q > r * out) continue;
            float age = (t - q / r * 14) / 5f; int k = Math.max(0, Math.min(2 + (i % 3 == 0 ? 0 : 1), (int) age));
            bit(m, i % 5 == 2 ? BLOCK + k : PLATE + k, cos(a) * q, 0.045f + (i % 5 == 2 ? -0.28f : 0.012f * (i % 3)), sin(a) * q, (i % 5 == 2 ? 0.7f : 1.05f) * left, PI / 2, rnd(i, 3) * 0.5f, 0);
        }
        for (int i = 0, n = m.some(13, 7); i < n; i++) {                                      // the growths
            float a = i * TAU / n * 3 + 0.4f, q = r * (0.3f + 0.65f * frac(i * 0.618f)), g = ease((t - 4 - i % 7 * 2) / 8) * left, x = cos(a) * q, z = sin(a) * q; if (g < 0.05f) continue;
            float high = 1.0f + 1.8f * rnd(i, 2);
            for (int j = 0; j < 4; j++) { float f = j / 3.4f; bit(m, BLOCK + (j == 0 ? 2 : 3), x + sin(i + j * 1.7f) * 0.18f * j, high * f * g + 0.16f, z + cos(i * 2 + j) * 0.18f * j, (0.72f - 0.12f * j) * g, 0.3f * j, a + j, 0.2f * j); }
        }
        for (int i = 0, n = m.some(10, 5); i < n; i++) { float f = frac(t / 26f + rnd(i, 4)), a = i * 2.4f + f, q = r * (0.2f + 0.7f * rnd(i, 5)); FlowSoft.puff(m, cos(a) * q, 0.3f + 2.0f * f, sin(a) * q, 0.45f + 0.35f * f, 0xFF15443A, 0xFF7FE0B8, 0.55f * sin(PI * f) * left * out, i, t); }
        for (int i = 0, n = m.some(16, 8); i < n; i++) { float f = frac(t / 18f + rnd(i, 7)), a = i * 2.4f, q = r * rnd(i, 8); m.sprite(SPARK, true, cos(a) * q, 0.2f + 2.4f * f, sin(a) * q, 0.16f * sin(PI * f) * left, t * 0.2f + i, alpha(RUST, sin(PI * f) * left)); }
        float pulse = frac(t / 20f); if (t > 8) { toll(m, 0, 0.1f, 0, 0, 1, 0, r * ease(pulse), 0.07f, (1 - pulse) * left); ripple(m, 0, 0.15f, 0, 0, 1, 0, r * 1.05f, pulse, RUST); }
    }

    /** Copper Bulwark: a pylon at each end of the wall, a capping rail of cut copper along its top, and the current walking between them. +x is where the caster looks. */
    private static void wall(MagicMesh m, float t, float dur, float r) {
        float rise = ease(t / 7), left = 1 - smooth((t - dur + 10) / 10), w = r * 1.05f, top = 3.05f * rise; int k = (int) (t / 3);
        for (int e = -1; e <= 1; e += 2) figure(m, PYLON, 0, -3.6f * (1 - rise), e * (w + 0.45f), 0.0625f * (0.3f + 0.7f * left), 0, 0, 1);
        for (int i = -2; i <= 2; i++) { float z = i * w / 2.6f, g = ease((t - 1 - Math.abs(i)) / 6) * left; if (g < 0.05f) continue; bit(m, BLOCK + (i == 0 ? 1 : 0), 0, top + 0.22f, z, 0.62f * g, 0, 0, 0); bit(m, PLATE, 0.62f, -0.6f + 1.4f * rise + (i % 2) * 0.55f, z, 0.7f * g, 0, PI / 2, 0); bit(m, PLATE + (i % 2 == 0 ? 0 : 2), -0.62f, -0.6f + 1.4f * rise + ((i + 1) % 2) * 0.55f, z, 0.7f * g, 0, PI / 2, 0); }
        bar(m, 0, top, -w, 0, top, w, 0.17f * left, DARK, COPPER, 1);
        float on = smooth((t - 6) / 4) * left;
        if (on > 0.05f) {
            spark(m, 0, 3.7f, -w - 0.45f, 0, 3.7f, w + 0.45f, 0.9f, 0.07f, k * 5, on * (k % 3 == 2 ? 0.45f : 1));
            for (int q = 0; q < 3; q++) { float z = (rnd(q, k) - 0.5f) * 2 * w, side = q % 2 == 0 ? -0.66f : 0.66f; spark(m, side, top, z, side, 0.2f + rnd(q, k + 1), z + (rnd(q, k + 2) - 0.5f) * 1.8f, 0.6f, 0.04f, k * 7 + q, on); }
            float run = frac(t / 16f); m.light(0, top + 0.22f, mix(-w, w, run), 0.9f, GOLD, on);
        }
        if (t < 14) { dust(m, 0, 0, -w, 1.4f, t / 14, 4, 1, t); dust(m, 0, 0, w, 1.4f, t / 14, 4, 2, t); dust(m, 0, 0, 0, 1.6f, t / 14, 5, 3, t); }
    }

    /** Conduction Field: the ground is laid with copper plate like a great circuit, and every second the charge runs its seams out from the middle. */
    private static void board(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 10) / 10), cell = r / 3.6f;
        for (int i = -4; i <= 3; i++) for (int j = -4; j <= 3; j++) {
            float x = (i + 0.5f) * cell, z = (j + 0.5f) * cell, q = len(x, 0, z); if (q > r * 0.99f) continue;
            float g = ease((t - q * 1.3f) / 5) * left; if (g < 0.05f) continue;
            float flash = Math.max(0, 1 - Math.abs(frac(t / 20f) * r * 1.6f - q) / 0.8f);
            bit(m, ((i * 3 + j * 5) & 7) == 0 ? SLABG : SLAB, x, 0.04f + 0.5f * (1 - g) + 0.14f * flash, z, cell * 0.93f * g, 0, 0, 0);
        }
        float pulse = frac(t / 20f) * r * 1.6f;
        for (int i = -3; i <= 3; i++) for (int s = 0; s < 2; s++) {
            float at = i * cell, half = (float) Math.sqrt(Math.max(0, r * r - at * at)) * ease((t - 3) / 14); if (half < 0.3f) continue;
            line(m, s == 0 ? at : -half, 0.13f, s == 0 ? -half : at, s == 0 ? at : half, 0.13f, s == 0 ? half : at, 0.03f, 0.03f, alpha(DEEP, left), alpha(DEEP, left), true);
            for (int e = -1; e <= 1; e += 2) { float d = e * Math.min(half, pulse); if (pulse < half + 0.5f) line(m, s == 0 ? at : d - e * 0.9f, 0.17f, s == 0 ? d - e * 0.9f : at, s == 0 ? at : d, 0.17f, s == 0 ? d : at, 0.02f, 0.11f, alpha(GOLD, 0), alpha(CORE, left), true); }
        }
        for (int i = 0; i < 6; i++) {
            float a = i * TAU / 6 + 0.25f, g = ease((t - 6 - i) / 8) * left, x = cos(a) * r, z = sin(a) * r; if (g < 0.05f) continue;
            figure(m, COIL, x, -0.1f - 1.9f * (1 - g), z, 0.052f, a, 0, 1);
            float beat = frac(t / 20f); m.halo(x, 2.0f, z, 0.3f, 0.7f, alpha(GOLD, 0.7f * g * (1 - beat)));
            if (beat < 0.45f && i % 2 == (int) (t / 20) % 2) { float b = (i + 1) * TAU / 6 + 0.25f; spark(m, x, 1.95f, z, cos(b) * r, 1.95f, sin(b) * r, 0.14f * r, 0.055f, (int) t * 3 + i, g); }
        }
    }

    /** Copper Tempest: the mast is driven in, plate and ingot are dragged in spirals toward it, and a copper-coloured cloud turns over it. */
    private static void tempest(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 10) / 10), drop = ease(t / 6), y = 10 * (1 - drop) - 0.4f; int k = (int) (t / 2);
        figure(m, MAST, 0, y - 10 * (1 - left), 0, 0.082f, t * 0.01f, 0, 1);
        if (t > 4) { float f = clamp((t - 4) / 12); cracks(m, 0, 0, 0, r * 0.55f, 10, 8, ease(f * 2), left, GOLD); if (f < 1) { toll(m, 0, 0.15f, 0, 0, 1, 0, r * ease(f), 0.2f, 1 - f); dust(m, 0, 0, 0, 2.5f, f, 8, 2, t); } }
        float pull = smooth((t - 8) / 6) * left;
        if (pull > 0.05f) {
            for (int i = 0, n = m.some(22, 10); i < n; i++) { float f = frac(rnd(i, 1) + t / 30f), q = r * (1 - f * f) + 0.7f, a = i * 2.4f + f * 3.5f; bit(m, i % 3 == 0 ? INGOT : i % 3 == 1 ? PLATE + i % 4 : BLOCK + i % 4, cos(a) * q, 0.25f + 1.6f * f * f + 0.2f * sin(t * 0.3f + i), sin(a) * q, (i % 3 == 2 ? 0.3f : 0.42f) * pull * sin(PI * clamp(f * 0.9f + 0.08f)), t * 0.3f + i, t * 0.2f + i, i); }
            for (int c = 0, n = m.some(6, 4); c < n; c++) { for (int i = 0; i <= 10; i++) { float f = i / 10f, q = mix(r, 0.6f, f), a = c * TAU / n + f * 2.4f + t * 0.07f; m.point(cos(a) * q, 0.08f + 0.5f * f * f, sin(a) * q, 0.11f * sin(PI * clamp(f * 0.9f + 0.05f)), alpha(c % 2 == 0 ? GOLD : DEEP, pull * f)); } m.ribbon(RIBBON, true, 0, 0.5f); }
        }
        toll(m, 0, 0.08f, 0, 0, 1, 0, r * 0.99f * ease(t / 8), 0.09f, left);
        float sky = smooth((t - 6) / 12) * left;
        for (int i = 0, n = m.some(16, 8); i < n; i++) { float a = i * 2.4f + t * 0.035f, q = (i < 5 ? 1.2f : 3.4f) * (0.7f + 0.5f * rnd(i, 2)); FlowSoft.puff(m, cos(a) * q, 11.8f + 0.5f * sin(i * 2.0f), sin(a) * q, 1.5f + 0.5f * rnd(i, 3), 0xFF2A140C, 0xFFB86030, 0.85f * sky, i, t); }
        float charge = 0; for (int s = 40; s <= 80; s += 20) charge = Math.max(charge, span(t, s - 14, s - 2, s, s + 8));
        m.halo(0, y + 8.3f, 0, 0.8f, 1.0f + 2.6f * charge, alpha(GOLD, (0.3f + 0.7f * charge) * left));
        if (t > 14) for (int q = 0; q < 3; q++) { float a = q * 2.1f + k * 1.7f; spark(m, 0, y + 8.3f - 0.4f * q, 0, cos(a) * (1.4f + charge), y + 6.0f + rnd(q, k) * 1.4f, sin(a) * (1.4f + charge), 0.7f, 0.04f + 0.04f * charge, k * 5 + q, left * (0.5f + 0.5f * charge)); }
        for (int q = 0; q < 3; q++) if (charge > 0.2f) { float a = q * 2.1f + k; spark(m, cos(a) * 2.6f, 11.4f, sin(a) * 2.6f, 0, y + 8.4f, 0, 1.2f, 0.06f, k * 9 + q, charge * left); }
    }

    /** Plating Restoration over the allies: a ring of bright cut copper runs out to eight blocks, green rust flakes off the ground and gold motes rise. */
    private static void polish(MagicMesh m, float t, float dur, float r) {
        float out = ease(t / 24), left = 1 - smooth((t - dur + 14) / 14), q = r * out;
        for (int i = 0, n = m.some(10, 6); i < n; i++) { float a = i * TAU / n + 0.2f, x = cos(a) * q * 0.97f, z = sin(a) * q * 0.97f, g = span(t, 6 + i, 14 + i, dur - 22 + i, dur - 8 + i); if (g < 0.04f) continue; line(m, x, 0.1f, z, x, 0.1f + 4.0f * g, z, 0.34f * g, 0.02f, alpha(GOLD, g), alpha(CORE, 0), true); bit(m, PLATE, x, 0.9f + 1.4f * g, z, 0.7f * g * left, 0, -a + t * 0.2f, 0); }
        for (int i = 0, n = m.some(30, 16); i < n; i++) { float a = i * TAU / n, pop = Math.max(0, sin(PI * clamp(t / 24f))); bit(m, out < 0.7f && i % 3 == 0 ? SLABG : SLAB, cos(a) * q, 0.05f + 0.35f * pop * (0.5f + 0.5f * rnd(i, 1)), sin(a) * q, 0.62f * left, 0, -a, 0); }
        toll(m, 0, 0.16f, 0, 0, 1, 0, Math.max(0.1f, q - 0.6f), 0.09f, left);
        for (int i = 0, n = m.some(14, 8); i < n; i++) { float a = i * 2.4f, d = Math.min(q, r * (float) Math.sqrt(rnd(i, 2))), f = frac(t / 22f + rnd(i, 3)); bit(m, PLATE + 3, cos(a) * d + 0.4f * sin(f * 9 + i), 2.2f * (1 - f), sin(a) * d, 0.26f * left * out * (1 - smooth((t - 20) / 16)), f * 8, f * 5 + i, f * 4); }
        for (int i = 0, n = m.some(24, 10); i < n; i++) { float a = i * 2.4f + 1, d = Math.min(q, r * (float) Math.sqrt(rnd(i, 4))), f = frac(t / 20f + rnd(i, 5)), c = sin(PI * f) * left * smooth((t - 8) / 10); m.sprite(SPARK, true, cos(a) * d, 0.2f + 2.6f * f, sin(a) * d, 0.28f * c, i, alpha(i % 3 == 0 ? CORE : GOLD, c)); }
    }

    /** Lightning Rod: the rod is driven in from above, its collars fill with charge one after another, and the ground it will strike is marked out. */
    private static void rod(MagicMesh m, float t, float dur, float r) {
        float drop = ease(t / 4), left = 1 - smooth((t - dur + 6) / 6), y = 6 * (1 - drop) - 0.15f; int k = (int) (t / 2);
        figure(m, ROD, 0, y, 0, 0.09f, 0, 0, left);
        if (t > 3) { float f = clamp((t - 3) / 9); if (f < 1) { toll(m, 0, 0.1f, 0, 0, 1, 0, 2.2f * ease(f), 0.14f, 1 - f); chips(m, 0, 0.1f, 0, 1.7f, f, 9, 0.3f, 4, -1); } cracks(m, 0, 0, 0, 2.0f, 8, 12, f * 2, left, GOLD); }
        for (int c = 0; c < 3; c++) { float g = smooth((t - 5 - 4 * c) / 3) * left; if (g > 0) { toll(m, 0, 1.1f + 0.9f * c, 0, 0, 1, 0, 0.75f + 0.35f * (1 - g), 0.11f, g); m.halo(0, 1.1f + 0.9f * c, 0, 0.3f, 0.75f, alpha(GOLD, 0.45f * g)); } }
        for (int i = 0, n = m.some(16, 10); i < n; i++) { float a = i * TAU / n + 0.1f, g = ease((t - 4) / 8) * left, q = r * 0.98f * g; if (g < 0.05f) continue; bit(m, SLAB, cos(a) * q, 0.05f, sin(a) * q, 0.6f * g, 0, -a, 0); if ((i + k) % 3 == 0 && t > 10) spark(m, cos(a) * q, 0.1f, sin(a) * q, cos(a) * q * 0.55f, 0.15f, sin(a) * q * 0.55f, 0.6f, 0.035f, k + i, left); }
        float gather = smooth((t - 12) / 8) * left; if (gather > 0.05f) for (int q = 0; q < 5; q++) { float a = q * 1.26f + k; spark(m, cos(a) * r * 0.55f * (1.2f - gather), 0.2f, sin(a) * r * 0.55f * (1.2f - gather), 0, y + 4.8f, 0, 0.9f, 0.035f, k * 5 + q, gather); }
    }

    // ------------------------------------------------------------------ on a body or a blow
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        switch (spell) {
            case 0 -> knell(m, t, dur, p);
            case 1 -> jaws(m, t, dur, p);
            case 2 -> slam(m, t, dur, p);
            case 4 -> ages(m, t, dur, p);
            case 5 -> arrive(m, t, dur, p);
            case 6 -> coils(m, t, dur, p);
            case 7 -> armour(m, t, dur, p);
            case 8 -> upheave(m, t, dur, p);
            case 9 -> square(m, t, dur, p);
            case 10 -> strikeDown(m, t, dur, p);
            case 11 -> beat(m, t, dur, p);
            case 12 -> crackle(m, t, dur, p);
            case 13 -> spring(m, t, dur, p);
            case 14 -> discharge(m, t, dur, p);
            default -> { return false; }
        }
        return true;
    }

    /** The bell the strike rings: eight-sided, hung above the foe's head, swinging, then coming apart. */
    private static void bell(MagicMesh m, float t, float h, float p) {
        float grow = ease(t / 3), left = 1 - smooth((h - 0.65f) / 0.35f), s = Math.min(1.2f, p * 1.15f) * (0.4f + 0.6f * grow), swing = 0.38f * sin(t * 0.8f) * (1 - h);
        float ax = sin(swing) * 0.4f, ay = 1, az = sin(swing), l = len(ax, ay, az); ax /= l; ay /= l; az /= l;
        float y = 0.75f + 0.5f * (1 - grow);
        profile(HOT); turn(-0.10f * s, 1.75f * s, DARK, HOT); turn(0.25f * s, 1.55f * s, DEEP, COPPER); turn(0.6f * s, 1.15f * s, DARK, COPPER); turn(1.6f * s, 0.95f * s, DARK, COPPER); turn(2.0f * s, 0.6f * s, DARK, HOT); turn(2.15f * s, 0.12f * s, DARK, COPPER);
        lathe(m, 0, y, 0, ax, ay, az, 8, 0.4f, left);
        profile(); turn(0, 1.8f * s, GOLD, CORE); turn(0.18f * s, 1.7f * s, DEEP, GOLD); lathe(m, 0, y - 0.14f * s, 0, ax, ay, az, 8, 0.4f, left);
        axes(ax, ay, az); float ux = F[3], uy = F[4], uz = F[5], vx = F[6], vy = F[7], vz = F[8];      // ribs down the eight corners, so it reads as cast facets
        for (int i = 0; i < 8; i++) { float a = 0.4f + i * TAU / 8, ox = ux * cos(a) + vx * sin(a), oy = uy * cos(a) + vy * sin(a), oz = uz * cos(a) + vz * sin(a);
            for (int j = 0; j < 2; j++) { float h0 = (j == 0 ? 0.2f : 0.6f) * s, h1 = (j == 0 ? 0.6f : 1.65f) * s, r0 = (j == 0 ? 1.62f : 1.19f) * s, r1 = (j == 0 ? 1.19f : 0.98f) * s;
                bar(m, ax * h0 + ox * r0, y + ay * h0 + oy * r0, az * h0 + oz * r0, ax * h1 + ox * r1, y + ay * h1 + oy * r1, az * h1 + oz * r1, 0.07f * s * left, BLOODRED, COPPER, 1); } }
        bar(m, ax * 2.1f * s, y + ay * 2.1f * s, az * 2.1f * s, ax * 2.7f * s, y + ay * 2.7f * s, az * 2.7f * s, 0.2f * s * left, DARK, COPPER, 1);
    }

    /** Where the Copper Strike ends: it rings like a bell, rings of copper going out three ways, and breaks into ingots. */
    private static void knell(MagicMesh m, float t, float dur, float p) {
        float h = clamp(t / dur), left = 1 - smooth((h - 0.6f) / 0.4f), r = 2.0f * p;
        m.halo(0, 0, 0, 1, 1.6f * r, alpha(DEEP, 0.7f * left));
        m.light(0, 0, 0, 1.7f * r, GOLD, clamp(1 - h * 3));
        float shake = 0.25f * sin(t * 2.4f) * (1 - h);
        bell(m, t, h, p);
        PaintFigure.rest(); PaintFigure.bend(0, shake, shake * 0.6f, t * 0.15f); figure(m, CLAPPER, 0, -0.1f - 0.9f * smooth((h - 0.3f) / 0.5f), 0, 0.085f * Math.min(1.2f, p) * (1 - smooth((h - 0.75f) / 0.25f)), PI / 2, 0.5f * smooth((h - 0.25f) / 0.4f), 1);
        for (int k = 0; k < 3; k++) { float f = clamp((h - 0.12f * k) * 1.7f); if (f <= 0 || f >= 1) continue; toll(m, 0, 0, 0, k == 0 ? 1 : 0, k == 1 ? 1 : 0.25f, k == 2 ? 1 : 0, r * (0.4f + 1.25f * ease(f)), 0.3f * p, 1 - f); }
        chips(m, 0, -0.2f, 0, 1.5f * r, h * 1.1f, 16, 0.6f, 3, 0);
        for (int i = 0; i < 5; i++) { float a = i * TAU / 5 + 0.4f, q = r * (0.5f + 0.5f * ease(h * 2)); arc(m, 0, 0, 0, cos(a) * q, 1.3f * q * sin(a * 2 + 1) + 0.6f, sin(a) * q, 6, 0.8f, 0.09f * p, (int) t * 3 + i, 1, clamp(1.3f - 2 * h), DEEP, GOLD, CORE); }
        for (int i = 0, n = m.some(10, 6); i < n; i++) { float a = way(i, n, 0), b = way(i, n, 1), c = way(i, n, 2), d0 = r * (0.5f + ease(h * 2)), d1 = d0 + r * 0.9f * Math.max(0, 1 - h * 2.2f); if (h < 0.45f) line(m, a * d0, b * d0, c * d0, a * d1, b * d1, c * d1, 0.13f * p, 0.005f, alpha(CORE, 1 - h), alpha(GOLD, 1 - h), true); }
    }

    /** Conduction Arc's mark on each foe: two clamp jaws of copper bite shut on it and the charge crosses between them and leaps upward. */
    private static void jaws(MagicMesh m, float t, float dur, float p) {
        float h = clamp(t / dur), shut = ease(t / 3), left = 1 - smooth((h - 0.65f) / 0.35f), z = mix(2.8f, 1.35f, shut) + 0.5f * smooth((h - 0.65f) / 0.35f); int k = (int) t;
        for (int s = -1; s <= 1; s += 2) { PaintFigure.rest(); figure(m, JAW, 0, 0.1f, s * z, 0.078f, s > 0 ? 0 : PI, 0, left); }
        if (t >= 2) {
            float f = (t - 2) / (dur - 2); if (f < 0.5f) toll(m, 0, 0, 0, 0, 1, 0, 0.6f + 1.6f * ease(f * 2), 0.1f, 1 - f * 2);
            for (int q = 0; q < 3; q++) spark(m, 0, -0.55f + 0.7f * q, -z + 0.55f, 0, -0.55f + 0.7f * q, z - 0.55f, 1.0f, 0.09f, k * 7 + q, left);
            arc(m, 0, 0.3f, 0, 0.4f * sin(k), 0.8f + 3.4f * ease(f * 1.6f), 0.4f * cos(k), 9, 1.2f, 0.14f, k * 3, 1, left, DEEP, GOLD, CORE);
            chips(m, 0, 0, 0, 2.0f, f, 9, 0.4f, 7, 0);
        }
        m.light(0, 0, 0, 2.0f, GOLD, span(t, 1, 3, 4, dur - 2));
    }

    /** Red Shine Mace lands: the head stands buried in the ground where it fell, shining, and the red goes out of it in a wave. +x is where the caster looks. */
    private static void slam(MagicMesh m, float t, float dur, float p) {
        float h = clamp(t / dur), left = 1 - smooth((h - 0.68f) / 0.32f), floor = -1.0f, s = 0.095f * p, shake = 0.06f * sin(t * 3) * Math.max(0, 1 - h * 3), dx = 0.36f, dy = -0.93f;
        float hx = shake, hy = floor + 0.85f * p, gx = hx - dx * 4.4f, gy = hy - dy * 4.4f;
        if (left > 0.04f) {
            shaft(m, gx, gy, 0, hx - dx * p, hy - dy * p, 0, p * left);
            line(m, gx, gy, 0, hx, hy, 0, 0.04f, 0.3f * p, alpha(RED, 0), alpha(RED, left), true);
            m.halo(hx, hy, 0, p, 2.6f * p, alpha(RED, 0.8f * left));
            PaintFigure.rest(); PaintFigure.bend(0, 0, 0, (float) Math.atan2(-dx, dy)); figure(m, MACE, hx, hy + 0.2f - 0.2f * smooth(h * 8), 0, s, 0, 0, left);
        }
        m.light(0, floor + 0.6f, 0, 3.2f * p, RED, clamp(1 - h * 3.2f));
        float shine = span(t, 0, 2, dur * 0.4f, dur * 0.75f); if (shine > 0.04f) for (int i = -1; i <= 1; i++) { line(m, i * 0.4f, floor, i * 2.4f, i * 1.1f, floor + (i == 0 ? 7 : 5.5f) * ease(t / 4), i * 3.8f, (i == 0 ? 1.0f : 0.8f) * p * shine, 0.02f, alpha(RED, shine), alpha(HOT, 0), true); }
        float f = clamp(h * 2.4f);
        if (f < 1) {
            for (int k = 0; k < 2; k++) toll(m, 0, floor + 0.2f + 0.9f * k, 0, 0, 1, 0, 2.5f * p * ease(f) * (1 - 0.3f * k), 0.2f, 1 - f);
            for (int i = 0, n = m.some(12, 8); i < n; i++) { float a = i * TAU / n, c = cos(a), d = sin(a), q = p * (1.0f + 1.9f * ease(f)); m.point(c * q, floor, d * q, 0.3f * p * (1 - f), alpha(BLOODRED, 1)); m.point(c * q * 1.12f, floor + 1.1f * p * (1 - f) + 0.2f, d * q * 1.12f, 0.2f * p * (1 - f), alpha(RED, 1 - f)); m.point(c * q * 1.3f, floor + 2.2f * p * (1 - f), d * q * 1.3f, 0.01f, alpha(HOT, 1 - f)); m.ribbon(FLAME, true, 1, t * 0.1f + i); }
        }
        chips(m, 0, floor + 0.2f, 0, 2.6f * p, h * 1.15f, 14, 0.45f, 5, -1);
        for (int i = 0, n = m.some(12, 6); i < n; i++) { float a = i * 2.4f, g = frac(h * 1.6f + rnd(i, 6)), q = p * (0.4f + 1.8f * rnd(i, 7)), c = sin(PI * g) * left; m.sprite(SPARK, true, cos(a) * q, floor + 3.2f * g, sin(a) * q, 0.32f * c, i + t * 0.2f, alpha(HOT, c)); }
    }

    /** Verdigris Blight's opening: a great block of fresh copper stands, ages to green in a heartbeat and bursts into flakes and dust. */
    private static void ages(MagicMesh m, float t, float dur, float p) {
        float grow = ease(t / 3), size = 2.3f * p * grow, floor = -1.0f, y = floor + 1.5f * p;
        if (t < 11) {
            int age = Math.min(3, (int) (Math.max(0, t - 1) / 2.6f)); float swell = 1 + 0.12f * smooth((t - 8) / 3);
            bit(m, BLOCK + age, 0, y, 0, size * swell, 0, 0.7f + t * 0.03f, 0);
            for (int i = 0; i < 8; i++) { float a = i * TAU / 8 + t * 0.2f, q = size * 1.15f; bit(m, BLOCK + Math.min(3, age + i % 2), cos(a) * q, y + sin(a * 2 + t * 0.3f) * 0.3f, sin(a) * q, 0.36f * p, t * 0.2f + i, a, 0); }
            if (age > 0) toll(m, 0, y, 0, 0, 1, 0, size * (0.9f + 0.4f * frac(t / 2.6f)), 0.08f, 1 - frac(t / 2.6f));
        } else {
            float f = (t - 11) / (dur - 11);
            chips(m, 0, y - 0.6f, 0, 3.0f * p, f, 22, 0.75f * p, 9, 3);
            for (int i = 0, n = m.some(12, 7); i < n; i++) { float a = i * 2.4f, q = p * (0.4f + 2.2f * ease(f)) * (0.5f + 0.6f * rnd(i, 1)); FlowSoft.puff(m, cos(a) * q, y - 0.5f + 1.4f * f * rnd(i, 2), sin(a) * q, (0.7f + 0.8f * f) * p, 0xFF15443A, 0xFF7FE0B8, 0.9f * (1 - f), i, t); }
            toll(m, 0, floor + 0.15f, 0, 0, 1, 0, 3.6f * p * ease(f), 0.2f * p, 1 - f);
            for (int i = 0; i < 8; i++) { float a = i * TAU / 8, b = 0.5f + 0.4f * (i % 2), q = 3.2f * p * ease(f); line(m, cos(a) * q * 0.4f, y + sin(b) * q * 0.4f, sin(a) * q * 0.4f, cos(a) * q, y + sin(b) * q, sin(a) * q, 0.01f, 0.16f * (1 - f), alpha(RUSTD, 1 - f), alpha(RUST, 1 - f), true); }
        }
        m.halo(0, y, 0, p, 2.4f * p, alpha(RUST, 0.6f * span(t, 2, 9, 12, 18)));
    }

    /** Rail Dash's end: two charged wheels spin up beside the legs, and the quickness stays in them as streaks. */
    private static void arrive(MagicMesh m, float t, float dur, float p) {
        float h = clamp(t / dur), left = 1 - smooth((h - 0.6f) / 0.4f), floor = -1.0f, grow = ease(t / 4) * left;
        for (int s = -1; s <= 1; s += 2) {
            hoop(m, 0, floor + 0.85f, s * 1.15f, 0.55f, 0, -s * 0.83f, 0.85f * grow, 0.16f, 0.11f, t * 0.9f, 14, DARK, COPPER, 1);
            for (int i = 0; i < 4; i++) { float a = i * TAU / 4 + t * 0.9f; bar(m, 0, floor + 0.85f, s * 1.15f, cos(a) * 0.66f * grow, floor + 0.85f + sin(a) * 0.8f * grow, s * 1.15f + s * cos(a) * 0.44f * grow, 0.07f * grow, DARK, COPPER, 1); }
            for (int i = 0; i < 3; i++) line(m, -0.3f - 2.6f * h, floor + 0.3f + 0.45f * i, s * (1.0f + 0.15f * i), -2.2f - 3.0f * h, floor + 0.3f + 0.45f * i, s * (1.2f + 0.2f * i), 0.09f * left, 0.005f, alpha(GOLD, left), alpha(DEEP, 0), true);
            spark(m, 0, floor + 0.1f, s * 1.15f, 0.5f * sin(t), floor + 2.9f, s * 1.8f, 0.9f, 0.08f, (int) t * 3 + s, left);
        }
        float f = clamp(h * 2.2f); if (f < 1) { toll(m, 0, floor + 0.1f, 0, 0, 1, 0, 0.6f + 2.6f * p * ease(f), 0.16f, 1 - f); chips(m, 0, floor + 0.1f, 0, 2.0f, f, 10, 0.3f, 2, 0); }
    }

    /** Galvanic Edge: two wound coils spin up at either side, throw an arch of current over the caster's head, and pour it down into the hands. */
    private static void coils(MagicMesh m, float t, float dur, float p) {
        float up = ease(t / 5), in = smooth((t - dur * 0.62f) / (dur * 0.3f)), left = 1 - smooth((t - dur + 5) / 5), floor = -1.0f, z = mix(1.65f, 0.55f, in), s = 0.055f * mix(1, 0.4f, in) * left; int k = (int) t;
        float top = floor - 2 * (1 - up) + 33 * 0.055f + 0.3f * in;
        for (int e = -1; e <= 1; e += 2) {
            figure(m, COIL, 0, floor - 2 * (1 - up) + 0.9f * in, e * z, s, t * (0.2f + 0.05f * t), 0, 1);
            for (int i = 0; i < 2; i++) toll(m, 0, floor + 0.5f + 0.9f * frac(t / 9f + i * 0.5f) + 0.6f * in, e * z, 0, 1, 0, 0.65f, 0.055f, (1 - frac(t / 9f + i * 0.5f)) * up * left * (1 - in));
            if (t > 6) spark(m, 0, top, e * z, 0.3f, -0.15f, e * 0.55f, 0.6f, 0.055f, k * 3 + e, left);
            float hand = smooth((t - dur * 0.55f) / 6) * left; if (hand > 0.05f) { m.light(0.25f, -0.2f, e * 0.55f, 0.55f, GOLD, hand); for (int i = 0; i < 3; i++) toll(m, 0.2f, -0.45f + 0.2f * i, e * 0.55f, 0, 1, 0, 0.22f, 0.04f, hand); }
        }
        float on = span(t, 4, 7, dur - 9, dur - 3);
        if (on > 0.05f) for (int q = 0; q < 2; q++) { if (q == 0) { for (int i = 0; i <= 14; i++) { float f = i / 14f; m.point(0, top + sin(PI * f) * 1.7f, mix(-z, z, f), 0.09f, alpha(COPPER, on)); } m.ribbon(RIBBON, false, 0, 0.5f); } float px = 0, py = top, pz = -z; for (int i = 1; i <= 4; i++) { float f = i / 4f, qy = top + sin(PI * f) * (1.7f - 1.0f * q), qz = mix(-z, z, f), qx = (rnd(i, k + q) - 0.5f) * 0.5f; if (i == 4) { qx = 0; qy = top; } spark(m, px, py, pz, qx, qy, qz, 0.45f, 0.055f - 0.015f * q, k * 7 + i + q * 9, on); px = qx; py = qy; pz = qz; } }
        float f = clamp(t / 12); if (f < 1) toll(m, 0, floor + 0.1f, 0, 0, 1, 0, 2.3f * ease(f), 0.14f, 1 - f);
        for (int i = 0, n = m.some(14, 8); i < n; i++) { float g = frac(t / 14f + rnd(i, 1)), a = i * 2.4f + g * 3, q = 1.3f * (1 - g) + 0.4f, c = sin(PI * g) * left; m.sprite(SPARK, true, cos(a) * q, floor + 2.4f * g, sin(a) * q, 0.2f * c, i, alpha(GOLD, c)); }
    }

    /** Copper Plating: plates fly in from all round, clap together into a shell about the body, the seams are welded, and it settles onto the skin. */
    private static void armour(MagicMesh m, float t, float dur, float p) {
        float left = 1 - smooth((t - dur + 5) / 5), settle = smooth((t - dur * 0.6f) / (dur * 0.3f));
        for (int i = 0; i < 16; i++) {
            int row = i / 8, j = i % 8; float land = 7 + j * 0.8f + row * 1.5f, in = ease((t - land + 7) / 7), a = j * TAU / 8 + row * TAU / 16 + 0.2f;
            float q = mix(3.2f, mix(0.95f, 0.58f, settle), in), y = mix(row == 0 ? -1.4f : 1.2f, row == 0 ? -0.62f : 0.02f, in), spin = (1 - in) * 7;
            if (t < land - 7) continue;
            if (in < 0.95f) line(m, cos(a) * q, y, sin(a) * q, cos(a) * (q + 1.3f * (1 - in)), y + (row == 0 ? -0.2f : 0.5f) * (1 - in), sin(a) * (q + 1.3f * (1 - in)), 0.16f, 0.01f, alpha(GOLD, 1), alpha(DEEP, 0), true);
            bit(m, PLATE + (t < land && i % 5 == 0 ? 1 : 0), cos(a) * q, y, sin(a) * q, mix(0.85f, 0.48f, settle) * left, spin, PI / 2 - a + spin, spin * 0.5f);
            if (t > land && t < land + 4) { float f = (t - land) / 4; m.light(cos(a) * q, y, sin(a) * q, 0.7f, GOLD, 1 - f); sparks(m, cos(a) * q * 1.05f, y, sin(a) * q * 1.05f, 0.9f, f, 5, i, CORE, GOLD); }
        }
        for (int e = -1; e <= 1; e += 2) { float in = ease((t - 9) / 8), z = e * mix(3.0f, mix(0.95f, 0.6f, settle), in); if (t > 2) { bit(m, BLOCK, 0, mix(1.8f, 0.14f, in), z, 0.45f * left, (1 - in) * 5, (1 - in) * 6, e * 0.35f); bit(m, PLATE, 0, mix(2.1f, 0.38f, in), z, 0.55f * left, PI / 2 + e * 0.35f, (1 - in) * 4, 0); } }
        for (int e = -1; e <= 1; e += 2) { float in = ease((t - 3) / 9), z = e * mix(3.4f, 0.82f, in), y = mix(1.9f, 0.46f, in); bit(m, BLOCK, 0, y, z, 0.66f * left, (1 - in) * 5, (1 - in) * 4, e * 0.25f); bit(m, PLATE, 0, y + 0.36f, z + e * 0.14f, 0.74f * left, PI / 2 + e * 0.45f, (1 - in) * 6, 0); }
        if (t > 14 && left > 0.05f) {                                                        // the welding point runs round the seam
            float run = (t - 14) / 10f, q = mix(0.95f, 0.58f, settle) + 0.08f;
            if (run < 1) { float a = run * TAU; m.light(cos(a) * q, -0.3f, sin(a) * q, 0.8f, CORE, 1); sparks(m, cos(a) * q, -0.3f, sin(a) * q, 1.1f, frac(run * 5), 7, (int) (run * 5), CORE, GOLD); }
            for (int i = 0; i <= 24; i++) { float a = TAU * i / 24 * Math.min(1, run); m.point(cos(a) * q, -0.3f, sin(a) * q, 0.06f, alpha(GOLD, left)); }
            m.ribbon(RIBBON, true, 0, 0.5f);
        }
        float f = clamp((t - 24) / (dur - 24)); if (f > 0 && f < 1) { for (int i = 0; i < 3; i++) toll(m, 0, -0.9f + 0.65f * i, 0, 0, 1, 0, 0.75f + 1.7f * ease(f) * (i == 1 ? 1 : 0.7f), 0.14f, 1 - f);
            for (int i = 0; i < 8; i++) { float a = i * TAU / 8 + 0.4f, q = 0.7f + 2.0f * ease(f); bit(m, INGOT, cos(a) * q, -0.3f + 0.7f * sin(PI * f) * (i % 2 == 0 ? 1 : -0.6f), sin(a) * q, 0.34f * (1 - f), f * 8, a, f * 5); } m.light(0, -0.2f, 0, 1.8f, COPPER, 1 - f); }
    }

    /** Copper Bulwark breaking out of the ground: the earth splits along its line and copper is thrown up. +x is where the caster looks. */
    private static void upheave(MagicMesh m, float t, float dur, float p) {
        float h = clamp(t / dur), left = 1 - smooth((h - 0.6f) / 0.4f), floor = -1.4f;                 // sent from inside the wall, so it is lifted: thrown high to clear it
        for (int i = -3; i <= 3; i++) {
            float z = i * 0.9f, g = sin(PI * clamp(h * 1.15f - 0.03f * Math.abs(i)));
            for (int e = -1; e <= 1; e += 2) bit(m, e * i % 2 == 0 ? SLAB : BLOCK + (i + 3) % 3, e * (0.6f + 1.3f * ease(h)), floor + 0.3f + 3.9f * g * (0.55f + 0.45f * rnd(i + 4, e + 2)), z, 0.72f * left, h * 7 * e, h * 4 + i, h * 5);
            if (h < 0.45f) spark(m, 0, floor + 0.2f, z - 0.45f, 0, floor + 0.2f, z + 0.45f, 0.7f, 0.09f, (int) t * 3 + i, 1 - h * 2);
        }
        float up = ease(h * 4) * left; for (int e = -1; e <= 1; e += 2) { line(m, 0, floor, e * 3.1f, 0, floor + 5.5f * ease(h * 4), e * 3.1f, 0.5f * up, 0.02f, alpha(GOLD, up), alpha(DEEP, 0), true); toll(m, 0, floor + 3.5f * ease(h * 2), e * 3.1f, 0, 1, 0, 0.9f, 0.13f, left); }
        line(m, 0, floor + 0.1f, -3.2f * ease(h * 4), 0, floor + 0.1f, 3.2f * ease(h * 4), 0.3f * left, 0.3f * left, alpha(GOLD, left), alpha(GOLD, left), true);
        m.light(0, floor + 1.5f, 0, 3.0f, GOLD, clamp(1 - h * 3));
        dust(m, 0, floor, -1.8f, 1.5f, h, 5, 1, t); dust(m, 0, floor, 1.8f, 1.5f, h, 5, 2, t);
    }

    /** Conduction Field's beat: a square wave of current runs out over the plates. */
    private static void square(MagicMesh m, float t, float dur, float p) {
        float h = clamp(t / dur), left = 1 - smooth((h - 0.65f) / 0.35f), up = ease(t / 3), r = 0.95f * p * (0.7f + 0.3f * up), floor = -0.95f, top = floor + 4.4f * up; int k = (int) t;
        for (int i = -1; i <= 1; i++) for (int j = -1; j <= 1; j++) bit(m, (i + j) % 2 == 0 ? SLAB : SLABG, i * r * 0.55f, floor + 0.06f + 0.25f * sin(PI * clamp(h * 2 - 0.1f * (i + j + 2))), j * r * 0.55f, r * 0.55f * left, 0, 0, 0);
        for (int c = 0; c < 4; c++) { float a = c * TAU / 4 + TAU / 8, x = cos(a) * r, z = sin(a) * r, b = a + TAU / 4;
            bar(m, x, floor, z, x, floor + 2.6f * up, z, 0.18f * left, DARK, COPPER, 1); bit(m, BLOCK, x, floor + 2.75f * up, z, 0.62f * left, 0, a, 0);
            arc(m, x, floor + 2.75f * up, z, 0, top, 0, 6, 0.45f, 0.09f, k * 5 + c, 1, left, DEEP, GOLD, CORE);
            arc(m, x, floor + 2.75f * up, z, cos(b) * r, floor + 2.75f * up, sin(b) * r, 6, 0.4f, 0.06f, k * 9 + c, 1, left, DEEP, GOLD, CORE); }
        m.light(0, top, 0, 1.5f, CORE, left); if (t > 2) arc(m, 0, top, 0, 0, floor, 0, 8, 0.6f, 0.13f, k * 3, 1, left, DEEP, GOLD, CORE);
    }

    /** Copper Tempest's stroke: the charge leaves the foot of the mast along the ground in ten forks to seven blocks, and stands up in pillars. */
    private static void strikeDown(MagicMesh m, float t, float dur, float p) {
        float h = clamp(t / dur), left = 1 - smooth((h - 0.45f) / 0.55f), out = ease(h * 3.5f), r = 2.5f * p, floor = -0.9f; int k = (int) (t * 0.7f);
        m.light(0, floor + 1, 0, 4.5f, GOLD, clamp(1 - h * 2.5f));
        for (int i = 0; i < 10; i++) { float a = i * TAU / 10 + 0.3f * rnd(i, k), q = r * out * (0.75f + 0.25f * rnd(i, 1)), x = cos(a) * q, z = sin(a) * q; arc(m, 0, floor + 0.6f, 0, x, floor + 0.15f, z, 8, 1.3f, 0.10f, k * 9 + i, 1, left, DEEP, GOLD, CORE); if (i % 2 == 0 && out > 0.6f) { arc(m, x, floor, z, x * 1.02f, floor + 5.5f * left, z * 1.02f, 7, 1.3f, 0.13f, k * 5 + i, 1, left, DEEP, GOLD, CORE); line(m, x, floor, z, x, floor + 4.0f * left, z, 0.45f * left, 0.02f, alpha(GOLD, 0.8f * left), alpha(DEEP, 0), true); } }
        line(m, 0, floor, 0, 0, floor + 9 * ease(h * 4), 0, 1.5f * clamp(1 - h * 1.6f), 0.3f, alpha(GOLD, clamp(1 - h * 1.6f)), alpha(DEEP, 0), true);
        float f = clamp(h * 1.8f); if (f < 1) { toll(m, 0, floor + 0.2f, 0, 0, 1, 0, r * ease(f), 0.26f, 1 - f); toll(m, 0, floor + 2.5f, 0, 0, 1, 0, r * 0.45f * ease(f), 0.14f, 1 - f); }
        chips(m, 0, floor + 0.2f, 0, 3.6f, h, 14, 0.45f, 6, -1);
    }

    /** Plating Restoration on the caster: a smith's hammer beats three dented plates flat, one after another, and a white polish runs over them. */
    private static void beat(MagicMesh m, float t, float dur, float p) {
        float left = 1 - smooth((t - dur + 7) / 7), floor = -1.0f;
        for (int i = 0; i < 3; i++) {
            float a = i == 0 ? 1.55f : i == 1 ? -1.55f : 0.25f, ox = cos(a), oz = sin(a), in = ease(t / 4), px = ox * 1.8f, pz = oz * 1.8f, py = (i == 2 ? 1.15f : 0.35f) - 0.5f * (1 - in), hit = 9 + i * 5, flat = smooth((t - hit) * 2);
            bit(m, PLATE + (t < hit ? 2 : 0), px, py, pz, 1.45f * in * left, PI / 2 + (1 - flat) * 0.45f, -a, (1 - flat) * 0.4f);
            float back = 1 - ease((t - hit + 6) / 3), down = ease((t - hit + 3) / 3), up = smooth((t - hit - 2) / 4), th = 1.5f * (t < hit ? 1 - down * down : up) + 0.04f;
            if (t > hit - 7 && t < hit + 7) { float gx = px + ox * 1.1f, gz = pz + oz * 1.1f, hx = gx - ox * cos(th) * 1.1f, hz = gz - oz * cos(th) * 1.1f, hy = py + 0.5f + sin(th) * 1.1f; PaintFigure.rest(); figure(m, HAMMER, hx, hy, hz, 0.095f * (1 - back) * (1 - smooth((t - hit - 4) / 3)), (float) Math.atan2(-ox, -oz), -th, 1); }
            float f = (t - hit) / 8f; if (f > 0 && f < 1) { m.light(px, py, pz, 1.3f, CORE, 1 - f); sparks(m, px, py + 0.1f, pz, 1.6f, f, 12, i * 5, CORE, GOLD); toll(m, px, py, pz, 0, 1, 0, 0.3f + 0.9f * ease(f), 0.09f, 1 - f); }
        }
        for (int i = 0, n = m.some(10, 6); i < n; i++) { float g = frac(t / 16f + rnd(i, 9)), a = i * 2.4f, c = sin(PI * g) * left * smooth((t - 14) / 8); m.sprite(SPARK, true, cos(a) * 1.3f, floor + 3.2f * g, sin(a) * 1.3f, 0.26f * c, i, alpha(GOLD, c)); }
        float gleam = clamp((t - 22) / 12f);
        if (gleam > 0 && gleam < 1) { float y = floor + 2.6f * gleam; toll(m, 0, y, 0, 0, 1, 0, 1.7f, 0.13f, sin(PI * gleam)); for (int i = 0; i < 10; i++) { float a = i * TAU / 10 + t * 0.1f; m.sprite(SPARK, true, cos(a) * 1.7f, y + 0.4f * sin(i * 3.0f), sin(a) * 1.7f, 0.38f * sin(PI * gleam), i, alpha(CORE, sin(PI * gleam))); } }
        for (int i = 0, n = m.some(12, 6); i < n; i++) { float g = clamp((t - 9 - (i % 3) * 5) / 14f), a = (i % 3 == 0 ? 1.55f : i % 3 == 1 ? -1.55f : 0.25f) + (rnd(i, 3) - 0.5f) * 1.2f, q = 1.8f + 0.9f * g; if (g > 0 && g < 1) bit(m, PLATE + 3, cos(a) * q, -0.35f + 1.2f * g - 2.0f * g * g, sin(a) * q, 0.22f * (1 - g), g * 8, g * 6 + i, 0); }
    }

    /** Spark Coil's end: the cage flies apart and the sparks fork out to all sides. */
    private static void crackle(MagicMesh m, float t, float dur, float p) {
        float h = clamp(t / dur), left = 1 - smooth((h - 0.55f) / 0.45f), r = 2.5f * p * ease(h * 3), floor = -1.0f; int k = (int) t;
        m.light(0, 0, 0, 2.8f * p, GOLD, clamp(1 - h * 2.5f));
        for (int i = 0; i < 3; i++) { float a = i * 2.1f, d = 1.6f * p * ease(h * 1.6f); hoop(m, cos(a) * d, Math.max(floor + 0.1f, 0.6f * d - 2.6f * h * h), sin(a) * d, sin(a + h * 6), cos(h * 5 + i), cos(a), 0.7f * p, 0.09f * left, 0.055f * left, t, 14, DARK, COPPER, left); }
        for (int i = 0, n = m.some(10, 7); i < n; i++) { float a = way(i, n, 0), b = way(i, n, 1), c = way(i, n, 2), q = r * (0.9f + 0.4f * rnd(i, k)); arc(m, 0, 0, 0, a * q, Math.max(floor, b * q), c * q, 7, 1.0f * p, 0.07f * p, k * 9 + i, 1, left, DEEP, GOLD, CORE); }
        toll(m, 0, 0, 0, 1, 0.6f, 0.4f, r * 0.85f, 0.11f, clamp(1 - h * 1.6f));
        chips(m, 0, -0.3f, 0, 2.2f * p, h, 10, 0.28f, 8, 0);
        float up = ease(t / 6), tall = 4.2f * up, gone = 1 - smooth((h - 0.65f) / 0.35f); copper();
        if (gone > 0.04f && tall > 0.3f) { for (int i = 0; i < 40; i++) { float f = i / 39f, a = f * 5 * TAU - t * 0.6f, q = p * (1.45f - 0.55f * f); X[i] = cos(a) * q; Z[i] = sin(a) * q; Y[i] = floor + tall * f; W[i] = 0.15f * gone; } rope(m, 40, 4, 1);
            float ty = floor + tall + 0.3f; bit(m, BLOCK, 0, ty, 0, 0.7f * gone, t * 0.5f, t * 0.8f, 0); m.light(0, ty, 0, 1.4f, CORE, gone); for (int i = 0; i < 6; i++) { float a = i * TAU / 6 + k; spark(m, 0, ty, 0, cos(a) * 1.7f * p, ty + 0.2f + 0.7f * rnd(i, k), sin(a) * 1.7f * p, 0.6f, 0.07f, k * 11 + i, gone); } }
    }

    /** Voltaic Pulse: a great coil spring lies round the body and leaps outward to five blocks, the ground's copper lighting as it passes. */
    private static void spring(MagicMesh m, float t, float dur, float p) {
        float h = clamp(t / dur), out = ease(h * 1.45f), left = 1 - smooth((h - 0.65f) / 0.35f), floor = -1.0f, r = mix(0.9f, 2.5f * p, out), coil = 0.8f * (1 - 0.35f * out); int k = (int) t; copper();
        if (left > 0.04f) for (int part = 0; part < 3; part++) {
            for (int i = 0; i < 40; i++) { float f = (part + i / 39f) / 3f, a = f * TAU, b = f * 20 * TAU + t * 0.8f, q = r + cos(b) * coil; X[i] = cos(a) * q; Z[i] = sin(a) * q; Y[i] = floor + coil + 0.05f + sin(b) * coil; W[i] = 0.12f * left; }
            rope(m, 40, 4, 1);
        }
        for (int i = 0, n = m.some(12, 8); i < n; i++) { float a = i * TAU / n + 0.1f * k, b = a + TAU / n; spark(m, cos(a) * r, floor + coil * 1.8f, sin(a) * r, cos(b) * r, floor + coil * 1.8f, sin(b) * r, 0.5f, 0.06f, k * 7 + i, left); }
        for (int i = 0, n = m.some(10, 6); i < n; i++) { float a = i * TAU / n + 0.3f, q = 2.5f * p * (i % 2 == 0 ? 0.62f : 0.95f), lit = smooth((r - q + 0.6f) * 1.5f), jump = sin(PI * clamp((out - q / (2.6f * p)) * 2.5f)); bit(m, BLOCK + (i % 3 == 0 ? 2 : 0), cos(a) * q, floor + 0.05f + 0.9f * jump, sin(a) * q, 0.42f * lit * left, jump * 2, a, jump); }
        float f = clamp(h * 1.6f); if (f < 1) { ripple(m, 0, floor + 0.05f, 0, 0, 1, 0, 2.8f * p, f, GOLD); toll(m, 0, floor + 0.08f, 0, 0, 1, 0, 2.6f * p * ease(f), 0.14f, 1 - f); }
        m.light(0, 0, 0, 1.6f, GOLD, clamp(1 - h * 4));
    }

    /** Lightning Rod's discharge: the sky stroke comes down the rod and springs off its tip to the ground in a cage four and a half blocks wide. */
    private static void discharge(MagicMesh m, float t, float dur, float p) {
        float h = clamp(t / dur), left = 1 - smooth((h - 0.5f) / 0.5f), r = 2.5f * p, floor = -1.0f, tip = floor + 4.8f, out = ease(h * 4); int k = (int) (t * 0.8f);
        figure(m, ROD, 0, floor - 0.15f, 0, 0.09f, 0, 0, 1 - smooth((h - 0.75f) / 0.25f));
        arc(m, 0, tip + 7, 0, 0, tip, 0, 12, 1.6f, 0.17f * (1 - 0.5f * h), k * 3, 1, clamp(1.6f - h * 3), DEEP, GOLD, CORE);
        m.light(0, tip, 0, 2.6f, CORE, clamp(1 - h * 2)); m.halo(0, tip, 0, 0.8f, 2.2f, alpha(GOLD, 0.8f * left));
        for (int i = 0; i < 9; i++) {
            float a = i * TAU / 9 + 0.15f * rnd(i, k), c = cos(a), d = sin(a), px = 0, py = tip, pz = 0;
            for (int j = 1; j <= 3; j++) { float f = j / 3f * out, q = r * f, y = mix(tip, floor + 0.1f, f * f) + 0.9f * sin(PI * f); spark(m, px, py, pz, c * q, y, d * q, 0.55f, 0.07f, k * 7 + i * 3 + j, left); px = c * q; py = y; pz = d * q; }
            if (out > 0.9f) bit(m, BLOCK, px, floor + 0.15f + 0.8f * sin(PI * clamp(h * 1.8f - 0.3f)), pz, 0.34f * left, h * 9 + i, h * 7, 0);
        }
        float f = clamp(h * 2); if (f < 1) toll(m, 0, floor + 0.15f, 0, 0, 1, 0, r * ease(f), 0.2f, 1 - f);
        cracks(m, 0, floor, 0, r * 0.7f, 9, 3, out, left, GOLD);
    }
}
