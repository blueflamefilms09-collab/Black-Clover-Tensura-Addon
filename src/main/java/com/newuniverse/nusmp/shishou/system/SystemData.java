package com.newuniverse.nusmp.shishou.system;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.LongTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Why: saves the world's one {@link SystemState} ({@code nusmp_shishou_system.dat} in the Overworld's data storage). A separate file from Shishou's own record, so the old data is untouched. Server thread only. */
public final class SystemData extends SavedData {
    public static final String NAME = "nusmp_shishou_system";
    private final SystemState state;

    public SystemData() { this(new SystemState()); }

    private SystemData(SystemState s) { state = s; }

    public static SystemData get(MinecraftServer s) {
        return s.overworld().getDataStorage().computeIfAbsent(new SavedData.Factory<>(SystemData::new, SystemData::load, null), NAME);
    }

    public SystemState state() { return state; }

    public void touch() { setDirty(); }

    static SystemData load(CompoundTag tag, HolderLookup.Provider provider) {
        Map<String, Long> m = new LinkedHashMap<>();
        CompoundTag r = tag.getCompound("state");
        for (String k : r.getAllKeys()) if (r.get(k) instanceof net.minecraft.nbt.NumericTag n) m.put(k, n.getAsLong());
        List<String> lines = new ArrayList<>();
        ListTag l = tag.getList("log", Tag.TAG_STRING);
        for (int i = 0; i < l.size(); i++) lines.add(l.getString(i));
        return new SystemData(SystemState.fromMap(m, lines));
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider provider) {
        CompoundTag r = new CompoundTag();
        for (Map.Entry<String, Long> e : state.toMap().entrySet()) r.put(e.getKey(), LongTag.valueOf(e.getValue()));
        tag.put("state", r);
        ListTag l = new ListTag();
        for (String s : state.logAll()) l.add(StringTag.valueOf(s));
        tag.put("log", l);
        return tag;
    }
}
