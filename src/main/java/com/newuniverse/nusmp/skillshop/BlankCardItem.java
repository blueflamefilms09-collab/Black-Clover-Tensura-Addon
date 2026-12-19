package com.newuniverse.nusmp.skillshop;

import com.newuniverse.nusmp.skill.SummonerEcho;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/** The Blank Card (pack file 4). Right-click within 60 s of a boss falling to catch its echo; right-click with echoes kept to call one. The rules and the work are in {@link SummonerEcho} (server side only). */
public final class BlankCardItem extends Item {
    public BlankCardItem(Properties p) { super(p); }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide || !(player instanceof ServerPlayer sp)) return InteractionResultHolder.pass(stack);
        if (SummonerEcho.use(sp)) stack.shrink(1);
        return InteractionResultHolder.sidedSuccess(stack, false);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tip, TooltipFlag flag) {
        tip.add(Component.translatable("anime_multiverse.blank_card.tip1").withStyle(ChatFormatting.GRAY));
        tip.add(Component.translatable("anime_multiverse.blank_card.tip2").withStyle(ChatFormatting.DARK_GRAY));
    }
}
