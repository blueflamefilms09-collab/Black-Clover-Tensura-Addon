package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Nail Magic: hand-forged iron nails, still red from the forge at the head. They are thrown, they rain, and a hammer drives them in. */
final class NailFlow implements FlowTrio {
    private static final int IRON = 0xFF1F2129, EDGE = 0xFFA9B0C2, EMBER = 0xFFFF7A22, HOT = 0xFFFFE9A8, WHITE = 0xFFFFFFFF, RUST = 0xFF6E3B22, DUST = 0xFFB9AFA0;

    /** One nail: a square shaft from its head at x, y, z to its point along d, and the forged head with a smaller cap on it. {@code hot} 0..1 the glow of the head. About 16 faces. */
    private static void nail(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float half, float turn, float hot, float left) {
        float l = len(dx, dy, dz); if (l < 0.03f || left < 0.04f) return;
        point3(m, x, y, z, dx, dy, dz, half, half * 1.05f, 0.62f, 1, 4, turn, blend(IRON, EMBER, 0.25f * hot), blend(EDGE, HOT, 0.45f * hot), left);
        axes(dx, dy, dz); float c = cos(turn + PI / 4), s = sin(turn + PI / 4), h = half * 2.15f, k = half * 0.5f, a = (F[3] * c + F[6] * s) * h, b = (F[4] * c + F[7] * s) * h, d = (F[5] * c + F[8] * s) * h, e = (F[6] * c - F[3] * s) * h, f = (F[7] * c - F[4] * s) * h, g = (F[8] * c - F[5] * s) * h, u = F[0] * k, v = F[1] * k, w = F[2] * k; int dark = blend(IRON, 0xFFB02A08, 0.85f * hot), light = blend(EDGE, HOT, hot);
        box(m, x, y, z, a, b, d, e, f, g, u, v, w, dark, light, left); box(m, x - u * 1.7f, y - v * 1.7f, z - w * 1.7f, a * 0.66f, b * 0.66f, d * 0.66f, e * 0.66f, f * 0.66f, g * 0.66f, u * 0.75f, v * 0.75f, w * 0.75f, dark, light, left);
    }

    /** The ground where a nail went in: broken pieces round it. */
    private static void broken(MagicMesh m, float x, float y, float z, float s, int seed, float left) { for (int k = 0; k < 4; k++) { float a = k * 1.7f + seed; stone(m, x + cos(a) * s, y + 0.15f * s, z + sin(a) * s, 0.36f * s * left, a, 0.6f, 0xFF35322E, DUST); } }

    /** Nail Barrage: three great nails, one close behind the other, drive through the air and stand quivering in what they hit. */
    @Override public void cast(MagicMesh m, float t, float dur, float L, float p, int kind) {
        float left = 1 - smooth((t - 0.85f * dur) / (0.15f * dur)), arrive = 0.42f * dur; if (left <= 0) return;
        for (int k = 0; k < 3; k++) {
            float t0 = t - k * 0.09f * dur, go = clamp(t0 / arrive), h = t0 - arrive, a = k * TAU / 3 + 0.4f, y = cos(a) * 0.42f * p, z = sin(a) * 0.42f * p, l = 1.25f * p * smooth(t0 / 2), x = L * go; if (t0 <= 0) continue;
            float in = 0.34f * p, quiver = h > 0 ? 0.13f * p * sin(h * 3.1f + k) * (float) Math.exp(-h * 0.45f) : 0, sy = y * (1 - 0.35f * go), sz = z * (1 - 0.35f * go), slope = -0.16f;
            nail(m, x + in - l, sy - slope * y + quiver, sz - slope * z, l, slope * y - quiver, slope * z, 0.080f * p, go < 1 ? t * 0.9f + k : 0.9f * (arrive + k) + k, 1 - 0.65f * clamp(h / (0.4f * dur)), left);
            if (go < 1) { float hx = x + in - l; m.halo(hx, sy, sz, 0.2f, 0.42f * p, alpha(EMBER, 0.8f)); for (int o = 0; o < 2; o++) { for (int i = 0; i <= 8; i++) { float f = i / 8f, q = 0.10f * p * (1 - f); m.point(Math.max(0, hx - 2.4f * p * (1 - f)), sy + q * sin(f * 9 + t + o * PI), sz + q * cos(f * 9 + t + o * PI), 0.055f * p * f, alpha(o == 0 ? EMBER : HOT, 0.9f * f)); } m.ribbon(RIBBON, true, 0, 0.5f); } }
            else { float e = clamp(h / (0.4f * dur)); sparks(m, L - 0.1f * p, sy, sz, 0.95f * p, e, 13, 7 + k, HOT, EMBER); ripple(m, L - 0.15f * p, sy, sz, 1, 0, 0, 0.85f * p, e * 1.2f, HOT); m.light(L, sy, sz, 0.5f * p, EMBER, clamp(1 - e * 2)); }
        }
    }

