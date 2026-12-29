package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

/**
 * The drawings of one magic, one for every spell in it. {@code spell} is the place of the spell's page id in {@link #pages}; the three frames are those of {@link FlowTrio}.
 * Every number is in blocks and ticks, {@code t} runs from 0 to {@code dur}. No allocation per frame, no Minecraft class, render thread only.
 */
abstract class MagicArt {
    /** The colour the spell was sent in (rgb). */
    int tint;

    /** What the drawing may know of the place it stands in; it asks with {@link #seek} and {@link #caster}, the ground and the number of the shot are always there. */
    static final CastSite SITE = new CastSite();
    /** Within how many blocks of a cast's end, or of the middle of a zone or burst ({@code part} of SpellLooks), it wants to know the foes ({@link CastSite#foes}, at most 12); 0 = not at all. */
    float seek(int spell, int part, float size) { return 0; }
    /** Does it want to know the caster: their place, pose and skin ({@link CasterDouble})? */
    boolean caster(int spell) { return false; }
    /** A worn zone or burst: is +x always where the wearer's body looks now? If not, it is turned as it was sent. */
    boolean turns(int spell) { return false; }

    /** The page ids it draws, append only. */
    abstract String[] pages();

    /** The tick the spell strikes: the screen darkens a little before it and shakes with it ({@link MagicScreen}). -1 = neither. */
    float blow(int spell, float dur) { return -1; }

    /** The screen in two colours for about a second ({@link ColourSwitch}): from which tick, how long, the dark and the light tone. Only for the great cuts the owner named; null = none. */
    ScreenColours colours(int spell, float dur) { return null; }

    /** How far over the ground a {@link #burst} stands that is sent from the ground: a body's middle, or 0 = it is drawn from the ground up. */
    float lift(int spell) { return 1; }

    /** From the hand at 0,0,0 along +x to {@code len},0,0; y up. {@code p} 1 = a plain bolt. False = nothing of its own for this part: the magic's shared drawing is shown. */
    boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) { return false; }

    /** On the ground (y 0) round 0,0,0 with the radius {@code r}. */
    boolean zone(MagicMesh m, int spell, float t, float dur, float r) { return false; }

    /** Round 0,0,0, the middle of a body; the ground is about one block lower. {@code p} 1 reaches two and a half blocks. */
    boolean burst(MagicMesh m, int spell, float t, float dur, float p) { return false; }

    /** What a flying clod or splinter is multiplied with: 0 within two blocks of the camera, whole from three on, so that debris never fills the picture. */
    static float debris(MagicMesh m, float x, float y, float z) {
        float a = x - m.eye(0), b = y - m.eye(1), c = z - m.eye(2);
        return MagicMesh.clamp((float) Math.sqrt(a * a + b * b + c * c) - 2);
    }
}
