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
        k *= passes(w);
        if (k > 0.01f) g.put(Piece.BACKDROP, M.set(BODY.body).translate(0f, 4f, 4.6f).rotateZ(-t * 4f * RAD), k, 1f, 0.6f * clamp(1f - w / 12f), 1f);
        float open = sin(t * 0.30f) * e + sin(t * 0.1f) * 0.3f;                 // the feathers never touch him: they hang as a mantle, and in flight the wind opens and closes them like a wing
        for (int i = 0; i < 14; i++) {
            float side = i % 2 == 0 ? 1f : -1f;
            int n = i / 2;
            if (!detail && n % 2 == 1) continue;
            float x = (w - n * 1.2f) / 14f, y = (off - (6 - n) * 1.1f) / 13f;
            if (x <= 0f || y >= 1f) continue;
            float turn = lerp(DjinnLookConfig.blockyArmour() ? 28f + n * 17f : 126f + n * 8f, 28f + n * 17f, e) - open * (9f + n * 2.6f) + 2f * sin(t * 0.13f + n) + BODY.pace * e * 16f;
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
    /**
     * A whirlwind: billows of dust and cloud that climb round it, dark inside and pale outside, and torn ribbons of wind that race round them. It sways like a tornado. One quad a billow, eighteen a ribbon.
     */
    private static void twister(DjinnSolid x, int billows, int ribbons, float cx, float cy, float cz, float r0, float r1, float height, float spin, float size, float alpha) {
        if (alpha <= 0.02f || height <= 0.5f) return;
        for (int i = 0, all = x.light() || billows == 0 ? 0 : x.count(billows); i < all; i++) {
            float u = (i + 0.5f) / all, th = i * 2.4f + spin * (1.25f - 0.6f * u), r = funnel(r0, r1, u) * (0.82f + 0.2f * noise(i + 500)), z = size * (0.55f + 0.75f * u) * (1f + 0.25f * noise(i + 520));
            x.puff(i % 4, false, TONES[i % TONES.length], alpha * 0.92f, cx + swayX(u, r1, spin) + cos(th) * r, cy - height * u, cz + swayZ(u, r1, spin) + sin(th) * r, z, 0.5f * noise(i + 540));
        }
        for (int i = 0, all = x.count(ribbons); i < all; i++) {
            float go = (0.5f + 0.5f * noise(i + 600) + spin * 0.035f) % 1f, th = i * 2.4f + spin * (1.7f - 0.5f * go), show = alpha * Math.min(1f, sin(3.1416f * go) * 2f) * (x.light() ? 0.45f : 0.95f);
            x.cut();
            for (int k = 0; k <= 9; k++) {
                float q = k / 9f, u = Math.min(1f, go + 0.09f * q), at = th + q * 2.5f, r = funnel(r0, r1, u) * 1.16f + size * 0.35f, w = size * (0.35f + 0.4f * u);
                x.stroke(false, cx + swayX(u, r1, spin) + cos(at) * r, cy - height * u, cz + swayZ(u, r1, spin) + sin(at) * r, cos(at) * w * 0.35f, -w, sin(at) * w * 0.35f, i % 3 == 0 ? MINT : 0xF2FFFA, show, q);
            }
            x.cut();
        }
    }

    private static float funnel(float r0, float r1, float u) { return r0 + (r1 - r0) * u * u * (1.6f - 0.6f * u); }
    private static float swayX(float u, float r1, float spin) { return sin(spin * 0.22f + u * 3.4f) * r1 * 0.3f * u; }
    private static float swayZ(float u, float r1, float spin) { return cos(spin * 0.17f + u * 2.6f) * r1 * 0.3f * u; }

    /** From the shadow inside to the light on its edge. */
    private static final int[] TONES = {0xE4FFF5, 0x8FCDB9, 0x4F8D7E, 0xC6F2E3, 0x6FAF9D};

    /** What it has torn out of the ground: blocks of earth, grass and wood that tumble round in it. */
    private static void torn(DjinnSolid x, int n, float t, float r0, float r1, float height, float size, float alpha) {
        if (alpha <= 0.05f || x.light()) return;
        n = x.count(n);
        for (int i = 0; i < n; i++) {
            float q = (0.5f * noise(i * 5 + 40) + 0.5f + t * 0.009f) % 1f, th = i * 2.4f + t * (0.34f - 0.14f * q), r = (r0 + (r1 - r0) * q * q) * (1.12f + 0.2f * noise(i * 5 + 41)), z = size * (0.7f + 0.4f * noise(i * 5 + 42));
            M.translation(cos(th) * r, 23f - height * q, sin(th) * r).rotateXYZ(t * 0.21f + i, t * 0.17f, i);
            x.block(i % 4 == 0 ? 0x6E5434 : i % 4 == 1 ? 0x7A5A3A : i % 4 == 2 ? 0x5E9A3E : 0x8A8A86, alpha * Math.min(1f, sin(3.1416f * q) * 3f), M, z, z * (i % 4 == 0 ? 2.2f : 1f), z);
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
            twister(x, 16, 5, 0f, 25f + 18f * e, 0f, 1.5f, 8f, 20f * e, t * 0.5f, 4.2f, e);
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
        twister(x, own ? 0 : 26, own ? 8 : 10, 0f, ground, 0f, own ? 20f : 9f, own ? 26f : 17f, own ? 26f : 42f, t * 0.36f, own ? 4f : 5.5f, w * 0.75f);      // no clouds before his own eyes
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
        x.seal(MINT, PALE, window(t, 2f, CHARGE - 13f, 10f, 6f), 72f, -t * 0.012f, ease(clamp(t / 26f)));
        for (int i = 0; i < 7; i++) {                                          // seven small tornadoes rise round him and run together
            float s = t - 2f - i * 5f, al = window(t, 2f + i * 5f, CHARGE - 5f, 8f, 4f), th = i * 0.8976f + t * 0.05f, r = 46f * (1f - join) + 6f, up = ease(clamp(s / 12f));
            twister(x, 24, 3, cos(th) * r, 24f, sin(th) * r, 1f, 10f, 48f * up, t * 0.42f + i, 5f, al);
        }
        float al = window(b, -7f, 26f, 4f, 17f), grown = ease(clamp((b + 7f) / 11f)), wide = 0.45f + 0.55f * grown;
        if (al > 0.02f) {                                                      // and become one storm that reaches the clouds
            twister(x, 84, 15, 0f, 24f, 0f, 7f * wide, 42f * wide, 104f * grown, t * 0.24f, 15f * wide, al);
            torn(x, 34, t, 12f, 54f, 96f, 2.4f, al);
            for (int i = 0, all = x.count(40); i < all; i++) {                 // the cloud it hangs from turns with it
                int ring = i % 4;
                float th = i * 2.4f + t * (0.09f - 0.015f * ring), r = (16f + 23f * ring) * wide, z = (22f + 5f * noise(i + 5)) * wide;
                x.puff(i / 4 % 4, false, ring == 0 ? 0x3E5E56 : i % 3 == 0 ? 0x5C8478 : i % 3 == 1 ? 0x86AEA1 : 0xB4D6CA, al, cos(th) * r, 24f - 108f * grown - 3f * ring + 4f * noise(i + 60), sin(th) * r, z, 0.4f * noise(i + 80));
            }
            for (int i = 0, all = x.count(34); i < all; i++) {                 // and boils up dust where it touches the ground
                float q = (0.5f * noise(i + 700) + 0.5f + t * 0.045f) % 1f, th = i * 2.4f + t * 0.16f, z = (6f + 13f * q) * (0.8f + 0.3f * noise(i + 720));
                x.puff(i % 4, false, i % 3 == 0 ? 0xA8A080 : i % 3 == 1 ? 0xC4D0BA : 0x8FB09E, al * 0.9f * (1f - q) * Math.min(1f, q * 6f), cos(th) * (10f + 44f * q), 21f - 12f * q, sin(th) * (10f + 44f * q), z, 0.4f * noise(i + 740));
            }
        }
        for (int i = 0; i < 8; i++) {                                          // the strike: scythes of wind fly out over the field
            float s = b - (i % 2) * 6f, q = s / 20f, th = i * 0.7854f + 0.3f, r = 12f + 74f * ease(clamp(q)), hi = 11f + 8f * q;
            if (q <= 0f || q >= 1f) continue;
            for (int k = 0; k < 2; k++) {                                      // a crescent, and its echo behind it
                M.translation(cos(th) * (r - k * 7f), 14f - 3f * k, sin(th) * (r - k * 7f)).rotateY(-th - 1.5708f).rotateZ((i % 2 == 0 ? 0.95f : -0.95f) + 0.12f * k);
                x.flat(DjinnSolid.SLASH, true, k == 0 ? 0xD8FFEE : MINT, (1f - q * q) * (k == 0 ? 0.6f : 0.4f), M, hi * 1.25f, hi * 1.25f);
            }
        }
        for (int i = 0; i < 2; i++) {
            float q = (b - i * 7f) / 24f;
            if (q > 0f && q < 1f) x.hoop(i % 2 == 0 ? PALE : MINT, 1f - q, 0f, 23.4f, 0f, 6f + 74f * ease(q), 4f, 32);
        }
        x.pool(MINT, Math.max(al * 0.5f, window(t, 6f, 54f, 20f, 6f) * 0.3f), 23.4f, 80f);
    }
}
