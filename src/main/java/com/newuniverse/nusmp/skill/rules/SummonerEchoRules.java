package com.newuniverse.nusmp.skill.rules;

import java.util.Set;

/**
 * The Blank Card (pack file 4), pure rules: a boss the player beat leaves an echo that can be caught for 60 s; the card holds at most 3; one echo in the field for 90 s, then 10 min of waiting;
 * a boss drops a Blank Card 25 % of the time. Astrel is found by owning one Rank A card of each of the 10 types and having caught echoes from 5 different worlds.
 * No Minecraft classes. Worst case of the whole feature: one extra follower per player for 90 s, a few numbers in the player's data.
 */
public final class SummonerEchoRules {
    private SummonerEchoRules() {}
    public static final int WINDOW_TICKS = 60 * 20, LIFE_TICKS = 90 * 20, WAIT_TICKS = 10 * 60 * 20, MAX_SAVED = 3, WORLDS_FOR_ASTREL = 5, RANK_A = 7, TYPES = 10;
    public static final double DROP_CHANCE = 0.25;
    public static final float BOSS_HEALTH = 150.0f;

    /** A boss: tagged as one, or tough enough; players and followers are never bosses. A non-empty allow list (entity type ids) narrows it to those. */
    public static boolean isBoss(boolean tagged, float maxHealth, boolean playerOrFollower, String typeId, String allowCsv) {
        if (playerOrFollower) return false;
        if (allowCsv != null && !allowCsv.isBlank()) { for (String s : allowCsv.split(",")) if (s.trim().equals(typeId)) return true; return false; }
        return tagged || maxHealth >= BOSS_HEALTH;
    }

    /** May the card catch the echo: it fell no more than 60 s ago. */
    public static boolean inWindow(long now, long fell) { return fell > 0 && now >= fell && now - fell <= WINDOW_TICKS; }

    /** The echo's creature: one of {@code n} Rank A creatures, the same boss always the same one. */
    public static int pick(String typeId, int n) { return n <= 0 ? -1 : Math.floorMod(typeId.hashCode(), n); }

    /** Can the card be used to call an echo now. */
    public static boolean mayCall(long now, long waitUntil, int saved, boolean oneInField) { return saved > 0 && !oneInField && now >= waitUntil; }

    /** The rank each type needs for Astrel: Rank A, or the highest rank the type has when it has none that high (the God type tops out below A). */
    public static int[] neededRanks(int[] types, int[] ranks) {
        int[] top = new int[TYPES];
        for (int i = 0; i < types.length && i < ranks.length; i++) if (types[i] >= 0 && types[i] < TYPES && ranks[i] <= RANK_A) top[types[i]] = Math.max(top[types[i]], ranks[i]);
        for (int t = 0; t < TYPES; t++) top[t] = Math.min(RANK_A, top[t]);
        return top;
    }

    /** The Astrel test: every one of the 10 types has a Rank A card in the book, and echoes of 5 different worlds were caught. */
    public static boolean astrelReady(boolean[] typeHasRankA, Set<String> worlds) {
        if (typeHasRankA == null || typeHasRankA.length < TYPES || worlds == null || worlds.size() < WORLDS_FOR_ASTREL) return false;
        for (int i = 0; i < TYPES; i++) if (!typeHasRankA[i]) return false;
        return true;
    }
}
