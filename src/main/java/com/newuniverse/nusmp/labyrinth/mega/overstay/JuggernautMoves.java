package com.newuniverse.nusmp.labyrinth.mega.overstay;

import com.newuniverse.nusmp.entity.zogratis.Move;
import com.newuniverse.nusmp.entity.zogratis.PowerCurve;
import com.newuniverse.nusmp.entity.zogratis.Tells;
import com.newuniverse.nusmp.entity.zogratis.ZogratisBoss;
import com.newuniverse.nusmp.vfx.VfxShape;
import com.newuniverse.nusmp.vfx.VfxSpawn;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.phys.Vec3;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Why: seven of the Juggernaut's eight moves (the eighth, the Rebirth Shell, is a phase of {@link JuggernautBoss}). Each shows itself first and has an answer: Rend (block, step back), Antibody Mark
 * (break the line of sight), Charge (side step), Ash Stomp (jump), Wall Crawl (turn round), Spine Shot (cover), Immune Frenzy (survive, then punish the three seconds it rests). Damage is a share of the
 * floor's hit. Worst case per use: Rend 3 foe queries, Charge 8, Stomp 1, Crawl 1, Spine 1 query and 5 line checks, Frenzy their sum; no entity spawned, no block changed.
 */
final class JuggernautMoves {
    private JuggernautMoves() {}

    static final String REND = "rend", MARK = "antibody_mark", CHARGE = "charge", STOMP = "ash_stomp", CRAWL = "wall_crawl", SPINE = "spine_shot", FRENZY = "immune_frenzy";
    static final double CHARGE_LENGTH = 16.0, STOMP_RADIUS = 5.0;

    static List<Move> build() {
        return List.of(
                move(REND, "Rend", 8, 60, 0, 4.5, 6, 10).tell((b, t, left, total) -> claws(b, left)).run((b, t) -> rend(j(b))),
                move(MARK, "Antibody Mark", 12, 300, 0, 28, 3, 6).tell(JuggernautMoves::markTell).run((b, t) -> mark(j(b), t)),
                move(CHARGE, "Charge", 14, 120, 5, 18, 6, 14).tell(JuggernautMoves::chargeTell).run((b, t) -> charge(j(b), t)),
                move(STOMP, "Ash Stomp", 12, 160, 0, 6, 4, 14).tell((b, t, left, total) -> ring(b, STOMP_RADIUS)).run((b, t) -> stomp(j(b))),
                move(CRAWL, "Wall Crawl", 10, 200, 6, 40, 4, 12).tell((b, t, left, total) -> ring(b, 1.5)).run((b, t) -> crawl(j(b), t)),
                move(SPINE, "Spine Shot", 16, 180, 8, 32, 4, 20).tell((b, t, left, total) -> spineTell(j(b), left)).run((b, t) -> spine(j(b))),
                move(FRENZY, "Immune Frenzy", 16, 400, 0, 18, 8, 100).ultimate().tell(JuggernautMoves::frenzyTell).run((b, t) -> frenzy(j(b), t)));
    }

    /** The wind-up and the cooldown are the ticks the player sees: the framework's factors of a boss at full power are taken out here. */
    private static Move.Builder move(String id, String label, int windUp, int cooldown, double min, double max, int weight, int recovery) {
        PowerCurve.Tuning full = PowerCurve.tuning(PowerCurve.FULL);
        return Move.builder(id, label).minPower(0).windUp((int) Math.round(windUp / full.windUpMultiplier())).cooldown((int) Math.round(cooldown / full.cooldownMultiplier()))
                .range(min, max).weight(weight).recovery(recovery);
    }

    private static JuggernautBoss j(ZogratisBoss b) { return (JuggernautBoss) b; }

    private static Vec3 flat(Vec3 v) {
        Vec3 f = new Vec3(v.x, 0, v.z);
        return f.lengthSqr() < 1.0e-6 ? new Vec3(0, 0, 1) : f.normalize();
    }

    private static void sound(ZogratisBoss b, SoundEvent s, float pitch) { b.level().playSound(null, b.blockPosition(), s, SoundSource.HOSTILE, 1.6f, pitch); }

