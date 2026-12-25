package com.newuniverse.nusmp.skill;

import com.newuniverse.nusmp.NUGameRules;
import com.newuniverse.nusmp.balance.BalanceLaw;
import com.newuniverse.nusmp.quests.NusmpEvents;
import com.newuniverse.nusmp.skill.ofa.OfaRules;
import com.newuniverse.nusmp.vfx.VfxPayload;
import com.newuniverse.nusmp.vfx.VfxShape;
import com.newuniverse.nusmp.vfx.VfxSpawn;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.tensura.util.EnergyHelper;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

/**
 * Gearshift, the sixth quirk (opens at 90% mastery). Tap: a gear up (LOW, MID, HIGH), sneak + tap: down. 60 s of use, then Recoil. Shots you loose fly at your gear's speed.
 * Hold, first that fits: catch the shots flying at you (tap sends them back); slow a foe (strike it then: Transmission) or lend a friend a gear; make your smoke hang; Feint.
 */
public final class OfaGear {
    private OfaGear() {}

    private static final String GEAR = "nusmp_ofa_gear", USED = "nusmp_ofa_gear_used", DOUBLE = "nusmp_ofa_recoil_until", STEP = "nusmp_ofa_recoil_step", LOCK = "nusmp_ofa_gear_lock",
            MARK = "nusmp_ofa_slowed_by", MARK_UNTIL = "nusmp_ofa_slowed_until", REST = "nusmp_ofa_gear_rest_", FEINT = "nusmp_ofa_feint";
    private static final net.minecraft.resources.ResourceLocation ID = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("anime_multiverse", "ofa_gear");
    private static final String[] NAMES = {"off", "LOW", "MID", "HIGH", "TOP"};
    private static final double[] SPEED = {0, 0.20, 0.45, 0.80, 1.20}, SWING = {0, 0.10, 0.20, 0.35, 0.50}, SHOT = {0, 0.25, 0.60, 1.00, 1.50};
    /** Shots hanging in the air, by holder: cleared when sent back, when they drop, or on logout. */
    private static final Map<UUID, Caught> CAUGHT = new HashMap<>();
    private record Caught(List<UUID> shots, long until) {}

    static int gear(ServerPlayer p) { return p.getPersistentData().getInt(GEAR); }

    static void set(ServerPlayer p, int g) {
        p.getPersistentData().putInt(GEAR, g);
        apply(p, g);
    }

    private static int clock(ManasSkillInstance inst) { return OneForAllSkill.evolved(inst) ? 120 : 60; }

    private static boolean ready(ServerPlayer p, String what, int ticks) {
        long now = p.level().getGameTime(), at = p.getPersistentData().getLong(REST + what);
        if (at > now && at - now <= 2400) { SkillUtil.fail(p, SkillMsg.t("ofa.gear_rest", "Gearshift is still resting.")); return false; }
        p.getPersistentData().putLong(REST + what, now + ticks);
        return true;
    }

    private static boolean locked(ServerPlayer p) {
        long left = p.getPersistentData().getLong(LOCK) - p.level().getGameTime();
        return left > 0 && left <= 400;
    }

    /** A tap. */
    static void shift(ManasSkillInstance inst, ServerPlayer p, boolean down) {
        if (!down && release(p)) return;
        if (locked(p)) { SkillUtil.fail(p, SkillMsg.t("ofa.recoil", "Recoil: you cannot shift yet.")); return; }
        int g = Math.max(0, Math.min(OneForAllSkill.evolved(inst) ? 4 : 3, gear(p) + (down ? -1 : 1)));
        if (g == gear(p)) return;
        p.getPersistentData().putInt(GEAR, g);
        OneForAllSkill.pose(p, "ofa_gear");
        if (g == 0) clear(p);
        else { apply(p, g); NusmpEvents.fire(p, "ofa.deed", "gear"); NUSkill.grow(inst, p, 1); }
        SkillUtil.actionbar(p, SkillMsg.t("ofa.gear_now", "Gear: %s (%s s left)", NAMES[g], Math.max(0, clock(inst) - p.getPersistentData().getInt(USED))));
    }

