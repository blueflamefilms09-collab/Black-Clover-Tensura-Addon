package com.newuniverse.nusmp.client.relics.djinn;

import com.newuniverse.nusmp.client.relics.djinn.DjinnMeshes.Piece;
import net.minecraft.client.model.PlayerModel;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * Zepar, sound (tools/blender/djinn/act_zepar.py): the axe is struck on the ground three times like a gong. Each strike sends rings of sound out and one up his body, and each leaves a layer of armour: legs, then
 * body and arms, then head and wings. Bat wings, a ring of sound at every beat. Dismissed: one strike, and the rings run back in.
 */
final class DjinnActZepar extends DjinnAct {
    private static final float[] HITS = {7f, 19f, 31f};
    private static final float HALF_HIT = 10f, LAST = 7f, GONG = 33f, WINGS = 37f;
    private static final int WHITE = 0xFFE6DC, CORAL = 0xFF7050, CRIMSON = 0xF01C28;
    private final Vector3f a = new Vector3f(), d = new Vector3f();

    DjinnActZepar() {
        early = 10f;
        plate(Piece.GAUNTLET_R, 11, 17); plate(Piece.VAMBRACE_R, 12, 16); plate(Piece.PAULDRON_R, 13, 15); plate(Piece.CREST, 14, 12);
        plate(Piece.GREAVE_R, 8, 20); plate(Piece.GREAVE_L, 8.7f, 20.5f); plate(Piece.BELT, 9.4f, 21);
        plate(Piece.CHEST, 20, 13); plate(Piece.GAUNTLET_L, 20.7f, 13.5f); plate(Piece.VAMBRACE_L, 22, 14); plate(Piece.PAULDRON_L, 23.5f, 14.5f);
        plate(Piece.HELM, 32, 6); plate(Piece.HORN_L, 34, 6.5f); plate(Piece.HORN_R, 34.7f, 7);
    }

    @Override float end() { return 46f; }
    @Override int heatRgb() { return 0xFF523D; }

    private float last(Clock c) { return c.halfGoes ? c.off + (c.fullGoes ? 0f : early) : Clock.NEVER; }

    @Override float weapon(Clock c) {
        float y = clamp((last(c) - 32f) / 6f);
        return c.half <= 0f ? 0f : ease(clamp(c.half / 9f)) * (1f - y * y);
    }

    private static float hit(float t, float at) { return t < at ? 0f : clamp(1f - (t - at) / 7f); }

    private static float jolt(Clock c) { return Math.max(Math.max(hit(c.half, HALF_HIT), hit(c.off, LAST)), Math.max(hit(c.full, HITS[0]), Math.max(hit(c.full, HITS[1]), hit(c.full, HITS[2])))); }

    private static float up(float t, float at) { return window(t, at - 9f, at - 2.2f, 5f, 2.2f); }

    @Override void turn(Clock c, Limb limb, float[] o) {
        float w = Math.max(window(c.half, 0f, 14f, 5f, 8f), Math.max(window(c.full, 0f, 37f, 3f, 9f), window(c.off, 0f, 15f, 4f, 8f)));
        float r = Math.max(Math.max(up(c.half, HALF_HIT), up(c.off, LAST)), Math.max(up(c.full, HITS[0]), Math.max(up(c.full, HITS[1]), up(c.full, HITS[2])))), j = jolt(c);
        o[1] = 0f;
        switch (limb) {
            case MAIN_ARM -> { o[0] = lerp(9f, -152f, r) - 9f * j * sin(c.now * 5f); o[2] = 6f * r; o[3] = w; }
            case OFF_ARM -> { o[0] = lerp(14f, -34f, r); o[2] = -18f - 12f * r; o[3] = w * 0.85f; }
            default -> { o[0] = lerp(12f, -14f, r) + 8f * j; o[2] = 0f; o[3] = w; }
        }
    }

