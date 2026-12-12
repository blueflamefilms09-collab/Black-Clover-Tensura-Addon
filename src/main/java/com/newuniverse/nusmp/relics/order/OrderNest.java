package com.newuniverse.nusmp.relics.order;

import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BundleContents;
import net.minecraft.world.item.component.ItemContainerContents;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * The stacks inside a stack, one level deep: a shulker box (and any item that keeps its contents in the container component) and a bundle. Reading is
 * cheap (a component lookup); writing rebuilds the component, because the contents of a component are immutable. This is the only place that touches
 * those two component types.
 */
final class OrderNest {
    private OrderNest() {}

    /** The stacks in a container component, by slot (EMPTY included), or an empty list. */
    static List<ItemStack> container(ItemStack parent) {
        if (parent == null || parent.isEmpty()) return List.of();
        ItemContainerContents c = parent.get(DataComponents.CONTAINER);
        if (c == null) return List.of();
        int n = c.getSlots();
        List<ItemStack> out = new ArrayList<>(n);
        for (int i = 0; i < n; i++) out.add(c.getStackInSlot(i));
        return out;
    }

    /** The stacks in a bundle, in the bundle's own order, or an empty list. */
    static List<ItemStack> bundle(ItemStack parent) {
        if (parent == null || parent.isEmpty()) return List.of();
        BundleContents b = parent.get(DataComponents.BUNDLE_CONTENTS);
        if (b == null) return List.of();
        List<ItemStack> out = new ArrayList<>();
        for (ItemStack s : b.items()) out.add(s);
        return out;
    }

    /** 5.29.0: mods whose bags keep their contents behind the item-handler capability (Sophisticated Backpacks and Storage). Only their items are asked, so every other stack stays a component lookup. */
    private static final Set<String> HANDLER_MODS = Set.of("sophisticatedbackpacks", "sophisticatedstorage");
    private static final int HANDLER_MAX_SLOTS = 256;

    private static IItemHandler handlerOf(ItemStack parent) {
        if (parent == null || parent.isEmpty() || !HANDLER_MODS.contains(BuiltInRegistries.ITEM.getKey(parent.getItem()).getNamespace())) return null;
        try {
            return parent.getCapability(Capabilities.ItemHandler.ITEM);
        } catch (RuntimeException | LinkageError e) {                  // a bag that cannot be read is not looked into, it is never a crash
            return null;
        }
    }

    /** The stacks in a Sophisticated Backpack / Storage bag (through its item-handler capability), by slot, or an empty list. */
    static List<ItemStack> handler(ItemStack parent) {
        IItemHandler h = handlerOf(parent);
        if (h == null) return List.of();
        int n = Math.min(h.getSlots(), HANDLER_MAX_SLOTS);
        List<ItemStack> out = new ArrayList<>(n);
        for (int i = 0; i < n; i++) out.add(h.getStackInSlot(i));
        return out;
    }

    /** Replaces the stack at a slot of a bag's handler (EMPTY takes it out). False when the bag refuses; the old stack is put back then. */
    static boolean replaceInHandler(ItemStack parent, int index, ItemStack with) {
        IItemHandler h = handlerOf(parent);
        if (h == null || index < 0 || index >= Math.min(h.getSlots(), HANDLER_MAX_SLOTS)) return false;
        ItemStack old = h.getStackInSlot(index).copy();
        ItemStack taken = h.extractItem(index, old.getCount(), false);
        if (taken.isEmpty() && !old.isEmpty()) return false;
        if (with == null || with.isEmpty()) return true;
        ItemStack rest = h.insertItem(index, with.copy(), false);
        if (rest.isEmpty()) return true;
        h.insertItem(index, taken, false);                              // refused: the relic goes back where it was
        return false;
    }

    /** How many non-empty stacks are inside (a shulker's and a bundle's contents together). */
    static int count(ItemStack parent) {
        int n = 0;
        for (ItemStack s : handler(parent)) if (!s.isEmpty()) n++;
        for (ItemStack s : container(parent)) if (!s.isEmpty()) n++;
        for (ItemStack s : bundle(parent)) if (!s.isEmpty()) n++;
        return n;
    }

    /** Replaces the stack at a slot of the container component (EMPTY removes it). False if the slot does not exist. */
    static boolean replaceInContainer(ItemStack parent, int index, ItemStack with) {
        ItemContainerContents c = parent.get(DataComponents.CONTAINER);
        if (c == null || index < 0 || index >= c.getSlots()) return false;
        NonNullList<ItemStack> list = NonNullList.withSize(c.getSlots(), ItemStack.EMPTY);
        c.copyInto(list);
        list.set(index, with == null ? ItemStack.EMPTY : with);
        parent.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(list));
        return true;
    }

    /** Replaces the stack at a position of the bundle (EMPTY removes it). False if the position does not exist. */
    static boolean replaceInBundle(ItemStack parent, int index, ItemStack with) {
        List<ItemStack> list = bundle(parent);
        if (index < 0 || index >= list.size()) return false;
        List<ItemStack> next = new ArrayList<>();
        for (int i = 0; i < list.size(); i++) {
            ItemStack s = i == index ? with : list.get(i);
            if (s != null && !s.isEmpty()) next.add(s.copy());
        }
        BundleContents.Mutable m = new BundleContents.Mutable(BundleContents.EMPTY);
        for (int i = next.size() - 1; i >= 0; i--) m.tryInsert(next.get(i));       // a bundle keeps its newest first: put the last one in first
        parent.set(DataComponents.BUNDLE_CONTENTS, m.toImmutable());
        return true;
    }
}
