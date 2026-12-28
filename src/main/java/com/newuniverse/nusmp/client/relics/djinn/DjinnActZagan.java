package com.newuniverse.nusmp.client.relics.djinn;

import com.newuniverse.nusmp.client.relics.djinn.DjinnMeshes.Piece;
import net.minecraft.client.model.PlayerModel;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * Zagan, life (tools/blender/djinn/act_zagan.py): he taps the staff once, roots break the ground and climb him, a bud swells where each piece will be and opens into it. He flies standing on a great open flower,
 * no wings. Dismissed, the armour withers into petals that blow back into the staff.
 */
final class DjinnActZagan extends DjinnAct {
    private static final float TAP = 7f, ARCH = 36f, LEAVE = 6f;
    private static final int LIME = 0xB4FF66, LEAF = 0x3F8F2E, WOOD = 0x7A4E28, PINK = 0xE0568A, BLUSH = 0xFFC0D6;
    private final Vector3f a = new Vector3f(), b = new Vector3f(), p = new Vector3f(), d = new Vector3f();

    DjinnActZagan() {
        early = 8f;
        plate(Piece.GAUNTLET_R, 6, 19); plate(Piece.VAMBRACE_R, 9, 18); plate(Piece.PAULDRON_R, 12, 17); plate(Piece.CREST, 16, 9);
        plate(Piece.GREAVE_R, 14, 20); plate(Piece.GREAVE_L, 15.8f, 19); plate(Piece.BELT, 17.6f, 17); plate(Piece.CHEST, 19.4f, 15); plate(Piece.GAUNTLET_L, 21.5f, 13); plate(Piece.VAMBRACE_L, 23.3f, 12);
        plate(Piece.PAULDRON_L, 25, 11); plate(Piece.HELM, 27, 7); plate(Piece.HORN_L, 30, 3); plate(Piece.HORN_R, 30, 3);
    }

    @Override float end() { return 50f; }
    @Override int heatRgb() { return 0x8CFF38; }

    private float last(Clock c) { return c.halfGoes ? c.off + (c.fullGoes ? 0f : early) : Clock.NEVER; }

    @Override float weapon(Clock c) {
        float y = clamp((last(c) - 36f) / 6f);
        return c.half <= 0f ? 0f : ease(clamp(c.half / 10f)) * (1f - y * y);
    }

    @Override void turn(Clock c, Limb limb, float[] o) {
        float w = Math.max(window(c.half, 0f, 14f, 6f, 8f), Math.max(window(c.full, 0f, 36f, 4f, 12f), window(c.off, 0f, 16f, 4f, 9f)));
        float up = Math.max(window(c.full, 0f, TAP - 3f, 4f, 3f), Math.max(window(c.off, 0f, LEAVE - 2.5f, 3f, 2.5f), 0.4f * window(c.half, 0f, 14f, 6f, 8f))), open = window(c.full, TAP + 4f, 36f, 10f, 12f);
        o[1] = 0f;
        switch (limb) {
            case MAIN_ARM -> { o[0] = lerp(9f, -96f, up) - 14f * open; o[2] = 0f; o[3] = w; }
            case OFF_ARM -> { o[0] = -34f * open - 10f; o[2] = -30f * open; o[3] = w * 0.9f; }      // the free hand opens with the buds
            default -> { o[0] = -8f * open + 6f * (1f - up); o[2] = 0f; o[3] = w; }
        }
    }

    @Override void plate(Pieces g, Piece piece, float arrived, float leaving, Matrix4f limb, Clock c) {
        float x = arrived / 11f, y = leaving / 8f, k = 1f, heat;
        if (x < 0.35f || y >= 1f) return;                                      // only the bud is there yet
        M.set(limb);
        if (x < 1f) { k = back((x - 0.35f) / 0.65f); heat = 0.9f - x * 0.45f; M.rotateY(50f * (1f - x) * RAD); }
        else { heat = clamp(1f - (arrived - 11f) / 12f); heat *= heat * 0.55f; }
        if (y > 0f) { k = 1f - ease(y); heat = 0.8f; }
        g.put(piece, M, k, 1f, heat, 1f);
    }

