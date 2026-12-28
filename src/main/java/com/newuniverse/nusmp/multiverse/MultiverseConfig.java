package com.newuniverse.nusmp.multiverse;

import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.List;

/** Server config for the Multiverse systems: world/serverconfig/anime_multiverse/multiverse-server.toml */
public final class MultiverseConfig {
    public static final ModConfigSpec SPEC;

    // ceremony
    public static final ModConfigSpec.IntValue CEREMONY_MONTH;
    public static final ModConfigSpec.BooleanValue CEREMONY_REAL_DATE;
    public static final ModConfigSpec.IntValue CEREMONY_TOWER_RADIUS;
    public static final ModConfigSpec.BooleanValue EVERYONE_ELIGIBLE;
    public static final ModConfigSpec.BooleanValue LEGACY_SOUL_AUTO_ROLL;
    public static final ModConfigSpec.DoubleValue WEIGHT_COMMON, WEIGHT_UNCOMMON, WEIGHT_RARE, WEIGHT_BLACK, WEIGHT_GOD;
    public static final ModConfigSpec.ConfigValue<java.util.List<? extends String>> STARTER_MAGICS;
    // pages
    public static final ModConfigSpec.IntValue PAGE_SLOTS_FLOOR, PAGE_SLOTS_CEILING, PAGE_SLOTS_CONTRACT_BONUS, PAGE_SLOTS_CAP;
    public static final ModConfigSpec.DoubleValue PAGE_MASTERY_SCALE;
    public static final ModConfigSpec.ConfigValue<String> GATE_ZONE, GATE_SIGNATURE;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> PAGE_GATES;
    public static final ModConfigSpec.IntValue ALTAR_TRAINING_MASTERY, ALTAR_TRAINING_COOLDOWN, CHANNEL_MASTERY_TICKS;
    public static final ModConfigSpec.DoubleValue MASTERY_PER_GOLD_STAR;
    // ranks & stars
    public static final ModConfigSpec.BooleanValue AUTO_PROMOTE;
    public static final ModConfigSpec.IntValue STARS_PER_CLASS;
    /** 3.67.0: gold stars from missions (the questline advancements). */
    public static final ModConfigSpec.BooleanValue MISSION_STARS;
    public static final ModConfigSpec.IntValue MISSION_TASK, MISSION_GOAL, MISSION_CHALLENGE;
    public static final ModConfigSpec.ConfigValue<java.util.List<? extends String>> MISSION_EXCLUDE;
    /** 3.68.0: the Mission Board, conduct (black stars) and the Star Awards Festival. */
    public static final ModConfigSpec.BooleanValue BOARD_ENABLED, CONDUCT_ENABLED, AWARDS_ENABLED;
    public static final ModConfigSpec.IntValue BOARD_PER_DAY, BOARD_MINUTES, BOARD_REWARD_PERCENT, CONDUCT_VILLAGER, CONDUCT_SQUADMATE, CONDUCT_COOLDOWN, AWARDS_DAYS, AWARDS_FIRST, AWARDS_SECOND, AWARDS_THIRD;
    // squads
    public static final ModConfigSpec.ConfigValue<String> SQUAD_MIN_RANK_CREATE, SQUAD_MIN_RANK_JOIN;
    public static final ModConfigSpec.IntValue SQUAD_MAX_SIZE;
    public static final ModConfigSpec.BooleanValue SQUAD_CAPTAIN_PROMOTES_VICE, SQUAD_GOLD_FEEDS_SCORE, SQUAD_BLACK_REDUCES_SCORE, SQUAD_OFFLINE_COUNT;
    // spirit lord
    public static final ModConfigSpec.BooleanValue GRIMOIRE_GUARD, RESET_SCROLL_GUARD, RESET_SOUL_ONLY;
    public static final ModConfigSpec.DoubleValue SPIRIT_PHYSICAL_REDUCTION;
    public static final ModConfigSpec.BooleanValue SPIRIT_FALL_IMMUNE;
    public static final ModConfigSpec.BooleanValue LETHAL_EXHAUSTION, CHOOSE_MAGIC, WIZARD_MODE, SUMMONS_NEED_BOTH, ALL_MAGICS, LONG_QUESTIONNAIRE;
    /** 5.41.0: the Wizard King rework (a tamed EP boost and a small buff). */
    public static final ModConfigSpec.BooleanValue WK_REWORK;
    /** 7.24.0: the social class numbers (see {@link ClassRules}). */
    public static final ModConfigSpec.BooleanValue CLASS_REWORK;
    public static final ModConfigSpec.IntValue CLASS_STRENGTH;
    /** 7.26.0: where a Grimoire Summons leads: to the great tower, to the library (as before), or to both. */
    public enum TowerMode { TOWER, LIBRARY, BOTH }
    public static final ModConfigSpec.EnumValue<TowerMode> TOWER_MODE;
    public static final ModConfigSpec.BooleanValue TOWER_UNBREAKABLE;
    public static final ModConfigSpec.IntValue TOWER_MAGES;
    public static final ModConfigSpec.ConfigValue<String> TOWER_SECRET_ITEM;
    public static final ModConfigSpec.BooleanValue TOWER_CHOICE, TOWER_FATE_GIFT, TOWER_LIGHT_GRIMOIRE, TOWER_BRIGHT_INSIDE, TOWER_ROAD_FULL, TOWER_ROAD_CHOSEN, TOWER_ROAD_FATE;
    public static final ModConfigSpec.DoubleValue WK_EP_MULT;
    public static final ModConfigSpec.IntValue SUMMONS_MIN_LEVEL, SUMMONS_MIN_MINUTES, WK_MIN_STARS, GRIMOIRE_MIN_EP, ANSWER_LIMIT_MINUTES;
    public static final ModConfigSpec.DoubleValue DUAL_ATTRIBUTE_CHANCE;
    public static final ModConfigSpec.BooleanValue FIRE_WATER_NEVER_MIX, NAMED_MIXED_SPELLS;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        b.push("ceremony");
        CEREMONY_MONTH = b.comment("Month (1-12) of the annual Grimoire Acceptance Ceremony. Default March.").defineInRange("month", 3, 1, 12);
        CEREMONY_REAL_DATE = b.comment("Run the ceremony automatically during that real-world month (otherwise only /multiverse ceremony start).")
                .define("useRealDate", true);
        CEREMONY_TOWER_RADIUS = b.comment("How close (blocks) an eligible player must be to a Grimoire Tower to be chosen.").defineInRange("towerRadius", 48, 8, 256);
        EVERYONE_ELIGIBLE = b.comment("Every player without a grimoire is eligible (otherwise only players flagged eligible by admins).").define("everyoneEligible", true);
        LEGACY_SOUL_AUTO_ROLL = b.comment("Old behaviour: roll a grimoire automatically when a soul type is assigned (kept, off by default).").define("legacySoulAutoRoll", false);
        WEIGHT_COMMON = b.comment("Cover rarity weights when a grimoire chooses you. Common: Three-Leaf / basic suit covers.").defineInRange("weightCommon", 80.0, 0, 1000);
        WEIGHT_UNCOMMON = b.comment("Four-Leaf / Double Spade / Two-Heart / Five-Sided Diamond.").defineInRange("weightUncommon", 16.0, 0, 1000);
        WEIGHT_RARE = b.comment("Five-Leaf (devil-inhabited).").defineInRange("weightRare", 3.5, 0, 1000);
        WEIGHT_BLACK = b.comment("Black Magic cover (black book, Anti-Magic, the devil Liebe).").defineInRange("weightBlack", 0.5, 0, 1000);
        WEIGHT_GOD = b.comment("God-Tier cover (the rarest: an ivory-and-gold book with a starter attribute).").defineInRange("weightGod", 0.1, 0, 1000);
        STARTER_MAGICS = b.comment("Attributes a grimoire can choose at the ceremony (Anti-Magic comes with the Black Magic cover or an empty soul).")
                .defineListAllowEmpty("starterMagics", java.util.List.of("FLAME", "WATER", "WIND", "EARTH"), () -> "FLAME", o -> o instanceof String);
        b.pop();

