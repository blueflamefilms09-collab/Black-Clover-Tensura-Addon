package com.newuniverse.nusmp.boss.rules;

import dev.architectury.event.EventResult;
import io.github.manasmods.manascore.skill.api.SkillEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingHealEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Why: wires the boss rules to the game in one call ({@link #register()}, once from the mod constructor). Four listeners:
 * <ul>
 *   <li><b>Heal</b>: {@code LivingHealEvent} on a boss in combat is cancelled and zeroed ({@link BossHealGuard}), which stops the passive
 *       regeneration, drain heals and every mod's potion at the one door they all use.</li>
 *   <li><b>Skill veto</b>: ManasCore's activation, release and toggle events are cancelled when a boss tries a forbidden skill (the
 *       same pattern SpellSeal uses for players). A skill given by another mod still cannot be used.</li>
 *   <li><b>Sweep</b>: a boss that joins a level is cleaned at once, and every 100 ticks each tracked boss is cleaned again
 *       (forbidden skills, and the forbidden permanent effects the old engine applied), so a boss saved under the old design is fixed on
 *       load and nothing can be slipped in later. Only the handful of live bosses are walked; nothing scans the world.</li>
 * </ul>
 * Everything is a no-op when the matching switch in {@link BossRulesConfig} is off, which is how the old behaviour stays reachable.
 */
public final class BossRulesHooks {
    private BossRulesHooks() {}

    public static final int SWEEP_TICKS = 100;
    /** 4.96.0: how often the tracked bosses' magicule and aura pools are topped up (once a second). */
    public static final int POOL_TICKS = 20;

    private static boolean done;
    private static final Map<UUID, LivingEntity> TRACKED = new HashMap<>();

    public static void register() {
        if (done) return;
        done = true;
        NeoForge.EVENT_BUS.addListener(BossRulesHooks::onHeal);
        NeoForge.EVENT_BUS.addListener(BossRulesHooks::onIncomingDamage);
        NeoForge.EVENT_BUS.addListener(BossRulesHooks::onJoin);
        NeoForge.EVENT_BUS.addListener(BossRulesHooks::onLeave);
        NeoForge.EVENT_BUS.addListener(BossRulesHooks::onTick);
        NeoForge.EVENT_BUS.addListener(BossRulesHooks::onStopping);
        SkillEvents.ACTIVATE_SKILL.register((skill, user, key, mode) -> BossSkillRules.vetoes(skill.get(), user) ? EventResult.interruptFalse() : EventResult.pass());
        SkillEvents.RELEASE_SKILL.register((skill, user, key, mode, held) -> BossSkillRules.vetoes(skill.get(), user) ? EventResult.interruptFalse() : EventResult.pass());
        SkillEvents.TOGGLE_SKILL.register((skill, user) -> BossSkillRules.vetoes(skill.get(), user) ? EventResult.interruptFalse() : EventResult.pass());
    }

    static void onHeal(LivingHealEvent e) {
        if (!BossHealGuard.blocks(e.getEntity())) return;
        e.setAmount(0f);
        e.setCanceled(true);
    }

    /** 1.68.0: a boss shrugs off the world's own damage (see {@link BossEnvironment}). */
    public static void onIncomingDamage(net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent e) {
        try {
            if (e.getEntity().level().isClientSide() || !BossRulesConfig.ENVIRONMENT_IMMUNE.get()) return;
            if (!BossIdentity.isBoss(e.getEntity())) return;
            probe(e);
            if (BossEnvironment.shrugsOff(e.getEntity(), e.getSource()) || BossRulesConfig.EFFECT_IMMUNE.get() && BossEnvironment.effectDamage(e.getEntity(), e.getSource())
                    || BossRulesConfig.KEEP_POOLS_FULL.get() && BossEnvironment.energyStarvation(e.getSource())) { e.setCanceled(true); return; }
            String csv = BossRulesConfig.ANONYMOUS_DAMAGE_BOSSES.get();
            if (!csv.isEmpty() && BossEnvironment.listed(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(e.getEntity().getType()).toString(), csv) && BossEnvironment.anonymousDamage(e.getEntity(), e.getSource())) {
                com.newuniverse.nusmp.core.CatchLog.note("anonymous-damage:" + e.getSource().getMsgId(), "a boss (" + e.getEntity().getType().getDescriptionId() + ") took anonymous damage of type '" + e.getSource().getMsgId()
                        + "' (" + e.getAmount() + ") in " + e.getEntity().level().dimension().location() + " and ignored it (bossRules.anonymousDamageBosses)");
                e.setCanceled(true);
            }
        } catch (RuntimeException | LinkageError ignored) {
            // the rule must never reach the server loop: a boss that cannot be judged takes the damage as before
        }
    }

    /** 4.95.1 diagnostic ({@code bossRules.logDamageBosses}): names the first hit of each new kind on a listed boss. Reads only; the hit is never changed. */
    private static void probe(net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent e) {
        String csv = BossRulesConfig.LOG_DAMAGE_BOSSES.get();
        if (csv.isEmpty()) return;
        LivingEntity boss = e.getEntity();
        String id = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(boss.getType()).toString();
        if (!BossEnvironment.listed(id, csv)) return;
        var src = e.getSource();
        Entity a = src.getEntity(), d = src.getDirectEntity();
        String attacker = a == null ? "none" : a == boss ? "SELF" : net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(a.getType()).toString();
        String striker = d == null ? "none" : d == boss ? "SELF" : net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(d.getType()).toString();
        if (!DamageProbe.first(id, src.getMsgId(), attacker, striker)) return;
        com.mojang.logging.LogUtils.getLogger().info("[anime_multiverse] damage-probe: {} took '{}' ({}) from attacker={} striker={}, effects={}, in {} at {} (the first of this kind; bossRules.logDamageBosses)",
                id, src.getMsgId(), e.getAmount(), attacker, striker, boss.getActiveEffects().size(), boss.level().dimension().location(), boss.blockPosition().toShortString());
    }

    static void onJoin(EntityJoinLevelEvent e) {
        if (e.getLevel().isClientSide()) return;
        Entity ent = e.getEntity();
        if (!(ent instanceof LivingEntity le) || !BossIdentity.isBoss(ent)) return;
        TRACKED.put(ent.getUUID(), le);
        clean(le);
        if (BossRulesConfig.KEEP_POOLS_FULL.get()) BossPools.topUp(le);
        BossEpScale.limitUnderGoku(le);                      // CC Goku: whatever way a boss came (altar, egg, command, labyrinth, event), it stays under 90 % of Goku's Base EP
    }

    static void onLeave(EntityLeaveLevelEvent e) {
        if (!e.getLevel().isClientSide()) TRACKED.remove(e.getEntity().getUUID());
    }

    static void onStopping(ServerStoppingEvent e) { TRACKED.clear(); }

    static void onTick(ServerTickEvent.Post e) {
        if (TRACKED.isEmpty()) return;
        int tick = e.getServer().getTickCount();
        boolean pools = tick % POOL_TICKS == 0 && BossRulesConfig.KEEP_POOLS_FULL.get(), sweep = tick % SWEEP_TICKS == 0;
        if (!pools && !sweep) return;
        for (LivingEntity b : new ArrayList<>(TRACKED.values())) {
            if (b.isRemoved() || !b.isAlive()) { TRACKED.remove(b.getUUID(), b); continue; }
            if (pools) BossPools.topUp(b);                  // 4.96.0: no empty pool, so no sleep mode and no Tensura starvation damage
            if (sweep) { clean(b); BossEpScale.limitUnderGoku(b); }      // 100 ticks: bosses whose EP was raised after they joined are held under Goku again
        }
    }

    /** One boss: forbidden skills off, forbidden permanent effects off (only the engine's own infinite ambient ones). */
    private static void clean(LivingEntity b) {
        BossSkillRules.sweep(b);
        for (MobEffectInstance i : new ArrayList<>(b.getActiveEffects())) {
            if (!i.isInfiniteDuration() || !i.isAmbient()) continue;
            var key = i.getEffect().unwrapKey();
            if (key.isPresent() && BossSkillRules.forbiddenEffect(key.get().location().toString())) b.removeEffect(i.getEffect());
        }
    }

    /** For tests and the status command: how many bosses the sweep is tracking. */
    public static int tracked() { return TRACKED.size(); }
}
