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
 * Why: the Staff of the Dark Master, the weapon of Jean du Vix (3D mesh built in Blender, tools/blender/jean_staff.py): a necromancer's staff, held by the NPC in his main hand and usable by players
 * (a plain melee staff with engravings, WeaponEngravings, and a Better Combat file). No per-tick work, no packets, no state.
 */
public class DarkMasterStaffItem extends SwordItem {
    public DarkMasterStaffItem() {
        super(Tiers.IRON, new Item.Properties().stacksTo(1).rarity(net.minecraft.world.item.Rarity.RARE)
                .attributes(SwordItem.createAttributes(Tiers.IRON, (float) (com.newuniverse.nusmp.relics.WeaponGrades.damageOr("dark_master_staff", 9.0) - 3.0), -2.7f)));
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext ctx, List<Component> tip, TooltipFlag flag) {
        tip.add(Component.translatable("item.anime_multiverse.dark_master_staff.desc").withStyle(ChatFormatting.LIGHT_PURPLE));
    }
}
