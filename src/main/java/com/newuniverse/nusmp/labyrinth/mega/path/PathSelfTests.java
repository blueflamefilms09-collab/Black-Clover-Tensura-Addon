package com.newuniverse.nusmp.labyrinth.mega.path;

import com.newuniverse.nusmp.labyrinth.mega.MegaData;
import com.newuniverse.nusmp.labyrinth.mega.Sector;
import com.newuniverse.nusmp.labyrinth.mega.SelfTests;
import com.newuniverse.nusmp.labyrinth.mega.enc.DepthConfig;
import com.newuniverse.nusmp.labyrinth.mega.gen.SectorGenerator;
import com.newuniverse.nusmp.labyrinth.mega.path.PathRules.Curse;
import com.newuniverse.nusmp.labyrinth.mega.path.PathRules.Path;
import com.newuniverse.nusmp.labyrinth.mega.path.PathRules.State;
import io.github.manasmods.tensura.registry.attribute.TensuraAttributes;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

/** Why: the paths on a real floor of the running game: a stand-in takes each one, and its penalties, its saved state and the way they end are read back. */
public final class PathSelfTests {
    private PathSelfTests() {}

    public static void register() { SelfTests.register("mega.paths", PathSelfTests::paths); }

    private static SelfTests.Result fail(String d) { return SelfTests.Result.fail(d); }

    private static SelfTests.Result paths(MinecraftServer server) {
        ServerLevel level = SelfTests.mega(server);
        if (level == null) return fail("no mega dimension");
        for (Sector s : MegaData.get(server).sectors()) {
            BlockPos at = s.isFloor() && SectorGenerator.playable(s) && !s.isBossFloor() ? SectorGenerator.padOf(s) : null;
            if (at == null) continue;
            int floor = s.firstFloor();
            ServerPlayer p = SelfTests.standIn(level, "path_tester", at.getX() + 0.5, at.getY(), at.getZ() + 0.5);
            try {
                DungeonPaths.save(p, State.NONE);
                if (DungeonPaths.on(p, floor) != Path.SAFE || DungeonPaths.healed(p, 4f) != 4f) return fail("a player without a path has a penalty");
                DungeonPaths.take(p, Path.HARD, null, floor);
                var luck = p.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.LUCK);
                double lucky = luck == null ? 0 : luck.getValue();
                if (luck != null && lucky < Path.HARD.luck()) return fail("a hard path gives " + lucky + " luck");
                float weak = (float) (4.0 * (1.0 - DepthConfig.get(DepthConfig.PATH_WEAK_HEALING)));
                if (DungeonPaths.on(p, floor) != Path.HARD || Math.abs(DungeonPaths.healed(p, 4f) - weak) > 0.001f) return fail("a hard path heals 4 as " + DungeonPaths.healed(p, 4f));
                DungeonPaths.save(p, State.NONE);
                if (luck != null && luck.getValue() != lucky - Path.HARD.luck()) return fail("the luck of a path stayed after it was cleared");
                DungeonPaths.take(p, Path.CURSED, Curse.WOUNDS, floor);
                if (DungeonPaths.healed(p, 1f) != 0f || DungeonPaths.healed(p, 4f) != 4f) return fail("open wounds heal " + DungeonPaths.healed(p, 1f) + " of 1 and " + DungeonPaths.healed(p, 4f) + " of 4");
                var regen = p.getAttribute(TensuraAttributes.MAGICULE_REGENERATION_MULTIPLIER);
                int before = regen == null ? 0 : regen.getModifiers().size();
                DungeonPaths.take(p, Path.CURSED, Curse.DRAINED, floor);
                if (regen != null && regen.getModifiers().size() != before + 1) return fail("the drained curse put no modifier on");
                DungeonPaths.save(p, State.NONE);
                if (regen != null && regen.getModifiers().size() != before) return fail("the drained curse stayed after it was cleared");
                return SelfTests.Result.ok("safe, hard and cursed hold on floor " + floor);
            } finally {
                DungeonPaths.save(p, State.NONE);
            }
        }
        return SelfTests.Result.ok("no finished floor to walk a path on");
    }
}
