package com.newuniverse.nusmp.shishou.system;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Why: the world's one System record (there is one Shishou): the magic-stone value and rank, the Evolution points, the nodes bought, the story stage of the System Lady, the durability gauge, the timers of Potential
 * Release and Authority, and the announcement log. Pure and server-only; {@link SystemData} saves it. Durability and the timers refill lazily from game time stamps (nothing ticks).
 */
public final class SystemState {
    /** Story stage: 0 nothing, 1 the Shinso System (Unique), 2 the System Lady (Ultimate, after the farewell). */
    public static final int STAGE_NONE = 0, STAGE_SHINSO = 1, STAGE_LADY = 2;
    /** 6.25.0, appended for the next stages (the design: 3 = silence after the farewell, 4 = the God); nothing sets them yet. */
    public static final int STAGE_SILENCE = 3, STAGE_GOD = 4;

    private long stone;
    private int rank = SystemRules.BASE_RANK;
    private int points = SystemRules.START_POINTS;
    private long owned;
    private int stage = STAGE_SHINSO;
    private boolean spFailed;
    private double durability = SystemRules.DURABILITY_MAX;
    private final java.util.LinkedHashMap<String, Long> kinds = new java.util.LinkedHashMap<>(16, 0.75f, true);   // 7.x: per kind of creature, the kill tracker ({@link EvolutionRules}); at most MAX_TYPES kinds
    private long pointHundredths;                                                                                  // 7.x: the carried hundredths of an Evolution point
    private long libLearned, libReadyAt;                                   // lane shinso-ui: the Library (learned skills mask, game time the desk is free again)
    private final int[] libXp = new int[SystemLibraryRules.SKILLS];            // Library XP per skill (index = book * 2 + skill), 0 = not learned
    private int libFails;                                                       // failed study tries in a row (the pity counter)
    private long castOff = SystemCastRules.defaultOff();                                                  // 7.x: "she may use this cast on her own" switches, bit = cast ordinal, set = off
    private long wielderSeen;                                                // 7.x world event: game time the wielder was last online (0 = never)
    private boolean worldEventDone;                                           // 7.x: the 7-day event has spawned him
    private long durStamp, releaseUntil, releaseReadyAt, authUntil, authDayStart = -1_000_000L;
    private int echoes;
    private long authority, authStamp;
    private boolean authLocked;
    private final ArrayDeque<String> log = new ArrayDeque<>();

    public long libLearned() { return libLearned; }
    public long libReadyAt() { return libReadyAt; }
    public int libFails() { return libFails; }
    public int[] libXp() { return libXp; }

    /** Mastery per cast (index = cast) and per weapon form's right click (index = form). */
    private final int[] castUses = new int[SystemCastRules.Cast.values().length], formUses = new int[com.newuniverse.nusmp.shishou.ShishouForms.values().length];

