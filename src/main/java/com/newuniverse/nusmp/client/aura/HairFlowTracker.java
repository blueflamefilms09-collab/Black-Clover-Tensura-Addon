package com.newuniverse.nusmp.client.aura;

import com.newuniverse.nusmp.saiyan.HairFlow;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.common.NeoForge;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/**
 * Why (6.43.0): one {@link HairFlow.State} per drawn head (players and the Goku boss), keyed by entity id, ticked once per client tick of that entity from its own movement, so the hair reacts to
 * ki, running, turning, falling and a new form. Cost: a tiny state per drawn Saiyan (at most 10 are drawn per frame, the map is pruned past 32 entries and cleared on logout), one short-lived
 * Flow record per drawn full-detail hair per frame. Client only, render thread only.
 */
final class HairFlowTracker {
    private HairFlowTracker() {}

    private static final class E { final HairFlow.State st = new HairFlow.State(); int tick = Integer.MIN_VALUE, form = -1; long seen; }
    private static final Map<Integer, E> MAP = new HashMap<>();

    static void init() { NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut e) -> MAP.clear()); }

    /** The flow for this entity now; null when the setting {@code saiyan.flowingHair} is off. {@code ki}: 0 calm, .25 a form is on, 1 transforming. {@code form}: any id that changes when the form does. */
    static HairFlow.Flow flow(LivingEntity e, float ki, int form, float partial) {
        if (!SaiyanLookClientConfig.flowingHair()) return null;
        E s = MAP.computeIfAbsent(e.getId(), k -> new E());
        long game = e.level().getGameTime();
        int now = e.tickCount;
        if (s.tick != now) {
            boolean fresh = s.tick == Integer.MIN_VALUE || Math.abs(now - s.tick) > 5;
            float rad = e.yBodyRot * Mth.DEG_TO_RAD;
            double mx = e.getX() - e.xo, mz = e.getZ() - e.zo;
            float fwd = fresh ? 0f : (float) (-Math.sin(rad) * mx + Math.cos(rad) * mz);
            float yaw = fresh ? 0f : Mth.wrapDegrees(e.yHeadRot - e.yHeadRotO);
            float down = fresh ? 0f : (float) (e.yo - e.getY());
            s.st.tick(ki, fwd, yaw, down, !fresh && form != s.form);
            s.tick = now;
            s.form = form;
        }
        s.seen = game;
        if (MAP.size() > 32) for (Iterator<E> it = MAP.values().iterator(); it.hasNext();) if (game - it.next().seen > 200) it.remove();
        return s.st.at(partial);
    }
}
