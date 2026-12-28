package com.newuniverse.nusmp.vfx.client.flow;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.newuniverse.nusmp.client.aura.DiveFirstPerson;
import com.newuniverse.nusmp.vfx.VfxShape;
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
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderArmEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.HashMap;
import java.util.Map;

/**
 * Time Acceleration: a ribbon of numerals round each arm that turns with it. A player's arms are taken from the model as it was posed for this frame, so the ribbons follow every swing; any other body gets
 * the swing of its walk; in first person the ribbon sits on the arm in the hand's own picture. Two ribbons, 146 faces, for one entity. No allocation per frame but the pose of a hand.
 * The worn pieces of {@link MagicWear} sit on the body the same way: the blades of Slash Magic (344 faces) and Thunder God's Gloves (under 900) on the arms, his Boots (under 700) on the legs.
 */
public final class TimeArms {
    private TimeArms() {}

    private static final int RIBBON = 0, BLADES = 1, GLOVES = 2, BOOTS = 3, KINDS = 4;
    /** Entity id and kind -> what it wears; of two of a kind the one that lasts longer. */
    private static final Map<Integer, Worn> WORN = new HashMap<>();
    private static final class Worn {
        final VfxInstance inst;
        final Matrix4f left = new Matrix4f(), right = new Matrix4f();
        final float before;                                                             // ticks it was worn already when this cast renewed it: it does not grow a second time
        int frame = -9;
        Worn(VfxInstance inst, float before) { this.inst = inst; this.before = before; }
    }
    private static final Matrix4f ARM = new Matrix4f(), BACK = new Matrix4f();
    private static final Vector3f EYE = new Vector3f(), RIGHT = new Vector3f(), UP = new Vector3f();
    private static final MagicMesh HAND = new MagicMesh();
    private static final float PIXEL = 1 / 16f;
    private static final ResourceLocation WHITE = ResourceLocation.withDefaultNamespace("textures/misc/white.png");

    /** A new acceleration began. */
    public static void start(VfxInstance inst) {
        WORN.values().removeIf(w -> w.inst.done());
        if (inst.payload.followEntity() < 0 || !FlowDraw.takes(inst)) return;
        int kind = kind(inst), key = inst.payload.followEntity() * KINDS + kind;
        Worn old = WORN.get(key);
        if (old == null || old.inst.duration - old.inst.ageTicks(0) <= inst.duration) WORN.put(key, new Worn(inst, old == null || kind == RIBBON ? 0 : old.before + old.inst.ageTicks(0)));
    }

    private static int kind(VfxInstance inst) { return switch (inst.shape) { case SLASH_BLADES -> BLADES; case THUNDER_GLOVES -> GLOVES; case THUNDER_BOOTS -> BOOTS; default -> RIBBON; }; }

    /** Called by the player layer: where the arms are in this frame. */
    public static void see(AbstractClientPlayer p, PlayerModel<?> model, PoseStack pose) {
        if (WORN.isEmpty()) return;
        for (int kind = 0; kind < KINDS; kind++) {
            Worn w = WORN.get(p.getId() * KINDS + kind);
            if (w == null || w.inst.done()) continue;
            limb(pose, kind == BOOTS ? model.leftLeg : model.leftArm, 1, kind, p, w.left);
            limb(pose, kind == BOOTS ? model.rightLeg : model.rightArm, -1, kind, p, w.right);
            w.frame = VfxManager.frame();
        }
    }

    /** The frame of a worn piece: the end of the hand or the sole at 0, up along y, the front of the limb along z, outwards = side * x. Over armour it is wider: a sleeve of armour stands a pixel off the arm. */
    private static void limb(PoseStack pose, ModelPart part, int side, int kind, Entity e, Matrix4f out) {
        if (kind == BOOTS) {
            pose.pushPose();
            part.translateAndRotate(pose);
            out.set(pose.last().pose()).translate(0, 12 * PIXEL, 0).rotateZ(Mth.PI);
            pose.popPose();
        } else arm(pose, part, side, out);
        if (kind != RIBBON) wide(out.rotateY(Mth.PI), kind, e);                          // the front of a model is -z
    }

