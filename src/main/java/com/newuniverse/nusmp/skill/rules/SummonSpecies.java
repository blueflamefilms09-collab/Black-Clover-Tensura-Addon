package com.newuniverse.nusmp.skill.rules;

import com.newuniverse.nusmp.skill.rules.SummonRules.Card;

/**
 * Why: the Summoner's creatures (docs/summoner_creatures.md) are the Hell Mode summons Allen calls, not vanilla stand-ins. Which one a card calls, how big, how fast, how strong
 * and what its blow does are pure numbers, so they live here and are unit-tested. Append-only: the index is saved in the creature, so an entry is never moved or removed.
 * The power factor is the "very overpowered" part: the Unique's creature is Soldier-grade, the mastered Unique stronger, the Ultimate's twice the Unique's.
 */
public enum SummonSpecies {
    HAYATE("hayate", 1.00, 1.00, 0.36, false, 0.9f, 1.30f, Blow.NONE),
    CERORIN("cerorin", 1.60, 1.40, 0.34, false, 1.2f, 1.50f, Blow.BITE),
    ROCANEL("rocanel", 1.50, 1.00, 0.24, false, 0.8f, 1.80f, Blow.KNOCK),
    MIRA("mira", 2.40, 1.50, 0.22, false, 1.0f, 2.20f, Blow.KNOCK),
    HATCH("hatch", 0.60, 0.80, 0.30, true, 0.7f, 1.70f, Blow.POISON),
    TSUBAME("tsubame", 0.40, 0.60, 0.32, true, 0.6f, 0.60f, Blow.NONE),
    SOLARIN("solarin", 0.80, 0.30, 0.22, false, 0.7f, 1.10f, Blow.NONE),
    GENBU("genbu", 3.00, 0.80, 0.20, false, 1.4f, 1.00f, Blow.KNOCK),
    ELLIE("ellie", 0.70, 1.10, 0.28, true, 0.6f, 1.00f, Blow.WEAKEN),
    OKIYOSAN("okiyosan", 0.90, 1.30, 0.28, true, 0.6f, 1.00f, Blow.WEAKEN),
    DRADRA("dradra", 2.20, 1.80, 0.30, true, 1.6f, 1.90f, Blow.FIRE),
    MERUS("merus", 1.80, 1.60, 0.30, true, 0.7f, 1.80f, Blow.SLOW),
    // 6.76.0: the 43 followers with a finished model from the pack (appended: the number of a species is saved in the creature)
    AGEHA("ageha", 1.40, 1.10, 0.30, true, 0.9f, 0.6f, Blow.SLOW),
    ALIPON("alipon", 2.30, 1.70, 0.26, false, 0.7f, 0.5f, Blow.POISON),
    ASHKAR("ashkar", 2.90, 2.10, 0.26, false, 0.7f, 2.0f, Blow.KNOCK),
    ASTREL("astrel", 2.90, 2.10, 0.30, true, 1.6f, 1.6f, Blow.WEAKEN),
    CINDER_SERAPH("cinder_seraph", 2.90, 2.10, 0.30, true, 0.8f, 2.2f, Blow.FIRE),
    CINDERJAW("cinderjaw", 2.60, 1.90, 0.26, false, 1.2f, 0.9f, Blow.FIRE),
    FENRATH("fenrath", 2.60, 1.90, 0.26, false, 1.0f, 1.4f, Blow.BITE),
    FINNY("finny", 2.00, 1.50, 0.26, false, 1.2f, 0.7f, Blow.BITE),
    FOLIO("folio", 2.30, 1.70, 0.26, false, 0.5f, 1.0f, Blow.NONE),
    GENROCHI("genrochi", 2.60, 1.90, 0.26, false, 1.4f, 1.1f, Blow.NONE),
    GILDMANTLE("gildmantle", 2.90, 2.10, 0.26, false, 1.6f, 1.3f, Blow.NONE),
    GRIFF("griff", 2.30, 1.70, 0.30, true, 1.2f, 1.6f, Blow.NONE),
    GURAHAN("gurahan", 2.90, 2.10, 0.26, false, 1.2f, 3.0f, Blow.FIRE),
    HAWK("hawk", 1.40, 1.10, 0.30, true, 0.6f, 0.6f, Blow.NONE),
    IGNIVAEL("ignivael", 2.90, 2.10, 0.30, true, 1.8f, 1.8f, Blow.FIRE),
    KABUKO("kabuko", 0.50, 0.50, 0.26, false, 0.5f, 0.8f, Blow.NONE),
    KIRIHA("kiriha", 2.90, 2.10, 0.30, true, 1.2f, 1.2f, Blow.SLOW),
    LILIEN("lilien", 2.60, 1.90, 0.26, false, 0.6f, 1.2f, Blow.WEAKEN),
    LUVANKA("luvanka", 2.90, 2.10, 0.26, false, 1.5f, 2.2f, Blow.KNOCK),
    MACRIS("macris", 2.90, 2.10, 0.30, true, 2.2f, 1.6f, Blow.SLOW),
    MAGRA("magra", 2.90, 2.10, 0.26, false, 1.8f, 2.0f, Blow.FIRE),
    MAPO("mapo", 2.00, 1.50, 0.26, false, 0.5f, 0.9f, Blow.NONE),
    MERUS_S("merus_s", 2.90, 2.10, 0.30, true, 0.8f, 2.3f, Blow.NONE),
    MIRACANEL("miracanel", 2.60, 1.90, 0.26, false, 1.1f, 2.2f, Blow.NONE),
    NETTLE("nettle", 2.30, 1.70, 0.26, false, 0.7f, 0.7f, Blow.NONE),
    ONUBA("onuba", 2.90, 2.10, 0.26, false, 1.4f, 2.4f, Blow.KNOCK),
    OROCHI("orochi", 2.60, 1.90, 0.26, false, 1.8f, 1.8f, Blow.POISON),
    PECTAN("pectan", 2.90, 2.10, 0.26, false, 1.4f, 1.6f, Blow.NONE),
    QUATRO("quatro", 2.90, 2.10, 0.30, true, 0.9f, 1.0f, Blow.NONE),
    RION("rion", 2.90, 2.10, 0.26, false, 1.2f, 3.4f, Blow.KNOCK),
    ROOK("rook", 2.60, 1.90, 0.26, false, 1.0f, 2.0f, Blow.KNOCK),
    SKARN("skarn", 2.90, 2.10, 0.26, false, 1.2f, 2.2f, Blow.KNOCK),
    SOLENNE("solenne", 2.90, 2.10, 0.30, true, 0.8f, 2.2f, Blow.NONE),
    SOLWING("solwing", 2.90, 2.10, 0.30, true, 1.4f, 1.3f, Blow.FIRE),
    SPIDEY("spidey", 1.70, 1.30, 0.26, false, 0.9f, 0.6f, Blow.SLOW),
    TACOS("tacos", 2.60, 1.90, 0.26, false, 1.0f, 0.9f, Blow.NONE),
    TIDEBELL("tidebell", 2.60, 1.90, 0.30, true, 0.9f, 1.0f, Blow.NONE),
    TWINFANG("twinfang", 2.60, 1.90, 0.26, false, 1.0f, 1.2f, Blow.BITE),
    UWABAMI("uwabami", 1.70, 1.30, 0.26, false, 1.5f, 0.6f, Blow.SLOW),
    VAELITH("vaelith", 2.90, 2.10, 0.30, true, 1.6f, 1.6f, Blow.SLOW),
    VESPERGRIFF("vespergriff", 2.60, 1.90, 0.30, true, 1.4f, 1.6f, Blow.NONE),
    VEYRA("veyra", 2.60, 1.90, 0.26, false, 0.6f, 1.9f, Blow.WEAKEN),
    ZEPHYRINE("zephyrine", 2.60, 1.90, 0.30, true, 0.9f, 0.9f, Blow.NONE),
    // the 48 creatures of the owner's turnaround sheets (models built by tools/creature_voxel/build_models.py); stats by rank, no special moves yet
    AMAEBI("amaebi", 0.40, 0.50, 0.24, false, 0.94f, 0.62f, Blow.SLOW),
    APPO("appo", 1.02, 0.90, 0.22, false, 1.00f, 1.00f, Blow.NONE),
    ARMOR_C("armor_c", 1.96, 1.50, 0.28, false, 1.71f, 2.00f, Blow.NONE),
    BACON("bacon", 1.96, 1.50, 0.30, false, 2.40f, 2.00f, Blow.BITE),
    BELLY("belly", 1.65, 1.30, 0.24, false, 2.27f, 1.62f, Blow.SLOW),
    BRON("bron", 1.65, 1.30, 0.22, false, 1.16f, 1.62f, Blow.KNOCK),
    CHAPPY("chappy", 0.71, 0.70, 0.30, false, 0.64f, 0.75f, Blow.NONE),
    DEKU_DOLL("deku_doll", 0.71, 0.70, 0.28, false, 0.48f, 0.75f, Blow.WEAKEN),
    DENKA("denka", 0.40, 0.50, 0.30, false, 0.58f, 0.62f, Blow.NONE),
    DOGU("dogu", 1.34, 1.10, 0.28, false, 1.04f, 1.25f, Blow.WEAKEN),
    DRAGON_H("dragon_h", 0.40, 0.50, 0.26, false, 0.54f, 0.62f, Blow.FIRE),
    FRAN("fran", 1.96, 1.50, 0.30, false, 1.57f, 2.00f, Blow.NONE),
    GAISEI("gaisei", 2.59, 1.90, 0.28, false, 3.00f, 3.12f, Blow.NONE),
    HAGUN("hagun", 1.96, 1.50, 0.26, false, 1.29f, 2.00f, Blow.NONE),
    HAORI("haori", 2.27, 1.70, 0.26, false, 2.86f, 2.50f, Blow.NONE),
    HOPPER("hopper", 0.71, 0.70, 0.30, false, 0.82f, 0.75f, Blow.NONE),
    HORO("horo", 1.65, 1.30, 0.30, false, 1.35f, 1.62f, Blow.NONE),
    JACK("jack", 1.02, 0.90, 0.28, false, 0.79f, 1.00f, Blow.WEAKEN),
    KABAYAKI("kabayaki", 1.02, 0.90, 0.24, false, 1.50f, 1.00f, Blow.SLOW),
    KANAHEBI("kanahebi", 0.71, 0.70, 0.26, false, 1.27f, 0.75f, Blow.FIRE),
    KANIKAMA("kanikama", 0.71, 0.70, 0.24, false, 1.05f, 0.75f, Blow.SLOW),
    KINTON("kinton", 0.71, 0.70, 0.22, false, 0.69f, 0.75f, Blow.NONE),
    KODON("kodon", 1.96, 1.50, 0.26, false, 2.29f, 2.00f, Blow.FIRE),
    KOKKO("kokko", 0.40, 0.50, 0.30, false, 0.49f, 0.62f, Blow.NONE),
    MAMETARO("mametaro", 1.34, 1.10, 0.22, false, 1.25f, 1.25f, Blow.NONE),
    MARIA("maria", 1.96, 1.50, 0.28, false, 1.14f, 2.00f, Blow.WEAKEN),
    MARUSU("marusu", 0.40, 0.50, 0.22, false, 0.57f, 0.62f, Blow.KNOCK),
    MATSUHIME("matsuhime", 1.65, 1.30, 0.28, false, 1.04f, 1.62f, Blow.WEAKEN),
    MELON("melon", 1.02, 0.90, 0.26, false, 1.17f, 1.00f, Blow.FIRE),
    MOLEY("moley", 0.71, 0.70, 0.30, false, 0.90f, 0.75f, Blow.BITE),
    MOUSEY("mousey", 0.40, 0.50, 0.30, false, 0.62f, 0.62f, Blow.BITE),
    NEBA("neba", 1.02, 0.90, 0.22, false, 1.40f, 1.00f, Blow.KNOCK),
    OBAHIKO("obahiko", 0.40, 0.50, 0.28, false, 0.54f, 0.62f, Blow.WEAKEN),
    PEACHY("peachy", 2.27, 1.70, 0.22, false, 2.50f, 2.50f, Blow.NONE),
    PION("pion", 1.96, 1.50, 0.30, false, 2.40f, 2.00f, Blow.NONE),
    POCHI("pochi", 1.02, 0.90, 0.30, false, 0.93f, 1.00f, Blow.BITE),
    POPPO("poppo", 1.02, 0.90, 0.30, false, 0.93f, 1.00f, Blow.NONE),
    RING_D("ring_d", 1.65, 1.30, 0.28, false, 1.97f, 1.62f, Blow.NONE),
    SANDO("sando", 0.71, 0.70, 0.22, false, 0.75f, 0.75f, Blow.KNOCK),
    SHRIMP_E("shrimp_e", 1.34, 1.10, 0.24, false, 1.15f, 1.25f, Blow.SLOW),
    STEELY("steely", 1.96, 1.50, 0.22, false, 1.43f, 2.00f, Blow.KNOCK),
    SUCKER("sucker", 1.02, 0.90, 0.30, false, 1.17f, 1.00f, Blow.NONE),
    TAMA("tama", 1.34, 1.10, 0.30, false, 1.43f, 1.25f, Blow.BITE),
    TATER("tater", 1.65, 1.30, 0.22, false, 1.97f, 1.62f, Blow.NONE),
    TEDDY("teddy", 1.65, 1.30, 0.30, false, 1.62f, 1.62f, Blow.BITE),
    UPA("upa", 1.34, 1.10, 0.26, false, 2.97f, 1.25f, Blow.FIRE),
    WALLY("wally", 1.34, 1.10, 0.22, false, 1.56f, 1.25f, Blow.KNOCK),
    WEAPON_B("weapon_b", 2.27, 1.70, 0.28, false, 2.86f, 2.50f, Blow.NONE);

