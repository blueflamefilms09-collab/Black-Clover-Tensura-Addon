package com.newuniverse.nusmp.mixin;

import com.newuniverse.nusmp.blackcat.BlackCatLook;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Set;

/** TR Nightmares does not offer its default beast ears and tail to the Black Cat line, which wears our own; every other cosmetic and beastfolk feature of theirs stays. Not there = nothing happens. */
@Pseudo
@Mixin(targets = "com.github.hvnbael.trnightmare.feature.cosmetic.race.RaceCosmetics", remap = false)
public abstract class NightmareCosmeticsMixin {
    @Inject(method = "eligible", at = @At("HEAD"), cancellable = true, require = 0, remap = false)
    private static void anime_multiverse$blackCatEars(LivingEntity entity, @Coerce Object def, Set<String> families, CallbackInfoReturnable<Boolean> cir) {
        if (BlackCatLook.replaces(entity, def)) cir.setReturnValue(false);
    }
}