    public int castMastery(int i) { return i >= 0 && i < castUses.length ? castUses[i] : 0; }
    public int formMastery(int i) { return i >= 0 && i < formUses.length ? formUses[i] : 0; }
    public void setCastMastery(int i, int v) { if (i >= 0 && i < castUses.length) castUses[i] = Math.max(0, Math.min(SystemCastRules.MASTERY_MAX, v)); }
    public void setFormMastery(int i, int v) { if (i >= 0 && i < formUses.length) formUses[i] = Math.max(0, Math.min(SystemCastRules.MASTERY_MAX, v)); }
    public void libAddXp(int idx, int xp) { if (idx >= 0 && idx < libXp.length && (libLearned >>> idx & 1L) != 0L) libXp[idx] = Math.max(SystemLibraryRules.THRESH[0], Math.min(SystemLibraryRules.MAX_XP, libXp[idx] + xp)); }
    /** Admin (rule 21): set a learned skill's XP. */
    public void adminXp(int idx, int xp) { if (idx >= 0 && idx < libXp.length) { libLearned |= 1L << idx; libXp[idx] = Math.max(SystemLibraryRules.THRESH[0], Math.min(SystemLibraryRules.MAX_XP, xp)); } }
    public void libLearn(int book, int skill) { if (book >= 0 && book < SystemLibraryRules.BOOKS && skill >= 0 && skill < SystemLibraryRules.SKILLS_PER_BOOK) { libLearned |= SystemLibraryRules.bit(book, skill); libFails = 0;  int ix = SystemLibraryRules.skillIndex(book, skill); if (libXp[ix] < SystemLibraryRules.THRESH[0]) libXp[ix] = SystemLibraryRules.THRESH[0]; } }
    public void libFail() { libFails = Math.min(SystemLibraryRules.PITY, libFails + 1); }
    public void libRest(long until) { libReadyAt = Math.max(0L, until); }
    /** Admin (rule 21): set or clear the Library state. */
    public void adminLibrary(long learnedMask, long readyAt, int fails) { libLearned = Math.max(0L, learnedMask) & ((1L << (SystemLibraryRules.BOOKS * SystemLibraryRules.SKILLS_PER_BOOK)) - 1L); libReadyAt = Math.max(0L, readyAt); libFails = Math.max(0, Math.min(SystemLibraryRules.PITY, fails)); for (int i = 0; i < libXp.length; i++) libXp[i] = (libLearned >>> i & 1L) != 0L ? Math.max(SystemLibraryRules.THRESH[0], libXp[i]) : 0; }
    public long stone() { return stone; }
    public int rank() { return rank; }
    public int points() { return points; }
    public long owned() { return owned; }
    public int stage() { return stage; }
    public int echoes() { return echoes; }
    public boolean has(SystemRules.Node n) { return (owned & n.bit()) != 0L; }
    public boolean spFailed() { return spFailed; }
    public long releaseUntil() { return releaseUntil; }
    public long authUntil() { return authUntil; }
    public boolean released(long now) { return now < releaseUntil; }
    public boolean authority(long now) { return now < authUntil; }

    // ---------------------------------------------------------------- Authority (6.25.0)
    /** Authority now: the stored value plus the passive gain since the stamp ({@link AuthorityRules}); nothing ticks. */
    public long authorityValue(long now) {
        return AuthorityRules.value(authority, authStamp, now, releaseUntil - SystemRules.RELEASE_TICKS, releaseUntil, false);
    }

    private void settleAuthority(long now) {
        authority = authorityValue(now);
        authStamp = Math.max(authStamp, now);
        authLocked = AuthorityRules.locked(authLocked, authority);
    }

    public boolean authorityLocked(long now) { return AuthorityRules.locked(authLocked, authorityValue(now)); }

    /** Adds Authority (kills, meals); returns the new value. */
    public long gainAuthority(long now, long amount) {
        settleAuthority(now);
        if (amount > 0L) authority = AuthorityRules.clamp(authority + amount);
        authLocked = AuthorityRules.locked(authLocked, authority);
        return authority;
    }

    /** Spends Authority if it is there and not locked; false (nothing changes) otherwise. */
    public boolean spendAuthority(long now, long amount) {
        settleAuthority(now);
        if (amount < 0L || authLocked || authority < amount) return false;
        authority -= amount;
        authLocked = AuthorityRules.locked(authLocked, authority);
        return true;
    }

    public double durability(long now) {
        if (now <= durStamp) return durability;
        return Math.min(SystemRules.DURABILITY_MAX, durability + (now - durStamp) / 20.0);       // one point a second
    }

    private void settle(long now) {
        durability = durability(now);
        durStamp = Math.max(durStamp, now);
    }

    /** Adds magic-stone value; returns the number of ranks gained (the points are granted here). */
    public int addStone(long amount) {
        if (amount <= 0L) return 0;
        stone = Math.min(SystemRules.stoneFor(SystemRules.MAX_RANK) + SystemRules.RANK_STEP, stone + amount);
        int now = SystemRules.rankFor(stone);
        int gained = Math.max(0, now - rank);
        if (gained > 0) {
            points += SystemRules.pointsFor(rank, now);
            rank = now;
        }
        return gained;
    }

