package com.newuniverse.nusmp.skill.avatarpath;

import net.neoforged.neoforge.common.ModConfigSpec;

/** SERVER settings of Creator of Avatars ({@code anime_multiverse/avatars-server.toml}): gameplay, so the server owner decides. */
public final class AvatarPathConfig {
    private AvatarPathConfig() {}

    public static final ModConfigSpec SPEC;
    private static final ModConfigSpec.BooleanValue PATH, FAST_TEST;
    private static final ModConfigSpec.IntValue MAX_SLOTS, AWAKE, FOCUS_RANGE, LOSS_DAYS, PROJECT_SECONDS, CLOUD_SLOTS;
    private static final ModConfigSpec.DoubleValue POWER;
    private static final ModConfigSpec.BooleanValue PERSONA_CHAT, PICK_ANY, NOVEL, LEND_ALL, JOBS, PAINTED, FREE, KIT, SKILLS, UNIQUES, BIRTH_TRAIT, QUESTS, PORTAL;
    private static final ModConfigSpec.IntValue DISTANCE, FAR_AWAKE, UNIQUE_LIMIT, FREE_AFTER, EXPLORERS, ROAM, GRUDGE_MINUTES, BUILD_SPEED, PEN;
    private static final ModConfigSpec.DoubleValue BIRTH_UNIQUE, EVOLVE_UNIQUE, GRUDGE_CHANCE;
    private static final ModConfigSpec.BooleanValue LIFE, NEEDS, WORLD_WORK, NETHER, GRUDGE, ARTS, SKILL_GUARD, HOMESTEADS, BASES;
    private static final ModConfigSpec.ConfigValue<java.util.List<? extends Number>> WEAPON_PRICES;
    private static final ModConfigSpec.ConfigValue<java.util.List<? extends Long>> LADDER;
    private static final ModConfigSpec.ConfigValue<java.util.List<? extends String>> SHARED, TRAITS;

