package com.newuniverse.nusmp.gacha;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;

/**
 * The everyday sense of one card follower: who is after it or its owner, eating, falling back, getting out of lava, a stroll while the owner stands still. {@link FollowerWitsRules} decides, the follower's one
 * goal asks. SERVER {@code followerWits=false} = as before. Worst case per follower: one entity query a second for danger, one more a second for food while it is hungry, one path request per ten ticks, four small particle
 * packets a meal. No blocks are touched, nothing is stored.
 */
final class FollowerWits {
    private final GachaFollowerEntity f;
    private int mealWait, meal, backLeft, backWait, ownerStill, strollAt = 200;
    private boolean strolling, fromPack;
    private ItemStack bite = ItemStack.EMPTY;
    private ItemEntity food;
    private LivingEntity danger;
    private Vec3 ownerAt = Vec3.ZERO;

    FollowerWits(GachaFollowerEntity f) { this.f = f; }

    static boolean on() { return com.newuniverse.nusmp.NUConfig.FOLLOWER_WITS.get(); }

    float hp() { return f.getHealth() / Math.max(1f, f.getMaxHealth()); }

    /** For the admin command: it may eat and fall back at once. */
    void hungry() { mealWait = 0; backWait = 0; }

    String doing() { return meal > 0 ? "eating" : backLeft > 0 ? "falling back" : food != null ? "going for food" : strolling ? "strolling" : danger != null ? "watching a foe" : "at ease"; }

    /** Every tick, before anything else. */
    void tick(Player o) {
        if (mealWait > 0) mealWait--;
        if (backWait > 0) backWait--;
        if (backLeft > 0 && (--backLeft == 0 || hp() >= FollowerWitsRules.RESTED)) { backLeft = 0; backWait = FollowerWitsRules.BACK_WAIT; }
        if (f.tickCount % 10 == 0) {
            ownerStill = o.position().distanceToSqr(ownerAt) < 0.04 ? ownerStill + 10 : 0;
            ownerAt = o.position();
            if (f.isInLava() && o.onGround() && !o.isInLava() && f.level() == o.level()) { f.moveTo(o.getX(), o.getY(), o.getZ()); f.getNavigation().stop(); f.clearFire(); }
        }
    }

    /** Whoever attacks the follower, or is about to attack it or its owner; looked for once a second. */
    LivingEntity danger(Player o) {
        LivingEntity by = f.getLastHurtByMob();
        if (foe(by) && f.tickCount - f.getLastHurtByMobTimestamp() < 100) return danger = by;
        if ((f.tickCount / 10 + f.getId()) % 2 == 0) {
            danger = f.level().getEntitiesOfClass(Mob.class, f.getBoundingBox().inflate(FollowerWitsRules.WATCH), m -> foe(m) && (m.getTarget() == o || m.getTarget() == f))
                    .stream().min(Comparator.comparingDouble(m -> m.distanceToSqr(o))).orElse(null);
        }
        return foe(danger) ? danger : (danger = null);
    }

    private boolean foe(LivingEntity e) {
        return e != null && e != f && e.isAlive() && !(e instanceof Player) && !(e instanceof GachaFollowerEntity) && e.level() == f.level() && !(e instanceof net.minecraft.world.entity.OwnableEntity t && f.owner().equals(t.getOwnerUUID()));
    }

    /** True while it falls back behind its owner: it walks there and does nothing else but heal. */
    boolean fallBack(Player o, LivingEntity from) {
        if (backLeft <= 0) {
            if (!FollowerWitsRules.fallsBack(f.cardInfo().role(), hp(), backWait)) return false;
            backLeft = FollowerWitsRules.BACK;
        }
        if (f.tickCount % 10 == 0) {
            Vec3 away = o.position().subtract(from.position()).multiply(1, 0, 1);
            Vec3 to = o.position().add(away.lengthSqr() < 1e-4 ? new Vec3(0, 0, 3) : away.normalize().scale(4));
            f.getNavigation().moveTo(to.x, to.y, to.z, 1.35);
        }
        return true;
    }

