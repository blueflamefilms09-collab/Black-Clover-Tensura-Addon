package com.newuniverse.nusmp.mixin.client;

import com.newuniverse.nusmp.client.skillicons.SkillIconSwap;
import io.github.manasmods.manascore.skill.api.ManasSkill;
import io.github.manasmods.tensura.handler.client.OverlayHandler;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Tensura draws the skill's icon on an ability key whatever mode is chosen; a follower skill whose attacks have icons of their own shows the chosen attack. Client only, looks only. */
@Mixin(value = OverlayHandler.class, remap = false)
public abstract class AttackIconMixin {
    @Redirect(method = "renderAbility", at = @At(value = "INVOKE", target = "Lio/github/manasmods/manascore/skill/api/ManasSkill;getSkillIcon()Lnet/minecraft/resources/ResourceLocation;"), require = 0)
    private static ResourceLocation nusmp$attackIcon(ManasSkill icon, ManasSkill skill, int slot, int mode, boolean left, boolean names) {
        ResourceLocation attack = SkillIconSwap.attackIcon(skill, mode);
        return attack == null ? icon.getSkillIcon() : attack;
    }
}
