package com.newuniverse.nusmp.mana;

import com.newuniverse.nusmp.blackclover.GrimoirePages;
import com.newuniverse.nusmp.blackclover.Kingdom;
import com.newuniverse.nusmp.multiverse.ClassRules;
import com.newuniverse.nusmp.multiverse.ClassRules.Effect;
import com.newuniverse.nusmp.multiverse.MultiverseConfig;
import com.newuniverse.nusmp.multiverse.MultiverseProfile;
import com.newuniverse.nusmp.multiverse.Race;
import com.newuniverse.nusmp.multiverse.SocialClass;
import com.newuniverse.nusmp.wizard.TowerGift;
import io.github.manasmods.tensura.registry.attribute.TensuraAttributes;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

/**
 * 1.6.0: what a person of the Black Clover world carries on top of their Tensura stats (the Tensura race, EP, magicules and skills
 * all stay as they are): the <b>kingdom</b> they hail from and the <b>blood</b> of a Tensura race mixed into theirs, each with a buff
 * and a debuff, and the buffs of their <b>Mage Stage</b>. Chosen by the Tower Wizard's questionnaire (see wizard.Questionnaire),
 * applied as transient attribute modifiers (re-applied after a relog or a respawn), never as a luck tier.
 */
public final class Heritage {
    private Heritage() {}

    private static final String KEY = "nusmp_heritage";
    private static final ResourceLocation MARKER = ResourceLocation.fromNamespaceAndPath("anime_multiverse", "heritage_marker");

    private record Mod(Holder<Attribute> attr, double amount, Operation op) {}

    private static Mod add(Holder<Attribute> a, double v) { return new Mod(a, v, Operation.ADD_VALUE); }
    private static Mod pct(Holder<Attribute> a, double v) { return new Mod(a, v, Operation.ADD_MULTIPLIED_BASE); }

    /** A line for the status panel and the result screen. */
    public record Trait(String buff, String debuff) {}

    // ---------------------------------------------------------------- storage
    private static CompoundTag data(Player p) {
        CompoundTag pd = p.getPersistentData();
        if (!pd.contains(Player.PERSISTED_NBT_TAG, 10)) pd.put(Player.PERSISTED_NBT_TAG, new CompoundTag());
        CompoundTag root = pd.getCompound(Player.PERSISTED_NBT_TAG);
        if (!root.contains(KEY, 10)) root.put(KEY, new CompoundTag());
        return root.getCompound(KEY);
    }

    public static Kingdom kingdom(Player p) {
        try { return Kingdom.valueOf(data(p).getString("Kingdom")); } catch (IllegalArgumentException e) { return null; }
    }

    public static Race blood(Player p) { return Race.byName(data(p).getString("Blood")); }

    public static void set(Player p, Kingdom k, Race blood) {
        CompoundTag d = data(p);
        d.putString("Kingdom", k == null ? "" : k.name());
        d.putString("Blood", blood == null ? "" : blood.name());
        d.putString("Applied", "");
    }

    // ---------------------------------------------------------------- the tables
    static List<Mod> kingdomMods(Kingdom k) {
        return switch (k) {
            case CLOVER -> List.of(add(Attributes.MAX_HEALTH, 2), pct(Attributes.ATTACK_DAMAGE, 0.03), add(Attributes.ARMOR, -1));
            case SPADE -> List.of(pct(Attributes.ATTACK_DAMAGE, 0.08), add(Attributes.MAX_HEALTH, -2));
            case HEART -> List.of(pct(Attributes.ATTACK_DAMAGE, -0.05));
            case DIAMOND -> List.of(add(Attributes.LUCK, 1), pct(Attributes.MOVEMENT_SPEED, 0.04), add(Attributes.ARMOR, -1));
        };
    }

    public static Trait kingdomTrait(Kingdom k) {
        Trait base = kingdomBase(k);
        TMod[] t = kingdomTensura(k);
        return new Trait(base.buff() + "; " + t[0].label(), base.debuff() + "; " + t[1].label());
    }

