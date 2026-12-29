package com.newuniverse.nusmp.labyrinth.mega.path;

import com.newuniverse.nusmp.labyrinth.mega.FloorMap;
import com.newuniverse.nusmp.labyrinth.mega.lockdown.SquadRooms;

/**
 * Why: the owner wants easy and hard ways through the one dungeon: "doing the more difficult ones gives you better loot, but you also have to take penalties". The rules without the game: which paths a
 * floor offers, how long a penalty lasts, and what a player carries. Floors are plain numbers (1 and up). Pure, unit tested; {@link DungeonPaths} is the game side.
 */
public final class PathRules {
    private PathRules() {}

    /** SAFE: the floor as it always was. HARD: every squad has an elite, one more gear roll a chest. CURSED: the same, two more rolls, every chest rolls as a treasure chest. Saved by name. */
    public enum Path {
        SAFE, HARD, CURSED;

        public String id() { return name().toLowerCase(java.util.Locale.ROOT); }

        /** Extra rolls for standard gear in every chest the player opens on the floor. */
        public int extraRolls() { return ordinal(); }

        /** What the path gives while it lasts (7.90.0): luck (better grades in chests), armour points, and melee damage as a part of one. */
        public int luck() { return ordinal(); }

        public int armour() { return 2 * ordinal(); }

        public double damage() { return 0.1 * ordinal(); }
    }

    /** WOUNDS: health does not come back by itself (the food bar is never touched). DRAINED: half the magicule regeneration. WATCHED: monsters see the player from further away. Saved by name. */
    public enum Curse {
        WOUNDS, DRAINED, WATCHED;

        public String id() { return name().toLowerCase(java.util.Locale.ROOT); }
    }

    /** How often a floor offers a cursed path, in percent: to everybody, and to a player on Hell or Heaven. */
    public static final int CURSED_PERCENT = 25, CURSED_PERCENT_DEEP = 50;

    /** What a player carries: the path taken to {@code floor} (it lasts until the next boss floor is behind the player), and the penalties with the last floor each one counts on (0 = none). */
    public record State(int floor, Path path, int weakUntil, Curse curse, int curseUntil) {
        public static final State NONE = new State(0, Path.SAFE, 0, null, 0);

        /** The path the player is on while standing on this floor: from the floor it was taken to up to the next boss floor; {@code single} = on that one floor only, as before 7.90.0. */
        public Path on(int f, boolean single) {
            int a = Math.abs(f);
            return a != 0 && a >= floor && a <= (single ? floor : bossFloor(floor)) ? path : Path.SAFE;
        }

        public boolean weak(int f) { return f != 0 && Math.abs(f) <= weakUntil; }

        public boolean cursed(int f, Curse c) { return curse == c && f != 0 && Math.abs(f) <= curseUntil; }

        /** The state after taking {@code p} to floor {@code f}. A penalty already carried stays until its own boss floor; a new curse takes the old one's place. */
        public State take(Path p, Curse c, int f) {
            int to = Math.abs(f), end = bossFloor(to);
            return new State(to, p, p == Path.HARD ? end : weakUntil, p == Path.CURSED ? c : curse, p == Path.CURSED ? end : curseUntil);
        }
    }

    /** The player is asked on the stairs down from a boss floor, with the boss dead and its reward taken. {@code everyFloor}: on every floor but those around a boss, as before 7.90.0. */
    public static boolean forks(int from, int to, boolean everyFloor) { return everyFloor ? !FloorMap.isBossFloor(from) && !FloorMap.isBossFloor(to) : FloorMap.isBossFloor(from); }

    /** The boss floor a penalty taken on this floor ends with. */
    public static int bossFloor(int floor) { return (Math.abs(floor) + FloorMap.BOSS_EVERY - 1) / FloorMap.BOSS_EVERY * FloorMap.BOSS_EVERY; }

    /** Does the floor with this seed offer a cursed path? Always the same answer for the same floor, so walking back does not roll again. */
    public static boolean offersCursed(long seed, int floor, boolean deep) {
        return Math.floorMod(SquadRooms.mix(seed ^ 0xC0125EDL, Math.abs(floor)), 100L) < (deep ? CURSED_PERCENT_DEEP : CURSED_PERCENT);
    }

    public static Curse curse(long seed, int floor) {
        return Curse.values()[(int) Math.floorMod(SquadRooms.mix(seed ^ 0x3C025EL, Math.abs(floor)), (long) Curse.values().length)];
    }
}
