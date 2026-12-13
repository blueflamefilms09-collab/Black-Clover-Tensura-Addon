package com.newuniverse.nusmp.client.sharingan;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.newuniverse.nusmp.client.geo.GeoDraw;
import com.newuniverse.nusmp.client.geo.GeoSpec;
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
    private static final GeoSpec SPEC = GeoSpec.of("susano", "body");
    private static final float SCALE = 1.9f;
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
            for (AbstractClientPlayer p : mc.level.players()) {
                if (drawn >= 8) break;
                if (!SharinganEyeLayer.susanoo(p.getId()) || p.isInvisible() || p.isSpectator()) continue;
                double x = Mth.lerp(partial, p.xo, p.getX()), y = Mth.lerp(partial, p.yo, p.getY()), z = Mth.lerp(partial, p.zo, p.getZ());
                double dx = x - cam.x, dy = y - cam.y, dz = z - cam.z;
                if (dx * dx + dy * dy + dz * dz > FAR2) continue;
                drawn++;
                float seconds = (p.tickCount + partial) / 20f;
                pose.pushPose();
                pose.translate(dx, dy, dz);
                pose.mulPose(Axis.YP.rotationDegrees(-Mth.rotLerp(partial, p.yBodyRotO, p.yBodyRot)));
                pose.scale(SCALE, SCALE, SCALE);
                GeoDraw.paint(pose, buffers, SPEC, "idle", seconds, GeoDraw.Space.PROP, GeoDraw.Layer.TRANSLUCENT, 0xF000F0, 0xB0FFFFFF, 0xFFFFFFFF);
                pose.popPose();
            }
            if (drawn > 0) buffers.endBatch();
        } finally {
            PerfProbe.end(SECTION, t0);
        }
    }
}
