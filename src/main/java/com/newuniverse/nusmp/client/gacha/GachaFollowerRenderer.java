package com.newuniverse.nusmp.client.gacha;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.newuniverse.nusmp.client.SafeAdditive;
import com.newuniverse.nusmp.gacha.GachaFollowerEntity;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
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

import java.util.HashMap;
import java.util.Map;

/**
 * Why (6.11.0): a follower drawn as a classic (Steve) player model with a skin per rarity and role (tools/gacha_art.py), plus a turning aura ring at the feet for UR and SUR (one additive quad). Cost per follower in view: the player
 * model and at most one quad; at most 4 per player; vanilla entity distance culling. Not seen in a running game by its author.
 */
public class GachaFollowerRenderer extends MobRenderer<GachaFollowerEntity, PlayerModel<GachaFollowerEntity>> {
    private static final String[] RAR = {"sr", "ssr", "sssr", "ur", "sur"};
    private static final ResourceLocation RING = ResourceLocation.fromNamespaceAndPath("anime_multiverse", "textures/entity/system_lady/halo.png");

    /** card id -> approved Blockbench character (6.12.0); the card id stays the saved one, the files carry the new name. */
    private static final Map<String, String> MODEL_FILE = Map.of("tidecaller", "wavecaller");
    private final Map<String, Cube> custom = new HashMap<>();
    private final FollowerLook.Renderer wideLook, slimLook;     // the sixteen looks of the follower rework
    private final Skin wideSkin, slimSkin;     // the approved base skins of the seven UR / SUR followers (GachaNpcLook)