        b.push("pages");
        PAGE_SLOTS_FLOOR = b.defineInRange("slotsFloor", 6, 1, 64);
        PAGE_SLOTS_CEILING = b.comment("Slots grow from the floor to this ceiling with mastery (15 since the '15 spells for every grimoire' release; a grimoire that can show more pages than this always gets at least that many).").defineInRange("slotsCeiling", 15, 1, 64);
        PAGE_SLOTS_CONTRACT_BONUS = b.comment("Extra slots with a spirit or devil contract.").defineInRange("slotsContractBonus", 4, 0, 64);
        PAGE_SLOTS_CAP = b.defineInRange("slotsCap", 19, 1, 64);
        PAGE_MASTERY_SCALE = b.comment("A page's mastery cost: the larger of its place in the book (k/n) and its spell cost (cost% / 35), times this.").defineInRange("masteryScale", 1.0, 0.05, 2.0);
        GATE_ZONE = b.comment("Minimum Magic Knight rank for zone pages (rank or rank:class, e.g. INTERMEDIATE:5).").define("gateZone", "INTERMEDIATE:5");
        GATE_SIGNATURE = b.comment("Minimum rank for signature (ultimate) pages.").define("gateSignature", "SENIOR:5");
        PAGE_GATES = b.comment("Per-page overrides: book_id:page_id=RANK[:class][;RACE|RACE]. Example: book_time:chrono_anastasis=GRAND")
                .defineListAllowEmpty("pageGates", List.of("book_time:chrono_anastasis=SENIOR:3", "book_fire:leo_rugiens=SENIOR:5"), () -> "", o -> o instanceof String);
        ALTAR_TRAINING_MASTERY = b.comment("Mastery points per altar training session (sneak + use your grimoire on an altar).").defineInRange("altarTrainingMastery", 4, 0, 1000);
        ALTAR_TRAINING_COOLDOWN = b.comment("Seconds between altar training sessions.").defineInRange("altarTrainingCooldown", 300, 0, 86400);
        CHANNEL_MASTERY_TICKS = b.comment("One mastery point per this many ticks of Spirit Channeling.").defineInRange("channelMasteryTicks", 100, 1, 72000);
        MASTERY_PER_GOLD_STAR = b.comment("Mastery points per gold star earned (missions).").defineInRange("masteryPerGoldStar", 2.0, 0, 1000);
        b.pop();

