package com.newuniverse.nusmp.arc.goku;

import com.newuniverse.nusmp.avatar.TensuraBridge;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Why (5.40.0): Goku carries 1 to 100 billion Existence Points, and Tensura pays a killer EP out of the victim's EP, so beating him paid about 600 million EP. Tensura's formula is not ours to change, so the
 * limit is put on the result: when Goku dies, each player who was fighting him is remembered with the base EP they had; for the next 10 seconds (Tensura may pay at once or a little later) a player whose
 * base EP rose by more than {@code epRewardCap} (default 500,000) is set back to {@code before + cap}. Setting {@code goku_boss.epRewardCap}, 0 = off (Tensura's own payout). Cost: nothing unless he
 * dies; then at most {@link #MAX_WATCH} players, one EP read each every 10 ticks for 200 ticks. Server side, keyed by player UUID.
 */
public final class GokuEpReward {
    private GokuEpReward() {}

    static final int MAX_WATCH = 16, WINDOW_TICKS = 200, EVERY = 10;
    private record Watch(double before, long until) {}
    private static final Map<UUID, Watch> WATCH = new HashMap<>();

    /** Pure rule: the EP to leave a player with. {@code now} is returned unchanged unless it rose by more than {@code cap} over {@code before} (cap <= 0 or a bad number: unchanged). */
    public static double limited(double before, double now, double cap) {
        if (!(cap > 0.0) || !Double.isFinite(cap) || !Double.isFinite(before) || !Double.isFinite(now)) return now;
        return now - before > cap ? before + cap : now;
    }

    static void onBossDeath(LivingDeathEvent e) {
        if (!(e.getEntity() instanceof GokuBoss b) || b.level().isClientSide) return;
        double cap = GokuBossConfig.epRewardCap();
        if (!(cap > 0.0)) return;
        MinecraftServer server = b.level().getServer();
        if (server == null) return;
        long until = server.overworld().getGameTime() + WINDOW_TICKS;
        for (UUID id : b.fighters()) {
            if (WATCH.size() >= MAX_WATCH) break;
            ServerPlayer p = server.getPlayerList().getPlayer(id);
            if (p != null) WATCH.put(id, new Watch(TensuraBridge.baseMaxEp(p), until));
        }
    }

    static void onTick(ServerTickEvent.Post e) {
        if (WATCH.isEmpty() || e.getServer().getTickCount() % EVERY != 0) return;
        long now = e.getServer().overworld().getGameTime();
        double cap = GokuBossConfig.epRewardCap();
        var it = WATCH.entrySet().iterator();
        while (it.hasNext()) {
            var en = it.next();
            ServerPlayer p = e.getServer().getPlayerList().getPlayer(en.getKey());
            if (p == null || now > en.getValue().until()) { it.remove(); continue; }
            double have = TensuraBridge.baseMaxEp(p), want = limited(en.getValue().before(), have, cap);
            if (want < have) {
                try { io.github.manasmods.tensura.util.EnergyHelper.setBaseMaxEP(p, want); } catch (RuntimeException | LinkageError noTensura) { /* no Tensura data: nothing to limit */ }
            }
        }
    }

    static void clear() { WATCH.clear(); }
}
