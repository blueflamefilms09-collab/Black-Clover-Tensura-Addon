package com.newuniverse.nusmp.wizard.tower;

import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.GZIPInputStream;

/**
 * 7.26.0: the great Grimoire Tower as data: every block of it, read once from {@code wizard_tower/tower.bin} (made by {@code docs/owner/wizard_tower_pack/blueprints/make_buildings.py game}).
 * Pure (no Minecraft types), so it is unit tested. Everything is measured from the tower's anchor: x east, z south, y 0 = the first free block over the ground, in the middle of the hall.
 * The numbers below are the script's own; {@code TowerPlanTest} checks them against the file.
 */
public final class TowerPlan {
    public static final String FILE = "/data/anime_multiverse/wizard_tower/tower.bin", FLOATING_LIGHT = "minecraft:light[level=13]", CHEST = "minecraft:chest[facing=south]";
    /** Where feet stand in the hall, on the wizard's platform and in the star room; how far the hall, the held ground and the road reach. */
    public static final int HALL = 6, PLATFORM = HALL + 4, STAR = 95, HALL_RADIUS = 23, HELD_RADIUS = 55, ROAD_END = 94;
    public static final int[] WIZARD = {0, PLATFORM, -19}, SECRET = {0, STAR, -27};

    /** The way in, from the road's end to the hall, and the places where a visiting mage stops to read. Way back: the same, turned round. */
    public static final int[][] ROAD = {{0, 0, 88}, {1, 0, 70}, {-1, 0, 53}, {0, HALL, 33}, {0, HALL, 21}},
            READING_SPOTS = {{-12, HALL, 5}, {12, HALL, 5}, {-7, HALL, 12}, {7, HALL, 12}, {21, HALL, 4}, {-21, HALL, -4}, {17, HALL, -13}, {-16, HALL, -14}};

    /** One cell of a column: how high, and the number of its block in {@link #names} (0 = leave the world alone). */
    public interface Cell { void at(int y, int id); }

    private static final class Holder { static final TowerPlan PLAN = read(FILE); }

    public static TowerPlan get() { return Holder.PLAN; }

    public final int x0, y0, z0, x1, y1, z1;
    public final List<String> names;
    private final int sizeZ;
    /** Runs of (count, number), bottom to top, column after column; {@code start}: where each column begins. */
    private final byte[] runs;
    private final int[] start;

    private TowerPlan(int x0, int y0, int z0, int sx, int sy, int sz, List<String> names, byte[] runs) {
        this.x0 = x0; this.y0 = y0; this.z0 = z0;
        x1 = x0 + sx - 1; y1 = y0 + sy - 1; z1 = z0 + sz - 1;
        this.names = List.copyOf(names);
        this.runs = runs;
        sizeZ = sz;
        start = new int[sx * sz];
        for (int c = 0, at = 0; c < start.length; c++) {
            start[c] = at;
            for (int y = 0; y < sy; at += 2) y += runs[at] & 255;
        }
    }

    /** Any building written by the script in this form (the exam's coliseum too). */
    public static TowerPlan read(String file) {
        try (InputStream raw = TowerPlan.class.getResourceAsStream(file)) {
            if (raw == null) throw new IOException("not in the build");
            DataInputStream in = new DataInputStream(new GZIPInputStream(raw));
            int[] h = new int[6];
            for (int i = 0; i < 6; i++) h[i] = in.readShort();
            List<String> names = new ArrayList<>();
            for (int n = in.readUnsignedByte(); n > 0; n--) names.add(new String(in.readNBytes(in.readUnsignedShort()), StandardCharsets.UTF_8));
            return new TowerPlan(h[0], h[1], h[2], h[3], h[4], h[5], names, in.readAllBytes());
        } catch (IOException e) {
            throw new IllegalStateException("The building plan " + file + " cannot be read", e);
        }
    }

    public boolean inBox(int x, int y, int z) { return x >= x0 && x <= x1 && y >= y0 && y <= y1 && z >= z0 && z <= z1; }

    /** Every cell of one column, bottom to top. */
    public void column(int x, int z, Cell cell) {
        if (!inBox(x, 0, z)) return;
        for (int y = y0, at = start[(x - x0) * sizeZ + z - z0]; y <= y1; at += 2)
            for (int n = runs[at] & 255, id = runs[at + 1] & 255; n > 0; n--) cell.at(y++, id);
    }

    public int id(int x, int y, int z) {
        if (!inBox(x, y, z)) return 0;
        int at = start[(x - x0) * sizeZ + z - z0];
        for (int top = y0 + (runs[at] & 255); y >= top; top += runs[at] & 255) at += 2;
        return runs[at + 1] & 255;
    }

    public String name(int x, int y, int z) { return names.get(id(x, y, z)); }

    /** Is this part of the tower: its blocks, and everything within the ring wall? The land beside the road is free. */
    public boolean holds(int x, int y, int z) { return inBox(x, y, z) && (x * x + z * z <= HELD_RADIUS * HELD_RADIUS || id(x, y, z) != 0); }

    public static boolean inHall(double x, double y, double z) { return y >= HALL - 1 && y <= HALL + 9 && x * x + z * z <= HALL_RADIUS * HALL_RADIUS; }

    /** At the top of the stairway, in front of the wizard. */
    public static boolean onPlatform(double x, double y, double z) { return y >= PLATFORM - 1 && y <= PLATFORM + 3 && Math.abs(x) <= 9.5 && z <= -14 && z >= -HALL_RADIUS; }

    /** The floating candles of the hall and the shaft, {x, y, z} each. The light under the secret's shelf is not one of them. */
    public List<int[]> candles() {
        List<int[]> out = new ArrayList<>();
        int light = names.indexOf(FLOATING_LIGHT);
        for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++) {
            int cx = x, cz = z;
            column(x, z, (y, id) -> { if (id == light && y < STAR) out.add(new int[]{cx, y, cz}); });
        }
        return out;
    }

    /** The height of the ground a tower stands on, from the land around it: the middle one of the heights, never under the sea, never so high that the spire leaves the world. */
    public static int ground(int[] heights, int seaLevel, int worldTop) {
        int[] h = heights.clone();
        java.util.Arrays.sort(h);
        return Math.max(seaLevel + 1, Math.min(h[h.length / 2], worldTop - 145));
    }
}
