package com.newuniverse.nusmp.client.aura;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.newuniverse.nusmp.client.SafeAdditive;
import com.newuniverse.nusmp.saiyan.HairFlow;
import com.newuniverse.nusmp.saiyan.SaiyanHair;
import com.newuniverse.nusmp.saiyan.StrandHair;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

import java.util.List;

/**
 * Why (5.9.0, docs/saiyan_hair.md "Strand hair"): draws the Saiyan hair as strands, each a chain of 3 to 5 tapered cubes nested in one another, laid out by {@link StrandHair} (pure, tested). One {@link ModelPart}
 * tree is built per hair shape and level of detail, the first time it is needed, and drawn on the head part ({@code head.translateAndRotate}) so the hair turns, nods and crouches with the head. Every frame each
 * joint is bent a little by {@link StrandHair#swayX} / {@link StrandHair#swayZ} (the tips lag behind and stream back when the player runs), then the tree is drawn once with the form's tint and, in the full copy near
 * the camera, once more as an additive glow of the form's glow colour. The skin is one neutral grey texture ({@code saiyan_strand_hair.png}, darker at the root, lighter at the tip) made by {@code tools/gen_saiyan_strand_hair.py}.
 *
 * <p>Only the method of the Tensura: Xenos addon's hair (a scalp, strands in regions, tapered cubes bending along an arc) was taken; the layout is our own formulas (docs/saiyan_hair.md).
 *
 * <p>Cost per player per frame (rule 11): at most {@link StrandHair#MAX_CUBES} cubes (150, six quads each) at full detail plus as many again for the glow within 24 blocks, at most {@link StrandHair#MAX_FAR_CUBES}
 * in the far copy and no glow; the caller ({@link SaiyanHairDraw}) already caps the players per frame (4 full, 6 far) and skips first person and anything beyond 48 blocks. Updating the joints is two float writes per
 * cube; no list, array or matrix is made per frame (the vanilla part renderer makes one short-lived rotation per bent part, like every vanilla model). Render thread only; the trees are dropped when the renderers
 * are made again (a resource reload).
 */
public final class StrandHairModel {
    private StrandHairModel() {}

    private static final ResourceLocation TEX = ResourceLocation.fromNamespaceAndPath("anime_multiverse", "textures/entity/saiyan_strand_hair.png");
    private static final int TEX_W = 64, TEX_H = 80, BAND = 16;           // the skin: one band of 16 rows per cube of a strand

    /** A baked hair: the root part, every strand's parts (cube 0 first) and the strands they were made from. */
    private static final class Built {
        ModelPart root;
        ModelPart[][] chains;
        StrandHair.Strand[] strands;
    }

    private static Built[][] built = new Built[SaiyanHair.SHAPES.length][2];        // [shape][0 = full, 1 = far]

    /** The trees are made again after a resource reload (called with the renderers). */
    static void reset() { built = new Built[SaiyanHair.SHAPES.length][2]; }

    private static Built get(int shape, boolean far) {
        Built b = built[shape][far ? 1 : 0];
        if (b == null) built[shape][far ? 1 : 0] = b = build(SaiyanHair.SHAPES[shape], far);
        return b;
    }

    private static Built build(String shape, boolean far) {
        List<StrandHair.Strand> list = StrandHair.layout(shape, far);
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        Built b = new Built();
        b.strands = list.toArray(new StrandHair.Strand[0]);
        for (int i = 0; i < b.strands.length; i++) {
            StrandHair.Strand s = b.strands[i];
            PartDefinition p = root.addOrReplaceChild("s" + i, cube(s, 0), PartPose.offsetAndRotation(s.x(), s.y(), s.z(), s.bendAt(0), (float) Math.toRadians(s.yaw()), 0f));
            for (int k = 1; k < s.segs(); k++) {
                p = p.addOrReplaceChild("c" + k, cube(s, k), PartPose.offsetAndRotation(0f, -s.lenAt(k - 1), 0f, s.bendAt(k), 0f, 0f));
            }
        }
        b.root = LayerDefinition.create(mesh, TEX_W, TEX_H).bakeRoot();
        b.chains = new ModelPart[b.strands.length][];
        for (int i = 0; i < b.strands.length; i++) {
            StrandHair.Strand s = b.strands[i];
            ModelPart[] ch = new ModelPart[s.segs()];
            ModelPart p = b.root.getChild("s" + i);
            ch[0] = p;
            for (int k = 1; k < s.segs(); k++) ch[k] = p = p.getChild("c" + k);
            b.chains[i] = ch;
        }
        return b;
    }

