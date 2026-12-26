package com.newuniverse.nusmp.hall;

import com.newuniverse.nusmp.labyrinth.mega.SelfTests;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.util.HashSet;
import java.util.List;

/** The hall on a real server (key hall.offer): three different grimoires, a test hall gives nothing, a strange answer changes nothing, and a hall is used once. The relic vault's own test is theme.hall_relic. */
final class HallSelfTests {
    private HallSelfTests() {}
    static void register() { SelfTests.register("hall.offer", HallSelfTests::offer); }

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
