package com.newuniverse.nusmp.arc.nameless;

/**
 * Why: the pure shape of one floor of the Floating Island dungeon, from the owner's room plan ({@link DungeonLayoutData}): for a column (x, z) and a height above the floor slab it says what belongs
 * there (nothing, floor, wall, ceiling, or a door opening). No Minecraft type and no stored block list: one cell is answered in O(rooms + doors), so the builder asks for exactly the cells it places.
 * Rooms are half-open rectangles round the island axis; the rim cells of a room are its walls (two thick where two rooms meet); a door opens three columns wide and three blocks high at its point;
 * floor 10's hall is a circle. Height 0 is the first air block above the slab (slab at -1, ceiling at {@code height}).
 */
public final class DungeonPlan {
    private DungeonPlan() {}

    public enum Part { NONE, AIR, FLOOR, WALL, CEILING, DOOR }

    public static final int DOOR_HEIGHT = 3;

    public static int floors() { return DungeonLayoutData.FLOORS.length; }

    static DungeonLayoutData.Floor floor(int n) {
        if (n < 1 || n > floors()) throw new IllegalArgumentException("floor " + n);
        return DungeonLayoutData.FLOORS[n - 1];
    }

    public static int height(int n) { return floor(n).height(); }

    public static String theme(int n) { return floor(n).theme(); }

    public static int floorY(int n) { return floor(n).floorY(); }

    /** The room that owns a column, or null. A round hall only owns the cells inside its circle. */
    static DungeonLayoutData.Room roomAt(DungeonLayoutData.Floor f, int x, int z) {
        for (DungeonLayoutData.Room r : f.rooms()) {
            if (x < r.x0() || x >= r.x1() || z < r.z0() || z >= r.z1()) continue;
            if (f.roundRadius() > 0 && r.name().equals("hall") && !insideCircle(x, z, f.roundRadius())) continue;
            return r;
        }
        return null;
    }

    static boolean insideCircle(int x, int z, int radius) { return x * x + z * z < radius * radius; }

    private static boolean rim(DungeonLayoutData.Floor f, DungeonLayoutData.Room r, int x, int z) {
        if (f.roundRadius() > 0 && r.name().equals("hall")) {
            int rr = f.roundRadius();
            return !insideCircle(x, z, rr - 1);                                                     // the outer ring of the circle is the wall
        }
        return x == r.x0() || x == r.x1() - 1 || z == r.z0() || z == r.z1() - 1;
    }

    static boolean inDoor(DungeonLayoutData.Floor f, int x, int z) {
        for (DungeonLayoutData.Door d : f.doors()) if (Math.abs(x - d.x()) <= 1 && Math.abs(z - d.z()) <= 1) return true;
        return false;
    }

    /** What belongs at column (x, z), {@code dy} blocks above the floor slab's top (dy -1 is the slab, dy = height the ceiling). */
    public static Part partAt(int floorNo, int x, int dy, int z) {
        DungeonLayoutData.Floor f = floor(floorNo);
        DungeonLayoutData.Room r = roomAt(f, x, z);
        if (r == null) return Part.NONE;
        if (dy < -1 || dy > f.height()) return Part.NONE;
        if (dy == -1) return (floorNo < floors() && inShaft(floorNo, "stairs_out", x, z)) ? Part.AIR : Part.FLOOR;     // the ladder shaft leaves this floor here
        if (dy == f.height()) return (floorNo > 1 && inShaft(floorNo, "stairs_in", x, z)) ? Part.AIR : Part.CEILING;   // ... and arrives through the ceiling of the floor below
        if (rim(f, r, x, z)) return (dy < DOOR_HEIGHT && inDoor(f, x, z)) ? Part.DOOR : Part.WALL;
        return Part.AIR;
    }

    /** True on the single ladder column at the centre of a floor's stairs room. */
    static boolean inShaft(int floorNo, String room, int x, int z) {
        int[] c = centre(floorNo, room);
        return c != null && c[0] == x && c[1] == z;
    }

    /** How many blocks the ladder shaft is long from this floor's air level to the next floor's (0 for the last floor). */
    public static int shaftDepth(int floorNo) { return floorNo >= floors() ? 0 : floorY(floorNo) - floorY(floorNo + 1); }

    /** The centre column of a named room: {x, z}, or null. */
    public static int[] centre(int floorNo, String room) {
        for (DungeonLayoutData.Room r : floor(floorNo).rooms()) if (r.name().equals(room)) return new int[]{(r.x0() + r.x1()) / 2, (r.z0() + r.z1()) / 2};
        return null;
    }

    /** The bounding box of a floor: {minX, minZ, maxX, maxZ}, inclusive. */
    public static int[] bounds(int floorNo) {
        int a = Integer.MAX_VALUE, b = Integer.MAX_VALUE, c = Integer.MIN_VALUE, d = Integer.MIN_VALUE;
        for (DungeonLayoutData.Room r : floor(floorNo).rooms()) { a = Math.min(a, r.x0()); b = Math.min(b, r.z0()); c = Math.max(c, r.x1() - 1); d = Math.max(d, r.z1() - 1); }
        return new int[]{a, b, c, d};
    }

    /** How many cells the builder would place for a floor (its worst-case cost), counted without any world. */
    public static long cellCount(int floorNo) {
        int[] bb = bounds(floorNo);
        long n = 0;
        int h = height(floorNo);
        for (int x = bb[0]; x <= bb[2]; x++) for (int z = bb[1]; z <= bb[3]; z++) {
            if (roomAt(floor(floorNo), x, z) != null) n += h + 2;
        }
        return n;
    }

    /** The boss or elite that lives on a floor, as a roster id (the room is where it stands). */
    public static String occupant(int floorNo) {
        return switch (floorNo) {
            case 1 -> "zombie_captain";
            case 2 -> "ogre_zombie";
            case 3 -> "deadtiger_skeleton";
            case 4 -> "dragonoid_zombie_saber";
            case 5 -> "naga_skeleton";
            case 6 -> "orthros_zombie";
            case 7 -> "chimera_skeleton";
            case 8 -> "elder_zombie_spearer";
            case 9 -> "legendary_skeleton";
            case 10 -> "nameless_lich";
            default -> null;
        };
    }

    /** The room of a floor where its occupant stands. */
    public static String occupantRoom(int floorNo) { return floorNo == 10 ? "hall" : "boss_room"; }

    /** The room that holds the floor's safe lantern, or null (floors 2, 4, 6, 8: the store; floor 9: the camp). */
    public static String safeRoom(int floorNo) {
        return switch (floorNo) { case 2, 4, 6, 8 -> "store"; case 9 -> "camp"; default -> null; };
    }
}
