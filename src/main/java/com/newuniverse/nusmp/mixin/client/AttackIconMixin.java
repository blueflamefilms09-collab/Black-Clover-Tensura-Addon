package com.newuniverse.nusmp.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.newuniverse.nusmp.client.skillicons.SkillIconSwap;
import io.github.manasmods.manascore.skill.api.ManasSkill;
import io.github.manasmods.tensura.handler.client.OverlayHandler;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Tensura draws the skill's icon on an ability key whatever mode is chosen; a follower skill whose attacks have icons of their own shows the chosen attack. Client only, looks only.
 * Not a @Redirect: TR Nightmares redirects the same call, only one mod can, and the game then stops at start-up. */
@Mixin(value = OverlayHandler.class, remap = false)
public abstract class AttackIconMixin {
    @ModifyExpressionValue(method = "renderAbility", at = @At(value = "INVOKE", target = "Lio/github/manasmods/manascore/skill/api/ManasSkill;getSkillIcon()Lnet/minecraft/resources/ResourceLocation;"), require = 0)
    private static ResourceLocation nusmp$attackIcon(ResourceLocation icon, ManasSkill skill, int slot, int mode, boolean left, boolean names) {
        ResourceLocation attack = SkillIconSwap.attackIcon(skill, mode);
        return attack == null ? icon : attack;
    }
}
