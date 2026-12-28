package com.newuniverse.nusmp.skill.avatarpath;

import net.minecraft.core.Direction;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * The bases avatars build, block by block from the ground up. Five small houses; each has a bed, a crafting table, a furnace, two chests and lights, and room for a brewing stand
 * and an enchanting table. Coordinates: the door side is z = 0, the middle of the house is x = 0. At most {@link #MOST} blocks. No redstone, no moving parts, no creatures.
 * From {@link #HOMESTEAD} on the same five houses stand in a homestead: one plot of 21 x 18 with a stone footing, porch and chimney, two watered fields, a pen, a store shed, paths, lamps and a fence,
 * at most {@link #MOST_HOMESTEAD} parts. Six more designs ({@link #PAGODA} on) stand only in homesteads. The house comes first, so it can be lived in while the yard is still being laid out.
 */
public final class AvatarHouse {
    private AvatarHouse() {}

    public static final int CABIN = 0, LONGHOUSE = 1, TOWER = 2, KEEP = 3, PAVILION = 4, STYLES = 5, MOST = 420, HOMESTEAD = 5, MOST_HOMESTEAD = 1500;
    /** The designs one can ask for: the five and six more. A design in its homestead is saved as {@link #HOMESTEAD} + design, so new ones go to the end. */
    public static final int PAGODA = 5, WINDMILL = 6, LODGE = 7, STILTS = 8, BURROW = 9, TOWN = 10, KINDS = 11;
    public static final String[] NAMES = {"cabin", "longhouse", "tower", "stone keep", "pavilion", "cabin homestead", "longhouse homestead", "tower homestead", "stone keep homestead", "pavilion homestead",
            "pagoda homestead", "windmill homestead", "A-frame lodge homestead", "stilt house homestead", "burrow homestead", "town house homestead"};

    public enum Role { FLOOR, FRAME, WALL, ROOF, STAIR, SLAB, WINDOW, DOOR, TORCH, LANTERN, BED, TABLE, FURNACE, CHEST, BREW, ENCHANT, FENCE,
        /** The homesteads': a column to be levelled, yard ground, trodden path, field, water, stone footing, upright log, plot fence, gates, lamps, stores, chimney. */
        CLEAR, SOIL, PATH, FIELD, WATER, BASE, POST, RAIL, GATE, LAMP, BARREL, HAY, COMPOSTER, CHIMNEY, LADDER }

    /** One block; {@code face} is the way it looks (doors, beds, stairs, chests, wall torches). */
    public record Part(int x, int y, int z, Role role, Direction face) {}

    /** The half width and the depth of each style, for finding ground. */
    public static int half(int style) { return style >= HOMESTEAD ? 10 : style == LONGHOUSE ? 5 : 4; }
    public static int depth(int style) { return style >= HOMESTEAD ? 10 : style == TOWER ? 7 : 8; }
    /** How far its ground reaches before the door. */
    public static int front(int style) { return style >= HOMESTEAD ? 7 : 1; }
    /** The design in it, without the plot. */
    public static int house(int style) { return style >= HOMESTEAD ? style - HOMESTEAD : style; }
    /** The small house nearest to a design, for where there is no room for a homestead. */
    public static int small(int kind) { return switch (kind) { case PAGODA -> PAVILION; case WINDMILL -> TOWER; case TOWN -> LONGHOUSE; case LODGE, STILTS, BURROW -> CABIN; default -> kind; }; }
    /** The middle of the pen, for a homestead. */
    public static final int PEN_X = -6, PEN_Z = -4;

    private static final List<List<Part>> PLANS = new ArrayList<>();

    private static final int[] LIVED_IN = new int[HOMESTEAD + KINDS];

    static {
        for (int s = 0; s < STYLES; s++) { PLANS.add(List.copyOf(sorted(make(s)))); LIVED_IN[s] = PLANS.get(s).size(); }
        for (int s = 0; s < STYLES; s++) PLANS.add(List.copyOf(homestead(s)));
        for (int k = STYLES; k < KINDS; k++) PLANS.add(List.copyOf(plot(design(k), HOMESTEAD + k)));
    }

    public static List<Part> plan(int style) { return PLANS.get(Math.floorMod(style, PLANS.size())); }

    /** How many parts must stand before it is lived in: the whole small house, or the house of a homestead. */
    public static int core(int style) { return LIVED_IN[Math.floorMod(style, LIVED_IN.length)]; }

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
        return plot(h, style + HOMESTEAD);
    }

    /** The yard round a finished house. */
    private static List<Part> plot(Draft h, int slot) {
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
        y.at.keySet().removeAll(h.at.keySet());                                      // a deck or a stair may reach into the yard
        List<Part> yard = new ArrayList<>(y.at.values());
        yard.sort(Comparator.comparingInt((Part p) -> p.y() * 2 + (p.role() == Role.LAMP ? 20 : late(p.role()) ? 10 : 0)).thenComparing(walk()));

        List<Part> out = new ArrayList<>();
        for (int x = -w; x <= w; x++) for (int z = z0; z <= z1; z++) out.add(new Part(x, 1, z, Role.CLEAR, Direction.NORTH));
        out.sort(walk());
        out.addAll(house);
        LIVED_IN[slot] = out.size();
        out.addAll(yard);
        return out;
    }

    // ------------------------------------------------------------------ six more designs
    private static Draft design(int kind) {
        Draft d = new Draft();
        switch (kind) {
            case PAGODA -> pagoda(d);
            case WINDMILL -> windmill(d);
            case LODGE -> lodge(d);
            case STILTS -> stilts(d);
            case BURROW -> burrow(d);
            default -> town(d);
        }
        return d;
    }

    /** Four walls with posts at the corners; {@code cut} takes the corners off. */
    private static void walls(Draft d, int hw, int z0, int z1, int y0, int y1, Role wall, boolean cut) {
        for (int y = y0; y <= y1; y++) for (int x = -hw; x <= hw; x++) for (int z = z0; z <= z1; z++) {
            boolean side = Math.abs(x) == hw, end = z == z0 || z == z1;
            if (side && end) { if (!cut) d.put(x, y, z, Role.FRAME); }
            else if (side || end) d.put(x, y, z, wall);
        }
    }

    private static void floor(Draft d, int hw, int z0, int z1, int y, Role r) { for (int x = -hw; x <= hw; x++) for (int z = z0; z <= z1; z++) d.put(x, y, z, r); }

    /** A hipped roof from its eave inwards, {@code steps} rings; the corners of the eave curl up when asked. */
    private static void hip(Draft d, int hw, int z0, int z1, int y, int steps, boolean curl) {
        if (curl) for (int x : new int[]{-hw, hw}) for (int z : new int[]{z0, z1}) d.put(x, y + 1, z, Role.SLAB);
        for (int n = 0; n < steps && hw >= 0 && z0 <= z1; n++, hw--, z0++, z1--, y++)
            for (int x = -hw; x <= hw; x++) for (int z = z0; z <= z1; z++) {
                boolean north = z == z0, south = z == z1;
                if (Math.abs(x) != hw && !north && !south) continue;
                if (hw == 0 || z0 == z1) d.put(x, y, z, Role.SLAB);
                else d.put(x, y, z, Role.STAIR, north ? Direction.SOUTH : south ? Direction.NORTH : x < 0 ? Direction.EAST : Direction.WEST);
            }
    }

    /** What every house has inside, on the floor {@code f}. */
    private static void inside(Draft d, int hw, int z0, int back, int f) {
        int far = back - 1, wide = hw - 1, first = z0 + 1;
        d.cut(0, f + 2, z0);
        d.put(0, f + 1, z0, Role.DOOR, Direction.SOUTH);
        d.put(-wide, f + 1, far - 1, Role.BED, Direction.SOUTH);
        d.put(wide, f + 1, far, Role.CHEST, Direction.NORTH);
        d.put(wide - 1, f + 1, far, Role.CHEST, Direction.NORTH);
        d.put(wide, f + 1, first, Role.TABLE);
        d.put(wide, f + 1, first + 1, Role.FURNACE, Direction.WEST);
        d.put(-wide, f + 1, first, Role.BREW);
        d.put(0, f + 1, far, Role.ENCHANT);
        for (int x : new int[]{-1, 1}) d.put(x, f + 2, z0 - 1, Role.TORCH, Direction.NORTH);
        d.put(-wide, f + 2, 3, Role.TORCH, Direction.EAST);
        d.put(wide, f + 2, 4, Role.TORCH, Direction.WEST);
    }

    /** A ladder between bed and door up through the floor {@code top}, on a post of its own, and a light up there. */
    private static void ladder(Draft d, int top, int light, int wall) {
        for (int y = 1; y <= top; y++) {
            if (y < top) d.put(-1, y, 6, Role.POST);
            d.put(-1, y, 5, Role.LADDER, Direction.NORTH);
        }
        d.put(wall + 1, light, 3, Role.TORCH, Direction.EAST);
    }

    /** Two roofs, one above the other, with curled corners and a veranda of slim posts. */
    private static void pagoda(Draft d) {
        floor(d, 4, -1, 8, 0, Role.BASE);
        floor(d, 3, 0, 7, 0, Role.FLOOR);
        walls(d, 3, 0, 7, 1, 3, Role.WALL, false);
        for (int z : new int[]{2, 5}) for (int x : new int[]{-3, 3}) d.put(x, 2, z, Role.WINDOW);
        for (int x : new int[]{-2, 2}) d.put(x, 2, 0, Role.WINDOW);
        for (int x : new int[]{-4, 4}) for (int z : new int[]{-1, 8}) for (int y = 1; y <= 3; y++) d.put(x, y, z, Role.FENCE);
        floor(d, 3, 0, 7, 4, Role.FLOOR);
        hip(d, 4, -1, 8, 4, 2, true);
        walls(d, 2, 1, 6, 5, 7, Role.WALL, false);
        for (int x : new int[]{-2, 2}) for (int z : new int[]{3, 4}) d.put(x, 6, z, Role.WINDOW);
        for (int z : new int[]{1, 6}) d.put(0, 6, z, Role.WINDOW);
        hip(d, 3, 0, 7, 8, 4, true);
        for (int y = 12; y <= 13; y++) d.put(0, y, 3, Role.FENCE);
        d.put(0, 11, 3, Role.ROOF);
        inside(d, 3, 0, 7, 0);
        ladder(d, 4, 7, -2);
    }

    /** A round stone foot, a slimmer top and four sails that stand still. */
    private static void windmill(Draft d) {
        floor(d, 3, 0, 7, 0, Role.FLOOR);
        walls(d, 3, 0, 7, 1, 3, Role.BASE, true);
        walls(d, 3, 0, 7, 4, 4, Role.WALL, true);
        for (int z : new int[]{2, 5}) for (int x : new int[]{-3, 3}) d.put(x, 2, z, Role.WINDOW);
        for (int x : new int[]{-2, 2}) d.put(x, 2, 0, Role.WINDOW);
        floor(d, 2, 1, 6, 5, Role.FLOOR);
        for (int x = -3; x <= 3; x++) for (int z = 0; z <= 7; z++) {
            boolean side = Math.abs(x) == 3, end = z == 0 || z == 7;
            if (side != end) d.put(x, 5, z, Role.STAIR, z == 0 ? Direction.SOUTH : z == 7 ? Direction.NORTH : x < 0 ? Direction.EAST : Direction.WEST);
        }
        walls(d, 2, 1, 6, 6, 10, Role.WALL, false);
        for (int x : new int[]{-2, 2}) d.put(x, 7, 3, Role.WINDOW);
        d.put(0, 7, 6, Role.WINDOW);
        hip(d, 3, 0, 7, 11, 4, false);
        d.put(0, 9, 0, Role.POST);                                                   // the axle
        d.put(0, 9, -1, Role.POST);
        for (int k = 1; k <= 5; k++) {                                               // a spar and its lattice on every arm
            d.put(0, 9 + k, -1, Role.RAIL); d.put(k, 9, -1, Role.RAIL); d.put(0, 9 - k, -1, Role.RAIL); d.put(-k, 9, -1, Role.RAIL);
            if (k > 1) { d.put(1, 9 + k, -1, Role.RAIL); d.put(k, 8, -1, Role.RAIL); d.put(-1, 9 - k, -1, Role.RAIL); d.put(-k, 10, -1, Role.RAIL); }
        }
        inside(d, 3, 0, 7, 0);
        ladder(d, 5, 8, -2);
    }

    /** A steep roof down to the ground and a front of glass. */
    private static void lodge(Draft d) {
        floor(d, 4, 0, 7, 0, Role.FLOOR);
        for (int k = 0; k < 4; k++) for (int z = -1; z <= 8; z++) for (int m : new int[]{-1, 1}) {
            int x = m * (4 - k), y = 2 * k + 1;
            d.put(x, y, z, Role.ROOF);
            d.put(x, y + 1, z, Role.STAIR, m < 0 ? Direction.EAST : Direction.WEST);
        }
        for (int z = -1; z <= 8; z++) { d.put(0, 8, z, Role.ROOF); d.put(0, 9, z, Role.SLAB); }
        for (int z : new int[]{0, 7}) for (int y = 1; y <= 7; y++) {
            int in = 3 - (y - 1) / 2;
            for (int x = -in; x <= in; x++) d.put(x, y, z, y == 4 ? Role.FRAME : y > 4 || Math.abs(x) == 2 && y == 2 ? Role.WINDOW : Role.WALL);
        }
        for (int y = 1; y <= 10; y++) d.put(4, y, 2, Role.CHIMNEY);
        inside(d, 3, 0, 7, 0);
        d.cut(-2, 2, 3); d.cut(2, 2, 4);
        d.put(0, 3, 6, Role.TORCH, Direction.NORTH);
        for (int x : new int[]{-1, 1}) d.put(x, 1, -2, Role.LAMP);
    }

    /** Up on logs, with a stair to the front, a deck all round and store room below. */
    private static void stilts(Draft d) {
        for (int x : new int[]{-4, 4}) for (int z : new int[]{-2, 3, 8}) for (int y = 0; y <= 2; y++) d.put(x, y, z, y == 0 ? Role.BASE : Role.POST);
        floor(d, 4, -2, 8, 3, Role.FLOOR);
        for (int x = -4; x <= 4; x++) for (int z = -2; z <= 8; z++) if ((Math.abs(x) == 4 || z == -2 || z == 8) && (x != 0 || z != -2)) d.put(x, 4, z, Role.FENCE);
        for (int k = 0; k < 3; k++) {
            d.put(0, k + 1, k - 5, Role.STAIR, Direction.SOUTH);
            for (int y = 0; y <= k; y++) d.put(0, y, k - 5, Role.BASE);
        }
        walls(d, 3, 0, 7, 4, 6, Role.WALL, false);
        for (int z : new int[]{2, 5}) for (int x : new int[]{-3, 3}) d.put(x, 5, z, Role.WINDOW);
        for (int x : new int[]{-2, 2}) d.put(x, 5, 0, Role.WINDOW);
        d.put(0, 5, 7, Role.WINDOW);
        gable(d, 4, -1, 8, 6, 0, 7);
        inside(d, 3, 0, 7, 3);
        for (int x : new int[]{-4, 4}) d.put(x, 5, -2, Role.LAMP);
    }

    /** A gabled roof: eave at {@code hw}, from z0 to z1, its end walls at w0 and w1. */
    private static void gable(Draft d, int hw, int z0, int z1, int y, int w0, int w1) {
        for (int k = 0; k <= hw; k++) {
            int x = hw - k;
            for (int z = z0; z <= z1; z++) {
                if (x == 0) { d.put(0, y + k, z, Role.SLAB); continue; }
                d.put(x, y + k, z, Role.STAIR, Direction.WEST);
                d.put(-x, y + k, z, Role.STAIR, Direction.EAST);
            }
            if (k > 0) for (int in = -x + 1; in < x; in++) for (int z : new int[]{w0, w1}) d.put(in, y + k, z, in == 0 && k == 1 ? Role.WINDOW : Role.WALL);
        }
    }

    /** A home under a hill of its own: earth on top, wood inside, a wooden front with a round face. */
    private static void burrow(Draft d) {
        floor(d, 4, 0, 8, 0, Role.FLOOR);
        for (int x = -5; x <= 5; x++) for (int z = 0; z <= 9; z++) for (int y = 1; y <= 6; y++) {
            if (!hill(x, y, z)) continue;
            if (z == 0) { double far = Math.sqrt(x * x + (y - 1.5) * (y - 1.5)); d.put(x, y, z, far > 3.6 ? Role.SOIL : far > 2.4 ? Role.FRAME : Role.WALL); }
            else if (!room(x, y, z)) {
                boolean lined = room(x - 1, y, z) || room(x + 1, y, z) || room(x, y - 1, z) || room(x, y, z - 1);
                boolean under = hill(x - 1, y, z) && hill(x + 1, y, z) && hill(x, y + 1, z) && hill(x, y, z + 1);
                d.put(x, y, z, lined && under ? Role.WALL : Role.SOIL);
            }
        }
        inside(d, 3, 0, 7, 0);
        for (int x : new int[]{-2, 2}) d.put(x, 2, 0, Role.WINDOW);
        for (int x = -1; x <= 1; x++) d.put(x, 3, -1, Role.SLAB);
        for (int y = 4; y <= 8; y++) d.put(3, y, 3, Role.CHIMNEY);
        d.cut(-2, 2, 3); d.cut(2, 2, 4);
        d.put(-3, 2, 3, Role.TORCH, Direction.EAST);
        d.put(3, 2, 3, Role.TORCH, Direction.WEST);
    }
    private static boolean hill(int x, int y, int z) { return round(x / 5.4, y / 6.2, (z - 3) / 5.9); }
    private static boolean room(int x, int y, int z) { return z > 0 && y > 0 && round(x / 3.9, y / 3.9, (z - 3) / 4.6); }
    private static boolean round(double a, double b, double c) { return a * a + b * b + (c > 0 ? c * c : 0) <= 1; }

    /** A stone ground floor, a timbered floor that leans out over it, and a high gable. */
    private static void town(Draft d) {
        floor(d, 3, 0, 7, 0, Role.BASE);
        for (int x = -2; x <= 2; x++) for (int z = 1; z <= 6; z++) d.put(x, 0, z, Role.FLOOR);
        walls(d, 3, 0, 7, 1, 3, Role.BASE, false);
        for (int z : new int[]{2, 5}) for (int x : new int[]{-3, 3}) d.put(x, 2, z, Role.WINDOW);
        for (int x : new int[]{-2, 2}) d.put(x, 2, 0, Role.WINDOW);
        floor(d, 4, -1, 8, 4, Role.FRAME);
        for (int x = -3; x <= 3; x++) for (int z = 0; z <= 7; z++) d.put(x, 4, z, Role.FLOOR);
        walls(d, 4, -1, 8, 5, 7, Role.WALL, false);
        for (int y = 5; y <= 7; y++) {
            for (int x : new int[]{-4, 4}) for (int z : new int[]{2, 5}) d.put(x, y, z, Role.FRAME);
            for (int z : new int[]{-1, 8}) for (int x : new int[]{-2, 2}) d.put(x, y, z, Role.FRAME);
        }
        for (int x : new int[]{-4, 4}) for (int z : new int[]{3, 4}) d.put(x, 6, z, Role.WINDOW);
        for (int z : new int[]{-1, 8}) for (int x = -1; x <= 1; x++) d.put(x, 6, z, Role.WINDOW);
        gable(d, 5, -2, 9, 7, -1, 8);
        for (int y = 0; y <= 14; y++) d.put(4, y, 1, Role.CHIMNEY);
        inside(d, 3, 0, 7, 0);
        ladder(d, 4, 7, -4);
    }

    /** Over wide ground in bands of five, there and back, so the builder walks little. */
    private static Comparator<Part> walk() {
        return Comparator.comparingInt((Part p) -> (p.z() + 64) / 5).thenComparingInt(p -> (p.z() + 64) / 5 % 2 == 0 ? p.x() : -p.x()).thenComparingInt(Part::z);
    }

    /** Set when the walls stand; what the avatar cannot make yet is left out and put in later. */
    public static boolean late(Role r) {
        return switch (r) { case BED, TABLE, FURNACE, CHEST, BREW, ENCHANT, TORCH, LANTERN, DOOR, GATE, LAMP, BARREL, HAY, COMPOSTER, WATER, LADDER -> true; default -> false; };
    }

    /** May the house stand without it for now? */
    public static boolean optional(Role r) { return switch (r) { case BED, BREW, ENCHANT, WINDOW, TORCH, LANTERN, LAMP, BARREL, HAY, COMPOSTER, WATER, GATE, SOIL, LADDER -> true; default -> false; }; }
}
