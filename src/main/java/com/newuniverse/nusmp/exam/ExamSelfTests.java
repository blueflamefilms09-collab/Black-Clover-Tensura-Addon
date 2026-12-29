package com.newuniverse.nusmp.exam;

import com.newuniverse.nusmp.arc.arena.ArcArena;
import com.newuniverse.nusmp.labyrinth.mega.SelfTests;
import com.newuniverse.nusmp.labyrinth.mega.SelfTests.Result;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.damagesource.DamageContainer;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

/** Server smoke tests: {@code exam.rules} (every rival has a book with open pages), {@code exam.session} (a duel: the rival casts, nobody dies, everything comes back), {@code exam.build} (the coliseum). */
final class ExamSelfTests {
    private ExamSelfTests() {}

    static void register() {
        SelfTests.register("exam.rules", ExamSelfTests::rules);
        SelfTests.register("exam.session", ExamSelfTests::session);
        SelfTests.register("exam.build", ExamSelfTests::build);
    }

    private static ServerPlayer player(ServerLevel arena, String name, Vec3 at) {
        SelfTests.ready(arena, at.x, at.z);
        return SelfTests.standIn(arena, name, at.x, at.y, at.z + 7);
    }

    private static Result rules(MinecraftServer server) {
        ServerLevel arena = server.getLevel(ArcArena.DIMENSION);
        if (arena == null) return Result.fail("no arena dimension");
        ServerPlayer p = player(arena, "exam_rules", ExamPlace.at(3, 0, 40, 0));
        StringBuilder out = new StringBuilder();
        for (ExamRules.Rival r : java.util.stream.Stream.concat(ExamRules.RIVALS.stream(), java.util.stream.Stream.of(ExamRules.YAMI)).toList()) {
            ExamRivalEntity e = ExamRivalEntity.rival(arena, r, p, 1);
            Vec3 at = ExamPlace.at(3, 0, 40, 0);
            e.moveTo(at.x, at.y, at.z);
            arena.addFreshEntity(e);
            try {
                var caster = com.newuniverse.nusmp.avatar.cast.SimulatedPlayerCaster.of(e);
                int pages = caster == null ? 0 : caster.pageEntries(e).size();
                if (pages == 0) return Result.fail(r.name() + " has no page to cast");
                e.setHealth(0);
                if (e.getHealth() < 1) return Result.fail(r.name() + " fell under one point of health");
                out.append(r.id()).append(' ').append(pages).append(", ");
            } finally { e.discard(); }
        }
        return Result.ok("pages: " + out);
    }

    private static Result session(MinecraftServer server) {
        ServerLevel arena = server.getLevel(ArcArena.DIMENSION);
        if (arena == null) return Result.fail("no arena dimension");
        Vec3 mid = ExamPlace.at(3, 0, 40, 0);
        ServerPlayer p = player(arena, "exam_session", mid);
        p.setHealth(12);
        ExamDuel d = new ExamDuel(arena, p, ExamRules.rival("luck_voltia"), 1, false, mid);
        try {
            if (d.fighting()) return Result.fail("no countdown");
            for (int i = 0; i <= ExamDuel.WAIT; i++) d.tick(p);
            if (!d.fighting()) return Result.fail("the duel did not begin");
            boolean cast = false;
            for (int i = 0; i < 40 && !cast; i++) cast = d.rival.castAt(p);
            if (!cast) return Result.fail("the rival cast no page");
            var blow = new LivingDamageEvent.Pre(p, new DamageContainer(arena.damageSources().mobAttack(d.rival), 1e6f));
            ExamGuard.onDamage(blow);
            if (blow.getNewDamage() > p.getHealth() + p.getAbsorptionAmount() - 1 + 1e-3) return Result.fail("a blow of " + blow.getNewDamage() + " would kill");
            p.setHealth(1);
            d.tick(p);
            if (d.won == null || d.won) return Result.fail("one point of health did not end the duel");
            if (p.getHealth() < 12 || !d.rival.isRemoved() || ExamDuel.of(p.getUUID()) != null) return Result.fail("the duel left something behind");
            ExamSession.Seat seat = new ExamSession.Seat(p.getUUID(), 0);
            java.util.Arrays.fill(seat.percent, 100);
            seat.hands = ExamRules.hands(seat.percent);
            ExamDirector.graded(p, seat);
            if (!ExamBook.passed(p) || ExamDirector.refusal(p) == null) return Result.fail("nine hands and not passed, or no wait");
            if (!ExamDirector.choose(p, ExamRules.BLACK_BULL) || !ExamBook.squad(p).equals("black_bull") || ExamDirector.choose(p, 0)) return Result.fail("the hand was not taken once");
            return Result.ok("cast, clamped, lost at one point, given back, nine hands, one squad");
        } finally {
            d.close(p);
            ExamBook.write(p, t -> { for (String k : java.util.List.copyOf(t.getAllKeys())) t.remove(k); });
        }
    }

    /** A second and a half of building: it moves on, keeps to its budget and puts what the plan says. */
    private static Result build(MinecraftServer server) {
        ServerLevel arena = server.getLevel(ArcArena.DIMENSION);
        if (arena == null) return Result.fail("no arena dimension");
        if (ExamPlace.states().length != ExamPlace.plan().names.size()) return Result.fail("not every block of the plan is known");
        ExamPlace.rebuild(3);
        int most = 0, all = 0;
        long worst = 0;
        for (int i = 0; i < 30; i++) {
            long t = System.nanoTime();
            int n = ExamPlace.step(arena, 3, 2000);
            worst = Math.max(worst, System.nanoTime() - t);
            most = Math.max(most, n);
            all += n;
        }
        int percent = ExamPlace.percent(3);
        ExamPlace.forget();
        return most <= 2000 && all > 0 && percent > 0 ? Result.ok(all + " blocks, " + percent + " %, at most " + most + " in a tick, slowest tick " + worst / 1_000_000 + " ms") : Result.fail(all + " blocks, at most " + most + ", " + percent + " %");
    }
}
