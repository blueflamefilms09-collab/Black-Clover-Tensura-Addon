package com.newuniverse.nusmp.souls;

import com.newuniverse.nusmp.souls.SoulsBrain.Act;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/** Turns what another player could SEE into the brain's words. No inventory, cooldown or key state is read: that would be cheating. */
public final class SoulsSenses {
    private SoulsSenses() {}

    /** Register once: "this entity is chanting / holding a spell". Hook up the grimoire chant and Tensura's held skills here. */
    public static final List<Predicate<LivingEntity>> CASTING = new CopyOnWriteArrayList<>();
    /** Blocks per tick: faster than sprinting (0.28) and sprint-jumping (about 0.36). A fighter with a speed skill reads as dodging all the time, so compare with the target's own speed attribute. */
    private static final double DODGE_SPEED = .42;

    public static Act act(LivingEntity t) {
        for (Predicate<LivingEntity> p : CASTING) if (p.test(t)) return Act.CAST;
        if (t.isBlocking()) return Act.GUARD;
        if (t.isUsingItem()) return switch (t.getUseItem().getUseAnimation()) {
            case EAT, DRINK -> Act.HEAL;
            case BOW, CROSSBOW, SPEAR -> Act.WIND_UP;
            default -> Act.NONE;
        };
        Vec3 m = t.getKnownMovement();
        double limit = DODGE_SPEED * Math.max(1, t.getSpeed() / .13);                          // .13 = a sprinting player's speed attribute
        if (m.x * m.x + m.z * m.z > limit * limit && !t.isFallFlying() && !t.isPassenger()) return Act.DODGE;
        if (t.swinging && t.swingTime <= 3) return Act.STRIKE;
        return t instanceof Player p && p.getAttackStrengthScale(0) < .35F ? Act.RECOVER : Act.NONE;
    }

    public static boolean faces(LivingEntity who, LivingEntity at) {
        Vec3 d = at.position().subtract(who.position()).multiply(1, 0, 1), l = who.getViewVector(1).multiply(1, 0, 1);
        return d.lengthSqr() < .01 || l.lengthSqr() < .0001 || d.normalize().dot(l.normalize()) > .5;
    }

    /** Free, walkable blocks in a direction, 0 to 4: a fighter neither backs into a wall nor rolls off a cliff. */
    public static int room(Mob mob, Vec3 dir) {
        Vec3 d = dir.multiply(1, 0, 1);
        if (d.lengthSqr() < .0001) return 0;
        d = d.normalize();
        for (int i = 1; i <= 4; i++) {
            BlockPos p = BlockPos.containing(mob.getX() + d.x * i, mob.getY() + .2, mob.getZ() + d.z * i);
            if (!mob.level().isLoaded(p) || solid(mob, p) || solid(mob, p.above())) return i - 1;
            if (!mob.isNoGravity() && !solid(mob, p.below()) && !solid(mob, p.below(2)) && !solid(mob, p.below(3))) return i - 1;
        }
        return 4;
    }
    private static boolean solid(Mob m, BlockPos p) { return !m.level().getBlockState(p).getCollisionShape(m.level(), p).isEmpty(); }
}
