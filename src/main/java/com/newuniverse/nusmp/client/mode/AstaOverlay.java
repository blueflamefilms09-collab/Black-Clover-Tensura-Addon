package com.newuniverse.nusmp.client.mode;

import com.mojang.blaze3d.vertex.PoseStack;
import com.newuniverse.nusmp.client.aura.AuraRender;
import com.newuniverse.nusmp.client.geo.GeoAnim;
import com.newuniverse.nusmp.client.geo.GeoBlend;
import com.newuniverse.nusmp.client.geo.GeoDraw;
import com.newuniverse.nusmp.client.geo.GeoModelData;
import com.newuniverse.nusmp.client.geo.GeoModels;
import com.newuniverse.nusmp.client.geo.GeoSpec;
import com.newuniverse.nusmp.client.prop.PropDraw;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/**
 * Black Asta, half and full (book.AstaUnion): the black and red skin over the body, the horns and claws, and the wings, one on the right for the half form and two for the full one. Models and pictures lie in
 * geo/devils and textures/entity/devils; each piece hangs on the posed part it covers, as in {@code client.shadow.DevilOverlay}. The wings are folded while the wearer stands, spread while they run and when
 * the form begins, and beat in the air, eased over {@value #EASE} ticks.
 *
 * <p>Faces of the full form, the glow counted: at most 1,800 near, 852 from 12 blocks, 252 from 28 blocks. Nothing is allocated per frame, one small array per wearer once.
 */
final class AstaOverlay {
    private AstaOverlay() {}

    private static final float EASE = 8;
    private static final double NEAR = 12 * 12, FAR = 28 * 28;
    private static final int HEAD = 0, BODY = 1, ARM_R = 2, ARM_L = 3, LEG_R = 4, LEG_L = 5;
    private static final String[] PART = {"head", "body", "arm_r", "arm_l", "leg_r", "leg_l"}, LOD = {"", "_lod1", "_lod2"};

    private static ResourceLocation rl(String p) { return ResourceLocation.fromNamespaceAndPath("anime_multiverse", p); }

    private static GeoSpec spec(String geo, String clips, String texture) {
        return new GeoSpec(rl("geo/devils/" + geo + ".geo.json"), rl("animations/devils/" + clips + ".animation.json"), rl("textures/entity/devils/" + texture + ".png"),
                rl("textures/entity/devils/" + texture + "_glow.png"));
    }

    /** [half, full][part] */
    private static final GeoSpec[][] SKIN = new GeoSpec[2][6];
    /** [half, full][level][part]. */
    private static final GeoSpec[][][] PIECE = new GeoSpec[2][3][6];
    /** [half, full][level][right, left] */
    private static final GeoSpec[][][] WING = new GeoSpec[2][3][2];
    static {
        for (int part = 0; part < 6; part++) for (int full = 0; full < 2; full++) SKIN[full][part] = spec("asta_overlay_" + PART[part], "asta_wing_a", full == 1 ? "asta_full" : "asta_half");
        for (int lod = 0; lod < 3; lod++) {
            for (int part : new int[]{HEAD, ARM_R, ARM_L, LEG_R, LEG_L}) PIECE[1][lod][part] = spec("devil_asta_full_" + PART[part] + LOD[lod], "asta_wing_b", "devil_asta_full" + LOD[lod]);
            PIECE[0][lod][HEAD] = spec("devil_asta_half_head" + LOD[lod], "asta_wing_a", "devil_asta_half" + LOD[lod]);
            WING[0][lod][0] = spec("asta_wing_a_r" + LOD[lod], "asta_wing_a", "asta_wing_a");
            WING[1][lod][0] = spec("asta_wing_b_r" + LOD[lod], "asta_wing_b", "asta_wing_b");
            WING[1][lod][1] = spec("asta_wing_b_l" + LOD[lod], "asta_wing_b", "asta_wing_b");
        }
        PIECE[0][0][ARM_R] = spec("devil_asta_half_arm_r", "asta_wing_a", "devil_asta_half");        // its claws are left out from 12 blocks on
    }
    private static final GeoSpec HAND_WIDE = spec("asta_hand_wide", "asta_wing_a", "asta_hand_wide"), HAND_SLIM = spec("asta_hand_slim", "asta_wing_a", "asta_hand_slim");

    private static final GeoBlend[] CLIPS = {new GeoBlend("idle", "open", "fly"), new GeoBlend("idle", "open", "fly")};
    /** entity id -> {spread 0..1, beating 0..1, the time of the last frame}. */
    private static final Int2ObjectOpenHashMap<float[]> WINGS = new Int2ObjectOpenHashMap<>();