    /** True while it eats or walks to food. */
    boolean eat(LivingEntity foe, boolean mayWalk) {
        double far = foe == null ? 1000 : f.distanceTo(foe);
        int calm = f.getLastHurtByMob() == null ? 1000 : f.tickCount - f.getLastHurtByMobTimestamp();
        if (meal > 0) {
            f.getNavigation().stop();
            if (--meal % 8 == 0) {
                f.swing(InteractionHand.MAIN_HAND);
                f.level().playSound(null, f.blockPosition(), SoundEvents.GENERIC_EAT, SoundSource.NEUTRAL, 0.7f, 0.9f + f.getRandom().nextFloat() * 0.2f);
                Vec3 mouth = f.getEyePosition().add(f.getLookAngle().scale(0.4)).add(0, -0.15, 0);
                if (f.level() instanceof ServerLevel l) l.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, bite), mouth.x, mouth.y, mouth.z, 5, 0.08, 0.05, 0.08, 0.04);
            }
            if (meal == 0) {
                var fp = bite.get(DataComponents.FOOD);
                f.heal(f.getMaxHealth() * (fromPack ? FollowerWitsRules.PACK_MEAL : FollowerWitsRules.found(fp == null ? 0 : fp.nutrition())));
                mealWait = fromPack ? FollowerWitsRules.PACK_WAIT : FollowerWitsRules.FOUND_WAIT;
                bite = ItemStack.EMPTY;
            }
            return true;
        }
        if (!FollowerWitsRules.eats(hp(), calm, mealWait, backLeft > 0, far)) { food = null; return false; }
        if (mayWalk && foe == null && f.tickCount % 20 == 0) {
            food = f.level().getEntitiesOfClass(ItemEntity.class, f.getBoundingBox().inflate(FollowerWitsRules.FOOD), i -> i.isAlive() && plain(i.getItem())).stream().min(Comparator.comparingDouble(i -> i.distanceToSqr(f))).orElse(null);
            if (food != null) f.getNavigation().moveTo(food, 1.1);
        }
        if (food != null && food.isAlive() && !f.getNavigation().isDone() && f.distanceToSqr(food) > 2.25) return true;
        boolean there = food != null && food.isAlive() && f.distanceToSqr(food) <= 2.25;
        if (!there && f.tickCount % 20 != 0) return false;                                      // looked for food first
        fromPack = !there;
        bite = there ? food.getItem().copyWithCount(1) : new ItemStack(Items.BREAD);
        if (there) { ItemStack left = food.getItem().copy(); left.shrink(1); if (left.isEmpty()) food.discard(); else food.setItem(left); }
        food = null;
        meal = FollowerWitsRules.MEAL;
        return true;
    }

    /** Ordinary food only: nothing rare, nothing with an effect (rotten flesh, golden apples, brews stay where they lie). */
    private static boolean plain(ItemStack s) {
        var fp = s.get(DataComponents.FOOD);
        return fp != null && fp.effects().isEmpty() && s.getRarity() == Rarity.COMMON;
    }

    /** True while it strolls round an owner who stands still. */
    boolean stroll(Player o) {
        if (ownerStill < 100) { strolling = false; return false; }
        if (strolling) { if (f.getNavigation().isDone()) { strolling = false; strollAt = f.tickCount + 160 + f.getRandom().nextInt(200); } return true; }
        if (f.tickCount < strollAt) { if (f.tickCount % 80 < 30 && f.distanceToSqr(o) < 64) f.getLookControl().setLookAt(o); return false; }
        strollAt = f.tickCount + 100;
        Vec3 to = LandRandomPos.getPos(f, 6, 3);
        if (to == null || to.distanceToSqr(o.position()) > 49) return false;
        return strolling = f.getNavigation().moveTo(to.x, to.y, to.z, 0.8);
    }
}
