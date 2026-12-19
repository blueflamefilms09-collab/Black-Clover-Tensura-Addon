package com.newuniverse.nusmp.skill.pact;

/**
 * The powers of the pack, as data (pure, no Minecraft classes): which tab, what share of max magicule it costs, how long it waits, which mastery step opens it, and whether only Mephisto has it. The order of this enum is the
 * order of the modes (append only). Costs are a share of the maximum of magicule with a floor of 500 (Mephisto 1,000) ({@link #price}); waits are in seconds. The ten tricks of Silver Tongue are also in Mephisto, 50 % longer or
 * stronger and waiting 25 % less ({@link #waitTicks}).
 */
public enum PactPower {
    // ---- Silver Tongue: the ten tricks ----
    HANDSHAKE("handshake", Tab.TRICKS, 2, 30, 0, false),
    GAG_CLAUSE("gag_clause", Tab.TRICKS, 2, 25, 0, false),
    SMALL_PRINT("small_print", Tab.TRICKS, 1, 10, 0, false),
    COLLECTION("collection", Tab.TRICKS, 2, 20, 0, false),
    INSTALMENTS("instalments", Tab.TRICKS, 3, 40, 0, false),
    LOAN("loan", Tab.TRICKS, 1, 90, 0, false),
    HONEYED_WORDS("honeyed_words", Tab.TRICKS, 2, 45, 0, false),
    READ_THE_ROOM("read_the_room", Tab.TRICKS, 0, 5, 0, false),
    WITNESS("witness", Tab.TRICKS, 2, 35, 0, false),
    POKER_FACE("poker_face", Tab.TRICKS, 0, 0, 0, false),
    // ---- Mephisto, War ----
    DEFAULT("default", Tab.WAR, 6, 60, 0, true),
    DEBT_COLLECTOR("debt_collector", Tab.WAR, 5, 60, 0, true),
    LIQUIDATE("liquidate", Tab.WAR, 4, 25, 0, true),
    ASSET_FREEZE("asset_freeze", Tab.WAR, 4, 45, 0, true),
    HOSTILE_TAKEOVER("hostile_takeover", Tab.WAR, 6, 90, 1, true),
    BLACKMAIL("blackmail", Tab.WAR, 3, 40, 0, true),
    MARIONETTE("marionette", Tab.WAR, 5, 60, 2, true),
    EXCHANGE("exchange", Tab.WAR, 6, 120, 0, true),
    FORGED_SIGNATURE("forged_signature", Tab.WAR, 3, 30, 0, true),
    CLERKS("clerks", Tab.WAR, 5, 70, 0, true),
    // ---- Mephisto, Law ----
    COURT("court", Tab.LAW, 8, 180, 0, true),
    IRONCLAD("ironclad", Tab.LAW, 6, 70, 0, true),
    NULL_AND_VOID("null_and_void", Tab.LAW, 6, 60, 1, true),
    COUNTEROFFER("counteroffer", Tab.LAW, 1, 8, 0, true),
    INSURANCE("insurance", Tab.LAW, 3, 60, 0, true),
    REWRITE("rewrite", Tab.LAW, 5, 90, 2, true),
    SURRENDER("surrender", Tab.LAW, 2, 30, 0, true),
    LAST_BARGAIN("last_bargain", Tab.LAW, 0, 1200, 0, true),
    // ---- Mephisto, Stage ----
    CONDUCT("conduct", Tab.STAGE, 4, 60, 0, true),
    ENCORE("encore", Tab.STAGE, 4, 40, 0, true),
    GRAND_FINALE("grand_finale", Tab.STAGE, 30, 600, 4, true),
    HOUSE_WINS("house_wins", Tab.STAGE, 7, 120, 1, true),
    TRUE_FORM("true_form", Tab.STAGE, 10, 600, 3, true),
    WINGS("wings", Tab.STAGE, 1, 0, 0, true),
    VAULT("vault", Tab.STAGE, 2, 30, 2, true),
    MERGER("merger", Tab.STAGE, 10, 600, 1, true),
    WAGER("wager", Tab.STAGE, 0, 0, 0, true);

    public enum Tab { TRICKS, WAR, LAW, STAGE }

    public final String id;
    public final Tab tab;
    public final int costPercent, waitSeconds, step;
    public final boolean ultimateOnly;

    PactPower(String id, Tab tab, int costPercent, int waitSeconds, int step, boolean ultimateOnly) {
        this.id = id; this.tab = tab; this.costPercent = costPercent; this.waitSeconds = waitSeconds; this.step = step; this.ultimateOnly = ultimateOnly;
    }

    /** The great powers (10 % and more) are the ones the god-skill switch of TR Nightmare may turn off, and the ones Fifth One Free never makes free. */
    public boolean great() { return costPercent >= 10; }

    /** Magicule price: the share of the maximum, never below the floor (500, Mephisto 1,000). Free powers (0 %) are free. */
    public static double price(PactPower p, double maxMagicule, boolean ultimate, boolean fifthFree, int usedBefore, boolean trueForm) {
        if (p.costPercent <= 0) return 0.0;
        double pct = PactRules.cost(p.costPercent, usedBefore, fifthFree, trueForm);
        if (pct <= 0) return 0.0;
        return Math.max(ultimate ? 1000.0 : 500.0, Math.max(0.0, maxMagicule) * pct / 100.0);
    }

    /** The wait in ticks: Mephisto waits 25 % less for the ten tricks and 10 % less everywhere (Compound thinking), at least one second for a power that waits. */
    public static int waitTicks(PactPower p, boolean ultimate, boolean quicker) {
        if (p.waitSeconds <= 0) return 0;
        double s = p.waitSeconds * (ultimate && p.tab == Tab.TRICKS ? 0.75 : 1.0) * (ultimate && quicker ? 0.9 : 1.0);
        return (int) Math.max(20, Math.round(s * 20.0));
    }

    /** Mastery steps: 0 at the start, 1 at 25 %, 2 at 50 %, 3 at 75 %, 4 at 100 %. */
    public static int stepOf(double masteryFraction) {
        double m = Double.isFinite(masteryFraction) ? Math.max(0.0, Math.min(1.0, masteryFraction)) : 0.0;
        return (int) Math.floor(m * 4 + 1e-9);
    }

    public boolean open(double masteryFraction) { return stepOf(masteryFraction) >= step; }

    /** The powers of a skill in mode order: Silver Tongue the ten tricks; Mephisto the tricks, then War, Law and Stage. */
    public static java.util.List<PactPower> of(boolean ultimate) {
        java.util.List<PactPower> out = new java.util.ArrayList<>();
        for (PactPower p : values()) if (ultimate || !p.ultimateOnly) out.add(p);
        return out;
    }

    // ---- the seals: a stamp of wax on a foe, at most 10, 20 seconds, each new one starts the time again ----
    public static final int MAX_SEALS = 10, SEAL_TICKS = 400;

    /** Seals after one is added. */
    public static int addSeal(int seals) { return Math.min(MAX_SEALS, Math.max(0, seals) + 1); }

    /** True while the seals still hold. */
    public static boolean sealsHold(long now, long expiresAt) { return now < expiresAt; }

    /** Small Print: damage to a foe with a seal is 10 % more. */
    public static double smallPrint(int seals) { return seals > 0 ? 1.10 : 1.0; }

    /** Hidden Clause: the first blow on a foe sets a seal, then every eighth one. blow = 0 for the first blow on that foe. */
    public static boolean hiddenClauseSeals(int blow) { return blow == 0 || blow > 0 && blow % PactRules.HITS_PER_SEAL == 0; }
}