    @Override void back(Pieces g, Clock c, boolean detail, float beat, boolean fold) {
        float off = c.fullGoes ? c.off : 0f, t = c.now, s = c.full - ARCH;
        float k = s > 0f ? ease(clamp(s / 14f)) * (1f - ease(clamp((off - 4f) / 9f))) : 0f;
        g.put(Piece.BACKDROP, M.set(BODY.body).translate(0f, 13f - 12f * k, 5f).rotateZ(2f * sin(t * 0.06f) * RAD), k, 1f, 0.6f * clamp(1f - s / 16f), 1f);
        k = ease(clamp(BODY.swim * 1.8f)) * (1f - clamp(off / 9f));            // the flower comes up closed, opens, carries him, closes and sinks
        if (k <= 0.02f) return;
        float o = smooth((BODY.swim - 0.35f) / 0.6f) * (1f - clamp(off / 9f));
        M2.translation(0f, 25.4f + 3f * (1f - k), 0f).rotateY(t * 1.6f * RAD);
        g.put(Piece.HEART, M2, k, 1f, 0.2f, 1f);
        for (int i = detail ? 0 : 7; i < 14; i++) {
            int r = i / 7, n = i % 7;
            float lift = (r == 1 ? 72f : 64f) * (1f - o) + (r == 1 ? 10f : -6f) * o + 3f * sin(t * 0.2f + i) + 10f * BODY.pace * o;
            M.set(M2).translate(0f, r * 0.8f - 0.4f, 0f).rotateY((n * 360f / 7f + r * 26f) * RAD).rotateX(-lift * RAD).translate(0f, 0f, -2f);
            g.put(Piece.PETAL, M, k * (r == 1 ? 0.95f : 1.12f), 1f, 0.25f * (1f - o) * k, 1f);
        }
    }

    // ================================================================ flying: he stands on the flower
    @Override boolean flies() { return true; }
    @Override float lean(float pace) { return 2f + 9f * pace; }

    @Override void fly(PlayerModel<?> m, float[] w, boolean right) {
        float k = w[0], s = w[1], q = w[2], side = right ? 1f : -1f;
        DjinnActClient.turn(m.rightLeg, 0f, 0.1f, 0.05f, k);
        DjinnActClient.turn(m.leftLeg, 0f, -0.1f, -0.05f, k);
        m.rightPants.copyFrom(m.rightLeg);
        m.leftPants.copyFrom(m.leftLeg);
        if (m.attackTime > 0f) return;
        DjinnActClient.turn(right ? m.rightArm : m.leftArm, (-24f - 12f * s + 2f * sin(q)) * RAD, 0f, side * 8f * RAD, k);
        DjinnActClient.turn(right ? m.leftArm : m.rightArm, (-30f + 4f * sin(q)) * RAD, 0f, -side * (24f + 4f * cos(q)) * RAD, k);
        m.rightSleeve.copyFrom(m.rightArm);
        m.leftSleeve.copyFrom(m.leftArm);
    }

