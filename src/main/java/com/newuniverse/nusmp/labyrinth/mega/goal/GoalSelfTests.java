package com.newuniverse.nusmp.labyrinth.mega.goal;

import com.newuniverse.nusmp.labyrinth.mega.MegaData;
import com.newuniverse.nusmp.labyrinth.mega.Room;
import com.newuniverse.nusmp.labyrinth.mega.Sector;
import com.newuniverse.nusmp.labyrinth.mega.SelfTests;
import com.newuniverse.nusmp.labyrinth.mega.enc.DepthConfig;
import com.newuniverse.nusmp.labyrinth.mega.enc.FloorElite;
import com.newuniverse.nusmp.labyrinth.mega.lockdown.GuaranteedSquads;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Zombie;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.common.damagesource.DamageContainer;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

import java.util.List;

/** Why: the no-skipping rules (7.34.0) in the running game: a real generated floor is sealed, wears out, is earned and restarts; an elite takes and deals what it should; a flyer is put down and gets flight back. */
final class GoalSelfTests {
    private GoalSelfTests() {}

    static void register() {
        SelfTests.register("mega.goal", GoalSelfTests::goal);
        SelfTests.register("mega.flight", GoalSelfTests::flight);
        SelfTests.register("mega.answers", GoalSelfTests::answers);
    }

    private static SelfTests.Result fail(String d) { return SelfTests.Result.fail(d); }

    private static SelfTests.Result goal(MinecraftServer server) {
        ServerLevel level = SelfTests.mega(server);
        if (level == null) return fail("no mega dimension");
        Zombie z = EntityType.ZOMBIE.create(level);
        if (z == null || FloorElite.promote(List.of(z), 7) != z) return fail("a zombie could not be made an elite");
        ServerPlayer p = SelfTests.standIn(level, "goal_tester", 0.5, 80.0, 0.5);
        LivingIncomingDamageEvent in = new LivingIncomingDamageEvent(z, new DamageContainer(level.damageSources().magic(), 10f)), out = new LivingIncomingDamageEvent(p, new DamageContainer(level.damageSources().mobAttack(z), 10f));
        FloorElite.onIncoming(in);
        FloorElite.onIncoming(out);
        if (Math.abs(in.getAmount() - 10.0 / DepthConfig.get(DepthConfig.ELITE_HEALTH)) > 0.01 || Math.abs(out.getAmount() - 10.0 * DepthConfig.get(DepthConfig.ELITE_DAMAGE)) > 0.01) {
            return fail("a hit of 10 on an elite became " + in.getAmount() + " and its own became " + out.getAmount());
        }
        Sector s = null;
        for (Sector x : MegaData.get(server).sectors()) {
            if (DungeonGoals.sealed(level, x) && GoalData.get(server).of(x.id).seconds == 0) {
                s = x;
                break;
            }
        }
        if (s == null) return SelfTests.Result.ok("elite numbers hold; no finished floor with sealed stairs to try the goal on");
        int limit = DepthConfig.get(DepthConfig.STAIRS_MINUTES) * 60;
        List<StairsGoal.Kind> plan = DungeonGoals.plan(level, s);
        List<Room> squads = GuaranteedSquads.rooms(s);
        for (Room r : squads) if (r.kind.isSafe()) return fail("room " + r.id + " of floor " + s.firstFloor() + " is safe but holds a squad");
        if (!plan.equals(DungeonGoals.plan(level, s))) return fail("the goals of a floor change from one look to the next");
        if (!DungeonGoals.mayPass(level, p, s)) return fail("a stand-in is stopped at the stairs, which would break stairs.travel");
        try {
            if (DungeonGoals.keyPlaces(s).size() > 1) {
                var first = DungeonGoals.keyAt(level, s);
                DungeonGoals.moveKey(level, s);
                if (first.equals(DungeonGoals.keyAt(level, s))) return fail("the floor key did not move");
            }
            GoalData.Floor f = GoalData.get(server).of(s.id);
            f.seconds = limit - 1;
            DungeonGoals.second(level, s, List.of(p));
            if (f.seal != StairsGoal.Seal.TIME || DungeonGoals.sealed(level, s)) return fail("the seal did not wear out after " + limit + " s (" + f.seal + ")");
            DungeonGoals.restart(level, s);
            if (!DungeonGoals.sealed(level, s)) return fail("a restarted floor is not sealed again");
            DungeonGoals.finish(level, s);
            DungeonGoals.second(level, s, List.of(p));
            if (GoalData.get(server).of(s.id).seal != StairsGoal.Seal.EARNED) return fail("a floor with every goal done is not earned");
        } finally {
            DungeonGoals.restart(level, s);
        }
        return SelfTests.Result.ok("elite numbers hold; floor " + s.firstFloor() + " asks " + plan + ", " + squads.size() + " squad rooms, key at " + DungeonGoals.keyPlaces(s) + "; it seals, wears out, is earned and restarts");
    }

