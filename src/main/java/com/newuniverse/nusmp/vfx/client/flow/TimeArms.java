package com.newuniverse.nusmp.vfx.client.flow;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.newuniverse.nusmp.client.aura.DiveFirstPerson;
import com.newuniverse.nusmp.vfx.client.VfxInstance;
import com.newuniverse.nusmp.vfx.client.VfxManager;
import com.newuniverse.nusmp.vfx.client.VfxRenderContext;
import com.newuniverse.nusmp.vfx.client.VfxVertexBuffer;
import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;
import com.newuniverse.nusmp.vfx.client.layer.FollowerFxLayer;
import com.newuniverse.nusmp.vfx.client.layer.TimeMagicLayer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderArmEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import org.joml.Matrix4f;

import java.util.HashMap;
import java.util.Map;

/**
 * Time Acceleration: a ribbon of numerals round each arm that turns with it. A player's arms are taken from the model as it was posed for this frame, so the ribbons follow every swing; any other body gets
 * the swing of its walk; in first person the ribbon sits on the arm in the hand's own picture. Two ribbons, 146 faces, for one entity. No allocation per frame but the pose of a hand.
 */
public final class TimeArms {
    private TimeArms() {}

    /** Entity id -> its newest acceleration. */
    private static final Map<Integer, Worn> WORN = new HashMap<>();
    private static final class Worn {
        final VfxInstance inst;
        final Matrix4f left = new Matrix4f(), right = new Matrix4f();
        int frame = -9;
        Worn(VfxInstance inst) { this.inst = inst; }
    }
    private static final Matrix4f ARM = new Matrix4f();
    private static final MagicMesh HAND = new MagicMesh();
    private static final float PIXEL = 1 / 16f;

    /** A new acceleration began. */
    public static void start(VfxInstance inst) {
        WORN.values().removeIf(w -> w.inst.done());
        if (inst.payload.followEntity() >= 0 && FlowDraw.takes(inst)) WORN.put(inst.payload.followEntity(), new Worn(inst));
    }

    /** Called by the player layer: where the arms are in this frame. */
    public static void see(AbstractClientPlayer p, PlayerModel<?> model, PoseStack pose) {
        if (WORN.isEmpty()) return;
        Worn w = WORN.get(p.getId());
        if (w == null || w.inst.done()) return;
        arm(pose, model.leftArm, 1, w.left);
        arm(pose, model.rightArm, -1, w.right);
        w.frame = VfxManager.frame();
    }

    /** From the frame of the ribbon (the end of the hand at 0,0,0, the shoulder up along y) to where that arm is. */
    private static void arm(PoseStack pose, ModelPart part, int side, Matrix4f out) {
        pose.pushPose();
        part.translateAndRotate(pose);
        out.set(pose.last().pose()).translate(side * PIXEL, 10 * PIXEL, 0).rotateZ(Mth.PI);
        pose.popPose();
    }

    static void render(VfxInstance inst, VfxRenderContext ctx, VfxVertexBuffer buf, float t) {
        int id = inst.payload.followEntity();
        Worn w = WORN.get(id);
        if (w != null && w.inst != inst || FollowerFxLayer.ownEyes(inst)) return;       // an older one under the newest, or the hand shows it
        boolean posed = w != null && w.frame == VfxManager.frame() - 1;                  // bodies are drawn before the effects count the frame
        for (int side = -1; side <= 1; side += 2) {
            FlowDraw.draw(side < 0 ? FlowSpells.ACCEL_RIGHT : FlowSpells.ACCEL_LEFT, posed ? side < 0 ? w.right : w.left : walking(inst, ctx, side), ctx, buf, t, inst.duration, 1, 0, 1f);
        }
    }

