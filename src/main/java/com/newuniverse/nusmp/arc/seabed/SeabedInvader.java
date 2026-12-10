package com.newuniverse.nusmp.arc.seabed;

import com.newuniverse.nusmp.arc.early.EarlyBoss;
import com.newuniverse.nusmp.arc.early.EarlyMoves;
import com.newuniverse.nusmp.entity.zogratis.Tells;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Why (5.49.0): what Zarick and Zuta share: where the chest and facing are, and the three floor tells (disc, lane, ring) every move of theirs uses, so each fight stays a few
 * short methods. Cost: no spawns, no block changes.
 */
public abstract class SeabedInvader extends EarlyBoss {
    protected static final int WARN = 0xFF4A4A;

    protected SeabedInvader(EntityType<? extends SeabedInvader> type, Level level) { super(type, level); }

    protected abstract int rgb();
    protected abstract int accent();

    protected Vec3 chest() { return position().add(0, getBbHeight() * 0.7, 0); }
    protected Vec3 facing() { return EarlyMoves.flat(getViewVector(1f), new Vec3(0, 0, 1)); }
    protected int argb() { return 0xFF000000 | rgb(); }

    protected void tellDisc(LivingEntity t, int left, int total, double radius, double follow) {
        if (!(level() instanceof ServerLevel sl)) return;
        Vec3 m = aimMark(t, left, total, follow);
        boolean locked = (total - left) / (double) Math.max(1, total) >= follow;
        Tells.ring(sl, m, radius, locked ? WARN : accent(), 1.4f, (int) Math.min(72, 14 + radius * 5));
        Tells.ring(sl, m, Math.max(0.6, radius * left / Math.max(1, total)), rgb(), 1.1f, 24);
        Tells.column(sl, m, 4, accent());
    }

    protected void tellLane(LivingEntity t, int left, int total, double length, double half) {
        if (!(level() instanceof ServerLevel sl)) return;
        Vec3 m = aimMark(t, left, total, 0.5);
        Vec3 dir = EarlyMoves.flat(m.subtract(position()), getViewVector(1f)), o = chest(), end = o.add(dir.scale(length));
        Vec3 side = new Vec3(-dir.z, 0, dir.x).scale(half);
        boolean locked = (total - left) / (double) Math.max(1, total) >= 0.5;
        Tells.line(sl, o.add(side), end.add(side), locked ? WARN : accent());
        Tells.line(sl, o.subtract(side), end.subtract(side), locked ? WARN : accent());
        Tells.gather(sl, o, 0.5, accent(), 3);
    }

    protected void tellRing(int left, int total, double radius) {
        if (!(level() instanceof ServerLevel sl)) return;
        Tells.ring(sl, position(), Math.max(1.5, radius * (total - left) / Math.max(1, total)), rgb(), 1.3f, 36);
        Tells.ring(sl, position(), radius, accent(), 1.0f, 36);
    }

    /** Drags a foe toward {@code to} by up to {@code blocks} (a velocity, so walls still stop it). */
    protected static void pull(LivingEntity e, Vec3 to, double blocks) {
        Vec3 d = to.subtract(e.position()).multiply(1, 0, 1);
        if (d.lengthSqr() < 1e-4) return;
        double speed = Math.min(2.2, 0.35 + blocks * 0.12);
        e.setDeltaMovement(e.getDeltaMovement().add(d.normalize().scale(speed)).add(0, 0.2, 0));
        e.hurtMarked = true;
    }

    protected static void root(LivingEntity e, int ticks) {
        e.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN, ticks, 6));
        e.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.JUMP, ticks, 128));
    }

    @Override
    protected void onChannelBroken() {
        say("Tch. You cut it.");
        stagger(60, 1.5f);
    }

}