    @Override void plate(Pieces g, Piece piece, float arrived, float leaving, Matrix4f limb, Clock c) {
        float x = arrived / 6f, y = leaving / 6f, k = 1f, alpha = 1f, heat, shake = 0f;
        if (y >= 1f) return;
        if (x < 1f) { k = 1.5f - 0.5f * back(x); alpha = clamp(x * 4f); heat = 1f - 0.3f * x; shake = 0.9f * (1f - x); }
        else { heat = clamp(1f - (x - 1f) * 0.5f); heat *= heat * 0.8f; }
        if (y > 0f) { k = 1f + 0.35f * y; alpha = 1f - y * y; heat = 0.5f + 0.5f * y; shake = 1.1f * y; }      // shaken to pieces
        M.set(limb);
        if (shake > 0f) M.translateLocal(shake * sin(c.now * 7.1f), 0f, shake * cos(c.now * 6.3f));      // a struck plate trembles
        g.put(piece, M, k, alpha, heat, 1f);
    }

    private static float flap(Clock c) { return sin(c.now * 0.46f) * BODY.swim; }

    @Override void back(Pieces g, Clock c, boolean detail, float beat, boolean fold) {
        float off = c.fullGoes ? c.off : 0f, u = 1f - clamp((off - 4f) / 7f), ring = jolt(c), t = c.now, e = BODY.swim;
        if (u <= 0f) return;
        float k = c.full > GONG ? back(clamp((c.full - GONG) / 8f)) * u * passes(c.full - GONG) : 0f;
        M.set(BODY.body).translate(0.35f * ring * sin(t * 7.1f), 3f, 7.4f);
        if (k > 0.01f) g.put(Piece.BACKDROP, M, k, 1f, ring * 0.4f + clamp(1f - (c.full - GONG) / 10f) * 0.5f, 1f + 0.4f * ring);
        k = c.full > WINGS - 3f ? ease(clamp((c.full - WINGS + 3f) / 9f)) * u : 0f;
        M.set(BODY.body).translate(0f, 11f, 3f).rotateZ(12f * sin(t * 0.13f) * RAD).rotateX((38f + 8f * sin(t * 0.09f) + 24f * e) * RAD);
        g.put(Piece.TAIL, M, k, 1f, clamp(1f - (c.full - WINGS) / 10f), 1f);
        float w = c.full - WINGS;
        if (w <= 0f) return;
        float o = back(clamp(w / 12f)) * u, rest = sin(t * 0.12f) * 5f * (1f - e), wave = flap(c) * 28f + rest, tips = sin(t * 0.46f - 0.9f) * 22f * e + rest * 0.6f, heat = clamp(1f - w / 12f) + (1f - u) * 0.7f;
        if (fold) wings(g, 8f, 62f, 110f, 5.4f, Math.min(1f, w / 4f) * u, heat);
        else wings(g, -40f + 74f * o + wave, 70f - 52f * o, 96f - 74f * o - tips, 5.4f, Math.min(1f, w / 4f) * u, heat);
    }

    // ================================================================ flying: real wings
    @Override boolean flies() { return true; }
    @Override float lean(float pace) { return 10f + 44f * pace; }

    @Override void fly(PlayerModel<?> m, float[] w, boolean right) {
        float k = w[0], s = w[1], q = w[2];
        DjinnActClient.turn(m.rightLeg, (16f + 8f * s + 4f * sin(q)) * RAD, 0f, 0.05f, k);
        DjinnActClient.turn(m.leftLeg, (25f + 6f * s - 4f * sin(q)) * RAD, 0f, -0.05f, k);
        m.rightPants.copyFrom(m.rightLeg);
        m.leftPants.copyFrom(m.leftLeg);
        m.head.xRot -= lean(s) * 0.7f * k * RAD;
        m.hat.copyFrom(m.head);
        if (m.attackTime > 0f) return;
        DjinnActClient.turn(right ? m.rightArm : m.leftArm, (-24f - 20f * s) * RAD, 0f, (right ? 1f : -1f) * 12f * RAD, k);
        DjinnActClient.turn(right ? m.leftArm : m.rightArm, (20f + 10f * s) * RAD, 0f, (right ? -1f : 1f) * 22f * RAD, k);
        m.rightSleeve.copyFrom(m.rightArm);
        m.leftSleeve.copyFrom(m.leftArm);
    }

