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
 * Why: floor 2 of the Floating Island, the Ogre Zombie (floating-island pack: a huge horned undead with soldiers, zombie rats and dogs): the third real boss of the island, on the arc boss
 * framework. Slow and heavy: Horn Gore, Charge, Stomp, Swipe, a weakening Roar, a Rubble fall on marks, and a Call that raises up to 3 zombie soldiers (4 when enraged, 4 standing at most, removed when
 * he falls or leaves). At 50% health his horn cracks and he is ENRAGED: +30% damage, faster, and the rubble starts. His poise is high (140) but breaks like Nameless's: a 2 s stagger with +50% damage.
 * Every move telegraphs a lane, cone or ring and fixes it for the last 8 ticks; a hit on a player is capped by the Brutal Souls setting. Worst case: 4 soldiers, 6 timed foe queries per move, no block changed.
 */
public class OgreZombie extends ArcBoss {
    public static final String ID = "ogre_zombie";

    public static final ArcCharacter CHARACTER = ArcCharacter.boss(ID, "Ogre Zombie").title("the Horned Brute").source("Reincarnated as a Sword").saga(ArcSaga.ALLIES).tier(3)
            .colors(0x6A8A3A, 0x3A4A2A).stats(9500, 30, 0.26, 12)
            .lines("GRRAAH! Fresh meat for the horn!", "My horn... cracks! RAAAGH!", "Mmmh... sleep... at last...")
            .build();

    static final int FREEZE = 8;
    private static final EntityDataAccessor<Integer> PHASE_IDX = SynchedEntityData.defineId(OgreZombie.class, EntityDataSerializers.INT);

    private List<Move> book;
    final NamelessMath.Poise poise = new NamelessMath.Poise(140f);
    final FloorBrain brain = new FloorBrain();
    private static final java.util.Set<String> CLOSERS = java.util.Set.of(OgreMath.CHARGE, OgreMath.ROAR, OgreMath.RUBBLE, OgreMath.SLAM);
    private long staggerUntil, nextActAt;
    private final List<java.util.UUID> soldiers = new ArrayList<>();
    Vec3 aimLock;

    public OgreZombie(EntityType<? extends OgreZombie> type, Level level) {
        super(type, level);
        this.xpReward = 3000;
    }

    public static AttributeSupplier.Builder attributes() {
        return ZogratisBoss.bossAttributes(CHARACTER.health(), CHARACTER.attack(), CHARACTER.speed(), CHARACTER.armor(), 6.0);
    }

    @Override public ArcCharacter character() { return CHARACTER; }

    @Override
    protected List<Move> moves() {
        if (book == null) book = OgreMoves.build();
        return book;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        super.defineSynchedData(b);
        b.define(PHASE_IDX, 0);
    }

    public int phaseIdx() { return Math.max(0, Math.min(OgreMath.PHASES - 1, entityData.get(PHASE_IDX))); }

    @Override protected int openingPower() { return PowerCurve.FULL; }

    @Override protected int gatesForm() { return FORM_BASE; }

    @Override protected boolean refillOnGates() { return false; }

    @Override public String barTitle() { return bossName() + ", " + CHARACTER.title() + " - " + OgreMath.PHASE_NAMES[phaseIdx()]; }

    @Override protected double preferredRange(double suggested) { return Math.min(suggested, 4.5); }

    @Override protected float damageScale() { return (float) (NamelessConfig.damageMultiplier() / Math.max(0.1, tuning().damageMultiplier())); }

    public float base() { return (float) getAttributeValue(Attributes.ATTACK_DAMAGE); }

    @Override
    protected void bossTick() {
        super.bossTick();
        if (level().isClientSide || !(level() instanceof ServerLevel sl) || isDeadOrDying() || !fightActive()) return;
        long now = tickCount;
        int want = OgreMath.phaseOf(getHealth() / Math.max(1f, getMaxHealth()), phaseIdx());
        if (want > phaseIdx()) enterPhase(sl, want);
        poise.tick(now);
        if (now % 20 == 0) brain.think(this, sl, now, foes(20.0));
        if (now % 40 == 0) pruneSoldiers(sl);
    }

