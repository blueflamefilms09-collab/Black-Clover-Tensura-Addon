package com.newuniverse.nusmp.labyrinth.mega.goal;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.Map;
import java.util.function.IntPredicate;

/** Why: how far each floor's goal is must survive a restart. One small entry per visited floor (sector id), in {@code data/nusmp_stairs_goal.dat}; entries of sectors that no longer exist are dropped. */
public final class GoalData extends SavedData {
    public static final String NAME = "nusmp_stairs_goal";

    /** {@code done}: bits of {@link StairsGoal.Kind}. {@code seconds}: time the party has spent here. {@code hold}: seconds the marked room was held. */
    static final class Floor {
        int done, seconds, hold, hop, hopAt;
        StairsGoal.Seal seal = StairsGoal.Seal.CLOSED;
    }

    private final Map<Integer, Floor> floors = new HashMap<>();

    static GoalData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(new SavedData.Factory<>(GoalData::new, GoalData::load, null), NAME);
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
            t.putInt("done", f.done);
            t.putInt("sec", f.seconds);
            t.putInt("hold", f.hold);
            t.putInt("hop", f.hop);
            t.putInt("hopAt", f.hopAt);
            t.putString("seal", f.seal.name());
            l.add(t);
        });
        tag.put("floors", l);
        return tag;
    }

    static GoalData load(CompoundTag tag, HolderLookup.Provider registries) {
        GoalData d = new GoalData();
        for (Tag x : tag.getList("floors", Tag.TAG_COMPOUND)) {
            CompoundTag t = (CompoundTag) x;
            Floor f = d.of(t.getInt("id"));
            f.done = t.getInt("done");
            f.seconds = t.getInt("sec");
            f.hold = t.getInt("hold");
            f.hop = t.getInt("hop");
            f.hopAt = t.getInt("hopAt");
            for (StairsGoal.Seal s : StairsGoal.Seal.values()) if (s.name().equals(t.getString("seal"))) f.seal = s;
        }
        return d;
    }
}
