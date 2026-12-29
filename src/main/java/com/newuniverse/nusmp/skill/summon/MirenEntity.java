package com.newuniverse.nusmp.skill.summon;

import com.newuniverse.nusmp.NUConfig;
import com.newuniverse.nusmp.particle.fx.Fx;
import com.newuniverse.nusmp.particle.fx.FxSlot;
import com.newuniverse.nusmp.particle.fx.FxTone;
import com.newuniverse.nusmp.particle.fx.ThemeKey;
import com.newuniverse.nusmp.skill.MirenTrials;
import com.newuniverse.nusmp.skill.rules.MirenRules;
import com.newuniverse.nusmp.skill.rules.SummonSpecies;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Why: Miren, the Cardless (pack file 4): a rival summoner who lost her book and paints cards in the air. She is a person-shaped GeckoLib entity (the pack's model {@code summon_miren_new}); the server decides everything.
 * Wandering she stands and talks ({@link MirenTrials#talk}); in a fight (a trial or the daily duel, one challenger at a time) she follows the guide's fair brain ({@link MirenRules}): she decides a card every 5 ticks, paints it
 * in the air for its tell (at least 8 ticks, she stops turning for the last 4), plays it and rests (at least 12). The cards: Needle (a line), Fan (three lines, catches a roll), Dash (steps beside you), Guard (a card shield),
 * Spread (a ring, breaks a shield) and Muster (a card turns into one of her creatures). Her creatures are real {@link SummonBeast}s with the pack's rank numbers; she only ever hurts the challenger and the challenger's own
 * followers. She cannot be killed: at 1 health she yields and the trial is won; when her last card has fallen she yields too.
 *
 * <p>Cost (rule 11): one challenger, at most {@link MirenRules#MAX_FOES} creatures of hers alive, one decision per 5 ticks, a card is at most 4 foe hits, a few particle sprays through the Fx facade (perf budgets) while
 * painting; a wanderer lives 10 minutes; nothing is saved; creatures are discarded when she is, when the challenger leaves or dies, or after 15 minutes.
 */
public final class MirenEntity extends PathfinderMob implements GeoEntity {
    private static final EntityDataAccessor<Integer> PHASE = SynchedEntityData.defineId(MirenEntity.class, EntityDataSerializers.INT);   // 0 idle, 1 painting, 2 playing, 3 resting
    private static final ThemeKey FX = ThemeKey.of("magic.LIGHT");
    private static final int PINK = 0xFF8FC0;
    /** The key a creature of hers carries: the UUID of Miren. A creature with it that she no longer knows is removed. */
    public static final String FOE_KEY = "nusmp_miren_foe";
    private static final String OWNER_KEY = "nusmp_owner";
    private static final String[] RING = {"idle", "walk", "attack", "ability"};

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    // ---- server state (never saved)
    private UUID challenger;
    private int trial;                    // the trial whose numbers she fights with (1..3)
    private boolean duel;
    private boolean stay;                 // an admin spawned her: she does not leave
    private long startedAt;
    private final long[] readyAt = new long[MirenRules.MOVES];
    private int move = -1, phaseTicks, phaseLength;
    private Vec3 aim = new Vec3(0, 0, 1);
    private long guardUntil;
    private MirenRules.Card[] roster = new MirenRules.Card[0];
    private int nextCard;
    private boolean spawnedAny, yielded, ended;
    private final List<UUID> foes = new ArrayList<>();
    private int blockSamples, samples;

    public MirenEntity(EntityType<? extends MirenEntity> type, Level level) {
        super(type, level);
        this.xpReward = 0;
        setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes().add(Attributes.MAX_HEALTH, 400).add(Attributes.MOVEMENT_SPEED, 0.32).add(Attributes.ATTACK_DAMAGE, 6)
                .add(Attributes.FOLLOW_RANGE, 48).add(Attributes.KNOCKBACK_RESISTANCE, 0.6).add(Attributes.ARMOR, 6);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        super.defineSynchedData(b);
        b.define(PHASE, 0);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 10f));
        goalSelector.addGoal(4, new RandomLookAroundGoal(this));
    }

    // ---------------------------------------------------------------- state for the manager
    public UUID challenger() { return challenger; }
    public boolean busy() { return challenger != null; }
    public int trial() { return trial; }
    public boolean isDuel() { return duel; }
    public void setStay(boolean s) { stay = s; }

    /** Starts a fight with one challenger (the manager has checked the rules): her numbers of {@code statsTrial}, her cards from {@code cards}. */
    public void startFight(ServerPlayer p, int statsTrial, MirenRules.Card[] cards, boolean isDuel) {
        challenger = p.getUUID();
        trial = Math.max(1, Math.min(MirenRules.TRIALS, statsTrial));
        duel = isDuel;
        roster = cards;
        nextCard = 0;
        spawnedAny = false;
        yielded = false;
        ended = false;
        blockSamples = 0;
        samples = 0;
        guardUntil = 0;
        startedAt = level().getGameTime();
        for (int i = 0; i < readyAt.length; i++) readyAt[i] = 0;
        foes.clear();
        set(Attributes.MAX_HEALTH, MirenRules.mirenHealth(trial));
        set(Attributes.ATTACK_DAMAGE, MirenRules.mirenDamage(trial));
        setHealth(getMaxHealth());
        setTarget(p);
        move = MirenRules.MUSTER;                                      // she opens by playing her first card
        enter(1, MirenRules.move(MirenRules.MUSTER).tell());
    }

    private void set(net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> a, double v) {
        var inst = getAttribute(a);
        if (inst != null) inst.setBaseValue(v);
    }

    private ServerPlayer challengerPlayer() {
        if (challenger == null || level().getServer() == null) return null;
        return level().getServer().getPlayerList().getPlayer(challenger);
    }

    /** Anything she may hurt: the challenger and the followers that belong to the challenger. */
    private boolean challengerSide(LivingEntity e) {
        if (challenger == null || !e.isAlive() || e == this) return false;
        if (challenger.equals(e.getUUID())) return true;
        var d = e.getPersistentData();
        return d.hasUUID(OWNER_KEY) && challenger.equals(d.getUUID(OWNER_KEY));
    }

    // ---------------------------------------------------------------- tick
    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) return;
        if (!NUConfig.summonerMiren()) { discard(); return; }
        if (challenger == null) {
            if (!stay && tickCount > MirenRules.WANDER_LIFE_TICKS) discard();
            return;
        }
        fightTick();
    }

    private void fightTick() {
        long now = level().getGameTime();
        ServerPlayer p = challengerPlayer();
        if (ended) return;
        if (p == null || !p.isAlive() || p.level() != level() || distanceToSqr(p) > (double) MirenRules.ARENA_RADIUS * MirenRules.ARENA_RADIUS || now - startedAt > MirenRules.MAX_FIGHT_TICKS) {
            end(p, false, p == null ? "left" : !p.isAlive() ? "fell" : "away");
            return;
        }
        if (tickCount % 10 == 0) setTarget(p);
        if (tickCount % 20 == 0) {
            sweepFoes();
            MirenTrials.enforce(p, this);
            samples++;
            if (p.isBlocking()) blockSamples++;
        }
        if (yielded || (spawnedAny && nextCard >= roster.length && foes.isEmpty())) { end(p, true, ""); return; }

        if (phaseTicks > 0) {
            int phase = entityData.get(PHASE);
            int done = phaseLength - phaseTicks;
            getNavigation().stop();
            if (phase == 1) {
                if (phaseTicks > MirenRules.NO_TURN_TICKS) {                // she stops turning for the last ticks: a side step works
                    Vec3 to = p.position().add(0, p.getBbHeight() * 0.6, 0).subtract(getEyePosition());
                    if (to.lengthSqr() > 1.0e-4) aim = to.normalize();
                    getLookControl().setLookAt(p, 30f, 30f);
                }
                if (done % 2 == 0) paint(done, phaseLength);
            }
            if (--phaseTicks <= 0) {
                if (phase == 1) { play(p); }
                else enter(0, 0);
            }
            return;
        }
        if (tickCount % MirenRules.THINK_TICKS == 0) think(p, now);
    }

    private void enter(int phase, int ticks) {
        entityData.set(PHASE, phase);
        phaseTicks = ticks;
        phaseLength = ticks;
    }

    /** Idle: keep a fighting distance, then pick a card. */
    private void think(ServerPlayer p, long now) {
        double dist = distanceTo(p);
        if (dist < 4.0) {
            Vec3 away = position().subtract(p.position());
            if (away.lengthSqr() > 1.0e-4) { Vec3 t = position().add(away.normalize().scale(5.0)); getNavigation().moveTo(t.x, t.y, t.z, 1.25); }
        } else if (dist > 11.0) getNavigation().moveTo(p, 1.1);
        else getNavigation().stop();
        boolean canMuster = nextCard < roster.length && foes.size() < MirenRules.field(trial) && !(duel && foes.size() >= 3);
        boolean blocks = samples >= 3 && blockSamples * 3 >= samples;                  // she has watched the challenger block for a third of the time
        int pick = MirenRules.choose(dist, getHealth() / getMaxHealth(), now, readyAt, canMuster, blocks, false, random.nextDouble());
        if (pick < 0) return;
        move = pick;
        MirenRules.Move m = MirenRules.move(pick);
        readyAt[pick] = now + m.cooldown();
        Vec3 to = p.position().add(0, p.getBbHeight() * 0.6, 0).subtract(getEyePosition());
        if (to.lengthSqr() > 1.0e-4) aim = to.normalize();
        enter(1, m.tell());
    }

    /** One stroke of the card she paints in the air: a pink frame that grows corner by corner in front of her. */
    private void paint(int done, int length) {
        if (!(level() instanceof ServerLevel lvl)) return;
        Vec3 centre = getEyePosition().add(aim.scale(1.6)).add(0, 0.1, 0);
        Vec3 right = aim.cross(new Vec3(0, 1, 0));
        if (right.lengthSqr() < 1.0e-4) right = new Vec3(1, 0, 0);
        right = right.normalize();
        Vec3 up = right.cross(aim).normalize();
        double progress = Math.min(1.0, (double) done / Math.max(1, length - 2));
        int steps = 12, upTo = (int) Math.round(progress * steps);
        for (int i = Math.max(0, upTo - 2); i < upTo; i++) {
            double t = i / (double) steps * 4.0;            // 0..4 around the frame
            double px, py;
            if (t < 1) { px = -0.4 + 0.8 * t; py = 0.6; } else if (t < 2) { px = 0.4; py = 0.6 - 1.2 * (t - 1); } else if (t < 3) { px = 0.4 - 0.8 * (t - 2); py = -0.6; } else { px = -0.4; py = -0.6 + 1.2 * (t - 3); }
            Vec3 at = centre.add(right.scale(px)).add(up.scale(py));
            Fx.sprayTinted(lvl, FX, FxSlot.SPARK, PINK, 1.0f, at.x, at.y, at.z, 2, 0.03, 0.03, 0.03, 0.0);
        }
    }

    // ---------------------------------------------------------------- playing a card
    private void play(ServerPlayer p) {
        if (!(level() instanceof ServerLevel lvl)) { enter(0, 0); return; }
        MirenRules.Move m = MirenRules.move(move);
        if (m == null) { enter(0, 0); return; }
        swing(InteractionHand.MAIN_HAND);
        double dmg = MirenRules.mirenDamage(trial) * m.mult();
        Vec3 eye = getEyePosition();
        switch (m.id()) {
            case MirenRules.NEEDLE -> line(lvl, eye, aim, 18.0, dmg);
            case MirenRules.FAN -> { for (int i = -1; i <= 1; i++) line(lvl, eye, rotateY(aim, i * 0.32), 14.0, dmg); }
            case MirenRules.DASH -> dash(lvl, p, dmg);
            case MirenRules.GUARD -> { guardUntil = level().getGameTime() + 60; Fx.ring(lvl, FX, FxTone.LIGHT, getX(), getY() + 0.1, getZ(), 1.4, 16); }
            case MirenRules.SPREAD -> spread(lvl, dmg);
            case MirenRules.MUSTER -> muster(lvl, p);
            default -> { }
        }
        enter(3, m.rest());
    }

    private static Vec3 rotateY(Vec3 v, double a) {
        double c = Math.cos(a), s = Math.sin(a);
        return new Vec3(v.x * c - v.z * s, v.y, v.x * s + v.z * c);
    }

    /** A card flies along a line and hurts at most four of the challenger's side on it. */
    private void line(ServerLevel lvl, Vec3 from, Vec3 dir, double range, double dmg) {
        Vec3 to = from.add(dir.scale(range));
        int hits = 0;
        for (LivingEntity e : lvl.getEntitiesOfClass(LivingEntity.class, new AABB(from, to).inflate(1.0), this::challengerSide)) {
            if (hits >= 4) break;
            if (e.getBoundingBox().inflate(0.35).clip(from, to).isPresent()) { hurtSide(e, dmg); hits++; }
        }
        Fx.stream(lvl, FX, from, to, FxTone.LIGHT, 4);
    }

    private void dash(ServerLevel lvl, ServerPlayer p, double dmg) {
        Vec3 flat = new Vec3(p.getX() - getX(), 0, p.getZ() - getZ());
        if (flat.lengthSqr() > 1.0e-4) {
            Vec3 spot = p.position().subtract(flat.normalize().scale(1.8));
            if (lvl.noCollision(this, getBoundingBox().move(spot.x - getX(), p.getY() - getY(), spot.z - getZ()))) {
                Fx.burst(lvl, FX, position().add(0, 1.0, 0), FxTone.LIGHT, 6, 0.4);
                moveTo(spot.x, p.getY(), spot.z, getYRot(), getXRot());
                Fx.burst(lvl, FX, position().add(0, 1.0, 0), FxTone.LIGHT, 6, 0.4);
            }
        }
        if (distanceTo(p) < 4.0) hurtSide(p, dmg);
    }

    private void spread(ServerLevel lvl, double dmg) {
        Fx.ring(lvl, FX, FxTone.LIGHT, getX(), getY() + 0.2, getZ(), 4.5, 24);
        int hits = 0;
        for (LivingEntity e : lvl.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(4.5), this::challengerSide)) {
            if (hits++ >= 6) break;
            hurtSide(e, dmg);
            Vec3 away = e.position().subtract(position());
            if (away.lengthSqr() > 1.0e-4) { Vec3 n = away.normalize(); e.push(n.x * 0.8, 0.35, n.z * 0.8); }
            if (e instanceof Player pl && pl.isBlocking()) { pl.getCooldowns().addCooldown(pl.getUseItem().getItem(), 100); pl.stopUsingItem(); }   // a guard breaker
        }
    }

    private void hurtSide(LivingEntity e, double dmg) {
        float amount = (float) Math.min(dmg, Math.max(2.0, e.getMaxHealth() * 0.4));     // one card never takes more than 40 % of a health bar
        e.hurt(level().damageSources().indirectMagic(this, this), amount);
    }

    private void muster(ServerLevel lvl, ServerPlayer p) {
        int made = 0;
        while (nextCard < roster.length && foes.size() < MirenRules.field(trial) && made < 2) {
            if (spawn(lvl, p, roster[nextCard++])) made++;
        }
        if (made > 0) spawnedAny = true;
        else if (nextCard < roster.length) { /* the field is full: the card stays in her hand */ }
    }

    private boolean spawn(ServerLevel lvl, ServerPlayer p, MirenRules.Card card) {
        SummonSpecies sp = SummonSpecies.byId(card.species());
        if (sp == null) return false;
        SummonBeast b = SummonEntities.BEAST.get().create(lvl);
        if (b == null) return false;
        b.setSpecies(sp);
        var hp = b.getAttribute(Attributes.MAX_HEALTH);
        if (hp != null) hp.setBaseValue(Math.min(1000.0, MirenRules.creatureHealth(card.rank(), card.command())));
        var dm = b.getAttribute(Attributes.ATTACK_DAMAGE);
        if (dm != null) dm.setBaseValue(MirenRules.creatureDamage(card.rank(), card.command()) * (duel ? 0.8 : 1.0));
        b.setHealth(b.getMaxHealth());
        double a = random.nextDouble() * Math.PI * 2;
        double x = getX() + Math.cos(a) * 2.5, z = getZ() + Math.sin(a) * 2.5;
        b.moveTo(x, getY(), z, getYRot(), 0f);
        if (!lvl.noCollision(b)) b.moveTo(getX(), getY(), getZ(), getYRot(), 0f);
        b.getPersistentData().putUUID(FOE_KEY, getUUID());
        b.setCustomName(Component.literal("Miren's " + sp.id.substring(0, 1).toUpperCase(java.util.Locale.ROOT) + sp.id.substring(1) + (card.command() == 2 ? " (General)" : "")));
        b.setCustomNameVisible(true);
        b.setTarget(p);
        if (!lvl.addFreshEntity(b)) return false;
        foes.add(b.getUUID());
        Fx.burst(lvl, FX, b.position().add(0, b.getBbHeight() * 0.5, 0), FxTone.LIGHT, 8, 0.5);
        return true;
    }

    private void sweepFoes() {
        if (foes.isEmpty() || !(level() instanceof ServerLevel lvl)) return;
        ServerPlayer p = challengerPlayer();
        for (java.util.Iterator<UUID> it = foes.iterator(); it.hasNext(); ) {
            net.minecraft.world.entity.Entity e = lvl.getEntity(it.next());
            if (e == null || !e.isAlive()) { it.remove(); continue; }
            if (e instanceof SummonBeast b && p != null && (b.getTarget() == null || !b.getTarget().isAlive())) b.setTarget(p);
        }
    }

    private void discardFoes() {
        if (!(level() instanceof ServerLevel lvl)) return;
        for (UUID id : foes) {
            net.minecraft.world.entity.Entity e = lvl.getEntity(id);
            if (e != null) { Fx.burst(lvl, FX, e.position().add(0, 0.5, 0), FxTone.LIGHT, 4, 0.3); e.discard(); }
        }
        foes.clear();
    }

    /** Ends the fight: her creatures go, she heals and goes back to being a wanderer; the manager pays out a win. */
    private void end(ServerPlayer p, boolean won, String why) {
        if (ended) return;
        ended = true;
        discardFoes();
        entityData.set(PHASE, 0);
        phaseTicks = 0;
        getNavigation().stop();
        setTarget(null);
        UUID who = challenger;
        int t = trial;
        boolean d = duel;
        challenger = null;
        setHealth(getMaxHealth());
        if (won) MirenTrials.won(p, this, t, d); else MirenTrials.lost(p, this, t, d, why);
        if (who != null) tickCount = 0;               // she waits another while for the next word
    }

    /** Admin: ends the current fight as a loss (the creatures go, nothing is paid). */
    public void adminEnd() { if (challenger != null) end(challengerPlayer(), false, "ended by an admin"); }

    /** Admin: ends the current fight as a win. */
    public void adminWin() { if (challenger != null) end(challengerPlayer(), true, ""); }

    // ---------------------------------------------------------------- being hit
    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (level().isClientSide) return super.hurt(source, amount);
        if (challenger == null || ended) return source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY) && super.hurt(source, amount);   // a wanderer is never a punching bag
        var by = source.getEntity();
        boolean fromSide = by instanceof LivingEntity le && (challenger.equals(le.getUUID()) || (le.getPersistentData().hasUUID(OWNER_KEY) && challenger.equals(le.getPersistentData().getUUID(OWNER_KEY))));
        if (!fromSide && !source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) return false;
        if (level().getGameTime() < guardUntil) amount *= 0.25f;
        if (getHealth() - amount <= 1.0f) {                       // she cannot be killed: at 1 health she yields
            amount = Math.max(0f, getHealth() - 1.0f);
            yielded = true;
        }
        return super.hurt(source, amount);
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (!level().isClientSide && hand == InteractionHand.MAIN_HAND && player instanceof ServerPlayer sp) MirenTrials.talk(sp, this);
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    @Override
    public void remove(RemovalReason reason) {
        if (!level().isClientSide) discardFoes();
        super.remove(reason);
    }

    @Override public boolean isPushable() { return challenger == null && super.isPushable(); }
    @Override public boolean canBeLeashed() { return false; }
    @Override public boolean removeWhenFarAway(double distance) { return false; }
    @Override public boolean shouldBeSaved() { return false; }
    @Override protected boolean shouldDespawnInPeaceful() { return false; }

    @Override public void addAdditionalSaveData(CompoundTag tag) { super.addAdditionalSaveData(tag); }

    // ---------------------------------------------------------------- animation (GeckoLib): the clips of summon_miren
    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<MirenEntity>(this, "main", 3, state -> {
            MirenEntity m = state.getAnimatable();
            if (m.entityData.get(PHASE) == 1) return state.setAndContinue(RawAnimation.begin().thenPlay("animation.summon_miren." + RING[3]).thenLoop("animation.summon_miren." + RING[0]));
            return state.setAndContinue(RawAnimation.begin().thenLoop("animation.summon_miren." + (state.isMoving() ? RING[1] : RING[0])));
        }));
        controllers.add(new AnimationController<MirenEntity>(this, "attack", 0, state -> {
            MirenEntity m = state.getAnimatable();
            if (m.swinging && state.getController().getAnimationState() == AnimationController.State.STOPPED) {
                state.getController().forceAnimationReset();
                state.setAnimation(RawAnimation.begin().thenPlay("animation.summon_miren." + RING[2]));
            }
            return PlayState.CONTINUE;
        }));
    }

    @Override public AnimatableInstanceCache getAnimatableInstanceCache() { return cache; }
}