    @Override void worn(DjinnSolid x, Clock c, boolean own) {
        float e = BODY.swim * (c.fullGoes ? 1f - smooth(c.off / 8f) : 1f), t = c.now;
        if (!own && e > 0.1f && c.full > 0f) {
            for (int i = 0, all = x.count(9); i < all; i++) {                  // loose petals trail from the flower
                float q = ((t / 34f + i / (float) all) % 1f), th = i * 2.4f;
                M.translation(cos(th) * (9f + 5f * q) + 2f * sin(t * 0.23f + i), 26f + 18f * q, sin(th) * (9f + 5f * q) + 14f * q * BODY.pace).rotateX(t * 0.2f + i).rotateZ(t * 0.13f);
                x.leaf(M, 0.7f, 2f, i % 2 == 0 ? PINK : BLUSH, e * Math.min(1f, (1f - q) * 3f));
            }
            for (int i = 0; i < 6; i++) {
                float q = (t / 30f + i / 6f) % 1f, th = i * 2.1f;
                x.mote(cos(th) * 11f, 27f - 22f * q, sin(th) * 11f, 0.3f * e * sin(q * 3.14f), LIME, 0.9f);
            }
        }
        if (BODY.lash <= 0f || BODY.lash >= 1f || c.half < 14f) return;
        float fade = 1f - BODY.lash;                                           // a blow: a vine whips out of the staff, thorned and flowering
        x.cut();
        for (int k = 0, n = x.count(12); k <= n && !x.light(); k++) {
            float u = k / (float) n;
            vine(u, BODY.lash, a);
            vine(u + 0.04f, BODY.lash, b);
            x.tube(a, d.set(b).sub(a), (0.9f * (1f - u) + 0.08f) * Math.min(1f, fade * 3f), 4, u > 0.7f ? LEAF : WOOD, 1f);
        }
        for (int i = 0; i < 7; i++) {
            vine(0.2f + i * 0.12f, BODY.lash, a);
            M.translation(a).rotateY(i * 2.4f).rotateX(1f + 0.4f * sin(t * 0.4f + i));
            x.leaf(M, 0.9f, 2.6f, i % 3 == 0 ? PINK : LEAF, Math.min(1f, fade * 3f));
        }
    }

    private static void vine(float u, float blow, Vector3f out) {
        out.set(BODY.tip).sub(BODY.fist).normalize().mul(26f * u * sin(blow * 3.1416f)).add(BODY.tip);
        out.add(7f * sin(u * 6f - blow * 9f) * u, 5f * sin(u * 8f - blow * 12f) * u, 0f);
    }

    // ================================================================ the act
    /** Where root h is at u: 0 at the staff, 0.35 at his feet, 1 round his chest. */
    private static void root(int h, float u, float cx, float cz, Vector3f out) {
        float q = h * 1.5708f + 0.4f;
        if (u < 0.35f) {
            float k = u / 0.35f, bend = sin(k * 6f + h) * 2.2f * (1f - k) * k * 2f;
            out.set(cx * (1f - k) + cos(q) * 6.6f * k + bend, 23.5f, cz * (1f - k) + sin(q) * 5.4f * k + bend);
        } else {
            float k = (u - 0.35f) / 0.65f, th = q + k * 5f * (h % 2 == 0 ? -1f : 1f), r = 1f - 0.1f * k;
            out.set(cos(th) * 6.9f * r, 23.5f - 27f * k, sin(th) * 5.8f * r);
        }
    }

