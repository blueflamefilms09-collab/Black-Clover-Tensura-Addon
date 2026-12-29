package com.newuniverse.nusmp.mixin.client;

import com.newuniverse.nusmp.vfx.client.flow.ThunderFlow;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The clouds go dark with the rest of the sky while a Black Cat calls up its storm. */
@Mixin(ClientLevel.class)
public abstract class StormCloudMixin {
    @Inject(method = "getCloudColor", at = @At("RETURN"), cancellable = true)
    private void nusmp$storm(float partial, CallbackInfoReturnable<Vec3> cir) {
        Vec3 was = cir.getReturnValue(), now = ThunderFlow.clouds(was, partial);
        if (now != was) cir.setReturnValue(now);
    }
}
