package com.newuniverse.nusmp.visual;

/**
 * Where the sand of the Hourglass of the Final Hour is at a moment: it runs for {@code run} ticks, the glass turns over in {@code flip} ticks, it runs again. Pure maths, client looks only.
 * Bulb A is the upper one while {@link #turned} is false; after a turn the full bulb B is on top.
 */
public record SandClock(float run, float flip) {
    private float at(float time) { return Math.max(0f, time) % (2 * (run + flip)); }

    /** Is the glass (at rest) upside down, so that bulb B runs into bulb A? Stays the same during the turn that follows. */
    public boolean turned(float time) { return at(time) >= run + flip; }

    /** 0..1: how much of the sand has run down; 1 during the turn. */
    public float gone(float time) { return Math.min(1f, at(time) % (run + flip) / run); }

    /** Degrees the glass is turned, 0..360, slow at both ends of a turn. */
    public float angle(float time) {
        float k = Math.max(0f, at(time) % (run + flip) - run) / flip;
        return (turned(time) ? 180f : 0f) + 180f * k * k * (3f - 2f * k);
    }

    /** Height above the neck of a point of slice {@code k} (from {@code lo}, {@code size} high, counted from the neck), or -1 when the slice is empty. {@code full} = slices still in the upper bulb. */
    public static float height(float y, int k, float lo, float size, float full, boolean upper) {
        float part = upper ? full - k : k + 1 - full, base = lo + k * size;
        if (part <= 0.02f) return -1f;
        if (part >= 1f) return y;
        return upper ? base + (y - base) * part : base + size + (y - base - size) * part;      // the upper sand sinks to the neck, the lower heap grows from the plate
    }
}
