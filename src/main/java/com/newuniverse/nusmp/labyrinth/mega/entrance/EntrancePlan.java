package com.newuniverse.nusmp.labyrinth.mega.entrance;

import java.util.Random;

/**
 * 7.73.0: the dungeon's landmark entrance as numbers (the drawing {@code tools/entrance_ui/draft.py} the owner chose, turned into blocks): a round plaza, a sunken stairway with one round gate lying at its
 * foot, eight claws bending over it (two broken) and a broken crown floating above. Pure (no Minecraft types), so it is unit tested; computed once, about 750 kB, on the server only.
 * Measured from the anchor: x east, z south, y 0 = the first free block over the middle of the plaza (which is the open shaft).
 */
public final class EntrancePlan {
    private EntrancePlan() {}

    /** What a cell holds; 0 = the world is left alone. The blocks themselves are in {@link EntranceBuilder}, in this order. */
    public static final byte NONE = 0, AIR = 1, STONE = 2, CRACKED = 3, MOSSY = 4, SLATE = 5, BLACK = 6, POLISHED = 7, GOLD = 8, EMBER = 9, CYAN = 10, STRIP = 11, GATE = 12, HEART = 13, SLAB = 14, BLACK_SLAB = 15, LIGHT = 16;
    public static final int REACH = 43, DEPTH = 34, BOTTOM = -DEPTH - 2, TOP = 62, FLOOR = -DEPTH - 1, PLAZA = 34, SHAFT = 15, WALL = 18, SIZE = 2 * REACH + 1;
    /** Where somebody is led to on the plaza (between two claws, beside the top of the stairs), and where somebody who comes home stands: beside the gate, not in it. */
    public static final int[] DOOR = {19, 0, 9}, BACK = {-9, FLOOR + 1, 0};
    private static final int HIGH = TOP - BOTTOM + 1;

    private static final class Holder { static final byte[] CELLS = make(); }

    private static int index(int x, int y, int z) { return ((x + REACH) * SIZE + z + REACH) * HIGH + y - BOTTOM; }

    public static boolean inBox(int x, int y, int z) { return Math.abs(x) <= REACH && Math.abs(z) <= REACH && y >= BOTTOM && y <= TOP; }

    public static byte at(int x, int y, int z) { return inBox(x, y, z) ? Holder.CELLS[index(x, y, z)] : NONE; }

    /** Belongs to everyone: the air over the plaza and in the shaft too, so nobody can wall the gate in. The land under and around it is free. */
    public static boolean holds(int x, int y, int z) {
        if (!inBox(x, y, z)) return false;
        int r2 = x * x + z * z;
        return r2 < (y < -1 ? WALL * WALL : PLAZA * PLAZA) || at(x, y, z) != NONE;
    }

    private static byte[] make() {
        byte[] g = new byte[SIZE * SIZE * HIGH];
        Random rng = new Random(7);
        for (int x = -REACH; x <= REACH; x++) for (int z = -REACH; z <= REACH; z++) {
            double r = Math.hypot(x, z), a = (Math.atan2(z, x) + 2 * Math.PI) % (2 * Math.PI), pave = rng.nextDouble();
            if (r >= PLAZA) continue;
            for (int y = 0; y <= TOP; y++) g[index(x, y, z)] = AIR;
            if (r >= SHAFT) {                                                       // three rings of paving, a gold line, eight rune lines
                byte b = r < 20 ? pave < .25 ? POLISHED : SLATE : r < 27 ? pave < .25 ? CRACKED : POLISHED : pave > .86 ? MOSSY : pave < .25 ? STONE : CRACKED;
                if (r >= 19.5 && r < 20.5) b = GOLD;
                double line = Math.abs((a % (Math.PI / 4) + Math.PI / 8) % (Math.PI / 4) - Math.PI / 8) * r;
                if (line < .8 && r > SHAFT && r < 27) b = CYAN;
                g[index(x, -1, z)] = b;
            }
            if (r >= WALL) continue;
            for (int y = BOTTOM; y < 0; y++) {
                int down = -1 - y;
                byte b;
                if (y == BOTTOM) b = SLATE;
                else if (r >= SHAFT) b = y == -1 ? g[index(x, y, z)] : down % 9 == 0 ? GOLD : r < SHAFT + 1 && (a * 8 / Math.PI + y * .35 + 40) % 2 < .42 && down % 9 > 1 ? STRIP : SLATE;
                else if (y == FLOOR) b = r < 7 ? x == 0 && z == 0 ? HEART : GATE : r < 8.2 ? GOLD : POLISHED;
                else b = lamp(x, z) && down % 6 == 3 && down < 30 ? LIGHT : AIR;       // lights nobody sees or touches, off the stairs and off the floor (BACK is there)
                g[index(x, y, z)] = b;
            }
            if (r >= 10.5 && r < SHAFT) for (int turn = 0; turn < 2; turn++) {       // two turns of stairs, half a block a step: nobody has to jump
                double top = -(turn + a / (2 * Math.PI)) * DEPTH / 2;
                int y = (int) Math.floor(top);
                for (int d = 0; d < 3; d++) if (y - 1 - d > FLOOR) g[index(x, y - 1 - d, z)] = r < 11.5 ? (y - 1 - d) % 2 == 0 ? BLACK : GOLD : POLISHED;
                if (top - y >= .5) g[index(x, y, z)] = r < 11.5 ? BLACK_SLAB : SLAB;
            }
        }
        for (int k = 0; k < 8; k++) claw(g, rng, k * Math.PI / 4, k == 6 ? .42 : k == 3 ? .66 : 1);
        crown(g);
        return g;
    }

