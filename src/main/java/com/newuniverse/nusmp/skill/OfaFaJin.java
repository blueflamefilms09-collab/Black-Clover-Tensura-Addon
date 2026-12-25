package com.newuniverse.nusmp.skill;

import com.newuniverse.nusmp.NUGameRules;
import com.newuniverse.nusmp.quests.NusmpEvents;
import com.newuniverse.nusmp.skill.ofa.OfaRules;
import com.newuniverse.nusmp.vfx.VfxPayload;
import com.newuniverse.nusmp.vfx.VfxShape;
import com.newuniverse.nusmp.vfx.VfxSpawn;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

/**
 * Fa Jin, the fifth quirk (opens at 70% mastery): every crouch stores an eighth, by itself. Tap spends a quarter on a burst jump or dash; hold puts all of it into the next Smash (+19/38/56/75%).
 * A hard hit takes a quarter away; it fades 20 s after the last crouch. One flag read a tick for a holder, nothing for anyone else.
 */
public final class OfaFaJin {
    private OfaFaJin() {}

    private static final String CHARGE = "nusmp_ofa_fajin", LAST = "nusmp_ofa_fajin_last", DOWN = "nusmp_ofa_crouched", BONUS = "nusmp_ofa_fajin_bonus", BONUS_UNTIL = "nusmp_ofa_fajin_bonus_until";

    static int charge(ServerPlayer p) { return p.getPersistentData().getInt(CHARGE); }

    private static int most(ServerPlayer p) {
        var i = OneForAllSkill.of(p);
        return i != null && OneForAllSkill.evolved(i) ? 16 : 8;
    }

    static void feed(ServerPlayer p) { set(p, charge(p) + 2); }

    private static void set(ServerPlayer p, int eighths) {
        int v = Math.max(0, Math.min(most(p), eighths));
        p.getPersistentData().putInt(CHARGE, v);
        OneForAllSkill.note(p, "OfaCharge", v);
    }

    /** Every tick from the player. */
    public static void tick(ServerPlayer p) {
        CompoundTag d = p.getPersistentData();
        boolean crouched = p.isShiftKeyDown(), was = d.getBoolean(DOWN);
        if (crouched == was && (p.tickCount % 20 != 0 || d.getInt(CHARGE) == 0)) return;
        d.putBoolean(DOWN, crouched);
        var inst = OneForAllSkill.of(p);
        if (inst == null || OneForAllSkill.grown(inst) < 0.70 || !p.isAlive() || p.isSpectator() || !NUGameRules.skillOn(p.level(), NUSkills.ONE_FOR_ALL.getId())) return;
        long now = p.level().getGameTime();
        if (was && !crouched && !p.getAbilities().flying && !p.isPassenger()) {          // a full crouch: down and up again
            set(p, charge(p) + 1);
            d.putLong(LAST, now);
            show(p);
            if (charge(p) % 8 == 0) SkillUtil.actionbar(p, SkillMsg.t("ofa.fajin_full", "Fa Jin %s%%", charge(p) * 25 / 2));
        } else if (charge(p) > 0) {
            if (now - d.getLong(LAST) > 400 || now < d.getLong(LAST)) set(p, 0);
            else show(p);
        }
    }

    private static void show(ServerPlayer p) {
        if (charge(p) > 0 && !p.isInvisible()) VfxSpawn.send(p.serverLevel(), new VfxPayload(VfxShape.ONE_FOR_ALL.ordinal(), p.position(), p.position(), 0xFFFF3A2E, 21, Math.min(2f, charge(p) / 8f), p.getId(), OfaRules.FX_FAJIN));
    }

    /** A tap in the Fa Jin part: a quarter of the charge as a jump (looking up) or a dash. */
    static void burst(ManasSkillInstance inst, ServerPlayer p) {
        if (charge(p) < 2) { SkillUtil.fail(p, SkillMsg.t("ofa.fajin_empty", "No charge: crouch up and down.")); return; }
        set(p, charge(p) - 2);
        Vec3 look = p.getViewVector(1f), v = p.getXRot() < -45 ? new Vec3(look.x * 0.4, 1.35, look.z * 0.4) : new Vec3(look.x * 1.7, Math.max(0.3, look.y), look.z * 1.7);
        p.setDeltaMovement(v);
        p.hurtMarked = true;
        p.getPersistentData().putLong(OfaWhip.GRACE, p.level().getGameTime() + 200);
        VfxSpawn.send(p.serverLevel(), new VfxPayload(VfxShape.ONE_FOR_ALL.ordinal(), p.position(), p.position().subtract(v.normalize().scale(3)), 0xFFFF3A2E, 10, 1f, p.getId(), OfaRules.FX_DASH));
        OneForAllSkill.pose(p, "ofa_burst");
        NusmpEvents.fire(p, "ofa.deed", "fajin");
        NUSkill.grow(inst, p, 1);
    }

    /** A hold: all of it goes into the next Smash, for 10 s. */
    static void load(ServerPlayer p) {
        int quarters = charge(p) / 2;
        if (quarters == 0) { SkillUtil.fail(p, SkillMsg.t("ofa.fajin_empty", "No charge: crouch up and down.")); return; }
        set(p, 0);
        float bonus = quarters >= 8 ? 1.5f : OfaRules.faJinBonus(quarters);
        if (quarters >= 8) p.addEffect(new net.minecraft.world.effect.MobEffectInstance(com.newuniverse.nusmp.skill.ofa.OfaBoot.SORE_ARM, 100));
        p.getPersistentData().putFloat(BONUS, bonus);
        p.getPersistentData().putLong(BONUS_UNTIL, p.level().getGameTime() + 200);
        OneForAllSkill.pose(p, "ofa_load");
        SkillUtil.actionbar(p, SkillMsg.t("ofa.fajin_loaded", "Fa Jin %s%%: +%s%% on your next Smash", quarters * 25, Math.round(bonus * 100)));
        NusmpEvents.fire(p, "ofa.deed", "fajin");
    }

    /** The loaded bonus, used up by the Smash that asks for it. */
    static double take(ServerPlayer p) {
        CompoundTag d = p.getPersistentData();
        if (p.level().getGameTime() > d.getLong(BONUS_UNTIL)) return 0;
        double b = d.getFloat(BONUS);
        d.remove(BONUS);
        d.remove(BONUS_UNTIL);
        return b;
    }

    /** A hard hit knocks a quarter out. */
    public static void onIncoming(LivingIncomingDamageEvent e) {
        if (e.getAmount() >= 4 && e.getEntity() instanceof ServerPlayer p && charge(p) > 0) set(p, charge(p) - 2);
    }
}
