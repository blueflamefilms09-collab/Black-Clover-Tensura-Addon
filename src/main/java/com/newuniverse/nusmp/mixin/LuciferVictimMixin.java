package com.newuniverse.nusmp.mixin;

import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Notes whose skill TR: Nightmare's Lucifer is about to copy, for NightmareCopyGuardMixin. */
@Pseudo
@Mixin(targets = "com.github.hvnbael.trnightmare.ability.skill.ultimate.LuciferSkill", remap = false)
public abstract class LuciferVictimMixin {
    @Inject(method = "copyOnDamage", at = @At("HEAD"), remap = false, require = 0)
    private void nusmp$noteVictim(LivingEntity thief, ManasSkillInstance own, ManasSkillInstance target, DamageSource source, CallbackInfoReturnable<Double> cir) {
        com.newuniverse.nusmp.skill.CopyVictim.note(source.getEntity());
    }
}
