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
 * Why: Death Gaze, the greatsword of the Legendary Skeleton (floor 9 of the Floating Island; 3D mesh built in Blender, tools/blender/death_gaze_greatsword.py): held by the boss in his main hand and
 * usable by players (a heavy two-handed melee sword with engravings, WeaponEngravings, and a Better Combat greatsword file). The boss's own 3% bleed is in his code; the item is a plain sword. No per-tick work, no packets, no state.
 */
public class DeathGazeItem extends SwordItem {
    public DeathGazeItem() {
        super(Tiers.NETHERITE, new Item.Properties().stacksTo(1).rarity(net.minecraft.world.item.Rarity.EPIC)
                .attributes(SwordItem.createAttributes(Tiers.NETHERITE, (float) (com.newuniverse.nusmp.relics.WeaponGrades.damageOr("death_gaze", 13.0) - 4.0), -3.1f)));
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext ctx, List<Component> tip, TooltipFlag flag) {
        tip.add(Component.translatable("item.anime_multiverse.death_gaze.desc").withStyle(ChatFormatting.DARK_PURPLE));
    }
}
