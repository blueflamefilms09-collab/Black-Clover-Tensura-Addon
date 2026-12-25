package com.newuniverse.nusmp.skill;

import com.newuniverse.nusmp.NUSMP;
import com.newuniverse.nusmp.balance.BalanceLaw;
import com.newuniverse.nusmp.entity.MirrorDoubleEntity;
import com.newuniverse.nusmp.entity.NUEntities;
import com.newuniverse.nusmp.skill.rules.SharinganRules;
import com.newuniverse.nusmp.vfx.VfxShape;
import com.newuniverse.nusmp.vfx.VfxSpawn;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.tensura.storage.TensuraStorages;
import io.github.manasmods.tensura.util.EnergyHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * 6.5.0 the Naruto arts of the Sharingan line, three modes appended to the Sharingan (modes 5-7), the Mangekyo (9-11) and Kamui (18-20), and two passives while the eyes are open (see {@link #sight}).
 * Chidori: a lunge up to 10 blocks at the first creature in your sight, hand lightning, one hit of {@link #CHIDORI_RAW} raw through the balance law. Shadow Clone: up to {@link #MAX_CLONES} clones of you for
 * {@link #CLONE_TICKS} ticks (a Real Double that pops on one hit and never casts; the Tensura Body Double is the model: a tenth of your magicules each). Genjutsu: Blindness, Slowness and Nausea on one foe in sight (eyes open).
 * Cost: one ray per cast behind a rest; clones are capped per owner and counted with one 48-block box query per cast; the passives are one 12-block box query per second (at most 16 foes marked).
 */
public final class NarutoArts {
    private NarutoArts() {}
    public static final String[] IDS = {"chidori", "shadow_clone", "genjutsu", "copy", "tsukuyomi"};
    public static final String[] NAMES = {"Chidori", "Shadow Clone", "Genjutsu", "Sharingan Copy", "Tsukuyomi"};
    public static final int COUNT = IDS.length;
    public static final double CHIDORI_RAW = 36, CHIDORI_RANGE = 10, GENJUTSU_RANGE = 24;
    public static final int CHIDORI_REST = 400, CLONE_REST = 300, GENJUTSU_REST = 500, CLONE_TICKS = 600, MAX_CLONES = 2, MARK_CAP = 16,
            COPY_REST = 900, COPY_TICKS = 1200, COPY_EFFECTS = 4, TSUKUYOMI_REST = 1800, TSUKUYOMI_TICKS = 100;
    public static final double COPY_RANGE = 16, COPY_SHARE = 0.25, COPY_CAP = 6, TSUKUYOMI_RANGE = 24, TSUKUYOMI_RAW = 30;
    static final net.minecraft.resources.ResourceLocation COPY_ID = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("anime_multiverse", "sharingan_copy");
    static final String COPY_UNTIL = "anime_multiverse_copy_until";

    /** Mode {@code idx} (0..COUNT-1) of the line, cooldown slot {@code cd}. */
    static void press(ManasSkillInstance i, ServerPlayer p, int idx, int cd) {
        if (i.onCoolDown(cd)) { MangekyoSkill.say(p, "You are tired (" + i.getCoolDown(cd) + "s)."); return; }
        switch (idx) {
            case 0 -> { if (chidori(p)) i.setCoolDown(NUSMP.ticksToSeconds(CHIDORI_REST), cd); }
            case 1 -> { if (clone(p)) i.setCoolDown(NUSMP.ticksToSeconds(CLONE_REST), cd); }
            case 2 -> { if (genjutsu(p)) i.setCoolDown(NUSMP.ticksToSeconds(GENJUTSU_REST), cd); }
            case 3 -> { if (copy(p)) i.setCoolDown(NUSMP.ticksToSeconds(COPY_REST), cd); }
            default -> { if (tsukuyomi(p)) i.setCoolDown(NUSMP.ticksToSeconds(TSUKUYOMI_REST), cd); }
        }
    }

    private static boolean pay(ServerPlayer p, double share) {
        if (p.isCreative()) return true;
        var ex = TensuraStorages.getExistenceFrom(p);
        if (ex == null) return true;
        double c = EnergyHelper.getMaxMagicule(p) * share;
        if (ex.getMagicule() < c) { MangekyoSkill.say(p, "Not enough magicules."); return false; }
        ex.setMagicule(ex.getMagicule() - c);
        ex.markDirty();
        return true;
    }

    static LivingEntity inSight(ServerPlayer p, double range) {
        Vec3 a = p.getEyePosition(), b = a.add(p.getLookAngle().scale(range));
        LivingEntity best = null; double bd = Double.MAX_VALUE;
        for (LivingEntity t : p.level().getEntitiesOfClass(LivingEntity.class, new AABB(a, b).inflate(2), t -> t != p && t.isAlive() && !(t instanceof MirrorDoubleEntity d && p.getUUID().equals(d.getOwnerUUID())))) {
            var hit = t.getBoundingBox().inflate(0.5).clip(a, b);
            if (hit.isPresent() && a.distanceToSqr(hit.get()) < bd) { bd = a.distanceToSqr(hit.get()); best = t; }
        }
        return best;
    }

    static boolean chidori(ServerPlayer p) {
        LivingEntity t = inSight(p, CHIDORI_RANGE);
        if (t == null) { MangekyoSkill.say(p, "Nothing in your sight."); return false; }
        if (!pay(p, 8 * SharinganRules.DRAIN_PERCENT_PER_SECOND / 100.0)) return false;
        ServerLevel sl = p.serverLevel();
        Vec3 dir = t.position().subtract(p.position()).multiply(1, 0, 1);
        if (dir.lengthSqr() > 1e-4) { dir = dir.normalize(); p.setDeltaMovement(dir.x * 2.0, 0.15, dir.z * 2.0); p.hurtMarked = true; }       // the lunge
        VfxSpawn.sendFollowing(sl, VfxShape.NARUTO_CHIDORI, p, p.position().add(0, 1.2, 0), 0xFF9FD8FF, 24, 1.0f);
        VfxSpawn.send(sl, VfxShape.NARUTO_CHIDORI, p.position().add(0, 1.2, 0), t.getBoundingBox().getCenter(), 0xFF9FD8FF, 12, 1.0f);
        float dmg = BalanceLaw.damage(p, t, (float) CHIDORI_RAW, 0.5);
        if (dmg > 0f) t.hurt(sl.damageSources().playerAttack(p), dmg);
        sl.playSound(null, p.blockPosition(), net.minecraft.sounds.SoundEvents.LIGHTNING_BOLT_IMPACT, net.minecraft.sounds.SoundSource.PLAYERS, 0.6f, 1.8f);
        MangekyoSkill.say(p, "Chidori!");
        return true;
    }

    static boolean clone(ServerPlayer p) {
        ServerLevel sl = p.serverLevel();
        int have = 0;
        for (MirrorDoubleEntity d : sl.getEntitiesOfClass(MirrorDoubleEntity.class, p.getBoundingBox().inflate(48))) if (d.isAlive() && d.isShadow() && p.getUUID().equals(d.getOwnerUUID())) have++;
        int n = MAX_CLONES - have;
        if (n <= 0) { MangekyoSkill.say(p, "Your clones are already out."); return false; }
        if (!pay(p, 0.1 * n)) return false;
        Vec3 fwd = p.getLookAngle().multiply(1, 0, 1);
        fwd = fwd.lengthSqr() < 1e-4 ? new Vec3(0, 0, 1) : fwd.normalize();
        Vec3 side = new Vec3(-fwd.z, 0, fwd.x);
        for (int k = 0; k < n; k++) {
            Vec3 at = p.position().add(fwd.scale(1.5)).add(side.scale((k % 2 == 0 ? 1 : -1) * (1.5 + k)));
            MirrorDoubleEntity d = NUEntities.MIRROR_DOUBLE.get().create(sl);
            if (d == null) continue;
            d.moveTo(at.x, at.y, at.z, p.getYRot(), 0);
            d.setupShadow(p, 1.0f, CLONE_TICKS);
            sl.addFreshEntity(d);
            VfxSpawn.send(sl, VfxShape.NARUTO_CLONE, at, at, 0xFFE8E8F0, 16, 1.0f);
        }
        MangekyoSkill.say(p, "Shadow Clone Jutsu!");
        return true;
    }

    static boolean genjutsu(ServerPlayer p) {
        if (!SharinganSkill.active(p)) { MangekyoSkill.say(p, "Open your eyes first."); return false; }
        LivingEntity t = inSight(p, GENJUTSU_RANGE);
        if (t == null) { MangekyoSkill.say(p, "Nothing in your sight."); return false; }
        if (!pay(p, 6 * SharinganRules.DRAIN_PERCENT_PER_SECOND / 100.0)) return false;
        t.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, BalanceLaw.controlTicks(t, 100), 0, false, true));
        t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, BalanceLaw.controlTicks(t, 100), 2, false, true));
        t.addEffect(new MobEffectInstance(MobEffects.CONFUSION, BalanceLaw.controlTicks(t, 120), 0, false, true));
        VfxSpawn.send(p.serverLevel(), VfxShape.NARUTO_RIPPLE, t.getBoundingBox().getCenter(), t.getBoundingBox().getCenter(), 0xFFB01030, 24, 1.2f);
        MangekyoSkill.say(p, "Genjutsu: they are caught in your eyes.");
        return true;
    }

    /** Sharingan Copy: read one creature in sight (eyes open). For {@link #COPY_TICKS} ticks you gain up to {@link #COPY_EFFECTS} of its good effects and a quarter of its attack (capped), one copy at a time per player. */
    static boolean copy(ServerPlayer p) {
        if (!SharinganSkill.active(p)) { MangekyoSkill.say(p, "Open your eyes first."); return false; }
        LivingEntity t = inSight(p, COPY_RANGE);
        if (t == null) { MangekyoSkill.say(p, "Nothing in your sight."); return false; }
        if (!pay(p, 4 * SharinganRules.DRAIN_PERCENT_PER_SECOND / 100.0)) return false;
        expire(p, true);
        int n = 0;
        for (MobEffectInstance e : new java.util.ArrayList<>(t.getActiveEffects())) {
            if (n >= COPY_EFFECTS) break;
            if (!e.getEffect().value().isBeneficial()) continue;
            p.addEffect(new MobEffectInstance(e.getEffect(), Math.min(COPY_TICKS, e.getDuration()), e.getAmplifier(), false, true));
            n++;
        }
        double atk = t.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE) == null ? 0 : t.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE);
        var mine = p.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE);
        double gain = Math.min(COPY_CAP, atk * COPY_SHARE);
        if (mine != null && gain > 0) {
            mine.addTransientModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(COPY_ID, gain, net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE));
            p.getPersistentData().putLong(COPY_UNTIL, p.serverLevel().getGameTime() + COPY_TICKS);
        }
        VfxSpawn.send(p.serverLevel(), VfxShape.NARUTO_RIPPLE, t.getBoundingBox().getCenter(), t.getBoundingBox().getCenter(), 0xFFE02828, 16, 0.8f);
        MangekyoSkill.say(p, "Copied: " + t.getName().getString() + (n > 0 ? " (" + n + " effects)" : "") + (gain > 0 ? ", +" + String.format("%.1f", gain) + " attack." : "."));
        return true;
    }

    /** Ends the copy once its time is up (or at once with {@code force}); runs once a second, cheap. */
    static void expire(ServerPlayer p, boolean force) {
        var mine = p.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE);
        if (mine == null || !mine.hasModifier(COPY_ID)) return;
        if (force || p.serverLevel().getGameTime() >= p.getPersistentData().getLong(COPY_UNTIL)) mine.removeModifier(COPY_ID);
    }

    /** Tsukuyomi: needs the Mangekyo or Kamui. One foe in sight is pulled into a dream: held almost still, blind, weak and sick for 5 s, and takes one hit of {@link #TSUKUYOMI_RAW} raw. */
    static boolean tsukuyomi(ServerPlayer p) {
        var sk = io.github.manasmods.manascore.skill.api.SkillAPI.getSkillsFrom(p);
        if (sk.getSkill(NUSkills.MANGEKYO_SHARINGAN.getId()).isEmpty() && sk.getSkill(NUSkills.KAMUI.getId()).isEmpty()) { MangekyoSkill.say(p, "Only the Mangekyo can cast Tsukuyomi."); return false; }
        if (!SharinganSkill.active(p)) { MangekyoSkill.say(p, "Open your eyes first."); return false; }
        LivingEntity t = inSight(p, TSUKUYOMI_RANGE);
        if (t == null) { MangekyoSkill.say(p, "Nothing in your sight."); return false; }
        if (!pay(p, 12 * SharinganRules.DRAIN_PERCENT_PER_SECOND / 100.0)) return false;
        int d = BalanceLaw.controlTicks(t, TSUKUYOMI_TICKS);
        t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, d, 6, false, true));
        t.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, d, 0, false, true));
        t.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, d, 3, false, true));
        t.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, d, 3, false, true));
        t.addEffect(new MobEffectInstance(MobEffects.CONFUSION, d, 0, false, true));
        float dmg = BalanceLaw.damage(p, t, (float) TSUKUYOMI_RAW, 0.5);
        if (dmg > 0f) t.hurt(p.serverLevel().damageSources().magic(), dmg);
        VfxSpawn.send(p.serverLevel(), VfxShape.NARUTO_RIPPLE, t.getBoundingBox().getCenter(), t.getBoundingBox().getCenter(), 0xFF8A0010, 40, 1.6f);
        MangekyoSkill.say(p, "Tsukuyomi: seventy-two hours in a single breath.");
        return true;
    }

    /**
     * The two passives of open eyes, once a second: Dynamic Vision clears Blindness, Darkness and Nausea (the eyes see through them); Chakra Sight (2 tomoe and up) outlines up to {@link #MARK_CAP}
     * hostile creatures within 12 blocks for 2 seconds.
     */
    static void sight(ServerPlayer p, int stage) {
        p.removeEffect(MobEffects.BLINDNESS);
        p.removeEffect(MobEffects.DARKNESS);
        p.removeEffect(MobEffects.CONFUSION);
        if (stage < 2) return;
        List<net.minecraft.world.entity.monster.Monster> near = p.level().getEntitiesOfClass(net.minecraft.world.entity.monster.Monster.class, p.getBoundingBox().inflate(12), m -> m.isAlive());
        for (int k = 0; k < Math.min(MARK_CAP, near.size()); k++) near.get(k).addEffect(new MobEffectInstance(MobEffects.GLOWING, 40, 0, true, false, false));
    }
}
