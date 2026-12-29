package com.newuniverse.nusmp.book;

import com.newuniverse.nusmp.arc.arena.ArcArena;
import com.newuniverse.nusmp.labyrinth.mega.SelfTests;
import com.newuniverse.nusmp.labyrinth.mega.SelfTests.Result;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;

/** Server smoke tests {@code works.cotton}: each calls what the switch calls, whatever the switch says. */
final class MagicWorkSelfTests {
    private MagicWorkSelfTests() {}

    static void register() {
        SelfTests.register("works.cotton", s -> with(s, MagicWorkSelfTests::cotton));
    }

    private interface Test { Result run(ServerLevel level, ServerPlayer p, Mob foe); }

    private static Result with(MinecraftServer server, Test test) {
        ServerLevel level = server.getLevel(ArcArena.DIMENSION);
        if (level == null) return Result.fail("no arena dimension");
        Vec3 at = new Vec3(3000.5, 100, 3000.5);                  // nothing stands there
        ServerPlayer p = SelfTests.standIn(level, "magic_works", at.x, at.y, at.z);
        Mob foe = EntityType.ZOMBIE.create(level);
        if (foe == null) return Result.fail("no zombie");
        foe.moveTo(at.x, at.y, at.z + 5);
        level.addFreshEntity(foe);
        try { return test.run(level, p, foe); } finally { foe.discard(); }
    }

    private static Result cotton(ServerLevel level, ServerPlayer p, Mob foe) {
        if (CottonWork.sleep(foe, 60, false) <= 0 || !CottonWork.asleep(foe)) return Result.fail("it does not fall asleep");
        if (CottonWork.sleep(foe, 60, false) != 0) return Result.fail("it is put to sleep again at once");
        foe.hurt(level.damageSources().generic(), 1f);
        if (CottonWork.asleep(foe)) return Result.fail("a hit does not wake it");
        if (!CottonWork.stick(foe) || CottonWork.stick(foe)) return Result.fail("wool must hold once, then rest");
        boolean[] ate = {false};
        CottonWork.serve(level, p.position().add(3, 0, 0), java.util.List.of(p), f -> ate[0] = f == p);
        var sheep = level.getEntitiesOfClass(com.newuniverse.nusmp.entity.CottonSheepEntity.class, p.getBoundingBox().inflate(6));
        if (sheep.size() != 1) return Result.fail(sheep.size() + " sheep carry one plate");
        for (int i = 0; i < 30 && !ate[0]; i++) sheep.get(0).tick();
        sheep.get(0).discard();
        return ate[0] ? Result.ok("asleep, awake after a hit, held once, served") : Result.fail("the plate never arrived");
    }
}
