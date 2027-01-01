package com.newuniverse.nusmp.mixin;

import com.newuniverse.nusmp.blackcat.BlackCat;
import io.github.manasmods.manascore.race.api.ManasRace;
import io.github.manasmods.manascore.race.api.ManasRaceInstance;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;

/** Adds Black Cat Beastkin to Tensura's Beastfolk evolutions (setting {@code fromBeastfolk}); the same shape as {@link HumanRaceEvolutionMixin}. */
@Pseudo
@Mixin(targets = "io.github.manasmods.tensura.race.beastfolk.BeastfolkRace", remap = false)
public abstract class BeastfolkRaceEvolutionMixin {
    @Inject(method = "getNextEvolutions", at = @At("RETURN"), cancellable = true, require = 0, remap = false)
    private void anime_multiverse$blackCat(ManasRaceInstance instance, LivingEntity entity, CallbackInfoReturnable<List<ManasRace>> cir) {
        List<ManasRace> now = cir.getReturnValue();
        if (now == null) return;
        List<ManasRace> copy = new ArrayList<>(now);
        BlackCat.addEvolution(copy);
        if (copy.size() != now.size()) cir.setReturnValue(copy);
    }
}
