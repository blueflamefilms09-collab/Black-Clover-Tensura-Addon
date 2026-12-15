package com.newuniverse.nusmp.shishou.system;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.UUID;

/**
 * Why (6.7.2): the System Lady as a body in the world, a slim player-model NPC with a halo and wings (client: {@code SystemLadyRenderer}). She is a pure server-side follower: she hovers behind
 * and to the right of the wielder she belongs to while the story scene (from the angel beat to the farewell) or her Authority runs, and discards herself the moment that is over, the wielder is
 * gone, or she has lived {@link #MAX_AGE} ticks (a hard bound, so no stray one can stay). She is never saved, cannot be hurt, pushed, leashed or talked to, has no AI and no pathfinding, and
 * does no work except one position update per tick. At most one exists per wielder ({@link SystemLadyService}).
 */
public class SystemLadyEntity extends PathfinderMob {
    /** Hard lifetime: the scene lasts about 62 s and the Authority 30 s; five minutes is the safety stop. */
    public static final int MAX_AGE = 6000;
    private static final EntityDataAccessor<Boolean> OPEN = SynchedEntityData.defineId(SystemLadyEntity.class, EntityDataSerializers.BOOLEAN);

    private UUID owner;

    public SystemLadyEntity(EntityType<? extends SystemLadyEntity> type, Level level) {
        super(type, level);
        setNoGravity(true);
        setInvulnerable(true);
        noPhysics = true;
    }

    public static AttributeSupplier.Builder attributes() { return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 20.0); }

    @Override protected void defineSynchedData(SynchedEntityData.Builder b) { super.defineSynchedData(b); b.define(OPEN, false); }

    /** True while the wings are spread wide (her Authority is acting). */
    public boolean open() { return entityData.get(OPEN); }
    public void setOpen(boolean v) { entityData.set(OPEN, v); }
    public void setOwner(UUID id) { owner = id; }
    public UUID owner() { return owner; }

    @Override protected void registerGoals() { }
    @Override public boolean hurt(DamageSource s, float a) { return s.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY) && super.hurt(s, a); }
    @Override public boolean isPushable() { return false; }
    @Override public boolean canBeLeashed() { return false; }
    @Override public boolean shouldBeSaved() { return false; }
    @Override public boolean removeWhenFarAway(double d) { return true; }
    @Override public boolean isAffectedByPotions() { return false; }
    @Override public boolean isOnFire() { return false; }

    @Override public void addAdditionalSaveData(CompoundTag t) { }
    @Override public void readAdditionalSaveData(CompoundTag t) { }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) return;
        Player p = owner == null ? null : level().getPlayerByUUID(owner);
        if (!(p instanceof ServerPlayer w) || !w.isAlive() || tickCount > MAX_AGE || !SystemService.ladyVisible(w)) { discard(); return; }
        setOpen(SystemService.ladyActing(w));
        float yaw = w.getYRot();
        double rad = Math.toRadians(yaw);
        Vec3 fwd = new Vec3(-Math.sin(rad), 0, Math.cos(rad));
        Vec3 right = new Vec3(-Math.cos(rad), 0, -Math.sin(rad));
        double bob = Math.sin(tickCount * 0.12) * 0.12;
        Vec3 want = w.position().add(fwd.scale(-1.1)).add(right.scale(0.9)).add(0, 0.55 + bob, 0);
        Vec3 now = position();
        Vec3 next = now.distanceToSqr(want) > 100 ? want : now.add(want.subtract(now).scale(0.25));
        moveTo(next.x, next.y, next.z, yaw, 0f);
        setYHeadRot(yaw);
        setYBodyRot(yaw);
    }
}
