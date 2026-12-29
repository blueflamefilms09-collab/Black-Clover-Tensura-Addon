package com.newuniverse.nusmp.flight;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/** The Flying Broom: use it to sit on it. While it is ridden the item is the entity ({@link BroomEntity}), so there is never a second one. */
public final class BroomItem extends Item {
    BroomItem() { super(new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)); }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!(level instanceof ServerLevel sl) || !(player instanceof ServerPlayer p)) return InteractionResultHolder.success(stack);
        if (p.isPassenger() || p.isSpectator()) return InteractionResultHolder.fail(stack);
        if (!Flight.brooms() || Flight.forbidden(level)) {
            p.displayClientMessage(Component.translatable("item.anime_multiverse.flying_broom.no").withStyle(ChatFormatting.RED), true);
            return InteractionResultHolder.fail(stack);
        }
        BroomEntity b = BroomEntity.put(sl, p, stack.copyWithCount(1));
        if (b == null) return InteractionResultHolder.fail(stack);
        if (!p.startRiding(b)) { b.discard(); return InteractionResultHolder.fail(stack); }
        p.setItemInHand(hand, ItemStack.EMPTY);
        return InteractionResultHolder.consume(ItemStack.EMPTY);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.translatable("item.anime_multiverse.flying_broom.tip1").withStyle(ChatFormatting.GRAY));
        lines.add(Component.translatable("item.anime_multiverse.flying_broom.tip2").withStyle(ChatFormatting.DARK_GRAY));
    }
}
