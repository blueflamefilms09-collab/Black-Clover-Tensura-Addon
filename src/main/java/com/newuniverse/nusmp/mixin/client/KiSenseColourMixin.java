package com.newuniverse.nusmp.mixin.client;

import com.newuniverse.nusmp.client.saiyan.KiSenseGlow;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Why: the Ki Sense outline takes the colour of the presence's strength. */
@Mixin(Entity.class)
public class KiSenseColourMixin {
    @Inject(method = "getTeamColor", at = @At("HEAD"), cancellable = true)
    private void nusmp$kiSense(CallbackInfoReturnable<Integer> cir) {
        Entity e = (Entity) (Object) this;
        if (!e.level().isClientSide) return;
        int c = KiSenseGlow.colour(e.getId(), e.level().getGameTime());
        if (c >= 0) cir.setReturnValue(c);
    }
}
