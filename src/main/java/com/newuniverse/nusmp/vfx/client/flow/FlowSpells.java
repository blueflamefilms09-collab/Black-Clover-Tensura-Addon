package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

/**
 * Time Magic, Sealing Magic and three named spells of mixed grimoires as flowing magic, each approved by the owner as a film first. The middle of the effect lies at 0,0,0, the ground at y 0. Ticks.
 * No Minecraft class is named: the tests run it.
 */
public enum FlowSpells {
    STARFALL, GARDEN, FRONT, STASIS, CLOCK, REWIND, ACCEL, ACCEL_LEFT, ACCEL_RIGHT, CHAINS, TRINITY, SCYTHE_LEFT, SCYTHE_RIGHT, GLOVE_LEFT, GLOVE_RIGHT, BOOT_LEFT, BOOT_RIGHT, SEAL_STAR, SEAL_WARD, SEAL_ORB, SEAL_BOX;

    /** Mixed spells burn out for a while after their last hit at tick 32: the server's 46 ticks would cut that off. */
    public static final int MIXED_TICKS = 60;
    /** How wide the area of the mixed spells is when the film was made. */
    private static final float MIXED_RADIUS = 4.6f;

    /** The shortest time in which the effect can be told; one that is shorter plays faster. */
    private int least() { return switch (this) { case STASIS -> 20; case CLOCK -> 45; case CHAINS -> 34; case TRINITY, SEAL_STAR, SEAL_WARD -> 40; case SEAL_ORB, SEAL_BOX -> 20; default -> 1; }; }

    /** {@code size}: a radius for a ball, a clock and a dial, 1 = as tall as a player for a seal. {@code high}: how high the middle of the ball or the clock hangs; not 0 for chains = a ward that is worn. */
    public void draw(MagicMesh m, float t, float dur, float size, float high) { draw(m, t, dur, size, high, 0); }

    /** {@code tint}: the colour of a seal (seal.SealTint); the others have one look. */
    public void draw(MagicMesh m, float t, float dur, float size, float high, int tint) {
        float fast = Math.max(1f, least() / dur);
        t *= fast; dur *= fast;
        if (this == CHAINS || this == TRINITY) SealFlow.ink(tint);
        switch (this) {
            case STARFALL -> BurningStarfall.draw(m, t);
            case GARDEN -> WatchingGarden.draw(m, t);
            case FRONT -> HeavyFront.draw(m, t);
            case STASIS -> TimeFlow.stasis(m, t, dur, size, high);
            case CLOCK -> TimeFlow.clock(m, t, dur, size, high);
            case REWIND -> TimeFlow.rewind(m, t, dur, size);
            case ACCEL -> TimeFlow.accel(m, t, dur, 0);
            case ACCEL_LEFT -> TimeFlow.accel(m, t, dur, 1);
            case ACCEL_RIGHT -> TimeFlow.accel(m, t, dur, -1);
            case CHAINS -> { if (high == 0) SealFlow.chains(m, t, dur, size); else SealFlow.ward(m, t, dur, size); }
            case TRINITY -> SealFlow.trinity(m, t, dur, size);
            case SCYTHE_LEFT -> MagicWear.fin(m, t, dur, 1);
            case SCYTHE_RIGHT -> MagicWear.fin(m, t, dur, -1);
            case GLOVE_LEFT -> MagicWear.glove(m, t, dur, 1);
            case GLOVE_RIGHT -> MagicWear.glove(m, t, dur, -1);
            case BOOT_LEFT -> MagicWear.boot(m, t, dur, 1);
            case BOOT_RIGHT -> MagicWear.boot(m, t, dur, -1);
            case SEAL_STAR -> SealBoxes.trinity(m, t, dur, size, tint);
            case SEAL_WARD -> SealBoxes.ward(m, t, dur, size, tint);
            case SEAL_ORB -> SealBoxes.orb(m, t, dur, size, tint);
            case SEAL_BOX -> SealBoxes.one(m, t, dur, size, tint);
        }
    }

    /** How much bigger than drawn: only the mixed spells were made for one size. */
    float scale(float power) { return ordinal() <= FRONT.ordinal() ? power / MIXED_RADIUS : 1f; }

    /** The mixed spell of these two magics that has a picture here, or null. */
    static FlowSpells mixed(String a, String b) {
        return pair(a, b, "FLAME", "STAR") ? STARFALL : pair(a, b, "BRIAR", "EYE") ? GARDEN : pair(a, b, "GRAVITY", "STORM") ? FRONT : null;
    }
    private static boolean pair(String a, String b, String x, String y) { return a.equals(x) && b.equals(y) || a.equals(y) && b.equals(x); }
}
