package com.newuniverse.nusmp.client.exam;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.newuniverse.nusmp.client.ui.kit.GrimoireSkin;
import com.newuniverse.nusmp.client.ui.kit.SealKit;
import com.newuniverse.nusmp.exam.ExamNet;
import com.newuniverse.nusmp.exam.ExamRules;
import com.newuniverse.nusmp.exam.ExamRules.Test;
import com.newuniverse.nusmp.perf.PerfProbe;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;

/**
 * The exam on the player's own screen: the line at the top, the card before each test, and the things of the small tests (rings, wall, marks, pot), which only the one who takes the test sees.
 * Everything comes from eight numbers of the server ({@link ExamNet.State}). At most ten models a frame (the wall: six, about 1,070 faces), nothing at all outside an exam.
 */
public final class ExamClient {
    private ExamClient() {}

    private static final int CARD = 2, RUN = 3, LAST = 4;                                 // ExamSession.Phase
    private static final PerfProbe.Section SECTION = PerfProbe.section("c.exam.world");
    private static final ModelResourceLocation RING = model("exam_flight_ring"), LIGHT = model("exam_flight_ring_light"), FRAME = model("exam_wall_frame"), MARK = model("exam_mark"),
            SEED = model("exam_pot_seed"), SPROUT = model("exam_pot_sprout"), SPROUT_FULL = model("exam_pot_sprout_full"), BLOOM = model("exam_pot_bloom"), BLOOM_FULL = model("exam_pot_bloom_full");
    private static final ModelResourceLocation[] WALL = {model("exam_wall_ring_1"), model("exam_wall_ring_2"), model("exam_wall_ring_3"), model("exam_wall_ring_4"), model("exam_wall_ring_5")};

    private static ModelResourceLocation model(String name) { return ModelResourceLocation.standalone(ResourceLocation.fromNamespaceAndPath("anime_multiverse", "item/" + name)); }

    private static List<Integer> now;
    private static long since;
    private static ItemStack any = ItemStack.EMPTY;

