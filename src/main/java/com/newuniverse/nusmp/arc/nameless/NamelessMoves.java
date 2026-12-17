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
 * Why: the first eight moves of Nameless as the framework's {@link Move}s, so each gets its telegraph, cooldown, range, pacing and (above 40 ticks of recovery) the exposed-after-a-heavy-move rule
 * for free. The work (the aim lock, lanes, cones, the gravity circle, the blink) is in {@link NamelessBoss}, where it is bounded; a move here only decides where and when. Every move that lands
 * a blow shows WHERE first (a ring, a line or marks drawn by its own tell) and fixes that place for the last {@link NamelessBoss#FREEZE} ticks of the wind-up, so a player who moves is never hit
 * by a spot they could not see, and every heavy move leaves him open afterwards (the punish window of a Souls-like boss).
 * Worst case per use (no move spawns an entity of its own, none changes a block): Bone Fist 1 blink and 1 foe query; Chain Lash 2 cone queries; Hell Blast 3 timed foe queries; Venom Bullet
 * 7 lane queries over one foe query; Gravity Pressure a state of at most 80 ticks with 1 foe query per 10 ticks; Overlord Undead Summoning at most 10 undead through the framework's disciples;
 * Terror 1 cone query; Space Step 1 blink and 2 foe queries. Piece 2: Curse Word 1 foe query after 20 ticks; Four Elements 4 timed steps (1 foe query each, 1 lane query, 5 lane queries, 1 pull query); Dark Spears 8 timed marks and 8 timed hits (1 foe query each); Grudge Scythe 3 cone queries and 1 lane query; Soul Drain a state of 80 ticks with one hit per 10 ticks on one player; Netherworld Gate a state of 60 ticks with 1 foe query per 2 ticks (at most 12 foes pulled); Great Grudge Sphere a state of 100 ticks and one foe query when it falls; Law of Defilement at most 10 undead removed. Each move sends at most a few dozen particles through the shared budgets and at most one effect packet.
 */
public final class NamelessMoves {
    private NamelessMoves() {}

    private static NamelessBoss n(ZogratisBoss b) { return (NamelessBoss) b; }

    private static Vec3 chest(NamelessBoss b) { return b.position().add(0, b.getBbHeight() * 0.65, 0); }

    private static Vec3 flat(Vec3 v) {
        Vec3 f = new Vec3(v.x, 0, v.z);
        return f.lengthSqr() < 1e-6 ? new Vec3(0, 0, 1) : f.normalize();
    }

    /** The moves, in book order (ids are unique and never renamed; new ones are appended). */
    public static List<Move> build() {
        List<Move> out = new ArrayList<>();
        out.add(Move.builder(NamelessMath.BONE_FIST, "Bone Fist").minPower(0).windUp(16).cooldown(70).range(0, 8).weight(6).recovery(26)
                .tell((b, t, left, total) -> fistTell(n(b), t, left)).run((b, t) -> fist(n(b), t)));
        out.add(Move.builder(NamelessMath.CHAIN_LASH, "Chain Lash").minPower(0).windUp(14).cooldown(90).range(0, 9).weight(5).recovery(16)
                .tell((b, t, left, total) -> lashTell(n(b), t, left)).run((b, t) -> lash(n(b), t)));
        out.add(Move.builder(NamelessMath.HELL_BLAST, "Hell Blast").minPower(0).windUp(20).cooldown(130).range(4, 30).weight(4).recovery(44)
                .tell((b, t, left, total) -> blastTell(n(b), t, left)).run((b, t) -> blast(n(b), t)));
        out.add(Move.builder(NamelessMath.VENOM_BULLET, "Venom Bullet").minPower(0).windUp(12).cooldown(100).range(3, 26).weight(5).recovery(14)
                .tell((b, t, left, total) -> venomTell(n(b), t, left)).run((b, t) -> venom(n(b), t)));
        out.add(Move.builder(NamelessMath.GRAVITY, "Gravity Pressure").minPower(0).windUp(24).cooldown(220).range(0, 28).weight(3).recovery(30)
                .tell((b, t, left, total) -> gravityTell(n(b), t, left)).run((b, t) -> gravity(n(b), t)));
        out.add(Move.builder(NamelessMath.OVERLORD, "Overlord Undead Summoning").minPower(0).windUp(40).cooldown(600).range(0, 48).weight(2).recovery(60)
                .tell((b, t, left, total) -> summonTell(n(b), left)).run((b, t) -> summon(n(b))));
        out.add(Move.builder(NamelessMath.TERROR, "Terror").minPower(0).windUp(24).cooldown(200).range(0, 16).weight(3).recovery(16)
                .tell((b, t, left, total) -> terrorTell(n(b), t, left)).run((b, t) -> terror(n(b), t)));
        out.add(Move.builder(NamelessMath.SPACE_STEP, "Space Step").minPower(0).windUp(10).cooldown(160).range(6, 40).weight(3).recovery(20)
                .tell((b, t, left, total) -> stepTell(n(b), t, left)).run((b, t) -> step(n(b), t)));
        // ---- piece 2: the King of the Dead and the Great Grudge
        out.add(Move.builder(NamelessMath.CURSE_WORD, "Curse Word").minPower(0).windUp(30).cooldown(260).range(0, 30).weight(3).recovery(16)
                .tell((b, t, left, total) -> curseTell(n(b), left)).run((b, t) -> curse(n(b))));
        out.add(Move.builder(NamelessMath.FOUR_ELEMENTS, "Four Elements").minPower(0).windUp(18).cooldown(300).range(0, 28).weight(3).recovery(36)
                .tell((b, t, left, total) -> elementsTell(n(b), t, left)).run((b, t) -> elements(n(b), t)));
        out.add(Move.builder(NamelessMath.DARK_SPEARS, "Dark Spears").minPower(0).windUp(16).cooldown(180).range(3, 30).weight(5).recovery(24)
                .tell((b, t, left, total) -> spearsTell(n(b), t, left)).run((b, t) -> spears(n(b), t)));
        out.add(Move.builder(NamelessMath.GRUDGE_SCYTHE, "Grudge Scythe").minPower(0).windUp(22).cooldown(200).range(0, 10).weight(5).recovery(30)
                .tell((b, t, left, total) -> scytheTell(n(b), t, left)).run((b, t) -> scythe(n(b), t)));
        out.add(Move.builder(NamelessMath.SOUL_DRAIN, "Soul Drain").minPower(0).windUp(20).cooldown(320).range(4, 22).weight(3).recovery(12)
                .tell((b, t, left, total) -> drainTell(n(b), t, left)).run((b, t) -> n(b).startDrain(t, 80)));
        out.add(Move.builder(NamelessMath.NETHERWORLD, "Netherworld Gate").minPower(0).windUp(30).cooldown(340).range(0, 28).weight(3).recovery(30)
                .tell((b, t, left, total) -> pitTell(n(b), t, left)).run((b, t) -> pit(n(b), t)));
        out.add(Move.builder(NamelessMath.GREAT_SPHERE, "Great Grudge Sphere").minPower(0).windUp(50).cooldown(900).range(0, 48).weight(2).recovery(40)
                .tell((b, t, left, total) -> sphereTell(n(b), left)).run((b, t) -> n(b).startSphere()));
        out.add(Move.builder(NamelessMath.DEFILEMENT, "Law of Defilement").minPower(0).windUp(30).cooldown(500).range(0, 48).weight(2).recovery(30)
                .tell((b, t, left, total) -> defileTell(n(b), left)).run((b, t) -> n(b).defile()));
        return out;
    }

    // ================================================================ Bone Fist: a step in and one huge punch on a ring that locks 10 ticks before it lands
    private static void fistTell(NamelessBoss b, LivingEntity t, int left) {
        if (!(b.level() instanceof ServerLevel sl)) return;
        Vec3 aim = b.aim(t, left);
        NamelessFx.puff(sl, NamelessFx.FIST, chest(b), 4, 0.4);
        NamelessFx.ring(sl, NamelessFx.FIST, aim, 2.8, left <= NamelessBoss.FREEZE ? 14 : 8);
    }

    private static void fist(NamelessBoss b, LivingEntity t) {
        if (!(b.level() instanceof ServerLevel sl)) return;
        Vec3 aim = b.aim(t, 0), dir = flat(aim.subtract(b.position()));
        b.clearLock();
        Vec3 stop = ZogratisBoss.groundOrNull(sl, aim.subtract(dir.scale(1.6)));
        if (stop != null && stop.distanceToSqr(b.position()) > 4.0) b.warp(stop);
        b.getLookControl().setLookAt(aim.x, aim.y + 1, aim.z);
        b.swing(InteractionHand.MAIN_HAND);
        NamelessFx.burst(sl, NamelessFx.FIST, aim.add(0, 0.5, 0), 20, 1.0);
        NamelessFx.ring(sl, NamelessFx.FIST, aim, 3.0, 16);
        sl.playSound(null, net.minecraft.core.BlockPos.containing(aim), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 1.4f, 0.7f);
        for (LivingEntity f : b.foesAround(aim, 2.8)) if (b.strike(f, b.base() * 2.6f, false)) b.shove(f, aim, 1.0);
    }

    // ================================================================ Chain Lash: both chains sweep a wide arc, twice (step inside it or back out of it)
    private static void lashTell(NamelessBoss b, LivingEntity t, int left) {
        if (!(b.level() instanceof ServerLevel sl)) return;
        Vec3 aim = b.aim(t, left), dir = flat(aim.subtract(b.position()));
        Vec3 o = b.position().add(0, 0.3, 0);
        for (int s = -1; s <= 1; s += 2) NamelessFx.line(sl, NamelessFx.CHAIN, o, o.add(rotate(dir, Math.toRadians(65 * s)).scale(8.0)), 6);
    }

    private static void lash(NamelessBoss b, LivingEntity t) {
        if (!(b.level() instanceof ServerLevel sl)) return;
        Vec3 aim = b.aim(t, 0), dir = flat(aim.subtract(b.position()));
        b.clearLock();
        for (int i = 0; i < 2; i++) {
            final int k = i;
            b.later(i * 7, () -> {
                b.swing(k == 0 ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND);
                b.getLookControl().setLookAt(aim.x, aim.y + 1, aim.z);
                Vec3 o = b.position().add(0, 1.0, 0);
                NamelessFx.line(sl, NamelessFx.CHAIN, o, o.add(dir.scale(8.0)), 8);
                NamelessFx.burst(sl, NamelessFx.CHAIN, b.position().add(dir.scale(5.0)).add(0, 0.4, 0), 12, 2.0);
                sl.playSound(null, b.blockPosition(), SoundEvents.CHAIN_HIT, SoundSource.HOSTILE, 1.6f, 0.7f);
                for (LivingEntity f : b.cone(b.position(), dir, 8.0, 65.0)) if (b.strike(f, b.base() * 1.5f, false)) b.shove(f, b.position(), 0.6);
            });
        }
    }

    // ================================================================ Hell Blast: three dark-red explosions in a line, one after the other
    private static final double[] BLAST_AT = {5.0, 9.5, 14.0};

    private static void blastTell(NamelessBoss b, LivingEntity t, int left) {
        if (!(b.level() instanceof ServerLevel sl)) return;
        Vec3 aim = b.aim(t, left), dir = flat(aim.subtract(b.position()));
        NamelessFx.puff(sl, NamelessFx.HELL, chest(b), 4, 0.4);
        for (double d : BLAST_AT) NamelessFx.ring(sl, NamelessFx.HELL, b.position().add(dir.scale(d)), 2.8, left <= NamelessBoss.FREEZE ? 12 : 6);
    }

    private static void blast(NamelessBoss b, LivingEntity t) {
        if (!(b.level() instanceof ServerLevel sl)) return;
        Vec3 aim = b.aim(t, 0), dir = flat(aim.subtract(b.position())), origin = b.position();
        b.clearLock();
        b.swing(InteractionHand.MAIN_HAND);
        for (int i = 0; i < BLAST_AT.length; i++) {
            final int k = i;
            b.later(i * 8, () -> {
                Vec3 at = ZogratisBoss.ground(sl, origin.add(dir.scale(BLAST_AT[k])));
                NamelessFx.burst(sl, NamelessFx.HELL, at.add(0, 0.6, 0), 22, 1.2);
                NamelessFx.dark(sl, NamelessFx.HELL, at.add(0, 1.0, 0), 10, 1.0);
                sl.playSound(null, net.minecraft.core.BlockPos.containing(at), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 1.2f, 0.8f);
                for (LivingEntity f : b.foesAround(at, 2.8)) if (b.strike(f, b.base() * 2.0f, true)) b.shove(f, at, 0.8);
            });
        }
    }

    // ================================================================ Venom Bullet: seven bolts in a fan
    private static void venomTell(NamelessBoss b, LivingEntity t, int left) {
        if (!(b.level() instanceof ServerLevel sl)) return;
        Vec3 aim = b.aim(t, left), dir = flat(aim.subtract(b.position()));
        for (int i = 0; i < 7; i += (left <= NamelessBoss.FREEZE ? 1 : 3)) {
            Vec3 d = rotate(dir, Math.toRadians(-36 + 12 * i));
            NamelessFx.line(sl, NamelessFx.VENOM, chest(b), chest(b).add(d.scale(12.0)), 4);
        }
    }

    private static void venom(NamelessBoss b, LivingEntity t) {
        if (!(b.level() instanceof ServerLevel sl)) return;
        Vec3 aim = b.aim(t, 0), dir = flat(aim.subtract(b.position()));
        b.clearLock();
        b.swing(InteractionHand.MAIN_HAND);
        b.getLookControl().setLookAt(aim.x, aim.y + 1, aim.z);
        List<LivingEntity> hit = new ArrayList<>();
        for (int i = 0; i < 7; i++) {
            Vec3 d = rotate(dir, Math.toRadians(-36 + 12 * i));
            NamelessFx.line(sl, NamelessFx.VENOM, chest(b), chest(b).add(d.scale(20.0)), 6);
            for (LivingEntity f : b.lane(b.position(), d, 20.0, 0.8)) if (!hit.contains(f)) hit.add(f);       // one bolt of the fan hurts a foe once
        }
        for (LivingEntity f : hit) if (b.strike(f, b.base() * 1.1f, true)) f.addEffect(new MobEffectInstance(MobEffects.POISON, 80, 1));
        sl.playSound(null, b.blockPosition(), SoundEvents.SPIDER_AMBIENT, SoundSource.HOSTILE, 1.4f, 0.5f);
    }

    private static Vec3 rotate(Vec3 v, double a) { return new Vec3(v.x * Math.cos(a) - v.z * Math.sin(a), 0, v.x * Math.sin(a) + v.z * Math.cos(a)); }

    // ================================================================ Gravity Pressure: a circle of heavy gravity (slow, no jumping) for 3 s
    private static void gravityTell(NamelessBoss b, LivingEntity t, int left) {
        if (!(b.level() instanceof ServerLevel sl)) return;
        Vec3 aim = b.aim(t, left);
        NamelessFx.ring(sl, NamelessFx.GRAVITY, aim, 6.0, left <= NamelessBoss.FREEZE ? 20 : 10);
    }

    private static void gravity(NamelessBoss b, LivingEntity t) {
        if (!(b.level() instanceof ServerLevel sl)) return;
        Vec3 aim = b.aim(t, 0);
        b.clearLock();
        b.startGravity(aim, 60);
        NamelessFx.burst(sl, NamelessFx.GRAVITY, aim.add(0, 0.3, 0), 18, 3.0);
        sl.playSound(null, net.minecraft.core.BlockPos.containing(aim), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 1.2f, 0.5f);
    }

    // ================================================================ Overlord Undead Summoning: rune circles, then the undead rise (4 plus 1 per extra player, never above the cap)
    private static void summonTell(NamelessBoss b, int left) {
        if (!(b.level() instanceof ServerLevel sl)) return;
        NamelessFx.ring(sl, NamelessFx.UNDEAD, b.position(), 4.0 + (40 - left) * 0.1, 12);
        if (left % 8 == 0) NamelessFx.puff(sl, NamelessFx.UNDEAD, chest(b), 6, 0.6);
    }

    private static void summon(NamelessBoss b) {
        if (!(b.level() instanceof ServerLevel sl)) return;
        b.swing(InteractionHand.MAIN_HAND);
        int count = NamelessMath.summonCount(Math.max(1, b.foes(48.0).size()), b.disciples().size(), NamelessConfig.undeadCap());
        int made = count > 0 ? b.summonDisciples(count) : 0;
        NamelessFx.burst(sl, NamelessFx.UNDEAD, b.position().add(0, 0.5, 0), 24, 3.0);
        if (made > 0) b.say("Rise. Serve your king.");
    }

    // ================================================================ Terror: a cone; whoever looks at his eyes sees the dark. Look away.
    private static void terrorTell(NamelessBoss b, LivingEntity t, int left) {
        if (!(b.level() instanceof ServerLevel sl)) return;
        Vec3 aim = b.aim(t, left), dir = flat(aim.subtract(b.position()));
        for (int s = -1; s <= 1; s++) NamelessFx.line(sl, NamelessFx.TERROR, chest(b), chest(b).add(rotate(dir, Math.toRadians(40 * s)).scale(14.0)), 5);
        NamelessFx.puff(sl, NamelessFx.TERROR, chest(b).add(0, 0.5, 0), 3, 0.2);
    }

    private static void terror(NamelessBoss b, LivingEntity t) {
        if (!(b.level() instanceof ServerLevel sl)) return;
        Vec3 aim = b.aim(t, 0), dir = flat(aim.subtract(b.position()));
        b.clearLock();
        b.getLookControl().setLookAt(aim.x, aim.y + 1, aim.z);
        NamelessFx.burst(sl, NamelessFx.TERROR, chest(b).add(dir.scale(2.0)), 24, 2.0);
        sl.playSound(null, b.blockPosition(), SoundEvents.WARDEN_ROAR, SoundSource.HOSTILE, 1.6f, 0.6f);
        Vec3 eyes = b.position().add(0, b.getBbHeight() * 0.85, 0);
        for (LivingEntity f : b.cone(b.position(), dir, 16.0, 40.0)) {
            Vec3 view = f.getViewVector(1.0f), toBoss = eyes.subtract(f.getEyePosition());
            if (toBoss.lengthSqr() < 1e-6 || view.normalize().dot(toBoss.normalize()) < 0.5) continue;      // looking away: nothing happens
            f.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 80, 0, true, false));
            f.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 80, 0, true, false));
        }
    }

    // ================================================================ Space Step: he vanishes and is behind his target; time slows in a small circle round the landing
    /** Where he will stand: 2.6 blocks behind the locked spot, on the side the target faces away from. */
    private static Vec3 behind(Vec3 lockedAt, LivingEntity t) { return lockedAt.subtract(flat(t.getLookAngle()).scale(2.6)); }

    private static void stepTell(NamelessBoss b, LivingEntity t, int left) {
        if (!(b.level() instanceof ServerLevel sl)) return;
        Vec3 at = behind(b.aim(t, left), t);
        NamelessFx.ring(sl, NamelessFx.SPACE, at, 2.2, left <= NamelessBoss.FREEZE ? 12 : 6);
        NamelessFx.dark(sl, NamelessFx.SPACE, b.position().add(0, 1, 0), 4, 0.5);
    }

    private static void step(NamelessBoss b, LivingEntity t) {
        if (!(b.level() instanceof ServerLevel sl)) return;
        Vec3 at = b.aim(t, 0);
        b.clearLock();
        Vec3 land = ZogratisBoss.groundOrNull(sl, behind(at, t));
        if (land == null || !b.warp(land)) return;
        b.getLookControl().setLookAt(t.getX(), t.getEyeY(), t.getZ());
        b.later(5, () -> {
            b.swing(InteractionHand.MAIN_HAND);
            NamelessFx.burst(sl, NamelessFx.SPACE, b.position().add(0, 1, 0), 18, 1.6);
            NamelessFx.ring(sl, NamelessFx.SPACE, b.position(), 5.0, 18);
            for (LivingEntity f : b.foesAround(b.position(), 4.0)) if (b.strike(f, b.base() * 1.7f, false)) b.shove(f, b.position(), 0.7);
            for (LivingEntity f : b.foesAround(b.position(), 5.0)) f.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1, true, false));      // time is slow here
        });
    }

    // ================================================================ Curse Word: one glowing word, shown first, judged one second later ("Kneel": crouch; "Silence": stand still)
    private static void curseTell(NamelessBoss b, int left) {
        if (!(b.level() instanceof ServerLevel sl)) return;
        NamelessFx.puff(sl, NamelessFx.TERROR, chest(b).add(0, 0.8, 0), 3, 0.3);
        if (left % 10 != 0) return;
        String word = b.curseWord == NamelessMath.WORD_KNEEL ? "KNEEL (crouch!)" : "SILENCE (stand still!)";
        for (net.minecraft.server.level.ServerPlayer p : sl.players()) if (p.distanceToSqr(b) < 40.0 * 40.0) p.displayClientMessage(net.minecraft.network.chat.Component.literal(word).withStyle(net.minecraft.ChatFormatting.DARK_RED, net.minecraft.ChatFormatting.BOLD), true);
    }

    private static void curse(NamelessBoss b) {
        if (!(b.level() instanceof ServerLevel sl)) return;
        final int word = b.curseWord;
        b.swing(InteractionHand.MAIN_HAND);
        NamelessFx.burst(sl, NamelessFx.TERROR, chest(b), 16, 1.2);
        b.later(20, () -> {
            for (LivingEntity f : b.foes(30.0)) {
                double dx = f.getX() - f.xOld, dz = f.getZ() - f.zOld;
                if (!NamelessMath.cursed(word, f.isShiftKeyDown(), dx * dx + dz * dz)) continue;
                if (word == NamelessMath.WORD_KNEEL) {
                    f.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 50, 6, true, false));
                    f.addEffect(new MobEffectInstance(MobEffects.JUMP, 50, 128, true, false));
                    b.strike(f, b.base() * 0.9f, true);
                } else {
                    b.strike(f, b.base() * 1.4f, true);
                    f.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 1, true, false));
                }
                NamelessFx.puff(sl, NamelessFx.TERROR, f.position().add(0, 1, 0), 6, 0.4);
            }
        });
    }

    // ================================================================ Four Elements: a wave, stone spikes, wind cutters, a whirlpool, 18 ticks apart, each marked first
    private static void elementsTell(NamelessBoss b, LivingEntity t, int left) {
        if (!(b.level() instanceof ServerLevel sl)) return;
        NamelessFx.ring(sl, NamelessFx.VENOM, b.position(), 9.0, 12);
        if (left <= NamelessBoss.FREEZE) b.aim(t, left);
    }

    private static void elements(NamelessBoss b, LivingEntity t) {
        if (!(b.level() instanceof ServerLevel sl)) return;
        Vec3 aim = b.aim(t, 0), dir = flat(aim.subtract(b.position()));
        b.clearLock();
        b.swing(InteractionHand.MAIN_HAND);
        // 1: the wave (a ring round him)
        b.later(6, () -> {
            NamelessFx.burst(sl, NamelessFx.VENOM, b.position().add(0, 0.6, 0), 24, 4.0);
            NamelessFx.ring(sl, NamelessFx.VENOM, b.position(), 9.0, 24);
            for (LivingEntity f : b.foesAround(b.position(), 9.0)) if (f.distanceToSqr(b) > 6.0 && b.strike(f, b.base() * 1.3f, true)) b.shove(f, b.position(), 1.0);
        });
        // 2: stone spikes in a lane
        b.later(24, () -> {
            for (int i = 1; i <= 4; i++) NamelessFx.burst(sl, NamelessFx.GRAVITY, b.position().add(dir.scale(i * 3.0)).add(0, 0.4, 0), 10, 0.8);
            for (LivingEntity f : b.lane(b.position(), dir, 13.0, 1.6)) b.strike(f, b.base() * 1.5f, false);
        });
        // 3: wind cutters (a fan)
        b.later(42, () -> {
            for (int i = 0; i < 5; i++) {
                Vec3 d = rotate(dir, Math.toRadians(-30 + 15 * i));
                NamelessFx.line(sl, NamelessFx.FIST, chest(b), chest(b).add(d.scale(14.0)), 5);
                for (LivingEntity f : b.lane(b.position(), d, 14.0, 0.7)) b.strike(f, b.base() * 0.8f, true);
            }
        });
        // 4: the whirlpool (a pull, then a hit)
        b.later(60, () -> {
            Vec3 at = aim;
            NamelessFx.ring(sl, NamelessFx.SPACE, at, 4.0, 14);
            for (LivingEntity f : b.foesAround(at, 6.0)) {
                Vec3 to = at.subtract(f.position());
                if (to.lengthSqr() > 0.04) { f.setDeltaMovement(f.getDeltaMovement().add(to.normalize().scale(0.6))); f.hurtMarked = true; }
            }
            b.later(10, () -> { for (LivingEntity f : b.foesAround(at, 3.0)) b.strike(f, b.base() * 1.6f, true); });
        });
    }

    // ================================================================ Dark Spears: eight spears rise round him and fly one by one at where the target stood 8 ticks earlier
    private static void spearsTell(NamelessBoss b, LivingEntity t, int left) {
        if (!(b.level() instanceof ServerLevel sl)) return;
        for (int i = 0; i < 8; i += 2) {
            double a = Math.PI * 2 * i / 8;
            NamelessFx.puff(sl, NamelessFx.HELL, b.position().add(Math.cos(a) * 2.4, 2.2 + 0.2 * (i % 3), Math.sin(a) * 2.4), 2, 0.1);
        }
    }

    private static void spears(NamelessBoss b, LivingEntity t) {
        if (!(b.level() instanceof ServerLevel sl)) return;
        b.swing(InteractionHand.MAIN_HAND);
        for (int i = 0; i < 8; i++) {
            final int k = i;
            b.later(4 + 6 * i, () -> {
                if (!t.isAlive()) return;
                Vec3 spot = t.position();                                                  // the spot is marked now ...
                NamelessFx.ring(sl, NamelessFx.HELL, spot, 1.8, 10);
                double a = Math.PI * 2 * k / 8;
                NamelessFx.line(sl, NamelessFx.HELL, b.position().add(Math.cos(a) * 2.4, 2.4, Math.sin(a) * 2.4), spot.add(0, 0.5, 0), 6);
                b.later(8, () -> {                                                         // ... and hit 8 ticks later
                    NamelessFx.burst(sl, NamelessFx.HELL, spot.add(0, 0.5, 0), 12, 0.8);
                    for (LivingEntity f : b.foesAround(spot, 1.8)) b.strike(f, b.base() * 1.2f, true);
                });
            });
        }
    }

    // ================================================================ Grudge Scythe: three sweeps and a long pull on the chain
    private static void scytheTell(NamelessBoss b, LivingEntity t, int left) {
        if (!(b.level() instanceof ServerLevel sl)) return;
        Vec3 aim = b.aim(t, left), dir = flat(aim.subtract(b.position()));
        NamelessFx.puff(sl, NamelessFx.CHAIN, chest(b).add(dir.scale(1.2)), 4, 0.5);
        NamelessFx.line(sl, NamelessFx.CHAIN, b.position().add(0, 1.0, 0), b.position().add(dir.scale(10.0)).add(0, 1.0, 0), 6);
    }

    private static void scythe(NamelessBoss b, LivingEntity t) {
        if (!(b.level() instanceof ServerLevel sl)) return;
        Vec3 aim = b.aim(t, 0), dir = flat(aim.subtract(b.position()));
        b.clearLock();
        for (int i = 0; i < 3; i++) {
            final int k = i;
            b.later(i * 8, () -> {
                b.swing(k % 2 == 0 ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND);
                NamelessFx.burst(sl, NamelessFx.CHAIN, b.position().add(dir.scale(3.0)).add(0, 1.0, 0), 14, 2.0);
                for (LivingEntity f : b.cone(b.position(), dir, 7.0, 75.0)) if (b.strike(f, b.base() * 1.3f, true)) b.shove(f, b.position(), 0.5);
            });
        }
        b.later(28, () -> {                                                                // the long pull on the chain
            NamelessFx.line(sl, NamelessFx.CHAIN, b.position().add(0, 1.0, 0), b.position().add(dir.scale(12.0)).add(0, 1.0, 0), 10);
            for (LivingEntity f : b.lane(b.position(), dir, 12.0, 1.4)) {
                Vec3 to = b.position().subtract(f.position());
                if (to.lengthSqr() > 0.04) { f.setDeltaMovement(f.getDeltaMovement().add(to.normalize().scale(1.1))); f.hurtMarked = true; }
                b.strike(f, b.base() * 1.4f, false);
            }
        });
    }

    // ================================================================ Soul Drain: the beam itself is the state of the boss (startDrain); this is its telegraph
    private static void drainTell(NamelessBoss b, LivingEntity t, int left) {
        if (!(b.level() instanceof ServerLevel sl)) return;
        NamelessFx.line(sl, NamelessFx.GRUDGE, chest(b), t.position().add(0, t.getBbHeight() * 0.6, 0), 6);
    }

    // ================================================================ Netherworld Gate: a flat black disc that pulls for 3 s and then closes
    private static void pitTell(NamelessBoss b, LivingEntity t, int left) {
        if (!(b.level() instanceof ServerLevel sl)) return;
        Vec3 aim = b.aim(t, left);
        NamelessFx.ring(sl, NamelessFx.GRAVITY, aim, 3.4, left <= NamelessBoss.FREEZE ? 16 : 8);
        NamelessFx.dark(sl, NamelessFx.GRAVITY, aim.add(0, 0.2, 0), 4, 1.2);
    }

    private static void pit(NamelessBoss b, LivingEntity t) {
        Vec3 aim = b.aim(t, 0);
        b.clearLock();
        b.startPit(aim, 60);
    }

    // ================================================================ Great Grudge Sphere and Law of Defilement: telegraphs (the states live in the boss)
    private static void sphereTell(NamelessBoss b, int left) {
        if (!(b.level() instanceof ServerLevel sl)) return;
        NamelessFx.puff(sl, NamelessFx.GRUDGE, b.position().add(0, b.getBbHeight() + 1.5, 0), 4, 0.8);
        if (left % 10 == 0) NamelessFx.ring(sl, NamelessFx.GRUDGE, b.position(), 10.0 - left * 0.1, 16);
    }

    private static void defileTell(NamelessBoss b, int left) {
        if (!(b.level() instanceof ServerLevel sl)) return;
        for (var d : b.disciples()) NamelessFx.line(sl, NamelessFx.GRUDGE, d.position().add(0, 1, 0), chest(b), 3);
    }
}
