package com.newuniverse.nusmp.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.newuniverse.nusmp.classarmour.ClassArmourBonus;
import io.github.manasmods.tensura.util.EnergyHelper;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;

/** Why: every skill, Tensura's and ours, pays its magicule in this one place, and Tensura has no event there. Used by the Mage robe outfit ({@link ClassArmourBonus#cost}). */
@Mixin(value = EnergyHelper.class, remap = false)
public abstract class EnergyCostMixin {
    @WrapMethod(method = "isOutOfEnergy(Lnet/minecraft/world/entity/LivingEntity;DD)Z", remap = false)
    private static boolean anime_multiverse$outfitCost(LivingEntity e, double aura, double magicule, Operation<Boolean> original) {
        return original.call(e, aura, ClassArmourBonus.cost(e, magicule));
    }
}
