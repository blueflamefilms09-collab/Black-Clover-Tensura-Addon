package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/**
 * Mirror Magic (Gauche): the gold-framed mirrors and white and violet light of {@link MirrorFlow}, one trick for every spell. The mirrors, rays and glass are those of MirrorFlow (with a
 * see-through glass and two more outlines added); the dragon, the Real Double and the blade-edged mirror are Blender models (models.py).
 */
final class MirrorSpells extends MagicArt {
    private static final String[] PAGES = {"reflect_refrain", "real_double", "reflect_ray", "large_reflect_ray", "full_reflection", "mirror_array", "mirror_step", "mirrors_slash", "mirrors_meteorite", "reflect_iris",
        "double_reflect_refrain", "mirrors_brigade", "shard_shot", "glint_flash", "silver_backing", "prism_split", "large_reflect_refrain", "hall_of_mirrors", "mirrors_meteor_dragon"};
    private static final int REFRAIN = 0, DOUBLE = 1, RAY1 = 2, BIGRAY = 3, FULL = 4, ARRAY = 5, STEP = 6, SLASH = 7, METEOR = 8, IRIS = 9, TWIN = 10, BRIGADE = 11, SHARD = 12, GLINT = 13, SILVER = 14, PRISM = 15, LARGE = 16, HALL = 17, DRAGON = 18;
    private static final int KIT = NAMES.length - 1;
    private static final float PI = (float) Math.PI, TAU = 2 * PI;
    private static final PaintFigure HEAD = new PaintFigure("mirror_dragon_head", KIT), NECK = new PaintFigure("mirror_dragon_neck", KIT), TWINS = new PaintFigure("mirror_double", KIT), BLADE = new PaintFigure("mirror_blade", KIT);
    private static final int WHITE = 0xFFFFFFFF, RAY = 0xFFFBF7FF, VIOLET = 0xFFA583FF, DEEP = 0xFF5B35C8, PALE = 0xFFD6C4FF, FRAME0 = 0xFF6A431B, FRAME1 = 0xFFFFD98A, GLASS0 = 0xFF6E8CB6, GLASS1 = 0xFFE9F5FF, SHARD0 = 0xFF86A4CC;
    private static float ou, ov;

    @Override String[] pages() { return PAGES; }

    // ------------------------------------------------------------------ parts
    /** The outline of a mirror at the angle a: 0 oval, 1 round, 2 diamond, 3 tall with cut corners, 4 drop, 5 square, 6 arched door. */
    private static void outline(int kind, float a) {
        float c = cos(a), s = sin(a);
        switch (kind) {
            case 1 -> { ou = 0.80f * c; ov = 0.80f * s; }
            case 2 -> { float q = 1 / (Math.abs(c) / 0.68f + Math.abs(s) / 1.02f); ou = c * q; ov = s * q; }
            case 3 -> { float q = 1 / Math.max(Math.max(Math.abs(c) / 0.56f, Math.abs(s) / 0.92f), (Math.abs(c) / 0.56f + Math.abs(s) / 0.92f) / 1.55f); ou = c * q; ov = s * q; }
            case 4 -> { ou = 0.66f * c * (1 - 0.55f * s); ov = 0.95f * s; }
            case 5 -> { float q = 1 / Math.max(Math.max(Math.abs(c) / 0.90f, Math.abs(s) / 0.98f), (Math.abs(c) / 0.90f + Math.abs(s) / 0.98f) / 1.86f); ou = c * q; ov = s * q; }
            case 6 -> { if (s > 0.35f) { float q = 1 / (float) Math.sqrt(c * c / 0.46f + s * s / 1.0f); ou = c * q; ov = s * q; } else { float q = 1 / Math.max(Math.abs(c) / 0.66f, Math.abs(s) / 0.98f); ou = c * q; ov = s * q; } }
            default -> { ou = 0.70f * c; ov = s; }
        }
    }

    /** A mirror at x y z that looks along n: {@code s} its half height, {@code glass} 1 = solid, less = you see through it. */
    private static void mirror(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float s, int kind, boolean rich, float left, float glass) {
        if (s < 0.03f || left < 0.04f) return;
        float l = Math.max(1e-4f, len(nx, ny, nz)); nx /= l; ny /= l; nz /= l; l = len(nx, 0, nz);
        float sx = l < 1e-3f ? 0 : nz / l, sz = l < 1e-3f ? 1 : -nx / l, ux = ny * sz, uy = nz * sx - nx * sz, uz = -ny * sx;
        if (l < 1e-3f) { ux = 1; uy = 0; uz = 0; }
        if (uy < 0) { ux = -ux; uy = -uy; uz = -uz; }
        int n = Math.max(8, m.some(rich ? 24 : 16, 8));
        float side = nx * (m.eye(0) - x) + ny * (m.eye(1) - y) + nz * (m.eye(2) - z) < 0 ? -1 : 1;
        for (int k = 0; k < 3; k++) for (int i = 0; i <= n; i++) {
            outline(kind, i % n * TAU / n); float q = k == 0 ? 0 : k == 1 ? 0.55f : 0.97f, u = ou * q, v = ov * q;
            m.node(x + (sx * u + ux * v) * s, y + uy * v * s, z + (sz * u + uz * v) * s, glass < 1 ? 0.5f : 0.4f, glass < 1 ? 0.5f : 0.4f, alpha(blend(GLASS0, GLASS1, clamp(0.42f + 0.50f * v + 0.32f * u * side)), left * glass * (glass < 1 ? 0.55f + 0.45f * k / 2f : 1)));
        }
        m.net(glass < 1 ? SOFT : MOON, false, n + 1);
        for (int k = 0; k < (rich ? 2 : 1); k++) {                                             // the light that slides over the glass
            float o = 0.02f * s * side;
            for (int i = 0; i < 4; i++) { float f = i / 3f, v = -0.34f + 0.86f * f - 0.24f * k, u = (-0.30f + 0.42f * f + 0.24f * k) * side; m.point(x + (sx * u + ux * v) * s + nx * o, y + uy * v * s + ny * o, z + (sz * u + uz * v) * s + nz * o, (k == 0 ? 0.085f : 0.03f) * s * (i % 3 == 0 ? 0.3f : 1), alpha(WHITE, 0.95f * left)); }
            m.blade(MOON, false, 0, 0.5f, sx, 0, sz);
        }
        for (int i = 0; i <= n; i++) {
            float a = i % n * TAU / n; outline(kind, a); float u = ou, v = ov, q = Math.max(1e-3f, (float) Math.sqrt(u * u + v * v)), b = (rich ? 0.085f + 0.018f * cos(a * 8) : 0.085f) * s; u /= q; v /= q;
            for (int j = 0; j <= 4; j++) {
                float g = j % 4 * TAU / 4, c = cos(g), d = sin(g) * 0.8f, ox = (sx * u + ux * v) * c + nx * d, oy = uy * v * c + ny * d, oz = (sz * u + uz * v) * c + nz * d, px = x + (sx * ou + ux * ov) * s + ox * b, py = y + uy * ov * s + oy * b, pz = z + (sz * ou + uz * ov) * s + oz * b;
                FlowWet.dye(FRAME0, FRAME1, WHITE); m.node(px, py, pz, 0.4f, 0.4f, FlowWet.wet(m, px, py, pz, ox, oy, oz, left));
            }
        }
        m.net(MOON, false, 5);
        if (!rich) return;
        for (int i = 0; i < 8; i++) { outline(kind, i * TAU / 8 + PI / 2); boolean top = i == 0 || i == 4; float u = ou * 1.03f, v = ov * 1.03f, d = (top ? 0.34f : 0.17f) * s; point3(m, x + (sx * u + ux * v) * s, y + uy * v * s, z + (sz * u + uz * v) * s, (sx * ou + ux * ov) * d, uy * ov * d, (sz * ou + uz * ov) * d, 0.075f * s * (top ? 1.4f : 1), 0.05f * s, 0.35f, 0.7f, 4, 0, FRAME0, FRAME1, left); }
    }

    /** A ray of light between two points: white with a violet rim and a violet glow. */
    private static void ray(MagicMesh m, float x0, float y0, float z0, float x1, float y1, float z1, float r, float t, float left) { ray(m, x0, y0, z0, x1, y1, z1, r, t, left, VIOLET); }
    private static void ray(MagicMesh m, float x0, float y0, float z0, float x1, float y1, float z1, float r, float t, float left, int glow) {
        if (r < 0.01f || left < 0.04f) return; int n = 6;
        for (int i = 0; i < n; i++) { float f = i / (n - 1f); m.point(mix(x0, x1, f), mix(y0, y1, f), mix(z0, z1, f), r * 2.3f, alpha(glow, 0.65f * left)); } m.ribbon(SOFT, false, 0, 0.5f);
        for (int i = 0; i < n; i++) { float f = i / (n - 1f); X[i] = mix(x0, x1, f); Y[i] = mix(y0, y1, f); Z[i] = mix(z0, z1, f); W[i] = r * (1 + 0.07f * sin(t * 1.9f + i * 2)); }
        rimmed(m, n, r > 0.2f ? 10 : 5, RAY, glow, left);
    }

    /** Broken glass that flies, turns, flashes and falls. */
    private static void shards(MagicMesh m, float x, float y, float z, float reach, float size, float e, int many, int salt, float ground) {
        if (e <= 0 || e >= 1) return;
        for (int i = 0, n = m.some(many, many / 3); i < n; i++) {
            float d = reach * (0.3f + 0.9f * rnd(i, salt)) * ease(e * 1.3f), py = Math.max(ground + 0.03f, y + way(i, n, 1) * d * 0.8f + reach * (0.8f * e - 2.3f * e * e)), a = i * 1.7f + e * 11, l = size * (0.7f + 1.1f * rnd(i, salt + 1)) * (1 - smooth((e - 0.75f) / 0.25f));
            point3(m, x + way(i, n, 0) * d, py, z + way(i, n, 2) * d, cos(a) * l, sin(a * 1.3f) * l, sin(a) * l, 0.36f * l, 0.12f * l, 0.35f, 0.10f, 4, a, i % 5 == 0 ? FRAME0 : SHARD0, i % 5 == 0 ? FRAME1 : WHITE, 1);
        }
    }