    @Override void element(DjinnSolid x, Clock c, boolean own) {
        float t = c.now, s = c.full - TAP, cx = BODY.tip.x, cz = BODY.tip.z;
        float stay = window(s, -1f, 34f, 1f, 9f) * (c.fullGoes ? 0f : 1f);
        if (s > 0f && stay > 0.02f && !x.light()) for (int h = 0; h < 4; h++) {      // four roots: along the ground from the staff to his feet, then up round him
            float grown = clamp((s - h) / 22f) * (own ? 0.5f : 1f);
            int n = x.count(21);
            x.cut();
            for (int k = 0; k <= n; k++) {
                float u = k / (float) n * grown;
                root(h, u, cx, cz, a);
                root(h, u + 0.02f, cx, cz, b);
                x.tube(a, d.set(b).sub(a), (0.95f * (1f - 0.75f * k / n) + 0.05f) * stay, 4, k % 5 < 3 ? WOOD : 0x5E6B2A, 1f);
            }
            for (int i = 1; i < 7; i++) {
                float u = i / 7f;
                if (u > grown) break;
                root(h, u, cx, cz, a);
                M.translation(a).rotateY(i * 77f * RAD).rotateX(40f * RAD);
                x.leaf(M, 1f * stay, 2.8f * stay * back(clamp((grown - u) * 6f)), i % 3 == 0 ? BLUSH : LEAF, 1f);
            }
        }
        for (Piece piece : on.keySet()) {                                      // the buds: they swell, open, and their petals fall
            Matrix4f limb = BODY.of(piece);
            if (own && limb != BODY.armL && limb != BODY.armR) continue;
            float q = arrived(key(piece, BODY.mainRight), c) / 11f;
            if (q <= 0f || q >= 1.5f || leaving(key(piece, BODY.mainRight), c) > 0f) continue;
            bud(piece, a);
            float size = back(clamp(q / 0.35f)) * (1f - clamp((q - 0.95f) / 0.55f));
            for (int i = 0; i < 6; i++) {
                M.set(limb).translate(a.x, a.y, a.z).rotateZ((i * 60f + 40f * q) * RAD).rotateX(80f * smooth((q - 0.3f) / 0.5f) * RAD).translate(0f, 0f, -0.7f);
                x.leaf(M, 1.5f * size, 4.8f * size, i % 2 == 0 ? PINK : BLUSH, 1f);
            }
            limb.transformPosition(a.x, a.y, a.z, p);
            x.flare(LIME, window(q, 0f, 0.65f, 0.3f, 0.4f) * 0.7f, p, 4.5f);
        }
        for (int i = 0; i < 4; i++) {                                          // light runs out over the ground from the tap
            float q = (i == 3 ? c.off - LEAVE : s - i * 5f) / 18f;
            if (q > 0f && q < 1f) x.hoop(LIME, (1f - q) * 0.9f, cx * (1f - q), 23.6f, cz * (1f - q), 3f + 25f * ease(q), 1.1f, 28);
        }
        float lawn = Math.max(window(s, 0f, 60f, 1f, 14f), 0f) * (c.fullGoes ? 0f : 1f);
        if (lawn > 0.02f) for (int i = 0, all = x.count(34); i < all; i++) {   // a small circle of grass and flowers stays while he changes
            float th = 3.14f * noise(i * 3 + 500), r = 14.5f + 7.5f * noise(i * 3 + 501), g = back(clamp((s - 2f - r * 0.6f) / 7f)) * lawn, sway = 7f * sin(t * 0.15f + i);
            if (g <= 0.02f) continue;
            M.translation(cos(th) * r, 24f, sin(th) * r).rotateY(i * 2.1f).rotateZ(sway * RAD);
            x.leaf(M, 0.55f * g, (3.4f + 1.4f * noise(i + 540)) * g, i % 5 == 0 ? BLUSH : i % 2 == 0 ? LEAF : 0x5DB23C, 1f);
        }
        if (c.half > 0f && c.half < 26f) for (int i = 0; i < 10; i++) {        // the staff sprouts out of the hand
            float q = (c.half - i * 1.1f) / 13f;
            if (q <= 0f || q >= 1f) continue;
            a.set(BODY.fist).lerp(BODY.tip, i / 10f);
            M.translation(a).rotateY(i * 2.4f + q).rotateX(60f * RAD);
            x.leaf(M, 0.9f * sin(q * 3.14f), 3.2f * sin(q * 3.14f), i % 3 == 0 ? PINK : LEAF, 1f);
        }
        if (c.halfGoes) for (int i = 0, all = x.count(44); i < all; i++) {     // dismissed: petals blow off him into the head of the staff
            float q = (last(c) - 3f - i * 24f / all) / 13f, th = 3.14f * noise(i * 3 + 600);
            if (q <= 0f || q >= 1f) continue;
            a.set(cos(th) * (own ? 14f : 6f), 5.5f + 15f * noise(i * 3 + 601), sin(th) * (own ? 14f : 5f)).lerp(BODY.tip, smooth(q));
            a.add(sin(q * 6.28f + i) * 5f * (1f - q), -6f * sin(3.14f * q), cos(q * 6.28f + i) * 5f * (1f - q));
            M.translation(a).rotateX(t * 0.23f + i).rotateZ(t * 0.16f);
            x.leaf(M, 0.8f, 2.1f, i % 3 == 0 ? PINK : i % 3 == 1 ? BLUSH : LEAF, Math.min(1f, Math.min(q * 8f, (1f - q) * 5f)));
        }
        for (int i = 0, all = x.count(12); i < all; i++) {                     // seeds of light
            float q = (s - 6f - i * 32f / all) / 26f, th = i * 2.4f;
            if (q > 0f && q < 1f) x.mote(cos(th) * 13f, 21f - 14f * q, sin(th) * 12f, 0.32f * sin(q * 3.14f), LIME, 1f);
        }
    }

