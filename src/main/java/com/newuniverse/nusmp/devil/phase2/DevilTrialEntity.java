package com.newuniverse.nusmp.devil.phase2;

import com.newuniverse.nusmp.book.AstaUnion;
import com.newuniverse.nusmp.devil.DevilTier;
import com.newuniverse.nusmp.devil.WorldDevil;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.phys.Vec3;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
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
import com.newuniverse.nusmp.particle.fx.Fx;
import com.newuniverse.nusmp.particle.fx.FxOld;
import com.newuniverse.nusmp.particle.fx.FxThemes;

/**
 * Why: a devil that fights back before it agrees (the trial of docs/devil_contract_phase2.md; Liebe fought Asta before their contract) is a boss-like entity that only the caller can hurt and that only
 * fights the caller. It is NOT a new boss framework: a plain {@link Monster} with melee, health and damage by the devil's rank (numbers in {@link #stats}), a vanilla boss bar for the caller, the devil's
 * name, and the glow of the vanilla glowing flag. It never saves, never drops, never despawns by itself and is removed by {@link Trials#check} (every second) when its caller is gone or dead, in another level, too far, or the trial
 * ran out of time. The result goes to {@link Trials#report}: IMPRESSED when its health falls to the impress share, WON when it dies.
 *
 * <p>Look (docs/devil_trial_model.md): a GeckoLib entity ({@link GeoEntity}). The devil's id is a synced string so the client can pick that devil's painted sheet; the clips idle / walk / attack play from the
 * model's own animation file, the attack clip follows the vanilla swing flag. Nothing else is synced and no packet of its own is sent.
 *
 * <p>Cost: at most one per player and {@code trial.max} (default 4) on the server, each living at most {@code trial.seconds} (default 150); vanilla mob AI for one target; one boss-bar update every 10 ticks;
 * no scan, no packet of its own.
 */
public final class DevilTrialEntity extends Monster implements GeoEntity {
    private static final EntityDataAccessor<String> DEVIL_ID = SynchedEntityData.defineId(DevilTrialEntity.class, EntityDataSerializers.STRING);
    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("animation.devil_trial.idle");
    private static final RawAnimation WALK = RawAnimation.begin().thenLoop("animation.devil_trial.walk");
    private static final RawAnimation ATTACK = RawAnimation.begin().thenPlay("animation.devil_trial.attack");
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private UUID challenger;
    private int result;
    /** 0 = a trial; else a fight of Nacht Faust's quest (book.AstaUnion). No initialiser: setHealth asks for it from the super constructor. */
    private int quest;
    /** The training: ticks since the challenger let go of the half form. */
    public int outOfForm;
    private final ServerBossEvent bar = new ServerBossEvent(Component.literal("Trial"), BossEvent.BossBarColor.PURPLE, BossEvent.BossBarOverlay.PROGRESS);

