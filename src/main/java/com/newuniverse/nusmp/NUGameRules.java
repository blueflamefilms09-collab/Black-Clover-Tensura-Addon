package com.newuniverse.nusmp;

import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;

/**
 * 0.48: the server config switches that make sense per world are gamerules too, so they can be flipped in game with /gamerule.
 * <ul>
 *   <li><b>Off-by-default features</b> (the boss, its reward, grief, World Tree trees staying, ...): on if the config <i>or</i>
 *       the gamerule is on.</li>
 *   <li><b>On-by-default rules</b> (grimoire rolls, skill evolution, Anti-Magic event-only): on only while both are on, so either
 *       one can switch it off.</li>
 *   <li><b>Numbers</b> (PvP hit cap, spell damage, cooldowns): the gamerule wins once it is changed from its default; until then
 *       the config value is used.</li>
 * </ul>
 * Registered in common setup; before that (and on a client level) the config alone decides.
 */
public final class NUGameRules {
    private NUGameRules() {}

    public static GameRules.Key<GameRules.BooleanValue> ZAGRED_BOSS, KOTODAMA_BOSS_REWARD, GRIEF_BLOCKS, WORLD_TREE_TREES_STAY, GOD_TIER_AFFECTS_PLAYERS, ADMIN_SKILL_TEST, OFA_POSES, HCHH_ICE_BLOCKS, HCHH_HEAT_PENALTY,
            FORBIDDEN_START, ANNOUNCE_THREE_LEAF, GRIMOIRE_ROLLS, SKILL_EVOLUTION, ANTI_MAGIC_EVENT_ONLY, GOD_OF_ORDER, DEVIL_SEVER_ON_KILL, DRAGON_BALL_RANK_WISH, DRAGON_BALLS, SKILL_ANNOUNCE, NEW_ORDER, THREAT_MATCH, EARNED_STAIRS, FOLLOWER_TREES, DUNGEON_NO_FLIGHT, BLACK_CAT_FAST_EVOLVE;
    public static GameRules.Key<GameRules.IntegerValue> DENSITY_OVERRIDE, HCHH_MAX_ICE, PVP_HIT_CAP_PERCENT, SPELL_DAMAGE_PERCENT, SPELL_COOLDOWN_PERCENT, GOKU_SKILL_DROP_PERCENT, OVERSTAY_MINUTES, FLOOR_RENEW_MINUTES;
    static final int PVP_CAP_DEFAULT = 40, DAMAGE_DEFAULT = 100, COOLDOWN_DEFAULT = 60;

    private static GameRules.Key<GameRules.BooleanValue> OWN_RINGS, OFA_ONE_HOLDER;
    private static final java.util.Map<net.minecraft.resources.ResourceLocation, GameRules.Key<GameRules.BooleanValue>> SKILL_SWITCHES = new java.util.LinkedHashMap<>();

    /** "sword_saint" -> "animeMultiverseUseSwordSaint". */
    public static String skillRule(String id) {
        StringBuilder b = new StringBuilder("animeMultiverseUse");
        for (String part : id.split("_")) if (!part.isEmpty()) b.append(Character.toUpperCase(part.charAt(0))).append(part.substring(1));
        return b.toString();
    }

    public static boolean skillOn(Level l, net.minecraft.resources.ResourceLocation skill) {
        var key = SKILL_SWITCHES.get(skill);
        return key == null || rule(l, key, true);
    }

    public static boolean anySkillOff(Level l) {
        for (var key : SKILL_SWITCHES.values()) if (!rule(l, key, true)) return true;
        return false;
    }

    public static java.util.Collection<GameRules.Key<GameRules.BooleanValue>> skillSwitches() { return SKILL_SWITCHES.values(); }

    public static boolean followerTrees(Level l) { return rule(l, FOLLOWER_TREES, true); }
    /** True (default): only one player holds One For All at a time. */
    public static boolean ofaOneHolder(Level l) { return rule(l, OFA_ONE_HOLDER, true); }

    public static boolean ownRings(Level l) { return rule(l, OWN_RINGS, false); }

