package com.newuniverse.nusmp.skill;

import io.github.manasmods.manascore.skill.api.ManasSkill;
import net.neoforged.neoforge.registries.DeferredHolder;

/** Registers {@code anime_multiverse:black_thunder_awakening} on the mod's skill register, like {@link ProdigySkills}. The id is permanent. */
public final class BlackCatSkills {
    private BlackCatSkills() {}

    public static final DeferredHolder<ManasSkill, BlackThunderSkill> BLACK_THUNDER = NUSkills.SKILLS.register("black_thunder_awakening", BlackThunderSkill::new);

    /** Touches the class (and so the registration). */
    public static void init() { }
}
