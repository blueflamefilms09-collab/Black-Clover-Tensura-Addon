package com.newuniverse.nusmp.entity.veldanava.skills;

import com.newuniverse.nusmp.avatar.TensuraBridge;
import com.newuniverse.nusmp.balance.BalanceLaw;
import com.newuniverse.nusmp.entity.veldanava.skills.JudgmentRules.Kind;
import com.newuniverse.nusmp.entity.veldanava.skills.JudgmentRules.Mode;
import com.newuniverse.nusmp.heroweapon.weapon.kit.Foes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/**
 * 5.82.0: three more press abilities for each of the five ultimate skills (indices {@link JudgmentRules#EXTRA_FIRST}..+2), appended after the ten old modes, so the old abilities, their
 * numbers and their effects are untouched. Setting {@code extraAbilities} (default on) puts them on the wheel; off = the wheel of 5.81.0.
 *
 * <p>Cost, worst case per press: one entity query (radius at most 24) and at most {@link #MAX_TARGETS} creatures touched, each with one hit and at most one effect; one to two effect packets
 * through the existing Fx shapes (nearby players only). Every hit goes through the Balance Law (JudgmentDamage); the press is server-side only and keyed by the pressing player.
 */
public final class VeldanavaExtras {
    private VeldanavaExtras() {}

    public static final int MAX_TARGETS = 12;

    private static Mode m(int n, String id, String name, int cost, int mCost, int cd, int mCd) {
        return new Mode(JudgmentRules.EXTRA_FIRST + n, id, name, Kind.PRESS, cost, mCost, cd, mCd, false);
    }

    /** The appended modes of each skill (by skill id), three each. */
    public static final Map<String, List<Mode>> EXTRAS = Map.of(
            "sandalphon", List.of(
                    m(0, "debt_burst", "Debt Burst", 3000, 2200, 14, 8),
                    m(1, "executioners_step", "Executioner's Step", 2400, 1800, 10, 5),
                    m(2, "writ_of_silence", "Writ of Silence", 3600, 2600, 26, 16)),
            "israfil", List.of(
                    m(0, "labyrinth_anchor", "Labyrinth Anchor", 3200, 2400, 18, 10),
                    m(1, "spatial_veil", "Spatial Veil", 2600, 1900, 24, 14),
                    m(2, "dimensional_rend", "Dimensional Rend", 4000, 3000, 14, 8)),
            "jibril", List.of(
                    m(0, "healing_hymn", "Healing Hymn", 3000, 2200, 20, 12),
                    m(1, "angelic_barrier", "Angelic Barrier", 3400, 2500, 28, 18),
                    m(2, "smiting_ray", "Smiting Ray", 3000, 2200, 10, 6)),
            "solomon", List.of(
                    m(0, "mana_surge", "Mana Surge", 1500, 1000, 40, 25),
                    m(1, "arcane_lance", "Arcane Lance", 3000, 2200, 10, 6),
                    m(2, "binding_glyphs", "Binding Glyphs", 3600, 2600, 26, 16),
                    m(3, "spell_library", "Spell Library", 2500, 1800, 4, 2)),
            "hercules", List.of(
                    m(0, "titans_leap", "Titan's Leap", 2400, 1800, 12, 7),
                    m(1, "hammerfall_combo", "Hammerfall Combo", 3400, 2500, 16, 9),
                    m(2, "second_wind", "Second Wind", 3000, 2200, 40, 24)));

    /** The extra modes of a skill, empty when the setting is off or the id is unknown. */
    public static List<Mode> of(String skillId) {
        return JudgmentConfig.extraAbilities() ? EXTRAS.getOrDefault(skillId, List.of()) : List.of();
    }

    public static int count(String skillId) { return of(skillId).size(); }

    // ---------------------------------------------------------------- helpers
    private static List<LivingEntity> foes(ServerPlayer p, Vec3 c, double r) {
        List<LivingEntity> l = new ArrayList<>(p.level().getEntitiesOfClass(LivingEntity.class, new AABB(c, c).inflate(r),
                x -> x != p && x.isAlive() && !x.isSpectator() && Foes.isFoe(p, x)));
        l.sort(Comparator.comparingDouble(x -> x.distanceToSqr(c)));
        return l.size() > MAX_TARGETS ? new ArrayList<>(l.subList(0, MAX_TARGETS)) : l;
    }

