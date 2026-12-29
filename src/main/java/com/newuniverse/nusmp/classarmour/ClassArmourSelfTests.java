package com.newuniverse.nusmp.classarmour;

import com.mojang.authlib.GameProfile;
import com.newuniverse.nusmp.classarmour.ClassArmourRules.Bonus;
import com.newuniverse.nusmp.labyrinth.mega.SelfTests;
import com.newuniverse.nusmp.labyrinth.mega.SelfTests.Result;
import io.github.manasmods.tensura.entity.human.CloneEntity;
import io.github.manasmods.tensura.registry.entity.HumanEntityTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Husk;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.common.util.FakePlayerFactory;

import java.util.UUID;

/** The class armours on the CI server (prefix {@code classarmour}): registered, worn by a player and by an avatar, bonus on with four pieces, smaller with two, gone with one. */
final class ClassArmourSelfTests {
    private ClassArmourSelfTests() {}

    static void register() {
        SelfTests.register("classarmour.player", s -> worn(FakePlayerFactory.get(s.overworld(), new GameProfile(UUID.nameUUIDFromBytes("classarmour_selftest".getBytes()), "[classarmour_selftest]"))));
        SelfTests.register("classarmour.avatar", s -> worn(new CloneEntity(HumanEntityTypes.CLONE.get(), s.overworld())));
        SelfTests.register("classarmour.drops", ClassArmourSelfTests::drops);
        SelfTests.register("classarmour.six", ClassArmourSelfTests::six);
        SelfTests.register("classarmour.outfits", ClassArmourSelfTests::outfits);
        SelfTests.register("classarmour.followers", ClassArmourSelfTests::followers);
        SelfTests.register("classarmour.robes", ClassArmourSelfTests::robes);
        SelfTests.register("classarmour.trust", ClassArmourSelfTests::trust);
    }