        b.push("ranks");
        AUTO_PROMOTE = b.comment("Promote one class per STARS_PER_CLASS net stars (Junior 5th -> ... -> Senior 1st). Grand / Wizard King are admin-only.")
                .define("autoPromote", true);
        STARS_PER_CLASS = b.defineInRange("starsPerClass", 10, 1, 10000);
        b.pop();

        b.push("missions");
        MISSION_STARS = b.comment("3.67.0: finishing a mission (any anime_multiverse: advancement shown in the advancement tree) gives gold stars, once per player per mission.").define("enabled", true);
        MISSION_TASK = b.comment("Gold stars for a mission shown as a task.").defineInRange("starsTask", 1, 0, 100);
        MISSION_GOAL = b.comment("Gold stars for a mission shown as a goal.").defineInRange("starsGoal", 2, 0, 100);
        MISSION_CHALLENGE = b.comment("Gold stars for a mission shown as a challenge.").defineInRange("starsChallenge", 5, 0, 100);
        MISSION_EXCLUDE = b.comment("Advancement paths (or folders, with a trailing slash) that give no stars, e.g. \"magic/\" or \"root\".")
                .defineListAllowEmpty("exclude", List.of("root"), () -> "", o -> o instanceof String);
        b.pop();

        b.push("board");
        BOARD_ENABLED = b.comment("3.68.0: the Magic Knight Mission Board (/multiverse mission): three offers a day, scaled to your rank; kills count by themselves; gold stars as the reward.").define("enabled", true);
        BOARD_PER_DAY = b.comment("Missions one knight can finish per day (a day is 20 real minutes).").defineInRange("perDay", 5, 1, 100);
        BOARD_MINUTES = b.comment("Real minutes a taken mission lasts.").defineInRange("minutes", 30, 1, 1440);
        BOARD_REWARD_PERCENT = b.comment("Reward scale in percent (100 = one gold star per few kills, see docs/magic_knights.md).").defineInRange("rewardPercent", 100, 0, 1000);
        b.pop();

