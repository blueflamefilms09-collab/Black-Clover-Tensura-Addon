package com.newuniverse.nusmp.book;

import com.newuniverse.nusmp.balance.BalanceLaw;
import com.newuniverse.nusmp.entity.zogratis.DanteMoves;
import com.newuniverse.nusmp.vfx.SpellArts;
import com.newuniverse.nusmp.vfx.VfxShape;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;

/** What Blood Magic does with {@link MagicWorkConfig#BLOOD} on, as the Witch Queen uses it: a foe's body steered for moments, a net of blood that stands, the cocoon laid round a friend. */
public final class BloodWork {
    private BloodWork() {}

    /** On the caster: until when a puppet of theirs dances (one at a time; the puppet's own blows are hits of the same page). */
    private static final String PUPPET = "nusmp_blood_puppet";

    static boolean on() { return MagicWorkConfig.on(MagicWorkConfig.BLOOD); }

    // ---------------------------------------------------------------- Puppet Bloodflow
    /**
     * The body walks where the caster looks and strikes the nearest other foe with a fixed blow, never with its own weapon or spells. It is free at once in water, with Anti-Magic, behind cover,
     * too far away or when the caster falls.
     */
    static void puppet(ServerPlayer p, LivingEntity t, int ticks, Consumer<LivingEntity> strike) {
        long now = p.level().getGameTime();
        if (ticks <= 0 || now < p.getPersistentData().getLong(PUPPET)) return;
        p.getPersistentData().putLong(PUPPET, now + ticks);
        ServerLevel sl = p.serverLevel();
        boolean[] free = {false};
        SpellRuntime.zone(sl, ticks, 1, age -> {
            if (free[0]) return;
            if (!t.isAlive() || t.level() != sl || !p.isAlive() || SpellRuntime.gone(p, sl)
                    || MagicWorkRules.free(t.isInWater(), t instanceof Player q && DanteMoves.antiMagicHeld(q), Math.sqrt(t.distanceToSqr(p)), t.hasLineOfSight(p))) {
                free[0] = true;
                p.getPersistentData().remove(PUPPET);
                var slow = t.getEffect(MobEffects.MOVEMENT_SLOWDOWN);
                if (slow != null && slow.getAmplifier() == 9) t.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);      // the page's own hold
                return;
            }
            Vec3 way = GrimoireBook.spot(p, 12).subtract(t.position()).multiply(1, 0, 1);
            if (way.lengthSqr() > 0.5) {
                Vec3 v = way.normalize().scale(MagicWorkRules.PUPPET_STEP);
                t.setDeltaMovement(v.x, t.getDeltaMovement().y, v.z);
                t.hurtMarked = true;
            }
            if (age % MagicWorkRules.PUPPET_BEAT != MagicWorkRules.PUPPET_BEAT / 2) return;
            LivingEntity near = null;
            for (LivingEntity o : GrimoireBook.around(p, t.position(), MagicWorkRules.PUPPET_REACH)) if (o != t && (near == null || o.distanceToSqr(t) < near.distanceToSqr(t))) near = o;
            if (t instanceof Mob m) m.setTarget(near);                        // null: it does not turn on its master
            if (near == null) return;
            t.swing(InteractionHand.MAIN_HAND, true);
            strike.accept(near);
        });
    }

    // ---------------------------------------------------------------- Scaffold of Fresh Blood
    /** The blood stays on the ground as long as it is drawn: whoever stands or steps in it is held once. Wet blood cannot harden: nobody in water is held. */
    static void net(ServerPlayer p, Vec3 c, double r) {
        ServerLevel sl = p.serverLevel();
        Set<UUID> held = new HashSet<>();
        SpellRuntime.zone(sl, MagicWorkRules.NET_TICKS, 10, age -> {
            if (SpellRuntime.gone(p, sl) || held.size() >= MagicWorkRules.NET_FOES) return;
            for (LivingEntity t : GrimoireBook.around(p, c, r)) {
                if (held.size() >= MagicWorkRules.NET_FOES) return;
                if (!t.isInWater() && held.add(t.getUUID())) WikiSpells.root(t, MagicWorkRules.NET_HOLD);
            }
        });
    }

    // ---------------------------------------------------------------- Curse-Breaking Blood Cocoon
    /** Looking at a friend within reach: the cocoon closes round them instead of the caster. */
    public static BookPage.Cast cocoon(BookPage.Cast self) {
        return (b, i, p, mode) -> {
            LivingEntity f = on() ? GrimoireBook.target(p, MagicWorkRules.COCOON_REACH) : null;
            if (f == null || !f.isAlliedTo(p)) return self.cast(b, i, p, mode);
            if (!mend(f, MagicWorkRules.COCOON_HEAL)) { GrimoireBook.fail(p, "Nothing to mend."); return false; }
            if (SpellArts.now() != null) SpellArts.now().round(f.getId(), f.getX(), f.getY(), f.getZ());                  // its drawing stands round the friend
            b.castCircle(p, 1f);
            b.vfx(p, VfxShape.WATER_SPLASH, f.position(), f.position().add(0, 1, 0), 30, 1.4f);
            return true;
        };
    }

    static boolean mend(LivingEntity f, float share) {
        var bad = new ArrayList<MobEffectInstance>();
        for (MobEffectInstance e : f.getActiveEffects()) if (e.getEffect().value().getCategory() == MobEffectCategory.HARMFUL) bad.add(e);
        if (bad.isEmpty() && f.getHealth() >= f.getMaxHealth()) return false;
        BalanceLaw.heal(f, f.getMaxHealth() * share);
        bad.forEach(e -> f.removeEffect(e.getEffect()));
        return true;
    }

    // ---------------------------------------------------------------- called by MagicWork
    static void hit(GrimoireBook b, io.github.manasmods.manascore.skill.api.ManasSkillInstance i, ServerPlayer p, LivingEntity t, String page, int mode) {
        if (!page.equals("puppet_bloodflow")) return;
        var hold = t.getEffect(MobEffects.MOVEMENT_SLOWDOWN);                 // the page has just laid its hold: as long as the law of control allows
        if (hold != null && hold.getAmplifier() == 9) puppet(p, t, Math.min(hold.getDuration(), MagicWorkRules.PUPPET_MAX), near -> b.hurt(i, p, near, mode, MagicWorkRules.PUPPET_BLOW));
    }

    static void cast(GrimoireBook b, io.github.manasmods.manascore.skill.api.ManasSkillInstance i, ServerPlayer p, String page) {
        if (page.equals("scaffold_of_fresh_blood") && BalanceLaw.beginControl(p)) net(p, GrimoireBook.aim(p, 24), 4 * GrimoireBook.size(i, p));      // the place and size of the page's burst
    }
}
