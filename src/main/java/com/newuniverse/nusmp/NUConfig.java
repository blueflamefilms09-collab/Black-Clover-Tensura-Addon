package com.newuniverse.nusmp;

import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.List;

/** Server config: world/serverconfig/anime_multiverse/server.toml */
public final class NUConfig {
    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.ConfigValue<java.util.List<? extends String>> DISABLED_SKILLS;

    // Summoner
    public static final ModConfigSpec.IntValue SUMMON_MAX;
    public static final ModConfigSpec.IntValue SUMMON_MAX_MASTERED;
    public static final ModConfigSpec.DoubleValue SUMMON_MAGICULE_COST;
    public static final ModConfigSpec.IntValue SUMMON_COOLDOWN;

    // Grimoire look (0.20)
    public static final ModConfigSpec.BooleanValue GRIMOIRE_UNIQUE_LOOKS;

    // Wavecaller Adept follower skills (docs/gacha/follower_skills_spec.md)
    public static final ModConfigSpec.BooleanValue WAVE_LASH_ENABLED;
    public static final ModConfigSpec.DoubleValue WAVE_LASH_DAMAGE;
    public static final ModConfigSpec.DoubleValue WAVE_LASH_MAGICULE_COST;
    public static final ModConfigSpec.IntValue WAVE_LASH_COOLDOWN;
    public static final ModConfigSpec.BooleanValue ADEPT_ENABLED;
    public static final ModConfigSpec.DoubleValue ADEPT_COST_SCALE, ADEPT_DAMAGE_SCALE, ADEPT_DRAIN;
    public static final ModConfigSpec.BooleanValue FOLLOWER_STATS_V2, FOLLOWER_GEAR, FOLLOWER_CASTING, FOLLOWER_TRUST, FOLLOWER_LINES, FOLLOWER_PERKS, FOLLOWER_ELEMENTS, FOLLOWER_SOUNDS, FOLLOWER_WITS, FOLLOWER_LONG_BUFFS;
    /** Follower kits (skill/kit, docs/gacha/follower_kits.md): the kill switch and the server scales of every custom follower skill. */
    public static final ModConfigSpec.BooleanValue KIT_ENABLED;
    public static final ModConfigSpec.DoubleValue KIT_COST_SCALE, KIT_DAMAGE_SCALE, KIT_DRAIN, KIT_BASE_DAMAGE;
    /** Unlimited Gacha stages (gacha/GachaStageRules): the weak Unique and the OP Ultimate. */
    public static final ModConfigSpec.BooleanValue GACHA_STAGES;
    public static final ModConfigSpec.IntValue GACHA_UNIQUE_CEILING;
    public static final ModConfigSpec.DoubleValue GACHA_UNIQUE_COST_MULT, GACHA_MASTERY_PER_ROLL, GACHA_MASTERY_DAILY_PCT;
    public static final ModConfigSpec.BooleanValue GACHA_WIP_CARDS;

    // DanMachi
    public static final ModConfigSpec.DoubleValue FIREBOLT_DAMAGE;
    public static final ModConfigSpec.DoubleValue FIREBOLT_MAGICULE_COST;
    public static final ModConfigSpec.IntValue FIREBOLT_COOLDOWN;
    public static final ModConfigSpec.DoubleValue ARGONAUT_DAMAGE_PER_CHARGE;
    public static final ModConfigSpec.DoubleValue ARGONAUT_MAGICULE_PER_CHARGE;
    public static final ModConfigSpec.IntValue ARGONAUT_COOLDOWN;
    public static final ModConfigSpec.BooleanValue ARGONAUT_FIREBOLT_MERGE;
    public static final ModConfigSpec.BooleanValue ARGONAUT_WIKI_CANON;
    public static final ModConfigSpec.DoubleValue LIARIS_CHANCE;
    public static final ModConfigSpec.IntValue LIARIS_MASTERY_PER_KILL;
    public static final ModConfigSpec.DoubleValue AIRIEL_MAGICULE_COST;
    public static final ModConfigSpec.IntValue AIRIEL_COOLDOWN;

    // DanMachi gods & magics
    public static final ModConfigSpec.DoubleValue DM_DAMAGE_MULT;
    public static final ModConfigSpec.DoubleValue DM_COST_MULT, GRIMOIRE_COST_CAP;
    public static final ModConfigSpec.DoubleValue DM_COOLDOWN_MULT;

    // Ultimate evolution
    public static final ModConfigSpec.BooleanValue EVOLUTION_ENABLED;
    public static final ModConfigSpec.DoubleValue EVOLUTION_MIN_EP;
    public static final ModConfigSpec.BooleanValue EVOLUTION_REPLACES_BASE;

    // God-tier
    public static final ModConfigSpec.BooleanValue GOD_TIER_AFFECTS_PLAYERS;
    public static final ModConfigSpec.DoubleValue BOSS_HEALTH_THRESHOLD;
    public static final ModConfigSpec.DoubleValue ALMIGHTY_DODGE_CHANCE;

