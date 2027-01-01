package com.newuniverse.nusmp.client.gacha;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.newuniverse.nusmp.client.SafeAdditive;
import com.newuniverse.nusmp.vfx.client.follower.FollowerFxData;
import com.newuniverse.nusmp.vfx.client.follower.FollowerLookData;
import com.newuniverse.nusmp.vfx.client.follower.FollowerLookPose;
import com.newuniverse.nusmp.vfx.client.follower.FollowerWornData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.slf4j.Logger;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * What a follower wears, on whoever wears its armour (7.82.0): the painted clothes as shells in the armour's own draw call (so the enchantment glint lies on them) and the pieces of the follower's own look on top, moving as they do
 * on the follower. A wearer counts as one follower for {@link FollowerLook}'s limits: whole up close, simpler further away, largest faces only beyond 48 blocks. Two draw calls more a piece. Render thread only.
 */
public final class FollowerArmourModel extends HumanoidModel<LivingEntity> {
    private static final Logger LOG = com.mojang.logging.LogUtils.getLogger();
    private static final Map<String, CompletableFuture<FollowerWornData>> FILES = new HashMap<>();
    private static final Map<String, FollowerArmourModel> MODELS = new HashMap<>();
    private static final FollowerLookPose MOVED = new FollowerLookPose();
    private static final Matrix4f[] LIMBS = matrices(FollowerLookData.LIMBS), AT = matrices(FollowerLookPose.MAX);
    private static final float[] LIMB = new float[FollowerLookData.LIMBS * 3];
    private static final Vector3f V = new Vector3f(), N = new Vector3f();

    private final String card;
    private final int slot;
    private final ResourceLocation picture;
    private LivingEntity wearer;
    private boolean drawn;

    private FollowerArmourModel(String card, int slot) {
        super(empty());
        this.card = card;
        this.slot = slot;
        picture = ResourceLocation.fromNamespaceAndPath("anime_multiverse", "textures/entity/gacha/look/" + card + "_look.png");
    }

    /** The model of one piece, ready for this wearer; draw it before asking for the next. */
    public static FollowerArmourModel of(String card, EquipmentSlot slot, LivingEntity wearer) {
        int s = switch (slot) { case HEAD -> FollowerWornData.HEAD; case CHEST -> FollowerWornData.BODY; case LEGS -> FollowerWornData.LEGS; default -> FollowerWornData.FEET; };
        FollowerArmourModel m = MODELS.computeIfAbsent(card + s, k -> new FollowerArmourModel(card, s));
        m.wearer = wearer;
        m.drawn = false;
        return m;
    }

    private static ModelPart empty() {
        Map<String, ModelPart> parts = new HashMap<>();
        for (String p : new String[]{"head", "hat", "body", "right_arm", "left_arm", "right_leg", "left_leg"}) parts.put(p, new ModelPart(List.of(), Map.of()));
        return new ModelPart(List.of(), parts);
    }

    private static Matrix4f[] matrices(int n) {
        Matrix4f[] m = new Matrix4f[n];
        for (int i = 0; i < n; i++) m[i] = new Matrix4f();
        return m;
    }

    private static FollowerWornData file(String card) {
        CompletableFuture<FollowerWornData> f = FILES.get(card);
        if (f == null) {
            var resources = Minecraft.getInstance().getResourceManager();
            ResourceLocation at = ResourceLocation.fromNamespaceAndPath("anime_multiverse", "follower_worn/" + card + ".worn.gz");
            f = FollowerLook.file(card).thenApplyAsync(look -> {
                if (look == null) return null;
                try (var in = resources.open(at)) {
                    return FollowerWornData.read(in, look);
                } catch (IOException | RuntimeException e) {
                    LOG.warn("The follower armour {} cannot be read", at, e);
                    return null;
                }
            }, net.minecraft.Util.backgroundExecutor());
            FILES.put(card, f);
        }
        return f.getNow(null);
    }

    private ModelPart limb(int i) {
        return switch (i) {
            case FollowerFxData.ARM_R -> rightArm;
            case FollowerFxData.ARM_L -> leftArm;
            case FollowerFxData.LEG_R -> rightLeg;
            case FollowerFxData.LEG_L -> leftLeg;
            case FollowerFxData.HEAD -> head;
            default -> body;
        };
    }