    @Override void worn(DjinnSolid x, Clock c, boolean own) {
        if (!own && BODY.swim > 0.35f && c.full > WINGS && !c.fullGoes) {
            float per = 6.2832f / 0.46f, down = ((c.now - per * 0.25f) % per + per) % per / per;      // every downbeat pushes a ring of sound under each wing
            for (int side = -1; side <= 1; side += 2) for (int i = 0; i < 2; i++) {
                float q = down - i * 0.16f;
                if (q <= 0f || q >= 1f) continue;
                BODY.body.transformPosition(side * 19f, 6f + 26f * q, 9f + 6f * q, a);
                x.voice(i == 0 ? WHITE : CORAL, (1f - q) * BODY.swim, a.x, a.y, a.z, 4f + 7f * q, 1.3f, 16, c.now * 0.05f);
            }
        }
        if (BODY.lash <= 0f || BODY.lash >= 1f || c.half < 14f) return;
        float fade = 1f - BODY.lash;                                           // a blow rings out from the axe
        for (int i = 0; i < 3; i++) {
            float q = BODY.lash * 1.3f - i * 0.18f;
            if (q > 0f && q < 1f) x.voice(i == 0 ? WHITE : i == 1 ? CORAL : CRIMSON, fade, BODY.tip.x, BODY.tip.y + 4f, BODY.tip.z - 8f * q, (own ? 6f : 3f) + 20f * q, 2.6f - 0.5f * i, 26, c.now * 0.1f);
        }
    }

    // ================================================================ the act
    /** What one strike sends out: three rings over the ground, one behind the other, and cracks where the axe came down. */
    private static void struck(DjinnSolid x, float s, float reach, float cx, float cz, int seed) {
        if (s < 0f || s >= 24f) return;
        for (int i = 0; i < 3; i++) {
            float q = (s - i * 2.2f) / 17f;
            if (q > 0f && q < 1f) x.voice(i == 0 ? WHITE : i == 1 ? CORAL : CRIMSON, 1f - q, 0f, 22.4f, 0f, 4f + reach * ease(q), 2.8f - 0.4f * i, 38, s * 0.07f);
        }
        for (int i = 0; i < 7; i++) {
            float th = i * 0.9f + 0.2f * noise(seed + i), len = (8f + 4f * noise(seed + i + 9)) * ease(clamp(s / 4f));
            x.cut();
            x.band(cx, 23.75f, cz, -sin(th) * 0.55f, 0f, cos(th) * 0.55f, CORAL, 1f - s / 24f);
            x.band(cx + cos(th) * len, 23.75f, cz + sin(th) * len, -sin(th) * 0.08f, 0f, cos(th) * 0.08f, CRIMSON, 1f - s / 24f);
        }
        for (int i = 0, all = x.count(11); i < all; i++) spark(x, seed + 100 + i * 7, s, 14f, cx, 23f, cz, 1.7f, 1.7f, 0.12f, 0.45f, i % 2 == 0 ? WHITE : CORAL);
    }

