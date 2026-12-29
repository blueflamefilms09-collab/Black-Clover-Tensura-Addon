package com.newuniverse.nusmp.exam;

import com.newuniverse.nusmp.avatar.TensuraBridge;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** One player against one rival in a ring of their own. Ends when one of them is at 1 health, or by the clock. Whatever the player lost in it comes back. */
final class ExamDuel {
    static final int WAIT = 60;
    /** Everybody's duels, by the player and by the rival's entity id: the damage guard asks here. */
    static final Map<UUID, ExamDuel> OF = new HashMap<>();

    final UUID player;
    final ExamRivalEntity rival;
    final ExamRules.Rival who;
    /** The last question: the player only has to stay on their feet for a minute. */
    final boolean last;
    private final ServerLevel level;
    private final Vec3 middle;
    private final float health;
    private final double mana;
    private final Set<Holder<MobEffect>> effects = new HashSet<>();
    private final Map<net.minecraft.world.item.ItemStack, Integer> wear = new IdentityHashMap<>();
    /** Tools that broke in the duel: whole again a tick later. */
    final java.util.List<net.minecraft.world.item.ItemStack> broken = new ArrayList<>();
    private int age;
    /** The stacks have to be noted (again): a player who logs in has new ones. */
    private boolean fresh = true;
    /** Null while it runs. */
    Boolean won;
    double rivalLeft = 1;

    ExamDuel(ServerLevel level, ServerPlayer p, ExamRules.Rival who, double power, boolean last, Vec3 middle) {
        this.level = level;
        this.player = p.getUUID();
        this.who = who;
        this.last = last;
        this.middle = middle;
        health = p.getHealth();
        mana = TensuraBridge.magicule(p);
        p.getActiveEffects().forEach(e -> effects.add(e.getEffect()));
        rival = ExamRivalEntity.rival(level, who, p, power);
        rival.setNoAi(true);
        rival.moveTo(middle.x, middle.y, middle.z - 7, 0f, 0f);
        rival.setYHeadRot(0f);
        level.addFreshEntity(rival);
        p.setHealth(p.getMaxHealth());
        p.clearFire();
        OF.put(player, this);
        OF.put(rival.getUUID(), this);
    }

    static ExamDuel of(UUID id) { return OF.get(id); }

    boolean fighting() { return won == null && age >= WAIT; }

    int secondsLeft() { return Math.max(0, (WAIT + 20 * (last ? ExamRules.LAST_SECONDS : ExamRules.Test.DUEL.seconds) - age) / 20); }

    /** Seconds until it begins, 0 when it runs. */
    int countdown() { return Math.max(0, (WAIT - age + 19) / 20); }

    /** {@code p}: null while the player is away; then the rival waits too and the clock stands. */
    void tick(ServerPlayer p) {
        if (won != null) return;
        boolean there = p != null && p.level() == level;
        rival.setNoAi(!there || age < WAIT);
        if (!there) { fresh = true; return; }
        age++;
        tools(p);
        keep(p);
        keep(rival);
        if (rival.isRemoved()) { end(p, true); return; }
        if (!fighting()) return;
        if (p.getHealth() <= 1.01f) end(p, false);
        else if (rival.getHealth() <= 1.01f) end(p, true);
        else if (secondsLeft() == 0) end(p, last || ExamRules.winsOnTime(p.getHealth() / p.getMaxHealth(), rival.getHealth() / rival.getMaxHealth()));
    }

    /** Nothing wears off in a duel. */
    private void tools(ServerPlayer p) {
        if (fresh) {
            wear.clear();
            for (int i = 0; i < p.getInventory().getContainerSize(); i++) {
                var s = p.getInventory().getItem(i);
                if (s.isDamageableItem()) wear.put(s, s.getDamageValue());
            }
            fresh = false;
        }
        wear.forEach((s, was) -> { if (!s.isEmpty() && s.getDamageValue() > was) s.setDamageValue(was); });
        for (var s : broken) if (!p.getInventory().add(s)) p.drop(s, false);
        broken.clear();
    }

    /** Back over the line of the ring, or up from under the sand. */
    private void keep(net.minecraft.world.entity.LivingEntity e) {
        double dx = e.getX() - middle.x, dz = e.getZ() - middle.z, far = Math.sqrt(dx * dx + dz * dz), up = e.getY() - middle.y;
        if (far <= ExamRules.RING_RADIUS + 0.5 && up > -3 && up < 30) return;
        double f = far <= ExamRules.RING_RADIUS ? 1 : (ExamRules.RING_RADIUS - 0.5) / far;
        double y = up > -3 && up < 30 ? e.getY() : middle.y;
        if (e instanceof ServerPlayer p) ExamDirector.put(p, level, new Vec3(middle.x + dx * f, y, middle.z + dz * f), p.getYRot());
        else e.teleportTo(middle.x + dx * f, y, middle.z + dz * f);
    }

    /** {@code p} may be null (logged out for good). */
    void end(ServerPlayer p, boolean win) {
        if (won != null) return;
        won = win;
        rivalLeft = rival.isRemoved() ? 0 : Math.max(0, rival.getHealth() - 1) / Math.max(1, rival.getMaxHealth() - 1);
        close(p);
    }

    /** Takes the rival away and gives the player back what the duel took. Safe to call twice. */
    void close(ServerPlayer p) {
        if (won == null) won = false;
        rival.discard();
        if (OF.remove(player, this) | OF.remove(rival.getUUID(), this)) if (p != null && p.isAlive()) {
            tools(p);
            p.setHealth(Math.min(p.getMaxHealth(), Math.max(health, p.getHealth())));
            p.clearFire();
            for (MobEffectInstance e : new ArrayList<>(p.getActiveEffects()))
                if (e.getEffect().value().getCategory() == MobEffectCategory.HARMFUL && !effects.contains(e.getEffect())) p.removeEffect(e.getEffect());
            double lost = mana - TensuraBridge.magicule(p);
            if (lost > 0) TensuraBridge.refundMagicule(p, lost);
        }
    }
}