    private static Matrix4f wide(Matrix4f at, int kind, Entity e) {
        if (kind == RIBBON || !(e instanceof LivingEntity l) || l.getItemBySlot(kind == BOOTS ? EquipmentSlot.FEET : EquipmentSlot.CHEST).isEmpty()) return at;
        return at.scale(1.42f, 1, kind == BLADES ? 1 : 1.42f);
    }

    /** From the frame of the ribbon (the end of the hand at 0,0,0, the shoulder up along y) to where that arm is. */
    private static void arm(PoseStack pose, ModelPart part, int side, Matrix4f out) {
        pose.pushPose();
        part.translateAndRotate(pose);
        out.set(pose.last().pose()).translate(side * PIXEL, 10 * PIXEL, 0).rotateZ(Mth.PI);
        pose.popPose();
    }

    static void render(VfxInstance inst, VfxRenderContext ctx, VfxVertexBuffer buf, float t) {
        int kind = kind(inst);
        Worn w = WORN.get(inst.payload.followEntity() * KINDS + kind);
        if (w != null && w.inst != inst || FollowerFxLayer.ownEyes(inst)) return;       // an older one under the newest, or the hand shows it
        boolean posed = w != null && w.frame == VfxManager.frame() - 1;                  // bodies are drawn before the effects count the frame
        for (int side = -1; side <= 1; side += 2) {
            float before = w == null ? 0 : w.before;
            FlowDraw.draw(spell(kind, side < 0), posed ? side < 0 ? w.right : w.left : walking(inst, ctx, side, kind), ctx, buf, t + before, inst.duration + before, 1, 0, 1f);
        }
    }

    private static FlowSpells spell(int kind, boolean right) {
        return switch (kind) {
            case BLADES -> right ? FlowSpells.SCYTHE_RIGHT : FlowSpells.SCYTHE_LEFT;
            case GLOVES -> right ? FlowSpells.GLOVE_RIGHT : FlowSpells.GLOVE_LEFT;
            case BOOTS -> right ? FlowSpells.BOOT_RIGHT : FlowSpells.BOOT_LEFT;
            default -> right ? FlowSpells.ACCEL_RIGHT : FlowSpells.ACCEL_LEFT;
        };
    }

    private static Matrix4f walking(VfxInstance inst, VfxRenderContext ctx, int side, int kind) {
        Vec3 at = inst.from(ctx);
        Entity e = ctx.level.getEntity(inst.payload.followEntity());
        float yaw = inst.followYaw(ctx), swing = e instanceof LivingEntity l
                ? Mth.cos(l.walkAnimation.position(ctx.partialTick) * 0.6662f + (side < 0 ? Mth.PI : 0)) * Math.min(1f, l.walkAnimation.speed(ctx.partialTick)) : 0;
        ARM.translation((float) (at.x - ctx.camPos.x), (float) (at.y - ctx.camPos.y), (float) (at.z - ctx.camPos.z)).rotateY(Float.isNaN(yaw) ? 0 : -yaw * Mth.DEG_TO_RAD)
                .scale(e == null ? 1f : e.getBbHeight() / 1.8f);
        if (kind == BOOTS) ARM.translate(side * 0.119f, 0.703f, 0).rotateX(-1.4f * swing).translate(0, -0.703f, 0);          // a leg swings against the arm of its side
        else ARM.translate(side * 0.35f, 1.3f, 0).rotateX(swing).translate(0, -0.65f, 0);
        return wide(ARM.scale(0.9375f), kind, e);
    }

    // ------------------------------------------------------------------ first person
    public static void onRenderArm(RenderArmEvent e) {
        if (e.getPlayer() == Minecraft.getInstance().player) hand(e.getPoseStack(), e.getMultiBufferSource(), e.getPlayer(), e.getArm());
    }

