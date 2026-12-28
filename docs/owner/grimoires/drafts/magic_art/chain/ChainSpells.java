package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;
import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Chain Magic, one drawing for every spell: heavy iron links that hang, snap taut and spark; the end of the chain says which spell it is. */
final class ChainSpells extends MagicArt {
    private static final String[] PAGES = {"chain_strike", "chain_whip", "scorpio_chain", "pitless_viper", "kunai_chains", "heavy_chain", "grapple_chain", "chain_aegis",
            "chain_armament", "chain_cage", "iron_chain_formation", "chain_reckoning", "chain_hook_throw", "chain_whirl", "chain_downpour"};
    private static final int DARK = 0xFF1B1E27, STEEL = 0xFF7C869C, PALE = 0xFFC9D2E4, WHITE = 0xFFFFFFFF, GLOW = 0xFFB4C8FF, IRON = 0xFF14161D, GREY = 0xFF5A6070,
            SMOKY = 0xFF8D93A3, HOT = 0xFFFFF1C8, SPARKS = 0xFFFFA040, VENOM = 0xFF6CD43A, VENOMD = 0xFF1C6A14, DRAIN = 0xFF5A9CFF, BLACK = 0xFF07080C;

    private static final int KIT = NAMES.length - 1;
    private static final PaintFigure SPEAR = new PaintFigure("chain_spear", KIT), ARROW = new PaintFigure("chain_arrow", KIT), KUNAI = new PaintFigure("chain_kunai", KIT),
            VIPER = new PaintFigure("chain_viper", KIT), STING = new PaintFigure("chain_sting", KIT), BALL = new PaintFigure("chain_ball", KIT), GRAPPLE = new PaintFigure("chain_grapple", KIT),
            HOOK = new PaintFigure("chain_hook", KIT), FIST = new PaintFigure("chain_fist", KIT);

    @Override String[] pages() { return PAGES; }

    // ------------------------------------------------------------------ shared pieces
    /** A figure at x y z with its front along d, rolled round it; {@code s} blocks a unit. */
    private static void fig(MagicMesh m, PaintFigure f, float x, float y, float z, float dx, float dy, float dz, float s, float roll, float left) {
        float l = len(dx, dy, dz);
        if (l < 1e-4f || left < 0.03f || s < 0.002f) return;
        PaintFigure.rest(); PaintFigure.bend(0, 0, 0, roll);
        f.draw(m, x, y, z, s, (float) Math.atan2(dx, dz), (float) -Math.asin(dy / l), -99, 99, 0.1f, alpha(WHITE, left));
    }

    /** Heavy iron through the first n points of X, Y, Z. */
    private static void iron(MagicMesh m, int n, float s, int most, float t, float hot, float left) {
        float run = frac(t * 0.07f), all = 0; for (int i = 1; i < n; i++) all += len(X[i] - X[i - 1], Y[i] - Y[i - 1], Z[i] - Z[i - 1]);
        most = m.some(most, most / 2);
        if (all < 0.05f || left < 0.03f) return;
        if (m.some(100, 20) < 45) { chain(m, n, s, most, DARK, STEEL, WHITE, run, hot, left); return; }
        s = Math.max(s, all / (0.215f * most));
        float pitch = 0.215f * s, need = pitch * 0.5f, walked = 0; int k = 0;
        for (int i = 1; i < n; i++) {
            float dx = X[i] - X[i - 1], dy = Y[i] - Y[i - 1], dz = Z[i] - Z[i - 1], l = len(dx, dy, dz); if (l < 1e-5f) continue;
            for (; walked + l >= need && k < most; need += pitch, k++) {      // bright ground steel and black iron turn about, every eleventh link a little rusted
                float f = (need - walked) / l; boolean rust = k % 11 == 5, edge = k % 2 == 1;
                link(m, X[i - 1] + dx * f, Y[i - 1] + dy * f, Z[i - 1] + dz * f, dx / l, dy / l, dz / l, edge, s,
                        rust ? 0xFF2A0F04 : edge ? 0xFF07080D : 0xFF343C50, rust ? 0xFF8A5A3C : edge ? 0xFF717D99 : 0xFFE4ECF8, WHITE, hot + 0.6f * clamp(1 - Math.abs(need / all - run) * 7), left);
            }
            walked += l;
        }
    }

    /** A chain from a to b that hangs {@code sag} blocks and snakes {@code wave} blocks. */
    private static void strand(MagicMesh m, float ax, float ay, float az, float bx, float by, float bz, float sag, float wave, float phase, float turns, float s, int most, float t, float hot, float left) {
        for (int i = 0; i <= 20; i++) {
            float f = i / 20f, e = sin(PI * f);
            X[i] = mix(ax, bx, f) + 0; Y[i] = mix(ay, by, f) - sag * e + wave * 0.6f * e * cos(f * turns + phase); Z[i] = mix(az, bz, f) + wave * e * sin(f * turns + phase);
        }
        iron(m, 21, s, most, t, hot, left);
    }

    /** A circle of chain round the axis n. */
    private static void loop(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float r, float turn, float s, int most, float t, float hot, float left) {
        if (r < 0.05f) return;
        axes(nx, ny, nz);
        for (int i = 0; i <= 24; i++) { float a = turn + TAU * i / 24, c = cos(a) * r, e = sin(a) * r; X[i] = x + F[3] * c + F[6] * e; Y[i] = y + F[4] * c + F[7] * e; Z[i] = z + F[5] * c + F[8] * e; }
        iron(m, 25, s, most, t, hot, left);
    }

    /** Iron on iron: a white spot, sparks and a hard ring. */
    private static void clank(MagicMesh m, float x, float y, float z, float r, float e, int salt) {
        if (e <= 0 || e >= 1) return;
        m.light(x, y, z, r * 0.45f * (1 - e), 0xFFFFE2B0, 1 - e);
        sparks(m, x, y, z, r, e, 16, salt, HOT, SPARKS);
    }

    /** Grey dust thrown out. */
    private static void dust(MagicMesh m, float x, float y, float z, float r, float e, int many, int salt) {
        if (e <= 0 || e >= 1) return;
        for (int i = 0, n = m.some(many, 3); i < n; i++) {
            float a = i * TAU / n + rnd(i, salt), d = r * (0.45f + 0.65f * rnd(i, salt + 1)) * ease(e);
            m.sprite(CLOUD, false, x + cos(a) * d, y + 0.2f + r * 0.35f * rnd(i, salt + 2) * ease(e), z + sin(a) * d, r * (0.12f + 0.2f * e), a + e, alpha(i % 2 == 0 ? SMOKY : GREY, 0.6f * (1 - e) * smooth(e * 8)));
        }
    }

    /** A shock along the ground: a dark ring under a pale one. */
    private static void shock(MagicMesh m, float x, float y, float z, float r, float e, int edge) {
        if (e <= 0 || e >= 1) return;
        float o = Math.max(0.05f, ease(e) * r), left = 1 - e * e;
        for (int k = 0; k < 2; k++) {
            for (int i = 0; i <= 28; i++) { float a = TAU * i / 28, q = o * (k == 0 ? 1 : 0.94f); m.point(x + cos(a) * q, y + 0.05f + 0.02f * k, z + sin(a) * q, (k == 0 ? 0.16f : 0.07f) * left + 0.02f, alpha(k == 0 ? BLACK : edge, left)); }
            m.ribbon(RIBBON, false, 0, 0.5f);
        }
    }

    /** Cracks that run out over the ground. */
    private static void cracks(MagicMesh m, float x, float y, float z, float r, int arms, int salt, float open, float left) {
        if (open <= 0 || left < 0.03f) return;
        for (int k = 0, n = m.some(arms, arms / 2 + 1); k < n; k++) {
            float a0 = k * TAU / n + rnd(k, salt) * 0.7f, len = r * (0.65f + 0.35f * rnd(k, salt + 1));
            for (int i = 0; i <= 5; i++) { float f = i / 5f * open, a = a0 + (i == 0 ? 0 : rnd(i + k * 7, salt + 2) - 0.5f) * 0.6f; m.point(x + cos(a) * len * f, y + 0.035f, z + sin(a) * len * f, 0.11f * (1 - 0.8f * i / 5f) + 0.015f, alpha(BLACK, left * 0.85f)); }
            m.ribbon(RIBBON, false, 0, 0.5f);
        }
    }

    /** Barbs standing off the chain that lies in X, Y, Z. */
    private static void barbs(MagicMesh m, int n, int every, float size, float left) {
        for (int i = every; i < n - 2; i += every) {
            float a = i * 2.4f, dx = X[i + 1] - X[i - 1], dy = Y[i + 1] - Y[i - 1], dz = Z[i + 1] - Z[i - 1], l = Math.max(1e-4f, len(dx, dy, dz));
            axes(dx / l, dy / l, dz / l);
            float ox = F[3] * cos(a) + F[6] * sin(a), oy = F[4] * cos(a) + F[7] * sin(a), oz = F[5] * cos(a) + F[8] * sin(a);
            point3(m, X[i], Y[i], Z[i], (ox - dx / l * 0.6f) * size, (oy - dy / l * 0.6f) * size, (oz - dz / l * 0.6f) * size, size * 0.2f, size * 0.12f, 0.25f, 0.5f, 4, 0, DARK, PALE, left);
        }
    }

    /** A wound tight coil of chain standing round y. */
    private static void coil(MagicMesh m, float y0, float y1, float r, float turns, float turn, float upTo, float s, int most, float t, float hot, float left) {
        if (upTo < 0.05f) return;
        for (int i = 0; i < 40; i++) { float f = upTo * i / 39f, a = turn + TAU * turns * f; X[i] = cos(a) * r; Y[i] = mix(y0, y1, f); Z[i] = sin(a) * r; }
        iron(m, 40, s, most, t, hot, left);
    }

