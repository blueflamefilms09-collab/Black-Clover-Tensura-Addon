package com.newuniverse.nusmp.client.relics.djinn;

import com.newuniverse.nusmp.client.relics.djinn.DjinnMeshes.Piece;
import net.minecraft.client.model.PlayerModel;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * Focalor, wind (tools/blender/djinn/act_focalor.py): the glaive is spun overhead, a whirlwind takes the player off the ground, the pieces circle in it and lock on one after another; fourteen loose feathers come
 * last and hang behind him, touching nothing. He flies on them with the whirlwind under his feet. Dismissed, the wind takes the pieces off again and winds itself up into the glaive.
 */
final class DjinnActFocalor extends DjinnAct {
    private static final float WINGS = 34f, SPIN = 40f;
    private static final int PALE = 0xD6FFEA, MINT = 0x5FE0A8, DEEP = 0x1C9468;
    private final Vector3f a = new Vector3f(), b = new Vector3f();
    private final Matrix4f loose = new Matrix4f();
    private final Quaternionf r0 = new Quaternionf(), r1 = new Quaternionf();

    DjinnActFocalor() {
        early = 10f;
        plate(Piece.GAUNTLET_R, 3, 20); plate(Piece.VAMBRACE_R, 6, 19); plate(Piece.PAULDRON_R, 9, 18); plate(Piece.CREST, 12, 14);
        plate(Piece.GREAVE_R, 2, 18); plate(Piece.GREAVE_L, 4, 17); plate(Piece.BELT, 6, 16); plate(Piece.CHEST, 8.5f, 14); plate(Piece.VAMBRACE_L, 11, 12); plate(Piece.GAUNTLET_L, 13, 11);
        plate(Piece.PAULDRON_L, 15.5f, 9); plate(Piece.HELM, 18, 7); plate(Piece.EARS, 20, 5);
    }

    @Override float end() { return 48f; }
    @Override int heatRgb() { return 0x73FFB8; }

    private float last(Clock c) { return c.halfGoes ? c.off + (c.fullGoes ? 0f : early) : Clock.NEVER; }

    @Override float weapon(Clock c) {
        float y = clamp((last(c) - 38f) / 6f);
        return c.half <= 0f ? 0f : ease(clamp(c.half / 9f)) * (1f - y * y);
    }

    /** How strongly the whirlwind blows round him. */
    private static float whirl(Clock c) { return Math.max(window(c.full, 0f, 40f, 8f, 9f), Math.max(window(c.off, 0f, 28f, 6f, 8f), 0.55f * window(c.half, 2f, 22f, 6f, 9f))); }

    /** Whole turns of the glaive, slow, fast, slow; 0 again once it stands still. */
    private static float spin(float t, float to, int turns) { return t <= 0f || t >= to ? 0f : 360f * turns * smooth(t / to); }

    @Override float rise(Clock c) { return 7f * window(c.full, 4f, 38f, 12f, 9f) + 5f * window(c.off, 1f, 24f, 8f, 8f); }

    @Override void turn(Clock c, Limb limb, float[] o) {
        float w = Math.max(window(c.full, 0f, SPIN, 6f, 9f), Math.max(window(c.off, 0f, 28f, 5f, 8f), window(c.half, 0f, 16f, 5f, 7f)));
        o[1] = o[2] = 0f;
        switch (limb) {
            case MAIN_ARM -> { o[0] = -176f; o[1] = spin(c.full, SPIN, 4) + spin(c.off, 28f, 3) + spin(c.half, 16f, 1); }      // the arm straight up: turning it then spins the blade flat over the head
            case OFF_ARM -> { o[0] = 14f; o[2] = -34f; }
            default -> o[0] = -10f;
        }
        o[3] = w;
    }

