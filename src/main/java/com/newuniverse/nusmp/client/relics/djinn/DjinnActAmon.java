package com.newuniverse.nusmp.client.relics.djinn;

import com.newuniverse.nusmp.client.relics.djinn.DjinnMeshes.Piece;
import net.minecraft.client.model.PlayerModel;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * Amon, fire (tools/blender/djinn/act_amon.py): the greatsword is swung down into the ground, the ground cracks open red, flames climb him from the feet and each plate comes out of them forged red and cools.
 * He flies on jets of fire, no wings. Dismissed, all of it burns off into the sword.
 */
final class DjinnActAmon extends DjinnAct {
    private static final float STRIKE = 8f, SUN = STRIKE + 28f, CLOAK = STRIKE + 18f, PULL = STRIKE + 32f, PLANT = 9f;
    private final Vector3f a = new Vector3f(), b = new Vector3f(), p = new Vector3f();

    DjinnActAmon() {
        early = 12f;
        plate(Piece.GAUNTLET_R, 8, 21); plate(Piece.VAMBRACE_R, 11, 19); plate(Piece.PAULDRON_R, 14, 17); plate(Piece.CREST, 18, 14);
        plate(Piece.GREAVE_R, 11, 16); plate(Piece.GREAVE_L, 13, 15); plate(Piece.BELT, 17, 13); plate(Piece.CHEST, 21, 11); plate(Piece.GAUNTLET_L, 21, 11); plate(Piece.VAMBRACE_L, 24, 9);
        plate(Piece.PAULDRON_L, 27, 8); plate(Piece.HELM, 30, 6); plate(Piece.HORN_L, 34, 4); plate(Piece.HORN_R, 34, 4);
    }

    @Override float end() { return 50f; }
    @Override int heatRgb() { return 0xFF6B10; }

    private float last(Clock c) { return c.halfGoes ? c.off + (c.fullGoes ? 0f : early) : Clock.NEVER; }

    @Override float weapon(Clock c) {
        float y = clamp((last(c) - 31f) / 7f);
        return c.half <= 0f ? 0f : ease(clamp(c.half / 9f)) * (1f - y * y);
    }

    @Override void turn(Clock c, Limb limb, float[] o) {
        float full = window(c.full, 0f, PULL, 4f, 10f), off = window(c.off, 0f, 26f, 5f, 8f), half = window(c.half, 0f, 12f, 5f, 9f);
        float down = Math.max(c.full > 0f && c.full < 60f ? smooth((c.full - STRIKE + 3.5f) / 3.5f) : 0f, c.off > 0f && c.off < 60f ? smooth((c.off - PLANT + 3.5f) / 3.5f) : 0f), w = Math.max(full, off);
        o[1] = o[2] = 0f;
        switch (limb) {
            case MAIN_ARM -> { o[0] = w > 0f ? lerp(-168f, 9f, down) : -78f; o[3] = Math.max(w, half); }      // 9 degrees back: the tip of a held blade is then on the ground
            case OFF_ARM -> { o[0] = lerp(-50f, 26f, down); o[2] = -24f; o[3] = w * 0.8f; }
            default -> { o[0] = lerp(-20f, 16f, down); o[3] = w; }
        }
    }

    @Override void plate(Pieces g, Piece piece, float arrived, float leaving, Matrix4f limb, Clock c) {
        float x = arrived / 5f, y = leaving / 9f, k = 1f, alpha = 1f, heat;
        if (y >= 1f) return;
        if (x < 1f) { k = 1.25f - 0.25f * ease(x); alpha = clamp(x * 3f); heat = 1f; }
        else { heat = clamp(1f - (x - 1f) * 5f / 12f); heat *= heat; }
        M.set(limb);
        if (y > -0.7f) heat = Math.max(heat, clamp(y + 0.7f));
        if (y > 0f) {                                                          // burnt off the body, into the blade
            float e = y * y;
            k = 1f - e;
            a.set(BODY.fist).lerp(BODY.tip, 0.4f);
            limb.getTranslation(p).lerp(a, e);
            M.setTranslation(p.x, p.y, p.z).rotateY(160f * e * RAD);
        }
        g.put(piece, M, k, alpha, heat, 1f);
    }

