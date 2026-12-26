package com.newuniverse.nusmp.skill;

import com.newuniverse.nusmp.NUGameRules;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.common.util.BlockSnapshot;
import net.neoforged.neoforge.event.EventHooks;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * The only real ice of Half-Cold Half-Hot. A block is placed only where there is air, water or grass-like cover, after asking claim mods through the normal place event; it is written in a saved
 * list with what was there, so it comes back even after a crash. At most 120 a player, {@code animeMultiverseHchhMaxIce} on the server, 64 melted or grown a tick.
 */
public final class HchhIce extends SavedData {
    public static final int PER_PLAYER = 120;
    private static final String NAME = "nusmp_hchh_ice";

    private record Spot(ResourceKey<Level> dim, BlockPos pos) {}
    private static final class Ice {
        final UUID owner; final BlockState was, placed; long until; long grow;       // grow > 0: not placed yet
        BlockState turf;                                                             // grass or mycelium under the block: solid ice kills it
        Ice(UUID owner, BlockState was, BlockState placed, long until, long grow) { this.owner = owner; this.was = was; this.placed = placed; this.until = until; this.grow = grow; }
    }

    private final Map<Spot, Ice> ice = new LinkedHashMap<>();                        // oldest first

    private static HchhIce of(MinecraftServer server) { return server.overworld().getDataStorage().computeIfAbsent(new Factory<>(HchhIce::new, HchhIce::load), NAME); }

    private static boolean free(ServerLevel level, BlockPos pos) {
        BlockState s = level.getBlockState(pos);
        if (s.hasBlockEntity() || s.is(Blocks.POWDER_SNOW) || level.isOutsideBuildHeight(pos)) return false;
        return s.isAir() || s == Blocks.WATER.defaultBlockState() || s.is(Blocks.SNOW) || s.is(Blocks.SHORT_GRASS) || s.is(Blocks.FERN);
    }

    /** Plans one block of ice, grown after {@code delay} ticks. False if the spot holds something, a player stands there, or a claim says no. */
    static boolean place(ServerPlayer p, BlockPos pos, BlockState state, int ticks, int delay) {
        ServerLevel level = p.serverLevel();
        if (!level.getGameRules().getBoolean(NUGameRules.HCHH_ICE_BLOCKS) || !free(level, pos) || !level.mayInteract(p, pos)) return false;
        if (!level.getEntitiesOfClass(Player.class, new AABB(pos)).isEmpty()) return false;
        if (EventHooks.onBlockPlace(p, BlockSnapshot.create(level.dimension(), level, pos), net.minecraft.core.Direction.UP)) return false;
        HchhIce data = of(level.getServer());
        Spot at = new Spot(level.dimension(), pos.immutable());
        if (data.ice.containsKey(at)) return false;
        int max = level.getGameRules().getInt(NUGameRules.HCHH_MAX_ICE);
        int mine = 0;
        for (Ice i : data.ice.values()) if (i.owner.equals(p.getUUID())) mine++;
        if (mine >= PER_PLAYER) data.ice.values().stream().filter(i -> i.owner.equals(p.getUUID())).findFirst().ifPresent(i -> i.until = 0);   // the oldest melts first
        if (data.ice.size() >= max) return false;
        long now = level.getServer().overworld().getGameTime();
        Ice made = new Ice(p.getUUID(), level.getBlockState(pos), state, now + delay + (level.dimensionType().ultraWarm() ? ticks / 2 : ticks), now + Math.max(1, delay));
        BlockState below = level.getBlockState(pos.below());
        if (below.getBlock() instanceof net.minecraft.world.level.block.SpreadingSnowyDirtBlock) made.turf = below;
        data.ice.put(at, made);
        data.setDirty();
        return true;
    }

    /** True if the block at this spot is this player's own grown ice. */
    static boolean mine(ServerPlayer p, BlockPos pos) {
        Ice i = of(p.server).ice.get(new Spot(p.level().dimension(), pos));
        return i != null && i.grow == 0 && i.owner.equals(p.getUUID());
    }

