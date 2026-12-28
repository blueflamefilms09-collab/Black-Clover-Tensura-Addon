package com.newuniverse.nusmp.labyrinth.mega.entrance;

import com.newuniverse.nusmp.labyrinth.gate.GateRegistry;
import com.newuniverse.nusmp.dungeon.DungeonGuard;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** 7.73.0: writes {@link EntrancePlan} into a world: a chunk at a time while the world is made, or one chunk every second tick for an admin ({@code /multiverse entrance place}). */
public final class EntranceBuilder {
    private EntranceBuilder() {}

    private static final int MAX_FILL = 48, FLAGS = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS, TICKS_PER_CHUNK = 2;

    /** In the order of the plan's numbers. */
    private static final class States {
        static final BlockState[] OF = {null, Blocks.AIR.defaultBlockState(), Blocks.STONE_BRICKS.defaultBlockState(), Blocks.CRACKED_STONE_BRICKS.defaultBlockState(), Blocks.MOSSY_STONE_BRICKS.defaultBlockState(),
                Blocks.DEEPSLATE_TILES.defaultBlockState(), Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState(), Blocks.POLISHED_DEEPSLATE.defaultBlockState(), Blocks.GOLD_BLOCK.defaultBlockState(),
                Blocks.CRYING_OBSIDIAN.defaultBlockState(), Blocks.SEA_LANTERN.defaultBlockState(), Blocks.AMETHYST_BLOCK.defaultBlockState(), GateRegistry.GATE_POOL.get().defaultBlockState(),
                GateRegistry.GATE_HEART.get().defaultBlockState(), Blocks.POLISHED_DEEPSLATE_SLAB.defaultBlockState(), Blocks.POLISHED_BLACKSTONE_SLAB.defaultBlockState(),
                Blocks.LIGHT.defaultBlockState().setValue(net.minecraft.world.level.block.LightBlock.LEVEL, 14)};
    }

    public static BlockState state(int x, int y, int z) { return States.OF[EntrancePlan.at(x, y, z)]; }

    /** The columns x0..x1, z0..z1 (world) of the entrance at this anchor, with a foot under them where the land falls away. */
    static void build(LevelAccessor level, BlockPos anchor, int x0, int z0, int x1, int z1, int flags) {
        BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
        for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++) {
            int dx = x - anchor.getX(), dz = z - anchor.getZ(), lowest = Integer.MAX_VALUE;
            for (int y = EntrancePlan.BOTTOM; y <= EntrancePlan.TOP; y++) {
                BlockState s = state(dx, y, dz);
                if (s == null) continue;
                at.set(x, anchor.getY() + y, z);
                if (!s.isAir()) lowest = Math.min(lowest, y);
                else if (level.getBlockState(at).isAir()) continue;
                level.setBlock(at, s, flags);
            }
            if (lowest > 0) continue;                                                // open land, or only a claw high over it
            for (int n = 0, y = anchor.getY() + lowest - 1; n < MAX_FILL && y > level.getMinBuildHeight(); n++, y--) {
                if (!level.getBlockState(at.set(x, y, z)).canBeReplaced()) break;
                level.setBlock(at, (n < 3 ? Blocks.DIRT : Blocks.STONE).defaultBlockState(), flags);
            }
        }
    }

    /** Puts an entrance into a world that has the old one, or none. {@code done} runs at the end. */
    static void place(ServerLevel level, BlockPos anchor, Runnable done) { step(level, anchor, anchor.getX() - EntrancePlan.REACH >> 4, anchor.getZ() - EntrancePlan.REACH >> 4, done); }

    private static void step(ServerLevel level, BlockPos a, int cx, int cz, Runnable done) {
        int r = EntrancePlan.REACH;
        level.getChunk(cx, cz);
        DungeonGuard.internal(() -> build(level, a, Math.max(a.getX() - r, cx << 4), Math.max(a.getZ() - r, cz << 4), Math.min(a.getX() + r, (cx << 4) + 15), Math.min(a.getZ() + r, (cz << 4) + 15), FLAGS));
        int nx = cx + 1, nz = cz;
        if (nx << 4 > a.getX() + r) { nx = a.getX() - r >> 4; nz++; }
        if (nz << 4 > a.getZ() + r) { done.run(); return; }
        int fx = nx, fz = nz;
        com.newuniverse.nusmp.book.SpellRuntime.later(level, TICKS_PER_CHUNK, () -> step(level, a, fx, fz, done));
    }
}
