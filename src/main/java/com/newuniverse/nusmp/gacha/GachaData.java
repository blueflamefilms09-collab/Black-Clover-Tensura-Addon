package com.newuniverse.nusmp.gacha;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.LongTag;
import net.minecraft.nbt.NumericTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/** Why (6.11.0): saves every player's {@link GachaState} (keyed by UUID) in {@code nusmp_gacha.dat}. Server thread only. */
public final class GachaData extends SavedData {
    public static final String NAME = "nusmp_gacha";
    private final Map<UUID, GachaState> players = new HashMap<>();

    public static GachaData get(MinecraftServer s) {
        return s.overworld().getDataStorage().computeIfAbsent(new SavedData.Factory<>(GachaData::new, GachaData::load, null), NAME);
    }

    public GachaState of(UUID id) { setDirty(); return players.computeIfAbsent(id, k -> new GachaState()); }

    static GachaData load(CompoundTag tag, HolderLookup.Provider p) {
        GachaData d = new GachaData();
        CompoundTag all = tag.getCompound("players");
        for (String k : all.getAllKeys()) {
            try {
                Map<String, Long> m = new LinkedHashMap<>();
                CompoundTag t = all.getCompound(k);
                for (String f : t.getAllKeys()) if (t.get(f) instanceof NumericTag n) m.put(f, n.getAsLong());
                d.players.put(UUID.fromString(k), GachaState.fromMap(m));
            } catch (IllegalArgumentException ignored) { /* a bad key is skipped */ }
        }
        return d;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider p) {
        CompoundTag all = new CompoundTag();
        players.forEach((id, s) -> { CompoundTag t = new CompoundTag(); s.toMap().forEach((k, v) -> t.put(k, LongTag.valueOf(v))); all.put(id.toString(), t); });
        tag.put("players", all);
        return tag;
    }
}
