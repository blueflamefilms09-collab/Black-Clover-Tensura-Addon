package com.newuniverse.nusmp.blackcat;

import io.github.manasmods.manascore.config.ConfigRegistry;
import io.github.manasmods.manascore.config.api.Comment;
import io.github.manasmods.manascore.config.api.ManasConfig;
import io.github.manasmods.tensura.config.race.RaceConfig;

/**
 * Why: the Black Cat line's numbers and switches in one file, {@code config/nusmp/black_cat_race.toml}, read the way Tensura reads its own race numbers (a ManasCore config, loaded before the race registry
 * fills, so the race's attribute modifiers can come from it). A changed stat needs a restart, like Tensura's.
 */
public class BlackCatConfig extends ManasConfig {
    @Comment("Master switch. false = nobody can pick or evolve into the Black Cat line (the races stay registered so saves load).")
    public boolean enabled = true;
    @Comment("Offer Black Cat Beastkin in Tensura's starting race menu.")
    public boolean listInRaceMenu = true;
    @Comment("Let Tensura's Beastfolk evolve into Black Cat Beastkin.")
    public boolean fromBeastfolk = true;
    @Comment("false = a Black Cat line player can not be given a grimoire.")
    public boolean allowGrimoire = true;
    @Comment("Black Tiger: existence points.")
    public double tigerEp = 100000;
    @Comment("Black Tiger: worthy hostile kills (10+ health) while a Shadow Cat. 0 = not asked.")
    public int tigerKills = 10;
    @Comment("Black Tiger: wicked foes beaten with no other player helping. 0 = not asked.")
    public int tigerWicked = 1;
    @Comment("A wicked foe (tag anime_multiverse:wicked_foes) needs at least this much health to count.")
    public double wickedMinHealth = 100;
    @Comment("Celestial Tiger: existence points.")
    public double celestialEp = 400000;
    @Comment("Celestial Tiger: edge-of-death survivals while a Storm Tiger. 0 = not asked.")
    public int celestialNearDeath = 5;
    @Comment("Shadow Cat: existence points and worthy kills while a Black Cat.")
    public double shadowEp = 30000;
    public int shadowKills = 5;
    @Comment("Storm Tiger: existence points and edge-of-death survivals while a Black Tiger.")
    public double stormEp = 220000;
    public int stormNearDeath = 2;
    @Comment("Thunder Sovereign: existence points. Also needs a True Demon Lord or a True Hero.")
    public double sovereignEp = 1000000;

    @Comment("In all settings below: step 1 = Black Cat and Shadow Cat, step 2 = Black Tiger and Storm Tiger, step 3 = Celestial Tiger and Thunder Sovereign. false = the line has no traits at all (no night eyes, lightning, immunity...).")
    public boolean traits = true;
    @Comment("Step 1+: share of fall damage taken away (0.5 = half).")
    public double fallReduction = 0.5;
    @Comment("Step 1+: night vision while it is dark around the player.")
    public boolean nightEyes = true;
    @Comment("Step 1+: Hunter's Nose range in blocks (sneak 2 s; hostile mobs glow for you only). 0 = off.")
    public double noseRange = 12;
    public int noseGlowSeconds = 5;
    public int noseWaitSeconds = 20;
    @Comment("Step 1+: aura regeneration bonus (0.1 = +10%).")
    public double kiBody = 0.1;
    @Comment("Step 1: one melee hit in this many adds the weak black lightning. 0 = off.")
    public int sparkOneIn = 8;
    public double sparkDamage = 2;
    @Comment("Step 2+: the stronger black lightning, replaces the weak one. 0 = off.")
    public int boltOneIn = 5;
    public double boltDamage = 4;
    @Comment("Step 2: share of lightning damage taken away. Step 3 takes none when lightningImmune.")
    public double stormHide = 0.5;
    public boolean lightningImmune = true;
    @Comment("Step 2+: extra sprint-jump distance (0.3 = about 30% further). 0 = off.")
    public double pounceDistance = 0.3;
    @Comment("Step 2+: extra damage of the first hit after landing from a sprint-jump.")
    public double pounceDamage = 0.2;
    @Comment("Step 3: a killing blow leaves 1 HP, once per this many seconds. 0 = off.")
    public int deathsEdgeWaitSeconds = 600;

