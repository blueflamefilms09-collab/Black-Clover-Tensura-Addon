package com.newuniverse.nusmp.client;

import com.newuniverse.nusmp.core.CatchLog;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

/**
 * The only way the mod registers client item extensions (6.72.4, owner: mandatory; ClientExtGuardTest fails the build on a raw call). Why: NeoForge throws on a second registration for the same item and that
 * killed the client at start (6.69.0 crash, Gacha armour claimed by two classes). One item at a time; a duplicate is logged once and skipped, the first claim stays. Client only.
 */
public final class ClientExt {
    private ClientExt() {}

    public static void register(RegisterClientExtensionsEvent e, IClientItemExtensions ext, Item... items) {
        for (Item item : items) {
            try { e.registerItem(ext, item); }
            catch (IllegalStateException duplicate) { CatchLog.once("client extension already claimed: " + BuiltInRegistries.ITEM.getKey(item), duplicate); }
        }
    }
}