    private static Trait kingdomBase(Kingdom k) {
        return switch (k) {
            case CLOVER -> new Trait("+2 max health, +3% attack: hardy, stubborn", "-1 armor: poor at defence");
            case SPADE -> new Trait("+8% attack, spells hit 5% harder: ruthless", "-2 max health: reckless");
            case HEART -> new Trait("spells cost 5% less: Mana Method flows easily", "-5% attack: a gentle hand");
            case DIAMOND -> new Trait("+1 luck, +4% speed: quick and fortunate", "-1 armor: trusts coin over steel");
        };
    }

    static List<Mod> bloodMods(Race r) {
        return switch (r) {
            case HUMAN -> List.of(add(Attributes.LUCK, 1), add(Attributes.MAX_HEALTH, -1));
            case ELF -> List.of(pct(Attributes.MOVEMENT_SPEED, 0.04), add(Attributes.MAX_HEALTH, -2));
            case DWARF -> List.of(add(Attributes.ARMOR_TOUGHNESS, 1), pct(Attributes.MOVEMENT_SPEED, -0.04));
            case BEASTFOLK -> List.of(pct(Attributes.MOVEMENT_SPEED, 0.05), add(Attributes.ARMOR, -1));
            case OGRE -> List.of(pct(Attributes.ATTACK_DAMAGE, 0.06), add(Attributes.LUCK, -1));
            case GOBLIN -> List.of(add(Attributes.LUCK, 1), add(Attributes.MAX_HEALTH, -2));
            case GIANT -> List.of(add(Attributes.MAX_HEALTH, 3), pct(Attributes.MOVEMENT_SPEED, -0.05));
            case ORC -> List.of(add(Attributes.MAX_HEALTH, 2), add(Attributes.LUCK, -1));
            case DRAGONEWT -> List.of(add(Attributes.ARMOR, 1), pct(Attributes.MOVEMENT_SPEED, -0.03));
            case MERFOLK -> List.of(add(Attributes.WATER_MOVEMENT_EFFICIENCY, 0.3), pct(Attributes.MOVEMENT_SPEED, -0.03));
            case SLIME -> List.of(add(Attributes.ARMOR, 1), pct(Attributes.ATTACK_DAMAGE, -0.04));
            case VAMPIRE -> List.of(pct(Attributes.ATTACK_DAMAGE, 0.04), add(Attributes.ARMOR, -1));
            case UNDEAD -> List.of(add(Attributes.KNOCKBACK_RESISTANCE, 0.15), add(Attributes.MAX_HEALTH, -2));
            case DAEMON, DEVIL -> List.of(pct(Attributes.ATTACK_DAMAGE, 0.05), add(Attributes.MAX_HEALTH, -2));
        };
    }

    public static Trait bloodTrait(Race r) {
        Trait base = bloodBase(r);
        TMod[] t = bloodTensura(r);
        return new Trait(base.buff() + "; " + t[0].label(), base.debuff() + "; " + t[1].label());
    }

    private static Trait bloodBase(Race r) {
        return switch (r) {
            case HUMAN -> new Trait("+1 luck: adaptable", "-1 max health: frail");
            case ELF -> new Trait("+4% speed: agile", "-2 max health: fragile");
            case DWARF -> new Trait("+1 armor toughness: sturdy", "-4% speed: slow");
            case BEASTFOLK -> new Trait("+5% speed: fast hunter", "-1 armor: light skin");
            case OGRE -> new Trait("+6% attack: a warrior's blood", "-1 luck: a brute's fortune");
            case GOBLIN -> new Trait("+1 luck: nimble and sly", "-2 max health: small");
            case GIANT -> new Trait("+3 max health: immovable", "-5% speed: ponderous");
            case ORC -> new Trait("+2 max health: tough", "-1 luck: unlucky");
            case DRAGONEWT -> new Trait("+1 armor: scaled", "-3% speed: heavy-footed");
            case MERFOLK -> new Trait("swims well: +0.3 water efficiency", "-3% speed on land");
            case SLIME -> new Trait("+1 armor: elastic", "-4% attack: soft");
            case VAMPIRE -> new Trait("+4% attack: a predator", "-1 armor: thin skin");
            case UNDEAD -> new Trait("+0.15 knockback resistance: unfeeling", "-2 max health: brittle");
            case DAEMON, DEVIL -> new Trait("+5% attack: a fiend's blood", "-2 max health: a fiend's price");
        };
    }

