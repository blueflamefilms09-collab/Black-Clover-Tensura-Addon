package com.newuniverse.nusmp.shishou;

import com.newuniverse.nusmp.shishou.system.SystemService;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Why (owner, 7.x): the sword's abilities are used on the sword item itself. Sneak + right click cycles which of the modes the wielder has OPEN (Telekinesis always, the others once bought with Evolution points in the
 * System screen: {@link SystemService#modeUnlocked}); a plain right click uses the picked mode with the same server-decided routing as the skill key ({@link ShishouGrantService#press}). The picked mode is per player
 * (UUID), kept in memory only and dropped at logout. Cost: one small map entry per wielder, a handful of compares per click, no ticking. Active only while the server setting {@code lockModesBehindNodes} is on (off = the
 * sword's old clicks: sneak + right click opens the Stomach).
 */
public final class SwordModes {
    private SwordModes() {}

    private static final Map<UUID, Integer> PICK = new HashMap<>();

    /** The mode indices the player may use now, in wheel order (Telekinesis first). */
    public static List<Integer> open(ServerPlayer p) {
        List<Integer> out = new ArrayList<>();
        for (ShishouModes.Mode m : ShishouModes.Mode.values()) if (SystemService.modeUnlocked(p, m.id())) out.add(m.ordinal());
        return out;
    }

    /** The picked mode index, or the first open one when the pick is gone or locked. */
    public static int picked(ServerPlayer p) {
        List<Integer> open = open(p);
        Integer cur = PICK.get(p.getUUID());
        return cur != null && open.contains(cur) ? cur : open.get(0);
    }

    /** Sneak + right click: the next open mode. */
    public static void cycle(ServerPlayer p) {
        if (!ShishouService.pressAllowed(p) || !SystemService.wielder(p)) return;
        List<Integer> open = open(p);
        int cur = picked(p);
        int next = open.get((open.indexOf(cur) + 1) % open.size());
        PICK.put(p.getUUID(), next);
        ShishouModes.Mode m = ShishouModes.byIndex(next);
        p.displayClientMessage(Component.literal("Sword mode: " + (m == ShishouModes.Mode.TELEKINESIS && ShishouConfig.loyaltyThrow() ? "Throw" : m.english()) + (open.size() == 1 ? " (buy more in the System screen)" : "")).withStyle(ChatFormatting.AQUA), true);
    }

    /** Plain right click: use the picked mode. */
    public static void use(ServerPlayer p) {
        if (!SystemService.wielder(p)) return;
        ShishouGrantService.pressFromSword(p, picked(p));
    }

    public static void forget(UUID id) { PICK.remove(id); }
}
