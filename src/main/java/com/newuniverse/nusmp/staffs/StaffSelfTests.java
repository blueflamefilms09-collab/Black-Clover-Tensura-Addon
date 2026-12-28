package com.newuniverse.nusmp.staffs;

import com.newuniverse.nusmp.labyrinth.mega.SelfTests;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.phys.Vec3;

/** Why: CI smoke test (prefix staffs.moves): every effect and sound goes out on a dedicated server, and the five items and six relic acts the moves hang on exist. */
final class StaffSelfTests {
    private StaffSelfTests() {}

    static void register() { SelfTests.register("staffs.moves", StaffSelfTests::run); }

    private static SelfTests.Result run(MinecraftServer server) {
        Vec3 at = Vec3.atCenterOf(server.overworld().getSharedSpawnPos()).add(0, 2, 0);
        for (StaffFx.Kind k : StaffFx.Kind.values()) {
            StaffFx.send(server.overworld(), k, at, at.add(0, 0, 6), 1f);
            if (k.sound != null && !java.util.Arrays.asList(StaffFx.SOUNDS).contains(k.sound)) return SelfTests.Result.fail("no sound registered for " + k);
        }
        for (String id : new String[]{"wisp_staff", "cantors_cinderstaff", "emberwake_staff", "dark_master_staff", "nameless_sceptre"}) {
            if (!net.minecraft.core.registries.BuiltInRegistries.ITEM.containsKey(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("anime_multiverse", id)))
                return SelfTests.Result.fail("missing item " + id);
        }
        for (String key : new String[]{"apprentice_birch_wand/petal_spark", "hedge_wizards_oak_staff/hedge_spark", "staff_of_the_magi/retributive_strike", "staff_of_the_magi/spell_turning", "staff_of_the_magi/arcane_tempest"}) {
            String[] k = key.split("/");
            var def = com.newuniverse.nusmp.relics.Relics.byId(k[0]);
            if (def == null || def.actByKey(k[1]) == null) return SelfTests.Result.fail("missing act " + key);
        }
        var fake = net.neoforged.neoforge.common.util.FakePlayerFactory.get(server.overworld(),
                new com.mojang.authlib.GameProfile(java.util.UUID.nameUUIDFromBytes("staff_selftest".getBytes()), "staff_selftest"));
        var staff = new net.minecraft.world.item.ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("anime_multiverse", "black_sword_greed_staff")));
        fake.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, staff);
        com.newuniverse.nusmp.greed.GreedForms.secret(fake, com.newuniverse.nusmp.greed.GreedRules.Form.STAFF, 0.0);
        boolean marked = fake.getMainHandItem().has(com.newuniverse.nusmp.greed.GreedComponents.MONSTER_UNTIL.get());
        fake.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, net.minecraft.world.item.ItemStack.EMPTY);
        if (marked != StaffConfig.newMoves()) return SelfTests.Result.fail("Twilight Healing: the staff's monster mark is " + marked);
        return SelfTests.Result.ok(StaffFx.Kind.values().length + " effects sent, 5 items, 5 relic acts present");
    }
}
