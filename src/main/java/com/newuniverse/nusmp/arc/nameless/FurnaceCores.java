package com.newuniverse.nusmp.arc.nameless;

import com.newuniverse.nusmp.entity.zogratis.ZogratisBoss;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.level.BlockEvent;

/**
 * Why: the three cores of the Grudge Furnace as real blocks (crying obsidian) on a ring round the arena where Nameless fights: breaking all three breaks his Untouchable lock
 * ({@link NamelessBoss#furnaceCore}). Pure geometry in {@link #corePoint}; placing is one setBlock per core when a fight starts, and clearing is one per core when it ends. A core is only
 * recognised by the exact position the boss stored, so a player's own crying obsidian is never a core. Cost: 3 blocks per fight, one cheap check per block break in a world with a live Nameless.
 */
final class FurnaceCores {
    private FurnaceCores() {}

    static final double RING = 11.0;

    /** The i-th core's offset from the arena centre: three points 120 degrees apart (first at the back). */
    static double[] corePoint(int index) {
        double a = Math.PI / 2 + index * (Math.PI * 2 / NamelessMath.Furnace.CORES);
        return new double[]{Math.cos(a) * RING, Math.sin(a) * RING};
    }

    /** Places the cores round {@code centre}; returns their positions (null where no ground was found). */
    static BlockPos[] place(ServerLevel sl, Vec3 centre) {
        BlockPos[] out = new BlockPos[NamelessMath.Furnace.CORES];
        for (int i = 0; i < out.length; i++) {
            double[] o = corePoint(i);
            Vec3 g = ZogratisBoss.groundOrNull(sl, centre.add(o[0], 0, o[1]));
            if (g == null) continue;
            BlockPos p = BlockPos.containing(g.x, g.y, g.z);
            if (!sl.getBlockState(p).isAir()) continue;
            sl.setBlock(p, Blocks.CRYING_OBSIDIAN.defaultBlockState(), 3);
            out[i] = p;
        }
        return out;
    }

    /** Removes the cores that still stand. */
    static void clear(ServerLevel sl, BlockPos[] cores) {
        for (int i = 0; i < cores.length; i++) {
            BlockPos p = cores[i];
            if (p != null && sl.getBlockState(p).is(Blocks.CRYING_OBSIDIAN)) sl.setBlock(p, Blocks.AIR.defaultBlockState(), 3);
            cores[i] = null;
        }
    }

    static void onBreak(BlockEvent.BreakEvent e) {
        if (e.getLevel().isClientSide() || !(e.getLevel() instanceof ServerLevel sl)) return;
        BlockPos at = e.getPos();
        for (NamelessBoss b : NamelessBoss.live()) {
            if (b.level() != sl) continue;
            int i = b.coreIndexAt(at);
            if (i < 0) continue;
            e.setCanceled(true);                                                                       // we remove it ourselves: no drop, one clean effect
            sl.setBlock(at, Blocks.AIR.defaultBlockState(), 3);
            NamelessFx.burst(sl, NamelessFx.HELL, Vec3.atCenterOf(at), 22, 1.2);
            sl.playSound(null, at, net.minecraft.sounds.SoundEvents.GENERIC_EXPLODE.value(), net.minecraft.sounds.SoundSource.HOSTILE, 1.0f, 0.8f);
            b.furnaceCore(i);
            return;
        }
    }
}
