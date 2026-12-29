package com.newuniverse.nusmp.charter;

import com.newuniverse.nusmp.blackclover.GrimoireItem;
import com.newuniverse.nusmp.blackclover.GrimoireSlot;
import com.newuniverse.nusmp.blackclover.MagicType;
import com.newuniverse.nusmp.grimoire.CanonBook;
import com.newuniverse.nusmp.grimoire.CanonNaming;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

/**
 * Why (owner): character grimoires are one of one. The owner of record of each {@link CanonBook} is kept next to the boss drop lock in {@link ModWorldDropData}, and the two always agree: whoever binds
 * a character's grimoire also holds the drop claim of that character's boss, so the boss never leaves a second one. The lock is the player's until an operator releases it (logout, death, a new dimension
 * or a lost grimoire do not free it). Asked only when a grimoire is bound and once per login; nothing runs per tick. {@code charter.oneOfOne = false}: binding asks nobody, as before.
 */
public final class CanonLock {
    private CanonLock() {}

    /** The boss that drops this character's grimoire, or null. */
    static CharterTable.Boss bossOf(CanonBook book) {
        for (CharterTable.Boss b : CharterTable.all()) if (CharterMagic.canonOf(b) == book) return b;
        return null;
    }

    /** True when the grimoire cannot be bound by this player now (it has another master, or there is no room for it); the player is told. Call it before anything is granted or used up. */
    public static boolean refuses(ServerPlayer p, CanonBook book) {
        if (book == null) return false;
        DropLedger.Claim master = ModWorldDropData.get(p.getServer()).master(book.id());
        if (CanonLockRules.mayBind(CharterConfig.oneOfOne(), master, p.getUUID())) {
            if (p.getInventory().getFreeSlot() >= 0) return false;
            // a grimoire made with a full inventory falls to the ground without the character on it, and the one copy would be gone
            p.sendSystemMessage(Component.translatableWithFallback("message.anime_multiverse.canon_lock.room", "Make room in your inventory first: this grimoire needs a free place.").withStyle(ChatFormatting.GRAY));
            return true;
        }
        String magic = MagicType.byName(book.magic).displayName;
        p.sendSystemMessage((CanonLockRules.hasBasicVersion(book.magic)
                ? Component.translatableWithFallback("message.anime_multiverse.canon_lock.taken", "%s's grimoire already has a master: %s. There is only one in this world. The basic version of %s is still open to you.", book.owner, master.name(), magic)
                : Component.translatableWithFallback("message.anime_multiverse.canon_lock.taken_only", "%s's grimoire already has a master: %s. There is only one in this world, and %s has no basic version.", book.owner, master.name(), magic))
                .withStyle(ChatFormatting.RED));
        return true;
    }

    /** The player holds this character's grimoire bound: the first one becomes the owner of record. Repeating it changes nothing. */
    public static void bound(ServerPlayer p, CanonBook book) {
        if (book == null) return;
        ModWorldDropData data = ModWorldDropData.get(p.getServer());
        boolean first = data.markMaster(book.id(), p.getUUID(), p.getGameProfile().getName());
        if (!CharterConfig.oneOfOne() || !p.getUUID().equals(data.master(book.id()).id())) return;
        boolean drop = agree(p.getServer(), data, book);
        if (first || drop) p.getServer().overworld().getDataStorage().save();      // now, not at the next autosave: a crash must not lose the lock while the grimoire is already bound
    }

    /** Makes the boss's drop claim follow the owner of record. True when it changed. */
    private static boolean agree(MinecraftServer server, ModWorldDropData data, CanonBook book) {
        CharterTable.Boss boss = bossOf(book);
        DropLedger.Claim master = data.master(book.id());
        if (boss == null || master == null || !data.handDrop(boss.id(), master)) return false;
        CharterNet.sendAll(data);
        return true;
    }

    /** Is the grimoire of this boss bound to somebody? Then it is not lost, although the item is used up. */
    public static boolean isBound(MinecraftServer server, String bossId) {
        CanonBook book = CharterMagic.canonOf(CharterTable.byId(bossId));
        return CharterConfig.oneOfOne() && book != null && ModWorldDropData.get(server).master(book.id()) != null;
    }

    /** At login: a grimoire bound before this rule existed (or before its lock was released) gets its owner of record. */
    static void onLogin(ServerPlayer p) {
        seen(p, GrimoireSlot.get(p));
        Inventory inv = p.getInventory();
        for (int s = 0; s < inv.getContainerSize(); s++) seen(p, inv.getItem(s));
    }

    private static void seen(ServerPlayer p, ItemStack stack) {
        if (GrimoireItem.isOwnedBy(stack, p.getUUID())) bound(p, CanonBook.byId(GrimoireItem.data(stack).getString(CanonNaming.TAG)));
    }

    /** Operator: gives the lock to another player (null = nobody: the grimoire and its boss drop are free again). Returns the old owner of record, or null. A grimoire already bound is never taken from its holder. */
    static DropLedger.Claim hand(MinecraftServer server, CanonBook book, ServerPlayer to, String by) {
        ModWorldDropData data = ModWorldDropData.get(server);
        DropLedger.Claim old = data.clearMaster(book.id(), by);
        CharterTable.Boss boss = bossOf(book);
        if (to != null) bound(to, book);
        else if (old != null && boss != null && data.adminClear(boss.id(), by) != null) CharterNet.sendAll(data);
        return old;
    }
}
