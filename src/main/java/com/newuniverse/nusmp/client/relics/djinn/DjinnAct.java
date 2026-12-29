package com.newuniverse.nusmp.client.relics.djinn;

import com.mojang.blaze3d.vertex.PoseStack;
import com.newuniverse.nusmp.client.relics.djinn.DjinnClientState.Snap;
import com.newuniverse.nusmp.client.relics.djinn.DjinnMeshes.Piece;
import com.newuniverse.nusmp.relics.djinn.Djinn;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.EnumMap;
import java.util.Map;

/**
 * Why: every Djinn's equip acts out its own element instead of one shared fly-in (the owner's rule). One subclass per Djinn holds the approved film of {@code tools/blender/djinn/act_<id>.py}: when each
 * plate arrives and leaves, how the arms move, what the element does. All numbers are game ticks and model pixels (y down, -z the front), the same as in the film, so the two can be compared line by line.
 *
 * <p>Used only while a remade armour ({@link DjinnLook#remade}) is the set being drawn; everything else keeps {@link DjinnArmorLayer}'s shared assembling. Render thread only (the scratch objects are shared).
 */
abstract class DjinnAct {
    private static final Map<Djinn, DjinnAct> ACTS = new EnumMap<>(Map.of(Djinn.BAAL, new DjinnActBaal(), Djinn.VINEA, new DjinnActVinea(),
            Djinn.AMON, new DjinnActAmon(), Djinn.FOCALOR, new DjinnActFocalor(), Djinn.ZAGAN, new DjinnActZagan(), Djinn.ZEPAR, new DjinnActZepar()));

    static DjinnAct of(Djinn d) { return ACTS.get(d); }

    /** The act this state is played with, or null: a Dark Djinn, the classic look and a Djinn without an act keep the shared assembling. */
    static DjinnAct of(Snap s) {
        DjinnAct a = s.djinn() == null || s.dark() ? null : ACTS.get(s.djinn());
        return a != null && DjinnLook.remade(DjinnMeshes.setOf(s.djinn(), false)) ? a : null;
    }

    // ================================================================ the clock
    /** Ticks since each step began: hugely negative = it has not happened, hugely positive = long done. */
    static final class Clock {
        static final float NEVER = -1e5f, DONE = 1e5f;
        float now, half, full, off;
        boolean halfGoes, fullGoes;

        /** {@code t}: ticks since the phase changed; {@code now}: a running clock for what never stops moving. */
        Clock set(int phase, int prev, float t, float now) {
            this.now = now;
            half = phase >= 2 ? (prev >= 2 ? DONE : t) : prev >= 2 ? DONE : NEVER;
            full = phase >= 3 ? (prev >= 3 ? DONE : t) : prev >= 3 ? DONE : NEVER;
            halfGoes = phase < 2 && prev >= 2;
            fullGoes = phase < 3 && prev >= 3;
            off = halfGoes || fullGoes ? t : NEVER;
            return this;
        }

        Clock set(Snap s, long gt, float partial) { return set(s.phase(), s.prev(), Math.max(0f, gt - s.since() + partial), gt % 24000L + partial); }
    }

    static final Clock CLOCK = new Clock();

    // ================================================================ the timetable
    private static final Piece[] WORN = {Piece.CREST, Piece.HELM, Piece.HORN_L, Piece.HORN_R, Piece.EARS, Piece.CHEST, Piece.BELT, Piece.PAULDRON_R, Piece.VAMBRACE_R, Piece.GAUNTLET_R,
            Piece.PAULDRON_L, Piece.VAMBRACE_L, Piece.GAUNTLET_L, Piece.GREAVE_R, Piece.GREAVE_L};
    /** Written for a right-handed player: the tick a plate arrives after its step began, and the tick it leaves after the dismissal. A left-handed one swaps the sides. */
    final EnumMap<Piece, Float> on = new EnumMap<>(Piece.class), go = new EnumMap<>(Piece.class);
    /** How much sooner the Half Equip's own plates and the weapon leave when there is no Full Equip to undress first. */
    float early;

