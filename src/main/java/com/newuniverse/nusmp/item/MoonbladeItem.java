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
 * Why (6.21.0): the Waning and Waxing Moonblade, the paired swords of the Moonblade Dancer (3D meshes built in Blender, tools/blender/moonblade_swords.py).
 * Plain one-handed swords with engravings (WeaponEngravings) and a Better Combat file; no per-tick work, no packets, no state.
 */
public class MoonbladeItem extends SwordItem {
    private final String id;

    public MoonbladeItem(String id, double fallbackDamage, float speed) {
        super(Tiers.IRON, new Item.Properties().stacksTo(1).rarity(net.minecraft.world.item.Rarity.RARE)
                .attributes(SwordItem.createAttributes(Tiers.IRON, (float) (com.newuniverse.nusmp.relics.WeaponGrades.damageOr(id, fallbackDamage) - 3.0), speed)));
        this.id = id;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext ctx, List<Component> tip, TooltipFlag flag) {
        tip.add(Component.translatable("item.anime_multiverse." + id + ".desc").withStyle(ChatFormatting.LIGHT_PURPLE));
    }
}
