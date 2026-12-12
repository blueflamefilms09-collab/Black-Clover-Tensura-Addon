package com.newuniverse.nusmp.realm;

import com.newuniverse.nusmp.realm.RealmPlan.Chest;
import com.newuniverse.nusmp.realm.RealmPlan.Fill;
import com.newuniverse.nusmp.realm.RealmPlan.Plan;
import com.newuniverse.nusmp.realm.RealmRules.Realm;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.RandomizableContainer;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.HashMap;
import java.util.Map;

/**
 * Why (5.35.0): writes the {@link RealmGrand} expansion of a realm in slices so a big build never stalls a server tick: at most {@link #PER_TICK} blocks and {@link #NANOS} ns a tick, only while somebody
 * is in that realm, one job per realm. The place is marked finished ({@code State.grand}) only when the last chest is down; a stop in the middle restarts the (idempotent) job on the next entry.
 */
public final class RealmBuildQueue {
    private RealmBuildQueue() {}

    public static final int PER_TICK = 3000;
    public static final long NANOS = 6_000_000L;

    private static final class Job {
        final ServerLevel level; final Realm realm; final RealmData data; final Plan plan; final int ox, oy, oz;
        int fill; long idx; int chest;
        Job(ServerLevel l, Realm r, RealmData d, Plan p, RealmData.State s) { level = l; realm = r; data = d; plan = p; ox = s.ox; oy = s.oy; oz = s.oz; }
    }

    private static final Map<String, Job> JOBS = new HashMap<>();

    public static void request(ServerLevel level, Realm r, RealmData d) {
        RealmData.State s = d.state(r.id());
        if (!s.built || s.grand >= version(r) || JOBS.containsKey(r.id()) || !RealmConfig.get(RealmConfig.BUILD_ON_ENTRY)) return;
        JOBS.put(r.id(), new Job(level, r, d, RealmGrand.of(r), s));
    }

    /** 5.39.0: the grand build's version per realm; the sea is 2 (the Seabed Temple layer), so a world that built version 1 builds the rest once more (idempotent fills). */
    static int version(Realm r) { return r == Realm.SEA ? 3 : 2; }   // 5.43.0: the design packs (RealmPack) bump both

    public static boolean busy() { return !JOBS.isEmpty(); }

    public static void onTick(ServerTickEvent.Post e) {
        if (JOBS.isEmpty()) return;
        long t0 = System.nanoTime();
        var it = JOBS.values().iterator();
        while (it.hasNext()) {
            Job j = it.next();
            if (j.level.players().isEmpty()) continue;
            try {
                if (step(j, t0)) {
                    j.data.state(j.realm.id()).grand = version(j.realm);
                    j.data.setDirty();
                    it.remove();
                }
            } catch (RuntimeException ex) {
                it.remove();
                com.mojang.logging.LogUtils.getLogger().error("[anime_multiverse] The grand build of " + j.realm.id() + " failed; it stays as far as it got.", ex);
            }
            if (System.nanoTime() - t0 > NANOS) break;
        }
    }

    public static void onStop(ServerStoppedEvent e) { JOBS.clear(); }

    /** Writes up to the budget; true when the job is complete. */
    private static boolean step(Job j, long t0) {
        BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
        int n = 0;
        while (j.fill < j.plan.fills().size()) {
            Fill f = j.plan.fills().get(j.fill);
            BlockState st = RealmBuilder.state(f.block());
            long dx = f.x2() - f.x1() + 1, dy = f.y2() - f.y1() + 1, vol = f.volume();
            while (j.idx < vol) {
                long i = j.idx++;
                m.set(j.ox + f.x1() + (int) (i % dx), j.oy + f.y1() + (int) (i / dx % dy), j.oz + f.z1() + (int) (i / (dx * dy)));
                j.level.setBlock(m, st, 2);
                if (++n >= PER_TICK || ((n & 255) == 0 && System.nanoTime() - t0 > NANOS)) return false;
            }
            j.fill++;
            j.idx = 0;
        }
        while (j.chest < j.plan.chests().size()) {
            Chest c = j.plan.chests().get(j.chest++);
            BlockPos at = new BlockPos(j.ox + c.x(), j.oy + c.y(), j.oz + c.z());
            j.level.setBlock(at, Blocks.CHEST.defaultBlockState(), 2);
            RandomizableContainer.setBlockEntityLootTable(j.level, j.level.getRandom(), at, ResourceKey.<LootTable>create(Registries.LOOT_TABLE, ResourceLocation.parse(c.loot())));
        }
        return true;
    }
}