    // Black Clover grimoires
    public static final ModConfigSpec.BooleanValue GRIMOIRE_ENABLED;
    public static final ModConfigSpec.DoubleValue THREE_LEAF_CHANCE;
    public static final ModConfigSpec.DoubleValue FOUR_LEAF_CHANCE;
    public static final ModConfigSpec.DoubleValue FIVE_LEAF_CHANCE;
    public static final ModConfigSpec.DoubleValue DESPAIR_CHANCE;
    /** Leaves come the anime way (see grimoire/LeafRules). */
    public static final ModConfigSpec.BooleanValue LEAVES_LIKE_ANIME;
    public static final ModConfigSpec.DoubleValue DESPAIR_DEATH_CHANCE;
    public static final ModConfigSpec.IntValue DEVIL_UNION_SECONDS;
    public static final ModConfigSpec.BooleanValue ANNOUNCE_THREE_LEAF;
    public static final ModConfigSpec.IntValue WEIGHT_CLOVER, WEIGHT_SPADE, WEIGHT_HEART, WEIGHT_DIAMOND;
    public static final ModConfigSpec.BooleanValue ALLOW_FORBIDDEN_START;
    public static final ModConfigSpec.DoubleValue BAL_MOB_DAMAGE_MULT;
    public static final ModConfigSpec.BooleanValue EP_NEEDS_MASTERY;                     // the EP part of addon damage grows in with the skill's mastery (balance.EpMastery); false = the old damage
    public static final ModConfigSpec.BooleanValue LATE_GAME_SCALING;                    // 3.90: mod damage grows with the caster's max magicule (balance.LateGameScaling); false = the old damage
    public static final ModConfigSpec.DoubleValue LATE_GAME_BASELINE, LATE_GAME_CAP, GRIMOIRE_DAMAGE_MULT, LEAF_FOUR, LEAF_FIVE, LEAF_BLACK, LEAF_GOD, COST_FOUR, COST_FIVE, COST_BLACK, COST_GOD;
    public static final ModConfigSpec.BooleanValue LEAF_POWER;
    public static final ModConfigSpec.BooleanValue CANON_LEAVES;                           // canon leaves (docs/grimoire_canon_leaves.md): meaning text, luck cover, devil-bound five-leaf, level matters; false = the 4.84.2 behaviour
    public static final ModConfigSpec.DoubleValue CANON_LUCK_CHANCE, CANON_LUCK_MULT, CANON_DEVIL_SHARE, CANON_OVERREACH, CANON_MASTERY;
    public static final ModConfigSpec.BooleanValue GRIMOIRE_SLOT_INVENTORY;                // docs/grimoire_slot_rework.md: the Grimoire Slot is a slot in the inventory screen (E); false = the old separate window
    public static final ModConfigSpec.BooleanValue GRIEF;
    public static final ModConfigSpec.BooleanValue WORLD_TREE_PERMANENT;   // 0.45
    public static final ModConfigSpec.BooleanValue WEAPON_DRAINS_TARGET;     // 1.113.0: Elsdocia and the Demon Dweller take magicules from whoever they hit (the old behaviour); default false = they only charge
    public static final ModConfigSpec.BooleanValue LIGHT_BONE_JA;           // 1.99.0: Light and Bone Magic after the Black Clover wiki (book.LightBoneJa); false = the old pages
    public static final ModConfigSpec.BooleanValue BOSS_GLOBAL_BUFFS;                    // 1.25.0: Mod Boss Global Buff Engine
    public static final ModConfigSpec.DoubleValue BOSS_BUFF_MULTIPLIER;
    // 1.99.0: the armour policy (book.ArmourPolicy): how strong the worn armours and forms are and what they cost
    public static final ModConfigSpec.DoubleValue ARMOUR_UPKEEP_SCALE, ARMOUR_BONUS_SCALE, DIVE_ABSORB_SCALE;
    public static final ModConfigSpec.IntValue DEVIL_FORM_LIMIT_SECONDS, DEVIL_FORM_AFTERMATH_SECONDS;
    public static final ModConfigSpec.BooleanValue ZAGRED_BOSS_ENABLED, KOTODAMA_BOSS_REWARD, ZAGRED_AURA, SAGE_HAMMER_CRAFTABLE, SHARINGAN_TOMOE, FORGE_SKILLS;
    public static ModConfigSpec.DoubleValue FORGE_COOLDOWN_SCALE;   // 0.47
    public static final ModConfigSpec.BooleanValue ANTI_MAGIC_EVENT_ONLY;                       // 0.48
    public static final ModConfigSpec.BooleanValue NEN_ENABLED, ALL_FICTION_REBUILT, NEN_VFX;          // 3.46.0
    public static final ModConfigSpec.BooleanValue NEN_VFX_V2;          // 3.57.0
    public static final ModConfigSpec.BooleanValue STARTER_WIKI, PATH_HINT;                                                                // 4.78.0: new players start with the Wiki book
    public static final ModConfigSpec.BooleanValue GATE_ENABLED, KI_ENABLED, DB_ENABLED;                  // 3.47.0, 3.56.0
    public static final ModConfigSpec.BooleanValue BEAST_SKILLS_ENABLED, BEAST_SKILL_GRANT_ON_MASTERY;   // 3.59.0
    public static final ModConfigSpec.BooleanValue ENGRAVING_HOME;                                       // this mod's engravings work only on the items they belong to (item.EngravingHome)
    public static final ModConfigSpec.BooleanValue ENGRAVING_LOCK;                                       // engravings are locked to their weapon (item.EngravingLock)
    public static final ModConfigSpec.BooleanValue WEAPON_SKILLS;                                        // weapon skills (docs/weapon_skills.md): SERVER setting weaponSkills
    public static final ModConfigSpec.BooleanValue DB_CHARACTER_SKILLS;                                  // the 15 Dragon Ball character skills are back (CC Goku drops)
    public static final ModConfigSpec.BooleanValue DB_LEGACY_SKILLS;                                     // Dragon Ball rework phase 1
    public static final ModConfigSpec.BooleanValue SHINRA_CANON;                                         // Shinra canon pass (docs/shinra_rework.md, Fire Force wiki)
    public static final ModConfigSpec.BooleanValue SHINRA_REWORK;                                        // Shinra rework (docs/shinra_rework.md)
    public static final ModConfigSpec.BooleanValue TRANSFORM_RESET_ON_DEATH;                                                // transformations.resetOnDeath (core.xform.TransformGuard, docs/transformation_fixes.md)
    public static final ModConfigSpec.BooleanValue ALL_FICTION_GOD, ALL_FICTION_CANON;                                      // All Fiction god-class rework (docs/all_fiction_rework.md)
    public static final ModConfigSpec.IntValue PVP_HIT_CAP_PERCENT, SPELL_DAMAGE_PERCENT, SPELL_COOLDOWN_PERCENT;   // 0.48
    // Magic gear
    public static final ModConfigSpec.DoubleValue GEAR_REGEN_JUNIOR, GEAR_REGEN_SENIOR, GEAR_SPADE_REGEN_PENALTY, GEAR_CONDUCTION_DAMAGE;
    public static final ModConfigSpec.IntValue GEAR_SENIOR_DAMAGE, GEAR_ELEMENT_BONUS, GEAR_RECOIL_REDUCTION, GEAR_EAGLE_REDUCTION, GEAR_HEART_COST,
            GEAR_DIAMOND_COOLDOWN, GEAR_SPADE_DAMAGE, GEAR_DEVIL_DAMAGE, GEAR_DEVIL_GRACE, GEAR_FORTUNE_SUCCESS, GEAR_FORTUNE_CRACK;
    // Forbidden magic
    public static final ModConfigSpec.DoubleValue FORBIDDEN_HP_PRICE, FORBIDDEN_MAXHP_PRICE, FORBIDDEN_MANA_TAX;
    public static final ModConfigSpec.BooleanValue TENSURA_SKILL_DAMAGE_SOURCE;   // guide P1 #2 (skill.SkillDamage)
    public static final ModConfigSpec.BooleanValue GF_CAST_EVENT, GF_DIRTY_ON_CHANGE;   // guide P2 #6 (book.GrimoireCastEvent), P3 #14 (GrimoireBook.onHeld, AntiMagic.setAmp)
    // The Ultimate classes (skill.rules.UltimateClass, docs/ultimate_classes.md): one value per class and column, plus the switches that restore the old behaviour
    private static final int UC_N = com.newuniverse.nusmp.skill.rules.UltimateClass.values().length;
    public static final ModConfigSpec.DoubleValue[] UC_EP_CAP = new ModConfigSpec.DoubleValue[UC_N], UC_COST_PCT = new ModConfigSpec.DoubleValue[UC_N],
            UC_COST_REF = new ModConfigSpec.DoubleValue[UC_N], UC_KILL_BELOW = new ModConfigSpec.DoubleValue[UC_N], UC_SHRED_BELOW = new ModConfigSpec.DoubleValue[UC_N];
    public static final ModConfigSpec.IntValue[] UC_MAX_MASTERY = new ModConfigSpec.IntValue[UC_N];
    public static final ModConfigSpec.BooleanValue VELDANAVA_CARD_GATE;
    public static final ModConfigSpec.IntValue VELDANAVA_CARD_XP;                                                      // 5.23.0: the five Veldanava skill cards
    public static final ModConfigSpec.DoubleValue MASTERY_GAIN;                                                          // 5.22.0: one multiplier on how fast every mastery grows (skills, Saiyan forms, Lords, hero weapon forms)
    public static final ModConfigSpec.BooleanValue UC_FLAT_COSTS, UC_CLASS_MASTERY, UC_MASTERED_TIER, UC_MILESTONES, UC_CLASS_DAMAGE, SUMMONER_GOD_CLASS;
    public static final ModConfigSpec.DoubleValue UC_LATE_SHARE, UC_PLAIN_COST_PCT, UC_PLAIN_COST_REF;
    public static final ModConfigSpec.BooleanValue SUMMONER_REAL_FIGHTERS, SUMMONER_CARD_BLESSINGS, SUMMONER_SPECIALS, SUMMONER_GOD_STEPS, SUMMONER_CARD_LOSS, SUMMONER_HELL_MODE, SUMMONER_TENSURA_MAGIC, SUMMONER_NAMES, SUMMONER_FUSIONS, SUMMONER_ECHO, SUMMONER_MIREN, SUMMONER_MIREN_WANDER, SUMMONER_TRN_SKILLS, PARTY_REWORK, KRENA_KIT, DOGORA_KIT, CECILE_KIT, PARTY_WEAPONS, PARTY_MAGIC, KEEL_KIT, SUMMON_SOUNDS, PARTY_SOUNDS;
    public static final ModConfigSpec.ConfigValue<String> SUMMONER_ECHO_BOSSES;
    public static final ModConfigSpec.ConfigValue<String> SUMMONER_BOOK_VISIBLE;      // 6.76.0: the Summoner pack (docs/owner/summoner_pack)
    public static final ModConfigSpec.DoubleValue SUMMONER_ARMY_POWER;
    public static final ModConfigSpec.IntValue SUMMONER_MAX_ACTIVE;
    public static final ModConfigSpec.ConfigValue<String> SUMMONER_SCREEN;
    // Summoner rework (docs/summoner_rework.md): Allen's Hawk Eye, Spirit Card, Strengthening and Synthesis folded into the Summoner
    public static final ModConfigSpec.BooleanValue SUMMONER_REWORK;
    public static final ModConfigSpec.DoubleValue SUMMONER_MASTERY_PERCENT;
    public static final ModConfigSpec.BooleanValue SUMMONER_CANON;
    public static final ModConfigSpec.BooleanValue SUMMONER_CREATURES;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();

