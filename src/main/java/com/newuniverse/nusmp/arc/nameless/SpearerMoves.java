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
 * Why: the seven telegraphed moves of the Elder Zombie Greater Spearer (see {@link ElderSpearer}): Thrust, Triple Thrust, Sweep and Leap (spear), Chain Sweep and Chain Pull (chains, from 60% health),
 * Spear Rain (fury, from 25%). Every blow shows WHERE first and fixes the place for the last {@link ElderSpearer#FREEZE} ticks; heavy moves leave a recovery window. Worst case per use: Thrust 1 lane
 * query; Triple 3 lane queries; Sweep 1 foe query; Leap 1 dash + 1 foe query; Chain Sweep 2 cone queries; Chain Pull 1 lane query (one target pulled) + 1 follow-up lane query; Rain at most 5 marks
 * with 1 foe query each. No entity is spawned and no block is changed; effects go through the shared budgets.
 */
public final class SpearerMoves {
    private SpearerMoves() {}

    private static ElderSpearer k(ZogratisBoss b) { return (ElderSpearer) b; }

    private static Vec3 flat(Vec3 v) {
        Vec3 f = new Vec3(v.x, 0, v.z);
        return f.lengthSqr() < 1e-6 ? new Vec3(0, 0, 1) : f.normalize();
    }

    public static List<Move> build() {
        List<Move> out = new ArrayList<>();
        out.add(Move.builder(SpearerMath.THRUST, "Thrust").minPower(0).windUp(14).cooldown(70).range(0, 7).weight(6).recovery(20)
                .tell((b, t, left, total) -> laneTell(k(b), t, left, 6.5)).run((b, t) -> thrust(k(b), t, 6.5, 1.9f, 0)));
        out.add(Move.builder(SpearerMath.TRIPLE, "Triple Thrust").minPower(0).windUp(18).cooldown(100).range(0, 8).weight(5).recovery(28)
                .tell((b, t, left, total) -> laneTell(k(b), t, left, 6.0)).run((b, t) -> triple(k(b), t)));
        out.add(Move.builder(SpearerMath.SWEEP, "Sweep").minPower(0).windUp(20).cooldown(110).range(0, 6).weight(4).recovery(26)
                .tell((b, t, left, total) -> ringTell(k(b), left, 4.6)).run((b, t) -> sweep(k(b))));
        out.add(Move.builder(SpearerMath.LEAP, "Leaping Stab").minPower(0).windUp(22).cooldown(130).range(6, 22).weight(4).recovery(34)
                .tell((b, t, left, total) -> leapTell(k(b), t, left)).run((b, t) -> leap(k(b), t)));
        out.add(Move.builder(SpearerMath.CHAIN_SWEEP, "Chain Sweep").minPower(0).windUp(24).cooldown(150).range(0, 9).weight(5).recovery(30)
                .tell((b, t, left, total) -> coneTell(k(b), t, left)).run((b, t) -> chainSweep(k(b), t)));
        out.add(Move.builder(SpearerMath.CHAIN_PULL, "Chain Pull").minPower(0).windUp(18).cooldown(180).range(6, 20).weight(4).recovery(26)
                .tell((b, t, left, total) -> laneTell(k(b), t, left, 16.0)).run((b, t) -> chainPull(k(b), t)));
        out.add(Move.builder(SpearerMath.RAIN, "Spear Rain").minPower(0).windUp(30).cooldown(220).range(0, 24).weight(3).recovery(34)
                .tell((b, t, left, total) -> rainTell(k(b), t, left)).run((b, t) -> rain(k(b), t)));
        out.add(Move.builder(SpearerMath.SNARE, "Chain Snare").minPower(0).windUp(22).cooldown(200).range(0, 10).weight(3).recovery(26)
                .tell((b, t, left, total) -> coneTell(k(b), t, left)).run((b, t) -> snare(k(b), t)));
        return out;
    }

    /** A wide net of chains: everyone in the cone is slowed and dragged three blocks towards her. */
    private static void snare(ElderSpearer b, LivingEntity t) {
        if (!(b.level() instanceof ServerLevel sl)) return;
        Vec3 aim = b.aim(t, 0), dir = flat(aim.subtract(b.position())), from = b.position();
        b.clearLock();
        b.swing(InteractionHand.OFF_HAND);
        NamelessFx.burst(sl, NamelessFx.CHAIN, from.add(dir.scale(4.0)).add(0, 0.6, 0), 18, 3.0);
        sl.playSound(null, b.blockPosition(), SoundEvents.CHAIN_PLACE, SoundSource.HOSTILE, 1.6f, 0.5f);
        for (LivingEntity f : b.cone(from, dir, 10.0, 60.0)) {
            if (!b.strike(f, b.base() * 1.0f, false)) continue;
            f.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 50, 1, true, false));
            Vec3 pull = from.subtract(f.position()).multiply(1, 0, 1);
            if (pull.lengthSqr() > 9.0) {
                Vec3 to = ZogratisBoss.groundOrNull(sl, f.position().add(pull.normalize().scale(3.0)));
                if (to != null) f.teleportTo(to.x, to.y, to.z);
            }
        }
    }

    private static void laneTell(ElderSpearer b, LivingEntity t, int left, double reach) {
        if (!(b.level() instanceof ServerLevel sl)) return;
        Vec3 aim = b.aim(t, left), dir = flat(aim.subtract(b.position()));
        Vec3 o = b.position().add(0, 0.2, 0);
        NamelessFx.line(sl, NamelessFx.HELL, o, o.add(dir.scale(reach)), left <= ElderSpearer.FREEZE ? 12 : 6);
    }

    private static void ringTell(ElderSpearer b, int left, double radius) {
        if (!(b.level() instanceof ServerLevel sl)) return;
        NamelessFx.ring(sl, NamelessFx.HELL, b.position(), radius, left <= ElderSpearer.FREEZE ? 14 : 8);
    }

    private static void coneTell(ElderSpearer b, LivingEntity t, int left) {
        if (!(b.level() instanceof ServerLevel sl)) return;
        Vec3 aim = b.aim(t, left), dir = flat(aim.subtract(b.position()));
        Vec3 o = b.position().add(0, 0.3, 0);
        for (int s = -1; s <= 1; s += 2) NamelessFx.line(sl, NamelessFx.CHAIN, o, o.add(rotate(dir, Math.toRadians(70 * s)).scale(8.0)), 6);
    }

    private static Vec3 rotate(Vec3 v, double a) { return new Vec3(v.x * Math.cos(a) - v.z * Math.sin(a), 0, v.x * Math.sin(a) + v.z * Math.cos(a)); }

    private static void thrust(ElderSpearer b, LivingEntity t, double reach, float mult, int delay) {
        if (!(b.level() instanceof ServerLevel sl)) return;
        Vec3 aim = b.aim(t, 0), dir = flat(aim.subtract(b.position())), from = b.position();
        b.clearLock();
        b.later(delay, () -> {
            b.getLookControl().setLookAt(aim.x, aim.y + 1, aim.z);
            b.swing(InteractionHand.MAIN_HAND);
            NamelessFx.line(sl, NamelessFx.FIST, from.add(0, 1.0, 0), from.add(dir.scale(reach)).add(0, 1.0, 0), 10);
            sl.playSound(null, b.blockPosition(), SoundEvents.TRIDENT_THROW.value(), SoundSource.HOSTILE, 1.4f, 0.7f);
            for (LivingEntity f : b.lane(from, dir, reach, 1.2)) if (b.strike(f, b.base() * mult, false)) b.shove(f, from, 0.7);
        });
    }

    private static void triple(ElderSpearer b, LivingEntity t) {
        Vec3 aim = b.aim(t, 0);
        for (int i = 0; i < 3; i++) {
            final int d = i * 7 + ((i == 2 && b.getRandom().nextBoolean()) ? 7 : 0);                  // a feint: the last thrust sometimes comes late
            if (i == 0) thrust(b, t, 6.0, 1.2f, d);
            else b.later(d, () -> { b.aimLock = aim; thrust(b, t, 6.0, 1.2f, 0); });
        }
    }

    private static void sweep(ElderSpearer b) {
        if (!(b.level() instanceof ServerLevel sl)) return;
        b.clearLock();
        b.swing(InteractionHand.MAIN_HAND);
        NamelessFx.burst(sl, NamelessFx.FIST, b.position().add(0, 1.0, 0), 16, 2.2);
        NamelessFx.ring(sl, NamelessFx.HELL, b.position(), 4.6, 16);
        sl.playSound(null, b.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.HOSTILE, 1.6f, 0.5f);
        for (LivingEntity f : b.foesAround(b.position(), 4.6)) if (b.strike(f, b.base() * 1.9f, false)) b.shove(f, b.position(), 0.9);
    }

    private static void leapTell(ElderSpearer b, LivingEntity t, int left) {
        if (!(b.level() instanceof ServerLevel sl)) return;
        Vec3 aim = b.aim(t, left);
        NamelessFx.ring(sl, NamelessFx.HELL, aim, 3.0, left <= ElderSpearer.FREEZE ? 14 : 8);
    }

    private static void leap(ElderSpearer b, LivingEntity t) {
        if (!(b.level() instanceof ServerLevel sl)) return;
        Vec3 aim = b.aim(t, 0), dir = flat(aim.subtract(b.position()));
        b.clearLock();
        Vec3 stop = ZogratisBoss.groundOrNull(sl, aim.subtract(dir.scale(0.5)));
        if (stop != null) b.dash(stop);
        b.swing(InteractionHand.MAIN_HAND);
        NamelessFx.burst(sl, NamelessFx.FIST, aim.add(0, 0.5, 0), 18, 1.6);
        NamelessFx.ring(sl, NamelessFx.HELL, aim, 3.0, 14);
        sl.playSound(null, b.blockPosition(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 1.2f, 0.8f);
        for (LivingEntity f : b.foesAround(aim, 3.0)) if (b.strike(f, b.base() * 2.6f, false)) b.shove(f, aim, 1.0);
    }

    /** Both chains sweep a wide arc, twice. */
    private static void chainSweep(ElderSpearer b, LivingEntity t) {
        if (!(b.level() instanceof ServerLevel sl)) return;
        Vec3 aim = b.aim(t, 0), dir = flat(aim.subtract(b.position()));
        b.clearLock();
        for (int i = 0; i < 2; i++) {
            b.later(i * 9, () -> {
                b.swing(InteractionHand.OFF_HAND);
                Vec3 o = b.position().add(0, 1.0, 0);
                NamelessFx.line(sl, NamelessFx.CHAIN, o, o.add(dir.scale(8.0)), 8);
                NamelessFx.burst(sl, NamelessFx.CHAIN, b.position().add(dir.scale(5.0)).add(0, 0.4, 0), 10, 2.0);
                sl.playSound(null, b.blockPosition(), SoundEvents.CHAIN_HIT, SoundSource.HOSTILE, 1.6f, 0.7f);
                for (LivingEntity f : b.cone(b.position(), dir, 8.0, 70.0)) if (b.strike(f, b.base() * 1.5f, false)) b.shove(f, b.position(), 0.6);
            });
        }
    }

    /** A chain hooks the first foe in a lane and drags them to her; a thrust follows if they are close. */
    private static void chainPull(ElderSpearer b, LivingEntity t) {
        if (!(b.level() instanceof ServerLevel sl)) return;
        Vec3 aim = b.aim(t, 0), dir = flat(aim.subtract(b.position())), from = b.position();
        b.clearLock();
        b.swing(InteractionHand.OFF_HAND);
        NamelessFx.line(sl, NamelessFx.CHAIN, from.add(0, 1.0, 0), from.add(dir.scale(16.0)).add(0, 1.0, 0), 12);
        sl.playSound(null, b.blockPosition(), SoundEvents.CHAIN_PLACE, SoundSource.HOSTILE, 1.6f, 0.6f);
        List<LivingEntity> hit = b.lane(from, dir, 16.0, 1.0);
        if (hit.isEmpty()) return;
        LivingEntity f = hit.get(0);
        double pull = SpearerMath.pullDistance(f.position().distanceTo(from));
        if (pull > 0.0) {
            Vec3 to = f.position().add(from.subtract(f.position()).multiply(1, 0, 1).normalize().scale(pull));
            Vec3 ground = ZogratisBoss.groundOrNull(sl, to);
            if (ground != null) f.teleportTo(ground.x, ground.y, ground.z);
        }
        if (b.strike(f, b.base() * 0.9f, false)) f.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 1, true, false));
        b.later(14, () -> {
            if (!f.isAlive()) return;
            Vec3 o = b.position(), d2 = flat(f.position().subtract(o));
            b.swing(InteractionHand.MAIN_HAND);
            NamelessFx.line(sl, NamelessFx.FIST, o.add(0, 1.0, 0), o.add(d2.scale(5.0)).add(0, 1.0, 0), 8);
            for (LivingEntity x : b.lane(o, d2, 5.0, 1.2)) b.strike(x, b.base() * 1.6f, false);
        });
    }

    private static List<Vec3> marks(ElderSpearer b, LivingEntity t, Vec3 centre) {
        List<Vec3> out = new ArrayList<>();
        out.add(centre);
        for (int i = 0; i < 4; i++) {
            double a = i * Math.PI / 2 + 0.6, r = 3.6;
            out.add(centre.add(Math.cos(a) * r, 0, Math.sin(a) * r));
        }
        return out;
    }

    private static void rainTell(ElderSpearer b, LivingEntity t, int left) {
        if (!(b.level() instanceof ServerLevel sl)) return;
        Vec3 aim = b.aim(t, left);
        for (Vec3 m : marks(b, t, aim)) NamelessFx.ring(sl, NamelessFx.HELL, m, 2.0, left <= ElderSpearer.FREEZE ? 10 : 6);
    }

    /** Five spears fall on the marks drawn before. */
    private static void rain(ElderSpearer b, LivingEntity t) {
        if (!(b.level() instanceof ServerLevel sl)) return;
        Vec3 aim = b.aim(t, 0);
        b.clearLock();
        b.swing(InteractionHand.MAIN_HAND);
        List<Vec3> marks = marks(b, t, aim);
        for (int i = 0; i < marks.size(); i++) {
            final Vec3 m = marks.get(i);
            b.later(i * 5, () -> {
                NamelessFx.burst(sl, NamelessFx.HELL, m.add(0, 0.5, 0), 14, 1.0);
                NamelessFx.ring(sl, NamelessFx.FIST, m, 2.0, 10);
                sl.playSound(null, net.minecraft.core.BlockPos.containing(m), SoundEvents.TRIDENT_HIT_GROUND, SoundSource.HOSTILE, 1.2f, 0.7f);
                for (LivingEntity f : b.foesAround(m, 2.0)) if (b.strike(f, b.base() * 1.8f, false)) b.shove(f, m, 0.6);
            });
        }
    }
}