    /** Cube {@code k} of a strand: from its joint up by its length, {@link StrandHair#OVERLAP} below the joint; the skin band of its index (root darkest). */
    private static CubeListBuilder cube(StrandHair.Strand s, int k) {
        float w = s.widthAt(k), d = s.depthAt(k), len = s.lenAt(k);
        return CubeListBuilder.create().texOffs(0, Math.min(k, 4) * BAND).addBox(-w / 2f, -len, -d / 2f, w, len + StrandHair.OVERLAP, d);
    }

    /**
     * Draws one player's hair. The pose stack is the aura layer's (the model already posed for this frame). {@code shape}: index in {@link SaiyanHair#SHAPES}; {@code full}: the full copy (else the far one);
     * {@code glow}: also the additive pass; {@code sc}: the growth scale of {@link SaiyanHair#scale}; {@code glowArgb}: glow colour with its strength as alpha (0 = none).
     */
    static void draw(AuraContext c, int shape, boolean full, boolean glow, float sc, float loose, int light, int tintRgb, int glowArgb) {
        draw(c.pose(), c.buffers(), c.model().head, c.age(), c.limbSwingAmount(), shape, full, glow, sc, loose, light, tintRgb, glowArgb, null);
    }

    /** The flow of a drawn boss head (the Goku boss layer is in another package): ki .25 while a form is on, the step of his ladder is the form id. */
    public static HairFlow.Flow flowFor(net.minecraft.world.entity.LivingEntity e, int form, float partial) { return HairFlowTracker.flow(e, 0.25f, form, partial); }

    /** The same with the flowing motion of {@link HairFlow} (6.43.0): {@code flow} null = the old sway only; the far copy never flows. */
    static void draw(AuraContext c, int shape, boolean full, boolean glow, float sc, float loose, int light, int tintRgb, int glowArgb, HairFlow.Flow flow) {
        draw(c.pose(), c.buffers(), c.model().head, c.age(), c.limbSwingAmount(), shape, full, glow, sc, loose, light, tintRgb, glowArgb, flow);
    }

    public static void draw(PoseStack ps, MultiBufferSource buffers, ModelPart head, float age, float run, int shape, boolean full, boolean glow, float sc, float loose, int light, int tintRgb, int glowArgb) {
        draw(ps, buffers, head, age, run, shape, full, glow, sc, loose, light, tintRgb, glowArgb, null);
    }

    /** The same on any posed humanoid head (the Goku boss's player-model body uses it, {@code GsHairLayer}); {@code ps} is the layer's pose stack. */
    public static void draw(PoseStack ps, MultiBufferSource buffers, ModelPart head, float age, float run, int shape, boolean full, boolean glow, float sc, float loose, int light, int tintRgb, int glowArgb, HairFlow.Flow flow) {
        Built b = get(shape, !full);
        if (!full) flow = null;                                          // the light far copy keeps the plain sway
        for (int i = 0; i < b.chains.length; i++) {
            ModelPart[] ch = b.chains[i];
            StrandHair.Strand s = b.strands[i];
            for (int k = 0; k < ch.length; k++) {
                ch[k].xRot = HairFlow.x(s, i, k, age, run, loose, flow);       // flow null = bend + sway exactly as before
                ch[k].zRot = HairFlow.z(s, i, k, age, loose, flow);
            }
        }
        ps.pushPose();
        head.translateAndRotate(ps);
        sc *= HairFlow.pop(flow);
        if (sc != 1f) {                                                  // the hair grows in at the flash, from the crown
            ps.translate(0f, -0.5f, 0f);
            ps.scale(sc, sc, sc);
            ps.translate(0f, 0.5f, 0f);
        }
        VertexConsumer vc = buffers.getBuffer(RenderType.entityCutoutNoCull(TEX));
        b.root.render(ps, vc, light, OverlayTexture.NO_OVERLAY, 0xFF000000 | (tintRgb & 0xFFFFFF));
        if (glow && (glowArgb >>> 24) > 2) {
            VertexConsumer g = buffers.getBuffer(SafeAdditive.additive(TEX));
            b.root.render(ps, g, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, glowArgb);
        }
        ps.popPose();
    }
}