    private static void apply(ServerPlayer p, int g) {
        OneForAllSkill.note(p, "OfaGear", g);
        var i = OneForAllSkill.of(p);
        if (i != null) OneForAllSkill.note(p, "OfaClock", Math.max(0, clock(i) - p.getPersistentData().getInt(USED)));
        modifier(p, Attributes.MOVEMENT_SPEED, SPEED[g]);
        modifier(p, Attributes.ATTACK_SPEED, SWING[g]);
    }

    private static void modifier(ServerPlayer p, net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> a, double v) {
        var at = p.getAttribute(a);
        if (at != null) at.addOrUpdateTransientModifier(new AttributeModifier(ID, v, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
    }

    static void clear(ServerPlayer p) {
        p.getPersistentData().remove(GEAR);
        OneForAllSkill.note(p, "OfaGear", 0);
        for (var a : List.of(Attributes.MOVEMENT_SPEED, Attributes.ATTACK_SPEED)) {
            var at = p.getAttribute(a);
            if (at != null) at.removeModifier(ID);
        }
    }

    /** Every tick from the player: the clock, the recoil, the blue line. */
    public static void tick(ServerPlayer p) {
        if (p.getPersistentData().getInt(FEINT) > 0) {
            int left = p.getPersistentData().getInt(FEINT) - 1;
            p.getPersistentData().putInt(FEINT, left);
            if (left == 0) p.setNoGravity(false); else { p.setDeltaMovement(Vec3.ZERO); p.hurtMarked = true; }
        }
        if (p.tickCount % 10 != 0) return;
        Caught c = CAUGHT.get(p.getUUID());
        if (c != null && p.level().getGameTime() > c.until) { drop(p, c, null); CAUGHT.remove(p.getUUID()); }
        int g = gear(p);
        if (g == 0) { if (p.tickCount % 100 == 0 && p.getPersistentData().getInt(USED) > 0) p.getPersistentData().putInt(USED, Math.max(0, p.getPersistentData().getInt(USED) - 1)); return; }
        var inst = OneForAllSkill.of(p);
        if (inst == null || !p.isAlive() || OneForAllSkill.grown(inst) < 0.90 || !NUGameRules.skillOn(p.level(), NUSkills.ONE_FOR_ALL.getId())) { clear(p); return; }
        if (p.tickCount % 20 == 0 && !OfaOverdrive.driving(p)) {
            if (!p.isCreative() && !NUSkill.charge(inst, p, OneForAllSkill.GEAR, EnergyHelper.getMaxMagicule(p) * 0.002)) { clear(p); return; }
            int used = p.getPersistentData().getInt(USED) + 1;
            p.getPersistentData().putInt(USED, used);
            if (used >= clock(inst)) { recoil(inst, p, true); return; }
        }
        apply(p, g);
        if (!p.isInvisible()) VfxSpawn.send(p.serverLevel(), new VfxPayload(VfxShape.ONE_FOR_ALL.ordinal(), p.position(), p.position(), 0xFF4FA8FF, 11, g / 3f, p.getId(), OfaRules.FX_GEAR));
    }

    /** The clock ran out: 4 s you can hardly act, 10 s no sprint; again within 5 minutes it doubles (16 s at most). Never costs health. */
    static void recoil(ManasSkillInstance inst, ServerPlayer p, boolean mayHelp) {
        clear(p);
        if (mayHelp && OneForAllSkill.evolved(inst) && NUSkill.masteryFrac(inst) >= 0.5 && OfaOverdrive.overlay(inst, p, true)) { p.getPersistentData().remove(USED); return; }
        long now = p.level().getGameTime(), until = p.getPersistentData().getLong(DOUBLE);
        int step = until > now && until - now <= 6000 ? Math.min(2, p.getPersistentData().getInt(STEP) + 1) : 0, ticks = 80 << step;
        p.getPersistentData().putInt(STEP, step);
        p.getPersistentData().putLong(DOUBLE, now + 6000);
        p.getPersistentData().putLong(LOCK, now + ticks);
        p.getPersistentData().remove(USED);
        p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, ticks, 4));
        p.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, ticks, 4));
        p.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, ticks, 2));
        SkillUtil.actionbar(p, SkillMsg.t("ofa.recoil_hit", "Recoil! %s seconds.", ticks / 20));
    }

    /** A hold: the first use that fits. */
    static void hold(ManasSkillInstance inst, ServerPlayer p) {
        if (locked(p)) { SkillUtil.fail(p, SkillMsg.t("ofa.recoil", "Recoil: you cannot shift yet.")); return; }
        long now = p.level().getGameTime();
        List<Projectile> flying = p.level().getEntitiesOfClass(Projectile.class, p.getBoundingBox().inflate(5), s -> s.getOwner() != p && s.getDeltaMovement().lengthSqr() > 0.05);
        if (!flying.isEmpty()) {
            if (!ready(p, "catch", 120) || !NUSkill.pay(inst, p, OneForAllSkill.GEAR, 300)) return;
            List<UUID> ids = new ArrayList<>();
            for (Projectile s : flying) {
                if (ids.size() >= 8) break;
                s.setDeltaMovement(Vec3.ZERO);
                s.setNoGravity(true);
                s.setGlowingTag(true);                                      // easy to see while they hang
                s.hurtMarked = true;
                ids.add(s.getUUID());
            }
            CAUGHT.put(p.getUUID(), new Caught(ids, now + 40));
            OneForAllSkill.pose(p, "ofa_catch");
            SkillUtil.actionbar(p, SkillMsg.t("ofa.catch", "Caught %s. Tap to send them back.", ids.size()));
            done(inst, p);
            return;
        }
        LivingEntity mate = SkillTargets.lookAlly(p, 16), foe = SkillTargets.lookFoe(p, 16);
        if (mate instanceof ServerPlayer friend) {
            if (!ready(p, "lend", 240) || !NUSkill.pay(inst, p, OneForAllSkill.GEAR, 400)) return;
            friend.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 120, Math.max(1, gear(p))), p);
            friend.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, 120, 1), p);
            line(p, friend);
            OneForAllSkill.pose(p, "ofa_point");
            done(inst, p);
            return;
        }
        if (foe != null) {
            boolean boss = BalanceLaw.isBoss(foe);
            if (!ready(p, "slow", 300) || !BalanceLaw.beginControl(p) || !NUSkill.pay(inst, p, OneForAllSkill.GEAR, 500)) return;
            int ticks = BalanceLaw.controlTicks(foe, boss ? 20 : 40);
            if (ticks > 0) foe.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, ticks, boss ? 2 : 6), p);
            foe.getPersistentData().putUUID(MARK, p.getUUID());
            foe.getPersistentData().putLong(MARK_UNTIL, now + 40);
            line(p, foe);
            OneForAllSkill.pose(p, "ofa_point");
            done(inst, p);
            return;
        }
        if (OfaSmoke.hang(p)) { done(inst, p); return; }
        if (!SkillTargets.foes(p, p.position(), 16).isEmpty()) {
            if (!ready(p, "feint", 160) || !NUSkill.pay(inst, p, OneForAllSkill.GEAR, 200)) return;
            p.getPersistentData().putInt(FEINT, 12);
            OneForAllSkill.pose(p, "ofa_feint");
            p.setNoGravity(true);
            VfxSpawn.send(p.serverLevel(), new VfxPayload(VfxShape.ONE_FOR_ALL.ordinal(), p.position(), p.position().add(p.getViewVector(1f).multiply(1, 0, 1).normalize()), 0xFF4FA8FF, 24, 1f, -1, OfaRules.FX_FEINT));
            done(inst, p);
            return;
        }
        SkillUtil.fail(p, SkillMsg.t("ofa.nothing", "Nothing to shift here."));
    }

    private static void done(ManasSkillInstance inst, ServerPlayer p) {
        NusmpEvents.fire(p, "ofa.deed", "gear");
        NUSkill.grow(inst, p, 1);
    }

    private static void line(ServerPlayer p, Entity to) {
        VfxSpawn.send(p.serverLevel(), new VfxPayload(VfxShape.ONE_FOR_ALL.ordinal(), p.position().add(0, 1.2, 0), to.position().add(0, to.getBbHeight() / 2, 0), 0xFF4FA8FF, 12, 1f, -1, OfaRules.FX_SHIFT));
    }

    /** A tap with shots hanging: they fly back at the gear's speed, where you look. */
    private static boolean release(ServerPlayer p) {
        Caught c = CAUGHT.remove(p.getUUID());
        if (c != null) OneForAllSkill.pose(p, "ofa_point");
        if (c == null) return false;
        drop(p, c, p.getViewVector(1f).scale(1.6 * (1 + SHOT[gear(p)])));
        NusmpEvents.fire(p, "ofa.deed", "return");
        return true;
    }

    private static void drop(ServerPlayer p, Caught c, Vec3 back) {
        for (UUID id : c.shots) {
            if (!(p.serverLevel().getEntity(id) instanceof Projectile s)) continue;
            s.setNoGravity(false);
            s.setGlowingTag(false);
            if (back != null) { s.setOwner(p); s.setDeltaMovement(back); }
            s.hurtMarked = true;
        }
    }

    /** Striking a foe you have just slowed: Transmission, a Smash and a half that throws it at the sky. Rests 60 s and takes 15 s off the clock. */
    public static void onIncoming(LivingIncomingDamageEvent e) {
        LivingEntity foe = e.getEntity();
        if (!foe.getPersistentData().contains(MARK) || !(e.getSource().getDirectEntity() instanceof ServerPlayer p) || !foe.getPersistentData().getUUID(MARK).equals(p.getUUID())) return;
        long now = p.level().getGameTime();
        boolean live = now <= foe.getPersistentData().getLong(MARK_UNTIL);
        foe.getPersistentData().remove(MARK);
        var inst = OneForAllSkill.of(p);
        if (!live || inst == null || !ready(p, "transmission", 1200)) return;
        e.setAmount(e.getAmount() + (float) (OfaRules.smash(OneForAllSkill.power(inst)) * 1.5));
        if (!BalanceLaw.isBoss(foe)) {                                   // after the blow: the game's own knockback would cap the launch at 0.4
            double up = 1.4 + gear(p) * 0.3;
            var server = p.getServer();
            server.tell(new net.minecraft.server.TickTask(server.getTickCount(), () -> { if (foe.isAlive()) { foe.setDeltaMovement(0, up, 0); foe.hurtMarked = true; } }));
        }
        p.getPersistentData().putInt(USED, p.getPersistentData().getInt(USED) + 15);
        VfxSpawn.send(p.serverLevel(), new VfxPayload(VfxShape.ONE_FOR_ALL.ordinal(), foe.position(), foe.position().add(0, 6, 0), 0xFF4FA8FF, 14, 1f, -1, OfaRules.FX_SHIFT));
        NusmpEvents.fire(p, "ofa.deed", "transmission");
    }

    /** A shot you loose in a gear leaves at that gear's speed. */
    public static void onShot(EntityJoinLevelEvent e) {
        if (!e.getLevel().isClientSide() && !e.loadedFromDisk() && e.getEntity() instanceof Projectile s && s.getOwner() instanceof ServerPlayer p && gear(p) > 0) s.setDeltaMovement(s.getDeltaMovement().scale(1 + SHOT[gear(p)]));
    }
}
