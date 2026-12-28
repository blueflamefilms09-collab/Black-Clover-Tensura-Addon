package com.newuniverse.nusmp.saiyan;

import com.newuniverse.nusmp.balance.BalanceLaw;
import io.github.manasmods.tensura.storage.TensuraStorages;
import io.github.manasmods.tensura.util.EnergyHelper;
import net.minecraft.server.level.ServerPlayer;

/**
 * Why: a Saiyan's Ki is not a second bar but one of the player's own Tensura pools, shown as "Ki": the AURA pool (battle aura, not magic; the owner's decision, setting {@code kiUsesAura}), or the magicule pool
 * with that setting off (the 3.63.0 way). Tensura saves and regenerates it, and the race only adds to it. This class is the one place the Saiyan code reads and pays that pool: costs are a percentage of the
 * maximum with the pack's cost multiplier ({@link BalanceLaw#cost}), creative players pay nothing, and a player with no Tensura data has no Ki. Server thread only; it names no client class.
 */
public final class SaiyanKi {
    private SaiyanKi() {}

    /** True when Ki is Tensura aura. */
    public static boolean aura() { return SaiyanTreeConfig.get().kiUsesAura; }

    /** The maximum Ki (the pool's maximum). */
    public static double max(ServerPlayer p) {
        try { return Math.max(0.0, aura() ? EnergyHelper.getMaxAura(p) : EnergyHelper.getMaxMagicule(p)); } catch (RuntimeException | LinkageError e) { return 0.0; }
    }

    /** The Ki the player has now. */
    public static double current(ServerPlayer p) {
        var ex = TensuraStorages.getExistenceFrom(p);
        return ex == null ? 0.0 : Math.max(0.0, aura() ? ex.getAura() : ex.getMagicule());
    }

    /** Writes the pool (false: no Tensura data). */
    static boolean set(ServerPlayer p, double value) {
        var ex = TensuraStorages.getExistenceFrom(p);
        if (ex == null) return false;
        if (aura()) ex.setAura(Math.max(0.0, value)); else ex.setMagicule(Math.max(0.0, value));
        ex.markDirty();
        return true;
    }

    /** Gives a price back to the pool. */
    public static void give(ServerPlayer p, double amount) { if (amount > 0) set(p, current(p) + amount); }

    /** Pays a flat amount from the pool; false (and nothing taken) if the player can not afford it. */
    public static boolean take(ServerPlayer p, double amount) {
        if (p.isCreative() || !(amount > 0)) return true;
        double now = current(p);
        return now >= amount && set(p, now - amount);
    }

    /** The cost of {@code percent} of the maximum Ki, with the pack's cost multiplier. */
    public static double cost(ServerPlayer p, double percent) { return BalanceLaw.cost(p, percent, 0.0); }

    public static boolean canPay(ServerPlayer p, double percent) {
        if (p.isCreative() || percent <= 0.0) return true;
        return current(p) >= cost(p, percent);
    }

    /** Pays {@code percent} of the maximum Ki; false (and nothing taken) if the player can not afford it. */
    public static boolean pay(ServerPlayer p, double percent) {
        return p.isCreative() || percent <= 0.0 || take(p, cost(p, percent));
    }

    /** Gives back {@code percent} of the maximum Ki, never past the maximum. */
    public static void regen(ServerPlayer p, double percent) {
        if (percent <= 0.0) return;
        double max = max(p), now = current(p);
        if (max > 0.0 && now < max) set(p, Math.min(max, now + max * percent / 100.0));
    }
}
