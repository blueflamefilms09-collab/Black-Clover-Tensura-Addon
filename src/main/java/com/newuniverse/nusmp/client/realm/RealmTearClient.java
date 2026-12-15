package com.newuniverse.nusmp.client.realm;

import com.mojang.blaze3d.vertex.PoseStack;
import com.newuniverse.nusmp.client.labyrinth.rift.MegaRiftRenderer;
import com.newuniverse.nusmp.labyrinth.mega.rift.RiftRules;
import com.newuniverse.nusmp.realm.RealmTearNet;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.common.NeoForge;

import java.util.List;

/**
 * Why (5.76.0): draws the realm tears and gates as real rifts: the same jagged slit, nebula core, rim, strands and shards as the dungeon rifts ({@link MegaRiftRenderer#draw}), tinted for the realm:
 * violet and forest-green for the Witches' Forest, aqua over deep blue for the Hidden Sea Temple, with a brighter rim on a gate a player made. Client only draws: the list comes from
 * {@link RealmTearNet} once a second and lapses after three seconds without one. Cost: at most {@code RealmTearNet.MAX} tears, each under the rift renderer's own budget (1536 vertices at full detail,
 * nothing past 84 blocks), and no allocation per frame beyond the pose stack.
 */
public final class RealmTearClient {
    private RealmTearClient() {}

    private static final int[] ACCENT = {0xC27BFF, 0x4FE3FF}, SKY = {0x4FE08A, 0x1C6CD8};
    private static volatile List<RealmTearNet.Entry> tears = List.of();
    private static long receivedAt = Long.MIN_VALUE, firstSeen;

    public static void init(IEventBus modBus) {
        RealmTearNet.client = p -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.level == null) return;
            long now = mc.level.getGameTime();
            if (now - receivedAt > 80) firstSeen = now;      // a new run of tears opens from nothing
            tears = p.list();
            receivedAt = now;
        };
        NeoForge.EVENT_BUS.addListener(RealmTearClient::onStage);
    }

    private static void onStage(RenderLevelStageEvent e) {
        if (e.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES) return;
        List<RealmTearNet.Entry> list = tears;
        Minecraft mc = Minecraft.getInstance();
        if (list.isEmpty() || mc.level == null) return;
        long now = mc.level.getGameTime();
        if (now - receivedAt > 60) { tears = List.of(); return; }
        float partial = e.getPartialTick().getGameTimeDeltaPartialTick(false);
        Vec3 cam = e.getCamera().getPosition();
        PoseStack pose = new PoseStack();
        var buffers = mc.renderBuffers().bufferSource();
        int drawn = 0;
        for (RealmTearNet.Entry t : list) {
            float age = now - firstSeen + partial;
            int left = t.left() - (int) (now - receivedAt);
            float open = RiftRules.openness((int) age, Math.max(0, left));
            if (open <= 0.02f) continue;
            double fy = t.y() - 1.2;                                   // a tear floats 1.2 blocks over the ground it opened on
            if (RealmPortalConfig.frames()) {                                // 6.1.0: the End-portal-frame look (the rift slit stays behind frameStyle = false)
                double dx = t.x() - cam.x, dz = t.z() - cam.z;
                if (dx * dx + dz * dz > RealmFramePortal.RANGE * RealmFramePortal.RANGE || drawn++ >= RealmFramePortal.MAX_DRAWN) continue;
                RealmFramePortal.draw(mc, pose, buffers, cam.x, cam.y, cam.z, t.x(), fy, t.z(), t.gate(), open, ACCENT[t.realm()]);
                continue;
            }
            long seed = (Double.doubleToLongBits(t.x()) * 31L) ^ Double.doubleToLongBits(t.z());
            pose.pushPose();
            pose.translate(t.x() - cam.x, fy - cam.y, t.z() - cam.z);
            MegaRiftRenderer.draw(cam, t.x(), fy, t.z(), seed, age, open, ACCENT[t.realm()], SKY[t.realm()], pose, buffers);
            pose.popPose();
        }
        buffers.endBatch();
    }
}
