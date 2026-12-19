package com.newuniverse.nusmp.shishou.system;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Why (owner, 7.x, design section 7): Consolidation as in the anime: she looks through the wielder's own skills, suggests the ones that are hardly used, and, when asked, takes them and turns them into Evolution points that
 * buy her upgrades. She only ever SUGGESTS; nothing is scrapped without the wielder's yes. Pure rules: points by tier (Common 1, Extra 5, Unique 25, Ultimate never) and the choice of up to three barely-used skills.
 */
public final class ConsolidateRules {
    private ConsolidateRules() {}

    public static final int MAX_OFFER = 3;
    public static final double UNUSED_BELOW = 0.25;                  // a skill under a quarter of its mastery counts as hardly used
    /** 6.61.0 (owner): only a skill at FULL mastery may be consolidated (was: under a quarter). Each skill id pays out once per player, and offers have a rest, so it cannot be farmed. */
    public static final double FULL_MASTERY = 0.999;
    public static final int OFFER_REST_TICKS = 6000;
    public static final int PENDING_TICKS = 1200;                     // the offer stays open for a minute

    /** @param tier 0 common, 1 extra, 2 unique, 3 ultimate (never) */
    public static int points(int tier) { return switch (tier) { case 0 -> 1; case 1 -> 5; case 2 -> 25; default -> 0; }; }

    public record Candidate(String id, int tier, double masteryFraction) {}

    /** Up to three candidates at full mastery, in id order; Ultimates and the protected ones are never offered. */
    public static List<Candidate> offer(List<Candidate> all) {
        List<Candidate> ok = new ArrayList<>();
        for (Candidate c : all) if (c.tier() >= 0 && c.tier() <= 2 && c.masteryFraction() >= FULL_MASTERY && !protectedId(c.id())) ok.add(c);
        ok.sort(Comparator.comparingDouble(Candidate::masteryFraction).thenComparing(Candidate::id));
        return ok.size() > MAX_OFFER ? new ArrayList<>(ok.subList(0, MAX_OFFER)) : ok;
    }

    /** Skills that are never offered: the System itself, the sword's, and the intrinsic ones every race needs. */
    public static boolean protectedId(String id) {
        if (id == null) return true;
        String p = id.substring(id.indexOf(':') + 1);
        return p.equals("shinso_system") || p.equals("system_lady") || p.equals("shishou") || p.contains("resistance") || p.contains("nullification") || p.startsWith("race_") || p.contains("body");
    }

    public static int total(List<Candidate> chosen) { int t = 0; for (Candidate c : chosen) t += points(c.tier()); return t; }
}