    @Comment("Step 3: the Black Thunder Awakening skill. false = nobody has it.")
    public boolean awakening = true;
    public int awakeningSeconds = 30;
    @Comment("The same for a Thunder Sovereign.")
    public int sovereignAwakeningSeconds = 45;
    public int awakeningWaitSeconds = 120;
    @Comment("While awakened: movement speed and melee damage bonus (0.3 = +30%).")
    public double awakeningSpeed = 0.3;
    public double awakeningMelee = 0.2;
    @Comment("While awakened: black lightning damage on every melee hit, also dealt to one more foe within awakeningJump blocks.")
    public double awakeningHit = 6;
    public double awakeningJump = 3;
    @Comment("Cost: share of max aura each second (0.01 = 1%), and health points every few seconds (never below 2 points).")
    public double awakeningAuraPerSecond = 0.01;
    public int awakeningHpEverySeconds = 5;
    public double awakeningHpCost = 2;
    public double awakeningEndHeal = 6;
    @Comment("Blackbolt Step: dash length, damage, how many foes, wait.")
    public double stepBlocks = 8;
    public double stepDamage = 10;
    public int stepTargets = 4;
    public int stepWaitSeconds = 3;
    @Comment("Thunder Fang: damage to one foe up close, how long it cannot heal, wait.")
    public double fangDamage = 30;
    public int fangHealStopSeconds = 5;
    public int fangWaitSeconds = 12;

    @Comment("The race skills (one new skill a rank, and the instincts that name the traits). false = none of them, only the traits and Black Thunder Awakening.")
    public boolean raceSkills = true;
    @Comment("Rank 1, Cat Reflex: chance to dodge a hit (0.1 = 10%), at most once per wait.")
    public double reflexChance = 0.1;
    public int reflexWaitSeconds = 2;
    @Comment("Rank 2, Shadow Prowl: seconds unseen, extra damage of the first hit, wait.")
    public int prowlSeconds = 8;
    public double prowlHit = 0.5;
    public int prowlWaitSeconds = 30;
    @Comment("Rank 3, Predator's Mark: extra damage per hit in a row on the same foe, how many count, seconds until it is lost.")
    public double markPerHit = 0.05;
    public int markMax = 5;
    public int markSeconds = 10;
    @Comment("Rank 4, Storm Charge: blocks sprinted for a charge, most charges, lightning damage of each, seconds they last.")
    public double stormChargeBlocks = 10;
    public int stormChargeMax = 3;
    public double stormChargeDamage = 6;
    public int stormChargeSeconds = 15;
    @Comment("Rank 5, Celestial Roar: range, seconds of Slowness II and Weakness I, wait.")
    public double roarRange = 8;
    public int roarSeconds = 5;
    public int roarWaitSeconds = 45;
    @Comment("Rank 6, Sovereign's Domain: while awakened, one foe in range is struck every second.")
    public double domainRange = 10;
    public double domainDamage = 8;

    @Comment("With TR Nightmares installed: the line wears our ears and tail and TR Nightmares does not offer its own to it. false = TR Nightmares' own.")
    public boolean replaceNightmaresEars = true;

