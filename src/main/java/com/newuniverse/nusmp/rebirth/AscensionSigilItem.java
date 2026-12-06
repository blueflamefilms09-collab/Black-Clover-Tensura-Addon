package com.newuniverse.nusmp.rebirth;

import com.newuniverse.nusmp.blackclover.GrimoireCover;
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

/** 5.19.0: the Sigil of Ascension: right-click raises your grimoire one rung (see {@link GrimoireUpgrade}). Server side, one click, used up only when the grimoire moved. */
public class AscensionSigilItem extends Item {
    public AscensionSigilItem(Properties props) { super(props); }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide || !(player instanceof ServerPlayer p)) return InteractionResultHolder.pass(stack);
        GrimoireCover to = GrimoireUpgrade.apply(p);
        if (to == null) {
            p.sendSystemMessage(Component.literal("Your grimoire cannot rise further (or you carry none).").withStyle(ChatFormatting.GRAY));
            return InteractionResultHolder.fail(stack);
        }
        if (!p.getAbilities().instabuild) stack.shrink(1);
        p.sendSystemMessage(Component.literal("Your grimoire ascends: " + to.displayName() + ". Its pages stay.").withStyle(ChatFormatting.GOLD));
        return InteractionResultHolder.success(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tip, TooltipFlag flag) {
        tip.add(Component.translatable("item.anime_multiverse.sigil_of_ascension.tip1").withStyle(ChatFormatting.GOLD));
        tip.add(Component.translatable("item.anime_multiverse.sigil_of_ascension.tip2").withStyle(ChatFormatting.GRAY));
    }
}
