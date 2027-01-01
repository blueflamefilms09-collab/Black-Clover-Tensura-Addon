package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;
import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Scale Magic as a courtroom: golden balances, court weights, the gavel, the judge's bench, the bar of the court, the wyrm and shield of the law. */
final class ScaleSpells extends MagicArt {
    private static final String[] PAGES = {"attribute_bolt", "attribute_cut", "attribute_field", "attribute_domain", "attribute_guard",
        "scale_volley", "scale_serpent", "scale_shield", "scale_mail", "scale_tide", "scale_dart", "scale_slide", "scale_cyclone", "scale_dragon_tail", "scale_reef"};
    private static final int KIT = NAMES.length - 1;
    private static final PaintFigure GAVEL = new PaintFigure("scale_gavel", KIT), BLOCK = new PaintFigure("scale_block", KIT), WEIGHT = new PaintFigure("scale_weight", KIT),
        COLUMN = new PaintFigure("scale_column", KIT), BENCH = new PaintFigure("scale_bench", KIT), HEAD = new PaintFigure("scale_wyrmhead", KIT), SEG = new PaintFigure("scale_seg", KIT),
        WING = new PaintFigure("scale_wing", KIT), KITE = new PaintFigure("scale_kite", KIT);
    private static final int GOLDD = 0xFF6E4A14, GOLD = 0xFFD9A93A, PALE = 0xFFFFE9A6, SHINE = 0xFFFFFBE0, WHITE = 0xFFFFFFFF, INKD = 0xFF141020, INK = 0xFF3A305A,
        MARD = 0xFF8896AE, MAR = 0xFFF0F4FA, VOIDD = 0xFF241038, VOIDG = 0xFF9A5CE0, HEAL = 0xFF8CFFA0;

    @Override String[] pages() { return PAGES; }

    // ------------------------------------------------------------------ pieces
    private static void figure(MagicMesh m, PaintFigure f, float x, float y, float z, float size, float yaw, float tip) { if (size > 0.002f) f.draw(m, x, y, z, size, yaw, tip, -99, 99, 0.1f, WHITE); }

    /** A court weight {@code h} blocks tall, its foot at y. */
    private static void weight(MagicMesh m, float x, float y, float z, float h, float yaw, float tip) { PaintFigure.rest(); figure(m, WEIGHT, x, y, z, h / 25.6f, yaw, tip); }

    /** 0 for a thing right at the eye: nothing flung about may fill the view. */
    private static float clear(MagicMesh m, float x, float y, float z) {
        float a = m.eye(0) - x, b = m.eye(1) - y, c = m.eye(2) - z; return smooth(((float) Math.sqrt(a * a + b * b + c * c) - 1.6f) / 2.2f);
    }

    private static final float[] DISH = {-0.20f, 0.001f, -0.18f, 0.45f, -0.12f, 0.78f, -0.03f, 1f, 0.06f, 1.05f, 0.05f, 0.92f, -0.03f, 0.62f, -0.05f, 0.001f};

    private static void dish(MagicMesh m, float x, float y, float z, float r, int sides, float left) {
        if (r < 0.03f) return;
        profile(SHINE);
        for (int i = 0; i < DISH.length; i += 2) turn(DISH[i] * r, Math.max(0.001f, DISH[i + 1] * r), i % 4 == 0 ? GOLDD : GOLD, i == 8 ? SHINE : PALE);
        lathe(m, x, y, z, 0, 1, 0, sides, 0, left);
    }

    private static void rod(MagicMesh m, float x0, float y0, float z0, float x1, float y1, float z1, float r, float left) { point3(m, x0, y0, z0, x1 - x0, y1 - y0, z1 - z0, r, r * 0.75f, 0.5f, 1, 5, 0, GOLDD, PALE, left); }

    private static final float[] PANS = new float[6];

    /** A balance: pivot at x,y,z, {@code s} beam to each side along (ax,0,az), tipped by {@code tip}, pans hang {@code drop} down. {@code links} chains of real links, else flat ones. Fills PANS. */
    private static void balance(MagicMesh m, float x, float y, float z, float ax, float az, float s, float drop, float tip, boolean links, float left) {
        if (s < 0.05f || left < 0.04f) return;
        float ux = -az, uz = ax;
        rod(m, x, y - 0.55f * s, z, x, y + 0.30f * s, z, 0.09f * s, left);
        hoop(m, x, y + 0.42f * s, z, ux, 0, uz, 0.13f * s, 0.032f * s, 0.032f * s, 0, 14, GOLDD, SHINE, left);
        hoop(m, x, y, z, ux, 0, uz, 0.17f * s, 0.05f * s, 0.05f * s, 0, 14, GOLDD, SHINE, left);
        m.light(x + ux * 0.1f * s, y, z + uz * 0.1f * s, 0.22f * s, PALE, 0.9f * left);
        for (int side = -1; side <= 1; side += 2) {
            float c = cos(tip), h = sin(tip) * side, ex = x + ax * side * s * c, ey = y + s * h, ez = z + az * side * s * c;
            rod(m, x, y, z, ex, ey, ez, 0.085f * s, left);
            hoop(m, ex, ey, ez, ux, 0, uz, 0.09f * s, 0.03f * s, 0.03f * s, 0, 10, GOLDD, PALE, left);
            float py = ey - drop, r = 0.46f * s;
            for (int k = 0; k < 3; k++) {
                float a = TAU * k / 3 + 0.5f, qx = ex + cos(a) * r, qz = ez + sin(a) * r;
                if (links) { X[0] = ex; Y[0] = ey; Z[0] = ez; X[1] = qx; Y[1] = py + 0.03f * s; Z[1] = qz; chain(m, 2, Math.max(0.5f, 0.22f * s), links && s > 3 ? 6 : 8, GOLDD, GOLD, SHINE, 1, 0.2f, left); }
                else { m.point(ex, ey, ez, 0.05f * s, alpha(PALE, left)); m.point(qx, py, qz, 0.05f * s, alpha(PALE, left)); m.ribbon(CHAIN, false, Math.max(1, Math.round(drop / (0.2f * s + 0.05f))), 0); }
            }
            dish(m, ex, py, ez, r, links ? 14 : 9, left);
            int o = side < 0 ? 0 : 3; PANS[o] = ex; PANS[o + 1] = py; PANS[o + 2] = ez;
        }
    }

    /** A flat frame on the ground: a square of gold bars turned by {@code yaw}, half side {@code r}. */
    private static void square(MagicMesh m, float x, float y, float z, float r, float bar, float yaw, float left) {
        if (r < 0.05f || left < 0.04f) return;
        float c = cos(yaw), s = sin(yaw);
        for (int i = 0; i < 4; i++) {
            float nx = i == 0 ? c : i == 1 ? -s : i == 2 ? -c : s, nz = i == 0 ? s : i == 1 ? c : i == 2 ? -s : -c;
            box(m, x + nx * r, y, z + nz * r, -nz * (r + bar), 0, nx * (r + bar), 0, bar * 0.6f, 0, nx * bar, 0, nz * bar, GOLDD, SHINE, left);
        }
    }