    /** The middle of the bud a piece opens out of, on its limb. */
    private static void bud(Piece piece, Vector3f o) {
        switch (piece) {
            case GREAVE_L, GREAVE_R -> o.set(0f, 7f, -3f);
            case BELT -> o.set(0f, 10f, -3.6f);
            case CHEST -> o.set(0f, 4f, -4f);
            case GAUNTLET_L -> o.set(1f, 10f, -2f);
            case GAUNTLET_R -> o.set(-1f, 10f, -2f);
            case VAMBRACE_L -> o.set(1f, 6f, -3f);
            case VAMBRACE_R -> o.set(-1f, 6f, -3f);
            case PAULDRON_L -> o.set(1f, -2f, -2f);
            case PAULDRON_R -> o.set(-1f, -2f, -2f);
            case HELM -> o.set(0f, -8f, -2f);
            case HORN_L -> o.set(3f, -9f, 0f);
            case HORN_R -> o.set(-3f, -9f, 0f);
            default -> o.set(0f, -7f, -5f);
        }
    }

    // ================================================================ Zagan Genesis: Bloom of Life
    @Override float grandScale() { return 2.8f; }

    /** One great petal of ring r, curved like a spoon: 12 quads. */
    private void petal(DjinnSolid x, float turn, float lift, float len, float half, int root, int tip) {
        if (x.light() || len <= 0.2f) return;
        M.translation(0f, 23.6f, 0f).rotateY(turn);
        x.cut();
        for (int k = 0; k < 5; k++) {
            float u = k / 4f, bend = lift * (1f - 0.75f * u), w = half * (k == 0 ? 0.3f : k == 1 ? 0.8f : k == 2 ? 1f : k == 3 ? 0.78f : 0.06f);
            float out = 0f, high = 0f;
            for (int j = 0; j < 8; j++) { float v = u * (j + 0.5f) / 8f, an = lift * (1f - 0.75f * v); out += cos(an) * u * len / 8f; high += sin(an) * u * len / 8f; }
            for (int i = 0; i < 4; i++) {
                float v = i / 1.5f - 1f, cup = Math.abs(v) * w * 0.28f;
                M.transformPosition(v * w, -high - cup * cos(bend), -out - 4f + cup * sin(bend), a);
                x.dot(a.x, a.y, a.z, i == 1 || i == 2 ? k < 2 ? root : tip : k < 3 ? root : BLUSH, 1f);
            }
            x.endRow();
        }
    }