        b.push("summoner");
        SUMMON_MAX = b.comment("Max summons alive at once.").defineInRange("maxSummons", 3, 1, 50);
        SUMMON_MAX_MASTERED = b.comment("Max summons alive once Summoner is mastered.").defineInRange("maxSummonsMastered", 6, 1, 50);
        SUMMON_MAGICULE_COST = b.comment("Magicules spent per summon.").defineInRange("magiculeCost", 500.0, 0.0, 1.0E9);
        SUMMON_COOLDOWN = b.comment("Cooldown after summoning (same unit Tensura uses for skill cooldowns, believed to be ticks: 20 = 1 second).").defineInRange("cooldown", 100, 0, 1_000_000);
        SUMMONER_REAL_FIGHTERS = b.comment("6.76.0: the Summoner's creatures fight for real: their hits go through BalanceLaw and the pack's power rules (rank, command, swarm share, EP growth), their health follows the owner's EP, and the creature a cast shows (Hatch, Genbu, Ellie, Dradra, Merus, Tsubame, Solarin) stays as a fighting follower for a while instead of a harmless show of three seconds. false = the old plain mob hits and the short appearances.").define("summonerRealFighters", true);
        SUMMONER_SPECIALS = b.comment("6.76.0: followers use their own special move from the pack (Hayate's dash and gale, Cerorin's bites, Mira's reflect, Hatch's needle, Genbu's guard, Ellie's gravity, Okiyosan's nail, Dradra's fire cone). false = only the normal blow. Needs summonerRealFighters.").define("summonerSpecials", true);
        SUMMONER_GOD_STEPS = b.comment("6.76.0: the God steps of Summoner of Beginnings (resistance and armour ignored, Crushing Presence, Divine Verdict, Army of One) and the Spirit Power bar that fills from follower kills. false = none of them. Needs summonerRealFighters.").define("summonerGodSteps", true);
        SUMMONER_SCREEN = b.comment("6.76.0: the Summoner's screen: grimoire = the open book (cards, create, fuse, army, power, God arts), old = the card menu of 6.71.0.").define("summonerScreen", "grimoire", o -> o instanceof String);
        SUMMONER_CARD_LOSS = b.comment("6.76.0: a card follower that falls loses its card from the book (the pack: Spare Page brings it back after 30 s, which only means something when a fallen card is lost). false = a fallen follower never costs its card.").define("summonerCardLoss", true);
        SUMMONER_MIREN = b.comment("Miren, the Cardless (pack file 4): the rival summoner with three trials (rewards: a free Rank B card, passive 10 early, the Blank Card recipe), a daily card duel and card skins. false = she is gone and nothing of hers runs.").define("summonerMiren", true);
        SUMMONER_MIREN_WANDER = b.comment("Miren may walk up to a Summoner by herself (at most one visit per 5 minutes per player, she leaves after 10 minutes). false = she only comes when an admin runs /multiverse miren spawn.").define("summonerMirenWander", true);
        PARTY_REWORK = b.comment("The reworked move lists of the party hero skills (3 to 5 distinct moves each, see docs/owner/handoff/party_rework_proposal.md). false = the old move lists of before the rework.").define("partyRework", true);
        DOGORA_KIT = b.comment("Dogora's own kit (docs/owner/summoner_pack/party/dogora.md): 4 / 6 / 8 moves with their own looks, mastery unlocks and costs. false = his skills use the shared party moves again (partyRework decides which list).").define("dogoraKit", true);
        PARTY_MAGIC = b.comment("The new cast effects of the party heroes (all party heroes). false = the simple shapes they had before.").define("partyMagic", true);
        KEEL_KIT = b.comment("Keel's own kit (docs/owner/summoner_pack/party/keel.md): 4 / 6 / 7 moves, mastery unlocks and costs. false = his skills use the shared party moves again (partyRework decides which list).").define("keelKit", true);
        SUMMON_SOUNDS = b.comment("Sounds of the party casts and of the summoned creatures. false = silent, as before.").define("summonSounds", true);
        PARTY_SOUNDS = b.comment("The party heroes' casts have their own sounds. false = the vanilla sounds they had before.").define("partySounds", true);
        CECILE_KIT = b.comment("Cecile's own kit (docs/owner/summoner_pack/party/cecile.md): 4 / 7 / 8 moves with their own looks, five elemental bolts, mastery unlocks and costs. false = her skills use the shared party moves again (partyRework decides which list).").define("cecileKit", true);
        PARTY_WEAPONS = b.comment("Party hero moves that are weapon blows or shots need that weapon in hand (sword, axe, staff, bow, trident); buffs, heals and the like never do. false = no weapon is ever needed.").define("partyWeapons", true);
        KRENA_KIT = b.comment("Krena's own kit (docs/owner/summoner_pack/party/krena.md): 4 / 6 / 8 moves with their own looks, Overlord Sword, mounting a dragon follower and the Rider Dive. false = her skills use the shared party moves again (partyRework decides which list).").define("krenaKit", true);
        SUMMONER_ECHO = b.comment("The Blank Card (pack file 4): bosses leave echoes a Blank Card can catch and call as a Rank A follower for 90 s; Astrel is found with them. false = no echoes, no drops.").define("summonerEcho", true);
        SUMMONER_ECHO_BOSSES = b.comment("Entity ids (comma separated, e.g. minecraft:wither,minecraft:ender_dragon) whose echoes may be caught. Empty = every boss (tagged c:bosses, or 150 or more health). Never players, never followers.").define("summonerEchoBosses", "");
        SUMMONER_HELL_MODE = b.comment("6.76.0: Hell Mode (pack file 9): the Summoner's EP and mastery grow slower at the start and faster later, the followers are weaker at the start and stronger in the end; EP is never cut. false = normal growth and power 1.").define("summonerHellMode", true);
        SUMMONER_TENSURA_MAGIC = b.comment("6.76.0: followers use real Tensura skills for their special and awakened moves (table follower_magic.json), the mod giving the damage number. false = only the mod's own moves.").define("summonerTensuraMagic", true);
        SUMMONER_TRN_SKILLS = b.comment("6.91.0: true = followers may use TR Nightmare skills (healing_waters, black_hole, meteor_drop, ...) for their special and awakened moves. false (default) = they use the Tensura skill listed next in follower_magic.json, or the mod's own move.").define("summonerTrnightmareSkills", false);
        SUMMONER_NAMES = b.comment("6.76.0: a player may give a card their own name in the grimoire.").define("summonerNames", true);
        SUMMONER_FUSIONS = b.comment("6.76.0: the secret named fusions of the grimoire (Ignivael, Lilien, ...) are allowed.").define("summonerFusions", true);
        SUMMONER_BOOK_VISIBLE = b.comment("6.76.0: who sees the open grimoire in a Summoner's hand: team, everyone or owner.").define("summonerBookVisible", "team", o -> o instanceof String);
        SUMMONER_ARMY_POWER = b.comment("6.76.0: strength of all the Summoner's followers' hits, 0 to 5 (1 = the pack's numbers, 0 = they never beat the old plain hit).").defineInRange("summonerArmyPower", 1.0, 0.0, 5.0);
        SUMMONER_CARD_BLESSINGS = b.comment("6.76.0: every card the Summoner holds makes the player stronger (the heart of Allen's skill). false = no card blessing.").define("summonerCardBlessings", true);
        SUMMONER_MAX_ACTIVE = b.comment("6.76.0: most Summoner followers one player may have out at once, on top of the card cap of the Summoner skill (the server may lower it).").defineInRange("summonerMaxActive", 16, 1, 64);
        b.pop();

        b.push("wavelash");
        WAVE_LASH_ENABLED = b.comment("Wave Lash (Wavecaller Adept's water whip) can be cast. false = the skill refuses to fire.").define("enabled", true);
        WAVE_LASH_DAMAGE = b.comment("Wave Lash damage (x1.5 when mastered).").defineInRange("damage", 9.0, 0.0, 10000.0);
        WAVE_LASH_MAGICULE_COST = b.defineInRange("magiculeCost", 120.0, 0.0, 1.0E9);
        WAVE_LASH_COOLDOWN = b.comment("Ticks (20 = 1 second).").defineInRange("cooldown", 30, 0, 1_000_000);
        ADEPT_ENABLED = b.comment("The rest of the Wavecaller Adept set (Pearl Ward, Tidecaller's Dominion with its passives and six actives) works. false = they refuse and the passives do nothing.").define("adeptEnabled", true);
        ADEPT_COST_SCALE = b.comment("Multiplier on the magicule price of the Adept's actives.").defineInRange("adeptCostScale", 1.0, 0.0, 100.0);
        ADEPT_DAMAGE_SCALE = b.comment("Multiplier on the damage of the Adept's actives.").defineInRange("adeptDamageScale", 1.0, 0.0, 100.0);
        ADEPT_DRAIN = b.comment("Multiplier on the magicules Tidecaller's Dominion drains each second while its toggle is on (12 a second at 1.0). 0 = no drain. The toggle switches itself off when you run dry.").defineInRange("adeptDrain", 1.0, 0.0, 100.0);
        FOLLOWER_STATS_V2 = b.comment("Gacha followers get Tensura-sized stats by rank: the card's full EP (not clamped to yours), health up to 1024, armour, and a rank set of Tensura resistance / nullification skills. false = the old small stats.").define("followerStatsV2", true);
        FOLLOWER_GEAR = b.comment("Gacha followers are summoned wearing armour and holding a weapon, all engraved with Tensura engravings (6.77.0). false = bare hands like before.").define("followerGear", true);
        FOLLOWER_CASTING = b.comment("The Wavecaller Adept follower casts its skills in fights. false = it only strikes and shoots as before.").define("followerCasting", true);
        FOLLOWER_TRUST = b.comment("Followers earn trust (gifts, high fives, fighting beside you) and gift skill copies at trust levels. false = no trust is earned and nothing is gifted.").define("followerTrust", true);
        FOLLOWER_LINES = b.comment("Card followers say a line in chat when summoned and when they fall. false = silent as before.").define("followerLines", true);
        FOLLOWER_PERKS = b.comment("Sprint + right-click with an empty hand makes a follower do its own short interaction (a brief buff, small trust). false = no interaction.").define("followerPerks", true);
        FOLLOWER_ELEMENTS = b.comment("The moves and shots of the followers do the damage type of their element (fire, ice, light, space, ...), so Tensura's resistances answer to it. false = plain blows and plain magic as before.").define("followerElements", true);
        FOLLOWER_SOUNDS = b.comment("The moves of the followers have their own sounds. false = the stock sounds as before.").define("followerSounds", true);
        FOLLOWER_WITS = b.comment("Card followers look after themselves: they defend themselves and you, heal and eat when hurt, fall back when nearly down, open a fight with a boost, swim, leave lava and stroll while you stand still. false = they only follow and fight your target as before.").define("followerWits", true);
        FOLLOWER_LONG_BUFFS = b.comment("The boosts of the follower skills last half a minute to two minutes, longer the rarer the follower. false = the few seconds of before.").define("followerLongBuffs", true);
        KIT_ENABLED = b.comment("The custom skills of the Gacha followers (Stonehide, Moonblade, Cinder Sage, Gale Lancer, Aurora Maid, Void Fletcher, War-Doll, Clockwork ...) work: the player's copies refuse and the passives do nothing when false, and followers stop using their kit skills.").define("kitEnabled", true);
        KIT_COST_SCALE = b.comment("Multiplier on the magicule price of every follower-kit active.").defineInRange("kitCostScale", 1.0, 0.0, 100.0);
        KIT_DAMAGE_SCALE = b.comment("Multiplier on the damage of every follower-kit active (player and follower).").defineInRange("kitDamageScale", 1.0, 0.0, 100.0);
        KIT_DRAIN = b.comment("Multiplier on the magicules a follower-kit toggle drains each second while it is on (3 a second per passive at 1.0). 0 = no drain. The toggle switches itself off when you run dry.").defineInRange("kitDrain", 1.0, 0.0, 100.0);
        KIT_BASE_DAMAGE = b.comment("Base damage a player's kit active scales from (each move has its own factor, the card's rank multiplies it; a follower uses its own hit damage instead).").defineInRange("kitBaseDamage", 9.0, 0.0, 10000.0);
        GACHA_STAGES = b.comment("The Unlimited Gacha has two stages: the Unique is the weak, clumsy Gift and the Ultimate (what it evolves into) is the unbound one. false = the old single stage for everyone (full ladder, old costs and caps).").define("gachaStages", true);
        GACHA_UNIQUE_CEILING = b.comment("Highest rarity the weak Unique stage can draw, as the rarity number: 0 E, 1 N, 2 R, 3 SR, 4 SSR, 5 SSSR, 6 UR, 7 SUR, 8 EX. Anything above becomes Error.").defineInRange("gachaUniqueCeiling", 3, 0, 8);
        GACHA_UNIQUE_COST_MULT = b.comment("Multiplier on the roll price at the weak Unique stage (2.0 = double).").defineInRange("gachaUniqueCostMult", 2.0, 0.0, 100.0);
        GACHA_MASTERY_PER_ROLL = b.comment("Mastery the Unlimited Gacha gains per roll (so rolling masters the Unique and unlocks the Ultimate). 0 = rolls give no mastery.").defineInRange("gachaMasteryPerRoll", 5.0, 0.0, 1000.0);
        GACHA_MASTERY_DAILY_PCT = b.comment("The most mastery of the Unlimited Gacha that rolling can give per day, as a percent of the skill's maximum (6.77.3, so it cannot be farmed to the Ultimate in a day). 100 = no limit.").defineInRange("gachaMasteryDailyPct", 5.0, 0.0, 100.0);
        GACHA_WIP_CARDS = b.comment("6.81.0: the newer Gacha cards that have no model and skills of their own yet cannot be summoned (work in progress). false = they summon like the others.").define("gachaWipCards", true);
        b.pop();

