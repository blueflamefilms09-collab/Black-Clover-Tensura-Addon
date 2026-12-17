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
    private net.minecraft.world.entity.LivingEntity focus;

    /** The hostile creature with the highest EP within 16 blocks of the wielder, or null (one box query, at most 16 kept). */
    private net.minecraft.world.entity.LivingEntity pickFocus(net.minecraft.server.level.ServerLevel sl, ServerPlayer w) {
        java.util.List<net.minecraft.world.entity.Mob> list = com.newuniverse.nusmp.shishou.ShishouTargets.hostilesNear(sl, w, w.position(), 16.0, 16);
        if (list.isEmpty()) return null;
        double[] ep = new double[list.size()], d2 = new double[list.size()];
        for (int i = 0; i < list.size(); i++) { ep[i] = com.newuniverse.nusmp.shishou.ShishouAiGoal.epOf(list.get(i)); d2[i] = list.get(i).distanceToSqr(w); }
        int at = com.newuniverse.nusmp.shishou.ShishouAiRules.best(ep, d2);
        return at < 0 ? null : list.get(at);
    }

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
        float face = yaw;
        // lane shinso-ui (owner, item 11): while her Authority acts she picks the highest-EP hostile near the wielder (one query every 10 ticks, at most 16 creatures, 16 blocks), floats out to meet it and faces it
        if (open() && com.newuniverse.nusmp.shishou.ShishouConfig.ladyAi() && level() instanceof net.minecraft.server.level.ServerLevel sl) {
            if (tickCount % 10 == 0 || focus != null && !focus.isAlive()) focus = pickFocus(sl, w);
            if (focus != null && focus.isAlive()) {
                Vec3 t = focus.position();
                Vec3 away = w.position().subtract(t);
                Vec3 dir = away.lengthSqr() < 1.0e-4 ? new Vec3(0, 0, 1) : new Vec3(away.x, 0, away.z).normalize();
                want = t.add(dir.scale(3.0)).add(0, 1.5 + bob, 0);
                face = (float) (Math.toDegrees(Math.atan2(-(t.x - getX()), t.z - getZ())));
            }
        } else focus = null;
        Vec3 now = position();
        Vec3 next = now.distanceToSqr(want) > 400 ? want : now.add(want.subtract(now).scale(focus != null ? 0.3 : 0.25));
        moveTo(next.x, next.y, next.z, face, 0f);
        setYHeadRot(face);
        setYBodyRot(face);
    }
}
