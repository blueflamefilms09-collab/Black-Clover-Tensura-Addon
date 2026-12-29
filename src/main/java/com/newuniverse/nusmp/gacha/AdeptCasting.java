package com.newuniverse.nusmp.gacha;

import com.newuniverse.nusmp.NUConfig;
import com.newuniverse.nusmp.skill.rules.TidecallerRules;
import com.newuniverse.nusmp.vfx.VfxShape;
import com.newuniverse.nusmp.vfx.VfxSpawn;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;
import java.util.List;

/**
 * Why (6.16.0): the Wavecaller Adept follower casts its own set in fights ({@link FollowerCastRules} picks the move). Same moves and effects as the player's Tidecaller's Dominion, but the damage is the
 * follower's own, there is no magicule price and each move is slower. Never touches players or other followers. Worst case per cast (one per 40 ticks per follower): one entity query within 18 blocks
 * capped at {@link FollowerCastRules#MAX_FOES} foes, that many damage calls, at most {@link FollowerCastRules#MAX_PACKETS} effect packets. Behind the server setting {@code followerCasting}.
 */
final class AdeptCasting {
    private AdeptCasting() {}

    static boolean enabled(GachaFollowerEntity f) { return NUConfig.FOLLOWER_CASTING.get() && NUConfig.ADEPT_ENABLED.get() && f.cardInfo().id().equals("tidecaller"); }

    /** Foes near a point, nearest first, never players or followers. */
    static List<LivingEntity> foes(GachaFollowerEntity f, Vec3 centre, double r) { return foes(f, centre, r, null); }

    /** The same with the creature it fights, monster or not. */
    private static List<LivingEntity> foes(GachaFollowerEntity f, Vec3 centre, double r, LivingEntity aim) {
        AABB box = new AABB(centre, centre).inflate(r);
        return f.level().getEntitiesOfClass(LivingEntity.class, box, e -> e != f && e.isAlive() && !(e instanceof Player) && !(e instanceof GachaFollowerEntity) && (e == aim || e instanceof Enemy))
                .stream().sorted(Comparator.comparingDouble(e -> e.distanceToSqr(centre))).limit(FollowerCastRules.MAX_FOES).toList();
    }

    /** Casts {@code mode} at {@code target} (owner is the player it walks with). */
    static void cast(GachaFollowerEntity f, Player owner, LivingEntity target, int mode) {
        if (!(f.level() instanceof ServerLevel level)) return;
        double scale = NUConfig.ADEPT_DAMAGE_SCALE.get();
        double d = FollowerCastRules.damage(mode, f.hitDamage(), scale);
        Vec3 hand = f.getEyePosition().add(0, -0.3, 0), at = target.getBoundingBox().getCenter();
        switch (mode) {
            case TidecallerRules.LASH -> {
                hit(f, target, d); soak(target);
                fx(level, VfxShape.WAVE_LASH, hand, at, 14);
            }
            case TidecallerRules.BARRIER -> {
                com.newuniverse.nusmp.skill.KitEngine.ward(owner, TidecallerRules.barrierAbsorb(false));
                owner.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 60, 0, false, true));
                com.newuniverse.nusmp.skill.KitEngine.ward(f, TidecallerRules.barrierAbsorb(false));
                fx(level, VfxShape.WAVE_BARRIER, owner.position(), owner.position(), 40);
            }
            case TidecallerRules.DASH -> {
                Vec3 dir = at.subtract(f.position());
                if (dir.lengthSqr() > 1.0) { dir = dir.normalize(); f.setDeltaMovement(dir.x * 1.2, 0.2, dir.z * 1.2); f.hurtMarked = true; }
                fx(level, VfxShape.WAVE_DASH, f.position().add(0, 1, 0), at, 14);
            }
            case TidecallerRules.MAELSTROM -> {
                for (LivingEntity foe : foes(f, at, 5.0, target)) {
                    hit(f, foe, d); soak(foe);
                    Vec3 pull = at.subtract(foe.position());
                    if (pull.lengthSqr() > 0.04) { Vec3 n = pull.normalize(); foe.setDeltaMovement(foe.getDeltaMovement().add(n.x * 0.6, 0.1, n.z * 0.6)); foe.hurtMarked = true; }
                }
                fx(level, VfxShape.WAVE_MAELSTROM, at, at, 40);
            }
            case TidecallerRules.TSUNAMI -> {
                Vec3 flat = new Vec3(at.x - f.getX(), 0, at.z - f.getZ());
                flat = flat.lengthSqr() < 1e-4 ? new Vec3(0, 0, 1) : flat.normalize();
                Vec3 end = f.position().add(flat.scale(TidecallerRules.range(TidecallerRules.TSUNAMI, false)));
                for (LivingEntity foe : foes(f, f.position().add(flat.scale(7)), 7.0, target)) {
                    hit(f, foe, d); soak(foe);
                    foe.setDeltaMovement(foe.getDeltaMovement().add(flat.x, 0.35, flat.z)); foe.hurtMarked = true;
                }
                fx(level, VfxShape.WAVE_TSUNAMI, f.position().add(flat), end, 24);
            }
            default -> {
                int sent = 0;
                for (LivingEntity foe : foes(f, f.position(), TidecallerRules.range(TidecallerRules.SALVO, false), target)) {
                    if (sent >= FollowerCastRules.MAX_PACKETS - 1) break;
                    if (!f.hasLineOfSight(foe)) continue;
                    hit(f, foe, d);
                    fx(level, VfxShape.WAVE_PEARL, hand, foe.getBoundingBox().getCenter(), 10);
                    sent++;
                }
            }
        }
        level.playSound(null, f.blockPosition(), mode == TidecallerRules.TSUNAMI ? SoundEvents.GENERIC_SPLASH : SoundEvents.BUBBLE_COLUMN_BUBBLE_POP, SoundSource.NEUTRAL, 1.0f, 0.8f);
    }

    private static void hit(GachaFollowerEntity f, LivingEntity foe, double dmg) {
        if (!(dmg > 0)) return;
        foe.invulnerableTime = 0;      // as in KitEngine.deal: no hit is swallowed
        foe.hurt(f.damageSources().mobAttack(f), (float) dmg);
        foe.invulnerableTime = 0;
    }

    private static void soak(LivingEntity e) { e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 50, 1, false, true)); }

    private static void fx(ServerLevel level, VfxShape shape, Vec3 from, Vec3 to, int ticks) {
        try {
            VfxSpawn.send(level, shape, from, to, 0xFF4FC3E8, ticks, 1.0f);
        } catch (RuntimeException | LinkageError ignored) {
            // cosmetic only
        }
    }
}
