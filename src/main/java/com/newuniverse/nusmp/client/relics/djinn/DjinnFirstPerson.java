package com.newuniverse.nusmp.client.relics.djinn;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.newuniverse.nusmp.client.relics.djinn.DjinnClientState.Snap;
import com.newuniverse.nusmp.client.relics.djinn.DjinnMeshes.Piece;
import com.newuniverse.nusmp.client.heroweapon.HeroClientConfig;
import com.newuniverse.nusmp.relics.djinn.Djinn;
import com.newuniverse.nusmp.relics.djinn.weapon.DjinnWeaponItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.event.RenderArmEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;

/**
 * The owner's own arms in first person. An empty hand is drawn by the game as an arm ({@link RenderArmEvent} fires inside that draw, with the pose already
 * at the arm); a hand that holds an item shows only the item, so {@link RenderHandEvent} redoes the arm's placement and draws the gauntlet and the vambrace
 * there (the Half Equip dresses the main-hand arm, the Maso both). The placement is copied from ItemInHandRenderer.renderPlayerArm. It is the one part of
 * the armour that was not tested in the game (see the report); set {@link #ENABLED} to false to switch it off.
 */
public final class DjinnFirstPerson {
    private DjinnFirstPerson() {}

    public static final boolean ENABLED = true;
    /** 5.25.0: false brings the old look back (the gauntlet's fist drawn over the Djinn weapon's grip). */
    public static final boolean GAUNTLET_YIELDS_TO_WEAPON = true;

    /** The custom Djinns' weapons are held high enough to be seen with the fist closed round the grip (tools/blender/djinn/weapon_eyes.py: FIST, ARM, ARM_K and the grip's place in the view). */
    private static final float[] HAND = com.newuniverse.nusmp.visual.grip.GripMath.FP_HAND;
    static final float[] GRIP = {0.644f, -0.464f, -0.608f};
    private static final float FIST_X = 1f / 16f, FIST_Y = 9f / 16f, FIST_Z = -0.6f / 16f, ARM_SIZE = 0.6f;
    private static final org.joml.Matrix4f SWUNG = new org.joml.Matrix4f();
    private static final org.joml.Vector3f FIST = new org.joml.Vector3f();

    /** True for a weapon the gauntlet closes round: the custom Djinns' own ones in their new look, light and dark. Marchosias' claw is a gauntlet itself. */
    static boolean closesRound(ItemStack weapon) {
        return weapon.getItem() instanceof DjinnWeaponItem w && w.djinn() != Djinn.MARCHOSIAS && com.newuniverse.nusmp.relics.djinn.DjinnLook.movesItself(w.djinn(), false) && !HeroClientConfig.classicKatanas();
    }

    private static boolean dressed(Snap s, HumanoidArm arm, HumanoidArm main) {
        return s.djinn() != null && (s.phase() >= 3 || (s.phase() >= 2 && arm == main));
    }

    /** Game bus, client: an empty hand's arm is about to be drawn. */
    public static void onRenderArm(RenderArmEvent e) {
        if (!ENABLED) return;
        AbstractClientPlayer p = e.getPlayer();
        Snap s = DjinnClientState.of(p.getId());
        if (!dressed(s, e.getArm(), p.getMainArm())) return;
        draw(e.getPoseStack(), e.getMultiBufferSource(), e.getPackedLight(), p, s, e.getArm(), false);
    }

