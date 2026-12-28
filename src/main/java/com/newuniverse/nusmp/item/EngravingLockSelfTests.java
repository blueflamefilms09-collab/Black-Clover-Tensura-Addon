package com.newuniverse.nusmp.item;

import com.newuniverse.nusmp.labyrinth.mega.SelfTests;
import com.newuniverse.nusmp.labyrinth.mega.SelfTests.Result;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.ItemEnchantments;

/**
 * Why: the engraving lock (docs/engraving_lock.md) cannot be watched at a real anvil in CI, so the server smoke test checks its core: key {@code engraving.lock}
 * engraves a stand-in stack of one of the mod's weapons, strips every enchantment from it, runs the once-a-second pass again and expects the engravings back;
 * an unengraved stack and a foreign item are not "locked". A stack that never belongs to a player: no world, no tick work.
 */
public final class EngravingLockSelfTests {
    private EngravingLockSelfTests() {}

    private static boolean registered;

    public static void register() {
        if (registered) return;
        registered = true;
        SelfTests.register("engraving.lock", EngravingLockSelfTests::lock);
        SelfTests.register("engraving.home", EngravingLockSelfTests::home);
    }

    private static Result lock(MinecraftServer server) {
        Item item = BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("anime_multiverse", "last_word"));
        ItemStack s = new ItemStack(item);
        if (s.isEmpty()) return Result.ok("last_word is not registered here, skipped");
        if (EngravingLock.locked(s)) return Result.fail("an unengraved stack counts as locked");
        if (EngravingLock.locked(new ItemStack(net.minecraft.world.item.Items.DIAMOND_SWORD))) return Result.fail("a foreign item counts as locked");
        WeaponEngravings.engrave(s, server.registryAccess());
        if (!EngravingLock.locked(s)) return Result.fail("an engraved stack is not locked");
        int before = s.getEnchantments().size();
        if (before == 0) return Result.ok("no engraving of last_word exists in this registry, skipped");
        s.set(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
        boolean back = WeaponEngravings.engrave(s, server.registryAccess());
        int after = s.getEnchantments().size();
        if (EngravingLock.on() && (!back || after != before)) return Result.fail("stripped engravings did not come back: " + before + " -> " + after);
        return Result.ok("locked=" + EngravingLock.on() + ", engravings " + before + " -> stripped -> " + after);
    }

    /** An engraving stays with its item, a movable one may travel, other enchantments are left alone, and both Tensura menus carry the check. */
    private static Result home(MinecraftServer server) {
        var ench = server.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT);
        java.util.function.Function<String, net.minecraft.core.Holder<net.minecraft.world.item.enchantment.Enchantment>> get = id ->
                ench.getOrThrow(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ENCHANTMENT, ResourceLocation.parse(id)));
        var stranger = get.apply("anime_multiverse:fr_noble_phantasm");
        var movable = get.apply("anime_multiverse:fr_hunters_whistle");
        var sharp = get.apply("minecraft:sharpness");
        ItemStack sword = new ItemStack(net.minecraft.world.item.Items.DIAMOND_SWORD);
        for (var h : java.util.List.of(stranger, movable, sharp)) sword.enchant(h, 1);
        if (!EngravingHome.clean(sword)) return Result.fail("nothing came off a diamond sword");
        var left = sword.getEnchantments();
        if (left.getLevel(stranger) != 0 || left.getLevel(movable) != 1 || left.getLevel(sharp) != 1) return Result.fail("wrong engravings left on a diamond sword: " + left);
        if (EngravingHome.withoutBound(left).size() != 2) return Result.fail("a movable engraving cannot be separated");
        ItemStack own = new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("anime_multiverse", "demon_slayer_sword")));
        WeaponEngravings.engrave(own, server.registryAccess());
        com.newuniverse.nusmp.franchise.FranchiseEngravings.engrave(own, server.registryAccess());
        int before = own.getEnchantments().size();
        if (before == 0 || EngravingHome.clean(own)) return Result.fail("the Demon-Slayer lost its own engravings (" + before + ")");
        for (Class<?> menu : new Class<?>[]{io.github.manasmods.tensura.menu.ResearcherEnchantingMenu.class, io.github.manasmods.tensura.menu.SynthesisSeparationMenu.class})
            if (java.util.Arrays.stream(menu.getDeclaredMethods()).noneMatch(m -> m.getName().contains("anime_multiverse$"))) return Result.fail(menu.getSimpleName() + " has no engraving check");
        return Result.ok("stranger off, movable and vanilla stay, own " + before + " stay, both menus checked");
    }
}