    public enum Buy { OK, FAILED_RETRY, ALREADY, NO_POINTS, NEEDS_FIRST, UNKNOWN }

    /** Buys a node. Complex Doppelganger SP fails once the first time (the anime: "the first try failed, the retry worked"): half the price is lost and the next try succeeds. */
    public Buy buy(SystemRules.Node n) {
        if (n == null) return Buy.UNKNOWN;
        if (has(n)) return Buy.ALREADY;
        if (n.requires >= 0 && (owned & (1L << n.requires)) == 0L) return Buy.NEEDS_FIRST;
        if (points < n.cost) return Buy.NO_POINTS;
        if (n == SystemRules.Node.DOPPELGANGER_SP && !spFailed) {
            spFailed = true;
            points -= (n.cost + 1) / 2;
            return Buy.FAILED_RETRY;
        }
        points -= n.cost;
        owned |= n.bit();
        return Buy.OK;
    }

    /** Scraps an owned node for half its price; refused when another owned node needs it. */
    public boolean scrap(SystemRules.Node n) {
        if (n == null || !has(n)) return false;
        for (SystemRules.Node o : SystemRules.Node.values()) if (has(o) && o.requires == n.ordinal()) return false;
        owned &= ~n.bit();
        points += SystemRules.scrapValue(n);
        return true;
    }

    /** The story's grant: points and nodes in one go (a node already owned is skipped; the points are not checked). Returns the points left. */
    public int storyBuy(SystemRules.Node n) {
        if (n == null || has(n)) return points;
        owned |= n.bit();
        if (n == SystemRules.Node.DOPPELGANGER_SP) spFailed = true;
        points -= n.cost;
        return points;
    }

    public void givePoints(int p) { points += Math.max(0, p); }
    /** Lane shinso-ui: spends points (the Library); false and nothing taken when there are not enough. */
    public boolean spendPoints(int n) { if (n < 0 || points < n) return false; points -= n; return true; }
    public void setStage(int s) { stage = Math.max(STAGE_NONE, Math.min(STAGE_GOD, s)); }
    public void countEcho() { echoes++; }
    /** A kill of a creature kind worth {@code baseH} hundredths at first: returns the whole points now earned (the rest is carried). */
    public int killPoints(String kind, long now, int baseH) {
        if (kind == null || kind.isEmpty()) return 0;
        EvolutionRules.Result r = EvolutionRules.kill(kinds.getOrDefault(kind, 0L), now, baseH);
        if (r.hundredths() <= 0) return 0;
        kinds.put(kind, r.packed());
        while (kinds.size() > EvolutionRules.MAX_TYPES) kinds.remove(kinds.keySet().iterator().next());
        pointHundredths += r.hundredths();
        int whole = (int) (pointHundredths / 100L);
        pointHundredths %= 100L;
        if (whole > 0) points = (int) Math.min(100000L, (long) points + whole);
        return whole;
    }

    /** How many counted kills of this kind are on record (for the message). */
    public int kindCount(String kind, long now) { long v = kinds.getOrDefault(kind, 0L); return v == 0L || now - EvolutionRules.tickOf(v) >= EvolutionRules.LOCK_TICKS ? 0 : EvolutionRules.countOf(v); }

    public long castOff() { return castOff; }
    public void setCastOff(long m) { castOff = Math.max(0L, m); }
    public long wielderSeen() { return wielderSeen; }
    public void seeWielder(long now) { wielderSeen = Math.max(wielderSeen, now); }
    public boolean worldEventDone() { return worldEventDone; }
    public void setWorldEventDone(boolean d) { worldEventDone = d; }

    // ---------------------------------------------------------------- admin (7.x, rule 21): reproduce any state without playing for it
    /** Gives a node without points or prerequisites. */
    public void adminGrant(SystemRules.Node n) { if (n != null) owned |= n.bit(); }

