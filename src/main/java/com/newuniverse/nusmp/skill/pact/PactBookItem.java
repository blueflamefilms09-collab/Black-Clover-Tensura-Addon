package com.newuniverse.nusmp.skill.pact;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.UUID;

/**
 * The contract book: a 16 x 16 book that carries only the NUMBER of a deal (a UUID); everything the deal means is in {@link PactStore}. Holding it and pressing use opens it (the server sends the page);
 * pressing it on a player who stands before you puts it into his free hand ({@link #interactLivingEntity}). Four items, same class: open and signed, for Silver Tongue (leather) and Mephisto (black).
 */
public class PactBookItem extends Item {
    static final String KEY = "pact_deal";
    public final boolean signed, mephisto;

    public PactBookItem(Item.Properties props, boolean signed, boolean mephisto) {
        super(props.stacksTo(1));
        this.signed = signed;
        this.mephisto = mephisto;
    }

    public static ItemStack make(PactDeal d, boolean signed) {
        var holder = d.ultimate ? (signed ? PactBoot.SIGNED_MEPHISTO : PactBoot.OPEN_MEPHISTO) : (signed ? PactBoot.SIGNED : PactBoot.OPEN);
        ItemStack s = new ItemStack(holder.get());
        CompoundTag t = new CompoundTag();
        t.putUUID(KEY, d.id);
        s.set(DataComponents.CUSTOM_DATA, CustomData.of(t));
        return s;
    }

    public static UUID dealOf(ItemStack s) {
        if (s == null || s.isEmpty() || !(s.getItem() instanceof PactBookItem)) return null;
        CustomData d = s.get(DataComponents.CUSTOM_DATA);
        if (d == null) return null;
        CompoundTag t = d.copyTag();
        return t.hasUUID(KEY) ? t.getUUID(KEY) : null;
    }

    /** Does the player hold the book of this deal in a hand? (The one thing PactRules.whyNot asks first.) */
    public static boolean holds(ServerPlayer p, UUID deal) {
        return deal.equals(dealOf(p.getMainHandItem())) || deal.equals(dealOf(p.getOffhandItem()));
    }

    /** After signing: the open book in the signer's hand becomes a signed one (a paper to read). */
    public static void sign(ServerPlayer signer, PactDeal d) {
        for (InteractionHand h : InteractionHand.values()) {
            if (d.id.equals(dealOf(signer.getItemInHand(h)))) { signer.setItemInHand(h, make(d, true)); return; }
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext ctx, List<Component> tip, TooltipFlag flag) {
        tip.add(Component.translatable(signed ? "item.anime_multiverse.pact_contract.signed_desc" : "item.anime_multiverse.pact_contract.desc").withStyle(ChatFormatting.GRAY));
        UUID id = dealOf(stack);
        if (id != null) tip.add(Component.literal("No. " + Long.toHexString(id.getMostSignificantBits() >>> 40).toUpperCase(java.util.Locale.ROOT)).withStyle(ChatFormatting.DARK_GRAY));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide || !(player instanceof ServerPlayer p)) return InteractionResultHolder.success(stack);
        UUID id = dealOf(stack);
        if (id == null || !PactConfig.enabled()) return InteractionResultHolder.pass(stack);
        PactNet.sendBook(p, id);
        return InteractionResultHolder.success(stack);
    }

    /** Pressed on somebody who stands before you: the book goes into his free hand if he has one, and is not in a fight. */
    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        if (player.level().isClientSide) return target instanceof Player ? InteractionResult.SUCCESS : InteractionResult.PASS;
        if (!player.level().isClientSide && player instanceof ServerPlayer g2 && target instanceof net.minecraft.world.entity.npc.Villager v && PactConfig.enabled()) {
            UUID vid = dealOf(stack);
            String why = vid == null ? "used" : PactService.villager(g2, v, vid, stack, hand);
            if (!why.isEmpty()) g2.displayClientMessage(com.newuniverse.nusmp.skill.SkillMsg.t("pact.press." + why, PactNet.reason(why)).withStyle(ChatFormatting.RED), true);
            return InteractionResult.SUCCESS;
        }
        if (!(player instanceof ServerPlayer giver) || !(target instanceof ServerPlayer taker) || !PactConfig.enabled()) return InteractionResult.PASS;
        UUID id = dealOf(stack);
        if (id == null || giver == taker) return InteractionResult.PASS;
        String why = PactService.press(giver, taker, stack, hand, id);
        if (!why.isEmpty()) giver.displayClientMessage(com.newuniverse.nusmp.skill.SkillMsg.t("pact.press." + why, PactNet.reason(why)).withStyle(ChatFormatting.RED), true);
        return InteractionResult.SUCCESS;
    }
}
