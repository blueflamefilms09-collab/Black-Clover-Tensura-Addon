package com.newuniverse.nusmp.flight;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.UUID;

/**
 * A broom somebody rides. The rider's own game moves it (as with a boat, so it answers at once) and the server checks the steps as it checks every vehicle. Forward flies where you look, back
 * brakes, sneak gets off. Without a rider it goes back into the bag of whoever rode it, so none are ever left lying in the world.
 */
public class BroomEntity extends Entity {
    private ItemStack item = ItemStack.EMPTY;
    private UUID rider;
    private ServerPlayer last;                                                // who sat on it last, for riders the player list does not know (the self-test's stand-in)
    private int alone, lerpSteps;
    private double lerpX, lerpY, lerpZ, lerpYaw, lerpPitch;

    public BroomEntity(EntityType<? extends BroomEntity> type, Level level) {
        super(type, level);
        setNoGravity(true);                                                   // also tells the server that hanging in the air is no cheat
    }

    /** A broom for {@code p}, who still has to sit on it. An empty {@code item} is a lent one (the exam's) and simply goes away afterwards. */
    public static BroomEntity put(ServerLevel level, ServerPlayer p, ItemStack item) {
        BroomEntity b = Flight.BROOM_ENTITY.get().create(level);
        if (b == null) return null;
        b.item = item;
        b.rider = p.getUUID();
        b.last = p;
        b.moveTo(p.getX(), p.getY() + 0.2, p.getZ(), p.getYRot(), 0);
        level.addFreshEntity(b);
        level.playSound(null, b.blockPosition(), SoundEvents.PHANTOM_FLAP, SoundSource.PLAYERS, 0.6f, 1.4f);
        return b;
    }

    @Override protected void defineSynchedData(SynchedEntityData.Builder b) { }

    @Override
    public void tick() {
        super.tick();
        if (level() instanceof ServerLevel) {
            if (getPassengers().isEmpty()) {
                if (++alone > 5) { pack(); return; }
            } else {
                alone = 0;
                if (tickCount % 10 == 0 && (!Flight.brooms() || Flight.forbidden(level()))) ejectPassengers();
            }
        }
        Player p = getControllingPassenger();
        if (isControlledByLocalInstance()) {
            lerpSteps = 0;
            if (p != null) {
                setYRot(Mth.rotLerp(0.35f, getYRot(), p.getYRot()));
                setXRot(Mth.lerp(0.25f, getXRot(), p.getXRot() * 0.6f));
            }
            steer(p == null ? Vec3.ZERO : p.getLookAngle(), p == null ? 0f : p.zza, p != null);
            move(MoverType.SELF, getDeltaMovement());
        } else if (lerpSteps > 0) {
            lerpPositionAndRotationStep(lerpSteps--, lerpX, lerpY, lerpZ, lerpYaw, lerpPitch);
        }
    }

    void steer(Vec3 look, float forward, boolean ridden) { setDeltaMovement(FlightRules.steer(getDeltaMovement(), look, forward, Flight.broomSpeed(), ridden)); }

    @Override
    public void lerpTo(double x, double y, double z, float yaw, float pitch, int steps) {
        lerpX = x; lerpY = y; lerpZ = z; lerpYaw = yaw; lerpPitch = pitch;
        lerpSteps = Math.max(1, steps);
    }

    /** Back into the bag (or at the feet of a full or fallen rider), and a soft landing. */
    void pack() {
        if (isRemoved() || !(level() instanceof ServerLevel level)) return;
        ServerPlayer p = rider == null ? null : level.getServer().getPlayerList().getPlayer(rider);
        if (p == null) p = last;
        discard();
        if (p != null && p.isAlive()) {
            if (!item.isEmpty() && !p.getInventory().add(item)) p.drop(item, false);
            if (!p.onGround() && !p.isInWater()) Flight.soft(p);
        } else if (!item.isEmpty()) spawnAtLocation(item);
    }

    // ---------------------------------------------------------------- the seat
    @Override protected boolean canAddPassenger(Entity who) { return who instanceof Player && getPassengers().isEmpty(); }
    @Override public Player getControllingPassenger() { return getFirstPassenger() instanceof Player p ? p : null; }
    @Override protected Vec3 getPassengerAttachmentPoint(Entity who, EntityDimensions size, float scale) { return new Vec3(0, 0.5, 0); }

    @Override
    protected void addPassenger(Entity who) {
        super.addPassenger(who);
        if (who instanceof ServerPlayer p) { rider = p.getUUID(); last = p; }
    }

    @Override
    protected void positionRider(Entity who, MoveFunction move) {
        super.positionRider(who, move);
        if (who instanceof LivingEntity l) l.yBodyRot = getYRot();
    }

    @Override public boolean isPickable() { return false; }
    @Override public boolean isPushable() { return false; }
    @Override public boolean causeFallDamage(float distance, float factor, DamageSource why) { return false; }
    @Override protected void checkFallDamage(double y, boolean ground, BlockState state, BlockPos pos) { resetFallDistance(); }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        item = tag.contains("Item") ? ItemStack.parseOptional(registryAccess(), tag.getCompound("Item")) : ItemStack.EMPTY;
        rider = tag.hasUUID("Rider") ? tag.getUUID("Rider") : null;
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        if (!item.isEmpty()) tag.put("Item", item.save(registryAccess()));
        if (rider != null) tag.putUUID("Rider", rider);
    }
}
