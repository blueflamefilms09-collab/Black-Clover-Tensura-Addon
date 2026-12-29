package com.newuniverse.nusmp.skill;

import com.newuniverse.nusmp.balance.BalanceLaw;
import com.newuniverse.nusmp.quests.NusmpEvents;
import com.newuniverse.nusmp.skill.ofa.OfaRules;
import com.newuniverse.nusmp.star.StarGame;
import com.newuniverse.nusmp.vfx.VfxPayload;
import com.newuniverse.nusmp.vfx.VfxShape;
import com.newuniverse.nusmp.vfx.VfxSpawn;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Blackwhip, the first quirk (opens at 10% mastery): tap a foe to pull it, a block to grapple, a friend to save them; hold to strike in front; sneak and press to hold one foe.
 * Not built yet: swinging, Hold Together, the evolved six whips. A press is at most one search and {@value OfaRules#WHIP_MOST} foes; a hold is one look-up a tick for its holder.
 */
public final class OfaWhip {
    private OfaWhip() {}

    private static final String HOLD = "nusmp_ofa_hold", UNTIL = "nusmp_ofa_hold_until", HOLD_REST = "OfaHoldRest";
    /** No fall damage until this game time (after a grapple or a save). */
    public static final String GRACE = "nusmp_ofa_grace";

    private static int range(ManasSkillInstance inst, ServerPlayer p) { return inst.isMastered(p) ? 24 : 12; }

    private static boolean low(ServerPlayer p) { return p.getHealth() < p.getMaxHealth() * 0.3f; }

    private static boolean friend(ServerPlayer p, LivingEntity e) {
        return e != p && (e.isAlliedTo(p) || SkillTargets.isOwnedBy(e, p.getUUID()));
    }

    /** A tap: a friend in the crosshair first, then a foe, then a block. */
    static void tap(ManasSkillInstance inst, ServerPlayer p) {
        if (inst.onCoolDown(1)) return;
        int range = range(inst, p);
        Vec3 eye = p.getEyePosition(), look = p.getViewVector(1f);
        LivingEntity mate = SkillTargets.lookAlly(p, range);
        if (mate != null && friend(p, mate) && p.hasLineOfSight(mate)) { save(inst, p, mate); OneForAllSkill.pose(p, "ofa_whip"); return; }
        LivingEntity foe = SkillTargets.lookFoe(p, range);
        if (foe != null && p.hasLineOfSight(foe)) { pull(inst, p, foe); OneForAllSkill.pose(p, "ofa_whip"); return; }
        BlockHitResult hit = p.level().clip(new ClipContext(eye, eye.add(look.scale(range)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
        if (hit.getType() != HitResult.Type.BLOCK) { SkillUtil.fail(p, SkillMsg.t("ofa.whip_none", "Nothing for the whip to catch.")); return; }
        if (!pay(inst, p, 40)) return;                                                    // shortcut: one throw toward the block, not a rope to swing on; the Swing replaces this
        Vec3 to = hit.getLocation().subtract(p.position());
        p.setDeltaMovement(to.normalize().scale(Math.min(2.0, 0.6 + to.length() * 0.06)).add(0, 0.25, 0));
        p.hurtMarked = true;
        grace(p);
        OneForAllSkill.pose(p, "ofa_whip");
        whip(p, OfaRules.FX_WHIP, hit.getLocation(), null, 10);
        done(inst, p, 20);
    }

    /** Held 0.6 s: every whip strikes what is in front. */
    static void strike(ManasSkillInstance inst, ServerPlayer p) {
        if (inst.onCoolDown(1)) return;
        var seen = SkillTargets.foesInCone(p, range(inst, p), 0.6);
        seen.removeIf(e -> !p.hasLineOfSight(e));
        if (seen.isEmpty()) { SkillUtil.fail(p, SkillMsg.t("ofa.whip_none", "Nothing for the whip to catch.")); return; }
        if (!pay(inst, p, 200)) return;
        int n = Math.min(seen.size(), OfaRules.whips(inst.isMastered(p)));
        for (int i = 0; i < n; i++) {
            LivingEntity foe = seen.get(i);
            if (cut(foe)) continue;
            SkillDamage.hit(p, foe, 2 * (low(p) ? 1.15 : 1), NUSkill.masteryFrac(inst), SkillDamage.Kind.ATTACK, inst);
            whip(p, OfaRules.FX_WHIP, foe.getBoundingBox().getCenter(), foe, 8);
        }
        OneForAllSkill.pose(p, "ofa_lash");
        done(inst, p, 80);
    }

    private static void pull(ManasSkillInstance inst, ServerPlayer p, LivingEntity foe) {
        if (!pay(inst, p, 200)) return;
        if (!cut(foe)) {
            SkillDamage.hit(p, foe, 2 * (low(p) ? 1.15 : 1), NUSkill.masteryFrac(inst), SkillDamage.Kind.ATTACK, inst);
            if (!BalanceLaw.isBoss(foe)) {
                Vec3 to = p.position().subtract(foe.position());
                foe.setDeltaMovement(to.normalize().scale(Math.min(1.6, to.length() * 0.18)).add(0, 0.35, 0));
                foe.hurtMarked = true;
            }
            whip(p, inst.isMastered(p) ? OfaRules.FX_WHIP3 : OfaRules.FX_WHIP, foe.getBoundingBox().getCenter(), foe, 14);
        }
        done(inst, p, 80);
    }

    /** Sneak and press: one foe stands still. The mod's control law holds: shared rest, shorter each time, bosses 1 s. */
    static void hold(ManasSkillInstance inst, ServerPlayer p) {
        long now = p.level().getGameTime();
        if (inst.getOrCreateTag().getLong(HOLD_REST) > now) { SkillUtil.fail(p, SkillMsg.t("ofa.hold_rest", "The hold is still resting.")); return; }
        LivingEntity foe = SkillTargets.lookFoe(p, range(inst, p));
        if (foe == null || !p.hasLineOfSight(foe)) { SkillUtil.fail(p, SkillMsg.t("ofa.whip_none", "Nothing for the whip to catch.")); return; }
        if (!BalanceLaw.beginControl(p)) { SkillUtil.fail(p, SkillMsg.t("ofa.hold_rest", "The hold is still resting.")); return; }
        if (!pay(inst, p, 400)) return;
        inst.getOrCreateTag().putLong(HOLD_REST, now + 300);
        OneForAllSkill.pose(p, "ofa_hold");
        if (!cut(foe)) {
            int ticks = BalanceLaw.controlTicks(foe, 60);
            if (low(p)) ticks /= 2;
            foe.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, ticks, 6), p);
            p.getPersistentData().putInt(HOLD, foe.getId());
            p.getPersistentData().putLong(UNTIL, now + ticks);
            whip(p, inst.isMastered(p) ? OfaRules.FX_WHIP3 : OfaRules.FX_WHIP, foe.getBoundingBox().getCenter(), foe, ticks);
        }
        done(inst, p, 20);
    }

    /** Every tick from the holder: the held foe does not walk or jump off. A teleport (too far), death or time ends it. */
    public static void tick(ServerPlayer p) {
        var data = p.getPersistentData();
        if (!data.contains(UNTIL)) return;
        long left = data.getLong(UNTIL) - p.level().getGameTime();
        if (left > 0 && left <= 60 && p.isAlive() && p.level().getEntity(data.getInt(HOLD)) instanceof LivingEntity foe && foe.isAlive() && foe.distanceToSqr(p) < 30 * 30) {
            foe.setDeltaMovement(0, Math.min(0, foe.getDeltaMovement().y), 0);
            foe.hurtMarked = true;
        } else {
            data.remove(HOLD);
            data.remove(UNTIL);
        }
    }

    private static void save(ManasSkillInstance inst, ServerPlayer p, LivingEntity friend) {
        if (friend.isShiftKeyDown()) { SkillUtil.fail(p, SkillMsg.t("ofa.save_no", "They are sneaking: they do not want to be caught.")); return; }
        if (!pay(inst, p, 200)) return;
        boolean falling = friend.fallDistance > 3;
        whip(p, OfaRules.FX_WHIP, friend.getBoundingBox().getCenter(), null, 10);
        friend.stopRiding();
        friend.teleportTo(p.getX(), p.getY(), p.getZ());                                  // where you stand is always room enough
        friend.setDeltaMovement(Vec3.ZERO);
        friend.fallDistance = 0;
        friend.hurtMarked = true;
        if (falling) NusmpEvents.fire(p, "ofa.deed", "save");
        done(inst, p, 80);
    }

    private static boolean cut(LivingEntity foe) { return foe instanceof ServerPlayer o && StarGame.antiMagicSource(o); }

    private static void grace(ServerPlayer p) { p.getPersistentData().putLong(GRACE, p.level().getGameTime() + 100); }

    private static boolean pay(ManasSkillInstance inst, ServerPlayer p, double cost) { return NUSkill.pay(inst, p, 1, cost); }

    private static void done(ManasSkillInstance inst, ServerPlayer p, int rest) {
        NUSkill.cooldown(inst, 1, rest);
        NusmpEvents.fire(p, "ofa.deed", "whip");
        NUSkill.grow(inst, p, 1);
    }

    /** Drawn from the holder's body to {@code to}; with a {@code foe}, its id rides in the size field so the far end follows it. */
    private static void whip(ServerPlayer p, int phase, Vec3 to, LivingEntity foe, int ticks) {
        VfxSpawn.send(p.serverLevel(), new VfxPayload(VfxShape.ONE_FOR_ALL.ordinal(), p.position(), to, 0xFF4FE0C8, ticks, foe == null ? 0f : foe.getId(), p.getId(), phase));
    }
}