        b.push("danmachi");
        FIREBOLT_DAMAGE = b.comment("Firebolt damage (doubled when mastered).").defineInRange("fireboltDamage", 8.0, 0.0, 10000.0);
        FIREBOLT_MAGICULE_COST = b.defineInRange("fireboltMagiculeCost", 100.0, 0.0, 1.0E9);
        FIREBOLT_COOLDOWN = b.comment("Ticks (20 = 1 second).").defineInRange("fireboltCooldown", 20, 0, 1_000_000);
        ARGONAUT_DAMAGE_PER_CHARGE = b.comment("Damage per charge level (max 5 charges, x1.5 when mastered).").defineInRange("argonautDamagePerCharge", 8.0, 0.0, 10000.0);
        ARGONAUT_MAGICULE_PER_CHARGE = b.defineInRange("argonautMagiculePerCharge", 200.0, 0.0, 1.0E9);
        ARGONAUT_COOLDOWN = b.comment("Cooldown after release (ticks).").defineInRange("argonautCooldown", 200, 0, 1_000_000);
        ARGONAUT_FIREBOLT_MERGE = b.comment("Firebolt is a mode of Argonaut (docs/argonaut_rework.md): Argonaut and Hero's Argonaut gain a rapid-cast Firebolt mode, a charged release carries fire, and a Firebolt holder is moved to Argonaut at login.",
                "false = the old DanMachi: Firebolt is its own skill, Argonaut has only the charged strike, nothing is migrated (holders migrated earlier get Firebolt back at their next login).")
                .define("argonautFireboltMerge", true);
        ARGONAUT_WIKI_CANON = b.comment("Argonaut follows the DanMachi wiki (docs/argonaut_rework.md section 3): two more modes (Charged Firebolt, Argo Vesta), the charge costs stamina as well as magicules, a hit breaks a charge, and only Argo Vesta and the Afterglow beam burn what they hit.",
                "false = Argonaut as it was in 4.4.0 (the plain charged strike burns, no extra modes, no stamina cost, a hit does not break the charge). Needs argonautFireboltMerge.")
                .define("argonautWikiCanon", true);
        LIARIS_CHANCE = b.comment("Chance per kill that Liaris Freese grows your skills (0.0 - 1.0).").defineInRange("liarisChance", 0.5, 0.0, 1.0);
        LIARIS_MASTERY_PER_KILL = b.comment("Mastery points added to each of your skills when it triggers.").defineInRange("liarisMasteryPerKill", 1, 0, 1000);
        AIRIEL_MAGICULE_COST = b.defineInRange("airielMagiculeCost", 300.0, 0.0, 1.0E9);
        AIRIEL_COOLDOWN = b.comment("Ticks.").defineInRange("airielCooldown", 100, 0, 1_000_000);
        b.pop();

        b.push("danmachi_gods_and_magic");
        DM_DAMAGE_MULT = b.comment("Multiplies damage of all god and magic skills.").defineInRange("damageMultiplier", 1.0, 0.0, 100.0);
        DM_COST_MULT = b.comment("Multiplies magicule cost of all god and magic skills.").defineInRange("costMultiplier", 1.0, 0.0, 100.0);
        DM_COOLDOWN_MULT = b.comment("Multiplies cooldowns of all god and magic skills.").defineInRange("cooldownMultiplier", 1.0, 0.0, 100.0);
        b.pop();

        b.push("ultimate_evolution");
        EVOLUTION_ENABLED = b.comment("Mastered Unique skills evolve into their Ultimate automatically.").define("enabled", true);
        EVOLUTION_MIN_EP = b.comment("Minimum EP needed to evolve (0 = mastery is enough).").defineInRange("minimumEP", 0.0, 0.0, 1.0E12);
        EVOLUTION_REPLACES_BASE = b.comment("Remove the Unique skill when it evolves (like Great Sage -> Raphael).").define("replacesBase", true);
        b.pop();

        b.push("god_tier");
        GOD_TIER_AFFECTS_PLAYERS = b.comment("Can All Fiction instantly kill or erase PLAYERS? If false, players take a share of max health instead.").define("affectsPlayers", false);
        BOSS_HEALTH_THRESHOLD = b.comment("Anything with at least this much max health (or tagged c:bosses) counts as a boss and can't be instantly killed.").defineInRange("bossHealthThreshold", 300.0, 1.0, 1.0E9);
        ALMIGHTY_DODGE_CHANCE = b.comment("Chance The Almighty makes an attack never happen (x1.5 when mastered).").defineInRange("almightyDodgeChance", 0.2, 0.0, 1.0);
        b.pop();

