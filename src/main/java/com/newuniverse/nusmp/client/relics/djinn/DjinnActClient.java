package com.newuniverse.nusmp.client.relics.djinn;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.newuniverse.nusmp.client.relics.djinn.DjinnClientState.Snap;
import com.newuniverse.nusmp.relics.djinn.weapon.DjinnWeaponItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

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
        DjinnAct a = DjinnAct.of(s);
        if (a != null) CLOCK.set(s, mc.level.getGameTime(), mc.getTimer().getGameTimeDeltaPartialTick(false));
        return a;
    }

    private static boolean ownEyes(LivingEntity e) {
        Minecraft mc = Minecraft.getInstance();
        return e == mc.player && mc.options.getCameraType().isFirstPerson();
    }

    /** After every other animation: the arms of the act. A blow in progress keeps its own swing. */
    public static void pose(PlayerModel<?> m, LivingEntity e) {
        if (m.attackTime > 0f || ownEyes(e)) return;                       // the own-view hand borrows this model: it must not keep the turned arm
        DjinnAct a = playing(e);
        if (a != null) a.pose(m, CLOCK, e.getMainArm() == HumanoidArm.RIGHT);
    }

    /** What the main hand shows: the Djinn's weapon a little longer than the player has it, so that it is the last thing to go. (shortcut: two empty hands skip the game's hand layer, so nothing is shown) */
    public static ItemStack held(LivingEntity e, HumanoidArm arm, ItemStack own) {
        if (arm != e.getMainArm() || DjinnWeaponItems.isDjinnWeapon(own)) return own;
        DjinnAct a = playing(e);
        return a != null && a.ghostWeapon(CLOCK) ? DjinnWeaponItems.bare(DjinnClientState.of(e.getId()).djinn(), false) : own;
    }

    /** The size of what {@link #held} shows: it grows out of the hand and runs back into it. */
    public static float heldSize(LivingEntity e, HumanoidArm arm, ItemStack shown) {
        if (arm != e.getMainArm() || !DjinnWeaponItems.isDjinnWeapon(shown)) return 1f;
        DjinnAct a = playing(e);
        return a == null ? 1f : Math.max(0.01f, a.weapon(CLOCK));
    }

    /** First person: the game draws no body, so the bolts and the water are drawn round the player's place here. */
    static void onLevel(RenderLevelStageEvent e) {
        if (e.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES) return;
        LocalPlayer p = Minecraft.getInstance().player;
        if (p == null || p.isInvisible() || p.isSpectator() || !ownEyes(p)) return;
        DjinnAct a = playing(p);
        if (a == null) return;
        float partial = e.getPartialTick().getGameTimeDeltaPartialTick(false);
        Vec3 at = p.getPosition(partial).subtract(e.getCamera().getPosition());
        DjinnAct.BODY.plain(a, CLOCK, p.getMainArm() == HumanoidArm.RIGHT);
        PoseStack pose = e.getPoseStack();
        MultiBufferSource.BufferSource buffers = Minecraft.getInstance().renderBuffers().bufferSource();
        pose.pushPose();                                                    // LivingEntityRenderer's own steps from the feet to the model
        pose.translate(at.x, at.y, at.z);
        pose.mulPose(Axis.YP.rotationDegrees(180f - Mth.rotLerp(partial, p.yBodyRotO, p.yBodyRot)));
        pose.scale(-0.9375f, -0.9375f, 0.9375f);
        pose.translate(0f, -1.501f, 0f);
        pose.scale(1f / 16f, 1f / 16f, 1f / 16f);
        a.element(pose, buffers, CLOCK, true);
        pose.popPose();
        buffers.endLastBatch();
    }
}
