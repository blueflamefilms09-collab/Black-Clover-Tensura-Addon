package com.newuniverse.nusmp.arc.zagred;

import java.util.List;

/**
 * Why: Zagred drops two grimoires of the same magic (Kotodama). The BASIC one is a rare drop that teaches six Words at normal strength. The GENESIS one is
 * the corrupted five-leaf grimoire itself: it exists ONCE PER WORLD (issued through the God of Order's ledger as the boss table's one_of_one), knows all
 * eighteen Words (three times the basic) and casts them 5x stronger, rising to 10x as its owner masters it. Pure so the owner's numbers are tests.
 * The PvP cap stays the mod's BalanceLaw: whatever this multiplier says, a hit on a PLAYER is still capped by the law's sliver of their health.
 */
public final class ZagredGrimoires {
    private ZagredGrimoires() {}

    public enum Kind { BASIC, GENESIS }

    /** The basic grimoire's six Words: the ones Zagred uses before his grimoire changes (anime: return, pin, swords, crush, heal, shatter). */
    public static final List<String> BASIC = List.of("reverse", "halt", "swords", "fall", "heal", "shatter");

    /** The Genesis grimoire: every Word of the mod's Kotodama magic (18 = 3x the basic six). */
    public static final List<String> GENESIS = List.of("halt", "shatter", "heal", "sludge", "trident", "swords", "seal", "reject", "fall", "reveal",
            "sleep", "petrify", "fear", "banish", "reverse", "drain", "redact", "overwrite");

    public static List<String> words(Kind k) { return k == Kind.GENESIS ? GENESIS : BASIC; }

    /** Strength multiplier on a Word's damage, heal and duration. Basic 1x. Genesis 5x at first bind, +5x linearly with mastery (0..1): 10x mastered. */
    public static double power(Kind k, double mastery) {
        if (k == Kind.BASIC) return 1.0;
        double m = Math.max(0.0, Math.min(1.0, mastery));
        return 5.0 + 5.0 * m;
    }

    /** Range multiplier: basic 1x, Genesis 1.5x rising to 2x. */
    public static double range(Kind k, double mastery) {
        if (k == Kind.BASIC) return 1.0;
        return 1.5 + 0.5 * Math.max(0.0, Math.min(1.0, mastery));
    }

    /** Cooldown multiplier: basic 1x, Genesis 0.6x falling to 0.4x. Never below 0.4 (no spam). */
    public static double cooldown(Kind k, double mastery) {
        if (k == Kind.BASIC) return 1.0;
        return 0.6 - 0.2 * Math.max(0.0, Math.min(1.0, mastery));
    }
}
