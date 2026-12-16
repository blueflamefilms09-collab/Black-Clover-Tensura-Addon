package com.newuniverse.nusmp.gacha;

import java.util.List;
import java.util.Set;

/**
 * Why (6.16.0): how much a follower trusts its owner, and what that trust unlocks (docs/gacha/follower_skills_spec.md). Pure, Minecraft-free, tested. Trust is a number 0..99 per owner and per card,
 * with six levels (Stranger 0, Acquaintance 3, Friend 10, Close 25, Bonded 60, Sworn 99) on the same scale as the companions' rapport. Earned by loved gifts (first two a day +5, then +1), plain food +2,
 * a daily high five +1, and fighting beside the owner (+1 per foe finished, at most 5 a day); a hated gift costs 1. No passive decay. Each level can gift the owner ONE copy of one of the follower's skills,
 * once, remembered in the saved state ({@link GachaState}); the follower keeps its own.
 */
public final class FollowerTrustRules {
    private FollowerTrustRules() {}

    public static final int MAX = 99, LEVELS = 6;
    public static final int[] AT = {0, 3, 10, 25, 60, 99};
    public static final String[] NAMES = {"Stranger", "Acquaintance", "Friend", "Close", "Bonded", "Sworn"};
    public static final int LOVED_FULL = 5, LOVED_FULL_PER_DAY = 2, LOVED_REDUCED = 1, PLAIN = 2, HATED = -1, FIVE = 1, FIGHT = 1, FIGHT_PER_DAY = 5;

    public static long dayOf(long gameTime) { return Math.max(0L, gameTime) / 24000L; }

    public static int clamp(long t) { return (int) Math.max(0L, Math.min(MAX, t)); }

    /** The level (0..5) of a trust number. */
    public static int level(int trust) {
        int l = 0;
        for (int i = 0; i < LEVELS; i++) if (trust >= AT[i]) l = i;
        return l;
    }

    public static int giftTrust(boolean loved, boolean hated, boolean food, int lovedToday) {
        if (hated) return HATED;
        if (loved) return lovedToday < LOVED_FULL_PER_DAY ? LOVED_FULL : LOVED_REDUCED;
        return food ? PLAIN : 0;
    }

    /** Trust one more foe finished beside the owner earns today: 0 once the day's cap is used. */
    public static int fightGain(int gainedToday) { return gainedToday < FIGHT_PER_DAY ? FIGHT : 0; }

    /** One skill a follower gifts at a level. */
    public record Gift(int level, String skillId) { }

    /** What each card gifts (append-only; a card with no entry gifts nothing yet). Wavecaller Adept (SR): its extra at Close, its unique at Bonded. */
    public static List<Gift> gifts(String cardId) {
        return switch (cardId) {
            case "tidecaller" -> List.of(new Gift(3, "anime_multiverse:pearl_ward"), new Gift(4, "anime_multiverse:tidecallers_dominion"));
            default -> kitGifts(cardId);                                  // follower kits (docs/gacha/follower_kits.md): extra at Close, unique (+ second extra) at Bonded, ultimate at Sworn
        };
    }

    private static List<Gift> kitGifts(String cardId) {
        return com.newuniverse.nusmp.skill.kit.KitCatalog.gifts(cardId).stream().map(g -> new Gift(g.level(), "anime_multiverse:" + g.skillId())).toList();
    }

    /** The gifts a trust number has reached. */
    public static List<Gift> due(String cardId, int trust) {
        int l = level(trust);
        return gifts(cardId).stream().filter(g -> g.level() <= l).toList();
    }

    private static final Set<String> HATED_ALL = Set.of("minecraft:rotten_flesh", "minecraft:spider_eye", "minecraft:poisonous_potato");

    /** Loved items: everyone likes a golden apple; the Adept also the sea's treasures. */
    public static boolean loved(String cardId, String itemId) {
        if (itemId.equals("minecraft:golden_apple")) return true;
        if (com.newuniverse.nusmp.skill.kit.KitCatalog.loves(cardId, itemId)) return true;                 // each kit card names its own loved items
        return cardId.equals("tidecaller") && Set.of("minecraft:heart_of_the_sea", "minecraft:nautilus_shell", "minecraft:prismarine_crystals", "minecraft:pearlescent_froglight").contains(itemId);
    }

    public static boolean hated(String cardId, String itemId) { return HATED_ALL.contains(itemId); }
}
