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

/** Everything One For All wears on the body (Full Cowl, Gearshift, Overdrive, Deku Overlay, the Fa Jin legs), drawn on the player model's own parts so it moves with every limb. At most about 1,200 quads for a player with everything on, nothing for others. */
@EventBusSubscriber(modid = "anime_multiverse", value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class OfaGlowLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    public static final int GEAR = 0, DRIVE = 1, OVERLAY = 2, FAJIN = 3, FAJIN_FULL = 4, COWL = 5, WHIP = 6;
    private static final net.minecraft.resources.ResourceLocation WHITE = net.minecraft.resources.ResourceLocation.withDefaultNamespace("textures/block/white_concrete.png");
    /** entity id -> where the right and left hands were drawn last (camera-relative), so Blackwhip can leave from them. */
    private static final Map<Integer, org.joml.Vector3f[]> HANDS = new HashMap<>();

    public static org.joml.Vector3f hand(int entity, int side) {
        var h = HANDS.get(entity);
        return h == null ? null : new org.joml.Vector3f(h[side]);
    }
    /** entity id -> the time each glow is seen until; at most one entry per player in sight. */
    private static final Map<Integer, long[]> SEEN = new HashMap<>();

    private OfaGlowLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent) { super(parent); }

    /** Called while one of the server's body effects on this entity is being drawn. */
    public static void glow(int entity, int kind) {
        var level = Minecraft.getInstance().level;
        if (level == null) return;
        if (SEEN.size() > 64) { SEEN.clear(); HANDS.clear(); }
        SEEN.computeIfAbsent(entity, i -> new long[7])[kind] = level.getGameTime() + 2;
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
        boolean cowl = now <= until[COWL], whip = now <= until[WHIP];
        var m = getParentModel();
        if (whip) HANDS.put(p.getId(), new org.joml.Vector3f[]{spot(pose, m.rightArm, -1, 10, 0), spot(pose, m.leftArm, 1, 10, 0)});
        if (!drive && !overlay && !gear && !legs && !cowl) return;
        ModelPart[] parts = {m.head, m.body, m.rightArm, m.leftArm, m.rightLeg, m.leftLeg};
        if (drive || overlay || gear) {                                       // a bright edge hugging the body's own shape: an inflated shell of which only the far faces show
            int blue = drive ? 0xFF7FD4FF : overlay ? 0xFF4FE0C8 : 0xFF2F8CFF;
            VertexConsumer shell = buffers.getBuffer(RenderType.entitySolid(WHITE));
            for (int i = 0; i < parts.length; i++) shell(pose, shell, parts[i], PARTS[i], drive ? 1.0f : 0.75f, drive && i == 2 ? 0xFFFF3A2E : blue);   // Overdrive: one arm burns red
        }
        VertexConsumer out = buffers.getBuffer(RenderType.debugQuads());
        long tick = now / 2;
        if (cowl) for (int i = 1; i < parts.length; i++) crawl(pose, out, parts[i], PARTS[i], tick * 31 + p.getId() * 7L + i, 0xFF5CF08A, 2);   // green bolts crawl on the skin
        if (cowl) for (int i = 2; i < parts.length; i++) crawl(pose, out, parts[i], PARTS[i], tick * 13 + p.getId() + i, 0xFFFF3A2E, 1);   // and thin red lines down the limbs
        if (gear) {
            float time = (p.level().getGameTime() + partial) * 0.4f;
            pose.pushPose();
            m.head.translateAndRotate(pose);
            Matrix4f at = pose.last().pose();
            for (int x = -3; x <= 3; x += 2) for (int z = -3; z <= 3; z += 2) {           // the hair tips glow and stand up
                float top = -10.2f - ((x * z + 9) % 3) * 0.7f - 0.3f * (float) Math.sin(time * 3 + x + z);
                bar(at, out, x - 0.45f, top, z - 0.45f, x + 0.45f, -8.4f, z + 0.45f, (x + z) % 4 == 0 ? 0xFFE0FBFF : 0xFF66E6FF);
            }
            for (int side = -1; side <= 1; side += 2) for (int n = 0; n < 4; n++) {        // blue fire from the eyes
                float u = (time * 0.3f + n * 0.25f) % 1f, r = 0.6f * (1f - u);
                float x = side * (2f + 2.6f * u), y = -4f - 2.2f * u;
                bar(at, out, x - r, y - r, -4.7f - r, x + r, y + r, -4.7f + r, u < 0.5f ? 0xFF4FA8FF : 0xFFA8E4FF);
            }
            pose.popPose();
            for (int i = 2; i < parts.length; i++) {                              // small cubes cling to wrists and ankles
                pose.pushPose();
                parts[i].translateAndRotate(pose);
                float[] b = PARTS[i];
                for (int n = 0; n < 5; n++) {
                    float u = (time * 0.2f + n * 0.2f + i * 0.13f) % 1f, x = n % 2 == 0 ? b[0] - 0.7f : b[3] + 0.7f, z = (n % 3 - 1) * 1.6f, y = b[4] - 1 - u * 5, r = 0.7f * (1f - u * 0.6f);
                    bar(pose.last().pose(), out, x - r, y - r, z - r, x + r, y + r, z + r, u < 0.5f ? 0xFF4FA8FF : 0xFFA8E4FF);
                }
                pose.popPose();
            }
        }
        if (overlay) {                                                       // Deku Overlay: jagged black stripes over the suit, a jaw mask with teeth, white eyes, whips out of the back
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
            for (int side = -1; side <= 1; side += 2) bar(at, out, side * 2 - 0.8f, -4.6f, -4.7f, side * 2 + 0.8f, -3.4f, -4.5f, 0xFFEFFFF4);
            pose.popPose();
            backWhips(pose, out, m.body, (p.level().getGameTime() + partial) * 0.08f);
        }
        if (legs) {                                                          // Fa Jin: the legs themselves light up, with sparks and (from half) white zigzags on them
            boolean full = now <= until[FAJIN_FULL];                                  // red legs; at full only the boots turn white
            float time = (p.level().getGameTime() + partial) * 0.12f;
            for (ModelPart part : new ModelPart[]{m.rightLeg, m.leftLeg}) {
                pose.pushPose();
                part.translateAndRotate(pose);
                Matrix4f at = pose.last().pose();
                bar(at, out, -2.5f, 0, -2.5f, 2.5f, full ? 8 : 12.4f, 2.5f, 0x90FF3A2E);
                if (full) bar(at, out, -2.6f, 8, -2.6f, 2.6f, 12.5f, 2.6f, 0xD0FFF0E0);
                for (int n = 0; n < 7; n++) {
                    float u = (time + n * 0.143f) % 1f, x = (n % 2 == 0 ? -3f : 3f), z = (n % 3 - 1) * 2f, y = 12 - u * 9, r = 0.55f * (1f - u);
                    bar(at, out, x - r, y - r, z - r, x + r, y + r, z + r, n % 3 == 0 ? 0xFFFFD0C0 : 0xFFFF4A3E);
                }
                pose.popPose();
                if (full) crawl(pose, out, part, PARTS[4], tick * 17 + p.getId(), 0xFFFFF4F0, 1);
            }
        }
    }

    /** Each part's box in model pixels, the order of the parts array in render: head, body, right arm, left arm, right leg, left leg. */
    private static final float[][] PARTS = {{-4, -8, -4, 4, 0, 4}, {-4, 0, -2, 4, 12, 2}, {-3, -2, -2, 1, 10, 2}, {-1, -2, -2, 3, 10, 2}, {-2, 0, -2, 2, 12, 2}, {-2, 0, -2, 2, 12, 2}};

    private static org.joml.Vector3f spot(PoseStack pose, ModelPart part, float x, float y, float z) {
        pose.pushPose();
        part.translateAndRotate(pose);
        var v = pose.last().pose().transformPosition(x / 16, y / 16, z / 16, new org.joml.Vector3f());
        pose.popPose();
        return v;
    }

    /** One inflated box, faces turned inward, drawn with back faces culled: a rim round the part. */
    private static void shell(PoseStack pose, VertexConsumer out, ModelPart part, float[] b, float grow, int argb) {
        pose.pushPose();
        part.translateAndRotate(pose);
        Matrix4f at = pose.last().pose();
        float x0 = (b[0] - grow) / 16, y0 = (b[1] - grow) / 16, z0 = (b[2] - grow) / 16, x1 = (b[3] + grow) / 16, y1 = (b[4] + grow) / 16, z1 = (b[5] + grow) / 16;
        float[][] faces = {{x0, y0, z0, x1, y0, z0, x1, y1, z0, x0, y1, z0}, {x0, y0, z1, x0, y1, z1, x1, y1, z1, x1, y0, z1}, {x0, y0, z0, x0, y1, z0, x0, y1, z1, x0, y0, z1},
                {x1, y0, z0, x1, y0, z1, x1, y1, z1, x1, y1, z0}, {x0, y0, z0, x0, y0, z1, x1, y0, z1, x1, y0, z0}, {x0, y1, z0, x1, y1, z0, x1, y1, z1, x0, y1, z1}};
        for (float[] f : faces) for (int i = 0; i < 12; i += 3)
            out.addVertex(at, f[i], f[i + 1], f[i + 2]).setColor(argb).setUv(0.5f, 0.5f).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY)
                    .setLight(net.minecraft.client.renderer.LightTexture.FULL_BRIGHT).setNormal(0, -1, 0);
        pose.popPose();
    }

    /** Jagged lines walking down the front, back and sides of a part, just over the skin; they jump with the seed. */
    private static void crawl(PoseStack pose, VertexConsumer out, ModelPart part, float[] b, long seed, int argb, int lines) {
        pose.pushPose();
        part.translateAndRotate(pose);
        Matrix4f at = pose.last().pose();
        var random = new java.util.Random(seed);
        for (int l = 0; l < lines; l++) {
            int face = random.nextInt(4);
            float u = random.nextFloat(), y = b[1] + random.nextFloat() * 3;
            float[] last = onFace(b, face, u, y);
            for (int k = 0; k < 4; k++) {
                u = Math.max(0, Math.min(1, u + random.nextFloat() - 0.5f));
                y = Math.min(b[4], y + (b[4] - b[1]) * (0.1f + random.nextFloat() * 0.15f));
                float[] next = onFace(b, face, u, y);
                segment(at, out, last, next, 0.22f, argb);
                last = next;
            }
        }
        pose.popPose();
    }

    private static float[] onFace(float[] b, int face, float u, float y) {
        float g = 0.55f;
        return face < 2 ? new float[]{b[0] + (b[3] - b[0]) * u, y, face == 0 ? b[2] - g : b[5] + g} : new float[]{face == 2 ? b[0] - g : b[3] + g, y, b[2] + (b[5] - b[2]) * u};
    }

    /** Eight black whips with teal edges, rooted on the upper back, reaching out to the sides and behind, writhing. In the body's own space: +z is behind. */
    private static void backWhips(PoseStack pose, VertexConsumer out, ModelPart body, float t) {
        pose.pushPose();
        body.translateAndRotate(pose);
        Matrix4f at = pose.last().pose();
        for (int arm = 0; arm < 8; arm++) {
            float side = arm % 2 == 0 ? 1 : -1;
            int row = arm / 2;                                               // top pair rises, bottom pair drops
            float[] last = {side * 2, 2 + row, 2.2f};
            for (int seg = 1; seg <= 8; seg++) {
                float u = seg / 8f, wave = (float) Math.sin(u * 8 + t * 7 + arm) * 5 * u;
                float[] next = {side * (2 + (16 + row * 3) * u + wave * 0.6f), 2 + row + (row - 1.5f) * 14 * u - 10 * (float) Math.sin(u * Math.PI) + wave, 2.2f + 14 * (float) Math.sin(u * 2.4f) + 3 * (float) Math.sin(t * 4 + arm) * u};
                float half = 0.75f - seg * 0.06f;
                segment(at, out, last, next, half, 0xFF12161C);
                segment(at, out, new float[]{last[0], last[1] - half - 0.25f, last[2]}, new float[]{next[0], next[1] - half - 0.25f, next[2]}, 0.25f, 0xFF4FE0C8);
                last = next;
            }
        }
        pose.popPose();
    }

    /** A square rod between two points (model pixels). */
    private static void segment(Matrix4f at, VertexConsumer out, float[] a, float[] b, float half, int argb) {
        var d = new org.joml.Vector3f(b[0] - a[0], b[1] - a[1], b[2] - a[2]);
        if (d.lengthSquared() < 1e-4f) return;
        d.normalize();
        var x = (Math.abs(d.y) > 0.9f ? new org.joml.Vector3f(1, 0, 0) : new org.joml.Vector3f(0, 1, 0)).cross(d).normalize().mul(half);
        var y = new org.joml.Vector3f(d).cross(x).normalize().mul(half);
        float[][] c = new float[8][];
        for (int i = 0; i < 8; i++) {
            float[] p = i < 4 ? a : b;
            float sx = (i & 3) == 1 || (i & 3) == 2 ? 1 : -1, sy = (i & 3) >= 2 ? 1 : -1;
            c[i] = new float[]{(p[0] + x.x * sx + y.x * sy) / 16, (p[1] + x.y * sx + y.y * sy) / 16, (p[2] + x.z * sx + y.z * sy) / 16};
        }
        for (int i = 0; i < 4; i++) {
            int j = (i + 1) % 4;
            quad(at, out, argb, c[i][0], c[i][1], c[i][2], c[j][0], c[j][1], c[j][2], c[j + 4][0], c[j + 4][1], c[j + 4][2], c[i + 4][0], c[i + 4][1], c[i + 4][2]);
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
