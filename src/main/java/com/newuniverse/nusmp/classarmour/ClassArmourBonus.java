package com.newuniverse.nusmp.classarmour;

import com.newuniverse.nusmp.NUSMP;
import com.newuniverse.nusmp.antimagic.AntiMagic;
import com.newuniverse.nusmp.avatar.FtbTeamHelper;
import com.newuniverse.nusmp.classarmour.ClassArmourRules.Bonus;
import com.newuniverse.nusmp.gachaarmour.GachaArmourItems;
import io.github.manasmods.tensura.storage.TensuraStorages;
import io.github.manasmods.tensura.util.EnergyHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingEquipmentChangeEvent;
import net.neoforged.neoforge.event.entity.living.LivingEvent;
import net.neoforged.neoforge.event.entity.living.LivingExperienceDropEvent;
import net.neoforged.neoforge.event.entity.living.LivingHealEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.CriticalHitEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

/**
 * What two and four worn pieces do, for whoever wears them (player, avatar, any mob). All on the server.
 * Cost: a look at four armour slots per hit, kill, noticed sneaker and change of armour, and once a second per player and per living avatar. A bard also looks for friends within the song (16 blocks at most) every 3 s and touches eight of them at most. Nothing is kept or spawned.
 */
public final class ClassArmourBonus {
    private ClassArmourBonus() {}

    private static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(NUSMP.MODID, "class_armour");
    private static final TagKey<DamageType> NO_DODGE = TagKey.create(Registries.DAMAGE_TYPE, ResourceLocation.fromNamespaceAndPath("tensura", "bypass_dodge"));
    private static final EquipmentSlot[] ARMOUR = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

    /** What the bonuses that remember a fight know about someone: when they last hit or were hit, the blows in a row, the hex on them. Server thread only; gone with the entity. */
    private static final class Fight {
        long last = Long.MIN_VALUE / 2, hexed;
        double hex;
        int blow, target;
    }

    private static final Map<LivingEntity, Fight> FIGHTS = new WeakHashMap<>();

    private static Fight fight(LivingEntity e) { return FIGHTS.computeIfAbsent(e, k -> new Fight()); }

    static void register() {
        NeoForge.EVENT_BUS.addListener((CriticalHitEvent e) -> {
            double more = e.getEntity().level().isClientSide || !e.isCriticalHit() ? 0 : value(e.getEntity(), Bonus.ROGUE, 0);
            if (more > 0) e.setDamageMultiplier((float) (e.getDamageMultiplier() * (1 + more / 100)));
        });
        NeoForge.EVENT_BUS.addListener((LivingExperienceDropEvent e) -> {
            double more = e.getAttackingPlayer() == null || e.getDroppedExperience() <= 0 ? 0 : value(e.getAttackingPlayer(), Bonus.NOBLE, 0);
            if (more > 0) e.setDroppedExperience((int) (e.getDroppedExperience() * (1 + more / 100) + e.getAttackingPlayer().getRandom().nextDouble()));
        });
        NeoForge.EVENT_BUS.addListener((LivingEquipmentChangeEvent e) -> { if (e.getSlot().isArmor() && (piece(e.getFrom()) || piece(e.getTo()))) refresh(e.getEntity()); });
        NeoForge.EVENT_BUS.addListener((PlayerTickEvent.Post e) -> { if (e.getEntity().tickCount % 20 == 0 && !e.getEntity().level().isClientSide) second(e.getEntity()); });
        NeoForge.EVENT_BUS.addListener(ClassArmourBonus::hurt);
        NeoForge.EVENT_BUS.addListener(ClassArmourBonus::drops);
        NeoForge.EVENT_BUS.addListener((LivingHealEvent e) -> {
            double more = e.getEntity().level().isClientSide ? 0 : value(e.getEntity(), Bonus.CLERIC, 0);
            if (more > 0) e.setAmount((float) (e.getAmount() * (1 + more / 100)));
        });
        NeoForge.EVENT_BUS.addListener((LivingDamageEvent.Post e) -> struck(e.getEntity(), e.getSource(), e.getNewDamage()));
        NeoForge.EVENT_BUS.addListener((LivingDeathEvent e) -> { if (e.getSource().getEntity() instanceof LivingEntity killer && killer != e.getEntity()) harvest(killer); });
        NeoForge.EVENT_BUS.addListener((LivingEvent.LivingVisibilityEvent e) -> {
            if (e.getEntity().isDiscrete()) e.modifyVisibility(1 - Math.min(0.9, value(e.getEntity(), Bonus.THIEF, 1) / 100));
        });
    }

