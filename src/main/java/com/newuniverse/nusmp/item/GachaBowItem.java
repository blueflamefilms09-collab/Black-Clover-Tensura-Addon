package com.newuniverse.nusmp.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/** Why (ART-2 wiring phase 4): the Veilbow of the Veil-Dancer Empress; a vanilla bow with its own 3D mesh (tools/blender/gacha_weapons_export.py). No state, no packets. */
public class GachaBowItem extends BowItem {
    public GachaBowItem(Item.Properties props) { super(props); }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext ctx, List<Component> tip, TooltipFlag flag) {
        tip.add(Component.translatable("item.anime_multiverse.veilbow.desc").withStyle(ChatFormatting.LIGHT_PURPLE));
    }
}