    public static void init(IEventBus modBus) {
        modBus.addListener((ModelEvent.RegisterAdditional e) -> {
            for (ModelResourceLocation m : new ModelResourceLocation[]{RING, LIGHT, FRAME, MARK, SEED, SPROUT, SPROUT_FULL, BLOOM, BLOOM_FULL}) e.register(m);
            for (ModelResourceLocation m : WALL) e.register(m);
        });
        modBus.addListener((RegisterGuiLayersEvent e) -> e.registerAboveAll(ResourceLocation.fromNamespaceAndPath("anime_multiverse", "exam_hud"), (g, d) -> hud(g)));
        NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut e) -> now = null);
        NeoForge.EVENT_BUS.addListener(ExamClient::world);
        NeoForge.EVENT_BUS.addListener(ExamClient::click);
    }

    public static void state(List<Integer> v) {
        Minecraft mc = Minecraft.getInstance();
        if (v.size() != 8 || mc.level == null) return;
        boolean card = v.get(0) == CARD && (now == null || now.get(0) != CARD || !now.get(1).equals(v.get(1)));
        now = v.get(0) >= CARD && v.get(0) <= LAST ? v : null;
        since = mc.level.getGameTime();
        if (card && test() != null) mc.setScreen(new ExamCardScreen(test()));
        else if (mc.screen instanceof ExamCardScreen && (now == null || now.get(0) != CARD)) mc.setScreen(null);
    }

    static Test test() { return now == null || now.get(1) >= Test.values().length ? null : Test.values()[now.get(1)]; }

    static int left() { return now == null ? 0 : now.get(2); }

    static boolean ready() { return now != null && now.get(0) == CARD && now.get(5) == 1; }

    private static boolean runs(Test t) { return now != null && now.get(0) == RUN && test() == t; }

    /** The attack button is the training bolt while the marks fly. */
    private static void click(InputEvent.InteractionKeyMappingTriggered e) {
        if (!e.isAttack() || !runs(Test.AIM)) return;
        e.setCanceled(true);
        long t = Minecraft.getInstance().level.getGameTime();
        if (t - shot < ExamRules.SHOT_TICKS) { e.setSwingHand(false); return; }
        shot = t;
        PacketDistributor.sendToServer(new ExamNet.Act(ExamNet.SHOOT));
    }

    private static long shot;

    // ------------------------------------------------------------------------------------------------ the line at the top
    private static void hud(GuiGraphics g) {
        if (now == null || now.get(0) == CARD || test() == null && now.get(0) != LAST) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.options.hideGui || mc.screen instanceof ExamCardScreen || com.newuniverse.nusmp.client.ui.move.GuiMove.hidden("exam_line")) return;
        int a = now.get(5), b = now.get(6), c = now.get(7), x = g.guiWidth() / 2 - 88;
        String title, line;
        float bar;
        if (test() == Test.DUEL || now.get(0) == LAST) {
            title = c < ExamRules.RIVALS.size() && c >= 0 ? ExamRules.RIVALS.get(c).name() : ExamRules.YAMI.name();
            line = b > 0 ? "Get ready: " + b : a + " % health left";
            bar = a / 100f;
        } else {
            title = test().title;
            switch (test()) {
                case FLIGHT -> { line = "Ring " + Math.min(ExamRules.RINGS, a + 1) + " of " + ExamRules.RINGS; bar = a / (float) ExamRules.RINGS; }
                case POWER -> { line = a == 0 ? "One hit to warm up" : "Try " + Math.min(ExamRules.TRIES, a) + " of " + ExamRules.TRIES + ", best: " + b + " of 5 rings"; bar = b / 5f; }
                case AIM -> { line = Integer.bitCount(a) + " of " + ExamRules.MARKS + " marks: attack to shoot"; bar = Integer.bitCount(a) / (float) ExamRules.MARKS; }
                default -> { line = c == 0 ? "Right click the pot: plant the seed" : b == 1 ? "Leaves up: thirsty, pour!" : "Leaves down: full, wait"; bar = a / (float) ExamRules.STEPS; }
            }
        }
        boolean moved = com.newuniverse.nusmp.client.ui.move.GuiMove.apply(g, "exam_line", x, 22, 176, 34);
        SealKit.plate(g, x, 22, 176, 34, 8, GrimoireSkin.PARCHMENT, GrimoireSkin.BRASS, 0.94f);
        String time = left() / 60 + ":" + (left() % 60 < 10 ? "0" : "") + left() % 60;
        g.drawString(mc.font, title, x + 10, 27, 0xFF000000 | GrimoireSkin.INK, false);
        g.drawString(mc.font, time, x + 166 - mc.font.width(time), 27, 0xFF000000 | (left() <= 10 ? GrimoireSkin.TITLE : GrimoireSkin.INK), false);
        g.drawString(mc.font, line, x + 10, 38, 0xFF000000 | GrimoireSkin.DIM, false);
        g.fill(x + 10, 49, x + 166, 52, 0xFF000000 | GrimoireSkin.CARD);
        g.fill(x + 10, 49, x + 10 + Math.round(156 * Math.max(0, Math.min(1, bar))), 52, 0xFF000000 | GrimoireSkin.GREEN);
        com.newuniverse.nusmp.client.ui.move.GuiMove.end(g, moved);
    }

    // ------------------------------------------------------------------------------------------------ the things of the tests
    private static void world(RenderLevelStageEvent e) {
        if (now == null || now.get(0) != RUN || e.getStage() != RenderLevelStageEvent.Stage.AFTER_BLOCK_ENTITIES) return;
        Test t = test();
        if (t == null || t == Test.DUEL) return;
        Minecraft mc = Minecraft.getInstance();
        long start = PerfProbe.begin();
        try {
            if (any.isEmpty()) any = new ItemStack(Items.STICK);
            MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
            float partial = e.getPartialTick().getGameTimeDeltaPartialTick(false), time = mc.level.getGameTime() - since + partial;
            double[] ring = ExamRules.ring(now.get(4)), anchor = ExamRules.anchor(now.get(3));
            Vec3 cam = e.getCamera().getPosition(), sand = new Vec3(anchor[0] + 0.5, anchor[1] + ExamRules.FLOOR, anchor[2] + 0.5), mid = sand.add(ring[0], 0, ring[1]);
            int a = now.get(5), b = now.get(6), c = now.get(7);
            PoseStack pose = new PoseStack();
            switch (t) {
                case FLIGHT -> {
                    for (int i = a; i < ExamRules.RINGS; i++) {
                        double[] r = ExamRules.flightRing(i);
                        float yaw = (float) Math.toDegrees(Math.atan2(r[3], r[4]));
                        draw(pose, buffers, cam, sand.add(r[0], r[1], r[2]), yaw, 2.4f, RING, 0);
                        if (i == a) draw(pose, buffers, cam, sand.add(r[0], r[1], r[2]), yaw, 2.4f + 0.05f * (float) Math.sin(time * 0.3f), LIGHT, LightTexture.FULL_BRIGHT);
                    }
                }
                case POWER -> {
                    Vec3 at = mid.add(0, 3, -9);
                    draw(pose, buffers, cam, at, 180, 2, FRAME, 0);
                    for (int i = b; i < 5; i++) draw(pose, buffers, cam, at, 180, 2, WALL[i], 0);
                }
                case AIM -> {
                    for (int i = 0; i < ExamRules.MARKS; i++) if ((a >> i & 1) == 0) {
                        double[] m = ExamRules.mark(i, b + time, c);
                        draw(pose, buffers, cam, mid.add(m[0], m[1], m[2]), 180 + 15 * (float) Math.sin(time * 0.1f + i), (float) (ExamRules.MARK_SIZE * 2 / 17 * 16), MARK, LightTexture.FULL_BRIGHT);
                    }
                }
                default -> {
                    ModelResourceLocation m = a == 0 ? SEED : a < 4 ? b == 1 ? SPROUT : SPROUT_FULL : b == 1 ? BLOOM : BLOOM_FULL;
                    BlockPos pot = BlockPos.containing(mid.x, mid.y, mid.z + 4);
                    float size = 1.2f + 0.15f * a;
                    draw(pose, buffers, cam, Vec3.atBottomCenterOf(pot).add(0, 0.5 * size, 0), 0, size, m, 0);
                }
            }
            buffers.endBatch();
        } finally {
            PerfProbe.end(SECTION, start);
        }
    }

    /** {@code light} 0: the light of the place. The models are centred, their front looks north; {@code yaw} turns them round the upright line. */
    private static void draw(PoseStack pose, MultiBufferSource buffers, Vec3 cam, Vec3 at, float yaw, float size, ModelResourceLocation model, int light) {
        Minecraft mc = Minecraft.getInstance();
        if (light == 0) light = LevelRenderer.getLightColor(mc.level, BlockPos.containing(at));
        pose.pushPose();
        pose.translate(at.x - cam.x, at.y - cam.y, at.z - cam.z);
        pose.mulPose(Axis.YP.rotationDegrees(yaw));
        pose.scale(size, size, size);
        mc.getItemRenderer().render(any, ItemDisplayContext.NONE, false, pose, buffers, light, OverlayTexture.NO_OVERLAY, mc.getModelManager().getModel(model));
        pose.popPose();
    }
}
