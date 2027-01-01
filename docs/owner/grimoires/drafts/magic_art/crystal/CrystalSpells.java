package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Crystal Magic, one drawing for every spell: clear faceted crystal with a hard white edge that splits the light into its colours. */
final class CrystalSpells extends MagicArt {
    private static final String[] PAGES = {"crystal_strike", "crystal_shards", "prism_beam", "shatter_burst", "crystal_cage", "prism_step", "crystal_scope", "crystal_armor",
            "crystal_garden", "prism_dome", "grand_prism", "crystal_resonance", "refraction_veil", "geode_trap", "crystal_tide"};
    private static final int STRIKE = 0, SHARDS = 1, BEAM = 2, SHATTER = 3, CAGE = 4, STEP = 5, SCOPE = 6, ARMOR = 7, GARDEN = 8, DOME = 9, CANNON = 10, RESONANCE = 11, VEIL = 12, GEODE = 13, TIDE = 14;
    private static final int DEEP = 0xFF2C62B4, MIDDLE = 0xFF62B0E8, PALE = 0xFFD2F7FF, WHITE = 0xFFFFFFFF, INK = 0xFF101C48, TINT = 0xFF241A62, HAZE = 0xFF8C7CE0;
    private static final int[] SPEC = {0xFFFF4668, 0xFFFF9C30, 0xFFFFE23C, 0xFF3CE870, 0xFF30D4FF, 0xFF4C70FF, 0xFFB450FF};

    private static final int KIT = NAMES.length - 1;
    private static final PaintFigure HELM = new PaintFigure("crystal_helm", KIT), GEODE_F = new PaintFigure("crystal_geode", KIT);

