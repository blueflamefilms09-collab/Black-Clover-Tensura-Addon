package com.newuniverse.nusmp.entity.veldanava.skills;

import com.newuniverse.nusmp.balance.BalanceLaw;
import net.minecraft.world.entity.LivingEntity;

/**
 * 5.84.0 (owner): the effects of the five Veldanava ultimates that should grow with the owner's EP (Hercules' blows, every active's damage, Jibril's and Hercules' healing) are multiplied by this factor:
 * 1 + 20% of the way the Balance Law's EP scale rises above 1, never above the server's {@code epScalingCap} (default x2; 1 = off). At 10,000 EP that is x1.5, at 100,000 x2 (the default cap). Pure maths in
 * {@link #factorOf}; one cached EP read per call (no allocation).
 */
public final class VeldanavaScaling {
    private VeldanavaScaling() {}

    public static final double SHARE = 0.2;

    /** The factor for an EP scale (BalanceLaw.epScale: 1 at 1,000 EP and rising) and a cap (>= 1). */
    public static double factorOf(double epScale, double cap) {
        double c = Math.max(1.0, cap);
        return Math.max(1.0, Math.min(c, 1.0 + (Math.max(1.0, epScale) - 1.0) * SHARE));
    }

    public static double factor(LivingEntity owner) {
        return JudgmentConfig.epScaling() ? factorOf(BalanceLaw.epScale(owner), JudgmentConfig.epScalingCap()) : 1.0;
    }
}