    public GachaFollowerRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new PlayerModel<>(ctx.bakeLayer(ModelLayers.PLAYER), false), 0.4f);
        wideSkin = new Skin(ctx, false);
        slimSkin = new Skin(ctx, true);
        wideLook = new FollowerLook.Renderer(ctx, false);
        slimLook = new FollowerLook.Renderer(ctx, true);
        addLayer(new Ring<>(this));
        addLayer(new net.minecraft.client.renderer.entity.layers.ItemInHandLayer<>(this, ctx.getItemInHandRenderer()));   // 6.21.0: held weapons (the Moonblade Dancer's two swords)
        for (var en : MODEL_FILE.entrySet()) {
            HumanoidModel<?> m = CubeModelLoader.load(ctx.getResourceManager(), ResourceLocation.fromNamespaceAndPath("anime_multiverse", "gacha_models/" + en.getValue() + ".json"));
            if (m != null) custom.put(en.getKey(), new Cube(ctx, castModel(m), ResourceLocation.fromNamespaceAndPath("anime_multiverse", "textures/entity/gacha/" + en.getValue() + ".png")));
        }
    }

    @SuppressWarnings("unchecked")
    private static HumanoidModel<GachaFollowerEntity> castModel(HumanoidModel<?> m) { return (HumanoidModel<GachaFollowerEntity>) m; }

    @Override
    public void render(GachaFollowerEntity e, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
        String cardId = e.cardInfo().id();
        var look = FollowerLook.get(cardId);
        if (look != null) { (look.slim ? slimLook : wideLook).render(e, look, yaw, partial, pose, buffers, light); return; }
        if (GachaNpcLook.on() && GachaNpcLook.has(cardId)) { (GachaNpcLook.slim(cardId) ? slimSkin : wideSkin).render(e, yaw, partial, pose, buffers, light); return; }
        Cube c = custom.get(cardId);
        if (c != null) { c.render(e, yaw, partial, pose, buffers, light); return; }
        super.render(e, yaw, partial, pose, buffers, light);
    }

    /** The approved base skin of one UR / SUR follower: the vanilla player model (wide or slim arms) with the skin of its card id. */
    private static final class Skin extends MobRenderer<GachaFollowerEntity, PlayerModel<GachaFollowerEntity>> {
        Skin(EntityRendererProvider.Context ctx, boolean slim) {
            super(ctx, new PlayerModel<>(ctx.bakeLayer(slim ? ModelLayers.PLAYER_SLIM : ModelLayers.PLAYER), slim), 0.4f);
            addLayer(new Ring<>(this));
            addLayer(new Parts(this));
            addLayer(new net.minecraft.client.renderer.entity.layers.ItemInHandLayer<>(this, ctx.getItemInHandRenderer()));
        }
        @Override public ResourceLocation getTextureLocation(GachaFollowerEntity e) { return GachaNpcLook.texture(e.cardInfo().id()); }
    }

    /** One approved character: its own humanoid model and its own 128x128 texture. */
    private static final class Cube extends MobRenderer<GachaFollowerEntity, HumanoidModel<GachaFollowerEntity>> {
        private final ResourceLocation tex;
        Cube(EntityRendererProvider.Context ctx, HumanoidModel<GachaFollowerEntity> model, ResourceLocation tex) {
            super(ctx, model, 0.4f);
            this.tex = tex;
            addLayer(new Ring<>(this));
            addLayer(new net.minecraft.client.renderer.entity.layers.ItemInHandLayer<>(this, ctx.getItemInHandRenderer()));
        }
        @Override public ResourceLocation getTextureLocation(GachaFollowerEntity e) { return tex; }
    }

    @Override
    public ResourceLocation getTextureLocation(GachaFollowerEntity e) {
        var c = e.cardInfo();
        if (c.id().equals("moonblade")) return ResourceLocation.fromNamespaceAndPath("anime_multiverse", "textures/entity/gacha/moonblade_dancer.png");      // 6.20.0: his own skin (original look, new two-layer hair)
        int r = Math.max(0, Math.min(4, c.rarity().ordinal() - 3));
        return ResourceLocation.fromNamespaceAndPath("anime_multiverse", "textures/entity/gacha/" + RAR[r] + "_" + Math.max(0, Math.min(4, c.role())) + ".png");
    }

    /** The 3D body parts (ears, tail, buns, braid, ruff) on the head and body of a skinned follower. */
    private static final class Parts extends RenderLayer<GachaFollowerEntity, PlayerModel<GachaFollowerEntity>> {
        Parts(RenderLayerParent<GachaFollowerEntity, PlayerModel<GachaFollowerEntity>> parent) { super(parent); }

        @Override
        public void render(PoseStack pose, MultiBufferSource buffers, int light, GachaFollowerEntity e, float limb, float limbAmt, float partial, float age, float headYaw, float headPitch) {
            if (e.isInvisible()) return;
            var m = getParentModel();
            var bp = GachaBodyParts.get(e.cardInfo().id());
            float sway = GachaTailSway.hasTail(e.cardInfo().id()) ? GachaTailSway.yaw(age, limb, limbAmt) : 0f;
            if (bp.tex() != null) draw(bp, m, pose, buffers, light, sway);
            if (GachaNpcLook.armourOn()) { var ar = GachaBodyParts.armour(e.cardInfo().id()); if (ar.tex() != null) draw(ar, m, pose, buffers, light, 0f); }
        }

        private static void draw(GachaBodyParts.Parts p, PlayerModel<GachaFollowerEntity> m, PoseStack pose, MultiBufferSource buffers, int light, float sway) {
            VertexConsumer vc = buffers.getBuffer(net.minecraft.client.renderer.RenderType.entityCutoutNoCull(p.tex()));
            int ov = OverlayTexture.NO_OVERLAY;
            part(p.head(), m.head, pose, vc, light, ov); partSway(p.body(), m.body, pose, vc, light, ov, sway);
            part(p.rightArm(), m.rightArm, pose, vc, light, ov); part(p.leftArm(), m.leftArm, pose, vc, light, ov);
            part(p.rightLeg(), m.rightLeg, pose, vc, light, ov); part(p.leftLeg(), m.leftLeg, pose, vc, light, ov);
        }

        /** The body group turned about the tail root by {@code sway} radians (0 = drawn as is). */
        private static void partSway(net.minecraft.client.model.geom.ModelPart mine, net.minecraft.client.model.geom.ModelPart on, PoseStack pose, VertexConsumer vc, int light, int ov, float sway) {
            if (mine == null) return;
            pose.pushPose(); on.translateAndRotate(pose);
            if (sway != 0f) { float[] r = GachaTailSway.root(); pose.translate(r[0], r[1], r[2]); pose.mulPose(com.mojang.math.Axis.YP.rotation(sway)); pose.translate(-r[0], -r[1], -r[2]); }
            mine.render(pose, vc, light, ov); pose.popPose();
        }

        private static void part(net.minecraft.client.model.geom.ModelPart mine, net.minecraft.client.model.geom.ModelPart on, PoseStack pose, VertexConsumer vc, int light, int ov) {
            if (mine == null) return;
            pose.pushPose(); on.translateAndRotate(pose); mine.render(pose, vc, light, ov); pose.popPose();
        }
    }

    static final class Ring<M extends EntityModel<GachaFollowerEntity>> extends RenderLayer<GachaFollowerEntity, M> {
        Ring(RenderLayerParent<GachaFollowerEntity, M> parent) { super(parent); }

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
