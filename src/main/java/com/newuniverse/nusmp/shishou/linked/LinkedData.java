package com.newuniverse.nusmp.shishou.linked;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

/** Why: the one saved record of the Portal to the Linked Worlds: how many layers of the floating island are built, and when the Lich last fell ({@code nusmp_linked_worlds.dat}, Overworld storage). Server thread only. */
public final class LinkedData extends SavedData {
    public static final String NAME = "nusmp_linked_worlds";
    int layersBuilt;
    long lichDefeatedAt = Long.MIN_VALUE / 2;

    public static LinkedData get(MinecraftServer s) {
        return s.overworld().getDataStorage().computeIfAbsent(new SavedData.Factory<>(LinkedData::new, LinkedData::load, null), NAME);
    }

    public int layersBuilt() { return layersBuilt; }
    public long lichDefeatedAt() { return lichDefeatedAt; }
    public void setLayers(int n) { layersBuilt = n; setDirty(); }
    public void setDefeated(long t) { lichDefeatedAt = t; setDirty(); }

    static LinkedData load(CompoundTag t, HolderLookup.Provider p) {
        LinkedData d = new LinkedData();
        d.layersBuilt = t.getInt("layers");
        if (t.contains("defeated")) d.lichDefeatedAt = t.getLong("defeated");
        return d;
    }

    @Override
    public CompoundTag save(CompoundTag t, HolderLookup.Provider p) {
        t.putInt("layers", layersBuilt);
        t.putLong("defeated", lichDefeatedAt);
        return t;
    }
}