    // ---------------------------------------------------------------- social class (1.11.0; the numbers are in multiverse/ClassRules since 7.24.0): a trade, never a tier
    private static ClassRules.Table classTable() { return MultiverseConfig.classRework() ? ClassRules.loaded() : ClassRules.OLD; }

    private static int classStrength() { return MultiverseConfig.classRework() ? MultiverseConfig.classStrength() : 100; }

    /** The class counts from the day a grimoire accepted the player: before that everybody reads as a Commoner. */
    public static boolean classCounts(Player p) {
        return !MultiverseConfig.classRework() || MultiverseProfile.accepted(p) || GrimoirePages.grimoireOf(p).isPresent();
    }

    /** One effect of the player's class; neutral while the class does not count. */
    public static double social(Player p, Effect e) {
        return classCounts(p) ? classTable().get(MultiverseProfile.socialClass(p), e, classStrength()) : e.neutral;
    }

    /** More EP gained (0.1 = +10 %): the class and Fate's big gift (wizard/TowerGift, 7.25.0), added up. */
    public static double epGain(Player p) { return social(p, Effect.EP_GAIN) + TowerGift.epGain(p); }

    private static List<Mod> socialMods(Player p) {
        double ep = epGain(p), regen = social(p, Effect.REGEN);
        return Stream.of(
                pct(TensuraAttributes.MAGICULE_GAIN, ep), pct(TensuraAttributes.AURA_GAIN, ep),
                pct(TensuraAttributes.MAGICULE_REGENERATION_MULTIPLIER, regen), pct(TensuraAttributes.AURA_REGENERATION_MULTIPLIER, regen),
                pct(TensuraAttributes.ABILITY_MASTERY_GAIN, social(p, Effect.MASTERY_GAIN) + TowerGift.mastery(p)), pct(TensuraAttributes.ABILITY_LEARNING_GAIN, social(p, Effect.LEARNING_GAIN)),
                add(Attributes.MAX_HEALTH, social(p, Effect.HEALTH)), pct(Attributes.MAX_HEALTH, social(p, Effect.HEALTH_SHARE)),
                pct(Attributes.MOVEMENT_SPEED, social(p, Effect.SPEED)), add(Attributes.ARMOR, social(p, Effect.ARMOR)), add(Attributes.LUCK, social(p, Effect.LUCK))
        ).filter(m -> m.amount() != 0).toList();
    }

    public static Trait socialTrait(SocialClass c) {
        String[] why = switch (c) {
            case ROYALTY -> new String[]{"magic is a birthright", "sheltered, and much is expected"};
            case NOBLE -> new String[]{"schooled", "never learned to take a blow"};
            case COMMONER -> new String[]{"works hard, learns fast", "no family magic"};
            case PEASANT -> new String[]{"hard years teach", "no tutors"};
        };
        String buff = classTable().describe(c, true, classStrength()), debuff = classTable().describe(c, false, classStrength());
        return new Trait(buff.equals("none") ? buff : buff + ": " + why[0], debuff.equals("none") ? debuff : debuff + ": " + why[1]);
    }

    public static Trait socialTrait(Player p) {
        return classCounts(p) ? socialTrait(MultiverseProfile.socialClass(p)) : new Trait("nothing until a grimoire accepts you", "none");
    }

    /** Multiplies spell costs. */
    public static double socialCost(Player p) { return social(p, Effect.SPELL_COST) * com.newuniverse.nusmp.exam.EmptyRoad.cost(p); }

    /** Multiplies spell damage. */
    public static double socialPower(Player p) { return social(p, Effect.SPELL_POWER); }

    /** Multiplies the gold stars a mission earns. */
    public static double starMult(Player p) { return social(p, Effect.STARS); }

    /** Multiplies a mastery gain that is given as a number: Tensura's mastery attribute does not reach those (the class part is 0 with the old class numbers; Fate's gift is added). */
    public static double socialMastery(Player p) { return 1.0 + (MultiverseConfig.classRework() ? social(p, Effect.MASTERY_GAIN) : 0) + TowerGift.mastery(p); }

