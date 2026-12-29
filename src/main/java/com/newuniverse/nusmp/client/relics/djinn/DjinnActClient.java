package com.newuniverse.nusmp.client.relics.djinn;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.newuniverse.nusmp.client.relics.djinn.DjinnClientState.Snap;
import com.newuniverse.nusmp.relics.djinn.weapon.DjinnWeaponItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

import java.util.HashMap;
import java.util.Map;

/** Where the game meets a {@link DjinnAct}: the arms (PlayerModelMixin), the weapon in the hand (ItemInHandLayerMixin) and the element round the player's own eyes. Render thread only. */
public final class DjinnActClient {
    private DjinnActClient() {}

    private static final DjinnAct.Clock CLOCK = new DjinnAct.Clock();

    /** The act a body is in the middle of, with {@link #CLOCK} set, or null when it wears, or has taken off, everything. */
    private static DjinnAct playing(LivingEntity e) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return null;
        Snap s = DjinnClientState.of(e.getId());
        if (Math.max(s.phase(), s.prev()) < 2 || mc.level.getGameTime() - s.since() > 90) return null;
        DjinnAct a = DjinnAct.equip(s);
        if (a != null) CLOCK.set(s, mc.level.getGameTime(), mc.getTimer().getGameTimeDeltaPartialTick(false));
        return a;
    }

    private static boolean ownEyes(LivingEntity e) {
        Minecraft mc = Minecraft.getInstance();
        return e == mc.player && mc.options.getCameraType().isFirstPerson();
    }

    /** After every other animation: the arms of the act. A blow in progress keeps its own swing. */
    public static void pose(PlayerModel<?> m, LivingEntity e) {
        if (ownEyes(e)) return;                                             // the own-view hand borrows this model: it must not keep the turned arm
        float partial = Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false);
        DjinnMove.pose(m, e, partial);
        float[] w = swim(e, partial);
        if (w[0] > 0f) {
            DjinnAct f = DjinnAct.of(DjinnClientState.of(e.getId()));
            if (f != null) f.fly(m, w, e.getMainArm() == HumanoidArm.RIGHT);
        }
        if (m.attackTime > 0f) return;
        DjinnAct a = playing(e);
        if (a != null) a.pose(m, CLOCK, e.getMainArm() == HumanoidArm.RIGHT);
    }

    // ================================================================ swimming through the air
    private static final float[] STILL = new float[5];
    /** Entity id: how far it swims, its pace, the clock of its strokes, the time these were moved on, unused. */
    private static final Map<Integer, float[]> SWIM = new HashMap<>();

    /** Moves a body's swimming on to this moment (any number of times a frame) and returns it. */
    private static float[] swim(LivingEntity e, float partial) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return STILL;
        Snap s = DjinnClientState.of(e.getId());
        DjinnAct a = s.phase() >= 3 ? DjinnAct.of(s) : null;
        boolean on = a != null && a.flies() && !e.isInWater() && !e.isPassenger() && !e.isFallFlying() && (e instanceof LocalPlayer p ? p.getAbilities().flying : !e.onGround());
        float[] w = SWIM.get(e.getId());
        if (w == null) {
            if (!on) return STILL;
            if (SWIM.size() > 200) SWIM.clear();
            SWIM.put(e.getId(), w = new float[5]);
        }
        float now = mc.level.getGameTime() % 24000L + partial, dt = Mth.clamp(now - w[3], 0f, 2f);
        w[3] = now;
        double dx = e.getX() - e.xo, dz = e.getZ() - e.zo;
        w[0] += ((on ? 1f : 0f) - w[0]) * Math.min(1f, dt * 0.16f);
        w[1] += (Math.min(1f, (float) Math.sqrt(dx * dx + dz * dz) / 0.3f) - w[1]) * Math.min(1f, dt * 0.14f);
        w[2] = (w[2] + dt * (0.11f + 0.19f * w[1])) % 628.3185f;
        if (!on && w[0] < 0.004f) SWIM.remove(e.getId());
        return w;
    }

    /** How far Vinea's body leans over, in degrees: nearly upright when it treads water, flat when it swims fast. */
    private static float lean(float[] w) { return w[0] * (10f + 66f * w[1]); }

    /** PlayerRenderer, after its own turns: the whole body lies down round its middle. */
    public static void lean(LivingEntity e, PoseStack pose, float partial) {
        DjinnMove.lean(e, pose, partial);
        DjinnAct a = playing(e);
        if (a != null) pose.translate(0f, a.rise(CLOCK) / 17f, 0f);
        float[] w = swim(e, partial);
        if (w[0] <= 0f) return;
        a = DjinnAct.of(DjinnClientState.of(e.getId()));
        if (a == null) return;
        pose.translate(0f, 0.9f, 0f);
        pose.mulPose(Axis.XP.rotationDegrees(-w[0] * a.lean(w[1])));
        pose.translate(0f, -0.9f, 0f);
    }

    /** The trident is held out ahead, the other arm pulls, the legs beat. */
    static void swimPose(PlayerModel<?> m, float[] w, boolean right) {
        float k = w[0], s = w[1], q = w[2], side = right ? 1f : -1f, kick = (0.16f + 0.26f * s) * Mth.sin(q * 2f);
        turn(m.rightLeg, kick, 0f, 0.05f, k);
        turn(m.leftLeg, -kick, 0f, -0.05f, k);
        m.rightPants.copyFrom(m.rightLeg);
        m.leftPants.copyFrom(m.leftLeg);
        m.head.xRot -= lean(w) * DjinnAct.RAD * 0.8f;
        m.hat.copyFrom(m.head);
        if (m.attackTime > 0f) return;
        ModelPart main = right ? m.rightArm : m.leftArm, off = right ? m.leftArm : m.rightArm;
        turn(main, DjinnAct.lerp(-35f + 7f * Mth.sin(q), -112f, s) * DjinnAct.RAD, 0f, side * DjinnAct.lerp(26f + 7f * Mth.cos(q), 6f, s) * DjinnAct.RAD, k);
        turn(off, DjinnAct.lerp(-28f - 9f * Mth.sin(q), -95f - 72f * Mth.cos(q), s) * DjinnAct.RAD, 0f, -side * DjinnAct.lerp(34f + 9f * Mth.cos(q), 22f + 34f * Math.max(0f, Mth.sin(q)), s) * DjinnAct.RAD, k);
        m.rightSleeve.copyFrom(m.rightArm);
        m.leftSleeve.copyFrom(m.leftArm);
    }

    static void turn(ModelPart p, float x, float y, float z, float k) {
        p.xRot += (x - p.xRot) * k;
        p.yRot += (y - p.yRot) * k;
        p.zRot += (z - p.zRot) * k;
    }

    /** What {@link DjinnAct#worn} needs to know of how a body moves. */
    static void motion(LivingEntity e, float partial) {
        float[] w = swim(e, partial);
        DjinnAct.BODY.swim = w[0];
        DjinnAct.BODY.pace = w[1];
        DjinnAct.BODY.stroke = w[2];
        DjinnAct.BODY.lash = e.getAttackAnim(partial);
    }

    /** What the main hand shows: the Djinn's weapon a little longer than the player has it, so that it is the last thing to go. (shortcut: two empty hands skip the game's hand layer, so nothing is shown) */
    public static ItemStack held(LivingEntity e, HumanoidArm arm, ItemStack own) {
        if (arm != e.getMainArm() || DjinnWeaponItems.isDjinnWeapon(own)) return own;
        DjinnAct a = playing(e);
        return a != null && a.ghostWeapon(CLOCK) ? DjinnWeaponItems.bare(DjinnClientState.of(e.getId()).djinn(), CLOCK.dark >= 0) : own;
    }

    /** The size of what {@link #held} shows: it grows out of the hand and runs back into it. */
    public static float heldSize(LivingEntity e, HumanoidArm arm, ItemStack shown) {
        if (arm != e.getMainArm() || !DjinnWeaponItems.isDjinnWeapon(shown)) return 1f;
        DjinnAct a = playing(e);
        return Math.max(0.01f, a == null ? DjinnMove.weapon(DjinnClientState.of(e.getId()), Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false)) : a.weapon(CLOCK));
    }

    /**
     * Once a Full Equip of the second look is on, the skin's outer layer (jacket, sleeves, trousers) is not drawn: it is thicker than the bands between the plates and showed through them.
     * The game sets these flags anew for every player it draws, so nothing has to be put back.
     */
    static void underArmour(net.neoforged.neoforge.client.event.RenderPlayerEvent.Pre e) {
        Snap s = DjinnClientState.of(e.getEntity().getId());
        if (s.phase() < 3 || s.djinn() == null || !DjinnLook.blender(DjinnMeshes.setOf(s.djinn(), s.dark()))) return;
        if (s.prev() < 3 && e.getEntity().level().getGameTime() - s.since() < 40) return;       // still being put on
        PlayerModel<?> m = e.getRenderer().getModel();
        m.jacket.visible = m.leftSleeve.visible = m.rightSleeve.visible = m.leftPants.visible = m.rightPants.visible = false;
    }

    /** First person: the game draws no body, so the bolts and the water are drawn round the player's place here. */
    static void onLevel(RenderLevelStageEvent e) {
        if (e.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES) return;
        DjinnArmorLayer.fullWearers = 0;
        LocalPlayer p = Minecraft.getInstance().player;
        if (p == null || p.isInvisible() || p.isSpectator() || !ownEyes(p)) return;
        float partial = e.getPartialTick().getGameTimeDeltaPartialTick(false);
        DjinnMove move = DjinnMove.playing(p, DjinnClientState.of(p.getId()), partial);
        DjinnAct a = playing(p);
        if (a == null && move == null) {                                    // nothing goes on or comes off: only a blow is seen from here
            Snap s = DjinnClientState.of(p.getId());
            a = s.phase() >= 3 && p.getAttackAnim(partial) > 0f ? DjinnAct.of(s) : null;
            if (a == null) return;
            CLOCK.set(s, p.level().getGameTime(), partial);
        }
        motion(p, partial);
        Vec3 at = p.getPosition(partial).subtract(e.getCamera().getPosition());
        if (a != null) DjinnAct.BODY.plain(a, CLOCK, p.getMainArm() == HumanoidArm.RIGHT);
        PoseStack pose = e.getPoseStack();
        MultiBufferSource.BufferSource buffers = Minecraft.getInstance().renderBuffers().bufferSource();
        pose.pushPose();                                                    // LivingEntityRenderer's own steps from the feet to the model
        pose.translate(at.x, at.y, at.z);
        pose.mulPose(Axis.YP.rotationDegrees(180f - Mth.rotLerp(partial, p.yBodyRotO, p.yBodyRot)));
        pose.scale(-0.9375f, -0.9375f, 0.9375f);
        pose.translate(0f, -1.501f, 0f);
        pose.scale(1f / 16f, 1f / 16f, 1f / 16f);
        if (a != null) a.element(pose, buffers, CLOCK, true, true);
        else move.element(pose, buffers, true);
        pose.popPose();
        buffers.endLastBatch();
    }
}
