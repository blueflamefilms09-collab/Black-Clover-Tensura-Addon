package com.newuniverse.nusmp.client.relics.djinn;

import com.newuniverse.nusmp.client.relics.djinn.DjinnMeshes.Piece;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * Vinea, water (tools/blender/djinn/act_vinea.py): both arms draw slow circles and the player water-bends the armour on. A stream winds down the arm, two climb the body from the ground, every limb is
 * wrapped in hoops of water that harden into plate, a crescent moon rises behind the back and the tide falls outward. Dismissed, it all melts back into the trident. She has no wings: she swims through the
 * air on finned feet.
 */
final class DjinnActVinea extends DjinnAct {
    private static final float BEND = 4f, MOON = 18f, ARMS = 44f;
    private static final int DEEP = 0x1C6AD6, FOAM = 0x9ADCFF;
    /** When a ripple starts, and on which clock: 0 the Half Equip, 1 the Full Equip, 2 the dismissal. */
    private static final float[][] RIPPLES = {{0, 2}, {0, 12}, {1, 2}, {1, 10}, {1, 18}, {1, 26}, {2, 12}, {2, 20}, {2, 32}};
    private final Vector3f a = new Vector3f(), d = new Vector3f(), p = new Vector3f(), tip = new Vector3f(), was = new Vector3f();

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
        float off = c.fullGoes ? c.off : 0f;
        for (int l = 0; l < 2; l++) {                                          // the fins: laid forward like a diver's on the ground, stretched out behind the feet when she swims, whipping after the legs
            float side = l == 0 ? 1f : -1f, on = arrived(key(l == 0 ? Piece.GREAVE_L : Piece.GREAVE_R, BODY.mainRight), c) / 7f, y = clamp(off / 9f);
            if (on <= 0f || y >= 1f) continue;
            float whip = BODY.swim * (14f + 16f * BODY.pace) * sin(BODY.stroke * 2f - 1.1f) * -side;
            M.set(l == 0 ? BODY.legL : BODY.legR).translate(0f, 11.5f, -1.6f + 1.6f * BODY.swim).rotateY(-side * 9f * RAD).rotateX((80f * BODY.swim + whip) * RAD);
            g.put(Piece.FIN, M, (0.62f + 0.4f * BODY.swim) * back(clamp(on)) * (1f - y * y), 1f - y * y, clamp(1f - on * 0.5f) * 0.7f + y * 0.7f, 1f);
        }
        float x = clamp((c.full - MOON) / 20f), y = clamp((off - 8f) / 14f);     // the moon rises out of the water, and sets again
        if (x <= 0f || y >= 1f) return;
        M.set(BODY.body).translate(0f, 3f + 30f * (1f - ease(x)) + 30f * y * y, 5f).rotateZ(5f * sin(c.now * 0.05f) * RAD);
        g.put(Piece.BACKDROP, M, 0.55f + 0.45f * ease(x) - 0.4f * y, clamp(x * 3f) * (1f - y * y), (1f - x) * (1f - x) * 0.7f + y * 0.7f, 1f);
    }

    // ================================================================ the water
    private interface Path { void at(float age, Vector3f out); }

    /** One smooth stream along a path, {@code t} ticks after its head set out, {@code n} slices long: a round head, a full body, a thin tail. */
    private void stream(DjinnSolid x, float t, int n, float gap, float life, float w, Path path) {
        if (t <= 0f || t >= life + n * gap) return;
        x.cut();
        int step = x.detail < 0.6f ? 3 : 2;
        for (int k = 0; k <= n; k = k == 0 ? 1 : k + step) {
            float age = t - k * gap;
            if (age < 0f) break;
            if (age >= life) continue;
            path.at(age, p);
            path.at(age + 0.4f, d);
            d.sub(p).negate();                                                  // the slices are laid from the head back
            if (d.lengthSquared() < 1e-6f) d.set(0f, 1f, 0f);
            float head = Math.min(1f, (k + 0.15f) / 2.5f), tail = 1f - k / (float) n;
            float thick = w * 1.15f * (float) Math.sqrt(head) * (0.12f + 0.88f * smooth(tail * 1.4f)) * smooth(age / 3f) * (1f - smooth((age - life + 5f) / 5f));
            x.water(p, d, Math.max(0.02f, thick), 0.95f, k * 0.55f + t * 0.9f, k < 2 ? 0.7f : 0f);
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
        if (x.light()) return;                                                  // their glint is too small to see
        for (int j = 0, bands = ofHalf(piece) ? 2 : 1; j < bands; j++) {
            float s = (arrived + 5f - j * 1.5f) / 11f;
            if (s <= 0f || s >= 1f) continue;
            float w = j == 0 ? 0.36f : 0.5f, rx = (x1 - x0) / 2f + 1.1f, rz = z + 1.1f, alpha = Math.min(1f, Math.min(s * 5f, (1f - s) * 4f)) * 0.9f;
            M.set(BODY.of(piece)).translate((x0 + x1) / 2f, lerp(hi, lo, smooth(s)), 0f).rotateY(8f * sin(now) * RAD).scale(1.25f - 0.2f * smooth(s));
            x.cut();
            for (int i = 0, turns = x.count(11); i <= turns; i++) {            // a round band of water, swaying as it slides
                float th = i * 6.2832f / turns, sway = 0.6f * sin(th * 3f + now * 0.5f + j);
                M.transformPosition(cos(th) * rx * 1.22f, sway, sin(th) * rz * 1.22f, p);
                M.transformDirection(-sin(th) * rx, 0f, cos(th) * rz, d);
                x.water(p, d, w * 1.3f, alpha, th * 2f - now * 0.7f, j == 0 ? 0.35f : 0f);
            }
        }
    }

    /** Drops thrown off the streams, falling back with weight. */
    private void drops(DjinnSolid x, float t, float from, float to, int n, int seed) {
        if (t < from || t > to + 18f || x.light()) return;
        for (int i = 0, all = x.count(n); i < all; i++) {
            int s = seed + i * 7;
            float age = t - lerp(from, to, noise(s) * 0.5f + 0.5f);
            if (age < 0f || age >= 18f) continue;
            float th = 3.14f * noise(s + 1), y = 4f + 12f * noise(s + 2) + (-0.65f + 0.45f * noise(s + 3)) * age + 0.07f * age * age;
            if (y > 23.4f) continue;
            float r = (0.46f + 0.2f * noise(s + 4)) * (1f - clamp((age - 8f) / 10f));
            d.set(cos(th + 0.9f) * 0.7f, -0.65f + 0.45f * noise(s + 3) + 0.14f * age, sin(th + 0.9f) * 0.7f).normalize();
            a.set(cos(th) * 10f + cos(th + 0.9f) * 0.7f * age, y, sin(th) * 10f + sin(th + 0.9f) * 0.7f * age);
            x.cut();
            for (int j = 0; j < 3; j++) x.water(p.set(a).fma((j - 1.2f) * r * 1.6f, d), d, j == 1 ? r : 0.02f, 0.95f, i, 0.3f);      // a drop, drawn out along its fall
        }
    }

    @Override boolean swims() { return true; }

    /** Worn: two arms of water sway behind the shoulders and lash out with every blow, drops fall, and swimming leaves a wake behind each foot. */
    @Override void worn(DjinnSolid x, Clock c, boolean own) {
        float grown = smooth((c.full - ARMS) / 16f) * (c.fullGoes ? 1f - smooth(c.off / 10f) : 1f);
        if (grown > 0.02f && (!own || BODY.lash > 0f)) for (int side = 1; side >= -1; side -= 2) waterArm(x, c.now, side, grown, own);
        if (own || c.half < 40f) return;
        drops(x, c.now % 60f, 0f, 42f, c.full > ARMS ? 12 : 5, 30000 + 911 * (int) (c.now / 60f));
        float wake = BODY.swim * BODY.pace;
        if (wake < 0.05f) return;
        for (int side = 1; side >= -1; side -= 2) {
            x.cut();
            for (int k = 0, n = x.count(18); k <= n; k++) {                    // a cork-screw of water, wide and thin at its end
                float u = k / (float) n, th = u * 9f - c.now * 0.75f + side, r = 0.6f + 3.4f * u;
                a.set(cos(th) * r, 21f + 34f * u * wake, sin(th) * r);
                (side > 0 ? BODY.legL : BODY.legR).transformPosition(a, p);
                d.set(-sin(th) * r * 9f, 34f * wake, cos(th) * r * 9f);
                x.water(p, d, 1.3f * wake * (1f - u) * (0.25f + 0.75f * smooth(u * 6f)), 0.85f, u * 14f - c.now * 0.9f, 0.55f * u);
            }
        }
    }

    /** One arm of water from behind a shoulder: it rises, bends outward and curls; in a blow it whips forward past the player, its tip last. */
    private void waterArm(DjinnSolid x, float now, float side, float size, boolean own) {
        int n = x.count(16);
        x.cut();
        if (own) a.set(side * 17f, 17f, -2f); else a.set(side * 2.6f, 4f, 3.2f);
        float blow = BODY.lash - (side > 0f ? 0f : 0.1f);
        for (int k = 0; k <= n; k++) {
            float u = k / (float) n, th = 0.75f + 2.5f * u * u * u + 0.38f * sin(now * 0.075f + u * 3.4f + side) + 0.5f * u;
            d.set(side * sin(th), -cos(th), 0.3f + 0.35f * sin(now * 0.05f + u * 2.4f)).mul(own ? 0f : 34f * size / n);
            if (k > 0) a.add(d);
            float hit = blow <= 0f ? 0f : sin((float) Math.PI * clamp(blow * 1.35f - u * 0.35f));
            tip.set(side * (own ? 15f - 13f * u : 11f * sin(u * 3.14f)), (own ? 9f - 8f * u : 5f) + 5f * sin(u * 7f - blow * 9f) * (1f - hit * 0.6f), -4f - 44f * u);
            p.set(a).lerp(tip, hit);
            BODY.body.transformPosition(p);
            if (k == 0) d.set(side * 0.7f, -0.7f, 0.3f); else d.set(p).sub(was);
            if (d.lengthSquared() < 1e-5f) d.set(0f, -1f, 0f);
            was.set(p);
            x.water(p, d, Math.max(0.03f, (own ? 0.8f : 1f) * size * (2.1f - 1.95f * (float) Math.pow(u, 0.8f))), 0.94f, u * 11f - now * 0.55f, Math.max(k == n ? 0.8f : 0f, hit * u));
        }
    }

    @Override void element(DjinnSolid x, Clock c, boolean own) {
        Vector3f tip = BODY.tip;
        Matrix4f arm = BODY.mainRight ? BODY.armR : BODY.armL;
        float side = BODY.mainRight ? 1f : -1f, wide = own ? 1.8f : 1f, thin = own ? 0.6f : 1f;      // from the own eyes the water keeps its distance
        stream(x, c.half - 4f, 26, 0.55f, 30f, 1.05f * thin, (age, o) -> {              // from the trident's tip, round the arm to the shoulder
            float th = age * 0.62f, k = smooth(age / 11f);
            arm.transformPosition((-1f + 4.6f * cos(th)) * side, 11f - 13f * clamp((age - 10f) / 18f), 4.6f * sin(th), o);
            o.set(lerp(tip.x, o.x, k), lerp(tip.y, o.y, k), lerp(tip.z, o.z, k));
        });
        for (int h = 0; h < 2; h++) {
            float half = h * (float) Math.PI;
            int hh = h;
            stream(x, c.full - BEND - h * 1.5f, 44, 0.5f, 40f, 1.55f * thin, (age, o) -> {      // two streams climb the body and close over the head
                float th = age * 0.27f + half, r = (12.5f - 3.5f * smooth(age / 30f) + 1.2f * sin(age * 0.5f + hh)) * wide;
                o.set(cos(th) * r, 23f - 36f * smooth(age / 36f), sin(th) * r);
            });
            if (c.halfGoes) stream(x, c.off - 1f - h * 2f, 30, 0.3f, 26f, 1.2f * thin, (age, o) -> {      // dismissed, they run down, round, and up into the trident
                float th = -(age * 0.3f + half), k = smooth((age - 12f) / 14f);
                o.set(lerp(cos(th) * 10f * wide, tip.x, k), lerp(-8f + 28f * smooth(age / 16f), tip.y + 6f, k), lerp(sin(th) * 10f * wide, tip.z, k));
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
            x.ring(true, i % 2 == 0 ? DEEP : FOAM, (1f - t / 22f) * 0.8f, 23.4f, 10f * k, 0.4f * k, x.count(36), 0f);
        }
        float tide = Math.max(window(c.full, 2f, 44f, 8f, 14f), window(c.off, 4f, 34f, 8f, 12f));
        x.pool(DEEP, tide * 0.55f, 23.3f, 46f);                                // the water's own light on the ground
        float wave = (c.full - BEND - 36f) / 18f;                              // the armour is whole: the tide falls outward, a low wave that curls over and breaks
        if (wave > 0f && wave < 1f) {
            float r = 13f + 24f * ease(wave), alpha = Math.min(0.95f, (1f - wave) * 2.4f), high = 11f * sin((float) Math.PI * Math.min(1f, wave * 0.8f + 0.2f)), over = 0.3f + 0.7f * wave;
            int turns = Math.min(48, x.count(22));
            x.cut();
            for (int k = 0; k <= 6; k++) {                                     // from the foot up the face to the lip
                float q = k / 6f, bend = q * (1.2f + 1.5f * over), out = q * q * high * 0.75f * over;
                for (int i = 0; i <= turns; i++) {
                    float th = (i % turns) * 6.2832f / turns, h = high * (1f + 0.22f * sin(th * 5f + c.now * 0.2f) + 0.14f * sin(th * 11f - c.now * 0.33f)), cs = cos(th), sn = sin(th);
                    x.sheet(cs * (r + out), 23.7f - h * sin(bend), sn * (r + out), cs * cos(bend), -0.35f - 0.5f * q, sn * cos(bend), alpha, th * 9f + q * 5f - c.now * 0.5f, k < 5 ? 0.1f * q : 0.85f);
                }
                x.endRow();
            }
        }
        drops(x, c.full, BEND, BEND + 40f, 14, 9000);
        drops(x, c.off, 6f, 30f, 24, 9500);
    }

    // ================================================================ Vinea Zalg: The Drowning Sea
    @Override float grandScale() { return 2.4f; }

    /** A ring of standing water round the caster, {@code high} at its crest, leaning outward by {@code over} (0 upright, 1 breaking). */
    private void wall(DjinnSolid x, float r, float high, float over, float alpha, float t, int sides) {
        if (alpha <= 0.02f || high <= 0.2f) return;
        int turns = Math.min(46, x.count(sides));
        x.cut();
        for (int k = 0; k <= 6; k++) {
            float q = k / 6f, bend = q * (1.15f + 1.5f * over), out = q * q * high * 0.8f * over;
            for (int i = 0; i <= turns; i++) {
                float th = (i % turns) * 6.2832f / turns, h = high * (1f + 0.16f * sin(th * 5f + t * 0.12f) + 0.1f * sin(th * 11f - t * 0.2f)), cs = cos(th), sn = sin(th);
                x.sheet(cs * (r + out), 24f - h * sin(bend), sn * (r + out), cs * cos(bend), -0.35f - 0.5f * q, sn * cos(bend), alpha, th * 7f + q * 6f - t * 0.45f, k < 5 ? 0.08f * q : 0.95f);
            }
            x.endRow();
        }
    }

    @Override void grand(DjinnSolid x, float b, int seed) {
        float t = b + CHARGE;
        // the sea comes up out of the ground: rings run inward, and a wall of water rises round the caster
        x.seal(DEEP, 0xD8F6FF, window(t, 2f, CHARGE - 5f, 10f, 5f), 92f, t * 0.01f, ease(clamp(t / 26f)));
        x.pool(DEEP, window(t, 6f, CHARGE + 26f, 20f, 16f) * 0.6f, 23.3f, 100f);
        float rise = ease(clamp((t - 14f) / 42f)), gone = b / 34f;
        if (b < 0f) surge(x, 24f - 5f * smooth((b + 10f) / 10f), 44f * rise * (1f + 0.25f * smooth((b + 10f) / 10f)), 0.15f, 0.72f * Math.min(1f, (t - 14f) / 8f), t, 22);
        else if (gone < 1f) {                                                  // the strike: two seas, one behind the other, roll out to the edge
            surge(x, 20f + 76f * ease(gone), 58f * (1f - gone * 0.5f) * (1f - smooth((gone - 0.72f) / 0.28f)), 0.35f + 0.65f * smooth(gone * 1.6f), Math.min(0.94f, (1f - gone) * 4f), t, 32);
            float late = clamp((b - 7f) / 30f);
            if (late > 0f && late < 1f) surge(x, 10f + 56f * ease(late), 30f * smooth(late * 6f) * (1f - smooth((late - 0.6f) / 0.4f)), 0.5f, Math.min(0.9f, (1f - late) * 4f), t + 40f, 20);
        }
        for (int h = 0; h < 2; h++) serpent(x, t - 14f - h * 4f, h * 3.1416f, window(t, 14f + h * 4f, CHARGE + 6f, 6f, 6f), smooth((b + 3f) / 9f));      // two sea dragons wind up round it and dive with the strike
        if (b > 0f && b < 30f) {                                               // foam runs behind the wave, and spray hangs over it
            float r = 15f + 82f * ease(gone);
            for (int i = 0; i < 3; i++) x.hoop(FOAM, (1f - b / 30f) * 0.8f, 0f, 23f, 0f, Math.max(4f, r - 9f - i * 11f), 4f, 28);
        }
        for (int i = 0, all = x.count(30); i < all; i++) {
            float th = i * 2.4f, age = b - 2f - i * 16f / all, r0 = 18f + 60f * ease(clamp((b - age) / 34f));
            if (age <= 0f || age >= 22f) continue;
            float y = 24f - 40f - 1.4f * age + 0.16f * age * age;
            if (y < 23f) x.mote(cos(th) * (r0 + 1.6f * age), y, sin(th) * (r0 + 1.6f * age), 0.9f * (1f - age / 22f), FOAM, 0.9f);
        }
        for (int i = 0, all = x.count(20); i < all && b < 0f; i++) {           // drops are lifted off the ground towards the wall
            float q = (t / 24f + i / (float) all) % 1f, th = i * 2.4f;
            x.mote(cos(th) * (60f - 42f * q), 23f - 34f * q * q, sin(th) * (60f - 42f * q), 0.6f * sin(q * 3.14f) * rise, FOAM, 0.9f);
        }
    }

    private static final int[] SEA = {0x1240A8, 0x1C64D2, 0x3C98EE};

    /** A wall of the sea made of blocks: dark at its foot, light at its crest, foam that curls over by {@code over} and runs down its face. About 15 quads a column. */
    private static void surge(DjinnSolid x, float r, float high, float over, float alpha, float t, int n) {
        if (alpha <= 0.02f || high <= 0.5f || x.light()) return;
        n = x.count(n);
        for (int i = 0; i < n; i++) {
            float th = i * 6.2832f / n, half = r * 3.1416f / n * 1.04f, h = high * (0.82f + 0.13f * sin(t * 0.22f + i * 0.8f) + 0.13f * noise(i + 400)), low = 0f;
            for (int k = 0; k < 3; k++) {
                float top = h * (k == 0 ? 0.42f : k == 1 ? 0.76f : 1f), lean = over * k * k * 3.2f;
                M.translation(cos(th) * (r + lean), 24f - (low + top) / 2f, sin(th) * (r + lean)).rotateY(-th);
                x.block(SEA[(k + (noise(i * 3 + k) > 0.55f ? 1 : 0)) % 3 == 0 && k > 0 ? 2 : k], alpha, M, 4.5f - k * 0.5f, (top - low) / 2f, half);
                low = top;
            }
            float out = r + over * (16f + 4f * noise(i + 60));
            M.translation(cos(th) * out, 24f - h - 1.2f + over * 2f, sin(th) * out).rotateY(-th);
            x.block(0xF2FCFF, alpha, M, 5f, 2.1f, half * 0.96f);
            M.translate(5.6f, 3.4f + 1.6f * sin(t * 0.4f + i * 1.7f), 0f);
            if (over > 0.2f) x.block(0xCDEFFF, alpha, M, 1.6f, 3.2f * over, half * 0.7f);
            if (i % 2 == 0) {                                                  // foam that slides down its face
                float q = (t * 0.03f + 0.5f * noise(i + 90) + 0.5f) % 1f;
                M.translation(cos(th) * (r + 5f), 24f - h * (0.8f - 0.7f * q), sin(th) * (r + 5f)).rotateY(-th);
                x.block(0xBFE8FF, alpha * (1f - q), M, 0.6f, h * 0.09f, half * 0.35f);
            }
        }
    }

    /** A sea dragon of blocks: jaws, horns, a mane of foam, and a body that thins out behind it. About 85 quads. */
    private void serpent(DjinnSolid x, float s, float half, float alpha, float dive) {
        if (alpha <= 0.02f || s <= 0f || x.light()) return;
        int n = x.count(20);
        for (int k = 0; k <= n; k++) {
            swim(s - k * 1.15f * 20f / n, half, dive, p);
            if (k > 0 && p.y < 26f) {
                float w = 4.6f * (1f - 0.75f * k / n);
                x.link(k % 3 == 0 ? 0x2F86E6 : 0x1B5CC8, alpha, p, was, w, w);
                if (k % 2 == 1) { M.translation(p).translate(0f, -w * 1.3f, 0f).rotateY(k); x.block(0xDDF6FF, alpha, M, w * 0.35f, w * 0.6f, w * 0.35f); }
            }
            was.set(p);
        }
        swim(s, half, dive, p);
        swim(s + 1.5f, half, dive, d);
        d.sub(p).normalize();
        M.translation(p).rotateY((float) Math.atan2(d.x, d.z)).rotateX(-(float) Math.asin(clamp((d.y + 1f) / 2f) * 2f - 1f));      // its nose is +z
        x.block(0x2F86E6, alpha, M2.set(M).translate(0f, 0f, 3f), 5.4f, 4.6f, 6f);
        x.block(0x3C98EE, alpha, M2.set(M).translate(0f, -1f, 12f), 3.6f, 2f, 5f);
        x.block(0x1B5CC8, alpha, M2.set(M).translate(0f, 3.4f, 10f).rotateX(-0.35f), 3f, 1.2f, 5f);
        for (int side = -1; side <= 1; side += 2) {
            x.block(0xFFF2A8, alpha, M2.set(M).translate(side * 5f, -2f, 6f), 0.9f, 1.1f, 1.4f);
            x.block(0xF2FCFF, alpha, M2.set(M).translate(side * 3.4f, -7f, -3f).rotateX(0.7f), 0.9f, 4.6f, 0.9f);
            x.block(0xBFE8FF, alpha, M2.set(M).translate(side * 6.6f, 0f, -3f).rotateY(side * 0.5f), 0.7f, 3.8f, 4f);
        }
    }

    private static void swim(float age, float half, float dive, Vector3f out) {
        float a = Math.max(0f, age), th = a * 0.13f + half, r = 38f - 8f * smooth(a / 40f) + 46f * dive, up = 66f * smooth(a / 44f);
        out.set(cos(th) * r, 26f - up * (1f - dive * dive) - 3f * sin(a * 0.3f), sin(th) * r);
    }
}