    @Override void back(Pieces g, Clock c, boolean detail, float beat, boolean fold) {
        float off = c.fullGoes ? c.off : 0f, n = clamp((off - 3f) / 10f), s = c.full - SUN, e = BODY.swim, t = c.now;
        float k = back(clamp(s / 9f)) * (1f - n), heat = clamp(1f - s / 14f) + n;
        if (s > 0f) g.put(Piece.BACKDROP, M.set(BODY.body).translate(0f, -5f, 6.4f).rotateZ(t * 0.8f * RAD), k, 1f, heat, 1f);
        k = clamp((c.full - CLOAK) / 8f) * (1f - clamp((off - 8f) / 8f));      // the cloth is let down out of the fire; it streams behind him in flight
        if (k <= 0.01f) return;
        float top = 7f + 3f * sin(t * 0.13f) + e * (30f + 24f * BODY.pace + 5f * sin(t * 0.5f)), low = 5f + 5f * sin(t * 0.13f - 1f) + e * (14f + 12f * sin(t * 0.5f - 1.3f));
        heat = clamp(1.4f - (c.full - CLOAK) / 9f) + clamp((off - 4f) / 8f);
        M2.set(BODY.body).translate(0f, 0.6f, 2.9f).rotateX(top * RAD).scale(1f, k, 1f);
        g.put(Piece.CLOAK_A, M2, 1f, 1f, heat, 1f);
        g.put(Piece.CLOAK_B, M2.translate(0f, 11f, 0f).rotateX(low * RAD), 1f, 1f, heat, 1f);
    }

    // ================================================================ flying: thrown up by jets of fire
    @Override boolean flies() { return true; }
    @Override float lean(float pace) { return 12f + 46f * pace; }

    @Override void fly(PlayerModel<?> m, float[] w, boolean right) {
        float k = w[0], s = w[1], q = w[2];
        DjinnActClient.turn(m.rightLeg, (14f + 8f * s + 3f * sin(q)) * RAD, 0f, 0.04f, k);
        DjinnActClient.turn(m.leftLeg, (26f + 6f * s - 3f * sin(q)) * RAD, 0f, -0.04f, k);
        m.rightPants.copyFrom(m.rightLeg);
        m.leftPants.copyFrom(m.leftLeg);
        m.head.xRot -= lean(s) * 0.7f * k * RAD;
        m.hat.copyFrom(m.head);
        if (m.attackTime > 0f) return;
        DjinnActClient.turn(right ? m.rightArm : m.leftArm, (18f + 22f * s) * RAD, 0f, (right ? 1f : -1f) * 18f * RAD, k);
        DjinnActClient.turn(right ? m.leftArm : m.rightArm, (18f + 22f * s) * RAD, 0f, (right ? -1f : 1f) * 22f * RAD, k);
        m.rightSleeve.copyFrom(m.rightArm);
        m.leftSleeve.copyFrom(m.leftArm);
    }

    @Override void worn(DjinnSolid x, Clock c, boolean own) {
        float e = BODY.swim * (c.fullGoes ? 1f - smooth(c.off / 8f) : 1f), t = c.now;
        if (e > 0.05f && c.full > 0f && !own) {
            for (int side = 0; side < 2; side++) {                             // a jet from each sole
                Matrix4f leg = side == 0 ? BODY.legR : BODY.legL;
                leg.transformPosition(0f, 12f, 0f, a);
                leg.transformDirection(0f, 1f, 0.12f, b);
                float len = (13f + 11f * BODY.pace) * e;
                x.flame(a.x, a.y, a.z, b.x * len, b.y * len, b.z * len, 2.1f * e, t * 1.5f + side * 2f, 1f);
                x.flame(a.x, a.y, a.z, b.x * len * 0.55f + side - 0.5f, b.y * len * 0.55f, b.z * len * 0.55f + 1f, 1.5f * e, t * 1.9f + side + 4f, 1f);
            }
            Matrix4f palm = BODY.mainRight ? BODY.armL : BODY.armR;
            palm.transformPosition(0f, 10.5f, 0f, a);
            palm.transformDirection(0f, 1f, 0f, b);
            x.flame(a.x, a.y, a.z, b.x * 8f * e, b.y * 8f * e, b.z * 8f * e, 1.2f * e, t * 1.6f, 1f);
            for (int i = 0, all = x.count(8); i < all; i++) {                  // embers left behind
                float age = (t * 0.9f + i * 16f / all) % 16f;
                x.mote(2f * noise(i * 5) + noise(i * 5 + 1) * age * 0.4f, 26f + age * 1.6f, 2f + age * (0.3f + BODY.pace), 0.5f * (1f - age / 16f) * e, i % 2 == 0 ? DjinnSolid.GOLD : DjinnSolid.ORANGE, 1f);
            }
        }
        if (BODY.lash <= 0f || BODY.lash >= 1f || c.half < 10f) return;
        float fade = 1f - BODY.lash;                                           // a blow: the blade burns, and the fire is flung on from it
        for (int i = 0, all = x.count(6); i < all; i++) {
            float u = (i + 1f) / all;
            a.set(BODY.fist).lerp(BODY.tip, u);
            float h = (6f + 7f * u) * fade + 2f, away = (own ? -16f : -13f) * BODY.lash * u;
            x.flame(a.x, a.y, a.z + away, 1.5f * noise(i), -h, 3f * noise(i + 9), (own ? 1.1f : 1.7f) * fade + 0.2f, t * 1.8f + i, fade);
        }
    }

