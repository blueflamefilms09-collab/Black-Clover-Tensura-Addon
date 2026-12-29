package com.newuniverse.nusmp.skill.avatarpath;

import io.github.manasmods.tensura.entity.human.CloneEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.MapColor;

/**
 * The ground around one avatar, for the menu's map: {@link #SIZE} squared points, {@link #STEP} blocks apart, coloured like a vanilla map.
 * Cost: 2304 height reads in loaded chunks and a packet of about 9 KB before compression, only while a player has the Map page open (once per 2 s).
 */
final class AvatarMap {
    private AvatarMap() {}

    static final int SIZE = 48, STEP = 2;

    static void add(ServerPlayer p, AvatarRoster.Individual i, CompoundTag t) {
        CloneEntity c = i == null ? null : AvatarPathService.body(p.server, p.getUUID(), i);
        Level level = c != null ? c.level() : p.level();
        BlockPos mid = c != null ? c.blockPosition() : p.blockPosition();
        boolean roof = level.dimensionType().hasCeiling();
        int[] map = new int[SIZE * SIZE];
        BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
        int[] north = new int[SIZE];
        for (int z = 0; z < SIZE; z++)
            for (int x = 0; x < SIZE; x++) {
                int bx = mid.getX() + (x - SIZE / 2) * STEP, bz = mid.getZ() + (z - SIZE / 2) * STEP;
                at.set(bx, mid.getY(), bz);
                if (!level.isLoaded(at)) continue;
                int y = roof ? mid.getY() + 1 : level.getHeight(Heightmap.Types.WORLD_SURFACE, bx, bz) - 1;
                MapColor colour = MapColor.NONE;
                for (int down = 0; down < 6 && colour == MapColor.NONE; down++, y--) colour = level.getBlockState(at.set(bx, y, bz)).getMapColor(level, at);
                if (colour == MapColor.NONE) continue;
                double shade = z == 0 || y == north[x] ? 0.86 : y > north[x] ? 1 : 0.71;
                north[x] = y;
                map[z * SIZE + x] = 0xFF000000 | (int) ((colour.col >> 16 & 255) * shade) << 16 | (int) ((colour.col >> 8 & 255) * shade) << 8 | (int) ((colour.col & 255) * shade);
            }
        t.putIntArray("map", map);
        t.putBoolean("mapYou", c == null);
    }
}
