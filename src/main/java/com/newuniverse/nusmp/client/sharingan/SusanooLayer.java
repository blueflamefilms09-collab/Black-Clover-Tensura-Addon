package com.newuniverse.nusmp.client.sharingan;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.newuniverse.nusmp.client.SafeAdditive;
import com.newuniverse.nusmp.perf.PerfProbe;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/**
 * Why (5.72.0): Susano'o as a body, from the reference art (a tall translucent turquoise armoured giant around the user: ribcage, big shoulder plates, a crowned horned head with red eyes and a forehead plate, long arms).
 * It is a code-built cube model (a FALLBACK: not modelled in Blender or Blockbench, which cannot run here) with one tiled plate texture (tools in the changelog), drawn translucent at full brightness plus a faint additive pass, bobbing and
 * swaying its arms. Shown for players whose server state carries the Susano'o flag ({@link com.newuniverse.nusmp.skill.SharinganNet}); a few seconds' lag on start/stop.
 * Cost: nothing without the flag; with it 15 boxes (about 90 quads) twice a frame, skipped beyond 48 blocks, invisible or spectating. Not seen in a running game by its author.
 */
public final class SusanooLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    private static final PerfProbe.Section SECTION = PerfProbe.section("c.susanoo.layer");
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("anime_multiverse", "susanoo"), "main");
    private static final ResourceLocation PLATES = ResourceLocation.fromNamespaceAndPath("anime_multiverse", "textures/entity/susanoo/plates.png"),
            EYES = ResourceLocation.fromNamespaceAndPath("anime_multiverse", "textures/entity/susanoo/eyes.png");
    private static final double FAR2 = 48.0 * 48.0;

    private final Body body, eyes;

    private SusanooLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent, ModelPart bodyRoot, ModelPart eyeRoot) {
        super(parent);
        body = new Body(bodyRoot);
        eyes = new Body(eyeRoot);
    }

    private static final class Body extends Model {
        final ModelPart root;
        Body(ModelPart root) { super(RenderType::entityTranslucent); this.root = root; }
        @Override public void renderToBuffer(PoseStack pose, VertexConsumer vc, int light, int overlay, int color) { root.render(pose, vc, light, overlay, color); }
    }

    private static void box(PartDefinition r, String n, float x, float y, float z, float w, float h, float d) {
        r.addOrReplaceChild(n, CubeListBuilder.create().texOffs(0, 0).addBox(x, y, z, w, h, d), PartPose.ZERO);
    }

    /** Coordinates in 1/16 block, y down, feet at 24, front at -z: the player stands inside the ribcage. */
    public static LayerDefinition bodyDef() {
        MeshDefinition m = new MeshDefinition();
        PartDefinition r = m.getRoot();
        box(r, "torso", -16, -34, -9, 32, 30, 18);
        box(r, "pelvis", -12, -4, -7, 24, 10, 14);
        box(r, "leg_l", 3, 6, -6, 10, 18, 12);
        box(r, "leg_r", -13, 6, -6, 10, 18, 12);
        box(r, "shoulder_l", 16, -42, -9, 14, 12, 18);
        box(r, "shoulder_r", -30, -42, -9, 14, 12, 18);
        box(r, "head", -8, -54, -8, 16, 16, 16);
        box(r, "brow", -9, -50, -9, 18, 3, 2);
        box(r, "plate", -3, -53, -9, 6, 6, 1);                                    // the forehead plate
        for (int i = 0; i < 5; i++) box(r, "crown" + i, -7 + i * 3.5f, -54 - (i % 2 == 0 ? 11 : 7), -2, 2, i % 2 == 0 ? 11 : 7, 2);
        r.addOrReplaceChild("arm_l", CubeListBuilder.create().texOffs(0, 0).addBox(-4, 0, -5, 9, 30, 10), PartPose.offset(24, -30, 0));
        r.addOrReplaceChild("arm_r", CubeListBuilder.create().texOffs(0, 0).addBox(-5, 0, -5, 9, 30, 10), PartPose.offset(-24, -30, 0));
        return LayerDefinition.create(m, 256, 256);
    }

    public static LayerDefinition eyeDef() {
        MeshDefinition m = new MeshDefinition();
        PartDefinition r = m.getRoot();
        box(r, "eye_l", 2, -47, -8.5f, 4, 2, 1);
        box(r, "eye_r", -6, -47, -8.5f, 4, 2, 1);
        return LayerDefinition.create(m, 16, 16);
    }

    public static void init(IEventBus modBus) {
        modBus.addListener((EntityRenderersEvent.RegisterLayerDefinitions e) -> {
            e.registerLayerDefinition(LAYER, SusanooLayer::bodyDef);
            e.registerLayerDefinition(new ModelLayerLocation(LAYER.getModel(), "eyes"), SusanooLayer::eyeDef);
        });
        modBus.addListener((EntityRenderersEvent.AddLayers e) -> {
            EntityModelSet set = e.getEntityModels();
            for (var skin : e.getSkins())
                if (e.getSkin(skin) instanceof PlayerRenderer r) r.addLayer(new SusanooLayer(r, set.bakeLayer(LAYER), set.bakeLayer(new ModelLayerLocation(LAYER.getModel(), "eyes"))));
        });
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer p, float limbSwing, float limbSwingAmount, float partial, float age, float netHeadYaw, float headPitch) {
        if (SusanooWorld.ON || !SharinganEyeLayer.susanoo(p.getId()) || p.isInvisible() || p.isSpectator()) return;
        Minecraft mc = Minecraft.getInstance();
        if (p != mc.player && mc.getEntityRenderDispatcher().distanceToSqr(p) > FAR2) return;
        long t0 = PerfProbe.begin();
        try {
            float sway = Mth.sin(age * 0.08f);
            body.root.getChild("arm_l").xRot = 0.15f + sway * 0.08f;
            body.root.getChild("arm_r").xRot = 0.15f - sway * 0.08f;
            body.root.getChild("arm_l").zRot = -0.12f;
            body.root.getChild("arm_r").zRot = 0.12f;
            pose.pushPose();
            pose.translate(0f, Mth.sin(age * 0.06f) * 0.03f, 0f);
            float a = 0.5f + 0.1f * Mth.sin(age * 0.15f);
            body.renderToBuffer(pose, buffers.getBuffer(RenderType.entityTranslucent(PLATES)), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, FastColor.ARGB32.color((int) (a * 255f), 255, 255, 255));
            body.renderToBuffer(pose, buffers.getBuffer(SafeAdditive.additive(PLATES)), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, FastColor.ARGB32.color(70, 255, 255, 255));
            eyes.renderToBuffer(pose, buffers.getBuffer(RenderType.entityTranslucent(EYES)), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
            pose.popPose();
        } finally {
            PerfProbe.end(SECTION, t0);
        }
    }
}