    @Override void element(DjinnSolid x, Clock c, boolean own) {
        float cx = BODY.tip.x, cz = BODY.tip.z, wide = own ? 2f : 1f, t = c.now;
        for (int j = 0; j < 3; j++) {
            float s = c.full - HITS[j];
            struck(x, s, 32f, cx, cz, 500 + j * 200);
            float lo = j == 0 ? 24f : j == 1 ? 13f : 0f, hi = j == 0 ? 9f : j == 1 ? -3f : -20f;      // and one up his body, which leaves the layer
            for (int i = 0; i < 2; i++) {
                float y = lo + (hi - lo) * smooth((s - i * 1.5f) / 10f);
                if (own && y < 6f) continue;
                x.voice(i == 0 ? WHITE : CRIMSON, window(s, i * 1.5f, 9f + i, 1.5f, 4f), 0f, y, 0f, (9.6f - 1.6f * clamp(s / 12f)) * wide, 1.2f + 0.5f * i, 24, -t * 0.16f);
            }
        }
        struck(x, c.half - HALF_HIT, 20f, cx, cz, 1500);
        float s = c.half - HALF_HIT;                                           // the Half Equip: the ring runs up the weapon arm
        if (s > 0f && s < 12f && !own) {
            (BODY.mainRight ? BODY.armR : BODY.armL).transformPosition(BODY.mainRight ? -1f : 1f, 11f - 13f * smooth(s / 10f), 0f, a);
            for (int i = 0; i < 2; i++) x.voice(i == 0 ? WHITE : CORAL, 1f - s / 12f, a.x, a.y + i * 1.5f, a.z, 4.6f, 1f, 16, t * 0.2f);
        }
        for (int i = 0; i < 3; i++) x.voice(i == 0 ? WHITE : i == 1 ? CORAL : CRIMSON, window(c.off, LAST + i * 6f, LAST + 14f + i * 6f, 4f, 3f), 0f, 22.4f, 0f, 32f - 29f * smooth((c.off - LAST - i * 6f) / 16f), 2.4f - 0.3f * i, 38, -t * 0.09f);
        for (int i = 0; i < 3 && !own; i++) {                                  // the gong's own rings, standing behind him
            float q = (c.full - GONG - 2f - i * 4f) / 15f;
            if (q <= 0f || q >= 1f) continue;
            float r = 8f + 17f * ease(q);
            x.cut();
            for (int k = 0, n = x.count(26); k <= n; k++) {
                float th = (k % n) * 6.2832f / n, cs = cos(th), sn = sin(th);
                BODY.body.transformPosition(cs * r, 3f + sn * r, 9f, a);
                BODY.body.transformDirection(cs, sn, 0f, d);
                x.band(a.x, a.y, a.z, d.x * 0.8f, d.y * 0.8f, d.z * 0.8f, i % 2 == 0 ? WHITE : CORAL, 1f - q);
            }
        }
    }

    // ================================================================ Zepar Fang: Titan's Fall
    private static final int BRONZE = 0xE0A83C, OLD = 0xA8701E, SHINE = 0xFFE08A, WOOD = 0x5A1C22, IRON = 0x3A1218;
    @Override float grandScale() { return 2.2f; }

    /** The titan's axe, its butt at the origin of {@link #M} and its head at -x: he strikes the gong with its flat back. */
    private static void axe(DjinnSolid x, float alpha) {
        if (alpha <= 0.02f) return;
        for (int k = 0; k < 7; k++) part(x, k % 2 == 0 ? CRIMSON : CORAL, alpha, -5f - 9.4f * k, 0f, 0f, 4.7f, k % 2 == 0 ? 1.7f : 2.1f, k % 2 == 0 ? 1.7f : 2.1f);
        part(x, SHINE, alpha, -66f, 0f, 0f, 5f, 4f, 5.4f);
        for (int k = -4; k <= 4; k++) {                                        // the blade, a crescent of steps
            float v = k / 4f, out = 15f - 6f * v * v;
            part(x, CRIMSON, alpha, -66f + 4.6f * k, 4f + out * 0.5f, 0f, 2.3f, out * 0.5f, 1.7f);
            part(x, WHITE, alpha, -66f + 4.6f * k, 4f + out + 1.4f, 0f, 2.3f, 1.6f, 1f);
        }
        part(x, BRONZE, alpha, -66f, -7f, 0f, 3f, 4f, 3f);
    }

    /** One block of what stands at {@link #M}. */
    private static void part(DjinnSolid x, int rgb, float alpha, float px, float py, float pz, float hx, float hy, float hz) { x.block(rgb, alpha, M2.set(M).translate(px, py, pz), hx, hy, hz); }

