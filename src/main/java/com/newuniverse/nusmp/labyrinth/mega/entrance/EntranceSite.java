package com.newuniverse.nusmp.labyrinth.mega.entrance;

import com.newuniverse.nusmp.labyrinth.LabyrinthConfig;
import com.newuniverse.nusmp.dungeon.DungeonGuard;
import com.newuniverse.nusmp.multiverse.WorldSites;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/** 7.73.0: where the landmark entrances of this server stand (made with the world, or put there by an admin) and what is held by them. {@link com.newuniverse.nusmp.wizard.tower.TowerGuard} does the holding, as for the great tower. */
public final class EntranceSite {
    private EntranceSite() {}

    /** Asked for every block change of the server, so it is a plain array. */
    private static volatile WorldSites.Site[] standing = {};
    private static boolean editing;

    static void record(ResourceKey<Level> dimension, BlockPos anchor) { WorldSites.record(WorldSites.Kind.DUNGEON_ENTRANCE, dimension, anchor); }

    /** From {@link WorldSites}, whenever its list was read or changed. */
    public static void refresh(List<WorldSites.Site> sites) { standing = sites.stream().filter(s -> s.kind() == WorldSites.Kind.DUNGEON_ENTRANCE).toArray(WorldSites.Site[]::new); }

    public static void onStopped() { standing = new WorldSites.Site[0]; editing = false; }

    /** The anchor of the nearest entrance within {@code range} blocks (flat), or null. */
    public static BlockPos near(Level level, BlockPos at, int range) {
        BlockPos best = null;
        double nearest = (double) range * range;
        for (WorldSites.Site s : standing) {
            double dx = s.pos().getX() - at.getX(), dz = s.pos().getZ() - at.getZ(), d = dx * dx + dz * dz;
            if (d <= nearest && s.dimension() == level.dimension()) { nearest = d; best = s.pos(); }
        }
        return best;
    }

    public static boolean holds(Level level, BlockPos pos) {
        for (WorldSites.Site s : standing)
            if (s.dimension() == level.dimension() && EntrancePlan.holds(pos.getX() - s.pos().getX(), pos.getY() - s.pos().getY(), pos.getZ() - s.pos().getZ())) return true;
        return false;
    }

    /** Does the entrance refuse this block change? Server side; off with {@code gatewayUnbreakable}, while an admin edits, and for the mod's own building. */
    public static boolean refuses(Level level, BlockPos pos) {
        return standing.length > 0 && !level.isClientSide() && holds(level, pos) && !editing && LabyrinthConfig.get(LabyrinthConfig.GATEWAY_UNBREAKABLE) && !DungeonGuard.inInternal();
    }

    static void editing(boolean on) { editing = on; }

    public static BlockPos door(BlockPos anchor) { return anchor.offset(EntrancePlan.DOOR[0], EntrancePlan.DOOR[1], EntrancePlan.DOOR[2]); }

    /** Where this player is set down when they come home: where they stand now, but beside the gate when they went in at the foot of an entrance (its gate lies in the floor and would take them in again). */
    public static Vec3 wayBack(Player p) {
        BlockPos a = near(p.level(), p.blockPosition(), EntrancePlan.WALL);
        return a == null || !holds(p.level(), p.blockPosition()) || p.getY() > a.getY() ? p.position() : Vec3.atBottomCenterOf(a.offset(EntrancePlan.BACK[0], EntrancePlan.BACK[1], EntrancePlan.BACK[2]));
    }
}
