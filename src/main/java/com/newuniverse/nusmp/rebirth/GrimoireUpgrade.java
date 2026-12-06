package com.newuniverse.nusmp.rebirth;

import com.newuniverse.nusmp.blackclover.GrimoireCover;
import com.newuniverse.nusmp.blackclover.GrimoireItem;
import com.newuniverse.nusmp.blackclover.GrimoirePages;
import com.newuniverse.nusmp.blackclover.GrimoireSlot;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;

/**
 * 5.19.0: the Sigil of Ascension raises the user's grimoire one rung on its cover ladder (3 leaves -> 4 -> 5, spade -> double -> triple, heart -> two hearts, diamond -> five-sided).
 * The ladder is pure ({@link #next}); the black and god-tier covers, and the top rungs, never move. The skill keeps its pages; the carried grimoire items are renewed with the new cover.
 */
public final class GrimoireUpgrade {
    private GrimoireUpgrade() {}

    /** The next cover, or null when the cover is at the top of its ladder (or is not on one). */
    public static GrimoireCover next(GrimoireCover c) {
        return switch (c) {
            case THREE_LEAF -> GrimoireCover.FOUR_LEAF;
            case FOUR_LEAF -> GrimoireCover.FIVE_LEAF;
            case SPADE -> GrimoireCover.DOUBLE_SPADE;
            case DOUBLE_SPADE -> GrimoireCover.TRIPLE_SPADE;
            case HEART, CRACKED_HEART -> GrimoireCover.TWO_HEART;
            case DIAMOND, CRACKED_DIAMOND -> GrimoireCover.FIVE_SIDED;
            default -> null;
        };
    }

    /** Raises the player's grimoire. Returns the new cover, or null when there is no grimoire or it is already at the top. Server only. */
    public static GrimoireCover apply(ServerPlayer p) {
        var opt = GrimoirePages.grimoireOf(p);
        if (opt.isEmpty()) return null;
        var inst = opt.get();
        GrimoireCover to = next(GrimoirePages.coverOf(inst));
        if (to == null) return null;
        var magic = GrimoirePages.magicOf(inst);
        inst.getOrCreateTag().putString("Cover", to.name());
        inst.getOrCreateTag().putInt("Leaves", to.tier);
        inst.markDirty();
        GrimoireSlot.replaceOwned(p, old -> GrimoireItem.create(p, to, magic, null));
        Inventory inv = p.getInventory();
        for (int s = 0; s < inv.getContainerSize(); s++)
            if (GrimoireItem.isOwnedBy(inv.getItem(s), p.getUUID())) inv.setItem(s, GrimoireItem.create(p, to, magic, null));
        return to;
    }
}
