package com.newuniverse.nusmp.wizard.tower;

import com.newuniverse.nusmp.dungeon.DungeonGuard;
import com.newuniverse.nusmp.entity.NUEntities;
import com.newuniverse.nusmp.labyrinth.gen.LabyrinthLocate;
import com.newuniverse.nusmp.multiverse.MultiverseConfig;
import com.newuniverse.nusmp.multiverse.WorldSites;
import com.newuniverse.nusmp.wizard.TowerWizardEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.phys.AABB;

import java.util.List;

/** 7.26.0: where the great towers of this server stand (one per world, or where an admin put one), what is held by them, and the wizard who waits in them. */
public final class TowerSite {
    private TowerSite() {}

    public static final TagKey<Structure> TAG = TagKey.create(Registries.STRUCTURE, ResourceLocation.fromNamespaceAndPath("anime_multiverse", "great_tower"));
    /** The towers that stand, as {@link WorldSites} saved them. Asked for every block change of the server, so it is a plain array. */
    private static volatile WorldSites.Site[] standing = {};
    /** Where the one of this world will be when nobody has been there yet: looked up once per server start. */
    private static BlockPos coming;
    private static boolean searched, editing;

    static void record(ResourceKey<Level> dimension, BlockPos anchor) { WorldSites.record(WorldSites.Kind.GREAT_TOWER, dimension, anchor); }

    /** From {@link WorldSites}, whenever its list was read or changed. */
    public static void refresh(List<WorldSites.Site> sites) { standing = sites.stream().filter(s -> s.kind() == WorldSites.Kind.GREAT_TOWER).toArray(WorldSites.Site[]::new); }

    public static void onStarted(MinecraftServer server) { WorldSites.get(server); }

    public static void onStopped() {
        standing = new WorldSites.Site[0];
        coming = null;
        searched = editing = false;
        TowerBuilder.relight();
    }

    /** The anchor of the tower within {@code range} blocks (flat), or null. */
    public static BlockPos near(Level level, BlockPos at, int range) {
        for (WorldSites.Site s : standing) {
            long dx = s.pos().getX() - at.getX(), dz = s.pos().getZ() - at.getZ();
            if (dx * dx + dz * dz <= (long) range * range && s.dimension() == level.dimension()) return s.pos();
        }
        return null;
    }

    /** The great tower of the Overworld nearest to here, whether it stands already or not; null in an old world whose place for it was taken. */
    public static BlockPos find(MinecraftServer server, BlockPos from) {
        ServerLevel over = server.overworld();
        var known = WorldSites.get(server).nearest(WorldSites.Kind.GREAT_TOWER, over.dimension(), from);
        if (known.isPresent()) return known.get().pos();
        if (!searched) {
            searched = true;
            BlockPos at = over.findNearestMapStructure(TAG, from, LabyrinthLocate.LOCATE_RADIUS_CHUNKS, false);
            var start = at == null ? null : LabyrinthLocate.startAt(over, TAG, at);
            coming = start != null && start.getPieces().get(0) instanceof TowerStructure.Piece p ? p.anchor() : null;
        }
        return coming;
    }

    /** Is this cell part of a great tower? */
    public static boolean holds(Level level, BlockPos pos) {
        for (WorldSites.Site s : standing)
            if (s.dimension() == level.dimension() && TowerPlan.get().holds(pos.getX() - s.pos().getX(), pos.getY() - s.pos().getY(), pos.getZ() - s.pos().getZ())) return true;
        return false;
    }

    /** Does the tower refuse this block change? Server side; off with {@code tower.unbreakable}, while an admin edits, and for the mod's own building. */
    public static boolean refuses(Level level, BlockPos pos) { return refusesHere(level, pos) || com.newuniverse.nusmp.labyrinth.mega.entrance.EntranceSite.refuses(level, pos) || com.newuniverse.nusmp.exam.ColiseumSite.refuses(level, pos); }        // 7.73.0: the dungeon's entrance is held in the same way

    static boolean refusesHere(Level level, BlockPos pos) {
        return standing.length > 0 && !level.isClientSide() && holds(level, pos) && !editing && MultiverseConfig.get(MultiverseConfig.TOWER_UNBREAKABLE) && !DungeonGuard.inInternal();
    }

    static void editing(boolean on) { editing = on; }

    static BlockPos wizardSpot(BlockPos anchor) { return anchor.offset(TowerPlan.WIZARD[0], TowerPlan.WIZARD[1], TowerPlan.WIZARD[2]); }

    /** The wizard of this tower; a new one when he is gone. Null while the place is not loaded, saved entities included. */
    static TowerWizardEntity wizard(ServerLevel level, BlockPos anchor) {
        BlockPos spot = wizardSpot(anchor);
        if (!level.isLoaded(spot) || !level.areEntitiesLoaded(ChunkPos.asLong(spot))) return null;
        var found = level.getEntitiesOfClass(TowerWizardEntity.class, new AABB(spot).inflate(24));
        if (!found.isEmpty()) return found.get(0);
        TowerWizardEntity w = NUEntities.TOWER_WIZARD.get().create(level);
        if (w == null) return null;
        w.moveTo(spot.getX() + 0.5, spot.getY(), spot.getZ() + 0.5, 0f, 0f);                    // he looks at the gate
        w.setYHeadRot(0f);
        w.setYBodyRot(0f);
        return level.addFreshEntity(w) ? w : null;
    }
}
