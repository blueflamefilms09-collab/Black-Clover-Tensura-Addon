package com.newuniverse.nusmp.flight;

import net.minecraft.world.phys.Vec3;

/** The numbers of the winged spirit forms and of the broom (owner, 2026-12-29). Pure, tested. */
public final class FlightRules {
    private FlightRules() {}

    static final float NORMAL = 0.05f;
    /** Zephyr, Boreas, Euros, Notos, Saint: flying speed of the forms with wings, 0 = no wings, no flight. Sprinting doubles it, as every flight. */
    private static final float[] WINGS = {0.06f, 0.07f, 0f, 0f, 0.08f};
    static final float DIVE = 0.07f;

    static float wings(int style, boolean dive) { return dive ? DIVE : style < 0 || style >= WINGS.length ? 0f : WINGS[style]; }

    /** A speed only the wings give: one left over (a crash saved it) is set back. */
    static boolean ours(float speed) {
        if (Math.abs(speed - DIVE) < 1e-6f) return true;
        for (float w : WINGS) if (w > 0f && Math.abs(speed - w) < 1e-6f) return true;
        return false;
    }

    static final double START = 0.07, STOP = 0.12, BACK = 0.25, SINK = 0.12;

    /** The broom's next step: forward flies where the rider looks, back brakes and goes slowly backwards, nothing lets it glide out; without a rider it sinks. */
    static Vec3 steer(Vec3 now, Vec3 look, float forward, double top, boolean ridden) {
        if (!ridden) return now.lerp(new Vec3(0, -SINK, 0), STOP);
        if (forward > 0.01f) return now.lerp(look.scale(top), START);
        if (forward < -0.01f) return now.lerp(look.scale(-top * BACK), STOP);
        Vec3 out = now.scale(1 - STOP);
        return out.lengthSqr() < 1e-4 ? Vec3.ZERO : out;
    }
}