    private static Matrix4f walking(VfxInstance inst, VfxRenderContext ctx, int side) {
        Vec3 at = inst.from(ctx);
        Entity e = ctx.level.getEntity(inst.payload.followEntity());
        float yaw = inst.followYaw(ctx), swing = e instanceof LivingEntity l
                ? Mth.cos(l.walkAnimation.position(ctx.partialTick) * 0.6662f + (side < 0 ? Mth.PI : 0)) * Math.min(1f, l.walkAnimation.speed(ctx.partialTick)) : 0;
        return ARM.translation((float) (at.x - ctx.camPos.x), (float) (at.y - ctx.camPos.y), (float) (at.z - ctx.camPos.z)).rotateY(Float.isNaN(yaw) ? 0 : -yaw * Mth.DEG_TO_RAD)
                .scale(e == null ? 1f : e.getBbHeight() / 1.8f).translate(side * 0.35f, 1.3f, 0).rotateX(swing).translate(0, -0.65f, 0).scale(0.9375f);
    }

    // ------------------------------------------------------------------ first person
    public static void onRenderArm(RenderArmEvent e) {
        if (e.getPlayer() == Minecraft.getInstance().player) hand(e.getPoseStack(), e.getMultiBufferSource(), e.getPlayer(), e.getArm());
    }

    /** A hand that holds something shows only that: the ribbon turns where the arm would be. */
    public static void onRenderHand(RenderHandEvent e) {
        AbstractClientPlayer p = Minecraft.getInstance().player;
        if (p == null || WORN.isEmpty() || e.getItemStack().isEmpty()) return;
        HumanoidArm arm = e.getHand() == InteractionHand.MAIN_HAND ? p.getMainArm() : p.getMainArm().getOpposite();
        PoseStack pose = e.getPoseStack();
        pose.pushPose();
        DiveFirstPerson.place(pose, arm == HumanoidArm.LEFT ? -1f : 1f, e.getSwingProgress(), e.getEquipProgress());
        hand(pose, e.getMultiBufferSource(), p, arm);
        pose.popPose();
    }

    /** The hand has its own picture, drawn after the world: the ribbon goes there as an ordinary see-through surface, with the first ribbon's texture (the same tile). */
    private static void hand(PoseStack pose, MultiBufferSource buffers, AbstractClientPlayer p, HumanoidArm which) {
        Worn w = WORN.isEmpty() ? null : WORN.get(p.getId());
        Minecraft mc = Minecraft.getInstance();
        if (w == null || w.inst.done() || !FlowDraw.takes(w.inst) || !(mc.getEntityRenderDispatcher().getRenderer(p) instanceof PlayerRenderer r)) return;
        boolean right = which == HumanoidArm.RIGHT;
        ModelPart part = right ? r.getModel().rightArm : r.getModel().leftArm;
        float ox = part.xRot, oy = part.yRot, oz = part.zRot;
        part.xRot = part.yRot = part.zRot = 0;
        arm(pose, part, right ? -1 : 1, ARM);
        part.xRot = ox; part.yRot = oy; part.zRot = oz;
        HAND.begin(0, 0, 3, 1, 0, 0, 0, 1, 0, 1, 1);
        (right ? FlowSpells.ACCEL_RIGHT : FlowSpells.ACCEL_LEFT).draw(HAND, w.inst.ageTicks(mc.getTimer().getGameTimeDeltaPartialTick(false)), w.inst.duration, 1, 0);
        VertexConsumer out = buffers.getBuffer(RenderType.entityTranslucent(TimeMagicLayer.BAND));
        for (int i = 0; i < HAND.quads(); i++) {
            if (HAND.tex[i] != MagicMesh.NUMERALS) continue;                              // the thin lines of light need the world's own shader
            for (int k = 0; k < 4; k++) {
                int v = i * 12 + k * 3;
                out.addVertex(ARM, HAND.pos[v], HAND.pos[v + 1], HAND.pos[v + 2]).setColor(HAND.col[i * 4 + k] | 0xFFFFFF).setUv(-HAND.uv[i * 8 + k * 2], 1 - HAND.uv[i * 8 + k * 2 + 1])      // your own arm points away from you: turned round, so that you can read it
                       
                        .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0, 1, 0);
            }
        }
    }

    /** Leaving a world. */
    public static void clear() { WORN.clear(); }
}
