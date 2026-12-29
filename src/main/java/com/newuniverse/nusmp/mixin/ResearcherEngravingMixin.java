package com.newuniverse.nusmp.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.newuniverse.nusmp.item.EngravingHome;
import io.github.manasmods.tensura.menu.ResearcherEnchantingMenu;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.enchantment.Enchantment;
import org.spongepowered.asm.mixin.Mixin;

/** Why: see {@link EngravingHome}. A level of 0 is how Tensura's own blacklist says "cannot be chosen" in the Researcher / Godly Craftsman menu. */
@Mixin(value = ResearcherEnchantingMenu.class, remap = false)
public abstract class ResearcherEngravingMixin {
    @WrapMethod(method = "getMaxEnchantLevel", remap = false)
    private int anime_multiverse$boundEngravings(Holder<Enchantment> h, Player p, Operation<Integer> original) {
        int max = original.call(h, p);
        return !p.isCreative() && EngravingHome.on() && EngravingHome.bound(h) ? 0 : max;
    }
}
