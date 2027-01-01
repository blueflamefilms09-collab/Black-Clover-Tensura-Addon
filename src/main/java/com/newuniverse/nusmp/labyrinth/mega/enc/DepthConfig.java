package com.newuniverse.nusmp.labyrinth.mega.enc;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Why: server config of the depth rule, {@code anime_multiverse/labyrinth-mega-depth-server.toml}, section {@code [depth]}. Its own file so the rule can be retuned or switched off without touching the
 * Dungeon Master's switches: a server that finds the deep floors too hard turns {@code strengthScale} down, one that wants the old dumb mobs turns {@code smarts} off, and neither has to
 * touch the encounter tables. Plain {@code define} / {@code defineInRange} only (a list-validated value throws while the server is loading), read through {@link #get}.
 */
public final class DepthConfig {
    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.BooleanValue ENABLED, STRENGTH, SMARTS, DROPS, HIT_CAP;
    public static final ModConfigSpec.DoubleValue EASE, HIT_CAP_SHARE, BOSS_HIT_CAP_SHARE, STRENGTH_SCALE, SHARE_ALREADY_SCALED, DROP_ROLLS_MAX, DROP_COUNT_MAX, DROP_LUCK_MAX, XP_MAX, DROP_SCALE;
    public static final ModConfigSpec.ConfigValue<String> MIND_FLOORS;
    public static final ModConfigSpec.BooleanValue BALANCE_LOG;          // 7.26.0: the balance log (BalanceLog)
    public static final ModConfigSpec.IntValue BALANCE_LOG_MAX_MB;

    public static final ModConfigSpec.BooleanValue THREAT_MATCH;         // 7.27.0: Threat Match (ThreatMatchEvents)
    public static final ModConfigSpec.DoubleValue MATCH_SHARE, MATCH_HEALTH_CAP, MATCH_DAMAGE_SHARE, MATCH_DAMAGE_CAP, MATCH_DROP_SHARE, MATCH_GUARD_EP, MATCH_EP_PER_FLOOR;

    public static final ModConfigSpec.BooleanValue GUARANTEED_SQUADS, ELITES, KEY_EVERY_FLOOR, EARNED_STAIRS, NO_FLIGHT, OVERSTAY, PATHS, PATHS_EVERY_FLOOR, PATH_HALL, FLOOR_TWISTS;   // 7.34.0: no skipping (goal.DungeonGoals, goal.DungeonFlight, lockdown.GuaranteedSquads, FloorElite)
    public static final ModConfigSpec.DoubleValue ELITE_HEALTH, ELITE_DAMAGE, PATH_WEAK_HEALING, PATH_WATCHED;
    public static final ModConfigSpec.IntValue STAIRS_MINUTES, KEY_MOVES, OVERSTAY_MAX;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        b.push("depth");
        ENABLED = b.comment("The depth rule: every hostile mob born in the Mega-Dungeon gets stronger and smarter the further its floor is from the Hub (up or down, equally). false = mobs are as they were before 1.89.0.")
                .define("enabled", true);
        STRENGTH = b.comment("Stronger: health, damage, speed, armour, knockback resistance and follow range grow with the depth (saturating curves, see docs/labyrinth/depth.md).")
                .define("strength", true);
        SMARTS = b.comment("Smarter: the mob gets a mind level from the depth (0 to 6) and one more behaviour for each level: memory, alarm, flanking, regrouping, closing down kiters, hunting the weakest.")
                .define("smarts", true);
        STRENGTH_SCALE = b.comment("Multiplies every strength bonus. 1.0 = as designed, 0.5 = half as strong, 2.0 = twice.")
                .defineInRange("strengthScale", 1.0, 0.0, 5.0);
        SHARE_ALREADY_SCALED = b.comment("Mobs of the Dungeon Master and the Mob Foundry already scale with the floor by their own rules. This is the share of the depth bonus they get on top (0 = none, 1 = all).")
                .defineInRange("shareForScaledMobs", 0.5, 0.0, 1.0);
        EASE = b.comment("5.28.0: overall ease of the dungeon: multiplies EVERY strength bonus of a dungeon mob (the depth rule above and the Dungeon Master's per-threat-level scaling). 0.5 (default) = half the bonuses, 1.0 = exactly as before 5.28.0, 0 = no bonus at all.")
                .defineInRange("dungeonEase", 0.5, 0.0, 2.0);
        HIT_CAP = b.comment("5.28.0: a single hit of a dungeon monster on a player never takes more than a share of that player's maximum health (so a strong mob cannot kill a high-EP player in one or two hits). false = no cap, as before.")
                .define("hitCapEnabled", true);
        HIT_CAP_SHARE = b.comment("The most of a player's maximum health one hit of an ordinary dungeon monster may take.")
                .defineInRange("hitCapShare", 0.30, 0.05, 1.0);
        BOSS_HIT_CAP_SHARE = b.comment("The same for a boss (they may hit harder).")
                .defineInRange("bossHitCapShare", 0.50, 0.05, 1.0);
        MIND_FLOORS = b.comment("The six depths at which the mind level goes up by one, comma separated and strictly rising. A bad list falls back to 6,16,40,100,250,500.")
                .define("mindFloors", DepthRules.DEFAULT_MIND_FLOORS);
        DROPS = b.comment("Better drops: the deeper the floor, the more extra rolls of the mob's own loot table, the bigger every stack, the luckier those rolls and the more experience a kill gives (coins and equipment already scale with depth by their own rules and are not touched). Needs a player kill.")
                .define("drops", true);
        DROP_ROLLS_MAX = b.comment("The most extra rolls of the mob's loot table at the limit of depth (reached slowly: about half of it at floor 200).")
                .defineInRange("dropRollsMax", DepthDropRules.DEFAULTS.rollsMax(), 0.0, 20.0);
        DROP_COUNT_MAX = b.comment("The most that is added to every dropped stack at the limit of depth (1.0 = twice as many).")
                .defineInRange("dropCountMax", DepthDropRules.DEFAULTS.countMax(), 0.0, 10.0);
        DROP_LUCK_MAX = b.comment("The most Luck added to the extra rolls at the limit of depth.")
                .defineInRange("dropLuckMax", DepthDropRules.DEFAULTS.luckMax(), 0.0, 20.0);
        XP_MAX = b.comment("The most that is added to the experience of a kill at the limit of depth (3.0 = four times as much).")
                .defineInRange("xpMax", DepthDropRules.DEFAULTS.xpMax(), 0.0, 20.0);
        DROP_SCALE = b.comment("Multiplies all four of the drop ceilings above. 0 = the deep floors drop what the shallow ones do.")
                .defineInRange("dropScale", DepthDropRules.DEFAULTS.scale(), 0.0, 10.0);
        BALANCE_LOG = b.comment("The balance log: records kills, damage taken, deaths and time per floor into <world>/anime_multiverse/balance_log.csv. It changes no game number. false = nothing is recorded.")
                .define("balanceLog", true);
        BALANCE_LOG_MAX_MB = b.comment("The balance log stops writing when its file is bigger than this many megabytes.")
                .defineInRange("balanceLogMaxMb", 20, 1, 1000);
        b.pop();
        ThreatMatch.Params m = ThreatMatch.Params.DEFAULTS;
        b.push("threatMatch");
        THREAT_MATCH = b.comment("Threat Match: dungeon monsters (not bosses) last longer against a party that is stronger than the floor, hit a player who is stronger than the floor harder, and drop more. It only goes up. false = every player meets the same monsters, as before 7.27.0. Also a game rule: animeMultiverseThreatMatch.")
                .define("enabled", true);
        MATCH_GUARD_EP = b.comment("A player with this much EP or less is never matched, on any floor.")
                .defineInRange("guardEp", m.guardEp(), 1000.0, 1.0e9);
        MATCH_EP_PER_FLOOR = b.comment("The EP a floor is made for is this times its number (floor 10 = 10,000 EP).")
                .defineInRange("epPerFloor", m.epPerFloor(), 1.0, 1.0e7);
        MATCH_SHARE = b.comment("How much of the difference in power becomes monster toughness (1.0 = all of it, 0 = none).")
                .defineInRange("share", m.share(), 0.0, 2.0);
        MATCH_HEALTH_CAP = b.comment("The most times longer a matched monster can last.")
                .defineInRange("healthCap", m.healthCap(), 1.0, 100.0);
        MATCH_DAMAGE_SHARE = b.comment("How much of the difference in power becomes monster damage. The single-hit ceiling (hitCapShare) still has the last word.")
                .defineInRange("damageShare", m.damageShare(), 0.0, 2.0);
        MATCH_DAMAGE_CAP = b.comment("The most times harder a matched monster can hit.")
                .defineInRange("damageCap", m.damageCap(), 1.0, 20.0);
        MATCH_DROP_SHARE = b.comment("Extra rolls of the monster's loot table for each +100% toughness.")
                .defineInRange("dropShare", m.dropShare(), 0.0, 5.0);
        b.pop();
        b.push("noSkipping");
        GUARANTEED_SQUADS = b.comment("7.34.0: every floor has a fixed number of rooms (3 on floors 1-10, up to 7 past floor 700) that always hold a monster squad. false = squads by chance only, as before.")
                .define("guaranteedSquads", true);
        ELITES = b.comment("Some of those squads (1 on floors 1-10, up to 4 past floor 400) are led by an elite. false = elites only from the Mob Foundry's elite tier on (floor 401), as before.")
                .define("elitesFromFloor1", true);
        ELITE_HEALTH = b.comment("How many times longer an elite lasts than the same monster (its health bar goes down that much slower).")
                .defineInRange("eliteHealth", 2.5, 1.0, 20.0);
        ELITE_DAMAGE = b.comment("How many times harder an elite hits. The single-hit ceiling (hitCapShare) still has the last word.")
                .defineInRange("eliteDamage", 1.3, 1.0, 10.0);
        EARNED_STAIRS = b.comment("The stairs to the next floor stay sealed until the floor's goal is done (not on boss floors; the way back is always free). false = free stairs, as before. The game rule animeMultiverseEarnedStairs must be on too.")
                .define("earnedStairs", true);
        STAIRS_MINUTES = b.comment("Sealed stairs open by themselves after the party has spent this many minutes on the floor.")
                .defineInRange("stairsOpenAfterMinutes", 10, 1, 120);
        KEY_EVERY_FLOOR = b.comment("Every floor with sealed stairs asks for its Floor Key, on top of the floor's other goal. false = the key is one of the four goals a floor may ask for, as before.")
                .define("keyOnEveryFloor", true);
        KEY_MOVES = b.comment("The Floor Key moves to another room after this many minutes (never while somebody stands within 16 blocks of it). 0 = it stays where it is, as before.")
                .defineInRange("keyMovesEveryMinutes", 2, 0, 60);
        NO_FLIGHT = b.comment("Players cannot fly in the Mega-Dungeon (creative and spectator can). false = flying is allowed, as before. The game rule animeMultiverseDungeonNoFlight must be on too.")
                .define("noFlight", true);
        FLOOR_TWISTS = b.comment("Every ten floors play by one extra rule, told by a sign on the first of them (Sealed Halls, Restless Key, Crowned Packs, Vengeance, Bloodthirst). false = no such rules, as before.")
                .define("floorTwists", true);
        PATHS = b.comment("Safe, hard and cursed paths: on the stairs down from a boss floor a player picks a modification for the floors up to the next boss. Hard and cursed ones put an elite in every squad, more gear in chests, give luck, melee damage and armour, and a penalty. false = one plain way down, as before.")
                .define("paths", true);
        PATHS_EVERY_FLOOR = b.comment("true = the question comes on every floor and counts for one floor, as before 7.90.0. false = only after a boss floor.")
                .define("pathsEveryFloor", false);
        PATH_HALL = b.comment("The choice of a path opens Veldanava's hall. false = lines to click in chat, with 15 seconds to choose.")
                .define("pathHallScreen", true);
        PATH_WEAK_HEALING = b.comment("The penalty of a hard path: all healing is this much weaker (0.25 = a quarter less).")
                .defineInRange("pathWeakerHealing", 0.25, 0.0, 1.0);
        PATH_WATCHED = b.comment("The curse of being watched: monsters notice the player from this many times as far.")
                .defineInRange("pathWatchedRange", 1.5, 1.0, 4.0);
        OVERSTAY = b.comment("The Overstay Boss: a party that stays too long on one floor (1 to 100) is warned twice and then hunted by the Juggernaut. false = nobody comes. The game rule animeMultiverseOverstayMinutes sets the minutes (0 = off).")
                .define("overstayBoss", true);
        OVERSTAY_MAX = b.comment("How many Juggernauts the Overstay Boss may have out on the whole server at once. A party whose time is up while all are out waits for a free one, longest wait first.")
                .defineInRange("overstayMaxAlive", 6, 1, 32);
        b.pop();
        SPEC = b.build();
    }

    private DepthConfig() {}

    /** The drop ceilings as the rules take them. */
    public static DepthDropRules.Params dropParams() {
        return new DepthDropRules.Params(get(DROP_ROLLS_MAX), get(DROP_COUNT_MAX), get(DROP_LUCK_MAX), get(XP_MAX), get(DROP_SCALE));
    }

    /** The value, or its default while the config is not loaded yet. */
    public static <T> T get(ModConfigSpec.ConfigValue<T> v) {
        try { return v.get(); } catch (IllegalStateException notLoaded) { return v.getDefault(); }
    }
}