    public static void init() {
        if (ZAGRED_BOSS != null) return;
        GameRules.Category c = GameRules.Category.MISC;
        ADMIN_SKILL_TEST = GameRules.register("animeMultiverseAdminSkillTest", c, GameRules.BooleanValue.create(false));   // 6.28.0: true = operators get cooldowns cleared and magicule refilled each second (skill testing)
        FOLLOWER_TREES = GameRules.register("animeMultiverseFollowerTrees", c, GameRules.BooleanValue.create(true));   // false = the World-Tree Guardian's tree of real blocks does not grow (its light still does)
        SKILL_ANNOUNCE = GameRules.register("animeMultiverseSkillAnnounce", c, GameRules.BooleanValue.create(true));   // 6.58.0: true = every player is told when someone first acquires an OP skill (skill.OpSkills)
        ZAGRED_BOSS = GameRules.register("animeMultiverseZagredBoss", c, GameRules.BooleanValue.create(false));
        KOTODAMA_BOSS_REWARD = GameRules.register("animeMultiverseKotodamaBossReward", c, GameRules.BooleanValue.create(false));
        GRIEF_BLOCKS = GameRules.register("animeMultiverseGriefBlocks", c, GameRules.BooleanValue.create(false));
        WORLD_TREE_TREES_STAY = GameRules.register("animeMultiverseWorldTreeTreesStay", c, GameRules.BooleanValue.create(false));
        GOD_TIER_AFFECTS_PLAYERS = GameRules.register("animeMultiverseGodTierAffectsPlayers", c, GameRules.BooleanValue.create(false));
        FORBIDDEN_START = GameRules.register("animeMultiverseForbiddenStart", c, GameRules.BooleanValue.create(false));
        ANNOUNCE_THREE_LEAF = GameRules.register("animeMultiverseAnnounceThreeLeaf", c, GameRules.BooleanValue.create(false));
        GRIMOIRE_ROLLS = GameRules.register("animeMultiverseGrimoireRolls", c, GameRules.BooleanValue.create(true));
        SKILL_EVOLUTION = GameRules.register("animeMultiverseSkillEvolution", c, GameRules.BooleanValue.create(true));
        ANTI_MAGIC_EVENT_ONLY = GameRules.register("animeMultiverseAntiMagicEventOnly", c, GameRules.BooleanValue.create(true));
        GOD_OF_ORDER = GameRules.register("animeMultiverseGodOfOrder", c, GameRules.BooleanValue.create(true));                    // 1.68.0: false = the God of Order never appears (no visits, no taking of duplicates)
        DEVIL_SEVER_ON_KILL = GameRules.register("animeMultiverseDevilSeverOnKill", c, GameRules.BooleanValue.create(true));                  // devil contracts phase 2: killing a fellow holder of the same shared devil severs that contract for good
        DRAGON_BALL_RANK_WISH = GameRules.register("animeMultiverseDragonBallRankWish", c, GameRules.BooleanValue.create(true));   // 5.42.0: false = no Dragon Ball wish touches a Magic Knight rank (the road to the Wizard King)
        DRAGON_BALLS = GameRules.register("animeMultiverseDragonBalls", c, GameRules.BooleanValue.create(true));   // 5.42.1: false = every Dragon Ball system is off (no summoning, no wishes, no scatter)
        GOKU_SKILL_DROP_PERCENT = GameRules.register("animeMultiverseGokuSkillDropPercent", c, GameRules.IntegerValue.create(12));   // CC Goku: percent chance, once per player per kill, that one Dragon Ball character skill is learned (0 = never, 100 = always)
        DENSITY_OVERRIDE = GameRules.register("animeMultiverseDensityOverride", c, GameRules.IntegerValue.create(0));          // 6.42.0: 0 = mana density follows the place; 1-6 = every system that asks for a density gets this one (testing, servers)
        PVP_HIT_CAP_PERCENT = GameRules.register("animeMultiversePvpHitCapPercent", c, GameRules.IntegerValue.create(PVP_CAP_DEFAULT));
        SPELL_DAMAGE_PERCENT = GameRules.register("animeMultiverseSpellDamagePercent", c, GameRules.IntegerValue.create(DAMAGE_DEFAULT));
        SPELL_COOLDOWN_PERCENT = GameRules.register("animeMultiverseSpellCooldownPercent", c, GameRules.IntegerValue.create(COOLDOWN_DEFAULT));
        OFA_ONE_HOLDER = GameRules.register("animeMultiverseOneForAllOneHolder", c, GameRules.BooleanValue.create(true));
        OFA_POSES = GameRules.register("animeMultiverseOneForAllPoses", c, GameRules.BooleanValue.create(true));   // false = no body moves, as before
        HCHH_ICE_BLOCKS = GameRules.register("animeMultiverseHchhIceBlocks", c, GameRules.BooleanValue.create(true));   // false = Half-Cold Half-Hot places no real ice
        HCHH_HEAT_PENALTY = GameRules.register("animeMultiverseHchhHeatPenalty", c, GameRules.BooleanValue.create(true));   // false = no effects in the cold and hot zones
        HCHH_MAX_ICE = GameRules.register("animeMultiverseHchhMaxIce", c, GameRules.IntegerValue.create(2000));   // real ice blocks on the whole server
        NEW_ORDER = GameRules.register("animeMultiverseNewOrder", c, GameRules.BooleanValue.create(true));   // New Order / Themis: false = the skills do nothing (the server setting newOrder must be on too)
        THREAT_MATCH = GameRules.register("animeMultiverseThreatMatch", c, GameRules.BooleanValue.create(true));   // 7.27.0: false = dungeon monsters are the same for every player (the server setting threatMatch.enabled must be on too)
        EARNED_STAIRS = GameRules.register("animeMultiverseEarnedStairs", c, GameRules.BooleanValue.create(true));   // 7.34.0: false = dungeon stairs are never sealed (the server setting noSkipping.earnedStairs must be on too)
        OWN_RINGS = GameRules.register("animeMultiverseOwnRingsFirstPerson", c, GameRules.BooleanValue.create(false));   // true = you see the rings of your own orders round you in first person
        for (var skill : com.newuniverse.nusmp.skill.NUSkills.SKILLS.getEntries()) {                            // one switch a skill; grimoires get theme rules later
            String id = skill.getId().getPath();
            if (id.startsWith("book_") || id.startsWith("grimoire") || id.startsWith("page_") || id.startsWith("merged_") || id.equals("new_order") || com.newuniverse.nusmp.skill.BlackCatSkills.namesTrait(id) || com.newuniverse.nusmp.skill.SaiyanTraitSkills.ALL.containsKey(id) || com.newuniverse.nusmp.skill.SaiyanMoveSkill.ALL.containsKey(id) || com.newuniverse.nusmp.skill.SaiyanSignatureSkill.ALL.containsKey(id)) continue;   // merged_* = retired grimoires; New Order has animeMultiverseNewOrder; the Black Cat instincts and the Saiyan race skills only name traits (server setting traits)
            SKILL_SWITCHES.put(skill.getId(), GameRules.register(skillRule(id), c, GameRules.BooleanValue.create(true)));
        }
        DUNGEON_NO_FLIGHT = GameRules.register("animeMultiverseDungeonNoFlight", c, GameRules.BooleanValue.create(true));   // 7.34.0: false = players may fly in the Mega-Dungeon (the server setting noSkipping.noFlight must be on too)
        OVERSTAY_MINUTES = GameRules.register("animeMultiverseOverstayMinutes", c, GameRules.IntegerValue.create(15));   // 7.36.0: minutes on one dungeon floor until the Juggernaut comes (0 = never; the server setting noSkipping.overstayBoss must be on too)
        FLOOR_RENEW_MINUTES = GameRules.register("animeMultiverseFloorRenewMinutes", c, GameRules.IntegerValue.create(30));   // 7.50.0: the one shared dungeon: minutes until a floor is fresh again (0 = never)
        BLACK_CAT_FAST_EVOLVE = GameRules.register("animeMultiverseBlackCatFastEvolve", c, GameRules.BooleanValue.create(false));   // true = every Black Cat evolution need is a tenth (testing)
    }

