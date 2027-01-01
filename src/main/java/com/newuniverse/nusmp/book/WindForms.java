package com.newuniverse.nusmp.book;

import com.newuniverse.nusmp.vfx.VfxShape;
import com.newuniverse.nusmp.vfx.VfxSpawn;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * Why (owner): Yuno's spirit forms are armour that is worn, not a moment. The Wind entry of the armour policy lists them as armour pages; the style is the place in {@link #NAMES}. The spell of the page
 * (Boreas' blast, Euros' lance of wind, ...) runs once, when the form goes on. Only Zephyr has a power that lasts: the flight and the turned-aside shots it always had, now as long as it is worn.
 */
public final class WindForms {
    private WindForms() {}

    static final String MAGIC = "WIND";
    static final List<String> NAMES = List.of("Spirit of Zephyr", "Spirit of Boreas", "Spirit of Euros", "Spirit of Notos", "Saint Spirit of Zephyr");

    static String name(int style) { return NAMES.get(Math.floorMod(style, NAMES.size())); }

    /** Zephyr as a worn form keeps itself up ({@link #tick}); inside a Spirit Dive, or with the times switched off, the page does its old thirty seconds. */
    static boolean worn(ServerPlayer p) {
        ArmourRules.Held h = ArmourState.held(p);
        return ArmourTimes.on() && (h == null || !h.form() || !MAGIC.equals(h.magic()));
    }

    /** Every tick of the armour engine for a wearer: Zephyr's effects once a second, its look every five seconds, its wind against shots every fourth tick. */
    static void tick(ServerPlayer p, int style, long now) {
        if (style != 0) return;
        if (ArmourRules.secondDue(now)) effects(p, 60);
        if (ArmourRules.refreshDue(now)) look(p, ArmourRules.REFRESH_EVERY);
        if (now % 4 == 0) turnShots(p);
    }

    static void look(ServerPlayer p, int ticks) { VfxSpawn.sendFollowing(p.serverLevel(), VfxShape.WIND_ZEPHYR, p, p.position().add(0, 1, 0), 0, ticks, 1f); }

    static void effects(ServerPlayer p, int ticks) {
        p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, ticks, 2));
        p.addEffect(new MobEffectInstance(MobEffects.JUMP, ticks, 2));
        p.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, ticks, 0));
        p.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, ticks, 1));
    }

    static void turnShots(ServerPlayer p) {
        for (Projectile pr : p.serverLevel().getEntitiesOfClass(Projectile.class, p.getBoundingBox().inflate(3))) {
            if (pr.getOwner() == p || (pr.getOwner() instanceof LivingEntity o && o.isAlliedTo(p))) continue;
            Vec3 away = pr.position().subtract(p.position()).normalize().scale(1.2);
            pr.setDeltaMovement(away);
            pr.hurtMarked = true;
        }
    }
}
