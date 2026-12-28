package com.newuniverse.nusmp.skill.summon;

import com.newuniverse.nusmp.audio.MobSoundSet;
import com.newuniverse.nusmp.audio.ModSounds;
import com.newuniverse.nusmp.skill.rules.SummonVoices;

import com.newuniverse.nusmp.skill.SummonerPower;
import com.newuniverse.nusmp.skill.rules.SummonSpecies;
import com.newuniverse.nusmp.skill.rules.SummonerFightRules;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.UUID;

/**
 * Why: the one creature type behind every Hell Mode summon of the Summoner (docs/summoner_creatures.md): which of the twelve it is (Hayate, Cerorin, Rocanel, Mira, Hatch, Tsubame, Solarin,
 * Genbu, Ellie, Okiyosan, Dradra, Merus) is one synced number, so a species adds no entity type and no packet of its own. It is a plain {@link PathfinderMob} with melee and the vanilla navigation
 * (ground or flying by species); the Summoner's upkeep ({@code Summons.tick}) gives it targets, keeps it near its owner and expires it, exactly as it did the vanilla wolf, golem and vex.
 * Its blow carries the species' effect ({@link SummonSpecies.Blow}). A <b>performer</b> is the same creature shown by a cast (the Dragon cast shows Dradra): invulnerable, harmless, no goals, plays its
 * {@code ability} clip and removes itself after its life ({@link SummonSpecies#performerTicks}), or at once when its owner is gone or far away.
 *
 * <p>Cost (rule 11): vanilla AI for one target, no scan of its own, no packet of its own beyond the vanilla entity data (species, performer flag); the owner's cap bounds the creatures
 * ({@code SummonRules.HARD_CAP}) and a performer lives at most four seconds with one per owner. Nothing is saved for a performer. Server decides everything; the client only draws the clip.
 */
public final class SummonBeast extends PathfinderMob implements GeoEntity {
    private static final EntityDataAccessor<Integer> SPECIES = SynchedEntityData.defineId(SummonBeast.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> PERFORMER = SynchedEntityData.defineId(SummonBeast.class, EntityDataSerializers.BOOLEAN);
    /** True while the follower casts a real Tensura skill (6.76.0): the client plays its "ability" clip. */
    private static final EntityDataAccessor<Boolean> CASTING = SynchedEntityData.defineId(SummonBeast.class, EntityDataSerializers.BOOLEAN);
    /** Miren: the card skin the owner wears (0 = none, 1..n from {@code MirenRules.skin}); drawn as a tint by the client. Synced, never saved with the creature (it is set again when it is called). */
    private static final EntityDataAccessor<Integer> SKIN = SynchedEntityData.defineId(SummonBeast.class, EntityDataSerializers.INT);
    private static final String K_SPECIES = "Species";
    /** The owner key of every summon (SummonerSkill.OWNER_KEY); a literal here because that class is package-private. */
    private static final String OWNER_KEY = "nusmp_owner";

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private UUID performerOwner;
    private int performerLife;

    public SummonBeast(EntityType<? extends SummonBeast> type, Level level) {
        super(type, level);
        this.xpReward = 0;
        setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes().add(Attributes.MAX_HEALTH, 30).add(Attributes.MOVEMENT_SPEED, 0.3).add(Attributes.ATTACK_DAMAGE, 5)
                .add(Attributes.FOLLOW_RANGE, 32).add(Attributes.FLYING_SPEED, 0.6).add(Attributes.KNOCKBACK_RESISTANCE, 0.3);
    }

    // ---------------------------------------------------------------- species
    public SummonSpecies species() {
        SummonSpecies s = SummonSpecies.byIndex(entityData.get(SPECIES));
        return s == null ? SummonSpecies.HAYATE : s;
    }

    /** Set once by the creator, before the creature is added: the species, its speed and its box. */
    public void setSpecies(SummonSpecies s) {
        entityData.set(SPECIES, s.ordinal());
        getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(s.speed);
        if (s.flying) getAttribute(Attributes.FLYING_SPEED).setBaseValue(s.speed * 2.0);
        refreshDimensions();
    }

    public boolean isPerformer() { return entityData.get(PERFORMER); }

    /** Makes this creature a performer for {@code owner}: harmless, invulnerable, with no goals, gone after {@code ticks}. */
    public void makePerformer(UUID owner, int ticks) {
        entityData.set(PERFORMER, true);
        performerOwner = owner;
        getPersistentData().putUUID(OWNER_KEY, owner);   // marks it as the owner's side: area skills never take it for a foe (it is not tagged as a summon, so it never counts toward the cap)
        performerLife = Math.max(10, Math.min(120, ticks));
        setInvulnerable(true);
        setNoAi(false);
        goalSelector.removeAllGoals(g -> true);
        targetSelector.removeAllGoals(g -> true);
        setNoGravity(species().flying);
    }

    public UUID performerOwner() { return performerOwner; }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        super.defineSynchedData(b);
        b.define(SPECIES, 0);
        b.define(PERFORMER, false);
        b.define(CASTING, false);
        b.define(SKIN, 0);
    }

