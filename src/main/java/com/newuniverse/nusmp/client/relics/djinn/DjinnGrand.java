package com.newuniverse.nusmp.client.relics.djinn;

import com.mojang.blaze3d.vertex.PoseStack;
import com.newuniverse.nusmp.relics.djinn.Djinn;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

/**
 * The Extreme Magics of the Djinns that act for themselves ({@link DjinnAct#grand}): each stands in the world where it was cast, from the start of its charge until its last ring is gone. It is driven by the state
 * packets the client gets anyway (phase 4 begins it, the pulse is the strike, a phase below 4 without a pulse means it was called off). At most {@link #MAX} at a time, none beyond {@link #FAR} blocks, thinner
 * from {@link #NEAR} on. Render thread only.
 */
final class DjinnGrand {
    private DjinnGrand() {}

    private static final int MAX = 4;
    private static final double NEAR = 40, FAR = 128;

    private static final class Cast {
        DjinnAct act;
        double x, y, z;
        float yaw;
        int id;
        long start, blast;
    }

    private static final Cast[] CASTS = new Cast[MAX];
    static { for (int i = 0; i < MAX; i++) CASTS[i] = new Cast(); }

    /** A state packet of entity {@code id} arrived. */
    static void hear(Entity e, int id, Djinn d, int phase, int pulse, boolean dark, long now) {
        Cast mine = null, free = null;
        for (Cast c : CASTS) {
            if (c.act != null && (over(c, now) >= DjinnAct.AFTER || now < c.start)) c.act = null;
            if (c.act == null) free = c;
            else if (c.id == id && c.blast < 0) mine = c;
        }
        if (mine != null) {
            if (pulse > 0) mine.blast = now - (20 - Math.min(20, pulse));
            else if (phase < 4) mine.act = null;                               // let go before it struck
            return;
        }
        DjinnAct a = d == null || dark || phase != 4 || pulse > 0 ? null : DjinnAct.of(d);
        if (a == null || e == null || free == null) return;
        for (Cast c : CASTS) if (c.act != null && c.id == id && now - c.blast < 20) return;      // still the same casting: its strikes follow each other
        free.act = a;
        free.id = id;
        free.x = e.getX();
        free.y = e.getY();
        free.z = e.getZ();
        free.yaw = e.getYRot();
        free.start = now;
        free.blast = -1;
    }

    /** Ticks since the strike; negative while it charges. A strike that is never heard of ends the picture too. */
    private static float over(Cast c, float now) { return c.blast >= 0 ? now - c.blast : now - c.start > DjinnAct.CHARGE + 40f ? DjinnAct.AFTER : Math.min(-0.01f, now - c.start - DjinnAct.CHARGE); }

    static void clear() { for (Cast c : CASTS) c.act = null; }

    static void onLevel(RenderLevelStageEvent e) {
        if (e.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        float partial = e.getPartialTick().getGameTimeDeltaPartialTick(false);
        Vec3 eye = e.getCamera().getPosition();
        int own = e.getCamera().isDetached() ? -1 : e.getCamera().getEntity().getId();
        MultiBufferSource.BufferSource buffers = null;
        for (Cast c : CASTS) {
            if (c.act == null) continue;
            float b = over(c, mc.level.getGameTime() + partial);
            if (b >= DjinnAct.AFTER) { c.act = null; continue; }
            double far = Math.sqrt(eye.distanceToSqr(c.x, c.y, c.z));
            if (far > FAR) continue;
            if (buffers == null) buffers = mc.renderBuffers().bufferSource();
            PoseStack pose = e.getPoseStack();
            float k = c.act.grandScale() / 16f;
            pose.pushPose();
            pose.translate(c.x - eye.x, c.y - eye.y, c.z - eye.z);
            pose.scale(k, -k, k);
            pose.translate(0f, -24f, 0f);
            for (int pass = 0; pass < 2; pass++) {
                DjinnSolid x = DjinnSolid.begin(pose, buffers, pass == 1);
                if (far > NEAR) x.detail *= (float) (1.0 - 0.5 * (far - NEAR) / (FAR - NEAR));
                if (c.id == own) x.clear = 5f;
                DjinnAct.OWN = c.id == own;
                DjinnAct.YAW = c.yaw;
                c.act.grand(x, b, c.id);
            }
            pose.popPose();
        }
        if (buffers != null) buffers.endLastBatch();
    }
}
