package com.newuniverse.nusmp.wings;

import com.newuniverse.nusmp.labyrinth.mega.SelfTests;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.NeoForgeMod;

/** Why: the wings of armour on a stand-in in the running game: they give flight at their own speed, tire, step aside for another flight and leave nothing behind when taken off. */
public final class WingSelfTests {
    private WingSelfTests() {}

    static void register() { SelfTests.register("wings.flight", WingSelfTests::flight); }

    private static SelfTests.Result fail(String d) { return SelfTests.Result.fail(d); }

    private static SelfTests.Result flight(MinecraftServer server) {
        int tagged = 0;
        for (var ignored : BuiltInRegistries.ITEM.getTagOrEmpty(WingFlight.WINGED)) tagged++;
        if (tagged < 4) return fail("only " + tagged + " armours carry the winged tag");
        ServerPlayer p = SelfTests.standIn(server.overworld(), "wing_tester", 0.5, 200, 0.5);
        var fly = p.getAttribute(NeoForgeMod.CREATIVE_FLIGHT);
        if (fly == null) return fail("a player has no flight attribute");
        try {
            ItemStack chest = WingFlight.sample();
            p.setItemSlot(EquipmentSlot.CHEST, chest);
            WingFlight.tick(p);
            if (fly.getValue() <= 0.0 || p.getAbilities().mayfly) return fail("the wings give no flight, or touched the player's own");
            float slow = p.getAbilities().getFlyingSpeed();
            chest.set(WingFlight.LEVEL.get(), WingRules.MAX_LEVEL);
            WingFlight.tick(p);
            if (!(slow < p.getAbilities().getFlyingSpeed()) || p.getAbilities().getFlyingSpeed() >= 0.05f) return fail("speed " + slow + " became " + p.getAbilities().getFlyingSpeed());
            chest.set(WingFlight.LEVEL.get(), 0);
            p.getAbilities().flying = true;
            p.setOnGround(false);
            for (int i = 0; i <= WingRules.seconds(0) * 4; i++) {
                if (fly.getValue() > 0.0) p.getAbilities().flying = true;
                WingFlight.tick(p);
            }
            if (fly.getValue() > 0.0 || p.getAbilities().flying) return fail("the wings never tired");
            WingFlight.forget(p);
            p.getAbilities().mayfly = true;
            WingFlight.tick(p);
            if (fly.hasModifier(WingFlight.WINGS)) return fail("the wings did not step aside for another flight");
            p.getAbilities().mayfly = false;
            WingFlight.tick(p);
            p.setItemSlot(EquipmentSlot.CHEST, ItemStack.EMPTY);
            WingFlight.tick(p);
            if (fly.getValue() > 0.0 || p.getAbilities().getFlyingSpeed() != 0.05f) return fail("flight or speed stayed after the armour came off");
            return SelfTests.Result.ok(tagged + " winged armours fly, tire, step aside and leave nothing behind");
        } finally {
            p.setItemSlot(EquipmentSlot.CHEST, ItemStack.EMPTY);
            p.getAbilities().mayfly = false;
            WingFlight.forget(p);
            WingFlight.tick(p);
        }
    }
}
