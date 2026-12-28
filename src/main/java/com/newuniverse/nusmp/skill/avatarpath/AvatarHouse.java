package com.newuniverse.nusmp.skill.avatarpath;

import net.minecraft.core.Direction;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * The bases avatars build, block by block from the ground up. Five ways of building; each has a bed, a crafting table, a furnace, two chests and lights, and room for a brewing stand
 * and an enchanting table. Coordinates: the door side is z = 0, the middle of the house is x = 0. At most {@link #MOST} blocks. No redstone, no moving parts, no creatures.
 * From {@link #HOMESTEAD} on the same five houses stand in a homestead: one plot of 21 x 18 with a stone footing, porch and chimney, two watered fields, a pen, a store shed, paths, lamps and a fence,
 * at most {@link #MOST_HOMESTEAD} parts. The house comes first, so it can be lived in while the yard is still being laid out.
 */
public final class AvatarHouse {
    private AvatarHouse() {}

    public static final int CABIN = 0, LONGHOUSE = 1, TOWER = 2, KEEP = 3, PAVILION = 4, STYLES = 5, MOST = 420, HOMESTEAD = 5, MOST_HOMESTEAD = 1250;
    public static final String[] NAMES = {"cabin", "longhouse", "tower", "stone keep", "pavilion", "cabin homestead", "longhouse homestead", "tower homestead", "stone keep homestead", "pavilion homestead"};

    public enum Role { FLOOR, FRAME, WALL, ROOF, STAIR, SLAB, WINDOW, DOOR, TORCH, LANTERN, BED, TABLE, FURNACE, CHEST, BREW, ENCHANT, FENCE,
        /** The homesteads': a column to be levelled, yard ground, trodden path, field, water, stone footing, upright log, plot fence, gates, lamps, stores, chimney. */
        CLEAR, SOIL, PATH, FIELD, WATER, BASE, POST, RAIL, GATE, LAMP, BARREL, HAY, COMPOSTER, CHIMNEY }

    /** One block; {@code face} is the way it looks (doors, beds, stairs, chests, wall torches). */
    public record Part(int x, int y, int z, Role role, Direction face) {}

    /** The half width and the depth of each style, for finding ground. */
    public static int half(int style) { return style >= HOMESTEAD ? 10 : style == LONGHOUSE ? 5 : 4; }
    public static int depth(int style) { return style >= HOMESTEAD ? 10 : style == TOWER ? 7 : 8; }
    /** How far its ground reaches before the door. */
    public static int front(int style) { return style >= HOMESTEAD ? 7 : 1; }
    /** The house in it, without the plot. */
    public static int house(int style) { return style % STYLES; }
    /** The middle of the pen, for a homestead. */
    public static final int PEN_X = -6, PEN_Z = -4;

    private static final List<List<Part>> PLANS = new ArrayList<>();

    private static final int[] LIVED_IN = new int[STYLES * 2];

    static {
        for (int s = 0; s < STYLES; s++) { PLANS.add(List.copyOf(sorted(make(s)))); LIVED_IN[s] = PLANS.get(s).size(); }
        for (int s = 0; s < STYLES; s++) PLANS.add(List.copyOf(homestead(s)));
    }

    public static List<Part> plan(int style) { return PLANS.get(Math.floorMod(style, STYLES * 2)); }

    /** How many parts must stand before it is lived in: the whole small house, or the house of a homestead. */
    public static int core(int style) { return LIVED_IN[Math.floorMod(style, STYLES * 2)]; }

    /** The field cells (soil, y = 0) of a home and its water. The small houses have one of 5 x 5 beside them. */
    public static List<Part> fields(int style) {
        if (style >= HOMESTEAD) return plan(style).stream().filter(p -> p.role() == Role.FIELD || p.role() == Role.WATER).toList();
        List<Part> out = new ArrayList<>();
        for (int k = 0; k < 25; k++) out.add(new Part(half(style) + 3 + k % 5, 0, 1 + k / 5, k == 12 ? Role.WATER : Role.FIELD, Direction.NORTH));
        return out;
    }

    public static Map<Role, Integer> bill(int style) {
        Map<Role, Integer> m = new EnumMap<>(Role.class);
        for (Part p : plan(style)) m.merge(p.role(), 1, Integer::sum);
        return m;
    }

    private static final class Draft {
        final Map<Long, Part> at = new java.util.LinkedHashMap<>();
        static long key(int x, int y, int z) { return (x + 64L) << 24 | (y + 64L) << 12 | (z + 64L); }
        void put(int x, int y, int z, Role r, Direction f) { at.put(key(x, y, z), new Part(x, y, z, r, f)); }
        void put(int x, int y, int z, Role r) { put(x, y, z, r, Direction.NORTH); }
        void cut(int x, int y, int z) { at.remove(key(x, y, z)); }
    }

    private static Draft make(int style) {
        Draft d = new Draft();
        int hw = style == LONGHOUSE ? 4 : 3, back = style == TOWER ? 6 : 7, high = style == TOWER ? 7 : style == KEEP ? 4 : 3;
        for (int x = -hw; x <= hw; x++) for (int z = 0; z <= back; z++) d.put(x, 0, z, Role.FLOOR);
        for (int y = 1; y <= high; y++)
            for (int x = -hw; x <= hw; x++)
                for (int z = 0; z <= back; z++) {
                    boolean side = Math.abs(x) == hw, end = z == 0 || z == back;
                    if (!side && !end) continue;
                    d.put(x, y, z, side && end ? Role.FRAME : Role.WALL);
                }
        if (style == TOWER)                                           // an upper floor with a ladderless loft: light and windows only
            for (int x = -hw + 1; x < hw; x++) for (int z = 1; z < back; z++) d.put(x, 4, z, Role.FLOOR);
        // windows
        for (int y = 2; y <= high; y += 4) {
            for (int z : new int[]{2, back - 2}) { d.put(-hw, y, z, Role.WINDOW); d.put(hw, y, z, Role.WINDOW); }
            if (style == LONGHOUSE) { d.put(-hw, y, 4, Role.WINDOW); d.put(hw, y, 4, Role.WINDOW); }
            if (y == 2) { d.put(-2, y, 0, Role.WINDOW); d.put(2, y, 0, Role.WINDOW); } else d.put(0, y, 0, Role.WINDOW);
            d.put(0, y, back, Role.WINDOW);
        }
        // door: the lower half brings the upper one
        d.cut(0, 2, 0);
        d.put(0, 1, 0, Role.DOOR, Direction.SOUTH);
        // roof
        if (style == CABIN || style == LONGHOUSE) {
            for (int k = 0; k <= hw + 1; k++) {
                int x = hw + 1 - k, y = high + k;
                for (int z = -1; z <= back + 1; z++) {
                    if (x == 0) { d.put(0, y, z, Role.SLAB); continue; }
                    d.put(x, y, z, Role.STAIR, Direction.WEST);
                    d.put(-x, y, z, Role.STAIR, Direction.EAST);
                }
                for (int in = -x + 1; in < x; in++) { if (y > high) { d.put(in, y, 0, Role.WALL); d.put(in, y, back, Role.WALL); } }
            }
        } else if (style == TOWER || style == PAVILION) {
            int y = high + 1;
            int x0 = -hw - 1, x1 = hw + 1, z0 = -1, z1 = back + 1;
            for (int step = 0; x0 <= x1 && z0 <= z1; step++, y++) {
                boolean flat = x0 == x1 || z0 == z1;
                for (int x = x0; x <= x1; x++)
                    for (int z = z0; z <= z1; z++) {
                        boolean w = x == x0, e = x == x1, n = z == z0, s = z == z1;
                        if (!(w || e || n || s)) continue;
                        if (flat) d.put(x, y, z, Role.SLAB);
                        else d.put(x, y, z, Role.STAIR, n ? Direction.SOUTH : s ? Direction.NORTH : w ? Direction.EAST : Direction.WEST);
                    }
                x0++; x1--; z0++; z1--;
                if (style == PAVILION && step == 0) {                 // the low, wide eave of a pavilion: one more ring under it
                    for (int x = -hw - 1; x <= hw + 1; x++) for (int z = -1; z <= back + 1; z++)
                        if (Math.abs(x) == hw + 1 && (z == -1 || z == back + 1)) d.put(x, high + 1, z, Role.SLAB);
                }
            }
        } else {                                                      // a keep: flat roof with battlements
            for (int x = -hw; x <= hw; x++) for (int z = 0; z <= back; z++) {
                d.put(x, high + 1, z, Role.ROOF);
                boolean edge = Math.abs(x) == hw || z == 0 || z == back;
                if (edge && Math.floorMod(x + z, 2) == Math.floorMod(hw, 2)) d.put(x, high + 2, z, Role.WALL);
            }
        }
        if (style == PAVILION) for (int x : new int[]{-hw - 1, hw + 1}) for (int y = 1; y <= high; y++) d.put(x, y, -1, Role.FENCE);
        // inside
        int far = back - 1, wide = hw - 1;
        d.put(-wide, 1, far - 1, Role.BED, Direction.SOUTH);          // the foot; the head lies one further back
        d.put(wide, 1, far, Role.CHEST, Direction.NORTH);
        d.put(wide - 1, 1, far, Role.CHEST, Direction.NORTH);
        d.put(wide, 1, 1, Role.TABLE);
        d.put(wide, 1, 2, Role.FURNACE, Direction.WEST);
        d.put(-wide, 1, 1, Role.BREW);
        d.put(0, 1, far, Role.ENCHANT);
        d.put(-wide, 3 <= high ? 3 : 2, 3, Role.TORCH, Direction.EAST);
        d.put(wide, 3 <= high ? 3 : 2, 4, Role.TORCH, Direction.WEST);
        d.put(-1, 2, -1, Role.TORCH, Direction.NORTH);
        d.put(1, 2, -1, Role.TORCH, Direction.NORTH);
        if (style == TOWER) { d.put(-wide, 6, 3, Role.TORCH, Direction.EAST); d.put(wide, 6, 3, Role.TORCH, Direction.WEST); }
        return d;
    }

    private static List<Part> sorted(Draft d) {
        List<Part> out = new ArrayList<>(d.at.values());
        out.sort(Comparator.comparingInt((Part p) -> p.y() * 2 + (late(p.role()) ? 1 : 0)).thenComparingInt(Part::z).thenComparingInt(Part::x));
        List<Part> inside = out.stream().filter(p -> late(p.role())).toList();             // furniture and lights last, so nothing lacks its wall
        out.removeAll(inside);
        out.addAll(inside);
        return out;
    }

    /** The house with its finery, then the yard round it. */
    private static List<Part> homestead(int style) {
        Draft h = make(style);
        int hw = style == LONGHOUSE ? 4 : 3, back = style == TOWER ? 6 : 7, high = style == TOWER ? 7 : style == KEEP ? 4 : 3;
        for (Part p : List.copyOf(h.at.values())) {
            boolean edge = Math.abs(p.x()) == hw || p.z() == 0 || p.z() == back;
            if (edge && p.y() <= 1 && (p.role() == Role.FLOOR || p.role() == Role.WALL)) h.put(p.x(), p.y(), p.z(), Role.BASE);       // a footing of stone, one course up
            else if (Math.abs(p.x()) == hw && p.z() == 4 && p.y() <= high && p.role() == Role.WALL) h.put(p.x(), p.y(), p.z(), Role.FRAME);   // a beam in the middle of the long walls
        }
        if (style != PAVILION) {                                      // a porch
            for (int x = -1; x <= 1; x++) for (int z = -2; z <= -1; z++) h.put(x, 3, z, Role.SLAB);
            for (int x : new int[]{-1, 1}) for (int y = 1; y <= 2; y++) h.put(x, y, -2, Role.FENCE);
        }
        for (int y = 0; y <= high + 3; y++) h.put(hw + 1, y, 2, Role.CHIMNEY);      // behind the furnace
        List<Part> house = sorted(h);

        Draft y = new Draft();
        int w = half(HOMESTEAD), z0 = -front(HOMESTEAD), z1 = depth(HOMESTEAD);
        for (int x = -w; x <= w; x++) for (int z = z0; z <= z1; z++) if (!h.at.containsKey(Draft.key(x, 0, z))) y.put(x, 0, z, Role.SOIL);
        for (int x = -1; x <= 1; x++) for (int z = z0 + 1; z < 0; z++) y.put(x, 0, z, z == -2 && x != 0 ? Role.BASE : Role.PATH);       // the porch posts stand on stone
        for (int z = -1; z <= z1 - 1; z++) y.put(6, 0, z, Role.PATH);               // to the store
        for (int x = 2; x < 6; x++) y.put(x, 0, -1, Role.PATH);
        // the field before the house, right of the path, framed in logs
        for (int x = 2; x <= 9; x++) for (int z = z0 + 1; z <= -2; z++) y.put(x, 0, z, x == 2 || z == -2 ? Role.FRAME : Role.FIELD);
        y.put(6, 0, -4, Role.WATER);
        // the long field on the left
        for (int x = -9; x <= -5; x++) for (int z = -1; z <= z1 - 1; z++) if (!h.at.containsKey(Draft.key(x, 0, z))) y.put(x, 0, z, x == -5 || z == -1 || z == z1 - 1 ? Role.FRAME : Role.FIELD);
        y.put(-7, 0, 4, Role.WATER);
        // the pen
        for (int x = -9; x <= -2; x++) y.put(x, 1, -2, Role.RAIL);
        for (int z = z0 + 1; z < -2; z++) y.put(-2, 1, z, Role.RAIL);
        y.put(-2, 1, -4, Role.GATE, Direction.EAST);
        y.put(8, 1, 7, Role.HAY);                                                    // in the store: off it the animals would step over their fence
        // the store: an open shed against the right fence
        for (int z = 1; z <= 8; z++) for (int x = 7; x <= 9; x++) { y.put(x, 0, z, Role.BASE); y.put(x, 3, z, Role.SLAB); }
        for (int z : new int[]{1, 8}) for (int up = 1; up <= 2; up++) { y.put(9, up, z, Role.POST); y.put(7, up, z, Role.FENCE); }
        for (int z = 2; z <= 5; z++) y.put(9, 1, z, Role.BARREL, Direction.WEST);
        for (int z = 6; z <= 7; z++) for (int up = 1; up <= 2; up++) y.put(9, up, z, Role.FRAME);                 // the wood pile
        y.put(8, 1, 0, Role.COMPOSTER);
        // the fence round it all, a post with a lamp every five blocks
        for (int x = -w; x <= w; x++) for (int z = z0; z <= z1; z++) if (Math.abs(x) == w || z == z0 || z == z1) y.put(x, 1, z, Role.RAIL);
        y.put(0, 1, z0, Role.GATE, Direction.NORTH);
        for (int[] at : new int[][]{{-w, z0}, {w, z0}, {-w, z1}, {w, z1}, {-1, z0}, {1, z0}, {-w, 2}, {w, 2}, {-5, z0}, {5, z0}, {0, z1}, {-w, -2}, {w, -3}, {-w, 6}, {w, 6}, {-5, z1}, {5, z1}}) {
            y.put(at[0], 1, at[1], Role.POST);                                       // two high: over a single block animals and monsters would climb the fence
            y.put(at[0], 2, at[1], at[1] == z0 && Math.abs(at[0]) == 1 ? Role.POST : Role.RAIL);       // two pillars at the gate, slim posts elsewhere
            y.put(at[0], 3, at[1], Role.LAMP);
        }
        y.put(2, 1, -2, Role.LAMP);
        y.put(-5, 1, 9, Role.LAMP);
        List<Part> yard = new ArrayList<>(y.at.values());
        yard.sort(Comparator.comparingInt((Part p) -> p.y() * 2 + (p.role() == Role.LAMP ? 20 : late(p.role()) ? 10 : 0)).thenComparing(walk()));

        List<Part> out = new ArrayList<>();
        for (int x = -w; x <= w; x++) for (int z = z0; z <= z1; z++) out.add(new Part(x, 1, z, Role.CLEAR, Direction.NORTH));
        out.sort(walk());
        out.addAll(house);
        LIVED_IN[style + HOMESTEAD] = out.size();
        out.addAll(yard);
        return out;
    }

    /** Over wide ground in bands of five, there and back, so the builder walks little. */
    private static Comparator<Part> walk() {
        return Comparator.comparingInt((Part p) -> (p.z() + 64) / 5).thenComparingInt(p -> (p.z() + 64) / 5 % 2 == 0 ? p.x() : -p.x()).thenComparingInt(Part::z);
    }

    /** Set when the walls stand; what the avatar cannot make yet is left out and put in later. */
    public static boolean late(Role r) {
        return switch (r) { case BED, TABLE, FURNACE, CHEST, BREW, ENCHANT, TORCH, LANTERN, DOOR, GATE, LAMP, BARREL, HAY, COMPOSTER, WATER -> true; default -> false; };
    }

    /** May the house stand without it for now? */
    public static boolean optional(Role r) { return switch (r) { case BED, BREW, ENCHANT, WINDOW, TORCH, LANTERN, LAMP, BARREL, HAY, COMPOSTER, WATER, GATE, SOIL -> true; default -> false; }; }
}
