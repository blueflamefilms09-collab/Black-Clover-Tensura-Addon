package com.newuniverse.nusmp.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/**
 * Why (6.13.0): the weapon of the Wavecaller Adept, a trident-headed caster's staff (3D model made as cubes for Blockbench, see tools/blockbench/gen_wavecaller_staff.py). A plain melee staff with engravings
 * (WeaponEngravings) and a Better Combat file; no per-tick work, no packets, no state.
 */
public class WavecallerStaffItem extends SwordItem {
    public WavecallerStaffItem() {
        super(Tiers.IRON, new Item.Properties().stacksTo(1).rarity(net.minecraft.world.item.Rarity.RARE)
                .attributes(SwordItem.createAttributes(Tiers.IRON, (float) (com.newuniverse.nusmp.relics.WeaponGrades.damageOr("wavecaller_staff", 9.0) - 3.0), -2.7f)));
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext ctx, List<Component> tip, TooltipFlag flag) {
        tip.add(Component.translatable("item.anime_multiverse.wavecaller_staff.desc").withStyle(ChatFormatting.AQUA));
    }
}
