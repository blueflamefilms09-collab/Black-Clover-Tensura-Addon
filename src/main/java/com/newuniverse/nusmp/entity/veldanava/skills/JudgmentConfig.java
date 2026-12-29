package com.newuniverse.nusmp.entity.veldanava.skills;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Server config of the Veldanava ultimate skills: world/serverconfig/anime_multiverse/veldanava-skills-server.toml. Everything here changes gameplay, so it is a SERVER setting; how the card screen
 * looks is not configurable. Each call reads the default when the config is not loaded yet (a unit test, the first tick of a server).
 */
public final class JudgmentConfig {
    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.BooleanValue ENABLED, REWARD_SCREEN, EXECUTE_PLAYERS, EXECUTE_BOSSES, POCKET_DIMENSION, STRICT_GOVERNANCE, WINGS_FLIGHT, SOLOMON_TERRAIN, SOLOMON_REPLAY, SOLOMON_BYPASS, HERCULES_TERRAIN, HERCULES_BREAK, HERCULES_SHOCKWAVE, HERCULES_UPGRADES, MASTER_TOGGLE, CROUCH_REQUIRED, EXTRA_ABILITIES, EP_SCALING, SANDALPHON_UPGRADES, ISRAFIL_UPGRADES, JIBRIL_UPGRADES, SOLOMON_UPGRADES;
    public static final ModConfigSpec.DoubleValue COST_SCALE, COOLDOWN_SCALE, EP_SCALING_CAP, DEBT_DAMAGE, FINAL_CAP, ACTIVE_DAMAGE_CAP;
    public static final ModConfigSpec.IntValue DEBT_MAX, FIELDS_PER_PLAYER, FIELDS_TOTAL;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        b.push("veldanava_skills");
        ENABLED = b.comment("false = the Veldanava ultimate skills (Sandalphon, ...) do nothing when used, and the Judgment effects are harmless. The skill itself stays learned.")
                .define("enabled", true);
        REWARD_SCREEN = b.comment("true = the Will of the Creator offers the five ultimate skills on a card screen (one skill, once in a player's life). false = it offers the three attribute boons of 3.11 in chat, as before.")
                .define("rewardScreen", true);
        COST_SCALE = b.comment("Multiplier of every Magicule cost of the Veldanava skills (1 = the cost in the skill description, 0 = free).")
                .defineInRange("costScale", 1.0, 0.0, 10.0);
        COOLDOWN_SCALE = b.comment("Multiplier of every cooldown of the Veldanava skills (1 = the cooldown in the skill description: the normal one, or the shorter one once the skill is mastered; 0 = no cooldowns).")
                .defineInRange("cooldownScale", 1.0, 0.0, 10.0);
        DEBT_DAMAGE = b.comment("Damage (HP) one stack of Temporal Debt is worth when it is detonated, before the multiplier of the skill that detonates it.")
                .defineInRange("debtDamage", 20.0, 0.0, 10000.0);
        FINAL_CAP = b.comment("The most damage one Final Judgment can deal to a mob (a player is limited by the Balance Law's per-hit cap on top).")
                .defineInRange("finalJudgmentCap", 50000.0, 1.0, 1.0E7);
        ACTIVE_DAMAGE_CAP = b.comment("The most damage one press of a Sandalphon active (Bullet, Cleave, a field pulse) can deal to a mob before the Balance Law.")
                .defineInRange("activeDamageCap", 4000.0, 1.0, 1.0E6);
        EXECUTE_PLAYERS = b.comment("Condemnation executes a PLAYER who falls below 20% health (default since 3.14.0). false = a player is dealt the damage of a hit instead (the Balance Law's no-one-shot rule).")
                .define("executePlayers", true);
        EXECUTE_BOSSES = b.comment("Condemnation executes a boss (the c:bosses tag or a very large health pool) who falls below 20% health. false = a boss takes a hit of 10% of its maximum health instead.")
                .define("executeBosses", false);
        POCKET_DIMENSION = b.comment("true = Dimensional Labyrinth (Israfil) pulls its target into a pocket dimension, an ever-shifting maze (default since 3.14.0). false = the old cage of walls round the target, as in the first 3.14.0 builds. A boss is always caged, never pulled in.")
                .define("pocketDimension", true);
        STRICT_GOVERNANCE = b.comment("true = Jibril's Strict Governance doubles the cooldowns of the skills and spells of enemy players within 30 blocks (default since 3.15.0). false = the toggle does nothing, so no player's cooldowns are ever touched by another player's skill.")
                .define("strictGovernance", true);
        WINGS_FLIGHT = b.comment("true = Jibril's Wings of Revelation give creative-style flight and a faster flight speed (default since 3.15.0). false = the wings only dodge blows in the air and are drawn, they give no flight.")
                .define("wingsFlight", true);
        DEBT_MAX = b.comment("The most Temporal Debt stacks one creature can carry.")
                .defineInRange("debtMax", 200, 1, 1000);
        FIELDS_PER_PLAYER = b.comment("The most damage fields (Verdict of Ruin) one player can keep up at once; a new one replaces the oldest.")
                .defineInRange("fieldsPerPlayer", 2, 1, 8);
        FIELDS_TOTAL = b.comment("The most damage fields of all players together on the server.")
                .defineInRange("fieldsTotal", 24, 1, 256);
        SOLOMON_TERRAIN = b.comment("true = Solomon's The 72 Pillars dig craters in the ground (a few blocks a pillar, at most 600 a cast, never in the Dungeon, never with the mobGriefing rule off; default since 3.18.0). false = the pillars only hurt, the ground is left alone.")
                .define("solomonTerrainDamage", true);
        SOLOMON_REPLAY = b.comment("true = Solomon's Grand Spell Copy and Spell Chain replay grimoire spells for free (default since 3.18.0). false = both are refused, so no spell is ever cast by anyone but its caster.")
                .define("solomonSpellReplay", true);
        SOLOMON_BYPASS = b.comment("true = Solomon's Omnipotent Magic makes the owner's magic blows ignore armour and resistances (limited by the Balance Law; default since 3.18.0). false = the toggle only gives the foresight and the presence sense.")
                .define("solomonMagicBypass", true);
        HERCULES_TERRAIN = b.comment("true = Hercules' Earth-Shattering Tremor, Devastating Throw (a chunk of ground and the place it lands) dig craters (at most 240 blocks a tremor, 60 a throw, never in the Dungeon, never with the mobGriefing rule off; default since 3.19.0). false = they only hurt, the ground is left alone and no chunk can be lifted.")
                .define("herculesTerrainDamage", true);
        HERCULES_BREAK = b.comment("true = Hercules' God of Strength breaks any block of hardness up to 50 in one hit (never in the Dungeon; default since 3.19.0). false = the owner mines at the normal speed.")
                .define("herculesBlockBreak", true);
        HERCULES_SHOCKWAVE = b.comment("true = Hercules' God of Strength throws a shockwave from every melee hit that hurts up to six more enemies within 3 blocks (default since 3.19.0). false = a melee hit hurts only the one it lands on.")
                .define("herculesShockwave", true);
        HERCULES_UPGRADES = b.comment("true = Hercules has the abilities of 3.20.0: Tremor's aftershock, the crush of Titan's Grip, the thunder of Battle Roar and Invictus' second wind. false = the abilities of 3.19.0, without them.")
                .define("herculesUpgrades", true);
        MASTER_TOGGLE = b.comment("true = the four passives of every Veldanava ultimate skill sit under Tensura's own ON/OFF toggle of the skill (ON = all four on together, OFF = all four off) and leave the mode wheel (default since 3.20.0). false = the old wheel, one toggle mode for each passive.")
                .define("masterToggle", true);
        SANDALPHON_UPGRADES = b.comment("true = Sandalphon has the abilities of 3.21.0: the Bullet's shattered boons, the Edict's decree (it hurts), the Cleave's debt bonus and falling guillotine, and the last toll of Verdict of Ruin. false = the abilities of 3.20.0, without them.")
                .define("sandalphonUpgrades", true);
        ISRAFIL_UPGRADES = b.comment("true = Israfil has the abilities of 3.22.0: the Grand Trumpet's blast, the shear of Coordinate Shift and the last implosion of Spatial Collapse. false = the abilities of 3.21.0, without them.")
                .define("israfilUpgrades", true);
        JIBRIL_UPGRADES = b.comment("true = Jibril has the abilities of 3.23.0: Judgment of Heaven smites the unholy, Heavenly Purge burns them, the Holy Shackles bite and the Kingdom of God wears its enemies down. false = the abilities of 3.22.0, without them.")
                .define("jibrilUpgrades", true);
        SOLOMON_UPGRADES = b.comment("true = Solomon has the abilities of 3.24.0: Arcane Convergence bursts back at the foes near you, Mana Zone Erasure's backlash hurts the casters, and the Realm of Magic wears its enemies down. false = the abilities of 3.23.0, without them.")
                .define("solomonUpgrades", true);
        CROUCH_REQUIRED = b.comment("true = the old rule: the crouch + press abilities (Condemnation, Guillotine Cleave, ...) need the player to crouch. false = they are plain presses (default since 5.82.0).")
                .define("crouchRequired", false);
        EXTRA_ABILITIES = b.comment("true = every Veldanava ultimate skill has three more press abilities at the end of its wheel (default since 5.82.0). false = the wheel of 5.81.0.")
                .define("extraAbilities", true);
        EP_SCALING = b.comment("true = Hercules' blows, the damage of every Veldanava active and the healing of Jibril and Hercules grow with the owner's EP (default since 5.84.0). false = no EP growth.")
                .define("epScaling", true);
        EP_SCALING_CAP = b.comment("The most those effects can grow with EP, as a multiplier (2 = at most double; 1 = no growth). It is reached at about 100,000 EP with the default 2.")
                .defineInRange("epScalingCap", 2.0, 1.0, 10.0);
        b.pop();
        SPEC = b.build();
    }

    private JudgmentConfig() {}

    public static boolean enabled() { return get(ENABLED); }

    public static boolean rewardScreen() { return get(REWARD_SCREEN); }

    public static double costScale() { return get(COST_SCALE); }

    public static double cooldownScale() { return get(COOLDOWN_SCALE); }

    public static double debtDamage() { return get(DEBT_DAMAGE); }

    public static double finalCap() { return get(FINAL_CAP); }

    public static double activeCap() { return get(ACTIVE_DAMAGE_CAP); }

    public static boolean executePlayers() { return get(EXECUTE_PLAYERS); }

    public static boolean executeBosses() { return get(EXECUTE_BOSSES); }

    public static boolean pocketDimension() { return get(POCKET_DIMENSION); }

    public static boolean strictGovernance() { return get(STRICT_GOVERNANCE); }

    public static boolean wingsFlight() { return get(WINGS_FLIGHT); }

    public static boolean solomonTerrain() { return get(SOLOMON_TERRAIN); }

    public static boolean solomonReplay() { return get(SOLOMON_REPLAY); }

    public static boolean solomonBypass() { return get(SOLOMON_BYPASS); }

    public static boolean herculesTerrain() { return get(HERCULES_TERRAIN); }

    public static boolean herculesBreak() { return get(HERCULES_BREAK); }

    public static boolean herculesShockwave() { return get(HERCULES_SHOCKWAVE); }

    public static boolean herculesUpgrades() { return get(HERCULES_UPGRADES); }

    public static boolean epScaling() { return get(EP_SCALING); }

    public static double epScalingCap() { return get(EP_SCALING_CAP); }

    public static boolean crouchRequired() { return get(CROUCH_REQUIRED); }

    public static boolean extraAbilities() { return get(EXTRA_ABILITIES); }

    public static boolean masterToggle() { return get(MASTER_TOGGLE); }

    public static boolean sandalphonUpgrades() { return get(SANDALPHON_UPGRADES); }

    public static boolean israfilUpgrades() { return get(ISRAFIL_UPGRADES); }

    public static boolean jibrilUpgrades() { return get(JIBRIL_UPGRADES); }

    public static boolean solomonUpgrades() { return get(SOLOMON_UPGRADES); }

    public static int debtMax() { return get(DEBT_MAX); }

    public static int fieldsPerPlayer() { return get(FIELDS_PER_PLAYER); }

    public static int fieldsTotal() { return get(FIELDS_TOTAL); }

    private static <T> T get(ModConfigSpec.ConfigValue<T> v) {
        try { return v.get(); } catch (IllegalStateException notLoaded) { return v.getDefault(); }
    }
}