    private static boolean first(int left, int total) { return left >= total - 3; }

    // ---------------------------------------------------------------- the warnings
    private static void ring(ZogratisBoss b, double radius) { if (b.level() instanceof ServerLevel sl) Tells.ring(sl, b.position(), radius, JuggernautBoss.RED); }

    private static void claws(ZogratisBoss b, int left) {
        if (!(b.level() instanceof ServerLevel sl)) return;
        Vec3 f = flat(b.getLookAngle()), side = new Vec3(-f.z, 0, f.x), at = b.position().add(0, 1.4, 0);
        Tells.gather(sl, at.add(side.scale(1.2)), 0.3, JuggernautBoss.RED, 4);
        Tells.gather(sl, at.subtract(side.scale(1.2)), 0.3, JuggernautBoss.RED, 4);
        if (left < 4) sound(b, SoundEvents.IRON_GOLEM_ATTACK, 0.7f);
    }

    private static void markTell(ZogratisBoss b, LivingEntity t, int left, int total) {
        if (!(b.level() instanceof ServerLevel sl)) return;
        if (first(left, total)) VfxSpawn.sendFollowing(sl, VfxShape.JUG_ANTIBODY_RING, t, t.position().add(0, 1, 0), 0xFF000000 | JuggernautBoss.RED, total + 6, 2.5f);
        Tells.line(sl, b.getEyePosition(), t.getEyePosition(), JuggernautBoss.RED);
    }

    private static void chargeTell(ZogratisBoss b, LivingEntity t, int left, int total) {
        if (!(b.level() instanceof ServerLevel sl)) return;
        Vec3 dir = flat(j(b).aim(t, left).subtract(b.position())), side = new Vec3(-dir.z, 0, dir.x), at = b.position().add(0, 0.15, 0);
        Tells.line(sl, at.add(side), at.add(side).add(dir.scale(CHARGE_LENGTH)), JuggernautBoss.RED);
        Tells.line(sl, at.subtract(side), at.subtract(side).add(dir.scale(CHARGE_LENGTH)), JuggernautBoss.RED);
        if (first(left, total)) sound(b, SoundEvents.RAVAGER_ROAR, 1.3f);
    }

    private static void spineTell(JuggernautBoss b, int left) {
        if (!(b.level() instanceof ServerLevel sl)) return;
        LivingEntity far = farthest(b);
        if (far == null) return;
        Tells.line(sl, b.position().add(0, 2.6, 0), b.aim(far, left).add(0, 1, 0), JuggernautBoss.BONE);
        Tells.gather(sl, b.position().add(0, 3.0, 0), 0.6, JuggernautBoss.BONE, 6);
    }

    private static void frenzyTell(ZogratisBoss b, LivingEntity t, int left, int total) {
        if (!(b.level() instanceof ServerLevel sl)) return;
        Tells.gather(sl, b.position().add(0, 1.6, 0), 1.4, JuggernautBoss.RED, 16);
        ring(b, 3.0);
        if (first(left, total)) sound(b, SoundEvents.WARDEN_ROAR, 1.4f);
    }

    // ---------------------------------------------------------------- the blows
    /** The dungeon's hit ceiling holds for each blow; the short invulnerability after one is lifted so that a flurry is a flurry. */
    private static void blow(JuggernautBoss b, LivingEntity f, float share) {
        f.invulnerableTime = 0;
        b.strike(f, b.hit() * share, false);
    }

    static void rend(JuggernautBoss b) {
        for (int i = 0; i < 3; i++) {
            b.later(i * 6, () -> {
                if (!(b.level() instanceof ServerLevel sl)) return;
                Vec3 dir = flat(b.getLookAngle());
                sound(b, SoundEvents.PLAYER_ATTACK_SWEEP, 0.6f);
                Tells.burst(sl, b.position().add(dir.scale(2)).add(0, 1.2, 0), JuggernautBoss.RED, 10);
                for (LivingEntity f : b.foes(4.5)) if (flat(f.position().subtract(b.position())).dot(dir) > 0.3) blow(b, f, 0.6f);
            });
        }
    }

