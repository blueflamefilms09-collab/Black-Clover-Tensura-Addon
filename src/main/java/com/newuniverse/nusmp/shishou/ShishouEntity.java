package com.newuniverse.nusmp.shishou;

import com.newuniverse.nusmp.perf.PerfParticles;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.UUID;
import com.newuniverse.nusmp.particle.fx.Fx;
import com.newuniverse.nusmp.particle.fx.FxThemes;
import com.newuniverse.nusmp.particle.fx.FxTone;

/**
 * Why: Shishou as a body in the world. One class, three lives of the same one sword: a WILD flying sword that hunts hostile mobs and eats what they leave (and settles into its pedestal after N kills, N days
 * or when its mana is spent), a DORMANT sword embedded in the ground that waits for a wielder (right click claims it), and a friendly MINION thrown by its wielder that fights for them within a leash.
 * It flies like a vex ({@link FlyingMoveControl}, {@link FlyingPathNavigation}), never targets a player, a villager, a tamed creature or a wielder's ally ({@link ShishouTargets}), and cannot be killed: it
 * is invulnerable, and if it is removed any other way (void, a command) the world's record brings it back ({@link ShishouService#onBodyLost}). The ONE-per-world rule is enforced by the entity itself: at
 * its first tick and every five seconds it asks the world's record whether it is the valid body; a copy or an old body dissolves.
 *
 * <p>Animation state is one synced number ({@link ShishouRules#STATE_IDLE} .. {@code STATE_DORMANT}); the client draws the clip of that state ({@code client/shishou}); the Rukh trail at the hilt is server-sent,
 * only while aggro or attacking, through the perf budget, to nearby players only. Cost per tick: the vanilla goal evaluation of five goals; the heavy checks run once a second.</p>
 */
