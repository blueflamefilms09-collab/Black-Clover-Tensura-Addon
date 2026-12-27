package com.newuniverse.nusmp.skill;

import com.newuniverse.nusmp.quests.NusmpEvents;
import com.newuniverse.nusmp.skill.ofa.OfaRules;
import com.newuniverse.nusmp.vfx.VfxPayload;
import com.newuniverse.nusmp.vfx.VfxShape;
import com.newuniverse.nusmp.vfx.VfxSpawn;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import java.util.ArrayList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

/**
 * The two evolved powers. Overdrive: 12 s of Smashes at 120% with no Sore Arm, each feeding Fa Jin, then the recoil. Deku Overlay: 15 s in which nothing slows you and the whips strike
 * up to 3 foes by themselves, for 1% of your health a second. Cost: two numbers read a tick; the Overlay searches once a second.
 */
public final class OfaOverdrive {
    private OfaOverdrive() {}

    private static final String DRIVE = "nusmp_ofa_drive", OVERLAY = "nusmp_ofa_overlay", DRIVE_REST = "nusmp_ofa_drive_rest", OVERLAY_REST = "nusmp_ofa_overlay_rest";

    private static boolean within(ServerPlayer p, String key, int most) {
        long left = p.getPersistentData().getLong(key) - p.level().getGameTime();
        return left > 0 && left <= most;
    }

    static boolean driving(ServerPlayer p) { return within(p, DRIVE, 240); }

    /** Sneak + hold on Gearshift with Fa Jin full. */
    static void drive(ManasSkillInstance inst, ServerPlayer p) {
        if (within(p, DRIVE_REST, 6000)) { SkillUtil.fail(p, SkillMsg.t("ofa.drive_rest", "Overdrive is still resting.")); return; }
        if (OfaFaJin.charge(p) < 8) { SkillUtil.fail(p, SkillMsg.t("ofa.drive_charge", "Overdrive needs Fa Jin at 100%%.")); return; }
        if (!NUSkill.pay(inst, p, OneForAllSkill.GEAR, 4000)) return;
        long now = p.level().getGameTime();
        p.getPersistentData().putLong(DRIVE, now + 240);
        p.getPersistentData().putLong(DRIVE_REST, now + 6000);
        OfaGear.set(p, 4);
        SkillUtil.actionbar(p, SkillMsg.t("ofa.drive", "Overdrive!"));
        NusmpEvents.fire(p, "ofa.deed", "overdrive");
    }

    /** Sneak + hold on Blackwhip, or by itself when the Gearshift recoil would stop you (from 50% mastery). */
    static boolean overlay(ManasSkillInstance inst, ServerPlayer p, boolean byItself) {
        if (within(p, OVERLAY_REST, 3600)) { if (!byItself) SkillUtil.fail(p, SkillMsg.t("ofa.overlay_rest", "Deku Overlay is still resting.")); return false; }
        if (!byItself && !NUSkill.pay(inst, p, OneForAllSkill.WHIP, 2000)) return false;
        long now = p.level().getGameTime();
        p.getPersistentData().putLong(OVERLAY, now + 300);
        p.getPersistentData().putLong(OVERLAY_REST, now + 3600);
        SkillUtil.actionbar(p, SkillMsg.t("ofa.overlay", "Deku Overlay!"));
        NusmpEvents.fire(p, "ofa.deed", "overlay");
        return true;
    }

    /** Every tick from the player. */
    public static void tick(ServerPlayer p) {
        CompoundTag d = p.getPersistentData();
        if (!d.contains(DRIVE) && !d.contains(OVERLAY)) return;
        var inst = OneForAllSkill.of(p);
        boolean ok = inst != null && OneForAllSkill.evolved(inst) && p.isAlive();
        if (d.contains(DRIVE) && (!ok || !driving(p))) {
            d.remove(DRIVE);
            if (ok) OfaGear.recoil(inst, p, false); else OfaGear.clear(p);
        }
        if (d.contains(OVERLAY) && (!ok || !within(p, OVERLAY, 300))) d.remove(OVERLAY);
        if (!ok) return;
        if (p.tickCount % 10 == 0 && d.contains(DRIVE) && !p.isInvisible()) send(p, OfaRules.FX_DRIVE);
        if (!d.contains(OVERLAY)) return;
        for (var e : new ArrayList<>(p.getActiveEffects()))
            if (e.getEffect().value().getCategory() == MobEffectCategory.HARMFUL) p.removeEffect(e.getEffect());
        if (p.tickCount % 10 == 0 && !p.isInvisible()) send(p, OfaRules.FX_OVERLAY);
        if (p.tickCount % 20 != 0) return;
        if (!p.isCreative()) p.setHealth(Math.max(2f, p.getHealth() - p.getMaxHealth() * 0.01f));
        int hit = 0;
        for (LivingEntity foe : SkillTargets.foes(p, p.position(), 8)) {
            if (hit >= 3) break;
            if (!p.hasLineOfSight(foe) || SkillDamage.hit(p, foe, 3, NUSkill.masteryFrac(inst), SkillDamage.Kind.ATTACK, inst) <= 0) continue;
            hit++;
            VfxSpawn.send(p.serverLevel(), new VfxPayload(VfxShape.ONE_FOR_ALL.ordinal(), p.position().add(0, 1.3, 0), foe.getBoundingBox().getCenter(), 0xFF101418, 10, 1f, -1, OfaRules.FX_SHIFT));
        }
    }

    private static void send(ServerPlayer p, int what) {
        VfxSpawn.send(p.serverLevel(), new VfxPayload(VfxShape.ONE_FOR_ALL.ordinal(), p.position(), p.position(), 0xFF4FA8FF, 12, 1f, p.getId(), what));
    }
}
