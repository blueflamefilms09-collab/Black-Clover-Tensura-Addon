package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;
import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Transmutation Magic: every spell shows one material becoming another, in blocks of the game: ground to iron, sand, rubber, salt and stone, air to copper, brass and lead. */
final class TransmutationSpells extends MagicArt {
    private static final String[] PAGES = {"iron_spikes", "magic_convert", "quagmire", "grand_transmutation", "alchemic_blades", "flowering", "transmuted_sentinel", "alchemist_armour", "transformation_guise",
        "alchemic_copper_bolts", "alchemic_sand_shower", "alchemic_rubber_spring", "alchemic_lead_weights", "alchemic_brass_whips", "alchemic_salt_flats", "alchemic_iron_rain", "living_statue"};
    private static final int KIT = NAMES.length - 1;
    private static PaintFigure fig(String n) { return new PaintFigure("transmutation_" + n, KIT); }
    private static final PaintFigure GRASS = fig("grass"), STONE = fig("stone"), COBBLE = fig("cobble"), IRON = fig("iron"), COPPER = fig("copper"), VERD = fig("verd"), BRASS = fig("brass"), LEAD = fig("lead"),
        SALT = fig("salt"), SAND = fig("sand"), DIRT = fig("dirt"), CURSE = fig("curse"), GRASSTILE = fig("grasstile"), STONETILE = fig("stonetile"), IRONTILE = fig("irontile"), SALTTILE = fig("salttile"),
        SANDTILE = fig("sandtile"), RUBBERTILE = fig("rubbertile"), SPIKE = fig("spike"), ROD = fig("rod"), WEIGHT = fig("weight"), BOLT_FIG = fig("bolt"), LINK = fig("link"),
        TIP = fig("tip"), CRYSTAL = fig("crystal"), BLADE = fig("blade"), POPPY = fig("poppy"), TULIP = fig("tulip"), DAISY = fig("daisy");
    private static final PaintFigure[] PLATE = {fig("boots"), fig("legright"), fig("legleft"), fig("belt"), fig("back"), fig("chest"), fig("armright"), fig("armleft"), fig("shoulderright"), fig("shoulderleft"), fig("helm")};

    private static final int TEAL = 0xFF7AF0D8, DEEP = 0xFF1C8F86, GOLD = 0xFFFFD36A, BRASS_D = 0xFF6E4A0C, BRASS_L = 0xFFFFE27A, IRON_D = 0xFF4A4E58, IRON_L = 0xFFE9EBF0, COP_D = 0xFF7E341A, COP_L = 0xFFFFA870,
        SAND_D = 0xFF9C6F35, SAND_L = 0xFFF4DCA2, STONE_D = 0xFF45454C, STONE_L = 0xFFB4B4B8, ROSE = 0xFFFF86C4, WHITE = 0xFFFFFFFF, CURSE_C = 0xFF8A38B0, RUB_D = 0xFF100C12, RUB_L = 0xFF6A5670;

    @Override String[] pages() { return PAGES; }

    // ------------------------------------------------------------------ shared pieces
    /** A figure of the kit with its middle (or foot) at x, y, z, {@code px} blocks for a pixel, turned by rx, ry, rz. */
    private static void put(MagicMesh m, PaintFigure f, float x, float y, float z, float px, float rx, float ry, float rz) {
        if (px < 0.002f) return;
        PaintFigure.rest(); PaintFigure.bend(0, rx, ry, rz); f.part(m, 0, x, y, z, px);
    }
    /** A block {@code s} blocks wide. */
    private static void block(MagicMesh m, PaintFigure f, float x, float y, float z, float s, float turn, float tip) { put(m, f, x, y, z, s / 16, tip, turn, 0); }

    /** The moment one matter turns into another: a block that swells, flashes and is something else. {@code k} 0 = the first, 1 = the second. */
    private static void change(MagicMesh m, PaintFigure a, PaintFigure b, float x, float y, float z, float s, float k, float turn, int glow) {
        float hot = 1 - clamp(Math.abs(k - 0.5f) * 3.4f);
        block(m, k < 0.5f ? a : b, x, y, z, s * (1 + 0.3f * hot), turn, hot * 0.4f);
        if (hot > 0.02f) { m.light(x, y, z, s * 1.6f, glow, hot); square(m, x, y, z, s * (0.7f + 1.2f * (1 - hot)), turn, alpha(WHITE, hot)); }
    }

    /** A thin square of light that faces you: the mark of the change. */
    private static void square(MagicMesh m, float x, float y, float z, float half, float turn, int argb) {
        float dx = m.eye(0) - x, dy = m.eye(1) - y, dz = m.eye(2) - z; axes(dx, dy, dz);
        for (int i = 0; i <= 4; i++) { float a = turn + i * PI / 2 + PI / 4, u = cos(a) * half * 1.4f, v = sin(a) * half * 1.4f; m.point(x + F[3] * u + F[6] * v, y + F[4] * u + F[7] * v, z + F[5] * u + F[8] * v, 0.02f + half * 0.07f, argb); }
        m.ribbon(RIBBON, true, 0, 0.5f);
    }

    /** A bar of metal from one point to another. */
    private static void bar(MagicMesh m, float x0, float y0, float z0, float x1, float y1, float z1, float half, int dark, int light, float left) {
        float dx = (x1 - x0) / 2, dy = (y1 - y0) / 2, dz = (z1 - z0) / 2; axes(dx, dy, dz);
        box(m, x0 + dx, y0 + dy, z0 + dz, dx, dy, dz, F[3] * half, F[4] * half, F[5] * half, F[6] * half, F[7] * half, F[8] * half, dark, light, left);
    }

    /** A line of light round a circle whose plane has the two directions u and v. */
    private static void arc(MagicMesh m, float x, float y, float z, float ux, float uy, float uz, float vx, float vy, float vz, float r, float wide, float from, float part, int argb) {
        int n = Math.max(10, m.some(36, 14));
        for (int i = 0; i <= n; i++) { float a = from + TAU * part * i / n, c = cos(a) * r, d = sin(a) * r; m.point(x + ux * c + vx * d, y + uy * c + vy * d, z + uz * c + vz * d, wide, argb); }
        m.ribbon(RIBBON, false, 0, 0.5f);
    }

    /**
     * The alchemist's circle: a brass hoop, an inner ring of light, a six-pointed star of metal bars and a small ring at each point; written round by {@code drawn} 0..1.
     * {@code n} 0 = it lies on the ground, 1 = it stands and faces along x.
     */
    private static void circle(MagicMesh m, float x, float y, float z, int n, float r, float turn, float drawn, float left) {
        if (r < 0.05f || left < 0.04f || drawn <= 0) return;
        float ux = n == 0 ? 1 : 0, uy = 0, uz = n == 0 ? 0 : 1, vx = 0, vy = n == 0 ? 0 : 1, vz = n == 0 ? 1 : 0, nx = n == 0 ? 0 : 1, ny = n == 0 ? 1 : 0;
        float bar = 0.03f + r * 0.012f;
        hoop(m, x, y, z, nx, ny, 0, r, bar, bar, turn, 36, BRASS_D, BRASS_L, left * drawn);
        arc(m, x, y, z, ux, uy, uz, vx, vy, vz, r * 1.12f, 0.03f + r * 0.014f, turn, drawn, alpha(TEAL, 0.9f * left));
        arc(m, x, y, z, ux, uy, uz, vx, vy, vz, r * 0.62f, 0.02f + r * 0.010f, -turn, drawn, alpha(TEAL, 0.8f * left));
        for (int i = 0; i < 6; i++) {
            float g = clamp(drawn * 2 - i / 6f); if (g <= 0) continue;
            float a = turn + i * TAU / 6, b = a + TAU / 3, c0 = cos(a) * r, s0 = sin(a) * r, c1 = mix(c0, cos(b) * r, g), s1 = mix(s0, sin(b) * r, g);
            bar(m, x + ux * c0 + vx * s0, y + uy * c0 + vy * s0, z + uz * c0 + vz * s0, x + ux * c1 + vx * s1, y + uy * c1 + vy * s1, z + uz * c1 + vz * s1, bar * 0.6f, BRASS_D, BRASS_L, left);
            arc(m, x + ux * c0 + vx * s0, y + uy * c0 + vy * s0, z + uz * c0 + vz * s0, ux, uy, uz, vx, vy, vz, r * 0.15f, 0.015f + r * 0.008f, -turn * 2, g, alpha(GOLD, left));
        }
    }

    /** A slab of ground at x, z that flips over from one matter to another; {@code k} 0..1. */
    private static void flip(MagicMesh m, PaintFigure a, PaintFigure b, float x, float y, float z, float s, float k, float ax, float az, int glow) {
        float g = PI * smooth(k), up = sin(g);
        put(m, k < 0.5f ? a : b, x, y + up * s * 0.55f, z, s / 16, az * (k < 0.5f ? g : g - PI), 0, -ax * (k < 0.5f ? g : g - PI));
        if (up > 0.5f) square(m, x, y + up * s * 0.55f + 0.1f, z, s * 0.45f, k * 2, alpha(glow, (up - 0.5f) * 1.4f));
    }

    /** Small cubes thrown from a point, turning, falling; {@code e} 0..1. */
    private static void rubble(MagicMesh m, PaintFigure a, PaintFigure b, float x, float y, float z, float reach, float e, int many, float s, float ground) {
        if (e <= 0 || e >= 1) return;
        for (int i = 0, n = m.some(many, many / 2); i < n; i++) {
            float w = i * 2.39996f, d = reach * (0.35f + 0.75f * rnd(i, 3)) * ease(e), up = reach * (0.5f + 1.1f * rnd(i, 4)) * e - reach * 1.5f * e * e;
            block(m, i % 2 == 0 ? a : b, x + cos(w) * d, Math.max(ground + s * 0.4f, y + up), z + sin(w) * d, s * (0.6f + 0.8f * rnd(i, 5)) * (1 - smooth((e - 0.75f) * 4)), e * 6 + i, e * 4 + i);
        }
    }

    private static void dust(MagicMesh m, float x, float y, float z, float r, int argb, int i) { m.sprite(CLOUD, false, x, y, z, r, i * 1.7f, argb); }

