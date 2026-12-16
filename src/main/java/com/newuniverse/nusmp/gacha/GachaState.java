package com.newuniverse.nusmp.gacha;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Why (6.11.0): one player's gacha record: stars per owned card, recovering timers, active flags, shards, pity, today's rolls. Flat long map for saving ({@link #toMap}/{@link #fromMap}), so it round-trips in a pure test.
 */
public final class GachaState {
    private final Map<String, Integer> stars = new LinkedHashMap<>();
    private final Map<String, Long> recover = new LinkedHashMap<>();
    private final Map<String, Boolean> active = new LinkedHashMap<>();
    /** Trust data (6.16.0): trust per card, gifted-skill flags and daily counters, saved with the prefix x. */
    private final Map<String, Long> extra = new LinkedHashMap<>();
    private long shards;
    private int pityUr, pitySur, day, rollsToday, selected, order;
    private long lastRoll;

    public boolean owns(String id) { return stars.containsKey(id); }
    public int stars(String id) { return stars.getOrDefault(id, -1); }
    public int owned() { return stars.size(); }
    public long shards() { return shards; }
    public int pityUr() { return pityUr; }
    public int pitySur() { return pitySur; }
    public int rollsToday(int today) { return day == today ? rollsToday : 0; }
    public int selected() { return selected; }
    public int order() { return order; }
    public long lastRoll() { return lastRoll; }
    public void select(int i) { selected = Math.max(0, Math.min(GachaCards.ALL.size() - 1, i)); }
    public void setOrder(int o) { order = Math.max(0, Math.min(3, o)); }
    public void setLastRoll(long t) { lastRoll = t; }
    public void countRoll(int today) { if (day != today) { day = today; rollsToday = 0; } rollsToday++; }
    /** Admin: gives back n of today's rolls (n >= today's count clears it). */
    public void refundRolls(int today, int n) { if (day == today) rollsToday = Math.max(0, rollsToday - Math.max(0, n)); }
    public void clearCooldown() { lastRoll = 0L; }
    public void setPity(int[] p) { pityUr = p[0]; pitySur = p[1]; }
    public boolean recovering(String id, long now) { return recover.getOrDefault(id, 0L) > now; }
    public long recoverLeft(String id, long now) { return Math.max(0L, recover.getOrDefault(id, 0L) - now); }
    public void setRecover(String id, long until) { recover.put(id, until); }
    public boolean active(String id) { return active.getOrDefault(id, false); }
    public void setActive(String id, boolean v) { if (v) active.put(id, true); else active.remove(id); }
    public java.util.List<String> activeIds() { return java.util.List.copyOf(active.keySet()); }

    public long meta(String key) { return extra.getOrDefault(key, 0L); }
    public void setMeta(String key, long v) { if (v == 0L) extra.remove(key); else extra.put(key, v); }
    public int trust(String id) { return (int) meta("t." + id); }
    public void setTrust(String id, int t) { setMeta("t." + id, FollowerTrustRules.clamp(t)); }
    public boolean gifted(String id, String skill) { return meta("g." + id + "." + skill) != 0L; }
    public void markGifted(String id, String skill) { setMeta("g." + id + "." + skill, 1L); }

    public enum Got { NEW, STAR, SHARDS }

    /** Adds a won card: new, a star (UR and SUR duplicates, up to the cap) or shards. */
    public Got add(String id, GachaRules.Rarity r) {
        if (!stars.containsKey(id)) { stars.put(id, 0); return Got.NEW; }
        if (r.ordinal() >= GachaRules.Rarity.UR.ordinal() && stars.get(id) < GachaRules.MAX_STARS) { stars.merge(id, 1, Integer::sum); return Got.STAR; }
        shards += GachaRules.SHARDS[r.ordinal()];
        return Got.SHARDS;
    }

    public void addShards(long n) { shards = Math.max(0L, shards + n); }

    public Map<String, Long> toMap() {
        Map<String, Long> m = new LinkedHashMap<>();
        stars.forEach((k, v) -> m.put("c." + k, (long) v));
        recover.forEach((k, v) -> m.put("r." + k, v));
        active.forEach((k, v) -> m.put("a." + k, 1L));
        extra.forEach((k, v) -> m.put("x." + k, v));
        m.put("shards", shards); m.put("pityUr", (long) pityUr); m.put("pitySur", (long) pitySur); m.put("day", (long) day); m.put("rolls", (long) rollsToday);
        m.put("sel", (long) selected); m.put("order", (long) order); m.put("last", lastRoll);
        return m;
    }

    public static GachaState fromMap(Map<String, Long> m) {
        GachaState s = new GachaState();
        for (Map.Entry<String, Long> e : m.entrySet()) {
            String k = e.getKey(); long v = e.getValue();
            if (k.startsWith("c.")) s.stars.put(k.substring(2), (int) Math.max(0, Math.min(GachaRules.MAX_STARS, v)));
            else if (k.startsWith("r.")) s.recover.put(k.substring(2), v);
            else if (k.startsWith("a.")) s.active.put(k.substring(2), true);
            else if (k.startsWith("x.")) s.extra.put(k.substring(2), v);
        }
        s.shards = m.getOrDefault("shards", 0L); s.pityUr = (int) (long) m.getOrDefault("pityUr", 0L); s.pitySur = (int) (long) m.getOrDefault("pitySur", 0L);
        s.day = (int) (long) m.getOrDefault("day", 0L); s.rollsToday = (int) (long) m.getOrDefault("rolls", 0L);
        s.select((int) (long) m.getOrDefault("sel", 0L)); s.setOrder((int) (long) m.getOrDefault("order", 0L)); s.lastRoll = m.getOrDefault("last", 0L);
        return s;
    }
}
