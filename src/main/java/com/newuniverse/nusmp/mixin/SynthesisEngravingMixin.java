package com.newuniverse.nusmp.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.newuniverse.nusmp.item.EngravingHome;
import io.github.manasmods.tensura.menu.SynthesisSeparationMenu;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

/** Why: see {@link EngravingHome}. Synthesis: a bound engraving does not go over to the result. Separation: it is not on the list of what can be taken off. */
@Mixin(value = SynthesisSeparationMenu.class, remap = false)
public abstract class SynthesisEngravingMixin {
    @Shadow(remap = false) @Final private ResultContainer anvilResultSlot;

    @WrapMethod(method = "createResult", remap = false)
    private void anime_multiverse$cleanResult(Operation<Void> original) {
        original.call();
        if (EngravingHome.on()) EngravingHome.clean(anvilResultSlot.getItem(0));
    }

    @WrapMethod(method = "getInputEnchantments(Lnet/minecraft/world/item/enchantment/ItemEnchantments;)Lnet/minecraft/world/item/enchantment/ItemEnchantments;", remap = false)
    private ItemEnchantments anime_multiverse$boundStays(ItemEnchantments in, Operation<ItemEnchantments> original) {
        ItemEnchantments out = original.call(in);
        return EngravingHome.on() ? EngravingHome.withoutBound(out) : out;
    }
}