    @Override void grand(DjinnSolid x, float b, int seed) {
        float t = b + CHARGE, up = ease(clamp((b + 16f) / 14f)) * (1f - smooth((b - 36f) / 11f));
        for (int i = 0; i < 4; i++) {                                          // the life of the field runs to him first
            float s = t - 4f - i * 11f;
            x.hoop(i % 2 == 0 ? LIME : PINK, window(s, 0f, 13f, 5f, 4f), 0f, 23.3f, 0f, 60f - 50f * smooth(s / 15f), 2.4f, 36);
        }
        for (int i = 0, all = x.count(40); i < all; i++) {                     // grass and flowers spring up over the whole field
            float th = i * 2.4f, r = 10f + 52f * (float) Math.sqrt((i + 0.5f) / all), g = back(clamp((t - 8f - r * 0.55f) / 9f)) * (1f - smooth((b - 34f) / 12f));
            if (g <= 0.02f) continue;
            M.translation(cos(th) * r, 24f, sin(th) * r).rotateY(i * 1.3f).rotateZ(8f * sin(t * 0.13f + i) * RAD);
            x.leaf(M, 1.2f * g, (6f + 2.5f * noise(i + 3)) * g, i % 5 == 0 ? BLUSH : i % 2 == 0 ? LEAF : 0x5DB23C, 1f);
        }
        if (up > 0.02f) for (int r = 0; r < 3; r++) for (int i = 0; i < 9; i++) {      // one flower as wide as the field opens round him
            float open = smooth((b + 5f - r * 4f) / 20f) * (1f - smooth((b - 32f) / 12f)), lift = lerp(82f, r == 0 ? 4f : r == 1 ? 13f : 24f, open) + 2f * sin(t * 0.15f + i);
            petal(x, (i * 40f + r * 20f) * RAD, lift * RAD, (r == 0 ? 64f : r == 1 ? 44f : 24f) * up, (r == 0 ? 15f : r == 1 ? 11f : 7.5f) * up, r == 2 ? 0xF07AA8 : r == 1 ? PINK : 0xB83468, r == 0 ? PINK : BLUSH);
        }
        x.pool(LIME, window(b, 0f, 20f, 4f, 20f) * 0.5f, 23f, 80f);
        if (b < 0f) return;
        for (int h = 0; h < 3; h++) {                                          // three stems of light wind up over him and open into a crown
            float grown = ease(clamp(b / 18f)), al = window(b, 0f, 30f, 2f, 14f);
            int n = x.count(20);
            if (al <= 0.02f) break;
            x.cut();
            for (int k = 0; k <= n; k++) {
                float u = k / (float) n * grown;
                stem(h, u, a);
                stem(h, u + 0.02f, d);
                x.tube(a, d.sub(a), (x.light() ? 2.2f : 1f) * (1f - 0.7f * k / n), 4, LIME, al * (x.light() ? 0.35f : 0.9f));
            }
            for (int i = 1; i < 9; i++) {
                float u = i / 9f;
                if (u > grown) break;
                stem(h, u, a);
                M.translation(a).rotateY(i * 2.1f).rotateX(50f * RAD);
                x.leaf(M, 2.2f, 7f, i > 6 ? PINK : LIME, al);
            }
        }
        for (int i = 0; i < 3; i++) {
            float q = (b - i * 7f) / 26f;
            if (q > 0f && q < 1f) x.hoop(i % 2 == 0 ? LIME : PINK, 1f - q, 0f, 22.8f, 0f, 6f + 72f * ease(q), 3f, 28);
        }
        for (int i = 0, all = x.count(32); i < all; i++) {                     // seeds of light rise over everyone who stands in it
            float q = (b - 2f - i * 24f / all) / 24f, th = i * 2.4f + q * 0.5f, r = 33f + 25f * noise(i + 70);
            if (q > 0f && q < 1f) x.mote(cos(th) * r, 20f - 34f * q, sin(th) * r, 0.9f * sin(q * 3.14f), i % 3 == 0 ? BLUSH : LIME, 1f);
        }
    }

    private static void stem(int h, float u, Vector3f out) {
        float th = h * 2.094f + u * 5f, r = 15f * sin(3.1416f * (0.15f + 0.7f * u)) + 48f * Math.max(0f, u - 0.75f);
        out.set(cos(th) * r, 23f - 74f * u, sin(th) * r);
    }
}
