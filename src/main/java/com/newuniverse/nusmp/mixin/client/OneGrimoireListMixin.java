package com.newuniverse.nusmp.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.newuniverse.nusmp.grimoireone.OneGrimoire;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.tensura.client.screen.AbilitySelectionScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Collection;

/** Tensura's skill list leaves out the books the one Grimoire skill stands in for. Only the list: the three key slots still show what is bound to them. */
@Mixin(value = AbilitySelectionScreen.class, remap = false)
public abstract class OneGrimoireListMixin {
    @ModifyExpressionValue(method = "updateAllAbilities", require = 0, remap = false,
            at = @At(value = "INVOKE", target = "Lio/github/manasmods/manascore/skill/impl/SkillStorage;getLearnedSkills()Ljava/util/Collection;", remap = false))
    private Collection<ManasSkillInstance> anime_multiverse$oneGrimoire(Collection<ManasSkillInstance> learned) {
        return OneGrimoire.visible(learned);
    }
}
