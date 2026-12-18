package com.newuniverse.nusmp.arc.nameless;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;

import java.util.UUID;

/**
 * Why: the shared Souls-style "brain" of the island's floor bosses (the Ogre Zombie, the Elder Spearer, the Legendary Skeleton), the same ideas Nameless has: a THREAT TABLE that decides whom the boss
 * fights (the one who hurt it most, recently; now and then the weakest in reach), and a HABIT watcher that notices a player who keeps far away (kiting) so the boss answers with a gap-closer or a ranged
 * move instead of chasing forever. Pure bookkeeping on top of {@link NamelessMath.Threat} and {@link NamelessMath.Habit}: at most 8 tracked players per boss, one cheap pass a second, no world scan except one
 * foe query when it looks for the weakest. Server only; the boss owns one instance and drops it with itself.
 */
final class FloorBrain {
    final NamelessMath.Habit habit = new NamelessMath.Habit();
    final NamelessMath.Threat threat = new NamelessMath.Threat();
    private long lastTarget;

    void hurtBy(UUID id, float amount, long now) { threat.add(id, Math.max(0.0, amount), now); }

    boolean kiting() { return habit.kiting(); }

    void reset() {
        habit.reset();
        lastTarget = 0L;
    }

    /** Once a second: update the habit and choose the target (not more often than every 3 s, so it never flip-flops). */
    void think(Mob boss, ServerLevel sl, long now, java.util.List<LivingEntity> nearFoes) {
        LivingEntity t = boss.getTarget();
        if (t != null && t.isAlive()) habit.observe(boss.distanceTo(t), boss.hasLineOfSight(t)); else habit.reset();
        UUID top = threat.top(id -> {
            ServerPlayer p = sl.getServer().getPlayerList().getPlayer(id);
            return p != null && p.isAlive() && p.level() == sl && !p.isCreative() && !p.isSpectator() && p.distanceToSqr(boss) < 48.0 * 48.0;
        }, now);
        LivingEntity pick = top == null ? null : sl.getServer().getPlayerList().getPlayer(top);
        if (pick != null && boss.getRandom().nextFloat() < 0.25f) {                          // now and then it turns on the wounded one in reach instead
            LivingEntity weak = null;
            for (LivingEntity f : nearFoes) if (weak == null || f.getHealth() / f.getMaxHealth() < weak.getHealth() / weak.getMaxHealth()) weak = f;
            if (weak != null && weak.getHealth() / weak.getMaxHealth() < 0.5f) pick = weak;
        }
        if (pick != null && pick != t && now - lastTarget >= 60) {
            boss.setTarget(pick);
            lastTarget = now;
        }
    }
}
