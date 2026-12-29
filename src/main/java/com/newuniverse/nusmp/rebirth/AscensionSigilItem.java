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
        if (!p.getAbilities().instabuild && com.newuniverse.nusmp.grimoire.LeafRules.likeTheAnime()) {
            p.sendSystemMessage(Component.translatable("item.anime_multiverse.sigil_of_ascension.dormant").withStyle(ChatFormatting.GRAY));
            return InteractionResultHolder.fail(stack);
        }
        var cur = com.newuniverse.nusmp.blackclover.GrimoirePages.grimoireOf(p);                                      // 5.53.0: the five-leaf is the devil's leaf: no contract, no fifth leaf (setting devil.capacity.darkenOnContract)
        if (cur.isPresent() && com.newuniverse.nusmp.devil.DevilConfig.darkenOnContract()) {
            GrimoireCover nx = GrimoireUpgrade.next(com.newuniverse.nusmp.blackclover.GrimoirePages.coverOf(cur.get()));
            var dc = com.newuniverse.nusmp.devil.DevilStore.peek(p);
            if (nx != null && nx.isForbidden() && !p.getAbilities().instabuild && (dc == null || !dc.hasContract())) {
                p.sendSystemMessage(Component.literal("The fifth leaf is the devil's leaf. Sign a devil contract first; it will darken your grimoire into a five-leaf.").withStyle(ChatFormatting.GRAY));
                return InteractionResultHolder.fail(stack);
            }
        }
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
        if (com.newuniverse.nusmp.grimoire.LeafRules.likeTheAnime()) { tip.add(Component.translatable("item.anime_multiverse.sigil_of_ascension.dormant").withStyle(ChatFormatting.GRAY)); return; }
        tip.add(Component.translatable("item.anime_multiverse.sigil_of_ascension.tip1").withStyle(ChatFormatting.GOLD));
        tip.add(Component.translatable("item.anime_multiverse.sigil_of_ascension.tip2").withStyle(ChatFormatting.GRAY));
    }
}
