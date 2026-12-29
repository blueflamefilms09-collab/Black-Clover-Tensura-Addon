package com.newuniverse.nusmp.skill.pact;

import io.github.manasmods.tensura.storage.TensuraStorages;
import io.github.manasmods.tensura.storage.ep.IExistence;
import io.github.manasmods.tensura.util.EnergyHelper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

/**
 * The debt of a partner who broke a deal (our own system, pack "When somebody breaks it"): as big as the worth of what he got (1 point = 1,000 magicule). Of all magicule he EARNS, a quarter goes to the maker
 * until it is paid ({@link PactRules#debtPay}); it never takes what he already has, and after 14 days the rest is forgiven. "Earns" = his magicule went up since the last 5 second look. Only players with a debt are
 * looked at; the memory of the last value is one number per debtor and is dropped at logout.
 */
public final class PactDebts {
    private PactDebts() {}

    private static final Map<UUID, Double> LAST = new HashMap<>();

    public static void forget(UUID who) { LAST.remove(who); }

    static void sweep(MinecraftServer server, PactStore st) {
        long now = System.currentTimeMillis();
        for (var e : st.players.entrySet()) {
            PactStore.Player data = e.getValue();
            if (data.debts.isEmpty()) continue;
            ServerPlayer debtor = server.getPlayerList().getPlayer(e.getKey());
            Iterator<PactStore.Debt> it = data.debts.iterator();
            while (it.hasNext()) {
                PactStore.Debt d = it.next();
                if (!(d.left > 1e-6) || now - d.since > PactStore.DEBT_FORGIVE_MILLIS) { it.remove(); st.setDirty(); }
            }
            if (debtor == null || data.debts.isEmpty()) { LAST.remove(e.getKey()); continue; }
            IExistence ex;
            try { ex = TensuraStorages.getExistenceFrom(debtor); } catch (RuntimeException | LinkageError none) { continue; }
            if (ex == null) continue;
            double cur = ex.getMagicule();
            Double last = LAST.put(e.getKey(), cur);
            if (last == null || cur <= last) continue;
            double earned = cur - last;
            for (PactStore.Debt d : data.debts) {
                ServerPlayer maker = server.getPlayerList().getPlayer(d.maker);
                if (maker == null || earned <= 0) continue;                                         // the maker is away: nothing is taken until he is back
                double pay = PactRules.debtPay(earned, d.left * 1000.0);
                if (pay <= 0) continue;
                IExistence mex;
                try { mex = TensuraStorages.getExistenceFrom(maker); } catch (RuntimeException | LinkageError none) { continue; }
                if (mex == null) continue;
                ex.setMagicule(Math.max(0.0, ex.getMagicule() - pay));
                mex.setMagicule(Math.min(EnergyHelper.getMaxMagicule(maker), mex.getMagicule() + pay));
                d.left = Math.max(0.0, d.left - pay / 1000.0);
                earned -= pay;
                st.setDirty();
            }
            LAST.put(e.getKey(), ex.getMagicule());
        }
    }

    /** Total points a player still owes. */
    public static double owed(PactStore st, UUID who) {
        PactStore.Player p = st.players.get(who);
        double sum = 0;
        if (p != null) for (PactStore.Debt d : p.debts) sum += Math.max(0.0, d.left);
        return sum;
    }
}