    // ------------------------------------------------------------------ casts
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        switch (spell) {
            case 0 -> strike(m, t, dur, len);
            case 1 -> whip(m, t, dur, len);
            case 2 -> scorpio(m, t, dur, len);
            case 3 -> viper(m, t, dur, len);
            case 4 -> kunai(m, t, dur, len);
            case 5 -> heavy(m, t, dur, len);
            case 6 -> grapple(m, t, dur, len);
            case 10 -> binding(m, t, dur, len);
            case 11 -> run(m, t, dur, len);
            case 12 -> hookThrow(m, t, dur, len);
            default -> { return false; }
        }
        return true;
    }

    /** One great chain with a sharpened spear end that drives straight through, punching a ring into the air at every step. */
    private void strike(MagicMesh m, float t, float dur, float len) {
        float arrive = 0.58f * dur, go = clamp(t / arrive), left = 1 - smooth((t - dur * 0.82f) / (dur * 0.18f)), taut = smooth((t - arrive) / 4);
        if (left <= 0) return;
        float x = Math.max(1.6f, len * go), slack = (1 - taut) * (1 - 0.35f * go);
        for (int i = 0; i <= 28; i++) {
            float f = i / 28f, e = sin(PI * (float) Math.pow(f, 0.6)), in = 1 - smooth(f * 3);
            X[i] = 0.5f + (x - 0.5f) * f; Y[i] = -0.6f * in + 1.4f * e * sin(f * 9 - t * 0.9f) * slack; Z[i] = 1.2f * in + 2.6f * e * sin(f * 7 - t * 0.8f) * slack + 0.9f * sin(f * 12 - t * 2.4f) * taut * clamp(1 - (t - arrive) / 9) * e;
        }
        iron(m, 29, 4.2f, 34, t, 0.5f * clamp(1 - (t - arrive) / 5) * (t > arrive ? 1 : 0), left);
        fig(m, SPEAR, x - 0.6f, 0, 0, 1, 0, 0, 0.23f, 1.2f + t * 0.55f * (1 - taut), left);
        float flare = t / 11;                                                                             // the chain is loosed: iron blades fly out round the hand
        for (int i = 0; i < 9 && flare < 1; i++) {
            float a = i * TAU / 9, r = 0.8f + 1.5f * ease(flare), c = cos(a), q = sin(a);
            point3(m, 1.6f, q * r, c * r, 0.25f, q * 1.3f * (1 - flare * 0.5f), c * 1.3f * (1 - flare * 0.5f), 0.22f, 0.08f, 0.3f, 0.4f, 4, a, i % 3 == 0 ? 0xFF2A0F04 : DARK, i % 3 == 0 ? 0xFF8A5A3C : 0xFFE4ECF8, 1 - flare * flare);
        }
        clank(m, 1.8f, -0.1f, 0, 2.2f, t / 8, 3);
        ripple(m, 1.9f, 0, 0, 1, 0, 0, 2.6f, t / 12, GLOW);
        ripple(m, 2.6f, 0, 0, 1, 0, 0, 1.9f, (t - 3) / 14, PALE);
        ripple(m, 3.2f, 0, 0, 1, 0, 0, 2.6f, (t - arrive) / 8, GLOW);
        for (int k = 1; k <= 3; k++) {                                                                  // every step it breaks through the air: a ring of iron splinters
            float at = len * k / 3.6f, e = (t - at / len * arrive) / 11;
            if (e <= 0 || e >= 1) continue;
            ripple(m, at, 0, 0, 1, 0, 0, 2.2f, e, PALE);
            for (int i = 0, n = m.some(8, 4); i < n; i++) { float a = i * TAU / n + k, r = 0.4f + 1.9f * ease(e); point3(m, at - 0.2f, sin(a) * r, cos(a) * r, 0.5f, sin(a) * 0.45f, cos(a) * 0.45f, 0.14f, 0.05f, 0.3f, 0.5f, 3, i, DARK, PALE, (1 - e) * 1.5f); }
        }
        if (go < 1) for (int k = 0; k < 4; k++) { float a = k * PI / 2 + 0.6f; m.streak(SOFT, true, x - 4, sin(a) * 0.8f, cos(a) * 0.8f, 3.8f, 0, 0, 0.14f, alpha(GLOW, 0), alpha(GLOW, 0.6f * left)); }
        clank(m, len, 0, 0, 2.8f, (t - arrive) / 8, 11);
    }

    /** A barbed lash that sweeps the whole arc ahead, cracks at the end of the swing and drags back. */
    private void whip(MagicMesh m, float t, float dur, float len) {
        float left = 1 - smooth((t - dur * 0.8f) / (dur * 0.2f)), crack = 0.5f * dur, back = smooth((t - crack - 1) / (0.3f * dur)), reach = len * (1 - 0.4f * back);
        if (left <= 0) return;
        for (int i = 0; i <= 26; i++) {
            float f = i / 26f, s = ease((t - f * 0.2f * dur) / (crack - 0.2f * dur)), a = mix(-1.15f, 1.05f, s) - 0.35f * sin(PI * f) * (1 - s);
            float q = reach * f; X[i] = 0.7f + cos(a) * q * 0.92f; Z[i] = 0.55f * (1 - f) + sin(a) * q; Y[i] = Math.max(-1.3f, -0.55f * (1 - f) + 1.3f * sin(PI * f) * (1 - s * 0.6f) - 0.25f * sin(PI * f) * back - sin(a) * q * 0.45f);
        }
        float tx = X[26], ty = Y[26], tz = Z[26], dx = tx - X[24], dy = ty - Y[24], dz = tz - Z[24], l = Math.max(1e-4f, len(dx, dy, dz));
        iron(m, 27, 2.2f, 34, t, 0.5f * clamp(1 - (t - crack) / 4) * (t > crack ? 1 : 0), left);
        barbs(m, 27, 3, 0.55f, left);
        fig(m, ARROW, tx, ty, tz, dx / l, dy / l, dz / l, 0.085f, 1.57f, left);
        float fresh = left * clamp(1 - (t - crack) / (0.25f * dur));                                  // the air the lash has cut
        for (int k = 0; k < 3 && fresh > 0.03f; k++) {
            float q = len * (1.0f - 0.17f * k), head = mix(-1.15f, 1.05f, ease((t - 0.2f * dur) / (crack - 0.2f * dur)));
            for (int i = 0; i <= 18; i++) { float f = i / 18f, a = mix(-1.15f, head, f); m.point(0.7f + cos(a) * q * 0.92f, Math.max(-1.4f, -0.1f - 0.12f * k - sin(a) * q * 0.45f), sin(a) * q, (0.34f - 0.08f * k) * f + 0.01f, alpha(k == 0 ? PALE : k == 1 ? GLOW : GREY, fresh * f * (k == 0 ? 0.95f : 0.7f))); }
            m.ribbon(RIBBON, false, 0, 0.5f);
        }
        float cut = (t - crack + 3) / (0.5f * dur);                                                   // the slash left across the cone
        for (int k = 0; k < 3 && cut > 0 && cut < 1; k++) {
            float head = ease(cut * 2.5f), fade = left * (1 - cut * cut);
            for (int i = 0; i <= 18; i++) { float f = head * i / 18f, a = mix(-1.1f, 1.1f, f); m.point(0.7f + cos(a) * (len * 0.7f - 0.35f * k), mix(2.3f, -0.9f, f) + 0.7f * sin(PI * f) - 0.34f * k, sin(a) * (len * 0.7f - 0.35f * k), (k == 0 ? 0.14f : k == 1 ? 0.32f : 0.18f) * sin(PI * (0.1f + 0.85f * i / 18f)) + 0.01f, alpha(k == 0 ? WHITE : k == 1 ? GLOW : GREY, fade * (k == 0 ? 0.95f : 0.6f))); }
            m.ribbon(MOON, false, 0, 0.5f);
        }
        float e = (t - crack) / 7;
        if (e > 0 && e < 1) {                                                                         // the crack itself
            for (int k = 0; k < 8; k++) { float a = TAU * k / 8 + 0.3f, r = 2.2f * ease(e); float cx = 0.7f + cos(1.05f) * len * 0.92f, cz = sin(1.05f) * len; m.streak(SPARK, true, cx, -1.3f, cz, cos(a) * r * 0.5f, sin(a) * r, cos(a) * r * 0.7f, 0.16f * (1 - e), alpha(WHITE, 1 - e), alpha(GLOW, 0)); }
            clank(m, 0.7f + cos(1.05f) * len * 0.92f, -1.3f, sin(1.05f) * len, 2.8f, e, 21);
        }
    }

    /** A chain that rears up over the caster like a scorpion's tail, its barbed weight curled, and stabs down into the target; then hauls it in. */
    private void scorpio(MagicMesh m, float t, float dur, float len) {
        float hit = 6, coil = smooth(t / 2.5f), strike = smooth((t - 2.5f) / (hit - 2.5f)), haul = smooth((t - hit - 1) / (0.45f * dur)), left = 1 - smooth((t - dur * 0.82f) / (dur * 0.18f));
        if (left <= 0) return;
        float reach = Math.max(1.5f, len - 0.9f), tx = mix(mix(0.8f, 2.6f, coil), reach * (1 - 0.4f * haul), strike), ty = mix(2.9f * coil, 0.15f, strike), tz = mix(1.6f * coil, 0, strike);
        float ax = 0.6f, ay = -0.7f, az = 0.8f, bx = mix(ax, tx, 0.1f), by = 3.3f * coil * (1 - 0.25f * haul), bz = 2.6f * (1 - 0.7f * strike), cx = mix(ax, tx, 0.7f), cy = mix(4.3f * coil, 3.3f * (1 - 0.5f * haul), strike), cz = -1.4f * (1 - strike);
        for (int i = 0; i <= 28; i++) {
            float f = i / 28f, g = 1 - f, a = g * g * g, b = 3 * g * g * f, c = 3 * g * f * f, d = f * f * f;
            X[i] = a * ax + b * bx + c * cx + d * tx; Y[i] = a * ay + b * by + c * cy + d * ty; Z[i] = a * az + b * bz + c * cz + d * tz;
        }
        float dx = X[28] - X[26], dy = Y[28] - Y[26], dz = Z[28] - Z[26], l = Math.max(1e-4f, len(dx, dy, dz));
        iron(m, 29, 2.2f, 40, t, 0.5f * clamp(1 - (t - hit) / 5) * (t > hit ? 1 : 0), left);
        barbs(m, 29, 3, 0.7f, left);
        fig(m, STING, tx - dx / l * 0.7f, ty - dy / l * 0.7f, tz - dz / l * 0.7f, dx / l, dy / l, dz / l, 0.105f, 0, left);
        for (int i = 0, n = m.some(10, 5); i < n; i++) { float f = frac(t * 0.09f + rnd(i, 4)); m.sprite(SOFT, false, tx + (rnd(i, 5) - 0.3f) * 1.2f, ty - 0.4f - 1.6f * f, tz + (rnd(i, 6) - 0.5f) * 1.2f, 0.13f * (1 - f) + 0.03f, 0, alpha(VENOM, 0.9f * left * coil)); }
        float e = (t - hit) / 8;
        clank(m, reach, 0.1f, 0, 1.8f, e, 31);
        ripple(m, reach, 0, 0, 1, 0, 0, 1.7f, e, VENOM);
    }

    /** A serpent head forged of chain iron that rears out of the ground, gapes and strikes. */
    private void viper(MagicMesh m, float t, float dur, float len) {
        float rise = ease(t / 2.5f), lunge = smooth((t - 3) / 2.2f), left = 1 - smooth((t - dur * 0.75f) / (dur * 0.25f));
        if (left <= 0) return;
        float s = 0.12f, hx = mix(0.5f, Math.max(0.8f, len - 2.1f), lunge), hy = mix(mix(-1.6f, 1.25f, rise), 0.05f, lunge), hz = 0.45f * sin(t * 1.3f) * (1 - lunge);
        for (int i = 0; i <= 26; i++) {
            float f = i / 26f, e = sin(PI * f);
            X[i] = mix(-0.9f, hx - 0.15f, f * f) - 0.7f * e * (1 - lunge); Y[i] = mix(-2.0f, hy, smooth(f * 1.3f)) + 0.55f * e * sin(f * 6 + 1) * (1 - 0.5f * lunge); Z[i] = hz * f + 0.8f * e * sin(f * 8 - t * 0.9f) * (1 - 0.6f * lunge);
        }
        iron(m, 27, 2.1f, 24, t, 0, left);
        float gape = t < 5 ? 0.75f * smooth(t / 3) : 0.75f * (1 - smooth((t - 5) / 1.2f)) + 0.12f, dy = mix(-0.15f, -hy / Math.max(1.5f, len - hx), lunge);
        float l = len(1, dy, 0);
        if (left > 0.03f) {
            PaintFigure.rest(); PaintFigure.bend(0, -0.25f * gape, 0, 0); PaintFigure.bend(1, gape * 1.1f, 0, 0);
            VIPER.draw(m, hx, hy, hz, s, PI / 2, (float) -Math.asin(dy / l), -99, 99, 0.1f, alpha(WHITE, left));
            for (int k = -1; k <= 1; k += 2) m.sprite(SPARK, true, hx + 7.6f * s, hy + 2.6f * s, hz + k * 5.3f * s, 0.34f, 0.8f, alpha(0xFFFF5030, left));
        }
        for (int i = 0, n = m.some(8, 4); i < n; i++) { float f = frac(t * 0.11f + rnd(i, 9)); m.sprite(SOFT, false, hx + 1.2f + rnd(i, 10) * 0.6f, hy - 0.3f - 1.2f * f, hz + (rnd(i, 11) - 0.5f) * 0.6f, 0.1f * (1 - f) + 0.03f, 0, alpha(VENOM, 0.9f * left * rise)); }
        float e = (t - 5) / 6;
        if (e > 0 && e < 1) { sparks(m, len, 0, 0, 1.4f, e, 10, 41, 0xFFE8FFC0, VENOMD); ripple(m, len - 0.3f, 0, 0, 1, 0, 0, 1.3f, e, VENOM); }
        dust(m, -0.9f, -2.0f, 0, 1.1f, t / 10, 5, 51);
    }

    /** Five kunai on five chains: they fan out wide like an opened hand and each comes down on its own spot. */
    private void kunai(MagicMesh m, float t, float dur, float len) {
        float arrive = 0.56f * dur, left = 1 - smooth((t - dur * 0.8f) / (dur * 0.2f));
        if (left <= 0) return;
        float wide = Math.min(1, len / 9);
        for (int k = 0; k < 5; k++) {
            float a = (k - 2) * 0.72f, side = sin(a), up = cos(a) - 0.25f, go = clamp((t - 0.5f * Math.abs(k - 2)) / (arrive - 1));
            if (go <= 0.02f) continue;
            float g = go * (1.35f - 0.35f * go), ez = (k - 2) * 1.25f * wide, ey = (k % 2 == 0 ? 0.35f : -0.25f) * wide, taut = smooth((t - arrive) / 4);
            for (int i = 0; i <= 18; i++) {
                float f = g * i / 18f, e = sin(PI * (float) Math.pow(f, 0.75)) * (1 - 0.25f * taut);
                X[i] = 0.6f + (len - 1.3f) * f; Y[i] = -0.45f * (1 - f) + ey * f + (up * 3.0f - 0.2f) * e * wide + 0.12f * sin(f * 11 - t * 1.4f + k) * (1 - taut); Z[i] = 0.55f * side * (1 - f) + ez * f + side * 3.5f * e * wide;
            }
            float tx = X[18], ty = Y[18], tz = Z[18], dx = tx - X[16], dy = ty - Y[16], dz = tz - Z[16], l = Math.max(1e-4f, len(dx, dy, dz));
            iron(m, 19, 1.35f, 18, t, 0, left);
            fig(m, KUNAI, tx - dx / l * 0.2f, ty - dy / l * 0.2f, tz - dz / l * 0.2f, dx / l, dy / l, dz / l, 0.11f, 1.57f + (k - 2) * 0.4f, left);
            if (go < 1) m.streak(SOFT, true, tx - dx / l * 1.8f, ty - dy / l * 1.8f, tz - dz / l * 1.8f, dx / l * 1.8f, dy / l * 1.8f, dz / l * 1.8f, 0.16f, alpha(GLOW, 0), alpha(GLOW, 0.5f));
            clank(m, tx + dx / l * 1.2f, ty + dy / l * 1.2f, tz + dz / l * 1.2f, 1.1f, (t - arrive - 1) / 7, 61 + k);
        }
        ripple(m, 1.9f, 0, 0, 1, 0, 0, 1.7f, t / 8, GLOW);
    }

    /** The iron ball is whirled once over the head and let go: it drops on the aimed spot with its chain behind it. */
    private void heavy(MagicMesh m, float t, float dur, float len) {
        float lands = 0.66f * dur, wind = 0.3f * lands, left = 1 - smooth((t - dur * 0.84f) / (dur * 0.16f));
        if (left <= 0) return;
        float x, y, z;
        if (t < wind) { float a = -2.4f + 4.0f * t / wind; x = cos(a) * 1.6f - 0.2f; y = 2.3f + 0.6f * t / wind; z = sin(a) * 2.0f; }
        else { float f = clamp((t - wind) / (lands - wind)), a = 1.6f, sx = cos(a) * 1.6f - 0.2f, sz = sin(a) * 2.0f; x = mix(sx, len, f); y = mix(2.9f, 0.3f, f * f) + 2.2f * sin(PI * f) * (1 - 0.4f * f); z = mix(sz, 0, ease(f)); }
        float sag = t < wind ? 0.5f : 0.3f * sin(PI * clamp((t - wind) / (lands - wind)));
        strand(m, 0.55f, -0.65f, 0.8f, x, y, z, sag, 0.25f * (1 - clamp(t / lands)), t * 0.6f, 8, 2.8f, 32, t, 0, left);
        float dx = x - 0.5f, dy = y + 0.6f, dz = z - 0.8f, l = Math.max(1e-4f, len(dx, dy, dz)), grow = 0.55f + 0.45f * smooth(t / wind);
        fig(m, BALL, x, y, z, dx / l, dy / l, dz / l, 0.085f * grow, t * 0.5f, left);
        if (t > wind && t < lands + 1) for (int k = -1; k <= 1; k++) m.streak(SOFT, false, x - dx / l * 3.4f, y - dy / l * 3.4f + k * 0.6f, z - dz / l * 3.4f + k * 0.7f, dx / l * 2.6f, dy / l * 2.6f, dz / l * 2.6f, 0.16f, alpha(SMOKY, 0), alpha(WHITE, 0.55f));
        ripple(m, 1.8f, 1.8f, 0, 0, 1, 0, 2.4f, t / 6, PALE);
        float e = (t - lands) / 4;
        clank(m, len, 0.3f, 0, 3.0f, e, 71);
    }

    /** A clawed hook fired on a coil of chain: the coil pays out, the claws bite and the chain snaps taut and pulls. */
    private void grapple(MagicMesh m, float t, float dur, float len) {
        float bite = 5, go = clamp(t / bite), left = 1 - smooth((t - dur * 0.78f) / (dur * 0.22f)), taut = smooth((t - bite) / 2), h = t - bite;
        if (left <= 0) return;
        float x = Math.max(1.8f, (len - 1.2f) * ease(go));
        for (int i = 0; i < 40; i++) {
            float f = i / 39f, a = TAU * 3.5f * f + t * 0.9f, r = 1.45f * (1 - 0.7f * taut) * smooth(f * 5) * (1 - 0.7f * f) + (h > 0 ? 0.11f * sin(f * 40 - t * 4) * sin(PI * f) * clamp(1 - h / 7) : 0);
            X[i] = 0.5f + (x - 0.5f) * f; Y[i] = -0.6f * (1 - smooth(f * 3)) + sin(a) * r; Z[i] = 0.7f * (1 - smooth(f * 3)) + cos(a) * r;
        }
        iron(m, 40, 2.0f, 40, t, h > 0 ? 0.45f * clamp(1 - h / 5) : 0, left);
        float reel = smooth((t - 3) / 3);                                                                 // the winch of chain that hauls him after it
        loop(m, 1.9f, -0.1f, 0, 1, 0, 0, 1.55f * reel, -t * 0.7f, 2.0f, 26, t, 0.25f, left * reel);
        for (int k = 0; k < 4 && reel > 0.1f; k++) { float a = -t * 0.7f + k * PI / 2; point3(m, 1.9f, -0.1f + sin(a) * 1.55f * reel, cos(a) * 1.55f * reel, 0, sin(a) * 0.55f, cos(a) * 0.55f, 0.16f, 0.14f, 0.3f, 0.6f, 4, 0, DARK, PALE, left); }
        fig(m, GRAPPLE, x - 0.3f, 0, 0, 1, 0, 0, 0.16f, t * 0.9f * (1 - taut) + 0.5f, left);
        ripple(m, 1.8f, 0, 0, 1, 0, 0, 1.8f, t / 7, PALE);
        clank(m, len, 0, 0, 2.4f, h / 7, 81);
        if (h > 0) for (int i = 0, n = m.some(10, 5); i < n; i++) { float f = 1 - frac(h * 0.16f + rnd(i, 12)), a = rnd(i, 13) * TAU, q = 0.45f + 0.7f * rnd(i, 14); m.streak(SPARK, true, 1.5f + (len - 2) * f, sin(a) * q, cos(a) * q, -1.4f, 0, 0, 0.07f, alpha(WHITE, 0.9f * left), alpha(GLOW, 0)); }
    }

    /** Two chains braided round each other drive out, their arrow ends seeking the torso. */
    private void binding(MagicMesh m, float t, float dur, float len) {
        float arrive = 0.55f * dur, go = clamp(t / arrive), left = 1 - smooth((t - dur * 0.8f) / (dur * 0.2f)), taut = smooth((t - arrive) / 4);
        if (left <= 0) return;
        float x = Math.max(1.8f, (len - 0.6f) * go * (1.3f - 0.3f * go));
        for (int k = 0; k < 2; k++) {
            for (int i = 0; i <= 30; i++) {
                float f = i / 30f, a = k * PI + f * 9 - t * 0.55f, r = 1.3f * smooth(f * 4) * (1 - 0.8f * f * f) * (1 - 0.7f * taut) + 0.12f;
                X[i] = 0.6f + (x - 0.6f) * f; Y[i] = sin(a) * r - 0.5f * (1 - smooth(f * 3)); Z[i] = cos(a) * r + (k == 0 ? 0.6f : -0.6f) * (1 - smooth(f * 3));
            }
            float tx = X[30], ty = Y[30], tz = Z[30], dx = tx - X[28], dy = ty - Y[28], dz = tz - Z[28], l = Math.max(1e-4f, len(dx, dy, dz));
            iron(m, 31, 1.9f, 30, t, 0.4f * taut * clamp(1 - (t - arrive) / 8), left);
            fig(m, ARROW, tx, ty, tz, dx / l, dy / l, dz / l, 0.085f, k * 1.57f, left);
        }
        ripple(m, 1.9f, 0, 0, 1, 0, 0, 1.6f, t / 8, GLOW);
    }

    /** A chain that runs right through a foe and out behind it, while what it takes flows back along the links. */
    private void run(MagicMesh m, float t, float dur, float len) {
        float arrive = 0.4f * dur, go = ease(t / arrive), left = 1 - smooth((t - dur * 0.75f) / (dur * 0.25f));
        if (left <= 0) return;
        float x = Math.max(1.6f, (len + 1.8f) * go);
        strand(m, 0.6f, -0.55f, 0.6f, x, 0, 0, -2.6f * (1 - 0.4f * smooth((t - arrive) / 4)), 1.5f * (1 - 0.5f * smooth((t - arrive) / 4)), t * 0.7f, 9, 3.4f, 26, t, 0, left);
        fig(m, ARROW, x - 0.2f, 0, 0, 1, 0, 0, 0.09f, 1.57f, left);
        if (t > arrive) for (int i = 0, n = m.some(14, 7); i < n; i++) {
            float f = 1 - frac((t - arrive) * 0.07f + i / 14f), a = i * 2.4f;
            m.sprite(SOFT, false, 0.6f + (len - 0.6f) * f, sin(PI * f) * 1.1f * 0 + sin(a) * 0.3f, 0.6f * (1 - f) + cos(a) * 0.3f, 0.2f, 0, alpha(DRAIN, 0.9f * left));
            m.sprite(SPARK, true, 0.6f + (len - 0.6f) * f, sin(a) * 0.3f, 0.6f * (1 - f) + cos(a) * 0.3f, 0.18f, a, alpha(WHITE, 0.8f * left));
        }
        clank(m, len, 0, 0, 1.6f, (t - arrive) / 8, 91);
        ripple(m, 1.9f, 0, 0, 1, 0, 0, 1.4f, t / 8, DRAIN);
    }

    /** One great hook, swung round and round as it flies, its chain winding after it. */
    private void hookThrow(MagicMesh m, float t, float dur, float len) {
        float left = 1 - smooth((t - dur * 0.85f) / (dur * 0.15f)), x = Math.max(1.8f, len * clamp(t / dur));
        if (left <= 0) return;
        float a = t * 0.95f - 1.2f, r = 2.2f * (0.6f + 0.4f * clamp(1 - (x - 10) / 20));
        for (int i = 0; i < 36; i++) {
            float f = i / 35f, b = a - (1 - f) * 7.5f, q = r * smooth(f * 1.6f) * (0.4f + 0.6f * f);
            X[i] = mix(0.5f, x - 0.5f, f); Y[i] = sin(b) * q - 0.55f * (1 - smooth(f * 3)); Z[i] = cos(b) * q + 0.7f * (1 - smooth(f * 3)) + 2.4f * sin(PI * f) * (1 - f);
        }
        float tx = X[35], ty = Y[35], tz = Z[35];
        iron(m, 36, 3.6f, 34, t, 0, left);
        fig(m, HOOK, tx - 0.4f, ty, tz, 0.55f, cos(a), -sin(a), 0.24f, PI / 2, left);
        for (int k = 0; k < 2; k++) {                                                                    // the wheel the hook cuts
            for (int i = 0; i <= 14; i++) { float f = i / 14f, b = a - 3.2f * (1 - f) + k * 0.25f; m.point(tx - 0.3f - 1.6f * (1 - f), sin(b) * (r + 0.5f + 0.5f * k), cos(b) * (r + 0.5f + 0.5f * k), (0.55f - 0.2f * k) * f + 0.01f, alpha(k == 0 ? WHITE : 0xFF8A5A3C, 0.9f * f * left)); }
            m.ribbon(RIBBON, false, 0, 0.5f);
        }
        ripple(m, 1.8f, 0, 0, 1, 0, 0, 2.4f, t / 8, PALE);
        clank(m, 1.8f, -0.1f, 0, 2.0f, t / 8, 93);
    }

    // ------------------------------------------------------------------ on the ground
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        switch (spell) {
            case 5 -> crush(m, t, dur, r);
            case 7 -> aegis(m, t, dur, r);
            case 8 -> armament(m, t, dur);
            case 9 -> cage(m, t, dur, r);
            case 10 -> formation(m, t, dur, r);
            case 11 -> reckoning(m, t, dur, r);
            case 13 -> whirl(m, t, dur, r);
            case 14 -> downpour(m, t, dur, r);
            default -> { return false; }
        }
        return true;
    }

    /** Where the ball comes down: it sits in its crater, the ground heaves up all round and the slack chain piles after it. */
    private void crush(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur * 0.75f) / (dur * 0.25f)), in = clamp(t / 2);
        if (left <= 0) return;
        float squash = 0.25f * sin(PI * clamp((t - 2) / 5)), y = mix(3.6f, 1.0f, in * in) - squash, s = Math.min(3.6f, r) / 3.5f * 0.14f;
        m.sign(SOFT, false, 0, 0.02f, 0, 0, 1, 0, r * 0.95f, 0, alpha(BLACK, 0.7f * left));
        fig(m, BALL, 0, y, 0, 0.35f, -0.85f, 0.3f, s, 0.7f, left);
        for (int i = 0; i <= 20; i++) {                                                               // the chain falls slack behind it
            float f = i / 20f, fall = smooth((t - 3 - f * 6) / 8);
            X[i] = -0.6f - f * r * 0.85f; Y[i] = mix(y + 1.1f + 4.2f * f - 2.6f * f * f, 0.12f + (i < 3 ? 0.9f - 0.3f * i : 0), fall); Z[i] = -0.25f - 0.5f * f + sin(f * 11) * 0.7f * fall * f;
        }
        iron(m, 21, 2.8f, 22, t, 0, left);
        cracks(m, 0, 0, 0, r, 11, 101, ease((t - 2) / 4), left);
        float teeth = ease((t - 2) / 3) * (1 - smooth((t - dur * 0.6f) / (dur * 0.3f)));
        for (int k = 0; k < 9 && teeth > 0.05f; k++) {
            float a = k * TAU / 9 + 0.25f, cx = cos(a), cz = sin(a), high = (1.9f + 1.8f * rnd(k, 112)) * teeth;
            point3(m, cx * r * 0.74f, -0.15f, cz * r * 0.74f, cx * 0.5f * high, high, cz * 0.5f * high, 0.34f, 0.42f, 0.2f, 0.8f, 4, a, 0xFF2E2A26, 0xFFA49884, left);
        }
        shock(m, 0, 0.02f, 0, r * 1.05f, (t - 2) / 10, PALE);
        shock(m, 0, 0.02f, 0, r * 0.7f, (t - 4) / 12, SMOKY);
        for (int k = 0, n = m.some(14, 8); k < n; k++) {                                              // slabs of ground torn up and thrown
            float a = k * TAU / n + rnd(k, 103) * 0.3f, q = r * (k % 2 == 0 ? 0.82f : 0.55f), e = clamp((t - 2) / 12), hop = sin(PI * e) * (1.2f + 3.0f * rnd(k, 104));
            rock(m, cos(a) * q * (0.6f + 0.4f * ease(e)), 0.15f + hop * (k % 2), sin(a) * q * (0.6f + 0.4f * ease(e)), (0.32f + 0.3f * rnd(k, 105)) * smooth((t - 2) / 2) * left, a + t * 0.2f * (1 - e), 0xFF34302A, 0xFF9C9280);
        }
        dust(m, 0, 0, 0, r, (t - 2) / (dur - 4), 14, 107);
        float up = (t - 2) / 16;
        for (int i = 0, n = m.some(9, 4); i < n && up > 0 && up < 1; i++) { float a = i * 2.4f, q = 0.5f + 0.9f * rnd(i, 108); m.sprite(CLOUD, false, cos(a) * q * (1 + up), 0.6f + 3.4f * ease(up) * rnd(i, 111), sin(a) * q * (1 + up), 0.6f + 0.7f * up, a, alpha(i % 2 == 0 ? 0xFF8A7C66 : GREY, 0.7f * (1 - up))); }
        clank(m, 0, 0.5f, 0, r * 0.95f, (t - 2) / 8, 109);
        float e = (t - 2) / 6;                                                                        // the weight of it: a column driven down
        for (int k = 0; k < 6 && e > 0 && e < 1; k++) { float a = k * TAU / 6 + 0.5f; m.streak(SOFT, false, cos(a) * 2.1f, 5 - 2.6f * ease(e), sin(a) * 2.1f, 0, -2.2f, 0, 0.13f, alpha(SMOKY, 0), alpha(WHITE, 0.8f * (1 - e))); }
    }

    /** A living ring of iron: two chains circle fast with blades at their heads, a third tumbles round them, and whips lash outward twice a second. */
    private void aegis(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 8) / 8), open = ease(t / 9), q = Math.max(0.3f, r * open);
        if (left <= 0) return;
        for (int k = 0; k < 2; k++) {                                                                 // two chains, each a little over half a turn
            float way = 1, turn = t * 0.2f * way + k * PI, y = 0.55f + 0.18f * sin(t * 0.11f + k * 2);
            for (int i = 0; i <= 26; i++) { float f = i / 26f, a = turn - 2.5f * (1 - f), w = q * (0.94f + 0.06f * sin(f * 9 + t * 0.4f)); X[i] = cos(a) * w; Y[i] = y + 0.12f * sin(f * 8 - t * 0.5f); Z[i] = sin(a) * w; }
            float tx = X[26], ty = Y[26], tz = Z[26];
            iron(m, 27, 1.6f, 26, t, 0, left);
            fig(m, KUNAI, tx, ty, tz, -sin(turn), 0, cos(turn), 0.075f, 0, left);
            for (int i = 0; i <= 12; i++) { float f = i / 12f, a = turn - 1.9f * (1 - f) - 2.2f * 0; m.point(cos(a) * q * 1.07f, y, sin(a) * q * 1.07f, 0.22f * f + 0.01f, alpha(PALE, 0.55f * f * left)); }
            m.ribbon(RIBBON, false, 0, 0.5f);
        }
        float tilt = 0.3f, turn = t * -0.09f;                                                        // the high ring, tumbling
        loop(m, 0, 1.1f, 0, sin(turn) * tilt, 1, cos(turn) * tilt, q * 0.6f, -t * 0.12f, 1.3f, 36, t, 0, left);
        float beat = frac(t / 10f), out = sin(PI * clamp(beat * 1.8f));
        for (int k = 0; k < 3 && out > 0.05f && t > 6; k++) {
            float a = (int) (t / 10) * 2.4f + k * TAU / 3, cx = cos(a), cz = sin(a), reach = mix(q * 0.45f, q * 1.12f, out);
            for (int i = 0; i <= 8; i++) { float f = i / 8f, d = mix(q * 0.4f, reach, f), w = 0.4f * sin(f * 5 - t) * (1 - out); X[i] = cx * d - cz * w; Y[i] = 0.55f + 0.5f * sin(PI * f) * (1 - out); Z[i] = cz * d + cx * w; }
            iron(m, 9, 2.0f, 7, t, 0.3f, left * clamp(out * 2));
            fig(m, ARROW, cx * reach, 0.55f, cz * reach, cx, 0, cz, 0.07f, 1.57f, left * clamp(out * 2));
            clank(m, cx * (reach + 0.9f), 0.55f, cz * (reach + 0.9f), 0.9f, (beat - 0.25f) * 2.6f, 111 + k);
        }
        for (int i = 0; i <= 30; i++) { float a = TAU * i / 30; m.point(cos(a) * q, 0.04f, sin(a) * q, 0.09f, alpha(BLACK, 0.55f * left)); }
        m.ribbon(RIBBON, false, 0, 0.5f);
    }

    /** Chain winds down both arms to two weighted iron fists that hang heavy at the sides. */
    private void armament(MagicMesh m, float t, float dur) {
        float left = 1 - smooth((t - dur + 12) / 12), in = ease(t / 10);
        if (left <= 0) return;
        float turn = t * 0.035f, punch = frac(t / 36f);
        for (int k = 0; k < 2; k++) {
            float a = turn + k * PI + PI / 2, cx = cos(a), cz = sin(a), swing = 0.16f * sin(t * 0.13f + k * PI), fx = cx * 0.95f, fz = cz * 0.95f, fy = mix(2.4f, 0.6f, in) + swing * 0.4f;
            for (int i = 0; i < 30; i++) {                                                            // from the shoulder, wound round the arm
                float f = i / 29f, b = f * 13 + t * 0.12f, w = 0.34f * (1 - 0.2f * f);
                float px = mix(cx * 0.45f, fx, f), pz = mix(cz * 0.45f, fz, f), py = mix(1.3f, fy + 0.45f, f) - 0.12f * sin(PI * f);
                X[i] = px - cos(b) * w * cz * in; Y[i] = py + sin(b) * w * in; Z[i] = pz + cos(b) * w * cx * in;
            }
            iron(m, 30, 1.7f, 22, t, 0, left * smooth(t / 4));
            fig(m, FIST, fx, fy, fz, cx * 0.35f, -0.94f, cz * 0.35f, 0.05f, k * PI, left);
            clank(m, fx, fy - 0.3f, fz, 1.0f, (t - 9) / 8, 121 + k);
        }
        shock(m, 0, 0, 0, 2.3f, (t - 9) / 12, PALE);
        cracks(m, 0, 0, 0, 1.8f, 7, 123, ease((t - 9) / 4), left * (1 - smooth((t - 40) / 20)));
        ripple(m, 0, 0.05f, 0, 0, 1, 0, 1.3f, punch * 1.6f, GLOW);
    }

    /** The ground splits, iron bars of chain shoot up all round and hook into a ring overhead: a cage. */
    private void cage(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 10) / 10), top = Math.min(0.85f * r + 0.4f, 4.6f);
        if (left <= 0) return;
        m.sign(SOFT, false, 0, 0.02f, 0, 0, 1, 0, r * 1.2f, 0, alpha(BLACK, 0.45f * smooth(t / 6) * left));
        cracks(m, 0, 0, 0, r * 0.9f, 8, 131, ease(t / 5), left);
        int bars = 8;
        for (int c = 0; c < bars; c++) {
            float a = TAU * c / bars + 0.2f, go = ease((t - 1 - c * 0.4f) / 7), lock = t - 8 - c * 0.4f, cx = cos(a), cz = sin(a);
            if (go < 0.04f) continue;
            for (int i = 0; i <= 14; i++) {
                float f = go * i / 14f, q = f < 0.55f ? r : r * mix(1, 0.14f, sin((f - 0.55f) / 0.45f * PI / 2) * sin((f - 0.55f) / 0.45f * PI / 2)), y = top * (f < 0.55f ? f / 0.55f * 0.75f : mix(0.75f, 1.08f, sin((f - 0.55f) / 0.45f * PI / 2))), w = lock < 0 ? 0.3f * sin(f * 9 - t) * f : 0;
                X[i] = cx * q - cz * w; Y[i] = y; Z[i] = cz * q + cx * w;
            }
            float hx = X[14], hy = Y[14], hz = Z[14], dx = hx - X[12], dy = hy - Y[12], dz = hz - Z[12], l = Math.max(1e-4f, len(dx, dy, dz));
            iron(m, 15, 2.8f, 11, t + c * 3, lock > 0 ? 0.55f * clamp(1 - lock / 6) : 0, left);
            if (go < 0.98f) point3(m, hx, hy, hz, dx / l * 0.9f, dy / l * 0.9f, dz / l * 0.9f, 0.2f, 0.05f, 0.3f, 0.4f, 4, 0, DARK, PALE, left);
            point3(m, cx * r, -0.1f, cz * r, cx * 0.25f, 0.95f * smooth(t / 4), cz * 0.25f, 0.24f, 0.2f, 0.25f, 1, 4, a, IRON, STEEL, left);   // the iron root
            dust(m, cx * r, 0, cz * r, 0.9f, (t - 1) / 14, 2, 133 + c);
        }
        float on = smooth((t - 9) / 4) * left;
        if (on > 0.03f) { loop(m, 0, top * 1.05f, 0, 0, 1, 0, r * 0.16f, t * 0.05f, 2.4f, 9, t, 0.3f, on); clank(m, 0, top * 1.05f, 0, 2.0f, (t - 11) / 8, 141); }
        float hoop = ease((t - 7) / 6);
        if (hoop > 0.05f) loop(m, 0, top * 0.42f, 0, 0, 1, 0, r * (1.25f - 0.24f * hoop), -t * 0.025f, 3.4f, 20, t, 0, left * hoop);
        float tick = frac((t - 10) / 20);                                                             // the pull, once a second
        if (t > 10) shock(m, 0, 0, 0, r, 1 - tick * 1.7f, GLOW);
    }

    /** Coils of chain wound layer on layer round the torso, taut like tent ropes to arrow ends driven into the ground. */
    private void formation(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 8) / 8), s = Math.max(1.15f, Math.min(2.2f, r / 1.8f)), wrap = ease((t - 1) / 9), squeeze = 1 + 0.35f * (1 - smooth((t - 9) / 3));
        if (left <= 0) return;
        float beat = frac(t / 20f), hot = t < 14 ? 0.5f * clamp(1 - Math.abs(t - 11) / 3) : 0.35f * clamp(1 - beat * 5);
        coil(m, 0.45f * s, 1.55f * s, 0.52f * s * squeeze, 4.2f, 0.4f, wrap, 2.0f * s, 30, t, hot, left);
        loop(m, 0, 1.08f * s, 0, 0.45f, 1, 0.1f, 0.52f * s * squeeze, t * 0.02f, 1.9f * s, 10, t, hot, left * wrap);
        loop(m, 0, 1.0f * s, 0, -0.45f, 1, -0.1f, 0.54f * s * squeeze, -t * 0.02f, 1.9f * s, 10, t, hot, left * wrap);
        for (int c = 0; c < 6; c++) {
            float a = TAU * c / 6 + 0.45f, cx = cos(a), cz = sin(a), go = ease((t - 3 - c * 0.5f) / 7), high = (c % 2 == 0 ? 1.6f : 0.95f) * s, far = r * (c % 2 == 0 ? 1.45f : 1.15f);
            if (go < 0.05f) continue;
            float tx = mix(cx * 0.45f * s, cx * far, go), ty = mix(high, 0.2f, go) + sin(PI * go) * 1.0f, tz = mix(cz * 0.45f * s, cz * far, go), shake = 0.04f * sin(t * 3 + c) * clamp(1 - (t - 10) / 6);
            strand(m, cx * 0.45f * s, high, cz * 0.45f * s, tx, ty, tz, 0, shake + 0.3f * (1 - go), c + t * 0.6f, 8, 2.6f * s, 7, t, hot * 0.6f, left);
            float dx = tx - cx * 0.45f * s, dy = ty - high, dz = tz - cz * 0.45f * s, l = Math.max(1e-4f, len(dx, dy, dz));
            fig(m, ARROW, tx - dx / l * 0.25f, ty - dy / l * 0.25f, tz - dz / l * 0.25f, dx / l, dy / l, dz / l, 0.095f * s, 1.57f, left);
            cracks(m, cx * (far + 0.25f), 0, cz * (far + 0.25f), 0.9f, 4, 151 + c, smooth((go - 0.85f) * 8), left);
            clank(m, tx, 0.3f, tz, 0.9f, (t - 10 - c * 0.5f) / 7, 157 + c);
            if (t > 9 && t < 24) rock(m, cx * far + cz * 0.4f, 0.1f + sin(PI * clamp((t - 9) / 9)) * 0.7f, cz * far - cx * 0.4f, 0.16f, c + t * 0.2f, 0xFF34302A, 0xFF9C9280);
        }
        float seal = smooth((t - 11) / 4) * left;                                                     // his magic is shut: a barred iron ring over his head
        if (seal > 0.03f) {
            float y = 2.5f * s + 0.08f * sin(t * 0.12f);
            loop(m, 0, y, 0, 0, 1, 0, 0.7f * s, t * 0.04f, 1.3f * s, 18, t, hot, seal);
            for (int k = 0; k < 2; k++) { float a = t * 0.04f + PI / 4 + k * PI / 2, cx = cos(a) * 0.75f * s, cz = sin(a) * 0.75f * s; point3(m, -cx, y, -cz, cx * 2, 0, cz * 2, 0.1f * s, 0.09f * s, 0.5f, 1, 4, 0, DARK, PALE, seal); }
        }
        for (int i = 0, n = m.some(10, 4); i < n; i++) { float f = frac(t * 0.025f + rnd(i, 161)), a = i * 2.4f + t * 0.05f, q = 0.8f * s * (1 - f) + 0.2f; m.sprite(SOFT, false, cos(a) * q, 0.9f * s + 1.9f * s * f, sin(a) * q, 0.1f * (1 - f) + 0.04f, 0, alpha(DRAIN, 0.85f * left * sin(PI * f) * wrap)); }
        shock(m, 0, 0, 0, r * 1.5f, (t - 9) / 10, PALE);
    }

    /** Every chain the mage ever made answers: they burst out of the ground all round, rear up and lash down. */
    private void reckoning(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur * 0.75f) / (dur * 0.25f));
        if (left <= 0) return;
        for (int c = 0; c < 15; c++) {
            float a = c * 2.39996f, f0 = 0.32f + 0.66f * (float) Math.sqrt((c + 0.5f) / 15), d = r * f0, delay = f0 * 7, go = ease((t - delay) / 8), fall = smooth((t - delay - 12) / 8);
            if (go < 0.04f) continue;
            float cx = cos(a), cz = sin(a), high = 3.2f + 2.2f * rnd(c, 171), bow = 1.2f + 1.4f * rnd(c, 172), bx = cx * d, bz = cz * d;
            for (int i = 0; i <= 10; i++) {
                float f = go * i / 10f, out = bow * f * f * (1 - 2 * fall), y = high * sin(f * PI * (0.55f + 0.35f * fall)), side = 0.4f * sin(f * 7 - t * 0.6f + c) * f * (1 - fall);
                X[i] = bx + cx * out - cz * side; Y[i] = y; Z[i] = bz + cz * out + cx * side;
            }
            float hx = X[10], hy = Y[10], hz = Z[10], dx = hx - X[9], dy = hy - Y[9], dz = hz - Z[9], l = Math.max(1e-4f, len(dx, dy, dz));
            iron(m, 11, 4.0f, 7, t + c, 0, left);
            point3(m, hx, hy, hz, dx / l * 1.1f, dy / l * 1.1f, dz / l * 1.1f, 0.26f, 0.06f, 0.3f, 0.4f, 4, 0, DARK, PALE, left);
            if (c < 10) dust(m, bx, 0, bz, 1.1f, (t - delay) / 14, 2, 173 + c);
        }
        shock(m, 0, 0, 0, r, t / 14, GLOW);
        shock(m, 0, 0, 0, r * 0.65f, (t - 5) / 14, DRAIN);
        cracks(m, 0, 0, 0, r * 0.3f, 9, 175, ease(t / 8), left * 0.6f);
        for (int i = 0, n = m.some(24, 8); i < n; i++) { float f = frac(t * 0.035f + rnd(i, 177)), a = i * 2.4f, d = r * (1 - f) * (0.3f + 0.7f * rnd(i, 178)) + 0.8f; m.sprite(SOFT, false, cos(a) * d, 0.4f + 1.5f * sin(PI * f), sin(a) * d, 0.16f, 0, alpha(DRAIN, left * sin(PI * f) * smooth((t - 8) / 6))); }
    }

    /** The mage spins with the chains out like a lasso: three swept-back chains, a noose at each end, a ring of cut air. */
    private void whirl(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur * 0.75f) / (dur * 0.25f)), out = ease(t / (0.35f * dur)), turn = t * 0.52f;
        if (left <= 0) return;
        for (int k = 0; k < 3; k++) {
            float a0 = turn + k * TAU / 3, reach = Math.max(0.8f, (r - 0.75f) * out);
            for (int i = 0; i <= 16; i++) { float f = i / 16f, a = a0 - 1.5f * f * f, d = 0.45f + (reach - 0.45f) * f; X[i] = cos(a) * d; Y[i] = 1.0f - 0.62f * f + 0.14f * sin(f * 5 - t * 0.6f) * f; Z[i] = sin(a) * d; }
            float ex = X[16], ey = Y[16], ez = Z[16];
            iron(m, 17, 1.6f, 19, t, 0, left);
            loop(m, ex, ey, ez, sin(t * 0.3f + k) * 0.35f, 1, cos(t * 0.3f + k) * 0.35f, 0.75f * out, turn * 2, 1.4f, 15, t, 0.25f, left);
            for (int o = 0; o < 2; o++) {
                for (int i = 0; i <= 14; i++) { float f = i / 14f, a = a0 - 1.5f - 1.7f * (1 - f), d = reach * (o == 0 ? 1.02f : 0.72f); m.point(cos(a) * d, 0.4f - 0.2f * o, sin(a) * d, (o == 0 ? 0.34f : 0.22f) * f + 0.01f, alpha(o == 0 ? PALE : SMOKY, 0.8f * f * left * out)); }
                m.ribbon(RIBBON, false, 0, 0.5f);
            }
        }
        shock(m, 0, 0, 0, r * 1.05f, (t - 3) / 12, PALE);
        for (int i = 0, n = m.some(12, 6); i < n; i++) { float a = turn * 1.3f + i * TAU / n, d = r * out * (0.85f + 0.2f * rnd(i, 183)); m.streak(SPARK, true, cos(a) * d, 0.3f + rnd(i, 184), sin(a) * d, sin(a) * 1.3f, 0, -cos(a) * 1.3f, 0.08f, alpha(HOT, left), alpha(SPARKS, 0)); }
    }

    /** Arrow-ended chains rain from a dark ring overhead for four seconds, stick, ring and vanish. */
    private void downpour(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 10) / 10);
        if (left <= 0) return;
        float open = ease(t / 6);
        for (int c = 0; c < 9; c++) {
            float age = t - c * 1.75f;
            if (age < 0) continue;
            int round = (int) (age / 16); float a = frac(age / 16), k = c + round * 10;
            float q = r * 0.95f * (float) Math.sqrt(rnd((int) k, 191)), b = k * 2.39996f, x = cos(b) * q, z = sin(b) * q;
            float fall = clamp(a / 0.34f), tip = 7.5f * (1 - fall * fall), gone = 1 - smooth((a - 0.78f) / 0.22f), lean = 0.12f;
            float tx = x, ty = tip + 0.45f, tz = z;
            for (int i = 0; i <= 8; i++) { float f = i / 8f, h = f * 3.8f; X[i] = tx + cos(b) * lean * h + 0.22f * sin(f * 8 - t) * (1 - fall) * f; Y[i] = Math.min(8.5f, ty + h * (1 - 0.6f * smooth((a - 0.4f) / 0.4f))); Z[i] = tz + sin(b) * lean * h; }
            iron(m, 9, 2.9f, 6, t + c * 5, fall >= 1 ? 0.5f * clamp(1 - (a - 0.34f) * 6) : 0, gone * left);
            fig(m, ARROW, tx + cos(b) * 0.05f, ty + 0.35f, tz, -cos(b) * lean, -1, -sin(b) * lean, 0.11f, k, gone * left);
            float e = (a - 0.34f) / 0.45f;
            if (e > 0 && e < 1) { shock(m, x, 0, z, 1.5f, e, PALE); sparks(m, x, 0.25f, z, 1.4f, e, 8, (int) k, HOT, SPARKS); cracks(m, x, 0, z, 1.1f, 4, (int) k + 7, ease(e * 4), 1 - e); }
            if (fall < 1) m.streak(SOFT, false, tx, ty + 2.6f, tz, 0, 2.4f, 0, 0.1f, alpha(WHITE, 0.6f * left), alpha(SMOKY, 0));
        }
        m.sign(SOFT, false, 0, 8.0f, 0, 0, -1, 0, r * 1.1f * open, 0, alpha(0xFF10131C, 0.75f * left));
        loop(m, 0, 7.8f, 0, 0, 1, 0, r * 0.62f * open, t * 0.06f, 4.2f, 24, t, 0.2f, left);
        for (int i = 0; i <= 32; i++) { float b = TAU * i / 32; m.point(cos(b) * r * open, 0.04f, sin(b) * r * open, 0.1f, alpha(BLACK, 0.6f * left)); }
        m.ribbon(RIBBON, false, 0, 0.5f);
    }

    // ------------------------------------------------------------------ hits
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        float left = 1 - smooth((t - dur * 0.75f) / (dur * 0.25f));
        p *= 1.45f;
        switch (spell) {
            case 0 -> pierceHit(m, t, dur, p, left);
            case 2 -> stingHit(m, t, dur, p, left);
            case 3 -> biteHit(m, t, dur, p, left);
            case 4 -> kunaiHit(m, t, dur, p, left);
            case 6 -> clampHit(m, t, dur, p, left);
            case 10 -> snapHit(m, t, dur, p, left);
            case 11 -> knotHit(m, t, dur, p, left);
            case 12 -> yankHit(m, t, dur, p, left);
            default -> { return false; }
        }
        return true;
    }

    /** The spear end punches through: its head stands out the far side, iron splinters fly, rings spread. */
    private void pierceHit(MagicMesh m, float t, float dur, float p, float left) {
        if (left <= 0) return;
        float go = ease(t / 4), e = clamp(t / (0.7f * dur));
        for (int k = 0; k < 3; k++) {
            float a = k * TAU / 3 + PI / 2, dx = 0.2f * cos(a * 2), dy = sin(a) * 1.5f, dz = cos(a) * 1.5f, l = len(1, dy, dz), far = (1.9f - go * 1.5f) * p;
            float tx = -(1 / l) * far, ty = -dy / l * far, tz = -dz / l * far;
            strand(m, tx - 2.4f * p / l, Math.max(-0.95f, ty - 1.6f * p * dy / l), tz - 2.4f * p * dz / l, tx, ty, tz, 0, 0.2f * (1 - go), t + k, 6, 2.4f * p, 8, t, 0.3f * clamp(1 - t / 6), left);
            fig(m, SPEAR, tx, ty, tz, 1 / l, dy / l, dz / l, 0.095f * p, 1.2f + k * 1.3f, left);
        }
        float crown = ease((t - 2) / 4) * (1 - smooth((t - dur * 0.55f) / (dur * 0.4f)));             // and bursts up out of the ground round the foe in a crown of jagged iron
        for (int i = 0; i < 9 && crown > 0.04f; i++) {
            float a = i * TAU / 9 + 0.35f, c = cos(a), q = sin(a), high = (2.3f + 1.3f * rnd(i, 205)) * p * crown;
            point3(m, c * 1.1f * p, -1, q * 1.1f * p, c * 0.6f * high, high, q * 0.6f * high, 0.3f * p, 0.2f * p, 0.25f, 0.45f, 4, a, i % 3 == 0 ? 0xFF2A0F04 : 0xFF07080D, i % 3 == 0 ? 0xFF8A5A3C : 0xFFE4ECF8, left);
        }
        for (int i = 0, n = m.some(14, 6); i < n; i++) { float a = i * 2.4f, b = rnd(i, 201) - 0.3f, d = 2.6f * p * ease(e) * (0.5f + rnd(i, 202)); point3(m, cos(a) * d, b * d - p * e * e, sin(a) * d, cos(a) * 0.3f * p, b * 0.3f * p, sin(a) * 0.3f * p, 0.06f * p, 0.03f, 0.3f, 0.5f, 3, i + t, DARK, PALE, (1 - e) * 1.4f); }
        clank(m, 0, 0.1f, 0, 2.6f * p, t / 8, 203);
        shock(m, 0, -0.95f, 0, 2.2f * p, t / (0.6f * dur), GLOW);
        ripple(m, 0, 0.1f, 0, 1, 0.1f, 0, 1.8f * p, t / 10, PALE);
    }

    /** The barbed tail comes over from behind and drives its sting down; venom sprays in a ring. */
    private void stingHit(MagicMesh m, float t, float dur, float p, float left) {
        if (left <= 0) return;
        float rise = ease(t / 4), stab = smooth((t - 4) / 2.5f), e = clamp((t - 6.5f) / (dur * 0.5f));
        float tz = mix(0.8f, 0.15f, stab) * p, ty = mix(3.0f, 0.65f, stab) * p, tx = 0;
        for (int i = 0; i <= 26; i++) {
            float f = i / 26f, g = 1 - f, a = g * g * g, b = 3 * g * g * f, c = 3 * g * f * f, d = f * f * f;
            Z[i] = a * 2.2f * p + b * 3.2f * p + c * mix(2.2f, 1.2f, stab) * p + d * tz; Y[i] = a * -1 + b * 1.6f * p * rise + c * 4.2f * p * rise + d * ty; X[i] = (a * 1.0f + b * 0.9f - c * 0.6f) * p + d * tx;
        }
        float dx = X[26] - X[24], dy = Y[26] - Y[24], dz = Z[26] - Z[24], l = Math.max(1e-4f, len(dx, dy, dz));
        iron(m, 27, 2.3f * p, 26, t, 0.4f * clamp(1 - e * 3) * (e > 0 ? 1 : 0), left);
        barbs(m, 27, 3, 0.55f * p, left);
        fig(m, STING, tx - dx / l * 0.6f * p, ty - dy / l * 0.6f * p, tz - dz / l * 0.6f * p, dx / l, dy / l, dz / l, 0.095f * p, 0, left);
        clank(m, 0, 0.5f * p, 0, 2.2f * p, (t - 6) / 8, 211);
        shock(m, 0, -0.95f, 0, 2.3f * p, e, VENOM);
        shock(m, 0, -0.95f, 0, 1.5f * p, (t - 9) / 10, VENOMD);
        for (int i = 0, n = m.some(22, 9); i < n && e > 0; i++) { float a = i * 2.4f, v = rnd(i, 212), d = 2.0f * p * ease(e) * (0.4f + rnd(i, 213)); m.sprite(SOFT, false, cos(a) * d, 0.4f * p + (1.2f * v * e - 1.6f * e * e) * p, sin(a) * d, (0.08f + 0.12f * v) * p * (1 - e * 0.6f), 0, alpha(i % 3 == 0 ? VENOMD : VENOM, 1 - e * e)); }
    }

    /** The last bite: coils close round the body and three serpent heads rear over it, jaws snapping, in a green haze. */
    private void biteHit(MagicMesh m, float t, float dur, float p, float left) {
        if (left <= 0) return;
        float close = ease(t / 6), e = clamp(t / (0.8f * dur));
        coil(m, -0.85f, 0.55f * p, mix(1.6f, 0.62f, close) * p, 2.6f, t * 0.12f, close, 1.7f * p, 26, t, 0, left);
        for (int k = 0; k < 3; k++) {
            float a = k * TAU / 3 + 0.3f, cx = cos(a), cz = sin(a), bite = smooth((t - 5 - k * 1.5f) / 2.5f), hx = cx * mix(2.0f, 1.15f, bite) * p, hz = cz * mix(2.0f, 1.15f, bite) * p, hy = mix(2.4f, 1.35f, bite) * p;
            strand(m, cx * 0.7f * p, -0.6f, cz * 0.7f * p, hx + cx * 0.2f * p, hy, hz + cz * 0.2f * p, -0.9f * p, 0.25f, k + t * 0.4f, 5, 1.6f * p, 9, t, 0, left * close);
            if (left > 0.03f) {
                float gape = 0.8f * smooth(t / 4) * (1 - 0.9f * bite), s = 0.07f * p * close;
                PaintFigure.rest(); PaintFigure.bend(0, -0.25f * gape, 0, 0); PaintFigure.bend(1, gape, 0, 0);
                VIPER.draw(m, hx, hy, hz, s, (float) Math.atan2(-cx, -cz), 0.6f, -99, 99, 0.1f, alpha(WHITE, left));
                for (int o = -1; o <= 1; o += 2) m.sprite(SPARK, true, hx - cx * 7 * s - cz * o * 4.8f * s, hy - 4 * s + 1.5f * s, hz - cz * 7 * s + cx * o * 4.8f * s, 0.2f * p, 0.8f, alpha(0xFFFF5030, left * close));
            }
        }
        for (int i = 0, n = m.some(10, 5); i < n; i++) { float a = i * 2.4f, d = (0.5f + 1.4f * rnd(i, 221) * ease(e)) * p; m.sprite(CLOUD, false, cos(a) * d, -0.5f + 2.0f * p * rnd(i, 222) * e, sin(a) * d, (0.4f + 0.5f * e) * p, a + e, alpha(i % 2 == 0 ? VENOM : VENOMD, 0.5f * (1 - e) * smooth(e * 5))); }
        clank(m, 0, 0.6f * p, 0, 2.0f * p, (t - 7) / 8, 223);
        shock(m, 0, -0.95f, 0, 2.2f * p, t / 14, VENOM);
    }

    /** A kunai slams in from the side with two more: a crossed stab that bleeds magic upward. */
    private void kunaiHit(MagicMesh m, float t, float dur, float p, float left) {
        if (left <= 0) return;
        float go = ease(t / 3), e = clamp(t / (0.8f * dur));
        for (int k = 0; k < 3; k++) {
            float dx = k == 2 ? 0.1f : 0.25f, dy = k == 2 ? -1 : -0.6f, dz = k == 0 ? 0.8f : k == 1 ? -0.8f : 0, l = len(dx, dy, dz), far = (2.0f - 0.95f * go) * p; dx /= l; dy /= l; dz /= l;
            float x = -dx * far - 0.55f * dx * p, y = -dy * far - 0.55f * dy * p, z = -dz * far - 0.55f * dz * p;
            fig(m, KUNAI, x, y, z, dx, dy, dz, 0.085f * p, 1.2f + k * 1.1f, left);
            strand(m, x - dx * 2.4f * p, y - dy * 2.4f * p, z - dz * 2.4f * p, x, y, z, 0, 0.3f * (1 - e), t * 0.8f + k, 6, 2.2f * p, 7, t, 0, left);
        }
        for (int i = 0, n = m.some(12, 6); i < n; i++) { float f = clamp(e * 1.3f - 0.3f * rnd(i, 231)), a = i * 2.4f; m.sprite(SOFT, false, cos(a) * (0.3f + f) * p, f * (1.2f + 1.2f * rnd(i, 232)) * p, sin(a) * (0.3f + f) * p, 0.13f * p * (1 - f) + 0.02f, 0, alpha(DRAIN, sin(PI * f))); }
        float cross = ease((t - 2) / 3) * (1 - smooth((t - dur * 0.55f) / (dur * 0.4f)));                  // a crossed wound cut wide across the foe
        for (int k = -1; k <= 1 && cross > 0.04f; k += 2) {
            for (int pass = 0; pass < 2; pass++) {
                for (int i = 0; i <= 10; i++) { float f = i / 10f - 0.5f; m.point(-0.4f * p - 0.02f * pass, 1.0f * p + f * 4.2f * p * cross, k * f * 3.6f * p * cross, (pass == 0 ? 0.24f : 0.14f) * p * sin(PI * (0.05f + 0.9f * i / 10f)), alpha(pass == 0 ? BLACK : 0xFF9CC4FF, left)); }
                m.ribbon(MOON, false, 0, 0.5f);
            }
        }
        clank(m, 0, 0.1f, 0, 1.6f * p, (t - 2) / 8, 233);
        shock(m, 0, -0.95f, 0, 1.5f * p, t / 12, GLOW);
    }

    /** The claws snap shut round the body from the caster's side and yank. */
    private void clampHit(MagicMesh m, float t, float dur, float p, float left) {
        if (left <= 0) return;
        float shut = ease(t / 4), jerk = 0.35f * sin(PI * clamp((t - 6) / 6)), x = (mix(-3.0f, -1.0f, shut) - jerk) * p;
        fig(m, GRAPPLE, x, 0.1f, 0, 1, 0, 0, 0.12f * p, 0.5f, left);
        strand(m, x - 4.5f * p, -0.2f, 0, x, 0.1f, 0, 0, 0.2f * (1 - shut), t * 0.7f, 9, 2.3f * p, 16, t, 0.3f * shut, left);
        loop(m, 0.1f, 0.0f, 0, 0.15f, 1, 0.3f, mix(1.8f, 0.75f, shut) * p, t * 0.2f, 1.8f * p, 20, t, 0, left);
        for (int k = -1; k <= 1; k += 2) {
            float z = mix(3.4f, 1.9f, shut) * p * k, y = mix(2.8f, 1.5f, shut) * p;
            fig(m, GRAPPLE, 0, y, z, 0, -y + 0.2f, -z, 0.07f * p, k, left);
            strand(m, -0.3f, y + 1.3f * p, z + 1.1f * p * k, 0, y, z, -0.3f, 0.15f * (1 - shut), t * 0.6f, 6, 1.6f * p, 7, t, 0, left);
        }
        clank(m, 0, 0.1f, 0, 2.3f * p, (t - 3) / 8, 241);
        shock(m, 0, -0.95f, 0, 2.0f * p, (t - 3) / 10, PALE);
        dust(m, 0, -0.9f, 0, 1.8f * p, (t - 4) / dur, 8, 243);
    }

    /** The binding goes taut: rings of chain slam inward on the body and ring out. */
    private void snapHit(MagicMesh m, float t, float dur, float p, float left) {
        if (left <= 0) return;
        float in = ease((t - 4) / 5), e = clamp((t - 9) / (dur - 9));
        for (int k = 0; k < 3; k++) {
            float tilt = k == 0 ? 0 : k == 1 ? 0.7f : -0.7f, q = mix(2.3f, 0.65f, in) * p * (1 + 0.5f * ease(e));
            loop(m, 0, (k - 1) * 0.35f * p, 0, tilt, 1, 0.2f * tilt, q, t * 0.12f * (k - 1.3f), 1.6f * p, 18, t, 0.25f * clamp(1 - Math.abs(t - 9) / 4), left * smooth(t / 4) * (1 - e));
        }
        clank(m, 0, 0.1f, 0, 2.6f * p, (t - 9) / 9, 251);
        shock(m, 0, -0.95f, 0, 2.4f * p, (t - 9) / 12, GLOW);
    }

    /** A knot of chain cinches round the foe and pulls the strength out of it. */
    private void knotHit(MagicMesh m, float t, float dur, float p, float left) {
        if (left <= 0) return;
        float in = ease(t / 6), e = clamp((t - 6) / (dur - 6));
        for (int k = 0; k < 3; k++) {
            float a = k * TAU / 3 + t * 0.07f;
            loop(m, 0, 0.1f, 0, cos(a) * 0.9f, 0.65f, sin(a) * 0.9f, mix(2.4f, 1.3f, in) * p, t * 0.22f * (k % 2 == 0 ? 1 : -1), 2.8f * p, 20, t, 0.4f * clamp(1 - e * 2), left);
        }
        for (int i = 0, n = m.some(16, 8); i < n && e > 0; i++) { float f = clamp(e * 1.5f - 0.5f * rnd(i, 261)), a = i * 2.4f + f * 3, q = (1.0f - 0.7f * f) * p; if (f <= 0 || f >= 1) continue; m.streak(SOFT, false, cos(a) * q, f * 2.9f * p, sin(a) * q, 0, 0.6f * p, 0, 0.1f * p, alpha(DRAIN, 0), alpha(DRAIN, left)); m.sprite(SPARK, true, cos(a) * q, f * 2.9f * p + 0.6f * p, sin(a) * q, 0.17f * p, a, alpha(WHITE, left * sin(PI * f))); }
        clank(m, 0, 0.1f, 0, 2.0f * p, (t - 5) / 8, 263);
        shock(m, 0, -0.95f, 0, 2.0f * p, (t - 5) / 10, DRAIN);
    }

    /** The hook comes round behind the foe, bites and drags it a step back towards the caster. */
    private void yankHit(MagicMesh m, float t, float dur, float p, float left) {
        if (left <= 0) return;
        float round = ease(t / 4), drag = ease((t - 5) / 6), a = mix(2.6f, 0, round), cx = -1.0f * drag * p;
        float x = cx + cos(a) * 0.9f * p, y = 0.15f + (1 - cos(a)) * 1.35f * p, z = sin(a) * 2.3f * p;
        fig(m, HOOK, x + sin(a) * 0.6f, y + 0.5f * p, z + 0.5f * p, (float) Math.sin(a + 0.15f), -0.45f - (float) Math.cos(a) * 0.3f, (float) -Math.cos(a + 0.15f), 0.3f * p, PI / 2, left);
        for (int i = 0; i <= 22; i++) {
            float f = i / 22f;
            float q = sin(PI * f);
            X[i] = mix(cx - 4.2f * p, x, f); Y[i] = mix(0.3f, y, f * f) + q * 0.8f * p * (1 - drag); Z[i] = mix(1.0f * p, z, f) + q * 1.4f * p * (1 - drag);
        }
        iron(m, 23, 2.0f * p, 24, t, 0.35f * drag, left);
        float cut = left * clamp(1 - (t - 9) / 7);                                                        // the path it cut
        for (int k = 0; k < 2 && cut > 0.03f; k++) {
            for (int i = 0; i <= 16; i++) { float f = i / 16f, b = mix(2.6f, a, f), q = 1.15f + 0.25f * k; m.point(cx + cos(b) * 0.9f * p * q, 0.3f + (1 - cos(b)) * 1.5f * p * q, sin(b) * 2.3f * p * q, (0.13f - 0.04f * k) * p * f + 0.01f, alpha(k == 0 ? WHITE : 0xFF8A5A3C, cut * f)); }
            m.ribbon(MOON, false, 0, 0.5f);
        }
        for (int i = 0, n = m.some(10, 5); i < n && drag > 0; i++) { float f = frac(t * 0.13f + rnd(i, 271)), q = (rnd(i, 272) - 0.5f) * 2.4f * p; m.streak(SPARK, true, 0.8f * p - 3.2f * p * f, -0.6f + 1.6f * rnd(i, 273), q, -1.3f * p, 0, 0, 0.09f, alpha(HOT, left), alpha(SPARKS, 0)); }
        float torn = ease((t - 4) / 4) * (1 - smooth((t - dur * 0.6f) / (dur * 0.35f)));                  // the bite: three great claw gashes torn up through the foe
        for (int k = -1; k <= 1 && torn > 0.04f; k++) {
            for (int pass = 0; pass < 2; pass++) {
                for (int i = 0; i <= 12; i++) { float f = i / 12f * torn; m.point(-0.3f * p - 0.02f * pass, -0.9f + 3.6f * p * f - 0.35f * p * Math.abs(k), (k * 0.75f - 1.0f + 2.0f * f * f) * p, (pass == 0 ? 0.24f : 0.09f) * p * sin(PI * (0.06f + 0.88f * i / 12f)), alpha(pass == 0 ? BLACK : k == 0 ? WHITE : 0xFFE89050, left)); }
                m.ribbon(MOON, false, 0, 0.5f);
            }
        }
        clank(m, 0, 0.2f, 0, 2.2f * p, (t - 4) / 8, 274);
        dust(m, 0.4f * p, -0.9f, 0, 1.9f * p, (t - 5) / dur, 9, 275);
        shock(m, 0, -0.95f, 0, 1.8f * p, (t - 4) / 10, PALE);
    }
}