    public DevilTrialEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 0;
        setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 100).add(Attributes.MOVEMENT_SPEED, 0.3).add(Attributes.FOLLOW_RANGE, 40)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.6).add(Attributes.ATTACK_DAMAGE, 6).add(Attributes.ARMOR, 6);
    }

    /** Health, attack and armour by rank (the health also by the server's trial.healthScale). */
    public static double[] stats(DevilTier t, double healthScale) {
        double hp = switch (t == null ? DevilTier.LOW : t) { case SUPREME -> 900; case HIGH -> 400; case MID -> 160; default -> 60; };
        double dmg = switch (t == null ? DevilTier.LOW : t) { case SUPREME -> 14; case HIGH -> 10; case MID -> 7; default -> 4; };
        double armor = switch (t == null ? DevilTier.LOW : t) { case SUPREME -> 14; case HIGH -> 10; case MID -> 6; default -> 2; };
        return new double[] {hp * Math.max(0.1, Math.min(20.0, healthScale)), dmg, armor};
    }

    /** Sets the trial up for this caller and devil; called once by {@link Trials#start}. */
    void init(ServerPlayer caller, WorldDevil d, double healthScale) {
        this.challenger = caller.getUUID();
        entityData.set(DEVIL_ID, d.id());
        double[] s = stats(d.tier(), healthScale);
        getAttribute(Attributes.MAX_HEALTH).setBaseValue(s[0]);
        getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(s[1]);
        getAttribute(Attributes.ARMOR).setBaseValue(s[2]);
        if (Phase2Config.buffed()) {                                                                        // 5.89.0: a devil is harder than a boss: more life, harder hits, armour, a wall of knockback resistance
            getAttribute(Attributes.MAX_HEALTH).setBaseValue(s[0] * 2.5);
            getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(s[1] * 1.4);
            getAttribute(Attributes.ARMOR).setBaseValue(s[2] + 4);
            getAttribute(Attributes.KNOCKBACK_RESISTANCE).setBaseValue(0.95);
            s[0] = s[0] * 2.5;
        }
        setHealth((float) s[0]);
        setCustomName(Component.literal(d.name()));
        setCustomNameVisible(true);
        setGlowingTag(true);
        bar.setName(Component.literal(d.name() + ": the trial"));
        bar.addPlayer(caller);
        setTarget(caller);
    }

    /** The devil-binding (Liebe himself) or the training (Nacht's Unite Mode) of book.AstaUnion. */
    public void initQuest(ServerPlayer caller, int fight) {
        quest = fight;
        if (fight == AstaUnion.LIEBE) {
            init(caller, WorldDevil.byId("liebe"), Phase2Config.trialHealthScale());
            return;
        }
        challenger = caller.getUUID();
        double[] s = stats(DevilTier.HIGH, 1);
        getAttribute(Attributes.MAX_HEALTH).setBaseValue(s[0]);
        getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(s[1]);
        getAttribute(Attributes.ARMOR).setBaseValue(s[2]);
        setHealth((float) s[0]);
        setCustomName(Component.literal(com.newuniverse.nusmp.arc.npc.BlackBullsNpcs.NACHT.name()));
        setCustomNameVisible(true);
        bar.setName(Component.translatableWithFallback("anime_multiverse.asta_union.bar", "Nacht Faust: Unite Mode"));
        bar.addPlayer(caller);
        setTarget(caller);
    }

    public int quest() { return quest; }

    /** The training is about standing, not about winning: Nacht does not fall. */
    @Override
    public void setHealth(float health) { super.setHealth(quest == AstaUnion.NACHT ? Math.max(1, health) : health); }

    private DevilTier tier() {
        WorldDevil d = WorldDevil.byId(devilId());
        return d != null ? d.tier() : quest == AstaUnion.NACHT ? DevilTier.HIGH : DevilTier.LOW;
    }

    public UUID challenger() { return challenger; }

    public String devilId() { return entityData.get(DEVIL_ID); }

    public int result() { return result; }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        super.defineSynchedData(b);
        b.define(DEVIL_ID, "");
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<DevilTrialEntity>(this, "main", 4, state -> state.setAndContinue(state.isMoving() ? WALK : IDLE)));
        controllers.add(new AnimationController<DevilTrialEntity>(this, "attack", 0, state -> {          // the vanilla swing flag starts the clip once; no packet of its own
            if (state.getAnimatable().swinging && state.getController().getAnimationState() == AnimationController.State.STOPPED) {
                state.getController().forceAnimationReset();
                state.setAnimation(ATTACK);
            }
            return PlayState.CONTINUE;
        }));
    }

    @Override public AnimatableInstanceCache getAnimatableInstanceCache() { return cache; }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.15, true));
        goalSelector.addGoal(2, new WaterAvoidingRandomStrollGoal(this, 0.8));
        goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 16f));
        goalSelector.addGoal(4, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, 0, true, false, t -> t.getUUID().equals(challenger)));
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) return;
        if (tickCount % 10 == 0) bar.setProgress(Math.max(0f, Math.min(1f, getHealth() / getMaxHealth())));
        if (tickCount % 20 == 0) {
            if (quest != 0) AstaUnion.check(this);
            else Trials.check(this);
            if (isRemoved()) return;
        }
        if (Phase2Config.hard()) casting();
        if (Phase2Config.buffed() && !enraged && getHealth() < getMaxHealth() * 0.5f) enrage();
    }

    private boolean enraged;

    /** 5.89.0: once, at half health: faster, harder, a shout of flame, and the caster speeds up (one attribute write, one burst). */
    private void enrage() {
        enraged = true;
        getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(getAttribute(Attributes.MOVEMENT_SPEED).getBaseValue() + 0.08);
        getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(getAttributeValue(Attributes.ATTACK_DAMAGE) * 1.4);
        if (level() instanceof ServerLevel sl) Fx.spray(sl, FxThemes.WORLD, FxOld.SOUL_FIRE_FLAME, getX(), getY() + 1, getZ(), 40, 1.5, 1.0, 1.5, 0.05);
        if (getTarget() instanceof ServerPlayer t) t.sendSystemMessage(Component.literal(getName().getString() + " stops playing with you.").withStyle(net.minecraft.ChatFormatting.DARK_RED));
    }

    /** 5.89.0: the devil's own signature: a nova of its attribute around itself (one hit on the one caller in 8 blocks, plus the attribute's flavour). */
    private void signature(ServerPlayer t, double dmg) {
        if (!(level() instanceof ServerLevel sl) || distanceToSqr(t) > 64.0) return;
        Fx.spray(sl, FxThemes.WORLD, FxOld.EXPLOSION_EMITTER, getX(), getY() + 0.5, getZ(), 1, 0, 0, 0, 0);
        t.hurt(damageSources().indirectMagic(this, this), (float) (dmg * 2.0));
        t.setDeltaMovement(t.getDeltaMovement().add(position().vectorTo(t.position()).normalize().scale(1.1)).add(0, 0.4, 0));
        t.hurtMarked = true;
        WorldDevil wd = WorldDevil.byId(devilId());
        switch (wd == null ? com.newuniverse.nusmp.devil.DevilAttribute.NONE : wd.attribute()) {
            case FLAME -> t.igniteForSeconds(8);
            case GRAVITY -> t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 120, 3));
            case TIME -> t.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 160, 2));
            default -> t.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 120, 1));
        }
    }

    private int doom = -1;
    private Vec3 doomAt = Vec3.ZERO;

    /**
     * 5.71.0: the devil casts at its caller (one target, no scan): Mid a bolt, High adds a quake and a curse, Supreme adds Doom (a ring marked on the ground that lands a second later: step out of it).
     * Damage follows its attack stat; every cast is one hit on one player, so the cost is a few particles a few times a second.
     */
    private void casting() {
        if (!(level() instanceof ServerLevel sl) || !(getTarget() instanceof ServerPlayer t) || !t.isAlive() || !t.getUUID().equals(challenger)) return;
        DevilTier tier = tier();
        double dmg = getAttributeValue(Attributes.ATTACK_DAMAGE);
        if (doom >= 0 && --doom == 0) {                                                                    // Doom lands
            Fx.spray(sl, FxThemes.WORLD, FxOld.EXPLOSION_EMITTER, doomAt.x, doomAt.y + 0.5, doomAt.z, 1, 0, 0, 0, 0);
            if (t.position().distanceToSqr(doomAt) <= 16.0) t.hurt(damageSources().indirectMagic(this, this), (float) (dmg * 3.0));
            doom = -1;
        } else if (doom > 0 && tickCount % 4 == 0) Fx.spray(sl, FxThemes.WORLD, FxOld.SOUL_FIRE_FLAME, doomAt.x, doomAt.y + 0.2, doomAt.z, 12, 1.8, 0.1, 1.8, 0.0);
        int every = Phase2Rules.castInterval(tier);
        if (Phase2Config.buffed()) {                                                                       // 5.89.0: quicker, and Low devils cast too
            every = every == 0 ? 200 : (int) Math.max(20, every * (enraged ? 0.5 : 0.75));
            if (tickCount % every == 0 && random.nextInt(4) == 0 && distanceToSqr(t) <= 64.0) { signature(t, dmg); return; }
        }
        if (every == 0 || tickCount % every != 0 || distanceToSqr(t) > 28.0 * 28.0 || !hasLineOfSight(t)) return;
        int pick = tier == DevilTier.MID ? 0 : random.nextInt(tier == DevilTier.SUPREME ? 4 : 3);
        switch (pick) {
            case 0 -> {                                                                                    // bolt: a hit from range
                Vec3 a = getEyePosition(), b = t.getEyePosition();
                for (int i = 1; i <= 8; i++) { Vec3 p = a.lerp(b, i / 8.0); Fx.spray(sl, FxThemes.WORLD, FxOld.WITCH, p.x, p.y, p.z, 2, 0.05, 0.05, 0.05, 0.0); }
                t.hurt(damageSources().indirectMagic(this, this), (float) (dmg * 1.3));
            }
            case 1 -> {                                                                                    // quake: close range knock-up and slow
                if (distanceToSqr(t) <= 36.0) {
                    Fx.spray(sl, FxThemes.WORLD, FxOld.CAMPFIRE_COSY_SMOKE, getX(), getY() + 0.2, getZ(), 30, 2.5, 0.1, 2.5, 0.02);
                    t.hurt(damageSources().indirectMagic(this, this), (float) (dmg * 1.5));
                    t.setDeltaMovement(t.getDeltaMovement().add(0, 0.7, 0));
                    t.hurtMarked = true;
                    t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1));
                } else pick = 0;
            }
            case 2 -> {                                                                                    // curse
                WorldDevil wd = WorldDevil.byId(devilId());
                switch (wd == null ? com.newuniverse.nusmp.devil.DevilAttribute.NONE : wd.attribute()) {          // each devil's own flavour
                    case GRAVITY -> { t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 3)); t.addEffect(new MobEffectInstance(MobEffects.JUMP, 100, 128)); t.setDeltaMovement(t.getDeltaMovement().add(0, -1.2, 0)); t.hurtMarked = true; }
                    case TIME -> { t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 2)); t.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 120, 2)); }
                    case SPATIAL -> { Vec3 to = position().add(random.nextGaussian() * 6, 0, random.nextGaussian() * 6); t.teleportTo(to.x, getY(), to.z); }
                    case FLAME -> t.igniteForSeconds(6);
                    default -> { t.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 120, 1)); t.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 80, 0)); t.addEffect(new MobEffectInstance(MobEffects.WITHER, 60, 0)); }
                }
                Fx.spray(sl, FxThemes.WORLD, FxOld.SCULK_SOUL, t.getX(), t.getY() + 1, t.getZ(), 12, 0.4, 0.6, 0.4, 0.02);
            }
            default -> { if (doom < 0) { doom = 20; doomAt = t.position(); } }                              // doom: marked now, lands in 1 s
        }
    }

    /** Only the caller (or the void and the like) can hurt it; the first time its health reaches the impress share the trial reports IMPRESSED. */
    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (level().isClientSide) return super.hurt(source, amount);
        boolean caller = source.getEntity() instanceof ServerPlayer sp && sp.getUUID().equals(challenger);
        if (!caller && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return false;
        if (Phase2Config.hard()) {                                                                          // 5.71.0: one blow takes at most a rank-set share of the devil's health
            WorldDevil wd = WorldDevil.byId(devilId());
            amount = (float) Math.min(amount, Math.max(1.0, getMaxHealth() * Phase2Rules.blowCap(wd == null ? null : wd.tier())));
        }
        if (Phase2Config.buffed()) {                                                                        // 5.89.0: resistances: magic is halved, explosions cut by 40%, projectiles by 30%
            if (source.is(net.minecraft.world.damagesource.DamageTypes.MAGIC) || source.is(net.minecraft.world.damagesource.DamageTypes.INDIRECT_MAGIC)) amount *= 0.5f;
            else if (source.is(DamageTypeTags.IS_EXPLOSION)) amount *= 0.6f;
            else if (source.is(DamageTypeTags.IS_PROJECTILE)) amount *= 0.7f;
        }
        boolean hurt = super.hurt(source, amount);
        if (hurt && isAlive()) {
            int now = Phase2Rules.trialResult(result, getHealth() / Math.max(1f, getMaxHealth()), false, Phase2Config.impressShare());
            if (now > result) {
                result = now;
                Trials.report(this, now);
            }
        }
        return hurt;
    }

    @Override
    public void die(DamageSource source) {
        boolean wasDead = this.dead;
        super.die(source);
        if (!wasDead && this.dead && !level().isClientSide && result < Phase2Rules.TRIAL_WON) {
            result = Phase2Rules.TRIAL_WON;
            if (quest != 0) AstaUnion.beaten(this);
            else Trials.report(this, Phase2Rules.TRIAL_WON);
        }
    }

    @Override
    public void remove(RemovalReason reason) {
        bar.removeAllPlayers();
        super.remove(reason);
    }

    @Override public boolean removeWhenFarAway(double distance) { return false; }
    @Override public boolean shouldBeSaved() { return false; }
    @Override public boolean fireImmune() { return true; }
    @Override protected boolean shouldDespawnInPeaceful() { return false; }
}
