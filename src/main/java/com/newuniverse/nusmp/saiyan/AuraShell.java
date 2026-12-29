package com.newuniverse.nusmp.saiyan;

/**
 * Why (5.11.0): the pure numbers of the Saiyan aura shell, the wrap-around flame silhouette of the anime drawn behind a transformed Saiyan ({@code client/aura/SaiyanAura}, texture
 * {@code saiyan_aura_shell.png} from {@code tools/gen_saiyan_aura_shell.py}: 8 frames stacked, 96 x 192 each). No game type, so a unit test and the CI self-test read the same bounds.
 *
 * <p>Cost: no server work. Client per transformed player: at most {@link #MAX_QUADS} quads (two layers inside the near range, one in the far one).
 */
public final class AuraShell {
    private AuraShell() {}

    public static final int FRAMES = 8, FRAME_W = 96, FRAME_H = 192, MAX_QUADS = 2;
    /** A frame is held this many ticks. */
    public static final float TICKS_PER_FRAME = 1.6f;

    /** The animation frame (0..FRAMES-1) of {@code layer} at {@code age} ticks; each layer is a few frames ahead of the one behind it so the two never flicker in step. */
    public static int frame(float age, int layer) {
        if (Float.isNaN(age) || Float.isInfinite(age)) return 0;
        int f = (int) Math.floor(age / TICKS_PER_FRAME) + layer * 3;
        return Math.floorMod(f, FRAMES);
    }

    /** The shell's height in blocks: the look's aura height plus a margin, grown with the power-up ({@code grow} 0..1). */
    public static float height(float auraH, float grow) { return (Math.max(0f, auraH) + 0.5f) * Math.max(0f, Math.min(1f, grow)); }

    /** Half the shell's width: the frame's own aspect, a little wider. */
    public static float halfWidth(float height) { return height * 0.5f * FRAME_W / FRAME_H * 1.1f; }

    /** The first and last texture row (0..1) of a frame. */
    public static float v0(int frame) { return Math.floorMod(frame, FRAMES) / (float) FRAMES; }

    public static float v1(int frame) { return (Math.floorMod(frame, FRAMES) + 1) / (float) FRAMES; }
}