    /** A hand that holds something shows only that: the ribbon turns where the arm would be. */
    public static void onRenderHand(RenderHandEvent e) {
        AbstractClientPlayer p = Minecraft.getInstance().player;
        if (p == null || WORN.isEmpty() || e.getItemStack().isEmpty() && (e.getHand() == InteractionHand.MAIN_HAND || !WORN.containsKey(p.getId() * KINDS + BLADES) && !WORN.containsKey(p.getId() * KINDS + GLOVES))) return;      // the empty main hand shows its arm; the other one only its blade or glove
        HumanoidArm arm = e.getHand() == InteractionHand.MAIN_HAND ? p.getMainArm() : p.getMainArm().getOpposite();
        PoseStack pose = e.getPoseStack();
        pose.pushPose();
        DiveFirstPerson.place(pose, arm == HumanoidArm.LEFT ? -1f : 1f, e.getSwingProgress(), e.getEquipProgress());
        hand(pose, e.getMultiBufferSource(), p, arm);
        pose.popPose();
    }

    /** The hand has its own picture, drawn after the world: the ribbon goes there as an ordinary see-through surface, with the first ribbon's texture (the same tile). */
    private static void hand(PoseStack pose, MultiBufferSource buffers, AbstractClientPlayer p, HumanoidArm which) {
        if (WORN.isEmpty()) return;
        for (int kind = RIBBON; kind <= GLOVES; kind++) hand(pose, buffers, p, which, WORN.get(p.getId() * KINDS + kind));
    }

    private static void hand(PoseStack pose, MultiBufferSource buffers, AbstractClientPlayer p, HumanoidArm which, Worn w) {
        Minecraft mc = Minecraft.getInstance();
        if (w == null || w.inst.done() || !FlowDraw.takes(w.inst) || !(mc.getEntityRenderDispatcher().getRenderer(p) instanceof PlayerRenderer r)) return;
        int kind = kind(w.inst);
        boolean right = which == HumanoidArm.RIGHT, gear = kind != RIBBON;
        ModelPart part = right ? r.getModel().rightArm : r.getModel().leftArm;
        float ox = part.xRot, oy = part.yRot, oz = part.zRot;
        part.xRot = part.yRot = part.zRot = 0;
        limb(pose, part, right ? -1 : 1, kind, null, ARM);                              // no armour is drawn on your own hand
        if (kind == GLOVES) ARM.rotateY(Mth.PI);                                         // before your own eyes the front of the arm points at the other arm: palms and claws face each other, thumbs up
        part.xRot = ox; part.yRot = oy; part.zRot = oz;
        if (gear) {                                                                     // what turns to the eye needs to know where it is: the picture of the hand is drawn from 0,0,0
            ARM.invertAffine(BACK).getTranslation(EYE);
            BACK.transformDirection(1, 0, 0, RIGHT).normalize();
            BACK.transformDirection(0, 1, 0, UP).normalize();
            HAND.begin(EYE.x, EYE.y, EYE.z, RIGHT.x, RIGHT.y, RIGHT.z, UP.x, UP.y, UP.z, 1, 1);
        } else HAND.begin(0, 0, 3, 1, 0, 0, 0, 1, 0, 1, 1);
        spell(kind, right).draw(HAND, w.before + w.inst.ageTicks(mc.getTimer().getGameTimeDeltaPartialTick(false)), w.before + w.inst.duration, 1, 0);
        VertexConsumer out = buffers.getBuffer(RenderType.entityTranslucent(gear ? WHITE : TimeMagicLayer.BAND));
        for (int i = 0; i < HAND.quads(); i++) {
            if (gear ? HAND.add[i] && HAND.tex[i] != MagicMesh.RIBBON : HAND.tex[i] != MagicMesh.NUMERALS) continue;                              // the thin lines of light need the world's own shader
            for (int k = 0; k < 4; k++) {
                int v = i * 12 + k * 3;
                out.addVertex(ARM, HAND.pos[v], HAND.pos[v + 1], HAND.pos[v + 2]).setColor(gear ? HAND.col[i * 4 + k] : HAND.col[i * 4 + k] | 0xFFFFFF).setUv(-HAND.uv[i * 8 + k * 2], 1 - HAND.uv[i * 8 + k * 2 + 1])      // your own arm points away from you: turned round, so that you can read it
                       
                        .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0, 1, 0);
            }
        }
    }

    /** Leaving a world. */
    public static void clear() { WORN.clear(); }
}
