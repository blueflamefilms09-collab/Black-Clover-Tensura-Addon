package com.newuniverse.nusmp.labyrinth.mega.rift.pocket;

/**
 * Why (5.31.0, owner: "give the bosses newer designs and different abilities"): the pure rules of the new moves of the bosses of the hidden dungeons (the secret boss of a realm and the master of a
 * tomb). Every boss gets two of five moves, chosen from its own seed (a third in its second phase), and an aura colour from the same seed, so two realms do not fight alike. No game types: the numbers
 * are caps, tested without the game.
 */
public final class PocketBossMovesRules {
    private PocketBossMovesRules() {}

    /** The five moves: a ring on the floor to jump, rain of impacts, chains that root, a pull to the boss, a line through a foe. */
    public enum Move { SHOCKWAVE, METEORS, CHAINS, GRAVITY, SLASH }

    /** Ticks a move is shown before it lands; the pause between two moves in the first and the second phase. */
    public static final int WARN_TICKS = 40, COOLDOWN_TICKS = 220, COOLDOWN_PHASE_TWO = 140;
    /** Hard caps: impacts of one rain, the radius of a ring / pull, the length and half width of a slash, the most foes one move may touch. */
    public static final int MAX_METEORS = 4, MAX_TARGETS = 8;
    public static final double RING_RADIUS = 9.0, PULL_RADIUS = 16.0, CHAIN_RADIUS = 14.0, METEOR_RADIUS = 2.6, SLASH_LENGTH = 14.0, SLASH_HALF_WIDTH = 1.6;
    /** The part of the boss's attack one hit takes, and the most a single hit may take of a player's health. */
    public static final double SHARE = 0.5, MAX_HEALTH_PART = 0.35;

    private static long mix(long x) {
        x ^= x >>> 33; x *= 0xff51afd7ed558ccdL; x ^= x >>> 33; x *= 0xc4ceb9fe1a85ec53L; x ^= x >>> 33;
        return x;
    }

    /** The moves of a boss: two, or three in its second phase; always distinct, always the same for the same seed. */
    public static Move[] setFor(long seed, boolean phaseTwo) {
        Move[] all = Move.values();
        int a = (int) Math.floorMod(mix(seed), (long) all.length);
        int b = (a + 1 + (int) Math.floorMod(mix(seed ^ 0x9E3779B97F4A7C15L), (long) (all.length - 1))) % all.length;
        if (!phaseTwo) return new Move[]{all[a], all[b]};
        int c = 0;
        while (c == a || c == b) c++;
        return new Move[]{all[a], all[b], all[c]};
    }

    /** The aura colour of a boss (0xRRGGBB), a bright hue from its seed. */
    public static int auraRgb(long seed) {
        int h = (int) Math.floorMod(mix(seed ^ 0x5DEECE66DL), 360L), sector = h / 60, f = (int) ((h % 60) / 60.0 * 255);
        int v = 255, t = 64 + (v - 64) * f / 255, p = 64;   // value 255, saturation about 0.75
        int[] rgb = switch (sector) { case 0 -> new int[]{v, t, p}; case 1 -> new int[]{v - (v - 64) * f / 255, v, p}; case 2 -> new int[]{p, v, t}; case 3 -> new int[]{p, v - (v - 64) * f / 255, v}; case 4 -> new int[]{t, p, v}; default -> new int[]{v, p, v - (v - 64) * f / 255}; };
        return (rgb[0] << 16) | (rgb[1] << 8) | rgb[2];
    }

    /** The damage of one hit: a share of the boss's attack, never more than a part of the victim's health, never below 1. */
    public static double damage(double bossAttack, double victimMaxHealth) {
        return Math.max(1.0, Math.min(bossAttack * SHARE, victimMaxHealth * MAX_HEALTH_PART));
    }

    /** The pause before the next move. */
    public static int cooldown(boolean phaseTwo) { return phaseTwo ? COOLDOWN_PHASE_TWO : COOLDOWN_TICKS; }

    /** Is a point inside a slash: the line from (ax,az) along the unit direction (dx,dz), {@link #SLASH_LENGTH} long, {@link #SLASH_HALF_WIDTH} each side. */
    public static boolean inSlash(double ax, double az, double dx, double dz, double px, double pz) {
        double rx = px - ax, rz = pz - az, along = rx * dx + rz * dz, side = Math.abs(rx * dz - rz * dx);
        return along >= 0 && along <= SLASH_LENGTH && side <= SLASH_HALF_WIDTH;
    }
}
