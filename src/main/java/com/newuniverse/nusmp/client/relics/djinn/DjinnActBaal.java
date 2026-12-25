package com.newuniverse.nusmp.client.relics.djinn;

import com.newuniverse.nusmp.client.relics.djinn.DjinnMeshes.Piece;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * Baal, lightning (tools/blender/djinn/act_baal.py): the lance is lifted, a bolt strikes its tip and runs down the shaft, the plates clamp on white-hot from the struck arm outward, the wheel spins up
 * behind the back and its eight drums are struck one after another. Dismissed, the plates turn to light and are pulled into the fist.
 */
final class DjinnActBaal extends DjinnAct {
    private static final float STRIKE = 7f, WHEEL = 18f, WINGS = 20f, DRUMS = 23f;
    private static final int HOT = 0xE4F2FF, BLUE = 0x2A6CFF, PALE = 0x86B8FF;
    private static final float[][] BOLTS = {{0f, 1.4f}, {1.4f, 2.6f}, {3.2f, 4.6f}, {4.6f, 6f}};      // one strike, flickering
    private final Vector3f a = new Vector3f(), b = new Vector3f(), p = new Vector3f(), q = new Vector3f();

    DjinnActBaal() {
        early = 15f;
        plate(Piece.PAULDRON_R, 3, 20); plate(Piece.VAMBRACE_R, 6, 22); plate(Piece.GAUNTLET_R, 9, 24); plate(Piece.CREST, 12, 18);
        plate(Piece.CHEST, 9, 17); plate(Piece.PAULDRON_L, 11, 14); plate(Piece.BELT, 12, 14); plate(Piece.VAMBRACE_L, 13, 12); plate(Piece.GAUNTLET_L, 15, 10);
        plate(Piece.GREAVE_R, 15, 10); plate(Piece.GREAVE_L, 17, 8); plate(Piece.HELM, 18, 11); plate(Piece.EARS, 20, 8); plate(Piece.HORN_L, 22, 7); plate(Piece.HORN_R, 22, 7);
    }

    @Override float end() { return 47f; }

    /** The dismissal's clock for what leaves last: the weapon and the light in the fist. */
    private float last(Clock c) { return c.halfGoes ? c.off + (c.fullGoes ? 0f : early) : Clock.NEVER; }

    @Override float weapon(Clock c) {
        float y = clamp((last(c) - 27f) / 5f);
        return c.half <= 0f ? 0f : ease(clamp(c.half / 7f)) * (1f - y * y);
    }

    private static float raise(float t, float in, float hold, float out) { return t < 0f ? 0f : ease(clamp(t / in)) * (1f - ease(clamp((t - in - hold) / out))); }

    @Override void turn(Clock c, Limb limb, float[] o) {
        float up = Math.max(raise(c.half, 5f, 5f, 8f) * 0.55f, Math.max(raise(c.full, 6f, 8f, 12f), raise(c.off, 6f, 22f, 9f) * 0.9f));
        o[0] = limb == Limb.HEAD ? -14f : -100f;                               // the arm straight ahead: a held weapon then points at the sky
        o[1] = o[2] = 0f;
        o[3] = limb == Limb.OFF_ARM ? 0f : up;
    }

    @Override void plate(Pieces g, Piece piece, float arrived, float leaving, Matrix4f limb, Clock c) {
        float x = arrived / 6f, y = leaving / 6f, k = 1f, heat = 0f;
        if (x < 2.2f) {
            heat = clamp(1.25f - x * 0.6f);                                    // it arrives white-hot and cools into metal
            heat *= heat;
            if (x < 1f) k = 1.45f - 0.45f * back(x);                           // clamps on from outside, bounces once
        }
        if (y > -0.7f) heat = Math.max(heat, clamp(y + 0.7f) * 1.2f);
        if (y >= 1f) return;
        M.set(limb);
        if (y > 0f) {                                                          // it turns to light and is pulled into the fist
            float e = y * y;
            k = 1f - e;
            limb.getTranslation(p).lerp(BODY.fist, e);
            M.setTranslation(p.x, p.y - 7f * sin((float) Math.PI * e), p.z).rotateY(200f * e * RAD);
        }
        g.put(piece, M, k, 1f, heat, 1f);
    }

