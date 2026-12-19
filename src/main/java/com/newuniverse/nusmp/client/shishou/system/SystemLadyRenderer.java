package com.newuniverse.nusmp.client.shishou.system;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.newuniverse.nusmp.client.SafeAdditive;
import com.newuniverse.nusmp.shishou.system.SystemLadyEntity;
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
 * Why (6.7.2): draws the System Lady as a slim player model (her own 64x64 skin) with a spinning halo over the head and two feathered wings that breathe, and spread wide while her Authority acts.
 * Cost per Lady in view: the player model plus 3 additive quads (2 wings, 1 halo); one Lady per world at most; skipped beyond 48 blocks by the vanilla entity distance rule. Textures from
 * tools/shishou/gen_lady_art.py (a script, not an art app). Not seen in a running game by its author.
 */
public class SystemLadyRenderer extends MobRenderer<SystemLadyEntity, PlayerModel<SystemLadyEntity>> {
    private static final ResourceLocation SKIN = tex("skin"), SKIN_V2 = tex("skin_v2"), WINGS = tex("wings"), HALO = tex("halo");

    private static ResourceLocation tex(String n) { return ResourceLocation.fromNamespaceAndPath("anime_multiverse", "textures/entity/system_lady/" + n + ".png"); }

    public SystemLadyRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new PlayerModel<>(ctx.bakeLayer(ModelLayers.PLAYER_SLIM), true), 0.0f);
        addLayer(new Glow(this));
    }

    @Override public ResourceLocation getTextureLocation(SystemLadyEntity e) { return SystemLook.ladySkinV2() ? SKIN_V2 : SKIN; }

    private static final class Glow extends RenderLayer<SystemLadyEntity, PlayerModel<SystemLadyEntity>> {
        Glow(RenderLayerParent<SystemLadyEntity, PlayerModel<SystemLadyEntity>> parent) { super(parent); }

        @Override
        public void render(PoseStack pose, MultiBufferSource buffers, int light, SystemLadyEntity e, float limb, float limbAmt, float partial, float age, float headYaw, float headPitch) {
            if (e.isInvisible()) return;
            float t = age * 0.05f;
            float spread = e.open() ? 1.0f : 0.55f;
            float flap = (float) Math.sin(age * (e.open() ? 0.22 : 0.09)) * (e.open() ? 0.22f : 0.12f);
            // halo: a flat ring above the head, turning slowly
            pose.pushPose();
            getParentModel().head.translateAndRotate(pose);
            pose.translate(0f, -0.62f, 0f);
            pose.mulPose(com.mojang.math.Axis.XP.rotationDegrees(90f));
            pose.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(age * 2.5f));
            quad(buffers.getBuffer(SafeAdditive.additive(HALO)), pose.last().pose(), -0.42f, -0.42f, 0.42f, 0.42f, 0xFFFFFFFF, false);
            pose.popPose();
            // wings: two quads from the shoulder blades, hinged at the root
            for (int side = -1; side <= 1; side += 2) {
                pose.pushPose();
                getParentModel().body.translateAndRotate(pose);
                pose.translate(side * 0.08f, 0.12f, 0.2f);
                pose.mulPose(com.mojang.math.Axis.YP.rotationDegrees(side * (28f + 34f * spread) + side * flap * 40f));
                pose.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(side * (8f + flap * 30f)));
                float w = 1.3f * (0.8f + 0.2f * spread), h = 1.3f;
                // the sprite is the right wing with its root at the left edge; the left wing is the mirror image
                quad(buffers.getBuffer(SafeAdditive.additive(WINGS)), pose.last().pose(), 0f, -h * 0.55f, w, h * 0.45f, 0xFFFFFFFF, side < 0);
                pose.popPose();
            }
        }

        private static void quad(VertexConsumer vc, Matrix4f m, float x0, float y0, float x1, float y1, int argb, boolean mirror) {
            int a = (argb >>> 24) & 255, r = (argb >> 16) & 255, g = (argb >> 8) & 255, b = argb & 255;
            int full = 0xF000F0, no = OverlayTexture.NO_OVERLAY;
            float u0 = mirror ? 1f : 0f, u1 = mirror ? 0f : 1f;
            float xa = mirror ? -x1 : x0, xb = mirror ? -x0 : x1;
            vc.addVertex(m, xa, y1, 0f).setColor(r, g, b, a).setUv(u0, 1f).setOverlay(no).setLight(full).setNormal(0f, 0f, 1f);
            vc.addVertex(m, xb, y1, 0f).setColor(r, g, b, a).setUv(u1, 1f).setOverlay(no).setLight(full).setNormal(0f, 0f, 1f);
            vc.addVertex(m, xb, y0, 0f).setColor(r, g, b, a).setUv(u1, 0f).setOverlay(no).setLight(full).setNormal(0f, 0f, 1f);
            vc.addVertex(m, xa, y0, 0f).setColor(r, g, b, a).setUv(u0, 0f).setOverlay(no).setLight(full).setNormal(0f, 0f, 1f);
        }
    }
}
