package com.newuniverse.nusmp.wizard.tower;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.newuniverse.nusmp.dungeon.DungeonGuard;
import com.newuniverse.nusmp.multiverse.MultiverseConfig;
import net.minecraft.commands.arguments.blocks.BlockStateParser;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** 7.26.0: writes the plan into a world: a chunk at a time while the world is made, or over a few seconds for an admin ({@code /multiverse tower place}). */
public final class TowerBuilder {
    private TowerBuilder() {}

    private static final int MAX_FILL = 64, FLAGS = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS, TICKS_PER_CHUNK = 2;
    private static volatile BlockState[] states;

    private static BlockState[] states() {
        BlockState[] s = states;
        if (s == null) {
            var names = TowerPlan.get().names;
            s = new BlockState[names.size()];
            for (int i = 1; i < s.length; i++) {
                try { s[i] = BlockStateParser.parseForBlock(BuiltInRegistries.BLOCK.asLookup(), names.get(i), false).blockState(); }
                catch (CommandSyntaxException e) { throw new IllegalStateException("The Grimoire Tower's plan names an unknown block: " + names.get(i), e); }
            }
            states = s;
        }
        return s;
    }

    /** The columns x0..x1, z0..z1 (world) of the tower at this anchor. */
    static void build(LevelAccessor level, BlockPos anchor, int x0, int z0, int x1, int z1, int flags) {
        build(level, TowerPlan.get(), states(), TowerPlan.HELD_RADIUS, anchor, x0, z0, x1, z1, flags);
        BlockPos secret = anchor.offset(TowerPlan.SECRET[0], TowerPlan.SECRET[1], TowerPlan.SECRET[2]);
        if (secret.getX() >= x0 && secret.getX() <= x1 && secret.getZ() >= z0 && secret.getZ() <= z1) fillSecret(level, anchor);
    }

