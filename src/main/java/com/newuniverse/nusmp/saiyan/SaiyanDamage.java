package com.newuniverse.nusmp.saiyan;

import net.minecraft.world.entity.player.Player;
import com.newuniverse.nusmp.skill.SummonerSkill;
import com.newuniverse.nusmp.song.SongTargets;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import java.util.function.BooleanSupplier;
import com.newuniverse.nusmp.balance.BalanceLaw;
import io.github.manasmods.tensura.damage.TensuraDamageTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;

/**
 * Why: Saiyan techniques III (Dragon Ball rework): the Ki techniques of the rework hurt through Tensura's own magic damage type, so a target's Tensura resistances and nullifications count, like every
 * other addon spell ({@code skill.SkillDamage} is package private and needs a skill instance, so the registry holder of {@code TensuraDamageTypes.MAGIC_GENERIC} is read directly, the way the Zogratis
 * boss does it). The amount is the same balance-law number as for the older Ki attacks; only the source differs. Server setting {@code phase.tensuraDamageSource} = false keeps plain indirect magic.
 * Cost: one registry lookup and one hurt per target; nothing is stored.
 */
public final class SaiyanDamage {
    private SaiyanDamage() {}

    /** The Saiyans' own damage type: Ki. */
    public static final ResourceKey<DamageType> KI = ResourceKey.create(Registries.DAMAGE_TYPE, SaiyanRaces.id("saiyan_ki"));

    /** True while a Saiyan's Dragon Ball move is being cast (server thread only): its hits are Ki and carry the strength and form bonus. */
    private static boolean casting;

    public static boolean casting() { return casting; }

    /** Such a move may also hurt this calm creature. */
    public static boolean castingAtCalm(ServerPlayer p, LivingEntity t) { return casting && calm(p, t); }

    /** Calm creatures: only with the setting, and never in a protected place. */
    private static boolean calm(ServerPlayer p, LivingEntity t) { return SaiyanTreeConfig.get().hitCalm && p.serverLevel().mayInteract(p, t.blockPosition()); }

    /** Runs a Dragon Ball move; for a Saiyan its hits are Ki. */
    public static boolean asKi(ServerPlayer p, BooleanSupplier move) {
        casting = SaiyanTreeConfig.get().kiDamageType && SaiyanStore.isSaiyan(p);
        try {
            return move.getAsBoolean();
        } finally {
            casting = false;
        }
    }

    /** How grown a Saiyan's Ki is, 0 to 1: by Battle Power, at least a fifth per tier of the evolution step. */
    static double growth(ServerPlayer p, double byBattlePower) {
        SaiyanTree.Node n = SaiyanTreeConfig.get().stepStrength && SaiyanRaceLink.moveStep(p) instanceof String step ? SaiyanTree.of(step) : null;
        return n == null ? byBattlePower : Math.max(byBattlePower, Math.min(1.0, n.tier() / 5.0));
    }

    /** May a Saiyan's attack hurt this creature that is no player? Not pets, summons or stands; calm ones only with {@code hitCalm}. */
    static boolean mayHit(ServerPlayer p, LivingEntity t) {
        if (SongTargets.isFoe(p, t)) return true;
        return calm(p, t) && !(t instanceof ArmorStand) && !SongTargets.isAlly(p, t) && !(t instanceof OwnableEntity o && o.getOwnerUUID() != null)
                && !t.getPersistentData().hasUUID(SummonerSkill.OWNER_KEY) && !t.getPersistentData().hasUUID("nusmp_relic_owner");
    }

    /** The damage source of a Saiyan's Ki technique: Tensura magic with the Saiyan as the cause, or plain indirect magic if the setting is off or the type is missing. */
    public static DamageSource source(ServerPlayer p) {
        if (SaiyanTreeConfig.get().kiDamageType) {
            var ki = p.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolder(KI);
            if (ki.isPresent()) return new DamageSource(ki.get(), p, p);
        }
        if (!SaiyanPhaseConfig.tensuraSource()) return p.damageSources().indirectMagic(p, p);
        return p.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolder(TensuraDamageTypes.MAGIC_GENERIC)
                .<DamageSource>map(h -> new DamageSource(h, p, p))
                .orElseGet(() -> p.damageSources().indirectMagic(p, p));
    }

    /** Deals {@code raw} (already raised by the form) through the balance law as a Ki hit; returns what was dealt (0 if the law leaves nothing). */
    static float ki(ServerPlayer p, LivingEntity t, double raw, double mastery) { return ki(p, t, raw, mastery, 1.0); }

    /** The same for one beat of a beam: {@code share} is its part of what one hit may take from a player (measured after armour, see {@link SaiyanCombat#onFinal}), so a held beam can not kill a healthy player with one press. */
    static float ki(ServerPlayer p, LivingEntity t, double raw, double mastery, double share) {
        float dmg = BalanceLaw.damage(p, t, (float) Math.max(0.0, raw), growth(p, mastery));
        if (dmg <= 0.01f) return 0f;
        SaiyanCombat.share = share;
        try {
            t.hurt(source(p), dmg);
        } finally {
            SaiyanCombat.share = 1.0;
        }
        SaiyanManager.Run r = SaiyanManager.peekRun(p);
        if (r != null) r.lastCombat = p.level().getGameTime();
        return dmg;
    }

    /** The outgoing factor of the Saiyan's active form and Ki Reinforcement (the same number the older Ki attacks use). */
    static double formFactor(ServerPlayer p) {
        SaiyanState s = SaiyanStore.peek(p);
        SaiyanManager.Run r = SaiyanManager.peekRun(p);
        return s != null && r != null ? SaiyanFormEngine.damageFactor(s, r) : 1.0;
    }
}
