package com.newuniverse.nusmp.skill;

import io.github.manasmods.manascore.skill.api.ManasSkill;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.manascore.skill.api.Skills;
import net.minecraft.network.chat.MutableComponent;

/**
 * Why: Tensura takes a skill's acquiring price out of the learner's MAXIMUM magicules for good, and refuses the skill to somebody who has too little. That is right for a skill that is earned, but wrong
 * for an admin's grant, for a skill that is given back or lent, and for one this mod moves into another. Tensura's own grant command sets the same mark; it is taken off again as the skill is learned.
 */
public final class FreeLearn {
    private FreeLearn() {}

    private static final String MARK = "NoMagiculeCost";
    /** Tensura: Mysticism takes soul energy for every Unique skill (its game rule uniqueSECost, on by default) and refuses it to a new player; it takes this mark off again itself, so it is only set next to it. */
    private static final String SOUL_MARK = "NoSoulEnergyCost";
    private static final boolean MYSTICISM = net.neoforged.fml.ModList.get() != null && net.neoforged.fml.ModList.get().isLoaded("mysticism");

    public static ManasSkillInstance of(ManasSkill skill) { return of(skill.createDefaultInstance()); }

    public static ManasSkillInstance of(ManasSkillInstance instance) {
        instance.getOrCreateTag().putBoolean(MARK, true);
        return noSoulEnergy(instance);
    }

    private static ManasSkillInstance noSoulEnergy(ManasSkillInstance instance) {
        if (MYSTICISM) instance.getOrCreateTag().putBoolean(SOUL_MARK, true);
        return instance;
    }

    /** 7.67.0: a grimoire is a gift: never soul energy, and who is too poor for Tensura's price in magicules gets it for nothing instead of being refused. */
    public static boolean grimoire(Skills skills, ManasSkillInstance instance, MutableComponent message) {
        return com.newuniverse.nusmp.blackclover.GrimoireGuard.teach(skills, noSoulEnergy(instance), message) || com.newuniverse.nusmp.blackclover.GrimoireGuard.teach(skills, of(instance), message);
    }
}