        b.push("black_clover");
        GRIMOIRE_ENABLED = b.comment("Players roll for a grimoire once TR Nightmare gives them a soul type.").define("enabled", true);
        THREE_LEAF_CHANCE = b.comment("Percent chance of a three-leaf grimoire.").defineInRange("threeLeafChance", 10.0, 0.0, 100.0);
        FOUR_LEAF_CHANCE = b.comment("Percent chance of a four-leaf grimoire.").defineInRange("fourLeafChance", 2.0, 0.0, 100.0);
        FIVE_LEAF_CHANCE = b.comment("Percent chance of a five-leaf grimoire (with a devil).").defineInRange("fiveLeafChance", 1.0, 0.0, 100.0);
        DESPAIR_CHANCE = b.comment("Chance (0-1) a four-leaf owner's grimoire darkens into a five-leaf when they die.").defineInRange("despairChance", 0.05, 0.0, 1.0);
        LEAVES_LIKE_ANIME = b.comment("Leaves like the anime: the altar and the Sigil of Ascension add no leaf; a four-leaf (or double spade) can turn five-leaf (triple spade) when its owner dies (despairDeathChance). false = the old altar, sigil and despairChance.").define("leafUpgradesLikeTheAnime", true);
        DESPAIR_DEATH_CHANCE = b.comment("Chance (0-1) a four-leaf or double-spade grimoire darkens when its owner dies, while leafUpgradesLikeTheAnime is on.").defineInRange("despairDeathChance", 0.15, 0.0, 1.0);
        DEVIL_UNION_SECONDS = b.defineInRange("devilUnionSeconds", 30, 1, 600);
        ANNOUNCE_THREE_LEAF = b.comment("Announce three-leaf grimoires to the whole server (four/five-leaf always are).").define("announceThreeLeaf", false);
        WEIGHT_CLOVER = b.comment("Kingdom weights at Grimoire Acceptance.").defineInRange("weightClover", 40, 0, 1000);
        WEIGHT_SPADE = b.defineInRange("weightSpade", 20, 0, 1000);
        WEIGHT_HEART = b.defineInRange("weightHeart", 20, 0, 1000);
        WEIGHT_DIAMOND = b.defineInRange("weightDiamond", 20, 0, 1000);
        ALLOW_FORBIDDEN_START = b.comment("Balance law: five-leaf / triple spade can't be a starting roll unless this is true.").define("allowForbiddenStart", false);
        GRIEF = b.comment("Grief flag: can grimoire explosions break blocks? (default off)").define("griefBlocks", false);
        WORLD_TREE_PERMANENT = b.comment("World Tree Magic grows real trees. false (default): each tree is taken back when its spell ends; true: the trees stay.")
                .define("worldTreeTreesStay", false);
        ZAGRED_BOSS_ENABLED = b.comment("The Zagred boss fight (4 phases). Off by default: when on, ops can start it with /multiverse boss zagred.")
                .define("zagredBossEnabled", false);
        KOTODAMA_BOSS_REWARD = b.comment("Beating the Zagred boss grants Kotodama Magic to everyone who fought it. Off by default: Kotodama stays creative only.")
                .define("kotodamaBossReward", false);
        ZAGRED_AURA = b.comment("5.57.0: Zagred wears a living aura of written words while he fights (a halo and a glyph ring that grow with his act, text rising from the floor from the Judge on, red at the Gates). Looks only; false = the old fight without it.")
                .define("zagredAura", true);
        SHARINGAN_TOMOE = b.comment("5.61.0: the Sharingan grows through 1/2/3 tomoe with its mastery (dodge 20/25/50 %, mastery gain +15/20/25 %), open eyes drain 0.244 % Aura and Magicules per second, and a mastered Sharingan has a free 2-Tomoe passive mode. false = the old flat 20 % dodge without drain.")
                .define("sharinganTomoe", true);
        FORGE_SKILLS = b.comment("5.64.0: the Sage-Forge Hammer binds to its first holder and grants Lord of the Forge and Forge Anvil; Lord of the Forge works only with the bound hammer in the main hand. false = the hammer is only a weapon.")
                .define("forgeSkills", true);
        FORGE_COOLDOWN_SCALE = b.comment("Multiplies every Lord of the Forge cooldown (1.0 = Engrave 45 min, Synthesis 15 min).").defineInRange("forgeCooldownScale", 1.0, 0.0, 10.0);
        SAGE_HAMMER_CRAFTABLE = b.comment("5.58.0: the Sage-Forge Hammer can be crafted (it is still one of one: a second valid copy is taken by the God of Order). false = no recipe. Read when data packs load.")
                .define("sageHammerCraftable", true);
        ANTI_MAGIC_EVENT_ONLY = b.comment("Anti-Magic is event-only: it is never rolled; admins grant it with /multiverse event antimagic <player>.")
                .define("antiMagicEventOnly", true);
        PVP_HIT_CAP_PERCENT = b.comment("0.48 balance: the most one addon spell hit can take from a player, as % of their max health.")
                .defineInRange("pvpHitCapPercent", 40, 1, 100);
        SPELL_DAMAGE_PERCENT = b.comment("0.48 balance: addon spell damage, % (applied on top of the EP scaling).").defineInRange("spellDamagePercent", 100, 0, 10000);
        SPELL_COOLDOWN_PERCENT = b.comment("0.48 pacing: grimoire page and magic weapon cooldowns, % of their listed length (60 = 40% shorter).")
                .defineInRange("spellCooldownPercent", 60, 1, 1000);
        BAL_MOB_DAMAGE_MULT = b.comment("Balance law: multiplier on addon spell damage vs mobs (players: see pvpHitCapPercent).").defineInRange("mobDamageMultiplier", 1.0, 0.0, 10.0);
        EP_NEEDS_MASTERY = b.comment("EP scaling needs mastery: the EP part of an addon hit grows with the casting skill's mastery (x1 with none, the full EP scale once mastered). false = the old damage, the full EP scale at any mastery.")
                .define("epNeedsMastery", true);
        LATE_GAME_SCALING = b.comment("Late-game scaling: every addon hit a player deals through the balance law grows with that player's max magicule (x1 at the baseline, +1.25 per tenfold above it, at most lateGameScalingCap). false = the old damage.")
                .define("lateGameScaling", true);
        LATE_GAME_BASELINE = b.comment("Late-game scaling: the max magicule at which the factor is x1 (below it, x1 too).").defineInRange("lateGameScalingBaseline", 10_000.0, 1.0, 1.0E12);
        LATE_GAME_CAP = b.comment("Late-game scaling: the largest factor (reached at baseline x 10,000 with the defaults). 1 = no scaling.").defineInRange("lateGameScalingCap", 6.0, 1.0, 100.0);
        GRIMOIRE_DAMAGE_MULT = b.comment("Grimoire spell damage multiplier (every page that hits through GrimoireBook.hurt), on top of the late-game scaling. 1.0 = the old damage.")
                .defineInRange("grimoireDamageMultiplier", 1.75, 0.0, 10.0);
        GRIMOIRE_COST_CAP = b.comment("Grimoire spell mana: the most the percent-of-pool part of one page's price can be, in magicule (a huge pool no longer pays 100,000 for a small spell; the page's own floor still applies). 0 = the old percentage price with no cap.")
                .defineInRange("grimoireCostCap", 2000.0, 0.0, 1.0E9);
        PATH_HINT = b.comment("A new player is told once, in chat, about /multiverse path (the road through the mod). false = no hint (the command still works).").define("pathHint", true);
        LEAF_POWER = b.comment("Leaf power (docs/grimoire_leaf_power.md): the cover of a grimoire now changes its spell power a lot, like in the anime (a three-leaf is the baseline, a four-leaf is far stronger, a five-leaf far stronger again). false = the old covers, only 1.00 to 1.15.")
                .define("leafPower", true);
        LEAF_FOUR = b.comment("Leaf power: spell power multiplier of the tier-4 covers (Four-Leaf, Double Spade, Two-Heart, Five-Sided Diamond). Three-leaf and the other tier-3 covers are x1.").defineInRange("leafPowerFour", 2.5, 1.0, 50.0);
        LEAF_FIVE = b.comment("Leaf power: spell power multiplier of the five-leaf and the Triple Spade.").defineInRange("leafPowerFive", 6.0, 1.0, 50.0);
        LEAF_BLACK = b.comment("Leaf power: spell power multiplier of the Black Magic cover.").defineInRange("leafPowerBlack", 10.0, 1.0, 100.0);
        LEAF_GOD = b.comment("Leaf power: spell power multiplier of the God-Tier cover.").defineInRange("leafPowerGod", 14.0, 1.0, 100.0);
        COST_FOUR = b.comment("Leaf cost: a higher cover asks more mana per spell, so the power has a price (docs/grimoire_leaf_power.md). Tier-4 covers. Three-leaf and the other tier-3 covers are x1. Needs leafPower.").defineInRange("leafCostFour", 1.6, 1.0, 20.0);
        COST_FIVE = b.comment("Leaf cost: the five-leaf and the Triple Spade.").defineInRange("leafCostFive", 2.5, 1.0, 20.0);
        COST_BLACK = b.comment("Leaf cost: the Black Magic cover.").defineInRange("leafCostBlack", 3.2, 1.0, 20.0);
        COST_GOD = b.comment("Leaf cost: the God-Tier cover.").defineInRange("leafCostGod", 3.8, 1.0, 20.0);
        CANON_LEAVES = b.comment("Canon leaves (docs/grimoire_canon_leaves.md): the covers mean what they mean in Black Clover. Four-leaf and five-sided diamond are luck covers, the five-leaf is devil-bound (it is no longer given by the altar or the ceremony; despair, devil contracts and admin commands still give it) and carries the devil's price, and the level of the wielder matters. false = exactly the behaviour of 4.84.2.")
                .define("canonLeaves", true);
        CANON_LUCK_CHANCE = b.comment("Canon leaves: chance (0-1) that a spell hit of a luck cover (Four-Leaf, Five-Sided Diamond) is a lucky hit. 0 = never. Needs canonLeaves.").defineInRange("luckChance", 0.06, 0.0, 1.0);
        CANON_LUCK_MULT = b.comment("Canon leaves: damage multiplier of a lucky hit.").defineInRange("luckMult", 1.5, 1.0, 10.0);
        CANON_DEVIL_SHARE = b.comment("Canon leaves: the share (0-0.5) of the wielder's max mana the devil of a five-leaf or higher cover holds (not the God-Tier). Done as extra cost per spell, 1/(1-share). 0 = off. A cast that leaves the wielder under 15% mana also costs 2% of max health, at most once a second, never lethal.").defineInRange("devilMaxManaShare", 0.10, 0.0, 0.5);
        CANON_OVERREACH = b.comment("Canon leaves: the most (factor) the mana cost rises when the cover is above the wielder's level (EP band). 1 = off.").defineInRange("overreachMaxCost", 1.5, 1.0, 3.0);
        CANON_MASTERY = b.comment("Canon leaves: the most (0.12 = +12%) a lower cover gains in damage when the wielder is far above its level. 0 = off.").defineInRange("masteryMaxBonus", 0.12, 0.0, 1.0);
        GRIMOIRE_UNIQUE_LOOKS = b.comment("Each owner's grimoire gets its own cosmetic variation (cover, trim metal, thickness, clasp, colour drift). Off = every grimoire of a type looks identical.").define("uniqueLooks", true);
        GRIMOIRE_SLOT_INVENTORY = b.comment("Grimoire Slot (docs/grimoire_slot_rework.md): the slot is drawn and used inside the player's own inventory screen (E), next to the offhand, with a gold frame; the key, the status-screen button and /multiverse slot open the inventory screen. false = exactly the old separate Grimoire Slot window. Clients learn this at login.")
                .define("grimoireSlotInventory", true);
        b.pop();

        b.push("magic");
        WEAPON_DRAINS_TARGET = b.comment("Elsdocia and the Demon Dweller used to take a share of the TARGET's magicules on every hit (2 percent and 1.5 percent of its maximum). false (default) = they still charge from hits (the charge their techniques use) but take nothing from the target, player or mob. true = the old drain.").define("weaponsDrainTargetMagicule", false);
        LIGHT_BONE_JA = b.comment("Light Magic and Bone Magic follow the Black Clover wiki spell lists (the remake): Light gets the Bright Judgment Whip, Heaven-Splitting Flash, Arrows of Judgment, Lamp of Avior and the Absolute Monarch of Divine Brilliance, Bone gets Bone Bullets, Eternal Fangs, Demon Sword Dainsleif and Spatial Rupture.",
                "false = the old pages of both books (every old page id stays either way).").define("lightBoneJa", true);
        b.pop();

