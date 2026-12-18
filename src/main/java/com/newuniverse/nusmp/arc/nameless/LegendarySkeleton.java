package com.newuniverse.nusmp.arc.nameless;

import com.newuniverse.nusmp.arc.ArcBoss;
import com.newuniverse.nusmp.arc.ArcCharacter;
import com.newuniverse.nusmp.arc.ArcSaga;
import com.newuniverse.nusmp.entity.zogratis.Move;
import com.newuniverse.nusmp.entity.zogratis.MoveScheduler;
import com.newuniverse.nusmp.entity.zogratis.PowerCurve;
import com.newuniverse.nusmp.entity.zogratis.ZogratisBoss;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * Why: floor 9 of the Floating Island, the Legendary Skeleton, the skeleton knight (floating-island pack 2_FLOATING_ISLAND_DUNGEON.md section 5): a real Souls-style boss on the arc boss framework, as the
 * owner asked (every boss telegraphs, has a punish window, hits hard but capped). Phase 1 MOUNTED: charges and trampling on his skeleton horse, which is a GUARD bar (hits fill it; break it and he is
 * thrown down). Phase 2 ON FOOT: sword combos, each swing followed by an Auto Magic Strike that hits by itself, a cleave and a whirl. Phase 3 UNLEASH POTENTIAL at 30% health: red and black, his blows
 * hit 50% harder, he is faster, and his own health drains until a floor (the player can win by surviving or by finishing him). His sword Death Gaze has a 3% chance per hit of a heavy bleed
 * (wither for 8 s), never an instant kill. Worst case per move: at most 4 timed foe queries and 5 lane/cone queries, no entity spawned, no block changed; effects go through the shared budgets. The
 * horse has no model of its own yet (the guard stands for it).
 */
public class LegendarySkeleton extends ArcBoss {
    public static final String ID = "legendary_skeleton";

    public static final ArcCharacter CHARACTER = ArcCharacter.boss(ID, "Legendary Skeleton").title("the Skeleton Knight").source("Reincarnated as a Sword").saga(ArcSaga.ALLIES).tier(4)
            .colors(0xC02A2A, 0x2A2A38).stats(9000, 26, 0.30, 12)
            .lines("Hrrr... a living one. Come, let the sword speak.", "You are strong. Then I will no longer hold back: UNLEASH!", "Well fought... rest, as I will rest.")
            .build();

    static final int FREEZE = 8;
    private static final EntityDataAccessor<Integer> PHASE_IDX = SynchedEntityData.defineId(LegendarySkeleton.class, EntityDataSerializers.INT);

    private List<Move> book;
    final LegendaryMath.Guard guard = new LegendaryMath.Guard();
    final FloorBrain brain = new FloorBrain();
    final NamelessMath.Poise poise = new NamelessMath.Poise(110f);
    private static final java.util.Set<String> CLOSERS = java.util.Set.of(LegendaryMath.CHARGE, LegendaryMath.RUSH, LegendaryMath.STRIKE, LegendaryMath.GAZE);
    private long staggerUntil, nextActAt, lastDrain;
    Vec3 aimLock;