    final void plate(Piece p, float arrives, float leaves) { on.put(p, arrives); go.put(p, leaves); }

    static boolean ofHalf(Piece key) { return key == Piece.CREST || key == Piece.PAULDRON_R || key == Piece.VAMBRACE_R || key == Piece.GAUNTLET_R; }

    /** The plate a left-handed player's plate is timed like. */
    static Piece key(Piece p, boolean mainRight) {
        if (mainRight) return p;
        return switch (p) {
            case PAULDRON_L -> Piece.PAULDRON_R;
            case PAULDRON_R -> Piece.PAULDRON_L;
            case VAMBRACE_L -> Piece.VAMBRACE_R;
            case VAMBRACE_R -> Piece.VAMBRACE_L;
            case GAUNTLET_L -> Piece.GAUNTLET_R;
            case GAUNTLET_R -> Piece.GAUNTLET_L;
            default -> p;
        };
    }

    /** Ticks since the plate arrived (negative: not yet). */
    final float arrived(Piece key, Clock c) { return (ofHalf(key) ? c.half : c.full) - on.get(key); }

    /** Ticks since the plate began to leave (negative: it stays). */
    final float leaving(Piece key, Clock c) {
        if (ofHalf(key)) return c.halfGoes ? c.off - Math.max(0f, go.get(key) - (c.fullGoes ? 0f : early)) : Clock.NEVER;
        return c.fullGoes ? c.off - go.get(key) : Clock.NEVER;
    }

    /** Ticks of the longest part of the dismissal: nothing at all is drawn after it. */
    abstract float end();

    /** The held weapon's size in the hand, 0 to 1. */
    abstract float weapon(Clock c);

    /** True while a dismissed weapon is still to be shown though the hand already holds the player's own item again. */
    final boolean ghostWeapon(Clock c) { return c.halfGoes && weapon(c) > 0.02f; }

    /** One arm's or the head's turn in degrees and how strongly it replaces the player's own: {@code out} = x, y, z, weight. */
    abstract void turn(Clock c, Limb limb, float[] out);

    enum Limb { MAIN_ARM, OFF_ARM, HEAD }

    // ================================================================ the body
    /** The model's limbs as matrices in model pixels. */
    static final class Body {
        final Matrix4f head = new Matrix4f(), body = new Matrix4f(), armR = new Matrix4f(), armL = new Matrix4f(), legR = new Matrix4f(), legL = new Matrix4f();
        boolean mainRight;
        final Vector3f fist = new Vector3f(), tip = new Vector3f();
        /** How far it has gone over into swimming through the air (0 to 1), how fast it goes (0 to 1), the clock of its strokes, and the running blow (0: none, up to 1: over). */
        float swim, pace, stroke, lash;

        void from(PlayerModel<?> m, boolean mainRight) {
            limb(head, m.head);
            limb(body, m.body);
            limb(armR, m.rightArm);
            limb(armL, m.leftArm);
            limb(legR, m.rightLeg);
            limb(legL, m.leftLeg);
            hands(mainRight);
        }

        /** A body nobody posed (the player's own, in first person): only the act moves it. */
        void plain(DjinnAct a, Clock c, boolean mainRight) {
            head.identity();
            body.identity();
            legR.translation(-1.9f, 12f, 0f);
            legL.translation(1.9f, 12f, 0f);
            for (int i = 0; i < 2; i++) {
                boolean right = i == 0;
                float[] v = V;
                a.turn(c, right == mainRight ? Limb.MAIN_ARM : Limb.OFF_ARM, v);
                float side = mainRight ? 1f : -1f, w = v[3] * RAD;
                (right ? armR : armL).translation(right ? -5f : 5f, 2f, 0f).rotateZYX(v[2] * w * side, v[1] * w * side, v[0] * w);
            }
            hands(mainRight);
        }

