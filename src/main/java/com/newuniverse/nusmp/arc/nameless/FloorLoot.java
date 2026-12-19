package com.newuniverse.nusmp.arc.nameless;

import com.newuniverse.nusmp.quests.QuestHooks;
import java.util.List;
import java.util.function.DoubleSupplier;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;

/**
 * Why: what the island's floor bosses pay when they fall: each fighter (the quest participants, at most {@link #MAX_FIGHTERS}) rolls once for the boss's own weapon
 * ({@link #WEAPON_CHANCE}, engraved), and the floor boss's weapon never drops from the boss's hand (drop chance 0). Cost: one roll per fighter, once per death.
 */
final class FloorLoot {
    private FloorLoot() {}

    static final double WEAPON_CHANCE = 0.05;
    static final int MAX_FIGHTERS = 16;

    /** Pure roll: chance of 0 or less never, 1 or more always. */
    static boolean roll(double chance, DoubleSupplier rng) {
        if (!(chance > 0.0)) return false;
        return chance >= 1.0 || rng.getAsDouble() < chance;
    }

    static void pay(LivingEntity boss, DamageSource source, ItemStack weapon, String line) {
        if (boss.level().isClientSide) return;
        List<ServerPlayer> who = QuestHooks.participants(boss, source);
        int n = 0;
        for (ServerPlayer p : who) {
            if (n++ >= MAX_FIGHTERS) break;
            if (!roll(WEAPON_CHANCE, p.getRandom()::nextDouble)) continue;
            ItemStack s = weapon.copy();
            com.newuniverse.nusmp.item.WeaponEngravings.engrave(s, p.level().registryAccess());
            if (!p.addItem(s)) {
                ItemEntity e = new ItemEntity(p.serverLevel(), p.getX(), p.getY() + 0.5, p.getZ(), s);
                e.setPickUpDelay(0);
                p.serverLevel().addFreshEntity(e);
            }
            p.sendSystemMessage(Component.literal(line).withStyle(net.minecraft.ChatFormatting.LIGHT_PURPLE));
        }
    }
}
