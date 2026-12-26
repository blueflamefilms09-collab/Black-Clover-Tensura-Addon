package com.newuniverse.nusmp.blackcat;

import com.newuniverse.nusmp.shishou.ShishouItem;
import com.newuniverse.nusmp.shishou.ShishouService;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Why: the sword bond. It is on only while a player of the line holds the one Shinso sword as its wielder, and it is asked fresh every time, so it ends the moment the sword or the race changes.
 * Every buff has its own switch in {@link BlackCatConfig}. Nothing here ticks; it only keeps a few game times per player.
 */
public final class BlackCatBond {
    private BlackCatBond() {}

    private static final class State { long twinUntil, twinReadyAt, armourUntil, armourReadyAt; }

    private static final Map<UUID, State> STATES = new HashMap<>();

    static boolean active(ServerPlayer p) {
        BlackCatConfig c = BlackCatConfig.get();
        if (!c.enabled || !c.swordBond || BlackCat.stepOf(p) == 0) return false;
        try {
            return ShishouService.holding(p);
        } catch (RuntimeException | LinkageError e) {
            return false;
        }
    }

    /** Twin Cast: called by the sword after one of its spells lands for its wielder. */
    public static void swordCast(ServerPlayer p) {
        BlackCatConfig c = BlackCatConfig.get();
        if (!c.twinCast || !active(p)) return;
        State s = STATES.computeIfAbsent(p.getUUID(), k -> new State());
        long now = p.level().getGameTime();
        if (BlackCatRules.waiting(now, s.twinReadyAt)) return;
        s.twinReadyAt = now + c.twinCastWaitSeconds * 20L;
        s.twinUntil = now + c.twinCastSeconds * 20L;
    }

    /** A melee hit of the player: Shared Skills' bonus, and Twin Cast's if it is waiting (spent by this hit). */
    static float melee(ServerPlayer p, float amount) {
        BlackCatConfig c = BlackCatConfig.get();
        if (!active(p)) return amount;
        double bonus = c.sharedSkills ? c.sharedMelee : 0;
        State s = STATES.get(p.getUUID());
        if (s != null && c.twinCast && BlackCatRules.waiting(p.level().getGameTime(), s.twinUntil)) {
            bonus += c.twinCastDamage;
            s.twinUntil = 0;
            com.newuniverse.nusmp.quests.NusmpEvents.fire(p, "blackcat.twin_cast");
        }
        return (float) (amount * (1 + bonus));
    }

    /** Sword Armour: damage the player is about to take. Starts by itself when the blow would leave them low; never during the Awakening. */
    static float armour(ServerPlayer p, float amount) {
        BlackCatConfig c = BlackCatConfig.get();
        if (!c.swordArmour || BlackCatAwakening.active(p) || !active(p)) return amount;
        State s = STATES.computeIfAbsent(p.getUUID(), k -> new State());
        long now = p.level().getGameTime();
        if (!BlackCatRules.waiting(now, s.armourUntil)) {
            if (BlackCatRules.waiting(now, s.armourReadyAt) || p.getHealth() - amount >= p.getMaxHealth() * c.swordArmourBelow) return amount;
            s.armourUntil = now + c.swordArmourSeconds * 20L;
            s.armourReadyAt = now + c.swordArmourWaitSeconds * 20L;
            com.newuniverse.nusmp.quests.NusmpEvents.fire(p, "blackcat.armour");
            p.displayClientMessage(Component.translatableWithFallback("anime_multiverse.black_cat.sword_armour", "The sword wraps around you."), true);
        }
        return (float) (amount * Math.max(0, 1 - c.swordArmourReduction));
    }

    /** Black Thunder Blade: the awakened hit is the sword's own. */
    static boolean blade(ServerPlayer p) {
        return BlackCatConfig.get().thunderBlade && p.getMainHandItem().getItem() instanceof ShishouItem && active(p);
    }

    /** Faster Bond Growth: how many times a deed counts. */
    static int deeds(ServerPlayer p) {
        BlackCatConfig c = BlackCatConfig.get();
        return c.fasterGrowth && active(p) ? Math.max(1, c.fasterGrowthFactor) : 1;
    }

    /** Admin: Twin Cast and Sword Armour are ready again. */
    static void ready(ServerPlayer p) { STATES.remove(p.getUUID()); }
}
