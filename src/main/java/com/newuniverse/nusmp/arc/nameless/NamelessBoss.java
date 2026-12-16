package com.newuniverse.nusmp.arc.nameless;

import com.newuniverse.nusmp.arc.ArcBoss;
import com.newuniverse.nusmp.arc.ArcCharacter;
import com.newuniverse.nusmp.arc.ArcSaga;
import com.newuniverse.nusmp.boss.rules.BossHealGuard;
import com.newuniverse.nusmp.entity.zogratis.Move;
import com.newuniverse.nusmp.entity.zogratis.MoveScheduler;
import com.newuniverse.nusmp.entity.zogratis.PowerCurve;
import com.newuniverse.nusmp.entity.zogratis.ZogratisBoss;
import com.newuniverse.nusmp.vfx.VfxShape;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Why: Nameless, King of the Dead (the Lich of "Reincarnated as a Sword" season 2, docs/owner/handoff/nameless.md), rank S, as an arc boss. He stands on the arcs' framework
 * ({@link ArcBoss}: telegraphed moves, the per-second damage budget, the boss bar, the arena and its leash) and adds, all server side and bounded:
 * <ul>
 * <li><b>The Untouchable lock</b> ({@link NamelessMath.Lock}): every attack passes through him until the lock is broken ({@link #breakLock}: stealing Space-Time Magic or breaking the grudge furnace;
 *     until the furnace room exists a safety net breaks it after {@code autoBreakSeconds}); the break stuns him for 5 s. {@code /kill} and the void still work (the framework checks them first).</li>
 * <li><b>Four phases</b>: the Untouchable, King of the Dead, the Great Grudge (berserk, below 50 percent) and the Last Grudge (a blast on everyone outside the lights, then his end).</li>
 * <li><b>Souls-like combat</b>: telegraphed moves with a locked aim, recovery windows, a poise bar whose break staggers him (50 percent more damage), no poise damage while he winds up a move
 *     (hyper armour), a timing jitter, a threat table that decides whom he fights, and counters to kiting and hiding behind cover.</li>
 * </ul>
 * He never heals, spawns at most {@code undeadCap} (10) undead through the framework's disciples, changes NO block, and one hit on a player takes at most {@code maxHitPercent} of their health.
 * Cost per tick: one comparison per module; every 20 ticks one target pick over at most 8 tracked players; gravity circle: one box query per 10 ticks while it stands (at most 80 ticks); the
 * Last Grudge: 12 s of a few particle calls, then one foe query. No world scan, no player list walk, no chunk load.
 */
public class NamelessBoss extends ArcBoss {
    public static final String ID = "nameless_lich";

    /** Who he is (the roster record every system of the arcs reads). Rank S, tier 5, never a floor boss: he is summoned by command, egg, the island or an arena. */
    public static final ArcCharacter CHARACTER = ArcCharacter.boss(ID, "Nameless")
            .title("King of the Dead").source("Reincarnated as a Sword").saga(ArcSaga.ALLIES).tier(5).colors(0x8A1CFF, 0xFF3AFF)
            .stats(24000, 30, 0.30, 14)
            .lines("Kukakaka... another visitor to my island. Come, be my servants.", "You dare tear my silence? Then feel the grudge of ten thousand dead!",
                    "I was only... a boy... who wanted... to go home.")
            .build();

    /** Synced flags the client draws from (the flicker, the glow, the red chains). */
    public static final int F_UNTOUCHABLE = 1, F_BERSERK = 2, F_STAGGER = 4, F_STUN = 8, F_LAST = 16;

    /** The last ticks of a telegraph in which the aimed spot no longer follows the target. */
    static final int FREEZE = NamelessMath.FREEZE;

    private static final EntityDataAccessor<Integer> PHASE_IDX = SynchedEntityData.defineId(NamelessBoss.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> FLAGS = SynchedEntityData.defineId(NamelessBoss.class, EntityDataSerializers.INT);

    private static final java.util.Set<NamelessBoss> LIVE = ConcurrentHashMap.newKeySet();
    private static final ResourceLocation HEALTH_ID = ResourceLocation.fromNamespaceAndPath("anime_multiverse", "nameless_boss/health");

    private List<Move> book;
    final NamelessMath.Lock lock = new NamelessMath.Lock();
    final NamelessMath.Poise poise = new NamelessMath.Poise(100f);
    final NamelessMath.Threat threat = new NamelessMath.Threat();
    final NamelessMath.Habit habit = new NamelessMath.Habit();
    final NamelessMath.Last last = new NamelessMath.Last();
    final NamelessMath.Furnace furnace = new NamelessMath.Furnace();
    private boolean modsApplied, berserk;
    private int grudge, lastCast = -1, foeCount, undeadCount;
    private long fightStart, staggerUntil, nextActAt, berserkUntil, flickerAt, hintAt, gravUntil, lastTarget, countsAt = -100;
    // ---- aim lock (one move at a time, so one set of fields)
    Vec3 aimLock;
    // ---- gravity pressure
    private Vec3 gravAt;
    // ---- the Last Grudge
    private final List<Vec3> lights = new ArrayList<>();
    private boolean lastBlasted, finishQueued, restoredLast;

    public NamelessBoss(EntityType<? extends NamelessBoss> type, Level level) {
        super(type, level);
        this.xpReward = 5000;
        if (!level.isClientSide) LIVE.add(this);
    }

    public static AttributeSupplier.Builder attributes() {
        return ZogratisBoss.bossAttributes(CHARACTER.health(), CHARACTER.attack(), CHARACTER.speed(), CHARACTER.armor(), 12.0);
    }

    // ================================================================ the live set (cap and cleanup)
    public static int liveCount() {
        prune();
        return LIVE.size();
    }

    private static void prune() {
        LIVE.removeIf(b -> b.isRemoved() || (b.tickCount == 0 && b.level() instanceof ServerLevel s && s.getEntity(b.getId()) != b));
    }

    public static List<NamelessBoss> live() {
        prune();
        return List.copyOf(LIVE);
    }

    public static void clearLive() { LIVE.clear(); }

    @Override public ArcCharacter character() { return CHARACTER; }

    @Override
    protected List<Move> moves() {
        if (book == null) book = NamelessMoves.build();
        return book;
    }

    // ================================================================ synced state
    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        super.defineSynchedData(b);
        b.define(PHASE_IDX, 0);
        b.define(FLAGS, 0);
    }

    /** 0..3: the Untouchable, King of the Dead, the Great Grudge, the Last Grudge. */
    public int phaseIdx() { return Math.max(0, Math.min(NamelessMath.PHASES - 1, entityData.get(PHASE_IDX))); }

    public int flags() { return entityData.get(FLAGS); }

    public boolean flag(int f) { return (flags() & f) != 0; }

    private void setFlag(int f, boolean on) {
        int now = entityData.get(FLAGS), want = on ? now | f : now & ~f;
        if (want != now) entityData.set(FLAGS, want);
    }

    public boolean lockUp() { return lock.up() && NamelessConfig.untouchable(); }

    public boolean berserk() { return berserk; }

    public int grudge() { return grudge; }

    // ================================================================ framework settings
    @Override protected int openingPower() { return PowerCurve.FULL; }

    @Override protected int gatesForm() { return FORM_BASE; }

    @Override protected boolean refillOnGates() { return false; }

    @Override public String barTitle() { return bossName() + ", " + CHARACTER.title() + " - " + NamelessMath.PHASE_NAMES[phaseIdx()]; }

    @Override protected double preferredRange(double suggested) { return Math.min(suggested, 5.0); }

    /** The framework multiplies by its power tuning: divide it out so the damage is base x the setting. */
    @Override
    protected float damageScale() { return (float) (NamelessConfig.damageMultiplier() / Math.max(0.1, tuning().damageMultiplier())); }

    /** The base of his blows: his melee attribute. */
    public float base() { return (float) getAttributeValue(Attributes.ATTACK_DAMAGE); }

    // ================================================================ the tick
    @Override
    protected void bossTick() {
        super.bossTick();
        if (level().isClientSide) return;
        LIVE.add(this);
        if (!(level() instanceof ServerLevel sl) || isDeadOrDying()) return;
        if (!modsApplied) applyHealth();
        long now = tickCount;
        if (fightActive()) {
            if (!NamelessConfig.untouchable() && lock.up()) lock.breakIt(NamelessMath.Cause.ADMIN, now - NamelessMath.STUN_TICKS);   // switched off: no lock and no stun
            if (NamelessMath.autoBreakDue(now - fightStart, NamelessConfig.autoBreakSeconds(), lock.up())) breakLock(NamelessMath.Cause.TIMEOUT);
            int want = NamelessMath.phaseOf(getHealth() / Math.max(1f, getMaxHealth()), lockUp(), last.used(), phaseIdx());
            if (want > phaseIdx()) enterPhase(sl, want);
            poise.tick(now);
            noteCast();
            if (now % 20 == 0) smarts(sl, now);
            if (gravUntil > now) tickGravity(sl, now);
            if (last.used()) tickLast(sl, now);
        }
        setFlag(F_UNTOUCHABLE, lockUp());
        setFlag(F_BERSERK, berserk);
        setFlag(F_STAGGER, staggerUntil > now);
        setFlag(F_STUN, lock.stunned(now));
        setFlag(F_LAST, last.active(now));
    }

    /** Notices a move that has just started: the rhythm jitter. */
    private void noteCast() {
        int c = state() == STATE_CASTING ? castingMove() : -1;
        if (c == lastCast) return;
        lastCast = c;
        if (c < 0) return;
        Move m = castingMoveOrNull();
        if (m == null) return;
        nextActAt = tickCount + m.windUpTicks() + m.recoveryTicks() + NamelessMath.jitter(2, NamelessConfig.jitter() ? 12 : 0, getRandom()::nextInt);
    }

    /** Once a second: whom he fights (the threat table, sometimes the wounded) and what the target is doing (kiting, hiding). */
    private void smarts(ServerLevel sl, long now) {
        LivingEntity t = getTarget();
        if (t != null && t.isAlive()) {
            habit.observe(distanceTo(t), hasLineOfSight(t));
        } else {
            habit.reset();
        }
        UUID top = threat.top(id -> {
            ServerPlayer p = sl.getServer().getPlayerList().getPlayer(id);
            return p != null && p.isAlive() && p.level() == sl && !p.isCreative() && !p.isSpectator() && p.distanceToSqr(this) < 48.0 * 48.0;
        }, now);
        LivingEntity pick = top == null ? null : sl.getServer().getPlayerList().getPlayer(top);
        if (pick != null && getRandom().nextFloat() < 0.25f) {                                  // now and then he turns on the wounded one in reach instead
            LivingEntity weak = null;
            for (LivingEntity f : foes(20.0)) if (weak == null || f.getHealth() / f.getMaxHealth() < weak.getHealth() / weak.getMaxHealth()) weak = f;
            if (weak != null && weak.getHealth() / weak.getMaxHealth() < 0.5f) pick = weak;
        }
        if (pick != null && pick != t && now - lastTarget >= 60) {                              // not more often than every 3 s: no flip-flopping
            setTarget(pick);
            lastTarget = now;
        }
    }

    // ================================================================ move choice
    /** The foes and undead near him, counted at most once a second (chooseMove runs every idle tick; two entity queries per tick would be waste). */
    private void refreshCounts(long now) {
        if (now - countsAt < 20) return;
        countsAt = now;
        foeCount = foes(48.0).size();
        undeadCount = disciples().size();
    }

    @Override
    protected int chooseMove(List<Move> bk, MoveScheduler.Situation s, long t) {
        long now = tickCount;
        if (staggerUntil > now || lock.stunned(now) || berserkUntil > now || last.used() || gravUntil > now + 20 || now < nextActAt) return -1;
        List<Move> sub = new ArrayList<>(bk.size());
        refreshCounts(now);
        for (Move m : bk) {
            if (NamelessMath.openingPhase(m.id()) > phaseIdx()) continue;
            if (NamelessMath.OVERLORD.equals(m.id()) && NamelessMath.summonCount(Math.max(1, foeCount), undeadCount, NamelessConfig.undeadCap()) <= 0) continue;   // the cap is full: nothing to call
            sub.add(m);
        }
        if (sub.isEmpty()) return -1;
        if (habit.hiding()) {                                                                    // behind cover: he steps to them
            for (Move m : sub) if (NamelessMath.SPACE_STEP.equals(m.id()) && moveEligible(m, s)) return bk.indexOf(m);
        }
        if (habit.kiting()) {                                                                    // kept at range: he answers at range
            List<Move> far = new ArrayList<>();
            for (Move m : sub) if (NamelessMath.ranged(m.id()) && moveEligible(m, s)) far.add(m);
            if (!far.isEmpty()) {
                int ci = super.chooseMove(far, s, t);
                if (ci >= 0) return bk.indexOf(far.get(ci));
            }
        }
        int i = super.chooseMove(sub, s, t);
        return i < 0 ? -1 : bk.indexOf(sub.get(i));
    }

    // ================================================================ damage
    @Override
    protected float filterDamage(DamageSource source, float amount) {
        float a = super.filterDamage(source, amount);
        if (a <= 0f || !(level() instanceof ServerLevel sl)) return a;
        long now = tickCount;
        if (last.active(now) || berserkUntil > now) return 0f;                                   // the Last Grudge and the berserk cinematic cannot be hurt
        if (lockUp()) {                                                                          // Untouchable: the attack passes through him
            if (now - flickerAt >= 6) {
                flickerAt = now;
                NamelessFx.puff(sl, NamelessFx.LOCK, position().add(0, getBbHeight() * 0.5, 0), 6, 0.5);
                NamelessFx.dark(sl, NamelessFx.SPACE, position().add(0, getBbHeight() * 0.5, 0), 4, 0.4);
            }
            if (source.getEntity() instanceof ServerPlayer p && now - hintAt >= 200) {
                hintAt = now;
                p.sendSystemMessage(Component.literal("Your blow passes through him. Break his lock: steal his Space-Time Magic, or destroy the grudge furnace.").withStyle(net.minecraft.ChatFormatting.GRAY));
            }
            return 0f;
        }
        if (source.getEntity() instanceof ServerPlayer p) threat.add(p.getUUID(), a, now);
        boolean down = staggerUntil > now || lock.stunned(now);
        if (down) {
            a *= NamelessMath.RIPOSTE;                                                           // the riposte window
        } else {
            boolean heavy = a > getMaxHealth() * 0.003f;
            if (poise.hit(NamelessMath.poiseOf(a, heavy), now, state() == STATE_CASTING)) stagger(sl);   // hyper armour while he winds up a move; a full bar breaks his guard
        }
        boolean wasUsed = last.used();
        a = NamelessMath.beforeDeath(getHealth(), a, last, now, NamelessConfig.lastGrudge());
        if (!wasUsed && last.used()) beginLast(sl);
        return a;
    }

    /** A hit of his: base x the setting x his grudge and berserk, then capped at a share of the victim's health. */
    @Override
    public boolean strike(LivingEntity victim, float baseDamage, boolean magic) {
        if (victim == null || !victim.isAlive() || isFamily(victim)) return false;
        DamageSource src = magic ? damageSources().indirectMagic(this, this) : damageSources().mobAttack(this);
        float dealt = bossDamage(victim, baseDamage) * NamelessMath.grudgeFactor(grudge) * (berserk ? 1.25f : 1f);
        if (victim instanceof Player) {
            double share = NamelessConfig.maxHitPercent();
            if (src.scalesWithDifficulty() && level().getDifficulty() == Difficulty.HARD) share /= 1.5;
            dealt = NamelessMath.capHit(dealt, victim.getMaxHealth(), share);
        }
        return victim.hurt(src, dealt);
    }

    /** His guard breaks: a stagger (he starts nothing and takes 50 percent more). */
    private void stagger(ServerLevel sl) {
        staggerUntil = Math.max(staggerUntil, tickCount + NamelessConfig.staggerTicks());
        interruptCast();
        getNavigation().stop();
        NamelessFx.burst(sl, NamelessFx.FIST, position().add(0, getBbHeight() * 0.6, 0), 14, 0.7);
        sl.playSound(null, blockPosition(), SoundEvents.SHIELD_BREAK, SoundSource.HOSTILE, 1.6f, 0.6f);
    }

    // ================================================================ the lock
    /** Breaks the Untouchable lock (stolen Space-Time Magic, the third furnace core, the safety net, an admin). True if it was up. */
    public boolean breakLock(NamelessMath.Cause cause) {
        if (!lock.breakIt(cause, tickCount)) return false;
        if (level() instanceof ServerLevel sl) {
            interruptCast();
            NamelessFx.ring(sl, NamelessFx.LOCK, position(), 5.0, 24);
            NamelessFx.burst(sl, NamelessFx.SPACE, position().add(0, getBbHeight() * 0.5, 0), 20, 1.2);
            sl.playSound(null, blockPosition(), SoundEvents.CHAIN_BREAK, SoundSource.HOSTILE, 3f, 0.5f);
            announce("The lock shatters. " + bossName() + " staggers!");
        }
        return true;
    }

    /** The furnace reports a broken core (0..2); the third breaks the lock. */
    public void furnaceCore(int index) {
        if (furnace.breakCore(index)) breakLock(NamelessMath.Cause.FURNACE);
    }

    // ================================================================ phases
    private void enterPhase(ServerLevel sl, int to) {
        entityData.set(PHASE_IDX, to);
        interruptCast();
        getNavigation().stop();
        Vec3 mid = position().add(0, getBbHeight() * 0.6, 0);
        switch (to) {
            case NamelessMath.P_KING -> {
                NamelessFx.ring(sl, NamelessFx.GRUDGE, position(), 6.0, 22);
                say("So you broke it. Kukakaka... now I will fight you as I am.");
            }
            case NamelessMath.P_GRUDGE -> {
                berserk = true;
                berserkUntil = tickCount + 50;                                                   // the berserk cinematic: he cannot be hurt, and starts nothing
                NamelessFx.burst(sl, NamelessFx.GRUDGE, mid, 24, 1.6);
                NamelessFx.shape(sl, VfxShape.DARK_BLACK_MOON, mid, mid.add(0, 1, 0), NamelessFx.RGB_GRUDGE, 50, 3.0);
                sl.playSound(null, blockPosition(), SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 2f, 0.6f);
                say("GRUDGE... GRUDGE! Burn with me!");
            }
            default -> { }
        }
    }

    // ================================================================ the Last Grudge (a blast on everyone outside the lights, then his end)
    private void beginLast(ServerLevel sl) {
        interruptCast();
        getNavigation().stop();
        setNoGravity(true);
        setDeltaMovement(Vec3.ZERO);
        lastBlasted = false;
        finishQueued = false;
        lights.clear();
        int players = Math.max(1, foes(60.0).size());
        int n = NamelessMath.lights(players);
        Vec3 c = arenaCenter();
        for (int i = 0; i < n; i++) {
            double a = Math.PI * 2 * i / n + 0.5;
            lights.add(c.add(Math.cos(a) * 8.0, 0, Math.sin(a) * 8.0));
        }
        say("It is not over... I will take you all with me!");
        announce("Stand inside a light! Each light holds three.");
        sl.playSound(null, blockPosition(), SoundEvents.WITHER_DEATH, SoundSource.HOSTILE, 2.5f, 0.5f);
    }

    private void tickLast(ServerLevel sl, long now) {
        if (now % 10 == 0) {
            for (Vec3 l : lights) NamelessFx.ring(sl, NamelessFx.UNDEAD, l, 2.5, 10);
            NamelessFx.burst(sl, NamelessFx.GRUDGE, position().add(0, getBbHeight() * 0.7, 0), 6, 0.8);
        }
        if (!last.due(now)) return;
        if (!lastBlasted) {
            lastBlasted = true;
            if (!restoredLast) blast(sl);                                                        // a restart in the middle of the Last Grudge skips the blast (the lights are gone)
        }
        if (!finishQueued) {
            finishQueued = true;
            later(60, this::finishLast);                                                         // silence, then the end
        }
    }

    /** The blast: everyone outside a light takes 80 percent of their health (never a kill from full health); each light seats three. */
    private void blast(ServerLevel sl) {
        int[] seated = new int[lights.size()];
        NamelessFx.burst(sl, NamelessFx.GRUDGE, position().add(0, getBbHeight() * 0.6, 0), 40, 2.5);
        sl.playSound(null, blockPosition(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 4f, 0.5f);
        for (LivingEntity f : foes(80.0)) {
            boolean inLight = false;
            for (int i = 0; i < lights.size() && !inLight; i++) {
                Vec3 l = lights.get(i);
                double dx = f.getX() - l.x, dz = f.getZ() - l.z;
                if (dx * dx + dz * dz <= 2.5 * 2.5 && seated[i] < 3) {
                    seated[i]++;
                    inLight = true;
                }
            }
            float dmg = NamelessMath.lastBlast(f.getHealth(), f.getMaxHealth(), inLight);
            if (dmg > 0f) f.hurt(damageSources().indirectMagic(this, this), dmg);
        }
    }

    private void finishLast() {
        if (!isAlive() || !(level() instanceof ServerLevel)) return;
        setNoGravity(false);
        lights.clear();
        say("Thank you... for hearing me.");
        dpsBudget().bypass(() -> kill());
    }

    // ================================================================ gravity pressure (state: one circle at a time)
    void startGravity(Vec3 at, int ticks) {
        gravAt = at;
        gravUntil = tickCount + ticks;
    }

    private void tickGravity(ServerLevel sl, long now) {
        if (gravAt == null) { gravUntil = 0L; return; }
        if (now % 10 != 0) return;
        NamelessFx.ring(sl, NamelessFx.GRAVITY, gravAt, 6.0, 14);
        NamelessFx.puff(sl, NamelessFx.GRAVITY, gravAt.add(0, 0.5, 0), 6, 2.5);
        for (LivingEntity f : foesAround(gravAt, 6.0)) {
            f.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN, 24, 3, true, false));
            f.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.JUMP, 24, 128, true, false));       // no jumping
        }
        if (now >= gravUntil) gravUntil = 0L;
    }

    // ================================================================ move helpers (used by NamelessMoves)
    /** The spot a move aims at: the target's position while more than {@link #FREEZE} ticks of the telegraph are left, then frozen (so a player who keeps moving escapes it). */
    Vec3 aim(LivingEntity target, int ticksLeft) {
        if (aimLock == null || ticksLeft > FREEZE) aimLock = target.position();
        return aimLock;
    }

    void clearLock() { aimLock = null; }

    /** Foes in front of him in a lane: along 0..reach, across within halfWidth. At most 12 are looked at. */
    List<LivingEntity> lane(Vec3 from, Vec3 dir, double reach, double halfWidth) {
        List<LivingEntity> out = new ArrayList<>();
        Vec3 d = new Vec3(dir.x, 0, dir.z);
        if (d.lengthSqr() < 1e-6) return out;
        d = d.normalize();
        int n = 0;
        for (LivingEntity f : foesAround(from, reach + 2.0)) {
            if (n++ >= 12) break;
            Vec3 r = f.position().subtract(from);
            double along = r.x * d.x + r.z * d.z, across = Math.abs(r.x * d.z - r.z * d.x);
            if (along >= -0.6 && along <= reach && across <= halfWidth + f.getBbWidth() * 0.5) out.add(f);
        }
        return out;
    }

    /** Foes inside a cone in front of him: within {@code reach} and within {@code halfAngleDeg} of {@code dir}. At most 12 are looked at. */
    List<LivingEntity> cone(Vec3 from, Vec3 dir, double reach, double halfAngleDeg) {
        List<LivingEntity> out = new ArrayList<>();
        Vec3 d = new Vec3(dir.x, 0, dir.z);
        if (d.lengthSqr() < 1e-6) return out;
        d = d.normalize();
        double min = Math.cos(Math.toRadians(halfAngleDeg));
        int n = 0;
        for (LivingEntity f : foesAround(from, reach)) {
            if (n++ >= 12) break;
            Vec3 r = new Vec3(f.getX() - from.x, 0, f.getZ() - from.z);
            if (r.lengthSqr() < 1e-6 || r.normalize().dot(d) >= min) out.add(f);
        }
        return out;
    }

    /** Knocks a foe away from a point. */
    void shove(LivingEntity f, Vec3 from, double power) {
        Vec3 away = f.position().subtract(from).multiply(1, 0, 1);
        if (away.lengthSqr() > 1e-4) f.knockback(power, -away.x, -away.z);
    }

    boolean withinLeash(Vec3 p) {
        double leash = ARENA_RADIUS - 6.0;
        return p.distanceToSqr(arenaCenter()) <= leash * leash;
    }

    /** A blink inside the arena (false when his body does not fit or the spot is outside it). */
    boolean warp(Vec3 dest) { return dest != null && withinLeash(dest) && blinkTo(dest); }

    // ================================================================ speech, fight start and end
    @Override
    protected void onFightStart() {
        super.onFightStart();
        fightStart = tickCount;
        poise.reset();
        threat.clear();
        habit.reset();
        last.reset();
        lock.reset();
        furnace.reset();
        grudge = 0;
        berserk = false;
        lastBlasted = false;
        finishQueued = false;
        restoredLast = false;
        if (NamelessConfig.speak()) say("Welcome, little ones. Let us play.");
    }

    @Override
    protected void onFightEnd(boolean won) {
        super.onFightEnd(won);
        resetStates();
        if (!won) {
            entityData.set(PHASE_IDX, 0);                                   // an abandoned fight: back to the first phase at full health, the lock up again
            lock.reset();
            last.reset();
            if (level() instanceof ServerLevel) dpsBudget().bypass(() -> BossHealGuard.allow(() -> setHealth(getMaxHealth())));
        }
    }

    private void resetStates() {
        aimLock = null;
        gravAt = null;
        gravUntil = 0L;
        staggerUntil = berserkUntil = nextActAt = 0L;
        berserk = false;
        lights.clear();
        lastBlasted = false;
        finishQueued = false;
        setNoGravity(false);
        entityData.set(FLAGS, 0);
    }

    @Override
    public void remove(RemovalReason reason) {
        LIVE.remove(this);
        super.remove(reason);
    }

    /** A player left, died or changed dimension: he forgets everything that names them. */
    public void forget(UUID id) {
        fighters().remove(id);
        threat.forget(id);
    }

    private void applyHealth() {
        modsApplied = true;
        AttributeInstance max = getAttribute(Attributes.MAX_HEALTH);
        if (max == null) return;
        double want = NamelessConfig.healthMultiplier() - 1.0;
        AttributeModifier have = max.getModifier(HEALTH_ID);
        if (have != null && Math.abs(have.amount() - want) < 1.0e-6) return;
        if (Math.abs(want) < 1.0e-9) {
            max.removeModifier(HEALTH_ID);
            return;
        }
        float share = getHealth() / Math.max(1f, getMaxHealth());
        max.addOrReplacePermanentModifier(new AttributeModifier(HEALTH_ID, want, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        float to = Math.min(getMaxHealth(), share * getMaxHealth());
        dpsBudget().bypass(() -> BossHealGuard.allow(() -> setHealth(to)));
    }

    // ================================================================ save (a restart in the middle of a fight)
    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("nm_phase", phaseIdx());
        tag.putBoolean("nm_lock", lock.up());
        tag.putLong("nm_stun", Math.max(0L, lock.stunUntil() - tickCount));
        tag.putBoolean("nm_last", last.used());
        tag.putBoolean("nm_berserk", berserk);
        tag.putInt("nm_grudge", grudge);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (!tag.contains("nm_phase")) return;
        entityData.set(PHASE_IDX, Math.max(0, Math.min(NamelessMath.PHASES - 1, tag.getInt("nm_phase"))));
        lock.restore(tag.getBoolean("nm_lock"), tag.getLong("nm_stun"), tickCount);
        berserk = tag.getBoolean("nm_berserk");
        grudge = Math.max(0, Math.min(NamelessMath.GRUDGE_MAX, tag.getInt("nm_grudge")));
        if (tag.getBoolean("nm_last")) {                                                                        // a restart during the Last Grudge ends it at once, without the blast
            last.restore(true, tickCount - NamelessMath.LAST_TICKS - 1);
            restoredLast = true;
        }
    }

    // ================================================================ test hooks (the CI self-test cannot wait for real fights)
    void forcePhaseForTest(int phase) { entityData.set(PHASE_IDX, Math.max(0, Math.min(NamelessMath.PHASES - 1, phase))); }

    List<Move> moveListForTest() { return moves(); }

    void clearForTest() { resetStates(); }

    boolean hasStatesForTest() { return aimLock != null || gravUntil != 0L || !lights.isEmpty() || staggerUntil != 0L; }

    boolean staggeredForTest() { return staggerUntil > tickCount; }

    /** Runs the gravity circle to its end at once. */
    void runGravityForTest(ServerLevel sl) {
        if (gravAt == null) return;
        tickGravityNow(sl);
        gravUntil = 0L;
    }

    private void tickGravityNow(ServerLevel sl) {
        if (gravAt == null) return;
        NamelessFx.ring(sl, NamelessFx.GRAVITY, gravAt, 6.0, 14);
        for (LivingEntity f : foesAround(gravAt, 6.0)) f.removeAllEffects();
    }
}