    private void enterPhase(ServerLevel sl, int to) {
        entityData.set(PHASE_IDX, to);
        interruptCast();
        getNavigation().stop();
        Vec3 mid = position().add(0, getBbHeight() * 0.6, 0);
        staggerUntil = tickCount + 30;
        NamelessFx.burst(sl, NamelessFx.HELL, mid, 26, 1.6);
        sl.playSound(null, blockPosition(), net.minecraft.sounds.SoundEvents.RAVAGER_ROAR, net.minecraft.sounds.SoundSource.HOSTILE, 1.8f, 0.6f);
        say("RAAAGH! My horn... I will crush you all!");
    }

    // ================================================================ the soldiers (at most OgreMath.SOLDIER_CAP standing)
    private void pruneSoldiers(ServerLevel sl) {
        soldiers.removeIf(id -> { var e = sl.getEntity(id); return e == null || !e.isAlive(); });
    }

    /** Raises up to the allowed number of zombie soldiers round him; returns how many were made. */
    int callSoldiers() {
        if (!(level() instanceof ServerLevel sl)) return 0;
        pruneSoldiers(sl);
        int n = OgreMath.callCount(soldiers.size(), phaseIdx());
        int made = 0;
        for (int i = 0; i < n; i++) {
            net.minecraft.world.entity.monster.Zombie z = EntityType.ZOMBIE.create(sl);
            if (z == null) continue;
            double a = i * Math.PI * 2 / Math.max(1, n) + getRandom().nextDouble();
            Vec3 at = position().add(Math.cos(a) * 3.5, 0, Math.sin(a) * 3.5);
            Vec3 g = ZogratisBoss.groundOrNull(sl, at);
            if (g == null) continue;
            z.moveTo(g.x, g.y, g.z, getYRot(), 0f);
            z.setPersistenceRequired();
            z.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.FIRE_RESISTANCE, 20 * 600, 0, true, false));
            if (getTarget() != null) z.setTarget(getTarget());
            if (sl.addFreshEntity(z)) { soldiers.add(z.getUUID()); made++; }
        }
        if (made > 0) NamelessFx.burst(sl, NamelessFx.UNDEAD, position().add(0, 0.5, 0), 14, 2.0);
        return made;
    }

    /** Removes his soldiers (he fell, left, or the fight was abandoned). */
    private void dismissSoldiers() {
        if (level() instanceof ServerLevel sl) for (java.util.UUID id : soldiers) { var e = sl.getEntity(id); if (e != null) e.discard(); }
        soldiers.clear();
    }

    @Override
    public void remove(net.minecraft.world.entity.Entity.RemovalReason reason) {
        dismissSoldiers();
        super.remove(reason);
    }

    @Override
    protected int chooseMove(List<Move> bk, MoveScheduler.Situation s, long t) {
        long now = tickCount;
        if (staggerUntil > now || now < nextActAt) return -1;
        List<Move> sub = new ArrayList<>(bk.size());
        for (Move m : bk) if (OgreMath.openingPhase(m.id()) <= phaseIdx()) sub.add(m);
        if (sub.isEmpty()) return -1;
        if (brain.kiting()) {                                                                       // kept at range: he answers with a charge, a slam or the rubble
            List<Move> far = new ArrayList<>();
            for (Move m : sub) if (CLOSERS.contains(m.id()) && moveEligible(m, s)) far.add(m);
            if (!far.isEmpty()) {
                int ci = super.chooseMove(far, s, t);
                if (ci >= 0) { nextActAt = now + 12; return bk.indexOf(far.get(ci)); }
            }
        }
        int i = super.chooseMove(sub, s, t);
        if (i >= 0) nextActAt = now + NamelessMath.jitter(4, 8, n -> getRandom().nextInt(n)) + (long) (10 * OgreMath.pace(phaseIdx()));
        return i < 0 ? -1 : bk.indexOf(sub.get(i));
    }

    @Override
    protected float filterDamage(DamageSource source, float amount) {
        float a = super.filterDamage(source, amount);
        if (a <= 0f) return a;
        long now = tickCount;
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
        float dealt = bossDamage(victim, baseDamage) * OgreMath.damageFactor(phaseIdx());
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
        if (tag.contains("es_phase")) entityData.set(PHASE_IDX, Math.max(0, Math.min(OgreMath.PHASES - 1, tag.getInt("es_phase"))));
    }

    public List<Move> moveListForTest() { return moves(); }

    public int soldiersForTest() { return soldiers.size(); }

    public void clearSoldiersForTest() { dismissSoldiers(); }
}
