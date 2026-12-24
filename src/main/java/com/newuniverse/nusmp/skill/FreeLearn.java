package com.newuniverse.nusmp.skill;

import io.github.manasmods.manascore.skill.api.ManasSkill;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;

/**
 * Why: Tensura takes a skill's acquiring price out of the learner's MAXIMUM magicules for good, and refuses the skill to somebody who has too little. That is right for a skill that is earned, but wrong
 * for an admin's grant, for a skill that is given back or lent, and for one this mod moves into another. Tensura's own grant command sets the same mark; it is taken off again as the skill is learned.
 */
public final class FreeLearn {
    private FreeLearn() {}

    private static final String MARK = "NoMagiculeCost";

    public static ManasSkillInstance of(ManasSkill skill) { return of(skill.createDefaultInstance()); }

    public static ManasSkillInstance of(ManasSkillInstance instance) {
        instance.getOrCreateTag().putBoolean(MARK, true);
        return instance;
    }
}
