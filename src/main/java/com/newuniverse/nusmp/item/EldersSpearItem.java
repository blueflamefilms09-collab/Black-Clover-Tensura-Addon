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
 * Why: the Elder's Spear, the weapon of the Elder Zombie Greater Spearer (floor 8 of the Floating Island; 3D mesh built in Blender, tools/blender/elders_spear.py): held by the boss in her main hand and
 * usable by players (a plain melee spear with engravings, WeaponEngravings, and a Better Combat spear file). No per-tick work, no packets, no state.
 */
public class EldersSpearItem extends SwordItem {
    public EldersSpearItem() {
        super(Tiers.IRON, new Item.Properties().stacksTo(1).rarity(net.minecraft.world.item.Rarity.RARE)
                .attributes(SwordItem.createAttributes(Tiers.IRON, (float) (com.newuniverse.nusmp.relics.WeaponGrades.damageOr("elders_spear", 9.0) - 3.0), -2.6f)));
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext ctx, List<Component> tip, TooltipFlag flag) {
        tip.add(Component.translatable("item.anime_multiverse.elders_spear.desc").withStyle(ChatFormatting.DARK_RED));
    }
}
