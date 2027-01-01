package com.newuniverse.nusmp.spirithold;

import com.newuniverse.nusmp.spirithold.SpiritHoldRules.Spirit;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/** Why: the lucky way to a spirit. Read it and that spirit bonds with you; refused (and kept) when the spirit already chose somebody. */
public final class SpiritScrollItem extends Item {
    private final Spirit spirit;

    SpiritScrollItem(Spirit spirit) {
        super(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant());
        this.spirit = spirit;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide || !(player instanceof ServerPlayer p)) return InteractionResultHolder.success(stack);
        Component why = SpiritHold.bind(p, spirit);
        if (why != null) {
            if (!why.getString().isEmpty()) p.displayClientMessage(why.copy().withStyle(ChatFormatting.RED), false);
            return InteractionResultHolder.fail(stack);
        }
        stack.shrink(1);
        level.playSound(null, p.blockPosition(), SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 1.0f, 0.7f);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext ctx, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatableWithFallback("anime_multiverse.spirit_hold.scroll", "Use it to be chosen by %s. It is not used up if %s already has a mage.", spirit.title, spirit.title).withStyle(ChatFormatting.AQUA));
    }
}
