package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.CurseInk.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Curse Magic: a handwriting nobody can read. It is said or written once, and then it goes on by itself, slowly, over skin and ground; what it has eaten turns the colours of an old bruise. No light, no noise. */
final class CurseHex extends MagicArt {
    private static final String[] PAGES = {"withering_hex", "curse_workers_neighbor", "curse_epidemic"};
    static final int KIT = CurseSpells.KIT;
    private static final PaintFigure TURF = new PaintFigure("cu_turf", KIT), NEXT = new PaintFigure("cu_next", KIT), JOINT = new PaintFigure("cu_joint", KIT), HAND = new PaintFigure("cu_hand", KIT);
    @Override String[] pages() { return PAGES; }
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) { DROP = -1.5f; switch (spell) { case 0 -> hex(m, t, dur, len); case 1 -> neighbour(m, t, dur, len); default -> { return false; } } return true; }
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) { DROP = 0; if (spell != 2) return false; plague(m, t, dur, r); return true; }
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) { return false; }
    /** Is it the caster who looks? */
    static boolean own(MagicMesh m) { return Math.abs(ex(m)) + Math.abs(ez(m)) < .7f && ey(m) > .6f && ey(m) < 2; }
    private static final float[] P = new float[3], Q = new float[3];

    // ------------------------------------------------------------------ writing on a body
    /** Rows of letters over a whole body, from one place outwards. since = ticks from the first letter, speed = blocks in a tick, top..low = the heights it may take, cold 0..1. */
    static void written(MagicMesh m, CurseBody.Man b, float since, float speed, float fromY, float s, float cold, float left, int faces, int salt) {
        for (int part = 0; part < 6; part++) { float[] Z = b.size[part]; for (int face = 0; face < faces; face++) { float wide = face < 2 ? Z[0] : Z[2]; int cols = Math.max(1, Math.round(wide / (s * 1.05f))), rows = Math.max(2, Math.round(Z[1] / (s * 1.45f)));
            for (int r = 0; r < rows; r++) for (int c = 0; c < cols; c++) { int id = part * 97 + face * 41 + r * 13 + c * 5 + salt; if (rnd(id, 3) < .16f) continue; float d = (r + .78f) / rows, a = (c + .5f) / cols - .5f + .10f * (rnd(id, 4) - .5f); skin(b, part, face, a, d, .012f); if (oy < .06f) continue;
                float far = Math.abs(oy - fromY) + .5f * Math.abs(a) * wide + (face == 0 ? 0 : .25f) + .25f * rnd(id, 5), age = since - far / speed; if (age <= 0) continue; float grow = clamp(age / 3) * (rnd(id, 6) < left ? 1 : 0); if (grow <= 0) continue;
                letter(m, id, s * (.85f + .3f * rnd(id, 7)), grow, Math.max(0, 1 - age / 9) * .9f + .30f * (1 - cold), age < 7 && s > .13f); } } }
    }
    /** Bruises come up under the writing. */
    static void bruised(MagicMesh m, CurseBody.Man b, float since, float left, int salt, int many) {
        for (int i = 0; i < many; i++) { int part = WHERE[i]; float k = smooth((since - 1.6f * i) / 9) * left; if (k <= .02f) continue; skin(b, part, i % 4 == 3 ? 3 : 0, .5f * (rnd(i, salt) - .5f), .2f + .6f * rnd(i, salt + 1), .004f + .0004f * i); bruise(m, k * (part == 1 ? .17f : .10f), 1.25f, i * 3 + salt, 0, 3); }
    }
    private static final int[] WHERE = {0, 1, 1, 2, 3, 1, 4, 5, 2, 1, 3};
    /** The grass at a place dies: an uneven patch of straw with a bruise in it, and blades that bend and lie down. */
    static void dead(MagicMesh m, float x, float z, float r, float grow, float left, int salt) {
        if (grow <= 0 || left <= 0) return; for (int i = 0, k = m.some(150, 80); i < k; i++) { float a = TAU * rnd(i, salt), e = (float) Math.sqrt(rnd(i, salt + 1)) * (.55f + .75f * rnd(i, salt + 2)), d = e * r * (1 + .30f * sin(a * 2 + salt) + .22f * sin(a * 5 + salt * 2)); if (e > grow * 1.35f || rnd(i, salt + 3) > left) continue; pixel(m, x + cos(a) * d, z + sin(a) * d, i % 3 == 0 ? .375f : .1875f, clamp(e * .85f + .25f * rnd(i, salt + 4) - .1f), i, 0); }
        for (int i = 0, k = m.some(20, 10); i < k; i++) { float a = TAU * rnd(i, salt + 5), d = r * (.25f + .8f * rnd(i, salt + 6)), g = clamp(grow * 2.2f - d / r) * left, l = .16f + .20f * rnd(i, salt + 7), e = 1.25f * g + .10f * rnd(i, 8), bx = x + cos(a) * d, bz = z + sin(a) * d, w = TAU * rnd(i, salt + 8); if (g <= 0) continue; for (int q = 0; q <= 2; q++) { float f = q / 2f, h = e * (.75f + .35f * f); pt(bx + cos(w) * sin(h) * l * f, .01f + cos(h) * l * f, bz + sin(w) * sin(h) * l * f, .028f * (1 - .8f * f), i % 3 == 0 ? PLUM : i % 3 == 1 ? STRAW : SALLOW); } hard(m); }
    }
    static void scabs(MagicMesh m, float since, float x, float y, float z, float wide, float tall, int many, float span, int salt) {
        for (int i = 0, k = m.some(many, many / 2); i < k; i++) { float u = since - span * rnd(i, salt); if (u <= 0) continue; float a = TAU * rnd(i, salt + 1), y0 = y + tall * (rnd(i, salt + 2) - .5f), fall = .5f * .018f * u * u, Y = Math.max(.03f, y0 - fall), d = wide * (.6f + .5f * rnd(i, salt + 3)) + .012f * Math.min(u, 16), s = (.035f + .05f * rnd(i, salt + 4)) * (1 - smooth((u - 18) / 8)); if (s > .004f) scab(m, x + cos(a) * d + .05f * sin(u * .5f + i), Y, z + sin(a) * d, s, Y > .04f ? u * .33f + i : i, i); }
    }

    // ------------------------------------------------------------------ Withering Hex
    /** One sentence, whispered behind the hand. It swings out in one long line, closes round the head of the foe like a collar and is pulled in there, letter by letter; then it comes out again all over the skin, from the brow down, and the grass under the feet goes with it. */
    private static void hex(MagicMesh m, float t, float dur, float len) {
        CurseBody.foe("withering_hex", t, 0, len); CurseBody.Man f = CurseBody.FOE; float hx = f.at[0][0] + f.down[0][0] * .22f, hy = f.at[0][1] + f.down[0][1] * .22f, hz = f.at[0][2] + f.down[0][2] * .22f; boolean me = own(m);
        float head = 1.02f * smooth((t - 1.2f) / 5.4f), shut = smooth((t - 6.2f) / 1.8f), drawn = (float) Math.pow(clamp((t - 7.4f) / 9.5f), 1.4f) * 1.08f, left = 1 - smooth((t - dur + 9) / 8); int N = m.some(me ? 28 : 34, 20);
        for (int i = 0; i < N; i++) {
            float s0 = (i + .5f) / N, s = s0 + drawn, g = clamp((head - s0) * N / 4f); if (g <= 0 || s >= 1) continue; line(s, len, hx, hy, hz, mix(1.25f, .47f, shut), me); System.arraycopy(P, 0, Q, 0, 3); line(Math.min(1, s + .01f), len, hx, hy, hz, mix(1.25f, .47f, shut), me);
            float big = s < .55f ? mix(me ? .16f : .26f, me ? .74f : .92f, smooth(s / .40f)) : mix(.92f, .62f, smooth((s - .55f) / .12f)); big *= (1 - .52f * shut * smooth((s - .50f) / .1f)) * (.80f + .4f * rnd(i, 11)); float end = smooth((1 - s) / .05f); if (end < .1f) continue;
            float tx = P[0] - Q[0], ty = P[1] - Q[1], tz = P[2] - Q[2], a = ex(m) - Q[0], c = ez(m) - Q[2], l = Math.max(.01f, len(a, 0, c)), rx = c / l, rz = -a / l, along = (tx * rx + tz * rz) / Math.max(1e-4f, len(tx, 0, tz)); float lean = .22f * (rnd(i, 12) - .5f) + .35f * clamp(ty * 30) * along;      // the letters turn their face to whoever looks, and hang crooked on the line
            page(Q[0], Q[1] - .4f * big + .05f * sin(t * .5f + i * 1.3f), Q[2], rx * cos(lean), sin(lean), rz * cos(lean), -rx * sin(lean), cos(lean), -rz * sin(lean)); letter(m, i * 5 + 3, big * end, g, .35f + .65f * Math.max(1 - clamp((t - 2 - 5 * s0) / 5), smooth((s - .9f) * 12)), true);
            if (i % 3 == 0 && g >= 1) for (int q = 0; q <= 3; q++) { float e = q / 3f; pt(Q[0] + .06f * sin(t * .4f + i + e * 3), Q[1] - .45f * big - .55f * big * e, Q[2], .028f * big * (1.4f - e), q == 0 ? OCHRE : WINE); if (q == 3) hard(m); }      // it drips
        }
        float in = t - 7.2f; if (in > 0) { bruised(m, f, in, left, 60, 8); written(m, f, in, .16f, 1.72f, .150f, clamp((t - 24) / 10), left, 4, 0); dead(m, len, 0, 1.7f, smooth((in - 7) / 14), left, 21); if (t > 33) scabs(m, t - 33, f.at[1][0], 2.1f, 0, .45f, 1.5f, 22, 5, 47); scabs(m, in - 9, f.at[1][0], 1.0f, f.at[1][2], .34f, 1.1f, 26, 15, 41); }
        if (in > 2) yoke(m, f, t, in - 2, left, me);
        CurseBody.Man b = CurseBody.ME; hand(m, b, t - .5f, 1 - smooth((t - 22) / 8), .55f, me);                                        // what he says also stays on his own hand
    }
    /** The last word does not go in. It sits down on his neck, taller than he is, and stays there; that is the weight he now carries. */
    private static void yoke(MagicMesh m, CurseBody.Man f, float t, float u, float left, boolean me) {
        float g = clamp(u / 7), press = .16f * smooth((u - 6) / 16), beat = .5f + .5f * sin(t * .42f), x = f.at[1][0] - f.down[1][0] * .02f, y = f.at[1][1], z = f.at[1][2], a = ex(m) - x, c = ez(m) - z, l = Math.max(.01f, len(a, 0, c)), rx = c / l, rz = -a / l, big = 2.15f, lean = -.16f + .05f * sin(t * .19f); if (t > 45) return;
        float heat = Math.max(1 - u / 9, .30f + .25f * beat);
        for (int o = 0; o < 3; o++) for (int i = 0; i < WORD.length; i++) { float k = clamp(g * WORD.length * 1.05f - i * .95f); float off = Math.max(0, t - 31 - 1.1f * (i > 4 ? i - 4 : i > 0 ? i : 3.4f)), tip = lean + (i % 2 == 0 ? -1 : 1) * .07f * off, dn = .035f * off * off, thin = 1 - smooth((off - 3) / 6); if (k <= 0 || thin <= .02f) continue; page(x, y - .02f - press - Math.min(dn, y - .1f), z, rx * cos(tip), sin(tip), rz * cos(tip), -rx * sin(tip), cos(tip), -rz * sin(tip)); stroke(m, WORD[i], big * (.6f + .4f * thin), (i > 4 ? .022f : i > 2 ? .055f : .085f) * (o == 2 ? .30f : 1), k, o * .010f, o == 0 ? blend(OCHRE, PALE, clamp(heat * 1.6f - .5f)) : o == 1 ? blend(CHAR, WINE, .5f + .5f * heat) : blend(CHAR, 0xFF8A2034, heat), 900 + i * 7, o == 0 ? i > 4 ? .008f : .024f : 0); }
        for (int i = 0, k = m.some(9, 5); i < k; i++) { float q = frac(u * .045f + rnd(i, 71)), s = (rnd(i, 72) - .5f) * .8f * big, h0 = (.35f + .5f * rnd(i, 73)) * big, y0 = y + h0 - .8f * q * q * big; if (u < 4 || y0 < .1f || t > 34) continue; pt(x + rx * s, y0 + .16f, z + rz * s, .006f, WINE); pt(x + rx * s, y0 + .05f, z + rz * s, .022f * (1 - q * .5f), WINE); pt(x + rx * s, y0, z + rz * s, .012f, CHAR); hard(m); }
    }
    /** One letter as tall as a man: a crooked yoke that lies over him from side to side, and claws that hang down from it, the middle one into his nape. Nothing crosses, nothing meets. */
