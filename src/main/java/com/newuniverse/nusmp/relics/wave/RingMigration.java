package com.newuniverse.nusmp.relics.wave;

import com.newuniverse.nusmp.item.CuriosLink;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.IItemHandlerModifiable;

import java.util.Map;

/**
 * 6.48.0: the Millennium Ring became a necklace (it was a hands relic), so a Ring that a player already wears in a Curios "hands" slot is moved, never lost: into a free necklace slot, else
 * the inventory, else dropped at the player's feet. Server only, per player, every 600 ticks and once 5 s after login (tick 100) (a map of the Curios slots is built, so never per tick).
 * Admin: {@code /multiverse relic migrate_ring [player]}. Worst case: one slot-map read per player per 30 s, at most two stack moves per run.
 */
public final class RingMigration {
    private RingMigration() {}

    public static final String ID = "anime_multiverse:millennium_ring";
    public static final int PERIOD = 600;

    /** Where a Ring found in a hands slot goes. */
    public enum Target { NECKLACE, INVENTORY, DROP }

    /** Pure rule: a free necklace slot first, then a free inventory slot, otherwise the floor. */
    public static Target plan(boolean freeNecklace, boolean freeInventory) {
        return freeNecklace ? Target.NECKLACE : freeInventory ? Target.INVENTORY : Target.DROP;
    }

    /** True on the ticks a player is checked (offset by the entity id so the whole server does not do it on one tick). */
    public static boolean due(int tickCount, int entityId) {
        return (tickCount + entityId) % PERIOD == 0 || tickCount == 100;
    }

    static void register() {
        NeoForge.EVENT_BUS.addListener(RingMigration::onTick);
    }

    private static void onTick(PlayerTickEvent.Post e) {
        if (e.getEntity() instanceof ServerPlayer p && p.isAlive() && due(p.tickCount, p.getId())) migrate(p);
    }

    /** Moves every Ring out of the hands slots. Returns how many were moved. */
    public static int migrate(ServerPlayer p) {
        Map<String, IItemHandler> handlers = CuriosLink.slotHandlers(p);
        if (!(handlers.get("hands") instanceof IItemHandlerModifiable hands)) return 0;
        int moved = 0;
        for (int i = 0; i < hands.getSlots() && moved < 2; i++) {
            ItemStack st = hands.getStackInSlot(i);
            if (st.isEmpty() || !ID.equals(String.valueOf(net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(st.getItem())))) continue;
            ItemStack ring = st.copy();
            int neck = freeSlot(handlers.get("necklace"));
            boolean inv = p.getInventory().getFreeSlot() >= 0;
            Target t = plan(neck >= 0, inv);
            hands.setStackInSlot(i, ItemStack.EMPTY);
            switch (t) {
                case NECKLACE -> ((IItemHandlerModifiable) handlers.get("necklace")).setStackInSlot(neck, ring);
                case INVENTORY -> p.getInventory().add(ring);
                default -> p.drop(ring, false);
            }
            moved++;
        }
        return moved;
    }

    private static int freeSlot(IItemHandler h) {
        if (!(h instanceof IItemHandlerModifiable)) return -1;
        for (int i = 0; i < h.getSlots(); i++) if (h.getStackInSlot(i).isEmpty()) return i;
        return -1;
    }
}
