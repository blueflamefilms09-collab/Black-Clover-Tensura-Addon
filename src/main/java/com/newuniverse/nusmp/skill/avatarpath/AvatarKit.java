package com.newuniverse.nusmp.skill.avatarpath;

import io.github.manasmods.tensura.entity.human.CloneEntity;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;

import java.util.ArrayList;
import java.util.List;

/** What an avatar is born with: a weapon of its race (or the one chosen), arrows for a bow and something to eat. It is the avatar's own, so storing the avatar never leaves it behind. */
final class AvatarKit {
    private AvatarKit() {}

    private static final String OWN = "nusmpAvatarKit";

    /** Each choice of {@link AvatarLooks#WEAPONS} after the first: the Tensura item and the vanilla one that stands in for it. */
    private static final String[][] ITEMS = {{}, {"tensura:iron_long_sword", "minecraft:iron_sword"}, {"tensura:iron_katana", "minecraft:iron_sword"},
            {"tensura:iron_great_sword", "minecraft:iron_axe"}, {"tensura:iron_spear", "minecraft:iron_sword"}, {"tensura:iron_kodachi", "minecraft:iron_sword"},
            {"minecraft:iron_axe", "minecraft:iron_axe"}, {"tensura:iron_scythe", "minecraft:iron_hoe"}, {"tensura:short_bow", "minecraft:bow"}};

    private static int own(AvatarRules.Family f) {
        return switch (f) {
            case HUMAN -> 1;
            case VAMPIRE, OGRE -> 2;
            case ORC, GIANT -> 3;
            case LIZARDMAN, MERFOLK -> 4;
            case GOBLIN, BEASTFOLK, SLIME -> 5;
            case DWARF -> 6;
            case WIGHT, DAEMON -> 7;
            case ELF, HARPY -> 8;
        };
    }

    private static Item item(String... ids) {
        for (String id : ids) {
            Item it = BuiltInRegistries.ITEM.get(ResourceLocation.parse(id));
            if (it != Items.AIR) return it;
        }
        return Items.IRON_SWORD;
    }

    private static ItemStack mine(ItemStack s) {
        CompoundTag t = new CompoundTag();
        t.putBoolean(OWN, true);
        s.set(DataComponents.CUSTOM_DATA, CustomData.of(t));
        return s;
    }

    static boolean own(ItemStack s) {
        CustomData d = s.get(DataComponents.CUSTOM_DATA);
        return d != null && d.contains(OWN);
    }

    /** {@code choice} 0 = the race's own weapon. */
    static ItemStack weapon(String key, int choice) {
        int k = choice > 0 && choice < ITEMS.length ? choice : own(AvatarRaces.family(key));
        return mine(new ItemStack(item(ITEMS[k])));
    }

    static void give(CloneEntity c, String key, int choice) {
        ItemStack weapon = weapon(key, choice);
        c.setItemSlot(EquipmentSlot.MAINHAND, weapon);
        AvatarPathService.syncGear(c);
        if (weapon.getItem() instanceof net.minecraft.world.item.ProjectileWeaponItem) store(c, mine(new ItemStack(Items.ARROW, 64)));
        store(c, mine(new ItemStack(Items.BREAD, 16)));
    }

    // ------------------------------------------------------------------ its bag
    /** The slots of a body's bag that are not worn or held. */
    private static List<Integer> bag(CloneEntity c) {
        List<Integer> out = new ArrayList<>();
        for (int n = 0; n < c.inventory.getContainerSize(); n++) if (c.getSlotFromId(n) == null) out.add(n);
        return out;
    }

    /** Puts a stack into the bag, onto a stack of its kind first. False when it is full; {@code s} is then what is left. */
    static boolean store(CloneEntity c, ItemStack s) {
        for (int n : bag(c)) {
            ItemStack there = c.inventory.getItem(n);
            if (!ItemStack.isSameItemSameComponents(there, s)) continue;
            int add = Math.min(s.getCount(), there.getMaxStackSize() - there.getCount());
            if (add <= 0) continue;
            c.inventory.setItem(n, there.copyWithCount(there.getCount() + add));
            s.shrink(add);
            if (s.isEmpty()) return true;
        }
        for (int n : bag(c))
            if (c.inventory.getItem(n).isEmpty()) {
                c.inventory.setItem(n, s);
                return true;
            }
        return false;
    }

    static boolean hasRoom(CloneEntity c) {
        for (int n : bag(c)) if (c.inventory.getItem(n).isEmpty()) return true;
        return false;
    }

    /** How many of an item a body wears, holds and carries. */
    static int count(CloneEntity c, Item item) {
        AvatarPathService.syncGear(c);
        return c.inventory.countItem(item);
    }

    /** Uses up to {@code n} of an item. */
    static void use(CloneEntity c, Item item, int n) {
        AvatarPathService.syncGear(c);
        for (int k = 0; k < c.inventory.getContainerSize() && n > 0; k++) {
            ItemStack s = c.inventory.getItem(k);
            if (!s.is(item)) continue;
            int take = Math.min(n, s.getCount());
            c.inventory.setItem(k, s.copyWithCount(s.getCount() - take));
            n -= take;
        }
    }

    static boolean edible(ItemStack s) {
        var how = s.getUseAnimation();
        return !s.isEmpty() && (how == net.minecraft.world.item.UseAnim.EAT || how == net.minecraft.world.item.UseAnim.DRINK);
    }

    /** It really eats or drinks one of the stack, with whatever that does to it; what is left over (a bottle) goes into its bag. */
    static void eat(CloneEntity c, AvatarRoster.Individual i, ItemStack s) {
        Item item = s.getItem();
        c.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
        c.playSound(s.getUseAnimation() == net.minecraft.world.item.UseAnim.DRINK ? s.getDrinkingSound() : s.getEatingSound(), 1, 1);
        ItemStack left = s.copyWithCount(1).finishUsingItem(c.level(), c);
        s.shrink(1);
        if (!left.isEmpty() && !left.is(item) && !store(c, left)) c.spawnAtLocation(left);
        i.deeds.merge(AvatarGrowth.eaten(item), 1, Integer::sum);
        if (c.getServer() != null) AvatarRoster.get(c.getServer()).setDirty();
    }

    /** The 5 s look into its bag: one thing its next evolution wants it to consume. */
    static void hunger(CloneEntity c, AvatarRoster.Individual i) {
        if (c.getTarget() != null) return;
        for (Item want : AvatarGrowth.wanted(c, i))
            for (int n : bag(c)) {
                ItemStack s = c.inventory.getItem(n);
                if (!s.is(want)) continue;
                eat(c, i, s);
                c.inventory.setItem(n, s);
                return;
            }
    }

    /** Takes everything out of the bag. */
    static List<ItemStack> empty(CloneEntity c) {
        List<ItemStack> out = new ArrayList<>();
        for (int n : bag(c)) {
            ItemStack s = c.inventory.getItem(n);
            if (s.isEmpty()) continue;
            out.add(s.copy());
            c.inventory.setItem(n, ItemStack.EMPTY);
        }
        return out;
    }
}
