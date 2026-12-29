package com.newuniverse.nusmp.elf.palace;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Why (5.48.0): the Shadow Palace of the Elf Reincarnation arc as pure geometry (no Minecraft types, so a test can prove it is bounded and sane before CI builds a game).
 * Ten spherical rooms laid out as the Tree of Life (sephirot) on the z = 0 plane, joined by the 22 canon paths as lift tubes, and an eleventh room, Da'at, that is built only when
 * the last stone arrives. Every cell is an absolute coordinate in the palace dimension, packed in one long ({@link #pack}). Rooms: inner radius {@link #INNER}, wall two blocks thick,
 * a floor disc at the bottom third. A tube leaves each room by a "port" on the floor ring (so a tube never opens at the middle of a floor), is {@link #TUBE_IN} blocks across inside and
 * walled to {@link #TUBE_WALL}; a lift (see {@link PalaceService}) carries a player along it, and the arrival pad in the far room is where they land.
 */
public final class PalacePlan {
    private PalacePlan() {}

    public static final int INNER = 18, OUTER = 20, FLOOR_DROP = 9, FLOOR_RADIUS = 15, PORT_RING = 11;
    public static final double TUBE_IN = 2.5, TUBE_WALL = 3.5;
    /** Most cells the whole palace may ever write; checked by a test. */
    public static final int MAX_CELLS = 400_000;

    public record Room(int index, String name, String sephirah, int x, int y) {
        public int floorY() { return y - FLOOR_DROP; }
    }

    /** Guardian rooms in the order of the design table (index 0 = Malkuth, the entrance, to 9 = Keter, the exit); index 10 = Da'at. */
    public static final List<Room> ROOMS = List.of(
            new Room(0, "Malkuth", "10", 0, 40), new Room(1, "Yesod", "9", 0, 90), new Room(2, "Hod", "8", -60, 120), new Room(3, "Netzach", "7", 60, 120),
            new Room(4, "Tiphereth", "6", 0, 150), new Room(5, "Gevurah", "5", -60, 190), new Room(6, "Chesed", "4", 60, 190), new Room(7, "Binah", "3", -60, 240),
            new Room(8, "Chokmah", "2", 60, 240), new Room(9, "Keter", "1", 0, 280), new Room(10, "Da'at", "11", 0, 215));
    public static final int DAAT = 10, KETER = 9;

    /** The twenty-two paths of the Tree (sephirah numbers 10 to 1 mapped to indexes 0 to 9). */
    static final int[][] PATHS = {
            {0, 1}, {1, 2}, {1, 3}, {2, 3}, {1, 4}, {2, 4}, {3, 4}, {2, 5}, {3, 6}, {4, 5}, {4, 6}, {5, 6}, {5, 7}, {6, 8}, {4, 7}, {4, 8}, {7, 8}, {7, 9}, {8, 9}, {4, 9},
            {0, 2}, {0, 3}};
    /** The two paths that exist only once Da'at has formed. */
    static final int[][] DAAT_PATHS = {{4, DAAT}, {DAAT, KETER}};

    /** A tube: its two ends (the ports, at floor level) and the rooms they belong to. */
    public record Tube(int a, int b, double ax, double ay, double az, double bx, double by, double bz) {}

    public record Layer(String block, long[] cells) {}

    /** The build in order (later layers win); {@code air} last carves the tubes. */
    public record Built(List<Layer> layers, List<Tube> tubes) {
        public long cells() { long n = 0; for (Layer l : layers) n += l.cells().length; return n; }
    }

    private static Built base, daat;

    public static synchronized Built base() { if (base == null) base = make(PATHS, ROOMS.size() - 1, false); return base; }

    public static synchronized Built daat() { if (daat == null) daat = make(DAAT_PATHS, ROOMS.size(), true); return daat; }

    public static long pack(int x, int y, int z) { return ((long) (x + 2048) << 24) | ((long) y << 12) | (long) (z + 2048); }
    public static int x(long p) { return (int) (p >> 24) - 2048; }
    public static int y(long p) { return (int) ((p >> 12) & 4095); }
    public static int z(long p) { return (int) (p & 4095) - 2048; }

    private static int degree(int room) {
        int n = 0;
        for (int[] p : PATHS) if (p[0] == room || p[1] == room) n++;
        for (int[] p : DAAT_PATHS) if (p[0] == room || p[1] == room) n++;
        return Math.max(1, n);
    }

    /** The port of a tube on a room's floor ring: ports are spread round the ring in the order the room's paths are listed. */
    static double[] port(int room, int slot) {
        Room r = ROOMS.get(room);
        double a = Math.PI * 2 * slot / degree(room) + 0.35;
        return new double[]{r.x() + Math.cos(a) * PORT_RING, r.floorY(), Math.sin(a) * PORT_RING};
    }

    private static int slot(int room, int[] path, boolean daatLayer) {
        int n = 0;
        for (int[] p : PATHS) { if (p == path) return n; if (p[0] == room || p[1] == room) n++; }
        for (int[] p : DAAT_PATHS) { if (p == path) return n; if (p[0] == room || p[1] == room) n++; }
        return n;
    }

    private static boolean insideRoom(int x, int y, int z, int rooms, double r) {
        for (int i = 0; i < rooms; i++) {
            Room q = ROOMS.get(i);
            double dx = x - q.x(), dy = y - q.y(), dz = z;
            if (dx * dx + dy * dy + dz * dz < r * r) return true;
        }
        return false;
    }

    private static Built make(int[][] paths, int roomCount, boolean daatLayer) {
        Grow shell = new Grow(), accent = new Grow(), floor = new Grow(), rune = new Grow(), wall = new Grow(), air = new Grow(), pedestal = new Grow();
        List<Tube> tubes = new ArrayList<>();
        int from = daatLayer ? DAAT : 0, to = daatLayer ? DAAT + 1 : roomCount;
        for (int i = from; i < to; i++) {
            Room r = ROOMS.get(i);
            for (int x = r.x() - OUTER; x <= r.x() + OUTER; x++) for (int y = r.y() - OUTER; y <= r.y() + OUTER; y++) for (int z = -OUTER; z <= OUTER; z++) {
                int d2 = (x - r.x()) * (x - r.x()) + (y - r.y()) * (y - r.y()) + z * z;
                if (d2 >= INNER * INNER && d2 <= OUTER * OUTER) ((x * 7 + y * 13 + z * 17) % 9 == 0 ? accent : shell).add(pack(x, y, z));
            }
            for (int x = r.x() - FLOOR_RADIUS; x <= r.x() + FLOOR_RADIUS; x++) for (int z = -FLOOR_RADIUS; z <= FLOOR_RADIUS; z++) {
                int dx = x - r.x(), d2 = dx * dx + z * z;
                if (d2 > FLOOR_RADIUS * FLOOR_RADIUS) continue;
                boolean ring = d2 >= 9 * 9 && d2 <= 10 * 10;
                (ring ? rune : floor).add(pack(x, r.floorY(), z));
            }
            if (i == DAAT) for (int y = 1; y <= 3; y++) for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) pedestal.add(pack(r.x() + dx, r.floorY() + y, dz));
        }
        for (int[] p : paths) {
            double[] a = port(p[0], slot(p[0], p, daatLayer)), b = port(p[1], slot(p[1], p, daatLayer));
            tubes.add(new Tube(p[0], p[1], a[0], a[1], a[2], b[0], b[1], b[2]));
            double dx = b[0] - a[0], dy = b[1] - a[1], dz = b[2] - a[2], len = Math.sqrt(dx * dx + dy * dy + dz * dz);
            Set<Long> seen = new HashSet<>();
            int steps = (int) Math.ceil(len);
            int rad = (int) Math.ceil(TUBE_WALL);
            for (int s = 0; s <= steps; s++) {
                double t = steps == 0 ? 0 : s / (double) steps, cx = a[0] + dx * t, cy = a[1] + dy * t, cz = a[2] + dz * t;
                for (int x = (int) Math.floor(cx) - rad; x <= (int) Math.ceil(cx) + rad; x++) for (int y = (int) Math.floor(cy) - rad; y <= (int) Math.ceil(cy) + rad; y++) for (int z = (int) Math.floor(cz) - rad; z <= (int) Math.ceil(cz) + rad; z++) {
                    long key = pack(x, y, z);
                    if (seen.contains(key)) continue;
                    double d = distToAxis(x, y, z, a, dx, dy, dz, len);
                    if (d > TUBE_WALL) continue;
                    seen.add(key);
                    if (d <= TUBE_IN) air.add(key);
                    else if (!insideRoom(x, y, z, ROOMS.size() - (daatLayer ? 0 : 1), INNER)) wall.add(key);
                }
            }
        }
        List<Layer> layers = new ArrayList<>();
        layers.add(new Layer("minecraft:polished_blackstone", shell.done()));
        layers.add(new Layer("minecraft:crying_obsidian", accent.done()));
        layers.add(new Layer("minecraft:blackstone", floor.done()));
        layers.add(new Layer("minecraft:amethyst_block", rune.done()));
        layers.add(new Layer("minecraft:polished_blackstone_bricks", wall.done()));
        layers.add(new Layer("minecraft:obsidian", pedestal.done()));
        layers.add(new Layer("minecraft:air", air.done()));
        return new Built(layers, tubes);
    }

    /** Distance from a cell to the tube's axis (segment A to A + (dx, dy, dz)). */
    static double distToAxis(double x, double y, double z, double[] a, double dx, double dy, double dz, double len) {
        if (len < 1e-9) return Math.sqrt((x - a[0]) * (x - a[0]) + (y - a[1]) * (y - a[1]) + (z - a[2]) * (z - a[2]));
        double t = ((x - a[0]) * dx + (y - a[1]) * dy + (z - a[2]) * dz) / (len * len);
        t = Math.max(0, Math.min(1, t));
        double px = a[0] + dx * t - x, py = a[1] + dy * t - y, pz = a[2] + dz * t - z;
        return Math.sqrt(px * px + py * py + pz * pz);
    }

    /** The room whose sphere holds this point, or -1. */
    public static int roomAt(double x, double y, double z, int rooms) {
        for (int i = 0; i < rooms && i < ROOMS.size(); i++) {
            Room q = ROOMS.get(i);
            double dx = x - q.x(), dy = y - q.y();
            if (dx * dx + dy * dy + z * z < (INNER - 1) * (INNER - 1)) return i;
        }
        return -1;
    }

    /** A growing list of packed cells. */
    private static final class Grow {
        private long[] a = new long[1024];
        private int n;
        void add(long v) { if (n == a.length) a = Arrays.copyOf(a, n * 2); a[n++] = v; }
        long[] done() { return Arrays.copyOf(a, n); }
    }
}