    /** The answer of a plate puzzle is hidden on other stones of the floor, the plates still find their own stone, and the stones go away again. */
    private static SelfTests.Result answers(MinecraftServer server) {
        ServerLevel level = SelfTests.mega(server);
        if (level == null) return fail("no mega dimension");
        for (Sector s : MegaData.get(server).sectors()) {
            if (!s.isFloor() || DungeonGoals.keyPlaces(s).isEmpty()) continue;
            var at = DungeonGoals.keyPlaces(s).get(0);
            var was = level.getBlockState(at);
            if (!was.isAir()) continue;
            try {
                com.newuniverse.nusmp.dungeon.DungeonGuard.internal(() -> level.setBlock(at, com.newuniverse.nusmp.labyrinth.trap.TrapRegistry.RIDDLE_STONE.get().defaultBlockState(), 3));
                var stones = com.newuniverse.nusmp.labyrinth.trap.HiddenAnswers.near(level, at);
                if (stones == null) return fail("the puzzle stone was not found");
                if (stones.isEmpty()) return SelfTests.Result.ok("no other room on floor " + s.firstFloor() + " fits an answer stone: the stone tells it itself");
                if (!stones.equals(com.newuniverse.nusmp.labyrinth.trap.HiddenAnswers.near(level, at))) return fail("a second look moved the answers");
                for (var b : stones) if (s.roomAt(b) == s.roomAt(at)) return fail("an answer stands in the puzzle's own room");
                com.newuniverse.nusmp.labyrinth.trap.HiddenAnswers.clear(level, at);
                for (var b : stones) if (!level.getBlockState(b).isAir()) return fail("an answer stone was left behind at " + b);
                return SelfTests.Result.ok(stones.size() + " answer stones in other rooms of floor " + s.firstFloor() + ", gone when solved");
            } finally {
                com.newuniverse.nusmp.dungeon.DungeonGuard.internal(() -> level.setBlock(at, was, 3));
            }
        }
        return SelfTests.Result.ok("skipped: no floor stands to try it on");
    }

    private static SelfTests.Result flight(MinecraftServer server) {
        ServerLevel level = SelfTests.mega(server);
        if (level == null) return fail("no mega dimension");
        ServerPlayer p = SelfTests.standIn(level, "flight_tester", 0.5, 200.0, 0.5);
        var ab = p.getAbilities();
        var fly = p.getAttribute(NeoForgeMod.CREATIVE_FLIGHT);
        try {
            ab.mayfly = true;
            ab.flying = true;
            DungeonFlight.hold(p, 1000L);
            if (ab.mayfly || ab.flying) return fail("a flyer still flies");
            if (fly == null || !fly.hasModifier(DungeonFlight.NO_FLY)) return fail("the flight attribute is not held at zero");
            DungeonFlight.release(p, 1100L);
            if (!ab.mayfly || fly.hasModifier(DungeonFlight.NO_FLY)) return fail("flight did not come back after a short stay");
            DungeonFlight.hold(p, 2000L);
            DungeonFlight.release(p, 9000L);
            if (ab.mayfly) return fail("a flight whose source ended in the dungeon came back for good");
            return SelfTests.Result.ok("a flyer is put down, flight comes back on leaving, a dead source's flight does not");
        } finally {
            DungeonFlight.release(p, 1_000_000L);
            ab.mayfly = false;
            ab.flying = false;
            p.removeAllEffects();
        }
    }
}