    /** Takes a node (and every node that needs it) away, without refund. */
    public void adminRevoke(SystemRules.Node n) {
        if (n == null) return;
        owned &= ~n.bit();
        for (SystemRules.Node o : SystemRules.Node.values()) if (o.requires == n.ordinal()) owned &= ~o.bit();
    }

    /** Sets Authority to exactly this value (clamped) and unlocks it when it is above the lock line. */
    public void adminSetAuthority(long now, long value) {
        authority = AuthorityRules.clamp(value);
        authStamp = Math.max(authStamp, now);
        authLocked = AuthorityRules.locked(false, authority);
    }

    /** Ends Potential Release and Authority and clears both rests, so the next press is free. */
    public void adminResetTimers() { releaseUntil = 0L; releaseReadyAt = 0L; authUntil = 0L; authDayStart = -1_000_000L; }

    // ---------------------------------------------------------------- Potential Release
    /** True when a release can start now: not running, off its rest, and the durability covers its price. */
    public boolean canRelease(long now) { return !released(now) && now >= releaseReadyAt && durability(now) >= SystemRules.RELEASE_DURABILITY; }

    public void startRelease(long now) {
        settle(now);
        durability -= SystemRules.RELEASE_DURABILITY;
        releaseUntil = now + SystemRules.RELEASE_TICKS;
        releaseReadyAt = now + SystemRules.RELEASE_COOLDOWN_TICKS;
    }

    public long releaseReadyAt() { return releaseReadyAt; }

    // ---------------------------------------------------------------- Authority (once per in-game day)
    public boolean canAuthority(long now) { return stage >= STAGE_LADY && !authority(now) && now - authDayStart >= SystemRules.AUTHORITY_DAY_TICKS; }

    public void startAuthority(long now) {
        authUntil = now + SystemRules.AUTHORITY_TICKS;
        authDayStart = now;
    }

    /** The story's authority window (no day rule: it is the event itself). */
    public void startStoryAuthority(long now) { authUntil = now + SystemRules.AUTHORITY_TICKS; }

    public long authDayStart() { return authDayStart; }

    // ---------------------------------------------------------------- the announcement log
    public void announce(String line) {
        if (line == null || line.isBlank()) return;
        log.addLast(line.length() > 120 ? line.substring(0, 120) : line);
        while (log.size() > SystemRules.LOG_MAX) log.removeFirst();
    }

    /** The newest lines first, at most {@code n}. */
    public List<String> recent(int n) {
        List<String> all = new ArrayList<>(log);
        List<String> out = new ArrayList<>();
        for (int i = all.size() - 1; i >= 0 && out.size() < n; i--) out.add(all.get(i));
        return out;
    }

    public List<String> logAll() { return new ArrayList<>(log); }

    // ---------------------------------------------------------------- saving (flat map + the log)
    public Map<String, Long> toMap() {
        Map<String, Long> m = new LinkedHashMap<>();
        m.put("stone", stone); m.put("rank", (long) rank); m.put("points", (long) points); m.put("owned", owned); m.put("stage", (long) stage);
        m.put("spFailed", spFailed ? 1L : 0L); m.put("dur", (long) durability); m.put("durStamp", durStamp); m.put("relUntil", releaseUntil);
        m.put("relReady", releaseReadyAt); m.put("authUntil", authUntil); m.put("authDay", authDayStart); m.put("echoes", (long) echoes);
        m.put("wSeen", wielderSeen); m.put("cOff", castOff); m.put("cOffD", 1L); m.put("ptH", pointHundredths); for (var e : kinds.entrySet()) m.put("k:" + e.getKey(), e.getValue()); m.put("evDone", worldEventDone ? 1L : 0L);
        m.put("authV", authority); m.put("authT", authStamp); m.put("authLock", authLocked ? 1L : 0L);
        m.put("libL", libLearned); m.put("libR", libReadyAt); m.put("libP", (long) libFails);
        for (int i = 0; i < libXp.length; i++) if (libXp[i] > 0) m.put("lx" + i, (long) libXp[i]);
        for (int i = 0; i < castUses.length; i++) if (castUses[i] > 0) m.put("cm" + i, (long) castUses[i]);
        for (int i = 0; i < formUses.length; i++) if (formUses[i] > 0) m.put("fm" + i, (long) formUses[i]);
        return m;
    }

