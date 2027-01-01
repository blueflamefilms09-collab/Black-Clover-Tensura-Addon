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
    private final String id;

    public GachaShieldItem(Item.Properties props) { this(props, "bastion_aegis"); }

    /** 6.55.0: another Gacha shield with its own description key. */
    public GachaShieldItem(Item.Properties props, String id) { super(props); this.id = id; }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext ctx, List<Component> tip, TooltipFlag flag) {
        tip.add(Component.translatable("item.anime_multiverse." + id + ".desc").withStyle(ChatFormatting.GRAY));
    }
}
