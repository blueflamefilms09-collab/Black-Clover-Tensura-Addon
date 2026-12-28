package com.newuniverse.nusmp.item;

import com.newuniverse.nusmp.NUConfig;
import com.newuniverse.nusmp.franchise.FranchiseEngravings;
import com.newuniverse.nusmp.relics.forge.ForgeEngraving;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;

/**
 * Why: Tensura's Researcher and Godly Craftsman learn every engraving of an item for good and put it on anything, and its synthesis menu does the same, so one relic handed out this mod's
 * engravings for everything. An engraving of this mod is now a built-in passive of the items it belongs to ({@link WeaponEngravings}, {@link FranchiseEngravings}); only those in the tag
 * {@code anime_multiverse:movable_engraving} (craftsman's work) may be put on other gear. Server setting {@code engravingsStayOnTheirItem}, default on; docs/engraving_lock.md.
 * <p>
 * Cost: one component read per inventory slot per second, plus a few map lookups per engraving of this mod; nothing is allocated unless something has to come off.
 */
public final class EngravingHome {
    private EngravingHome() {}

    public static final TagKey<Enchantment> MOVABLE = TagKey.create(Registries.ENCHANTMENT, ResourceLocation.fromNamespaceAndPath("anime_multiverse", "movable_engraving"));

    public static boolean on() { return NUConfig.ENGRAVING_HOME.get(); }

    /** An engraving of this mod that no skill, table or menu may put on another item. */
    public static boolean bound(Holder<Enchantment> h) { return ours(h) != null && !h.is(MOVABLE); }

    private static String ours(Holder<Enchantment> h) {
        ResourceLocation id = h.unwrapKey().map(ResourceKey::location).orElse(null);
        return id != null && "anime_multiverse".equals(id.getNamespace()) ? id.getPath() : null;
    }

    /** The highest level this stack may carry of an engraving; 0 = it does not belong here. Anything that is not this mod's is never touched. */
    static int allowed(ItemStack stack, Holder<Enchantment> h) {
        String path = ours(h);
        if (path == null) return Integer.MAX_VALUE;
        int max = h.value().getMaxLevel();
        if (h.is(MOVABLE)) return max;
        ResourceLocation item = BuiltInRegistries.ITEM.getKey(stack.getItem());
        if (!"anime_multiverse".equals(item.getNamespace())) return 0;
        return Math.min(max, Math.max(WeaponEngravings.levelOn(item.getPath(), "anime_multiverse:" + path), FranchiseEngravings.levelOn(stack, path)));
    }

    /** Takes off what does not belong on the stack; true if something came off. */
    public static boolean clean(ItemStack stack) {
        if (stack.isEmpty()) return false;
        ItemEnchantments on = stack.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
        ItemEnchantments.Mutable left = null;
        for (var e : on.entrySet()) {
            int max = allowed(stack, e.getKey());
            if (e.getIntValue() <= max) continue;
            if (left == null) left = new ItemEnchantments.Mutable(on);
            left.set(e.getKey(), max);                                               // 0 takes it off
        }
        if (left == null) return false;
        stack.set(DataComponents.ENCHANTMENTS, left.toImmutable());
        return true;
    }

    /** The once-a-second check of a player's items. A weapon engraved at the Relic Forge before this rule keeps what was paid for. */
    static boolean sweep(ItemStack stack) {
        return !stack.isEmpty() && !stack.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY).isEmpty() && ForgeEngraving.forgeCount(stack) == 0 && clean(stack);
    }

    /** The enchantments without the bound ones: what a separation menu may take off an item. */
    public static ItemEnchantments withoutBound(ItemEnchantments in) {
        ItemEnchantments.Mutable out = new ItemEnchantments.Mutable(in);
        out.removeIf(EngravingHome::bound);
        return out.toImmutable();
    }
}