    /** Nail Storm: nails fall out of the sky all over the field, each strikes with a jolt and stays standing until the next takes its place; along the rim they hold a red-hot wire. */
    @Override public void zone(MagicMesh m, float t, float dur, float r) {
        float in = smooth(t / 7), left = 1 - smooth((t - dur + 9) / 8), s = 0.5f + 0.13f * r; int rim = m.some(10, 6); if (left <= 0) return;
        for (int i = 0; i < rim; i++) {
            float a = i * TAU / rim, g = ease((t - 0.7f * i) / 4), c = cos(a), d = sin(a), drop = 2.6f * s * (1 - g); if (t < 0.7f * i) continue;
            nail(m, c * r * 1.08f, 0.80f * s + drop, d * r * 1.08f, -c * 0.22f * s, -1.15f * s, -d * 0.22f * s, 0.085f * s, a, 0.45f + 0.25f * sin(t * 0.2f + i), left); broken(m, c * r, 0, d * r, 0.22f * s, i, g * left);
        }
        for (int o = 0; o < 2; o++) { float full = clamp((t - 6) / 9); if (full <= 0) break; int n = Math.min(60, rim * 5), k = Math.round(n * full); for (int i = 0; i <= k; i++) { float f = i / 5f, a = f * TAU / rim, sag = 4 * frac(f) * (1 - frac(f)); m.point(cos(a) * r * 1.07f, s * (0.66f - 0.20f * sag) + 0.02f * s * sin(t * 1.7f + i), sin(a) * r * 1.07f, s * (o == 0 ? 0.065f : 0.020f), alpha(o == 0 ? EMBER : HOT, left * (o == 0 ? 0.6f : 1))); } m.ribbon(o == 0 ? SOFT : RIBBON, false, 0, 0.5f); }
        for (int i = 0, n = r < 2 ? 0 : m.some(17, 7); i < n; i++) {                          // none on the head of a caster who stands in it
            float life = 30 + 10 * rnd(i, 1), at = t - 3 - 1.7f * i; if (at < 0) continue; int turn = (int) (at / life) * 23 + i; float f = at % life, a = turn * 2.39996f, q = r * 0.88f * (float) Math.sqrt(rnd(turn, 2)), x = cos(a) * q, z = sin(a) * q, lx = 0.5f * (rnd(turn, 3) - 0.5f), lz = 0.5f * (rnd(turn, 4) - 0.5f), big = s * (1.35f + 0.5f * rnd(turn, 5)), fall = clamp(f / 4), stand = 0.62f * big, gone = 1 - smooth((f - life + 5) / 5);
            float y = stand + 7 * s * (1 - fall) * (1 - 0.3f * fall), quiver = f > 4 ? 0.10f * s * sin(f * 2.8f) * (float) Math.exp(-(f - 4) * 0.4f) : 0, up = y / big; nail(m, x - lx * y + quiver, y, z - lz * y, lx * big - quiver, -big, lz * big, 0.105f * s * (0.3f + 0.7f * gone), a, 1 - 0.75f * smooth((f - 4) / 16), left * gone);
            if (fall < 1) m.streak(STREAK, true, x - lx * (y + 2.2f * s), y + 2.2f * s, z - lz * (y + 2.2f * s), lx * 2.2f * s, -2.2f * s, lz * 2.2f * s, 0.13f * s, alpha(EMBER, 0), alpha(HOT, 0.8f * left));
            else { float e = (f - 4) / 9; broken(m, x, 0, z, 0.24f * s, turn, gone * left); if (e < 1) { sparks(m, x, 0.1f, z, 0.95f * s, e, 9, turn, HOT, EMBER); ripple(m, x, 0.06f, z, 0, 1, 0, 0.95f * s, e, DUST); m.light(x, 0.15f, z, 0.6f * s, EMBER, clamp(1 - e * 2.5f) * left); } }
        }
        m.sign(SOFT, false, 0, 0.03f, 0, 0, 1, 0, r * 1.3f, 0, alpha(0xFF241A14, 0.5f * in * left));
    }

