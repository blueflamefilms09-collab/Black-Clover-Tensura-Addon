package com.newuniverse.nusmp.blackcat;

/**
 * Why: the Black Cat race line (docs/owner/fran_race/PROPOSAL.md) as pure ids and arithmetic, testable without the game. Six real Tensura races; every id contains {@code beast}, so
 * {@code multiverse.Race} puts them in the BEASTFOLK family.
 */
public final class BlackCatRules {
    /** Her own sounds, {@code black_cat.<name>} in sounds.json (tools/fran_race/gen_skill_sounds.py). The server plays them, but {@code pounce}, {@code mark} and {@code mark_full} and all of the sword bond ({@code bond_*}) come from the client with their effect: they are too many for packets. */
    public static final java.util.List<String> SOUNDS = java.util.List.of("reflex", "prowl", "prowl_hit", "charge_1", "charge_2", "charge_3", "lash_1", "lash_2", "lash_3", "domain", "roar", "pounce", "mark", "mark_full",
            "bond_take", "bond_twin", "bond_home", "bond_cross", "bond_armour", "bond_guard", "bond_off", "bond_moon", "bond_blade");

    private BlackCatRules() {}

    public static final String[] IDS = {"black_cat_beastkin", "shadow_cat_beastkin", "black_tiger_beastkin", "storm_tiger_beastkin", "black_celestial_tiger_beastkin", "thunder_sovereign_beastkin"};
    public static final int RANKS = IDS.length;

    /** 1 to {@link #RANKS} for a race id of this line (with or without the namespace); 0 for anything else. */
    public static int rank(String raceId) {
        if (raceId == null) return 0;
        for (int i = 0; i < IDS.length; i++) if (raceId.equals("anime_multiverse:" + IDS[i]) || raceId.equals(IDS[i])) return i + 1;
        return 0;
    }

    /** The step (1 cat, 2 tiger, 3 celestial) whose traits a rank has: ranks 2, 4 and 6 are the stronger second half of a step. */
    public static int step(int rank) { return (rank + 1) / 2; }

    /** A need under the fast-evolve rule: a tenth, rounded up, never below 1 (0 stays 0: that need is off). */
    public static int need(int configured, boolean fast) {
        if (configured <= 0) return 0;
        return fast ? Math.max(1, (configured + 9) / 10) : configured;
    }

    /** Extra damage of the race's black lightning for a hit: {@code roll} is 0..n-1, only a 0 sparks. */
    static double lightning(int step, int roll, double weak, double strong) {
        return step < 1 || roll != 0 ? 0 : step == 1 ? weak : strong;
    }

    /** Hits in a row on the same foe before this one: one more on the same foe in time, else none. */
    static int marks(int marks, boolean sameFoe, long since, long keep) { return sameFoe && since <= keep ? marks + 1 : 0; }

    /** True when a once-per-{@code wait} trait may fire again; {@code last} 0 = never used. */
    static boolean ready(long now, long last, long wait) { return last == 0 || now - last >= wait || now < last; }

    /** True while the game time {@code until} is still ahead (0 = nothing pending). */
    static boolean waiting(long now, long until) { return until > now; }

    /**
     * Where Blackbolt Step ends, as an offset: along the look, climbing up to one block, stopping before a wall. On the ground a downward look is flattened (it would hit the floor at
     * once). Null when it cannot move at all.
     */
    static net.minecraft.world.phys.Vec3 dash(net.minecraft.world.phys.Vec3 look, double reach, boolean onGround, java.util.function.Predicate<net.minecraft.world.phys.Vec3> fits) {
        var dir = onGround && look.y < 0 ? new net.minecraft.world.phys.Vec3(look.x, 0, look.z).normalize() : look;
        if (dir.lengthSqr() < 0.5) return null;
        net.minecraft.world.phys.Vec3 best = null;
        double lift = 0;
        for (double d = 0.5; d <= reach; d += 0.5) {
            var at = dir.scale(d).add(0, lift, 0);
            if (!fits.test(at)) {
                if (lift < 1 && fits.test(at.add(0, 1 - lift, 0))) { at = at.add(0, 1 - lift, 0); lift = 1; } else break;
            }
            best = at;
        }
        return best;
    }

    /** The curse deed: a wicked foe counts only if it is big enough and no second player ever hurt it. */
    public static boolean soloWickedKill(boolean wicked, double maxHealth, double minHealth, boolean otherPlayerHurtIt) {
        return wicked && maxHealth >= minHealth && !otherPlayerHurtIt;
    }
}