    /** A class that gets hungry slower gets part of the exhaustion spent since the last sample (40 ticks ago) back. Only ever lowers it. */
    private static void slowHunger(ServerPlayer p) {
        double use = social(p, Effect.HUNGER);
        if (use >= 1.0) return;
        CompoundTag d = data(p);
        FoodData f = p.getFoodData();
        float ex = f.getExhaustionLevel();
        if (d.getInt("HungerTick") == p.tickCount - 40) {                                          // a sample of this life and this login
            float kept = ClassRules.slowerHunger(d.getInt("HungerFood"), d.getFloat("HungerSat"), d.getFloat("HungerEx"), f.getFoodLevel(), f.getSaturationLevel(), ex, use);
            if (kept < ex) { ex = kept; f.setExhaustion(kept); }
        }
        d.putInt("HungerTick", p.tickCount);
        d.putInt("HungerFood", f.getFoodLevel());
        d.putFloat("HungerSat", f.getSaturationLevel());
        d.putFloat("HungerEx", ex);
    }

    // ---------------------------------------------------------------- Tensura's own attributes (multipliers: a percentage of the base)
    private record TMod(Holder<Attribute> attr, double amount, boolean flat, String label) {}

    /** A percentage of the attribute's base (attributes whose base is 1 or more). */
    private static TMod tm(Holder<Attribute> a, double pct, String label) { return new TMod(a, pct, false, label); }

    /** A flat amount, for the resistances whose base is 0 (a percentage of zero is nothing). */
    private static TMod fl(Holder<Attribute> a, double v, String label) { return new TMod(a, v, true, label); }

    /** buff, debuff */
    private static TMod[] kingdomTensura(Kingdom k) {
        return switch (k) {
            case CLOVER -> new TMod[]{tm(TensuraAttributes.MAGICULE_REGENERATION_MULTIPLIER, 0.10, "+10% magicule regeneration"), tm(TensuraAttributes.ABILITY_LEARNING_GAIN, -0.05, "-5% skill learning")};
            case SPADE -> new TMod[]{tm(TensuraAttributes.DARKNESS_BOOST, 0.10, "+10% darkness-element power"), fl(TensuraAttributes.MAGIC_RESISTANCE, -0.1, "-0.1 magic resistance")};
            case HEART -> new TMod[]{tm(TensuraAttributes.ABILITY_MASTERY_GAIN, 0.10, "+10% skill mastery gain"), tm(TensuraAttributes.AURA_REGENERATION_MULTIPLIER, -0.05, "-5% aura regeneration")};
            case DIAMOND -> new TMod[]{tm(TensuraAttributes.MAGICULE_GAIN, 0.10, "+10% magicule gain"), tm(TensuraAttributes.DODGE_STRENGTH, -0.05, "-5% dodge strength")};
        };
    }

