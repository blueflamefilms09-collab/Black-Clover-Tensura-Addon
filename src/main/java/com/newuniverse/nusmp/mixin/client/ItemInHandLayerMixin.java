package com.newuniverse.nusmp.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.newuniverse.nusmp.client.relics.djinn.DjinnActClient;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** A Djinn's weapon grows out of the hand and is the last thing to leave it ({@link DjinnActClient}). Optional (require = 0): without it the weapon simply appears and vanishes. */
@Mixin(ItemInHandLayer.class)
public abstract class ItemInHandLayerMixin {
    private static final String TARGET = "renderArmWithItem(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;Lnet/minecraft/world/entity/HumanoidArm;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V";

    @ModifyVariable(method = TARGET, at = @At("HEAD"), argsOnly = true, require = 0)
    private ItemStack anime_multiverse$held(ItemStack own, LivingEntity e, ItemStack same, ItemDisplayContext ctx, HumanoidArm arm, PoseStack pose, MultiBufferSource buffers, int light) {
        return DjinnActClient.held(e, arm, own);
    }

    @Inject(method = TARGET, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/ItemInHandRenderer;renderItem(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;ZLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V"), require = 0)
    private void anime_multiverse$size(LivingEntity e, ItemStack shown, ItemDisplayContext ctx, HumanoidArm arm, PoseStack pose, MultiBufferSource buffers, int light, CallbackInfo ci) {
        float k = DjinnActClient.heldSize(e, arm, shown);
        if (k < 1f) pose.scale(k, k, k);
    }
}