        b.push("conduct");
        CONDUCT_ENABLED = b.comment("3.68.0: black stars for conduct unbecoming a Magic Knight.").define("enabled", true);
        CONDUCT_VILLAGER = b.comment("Black stars for killing a villager or a wandering trader.").defineInRange("villagerBlackStars", 1, 0, 100);
        CONDUCT_SQUADMATE = b.comment("Black stars for killing a member of your own squad.").defineInRange("squadmateBlackStars", 2, 0, 100);
        CONDUCT_COOLDOWN = b.comment("Seconds between two black stars of this kind for one player (stops a pile-up).").defineInRange("cooldownSeconds", 60, 0, 86400);
        b.pop();

        b.push("awards");
        AWARDS_ENABLED = b.comment("3.68.0: the Star Awards Festival: every N in-game days the standings are announced and the top three squads' online members get gold stars.").define("enabled", true);
        AWARDS_DAYS = b.comment("In-game days between two festivals (24000 ticks each).").defineInRange("days", 28, 1, 3650);
        AWARDS_FIRST = b.comment("Gold stars for each online member of the first squad.").defineInRange("first", 5, 0, 1000);
        AWARDS_SECOND = b.defineInRange("second", 3, 0, 1000);
        AWARDS_THIRD = b.defineInRange("third", 1, 0, 1000);
        b.pop();

        b.push("squads");
        SQUAD_MIN_RANK_CREATE = b.define("minRankCreate", "INTERMEDIATE:5");
        SQUAD_MIN_RANK_JOIN = b.define("minRankJoin", "JUNIOR:5");
        SQUAD_MAX_SIZE = b.defineInRange("maxSize", 10, 1, 1000);
        SQUAD_CAPTAIN_PROMOTES_VICE = b.define("captainCanPromoteVice", true);
        SQUAD_GOLD_FEEDS_SCORE = b.define("goldStarsFeedScore", true);
        SQUAD_BLACK_REDUCES_SCORE = b.define("blackStarsReduceScore", true);
        SQUAD_OFFLINE_COUNT = b.define("offlineMembersCount", true);
        b.pop();

        b.push("guard");
        GRIMOIRE_GUARD = b.comment("Grimoire skills cannot be copied, plundered, stolen or learned any other way than from the world or an admin",
                "(/multiverse grimoire give | canon, the ceremony, the Tower Wizard, an awakening). Anything else is cancelled or taken back.").define("grimoireGuard", true);
        RESET_SCROLL_GUARD = b.comment("3.42.0: Tensura's Reset Scrolls (skill reset, full reset) cannot remove any skill of this mod (namespace anime_multiverse).",
                "false = the scrolls reset them like any other skill. The admin command /tensura reset is never blocked.").define("resetScrollGuard", true);
        RESET_SOUL_ONLY = b.comment("4.67.0: only the skills tied to the soul (the grimoires and their pages, the Spirit Lord skills, the devil contract's bond and Forbidden Magic) survive a Tensura Reset Scroll, and they are switched off by it.",
                "Every other skill of this mod is reset like a Tensura skill. false = the 3.42.0 behaviour (every skill of this mod survives). Only has an effect while resetScrollGuard is true.").define("resetSoulOnly", true);
        b.pop();

