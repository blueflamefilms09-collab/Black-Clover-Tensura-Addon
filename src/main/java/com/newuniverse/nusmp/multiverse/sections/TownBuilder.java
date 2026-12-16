package com.newuniverse.nusmp.multiverse.sections;

import com.newuniverse.nusmp.multiverse.sections.SectionRules.Section;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Why (6.31.0): writes one column of Clover Town (see {@link TownLayout}) on a flat pad at the middle's height. Called by {@link SectionService}'s bounded job. */
final class TownBuilder {
    private TownBuilder() {}

    private static final BlockState AIR = Blocks.AIR.defaultBlockState(), GRASS = Blocks.GRASS_BLOCK.defaultBlockState(), DIRT = Blocks.DIRT.defaultBlockState();

    static int column(ServerLevel l, Section s, int cy, int x, int z, int g, BlockPos.MutableBlockPos m) {
        int n = 0;
        int top = Math.min(Math.max(g, cy), cy + 12);
        for (int y = cy + 1; y <= top; y++) { l.setBlock(m.set(x, y, z), AIR, 2); n++; }                       // clear what stands above the pad
        for (int y = Math.max(g + 1, cy - 4); y < cy; y++) { l.setBlock(m.set(x, y, z), DIRT, 2); n++; }       // fill a hollow under the pad
        BlockState surface = GRASS;
        if (TownLayout.fountain(s, x, z)) surface = Blocks.WATER.defaultBlockState();
        else if (TownLayout.plaza(s, x, z)) surface = (x + z) % 2 == 0 ? Blocks.STONE_BRICKS.defaultBlockState() : Blocks.POLISHED_ANDESITE.defaultBlockState();
        else if (TownLayout.street(s, x, z)) surface = Blocks.DIRT_PATH.defaultBlockState();
        int[] h = TownLayout.house(s, x, z);
        if (h != null) surface = Blocks.SPRUCE_PLANKS.defaultBlockState();
        l.setBlock(m.set(x, cy, z), surface, 2);
        n++;
        if (h != null) n += house(l, h, cy, x, z, m);
        return n;
    }

    private static int house(ServerLevel l, int[] h, int cy, int x, int z, BlockPos.MutableBlockPos m) {
        int n = 0, ht = TownLayout.height(h);
        boolean edge = h[2] == 0 || h[3] == 0 || h[2] == TownLayout.HOUSE - 1 || h[3] == TownLayout.HOUSE - 1;
        boolean corner = (h[2] == 0 || h[2] == TownLayout.HOUSE - 1) && (h[3] == 0 || h[3] == TownLayout.HOUSE - 1);
        BlockState wall = switch (TownLayout.style(h)) {
            case 0 -> Blocks.OAK_PLANKS.defaultBlockState();
            case 1 -> Blocks.STONE_BRICKS.defaultBlockState();
            default -> Blocks.WHITE_TERRACOTTA.defaultBlockState();
        };
        if (TownLayout.isHideout(h)) wall = Blocks.COBBLESTONE.defaultBlockState();               // the Black Bulls' hideout: a rough, crooked tower
        else if (TownLayout.isKnights(h)) wall = Blocks.POLISHED_DEEPSLATE.defaultBlockState();    // the Knights' hall
        if (edge) {
            for (int y = 1; y <= ht; y++) {
                BlockState st = corner ? Blocks.STRIPPED_OAK_LOG.defaultBlockState() : wall;
                if (!corner && y >= 2 && y <= 3 && ((h[2] + h[3]) % 2 == 1)) st = Blocks.GLASS_PANE.defaultBlockState();
                if (TownLayout.doorGap(h) && y <= 2) st = AIR;
                if (TownLayout.isHideout(h) && y > 5 && (h[2] + h[3] + y) % 3 == 0) st = AIR;     // crooked, broken top
                l.setBlock(m.set(x, cy + y, z), st, 2);
                n++;
            }
        }
        l.setBlock(m.set(x, cy + ht + 1, z), (corner ? Blocks.STRIPPED_OAK_LOG : Blocks.SPRUCE_SLAB).defaultBlockState(), 2);
        n++;
        return n;
    }
}