    @Override void plate(Pieces g, Piece piece, float arrived, float leaving, Matrix4f limb, Clock c) {
        float x = arrived / 20f, y = leaving / 18f, e = 1f, k = 1f, heat = 0f, alpha = 1f;
        if (y >= 1f) return;
        if (x < 1f) { e = smooth((x - 0.45f) / 0.55f); k = Math.min(1f, x * 4f) * (0.75f + 0.25f * e); alpha = Math.min(1f, x * 5f); heat = (1f - e) * 0.45f; }
        else { heat = clamp(1f - (arrived - 20f) / 10f); heat *= heat * 0.6f; }
        if (y > 0f) { e = 1f - smooth(y / 0.5f); k = 1f - smooth((y - 0.55f) / 0.45f); heat = (1f - e) * 0.6f; }
        M.set(limb);
        if (e < 0.999f) {                                                      // far out in the whirl at 0, in its place at 1
            int h = piece.ordinal() * 7;
            float th = (h * 47 % 360 + c.now * 17f) * RAD, r = 17f * (1f - e);
            M.translateLocal(cos(th) * r, (h % 13 - 4) * (1f - e), sin(th) * r).rotateY(260f * (1f - e) * RAD).rotateZ(90f * (1f - e) * RAD);
        }
        g.put(piece, M, k, alpha, heat, 1f);
    }

    @Override void back(Pieces g, Clock c, boolean detail, float beat, boolean fold) {
        float off = c.fullGoes ? c.off : 0f, e = BODY.swim, t = c.now, w = c.full - WINGS;
        if (w <= -6f) return;
        float k = back(clamp((w + 6f) / 10f)) * (1f - clamp((off - 2f) / 14f));
        g.put(Piece.BACKDROP, M.set(BODY.body).translate(0f, 4f, 4.6f).rotateZ(-t * 4f * RAD), k, 1f, 0.6f * clamp(1f - w / 12f), 1f);
        float open = sin(t * 0.30f) * e + sin(t * 0.1f) * 0.3f;                 // the feathers never touch him: the wind opens and closes them like a wing
        for (int i = 0; i < 14; i++) {
            float side = i % 2 == 0 ? 1f : -1f;
            int n = i / 2;
            if (!detail && n % 2 == 1) continue;
            float x = (w - n * 1.2f) / 14f, y = (off - (6 - n) * 1.1f) / 13f;
            if (x <= 0f || y >= 1f) continue;
            float turn = 28f + n * 17f - open * (9f + n * 2.6f) + 2f * sin(t * 0.13f + n) + BODY.pace * e * 16f;
            M.set(BODY.body).translate(side * (3.5f + n * 1.1f), 2f - n * 0.3f, 5f + n * 0.5f).rotateY(-side * (14f + 10f * e * open + 26f * BODY.pace * e) * RAD).rotateZ(side * turn * RAD).translate(0f, -3f - 0.5f * sin(t * 0.2f + n * 1.3f), 0f);
            float in = smooth(x) * (1f - smooth(y)), th = t * 0.3f + i * 0.45f, size = (1f - 0.05f * Math.abs(n - 2)) * Math.min(1f, x * 5f) * (1f - clamp(y) * clamp(y));
            if (in < 0.999f) {
                loose.translation(cos(th) * 20f, 14f - i * 1.6f, sin(th) * 20f).rotateY(-th).rotateX(70f * RAD);
                loose.getTranslation(a).lerp(M.getTranslation(b), in);
                loose.getUnnormalizedRotation(r0).slerp(M.getUnnormalizedRotation(r1), in);
                M.translationRotate(a.x, a.y, a.z, r0);
            }
            g.put(Piece.FEATHER, M, size, 1f, (1f - in) * 0.4f, 1f);
        }
    }

    // ================================================================ flying: carried by the wind
    @Override boolean flies() { return true; }
    @Override float lean(float pace) { return 8f + 50f * pace; }