        private void hands(boolean right) {
            mainRight = right;
            Matrix4f arm = right ? armR : armL;
            arm.transformPosition(right ? -1f : 1f, 10.5f, -1f, fist);
            arm.transformPosition(right ? -1f : 1f, 10.5f + BLADE * 0.17f, -1f - BLADE * 0.98f, tip);
        }

        private static void limb(Matrix4f m, ModelPart p) { m.translation(p.x, p.y, p.z).rotateZYX(p.zRot, p.yRot, p.xRot); }

        Matrix4f of(Piece p) {
            return switch (p) {
                case CREST, HELM, HORN_L, HORN_R, EARS -> head;
                case PAULDRON_R, VAMBRACE_R, GAUNTLET_R -> armR;
                case PAULDRON_L, VAMBRACE_L, GAUNTLET_L -> armL;
                case GREAVE_R -> legR;
                case GREAVE_L -> legL;
                default -> body;
            };
        }
    }

    /** From the fist to the tip of a Djinn weapon in the hand, in model pixels (a held item points out of the fist, along the arm's -z). */
    private static final float BLADE = 38f;
    static final float RAD = (float) Math.PI / 180f;
    private static final float[] V = new float[4];
    static final Body BODY = new Body();
    static final Matrix4f M = new Matrix4f(), M2 = new Matrix4f();

    /** Turns the arms and the head of a posed player model while the act runs (after every other animation, before the sleeves are copied). */
    final void pose(PlayerModel<?> m, Clock c, boolean mainRight) {
        float side = mainRight ? 1f : -1f;
        turn(c, Limb.MAIN_ARM, V);
        arm(mainRight ? m.rightArm : m.leftArm, side);
        turn(c, Limb.OFF_ARM, V);
        arm(mainRight ? m.leftArm : m.rightArm, side);
        turn(c, Limb.HEAD, V);
        m.head.xRot += V[0] * RAD * V[3];
        m.head.yRot += V[1] * RAD * V[3] * side;
        m.rightSleeve.copyFrom(m.rightArm);
        m.leftSleeve.copyFrom(m.leftArm);
        m.hat.copyFrom(m.head);
    }

    private static void arm(ModelPart p, float side) {
        float w = V[3];
        if (w <= 0f) return;
        p.xRot += (V[0] * RAD - p.xRot) * w;
        p.yRot += (V[1] * RAD * side - p.yRot) * w;
        p.zRot += (V[2] * RAD * side - p.zRot) * w;
    }

    // ================================================================ drawing
    /** Where the pieces go: the layer's pose scaled to model pixels, and which of them a boss look already wears. */
    static class Pieces {
        PoseStack pose;
        MultiBufferSource buffers;
        Djinn d;
        int light, hide, heatRgb;
        boolean dark;
        float glow;

        void put(Piece p, Matrix4f m, float k, float alpha, float heat, float glowK) {
            if (k <= 0.01f || alpha <= 0.02f || DjinnMeshes.get(d, p, dark).isEmpty()) return;
            if ((hide & (1 << p.ordinal())) != 0) {                       // the body's own gear stands in for it once it has cooled
                alpha *= Math.min(1f, heat * 2f);
                if (alpha <= 0.02f) return;
            }
            pose.pushPose();
            pose.mulPose(m);
            pose.scale(k, k, k);
            DjinnDraw.piece(pose, buffers, d, p, dark, light, alpha, glow * glowK);
            if (heat > 0.02f) DjinnDraw.heat(pose, buffers, d, p, Math.min(1f, heat) * alpha, heatRgb);
            pose.popPose();
        }
    }

    private static final Pieces PIECES = new Pieces();

    /** Scales the pose (pushed; the caller pops it) to model pixels and takes the body as it is posed. */
    private Pieces open(PoseStack pose, MultiBufferSource buffers, int light, PlayerModel<?> m, Djinn d, boolean mainRight, float glow, int hide, boolean dark) {
        BODY.from(m, mainRight);
        pose.pushPose();
        pose.scale(1f / 16f, 1f / 16f, 1f / 16f);
        Pieces g = PIECES;
        g.pose = pose;
        g.buffers = buffers;
        g.d = d;
        g.light = light;
        g.hide = hide;
        g.glow = glow;
        g.dark = dark;
        g.heatRgb = heatRgb();
        return g;
    }

