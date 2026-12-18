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
 * Why: floor 8 of the Floating Island, the Elder Zombie Greater Spearer (floating-island pack: a red-haired undead spear woman with scars, with the chain room): the second real boss of the island,
 * on the arc boss framework. Phase 1 SPEAR: thrusts, a triple thrust, a sweep, a leaping stab. Phase 2 CHAINS at 60% health: her chains sweep the room and PULL a target to her. Phase 3 FURY at 25%:
 * a rain of spears on marks she draws first, her blows hit 35% harder and she is faster. Undead regeneration: while nobody has hurt her for 8 seconds she heals 0.3% a second (a stalling fight is
 * punished, an attacking one is not). Her poise breaks like Nameless's (a full bar staggers her 2 s, +50% damage taken). Every move telegraphs a lane or ring and fixes it for the last 8 ticks; a hit
 * on a player is capped by the Brutal Souls setting. Worst case per move: at most 5 timed foe queries, no entity spawned, no block changed; effects go through the shared budgets.
 */
public class ElderSpearer extends ArcBoss {
    public static final String ID = "elder_zombie_spearer";

    public static final ArcCharacter CHARACTER = ArcCharacter.boss(ID, "Elder Zombie Greater Spearer").title("the Scarred Spearwoman").source("Reincarnated as a Sword").saga(ArcSaga.ALLIES).tier(4)
            .colors(0xC0402A, 0x3A2A2A).stats(8000, 24, 0.32, 10)
            .lines("Grrr... the living. Let me add you to my chains.", "Burn... burn it all! My spear will find your heart!", "At last... the chains... fall silent...")
            .build();

    static final int FREEZE = 8;
    private static final EntityDataAccessor<Integer> PHASE_IDX = SynchedEntityData.defineId(ElderSpearer.class, EntityDataSerializers.INT);

    private List<Move> book;
    final NamelessMath.Poise poise = new NamelessMath.Poise(90f);
    final FloorBrain brain = new FloorBrain();
    private static final java.util.Set<String> CLOSERS = java.util.Set.of(SpearerMath.LEAP, SpearerMath.CHAIN_PULL, SpearerMath.RAIN);
    private long staggerUntil, nextActAt, lastRegen, lastHurt = -1000L;
    Vec3 aimLock;

