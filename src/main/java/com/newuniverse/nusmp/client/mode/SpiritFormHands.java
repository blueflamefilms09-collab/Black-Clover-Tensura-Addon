package com.newuniverse.nusmp.client.mode;

import com.mojang.blaze3d.vertex.PoseStack;
import com.newuniverse.nusmp.client.aura.DiveFirstPerson;
import com.newuniverse.nusmp.vfx.client.flow.SpiritForms;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.MapItem;
import net.neoforged.neoforge.client.event.RenderArmEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.common.NeoForge;

/** Yuno's spirit forms before your own eyes: the armoured left arm of Zephyr, both arms of the others. The game draws an arm only for an empty main hand; for the other hand, or one that holds something, the arm is put here beside the item, which stays as it is. */
final class SpiritFormHands {
    private SpiritFormHands() {}

    private static boolean done;

    static synchronized void init() {
        if (done) return;
        done = true;
        NeoForge.EVENT_BUS.addListener(SpiritFormHands::onRenderArm);
        NeoForge.EVENT_BUS.addListener(SpiritFormHands::onRenderHand);
    }

    private static int form(AbstractClientPlayer p) { return p == null || p.isInvisible() ? -1 : ModeArmorClient.form(p.getId(), p.level().getGameTime()); }
    private static float now(AbstractClientPlayer p) { return p.level().getGameTime() + Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false); }

    static void onRenderArm(RenderArmEvent e) {
        int form = form(e.getPlayer());
        if (form >= 0) SpiritForms.arm(e.getPoseStack(), e.getMultiBufferSource(), e.getArm() == HumanoidArm.RIGHT, form, now(e.getPlayer()));
    }

    static void onRenderHand(RenderHandEvent e) {
        AbstractClientPlayer p = Minecraft.getInstance().player;
        int form = form(p);
        boolean main = e.getHand() == InteractionHand.MAIN_HAND;
        if (form < 0 || p.isScoping() || main && e.getItemStack().isEmpty() || p.getMainHandItem().getItem() instanceof MapItem || e.getItemStack().getItem() instanceof MapItem) return;      // the game draws these arms itself
        HumanoidArm arm = main ? p.getMainArm() : p.getMainArm().getOpposite();
        boolean right = arm == HumanoidArm.RIGHT;
        if (right && form == 0 || !(Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(p) instanceof PlayerRenderer r)) return;
        PoseStack pose = e.getPoseStack();
        pose.pushPose();
        DiveFirstPerson.place(pose, right ? 1f : -1f, e.getSwingProgress(), e.getEquipProgress());
        ModelPart skin = right ? r.getModel().rightArm : r.getModel().leftArm;
        PartPose was = skin.storePose();
        boolean seen = skin.visible;
        skin.resetPose();
        skin.visible = true;
        skin.render(pose, e.getMultiBufferSource().getBuffer(RenderType.entitySolid(p.getSkin().texture())), e.getPackedLight(), OverlayTexture.NO_OVERLAY);
        skin.visible = seen;
        skin.loadPose(was);
        SpiritForms.arm(pose, e.getMultiBufferSource(), right, form, now(p));
        pose.popPose();
    }
}
