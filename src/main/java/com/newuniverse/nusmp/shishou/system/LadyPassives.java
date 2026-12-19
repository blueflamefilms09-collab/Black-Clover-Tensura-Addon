package com.newuniverse.nusmp.shishou.system;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Why (owner, 7.x): the System Lady must feel different from the Shinso System even without pressing anything. Two of the design's passives, both only once she is The System Lady and paid in Authority: Forecast (P4:
 * a quarter of the hits from creatures are predicted and missed, 150 Authority each) and Top Priority (P9: a hit that would kill the wielder leaves them at half health instead, 40,000 Authority, 10 minute rest). Server
 * side, one compare per hit taken by the wielder, nothing ticking.
 */
public final class LadyPassives {
    private LadyPassives() {}

    public static final long TOP_PRIORITY_COST = 40_000L, FORECAST_COST = 150L;
    public static final int TOP_PRIORITY_REST = 12_000;
    public static final float FORECAST_CHANCE = 0.25f;

    private static final Map<UUID, Long> TOP_READY = new HashMap<>();

    public static void forget(UUID id) { TOP_READY.remove(id); }

    public static void onIncoming(LivingIncomingDamageEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || p.level().isClientSide || !(p.level() instanceof ServerLevel sl)) return;
        if (!SystemService.wielder(p) || p.getServer() == null) return;
        if (e.getAmount() > 0f) e.setAmount(com.newuniverse.nusmp.shishou.ShishouFormService.armourDamage(p, e.getAmount()));          // the Armour form of Form Transformation
        SystemState s = SystemData.get(p.getServer()).state();
        if (s.stage() < SystemState.STAGE_LADY) return;
        long now = sl.getGameTime();
        float dmg = e.getAmount();
        if (dmg >= p.getHealth() && !SystemCastRules.switchOff(s.castOff(), SystemCastRules.SW_TOP_PRIORITY) && now >= TOP_READY.getOrDefault(p.getUUID(), 0L) && !s.authorityLocked(now) && s.spendAuthority(now, TOP_PRIORITY_COST)) {       // Top Priority: Protect the Wielder
            TOP_READY.put(p.getUUID(), now + TOP_PRIORITY_REST);
            e.setCanceled(true);
            p.setHealth(Math.max(p.getHealth(), p.getMaxHealth() * 0.5f));
            p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 60, 4, false, false));
            p.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 200, 2, false, false));
            LadyTalk.say(p, LadyTalk.Cat.SAVED, now);
            SystemData.get(p.getServer()).touch();
            return;
        }
        if (e.getSource().getEntity() != null && dmg > 0f && !SystemCastRules.switchOff(s.castOff(), SystemCastRules.SW_FORECAST) && p.getRandom().nextFloat() < FORECAST_CHANCE + SystemLibraryRules.guardBoost(s.libLearned(), s.libXp()) / 100f && !s.authorityLocked(now) && s.spendAuthority(now, FORECAST_COST)) {   // Forecast
            e.setCanceled(true);
            p.displayClientMessage(Component.literal("《Predicted.》").withStyle(ChatFormatting.WHITE), true);
        }
    }
}
