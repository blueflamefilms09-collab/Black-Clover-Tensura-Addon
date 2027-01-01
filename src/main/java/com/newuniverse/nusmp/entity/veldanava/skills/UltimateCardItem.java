package com.newuniverse.nusmp.entity.veldanava.skills;

import com.newuniverse.nusmp.NUConfig;
import com.newuniverse.nusmp.mana.zone.ManaZoneManager;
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

/**
 * 5.23.0: a player-obtainable way to the five Veldanava ultimate skills, made very hard on purpose: a card is crafted from a dragon egg, four nether stars, nine netherite ingots and more;
 * using it needs the late-game gate of the Mana Zone ({@code veldanavaCardGate}), experience levels ({@code veldanavaCardXpLevels}, 100) and a confirming sneak-click; and a player holds ONE of the five, once
 * in a life (the existing {@link VeldanavaSkills#grant} rule). Everything is decided here on the server; the admin command {@link UltimateCommand} still works as before.
 */
public class UltimateCardItem extends Item {
    static final String WARN_KEY = "nusmp_veldanava_card_warn";
    public static final long WINDOW_TICKS = 20 * 20L;
    private final String skillId;

    public UltimateCardItem(Properties props, String skillId) {
        super(props);
        this.skillId = skillId;
    }

    public String skillId() { return skillId; }

    /** Pure: a sneaking click inside the window after a warning. */
    public static boolean confirmed(long warnedAt, long now, boolean sneaking) { return sneaking && warnedAt >= 0 && now >= warnedAt && now - warnedAt <= WINDOW_TICKS; }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide || !(player instanceof ServerPlayer p)) return InteractionResultHolder.pass(stack);
        if (!JudgmentRules.claimable(skillId)) return refuse(stack, p, "This card is sealed in this build.");
        if (VeldanavaSkills.received(p)) return refuse(stack, p, "You already hold " + VeldanavaSkills.chosen(p) + ": a player holds one of the five, once in a life.");
        if (NUConfig.veldanavaCardGate() && !ManaZoneManager.gateOpenFor(p)) return refuse(stack, p, "You are not strong enough for this card yet: it needs the late-game gate (1,000,000 EP, Senior 5th Class, 5 boss kills).");
        int xp = NUConfig.veldanavaCardXp();
        if (!p.getAbilities().instabuild && p.experienceLevel < xp) return refuse(stack, p, "The card asks for " + xp + " experience levels.");
        long now = p.getServer().overworld().getGameTime();
        long warned = p.getPersistentData().contains(WARN_KEY) ? p.getPersistentData().getLong(WARN_KEY) : -1L;
        if (!confirmed(warned, now, p.isShiftKeyDown())) {
            p.getPersistentData().putLong(WARN_KEY, now);
            p.sendSystemMessage(Component.literal("This binds you to " + JudgmentRules.card(skillId).title() + " for this life (" + xp + " levels). Sneak + right-click again within 20 seconds.").withStyle(ChatFormatting.RED));
            return InteractionResultHolder.success(stack);
        }
        p.getPersistentData().remove(WARN_KEY);
        if (!VeldanavaSkills.grant(p, skillId, false)) return refuse(stack, p, "The card could not be used.");
        if (!p.getAbilities().instabuild) { stack.shrink(1); p.giveExperienceLevels(-xp); }
        return InteractionResultHolder.success(stack);
    }

    private static InteractionResultHolder<ItemStack> refuse(ItemStack stack, ServerPlayer p, String msg) {
        p.getPersistentData().remove(WARN_KEY);
        p.sendSystemMessage(Component.literal(msg).withStyle(ChatFormatting.GRAY));
        return InteractionResultHolder.fail(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tip, TooltipFlag flag) {
        tip.add(Component.translatable("item.anime_multiverse.veldanava_card.tip1").withStyle(ChatFormatting.GOLD));
        tip.add(Component.translatable("item.anime_multiverse.veldanava_card.tip2").withStyle(ChatFormatting.GRAY));
    }
}