    // ================================================================ the act
    /** Glowing cracks run out over the ground from (cx, cz); {@code grow} 0 to 1. Two quads a step. */
    private static void cracks(DjinnSolid x, float cx, float cz, float reach, int n, float grow, float alpha, int seed) {
        if (alpha <= 0.02f) return;
        for (int i = 0; i < n; i++) {
            float px = cx, pz = cz, at = i * 6.2832f / n + 0.2f * noise(seed + i);
            x.cut();
            for (int k = 0; k <= 5; k++) {
                float q = at + 0.5f * noise(seed + i * 9 + k), w = reach * 0.022f * (1.15f - k * 0.2f) + 0.05f, step = reach / 5f * grow;
                x.band(px, 23.75f, pz, -sin(q) * w, 0f, cos(q) * w, k < 3 ? DjinnSolid.GOLD : DjinnSolid.ORANGE, alpha);
                px += cos(q) * step;
                pz += sin(q) * step;
            }
        }
    }

    /** A wall of fire standing in a ring, its crest torn into tongues. Six quads a side in each pass. */
    private static void blaze(DjinnSolid x, float cx, float cz, float r, float high, int sides, float t, float alpha) {
        if (alpha <= 0.02f || high <= 0.05f) return;
        sides = Math.min(48, x.count(sides) / 2 * 2);
        x.cut();
        for (int k = 0; k < 4; k++) {
            float u = k / 3f;
            for (int i = 0; i <= sides; i++) {
                int j = i % sides;
                float th = j * 6.2832f / sides + (0.08f * sin(t * 0.9f + j * 2.1f) + 5f * u / sides) * u, tall = high * (j % 2 == 0 ? 1f : 0.34f) * (0.72f + 0.2f * sin(t * 1.3f + j * 1.9f) + 0.16f * noise(j + 77)), q = r + u * high * 0.16f;
                x.dot(cx + cos(th) * q, 24f - tall * u, cz + sin(th) * q, k == 0 ? DjinnSolid.GOLD : k == 1 ? 0xFFA030 : k == 2 ? DjinnSolid.ORANGE : DjinnSolid.RED, alpha * (k == 3 ? 0.12f : x.light() ? 0.6f : 0.92f - 0.12f * k));
            }
            x.endRow();
        }
    }

