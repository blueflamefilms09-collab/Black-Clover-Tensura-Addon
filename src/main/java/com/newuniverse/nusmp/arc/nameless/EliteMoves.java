package com.newuniverse.nusmp.arc.nameless;

import com.newuniverse.nusmp.entity.zogratis.Move;
import com.newuniverse.nusmp.entity.zogratis.ZogratisBoss;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * Why: the two telegraphed moves of a floor elite, built from its {@link EliteMath.Spec}: each shows WHERE first (a lane, a cone or a ring), fixes the place for the last
 * {@link FloorElite#FREEZE} ticks, and then hits whoever still stands there. Worst case per use: 1 foe query (12 victims at most), 1 dash.
 */
public final class EliteMoves {
    private EliteMoves() {}

    private static FloorElite k(ZogratisBoss b) { return (FloorElite) b; }

    private static Vec3 flat(Vec3 v) {
        Vec3 f = new Vec3(v.x, 0, v.z);
        return f.lengthSqr() < 1e-6 ? new Vec3(0, 0, 1) : f.normalize();
    }

    private static Vec3 rot(Vec3 v, double rad) {
        double c = Math.cos(rad), s = Math.sin(rad);
        return new Vec3(v.x * c - v.z * s, 0, v.x * s + v.z * c);
    }

    public static List<Move> build(EliteMath.Spec spec) {
        List<Move> out = new ArrayList<>();
        for (EliteMath.Attack a : List.of(spec.first(), spec.second())) {
            out.add(Move.builder(a.id(), a.name()).minPower(0).windUp(a.wind()).cooldown(a.cooldown()).range(rangeMin(a), rangeMax(a)).weight(5).recovery(30)
                    .tell((b, t, left, total) -> tell(k(b), a, t, left)).run((b, t) -> run(k(b), a, t)));
        }
        return out;
    }

    private static int rangeMin(EliteMath.Attack a) { return a.kind() == EliteMath.Kind.LANE || a.kind() == EliteMath.Kind.POUNCE ? 3 : 0; }

    private static int rangeMax(EliteMath.Attack a) {
        return switch (a.kind()) {
            case LANE -> (int) a.reach() + 8;
            case POUNCE -> 16;
            case CONE -> (int) a.reach() + 2;
            case RING -> (int) a.reach() + 3;
        };
    }

    private static void tell(FloorElite b, EliteMath.Attack a, LivingEntity t, int left) {
        if (!(b.level() instanceof ServerLevel sl)) return;
        Vec3 aim = b.aim(t, left), from = b.position(), dir = flat(aim.subtract(from));
        int pts = left <= FloorElite.FREEZE ? 14 : 7;
        switch (a.kind()) {
            case LANE -> NamelessFx.line(sl, NamelessFx.HELL, from.add(0, 0.2, 0), from.add(dir.scale(a.reach())).add(0, 0.2, 0), pts);
            case CONE -> { for (int s = -1; s <= 1; s += 2) NamelessFx.line(sl, NamelessFx.HELL, from.add(0, 0.2, 0), from.add(rot(dir, Math.toRadians(50 * s)).scale(a.reach())).add(0, 0.2, 0), pts / 2 + 2); }
            case RING -> NamelessFx.ring(sl, NamelessFx.HELL, from, a.reach(), pts + 6);
            case POUNCE -> NamelessFx.ring(sl, NamelessFx.HELL, aim, a.reach(), pts + 4);
        }
    }

    private static void run(FloorElite b, EliteMath.Attack a, LivingEntity t) {
        if (!(b.level() instanceof ServerLevel sl)) return;
        Vec3 aim = b.aim(t, 0), from = b.position(), dir = flat(aim.subtract(from));
        b.clearLock();
        b.swing(InteractionHand.MAIN_HAND);
        float dmg = b.base() * (float) a.damage();
        List<LivingEntity> hit;
        switch (a.kind()) {
            case LANE -> {
                double dist = EliteMath.runDistance(from.distanceTo(aim), a.reach());
                hit = b.lane(from, dir, dist, 1.5);
                Vec3 stop = ZogratisBoss.groundOrNull(sl, from.add(dir.scale(dist)));
                if (stop != null) b.dash(stop);
                NamelessFx.line(sl, NamelessFx.FIST, from.add(0, 0.8, 0), from.add(dir.scale(dist)).add(0, 0.8, 0), 10);
            }
            case CONE -> {
                hit = b.cone(from, dir, a.reach(), 50.0);
                NamelessFx.burst(sl, NamelessFx.FIST, from.add(dir.scale(a.reach() * 0.5)).add(0, 1.0, 0), 14, a.reach() * 0.4);
            }
            case RING -> {
                hit = b.foesAround(from, a.reach());
                NamelessFx.burst(sl, NamelessFx.FIST, from.add(0, 0.4, 0), 18, a.reach() * 0.4);
            }
            default -> {                                                                                 // POUNCE: land on the marked spot
                Vec3 stop = ZogratisBoss.groundOrNull(sl, aim);
                if (stop != null) b.dash(stop);
                hit = b.foesAround(aim, a.reach());
                NamelessFx.burst(sl, NamelessFx.FIST, aim.add(0, 0.4, 0), 18, a.reach() * 0.5);
            }
        }
        sl.playSound(null, b.blockPosition(), a.kind() == EliteMath.Kind.RING ? SoundEvents.GENERIC_EXPLODE.value() : SoundEvents.RAVAGER_ATTACK, SoundSource.HOSTILE, 1.3f, 0.7f);
        int n = 0;
        for (LivingEntity f : hit) {
            if (n++ >= 12) break;
            if (!b.strike(f, dmg, false)) continue;
            b.shove(f, from, a.kind() == EliteMath.Kind.CONE ? 0.6 : 1.0);
            apply(f, a.fx());
        }
    }

    private static void apply(LivingEntity f, EliteMath.Fx fx) {
        switch (fx) {
            case POISON -> f.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 0));
            case SLOW -> f.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1));
            case WEAKNESS -> f.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 100, 0));
            case WITHER -> f.addEffect(new MobEffectInstance(MobEffects.WITHER, 60, 0));
            case FIRE -> f.setRemainingFireTicks(80);
            default -> { }
        }
    }
}
