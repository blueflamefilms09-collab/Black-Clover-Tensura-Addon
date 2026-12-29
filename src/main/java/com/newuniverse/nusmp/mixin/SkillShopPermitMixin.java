package com.newuniverse.nusmp.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.newuniverse.nusmp.blackclover.SkillShopPermit;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.manascore.skill.impl.SkillStorage;
import net.minecraft.network.chat.MutableComponent;
import org.spongepowered.asm.mixin.Mixin;

/** Why: see {@link SkillShopPermit}. The permit must be open before the add-on's own check at the head of the method, so the whole method is wrapped. */
@Mixin(value = SkillStorage.class, remap = false)
public abstract class SkillShopPermitMixin {
    @WrapMethod(method = "learnSkill(Lio/github/manasmods/manascore/skill/api/ManasSkillInstance;Lnet/minecraft/network/chat/MutableComponent;)Z", remap = false)
    private boolean anime_multiverse$ownSkillsPassTheShop(ManasSkillInstance instance, MutableComponent message, Operation<Boolean> original) {
        AutoCloseable permit = SkillShopPermit.open(((SkillStorage) (Object) this).getOwner(), instance);
        try { return original.call(instance, message); } finally { SkillShopPermit.close(permit); }
    }
}