    /** Cracks of dark stone running out from where something heavy lands. */
    private static void cracks(MagicMesh m, float x, float y, float z, float reach, float open, int salt, float left) {
        if (open <= 0 || left < 0.04f) return;
        for (int i = 0, n = m.some(7, 4); i < n; i++) {
            float a = i * TAU / n + rnd(i, salt), d = reach * (0.6f + 0.4f * rnd(i, salt + 1)) * ease(open), mid = a + 0.35f * (rnd(i, salt + 2) - 0.5f);
            m.point(x, y, z, 0.11f * reach, alpha(INKD, left)); m.point(x + cos(mid) * d * 0.55f, y, z + sin(mid) * d * 0.55f, 0.06f * reach, alpha(INKD, left)); m.point(x + cos(a) * d, y, z + sin(a) * d, 0.001f, alpha(INKD, left));
            m.blade(SOFT, false, 1, 0, -sin(a), 0, cos(a));
        }
    }

    /** Chips of stone and gold thrown up from an impact. */
    private static void chips(MagicMesh m, float x, float y, float z, float reach, float e, int many, int salt) {
        if (e <= 0 || e >= 1) return;
        for (int i = 0, n = m.some(many, many / 3); i < n; i++) {
            float a = i * 2.39996f + salt, q = reach * (0.35f + 0.65f * rnd(i, salt)) * ease(e);
            stone(m, x + cos(a) * q, y + (0.4f + 1.4f * rnd(i, salt + 1)) * reach * 0.6f * sin(e * PI), z + sin(a) * q, 0.07f * reach * (1 - e * 0.7f), e * 7 + i, 0.6f, i % 3 == 0 ? GOLDD : 0xFF3C3A44, i % 3 == 0 ? PALE : 0xFFB0AEB8);
        }
    }

    /** A broad trail of gold light behind something that flies along +x. */
    private static void trail(MagicMesh m, float x, float y, float z, float long_, float wide, float left) {
        if (long_ < 0.1f || left < 0.04f) return;
        m.streak(SOFT, false, x, y, z, -long_, 0, 0, wide, alpha(GOLD, 0.75f * left), alpha(GOLD, 0));
        m.streak(STREAK, true, x, y, z, -long_ * 0.8f, 0, 0, wide * 0.55f, alpha(SHINE, left), alpha(GOLD, 0));
    }

    // ------------------------------------------------------------------ casts
    /** Scale Bolt: the judge's gavel is flung, turning head over handle; where it passes, the knock of it stands ringing out to both sides. */
    private static void gavelThrow(MagicMesh m, float t, float dur, float L) {
        float go = clamp(t / dur), x = 3.0f + (L - 3.0f) * go, left = 1 - smooth((go - 0.9f) / 0.1f), in = smooth(t / 3 + 0.3f), far = 1 + 0.8f * smooth(x / 18);
        float off = 1 - smooth(go * 1.2f), gy = 0.15f + 0.7f * off + 1.3f * sin(PI * go), gz = 1.5f * off;
        PaintFigure.rest(); PaintFigure.bend(0, t * 0.85f, 0, 0);
        figure(m, GAVEL, x, gy, gz, 0.1f * far * in * left, PI / 2, 0);
        for (int s = -1; s <= 1; s += 2) trail(m, x - 0.6f, gy, gz + s * 1.5f * far, Math.min(x - 1, 7f), 0.6f, left);
        trail(m, x - 1.6f, gy, gz, Math.min(x - 1.4f, 5f), 0.9f, 0.7f * left);
        if (t < 10) { ripple(m, 2.6f, 0.2f, 0, 1, 0, 0, 2.6f, t / 10, GOLD); sparks(m, 2.6f, 0.2f, 0, 2.6f, t / 10, 14, 9, SHINE, GOLD); }
        for (int k = 0; k < 6; k++) {                                        // "order": the knocks, arcs on the left and the right
            float at = 1.6f + k * 4.6f, born = (at - 1.6f) / (L - 1.6f) * dur, a = clamp((t - born) / 20), fade = 1 - smooth((t - dur + 6) / 6);
            if (a <= 0 || a >= 1 || at > L) continue;
            float r = 0.8f + (2.0f + k * 0.75f) * ease(a);
            for (int s = -1; s <= 1; s += 2) {
                for (int i = 0; i <= 8; i++) { float g = -0.95f + 1.9f * i / 8; m.point(at, sin(g) * r * 0.75f + 0.1f, s * cos(g) * r, (0.42f + 0.07f * k) * sin(PI * (i + 0.5f) / 9) * (1 - a * 0.5f), alpha(k % 2 == 1 ? PALE : GOLD, (1 - a * a) * fade)); }
                m.ribbon(SOFT, false, 0, 0.5f);
                for (int i = 0; i <= 8; i++) { float g = -0.95f + 1.9f * i / 8; m.point(at, sin(g) * r * 0.58f + 0.1f, s * cos(g) * r * 0.77f, 0.18f * sin(PI * (i + 0.5f) / 9), alpha(SHINE, (1 - a) * fade)); }
                m.ribbon(SOFT, false, 0, 0.5f);
            }
        }
    }

    /** Scale Manifestation: balances stand up one after another along the line and a golden edge of law cuts through their middles. */
    private static void manifest(MagicMesh m, float t, float dur, float L) {
        float left = 1 - smooth((t - dur + 5) / 5);
        float run = L * ease(t / 5);
        for (int k = 0; k < 3; k++) {
            float x = L * (0.30f + 0.33f * k), up = ease((t - k * 1.6f) / 4);
            if (up <= 0.05f) continue;
            float tip = (k % 2 == 0 ? 1 : -1) * 0.34f * cos(t * 0.45f + k) * (1 - 0.5f * t / dur);
            balance(m, x, 0.55f * up - 0.1f, 0, 0, 1, (1.9f + 0.25f * k) * up, 0.95f * up, tip, false, left);
            if (up > 0.6f) for (int s = 0; s < 2; s++) weight(m, PANS[s * 3], PANS[s * 3 + 1] - 0.03f, PANS[s * 3 + 2], (s == k % 2 ? 0.75f : 0.46f) * left, PI / 2, 0);
            if (up > 0.5f) square(m, x, -1.46f, 0, 0.9f * ease((t - k * 1.6f) / 8), 0.06f, PI / 4, left);
        }
        // the edge: a tall thin blade of light down the whole line
        for (int i = 0; i <= 8; i++) { float f = i / 8f; m.point(0.9f + (run - 0.9f) * f, 0.5f, 0, (0.08f + 0.36f * sin(PI * Math.min(1, f * 0.9f + 0.08f))) * (1 - 0.7f * t / dur), alpha(GOLD, left)); }
        m.blade(SOFT, false, 0, 0.5f, 0, 1, 0);
        for (int i = 0; i <= 8; i++) { float f = i / 8f; m.point(0.9f + (run - 0.9f) * f, 0.5f, 0, 0.07f, alpha(SHINE, left)); }
        m.ribbon(SOFT, true, 0, 0.5f);
        m.streak(STREAK, true, run, 0.5f, 0, 0.9f, 0, 0, 0.3f * left, alpha(SHINE, left), alpha(PALE, 0));
        for (int i = 0, n = m.some(12, 6); i < n; i++) { float f = frac(rnd(i, 4) + t * 0.05f); stone(m, 1 + (run - 1) * rnd(i, 5), -1.4f + 1.7f * f, (rnd(i, 6) - 0.5f) * 1.6f, 0.06f * (1 - f) * left, t * 0.4f + i, 0.5f, GOLDD, SHINE); }
    }