        b.push("magic_gear");
        GEAR_REGEN_JUNIOR = b.comment("Junior robe: % of max magicule regenerated per second.").defineInRange("juniorRegen", 0.5, 0.0, 100.0);
        GEAR_REGEN_SENIOR = b.comment("Senior robe: % of max magicule regenerated per second.").defineInRange("seniorRegen", 1.0, 0.0, 100.0);
        GEAR_SENIOR_DAMAGE = b.comment("Senior robe: % grimoire damage bonus.").defineInRange("seniorDamage", 5, 0, 1000);
        GEAR_ELEMENT_BONUS = b.comment("Squad robes: % damage bonus for their element.").defineInRange("squadElementBonus", 15, 0, 1000);
        GEAR_RECOIL_REDUCTION = b.comment("Black Bull robe: % less self-damage from pages.").defineInRange("blackBullRecoilReduction", 50, 0, 100);
        GEAR_EAGLE_REDUCTION = b.comment("Silver Eagle cloak: % less damage taken.").defineInRange("silverEagleReduction", 10, 0, 100);
        GEAR_HEART_COST = b.comment("Heart uniform: % less grimoire magicule cost.").defineInRange("heartCostReduction", 10, 0, 100);
        GEAR_DIAMOND_COOLDOWN = b.comment("Diamond coat: % shorter grimoire cooldowns.").defineInRange("diamondCooldownReduction", 15, 0, 90);
        GEAR_SPADE_DAMAGE = b.comment("Spade war coat: % grimoire damage bonus.").defineInRange("spadeDamage", 15, 0, 1000);
        GEAR_SPADE_REGEN_PENALTY = b.comment("Spade war coat: % of max magicule lost per second.").defineInRange("spadeRegenPenalty", 0.3, 0.0, 100.0);
        GEAR_DEVIL_DAMAGE = b.comment("Devil-bound coat: % grimoire damage bonus.").defineInRange("devilDamage", 20, 0, 1000);
        GEAR_DEVIL_GRACE = b.comment("Devil-bound coat: seconds after a devil price before the coat withers you.").defineInRange("devilGraceSeconds", 600, 10, 100000);
        GEAR_CONDUCTION_DAMAGE = b.comment("Magic tools: attribute damage added per hit.").defineInRange("conductionDamage", 3.0, 0.0, 100.0);
        GEAR_FORTUNE_SUCCESS = b.comment("Fortune Die: % chance of the five-sided evolution.").defineInRange("fortuneSuccess", 30, 0, 100);
        GEAR_FORTUNE_CRACK = b.comment("Fortune Die: % chance it cracks the cover instead.").defineInRange("fortuneCrack", 20, 0, 100);
        b.pop();

        b.push("forbidden_magic");
        FORBIDDEN_HP_PRICE = b.comment("HP paid per forbidden cast (stacks +25% per recent cast, decays every 5 min).").defineInRange("hpPrice", 3.0, 0.0, 100.0);
        FORBIDDEN_MAXHP_PRICE = b.comment("Devil contract 'life' price: max HP removed.").defineInRange("maxHpPrice", 4.0, 0.0, 100.0);
        FORBIDDEN_MANA_TAX = b.comment("Devil contract 'mana' price: permanent extra grimoire cost (0.15 = +15%).").defineInRange("manaTax", 0.15, 0.0, 10.0);
        b.pop();

        b.push("bosses");
        BOSS_GLOBAL_BUFFS = b.comment("Mod Boss Global Buff Engine: permanent Tensura barriers, regeneration and theme skills on this mod's bosses only.").define("globalBuffs", true);
        BOSS_BUFF_MULTIPLIER = b.comment("Scales the engine's effect levels and Lucius's damage cuts (0 turns them off, 1 = as designed).").defineInRange("buffMultiplier", 1.0, 0.0, 3.0);
        b.pop();

        b.push("armour");
        ARMOUR_UPKEEP_SCALE = b.comment("Multiplies the magicule a worn armour or form costs every second (0 = free).").defineInRange("upkeepScale", 1.0, 0.0, 10.0);
        ARMOUR_BONUS_SCALE = b.comment("Multiplies the stat bonuses of a worn armour or form (damage cut, attack, speed).").defineInRange("bonusScale", 1.0, 0.0, 3.0);
        DIVE_ABSORB_SCALE = b.comment("Multiplies the ambient mana a Spirit Dive takes in every second (0 = none, the dive then only drains).").defineInRange("diveAbsorbScale", 1.0, 0.0, 5.0);
        DEVIL_FORM_LIMIT_SECONDS = b.comment("Devil Union (the Anti-Magic Black Form): the strict time limit in seconds, then the form shatters (default 5 minutes).").defineInRange("devilFormLimitSeconds", 300, 20, 36000);
        DEVIL_FORM_AFTERMATH_SECONDS = b.comment("How long the user is incapacitated by muscle pain after the limit broke the union (slowness, weakness, mining fatigue; never hunger). 0 = none.")
                .defineInRange("devilFormAftermathSeconds", 1800, 0, 86400);
        b.pop();

        b.push("ultimates_3_46");
        NEN_ENABLED = b.comment("Nen (Hunter x Hunter Ultimate, 3.46.0). false = the skill stays registered but every mode refuses and its damage hooks do nothing.").define("nenEnabled", true);
        NEN_VFX = b.comment("Nen's own effects (3.48.5: flowing aura, En sphere, Gyo eyes, hatsu impact and bolt). false = the particle puffs Nen had before.").define("nenVfx", true);
        NEN_VFX_V2 = b.comment("Nen's remade effects (3.57.0: layered flame aura, Ren burst, En lattice sphere, Gyo eyes, fist, homing bullets, chains, needle, field). false = the 3.48.5 look (nenVfx must be true for either).").define("nenVfxV2", true);
        ALL_FICTION_REBUILT = b.comment("All Fiction rebuild (3.46.0, ten modes). false = the old two modes only (Undo and Fiction) and the old death-refusal; the new modes refuse.").define("allFictionRebuilt", true);
        b.pop();

        b.push("starter");
        STARTER_WIKI = b.comment("A player who joins this world for the first time is given the Multiverse Wiki book once (right-click opens the Codex on its Wiki tab). false = no starting book (the book can still be crafted).").define("starterWiki", true);
        b.pop();

        b.push("ultimates_3_47");
        GATE_ENABLED = b.comment("Gate of Babylon (Fate Ultimate, 3.47.0). false = the skill stays registered but every mode refuses and its damage hook does nothing.").define("gateEnabled", true);
        KI_ENABLED = b.comment("Ki (Dragon Ball Ultimate, 3.47.0). false = the skill stays registered but every mode refuses and its damage hook does nothing.").define("kiEnabled", true);
        DB_ENABLED = b.comment("The 15 Dragon Ball skills (3.56.0). false = they stay registered but every mode refuses and the passives do nothing.").define("dragonBallEnabled", true);
        BEAST_SKILLS_ENABLED = b.comment("The 54 Beast Will skills (3.59.0, a Unique and an Ultimate for each of the 27 wills). false = they stay registered but every mode refuses, the passives do nothing and they do not evolve.").define("beastSkillsEnabled", true);
        ENGRAVING_LOCK = b.comment("Engravings of this mod's weapons are locked to the weapon: the grindstone and any other stripping cannot take them off (they are put back), and the anvil will not use an engraved weapon to move its enchantments to another item. false = the old behaviour (they can be stripped and moved).").define("engravingLock", true);
        ENGRAVING_HOME = b.comment("This mod's engravings are built-in passives of the items they belong to: Tensura's Researcher, Godly Craftsman and synthesis menus cannot put them on other items, and one that sits on a wrong item comes off within a second (not for players in creative). The engravings in the tag anime_multiverse:movable_engraving may still be moved. false = the old behaviour (anything goes).").define("engravingsStayOnTheirItem", true);
        BEAST_SKILL_GRANT_ON_MASTERY = b.comment("Mastering a Beast Will to 100 % grants the Unique skill of that beast once (3.59.0). false = the skills come only from the admin command or /tensura edit.").define("beastSkillGrantOnMastery", true);
        DB_LEGACY_SKILLS = b.comment("Dragon Ball rework, phase 1. The 15 old Dragon Ball skills (30 ids, 3.56.0) are REMOVED by default: false = no command, no evolution, no use, and they are taken from players at login (the ids stay registered so old worlds load). true = the old behaviour (dragonBallEnabled still applies).").define("dragonBallLegacySkills", false);
        DB_CHARACTER_SKILLS = b.comment("Dragon Ball character skills (CC Goku drops). true = the 15 character skills (Goku, Vegeta, Gohan, Piccolo, Krillin, ...) work again, are granted by the admin command and can drop from the CC Goku boss. false = they stay removed unless dragonBallLegacySkills is true.").define("dragonBallCharacterSkills", true);
        SHINRA_REWORK = b.comment("Shinra rework (docs/shinra_rework.md). true = Hell Walker is the Shinra Kusakabe skill (the dash, kick and Rapid-Man Kick on the wheel, the devil's grin and Adolla Link under low health, fire immunity), Devil's Footprints is folded into it at login and Hell Walker evolves into Adolla Burst. false = the old behaviour: Hell Walker is only the toggle, no wheel, no folding, Hell Walker evolves into Hell Conqueror.").define("shinraRework", true);
        SHINRA_CANON = b.comment("Shinra canon pass (docs/shinra_rework.md). true = the Shinra skill follows the Fire Force wiki: Rapid, Hellfire (Corna), Adolla Link and Adolla Grace join the wheel (unlocked by tier), Rapid boosts the Rapid-Man Kick, the low-health passive is Hysterical Strength (blue flames) and the Devil's Grin is only a look. false = the first rework (shinraRework) exactly as shipped. Needs shinraRework.").define("shinraCanon", true);
        b.pop();

