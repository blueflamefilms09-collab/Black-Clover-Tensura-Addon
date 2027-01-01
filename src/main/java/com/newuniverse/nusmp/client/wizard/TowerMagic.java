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
 * player's screen, while they are at the tower: no entities, no packets. Worst case 80 candles of 11 faces, 14 books of 42 faces and 14 books of light of 10 faces (it was 28 of 42), in a handful of batches; nothing behind the camera or farther
 * than {@link #FAR} blocks. Settings: anime_multiverse/tower-client.toml.
 */
public final class TowerMagic {
    private TowerMagic() {}

    public static final ModConfigSpec SPEC;
    private static final ModConfigSpec.IntValue BOOKS;
    private static final ModConfigSpec.BooleanValue CANDLES, LIGHTS;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        b.push("tower");
        LIGHTS = b.comment("Every other book is a book of light, much cheaper to draw. false = all of them are real books, as before.").define("lightBooks", true);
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
    private static final ResourceLocation PAGE = ResourceLocation.fromNamespaceAndPath("anime_multiverse", "textures/entity/tower_light_page.png");
    /** Fire, water, wind, light, plant, dark, ice, lightning. */
    private static final int[] GLOWS = {0xFF8A3C, 0x4FA8FF, 0x7CF0A8, 0xFFE9A0, 0x8FE05A, 0xB07CFF, 0xA8ECFF, 0xFFE24A};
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

    private static boolean lights() { try { return LIGHTS.get(); } catch (IllegalStateException notLoaded) { return true; } }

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

    /** Every other book is made of light, in the colour of one magic: they mix with the real ones, and cost a quarter of one. */
    private static boolean light(int i) { return i % 2 == 1 && lights(); }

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
            if (light(i)) continue;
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
        for (int part = 0; part < 3; part++) for (int i = 1, n = books(); i < n; i += 2) if (light(i)) {        // one picture after the other, so all of them are three batches
            book(i, t, -oy, b);
            double x = b[0] + ox, y = b[1] + oy, z = b[2] + oz;
            if (!hidden(x, y, z, look)) lightBook(pose, buffers, cam, part, i, (float) t, x, y, z, (float) b[3]);
        }
        buffers.endBatch();
    }

    /** A book of light: a soft glow, two written pages that beat like wings, a third that turns, and three sparks behind it. */
    private static void lightBook(PoseStack pose, MultiBufferSource.BufferSource buffers, Camera cam, int part, int i, float t, double x, double y, double z, float yaw) {
        int rgb = GLOWS[i / 2 % GLOWS.length];
        float s = .62f + (float) own(i, 6) * .34f, open = flies(i) ? .30f + .34f * Mth.sin(t * (.30f + (float) own(i, 7) * .15f) + i) : .16f, turn = Mth.frac(t / 50f + i * .37f);
        pose.pushPose();
        pose.translate(x, y, z);
        VertexConsumer v = buffers.getBuffer(com.newuniverse.nusmp.client.SafeAdditive.additive(part == 0 ? com.newuniverse.nusmp.vfx.client.VfxTextures.GLOW_SOFT : part == 1 ? com.newuniverse.nusmp.vfx.client.VfxTextures.GLOW : PAGE));
        if (part == 0) card(v, pose, cam, 0, 0, 0, s * 1.5f, 0x50000000 | rgb);
        if (part == 1) for (int k = 1; k <= 3; k++) card(v, pose, cam, Mth.sin(t * .11f + k * 2.1f + i) * .22f - Mth.sin(yaw) * .42f * k, -.10f * k + Mth.sin(t * .07f + k) * .06f, Mth.cos(t * .09f + k * 1.7f) * .22f - Mth.cos(yaw) * .42f * k, .085f - .015f * k, 0xC0000000 | rgb);
        if (part < 2) { pose.popPose(); return; }
        pose.mulPose(Axis.YP.rotation(yaw));
        if (!flies(i)) pose.mulPose(Axis.XP.rotationDegrees(-28f));                    // the one that hovers leans towards a reader
        PoseStack.Pose p = pose.last();
        page(v, p, s, open, 0xFF000000 | rgb);
        page(v, p, s, Mth.PI - open, 0xFF000000 | rgb);
        page(v, p, s * .96f, open + (Mth.PI - 2 * open) * turn, (int) (200 * Mth.sin(Mth.PI * turn)) << 24 | rgb);
        pose.popPose();
    }

    /** One page that stands {@code angle} over the flat, its inner edge on the spine (which runs the way the book looks). */
    private static void page(VertexConsumer v, PoseStack.Pose p, float s, float angle, int argb) {
        float x = Mth.cos(angle) * s * .72f, y = Mth.sin(angle) * s * .72f, h = s * .5f;
        glow(v, p, 0, 0, -h, 0, 0, argb);
        glow(v, p, x, y, -h, 1, 0, argb);
        glow(v, p, x, y, h, 1, 1, argb);
        glow(v, p, 0, 0, h, 0, 1, argb);
        glow(v, p, 0, 0, h, 0, 1, argb);                                           // eyes hides the back of a face, so each page has two
        glow(v, p, x, y, h, 1, 1, argb);
        glow(v, p, x, y, -h, 1, 0, argb);
        glow(v, p, 0, 0, -h, 0, 0, argb);
    }

    private static void card(VertexConsumer v, PoseStack pose, Camera cam, float x, float y, float z, float s, int argb) {
        pose.pushPose();
        pose.translate(x, y, z);
        pose.mulPose(cam.rotation());
        PoseStack.Pose p = pose.last();
        glow(v, p, -s, -s, 0, 0, 1, argb);
        glow(v, p, s, -s, 0, 1, 1, argb);
        glow(v, p, s, s, 0, 1, 0, argb);
        glow(v, p, -s, s, 0, 0, 0, argb);
        pose.popPose();
    }

    private static void glow(VertexConsumer v, PoseStack.Pose p, float x, float y, float z, float u, float w, int argb) {
        v.addVertex(p, x, y, z).setColor(argb).setUv(u, w).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(p, 0, 1, 0);
    }

    private static boolean hidden(double x, double y, double z, org.joml.Vector3f look) { return x * x + y * y + z * z > FAR * FAR || x * look.x() + y * look.y() + z * look.z() < -1.5; }

    private static void corner(VertexConsumer v, PoseStack.Pose p, float x, float y, float u, float w) {
        v.addVertex(p, x, y, 0).setColor(-1).setUv(u, w).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(p, 0, 1, 0);
    }
}