    /** Weight Volley: a beam of five pans snaps across him and throws five court weights in a fan. */
    private static void volley(MagicMesh m, float t, float dur, float L) {
        float d = 1.6f + 1.6f * t, left = 1 - smooth((t - dur + 3) / 3);
        float b = 1 - smooth((t - 6) / 4);
        if (b > 0.05f) {
            float flick = 0.5f * sin(clamp(t / 5) * PI);
            rod(m, 2.0f, -0.4f, 0, 2.0f + flick, -0.2f, -2.1f * ease(t / 3 + 0.3f), 0.11f, b);
            rod(m, 2.0f, -0.4f, 0, 2.0f + flick, -0.2f, 2.1f * ease(t / 3 + 0.3f), 0.11f, b);
            for (int k = -2; k <= 2; k++) dish(m, 2.0f + flick * Math.abs(k) / 2f, -0.6f + 0.03f * Math.abs(k), k * 1.2f * ease(t / 3 + 0.3f), 0.48f, 8, b);
        }
        for (int n = -2; n <= 2; n++) {
            float k = n * 0.14f, l = (float) Math.sqrt(1 + k * k), x = d / l, z = d * k / l + n * 0.55f * (1 - smooth(d / 7)), y = 0.1f + 0.25f * sin(t * 0.3f + n);
            float big = 1 + 0.035f * d;
            weight(m, x, y - 0.6f * big, z, 1.6f * big * left * smooth(t / 2 + 0.4f), t * 0.5f + n, 0.35f * sin(t * 0.7f + n));
            float tail = Math.min(d - 1, 3.6f);
            m.streak(SOFT, false, x, y, z, -tail / l, 0, -tail * k / l, 0.4f * big, alpha(GOLD, 0.8f * left), alpha(GOLD, 0));
            m.streak(STREAK, true, x, y, z, -tail * 0.7f / l, 0, -tail * 0.7f * k / l, 0.24f * big, alpha(SHINE, left), alpha(GOLD, 0));
        }
    }

    /** Scale Regulate: a balance at his shoulder tips hard and sends its heaviest weight down the line. */
    private static void regulate(MagicMesh m, float t, float dur, float L) {
        float go = clamp(t / dur), x = 3.0f + (L - 3.0f) * go, left = 1 - smooth((go - 0.9f) / 0.1f);
        float b = 1 - smooth((t - 10) / 6);
        if (b > 0.05f) balance(m, 2.6f, 1.5f, -2.4f, 0, 1, 2.0f * ease(t / 3 + 0.3f) * b, 1.3f * b, -0.5f * ease(t / 5) + 0.08f * sin(t), false, b);
        float y = 0.1f + 2.3f * sin(PI * go);
        float ruled = Math.min(x, 16), fade = 1 - smooth((t - dur + 8) / 8);        // two graduated rules run out beside the shot and measure its way
        for (int s = -1; s <= 1; s += 2) {
            if (ruled < 2) continue;
            box(m, (1.2f + ruled) / 2, -0.45f, s * 1.9f, (ruled - 1.2f) / 2, 0, 0, 0, 0.11f * fade, 0, 0, 0, 0.14f * fade, GOLDD, SHINE, fade);
            for (int i = 0; i < 12; i++) { float n = 1.6f + i * 1.25f; if (n > ruled) break; float h = (i % 4 == 0 ? 0.6f : 0.3f) * fade; box(m, n, -0.45f + h, s * 1.9f, 0.11f, 0, 0, 0, h, 0, 0, 0, 0.11f, GOLDD, PALE, fade); }
        }
        float far = 1 + 0.7f * smooth(x / 18);
        float off = 1 - smooth(go * 1.2f), wz = -2.0f * off;
        weight(m, x, y - 1.1f * far + 0.6f * off, wz, 2.5f * far * left * smooth(t / 3 + 0.35f), PI / 2, t * 0.45f);
        trail(m, x - 0.8f, y + 0.6f * off, wz, Math.min(x - 1.2f, 8), 0.95f * far, left);
        for (int k = 0; k < 4; k++) {                                        // square marks of measure left standing in the air
            float at = 3f + k * 4.5f; if (x < at || at > L) continue;
            float a = clamp(1 - (t - (at - 1.7f) / (L - 1.7f) * dur) / 12f) * (1 - smooth((t - dur + 6) / 6)), r = 1.2f + 0.8f * (1 - a) + 0.15f * k, turn = (1 - a) * 1.6f;
            for (int i = 0; i < 4; i++) { float g = turn + i * PI / 2, h = g + PI / 2; rod(m, at, 0.1f + sin(g) * r, cos(g) * r, at, 0.1f + sin(h) * r, cos(h) * r, 0.2f * a + 0.03f, smooth(a * 2)); }
        }
    }

    /** Weightless Step: his weight stays behind on the scale; white wings open and he is carried along between two ribbons of air. */
    private static void slide(MagicMesh m, float t, float dur, float L) {
        float e = clamp(t / dur), left = 1 - smooth((e - 0.65f) / 0.35f), go = ease(t / 5);
        float sink = smooth((e - 0.45f) / 0.55f);
        weight(m, 0.2f, -1.5f - 0.6f * sink, 0, 1.0f * (1 - sink), 0.4f, 0);
        square(m, 0.2f, -1.46f, 0, 0.9f * go, 0.06f, 0, left);
        cracks(m, 0.2f, -1.47f, 0, 1.6f, t / 5, 3, left);
        for (int s = -1; s <= 1; s += 2) {
            for (int i = 0; i <= 10; i++) { float f = i / 10f; m.point(0.2f + (L - 0.2f) * go * f, -0.2f + 0.5f * sin(f * PI * 2 + s), s * (0.9f + 0.45f * sin(f * PI)), 0.24f * sin(PI * (0.08f + 0.86f * f)) * left, alpha(MAR, left)); }
            m.ribbon(RIBBON, false, 2, -t * 0.1f);
            PaintFigure.rest(); PaintFigure.bend(0, 0, s * 0.25f, s * (0.55f * (1 - go) - 0.12f * sin(t * 0.9f)));
            float wx = 0.2f + (L - 0.5f) * go;
            if (s > 0) figure(m, WING, wx, 0.05f, 0.35f, 0.062f * go * left, -PI / 2, 0);
            else { PaintFigure.bend(0, 0, -0.25f, -(0.55f * (1 - go) - 0.12f * sin(t * 0.9f))); figure(m, WING, wx, 0.05f, -0.35f, 0.062f * go * left, PI / 2, 0); }
        }
        for (int i = 0, n = m.some(14, 6); i < n; i++) { float f = rnd(i, 11); if (f > go) continue;
            m.streak(SPARK, true, L * f, -1.1f + 2.0f * rnd(i, 12) - e * 0.4f, (rnd(i, 13) - 0.5f) * 2.6f, -0.45f, 0.05f, 0, 0.09f * left, alpha(WHITE, 0), alpha(WHITE, left)); }
    }

