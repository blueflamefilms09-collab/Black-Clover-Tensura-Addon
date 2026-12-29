package com.newuniverse.nusmp.skill;

import com.newuniverse.nusmp.balance.BalanceLaw;
import com.newuniverse.nusmp.NUGameRules;
import com.newuniverse.nusmp.quests.NusmpEvents;
import com.newuniverse.nusmp.skill.ofa.OfaRules;
import com.newuniverse.nusmp.vfx.VfxPayload;
import com.newuniverse.nusmp.vfx.VfxShape;
import com.newuniverse.nusmp.vfx.VfxSpawn;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

/**
 * Danger Sense, the third quirk (opens at 40% mastery). While on (the skill's toggle, or sneak + press on its own part): a yellow bolt (red for a boss) warns of a foe about to strike,
 * three dodge charges, one back every 8 s,, and four foes hitting inside 3 s overload it for 10 s. Only a blow with an attacker is felt: traps, falling and lava are not.
 * One search every half second for a player with it on; nothing for anyone else.
 */
public final class OfaSense {
    private OfaSense() {}

    private static final String ON = "OfaSense", DODGE = "nusmp_ofa_dodge", SILENT = "nusmp_ofa_silent", HITS = "nusmp_ofa_hits", WARNED = "nusmp_ofa_warned";

    static void set(ManasSkillInstance inst, ServerPlayer p, boolean on) {
        if (on && OneForAllSkill.grown(inst) < 0.40) return;
        if (inst.getOrCreateTag().getBoolean(ON) == on) return;
        inst.getOrCreateTag().putBoolean(ON, on);
        inst.markDirty();
        SkillUtil.actionbar(p, SkillMsg.t(on ? "ofa.sense_on" : "ofa.sense_off", on ? "Danger Sense on" : "Danger Sense off"));
    }

    static void flip(ManasSkillInstance inst, ServerPlayer p) { set(inst, p, !inst.getOrCreateTag().getBoolean(ON)); }

    private static ManasSkillInstance active(ServerPlayer p) {
        var inst = OneForAllSkill.of(p);
        if (inst == null || !inst.getOrCreateTag().getBoolean(ON) || !p.isAlive() || p.isSpectator() || OneForAllSkill.grown(inst) < 0.40
                || !NUGameRules.skillOn(p.level(), NUSkills.ONE_FOR_ALL.getId()) || p.level().getGameTime() < p.getPersistentData().getLong(SILENT)) return null;
        return inst;
    }

    private static boolean aboutToStrike(ServerPlayer p, LivingEntity e) {
        if (!e.isAlive() || e.isAlliedTo(p)) return false;
        double far = e.distanceToSqr(p);
        if (e instanceof Mob m) return m.getTarget() == p && (far <= 25 || m.isUsingItem() || (m instanceof Creeper c && c.getSwellDir() > 0));
        return e instanceof Player o && !o.isSpectator() && far <= 25 && o.swinging && o.getViewVector(1f).dot(p.position().subtract(o.position()).normalize()) > 0.8;
    }

    /** Every tick from the player: the warning, at most once a second. */
    public static void tick(ServerPlayer p) {
        if (p.tickCount % 10 != 0 || active(p) == null || p.level().getGameTime() - p.getPersistentData().getLong(WARNED) < 20) return;
        var seen = p.level().getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(16), e -> e != p && aboutToStrike(p, e));
        if (seen.isEmpty()) return;
        LivingEntity near = seen.getFirst();
        for (LivingEntity e : seen) if (e.distanceToSqr(p) < near.distanceToSqr(p)) near = e;
        warn(p, near);
    }

    private static void warn(ServerPlayer p, LivingEntity foe) {
        p.getPersistentData().putLong(WARNED, p.level().getGameTime());
        VfxSpawn.send(p.serverLevel(), new VfxPayload(VfxShape.ONE_FOR_ALL.ordinal(), p.position(), foe.position(), BalanceLaw.isBoss(foe) ? 0xFFFF4040 : 0xFFF2DC50, 16, 1f, p.getId(), OfaRules.FX_SENSE));
    }

    /** The dodge and the overload. */
    public static void onIncoming(LivingIncomingDamageEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || !(e.getSource().getEntity() instanceof LivingEntity foe) || foe == p || p.invulnerableTime > 10
                || e.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return;
        var inst = active(p);
        if (inst == null) return;
        long now = p.level().getGameTime();
        CompoundTag hits = p.getPersistentData().getCompound(HITS);
        for (String k : java.util.List.copyOf(hits.getAllKeys())) if (now - hits.getLong(k) > 60 || hits.getLong(k) > now) hits.remove(k);
        hits.putLong(foe.getStringUUID(), now);
        p.getPersistentData().put(HITS, hits);
        if (hits.size() >= OfaRules.OVERLOAD_FOES) {
            p.getPersistentData().putLong(SILENT, now + 200);
            p.getPersistentData().remove(HITS);
            p.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 40, 0));
            SkillUtil.actionbar(p, SkillMsg.t("ofa.sense_over", "Too much danger: Danger Sense overloads."));
            return;
        }
        long full = p.getPersistentData().getLong(DODGE);
        int left = OfaRules.dodges(full, now);
        if (left == 0) return;
        p.getPersistentData().putLong(DODGE, (left == OfaRules.DODGES ? now : full) + OfaRules.DODGE_REFILL);
        SkillUtil.actionbar(p, SkillMsg.t("ofa.sense_dodge", "Dodged (%s left)", left - 1));
        e.setCanceled(true);
        p.invulnerableTime = 20;
        Vec3 away = p.position().subtract(foe.position()).multiply(1, 0, 1).normalize();
        Vec3 side = new Vec3(-away.z, 0, away.x).scale(p.getRandom().nextBoolean() ? 0.6 : -0.6).add(away.scale(0.4));
        p.setDeltaMovement(side.x, 0.2, side.z);
        p.hurtMarked = true;
        warn(p, foe);
        VfxSpawn.send(p.serverLevel(), new VfxPayload(VfxShape.ONE_FOR_ALL.ordinal(), p.position(), p.position().subtract(side.scale(4)), 0xFF5CF08A, 10, 1f, p.getId(), OfaRules.FX_DASH));
        NusmpEvents.fire(p, "ofa.deed", "sense");
        NUSkill.grow(inst, p, 1);
    }
}