    /** Only what this Djinn has behind its back, in the dark set: a Dark Djinn is put together the shared way, with its black rukh. */
    final void cape(PoseStack pose, MultiBufferSource buffers, int light, PlayerModel<?> m, Djinn d, Clock c, boolean mainRight, boolean detail, float glow, int hide, float beat, boolean fold) {
        if (c.off > end() || c.full <= 0f) return;
        Pieces g = open(pose, buffers, light, m, d, mainRight, glow, hide, true);
        back(g, c, detail, beat, fold);
        g.pose = null;
        g.buffers = null;
        pose.popPose();
    }

    /** The whole set of one body: the pieces, then the element. The pose is the model's own. */
    final void draw(PoseStack pose, MultiBufferSource buffers, int light, PlayerModel<?> m, Djinn d, Clock c, boolean mainRight, boolean detail, float glow, int hide, float beat, boolean fold) {
        if (c.off > end() && !(c.fullGoes && !c.halfGoes)) return;
        Pieces g = open(pose, buffers, light, m, d, mainRight, glow, hide, false);
        for (Piece p : WORN) {
            if (!detail && (p == Piece.CREST || p == Piece.EARS)) continue;
            Piece k = key(p, mainRight);
            if (!on.containsKey(k)) continue;                                // this Djinn has no such piece
            if (arrived(k, c) > 0f) plate(g, p, arrived(k, c), leaving(k, c), BODY.of(p), c);
        }
        if (c.full > 0f) back(g, c, detail, beat, fold);
        g.pose = null;
        g.buffers = null;
        element(pose, buffers, c, false, detail);
        pose.popPose();
    }

    /** One worn plate, {@code x} ticks after it arrived and {@code y} after it began to leave, on its limb. */
    abstract void plate(Pieces g, Piece p, float x, float y, Matrix4f limb, Clock c);

    /** The wings and what stands behind the back. {@code beat}: the wing beat in degrees; {@code fold}: gliding or swimming, the wings lie back. */
    abstract void back(Pieces g, Clock c, boolean detail, float beat, boolean fold);

    /** The element itself, for {@link #BODY}. {@code own}: seen from the player's own eyes, so nothing may close round the head. */
    abstract void element(DjinnSolid x, Clock c, boolean own);

    /** What the element does while the set is simply worn: on the ground, in the air, in a blow. */
    void worn(DjinnSolid x, Clock c, boolean own) {}

    /** True for a Djinn that has no wings and swims through the air. */
    boolean swims() { return false; }

    /** True for a Djinn with its own way of flying: {@link #fly} poses it and {@link Body#swim} tells how far it has gone over into it. */
    boolean flies() { return swims(); }

    /** How far a flying body leans over, in degrees, at {@code pace} 0 to 1. */
    float lean(float pace) { return 10f + 66f * pace; }

    /** The limbs of a flying body; {@code w}: how far it flies, its pace, the clock of its strokes. */
    void fly(PlayerModel<?> m, float[] w, boolean right) { DjinnActClient.swimPose(m, w, right); }

    /** How far the act lifts the body off the ground, in model pixels. */
    float rise(Clock c) { return 0f; }

    /** The colour the plates glow in while they are hot. */
    int heatRgb() { return 0x8CCCFF; }

    // ================================================================ the Extreme Magic
    /** Ticks before the strike ({@code DjinnPhaseRules.EXTREME_CHARGE}) and how long the picture lasts after it. */
    static final float CHARGE = 60f;
    static final float AFTER = 54f;

    /** The size of the Extreme Magic's picture: 1 = {@link #grand}'s units are sixteenths of a block. */
    float grandScale() { return 1f; }

    /** For {@link #grand}: the caster's yaw in degrees when the charge began, and whether the caster's own eyes look on. Set before each call. */
    static float YAW;
    static boolean OWN;

