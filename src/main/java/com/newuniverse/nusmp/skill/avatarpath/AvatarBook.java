package com.newuniverse.nusmp.skill.avatarpath;

import io.github.manasmods.tensura.entity.human.CloneEntity;
import io.github.manasmods.tensura.recipe.RefiningRecipe;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/**
 * The recipe book of the avatars: every recipe of the game and of all installed mods, by what it makes. That is how they cook Farmer's Delight meals, brew Tensura's potions and forge the gear
 * of mods nobody told them about. It is written once per data pack load (one walk over the recipes) and then only looked up; one crafting attempt tries at most {@link #TRIES} recipes.
 */
final class AvatarBook {
    /** Where a thing is made. */
    enum Bench { HAND, TABLE, FIRE, POT, STAND }

    /** One way to make something. {@code with} is eaten up; {@code vessel} is the bowl or bottle it is served in. */
    record Way(ItemStack out, List<Ingredient> with, Bench bench, ItemStack vessel) {}

    static final int TRIES = 160;
    private static final ResourceLocation COOKING = ResourceLocation.parse("farmersdelight:cooking");
    static final ResourceLocation POT = ResourceLocation.parse("farmersdelight:cooking_pot");

    private static RecipeManager from;
    private static Collection<RecipeHolder<?>> stamp;
    private static AvatarBook book;

    final Map<Item, List<Way>> ways = new HashMap<>();
    final List<Way> gear = new ArrayList<>(), meals = new ArrayList<>(), potions = new ArrayList<>();
    private final Map<Item, ItemStack> smelted = new IdentityHashMap<>();

    static AvatarBook of(ServerLevel level) {
        RecipeManager m = level.getRecipeManager();
        if (book == null || from != m || stamp == null || stamp.size() != m.getRecipes().size()) {
            from = m;
            stamp = m.getRecipes();
            book = new AvatarBook(level, stamp);
        }
        return book;
    }

    static void forget() { book = null; from = null; stamp = null; }

    private AvatarBook(ServerLevel level, Collection<RecipeHolder<?>> all) {
        for (RecipeHolder<?> h : all) {
            try { read(level, h.value()); } catch (RuntimeException | LinkageError odd) { /* a mod's recipe that cannot be read this way is one they never learn */ }
        }
    }

    private void read(ServerLevel level, Recipe<?> r) {
        RecipeType<?> type = r.getType();
        if (type == RecipeType.SMELTING) {
            ItemStack out = r.getResultItem(level.registryAccess());
            if (!out.isEmpty() && !r.getIngredients().isEmpty()) for (ItemStack in : r.getIngredients().getFirst().getItems()) smelted.putIfAbsent(in.getItem(), out);
            return;
        }
        Bench bench;
        ItemStack vessel = ItemStack.EMPTY;
        List<Ingredient> with = new ArrayList<>();
        if (type == RecipeType.CRAFTING) {
            if (r.isSpecial()) return;
            bench = r.canCraftInDimensions(2, 2) ? Bench.HAND : Bench.TABLE;
        } else if (r instanceof RefiningRecipe refine) {
            bench = Bench.STAND;
            if (refine.getInput().isEmpty()) return;
            with.add(Ingredient.of(refine.getInput()));                          // the bottle: checked by its item, which is what a flask of water is
        } else if (COOKING.equals(BuiltInRegistries.RECIPE_TYPE.getKey(type))) {
            bench = Bench.POT;
            vessel = container(r);
        } else return;
        ItemStack out = r.getResultItem(level.registryAccess());
        if (out.isEmpty()) return;
        for (Ingredient i : r.getIngredients()) if (!i.isEmpty()) with.add(i);
        if (with.isEmpty() || with.size() > 9) return;
        Way way = new Way(out.copy(), List.copyOf(with), bench, vessel);
        ways.computeIfAbsent(out.getItem(), k -> new ArrayList<>(2)).add(way);
        if (bench == Bench.STAND) potions.add(way);
        else if (out.has(DataComponents.FOOD)) meals.add(way);
        else if (out.getItem() instanceof ArmorItem || out.getItem() instanceof SwordItem || out.getItem() instanceof DiggerItem || AvatarHands.damage(out) >= 4) gear.add(way);
    }

    /** Farmer's Delight says which bowl a dish needs; asked by name, since the mod need not be there. */
    private static ItemStack container(Recipe<?> r) {
        try { return r.getClass().getMethod("getOutputContainer").invoke(r) instanceof ItemStack s ? s.copy() : ItemStack.EMPTY; } catch (ReflectiveOperationException e) { return ItemStack.EMPTY; }
    }