    /** Light thrown back from a place in thin rays. */
    private static void splash(MagicMesh m, float x, float y, float z, float bx, float reach, float e, int many) {
        float k = 1 - smooth((e - 0.35f) / 0.65f); if (e <= 0 || k < 0.03f) return;
        for (int i = 0, n = m.some(many, many / 2); i < n; i++) { float l = reach * ease(e * 2.4f) * (0.6f + 0.6f * rnd(i, 3)); point3(m, x, y, z, (way(i, n, 0) + bx) * l, way(i, n, 1) * l, way(i, n, 2) * l, 0.055f * reach * k, 0.09f * reach * k, 0.2f, 1, 4, i, VIOLET, WHITE, 1); }
    }

    /** A spindle of light from x y z, h both ways. */
    private static void cut(MagicMesh m, float x, float y, float z, float hx, float hy, float hz, float wide, int glow, float left) {
        if (left < 0.04f || wide < 0.005f) return;
        for (int o = 0; o < 2; o++) {
            for (int i = 0; i <= 4; i++) { float f = i / 2f - 1; m.point(x + hx * f, y + hy * f, z + hz * f, wide * (o == 0 ? 2.6f : 0.9f) * (1 - f * f) + 0.004f, alpha(o == 0 ? glow : WHITE, left)); }
            m.ribbon(o == 0 ? SOFT : RIBBON, false, 0, 0.5f);
        }
    }

    /** A four-pointed glint across the view. */
    private static void glint(MagicMesh m, float x, float y, float z, float r, float left) {
        cut(m, x, y, z, 0, r, 0, 0.05f * r, VIOLET, left); cut(m, x, y, z, 0, 0, 0.75f * r, 0.05f * r, VIOLET, left); m.sprite(SOFT, true, x, y, z, 0.5f * r, 0, alpha(PALE, 0.8f * left));
    }

    /** A line of light lying on the ground: a circle of n corners. */
    private static void floorRing(MagicMesh m, float y, float r, float wide, int corners, float turn, int argb) {
        if (argb >>> 24 < 8 || r < 0.05f) return;
        for (int i = 0; i <= corners; i++) { float a = turn + i * TAU / corners; m.point(cos(a) * r, y, sin(a) * r, wide, argb); }
        m.blade(RIBBON, false, 0, 0.5f, 0, 0, 1);
        for (int i = 0; i <= corners; i++) { float a = turn + i * TAU / corners; m.node(cos(a) * (r - wide), y, sin(a) * (r - wide), 0.5f, 0.5f, argb); m.node(cos(a) * (r + wide), y, sin(a) * (r + wide), 0.5f, 0.5f, argb); }
        m.net(SOFT, false, 2);
    }

    /** A colour that thins out: under 1 the figure comes apart pixel by pixel. */
    private static int tone(float k) { return (k >= 1 ? 255 : (int) (19 * clamp(k))) << 24 | 0xFFFFFF; }

    /** A figure with its front along d, {@code size} blocks a unit. */
    private static void figure(MagicMesh m, PaintFigure f, float x, float y, float z, float dx, float dy, float dz, float size, int argb) {
        if (size < 0.001f || argb >>> 24 == 0) return;
        float l = Math.max(1e-4f, len(dx, dy, dz));
        f.draw(m, x, y, z, size, (float) Math.atan2(dx, dz), -(float) Math.asin(dy / l), -99, 99, 0.1f, argb);
    }

    /** A mirror double standing on x y z, looking along x ({@code way} 1 or -1), at a step {@code walk}. */
    private static void twin(MagicMesh m, float x, float y, float z, float way, float walk, float size, float left) {
        float s = sin(walk) * 0.55f;
        PaintFigure.rest(); PaintFigure.bend(2, -s, 0, -0.06f); PaintFigure.bend(3, s, 0, 0.06f); PaintFigure.bend(4, s, 0, 0); PaintFigure.bend(5, -s, 0, 0);
        TWINS.draw(m, x, y, z, size, way * PI / 2, 0, -99, 99, 0.1f, tone(left));
    }