    /** The Extreme Magic, standing in the world where it was cast (y down, the ground at 24, x and z the world's): {@code b} = ticks since the strike, -60 while it charges. {@code seed}: the caster's entity id. */
    abstract void grand(DjinnSolid x, float b, int seed);

    /** Solid blocks first, light over them. {@code near}: close enough for {@link #worn}. */
    final void element(PoseStack pose, MultiBufferSource buffers, Clock c, boolean own, boolean near) {
        boolean idle = (c.half == Clock.NEVER || c.half > 90f) && (c.full == Clock.NEVER || c.full > 90f) && (c.off == Clock.NEVER || c.off > end());
        near &= c.half > 0f && !c.halfGoes;
        if (idle && !near) return;
        for (int pass = 0; pass < 2; pass++) {
            DjinnSolid x = DjinnSolid.begin(pose, buffers, pass == 1);
            if (!idle) element(x, c, own);
            if (near) worn(x, c, own);
        }
    }

    /** Both wings, hinged {@code out} behind the shoulders; {@code k} is their size. */
    static void wings(Pieces g, float lift, float sweep, float bend, float hinge, float k, float heat) {
        if (k <= 0.01f) return;
        for (int side = 1; side >= -1; side -= 2) {
            M.set(BODY.body).translate(side * 1.8f, 3f, hinge).rotateY(-side * sweep * RAD).rotateZ(-side * lift * RAD);
            g.put(side > 0 ? Piece.WING_IN_L : Piece.WING_IN_R, M, k, 1f, heat, 1f);
            M.translate(side * 11f, 0f, 0f).rotateZ(side * bend * RAD);
            g.put(side > 0 ? Piece.WING_OUT_L : Piece.WING_OUT_R, M, k, 1f, heat, 1f);
        }
    }

    // ================================================================ curves (the film's)
    static float clamp(float x) { return x < 0f ? 0f : Math.min(x, 1f); }
    /** 1 while a Djinn arrives, 0 from two seconds after the {@code since}-th tick of a piece behind the back (owner, 2026-12-28: not every armour with a circle on its back); the old look keeps it. */
    static float passes(float since) { return DjinnLookConfig.blockyArmour() ? 1f : 1f - smooth((since - 40f) / 14f); }
    static float ease(float x) { float q = 1f - x; return 1f - q * q * q; }
    /** Overshoots, then settles. */
    static float back(float x) { float q = x - 1f; return 1f + 2.7f * q * q * q + 1.7f * q * q; }
    static float smooth(float x) { float q = clamp(x); return q * q * (3f - 2f * q); }
    static float lerp(float a, float b, float k) { return a + (b - a) * k; }
    static float sin(float x) { return (float) Math.sin(x); }
    static float cos(float x) { return (float) Math.cos(x); }
    /** Rises over {@code in} ticks from {@code from}, holds, falls over {@code out} ticks from {@code to}. */
    static float window(float t, float from, float to, float in, float out) { return smooth((t - from) / in) * (1f - smooth((t - to) / out)); }
    /** A fixed pseudo-random number, -1 to 1, for a bolt's corner or a drop's path: the same on every frame. */
    static float noise(int seed) {
        int h = seed * 0x27D4EB2D;
        h ^= h >>> 15;
        h *= 0x85EBCA6B;
        h ^= h >>> 13;
        return (h & 0xFFFF) / 32767.5f - 1f;
    }

    /** A loose spark thrown from a point, {@code age} ticks old: up and out, then down with weight. */
    static void spark(DjinnSolid x, int s, float age, float life, float ox, float oy, float oz, float speed, float up, float fall, float r, int rgb) {
        if (age < 0f || age >= life) return;
        float y = oy - up * (0.65f + 0.35f * noise(s + 1)) * age + fall * age * age;
        if (y > 23.7f) return;
        x.mote(ox + noise(s) * speed * age, y, oz + noise(s + 2) * speed * age, r * (1f - age / life) * (0.8f + 0.4f * noise(s + 3)), rgb, 1f);
    }
}
