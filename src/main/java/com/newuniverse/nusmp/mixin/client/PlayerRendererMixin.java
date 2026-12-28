package com.newuniverse.nusmp.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.newuniverse.nusmp.client.relics.djinn.DjinnActClient;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** A Djinn that swims through the air (Vinea) lies down in it. */
@Mixin(PlayerRenderer.class)
public abstract class PlayerRendererMixin {
    @Inject(method = "setupRotations(Lnet/minecraft/client/player/AbstractClientPlayer;Lcom/mojang/blaze3d/vertex/PoseStack;FFFF)V", at = @At("TAIL"), require = 0)
    private void anime_multiverse$djinnSwim(AbstractClientPlayer p, PoseStack pose, float bob, float bodyYaw, float partial, float scale, CallbackInfo ci) {
        DjinnActClient.lean(p, pose, partial);
    }
}
