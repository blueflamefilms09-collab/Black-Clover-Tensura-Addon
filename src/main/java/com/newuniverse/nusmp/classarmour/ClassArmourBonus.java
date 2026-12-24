package com.newuniverse.nusmp.classarmour;

import com.newuniverse.nusmp.NUSMP;
import com.newuniverse.nusmp.antimagic.AntiMagic;
import com.newuniverse.nusmp.classarmour.ClassArmourRules.Bonus;
import io.github.manasmods.tensura.storage.TensuraStorages;
import io.github.manasmods.tensura.util.EnergyHelper;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingEquipmentChangeEvent;
import net.neoforged.neoforge.event.entity.living.LivingEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * What two and four worn pieces do, for whoever wears them (player, avatar, any mob). All on the server.
 * Cost: a look at four armour slots per hit, kill, noticed sneaker and change of armour, and once a second per player and per living avatar. Nothing is kept, spawned or sent.
 */
public final class ClassArmourBonus {
    private ClassArmourBonus() {}

    private static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(NUSMP.MODID, "class_armour");
    private static final TagKey<DamageType> NO_DODGE = TagKey.create(Registries.DAMAGE_TYPE, ResourceLocation.fromNamespaceAndPath("tensura", "bypass_dodge"));
    private static final EquipmentSlot[] ARMOUR = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

    static void register() {
        NeoForge.EVENT_BUS.addListener((LivingEquipmentChangeEvent e) -> { if (e.getSlot().isArmor() && (piece(e.getFrom()) || piece(e.getTo()))) refresh(e.getEntity()); });
        NeoForge.EVENT_BUS.addListener((PlayerTickEvent.Post e) -> { if (e.getEntity().tickCount % 20 == 0 && !e.getEntity().level().isClientSide) second(e.getEntity()); });
        NeoForge.EVENT_BUS.addListener(ClassArmourBonus::hurt);
        NeoForge.EVENT_BUS.addListener(ClassArmourBonus::drops);
        NeoForge.EVENT_BUS.addListener((LivingEvent.LivingVisibilityEvent e) -> {
            if (e.getEntity().isDiscrete()) e.modifyVisibility(1 - Math.min(0.9, value(e.getEntity(), Bonus.THIEF, 1) / 100));
        });
    }

    private static boolean piece(ItemStack s) { return s.getItem() instanceof ClassArmourItems.Piece; }

    /** Number {@code n} of a bonus as this wearer has it now; 0 without two pieces of that set. */
    static double value(LivingEntity e, Bonus b, int n) {
        int worn = 0;
        for (EquipmentSlot s : ARMOUR) if (e.getItemBySlot(s).getItem() instanceof ClassArmourItems.Piece p && p.kind.bonus() == b) worn++;
        return worn < 2 ? 0 : b.full(n) * ClassArmourRules.share(worn, ClassArmourConfig.small()) * ClassArmourConfig.strength();
    }

