package com.newuniverse.nusmp.skill;

import com.newuniverse.nusmp.NUConfig;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import net.minecraft.world.entity.LivingEntity;

/** 5.22.0: the one place that scales mastery gain ({@code masteryGain}, server setting, default 3, 1 = the old speed). The original gain is always applied first and unchanged; this adds the extra (gain - 1) times the same amount, so 1 changes nothing. */
public final class MasteryBoost {
    private MasteryBoost() {}

    /** The multiplier (1..10). */
    public static double mult() { return NUConfig.masteryGain(); }

    /** The extra mastery on top of a gain of {@code base} points that was just applied. */
    public static void extra(ManasSkillInstance instance, LivingEntity who, double base) {
        double m = mult();
        if (m > 1.0 && base > 0.0) instance.addMasteryPoint(who, base * (m - 1.0));
    }

    /** Pure: an integer gain scaled by the multiplier, at least the original. */
    public static int scale(int points, double m) { return points <= 0 ? points : (int) Math.max(points, Math.round(points * Math.max(1.0, Math.min(10.0, m)))); }
}
