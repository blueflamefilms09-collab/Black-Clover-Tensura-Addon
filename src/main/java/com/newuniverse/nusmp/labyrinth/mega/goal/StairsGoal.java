package com.newuniverse.nusmp.labyrinth.mega.goal;

import com.newuniverse.nusmp.labyrinth.mega.lockdown.SquadRooms;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/**
 * Why: the rules of the earned stairs (7.34.0) without the game: which goals a floor asks for, and when its stairs open. A goal the floor cannot offer is never asked for, and time opens the stairs in
 * the end, so nobody can be stuck. Pure, unit tested; {@link DungeonGoals} gathers the facts.
 */
public final class StairsGoal {
    private StairsGoal() {}

    /** HUNT: beat the marked elite. KEY: find the floor key. HOLD: stand in the marked room. SQUADS: beat squads. Saved as a bit mask: append only. */
    public enum Kind {
        HUNT, KEY, HOLD, SQUADS;

        public int bit() { return 1 << ordinal(); }
    }

    /** Why the stairs of a floor are open, or CLOSED. Saved by name. */
    public enum Seal { CLOSED, EARNED, TIME }

    /** How long somebody must stand in the marked room, and how many squads the SQUADS goal asks for at most. */
    public static final int HOLD_SECONDS = 45, SQUADS_TO_BEAT = 2;

    /** How many goals this floor asks for. */
    public static int count(int floor) {
        int f = Math.abs(floor);
        if (f <= 50) return 1;
        if (f <= 100) return f % 5 == 0 ? 2 : 1;
        return f <= 700 ? 2 : 3;
    }

    /** The goals of a floor: its own fixed order of the kinds, those it can offer, the first {@link #count}. */
    public static List<Kind> plan(long seed, int floor, Set<Kind> possible) {
        List<Kind> all = new ArrayList<>(possible.isEmpty() ? EnumSet.noneOf(Kind.class) : EnumSet.copyOf(possible));
        all.sort(Comparator.comparingLong(k -> SquadRooms.mix(seed ^ 0x57A125L, k.ordinal())));
        return List.copyOf(all.subList(0, Math.min(count(floor), all.size())));
    }

    /** {@link #plan(long, int, Set)}, and with {@code key} the floor key is always one of the goals (the last one, when the draw did not hold it) on a floor that has a place for it. */
    public static List<Kind> plan(long seed, int floor, Set<Kind> possible, boolean key) {
        List<Kind> p = plan(seed, floor, possible);
        if (!key || !possible.contains(Kind.KEY) || p.contains(Kind.KEY)) return p;
        List<Kind> out = new ArrayList<>(p);
        out.add(Kind.KEY);
        return List.copyOf(out);
    }

    /** The first goal that is not done, or null. */
    public static Kind next(List<Kind> plan, int done) {
        for (Kind k : plan) if ((done & k.bit()) == 0) return k;
        return null;
    }

    public static Seal seal(List<Kind> plan, int done, int seconds, int limitSeconds) {
        return next(plan, done) == null ? Seal.EARNED : seconds >= limitSeconds ? Seal.TIME : Seal.CLOSED;
    }

    /** Which of {@code n} places the floor key is at after {@code hop} moves: the first one to begin with, and never the same one twice in a row. */
    public static int keyPlace(long seed, int hop, int n) {
        int at = 0;
        if (n > 1) for (int h = 1; h <= hop; h++) at = (at + 1 + (int) Math.floorMod(SquadRooms.mix(seed ^ 0x4B4559L, h), (long) (n - 1))) % n;
        return at;
    }

    /** The compass direction of an offset: n, ne, e, se, s, sw, w or nw (north is minus z). */
    public static String direction(double dx, double dz) {
        String[] names = {"n", "ne", "e", "se", "s", "sw", "w", "nw"};
        return names[Math.floorMod((int) Math.round(Math.toDegrees(Math.atan2(dx, -dz)) / 45.0), 8)];
    }
}
