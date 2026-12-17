package com.newuniverse.nusmp.realm;

import com.mojang.logging.LogUtils;
import com.newuniverse.nusmp.realm.RealmPlan.Chest;
import com.newuniverse.nusmp.realm.RealmPlan.Fill;
import com.newuniverse.nusmp.realm.RealmPlan.Plan;
import com.newuniverse.nusmp.realm.RealmRules.Realm;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.storage.loot.LootTable;
import org.slf4j.Logger;

import java.util.HashMap;
import java.util.Map;

/**
 * Why (5.33.0): the first player to enter a realm builds its place, once. This finds a good origin without loading any chunk (a spiral of at most {@link #SEARCH} samples of the
 * generator's own height, five per candidate), loads only the chunks the plan touches ({@code Plan.radius} round the origin, at most about 20), writes the plan's boxes with flag 2 (no
 * neighbour updates, so nothing cascades) and puts loot in the chests once: a chest that is emptied stays empty, nothing here ever refills it. The state is saved before the first
 * block is written so a crash cannot build a second village on top of the first. Worst case: one build per realm per world, at most {@link RealmPlan#MAX_BLOCKS} blocks, about 20 chunks.
 */
public final class RealmBuilder {
    private RealmBuilder() {}

    private static final Logger LOG = LogUtils.getLogger();
    /** Candidate origins looked at, at most. */
    public static final int SEARCH = 400;
    private static final Map<String, BlockState> STATES = new HashMap<>();

    public static Plan plan(Realm r) { return r == Realm.WITCHES ? RealmPlan.witches() : RealmPlan.seaTemple(); }

    /** Finds an origin for the realm, as {x, groundTopY, z}: flat ground above the sea for the forest, a flat seabed deep enough to drown the temple for the sea. Never loads a chunk. */
    public static int[] findOrigin(ServerLevel level, Realm r) {
        ChunkGenerator gen = level.getChunkSource().getGenerator();
        RandomState rs = level.getChunkSource().randomState();
        boolean forest = r == Realm.WITCHES;
        Heightmap.Types type = forest ? Heightmap.Types.WORLD_SURFACE_WG : Heightmap.Types.OCEAN_FLOOR_WG;
        int[] best = null;
        int bestSpread = Integer.MAX_VALUE;
        for (int k = 0; k < SEARCH; k++) {
            int[] c = RealmRules.spiral(k, 16);
            int[] hs = new int[5];
            int[][] pts = {{0, 0}, {-14, -14}, {14, -14}, {-14, 14}, {14, 14}};
            for (int i = 0; i < 5; i++) hs[i] = gen.getBaseHeight(c[0] + pts[i][0], c[1] + pts[i][1], type, level, rs) - 1;
            int lo = Integer.MAX_VALUE, hi = Integer.MIN_VALUE;
            for (int h : hs) { lo = Math.min(lo, h); hi = Math.max(hi, h); }
            boolean ok = forest ? RealmRules.flatEnough(hs, 66, 100, 5) : RealmRules.flatEnough(hs, 18, 46, 4);
            if (ok) return new int[]{c[0], hs[0], c[1]};
            if (best == null || hi - lo < bestSpread) { best = new int[]{c[0], hs[0], c[1]}; bestSpread = hi - lo; }
        }
        LOG.warn("[anime_multiverse] No flat place was found for the realm {}; the flattest spot is used.", r.id());
        return best == null ? new int[]{0, forest ? 70 : 40, 0} : best;
    }

    /** Builds the realm if it has not been built; true when it stands (or building is switched off). Server thread only. */
    public static boolean ensureBuilt(ServerLevel level, Realm r, RealmData d) {
        RealmData.State s = d.state(r.id());
        if (s.built) return true;
        int[] o = findOrigin(level, r);
        s.built = true;
        s.ox = o[0];
        s.oy = o[1];
        s.oz = o[2];
        d.setDirty();                                                                       // saved first: a crash never builds the place twice
        if (!RealmConfig.get(RealmConfig.BUILD_ON_ENTRY)) return true;
        try {
            place(level, r, s);
        } catch (RuntimeException ex) {
            LOG.error("[anime_multiverse] Building the realm " + r.id() + " failed; the rest of it is bare terrain.", ex);
        }
        return true;
    }

    private static void place(ServerLevel level, Realm r, RealmData.State s) {
        Plan p = plan(r);
        int minX = Integer.MAX_VALUE, maxX = Integer.MIN_VALUE, minZ = Integer.MAX_VALUE, maxZ = Integer.MIN_VALUE;
        for (Fill f : p.fills()) {
            minX = Math.min(minX, f.x1());
            maxX = Math.max(maxX, f.x2());
            minZ = Math.min(minZ, f.z1());
            maxZ = Math.max(maxZ, f.z2());
        }
        minX += s.ox;
        maxX += s.ox;
        minZ += s.oz;
        maxZ += s.oz;
        for (int cx = minX >> 4; cx <= maxX >> 4; cx++) for (int cz = minZ >> 4; cz <= maxZ >> 4; cz++) level.getChunk(cx, cz);
        long written = 0;
        BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
        for (Fill f : p.fills()) {
            BlockState st = state(f.block());
            for (int x = f.x1(); x <= f.x2(); x++) for (int y = f.y1(); y <= f.y2(); y++) for (int z = f.z1(); z <= f.z2(); z++) {
                m.set(s.ox + x, s.oy + y, s.oz + z);
                level.setBlock(m, st, 2);
                written++;
            }
        }
        for (Chest c : p.chests()) {
            BlockPos at = new BlockPos(s.ox + c.x(), s.oy + c.y(), s.oz + c.z());
            level.setBlock(at, Blocks.CHEST.defaultBlockState(), 2);
            RandomizableContainer.setBlockEntityLootTable(level, level.getRandom(), at, ResourceKey.<LootTable>create(Registries.LOOT_TABLE, ResourceLocation.parse(c.loot())));
        }
        LOG.info("[anime_multiverse] Built the realm {} at {} {} {} ({} blocks).", r.id(), s.ox, s.oy, s.oz, written);
    }

    /** The block of a plan id; an id the registry does not know becomes stone bricks (a test pins the real ids). */
    static BlockState state(String id) {
        return STATES.computeIfAbsent(id, k -> {
            Block b = BuiltInRegistries.BLOCK.getOptional(ResourceLocation.parse(k)).orElse(Blocks.STONE_BRICKS);
            BlockState d = b.defaultBlockState();
            return b instanceof net.minecraft.world.level.block.LeavesBlock ? d.setValue(net.minecraft.world.level.block.LeavesBlock.PERSISTENT, true) : d;   // never decays
        });
    }
}
