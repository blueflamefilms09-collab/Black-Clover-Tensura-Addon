package com.newuniverse.nusmp.mixin.client;

import com.newuniverse.nusmp.client.saiyan.KiSenseGlow;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Why: what Ki Sense feels is outlined on the sensing player's screen only. */
@Mixin(Minecraft.class)
public class KiSenseGlowMixin {
    @Inject(method = "shouldEntityAppearGlowing", at = @At("HEAD"), cancellable = true)
    private void nusmp$kiSense(Entity e, CallbackInfoReturnable<Boolean> cir) {
        if (KiSenseGlow.colour(e.getId(), e.level().getGameTime()) >= 0) cir.setReturnValue(true);
    }
}