private static final float[][] WORD = {{-.60f, .16f, -.58f, .56f, -.34f, .92f, .02f, 1.0f, .34f, .84f, .56f, .48f, .54f, .10f, .64f, -.26f}, {.0f, .74f, .07f, .44f, -.04f, .16f, .05f, -.12f}, {-.32f, .66f, -.24f, .40f, -.34f, .12f}, {.28f, .60f, .34f, .34f, .24f, .10f}, {-.46f, .06f, -.40f, -.14f, -.47f, -.32f}, {-.66f, .02f, -.72f, -.16f, -.66f, -.34f}, {.16f, .20f, .12f, .02f, .18f, -.12f}};
    /** Where the sentence hangs: s 0 at the mouth, from .55 on round the head. */
    private static void line(float s, float len, float hx, float hy, float hz, float r, boolean me) {
        float a0 = 3.1416f + .95f, X = hx + cos(a0) * r, Z = hz + sin(a0) * r, Y = hy - .10f; if (s < .55f) { float f = s / .55f, g = 1 - f, x0 = me ? .75f : .42f, y0 = me ? 1.18f : 1.56f, z0 = me ? -.62f : -.02f; P[0] = g * g * x0 + 2 * f * g * len * .42f + f * f * X; P[1] = g * g * y0 + 2 * f * g * (me ? 1.0f : 1.35f) + f * f * Y + .16f * sin(f * 9) * g; P[2] = g * g * z0 + 2 * f * g * -3.1f + f * f * Z; }
        else { float f = (s - .55f) / .45f, a = a0 + f * TAU * 1.12f; P[0] = hx + cos(a) * r; P[2] = hz + sin(a) * r; P[1] = Y + .28f * r * sin(a * 1.0f + .8f) + .10f * f; }
    }
    /** Writing on the caster's own right arm, from the fingers up. */
    static void hand(MagicMesh m, CurseBody.Man b, float since, float left, float far, boolean me) {
        if (left <= 0) return; for (int face = 0; face < 4; face++) for (int r = 0; r < 6; r++) for (int c = 0; c < 2; c++) { float d = .97f - .15f * r, up = (1 - d) / Math.max(.01f, far); int id = face * 31 + r * 7 + c * 3 + 500; if (up > 1 || rnd(id, 3) < .12f || rnd(id, 8) > left) continue; float age = since - up * 6; if (age <= 0) continue; skin(b, 2, face, c - .5f + (c == 0 ? .26f : -.26f), d, .008f); letter(m, id, me ? .085f : .115f, clamp(age / 2.5f), Math.max(.25f, 1 - age / 9), false); }
    }

    // ------------------------------------------------------------------ Curse-Worker's Neighbor
    private static void arm(float f, float len, float drop, boolean me) {
        float[] a = CurseBody.ME.at[2], d = CurseBody.ME.down[2]; float l = CurseBody.ME.size[2][1], on = me ? -.03f : .10f, x3 = a[0] + d[0] * (l + on), y3 = a[1] + d[1] * (l + (me ? on : .02f)) + (me ? .085f : .13f), z3 = a[2] + d[2] * (l + on), g = 1 - f, x0 = len + .06f, y0 = 1.80f, z0 = .86f;
        float b0 = g * g * g, b1 = 3 * g * g * f, b2 = 3 * g * f * f, b3 = f * f * f, kink = .16f * (Math.abs(frac(f * 2.5f + .15f) * 2 - 1) - .5f) * Math.min(1, 4 * f * g);
        P[0] = b0 * x0 + b1 * (len - 1.8f) + b2 * (x3 + 2.4f) + b3 * x3; P[1] = Math.max(.10f, b0 * y0 + b1 * 2.5f + b2 * (y3 - .75f) + b3 * y3 + 2.2f * kink - drop * smooth(f * 1.6f) * 2.6f); P[2] = b0 * z0 + b1 * 1.9f + b2 * (z3 + 1.1f) + b3 * z3 + 1.4f * kink;
    }
    /** Somebody has always lived next to the cursed one. It gets up behind him, lays its head beside his and reaches over to the caster, with an arm that has far too many joints; and hands on, swallow by swallow, what it takes from him. Every swallow leaves a row more on the caster's own arm. */
    private static void neighbour(MagicMesh m, float t, float dur, float len) {
        CurseBody.foe("curse_workers_neighbor", t, 0, len); CurseBody.Man f = CurseBody.FOE, b = CurseBody.ME; boolean me = own(m);
        float up = smooth((t - 1) / 8), over = t - 112, left = 1 - smooth((t - dur + 10) / 9), reach = smooth((t - 7) / 6), s = CurseBody.swallow(t), beat = frac(t / 20), lump = t > 19 && t < 112 ? 1 - beat / .42f : -9, size = .078f;
        dead(m, len + .15f, 0, 1.9f, smooth(t / 26), left, 23);
        if (over < 16) {                                                                     // the neighbour itself
            float sink = over > 0 ? 2.8f * smooth((over - 5) / 11) : 0; PaintFigure.rest(); PaintFigure.bend(1, .30f + .10f * s + .03f * sin(t * .13f), .12f * sin(t * .07f), 0); PaintFigure.bend(2, .35f * up - .30f * (1 - up), 0, 0); PaintFigure.bend(3, .10f + .10f * s, -.25f, -.52f * up + .05f * sin(t * .11f)); PaintFigure.bend(4, .22f + .55f * s + .06f * sin(t * .4f), 0, 0);
            PaintFigure.bend(5, -1.30f * up, .10f, -.30f); PaintFigure.bend(6, -.55f, 0, .75f * up); PaintFigure.bend(7, .30f, 0, .20f * sin(t * .15f));
            NEXT.draw(m, len + .44f, DROP + .02f - 2.7f * (1 - up) - sink, .34f, size, -1.5708f, 0, 2.7f * (1 - up) + sink, 99, .06f, 0xFFFFFFFF);
        }
        int J = 26; float drop = over > 0 ? smooth(over / 5) : 0, crumble = over > 0 ? smooth((over - 5) / 10) : 0; if (reach > 0) {
            for (int i = 0; i < J; i++) { float a = i / (float) J, c = (i + 1f) / J; if (a > reach || 1 - a <= crumble + .001f) continue; arm(a, len, drop, me); System.arraycopy(P, 0, Q, 0, 3); arm(c, len, drop, me); float dx = P[0] - Q[0], dy = P[1] - Q[1], dz = P[2] - Q[2], l = Math.max(.02f, len(dx, dy, dz)), fat = 1 + .95f * (float) Math.exp(-Math.pow((a - lump) * 9, 2)); PaintFigure.rest(); JOINT.draw(m, Q[0], Q[1] + DROP, Q[2], Math.min(l / 6.2f, .062f) * mix(1.15f, me ? .42f : .85f, a) * fat, (float) Math.atan2(dx, dz), -(float) Math.asin(clamp((dy / l + 1) / 2) * 2 - 1), -99, 99, .1f, 0xFFFFFFFF); }
            if (crumble <= 0) { arm(reach, len, drop, me); System.arraycopy(P, 0, Q, 0, 3); arm(reach - .03f, len, drop, me); float dx = Q[0] - P[0], dy = Q[1] - P[1], dz = Q[2] - P[2], l = Math.max(.02f, len(dx, dy, dz)), grip = smooth((t - 13) / 3) * (1 - smooth(over / 2)); PaintFigure.rest(); for (int k = 0; k < 4; k++) { PaintFigure.bend(1 + 2 * k, .20f + (me ? .95f : .60f) * grip + .10f * sin(t * .3f + k * 1.4f), (k - 1.5f) * .16f * (1 - grip), 0); PaintFigure.bend(2 + 2 * k, .25f + (me ? 1.15f : .85f) * grip + .08f * sin(t * .3f + k), 0, 0); } PaintFigure.bend(9, .3f * grip, .3f, 0); HAND.draw(m, Q[0], Q[1] + DROP, Q[2], me ? .017f : .058f, (float) Math.atan2(dx, dz), -(float) Math.asin(dy / l) * .6f, -99, 99, .1f, 0xFFFFFFFF); }
            for (int i = 0, k = m.some(30, 16); i < k && drop <= .3f; i++) { float q = frac((i + .5f) / k + .0022f * t + .10f * ((int) (t / 20) + smooth(beat / .42f))), g = q * reach; if (q > .97f) continue; arm(g, len, drop, me); System.arraycopy(P, 0, Q, 0, 3); arm(g + .01f, len, drop, me); float dx = P[0] - Q[0], dy = P[1] - Q[1], dz = P[2] - Q[2], l = Math.max(1e-4f, len(dx, dy, dz)), hot = (float) Math.exp(-Math.pow((q - lump) * 7, 2)); dx /= l; dy /= l; dz /= l;      // the letters crawl along it, and rise off the skin where the swallow goes by
                float x = ex(m) - Q[0], y = ey(m) - Q[1], z = ez(m) - Q[2], vx = y * dz - z * dy, vy = z * dx - x * dz, vz = x * dy - y * dx, n = Math.max(1e-3f, len(vx, vy, vz)), e = Math.max(.01f, len(x, y, z)), th = (.10f + .10f * hot) * mix(1.1f, me ? .6f : .9f, q), sg = vy < 0 ? -1 : 1, h = (.20f + .26f * hot) * mix(1.25f, me ? .5f : .9f, q); page(Q[0] + x / e * th, Q[1] + y / e * th - .45f * h, Q[2] + z / e * th, dx * sg, dy * sg, dz * sg, sg * vx / n, sg * vy / n, sg * vz / n); letter(m, i * 11 + 1, h, 1, .15f + .85f * hot, hot > .15f); }
            if (over > 5) scabs(m, over - 5, len * .5f, .5f, .7f, len * .42f, .7f, 40, 9, 71);
        }
        float worn = 1 - smooth((t - dur + 9) / 8); bruised(m, f, t - 4, worn, 90, 11); written(m, f, t - 5, .045f, 1.42f, .135f, .4f, worn, 1, 50);
        int beats = Math.max(0, Math.min(5, (int) ((t + 12) / 20))); hand(m, b, 99, over > 0 ? 1 - smooth((over - 2) / 12) : t > 15 ? 1 : 0, .12f + .17f * beats, me);
    }

    // ------------------------------------------------------------------ Curse Epidemic
    static final float PALM = 8;
    /** When the writing has crept to a place. */
    static float reach(float x, float z) { return PALM + len(x, 0, z) * 1.05f; }
