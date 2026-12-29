package com.newuniverse.nusmp.exam;

import com.newuniverse.nusmp.arc.arena.ArcArena;
import com.newuniverse.nusmp.labyrinth.mega.SelfTests;
import com.newuniverse.nusmp.labyrinth.mega.SelfTests.Result;
import com.newuniverse.nusmp.multiverse.MissionBoard;
import com.newuniverse.nusmp.multiverse.MissionBoardRules;
import com.newuniverse.nusmp.multiverse.MultiverseProfile;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.damagesource.DamageContainer;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

import java.util.EnumSet;

/** Server smoke tests: {@code exam.rules} (every rival has a book with open pages), {@code exam.session} (a duel: the rival casts, nobody dies, everything comes back), {@code exam.build} (the coliseum). */
final class ExamSelfTests {
    private ExamSelfTests() {}

    static void register() {
        SelfTests.register("exam.rules", ExamSelfTests::rules);
        SelfTests.register("exam.session", ExamSelfTests::session);
        SelfTests.register("exam.tests", ExamSelfTests::tests);
        SelfTests.register("exam.empty", ExamSelfTests::empty);
        SelfTests.register("exam.gifts", ExamSelfTests::gifts);
        SelfTests.register("exam.coliseum", ExamSelfTests::coliseum);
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

    /** The four small tests with a stand-in: a ring flown, a wall hit, a mark shot, a seed fed, and nothing left behind. */
    private static Result tests(MinecraftServer server) {
        ServerLevel arena = server.getLevel(ArcArena.DIMENSION);
        if (arena == null) return Result.fail("no arena dimension");
        Vec3 mid = ExamPlace.at(3, 0, 0, 0);
        ServerPlayer p = player(arena, "exam_tests", mid);
        ExamTask.Rings rings = new ExamTask.Rings(arena, 3, mid);
        double[] r = ExamRules.flightRing(0);
        for (int i = -2; i <= 2; i++) {
            Vec3 at = ExamPlace.at(3, r[0] + r[3] * (i + 0.5) * 0.4, r[1] - 0.9, r[2] + r[4] * (i + 0.5) * 0.4);
            p.setPos(at);
            rings.tick(p);
        }
        rings.close(p);
        if (rings.a != 1) return Result.fail("flown through the first ring, " + rings.a + " counted");
        ExamTask.Wall wall = new ExamTask.Wall(arena, 3, mid, p);
        try {
            for (int hit = 0; hit < 2; hit++) {
                var blow = new LivingDamageEvent.Pre(wall.wall, new DamageContainer(arena.damageSources().playerAttack(p), 0));
                blow.setNewDamage(1000 + 400 * hit);
                ExamGuard.onDamage(blow);
                if (blow.getNewDamage() != 0) return Result.fail("the wall was hurt");
                wall.hit(1000 + 400 * hit);                                              // the stand-in sits in no exam, so the guard finds no test for it
                for (int i = 0; i < ExamRules.HIT_TICKS; i++) wall.tick(p);
            }
            if (wall.b != 5) return Result.fail("a hit of 140 percent broke " + wall.b + " rings");
        } finally { wall.close(p); }
        if (!wall.wall.isRemoved()) return Result.fail("the wall is still there");
        p.setPos(mid);                                                                       // back from the ring: a spell only waters a pot within 16 blocks
        ExamTask.Growing seed = new ExamTask.Growing(arena, 3, mid, p);
        try {
            if (arena.getBlockState(seed.pot).isAir()) return Result.fail("no pot");
            seed.use();
            for (int i = 0; i < 1000 && !seed.done; i++) { if (seed.b == 1) seed.spell(p); seed.tick(p); }
        } finally { seed.close(p); }
        return seed.a == ExamRules.STEPS && arena.getBlockState(seed.pot).isAir() ? Result.ok("ring, wall and seed work and leave nothing behind") : Result.fail("the seed reached step " + seed.a);
    }

    /** The empty road: no sprout, one answer, a contract that starts higher and dearer spells; cleared, a normal player again. */
    private static Result empty(MinecraftServer server) {
        ServerLevel arena = server.getLevel(ArcArena.DIMENSION);
        if (arena == null) return Result.fail("no arena dimension");
        Vec3 mid = ExamPlace.at(3, 0, 0, 0);
        ServerPlayer p = player(arena, "exam_empty", mid);
        ExamTask.Growing seed = new ExamTask.Growing(arena, 3, mid, p);
        try {
            double cost = com.newuniverse.nusmp.mana.Heritage.socialCost(p);
            EmptyRoad.set(p, EmptyRoad.DRY);
            seed.dry = EmptyRoad.dry(p, false);
            seed.use();
            for (int i = 0; i < 300; i++) { if (seed.b == 1) seed.spell(p); seed.tick(p); }
            if (!seed.dry || seed.a != 0 || seed.percent() != 0) return Result.fail("the seed moved for the empty road");
            if (EmptyRoad.gain(p) != 1) return Result.fail("the road was taken without an answer");
            if (!EmptyRoad.answer(p, true) || EmptyRoad.answer(p, false)) return Result.fail("not exactly one answer");
            var c = new com.newuniverse.nusmp.devil.DevilContract();
            c.devil = "any";
            EmptyRoad.signed(p, c, "any");
            if (com.newuniverse.nusmp.devil.mastery.Mastery.on() && c.mastery < EmptyRoad.START) return Result.fail("the contract starts at " + c.mastery);
            if (com.newuniverse.nusmp.mana.Heritage.socialCost(p) <= cost) return Result.fail("own spells cost the same");
            EmptyRoad.set(p, "");
            return EmptyRoad.taken(p) || EmptyRoad.dry(p, false) ? Result.fail("not cleared") : Result.ok("no sprout, one answer, contract at " + c.mastery + " percent");
        } finally {
            seed.close(p);
            EmptyRoad.set(p, "");
        }
    }

    /** The squads' gifts on a real mission: a kill that counts twice, half as much time again, a star for a quick one, cheaper prices; without a squad nothing changes. */
    private static Result gifts(MinecraftServer server) {
        ServerPlayer p = SelfTests.standIn(server.overworld(), "exam_gifts", 0, 100, 0);
        try {
            long plain = mission(p, "");
            if (SquadGifts.kills(p, null, 4) != 1) return Result.fail("a gift without a squad");
            if (mission(p, "blue_rose_maidens") * 2 != plain * 3) return Result.fail("the Blue Roses' time");
            mission(p, "black_bull");
            p.setHealth(1);
            MissionBoard.credit(p, EnumSet.allOf(MissionBoardRules.Kind.class));
            if (MultiverseProfile.section(p, "Board").getInt("Have") != 2) return Result.fail("the bull's kill counted " + MultiverseProfile.section(p, "Board").getInt("Have"));
            mission(p, "golden_dawn");
            for (int i = 0; i < 500 && MultiverseProfile.section(p, "Board").contains("Kind"); i++) MissionBoard.credit(p, EnumSet.allOf(MissionBoardRules.Kind.class));
            if (MultiverseProfile.section(p, "Board").getInt("Done") != 1 || SquadGifts.stars(p, 50, 100) != 1 || SquadGifts.stars(p, 51, 100) != 0) return Result.fail("the Golden Dawn's star");
            squad(p, "purple_orca");
            if (SquadGifts.discount(p) != 0) return Result.fail("cheaper without a mission");
            SquadGifts.missionDone(p);
            if (SquadGifts.discount(p) <= 0) return Result.fail("no cheaper prices after a mission");
            squad(p, "crimson_lion_kings");
            SquadGifts.missionDone(p);
            return SquadGifts.mastery(p) > 0 && SquadGifts.discount(p) == 0 ? Result.ok("bull, rose, dawn, orca and lion give their gift") : Result.fail("the lions' mastery, or the orca's gift stayed");
        } finally {
            MultiverseProfile.putSection(p, "Board", null);
            ExamBook.write(p, t -> { for (String k : java.util.List.copyOf(t.getAllKeys())) t.remove(k); });
        }
    }

    private static void squad(ServerPlayer p, String squad) { ExamBook.write(p, t -> t.putString("squad", squad)); }

    /** A fresh mission for a member of this squad; its time in ticks. */
    private static long mission(ServerPlayer p, String squad) {
        squad(p, squad);
        MultiverseProfile.putSection(p, "Board", null);
        MissionBoard.take(p, 1);
        var t = MultiverseProfile.section(p, "Board");
        return t.getLong("Until") - t.getLong("From");
    }

    /** The coliseum of the world: the game knows it, and a chunk of it is written as the plan says. */
    private static Result coliseum(MinecraftServer server) {
        ServerLevel arena = server.getLevel(ArcArena.DIMENSION);
        if (arena == null) return Result.fail("no arena dimension");
        if (server.registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.STRUCTURE).getTag(ColiseumSite.TAG).map(t -> t.size()).orElse(0) != 1) return Result.fail("the structure is not known");
        var a = ExamPlace.anchor(3);
        SelfTests.ready(arena, a.getX(), a.getZ());
        long t = System.nanoTime();
        com.newuniverse.nusmp.dungeon.DungeonGuard.internal(() -> com.newuniverse.nusmp.wizard.tower.TowerBuilder.build(arena, ExamPlace.plan(), ExamPlace.states(), ExamRules.HELD, a, a.getX(), a.getZ(), a.getX() + 15, a.getZ() + 15, 2));
        boolean floor = arena.getBlockState(a.above(ExamRules.FLOOR - 1)) == ExamPlace.states()[ExamPlace.plan().id(0, ExamRules.FLOOR - 1, 0)], free = arena.getBlockState(a.above(ExamRules.FLOOR)).isAir();
        return floor && free ? Result.ok("one chunk in " + (System.nanoTime() - t) / 1_000_000 + " ms") : Result.fail("sand " + floor + ", free " + free);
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
