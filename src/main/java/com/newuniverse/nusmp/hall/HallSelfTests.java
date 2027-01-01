package com.newuniverse.nusmp.hall;

import com.newuniverse.nusmp.labyrinth.mega.SelfTests;
import com.newuniverse.nusmp.modeladder.LadderRules;
import com.newuniverse.nusmp.modeladder.ModeLadder;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.util.HashSet;
import java.util.List;

/** The hall on a real server (key hall.offer): three different grimoires, a test hall gives nothing, a strange answer changes nothing, and a hall is used once. The relic vault's own test is theme.hall_relic. */
final class HallSelfTests {
    private HallSelfTests() {}
    static void register() { SelfTests.register("hall.offer", HallSelfTests::offer); SelfTests.register("hall.ways", HallSelfTests::ways); }

    /** 7.67.0: the hall obeys the ladder: no step without a beaten boss, one step at a time, down again only once a day; and a path only counts on the stairs. */
    private static SelfTests.Result ways(MinecraftServer server) {
        var level = server.overworld(); var at = level.getSharedSpawnPos(); ServerPlayer p = SelfTests.standIn(level, "hall_ways", at.getX() + .5, at.getY() + 1, at.getZ() + .5);
        if (!com.newuniverse.nusmp.modeladder.ModeLadderConfig.three() || !com.newuniverse.nusmp.NUGameRules.modes(level)) return SelfTests.Result.ok("the difficulties are off");
        if (ModeLadder.fromHall(p, "extra")) return SelfTests.Result.fail("Extra opened without a beaten boss");
        ModeLadder.giveSeal(p); if (ModeLadder.fromHall(p, "hell") || ModeLadder.fromHall(p, "nonsense")) return SelfTests.Result.fail("a step was skipped");
        if (!ModeLadder.fromHall(p, "extra") || ModeLadder.state(p).step() != LadderRules.EXTRA) return SelfTests.Result.fail("Extra did not open after a boss");
        if (!ModeLadder.fromHall(p, "normal") || ModeLadder.state(p).step() != LadderRules.NORMAL) return SelfTests.Result.fail("the way back to Normal is closed");
        ModeLadder.giveSeal(p); ModeLadder.fromHall(p, "extra"); if (ModeLadder.fromHall(p, "extra")) return SelfTests.Result.fail("the difficulty they are on opened again");
        if (com.newuniverse.nusmp.labyrinth.mega.path.DungeonPaths.fromHall(p, "hard")) return SelfTests.Result.fail("a path counted away from the stairs");
        return SelfTests.Result.ok("Extra after a boss, back to Normal, no path away from the stairs");
    }

    private static SelfTests.Result offer(MinecraftServer server) {
        var level = server.overworld(); var at = level.getSharedSpawnPos(); ServerPlayer p = SelfTests.player(level, "hall_test", at.getX() + .5, at.getY() + 1, at.getZ() + .5);
        try {
            List<String> ids = HallServer.grimoires(p); if (ids.size() != 3) return SelfTests.Result.fail("not three grimoires: " + ids);
            var magics = new HashSet<Object>(); for (String id : ids) { magics.add(HallServer.magic(id)); if (HallServer.cover(id).isForbidden()) return SelfTests.Result.fail("a forbidden cover: " + ids); }
            if (magics.size() != 3 || magics.contains(null)) return SelfTests.Result.fail("the magics are not three different ones: " + ids);
            if (HallServer.pick(p, 0)) return SelfTests.Result.fail("a choice counted without an open hall");
            HallServer.openGrimoires(p, HallRules.MIREN, true); int before = p.getInventory().items.stream().mapToInt(s -> s.getCount()).sum();
            if (HallServer.pick(p, 99)) return SelfTests.Result.fail("stand 99 was given"); HallServer.forget(p.getUUID());
            HallServer.openGrimoires(p, HallRules.MIREN, true); if (!HallServer.pick(p, 1)) return SelfTests.Result.fail("a test hall refused its second stand");
            if (HallServer.pick(p, 1)) return SelfTests.Result.fail("one hall was used twice");
            if (p.getInventory().items.stream().mapToInt(s -> s.getCount()).sum() != before) return SelfTests.Result.fail("a test hall gave something");
            return SelfTests.Result.ok(String.join(", ", ids));
        } finally { HallServer.forget(p.getUUID()); }
    }
}
