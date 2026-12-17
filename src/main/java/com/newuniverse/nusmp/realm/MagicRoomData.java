package com.newuniverse.nusmp.realm;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Why (5.34.0): which private room slot belongs to which player (UUID), and whether it is built. One small int per player ever to use the key; saved with the Overworld. */
public final class MagicRoomData extends SavedData {
    public final Map<UUID, Integer> slots = new HashMap<>();
    public final java.util.Set<Integer> built = new java.util.HashSet<>();

    public static MagicRoomData get(MinecraftServer s) {
        return s.overworld().getDataStorage().computeIfAbsent(new SavedData.Factory<>(MagicRoomData::new, MagicRoomData::load, null), "nusmp_magic_rooms");
    }

    public int slotOf(UUID id) {
        Integer v = slots.get(id);
        if (v == null) { v = slots.size(); slots.put(id, v); setDirty(); }
        return v;
    }

    private static MagicRoomData load(CompoundTag tag, HolderLookup.Provider p) {
        MagicRoomData d = new MagicRoomData();
        CompoundTag m = tag.getCompound("slots");
        for (String k : m.getAllKeys()) { try { d.slots.put(UUID.fromString(k), m.getInt(k)); } catch (IllegalArgumentException ignored) { } }
        for (int b : tag.getIntArray("built")) d.built.add(b);
        return d;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider p) {
        CompoundTag m = new CompoundTag();
        slots.forEach((k, v) -> m.putInt(k.toString(), v));
        tag.put("slots", m);
        tag.putIntArray("built", built.stream().mapToInt(Integer::intValue).toArray());
        return tag;
    }
}
