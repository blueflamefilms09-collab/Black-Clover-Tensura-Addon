package com.newuniverse.nusmp.arc.goku;

import io.github.manasmods.tensura.registry.attribute.TensuraAttributes;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;

/**
 * Why: Tensura holds an entity's base EP in two attributes ({@code tensura:max_magicule}, {@code tensura:max_aura}, half each, see {@code EnergyHelper.setBaseMaxEP}); both are ranged attributes whose
 * upper end comes from Tensura's energy config (1 billion each by default), so every write is clamped there: the base EP cap is the sum of the two. This reads the live number once (no Tensura jar change,
 * no reflection); CC Goku keeps his own true EP above it ({@link CcGokuRules#trueEp}) and writes only {@link CcGokuRules#written} into Tensura. Server thread, one read per server run.
 */
public final class GokuEpCap {
    private GokuEpCap() {}

    private static volatile double cached = 0.0;

    /** Tensura's base EP cap (max aura + max magicule), or 0 when it cannot be read (then no cap is assumed). Cached once it reads positive. */
    public static double tensuraCap() {
        double c = cached;
        if (c > 0.0) return c;
        try {
            c = upper(TensuraAttributes.MAX_AURA) + upper(TensuraAttributes.MAX_MAGICULE);
        } catch (RuntimeException | LinkageError unreadable) {
            c = 0.0;
        }
        if (!(c > 0.0) || Double.isInfinite(c)) return 0.0;
        cached = c;
        return c;
    }

    private static double upper(Holder<Attribute> h) {
        return h != null && h.value() instanceof RangedAttribute r ? r.getMaxValue() : 0.0;
    }
}