private static final int LINES = 10;
    private static final float[] TRUNK = {.42f, 1.75f, 3.45f, 5.62f}, FORK = {0, .62f, -.50f};
    /** Where a line leaves the one it came out of. */
    private static float leaves(int i) { return i < 4 ? 0 : i < 8 ? 2.2f + 2.4f * rnd(i, 106) : 4.6f + 2.2f * rnd(i, 106); }
    /** One of the lines on the ground, d blocks from the palm: four go out from it, crooked, and they fork like water. */
    private static void row(int i, float d) { int k = i % 4; float o = Math.max(0, d - leaves(i)), a = TRUNK[k] + .26f * sin(d * .42f + k * 2.1f) * Math.min(1, d / 4) + FORK[i / 4] * (1 + .4f * rnd(i, 107)) * o / (o + 2.6f) * (k % 2 == 0 ? 1 : -1) + (i < 4 ? 0 : .10f * sin(d * .7f + i) * Math.min(1, o)); P[0] = .55f + cos(a) * d; P[1] = 0; P[2] = .30f + sin(a) * d; }
    /** He takes the curse off his own face and lays it into the ground. It runs out in lines of writing; where they have passed, the ground lets go of its skin: strips of it stand up, higher than a house, written all over inside. Who is reached is written on from the feet up, and hands it on. At the end everything is dry and falls off. */
    private static void plague(MagicMesh m, float t, float dur, float R) {
        boolean me = own(m); CurseBody.Man b = CurseBody.ME; float u = t - PALM, end = t - (dur - 26), wide = 1 - smooth((end - 12) / 12);
        if (t > 1 && t < 40) { for (int r = 0; r < 4; r++) for (int c = 0; c < 4; c++) { float age = t - 1 - .5f * r, go = smooth((t - 6 - .4f * r) / 2); if (age <= 0 || go > .8f || own(m) && (c == 1 || c == 2)) continue; skin(b, 0, 0, (c - 1.5f) * (own(m) ? .42f : .25f) + .08f * (rnd(r * 4 + c, 109) - .5f), .24f + .22f * r + .10f * rnd(r * 4 + c, 110), .012f); letter(m, r * 7 + c * 3 + 11, .09f + .05f * rnd(r * 4 + c, 108), clamp(age / 2) * (1 - go), .8f, false); } }
        if (u > 0) for (int i = 0; i < LINES; i++) {
            float L = R * (.66f + .34f * rnd(i, 102)), go = Math.min(L, u / 1.05f), from = Math.max(leaves(i), end > 0 ? L * smooth((end - 6) / 18) : 0); if (go < from + .3f) continue;
            for (int k = 0, c = m.some(26, 14); k < c; k++) { float q = rnd(k, 103 + i), d = leaves(i) + .15f + (L - leaves(i)) * (k + q) / c, rot = smooth((t - creep(d) + 4) / 14); if (d > go || d < from || rot <= 0 && k % 4 > 0) continue; row(i, d); float e = 2 * rnd(k, 104 + i) - 1, w = (.20f + (.55f + .05f * d) * rot) * e * 1.3f, a = TAU * rnd(k, 105 + i); pixel(m, P[0] + cos(a) * w, P[2] + sin(a) * w, k % 3 == 0 ? .1875f + .3125f * rot : .125f + .25f * rot, clamp(Math.abs(e) * .8f + .25f * (1 - rot) + .05f), k + i * 50, .001f * (i % 5)); }
            int N = Math.max(2, Math.round((L - leaves(i)) * m.some(44, 30) / 100f)); for (int k = 0; k < N; k++) { float d = Math.max(.8f, leaves(i) + .5f) + (L - Math.max(.8f, leaves(i) + .5f)) * (k + .3f + .4f * rnd(k, 105 + i)) / N, age = (go - d) * 1.05f; if (age <= 0 || d < from) continue; row(i, d); System.arraycopy(P, 0, Q, 0, 3); row(i, d + .1f); float dx = P[0] - Q[0], dz = P[2] - Q[2], l = Math.max(1e-3f, len(dx, 0, dz)), h = (.62f + .055f * d) * (.75f + .5f * rnd(k, 108 + i)), hop = (t - creep(d)) / 7; float lift = hop > 0 && hop < 1 ? sin(3.1416f * hop) : 0; page(Q[0], .022f + .55f * lift, Q[2], -dz / l, 0, dx / l, dx / l * cos(1.2f * lift), sin(1.2f * lift), dz / l * cos(1.2f * lift)); if (lift <= 0) { ny = 1; nx = nz = 0; } letter(m, i * 17 + k * 5, h, clamp(age / 3), Math.max(Math.max(1 - age / 10, lift), hop > 1 ? .5f * (1 - clamp((hop - 1) / 3)) : 0) * (1 - clamp(end / 8)), lift > 0); }      // when the rot has come so far, the letters there hop up out of the ground
        }
        if (u > 0) for (int i = 0, k = m.some(SOD.length, 4); i < k; i++) { float[] q = SOD[i]; float up = (t - creep(q[1] - 1.2f)) / 17, sc = q[2]; if (up > 0) sod(m, (q[1] + 1.6f) * cos(q[0]) * R / 14, (q[1] + 1.6f) * sin(q[0]) * R / 14, q[0] + 3.1416f + q[3], sc, up, t, end - 1.2f * i, i); }
        int n = CurseBody.there("curse_epidemic", 5); for (int who = 0; who < n; who++) { CurseBody.foe("curse_epidemic", t, who, 0); CurseBody.Man f = CurseBody.FOE; float x = CurseBody.x(CurseBody.FX, who), z = CurseBody.z(CurseBody.FZ, who), in = t - reach(x, z); if (in <= 0) continue; float left = 1 - smooth((end - 10) / 12); bruised(m, f, in - 3, left, 120 + who, 2); written(m, f, in, .085f, 0, .23f, .5f, left, 1, 300 + who * 7); }
        if (n > 1) for (int j = Math.max(0, (int) ((t - LEAP - 23) / APART)); LEAP + APART * j < Math.min(t, dur - 30); j++) { float q = (t - LEAP - APART * j) / 12; if (q >= 1.9f) continue; int A = j % n, B = (j + 1) % n; float x0 = CurseBody.x(CurseBody.FX, A), z0 = CurseBody.z(CurseBody.FZ, A), x1 = CurseBody.x(CurseBody.FX, B), z1 = CurseBody.z(CurseBody.FZ, B);
            for (int i = 0, k = m.some(6, 4); i < k; i++) { float g = clamp(q - .09f * i); if (g <= 0 || g >= 1) continue; float e = g * g * (3 - 2 * g), X = mix(x0, x1, e), side = .55f * sin(i * 2.4f), Y = 1.2f + (6.5f + 1.5f * rnd(i, 140)) * g * (1 - g), Z = mix(z0, z1, e) + side, c = ex(m) - X, v = ez(m) - Z, l = Math.max(.01f, len(c, 0, v)), tip = 1.2f * sin(i * 3 + t * .5f); page(X, Y, Z, v / l * cos(tip), sin(tip), -c / l * cos(tip), -v / l * sin(tip), cos(tip), c / l * sin(tip)); letter(m, i * 7 + j, .75f + .3f * rnd(i, 141), 1, .95f, true); }
            float hit = q - 1; if (hit > 0) for (int i = 0; i < 7; i++) { float a = TAU * rnd(i, 142 + j), d = .3f + 1.2f * ease(hit * 1.4f) * rnd(i, 143); bit(m, x1 + cos(a) * d, Math.max(.05f, 1.3f + 1.6f * hit * rnd(i, 144) - 3.2f * hit * hit), z1 + sin(a) * d, .07f * (1 - hit * .8f), i % 2 == 0 ? WINE : OCHRE); } }      // it jumps over to the next one, letter after letter, and splashes on him
    }
    static final float LEAP = 34, APART = 15;
    /** The slow rot behind the quick writing: when the ground at a distance lets go. */
    static float creep(float d) { return PALM + 3 + 7.2f * Math.max(0, d - 2.5f); }
    /** angle, distance of the free end, size, how far it is turned away: one lets go after the other */
    private static final float[][] SOD = {{-.56f, 3.9f, .058f, 1.0f}, {2.5f, 4.4f, .062f, -.9f}, {.86f, 5.2f, .068f, -1.1f}, {-1.75f, 6.6f, .070f, .8f}, {-.17f, 8.2f, .080f, -.85f}, {.28f, 10.6f, .086f, 1.0f}};
    /** One strip of the skin of the ground: a thick sod, grass above, wet earth below. The rot loosens its near end, it comes up and rolls over backwards like skin from a burn; the writing sits in the flesh of it as open wounds. Roots tear, crumbs fall. */
    private static void sod(MagicMesh m, float x, float z, float a, float size, float up, float t, float end, int id) {
        float ca = cos(a), sa = sin(a), gone = smooth((end - 2) / 14), seg = 5 * size, X = 0, Y = 0, last = 0, pull = ease(up) + .05f * sin(t * .23f + id * 2) * clamp(up - .3f), thick = 4.7f * size; int K = 10; if (gone >= 1) return;
        PaintFigure.rest(); for (int i = 0; i < K; i++) { float f = (i + .5f) / K, ang = smooth(pull * 2.0f - 1.0f * (1 - f)) * (.12f + 4.6f * f * (.30f + .80f * f) + .5f * rnd(id, 115) * f) * (1 - .55f * gone); PaintFigure.bend(i, last - ang, 0, .05f * sin(i * 2 + id)); SN[i] = ang; SX[i] = X; SY[i] = Y; X += cos(ang) * seg; Y += sin(ang) * seg; last = ang; } SX[K] = X; SY[K] = Y; SN[K] = last;
        for (int i = 0; i < 7; i++) if (rnd(i + id * 12, 125) > gone) { float d = X * .1f + 2.9f * (i + .5f) / 7 * size / .062f, e = size * 13 * (rnd(i + id * 12, 123) - .5f); if (d * 1.1f > 3.1f * clamp(up * 3)) continue; float D = 3.1f * size / .062f - d; ground(m, x + ca * D - sa * e - .25f, z + sa * D + ca * e - .25f, i % 2 == 0 ? .625f : .5f, i % 3 == 0 ? 0xFF3A2416 : i % 3 == 1 ? 0xFF4C3020 : 0xFF28160E, i, .012f); }      // the hole
        TURF.draw(m, x, DROP + .012f - 1.1f * gone, z, size, 1.5708f - a, 0, .012f + 1.1f * gone, 99, .03f, blend(0xFFFFFFFF, 0xFFA79C90, clamp(end / 12)));
        for (int i = 2; i < K; i += 3) { float age = up * 17 - (K - i) * 1.3f - 3; if (age <= 0 || gone > .3f) continue; float C = cos(SN[i]), S = sin(SN[i]), e = .5f * seg, px = SX[i] + C * e + S * (thick + .012f), py = SY[i] + S * e - C * (thick + .012f), off = (rnd(i, 116 + id) - .5f) * 3 * size; if (py < .05f) continue; page(x + ca * px - sa * off, py - .3f * seg, z + sa * px + ca * off, -sa, 0, ca, -ca * C, -S, -sa * C); nx = ca * S; ny = -C; nz = sa * S; ox += ca * C * seg * .9f; oy += S * seg * .9f + .3f * seg; oz += sa * C * seg * .9f; float beat = .5f + .5f * sin(t * .3f - i * .5f + id); wound(m, id * 13 + i * 3, 9.5f * size, clamp(age / 4), Math.max(.35f + .3f * beat, 1 - age / 9) * (1 - clamp(end / 8))); }
        for (int i = 0; i < 5; i++) { int k = 2 + i + i / 3; if (up < .25f || gone > .4f || k > K) continue; float C = cos(SN[k]), S = sin(SN[k]), off = (i % 2 == 0 ? 1 : -1) * size * (2 + 5 * rnd(i, 117 + id)), px = SX[k] + S * thick, py = SY[k] - C * thick, long_ = (.35f + .5f * rnd(i, 118 + id)) * size / .062f; for (int q = 0; q <= 2; q++) { float f = q / 2f, X0 = px + S * long_ * .45f * f + .05f * sin(t * .3f + i + f * 4) * f, Y0 = py - C * long_ * .45f * f - long_ * .75f * f * f, off0 = off + .12f * f * sin(i * 3 + f * 5); pt(x + ca * X0 - sa * off0, Math.max(.02f, Y0), z + sa * X0 + ca * off0, .026f * (1 - .8f * f), i % 3 == 0 ? 0xFFA08058 : i % 3 == 1 ? 0xFF6E4E32 : 0xFF3C2618); } hard(m); }      // roots
        for (int i = 0, k = m.some(7, 4); i < k; i++) { float q = up * 17 - 2 - 2.4f * i; if (q < 0 || gone > .8f) continue; q = q % 22; int j = 3 + i % 7; float v = SY[j] - .02f - .035f * q * q; if (v < .04f) { if (q > 14) continue; v = .04f; } float off = size * 13 * (rnd(i, 119 + id) - .5f), px = SX[j] + sin(SN[j]) * thick + .01f * q; bit(m, x + ca * px - sa * off, v, z + sa * px + ca * off, .035f + .04f * rnd(i, 120), i % 3 == 0 ? 0xFF6B4A2C : i % 3 == 1 ? 0xFF432A1A : 0xFF2A1810); }
        if (end > 2) for (int i = 0; i < 8; i++) { float q = end - 2 - rnd(i, 130 + id) * 6; if (q <= 0) continue; int j = 1 + i; float off = size * 13 * (rnd(i, 131 + id) - .5f), v = Math.max(.05f, SY[j] - .02f * q * q); bit(m, x + ca * SX[j] - sa * off, v, z + sa * SX[j] + ca * off, .10f * (1 - smooth((q - 10) / 8)), i % 2 == 0 ? 0xFF6E6458 : 0xFF4A3626); }
    }
    /** A letter as an open wound: a pale torn lip, wet dark red, and a line that shines. */
    private static void wound(MagicMesh m, int which, float s, float grow, float heat) { float[][] L = ABC[Math.floorMod(which * 7 + which / 9, 9)]; for (int i = 0; i < L.length; i++) { float g = clamp(grow * L.length - i); if (g <= 0) continue; stroke(m, L[i], s, .10f, g, .002f, blend(0xFF9A6A50, 0xFFE0B48A, heat), which * 5 + i, .05f); stroke(m, L[i], s, .10f, g, .008f, blend(0xFF2A060C, 0xFF7C1424, heat), which * 5 + i, 0); } }
    private static final float[] SX = new float[12], SY = new float[12], SN = new float[12];
}