    private static void mark(JuggernautBoss b, LivingEntity t) {
        if (!b.hasLineOfSight(t)) return;                                                   // behind cover it finds nobody
        b.mark(t);
        t.addEffect(new MobEffectInstance(MobEffects.GLOWING, 200, 0, false, false, true));
        sound(b, SoundEvents.WARDEN_SONIC_CHARGE, 1.6f);
    }

    private static void charge(JuggernautBoss b, LivingEntity t) {
        Vec3 step = flat(b.aim(t, 0).subtract(b.position())).scale(CHARGE_LENGTH / 8);
        Set<Integer> struck = new HashSet<>();
        sound(b, SoundEvents.RAVAGER_STEP, 0.6f);
        for (int i = 0; i < 8; i++) {
            b.later(i, () -> {
                b.move(MoverType.SELF, step);
                for (LivingEntity f : b.foesAround(b.position(), 2.4)) {
                    if (!struck.add(f.getId())) continue;
                    blow(b, f, 1.2f);
                    f.knockback(1.0, -step.x, -step.z);
                }
            });
        }
    }

    private static void stomp(JuggernautBoss b) {
        if (!(b.level() instanceof ServerLevel sl)) return;
        JuggernautBoss.ash(sl, b.position(), (float) STOMP_RADIUS);
        sound(b, SoundEvents.GENERIC_EXPLODE.value(), 0.6f);
        for (LivingEntity f : b.foes(STOMP_RADIUS)) {
            if (!f.onGround()) continue;                                                    // jumped over it
            blow(b, f, 0.8f);
            f.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 1));
        }
    }

    private static void crawl(JuggernautBoss b, LivingEntity t) {
        if (!(b.level() instanceof ServerLevel sl)) return;
        Vec3 behind = ZogratisBoss.groundOrNull(sl, t.position().subtract(flat(t.getLookAngle()).scale(2.6)));
        if (behind == null || !sl.noCollision(b, b.getBoundingBox().move(behind.subtract(b.position())))) return;
        JuggernautBoss.ash(sl, b.position(), 2.5f);
        b.teleportTo(behind.x, behind.y, behind.z);
        b.getNavigation().stop();
        JuggernautBoss.ash(sl, behind, 2.5f);
        sound(b, SoundEvents.SPIDER_STEP, 0.5f);
        b.later(10, () -> {
            for (LivingEntity f : b.foes(3.6)) blow(b, f, 0.6f);
            sound(b, SoundEvents.PLAYER_ATTACK_SWEEP, 0.5f);
        });
    }

    private static LivingEntity farthest(JuggernautBoss b) {
        LivingEntity best = null;
        for (LivingEntity f : b.foes(32.0)) if (best == null || b.distanceToSqr(f) > b.distanceToSqr(best)) best = f;
        return best;
    }

    private static void spine(JuggernautBoss b) {
        LivingEntity far = farthest(b);
        if (far == null) return;
        Vec3[] at = {b.aim(far, 0)};                                                        // each spike flies to where its victim stood four ticks ago: cover or a run to the side saves
        for (int i = 0; i < 5; i++) {
            b.later(i * 4, () -> {
                if (!(b.level() instanceof ServerLevel sl) || !far.isAlive() || far.level() != sl) return;
                Tells.line(sl, b.position().add(0, 2.8, 0), at[0].add(0, 1, 0), JuggernautBoss.BONE);
                Tells.burst(sl, at[0].add(0, 1, 0), JuggernautBoss.BONE, 6);
                sound(b, SoundEvents.SKELETON_SHOOT, 0.7f);
                if (far.position().distanceToSqr(at[0]) < 0.8 && b.hasLineOfSight(far)) blow(b, far, 0.35f);
                at[0] = far.position();
            });
        }
    }

    private static void frenzy(JuggernautBoss b, LivingEntity t) {
        rend(b);
        b.later(14, () -> b.aim(t, Integer.MAX_VALUE));
        b.later(20, () -> charge(b, t));
        b.later(40, () -> stomp(b));
    }
}
