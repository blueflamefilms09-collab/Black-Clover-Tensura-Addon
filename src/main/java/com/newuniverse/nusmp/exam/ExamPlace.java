package com.newuniverse.nusmp.exam;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.newuniverse.nusmp.dungeon.DungeonGuard;
import com.newuniverse.nusmp.wizard.tower.TowerPlan;
import net.minecraft.commands.arguments.blocks.BlockStateParser;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.Arrays;
import java.util.Comparator;

/**
 * The coliseum of the exam: its plan ({@code wizard_tower/coliseum.bin}, made by {@code make_buildings.py game out.bin coliseum}), the four copies in the dimension of the arenas where exams run, and the slow
 * building of a copy (once, {@code exam.buildBlocksPerTick} at a time). The copies stand at negative coordinates, where {@code ArenaGrid} has no sites, 512 blocks apart.
 */
public final class ExamPlace {
    private ExamPlace() {}

    static final int FLOOR = ExamRules.FLOOR, REACH = 74, COPIES = 4;
    private static final int FLAGS = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS;

    private static final class Holder { static final TowerPlan PLAN = TowerPlan.read(ExamRules.PLACE); }

    public static TowerPlan plan() { return Holder.PLAN; }

    private static BlockState[] states;
    /** Every column (x, z) of the plan, chunk after chunk; the same for every copy, whose anchors are whole chunks. */
    private static int[][] order;

    static synchronized BlockState[] states() {
        if (states == null) {
            BlockState[] s = new BlockState[plan().names.size()];
            for (int i = 1; i < s.length; i++) {
                try { s[i] = BlockStateParser.parseForBlock(BuiltInRegistries.BLOCK.asLookup(), plan().names.get(i), false).blockState(); }
                catch (CommandSyntaxException e) { throw new IllegalStateException("The coliseum's plan names an unknown block: " + plan().names.get(i), e); }
            }
            states = s;
        }
        return states;
    }

    private static synchronized int[][] order() {
        if (order == null) {
            TowerPlan t = plan();
            int[][] all = new int[(t.x1 - t.x0 + 1) * (t.z1 - t.z0 + 1)][];
            int n = 0;
            for (int x = t.x0; x <= t.x1; x++) for (int z = t.z0; z <= t.z1; z++) all[n++] = new int[]{x, z};
            Arrays.sort(all, Comparator.<int[]>comparingInt(c -> c[0] >> 4).thenComparingInt(c -> c[1] >> 4));
            order = all;
        }
        return order;
    }

    static BlockPos anchor(int copy) { double[] a = ExamRules.anchor(copy); return BlockPos.containing(a[0], a[1], a[2]); }

    /** The copy this place belongs to, or -1. */
    static int copyAt(double x, double z) {
        for (int c = 0; c < COPIES; c++) if (Math.abs(x - anchor(c).getX()) <= 200 && Math.abs(z - anchor(c).getZ()) <= 200) return c;
        return -1;
    }

    /** A point of a copy, measured from the middle of its sand. */
    static Vec3 at(int copy, double x, double up, double z) {
        BlockPos a = anchor(copy);
        return new Vec3(a.getX() + 0.5 + x, a.getY() + FLOOR + up, a.getZ() + 0.5 + z);
    }

    // ---------------------------------------------------------------- building
    /** How far each copy is built; -1 = not looked at since the server started, {@code order().length} = it stands. */
    private static final int[] BUILT = {-1, -1, -1, -1};

    static void forget() { Arrays.fill(BUILT, -1); }

    static void rebuild(int copy) { BUILT[copy] = 0; }

    static boolean stands(int copy) { return BUILT[copy] >= order().length; }

    static int percent(int copy) { return (int) (100L * Math.max(0, BUILT[copy]) / order().length); }

    /** One tick's work on a copy: at most {@code budget} blocks and two chunks. Returns how many blocks were looked at. */
    static int step(ServerLevel level, int copy, int budget) {
        int[][] all = order();
        BlockPos a = anchor(copy);
        if (BUILT[copy] < 0) BUILT[copy] = lastStands(level, a) ? all.length : 0;                // the last column is there: an earlier server built it to the end
        if (BUILT[copy] >= all.length) return 0;
        int[] work = {0}, chunks = {0};
        long[] in = {Long.MIN_VALUE};
        BlockState[] states = states();
        BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
        DungeonGuard.internal(() -> {
            while (BUILT[copy] < all.length && work[0] + plan().y1 - plan().y0 < budget) {
                int x = all[BUILT[copy]][0], z = all[BUILT[copy]][1];
                long chunk = net.minecraft.world.level.ChunkPos.asLong(x >> 4, z >> 4);
                if (chunk != in[0]) {
                    if (++chunks[0] > 2) return;
                    in[0] = chunk;
                    level.getChunk(a.getX() + x >> 4, a.getZ() + z >> 4);
                }
                column(level, a, x, z, states, at, work);
                BUILT[copy]++;
            }
        });
        return work[0];
    }

    private static void column(ServerLevel level, BlockPos a, int x, int z, BlockState[] states, BlockPos.MutableBlockPos at, int[] work) {
        plan().column(x, z, (y, id) -> {
            if (id == 0) return;
            at.set(a.getX() + x, a.getY() + y, a.getZ() + z);
            if (level.getBlockState(at) == states[id]) { if (!states[id].isAir()) work[0]++; return; }
            work[0]++;
            level.setBlock(at, states[id], FLAGS);
        });
    }

    private static boolean lastStands(ServerLevel level, BlockPos a) {
        int[][] all = order();
        for (int i = all.length - 1; i >= 0; i--) {
            int[] top = {Integer.MIN_VALUE, 0};
            plan().column(all[i][0], all[i][1], (y, id) -> { if (id != 0 && !states()[id].isAir()) { top[0] = y; top[1] = id; } });
            if (top[0] == Integer.MIN_VALUE) continue;
            BlockPos p = a.offset(all[i][0], top[0], all[i][1]);
            level.getChunk(p.getX() >> 4, p.getZ() >> 4);
            return level.getBlockState(p) == states()[top[1]];
        }
        return false;
    }
}
