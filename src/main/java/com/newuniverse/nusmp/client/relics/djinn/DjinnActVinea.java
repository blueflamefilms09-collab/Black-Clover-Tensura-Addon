package com.newuniverse.nusmp.client.relics.djinn;

import com.newuniverse.nusmp.client.relics.djinn.DjinnMeshes.Piece;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * Vinea, water (tools/blender/djinn/act_vinea.py): both arms draw slow circles and the player water-bends the armour on. A stream winds down the arm, two climb the body from the ground, every limb is
 * wrapped in hoops of water that harden into plate, a crescent moon rises behind the back and the tide falls outward. Dismissed, it all melts back into the trident.
 */
final class DjinnActVinea extends DjinnAct {
    private static final float BEND = 4f, MOON = 18f, WINGS = 32f;
    private static final int DEEP = 0x1C6AD6, FOAM = 0xC4EDFF, SHINE = 0x0C4C9C;
    /** When a ripple starts, and on which clock: 0 the Half Equip, 1 the Full Equip, 2 the dismissal. */
    private static final float[][] RIPPLES = {{0, 2}, {0, 12}, {1, 2}, {1, 10}, {1, 18}, {1, 26}, {2, 12}, {2, 20}, {2, 32}};
    private final Vector3f a = new Vector3f(), b = new Vector3f(), d = new Vector3f(), p = new Vector3f();

    DjinnActVinea() {
        early = 8f;
        plate(Piece.PAULDRON_R, 12, 16); plate(Piece.VAMBRACE_R, 16, 18); plate(Piece.GAUNTLET_R, 20, 20); plate(Piece.CREST, 25, 9);
        plate(Piece.GREAVE_R, 10, 14); plate(Piece.GREAVE_L, 12, 14); plate(Piece.BELT, 16, 13); plate(Piece.CHEST, 20, 11); plate(Piece.PAULDRON_L, 23, 8);
        plate(Piece.VAMBRACE_L, 26, 9); plate(Piece.HELM, 27, 7); plate(Piece.GAUNTLET_L, 29, 10); plate(Piece.EARS, 30, 5); plate(Piece.HORN_L, 32, 5); plate(Piece.HORN_R, 32, 5);
    }

    @Override float end() { return 54f; }

    @Override float weapon(Clock c) {
        float y = c.halfGoes ? clamp((c.off + (c.fullGoes ? 0f : early) - 34f) / 6f) : 0f;
        return c.half <= 0f ? 0f : ease(clamp(c.half / 9f)) * (1f - y * y);
    }

    @Override void turn(Clock c, Limb limb, float[] o) {
        float w = Math.max(window(c.half, 0f, 30f, 9f, 12f), Math.max(window(c.full, 0f, 38f, 9f, 12f), window(c.off, 0f, 25f, 7f, 8f))), q = c.now * 0.17f;
        o[1] = limb == Limb.HEAD ? 9f * sin(q) : 0f;
        o[0] = limb == Limb.HEAD ? -4f : limb == Limb.MAIN_ARM ? -52f + 30f * cos(q) : -58f - 30f * cos(q);
        o[2] = limb == Limb.HEAD ? 0f : limb == Limb.MAIN_ARM ? 42f + 24f * sin(q) : -38f + 26f * sin(q);
        o[3] = w;
    }

    @Override void plate(Pieces g, Piece piece, float arrived, float leaving, Matrix4f limb, Clock c) {
        float x = arrived / 7f, y = leaving / 9f, k = 0.8f + 0.2f * back(clamp(x)), heat = clamp(1.1f - x * 0.55f) * 0.75f, alpha = clamp(x * 1.6f);      // water first, then plate
        if (y > -0.6f) heat = Math.max(heat, clamp(y + 0.6f) * 0.8f);
        if (y >= 1f) return;
        M.set(limb);
        if (y > 0f) {                                                          // melts: slides down the limb and drips off
            k *= 1f - y * y;
            alpha *= 1f - y * y * y;
            M.translateLocal(0f, 7f * y * y, 0f);
        }
        g.put(piece, M, k, alpha, heat, 1f);
    }