    /** The bonuses that are attributes, put on anew after a change of armour. */
    static void refresh(LivingEntity e) {
        if (e.level().isClientSide) return;
        set(e, Attributes.ATTACK_SPEED, value(e, Bonus.SAMURAI, 0) / 100, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        set(e, Attributes.MOVEMENT_SPEED, value(e, Bonus.RANGER, 0) / 100, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        set(e, Attributes.JUMP_STRENGTH, value(e, Bonus.NINJA, 0) / 100, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        set(e, Attributes.SAFE_FALL_DISTANCE, value(e, Bonus.NINJA, 0) / 20, AttributeModifier.Operation.ADD_VALUE);          // the higher jump does not hurt
        set(e, Attributes.FALL_DAMAGE_MULTIPLIER, -Math.min(1, value(e, Bonus.ARCHER, 1) / 100), AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        set(e, Attributes.ARMOR, value(e, Bonus.WARRIOR, 0), AttributeModifier.Operation.ADD_VALUE);
        set(e, Attributes.KNOCKBACK_RESISTANCE, value(e, Bonus.WARRIOR, 1) / 100, AttributeModifier.Operation.ADD_VALUE);
    }

    private static void set(LivingEntity e, Holder<Attribute> attribute, double amount, AttributeModifier.Operation how) {
        var a = e.getAttribute(attribute);
        if (a == null) return;
        if (amount == 0) a.removeModifier(ID);
        else a.addOrUpdateTransientModifier(new AttributeModifier(ID, amount, how));
    }

    /** Once a second for each player and each avatar in the world. */
    public static void second(LivingEntity e) {
        if (!e.isAlive()) return;
        if (e.tickCount % 60 < 20) {
            double heal = value(e, Bonus.PALADIN, 1);
            if (e.onGround() && living(e)) heal += value(e, Bonus.DRUID, 0);
            if (heal > 0 && e.getHealth() < e.getMaxHealth()) e.heal((float) (e.getMaxHealth() * heal / 100));
        }
        double magicule = value(e, Bonus.MAGE, 0);
        if (magicule > 0) {
            var ex = TensuraStorages.getExistenceFrom(e);
            double max = EnergyHelper.getMaxMagicule(e);
            if (ex != null && ex.getMagicule() < max) {
                ex.setMagicule(Math.min(max, ex.getMagicule() + max * magicule / 100));
                ex.markDirty();
            }
        }
        if (value(e, Bonus.RANGER, 0) > 0) {
            var sight = e.getEffect(MobEffects.NIGHT_VISION);
            if (sight == null || sight.endsWithin(240)) e.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 300, 0, true, false, false));          // under 10 s it flickers
        }
    }

    private static boolean living(LivingEntity e) {
        var on = e.getBlockStateOn();
        return on.is(Blocks.GRASS_BLOCK) || on.is(Blocks.MOSS_BLOCK) || on.is(Blocks.PODZOL) || on.is(BlockTags.LEAVES);
    }

    private static void hurt(LivingIncomingDamageEvent e) {
        LivingEntity victim = e.getEntity();
        DamageSource by = e.getSource();
        if (victim.level().isClientSide || by.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return;
        LivingEntity attacker = by.getEntity() instanceof LivingEntity l && l != victim ? l : null;
        if (attacker != null && !by.is(NO_DODGE) && victim.getRandom().nextDouble() * 100 < Math.min(50, value(victim, Bonus.NINJA, 1))) {
            e.setCanceled(true);
            return;
        }
        double factor = 1 - Math.min(0.75, value(victim, Bonus.PALADIN, 0) / 100);
        if (attacker != null) factor *= 1 + more(attacker, victim, by) / 100;
        if (factor != 1) e.setAmount((float) (e.getAmount() * factor));
    }

    /** Percent this attacker's armour adds to a hit. */
    static double more(LivingEntity a, LivingEntity victim, DamageSource by) {
        double more = value(a, Bonus.BERSERKER, 0) * ClassArmourRules.rage(a.getHealth() / a.getMaxHealth());
        if (ClassArmourRules.behind(a.getX() - victim.getX(), a.getZ() - victim.getZ(), victim.getYRot())) more += value(a, Bonus.ASSASSIN, 0);
        if (by.is(DamageTypeTags.IS_PROJECTILE)) more += value(a, Bonus.ARCHER, 0);
        if (AntiMagic.isMagic(by)) more += value(a, Bonus.SORCERER, 0);
        return more;
    }

    /** One more of a plain, stacking drop. Never from players or avatars, and never gear, trophies or anything rare, so nothing one of a kind is doubled. */
    private static void drops(LivingDropsEvent e) {
        if (e.getEntity() instanceof Player || e.getEntity() instanceof io.github.manasmods.tensura.entity.human.CloneEntity || !(e.getSource().getEntity() instanceof LivingEntity killer) || killer.level().isClientSide) return;
        double chance = value(killer, Bonus.THIEF, 0);
        if (chance > 0) for (ItemEntity drop : e.getDrops()) {
            ItemStack s = drop.getItem();
            if (doubles(s) && killer.getRandom().nextDouble() * 100 < chance) s.grow(1);
        }
    }

    static boolean doubles(ItemStack s) {
        return s.getCount() < s.getMaxStackSize() && s.getRarity() == Rarity.COMMON && !s.is(com.newuniverse.nusmp.bossdrops.BossDropItems.TROPHIES) && s.getComponentsPatch().isEmpty();
    }
}
