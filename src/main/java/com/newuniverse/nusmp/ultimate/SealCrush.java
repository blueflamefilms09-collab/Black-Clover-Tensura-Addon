package com.newuniverse.nusmp.ultimate;

import com.newuniverse.nusmp.balance.BalanceLaw;
import com.newuniverse.nusmp.book.GrimoireBook;
import com.newuniverse.nusmp.heroweapon.weapon.kit.Foes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * Why: the state of one crushing Grand Seal of Ages: whom it closes on, where, and who is caught. It lives inside the cast's session in {@link UltimateManager}, which owns the tick, the damage and the end; {@link #end}
 * gives every caught foe its size back and is called on every way a cast can end. The size is a transient modifier, so it is never saved. Cost: one ray per 40 ticks of wind-up while nobody is locked, one area query at
 * the release, then at most 24 known foes three times.
 */
final class SealCrush {
    private static final ResourceLocation SIZE = ResourceLocation.fromNamespaceAndPath("anime_multiverse", "ultimate_seal_crush");

    LivingEntity target;
    Vec3 centre;
    private List<LivingEntity> caught = List.of();

    SealCrush(ServerPlayer p) { aim(p); }

    private void aim(ServerPlayer p) {
        LivingEntity t = GrimoireBook.target(p, SealCrushRules.RANGE);
        if (t != null && Foes.isFoe(p, t) && (UltimateConfig.hitPlayers() || !(t instanceof Player))) {
            target = t;
            centre = t.position();
            return;
        }
        HitResult spot = p.pick(SealCrushRules.RANGE, 1f, false);
        Vec3 look = p.getViewVector(1f).multiply(1, 0, 1).normalize();
        centre = spot.getType() == HitResult.Type.MISS ? p.position().add(look.scale(SealCrushRules.SPOT_AHEAD)) : spot.getLocation();
    }

    /** The wind-up: the seal stays on the locked foe while it is alive and in reach; without one it looks again when the picture is renewed. */
    void follow(ServerPlayer p, int age) {
        if (target != null && (target.isRemoved() || !target.isAlive() || target.level() != p.level() || target.distanceToSqr(p) > SealCrushRules.RANGE * SealCrushRules.RANGE)) target = null;
        if (target != null) centre = target.position();
        else if (age % UltimateRules.CHARGE_FX_PERIOD == 0) aim(p);
    }

    void close(ServerPlayer p, double radius) { caught = UltimateManager.foes(p, centre, radius); }

    /** The caught foes this crush reaches: whoever died, left the world or got twice the size of the cube away is free. */
    List<LivingEntity> held(ServerPlayer p, double radius) {
        return caught.stream().filter(t -> !t.isRemoved() && t.isAlive() && t.level() == p.level() && t.distanceToSqr(centre) <= 4 * radius * radius).toList();
    }

    /** After the damage of a crush: the foe gets smaller, and the last crush ends one that is nearly dead. */
    void press(ServerPlayer p, LivingEntity t, int crush) {
        if (!t.isAlive()) return;
        boolean boss = BalanceLaw.isBoss(t);
        AttributeInstance size = t.getAttribute(Attributes.SCALE);
        if (size != null) size.addOrUpdateTransientModifier(new AttributeModifier(SIZE, SealCrushRules.shrink(crush, boss), AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        if (SealCrushRules.finishes(crush, t.getHealth(), t.getMaxHealth(), boss, t instanceof Player)) t.hurt(p.damageSources().indirectMagic(p, p), Float.MAX_VALUE);
    }

    void end() {
        for (LivingEntity t : caught) {
            AttributeInstance size = t.getAttribute(Attributes.SCALE);
            if (size != null) size.removeModifier(SIZE);
        }
        caught = List.of();
        target = null;
    }
}