    @Override void back(Pieces g, Clock c, boolean detail, float beat, boolean fold) {
        float w = c.full - WINGS, off = c.fullGoes ? c.off : 0f, shut = smooth(off / 10f);
        if (w > 0f && off < 14f) {                                             // the fins open slowly, like under water, and never stop drifting
            float op = ease(clamp(w / 16f)) * (1f - shut), bt = fold ? 0f : beat * 1.2f * clamp((w - 10f) / 14f);
            wings(g, lerp(-50f, fold ? 8f : 42f, op) + bt * 0.6f, lerp(74f, fold ? 62f : 18f, op), lerp(140f, fold ? 120f : 28f, op) - bt * 0.9f, 9.8f,
                    Math.min(1f, w / 5f) * (1f - clamp((off - 9f) / 5f)), (clamp(1f - w / 16f) + shut) * 0.8f);
        }
        float x = clamp((c.full - MOON) / 20f), y = clamp((off - 8f) / 14f);     // the moon rises out of the water, and sets again
        if (x <= 0f || y >= 1f) return;
        M.set(BODY.body).translate(0f, 3f + 30f * (1f - ease(x)) + 30f * y * y, 5f).rotateZ(5f * sin(c.now * 0.05f) * RAD);
        g.put(Piece.BACKDROP, M, 0.55f + 0.45f * ease(x) - 0.4f * y, clamp(x * 3f) * (1f - y * y), (1f - x) * (1f - x) * 0.7f + y * 0.7f, 1f);
    }

    // ================================================================ the water
    private interface Path { void at(float age, Vector3f out); }

    /** {@code n} blocks following each other along a path, {@code t} ticks after the first set out: thick in front, thin behind, every third with a crest of foam. */
    private void stream(DjinnSolid x, float t, int n, float gap, float life, float w, Path path) {
        if (t <= 0f || t >= life + n * gap) return;
        for (int k = 0; k < n; k++) {
            float age = t - k * gap;
            if (age < 0f || age >= life) continue;
            path.at(age, p);
            path.at(age + 0.5f, d);
            d.sub(p).mul(gap * 1.4f);
            if (d.lengthSquared() < 0.0025f) d.normalize(0.05f);
            a.set(p).sub(d);
            b.set(p).add(d);
            float thick = w * (1f - 0.72f * k / n) * (1f + 0.18f * sin(k * 1.1f + t * 0.7f)) * smooth(age / 3f) * (1f - smooth((age - life + 5f) / 5f));
            x.bar(false, DEEP, 0.82f, a, b, thick);
            x.bar(true, SHINE, 0.7f, a, b, thick * 1.25f);
            if (k % 3 == 0) {
                a.y -= thick;
                b.y -= thick;
                x.bar(false, FOAM, 0.95f, a, b, thick * 0.45f);
            }
        }
    }

    /** Two hoops of water slide over the limb where the plate hardens. */
    private void hoops(DjinnSolid x, Piece piece, float arrived, float now) {
        float x0, x1, z = 2f, lo, hi;
        switch (piece) {
            case HELM -> { x0 = -4f; x1 = 4f; z = 4f; lo = -9f; hi = 0f; }
            case CHEST -> { x0 = -4f; x1 = 4f; lo = 0f; hi = 9f; }
            case BELT -> { x0 = -4f; x1 = 4f; lo = 8f; hi = 14f; }
            case GREAVE_L, GREAVE_R -> { x0 = -2f; x1 = 2f; lo = 4f; hi = 12f; }
            case PAULDRON_R, VAMBRACE_R, GAUNTLET_R -> { x0 = -3f; x1 = 1f; lo = piece == Piece.PAULDRON_R ? -3f : piece == Piece.VAMBRACE_R ? 3f : 7.5f; hi = piece == Piece.PAULDRON_R ? 3f : piece == Piece.VAMBRACE_R ? 8.5f : 11f; }
            case PAULDRON_L, VAMBRACE_L, GAUNTLET_L -> { x0 = -1f; x1 = 3f; lo = piece == Piece.PAULDRON_L ? -3f : piece == Piece.VAMBRACE_L ? 3f : 7.5f; hi = piece == Piece.PAULDRON_L ? 3f : piece == Piece.VAMBRACE_L ? 8.5f : 11f; }
            default -> { return; }
        }
        for (int j = 0; j < 2; j++) {
            float s = (arrived + 5f - j * 1.5f) / 11f;
            if (s <= 0f || s >= 1f) continue;
            float w = j == 0 ? 0.36f : 0.5f, rx = (x1 - x0) / 2f + 1.1f, rz = z + 1.1f, alpha = Math.min(1f, Math.min(s * 5f, (1f - s) * 4f)) * 0.9f;
            int rgb = j == 0 ? FOAM : DEEP;
            M.set(BODY.of(piece)).translate((x0 + x1) / 2f, lerp(hi, lo, smooth(s)), 0f).rotateY(8f * sin(now) * RAD).scale(1.25f - 0.2f * smooth(s));
            x.box(false, rgb, alpha, M, -rx - w, -w, -rz - w, rx + w, w, -rz + w);
            x.box(false, rgb, alpha, M, -rx - w, -w, rz - w, rx + w, w, rz + w);
            x.box(false, rgb, alpha, M, -rx - w, -w, -rz + w, -rx + w, w, rz - w);
            x.box(false, rgb, alpha, M, rx - w, -w, -rz + w, rx + w, w, rz - w);
        }
    }