    /** Melt this player's ice within {@code radius} of a point (his own fire and Warmth), or all of it with a negative radius. */
    public static void melt(MinecraftServer server, UUID owner, ResourceKey<Level> dim, BlockPos at, double radius) {
        HchhIce data = of(server);
        for (var e : data.ice.entrySet())
            if ((owner == null || e.getValue().owner.equals(owner)) && (radius < 0 || e.getKey().dim().equals(dim) && e.getKey().pos().distSqr(at) <= radius * radius)) e.getValue().until = 0;
    }

    private void restore(MinecraftServer server, Spot at, Ice i) {
        ServerLevel level = server.getLevel(at.dim());
        if (level == null || i.grow != 0) return;
        regrow(level, at.pos(), i);
        if (level.getBlockState(at.pos()).is(i.placed.getBlock())) level.setBlock(at.pos(), i.was, 3);
    }

    private static void regrow(ServerLevel level, BlockPos pos, Ice i) {
        if (i.turf != null && level.getBlockState(pos.below()).is(Blocks.DIRT)) level.setBlock(pos.below(), i.turf, 3);
    }

    /** A tracked block was broken or blown up: put back what was there, drop nothing. True if it was ours. */
    public static boolean broken(ServerLevel level, BlockPos pos) {
        HchhIce data = of(level.getServer());
        Spot at = new Spot(level.dimension(), pos);
        Ice i = data.ice.remove(at);
        if (i == null || i.grow != 0) return false;
        level.levelEvent(2001, pos, net.minecraft.world.level.block.Block.getId(i.placed));
        regrow(level, pos, i);
        level.setBlock(pos, i.was, 3);
        data.setDirty();
        return true;
    }

    public static void tick(MinecraftServer server) {
        HchhIce data = of(server);
        if (data.ice.isEmpty()) return;
        long now = server.overworld().getGameTime();
        int work = 0;
        for (Iterator<Map.Entry<Spot, Ice>> it = data.ice.entrySet().iterator(); it.hasNext() && work < 64; ) {
            var e = it.next();
            Ice i = e.getValue();
            ServerLevel level = server.getLevel(e.getKey().dim());
            if (level == null || !level.isLoaded(e.getKey().pos())) continue;          // never loads a chunk; it waits
            if (i.until <= now) { data.restore(server, e.getKey(), i); it.remove(); data.setDirty(); work++; }
            else if (i.grow != 0 && i.grow <= now) {
                i.grow = 0;
                data.setDirty();
                work++;
                if (free(level, e.getKey().pos()) && level.getEntitiesOfClass(Player.class, new AABB(e.getKey().pos())).isEmpty()) level.setBlock(e.getKey().pos(), i.placed, 3);
                else it.remove();
            }
        }
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider lookup) {
        ListTag list = new ListTag();
        ice.forEach((at, i) -> {
            if (i.grow != 0) return;
            CompoundTag c = new CompoundTag();
            c.putString("dim", at.dim().location().toString());
            c.putLong("pos", at.pos().asLong());
            c.putUUID("owner", i.owner);
            c.put("was", NbtUtils.writeBlockState(i.was));
            c.put("placed", NbtUtils.writeBlockState(i.placed));
            c.putLong("until", i.until);
            if (i.turf != null) c.put("turf", NbtUtils.writeBlockState(i.turf));
            list.add(c);
        });
        tag.put("ice", list);
        return tag;
    }

    private static HchhIce load(CompoundTag tag, HolderLookup.Provider lookup) {
        HchhIce data = new HchhIce();
        var blocks = lookup.lookupOrThrow(Registries.BLOCK);
        for (Tag t : tag.getList("ice", Tag.TAG_COMPOUND)) {
            CompoundTag c = (CompoundTag) t;
            Ice saved = new Ice(c.getUUID("owner"), NbtUtils.readBlockState(blocks, c.getCompound("was")), NbtUtils.readBlockState(blocks, c.getCompound("placed")), c.getLong("until"), 0);
            if (c.contains("turf")) saved.turf = NbtUtils.readBlockState(blocks, c.getCompound("turf"));
            data.ice.put(new Spot(ResourceKey.create(Registries.DIMENSION, ResourceLocation.parse(c.getString("dim"))), BlockPos.of(c.getLong("pos"))), saved);
        }
        return data;
    }
}
