package com.newuniverse.nusmp.realm;

import com.newuniverse.nusmp.labyrinth.mega.SelfTests;
import com.newuniverse.nusmp.labyrinth.mega.rift.pocket.PocketDefs;
import com.newuniverse.nusmp.realm.RealmPlan.Fill;
import com.newuniverse.nusmp.realm.RealmRules.Realm;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;

import java.util.ArrayList;
import java.util.List;

/** Why (5.33.0): the server smoke test's view of the realm gates: both dimensions load, every block of both plans is a real block, the sigils and the Witch Queen's profile exist, and a place can be found without building. */
public final class RealmSelfTests {
    private RealmSelfTests() {}

    public static void register() {
        SelfTests.register("realm.dims", RealmSelfTests::dims);
        SelfTests.register("realm.plans", RealmSelfTests::plans);
        SelfTests.register("realm.origin", RealmSelfTests::origin);
        SelfTests.register("realm.village", RealmSelfTests::village);
        SelfTests.register("realm.floordrops", RealmSelfTests::floorDrops);
    }

    private static SelfTests.Result dims(MinecraftServer server) {
        List<String> bad = new ArrayList<>();
        for (Realm r : Realm.values()) {
            if (server.getLevel(RealmService.key(r)) == null) bad.add("dimension " + r.id() + " is not loaded");
            if (!BuiltInRegistries.ITEM.containsKey(ResourceLocation.fromNamespaceAndPath("anime_multiverse", r.sigil()))) bad.add("item " + r.sigil() + " is not registered");
        }
        if (PocketDefs.bossProfile("witch_queen") == null) bad.add("the Witch Queen's boss profile did not load");
        return bad.isEmpty() ? SelfTests.Result.ok("both realm dimensions, both sigils and the Witch Queen are there") : SelfTests.Result.fail(String.join(" | ", bad));
    }

    private static SelfTests.Result plans(MinecraftServer server) {
        List<String> bad = new ArrayList<>();
        for (Realm r : Realm.values()) {
            for (Fill f : RealmBuilder.plan(r).fills()) {
                if (!BuiltInRegistries.BLOCK.containsKey(ResourceLocation.parse(f.block()))) bad.add(r.id() + ": unknown block " + f.block());
            }
            if (RealmBuilder.plan(r).blocks() > RealmPlan.MAX_BLOCKS) bad.add(r.id() + ": the plan is over the block cap");
            for (Fill f : RealmGrand.of(r).fills()) if (!BuiltInRegistries.BLOCK.containsKey(ResourceLocation.parse(f.block()))) bad.add(r.id() + " grand: unknown block " + f.block());
            if (RealmGrand.of(r).blocks() > RealmGrand.MAX_BLOCKS) bad.add(r.id() + ": the grand plan is over its cap");
        }
        return bad.isEmpty() ? SelfTests.Result.ok("every block of both plans is registered and the plans are under the cap") : SelfTests.Result.fail(String.join(" | ", bad.subList(0, Math.min(6, bad.size()))));
    }

    private static SelfTests.Result village(MinecraftServer server) {
        List<String> bad = new ArrayList<>();
        for (String id : com.newuniverse.nusmp.realm.village.WitchVillage.IDS) if (com.newuniverse.nusmp.arc.ArcRoster.byId(id) == null) bad.add(id + " is not in the roster");
        if (!BuiltInRegistries.ITEM.containsKey(ResourceLocation.fromNamespaceAndPath("anime_multiverse", "magic_room_key"))) bad.add("magic_room_key is not registered");
        return bad.isEmpty() ? SelfTests.Result.ok("four village witches in the roster and the Magic Room Key registered") : SelfTests.Result.fail(String.join(" | ", bad));
    }

    private static SelfTests.Result floorDrops(MinecraftServer server) {
        List<String> bad = new ArrayList<>();
        for (var t : com.newuniverse.nusmp.labyrinth.mega.RegionTheme.values()) if (!com.newuniverse.nusmp.floordrops.FloorDropRules.TABLES.containsKey(t.name().toLowerCase(java.util.Locale.ROOT))) bad.add("no floor drops for " + t.name());
        for (var e : com.newuniverse.nusmp.floordrops.FloorDropRules.TABLES.entrySet()) {
            if (!BuiltInRegistries.ITEM.containsKey(ResourceLocation.parse(e.getValue().keepsake().item()))) bad.add(e.getKey() + ": unknown keepsake item");
            for (var d : e.getValue().drops()) if (!BuiltInRegistries.ITEM.containsKey(ResourceLocation.parse(d.item()))) bad.add(e.getKey() + ": unknown item " + d.item());
        }
        return bad.isEmpty() ? SelfTests.Result.ok("every floor type has its keepsake and drops, all real items") : SelfTests.Result.fail(String.join(" | ", bad.subList(0, Math.min(6, bad.size()))));
    }

    private static SelfTests.Result origin(MinecraftServer server) {
        List<String> bad = new ArrayList<>();
        StringBuilder found = new StringBuilder();
        for (Realm r : Realm.values()) {
            var level = server.getLevel(RealmService.key(r));
            if (level == null) { bad.add(r.id() + ": no level"); continue; }
            int[] o = RealmBuilder.findOrigin(level, r);
            found.append(r.id()).append(' ').append(o[0]).append(',').append(o[1]).append(',').append(o[2]).append("; ");
            if (o[1] < level.getMinBuildHeight() || o[1] > level.getMaxBuildHeight()) bad.add(r.id() + ": origin height " + o[1] + " is outside the world");
        }
        return bad.isEmpty() ? SelfTests.Result.ok("a place was found without loading a chunk: " + found) : SelfTests.Result.fail(String.join(" | ", bad));
    }
}