    /** Drops thrown off the streams, falling back with weight. */
    private void drops(DjinnSolid x, float t, float from, float to, int n, int seed) {
        if (t < from || t > to + 18f) return;
        for (int i = 0; i < n; i++) {
            int s = seed + i * 7;
            float age = t - lerp(from, to, noise(s) * 0.5f + 0.5f);
            if (age < 0f || age >= 18f) continue;
            float th = 3.14f * noise(s + 1), y = 4f + 12f * noise(s + 2) + (-0.65f + 0.45f * noise(s + 3)) * age + 0.07f * age * age;
            M.translation(cos(th) * 10f + cos(th + 0.9f) * 0.7f * age, Math.min(y, 23.4f), sin(th) * 10f + sin(th + 0.9f) * 0.7f * age).rotateY(age * 14f * RAD);
            x.cube(false, i % 3 == 0 ? DEEP : FOAM, 0.95f, M, (0.41f + 0.19f * noise(s + 4)) * (1f - clamp((age - 8f) / 10f)));
        }
    }

    @Override void element(DjinnSolid x, Clock c, boolean own) {
        Vector3f tip = BODY.tip;
        Matrix4f arm = BODY.mainRight ? BODY.armR : BODY.armL;
        float side = BODY.mainRight ? 1f : -1f;
        stream(x, c.half - 4f, 26, 0.55f, 30f, 1.05f, (age, o) -> {              // from the trident's tip, round the arm to the shoulder
            float th = age * 0.62f, k = smooth(age / 11f);
            arm.transformPosition((-1f + 4.6f * cos(th)) * side, 11f - 13f * clamp((age - 10f) / 18f), 4.6f * sin(th), o);
            o.set(lerp(tip.x, o.x, k), lerp(tip.y, o.y, k), lerp(tip.z, o.z, k));
        });
        for (int h = 0; h < 2; h++) {
            float half = h * (float) Math.PI;
            int hh = h;
            stream(x, c.full - BEND - h * 1.5f, 44, 0.5f, 40f, 1.55f, (age, o) -> {      // two streams climb the body and close over the head
                float th = age * 0.27f + half, r = 12.5f - 3.5f * smooth(age / 30f) + 1.2f * sin(age * 0.5f + hh);
                o.set(cos(th) * r, 23f - 36f * smooth(age / 36f), sin(th) * r);
            });
            if (c.halfGoes) stream(x, c.off - 1f - h * 2f, 30, 0.3f, 26f, 1.2f, (age, o) -> {      // dismissed, they run down, round, and up into the trident
                float th = -(age * 0.3f + half), k = smooth((age - 12f) / 14f);
                o.set(lerp(cos(th) * 10f, tip.x, k), lerp(-8f + 28f * smooth(age / 16f), tip.y + 6f, k), lerp(sin(th) * 10f, tip.z, k));
            });
        }
        for (Piece piece : on.keySet()) {
            if (own && BODY.of(piece) != BODY.armR && BODY.of(piece) != BODY.armL) continue;
            hoops(x, piece, arrived(key(piece, BODY.mainRight), c), c.now);
        }
        for (int i = 0; i < RIPPLES.length; i++) {                             // ripples on the ground
            float t = (RIPPLES[i][0] == 0 ? c.half : RIPPLES[i][0] == 1 ? c.full : c.off) - RIPPLES[i][1];
            if (t <= 0f || t >= 22f) continue;
            float k = 0.3f + 2.1f * ease(t / 22f);
            x.ring(false, i % 2 == 0 ? DEEP : FOAM, 1f - t / 22f, 23.5f, 10f * k, 0.32f * k, 28, 0f);
        }
        float wave = (c.full - BEND - 36f) / 18f;                              // the armour is whole: the tide falls outward, a low blocky wave
        if (wave > 0f && wave < 1f) {
            float r = 1.3f + 2.2f * ease(wave), alpha = Math.min(0.75f, (1f - wave) * 1.1f), high = Math.max(0.01f, 0.75f * sin((float) Math.PI * wave));
            for (int i = 0; i < 22; i++) {
                float top = -4f - 1.6f * (i % 3);
                M.translation(0f, 24f, 0f).scale(r, r * high, r).rotateY(i * 6.2832f / 22f).translate(0f, 0f, 10f).rotateX(24f * RAD);
                x.box(false, DEEP, alpha, M, -1.3f, top, -0.45f, 1.3f, 0f, 0.45f);
                x.box(false, FOAM, alpha, M, -1.3f, top - 0.5f, -0.6f, 1.3f, top + 0.3f, 0.6f);
            }
        }
        drops(x, c.full, BEND, BEND + 40f, 46, 9000);
        drops(x, c.off, 6f, 30f, 24, 9500);
    }
}