    // ------------------------------------------------------------------ casts
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        switch (spell) {
            case 9 -> copperBolt(m, t, dur, len, p);
            case 10 -> sandShower(m, t, dur, len, p);
            case 12 -> leadWeights(m, t, dur, len, p);
            case 13 -> brassWhips(m, t, dur, len, p);
            default -> { return false; }
        }
        return true;
    }

    /** Copper Bolts: a ring of dirt at the shoulder turns to copper and a finned copper bolt screws out of it, leaving copper that goes green behind. */
    private static void copperBolt(MagicMesh m, float t, float dur, float len, float p) {
        float left = 1 - smooth((t - dur + 4) / 4), open = ease(t / 3);
        float ring = 1.35f * open * (1 - smooth((t - 6) / 5));
        circle(m, 1.5f, 0, 0, 1, ring, t * 0.2f, 1, ring > 0.1f ? left : 0);
        for (int i = 0; i < 6; i++) {
            float k = clamp(t / 5 - i * 0.06f), a = i * TAU / 6 + t * 0.2f, q = ring * 1.05f * (1 - smooth((t - 5) / 6)); if (t > 11) break;
            change(m, DIRT, COPPER, 1.5f, sin(a) * q, cos(a) * q, 0.34f, k, a, COP_L);
        }
        float go = t - 2; if (go < 0) return;
        float x = x(go, len), s = 0.085f * p * (1 + Math.min(x, 30) / 40), spin = t * 0.9f;
        s *= left;
        put(m, BOLT_FIG, x, 0, 0, s, 0, spin, -PI / 2);
        float apart = 3.0f * p * (1 - smooth((x - len * 0.65f) / (len * 0.35f + 0.1f)));
        for (int o = -1; o <= 1; o += 2) { float bx = Math.max(1.2f, x - 1.3f); put(m, BOLT_FIG, bx, 0.25f, o * apart, s * 0.75f, 0, -spin, -PI / 2); m.streak(RIBBON, true, bx - 0.6f, 0.25f, o * apart, -2.8f, 0, 0, 0.14f * p, alpha(COP_L, left), alpha(COP_L, 0)); }
        for (int o = 0; o < 3; o++) {
            for (int i = 0; i <= 28; i++) { float f = i / 28f, bx = Math.max(1.2f, x - 11 * (1 - f)), a = o * TAU / 3 + bx * 1.3f - t * 0.6f, q = 1.7f * p * (1 - 0.35f * f); m.point(bx, cos(a) * q, sin(a) * q, 0.18f * p * f, alpha(o == 2 ? TEAL : COP_L, 0.9f * left)); }
            m.ribbon(RIBBON, true, 1.5f, -t * 0.1f);
        }
        for (int i = 1, n = m.some(13, 6); i <= n; i++) {
            float back = i * 1.25f, bx = x - back; if (bx < 1.5f) break;
            float age = back / 1.6f, a = i * 2.4f;
            block(m, age > 4 ? VERD : COPPER, bx, cos(a) * (0.6f + 0.06f * age) * p - 0.02f * age, sin(a) * (0.6f + 0.08f * age) * p, 0.4f * p * (1 - i / (n + 2f)) * left, t * 0.3f + i, i);
        }
        m.halo(x, 0, 0, 0.6f, 1.3f * p, alpha(0xFFFF8A3C, 0.55f * left));
        m.streak(RIBBON, true, x - 0.8f * p, 0, 0, -Math.min(9, x - 1.2f), 0, 0, 0.3f * p, alpha(COP_L, 0.9f * left), alpha(TEAL, 0));
        wake(m, x - 1.4f * p, t, p, left);
    }
    private static float x(float go, float len) { return Math.min(len, 1.2f + 1.6f * go); }
    private static void wake(MagicMesh m, float x, float t, float p, float left) {
        if (x > 2 && left > 0.1f) { m.ring(0, 0.55f * p, alpha(COP_L, 0)); m.ring(0, 0.9f * p, alpha(COP_L, 0.8f * left)); m.ring(0, 1.0f * p, alpha(COP_L, 0)); m.turned(SOFT, false, x, 0, 0, 1, 0, 0, 24, 0, 0, 0.5f, 0.5f, 0, EVEN); }
    }

    /** Sand Shower: the air before you turns, block by block, into a fan of sand that sprays five blocks. */
    private static void sandShower(MagicMesh m, float t, float dur, float len, float p) {
        float left = 1 - smooth((t - 0.7f * dur) / (0.3f * dur)), reach = len + 0.6f;
        for (int i = 0; i < 9 && t < 8; i++) {                       // the air turning: a wall of small blocks
            int row = i / 3, col = i % 3; float k = clamp((t - 0.3f * i) / 4);
            change(m, STONE, SAND, 1.5f, -0.65f + 0.62f * row, (col - 1) * 0.85f, 0.34f * (1 - smooth((t - 5) / 3)), k, t * 0.2f, SAND_L);
        }
        float go = ease(t / (0.55f * dur));
        for (int i = 0, n = m.some(70, 30); i < n; i++) {
            float f = frac(rnd(i, 1) + t * 0.075f), x = 1.3f + (reach - 1.3f) * f; if (x > 1.3f + (reach - 1.3f) * go) continue;
            float w = 0.4f + 2.9f * f, a = i * 2.4f, q = (float) Math.sqrt(rnd(i, 2));
            float y = sin(a) * q * w * 0.65f - 0.7f * f * f, z = cos(a) * q * w;
            block(m, SAND, x, Math.max(-1.45f, y), z, (0.14f + 0.26f * f) * left, t * 0.4f + i, i + t * 0.3f);
        }
        for (int i = 0, n = m.some(14, 7); i < n; i++) {             // streams of grain
            float s = (i + 0.5f) / n * 2 - 1, h = rnd(i, 5) - 0.5f;
            for (int k = 0; k <= 8; k++) { float f = k / 8f * go, x = 0.9f + (reach - 0.9f) * f; m.point(x, h * 2.4f * f - 0.9f * f * f, s * 2.6f * f + 0.15f * sin(f * 9 - t * 0.9f + i), (0.02f + 0.10f * f) * (1 - 0.7f * f), alpha(i % 2 == 0 ? SAND_L : SAND_D, left)); }
            m.ribbon(STREAK, false, 1.5f, -t * 0.16f);
        }
        for (int i = 0, n = m.some(14, 6); i < n; i++) {
            float f = frac(rnd(i, 7) + t * 0.045f) * go, a = i * 2.4f;
            dust(m, 1.5f + (reach - 1.2f) * f, sin(a) * 0.7f * f - 0.3f * f, cos(a) * 2.3f * f, (0.25f + 1.0f * f) * go, alpha(i % 3 != 0 ? SAND_L : 0xFFD0A860, 0.6f * left), i);
        }
        ripple(m, 1.3f, -0.1f, 0, 1, 0, 0, 1.6f, t / 8, SAND_L);
    }

    /** Lead Weights: dirt flies at the foe and comes down on it as blocks of lead with rings and chains; it is pressed into cracked ground. */
    private static void leadWeights(MagicMesh m, float t, float dur, float len, float p) {
        float left = 1 - smooth((t - dur + 6) / 6), hit = t - 7, gy = -0.95f;
        ripple(m, 1.2f, 0, 0, 1, 0, 0, 2.0f, t / 9, 0xFF9DB0E0); ripple(m, 1.2f, 0, 0, 1, 0, 0, 1.3f, (t - 1) / 9, WHITE);
        if (t < 9) for (int i = 0, n = m.some(10, 6); i < n; i++) {
            float go = clamp((t - i * 0.35f) / 6); if (go <= 0 || go >= 1) continue;
            float a = i * 2.4f + t, q = 1.1f * sin(PI * go) * (0.5f + rnd(i, 1));
            change(m, DIRT, LEAD, 0.8f + (len - 0.8f) * go, cos(a) * q * 0.6f + 0.4f * sin(PI * go), sin(a) * q, 0.38f, go * 1.3f, a, 0xFF9DB0E0);
        }
        if (t < 10) for (int i = 0; i < 2; i++) {
            float go = clamp(t / 6), s = i * 2 - 1;
            for (int k = 0; k <= 10; k++) { float f = k / 10f * go; m.point(len * f, 0.25f * sin(PI * f), s * 1.2f * sin(PI * f), 0.09f * f, alpha(0xFF7486B8, 1 - smooth((t - 7) / 3))); }
            m.ribbon(RIBBON, false, 1, -t * 0.2f);
        }
        if (hit < -3) return;
        float fall = clamp((hit + 3) / 5), slam = clamp(hit / 14 - 0.14f), press = hit > 2 ? 0.07f * Math.max(0, sin(hit * 0.62f)) : 0;
        float top = mix(5.0f, 1.8f, fall * fall) - press;
        put(m, WEIGHT, len, top, 0, 0.19f * p * left, 0, 0.3f, 0);                                  // the great weight over its head
        for (int i = 0; i < 4; i++) {
            float a = i * TAU / 4 + PI / 4, q = 2.7f, x = len + cos(a) * q, z = sin(a) * q, y = mix(3.0f + 0.4f * i, gy, clamp(fall * 1.25f - i * 0.08f));
            put(m, WEIGHT, x, y, z, 0.105f * p * left, 0, -a, 0);
            float g = clamp((hit - 1) / 4);
            if (g > 0) { for (int k = 0; k < 14; k++) { float f = k / 13f * g; X[k] = mix(x, len, f); Y[k] = mix(y + 1.6f, top + 0.2f, f) - 0.45f * sin(PI * f) * (1 - press * 6); Z[k] = mix(z, 0, f); } chain(m, 14, 1.9f, 12, 0xFF1E2230, 0xFF8A96B4, 0xFFE8F0FF, 0, 0, left); }
        }
        if (hit > 0) {
            m.sign(CRACK, false, len, gy + 0.03f, 0, 0, 1, 0, 3.2f * ease(hit / 5), 0.4f, alpha(0xF0101018, left));
            ripple(m, len, gy + 0.08f, 0, 0, 1, 0, 4.0f, hit / 10, 0xFF9DB0E0);
            if (left > 0.5f) ripple(m, len, gy + 0.08f, 0, 0, 1, 0, 2.0f, frac((hit - 10) / 10), 0xFF5A6A96);
            rubble(m, DIRT, STONE, len, gy, 0, 2.2f, hit / 16, 12, 0.22f, gy);
            hoop(m, len, 0.15f - 3 * press, 0, 0, 1, 0, 0.8f, 0.10f, 0.2f, 0, 24, 0xFF1E2230, 0xFF8A96B4, left);       // a lead band round its chest
            hoop(m, len, -0.45f - 3 * press, 0, 0, 1, 0, 0.85f, 0.10f, 0.14f, 0.3f, 24, 0xFF1E2230, 0xFF6E7A94, left);
            for (int i = 0; i < 4; i++) { float a = i * TAU / 4, f = frac(hit * 0.08f + i * 0.3f); m.streak(STREAK, false, len + cos(a) * 1.0f, 2.3f - 2.2f * f, sin(a) * 1.0f, 0, -0.7f, 0, 0.07f, alpha(0xFF46506E, 0), alpha(0xFF9DB0E0, left * sin(PI * f))); }
        }
        if (slam > 0 && hit < 8) m.halo(len, 0.6f, 0, 0.8f, 2.2f, alpha(0xFF6A7CB0, 0.6f * (1 - slam * 2)));
    }

    /** Brass Whips: the air turns to a floor of brass and two segmented brass whips lash out from the sides and crack at the end. */
    private static void brassWhips(MagicMesh m, float t, float dur, float len, float p) {
        float left = 1 - smooth((t - 0.75f * dur) / (0.25f * dur)), out = ease(t / (0.42f * dur)), crack = (t - 0.4f * dur) / (0.45f * dur);
        for (int i = 0, n = 10; i < n; i++) {                        // the band of air that is brass now
            float x = 1.6f + i * (len - 1.6f) / (n - 1), k = clamp((t - i * 0.55f) / 4); if (k <= 0) continue;
            float wide = 0.62f * left;
            for (int s = -1; s <= 1; s += 2) change(m, STONE, BRASS, x, -1.15f + 0.08f * sin(t * 0.7f + i), s * 0.42f, wide, k, (1 - k) * 2, GOLD);
        }
        for (int w = 0; w < 2; w++) {
            float side = w * 2 - 1, lag = w * 0.6f, o = ease((t - lag) / (0.42f * dur)); if (o <= 0) continue;
            float px = 0, py = 0, pz = 0;
            int n = Math.max(14, m.some(24, 14));
            for (int i = 0; i <= n; i++) {
                float s = i / (float) n, f = s * o, wave = sin(f * 8.5f - t * 0.95f + w * 2) * (0.25f + 0.85f * sin(PI * Math.min(1, f * 1.1f)));
                float x = 0.7f + (len - 0.7f) * f, y = -0.35f + 0.85f * wave * (w == 0 ? 1 : -1) * (1 - 0.4f * f) + 0.5f * sin(PI * f), z = side * (1.1f + 1.3f * sin(PI * f) - 0.7f * f);
                if (i > 0) {
                    float dx = x - px, dy = y - py, dz = z - pz, l = len(dx, dy, dz), thick = (0.062f - 0.018f * s) * left;
                    put(m, i == n ? TIP : LINK, (x + px) / 2, (y + py) / 2, (z + pz) / 2, i == n ? 0.11f * left : Math.max(thick, l / 16 * left), (float) Math.atan2(dz, Math.hypot(dx, dy)), 0, (float) -Math.atan2(dx, dy));
                }
                px = x; py = y; pz = z;
            }
            if (crack > 0 && crack < 1) { m.light(px, py, pz, 2.2f * (1 - crack), GOLD, 1 - crack); sparks(m, px, py, pz, 2.0f, crack, 18, w, WHITE, GOLD); ripple(m, px, py, pz, 1, 0, 0, 1.8f, crack, BRASS_L); }
            for (int k = 0; k <= 12; k++) { float f = k / 12f * o, wave = sin(f * 8.5f - t * 0.95f + w * 2) * (0.25f + 0.85f * sin(PI * Math.min(1, f * 1.1f)));
                m.point(0.7f + (len - 0.7f) * f, -0.35f + 0.85f * wave * (w == 0 ? 1 : -1) * (1 - 0.4f * f) + 0.5f * sin(PI * f) + 0.25f, side * (1.1f + 1.3f * sin(PI * f) - 0.7f * f), 0.16f * sin(PI * k / 12f), alpha(GOLD, 0.45f * left)); }
            m.ribbon(RIBBON, true, 1, -t * 0.2f);
        }
    }

    // ------------------------------------------------------------------ zones
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 10) / 10);
        switch (spell) {
            case 0 -> ironSpikes(m, t, dur, r, left);
            case 1 -> convert(m, t, dur, left);
            case 2 -> quagmire(m, t, dur, r, left);
            case 3 -> grand(m, t, dur, r, left);
            case 5 -> flowering(m, t, dur, r, left);
            case 6 -> sentinel(m, t, dur, r, left);
            case 7 -> greatCircle(m, t, dur, r, left);
            case 11 -> rubber(m, t, dur, r, left);
            case 14 -> salt(m, t, dur, r, left);
            case 15 -> ironRain(m, t, dur, r, left);
            case 16 -> statueGround(m, t, dur, r, left);
            default -> { return false; }
        }
        return true;
    }

    /** Iron Spikes: the grass ahead flips to iron slabs, and iron thrusts out of each in a rising line. */
    private static void ironSpikes(MagicMesh m, float t, float dur, float r, float left) {
        circle(m, 0, 0.06f, 0, 0, 1.8f * ease(t / 4), t * 0.12f, 1, 1 - smooth((t - 12) / 8));
        ripple(m, 0, 0.2f, 0, 0, 1, 0, 3.0f, t / 10, TEAL); ripple(m, 0.5f, 0.1f, 0, 1, 0, 0, 2.0f, t / 8, IRON_L);
        int n = Math.max(5, Math.min(16, (int) r));
        for (int k = 1; k <= n; k++) {
            float at = t - k * 2 + 2, x = k; if (at < 0) continue;
            float f = (k - 1f) / (n - 1), down = smooth((t - dur + 12 - k * 0.4f) / 8);
            for (int s = -1; s <= 1; s += 2) flip(m, GRASSTILE, IRONTILE, x, 0.02f, s * 0.52f + s * 0.5f * f, 1.02f * left, clamp(at / 4), 0, s, TEAL);
            float g = ease((at - 1) / 3) * (1 - down), h = mix(1.1f, 3.4f, f) * g * (1 + 0.18f * sin(PI * clamp((at - 3) / 4)));
            float side = k % 2 == 0 ? 0.3f : -0.3f;
            put(m, SPIKE, x, -0.05f, side, h / 28, side * 0.4f, 0, -0.3f);
            for (int s = -1; s <= 1; s += 2) put(m, SPIKE, x + 0.3f * s, -0.05f, s * (0.8f + 0.9f * f), h * (0.45f + 0.2f * rnd(k, s + 2)) / 28, s * 0.7f, 0, -0.25f);
            if (at > 1 && at < 9) { float e = (at - 1) / 8; sparks(m, x, 0.4f, side, 1.5f, e, 8, k, WHITE, TEAL); rubble(m, DIRT, GRASS, x, 0.1f, 0, 1.3f, e, 4, 0.18f, 0); }
        }
    }

    /** Magic Convert: a circle stands before you; what comes through it is flowers, and its power runs back into you as blue mana. */
    private static void convert(MagicMesh m, float t, float dur, float left) {
        float drawn = clamp(t / 7), x = 2.3f, y = 1.35f, r = 1.75f * (0.6f + 0.4f * ease(t / 6));
        circle(m, x, y, 0, 1, r, t * 0.06f, drawn, left);
        for (int i = 0; i <= 3; i++) { float q = r * i / 3f; for (int k = 0; k <= 24; k++) { float a = k * TAU / 24; m.node(x, y + sin(a) * q, cos(a) * q, 0.5f, 0.5f, alpha(TEAL, (0.02f + 0.16f * i / 3f * i / 3f) * left)); } }
        m.net(SOFT, false, 25);
        circle(m, 0, 0.06f, 0, 0, 1.3f * ease(t / 8), -t * 0.08f, drawn, left * 0.9f);
        for (int i = 0; i < 3; i++) {                                 // hostile magic flying in, stopped at the circle
            float f = frac((t - 4) / 18 + i / 3f), a = i * 2.4f; if (t < 4) break;
            float cy = y + sin(a) * r * 0.55f, cz = cos(a) * r * 1.05f;
            if (f < 0.5f) { float fx = mix(x + 3.2f, x, f * 2); block(m, CURSE, fx, cy, cz, 0.56f * left, t * 0.4f + i, t * 0.3f); m.streak(STREAK, true, fx, cy, cz, 1.6f, 0, 0, 0.18f, alpha(CURSE_C, left), alpha(CURSE_C, 0)); }
            else { float e = (f - 0.5f) * 2; put(m, i == 1 ? DAISY : i == 0 ? POPPY : TULIP, x + 0.2f, cy - 0.4f - 0.9f * e * e, cz + 0.4f * e * cos(a), 0.05f * (1 - e * e) * left, 0.4f * sin(a), t * 0.2f + i, -0.6f); if (e < 0.6f) { m.light(x, cy, cz, 0.9f, ROSE, (1 - e / 0.6f) * left); square(m, x + 0.05f, cy, cz, 0.2f + e, a, alpha(WHITE, (1 - e / 0.6f) * left)); } }
        }
        for (int i = 0, n = m.some(8, 4); i < n; i++) {                // flowers that come off its rim
            float f = frac(t * 0.03f + i / (float) n), a = i * TAU / n + t * 0.06f;
            put(m, i % 3 == 0 ? POPPY : i % 3 == 1 ? DAISY : TULIP, x + 0.2f + 0.5f * f, y + sin(a) * r * (1 + 0.25f * f) - 0.25f, cos(a) * r * (1 + 0.25f * f), 0.032f * sin(PI * f) * left, 0.4f * sin(a), t * 0.1f + i, -0.6f);
        }
        for (int i = 0, n = m.some(10, 5); i < n; i++) {               // mana drawn back
            float f = frac(t * 0.045f + i * 0.618f), a = i * 2.4f + f * 5, q = r * (1 - f), g = sin(PI * f) * left, px = x - (x - 0.2f) * f, py = y + sin(a) * q * 0.8f - 0.25f * f, pz = cos(a) * q;
            m.streak(SPARK, true, px, py, pz, 0.8f, sin(a) * q * 0.3f, cos(a) * q * 0.3f, 0.15f * g, alpha(0xFF2A62FF, 0), alpha(0xFF9CD0FF, g));
            square(m, px, py, pz, 0.17f * g, a, alpha(0xFF4A8CFF, g));
        }
    }

    /** Quagmire: the ground turns to sand, sags into a turning bowl and swallows the blocks that stood on it. */
    private static void quagmire(MagicMesh m, float t, float dur, float r, float left) {
        float in = ease(t / 10);
        float step = Math.max(1.12f, r / 4.2f); int n = (int) (r / step) + 1;
        for (int i = -n; i <= n; i++) for (int k = -n; k <= n; k++) {
            float x = i * step, z = k * step, q = len(x, 0, z) / r; if (q > 1.05f) continue;
            float at = clamp((t - 1 - 9 * q) / 6), y = 0.02f + 0.34f * q * q * q;
            if (at < 1) flip(m, GRASSTILE, SANDTILE, x, y, z, step * left, at, x / (q * r + 0.01f), z / (q * r + 0.01f), SAND_L);
            else { float a = (float) Math.atan2(z, x); put(m, SANDTILE, x, y + 0.05f * sin(q * 11 + a * 3 + t * 0.25f) - 0.05f, z, step / 16 * left, -z * 0.09f, 0, x * 0.09f); }
        }
        for (int i = 0; i <= 4; i++) for (int k = 0; k <= 24; k++) { float a = k * TAU / 24, q = r * 0.6f * i / 4f; m.node(cos(a) * q, 0.12f + 0.012f * i, sin(a) * q, 0.5f, 0.5f, alpha(0xFF3A240C, (0.85f - 0.21f * i) * in * left)); }
        m.net(SOFT, false, 25);
        for (int o = 0; o < 4; o++) {                                  // the arms of the whirl
            for (int k = 0; k <= 20; k++) { float f = k / 20f, a = o * TAU / 4 + f * 4.6f + t * 0.11f, q = r * 0.98f * (1 - f); m.point(cos(a) * q, 0.14f + 0.34f * (1 - f) * (1 - f) * (1 - f), sin(a) * q, (0.04f + 0.20f * sin(PI * f)) * in, alpha(o % 2 == 0 ? 0xFF5A3C18 : 0xFFFFF2CC, 0.95f * left)); }
            m.blade(RIBBON, false, 1, -t * 0.04f, 0, 1, 0);
        }
        hoop(m, 0, 0.3f, 0, 0, 1, 0, r * 1.02f * in, 0.10f, 0.10f, t * 0.02f, 40, SAND_D, SAND_L, left);
        for (int i = 0, c = m.some(5, 4); i < c; i++) {                // what goes under
            float f = frac((t - 8) / 46 + i / (float) c), a = i * TAU / c + t * 0.07f + f * 2, q = r * 0.72f * (1 - f * 0.75f); if (t < 8) break;
            float s = 1.3f * left * smooth(f * 8) * (1 - smooth((f - 0.8f) * 5));
            block(m, i % 4 == 0 ? GRASS : i % 4 == 1 ? STONE : i % 4 == 2 ? COBBLE : DIRT, cos(a) * q, s * (0.65f - 1.0f * f), sin(a) * q, s, a + i, 0.25f + f * 0.9f);
            if (left > 0.3f) ripple(m, cos(a) * q, 0.3f, sin(a) * q, 0, 1, 0, 1.2f, frac(t * 0.05f + i * 0.3f), SAND_L);
        }
        for (int i = 0; i < 6; i++) {                                  // spouts of sand thrown up round the rim
            float f = frac((t - 8) / 22 + i * 0.37f); if (t < 8 || f > 0.6f) continue; f /= 0.6f;
            float a = i * TAU / 6 + 0.5f, q = r * 0.86f, h = 2.4f * sin(PI * f);
            for (int k = 0; k < 4; k++) block(m, SAND, cos(a) * q + 0.2f * sin(k * 2 + i), Math.max(0.2f, h - k * 0.45f * sin(PI * f)), sin(a) * q + 0.2f * cos(k * 2 + i), (0.42f - 0.07f * k) * sin(PI * f) * left, t * 0.3f + k, t * 0.2f + i);
            dust(m, cos(a) * q, 0.4f + h * 0.4f, sin(a) * q, 0.4f + 0.5f * f, alpha(SAND_L, 0.6f * sin(PI * f) * left), i);
        }
        for (int i = 0, c = m.some(14, 6); i < c; i++) { float a = i * 2.4f - t * 0.03f, q = r * (0.3f + 0.7f * rnd(i, 3)), f = frac(t * 0.02f + i * 0.37f); dust(m, cos(a) * q, 0.2f + 1.2f * f, sin(a) * q, 0.35f + 0.5f * f, alpha(SAND_L, 0.34f * sin(PI * f) * left * in), i); }
    }

    /** Grand Transmutation: a great circle; the gold of every blessing round you flies up into a crown over your head, and what it leaves behind is a cursed block that drops on the foe's side. */
    private static void grand(MagicMesh m, float t, float dur, float r, float left) {
        circle(m, 0, 0.08f, 0, 0, r * 0.93f * ease(t / 8), t * 0.025f, clamp(t / 10), left);
        ripple(m, 0, 0.15f, 0, 0, 1, 0, r * 1.15f, (t - 12) / 16, GOLD);
        int n = 8;
        for (int i = 0; i < n; i++) {
            float a = i * TAU / n + 0.39f, q = r * 0.68f, x = cos(a) * q, z = sin(a) * q, k = clamp((t - 8 - i * 0.5f) / 9), fall = clamp((t - 17 - i * 0.5f) / 7);
            float s = 1.15f * ease((t - 1 - i * 0.4f) / 4) * left; if (s < 0.02f) continue;
            change(m, BRASS, CURSE, x, mix(1.55f, 0.5f, fall * fall), z, s, k, t * 0.1f + i, k < 0.5f ? GOLD : CURSE_C);
            if (fall >= 1) { m.sign(CRACK, false, x, 0.1f, z, 0, 1, 0, 1.3f, a, alpha(0xE0140620, left)); ripple(m, x, 0.15f, z, 0, 1, 0, 1.8f, (t - 24 - i * 0.5f) / 12, CURSE_C); }
            if (k > 0.5f) for (int o = 0; o < 2; o++) {                  // curse smoke winding up
                for (int j = 0; j <= 10; j++) { float f = j / 10f, b = f * 6 + t * 0.3f + o * PI; m.point(x + cos(b) * 0.75f, 0.1f + 2.0f * f, z + sin(b) * 0.75f, 0.14f * sin(PI * f), alpha(o == 0 ? CURSE_C : 0xFF2A0A40, left * clamp((k - 0.5f) * 3))); }
                m.ribbon(SMOKE, false, 1, -t * 0.07f);
            }
            float fly = clamp((t - 14 - i * 0.5f) / 13); if (fly <= 0) continue;
            for (int j = 0; j <= 12; j++) { float f = Math.max(0, fly - 0.55f * (1 - j / 12f)), qq = mix(q, 0.9f, smooth(f)); m.point(cos(a + f * 1.2f) * qq, mix(1.6f, 3.0f, f) + 2.0f * sin(PI * f), sin(a + f * 1.2f) * qq, 0.18f * j / 12f, alpha(GOLD, left * (1 - smooth((t - 36) / 6)))); }
            m.ribbon(RIBBON, true, 1, -t * 0.1f);
            float qq = mix(q, 0.9f, smooth(fly)), turn = fly < 1 ? 0 : (t - 27) * 0.07f;
            block(m, BRASS, cos(a + fly * 1.2f + turn) * qq, mix(1.6f, 3.0f, fly) + 2.0f * sin(PI * fly), sin(a + fly * 1.2f + turn) * qq, 0.36f * left, t * 0.2f + i, 0.6f);
        }
        float crown = smooth((t - 24) / 6) * left;
        if (crown > 0.02f) { hoop(m, 0, 3.0f, 0, 0, 1, 0, 0.9f, 0.05f, 0.12f, t * 0.07f, 32, BRASS_D, BRASS_L, crown); m.halo(0, 3.0f, 0, 0.5f, 1.8f, alpha(GOLD, 0.5f * crown));
            for (int i = 0; i < 8; i++) { float a = i * TAU / 8 + t * 0.07f; point3(m, cos(a) * 0.9f, 3.05f, sin(a) * 0.9f, cos(a) * 0.12f, 0.55f, sin(a) * 0.12f, 0.10f, 0.09f, 0.2f, 0.5f, 4, a, BRASS_D, BRASS_L, crown); } }
    }

    /** Flowering: a wave runs out and every shot and tendril it meets becomes a flower; the ground stays in bloom. */
    private static void flowering(MagicMesh m, float t, float dur, float r, float left) {
        float wave = ease((t - 1) / 18);
        ripple(m, 0, 0.3f, 0, 0, 1, 0, r * 1.15f, (t - 1) / 20, ROSE);
        hoop(m, 0, 0.12f, 0, 0, 1, 0, r * wave, 0.09f, 0.08f, t * 0.03f, 44, 0xFF1F5A34, 0xFF7ED98A, left);
        for (int i = 0, n = m.some(19, 10); i < n; i++) {
            float f = (float) Math.sqrt((i + 3.5f) / (n + 3.5f)), a = i * 2.39996f, g = ease((t - 2 - 14 * f) / 6) * left; if (g < 0.02f) continue;
            float high = (0.055f + 0.03f * rnd(i, 1)) * g * (1 + 0.25f * sin(PI * clamp((t - 8 - 14 * f) / 8)));
            put(m, i % 3 == 0 ? POPPY : i % 3 == 1 ? TULIP : DAISY, cos(a) * r * f, 0, sin(a) * r * f, high, 0.12f * sin(t * 0.1f + i), i, 0.12f * cos(t * 0.09f + i));
        }
        for (int i = 0; i < 6; i++) {                                  // vines that run out from your feet
            float a = i * TAU / 6 + 0.3f; int n = 14;
            for (int k = 0; k < n; k++) { float f = k / (n - 1f) * wave, q = 1.0f + (r - 1.0f) * f, b = a + 0.45f * sin(f * 7 + i); X[k] = cos(b) * q; Y[k] = 0.08f + 0.28f * Math.abs(sin(f * 11)); Z[k] = sin(b) * q; W[k] = 0.065f * (1 - 0.7f * f) * left; }
            if (left > 0.04f) stem(m, n, 4, 0xFF1F5A34, 0xFF7ED98A, 0, 0, 0);
        }
        for (int i = 0; i < 4; i++) {                                  // four shots in the air become great blossoms
            float a = i * TAU / 4 + 0.8f, q = r * 0.62f, k = clamp((t - 8 - i * 2) / 10), x = cos(a) * q, z = sin(a) * q, y = 2.3f + 0.2f * sin(t * 0.15f + i), in = 1 - ease((t - i * 2) / 12);
            if (k < 0.5f) { float back = 1 + in * 0.7f; block(m, CURSE, x * back, y, z * back, 0.6f * left, t * 0.4f, t * 0.3f); m.streak(STREAK, true, x * back, y, z * back, x * 0.3f, 0, z * 0.3f, 0.2f, alpha(CURSE_C, 0.9f), alpha(CURSE_C, 0)); }
            else put(m, i % 2 == 0 ? DAISY : TULIP, x, y - 0.5f - 0.6f * clamp((t - 30) / 30), z, 0.095f * ease((k - 0.5f) * 3) * left, 0.5f, t * 0.12f + i, 0.3f);
            if (k > 0.35f && k < 0.9f) { m.light(x, y, z, 1.8f, ROSE, sin(PI * clamp((k - 0.35f) / 0.55f))); sparks(m, x, y, z, 1.4f, (k - 0.35f) / 0.55f, 14, i, WHITE, ROSE); }
        }
        petals(m, t, r * 0.9f, 3.0f, 26, left);
    }
    /** Loose petals that rise and turn. */
    private static void petals(MagicMesh m, float t, float reach, float high, int many, float left) {
        for (int i = 0, n = m.some(many, many / 3); i < n; i++) {
            float f = frac(t * 0.014f + rnd(i, 3)), a = i * 2.4f + f * 2, q = reach * (0.3f + 0.75f * rnd(i, 4)), b = t * 0.14f + i, x = cos(a) * q, y = 0.2f + high * f, z = sin(a) * q, s = 0.17f;
            int c = alpha(i % 3 == 0 ? 0xFFFFF0F7 : ROSE, left * sin(PI * f));
            float ux = cos(b) * s, uy = 0.6f * s * sin(b * 1.7f), uz = sin(b) * s;
            m.node(x - ux, y - uy, z - uz, 0.4f, 0.4f, c); m.node(x - uz * 0.55f, y + s * 0.4f, z + ux * 0.55f, 0.4f, 0.4f, c); m.node(x + uz * 0.55f, y - s * 0.4f, z - ux * 0.55f, 0.4f, 0.4f, c); m.node(x + ux, y + uy, z + uz, 0.4f, 0.4f, c); m.net(MOON, false, 2);
        }
    }

    /** where the blocks of the golem come to rest: x, y, z, size */
    private static final float[] GOLEM = {-0.28f, 0.28f, 0, 0.5f, 0.28f, 0.28f, 0, 0.5f, -0.28f, 0.78f, 0, 0.5f, 0.28f, 0.78f, 0, 0.5f, -0.3f, 1.34f, 0, 0.62f, 0.3f, 1.34f, 0, 0.62f, -0.34f, 1.94f, 0, 0.66f, 0.34f, 1.94f, 0, 0.66f,
        -0.93f, 1.96f, 0, 0.52f, 0.93f, 1.96f, 0, 0.52f, -1.0f, 1.44f, 0, 0.46f, 1.0f, 1.44f, 0, 0.46f, -1.02f, 0.94f, 0, 0.52f, 1.02f, 0.94f, 0, 0.52f, 0, 2.52f, 0, 0.58f};

    /** Transmuted Sentinel: stone and iron tear up from the circle, fly together and stack into a golem that brass rings weld. */
    private static void sentinel(MagicMesh m, float t, float dur, float r, float left) {
        circle(m, 0, 0.07f, 0, 0, r * ease(t / 6), t * 0.06f, clamp(t / 8), left);
        float gone = smooth((t - 0.72f * dur) / (0.2f * dur));
        for (int i = 0; i < 15; i++) {
            float tx = GOLEM[i * 4] * 1.15f, ty = GOLEM[i * 4 + 1] * 1.1f, s = GOLEM[i * 4 + 3] * 1.1f, at = t - 1 - i * 0.9f, go = smooth(at / 11); if (at <= 0) continue;
            float a = i * 2.4f, q = r * (0.75f + 0.3f * rnd(i, 1)), x = mix(cos(a) * q, 0, go), z = mix(sin(a) * q, tx, go), y = mix(0.1f, ty, go) + 1.4f * sin(PI * go);    // it stands across your look
            PaintFigure f = i >= 8 && i < 14 ? IRON : i == 14 ? COBBLE : i % 2 == 0 ? STONE : COBBLE;
            float size = s * (1 - gone) * smooth(at / 2);
            if (go < 1) block(m, f, x, y, z, size, (1 - go) * 5, (1 - go) * 4); else block(m, f, x, y, z, size, 0, 0);
            if (at < 6) rubble(m, DIRT, STONE, cos(a) * q, 0, sin(a) * q, 0.8f, at / 6, 3, 0.16f, 0);
        }
        if (t > 14 && gone < 0.5f) for (int s = -1; s <= 1; s += 2) m.light(-0.33f, 2.55f, s * 0.14f, 0.3f, TEAL, 1);          // its eyes open
        for (int i = 0; i < 2; i++) { float f = clamp((t - 10 - i * 8) / 14); if (f <= 0 || f >= 1) continue;
            hoop(m, 0, 2.9f * f, 0, 0, 1, 0, 1.4f, 0.05f, 0.09f, t * 0.2f, 32, BRASS_D, BRASS_L, left); ripple(m, 0, 2.9f * f, 0, 0, 1, 0, 2.0f, f, TEAL); }
        ripple(m, 0, 0.12f, 0, 0, 1, 0, r * 1.4f, (t - 18) / 14, TEAL);
    }

    /** A toothed wheel standing across your look: rim, teeth, spokes and hub. */
    private static void cog(MagicMesh m, float x, float y, float z, float R, float turn, int teeth, int dark, int light, float left) {
        if (R < 0.1f) return;
        hoop(m, x, y, z, 1, 0, 0, R, R * 0.085f, 0.09f, turn, 32, dark, light, left);
        hoop(m, x, y, z, 1, 0, 0, R * 0.24f, R * 0.07f, 0.12f, turn, 12, dark, light, left);
        for (int i = 0; i < teeth; i++) { float a = i * TAU / teeth + turn, c = cos(a), s = sin(a), q = R * 1.14f; box(m, x, y + s * q, z + c * q, 0.09f, 0, 0, 0, s * R * 0.09f, c * R * 0.09f, 0, c * R * 0.075f, -s * R * 0.075f, dark, light, left); }
        for (int i = 0; i < 4; i++) { float a = i * TAU / 4 + turn, c = cos(a), s = sin(a); bar(m, x, y + s * R * 0.26f, z + c * R * 0.26f, x, y + s * R * 0.93f, z + c * R * 0.93f, R * 0.05f, dark, light, left); }
    }

    /** Alchemist's Armour: the works of the forge turn beyond you, brass and iron cogs that mesh, while the plate is made. */
    private static void greatCircle(MagicMesh m, float t, float dur, float r, float left) {
        float up = ease(t / 10), turn = t * 0.07f, x = 2.4f;
        cog(m, x, 2.4f * up, -0.35f, 1.35f * up, turn, 12, BRASS_D, BRASS_L, left);
        cog(m, x, 1.65f * up, 1.55f, 0.66f * up, -turn * 2 + 0.2f, 6, IRON_D, IRON_L, left);
        cog(m, x, 3.6f * up, -2.05f, 0.62f * up, -turn * 2, 6, IRON_D, IRON_L, left);
        arc(m, x, 2.4f * up, -0.35f, 0, 0, 1, 0, 1, 0, 0.85f * up, 0.07f, -turn, clamp(t / 16), alpha(TEAL, left));
        hoop(m, 0, 0.07f, 0, 0, 1, 0, r * ease(t / 8), 0.08f, 0.06f, turn, 36, BRASS_D, BRASS_L, left);
        for (int i = 0, n = m.some(16, 8); i < n; i++) { float f = frac(t * 0.025f + i * 0.618f), a = i * 2.4f, q = r * 0.75f; m.streak(SPARK, true, cos(a) * q, 3.0f * f, sin(a) * q, 0, 0.45f, 0, 0.07f, alpha(GOLD, 0), alpha(GOLD, sin(PI * f) * left)); }
        if (left > 0.3f) sparks(m, x, 1.7f, 1.0f, 1.3f, frac(t / 9), 8, (int) (t / 9), WHITE, GOLD);
    }

    /** Rubber Spring: the ground turns to black rubber, dents under you and snaps up as a thick coil. */
    private static void rubber(MagicMesh m, float t, float dur, float r, float left) {
        float in = clamp(t / 4), dent = sin(PI * clamp((t - 2) / 4)), up = t < 4 ? 0 : (1 - (float) Math.exp(-(t - 4) * 0.35f) * cos((t - 4) * 0.75f));
        for (int i = -1; i <= 1; i++) for (int k = -1; k <= 1; k++) {
            float s = r * 0.66f, x = i * s, z = k * s, y = 0.06f - 0.04f * dent * (i == 0 && k == 0 ? 2 : 1) + (i == 0 && k == 0 ? 0 : 0.35f * Math.max(0, sin((t - 4) * 0.75f - len(i, 0, k))) * clamp(1 - (t - 4) / 16));
            flip(m, GRASSTILE, RUBBERTILE, x, y, z, s * 0.98f * left, clamp(in * 1.5f - 0.12f * (i * i + k * k)), i, k, TEAL);
        }
        float high = 3.1f * up * (1 - 0.65f * smooth((t - 14) / 10));
        if (high > 0.15f && left > 0.04f) {
            int n = 40; float turns = 4;
            for (int i = 0; i < n; i++) { float f = i / (n - 1f), a = f * turns * TAU; X[i] = cos(a) * r * (0.82f - 0.22f * f) + 0.8f * f * f; Y[i] = 0.14f + high * f; Z[i] = sin(a) * r * (0.82f - 0.22f * f); W[i] = 0.125f * left; }
            stem(m, n, 6, RUB_D, RUB_L, 0, 0, 0);
            for (int i = 0; i < n; i++) m.point(X[i], Y[i] + W[i] * 0.8f, Z[i], 0.035f * left, alpha(0xFFD8C8F0, 0.8f));
            m.ribbon(RIBBON, false, 0, 0.5f);
            float tx = 0.8f, ty = 0.14f + high;
            put(m, RUBBERTILE, tx, ty, 0, 1.15f / 16 * left, 0, t * 0.1f, -0.25f);
        }
        hoop(m, 0, 0.14f, 0, 0, 1, 0, r * 1.05f * ease(t / 5), 0.09f, 0.08f, 0, 32, RUB_D, RUB_L, left);
        for (int i = 0; i < 3; i++) ripple(m, 0, 0.2f + 0.02f * i, 0, 0, 1, 0, r * (1.7f + 0.35f * i), (t - 4 - i * 2.5f) / 11, i == 1 ? TEAL : WHITE);
        for (int i = 0, n = m.some(10, 6); i < n; i++) { float f = (t - 4) / 12; if (f <= 0 || f >= 1) break; float a = i * TAU / n, q = r * (0.9f + 0.6f * ease(f));
            m.streak(STREAK, false, cos(a) * q, 0.2f + 1.4f * f, sin(a) * q, 0, 1.0f, 0, 0.09f, alpha(RUB_D, 0), alpha(RUB_D, (1 - f) * left)); }
    }

    /** Salt Flats: the ground turns white, cubes of salt grow out of it and every half second a shock runs through them and draws the colour out. */
    private static void salt(MagicMesh m, float t, float dur, float r, float left) {
        float step = Math.max(1.2f, r / 4.4f); int n = (int) (r / step) + 1;
        float beat = frac(t / 10);
        for (int i = -n; i <= n; i++) for (int k = -n; k <= n; k++) {
            float x = i * step, z = k * step, q = len(x, 0, z) / r; if (q > 1.08f) continue;
            float at = clamp((t - 1 - 10 * q) / 6);
            flip(m, GRASSTILE, SALTTILE, x, 0.01f + 0.04f * rnd(i * 31 + k, 2), z, step * (at < 1 ? 1 : 0.965f) * left, at, i == 0 && k == 0 ? 1 : x / (q * r), i == 0 && k == 0 ? 0 : z / (q * r), WHITE);
        }
        for (int i = 0, c = m.some(9, 6); i < c; i++) {
            float a = i * TAU / c + 0.5f + (i % 2) * 0.2f, q = r * (i % 3 == 0 ? 0.36f : 0.78f), g = ease((t - 6 - i) / 8) * left, jolt = 1 + 0.18f * (float) Math.exp(-beat * 6);
            put(m, CRYSTAL, cos(a) * q, 0, sin(a) * q, (0.08f + 0.055f * rnd(i, 1)) * g * jolt, 0, a * 2, 0);
        }
        if (t > 8) { ripple(m, 0, 0.3f, 0, 0, 1, 0, r * 1.05f, beat * 1.2f, 0xFFD0D4E0); }
        for (int i = 0, c = m.some(11, 8); i < c; i++) {               // tall prisms of salt round the rim, the middle stays open
            float a = i * TAU / c + 0.15f, q = r * 0.9f, g = ease((t - 9 - i * 0.5f) / 6) * left, h = (2.0f + 1.8f * rnd(i, 7)) * g;
            if (h < 0.05f) continue;
            for (int k = -1; k <= 1; k++) { float b = a + k * 0.11f, hh = h * (k == 0 ? 1 : 0.55f); point3(m, cos(b) * q, 0, sin(b) * q, cos(b) * hh * 0.16f + k * -sin(a) * hh * 0.2f, hh, sin(b) * hh * 0.16f + k * cos(a) * hh * 0.2f, 0.36f * g, 0.30f * g, 0.3f, 0.7f, 4, a + k, 0xFF8288A8, WHITE, left); }
        }
        if (t > 10) for (int i = 0; i < 3; i++) {                     // the beat: salt leaps up in columns and drops back
            float a = i * TAU / 3 + (int) (t / 10) * 1.3f, q = r * 0.55f, h = 3.4f * sin(PI * beat) * left;
            for (int k = 0; k < 6; k++) block(m, SALT, cos(a) * q + 0.15f * sin(k * 2.0f), 0.2f + h * (k + 1) / 6, sin(a) * q + 0.15f * cos(k * 2.0f), (0.44f - 0.04f * k) * sin(PI * beat) * left, k + beat * 4, k * 0.6f);
        }
        hoop(m, 0, 0.16f, 0, 0, 1, 0, r * ease(t / 9), 0.13f, 0.13f, 0, 48, 0xFF70748C, 0xFFE8EAF2, left);
        for (int i = 0, c = m.some(12, 6); i < c; i++) {               // the withering: dark wisps
            float f = frac(t * 0.03f + i * 0.618f), a = i * 2.4f, q = r * (0.2f + 0.75f * rnd(i, 3));
            for (int k = 0; k <= 7; k++) { float h = f * 3.0f - k * 0.16f; if (h < 0.05f) h = 0.05f; float b = h * 3 + i; m.point(cos(a) * q + 0.25f * cos(b), h, sin(a) * q + 0.25f * sin(b), 0.2f * (1 - k / 8f), alpha(0xFF2E2438, sin(PI * f) * left * clamp(t / 12))); }
            m.ribbon(SMOKE, false, 1, t * 0.05f);
        }
        for (int i = 0, c = m.some(20, 8); i < c; i++) { float f = frac(t * 0.02f + i * 0.37f), a = i * 2.4f, q = r * rnd(i, 5); block(m, SALT, cos(a) * q, 2.2f * f, sin(a) * q, 0.11f * sin(PI * f) * left * clamp(t / 10), t * 0.2f + i, i); }
    }

    /** Iron Rain: a lid of the sky turns from cloud-stone to iron and breaks up into rods that hammer down. */
    private static void ironRain(MagicMesh m, float t, float dur, float r, float left) {
        float step = Math.max(1.35f, r / 3.4f), high = 6.2f; int n = (int) (r / step);
        for (int i = -n; i <= n; i++) for (int k = -n; k <= n; k++) {
            float x = i * step, z = k * step, q = len(x, 0, z) / r; if (q > 1.02f) continue;
            float at = clamp((t - 1 - 7 * q) / 6);
            flip(m, STONETILE, IRONTILE, x, high + 0.12f * sin(t * 0.12f + i * 2 + k), z, step * ease(t / 5) * (1 - smooth((t - dur + 8 + 4 * q) / 8)), at, i == 0 && k == 0 ? 1 : x / (q * r), i == 0 && k == 0 ? 0 : z / (q * r), TEAL);
        }
        hoop(m, 0, high - 0.15f, 0, 0, 1, 0, r * 1.02f * ease(t / 8), 0.09f, 0.09f, t * 0.02f, 44, IRON_D, IRON_L, left);
        hoop(m, 0, 0.1f, 0, 0, 1, 0, r * ease(t / 8), 0.1f, 0.08f, -t * 0.02f, 44, IRON_D, IRON_L, left);
        for (int i = 0, c = m.some(18, 10); i < c; i++) {
            float since = t - 6 - i * 0.85f; if (since < 0 || t > dur - 8 && frac(since / 16) < 0.4f) continue;
            float cyc = frac(since / 16), a = i * 2.39996f + (int) (since / 16) * 1.9f, q = r * (float) Math.sqrt(rnd(i + 7 * (int) (since / 16), 3)), x = cos(a) * q, z = sin(a) * q;
            float f = clamp(cyc / 0.45f), y = mix(high - 0.6f, 0.75f, f * f), s = 0.075f * left * (1 - smooth((cyc - 0.82f) * 5.5f));
            put(m, ROD, x, y, z, s, 0, a, 0);
            if (f < 1) m.streak(STREAK, false, x, y + 1.0f, z, 0, 1.6f * f, 0, 0.10f, alpha(IRON_L, 0.85f), alpha(IRON_L, 0));
            else if (left > 0.3f) { float e = (cyc - 0.45f) / 0.35f; sparks(m, x, 0.1f, z, 1.3f, e, 8, i, WHITE, GOLD); ripple(m, x, 0.1f, z, 0, 1, 0, 1.2f, e, IRON_L); if (e < 0.5f) m.sign(CRACK, false, x, 0.09f, z, 0, 1, 0, 0.8f, a, alpha(0xC0101014, left)); }
        }
        if (t > 8 && left > 0.5f) ripple(m, 0, 0.25f, 0, 0, 1, 0, r * 1.1f, frac(t / 8), STONE_L);
    }

    /** Living Statue, the ground: the change runs out from the middle as a heave of cobble, and the ground behind it is stone. */
    private static void statueGround(MagicMesh m, float t, float dur, float r, float left) {
        float step = Math.max(1.2f, r / 4.4f); int n = (int) (r / step) + 1;
        for (int i = -n; i <= n; i++) for (int k = -n; k <= n; k++) {
            float x = i * step, z = k * step, q = len(x, 0, z) / r; if (q > 1.05f) continue;
            float at = clamp((t - 1 - 11 * q) / 5);
            flip(m, GRASSTILE, STONETILE, x, 0.01f, z, step * left, at, i == 0 && k == 0 ? 1 : x / (q * r), i == 0 && k == 0 ? 0 : z / (q * r), STONE_L);
        }
        float w = clamp((t - 1) / 14);
        for (int i = 0, c = m.some(28, 14); i < c; i++) {             // the crest of the wave, then a broken wall of rock round the rim
            float a = i * TAU / c, q = r * w * (1 + 0.04f * (i % 3)), h = (0.35f + 0.9f * sin(PI * w) + 0.25f * rnd(i, 4)) * left * smooth(t / 3);
            block(m, i % 3 == 0 ? STONE : COBBLE, cos(a) * q, h * 0.35f, sin(a) * q, 0.55f * left * (0.7f + 0.5f * rnd(i, 1)) * (1 + 0.6f * sin(PI * w)), -a, 0.3f * sin(i) * (1 - w));
            if (i % 2 == 0 && w >= 1) block(m, COBBLE, cos(a) * q, 0.62f, sin(a) * q, 0.34f * left, i, 0.2f);
        }
        for (int i = 0, c = m.some(16, 8); i < c; i++) { float a = i * TAU / c + 0.2f, q = r * w * 1.06f; dust(m, cos(a) * q, 0.6f, sin(a) * q, 0.5f + 0.7f * sin(PI * w), alpha(0xFFB0B0B4, 0.5f * (1 - clamp((t - 16) / 18))), i); }
        ripple(m, 0, 0.2f, 0, 0, 1, 0, r * 1.2f, (t - 2) / 18, WHITE);
        for (int i = 0, c = m.some(10, 7); i < c; i++) {             // standing stones round the rim: figures of rock with a head and two shoulders
            float a = i * TAU / c + 0.3f, q = r * 0.95f, g = ease((t - 11 - (i % 3)) / 5) * left, h = (1.7f + 0.7f * rnd(i, 8)) * g;
            if (g < 0.05f) continue;
            float x = cos(a) * q, z = sin(a) * q;
            block(m, STONE, x, h * 0.25f, z, 0.75f * g, -a, 0); block(m, COBBLE, x, h * 0.62f, z, 0.62f * g, -a + 0.2f, 0); block(m, STONE, x, h + 0.25f * g, z, 0.5f * g, -a, 0.15f * sin(i * 3));
            for (int v = -1; v <= 1; v += 2) point3(m, x - sin(a) * 0.42f * v * g, h * 0.7f, z + cos(a) * 0.42f * v * g, -sin(a) * 0.35f * v * h, h * 0.75f, cos(a) * 0.35f * v * h, 0.22f * g, 0.2f * g, 0.15f, 1, 4, a, STONE_D, STONE_L, 1);
        }
    }

    // ------------------------------------------------------------------ bursts
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        switch (spell) {
            case 1 -> converted(m, t, dur, p);
            case 4 -> { if (p > 1.55f) blades(m, t, dur, p); else clang(m, t, dur, p); }
            case 5 -> blossom(m, t, dur, p);
            case 6 -> { crumble(m, t, dur, p); fist(m, t, dur, p); }
            case 7 -> armour(m, t, dur);
            case 8 -> guise(m, t, dur, p);
            case 9 -> copperHit(m, t, dur, p);
            case 16 -> statue(m, t, dur, p);
            default -> { return false; }
        }
        return true;
    }

    /** A shot turned by Magic Convert: it stops dead, a small circle snaps round it, it is flowers, and three drops of blue mana rise out. */
    private static void converted(MagicMesh m, float t, float dur, float p) {
        float e = t / dur, left = 1 - smooth((e - 0.7f) / 0.3f), k = clamp(t / 6);
        if (k < 0.5f) block(m, CURSE, 0, 0, 0, 0.55f * p, t * 0.6f, t * 0.4f);
        circle(m, 0, 0, 0, 1, 1.75f * p * ease(e * 4) * (1 + 0.2f * e), t * 0.15f, 1, left);
        if (k >= 0.5f) {
            float out = ease((e - 0.12f) * 2);
            put(m, DAISY, 0, -0.55f * p, 0, 0.125f * p * ease((e - 0.12f) * 4) * left, 0, t * 0.2f, -0.5f);
            for (int i = 0; i < 6; i++) { float a = i * TAU / 6 + 0.4f, q = 2.1f * p * out;
                put(m, i % 2 == 0 ? POPPY : TULIP, -0.1f, sin(a) * q - 0.3f * p - 0.5f * p * e * e, cos(a) * q, 0.062f * p * left, a, t * 0.15f + i, 0.5f * sin(a)); }
            for (int i = 0; i < 3; i++) { float x = (i - 1) * 0.6f * p, y = (0.4f + 2.2f * ease(e * 1.2f) + 0.3f * (i % 2)) * p; block(m, VERD, x * 0.3f, y, x, 0.34f * p * left, t * 0.3f + i, 0.7f); m.streak(SPARK, true, x * 0.3f, y - 0.9f * p, x, 0, 0.9f * p, 0, 0.12f * p, alpha(0xFF2A62FF, 0), alpha(0xFF6AB0FF, left)); m.light(x * 0.3f, y, x, 0.5f * p, 0xFF3A80FF, left); }
        }
        m.light(0, 0, 0, 2.0f * p, ROSE, clamp(1 - e * 2.5f));
        sparks(m, 0, 0, 0, 2.0f * p, e * 1.4f, 16, 4, WHITE, ROSE);
    }

    /** A transmuted blade striking or breaking: an iron cross of a flash, and shards that are dirt again. */
    private static void clang(MagicMesh m, float t, float dur, float p) {
        float e = t / dur, left = 1 - smooth((e - 0.6f) / 0.4f), s = 1.4f + 0.7f * p;
        float h = s * 1.3f * ease(e * 6) * left;
        if (h > 0.05f) for (int i = 0; i < 6; i++) { float a = i * TAU / 6 + 0.5f; point3(m, 0, 0, 0, 0.35f * h * sin(a * 2), h * sin(a), h * cos(a), 0.2f * s, 0.06f * s, 0.3f, 0.5f, 4, a, IRON_D, IRON_L, left); }
        rubble(m, IRON, DIRT, 0, 0, 0, 1.6f * s, e, 8, 0.22f * s, -1);
        m.light(0, 0, 0, 1.3f * s, TEAL, clamp(1 - e * 3));
        sparks(m, 0, 0, 0, 1.6f * s, e * 1.5f, 12, 5, WHITE, GOLD);
        ripple(m, 0, 0, 0, 1, 0, 0, 1.3f * s, e * 1.8f, IRON_L);
    }

    /** Alchemic Blades: five blocks of iron rise round you, stretch and are blades, and a brass guide ring sets them circling. */
    private static void blades(MagicMesh m, float t, float dur, float p) {
        float e = t / dur, gone = smooth((e - 0.82f) / 0.18f), size = Math.min(1, p / 1.4f);
        float R = 1.75f * (0.4f + 0.6f * size);
        for (int i = 0; i < 5; i++) {
            float a = i * TAU / 5 + 0.3f + 1.2f * e * e, k = clamp((e - 0.04f * i) * 3), x = cos(a) * R, z = sin(a) * R, y = mix(-0.85f, 0.15f, ease(e * 2.2f));
            if (k < 0.5f) change(m, DIRT, IRON, x, y, z, 0.45f * size * smooth(k * 8), k, a, TEAL);
            else {
                float g = ease((k - 0.5f) * 2.2f), s = 0.052f * size * (1 - gone);
                put(m, BLADE, x, y - 8 * s * g, z, s * (0.35f + 0.65f * g), 0, -a, 0);
                if (k < 0.9f) { m.light(x, y + 0.3f, z, 1.1f * size, WHITE, 1 - (k - 0.5f) * 2.4f); sparks(m, x, y, z, 0.9f * size, (k - 0.5f) * 2.4f, 8, i, WHITE, GOLD); }
            }
            for (int j = 0; j <= 8; j++) { float f = j / 8f, b = a - 1.0f * (1 - f); m.point(cos(b) * R, y - 0.2f, sin(b) * R, 0.09f * f * size, alpha(j % 2 == 0 ? GOLD : TEAL, 0.8f * (1 - gone))); }
            m.ribbon(RIBBON, true, 1, -t * 0.15f);
        }
        hoop(m, 0, -0.85f, 0, 0, 1, 0, R * ease(e * 3), 0.07f, 0.05f, t * 0.1f, 36, BRASS_D, BRASS_L, 1 - gone);
        ripple(m, 0, -0.7f, 0, 0, 1, 0, 2.8f * size, e * 1.6f, TEAL);
    }

    /** What Flowering touches: a turning crown of blossoms opens out of it and petals spiral up. */
    private static void blossom(MagicMesh m, float t, float dur, float p) {
        float e = t / dur, left = 1 - smooth((e - 0.7f) / 0.3f), out = ease(e * 1.8f), up = 0.9f;
        for (int i = 0, n = m.some(6, 5); i < n; i++) {
            float a = i * TAU / n + t * 0.08f, q = p * (0.35f + 0.85f * out);
            put(m, i % 3 == 0 ? DAISY : i % 3 == 1 ? POPPY : TULIP, cos(a) * q, up + p * (-0.35f + 0.55f * out + 0.15f * sin(a * 2)), sin(a) * q, 0.055f * p * ease(e * 4 - 0.1f * i) * left, sin(a) * 0.5f, t * 0.1f + i, -cos(a) * 0.5f);
        }
        for (int o = 0; o < 3; o++) {
            for (int i = 0; i <= 14; i++) { float f = i / 14f * out, a = o * TAU / 3 + f * 5 + t * 0.2f, q = p * (1.0f - 0.4f * f); m.point(cos(a) * q, 0.1f + (up + 1.2f * p) * f, sin(a) * q, 0.09f * p * sin(PI * i / 14f), alpha(o == 0 ? TEAL : ROSE, left)); }
            m.ribbon(RIBBON, false, 1, -t * 0.1f);
        }
        ripple(m, 0, 0.1f, 0, 0, 1, 0, 2.2f * p, e * 1.5f, ROSE);
        sparks(m, 0, up + 0.2f * p, 0, 1.6f * p, e * 1.3f, 12, 2, WHITE, ROSE);
    }

    /** The Sentinel's matter: its blow, and its end, break as blocks of stone and iron that are only dirt when they land. */
    private static void crumble(MagicMesh m, float t, float dur, float p) {
        float e = t / dur, left = 1 - smooth((e - 0.7f) / 0.3f);
        for (int i = 0, n = m.some(14, 8); i < n; i++) {
            float x = way(i, n, 0), z = way(i, n, 2), d = p * (0.5f + 1.6f * rnd(i, 1)) * ease(e * 1.4f), y = p * (0.4f + (1.0f + 2.6f * rnd(i, 2)) * e - 3.0f * e * e);
            block(m, e > 0.5f && i % 2 == 0 ? DIRT : i % 3 == 0 ? IRON : i % 3 == 1 ? STONE : COBBLE, x * d, Math.max(0.1f, y), z * d, p * (0.34f + 0.26f * rnd(i, 3)) * left, e * 7 + i, e * 5 + i);
        }
        for (int i = 0, n = m.some(8, 5); i < n; i++) { float a = i * TAU / n, q = p * (0.4f + 1.6f * ease(e)); dust(m, cos(a) * q, 0.3f * p, sin(a) * q, p * (0.35f + 0.35f * e), alpha(0xFFC0B8AC, 0.55f * (1 - e)), i); }
        ripple(m, 0, 0.15f, 0, 0, 1, 0, 2.3f * p, e * 1.6f, TEAL);
        m.light(0, 0.5f * p, 0, 1.6f * p, TEAL, clamp(1 - e * 3));
        sparks(m, 0, 0.5f * p, 0, 1.8f * p, e * 1.5f, 14, 7, WHITE, GOLD);
    }

    /** The sentinel's blow: a fist of iron as wide as the foe comes down on it and teeth of rock jump up round it. */
    private static void fist(MagicMesh m, float t, float dur, float p) {
        float left = 1 - smooth((t / dur - 0.7f) / 0.3f), fall = clamp(t / 4), y = mix(4.6f, 1.5f, fall * fall) + 0.5f * smooth((t - 8) / 8), s = 1.15f * p * left;
        block(m, IRON, 0, y, 0, s, 0.4f, 0);
        for (int i = -1; i <= 1; i++) block(m, IRON, 0.1f, y - s * 0.62f, i * s * 0.34f, s * 0.32f, 0.4f, 0);
        block(m, STONE, 0, y + s * 0.75f, 0, s * 0.62f, 0.4f, 0); block(m, COBBLE, 0, y + s * 1.25f, 0, s * 0.5f, 0.8f, 0);
        float g = ease((t - 4) / 3) * left;
        if (g > 0.05f) for (int i = 0; i < 6; i++) { float a = i * TAU / 6 + 0.5f, h = (i % 2 == 0 ? 2.1f : 1.4f) * p * g; point3(m, cos(a) * 0.9f * p, -1, sin(a) * 0.9f * p, cos(a) * h * 0.4f, h, sin(a) * h * 0.4f, 0.26f * p * g, 0.24f * p * g, 0.15f, 1, 4, a, STONE_D, STONE_L, 1); }
        if (t > 4) ripple(m, 0, -0.85f, 0, 0, 1, 0, 2.4f * p, (t - 4) / 12, WHITE);
    }

    /** Alchemist's Armour, on the body (+x is where you look): eleven ingots fly in, turn into pieces of the plate on the way and clang on. */
    private static void armour(MagicMesh m, float t, float dur) {
        float left = 1 - smooth((t - dur + 5) / 5), px = 1.1f / 16;
        ripple(m, 0, -0.9f, 0, 0, 1, 0, 2.4f, t / 9, GOLD);
        for (int i = 0; i < 11; i++) {
            float at = t - 1 - i * 1.6f, go = clamp(at / 8); if (at < 0) continue;
            float a = i * 2.4f, q = 2.2f * (1 - ease(go)), ox = cos(a) * q, oz = sin(a) * q, oy = -1 + (0.3f * i - 1.4f) * (1 - ease(go)) * 0.6f;
            float h = i == 0 ? 0.1f : i <= 2 ? 0.45f : i == 3 ? 0.8f : i <= 5 ? 1.2f : i <= 7 ? 1.05f : i <= 9 ? 1.5f : 1.9f;
            float side = i == 1 || i == 6 || i == 8 ? -0.4f : i == 2 || i == 7 || i == 9 ? 0.4f : 0;      // where the piece sits, for its ingot and its flash
            if (go < 0.55f) change(m, BRASS, IRON, ox, oy + h + 0.1f, oz + side, 0.36f, go * 0.9f, t * 0.4f + i, GOLD);
            else {
                put(m, PLATE[i], ox, oy, oz, px * (1 + 0.35f * (1 - go)) * left, 0, PI / 2, 0);
                float flash = 1 - clamp((at - 8) / 5);
                if (at >= 7 && flash > 0) { square(m, 0.25f, -1 + h, side, 0.2f + 0.5f * (1 - flash), 0, alpha(GOLD, flash)); sparks(m, 0.2f, -1 + h, side, 1.0f, (at - 7) / 7, 8, i, WHITE, GOLD); }
            }
            if (go > 0 && go < 1) m.streak(RIBBON, true, ox, oy + h, oz + side, cos(a) * q * 0.5f, 0, sin(a) * q * 0.5f, 0.09f, alpha(GOLD, 0.9f), alpha(GOLD, 0));
        }
        float ready = (t - 20) / 14;
        if (ready > 0) { ripple(m, 0, 0.1f, 0, 0, 1, 0, 2.6f, ready, GOLD); hoop(m, 0, -0.95f + 2.3f * clamp(ready * 1.3f), 0, 0, 1, 0, 0.95f, 0.035f, 0.05f, t * 0.1f, 28, BRASS_D, BRASS_L, left * (1 - clamp(ready * 1.3f - 0.8f) * 5)); }
        if (t > dur - 7) sparks(m, 0, 0, 0, 2.0f, (t - dur + 7) / 7, 22, 3, WHITE, GOLD);
    }

    /** Borrowed Form: tiles of matter swarm up round you into your shape, the shape packs itself into an ordinary grass block, and that falls to nothing. */
    private static void guise(MagicMesh m, float t, float dur, float p) {
        float build = clamp(t / 10), morph = smooth((t - 13) / 7), e = clamp((t - 24) / (dur - 24));
        if (t < 21) for (int i = 0, n = m.some(48, 24); i < n; i++) {
            float part = i / 48f * (48f / n), x = 0, y, z;
            int j = (int) (part * 48) % 48;
            // a body of small cubes: legs, trunk, arms, head
            if (j < 12) { z = j % 2 == 0 ? -0.14f : 0.14f; y = -0.9f + (j / 2) * 0.13f; }
            else if (j < 30) { z = -0.26f + ((j - 12) % 3) * 0.26f; y = -0.1f + ((j - 12) / 3) * 0.13f; }
            else if (j < 40) { z = j % 2 == 0 ? -0.48f : 0.48f; y = -0.05f + ((j - 30) / 2) * 0.15f; }
            else { z = (j % 2 == 0 ? -0.13f : 0.13f); y = 0.78f + ((j - 40) / 4) * 0.26f; x = ((j - 40) / 2) % 2 == 0 ? -0.13f : 0.13f; }
            float g = ease(build * 1.6f - 0.5f * rnd(j, 1)), a = j * 2.4f + t * 0.35f, q = 1.5f * (1 - g);
            float tx = ((j % 3) - 1) * 0.32f, ty = -0.84f + ((j / 3) % 4) * 0.3f * 0.9f, tz = (((j / 12) % 4) - 1.5f) * 0.23f;       // the block it packs into
            float bx = mix(x + cos(a) * q, tx, morph), by = mix(mix(-1, y, g), ty, morph), bz = mix(z + sin(a) * q, tz, morph);
            block(m, morph > 0.5f ? (j % 2 == 0 ? DIRT : GRASS) : j % 3 == 0 ? VERD : j % 3 == 1 ? SALT : IRON, bx, by, bz, 0.22f + 0.03f * morph, (1 - g) * 4 + 3 * sin(PI * morph), (1 - g) * 3);
        }
        else if (e < 0.55f) block(m, GRASS, 0, -0.45f, 0, 1.1f * (1 + 0.35f * sin(PI * clamp((t - 21) / 4))) * (1 - smooth((e - 0.3f) * 4)), 0.5f + t * 0.05f, 0);
        if (t > 20 && t < 28) { square(m, 0, -0.45f, 0, 0.6f + (t - 20) * 0.2f, t * 0.2f, alpha(TEAL, 1 - (t - 20) / 8)); m.light(0, -0.4f, 0, 1.6f, TEAL, 1 - (t - 20) / 8); }
        rubble(m, DIRT, GRASS, 0, -0.45f, 0, 1.8f * p, e, 14, 0.2f, -1);
        circle(m, 0, -0.93f, 0, 0, 1.5f * p * ease(t / 6), t * 0.1f, clamp(t / 8), 1 - smooth((t - dur + 8) / 8));
        for (int i = 0; i < 2; i++) { float f = clamp((t - 3 - i * 9) / 11); if (f > 0 && f < 1) hoop(m, 0, -0.95f + 2.3f * f, 0, 0, 1, 0, 0.9f, 0.04f, 0.05f, t * 0.2f, 28, DEEP, TEAL, 1); }
        sparks(m, 0, -0.3f, 0, 2.2f * p, (t - 21) / 12, 22, 8, WHITE, TEAL);
    }

    /** Copper Bolts, the hit: the bolt goes apart into copper that flies out and is already green with age. */
    private static void copperHit(MagicMesh m, float t, float dur, float p) {
        float e = t / dur, left = 1 - smooth((e - 0.72f) / 0.28f), out = ease(e * 1.6f);
        for (int i = 0, n = m.some(10, 6); i < n; i++) {
            float x = way(i, n, 0), y = way(i, n, 1) * 0.6f + 0.4f, z = way(i, n, 2), h = p * (1.0f + 0.9f * rnd(i, 4)) * ease(e * 4) * left;
            if (h > 0.05f) point3(m, x * 0.3f * p, y * 0.3f * p - 0.2f, z * 0.3f * p, x * h * 1.5f, y * h * 1.5f, z * h * 1.5f, 0.30f * p, 0.27f * p, 0.18f, 1, 4, i, e < 0.35f ? COP_D : 0xFF176058, e < 0.35f ? COP_L : 0xFF9CF0D0, left);
        }
        for (int i = 0, n = m.some(16, 8); i < n; i++) {
            float x = way(i, n, 0), y = way(i, n, 1), z = way(i, n, 2), d = p * (0.6f + 1.6f * rnd(i, 1)) * out;
            block(m, e * 2.2f > rnd(i, 2) + 0.2f ? VERD : COPPER, x * d, y * d + p * out - 2.0f * p * e * e, z * d, p * (0.36f + 0.24f * rnd(i, 3)) * left, e * 6 + i, e * 4 + i);
        }
        m.light(0, 0, 0, 2.2f * p, 0xFFFF8A3C, clamp(1 - e * 2.8f));
        ripple(m, 0, 0, 0, 1, 0, 0, 2.4f * p, e * 1.6f, COP_L);
        ripple(m, 0, -0.8f, 0, 0, 1, 0, 2.6f * p, e * 1.4f, TEAL);
        float rise = ease(t / 4) * left;
        if (rise > 0.05f) for (int i = 0; i < 5; i++) {               // spires of copper thrown up round it, turning green
            float a = i * TAU / 5 + 0.4f, h = (i % 2 == 0 ? 3.4f : 2.4f) * p * rise, q = 0.85f * p;
            point3(m, cos(a) * q, -0.9f, sin(a) * q, cos(a) * h * 0.22f, h, sin(a) * h * 0.22f, 0.34f * p * rise, 0.30f * p * rise, 0.25f, 0.8f, 4, a, e < 0.4f ? COP_D : 0xFF176058, e < 0.4f ? COP_L : 0xFF9CF0D0, left);
        }
        for (int i = 0; i < 4; i++) block(m, i % 2 == 0 ? COPPER : VERD, 0, 0.9f + i * 0.72f * p * ease(t / 6), 0, (0.62f - 0.08f * i) * p * rise, t * 0.25f + i, 0.2f);
        sparks(m, 0, 0, 0, 2.2f * p, e * 1.3f, 20, 6, WHITE, COP_L);
    }

    /** Living Statue, on a foe: stone climbs it course by course until it stands cased on a plinth, spikes of rock over its head; then it crumbles. */
    private static void statue(MagicMesh m, float t, float dur, float p) {
        float end = clamp((t - dur + 10) / 10), k = Math.min(2.2f, p * 1.1f);
        float left = 1 - smooth((end - 0.6f) * 2.5f);
        put(m, STONETILE, 0, -0.96f, 0, 1.9f * k / 16 * ease(t / 4) * left, 0, 0.4f, 0);
        for (int row = 0; row < 5; row++) {
            float at = t - 1 - row * 2.2f; if (at < 0) continue;
            float g = ease(at / 3), wide = row == 4 ? 0.20f : row == 0 ? 0.52f : 0.44f, y = -0.72f + row * 0.43f;
            int n = row == 4 ? 4 : 6;
            for (int i = 0; i < n; i++) {
                float a = i * TAU / n + row * 0.5f, out = (1 - g) * 1.3f + end * end * (0.8f + 1.2f * rnd(i + row * 7, 1));
                float q = (wide + out) * k, yy = mix(y - 0.4f, y, g) - end * end * (y + 0.85f);
                block(m, (i + row) % 3 == 0 ? STONE : COBBLE, cos(a) * q, Math.max(-0.85f, yy), sin(a) * q, 0.47f * k * (row == 4 ? 0.85f : 1) * left * (0.9f + 0.2f * rnd(i, row)), -a + end * 4 * rnd(i, 3), end * 3 * rnd(i, 4) + 0.1f * sin(i * 3 + row));
            }
            if (at < 3) square(m, 0, y, 0, 0.75f * k, 0.3f, alpha(WHITE, 1 - at / 3));
        }
        float crown = ease((t - 12) / 4) * (1 - smooth(end * 2));
        if (crown > 0.02f) for (int i = 0; i < 5; i++) { float a = i * TAU / 5, h = (i == 0 ? 2.0f : 1.35f) * crown * k; point3(m, cos(a) * 0.3f * k, 1.0f, sin(a) * 0.3f * k, cos(a) * 0.35f * h, h, sin(a) * 0.35f * h, 0.19f * k, 0.17f * k, 0.1f, 1, 4, a, STONE_D, STONE_L, 1); }
        for (int i = 0, n = m.some(9, 6); i < n; i++) { float a = i * TAU / n + 0.3f, g = ease((t - 4 - i * 0.4f) / 5) * (1 - smooth(end * 1.5f)), h = (1.0f + 0.7f * rnd(i, 2)) * g * k; if (g > 0.03f) point3(m, cos(a) * 1.25f * k, -1.0f, sin(a) * 1.25f * k, cos(a) * 0.45f * h, h, sin(a) * 0.45f * h, 0.24f * k * g, 0.22f * k * g, 0.15f, 1, 4, a, STONE_D, STONE_L, 1); }
        ripple(m, 0, -0.85f, 0, 0, 1, 0, 2.6f * k, (t - 2) / 14, WHITE);
        m.light(0, 0.2f, 0, 1.8f * k, 0xFFC8C8D0, clamp(1 - Math.abs(t - 13) / 5));
        sparks(m, 0, 0.4f, 0, 2.0f * k, (t - 11) / 12, 16, 9, WHITE, STONE_L);
        for (int i = 0, n = m.some(8, 4); i < n; i++) { float a = i * TAU / n, f = clamp(t / 16); dust(m, cos(a) * (0.7f + f) * k, -0.6f + 0.4f * f, sin(a) * (0.7f + f) * k, 0.45f * k, alpha(0xFFB0B0B4, 0.55f * (1 - f)), i); }
        rubble(m, COBBLE, STONE, 0, 0, 0, 1.8f * k, end, 12, 0.22f * k, -1);
    }
}
