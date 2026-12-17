package com.newuniverse.nusmp.multiverse.sections;

import com.newuniverse.nusmp.multiverse.sections.SectionRules.Section;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Why (6.32.0): writes one column of Hage village ({@link HageLayout}) on a flat pad; the cottages reuse {@link TownBuilder}'s house. */
final class HageBuilder {
    private HageBuilder() {}

    private static final BlockState AIR = Blocks.AIR.defaultBlockState();

    static int column(ServerLevel l, Section s, int cy, int x, int z, int g, BlockPos.MutableBlockPos m) {
        int n = 0;
        int top = Math.min(Math.max(g, cy), cy + 12);
        for (int y = cy + 1; y <= top; y++) { l.setBlock(m.set(x, y, z), AIR, 2); n++; }
        for (int y = Math.max(g + 1, cy - 4); y < cy; y++) { l.setBlock(m.set(x, y, z), Blocks.DIRT.defaultBlockState(), 2); n++; }
        BlockState surface = Blocks.GRASS_BLOCK.defaultBlockState();
        int[] c = HageLayout.church(s, x, z), h = HageLayout.house(s, x, z), pl = HageLayout.plot(s, x, z);
        if (HageLayout.water(s, x, z)) surface = Blocks.WATER.defaultBlockState();
        else if (HageLayout.well(s, x, z)) surface = Blocks.COBBLESTONE.defaultBlockState();
        else if (c != null) surface = Blocks.STONE_BRICKS.defaultBlockState();
        else if (h != null) surface = Blocks.SPRUCE_PLANKS.defaultBlockState();
        else if (pl != null) surface = pl[1] == 3 ? Blocks.WATER.defaultBlockState() : Blocks.FARMLAND.defaultBlockState();
        else if (HageLayout.path(s, x, z)) surface = Blocks.DIRT_PATH.defaultBlockState();
        l.setBlock(m.set(x, cy, z), surface, 2);
        n++;
        if (pl != null && pl[1] != 3) { l.setBlock(m.set(x, cy + 1, z), Blocks.WHEAT.defaultBlockState(), 2); n++; }
        if (HageLayout.well(s, x, z) && !HageLayout.water(s, x, z)) { l.setBlock(m.set(x, cy + 1, z), Blocks.COBBLESTONE_WALL.defaultBlockState(), 2); n++; }
        if (h != null) n += TownBuilder.house(l, h, cy, x, z, m);
        if (c != null) n += church(l, c, cy, x, z, m);
        return n;
    }

    private static int church(ServerLevel l, int[] c, int cy, int x, int z, BlockPos.MutableBlockPos m) {
        int n = 0, ht = HageLayout.churchHeight(c);
        boolean edge = c[0] == 0 || c[1] == 0 || c[0] == HageLayout.CH_W - 1 || c[1] == HageLayout.CH_D - 1;
        boolean tower = HageLayout.tower(c), towerEdge = tower && (c[0] == 4 || c[0] == 6 || c[1] == 0 || c[1] == 2);
        if (edge || towerEdge) {
            for (int y = 1; y <= ht; y++) {
                BlockState st = Blocks.STONE_BRICKS.defaultBlockState();
                if (!tower && y >= 2 && y <= 4 && (c[0] % 3 == 1 || c[1] % 4 == 2) && !HageLayout.churchDoor(c)) st = Blocks.GLASS_PANE.defaultBlockState();
                if (HageLayout.churchDoor(c) && y <= 3) st = AIR;
                if (tower && y > 8 && ((c[0] + c[1]) & 1) == 0) st = AIR;                         // the open bell chamber
                l.setBlock(m.set(x, cy + y, z), st, 2);
                n++;
            }
        }
        if (tower && c[0] == 5 && c[1] == 1) { l.setBlock(m.set(x, cy + 9, z), Blocks.BELL.defaultBlockState(), 2); n++; }
        l.setBlock(m.set(x, cy + ht + 1, z), Blocks.STONE_BRICK_SLAB.defaultBlockState(), 2);
        n++;
        return n;
    }
}
