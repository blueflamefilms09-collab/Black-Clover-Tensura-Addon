package com.newuniverse.nusmp.skill;

import com.newuniverse.nusmp.NUConfig;
import com.newuniverse.nusmp.skill.rules.Tier;
import com.newuniverse.nusmp.skill.rules.WaveLashRules;
import com.newuniverse.nusmp.vfx.VfxShape;
import com.newuniverse.nusmp.vfx.VfxSpawn;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Wave Lash (Wavecaller Adept, the prototype of the follower skills, docs/gacha/follower_skills_spec.md): press and a whip of water cracks out of the hand and strikes what you look at:
 * full damage and a shove along the whip to the target, half damage to a few creatures near the impact, everyone it touches soaked (Slowness). Server decides everything (aim, damage,
 * cost, cooldown); the client only draws the {@code WAVE_LASH} effect. Worst case per cast: {@link WaveLashRules#MAX_TARGETS} damage calls and ONE effect packet (budgeted, nearby players only).
 * The server setting {@code wavelash.enabled = false} makes it refuse. An Extra skill; the follower's own unique (Tidecaller's Dominion) will hold it as an active later.
 */
public class WaveLashSkill extends NUSkill {
    static final SkillText TEXT = SkillText.of("wave_lash", "Wave Lash",
            "A whip of living water cracks from your hand and strikes what you look at: full damage and a shove to the target, half damage to those beside it, and everything it touches is soaked and slowed. Mastery strengthens the lash and lengthens its reach.");

    public WaveLashSkill() { super(SkillType.EXTRA, TEXT, false); }

    @Override
    public void onPressed(ManasSkillInstance instance, LivingEntity entity, int slot, int mode) {
        if (!(entity instanceof ServerPlayer player) || !player.isAlive()) return;
        if (!NUConfig.WAVE_LASH_ENABLED.get()) { SkillUtil.fail(player, SkillMsg.t("wave_lash.off", "Wave Lash is switched off on this server.")); return; }
        if (instance.onCoolDown(mode)) { SkillUtil.fail(player, SkillMsg.t("wave_lash.cooldown", "Wave Lash is on cooldown.")); return; }
        if (!pay(instance, player, mode, NUConfig.WAVE_LASH_MAGICULE_COST.get())) return;

        boolean hit = lash(this, instance, player);
        cooldown(instance, mode, NUConfig.WAVE_LASH_COOLDOWN.get());
        grow(instance, player, WaveLashRules.masteryGain(hit));
    }

    /** The lash itself: aim, damage, splash, soak, shove, effect. Returns whether it hit something. */
    static boolean lash(NUSkill owner, ManasSkillInstance instance, ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Tier tier = owner.tier(instance, player);
        double range = WaveLashRules.range(tier);
        Vec3 start = player.getEyePosition();
        Vec3 wall = DMUtil.lookPoint(player, range);
        AABB box = player.getBoundingBox().expandTowards(wall.subtract(start)).inflate(1.0);
        EntityHitResult hit = ProjectileUtil.getEntityHitResult(level, player, start, wall, box,
                e -> e instanceof LivingEntity le && SkillTargets.isAimable(player, le));
        Vec3 impact = hit != null ? hit.getLocation() : wall;
        LivingEntity target = hit != null ? (LivingEntity) hit.getEntity() : null;

        Vec3 hand = start.add(player.getViewVector(1.0F).scale(0.7)).add(0, -0.3, 0);
        try {
            VfxSpawn.send(level, VfxShape.WAVE_LASH, hand, impact, 0xFF4FC3E8, 14, 1.0f);
        } catch (RuntimeException | LinkageError ignored) {
            // cosmetic only: a closed connection must not break the cast
        }
        SkillFx.sound(level, player.position(), SoundEvents.PLAYER_SPLASH, 0.9F, 1.5F);

        boolean hitSomething = false;
        if (target == null) return false;
        double mastery = masteryFrac(instance);
        double dmg = WaveLashRules.damage(NUConfig.WAVE_LASH_DAMAGE.get(), tier);
        Vec3 along = impact.subtract(start);
        if (along.lengthSqr() > 1e-6) along = along.normalize();
        hitSomething = SkillDamage.hit(player, target, dmg, mastery, SkillDamage.Kind.MAGIC, instance) > 0f;
        soak(target, tier, along, true);
        int budget = WaveLashRules.MAX_TARGETS - 1;
        for (LivingEntity other : SkillTargets.foes(player, target.position(), WaveLashRules.splashRadius(tier))) {
            if (other == target) continue;
            if (budget-- <= 0) break;
            if (SkillDamage.hit(player, other, dmg * WaveLashRules.splashShare(), mastery, SkillDamage.Kind.MAGIC, instance) > 0f) {
                soak(other, tier, along, false);
                hitSomething = true;
            }
        }
        return hitSomething;
    }

    private static void soak(LivingEntity e, Tier tier, Vec3 along, boolean shove) {
        e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, WaveLashRules.soakTicks(tier), 1, false, true));
        if (shove) {
            double k = WaveLashRules.knockback(tier);
            e.setDeltaMovement(e.getDeltaMovement().add(along.x * k, 0.12, along.z * k));
            e.hurtMarked = true;
        }
    }
}