    /** The server's mana density override (0 = none, else 1-6). */
    public static int densityOverride(Level level) {
        if (DENSITY_OVERRIDE == null || level == null || level.isClientSide) return 0;
        return Math.max(0, Math.min(6, level.getGameRules().getInt(DENSITY_OVERRIDE)));
    }

    private static boolean rule(Level level, GameRules.Key<GameRules.BooleanValue> key, boolean fallback) {
        if (key == null || level == null || level.isClientSide) return fallback;
        return level.getGameRules().getBoolean(key);
    }

    private static int number(Level level, GameRules.Key<GameRules.IntegerValue> key, int def, int config) {
        if (key == null || level == null || level.isClientSide) return config;
        int g = level.getGameRules().getInt(key);
        return g != def ? g : config;
    }

    // ---------------------------------------------------------------- off by default: config OR gamerule
    public static boolean zagredBoss(Level l) { return NUConfig.ZAGRED_BOSS_ENABLED.get() || rule(l, ZAGRED_BOSS, false); }
    public static boolean kotodamaBossReward(Level l) { return NUConfig.KOTODAMA_BOSS_REWARD.get() || rule(l, KOTODAMA_BOSS_REWARD, false); }
    public static boolean griefBlocks(Level l) { return NUConfig.GRIEF.get() || rule(l, GRIEF_BLOCKS, false); }
    public static boolean worldTreeTreesStay(Level l) { return NUConfig.WORLD_TREE_PERMANENT.get() || rule(l, WORLD_TREE_TREES_STAY, false); }
    public static boolean godTierAffectsPlayers(Level l) { return NUConfig.GOD_TIER_AFFECTS_PLAYERS.get() || rule(l, GOD_TIER_AFFECTS_PLAYERS, false); }
    public static boolean forbiddenStart(Level l) { return !com.newuniverse.nusmp.grimoire.CanonLeaves.on() && (NUConfig.ALLOW_FORBIDDEN_START.get() || rule(l, FORBIDDEN_START, false)); }   // canon leaves: the five-leaf is devil-bound, never a starting roll
    public static boolean announceThreeLeaf(Level l) { return NUConfig.ANNOUNCE_THREE_LEAF.get() || rule(l, ANNOUNCE_THREE_LEAF, false); }

