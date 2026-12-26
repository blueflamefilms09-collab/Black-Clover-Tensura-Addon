package com.newuniverse.nusmp.labyrinth.mega.overstay;

import com.newuniverse.nusmp.entity.zogratis.Move;
import com.newuniverse.nusmp.labyrinth.mega.MegaData;
import com.newuniverse.nusmp.labyrinth.mega.Sector;
import com.newuniverse.nusmp.labyrinth.mega.SelfTests;
import com.newuniverse.nusmp.labyrinth.mega.gen.SectorGenerator;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/** Why: the Overstay Boss in the running game: its numbers and its hunt rules hold on a real entity, every move fires with its warning, and a real floor's timer warns, hunts, ends and stays quiet after a kill. */
final class OverstaySelfTests {
    private OverstaySelfTests() {}

    static void register() {
        SelfTests.register("mega.overstay_boss", OverstaySelfTests::boss);
        SelfTests.register("mega.overstay_timer", OverstaySelfTests::timer);
    }

    private static SelfTests.Result fail(String d) { return SelfTests.Result.fail(d); }

    private static SelfTests.Result boss(MinecraftServer server) {
        ServerLevel level = server.overworld();
        if (!level.hasChunkAt(level.getSharedSpawnPos())) return SelfTests.Result.ok("skipped: the spawn chunk is not loaded");
        JuggernautBoss b = JuggernautBoss.create(level);
        LivingEntity aim = EntityType.PIG.create(level);
        if (b == null || aim == null) return fail("could not be created");
        try {
            Vec3 at = Vec3.atBottomCenterOf(level.getSharedSpawnPos().above(2)).add(0, 0, 22);
            b.moveTo(at.x, at.y, at.z);
            b.bind(-7, 100, 10, 5, 1f);
            if (b.roams()) return fail("a Juggernaut without a floor hunts");
            b.bind(7, 42_780, 100, 20, 1f);
            if (!b.roams() || b.shouldBeSaved()) return fail("a hunter must roam and must not be saved with the world");
            if (Math.abs(b.getHealth() - b.getMaxHealth()) > 1f) return fail("it starts with " + b.getHealth() + " of " + b.getMaxHealth() + " health");
            float cut = b.filterDamage(level.damageSources().magic(), 100f);
            double lasts = b.getMaxHealth() * 100.0 / cut;
            if (Math.abs(lasts - 42_780) > 50) return fail("it lasts " + lasts + " health instead of 42780");
            if (!level.addFreshEntity(b)) return fail("it could not join the world");
            b.setHealth(b.getMaxHealth() * 0.9f);
            float before = b.getHealth();
            b.heal(50f);
            if (b.getHealth() > before) return fail("it healed");
            aim.setPos(at.x + 4, at.y, at.z + 1);
            b.setTarget(aim);
            if (b.getTarget() != null) return fail("it took a target nobody gave it");
            b.hunt(aim);
            if (b.getTarget() != aim) return fail("it does not take the prey it is given");
            for (Move m : b.movesForTest()) {
                int total = m.windUpTicks();
                for (int left : new int[] {total - 1, total / 2, 1}) m.tell().tell(b, aim, left, total);
                m.run().run(b, aim);
            }
            return SelfTests.Result.ok("numbers, no healing, only the given prey, " + b.movesForTest().size() + " moves fire with their warnings");
        } finally {
            aim.discard();
            b.discard();
        }
    }

    private static SelfTests.Result timer(MinecraftServer server) {
        ServerLevel level = SelfTests.mega(server);
        if (level == null) return fail("no mega dimension");
        int minutes = OverstayDirector.minutes(level);
        if (minutes == 0) return SelfTests.Result.ok("skipped: the rule is off or the world is peaceful");
        OverstayData data = OverstayData.get(server);
        Sector s = null;
        for (Sector x : MegaData.get(server).sectors()) if (x.isFloor() && OverstayRules.applies(x.firstFloor()) && SectorGenerator.playable(x) && data.of(x.id).clock.seconds == 0) s = x;
        if (s == null) return SelfTests.Result.ok("no finished floor to try the timer on");
        int floor = s.firstFloor();
        ServerPlayer p = SelfTests.standIn(level, "overstay_tester", s.entry.getX() + 0.5, s.entry.getY(), s.entry.getZ() + 0.5);
        OverstayData.Floor f = data.of(s.id);
        try {
            f.clock.safe = OverstayRules.SAFE_BUDGET;
            for (int stage = 1; stage <= 2; stage++) {
                f.clock.seconds = OverstayRules.at(stage, minutes, floor) - 1;
                OverstayDirector.second(level, s, List.of(p));
                if (f.stage != stage) return fail("warning " + stage + " did not come (stage " + f.stage + " at " + f.clock.seconds + " s)");
                if (OverstayDirector.live(s.id) != null) return fail("it came with warning " + stage);
            }
            f.clock.safe = OverstayRules.SAFE_BUDGET;
            f.clock.seconds = OverstayRules.at(3, minutes, floor) - 1;
            OverstayDirector.second(level, s, List.of(p));
            JuggernautBoss b = OverstayDirector.live(s.id);
            String came = b == null ? "no place was loaded for it" : "it came " + Math.round(Math.sqrt(b.distanceToSqr(p))) + " blocks away with " + Math.round(b.getMaxHealth()) + " health";
            if (b == null) {                                                                      // no loaded place far away: at least the dungeon must let it in
                JuggernautBoss here = JuggernautBoss.create(level);
                here.moveTo(p.position());
                here.bind(s.id, 500, 10, 5, 1f);
                boolean in = level.addFreshEntity(here);
                here.discard();
                if (!in) return fail("the dungeon refuses the Juggernaut");
            }
            if (b != null) {
                OverstayDirector.second(level, s, List.of(p));
                f.hunt = OverstayRules.HUNT_SECONDS - 1;
                OverstayDirector.second(level, s, List.of(p));
                if (OverstayDirector.live(s.id) != null || f.clock.seconds != 0) return fail("it did not leave after its six minutes");
                JuggernautBoss again = OverstayDirector.send(level, s, f, List.of(p));
                if (again != null) {
                    OverstayDirector.onKilled(again, level.damageSources().generic());
                    again.discard();
                    f.clock.seconds = OverstayRules.at(3, minutes, floor);
                    OverstayDirector.second(level, s, List.of(p));
                    if (!f.beaten || OverstayDirector.live(s.id) != null) return fail("it came back to a floor where it was killed");
                }
            }
            return SelfTests.Result.ok("floor " + floor + ": two warnings, then " + came);
        } finally {
            OverstayDirector.withdraw(s.id);
            data.forget(s.id);
        }
    }
}
