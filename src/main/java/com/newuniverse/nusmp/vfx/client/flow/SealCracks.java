package com.newuniverse.nusmp.vfx.client.flow;

import static com.newuniverse.nusmp.vfx.client.flow.SealingSpells.*;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.common.NeoForge;

/**
 * The crack sigils a seal draws on a body: they run out from the heart over the whole of it and back again. On a humanoid model they are a layer of its own renderer, so they turn, walk and swing with it (24 faces);
 * every other body wears the picture once on its front and once on its back (2 faces). The server names the body ({@code VfxSpawn.body}); newLooks.sealing off = nothing arrives here. Render thread only.
 */
public final class SealCracks {
    private SealCracks() {}

    private record Mark(long since, int ticks, int argb) {}
    private static final Map<Integer, Mark> MARKS = new HashMap<>();
    private static final int MOST = 32;
    private static net.minecraft.world.level.Level where;
    /** When the last of them is over. */
    private static long until;

    private static final ResourceLocation SHEET = ResourceLocation.fromNamespaceAndPath("anime_multiverse", "textures/particle/magic_own_sealing.png");
    /** The heart in a model's pixels under its neck. */
    private static final float HEART_Y = 6;
    private static final float[] F = new float[8];

    public static void on(int entity, long now, int ticks, int argb) {
        var level = Minecraft.getInstance().level;
        if (where != level) { where = level; MARKS.clear(); until = 0; }
        until = Math.max(until, now + ticks);
        MARKS.values().removeIf(m -> now >= m.since + m.ticks);
        if (MARKS.size() < MOST || MARKS.containsKey(entity)) MARKS.put(entity, new Mark(now, ticks, SealingSpells.line(argb)));
    }

    private static Mark of(LivingEntity e, float now) {
        if (MARKS.isEmpty() || where != e.level()) return null;
        Mark m = MARKS.get(e.getId());
        return m == null || now >= m.since + m.ticks || e.isInvisible() || e.isDeadOrDying() ? null : m;
    }

