package com.newuniverse.nusmp.gacha;

import com.newuniverse.nusmp.gachaarmour.GachaArmourItems;
import com.newuniverse.nusmp.item.ArmorEngravings;
import com.newuniverse.nusmp.item.WeaponEngravings;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * 6.77.0 (owner: "Stonehide Brute, where's his weapon? and his armour ... with Tensura engravings"): what every Gacha follower wears and holds when it is summoned, one place, server only, once per
 * summon (4 armour stacks + 2 hand stacks, no ticks). The seven UR / SUR cards wear their own approved set (GachaArmourItems); every other card wears a vanilla set of its rank and, by role, a
 * sword or bow of the same rank. All of it is engraved: the mod's own items through their engraving tables, the vanilla ones with Tensura's engravings (tensura:enchantment/*). Nothing is
 * takeable (drop chance 0). Setting {@code followerGear} (server) turns the whole thing off.
 */
public final class FollowerGear {
    private FollowerGear() {}

    private static final Item[][] VANILLA = {
            {Items.CHAINMAIL_HELMET, Items.CHAINMAIL_CHESTPLATE, Items.CHAINMAIL_LEGGINGS, Items.CHAINMAIL_BOOTS},      // SR
            {Items.IRON_HELMET, Items.IRON_CHESTPLATE, Items.IRON_LEGGINGS, Items.IRON_BOOTS},                          // SSR
            {Items.DIAMOND_HELMET, Items.DIAMOND_CHESTPLATE, Items.DIAMOND_LEGGINGS, Items.DIAMOND_BOOTS},              // SSSR
            {Items.NETHERITE_HELMET, Items.NETHERITE_CHESTPLATE, Items.NETHERITE_LEGGINGS, Items.NETHERITE_BOOTS},      // UR
            {Items.NETHERITE_HELMET, Items.NETHERITE_CHESTPLATE, Items.NETHERITE_LEGGINGS, Items.NETHERITE_BOOTS}};     // SUR
    private static final Item[] SWORD = {Items.IRON_SWORD, Items.IRON_SWORD, Items.DIAMOND_SWORD, Items.NETHERITE_SWORD, Items.NETHERITE_SWORD};
    private static final EquipmentSlot[] SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
    private static final String[] SUFFIX = {"_hood", "", "_leggings", "_boots"};

    /** The Tensura engravings (id, level) a vanilla armour piece / weapon of a tier gets: higher ranks get more. */
    static String[] armourEngravings(int tier) { return java.util.Arrays.copyOf(new String[]{"sturdy", "magic_protection", "energy_protection", "spiritual_protection", "severance_protection"}, Math.min(5, 1 + tier)); }
    static String[] weaponEngravings(int tier) { return java.util.Arrays.copyOf(new String[]{"sturdy", "severance", "magic_interference", "barrier_piercing", "soul_eater"}, Math.min(5, 1 + tier)); }

    /** Armour and a default weapon of a card; the card's own weapon (holdGachaWeapon, the Moonblades) is put in the hands by the entity afterwards. */
    public static void equip(Mob m, GachaCards.Card c, boolean withWeapon) {
        HolderLookup.Provider reg = m.level().registryAccess();
        int tier = FollowerStatRules.tier(c.rarity());
        GachaArmourItems.SetDef set = null;
        for (GachaArmourItems.SetDef s : GachaArmourItems.SETS) if (s.npc().equals(c.id()) && !s.set().startsWith("follower_")) set = s;      // the sets of 7.82.0 are for players: the others keep the vanilla armour of their rank, so nobody gets stronger or weaker
        for (int i = 0; i < 4; i++) {
            ItemStack st;
            if (set != null) {
                Item it = BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("anime_multiverse", set.set() + SUFFIX[i]));
                st = it == Items.AIR ? ItemStack.EMPTY : new ItemStack(it);
                ArmorEngravings.engrave(st, reg);
            } else {
                st = new ItemStack(VANILLA[tier][i]);
                enchant(st, armourEngravings(tier), reg);
            }
            if (st.isEmpty()) continue;
            m.setItemSlot(SLOTS[i], st);
            m.setDropChance(SLOTS[i], 0f);
        }
        if (withWeapon && (c.role() == 0 || c.role() == 3)) {
            ItemStack w = new ItemStack(SWORD[tier]);
            enchant(w, weaponEngravings(tier), reg);
            m.setItemSlot(EquipmentSlot.MAINHAND, w);
            m.setDropChance(EquipmentSlot.MAINHAND, 0f);
        } else if (withWeapon && c.role() == 2) {
            ItemStack w = new ItemStack(Items.BOW);
            enchant(w, weaponEngravings(tier), reg);
            m.setItemSlot(EquipmentSlot.MAINHAND, w);
            m.setDropChance(EquipmentSlot.MAINHAND, 0f);
        }
    }

    /**
     * Whether a hand still holds what the card came with (or nothing): then its new look draws its own weapon there; anything else is the owner's gift and is shown as it is.
     * shortcut: told apart by the item alone, so a gifted copy of the very same item stays hidden; mark the default stacks if that is ever missed.
     */
    public static boolean ownWeapon(GachaCards.Card c, ItemStack held) {
        if (held.isEmpty() || held.is(GachaFollowerEntity.gachaWeapon(c.id()))) return true;
        if (c.id().equals("moonblade")) return held.is(com.newuniverse.nusmp.item.NUItems.WAXING_MOONBLADE.get()) || held.is(com.newuniverse.nusmp.item.NUItems.WANING_MOONBLADE.get());
        if (GachaFollowerEntity.gachaWeapon(c.id()) != null) return false;                       // it never got the plain sword or bow of its role: that is a gift
        return switch (c.role()) {
            case 0, 3 -> held.is(SWORD[FollowerStatRules.tier(c.rarity())]);
            case 2 -> held.is(Items.BOW);
            default -> false;
        };
    }

    /** Engraves one of the mod's own weapons / armour (a no-op for anything else). */
    public static ItemStack engraved(ItemStack st, HolderLookup.Provider reg) {
        WeaponEngravings.engrave(st, reg); ArmorEngravings.engrave(st, reg);
        return st;
    }

    /** Tensura's own engravings are its enchantments; one that does not exist (a Tensura update) is skipped. */
    static void enchant(ItemStack st, String[] ids, HolderLookup.Provider reg) {
        var lookup = reg.lookupOrThrow(Registries.ENCHANTMENT);
        for (String id : ids) lookup.get(ResourceKey.create(Registries.ENCHANTMENT, ResourceLocation.fromNamespaceAndPath("tensura", id))).ifPresent(h -> st.enchant(h, 1));
    }
}
