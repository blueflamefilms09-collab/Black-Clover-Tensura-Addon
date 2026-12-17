package com.newuniverse.nusmp.client.grimoire;

import com.newuniverse.nusmp.blackclover.GrimoireItem;
import com.newuniverse.nusmp.blackclover.GrimoireSlot;
import com.newuniverse.nusmp.book.GrimoireBook;
import com.newuniverse.nusmp.grimoire.CanonBook;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;

import java.util.HashMap;
import java.util.Map;

/**
 * Why (5.94.0): a character's grimoire names its magic after them ("Yuno's Wind Magic"). Once a second the client looks at the grimoires the local player holds (hands, grimoire slot, inventory:
 * only their own) and publishes magic -> first name for {@link GrimoireBook#canonOwners}, which the skill name reads. Cost: one pass over the inventory per second, one small map; client only.
 */
public final class GrimoireCanonNames {
    private GrimoireCanonNames() {}

    private static int tick;

    public static void init() {
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post e) -> {
            if (++tick % 20 != 0) return;
            LocalPlayer p = Minecraft.getInstance().player;
            if (p == null) { GrimoireBook.canonOwners = Map.of(); return; }
            Map<String, String> m = new HashMap<>();
            add(m, p, GrimoireSlot.get(p));
            add(m, p, p.getMainHandItem());
            add(m, p, p.getOffhandItem());
            for (ItemStack s : p.getInventory().items) add(m, p, s);
            GrimoireBook.canonOwners = m.isEmpty() ? Map.of() : Map.copyOf(m);
        });
    }

    private static void add(Map<String, String> m, LocalPlayer p, ItemStack s) {
        if (s == null || s.isEmpty() || !GrimoireItem.isOwnedBy(s, p.getUUID())) return;
        CompoundTag tag = GrimoireItem.data(s);
        CanonBook b = CanonBook.byId(tag.getString("Canon"));
        String magic = tag.getString("Magic");
        if (b == null || magic.isEmpty()) return;
        int sp = b.owner.indexOf(' ');
        m.putIfAbsent(magic, sp > 0 ? b.owner.substring(0, sp) : b.owner);
    }
}