    @Override void element(DjinnSolid x, Clock c, boolean own) {
        float t = c.now, st = c.full - STRIKE, plant = c.off - PLANT, wide = own ? 2.2f : 1f, cx = BODY.tip.x, cz = BODY.tip.z;
        if (c.half > 0f && c.half < 26f) {                                     // the sword is drawn out of a flame, which then runs up the arm
            float k = window(c.half, 0f, 9f, 2f, 9f);
            for (int i = 0; i < 4 && k > 0.02f; i++) {
                a.set(BODY.fist).lerp(BODY.tip, i * 0.3f * ease(clamp(c.half / 9f)));
                x.flame(a.x, a.y, a.z, noise(i), -(own ? 5f : 9f), 1.5f, (own ? 1f : 1.8f) * k, t * 1.6f + i * 1.7f, k);
            }
            Matrix4f arm = BODY.mainRight ? BODY.armR : BODY.armL;
            for (int i = 0; i < 3 && !own; i++) {
                float age = (c.half - 5f - i * 3f) / 13f, th = age * 7f + i * 2f;
                if (age <= 0f || age >= 1f) continue;
                arm.transformPosition((BODY.mainRight ? -1f : 1f) + cos(th) * 4f, 10f - 13f * age, sin(th) * 4f, a);
                x.flame(a.x, a.y, a.z, 0f, -5.5f, 0f, 1.2f * sin(age * 3.14f), t * 1.7f + i, 1f);
            }
        }
        float lit = Math.max(window(st, 0f, PULL - STRIKE, 1f, 14f), window(plant, 0f, 18f, 1.5f, 8f));
        cracks(x, cx, cz, 26f, x.count(7), 0.15f + 0.85f * ease(clamp((st > 0f && st < 60f ? st : plant) / 7f)), lit, 300);
        x.pool(DjinnSolid.ORANGE, lit * 0.6f, 23.3f, 48f);
        if (st > 0f && st < 15f) blaze(x, cx * 0.5f, cz * 0.5f, 5f + 30f * ease(st / 14f), 9f * (1f - st / 15f) + 1f, 28, t, 1f - st / 15f);      // a low wall of fire runs outward from the strike
        for (int h = 0; h < 2; h++) for (int i = 0, all = x.count(6); i < all; i++) {      // flames climb him from the feet, in two turns
            float q = (st - 1f - i * 11f / all) / 22f;
            if (q <= 0f || q >= 1f || own && q > 0.55f) continue;
            float th = q * 7.5f + h * 3.1416f, r = (7.8f - 2f * q) * wide;
            x.flame(cos(th) * r, 24f - 33f * q, sin(th) * r * 0.85f, -sin(th) * 2.5f, -8.5f * Math.min(1f, q * 5f), cos(th) * 2.5f, 1.9f * Math.min(1f, q * 5f) * (1f - 0.45f * q), t * 1.5f + i * 1.3f + h, Math.min(1f, (1f - q) * 4f));
        }
        for (int i = 0, all = x.count(22); i < all; i++) spark(x, 700 + i * 7, st, 20f, cx, 23f, cz, 1.7f, 2.4f, 0.11f, 0.55f, i % 2 == 0 ? DjinnSolid.GOLD : DjinnSolid.ORANGE);
        for (int i = 0, all = x.count(26); i < all; i++) {                     // embers float up while he is forged, and again while it burns off
            float t0 = st > -5f && st < 70f ? st - 4f - i * 34f / all : c.off - 5f - i * 26f / all, q = t0 / 18f;
            if (q <= 0f || q >= 1f) continue;
            float th = 3.14f * noise(i * 3 + 40), r = (8f + 3f * noise(i * 3 + 41)) * wide;
            x.mote(cos(th) * r, 16f + 8f * noise(i * 3 + 42) - 15f * q, sin(th) * r, 0.42f * (1f - q), i % 3 == 0 ? DjinnSolid.RED : i % 3 == 1 ? DjinnSolid.GOLD : DjinnSolid.ORANGE, 1f);
        }
        if (c.halfGoes && !own) for (int i = 0; i < 6; i++) {                  // dismissed: the fire leaves the body and winds round the blade
            float q = (last(c) - 8f - i * 2.6f) / 15f;
            if (q <= 0f || q >= 1f) continue;
            float th = q * 6f + i * 2.1f;
            a.set(BODY.fist).lerp(BODY.tip, 0.15f + 0.6f * q);
            p.set(cos(th) * 8f, 18f - i * 4f, sin(th) * 7f).lerp(a, smooth(q));
            x.flame(p.x, p.y, p.z, 0f, -8f * (1f - 0.5f * q), 0f, 1.8f * sin(q * 3.14f), t * 1.6f + i, 1f);
        }
    }

    // ================================================================ Amon Salos: Crown of the Sun
    @Override float grandScale() { return 2.5f; }