    /** What a furnace makes of it, or empty. */
    ItemStack fired(ItemStack raw) { return smelted.getOrDefault(raw.getItem(), ItemStack.EMPTY); }

    // ------------------------------------------------------------------ making
    /** Which stacks of the bag each part comes from, or null when something is missing. */
    private static int[] parts(CloneEntity c, Way w) {
        int size = c.inventory.getContainerSize();
        int[] left = new int[size], used = new int[w.with.size() + (w.vessel.isEmpty() ? 0 : 1)];
        for (int n = 0; n < size; n++) left[n] = c.getSlotFromId(n) == null ? c.inventory.getItem(n).getCount() : 0;
        for (int k = 0; k < used.length; k++) {
            used[k] = -1;
            for (int n = 0; n < size && used[k] < 0; n++) {
                if (left[n] <= 0 || AvatarKit.own(c.inventory.getItem(n))) continue;
                ItemStack s = c.inventory.getItem(n);
                if (k < w.with.size() ? fits(w, k, s) : ItemStack.isSameItem(w.vessel, s)) used[k] = n;
            }
            if (used[k] < 0) return null;
            left[used[k]]--;
        }
        return used;
    }

    private static boolean fits(Way w, int k, ItemStack s) {
        Ingredient i = w.with.get(k);
        if (w.bench != Bench.STAND || k > 0) return i.test(s);
        for (ItemStack want : i.getItems()) if (RefiningRecipe.isSameIngredient(want, s)) return true;
        return false;
    }

    static boolean can(CloneEntity c, Way w) { return parts(c, w) != null; }

    /** Makes it out of the bag. The result goes into the bag (or to the ground when that is full). */
    static boolean make(CloneEntity c, Way w) {
        int[] used = parts(c, w);
        if (used == null) return false;
        for (int n : used) {
            ItemStack s = c.inventory.getItem(n);
            ItemStack rest = s.getCraftingRemainingItem();
            c.inventory.setItem(n, s.copyWithCount(s.getCount() - 1));
            if (!rest.isEmpty() && !AvatarKit.store(c, rest)) c.spawnAtLocation(rest);
        }
        ItemStack out = w.out.copy();
        if (!AvatarKit.store(c, out)) c.spawnAtLocation(out);
        return true;
    }

    /** Has {@code n} of an item, making it (and up to {@code deep} steps of its parts) when it can. {@code tries} is a one-place counter. */
    boolean obtain(CloneEntity c, Item it, int n, boolean table, int deep, int[] tries) {
        for (int round = 0; round < 16; round++) {
            if (AvatarKit.count(c, it) >= n) return true;
            boolean made = false;
            for (Way w : ways.getOrDefault(it, List.of())) {
                if (tries[0]-- <= 0) return false;
                if (w.bench == Bench.TABLE && !table || w.bench.ordinal() > 1) continue;
                if (make(c, w)) { made = true; break; }
                if (deep <= 0 || !gatherParts(c, w, table, deep, tries)) continue;
                if (make(c, w)) { made = true; break; }
            }
            if (!made) return false;
        }
        return AvatarKit.count(c, it) >= n;
    }

    /** Makes the missing simple parts: planks, sticks, and the like. */
    private boolean gatherParts(CloneEntity c, Way w, boolean table, int deep, int[] tries) {
        for (Ingredient i : w.with) {
            int need = 0;
            for (Ingredient j : w.with) if (j == i || same(i, j)) need++;
            int have = 0;
            for (int n = 0; n < c.inventory.getContainerSize(); n++) if (c.getSlotFromId(n) == null && i.test(c.inventory.getItem(n))) have += c.inventory.getItem(n).getCount();
            if (have >= need) continue;
            boolean got = false;
            ItemStack[] kinds = i.getItems();
            for (int k = 0; k < Math.min(kinds.length, 16) && !got; k++) {
                Item kind = kinds[k].getItem();
                if (kind != w.out.getItem() && ways.containsKey(kind)) got = obtain(c, kind, need, table, deep - 1, tries);
            }
            if (!got) return false;
        }
        return true;
    }

    private static boolean same(Ingredient a, Ingredient b) { return a.equals(b); }

    static Item item(String id) {
        ResourceLocation r = ResourceLocation.tryParse(id);
        return r == null ? Items.AIR : BuiltInRegistries.ITEM.get(r);
    }
}
