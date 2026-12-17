package com.newuniverse.nusmp.realm;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Why (5.33.0): the world's memory of the realm gates, saved with the Overworld: per realm whether its place was built, where its origin is, and when its boss last fell; and the open
 * tears (at most {@link RealmRules#MAX_TEARS}, so the file stays a few hundred bytes). Everything here is server state.
 */
public final class RealmData extends SavedData {
    /** One realm's state. {@code bossFellAt} is a game time in the realm's own level, -1 for never. */
    public static final class State {
        public boolean built;
        public int ox, oy, oz;
        public long bossFellAt = -1;
        /** 5.35.0: the grand expansion this place carries (0 = the first build only, 1 = grand build finished). */
        public int grand;
    }

    /** An open tear in the Overworld. */
    public record Tear(String realm, long expires, double x, double y, double z, boolean gate) {}

    public final Map<String, State> states = new LinkedHashMap<>();
    public final List<Tear> tears = new ArrayList<>();

    public static RealmData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(new SavedData.Factory<>(RealmData::new, RealmData::load, null), "nusmp_realms");
    }

    public State state(String realm) { return states.computeIfAbsent(realm, k -> new State()); }

    private static RealmData load(CompoundTag tag, HolderLookup.Provider provider) {
        RealmData d = new RealmData();
        CompoundTag s = tag.getCompound("states");
        for (String k : s.getAllKeys()) {
            CompoundTag t = s.getCompound(k);
            State st = new State();
            st.built = t.getBoolean("built");
            st.ox = t.getInt("ox");
            st.oy = t.getInt("oy");
            st.oz = t.getInt("oz");
            st.bossFellAt = t.contains("fell") ? t.getLong("fell") : -1;
            st.grand = t.getInt("grand");
            d.states.put(k, st);
        }
        ListTag list = tag.getList("tears", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size() && i < RealmRules.MAX_TEARS; i++) {
            CompoundTag t = list.getCompound(i);
            d.tears.add(new Tear(t.getString("realm"), t.getLong("exp"), t.getDouble("x"), t.getDouble("y"), t.getDouble("z"), t.getBoolean("gate")));
        }
        return d;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider provider) {
        CompoundTag s = new CompoundTag();
        for (Map.Entry<String, State> e : states.entrySet()) {
            CompoundTag t = new CompoundTag();
            State st = e.getValue();
            t.putBoolean("built", st.built);
            t.putInt("ox", st.ox);
            t.putInt("oy", st.oy);
            t.putInt("oz", st.oz);
            t.putLong("fell", st.bossFellAt);
            t.putInt("grand", st.grand);
            s.put(e.getKey(), t);
        }
        tag.put("states", s);
        ListTag list = new ListTag();
        for (Tear t : tears) {
            CompoundTag c = new CompoundTag();
            c.putString("realm", t.realm());
            c.putLong("exp", t.expires());
            c.putDouble("x", t.x());
            c.putDouble("y", t.y());
            c.putDouble("z", t.z());
            c.putBoolean("gate", t.gate());
            list.add(c);
        }
        tag.put("tears", list);
        return tag;
    }
}