    @Override void fly(PlayerModel<?> m, float[] w, boolean right) {
        float k = w[0], s = w[1], q = w[2];
        DjinnActClient.turn(m.rightLeg, (12f + 10f * s + 5f * sin(q)) * RAD, 0f, 0.04f, k);
        DjinnActClient.turn(m.leftLeg, (24f + 6f * s - 5f * sin(q)) * RAD, 0f, -0.06f, k);
        m.rightPants.copyFrom(m.rightLeg);
        m.leftPants.copyFrom(m.leftLeg);
        m.head.xRot -= lean(s) * 0.7f * k * RAD;
        m.hat.copyFrom(m.head);
        if (m.attackTime > 0f) return;
        DjinnActClient.turn(right ? m.rightArm : m.leftArm, (-20f - 30f * s) * RAD, 0f, (right ? 1f : -1f) * (14f + 4f * sin(q)) * RAD, k);
        DjinnActClient.turn(right ? m.leftArm : m.rightArm, (18f + 14f * s) * RAD, 0f, (right ? -1f : 1f) * (34f + 5f * cos(q)) * RAD, k);
        m.rightSleeve.copyFrom(m.rightArm);
        m.leftSleeve.copyFrom(m.leftArm);
    }

    // ================================================================ the wind
    /** Streams of wind on a widening spiral that turns: thin at both ends, brightest in the middle. Two quads a step in each pass. */
    private static void funnel(DjinnSolid x, int streams, int steps, float cx, float cy, float cz, float r0, float r1, float height, float turns, float spin, float wide, float alpha) {
        if (alpha <= 0.02f) return;
        steps = x.count(steps);
        for (int h = 0; h < streams; h++) {
            x.cut();
            for (int k = 0; k <= steps; k++) {
                float u = k / (float) steps, th = h * 6.2832f / streams + u * turns * 6.2832f + spin, r = (r0 + (r1 - r0) * u) * (1f + 0.05f * sin(spin * 0.8f + u * 9f)), body = sin(3.1416f * (0.04f + 0.92f * u)), w = wide * body * (0.8f + 0.2f * sin(u * 12f + spin));
                x.band(cx + cos(th) * r, cy - height * u, cz + sin(th) * r, cos(th) * w * 0.35f, w, sin(th) * w * 0.35f, h % 3 == 0 ? PALE : h % 3 == 1 ? MINT : DEEP, alpha * (0.35f + 0.65f * body));
            }
        }
    }

    /** Small leaves carried round and up. */
    private static void leaves(DjinnSolid x, int n, float t, float r, float height, float ground, float size, float alpha) {
        if (alpha <= 0.05f || x.light()) return;
        n = x.count(n);
        for (int i = 0; i < n; i++) {
            float u = noise(i * 3 + 11) * 0.5f + 0.5f, q = (u + t * 0.013f) % 1f, th = u * 40f + t * (0.4f + 0.1f * noise(i * 3 + 12)), rr = r * (1f + 0.25f * noise(i * 3 + 13));
            M.translation(cos(th) * rr, ground - height * q, sin(th) * rr).rotateY(-th).rotateX((50f + 30f * sin(t * 0.4f + u * 9f)) * RAD);
            x.leaf(M, size * 0.4f, size * 2f, i % 3 == 0 ? PALE : MINT, alpha * sin(3.1416f * q));
        }
    }

    @Override void worn(DjinnSolid x, Clock c, boolean own) {
        float e = BODY.swim * (c.fullGoes ? 1f - smooth(c.off / 8f) : 1f), t = c.now;
        if (!own && e > 0.05f && c.full > 0f) {                                // the whirlwind he stands on
            funnel(x, 3, 18, 0f, 25f + 18f * e, 0f, 2f, 9f, 20f * e, 1.5f, t * 0.8f, 1.7f, e);
            leaves(x, 7, t, 11f, 26f, 40f, 1.3f, e * 0.9f);
        }
        if (BODY.lash <= 0f || BODY.lash >= 1f || c.half < 14f) return;
        float fade = 1f - BODY.lash;                                           // a blow throws two crescents of wind
        for (int i = 0; i < 2; i++) {
            float go = 26f * BODY.lash + 6f * i;
            x.cut();
            for (int k = 0, n = x.count(14); k <= n; k++) {
                float u = k / (float) n - 0.5f, th = u * 2.6f, r = 17f + i * 3f, w = 2.6f * (1f - 4f * u * u) * fade + 0.05f;
                x.band(sin(th) * r, 8f + (own ? 5f : 0f) + u * (i == 0 ? 16f : -16f), -cos(th) * r - go, 0f, w, -w * 0.5f, i == 0 ? PALE : MINT, fade);
            }
        }
    }

