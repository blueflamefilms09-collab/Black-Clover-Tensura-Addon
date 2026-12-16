package com.newuniverse.nusmp.souls;

import com.mojang.logging.LogUtils;
import com.newuniverse.nusmp.labyrinth.mega.poise.PoiseSystem;
import com.newuniverse.nusmp.souls.SoulsBrain.Act;
import com.newuniverse.nusmp.souls.SoulsBrain.Kind;
import com.newuniverse.nusmp.souls.SoulsBrain.Order;
import com.newuniverse.nusmp.souls.SoulsBrain.View;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.DoubleConsumer;
import java.util.function.DoubleSupplier;
import java.util.function.IntSupplier;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * The body of the brain for an ordinary humanoid NPC (a ZogratisBoss uses {@link SoulsBossMind} instead). Wiring, all on the server:
 * <pre>
 *   registerGoals():             goalSelector.addGoal(1, fighter.lock());  with NO melee, ranged or cast goal next to it. Keep the target goals.
 *   customServerAiStep():        fighter.tick();
 *   hurt(source, amount):        amount = fighter.soften(source, amount); if (amount &lt;= 0) return false;
 *   die(source):                 fighter.carry().handBack(); before super.die
 *   add/readAdditionalSaveData:  fighter.carry().save / load
 * </pre>
 * registerGoals() runs inside the Mob constructor, before your own fields exist: create the fighter there, not in a field initialiser.
 */
public final class SoulsFighter {
    private static final Map<Level, AttackTokens> TOKENS = new WeakHashMap<>();
    /** The target is followed during the tell, except for these last ticks. That is what makes a side step work. */
    private static final int AIM_LOCK = 4;
    private static final double RANGED_FROM = 3.5;

    private final Mob mob;
    private final NpcWeaponCarry carry;
    private final SoulsBrain brain;
    private final Map<String, SoulsAction> actions = new HashMap<>();
    private final double speed;
    private IntSupplier phase = () -> 0;
    private DoubleSupplier mana = () -> 1e9;
    private DoubleConsumer spend = x -> {};

    private LivingEntity last, victim;
    private double lastDist, healthBefore;
    private int foes = 1, room = 4;
    private SoulsMove move;
    private long strikeAt, checkAt = -1, dodgeUntil = -1, guardUntil = -1;
    private Order order;

    /** @param moves every move with what it does; {@code speed}: the navigation speed factor while fighting, 1.0 to 1.3 */
    public SoulsFighter(Mob mob, NpcWeaponCarry carry, SoulsProfile profile, Map<SoulsMove, SoulsAction> moves, double speed) {
        this.mob = mob;
        this.carry = carry;
        this.speed = speed;
        moves.forEach((m, a) -> actions.put(m.id(), a));
        this.brain = new SoulsBrain(List.copyOf(moves.keySet()), profile, mob.getRandom().nextLong());
    }
    public SoulsFighter phase(IntSupplier p) { phase = p; return this; }
    /** The mob's own pool. Tensura skills pay for themselves: give those moves mana 0. */
    public SoulsFighter mana(DoubleSupplier has, DoubleConsumer pay) { mana = has; spend = pay; return this; }
    public NpcWeaponCarry carry() { return carry; }
    public SoulsBrain brain() { return brain; }
    /** For a debug name tag: what it does and why. */
    public String thought() { return order == null ? "-" : order.kind() + (order.move() == null ? "" : " " + order.move().id()) + ": " + order.why(); }

