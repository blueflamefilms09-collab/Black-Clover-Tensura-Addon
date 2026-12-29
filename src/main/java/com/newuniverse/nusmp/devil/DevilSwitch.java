package com.newuniverse.nusmp.devil;

import com.newuniverse.nusmp.devil.phase2.DevilLedger;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.ArrayList;
import java.util.List;

/**
 * 5.65.0: switching the ACTIVE devil among the contracts you hold. The active devil sets the contract's tier and attribute (the stats, the Devil Arts, the look); the others stay held in the ledger. A switch is refused
 * while the devil is let in or the union runs, and rests 60 s per player. Server only; a ledger read and three field writes, no entity, no packet beyond the usual contract sync.
 */
public final class DevilSwitch {
    private DevilSwitch() {}

    static final String AT = "anime_multiverse_devil_switch_at";
    public static final int REST_TICKS = 1200;

    /** Pure: the devil after {@code current} in {@code held} (wraps; the first when current is not held; null when nothing to switch to). */
    public static String next(List<String> held, String current) {
        if (held.size() < 2) return null;
        int i = held.indexOf(current);
        return held.get((i + 1) % held.size());
    }

    public static String[] held(ServerPlayer p) {
        List<String> out = new ArrayList<>();
        for (var pact : DevilLedger.get(p.getServer()).pacts(p.getUUID())) if (WorldDevil.byId(pact.devil()) != null) out.add(pact.devil());
        return out.toArray(new String[0]);
    }

    /** @param id a held devil's id, or null for the next one. True when the active devil changed. */
    public static boolean to(ServerPlayer p, String id) {
        DevilContract c = DevilStore.peek(p);
        if (c == null || !c.hasContract()) return say(p, "You hold no devil contract.");
        List<String> held = java.util.Arrays.asList(held(p));
        String want = id == null ? next(held, c.devil) : id;
        if (want == null) return say(p, "You hold only one devil.");
        if (!held.contains(want)) return say(p, "You hold no contract with that devil.");
        if (want.equals(c.devil)) return say(p, "That devil is already your active one.");
        if (c.assimilating || c.inUnion()) return say(p, "Push the devil back first: you cannot change devils while one is let in.");
        long now = DevilContracts.time(p);
        long last = p.getPersistentData().getLong(AT);
        if (!p.isCreative() && last > 0 && now - last < REST_TICKS) return say(p, "The devils are still settling (" + ((REST_TICKS - (now - last)) / 20 + 1) + " s).");
        WorldDevil d = WorldDevil.byId(want);
        c.devil = d.id();
        c.tier = d.tier();
        c.attribute = d.attribute();
        p.getPersistentData().putLong(AT, now);
        DevilContracts.applyStats(p, c);
        DevilContracts.syncNow(p, c);
        p.sendSystemMessage(Component.literal("Your active devil is now " + d.name() + ".").withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD));
        return true;
    }

    private static boolean say(ServerPlayer p, String m) { p.displayClientMessage(Component.literal(m).withStyle(ChatFormatting.RED), true); return false; }
}