        b.push("spirit_lord");
        SPIRIT_PHYSICAL_REDUCTION = b.comment("Physical damage reduction for Spirit Lords.").defineInRange("physicalReduction", 0.30, 0, 0.95);
        SPIRIT_FALL_IMMUNE = b.define("fallImmune", true);
        b.pop();
        b.push("mana");
        LETHAL_EXHAUSTION = b.comment("Mana is life force: when true, burning every last drop of mana can kill. Default false: the collapse never kills by itself.").define("lethalExhaustion", false);
        CHOOSE_MAGIC = b.comment("The Grimoire Acceptance Ceremony offers a choice of magics instead of rolling one (no magic is a bad draw: every grimoire has Mana Strike and Mana Zone).").define("chooseMagic", true);
        b.pop();
        b.push("wizard");
        WIZARD_MODE = b.comment("Grimoires are claimed from the Tower Wizard: a summons arrives when you are old and grown enough, the wizard sets a questionnaire, and your grimoire floats to you. false = the older ceremony.").define("enabled", true);
        ALL_MAGICS = b.comment("The questionnaire can give any magic attribute (Anti-Magic, Kotodama, Curse and the devil-only Demon magics aside). false = only the starterMagics of the ceremony (Fire, Water, Wind, Earth by default).").define("allMagics", true);
        LONG_QUESTIONNAIRE = b.comment("The Tower Wizard asks the long questionnaire: about 30 questions in five parts (Nature, Hearth, Blood, Origin, Resolve) drawn from a bigger pool, and the leaf count (3 / 4 / 5) follows the six Resolve answers, so the answers matter more than luck. false = the old 12-question sheet and the old leaf rule, exactly.").define("longQuestionnaire", true);
        ANSWER_LIMIT_MINUTES = b.comment("Minutes a player may take to answer the Tower Wizard's questions before the sheet is thrown away (4.89.1). 0 = no time limit (default): think as long as you like. 5 = the old limit of before 4.89.1. The wizard still asks you to stay near him.").defineInRange("answerLimitMinutes", 0, 0, 1440);
        GRIMOIRE_MIN_EP = b.comment("Existence Points (Tensura EP) a player needs before a grimoire calls them: the summons, the altar and the tower all wait for it. 0 = no EP gate (the level / age rules below decide).").defineInRange("minEp", 20000, 0, 100000000);
        SUMMONS_MIN_LEVEL = b.comment("Experience levels that earn the summons (0 = ignore levels).").defineInRange("minLevel", 5, 0, 1000);
        SUMMONS_MIN_MINUTES = b.comment("Minutes of play time (the mage's age) that earn the summons (0 = ignore age).").defineInRange("minMinutes", 30, 0, 100000);
        SUMMONS_NEED_BOTH = b.comment("true = both the level and the age are needed; false = either one is enough. With both set to 0 the summons comes at once.").define("needBoth", false);
        WK_MIN_STARS = b.comment("Net stars a Grand Magic Knight needs to stand for the Wizard King's crown (one holder on the server; more stars than the holder takes it).").defineInRange("wizardKingMinStars", 100, 0, 100000);
        WK_REWORK = b.comment("5.41.0: the reworked Wizard King: the crown's EP boost is capped at wizardKingEpMultiplier (it used to copy Tensura's hero / demon lord multiplier and gave hundreds of millions of EP) and the crown is a little stronger (more health, armour, attack, speed, spell power, damage reduction and shorter skill cooldowns). false = the old crown exactly.")
                .define("wizardKingRework", true);
        WK_EP_MULT = b.comment("5.41.0: with wizardKingRework, the most the crown multiplies the holder's Max Aura and Max Magicule base by (1.5 = +50%). Tensura's own awakening multiplier is used if it is smaller.")
                .defineInRange("wizardKingEpMultiplier", 1.5, 1.0, 1000.0);
        DUAL_ATTRIBUTE_CHANCE = b.comment("When two magic attributes are nearly tied in the questionnaire, the chance the mage gets both (a second grimoire).").defineInRange("dualAttributeChance", 0.5, 0.0, 1.0);
        FIRE_WATER_NEVER_MIX = b.comment("Fire magics (Flame, Explosion, Magma, Ash) and water magics (Water, Ice, Snow, Mist, ...) never mix in a new grimoire. false = they may, as before. Grimoires that players already have are kept.").define("fireAndWaterNeverMix", true);
        NAMED_MIXED_SPELLS = b.comment("The three own spells of a grimoire with two magics are spells with a name (e.g. Eye + Briar: Thorned Glare, Watching Lash, Watching Garden). false = the forms of before (Lance, Nova, Wave, Orb, Rain, Spiral).").define("namedMixedSpells", true);
        b.pop();
        b.push("class");
        CLASS_REWORK = b.comment("7.24.0: the reworked social classes: Commoner, Peasant, Noble and Royalty each give and cost something (EP, mastery, health, spells, regeneration, hunger, Hub prices), from the day a grimoire accepts the player. The numbers are in data/anime_multiverse/tower/class_rules.json. false = the old numbers exactly.")
                .define("rework", true);
        CLASS_STRENGTH = b.comment("With rework: how strong the class effects are, good and bad alike, in percent. 0 = no effect, 100 = the normal numbers, 200 = double.").defineInRange("strengthPercent", 100, 0, 200);
        b.pop();
        b.push("tower");
        TOWER_CHOICE = b.comment("7.25.0: the Tower Wizard first shows three roads to a grimoire: the Full Trial (his questions, as before), the Chosen Path (you pick the magic, the rest is rolled) and Fate (everything is rolled, with a gift). false = only the questions, exactly as before.")
                .define("choice.enabled", true);
        TOWER_ROAD_FULL = b.comment("7.57.0: which roads the Tower Wizard offers, one, two or all three (in the game: /multiverse wizard roads). The Full Trial: his questions decide the magic. With all three off the Full Trial stays.")
                .define("choice.full", true);
        TOWER_ROAD_CHOSEN = b.comment("The Chosen Path: the player picks the magic.").define("choice.chosen", true);
        TOWER_ROAD_FATE = b.comment("Fate: everything is rolled.").define("choice.fate", true);
        TOWER_FATE_GIFT = b.comment("Fate pays a gift with the grimoire: 70 in 100 +10 % mastery for 1 hour of play, 25 in 100 +25 % for 3 hours and one more open page, 5 in 100 +5 % EP for good (once per player). false = no gift, and gifts already given stop working while it is off.")
                .define("fate.gift", true);
        TOWER_LIGHT_GRIMOIRE = b.comment("7.56.0: the grimoire that comes from the tower's shelf is made of light: an open book of sparks in the colour of your magic. false = your own book itself floats to you, as it always did. Looks only. (Until 7.67.0 this was called grimoireOfLight and was on.)")
                .define("flyAsLight", false);
        TOWER_BRIGHT_INSIDE = b.comment("The great tower is bright inside: invisible lights in its hall, on its galleries and in the star room, also in a tower that stands already. false = they are taken out again and only its candles shine. (In the game: /multiverse tower light on|off.)")
                .define("brightInside", true);
        TOWER_MODE = b.comment("7.26.0: where a Grimoire Summons leads. TOWER = to the one great Grimoire Tower of the Overworld (the letter tells the way; where there is none, to a small tower or the library). LIBRARY = exactly as before: the letter carries you to the library and new worlds get no great tower. BOTH = right-click tells the way, sneak and right-click carries you to the library.")
                .defineEnum("mode", TowerMode.TOWER);
        TOWER_UNBREAKABLE = b.comment("Nobody can break the great tower, build in it or burn it. false = it is an ordinary building. (/multiverse tower edit on lets everyone change it until the server restarts.)")
                .define("unbreakable", true);
        TOWER_MAGES = b.comment("How many mages walk in and out of the great tower while a player is near. 0 = none.").defineInRange("mages", 5, 0, 8);
        TOWER_SECRET_ITEM = b.comment("The one item in the hidden chest at the very top. One per world: whoever finds it first has it. Read when the tower is made (/multiverse tower secret fills the chest again).")
                .define("secretItem", "anime_multiverse:forbidden_library_key");
        b.pop();
        SPEC = b.build();
    }

    private MultiverseConfig() {}

    /** Config values can be read before the server config loads (e.g. on a client); fall back to the default then. */
    /** 5.41.0: the Wizard King rework switch and EP cap (defaults while the spec is not loaded). */
    public static boolean wkRework() { return get(WK_REWORK); }

    public static boolean classRework() { return get(CLASS_REWORK); }

    public static int classStrength() { return get(CLASS_STRENGTH); }

    public static double wkEpMult() { return get(WK_EP_MULT); }

    public static <T> T get(ModConfigSpec.ConfigValue<T> v) {
        try { return v.get(); } catch (IllegalStateException notLoaded) { return v.getDefault(); }
    }
}