    @Override String[] pages() { return PAGES; }

    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float L, float p) {
        switch (spell) {
            case STRIKE -> strike(m, t, dur, L, p);
            case SHARDS -> shard(m, t, dur, L, p);
            case BEAM -> prismBeam(m, t, dur, L, p);
            case SHATTER -> seed(m, t, dur, L, p);
            case CAGE -> claws(m, t, dur, L, p);
            case STEP -> step(m, t, dur, L);
            case CANNON -> cannon(m, t, dur, L);
            default -> { return false; }
        }
        return true;
    }

    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        switch (spell) {
            case CAGE -> cage(m, t, dur, r);
            case SCOPE -> scope(m, t, dur);
            case ARMOR -> armor(m, t, dur);
            case GARDEN -> garden(m, t, dur, r);
            case DOME -> dome(m, t, dur, r);
            case CANNON -> gather(m, t, dur, r);
            case RESONANCE -> resonance(m, t, dur, r);
            case VEIL -> veil(m, t, dur);
            case GEODE -> geode(m, t, dur, r);
            case TIDE -> tide(m, t, dur);
            default -> { return false; }
        }
        return true;
    }

    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        switch (spell) {
            case STRIKE -> marked(m, t, dur, p);
            case SHARDS -> stuck(m, t, dur, p);
            case BEAM -> dispersion(m, t, dur, p);
            case SHATTER -> shattered(m, t, dur, p);
            case GARDEN -> pulse(m, t, dur, p);
            case DOME -> mirrored(m, t, dur, p);
            case CANNON -> { if (dur >= 26) nova(m, t, dur, p); else if (dur >= 20) motes(m, t, dur); else impaled(m, t, dur, p); }
            case RESONANCE -> note(m, t, dur, p);
            case GEODE -> spray(m, t, dur, p);
            default -> { return false; }
        }
        return true;
    }

    // ------------------------------------------------------------------ crystal, glass and split light
    /** The colour of the split light at {@code f} turns round the rainbow. */
    private static int spec(float f) { float k = frac(f) * 7; int i = Math.min(6, (int) k); return blend(SPEC[i], SPEC[(i + 1) % 7], k - i); }

    /** A line of light or glass through three points. */
    private static void edge(MagicMesh m, float ax, float ay, float az, float bx, float by, float bz, float w, int c0, int c1, boolean light) {
        m.point(ax, ay, az, w, c0); m.point((ax + bx) / 2, (ay + by) / 2, (az + bz) / 2, w * 1.15f, blend(c0, c1, 0.5f) & 0xFFFFFF | Math.max(c0 >>> 24, c1 >>> 24) << 24); m.point(bx, by, bz, w, c1); m.ribbon(RIBBON, light, 0, 0.5f);
    }
    private static void quad(MagicMesh m, float ax, float ay, float az, float bx, float by, float bz, float cx, float cy, float cz, float dx, float dy, float dz, int c0, int c1, int c2, int c3) {
        m.node(ax, ay, az, 0.5f, 0.5f, c0); m.node(bx, by, bz, 0.5f, 0.5f, c1); m.node(dx, dy, dz, 0.5f, 0.5f, c3); m.node(cx, cy, cz, 0.5f, 0.5f, c2); m.net(SOFT, false, 2);
    }

    private static void slab(MagicMesh m, float ax, float ay, float az, float bx, float by, float bz, float cx, float cy, float cz, float dx, float dy, float dz, int c0, int c1, int c2, int c3) {
        m.node(ax, ay, az, 0.4f, 0.4f, c0); m.node(bx, by, bz, 0.4f, 0.4f, c1); m.node(dx, dy, dz, 0.4f, 0.4f, c3); m.node(cx, cy, cz, 0.4f, 0.4f, c2); m.net(MOON, false, 2);
    }

    /** A clear six-sided crystal from a foot along d: see-through faces, colours caught at its foot and its point, white edges that run into red, green, violet. */
    private static void gem(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float half, float turn, int deep, float left) {
        int pale = deep == TINT ? HAZE : PALE;
        if (left < 0.03f || len(dx, dy, dz) < 0.02f || half < 0.004f) return;
        axes(dx, dy, dz);
        int sides = m.some(6, 4); float belly = 0.72f, hue = turn * 0.16f;
        for (int s = 0; s < sides; s++) {
            float a = turn + TAU * s / sides, b = turn + TAU * (s + 1) / sides, c = (a + b) / 2, nx = F[3] * cos(c) + F[6] * sin(c), ny = F[4] * cos(c) + F[7] * sin(c), nz = F[5] * cos(c) + F[8] * sin(c);
            if (nx * (m.eye(0) - x - nx * half) + ny * (m.eye(1) - y - ny * half) + nz * (m.eye(2) - z - nz * half) <= 0) continue;
            float lit = clamp(0.30f + 0.75f * (nx * 0.36f + ny * 0.62f + nz * 0.36f) + (s % 2 == 0 ? 0.28f : -0.12f));
            int col = blend(blend(deep, INK, 0.35f * clamp(0.5f - lit) * 2), pale, lit), foot = blend(col, spec(hue + s * 0.17f), 0.45f), tip = blend(col, spec(hue + s * 0.17f + 0.45f), 0.45f);
            for (int k = 0; k < 3; k++) for (int e = 0; e < 2; e++) {
                float g = e == 0 ? a : b, r = k == 0 ? half * 0.78f : k == 1 ? half : 0, f = k == 0 ? 0 : k == 1 ? belly : 1;
                m.node(x + dx * f + (F[3] * cos(g) + F[6] * sin(g)) * r, y + dy * f + (F[4] * cos(g) + F[7] * sin(g)) * r, z + dz * f + (F[5] * cos(g) + F[8] * sin(g)) * r, 0.4f, 0.4f, alpha(k == 0 ? foot : k == 2 ? blend(tip, WHITE, 0.4f) : blend(col, WHITE, s % 2 == 0 ? 0.2f : 0), left));
            }
            m.net(MOON, false, 2);
        }
        for (int s = 0; s < sides; s++) {
            float a = turn + TAU * s / sides, ux = F[3] * cos(a) + F[6] * sin(a), uy = F[4] * cos(a) + F[7] * sin(a), uz = F[5] * cos(a) + F[8] * sin(a);
            if (ux * (m.eye(0) - x) + uy * (m.eye(1) - y) + uz * (m.eye(2) - z) < 0) continue;
            boolean dark = s % 2 == 1;
            for (int k = 0; k < 3; k++) { float r = (k == 0 ? half * 0.78f : k == 1 ? half : 0) * 1.04f, f = k == 0 ? 0 : k == 1 ? belly : 1; m.point(x + dx * f + ux * r, y + dy * f + uy * r, z + dz * f + uz * r, 0.014f + half * (dark ? 0.13f : 0.09f), alpha(dark ? INK : k == 1 ? WHITE : blend(spec(hue + s * 0.29f + k * 0.2f), WHITE, 0.35f), left)); }
            m.ribbon(RIBBON, false, 0, 0.5f);
        }
        for (int k = 0; k < 4; k++) { float f = 0.08f + 0.27f * k; m.point(x + dx * f, y + dy * f, z + dz * f, half * 0.3f, alpha(spec(hue + k * 0.27f), 0.45f * left * (k == 0 || k == 3 ? 0.4f : 1))); }
        m.ribbon(SOFT, true, 0, 0.5f);
    }

    /** A flat cut splinter of glass that flashes as it tumbles. */
    private static void splinter(MagicMesh m, float x, float y, float z, float spin, float size, float left) {
        if (left < 0.03f || size < 0.01f) return;
        axes(cos(spin), 0.6f * sin(spin * 0.7f), sin(spin)); float flash = Math.abs(sin(spin * 1.4f));
        for (int k = 0; k < 4; k++) { float g = spin + (k == 0 ? 0 : k == 1 ? 1.25f : k == 2 ? PI : PI + 1.9f), q = size * (k % 2 == 0 ? 1.35f : 0.55f); X[k] = x + (F[3] * cos(g) + F[6] * sin(g)) * q; Y[k] = y + (F[4] * cos(g) + F[7] * sin(g)) * q; Z[k] = z + (F[5] * cos(g) + F[8] * sin(g)) * q; }
        slab(m, X[0], Y[0], Z[0], X[1], Y[1], Z[1], X[2], Y[2], Z[2], X[3], Y[3], Z[3], alpha(blend(DEEP, PALE, 0.9f * flash), left), alpha(blend(MIDDLE, spec(spin * 0.2f), 0.4f), left), alpha(PALE, left), alpha(blend(DEEP, spec(spin * 0.2f + 0.5f), 0.4f), left));
        for (int k = 0; k < 5; k++) m.point(X[k % 4], Y[k % 4], Z[k % 4], 0.012f + 0.08f * size, alpha(blend(spec(spin * 0.1f + k * 0.21f), WHITE, flash), left));
        m.ribbon(RIBBON, false, 0, 0.5f);
    }
    /** Splinters thrown from a point to {@code reach}, falling; {@code e} 0..1. */
    private static void shards(MagicMesh m, float x, float y, float z, float reach, float e, int many, int salt, float size) {
        if (e <= 0 || e >= 1) return;
        for (int i = 0, n = m.some(many, many / 3); i < n; i++) { float d = reach * (0.45f + 0.6f * rnd(i, salt)) * ease(e); splinter(m, x + way(i, n, 0) * d, y + way(i, n, 1) * d * 0.75f - 0.45f * reach * e * e, z + way(i, n, 2) * d, i + e * 8 * (0.5f + rnd(i, salt + 1)), size * (0.6f + 0.8f * rnd(i, salt + 2)), 1 - e * e * e); }
    }

    /** A flat ring of split light across n: a polygon of {@code sides}, its colour going once round the rainbow. */
    private static void ring(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float r, int sides, float wide, float spin, float left) {
        if (left < 0.04f || r < 0.05f) return;
        axes(nx, ny, nz);
        for (int o = 0; o < 2; o++) {
            for (int i = 0; i <= sides; i++) { float a = spin + TAU * i / sides, c = cos(a) * r * (o == 0 ? 1 : 0.93f), s = sin(a) * r * (o == 0 ? 1 : 0.93f); m.point(x + F[3] * c + F[6] * s, y + F[4] * c + F[7] * s, z + F[5] * c + F[8] * s, o == 0 ? wide : wide * 0.5f, alpha(o == 0 ? spec(i / (float) sides + spin * 0.1f) : WHITE, left)); }
            m.ribbon(RIBBON, false, 0, 0.5f);
        }
    }

    /** A pane of clear glass: four corners round c, half sides u and v, a faint face and a rim of split light. */
    private static void pane(MagicMesh m, float x, float y, float z, float ux, float uy, float uz, float vx, float vy, float vz, float hue, float body, float left) {
        if (left < 0.04f) return;
        quad(m, x - ux - vx, y - uy - vy, z - uz - vz, x + ux - vx, y + uy - vy, z + uz - vz, x + ux + vx, y + uy + vy, z + uz + vz, x - ux + vx, y - uy + vy, z - uz + vz,
                alpha(blend(DEEP, spec(hue), 0.35f), body * left), alpha(MIDDLE, body * 0.7f * left), alpha(PALE, body * left), alpha(blend(MIDDLE, spec(hue + 0.4f), 0.45f), body * 0.7f * left));
        float w = 0.022f + 0.02f * Math.min(1.5f, len(ux, uy, uz));
        m.point(x - ux - vx, y - uy - vy, z - uz - vz, w, alpha(spec(hue), left)); m.point(x + ux - vx, y + uy - vy, z + uz - vz, w, alpha(WHITE, left)); m.point(x + ux + vx, y + uy + vy, z + uz + vz, w, alpha(spec(hue + 0.33f), left));
        m.point(x - ux + vx, y - uy + vy, z - uz + vz, w, alpha(WHITE, left)); m.point(x - ux - vx, y - uy - vy, z - uz - vz, w, alpha(spec(hue + 0.66f), left)); m.ribbon(RIBBON, false, 0, 0.5f);
    }

    /** A standing three-sided prism of glass, the thing that splits the light. */
    private static void prism(MagicMesh m, float x, float y, float z, float high, float r, float turn, float left) {
        if (left < 0.04f || r < 0.02f) return;
        for (int pass = 0; pass < 2; pass++) for (int s = 0; s < 3; s++) {
            float a = turn + TAU * s / 3, b = turn + TAU * (s + 1) / 3, c = (a + b) / 2; boolean near = cos(c) * (m.eye(0) - x - cos(c) * r * 0.5f) + sin(c) * (m.eye(2) - z - sin(c) * r * 0.5f) > 0; if (near != (pass == 1)) continue;
            if (near) slab(m, x + cos(a) * r, y - high / 2, z + sin(a) * r, x + cos(b) * r, y - high / 2, z + sin(b) * r, x + cos(b) * r, y + high / 2, z + sin(b) * r, x + cos(a) * r, y + high / 2, z + sin(a) * r,
                    alpha(blend(DEEP, spec(s * 0.33f), 0.3f), left), alpha(blend(DEEP, MIDDLE, 0.5f), left), alpha(blend(PALE, spec(s * 0.33f + 0.5f), 0.3f), left), alpha(PALE, left));
        }
        for (int s = 0; s < 3; s++) {
            float a = turn + TAU * s / 3, b = turn + TAU * (s + 1) / 3, w = 0.03f + 0.05f * r;
            edge(m, x + cos(a) * r, y - high / 2, z + sin(a) * r, x + cos(a) * r, y + high / 2, z + sin(a) * r, w, alpha(spec(s * 0.33f), left), alpha(spec(s * 0.33f + 0.3f), left), false);
            for (int k = -1; k < 2; k += 2) edge(m, x + cos(a) * r, y + k * high / 2, z + sin(a) * r, x + cos(b) * r, y + k * high / 2, z + sin(b) * r, w, alpha(WHITE, left), alpha(spec(s * 0.33f + 0.6f), left), false);
        }
    }

    // ------------------------------------------------------------------ Crystal Strike
    /** A great crystal spear with swept blades, a wake of seven colours, and a ring punched open at every few blocks it passes. */
    private static void strike(MagicMesh m, float t, float dur, float L, float p) {
        float go = clamp(t / (dur - 1.5f)), head = 1.4f + (L - 1.4f) * go, s = Math.min(1.45f, 0.55f + 0.65f * p) * ease(0.4f + t / 4), left = 1 - smooth((t - dur + 2.5f) / 2.5f), l = 2.5f * s;
        for (int c = 0; c < 7; c++) { for (int i = 0; i <= 6; i++) { float f = i / 6f, x = Math.max(0.3f, head - 0.6f * l - 8 * (1 - f)), o = (c - 3) * (0.09f + 0.24f * (1 - f)); m.point(x, (c - 3) * 0.05f * (1 - f) + 0.05f * sin(f * 8 + c), o, 0.11f * s * (0.3f + f), alpha(SPEC[c], left * smooth(f * 2.4f) * 0.95f)); } m.ribbon(RIBBON, false, 0, 0.5f); }
        for (int k = 0; k < 4; k++) {
            float a = PI / 4 + k * PI / 2 + t * 0.12f, c = cos(a), q = sin(a);
            gem(m, head - 0.55f * l, c * 0.14f * s, q * 0.14f * s, -1.25f * s, c * 1.3f * s, q * 1.3f * s, 0.19f * s, k, DEEP, left); gem(m, head - 0.25f * l, 0, 0, -0.55f * s, sin(a) * 0.65f * s, -cos(a) * 0.65f * s, 0.11f * s, k + 2, DEEP, left);
            float bx = head - 0.55f * l - 1.2f * s, by = c * 1.45f * s, bz = q * 1.45f * s;
            edge(m, bx, by, bz, Math.max(0.6f, bx - 4.5f), by * 1.1f, bz * 1.1f, 0.075f * s, alpha(spec(k * 0.25f), left), alpha(spec(k * 0.25f + 0.2f), 0), false);
        }
        gem(m, head - 0.6f * l, 0, 0, -0.55f * l, 0, 0, 0.38f * s, t * 0.2f, DEEP, left); gem(m, head - 0.6f * l, 0, 0, 1.3f * l, 0, 0, 0.38f * s, t * 0.2f, DEEP, left);
        m.sprite(SPARK, true, head + 0.7f * l, 0, 0, 0.6f * s * left, t * 0.25f, WHITE); m.halo(head, 0, 0, 0.4f, 0.9f * s, alpha(PALE, 0.3f * left));
        float open = ease(t / 5);
        for (int k = -1; k < 2; k += 2) for (int i = 0; i < 3; i++) { float a = 0.75f - 0.45f * i, far = (1.0f + 0.25f * (1 - i % 2)) * open; gem(m, 1.1f - 0.2f * i, sin(a) * 0.5f * far, k * cos(a) * 0.9f * far, 0.55f, sin(a) * 1.1f * far, k * cos(a) * 1.25f * far, 0.14f, i + k, DEEP, left * open); }
        ring(m, 1.2f, 0, 0, 1, 0, 0, 0.6f + 1.9f * ease(t / dur), 6, 0.08f, t * 0.05f, left);
        for (int i = 1; i < 4; i++) { float x = 1.4f + (L - 3) * i / 4f, age = (t - (dur - 1.5f) * (x - 1.4f) / (L - 1.4f)) / 7; if (age <= 0 || age >= 1) continue; ring(m, x, 0, 0, 1, 0, 0, (1.0f + 1.2f * ease(age)) * s, 6, 0.10f * s * (1 - 0.5f * age), i * 0.5f + age, 1 - age * age); }
    }
    /** Where it ends it breaks into a flat six-point star of crystal, and a diamond mark is left standing over the spot (the foe it went through glows). */
    private static void marked(MagicMesh m, float t, float dur, float p) {
        p *= 1.3f;
        float e = t / dur, g = ease(t / 4), left = 1 - smooth((e - 0.7f) / 0.3f), dx = -m.eye(2), dz = m.eye(0), l = Math.max(0.01f, len(dx, 0, dz)); dx /= l; dz /= l;      // across the line of sight
        for (int i = 0; i < 6; i++) { float a = i * TAU / 6 + PI / 6 + t * 0.03f, c = cos(a), s = sin(a), r = p * (0.25f + 0.35f * g); gem(m, dx * c * r, s * r, dz * c * r, dx * c * p * 1.6f * g, s * p * 1.6f * g, dz * c * p * 1.6f * g, 0.38f * p * g, i, DEEP, left); }
        float y = 0.9f * p + 0.5f + 0.1f * sin(t * 0.3f);
        gem(m, 0, y + 0.55f, 0, 0, 0.6f * g, 0, 0.26f * g, t * 0.2f, DEEP, left); gem(m, 0, y + 0.55f, 0, 0, -0.6f * g, 0, 0.26f * g, t * 0.2f, DEEP, left);
        ring(m, 0, y + 0.55f, 0, -dz, 0, dx, 0.75f * g, 4, 0.06f, 0, left);
        ring(m, 0, -0.9f, 0, 0, 1, 0, 1.9f * p * ease(e * 2), 6, 0.11f * p * (1 - e), t * 0.05f, 1 - e);
        shards(m, 0, 0, 0, 2.2f * p, e * 1.3f, 20, 3, 0.13f * p);
        m.light(0, 0, 0, 1.2f * p * (1 - e), PALE, clamp(1 - e * 3));
    }

    // ------------------------------------------------------------------ Crystal Shards
    /** One splinter of the handful: a long cut point with three swept fins that wheel round it, two threads of colour behind. */
    private static void shard(MagicMesh m, float t, float dur, float L, float p) {
        float go = clamp(t / (dur - 1)), head = 1.1f + (L - 1.1f) * go, s = Math.min(1.9f, 1.0f + 1.0f * p) * ease(0.4f + t / 4), left = 1 - smooth((t - dur + 2.5f) / 2.5f), spin = t * 0.7f;
        gem(m, head - 0.45f * s, 0, 0, 1.4f * s, 0, 0, 0.34f * s, spin, DEEP, left); gem(m, head - 0.45f * s, 0, 0, -0.55f * s, 0, 0, 0.34f * s, spin, DEEP, left);
        for (int k = 0; k < 3; k++) { float a = spin + k * TAU / 3; gem(m, head - 0.3f * s, 0, 0, -0.75f * s, cos(a) * 0.95f * s, sin(a) * 0.95f * s, 0.2f * s, k, DEEP, left); }
        for (int k = 0; k < 3; k++) { for (int i = 0; i <= 12; i++) { float f = i / 12f, x = 0.9f + Math.max(0, head - 0.6f * s - 0.9f) * f, a = x * 0.8f - t * 0.6f + k * TAU / 3, q = s * (0.9f - f * 0.5f) * smooth(t / 3); m.point(x, cos(a) * q, sin(a) * q, 0.06f + 0.07f * s * f, alpha(spec(k * 0.33f + f * 0.5f), left * (0.65f + 0.35f * f))); } m.ribbon(RIBBON, false, 0, 0.5f); }
        m.sprite(SPARK, true, head + 0.75f * s, 0, 0, 0.32f * s * left, spin, WHITE);
        if (t < 7) { for (int i = 0, n = m.some(5, 3); i < n; i++) { float a = i * 1.7f + 0.4f, q = 0.6f + 1.7f * ease(t / 7); splinter(m, 1.0f, sin(a) * q * 0.7f, cos(a) * q, i + t * 0.6f, 0.24f * p, 1 - t / 7); } ring(m, 0.9f, 0, 0, 1, 0, 0, 0.3f + 1.3f * ease(t / 6), 4, 0.05f, t * 0.3f, 1 - t / 7); }
    }
    /** Splinters stab in from round about and stick, and the magic the foe loses drips out. */
    private static void stuck(MagicMesh m, float t, float dur, float p) {
        float e = t / dur, g = ease(t / 3), left = 1 - smooth((e - 0.65f) / 0.35f);
        for (int i = 0; i < 5; i++) { float a = i * 2.4f + 0.3f, h = -0.3f + 0.36f * i, cx = cos(a), cz = sin(a), from = 3.6f * p - 1.95f * p * g, drop = 0.9f * smooth((e - 0.6f) / 0.4f);
            gem(m, cx * from, h * p * 0.9f + 0.75f * from - drop, cz * from, -cx * 2.2f * p, -1.5f * p, -cz * 2.2f * p, 0.36f * p, i, DEEP, left); }
        float grow = ease((t - 2) / 4) * (1 - smooth((e - 0.65f) / 0.35f));                              // and the foe's own crystal bursts up from under him
        for (int i = 0; i < 5 && grow > 0.04f; i++) { float a = i * TAU / 5 + 0.9f, h = (2.2f + 1.0f * (i % 2)) * p * grow; gem(m, cos(a) * 0.7f * p, -1, sin(a) * 0.7f * p, cos(a) * h * 0.6f, h, sin(a) * h * 0.6f, 0.36f * p * grow, i + 1, DEEP, left); }
        float sx = -m.eye(2), sz = m.eye(0), sl = Math.max(0.01f, len(sx, 0, sz)), reach = 2.4f * p * ease(t / 3); sx = sx / sl * reach; sz = sz / sl * reach;
        for (int k = -1; k < 2; k += 2) edge(m, -sx, -k * reach * 0.62f, -sz, sx, k * reach * 0.62f, sz, 0.13f * p * (1 - e), alpha(spec(0.5f + 0.3f * k), clamp(1.4f - 2 * e)), alpha(spec(0.85f + 0.3f * k), clamp(1.4f - 2 * e)), false);
        ring(m, 0, 0.1f, 0, m.eye(0), 0, m.eye(2), 2.6f * p * ease(e * 2.2f), 4, 0.13f * p * (1 - e), PI / 4, clamp(1 - e * 1.8f));
        for (int i = 0, n = m.some(10, 4); i < n; i++) { float f = clamp(e * 1.4f - 0.3f * rnd(i, 4)), a = i * 2.4f, q = (0.45f + 0.9f * rnd(i, 5)) * p; if (f > 0 && f < 1) m.streak(SPARK, true, cos(a) * q, 0.4f - 1.4f * f * f, sin(a) * q, 0, 0.45f, 0, 0.12f * p, alpha(SPEC[6], 1 - f), alpha(SPEC[5], 0)); }
        m.light(0, 0.1f, 0, 1.2f * p, PALE, clamp(1 - e * 3));
    }

    // ------------------------------------------------------------------ Prism Beam
    /** A white thread from the hand strikes a standing prism and comes out as a lance wrapped in the seven colours; more of them fan off the glass to the sides. */
    private static void prismBeam(MagicMesh m, float t, float dur, float L, float p) {
        float s = Math.min(1.1f, 0.3f + 0.5f * p), at = Math.min(1.9f, 0.4f * L), g = ease(t / 2.5f), left = 1 - smooth((t - dur + 4) / 4), end = at + (L - at) * g;
        edge(m, 0.1f, 0, 0, at, 0, 0, 0.05f * s, alpha(PALE, 0.3f * left), alpha(WHITE, left), false);
        for (int c = 0; c < 7; c++) { for (int i = 0; i <= 12; i++) { float f = i / 12f, x = at + (end - at) * f, a = c * TAU / 7 + x * 0.35f - t * 0.25f, q = 0.46f * s * smooth(f * 7) * (1 - 0.35f * smooth((f - 0.9f) * 10)); m.point(x, cos(a) * q, sin(a) * q, 0.13f * s * (0.4f + 0.6f * smooth(f * 6)), alpha(SPEC[c], left * 0.92f)); } m.ribbon(RIBBON, false, 0, 0.5f); }
        for (int o = 0; o < 2; o++) { for (int i = 0; i <= 10; i++) { float f = i / 10f; m.point(at + (end - at) * f, 0, 0, (o == 0 ? 0.30f : 0.13f) * s * (0.5f + 0.5f * smooth(f * 8)) * left, alpha(o == 0 ? PALE : WHITE, (o == 0 ? 0.55f : 1) * left)); } m.ribbon(RIBBON, o == 0, 0, 0.5f); }
        for (int c = 0; c < 7; c++) { float side = c - 3, far = (2.2f + 1.5f * ease(t / 6)) * s; edge(m, at, 0, 0, at + far * 0.7f, 0.22f * side * far * 0.5f + 0.5f * far, (side < 0 ? -1 : 1) * (0.5f + 0.2f * Math.abs(side)) * far * (c == 3 ? 0 : 1), 0.11f * s, alpha(SPEC[c], left), alpha(SPEC[c], 0), false); }
        prism(m, at, 0, 0, 1.9f * s * g, 0.72f * s * g, t * 0.12f, left);
        for (int i = 0; i < 3; i++) { float x = at + (L - at) * (0.3f + 0.3f * i); if (x < end) ring(m, x, 0, 0, 1, 0, 0, 0.8f * s, 3, 0.06f * s, i + t * 0.2f, left); }
        m.sprite(SPARK, true, at, 0, 0, 0.55f * s * left, -t * 0.2f, WHITE); m.sprite(SPARK, true, end, 0, 0, 0.5f * s * left, t * 0.3f, WHITE);
    }
    /** The light breaks open on the foe: a flat fan of seven broad rays, a glaring white middle, a three-cornered prism ring. */
    private static void dispersion(MagicMesh m, float t, float dur, float p) {
        float e = t / dur, g = ease(t / 4), left = 1 - smooth((e - 0.55f) / 0.45f), dx = -m.eye(2), dz = m.eye(0), l = Math.max(0.01f, len(dx, 0, dz)); dx /= l; dz /= l;
        for (int c = 0; c < 14; c++) {
            float a = c * TAU / 14 + e * 0.5f, q = p * (c % 2 == 0 ? 3.1f : 1.9f) * g, ux = cos(a), uy = sin(a), w = 0.24f * p * (1 - 0.6f * e);
            m.point(dx * ux * 0.2f, uy * 0.2f, dz * ux * 0.2f, w * 0.3f, alpha(WHITE, left)); m.point(dx * ux * q * 0.6f, uy * q * 0.6f, dz * ux * q * 0.6f, w, alpha(SPEC[c % 7], left)); m.point(dx * ux * q, uy * q, dz * ux * q, 0.01f, alpha(SPEC[c % 7], 0.4f * left)); m.ribbon(RIBBON, false, 0, 0.5f);
        }
        ring(m, 0, 0, 0, -dz, 0, dx, 1.7f * p * g, 3, 0.13f * p * (1 - 0.6f * e), PI / 2, left);
        ring(m, 0, 0, 0, -dz, 0, dx, 2.6f * p * ease(e * 1.6f), 3, 0.09f * p * (1 - e), -PI / 2, 1 - e);
        m.light(0, 0, 0, 1.6f * p * (1 - e * 0.6f), WHITE, left); m.sprite(SPARK, true, 0, 0, 0, 1.3f * p * (1 - e), t * 0.1f, WHITE);
        shards(m, 0, 0, 0, 1.8f * p, e, 10, 8, 0.1f * p);
    }

    // ------------------------------------------------------------------ Shatter Burst
    /** The skin of crystal that closes over somebody: two courses of thick facets and a point over the head; {@code grow} 0..1 from the feet up, {@code fly} 0..1 blows it apart. */
    private static void skin(MagicMesh m, float x, float grow, float fly, float reach, float left) {
        if (left < 0.04f) return;
        for (int row = 0; row < 3; row++) for (int i = 0, n = 7; i < n; i++) {
            float g = clamp(grow * 3.4f - row - 0.3f * rnd(i, row)); if (g <= 0.02f) continue;
            float a = TAU * (i + 0.5f * row) / n, c = cos(a), s = sin(a), d = 0.55f + reach * ease(fly) * (0.55f + 0.6f * rnd(i, row + 3)), y = -0.9f + row * 0.72f + (row - 0.6f) * reach * 0.35f * ease(fly) - reach * 0.45f * fly * fly;
            float spin = fly * (3 + 4 * rnd(i, 7)), cx = x + c * d, cz = s * d, h = (row == 2 ? 0.55f : 0.72f) * g;
            gem(m, cx - c * 0.12f * sin(spin), y, cz - s * 0.12f * sin(spin), (-c * (row == 2 ? 0.4f : 0.02f) + sin(spin) * c) * h, cos(spin) * h, (-s * (row == 2 ? 0.4f : 0.02f) + sin(spin) * s) * h, 0.34f * g * (1 - 0.35f * fly), a, DEEP, left);
        }
    }
    /** Crystal runs along to the one looked at, a row of points springing up one after another, and closes over him. */
    private static void seed(MagicMesh m, float t, float dur, float L, float p) {
        float head = L * clamp(t / 4), left = 1 - smooth((t - dur + 2) / 2);
        for (int i = 1, n = m.some((int) Math.min(16, L * 1.4f) + 2, 5); i <= n; i++) {
            float x = L * i / (n + 1f); if (x > head) break;
            float g = ease((t - 4 * x / L) / 2.5f), side = i % 2 == 0 ? 1 : -1, q = 0.6f + 0.9f * i / n;
            gem(m, x, -0.5f - 0.3f * i / n, side * (0.6f + 1.5f * i / n) * (t > 5 ? 1 - smooth((t - 5) / 3) * 0.3f : 1), 0.35f * g, (1.3f + 1.6f * i / n) * g, side * q * 1.1f * g, 0.32f * g, i, DEEP, left);
        }
        edge(m, 0.3f, 0, 0, head, 0, 0, 0.07f, alpha(SPEC[6], 0.4f * left), alpha(PALE, left), false);
        ring(m, 0.9f, 0, 0, 1, 0, 0, 0.5f + 1.1f * ease(t / 5), 6, 0.08f, t * 0.2f, 1 - t / 6);
        skin(m, L, clamp((t - 3) / 3.5f), 0, 0, left);
    }
    /** The statue of crystal stands for a heartbeat with light in its cracks, then comes apart: facets and splinters to four blocks and a half, a ring of broken glass on the ground. */
    private static void shattered(MagicMesh m, float t, float dur, float p) {
        float e = clamp((t - 3) / (dur - 3)), left = 1 - smooth((e - 0.5f) / 0.5f), reach = 2.3f * p;
        skin(m, 0, 1, e, reach, left);
        if (t < 5) for (int i = 0; i < 6; i++) { float a = i * 1.7f; m.point(cos(a) * 0.7f, -0.8f + 0.4f * rnd(i, 2), sin(a) * 0.7f, 0.02f, alpha(WHITE, 1)); m.point(cos(a + 0.5f) * 0.72f, 0.1f * i - 0.2f, sin(a + 0.5f) * 0.72f, 0.07f, alpha(spec(i * 0.15f), 1)); m.point(cos(a + 0.2f) * 0.6f, 1.1f, sin(a + 0.2f) * 0.6f, 0.02f, alpha(WHITE, 1)); m.ribbon(RIBBON, true, 0, 0.5f); }
        if (e <= 0) { m.light(0, 0, 0, 0.8f + t * 0.2f, PALE, 0.7f); return; }
        for (int i = 0, n = m.some(14, 7); i < n; i++) { float a = TAU * (i + 0.4f * rnd(i, 9)) / n, c = cos(a), s = sin(a), q = reach * (0.5f + 0.5f * rnd(i, 10)) * ease(e * 1.4f), up = 0.25f + 0.8f * rnd(i, 11); gem(m, c * q * 0.6f, up * q * 0.3f - 1.6f * e * e, s * q * 0.6f, c * q * 0.55f, up * q * 0.4f - 1.2f * e * e, s * q * 0.55f, 0.16f * p * (1 - 0.5f * e), i, DEEP, left); }
        shards(m, 0, 0.4f, 0, reach * 1.15f, e, 30, 11, 0.21f * p);
        ring(m, 0, -0.9f, 0, 0, 1, 0, reach * ease(e * 1.5f), 24, 0.22f * (1 - e), 0, 1 - smooth((e - 0.4f) / 0.6f));
        for (int i = 0, n = m.some(16, 8); i < n; i++) { float a = TAU * i / n, q = reach * ease(e * 1.5f) * (0.9f + 0.12f * rnd(i, 14)), h = (0.35f + 0.4f * rnd(i, 15)) * sin(PI * clamp(e * 1.2f)); splinter(m, cos(a) * q, -0.9f + h * 0.5f, sin(a) * q, a + e * 3, h * 0.45f, 1 - e); }
        m.light(0, 0.1f, 0, 2.2f * p * (1 - e), PALE, clamp(1 - e * 3));
    }

    // ------------------------------------------------------------------ Crystal Cage
    /** Three dark crystals wind toward the foe in a closing spiral, like the claws of a hand that shuts on him. */
    private static void claws(MagicMesh m, float t, float dur, float L, float p) {
        float go = smooth(t / (dur - 1.5f)) * 0.3f + 0.7f * clamp(t / (dur - 1.5f)), left = 1 - smooth((t - dur + 2) / 2);
        for (int k = 0; k < 3; k++) {
            float hx = 0, hy = 0, hz = 0;
            for (int i = 0; i <= 10; i++) { float f = go * (0.35f + 0.065f * i), a = k * TAU / 3 + f * 5.2f, q = 2.3f * sin(PI * clamp(f * 0.85f + 0.07f)); hx = 0.5f + (L - 0.5f) * f; hy = cos(a) * q * 0.8f; hz = sin(a) * q; m.point(hx, hy, hz, 0.012f * i, alpha(i < 6 ? HAZE : spec(k * 0.33f), left * i / 10f)); }
            m.ribbon(RIBBON, false, 0, 0.5f);
            float a = k * TAU / 3 + go * 5.2f, q = 2.3f * sin(PI * clamp(go * 0.85f + 0.07f));
            gem(m, hx - 0.7f, hy, hz, 2.0f, -cos(a) * q * 0.6f, -sin(a) * q * 0.6f, 0.48f, k, TINT, left);
        }
        ring(m, 0.9f, 0, 0, 1, 0, 0, 1.7f * ease(t / 6), 6, 0.1f, -t * 0.15f, 1 - t / dur);
    }
    /** Six tall beams of tinted crystal rise outside the glass, bend over and lock together overhead round a hanging keystone. */
    private static void cage(MagicMesh m, float t, float dur, float r) {
        float over = t - dur + 8, left = 1 - smooth((over - 3) / 5), R = r * 1.25f, a0 = PI / 6;
        m.sign(SOFT, false, 0, 0.04f, 0, 0, 1, 0, R * 1.35f, 0, alpha(INK, 0.55f * smooth(t / 5) * left));
        ring(m, 0, 0.08f, 0, 0, 1, 0, R * ease(t / 6), 6, 0.12f, a0, left);
        for (int i = 0; i < 6; i++) {
            float a = a0 + i * TAU / 6, c = cos(a), s = sin(a), g1 = ease(t / 4), g2 = ease((t - 2.5f) / 4), g3 = ease((t - 5) / 4), shake = over > 0 ? 0.05f * sin(t * 9 + i) : 0, fall = 1.2f * smooth((over - 3) / 5);
            gem(m, c * (R + 0.1f), -0.2f - fall, s * (R + 0.1f), c * 0.12f * g1 + shake, 2.25f * g1, s * 0.12f * g1, 0.3f, i, TINT, left);
            if (g2 > 0.02f) gem(m, c * (R + 0.2f), 1.85f - fall, s * (R + 0.2f), (-c * R * 0.55f) * g2 + shake, 1.45f * g2, -s * R * 0.55f * g2, 0.27f, i + 1, TINT, left);
            if (g3 > 0.02f) gem(m, c * R * 0.57f, 3.1f - fall, s * R * 0.57f, -c * R * 0.66f * g3, 0.75f * g3, -s * R * 0.66f * g3, 0.21f, i + 2, TINT, left);
            float b = a + TAU / 6, g = ease((t - 4) / 4);
            if (g > 0.02f) for (int k = 0; k < 2; k++) { float y = k == 0 ? 0.75f : 2.2f, q = k == 0 ? R + 0.15f : R + 0.05f; edge(m, c * q, y - fall, s * q, c * q + (cos(b) - c) * q * g, y - fall, s * q + (sin(b) - s) * q * g, 0.05f, alpha(blend(HAZE, spec(i / 6f), 0.45f), left), alpha(blend(TINT, spec((i + 1) / 6f), 0.45f), left), false); }
        }
        float g = ease((t - 6) / 4);
        gem(m, 0, 3.85f, 0, 0, -1.05f * g, 0, 0.3f * g, t * 0.08f, TINT, left); gem(m, 0, 3.85f, 0, 0, 0.55f * g, 0, 0.3f * g, t * 0.08f, TINT, left);
        if (t > 8 && t < 16) { m.light(0, 3.7f, 0, 1.4f, HAZE, 1 - (t - 8) / 8); m.wave(0, 0.1f, 0, 0, 1, 0, R * 2, (t - 8) / 8, HAZE); }
        if (over > 3) shards(m, 0, 1.6f, 0, R * 1.8f, (over - 3) / 5, 30, 21, 0.2f);
    }

    // ------------------------------------------------------------------ Prism Step
    /** A clear block of crystal in the shape of a body part: faces and edges. */
    private static void limb(MagicMesh m, float x, float y, float z, float hx, float hy, float hz, float hue, float left) {
        pane(m, x + hx, y, z, 0, 0, hz, 0, hy, 0, hue, 0.45f, left); pane(m, x - hx, y, z, 0, 0, hz, 0, hy, 0, hue + 0.3f, 0.45f, left);
        pane(m, x, y, z + hz, hx, 0, 0, 0, hy, 0, hue + 0.15f, 0.35f, left); pane(m, x, y, z - hz, hx, 0, 0, 0, hy, 0, hue + 0.45f, 0.35f, left);
    }
    /** You leave a glass shell of yourself behind, and the light you have become bends through two prisms to where you stand again. */
    private static void step(MagicMesh m, float t, float dur, float L) {
        float go = clamp(t / 4), left = 1 - smooth((t - dur + 4) / 4), shell = 1 - smooth((t - 4) / 5), fly = ease((t - 4) / 8);
        limb(m, 0, 0.77f, 0, 0.25f, 0.25f, 0.25f, 0.1f, shell); limb(m, 0, 0.14f, 0, 0.14f, 0.37f, 0.25f, 0.5f, shell);
        for (int k = -1; k < 2; k += 2) { limb(m, 0, -0.60f, k * 0.13f, 0.12f, 0.37f, 0.12f, 0.8f, shell); limb(m, -0.3f * fly * k, 0.14f, k * (0.38f + 0.3f * fly), 0.12f, 0.37f, 0.12f, 0.3f, shell); }
        if (t > 3) shards(m, 0, 0.1f, 0, 2.2f, (t - 3) / 9, 20, 31, 0.15f);
        float bend = Math.min(1.5f, L * 0.18f);
        for (int c = 0; c < 9; c++) {
            boolean core = c >= 7; int n = 0;
            for (int i = 0; i <= 3; i++) {
                float x = L * i / 3f, z = i == 1 ? bend : i == 2 ? -bend : 0, o = core ? 0 : (c - 3) * 0.115f;
                if (i > go * 3 + 1) break;
                float f = Math.min(1, go * 3 - i + 1), px = i == 0 ? 0 : L * (i - 1) / 3f + L / 3f * f, pz = i == 0 ? 0 : (i - 1 == 1 ? bend : i - 1 == 2 ? -bend : 0) + (z - (i - 1 == 1 ? bend : i - 1 == 2 ? -bend : 0)) * f;
                m.point(px, o - 0.05f, pz, (core ? c == 7 ? 0.3f : 0.13f : 0.075f) * left, alpha(core ? c == 7 ? PALE : WHITE : SPEC[c], left * (c == 7 ? 0.5f : 0.95f))); n++;
            }
            if (n > 1) m.ribbon(RIBBON, c == 7, 0, 0.5f); else m.ribbon(SOFT, false, 0, 0.5f);
        }
        for (int k = 1; k < 3; k++) { float x = L * k / 3f, z = k == 1 ? bend : -bend, g = ease((t - k) / 3); prism(m, x, 0, z, 1.9f * g, 0.45f * g, k * 0.9f + t * 0.1f, left); m.sprite(SPARK, true, x, 0, z, 0.6f * left * g, t * 0.2f + k, WHITE); }
        float a = (t - 4) / 8;
        if (a > 0) { ring(m, L, -0.94f, 0, 0, 1, 0, 0.6f + 1.8f * ease(a), 6, 0.13f * (1 - a), a, 1 - a * a); for (int i = 0; i < 6; i++) { float b = i * TAU / 6 + 0.5f, q = 1.2f + 0.6f * ease(a), h = 0.9f * sin(PI * clamp(a)); gem(m, L + cos(b) * q, -1, sin(b) * q, cos(b) * h * 0.4f, h, sin(b) * h * 0.4f, 0.1f, i, DEEP, 1 - smooth((a - 0.6f) / 0.4f)); } }
    }

    // ------------------------------------------------------------------ Crystal Scope
    /** The helm of crystal closes round your head with a telescope over each temple, looks far ahead in widening rings, and sweeps the whole ground round you. */
    private static void scope(MagicMesh m, float t, float dur) {
        float left = 1 - smooth((t - dur + 10) / 10), g = ease(t / 8), s = 0.085f * (1 + 0.9f * (1 - g)), y = 1.75f;
        PaintFigure.rest();
        HELM.draw(m, 0, y, 0, s, PI / 2, 0, -99, 99, 0.1f, alpha(WHITE, left * smooth(t / 5)));
        float lx = 19.6f * s, ly = y + 7.4f * s, lz = 7.0f * s;
        for (int k = -1; k < 2; k += 2) {
            float z = k * lz;
            m.sprite(SPARK, true, lx + 0.05f, ly, z, 0.42f * left * g * (0.75f + 0.25f * sin(t * 0.5f + k)), t * 0.12f * k, WHITE);
            for (int i = 0; i < 4; i++) { float f = frac(t * 0.045f + i * 0.25f); ring(m, lx + 0.2f + 7.5f * f, ly + 0.3f * f, z + k * 1.3f * f, 1, 0, 0, 0.16f + 1.2f * f, 6, 0.035f + 0.07f * f, i + t * 0.04f, left * g * sin(PI * f)); }
            for (int c = 0; c < 3; c++) edge(m, lx + 0.1f, ly, z, lx + 8 * g, ly + 0.3f + (c - 1) * 0.9f, z + k * (1.3f + 0.9f), 0.03f, alpha(SPEC[c * 2 + 1], 0.85f * left), alpha(SPEC[c * 2 + 1], 0), false);
        }
        for (int i = 0; i < 3; i++) { float f = frac(t * 0.03f + i / 3f); ring(m, 0, 0.1f, 0, 0, 1, 0, 1 + 8 * f, 28, 0.03f + 0.06f * f, 0, left * sin(PI * f)); }
        float a = t * 0.16f; for (int c = 0; c < 6; c++) edge(m, cos(a - c * 0.07f) * 0.9f, 0.12f, sin(a - c * 0.07f) * 0.9f, cos(a - c * 0.07f) * 8 * g, 0.12f, sin(a - c * 0.07f) * 8 * g, 0.045f, alpha(SPEC[c], left * (1 - c * 0.13f)), alpha(SPEC[c], 0.05f), false);
    }

    // ------------------------------------------------------------------ Crystal Armor
    /** Crystal bursts from the ground and flies to the body: thorned shoulders, a faceted breast and belt, greaves, and four hexagon mirrors that circle and throw blows back. */
    private static void armor(MagicMesh m, float t, float dur) {
        float over = t - dur + 9, left = 1 - smooth(over / 3);
        if (t < 20) {
            float e = t / 20;
            for (int i = 0, n = m.some(10, 6); i < n; i++) { float a = TAU * i / n + e * 2.5f, q = 2.1f - 1.7f * smooth(e * 1.3f), h = 2.1f * sin(PI * clamp(e * 0.9f + 0.05f)); gem(m, cos(a) * q, 1.4f * e * e, sin(a) * q, -cos(a) * h * 0.35f, h * 0.8f, -sin(a) * h * 0.35f, 0.2f, i, DEEP, 1 - smooth((e - 0.7f) / 0.3f)); }
            ring(m, 0, 0.08f, 0, 0, 1, 0, 2.2f * ease(e * 1.8f), 6, 0.16f * (1 - e), e, 1 - e); m.light(0, 0.9f, 0, 1.6f, PALE, sin(PI * clamp((e - 0.5f) * 2)));
        }
        for (int row = 0; row < 4; row++) {
            int n = m.some(row == 0 ? 8 : 6, 5); float at = row == 0 ? 1.32f : row == 1 ? 1.02f : row == 2 ? 0.78f : 0.34f, out = row == 0 ? 0.36f : row == 1 ? 0.28f : row == 2 ? 0.34f : 0.26f, g = ease((t - 8 - 2.5f * row) / 6);
            if (g < 0.04f) continue;
            for (int i = 0; i < n; i++) {
                float a = TAU * (i + 0.5f * (row % 2)) / n, c = cos(a), s = sin(a), lit = clamp(1 - Math.abs(frac(i / (float) n - t * 0.02f - row * 0.2f) - 0.5f) * 6);
                if (row == 0) gem(m, c * out, at, s * out, c * (0.42f + 0.18f * (i % 2)) * g, (0.20f + 0.18f * (i % 2)) * g, s * (0.42f + 0.18f * (i % 2)) * g, 0.14f * g, a, blend(DEEP, MIDDLE, lit), left);
                else if (row == 1) gem(m, c * out, at + 0.22f, s * out, c * 0.14f * g, -0.55f * g, s * 0.14f * g, 0.16f * g, a, blend(DEEP, MIDDLE, lit), left);
                else gem(m, c * out, at, s * out, c * 0.2f * g, (row == 2 ? -0.34f : 0.38f) * g, s * 0.2f * g, 0.11f * g, a, blend(DEEP, MIDDLE, lit), left);
            }
        }
        float g = ease((t - 16) / 8);
        for (int i = 0; i < 4; i++) {
            float a = TAU * i / 4 + t * 0.07f, c = cos(a), s = sin(a), q = 1.45f * (0.3f + 0.7f * g), y = 0.95f + 0.14f * sin(t * 0.12f + i * 2);
            if (g < 0.04f) continue;
            ring(m, c * q, y, s * q, c, 0, s, 0.42f * g, 6, 0.06f, PI / 2, left); ring(m, c * q, y, s * q, c, 0, s, 0.24f * g, 6, 0.04f, PI / 2, left);
            float flash = clamp(1 - Math.abs(frac(t * 0.025f - i * 0.25f) - 0.5f) * 5);
            for (int k = 0; k < 3; k++) { float b = PI / 2 + TAU * k / 3, b2 = b + TAU / 6, b3 = b + TAU / 3, w = 0.4f * g; quad(m, c * q, y, s * q, c * q - s * cos(b) * w, y + sin(b) * w, s * q + c * cos(b) * w, c * q - s * cos(b2) * w, y + sin(b2) * w, s * q + c * cos(b2) * w, c * q - s * cos(b3) * w, y + sin(b3) * w, s * q + c * cos(b3) * w,
                    alpha(blend(MIDDLE, WHITE, flash), 0.5f * left), alpha(blend(DEEP, spec(k * 0.33f + i * 0.25f), 0.3f), 0.55f * left), alpha(PALE, 0.5f * left), alpha(blend(DEEP, spec(k * 0.33f + 0.5f), 0.3f), 0.55f * left)); }
            if (flash > 0.05f) m.sprite(SPARK, true, c * (q + 0.05f), y + 0.2f, s * (q + 0.05f), 0.28f * flash, t * 0.1f, alpha(WHITE, left));
        }
        ring(m, 0, 0.06f, 0, 0, 1, 0, 1.45f * g, 6, 0.05f, t * 0.07f, 0.8f * left);
        if (over > 0) shards(m, 0, 1, 0, 2.4f, over / 9, 36, 41, 0.19f);
    }

    // ------------------------------------------------------------------ Crystal Garden
    /** One frozen flower: a stem of crystal, six petals that open, a jewel in the middle. */
    private static void flower(MagicMesh m, float x, float z, float high, float head, float open, float hue, int i, float left) {
        float y = high * ease(open * 1.6f), o = smooth(open * 1.6f - 0.5f), lx = 0.18f * sin(i * 1.7f), lz = 0.18f * cos(i * 2.3f);
        gem(m, x, -0.1f, z, lx, y + 0.1f, lz, 0.075f + 0.03f * head, i, DEEP, left);
        float tx = x + lx, ty = y, tz = z + lz;
        for (int k = 0; k < 6; k++) {
            float a = TAU * k / 6 + i, c = cos(a), s = sin(a), lift = 1.35f - 0.95f * o, r = head * (0.35f + 0.65f * o), px = c * cos(lift), py = sin(lift), pz = s * cos(lift), wx = -s * head * 0.27f, wz = c * head * 0.27f;
            float mx = tx + px * r * 0.55f, my = ty + py * r * 0.55f, mz = tz + pz * r * 0.55f, ex = tx + px * r, ey = ty + py * r, ez = tz + pz * r;
            int body = blend(MIDDLE, spec(hue), 0.8f);
            slab(m, tx, ty, tz, mx + wx, my + 0.05f, mz + wz, ex, ey, ez, mx - wx, my + 0.05f, mz - wz, alpha(blend(DEEP, spec(hue), 0.6f), left), alpha(blend(body, DEEP, 0.3f), left), alpha(blend(PALE, spec(hue), 0.3f), left), alpha(blend(body, WHITE, 0.2f), left));
            m.point(tx, ty, tz, 0.015f, alpha(WHITE, left)); m.point(mx + wx, my + 0.05f, mz + wz, 0.035f, alpha(spec(hue + 0.15f), left)); m.point(ex, ey, ez, 0.025f, alpha(WHITE, left)); m.point(mx - wx, my + 0.05f, mz - wz, 0.035f, alpha(spec(hue - 0.15f), left)); m.point(tx, ty, tz, 0.015f, alpha(WHITE, left)); m.ribbon(RIBBON, false, 0, 0.5f);
        }
        gem(m, tx, ty - 0.05f, tz, 0, head * 0.75f * o, 0, head * 0.22f * o, i, DEEP, left);
    }
    /** A field of frozen flowers bursts open from the middle outward, each catching its own colour; light runs over them with every pulse. */
    private static void garden(MagicMesh m, float t, float dur, float r) {
        float over = t - dur + 10, left = 1 - smooth((over - 4) / 6); int n = m.some(15, 9);
        m.sign(SOFT, false, 0, 0.03f, 0, 0, 1, 0, r * 1.35f, 0, alpha(0xFF123456, 0.42f * smooth(t / 8) * left));
        ring(m, 0, 0.07f, 0, 0, 1, 0, r * ease(t / 10), 32, 0.11f, 0, left);
        for (int i = 0; i < n; i++) {
            float a = i * 2.39996f, q = r * 0.92f * (float) Math.sqrt((i + 0.6f) / n), x = cos(a) * q, z = sin(a) * q, open = clamp((t - 1 - q * 1.4f) / 9);
            if (open <= 0.02f) continue;
            float big = 0.75f + 0.55f * rnd(i, 3), s = 0.8f + 0.11f * r;
            flower(m, x, z, (0.55f + 1.15f * rnd(i, 4)) * s, big * s * (over > 0 ? 1 - 0.4f * smooth(over / 8) : 1), open, i * 0.14f, i, left);
            float lit = clamp(1 - Math.abs(frac((t - q * 1.6f) / 20) - 0.15f) * 8);
            if (lit > 0.05f && open > 0.8f) m.sprite(SPARK, true, x, (0.55f + 1.15f * rnd(i, 4)) * s + 0.4f, z, 0.45f * lit, t * 0.1f + i, alpha(WHITE, left));
        }
        for (int i = 0, k = m.some(14, 6); i < k; i++) { float a = i * 2.4f + 1.3f, q = r * (0.3f + 0.7f * rnd(i, 5)), g = ease((t - 3 - q) / 6), h = (0.35f + 0.45f * rnd(i, 6)) * g; if (g > 0.03f) gem(m, cos(a) * q, 0, sin(a) * q, h * 0.4f * cos(i * 2), h, h * 0.4f * sin(i * 3), 0.1f, i, DEEP, left); }
        if (over > 4) shards(m, 0, 0.8f, 0, r, (over - 4) / 6, 30, 51, 0.2f);
    }
    /** Each second a ring of points stabs up and runs out from the middle of the field. */
    private static void pulse(MagicMesh m, float t, float dur, float p) {
        float e = t / dur, R = 2.5f * p, q = R * ease(e * 1.15f);
        ring(m, 0, -0.9f, 0, 0, 1, 0, q, 30, 0.18f * (1 - e), 0, 1 - e * e);
        for (int i = 0, n = m.some(18, 9); i < n; i++) { float a = TAU * i / n, h = (1.3f + 0.8f * (i % 2)) * sin(PI * clamp(e * 1.05f)); gem(m, cos(a) * q * 0.94f, -1.05f, sin(a) * q * 0.94f, cos(a) * h * 0.45f, h, sin(a) * h * 0.45f, 0.19f, i, DEEP, 1 - smooth((e - 0.6f) / 0.4f)); }
    }

    // ------------------------------------------------------------------ Prism Dome
    private static final float[] EL = {0, 0.40f, 0.80f, 1.17f, 1.5708f};
    /** A dome of cut glass rises facet by facet; a band of colours wheels round it and the rim burns where shots would strike. */
    private static void dome(MagicMesh m, float t, float dur, float r) {
        float over = t - dur + 10, left = 1 - smooth((over - 3) / 7), rise = clamp(t / 12) * 4.3f, sweep = t * 0.09f; int n = m.some(12, 9);
        for (int k = 0; k < 4; k++) {
            float g = clamp(rise - k); if (g <= 0.02f) break;
            float r0 = r * cos(EL[k]), y0 = r * sin(EL[k]), e1 = mix(EL[k], EL[k + 1], g), r1 = r * cos(e1), y1 = r * sin(e1), o0 = 0.5f * (k % 2), o1 = 0.5f * ((k + 1) % 2);
            for (int i = 0; i < n; i++) {
                float a0 = TAU * (i + o0) / n, a1 = TAU * (i + 1 + o0) / n, b0 = TAU * (i + o1) / n + (k % 2 == 0 ? 0 : TAU / n), mid = (a0 + a1) / 2;
                float lit = clamp(1 - Math.abs(frac((mid - sweep) / TAU) - 0.5f) * 5), hue = mid / TAU + k * 0.12f;
                if (k < 3) {
                    int face = blend(blend(DEEP, MIDDLE, rnd(i, k)), spec(hue), 0.75f * lit);
                    quad(m, cos(a0) * r0, y0, sin(a0) * r0, cos(a1) * r0, y0, sin(a1) * r0, cos(b0) * r1, y1, sin(b0) * r1, cos(b0) * r1, y1, sin(b0) * r1, alpha(face, (0.20f + 0.25f * lit) * left), alpha(face, 0.10f * left), alpha(PALE, (0.08f + 0.3f * lit) * left), alpha(PALE, (0.08f + 0.3f * lit) * left));
                }
                edge(m, cos(a0) * r0, y0, sin(a0) * r0, cos(b0) * r1, y1, sin(b0) * r1, 0.045f, alpha(blend(PALE, spec(hue), 0.6f), left), alpha(blend(WHITE, spec(hue + 0.3f), 0.4f), left), false);
                edge(m, cos(a1) * r0, y0, sin(a1) * r0, cos(b0) * r1, y1, sin(b0) * r1, 0.045f, alpha(blend(WHITE, spec(hue + 0.5f), 0.4f), left), alpha(blend(PALE, spec(hue + 0.2f), 0.6f), left), false);
                if (k > 0) edge(m, cos(a0) * r0, y0, sin(a0) * r0, cos(a1) * r0, y0, sin(a1) * r0, 0.045f, alpha(WHITE, left), alpha(spec(hue + 0.7f), left), false);
                if (lit > 0.6f && k < 3) m.sprite(SPARK, true, cos(b0) * r1, y1, sin(b0) * r1, 0.4f * (lit - 0.6f) * 2.5f, t * 0.1f, alpha(WHITE, left));
            }
        }
        ring(m, 0, 0.1f, 0, 0, 1, 0, r, 36, 0.16f, 0, left); ring(m, 0, 0.06f, 0, 0, 1, 0, r * 1.05f, 36, 0.07f, 0, left);
        for (int i = 0, k = m.some(10, 6); i < k; i++) { float a = TAU * i / k + 0.2f, g = ease((t - 2 - i * 0.6f) / 6), h = (0.9f + 0.5f * (i % 2)) * g; if (g > 0.03f) gem(m, cos(a) * r, -0.1f, sin(a) * r, -cos(a) * h * 0.15f, h, -sin(a) * h * 0.15f, 0.2f, i, DEEP, left); }
        if (t < 16) m.wave(0, 0.2f, 0, 0, 1, 0, r * 1.25f, t / 16, PALE);
        if (over > 3) shards(m, 0, r * 0.6f, 0, r * 1.1f, (over - 3) / 7, 40, 61, 0.3f);
    }
    /** A shot meets the glass: a six-sided mirror flashes where it struck and its light is flung straight back. */
    private static void mirrored(MagicMesh m, float t, float dur, float p) {
        float e = t / dur, g = ease(t / 2.5f), left = 1 - smooth((e - 0.5f) / 0.5f), nx = m.eye(0), ny = m.eye(1), nz = m.eye(2), l = Math.max(0.01f, len(nx, ny, nz)); nx /= l; ny /= l; nz /= l;
        ring(m, 0, 0, 0, nx, ny, nz, 1.15f * p * g, 6, 0.11f * p, 0, left); ring(m, 0, 0, 0, nx, ny, nz, 0.62f * p * g, 6, 0.07f * p, PI / 6, left); ring(m, 0, 0, 0, nx, ny, nz, 1.7f * p * ease(e), 6, 0.06f * p * (1 - e), e, 1 - e);
        axes(nx, ny, nz);
        for (int k = 0; k < 6; k++) { float a = TAU * k / 6, b = a + TAU / 6, q = 1.15f * p * g; edge(m, 0, 0, 0, (F[3] * cos(a) + F[6] * sin(a)) * q, (F[4] * cos(a) + F[7] * sin(a)) * q, (F[5] * cos(a) + F[8] * sin(a)) * q, 0.04f * p, alpha(WHITE, left), alpha(spec(k / 6f), left), false); axes(nx, ny, nz); quad(m, 0, 0, 0, (F[3] * cos(a) + F[6] * sin(a)) * q, (F[4] * cos(a) + F[7] * sin(a)) * q, (F[5] * cos(a) + F[8] * sin(a)) * q, (F[3] * cos(b) + F[6] * sin(b)) * q, (F[4] * cos(b) + F[7] * sin(b)) * q, (F[5] * cos(b) + F[8] * sin(b)) * q, 0, 0, 0, alpha(WHITE, 0.7f * left), alpha(blend(MIDDLE, spec(k / 6f), 0.4f), 0.55f * left), alpha(blend(DEEP, spec(k / 6f + 0.15f), 0.4f), 0.55f * left), alpha(PALE, 0.5f * left)); }
        axes(nx, ny, nz);
        for (int k = 0; k < 6; k++) { float a = TAU * k / 6 + PI / 6, q = p * (1.3f + 1.4f * ease(e * 1.5f)), ux = F[3] * cos(a) + F[6] * sin(a), uy = F[4] * cos(a) + F[7] * sin(a), uz = F[5] * cos(a) + F[8] * sin(a); edge(m, ux * p, uy * p, uz * p, ux * q + nx * e * p, uy * q + ny * e * p, uz * q + nz * e * p, 0.09f * p * (1 - e), alpha(spec(k / 6f), 1 - e), alpha(spec(k / 6f + 0.2f), 0), false); }
        m.light(0, 0, 0, 1.1f * p, PALE, clamp(1 - e * 2.5f)); m.sprite(SPARK, true, 0, 0, 0, 1.0f * p * (1 - e), t * 0.3f, WHITE);
    }

    // ------------------------------------------------------------------ Grand Prism Cannon
    /** Six pillars of crystal rise round you and pour their light into one flawless crystal that hangs before you, growing. */
    private static void gather(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 3) / 3), g = ease(t / 8), c = ease(t / (dur - 4)), fx = 2.8f, fy = 3.35f;
        ring(m, 0, 0.07f, 0, 0, 1, 0, r * g, 6, 0.14f, t * 0.06f, left); ring(m, 0, 0.09f, 0, 0, 1, 0, r * 0.62f * g, 6, 0.07f, -t * 0.09f, left);
        for (int i = 0; i < 6; i++) {
            float a = PI / 6 + i * TAU / 6, x = cos(a) * r, z = sin(a) * r, up = ease((t - i * 0.7f) / 6), h = (x > 0.5f ? 1.35f : 2.1f) * up;
            gem(m, x, -0.15f, z, -cos(a) * h * 0.22f, h, -sin(a) * h * 0.22f, 0.24f, i, DEEP, left); gem(m, x * 1.14f, -0.1f, z * 1.14f, cos(a) * h * 0.14f, h * 0.45f, sin(a) * h * 0.14f, 0.14f, i + 2, DEEP, left);
            float f = frac(t * 0.11f + i / 6f);
            if (t > 4) { float tx = x * 0.78f, ty = h - 0.15f, tz = z * 0.78f; edge(m, tx, ty, tz, mix(tx, fx, c), mix(ty, fy, c), mix(tz, 0, c), 0.05f, alpha(spec(i / 6f), 0.9f * left), alpha(WHITE, 0.7f * left), false); m.sprite(SPARK, true, mix(tx, fx, f), mix(ty, fy, f), mix(tz, 0, f), 0.28f * left, t * 0.2f, spec(i / 6f)); }
        }
        float s = 0.3f + 0.75f * c, spin = t * (0.1f + 0.012f * t);
        gem(m, fx, fy, 0, 0, 1.05f * s, 0, 0.55f * s, spin, DEEP, left); gem(m, fx, fy, 0, 0, -1.05f * s, 0, 0.55f * s, spin, DEEP, left);
        for (int k = 0; k < 2; k++) ring(m, fx, fy, 0, k == 0 ? 0.3f : -0.6f, 1, k == 0 ? 0.5f : 0.2f, (1.15f - 0.25f * k) * s, 18, 0.05f, spin * (k == 0 ? 1 : -1.4f), left);
        m.light(fx, fy, 0, 1.6f * s, PALE, 0.55f * c * left); m.sprite(SPARK, true, fx, fy, 0, 1.2f * c * c * left, t * 0.05f, WHITE);
    }
    /** The charge at the hand: little crystals and threads of colour wind in round the waist, under the eyes. */
    private static void motes(MagicMesh m, float t, float dur) {
        float left = 1 - smooth((t - dur + 3) / 3);
        for (int i = 0, n = m.some(9, 5); i < n; i++) {
            float f = frac(t * 0.06f + i / (float) n), a = i * TAU / n + t * 0.16f + f * 2, q = 1.7f - 1.1f * f, y = -0.75f + 0.55f * f, c = cos(a), s = sin(a), on = sin(PI * f) * left;
            gem(m, c * q, y, s * q, -c * 0.45f * on, 0.12f, -s * 0.45f * on, 0.09f * on, i, DEEP, on);
            edge(m, c * q, y, s * q, cos(a - 0.6f) * (q + 0.5f), y - 0.1f, sin(a - 0.6f) * (q + 0.5f), 0.05f, alpha(spec(i / 7f), on), alpha(spec(i / 7f), 0), false);
        }
        ring(m, 0, -0.8f, 0, 0, 1, 0, 1.9f - 1.0f * frac(t * 0.09f), 6, 0.06f, t * 0.1f, left);
    }
    /** The flawless crystal lets go: a lance three blocks and a half across, white at the heart, wound with the seven colours, hexagon gates and riding crystals. */
    private static void cannon(MagicMesh m, float t, float dur, float L) {
        float g = ease(t / 3), end = 1 + (L - 1) * g, left = 1 - smooth((t - dur + 5) / 5), R = 1.75f * (0.55f + 0.45f * ease(t / 2.5f)) * (0.6f + 0.4f * left) * (1 + 0.04f * sin(t * 1.9f));
        for (int c = 0; c < 7; c++) { for (int i = 0; i <= 20; i++) { float f = i / 20f, x = 0.4f + (end - 0.4f) * f, a = c * TAU / 7 + x * 0.22f - t * 0.55f, q = R * 0.94f * smooth((x - 0.4f) / 4.5f); m.point(x, cos(a) * q, sin(a) * q, (0.05f + 0.21f * smooth((x - 0.4f) / 4)) * left, alpha(SPEC[c], 0.95f * left)); } m.ribbon(RIBBON, false, 0, 0.5f); }
        for (int o = 0; o < 3; o++) {
            for (int i = 0; i <= 16; i++) { float f = i / 16f, x = 0.3f + (end - 0.3f) * f, w = smooth((x - 0.3f) / 5); m.point(x, 0, 0, (0.04f + (o == 0 ? 0.85f : o == 1 ? 0.45f : 0.2f) * R * w) * left, alpha(o == 0 ? MIDDLE : o == 1 ? PALE : WHITE, (o == 0 ? 0.33f : o == 1 ? 0.55f : 0.95f) * left)); }
            m.ribbon(o == 0 ? SOFT : RIBBON, false, 0, 0.5f);
        }
        for (int k = 0; k < 6; k++) { float a = k * TAU / 6 + t * 0.12f, b = a + TAU / 6, q = R * 0.62f, x0 = 3.5f;
            if (end > x0 + 1) { quad(m, 0.6f, cos(a) * 0.1f, sin(a) * 0.1f, x0, cos(a) * q, sin(a) * q, x0, cos(b) * q, sin(b) * q, 0.6f, cos(b) * 0.1f, sin(b) * 0.1f, alpha(PALE, 0.4f * left), alpha(blend(MIDDLE, spec(k / 6f), 0.4f), 0.42f * left), alpha(PALE, 0.42f * left), alpha(PALE, 0.4f * left));
                quad(m, x0, cos(a) * q, sin(a) * q, end, cos(a) * q, sin(a) * q, end, cos(b) * q, sin(b) * q, x0, cos(b) * q, sin(b) * q, alpha(blend(MIDDLE, spec(k / 6f), 0.4f), 0.42f * left), alpha(blend(DEEP, spec(k / 6f + 0.2f), 0.45f), 0.42f * left), alpha(PALE, 0.34f * left), alpha(PALE, 0.42f * left));
                edge(m, x0, cos(a) * q, sin(a) * q, end, cos(a) * q, sin(a) * q, 0.07f * left, alpha(WHITE, left), alpha(spec(k / 6f), left), false); } }
        for (int i = 0, n = m.some(7, 4); i < n; i++) { float x = 3 + frac(i / (float) n + t * 0.07f) * (end - 3); if (x < end - 0.3f) { ring(m, x, 0, 0, 1, 0, 0, R * 1.18f, 6, 0.13f * left, i + t * 0.25f, left); } }
        for (int i = 0, n = m.some(16, 7); i < n; i++) { float x = 2.5f + frac(rnd(i, 2) + t * 0.09f) * (end - 4), a = i * 2.4f + t * 0.3f, q = R * (1.05f + 0.25f * rnd(i, 3)); if (x > 2 && x < end - 1) gem(m, x, cos(a) * q, sin(a) * q, 1.1f, cos(a) * 0.15f, sin(a) * 0.15f, 0.13f, i, DEEP, left); }
        ring(m, 1.6f, 0, 0, 1, 0, 0, 2.2f * ease(t / 6), 6, 0.14f, t * 0.1f, 1 - t / 9);
        ring(m, end, 0, 0, 1, 0, 0, R * 1.5f, 6, 0.16f, -t * 0.2f, left); m.light(end, 0, 0, 2.5f * left, PALE, 0.7f * left);
    }
    /** A foe on the line: six crystals drive out of him and one flash of colour. */
    private static void impaled(MagicMesh m, float t, float dur, float p) {
        float e = t / dur, g = ease(t / 3), left = 1 - smooth((e - 0.6f) / 0.4f);
        for (int i = 0; i < 6; i++) { float a = TAU * i / 6 + 0.4f, c = cos(a), s = sin(a), up = i % 2 == 0 ? 0.55f : -0.15f; gem(m, c * 0.2f, up * 0.3f, s * 0.2f, c * 1.9f * p * g, up * 1.9f * p * g, s * 1.9f * p * g, 0.2f * p * g, i, DEEP, left); }
        ring(m, 0, -0.85f, 0, 0, 1, 0, 2.2f * p * ease(e * 1.6f), 6, 0.14f * (1 - e), e, 1 - e); m.light(0, 0.2f, 0, 1.5f * p, WHITE, clamp(1 - e * 2.5f));
        edge(m, 0, -1, 0, 0, -1 + 4.5f * p * g, 0, 0.2f * p * (1 - e), alpha(PALE, 1 - e), alpha(spec(e), 0), false);
        shards(m, 0, 0, 0, 2.3f * p, e, 14, 71, 0.14f * p);
    }
    /** Where the lance ends everything it carried bursts out at once: a crown of great crystals, rings of colour, a pillar of light. */
    private static void nova(MagicMesh m, float t, float dur, float p) {
        float e = t / dur, g = ease(t / 5), left = 1 - smooth((e - 0.6f) / 0.4f), R = 2.5f * p;
        for (int i = 0, n = m.some(14, 8); i < n; i++) { float a = TAU * i / n, c = cos(a), s = sin(a), up = 0.25f + 0.9f * (i % 3) / 2f, q = R * (0.8f + 0.25f * rnd(i, 1)) * g; gem(m, c * 0.3f, -0.6f, s * 0.3f, c * q * 0.85f, up * q * 0.8f, s * q * 0.85f, 0.14f * p * g, i, DEEP, left); }
        gem(m, 0, -1, 0, 0, R * 1.25f * g, 0, 0.3f * p * g, t * 0.1f, DEEP, left);
        for (int c = 0; c < 7; c++) { float a = TAU * c / 7 + e, q = 0.6f * p; edge(m, cos(a) * q, -1, sin(a) * q, cos(a + 0.6f) * q * 0.5f, -1 + 7 * g, sin(a + 0.6f) * q * 0.5f, 0.15f * p * (1 - e), alpha(SPEC[c], left), alpha(SPEC[c], 0), false); }
        for (int k = 0; k < 3; k++) { float f = clamp(e * 1.7f - k * 0.18f); if (f > 0 && f < 1) ring(m, 0, -0.9f + 0.35f * k, 0, 0, 1, 0, (R + k) * ease(f), 24, 0.24f * (1 - f), k, 1 - f); }
        m.light(0, 0.3f, 0, R * 1.1f * (1 - e * 0.7f), PALE, clamp(1 - e * 2)); shards(m, 0, 0.4f, 0, R * 1.3f, e, 36, 81, 0.2f * p);
    }

    // ------------------------------------------------------------------ Crystal Resonance
    /** A great crystal hangs over you and rings; round you stand tuning forks of crystal that quiver on the same note, and what they mend rises green. */
    private static void resonance(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 9) / 9), g = ease(t / 8), hit = 1 - clamp((t % 15) / 8), shake = 0.09f * hit;
        float bx = shake * sin(t * 7), y = 3.7f;
        gem(m, bx, y, 0, 0, 1.2f * g, 0, 0.55f * g, t * 0.05f, DEEP, left); gem(m, bx, y, 0, 0, -1.2f * g, 0, 0.55f * g, t * 0.05f, DEEP, left);
        for (int k = 0; k < 2; k++) ring(m, 0, y, 0, 0, 1, 0, (0.9f + 0.5f * k + 1.4f * (1 - hit)) * g, 24, 0.05f + 0.07f * hit, t * 0.1f, left * hit);
        m.light(0, y, 0, 1.5f, PALE, hit * left);
        for (int i = 0, n = m.some(8, 6); i < n; i++) {
            float a = TAU * i / n + PI / 8, c = cos(a), s = sin(a), q = r * 0.62f, x = c * q, z = s * q, up = ease((t - 1 - i * 0.5f) / 7), sx = -s, sz = c, w = shake * sin(t * 9 + i * 2);
            if (up < 0.03f) continue;
            for (int k = -1; k < 2; k += 2) gem(m, x + sx * k * 0.34f, 0.65f * up, z + sz * k * 0.34f, sx * k * w * 3, 2.6f * up, sz * k * w * 3, 0.26f, i + k, DEEP, left);
            gem(m, x - sx * 0.6f, 0.65f * up, z - sz * 0.6f, sx * 1.2f, 0, sz * 1.2f, 0.17f, i, DEEP, left); gem(m, x, -0.1f, z, 0, 0.85f * up, 0, 0.13f, i, DEEP, left);
            if (hit > 0.1f) for (int k = 1; k < 3; k++) ring(m, x, 2.3f, z, c, 0, s, 0.45f * k + 0.9f * (1 - hit), 16, 0.045f, 0, hit * left);
        }
        for (int i = 0, n = m.some(18, 8); i < n; i++) { float f = frac(t * 0.035f + rnd(i, 3)), a = i * 2.4f, q = 0.9f + 2.6f * rnd(i, 4), x = cos(a) * q, z = sin(a) * q, h = 0.2f + 2.3f * f, s = 0.13f * sin(PI * f) * left; edge(m, x, h - s, z, x, h + s, z, s * 0.35f, 0xFF52FF9A, 0xFFDCFFE8, false); edge(m, x - s * 0.7f, h, z - s * 0.7f, x + s * 0.7f, h, z + s * 0.7f, s * 0.3f, 0xFF52FF9A, 0xFFDCFFE8, false); }
        ring(m, 0, 0.07f, 0, 0, 1, 0, r * g, 40, 0.14f, 0, left);
    }
    /** One stroke of the note: rings that shiver like a plucked string run out over everything. */
    private static void note(MagicMesh m, float t, float dur, float p) {
        float e = t / dur, R = 2.5f * p;
        for (int k = 0; k < 3; k++) {
            float f = clamp(e * 1.04f - k * 0.11f); if (f <= 0 || f >= 1) continue;
            float q = R * ease(f), y = -0.75f + 0.26f * k, amp = (0.28f - 0.05f * k) * (1 - f) * smooth(f * 5);
            for (int half = 0; half < 2; half++) { for (int i = 0; i <= 48; i++) { float a = PI * half + PI * i / 48f, w = sin(a * 20 + t * 1.2f) * amp; m.point(cos(a) * q, y + w, sin(a) * q, (0.13f - 0.025f * k) * (1 - 0.5f * f), alpha(spec(a / TAU + k * 0.2f), 1 - f * f)); } m.ribbon(RIBBON, false, 0, 0.5f); }
        }
    }

    // ------------------------------------------------------------------ Refraction Veil
    /** Where you stood, your shape splits into red, green and blue that drift apart, while tall panes turn edge-on round it until nothing is left. */
    private static void veil(MagicMesh m, float t, float dur) {
        float e = t / dur, g = ease(t / 4), left = 1 - smooth((e - 0.6f) / 0.4f);
        for (int i = 0, n = 6; i < n; i++) {
            float a = TAU * i / n + t * 0.11f, c = cos(a), s = sin(a), q = 0.7f + 1.0f * ease(e * 1.2f), turn = a + PI / 2 + smooth((e - 0.3f) / 0.6f) * 1.5f, h = 1.2f * g * (1 - 0.35f * smooth((e - 0.6f) / 0.4f));
            pane(m, c * q, 1.15f + 0.12f * sin(a * 3 + t * 0.2f), s * q, cos(turn) * 0.36f, 0, sin(turn) * 0.36f, 0, h, 0, i / 6f + e, 0.38f, left);
            float sweep = frac(t * 0.06f + i / 6f); edge(m, c * q - cos(turn) * 0.36f, 1.15f - h + 2 * h * sweep, s * q - sin(turn) * 0.36f, c * q + cos(turn) * 0.36f, 1.15f - h + 2 * h * sweep + 0.2f, s * q + sin(turn) * 0.36f, 0.05f, alpha(WHITE, left), alpha(spec(i / 6f), left), false);
        }
        float away = 0.25f + 1.0f * ease(e);
        for (int k = 0; k < 3; k++) {
            float a = TAU * k / 3 + PI / 2, x = cos(a) * away, z = sin(a) * away; int col = k == 0 ? 0xFFFF3050 : k == 1 ? 0xFF30FF70 : 0xFF3870FF;
            frame(m, x, 1.75f, z, 0.25f, 0.25f, col, left); frame(m, x, 1.12f, z, 0.25f, 0.37f, col, left); frame(m, x, 0.38f, z, 0.25f, 0.37f, col, left);
        }
        ring(m, 0, 0.07f, 0, 0, 1, 0, 0.4f + 2.0f * ease(e), 6, 0.1f * (1 - e), t * 0.05f, 1 - e);
        shards(m, 0, 1.1f, 0, 2.2f, e * 1.1f, 12, 91, 0.09f);
    }
    /** The outline of one part of a body, facing the eye. */
    private static void frame(MagicMesh m, float x, float y, float z, float w, float h, int col, float left) {
        float dx = m.eye(2) - z, dz = x - m.eye(0), l = Math.max(0.01f, len(dx, 0, dz)); dx = dx / l * w; dz = dz / l * w;
        int c = alpha(col, left);
        m.point(x - dx, y - h, z - dz, 0.045f, c); m.point(x + dx, y - h, z + dz, 0.045f, c); m.point(x + dx, y + h, z + dz, 0.045f, c); m.point(x - dx, y + h, z - dz, 0.045f, c); m.point(x - dx, y - h, z - dz, 0.045f, c); m.ribbon(RIBBON, false, 0, 0.5f);
    }

    // ------------------------------------------------------------------ Geode Trap
    /** A rough stone geode heaves up out of the ground, light leaks from a widening seam, and it cracks open on a heart of crystal. */
    private static void geode(MagicMesh m, float t, float dur, float r) {
        float up = ease(t / 7), open = ease((t - 23) / 4), left = 1 - smooth((t - dur + 5) / 5), shake = t > 9 && t < 24 ? 0.04f * (t - 9) / 15 : 0, s = 0.165f, y = -0.9f + 1.8f * up;
        m.sign(SOFT, false, 0, 0.03f, 0, 0, 1, 0, r * 1.15f, 0, alpha(INK, 0.45f * smooth(t / 6) * left));
        ring(m, 0, 0.08f, 0, 0, 1, 0, r * ease(t / 9), 8, 0.09f + 0.05f * sin(t * 0.8f), 0.4f, left);
        for (int i = 0, n = m.some(8, 6); i < n; i++) { float a = TAU * i / n + 0.3f, len = r * ease((t - 6 - i * 0.6f) / 12); if (len > 0.1f) { m.point(cos(a) * 0.9f, 0.06f, sin(a) * 0.9f, 0.09f, alpha(WHITE, left)); m.point(cos(a + 0.22f) * Math.max(0.9f, len * 0.6f), 0.06f, sin(a + 0.22f) * Math.max(0.9f, len * 0.6f), 0.07f, alpha(spec(i / (float) n), left)); m.point(cos(a - 0.05f) * Math.max(0.9f, len), 0.06f, sin(a - 0.05f) * Math.max(0.9f, len), 0.012f, alpha(spec(i / (float) n + 0.2f), left)); m.ribbon(RIBBON, false, 0, 0.5f); } }
        PaintFigure.rest(); PaintFigure.bend(0, 0, 0, 0.8f * open); PaintFigure.bend(1, 0, 0, -0.8f * open);
        float bx = m.eye(0), bz = m.eye(2), yaw = (float) Math.atan2(bx, bz), sh = shake * sin(t * 8.3f);                                   // the seam faces whoever looks
        GEODE_F.draw(m, sh, y + 0.45f * open, shake * sin(t * 6.1f), s, yaw, 0, -0.02f - y - 0.45f * open, 99, 0.15f, alpha(WHITE, left));
        float seam = smooth((t - 9) / 14) * (1 - open);
        if (seam > 0.03f) for (int i = 0, n = m.some(9, 5); i < n; i++) { float a = PI * (i + 0.5f) / n, q = 1.0f + (0.5f + 1.1f * rnd(i, 3)) * seam, ux = cos(yaw), uz = -sin(yaw); edge(m, sh + ux * cos(a) * 0.9f, y + sin(a) * 1.0f, uz * cos(a) * 0.9f, sh + ux * cos(a) * q * 1.25f, y + sin(a) * q * 1.3f, uz * cos(a) * q * 1.25f, 0.1f * seam, alpha(WHITE, seam), alpha(spec(i / (float) n), 0), true); }
        if (open > 0.02f) { gem(m, 0, y - 0.4f, 0, 0, 2.1f * open, 0, 0.42f, t * 0.1f, DEEP, left); for (int k = 0; k < 5; k++) { float a = k * TAU / 5; gem(m, 0, y - 0.3f, 0, cos(a) * 1.1f * open, 1.0f * open, sin(a) * 1.1f * open, 0.24f, k, DEEP, left); } m.light(0, y + 0.3f, 0, 2.0f, PALE, clamp(1 - (t - 23) / 8)); }
        if (t < 14) for (int i = 0, n = m.some(10, 5); i < n; i++) { float a = i * 2.4f, e = t / 14, q = 0.9f + 1.3f * ease(e); m.sprite(SMOKE, false, cos(a) * q, 0.25f + 0.3f * e, sin(a) * q, 0.3f + 0.35f * e, a, alpha(0xFF8A8090, 0.6f * (1 - e) * smooth(e * 8))); }
    }
    /** The geode's heart sprays out: a fountain of crystals arcs over the ground and spikes drive up as far as the trap reaches. */
    private static void spray(MagicMesh m, float t, float dur, float p) {
        float e = t / dur, left = 1 - smooth((e - 0.65f) / 0.35f), R = 2.5f * p;
        for (int i = 0, n = m.some(16, 8); i < n; i++) { float a = i * 2.39996f, f = clamp(e * 1.6f - 0.15f * rnd(i, 1)), q = R * (0.3f + 0.75f * rnd(i, 2)) * f, h = (2.0f + 2.2f * rnd(i, 3)) * sin(PI * Math.min(1, f)) - 0.6f, dh = (2.0f + 2.2f * rnd(i, 3)) * cos(PI * f) * 1.6f, c = cos(a), s = sin(a), l = Math.max(0.1f, len(R * 0.7f, dh, 0)); gem(m, c * q, h, s * q, c * R * 0.7f / l * 0.95f, dh / l * 0.95f, s * R * 0.7f / l * 0.95f, 0.16f, i, DEEP, f > 0 ? left : 0); }
        for (int i = 0, n = m.some(11, 7); i < n; i++) { float a = TAU * i / n + 0.2f, q = R * (i % 2 == 0 ? 0.92f : 0.58f), g = ease((t - q * 1.1f) / 3), h = (i % 2 == 0 ? 1.5f : 1.1f) * g; if (g > 0.03f) gem(m, cos(a) * q, -1.05f, sin(a) * q, cos(a) * h * 0.4f, h, sin(a) * h * 0.4f, 0.22f * g, i, DEEP, left); }
        ring(m, 0, -0.9f, 0, 0, 1, 0, R * ease(e * 2), 8, 0.2f * (1 - e), 0.4f, 1 - e);
        shards(m, 0, 0.2f, 0, R, e, 26, 95, 0.17f);
    }

    // ------------------------------------------------------------------ Crystal Tide
    /** A sea wave made of growing crystal: points break out of the ground row after row, tallest at the crest, which curls forward with a lip of split light. */
    private static void tide(MagicMesh m, float t, float dur) {
        float front = 16.5f * clamp(t / 13), left = 1 - smooth((t - dur + 9) / 9), sink = smooth((t - dur + 13) / 13);
        int rows = m.some(12, 7);
        for (int i = 0; i < rows; i++) {
            float x = 1.4f + 14.6f * i / (rows - 1f), g = ease((front - x) / 1.6f); if (g < 0.03f) continue;
            float crest = (float) Math.exp(-(front - x - 1.2f) * (front - x - 1.2f) / 8f), high = (0.8f + 2.4f * crest + 0.25f * (i % 3)) * g * (1 - 0.55f * sink);
            m.sign(SOFT, false, x, 0.03f, 0, 0, 1, 0, 3.0f, 0, alpha(0xFF14406C, 0.28f * g * left));
            for (int k = -2; k < 3; k++) {
                if (k % 2 == 0 ? false : i % 2 == 0 && crest < 0.3f) continue;
                float z = k * 1.15f + 0.4f * (rnd(i, 5 + k) - 0.5f), h = high * (k == 0 ? 0.75f : Math.abs(k) == 1 ? 1.05f : 0.8f) * (0.8f + 0.4f * rnd(i, 7 + k));
                gem(m, x + 0.5f * rnd(i, 9 + k) - 0.25f, -0.15f, z, h * (0.35f + 0.45f * crest), h, k * h * 0.22f, 0.18f + 0.14f * crest + 0.02f * h, i + k, DEEP, left);
            }
        }
        if (front > 1.5f) {
            float x = Math.min(16, front), on = left * (1 - sink);
            for (int c = 0; c < 6; c++) { for (int i = 0; i <= 14; i++) { float a = PI * i / 14f, w = 2.9f - 0.13f * c; m.point(x - 0.28f * c + 0.9f * sin(a), sin(a) * (3.4f - 0.3f * c), cos(a) * w, 0.14f * sin(a) + 0.03f, alpha(c == 0 ? WHITE : SPEC[c + (c > 2 ? 1 : 0) - 1], on)); } m.ribbon(RIBBON, false, 0, 0.5f); }
            for (int i = 0, n = m.some(16, 8); i < n; i++) { float f = frac(t * 0.11f + rnd(i, 11)), z = (rnd(i, 12) - 0.5f) * 5.6f; splinter(m, x + 0.4f + 2.0f * f, 2.8f + 1.3f * rnd(i, 13) - 3.0f * f * f, z * (0.6f + 0.5f * f), i + t * 0.6f, 0.26f, on * (1 - f)); }
            m.light(x, 1.5f, 0, 2.6f, PALE, 0.45f * on);
        }
        if (t < 9) ring(m, 1.4f, 1.0f, 0, 1, 0, 0, 0.8f + 2.4f * ease(t / 8), 6, 0.12f, t * 0.2f, 1 - t / 9);
        if (sink > 0.05f) for (int i = 0; i < 4; i++) shards(m, 3 + i * 4, 0.8f, 0, 2.4f, clamp((t - dur + 13) / 13), 8, 101 + i, 0.24f);
    }
}
