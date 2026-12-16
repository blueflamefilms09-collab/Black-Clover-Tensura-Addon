package com.newuniverse.nusmp.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/** Why (ART-2 wiring phase 4): the Bastion Aegis of the Last Bulwark; a vanilla shield (blocks through the vanilla path) with its own 3D mesh. No state, no packets. */
public class GachaShieldItem extends ShieldItem {
    public GachaShieldItem(Item.Properties props) { super(props); }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext ctx, List<Component> tip, TooltipFlag flag) {
        tip.add(Component.translatable("item.anime_multiverse.bastion_aegis.desc").withStyle(ChatFormatting.GRAY));
    }
}
