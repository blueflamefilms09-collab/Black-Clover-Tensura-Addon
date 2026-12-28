package com.newuniverse.nusmp.labyrinth.mega.entrance;

import com.newuniverse.nusmp.labyrinth.Labyrinth;
import com.newuniverse.nusmp.labyrinth.LabyrinthConfig;
import com.newuniverse.nusmp.labyrinth.gate.GateHeartBlock;
import com.newuniverse.nusmp.labyrinth.gate.GateRegistry;
import com.newuniverse.nusmp.labyrinth.gen.LabyrinthLocate;
import com.newuniverse.nusmp.labyrinth.mega.SelfTests;
import com.newuniverse.nusmp.labyrinth.mega.SelfTests.Result;
import com.newuniverse.nusmp.multiverse.WorldSites;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** 7.73.0: the server smoke test {@code entrance.stands}: a new world has the new entrance, its gate really lies at its foot, nobody can take it away, and who went in comes back beside it. */
public final class EntranceSelfTests {
    private EntranceSelfTests() {}

    public static void register() { SelfTests.register("entrance.stands", EntranceSelfTests::stands); }

    private static Result stands(MinecraftServer server) {
        if (!LabyrinthConfig.get(LabyrinthConfig.NEW_ENTRANCE)) return Result.ok("skipped: newEntrance is off");
        ServerLevel level = server.overworld();
        BlockPos found = level.findNearestMapStructure(Labyrinth.GATE_TAG, level.getSharedSpawnPos(), LabyrinthLocate.LOCATE_RADIUS_CHUNKS, false);
        var start = found == null ? null : LabyrinthLocate.startAt(level, Labyrinth.GATE_TAG, found);
        if (start == null) return Result.fail("no way into the dungeon in this world");
        if (!(start.getPieces().get(0) instanceof EntranceStructure.Piece piece)) return Result.fail("the old ruin stands here (right for land from before 7.73.0, wrong for a new world)");
        BlockPos a = piece.anchor(), heart = a.offset(0, EntrancePlan.FLOOR, 0), back = a.offset(EntrancePlan.BACK[0], EntrancePlan.BACK[1], EntrancePlan.BACK[2]);
        for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) level.getChunk((a.getX() >> 4) + x, (a.getZ() >> 4) + z);
        WorldSites.flush(server);
        if (!level.getBlockState(heart).is(GateRegistry.GATE_HEART.get()) || !(level.getBlockEntity(heart) instanceof GateHeartBlock.Heart)) return Result.fail("no gate at its foot, but " + level.getBlockState(heart));
        int gates = 0;
        for (int x = -7; x <= 7; x++) for (int z = -7; z <= 7; z++) if (level.getBlockState(heart.offset(x, 0, z)).is(GateRegistry.LABYRINTH_GATE.get())) gates++;
        if (gates != 144) return Result.fail(gates + " gate blocks around the middle, 144 wanted");
        for (int y = 0; y < 2; y++) if (!level.getBlockState(back.above(y)).isAir()) return Result.fail("no room to come home to: " + level.getBlockState(back.above(y)));
        if (!LabyrinthLocate.nearestGate(level, a).equals(EntranceSite.door(a))) return Result.fail("the way there leads to " + LabyrinthLocate.nearestGate(level, a) + ", not to " + EntranceSite.door(a));
        if (LabyrinthConfig.get(LabyrinthConfig.GATEWAY_UNBREAKABLE) && (level.setBlock(heart, Blocks.STONE.defaultBlockState(), 3) || !level.getBlockState(heart).is(GateRegistry.GATE_HEART.get()))) return Result.fail("the gate can be taken away");
        var p = SelfTests.standIn(level, "entrance", heart.getX() + 3.5, heart.getY(), heart.getZ() + 0.5);
        Vec3 home = EntranceSite.wayBack(p);
        if (!BlockPos.containing(home).equals(back)) return Result.fail("who goes in here comes back to " + home + ", not to " + back);
        p.setPos(a.getX() + 25.5, a.getY(), a.getZ() + 0.5);
        return EntranceSite.wayBack(p).equals(p.position()) ? Result.ok("the entrance stands at " + a.toShortString()) : Result.fail("somebody on the plaza would come back in the shaft");
    }
}