    @Override void back(Pieces g, Clock c, boolean detail, float beat, boolean fold) {
        float w = c.full - WINGS, off = c.fullGoes ? c.off : 0f;
        float shut = clamp(off / 9f);
        shut *= shut;
        if (w > 0f && off < 11f) {                                             // furled behind the back, thrown open; furled again
            float op = back(clamp(w / 14f)) * (1f - shut), bt = beat * clamp((w - 14f) / 10f), heat = clamp(1f - w / 14f);
            float lift = lerp(-62f, fold ? 8f : 36f, op) + (fold ? 0f : bt), sweep = lerp(74f, fold ? 62f : 20f, op), bend = lerp(150f, fold ? 120f : 62f, op) - (fold ? 0f : bt * 0.6f);
            wings(g, lift, sweep, bend, 8.8f, Math.min(1f, w / 4f) * (1f - clamp((off - 7f) / 4f)), heat * heat + shut);      // hinged on the wheel's hub, behind it
        }
        float s = c.full - WHEEL, y = clamp((off - 10f) / 8f);
        if (s <= 0f || y >= 1f) return;
        float x = clamp(s / 9f), cool = clamp(1f - s / 12f);
        M2.set(BODY.body).translate(0f, 3f, 5f).rotateZ((22.5f + 300f * (1f - ease(x)) + c.now * 0.6f - 260f * y * y) * RAD).scale(Math.max(0.01f, back(x) * (1f - y * y)));
        g.put(Piece.BACKDROP, M2, 1f, 1f, cool * cool + y, 1f);
        if (!detail) return;
        for (int i = 0; i < 8; i++) {                                          // the drums are struck round the wheel, and go out the other way round
            float d = c.full - DRUMS - i * 1.6f, out = clamp((off - (7 - i) * 1.1f) / 4f), k = (1.7f - 0.7f * back(clamp(d / 5f))) * (1f - out);
            if (d <= 0f || k <= 0.01f) continue;
            float hit = Math.max(clamp(1f - d / 7f), clamp(1f - ((c.now - i * 1.6f + 48f) % 48f) / 7f));       // afterwards a beat walks round them
            M.set(M2).rotateZ(i * 45f * RAD).translate(0f, -14.6f, 0f).scale(k).translate(0f, 14.6f, 0f);
            g.put(Piece.DRUM, M, 1f, 1f, hit * hit + out, 0.35f + 0.75f * hit);
        }
    }

    // ================================================================ the lightning
    /** A crooked bolt of square bars from {@code a} to {@code b}: a white core with blue light round it. */
    private void zig(DjinnSolid x, int seed, Vector3f from, Vector3f to, int n, float amp, float w, float alpha) {
        p.set(from);
        for (int i = 1; i <= n; i++) {
            q.set(from).lerp(to, i / (float) n);
            if (i < n) q.add(noise(seed + i * 3) * amp, noise(seed + i * 3 + 1) * amp * 0.3f, noise(seed + i * 3 + 2) * amp);
            x.bar(false, HOT, alpha, p, q, w);
            x.bar(true, BLUE, alpha, p, q, w * 2.6f);
            p.set(q);
        }
    }

    /** Short arcs crawling over the body, or over the weapon arm only. */
    private void arcs(DjinnSolid x, float t, float from, float to, int n, int seed, boolean arm) {
        if (t < from || t > to + 1.7f) return;
        for (int i = 0; i < n; i++) {
            float start = from + (to - from) * i / n;
            if (t < start || t >= start + 1.7f) continue;
            int s = seed + i * 40;
            if (arm) {
                float side = BODY.mainRight ? 1f : -1f;
                (BODY.mainRight ? BODY.armR : BODY.armL).transformPosition(-3.6f * side, 3f + 6f * noise(s), -3f, a);
                b.set(a).add(0.5f + 2.5f * noise(s + 1), 6f, 1.5f + 2.5f * noise(s + 2));
            } else {
                float th = 3.14f * noise(s), y = 5.5f + 14.5f * noise(s + 1);
                a.set(cos(th) * 7f, y, sin(th) * 5f);
                b.set(cos(th + 0.8f) * 7.5f, y + 7f * noise(s + 2), sin(th + 0.8f) * 5.5f);
            }
            zig(x, s + 3, a, b, 4, 1.4f, 0.22f, 1f);
        }
    }

