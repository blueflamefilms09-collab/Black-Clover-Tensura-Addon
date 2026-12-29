package com.newuniverse.nusmp.labyrinth.mega.lockdown;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Why: "monster squads that are always there" (7.34.0) needs the same rooms every time a floor is looked at, on every restart, without saving anything: how many rooms and elites a floor has, and a
 * shuffle of its rooms that depends on nothing but the floor's own seed. Pure, unit tested.
 */
public final class SquadRooms {
    private SquadRooms() {}

    private static final int[] BANDS = {10, 50, 100, 200, 400, 700}, SQUADS = {3, 4, 5, 5, 6, 6, 7}, ELITES = {1, 2, 2, 3, 3, 4, 4};

    private static int band(int floor) {
        int f = Math.abs(floor), i = 0;
        while (i < BANDS.length && f > BANDS[i]) i++;
        return i;
    }

    /** How many rooms of this floor always hold a squad (fewer when the floor has fewer rooms). */
    public static int squads(int floor) { return SQUADS[band(floor)]; }

    /** How many of those squads are led by an elite. */
    public static int elites(int floor) { return ELITES[band(floor)]; }

    /** One well-mixed number for a seed and an id (splitmix64). */
    public static long mix(long seed, int id) {
        long z = seed ^ (0x9E3779B97F4A7C15L * (id + 1L));
        z = (z ^ (z >>> 30)) * 0xBF58476D1CE4E5B9L;
        z = (z ^ (z >>> 27)) * 0x94D049BB133111EBL;
        return z ^ (z >>> 31);
    }

    /** The first {@code n} of these room ids in the floor's own fixed order. */
    public static List<Integer> pick(long seed, List<Integer> ids, int n) {
        List<Integer> out = new ArrayList<>(ids);
        out.sort(Comparator.<Integer>comparingLong(id -> mix(seed ^ 0x5109A7E5L, id)).thenComparingInt(id -> id));
        return List.copyOf(out.subList(0, Math.max(0, Math.min(n, out.size()))));
    }
}
