package com.newuniverse.nusmp.shishou;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemLore;
import net.neoforged.neoforge.event.entity.living.FinalizeSpawnEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;

import java.util.ArrayList;
import java.util.List;

/**
 * Why (owner, 7.x): skill crystals. A dropped crystal (Tensura low, medium, high; this mod's Mana Core) may carry one skill of Shishou's Borrowed table ({@link ShishouBorrowTable}: base Tensura, TR Nightmares, Tensura
 * Mysticism, this mod's magics) with a low chance by grade ({@link SkillCrystalRules}); about 2 % of hostile mobs are glowing "crystal bearers" that always drop a low crystal with a skill. Only Shishou eats them
 * (hand feed or a thrown sword eating drops): the skill joins the sword's Borrowed skills. The skill is stored in the crystal's custom data (an entry idx), so no new item exists. Cost: one roll per crystal dropped, one roll
 * per hostile spawn, nothing per tick; bounded by the number of drops.
 */
public final class SkillCrystals {
    private SkillCrystals() {}

    public static ShishouBorrowTable.Entry entryOf(ItemStack s) {
        if (s == null || s.isEmpty()) return null;
        CustomData cd = s.get(DataComponents.CUSTOM_DATA);
        if (cd == null) return null;
        CompoundTag t = cd.copyTag();
        return t.contains(SkillCrystalRules.TAG) ? ShishouBorrowTable.byIdx(t.getInt(SkillCrystalRules.TAG)) : null;
    }

    /** Puts a skill into a crystal stack: custom data, a glint and two lore lines. */
    public static void stamp(ItemStack s, ShishouBorrowTable.Entry e) {
        CustomData.update(DataComponents.CUSTOM_DATA, s, t -> t.putInt(SkillCrystalRules.TAG, e.idx()));
        s.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
        s.set(DataComponents.LORE, new ItemLore(List.of(
                Component.literal("Skill Crystal: " + e.label()).withStyle(ChatFormatting.LIGHT_PURPLE),
                Component.literal("Only Shishou's wielder can absorb it (click it onto Shishou).").withStyle(ChatFormatting.DARK_GRAY))));
    }

    private static ShishouBorrowTable.Entry random(ServerLevel l) {
        List<ShishouBorrowTable.Entry> ok = new ArrayList<>();
        List<Integer> w = new ArrayList<>();
        for (ShishouBorrowTable.Entry e : ShishouBorrowTable.entries()) if (ShishouBorrow.usableNow(e)) { ok.add(e); w.add(ShishouBorrowTable.crystalOnly(e) ? Math.max(1, e.percent()) : SkillCrystalRules.weight(e.stealable(), e.percent())); }
        int i = SkillCrystalRules.pick(w, l.random.nextDouble());
        return i < 0 ? null : ok.get(i);
    }

    // ---------------------------------------------------------------- spawn: the bearers
    public static void onFinalize(FinalizeSpawnEvent e) {
        Mob m = e.getEntity();
        if (m.level().isClientSide || !(m instanceof Enemy) || !ShishouConfig.enabled()) return;
        if (!SkillCrystalRules.bearer(ShishouConfig.bearerPermille(), m.getRandom().nextDouble())) return;
        m.getPersistentData().putBoolean(SkillCrystalRules.BEARER_TAG, true);
        m.addEffect(new MobEffectInstance(MobEffects.GLOWING, MobEffectInstance.INFINITE_DURATION, 0, false, false));       // the outline shows it is carrying a crystal
    }

    // ---------------------------------------------------------------- death: the drops
    public static void onDrops(LivingDropsEvent e) {
        var v = e.getEntity();
        if (!(v.level() instanceof ServerLevel sl) || !ShishouConfig.enabled() || ShishouConfig.crystalSkillPercent() <= 0) return;
        for (ItemEntity ie : e.getDrops()) {
            ItemStack s = ie.getItem();
            String id = BuiltInRegistries.ITEM.getKey(s.getItem()).toString();
            int grade = ShishouPredation.crystalGrade(id);
            if (grade <= 0 || ShishouPredation.stoneBase(id) <= 0 || entryOf(s) != null) continue;
            if (!SkillCrystalRules.carries(grade, ShishouConfig.crystalSkillPercent(), sl.random.nextDouble())) continue;
            ShishouBorrowTable.Entry en = random(sl);
            if (en == null) continue;
            ItemStack one = s.split(1);                                                         // a stack of crystals: one of them carries the skill
            stamp(one, en);
            if (s.isEmpty()) ie.setItem(one);
            else e.getDrops().add(new ItemEntity(sl, ie.getX(), ie.getY(), ie.getZ(), one));
            break;                                                                              // at most one skill crystal per kill from the plain drops
        }
        if (v.getPersistentData().getBoolean(SkillCrystalRules.BEARER_TAG)) {
            ShishouBorrowTable.Entry en = random(sl);
            var low = BuiltInRegistries.ITEM.getOptional(ResourceLocation.fromNamespaceAndPath("tensura", "low_quality_magic_crystal"));
            if (en != null && low.isPresent()) {
                ItemStack c = new ItemStack(low.get());
                stamp(c, en);
                e.getDrops().add(new ItemEntity(sl, v.getX(), v.getY(), v.getZ(), c));
            }
        }
    }

    // ---------------------------------------------------------------- absorb
    /** The sword eats a crystal stack: when it carries a skill the sword learns it as a Borrowed skill (once). The caller consumes the stack. {@code p} may be null (a wild sword). */
    public static void absorb(ServerPlayer p, ShishouRecord rec, ItemStack s) {
        ShishouBorrowTable.Entry en = entryOf(s);
        if (en == null) return;
        boolean fresh = rec.learnBorrowed(en);
        if (p != null) p.sendSystemMessage(Component.literal(fresh ? "《Shishou absorbs the skill " + en.label() + ". Use it in the Borrowed mode of the sword.》" : "《Shishou already knows " + en.label() + ".》")
                .withStyle(fresh ? ChatFormatting.LIGHT_PURPLE : ChatFormatting.GRAY));
    }
}