    /** Nail Mail: nails fly in one after the other and hang round the body point down, like scales; at the end they drop. The middle of the wearer is at 0. */
    @Override public void armour(MagicMesh m, float t, float dur, float p) {
        float over = clamp((t - dur + 9) / 9), left = 1 - smooth((over - 0.55f) / 0.45f), s = Math.min(1.15f, 0.8f + 0.25f * p);
        for (int row = 0; row < 3; row++) for (int i = 0, n = m.some(row == 1 ? 11 : 12, 7); i < n; i++) {
            float at = t - 1 - 3 * row - 0.5f * i, g = ease(at / 6), a = (i + 0.5f * row) * TAU / n + (row == 1 ? -1 : 1) * t * 0.012f, c = cos(a), d = sin(a), far = (row == 1 ? 0.50f : 0.55f) + 1.3f * (1 - g), y = (row == 0 ? 0.46f : row == 1 ? 0.10f : -0.28f) - 1.1f * over * over * (0.6f + 0.6f * rnd(i, row)); if (at <= 0) continue;
            nail(m, c * far, y, d * far, c * 0.07f, -0.40f * s, d * 0.07f, 0.040f * s, a, Math.max(1 - smooth((at - 4) / 14), 0.35f + 0.35f * sin(t * 0.13f + i * 1.7f + row)), left);
            if (g < 0.98f) m.streak(STREAK, true, c * (far + 0.7f), y, d * (far + 0.7f), -c * 0.7f, 0, -d * 0.7f, 0.07f, alpha(EMBER, 0), alpha(HOT, 0.7f * (1 - g)));
        }
        if (t < 14) m.light(0, 0, 0, 0.7f, EMBER, 0.7f * (1 - t / 14));
        if (over > 0) sparks(m, 0, -0.3f, 0, 0.9f, over, 12, 3, HOT, EMBER);
    }

