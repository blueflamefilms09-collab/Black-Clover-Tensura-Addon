package com.newuniverse.nusmp.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.newuniverse.nusmp.blackclover.GrimoireGuard;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

/**
 * Why: a grimoire comes from the Grimoire Tower, never from a shop. {@link GrimoireGuard} already refuses one that another mod teaches; this puts the grimoires (and the quirks and Black Cat skills nobody may
 * take) on the blacklist of the add-on "Tensura RPG System", so its shops do not even offer them and nobody pays for nothing. Without that add-on nothing here runs.
 */
@Pseudo
@Mixin(targets = "com.japaeditor.tensuraevolution.core.ShopSkillBlacklist", remap = false)
public abstract class SkillShopBlacklistMixin {
    @WrapMethod(method = "blocked(Lnet/minecraft/resources/ResourceLocation;)Z", remap = false)
    private static boolean anime_multiverse$grimoiresAreNotForSale(ResourceLocation id, Operation<Boolean> original) { return GrimoireGuard.blocksCopy(id) || original.call(id); }
}
