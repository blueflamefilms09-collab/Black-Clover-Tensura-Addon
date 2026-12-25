package com.newuniverse.nusmp.elf;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Why (5.47.0): the world's memory of every player's Elf Soul (one small number per player, rolled once and then kept), saved with the Overworld. Server state, keyed by UUID.
 */
public final class ElfData extends SavedData {
    public final Map<UUID, Integer> souls = new LinkedHashMap<>();

    public static ElfData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(new SavedData.Factory<>(ElfData::new, ElfData::load, null), "nusmp_elf_souls");
    }

    public int state(UUID id) { return souls.getOrDefault(id, ElfRules.UNROLLED); }

    public void set(UUID id, int state) {
        souls.put(id, state);
        setDirty();
    }

    private static ElfData load(CompoundTag tag, HolderLookup.Provider provider) {
        ElfData d = new ElfData();
        CompoundTag s = tag.getCompound("souls");
        for (String k : s.getAllKeys()) {
            try { d.souls.put(UUID.fromString(k), s.getInt(k)); } catch (IllegalArgumentException ignored) { /* a damaged key is dropped */ }
        }
        return d;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider provider) {
        CompoundTag s = new CompoundTag();
        for (Map.Entry<UUID, Integer> e : souls.entrySet()) s.putInt(e.getKey().toString(), e.getValue());
        tag.put("souls", s);
        return tag;
    }
}
