package com.newuniverse.nusmp.client.gacha;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.newuniverse.nusmp.client.SafeAdditive;
import com.newuniverse.nusmp.gacha.GachaFollowerEntity;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;

/**
 * Why (6.11.0): a follower drawn as a classic (Steve) player model with a skin per rarity and role (tools/gacha_art.py), plus a turning aura ring at the feet for UR and SUR (one additive quad). Cost per follower in view: the player
 * model and at most one quad; at most 4 per player; vanilla entity distance culling. Not seen in a running game by its author.
 */
public class GachaFollowerRenderer extends MobRenderer<GachaFollowerEntity, PlayerModel<GachaFollowerEntity>> {
    private static final String[] RAR = {"sr", "ssr", "sssr", "ur", "sur"};
    private static final ResourceLocation RING = ResourceLocation.fromNamespaceAndPath("anime_multiverse", "textures/entity/system_lady/halo.png");

    public GachaFollowerRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new PlayerModel<>(ctx.bakeLayer(ModelLayers.PLAYER), false), 0.4f);
        addLayer(new Ring(this));
    }

    @Override
    public ResourceLocation getTextureLocation(GachaFollowerEntity e) {
        var c = e.cardInfo();
        int r = Math.max(0, Math.min(4, c.rarity().ordinal() - 3));
        return ResourceLocation.fromNamespaceAndPath("anime_multiverse", "textures/entity/gacha/" + RAR[r] + "_" + Math.max(0, Math.min(4, c.role())) + ".png");
    }

    private static final class Ring extends RenderLayer<GachaFollowerEntity, PlayerModel<GachaFollowerEntity>> {
        Ring(RenderLayerParent<GachaFollowerEntity, PlayerModel<GachaFollowerEntity>> parent) { super(parent); }

        @Override
        public void render(PoseStack pose, MultiBufferSource buffers, int light, GachaFollowerEntity e, float limb, float limbAmt, float partial, float age, float headYaw, float headPitch) {
            if (e.isInvisible() || e.cardInfo().rarity().ordinal() < 6) return;
            pose.pushPose();
            pose.translate(0f, 1.45f, 0f);
            pose.mulPose(com.mojang.math.Axis.XP.rotationDegrees(90f));
            pose.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(age * 3f));
            VertexConsumer vc = buffers.getBuffer(SafeAdditive.additive(RING));
            Matrix4f m = pose.last().pose();
            float s = 0.85f; int full = 0xF000F0, no = OverlayTexture.NO_OVERLAY;
            int rgb = e.cardInfo().rarity().ordinal() >= 7 ? 0xFF5A78 : 0xFFC050;
            int r = rgb >> 16 & 255, g = rgb >> 8 & 255, b = rgb & 255;
            vc.addVertex(m, -s, s, 0f).setColor(r, g, b, 255).setUv(0f, 1f).setOverlay(no).setLight(full).setNormal(0f, 0f, 1f);
            vc.addVertex(m, s, s, 0f).setColor(r, g, b, 255).setUv(1f, 1f).setOverlay(no).setLight(full).setNormal(0f, 0f, 1f);
            vc.addVertex(m, s, -s, 0f).setColor(r, g, b, 255).setUv(1f, 0f).setOverlay(no).setLight(full).setNormal(0f, 0f, 1f);
            vc.addVertex(m, -s, -s, 0f).setColor(r, g, b, 255).setUv(0f, 0f).setOverlay(no).setLight(full).setNormal(0f, 0f, 1f);
            pose.popPose();
        }
    }
}
