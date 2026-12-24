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
    @Comment("Step 2: existence points.")
    public double tigerEp = 100000;
    @Comment("Step 2: worthy hostile kills (10+ health) while a Black Cat. 0 = not asked.")
    public int tigerKills = 10;
    @Comment("Step 2: wicked foes beaten with no other player helping. 0 = not asked.")
    public int tigerWicked = 1;
    @Comment("A wicked foe (tag anime_multiverse:wicked_foes) needs at least this much health to count.")
    public double wickedMinHealth = 100;
    @Comment("Step 3: existence points.")
    public double celestialEp = 400000;
    @Comment("Step 3: edge-of-death survivals while a Black Tiger. 0 = not asked. Also needs Tensura's Awakening.")
    public int celestialNearDeath = 5;

    public BlackCat BlackCat = new BlackCat();
    public BlackTiger BlackTiger = new BlackTiger();
    public CelestialTiger CelestialTiger = new CelestialTiger();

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
}
