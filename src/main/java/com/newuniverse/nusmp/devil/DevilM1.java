package com.newuniverse.nusmp.devil;

import com.newuniverse.nusmp.balance.BalanceLaw;
import com.newuniverse.nusmp.devil.dual.DevilMagic;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;

import java.util.ArrayList;
import java.util.List;

/**
 * Why: the game side of {@link DevilM1Rules} (docs/devil_m1.md): a double-contract host's melee blow does its devil's own thing ({@link #melee}), and the host's grimoire spells get longer, wider and carry the
 * devil's damage on top ({@link #radius}, {@link #spellExtra}, the duration hook). All on the server, all gated by the server settings customM1 / boostMagic.
 * Worst case: one blow a second per host touches at most {@link DevilM1Rules#MAX_EXTRAS} + 1 foes (one small box query); a spell costs one attachment lookup per hit and per area query; a spell's effects are
 * lengthened only while that cast runs (a thread-local set around the cast on the server thread, always cleared). No state is kept per player.
 */
public final class DevilM1 {
    private DevilM1() {}

    private static final ThreadLocal<ServerPlayer> CASTER = new ThreadLocal<>();
    private static final ThreadLocal<Boolean> BUSY = ThreadLocal.withInitial(() -> Boolean.FALSE);
    private static final int MAX_EFFECT_TICKS = 20 * 60 * 5;

    /** 0 when the player has no devil let in, or the boost is off; else the same 0..1.5 power the melee effect uses. */
    public static double power(ServerPlayer p) {
        if (p == null || !DevilConfig.enabled() || !DevilConfig.boostMagic()) return 0.0;
        DevilContract c = DevilStore.peek(p);
        if (c == null || !c.hasContract() || !com.newuniverse.nusmp.attune.AttuneGate.devil(p, c)) return 0.0;
        double v = DevilRules.effectPower(c.tier, c.assimilation, c.inUnion()) * com.newuniverse.nusmp.devil.phase2.Phase2.power(p, c) * DevilConfig.boostScale();
        return Double.isFinite(v) ? Math.max(0.0, v) : 0.0;
    }

    // ---------------------------------------------------------------- the spell side
    /** A spell's area, widened by the devil. */
    public static double radius(ServerPlayer p, double r) {
        double pw = power(p);
        return pw <= 0 ? r : r * (1.0 + DevilM1Rules.boost(pw));
    }

    /** The devil's own damage on a spell hit that did {@code dealt}: its attribute's share, never more than half the hit, and no more than 15 % of a player's health. */
    public static float spellExtra(ServerPlayer p, LivingEntity target, float dealt) {
        double pw = power(p);
        if (pw <= 0 || !(dealt > 0f)) return 0f;
        DevilContract c = DevilStore.peek(p);
        if (c == null) return 0f;
        float v = (float) Math.min(dealt * DevilM1Rules.spellShare(pw), DevilRules.effectBonus(dealt, DevilRules.effect(c.attribute), pw, DevilConfig.effectScale()) + dealt * 0.1);
        if (target instanceof Player) v = (float) Math.min(v, target.getMaxHealth() * 0.15);
        return Math.max(0f, v);
    }

    /** Called around one cast on the server thread; {@link #end} must follow in a finally. */
    public static void begin(ServerPlayer p) { CASTER.set(p); }
    public static void end() { CASTER.remove(); }