    @Override void grand(DjinnSolid x, float b, int seed) {
        float t = b + CHARGE, fall = smooth((b + 6f) / 6f), size = ease(clamp((t - 5f) / 46f)) * (1f - smooth(b / 4f)) * (1f + 0.04f * sin(t * 1.3f)), y = lerp(-40f, 14f, fall * fall);
        if (size > 0.02f) {                                                    // a sun with a crown of flames grows over the field, and is thrown down
            for (int shell = 0; shell < 2; shell++) {
                if (x.light() != (shell == 1)) continue;
                float r = (shell == 0 ? 13f : 17f) * size;
                int sides = 10;
                x.cut();
                for (int k = 0; k <= 7; k++) {
                    float v = k * 3.1416f / 7f, q = Math.max(0.02f, sin(v)) * r;
                    for (int i = 0; i <= sides; i++) {
                        float th = (i % sides) * 6.2832f / sides + t * 0.05f, boil = 1f + 0.07f * sin(th * 3f + t * 0.4f + v * 4f);
                        x.dot(cos(th) * q * boil, y - cos(v) * r * boil, sin(th) * q * boil, shell == 1 ? DjinnSolid.ORANGE : (k + i) % 3 == 0 ? 0xFFF3C0 : DjinnSolid.GOLD, shell == 1 ? 0.5f : 1f);
                    }
                    x.endRow();
                }
            }
            for (int i = 0, all = x.count(12); i < all; i++) {
                float th = i * 6.2832f / all + t * 0.026f, cs = cos(th), sn = sin(th), r = 11.4f * size, len = (13f + 5f * noise(i + 5)) * size;
                x.flame(cs * r, y + sn * r, 2f * noise(i) * size, cs * len, sn * len, 0f, 4.2f * size, t * 1.2f + i * 1.9f, 1f);
            }
            x.pool(DjinnSolid.ORANGE, size * 0.5f, 23.4f, 90f);
            a.set(0f, y, 0f);
            x.flare(DjinnSolid.ORANGE, size * 0.7f, a, 34f * size);
        }
        for (int i = 0, all = x.count(26); i < all && b < -2f; i++) {          // embers of the whole field are drawn up into it
            float q = (t - 4f - i * 44f / all) / 14f, th = i * 2.4f + q * 2f;
            if (q <= 0f || q >= 1f) continue;
            float r = (40f + 13f * noise(i + 60)) * (1f - q * q);
            x.mote(cos(th) * r, lerp(22f, y, q * q), sin(th) * r, 0.75f, i % 2 == 0 ? DjinnSolid.GOLD : DjinnSolid.ORANGE, 1f);
        }
        if (b < 0f) return;
        cracks(x, 0f, 0f, 74f, x.count(9), ease(clamp(b / 7f)), window(b, 0f, 20f, 1f, 22f), 900);
        x.pool(DjinnSolid.ORANGE, window(b, 0f, 8f, 1f, 24f), 23.3f, 110f);
        for (int h = 0; h < 3; h++) {                                          // it breaks into walls of fire that run to the edge
            float s = b - h * 4f, q = s / 30f;
            if (q > 0f && q < 1f) blaze(x, 0f, 0f, 5f + reach(h) * ease(clamp(s / 24f)), (24f - 5f * h) * smooth(s / 4f) * (1f - smooth((s - 13f) / 17f)) + 0.1f, 40 - h * 8, t + h * 9f, 1f - smooth((s - 17f) / 13f));
        }
        for (int i = 0, all = x.count(8); i < all; i++) {                      // tongues left standing in the field
            float q = (b - 7f - i) / 28f, th = i * 2.4f + 0.3f, r = 16f + 46f * (i + 0.5f) / all;
            if (q > 0f && q < 1f) x.flame(cos(th) * r, 24f, sin(th) * r, noise(i) * 3f, -20f * sin(q * 3.14f), noise(i + 3) * 3f, 3.6f * sin(q * 3.14f), t * 1.1f + i, 1f);
        }
        for (int i = 0; i < 2; i++) x.hoop(i == 0 ? DjinnSolid.GOLD : DjinnSolid.ORANGE, 1f - clamp((b - i * 4f) / 22f), 0f, 23f, 0f, 5f + 76f * ease(clamp((b - i * 4f) / 22f)), 3f, 28);
        for (int i = 0, all = x.count(30); i < all; i++) spark(x, 1300 + i * 7, b, 32f, 0f, 20f, 0f, 3.2f, 4.2f, 0.13f, 1.1f, i % 2 == 0 ? DjinnSolid.GOLD : DjinnSolid.ORANGE);
    }

    private static float reach(int h) { return h == 0 ? 76f : h == 1 ? 50f : 26f; }
}
