package com.newuniverse.nusmp.spiritblades;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/**
 * Why: Spirit of Boreas is a giant halberd of condensed wind in the anime (episode 172), so the item is one: slow and heavy (10 damage, 1.0 swing a second, the owner's numbers), two hands and
 * a longer reach through its Better Combat file. A hit throws the same capped wind sparkles as {@link ZephyrSwordItem}; no key, no packet, no special magic.
 */
public class BoreasHalberdItem extends SwordItem {
    public BoreasHalberdItem() {
        super(Tiers.NETHERITE, new Item.Properties().rarity(Rarity.EPIC).fireResistant()
                .attributes(SwordItem.createAttributes(Tiers.NETHERITE, SpiritBladesRules.HALBERD_BASE_DAMAGE, SpiritBladesRules.HALBERD_SPEED)));
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        boolean r = super.hurtEnemy(stack, target, attacker);
        if (attacker.level() instanceof ServerLevel level) ZephyrSwordItem.burst(level, target, attacker);
        return r;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext ctx, List<Component> tip, TooltipFlag flag) {
        tip.add(Component.translatableWithFallback("item.anime_multiverse.spirit_of_boreas.lore", "The giant halberd of the Wind Spirit Boreas.").withStyle(ChatFormatting.GREEN));
    }
}