    /** Game bus, client: a hand is about to be drawn; if it holds an item, put the armoured arm where an empty hand's arm would be. */
    public static void onRenderHand(RenderHandEvent e) {
        if (!ENABLED || e.getItemStack().isEmpty()) return;
        Minecraft mc = Minecraft.getInstance();
        AbstractClientPlayer p = mc.player;
        if (p == null || p.isInvisible()) return;
        HumanoidArm arm = e.getHand() == InteractionHand.MAIN_HAND ? p.getMainArm() : p.getMainArm().getOpposite();
        Snap s = DjinnClientState.of(p.getId());
        if (!dressed(s, arm, p.getMainArm())) return;
        PoseStack pose = e.getPoseStack();
        pose.pushPose();
        float side = arm == HumanoidArm.LEFT ? -1f : 1f;
        float swing = e.getSwingProgress(), equip = e.getEquipProgress();
        float f1 = Mth.sqrt(swing);
        if (arm == p.getMainArm() && closesRound(e.getItemStack())) {
            // the steps the game takes to the held item (ItemInHandRenderer): the fist goes with the grip, the forearm keeps pointing back to the player, so that its open end never swings into view
            float hit = Mth.sin(f1 * Mth.PI), rad = Mth.DEG_TO_RAD;
            SWUNG.translation(side * (HAND[0] - 0.4f * hit), HAND[1] - 0.6f * equip + 0.2f * Mth.sin(f1 * Mth.TWO_PI), HAND[2] - 0.2f * Mth.sin(swing * Mth.PI))
                    .rotateY(side * (45f - 20f * Mth.sin(swing * swing * Mth.PI)) * rad).rotateZ(side * hit * -20f * rad).rotateX(hit * -80f * rad).rotateY(side * -45f * rad)
                    .transformPosition(side * (GRIP[0] - HAND[0]), GRIP[1] - HAND[1], GRIP[2] - HAND[2], FIST);
            pose.translate(FIST.x, FIST.y, FIST.z);
            pose.mulPose(Axis.YP.rotationDegrees(side * 14f));
            pose.mulPose(Axis.XP.rotationDegrees(-62f));
            pose.mulPose(Axis.YP.rotationDegrees(side * 74f));
            pose.scale(ARM_SIZE, ARM_SIZE, ARM_SIZE);
            pose.translate(side * FIST_X, -FIST_Y, -FIST_Z);
            draw(pose, e.getMultiBufferSource(), e.getPackedLight(), p, s, arm, true);
            pose.popPose();
            return;
        }
        float f2 = -0.3f * Mth.sin(f1 * (float) Math.PI), f3 = 0.4f * Mth.sin(f1 * ((float) Math.PI * 2f)), f4 = -0.4f * Mth.sin(swing * (float) Math.PI);
        pose.translate(side * (f2 + 0.64000005f), f3 + -0.6f + equip * -0.6f, f4 + -0.71999997f);
        pose.mulPose(Axis.YP.rotationDegrees(side * 45f));
        float f5 = Mth.sin(swing * swing * (float) Math.PI), f6 = Mth.sin(f1 * (float) Math.PI);
        pose.mulPose(Axis.YP.rotationDegrees(side * f6 * 70f));
        pose.mulPose(Axis.ZP.rotationDegrees(side * f5 * -20f));
        pose.translate(side * -1f, 3.6f, 3.5f);
        pose.mulPose(Axis.ZP.rotationDegrees(side * 120f));
        pose.mulPose(Axis.XP.rotationDegrees(200f));
        pose.mulPose(Axis.YP.rotationDegrees(side * -135f));
        pose.translate(side * 5.6f, 0f, 0f);
        draw(pose, e.getMultiBufferSource(), e.getPackedLight(), p, s, arm, false);
        pose.popPose();
    }

    /** The armour of one arm; the pose is at the player model's middle, as for the game's own hand draw, or with {@code grips} at the arm's own pivot, and the arm itself is drawn too. */
    private static void draw(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer p, Snap s, HumanoidArm arm, boolean grips) {
        Minecraft mc = Minecraft.getInstance();
        Djinn d = s.djinn();
        if (!(mc.getEntityRenderDispatcher().getRenderer(p) instanceof PlayerRenderer r)) return;
        PlayerModel<AbstractClientPlayer> m = r.getModel();
        boolean left = arm == HumanoidArm.LEFT;
        ModelPart part = left ? m.leftArm : m.rightArm;
        float ox = part.xRot, oy = part.yRot, oz = part.zRot;
        part.xRot = part.yRot = part.zRot = 0f;
        float px = part.x, py = part.y, pz = part.z;
        if (grips) {
            part.x = part.y = part.z = 0f;
            part.render(pose, buffers.getBuffer(RenderType.entitySolid(p.getSkin().texture())), light, OverlayTexture.NO_OVERLAY);
        }
        pose.pushPose();
        part.translateAndRotate(pose);
        pose.scale(1f / 16f, 1f / 16f, 1f / 16f);
        float glow = 0.9f + 0.1f * Mth.sin((mc.level == null ? 0 : mc.level.getGameTime()) * 0.12f);
        boolean dark = s.dark();                                  // the Dark Djinn's black and gold arm; the unique look's own pieces; the shared rig as the fallback
        int step = arm == p.getMainArm() ? DjinnMove.HALF : DjinnMove.FULL;
        float partial = mc.getTimer().getGameTimeDeltaPartialTick(false), on = DjinnMove.worn(s, Piece.VAMBRACE_R, step, partial), fist = DjinnMove.worn(s, Piece.GAUNTLET_R, step, partial);
        DjinnDraw.piece(pose, buffers, d, left ? Piece.VAMBRACE_L : Piece.VAMBRACE_R, dark, light, on, glow * on);
        boolean holdsWeapon = !grips && GAUNTLET_YIELDS_TO_WEAPON && (left ? p.getMainArm() == HumanoidArm.LEFT : p.getMainArm() == HumanoidArm.RIGHT)
                && p.getMainHandItem().getItem() instanceof com.newuniverse.nusmp.relics.djinn.weapon.DjinnWeaponItem;
        if (!holdsWeapon) DjinnDraw.piece(pose, buffers, d, left ? Piece.GAUNTLET_L : Piece.GAUNTLET_R, dark, light, fist, glow * fist);
        pose.popPose();
        part.xRot = ox;
        part.yRot = oy;
        part.zRot = oz;
        part.x = px;
        part.y = py;
        part.z = pz;
    }
}
