package com.newuniverse.nusmp.shishou.linked;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Why: the floating dungeon island of the Linked Worlds (the anime's floating island: an upside-down cone of stone and earth hanging in a twilight sky, ruined pillars, a dark arena with a red magic circle).
 * Built ONCE, one layer per tick (about 2,800 blocks at most per tick, 25 layers plus the surface), with flag 2 writes and no neighbour updates, so it never stalls a tick; progress is saved ({@link LinkedData}) so a
 * restart carries on. Pure geometry here ({@link #radius}, {@link #inArena}); nothing but blocks is placed.
 */
public final class LinkedIsland {
    private LinkedIsland() {}

    public static final int TOP_Y = 96, DEPTH = 24, RADIUS = 30, ARENA_RADIUS = 15, TOTAL_LAYERS = DEPTH + 2;
    public static final BlockPos CENTER = new BlockPos(0, TOP_Y, 0);
    /** Where a visitor arrives: the green rim of the island, facing the arena. */
    public static final BlockPos ARRIVAL = new BlockPos(0, TOP_Y + 1, -26);

    /** Radius of the island at depth d below the surface (0 = surface): a rounded cone that ends in a point at {@link #DEPTH}. */
    public static double radius(int d) { return d < 0 || d > DEPTH ? 0 : RADIUS * Math.pow(1.0 - d / (double) DEPTH, 0.8); }

    public static boolean inArena(int x, int z) { return x * x + z * z <= ARENA_RADIUS * ARENA_RADIUS; }

    /** Builds layer {@code i} (0 = surface, 1..DEPTH = cone layers, DEPTH+1 = the ruins on top). Returns the number of blocks written. */
    public static int buildLayer(ServerLevel level, int i) {
        int n = 0;
        if (i <= DEPTH) {
            int r = (int) Math.ceil(radius(i));
            double rr = radius(i);
            int y = TOP_Y - i;
            for (int x = -r; x <= r; x++) for (int z = -r; z <= r; z++) {
                double dist = Math.sqrt((double) x * x + (double) z * z);
                if (dist > rr) continue;
                level.setBlock(new BlockPos(x, y, z), pick(i, x, z, dist), 2);
                n++;
            }
        } else {
            for (int k = 0; k < 8; k++) {                                              // ruined pillars around the arena
                double a = k * Math.PI / 4.0;
                int px = (int) Math.round(Math.cos(a) * 21), pz = (int) Math.round(Math.sin(a) * 21);
                int h = 4 + Math.floorMod(px * 31 + pz * 17, 5);
                for (int dy = 1; dy <= h; dy++) {
                    BlockState b = (dy + k) % 3 == 0 ? Blocks.CRACKED_STONE_BRICKS.defaultBlockState() : Blocks.STONE_BRICKS.defaultBlockState();
                    level.setBlock(new BlockPos(px, TOP_Y + dy, pz), b, 2);
                    n++;
                }
                level.setBlock(new BlockPos(px, TOP_Y + h + 1, pz), Blocks.SOUL_LANTERN.defaultBlockState(), 2);
                n++;
            }
        }
        return n;
    }

    private static BlockState pick(int d, int x, int z, double dist) {
        int h = Math.floorMod(x * 73856093 ^ z * 19349663 ^ d * 83492791, 100);
        if (d == 0) {
            if (dist <= 1.5) return Blocks.GOLD_BLOCK.defaultBlockState();                       // the heart of the circle
            if (dist >= 12.0 && dist <= 13.4) return Blocks.RED_NETHER_BRICKS.defaultBlockState(); // the red magic circle
            if (Math.abs(Math.abs(x) - Math.abs(z)) <= 0 && dist < 12.0) return Blocks.RED_NETHER_BRICKS.defaultBlockState(); // its crossing lines
            if (inArena(x, z)) return h < 15 ? Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS.defaultBlockState() : Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState();
            return h < 20 ? Blocks.MOSS_BLOCK.defaultBlockState() : Blocks.GRASS_BLOCK.defaultBlockState();
        }
        if (d <= 2) return Blocks.DIRT.defaultBlockState();
        if (h < 8) return Blocks.COBBLED_DEEPSLATE.defaultBlockState();
        if (h < 14) return Blocks.MOSSY_COBBLESTONE.defaultBlockState();
        return d > 12 ? Blocks.DEEPSLATE.defaultBlockState() : Blocks.STONE.defaultBlockState();
    }
}
