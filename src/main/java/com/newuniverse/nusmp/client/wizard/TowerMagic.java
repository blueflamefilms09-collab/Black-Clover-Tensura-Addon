package com.newuniverse.nusmp.client.wizard;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.newuniverse.nusmp.particle.fx.Fx;
import com.newuniverse.nusmp.particle.fx.FxThemes;
import com.newuniverse.nusmp.particle.fx.FxTone;
import com.newuniverse.nusmp.perf.PerfProbe;
import com.newuniverse.nusmp.wizard.tower.TowerPlan;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.BookModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.List;

/**
 * 7.26.0: the great tower's magic: candles that hang in the air and books that fly like birds or hover and turn their own pages, as they did around the player in the old library. Only drawn, on this
 * player's screen, while they are at the tower: no entities, no packets. Worst case 80 candles of 11 faces and 28 books of 42 faces, in a handful of batches; nothing behind the camera or farther
 * than {@link #FAR} blocks. Settings: anime_multiverse/tower-client.toml.
 */
public final class TowerMagic {
    private TowerMagic() {}

    public static final ModConfigSpec SPEC;
    private static final ModConfigSpec.IntValue BOOKS;
    private static final ModConfigSpec.BooleanValue CANDLES;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        b.push("tower");
        BOOKS = b.comment("7.26.0: how many books fly around you in the great Grimoire Tower. 0 = none.").defineInRange("books", 28, 0, 40);
        CANDLES = b.comment("The candles that float in the hall and up the shaft.").define("candles", true);
        b.pop();
        SPEC = b.build();
    }

    private static final double FAR = 48, BAND = 26;
    private static final int LIGHT = LightTexture.pack(13, 0);
    private static final ResourceLocation FLAME = ResourceLocation.withDefaultNamespace("textures/particle/flame.png");
    private static final ResourceLocation[] COVERS = {ResourceLocation.withDefaultNamespace("textures/entity/enchanting_table_book.png"),
            ResourceLocation.fromNamespaceAndPath("anime_multiverse", "textures/entity/summoner/grimoire_unique.png"), ResourceLocation.fromNamespaceAndPath("anime_multiverse", "textures/entity/summoner/grimoire_ultimate.png")};
    private static final int[] TINTS = {0xFFFFFFFF, 0xFFFFD9C8, 0xFFD2E4FF, 0xFFDDF5D0, 0xFFF0D8FF};
    private static final PerfProbe.Section PROBE = PerfProbe.section("c.wizard.tower");

    private static BlockPos anchor;
    private static List<int[]> candles;
    private static BookModel model;

    public static void register(IEventBus bus) {
        bus.addListener(TowerMagic::onRender);
        bus.addListener(TowerMagic::onTick);
        bus.addListener((ClientPlayerNetworkEvent.LoggingOut e) -> anchor = null);
    }

    /** From the server: the tower that is near, or null. */
    public static void near(BlockPos at) {
        anchor = at;
        if (at != null && candles == null) candles = TowerPlan.get().candles();
    }

    private static int books() { try { return BOOKS.get(); } catch (IllegalStateException notLoaded) { return BOOKS.getDefault(); } }

    private static boolean candlesOn() { try { return CANDLES.get(); } catch (IllegalStateException notLoaded) { return true; } }

    /** Is this eye in the tower or in front of its gate? From anywhere else its walls hide everything. */
    private static boolean sees(Vec3 eye) {
        if (anchor == null) return false;
        double x = eye.x - anchor.getX() - 0.5, y = eye.y - anchor.getY(), z = eye.z - anchor.getZ() - 0.5;
        return y > -2 && y < TowerPlan.STAR + 1 && (x * x + z * z < 30 * 30 || Math.abs(x) < 16 && z > 0 && z < 70);
    }

    /** Now and then a mote of light sinks from a book. */
    private static void onTick(ClientTickEvent.Post e) {
        Minecraft mc = Minecraft.getInstance();
        if (anchor == null || mc.level == null || mc.isPaused() || mc.level.getGameTime() % 4 != 0 || books() == 0 || !sees(mc.gameRenderer.getMainCamera().getPosition())) return;
        double[] b = new double[4];
        book(mc.level.random.nextInt(books()), mc.level.getGameTime() % 240_000, mc.gameRenderer.getMainCamera().getPosition().y - anchor.getY(), b);
        Fx.add(mc.level, FxThemes.WIZARD, FxTone.LIGHT, anchor.getX() + 0.5 + b[0], anchor.getY() + b[1], anchor.getZ() + 0.5 + b[2], mc.level.random.nextGaussian() * 0.01, -0.02, mc.level.random.nextGaussian() * 0.01);
    }

    /** A number between 0 and 1 that belongs to this book for good. */
    private static double own(int i, int salt) { return Mth.frac(Math.sin(i * 12.9898 + salt * 78.233) * 43758.5453); }

    private static boolean flies(int i) { return i % 3 != 0; }

    /** Where book {@code i} is now, from the anchor's middle, and which way it looks: x, y, z, yaw. They fill the {@link #BAND} blocks of height around the eye, whatever floor it is on. */
    private static void book(int i, double t, double eyeY, double[] out) {
        double way = own(i, 1) < .5 ? 1 : -1, r = 4.5 + own(i, 2) * 10.5, a = own(i, 3) * Math.PI * 2 + way * t * (flies(i) ? .008 + own(i, 4) * .010 : .0012);
        double low = Math.max(TowerPlan.HALL + 2.6, Math.min(eyeY - 11, TowerPlan.STAR - 4 - BAND)), h = own(i, 5) * BAND;
        out[0] = Math.sin(a) * r;
        out[1] = low + Mth.positiveModulo(h - low, BAND) + Math.sin(t * .05 + i) * (flies(i) ? .45 : .15);
        out[2] = -Math.cos(a) * r;
        out[3] = way > 0 ? -a : Math.PI - a;
    }

    private static void onRender(RenderLevelStageEvent e) {
        if (anchor == null || e.getStage() != RenderLevelStageEvent.Stage.AFTER_BLOCK_ENTITIES) return;
        Minecraft mc = Minecraft.getInstance();
        Camera cam = e.getCamera();
        if (mc.level == null || !sees(cam.getPosition())) return;
        long t0 = PerfProbe.begin();
        try { draw(mc, cam, e.getPoseStack(), e.getPartialTick().getGameTimeDeltaPartialTick(false)); } finally { PerfProbe.end(PROBE, t0); }
    }

    private static void draw(Minecraft mc, Camera cam, PoseStack pose, float partial) {
        double t = mc.level.getGameTime() % 240_000 + partial;
        Vec3 eye = cam.getPosition();
        double ox = anchor.getX() + 0.5 - eye.x, oy = anchor.getY() - eye.y, oz = anchor.getZ() + 0.5 - eye.z;
        var look = cam.getLookVector();
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        if (candlesOn()) {
            BlockState candle = Blocks.CANDLE.defaultBlockState().setValue(CandleBlock.LIT, true);
            for (int i = 0; i < candles.size(); i++) {
                int[] c = candles.get(i);
                double x = c[0] + ox, y = c[1] + oy + Math.sin(t * .045 + i * 1.7) * .09, z = c[2] + oz;
                if (hidden(x, y, z, look)) continue;
                pose.pushPose();
                pose.translate(x, y, z);
                pose.pushPose();
                pose.translate(-.5, 0, -.5);
                mc.getBlockRenderer().renderSingleBlock(candle, pose, buffers, LIGHT, OverlayTexture.NO_OVERLAY);
                pose.popPose();
                pose.translate(0, .53, 0);
                pose.mulPose(Axis.YP.rotationDegrees(-cam.getYRot()));
                float s = .13f + .015f * Mth.sin((float) t * .7f + i * 2.1f);
                PoseStack.Pose p = pose.last();
                VertexConsumer v = buffers.getBuffer(RenderType.entityCutoutNoCull(FLAME));
                corner(v, p, -s, -s, 0, 1);
                corner(v, p, s, -s, 1, 1);
                corner(v, p, s, s, 1, 0);
                corner(v, p, -s, s, 0, 0);
                pose.popPose();
            }
        }
        if (model == null) model = new BookModel(mc.getEntityModels().bakeLayer(ModelLayers.BOOK));
        double[] b = new double[4];
        for (int cover = 0; cover < COVERS.length; cover++) for (int i = cover, n = books(); i < n; i += COVERS.length) {
            book(i, t, -oy, b);
            double x = b[0] + ox, y = b[1] + oy, z = b[2] + oz;
            if (hidden(x, y, z, look)) continue;
            float time = (float) t, turn = Mth.frac(time / 70f + i * .37f) * 3f;
            pose.pushPose();
            pose.translate(x, y, z);
            pose.mulPose(Axis.YP.rotation((float) b[3]));
            pose.mulPose(Axis.ZP.rotationDegrees(flies(i) ? 82f + 6f * Mth.sin(time * .05f + i) : 62f));                    // pages up; the one that hovers leans towards a reader
            float s = 1.0f + (float) own(i, 6) * .7f;
            pose.scale(s, s, s);
            float open = flies(i) ? 1.08f + .28f * Mth.sin(time * (.35f + (float) own(i, 7) * .2f) + i) : .95f;                 // the covers are its wings
            model.setupAnim(time, Mth.clamp(turn, 0f, 1f), Mth.clamp(turn - .2f, 0f, 1f), open);
            model.renderToBuffer(pose, buffers.getBuffer(model.renderType(COVERS[cover])), LIGHT, OverlayTexture.NO_OVERLAY, TINTS[i % TINTS.length]);
            pose.popPose();
        }
        buffers.endBatch();
    }

    private static boolean hidden(double x, double y, double z, org.joml.Vector3f look) { return x * x + y * y + z * z > FAR * FAR || x * look.x() + y * look.y() + z * look.z() < -1.5; }

    private static void corner(VertexConsumer v, PoseStack.Pose p, float x, float y, float u, float w) {
        v.addVertex(p, x, y, 0).setColor(-1).setUv(u, w).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(p, 0, 1, 0);
    }
}