        b.push("weapon_skills");
        WEAPON_SKILLS = b.comment("The Vassal weapons, the Djinn Equip and the Beast Will as normal skills of the skill list and the skill wheel (docs/weapon_skills.md), so their separate keys are not needed. They are granted when you bond a Vassal weapon, bind or are lent a Djinn, or absorb a Beast Will. false = no new skill is granted and the skills already held refuse every mode; the old keys work either way.").define("weaponSkills", true);
        b.pop();

        b.push("guide_fixes");
        TENSURA_SKILL_DAMAGE_SOURCE = b.comment("Rebuilt skills (Gate of Babylon, Ki, Nen, Adolla, Firebolt, the chant Ultimates ...) hit through Tensura's skill damage source, so Tensura resistances, nullifications and skill kill credit apply. false = the old vanilla magic / player-attack sources. The damage amount and the PvP cap are the same either way.")
                .define("tensuraSkillDamageSource", true);
        GF_CAST_EVENT = b.comment("Guide P2 #6: a grimoire cast posts a cancellable GrimoireCastEvent.Pre before it is paid and a GrimoireCastEvent.Post after it, and the features that follow a cast (quests, relics, character flair, Solomon's cast log ...) listen to the Post event. false = the old direct calls in GrimoireBook.castPage, no event is posted.")
                .define("grimoireCastEvent", true);
        GF_DIRTY_ON_CHANGE = b.comment("Guide P3 #14: a held grimoire page and Anti-Magic Power mark the skill dirty (a sync to the client) only when a value changed. false = the old behaviour (every held tick, every set).")
                .define("markDirtyOnlyOnChange", true);
        b.pop();

        b.push("ultimateClasses");
        VELDANAVA_CARD_GATE = b.comment("5.23.0: a Veldanava skill card can only be used once the late-game gate of the Mana Zone is open for the player (1,000,000 EP, Senior 5th Class, 5 boss kills, the server's gateStrictness). false = no gate.").define("veldanavaCardGate", true);
        VELDANAVA_CARD_XP = b.comment("5.23.0: experience levels a Veldanava skill card costs when it is used (on top of its crafting recipe: a dragon egg, four nether stars, netherite and more). 0 = free.").defineInRange("veldanavaCardXpLevels", 100, 0, 300);
        MASTERY_GAIN = b.comment("5.22.0: how fast every mastery grows (skill mastery, Saiyan form mastery, Lord of the sins mastery, hero weapon form mastery). 3 = three times as fast as before 5.22.0, 1 = exactly the old speed. Devils have their own devil.mastery.gainBoost.").defineInRange("masteryGain", 3.0, 1.0, 10.0);
        UC_FLAT_COSTS = b.comment("The addon skills (Gate of Babylon, Nen, Ki, The Visionary, Firebolt ...) pay through Tensura (getMagiculeCost + EnergyHelper.isOutOfEnergy) at a price that grows with max magicule. true = the old flat price, written straight to the magicule pool.")
                .define("flatCosts", false);
        UC_CLASS_MASTERY = b.comment("A classified Ultimate takes its class's maxMastery points to master (existing mastery is moved at the same fraction at login). false = Tensura's own Ultimate mastery.").define("classMastery", true);
        UC_MASTERED_TIER = b.comment("A mastered classified Ultimate reads the ULTIMATE_MASTERED tier (its mastered numbers and the x1.2 mastery bonus). false = the old tier (always ULTIMATE).").define("masteredTier", true);
        SUMMONER_GOD_CLASS = b.comment("6.75.0: Summoner of Beginnings is a GOD class Ultimate (x12 EP growth, 5 % per 4,000 magicule price, 50,000 mastery; earned mastery is moved at the same fraction at login). false = the old KING class.").define("summonerGodClass", true);
        UC_MILESTONES = b.comment("Mastery milestones of a classified Ultimate: 25 % range x1.2, 50 % second effect, 75 % cost x0.8 and cooldown x0.75, 100 % mastered; each announced once. false = none.").define("milestones", true);
        UC_CLASS_DAMAGE = b.comment("A classified hit scales with the class-capped EP scaling times the late-game factor, at most epCap x lateGameShare (BalanceLaw.damage with a class). false = the unclassified scaling.").define("classDamage", true);
        UC_LATE_SHARE = b.comment("Combined cap of a classified hit: epScale(class) x late-game factor is at most epCap x this (3 = x24 Lord, x30 King, x36 God / Dragon; the unclassified top is x72).")
                .defineInRange("lateGameShare", 3.0, 1.0, 6.0);
        UC_PLAIN_COST_PCT = b.comment("Unclassified addon skills (Uniques, Extras): a cast whose flat price is plainCostReference costs this % of max magicule late game (never below its flat price). 0 = flat prices.")
                .defineInRange("plainCostPercent", 1.0, 0.0, 50.0);
        UC_PLAIN_COST_REF = b.comment("Unclassified addon skills: the flat price that maps to plainCostPercent.").defineInRange("plainCostReference", 1_000.0, 1.0, 1.0E9);
        for (com.newuniverse.nusmp.skill.rules.UltimateClass c : com.newuniverse.nusmp.skill.rules.UltimateClass.values()) {
            int i = c.ordinal();
            b.push(c.key());
            UC_EP_CAP[i] = b.comment("Damage ceiling of the EP scaling for this class (1 to 12).").defineInRange("epCap", c.epCap, 1.0, com.newuniverse.nusmp.skill.rules.UltimateClass.EP_CAP_MAX);
            UC_COST_PCT[i] = b.comment("Late game, a cast whose flat price is costReference costs this % of max magicule.").defineInRange("costPercent", c.costPct, 0.0, 50.0);
            UC_COST_REF[i] = b.comment("The flat price that maps to costPercent (every cast keeps its own flat price as the floor).").defineInRange("costReference", c.costRef, 1.0, 1.0E9);
            UC_MAX_MASTERY[i] = b.comment("Mastery points to master a skill of this class.").defineInRange("maxMastery", c.maxMastery, 100, 1_000_000);
            UC_KILL_BELOW[i] = b.comment("EP-ratio instakill gate (fraction of the caster's EP; never bosses or players); 0 = none.").defineInRange("killBelow", c.killBelow, 0.0, 0.95);
            UC_SHRED_BELOW[i] = b.comment("EP-ratio HP / MP shred gate (fraction of the caster's EP); 0 = none.").defineInRange("shredBelow", c.shredBelow, 0.0, 0.95);
            b.pop();
        }
        b.pop();

        b.push("summonerRework");
        SUMMONER_REWORK = b.comment("Summoner rework: Allen's Hawk Eye, Spirit Card, Strengthening and Synthesis are modes / passives of the Summoner, opened by its mastery (Bird Card 15 %, Strengthening 30 %, Synthesis 45 %, Spirit Card 60 %, stat reflection 75 %); the Summoner of Beginnings has them all. The old Hawk Eye and Spirit Card skills are carried into the Summoner at login. false = the old Summoner (Beast Card, Stone Card, Recall; Legion and Wraith for the Lord) and the old Hawk Eye / Spirit Card toggles.")
                .define("summonerRework", true);
        SUMMONER_MASTERY_PERCENT = b.comment("Summoner rework: percent of the maximum mastery one card cast earns (so the modes open after a playable number of casts; 0.5 = about 200 casts to master). Ignored when summonerRework is false (then a cast earns one point, as before).")
                .defineInRange("summonerMasteryPercent", 0.5, 0.0, 5.0);
        SUMMONER_CANON = b.comment("Summoner canon pass (Hell Mode wiki): modes open with Allen's Summoning levels (Insect and Beast 1, Synthesis and Bird 2, Strengthening and Grass 3, Stone and Storage 4, Fish 5, Awakening and Spirit 6, Dragon and Deputize 7), the Insect, Fish, Spirit, Dragon, Angel, Awakening, Deputize and Storage modes exist, Strengthening stays on the summon, cards are named Beast H / Wally, the owner always takes the buffs of the summons he keeps. false = the 4.5.0 Summoner (nine modes, guessed unlock order). Needs summonerRework.")
                .define("summonerCanon", true);
        SUMMONER_CREATURES = b.comment("Summoner creatures (4.106.0, docs/summoner_creatures.md): the cards call the Hell Mode creatures (Hayate, Cerorin, Rocanel, Mira, Ellie, Okiyosan) as custom GeckoLib models instead of a vanilla wolf, iron golem or vex, and the Insect, Fish, Spirit, Dragon, Angel, Bird and Grass casts show their creature (Hatch, Genbu, Ellie, Dradra, Merus, Tsubame, Solarin) for a few seconds. The Unique's creatures are Soldier-grade, the Ultimate's twice as strong. false = the vanilla creatures of 4.105.0 and no performers. Applies to creatures called after the change.")
                .define("summonerCreatures", true);
        b.push("ultimates_fiction_god");
        ALL_FICTION_GOD = b.comment("All Fiction god-class rework (sixteen modes: Deny Skill, Overwrite Rule, Reversal, Mass Fiction, Nothing Sticks, Rewrite Time, the Retcon passive) and Book Maker's lead-in modes (Equalize, Glimpse of the Fiction). false = the ten-mode All Fiction and the two-mode Book Maker of 3.46.0 (needs allFictionRebuilt for All Fiction).").define("allFictionGod", true);
        ALL_FICTION_CANON = b.comment("All Fiction / Book Maker canon pass (Medaka Box wiki, docs/all_fiction_rework.md): All Fiction cannot erase another Minus (a player holding Book Maker or any Ultimate), Undo and Erase Effects refuse when there is nothing to erase, new modes Erase Presence and April Fiction (a timed erase); Book Maker's screw does almost no damage and drags the target's attack and armour down toward yours for a few seconds, plus the mastered mode Leg Eating Forest. false = the guess-era behaviour of allFictionGod (needs allFictionGod).").define("allFictionCanon", true);
        b.pop();