    /** The duration of what the current cast puts on a foe (or on the caster, if it helps them) is lengthened. */
    public static void onEffectAdded(MobEffectEvent.Added e) {
        ServerPlayer p = CASTER.get();
        if (p == null || BUSY.get() || e.getEntity().level().isClientSide) return;
        LivingEntity t = e.getEntity();
        MobEffectInstance inst = e.getEffectInstance();
        if (inst == null || inst.isInfiniteDuration() || inst.getDuration() <= 0) return;
        MobEffectCategory cat = inst.getEffect().value().getCategory();
        if (!((t != p && cat == MobEffectCategory.HARMFUL) || (t == p && cat == MobEffectCategory.BENEFICIAL))) return;
        double pw = power(p);
        if (pw <= 0) return;
        int d = (int) Math.min(MAX_EFFECT_TICKS, Math.round(inst.getDuration() * (1.0 + DevilM1Rules.boost(pw))));
        if (d <= inst.getDuration()) return;
        BUSY.set(Boolean.TRUE);
        try {
            t.addEffect(new MobEffectInstance(inst.getEffect(), d, inst.getAmplifier(), inst.isAmbient(), inst.isVisible(), inst.showIcon()), p);
        } finally {
            BUSY.set(Boolean.FALSE);
        }
    }

    // ---------------------------------------------------------------- the melee side
    /**
     * One blow of a host with a devil: applies the attribute's M1 around {@code target} and returns the devil-magic damage to add to the blow itself ({@code power} is the melee power DevilCombat computed).
     * Foes caught in the area take half the magic damage and the same effects; the host's pets and allies are skipped.
     */
    public static float melee(ServerPlayer p, LivingEntity target, DevilAttribute attr, double power, float blow) {
        DevilM1Rules.Plan plan = DevilM1Rules.plan(attr);
        float magic = DevilM1Rules.magicDamage(blow, plan, power, DevilConfig.effectScale());
        if (target instanceof Player) magic = (float) Math.min(magic, target.getMaxHealth() * 0.15);
        if (!DevilM1Rules.custom(attr)) return magic;
        List<LivingEntity> hit = new ArrayList<>();
        hit.add(target);
        double r = plan.radius() * (1.0 + DevilM1Rules.boost(power));
        if (plan.extras() > 0 && r > 0) {
            for (LivingEntity e : p.serverLevel().getEntitiesOfClass(LivingEntity.class, target.getBoundingBox().inflate(r),
                    x -> x != p && x != target && x.isAlive() && !x.isSpectator() && !x.isAlliedTo(p) && !(x instanceof TamableAnimal t && t.isOwnedBy(p)) && x.distanceToSqr(target) <= r * r)) {
                if (hit.size() > plan.extras()) break;
                hit.add(e);
            }
        }
        for (LivingEntity e : hit) {
            if (e != target && plan.spread()) {
                float half = magic * 0.5f;
                if (half > 0.01f) e.hurt(DevilMagic.source(p), BalanceLaw.cap(e, half));
            }
            for (DevilM1Rules.Part part : plan.parts()) {
                int ticks = DevilM1Rules.ticks(part.ticks(), power);
                if (part.id().equals("fire")) e.setRemainingFireTicks(Math.max(e.getRemainingFireTicks(), Math.min(ticks, 200)));
                else com.newuniverse.nusmp.relics.Fx.addEffect(e, part.id(), part.amp() >= 2 ? BalanceLaw.controlTicks(e, ticks) : ticks, part.amp());
            }
            if (plan.freeze()) { e.setDeltaMovement(Vec3.ZERO); e.hurtMarked = true; }
            if (plan.pull()) { e.setDeltaMovement(e.getDeltaMovement().add(0.0, -0.8, 0.0)); e.hurtMarked = true; }
        }
        if (attr == DevilAttribute.TIME) {   // the bubble: one burst of motes around the foe (no new particle type; the Time Magic VFX files are untouched)
            com.newuniverse.nusmp.particle.fx.Fx.sprayTinted(p.serverLevel(), com.newuniverse.nusmp.particle.fx.FxThemes.SKILL, com.newuniverse.nusmp.particle.fx.FxSlot.MOTE, 0x6FD0FF, 1.3f,
                    target.getX(), target.getY() + target.getBbHeight() * 0.5, target.getZ(), 24, r * 0.4, r * 0.4, r * 0.4, 0.01);
        }
        return magic;
    }
}
