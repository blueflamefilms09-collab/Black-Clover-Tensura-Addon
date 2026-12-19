package com.newuniverse.nusmp.devil.dual;

import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;

/**
 * Why: Tensura's Law Manipulation (Abnormality Cleanse) strips effects with removeEffect; this stops it for the mod's own effects and marked devil effects (setting devilDual.immunity.lawDomination, default on).
 * Cost: the stack is only walked when one of OUR effects is being removed on the server (never per tick), at most 24 frames.
 */
public final class LawGuard {
    private LawGuard() {}

    public static void register(IEventBus bus) { bus.addListener(LawGuard::onRemove); }

    static void onRemove(MobEffectEvent.Remove e) {
        LivingEntity t = e.getEntity();
        if (t == null || t.level().isClientSide() || e.getEffect() == null || !DualConfig.immuneLaw()) return;
        String id = e.getEffect().unwrapKey().map(k -> k.location().toString()).orElse("");
        boolean prot = LawGuardRules.ownEffect(id) || DevilMagic.isDevilEffect(t, id);
        if (!prot) return;
        boolean fromLaw = StackWalker.getInstance().walk(s -> s.limit(24).anyMatch(f -> LawGuardRules.fromLawManipulation(f.getClassName())));
        if (LawGuardRules.blocks(true, true, fromLaw)) e.setCanceled(true);
    }
}