    private static Result worn(LivingEntity e) {
        if (ClassArmourConfig.strength() <= 0) return Result.ok("set bonuses are switched off");
        double small = ClassArmourConfig.small(), strength = ClassArmourConfig.strength();
        try {
            for (ClassArmourRules.Set s : ClassArmourRules.SETS) {
                ClassArmourBoot.wear(e, s);
                Bonus b = s.bonus();
                for (int k = 0; k < 4; k++) if (ClassArmourItems.stack(s, k).getItem() != e.getItemBySlot(slot(k)).getItem()) return Result.fail(s.id() + " piece " + k + " is not worn");
                if (Math.abs(ClassArmourBonus.value(e, b, 0) - b.full(0) * strength) > 1e-6) return Result.fail(s.id() + " gives " + ClassArmourBonus.value(e, b, 0));
                for (Bonus other : Bonus.values()) if (other != b && ClassArmourBonus.value(e, other, 0) != 0) return Result.fail(s.id() + " also gives " + other);
                e.setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY);
                e.setItemSlot(EquipmentSlot.CHEST, ItemStack.EMPTY);
                if (Math.abs(ClassArmourBonus.value(e, b, 0) - b.full(0) * small * strength) > 1e-6) return Result.fail("two pieces of " + s.id() + " give " + ClassArmourBonus.value(e, b, 0));
                e.setItemSlot(EquipmentSlot.LEGS, ItemStack.EMPTY);
                if (ClassArmourBonus.value(e, b, 0) != 0) return Result.fail("one piece of " + s.id() + " gives a bonus");
            }
            double before = e.getAttributeValue(Attributes.MOVEMENT_SPEED);
            ClassArmourBoot.wear(e, ClassArmourRules.SETS.get(7));
            ClassArmourBonus.refresh(e);
            if (!(e.getAttributeValue(Attributes.MOVEMENT_SPEED) > before)) return Result.fail("the ranger's set does not make faster");
            for (int k = 0; k < 4; k++) e.setItemSlot(slot(k), ItemStack.EMPTY);
            ClassArmourBonus.refresh(e);
            if (Math.abs(e.getAttributeValue(Attributes.MOVEMENT_SPEED) - before) > 1e-6) return Result.fail("the speed stays after the armour is off");
            return Result.ok("all " + ClassArmourRules.SETS.size() + " sets work on " + e.getClass().getSimpleName());
        } finally {
            for (int k = 0; k < 4; k++) e.setItemSlot(slot(k), ItemStack.EMPTY);
            ClassArmourBonus.refresh(e);
        }
    }

    /** Every Magic Knight robe set: its four pieces are worn as one set, and the newer ones strengthen their magic and no other. */
    private static Result robes(MinecraftServer server) {
        var p = FakePlayerFactory.get(server.overworld(), new GameProfile(UUID.nameUUIDFromBytes("robes_selftest".getBytes()), "[robes_selftest]"));
        double el = com.newuniverse.nusmp.NUConfig.GEAR_ELEMENT_BONUS.get() / 100.0;
        try {
            for (var set : com.newuniverse.nusmp.item.NUItems.SETS) {
                var chest = set.chest().get();
                ClassArmourBoot.wear(p, chest.setId);
                if (com.newuniverse.nusmp.item.MagicGear.robe(p) != chest.kind || com.newuniverse.nusmp.item.MagicGear.setScale(p) != 1.5) return Result.fail(chest.setId + " is not worn as a set");
                if (chest.kind.extra == null) continue;
                for (var m : com.newuniverse.nusmp.blackclover.MagicType.values()) {
                    double want = chest.kind.types.contains(m) ? 1 + el * 1.5 : 1, got = com.newuniverse.nusmp.item.MagicGear.damageMult(p, m);
                    if (Math.abs(want - got) > 1e-6) return Result.fail(chest.setId + " gives " + m + " x" + got);
                }
            }
            return Result.ok(com.newuniverse.nusmp.item.NUItems.SETS.size() + " robe sets work");
        } finally {
            for (int k = 0; k < 4; k++) p.setItemSlot(slot(k), ItemStack.EMPTY);
        }
    }

    /** The 46 follower armours: every piece is there, protects, and gives its one or two bonuses and no other. */
    private static Result followers(MinecraftServer server) {
        var e = new Husk(EntityType.HUSK, server.overworld());
        double strength = ClassArmourConfig.strength(), small = ClassArmourConfig.small();
        int plain = e.getArmorValue();
        for (var w : com.newuniverse.nusmp.gachaarmour.FollowerArmourRules.ALL) {
            ClassArmourBoot.wear(e, w.set());
            for (int k = 0; k < 4; k++) if (!(e.getItemBySlot(slot(k)).getItem() instanceof com.newuniverse.nusmp.gachaarmour.GachaArmourItems.GearItem g) || !g.set().npc().equals(w.card()) || g.getDefense() <= 0) return Result.fail(w.set() + " piece " + k + " is not worn");
            for (Bonus b : Bonus.values()) if (Math.abs(ClassArmourBonus.value(e, b, 0) - (w.bonuses().contains(b) ? b.full(0) * strength : 0)) > 1e-6) return Result.fail(w.set() + " gives " + ClassArmourBonus.value(e, b, 0) + " of " + b);
            e.setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY);
            e.setItemSlot(EquipmentSlot.CHEST, ItemStack.EMPTY);
            for (Bonus b : w.bonuses()) if (Math.abs(ClassArmourBonus.value(e, b, 0) - b.full(0) * small * strength) > 1e-6) return Result.fail("two pieces of " + w.set() + " give " + ClassArmourBonus.value(e, b, 0));
        }
        return Result.ok("all " + com.newuniverse.nusmp.gachaarmour.FollowerArmourRules.ALL.size() + " follower armours work (a husk alone has " + plain + " armour)");
    }

    /** A follower hands over boots and leggings by the time it calls its owner a friend, once. */
    private static Result trust(MinecraftServer server) {
        var p = FakePlayerFactory.get(server.overworld(), new GameProfile(UUID.nameUUIDFromBytes("followerarmour_selftest".getBytes()), "[followerarmour_selftest]"));
        var state = com.newuniverse.nusmp.gacha.GachaService.adminState(p);
        try {
            p.getInventory().clearContent();
            state.setTrust("stonehide", 2);
            com.newuniverse.nusmp.gacha.FollowerTrust.settle(p, "stonehide");
            if (!p.getInventory().isEmpty()) return Result.fail("a stranger gives armour away");
            state.setTrust("stonehide", 10);
            for (int k = 0; k < 2; k++) com.newuniverse.nusmp.gacha.FollowerTrust.settle(p, "stonehide");
            java.util.List<String> got = new java.util.ArrayList<>();
            for (ItemStack s : p.getInventory().items) if (!s.isEmpty()) got.add(net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(s.getItem()).getPath() + " " + s.getCount());
            java.util.Collections.sort(got);
            return got.equals(java.util.List.of("follower_stonehide_boots 1", "follower_stonehide_leggings 1")) ? Result.ok("boots and leggings, each once") : Result.fail("a friend gave " + got);
        } finally {
            state.setTrust("stonehide", 0);
            for (int k = 0; k < 4; k++) state.setMeta("g.stonehide.armour." + k, 0);
            p.getInventory().clearContent();
        }
    }

    /** The bonuses of the last six sets, each on two husks that hit, heal or kill. */
    private static Result six(MinecraftServer server) {
        if (ClassArmourConfig.strength() <= 0) return Result.ok("set bonuses are switched off");
        var level = server.overworld();
        for (int k = 12; k < 18; k++) {
            var set = ClassArmourRules.SETS.get(k);
            var worn = new Husk(EntityType.HUSK, level);
            var plain = new Husk(EntityType.HUSK, level);
            for (var e : new Husk[]{worn, plain}) { e.getAttribute(Attributes.MAX_HEALTH).setBaseValue(100); e.setHealth(50); }
            ClassArmourBoot.wear(worn, set);
            ClassArmourBonus.refresh(worn);
            boolean works = switch (set.bonus()) {
                case CLERIC -> { worn.heal(10); plain.heal(10); yield worn.getHealth() > plain.getHealth(); }
                case MONK -> {
                    var other = new Husk(EntityType.HUSK, level);
                    var third = new Husk(EntityType.HUSK, level);
                    for (var e : new Husk[]{other, third}) { e.getAttribute(Attributes.MAX_HEALTH).setBaseValue(100); e.setHealth(100); }
                    other.hurt(level.damageSources().mobAttack(worn), 5);
                    third.hurt(level.damageSources().mobAttack(plain), 5);
                    yield other.getHealth() < third.getHealth() && third.getHealth() < 100;
                }
                case BARD -> { worn.tickCount = 0; ClassArmourBonus.second(worn); yield worn.hasEffect(MobEffects.MOVEMENT_SPEED) && worn.hasEffect(MobEffects.DAMAGE_BOOST) && !ClassArmourBonus.friends(worn, plain); }
                case NECROMANCER -> { plain.hurt(level.damageSources().mobAttack(worn), 10000); yield plain.isDeadOrDying() && worn.getHealth() > 50; }
                case WARLOCK -> { worn.hurt(level.damageSources().mobAttack(plain), 40); yield worn.getHealth() < 50 && plain.getHealth() < 50 && plain.hasEffect(MobEffects.WEAKNESS); }
                case ARTIFICER -> {
                    var chest = worn.getItemBySlot(EquipmentSlot.CHEST);
                    chest.setDamageValue(10);
                    worn.tickCount = 0;
                    ClassArmourBonus.second(worn);
                    yield chest.getDamageValue() < 10;
                }
                default -> false;
            };
            if (!works) return Result.fail(set.id() + " does nothing (worn " + worn.getHealth() + ", plain " + plain.getHealth() + ")");
        }
        return Result.ok("the six newest bonuses work");
    }

    /** The twelve bonuses only the avatar outfits have, in numbers: a hit of 10 before and after. */
    private static Result outfits(MinecraftServer server) {
        if (ClassArmourConfig.strength() != 1) return Result.ok("set bonuses are off or changed");
        var level = server.overworld();
        var src = level.damageSources();
        for (var set : ClassArmourRules.SETS) {
            if (set.bonus().ordinal() < Bonus.KIMONO.ordinal()) continue;
            var worn = new Husk(EntityType.HUSK, level);
            var plain = new Husk(EntityType.HUSK, level);
            plain.setPos(0, 0, 2);                                                               // yaw 0 looks to +z: in front of the wearer
            ClassArmourBoot.wear(worn, set);
            var blow = src.mobAttack(worn);
            boolean works = switch (set.bonus()) {
                case KIMONO -> is(14, ClassArmourBonus.after(plain, worn, blow, 10)) && is(10, ClassArmourBonus.after(plain, worn, blow, 10));
                case FIGHTER -> is(10, ClassArmourBonus.after(plain, worn, blow, 10)) && is(10, ClassArmourBonus.after(plain, worn, blow, 10)) && is(15, ClassArmourBonus.after(plain, worn, blow, 10)) && is(10, ClassArmourBonus.after(plain, worn, blow, 10));
                case KNIGHT -> {
                    boolean front = is(8, ClassArmourBonus.after(worn, plain, src.mobAttack(plain), 10));
                    plain.setPos(0, 0, -2);
                    yield front && is(10, ClassArmourBonus.after(worn, plain, src.mobAttack(plain), 10));
                }
                case RUNE -> is(8, ClassArmourBonus.after(worn, plain, src.indirectMagic(plain, plain), 10)) && is(10, ClassArmourBonus.after(worn, plain, src.mobAttack(plain), 10));
                case EMBER -> is(0, ClassArmourBonus.after(worn, null, src.onFire(), 10)) && is(10, ClassArmourBonus.after(plain, worn, blow, 10));
                case STORM -> is(10, ClassArmourBonus.after(plain, worn, blow, 10)) && ClassArmourBonus.value(worn, Bonus.STORM, 0) == 20;
                case STAR -> is(level.isNight() ? 12 : 10, ClassArmourBonus.after(plain, worn, src.indirectMagic(worn, worn), 10));
                case SWARM -> { worn.hurt(src.mobAttack(plain), 5); yield ClassArmourBonus.value(worn, Bonus.SWARM, 0) == 3; }     // a husk cannot be poisoned
                case HEX -> { plain.hurt(blow, 5); yield is(9, ClassArmourBonus.after(worn, plain, src.mobAttack(plain), 10)); }
                case MAGE_ROBE -> {
                    var ex = io.github.manasmods.tensura.storage.TensuraStorages.getExistenceFrom(worn);
                    ex.setMagicule(1000);
                    yield !io.github.manasmods.tensura.util.EnergyHelper.isOutOfEnergy(worn, 0, 100) && is(910, (float) ex.getMagicule());
                }
                default -> ClassArmourBonus.value(worn, set.bonus(), 0) > 0;                      // XP and critical hits belong to players: seen in the game only
            };
            if (!works) return Result.fail(set.id() + " does not do what it says");
        }
        return Result.ok("the bonuses of the twelve plain outfits work");
    }

    private static boolean is(float want, float got) { return Math.abs(want - got) < 0.01f; }

    private static EquipmentSlot slot(int piece) { return new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}[piece]; }

    private static Result drops(MinecraftServer server) {
        if (!ClassArmourBonus.doubles(new ItemStack(Items.BONE))) return Result.fail("a bone is not doubled");
        for (var never : new net.minecraft.world.item.Item[]{Items.IRON_SWORD, Items.NETHER_STAR, Items.TOTEM_OF_UNDYING, Items.ENCHANTED_BOOK}) if (ClassArmourBonus.doubles(new ItemStack(never))) return Result.fail(never + " would be doubled");
        return Result.ok("only plain drops are doubled");
    }
}