    private void sparks(DjinnSolid x, float t, int n, int seed, float ox, float oy, float oz, float speed) {
        if (t < 0f || t >= 16f) return;
        for (int i = 0; i < n; i++) {
            int s = seed + i * 7;
            float y = oy + (-0.85f + 0.65f * noise(s + 1)) * speed * t + 0.09f * t * t;
            M.translation(ox + noise(s) * speed * t, Math.min(y, 23.6f), oz + noise(s + 2) * speed * t).rotateY(t * 25f * RAD);
            x.cube(false, i % 2 == 0 ? HOT : PALE, 1f, M, (0.48f + 0.22f * noise(s + 3)) * (1f - t / 16f));
        }
    }

    @Override void element(DjinnSolid x, Clock c, boolean own) {
        float st = c.full - STRIKE, last = last(c);
        Vector3f tip = BODY.tip, fist = BODY.fist;
        for (int i = 0; i < 4; i++) {
            float t0 = BOLTS[i][0], t1 = BOLTS[i][1];
            if (st < t0 || st >= t1) continue;
            float alpha = 1f - 0.55f * (st - t0) / (t1 - t0);
            int s = 1000 + i * 100;
            a.set(tip.x + 16f * noise(s), -130f, tip.z + 10f * noise(s + 1));
            zig(x, s + 2, a, tip, 16, 4.5f, i < 2 ? 0.6f : 0.42f, alpha);
            a.lerp(tip, 0.45f);
            b.set(a).add(noise(s + 60) < 0f ? -26f : 26f, 24f, 8f);
            zig(x, s + 61, a, b, 5, 4f, 0.36f, alpha);
        }
        if (st >= 0f && st < 6f) zig(x, 1500 + (int) st * 30, tip, fist, 7, 2.2f, 0.3f, 1f);
        arcs(x, c.half, 1f, 14f, 9, 2000, true);
        arcs(x, st, 1f, 32f, 30, 3000, false);
        arcs(x, c.off, 2f, 28f, 20, 5000, false);

        float sigil = Math.max(clamp(c.full / 5f) * (1f - clamp((st - 24f) / 10f)), clamp(c.off / 4f) * (1f - clamp((c.off - 28f) / 5f)) * 0.8f);
        if (sigil > 0.02f) {                                                   // an eight-point star and two rings on the ground
            float k = c.off < 0f ? 0.4f + 0.6f * back(clamp(c.full / 6f)) : 1f - 0.85f * clamp((c.off - 22f) / 8f), turn = c.now * 3f * RAD;
            for (int glow = 0; glow < 2; glow++) {
                boolean g = glow == 1;
                int rgb = g ? BLUE : PALE;
                float w = g ? 0.7f : 0.28f;
                x.ring(g, rgb, sigil, 23.4f, 17f * k, w, 24, turn);
                x.ring(g, rgb, sigil, 23.4f, 20f * k, w, 24, turn);
                for (int i = 0; i < 16; i++) {
                    float at = turn + (i / 2 * 45f + 22.5f) * RAD, z = i % 2 == 0 ? 4.19f * k : -4.19f * k, cs = cos(at), sn = sin(at), x0 = 2.98f * k, x1 = 15.42f * k;
                    x.bar(g, rgb, sigil, cs * x0 + sn * z, 23.4f, sn * x0 - cs * z, cs * x1 - sn * z, 23.4f, sn * x1 + cs * z, w);
                }
            }
        }
        if (st >= 0f && st < 12f) {
            float r = 10f * (0.4f + 4.2f * ease(st / 12f));
            x.ring(false, HOT, 1f - st / 12f, 22.8f, r, 0.5f, 24, 0f);
            x.ring(true, BLUE, 1f - st / 12f, 22.8f, r, 1.4f, 24, 0f);
        }
        sparks(x, st, 34, 7000, tip.x * 0.4f, 2f, 0f, 2.4f);
        sparks(x, last - 30f, 12, 8000, fist.x, fist.y, fist.z, 1.3f);
        float born = c.half >= 0f ? clamp(1.3f - c.half / 7f) : 0f;               // the lance is drawn out of a spark, and all of it ends in one
        float ball = 0.9f * born * born + (st < 0f ? 0.8f * clamp((c.full - 1f) / 5f) : 0f) + 1.5f * clamp((last - 6f) / 14f) * (1f - clamp((last - 28f) / 3f));
        if (ball > 0.02f) {
            M.translation(fist).rotateZ(c.now * 23f * RAD).rotateX(c.now * 17f * RAD);
            x.cube(false, HOT, 1f, M, 1.6f * ball);
            x.cube(true, BLUE, 1f, M, 2.6f * ball);
        }
    }
}