    /** Tipped Verdict: the beam tips, its end strikes the ground and a great weight ploughs eight blocks ahead, lifting the court's floor in a broad band. */
    private static void tipped(MagicMesh m, float t, float dur, float L) {
        float e = clamp(t / dur), left = 1 - smooth((e - 0.72f) / 0.28f), go = smooth((t - 2) / 9);
        float b = 1 - smooth((e - 0.45f) / 0.3f), drop = ease(t / 4);
        if (b > 0.05f) {
            balance(m, 2.7f, 0.35f, 0, 0, 1, 2.3f * b, 0.6f * b, -0.55f * drop, false, b);
            cracks(m, 2.7f, -1.47f, 1.9f, 1.3f, (t - 3) / 5, 7, left);
        }
        float x = 2.0f + (L - 2.0f) * go;
        weight(m, x, -1.5f + 0.15f * Math.abs(sin(t * 1.3f)) * (1 - go), 0, (2.1f + 0.9f * go) * ease(t / 3 + 0.25f) * left, PI / 2, -0.22f * (1 - go));
        trail(m, x - 1.0f, -0.6f, 0, Math.min(x - 1.5f, 4), 0.7f, left * (1 - smooth((e - 0.55f) / 0.3f)));
        for (int i = 0; i < 9; i++) for (int s = -2; s <= 2; s++) {            // the floor of the court heaves up in the weight's wake
            float px = 1.2f + i * (L - 1.2f) / 8.5f; if (px > x + 0.5f) continue;
            float wave = clamp(1 - Math.abs(x - px - 1.0f) / 1.8f), h = 0.05f + 0.55f * wave * (1 - 0.5f * e);
            int dark = (i + s) % 2 == 0 ? INKD : MARD, light = (i + s) % 2 == 0 ? INK : MAR;
            box(m, px, -1.5f + h * 0.5f, s * 0.72f, 0.36f * left, 0, 0.0f, 0, h * 0.5f + 0.02f, 0, 0, 0, 0.33f * left, dark, light, 1);
        }
        for (int s = -1; s <= 1; s += 2) {
            rod(m, 1.2f, -1.35f, s * 1.95f, Math.max(1.4f, x), -1.35f, s * 1.95f, 0.14f, left);
            for (int i = 0, n = m.some(6, 3); i < n; i++) { float f = (i + 0.5f) / n, px = 1.4f + (x - 1.4f) * f, a = clamp(1 - Math.abs(f - 0.85f) * 2);
                point3(m, px, -1.45f, s * 2.0f, 0.15f, (0.5f + 0.9f * a) * left, s * 0.35f * a, 0.14f, 0.1f, 0.4f, 0.6f, 4, 0.6f, GOLDD, SHINE, left); }
        }
        if (go > 0.85f) { float k = clamp((e - 0.55f) / 0.45f); chips(m, L, -1.3f, 0, 2.3f, k, 16, 4);
            for (int s = -1; s <= 1; s += 2) m.streak(STREAK, true, L, -1.4f, s * 1.9f, 0, 4.2f * ease(k * 2), 0, 0.4f, alpha(SHINE, 1 - k), alpha(GOLD, 0)); square(m, L, -1.4f, 0, 0.6f + 1.4f * ease(k), 0.09f, PI / 4, 1 - k); }
    }

    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        switch (spell) {
            case 0 -> gavelThrow(m, t, dur, len);
            case 1 -> manifest(m, t, dur, len);
            case 5 -> volley(m, t, dur, len);
            case 10 -> regulate(m, t, dur, len);
            case 11 -> slide(m, t, dur, len);
            case 13 -> tipped(m, t, dur, len);
            default -> { return false; }
        }
        return true;
    }

    // ------------------------------------------------------------------ hits
    /** Scale Bolt's hit: the gavel comes down on its block; order! rings of wood and gold and splinters. */
    private static void gavelStrike(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), left = 1 - smooth((e - 0.7f) / 0.3f), s = 0.052f * p * left, k = clamp(e / 0.28f), hit = clamp((e - 0.28f) / 0.6f);
        PaintFigure.rest(); figure(m, BLOCK, 0, -1.0f, 0, 0.052f * p * left * smooth(t / 2 + 0.5f), PI / 4, 0);
        float a = PI / 2 * (0.05f + 0.82f * k * k) - (e > 0.28f ? 0.16f * sin(clamp((e - 0.28f) * 4) * PI) : 0), L = 37 * s, top = -1.0f + 11 * 0.052f * p, yaw = -2.0f;
        float X = L * (sin(a) - 1), Y = top + 17.7f * s + L * cos(a);
        PaintFigure.bend(0, 0, 0, a);
        figure(m, GAVEL, X * cos(yaw), Y, -X * sin(yaw), s, yaw, 0);
        if (e < 0.28f) return;
        for (int i = 0; i < 2; i++) ripple(m, 0, -0.9f + 0.5f * i, 0, 0, 1, 0, p * (1.9f - 0.45f * i), clamp(hit * 1.3f - i * 0.2f), i == 0 ? GOLD : PALE);
        cracks(m, 0, -0.96f, 0, 1.6f * p, hit * 2.5f, 1, left);
        chips(m, 0, -0.7f, 0, 1.6f * p, hit, 18, 2);
        m.light(0, -0.4f, 0, 1.1f * p, PALE, clamp(1 - hit * 3));
        if (hit < 1) hoop(m, 0, -0.75f, 0, 0, 1, 0, p * (0.5f + 1.3f * ease(hit)), 0.09f * p * (1 - hit), 0.12f * p * (1 - hit), 0, 28, GOLDD, SHINE, 1 - hit);
        sparks(m, 0, -0.4f, 0, 1.8f * p, hit, 18, 5, SHINE, GOLD);
    }

    /** Weight Volley's hit: a small weight is stamped down and a square seal prints round the foe. */
    private static void stampHit(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), left = 1 - smooth((e - 0.65f) / 0.35f), k = clamp(e / 0.25f), hit = clamp((e - 0.25f) / 0.6f);
        weight(m, 0, 0.5f + 1.4f * (1 - k * k), 0, 1.65f * p * left, 0.6f, 0);
        if (e < 0.25f) return;
        square(m, 0, -0.9f, 0, p * (0.6f + 0.85f * ease(hit * 2)), 0.08f * p, PI / 4, left);
        square(m, 0, -0.9f, 0, p * (0.6f + 0.55f * ease(hit * 2)), 0.05f * p, 0, left);
        for (int i = 0; i < 4; i++) { float a = i * PI / 2 + PI / 4; point3(m, cos(a) * p * 1.1f, -0.95f, sin(a) * p * 1.1f, cos(a) * 0.3f, 1.4f * p * ease(hit * 3) * left, sin(a) * 0.3f, 0.14f * p, 0.1f * p, 0.4f, 1, 4, 0.4f, GOLDD, SHINE, left); }
        chips(m, 0, -0.5f, 0, 1.3f * p, hit, 9, 8);
        m.light(0, 0.1f, 0, 1.2f * p, PALE, clamp(1 - hit * 2.5f));
    }

    /** Scale Regulate's hit: a balance appears over the foe, tips, and the weight of its side comes down on him. */
    private static void regulateHit(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), left = 1 - smooth((e - 0.7f) / 0.3f), k = clamp((e - 0.1f) / 0.24f), hit = clamp((e - 0.34f) / 0.55f);
        float up = ease(t / 3 + 0.3f), b = (1 - smooth((e - 0.55f) / 0.3f)) * up;
        float tip = 0.55f * ease(e / 0.18f);
        balance(m, 0, 4.2f, 0, 0.55f, -0.83f, 2.9f * b, 1.2f * b, -tip, false, b);
        float wy = e < 0.1f ? PANS[4] : mix(1.9f, -1.0f, k * k);
        weight(m, 0, wy, 0, 2.8f * (p / 1.8f) * up * left, 0.55f, 0);
        if (e < 0.34f) { if (k > 0) m.streak(STREAK, true, 0, wy + 1.2f, 0, 0, 1.8f * k, 0, 0.5f, alpha(PALE, 0.8f), alpha(GOLD, 0)); return; }
        cracks(m, 0, -0.96f, 0, 1.9f * (p / 1.8f), hit * 3, 9, left);
        square(m, 0, -0.9f, 0, 1.3f + 1.8f * ease(hit), 0.3f, 0.55f, 1 - hit);
        if (hit < 1) for (int i = 0; i < 4; i++) { float a = 0.55f + PI / 4 + i * PI / 2, q = 1.27f + 2.2f * ease(hit); m.streak(STREAK, true, cos(a) * q, -0.9f, sin(a) * q, 0, 3.2f * ease(hit * 3), 0, 0.22f, alpha(SHINE, 1 - hit), alpha(GOLD, 0)); }
        chips(m, 0, -0.7f, 0, 2.2f * (p / 1.8f), hit, 20, 6);
        for (int i = 0, n = m.some(8, 5); i < n; i++) { float a = i * TAU / n, q = 0.7f + 1.1f * ease(hit); FlowSoft.puff(m, cos(a) * q, -0.7f + 0.2f * hit, sin(a) * q, 0.45f * (1 - hit * 0.3f), 0xFF5A5060, 0xFFB8AEB0, 0.8f * (1 - hit), i, t); }
        m.light(0, -0.3f, 0, 1.8f, PALE, clamp(1 - hit * 3));
    }

    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        switch (spell) {
            case 0 -> gavelStrike(m, t, dur, p);
            case 4 -> guard(m, t, dur);
            case 8 -> mail(m, t, dur);
            case 5 -> stampHit(m, t, dur, p);
            case 10 -> regulateHit(m, t, dur, p);
            default -> { return false; }
        }
        return true;
    }

    // ------------------------------------------------------------------ on the ground
    /** Scale Field: a courtroom stands there: a checkered floor, the golden bar of the court round it, and every pulse the floor strikes upward in a wave. */
    private static void court(MagicMesh m, float t, float dur, float r) {
        float up = ease(t / 8), left = 1 - smooth((t - dur + 10) / 10), g = up * left;
        float beat = frac(t / 16f);                                          // it hurts every 16 ticks, from the start
        float side = r / 3.6f;
        for (int i = -4; i <= 4; i++) for (int k = -4; k <= 4; k++) {
            float x = i * side, z = k * side, d = (float) Math.sqrt(x * x + z * z); if (d > r - side * 0.45f) continue;
            float wave = clamp(1 - Math.abs(d - beat * r * 1.6f) / (side * 1.2f)) * (1 - beat * 0.5f), h = 0.05f + 0.45f * wave;
            float half = side * 0.48f * ease(t / 8 - d / r * 0.5f + 0.2f) * left;
            boolean white = ((i + k) & 1) == 0;
            box(m, x, h * 0.5f, z, half, 0, 0, 0, h * 0.5f, 0, 0, 0, half, white ? MARD : INKD, wave > 0.5f ? PALE : white ? MAR : INK, 1);
        }
        hoop(m, 0, 0.1f, 0, 0, 1, 0, r * ease(t / 8), 0.11f, 0.08f, 0, 36, GOLDD, SHINE, left);
        int n = 10;
        for (int i = 0; i < n; i++) {
            float a = TAU * i / n + 0.31f, b = TAU * (i + 1) / n + 0.31f, hi = 1.45f * ease((t - i) / 7) * left;
            if (hi < 0.05f) continue;
            PaintFigure.rest(); figure(m, COLUMN, cos(a) * r, 0, sin(a) * r, hi / 64, -a, 0);
            for (int k = 0; k <= 4; k++) { float f = k / 4f, c = mix(a, b, f); m.point(cos(c) * r, hi * (0.82f - 0.3f * sin(PI * f)), sin(c) * r, 0.1f, alpha(PALE, left * clamp((t - 8) / 4))); }
            m.ribbon(CHAIN, false, 7, 0);
        }
        float w = clamp(1 - beat * 3);
        for (int i = 0; i < 24 && w > 0; i++) { float a = i * 2.4f, q = r * (float) Math.sqrt((i + 0.5f) / 24);
            m.streak(STREAK, true, cos(a) * q, 0.3f, sin(a) * q, 0, 0.8f + 1.6f * (1 - w), 0, 0.14f, alpha(PALE, w * g), alpha(GOLD, 0)); }
    }

    /** Scale Domain: the High Court descends: the judge's bench slams down and marble columns burst from the ground all round. */
    private static void highCourt(MagicMesh m, float t, float dur, float r) {
        float e = clamp(t / dur), fall = clamp(e / 0.12f), hit = clamp((e - 0.12f) / 0.55f), left = 1 - smooth((e - 0.78f) / 0.22f);
        float y = 6.5f * (1 - fall * fall);
        PaintFigure.rest(); figure(m, BENCH, 0, y - 4f * (1 - left), 0, 0.085f * smooth(left * 2), -PI / 2, 0);
        if (e < 0.12f) {
            for (int s = -1; s <= 1; s += 2) m.streak(STREAK, true, 0, y + 3.6f, s * 2.1f, 0, 3f, 0, 0.5f, alpha(PALE, 0.8f), alpha(GOLD, 0));
            square(m, 0, 0.08f, 0, 2.8f, 0.09f, 0, 1);
            return;
        }
        cracks(m, 0, 0.04f, 0, r * 0.8f, hit * 2.5f, 12, left);
        for (int i = 0; i < 8; i++) {
            float a = TAU * i / 8 + PI / 8, q = r * 0.86f, k = ease((e - 0.12f - 0.015f * (i % 4)) / 0.14f);
            if (k <= 0) continue;
            float x = cos(a) * q, z = sin(a) * q;
            PaintFigure.rest(); figure(m, COLUMN, x, -4.8f * (1 - k) - 5f * (1 - left), z, 0.078f * smooth(left * 2), -a, 0);
            chips(m, x, 0.1f, z, 1.4f, hit * 1.4f, 7, i);
            m.streak(STREAK, true, x, 3.6f * k * left, z, 0, 2.2f * (1 - hit), 0, 0.3f, alpha(SHINE, left * (1 - hit)), alpha(GOLD, 0));
        }
        float o = ease(hit);
        hoop(m, 0, 0.25f + 0.5f * o, 0, 0, 1, 0, r * o, 0.24f * (1 - hit), 0.16f * (1 - hit), 0, 36, GOLDD, SHINE, 1 - hit);
        ripple(m, 0, 0.12f, 0, 0, 1, 0, r * 1.05f, clamp(hit * 1.3f - 0.2f), PALE);
        for (int i = 0, n = m.some(14, 7); i < n && hit < 1; i++) { float a = TAU * i / n, q = 1.6f + (r - 1.6f) * o; FlowSoft.puff(m, cos(a) * q, 0.35f, sin(a) * q, 0.55f, 0xFF605866, 0xFFC8C0C0, 0.75f * (1 - hit), i, t); }
        m.light(0, 1.2f, 0, 2.6f, PALE, clamp(1 - hit * 3));
    }

    /** Scale Guard: a small balance hangs like a halo over him, law seals circle at his waist and his ground is marked. */
    private static void guard(MagicMesh m, float t, float dur) {
        float up = ease(t / 10), left = 1 - smooth((t - dur + 12) / 12), g = up * left;
        float y = 1.75f + 0.06f * sin(t * 0.12f) + (1 - up) * 1.2f;
        balance(m, 0, y, 0, 0, 1, 1.25f * g, 0.48f * g, 0.13f * sin(t * 0.09f) + 0.5f * sin(t * 0.7f) * (1 - smooth(t / 24)), false, left);
        for (int i = 0; i < 3; i++) {
            float a = TAU * i / 3 + t * 0.07f, q = 0.4f + 0.85f * up, x = cos(a) * q, z = sin(a) * q, yy = -0.05f + 0.12f * sin(t * 0.14f + i * 2);
            profile(SHINE); turn(-0.05f, 0.001f, GOLDD, PALE); turn(-0.05f, 0.34f * g, GOLDD, PALE); turn(0, 0.40f * g, GOLD, SHINE); turn(0.05f, 0.34f * g, GOLDD, PALE); turn(0.05f, 0.001f, INKD, INK);
            lathe(m, x, yy, z, cos(a), 0, sin(a), 10, 0, left);
            float fx = x + cos(a) * 0.07f, fz = z + sin(a) * 0.07f, sx = -sin(a) * g, sz = cos(a) * g;                 // the little balance on each seal
            rod(m, fx - sx * 0.22f, yy + 0.08f * g, fz - sz * 0.22f, fx + sx * 0.22f, yy + 0.08f * g, fz + sz * 0.22f, 0.035f, left);
            rod(m, fx, yy - 0.2f * g, fz, fx, yy + 0.18f * g, fz, 0.035f, left);
        }
        square(m, 0, -0.95f, 0, 0.95f * g, 0.05f, t * 0.015f, g);
        square(m, 0, -0.95f, 0, 0.95f * g, 0.05f, t * 0.015f + PI / 4, g);
        float a = clamp(1 - t / 14);
        if (a > 0) { m.ring(0, 1.3f, alpha(GOLD, 0.7f * a)); m.ring(2.4f * ease(t / 8), 1.0f, alpha(PALE, 0)); m.turned(SOFT, true, 0, -1, 0, 0, 1, 0, 16, 1, 1, 0, 0, 0, EVEN); }
        for (int i = 0, n = m.some(8, 4); i < n; i++) { float f = frac(t * 0.025f + rnd(i, 21)), b = i * 2.4f; m.sprite(SPARK, true, cos(b) * 1.05f, -0.9f + 2.2f * f, sin(b) * 1.05f, 0.09f * sin(f * PI) * g, t * 0.1f, PALE); }
    }

    private static final float[] PATH = new float[3];

    /** The wyrm's way: one turn round the spot, rising, then out ahead. */
    private static void path(float s) {
        float turn = 4.6f;
        if (s < turn) { float a = -PI / 2 + s / 1.15f; PATH[0] = 1.15f * cos(a) - 1.15f * cos(-PI / 2 + turn / 1.15f); PATH[2] = 1.15f * sin(a); PATH[1] = -0.2f + s * 0.58f; }
        else { float a = -PI / 2 + turn / 1.15f, d = s - turn; PATH[0] = -sin(a) * d; PATH[2] = 1.15f * sin(a) + cos(a) * d * (float) Math.exp(-d * 0.5f); PATH[1] = -0.2f + turn * 0.58f - 0.22f * d * d / (1 + 0.25f * d); }
    }

    /** Scale Serpent: a wyrm of golden scales coils up out of a seal, rears and opens its jaws. */
    private static void serpent(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 7) / 7), grow = ease(t / 17), sh = 0.6f + 6.6f * grow;
        square(m, 0, 0.05f, 0, 1.7f * ease(t / 5) * left, 0.08f, t * 0.03f, left);
        square(m, 0, 0.05f, 0, 1.7f * ease(t / 5) * left, 0.08f, t * 0.03f + PI / 4, left);
        hoop(m, 0, 0.05f, 0, 0, 1, 0, 1.0f * ease(t / 5) * left, 0.07f, 0.05f, 0, 20, GOLDD, SHINE, left);
        for (int i = 12; i >= 1; i--) {
            float s = sh - i * 0.52f; if (s < 0) continue;
            path(s); float x = PATH[0], y = PATH[1], z = PATH[2]; path(s + 0.3f);
            float dx = PATH[0] - x, dy = PATH[1] - y, dz = PATH[2] - z, l = Math.max(1e-3f, (float) Math.sqrt(dx * dx + dy * dy + dz * dz));
            PaintFigure.rest(); figure(m, SEG, x, y + 0.04f * sin(t * 0.6f - i), z, 0.062f * (1 - i * 0.042f) * left * smooth(s * 1.6f), (float) Math.atan2(dx, dz), -(float) Math.asin(dy / l));
        }
        path(sh); float x = PATH[0], y = PATH[1], z = PATH[2];
        PaintFigure.rest(); PaintFigure.bend(1, 0.55f * smooth((t - 12) / 5) + 0.08f * sin(t * 0.8f), 0, 0);
        figure(m, HEAD, x + 0.35f, y, z, 0.066f * left * smooth(t / 3 + 0.3f), PI / 2 - 0.45f - 0.35f * (1 - grow), -0.1f);
        m.light(x + 1.3f, y, z, 0.7f, PALE, smooth((t - 14) / 3) * left);
        for (int i = 0, n = m.some(16, 8); i < n; i++) { float f = frac(t * 0.05f + rnd(i, 31)), a = i * 2.4f, q = 1.2f + 0.5f * rnd(i, 32);
            stone(m, cos(a) * q, 0.1f + 2.4f * f, sin(a) * q, 0.07f * sin(f * PI) * left, t * 0.4f + i, 0.6f, GOLDD, SHINE); }
    }

    /** Scale Shield: golden plates fly in from all round and lock into the kite shield of the law before him. */
    private static void shield(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 10) / 10), join = ease(t / 9), x = 1.9f, y = 1.15f;
        for (int i = 0, n = m.some(18, 10); i < n; i++) {
            float a = TAU * i / n, k = ease((t - (i % 3)) / 9), q = mix(2.6f, 0.75f, k), tx = x - 1.4f * (1 - k) * rnd(i, 3);
            if (k >= 1 && t > 11) continue;
            point3(m, tx, y + sin(a) * q * 1.15f + 0.3f, cos(a) * q, 0, -0.6f, 0, 0.24f, 0.1f, 0.35f, 0.3f, 4, a, GOLDD, SHINE, smooth(t / 2 + 0.4f));
        }
        float s = 0.038f * smooth((t - 7) / 4) * (1 + 0.14f * sin(clamp((t - 9) / 6) * PI)) * left;
        PaintFigure.rest(); figure(m, KITE, x, y, 0, s, PI / 2, 0);
        float w = clamp((t - 9) / 12);
        if (w > 0 && w < 1) {                                                // the ring of the shield's outline runs outward
            for (int k = 0; k < 2; k++) {
                float o = 1 + ease(w) * (0.9f + 0.4f * k);
                for (int i = 0; i <= 6; i++) { float px = i == 0 || i == 6 ? 0 : i == 1 || i == 5 ? (i == 1 ? 0.7f : -0.7f) : i == 2 || i == 4 ? (i == 2 ? 0.7f : -0.7f) : 0, py = i == 0 || i == 6 ? 0.95f : i == 1 || i == 5 ? 0.85f : i == 2 || i == 4 ? -0.1f : -1.05f; m.point(x + 0.1f, y + py * o, px * o, 0.09f * (1 - w), alpha(k == 0 ? SHINE : GOLD, 1 - w)); }
                m.ribbon(SOFT, false, 0, 0.5f);
            }
            sparks(m, x, y, 0, 1.9f, w, 16, 4, SHINE, GOLD);
        }
        square(m, x, 0.05f, 0, 0.7f * join * left, 0.05f, PI / 4, left);
    }

    /** Counterweight: a mail of golden scales closes round his body and four weights hang from it on chains, turning slowly. */
    private static void mail(MagicMesh m, float t, float dur) {
        float up = ease(t / 14), left = 1 - smooth((t - dur + 14) / 14);
        for (int row = 0; row < 3; row++) for (int i = 0; i < 12; i++) {
            float a = TAU * (i + row * 0.5f) / 12, k = ease((t - row * 2 - (i % 4)) / 10), q = mix(2.2f, 0.44f - 0.02f * row, k), y = 0.38f - row * 0.25f;
            if (k <= 0) continue;
            float glint = clamp(1 - Math.abs(frac(t / 40f) * 3 - row * 0.3f - 0.5f) * 3);
            point3(m, cos(a) * q, y + 0.12f, sin(a) * q, cos(a) * 0.07f, -0.38f, sin(a) * 0.07f, 0.19f * left, 0.12f * left, 0.3f, 0.55f, 4, a, blend((i + row) % 2 == 0 ? GOLDD : GOLD, PALE, glint), (i + row) % 2 == 0 ? GOLD : SHINE, smooth(k * 4));
        }
        hoop(m, 0, 0.53f, 0, 0, 1, 0, 0.47f * up, 0.05f * left, 0.05f * left, 0, 18, GOLDD, SHINE, left);
        hoop(m, 0, -0.34f, 0, 0, 1, 0, 0.45f * up, 0.05f * left, 0.05f * left, 0, 18, GOLDD, PALE, left);
        for (int i = 0; i < 4; i++) {
            float a = TAU * i / 4 + t * 0.045f + 0.4f, q = 0.5f + 0.85f * up, y = -0.82f + (1 - up) * 2.2f + 0.07f * sin(t * 0.17f + i * 1.6f);
            float x = cos(a) * q, z = sin(a) * q, h = 0.55f * left;
            weight(m, x, y, z, h, -a, 0);
            m.point(cos(a) * 0.46f, 0.5f, sin(a) * 0.46f, 0.085f * left, alpha(PALE, left)); m.point(mix(x, cos(a) * 0.46f, 0.45f), mix(y + h, 0.5f, 0.35f), mix(z, sin(a) * 0.46f, 0.45f), 0.085f * left, alpha(PALE, left)); m.point(x, y + h, z, 0.085f * left, alpha(PALE, left));
            m.ribbon(CHAIN, false, 6, 0);
        }
        float land = clamp((t - 12) / 10);
        if (land > 0 && land < 1) { square(m, 0, -0.95f, 0, 0.6f + 1.2f * ease(land), 0.07f, 0.4f, 1 - land); chips(m, 0, -0.9f, 0, 1.6f, land, 12, 3); }
    }

    /** Rebalance: a great balance over him, thrown far off true, snaps level; the wave goes out, the foulness is taken into one pan and life poured from the other. */
    private static void rebalance(MagicMesh m, float t, float dur, float r) {
        float e = clamp(t / dur), up = ease(t / 4 + 0.2f), left = 1 - smooth((e - 0.75f) / 0.25f), hit = clamp((t - 7) / 24f);
        float tip = t < 7 ? 0.65f * (1 - smooth((t - 2) / 5)) : 0.22f * sin((t - 7) * 0.9f) * (float) Math.exp(-(t - 7) * 0.25f);
        balance(m, 0, 4.4f, 0, 0, 1, 2.3f * up * left, 1.1f * up * left, tip, true, left);
        m.light(0, 4.4f, 0, 2.2f, SHINE, clamp(1 - Math.abs(t - 7) / 5f));
        for (int i = 0, n = m.some(12, 6); i < n; i++) {
            float f = clamp((t - 3 - i * 0.7f) / 12), g = clamp((t - 9 - i * 0.7f) / 12);
            if (f > 0 && f < 1) {                                            // every harmful thing is drawn up into the dark pan
                float a = i * 2.4f, x = mix(cos(a) * 0.6f, PANS[3], f * f), y = mix(0.3f + 1.4f * rnd(i, 2), PANS[4] + 0.2f, f), z = mix(sin(a) * 0.6f, PANS[5], f);
                m.sprite(SOFT, false, x, y, z, 0.3f, 0, alpha(VOIDD, 0.9f)); m.sprite(SPARK, true, x, y, z, 0.17f, t * 0.3f, VOIDG);
            }
            if (g > 0 && g < 1) {                                            // and life is poured from the other
                float a = i * 2.4f + g * 3, q = 0.55f * g, x = mix(PANS[0], cos(a) * q, g), y = mix(PANS[1], 0.3f + 1.2f * rnd(i, 5), g), z = mix(PANS[2], sin(a) * q, g);
                m.sprite(SOFT, false, x, y, z, 0.22f, 0, alpha(HEAL, 0.8f)); m.sprite(SPARK, true, x, y, z, 0.16f, -t * 0.3f, WHITE);
            }
        }
        if (hit <= 0 || hit >= 1) return;
        float o = ease(hit) * r;
        for (int i = 0; i <= 36; i++) { float a = TAU * i / 36; m.node(cos(a) * o, 0.05f, sin(a) * o, i / 6f, 1, alpha(GOLD, 1 - hit * hit)); m.node(cos(a) * o * 0.95f, 0.1f + 1.4f * (1 - hit), sin(a) * o * 0.95f, i / 6f, 0, alpha(PALE, 0)); }
        m.net(SOFT, false, 2);
        hoop(m, 0, 0.15f, 0, 0, 1, 0, o, 0.2f * (1 - hit), 0.12f * (1 - hit), 0, 36, GOLDD, SHINE, 1 - smooth((hit - 0.85f) / 0.15f));
        for (int i = 0; i < 10; i++) { float a = TAU * i / 10 + 0.2f, q = o * 0.93f; weight(m, cos(a) * q, 0.1f + 1.1f * sin(PI * hit), sin(a) * q, 0.75f * (1 - smooth((hit - 0.8f) / 0.2f)) * clear(m, cos(a) * q, 0.5f + 1.1f * sin(PI * hit), sin(a) * q), -a, hit * 5 + i); }
        cracks(m, 0, 0.03f, 0, r * 0.6f, hit * 2, 15, left);
    }

    /** Falling Weights: court weights of every size crash down all round him, each printing its square into the ground and flinging the dust outward. */
    private static void falling(MagicMesh m, float t, float dur, float r) {
        float e = clamp(t / dur), left = 1 - smooth((e - 0.78f) / 0.22f);
        for (int i = 0; i < 9; i++) {
            float a = TAU * i / 9 * 4 + 0.3f, q = r * (i % 3 == 0 ? 0.9f : i % 3 == 1 ? 0.7f : 0.52f), x = cos(a) * q, z = sin(a) * q;
            float at = 3 + (i % 5) * 0.9f, k = clamp((t - at + 4) / 4), hit = clamp((t - at) / 12f), h = (i % 3 == 0 ? 1.55f : i % 3 == 1 ? 1.1f : 0.8f);
            if (k <= 0) continue;
            float y = 6.5f * (1 - k * k), fly = smooth((t - dur + 9) / 8);
            weight(m, x * (1 + 0.12f * fly), y, z * (1 + 0.12f * fly), h * left * clear(m, x, y + 0.5f * h, z), -a + 0.3f, fly * 0.7f);
            if (k < 1) { m.streak(STREAK, true, x, y + h, z, 0, 2.2f, 0, 0.35f * clear(m, x, y + h, z), alpha(PALE, 0.9f), alpha(GOLD, 0)); square(m, x, 0.05f, z, 0.35f * h + 0.3f * (1 - k), 0.05f, a, k); continue; }
            square(m, x, 0.05f, z, h * (0.45f + 0.5f * ease(hit)), 0.08f, a, 1 - hit);
            cracks(m, x, 0.03f, z, h * 0.95f, hit * 3, i, left);
            chips(m, x, 0.15f, z, h * 1.1f, hit, 6, i + 3);
            if (hit < 1) for (int k2 = 0; k2 < 2; k2++) { float b = a + (k2 == 0 ? 0.5f : -0.5f), d = q + 0.5f + 1.5f * ease(hit); FlowSoft.puff(m, cos(b) * d, 0.3f, sin(b) * d, 0.45f, 0xFF665C58, 0xFFC4BAB0, 0.8f * (1 - hit), i * 2 + k2, t); }
        }
        float w = clamp((t - 3) / 14f);
        ripple(m, 0, 0.1f, 0, 0, 1, 0, r * 1.05f, w, PALE);
    }

    /** Scale Dominate: a great winged balance stands over the ground; every beat it presses its judgement down on all below. */
    private static void dominate(MagicMesh m, float t, float dur, float r) {
        float up = ease(t / 12), left = 1 - smooth((t - dur + 12) / 12), g = up * left;
        float beat = frac(t / 10f), tip = 0.17f * sin(t * PI / 20) * smooth((t - 10) / 8);
        float b = 0.76f * r, y = 0.8f * r + 1.4f + (1 - up) * 3;
        balance(m, 0, y, 0, 0, 1, b * g, 0.5f * r * g, tip, true, left);
        for (int s = 0; s < 2; s++) {
            float side = s == 0 ? -1 : 1, flap = 0.1f * sin(t * PI / 10) - 0.55f * (1 - ease((t - 4) / 10));
            PaintFigure.rest(); PaintFigure.bend(0, 0, 0, side < 0 ? -flap : flap);
            if (g > 0.05f) figure(m, WING, -0.3f, y + 0.9f, side * 0.45f, 0.105f * g, side < 0 ? PI / 2 : -PI / 2, 0);
        }
        hoop(m, -0.2f, y + 0.4f, 0, 1, 0, 0, 1.25f * g, 0.08f, 0.06f, t * 0.03f, 24, GOLDD, SHINE, left);
        for (int i = 0, n = m.some(12, 8); i < n; i++) { float a = TAU * i / n + t * 0.03f; point3(m, -0.2f, y + 0.4f + sin(a) * 1.4f * g, cos(a) * 1.4f * g, 0, sin(a) * 0.55f * g, cos(a) * 0.55f * g, 0.11f, 0.08f, 0.3f, 0.5f, 4, 0, GOLDD, SHINE, left); }
        if (t > 9) {
            for (int s = 0; s < 2; s++) {                                    // the light that falls from each pan
                float x = PANS[s * 3], py = PANS[s * 3 + 1], z = PANS[s * 3 + 2];
                m.ring(0.1f, 0.34f * b, alpha(PALE, 0.55f * (1 - beat) * left)); m.ring(py - 0.2f, 0.62f * b, alpha(GOLD, 0.15f * left));
                m.turned(SOFT, false, x, py - 0.2f, z, 0, -1, 0, 12, 1, 1, 0, 0, 0, EVEN);
                square(m, x, 0.07f, z, 0.25f * r + 0.3f * r * ease(beat), 0.08f, PI / 4, left * (1 - beat));
            }
            weight(m, PANS[0], PANS[1] - 0.04f, PANS[2], 0.3f * r * left, PI / 2, 0);
            float ox = PANS[3], oy = PANS[4], oz = PANS[5], sin = 0.1f * r * left;                // and the sins that lie in the other: dark shards
            for (int i = 0; i < 5; i++) { float a = i * 2.4f + 0.3f, d = i == 0 ? 0 : sin * 1.3f; point3(m, ox + cos(a) * d, oy - 0.05f, oz + sin(a) * d, cos(a) * d * 0.5f, sin * (i == 0 ? 3.4f : 1.9f), sin(a) * d * 0.5f, sin * 0.75f, sin * 0.5f, 0.4f, 1, 5, a, 0xFF10061A, 0xFF563080, left); }
            m.light(ox, oy + sin * 2, oz, 0.25f * r, VOIDG, 0.55f * left);
            ripple(m, 0, 0.1f, 0, 0, 1, 0, r, beat, PALE);
            for (int i = 0, n = m.some(14, 7); i < n; i++) { float a = i * 2.4f, q = r * (float) Math.sqrt((i + 0.5f) / n) * 0.95f; m.streak(STREAK, true, cos(a) * q, 0.1f + 3.2f * (1 - beat), sin(a) * q, 0, 1.1f, 0, 0.11f, alpha(PALE, 0.9f * (1 - beat) * left), alpha(GOLD, 0)); }
        }
        hoop(m, 0, 0.07f, 0, 0, 1, 0, r * ease(t / 10), 0.1f, 0.05f, t * 0.02f, 36, GOLDD, PALE, left);
        hoop(m, 0, 0.07f, 0, 0, 1, 0, 0.55f * r * ease(t / 10), 0.06f, 0.04f, -t * 0.03f, 28, GOLDD, GOLD, left);
        for (int i = 0; i < 4; i++) { float a = TAU * i / 4 + 0.7f, k = ease((t - i) / 8); weight(m, cos(a) * r * 0.93f, 0, sin(a) * r * 0.93f, 0.8f * k * left, -a, 0); }
        m.light(0, y, 0, 0.45f * r, PALE, 0.6f * g);
    }

    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        switch (spell) {
            case 2 -> court(m, t, dur, r);
            case 3 -> highCourt(m, t, dur, r);
            case 6 -> serpent(m, t, dur, r);
            case 7 -> shield(m, t, dur, r);
            case 9 -> rebalance(m, t, dur, r);
            case 12 -> falling(m, t, dur, r);
            case 14 -> dominate(m, t, dur, r);
            default -> { return false; }
        }
        return true;
    }
}
