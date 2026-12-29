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
 * Why: the seven telegraphed moves of the Ogre Zombie (see {@link OgreZombie}): Horn Gore, Charge, Stomp, Swipe, a weakening Roar, a Call of zombie soldiers, and (enraged) a Rubble fall. Every blow
 * shows WHERE first and fixes the place for the last {@link OgreZombie#FREEZE} ticks; his heavy moves leave long recovery windows. Worst case per use: Gore 1 lane query; Charge 1 dash + 1 lane query;
 * Stomp 1 foe query; Swipe 1 cone query; Roar 1 cone query; Call at most 4 zombies spawned (the standing cap); Rubble at most 5 marks with 1 foe query each. No block is changed; effects go through the shared budgets.
 */
public final class OgreMoves {
    private OgreMoves() {}

    private static OgreZombie k(ZogratisBoss b) { return (OgreZombie) b; }

    private static Vec3 flat(Vec3 v) {
        Vec3 f = new Vec3(v.x, 0, v.z);
        return f.lengthSqr() < 1e-6 ? new Vec3(0, 0, 1) : f.normalize();
    }

    public static List<Move> build() {
        List<Move> out = new ArrayList<>();
        out.add(Move.builder(OgreMath.GORE, "Horn Gore").minPower(0).windUp(18).cooldown(80).range(0, 6).weight(6).recovery(30)
                .tell((b, t, left, total) -> laneTell(k(b), t, left, 5.0)).run((b, t) -> gore(k(b), t)));
        out.add(Move.builder(OgreMath.CHARGE, "Horn Charge").minPower(0).windUp(28).cooldown(160).range(6, 28).weight(5).recovery(50)
                .tell((b, t, left, total) -> laneTell(k(b), t, left, 14.0)).run((b, t) -> charge(k(b), t)));
        out.add(Move.builder(OgreMath.STOMP, "Stomp").minPower(0).windUp(24).cooldown(120).range(0, 8).weight(5).recovery(36)
                .tell((b, t, left, total) -> ringTell(k(b), left, 6.0)).run((b, t) -> stomp(k(b))));
        out.add(Move.builder(OgreMath.SWIPE, "Swipe").minPower(0).windUp(14).cooldown(70).range(0, 6).weight(6).recovery(24)
                .tell((b, t, left, total) -> coneTell(k(b), t, left)).run((b, t) -> swipe(k(b), t)));
        out.add(Move.builder(OgreMath.ROAR, "Rotten Roar").minPower(0).windUp(26).cooldown(240).range(0, 12).weight(3).recovery(24)
                .tell((b, t, left, total) -> ringTell(k(b), left, 9.0)).run((b, t) -> roar(k(b))));
        out.add(Move.builder(OgreMath.CALL, "Call the Soldiers").minPower(0).windUp(34).cooldown(500).range(0, 40).weight(2).recovery(30)
                .tell((b, t, left, total) -> ringTell(k(b), left, 3.5)).run((b, t) -> call(k(b))));
        out.add(Move.builder(OgreMath.RUBBLE, "Rubble Fall").minPower(0).windUp(30).cooldown(220).range(0, 24).weight(3).recovery(34)
                .tell((b, t, left, total) -> rubbleTell(k(b), t, left)).run((b, t) -> rubble(k(b), t)));
        out.add(Move.builder(OgreMath.SLAM, "Body Slam").minPower(0).windUp(26).cooldown(190).range(5, 20).weight(3).recovery(44)
                .tell((b, t, left, total) -> slamTell(k(b), t, left)).run((b, t) -> slam(k(b), t)));
        return out;
    }

    private static void slamTell(OgreZombie b, LivingEntity t, int left) {
        if (!(b.level() instanceof ServerLevel sl)) return;
        Vec3 aim = b.aim(t, left);
        NamelessFx.ring(sl, NamelessFx.HELL, aim, 4.5, left <= OgreZombie.FREEZE ? 14 : 8);
    }

    /** He leaps and lands on the marked spot: a wide ring with a heavy knock-up. */
    private static void slam(OgreZombie b, LivingEntity t) {
        if (!(b.level() instanceof ServerLevel sl)) return;
        Vec3 aim = b.aim(t, 0);
        b.clearLock();
        Vec3 stop = ZogratisBoss.groundOrNull(sl, aim);
        if (stop != null) b.dash(stop);
        b.swing(InteractionHand.MAIN_HAND);
        NamelessFx.burst(sl, NamelessFx.FIST, aim.add(0, 0.4, 0), 24, 3.0);
        NamelessFx.ring(sl, NamelessFx.HELL, aim, 4.5, 18);
        sl.playSound(null, b.blockPosition(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 1.6f, 0.5f);
        for (LivingEntity f : b.foesAround(aim, 4.5)) if (b.strike(f, b.base() * 2.4f, false)) b.shove(f, aim, 1.3);
    }

    private static void laneTell(OgreZombie b, LivingEntity t, int left, double reach) {
        if (!(b.level() instanceof ServerLevel sl)) return;
        Vec3 aim = b.aim(t, left), dir = flat(aim.subtract(b.position()));
        Vec3 o = b.position().add(0, 0.2, 0);
        NamelessFx.line(sl, NamelessFx.HELL, o, o.add(dir.scale(reach)), left <= OgreZombie.FREEZE ? 12 : 6);
    }

    private static void ringTell(OgreZombie b, int left, double radius) {
        if (!(b.level() instanceof ServerLevel sl)) return;
        NamelessFx.ring(sl, NamelessFx.HELL, b.position(), radius, left <= OgreZombie.FREEZE ? 14 : 8);
    }

    private static void coneTell(OgreZombie b, LivingEntity t, int left) {
        if (!(b.level() instanceof ServerLevel sl)) return;
        Vec3 aim = b.aim(t, left), dir = flat(aim.subtract(b.position()));
        Vec3 o = b.position().add(0, 0.3, 0);
        for (int s = -1; s <= 1; s += 2) NamelessFx.line(sl, NamelessFx.FIST, o, o.add(rotate(dir, Math.toRadians(50 * s)).scale(5.5)), 6);
    }

    private static Vec3 rotate(Vec3 v, double a) { return new Vec3(v.x * Math.cos(a) - v.z * Math.sin(a), 0, v.x * Math.sin(a) + v.z * Math.cos(a)); }

    private static void gore(OgreZombie b, LivingEntity t) {
        if (!(b.level() instanceof ServerLevel sl)) return;
        Vec3 aim = b.aim(t, 0), dir = flat(aim.subtract(b.position())), from = b.position();
        b.clearLock();
        b.getLookControl().setLookAt(aim.x, aim.y + 1, aim.z);
        b.swing(InteractionHand.MAIN_HAND);
        NamelessFx.line(sl, NamelessFx.FIST, from.add(0, 1.4, 0), from.add(dir.scale(5.0)).add(0, 1.4, 0), 10);
        sl.playSound(null, b.blockPosition(), SoundEvents.RAVAGER_ATTACK, SoundSource.HOSTILE, 1.6f, 0.7f);
        for (LivingEntity f : b.lane(from, dir, 5.0, 1.5)) if (b.strike(f, b.base() * 2.6f, false)) b.shove(f, from, 1.2);
    }

    private static void charge(OgreZombie b, LivingEntity t) {
        if (!(b.level() instanceof ServerLevel sl)) return;
        Vec3 aim = b.aim(t, 0), dir = flat(aim.subtract(b.position())), from = b.position();
        b.clearLock();
        double dist = OgreMath.chargeDistance(from.distanceTo(aim));
        List<LivingEntity> hit = b.lane(from, dir, dist, 1.8);
        Vec3 stop = ZogratisBoss.groundOrNull(sl, from.add(dir.scale(dist)));
        if (stop != null) b.dash(stop);
        b.swing(InteractionHand.MAIN_HAND);
        NamelessFx.line(sl, NamelessFx.HELL, from.add(0, 0.6, 0), from.add(dir.scale(dist)).add(0, 0.6, 0), 12);
        sl.playSound(null, b.blockPosition(), SoundEvents.RAVAGER_STEP, SoundSource.HOSTILE, 1.8f, 0.5f);
        for (LivingEntity f : hit) if (b.strike(f, b.base() * 2.8f, false)) b.shove(f, from, 1.4);
    }

    private static void stomp(OgreZombie b) {
        if (!(b.level() instanceof ServerLevel sl)) return;
        b.clearLock();
        b.swing(InteractionHand.MAIN_HAND);
        NamelessFx.burst(sl, NamelessFx.FIST, b.position().add(0, 0.4, 0), 20, 2.4);
        NamelessFx.ring(sl, NamelessFx.HELL, b.position(), 6.0, 18);
        sl.playSound(null, b.blockPosition(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 1.4f, 0.6f);
        for (LivingEntity f : b.foesAround(b.position(), 6.0)) if (b.strike(f, b.base() * 2.0f, false)) {
            b.shove(f, b.position(), 1.0);
            f.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 1, true, false));
        }
    }

    private static void swipe(OgreZombie b, LivingEntity t) {
        if (!(b.level() instanceof ServerLevel sl)) return;
        Vec3 aim = b.aim(t, 0), dir = flat(aim.subtract(b.position()));
        b.clearLock();
        b.swing(InteractionHand.OFF_HAND);
        NamelessFx.burst(sl, NamelessFx.FIST, b.position().add(dir.scale(2.5)).add(0, 1.0, 0), 12, 1.6);
        sl.playSound(null, b.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.HOSTILE, 1.6f, 0.5f);
        for (LivingEntity f : b.cone(b.position(), dir, 5.5, 50.0)) if (b.strike(f, b.base() * 1.7f, false)) b.shove(f, b.position(), 0.9);
    }

    private static void roar(OgreZombie b) {
        if (!(b.level() instanceof ServerLevel sl)) return;
        b.clearLock();
        NamelessFx.ring(sl, NamelessFx.TERROR, b.position(), 9.0, 20);
        sl.playSound(null, b.blockPosition(), SoundEvents.RAVAGER_ROAR, SoundSource.HOSTILE, 2.0f, 0.6f);
        for (LivingEntity f : b.foesAround(b.position(), 9.0)) {
            f.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 80, 0, true, false));
            f.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 0, true, false));
        }
    }

    private static void call(OgreZombie b) {
        b.clearLock();
        b.callSoldiers();
    }

    private static List<Vec3> marks(Vec3 centre) {
        List<Vec3> out = new ArrayList<>();
        out.add(centre);
        for (int i = 0; i < 4; i++) {
            double a = i * Math.PI / 2 + 0.7, r = 4.0;
            out.add(centre.add(Math.cos(a) * r, 0, Math.sin(a) * r));
        }
        return out;
    }

    private static void rubbleTell(OgreZombie b, LivingEntity t, int left) {
        if (!(b.level() instanceof ServerLevel sl)) return;
        Vec3 aim = b.aim(t, left);
        for (Vec3 m : marks(aim)) NamelessFx.ring(sl, NamelessFx.HELL, m, 2.2, left <= OgreZombie.FREEZE ? 10 : 6);
    }

    private static void rubble(OgreZombie b, LivingEntity t) {
        if (!(b.level() instanceof ServerLevel sl)) return;
        Vec3 aim = b.aim(t, 0);
        b.clearLock();
        b.swing(InteractionHand.MAIN_HAND);
        List<Vec3> marks = marks(aim);
        for (int i = 0; i < marks.size(); i++) {
            final Vec3 m = marks.get(i);
            b.later(i * 5, () -> {
                NamelessFx.burst(sl, NamelessFx.GRAVITY, m.add(0, 0.5, 0), 14, 1.2);
                NamelessFx.ring(sl, NamelessFx.FIST, m, 2.2, 10);
                sl.playSound(null, net.minecraft.core.BlockPos.containing(m), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 1.0f, 0.8f);
                for (LivingEntity f : b.foesAround(m, 2.2)) if (b.strike(f, b.base() * 1.8f, false)) b.shove(f, m, 0.7);
            });
        }
    }
}
