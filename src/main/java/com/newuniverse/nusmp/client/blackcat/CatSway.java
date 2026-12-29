package com.newuniverse.nusmp.client.blackcat;

import net.minecraft.util.Mth;

/**
 * Why: springs of one player's tail and ears: each third of the tail chases the one before it, a little late and a little too far, so a turn, a jump or a stop runs through it. They move once per game tick and
 * are only read while drawing: a player is drawn several times a frame (portrait on the display, inventory), each time turned another way, and none of that may push the tail.
 */
final class CatSway {
    /** Furthest a third may bend against the one before it, radians. */
    static final float SIDE = 0.5F, DOWN = -0.45F, UP = 0.55F;
    /** Most a third may move in one tick, radians. */
    static final float STEP = 0.25F;

    private final float[] yaw = new float[3], yawSpeed = new float[3], up = new float[3], upSpeed = new float[3];
    private final float[] side = new float[3], lift = new float[3], sideBefore = new float[3], liftBefore = new float[3];
    private float ear, earSpeed, earBefore, seat, seatBefore, prone, proneBefore;

    CatSway(float bodyYaw) { java.util.Arrays.fill(yaw, bodyYaw); }

    /** One game tick. {@code rise}: blocks moved up in it; {@code seated}: the tail lies over the back of the mount; {@code lying}: swimming, crawling or gliding, the tail trails behind. */
    void tick(float bodyYaw, float rise, float run, boolean seated, boolean lying) {
        System.arraycopy(side, 0, sideBefore, 0, 3);
        System.arraycopy(lift, 0, liftBefore, 0, 3);
        earBefore = ear;
        seatBefore = seat;
        seat += ((seated ? 1 : 0) - seat) * 0.3F;
        proneBefore = prone;
        prone += ((lying ? 1 : 0) - prone) * 0.25F;
        float liftTo = (Mth.clamp(-rise * 1.1F, -0.7F, 0.9F) + run * 0.35F) * (lying ? 0.15F : 1), earTo = Mth.clamp(run * 0.25F + Math.abs(rise) * 0.4F, 0, 0.6F), h = 0.5F;
        for (int k = 0; k < 2; k++) {
            for (int i = 0; i < 3; i++) {
                float before = i == 0 ? bodyYaw : yaw[i - 1], stiff = 0.16F - 0.035F * i;
                yawSpeed[i] = (yawSpeed[i] + Mth.wrapDegrees(before - yaw[i]) * stiff * h) * (1 - 0.22F * h);
                yaw[i] = Mth.wrapDegrees(yaw[i] + yawSpeed[i] * h);
                upSpeed[i] = (upSpeed[i] + ((i == 0 ? liftTo : up[i - 1]) - up[i]) * stiff * h) * (1 - 0.2F * h);
                up[i] += upSpeed[i] * h;
            }
            earSpeed = (earSpeed + (earTo - ear) * 0.3F * h) * (1 - 0.3F * h);
            ear += earSpeed * h;
        }
        for (int i = 0; i < 3; i++) {
            float bend = Mth.wrapDegrees(yaw[i] - (i == 0 ? bodyYaw : yaw[i - 1])) * Mth.DEG_TO_RAD;
            // past half a turn behind, the short way round flips sides: keep to the side the tail is on and let it swing over in a few ticks
            side[i] = Mth.clamp(bend, Math.max(-SIDE, side[i] - STEP), Math.min(SIDE, side[i] + STEP));
            lift[i] = Mth.clamp(up[i] * (0.5F + 0.25F * i), Math.max(DOWN, lift[i] - STEP), Math.min(UP, lift[i] + STEP));
        }
    }

    float side(int third, float partial) { return Mth.lerp(partial, sideBefore[third], side[third]); }
    float lift(int third, float partial) { return Mth.lerp(partial, liftBefore[third], lift[third]); }
    /** 0 on foot, 1 seated. */
    float seat(float partial) { return Mth.lerp(partial, seatBefore, seat); }
    /** 0 upright, 1 lying flat. */
    float prone(float partial) { return Mth.lerp(partial, proneBefore, prone); }
    float ear(float partial) { return Mth.lerp(partial, earBefore, ear); }
}
