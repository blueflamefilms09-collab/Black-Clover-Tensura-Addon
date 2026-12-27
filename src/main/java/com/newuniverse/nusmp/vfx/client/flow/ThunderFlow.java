package com.newuniverse.nusmp.vfx.client.flow;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexSorting;
import com.newuniverse.nusmp.vfx.SolidSpells;
import com.newuniverse.nusmp.vfx.VfxShape;
import com.newuniverse.nusmp.vfx.client.VfxInstance;
import com.newuniverse.nusmp.vfx.client.VfxManager;
import com.newuniverse.nusmp.vfx.client.VfxRenderContext;
import com.newuniverse.nusmp.vfx.client.VfxVertexBuffer;
import com.newuniverse.nusmp.vfx.client.layer.FollowerFxLayer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.HashMap;
import java.util.Map;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.smooth;

/**
 * Puts {@link ThunderAwakening} into the world for {@code BlackThunderLayer}: where it stands, how much room it has, the darkened light, the cat's arms and the sound. {@code visual.flowingMagic} off = the layer draws its older look.
 * Cost: at most 2,600 faces for the first awakening of a frame, half the detail for the next two, a fifth for the rest; about 580 for an aura (the first four), then less; both less with the distance. Render thread only.
 */
public final class ThunderFlow {
    private ThunderFlow() {}

    /** One awakening: the ground it stands on, which way it looks, how large it can be here, and how far ahead your own eyes see it. */
    private record Stage(VfxInstance inst, Vec3 ground, float yaw, float scale, float ahead) {}
    /** The aura an entity wears: its newest packet, since when, and when it was last drawn. */
    private static final class Worn { VfxInstance inst; float since, seen = -100; }

