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
 * Why (ART-2 wiring phase 4): the melee weapons of the seven UR / SUR Gacha followers (staffs, dagger, greatsword, chain-fang), 3D meshes made in Blender
 * (tools/blender/gacha_weapons_export.py). Plain swords with engravings (WeaponEngravings) and a Better Combat file; no per-tick work, no packets, no state.
 */
public class GachaWeaponItem extends SwordItem {
    private final String id;
    private final ChatFormatting colour;

    public GachaWeaponItem(String id, double fallbackDamage, float speed, ChatFormatting colour) {
        super(Tiers.IRON, new Item.Properties().stacksTo(1).rarity(net.minecraft.world.item.Rarity.EPIC)
                .attributes(SwordItem.createAttributes(Tiers.IRON, (float) (com.newuniverse.nusmp.relics.WeaponGrades.damageOr(id, fallbackDamage) - 3.0), speed)));
        this.id = id;
        this.colour = colour;
    }

    @Override
    public net.minecraft.world.InteractionResultHolder<ItemStack> use(net.minecraft.world.level.Level level, net.minecraft.world.entity.player.Player player, net.minecraft.world.InteractionHand hand) {
        var r = com.newuniverse.nusmp.staffs.StaffMoves.use(level, player, hand, id);       // null for every gacha weapon but the two staffs
        return r != null ? r : super.use(level, player, hand);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext ctx, List<Component> tip, TooltipFlag flag) {
        tip.add(Component.translatable("item.anime_multiverse." + id + ".desc").withStyle(colour));
        com.newuniverse.nusmp.staffs.StaffMoves.tooltip(id, stack, tip);
    }
}
