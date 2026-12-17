package com.newuniverse.nusmp.gacha;

/**
 * Why (6.51.0, owner): the Gacha's item pool was every item of the game, so a draw could hand out Jin's Devil Contract, Spirit Orbs, skills or Grimoires. The pool is now: base Minecraft, base Tensura and the
 * mod's own items, MOSTLY relics, with Hero weapons (the "seals") and Beast Wills as extreme rares and the passive Beast cores as rares. Pure text and numbers, no game class, so it is unit-tested.
 * Worst case cost: one list pick per draw (the lists are built once, on the first draw), no world scan, no packet beyond the existing reveal.
 */
public final class GachaPoolRules {
    private GachaPoolRules() {}

    /** Share of the picks (per cent) that come from the relic list when the bucket has relics: "mostly relics". */
    public static final int RELIC_PCT = 70;
    /** In the top bucket (SSR and above): parts in 10000 of a top-bucket draw that are a Hero weapon / gem (3 per cent: about 0.3 per cent of all draws, on par with an SUR card) and a Beast Will (10 in 10000: about 0.01 per cent of all draws). */
    public static final int HERO_PARTS = 300, WILL_PARTS = 10;
    /** Per cent of a draw (rare buckets and up) that is a passive Beast core (Crude Mana Pebble, Relic-Scrap Core, ...). */
    public static final int CORE_PCT = 6;

    /** True for an item the Gacha must never give: contracts, orbs, skills, Grimoires and everything Djinn (Magi); the Hero weapons and the custom weapons are listed apart. */
    public static boolean excluded(String namespace, String path) {
        if (!namespace.equals("minecraft") && !namespace.equals("tensura") && !namespace.equals("anime_multiverse")) return true;
        for (String bad : new String[]{"devil_contract", "spirit_orb", "grimoire", "skill_book", "skill_scroll", "skill", "djinn", "command_block", "debug", "structure_", "test_", "spawn_egg"})
            if (path.contains(bad)) return true;
        if (path.endsWith("_key") || path.contains("_key_") || path.equals("magic_key")) return true;   // 6.77.0 (owner): keys a magic makes for its caster (Key Magic) and access keys are never rolled
        return path.equals("barrier") || path.equals("bedrock") || path.equals("jigsaw") || path.equals("light") || path.equals("spawner") || path.equals("end_portal_frame") || path.equals("air");
    }

    /** Relic grade ordinal (NORMAL 0 .. AKASHIC 7) to the draw bucket: 0 common, 1 uncommon, 2 rare, 3 epic and above. */
    public static int bucketOfGrade(int gradeOrdinal) { return gradeOrdinal <= 1 ? 0 : gradeOrdinal == 2 ? 1 : gradeOrdinal == 3 ? 2 : 3; }

    /** Draw bucket of a rarity ordinal (E=0 .. EX=8): 0 for E and N, then R, SR, and 3 for SSR and above. */
    public static int bucketOfRarity(int rarityOrdinal) {
        return rarityOrdinal <= GachaRules.Rarity.N.ordinal() ? 0 : rarityOrdinal == GachaRules.Rarity.R.ordinal() ? 1 : rarityOrdinal == GachaRules.Rarity.SR.ordinal() ? 2 : 3;
    }

    /** What a draw is. {@code roll} is a uniform 0..9999; the lists may be empty (then the next kind answers). */
    public enum Kind { HERO, WILL, CORE, RELIC, OTHER }

    public static Kind kind(int bucket, int roll, boolean hasHero, boolean hasWill, boolean hasCore, boolean hasRelic) {
        int r = Math.floorMod(roll, 10000);
        if (bucket >= 3 && hasHero && r < HERO_PARTS) return Kind.HERO;
        if (bucket >= 3 && hasWill && r >= 9000 && r < 9000 + WILL_PARTS) return Kind.WILL;
        if (bucket >= 1 && hasCore && r >= 5000 && r < 5000 + CORE_PCT * 100) return Kind.CORE;
        if (hasRelic && Math.floorMod(roll / 7, 100) < RELIC_PCT) return Kind.RELIC;
        return Kind.OTHER;
    }
}