    // ------------------------------------------------------------------ registration
    public static void init(IEventBus modBus) {
        modBus.addListener(SealCracks::layers);
        NeoForge.EVENT_BUS.addListener(SealCracks::others);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void layers(EntityRenderersEvent.AddLayers event) {
        for (var skin : event.getSkins()) if (event.getSkin(skin) instanceof LivingEntityRenderer r) r.addLayer(new Layer(r));
        for (var type : event.getEntityTypes()) if (type != EntityType.PLAYER) humanoid(event, type);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static <E extends Entity> void humanoid(EntityRenderersEvent.AddLayers event, EntityType<E> type) {
        try {
            if (event.getRenderer(type) instanceof LivingEntityRenderer r && r.getModel() instanceof HumanoidModel) r.addLayer(new Layer(r));
        } catch (RuntimeException | LinkageError odd) { /* a renderer that cannot take a layer is left as it is */ }
    }

    // ------------------------------------------------------------------ on a humanoid model
    private static final RandomSource FIRST = RandomSource.create(0);
    private static final Map<ModelPart, java.util.Optional<ModelPart.Cube>> CUBES = new WeakHashMap<>();
    private static ModelPart.Cube cube(ModelPart part) {
        var c = CUBES.get(part);
        if (c == null) {
            ModelPart.Cube found = null;
            try { found = part.getRandomCube(FIRST); } catch (RuntimeException none) { /* a part without a box of its own */ }
            CUBES.put(part, c = java.util.Optional.ofNullable(found));
        }
        return c.orElse(null);
    }

    static final class Layer<T extends LivingEntity, M extends HumanoidModel<T>> extends RenderLayer<T, M> {
        Layer(RenderLayerParent<T, M> parent) { super(parent); }

        @Override public void render(PoseStack pose, MultiBufferSource buffers, int light, T e, float swing, float swingAmount, float partial, float age, float headYaw, float headPitch) {
            if (MARKS.isEmpty() || e.isBaby()) return;
            Mark m = of(e, e.level().getGameTime() + partial);
            if (m == null) return;
            float reach = reach(e.level().getGameTime() + partial - m.since, m.ticks);
            if (reach < 0.02f) return;
            VertexConsumer to = buffers.getBuffer(com.newuniverse.nusmp.client.SafeAdditive.emissive(SHEET));
            HumanoidModel<T> b = getParentModel();
            float chest = over(e, EquipmentSlot.CHEST), legs = Math.max(over(e, EquipmentSlot.LEGS), over(e, EquipmentSlot.FEET));
            part(b.head, over(e, EquipmentSlot.HEAD), pose, to, m.argb, reach); part(b.body, chest, pose, to, m.argb, reach);
            part(b.rightArm, chest, pose, to, m.argb, reach); part(b.leftArm, chest, pose, to, m.argb, reach);
            part(b.rightLeg, legs, pose, to, m.argb, reach); part(b.leftLeg, legs, pose, to, m.argb, reach);
        }
        /** Just outside the skin, or outside the armour on it (which stands one pixel off). */
        private static float over(LivingEntity e, EquipmentSlot slot) { return e.getItemBySlot(slot).isEmpty() ? 0.32f : 1.1f; }
    }

    /** Front, back and both sides of one box. The picture lies over the body as it stands at rest, so the lines run on from chest to arm, and round the sides to the back. */
    private static void part(ModelPart part, float off, PoseStack pose, VertexConsumer to, int argb, float reach) {
        ModelPart.Cube c = part.visible ? cube(part) : null;
        if (c == null) return;
        var rest = part.getInitialPose();
        float x0 = c.minX - off, x1 = c.maxX + off, y0 = c.minY - off, y1 = c.maxY + off, z0 = c.minZ - off, z1 = c.maxZ + off;
        float l = (rest.x + x0) / 16, r = (rest.x + x1) / 16, d = (z1 - z0) / 16, up = (rest.y + y0 - HEART_Y) / 16, down = (rest.y + y1 - HEART_Y) / 16;
        pose.pushPose();
        part.translateAndRotate(pose);
        PoseStack.Pose at = pose.last();
        if (piece(l, r, up, down, reach, F)) { face(at, to, argb, x0, x1, y0, y1, z0, z0, 0, -1); face(at, to, argb, x0, x1, y0, y1, z1, z1, 0, 1); }
        if (piece(r, r + d, up, down, reach, F)) face(at, to, argb, x1, x1, y0, y1, z0, z1, 1, 0);
        if (piece(l, l - d, up, down, reach, F)) face(at, to, argb, x0, x0, y0, y1, z0, z1, -1, 0);
        pose.popPose();
    }

    /** The piece in {@link #F} of the side that runs from x0, z0 to x1, z1, in pixels. */
    private static void face(PoseStack.Pose at, VertexConsumer to, int argb, float x0, float x1, float y0, float y1, float z0, float z1, float nx, float nz) {
        for (int i = 0; i < 4; i++) {
            int a = i == 1 || i == 2 ? 1 : 0, b = i < 2 ? 2 : 3;
            to.addVertex(at, Mth.lerp(F[a], x0, x1) / 16, Mth.lerp(F[b], y0, y1) / 16, Mth.lerp(F[a], z0, z1) / 16).setColor(argb).setUv(F[4 + a], F[4 + b]).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(at, nx, 0, nz);
        }
    }

    // ------------------------------------------------------------------ on every other body
    private static void others(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES || MARKS.isEmpty()) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.level != where) return;
        float partial = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        long now = mc.level.getGameTime();
        if (now >= until) { MARKS.clear(); return; }
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        RenderType type = com.newuniverse.nusmp.client.SafeAdditive.emissive(SHEET);
        boolean any = false;
        for (var entry : MARKS.entrySet()) {
            if (!(mc.level.getEntity(entry.getKey()) instanceof LivingEntity e) || e == mc.getCameraEntity() && mc.options.getCameraType().isFirstPerson()) continue;
            Mark m = of(e, now + partial);
            if (m == null || !e.isBaby() && mc.getEntityRenderDispatcher().getRenderer(e) instanceof LivingEntityRenderer<?, ?> r && r.getModel() instanceof HumanoidModel<?>) continue;
            // the field is stretched over the hit box, its middle on the middle of the body
            float half = FIELD / BLOCK, wide = e.getBbWidth() / 2, high = e.getBbHeight() / 2, off = (wide + 0.05f) * 16;
            if (!piece(-half, half, -half, half, reach(now + partial - m.since, m.ticks), F)) continue;
            Vec3 p = e.getPosition(partial).subtract(event.getCamera().getPosition());
            PoseStack pose = event.getPoseStack();
            pose.pushPose();
            pose.translate(p.x, p.y + high, p.z);
            pose.mulPose(Axis.YP.rotationDegrees(180 - Mth.rotLerp(partial, e.yBodyRotO, e.yBodyRot)));
            VertexConsumer to = buffers.getBuffer(type);
            for (int s = -1; s <= 1; s += 2) face(pose.last(), to, m.argb, -wide * 16, wide * 16, high * 16, -high * 16, s * off, s * off, 0, s);
            pose.popPose();
            any = true;
        }
        if (any) buffers.endBatch(type);
    }
}
