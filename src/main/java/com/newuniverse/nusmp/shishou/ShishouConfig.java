package com.newuniverse.nusmp.shishou;

import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.EnumMap;
import java.util.Map;

/**
 * Why: the server owner decides whether Shishou exists at all ({@code relic.shishouEnabled}, default true: false = nothing spawns, the item is inert, nothing is cast), whether he may speak
 * ({@code relic.shishouVoice}), how rare his natural appearance is, every number that changes combat, and a switch per skill ({@code [skills]}, default true). These change gameplay, so they are SERVER
 * settings. File: anime_multiverse/shishou-server.toml (registered by {@link ShishouBoot}); nothing of Shishou changes only looks, so there is no client config.
 */
public final class ShishouConfig {
    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.BooleanValue TK_ATTACKS, ENABLED, VOICE, NATURAL, MINION_EATS_LOOT, MINION_AUTOCAST, HELD_AUTOCAST, ALLOW_BROADCAST, SENSE_NEUTRALS, PATROL, FEED, GRANT_SKILL, BOUNCE, FLURRY_FAST, REQUIRE_MASTERY, REAL_FORMS, CAST_LOCK, LOCK_MODES, WORLD_EVENT, RELEASE_ON;
    /** Rework: the pet mode of the thrown sword, the canon passives of the new skills, and the compat switches (borrowed skills of other mods). */
    public static final ModConfigSpec.BooleanValue PET_MODE, CANON_PASSIVES, COMPAT, COMPAT_TENSURA, COMPAT_NIGHTMARES, COMPAT_MYSTICISM, COMPAT_MULTIVERSE;
    public static final ModConfigSpec.IntValue BORROW_GAP, EVENT_DAYS, CRYSTAL_SKILL_PERCENT, BEARER_PERMILLE, RELEASE_SCALE;
    public static final ModConfigSpec.DoubleValue NATURAL_CHANCE, STRIKE_CAP, VIBRATION_PCT, FLAME_CAP, LIGHTNING_CAP, DIVINE_CAP, POWER_BOOST;
    public static final ModConfigSpec.IntValue DORMANT_KILLS, DORMANT_DAYS, RESERVE_DAYS, STEAL_SCALE, STORAGE_ROWS, MINION_LEASH,
            HUNT_RADIUS, HUNT_SCAN_TICKS, HUNT_EXAMINED, CHARGE_PERCENT, START_LEVEL, EXP_PERCENT, DAMAGE_PERCENT, FEED_PER_CLICK, FEED_GAP;
    /** Lane shinso-ui: the skill wheel (mode scroll) of the Shinso System skips what the wielder has not unlocked; the Shinso sword AI toggle (default on). */
    public static final ModConfigSpec.BooleanValue WHEEL_ONLY_OPEN, SWORD_AI, LADY_AI, LOYALTY_THROW, THROW_HUNTS;
    private static final Map<ShishouSkill, ModConfigSpec.BooleanValue> SKILLS = new EnumMap<>(ShishouSkill.class);

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        b.push("relic");
        ENABLED = b.comment("Shishou, the talking sword (Akashic Relic, Grade: EX-Singularity). false = nothing spawns, the item is inert, no skill is cast, nothing is sent. The world's record is kept.")
                .define("shishouEnabled", true);
        VOICE = b.comment("Shishou's spoken lines (only lines with a recording exist; none are recorded yet). false = Thought Communication text only. Lines go to the wielder and players within 32 blocks, one per listener per 4 seconds.")
                .define("shishouVoice", true);
        FEED = b.comment("Feeding from the inventory: put a stack (monster drops, magic stones, cores) on the Shishou item in an inventory screen to eat it as experience. Only the wielder. false = the click does nothing.").define("shishouFeed", true);
        b.pop();
        b.push("wild");
        NATURAL = b.comment("A very rare natural appearance: one roll per day near a random online player, only while no Shishou exists, never loading a chunk.").define("naturalSpawn", true);
        NATURAL_CHANCE = b.comment("Chance of the daily roll (0.004 = about once in 250 days).").defineInRange("naturalChancePerDay", ShishouNatural.DEFAULT_CHANCE, 0.0, 1.0);
        DORMANT_KILLS = b.comment("Base of the kills after which the wild sword settles into its pedestal and waits; 2 more are added per sword level (level 10: base + 20), so a fast hunter does not go dormant in minutes. 2.0.0 was a flat 25.").defineInRange("dormantAfterKills", ShishouRules.DORMANT_KILLS, 1, 10000);
        HUNT_RADIUS = b.comment("Blocks (in a cube, up to 24 up and down) in which the wild sword looks for prey. 2.0.0 was 24 blocks and 4 up and down.").defineInRange("huntRadius", ShishouHunt.WILD_RADIUS, ShishouHunt.RADIUS_MIN, ShishouHunt.RADIUS_MAX);
        HUNT_SCAN_TICKS = b.comment("Ticks between two looks for prey while he has no target (one box query each). Lower = quicker to find prey, a little more server work.").defineInRange("huntScanTicks", ShishouHunt.SCAN_TICKS, ShishouHunt.SCAN_TICKS_MIN, ShishouHunt.SCAN_TICKS_MAX);
        HUNT_EXAMINED = b.comment("The most creatures one look examines (a hard cap on the work of a scan).").defineInRange("huntMaxExamined", ShishouHunt.MAX_EXAMINED, ShishouHunt.EXAMINED_MIN, ShishouHunt.EXAMINED_MAX);
        CHARGE_PERCENT = b.comment("Speed of the telekinetic charge in percent (100 = about 23 blocks a second at level 10 and up to 38 at the top).").defineInRange("chargeSpeedPercent", 100, 10, 300);
        BOUNCE = b.comment("The flurry: after a strike he bounces off the target a little and dashes in again (like an anime sword flurry) instead of hovering on it. false = the 3.1 behaviour.").define("flurryBounce", true);
        FLURRY_FAST = b.comment("3.43.0 the fast flurry: strikes come about twice as often (8 ticks apart at low level down to 3 at level 100, was 15 down to 6) and the bounce is snappier, each strike hits for 70% of the old damage, so the damage a second rises by about 1.2 to 1.4 times. The wild sword's mana still pays for the same number of strikes.", "false = the exact 3.42.0 cadence and damage.").define("flurryFast", true);
        PATROL = b.comment("A wild sword with no prey in range flies toward the nearest player (that is where monsters spawn) instead of wandering at random. It never targets a player.").define("patrolToPlayers", true);
        DORMANT_DAYS = b.comment("Days of wandering after which the wild sword settles into its pedestal.").defineInRange("dormantAfterDays", ShishouRules.DORMANT_DAYS, 1, 1000);
        RESERVE_DAYS = b.comment("Days a recovered, dormant sword is kept for its old wielder before anyone may claim it.").defineInRange("reserveDays", ShishouRules.RESERVE_DAYS, 0, 1000);
        b.pop();
        b.push("progress");
        START_LEVEL = b.comment("The level a fresh Shishou is raised to at least (never lowered). Default 1: a new sword starts at level 1 and earns Tier 1 and the Multilayer Barrier by level. Raise it to start higher. (Replaces the old key startLevel, which defaulted to 10.)").defineInRange("freshStartLevel", ShishouRules.FRESH_LEVEL, 1, 60);
        EXP_PERCENT = b.comment("Experience he gains from kills, stones and feeding, in percent of the listed values (100 = as listed).").defineInRange("expPercent", 100, 10, 1000);
        WORLD_EVENT = b.comment("World event: after the world has run for worldEventDays Minecraft days (F3 Day), at the next dawn, Shishou is put into the overworld near a random player with a chat announcement, once, when no Shishou exists and no wielder has been in the world for 14 days. A failed attempt is retried at the next dawn.").define("worldEvent", true);
        EVENT_DAYS = b.comment("Days before the world event (see worldEvent).").defineInRange("worldEventDays", ShishouEvent.DEFAULT_DAYS, 1, 1000);
        CRYSTAL_SKILL_PERCENT = b.comment("Skill crystals: the chance that a dropped crystal (Tensura low/medium/high magic crystal, the Mana Core) carries a skill for Shishou, in percent of the listed chances (3 / 6 / 12 / 25 percent). 0 = off.").defineInRange("crystalSkillPercent", 100, 0, 1000);
        BEARER_PERMILLE = b.comment("Crystal bearers: in thousandths, the chance that a hostile mob spawns glowing and drops a crystal with a skill (20 = 2 percent). 0 = none.").defineInRange("crystalBearerPermille", SkillCrystalRules.DEFAULT_BEARER_PERMILLE, 0, 1000);
        RELEASE_ON = b.comment("Skill release: a player may let go of one of this mod's skills for stellar gold coins (the shop lady and /multiverse shishou release). false = off.").define("skillReleaseEnabled", true);
        RELEASE_SCALE = b.comment("Skill release price in percent of the listed one (Common 1, Extra 2, Unique 5, Ultimate 12 stellar gold coins). 0 = free.").defineInRange("skillReleasePriceScalePercent", 100, 0, 1000);
        LOCK_MODES = b.comment("The sword's modes (Sensory, Defence, Offence, Storage, Counsel, Magic, Akashic, Borrowed) must be unlocked with Evolution points in the Shinso System screen; only Telekinesis is always open. false = every mode is open as before.").define("lockModesBehindNodes", true);
        REAL_FORMS = b.comment("Form Transformation really changes the sword: its model, damage, attack speed and reach (longsword, katana, spear, second blade, armour). false = the old version: only potion effects for 30 s.").define("shishouRealForms", true);
        CAST_LOCK = b.comment("The System node casts (Inferno Burst, Convergence, Dimension Jump/Sword, Core Pierce, Guardian Armour) work only while Potential Release runs or once you are The System Lady. Default false (7.x): they work whenever the node is owned and Authority is paid.").define("lockCastsBehindRelease", false);
        REQUIRE_MASTERY = b.comment("Potential Release (and the story that evolves the Shinso System into The System Lady) needs the Shinso System skill FULLY MASTERED. Mastery comes from the sword's ranks (the main source), meals, kills and pressing the System. false = the old behaviour: always usable, the story starts only at a quarter of the health.").define("requireShinsoMastery", true);
        WHEEL_ONLY_OPEN = b.comment("Scrolling the Shinso System skill's mode wheel shows only what you have unlocked (System, Potential Release, Telekinesis, the sword modes you bought, the casts whose skill you own), like the sword itself. false = the old wheel that lists every entry.").define("wheelShowsOnlyUnlocked", true);
        LADY_AI = b.comment("The System Lady's body (while her Authority acts) picks the highest-EP hostile near the wielder, moves to meet it and faces it instead of hovering at the shoulder. false = the old fixed shoulder spot.").define("systemLadyAi", true);
        LOYALTY_THROW = b.comment("Throwing Shishou works like a Loyalty trident: he flies where you aim, hits what is in his path and comes back to your hand (right click in the base form). false = the old behaviour: Telekinesis sends him out as a hunting companion.").define("loyaltyThrow", true);
        THROW_HUNTS = b.comment("With loyaltyThrow on: when a foe is near at the end of his way out he fights on his own (the strongest first) and flies back to your hand five seconds after the last one is gone; with nobody to fight he comes straight back. false = always straight back.").define("throwHunts", true);
        SWORD_AI = b.comment("Shinso sword AI: when his owner is not controlling him, he picks the strongest hostile creature (highest EP) in reach as his own target and attacks it, also while thrown by Telekinesis. false = the old behaviour.").define("swordAi", true);
        b.pop();
        b.push("combat");
        DAMAGE_PERCENT = b.comment("How steeply his attack and strike grow with the level, in percent (100 = as listed: 8.5 at the start, about 38 at level 50, 78.5 at 100). The start (a low magisteel sword) does not change.").defineInRange("damageScalePercent", 100, 0, 500);
        TK_ATTACKS = b.comment("4.104.0: Telekinesis attacks. Telekinetic Grasp lifts up to four creatures and then hurls them forward (each hit hard, the others near where it lands are hurt too); a sword thrown out at once goes for the creature you are looking at. false: Grasp only lifts, and a thrown sword waits to find prey, as before.").define("telekinesisAttacks", true);
        POWER_BOOST = b.comment("4.104.0: how much stronger Shishou hits than before, on top of damageScalePercent and strikeCap: his growth of attack with the level, the cap of that growth and the cap of a strike are all multiplied by this. 1.0 = exactly as before 4.104.0 (8.5 at the start, 78.5 at level 100); the start does not change.").defineInRange("powerBoost", 1.75, 1.0, 5.0);
        STRIKE_CAP = b.comment("Most damage of one telekinetic strike (2.0.0: 60).").defineInRange("strikeCap", ShishouRules.STRIKE_CAP, 1.0, 1000.0);
        VIBRATION_PCT = b.comment("Vibration Magic: the share of a hit that bypasses armour as extra damage (never above this).").defineInRange("vibrationShare", 0.2, 0.0, 0.5);
        FLAME_CAP = b.comment("Black Flame: most damage of one pulse (every half second for five seconds).").defineInRange("blackFlamePulseCap", 5.0, 0.5, 50.0);
        LIGHTNING_CAP = b.comment("Black Lightning: most damage of the bolt.").defineInRange("blackLightningCap", 80.0, 1.0, 1000.0);
        DIVINE_CAP = b.comment("Divine Sword Release: most damage of the pillar.").defineInRange("divineCap", ShishouRules.DIVINE_CAP, 1.0, 1000.0);
        STEAL_SCALE = b.comment("Skill Eater: percent of the steal table's chances (100 = as listed, 0 = nothing is ever stolen).").defineInRange("stealChancePercent", 100, 0, 300);
        b.pop();
        b.push("minion");
        MINION_EATS_LOOT = b.comment("true = a thrown Shishou also eats the drops of the monsters he kills (like the wild one). Default false: the drops stay for the wielder.").define("minionEatsLoot", false);
        MINION_AUTOCAST = b.comment("The thrown Shishou fires his absorbed spells on his own, on his own cooldowns, with the sword's mana.").define("minionAutoCast", true);
        HELD_AUTOCAST = b.comment("While held, he also fires an absorbed spell on his own at what the wielder is fighting (sword mana).").define("heldAutoCast", false);
        MINION_LEASH = b.comment("Blocks around the wielder in which a thrown Shishou hunts (2.0.0: 16).").defineInRange("minionLeash", 24, 4, 48);
        b.pop();
        b.push("pet");
        PET_MODE = b.comment("Pet mode of the thrown Shishou: he follows the wielder like a tamed pet, hunts hostile mobs near them, strikes what the wielder hits or what hits the wielder, never a player, tamed creature, ally or villager, retreats when his mana is low and comes back when he is too far or stuck. Orders (follow / stay / attack) are given with Telekinesis + sneak or /multiverse shishou order. false = the old minion behaviour.").define("mode", true);
        b.pop();
        b.push("canon");
        CANON_PASSIVES = b.comment("The canon passives of the added skills: Self-Repair and High-Speed Self-Repair mend his mana pool faster (+50% / +100%), Self-Evolution adds 10% experience and a free mana step every 25 kills. false = the 3.x numbers (the skills are then only shown).").define("skills", true);
        b.pop();
        b.push("compat");
        COMPAT = b.comment("Borrowed skills: Shishou may cast skills of other mods and echoes of this mod's grimoire magics with the SWORD's mana (see data/anime_multiverse/shishou/borrowed_skills.json). false = none.").define("borrowedSkills", true);
        COMPAT_TENSURA = b.comment("Borrowed skills of base Tensura Reincarnated.").define("tensura", true);
        COMPAT_NIGHTMARES = b.comment("Borrowed skills of TR Nightmares (only when that mod is installed).").define("nightmares", true);
        COMPAT_MYSTICISM = b.comment("Borrowed skills of Tensura Mysticism (only when that mod is installed).").define("mysticism", true);
        COMPAT_MULTIVERSE = b.comment("Echoes of this mod's Black Clover grimoire magics.").define("multiverse", true);
        BORROW_GAP = b.comment("Ticks between two borrowed casts of one body (a hard cap on the work and the noise).").defineInRange("borrowGapTicks", 40, 10, 1200);
        b.pop();
        b.push("telepathy");
        ALLOW_BROADCAST = b.comment("Thought Communication may be switched to nearby players by the wielder (/multiverse shishou broadcast on). Off by default for each wielder either way.").define("allowBroadcast", true);
        b.pop();
        b.push("sense");
        SENSE_NEUTRALS = b.comment("Magic Sense also marks neutral mobs (default: hostile and neutral). false = hostile only. Players are never marked.").define("markNeutral", true);
        b.pop();
        b.push("feed");
        FEED_PER_CLICK = b.comment("The most items eaten by one click (a left click eats the whole stack up to this, a right click eats one).").defineInRange("feedPerClick", 64, 1, 64);
        FEED_GAP = b.comment("Ticks between two feeding clicks of one player.").defineInRange("feedGapTicks", 4, 1, 100);
        b.pop();
        b.push("skill");
        GRANT_SKILL = b.comment("6.19.0: default false, the sword's modes now live in the Shinso System skill. true = the wielder is also given the separate Tensura Ultimate skill Shishou when he claims the sword and loses it when the sword is no longer his. false = no separate skill is given (the /multiverse shishou cast route still works).").define("grantUltimateSkill", false);
        b.pop();
        b.push("storage");
        STORAGE_ROWS = b.comment("Rows of Stomach, the internal storage (3 = 27 slots, up to 6 = 54).").defineInRange("rows", ShishouRules.STORAGE_ROWS_DEFAULT, 3, 6);
        b.pop();
        b.push("skills");
        for (ShishouSkill s : ShishouSkill.values()) SKILLS.put(s, b.comment(s.english() + " (" + s.romaji() + "): false = the skill does nothing.").define(s.configKey(), true));
        b.pop();
        SPEC = b.build();
    }

    private ShishouConfig() {}

    private static <T> T get(ModConfigSpec.ConfigValue<T> v) {
        try {
            return v.get();
        } catch (IllegalStateException notLoaded) {
            return v.getDefault();
        }
    }

    public static boolean enabled() { return get(ENABLED); }
    public static boolean worldEvent() { return get(WORLD_EVENT); }
    public static int eventDays() { return get(EVENT_DAYS); }
    public static int crystalSkillPercent() { return get(CRYSTAL_SKILL_PERCENT); }
    public static int bearerPermille() { return get(BEARER_PERMILLE); }
    public static boolean releaseEnabled() { return get(RELEASE_ON); }
    public static int releaseScalePercent() { return get(RELEASE_SCALE); }
    public static boolean lockModes() { return get(LOCK_MODES); }
    public static boolean realForms() { return get(REAL_FORMS); }
    public static boolean lockCasts() { return get(CAST_LOCK); }
    public static boolean requireMastery() { return get(REQUIRE_MASTERY); }
    public static boolean wheelOnlyOpen() { return get(WHEEL_ONLY_OPEN); }
    public static boolean loyaltyThrow() { return get(LOYALTY_THROW); }
    public static boolean throwHunts() { return get(THROW_HUNTS); }
    public static boolean swordAi() { return get(SWORD_AI); }
    public static boolean ladyAi() { return get(LADY_AI); }
    public static boolean voice() { return get(VOICE); }
    public static boolean natural() { return get(NATURAL); }
    public static double naturalChance() { return get(NATURAL_CHANCE); }
    public static int dormantKills() { return get(DORMANT_KILLS); }
    public static int dormantDays() { return get(DORMANT_DAYS); }
    public static int reserveDays() { return get(RESERVE_DAYS); }
    public static boolean tkAttacks() { return get(TK_ATTACKS); }

    public static double powerBoost() { return get(POWER_BOOST); }

    /** The cap of one strike, lifted by the power boost. */
    public static double strikeCap() { return get(STRIKE_CAP) * powerBoost(); }
    public static double vibrationShare() { return get(VIBRATION_PCT); }
    public static double flameCap() { return get(FLAME_CAP); }
    public static double lightningCap() { return get(LIGHTNING_CAP); }
    public static double divineCap() { return get(DIVINE_CAP); }
    public static int stealScale() { return get(STEAL_SCALE); }
    public static boolean minionEatsLoot() { return get(MINION_EATS_LOOT); }
    public static boolean minionAutoCast() { return get(MINION_AUTOCAST); }
    public static boolean heldAutoCast() { return get(HELD_AUTOCAST); }
    /** Owner: his reach grows with the bond. One block for every five creatures he has killed, on top of the setting, never past 48. */
    public static int leash() {
        long kills = ShishouData.bound() ? ShishouData.get().record().kills() : 0L;
        return (int) Math.min(48L, minionLeash() + kills / 5L);
    }

    public static int minionLeash() { return get(MINION_LEASH); }
    public static boolean petMode() { return enabled() && get(PET_MODE); }
    public static boolean canonPassives() { return get(CANON_PASSIVES); }
    public static boolean compat() { return enabled() && get(COMPAT); }
    public static int borrowGap() { return get(BORROW_GAP); }

    /** Is the source of a borrowed skill switched on? ({@link ShishouBorrowTable#TENSURA} ...) */
    public static boolean compatSource(String source) {
        if (!compat()) return false;
        return switch (source) {
            case ShishouBorrowTable.TENSURA -> get(COMPAT_TENSURA);
            case ShishouBorrowTable.NIGHTMARES -> get(COMPAT_NIGHTMARES);
            case ShishouBorrowTable.MYSTICISM -> get(COMPAT_MYSTICISM);
            case ShishouBorrowTable.MULTIVERSE -> get(COMPAT_MULTIVERSE);
            default -> false;
        };
    }

    public static boolean allowBroadcast() { return get(ALLOW_BROADCAST); }
    public static boolean senseNeutrals() { return get(SENSE_NEUTRALS); }
    public static boolean patrol() { return get(PATROL); }
    public static boolean flurryBounce() { return get(BOUNCE); }
    public static boolean flurryFast() { return get(FLURRY_FAST); }
    public static boolean feed() { return enabled() && get(FEED); }
    public static boolean grantSkill() { return enabled() && get(GRANT_SKILL); }
    public static int huntRadius() { return get(HUNT_RADIUS); }
    public static int huntScanTicks() { return get(HUNT_SCAN_TICKS); }
    public static int huntExamined() { return get(HUNT_EXAMINED); }
    public static int chargePercent() { return get(CHARGE_PERCENT); }
    public static int startLevel() { return Math.max(ShishouRules.FRESH_LEVEL, get(START_LEVEL)); }
    public static int expPercent() { return get(EXP_PERCENT); }
    /** The damage scale in percent, lifted by the power boost (the attack growth is the part that scales). */
    public static int damagePercent() { return (int) Math.min(1000, Math.round(get(DAMAGE_PERCENT) * powerBoost())); }
    public static int feedPerClick() { return get(FEED_PER_CLICK); }
    public static int feedGap() { return get(FEED_GAP); }
    public static int storageRows() { return ShishouStorageRules.rows(get(STORAGE_ROWS)); }

    /** Is the skill switched on (and Shishou enabled at all)? */
    public static boolean skillOn(ShishouSkill s) { return enabled() && get(SKILLS.get(s)); }
}