    /** Keeps wandering and looking goals away while there is somebody to fight. */
    public Goal lock() {
        Goal g = new Goal() {
            @Override public boolean canUse() { return alive(mob.getTarget()); }
            @Override public void stop() { mob.getNavigation().stop(); }
        };
        g.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK, Goal.Flag.JUMP));
        return g;
    }

    public void tick() {
        if (mob.level().isClientSide || !mob.isAlive()) return;
        carry.tick();
        long now = mob.level().getGameTime();
        LivingEntity t = alive(mob.getTarget()) ? mob.getTarget() : null;
        if (t != null && t != last) { brain.newTarget(); lastDist = gap(t); foes = 1; }
        last = t;
        AttackTokens tokens = TOKENS.computeIfAbsent(mob.level(), l -> new AttackTokens());
        boolean stunned = PoiseSystem.staggered(mob, now);
        if (move != null && (t == null || stunned || !alive(victim))) { move = null; brain.interrupted(now); tokens.release(mob.getId()); }
        if (move != null) perform(now);
        if (checkAt >= 0 && now >= checkAt) { checkAt = -1; if (victim != null && victim.getHealth() < healthBefore) brain.landed(now); }

        if (t == null) {
            order = brain.think(new View(now, false, 99, 0, false, false, Act.NONE, 0, 1, 0, stunned, carry.armed(), 0, 4, 0, false));
            if (order.kind() == Kind.STOW) carry.stow();
            return;
        }
        double d = gap(t);
        int id = mob.getId();
        if ((now + id) % 5 == 0) room = SoulsSenses.room(mob, mob.position().subtract(t.position()));
        if ((now + id) % 20 == 0) foes = Math.max(1, mob.level().getNearbyPlayers(TargetingConditions.forCombat().range(10), mob, mob.getBoundingBox().inflate(10)).size());
        order = brain.think(new View(now, true, d, lastDist - d, mob.getSensing().hasLineOfSight(t), SoulsSenses.faces(t, mob), SoulsSenses.act(t), t.getHealth() / Math.max(1, t.getMaxHealth()),
                mob.getHealth() / Math.max(1, mob.getMaxHealth()), mana.getAsDouble(), stunned, carry.armed(), phase.getAsInt(), room, foes,
                tokens.free(t.getId(), id, false, now) || tokens.free(t.getId(), id, true, now)));
        lastDist = d;
        if (!stunned) obey(t, now, tokens);
    }

    private void obey(LivingEntity t, long now, AttackTokens tokens) {
        if (move == null || now < strikeAt - AIM_LOCK) { mob.getLookControl().setLookAt(t, 40, 40); if (move != null || order.kind() != Kind.APPROACH) face(t); }
        double mid = (order.lo() + order.hi()) / 2;
        switch (order.kind()) {
            case DRAW -> carry.draw();
            case STOW -> carry.stow();
            case APPROACH -> { if (mob.getNavigation().isDone() || now % 8 == 0) mob.getNavigation().moveTo(t, speed); }
            case STRAFE -> { mob.getNavigation().stop(); mob.getMoveControl().strafe(Math.abs(lastDist - mid) < .7 ? 0 : lastDist > mid ? .35F : room > 1 ? -.35F : 0, .5F * order.side()); }
            case BACK_OFF -> { mob.getNavigation().stop(); mob.getMoveControl().strafe(lastDist > order.hi() || room <= 1 ? 0 : -.6F, (room > 1 ? .2F : .6F) * order.side()); }
            case DODGE -> dodge(t, order.side(), now);
            case GUARD -> { guardUntil = now + 12; mob.getNavigation().stop(); }
            case MOVE -> start(t, now, tokens);
            case WAIT -> mob.getNavigation().stop();
        }
    }

    private void start(LivingEntity t, long now, AttackTokens tokens) {
        SoulsMove m = order.move();
        if (m.attack() && !tokens.take(t.getId(), mob.getId(), m.minRange() > RANGED_FROM, now, order.windUp() + m.active() + m.recovery() + 10)) { brain.failed(m, now, 15); return; }
        boolean ok = false;
        try { ok = actions.get(m.id()).begin(mob, t, order.windUp()); }
        catch (RuntimeException e) { LogUtils.getLogger().warn("[anime_multiverse] {} could not start {}", mob.getName().getString(), m.id(), e); }
        if (!ok) { brain.failed(m, now, 100); tokens.release(mob.getId()); return; }
        spend.accept(m.mana());
        move = m;
        victim = t;
        strikeAt = now + order.windUp();
        mob.getNavigation().stop();
    }

    private void perform(long now) {
        if (move.has(SoulsMove.Tag.GAP_CLOSE) && now == strikeAt - AIM_LOCK && mob.onGround()) {
            Vec3 d = victim.position().subtract(mob.position()).multiply(1, 0, 1);
            double far = d.length() - 2;
            if (far > .5 && SoulsSenses.room(mob, d) >= Math.min(4, (int) far)) mob.setDeltaMovement(d.normalize().scale(Math.min(1.5, far * .3)).add(0, .12, 0));
        }
        if (now < strikeAt) return;
        healthBefore = victim.getHealth();
        checkAt = now + move.active();
        try { actions.get(move.id()).strike(mob, victim); }
        catch (RuntimeException e) { LogUtils.getLogger().warn("[anime_multiverse] {} failed in {}", mob.getName().getString(), move.id(), e); }
        move = null;
    }

    private void dodge(LivingEntity t, int side, long now) {
        mob.getNavigation().stop();
        Vec3 to = t.position().subtract(mob.position()).multiply(1, 0, 1).normalize();
        Vec3 dir = side == 0 ? to.scale(-1) : new Vec3(-to.z * side, 0, to.x * side);
        if (SoulsSenses.room(mob, dir) < 2) dir = dir.scale(-1);
        if (SoulsSenses.room(mob, dir) < 2) { guardUntil = now + 12; return; }                  // no space: guard instead
        mob.setDeltaMovement(dir.scale(.75).add(0, .18, 0));
        mob.hasImpulse = true;
        dodgeUntil = now + 7;
    }

    /** Put every hit through this: nothing during a dodge, a third from the front during a guard. The void, /kill and the environment always count. */
    public float soften(DamageSource s, float amount) {
        long now = mob.level().getGameTime();
        if (s.is(DamageTypeTags.BYPASSES_INVULNERABILITY) || s.getEntity() == null) return amount;
        if (now < dodgeUntil) return 0;
        return now < guardUntil && s.getEntity() instanceof LivingEntity e && SoulsSenses.faces(mob, e) ? amount * .33F : amount;
    }

    /** Distance from skin to skin, so a big fighter's ranges mean the same as a small one's. */
    private double gap(LivingEntity t) { return Math.max(0, mob.distanceTo(t) - (mob.getBbWidth() + t.getBbWidth()) / 2); }
    private void face(LivingEntity t) {
        float yaw = (float) (Math.toDegrees(Math.atan2(t.getZ() - mob.getZ(), t.getX() - mob.getX())) - 90);
        mob.setYRot(Mth.approachDegrees(mob.getYRot(), yaw, 18));
        mob.yBodyRot = mob.getYRot();
    }
    private static boolean alive(LivingEntity e) { return e != null && e.isAlive() && !e.isRemoved(); }
}
