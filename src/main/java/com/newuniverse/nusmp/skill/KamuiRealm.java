package com.newuniverse.nusmp.skill;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.util.Random;

/**
 * 5.82.0 ("it's just a black box"): the Kamui dimension is built once, the first time somebody is pulled in: a round white-and-grey checker plain under a starry sky (the dimension type uses the End's sky), a black-and-violet
 * spiral of concrete in the middle ringed with sea lanterns, and 26 tall pale cuboid towers of stepped boxes (the stacked rectangular blocks of the anime's space) with lit stripes. Fixed seed, so the realm is the same on every
 * server. Cost: one pass of about 14 000 {@code setBlock} calls inside radius 48 (7x7 chunks of a void level), once per world, on the server thread; nothing per tick afterwards. The old black box of 5.67.0 is left under the new floor.
 */
final class KamuiRealm {
    private KamuiRealm() {}

    static final int Y = 63, RADIUS = 44;
    private static final Block[] WALL = {Blocks.WHITE_CONCRETE, Blocks.LIGHT_GRAY_CONCRETE, Blocks.GRAY_CONCRETE, Blocks.QUARTZ_BLOCK, Blocks.SMOOTH_QUARTZ, Blocks.POLISHED_ANDESITE};

    /** Builds the realm if it is not built yet (a crying obsidian under the middle is the marker). */
    static void ensure(ServerLevel l) {
        BlockPos marker = new BlockPos(0, Y - 1, 0);
        if (l.getBlockState(marker).is(Blocks.CRYING_OBSIDIAN)) return;
        floor(l);
        Random r = new Random(0x4B414D55L);
        for (int k = 0; k < 26; k++) {
            double a = r.nextDouble() * Math.PI * 2, d = 19 + r.nextDouble() * 23;
            tower(l, r, (int) Math.round(Math.cos(a) * d), (int) Math.round(Math.sin(a) * d));
        }
        l.setBlock(marker, Blocks.CRYING_OBSIDIAN.defaultBlockState(), 2);
    }

    private static void floor(ServerLevel l) {
        for (int x = -RADIUS; x <= RADIUS; x++) for (int z = -RADIUS; z <= RADIUS; z++) {
            double d = Math.sqrt((double) x * x + (double) z * z);
            if (d > RADIUS) continue;
            Block b;
            if (d <= 14) {                                              // the spiral: two arms winding out of the middle
                double turn = Math.atan2(z, x) / (Math.PI * 2) + d / 7.0;
                double f = turn - Math.floor(turn);
                b = f < 0.5 ? Blocks.BLACK_CONCRETE : (f < 0.62 ? Blocks.PURPLE_CONCRETE : Blocks.CYAN_CONCRETE);
            } else if (d <= 15.6) {
                b = Blocks.SEA_LANTERN;
            } else {
                b = (((x >> 2) + (z >> 2)) & 1) == 0 ? Blocks.WHITE_CONCRETE : Blocks.LIGHT_GRAY_CONCRETE;
                if (x % 8 == 0 || z % 8 == 0) b = Blocks.GRAY_CONCRETE;      // thin grid lines
            }
            l.setBlock(new BlockPos(x, Y, z), b.defaultBlockState(), 2);
        }
    }

    private static void tower(ServerLevel l, Random r, int cx, int cz) {
        int h = 8 + r.nextInt(39), w = 3 + r.nextInt(6), dp = 3 + r.nextInt(6);
        Block mat = WALL[r.nextInt(WALL.length)];
        box(l, cx, cz, w, dp, Y + 1, Y + h, mat);
        int top = Y + h;
        if (r.nextBoolean()) { box(l, cx, cz, Math.max(2, w - 2), Math.max(2, dp - 2), top + 1, top + 3 + r.nextInt(8), WALL[r.nextInt(WALL.length)]); top += 4; }
        for (int y = Y + 2; y <= Y + h; y++) l.setBlock(new BlockPos(cx - w / 2, y, cz - dp / 2), Blocks.SEA_LANTERN.defaultBlockState(), 2);      // one lit stripe up a corner
        l.setBlock(new BlockPos(cx, top + 1, cz), Blocks.SEA_LANTERN.defaultBlockState(), 2);
    }

    private static void box(ServerLevel l, int cx, int cz, int w, int dp, int y0, int y1, Block b) {
        for (int x = cx - w / 2; x < cx - w / 2 + w; x++) for (int z = cz - dp / 2; z < cz - dp / 2 + dp; z++) for (int y = y0; y <= y1; y++)
            l.setBlock(new BlockPos(x, y, z), b.defaultBlockState(), 2);
    }
}
