package com.newuniverse.nusmp.mixin;

import io.github.manasmods.manascore.network.api.util.Changeable;
import io.github.manasmods.manascore.skill.api.ManasSkill;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.tensura.event.TensuraSkillEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * TR: Nightmare's Lucifer and Arroganz copy a skill that damages their user without asking Tensura's theft event, so every "nobody steals this"
 * rule (New Order's Rebel, grimoires, avatars) was skipped. This asks it first. Read from TR: Nightmare 1.0.6.6; does nothing without that mod.
 */
@Pseudo
@Mixin(targets = "com.github.hvnbael.trnightmare.ability.skill.ultimate.LuciferNodensCopyHelper", remap = false)
public abstract class NightmareCopyGuardMixin {
    @Inject(method = "copyPlunderModes", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private static void nusmp$guardModes(ManasSkillInstance own, LivingEntity thief, ManasSkillInstance target, LivingEntity victim, int mode, double cost, boolean flag,
                                         CallbackInfoReturnable<Boolean> cir) {
        com.newuniverse.nusmp.skill.CopyVictim.take();   // this one names its victim: drop any note
        if (nusmp$refused(victim, thief, target)) cir.setReturnValue(false);
    }

    /** This one is not told who is robbed: LuciferVictimMixin noted the attacker a moment before. */
    @Inject(method = "copyPlunderSingular", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private static void nusmp$guardSingular(int mode, ManasSkillInstance own, LivingEntity thief, ManasSkillInstance target, double cost, boolean flag,
                                            CallbackInfoReturnable<Boolean> cir) {
        if (nusmp$refused(com.newuniverse.nusmp.skill.CopyVictim.take(), thief, target)) cir.setReturnValue(false);
    }

    @Unique
    private static boolean nusmp$refused(Entity victim, LivingEntity thief, ManasSkillInstance target) {
        if (victim == null || victim == thief || target == null) return false;
        return TensuraSkillEvents.SKILL_PLUNDER.invoker().plunder(victim, thief, false, Changeable.of((ManasSkill) target.getSkill())).isFalse();
    }
}
