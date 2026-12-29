package com.newuniverse.nusmp.labyrinth.mega.theme;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 7.80.0: lays a {@link ThemeDress} over ONE room, on its block list, before the room is placed. Rules: only the room's own wall stone and its own empty cells are touched (never a chest, a mechanism, a
 * light or a marker's surroundings), nothing stands within 5 blocks of a door or where less than 3 free blocks stay beside it, nothing hangs under row 16, and the 7 x 7 cut that follows the placing
 * removes whatever is left in a passage. Cost: once per room, at most {@link #MAX_CELLS} cells, nothing afterwards. Pure: no Minecraft type.
 */
final class ThemeDresser {
    static final byte AIR = 0, WALL = 1, OTHER = 2, LIGHT = 3;
    /** A larger room keeps its plain look (the largest room of today is 58,320 cells). */
    static final int MAX_CELLS = 250_000;
    static final int DOOR_FREE = 5, MARKER_FREE = 3, LANE = 16;
    private static final int[][] SIDES = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};

    final int sx, sy, sz, floor;
    final byte[] cells;
    private final boolean[] air;
    private final Map<Integer, String> out = new LinkedHashMap<>();

    /** @param floor the row of the floor blocks */
    ThemeDresser(int sx, int sy, int sz, int floor) {
        this.sx = sx;
        this.sy = sy;
        this.sz = sz;
        this.floor = floor;
        this.cells = new byte[sx * sy * sz];
        this.air = new boolean[cells.length];
    }

    int at(int x, int y, int z) { return (y * sz + z) * sx + x; }

    private boolean in(int x, int y, int z) { return x >= 0 && y >= 0 && z >= 0 && x < sx && y < sy && z < sz; }

    private boolean wall(int x, int y, int z) { return in(x, y, z) && cells[at(x, y, z)] == WALL; }

    /** An empty cell the room's own doors lead to, that may take a block. */
    private boolean open(int x, int y, int z) { return in(x, y, z) && air[at(x, y, z)] && cells[at(x, y, z)] == AIR; }

    /**
     * @param doors    the door sockets, {@code {x, y, z}}
     * @param markers  the cells of the generator's markers
     * @param ox       the world position of cell 0 (growth runs on from room to room)
     * @return cell index to block id
     */
    Map<Integer, String> dress(ThemeDress d, List<int[]> doors, List<int[]> markers, int ox, int oy, int oz, int seed) {
        flood(doors);
        for (int y = floor; y < sy; y++) for (int z = 0; z < sz; z++) for (int x = 0; x < sx; x++) {
            if (cells[at(x, y, z)] != WALL) continue;
            if (y == floor) {
                if (open(x, y + 1, z) && noise(ox + x, oy + y, oz + z, seed + 1, 3) > 1 - Math.pow(d.groundShare(), .62) * .62) out.put(at(x, y, z), d.ground());
            } else if ((open(x + 1, y, z) || open(x - 1, y, z) || open(x, y, z + 1) || open(x, y, z - 1)) && noise(ox + x, oy + y, oz + z, seed, 4) > .98 - Math.pow(d.veinShare(), .62) * .62) out.put(at(x, y, z), d.vein());
        }
        for (int z = 0; z < sz; z++) for (int x = 0; x < sx; x++) heap(d, x, z, doors, markers, ox, oz, seed);
        for (int y = LANE + 3; y < sy - 1; y++) for (int z = 0; z < sz; z++) for (int x = 0; x < sx; x++) {
            if (!open(x, y, z) || !wall(x, y + 1, z) || hash(ox + x, oy + y, oz + z, seed + 3) > d.hangShare()) continue;
            int n = Math.min(y - LANE, 2 + (int) (hash(oz + z, oy + y, ox + x, seed + 4) * (d.hangMax() - 1)));
            for (int k = 0; k < n && open(x, y - k, z); k++) out.put(at(x, y - k, z), k == n - 1 || !open(x, y - k - 1, z) ? d.tip() : d.rope());
        }
        for (int[] s : SIDES) crest(d, s[0], s[1]);
        return out;
    }

    private void flood(List<int[]> doors) {
        int[] stack = new int[cells.length];
        int n = 0;
        for (int[] c : doors) for (int a = -2; a <= 2; a++) for (int b = -2; b <= 2; b++) n = reach(c[0] + a, c[1], c[2] + b, stack, n);
        while (n > 0) {
            int i = stack[--n], x = i % sx, z = i / sx % sz, y = i / (sx * sz);
            for (int[] s : SIDES) n = reach(x + s[0], y, z + s[1], stack, n);
            n = reach(x, y + 1, z, stack, n);
            n = reach(x, y - 1, z, stack, n);
        }
    }

    private int reach(int x, int y, int z, int[] stack, int n) {
        if (x < 1 || z < 1 || x >= sx - 1 || z >= sz - 1 || y <= floor || y >= sy - 1) return n;
        int i = at(x, y, z);
        if (air[i] || cells[i] == WALL || cells[i] == OTHER) return n;
        air[i] = true;
        stack[n] = i;
        return n + 1;
    }

    private void heap(ThemeDress d, int x, int z, List<int[]> doors, List<int[]> markers, int ox, int oz, int seed) {
        int y = floor + 1, walls = 0;
        if (!open(x, y, z) || !wall(x, floor, z)) return;
        double n = noise(ox + x, 0, oz + z, seed + 2, 3);
        if (n <= 1 - Math.pow(d.heapShare(), .62) * .7) return;
        for (int[] c : doors) if (Math.abs(x - c[0]) <= DOOR_FREE && Math.abs(z - c[2]) <= DOOR_FREE) return;
        for (int[] c : markers) if (Math.abs(x - c[0]) <= MARKER_FREE && Math.abs(z - c[2]) <= MARKER_FREE) return;
        for (int[] s : SIDES) {
            if (!wall(x + s[0], y, z + s[1]) || !wall(x + s[0], y + 2, z + s[1])) continue;
            walls++;
            for (int k = 1; k <= 3; k++) if (!open(x - s[0] * k, y, z - s[1] * k) || !open(x - s[0] * k, y + 1, z - s[1] * k)) return;      // room to walk past
        }
        if (walls == 0) return;
        int tall = 1 + (n > .72 ? 1 : 0) + (walls > 1 ? 2 : 0);
        for (int k = 0; k < tall && open(x, y + k, z); k++) out.put(at(x, y + k, z), k == tall - 1 ? d.heapTop() : d.heapLow());
    }

    /** The theme's sign, one block proud of the wall and over head height, on the fullest stretch of this side of the room (none when no stretch holds four fifths of it). */
    private void crest(ThemeDress d, int a, int b) {
        List<String> rows = d.crest();
        int wide = rows.get(0).length(), span = a != 0 ? sz : sx, deep = a != 0 ? sx : sz, blocks = 0;
        for (String r : rows) for (int k = 0; k < wide; k++) if (r.charAt(k) != '.') blocks++;
        double best = -1;
        int bestDepth = 0, bestTop = 0, bestLeft = 0;
        for (int depth = 1; depth < 7 && depth < deep; depth++) for (int top = LANE + rows.size() - 1; top < 29; top++) for (int left = 2; left < span - 1 - wide; left++) {
            int good = 0, bad = 0;
            for (int r = 0; r < rows.size() && bad * 5 <= blocks; r++) for (int k = 0; k < wide; k++) {
                if (rows.get(r).charAt(k) == '.') continue;
                int x = a != 0 ? (a > 0 ? depth : sx - 1 - depth) : left + k, z = a != 0 ? left + k : (b > 0 ? depth : sz - 1 - depth), y = top - r;
                if (open(x, y, z) && !(in(x - a, y, z - b) && air[at(x - a, y, z - b)])) good++; else bad++;
            }
            if (bad * 5 > blocks) continue;
            double score = (double) good / blocks - Math.abs(left + wide / 2.0 - span / 2.0) * .004 - Math.abs(top - 23) * .003;
            if (score > best) { best = score; bestDepth = depth; bestTop = top; bestLeft = left; }
        }
        if (best < 0) return;
        for (int r = 0; r < rows.size(); r++) for (int k = 0; k < wide; k++) {
            char c = rows.get(r).charAt(k);
            int x = a != 0 ? (a > 0 ? bestDepth : sx - 1 - bestDepth) : bestLeft + k, z = a != 0 ? bestLeft + k : (b > 0 ? bestDepth : sz - 1 - bestDepth), y = bestTop - r;
            if (c != '.' && open(x, y, z)) out.put(at(x, y, z), c == 'o' ? d.crestGlow() : d.crestBody());
        }
    }

    /** 0..1, the same for the same cell. */
    static double hash(int x, int y, int z, int s) {
        int v = x * 73856093 ^ y * 19349663 ^ z * 83492791 ^ s * (int) 2654435761L;
        v = (v ^ v >>> 15) * 0x2C1B3C6D;
        v = (v ^ v >>> 12) * 0x297A2D39;
        return ((v ^ v >>> 15) & 0xFFFF) / 65535.0;
    }

    /** Smooth 0..1 noise in cells of c blocks: growth comes in patches, not as single spots. */
    static double noise(int x, int y, int z, int s, int c) {
        int ix = Math.floorDiv(x, c), iy = Math.floorDiv(y, c), iz = Math.floorDiv(z, c);
        double fx = ease(Math.floorMod(x, c) / (double) c), fy = ease(Math.floorMod(y, c) / (double) c), fz = ease(Math.floorMod(z, c) / (double) c), r = 0;
        for (int d = 0; d < 8; d++) {
            int dx = d & 1, dy = d >> 1 & 1, dz = d >> 2;
            r += (dx == 1 ? fx : 1 - fx) * (dy == 1 ? fy : 1 - fy) * (dz == 1 ? fz : 1 - fz) * hash(ix + dx, iy + dy, iz + dz, s);
        }
        return r;
    }

    private static double ease(double f) { return f * f * (3 - 2 * f); }
}