    public ElderSpearer(EntityType<? extends ElderSpearer> type, Level level) {
        super(type, level);
        this.xpReward = 3000;
        if (!level.isClientSide) {                                                           // she holds her spear (never dropped)
            setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, new net.minecraft.world.item.ItemStack(com.newuniverse.nusmp.item.NUItems.ELDERS_SPEAR.get()));
            setDropChance(net.minecraft.world.entity.EquipmentSlot.MAINHAND, 0f);
        }
    }

    public static AttributeSupplier.Builder attributes() {
        return ZogratisBoss.bossAttributes(CHARACTER.health(), CHARACTER.attack(), CHARACTER.speed(), CHARACTER.armor(), 6.0);
    }

    @Override public ArcCharacter character() { return CHARACTER; }

    @Override
    protected List<Move> moves() {
        if (book == null) book = SpearerMoves.build();
        return book;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        super.defineSynchedData(b);
        b.define(PHASE_IDX, 0);
    }

    public int phaseIdx() { return Math.max(0, Math.min(SpearerMath.PHASES - 1, entityData.get(PHASE_IDX))); }

    @Override protected int openingPower() { return PowerCurve.FULL; }

    @Override protected int gatesForm() { return FORM_BASE; }

    @Override protected boolean refillOnGates() { return false; }

    @Override public String barTitle() { return bossName() + ", " + CHARACTER.title() + " - " + SpearerMath.PHASE_NAMES[phaseIdx()]; }

    @Override protected double preferredRange(double suggested) { return Math.min(suggested, 4.5); }

    @Override protected float damageScale() { return (float) (NamelessConfig.damageMultiplier() / Math.max(0.1, tuning().damageMultiplier())); }

    public float base() { return (float) getAttributeValue(Attributes.ATTACK_DAMAGE); }

    @Override
    protected void bossTick() {
        super.bossTick();
        if (level().isClientSide || !(level() instanceof ServerLevel sl) || isDeadOrDying() || !fightActive()) return;
        long now = tickCount;
        int want = SpearerMath.phaseOf(getHealth() / Math.max(1f, getMaxHealth()), phaseIdx());
        if (want > phaseIdx()) enterPhase(sl, want);
        poise.tick(now);
        if (now % 20 == 0) brain.think(this, sl, now, foes(20.0));
        if (now - lastRegen >= 20) {                                                                 // undead regeneration while nobody hurts her
            lastRegen = now;
            float step = SpearerMath.regenStep(getHealth(), getMaxHealth(), now, lastHurt);
            if (step > 0f) {
                dpsBudget().bypass(() -> com.newuniverse.nusmp.boss.rules.BossHealGuard.allow(() -> setHealth(Math.min(getMaxHealth(), getHealth() + step))));
                NamelessFx.puff(sl, NamelessFx.UNDEAD, position().add(0, getBbHeight() * 0.5, 0), 4, 0.5);
            }
        }
    }

    private void enterPhase(ServerLevel sl, int to) {
        entityData.set(PHASE_IDX, to);
        interruptCast();
        getNavigation().stop();
        Vec3 mid = position().add(0, getBbHeight() * 0.6, 0);
        staggerUntil = tickCount + 30;
        if (to == SpearerMath.P_CHAINS) {
            NamelessFx.ring(sl, NamelessFx.CHAIN, position(), 7.0, 22);
            say("The chains... they wake! Come closer, living one.");
        } else {
            NamelessFx.burst(sl, NamelessFx.HELL, mid, 26, 1.6);
            sl.playSound(null, blockPosition(), net.minecraft.sounds.SoundEvents.WITHER_SPAWN, net.minecraft.sounds.SoundSource.HOSTILE, 1.4f, 0.7f);
            say("BURN! BURN IT ALL!");
        }
    }

    @Override
    protected int chooseMove(List<Move> bk, MoveScheduler.Situation s, long t) {
        long now = tickCount;
        if (staggerUntil > now || now < nextActAt) return -1;
        List<Move> sub = new ArrayList<>(bk.size());
        for (Move m : bk) if (SpearerMath.openingPhase(m.id()) <= phaseIdx()) sub.add(m);
        if (sub.isEmpty()) return -1;
        if (brain.kiting()) {                                                                       // kept at range: she answers with a gap-closer or the chain
            List<Move> far = new ArrayList<>();
            for (Move m : sub) if (CLOSERS.contains(m.id()) && moveEligible(m, s)) far.add(m);
            if (!far.isEmpty()) {
                int ci = super.chooseMove(far, s, t);
                if (ci >= 0) { nextActAt = now + 12; return bk.indexOf(far.get(ci)); }
            }
        }
        int i = super.chooseMove(sub, s, t);
        if (i >= 0) nextActAt = now + NamelessMath.jitter(4, 8, n -> getRandom().nextInt(n)) + (long) (10 * SpearerMath.pace(phaseIdx()));
        return i < 0 ? -1 : bk.indexOf(sub.get(i));
    }

    @Override
    protected float filterDamage(DamageSource source, float amount) {
        float a = super.filterDamage(source, amount);
        if (a <= 0f) return a;
        long now = tickCount;
        lastHurt = now;
        if (source.getEntity() instanceof net.minecraft.server.level.ServerPlayer sp0) brain.hurtBy(sp0.getUUID(), a, now);
        if (source.getEntity() instanceof Player) {
            boolean down = staggerUntil > now;
            if (down) a *= NamelessMath.RIPOSTE;
            else if (poise.hit(NamelessMath.poiseOf(a, a > getMaxHealth() * 0.004f), now, state() == STATE_CASTING)) {   // a full bar breaks her guard
                staggerUntil = now + 40;
                interruptCast();
                if (level() instanceof ServerLevel sl) NamelessFx.burst(sl, NamelessFx.FIST, position().add(0, getBbHeight() * 0.6, 0), 14, 1.0);
            }
        }
        return a;
    }

    @Override
    public boolean strike(LivingEntity victim, float baseDamage, boolean magic) {
        if (victim == null || !victim.isAlive() || isFamily(victim)) return false;
        DamageSource src = magic ? damageSources().indirectMagic(this, this) : damageSources().mobAttack(this);
        float dealt = bossDamage(victim, baseDamage) * SpearerMath.damageFactor(phaseIdx());
        if (victim instanceof Player) {
            double share = NamelessConfig.maxHitPercent();
            if (src.scalesWithDifficulty() && level().getDifficulty() == Difficulty.HARD) share /= 1.5;
            dealt = NamelessMath.capHit(dealt, victim.getMaxHealth(), share);
        }
        return victim.hurt(src, dealt);
    }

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

    boolean dash(Vec3 dest) { return dest != null && blinkTo(dest); }

    void shove(LivingEntity f, Vec3 from, double power) {
        Vec3 away = f.position().subtract(from).multiply(1, 0, 1);
        if (away.lengthSqr() > 1e-4) f.knockback(power, -away.x, -away.z);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("es_phase", phaseIdx());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("es_phase")) entityData.set(PHASE_IDX, Math.max(0, Math.min(SpearerMath.PHASES - 1, tag.getInt("es_phase"))));
    }

    public List<Move> moveListForTest() { return moves(); }

    @Override
    public void die(net.minecraft.world.damagesource.DamageSource source) {
        super.die(source);
        if (!dead) return;
        FloorLoot.pay(this, source, new net.minecraft.world.item.ItemStack(com.newuniverse.nusmp.item.NUItems.ELDERS_SPEAR.get()), "The Elder's spear clatters down beside you.");
    }
}
