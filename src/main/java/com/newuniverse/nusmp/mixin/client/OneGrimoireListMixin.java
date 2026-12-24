package com.newuniverse.nusmp.mixin.client;

import com.newuniverse.nusmp.grimoireone.OneGrimoire;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.manascore.skill.impl.SkillStorage;
import io.github.manasmods.tensura.client.screen.AbilitySelectionScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.Collection;

/** Tensura's skill list leaves out the books the one Grimoire skill stands in for. Only the list: the three key slots still show what is bound to them. */
@Mixin(value = AbilitySelectionScreen.class, remap = false)
public abstract class OneGrimoireListMixin {
    @Redirect(method = "updateAllAbilities", require = 0, remap = false,
            at = @At(value = "INVOKE", target = "Lio/github/manasmods/manascore/skill/impl/SkillStorage;getLearnedSkills()Ljava/util/Collection;", remap = false))
    private Collection<ManasSkillInstance> anime_multiverse$oneGrimoire(SkillStorage storage) {
        return OneGrimoire.visible(storage.getLearnedSkills());
    }
}