    private static boolean piece(ItemStack s) { return s.getItem() instanceof GachaArmourItems.GearItem; }

    /** The tooltip lines of a set: what four pieces do and, if the server gives anything for them, what two do. */
    public static void words(java.util.List<Bonus> bonuses, java.util.List<Component> tip) {
        if (ClassArmourConfig.strength() <= 0) return;
        for (Bonus b : bonuses) tip.add(Component.translatable("tooltip.anime_multiverse.class_armour.full", words(b, ClassArmourConfig.strength())).withStyle(ChatFormatting.GOLD));
        if (ClassArmourConfig.small() > 0) for (Bonus b : bonuses) tip.add(Component.translatable("tooltip.anime_multiverse.class_armour.two", words(b, ClassArmourConfig.small() * ClassArmourConfig.strength())).withStyle(ChatFormatting.DARK_AQUA));
    }

    /** What a bonus does, at {@code share} of its full numbers. */
    public static Component words(Bonus b, double share) {
        Object[] n = new Object[b.count()];
        for (int k = 0; k < n.length; k++) n[k] = new java.text.DecimalFormat("0.#", java.text.DecimalFormatSymbols.getInstance(java.util.Locale.ROOT)).format(b.full(k) * share);
        return Component.translatable("tooltip.anime_multiverse.class_armour." + ClassArmourRules.first(b).id(), n);
    }

    /** Number {@code n} of a bonus as this wearer has it now: 0 without two pieces of that set, plus what the cores in a cloak give (7.87.0). */
    static double value(LivingEntity e, Bonus b, int n) {
        int worn = 0;
        for (EquipmentSlot s : ARMOUR) if (e.getItemBySlot(s).getItem() instanceof GachaArmourItems.GearItem p && p.bonuses().contains(b)) worn++;
        return (worn < 2 ? 0 : b.full(n) * ClassArmourRules.share(worn, ClassArmourConfig.small()) * ClassArmourConfig.strength()) + com.newuniverse.nusmp.cloak.CloakPower.value(e, b, n);
    }