    /** What a blow of the creature adds to its damage: nothing, a bite (bleeding-style weakness-free extra), poison, burning, slowness, weakness, a knock-back. */
    public enum Blow { NONE, BITE, POISON, FIRE, SLOW, WEAKEN, KNOCK }

    public final String id;
    public final double hpMul, dmgMul, speed;
    public final boolean flying;
    public final float width, height;
    public final Blow blow;

    SummonSpecies(String id, double hp, double dmg, double speed, boolean flying, float width, float height, Blow blow) {
        this.id = id;
        this.hpMul = hp;
        this.dmgMul = dmg;
        this.speed = speed;
        this.flying = flying;
        this.width = width;
        this.height = height;
        this.blow = blow;
    }

    /** The flyers the owner (and one ally) may ride: Griff's special is being ridden (pack file 2), and its fused kin Vespergriff and Solwing carry riders too. */
    public boolean rideable() { return this == GRIFF || this == VESPERGRIFF || this == SOLWING; }

    /** The species of a stored index, or null when it is out of range (a damaged save never crashes the creature). */
    public static SummonSpecies byIndex(int i) {
        SummonSpecies[] all = values();
        return i < 0 || i >= all.length ? null : all[i];
    }

    public static SummonSpecies byId(String id) {
        for (SummonSpecies s : values()) if (s.id.equals(id)) return s;
        return null;
    }

