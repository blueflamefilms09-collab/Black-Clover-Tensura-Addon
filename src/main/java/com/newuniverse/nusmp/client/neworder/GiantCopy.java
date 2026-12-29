package com.newuniverse.nusmp.client.neworder;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.newuniverse.nusmp.skill.neworder.OrderRules;
import com.newuniverse.nusmp.vfx.client.layer.NewOrderLayer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.common.NeoForge;

/**
 * The Giant of air as a see-through copy of its owner, three times as tall: it stands behind them in their own pose (so it swings when they swing), their held item in its hand,
 * and its arm comes down on the spot they swung at. Cost: one model and one item more per standing giant; one arm per blow (at most {@link NewOrderLayer#STRIKES}).
 * shortcut: the body is a layer of the player, so it is not drawn while the player is out of view and it wears no armour; a renderer of its own if that shows.
 */
final class GiantCopy extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    private static final float SCALE = 3f, BEHIND = 1.9f, FEET = 1.501f, PLAYER = 0.9375f;
    private static final double FAR_SQR = 64 * 64;

    private GiantCopy(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent) { super(parent); }

    static void init(IEventBus modBus) {
        modBus.addListener((EntityRenderersEvent.AddLayers e) -> { for (var skin : e.getSkins()) if (e.getSkin(skin) instanceof PlayerRenderer r) r.addLayer(new GiantCopy(r)); });
        NeoForge.EVENT_BUS.addListener(GiantCopy::arms);
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer p, float swing, float amount, float partial, float age, float yaw, float pitch) {
        if (p.isInvisible()) return;
        float show = NewOrderLayer.giant(p.getId(), p.level().getGameTime() + partial);
        if (show <= 0f) return;
        Minecraft mc = Minecraft.getInstance();
        boolean own = p == mc.player;
        if (own && mc.screen != null) return;                                  // not behind the little figure in the inventory
        pose.pushPose();
        pose.translate(0, FEET, BEHIND / PLAYER);                              // grow from the feet, a step behind
        pose.scale(SCALE, SCALE, SCALE);
        pose.translate(0, -FEET, 0);
        int alpha = (int) ((own ? 60 : 115) * show);                           // your own is fainter: your camera looks through it
        getParentModel().renderToBuffer(pose, buffers.getBuffer(RenderType.entityTranslucent(p.getSkin().texture())), light, OverlayTexture.NO_OVERLAY, alpha << 24 | 0xBFD8FF);
        ItemStack held = p.getMainHandItem();
        if (!held.isEmpty()) {                                                 // placed as the game places it in a hand
            boolean left = p.getMainArm() == HumanoidArm.LEFT;
            pose.pushPose();
            getParentModel().translateToHand(p.getMainArm(), pose);
            pose.mulPose(Axis.XP.rotationDegrees(-90f));
            pose.mulPose(Axis.YP.rotationDegrees(180f));
            pose.translate((left ? -1 : 1) / 16f, 0.125f, -0.625f);
            mc.getEntityRenderDispatcher().getItemInHandRenderer().renderItem(p, held, left ? ItemDisplayContext.THIRD_PERSON_LEFT_HAND : ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, left, pose, buffers, light);
            pose.popPose();
        }
        pose.popPose();
    }

    /** The arm that falls on the spot. Drawn in the world, so the one who swung sees it in first person too. */
    private static void arms(RenderLevelStageEvent e) {
        if (e.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || NewOrderLayer.strikes().isEmpty()) return;
        float time = mc.level.getGameTime() + e.getPartialTick().getGameTimeDeltaPartialTick(false);
        Vec3 cam = e.getCamera().getPosition();
        PoseStack pose = new PoseStack();
        var buffers = mc.renderBuffers().bufferSource();
        for (NewOrderLayer.Strike s : NewOrderLayer.strikes()) {
            float age = time - s.start(), drop = Mth.clamp((age - OrderRules.GIANT_WARN_TICKS + 5f) / 5f, 0f, 1f);
            float fade = Mth.clamp((OrderRules.GIANT_WARN_TICKS + 14f - age) / 6f, 0f, 1f);
            if (drop <= 0f || fade <= 0f || s.at().distanceToSqr(cam) > FAR_SQR) continue;
            if (!(mc.level.getEntity(s.owner()) instanceof AbstractClientPlayer p) || !(mc.getEntityRenderDispatcher().getRenderer(p) instanceof PlayerRenderer r)) continue;
            PlayerModel<AbstractClientPlayer> model = r.getModel();
            VertexConsumer out = buffers.getBuffer(RenderType.entityTranslucent(p.getSkin().texture()));
            int light = LevelRenderer.getLightColor(mc.level, BlockPos.containing(s.at().x, s.at().y + 1, s.at().z)), colour = (int) (170 * fade) << 24 | 0xBFD8FF;
            pose.pushPose();
            pose.translate(s.at().x - cam.x, s.at().y - cam.y + 7f * (1f - drop * drop) + SCALE * 10f / 16f, s.at().z - cam.z);     // the hand (10 px under the shoulder) meets the ground
            pose.scale(-SCALE, -SCALE, SCALE);
            for (ModelPart part : new ModelPart[]{model.rightArm, model.rightSleeve}) {
                PartPose was = part.storePose();
                part.loadPose(PartPose.ZERO);
                part.render(pose, out, light, OverlayTexture.NO_OVERLAY, colour);
                part.loadPose(was);
            }
            pose.popPose();
        }
        buffers.endBatch();
    }
}
