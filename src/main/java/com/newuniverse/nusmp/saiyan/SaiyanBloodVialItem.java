package com.newuniverse.nusmp.saiyan;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.Locale;

/** Why: using it turns a Human into a Saiyan ({@link SaiyanEntry}); anyone else is told why not and keeps the vial. */
public class SaiyanBloodVialItem extends Item {
    public SaiyanBloodVialItem(Properties properties) { super(properties); }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player instanceof ServerPlayer p) {
            SaiyanTree.Entry e = SaiyanEntry.become(p);
            p.displayClientMessage(Component.translatable("item.anime_multiverse.saiyan_blood_vial." + e.name().toLowerCase(Locale.ROOT)), false);
            if (e != SaiyanTree.Entry.OK) return InteractionResultHolder.fail(stack);
            level.playSound(null, p.blockPosition(), SoundEvents.GENERIC_DRINK, SoundSource.PLAYERS, 1.0F, 0.7F);
            stack.consume(1, p);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.translatable("item.anime_multiverse.saiyan_blood_vial.tooltip"));
    }
}
