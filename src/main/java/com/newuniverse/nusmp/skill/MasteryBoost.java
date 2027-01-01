package com.newuniverse.nusmp.skill;

import com.newuniverse.nusmp.NUConfig;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import com.newuniverse.nusmp.mana.Heritage;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/** 5.22.0: the one place that scales mastery gain ({@code masteryGain}, server setting, default 3, 1 = the old speed). The original gain is always applied first and unchanged; this adds the extra (gain - 1) times the same amount, so 1 changes nothing. */
public final class MasteryBoost {
    private MasteryBoost() {}

    /** The multiplier (1..10). */
    public static double mult() { return NUConfig.masteryGain(); }

    /** The multiplier with the player's social class in it (7.24.0), for a gain given as a number. */
    public static double mult(LivingEntity who) { return mult() * classMult(who); }

    /** What the social class alone does to a mastery gain given as a number; 1 for everything that is not a player. */
    public static double classMult(LivingEntity who) { return who instanceof Player p ? Heritage.socialMastery(p) : 1.0; }

    /** Pure: a gain as whole points; the part of a point left over is given with that chance ({@code roll} 0..1), so a small share is not lost to rounding. */
    public static int whole(double points, double roll) { return (int) Math.floor(points) + (roll < points - Math.floor(points) ? 1 : 0); }

    /** The extra mastery on top of a gain of {@code base} points that was just applied. */
    public static void extra(ManasSkillInstance instance, LivingEntity who, double base) {
        double m = mult();
        if (m > 1.0 && base > 0.0) instance.addMasteryPoint(who, base * (m - 1.0) * classMult(who));
    }

    /** Pure: an integer gain scaled by the multiplier, at least the original. */
    public static int scale(int points, double m) { return points <= 0 ? points : (int) Math.max(points, Math.round(points * Math.max(1.0, Math.min(10.0, m)))); }
}