public class ShishouEntity extends PathfinderMob {
    private static final EntityDataAccessor<Integer> STATE = SynchedEntityData.defineId(ShishouEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> LEVEL = SynchedEntityData.defineId(ShishouEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> MINION = SynchedEntityData.defineId(ShishouEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> HIDDEN = SynchedEntityData.defineId(ShishouEntity.class, EntityDataSerializers.BOOLEAN);

    private UUID ownerUuid;
    private boolean expectedRemoval, dormantPending;
    private int strikeCooldown, attackTicks;
    private ServerPlayer ownerCache;
    private long ownerCacheTick = ShishouRules.NEVER;
    private BlockPos groundSpot;
    private final ShishouCooldowns ownCooldowns = new ShishouCooldowns();
    private static final UUID SELF_KEY = new UUID(0x5155L, 0x5348L);

    public ShishouEntity(EntityType<? extends ShishouEntity> type, Level level) {
        super(type, level);
        this.moveControl = new FlyingMoveControl(this, 20, true);
        this.setNoGravity(true);
        this.xpReward = 0;
        this.setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes().add(Attributes.MAX_HEALTH, 100.0).add(Attributes.FLYING_SPEED, 1.5).add(Attributes.MOVEMENT_SPEED, 0.8)
                .add(Attributes.ATTACK_DAMAGE, 14.0).add(Attributes.FOLLOW_RANGE, 64.0).add(Attributes.KNOCKBACK_RESISTANCE, 1.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        super.defineSynchedData(b);
        b.define(STATE, ShishouRules.STATE_IDLE);
        b.define(LEVEL, 1);
        b.define(MINION, false);
        b.define(HIDDEN, false);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        FlyingPathNavigation nav = new FlyingPathNavigation(this, level);
        nav.setCanOpenDoors(false);
        nav.setCanFloat(true);
        nav.setCanPassDoors(true);
        return nav;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new ShishouGoals.DormantPedestalGoal(this));
        this.goalSelector.addGoal(2, new ShishouGoals.TelekineticStrikeGoal(this));
        this.goalSelector.addGoal(3, new ShishouGoals.StayByWielderGoal(this));
        this.goalSelector.addGoal(4, new ShishouGoals.PatrolGoal(this));
        this.goalSelector.addGoal(5, new ShishouGoals.WanderAirGoal(this));
        this.targetSelector.addGoal(1, new ShishouGoals.HuntHostilesGoal(this));
        // rework: pet mode (server setting pet.mode; each goal guards itself, off = the goals above behave as before)
        this.goalSelector.addGoal(3, new ShishouPetGoals.PetKeepGoal(this));
        this.targetSelector.addGoal(0, new ShishouPetGoals.PetOwnerTargetGoal(this));
        this.targetSelector.addGoal(0, new ShishouAiGoal(this));                                        // lane shinso-ui: the sword AI (setting swordAi + the toggle in his menu)
    }

    // ---------------------------------------------------------------- pet mode (rework)
    private ShishouPet.Order order = ShishouPet.Order.FOLLOW;
    private ShishouPet.State petState = ShishouPet.State.HUNT;
    private int petTargetId = -1;
    private long petTargetUntil;
    /** The game time each borrowed entry (by idx) is ready again, for this body only (a fixed array, never grows). */
    private final long[] borrowReady = new long[ShishouBorrowTable.MAX];
    private long borrowGateUntil;

    public ShishouPet.Order order() { return order; }

    public void setOrder(ShishouPet.Order o) { order = o == null ? ShishouPet.Order.FOLLOW : o; }

    public ShishouPet.State petState() { return petState; }

    public void setPetState(ShishouPet.State s) { petState = s == null ? ShishouPet.State.HUNT : s; }

    /** Is this body a thrown sword that behaves as a pet (the server setting {@code pet.mode})? */
    public boolean isPet() { return isMinion() && ShishouConfig.petMode(); }

    /** The wielder's blow or attacker is his target for {@link ShishouPet#OWNER_TARGET_TICKS}. */
    public void setPetTarget(LivingEntity t, long until) {
        petTargetId = t.getId();
        petTargetUntil = until;
        setTarget(t);
    }

    public int stuckTicks() { return stuckTicks; }

    public void resetStuck() { stuckTicks = 0; lastPos = position(); }

    public boolean borrowReady(int idx, long now) { return idx >= 0 && idx < borrowReady.length && now >= borrowReady[idx]; }

    public void borrowStart(int idx, long now, int cooldown) { if (idx >= 0 && idx < borrowReady.length) borrowReady[idx] = now + cooldown; }

    /** One borrowed cast at most every {@code gap} ticks for this body (a hard cap on the lookups and the noise). */
    public boolean borrowGate(long now, int gap) {
        if (now < borrowGateUntil) return false;
        borrowGateUntil = now + gap;
        return true;
    }

    // ---------------------------------------------------------------- state
    public int state() { return entityData.get(STATE); }

    public int swordLevel() { return entityData.get(LEVEL); }

    public boolean isDormant() { return state() == ShishouRules.STATE_DORMANT; }

    public boolean isMinion() { return entityData.get(MINION); }

    /** True while the wielder's Stealth hides the thrown sword (the client draws it faint). */
    public boolean isVeiled() { return entityData.get(HIDDEN); }

    public void setVeiled(boolean v) { entityData.set(HIDDEN, v); }

    public UUID ownerUuid() { return ownerUuid; }

    public boolean wantsDormant() { return dormantPending; }

    public void setState(int s) {
        if (state() != s) entityData.set(STATE, s);
    }

    /** This body is a thrown minion of {@code owner}. */
    public void makeMinion(UUID owner) {
        this.ownerUuid = owner;
        entityData.set(MINION, true);
        setState(ShishouRules.STATE_IDLE);
    }

    /** This body is dormant (embedded, static, waiting for a wielder). */
    public void makeDormant() {
        setState(ShishouRules.STATE_DORMANT);
        setNoAi(true);
        setDeltaMovement(Vec3.ZERO);
        getNavigation().stop();
        setTarget(null);
        dormantPending = false;
        refreshDimensions();
    }

    /** A removal the service asked for (a claim, a recall, a ghost): not a loss. */
    public void expectRemoval() { expectedRemoval = true; }

    public ShishouCooldowns ownCooldowns() { return ownCooldowns; }

    public static UUID selfKey() { return SELF_KEY; }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (STATE.equals(key)) {
            stateSince = tickCount;
            refreshDimensions();
        }
    }

    private int stateSince;

    /** Ticks since the animation state last changed (the renderer plays the attack clip from its start). */
    public int stateAge() { return tickCount - stateSince; }

    /** The blade is longer than the body's box: the culling box covers it, so the sword does not vanish when only its tip is in view. */
    @Override
    public net.minecraft.world.phys.AABB getBoundingBoxForCulling() { return getBoundingBox().inflate(1.1); }

    @Override
    public EntityDimensions getDefaultDimensions(Pose pose) {
        return isDormant() ? EntityDimensions.scalable(0.55f, 1.7f) : EntityDimensions.scalable(0.9f, 0.6f);
    }

    // ---------------------------------------------------------------- the wielder
    /** The wielder while online, found at most once a second (a cached lookup). */
    public ServerPlayer owner() {
        if (ownerUuid == null || !(level() instanceof ServerLevel sl)) return null;
        long now = sl.getGameTime();
        if (ShishouRules.ownerLookupDue(now, ownerCacheTick) || ownerCache != null && ownerCache.isRemoved()) {
            ownerCacheTick = now;
            net.minecraft.server.MinecraftServer s = sl.getServer();
            ownerCache = s == null ? null : s.getPlayerList().getPlayer(ownerUuid);
        }
        return ownerCache;
    }

    /** Self-test hook: a stand-in wielder is not in the player list, so the cached lookup would never find it; this pins it for ten minutes. Server only, never called by the game itself. */
    void pinOwner(ServerPlayer p) {
        ownerCache = p;
        ownerCacheTick = level().getGameTime() + 12_000L;
    }

    // ---------------------------------------------------------------- the hunt (2.1.0)
    private long huntNextScan;
    private int chargeTicks, stuckTicks;
    private Vec3 lastPos = Vec3.ZERO;
    /** 3.42.0: up to four creatures given up on at once (it was one, so two unreachable creatures made him ping-pong between them). */
    private final ShishouIgnore ignored = new ShishouIgnore();

    public long huntNextScan() { return huntNextScan; }

    public void setHuntNextScan(long t) { huntNextScan = t; }

    /** After a kill, or when the target is given up: the next look for prey is immediate. */
    public void scanNow() { huntNextScan = 0L; }

    /** Has this creature been given up on (a charge that could not reach it) and is the pause not over yet? */
    public boolean isIgnored(LivingEntity t) { return t != null && ignored.ignored(t.getId(), level().getGameTime()); }

    /** The charge cannot reach this creature: it is passed over for {@link ShishouHunt#IGNORE_TICKS} ticks (the last {@link ShishouIgnore#SLOTS} such creatures are remembered). */
    public void giveUp(LivingEntity t) {
        long now = level().getGameTime();
        ignored.add(t.getId(), now + ShishouHunt.IGNORE_TICKS, now);
    }

    /** A new charge begins: the speed curve starts over. */
    public void beginCharge() {
        chargeTicks = 0;
        stuckTicks = 0;
        lastPos = position();
    }

    /** One tick of the charge at {@code aim}: accelerating direct steering, with the unstick rule. */
    public void charge(Vec3 aim) {
        chargeTicks++;
        double top = ShishouHunt.topSpeed(swordLevel(), ShishouConfig.chargePercent());
        steer(aim, ShishouHunt.chargeSpeed(chargeTicks, top), true, true);
    }

    /** One tick of an ordinary flight toward {@code aim} at {@code blocksPerTick} (the patrol, the follow, the way down to the pedestal): the same steering as the charge, with the unstick rule. */
    public void fly(Vec3 aim, double blocksPerTick) { steer(aim, blocksPerTick, false, true); }

    /** A gentle approach (a thrown sword settling at its wielder's shoulder): the same steering without the unstick rule, so a sword that has arrived does not jitter. */
    public void glide(Vec3 aim, double blocksPerTick) { steer(aim, blocksPerTick, false, false); }

    /** In reach of the target: the velocity dies down so he rides along with it instead of shooting past. */
    public void hoverOn(Vec3 aim) {
        stuckTicks = 0;
        setDeltaMovement(getDeltaMovement().scale(0.6));
    }

    private int bounceTicks;

    /** Still on the bounce after a strike: the goal leaves the velocity alone (the charge would blend it away). */
    public boolean bouncing() { return bounceTicks > 0; }

    /** A strike landed: bounce off {@code from} (the target's middle) a little, then the charge begins again. Server config {@code flurryBounce}. */
    public void bounceOff(Vec3 from) {
        if (!ShishouConfig.flurryBounce()) return;
        Vec3 d = position().subtract(from);
        boolean fast = ShishouConfig.flurryFast();
        double[] v = ShishouHunt.bounce(d.x, d.y, d.z, fast);
        setDeltaMovement(v[0], v[1], v[2]);
        hasImpulse = true;
        bounceTicks = ShishouHunt.bounceTicks(fast);
        beginCharge();
    }

    private void steer(Vec3 aim, double speed, boolean charging, boolean unstick) {
        Vec3 to = aim.subtract(position());
        double dist = to.length();
        if (dist < 1.0e-4) return;
        double sp = charging ? ShishouHunt.arrive(speed, dist) : speed;
        Vec3 want = to.scale(sp / dist), v = getDeltaMovement();
        Vec3 nv = new Vec3(ShishouHunt.blend(v.x, want.x), ShishouHunt.blend(v.y, want.y), ShishouHunt.blend(v.z, want.z));
        double movedSqr = position().distanceToSqr(lastPos);
        lastPos = position();
        if (unstick) {
            stuckTicks = ShishouHunt.progressed(movedSqr) ? 0 : stuckTicks + 1;
            int u = ShishouHunt.unstick(stuckTicks);
            if (u == 1) {                                                                     // blocked: slide up and to the side of the way in
                Vec3 side = new Vec3(-to.z, 0.0, to.x).normalize().scale(((tickCount / 10) & 1) == 0 ? 0.25 : -0.25);
                nv = nv.add(0.0, 0.3, 0.0).add(side);
            } else if (u == 2 && charging && getTarget() != null) {                           // cannot get there: another creature first
                giveUp(getTarget());
                setTarget(null);
                scanNow();
                stuckTicks = 0;
                return;
            }
        } else stuckTicks = 0;
        if (isPet() && ((tickCount + getId()) % ShishouPet.PROBE_GAP) == 0) nv = probeWall(nv, dist);
        setDeltaMovement(nv);
        hasImpulse = true;
    }

    /**
     * Pet mode: one ray a few ticks of flight ahead (at most 12 blocks, never past the aim, only into loaded chunks) every {@link ShishouPet#PROBE_GAP} ticks; a wall in the way takes the velocity's part along its
     * normal and adds a lift ({@link ShishouPet#deflect}), so he slides up and along it instead of stalling. Worst case: 10 rays a second per thrown sword (one body in the world).
     */
    private Vec3 probeWall(Vec3 nv, double distToAim) {
        double sp = nv.length();
        if (sp < 0.05) return nv;
        double len = Math.min(Math.min(sp * ShishouPet.PROBE_TICKS, 12.0), distToAim);
        if (len < 0.5) return nv;
        Vec3 from = position().add(0.0, 0.3, 0.0), to = from.add(nv.scale(len / sp));
        if (!level().hasChunkAt(BlockPos.containing(to))) return nv;
        net.minecraft.world.phys.BlockHitResult hit = level().clip(new net.minecraft.world.level.ClipContext(from, to, net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, this));
        if (hit.getType() == net.minecraft.world.phys.HitResult.Type.MISS) return nv;
        net.minecraft.core.Direction f = hit.getDirection();
        double[] v = ShishouPet.deflect(nv.x, nv.y, nv.z, f.getStepX(), f.getStepY(), f.getStepZ(), 0.12);
        return new Vec3(v[0], v[1], v[2]);
    }

    /** May this creature be hunted by this body? */
    public boolean isValidTarget(LivingEntity t) {
        if (t == this || !ShishouConfig.enabled()) return false;
        if (isMinion()) {
            ServerPlayer o = owner();
            if (o == null || o.level() != level()) return false;
            int leash = ShishouConfig.leash();
            if (ShishouConfig.petMode()) return petValid(o, t, leash);
            if (t.distanceToSqr(o) > (double) leash * leash) return false;
            return ShishouTargets.hostileFor(o, t);
        }
        return ShishouTargets.hostileFor(null, t);
    }

    /** Pet mode: may he hunt this creature now? What the wielder gave him (a blow, an attacker) within the soft line, else a hostile creature within the hunt radius of the state. Never a protected kind. */
    private boolean petValid(ServerPlayer o, LivingEntity t, int leash) {
        if (!ShishouPet.mayHunt(petState) || !t.isAlive() || ShishouTargets.protectedKind(o, t)) return false;
        long now = level().getGameTime();
        if (t.getId() == petTargetId && now < petTargetUntil) {
            if (petState == ShishouPet.State.STAY) return distanceToSqr(t) <= (ShishouPet.STAY_GUARD + 2.0) * (ShishouPet.STAY_GUARD + 2.0);       // a staying sword keeps his place even for what the wielder hit
            double line = leash + ShishouPet.FAR_SLACK + (order == ShishouPet.Order.ATTACK ? ShishouPet.ATTACK_EXTRA : 0.0);
            return o.distanceToSqr(t) <= line * line;
        }
        if (!ShishouTargets.hostileFor(o, t)) return false;
        Vec3 c = ShishouPet.aroundOwner(petState) ? o.position() : position();
        double r = ShishouPet.huntRadius(petState, order, leash) + (t == getTarget() ? (petState == ShishouPet.State.STAY ? 2.0 : 8.0) : 0.0);
        return r > 0.0 && c.distanceToSqr(t.position()) <= r * r;
    }

    // ---------------------------------------------------------------- claiming
    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
        if (level().isClientSide) return isDormant() ? InteractionResult.SUCCESS : InteractionResult.PASS;
        if (player instanceof ServerPlayer sp) ShishouService.claim(sp, this);
        return InteractionResult.CONSUME;
    }

    // ---------------------------------------------------------------- the strike
    public boolean strikeReady() { return strikeCooldown <= 0 && !isDormant(); }

    /** The telekinetic strike: the attack animation, the damage (level scaled, capped), the elements, the kill credit. Returns true when it landed. */
    public boolean strike(LivingEntity target) {
        if (!(level() instanceof ServerLevel sl) || !strikeReady() || target == null || !target.isAlive()) return false;
        if (!ShishouService.payStrike(this, sl)) return false;
        strikeCooldown = ShishouHunt.strikeCooldown(swordLevel(), ShishouConfig.flurryFast());
        attackTicks = ShishouRules.ATTACK_ANIM_TICKS;
        setState(ShishouRules.STATE_ATTACK);
        boolean landed = ShishouService.strike(this, sl, target);
        if (!target.isAlive()) {                                                              // a kill: the next prey is looked for at once
            setTarget(null);
            scanNow();
        }
        return landed;
    }

    // ---------------------------------------------------------------- the tick
    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) return;
        serverTick();
    }

    // ---------------------------------------------------------------- the loyalty throw
    private static final int LOYAL_OUT_TICKS = 15, LOYAL_HITS = 8;
    private static final double LOYAL_SPEED = 1.6, LOYAL_MAX_STEP = 3.0;                       // the step is also the length of the box he searches
    private boolean loyal, loyalBack, hunting;                                                   // hunting: let go in mid air, he fights on his own and flies home when nothing is left
    private int loyalTicks, idleTicks;
    private float loyalDamage;
    private Vec3 loyalDir = Vec3.ZERO;
    private final java.util.Set<Integer> loyalStruck = new java.util.HashSet<>();

    /** A thrown sword that flies straight out and comes back (no goals, no targets: nothing can talk him out of it). */
    void beginLoyal(Vec3 look, float damage) {
        loyal = true;
        loyalDir = look.normalize();
        loyalDamage = damage;
        setNoAi(true);
        setTarget(null);
        setDeltaMovement(Vec3.ZERO);
        setState(ShishouRules.STATE_AGGRO);
    }

    /** One tick of it: one ray, one small box, at most eight blows each way. About 24 blocks out, then home through anything. */
    private void loyalTick(ServerLevel sl) {
        ServerPlayer o = owner();
        if (o == null || o.level() != sl) return;                                                  // bodyUpkeep brings him home
        Vec3 from = position(), to;
        loyalTicks++;
        if (!loyalBack) {
            to = from.add(loyalDir.scale(LOYAL_SPEED));
            var wall = sl.clip(new net.minecraft.world.level.ClipContext(from, to, net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, this));
            boolean hit = wall.getType() != net.minecraft.world.phys.HitResult.Type.MISS;
            if (hit) to = wall.getLocation().subtract(loyalDir.scale(0.3));
            loyalBlows(sl, o, from, to);
            if (hit || loyalTicks >= LOYAL_OUT_TICKS) {
                if (ShishouConfig.throwHunts() && (order != ShishouPet.Order.FOLLOW || ShishouGoals.scan(this, sl, sl.getGameTime()) != null)) letGo();
                else { loyalBack = true; loyalTicks = 0; loyalStruck.clear(); }
            }
        } else {
            Vec3 home = o.position().add(0.0, 1.0, 0.0), way = home.subtract(from);
            double d = way.length();
            if (d < 1.6 || loyalTicks > 200) { ShishouService.recall(o); return; }
            to = from.add(way.scale(Math.min(d, Math.min(LOYAL_MAX_STEP, LOYAL_SPEED + 0.05 * loyalTicks)) / d));
            loyalBlows(sl, o, from, to);
        }
        Vec3 move = to.subtract(from);
        if (move.lengthSqr() > 1.0e-6) {
            setYRot((float) Math.toDegrees(Math.atan2(-move.x, move.z)));
            yBodyRot = yHeadRot = getYRot();
            setXRot((float) -Math.toDegrees(Math.atan2(move.y, move.horizontalDistance())));
        }
        setPos(to);
        if (tickCount % 3 == 0) trail(sl);
    }

    /** The end of the way out with a foe near: his own mind takes over (the goals pick and strike). */
    private void letGo() {
        loyal = false;
        hunting = true;
        idleTicks = 0;
        loyalStruck.clear();
        setNoAi(false);
        beginCharge();
    }

    /** Nothing left to fight: straight home into the slot he left. */
    private void flyHome() {
        beginLoyal(Vec3.ZERO, loyalDamage);
        hunting = false;
        loyalBack = true;
        loyalTicks = 0;
        loyalStruck.clear();
    }

    private void loyalBlows(ServerLevel sl, ServerPlayer o, Vec3 from, Vec3 to) {
        for (LivingEntity t : ShishouTargets.inPath(sl, this, o, from, to)) {
            if (loyalStruck.size() >= LOYAL_HITS) return;
            if (loyalStruck.add(t.getId())) com.newuniverse.nusmp.shishou.system.ShishouFormArts.thrownHit(o, sl, t, loyalDamage);
        }
    }

    private void serverTick() {
        ServerLevel sl = (ServerLevel) level();
        if (loyal) {
            if ((tickCount + getId()) % 20 == 0) ShishouService.bodyUpkeep(this, sl, sl.getGameTime());
            if (!isRemoved()) loyalTick(sl);
            return;
        }
        if (hunting) {
            idleTicks = getTarget() == null && order == ShishouPet.Order.FOLLOW && owner() != null ? idleTicks + 1 : 0;
            if (idleTicks >= ShishouRules.THROWN_IDLE_TICKS) { flyHome(); return; }
        }
        long now = sl.getGameTime();
        if (strikeCooldown > 0) strikeCooldown--;
        if (bounceTicks > 0) bounceTicks--;
        if (attackTicks > 0 && --attackTicks == 0 && state() == ShishouRules.STATE_ATTACK) setState(getTarget() != null ? ShishouRules.STATE_AGGRO : ShishouRules.STATE_IDLE);
        if (!isDormant()) {
            LivingEntity t = getTarget();
            if (state() == ShishouRules.STATE_IDLE && t != null) setState(ShishouRules.STATE_AGGRO);
            else if (state() == ShishouRules.STATE_AGGRO && t == null) setState(ShishouRules.STATE_IDLE);
            if (t != null) faceTowards(t);
            else if (getDeltaMovement().horizontalDistanceSqr() > 0.0004) {
                float yaw = (float) (Math.toDegrees(Math.atan2(-getDeltaMovement().x, getDeltaMovement().z)));
                setYRot(yaw);
                yBodyRot = yaw;
                yHeadRot = yaw;
            }
            if ((state() == ShishouRules.STATE_AGGRO || state() == ShishouRules.STATE_ATTACK) && (tickCount % 3) == 0) trail(sl);
        }
        if ((tickCount + getId()) % 20 == 0) ShishouService.bodyUpkeep(this, sl, now);
    }

    private void faceTowards(LivingEntity t) {
        Vec3 d = t.getEyePosition().subtract(position());
        double h = Math.sqrt(d.x * d.x + d.z * d.z);
        float yaw = (float) Math.toDegrees(Math.atan2(-d.x, d.z));
        float pitch = (float) -Math.toDegrees(Math.atan2(d.y, h));
        setYRot(yaw);
        yBodyRot = yaw;
        yHeadRot = yaw;
        setXRot(pitch);
    }

    /** The Rukh trail at the hilt and the point of the blade: two to three particles every third tick, light for a wielder's sword, dark for the wild one, through the perf budget. */
    private void trail(ServerLevel sl) {
        Vec3 look = calculateViewVector(getXRot(), getYRot());
        Vec3 c = position().add(0, 0.3, 0);
        Vec3 hilt = c.subtract(look.scale(ShishouRules.HILT_BACK));
        Vec3 tip = c.add(look.scale(ShishouRules.BLADE_LENGTH - ShishouRules.HILT_BACK));
        net.minecraft.core.particles.ParticleOptions p = isMinion() ? Fx.options(FxThemes.SKILL_SHISHOU, FxTone.LIGHT) : Fx.options(FxThemes.SKILL_SHISHOU, FxTone.DARK);
        PerfParticles.send(sl, p, hilt.x, hilt.y, hilt.z, 2, 0.08, 0.08, 0.08, 0.01);
        if (state() == ShishouRules.STATE_ATTACK) PerfParticles.send(sl, p, tip.x, tip.y, tip.z, 1, 0.05, 0.05, 0.05, 0.02);
    }

    /** Called by the service when the wild sword wants its pedestal (checked once a second). */
    public void setDormantPending(boolean v) { dormantPending = v; }

    /** The ground spot chosen by the pedestal goal. */
    public BlockPos groundSpot() { return groundSpot; }

    public void setGroundSpot(BlockPos p) { groundSpot = p; }

    /** The sword's mirrored level on the synced data (for the client's glow). */
    public void setSwordLevel(int l) { if (swordLevel() != l) entityData.set(LEVEL, Math.max(1, Math.min(ShishouLevels.MAX_LEVEL, l))); }

    // ---------------------------------------------------------------- never killed
    @Override
    public boolean isInvulnerableTo(DamageSource source) { return !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY); }

    @Override
    public boolean hurt(DamageSource source, float amount) { return false; }

    @Override public boolean isPushable() { return !isDormant(); }
    @Override public boolean fireImmune() { return true; }
    @Override public boolean canBeLeashed() { return false; }
    @Override public boolean removeWhenFarAway(double d) { return false; }
    @Override protected boolean shouldDespawnInPeaceful() { return false; }
    @Override public boolean canPickUpLoot() { return false; }
    @Override public boolean isPersistenceRequired() { return true; }

    /** Any removal that destroys the body and that nobody asked for is a loss: the world's record brings the sword back. */
    @Override
    public void remove(RemovalReason reason) {
        boolean lost = !level().isClientSide && !expectedRemoval && reason.shouldDestroy();
        super.remove(reason);
        if (lost) ShishouService.onBodyLost(this, level() instanceof ServerLevel sl ? sl : null, position());
    }

    // ---------------------------------------------------------------- saving
    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("State", state());
        tag.putBoolean("Minion", isMinion());
        if (ownerUuid != null) tag.putUUID("Owner", ownerUuid);
        tag.putInt("PetOrder", order.ordinal());
        tag.putBoolean("Loyal", loyal);
        tag.putBoolean("Hunting", hunting);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.hasUUID("Owner")) ownerUuid = tag.getUUID("Owner");
        entityData.set(MINION, tag.getBoolean("Minion"));
        order = ShishouPet.Order.byOrdinal(tag.getInt("PetOrder"));
        int s = tag.getInt("State");
        if (s == ShishouRules.STATE_DORMANT) makeDormant();
        else setState(ShishouRules.STATE_IDLE);
        hunting = tag.getBoolean("Hunting");
        if (tag.getBoolean("Loyal")) { beginLoyal(Vec3.ZERO, 0f); loyalBack = true; }               // saved in mid flight: he comes straight home
    }
}