    /** The bonuses that are attributes, put on anew after a change of armour. */
    public static void refresh(LivingEntity e) {
        if (e.level().isClientSide) return;
        set(e, Attributes.ATTACK_SPEED, value(e, Bonus.SAMURAI, 0) / 100, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        set(e, Attributes.MOVEMENT_SPEED, value(e, Bonus.RANGER, 0) / 100, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        set(e, Attributes.JUMP_STRENGTH, value(e, Bonus.NINJA, 0) / 100, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        set(e, Attributes.SAFE_FALL_DISTANCE, value(e, Bonus.NINJA, 0) / 20, AttributeModifier.Operation.ADD_VALUE);          // the higher jump does not hurt
        set(e, Attributes.FALL_DAMAGE_MULTIPLIER, -Math.min(1, value(e, Bonus.ARCHER, 1) / 100), AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        set(e, Attributes.BLOCK_BREAK_SPEED, value(e, Bonus.ARTIFICER, 0) / 100, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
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
            int mend = (int) Math.round(value(e, Bonus.ARTIFICER, 1));
            if (mend > 0) for (EquipmentSlot s : EquipmentSlot.values()) {
                ItemStack gear = e.getItemBySlot(s);
                if (gear.isDamaged()) gear.setDamageValue(Math.max(0, gear.getDamageValue() - mend));
            }
            double song = Math.min(16, value(e, Bonus.BARD, 0));
            if (song > 0) sing(e, song);
        }
        double magicule = value(e, Bonus.MAGE, 0);
        if (magicule > 0) magicule(e, magicule);
        if (value(e, Bonus.RANGER, 0) > 0) {
            var sight = e.getEffect(MobEffects.NIGHT_VISION);
            if (sight == null || sight.endsWithin(240)) e.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 300, 0, true, false, false));          // under 10 s it flickers
        }
    }

    private static void magicule(LivingEntity e, double percent) {
        var ex = TensuraStorages.getExistenceFrom(e);
        double max = EnergyHelper.getMaxMagicule(e);
        if (ex != null && ex.getMagicule() < max) {
            ex.setMagicule(Math.min(max, ex.getMagicule() + max * percent / 100));
            ex.markDirty();
        }
    }

    /** Speed and Strength for the singer and eight friends at most, a little longer than until the next verse. */
    private static void sing(LivingEntity e, double reach) {
        int heard = 0;
        for (LivingEntity f : e.level().getEntitiesOfClass(LivingEntity.class, e.getBoundingBox().inflate(reach), f -> f != e && f.isAlive() && friends(e, f))) {
            if (heard++ >= 8) break;
            cheer(f);
        }
        cheer(e);
    }

    private static void cheer(LivingEntity e) {
        e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 80, 0, true, false, true));
        e.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 80, 0, true, false, true));
    }

    /** One owner (a player, their avatars and pets), one team or one party. */
    static boolean friends(LivingEntity a, LivingEntity b) {
        UUID x = side(a), y = side(b);
        return a.isAlliedTo(b) || x != null && y != null && (x.equals(y) || FtbTeamHelper.sameTeam(x, y));
    }

    private static UUID side(LivingEntity e) { return e instanceof Player ? e.getUUID() : e instanceof OwnableEntity o ? o.getOwnerUUID() : null; }

    /** The warlock's pact: part of a wound goes back to whoever dealt it. Never answers an answer, and never with more than the wearer's own health. */
    private static void struck(LivingEntity victim, DamageSource by, float damage) {
        if (victim.level().isClientSide || damage <= 0 || by.is(DamageTypes.THORNS) || !(by.getEntity() instanceof LivingEntity attacker) || attacker == victim || !attacker.isAlive()) return;
        double poison = value(victim, Bonus.SWARM, 0), hex = value(attacker, Bonus.HEX, 0);
        if (poison > 0) attacker.addEffect(new MobEffectInstance(MobEffects.POISON, (int) (poison * 20), 0), victim);
        if (hex > 0) {
            Fight f = fight(victim);
            f.hex = hex;
            f.hexed = victim.level().getGameTime() + (long) (value(attacker, Bonus.HEX, 1) * 20);
        }
        double back = value(victim, Bonus.WARLOCK, 0);
        if (back <= 0) return;
        attacker.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, (int) (value(victim, Bonus.WARLOCK, 1) * 20), 0), victim);
        attacker.hurt(victim.damageSources().thorns(victim), (float) (Math.min(damage, victim.getMaxHealth()) * back / 100));
    }

    /** The necromancer's share of a kill. */
    private static void harvest(LivingEntity killer) {
        if (killer.level().isClientSide || !killer.isAlive()) return;
        double health = value(killer, Bonus.NECROMANCER, 0);
        if (health <= 0) return;
        killer.heal((float) (killer.getMaxHealth() * health / 100));
        magicule(killer, value(killer, Bonus.NECROMANCER, 1));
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
        float now = after(victim, attacker, by, e.getAmount());
        if (now <= 0 && e.getAmount() > 0) e.setCanceled(true);
        else if (now != e.getAmount()) e.setAmount(now);
    }

    /** The damage of a hit once both sides' armour has had its say. */
    static float after(LivingEntity victim, LivingEntity attacker, DamageSource by, float amount) {
        double factor = 1 - Math.min(0.75, value(victim, Bonus.PALADIN, 0) / 100);
        if (AntiMagic.isMagic(by)) factor *= 1 - Math.min(0.75, value(victim, Bonus.RUNE, 0) / 100);
        if (by.is(DamageTypes.ON_FIRE)) factor *= 1 - Math.min(1, value(victim, Bonus.EMBER, 1) / 100);
        double fists = 0;
        if (attacker != null) {
            factor *= 1 + (more(attacker, victim, by) + rhythm(attacker, victim, by)) / 100;
            Fight f = FIGHTS.get(attacker);
            if (f != null && f.hexed > attacker.level().getGameTime()) factor *= 1 - Math.min(0.75, f.hex / 100);
            if (ClassArmourRules.behind(attacker.getX() - victim.getX(), attacker.getZ() - victim.getZ(), victim.getYRot() + 180)) factor *= 1 - Math.min(0.75, value(victim, Bonus.KNIGHT, 0) / 100);
            if (attacker.getType().is(EntityTypeTags.UNDEAD)) factor *= 1 - Math.min(0.75, value(victim, Bonus.CLERIC, 1) / 100);
            if (barehanded(attacker, by)) fists = value(attacker, Bonus.MONK, 0);
        }
        return factor != 1 || fists != 0 ? (float) ((amount + fists) * factor) : amount;
    }

    /** Percent more for the hit that opens a fight and for every third blow of a row. A hit the target shrugs off (still red from the last one) does not count. */
    private static double rhythm(LivingEntity a, LivingEntity victim, DamageSource by) {
        long now = a.level().getGameTime();
        if (value(victim, Bonus.KIMONO, 0) > 0) fight(victim).last = now;
        double opening = value(a, Bonus.KIMONO, 0), third = value(a, Bonus.FIGHTER, 0), more = 0;
        if (opening <= 0 && third <= 0 || victim.invulnerableTime > 10) return 0;
        Fight f = fight(a);
        if (opening > 0 && now - f.last >= 100) more += opening;
        if (third > 0 && by.getDirectEntity() == a && !by.is(DamageTypes.THORNS) && !AntiMagic.isMagic(by)) {
            f.blow = ClassArmourRules.blow(f.blow, now - f.last, f.target == victim.getId());
            f.target = victim.getId();
            if (f.blow == 3) more += third;
        }
        f.last = now;
        return more;
    }

    /** What a skill still costs this caster ({@code mixin.EnergyCostMixin}). */
    public static double cost(LivingEntity e, double magicule) { return magicule <= 0 || e.level().isClientSide ? magicule : magicule * (1 - Math.min(0.75, value(e, Bonus.MAGE_ROBE, 0) / 100)); }

    private static boolean barehanded(LivingEntity a, DamageSource by) { return a.getMainHandItem().isEmpty() && by.getDirectEntity() == a && !by.is(DamageTypes.THORNS) && !AntiMagic.isMagic(by); }

    /** Percent this attacker's armour adds to a hit. */
    static double more(LivingEntity a, LivingEntity victim, DamageSource by) {
        double more = value(a, Bonus.BERSERKER, 0) * ClassArmourRules.rage(a.getHealth() / a.getMaxHealth());
        if (ClassArmourRules.behind(a.getX() - victim.getX(), a.getZ() - victim.getZ(), victim.getYRot())) more += value(a, Bonus.ASSASSIN, 0);
        if (by.is(DamageTypeTags.IS_PROJECTILE)) more += value(a, Bonus.ARCHER, 0);
        if (AntiMagic.isMagic(by)) more += value(a, Bonus.SORCERER, 0);
        if (barehanded(a, by)) more += value(a, Bonus.MONK, 1);
        if (by.is(DamageTypeTags.IS_FIRE)) more += value(a, Bonus.EMBER, 0);
        if (by.is(DamageTypeTags.IS_LIGHTNING)) more += value(a, Bonus.STORM, 0);
        if (AntiMagic.isMagic(by) && a.level().isNight()) more += value(a, Bonus.STAR, 0);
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
