package com.newuniverse.nusmp.mixin.client;

import com.newuniverse.nusmp.vfx.client.flow.ThunderFlow;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.LevelRenderer;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The far clouds fade into the darkened sky of a Black Cat's storm: the game sets the fog colour anew right before it draws them. */
@Mixin(LevelRenderer.class)
public abstract class StormFogMixin {
    @Inject(method = "renderClouds", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/FogRenderer;levelFogColor()V", shift = At.Shift.AFTER))
    private void nusmp$storm(PoseStack pose, Matrix4f view, Matrix4f projection, float partial, double x, double y, double z, CallbackInfo ci) {
        ThunderFlow.cloudFog(partial);
    }
}