    private static TMod[] bloodTensura(Race r) {
        return switch (r) {
            case HUMAN -> new TMod[]{tm(TensuraAttributes.ABILITY_LEARNING_GAIN, 0.10, "+10% skill learning"), tm(TensuraAttributes.AURA_REGENERATION_MULTIPLIER, -0.05, "-5% aura regeneration")};
            case ELF -> new TMod[]{tm(TensuraAttributes.WIND_BOOST, 0.10, "+10% wind-element power"), fl(TensuraAttributes.EARTH_RESISTANCE, -0.1, "-0.1 earth resistance")};
            case DWARF -> new TMod[]{tm(TensuraAttributes.EARTH_BOOST, 0.10, "+10% earth-element power"), fl(TensuraAttributes.WIND_RESISTANCE, -0.1, "-0.1 wind resistance")};
            case BEASTFOLK -> new TMod[]{tm(TensuraAttributes.DODGE_STRENGTH, 0.10, "+10% dodge strength"), fl(TensuraAttributes.MAGIC_RESISTANCE, -0.05, "-0.05 magic resistance")};
            case OGRE -> new TMod[]{tm(TensuraAttributes.AURA_REGENERATION_MULTIPLIER, 0.10, "+10% aura regeneration"), tm(TensuraAttributes.MAGICULE_REGENERATION_MULTIPLIER, -0.05, "-5% magicule regeneration")};
            case GOBLIN -> new TMod[]{tm(TensuraAttributes.ABILITY_MASTERY_GAIN, 0.10, "+10% skill mastery gain"), fl(TensuraAttributes.MAGIC_RESISTANCE, -0.05, "-0.05 magic resistance")};
            case GIANT -> new TMod[]{tm(TensuraAttributes.AURA_GAIN, 0.10, "+10% aura gain"), tm(TensuraAttributes.DODGE_STRENGTH, -0.10, "-10% dodge strength")};
            case ORC -> new TMod[]{fl(TensuraAttributes.FLAME_RESISTANCE, 0.1, "+0.1 flame resistance"), fl(TensuraAttributes.WATER_RESISTANCE, -0.1, "-0.1 water resistance")};
            case DRAGONEWT -> new TMod[]{tm(TensuraAttributes.FLAME_BOOST, 0.10, "+10% flame-element power"), fl(TensuraAttributes.WATER_RESISTANCE, -0.05, "-0.05 water resistance")};
            case MERFOLK -> new TMod[]{tm(TensuraAttributes.WATER_BOOST, 0.10, "+10% water-element power"), fl(TensuraAttributes.FLAME_RESISTANCE, -0.1, "-0.1 flame resistance")};
            case SLIME -> new TMod[]{tm(TensuraAttributes.MAGICULE_GAIN, 0.10, "+10% magicule gain"), tm(TensuraAttributes.ABILITY_LEARNING_GAIN, -0.05, "-5% skill learning")};
            case VAMPIRE -> new TMod[]{tm(TensuraAttributes.DARKNESS_BOOST, 0.10, "+10% darkness-element power"), fl(TensuraAttributes.LIGHT_RESISTANCE, -0.1, "-0.1 light resistance")};
            case UNDEAD -> new TMod[]{fl(TensuraAttributes.DARKNESS_RESISTANCE, 0.1, "+0.1 darkness resistance"), fl(TensuraAttributes.LIGHT_RESISTANCE, -0.1, "-0.1 light resistance")};
            case DAEMON, DEVIL -> new TMod[]{tm(TensuraAttributes.MAGICULE_REGENERATION_MULTIPLIER, 0.10, "+10% magicule regeneration"), fl(TensuraAttributes.LIGHT_RESISTANCE, -0.1, "-0.1 light resistance")};
        };
    }

    /** A person of this mage stage: sturdier the higher they stand. */
    private static List<Mod> stageMods(ManaLaw.Stage s) {
        double hp = (9 - s.number()) * 0.6 + (s.saint() ? 4 : s.arcane() ? 2 : 0);
        double spd = (9 - s.number()) * 0.003;
        List<Mod> l = new ArrayList<>();
        if (hp > 0) l.add(add(Attributes.MAX_HEALTH, hp));
        if (spd > 0) l.add(pct(Attributes.MOVEMENT_SPEED, spd));
        return l;
    }

    /** The Wizard King's awakening: a leap in body, the way a true hero's or a demon lord's awakening is. */
    private static List<Mod> crownMods() {
        if (com.newuniverse.nusmp.multiverse.MultiverseConfig.wkRework())                       // 5.41.0: a little stronger than before
            return List.of(add(Attributes.MAX_HEALTH, 30), add(Attributes.ARMOR, 6), add(Attributes.ARMOR_TOUGHNESS, 3), pct(Attributes.ATTACK_DAMAGE, 0.25),
                    pct(Attributes.MOVEMENT_SPEED, 0.12), add(Attributes.KNOCKBACK_RESISTANCE, 0.4), add(Attributes.LUCK, 3));
        return List.of(add(Attributes.MAX_HEALTH, 20), add(Attributes.ARMOR, 4), add(Attributes.ARMOR_TOUGHNESS, 2), pct(Attributes.ATTACK_DAMAGE, 0.15),
                pct(Attributes.MOVEMENT_SPEED, 0.10), add(Attributes.KNOCKBACK_RESISTANCE, 0.3), add(Attributes.LUCK, 2));
    }

    private static final List<Holder<Attribute>> TOUCHED = List.of(Attributes.MAX_HEALTH, Attributes.ATTACK_DAMAGE, Attributes.ARMOR, Attributes.LUCK,
            Attributes.MOVEMENT_SPEED, Attributes.ARMOR_TOUGHNESS, Attributes.KNOCKBACK_RESISTANCE, Attributes.WATER_MOVEMENT_EFFICIENCY);

