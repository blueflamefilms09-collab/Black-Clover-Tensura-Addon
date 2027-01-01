package com.newuniverse.nusmp.vfx.client.flow;

/**
 * What a drawing may know of the place it is drawn in, in its own frame (+x forward, +z to the right, blocks). {@link FlowDraw} fills it before a drawing that asks ({@link MagicArt#seek}, {@link MagicArt#caster});
 * without a game (tests, films) there is nobody: the drawing uses its own examples. No Minecraft class, nothing made anew per frame, render thread only.
 */
final class CastSite {
    static final int MOST = 12;
    /** How many foes stand there, each always at the same place of the lists; -1 = nobody has looked: use your own examples. */
    int foes = -1;
    /** Their feet, how high and wide they are, and where they look ({@code cos, sin} of it along x, z). */
    final float[] x = new float[MOST], y = new float[MOST], z = new float[MOST], high = new float[MOST], wide = new float[MOST], turn = new float[MOST];
    /** Is this one a player of the caster's own team? */
    final boolean[] friend = new boolean[MOST];

    /** Is the caster known? Then their feet, where their body looks, how far the head is turned (to their right) and bowed, their walk (phase and width), blow (0 to 1) and whether they sneak. */
    boolean caster, slim, sneaks;
    float cx, cy, cz, body, head, nod, step, stride, blow;

    /** The colour of the block under a point. */
    interface Ground { int under(float x, float y, float z); }
    Ground ground;
    /** The colour (argb) of the ground under a point, or {@code none}. */
    int ground(float x, float y, float z, int none) { int c = ground == null ? 0 : ground.under(x, y, z); return c == 0 ? none : 0xFF000000 | c; }

    /** Which one of a volley this drawing is: 0, 1, ... in the order they were sent. */
    int shot;

    /** The low 16 bits of the seed it was sent with: some effects say something in them (the face of a die). -1 = nothing was sent: use your own example. Most effects send chance there, so read it only where the server is known to speak. */
    int said = -1;

    void clear() { foes = -1; shot = 0; said = -1; caster = false; ground = null; }
}