    @Override
    public void renderToBuffer(PoseStack pose, VertexConsumer cloth, int light, int overlay, int color) {
        FollowerWornData d = file(card);
        if (d == null || wearer == null) return;
        for (int i = 0; i < LIMBS.length; i++) {
            ModelPart p = limb(i);
            pose.pushPose();
            if (young && i == FollowerFxData.HEAD) { pose.scale(0.75f, 0.75f, 0.75f); pose.translate(0f, 1f, 0f); }        // as vanilla draws armour on the young
            else if (young) { pose.scale(0.5f, 0.5f, 0.5f); pose.translate(0f, 1.5f, 0f); }
            p.translateAndRotate(pose);
            LIMBS[i].set(pose.last().pose());
            pose.popPose();
            LIMB[i * 3] = p.xRot;
            LIMB[i * 3 + 1] = p.yRot;
            LIMB[i * 3 + 2] = p.zRot;
        }
        shells(d, cloth, light, overlay, color);
        if (drawn) return;                                                          // the second call is the glint, which needs the cloth only
        drawn = true;
        FollowerLookData look = d.look;
        int detail = FollowerLook.detail(wearer);
        float partial = Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false), age = wearer.tickCount + partial;
        MOVED.set(look, LIMB, age, Math.min(1f, wearer.walkAnimation.speed(partial)), detail < 2);
        for (int g = 0; g < look.groups(); g++) {
            float[] m = MOVED.m;
            int o = g * 12;
            AT[g].set(m[o], m[o + 4], m[o + 8], 0f, m[o + 1], m[o + 5], m[o + 9], 0f, m[o + 2], m[o + 6], m[o + 10], 0f, m[o + 3], m[o + 7], m[o + 11], 1f);
            LIMBS[look.limb(g)].mul(AT[g], AT[g]);
        }
        MultiBufferSource buffers = Minecraft.getInstance().renderBuffers().bufferSource();
        for (int r = 0; r < look.runs.length; r++) {
            FollowerLookData.Run run = look.runs[r];
            int count = d.upto[r][slot][detail];
            if (count == 0 || run.add && detail == 2) continue;
            int rgb = color;
            if (run.add) {
                float k = Mth.clamp(run.pulse.at(age), 0f, 1f);
                rgb = 0xFF000000 | (int) ((run.pulse.rgb() >> 16 & 255) * k) << 16 | (int) ((run.pulse.rgb() >> 8 & 255) * k) << 8 | (int) ((run.pulse.rgb() & 255) * k);
            }
            VertexConsumer vc = buffers.getBuffer(run.add ? SafeAdditive.additive(picture) : RenderType.entityCutoutNoCull(picture));
            int[] quads = d.quads[r][slot];
            for (int i = 0; i < count; i++) quad(d, run, quads[i], vc, rgb, light);
        }
    }

    private void quad(FollowerWornData d, FollowerLookData.Run r, int q, VertexConsumer vc, int rgb, int light) {
        int g = r.group[q], limb = d.look.limb(g);
        if (!limb(limb).visible) return;
        boolean lit = r.add || r.bright[q];
        if (lit) N.set(0f, 1f, 0f);
        else AT[g].transformDirection(r.normal[q * 3], r.normal[q * 3 + 1], r.normal[q * 3 + 2], N).normalize();
        float down = limb == FollowerFxData.HEAD ? d.down : 0f;
        for (int k = q * 20, end = k + 20; k < end; k += 5) {
            AT[g].transformPosition(d.x(limb, r.vertex[k]), r.vertex[k + 1] + down, r.vertex[k + 2], V);
            vc.addVertex(V.x, V.y, V.z, rgb, r.vertex[k + 3], r.vertex[k + 4], OverlayTexture.NO_OVERLAY, lit ? LightTexture.FULL_BRIGHT : light, N.x, N.y, N.z);
        }
    }

    private void shells(FollowerWornData d, VertexConsumer vc, int light, int overlay, int color) {
        for (int q = 0; q < d.slot.length; q++) {
            if (d.slot[q] != slot || !limb(d.limb[q]).visible) continue;
            Matrix4f at = LIMBS[d.limb[q]];
            at.transformDirection(d.normal[q * 3], d.normal[q * 3 + 1], d.normal[q * 3 + 2], N).normalize();
            for (int k = q * 20, end = k + 20; k < end; k += 5) {
                at.transformPosition(d.vertex[k], d.vertex[k + 1], d.vertex[k + 2], V);
                vc.addVertex(V.x, V.y, V.z, color, d.vertex[k + 3], d.vertex[k + 4], overlay, light, N.x, N.y, N.z);
            }
        }
    }
}
