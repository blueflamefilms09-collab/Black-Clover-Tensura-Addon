package com.newuniverse.nusmp.relics.order;

import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** The places a stack can live ({@link StackRef}) and the two things the Order does to one: stamp it and take it away. */
final class StackRefs {
    private StackRefs() {}

    static StackRef container(Container c, int i) {
        return new StackRef() {
            @Override public ItemStack get() { return i < c.getContainerSize() ? c.getItem(i) : ItemStack.EMPTY; }

            @Override public void set(ItemStack s) { if (i < c.getContainerSize()) c.setItem(i, s); }

            @Override public void changed() { c.setChanged(); }
        };
    }

    /**
     * A slot of a player's own inventory (main, armour, off hand). While another menu or the creative screen is open the game does not sync these, or its slot packet is ignored by the client, so a
     * change is written straight into the client's inventory, and noted as known to the client.
     */
    static StackRef inventory(ServerPlayer p, int i) {
        Inventory inv = p.getInventory();
        return new StackRef() {
            @Override public ItemStack get() { return inv.getItem(i); }

            @Override public void set(ItemStack s) { inv.setItem(i, s); }

            @Override
            public void changed() {
                inv.setChanged();
                p.connection.send(new ClientboundContainerSetSlotPacket(ClientboundContainerSetSlotPacket.PLAYER_INVENTORY, 0, i, inv.getItem(i)));
                p.inventoryMenu.findSlot(inv, i).ifPresent(m -> p.inventoryMenu.setRemoteSlot(m, inv.getItem(i)));
            }
        };
    }

    static StackRef slot(Slot slot) {
        return new StackRef() {
            @Override public ItemStack get() { return slot.getItem(); }

            @Override public void set(ItemStack s) { slot.set(s); }

            @Override public void changed() { slot.setChanged(); }
        };
    }

    /** The stack on the mouse cursor of an open menu. */
    static StackRef carried(AbstractContainerMenu menu) {
        return new StackRef() {
            @Override public ItemStack get() { return menu.getCarried(); }

            @Override public void set(ItemStack s) { menu.setCarried(s); }
        };
    }

    /** A stack handed over as an object (a Curios slot): it can be edited in place and emptied, not replaced. */
    static StackRef raw(ItemStack stack) {
        return new StackRef() {
            @Override public ItemStack get() { return stack; }

            @Override public void set(ItemStack s) { if (s == null || s.isEmpty()) stack.setCount(0); }
        };
    }

    static StackRef equipment(LivingEntity e, EquipmentSlot slot) {
        return new StackRef() {
            @Override public ItemStack get() { return e.getItemBySlot(slot); }

            @Override public void set(ItemStack s) { e.setItemSlot(slot, s == null ? ItemStack.EMPTY : s); }
        };
    }

    static StackRef itemEntity(ItemEntity e) {
        return new StackRef() {
            @Override public ItemStack get() { return e.getItem(); }

            @Override
            public void set(ItemStack s) {
                if (s == null || s.isEmpty()) e.discard();
                else e.setItem(s);
            }
        };
    }

    /** A place inside the stack at 'parent': slot 'index' of its container component, or position 'index' of its bundle. */
    static StackRef nested(StackRef parent, int index, boolean bundle) { return nested(parent, index, bundle ? 1 : 0); }

    /** kind: 0 container component, 1 bundle, 2 (5.29.0) a Sophisticated bag's item handler. */
    static StackRef nested(StackRef parent, int index, int kind) {
        return new StackRef() {
            @Override
            public ItemStack get() {
                ItemStack p = parent.get();
                List<ItemStack> l = kind == 1 ? OrderNest.bundle(p) : kind == 2 ? OrderNest.handler(p) : OrderNest.container(p);
                return index >= 0 && index < l.size() ? l.get(index) : ItemStack.EMPTY;
            }

            @Override
            public void set(ItemStack s) {
                ItemStack p = parent.get();
                if (p.isEmpty()) return;
                boolean done = kind == 1 ? OrderNest.replaceInBundle(p, index, s) : kind == 2 ? OrderNest.replaceInHandler(p, index, s) : OrderNest.replaceInContainer(p, index, s);
                if (done) parent.changed();
            }

            @Override public boolean nested() { return true; }

            @Override public void changed() { parent.changed(); }
        };
    }

    /** The unique relics inside the stack at 'parent' as places, last position first (taking one out of a bundle moves the ones after it). */
    static List<StackRef> insideOf(StackRef parent) {
        ItemStack p = parent.get();
        List<StackRef> out = new ArrayList<>();
        if (p.isEmpty()) return out;
        List<ItemStack> c = OrderNest.container(p);
        for (int i = c.size() - 1; i >= 0; i--) if (OrderRelics.uniqueId(c.get(i)) != null) out.add(nested(parent, i, false));
        List<ItemStack> b = OrderNest.bundle(p);
        for (int i = b.size() - 1; i >= 0; i--) if (OrderRelics.uniqueId(b.get(i)) != null) out.add(nested(parent, i, true));
        List<ItemStack> h = OrderNest.handler(p);
        for (int i = h.size() - 1; i >= 0; i--) if (OrderRelics.uniqueId(h.get(i)) != null) out.add(nested(parent, i, 2));
        return out;
    }

    /** Writes a serial onto the stack at this place. True if the stack there carries it afterwards. */
    static boolean stamp(StackRef ref, UUID serial) {
        ItemStack s = ref.get();
        if (s.isEmpty() || serial == null) return false;
        if (ref.nested()) {
            ItemStack copy = s.copy();
            RelicSerial.set(copy, serial);
            ref.set(copy);
        } else {
            RelicSerial.set(s, serial);
            ref.changed();
        }
        return serial.equals(RelicSerial.get(ref.get()));
    }

    /** Takes the stack away. True if the place is empty afterwards. */
    static boolean clear(StackRef ref) {
        if (ref.get().isEmpty()) return true;
        ref.set(ItemStack.EMPTY);
        ref.changed();
        return ref.get().isEmpty();
    }
}