    private static java.util.List<String> tensura(String... ids) { return java.util.Arrays.stream(ids).map(s -> "tensura:" + s).toList(); }

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        b.push("avatars");
        PATH = b.comment("Creator of Avatars (one mind, many real bodies). false = the skill does nothing; stored avatars are kept.").define("avatarsPath", true);
        MAX_SLOTS = b.comment("Most avatars one player may own. 0 = as the skill's own rules say.").defineInRange("avatarMaxSlots", 0, 0, 64);
        AWAKE = b.comment("Most avatars of one player that may be out in the world at once; the others wait, stored.").defineInRange("avatarAwake", AvatarRules.awake(false), 1, 12);
        FOCUS_RANGE = b.comment("How far (blocks) an avatar may be from your real body for you to focus on it. It cannot be further than the server sends entities.").defineInRange("avatarFocusRange", 48, 16, 64);
        FAST_TEST = b.comment("Test numbers for admins: at least 2 places, a destroyed avatar's place opens after 60 seconds.").define("avatarFastTest", false);
        LADDER = b.comment("Karma price of the nine ladder steps, in order: carry, mind hub, second, third, persona, customize, projection, cloud, trait choice.")
                .defineList("avatarLadder", java.util.Arrays.stream(AvatarRules.Unlock.values()).map(u -> u.price).toList(), () -> 0L, o -> o instanceof Number);
        LOSS_DAYS = b.comment("Real days before a destroyed avatar's place opens again.").defineInRange("avatarLossDays", 7, 0, 365);
        PROJECT_SECONDS = b.comment("Seconds a Projection lasts; full mastery adds up to 600 more.").defineInRange("avatarProjectSeconds", 600, 10, 3600);
        CLOUD_SLOTS = b.comment("Item slots of the Avatar Cloud.").defineInRange("avatarCloudSlots", AvatarRules.cloudSlots(true, false), 1, 27);
        POWER = b.comment("Multiplies all damage dealt by avatars.").defineInRange("avatarPower", 1.0, 0.0, 5.0);
        PERSONA_CHAT = b.comment("Avatars with a persona say short lines to their maker.").define("avatarPersonaChat", true);
        PICK_ANY = b.comment("You may also pick any Common, Extra or Resistance skill you have for an avatar. false = only the list below.").define("avatarPickCommonExtra", true);
        NOVEL = b.comment("Powers from the later novel: Convergence (God of Avatars).").define("avatarConvergence", true);
        LEND_ALL = b.comment("Possession and Projection lend you every skill of the avatar you do not have (race, essence, traits, lent). false = its traits only, as before.").define("avatarLendAll", true);
        JOBS = b.comment("Avatars may be ordered to train and to work the fields. false = those two orders only guard.").define("avatarJobs", true);
        PAINTED = b.comment("Avatars of painted races wear that race's body; false = every avatar wears your own skin, as before.").define("avatarPaintedBodies", true);
        SHARED = b.comment("Skills of yours that your avatars also get.").defineListAllowEmpty("avatarSharedSkills", tensura(
                "physical_attack_resistance", "pain_resistance", "poison_resistance", "paralysis_resistance", "cold_resistance", "heat_resistance",
                "spiritual_attack_resistance", "magic_resistance", "abnormal_condition_resistance", "magic_sense", "sense_heat_source", "sense_soundwave", "danger_sense"), () -> "tensura:magic_sense", o -> o instanceof String);
        TRAITS = b.comment("Personal traits a new avatar may be born with (from the 500,000 step; three to choose from at 1,100,000).").defineListAllowEmpty("avatarTraits", tensura(
                "self_regeneration", "strength", "steel_strength", "strengthen_body", "thought_acceleration", "water_breathing", "eye_of_truth", "farsight", "sense_heat_source", "cold_resistance", "coercion"), () -> "tensura:strength", o -> o instanceof String);
        FREE = b.comment("Race, looks and any starting race of other mods are free to choose from the first avatar. false = the old rules: the Customize step, existence points and a medium first.").define("avatarFreeCustomize", true);
        DISTANCE = b.comment("A new avatar wakes up about this many blocks away from you. 0 = beside you.").defineInRange("avatarBirthBlocksAway", 0, 0, 10_000);
        FAR_AWAKE = b.comment("Most far-away avatars on the whole server that keep the chunks around them awake (5 x 5 for one that lives on its own, 3 x 3 for the others and whenever the server is busy) while their maker is online. 0 = they sleep when nobody is near.").defineInRange("avatarFarAwake", 16, 0, 64);
        KIT = b.comment("New avatars are born with a weapon and some food.").define("avatarStarterGear", true);
        SKILLS = b.comment("Avatars use their race's, trait and lent skills in fights and keep helpful passives on. false = weapon and signature strike only.").define("avatarUseSkills", true);
        UNIQUES = b.comment("You may lend your Unique Skills to avatars.").define("avatarPickUnique", true);
        UNIQUE_LIMIT = b.comment("Most Unique Skills one avatar may have, born with or lent.").defineInRange("avatarUniqueLimit", 2, 0, 8);
        BIRTH_TRAIT = b.comment("Every avatar is born with a random trait. false = only from the 500,000 step on, as before.").define("avatarBirthTraits", true);
        BIRTH_UNIQUE = b.comment("Chance that an avatar is born with a random Unique Skill (from Tensura's own reincarnation list).").defineInRange("avatarBirthUniqueChance", 0.25, 0, 1);
        EVOLVE_UNIQUE = b.comment("Chance that an avatar wins a random Unique Skill when it evolves.").defineInRange("avatarEvolveUniqueChance", 0.5, 0, 1);
        QUESTS = b.comment("Avatars ask to see places; the quest completes by itself when they are there.").define("avatarQuests", true);
        PORTAL = b.comment("Avatars ordered to follow you go through portals with you.").define("avatarFollowPortals", true);
        LIFE = b.comment("Avatars live on their own when told to, or when left alone: they gather, build a home, mine, craft, farm, fish, cook, brew, enchant and explore. false = they only keep their orders, as before.").define("avatarLife", true);
        FREE_AFTER = b.comment("Minutes an avatar on Follow or Guard waits, with its maker in the world but not near, before it starts living on its own.").defineInRange("avatarFreeAfterMinutes", 5, 1, 1440);
        NEEDS = b.comment("Avatars grow hungry, tired, bored and lonely and see to it themselves.").define("avatarNeeds", true);
        WORLD_WORK = b.comment("Avatars may dig and place blocks. They also need the mobGriefing rule and their maker's right to build there.").define("avatarWorldWork", true);
        HOMESTEADS = b.comment("Avatars that settle build a whole homestead (house, two fields, pen, store shed, fence and lamps on 21 x 18 blocks) where there is room. false = only the small houses, as before.").define("avatarHomesteads", true);
        BASES = b.comment("You may ask an avatar that is with you to build you a base.").define("avatarBases", true);
        BUILD_SPEED = b.comment("Blocks of a homestead or base an avatar lays at most every half second. All avatars together never change more than 8 blocks per server tick.").defineInRange("avatarBuildSpeed", 3, 1, 8);
        PEN = b.comment("Most animals an avatar leads into the pen of its homestead. It breeds none. 0 = none.").defineInRange("avatarPenAnimals", 4, 0, 12);
        NETHER = b.comment("Avatars may build a portal at home and travel to the Nether.").define("avatarNether", true);
        EXPLORERS = b.comment("Most avatars on the whole server that may be exploring at once (new land is what costs a server most).").defineInRange("avatarExplorers", 3, 0, 32);
        ROAM = b.comment("How far from home an exploring avatar goes, in blocks.").defineInRange("avatarRoam", 500, 64, 5000);
        GRUDGE = b.comment("An avatar that held something against its maker from birth, and is then left alone far too long, may hunt them.").define("avatarGrudge", true);
        GRUDGE_CHANCE = b.comment("Chance that a new avatar holds something against its maker (its personality raises or lowers it).").defineInRange("avatarGrudgeChance", 0.2, 0, 1);
        GRUDGE_MINUTES = b.comment("Minutes such an avatar must have been left alone, with its maker in the world, before it turns on them.").defineInRange("avatarGrudgeMinutes", 120, 1, 100_000);
        ARTS = b.comment("Avatars know battlewills, and some can summon.").define("avatarArts", true);
        SKILL_GUARD = b.comment("Nobody can copy, steal or devour the skills of an avatar.").define("avatarSkillGuard", true);
        WEAPON_PRICES = b.comment("Magicule price of a weapon by quality: plain, fine, master, legendary.").defineList("avatarWeaponPrices", java.util.List.of(0, 5_000, 50_000, 500_000), () -> 0, o -> o instanceof Number n && n.longValue() >= 0);
        b.pop();
        SPEC = b.build();
    }

    private static <T> T get(ModConfigSpec.ConfigValue<T> v) {
        try { return v.get(); } catch (IllegalStateException notLoaded) { return v.getDefault(); }
    }

    public static boolean enabled() { return get(PATH); }
    public static int maxSlots() { return get(MAX_SLOTS); }
    public static int awake() { return get(AWAKE); }
    public static int focusRange() { return get(FOCUS_RANGE); }
    public static boolean fastTest() { return get(FAST_TEST); }
    public static int projectSeconds() { return get(PROJECT_SECONDS); }
    public static int cloudSlots() { return get(CLOUD_SLOTS); }
    public static double power() { return get(POWER); }
    public static boolean painted() { return get(PAINTED); }
    public static boolean novel() { return get(NOVEL); }
    public static boolean lendAll() { return get(LEND_ALL); }
    public static boolean jobs() { return get(JOBS); }
    public static int awake(boolean god) { return god ? awake() * 2 : awake(); }
    public static int cloudSlots(boolean god) { return god ? AvatarRules.cloudSlots(true, true) : cloudSlots(); }
    public static boolean free() { return get(FREE); }
    public static int spawnDistance() { return get(DISTANCE); }
    public static int farAwake() { return get(FAR_AWAKE); }
    public static boolean kit() { return get(KIT); }
    public static boolean useSkills() { return get(SKILLS); }
    public static boolean pickUnique() { return get(UNIQUES); }
    public static int uniqueLimit() { return get(UNIQUE_LIMIT); }
    public static boolean birthTraits() { return get(BIRTH_TRAIT); }
    public static double birthUnique() { return get(BIRTH_UNIQUE); }
    public static double evolveUnique() { return get(EVOLVE_UNIQUE); }
    public static boolean quests() { return get(QUESTS); }
    public static boolean followPortals() { return get(PORTAL); }
    public static boolean pickAny() { return get(PICK_ANY); }
    public static boolean personaChat() { return get(PERSONA_CHAT); }
    public static java.util.List<? extends String> shared() { return get(SHARED); }
    public static java.util.List<? extends String> traits() { return get(TRAITS); }

    public static boolean life() { return get(LIFE); }
    public static int freeAfterMinutes() { return get(FREE_AFTER); }
    public static boolean needs() { return get(NEEDS); }
    public static boolean worldWork() { return get(WORLD_WORK); }
    public static boolean homesteads() { return get(HOMESTEADS); }
    public static boolean bases() { return get(BASES); }
    public static int buildSpeed() { return get(BUILD_SPEED); }
    public static int penAnimals() { return get(PEN); }
    public static boolean nether() { return get(NETHER); }
    public static int explorers() { return get(EXPLORERS); }
    public static int roam() { return get(ROAM); }
    public static boolean grudge() { return get(GRUDGE); }
    public static double grudgeChance() { return get(GRUDGE_CHANCE); }
    public static int grudgeMinutes() { return get(GRUDGE_MINUTES); }
    public static boolean arts() { return get(ARTS); }
    public static boolean skillGuard() { return get(SKILL_GUARD); }

    /** Magicule price of a weapon choice, by its quality. */
    public static double weaponPrice(int weapon) {
        java.util.List<? extends Number> l = get(WEAPON_PRICES);
        int tier = AvatarLooks.weaponTier(weapon);
        return tier < l.size() ? l.get(tier).doubleValue() : 0;
    }

    public static long price(AvatarRules.Unlock u) {
        java.util.List<? extends Number> l = get(LADDER);
        return u.ordinal() < l.size() ? ((Number) l.get(u.ordinal())).longValue() : u.price;
    }

    /** Milliseconds a destroyed avatar's place stays closed. */
    public static long lossMillis(boolean god) { return fastTest() ? 60_000L : (god ? Math.min(2, get(LOSS_DAYS)) : get(LOSS_DAYS)) * 86_400_000L; }
}