    /** The gong of a giant in its frame, its middle at the origin of {@link #M}, {@code swing} radians to and fro. About 290 quads. */
    private static void gong(DjinnSolid x, float alpha, float swing, float heat, float t) {
        if (alpha <= 0.02f) return;
        for (int side = -1; side <= 1; side += 2) {                            // two posts with feet, a beam with raised ends
            part(x, WOOD, alpha, side * 43f, 4f, 0f, 3f, 44f, 3f);
            part(x, IRON, alpha, side * 43f, 45f, 0f, 6f, 3f, 11f);
            part(x, BRONZE, alpha, side * 43f, 20f, 0f, 3.6f, 2f, 3.6f);
            part(x, BRONZE, alpha, side * 43f, -24f, 0f, 3.6f, 2f, 3.6f);
            part(x, WOOD, alpha, side * 53f, -46f, 0f, 6f, 2.6f, 3.4f);
            part(x, BRONZE, alpha, side * 60f, -51f, 0f, 2.6f, 5f, 3f);
        }
        part(x, WOOD, alpha, 0f, -43f, 0f, 50f, 3f, 3.6f);
        part(x, IRON, alpha, 0f, -47.5f, 0f, 44f, 1.6f, 5f);
        M.translate(0f, -40f, 0f).rotateX(swing).translate(0f, 40f, 0f);
        for (int side = -1; side <= 1; side += 2) part(x, CRIMSON, alpha, side * 15f, -35f, 0f, 1f, 6f, 1f);      // the ropes
        for (int k = -5; k <= 5; k++) {                                        // the disc, a round of steps
            float w = (float) Math.sqrt(1f - k * k / 33f) * 31f;
            part(x, glow(k % 2 == 0 ? BRONZE : 0xD69A30, heat), alpha, 0f, k * 5.6f, 0f, w, 2.85f, 1.6f);
        }
        for (int i = 0, all = 24; i < all; i++) {                              // its rim, and the ring of nails inside
            float th = i * 6.2832f / all;
            M2.set(M).rotateZ(th).translate(32.5f, 0f, 0f);
            x.block(glow(i % 2 == 0 ? OLD : 0x8C5A16, heat), alpha, M2, 2.6f, 4.4f, 3.4f);
            if (i % 2 == 0) x.block(glow(SHINE, heat), alpha, M2.translate(-12f, 0f, 0f), 1.6f, 1.6f, 3f);
        }
        M.rotateZ(0.7854f);
        part(x, glow(OLD, heat), alpha, 0f, 0f, 0f, 10f, 10f, 2.6f);
        M.rotateZ(0.7854f);
        part(x, glow(BRONZE, heat), alpha, 0f, 0f, 0f, 9f, 9f, 4f);
        part(x, glow(SHINE, heat), alpha, 0f, 0f, 0f, 5.5f, 5.5f, 5.4f);
    }

    /** Struck metal lights up. */
    private static int glow(int rgb, float k) {
        int r = rgb >> 16 & 255, g = rgb >> 8 & 255, b = rgb & 255;
        return (int) (r + (255 - r) * k) << 16 | (int) (g + (240 - g) * k) << 8 | (int) (b + (215 - b) * k);
    }