    /** The same for any building of this form (the exam's coliseum). {@code states}: the blocks of the plan's names; {@code held}: how far round the anchor the land above the ground is cleared. */
    public static void build(LevelAccessor level, TowerPlan plan, BlockState[] states, int held, BlockPos anchor, int x0, int z0, int x1, int z1, int flags) {
        BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
        for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++) {
            int dx = x - anchor.getX(), dz = z - anchor.getZ();
            boolean yard = dx * dx + dz * dz <= held * held;
            int[] lowest = {Integer.MAX_VALUE};
            plan.column(dx, dz, (y, id) -> {
                at.set(anchor.getX() + dx, anchor.getY() + y, anchor.getZ() + dz);
                if (id != 0) {
                    lowest[0] = Math.min(lowest[0], y);
                    level.setBlock(at, states[id], flags);
                } else if ((yard && y >= 0 || y >= 0 && y < 12 && lowest[0] < 0) && !level.getBlockState(at).isAir()) level.setBlock(at, Blocks.AIR.defaultBlockState(), flags);        // a hill or a tree within the ring wall or on the road
            });
            if (!yard && lowest[0] > 0) continue;                                    // the open land beside the road
            boolean bare = lowest[0] > 0;                                             // no floor here: grass
            for (int n = 0, y = anchor.getY() + (bare ? 0 : lowest[0]) - 1; n < MAX_FILL && y > level.getMinBuildHeight(); n++, y--) {
                if (!level.getBlockState(at.set(x, y, z)).canBeReplaced()) break;
                level.setBlock(at, (bare && n == 0 ? Blocks.GRASS_BLOCK : n < 4 ? Blocks.DIRT : Blocks.STONE).defaultBlockState(), flags);
            }
        }
    }

    private static final net.minecraft.world.level.block.state.BlockState GLOW = Blocks.LIGHT.defaultBlockState().setValue(net.minecraft.world.level.block.LightBlock.LEVEL, 15);
    private static java.util.concurrent.CompletableFuture<java.util.Map<Long, java.util.List<int[]>>> glow;
    private static final java.util.Set<BlockPos> LIT = new java.util.HashSet<>();

    /**
     * Lights the inside of a standing tower ({@link TowerGlow}) or takes those lights out again (setting tower.brightInside): one chunk every second tick, only loaded ones, once per tower and server start.
     * A light goes only where the world has air, so nothing anybody built is lost. True when it began.
     */
    static boolean light(ServerLevel level, BlockPos anchor) {
        if (LIT.contains(anchor)) return false;
        if (glow == null) glow = java.util.concurrent.CompletableFuture.supplyAsync(() -> {
            java.util.Map<Long, java.util.List<int[]>> by = new java.util.HashMap<>();
            for (int[] c : TowerGlow.cells()) by.computeIfAbsent(net.minecraft.world.level.ChunkPos.asLong(c[0] >> 4, c[2] >> 4), k -> new java.util.ArrayList<>()).add(c);
            return by;                                                                    // squares of 16 x 16 from the anchor: about as many lights each as a chunk has
        }, net.minecraft.Util.backgroundExecutor());
        if (!glow.isDone() || glow.isCompletedExceptionally()) return false;
        if (!level.hasChunksAt(anchor.offset(-TowerGlow.REACH, 0, -TowerGlow.REACH), anchor.offset(TowerGlow.REACH, 0, TowerGlow.REACH))) return false;
        LIT.add(anchor.immutable());
        glowStep(level, anchor, java.util.List.copyOf(glow.join().values()), 0, MultiverseConfig.get(MultiverseConfig.TOWER_BRIGHT_INSIDE));
        return true;
    }

    private static void glowStep(ServerLevel level, BlockPos anchor, java.util.List<java.util.List<int[]>> parts, int n, boolean on) {
        if (n >= parts.size()) return;
        glowAt(level, anchor, parts.get(n), on);
        com.newuniverse.nusmp.book.SpellRuntime.later(level, TICKS_PER_CHUNK, () -> glowStep(level, anchor, parts, n + 1, on));
    }

    /** How many lights were put in, or taken out. */
    static int glowAt(ServerLevel level, BlockPos anchor, java.util.List<int[]> cells, boolean on) {
        int[] n = {0};
        DungeonGuard.internal(() -> {
            for (int[] c : cells) {
                BlockPos at = anchor.offset(c[0], c[1], c[2]);
                if (!level.isLoaded(at)) continue;
                BlockState is = level.getBlockState(at);
                if ((on ? is.isAir() : is == GLOW) && level.setBlock(at, on ? GLOW : Blocks.AIR.defaultBlockState(), FLAGS)) n[0]++;
            }
        });
        return n[0];
    }

    /** The setting was changed, or the server stopped: every tower is looked at again on the next visit. */
    static void relight() { LIT.clear(); }

    /** The hidden chest: one real item, no loot table (so a mod that gives every player their own loot leaves it alone): one per world, first come, first served. */
    static boolean fillSecret(LevelAccessor level, BlockPos anchor) {
        if (!(level.getBlockEntity(anchor.offset(TowerPlan.SECRET[0], TowerPlan.SECRET[1], TowerPlan.SECRET[2])) instanceof ChestBlockEntity chest)) return false;
        ResourceLocation id = ResourceLocation.tryParse(MultiverseConfig.get(MultiverseConfig.TOWER_SECRET_ITEM));
        Item item = id == null ? Items.AIR : BuiltInRegistries.ITEM.get(id);
        chest.clearContent();
        if (item != Items.AIR) chest.setItem(13, new ItemStack(item));
        chest.setChanged();
        return item != Items.AIR;
    }

    /** Puts a tower into a world that has none, one chunk every second tick. {@code done} runs at the end. */
    static void place(ServerLevel level, BlockPos anchor, Runnable done) {
        place(level, TowerPlan.get(), anchor, (x0, z0, x1, z1) -> build(level, anchor, x0, z0, x1, z1, FLAGS), done);
    }

    /** The coliseum, the same way. */
    public static void place(ServerLevel level, TowerPlan plan, BlockState[] states, int held, BlockPos anchor, Runnable done) {
        place(level, plan, anchor, (x0, z0, x1, z1) -> build(level, plan, states, held, anchor, x0, z0, x1, z1, FLAGS), done);
    }

    private interface Columns { void build(int x0, int z0, int x1, int z1); }

    private static void place(ServerLevel level, TowerPlan t, BlockPos anchor, Columns part, Runnable done) {
        step(level, t, anchor, part, (anchor.getX() + t.x0) >> 4, (anchor.getZ() + t.z0) >> 4, done);
    }

    private static void step(ServerLevel level, TowerPlan t, BlockPos anchor, Columns part, int cx, int cz, Runnable done) {
        int x0 = anchor.getX() + t.x0, z0 = anchor.getZ() + t.z0, x1 = anchor.getX() + t.x1, z1 = anchor.getZ() + t.z1;
        level.getChunk(cx, cz);
        DungeonGuard.internal(() -> part.build(Math.max(x0, cx << 4), Math.max(z0, cz << 4), Math.min(x1, (cx << 4) + 15), Math.min(z1, (cz << 4) + 15)));
        int nx = cx + 1, nz = cz;
        if (nx << 4 > x1) { nx = x0 >> 4; nz++; }
        if (nz << 4 > z1) { done.run(); return; }
        int fx = nx, fz = nz;
        com.newuniverse.nusmp.book.SpellRuntime.later(level, TICKS_PER_CHUNK, () -> step(level, t, anchor, part, fx, fz, done));
    }
}