    private static final Map<Integer, Stage> STAGES = new HashMap<>();
    private static final Map<Integer, Worn> WORN = new HashMap<>();
    private static final SoundEvent SOUND = SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("anime_multiverse", "black_cat.awaken"));
    private static final Matrix4f AT = new Matrix4f(), BACK = new Matrix4f(), FLAT = new Matrix4f();
    private static final Vector3f CAT = new Vector3f();
    private static final float OWN_TURN = 2.45f, OWN_BOW = 0.45f, DARK = 0.52f;
    private static int frame, stages, auras;

    public static boolean takes(VfxShape s) { return (s == VfxShape.BLACK_THUNDER_BURST || s == VfxShape.BLACK_THUNDER_AURA) && SolidSpells.flowing(); }
    public static void clear() { STAGES.clear(); WORN.clear(); }
    public static int planCost(VfxShape s, double distance) { return s == VfxShape.BLACK_THUNDER_BURST ? FlowDraw.planCost(distance) : distance > 48 ? 700 : 2400; }

    public static void spawn(VfxInstance inst) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null || !takes(inst.shape)) return;
        int id = inst.payload.followEntity();
        if (inst.shape == VfxShape.BLACK_THUNDER_AURA) {
            WORN.values().removeIf(w -> w.inst.done());
            WORN.computeIfAbsent(id, k -> new Worn()).inst = inst;
            return;
        }
        STAGES.values().removeIf(s -> s.inst.done());
        Stage s = stage(level, inst);
        STAGES.put(id, s);
        level.playLocalSound(s.ground.x, s.ground.y + 2, s.ground.z, SOUND, SoundSource.PLAYERS, 2f, 1f, false);
    }

    /** Four short looks round the place, once for each awakening: the ground under it, the ceiling (a low one makes all of it smaller) and the wall ahead. */
    private static Stage stage(ClientLevel level, VfxInstance inst) {
        Vec3 at = inst.payload.from(), way = inst.payload.to().subtract(at);
        float yaw = (float) Math.atan2(way.x, way.z);
        Vec3 ground = new Vec3(at.x, at.y + 0.1 - free(level, at.add(0, 0.1, 0), new Vec3(0, -1, 0), 3, 0.1), at.z);
        float scale = Math.clamp((float) free(level, ground.add(0, 0.5, 0), new Vec3(0, 1, 0), 6.5, 6.5) / 6f, 0.4f, 1f);
        float ahead = Math.clamp((float) free(level, ground.add(0, 1.6 * scale, 0), new Vec3(Math.sin(yaw), 0, Math.cos(yaw)), 9, 9) - 2.2f * scale, 1.5f, 6.6f * scale);
        return new Stage(inst, ground, yaw, scale, ahead);
    }
    private static double free(ClientLevel level, Vec3 from, Vec3 way, double far, double none) {
        HitResult hit = level.clip(new ClipContext(from, from.add(way.scale(far)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, CollisionContext.empty()));
        return hit.getType() == HitResult.Type.MISS ? none : hit.getLocation().distanceTo(from);
    }

    /** Draws the effect and says so, or false = the layer draws its older look. */
    public static boolean render(VfxInstance inst, VfxRenderContext ctx, VfxVertexBuffer buf) {
        if (!takes(inst.shape)) return false;
        if (frame != VfxManager.frame()) { frame = VfxManager.frame(); stages = auras = 0; }
        int id = inst.payload.followEntity();
        Stage s = STAGES.get(id);
        boolean own = FollowerFxLayer.ownEyes(inst);
        if (inst.shape == VfxShape.BLACK_THUNDER_AURA) { aura(inst, ctx, buf, WORN.get(id), s, own); return true; }
        if (s == null || s.inst != inst) return true;                                              // called again before it was over: the newer one is drawn
        float t = inst.ageTicks(ctx.partialTick);
        AT.translation((float) (s.ground.x - ctx.camPos.x), (float) (s.ground.y - ctx.camPos.y), (float) (s.ground.z - ctx.camPos.z)).rotateY(s.yaw);
        if (own) AT.translate(0, 0, s.ahead).rotateY(OWN_TURN);                                     // over your own head you would see none of it
        AT.scale(s.scale);
        Vec3 now = inst.from(ctx);
        CAT.set(0);
        if (now.distanceToSqr(s.ground) < 32 * 32) AT.invertAffine(BACK).transformPosition((float) (now.x - ctx.camPos.x), (float) (now.y - ctx.camPos.y), (float) (now.z - ctx.camPos.z), CAT);
        int nth = stages++;
        FlowDraw.begin(AT, ctx, 1f, ctx.detail * (nth == 0 ? 1f : nth < 3 ? 0.5f : 0.2f) * far(s.ground.distanceTo(ctx.camPos)));
        ThunderAwakening.bow = own ? OWN_BOW : 0;
        ThunderAwakening.draw(FlowDraw.MESH, t, CAT.x, CAT.y, CAT.z);
        FlowDraw.put(AT, buf);
        return true;
    }
    private static float far(double d) { return d < 32 ? 1f : d < 56 ? 0.5f : 0.25f; }

    /** One a second is sent; the clock of the world joins them without a jump, and only the newest is drawn. */
    private static void aura(VfxInstance inst, VfxRenderContext ctx, VfxVertexBuffer buf, Worn w, Stage s, boolean own) {
        if (w == null || w.inst != inst) return;
        if (s != null && !s.inst.done() && s.inst.ageTicks(ctx.partialTick) < ThunderAwakening.AURA) return;      // the tiger has not come down yet
        float now = ctx.level.getGameTime() % 24000 + ctx.partialTick;
        if (Math.abs(now - w.seen) > 10) w.since = now;
        w.seen = now;
        float on = Math.min(smooth((now - w.since) / 8), Math.clamp((inst.duration - inst.ageTicks(ctx.partialTick)) / 4, 0f, 1f));
        Vec3 at = inst.from(ctx);
        AT.translation((float) (at.x - ctx.camPos.x), (float) (at.y - ctx.camPos.y), (float) (at.z - ctx.camPos.z));
        if (own) AT.rotateY((float) Math.atan2(ctx.camRight.z, -ctx.camRight.x));                  // the way you look
        if (ctx.level.getEntity(inst.payload.followEntity()) instanceof LivingEntity e) AT.scale(e.getScale());
        int nth = auras++;
        FlowDraw.begin(AT, ctx, 1f, ctx.detail * (nth < 4 ? 1f : nth < 8 ? 0.5f : 0.2f) * far(at.distanceTo(ctx.camPos)));
        ThunderAwakening.aura(FlowDraw.MESH, now, on, own);
        FlowDraw.put(AT, buf);
    }

    /** How much of the light is gone for somebody at {@code cam}, 0..{@link #DARK}. */
    private static float dark(Vec3 cam, float partial) {
        ClientLevel level = Minecraft.getInstance().level;
        if (STAGES.isEmpty() || level == null || !SolidSpells.flowing()) return 0;
        float dark = 0;
        for (Stage s : STAGES.values()) if (!s.inst.done()) dark = Math.max(dark, ThunderAwakening.gloom(s.inst.ageTicks(partial)) * Math.clamp((float) (56 - s.ground.distanceTo(cam)) / 24, 0f, 1f));
        return dark * DARK * (0.5f + 0.5f * Math.clamp((level.getSkyDarken(1f) - 0.2f) / 0.6f, 0f, 1f));
    }
    /** The clouds of the game are drawn after the dark sheet: they take their share here (StormCloudMixin). */
    public static Vec3 clouds(Vec3 color, float partial) {
        float dark = STAGES.isEmpty() ? 0 : dark(Minecraft.getInstance().gameRenderer.getMainCamera().getPosition(), partial);
        return dark < 0.01f ? color : color.scale(1 - dark);
    }

    /** The light goes while the storm gathers: one dark sheet over the world, drawn before the effects so that they keep their light. Less at night, and only near it. */
    public static void darken(Vec3 cam, float partial) {
        float dark = dark(cam, partial);
        if (dark < 0.01f) return;
        int c = (int) (dark * 255) << 24 | 0x05030B;
        RenderSystem.backupProjectionMatrix();
        RenderSystem.setProjectionMatrix(FLAT, VertexSorting.ORTHOGRAPHIC_Z);
        var view = RenderSystem.getModelViewStack();
        view.pushMatrix(); view.identity(); RenderSystem.applyModelViewMatrix();
        RenderSystem.setShaderColor(1, 1, 1, 1);
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        RenderSystem.enableBlend(); RenderSystem.defaultBlendFunc(); RenderSystem.disableDepthTest(); RenderSystem.depthMask(false); RenderSystem.disableCull();
        var b = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        b.addVertex(-1, -1, 0).setColor(c); b.addVertex(1, -1, 0).setColor(c); b.addVertex(1, 1, 0).setColor(c); b.addVertex(-1, 1, 0).setColor(c);
        BufferUploader.drawWithShader(b.buildOrThrow());
        RenderSystem.enableCull(); RenderSystem.depthMask(true); RenderSystem.enableDepthTest(); RenderSystem.disableBlend();
        view.popMatrix(); RenderSystem.applyModelViewMatrix();
        RenderSystem.restoreProjectionMatrix();
        float[] fog = RenderSystem.getShaderFogColor();                                            // what the game draws after this (far clouds, rain) fades into the dark as well; it sets the colour anew every frame
        RenderSystem.setShaderFogColor(fog[0] * (1 - dark) + 0.02f * dark, fog[1] * (1 - dark) + 0.01f * dark, fog[2] * (1 - dark) + 0.04f * dark);
    }

    /** After every other animation: the cat draws its arms in while the storm gathers and throws them open at the roar. A blow in progress keeps its own swing. */
    public static void pose(PlayerModel<?> m, Entity e) {
        if (STAGES.isEmpty() || m.attackTime > 0) return;
        Stage s = STAGES.get(e.getId());
        Minecraft mc = Minecraft.getInstance();
        if (s == null || s.inst.done() || !SolidSpells.flowing() || e == mc.player && mc.options.getCameraType().isFirstPerson()) return;      // the own-view hand borrows this model
        float t = s.inst.ageTicks(mc.getTimer().getGameTimeDeltaPartialTick(false));
        float gather = smooth(t / 12) * (1 - smooth((t - 41) / 4)), burst = smooth((t - 42) / 3.5f) * (1 - smooth((t - 62) / 12)), k = Math.min(1, gather + burst);
        float shiver = gather * smooth((t - 18) / 14) * 0.025f * (float) Math.sin(t * 4), arm = -(0.55f * gather + 0.35f * burst + shiver), out = 0.20f + 0.30f * gather + 1.05f * burst + shiver;
        m.rightArm.xRot += (arm - m.rightArm.xRot) * k; m.rightArm.yRot *= 1 - k; m.rightArm.zRot += (out - m.rightArm.zRot) * k;
        m.leftArm.xRot += (arm - m.leftArm.xRot) * k; m.leftArm.yRot *= 1 - k; m.leftArm.zRot += (-out - m.leftArm.zRot) * k;
        m.head.xRot += 0.32f * gather - 0.55f * burst;
        m.hat.copyFrom(m.head); m.rightSleeve.copyFrom(m.rightArm); m.leftSleeve.copyFrom(m.leftArm);
    }
}
