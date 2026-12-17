package com.newuniverse.nusmp.devil;

import com.newuniverse.nusmp.blackclover.GrimoireCover;
import com.newuniverse.nusmp.blackclover.GrimoireItem;
import com.newuniverse.nusmp.blackclover.GrimoirePages;
import com.newuniverse.nusmp.blackclover.GrimoireSlot;
import com.newuniverse.nusmp.devil.phase2.DevilLedger;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;

/**
 * Why (5.53.0): what a signed contract does to the grimoire and to the player's room for more devils. Capacity: the devils held (the phase 2 ledger) are counted and a new one that would go past the capacity is
 * refused before anything is paid. Darkening: any contract turns a grimoire that is not yet devil-bound into a five-leaf (Spade: triple spade), the way the old grimoire pact already did; the magic, pages and
 * mastery stay. One-off server work per signing, bounded by the inventory size; no tick work, no packet.
 */
public final class DevilMerge {
    private DevilMerge() {}

    /** Null when the player may sign {@code d}; else why not. Not run for creative players or when the setting is off. */
    public static String capacityRefusal(ServerPlayer p, WorldDevil d) {
        if (!DevilConfig.capacityOn() || (p.isCreative() && DevilConfig.capacityCreativeBypass())) return null;
        int lows = 0, mids = 0, used = 0;
        for (var pact : DevilLedger.get(p.getServer()).pacts(p.getUUID())) {
            WorldDevil h = WorldDevil.byId(pact.devil());
            if (h == null || h.id().equals(d.id())) continue;
            if (h.tier() == DevilTier.LOW) lows++;
            if (h.tier() == DevilTier.MID) mids++;
            used += DevilCapacity.points(h.tier());
        }
        return DevilCapacity.refusal(d.tier(), lows, mids, used, DevilConfig.capacityPoints());
    }

    /** After a signing: darken the grimoire (setting {@code devil.capacity.darkenOnContract}). Returns true when the cover changed. */
    public static boolean darken(ServerPlayer p) {
        if (!DevilConfig.darkenOnContract()) return false;
        var opt = GrimoirePages.grimoireOf(p);
        if (opt.isEmpty()) return false;
        var inst = opt.get();
        GrimoireCover now = GrimoirePages.coverOf(inst);
        if (now.isForbidden()) return false;                                                        // already devil-bound (five-leaf, triple spade, black magic)
        GrimoireCover dark = now.kingdom == com.newuniverse.nusmp.blackclover.Kingdom.SPADE ? GrimoireCover.TRIPLE_SPADE : GrimoireCover.FIVE_LEAF;
        var magic = GrimoirePages.magicOf(inst);
        inst.getOrCreateTag().putString("Cover", dark.name());
        inst.getOrCreateTag().putInt("Leaves", dark.tier);
        inst.markDirty();
        GrimoireSlot.replaceOwned(p, old -> GrimoireItem.create(p, dark, magic, null));
        Inventory inv = p.getInventory();
        for (int s = 0; s < inv.getContainerSize(); s++)
            if (GrimoireItem.isOwnedBy(inv.getItem(s), p.getUUID())) inv.setItem(s, GrimoireItem.create(p, dark, magic, null));
        p.sendSystemMessage(Component.literal("Your grimoire darkens and grows a fifth leaf: " + dark.displayName() + ". Its magic and pages stay.").withStyle(ChatFormatting.DARK_RED));
        return true;
    }
}
