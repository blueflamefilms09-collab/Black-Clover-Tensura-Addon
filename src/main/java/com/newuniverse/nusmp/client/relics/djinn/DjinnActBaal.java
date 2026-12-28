package com.newuniverse.nusmp.client.relics.djinn;

import net.minecraft.client.model.PlayerModel;
import com.newuniverse.nusmp.client.relics.djinn.DjinnMeshes.Piece;
import com.newuniverse.nusmp.relics.djinn.Djinn;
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

    // ================================================================ flying: on wings of thunder, the legs trailing
    @Override boolean flies() { return true; }
    @Override float lean(float pace) { return 6f + 44f * pace; }

    @Override void fly(PlayerModel<?> m, float[] w, boolean right) {
        DjinnActClient.turn(m.rightLeg, (10f + 12f * w[1]) * RAD, 0f, 0.04f, w[0]);
        DjinnActClient.turn(m.leftLeg, (22f + 8f * w[1]) * RAD, 0f, -0.04f, w[0]);
        m.rightPants.copyFrom(m.rightLeg);
        m.leftPants.copyFrom(m.leftLeg);
        m.head.xRot -= lean(w[1]) * 0.7f * w[0] * RAD;
        m.hat.copyFrom(m.head);
    }

    @Override void back(Pieces g, Clock c, boolean detail, float beat, boolean fold) {
        float w = c.full - WINGS, off = c.fullGoes ? c.off : 0f;
        float shut = clamp(off / 9f);
        shut *= shut;
        float stay = Math.max(passes(w), clamp(BODY.swim * 2f));                // he has no wings in Magi: they are there when he arrives and when he flies
        if (w > 0f && off < 11f && stay > 0.01f) {                                             // furled behind the back, thrown open; furled again
            float op = back(clamp(w / 14f)) * (1f - shut) * stay, bt = beat * clamp((w - 14f) / 10f), heat = clamp(1f - w / 14f);
            float lift = lerp(-62f, fold ? 8f : 36f, op) + (fold ? 0f : bt), sweep = lerp(74f, fold ? 62f : 20f, op), bend = lerp(150f, fold ? 120f : 62f, op) - (fold ? 0f : bt * 0.6f);
            wings(g, lift, sweep, bend, 8.8f, Math.min(1f, w / 4f) * (1f - clamp((off - 7f) / 4f)) * stay, heat * heat + shut);      // hinged on the wheel's hub, behind it
        }
        float grown = clamp(w / 10f) * (1f - clamp((off - 4f) / 7f));
        if (detail && grown > 0.01f) {                                          // the scaled tail, five links that follow one another (the older blocky set has none)
            M.set(BODY.body).translate(0f, 10.5f, 2.2f).rotateX(-18f * RAD);
            for (int i = 0; i < 5; i++) {
                float k = (1f - i * 0.1f) * grown;
                M.rotateY(sin(c.now * 0.14f - i * 0.8f) * 9f * RAD).rotateX((4f + 3f * cos(c.now * 0.1f - i * 0.6f)) * RAD);
                g.put(Piece.TAIL_SEG, M, k, 1f, clamp(1f - w / 14f), 1f);
                M.translate(0f, 0f, 6f * k);
            }
            g.put(Piece.TAIL_TIP, M, 0.55f * grown, 1f, clamp(1f - w / 14f), 1f);
        }
        float s = c.full - WHEEL, y = Math.max(clamp((off - 10f) / 8f), 1f - passes(s));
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
    /** A crooked bolt from {@code a} to {@code b}, thinner towards its end by {@code taper}: a white-hot core in soft blue light. */
    private void fork(DjinnSolid x, int seed, Vector3f from, Vector3f to, int n, float amp, float w, float alpha, float taper) {
        p.set(from);
        for (int i = 1; i <= n; i++) {
            float k = i / (float) n, thick = w * (1f - taper * k);
            q.set(from).lerp(to, k);
            if (i < n) q.add(noise(seed + i * 3) * amp, noise(seed + i * 3 + 1) * amp * 0.3f, noise(seed + i * 3 + 2) * amp);
            x.bar(false, HOT, alpha, p, q, thick);
            x.bar(true, BLUE, alpha, p, q, thick * 2.6f);
            p.set(q);
        }
    }

    private void zig(DjinnSolid x, int seed, Vector3f from, Vector3f to, int n, float amp, float w, float alpha) {
        fork(x, seed, from, to, n, amp, w, alpha, 0f);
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

    /** Worn, he never stops crackling: arcs over the body and the lance arm, bolts that jump round the wheel, and every blow throws lightning off the tip. */
    @Override void worn(DjinnSolid x, Clock c, boolean own) {
        float at = c.now % 48f;
        int seed = 20000 + 1009 * (int) (c.now / 48f);
        if (!own && c.half > 20f) arcs(x, at, 0f, 47f, 16, seed, true);
        if (!own && c.full > 44f && !c.fullGoes) {
            arcs(x, at, 0f, 47f, 44, seed + 5000, false);
            int flick = (int) (c.now / 1.7f);
            for (int i = 0; i < x.count(3); i++) {
                int s = seed + flick * 31 + i * 400;
                float th = 3.14f * noise(s), to = th + 0.55f + 0.5f * Math.abs(noise(s + 1));
                BODY.body.transformPosition(cos(th) * 14f, 3f + sin(th) * 14f, 5f, a);
                BODY.body.transformPosition(cos(to) * 14f, 3f + sin(to) * 14f, 5f, b);
                zig(x, s + 2, a, b, 5, 1.8f, 0.2f, 0.9f);
            }
        }
        if (BODY.lash <= 0f || BODY.lash >= 1f) return;
        float fade = 1f - BODY.lash;
        for (int i = 0, all = x.count(5); i < all; i++) {
            int s = seed + 9000 + (int) (c.now / 1.2f) * 57 + i * 40;
            b.set(BODY.tip).add(17f * noise(s), 13f * noise(s + 1), -9f + 13f * noise(s + 2));
            fork(x, s + 3, BODY.tip, b, 6, 2.6f, 0.34f * fade + 0.08f, fade, 0.8f);
        }
        if (!own) x.flare(HOT, fade * 0.8f, BODY.tip, 9f * fade);
    }

    private void sparks(DjinnSolid x, float t, int n, int seed, float ox, float oy, float oz, float speed) {
        if (t < 0f || t >= 16f) return;
        for (int i = 0, all = x.count(n); i < all; i++) {
            int s = seed + i * 7;
            float y = oy + (-0.85f + 0.65f * noise(s + 1)) * speed * t + 0.09f * t * t;
            float vx = noise(s) * speed, vz = noise(s + 2) * speed, vy = (-0.85f + 0.65f * noise(s + 1)) * speed + 0.18f * t, w = (0.2f + 0.09f * noise(s + 3)) * (1f - t / 16f);
            if (y > 23.4f) { y = 23.4f; vy = 0f; }                             // a streak along its flight, not a dot
            float px = ox + vx * t, pz = oz + vz * t;
            x.bar(false, i % 2 == 0 ? HOT : PALE, 1f, px, y, pz, px - vx * 1.1f, y - vy * 1.1f, pz - vz * 1.1f, w);
            x.bar(true, BLUE, 0.9f, px, y, pz, px - vx * 1.6f, y - vy * 1.6f, pz - vz * 1.6f, w * 2.4f);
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
            zig(x, s + 2, a, tip, 18, 4.5f, i < 2 ? 0.6f : 0.42f, alpha);
            float ax = a.x, ay = a.y, az = a.z;
            for (int j = 0, forks = x.count(4); j < forks; j++) {              // branches that split off all the way down
                float k = 0.12f + 0.78f * (j + 0.5f) / forks;
                a.set(ax, ay, az).lerp(tip, k);
                b.set(a).add(noise(s + 60 + j) * 34f, 12f + 16f * (1f - k), noise(s + 80 + j) * 26f);
                fork(x, s + 61 + j * 30, a, b, 6, 3.4f, 0.3f, alpha, 0.85f);
            }
        }
        if (st >= 0f && st < 16f) {                                           // the strike lights up the tip and the ground
            float flash = 1f - st / 16f;
            flash *= flash;
            if (!own) x.flare(HOT, flash, tip, 10f + 16f * flash);
            x.pool(BLUE, flash, 23.3f, 70f);
            x.pool(HOT, flash * 0.8f, 23.25f, 30f);
        }
        if (st >= 0f && st < 6f) zig(x, 1500 + (int) st * 30, tip, fist, 7, 2.2f, 0.3f, 1f);
        arcs(x, c.half, 1f, 14f, 9, 2000, true);
        arcs(x, st, 1f, 32f, 20, 3000, false);
        arcs(x, c.off, 2f, 28f, 20, 5000, false);

        float sigil = Math.max(clamp(c.full / 5f) * (1f - clamp((st - 24f) / 10f)), clamp(c.off / 4f) * (1f - clamp((c.off - 28f) / 5f)) * 0.8f);
        if (sigil > 0.02f) {                                                   // an eight-point star and two rings on the ground
            float k = c.off < 0f ? 0.4f + 0.6f * back(clamp(c.full / 6f)) : 1f - 0.85f * clamp((c.off - 22f) / 8f);
            x.seal(BLUE, 0xD6E8FF, sigil, 22f, c.now * 3f * RAD, k);
        }
        if (st >= 0f && st < 12f) {
            float r = 10f * (0.4f + 4.2f * ease(st / 12f));
            x.ring(false, HOT, 1f - st / 12f, 22.8f, r, 0.5f, 24, 0f);
            x.ring(true, BLUE, 1f - st / 12f, 22.8f, r, 1.4f, 24, 0f);
        }
        if (own) sparks(x, st, 20, 7000, tip.x, tip.y * 0.6f, tip.z * 1.5f, 1.2f);      // out in front, not in the eyes
        else sparks(x, st, 22, 7000, tip.x * 0.4f, 2f, 0f, 2.4f);
        if (!own) sparks(x, last - 30f, 12, 8000, fist.x, fist.y, fist.z, 1.3f);
        float born = c.half >= 0f ? clamp(1.3f - c.half / 7f) : 0f;               // the lance is drawn out of a spark, and all of it ends in one
        float ball = 0.9f * born * born + (st < 0f ? 0.8f * clamp((c.full - 1f) / 5f) : 0f) + 1.5f * clamp((last - 6f) / 14f) * (1f - clamp((last - 28f) / 3f));
        if (ball > 0.02f && !own) {                                            // a small star: two blocks turned against each other, never a box over the hand
            M.translation(fist).rotateZ(c.now * 23f * RAD).rotateX(c.now * 17f * RAD);
            for (int i = 0; i < 2; i++) {
                x.cube(false, HOT, 1f, M, 0.8f * ball);
                x.cube(true, BLUE, 1f, M, 1.2f * ball);
                M.rotateXYZ(0.8f, 0.6f, 0.8f);
            }
        }
    }

    // ================================================================ Baal Bolg: Judgement of Thunder
    /** Where bolt i of the nine falls, in sixteenths of a block: the same golden spiral, from the same start, as the server's DjinnMagic.points with the caster's id for its seed. */
    private static void mark(int i, double start, Vector3f out) {
        double r = 16 * (3.0 + (Djinn.BAAL.extreme().radius() - 4.0) * Math.sqrt((i + 0.5) / 9.0)), a = start + i * Math.PI * (3.0 - Math.sqrt(5.0));
        out.set((float) (Math.cos(a) * r), 24f, (float) (Math.sin(a) * r));
    }

    private int seedOf = Integer.MIN_VALUE;
    private double start;

    @Override void grand(DjinnSolid x, float since, int seed) {
        if (seed != seedOf) { seedOf = seed; start = net.minecraft.util.RandomSource.create(seed).nextDouble() * Math.PI * 2; }
        float t = since + CHARGE, lit = window(t, 0f, CHARGE + 34f, 14f, 12f), sky = -160f;
        // the storm: heavy clouds wheel together over the field, small and dark below, wide and paler above, lit from inside
        float clouds = window(t, 2f, CHARGE + 34f, 22f, 12f);
        for (int i = 0, all = x.count(110); i < all && clouds > 0.02f; i++) {
            float u = (i + 0.5f) / all, th = i * 2.4f + t * (0.012f - 0.006f * u), r = 176f * (float) Math.sqrt(u) * (1.6f - 0.6f * clouds), z = (36f + 9f * noise(i + 5)) * (i % 3 == 0 ? 1.3f : 1f), y = sky - (i % 3 == 0 ? 15f : 0f) + 8f * noise(i + 90) - 16f * u;
            boolean flick = noise(i * 31 + (int) (t / 3f)) > 0.8f && t > 14f;
            x.puff(i % 4, false, flick ? 0xB4CCFF : i % 3 == 0 ? 0x7C86A8 : i % 3 == 1 ? 0x4C5474 : 0x343A54, clouds, cos(th) * r, y, sin(th) * r, z, 0.5f * noise(i + 40));
            if (flick) x.puff(i % 4, true, BLUE, clouds * 0.7f, cos(th) * r, y + 6f, sin(th) * r, z * 1.2f, 0.5f * noise(i + 40));
        }
        x.seal(BLUE, 0xD6E8FF, lit, 196f, t * 0.5f * RAD, ease(clamp(t / 34f)));      // his eight-point star runs out over the ground
        for (int i = 0; i < 9; i++) {
            mark(i, start, a);
            float s = since - i * 4f, mx = a.x, mz = a.z;                          // the server strikes the marks one after another, four ticks apart
            if (s < 0f) {                                                      // a leader reaches for the cloud from every mark, longer and longer
                float grow = smooth((t - 14f - i * 2f) / 34f);
                if (grow <= 0.05f || noise(i * 17 + (int) (t / 2f)) < 0.1f) continue;
                leader(x, 4000 + i * 50 + (int) (t / 2f) * 7, mx, 24f, mz, mx, 24f - 62f * grow, mz, 5, 5f, 0.7f, grow);
                continue;
            }
            if (s < 7f) {                                                      // the bolt: thick as a trunk, twice, and its branches
                float fade = 1f - smooth((s - 2f) / 5f), again = s > 1.6f && s < 2.4f ? 0.25f : 1f;
                int roll = 6000 + i * 211 + (s < 2.2f ? 0 : 90);
                a.set(mx + 40f * noise(roll), sky, mz + 40f * noise(roll + 1));
                b.set(mx, 24f, mz);
                strike(x, roll + 2, a, b, 18, 17f, 3.6f * again, fade);
                float ax = a.x, az = a.z;
                for (int j = 0; j < x.count(3); j++) {
                    float k = 0.22f + 0.2f * j;
                    a.set(lerp(ax, mx, k), lerp(sky, 24f, k), lerp(az, mz, k));
                    b.set(a).add(70f * noise(roll + 40 + j), 62f, 70f * noise(roll + 50 + j));
                    strike(x, roll + 60 + j * 60, a, b, 9, 11f, 1.5f * again, fade * 0.9f);
                }
                for (int j = 0; j < 4; j++) x.puff(j, false, 0x9AA6C4, fade * 0.8f, mx + 12f * noise(roll + 80 + j) * s, 20f - 2f * s, mz + 12f * noise(roll + 90 + j) * s, 9f + 3f * s, 0f);      // the ground smokes where it was struck
                a.set(mx, 14f, mz);
                x.flare(HOT, fade, a, 70f);
            }
            if (s < 18f) {                                                     // the ground lights up and cracks
                float q = s / 18f;
                x.hoop(HOT, 1f - q, mx, 23f, mz, 8f + 52f * ease(q), 6f * (1f - q) + 1f, 28);
                for (int k = 0; k < 4; k++) {
                    float at = k * 1.5708f + i, len = 44f * ease(clamp(s / 4f));
                    x.cut();
                    for (int m = 0; m < 4; m++) { float u = m / 3f, w = at + 0.35f * noise(i * 40 + k * 4 + m); x.band(mx + cos(w) * len * u, 23.6f, mz + sin(w) * len * u, -sin(w) * 1.8f * (1f - u * 0.8f), 0f, cos(w) * 1.8f * (1f - u * 0.8f), m < 2 ? HOT : BLUE, 1f - q); }
                }
                for (int k = 0, all = x.count(3); k < all; k++) spark(x, 7000 + i * 60 + k * 7, s, 16f, mx, 22f, mz, 4.5f, 6f, 0.3f, 1.7f, k % 2 == 0 ? HOT : PALE);
            }
        }
    }

    private void leader(DjinnSolid x, int seed, float ax, float ay, float az, float bx, float by, float bz, int n, float amp, float w, float alpha) {
        a.set(ax, ay, az);
        b.set(bx, by, bz);
        fork(x, seed, a, b, n, amp, w, alpha, 0.7f);
    }

    /** A great bolt, white hot in a blue glow: it swings wide every third joint and trembles in between. Three quads a joint. */
    private void strike(DjinnSolid x, int seed, Vector3f from, Vector3f to, int n, float amp, float w, float alpha) {
        if (alpha <= 0.02f) return;
        p.set(from);
        for (int i = 1; i <= n; i++) {
            float k = i / (float) n, u = (i % 3) / 3f, ends = Math.min(1f, Math.min(k, 1f - k) * 5f) * amp;
            int g = seed + i / 3 * 4;
            q.set(from).lerp(to, k).add(ends * (lerp(noise(g), noise(g + 4), u) + 0.32f * noise(seed + 200 + i)), ends * 0.25f * noise(seed + 230 + i), ends * (lerp(noise(g + 1), noise(g + 5), u) + 0.32f * noise(seed + 260 + i)));
            x.ray(0xFFFFFF, BLUE, alpha, p, q, w * (1f - 0.45f * k));
            p.set(q);
        }
    }
}
