package com.newuniverse.nusmp.beastwill;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Why: the "no duplicate rewards" half of acquisition (3.45.0). Every core carries a serial and every direct offer has a key; the first time one is absorbed the ledger remembers it, so a duplicated stack
 * (a dupe exploit, a creative copy of an used core) can not be absorbed a second time. The ledger lives in the Overworld's data storage ({@code nusmp_beastwill_ledger.dat}), is bounded
 * ({@link #CAPACITY}; the oldest entry is forgotten first, so the worst case is a very old copy being accepted once) and is touched only when a core is absorbed, never per tick. Server thread only.
 */
public final class BeastWillLedger extends SavedData {
    public static final String NAME = "nusmp_beastwill_ledger";
    public static final int CAPACITY = 4096;

    private final Set<String> used = new LinkedHashSet<>();
    /** 6.79.0: will id -> "uuid;lastSeenDay" for the 1-of-1 (legendary) wills; at most a handful of entries. */
    private final java.util.Map<String, String> holders = new java.util.LinkedHashMap<>();

    public BeastWillLedger() {}

    public static BeastWillLedger get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(new SavedData.Factory<>(BeastWillLedger::new, BeastWillLedger::load, null), NAME);
    }

    public boolean has(String key) { return key != null && used.contains(key); }

    /** Remembers the key; false (nothing changed) when it was already used or is not a key. */
    public boolean consume(String key) {
        if (key == null || key.isEmpty() || key.length() > 120) return false;
        if (!used.add(key)) return false;
        Iterator<String> it = used.iterator();
        while (used.size() > CAPACITY && it.hasNext()) {
            it.next();
            it.remove();
        }
        setDirty();
        return true;
    }

    public int size() { return used.size(); }

    /** True when somebody other than {@code asker} holds the 1-of-1 will and has been seen within the expiry. */
    public boolean takenByOther(String will, long today, String asker) {
        String v = holders.get(will);
        if (v == null) return false;
        int i = v.indexOf(';');
        if (i < 0) return false;
        try { return BeastWillRules.takenByOther(v.substring(0, i), Long.parseLong(v.substring(i + 1)), today, asker); } catch (NumberFormatException e) { return false; }
    }

    public void claim(String will, String uuid, long today) { if (holders.size() < 64) { holders.put(will, uuid + ";" + today); setDirty(); } }

    /** True when {@code uuid} holds the 1-of-1 will with a claim that is still running. */
    public boolean heldBy(String will, String uuid, long today) {
        String v = holders.get(will);
        if (v == null || !v.startsWith(uuid + ";")) return false;
        try { return BeastWillRules.claimActive(Long.parseLong(v.substring(v.indexOf(';') + 1)), today); } catch (NumberFormatException e) { return false; }
    }

    public boolean hasEntry(String will) { return holders.containsKey(will); }

    public boolean release(String will) { boolean r = holders.remove(will) != null; if (r) setDirty(); return r; }

    static BeastWillLedger load(CompoundTag tag, HolderLookup.Provider provider) {
        BeastWillLedger l = new BeastWillLedger();
        ListTag list = tag.getList("used", Tag.TAG_STRING);
        for (int i = 0; i < list.size() && l.used.size() < CAPACITY; i++) {
            String s = list.getString(i);
            if (!s.isEmpty() && s.length() <= 120) l.used.add(s);
        }
        CompoundTag h = tag.getCompound("holders");
        for (String k : h.getAllKeys()) if (l.holders.size() < 64 && k.length() <= 60) l.holders.put(k, h.getString(k));
        return l;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider provider) {
        ListTag list = new ListTag();
        for (String s : used) list.add(StringTag.valueOf(s));
        tag.put("used", list);
        CompoundTag h = new CompoundTag();
        for (java.util.Map.Entry<String, String> e : holders.entrySet()) h.putString(e.getKey(), e.getValue());
        tag.put("holders", h);
        return tag;
    }
}