    // ------------------------------------------------------------------ casts
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float L, float p) {
        switch (spell) {
            case RAY1 -> reflectRay(m, t, dur, L, p);
            case BIGRAY -> largeRay(m, t, dur, L, p);
            case SLASH -> slash(m, t, dur, L, p);
            case IRIS -> gaze(m, t, dur, L, p);
            case TWIN -> twinRefrain(m, t, dur, L, p);
            case SHARD -> shard(m, t, dur, L, p);
            case PRISM -> prism(m, t, dur, L, p);
            case LARGE -> largeRefrain(m, t, dur, L, p);
            case DRAGON -> dragon(m, t, dur, L, p);
            default -> { return false; }
        }
        return true;
    }

    /** Reflect Ray: a small oval mirror opens over the right shoulder and throws one clean lance of light with rings running along it. */
    private static void reflectRay(MagicMesh m, float t, float dur, float L, float p) {
        float open = ease(t / 2.2f), left = 1 - smooth((t - dur + 4) / 4), go = smooth((t - 1) / 3.5f), x = 0.2f, y = 0.55f * p, z = 1.05f * p;
        float dx = L - x, dy = -y, dz = -z, l = len(dx, dy, dz); dx /= l; dy /= l; dz /= l;
        mirror(m, x, y, z, dx, dy, dz, 1.15f * p * open * (0.6f + 0.4f * left), 0, true, left, 1);
        glint(m, x + dx * 0.15f, y, z, 1.6f * p * (1 - 0.6f * smooth(t / 8)), open * left);
        ripple(m, x + 0.2f, 0.1f, 0.3f, 1, 0, 0, 1.9f * p, t / 7f, VIOLET);
        float g = l * go, r = 0.5f * p * (0.4f + 0.6f * left) * smooth(go * 4);
        ray(m, x + dx * 0.05f, y + dy * 0.05f, z + dz * 0.05f, x + dx * g, y + dy * g, z + dz * g, r, t, left);
        for (int i = 0, n = m.some(4, 2); i < n; i++) { float k = frac(t * 0.11f + i / (float) n) * g; hoop(m, x + dx * k, y + dy * k, z + dz * k, dx, dy, dz, 2.0f * r + 0.05f, 0.022f * p, 0.022f * p, 0, 12, VIOLET, WHITE, left * go); }
        if (go >= 1) { float e = clamp((t - 4.5f) / (dur - 4.5f)); splash(m, L, 0, 0, -0.4f, 1.3f * p, e, 10); ripple(m, L, 0, 0, dx, dy, dz, 1.5f * p, e * 1.2f, VIOLET); glint(m, L - 0.3f, 0, 0, 1.2f * p, left); }
    }

    /** Large Reflect Ray: a round mirror taller than the caster swings up before him and pours out a beam as thick as a tree, glass spinning round it. */
    private static void largeRay(MagicMesh m, float t, float dur, float L, float p) {
        float s = Math.min(1.25f, p / 2), open = ease(t / 3.5f), left = 1 - smooth((t - dur + 5) / 5), go = smooth((t - 2.5f) / 2.5f), mx = 1.9f, mr = 2.3f * s;
        mirror(m, mx, 0.1f, 0, -1, 0, 0, mr * open * (0.55f + 0.45f * left), 1, true, left, 0.3f);
        for (int i = 0, n = m.some(10, 6); i < n; i++) { float a = i * TAU / n + 0.2f, q = mr * 1.6f * (1 - clamp(t / 4)) + 0.2f; if (t < 4) cut(m, mx, 0.1f + cos(a) * q, sin(a) * q, 0, cos(a) * 0.5f * s, sin(a) * 0.5f * s, 0.07f * s, VIOLET, open); }
        if (go <= 0) { m.light(mx, 0.1f, 0, 0.9f * s * open, PALE, 1); return; }
        float g = mx + (L - mx) * go, r = 0.85f * s * (0.3f + 0.7f * left) * smooth(go * 3);
        int n = 9; for (int i = 0; i < n; i++) { float f = i / (n - 1f); X[i] = mx + (g - mx) * f * f; Y[i] = 0.1f * (1 - f); Z[i] = 0; W[i] = r * (i == 0 ? 0.35f : i == 1 ? 0.8f : 1 + 0.06f * sin(t * 1.9f + i * 2)); }
        for (int i = 0; i < n; i++) m.point(X[i], Y[i], Z[i], W[i] * 2.6f, alpha(DEEP, 0.75f * left)); m.ribbon(SOFT, false, 0, 0.5f);
        rimmed(m, n, 12, RAY, DEEP, left);
        for (int i = 0, k = m.some(16, 8); i < k; i++) { float f = frac(t * 0.09f + rnd(i, 4)), a = i * 2.4f, x = mx + 0.8f + f * Math.max(0, g - mx - 0.8f), q = r * 1.05f; cut(m, x, cos(a) * q, sin(a) * q, 1.3f * s, cos(a) * 0.25f * s, sin(a) * 0.25f * s, 0.12f * s, VIOLET, left); }
        for (int k = 0; k < 2; k++) { for (int i = 0; i < 24; i++) { float f = i / 23f, a = f * 16 - t * 1.1f + k * PI, x = mx + 0.4f + (g - mx - 0.4f) * f, q = r * 1.55f; m.point(x, cos(a) * q, sin(a) * q, 0.11f * s * sin(f * PI * 0.9f + 0.2f), alpha(k == 0 ? WHITE : VIOLET, left)); } m.ribbon(RIBBON, false, 1, 0.5f); }
        for (int i = 0, k = m.some(4, 2); i < k; i++) { float x = mx + 0.6f + frac(t * 0.07f + i / (float) k) * Math.max(0, g - mx - 0.6f); hoop(m, x, 0, 0, 1, 0, 0, r * 1.75f, 0.06f * s, 0.06f * s, t * 0.2f, 20, VIOLET, WHITE, left * go); }
        if (go >= 1) { float e = clamp((t - 5) / (dur - 5)); splash(m, L, 0, 0, -0.3f, 2.8f * s, e, 18); ripple(m, L, 0, 0, 1, 0, 0, 3.0f * s, e * 1.1f, VIOLET); m.light(L - 0.6f, 0, 0, 1.6f * s, PALE, left); shards(m, L, 0, 0, 2.4f * s, 0.34f * s, e, 16, 5, -1.5f); }
    }

    /** Mirrors Slash: a blade-edged mirror spins out flat like a thrown disc, leaving crescent cuts, and crosses two slashes where it ends. */
    private static void slash(MagicMesh m, float t, float dur, float L, float p) {
        float f = ease(t / (0.8f * dur)), x = L * f, left = 1 - smooth((t - dur + 3) / 3), s = 0.11f * p, spin = t * 1.45f;
        ripple(m, 1.6f, -0.2f, 0, 1, 0, 0, 2.6f * p, t / 7f, VIOLET);
        PaintFigure.rest(); BLADE.draw(m, x, -0.35f, 0, s * ease(t / 2), spin, PI / 2 - 0.62f, -99, 99, 0.1f, tone(left));
        for (int k = 0; k < 2; k++) {                                                       // the arcs its edges cut
            for (int i = 0; i <= 10; i++) { float a = spin + k * PI - i * 0.22f, q = 17 * s; m.point(x + sin(a) * q, -0.35f, cos(a) * q, 0.16f * p * (1 - i / 10f), alpha(i < 4 ? WHITE : VIOLET, left * (1 - i / 11f))); }
            m.blade(RIBBON, false, 0, 0.5f, 0, 0, 1);
        }
        for (int o = 0; o < 2; o++) {                                                      // the crescent it throws ahead, wide as a man's arms
            for (int i = 0; i <= 12; i++) { float u = i / 6f - 1, k = 1 - u * u; m.point(x + 0.5f * k * p, -0.35f + u * 1.25f * p, u * 1.9f * p * ease(t / 3), (o == 0 ? 0.9f : 0.3f) * p * k + 0.005f, alpha(o == 0 ? VIOLET : WHITE, left * (o == 0 ? 0.7f : 1))); }
            m.ribbon(o == 0 ? SOFT : RIBBON, false, 0, 0.5f);
        }
        for (int k = -1; k < 2; k += 2) cut(m, x * 0.5f, -0.35f + k * 0.5f * p, k * 1.5f * p, x * 0.5f, 0, 0, 0.09f * p, VIOLET, left * 0.9f);
        float e = clamp((t - 0.55f * dur) / (0.45f * dur));
        if (e > 0) { for (int k = -1; k < 2; k += 2) cut(m, x, -0.2f, 0, 0, 1.25f * p * ease(e * 2.5f), k * 0.95f * p * ease(e * 2.5f), 0.13f * p * (1 - e), VIOLET, 1); shards(m, x, -0.2f, 0, 1.1f * p, 0.2f * p, e, 8, 7, -1.5f); }
    }

    /** Reflect Iris: a violet gaze runs to the foe, where a mirror opens a great eye on him and bands of its own light lock him where he stands. */
    private static void gaze(MagicMesh m, float t, float dur, float L, float p) {
        float go = smooth(t / 3), left = 1 - smooth((t - dur + 6) / 6), open = ease((t - 2) / 5);
        for (int k = -1; k < 2; k += 2) {                                                    // a small eye-mirror at each shoulder sends the gaze
            float g = ease(t / 3) * (1 - smooth((t - 12) / 6)); if (g <= 0.05f) continue;
            mirror(m, 0.7f, 0.35f, k * 1.35f, 1, 0, -k * 0.2f, 0.6f * g, 0, false, 1, 1);
            irisEye(m, 0.58f, 0.35f, k * 1.35f, -1, 0, 0.45f * g, open, 1);
            ray(m, 0.8f, 0.35f, k * 1.35f, mix(0.8f, L, go), mix(0.35f, 0, go), mix(k * 1.35f, 0, go), 0.05f, t, g, DEEP);
        }
        for (int k = -1; k < 2; k += 2) { for (int i = 0; i <= 12; i++) { float f = i / 12f * go, x = 0.6f + (L - 0.6f) * f; m.point(x, sin(f * PI) * 0.4f * k + 0.1f * (1 - f), sin(f * 9 - t * 0.8f) * 0.2f * k * sin(f * PI), 0.075f, alpha(k < 0 ? WHITE : VIOLET, left * (1 - 0.6f * smooth((t - 8) / 8)))); } m.ribbon(RIBBON, false, 2, t * 0.1f); }
        for (int i = 0, n = m.some(3, 2); i < n; i++) { float f = frac(t * 0.12f + i / (float) n) * go; hoop(m, 0.6f + (L - 0.6f) * f, 0, 0, 1, 0, 0, 0.32f, 0.035f, 0.035f, 0, 12, DEEP, VIOLET, left * clamp(1 - (t - 8) / 8)); }
        if (go < 0.9f) return;
        float ex = L + 0.7f, ey = 2.05f, s = 1.75f * ease((t - 2) / 4);
        mirror(m, ex, ey, 0, -1, -0.25f, 0, s, 1, true, left, 1);
        irisEye(m, ex - 0.1f * s, ey - 0.02f, 0, -1, 0, 0.66f * s, open * (0.85f + 0.15f * smooth(left * 3)), left);
        for (int k = 0; k < 3; k++) {                                                       // the bands that hold him
            float g = ease((t - 4 - k * 1.5f) / 5), q = 0.62f + 1.1f * (1 - g), y = -0.9f + 0.62f * k;
            if (g > 0) hoop(m, L, y, 0, 0.1f * sin(t * 0.3f + k), 1, 0.1f * cos(t * 0.3f + k), q, 0.05f, 0.075f, t * 0.06f * (k == 1 ? -1 : 1), 20, DEEP, 0xFFC8AEFF, left * g);
        }
        float e = clamp((t - 3) / 10); ripple(m, L, 0, 0, 1, 0, 0, 1.6f, e, VIOLET); if (t < 9) glint(m, ex - 0.4f, ey, 0, 1.8f, 1 - smooth((t - 5) / 4));
    }

    /** A great eye lying on a mirror that looks along nx, nz: white almond, violet iris, dark pupil. {@code open} 0..1 its lids. */
    private static void irisEye(MagicMesh m, float x, float y, float z, float nx, float nz, float s, float open, float left) {
        if (s < 0.05f || left < 0.04f || open < 0.02f) return;
        float l = len(nx, 0, nz); nx /= l; nz /= l; float sx = nz, sz = -nx; int n = 14;
        for (int i = 0; i <= n; i++) { float u = i * 2f / n - 1, h = 0.56f * open * (1 - u * u); for (int k = -1; k < 2; k++) m.node(x + sx * u * s, y + k * h * s, z + sz * u * s, 0.4f, 0.4f, alpha(k == 0 ? WHITE : 0xFFD9CCF4, left)); }
        m.net(MOON, false, 3);
        for (int lid = -1; lid < 2; lid += 2) { for (int i = 0; i <= n; i++) { float u = i * 2f / n - 1, h = 0.56f * open * (1 - u * u) * lid; m.point(x + sx * u * s + nx * 0.03f, y + h * s, z + sz * u * s + nz * 0.03f, 0.075f * s * (1.2f - u * u), alpha(0xFF2A1060, left)); } m.ribbon(RIBBON, false, 0, 0.5f); }
        for (int ring = 0; ring < 2; ring++) {
            float r = ring == 0 ? 0.40f : 0.17f, o = 0.03f + 0.02f * ring; int c = ring == 0 ? DEEP : 0xFF140630;
            for (int i = 0; i <= 14; i++) { float a = i * TAU / 14, u = cos(a) * r, v = Math.max(-0.56f * open * (1 - u * u), Math.min(0.56f * open * (1 - u * u), sin(a) * r)); m.node(x + nx * o * s, y, z + nz * o * s, 0.4f, 0.4f, alpha(ring == 0 ? 0xFFE0CCFF : c, left)); m.node(x + sx * u * s + nx * o * s, y + v * s, z + sz * u * s + nz * o * s, 0.4f, 0.4f, alpha(c, left)); }
            m.net(MOON, false, 2);
        }
        m.sprite(SPARK, true, x + sx * 0.12f * s + nx * 0.1f, y + 0.14f * s * open, z + sz * 0.12f * s + nz * 0.1f, 0.26f * s, 0, alpha(WHITE, left));
    }

    /** Double Reflect Refrain: two doubles of glass flank the lane and their two lights bounce between the mirrors, crossing each other all the way down. */
    private static void twinRefrain(MagicMesh m, float t, float dur, float L, float p) {
        float s = p / 1.5f, left = 1 - smooth((t - dur + 6) / 6), open = ease(t / 4), go = clamp((t - 2) / 7), ground = -1.32f;
        for (int k = -1; k < 2; k += 2) twin(m, -3.7f, ground, k * 1.9f * s, 1, t * 0.9f * (1 - go), 0.055f * open, left);
        int legs = 5; float x0 = -2.2f, step = (L - x0) / legs, wide = 2.1f * s;
        for (int k = -1; k < 2; k += 2) for (int i = 0; i <= legs; i++) {
            float x = x0 + i * step, z = k * wide * (i % 2 == 0 ? 1 : -1), y = i % 2 == 0 ? 0.55f : -0.35f, g = ease((t - i * 0.7f) / 4);
            if (i < legs) mirror(m, x, y, z + Math.signum(z) * 0.12f, -0.25f, 0, -Math.signum(z), 0.85f * s * g, i % 2 == 0 ? 1 : 2, false, left, 1);
            float f = clamp(go * legs - i);
            if (i < legs && f > 0) {
                float x1 = i + 1 == legs ? L : x + step, z1 = i + 1 == legs ? 0 : -z, y1 = i % 2 == 0 ? -0.35f : 0.55f;
                if (i + 1 == legs) y1 = 0;
                ray(m, x, y, z, mix(x, x1, f), mix(y, y1, f), mix(z, z1, f), 0.15f * s * (0.35f + 0.65f * left), t + i, left, k < 0 ? VIOLET : 0xFF5C8CFF);
                if (f >= 1 && i + 1 < legs) glint(m, x1, y1, z1, 0.55f * s, left * (1 - smooth((t - 4 - i * 1.4f) / 6)));
            }
        }
        if (go >= 1) { float e = clamp((t - 9) / (dur - 9)); splash(m, L, 0, 0, -0.25f, 2.4f * s, e, 16); ripple(m, L, 0, 0, 1, 0, 0, 2.6f * s, e, VIOLET); shards(m, L, 0, 0, 2.2f * s, 0.34f * s, e, 16, 9, ground); }
    }

    /** Shard Shot: one long splinter of looking glass with smaller ones screwing round it, at the pace of the bolt. */
    private static void shard(MagicMesh m, float t, float dur, float L, float p) {
        float s = p / 0.9f, x = Math.max(1.8f, L * t / dur), left = 1 - smooth((t - dur + 4) / 4), grow = ease(t / 1.5f);
        float e = clamp((t - 2) / 9);
        if (t < 4) mirror(m, 1.8f, 0.15f, 0, -1, 0, 0, 2.5f * ease(t / 1.5f), 2, true, 1, 0.4f); else { float b = clamp((t - 4) / 9); shards(m, 1.8f, 0.15f, 0, 3.4f, 0.75f, b, 18, 2, -1.5f); ripple(m, 1.8f, 0.15f, 0, 1, 0, 0, 3.2f, b * 1.3f, VIOLET); }
        float tail = Math.max(1.8f, x - 11);
        for (int i = 0; i <= 8; i++) { float f = i / 8f; m.point(mix(tail, x, f), 0, 0, 0.9f * s * f, alpha(DEEP, 0.8f * left * f)); } m.ribbon(SOFT, false, 0, 0.5f);
        point3(m, x - 0.3f, 0, 0, 2.6f * s * grow, 0, 0, 0.72f * s * grow, 0.05f, 0.25f, 0.45f, 4, t * 0.5f, SHARD0, WHITE, left);
        point3(m, x - 0.3f, 0, 0, -1.3f * s * grow, 0, 0, 0.72f * s * grow, 0.02f, 0.02f, 0.45f, 4, t * 0.5f, GLASS0, GLASS1, left);
        for (int i = 0, n = m.some(6, 3); i < n; i++) { float a = i * TAU / n + t * 0.75f, q = 0.65f * s, lag = 0.4f + 0.2f * i; point3(m, x - lag, cos(a) * q, sin(a) * q, -0.5f * s, cos(a) * 1.5f * s * grow, sin(a) * 1.5f * s * grow, 0.34f * s, 0.05f, 0.3f, 0.3f, 4, a, i % 2 == 0 ? SHARD0 : DEEP, i % 2 == 0 ? WHITE : PALE, left); }
        for (int k = 0; k < 3; k++) { float a = k * TAU / 3 + t * 0.75f; if (x - 2.2f - 2.6f * k > 1.7f) hoop(m, x - 2.2f - 2.6f * k, 0, 0, 1, 0, 0, (1.7f + 0.2f * k) * s * grow, 0.07f * s, 0.07f * s, a, 3, VIOLET, WHITE, left); for (int i = 0; i <= 10; i++) { float f = i / 10f, xx = mix(tail, x - 0.6f, f), aa = a - (x - 0.6f - xx) * 0.6f; m.point(xx, cos(aa) * 1.45f * s * (1 - 0.3f * f), sin(aa) * 1.45f * s * (1 - 0.3f * f), 0.2f * s * f, alpha(k == 0 ? WHITE : VIOLET, left * f)); } m.ribbon(RIBBON, false, 1, 0.5f); }
        glint(m, x + 1.6f * s, 0, 0, 1.5f * s, left * (0.6f + 0.4f * sin(t * 1.7f)));
    }

    /** Prism Split: the light of a small mirror falls into a three-sided prism and leaves it as a red, a gold and a blue ray that wind apart and close on the foe. */
    private static void prism(MagicMesh m, float t, float dur, float L, float p) {
        float left = 1 - smooth((t - dur + 4) / 4), open = ease(t / 3), go = smooth((t - 1.5f) / 4.5f), px = 2.0f, py = 0.35f;
        mirror(m, 0.7f, 1.6f, -1.6f, px - 0.7f, py - 1.6f, 1.6f, 0.72f * open, 2, true, left, 1);
        ray(m, 0.7f, 1.6f, -1.6f, mix(0.7f, px, open), mix(1.6f, py, open), mix(-1.6f, 0, open), 0.14f, t, left, PALE);
        float s = 1.15f * open, turn = t * 0.16f + 0.4f;
        for (int i = 0; i < 3; i++) {                                                       // the prism: three panes of glass between gold edges
            float a = turn + i * TAU / 3, b = a + TAU / 3, ya = py + cos(a) * s, za = sin(a) * s, yb = py + cos(b) * s, zb = sin(b) * s;
            for (int k = -1; k < 2; k += 2) { m.node(px + k * 0.32f, ya, za, 0.5f, 0.5f, alpha(i == 0 ? GLASS1 : GLASS0, 0.62f * left)); m.node(px + k * 0.32f, yb, zb, 0.5f, 0.5f, alpha(i == 0 ? WHITE : GLASS1, 0.62f * left)); }
            m.net(SOFT, false, 2);
            point3(m, px - 0.36f, ya, za, 0.72f, 0, 0, 0.06f, 0.06f, 0.5f, 1, 4, 0, FRAME0, FRAME1, left);
            for (int k = -1; k < 2; k += 2) { m.point(px + k * 0.34f, ya, za, 0.05f, alpha(FRAME1, left)); m.point(px + k * 0.34f, yb, zb, 0.05f, alpha(FRAME1, left)); m.ribbon(RIBBON, false, 0, 0.5f); }
        }
        m.light(px, py, 0, 0.8f * open, WHITE, left * 0.8f);
        for (int k = 0; k < 3; k++) {
            int glow = k == 0 ? 0xFFFF4E78 : k == 1 ? 0xFFFFC23C : 0xFF3CA8FF;
            for (int o = 0; o < 2; o++) {
                float hx = px, hy = py, hz = 0;
                for (int i = 0; i <= 16; i++) { float f = i / 16f * go, a = k * TAU / 3 + f * 5.2f - t * 0.25f, q = 1.9f * p * sin(f * PI); hx = px + (L - px) * f; hy = py * (1 - f) + cos(a) * q; hz = sin(a) * q; m.point(hx, hy, hz, o == 0 ? 0.42f : 0.12f, alpha(o == 0 ? glow : blend(glow, WHITE, 0.55f), left * (o == 0 ? 0.6f : 1))); }
                m.ribbon(o == 0 ? SOFT : RIBBON, false, o == 0 ? 0 : 2, t * 0.12f);
                if (o == 1 && go > 0.05f && go < 1) { m.light(hx, hy, hz, 0.35f, glow, 1); }
            }
            if (go >= 1) { float e = clamp((t - 6) / (dur - 6)); for (int i = 0; i < 3; i++) { float a = k * TAU / 3 + i * 0.7f - 0.7f, l = 1.6f * ease(e * 2); point3(m, L, 0, 0, -0.2f, cos(a) * l, sin(a) * l, 0.09f * (1 - e), 0.12f * (1 - e), 0.2f, 1, 4, i, glow, WHITE, 1); } }
        }
        if (go >= 1) glint(m, L - 0.3f, 0, 0, 1.3f, left);
    }

    /** Large Reflect Refrain: tall mirrors open in turn down both sides of the lane and one thick light is thrown from each to the next. */
    private static void largeRefrain(MagicMesh m, float t, float dur, float L, float p) {
        float s = p / 1.2f, left = 1 - smooth((t - dur + 5) / 5), go = clamp((t - 2) / 8); int legs = 7; float wide = 2.3f, x0 = 1.8f, step = (L - x0) / (legs - 0.5f);
        float ax = 0.3f, ay = 0.25f, az = 0.8f;
        for (int i = 0; i < legs; i++) {
            float x = x0 + i * step, z = (i % 2 == 0 ? -1 : 1) * wide, g = ease((t - i * 0.8f) / 3.5f);
            mirror(m, x, 0.3f, z * 1.06f, -0.3f, 0, -Math.signum(z), 1.55f * s * g, 3, i < 3, left, 1);
            float f = clamp(go * (legs + 1) - i);
            if (f > 0) { ray(m, ax, ay, az, mix(ax, x, f), mix(ay, 0.3f, f), mix(az, z, f), 0.25f * s * (0.3f + 0.7f * left), t + i, left); if (f >= 1) { glint(m, x, 0.3f, z * 0.94f, 0.8f * s, left); ripple(m, x, 0.3f, z * 0.95f, 0, 0, 1, 1.4f * s, clamp((t - 2 - i) / 7), VIOLET); } }
            ax = x; ay = 0.3f; az = z;
        }
        float f = clamp(go * (legs + 1) - legs);
        if (f > 0) ray(m, ax, ay, az, mix(ax, L, f), mix(ay, 0, f), mix(az, 0, f), 0.25f * s * (0.3f + 0.7f * left), t, left);
        if (f >= 1) { float e = clamp((t - 10) / (dur - 10)); splash(m, L, 0, 0, -0.3f, 2.3f * s, e, 16); shards(m, L, 0, 0, 2.0f * s, 0.3f * s, e, 14, 3, -1.5f); m.light(L, 0, 0, 1.4f * s, PALE, left); }
    }

    /** Mirrors Meteor Dragon: the owner's dragon made of mirror glass coils out from beside the caster, races the line and dives head first into its end. */
    private static void dragon(MagicMesh m, float t, float dur, float L, float p) {
        float s = 0.105f * (0.6f + 0.4f * Math.min(4, p) / 2.5f), lead = ease(clamp(t / 12)) * 0.4f + 0.6f * clamp(t / 12), left = 1;
        int pieces = m.some(13, 8);
        float hx = 0, hy = 0, hz = 0, dx = 1, dy = 0, dz = 0;
        for (int i = pieces; i >= 0; i--) {                                                 // tail first, the head last
            float back = 9.4f * s * (i - 0.275f * i * i / pieces), d = lead * (L - 1.2f) - back * 0.98f - (i == 0 ? 0 : 6 * s);
            if (d < 0) continue;
            float f = d / L, x = 1.2f + d, y = 3.0f * sin(f * PI) + 0.6f * sin(f * 11 - t * 0.5f) * (1 - f) - 0.25f, z = 3.0f * (1 - smooth(f * 1.6f)) + 0.9f * sin(f * 9 + 1) * (1 - f);
            float f2 = f + 0.02f, y2 = 3.0f * sin(f2 * PI) + 0.6f * sin(f2 * 11 - t * 0.5f) * (1 - f2) - 0.25f, z2 = 3.0f * (1 - smooth(f2 * 1.6f)) + 0.9f * sin(f2 * 9 + 1) * (1 - f2);
            float gone = smooth((t - 14 - (pieces - i) * 0.55f) / 5), taper = 1 - 0.55f * i / pieces;
            if (i == 0) { hx = x; hy = y; hz = z; dx = 0.02f * L; dy = y2 - y; dz = z2 - z; PaintFigure.rest(); PaintFigure.bend(1, 0.55f * smooth((t - 3) / 4) * (1 - smooth((t - 12) / 4)), 0, 0); figure(m, HEAD, x, y, z, dx, dy, dz, s * 1.5f * ease(t / 3), tone(1 - smooth((t - 18) / 6))); }
            else {
                if (i == 3 && gone < 0.5f) for (int k = -1; k < 2; k += 2) wing(m, x, y + 0.3f, z, k, 1.7f * s / 0.105f * ease(t / 4), 0.45f * sin(t * 0.9f), 1 - gone * 2);
                PaintFigure.rest(); figure(m, NECK, x, y, z, 0.02f * L, y2 - y, z2 - z, s * taper * ease(t / 3), tone(1 - gone)); if (gone > 0 && gone < 1) shards(m, x, y, z, 1.2f, 0.3f, gone, 3, i, -1.5f); }
        }
        float tail = 1 - smooth((t - 12) / 8);
        if (tail > 0.03f && lead > 0) {
            for (int k = 0; k < 3; k++) {                                                   // the meteor's burning wake
                for (int i = 0; i <= 14; i++) { float f = lead * i / 14f, x = 1.2f + f * (L - 1.2f), g = x / L, y = 3.0f * sin(g * PI) - 0.25f + (k - 1) * 0.7f * sin(g * 8), z = 3.0f * (1 - smooth(g * 1.6f)) + 0.9f * sin(g * 9 + 1) * (1 - g) + (k - 1) * 0.8f * sin(PI * i / 14f); m.point(x, y, z, (k == 1 ? 1.3f : 0.24f) * s / 0.105f * i / 14f, alpha(k == 1 ? DEEP : WHITE, tail * (k == 1 ? 0.6f : 0.85f) * i / 14f)); }
                m.ribbon(k == 1 ? SOFT : RIBBON, false, 1, t * 0.1f);
            }
            m.light(hx + 0.8f, hy, hz, 1.1f, PALE, tail);
        }
        float e = clamp(t / 8); if (e < 1) { hoop(m, 1.6f, -0.2f, 1.8f, 1, 0, -0.1f, 0.4f + 1.5f * ease(e), 0.1f * (1 - e), 0.1f * (1 - e), 0, 16, VIOLET, WHITE, 1); splash(m, 1.6f, -0.2f, 1.8f, 0, 1.4f, e, 8); }
    }

    /** A wing of glass panes on one side ({@code side}) of the dragon: long splinters fanned from the shoulder, rising and falling. */
    private static void wing(MagicMesh m, float x, float y, float z, int side, float s, float flap, float left) {
        if (s < 0.05f) return;
        float ex = x - 0.4f * s, ey = y + (1.3f + flap) * s, ez = z + side * 2.0f * s;
        point3(m, x, y, z, ex - x, ey - y, ez - z, 0.2f * s, 0.2f * s, 0.5f, 0.5f, 4, 0, FRAME0, FRAME1, left);
        for (int i = 0; i < 5; i++) { float f = i / 4f, bx = mix(x, ex, 0.35f + 0.65f * f), by = mix(y, ey, 0.35f + 0.65f * f), bz = mix(z, ez, 0.35f + 0.65f * f), l = (2.3f - 0.2f * i) * s;
            point3(m, bx, by, bz, -(1 - 0.8f * f) * l, (0.1f + 0.5f * f + flap * f) * l, side * (0.2f + 0.9f * f) * l, 0.34f * s, 0.12f * s, 0.3f, 0.14f, 4, 0, i % 2 == 0 ? SHARD0 : DEEP, i % 2 == 0 ? WHITE : PALE, left); }
    }

    // ------------------------------------------------------------------ zones
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        switch (spell) {
            case REFRAIN -> refrain(m, t, dur);
            case FULL -> fullReflection(m, t, dur);
            case ARRAY -> array(m, t, dur, r);
            case STEP -> door(m, t, dur, 0);
            case METEOR -> storm(m, t, dur, r);
            case IRIS -> irisRing(m, t, dur, r);
            case BRIGADE -> brigade(m, t, dur, r);
            case SILVER -> silverBacking(m, t, dur);
            case HALL -> hall(m, t, dur, r);
            default -> { return false; }
        }
        return true;
    }

    /** Reflect Refrain: a clear pane stands before the caster with four small mirrors round it, and one light runs round and round between them. */
    private static void refrain(MagicMesh m, float t, float dur) {
        float left = 1 - smooth((t - dur + 8) / 8), broke = clamp((t - dur + 8) / 8), x = 1.9f, y = 1.4f;
        mirror(m, x, y, 0, -1, 0, 0, 1.15f * ease(t / 5) * left, 0, true, left, 0.3f);
        for (int i = 0; i < 4; i++) {
            float a = i * TAU / 4, g = ease((t - 2 - i * 1.5f) / 6), cy = y + cos(a) * 1.55f, cz = sin(a) * 2.1f;
            if (broke < 0.3f) mirror(m, 1.55f, cy, cz, -0.6f, -cos(a) * 0.6f, -sin(a) * 0.8f, 0.72f * g, i % 2 == 0 ? 2 : 4, true, 1, 1);
            shards(m, 1.55f, cy, cz, 0.9f, 0.22f, broke, 8, i, 0);
        }
        if (t < 8 || broke > 0) return;
        float run = (t - 8) / 3f; int at = (int) run;
        for (int k = 0; k < 3; k++) {
            int j = at - k; if (j < 0) break;
            float a0 = (j % 4) * TAU / 4, a1 = ((j + 1) % 4) * TAU / 4, f = k == 0 ? smooth((run - at) * 1.3f) : 1, y0 = y + cos(a0) * 1.55f, z0 = sin(a0) * 2.1f, y1 = y + cos(a1) * 1.55f, z1 = sin(a1) * 2.1f, age = (run - at + k) / 3f;
            ray(m, 1.52f, y0, z0, 1.52f, mix(y0, y1, f), mix(z0, z1, f), 0.12f * (1 - age) + 0.012f, t, 1);
            if (k == 0) glint(m, 1.45f, y0, z0, 0.55f, 1 - f);
        }
        float e = frac(run / 4); ripple(m, x - 0.05f, y, 0, 1, 0, 0, 1.0f, e * 1.3f, VIOLET);
    }

    /** Full Reflection: a great arched mirror and two wings of it rise like a folding screen before the caster; light slides from pane to pane. */
    private static void fullReflection(MagicMesh m, float t, float dur) {
        float left = 1 - smooth((t - dur + 10) / 10), broke = clamp((t - dur + 10) / 10), g = ease(t / 8), sink = (1 - g) * -1.6f;
        if (broke < 0.3f) {
            mirror(m, 2.2f, 1.95f + sink, 0, -1, 0, 0, 1.9f * g, 6, true, 1, 0.24f);
            for (int k = -1; k < 2; k += 2) mirror(m, 1.45f, 1.6f + sink, k * 2.15f, -0.75f, 0, -k * 0.66f, 1.55f * g, 6, true, 1, 0.5f);
        }
        shards(m, 2.2f, 1.9f, 0, 2.2f, 0.45f, broke, 16, 1, 0); for (int k = -1; k < 2; k += 2) shards(m, 1.45f, 1.6f, k * 2.15f, 1.6f, 0.35f, broke, 10, 2 + k, 0);
        if (broke > 0) return;
        for (int k = -1; k < 2; k += 2) { m.point(2.2f, 0.05f, 0, 0.12f, alpha(VIOLET, left)); m.point(1.45f, 0.05f, k * 2.15f, 0.12f, alpha(VIOLET, left)); m.blade(SOFT, false, 0, 0.5f, 1, 0, 0); }
        float c = frac(t / 22);                                                             // a light is thrown across the screen and back
        if (t > 8 && c < 0.55f) {
            float way = ((int) (t / 22) & 1) == 0 ? 1 : -1, f = c / 0.55f, f1 = clamp(f * 2), f2 = clamp(f * 2 - 1), thin = sin(f * PI);
            ray(m, 1.4f, 1.0f, -way * 2.1f, mix(1.4f, 2.1f, f1), mix(1.0f, 3.0f, f1), mix(-way * 2.1f, 0, f1), 0.09f * thin + 0.01f, t, 1);
            if (f2 > 0) ray(m, 2.1f, 3.0f, 0, mix(2.1f, 1.4f, f2), mix(3.0f, 1.0f, f2), mix(0, way * 2.1f, f2), 0.09f * thin + 0.01f, t, 1);
            if (f1 >= 1) glint(m, 2.05f, 3.0f, 0, 0.9f * thin, 1);
        }
        ripple(m, 2.1f, 1.7f, 0, 1, 0, 0, 1.9f, t / 16f, VIOLET);
        for (int i = 0; i < 6; i++) { float f = frac(t / 30f + i * 0.167f), z = (i - 2.5f) * 0.9f; m.sprite(SPARK, true, 1.7f, f * 3.2f, z, 0.12f * (1 - f), 0, alpha(PALE, left)); }
    }

    /** Mirror Array: mirrors of many shapes wheel round the caster looking outwards, and now and then a light leaps from one to the next. */
    private static void array(MagicMesh m, float t, float dur, float r) {
        int n = Math.max(3, Math.min(6, Math.round(r))); float left = 1 - smooth((t - dur + 12) / 12), rad = 1.9f, spin = t * 0.045f;
        for (int i = 0; i < n; i++) {
            float a = spin + i * TAU / n, g = ease((t - i * 1.5f) / 8) * left, y = 0.95f + 0.5f * (i % 2) + 0.08f * sin(t * 0.09f + i * 2);
            mirror(m, cos(a) * rad, y, sin(a) * rad, cos(a), 0, sin(a), 0.68f * g, i % 5, i % 2 == 0, left, 0.85f);
        }
        float c = frac(t / 26); int j = (int) (t / 26);
        if (t > 14 && c < 0.4f && left > 0.9f) {
            int i0 = j % n, i1 = (j + Math.max(1, n / 2)) % n; float f = smooth(c / 0.2f), a0 = spin + i0 * TAU / n, a1 = spin + i1 * TAU / n, y0 = 0.95f + 0.5f * (i0 % 2), y1 = 0.95f + 0.5f * (i1 % 2);
            ray(m, cos(a0) * rad * 0.94f, y0, sin(a0) * rad * 0.94f, mix(cos(a0), cos(a1), f) * rad * 0.94f, mix(y0, y1, f), mix(sin(a0), sin(a1), f) * rad * 0.94f, 0.05f * (1 - c / 0.4f) + 0.008f, t, 1);
            if (f >= 1) glint(m, cos(a1) * rad, y1, sin(a1) * rad, 0.6f, 1 - c / 0.4f);
        }
        floorRing(m, 0.04f, rad, 0.05f, 24, -spin, alpha(VIOLET, 0.6f * left));
    }

    /** Mirror Step: the tall glass you stepped out of stands a moment behind the spot, rings running over it, then swings shut to a single line of light. */
    private static void door(MagicMesh m, float t, float dur, float ground) {
        float g = ease(t / 3), shut = smooth((t - 0.45f * dur) / (0.3f * dur)), gone = clamp((t - 0.75f * dur) / (0.25f * dur)), x = -0.75f, y = ground + 1.45f, a = shut * 1.45f;
        if (gone <= 0) mirror(m, x, y, 0, cos(a), 0, sin(a), 1.45f * g, 6, true, 1, ground < 0 ? 0.28f : 0.8f);
        else { cut(m, x, y, 0, 0, 1.8f * (1 - gone), 0, 0.16f * (1 - gone), VIOLET, 1); shards(m, x, y, 0, 1.6f, 0.32f, gone, 14, 4, ground); }
        for (int i = 0; i < 3; i++) ripple(m, x + 0.08f, y, 0, 1, 0, 0, 1.0f, (t - i * 2.5f) / 8f, i == 1 ? WHITE : VIOLET);
        for (int k = -1; k < 2; k += 2) cut(m, x + 1.0f * ease(t / 7), y, k * 1.15f, 0, 1.35f * g, 0, 0.07f * (1 - smooth((t - 4) / 8)), VIOLET, 1);
        floorRing(m, ground + 0.04f, 0.3f + 1.2f * ease(t / 8), 0.07f * (1 - t / dur), 4, t * 0.05f, alpha(PALE, 1 - t / dur));
    }

    /** Mirrors Meteorite, the gathering: a wheel of mirrors opens high in the sky over the marked ground and shines down on it. */
    private static void storm(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 10) / 10), open = ease(t / 8), high = 9, spin = t * 0.05f;
        mirror(m, 0, high + 0.4f, 0, 0.001f, -1, 0, 2.8f * open * left, 1, true, left, 0.7f);
        for (int i = 0, n = m.some(7, 5); i < n; i++) {
            float a = spin + i * TAU / n, q = r * 1.05f * open, x = cos(a) * q, z = sin(a) * q;
            mirror(m, x, high - 0.3f * (i % 2), z, -x * 0.25f, -1, -z * 0.25f, 1.5f * ease((t - i) / 6) * left, i % 2 == 0 ? 2 : 0, false, left, 1);
            float f = frac(t / 14f + i * 0.29f);
            cut(m, x * 0.95f, high - high * f, z * 0.95f, 0, 2.2f * sin(f * PI), 0, 0.17f, VIOLET, left * open);
        }
        floorRing(m, 0.05f, r * open, 0.22f, 28, spin, alpha(VIOLET, 0.85f * left));
        floorRing(m, 0.05f, r * 0.55f * open, 0.05f, 4, -spin * 2, alpha(PALE, 0.7f * left));
    }

    /** Reflect Iris, the ring: mirrors round the caster open their eyes outwards, on whoever is looking. */
    private static void irisRing(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 8) / 8); int n = m.some(6, 4);
        for (int i = 0; i < n; i++) {
            float a = i * TAU / n + PI / 6, g = ease((t - i * 0.8f) / 6), c = cos(a), d = sin(a), x = c * r, z = d * r, y = 1.1f;
            mirror(m, x, y, z, c, 0, d, 0.9f * g * left, 1, false, left, 1);
            irisEye(m, x + c * 0.1f, y, z + d * 0.1f, c, d, 0.56f * g, smooth((t - 8 - i) / 6) * left, left);
            irisEye(m, x - c * 0.1f, y, z - d * 0.1f, -c, -d, 0.56f * g, smooth((t - 8 - i) / 6) * left, left);
            float f = clamp((t - 14) / 12); if (f > 0 && f < 1) cut(m, x + c * (0.3f + 2.4f * f), y, z + d * (0.3f + 2.4f * f), c * 1.1f, 0, d * 1.1f, 0.14f * (1 - f), VIOLET, 1);
        }
        floorRing(m, 0.05f, r, 0.07f, 6, PI / 6, alpha(VIOLET, 0.8f * left * ease(t / 6)));
    }

    /** Mirrors Brigade: square mirrors march up out of the ground one after another into a closed wall that faces outwards. */
    private static void brigade(MagicMesh m, float t, float dur, float r) {
        float end = clamp((t - dur + 10) / 10); int n = m.some(12, 8); float half = Math.min(1.5f, r * PI / n * 1.0f);
        for (int i = 0; i < n; i++) {
            float a = i * TAU / n + PI / n, g = ease((t - i * 0.9f) / 7), c = cos(a), d = sin(a), flash = 1 - smooth(Math.abs(frac(t / 36f - i / (float) n) - 0.5f) * 8);
            if (g <= 0) continue;
            if (end < 0.3f) {
                mirror(m, c * r, half * 1.05f - (1 - g) * 2 * half, d * r, c, 0, d, half * (0.6f + 0.4f * g), 5, false, 1, 0.55f);
                if (flash > 0.05f && t > 14) glint(m, c * (r + 0.15f), half * 1.55f, d * (r + 0.15f), 0.9f, flash);
                if (g < 1) cut(m, c * r, 0.1f, d * r, -d * half, 0, c * half, 0.14f * (1 - g), VIOLET, 1);
            }
            shards(m, c * r, half, d * r, 1.6f, 0.4f, end, 7, i, 0);
        }
        floorRing(m, 0.05f, r + 0.25f, 0.08f, n * 2, 0, alpha(FRAME1, 0.8f * (1 - end) * ease(t / 8)));
    }

    /** Silver Backing: quicksilver wells up at the feet, climbs the body in two streams and settles into a ring of silver plates. */
    private static void silverBacking(MagicMesh m, float t, float dur) {
        float left = 1 - smooth((t - dur + 10) / 10), rise = ease(t / 18), settled = smooth((t - 16) / 10);
        for (int i = 0, n = m.some(7, 5); i < n; i++) {                                     // tongues of quicksilver thrown up as it closes on him
            float a = i * TAU / n + 0.4f, h = 2.9f * ease(t / 5) * (1 - smooth((t - 14) / 12)) * left; if (h < 0.1f) break;
            point3(m, cos(a) * 1.5f, 0, sin(a) * 1.5f, -cos(a) * 0.3f, h, -sin(a) * 0.3f, 0.3f, 0.2f, 0.2f, 0.4f, 4, a, SHARD0, WHITE, left);
        }
        float pool = 2.0f * ease(t / 8) * (1 - 0.45f * settled) * left;
        for (int ring = 0; ring < 2; ring++) for (int i = 0; i <= 20; i++) { float a = i * TAU / 20, q = ring == 0 ? 0.3f : pool * (1 + 0.12f * sin(a * 5 + t * 0.2f)), y = ring == 0 ? 0.09f : 0.03f, px = cos(a) * q, pz = sin(a) * q; m.node(px, y, pz, 0.4f, 0.4f, FlowSolids.silver(m, px, y, pz, cos(a) * ring * 0.5f, 1, sin(a) * ring * 0.5f, left)); }
        m.net(MOON, false, 21);
        for (int k = 0; k < 2; k++) {
            float thin = (1 - settled) * left; if (thin < 0.05f) break;
            int n = 18;
            for (int i = 0; i < n; i++) { float f = i / (n - 1f) * rise, a = k * PI + f * 7.5f + t * 0.14f, q = 0.82f - 0.22f * f; X[i] = cos(a) * q; Y[i] = 0.08f + 1.85f * f; Z[i] = sin(a) * q; W[i] = (0.17f * (1 - i / (float) n) + 0.035f) * thin; }
            FlowSolids.metal(m, n, 7, left);
        }
        for (int i = 0, n = m.some(9, 6); i < n; i++) {
            float g = ease((t - 5 - i) / 8) * left; if (g <= 0) continue;
            float a = i * TAU / n + t * 0.028f, c = cos(a), d = sin(a), y = 0.4f + 0.3f * (i % 3) + 0.05f * sin(t * 0.11f + i), s = 0.44f * g;
            plate(m, c * 1.3f, y, d * 1.3f, c, d, s, left);
            for (int k = 0; k <= 6; k++) { float b = k * TAU / 6 + PI / 2, u = cos(b) * s * 1.05f; m.point(c * 1.33f - d * u, y + sin(b) * s * 1.3f, d * 1.33f + c * u, 0.045f, alpha(WHITE, left)); }
            m.ribbon(RIBBON, false, 0, 0.5f);
            if (frac(t / 30f - i / (float) n) < 0.22f) glint(m, c * 1.4f, y + 0.2f, d * 1.4f, 0.8f, left);
        }
        ripple(m, 0, 0.1f, 0, 0, 1, 0, 2.8f, t / 12f, 0xFFDDE8FF);
        floorRing(m, 0.06f, 1.7f * ease(t / 8), 0.05f, 6, t * 0.03f, alpha(WHITE, left));
    }

    /** A six-sided plate of silver that faces outwards: a raised middle and a rim. */
    private static void plate(MagicMesh m, float x, float y, float z, float c, float d, float s, float left) {
        float sx = -d, sz = c;
        for (int ring = 0; ring < 3; ring++) for (int i = 0; i <= 6; i++) {
            float a = i * TAU / 6 + PI / 2, q = ring == 0 ? 0 : ring == 1 ? 0.68f : 1, u = cos(a) * q * s, v = sin(a) * q * s * 1.25f, out = ring == 0 ? 0.3f * s : ring == 1 ? 0.2f * s : 0, px = x + sx * u + c * out, py = y + v, pz = z + sz * u + d * out, tilt = ring == 0 ? 0 : ring == 1 ? 0.25f : 1.1f;
            m.node(px, py, pz, 0.4f, 0.4f, FlowSolids.silver(m, px, py, pz, c + sx * cos(a) * tilt, sin(a) * tilt + 0.15f, d + sz * cos(a) * tilt, left));
        }
        m.net(MOON, false, 7);
    }

    /** Hall of Mirrors: tall arched mirrors close a round hall, each with its corridor of smaller arches inside, and light criss-crosses the floor. */
    private static void hall(MagicMesh m, float t, float dur, float r) {
        float end = clamp((t - dur + 9) / 9), open = ease(t / 9); int n = 8;
        for (int i = 0; i < n; i++) {
            float a = i * TAU / n + PI / n, g = ease((t - i * 0.5f) / 8), c = cos(a), d = sin(a), h = 1.85f, y = h - (1 - g) * 2.6f;
            if (end < 0.3f) {
                mirror(m, c * r, y, d * r, -c, 0, -d, h, 6, false, 1, 0.7f);
                for (int k = 1; k < 4; k++) {                                              // the corridor that goes on in the glass
                    float s = h * (1 - 0.24f * k);
                    for (int j = 0; j <= 16; j++) { outline(6, j % 16 * TAU / 16); float u = ou * s, v = ov * s; m.point(c * (r - 0.06f) - d * u, y + v - 0.12f * k, d * (r - 0.06f) + c * u, 0.05f - 0.008f * k, alpha(blend(WHITE, VIOLET, k / 3f), 1 - 0.2f * k)); }
                    m.ribbon(RIBBON, false, 0, 0.5f);
                }
            }
            shards(m, c * r, h, d * r, 2.0f, 0.5f, end, 6, i, 0);
        }
        floorRing(m, 0.04f, r * open, 0.09f, n, PI / n, alpha(VIOLET, 1 - end));
        floorRing(m, 0.04f, r * 0.6f * open, 0.05f, n, PI / n + t * 0.03f, alpha(PALE, 0.8f * (1 - end)));
        if (t < 8 || end > 0) return;
        float run = (t - 8) / 3.3f; int at = (int) run;
        for (int k = 0; k < 4; k++) {
            int j = at - k; if (j < 0) break;
            float a0 = (j * 3 % n) * TAU / n + PI / n, a1 = ((j + 1) * 3 % n) * TAU / n + PI / n, f = k == 0 ? smooth((run - at) * 1.3f) : 1, q = r * 0.96f, y0 = 0.6f + (j % 3) * 0.55f, y1 = 0.6f + ((j + 1) % 3) * 0.55f, age = (run - at + k) / 4f;
            ray(m, cos(a0) * q, y0, sin(a0) * q, mix(cos(a0), cos(a1), f) * q, mix(y0, y1, f), mix(sin(a0), sin(a1), f) * q, 0.11f * (1 - age) + 0.012f, t, 1);
            if (k == 0 && f > 0.8f) glint(m, cos(a1) * q * 0.97f, y1, sin(a1) * q * 0.97f, 0.9f, 1);
        }
        ripple(m, 0, 0.1f, 0, 0, 1, 0, r, frac(t / 10f), VIOLET);                          // the beat at which it hurts
    }

    // ------------------------------------------------------------------ bursts
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        switch (spell) {
            case REFRAIN -> { float e = clamp(t / dur); splash(m, 0, 0, 0, 0, 2.6f * p, e * 1.2f, 14); ripple(m, 0, 0, 0, 1, 0, 0, 2.8f * p, e * 1.4f, VIOLET); ripple(m, 0, 0, 0, 1, 0, 0, 2.0f * p, e * 1.4f - 0.2f, WHITE); if (e < 0.25f) mirror(m, 0, 0, 0, 1, 0, 0, 1.6f * p, 0, true, 1, 0.5f); else shards(m, 0, 0, 0, 3.0f * p, 0.75f * p, (e - 0.25f) / 0.75f, 24, 3, -1.45f); }
            case DOUBLE -> stepOut(m, t, dur);
            case STEP -> door(m, t, dur, -1);
            case METEOR -> meteorite(m, t, dur, p);
            case BRIGADE -> { float e = clamp(t / dur), r = 5.1f; floorRing(m, 0, r + 0.6f * ease(e), 0.2f * (1 - e), 24, 0, alpha(WHITE, 1 - e * e)); for (int i = 0, n = m.some(8, 5); i < n; i++) { float a = i * TAU / n + 0.4f; glint(m, cos(a) * (r + 0.3f), 0.5f * (i % 3), sin(a) * (r + 0.3f), 2.0f * sin(e * PI), 1); float o = r + 2.0f * ease(e); cut(m, cos(a) * o, 0.5f * (i % 3), sin(a) * o, cos(a) * 1.2f, 0, sin(a) * 1.2f, 0.18f * (1 - e), VIOLET, 1); } }
            case SHARD -> shatter(m, t, dur, p);
            case GLINT -> flash(m, t, dur, p);
            case DRAGON -> impact(m, t, dur, p);
            default -> { return false; }
        }
        return true;
    }

    /** Real Double: a tall glass rises, rings run over it, and a double of mirror glass walks out of it; the pane bursts behind him. */
    private static void stepOut(MagicMesh m, float t, float dur) {
        float g = ease(t / 6), e = clamp((t - 0.55f * dur) / (0.45f * dur)), out = smooth((t - 4) / (0.4f * dur)), x = 0.9f, y = 0.4f;
        if (e < 0.25f) mirror(m, x, -1 + 1.95f * g, 0, -1, 0, 0, 1.95f * g, 6, true, 1, 0.85f); else shards(m, x, y, 0, 2.4f, 0.5f, (e - 0.25f) / 0.75f, 22, 4, -1);
        for (int i = 0; i < 3; i++) ripple(m, x - 0.12f, y + 0.2f, 0, 1, 0, 0, 1.7f, (t - 3 - i * 3) / 10f, i == 1 ? WHITE : VIOLET);
        if (t > 4) twin(m, x - 0.15f - 0.75f * out, -1, 0, -1, t * 0.8f * (1 - out * out), 0.062f, 1 - smooth((t - 0.6f * dur) / (0.4f * dur)));
        float apart = ease((t - 5) / (0.45f * dur));
        for (int k = -1; k < 2; k += 2) if (t > 5) twin(m, x - 0.6f, -1, k * 1.7f * apart, -1, t * 0.8f, 0.055f, 0.7f * (1 - smooth((t - 0.4f * dur) / (0.5f * dur))));
        float scan = frac(t / 14f); if (t > 6 && out > 0.1f) floorRing(m, -1 + 2.1f * scan, 0.55f, 0.04f, 4, PI / 4, alpha(PALE, sin(scan * PI) * (1 - e)));
        floorRing(m, -0.96f, 1.9f * g, 0.08f, 4, 0, alpha(VIOLET, 1 - e));
        for (int k = -1; k < 2; k += 2) cut(m, x, y + 0.3f, k * 1.75f, 0, 2.2f * g, 0, 0.13f * (1 - smooth((t - 5) / 8)), VIOLET, 1);
    }

    /** Mirrors Meteorite, the strike: a blade-edged mirror slams point first into the ground in a star of glare and throws up a crown of razor glass. */
    private static void meteorite(MagicMesh m, float t, float dur, float p) {
        float s = p / 1.1f, e = clamp(t / dur), stuck = 1 - smooth((e - 0.55f) / 0.12f), ground = -0.5f, up = ease(t / 4);
        float trail = 1 - smooth(t / 8); if (trail > 0) { cut(m, 0, ground + 4, 0, 0, 4, 0, 0.45f * trail, VIOLET, trail); cut(m, 0, ground + 3, 0, 0, 3, 0, 0.14f * trail, VIOLET, trail); }
        if (stuck > 0.3f) { PaintFigure.rest(); BLADE.draw(m, 0, ground + 0.95f * s, 0, 0.084f * s, 0.7f, 0.12f, -99, 99, 0.1f, WHITE); }
        shards(m, 0, ground + 1.0f * s, 0, 2.6f * s, 0.5f * s, clamp((e - 0.55f) / 0.45f), 18, 6, ground);
        float glare = 1 - smooth(e / 0.4f);
        if (glare > 0) { float l = 2.8f * s * ease(t / 3); cut(m, 0, ground + 0.9f, 0, 0, 0, l, 0.2f * glare, VIOLET, glare); cut(m, 0, ground + 0.9f, 0, l, 0, 0, 0.2f * glare, VIOLET, glare); m.light(0, ground + 0.8f, 0, 1.6f * s, PALE, glare); }
        float crown = 1 - smooth((e - 0.6f) / 0.4f);
        for (int i = 0, n = m.some(10, 7); i < n; i++) { float a = i * TAU / n + 0.3f, q = 0.7f * s + 1.3f * s * up, h = (0.75f + 0.8f * rnd(i, 2)) * s * up * crown; point3(m, cos(a) * q, ground, sin(a) * q, cos(a) * h * 0.55f, h, sin(a) * h * 0.55f, 0.24f * s * crown, 0.2f * s * crown, 0.2f, 0.45f, 4, a, i % 3 == 0 ? DEEP : SHARD0, i % 3 == 0 ? PALE : WHITE, 1); }
        floorRing(m, ground + 0.05f, 2.5f * s * ease(e * 2.5f), 0.16f * (1 - e), 20, 0, alpha(VIOLET, 1 - e));
    }

    /** Shard Shot's break: a pane stands where it struck, then stars out into broad blades of glass that rise over the foe and drop. */
    private static void shatter(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), out = ease(t / 3), gone = smooth((e - 0.45f) / 0.5f);
        if (t < 3) mirror(m, -0.3f, 0.3f, 0, -1, 0, 0, 2.0f * p * ease(t), 2, true, 1, 0.5f);
        for (int i = 0, n = m.some(11, 7); i < n; i++) {
            float a = i * TAU / n + 0.3f, x = way(i, n, 0) * 0.5f, y = cos(a), z = sin(a), l = (2.1f + 1.0f * rnd(i, 4)) * p * out * (1 - gone), o = 0.2f + 0.8f * p * e, up = y > 0 ? 1.35f : 0.8f;
            point3(m, x * o, y * o + 0.3f - 1.2f * e * e, z * o, x * l, y * l * up, z * l, 0.55f * p * (1 - gone), 0.1f, 0.25f, 0.3f, 4, i, i % 3 == 0 ? DEEP : SHARD0, i % 3 == 0 ? PALE : WHITE, 1);
        }
        shards(m, 0, 0.3f, 0, 2.4f * p, 0.4f * p, e, 16, 8, -1.45f);
        if (e < 0.5f) glint(m, 0, 0.3f, 0, 3.0f * p * out, 1 - e / 0.5f);
        ripple(m, 0, 0.3f, 0, 1, 0, 0, 2.4f * p, e * 1.4f, VIOLET); ripple(m, 0, -1.3f, 0, 0, 1, 0, 2.2f * p, e * 1.3f, WHITE);
    }

    /** Glint Flash: a hand mirror is lifted over the head, catches the sun and blazes it out in long needles to the edge of the flash. */
    private static void flash(MagicMesh m, float t, float dur, float p) {
        float reach = 3 * p, up = ease(t / 4), left = 1 - smooth((t - dur + 7) / 7), y = 0.5f + 1.35f * up, blaze = ease((t - 3) / 3), fade = 1 - smooth((t - 9) / (dur - 9));
        float dx = m.eye(0), dy = (m.eye(1) - y) * 0.3f, dz = m.eye(2);
        mirror(m, 0, y, 0, dx, dy, dz, 0.68f * up * left, 1, true, left, 1);
        point3(m, 0, y - 0.55f * up, 0, 0, -0.55f * up, 0, 0.09f, 0.07f, 0.4f, 1, 5, 0, FRAME0, FRAME1, left);
        if (blaze <= 0) return;
        for (int i = 0, n = m.some(12, 8); i < n; i++) {                                   // the needles of glare
            float a = i * TAU / n + 0.13f, l = reach * blaze * (i % 2 == 0 ? 1 : 0.62f), tilt = i % 2 == 0 ? 0.0f : 0.3f;
            float c = cos(a), d = sin(a), o = 0.55f;
            cut(m, c * (o + l * 0.5f), y + tilt * l * 0.5f, d * (o + l * 0.5f), c * l * 0.5f, tilt * l * 0.5f, d * l * 0.5f, 0.11f * fade, i % 2 == 0 ? 0xFFFFD060 : VIOLET, fade);
        }
        m.sprite(SOFT, true, 0, y, 0, 1.5f * blaze, 0, alpha(0xFFFFF3C8, 0.55f * fade)); m.light(0, y, 0, 0.8f, WHITE, fade);
        floorRing(m, -0.95f, reach * blaze, 0.22f * fade, 24, 0, alpha(0xFFFFE9A0, fade));
        floorRing(m, -0.9f, reach * 0.6f * blaze, 0.1f * fade, 24, 0, alpha(WHITE, fade));
        ripple(m, 0, 0.1f, 0, 0, 1, 0, reach, (t - 4) / 12f, WHITE);
    }

    /** Meteor Dragon's landing: a mark of light tightens where it will fall, then the meteor bursts in a pillar, rings and great blades of mirror. */
    private static void impact(MagicMesh m, float t, float dur, float p) {
        float s = Math.min(3.5f, p) / 3, hit = 10, ground = -1.2f;
        if (t < hit) {
            float f = t / hit, y = ground + 0.8f + 10 * (1 - f * f), r = (0.6f + 0.8f * f) * s;
            glint(m, 0, y, 0, 1.6f + 1.6f * f, 1); cut(m, 0, y + 2.6f, 0, 0, 2.6f, 0, 0.6f * r, VIOLET, 0.9f);
            for (int i = 0, n = m.some(6, 4); i < n; i++) { float a = i * TAU / n + t * 0.5f; point3(m, 0, y, 0, cos(a) * r * 1.6f, sin(a * 2) * r, sin(a) * r * 1.6f, 0.4f * r, 0.3f * r, 0.3f, 0.3f, 4, a, i % 2 == 0 ? DEEP : SHARD0, i % 2 == 0 ? PALE : WHITE, 1); }
            hoop(m, 0, ground + 0.1f, 0, 0, 1, 0, 4 * s * (1.3f - 0.8f * f), 0.16f, 0.16f, t * 0.2f, 16, VIOLET, WHITE, 0.4f + 0.6f * f);
            return;
        }
        float e = clamp((t - hit) / (dur - hit)), up = ease(e * 3.5f), fade = 1 - smooth((e - 0.45f) / 0.55f);
        for (int i = 0; i < 6; i++) { float f = i / 5f; X[i] = 0; Y[i] = ground + 9 * f * up; Z[i] = 0; W[i] = Math.max(0.01f, (1.25f - 0.8f * f) * s * fade * fade); }
        rimmed(m, 6, 10, RAY, VIOLET, fade);
        for (int i = 0, n = m.some(12, 8); i < n; i++) {
            float a = i * TAU / n, q = (0.9f + 2.2f * up) * s, h = (i % 2 == 0 ? 3.4f : 2.0f) * s * up * fade, lean = i % 2 == 0 ? 0.55f : 1.1f;
            point3(m, cos(a) * q, ground, sin(a) * q, cos(a) * h * lean, h, sin(a) * h * lean, 0.55f * s * fade, 0.4f * s * fade, 0.25f, 0.35f, 4, a, i % 3 == 0 ? DEEP : SHARD0, i % 3 == 0 ? PALE : WHITE, 1);
        }
        splash(m, 0, 0, 0, 0, 3.6f * s, e, 16); shards(m, 0, 0.4f, 0, 4.2f * s, 0.7f * s, e, 22, 11, ground);
        floorRing(m, ground + 0.1f, 4.2f * s * ease(e * 1.8f), 0.3f * (1 - e), 24, 0, alpha(VIOLET, 1 - e));
        ripple(m, 0, ground + 0.6f, 0, 0, 1, 0, 5 * s, e * 1.4f, WHITE);
        m.light(0, 0, 0, 3 * s, PALE, 1 - smooth(e * 2));
    }
}
