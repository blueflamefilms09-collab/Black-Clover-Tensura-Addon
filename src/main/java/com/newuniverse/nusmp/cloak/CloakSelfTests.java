package com.newuniverse.nusmp.cloak;

import com.mojang.authlib.GameProfile;
import com.newuniverse.nusmp.classarmour.ClassArmourBonus;
import com.newuniverse.nusmp.labyrinth.mega.SelfTests;
import com.newuniverse.nusmp.labyrinth.mega.SelfTests.Result;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.neoforged.neoforge.common.util.FakePlayerFactory;

import java.util.List;
import java.util.UUID;

/** The Cloak Table on the CI server (prefix {@code cloak}): every core is an item, sewing takes exactly the price or nothing, a changed cloak gives its old cores back, and a worn core works and stops. */
final class CloakSelfTests {
    private CloakSelfTests() {}

    static void register() {
        SelfTests.register("cloak.cores", s -> {
            List<String> none = CloakCores.all().keySet().stream().filter(id -> CloakItem.core(id) == Items.AIR).toList();
            return none.isEmpty() ? Result.ok(CloakCores.all().size() + " cores and parts exist") : Result.fail("no such item: " + none);
        });
        SelfTests.register("cloak.sew", CloakSelfTests::sew);
        SelfTests.register("cloak.gear", CloakSelfTests::gear);
    }

    private static final String EARTH = "anime_multiverse:spirit_core_earth", WIND = "anime_multiverse:spirit_core_wind", DEVIL = "anime_multiverse:devil_core_lucifero";

    private static Result gear(MinecraftServer s) {
        for (int q = 0; q < SquadGear.squads(); q++) for (int i = 0; i < 4; i++)
            if (s.getRecipeManager().byKey(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("anime_multiverse", SquadGear.item(q, i))).isEmpty()) return Result.fail("no recipe for " + SquadGear.item(q, i));
        var p = FakePlayerFactory.get(s.overworld(), new GameProfile(UUID.nameUUIDFromBytes("cloak_geartest".getBytes()), "[cloak_geartest]")); var bag = p.getInventory();
        try {
            p.setGameMode(GameType.SURVIVAL); bag.clearContent(); if (!CloakConfig.squadGear()) return Result.ok("squad gear is off");
            bag.add(new ItemStack(Items.BLACK_WOOL, 7));                                   // the Black Bull robe: 7 black wool and 1 leather
            if (!"missing".equals(CloakTable.gear(p, 4, 1)) || CloakTable.wool(p) != 7) return Result.fail("sewn, or wool taken, without the leather");
            bag.add(new ItemStack(Items.LEATHER)); String wrong = CloakTable.gear(p, 4, 1); if (wrong != null) return Result.fail("not sewn: " + wrong);
            if (CloakTable.wool(p) != 0 || CloakTable.core(p, "minecraft:leather") != 0 || CloakTable.core(p, "anime_multiverse:black_bull_robe") != 1) return Result.fail("the wrong price or piece");
            return Result.ok("36 squad pieces have recipes; one sewn at its recipe's price");
        } finally { bag.clearContent(); }
    }

    private static Result sew(MinecraftServer s) {
        var p = FakePlayerFactory.get(s.overworld(), new GameProfile(UUID.nameUUIDFromBytes("cloak_selftest".getBytes()), "[cloak_selftest]")); var bag = p.getInventory();
        try {
            p.setGameMode(GameType.SURVIVAL); bag.clearContent(); bag.selected = 8;
            CloakDesign d = new CloakDesign(CloakRules.sampleCut(0), CloakRules.sampleBadge(0), List.of(EARTH, DEVIL, WIND, WIND));       // Lucifero's core does the same as Earth's: it is left out
            if (!d.cores().equals(List.of(EARTH, WIND))) return Result.fail("cores in the design: " + d.cores());
            bag.add(new ItemStack(Items.RED_WOOL, CloakConfig.wool())); bag.add(new ItemStack(Items.STRING, CloakConfig.string() * 2));
            for (Item i : new Item[]{Items.BLACK_DYE, Items.RED_DYE, CloakItem.core(EARTH), CloakItem.core(WIND)}) bag.add(new ItemStack(i));
            if (!"missing".equals(CloakTable.sew(p, d, false)) || CloakTable.wool(p) != CloakConfig.wool()) return Result.fail("sewn, or something taken, without the orange dye");
            bag.add(new ItemStack(Items.ORANGE_DYE));
            String wrong = CloakTable.sew(p, d, false); if (wrong != null) return Result.fail("not sewn: " + wrong);
            if (CloakTable.wool(p) != 0 || CloakTable.string(p) != CloakConfig.string() || CloakTable.core(p, EARTH) != 0 || CloakTable.dye(p, 14) != 0) return Result.fail("the wrong price was taken");
            ItemStack cloak = bag.items.stream().filter(i -> i.getItem() instanceof CloakItem).findFirst().orElse(ItemStack.EMPTY).copy(); if (!CloakDesign.of(cloak).equals(d)) return Result.fail("the cloak is not the one that was asked for");
            double speed = p.getAttributeValue(Attributes.MOVEMENT_SPEED), armour = p.getAttributeValue(Attributes.ARMOR);
            p.setItemSlot(EquipmentSlot.CHEST, cloak); CloakPower.look(p, 0);
            if (CloakConfig.strength() > 0 && CloakConfig.cores() > 1 && !(p.getAttributeValue(Attributes.MOVEMENT_SPEED) > speed && p.getAttributeValue(Attributes.ARMOR) > armour)) return Result.fail("the cores do nothing");
            p.setItemSlot(EquipmentSlot.CHEST, ItemStack.EMPTY); CloakPower.look(p, 0);
            if (Math.abs(p.getAttributeValue(Attributes.MOVEMENT_SPEED) - speed) > 1e-6 || Math.abs(p.getAttributeValue(Attributes.ARMOR) - armour) > 1e-6) return Result.fail("the cores still work without the cloak");
            for (int i = 0; i < bag.items.size(); i++) if (bag.items.get(i).getItem() instanceof CloakItem) bag.items.set(i, ItemStack.EMPTY);
            p.setItemInHand(InteractionHand.MAIN_HAND, cloak);
            wrong = CloakTable.sew(p, new CloakDesign(d.cut(), d.badge(), List.of(WIND)), true); if (wrong != null) return Result.fail("not changed: " + wrong);
            if (CloakTable.core(p, EARTH) != 1 || CloakTable.core(p, WIND) != 0 || CloakTable.string(p) != 0) return Result.fail("the core that was taken out did not come back, or more than it did");
            return Result.ok("sewn, worn, changed; " + CloakConfig.wool() + " wool, " + CloakConfig.string() + " string, 3 dyes");
        } finally { bag.clearContent(); p.setItemSlot(EquipmentSlot.CHEST, ItemStack.EMPTY); CloakPower.forget(p.getUUID()); ClassArmourBonus.refresh(p); }
    }
}
