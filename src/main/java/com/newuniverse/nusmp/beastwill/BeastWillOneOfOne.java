package com.newuniverse.nusmp.beastwill;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.ArrayList;
import java.util.List;

/**
 * 6.80.1 (owner): the top-tier (legendary, SS) Beast Wills are 1-of-1 and a claim lasts three real days: then the will goes back into the world's pool (the holder loses it, anyone may get its core again). A will a
 * player already held before this rule starts its three days at their next login. Server only; runs at login and once a minute per player, reads one small ledger map, writes only when a will expires.
 */
public final class BeastWillOneOfOne {
    private BeastWillOneOfOne() {}

    public static void enforce(ServerPlayer p) {
        if (p.getServer() == null) return;
        BeastWillState s = BeastWillStore.peek(p);
        if (s == null || s.wills.isEmpty()) return;
        BeastWillLedger ledger = BeastWillLedger.get(p.getServer());
        long today = System.currentTimeMillis() / 86_400_000L;
        String me = p.getUUID().toString();
        List<String> lost = new ArrayList<>();
        for (String id : s.wills.keySet()) {
            BeastWillDef d = BeastWillCatalog.get(id);
            if (d == null || !d.legendary()) continue;
            if (!ledger.hasEntry(id)) ledger.claim(id, me, today);               // held before the rule: three days from now
            else if (!ledger.heldBy(id, me, today)) lost.add(id);
        }
        for (String id : lost) {
            s.wills.remove(id);
            if (id.equals(s.active)) { s.active = ""; s.phase = BeastWillRules.OFF; }
            if (ledger.takenByOther(id, today, me) == false) ledger.release(id);        // the claim ran out: the will is free again
            p.displayClientMessage(Component.literal("Your " + BeastWillText.name(BeastWillCatalog.get(id)) + " has returned to the world.").withStyle(ChatFormatting.GOLD), false);
        }
        if (!lost.isEmpty()) BeastWillManager.markDirty(p);
    }
}
