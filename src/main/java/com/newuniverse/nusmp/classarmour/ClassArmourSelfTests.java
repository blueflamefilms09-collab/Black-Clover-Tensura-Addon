package com.newuniverse.nusmp.classarmour;

import com.mojang.authlib.GameProfile;
import com.newuniverse.nusmp.classarmour.ClassArmourRules.Bonus;
import com.newuniverse.nusmp.labyrinth.mega.SelfTests;
import com.newuniverse.nusmp.labyrinth.mega.SelfTests.Result;
import io.github.manasmods.tensura.entity.human.CloneEntity;
import io.github.manasmods.tensura.registry.entity.HumanEntityTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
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

    private static EquipmentSlot slot(int piece) { return new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}[piece]; }

    private static Result drops(MinecraftServer server) {
        if (!ClassArmourBonus.doubles(new ItemStack(Items.BONE))) return Result.fail("a bone is not doubled");
        for (var never : new net.minecraft.world.item.Item[]{Items.IRON_SWORD, Items.NETHER_STAR, Items.TOTEM_OF_UNDYING, Items.ENCHANTED_BOOK}) if (ClassArmourBonus.doubles(new ItemStack(never))) return Result.fail(never + " would be doubled");
        return Result.ok("only plain drops are doubled");
    }
}
