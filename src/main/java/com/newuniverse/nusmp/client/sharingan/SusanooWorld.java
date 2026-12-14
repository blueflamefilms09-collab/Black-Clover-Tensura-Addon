package com.newuniverse.nusmp.client.sharingan;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.newuniverse.nusmp.client.bossmesh.BossMeshDraw;
import com.newuniverse.nusmp.perf.PerfProbe;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.common.NeoForge;

/**
 * Why (5.78.0): Susano'o never showed ("it just does the abilities"): a player layer is not drawn in first person, and lags the server flag. This draws the giant in the world for every flagged player, the local one
 * included, from the new Blender-free script model {@code susano_body} (a FALLBACK model: tools/gen_susanoo_model.py, 105 cubes, not made in Blender or Blockbench), 1.9x life size so it is bigger than Kakashi's.
 * It replaces {@link SusanooLayer} while {@link #ON} (the old layer stays registered). Cost: nothing without the flag; with it one model (about 5000 vertices) twice a frame per flagged player within 64 blocks, at most 8 players.
 */
public final class SusanooWorld {
    private SusanooWorld() {}

    /** True while this renderer replaces the old player layer. */
    public static final boolean ON = true;
    private static final PerfProbe.Section SECTION = PerfProbe.section("c.susanoo.world");
    /** The six levels of the anime (docs/susanoo.md): rib cage, skeleton, complete, armoured, perfect (wings), standing samurai with legs and sword. Blender meshes tools/blender/susanoo.py (5.80.0). */
    private static final BossMeshDraw[] STAGES = {new BossMeshDraw("susano_s1"), new BossMeshDraw("susano_s2"), new BossMeshDraw("susano_s3"), new BossMeshDraw("susano_s4"), new BossMeshDraw("susano_s5"), new BossMeshDraw("susano_s6")};
    /** Ticks after it rises at which each stage begins. */
    private static final int[] STAGE_AT = {0, 30, 70, 120, 180, 260};
    private static final float[] SIZE = {0.8f, 0.9f, 1.0f, 1.1f, 1.2f, 1.35f};   // 5.82.0: was 1.3..2.4 ("so giant"): now a little bigger than the player
    private static final java.util.Map<Integer, Long> RISEN = new java.util.HashMap<>();

    static int stageFor(long age) { int s = 0; for (int i = 1; i < STAGE_AT.length; i++) if (age >= STAGE_AT[i]) s = i; return s; }
    private static final double FAR2 = 64.0 * 64.0;

    public static void init() { NeoForge.EVENT_BUS.addListener(SusanooWorld::onStage); }

    private static void onStage(RenderLevelStageEvent e) {
        if (e.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        long t0 = PerfProbe.begin();
        try {
            float partial = e.getPartialTick().getGameTimeDeltaPartialTick(false);
            Vec3 cam = e.getCamera().getPosition();
            PoseStack pose = new PoseStack();
            var buffers = mc.renderBuffers().bufferSource();
            int drawn = 0;
            long now = mc.level.getGameTime();
            RISEN.keySet().removeIf(id -> !SharinganEyeLayer.susanoo(id));
            for (AbstractClientPlayer p : mc.level.players()) {
                if (drawn >= 8) break;
                if (!SharinganEyeLayer.susanoo(p.getId()) || p.isInvisible() || p.isSpectator()) continue;
                double x = Mth.lerp(partial, p.xo, p.getX()), y = Mth.lerp(partial, p.yo, p.getY()), z = Mth.lerp(partial, p.zo, p.getZ());
                double dx = x - cam.x, dy = y - cam.y, dz = z - cam.z;
                if (dx * dx + dy * dy + dz * dz > FAR2) continue;
                drawn++;
                long age = now - RISEN.computeIfAbsent(p.getId(), k -> now);
                int stage = stageFor(age);
                                pose.pushPose();
                pose.translate(dx, dy, dz);
                pose.mulPose(Axis.YP.rotationDegrees(-Mth.rotLerp(partial, p.yBodyRotO, p.yBodyRot)));
                float grow = SIZE[stage] * (0.85f + 0.15f * Math.min(1f, (age - STAGE_AT[stage] + partial) / 40f));   // each level swells a little as it forms
                pose.scale(grow, grow, grow);
                pose.translate(0, 0, 0);
                STAGES[stage].draw(pose, buffers, 0xF000F0, 0xE6FFFFFF, 0xFFFFFFFF, dx * dx + dy * dy + dz * dz);
                pose.popPose();
            }
            if (drawn > 0) buffers.endBatch();
        } finally {
            PerfProbe.end(SECTION, t0);
        }
    }
}