    private static final int MAX_MODS = 32;

    private static ResourceLocation id(int i) { return ResourceLocation.fromNamespaceAndPath("anime_multiverse", "heritage_" + i); }

    // ---------------------------------------------------------------- numbers other systems read
    public static double costMult(Player p) { return (kingdom(p) == Kingdom.HEART ? 0.95 : 1.0) * socialCost(p); }

    public static double powerMult(Player p) { return (kingdom(p) == Kingdom.SPADE ? 1.05 : 1.0) * socialPower(p); }

    // ---------------------------------------------------------------- applying
    private static final com.newuniverse.nusmp.perf.PerfProbe.Section PROBE_S_MANA_HERITAGE = com.newuniverse.nusmp.perf.PerfProbe.section("s.mana.heritage");   // 1.99.0: performance probe (off by default: one flag read)

    public static void onPlayerTick(PlayerTickEvent.Post event) {
        long t0 = com.newuniverse.nusmp.perf.PerfProbe.begin();
        try {
            onPlayerTick0(event);
        } finally {
            com.newuniverse.nusmp.perf.PerfProbe.end(PROBE_S_MANA_HERITAGE, t0);
        }
    }

    private static void onPlayerTick0(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || p.tickCount % 40 != 27) return;
        slowHunger(p);
        refresh(p);
    }

    /** Applies the attribute changes when something they depend on changed since the last time. */
    public static void refresh(ServerPlayer p) {
        Kingdom k = kingdom(p);
        Race b = blood(p);
        ManaLaw.Stage st = ManaLaw.stage(p);
        String sig = (k == null ? "-" : k.name()) + "|" + (b == null ? "-" : b.name()) + "|" + st.label() + "|" + (classCounts(p) ? MultiverseProfile.socialClass(p).name() + classStrength() + "x" + classTable().hashCode() : "-") + "|" + TowerGift.mastery(p) + "|" + TowerGift.epGain(p) + (com.newuniverse.nusmp.multiverse.WizardKing.isKing(p) ? "|WK" : "");
        AttributeInstance marker = p.getAttribute(Attributes.MOVEMENT_SPEED);
        boolean present = marker != null && marker.hasModifier(MARKER);
        if (present && sig.equals(data(p).getString("Applied"))) return;
        java.util.Set<Holder<Attribute>> cleanup = new java.util.LinkedHashSet<>(TOUCHED);
        for (Kingdom kk : Kingdom.values()) for (TMod t : kingdomTensura(kk)) cleanup.add(t.attr());
        for (Race rr : Race.values()) for (TMod t : bloodTensura(rr)) cleanup.add(t.attr());
        for (Holder<Attribute> a : cleanup) {
            AttributeInstance inst = p.getAttribute(a);
            if (inst == null) continue;
            for (int i = 0; i < MAX_MODS; i++) inst.removeModifier(id(i));
        }
        List<Mod> all = new ArrayList<>();
        if (k != null) { all.addAll(kingdomMods(k)); for (TMod t : kingdomTensura(k)) all.add(t.flat() ? add(t.attr(), t.amount()) : pct(t.attr(), t.amount())); }
        if (b != null) { all.addAll(bloodMods(b)); for (TMod t : bloodTensura(b)) all.add(t.flat() ? add(t.attr(), t.amount()) : pct(t.attr(), t.amount())); }
        all.addAll(stageMods(st));
        all.addAll(socialMods(p));
        if (com.newuniverse.nusmp.multiverse.WizardKing.isKing(p)) all.addAll(crownMods());
        int n = 0;
        for (Mod m : all) {
            AttributeInstance inst = p.getAttribute(m.attr());
            if (inst != null && n < MAX_MODS) inst.addTransientModifier(new AttributeModifier(id(n++), m.amount(), m.op()));
        }
        if (marker != null) { marker.removeModifier(MARKER); marker.addTransientModifier(new AttributeModifier(MARKER, 0, Operation.ADD_VALUE)); }
        data(p).putString("Applied", sig);
        if (p.getHealth() > p.getMaxHealth()) p.setHealth(p.getMaxHealth());
    }
}
