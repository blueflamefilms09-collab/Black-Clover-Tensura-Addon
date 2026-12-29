package com.newuniverse.nusmp.client.mode;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.newuniverse.nusmp.blackclover.ModeArmor;
import com.newuniverse.nusmp.book.AstaUnion;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.world.entity.HumanoidArm;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RenderArmEvent;
import net.neoforged.neoforge.common.NeoForge;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * The right hand and forearm that stay black and red once a player has reached half Anti-Magic mastery (book.AstaUnion says who), in third person and on the first person arm. Not drawn while a Black Asta
 * form covers the arm, on an invisible player, or with the client option {@code modeArmor.antiMagicHand} off. Ten faces a player.
 */
final class AstaHandLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    private static final Set<UUID> HANDS = new HashSet<>();

    /** The game tilts the first person arm by this much about its length (bobModelPart at age 0). */
    private static final float ARM_TILT = 0.1f;

    AstaHandLayer(PlayerRenderer renderer) { super(renderer); }

    static void init() {
        AstaUnion.clientHand = (who, on) -> { if (on) HANDS.add(who); else HANDS.remove(who); };
        NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut e) -> { HANDS.clear(); AstaOverlay.clear(); });
        NeoForge.EVENT_BUS.addListener(AstaHandLayer::onRenderArm);
    }

    private static boolean form(ModeArmor.Mode m) { return m == ModeArmor.Mode.DEMON || m == ModeArmor.Mode.DEMON_HALF || m == ModeArmor.Mode.DEMON_FULL; }

    private static ModeArmor.Mode mode(AbstractClientPlayer p) {
        Minecraft mc = Minecraft.getInstance();
        return mc.level == null ? ModeArmor.Mode.NONE : ModeArmorClient.mode(p.getId(), mc.level.getGameTime());
    }

    private static boolean slim(AbstractClientPlayer p) { return p.getSkin().model() == PlayerSkin.Model.SLIM; }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer p, float limbSwing, float limbSwingAmount, float partial, float age, float yaw, float pitch) {
        if (HANDS.isEmpty() || !HANDS.contains(p.getUUID()) || !ModeArmorWindV2Config.antiMagicHand() || p.isInvisible() || !getParentModel().rightArm.visible || form(mode(p))) return;
        pose.pushPose();
        getParentModel().rightArm.translateAndRotate(pose);
        AstaOverlay.hand(pose, buffers, light, slim(p));
        pose.popPose();
    }

    /** The empty first person hand: the marked one, and the arm of the half and the full form, which the game does not draw there. */
    private static void onRenderArm(RenderArmEvent e) {
        AbstractClientPlayer p = e.getPlayer();
        if (e.getArm() != HumanoidArm.RIGHT || p.isInvisible()) return;
        ModeArmor.Mode m = mode(p);
        if (m != ModeArmor.Mode.DEMON_HALF && m != ModeArmor.Mode.DEMON_FULL && !(HANDS.contains(p.getUUID()) && ModeArmorWindV2Config.antiMagicHand())) return;
        boolean slim = slim(p);
        PoseStack pose = e.getPoseStack();
        pose.pushPose();
        pose.translate(-5 / 16f, slim ? 2.5f / 16f : 2 / 16f, 0);
        pose.mulPose(Axis.ZP.rotation(ARM_TILT));
        AstaOverlay.hand(pose, e.getMultiBufferSource(), e.getPackedLight(), slim);
        pose.popPose();
    }
}
