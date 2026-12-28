package com.newuniverse.nusmp.wizard.tower;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

/**
 * Why: inside, the great tower was lit by its floating candles only, so its hall and galleries were nearly black (light 1 to 5). These are the places for invisible light blocks: walked over once, every
 * place a player can stand on is brought to light {@link #WANTED} or more. Pure (no Minecraft types), unit tested; {@link TowerBuilder#light} puts them into the world.
 */
public final class TowerGlow {
    private TowerGlow() {}

    public static final int WANTED = 10, REACH = 27, TOP = TowerPlan.STAR + 2;
    private static final int PAD = 4, SIZE = 2 * (REACH + PAD) + 1, LOW = TowerPlan.HALL - PAD, HIGH = TOP + 14, TALL = HIGH - LOW + 1;
    private static final String[] SEE_THROUGH = {"minecraft:light", "glass", "fence", "slab", "stairs", "carpet", "air", "chain", "lantern", "torch", "candle", "bars", "leaves", "chest", "banner", "lectern", "wall", "door", "pane", "ladder", "rail"};

    private static final class Holder { static final List<int[]> CELLS = make(TowerPlan.get()); }

    /** Every light, {x, y, z} from the anchor. The first call takes some tens of milliseconds: not on the server's thread. */
    public static List<int[]> cells() { return Holder.CELLS; }

    static boolean solid(String name) {
        if (name.isEmpty() || name.equals("minecraft:sea_lantern")) return !name.isEmpty();
        for (String s : SEE_THROUGH) if (name.contains(s)) return false;
        return true;
    }

    static int shines(String name) {
        if (name.startsWith("minecraft:light[level=")) return Integer.parseInt(name.substring(22, name.length() - 1));
        if (name.contains("sea_lantern") || name.contains("glowstone") || name.contains("froglight")) return 15;
        return name.contains("candles=3,lit=true") ? 9 : 0;
    }

    private static int cell(int x, int y, int z) { return ((x + REACH + PAD) * TALL + y - LOW) * SIZE + z + REACH + PAD; }

    /** The light of every cell around the tower's middle, spread as the game spreads it. */
    static final class Field {
        final boolean[] solid = new boolean[SIZE * TALL * SIZE], air = new boolean[solid.length];
        final byte[] light = new byte[solid.length];

        Field(TowerPlan plan) {
            java.util.Arrays.fill(air, true);                                              // the plan says nothing about an empty cell
            boolean[] solidId = new boolean[plan.names.size()], airId = new boolean[solidId.length];
            int[] shine = new int[solidId.length];
            for (int i = 0; i < shine.length; i++) {
                String n = plan.names.get(i);
                solidId[i] = solid(n); shine[i] = shines(n); airId[i] = n.isEmpty() || n.equals("minecraft:air");
            }
            List<int[]> lamps = new ArrayList<>();
            for (int x = -REACH - PAD; x <= REACH + PAD; x++) for (int z = -REACH - PAD; z <= REACH + PAD; z++) {
                int cx = x, cz = z;
                plan.column(x, z, (y, id) -> {
                    if (y < LOW || y > HIGH) return;
                    int c = cell(cx, y, cz);
                    solid[c] = solidId[id]; air[c] = airId[id];
                    if (shine[id] > 0) lamps.add(new int[]{cx, y, cz, shine[id]});
                });
            }
            for (int[] l : lamps) lamp(l[0], l[1], l[2], l[3]);
        }

        int at(int x, int y, int z) { return light[cell(x, y, z)]; }

        boolean stands(int x, int y, int z) { return solid[cell(x, y - 1, z)] && !solid[cell(x, y, z)] && !solid[cell(x, y + 1, z)]; }

        void lamp(int x, int y, int z, int power) {
            if (light[cell(x, y, z)] >= power) return;
            light[cell(x, y, z)] = (byte) power;
            ArrayDeque<int[]> open = new ArrayDeque<>();
            open.add(new int[]{x, y, z});
            while (!open.isEmpty()) {
                int[] c = open.poll();
                int l = light[cell(c[0], c[1], c[2])] - 1;
                if (l <= 0) continue;
                for (int d = 0; d < 6; d++) {
                    int s = d % 2 * 2 - 1, nx = c[0] + (d < 2 ? s : 0), ny = c[1] + (d / 2 == 1 ? s : 0), nz = c[2] + (d > 3 ? s : 0);
                    if (Math.abs(nx) > REACH + PAD || Math.abs(nz) > REACH + PAD || ny < LOW || ny > HIGH) continue;
                    int i = cell(nx, ny, nz);
                    if (solid[i] || light[i] >= l) continue;
                    light[i] = (byte) l;
                    open.add(new int[]{nx, ny, nz});
                }
            }
        }
    }

    /** The light of the darkest place to stand on once all of them shine (for the test). */
    public static int darkest() {
        Field f = new Field(TowerPlan.get());
        for (int[] c : cells()) f.lamp(c[0], c[1], c[2], 15);
        int least = 15;
        for (int y = TowerPlan.HALL; y <= TOP; y++) for (int x = -REACH; x <= REACH; x++) for (int z = -REACH; z <= REACH; z++)
            if (x * x + z * z <= REACH * REACH && f.stands(x, y, z)) least = Math.min(least, f.at(x, y, z));
        return least;
    }

    /** A coarse grid first, then a finer one, then every place that is still too dark: a light goes over the head, or where the eyes are under a low ceiling. */
    private static List<int[]> make(TowerPlan plan) {
        Field f = new Field(plan);
        List<int[]> out = new ArrayList<>();
        for (int grid : new int[]{6, 3, 1}) for (int y = TowerPlan.HALL; y <= TOP; y++) for (int x = -REACH; x <= REACH; x++) for (int z = -REACH; z <= REACH; z++) {
            if (x * x + z * z > REACH * REACH || Math.floorMod(x, grid) != 0 || Math.floorMod(z, grid) != 0 || !f.stands(x, y, z) || f.at(x, y, z) >= WANTED) continue;
            int up = f.air[cell(x, y + 2, z)] ? 2 : 1;
            if (!f.air[cell(x, y + up, z)]) continue;
            f.lamp(x, y + up, z, 15);
            out.add(new int[]{x, y + up, z});
        }
        return List.copyOf(out);
    }
}