    @Override void element(DjinnSolid x, Clock c, boolean own) {
        float w = whirl(c), t = c.now, ground = 24f + (own ? 0f : rise(c));
        funnel(x, 3, own ? 20 : 26, 0f, ground, 0f, own ? 20f : 8f, own ? 26f : 17f, own ? 20f : 42f, 1.6f, t * 0.55f, own ? 1.6f : 2.3f, w);
        for (int i = 0; i < 6; i++) {                                          // dust pushed along the ground
            float s = i < 4 ? c.full - 1f - i * 10f : c.off - 2f - (i - 4) * 12f, q = s / 16f;
            if (q > 0f && q < 1f) x.hoop(i % 2 == 0 ? MINT : DEEP, 1f - q, 0f, ground - 0.4f, 0f, 6f + 26f * ease(q), 1.6f, 26);
        }
        if (!own && w > 0.5f && weapon(c) > 0.5f) x.hoop(PALE, (w - 0.5f) * 1.5f, BODY.fist.x, BODY.fist.y, BODY.fist.z, 33f, 4f, 28);      // the circle the spinning blade cuts in the air
        leaves(x, 14, t, own ? 24f : 15f, 40f, ground, 1.5f, w);
        for (int i = 0, all = x.count(16); i < all; i++) {                     // dismissed: the wind winds itself up into the glaive
            float q = (last(c) - 20f - i * 14f / all) / 11f, th = i * 2.4f + q * 7f;
            if (q <= 0f || q >= 1f) continue;
            a.set(cos(th) * 15f, 14f - i, sin(th) * 15f).lerp(BODY.fist, q * q);
            x.mote(a.x, a.y, a.z, 0.5f, i % 2 == 0 ? PALE : MINT, 1f);
        }
    }

    // ================================================================ Focalor Zaleph: Seven-Wind Cyclone
    @Override float grandScale() { return 2.9f; }

    @Override void grand(DjinnSolid x, float b, int seed) {
        float t = b + CHARGE, join = smooth((b + 11f) / 11f);
        for (int i = 0; i < 7; i++) {                                          // seven small cyclones rise round him and run together
            float s = t - 2f - i * 5f, al = window(t, 2f + i * 5f, CHARGE - 2f, 8f, 5f), th = i * 0.8976f + t * 0.06f, r = 40f * (1f - join) + 6f, up = ease(clamp(s / 12f));
            if (al > 0.02f) funnel(x, 2, 11, cos(th) * r, 24f, sin(th) * r, 1.5f, 8f, 36f * up, 2.2f, t * 0.5f + i, 2.5f, al);
        }
        float al = window(b, -4f, 24f, 6f, 17f), grown = ease(clamp((b + 4f) / 10f));
        if (al > 0.02f) {                                                      // and become one that reaches the sky
            funnel(x, 5, 24, 0f, 24f, 0f, 9f * (0.5f + 0.5f * grown), 44f * (0.5f + 0.5f * grown), 104f * grown, 1.6f, t * 0.27f, 9f, al);
            funnel(x, 2, 15, 0f, 24f, 0f, 5f, 24f, 96f * grown, 2.4f, t * 0.42f, 5f, al);
            leaves(x, 26, t * 2f, 30f, 96f, 23f, 4f, al);
        }
        for (int i = 0; i < 4; i++) {
            float q = (b - i * 5f) / 24f;
            if (q > 0f && q < 1f) x.hoop(i % 2 == 0 ? PALE : MINT, 1f - q, 0f, 23.4f, 0f, 6f + 74f * ease(q), 4f, 28);
        }
        x.pool(MINT, Math.max(al * 0.5f, window(t, 6f, 54f, 20f, 6f) * 0.3f), 23.4f, 80f);
    }
}
