package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

/**
 * A whole magic in three drawings, as its spells send them: something that flies, an area, and an impact. Every number is in blocks and ticks; {@code t} runs from 0 to {@code dur}. No allocation per frame, render thread only.
 */
interface FlowTrio {
    /** From the hand at 0,0,0 along +x to the target at {@code len},0,0; y is up. {@code p} 1 = a plain bolt. {@code kind}: which spell, for magics whose spells end differently; 0 = the plain one. */
    void cast(MagicMesh m, float t, float dur, float len, float p, int kind);

    /** On the ground round 0,0,0 with the radius {@code r}. */
    void zone(MagicMesh m, float t, float dur, float r);

    /** Round 0,0,0, which is the middle of a body more often than the ground. {@code p} 1 reaches about two and a half blocks. */
    void burst(MagicMesh m, float t, float dur, float p);

    /** Worn round the body, whose middle is 0,0,0, by the magics that arm their caster. */
    default void armour(MagicMesh m, float t, float dur, float p) { burst(m, t, dur, p); }

    /** A look beside the three, for spells that are sent as something else: one door alone, ground that breaks up along +x for {@code len} blocks. */
    default void other(MagicMesh m, float t, float dur, float len, float size, int kind) { zone(m, t, dur, size); }
}
