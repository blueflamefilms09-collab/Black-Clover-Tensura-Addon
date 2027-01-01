package com.newuniverse.nusmp.labyrinth.mega.overstay;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.Map;
import java.util.function.IntPredicate;

/** Why: a party's time on a floor, and a hunt that is under way, must survive a restart (logging out never heals the Juggernaut). One small entry per visited floor, {@code data/nusmp_overstay.dat}. */
public final class OverstayData extends SavedData {
    public static final String NAME = "nusmp_overstay";

    /** {@code stage}: the warnings already given. {@code hunt}: seconds it has hunted, -1 when it is not here. {@code share}: what is left of its health. {@code beaten}: it was killed here, no timer any more. */
    static final class Floor {
        final OverstayRules.Clock clock = new OverstayRules.Clock();
        int stage, hunt = -1;
        float share = 1f;
        boolean beaten;

        /** The time starts over (a killed Juggernaut stays killed). */
        void restart() {
            clock.seconds = clock.safe = stage = 0;
            hunt = -1;
            share = 1f;
        }
    }

    private final Map<Integer, Floor> floors = new HashMap<>();

    static OverstayData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(new SavedData.Factory<>(OverstayData::new, OverstayData::load, null), NAME);
    }

    Floor of(int sector) { return floors.computeIfAbsent(sector, k -> new Floor()); }

    /** 7.50.0: the floor was renewed. */
    public static void forgetFloor(MinecraftServer server, int sector) { get(server).forget(sector); }

    void forget(int sector) {
        if (floors.remove(sector) != null) setDirty();
    }

    void prune(IntPredicate exists) {
        if (floors.keySet().removeIf(id -> !exists.test(id))) setDirty();
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag l = new ListTag();
        floors.forEach((id, f) -> {
            CompoundTag t = new CompoundTag();
            t.putInt("id", id);
            t.putInt("sec", f.clock.seconds);
            t.putInt("safe", f.clock.safe);
            t.putInt("stage", f.stage);
            t.putInt("hunt", f.hunt);
            t.putFloat("share", f.share);
            t.putBoolean("beaten", f.beaten);
            l.add(t);
        });
        tag.put("floors", l);
        return tag;
    }

    static OverstayData load(CompoundTag tag, HolderLookup.Provider registries) {
        OverstayData d = new OverstayData();
        for (Tag x : tag.getList("floors", Tag.TAG_COMPOUND)) {
            CompoundTag t = (CompoundTag) x;
            Floor f = d.of(t.getInt("id"));
            f.clock.seconds = t.getInt("sec");
            f.clock.safe = t.getInt("safe");
            f.stage = t.getInt("stage");
            f.hunt = t.getInt("hunt");
            f.share = t.getFloat("share");
            f.beaten = t.getBoolean("beaten");
        }
        return d;
    }
}