    /** Nail Driver: one great nail set on its point; the hammer comes down once, twice, and the third blow drives it home and throws the small ones out. */
    @Override public void burst(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), left = 1 - smooth((e - 0.82f) / 0.18f), foot = -0.95f * p; int blow = e < 0.18f ? 0 : e < 0.36f ? 1 : e < 0.54f ? 2 : 3; float since = blow == 0 ? 0 : (e - 0.18f * blow) / 0.18f, sunk = (blow == 0 ? 0 : 0.30f * (blow - 1) + 0.30f * ease(since * 4)) * p, top = foot + 2.05f * p - 1.35f * sunk;
        nail(m, 0.02f * p * sin(t * 4) * clamp(1 - since) * Math.min(1, blow), top, 0, 0, -(top - foot + 0.5f * p), 0, 0.155f * p * smooth(e * 14), 0.4f, blow == 0 ? 0.3f : 0.55f + 0.45f * clamp(1 - since), left);
        // the hammer: it swings on its own handle round a point beside the nail
        float swing = blow == 3 ? 0.10f + 0.9f * smooth(since * 0.8f) : blow == 0 ? 1.15f * (1 - (float) Math.pow(clamp(e / 0.18f), 3)) : 1.05f * sin(PI * clamp(since)) * (since < 0.5f ? 1 : 1), fade = left * (1 - smooth((e - 0.66f) / 0.16f)) * smooth(e * 16);
        if (fade > 0.03f) {
            float px = 2.2f * p, py = top + 0.34f * p, c = cos(swing), d = sin(swing), hx = px - 2.2f * p * c, hy = py + 2.2f * p * d, ux = d, uy = c; // from the grip to the head and across it
            box(m, px - 1.05f * p * c, py + 1.05f * p * d, 0, 1.05f * p * c, -1.05f * p * d, 0, 0.055f * p * ux, 0.055f * p * uy, 0, 0, 0, 0.055f * p, blend(IRON, EMBER, 0.45f), blend(EDGE, HOT, 0.5f), fade);
            box(m, hx, hy, 0, 0.27f * p * c, -0.27f * p * d, 0, 0.24f * p * ux, 0.24f * p * uy, 0, 0, 0, 0.27f * p, IRON, EDGE, fade);
            for (int k = -1; k < 2; k += 2) box(m, hx + ux * 0.30f * p * k, hy + uy * 0.30f * p * k, 0, 0.33f * p * c, -0.33f * p * d, 0, 0.09f * p * ux, 0.09f * p * uy, 0, 0, 0, 0.33f * p, blend(IRON, EMBER, 0.3f), EDGE, fade);
            m.halo(hx, hy, 0, 0.4f, 1.0f * p, alpha(EMBER, 0.6f * fade));
            float down = blow > 0 && since < 0.5f ? 0 : clamp(1 - swing); for (int o = 0; o < 2; o++) { for (int i = 0; i <= 10; i++) { float b = i / 10f, w = swing + 0.95f * b; m.point(px - 2.2f * p * cos(w), py + 2.2f * p * sin(w), 0, p * (o == 0 ? 0.30f : 0.10f) * (1 - b), alpha(o == 0 ? EMBER : HOT, down * fade * (1 - b) * (o == 0 ? 0.6f : 0.9f))); } m.ribbon(RIBBON, true, 0, 0.5f); }       // the glow it drags behind it on the way down
        }
        if (blow > 0) { float k = 0.55f + 0.225f * blow; m.light(0, top + 0.1f * p, 0, 1.1f * p * k, HOT, clamp(1 - since * 2.6f) * left); sparks(m, 0, top + 0.1f * p, 0, 1.7f * p * k, since * (blow == 3 ? 0.5f : 1), 18 + 5 * blow, blow, WHITE, EMBER); ripple(m, 0, foot + 0.05f * p, 0, 0, 1, 0, 2.0f * p * k, since * (blow == 3 ? 0.6f : 1), HOT); ripple(m, 0, top, 0, 0, 1, 0, 1.2f * p * k, since * 1.3f, WHITE); }
        broken(m, 0, foot, 0, 0.42f * p, 2, Math.min(1, blow) * left);
        if (blow == 3) { float g = clamp((e - 0.54f) / 0.46f); swirl(m, foot, 2.0f * p * ease(g * 2), 0.5f * p, 1.7f * p, 3, t * 0.3f, 0.16f * p, EMBER, HOT, left * (1 - g)); for (int i = 0, n = m.some(12, 6); i < n; i++) { float a = i * TAU / n + 0.3f, v = 0.8f + 0.4f * rnd(i, 6), d = p * (0.35f + 2.2f * v * ease(g)), y = foot + p * (2.9f * v * g - 3.4f * g * g), sp = t * 0.7f + i, l = 0.55f * p; if (y > foot - 0.1f * p) nail(m, cos(a) * d - cos(a) * cos(sp) * l * 0.5f, y - sin(sp) * l * 0.5f, sin(a) * d - sin(a) * cos(sp) * l * 0.5f, cos(a) * cos(sp) * l, sin(sp) * l, sin(a) * cos(sp) * l, 0.040f * p, i, 1 - g, left); } }
    }
}