    public LegendarySkeleton(EntityType<? extends LegendarySkeleton> type, Level level) {
        super(type, level);
        this.xpReward = 3000;
        if (!level.isClientSide) {                                                           // he holds Death Gaze (never dropped; the boss has its own drop table)
            setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, new net.minecraft.world.item.ItemStack(com.newuniverse.nusmp.item.NUItems.DEATH_GAZE.get()));
            setDropChance(net.minecraft.world.entity.EquipmentSlot.MAINHAND, 0f);
        }
    }

    public static AttributeSupplier.Builder attributes() {
        return ZogratisBoss.bossAttributes(CHARACTER.health(), CHARACTER.attack(), CHARACTER.speed(), CHARACTER.armor(), 8.0);
    }

    @Override public ArcCharacter character() { return CHARACTER; }

    @Override
    protected List<Move> moves() {
        if (book == null) book = LegendaryMoves.build();
        return book;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        super.defineSynchedData(b);
        b.define(PHASE_IDX, 0);
    }

    public int phaseIdx() { return Math.max(0, Math.min(LegendaryMath.PHASES - 1, entityData.get(PHASE_IDX))); }

    public boolean guardBroken() { return guard.broken(); }

    @Override protected int openingPower() { return PowerCurve.FULL; }

    @Override protected int gatesForm() { return FORM_BASE; }

    @Override protected boolean refillOnGates() { return false; }

    @Override public String barTitle() { return bossName() + ", " + CHARACTER.title() + " - " + LegendaryMath.PHASE_NAMES[phaseIdx()]; }

    @Override protected double preferredRange(double suggested) { return Math.min(suggested, 4.0); }

    @Override protected float damageScale() { return (float) (NamelessConfig.damageMultiplier() / Math.max(0.1, tuning().damageMultiplier())); }

    public float base() { return (float) getAttributeValue(Attributes.ATTACK_DAMAGE); }

    // ================================================================ the tick
    @Override
    protected void bossTick() {
        super.bossTick();
        if (level().isClientSide || !(level() instanceof ServerLevel sl) || isDeadOrDying() || !fightActive()) return;
        long nowT = tickCount;
        poise.tick(nowT);
        if (nowT % 20 == 0) brain.think(this, sl, nowT, foes(20.0));
        int want = LegendaryMath.phaseOf(getHealth() / Math.max(1f, getMaxHealth()), guard.broken(), phaseIdx());
        if (want > phaseIdx()) enterPhase(sl, want);
        if (phaseIdx() == LegendaryMath.P_UNLEASHED && tickCount - lastDrain >= 20) {              // Unleash Potential: his own health burns, once a second, down to the floor
            lastDrain = tickCount;
            float step = LegendaryMath.drainStep(getHealth(), getMaxHealth());
            if (step > 0f) dpsBudget().bypass(() -> setHealth(getHealth() - step));
            if (tickCount % 40 == 0) NamelessFx.puff(sl, NamelessFx.HELL, position().add(0, getBbHeight() * 0.6, 0), 6, 0.5);
        }
    }

    private void enterPhase(ServerLevel sl, int to) {
        entityData.set(PHASE_IDX, to);
        interruptCast();
        getNavigation().stop();
        Vec3 mid = position().add(0, getBbHeight() * 0.6, 0);
        if (to == LegendaryMath.P_FOOT) {
            staggerUntil = tickCount + 50;                                                          // thrown from his horse: a punish window
            NamelessFx.burst(sl, NamelessFx.FIST, mid, 18, 1.2);
            say("The horse falls... then I fight on foot!");
        } else {
            NamelessFx.burst(sl, NamelessFx.HELL, mid, 30, 1.6);
            sl.playSound(null, blockPosition(), net.minecraft.sounds.SoundEvents.WITHER_SPAWN, net.minecraft.sounds.SoundSource.HOSTILE, 1.6f, 0.5f);
            say("UNLEASH POTENTIAL! Everything I have!");
        }
    }

    @Override
    protected int chooseMove(List<Move> bk, MoveScheduler.Situation s, long t) {
        long now = tickCount;
        if (staggerUntil > now || now < nextActAt) return -1;
        List<Move> sub = new ArrayList<>(bk.size());
        int p = phaseIdx();
        for (Move m : bk) if (LegendaryMath.openingPhase(m.id()) <= p && p <= LegendaryMath.closingPhase(m.id())) sub.add(m);
        if (sub.isEmpty()) return -1;
        if (brain.kiting()) {                                                                       // kept at range: he answers with a gap-closer or a ranged move
            List<Move> far = new ArrayList<>();
            for (Move m : sub) if (CLOSERS.contains(m.id()) && moveEligible(m, s)) far.add(m);
            if (!far.isEmpty()) {
                int ci = super.chooseMove(far, s, t);
                if (ci >= 0) { nextActAt = now + 12; return bk.indexOf(far.get(ci)); }
            }
        }
        int i = super.chooseMove(sub, s, t);
        if (i >= 0) nextActAt = now + NamelessMath.jitter(4, 8, n -> getRandom().nextInt(n)) + (long) (10 * LegendaryMath.pace(p));
        return i < 0 ? -1 : bk.indexOf(sub.get(i));
    }

    @Override
    protected float filterDamage(DamageSource source, float amount) {
        float a = super.filterDamage(source, amount);
        if (a <= 0f) return a;
        if (phaseIdx() == LegendaryMath.P_MOUNTED && source.getEntity() instanceof Player) {
            boolean heavy = a > getMaxHealth() * 0.004f;
            if (guard.hit(LegendaryMath.guardOf(a, heavy))) a *= 1.0f;                                // the break itself is picked up by bossTick
        }
        long nowD = tickCount;
        if (source.getEntity() instanceof net.minecraft.server.level.ServerPlayer sp) brain.hurtBy(sp.getUUID(), a, nowD);
        if (staggerUntil > nowD) a *= NamelessMath.RIPOSTE;                                           // the punish window
        else if (source.getEntity() instanceof Player && phaseIdx() != LegendaryMath.P_MOUNTED && poise.hit(NamelessMath.poiseOf(a, a > getMaxHealth() * 0.004f), nowD, state() == STATE_CASTING)) {
            staggerUntil = nowD + 40;                                                                 // on foot a full poise bar breaks his guard (hyper armour while he winds up a move)
            interruptCast();
            if (level() instanceof ServerLevel sl2) NamelessFx.burst(sl2, NamelessFx.FIST, position().add(0, getBbHeight() * 0.6, 0), 14, 1.0);
        }
        return a;
    }

    /** A hit of his: base x the setting x his phase factor, capped at a share of the victim's health; the sword may bleed (Death Gaze). */
    @Override
    public boolean strike(LivingEntity victim, float baseDamage, boolean magic) {
        if (victim == null || !victim.isAlive() || isFamily(victim)) return false;
        DamageSource src = magic ? damageSources().indirectMagic(this, this) : damageSources().mobAttack(this);
        float dealt = bossDamage(victim, baseDamage) * LegendaryMath.damageFactor(phaseIdx());
        if (victim instanceof Player) {
            double share = NamelessConfig.maxHitPercent();
            if (src.scalesWithDifficulty() && level().getDifficulty() == Difficulty.HARD) share /= 1.5;
            dealt = NamelessMath.capHit(dealt, victim.getMaxHealth(), share);
        }
        boolean hit = victim.hurt(src, dealt);
        if (hit && !magic && LegendaryMath.deathGaze(LegendaryMath.DEATH_GAZE_CHANCE, () -> getRandom().nextDouble()))
            victim.addEffect(new MobEffectInstance(MobEffects.WITHER, LegendaryMath.GAZE_TICKS, 1));    // Death Gaze: a heavy bleed, never an instant kill
        return hit;
    }

    // ================================================================ helpers for the moves
    Vec3 aim(LivingEntity target, int ticksLeft) {
        if (aimLock == null || ticksLeft > FREEZE) aimLock = target.position();
        return aimLock;
    }

    void clearLock() { aimLock = null; }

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

    /** A short dash to a spot (false when the body does not fit there). */
    boolean dash(Vec3 dest) { return dest != null && blinkTo(dest); }

    void shove(LivingEntity f, Vec3 from, double power) {
        Vec3 away = f.position().subtract(from).multiply(1, 0, 1);
        if (away.lengthSqr() > 1e-4) f.knockback(power, -away.x, -away.z);
    }

    // ================================================================ save
    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("ls_phase", phaseIdx());
        tag.putBoolean("ls_guard", guard.broken());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (!tag.contains("ls_phase")) return;
        entityData.set(PHASE_IDX, Math.max(0, Math.min(LegendaryMath.PHASES - 1, tag.getInt("ls_phase"))));
        guard.restore(tag.getBoolean("ls_guard"));
    }

    // ================================================================ test hooks (the CI self-test)
    public List<Move> moveListForTest() { return moves(); }

    public void forcePhaseForTest(int p) { entityData.set(PHASE_IDX, Math.max(0, Math.min(LegendaryMath.PHASES - 1, p))); }

    @Override
    public void die(net.minecraft.world.damagesource.DamageSource source) {
        super.die(source);
        if (!dead) return;
        FloorLoot.pay(this, source, new net.minecraft.world.item.ItemStack(com.newuniverse.nusmp.item.NUItems.DEATH_GAZE.get()), "The Legendary Skeleton lets go of his greatsword: Death Gaze.");
    }
}
