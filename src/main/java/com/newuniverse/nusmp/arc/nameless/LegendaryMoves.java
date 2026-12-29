package com.newuniverse.nusmp.arc.nameless;

import com.newuniverse.nusmp.entity.zogratis.Move;
import com.newuniverse.nusmp.entity.zogratis.ZogratisBoss;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * Why: the eight telegraphed moves of the Legendary Skeleton (see {@link LegendarySkeleton}): three mounted (Charge, Trample, Lance), four on foot (Sword Combo with its Auto Magic Strikes, Cleave,
 * Whirl, Magic Strike) and one of the rage (Rush). Every blow shows WHERE first (a lane, a ring) and fixes that place for the last {@link LegendarySkeleton#FREEZE} ticks of the wind-up; every heavy
 * move leaves a recovery window. Worst case per use: Charge 1 dash + 1 lane query; Trample 1 foe query; Lance 1 lane query; Combo 3 lane queries + 3 magic lane queries; Cleave 1 lane query; Whirl 1 foe
 * query; Magic Strike 1 lane query; Rush 1 dash + 2 lane queries. No entity is spawned and no block is changed; effects go through the shared budgets.
 */
public final class LegendaryMoves {
    private LegendaryMoves() {}

    private static LegendarySkeleton k(ZogratisBoss b) { return (LegendarySkeleton) b; }

    private static Vec3 flat(Vec3 v) {
        Vec3 f = new Vec3(v.x, 0, v.z);
        return f.lengthSqr() < 1e-6 ? new Vec3(0, 0, 1) : f.normalize();
    }

    public static List<Move> build() {
        List<Move> out = new ArrayList<>();
        out.add(Move.builder(LegendaryMath.CHARGE, "Charge").minPower(0).windUp(26).cooldown(120).range(6, 30).weight(5).recovery(40)
                .tell((b, t, left, total) -> laneTell(k(b), t, left, 14.0)).run((b, t) -> charge(k(b), t)));
        out.add(Move.builder(LegendaryMath.TRAMPLE, "Trample").minPower(0).windUp(20).cooldown(100).range(0, 8).weight(5).recovery(26)
                .tell((b, t, left, total) -> ringTell(k(b), left, 5.0)).run((b, t) -> trample(k(b))));
        out.add(Move.builder(LegendaryMath.LANCE, "Lance Thrust").minPower(0).windUp(16).cooldown(80).range(3, 9).weight(5).recovery(22)
                .tell((b, t, left, total) -> laneTell(k(b), t, left, 8.0)).run((b, t) -> thrust(k(b), t, 8.0, 2.2f)));
        out.add(Move.builder(LegendaryMath.COMBO, "Sword Combo").minPower(0).windUp(14).cooldown(90).range(0, 6).weight(6).recovery(26)
                .tell((b, t, left, total) -> laneTell(k(b), t, left, 5.0)).run((b, t) -> combo(k(b), t)));
        out.add(Move.builder(LegendaryMath.CLEAVE, "Overhead Cleave").minPower(0).windUp(26).cooldown(140).range(0, 7).weight(4).recovery(40)
                .tell((b, t, left, total) -> laneTell(k(b), t, left, 6.5)).run((b, t) -> thrust(k(b), t, 6.5, 3.2f)));
        out.add(Move.builder(LegendaryMath.WHIRL, "Whirl").minPower(0).windUp(18).cooldown(110).range(0, 5).weight(4).recovery(24)
                .tell((b, t, left, total) -> ringTell(k(b), left, 4.2)).run((b, t) -> whirl(k(b))));
        out.add(Move.builder(LegendaryMath.STRIKE, "Magic Strike").minPower(0).windUp(14).cooldown(100).range(4, 20).weight(4).recovery(18)
                .tell((b, t, left, total) -> laneTell(k(b), t, left, 18.0)).run((b, t) -> thrust(k(b), t, 18.0, 1.6f, true)));
        out.add(Move.builder(LegendaryMath.RUSH, "Unleashed Rush").minPower(0).windUp(10).cooldown(140).range(5, 24).weight(5).recovery(30)
                .tell((b, t, left, total) -> laneTell(k(b), t, left, 10.0)).run((b, t) -> rush(k(b), t)));
        out.add(Move.builder(LegendaryMath.GAZE, "Death Gaze").minPower(0).windUp(30).cooldown(180).range(6, 24).weight(3).recovery(30)
                .tell((b, t, left, total) -> laneTell(k(b), t, left, 20.0)).run((b, t) -> gaze(k(b), t)));
        return out;
    }

    /** Death Gaze: his one red eye burns a long lane (magic damage, then a short wither). The lane shows first and locks. */
    private static void gaze(LegendarySkeleton b, LivingEntity t) {
        if (!(b.level() instanceof ServerLevel sl)) return;
        Vec3 aim = b.aim(t, 0), dir = flat(aim.subtract(b.position())), from = b.position();
        b.clearLock();
        b.getLookControl().setLookAt(aim.x, aim.y + 1, aim.z);
        NamelessFx.line(sl, NamelessFx.HELL, from.add(0, 1.8, 0), from.add(dir.scale(20.0)).add(0, 1.0, 0), 14);
        sl.playSound(null, b.blockPosition(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.HOSTILE, 1.2f, 0.8f);
        for (LivingEntity f : b.lane(from, dir, 20.0, 1.0)) if (b.strike(f, b.base() * 1.8f, true)) f.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.WITHER, 60, 0));
    }

    private static void laneTell(LegendarySkeleton b, LivingEntity t, int left, double reach) {
        if (!(b.level() instanceof ServerLevel sl)) return;
        Vec3 aim = b.aim(t, left), dir = flat(aim.subtract(b.position()));
        Vec3 o = b.position().add(0, 0.2, 0);
        NamelessFx.line(sl, NamelessFx.HELL, o, o.add(dir.scale(reach)), left <= LegendarySkeleton.FREEZE ? 12 : 6);
    }

    private static void ringTell(LegendarySkeleton b, int left, double radius) {
        if (!(b.level() instanceof ServerLevel sl)) return;
        NamelessFx.ring(sl, NamelessFx.HELL, b.position(), radius, left <= LegendarySkeleton.FREEZE ? 14 : 8);
    }

    private static void charge(LegendarySkeleton b, LivingEntity t) {
        if (!(b.level() instanceof ServerLevel sl)) return;
        Vec3 aim = b.aim(t, 0), dir = flat(aim.subtract(b.position())), from = b.position();
        b.clearLock();
        Vec3 stop = ZogratisBoss.groundOrNull(sl, from.add(dir.scale(14.0)));
        List<LivingEntity> hit = b.lane(from, dir, 14.0, 1.8);
        if (stop != null) b.dash(stop);
        b.swing(InteractionHand.MAIN_HAND);
        NamelessFx.line(sl, NamelessFx.HELL, from.add(0, 0.5, 0), from.add(dir.scale(14.0)).add(0, 0.5, 0), 12);
        sl.playSound(null, b.blockPosition(), SoundEvents.HORSE_GALLOP, SoundSource.HOSTILE, 1.6f, 0.6f);
        for (LivingEntity f : hit) if (b.strike(f, b.base() * 2.4f, false)) b.shove(f, from, 1.1);
    }

    private static void trample(LegendarySkeleton b) {
        if (!(b.level() instanceof ServerLevel sl)) return;
        b.clearLock();
        b.swing(InteractionHand.MAIN_HAND);
        NamelessFx.burst(sl, NamelessFx.FIST, b.position().add(0, 0.4, 0), 18, 2.0);
        NamelessFx.ring(sl, NamelessFx.HELL, b.position(), 5.0, 16);
        sl.playSound(null, b.blockPosition(), SoundEvents.HORSE_LAND, SoundSource.HOSTILE, 1.8f, 0.6f);
        for (LivingEntity f : b.foesAround(b.position(), 5.0)) if (b.strike(f, b.base() * 2.0f, false)) b.shove(f, b.position(), 0.9);
    }

    private static void thrust(LegendarySkeleton b, LivingEntity t, double reach, float mult) { thrust(b, t, reach, mult, false); }

    private static void thrust(LegendarySkeleton b, LivingEntity t, double reach, float mult, boolean magic) {
        if (!(b.level() instanceof ServerLevel sl)) return;
        Vec3 aim = b.aim(t, 0), dir = flat(aim.subtract(b.position())), from = b.position();
        b.clearLock();
        b.getLookControl().setLookAt(aim.x, aim.y + 1, aim.z);
        b.swing(InteractionHand.MAIN_HAND);
        NamelessFx.line(sl, NamelessFx.HELL, from.add(0, 1.0, 0), from.add(dir.scale(reach)).add(0, 1.0, 0), 10);
        sl.playSound(null, b.blockPosition(), SoundEvents.PLAYER_ATTACK_STRONG, SoundSource.HOSTILE, 1.6f, 0.6f);
        for (LivingEntity f : b.lane(from, dir, reach, magic ? 1.2 : 1.6)) if (b.strike(f, b.base() * mult, magic)) b.shove(f, from, 0.8);
    }

    /** Three slashes; after each, an Auto Magic Strike follows by itself a few ticks later (step out of the sword, then out of the bolt). */
    private static void combo(LegendarySkeleton b, LivingEntity t) {
        if (!(b.level() instanceof ServerLevel sl)) return;
        Vec3 aim = b.aim(t, 0), dir = flat(aim.subtract(b.position()));
        b.clearLock();
        for (int i = 0; i < 3; i++) {
            final int feint = (i == 2 && b.getRandom().nextBoolean()) ? 8 : 0;                         // a feint: the last slash sometimes comes late
            b.later(i * 9 + feint, () -> {
                Vec3 o = b.position();
                b.swing(InteractionHand.MAIN_HAND);
                NamelessFx.line(sl, NamelessFx.FIST, o.add(0, 1.0, 0), o.add(dir.scale(4.5)).add(0, 1.0, 0), 8);
                sl.playSound(null, b.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.HOSTILE, 1.4f, 0.7f);
                for (LivingEntity f : b.lane(o, dir, 4.5, 1.9)) if (b.strike(f, b.base() * 1.4f, false)) b.shove(f, o, 0.4);
            });
            b.later(i * 9 + 5 + feint, () -> {                                                           // Auto Magic Strike
                Vec3 o = b.position();
                NamelessFx.line(sl, NamelessFx.HELL, o.add(0, 1.0, 0), o.add(dir.scale(7.0)).add(0, 1.0, 0), 8);
                for (LivingEntity f : b.lane(o, dir, 7.0, 1.1)) b.strike(f, b.base() * 0.7f, true);
            });
        }
    }

    private static void whirl(LegendarySkeleton b) {
        if (!(b.level() instanceof ServerLevel sl)) return;
        b.clearLock();
        b.swing(InteractionHand.MAIN_HAND);
        NamelessFx.burst(sl, NamelessFx.FIST, b.position().add(0, 1.0, 0), 16, 2.2);
        NamelessFx.ring(sl, NamelessFx.HELL, b.position(), 4.2, 16);
        sl.playSound(null, b.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.HOSTILE, 1.6f, 0.5f);
        for (LivingEntity f : b.foesAround(b.position(), 4.2)) if (b.strike(f, b.base() * 1.8f, false)) b.shove(f, b.position(), 0.8);
    }

    /** The rage: a dash to the target and two fast slashes. */
    private static void rush(LegendarySkeleton b, LivingEntity t) {
        if (!(b.level() instanceof ServerLevel sl)) return;
        Vec3 aim = b.aim(t, 0), dir = flat(aim.subtract(b.position())), from = b.position();
        b.clearLock();
        Vec3 stop = ZogratisBoss.groundOrNull(sl, aim.subtract(dir.scale(1.8)));
        if (stop != null) b.dash(stop);
        for (int i = 0; i < 2; i++) {
            b.later(i * 6, () -> {
                Vec3 o = b.position();
                b.swing(InteractionHand.MAIN_HAND);
                NamelessFx.burst(sl, NamelessFx.HELL, o.add(dir.scale(2.0)).add(0, 1.0, 0), 14, 1.0);
                sl.playSound(null, b.blockPosition(), SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.HOSTILE, 1.4f, 0.6f);
                for (LivingEntity f : b.lane(o, dir, 4.0, 1.8)) if (b.strike(f, b.base() * 1.8f, false)) b.shove(f, o, 0.6);
            });
        }
    }
}