    @Comment("Sword bond: a player of the line holding the Shinso sword as its wielder. false = no bond at all.")
    public boolean swordBond = true;
    @Comment("Twin Cast: after the sword casts a spell, the next melee hit within twinCastSeconds does more.")
    public boolean twinCast = true;
    public double twinCastDamage = 0.5;
    public int twinCastSeconds = 5;
    public int twinCastWaitSeconds = 8;
    @Comment("Shared Skills: aura regeneration and melee bonus, and Hunter's Nose waits this share as long.")
    public boolean sharedSkills = true;
    public double sharedRegen = 0.25;
    public double sharedMelee = 0.1;
    public double sharedNoseWait = 0.5;
    @Comment("Sword Armour: starts when a blow would leave less than this share of health; less damage for a while.")
    public boolean swordArmour = true;
    public double swordArmourBelow = 0.3;
    public double swordArmourReduction = 0.3;
    public int swordArmourSeconds = 10;
    public int swordArmourWaitSeconds = 180;
    @Comment("Black Thunder Blade: awakened sword hits use these instead of awakeningHit / awakeningJump, on this many foes.")
    public boolean thunderBlade = true;
    public double thunderBladeHit = 12;
    public double thunderBladeJump = 4;
    public int thunderBladeTargets = 3;
    @Comment("Faster Bond Growth: evolution deeds count this many times.")
    public boolean fasterGrowth = true;
    public int fasterGrowthFactor = 2;

    @Comment("Black Thunder effects drawn as their own lightning and fang. false = the older borrowed effects.")
    public boolean awakeningCustomLook = true;

    public BlackCat BlackCat = new BlackCat();
    public BlackTiger BlackTiger = new BlackTiger();
    public CelestialTiger CelestialTiger = new CelestialTiger();
    public ShadowCat ShadowCat = new ShadowCat();
    public StormTiger StormTiger = new StormTiger();
    public ThunderSovereign ThunderSovereign = new ThunderSovereign();

    public String getFileName() { return "nusmp/black_cat_race"; }

    public static BlackCatConfig get() { return ConfigRegistry.getConfig(BlackCatConfig.class); }

    public static class BlackCat extends RaceConfig.Default {
        public double minAura = 1400, maxAura = 2300, minMagicule = 250, maxMagicule = 550, size = 0, maxHealth = 2, maxSpiritualHealth = 10,
                attack = 0, attackSpeed = 0.1, knockbackResistance = 0, movementSpeed = 0.06, swimSpeed = 0.5;
        public double getMinAura() { return minAura; }
        public double getMaxAura() { return maxAura; }
        public double getMinMagicule() { return minMagicule; }
        public double getMaxMagicule() { return maxMagicule; }
        public double getSize() { return size; }
        public double getMaxHealth() { return maxHealth; }
        public double getMaxSpiritualHealth() { return maxSpiritualHealth; }
        public double getAttack() { return attack; }
        public double getAttackSpeed() { return attackSpeed; }
        public double getKnockbackResistance() { return knockbackResistance; }
        public double getMovementSpeed() { return movementSpeed; }
        public double getSwimSpeed() { return swimSpeed; }
    }

    public static class BlackTiger extends RaceConfig.Default {
        public double minAura = 100000, maxAura = 100000, minMagicule = 100000, maxMagicule = 100000, size = 0, maxHealth = 130, maxSpiritualHealth = 440,
                attack = 3, attackSpeed = 0.35, knockbackResistance = 0.1, movementSpeed = 0.07, swimSpeed = 0.7;
        public double getMinAura() { return minAura; }
        public double getMaxAura() { return maxAura; }
        public double getMinMagicule() { return minMagicule; }
        public double getMaxMagicule() { return maxMagicule; }
        public double getSize() { return size; }
        public double getMaxHealth() { return maxHealth; }
        public double getMaxSpiritualHealth() { return maxSpiritualHealth; }
        public double getAttack() { return attack; }
        public double getAttackSpeed() { return attackSpeed; }
        public double getKnockbackResistance() { return knockbackResistance; }
        public double getMovementSpeed() { return movementSpeed; }
        public double getSwimSpeed() { return swimSpeed; }
    }

