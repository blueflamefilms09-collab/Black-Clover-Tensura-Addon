package com.newuniverse.nusmp.skill.pact;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * The world's memory of every deal, saved with the overworld ("nusmp_pact", with a version number like the other systems). What a book carries is only the deal's number; everything the deal means lives here,
 * so a copied or forged book is worth nothing and the first signature counts. Also per player: kept and broken deals, debts, the voice settings, who blocked whom, and the partners counted for growth.
 * Bounded: at most {@link #MAX_DEALS} deals (finished ones are pruned oldest first once a day's work is done by {@link PactService#prune}), {@link #MAX_LOG} log lines kept for 30 days.
 */
public final class PactStore extends SavedData {
    public static final int VERSION = 1, MAX_DEALS = 20000, MAX_LOG = 600;
    public static final long LOG_MILLIS = 30L * 24 * 3600 * 1000, DEBT_FORGIVE_MILLIS = 14L * 24 * 3600 * 1000;

    /** What one player has with the deal skills. Voice: 0 the Dealer (man), 1 the Lady, 2 the Old Master, 3 off. Lang: 0 English, 1 Japanese. */
    public static final class Player {
        public int kept, broken;
        public int voice, lang, volume = 100;
        public boolean offersOff, tutorialDone;
        public int element = -1;
        public final Set<UUID> blocked = new HashSet<>();
        public final Map<UUID, Integer> partners = new HashMap<>();     // signed deals as the maker, by partner: only 3 of each count for growth
        public final List<Debt> debts = new ArrayList<>();
        public double givenAway;                                         // power from deals given to partners (percent)
        /** Things that wait for a player who was offline: {op: give_item / give_skill / forget_skill, ...}. Delivered at the next login. At most 200. */
        public final List<CompoundTag> pending = new ArrayList<>();
        /** The storage of the deal skills: one SNBT string for each slot ("" = empty), 135 slots (Mephisto 243). The page that opens next. */
        public final List<String> storage = new ArrayList<>();
        public int storagePage, vaultPage;
        public boolean guideMaker, guideClient;
        /** The Vault of Mephisto: 108 more places, one SNBT string each. */
        public final List<String> vault = new ArrayList<>();
        public long wagerDay; public int wagerCount;
    }

    /** What one partner still owes one maker. points = magicule / 1000. */
    public static final class Debt {
        public UUID maker; public UUID deal; public double left; public long since;
    }

    public record LogLine(long at, UUID deal, String text) {}

    public final Map<UUID, PactDeal> deals = new LinkedHashMap<>();
    public final Map<UUID, Player> players = new HashMap<>();
    public final List<LogLine> log = new ArrayList<>();
    /** OPEN and RUNNING deals only (rebuilt at load): the 5 second sweep and the limits read this, never all {@link #MAX_DEALS}. */
    public final Set<UUID> active = new HashSet<>();

    public void touch(PactDeal d) {
        if (d.status == PactDeal.Status.OPEN || d.status == PactDeal.Status.RUNNING) active.add(d.id); else active.remove(d.id);
        setDirty();
    }

    public static PactStore get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(new SavedData.Factory<>(PactStore::new, PactStore::load, null), "nusmp_pact");
    }

    public Player player(UUID id) { return players.computeIfAbsent(id, k -> new Player()); }

    public void log(UUID deal, String text) {
        long now = System.currentTimeMillis();
        log.add(new LogLine(now, deal, text.length() > 200 ? text.substring(0, 200) : text));
        while (log.size() > MAX_LOG || !log.isEmpty() && now - log.get(0).at() > LOG_MILLIS) log.remove(0);
        setDirty();
    }

    /** Deals a player is part of and that are in the given state. At most a few hundred rows scanned, only on a button press or a 5 second check of one player. */
    public List<PactDeal> of(UUID who, PactDeal.Status status) {
        List<PactDeal> out = new ArrayList<>();
        for (PactDeal d : deals.values()) if (d.status == status && d.party(who)) out.add(d);
        return out;
    }

    public int runningAsMaker(UUID maker) {
        int n = 0;
        for (UUID id : active) { PactDeal d = deals.get(id); if (d != null && d.maker.equals(maker)) n++; }
        return n;
    }

    // ------------------------------------------------------------------ save and load

    private static CompoundTag goodTag(PactGood g) {
        CompoundTag t = new CompoundTag();
        t.putString("k", g.kind().name()); t.putString("id", g.id()); t.putDouble("n", g.amount()); t.putString("h", g.how().name()); t.putLong("t", g.hours());
        if (!g.extra().isEmpty()) t.putString("x", g.extra());
        return t;
    }

    private static PactGood goodOf(CompoundTag t) {
        try {
            return new PactGood(PactGood.Kind.valueOf(t.getString("k")), t.getString("id"), t.getDouble("n"), PactRules.How.valueOf(t.getString("h")), t.getLong("t"), t.getString("x"));
        } catch (IllegalArgumentException bad) {
            return null;
        }
    }

    private static ListTag goods(List<PactGood> l) {
        ListTag out = new ListTag();
        for (PactGood g : l) out.add(goodTag(g));
        return out;
    }

    private static void readGoods(ListTag in, List<PactGood> out) {
        for (int i = 0; i < in.size() && out.size() < PactDeal.MAX_GOODS; i++) { PactGood g = goodOf(in.getCompound(i)); if (g != null) out.add(g); }
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider provider) {
        tag.putInt("version", VERSION);
        ListTag dl = new ListTag();
        for (PactDeal d : deals.values()) {
            CompoundTag t = new CompoundTag();
            t.putUUID("id", d.id); t.putUUID("maker", d.maker); if (d.target != null) t.putUUID("target", d.target);
            t.putString("mn", d.makerName); t.putString("tn", d.targetName); t.putString("title", d.title); t.putString("print", d.print);
            t.putString("status", d.status.name()); t.putString("way", d.wayOut.name());
            t.putBoolean("one", d.oneTime); t.putBoolean("nv", d.noViolence); t.putBoolean("ult", d.ultimate); t.putBoolean("red", d.red);
            t.putLong("c", d.createdAt); t.putLong("s", d.signedAt); t.putLong("e", d.endedAt); t.putLong("dur", d.durationMillis);
            t.putInt("f", d.faults); t.putLong("fa", d.faultAt); t.putBoolean("lock", d.makerLocked); t.putBoolean("mw", d.makerWantsEnd); t.putBoolean("tw", d.targetWantsEnd); t.putDouble("debt", d.debt); t.putString("cm", d.condMob); t.putInt("cn", d.condN); t.putInt("cd", d.condDone);
            t.put("gives", goods(d.targetGives)); t.put("gets", goods(d.targetGets));
            dl.add(t);
        }
        tag.put("deals", dl);
        ListTag pl = new ListTag();
        for (var e : players.entrySet()) {
            Player p = e.getValue();
            CompoundTag t = new CompoundTag();
            t.putUUID("id", e.getKey()); t.putInt("kept", p.kept); t.putInt("broken", p.broken); t.putInt("voice", p.voice); t.putInt("lang", p.lang); t.putInt("vol", p.volume);
            t.putBoolean("off", p.offersOff); t.putBoolean("tut", p.tutorialDone); t.putInt("el", p.element); t.putDouble("away", p.givenAway);
            ListTag bl = new ListTag();
            for (UUID u : p.blocked) { CompoundTag b = new CompoundTag(); b.putUUID("u", u); bl.add(b); }
            t.put("blocked", bl);
            ListTag pa = new ListTag();
            for (var q : p.partners.entrySet()) { CompoundTag b = new CompoundTag(); b.putUUID("u", q.getKey()); b.putInt("n", q.getValue()); pa.add(b); }
            t.put("partners", pa);
            ListTag db = new ListTag();
            for (Debt d : p.debts) { CompoundTag b = new CompoundTag(); b.putUUID("m", d.maker); b.putUUID("d", d.deal); b.putDouble("l", d.left); b.putLong("s", d.since); db.add(b); }
            t.put("debts", db);
            ListTag pe = new ListTag();
            for (CompoundTag c : p.pending) pe.add(c.copy());
            t.put("pending", pe);
            ListTag sl = new ListTag();
            for (String x : p.storage) sl.add(net.minecraft.nbt.StringTag.valueOf(x));
            t.put("store", sl);
            ListTag vl = new ListTag();
            for (String x : p.vault) vl.add(net.minecraft.nbt.StringTag.valueOf(x));
            t.put("vault", vl); t.putInt("vpage", p.vaultPage); t.putBoolean("gm", p.guideMaker); t.putBoolean("gc", p.guideClient); t.putInt("page", p.storagePage); t.putLong("wday", p.wagerDay); t.putInt("wn", p.wagerCount);
            pl.add(t);
        }
        tag.put("players", pl);
        ListTag ll = new ListTag();
        for (LogLine l : log) { CompoundTag t = new CompoundTag(); t.putLong("at", l.at()); t.putUUID("d", l.deal()); t.putString("x", l.text()); ll.add(t); }
        tag.put("log", ll);
        return tag;
    }

    public static PactStore load(CompoundTag tag, HolderLookup.Provider provider) {
        PactStore s = new PactStore();
        ListTag dl = tag.getList("deals", Tag.TAG_COMPOUND);
        for (int i = 0; i < dl.size() && s.deals.size() < MAX_DEALS; i++) {
            CompoundTag t = dl.getCompound(i);
            if (!t.hasUUID("id") || !t.hasUUID("maker")) continue;
            try {
                PactDeal d = new PactDeal(t.getUUID("id"));
                d.maker = t.getUUID("maker"); d.target = t.hasUUID("target") ? t.getUUID("target") : null;
                d.makerName = t.getString("mn"); d.targetName = t.getString("tn"); d.title = t.getString("title"); d.print = t.getString("print");
                d.status = PactDeal.Status.valueOf(t.getString("status")); d.wayOut = PactDeal.WayOut.valueOf(t.getString("way"));
                d.oneTime = t.getBoolean("one"); d.noViolence = t.getBoolean("nv"); d.ultimate = t.getBoolean("ult"); d.red = t.getBoolean("red");
                d.createdAt = t.getLong("c"); d.signedAt = t.getLong("s"); d.endedAt = t.getLong("e"); d.durationMillis = t.getLong("dur");
                d.faults = t.getInt("f"); d.faultAt = t.getLong("fa"); d.makerLocked = t.getBoolean("lock"); d.makerWantsEnd = t.getBoolean("mw"); d.targetWantsEnd = t.getBoolean("tw"); d.debt = t.getDouble("debt"); d.condMob = t.getString("cm"); d.condN = t.getInt("cn"); d.condDone = t.getInt("cd");
                readGoods(t.getList("gives", Tag.TAG_COMPOUND), d.targetGives); readGoods(t.getList("gets", Tag.TAG_COMPOUND), d.targetGets);
                s.deals.put(d.id, d);
                if (d.status == PactDeal.Status.OPEN || d.status == PactDeal.Status.RUNNING) s.active.add(d.id);
            } catch (IllegalArgumentException bad) { /* a deal of an unknown future version is skipped, never crashes the world */ }
        }
        ListTag pl = tag.getList("players", Tag.TAG_COMPOUND);
        for (int i = 0; i < pl.size(); i++) {
            CompoundTag t = pl.getCompound(i);
            if (!t.hasUUID("id")) continue;
            Player p = new Player();
            p.kept = t.getInt("kept"); p.broken = t.getInt("broken"); p.voice = Math.max(0, Math.min(3, t.getInt("voice"))); p.lang = Math.max(0, Math.min(1, t.getInt("lang")));
            p.volume = t.contains("vol") ? Math.max(0, Math.min(100, t.getInt("vol"))) : 100; p.offersOff = t.getBoolean("off"); p.tutorialDone = t.getBoolean("tut"); p.element = t.contains("el") ? t.getInt("el") : -1;
            p.givenAway = t.getDouble("away");
            ListTag bl = t.getList("blocked", Tag.TAG_COMPOUND);
            for (int j = 0; j < bl.size() && j < 200; j++) if (bl.getCompound(j).hasUUID("u")) p.blocked.add(bl.getCompound(j).getUUID("u"));
            ListTag pa = t.getList("partners", Tag.TAG_COMPOUND);
            for (int j = 0; j < pa.size(); j++) if (pa.getCompound(j).hasUUID("u")) p.partners.put(pa.getCompound(j).getUUID("u"), pa.getCompound(j).getInt("n"));
            ListTag db = t.getList("debts", Tag.TAG_COMPOUND);
            for (int j = 0; j < db.size(); j++) { CompoundTag b = db.getCompound(j); if (!b.hasUUID("m") || !b.hasUUID("d")) continue; Debt d = new Debt(); d.maker = b.getUUID("m"); d.deal = b.getUUID("d"); d.left = b.getDouble("l"); d.since = b.getLong("s"); p.debts.add(d); }
            ListTag pe = t.getList("pending", Tag.TAG_COMPOUND);
            for (int j = 0; j < pe.size() && j < 200; j++) p.pending.add(pe.getCompound(j).copy());
            ListTag sl = t.getList("store", Tag.TAG_STRING);
            for (int j = 0; j < sl.size() && j < 243; j++) p.storage.add(sl.getString(j));
            ListTag vl = t.getList("vault", Tag.TAG_STRING);
            for (int j = 0; j < vl.size() && j < 108; j++) p.vault.add(vl.getString(j));
            p.vaultPage = t.getInt("vpage"); p.guideMaker = t.getBoolean("gm"); p.guideClient = t.getBoolean("gc");
            p.storagePage = t.getInt("page"); p.wagerDay = t.getLong("wday"); p.wagerCount = t.getInt("wn");
            s.players.put(t.getUUID("id"), p);
        }
        ListTag ll = tag.getList("log", Tag.TAG_COMPOUND);
        for (int i = 0; i < ll.size() && s.log.size() < MAX_LOG; i++) { CompoundTag t = ll.getCompound(i); if (t.hasUUID("d")) s.log.add(new LogLine(t.getLong("at"), t.getUUID("d"), t.getString("x"))); }
        return s;
    }
}
