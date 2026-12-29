package com.newuniverse.nusmp.vfx;

/**
 * Why: the pure half of the 5.12.0 redo of Ki Blast, Rapid Barrage and the Flight Trail (docs/saiyan_ki_blast_trail.md). The timings, the quad budgets and the rules of the server's trail packets
 * live here with no game type, so a unit test pins them and the client layer ({@code KiBlastFx}) and the server ({@code SaiyanFlight.trailTick}) read the same numbers.
 *
 * <p>Worst case (rule 11): a Ki Blast is at most {@link #maxBlastQuads(int)} quads (35 for one orb, 76 for a volley of eight, always under the engine's cap of 100); one trail piece is at most
 * {@link #TRAIL_QUADS} quads (burst: {@link #TRAIL_BURST_QUADS}), at most {@link #LIVE_PIECES} of them live for a flyer, and the server sends at most {@code 20 / TRAIL_EVERY} = 5 small packets a second
 * for a flyer that moves, through the same per-tick effect budget as every Ki shape, to players within 96 blocks only.
 */
public final class KiBlastMath {
    private KiBlastMath() {}

    // ---- the blast
    /** Ticks the pop of an orb lasts after it lands. */
    public static final float IMPACT_TICKS = 6f;
    /** Ticks between the orbs of a volley. */
    public static final float STAGGER = 1.2f;
    /** Quads: the muzzle flash with its ring; one orb in flight (one shot / a volley); one pop (one shot / a volley orb), the ring a volley's last orb adds. */
    public static final int MUZZLE_QUADS = 12, FLIGHT_SINGLE = 10, FLIGHT_VOLLEY = 6, IMPACT_SINGLE = 23, IMPACT_VOLLEY = 5, IMPACT_VOLLEY_RING = 16;
    /** Segments of the big rings (a smooth circle) and of the small muzzle ring. */
    public static final int RING_SEGS = 16, MUZZLE_RING_SEGS = 10;

    /** Ticks an orb needs for the line (2 to 6, longer lines are faster). */
    public static float travel(float length) { return Math.max(2f, Math.min(6f, length / 6f)); }

    /** The orbs of one packet: 1 to 8. */
    public static int orbs(float power) { return Math.max(1, Math.min(8, Math.round(power))); }

    /** A volley's orbs are smaller (0.75) than the single blast's orb (1). */
    public static float orbScale(int orbs) { return orbs > 1 ? 0.75f : 1f; }

    /** The most quads a blast of {@code orbs} orbs writes at full detail: the muzzle plus, for every orb, the more expensive of its flight and its pop, plus the volley's one extra ring. */
    public static int maxBlastQuads(int orbs) {
        int n = Math.max(1, Math.min(8, orbs));
        if (n == 1) return MUZZLE_QUADS + Math.max(FLIGHT_SINGLE, IMPACT_SINGLE);
        return MUZZLE_QUADS + n * Math.max(FLIGHT_VOLLEY, IMPACT_VOLLEY) + IMPACT_VOLLEY_RING;
    }

    // ---- the flight trail
    /** The server looks at the flyer every this many ticks and sends one trail piece when it has moved. */
    public static final int TRAIL_EVERY = 4;
    /** How long one trail piece lives (ticks). */
    public static final int TRAIL_TICKS = 14;
    /** Less than this many blocks since the last piece: a hover leaves no trail. More than {@link #TRAIL_MAX_GAP}: a teleport, no streak across the map. */
    public static final double TRAIL_MIN_MOVE = 0.8, TRAIL_MAX_GAP = 14.0;
    /** Quads of one piece (ribbon 2 + core 2 + three speed lines + one glow) and of a burst piece (+ a ring of 16 and a flash). */
    public static final int TRAIL_QUADS = 8, TRAIL_BURST_QUADS = 25;
    /** Pieces alive at once for one flyer. */
    public static final int LIVE_PIECES = (TRAIL_TICKS + TRAIL_EVERY - 1) / TRAIL_EVERY + 1;

    /** true when the server sends a piece for a flyer that moved {@code moved} blocks since the last look. */
    public static boolean trailWanted(double moved) { return moved >= TRAIL_MIN_MOVE && moved <= TRAIL_MAX_GAP; }

    /** A stretch of the ribbon is drawn: the flyer moved in that tick, and did not teleport. */
    public static boolean trailStretch(double length) { return length > 0.05 && length <= TRAIL_MAX_GAP; }

    /** The look runs on this tick of the player. */
    public static boolean trailTick(int tickCount) { return tickCount % TRAIL_EVERY == 0; }

    /** 1 a normal piece, 2 a burst-dash piece. */
    public static float trailPower(boolean burst) { return burst ? 2f : 1f; }

    /** The most quads one flyer's trail draws at once at full detail. */
    public static int maxTrailQuadsPerFlyer() { return (LIVE_PIECES - 1) * TRAIL_QUADS + TRAIL_BURST_QUADS; }

    /** Width of a piece (blocks) at {@code life} (1 new, 0 gone): wider and brighter while new. */
    public static float trailWidth(boolean burst, float life) { return (burst ? 0.9f : 0.7f) * (0.4f + 0.6f * Math.max(0f, Math.min(1f, life))); }
}