    static void clear() { WINGS.clear(); }

    /** {@code k} is grow-in times fade-out (0..1), {@code now} the clock in ticks, {@code age} the ticks since the form began. */
    static void draw(boolean isFull, PoseStack pose, MultiBufferSource buf, int light, AbstractClientPlayer player, PlayerModel<AbstractClientPlayer> m, float now, float age, float k) {
        int full = isFull ? 1 : 0;
        double dist = player.distanceToSqr(Minecraft.getInstance().gameRenderer.getMainCamera().getPosition());
        int lod = dist < NEAR ? 0 : dist < FAR ? 1 : 2;
        float pulse = 0.75f + 0.25f * Mth.sin(now * 0.2f), s = 0.6f + 0.4f * k;
        int argb = ((int) (255 * k) << 24) | 0xFFFFFF, glow = ((int) (230 * k * pulse) << 24) | 0xFFFFFF;
        GeoDraw.Layer layer = k >= 0.98f ? GeoDraw.Layer.CUTOUT : GeoDraw.Layer.TRANSLUCENT;
        for (int part = 0; part < 6; part++) {
            ModelPart p = switch (part) { case HEAD -> m.head; case BODY -> m.body; case ARM_R -> m.rightArm; case ARM_L -> m.leftArm; case LEG_R -> m.rightLeg; default -> m.leftLeg; };
            if (!p.visible) continue;
            pose.pushPose();
            p.translateAndRotate(pose);
            pose.pushPose();
            pose.translate(-p.x / 16f, -p.y / 16f, -p.z / 16f);
            GeoDraw.paint(pose, buf, SKIN[full][part], null, 0, GeoDraw.Space.PLAYER, layer, light, argb, glow);        // the skin lies on the body from the first tick; only what sticks out grows
            pose.popPose();
            pose.scale(s, s, s);
            pose.translate(-p.x / 16f, -p.y / 16f, -p.z / 16f);
            if (PIECE[full][lod][part] != null) GeoDraw.paint(pose, buf, PIECE[full][lod][part], null, 0, GeoDraw.Space.PLAYER, layer, light, argb, glow);
            if (part == BODY) wings(full, lod, pose, buf, light, player, now, age, layer, argb, glow);
            pose.popPose();
        }
    }

    private static void wings(int full, int lod, PoseStack pose, MultiBufferSource buf, int light, AbstractClientPlayer player, float now, float age, GeoDraw.Layer layer, int argb, int glow) {
        float[] w = WINGS.get(player.getId());
        if (w == null) {
            if (WINGS.size() > 64) WINGS.clear();                            // wearers of long ago
            WINGS.put(player.getId(), w = new float[]{0, 0, now});
        }
        float step = Mth.clamp((now - w[2]) / EASE, 0, 1);
        w[2] = now;
        boolean flying = !player.onGround() && !player.isPassenger() && !player.isInWater();
        w[0] = Mth.approach(w[0], player.isSprinting() || age < 60 ? 1 : 0, step);
        w[1] = Mth.approach(w[1], flying ? 1 : 0, step);
        GeoAnim.Clip clip = CLIPS[full].mix(GeoModels.animations(WING[full][lod][0].animations()), now / 20f, w[0], w[1]);
        for (GeoSpec spec : WING[full][lod]) {
            if (spec == null) continue;
            GeoModelData model = GeoModels.model(spec.model());
            GeoDraw.draw(pose, buf.getBuffer(layer == GeoDraw.Layer.CUTOUT ? AuraRender.cutout(spec.texture()) : AuraRender.translucent(spec.texture())), model, clip, 0, GeoDraw.Space.PLAYER, light,
                    OverlayTexture.NO_OVERLAY, argb);
            GeoDraw.draw(pose, buf.getBuffer(AuraRender.additive(spec.glow())), model, clip, 0, GeoDraw.Space.PLAYER, PropDraw.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, glow);
        }
    }

    /** The black and red hand; the pose is at the right arm's pivot and turned with it. The files' pivot is that of a wide arm, a slim one sits half a pixel lower, so the pivot is taken from the file. */
    static void hand(PoseStack pose, MultiBufferSource buf, int light, boolean slim) {
        pose.pushPose();
        pose.translate(5 / 16f, -2 / 16f, 0);
        GeoDraw.paint(pose, buf, slim ? HAND_SLIM : HAND_WIDE, null, 0, GeoDraw.Space.PLAYER, GeoDraw.Layer.CUTOUT, light, 0xFFFFFFFF, 0xC0FFFFFF);
        pose.popPose();
    }
}
