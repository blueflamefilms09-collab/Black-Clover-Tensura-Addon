package com.newuniverse.nusmp.client.ofa;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.resources.PlayerSkin;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import org.joml.Matrix4f;

import java.util.HashMap;
import java.util.Map;

/** The glowing outline of Gearshift, Overdrive, Deku Overlay and the Fa Jin legs, drawn on the player model itself so it follows every limb. 72 bars (432 quads) for a glowing player, nothing for others. */
@EventBusSubscriber(modid = "anime_multiverse", value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class OfaGlowLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    public static final int GEAR = 0, DRIVE = 1, OVERLAY = 2, FAJIN = 3, FAJIN_FULL = 4;
    /** entity id -> the time each glow is seen until; at most one entry per player in sight. */
    private static final Map<Integer, long[]> SEEN = new HashMap<>();

    private OfaGlowLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent) { super(parent); }

    /** Called while one of the server's body effects on this entity is being drawn. */
    public static void glow(int entity, int kind) {
        var level = Minecraft.getInstance().level;
        if (level == null) return;
        if (SEEN.size() > 64) SEEN.clear();
        SEEN.computeIfAbsent(entity, i -> new long[5])[kind] = level.getGameTime() + 2;
    }

    @SubscribeEvent
    public static void layers(EntityRenderersEvent.AddLayers e) {
        for (PlayerSkin.Model skin : e.getSkins()) {
            if (e.getSkin(skin) instanceof LivingEntityRenderer<?, ?> r) {
                @SuppressWarnings("unchecked") var renderer = (LivingEntityRenderer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>>) r;
                renderer.addLayer(new OfaGlowLayer(renderer));
            }
        }
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer p, float swing, float amount, float partial, float age, float yaw, float pitch) {
        long[] until = SEEN.get(p.getId());
        if (until == null || p.isInvisible()) return;
        long now = p.level().getGameTime();
        boolean drive = now <= until[DRIVE], overlay = now <= until[OVERLAY], gear = now <= until[GEAR], legs = now <= until[FAJIN] || now <= until[FAJIN_FULL];
        if (!drive && !overlay && !gear && !legs) return;
        var m = getParentModel();
        VertexConsumer out = buffers.getBuffer(RenderType.debugQuads());
        float t = drive ? 0.3f : 0.2f;                                       // half thickness in model pixels
        int blue = drive ? 0xFF7FD4FF : overlay ? 0xFF4FE0C8 : 0xFF2F8CFF;
        if (drive || overlay || gear) {
            box(pose, out, m.head, -4, -8, -4, 4, 0, 4, t, blue);
            box(pose, out, m.body, -4, 0, -2, 4, 12, 2, t, blue);
            box(pose, out, m.rightArm, -3, -2, -2, 1, 10, 2, t, drive ? 0xFFFF3A2E : blue);   // Overdrive: one arm burns red
            box(pose, out, m.leftArm, -1, -2, -2, 3, 10, 2, t, blue);
        }
        int leg = legs ? 0xFFFF3A2E : blue;                                  // Fa Jin: red legs
        box(pose, out, m.rightLeg, -2, 0, -2, 2, 12, 2, legs ? 0.4f : t, leg);
        box(pose, out, m.leftLeg, -2, 0, -2, 2, 12, 2, legs ? 0.4f : t, leg);
        if (overlay) {                                                       // Deku Overlay: jagged black stripes over the suit and a jaw mask with teeth
            stripes(pose, out, m.body, -4.6f, -2.6f, 4.6f, 2.6f, 1.5f, 10);
            stripes(pose, out, m.rightArm, -3.6f, -2.6f, 1.6f, 2.6f, 0, 9);
            stripes(pose, out, m.leftArm, -1.6f, -2.6f, 3.6f, 2.6f, 0, 9);
            stripes(pose, out, m.rightLeg, -2.6f, -2.6f, 2.6f, 2.6f, 1.5f, 11);
            stripes(pose, out, m.leftLeg, -2.6f, -2.6f, 2.6f, 2.6f, 1.5f, 11);
            pose.pushPose();
            m.head.translateAndRotate(pose);
            Matrix4f at = pose.last().pose();
            bar(at, out, -4.6f, -2.8f, -5.2f, 4.6f, 0.6f, -3.6f, 0xFF12161C);
            for (int i = -3; i <= 3; i += 2) bar(at, out, i - 0.5f, -2.2f, -5.35f, i + 0.5f, -0.6f, -5.2f, 0xFFEFFFF4);
            pose.popPose();
        }
        if (legs) for (ModelPart part : new ModelPart[]{m.rightLeg, m.leftLeg}) {   // and a see-through skin of the same colour over each leg
            pose.pushPose();
            part.translateAndRotate(pose);
            boolean full = now <= until[FAJIN_FULL];                                  // red legs; at full only the boots turn white
            bar(pose.last().pose(), out, -3.3f, 0, -3.3f, 3.3f, full ? 8 : 13.1f, 3.3f, 0xA0FF3A2E);
            if (full) bar(pose.last().pose(), out, -3.4f, 8, -3.4f, 3.4f, 13.2f, 3.4f, 0xD0FFF0E0);
            pose.popPose();
        }
    }

    /** Three uneven black bands round a part, between heights y and y + tall. */
    private static void stripes(PoseStack pose, VertexConsumer out, ModelPart part, float x0, float z0, float x1, float z1, float y, float tall) {
        pose.pushPose();
        part.translateAndRotate(pose);
        Matrix4f at = pose.last().pose();
        for (int i = 0; i < 3; i++) {
            float top = y + tall * (i + 0.2f) / 3, mid = (x0 + x1) / 2;
            bar(at, out, x0, top, z0, mid, top + 1.1f, z1, 0xE012161C);
            bar(at, out, mid, top + 0.9f, z0, x1, top + 2f, z1, 0xE012161C);      // the step makes it jagged
        }
        pose.popPose();
    }

    /** The twelve edges of a part's box, a little outside the skin. */
    private static void box(PoseStack pose, VertexConsumer out, ModelPart part, float x0, float y0, float z0, float x1, float y1, float z1, float t, int argb) {
        pose.pushPose();
        part.translateAndRotate(pose);
        Matrix4f at = pose.last().pose();
        float g = 0.4f;
        x0 -= g; y0 -= g; z0 -= g; x1 += g; y1 += g; z1 += g;
        for (float y : new float[]{y0, y1}) for (float z : new float[]{z0, z1}) bar(at, out, x0 - t, y - t, z - t, x1 + t, y + t, z + t, argb);
        for (float x : new float[]{x0, x1}) for (float z : new float[]{z0, z1}) bar(at, out, x - t, y0 - t, z - t, x + t, y1 + t, z + t, argb);
        for (float x : new float[]{x0, x1}) for (float y : new float[]{y0, y1}) bar(at, out, x - t, y - t, z0 - t, x + t, y + t, z1 + t, argb);
        pose.popPose();
    }

    private static void bar(Matrix4f at, VertexConsumer out, float x0, float y0, float z0, float x1, float y1, float z1, int argb) {
        x0 /= 16; y0 /= 16; z0 /= 16; x1 /= 16; y1 /= 16; z1 /= 16;
        quad(at, out, argb, x0, y0, z0, x1, y0, z0, x1, y1, z0, x0, y1, z0);
        quad(at, out, argb, x0, y0, z1, x0, y1, z1, x1, y1, z1, x1, y0, z1);
        quad(at, out, argb, x0, y0, z0, x0, y1, z0, x0, y1, z1, x0, y0, z1);
        quad(at, out, argb, x1, y0, z0, x1, y0, z1, x1, y1, z1, x1, y1, z0);
        quad(at, out, argb, x0, y0, z0, x0, y0, z1, x1, y0, z1, x1, y0, z0);
        quad(at, out, argb, x0, y1, z0, x1, y1, z0, x1, y1, z1, x0, y1, z1);
    }

    private static void quad(Matrix4f at, VertexConsumer out, int argb, float... v) {
        for (int i = 0; i < 12; i += 3) out.addVertex(at, v[i], v[i + 1], v[i + 2]).setColor(argb);
    }
}