    public int skin() { return entityData.get(SKIN); }

    public void setSkin(int skin) { if (skin != entityData.get(SKIN)) entityData.set(SKIN, Math.max(0, skin)); }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (SPECIES.equals(key)) refreshDimensions();
    }

    @Override
    protected EntityDimensions getDefaultDimensions(Pose pose) {
        SummonSpecies s = species();
        return EntityDimensions.scalable(s.width, s.height);
    }

    // ---------------------------------------------------------------- movement and goals
    @Override
    protected PathNavigation createNavigation(Level level) {
        return species().flying ? new FlyingPathNavigation(this, level) : new GroundPathNavigation(this, level);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.2, true));
        goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 10f));
        goalSelector.addGoal(4, new RandomLookAroundGoal(this));
    }

    @Override
    public void setSpeed(float speed) { super.setSpeed(speed); }

    /** The flying species hover: the move control changes with the species, set at the first tick. */
    private boolean moveSet;

    private void ensureMove() {
        if (moveSet) return;
        moveSet = true;
        if (species().flying) {
            this.moveControl = new FlyingMoveControl(this, 20, true);
            this.navigation = createNavigation(level());
        } else this.moveControl = new MoveControl(this);
    }

    // ---------------------------------------------------------------- tick, combat
    @Override
    public void tick() {
        ensureMove();
        super.tick();
        if (level().isClientSide) return;
        if (isPerformer()) {
            if (--performerLife <= 0 || (tickCount % 10 == 0 && !performerOwnerNear())) discard();
        } else {
            if (tickCount == 1) com.newuniverse.nusmp.skill.summon.hell.FollowerMagic.calm(this);
            if (species().flying && !isNoGravity()) setNoGravity(true);
            boolean casting = com.newuniverse.nusmp.skill.summon.hell.FollowerMagic.casting(this);
            if (casting != entityData.get(CASTING)) entityData.set(CASTING, casting);
            if (casting) { com.newuniverse.nusmp.skill.summon.hell.FollowerMagic.tick(this, getTarget()); getNavigation().stop(); }   // a real Tensura skill: stand still and cast
            if ((tickCount + getId()) % 40 == 0 && getPersistentData().hasUUID(MirenEntity.FOE_KEY) && !com.newuniverse.nusmp.skill.MirenTrials.foeWanted(this)) { discard(); return; }   // a creature of Miren's whose card game is over
            if ((tickCount + getId()) % 10 == 0) com.newuniverse.nusmp.skill.SummonerSpecialRunner.tick(this);   // 6.76.0: the creature's own special move (file 2), at most one check per ten ticks
        }
    }

    private boolean performerOwnerNear() {
        if (performerOwner == null) return false;
        ServerPlayer p = level().getServer() == null ? null : level().getServer().getPlayerList().getPlayer(performerOwner);
        return p != null && p.isAlive() && p.level() == level() && p.distanceToSqr(this) < 48.0 * 48.0;
    }

    // ---------------------------------------------------------------- voice: the mod's creature sound sets, by species. Performers and the setting summonSounds = false are silent.
    private net.minecraft.sounds.SoundEvent voice(MobSoundSet.Cue cue) {
        return isPerformer() || !com.newuniverse.nusmp.NUConfig.summonSounds() ? null : ModSounds.event(SummonVoices.family(species().id), cue);
    }
    @Override protected net.minecraft.sounds.SoundEvent getAmbientSound() { return voice(MobSoundSet.Cue.AMBIENT); }
    @Override protected net.minecraft.sounds.SoundEvent getHurtSound(DamageSource src) { return voice(MobSoundSet.Cue.HURT); }
    @Override protected net.minecraft.sounds.SoundEvent getDeathSound() { return voice(MobSoundSet.Cue.DEATH); }
    @Override public int getAmbientSoundInterval() { return 320; }                                   // a swarm of followers must not chatter
    @Override protected float getSoundVolume() { return 0.55f; }
    @Override public float getVoicePitch() { return super.getVoicePitch() * MobSoundSet.sizeShift(species().height / 1.5f); }

    @Override
    public boolean doHurtTarget(net.minecraft.world.entity.Entity target) {
        if (isPerformer()) return false;
        boolean hit = realHit(target);
        var swing = hit ? voice(MobSoundSet.Cue.ATTACK) : null;
        if (swing != null) playSound(swing, getSoundVolume(), getVoicePitch());
        if (hit && target instanceof LivingEntity t) {
            switch (species().blow) {
                case POISON -> t.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 1));
                case FIRE -> t.igniteForSeconds(6);
                case SLOW -> t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 2));
                case WEAKEN -> t.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 120, 0));
                case KNOCK -> t.push(getLookAngle().x * 0.8, 0.35, getLookAngle().z * 0.8);
                case BITE -> t.addEffect(new MobEffectInstance(MobEffects.WITHER, 40, 0));
                default -> { }
            }
        }
        return hit;
    }

    /**
     * 6.76.0: with the SERVER setting summonerRealFighters the blow goes through the pack's power rules ({@link SummonerPower}: rank, command, BalanceLaw, swarm share, never below the old hit);
     * a follower without fight numbers, or the setting off, hits as before.
     */
    private boolean realHit(net.minecraft.world.entity.Entity target) {
        if (target instanceof LivingEntity victim && !level().isClientSide && getPersistentData().contains(SummonerPower.K_RANK)) {
            UUID owner = ownerOf();
            ServerPlayer op = owner == null || level().getServer() == null ? null : level().getServer().getPlayerList().getPlayer(owner);
            if (op != null && op.isAlive() && op != victim) {
                float amount = SummonerPower.hitValue(this, op, victim, getAttributeValue(Attributes.ATTACK_DAMAGE), 1.0);
                if (amount >= 0f) return SummonerPower.strike(this, op, victim, amount);
            }
        }
        return super.doHurtTarget(target);
    }

    // ---------------------------------------------------------------- riding (Griff, Vespergriff, Solwing: the owner and one ally, 6.76.0)
    @Override
    public net.minecraft.world.InteractionResult mobInteract(Player p, net.minecraft.world.InteractionHand hand) {
        if (!level().isClientSide && species().rideable() && !isPerformer() && p instanceof ServerPlayer sp) {
            UUID owner = ownerOf();
            ServerPlayer op = owner == null || level().getServer() == null ? null : level().getServer().getPlayerList().getPlayer(owner);
            boolean mine = owner != null && owner.equals(sp.getUUID()), friend = op != null && !mine && sp.isAlliedTo(op) && getControllingPassenger() != null;   // an ally may sit behind the owner
            if ((mine || friend) && getPassengers().size() < 2 && !sp.isPassenger()) { sp.startRiding(this); return net.minecraft.world.InteractionResult.SUCCESS; }
        }
        return super.mobInteract(p, hand);
    }

    @Override protected boolean canAddPassenger(net.minecraft.world.entity.Entity e) { return species().rideable() && e instanceof Player && getPassengers().size() < 2; }

    @Override
    public LivingEntity getControllingPassenger() {
        UUID owner = ownerOf();
        for (net.minecraft.world.entity.Entity e : getPassengers()) if (e instanceof Player p && p.getUUID().equals(owner)) return p;
        return null;
    }

    @Override
    public void travel(net.minecraft.world.phys.Vec3 input) {
        if (isAlive() && species().rideable() && getControllingPassenger() instanceof Player p) {
            setYRot(p.getYRot()); yRotO = getYRot(); setXRot(p.getXRot() * 0.5F); setRot(getYRot(), getXRot()); yBodyRot = getYRot(); yHeadRot = getYRot();
            double speed = getAttributeValue(Attributes.FLYING_SPEED) * 1.2;
            net.minecraft.world.phys.Vec3 look = p.getLookAngle();
            net.minecraft.world.phys.Vec3 move = net.minecraft.world.phys.Vec3.ZERO;
            if (p.zza > 0) move = look.scale(speed); else if (p.zza < 0) move = look.scale(-speed * 0.4);
            if (p.xxa != 0) move = move.add(new net.minecraft.world.phys.Vec3(-look.z, 0, look.x).normalize().scale(-p.xxa * speed * 0.5));
            setNoGravity(true);
            setDeltaMovement(move);
            move(net.minecraft.world.entity.MoverType.SELF, move);
            return;
        }
        super.travel(input);
    }

    /** A creature that fights for its owner is on the owner's side: the owner, the owner's other followers and the owner's allies (the pack, file 3). */
    @Override
    public boolean isAlliedTo(net.minecraft.world.entity.Entity other) {
        UUID owner = ownerOf();
        if (owner != null && other != null) {
            if (owner.equals(other.getUUID())) return true;
            var d = other.getPersistentData();
            if (d.hasUUID(OWNER_KEY) && owner.equals(d.getUUID(OWNER_KEY))) return true;
            ServerPlayer op = level().getServer() == null ? null : level().getServer().getPlayerList().getPlayer(owner);
            if (op != null && op.isAlliedTo(other)) return true;
        }
        return super.isAlliedTo(other);
    }

    /** A performer can not be hurt; a real summon can not be hurt by its own owner (an area skill of theirs never reaches it either, see SkillTargets). */
    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (isPerformer() && !source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) return false;
        if (!level().isClientSide && source.getEntity() instanceof ServerPlayer sp && sp.getUUID().equals(ownerOf())) return false;
        if (source.getDirectEntity() != null && source.getDirectEntity() != this && ownerOf() != null && source.getDirectEntity().getPersistentData().hasUUID(OWNER_KEY)
                && ownerOf().equals(source.getDirectEntity().getPersistentData().getUUID(OWNER_KEY))) return false;   // 6.76.0: Army of One, followers never hurt each other
        if (!level().isClientSide && amount > 0f) SummonerPower.reflectBack(this, source, amount);   // 6.76.0: Mira's Reflect
        if (!level().isClientSide) amount = SummonerPower.soak(this, source, amount);   // 6.76.0: Rocanel's Absorption
        double reduce = getPersistentData().getDouble(SummonerPower.K_REDUCE);
        return super.hurt(source, reduce > 0 ? SummonerFightRules.mitigate(amount, reduce) : amount);   // 6.76.0: health above Minecraft's limit is damage reduction
    }

    private UUID ownerOf() {
        var data = getPersistentData();
        return data.hasUUID(OWNER_KEY) ? data.getUUID(OWNER_KEY) : null;
    }

    @Override public boolean isPushable() { return !isPerformer() && super.isPushable(); }
    @Override public boolean canBeLeashed() { return false; }
    @Override public boolean removeWhenFarAway(double distance) { return false; }
    @Override public boolean shouldBeSaved() { return !isPerformer() && super.shouldBeSaved(); }
    @Override protected boolean shouldDespawnInPeaceful() { return false; }
    @Override public boolean causeFallDamage(float dist, float mult, DamageSource src) { return !species().flying && super.causeFallDamage(dist, mult, src); }
    @Override protected void checkFallDamage(double y, boolean onGround, net.minecraft.world.level.block.state.BlockState state, net.minecraft.core.BlockPos pos) { if (!species().flying) super.checkFallDamage(y, onGround, state, pos); }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt(K_SPECIES, entityData.get(SPECIES));
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        SummonSpecies s = SummonSpecies.byIndex(tag.getInt(K_SPECIES));
        if (s != null) {
            entityData.set(SPECIES, s.ordinal());
            if (s.flying) getAttribute(Attributes.FLYING_SPEED).setBaseValue(s.speed * 2.0);
        }
    }

    // ---------------------------------------------------------------- animation (GeckoLib): idle / walk / attack from the species' own file, the ability clip for a performer
    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<SummonBeast>(this, "main", 4, state -> {
            SummonBeast b = state.getAnimatable();
            SummonSpecies s = b.species();
            if (b.isPerformer() || b.entityData.get(CASTING)) return state.setAndContinue(RawAnimation.begin().thenPlay(clip(s, "ability")).thenLoop(clip(s, "idle")));
            return state.setAndContinue(RawAnimation.begin().thenLoop(clip(s, state.isMoving() ? "walk" : "idle")));
        }));
        controllers.add(new AnimationController<SummonBeast>(this, "attack", 0, state -> {
            SummonBeast b = state.getAnimatable();
            if (b.swinging && state.getController().getAnimationState() == AnimationController.State.STOPPED) {
                state.getController().forceAnimationReset();
                state.setAnimation(RawAnimation.begin().thenPlay(clip(b.species(), "attack")));
            }
            return PlayState.CONTINUE;
        }));
    }

    /** Clip names, made once per species and clip (no string building per frame). */
    private static final String[][] CLIPS = new String[SummonSpecies.values().length][];

    static String clip(SummonSpecies s, String clip) {
        String[] row = CLIPS[s.ordinal()];
        if (row == null) {
            String p = "animation.summon_" + s.id + ".";
            row = CLIPS[s.ordinal()] = new String[] {p + "idle", p + "walk", p + "attack", p + "ability"};
        }
        return switch (clip) { case "idle" -> row[0]; case "walk" -> row[1]; case "attack" -> row[2]; default -> row[3]; };
    }

    @Override public AnimatableInstanceCache getAnimatableInstanceCache() { return cache; }
}
