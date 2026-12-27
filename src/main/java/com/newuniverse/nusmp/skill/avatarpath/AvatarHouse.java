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
 */
public final class AvatarHouse {
    private AvatarHouse() {}

    public static final int CABIN = 0, LONGHOUSE = 1, TOWER = 2, KEEP = 3, PAVILION = 4, STYLES = 5, MOST = 420;
    public static final String[] NAMES = {"cabin", "longhouse", "tower", "stone keep", "pavilion"};

    public enum Role { FLOOR, FRAME, WALL, ROOF, STAIR, SLAB, WINDOW, DOOR, TORCH, LANTERN, BED, TABLE, FURNACE, CHEST, BREW, ENCHANT, FENCE }

    /** One block; {@code face} is the way it looks (doors, beds, stairs, chests, wall torches). */
    public record Part(int x, int y, int z, Role role, Direction face) {}

    /** The half width and the depth of each style, for finding ground. */
    public static int half(int style) { return style == LONGHOUSE ? 5 : 4; }
    public static int depth(int style) { return style == LONGHOUSE ? 8 : style == TOWER ? 7 : 8; }

    private static final List<List<Part>> PLANS = new ArrayList<>();

    static { for (int s = 0; s < STYLES; s++) PLANS.add(List.copyOf(make(s))); }

    public static List<Part> plan(int style) { return PLANS.get(Math.floorMod(style, STYLES)); }

    public static Map<Role, Integer> bill(int style) {
        Map<Role, Integer> m = new EnumMap<>(Role.class);
        for (Part p : plan(style)) m.merge(p.role(), 1, Integer::sum);
        return m;
    }

    private static final class Draft {
        final Map<Long, Part> at = new java.util.LinkedHashMap<>();
        void put(int x, int y, int z, Role r, Direction f) { at.put((x + 64L) << 24 | (y + 64L) << 12 | (z + 64L), new Part(x, y, z, r, f)); }
        void put(int x, int y, int z, Role r) { put(x, y, z, r, Direction.NORTH); }
        void cut(int x, int y, int z) { at.remove((x + 64L) << 24 | (y + 64L) << 12 | (z + 64L)); }
    }

    private static List<Part> make(int style) {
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
        List<Part> out = new ArrayList<>(d.at.values());
        out.sort(Comparator.comparingInt((Part p) -> p.y() * 2 + (late(p.role()) ? 1 : 0)).thenComparingInt(Part::z).thenComparingInt(Part::x));
        List<Part> inside = out.stream().filter(p -> late(p.role())).toList();             // furniture and lights last, so nothing lacks its wall
        out.removeAll(inside);
        out.addAll(inside);
        return out;
    }

    /** Set when the walls stand; what the avatar cannot make yet is left out and put in later. */
    public static boolean late(Role r) {
        return switch (r) { case BED, TABLE, FURNACE, CHEST, BREW, ENCHANT, TORCH, LANTERN, DOOR -> true; default -> false; };
    }

    /** May the house stand without it for now? */
    public static boolean optional(Role r) { return r == Role.BED || r == Role.BREW || r == Role.ENCHANT || r == Role.WINDOW || r == Role.TORCH || r == Role.LANTERN; }
}