    /** The creature a card calls at a Synthesis rank: Beast and Legion are Hayate (Cerorin from rank 2), Stone is Rocanel (Mira from rank 2), Wraith is Ellie (Okiyosan from rank 1). */
    public static SummonSpecies forCard(Card card, int rank) {
        return switch (card) {
            case BEAST, LEGION -> rank >= 2 ? CERORIN : HAYATE;
            case STONE -> rank >= 2 ? MIRA : ROCANEL;
            case WRAITH -> rank >= 1 ? OKIYOSAN : ELLIE;
        };
    }

    /** Health and damage factor of the tier: 1, 1.25 (mastered Unique), 2, 2.5 (mastered Ultimate). */
    public static double power(Tier tier) {
        return switch (tier) {
            case BASE -> 1.0;
            case MASTERED -> 1.25;
            case ULTIMATE -> 2.0;
            case ULTIMATE_MASTERED -> 2.5;
        };
    }

    /** Body scale a performer takes from the tier (the Ultimate's Dragon and Angel loom). */
    public static float performerScale(Tier tier) { return tier.ultimate() ? 1.35f : 1.0f; }

    /** How long a performer (the creature a cast shows) stays, in ticks: three seconds, four for the Ultimate. Never forever. */
    public static int performerTicks(Tier tier) { return tier.ultimate() ? 80 : 60; }
}