    private static List<LivingEntity> allies(ServerPlayer p, double r) {
        List<LivingEntity> l = new ArrayList<>(p.level().getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(r),
                x -> x != p && x.isAlive() && !x.isSpectator() && Foes.isAlly(p, x)));
        l.sort(Comparator.comparingDouble(x -> x.distanceToSqr(p)));
        List<LivingEntity> out = new ArrayList<>(l.size() > MAX_TARGETS ? l.subList(0, MAX_TARGETS) : l);
        out.add(0, p);
        return out;
    }

    private static void cleanse(LivingEntity e) {
        for (MobEffectInstance i : new ArrayList<>(e.getActiveEffects())) if (i.getEffect().value().getCategory() == MobEffectCategory.HARMFUL) e.removeEffect(i.getEffect());
    }

    private static ServerLevel lv(ServerPlayer p) { return (ServerLevel) p.level(); }

    // ---------------------------------------------------------------- the presses
    /** Runs an extra press whose cost is paid. Returns false when it did nothing (the cost is given back). */
    public static boolean run(JudgmentRules.Spec spec, Mode m, ServerPlayer p, boolean mastered) {
        double mf = mastered ? 1.0 : 0.4;
        ServerLevel l = lv(p);
        Vec3 look = p.getViewVector(1f);
        switch (spec.id() + ":" + m.id()) {
            case "sandalphon:debt_burst": {
                int hit = 0;
                for (LivingEntity e : foes(p, p.position(), 20)) {
                    double d = TemporalDebt.detonate(e, 1.0, 0.0, JudgmentConfig.activeCap());
                    if (d > 0 && JudgmentDamage.detonation(p, e, d)) { JudgmentFx.boom(l, e.position()); hit++; }
                }
                return hit > 0;
            }
            case "sandalphon:executioners_step": {
                Vec3 from = p.position().add(0, 1, 0);
                p.setDeltaMovement(look.x * 2.2, Math.max(0.1, look.y * 1.2), look.z * 2.2);
                p.hurtMarked = true;
                p.fallDistance = 0f;
                for (LivingEntity e : JudgmentState.along(p, 6, 1.6, 4)) if (Foes.isFoe(p, e)) JudgmentDamage.hit(p, e, 260f, mf);
                JudgmentFx.cleave(l, from, from.add(look.scale(6)));
                return true;
            }
            case "sandalphon:writ_of_silence": {
                int n = 0;
                for (LivingEntity e : foes(p, p.position(), 16)) {
                    JudgmentEffects.silence(e, BalanceLaw.controlTicks(e, 160));
                    e.addEffect(new MobEffectInstance(JudgmentEffects.ACTION_LOCK, BalanceLaw.controlTicks(e, 60), 0));
                    JudgmentFx.sigil(l, e); n++;
                }
                if (n > 0) JudgmentFx.edict(l, p.position());
                return n > 0;
            }
            case "israfil:labyrinth_anchor": {
                int n = 0;
                for (LivingEntity e : foes(p, p.position(), 18)) {
                    Vec3 pull = p.position().subtract(e.position()).normalize().scale(1.1);
                    e.setDeltaMovement(pull.x, 0.25, pull.z); e.hurtMarked = true;
                    e.addEffect(new MobEffectInstance(JudgmentEffects.MOVEMENT_INTERFERENCE, BalanceLaw.controlTicks(e, 100), 0));
                    n++;
                }
                if (n > 0) JudgmentFx.field(l, p, p.position(), 12, 40);
                return n > 0;
            }
            case "israfil:spatial_veil": {
                p.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 200, 0, false, false, true));
                p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 200, 2, false, false, true));
                for (LivingEntity e : foes(p, p.position(), 24)) if (e instanceof net.minecraft.world.entity.Mob mob && mob.getTarget() == p) mob.setTarget(null);
                JudgmentFx.toll(l, p.position());
                return true;
            }
            case "israfil:dimensional_rend": {
                Vec3 from = p.getEyePosition();
                for (LivingEntity e : JudgmentState.along(p, 28, 1.5, 6)) {
                    if (!Foes.isFoe(p, e)) continue;
                    JudgmentDamage.hit(p, e, 420f, mf);
                    e.addEffect(new MobEffectInstance(JudgmentEffects.GRAVITY_CRUSH, BalanceLaw.controlTicks(e, 60), 0));
                }
                JudgmentFx.bullet(l, from, from.add(look.scale(28)));
                return true;
            }
            case "jibril:healing_hymn": {
                for (LivingEntity e : allies(p, 12)) {
                    BalanceLaw.heal(e, (float) (e.getMaxHealth() * 0.3 * VeldanavaScaling.factor(p)));
                    cleanse(e);
                    e.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 1, false, false, true));
                }
                JibrilFx.purge(l, p.position(), 12);
                return true;
            }
            case "jibril:angelic_barrier": {
                for (LivingEntity e : allies(p, 10)) {
                    e.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 300, 4, false, false, true));
                    e.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 200, 1, false, false, true));
                }
                JibrilFx.kingdom(l, p, true);
                return true;
            }
            case "jibril:smiting_ray": {
                Vec3 from = p.getEyePosition();
                for (LivingEntity e : JudgmentState.along(p, 30, 1.2, 5)) {
                    if (!Foes.isFoe(p, e)) continue;
                    JudgmentDamage.hit(p, e, 380f, mf);
                    e.setRemainingFireTicks(80);
                }
                JibrilFx.judgment(l, p.position().add(look.scale(8)));
                JudgmentFx.bullet(l, from, from.add(look.scale(30)));
                return true;
            }
            case "solomon:mana_surge": {
                double max = TensuraBridge.maxMagicule(p);
                TensuraBridge.refundMagicule(p, max * 0.25);
                SolomonFx.convergence(l, p);
                return true;
            }
            case "solomon:arcane_lance": {
                Vec3 from = p.getEyePosition();
                for (LivingEntity e : JudgmentState.along(p, 32, 1.0, 4)) if (Foes.isFoe(p, e)) { JudgmentDamage.hit(p, e, 460f, mf); SolomonFx.mark(l, e); }
                JudgmentFx.bullet(l, from, from.add(look.scale(32)));
                return true;
            }
            case "solomon:binding_glyphs": {
                int n = 0;
                for (LivingEntity e : foes(p, p.position(), 20)) {
                    if (n >= 3) break;
                    e.addEffect(new MobEffectInstance(JudgmentEffects.ACTION_LOCK, BalanceLaw.controlTicks(e, 80), 0));
                    e.addEffect(new MobEffectInstance(JudgmentEffects.MOVEMENT_INTERFERENCE, BalanceLaw.controlTicks(e, 120), 0));
                    SolomonFx.mark(l, e); n++;
                }
                if (n > 0) SolomonFx.chain(l, p);
                return n > 0;
            }
            case "solomon:spell_library":
                return SolomonLibrary.press(p);
            case "hercules:titans_leap": {
                p.setDeltaMovement(look.x * 1.4, 1.1, look.z * 1.4);
                p.hurtMarked = true;
                p.fallDistance = 0f;
                HerculesFx.leap(l, p, p.position().add(look.scale(8)));
                for (LivingEntity e : foes(p, p.position(), 5)) JudgmentDamage.hit(p, e, 220f, mf);
                return true;
            }
            case "hercules:hammerfall_combo": {
                LivingEntity t = JudgmentState.first(p, 6, 1.4);
                if (t == null || !Foes.isFoe(p, t)) return false;
                for (int k = 0; k < 3; k++) JudgmentDamage.hit(p, t, 180f, mf);
                HerculesFx.strike(l, p, t.position().add(0, 1, 0));
                HerculesFx.shockwave(l, t.position());
                return true;
            }
            case "hercules:second_wind": {
                BalanceLaw.heal(p, (float) (p.getMaxHealth() * 0.35 * VeldanavaScaling.factor(p)));
                cleanse(p);
                p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 200, 1, false, false, true));
                HerculesFx.invictus(l, p, false);
                return true;
            }
            default:
                return false;
        }
    }
}
