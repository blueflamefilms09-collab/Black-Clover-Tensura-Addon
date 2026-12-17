package com.newuniverse.nusmp.gacha;

import com.newuniverse.nusmp.beastwill.BeastWillItems;
import com.newuniverse.nusmp.heroweapon.HeroWeaponSystem;
import com.newuniverse.nusmp.manacore.ManaCoreItems;
import com.newuniverse.nusmp.manacore.ManaCoreRules;
import com.newuniverse.nusmp.relics.RelicCatalog;
import com.newuniverse.nusmp.relics.RelicDef;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SpawnEggItem;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Why (6.51.0, owner): the one item pool of the Gacha, read by the draw (server) and by the "everything it can spin" screen (client): relics (most picks), base Minecraft / Tensura / own items, passive Beast
 * cores, Hero weapons and Beast Wills (extreme). Rules and odds are in {@link GachaPoolRules}. Built once on first use (registries are frozen by then), never per tick.
 */
public final class GachaPool {
    private GachaPool() {}

    /** One shown entry: a stack prototype, the group it belongs to and the bucket it is drawn from. */
    public record Entry(ItemStack stack, String group, int bucket) { }

    private static List<List<ItemStack>> relics, others;
    private static List<ItemStack> hero, wills, cores;
    private static List<Entry> all;

    private static synchronized void build() {
        if (all != null) return;
        relics = List.of(new ArrayList<>(), new ArrayList<>(), new ArrayList<>(), new ArrayList<>());
        others = List.of(new ArrayList<>(), new ArrayList<>(), new ArrayList<>(), new ArrayList<>());
        hero = new ArrayList<>(); wills = new ArrayList<>(); cores = new ArrayList<>();
        List<Entry> l = new ArrayList<>();
        Set<Item> seen = new HashSet<>();
        for (RelicDef d : RelicCatalog.defs()) {
            ItemStack st = RelicCatalog.newStack(d);
            if (st.isEmpty() || !seen.add(st.getItem())) continue;
            ResourceLocation id = BuiltInRegistries.ITEM.getKey(st.getItem());
            if (GachaPoolRules.excluded(id.getNamespace(), id.getPath())) continue;
            int b = GachaPoolRules.bucketOfGrade(d.grade().ordinal());
            relics.get(b).add(st); l.add(new Entry(st, "Relics", b));
        }
        try { for (Item it : HeroWeaponSystem.creativeItems()) { ItemStack st = new ItemStack(it); hero.add(st); seen.add(it); l.add(new Entry(st, "Hero weapons", 3)); } } catch (RuntimeException | LinkageError ignored) { }
        try { for (ItemStack st : BeastWillItems.creativeStacks()) { wills.add(st); l.add(new Entry(st, "Beast Wills", 3)); } } catch (RuntimeException | LinkageError ignored) { }
        try {
            for (ItemStack st : ManaCoreItems.creativeStacks()) {
                ManaCoreRules.Core c = ManaCoreItems.coreOf(st);
                if (c == null || c.will() != null) continue;                                                      // passive cores only: the ones that carry a Beast Will stay out
                cores.add(st); seen.add(st.getItem()); l.add(new Entry(st, "Passive cores", Math.min(3, 1 + c.rank())));
            }
        } catch (RuntimeException | LinkageError ignored) { }
        List<java.util.Map.Entry<ResourceLocation, Item>> reg = new ArrayList<>();
        BuiltInRegistries.ITEM.entrySet().forEach(e -> reg.add(java.util.Map.entry(e.getKey().location(), e.getValue())));
        reg.sort(java.util.Map.Entry.comparingByKey());
        for (var e : reg) {
            Item it = e.getValue(); ResourceLocation id = e.getKey();
            if (it == Items.AIR || it instanceof SpawnEggItem || seen.contains(it) || GachaPoolRules.excluded(id.getNamespace(), id.getPath())) continue;
            Rarity ra = new ItemStack(it).getRarity();
            int b = ra == Rarity.COMMON ? 0 : ra == Rarity.UNCOMMON ? 1 : ra == Rarity.RARE ? 2 : 3;
            ItemStack st = new ItemStack(it);
            others.get(b).add(st); l.add(new Entry(st, id.getNamespace().equals("minecraft") ? "Minecraft" : id.getNamespace().equals("tensura") ? "Tensura" : "Mod items", b));
        }
        all = l;
    }

    /** Everything the Gacha can spin, grouped, for the browse screen. */
    public static List<Entry> all() { build(); return all; }

    /** One draw for a rarity: a prototype stack (copy it before giving it). Empty when nothing is available. */
    public static ItemStack pick(net.minecraft.util.RandomSource rnd, GachaRules.Rarity r) {
        build();
        int b = GachaPoolRules.bucketOfRarity(r.ordinal());
        List<ItemStack> rel = relics.get(b), oth = others.get(b);
        int roll = rnd.nextInt(10000);
        var kind = GachaPoolRules.kind(b, roll, !hero.isEmpty(), !wills.isEmpty(), !cores.isEmpty(), !rel.isEmpty());
        List<ItemStack> from = switch (kind) { case HERO -> hero; case WILL -> wills; case CORE -> cores; case RELIC -> rel; default -> oth.isEmpty() ? rel : oth; };
        if (from.isEmpty()) return ItemStack.EMPTY;
        return from.get(rnd.nextInt(from.size())).copy();
    }

    public static synchronized void clear() { all = null; }
}