    // ---------------------------------------------------------------- on by default: config AND gamerule
    public static boolean grimoireRolls(Level l) { return NUConfig.GRIMOIRE_ENABLED.get() && rule(l, GRIMOIRE_ROLLS, true); }
    public static boolean skillEvolution(Level l) { return NUConfig.EVOLUTION_ENABLED.get() && rule(l, SKILL_EVOLUTION, true); }
    public static boolean blackCatFastEvolve(Level l) { return rule(l, BLACK_CAT_FAST_EVOLVE, false); }
    public static boolean dragonBalls(Level l) { return rule(l, DRAGON_BALLS, true); }
    public static boolean newOrder(Level l) { return rule(l, NEW_ORDER, true); }
    public static boolean threatMatch(Level l) { return rule(l, THREAT_MATCH, true); }
    public static boolean earnedStairs(Level l) { return rule(l, EARNED_STAIRS, true); }

    public static int overstayMinutes(Level l) { return OVERSTAY_MINUTES == null ? 15 : l.getGameRules().getInt(OVERSTAY_MINUTES); }
    public static int floorRenewMinutes(Level l) { return FLOOR_RENEW_MINUTES == null ? 30 : Math.max(0, l.getGameRules().getInt(FLOOR_RENEW_MINUTES)); }
    public static boolean dungeonNoFlight(Level l) { return rule(l, DUNGEON_NO_FLIGHT, true); }
    public static boolean dragonBallRankWish(Level l) { return rule(l, DRAGON_BALL_RANK_WISH, true); }
    public static boolean antiMagicEventOnly(Level l) { return NUConfig.ANTI_MAGIC_EVENT_ONLY.get() && rule(l, ANTI_MAGIC_EVENT_ONLY, true); }

    /** 1.68.0: may the God of Order appear (and the Order enforce the one-world relics)? The gamerule {@code animeMultiverseGodOfOrder}, default true. */
    public static boolean godOfOrder(Level l) { return rule(l, GOD_OF_ORDER, true); }

    /** Devil contracts phase 2: does a holder who kills another holder of the same shared devil sever that contract? The gamerule {@code animeMultiverseDevilSeverOnKill}, default true (the server setting {@code devilPhase2.sever.enabled} must be on too). */
    public static boolean devilSeverOnKill(Level l) { return rule(l, DEVIL_SEVER_ON_KILL, true); }

    // ---------------------------------------------------------------- numbers: the gamerule once changed, else the config
    /** The most one addon spell hit can take from a player, as a share of their max health (0..1). */
    public static double pvpHitCap(Level l) { return number(l, PVP_HIT_CAP_PERCENT, PVP_CAP_DEFAULT, NUConfig.PVP_HIT_CAP_PERCENT.get()) / 100.0; }
    /** Global addon spell damage factor. */
    public static double spellDamage(Level l) { return number(l, SPELL_DAMAGE_PERCENT, DAMAGE_DEFAULT, NUConfig.SPELL_DAMAGE_PERCENT.get()) / 100.0; }
    /** The cooldown factor for tooltips (client side, maybe before any server config is loaded). */
    public static double cooldownShown() {
        try { return NUConfig.SPELL_COOLDOWN_PERCENT.get() / 100.0; } catch (RuntimeException notLoaded) { return COOLDOWN_DEFAULT / 100.0; }
    }

    /** Global cooldown factor for grimoire pages, magic weapons and Kotodama words (0.6 = 40% shorter). */
    public static double spellCooldown(Level l) { return number(l, SPELL_COOLDOWN_PERCENT, COOLDOWN_DEFAULT, NUConfig.SPELL_COOLDOWN_PERCENT.get()) / 100.0; }
}
