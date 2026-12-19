package com.newuniverse.nusmp.arc.nameless;

import com.newuniverse.nusmp.arc.ArcBoss;
import com.newuniverse.nusmp.arc.ArcCharacter;
import com.newuniverse.nusmp.arc.ArcSaga;
import com.newuniverse.nusmp.entity.zogratis.Move;
import com.newuniverse.nusmp.entity.zogratis.MoveScheduler;
import com.newuniverse.nusmp.entity.zogratis.PowerCurve;
import com.newuniverse.nusmp.entity.zogratis.ZogratisBoss;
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
 * Why: one floor elite of the Floating Island (see {@link EliteMath}): the same arc-boss framework and Souls rules as the three floor bosses (telegraph, lock for the last 8 ticks, capped hits, poise
 * stagger with a riposte window, threat-table targeting, a gap-closer when kited), with exactly two moves. The six elites are the small subclasses of {@link FloorElites}. Worst case: 1 foe query a
 * move, 1 dash, no spawns, no block changed.
 */
public abstract class FloorElite extends ArcBoss {
    static final int FREEZE = 8;

    private List<Move> book;
    final NamelessMath.Poise poise = new NamelessMath.Poise(70f);
    final FloorBrain brain = new FloorBrain();
    private long staggerUntil, nextActAt;
    Vec3 aimLock;

    protected FloorElite(EntityType<? extends FloorElite> type, Level level) {
        super(type, level);
        this.xpReward = 1500;
    }

    abstract EliteMath.Spec spec();

    static ArcCharacter character(EliteMath.Spec s) {
        return ArcCharacter.boss(s.id(), s.name()).title(s.title()).source("Reincarnated as a Sword").saga(ArcSaga.ALLIES).tier(s.tier())
                .colors(s.rgb(), s.accent()).stats(s.health(), (int) s.attack(), s.speed(), (int) s.armor())
                .lines("The dead do not forgive.", "Not... yet...", "Rest... at last...").build();
    }

    static AttributeSupplier.Builder attributes(EliteMath.Spec s) {
        return ZogratisBoss.bossAttributes(s.health(), (int) s.attack(), s.speed(), (int) s.armor(), 5.0);
    }

    @Override public ArcCharacter character() { return FloorElites.character(spec().id()); }

    @Override
    protected List<Move> moves() {
        if (book == null) book = EliteMoves.build(spec());
        return book;
    }

    boolean enraged() { return EliteMath.enraged(getHealth() / Math.max(1f, getMaxHealth())); }

    @Override protected int openingPower() { return PowerCurve.FULL; }

    @Override protected int gatesForm() { return FORM_BASE; }

    @Override protected boolean refillOnGates() { return false; }

    @Override protected double preferredRange(double suggested) { return Math.min(suggested, 4.0); }

    @Override protected float damageScale() { return (float) (NamelessConfig.damageMultiplier() / Math.max(0.1, tuning().damageMultiplier())); }

    public float base() { return (float) getAttributeValue(Attributes.ATTACK_DAMAGE); }

    @Override
    protected void bossTick() {
        super.bossTick();
        if (level().isClientSide || !(level() instanceof ServerLevel sl) || isDeadOrDying() || !fightActive()) return;
        long now = tickCount;
        poise.tick(now);
        if (now % 20 == 0) brain.think(this, sl, now, foes(20.0));
    }

    @Override
    protected int chooseMove(List<Move> bk, MoveScheduler.Situation s, long t) {
        long now = tickCount;
        if (staggerUntil > now || now < nextActAt) return -1;
        if (brain.kiting()) {                                                                        // kept at range: the lane or the pounce closes the gap
            List<Move> far = new ArrayList<>();
            for (Move m : bk) if (isCloser(m.id()) && moveEligible(m, s)) far.add(m);
            if (!far.isEmpty()) {
                int ci = super.chooseMove(far, s, t);
                if (ci >= 0) { nextActAt = now + 12; return bk.indexOf(far.get(ci)); }
            }
        }
        int i = super.chooseMove(bk, s, t);
        if (i >= 0) nextActAt = now + NamelessMath.jitter(4, 8, n -> getRandom().nextInt(n)) + (long) (10 * EliteMath.pace(enraged()));
        return i;
    }

    private boolean isCloser(String id) {
        EliteMath.Spec sp = spec();
        for (EliteMath.Attack a : List.of(sp.first(), sp.second())) {
            if (a.id().equals(id)) return a.kind() == EliteMath.Kind.LANE || a.kind() == EliteMath.Kind.POUNCE;
        }
        return false;
    }

    @Override
    protected float filterDamage(DamageSource source, float amount) {
        float a = super.filterDamage(source, amount);
        if (a <= 0f) return a;
        long now = tickCount;
        if (source.getEntity() instanceof net.minecraft.server.level.ServerPlayer sp0) brain.hurtBy(sp0.getUUID(), a, now);
        if (source.getEntity() instanceof Player) {
            if (staggerUntil > now) a *= NamelessMath.RIPOSTE;
            else if (poise.hit(NamelessMath.poiseOf(a, a > getMaxHealth() * 0.004f), now, state() == STATE_CASTING)) {
                staggerUntil = now + 36;
                interruptCast();
                if (level() instanceof ServerLevel sl) NamelessFx.burst(sl, NamelessFx.FIST, position().add(0, getBbHeight() * 0.6, 0), 12, 1.0);
            }
        }
        return a;
    }

    @Override
    public boolean strike(LivingEntity victim, float baseDamage, boolean magic) {
        if (victim == null || !victim.isAlive() || isFamily(victim)) return false;
        DamageSource src = magic ? damageSources().indirectMagic(this, this) : damageSources().mobAttack(this);
        float dealt = bossDamage(victim, baseDamage) * EliteMath.damageFactor(enraged());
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

    public List<Move> moveListForTest() { return moves(); }
}