    @Override void grand(DjinnSolid x, float b, int seed) {
        float t = b + CHARGE, here = window(t, 4f, CHARGE + 32f, 14f, 14f), z = OWN ? -92f : 36f, y = -23f, rise = 74f * (1f - ease(clamp((t - 4f) / 22f)));
        x.seal(CRIMSON, WHITE, window(t, 2f, CHARGE - 4f, 10f, 6f), 88f, t * 0.01f, ease(clamp(t / 26f)));
        // the gong rises out of the ground behind him (before him, for his own eyes), and a titan's axe draws back beside it
        float ring = b < 0f ? 0f : (float) Math.exp(-b * 0.06f), swing = 0.34f * ring * sin(b * 0.55f), heat = b < 0f ? 0f : clamp(1f - b / 16f);
        M.translation(sin(YAW * RAD) * z, y + rise, -cos(YAW * RAD) * z).rotateY(-YAW * RAD);
        gongAt.set(M);
        gong(x, here, swing, heat, t);
        float pull = 1.15f * smooth((t - 22f) / 24f) + 0.25f * smooth((b + 12f) / 6f), hit = smooth((b + 5f) / 5f), front = OWN ? -1f : 1f;
        M.set(gongAt).translate(66f, 0f, front * 12f).rotateY(front * (pull * (1f - hit * hit) + 0.5f * smooth((b - 3f) / 14f)));
        axe(x, window(t, 18f, CHARGE + 12f, 14f, 12f));
        for (int i = 0; i < 5; i++) {                                          // the beat gathers over him
            float s = t - 6f - i * 9f;
            x.voice(i % 3 == 0 ? WHITE : i % 3 == 1 ? CORAL : CRIMSON, window(s, 0f, 13f, 4f, 4f), 0f, 22f, 0f, 78f - 62f * smooth(s / 14f), 4f, 36, (i % 2 == 0 ? -0.08f : 0.08f) * t);
        }
        x.pool(CRIMSON, window(b, 0f, 4f, 1f, 20f), 23.3f, 90f);
        if (b < 0f) return;
        for (int i = 0; i < 3; i++) {                                          // the tone leaves the disc in standing rings
            float q = (b - i * 5f) / 20f;
            if (q <= 0f || q >= 1f) continue;
            float r = 12f + 46f * ease(q), go = front * 66f * q;
            int all = x.count(24);
            for (int k = 0; k < all; k++) {
                M.set(gongAt).translate(0f, 0f, go).rotateZ(k * 6.2832f / all + b * 0.03f).translate(r, 0f, 0f);
                x.block(i == 0 ? WHITE : i == 1 ? CORAL : CRIMSON, 1f - q, M, (3f + 4f * DjinnSolid.loud(k)) * (1f - 0.4f * q), Math.min(3f, r * 0.11f), 1f);
            }
        }
        for (int i = 0, all = x.count(28); i < all && b < 26f; i++) {          // dust is beaten out of the ground
            float q = clamp(b / 26f), th = i * 2.4f, r = 14f + 66f * ease(q) * (0.8f + 0.25f * noise(i + 300));
            x.puff(i % 4, false, i % 3 == 0 ? 0xE0A9A0 : 0xA88C84, (1f - q) * 0.8f, cos(th) * r, 21f - 9f * q, sin(th) * r, 7f + 11f * q, 0.5f * noise(i + 320));
        }
        for (int i = 0; i < 4; i++) {                                          // and the ground answers in rings as high as he is
            float q = (b - 3f - i * 5f) / 28f;
            if (q > 0f && q < 1f) x.voice(i % 3 == 0 ? WHITE : i % 3 == 1 ? CORAL : CRIMSON, 1f - q * q, 0f, 22f - 5f * q, 0f, 6f + 78f * ease(q), (12f - 1.6f * i) * (1f - 0.5f * q), 40, b * 0.05f);
        }
        for (int i = 0, all = x.count(12); i < all; i++) {                     // rifts
            float th = i * 6.2832f / all + 0.15f * noise(i + 30), len = (46f + 22f * noise(i + 50)) * ease(clamp(b / 6f)), al = window(b, 0f, 24f, 1f, 18f), w = i % 2 == 0 ? 1.3f : 0.8f;
            if (al <= 0.02f) break;
            a.set(cos(th) * 6f, 23.7f, sin(th) * 6f);
            d.set(cos(th) * len * 0.6f, 23.7f, sin(th) * len * 0.6f);
            x.link(i % 2 == 0 ? CRIMSON : CORAL, al, a, d, w, w * 0.4f);
            float q = th + 0.12f * noise(i + 80);
            a.set(cos(q) * len, 23.7f, sin(q) * len);
            x.link(i % 2 == 0 ? CRIMSON : CORAL, al, d, a, w * 0.5f, w * 0.3f);
        }
        for (int i = 0, all = x.count(26); i < all; i++) {                     // slabs of the ground jump at the blow
            float th = 3.14f * noise(i * 3 + 200), r = 34f + 22f * noise(i * 3 + 201), q = b - r * 0.16f, h = (2.4f + 0.8f * noise(i * 3 + 202)) * q - 0.16f * q * q, s = 2.2f + 1f * noise(i + 260);
            if (q <= 0f || h <= 0f) continue;
            M.translation(cos(th) * r, 24f - h, sin(th) * r).rotateY(th).rotateX(q * 11f * RAD);
            x.block(i % 3 == 0 ? 0x6A9A44 : i % 3 == 1 ? 0x7A5A3C : 0x6A666C, 1f, M, s, s * 0.6f, s);
        }
    }

    private final Matrix4f gongAt = new Matrix4f();
}
