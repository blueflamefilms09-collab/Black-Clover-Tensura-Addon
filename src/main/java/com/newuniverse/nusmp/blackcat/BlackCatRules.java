package com.newuniverse.nusmp.blackcat;

/**
 * Why: the Black Cat race line (docs/owner/fran_race/PROPOSAL.md) as pure ids and arithmetic, testable without the game. Three real Tensura races; every id contains {@code beast}, so
 * {@code multiverse.Race} puts them in the BEASTFOLK family.
 */
public final class BlackCatRules {
    private BlackCatRules() {}

    public static final String[] IDS = {"black_cat_beastkin", "black_tiger_beastkin", "black_celestial_tiger_beastkin"};

    /** 1, 2 or 3 for a race id of this line (with or without the namespace); 0 for anything else. */
    public static int step(String raceId) {
        if (raceId == null) return 0;
        for (int i = 0; i < IDS.length; i++) if (raceId.equals("anime_multiverse:" + IDS[i]) || raceId.equals(IDS[i])) return i + 1;
        return 0;
    }

    /** A need under the fast-evolve rule: a tenth, rounded up, never below 1 (0 stays 0: that need is off). */
    public static int need(int configured, boolean fast) {
        if (configured <= 0) return 0;
        return fast ? Math.max(1, (configured + 9) / 10) : configured;
    }

    /** The curse deed: a wicked foe counts only if it is big enough and no second player ever hurt it. */
    public static boolean soloWickedKill(boolean wicked, double maxHealth, double minHealth, boolean otherPlayerHurtIt) {
        return wicked && maxHealth >= minHealth && !otherPlayerHurtIt;
    }
}