    public static class CelestialTiger extends RaceConfig.Default {
        public double minAura = 400000, maxAura = 400000, minMagicule = 400000, maxMagicule = 400000, size = 0, maxHealth = 540, maxSpiritualHealth = 6340,
                attack = 4, attackSpeed = 0.7, knockbackResistance = 0.2, movementSpeed = 0.11, swimSpeed = 1.0;
        public double getMinAura() { return minAura; }
        public double getMaxAura() { return maxAura; }
        public double getMinMagicule() { return minMagicule; }
        public double getMaxMagicule() { return maxMagicule; }
        public double getSize() { return size; }
        public double getMaxHealth() { return maxHealth; }
        public double getMaxSpiritualHealth() { return maxSpiritualHealth; }
        public double getAttack() { return attack; }
        public double getAttackSpeed() { return attackSpeed; }
        public double getKnockbackResistance() { return knockbackResistance; }
        public double getMovementSpeed() { return movementSpeed; }
        public double getSwimSpeed() { return swimSpeed; }
    }

    public static class ShadowCat extends RaceConfig.Default {
        public double minAura = 30000, maxAura = 30000, minMagicule = 30000, maxMagicule = 30000, size = 0, maxHealth = 50, maxSpiritualHealth = 150,
                attack = 1.5, attackSpeed = 0.2, knockbackResistance = 0.05, movementSpeed = 0.065, swimSpeed = 0.6;
        public double getMinAura() { return minAura; }
        public double getMaxAura() { return maxAura; }
        public double getMinMagicule() { return minMagicule; }
        public double getMaxMagicule() { return maxMagicule; }
        public double getSize() { return size; }
        public double getMaxHealth() { return maxHealth; }
        public double getMaxSpiritualHealth() { return maxSpiritualHealth; }
        public double getAttack() { return attack; }
        public double getAttackSpeed() { return attackSpeed; }
        public double getKnockbackResistance() { return knockbackResistance; }
        public double getMovementSpeed() { return movementSpeed; }
        public double getSwimSpeed() { return swimSpeed; }
    }

    public static class StormTiger extends RaceConfig.Default {
        public double minAura = 220000, maxAura = 220000, minMagicule = 220000, maxMagicule = 220000, size = 0, maxHealth = 300, maxSpiritualHealth = 2000,
                attack = 3.5, attackSpeed = 0.5, knockbackResistance = 0.15, movementSpeed = 0.09, swimSpeed = 0.85;
        public double getMinAura() { return minAura; }
        public double getMaxAura() { return maxAura; }
        public double getMinMagicule() { return minMagicule; }
        public double getMaxMagicule() { return maxMagicule; }
        public double getSize() { return size; }
        public double getMaxHealth() { return maxHealth; }
        public double getMaxSpiritualHealth() { return maxSpiritualHealth; }
        public double getAttack() { return attack; }
        public double getAttackSpeed() { return attackSpeed; }
        public double getKnockbackResistance() { return knockbackResistance; }
        public double getMovementSpeed() { return movementSpeed; }
        public double getSwimSpeed() { return swimSpeed; }
    }

    public static class ThunderSovereign extends RaceConfig.Default {
        public double minAura = 1000000, maxAura = 1000000, minMagicule = 1000000, maxMagicule = 1000000, size = 0, maxHealth = 1000, maxSpiritualHealth = 12000,
                attack = 6, attackSpeed = 0.9, knockbackResistance = 0.3, movementSpeed = 0.13, swimSpeed = 1.2;
        public double getMinAura() { return minAura; }
        public double getMaxAura() { return maxAura; }
        public double getMinMagicule() { return minMagicule; }
        public double getMaxMagicule() { return maxMagicule; }
        public double getSize() { return size; }
        public double getMaxHealth() { return maxHealth; }
        public double getMaxSpiritualHealth() { return maxSpiritualHealth; }
        public double getAttack() { return attack; }
        public double getAttackSpeed() { return attackSpeed; }
        public double getKnockbackResistance() { return knockbackResistance; }
        public double getMovementSpeed() { return movementSpeed; }
        public double getSwimSpeed() { return swimSpeed; }
    }
}