        b.push("transformations");
        TRANSFORM_RESET_ON_DEATH = b.comment("Every transformation, form, mode armour and look of a player ends when the player dies and nothing resumes in the new body (core.xform.TransformGuard: persistent form flags, form modifiers, the render layers and the form skills' own switches are cleared on death and again on respawn).",
                        "false = the old behaviour exactly: the guard does nothing, each system keeps what it did on its own.")
                .define("resetOnDeath", true);
        b.pop();

        b.push("skillSwitches");
        DISABLED_SKILLS = b.comment("Skills nobody can use on this server; nobody loses them. An entry is a skill id (\"sharingan\") or a whole series: black_clover, dragon_ball, naruto, my_hero_academia, danmachi, hell_mode, tensura,",
                        "reincarnated_as_a_sword, berserk_of_gluttony, gacha, system, other. In the game: /multiverse skills off|on <skill or series>. The game rules animeMultiverseSkills... switch a series too.")
                .defineListAllowEmpty("disabledSkills", java.util.List.of(), () -> "", o -> o instanceof String);
        b.pop();

        SPEC = b.build();
    }

    private NUConfig() {}

    // ------------------------------------------------------------------ Ultimate classes (guarded: the default before the SERVER config is loaded, e.g. on a client menu)
    private static <T> T live(ModConfigSpec.ConfigValue<T> v) {
        try { return v.get(); } catch (IllegalStateException notLoaded) { return v.getDefault(); }
    }

    /** The All Fiction god-class modes and Book Maker's lead-in modes (default on before the SERVER config is loaded, as the rebuild is). */
    public static boolean allFictionGod() { return live(ALL_FICTION_GOD); }
    /** transformations.resetOnDeath: forms end on death and nothing resumes (default on, also before the SERVER config is loaded). */
    public static boolean transformResetOnDeath() { return live(TRANSFORM_RESET_ON_DEATH); }
    /** The Medaka Box canon pass on top of the god-class modes (default on before the SERVER config is loaded). */
    public static boolean allFictionCanon() { return live(ALL_FICTION_CANON); }

    public static boolean shinraRework() { return live(SHINRA_REWORK); }
    public static boolean shinraCanon() { return live(SHINRA_REWORK) && live(SHINRA_CANON); }
    public static boolean summonerRework() { return live(SUMMONER_REWORK); }
    public static boolean summonerCreatures() { return live(SUMMONER_CREATURES) && live(SUMMONER_REWORK); }
    public static boolean summonerCanon() { return live(SUMMONER_CANON) && live(SUMMONER_REWORK); }
    public static double summonerMasteryPercent() { return Math.max(0.0, Math.min(5.0, live(SUMMONER_MASTERY_PERCENT))); }
    /** The Grimoire Slot lives in the inventory screen (default on, also before the SERVER config is loaded). */
    public static boolean grimoireSlotInventory() { return live(GRIMOIRE_SLOT_INVENTORY); }
    public static boolean gfCastEvent() { return live(GF_CAST_EVENT); }
    public static boolean gfDirtyOnChange() { return live(GF_DIRTY_ON_CHANGE); }
    public static boolean veldanavaCardGate() { return live(VELDANAVA_CARD_GATE); }
    public static int veldanavaCardXp() { return Math.max(0, Math.min(300, live(VELDANAVA_CARD_XP))); }
    public static double masteryGain() { return Math.max(1.0, Math.min(10.0, live(MASTERY_GAIN))); }
    public static boolean ucFlatCosts() { return live(UC_FLAT_COSTS); }
    public static boolean ucClassMastery() { return live(UC_CLASS_MASTERY); }
    public static boolean ucMasteredTier() { return live(UC_MASTERED_TIER); }
    public static boolean summonerGodClass() { return live(SUMMONER_GOD_CLASS); }
    public static boolean summonerRealFighters() { return live(SUMMONER_REAL_FIGHTERS) && live(SUMMONER_REWORK); }
    public static double summonerArmyPower() { double v = live(SUMMONER_ARMY_POWER); return Double.isFinite(v) ? Math.max(0.0, Math.min(5.0, v)) : 1.0; }
    public static boolean summonerGodSteps() { return live(SUMMONER_GOD_STEPS) && live(SUMMONER_REAL_FIGHTERS); }
    public static boolean summonerGrimoire() { return "grimoire".equals(live(SUMMONER_SCREEN)) && live(SUMMONER_REAL_FIGHTERS); }
    public static boolean summonerCardLoss() { return live(SUMMONER_CARD_LOSS); }
    public static boolean partyRework() { return live(PARTY_REWORK); }
    public static boolean partyWeapons() { return live(PARTY_WEAPONS); }
    public static boolean cecileKit() { return live(CECILE_KIT); }
    public static boolean keelKit() { return live(KEEL_KIT); }
    public static boolean summonSounds() { return live(SUMMON_SOUNDS); }
    public static boolean partySounds() { return live(PARTY_SOUNDS); }
    public static boolean partyMagic() { return live(PARTY_MAGIC); }
    public static boolean dogoraKit() { return live(DOGORA_KIT); }
    public static boolean krenaKit() { return live(KRENA_KIT); }
    public static boolean summonerEcho() { return live(SUMMONER_ECHO); }
    public static boolean summonerMiren() { return live(SUMMONER_MIREN); }
    public static boolean summonerMirenWander() { return live(SUMMONER_MIREN_WANDER); }
    public static String summonerEchoBosses() { try { return SUMMONER_ECHO_BOSSES.get(); } catch (IllegalStateException e) { return ""; } }
    public static boolean summonerHellMode() { return live(SUMMONER_HELL_MODE); }
    public static boolean summonerTensuraMagic() { return live(SUMMONER_TENSURA_MAGIC) && live(SUMMONER_REAL_FIGHTERS); }
    public static boolean summonerTrnightmareSkills() { return live(SUMMONER_TRN_SKILLS); }
    public static boolean summonerNames() { return live(SUMMONER_NAMES); }
    public static boolean summonerFusions() { return live(SUMMONER_FUSIONS); }
    public static String summonerBookVisible() { return live(SUMMONER_BOOK_VISIBLE); }
    public static boolean summonerSpecials() { return live(SUMMONER_SPECIALS); }
    public static boolean summonerCardBlessings() { return live(SUMMONER_CARD_BLESSINGS); }
    public static int summonerMaxActive() { return Math.max(1, Math.min(64, live(SUMMONER_MAX_ACTIVE))); }
    public static boolean ucMilestones() { return live(UC_MILESTONES); }
    public static boolean ucClassDamage() { return live(UC_CLASS_DAMAGE); }
    public static double ucLateShare() { return com.newuniverse.nusmp.skill.rules.UltimateClass.clampLateShare(live(UC_LATE_SHARE)); }
    public static double ucPlainCostPct() { return com.newuniverse.nusmp.skill.rules.UltimateClass.clampCostPct(live(UC_PLAIN_COST_PCT)); }
    public static double ucPlainCostRef() { return com.newuniverse.nusmp.skill.rules.UltimateClass.clampCostRef(live(UC_PLAIN_COST_REF)); }
    public static double ucEpCap(com.newuniverse.nusmp.skill.rules.UltimateClass c) { return com.newuniverse.nusmp.skill.rules.UltimateClass.clampEpCap(live(UC_EP_CAP[c.ordinal()])); }
    public static double ucCostPct(com.newuniverse.nusmp.skill.rules.UltimateClass c) { return com.newuniverse.nusmp.skill.rules.UltimateClass.clampCostPct(live(UC_COST_PCT[c.ordinal()])); }
    public static double ucCostRef(com.newuniverse.nusmp.skill.rules.UltimateClass c) { return com.newuniverse.nusmp.skill.rules.UltimateClass.clampCostRef(live(UC_COST_REF[c.ordinal()])); }
    public static int ucMaxMastery(com.newuniverse.nusmp.skill.rules.UltimateClass c) { return com.newuniverse.nusmp.skill.rules.UltimateClass.clampMaxMastery(live(UC_MAX_MASTERY[c.ordinal()])); }
    public static double ucKillBelow(com.newuniverse.nusmp.skill.rules.UltimateClass c) { return com.newuniverse.nusmp.skill.rules.UltimateClass.clampRatio(live(UC_KILL_BELOW[c.ordinal()])); }
    public static double ucShredBelow(com.newuniverse.nusmp.skill.rules.UltimateClass c) { return com.newuniverse.nusmp.skill.rules.UltimateClass.clampRatio(live(UC_SHRED_BELOW[c.ordinal()])); }
}