    public static SystemState fromMap(Map<String, Long> m, List<String> lines) {
        SystemState s = new SystemState();
        s.stone = Math.max(0L, m.getOrDefault("stone", 0L));
        s.rank = (int) Math.max(SystemRules.BASE_RANK, Math.min(SystemRules.MAX_RANK, m.getOrDefault("rank", (long) SystemRules.BASE_RANK)));
        s.points = (int) Math.max(0L, Math.min(100000L, m.getOrDefault("points", (long) SystemRules.START_POINTS)));
        s.owned = m.getOrDefault("owned", 0L);
        s.stage = (int) Math.max(0L, Math.min((long) STAGE_GOD, m.getOrDefault("stage", 1L)));
        s.spFailed = m.getOrDefault("spFailed", 0L) != 0L;
        s.durability = Math.max(0, Math.min(SystemRules.DURABILITY_MAX, m.getOrDefault("dur", (long) SystemRules.DURABILITY_MAX)));
        s.durStamp = m.getOrDefault("durStamp", 0L);
        s.releaseUntil = m.getOrDefault("relUntil", 0L);
        s.releaseReadyAt = m.getOrDefault("relReady", 0L);
        s.authUntil = m.getOrDefault("authUntil", 0L);
        s.authDayStart = m.getOrDefault("authDay", -1_000_000L);
        s.echoes = (int) Math.max(0L, Math.min(100000L, m.getOrDefault("echoes", 0L)));
        s.authority = AuthorityRules.clamp(m.getOrDefault("authV", 0L));
        s.authStamp = Math.max(0L, m.getOrDefault("authT", 0L));
        s.authLocked = m.getOrDefault("authLock", 0L) != 0L;
        s.wielderSeen = Math.max(0L, m.getOrDefault("wSeen", 0L));
        s.castOff = Math.max(0L, m.getOrDefault("cOff", 0L)) | (m.containsKey("cOffD") ? 0L : SystemCastRules.defaultOff());      // once, for a world saved before this
        s.pointHundredths = Math.max(0L, Math.min(99L, m.getOrDefault("ptH", 0L)));
        for (var e : m.entrySet()) if (e.getKey().startsWith("k:") && s.kinds.size() < EvolutionRules.MAX_TYPES && e.getValue() != null && e.getValue() > 0L) s.kinds.put(e.getKey().substring(2), e.getValue());
        s.worldEventDone = m.getOrDefault("evDone", 0L) != 0L;
        s.libLearned = Math.max(0L, m.getOrDefault("libL", 0L)) & ((1L << (SystemLibraryRules.BOOKS * SystemLibraryRules.SKILLS_PER_BOOK)) - 1L);
        s.libReadyAt = Math.max(0L, m.getOrDefault("libR", 0L));
        s.libFails = (int) Math.max(0L, Math.min((long) SystemLibraryRules.PITY, m.getOrDefault("libP", 0L)));
        for (int i = 0; i < SystemLibraryRules.SKILLS; i++) {                                                   // XP: an old save (a learned bit, no XP) reads as level 1
            long x = m.getOrDefault("lx" + i, 0L);
            s.libXp[i] = (s.libLearned >>> i & 1L) != 0L ? (int) Math.max(SystemLibraryRules.THRESH[0], Math.min((long) SystemLibraryRules.MAX_XP, x)) : 0;
        }
        for (int i = 0; i < s.castUses.length; i++) s.setCastMastery(i, (int) (long) m.getOrDefault("cm" + i, 0L));
        for (int i = 0; i < s.formUses.length; i++) s.setFormMastery(i, (int) (long) m.getOrDefault("fm" + i, 0L));
        if (lines != null) for (String l : lines) s.announce(l);
        return s;
    }
}
