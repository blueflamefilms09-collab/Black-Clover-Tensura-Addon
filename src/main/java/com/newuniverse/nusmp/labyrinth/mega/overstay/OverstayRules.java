package com.newuniverse.nusmp.labyrinth.mega.overstay;

import com.newuniverse.nusmp.labyrinth.mega.guard.GuardianScaling;

import java.util.List;
import java.util.UUID;

/** Why: when the dungeon loses its patience with a party that stays too long on one floor, and how strong what it sends is (7.36.0, docs/labyrinth/overstay.md). Pure, unit tested. */
public final class OverstayRules {
    private OverstayRules() {}

    public static final int LAST_FLOOR = 100, DEEP_FROM = 51, SAFE_BUDGET = 120, HUNT_SECONDS = 360, EMPTY_SECONDS = 30;
    public static final double HEALTH = 3.0, HIT = 1.3;
    /** Players whose time on the floor differs by less than this many seconds came together: the lower health decides. */
    static final int TOGETHER = 30;

    /** The party's time on a floor. It stands still while everybody rests in a safe room, for {@link #SAFE_BUDGET} seconds; a second outside gives a second of that rest back. */
    public static final class Clock {
        public int seconds, safe;

        public void second(boolean resting) {
            if (resting && safe < SAFE_BUDGET) {
                safe++;
                return;
            }
            if (!resting && safe > 0) safe--;
            seconds++;
        }
    }

    public static boolean applies(int floor) { return floor != 0 && Math.abs(floor) <= LAST_FLOOR; }

    /** Seconds until stage 1 (the walls listen), 2 (something is coming) and 3 (it hatches), for a rule of {@code minutes} (15: 10, 13 and 15 minutes; one minute earlier from floor 51). */
    public static int at(int stage, int minutes, int floor) {
        int all = minutes * 60, second = all * 13 / 15;
        if (stage == 1) return all * 2 / 3;
        return stage == 2 ? second : Math.max(second + 5, all - (Math.abs(floor) >= DEEP_FROM ? 60 : 0));
    }

    public static int stage(int seconds, int minutes, int floor) {
        int n = 0;
        while (n < 3 && seconds >= at(n + 1, minutes, floor)) n++;
        return n;
    }

    public static double health(double base, double perThreat, int threat) { return HEALTH * GuardianScaling.rawHealth(base, perThreat, threat); }

    public static double hit(double perThreat, int threat) { return HIT * GuardianScaling.attackDamage(perThreat, threat); }

    public record Candidate(UUID id, int seconds, float health) {}

    /** Whom it hunts: who has been on the floor longest, among those who came together the one with the lowest health. Null when nobody can be hunted. */
    public static UUID prey(List<Candidate> all) {
        int longest = 0;
        for (Candidate c : all) longest = Math.max(longest, c.seconds);
        Candidate best = null;
        for (Candidate c : all) if (longest - c.seconds < TOGETHER && (best == null || c.health < best.health)) best = c;
        return best == null ? null : best.id;
    }
}
