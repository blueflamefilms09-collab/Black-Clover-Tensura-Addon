package com.newuniverse.nusmp.skill.pact;

import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.List;

/**
 * Why: Silver Tongue and Mephisto change gameplay, so every setting of docs/owner/silver_tongue_pack/SILVER_TONGUE.md ("Settings") is a SERVER setting; the server owner decides, the client only draws.
 * File: anime_multiverse/pact-server.toml (registered by {@link PactBoot}). {@code silverTongue = false} switches the whole skill off (the skills stay registered, nothing runs), so nothing existing changes.
 */
public final class PactConfig {
    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.BooleanValue SILVER_TONGUE, TRICKS, LOCK_EARLY, DEBT, MAJIN, WAGER, COURT_IN_PVP;
    public static final ModConfigSpec.IntValue MAX_USERS, EVOLVE_DEALS, ACTIVE_DEALS, ACTIVE_DEALS_ULTIMATE, WAGER_DAILY, GRACE_SECONDS, GROWTH_MAX;
    public static final ModConfigSpec.DoubleValue MAX_SHARE, POWER;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> PROTECTED;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        b.push("silverTongue");
        SILVER_TONGUE = b.comment("Silver Tongue / Mephisto, the deal maker skill (a contract book that goes from hand to hand). false = the skill does nothing and no deal can be made or signed.").define("silverTongue", true);
        MAX_USERS = b.comment("How many players may hold Silver Tongue or Mephisto at once. 0 = no limit.").defineInRange("pactMaxUsers", 0, 0, 1000);
        ACTIVE_DEALS = b.comment("Most running deals of a Silver Tongue maker.").defineInRange("pactActiveDeals", 50, 1, 1000);
        ACTIVE_DEALS_ULTIMATE = b.comment("Most running deals of a Mephisto maker.").defineInRange("pactActiveDealsUltimate", 200, 1, 5000);
        MAX_SHARE = b.comment("All deals of one player together take at most this share of his EP, magicule, aura and of each attribute (0.9 at the very most).").defineInRange("pactMaxShare", 0.5, 0.01, 0.9);
        POWER = b.comment("Multiplies the damage of every power of Silver Tongue and Mephisto (0 = none, 1 = as designed, up to 5).").defineInRange("pactPower", 1.0, 0.0, 5.0);
        EVOLVE_DEALS = b.comment("Deals that count for growth (at most 3 per partner) a Silver Tongue needs before it may become Mephisto, on top of its mastery and 1,000,000 max magicule.").defineInRange("pactEvolveDeals", 10, 0, 1000);
        TRICKS = b.comment("false = only the deal maker is left, with none of the extra powers (the ten tricks and the powers of Mephisto). Deals are complete without them.").define("pactTricks", true);
        LOCK_EARLY = b.comment("true = what the maker promises is locked away when he writes the book; false = only when the book is signed.").define("pactLockEarly", true);
        DEBT = b.comment("true = a partner who breaks a deal owes the maker a debt. false = no debt.").define("pactDebt", true);
        MAJIN = b.comment("true = turning the skill on counts as becoming a demon lord's kind (Majin), as in the original.").define("pactMajin", true);
        GROWTH_MAX = b.comment("Most power from deals, in percent.").defineInRange("pactGrowthMax", 1000, 100, 100000);
        PROTECTED = b.comment("Skill ids that can never be traded in a deal (the owner's list).").defineListAllowEmpty("pactProtected", List.of(), o -> o instanceof String);
        WAGER = b.comment("The Wager Table of Mephisto. false = off.").define("pactWager", true);
        WAGER_DAILY = b.comment("Most bets one player may place each day.").defineInRange("pactWagerDaily", 20, 1, 1000);
        GRACE_SECONDS = b.comment("Seconds a partner has to repair a first fault before the deal counts as broken.").defineInRange("pactGraceSeconds", 300, 0, 86400);
        COURT_IN_PVP = b.comment("false = The Court of Mephisto does not bind players.").define("courtInPvp", true);
        b.pop();
        SPEC = b.build();
    }

    private PactConfig() {}

    /** Reads a value; before the config is loaded (tests, early startup) the default stands in. */
    private static <T> T get(ModConfigSpec.ConfigValue<T> v) {
        try { return v.get(); } catch (IllegalStateException notLoaded) { return v.getDefault(); }
    }

    public static boolean enabled() { return get(SILVER_TONGUE); }
    public static boolean tricks() { return enabled() && get(TRICKS); }
    public static int maxUsers() { return get(MAX_USERS); }
    public static int activeDeals(boolean ultimate) { return ultimate ? get(ACTIVE_DEALS_ULTIMATE) : get(ACTIVE_DEALS); }
    public static double maxShare() { return get(MAX_SHARE); }
    public static double power() { double v = get(POWER); return Double.isFinite(v) ? Math.max(0.0, Math.min(5.0, v)) : 1.0; }
    public static int evolveDeals() { return get(EVOLVE_DEALS); }
    public static boolean lockEarly() { return get(LOCK_EARLY); }
    public static boolean debt() { return get(DEBT); }
    public static boolean majin() { return get(MAJIN); }
    public static double growthMax() { return get(GROWTH_MAX); }
    public static boolean wager() { return enabled() && get(WAGER); }
    public static int wagerDaily() { return get(WAGER_DAILY); }
    public static int graceTicks() { return get(GRACE_SECONDS) * 20; }
    public static boolean courtInPvp() { return get(COURT_IN_PVP); }

    public static boolean isProtected(String skillId) {
        for (String s : get(PROTECTED)) if (s.equals(skillId)) return true;
        return false;
    }
}
