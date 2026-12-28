package com.newuniverse.nusmp.cloak;

import com.newuniverse.nusmp.classarmour.ClassArmourBonus;
import com.newuniverse.nusmp.classarmour.ClassArmourRules.Bonus;
import com.newuniverse.nusmp.item.CuriosLink;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.Map;
import java.util.UUID;

/** The passive effects of the cores in a worn cloak. They are added to the set bonuses of the class armours ({@link ClassArmourBonus#value}), so every rule and cap of those holds. Server thread; one look a second per player, forgotten at log-out and respawn. */
public final class CloakPower {
    private CloakPower() {}

    private static final Map<UUID, Map<Bonus, Double>> ON = new java.util.HashMap<>();

    /** The cloak someone wears: in the chest place (armour stands too) or in the Curios place; EMPTY if none. */
    public static ItemStack worn(LivingEntity e, int maxAgeTicks) {
        ItemStack chest = e.getItemBySlot(EquipmentSlot.CHEST);
        if (chest.getItem() instanceof CloakItem) return chest;
        if (e instanceof Player) for (ItemStack s : CuriosLink.equippedCached(e, maxAgeTicks)) if (s.getItem() instanceof CloakItem) return s;
        return ItemStack.EMPTY;
    }

    /** What the cores of the cloak add to number {@code n} of a bonus. */
    public static double value(LivingEntity e, Bonus b, int n) {
        if (ON.isEmpty() || !(e instanceof ServerPlayer)) return 0;
        Map<Bonus, Double> m = ON.get(e.getUUID()); Double share = m == null ? null : m.get(b);
        return share == null ? 0 : share * b.full(n);
    }

    /** Once a second per player, and at once after sewing or putting on. */
    static void look(ServerPlayer p, int maxAgeTicks) {
        ItemStack s = CloakConfig.on() ? worn(p, maxAgeTicks) : ItemStack.EMPTY;
        Map<Bonus, Double> now = s.isEmpty() ? Map.of() : CloakCores.shares(CloakDesign.of(s).cores(), CloakConfig.cores(), CloakConfig.strength()), was = ON.getOrDefault(p.getUUID(), Map.of());
        if (now.equals(was)) return;
        if (now.isEmpty()) ON.remove(p.getUUID()); else ON.put(p.getUUID(), now);
        ClassArmourBonus.refresh(p);
    }
    static void forget(UUID id) { ON.remove(id); }
}
