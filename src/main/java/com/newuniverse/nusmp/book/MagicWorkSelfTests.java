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

/** Server smoke tests {@code works.cotton}, {@code works.food}, {@code works.blood}, {@code works.aim}: each calls what the switch calls, whatever the switch says. */
final class MagicWorkSelfTests {
    private MagicWorkSelfTests() {}

    static void register() {
        SelfTests.register("works.cotton", s -> with(s, MagicWorkSelfTests::cotton));
        SelfTests.register("works.food", s -> with(s, MagicWorkSelfTests::food));
        SelfTests.register("works.blood", s -> with(s, MagicWorkSelfTests::blood));
        SelfTests.register("works.aim", s -> with(s.overworld(), new Vec3(0.5, 250, 0.5), MagicWorkSelfTests::aim));      // the spawn chunks: a creature is only found where the world ticks
    }

    private static Result aim(ServerLevel level, ServerPlayer p, Mob foe) {
        p.setYRot(0); p.setYHeadRot(0); p.setXRot(5);
        if (GrimoireBook.aimAt(p, 24).distanceTo(foe.position()) > 0.01) return Result.fail("the spell does not fall on the foe");
        p.setYRot(180); p.setYHeadRot(180);
        return GrimoireBook.aimAt(p, 24).distanceTo(foe.position()) > 10 ? Result.ok("on the foe looked at, else straight ahead") : Result.fail("it falls on a foe behind the caster");
    }

    private interface Test { Result run(ServerLevel level, ServerPlayer p, Mob foe); }

    private static Result with(MinecraftServer server, Test test) {
        ServerLevel level = server.getLevel(ArcArena.DIMENSION);
        if (level == null) return Result.fail("no arena dimension");
        return with(level, new Vec3(3000.5, 100, 3000.5), test);                  // nothing stands there
    }

    private static Result with(ServerLevel level, Vec3 at, Test test) {
        ServerPlayer p = SelfTests.standIn(level, "magic_works", at.x, at.y, at.z);
        Mob foe = EntityType.ZOMBIE.create(level);
        if (foe == null) return Result.fail("no zombie");
        foe.moveTo(at.x, at.y, at.z + 5);
        level.addFreshEntity(foe);
        try { return test.run(level, p, foe); } finally { foe.discard(); }
    }

    private static Result food(ServerLevel level, ServerPlayer p, Mob foe) {
        ServerPlayer other = SelfTests.standIn(level, "magic_works_foe", p.getX() + 3, p.getY(), p.getZ());
        SpellRuntime.bolt(other, p.getEyePosition(), new Vec3(0, 0, 0.1), 0.1, 40, false, null, (b, t) -> { }, null);
        FoodWork.hungry(p);
        int n = FoodWork.eat(p, p.getEyePosition(), 3, 6, 0);
        if (n != 1 || FoodWork.stock(p) != 1) return Result.fail(n + " spells eaten, " + FoodWork.stock(p) + " to serve back");
        if (FoodWork.raw(p, "food_strike", 8) != 8 + MagicWorkRules.SERVED_BACK || FoodWork.raw(p, "food_strike", 8) != 8) return Result.fail("eaten magic is not served back once");
        if (FoodWork.ate(p, 99) != MagicWorkRules.PAID_SPELLS - 1 || FoodWork.ate(p, 1) != 0) return Result.fail("a meal pays without end");
        return Result.ok("a grimoire's spell eaten, served back once, a meal has its end");
    }

    private static Result blood(ServerLevel level, ServerPlayer p, Mob foe) {
        foe.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.WEAKNESS, 100));
        foe.setHealth(5);
        if (!BloodWork.mend(foe, MagicWorkRules.COCOON_HEAL) || foe.getHealth() <= 5 || foe.hasEffect(net.minecraft.world.effect.MobEffects.WEAKNESS)) return Result.fail("the cocoon does not mend");
        int zones = SpellRuntime.zones();
        BloodWork.puppet(p, foe, 40, o -> { });
        BloodWork.puppet(p, foe, 40, o -> { });
        if (SpellRuntime.zones() != zones + 1) return Result.fail("one caster steers more than one puppet");
        BloodWork.net(p, foe.position(), 4);
        return SpellRuntime.zones() == zones + 2 ? Result.ok("mended, one puppet, one net") : Result.fail("the net does not stand");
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