    private static boolean lamp(int x, int z) { return x == 0 && Math.abs(z) == 9 || z == 0 && Math.abs(x) == 9 || Math.abs(x) == 6 && Math.abs(z) == 6; }

    private static double[] on(double ang, double t) {
        double rad = 27 + 8 * Math.sin(Math.PI * Math.min(1, t * 1.15)) - 17 * Math.pow(t, 2.4);
        return new double[]{rad * Math.cos(ang), 46 * Math.pow(t, .92) - 1, rad * Math.sin(ang)};
    }

    private static void claw(byte[] g, Random rng, double ang, double end) {
        for (double t = 0; t < end; t += .012) {
            double s = t;
            ball(g, on(ang, t), 3.5 * Math.pow(1 - t, .8) + .8, (x, y, z) -> s > .93 ? GOLD : Math.floorMod(x * 7 + y * 3 + z * 5, 23) == 0 ? EMBER : Math.floorMod(x + Math.floorDiv(y, 3) + z, 4) != 0 ? BLACK : SLATE);
        }
        for (double t : new double[]{.16, .2, .52, .74}) {                          // thin gold rings, one block high
            if (t > end) continue;
            double[] p = on(ang, t);
            double size = 3.5 * Math.pow(1 - t, .8) + 1.5;
            for (int x = (int) p[0] - 7; x <= p[0] + 7; x++) for (int z = (int) p[2] - 7; z <= p[2] + 7; z++)
                if (Math.hypot(x - p[0], z - p[2]) <= size) put(g, x, (int) Math.floor(p[1]), z, GOLD);
        }
        for (int i = 0; end < 1 && i < 26; i++) {                                   // what broke off lies behind it
            double q = 33 + rng.nextDouble() * 8, b = ang + rng.nextGaussian() * .14;
            ball(g, new double[]{q * Math.cos(b), 0, q * Math.sin(b)}, .6 + rng.nextDouble() * 1.3, (x, y, z) -> Math.floorMod(x + z, 3) != 0 ? BLACK : SLATE);
        }
    }

    private static void crown(byte[] g) {
        for (int x = -19; x <= 19; x++) for (int z = -19; z <= 19; z++) {
            double r = Math.hypot(x, z), a = (Math.atan2(z, x) + 2 * Math.PI) % (2 * Math.PI), seg = a * 12 / (2 * Math.PI) % 1, lift = 2.2 * Math.sin(a + .6);
            int part = (int) (a * 12 / (2 * Math.PI));
            if (r < 14 || r >= 18.5 || seg <= .13 || part == 9) continue;
            for (int y = 49; y <= 61; y++) if (Math.abs(y - 54 - lift - (part % 3 - 1) * .7) < 1.7) put(g, x, y, z, Math.abs(seg - .56) < .13 && Math.abs(y - 54 - lift) < 1.6 ? CYAN : r > 17.4 ? GOLD : BLACK);
        }
    }

    private interface Paint { byte at(int x, int y, int z); }

    private static void put(byte[] g, int x, int y, int z, byte b) { if (inBox(x, y, z)) g[index(x, y, z)] = b; }

    private static void ball(byte[] g, double[] p, double r, Paint paint) {
        for (int x = (int) Math.floor(p[0] - r); x <= p[0] + r; x++) for (int y = Math.max(-2, (int) Math.floor(p[1] - r)); y <= p[1] + r; y++) for (int z = (int) Math.floor(p[2] - r); z <= p[2] + r; z++)
            if ((x - p[0]) * (x - p[0]) + (y - p[1]) * (y - p[1]) + (z - p[2]) * (z - p[2]) <= r * r) put(g, x, y, z, paint.at(x, y, z));
    }
}
