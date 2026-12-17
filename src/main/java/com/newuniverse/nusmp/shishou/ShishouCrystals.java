package com.newuniverse.nusmp.shishou;

import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Why (owner, 7.x): a player who holds the Shinso System is told, once per crystal kind per login, when a crystal he picks up is compatible with Shishou's crystal absorption: what it is worth and what it refills. Tensura's
 * low, medium and high magic crystals and this mod's Mana Core all work (stone values 10, 30, 90 and 150; mana refills 4, 12, 30 and 100 percent of the sword's pool). One map lookup per pick-up, nothing per tick.
 */
public final class ShishouCrystals {
    private ShishouCrystals() {}

    private static final Map<UUID, Set<Integer>> TOLD = new HashMap<>();

    public static void onPickup(ItemEntityPickupEvent.Post e) {
        if (!(e.getPlayer() instanceof ServerPlayer p) || p.level().isClientSide) return;
        var stack = e.getOriginalStack();
        String id = BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
        int grade = ShishouPredation.crystalGrade(id);
        if (grade <= 0 || ShishouPredation.stoneBase(id) <= 0) return;
        if (!ShishouGrantService.has(p) || !TOLD.computeIfAbsent(p.getUUID(), k -> new HashSet<>()).add(grade)) return;
        int pct = (int) Math.round(ShishouPredation.manaShare(grade) * 100.0);
        p.sendSystemMessage(Component.literal("《Compatible with Shinso crystal absorption: " + stack.getHoverName().getString() + " is worth " + ShishouPredation.stoneBase(id)
                + " stone value and refills " + pct + "% of the sword's mana. Click it onto Shishou in your inventory, or a thrown Shishou eats it from kills.》").withStyle(ChatFormatting.AQUA));
    }

    public static void forget(UUID id) { TOLD.remove(id); }
}
