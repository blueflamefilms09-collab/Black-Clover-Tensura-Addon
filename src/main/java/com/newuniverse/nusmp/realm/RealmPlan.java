package com.newuniverse.nusmp.realm;

import java.util.ArrayList;
import java.util.List;

/**
 * Why (5.33.0): what the two realms look like as pure geometry, so the builder only has to place it and a test can prove it is bounded and sane before CI ever builds a game. Every
 * coordinate is relative to the realm's origin {@code (0, 0, 0)}, the top of the ground (the grass of the forest, the seabed of the temple): y = 0 is the ground, y &gt; 0 is built.
 * A {@link Fill} is a box of one block; later fills win. The forest is cleared and levelled first (the dark forest's trees would bury a village); the temple stands in water that the ocean
 * already provides, so only walls, floors and lights are placed. {@link #MAX_BLOCKS} is the cap one realm may ever write, checked by a test.
 */
public final class RealmPlan {
    private RealmPlan() {}

    public static final int MAX_BLOCKS = 60_000;

    /** A box from (x1,y1,z1) to (x2,y2,z2) inclusive, all of {@code block} (a registry path in {@code minecraft:}, or a full id). */
    public record Fill(int x1, int y1, int z1, int x2, int y2, int z2, String block) {
        public Fill {
            int ax = Math.min(x1, x2), bx = Math.max(x1, x2), ay = Math.min(y1, y2), by = Math.max(y1, y2), az = Math.min(z1, z2), bz = Math.max(z1, z2);
            x1 = ax; x2 = bx; y1 = ay; y2 = by; z1 = az; z2 = bz;
        }
        public long volume() { return (long) (x2 - x1 + 1) * (y2 - y1 + 1) * (z2 - z1 + 1); }
    }

    /** A chest and the loot table it holds (a resource location). */
    public record Chest(int x, int y, int z, String loot) {}

    /** A point: where players arrive, where the way home is, where the boss stands. */
    public record Spot(int x, int y, int z) {}

    public record Plan(List<Fill> fills, List<Chest> chests, Spot arrival, Spot home, Spot boss, int radius) {
        public long blocks() {
            long n = 0;
            for (Fill f : fills) n += f.volume();
            return n + chests.size();
        }
    }

    private static final String AIR = "minecraft:air";

    private static void hollow(List<Fill> out, int x1, int z1, int x2, int z2, int y1, int y2, String wall) {
        out.add(new Fill(x1, y1, z1, x2, y2, z2, wall));
        out.add(new Fill(x1 + 1, y1, z1 + 1, x2 - 1, y2, z2 - 1, AIR));
    }

    // ---------------------------------------------------------------- the Witches' Forest
    /** The village of the witches: a plaza with a cauldron, five huts and the Queen's hall to the north. */
    public static Plan witches() {
        List<Fill> f = new ArrayList<>();
        List<Chest> chests = new ArrayList<>();
        // clear the trees, then level and lay the ground: the village square and the hall's strip
        f.add(new Fill(-18, 1, -18, 18, 9, 18, AIR));
        f.add(new Fill(-9, 1, -38, 9, 9, -19, AIR));
        f.add(new Fill(-18, -6, -18, 18, -1, 18, "minecraft:dirt"));
        f.add(new Fill(-9, -6, -38, 9, -1, -19, "minecraft:dirt"));
        f.add(new Fill(-18, 0, -18, 18, 0, 18, "minecraft:podzol"));
        f.add(new Fill(-9, 0, -38, 9, 0, -19, "minecraft:podzol"));
        // the plaza, its cauldron and four lanterns on posts
        f.add(new Fill(-5, 0, -5, 5, 0, 5, "minecraft:mossy_cobblestone"));
        f.add(new Fill(0, 1, 0, 0, 1, 0, "minecraft:cauldron"));
        for (int sx = -1; sx <= 1; sx += 2) for (int sz = -1; sz <= 1; sz += 2) {
            f.add(new Fill(2 * sx, 1, 2 * sz, 2 * sx, 2, 2 * sz, "minecraft:dark_oak_fence"));
            f.add(new Fill(2 * sx, 3, 2 * sz, 2 * sx, 3, 2 * sz, "minecraft:lantern"));
        }
        // paths: to the hall, and across
        f.add(new Fill(-1, 0, -19, 1, 0, -6, "minecraft:coarse_dirt"));
        f.add(new Fill(-11, 0, -1, 11, 0, 1, "minecraft:coarse_dirt"));
        f.add(new Fill(-1, 0, 6, 1, 0, 12, "minecraft:coarse_dirt"));
        // five huts: centre, side of the door (+1 east, -1 west, 2 south-facing north door)
        hut(f, chests, -12, -2, 1);
        hut(f, chests, 12, -2, -1);
        hut(f, chests, -12, 10, 1);
        hut(f, chests, 12, 10, -1);
        hut(f, chests, 0, 14, 2);
        // the Queen's hall
        hollow(f, -8, -37, 8, -20, 1, 7, "minecraft:dark_oak_planks");
        f.add(new Fill(-8, 0, -37, 8, 0, -20, "minecraft:dark_oak_planks"));
        f.add(new Fill(-8, 8, -37, 8, 8, -20, "minecraft:dark_oak_planks"));
        f.add(new Fill(-9, 9, -38, 9, 9, -19, "minecraft:dark_oak_slab"));
        for (int x = -8; x <= 8; x += 4) for (int z = -37; z <= -20; z += 17) f.add(new Fill(x, 1, z, x, 7, z, "minecraft:stripped_dark_oak_log"));
        f.add(new Fill(-2, 1, -20, 2, 4, -20, AIR));                                       // the doorway
        f.add(new Fill(-4, 7, -34, -4, 7, -34, "minecraft:shroomlight"));
        f.add(new Fill(4, 7, -34, 4, 7, -34, "minecraft:shroomlight"));
        f.add(new Fill(-4, 7, -26, -4, 7, -26, "minecraft:shroomlight"));
        f.add(new Fill(4, 7, -26, 4, 7, -26, "minecraft:shroomlight"));
        f.add(new Fill(-3, 1, -36, 3, 1, -34, "minecraft:polished_blackstone"));           // the dais
        f.add(new Fill(0, 2, -36, 0, 4, -36, "minecraft:dark_oak_log"));                    // the throne's back
        chests.add(new Chest(-6, 1, -36, "minecraft:chests/woodland_mansion"));
        chests.add(new Chest(6, 1, -36, "minecraft:chests/woodland_mansion"));
        // the way home: a pad of crying obsidian beside the plaza
        f.add(new Fill(-1, 0, 3, 1, 0, 5, "minecraft:crying_obsidian"));
        return new Plan(List.copyOf(f), List.copyOf(chests), new Spot(0, 1, 8), new Spot(0, 1, 4), new Spot(0, 2, -30), 40);
    }

    private static void hut(List<Fill> f, List<Chest> chests, int cx, int cz, int door) {
        f.add(new Fill(cx - 3, 0, cz - 3, cx + 3, 0, cz + 3, "minecraft:spruce_planks"));
        hollow(f, cx - 3, cz - 3, cx + 3, cz + 3, 1, 4, "minecraft:dark_oak_planks");
        f.add(new Fill(cx - 4, 5, cz - 4, cx + 4, 5, cz + 4, "minecraft:dark_oak_planks"));
        f.add(new Fill(cx - 3, 6, cz - 3, cx + 3, 6, cz + 3, "minecraft:dark_oak_slab"));
        for (int sx = -1; sx <= 1; sx += 2) for (int sz = -1; sz <= 1; sz += 2) f.add(new Fill(cx + 3 * sx, 1, cz + 3 * sz, cx + 3 * sx, 5, cz + 3 * sz, "minecraft:dark_oak_log"));
        if (door == 2) f.add(new Fill(cx, 1, cz - 3, cx, 2, cz - 3, AIR));
        else f.add(new Fill(cx + 3 * door, 1, cz, cx + 3 * door, 2, cz, AIR));
        f.add(new Fill(cx - 2, 1, cz - 2, cx - 2, 1, cz - 2, "minecraft:cauldron"));
        f.add(new Fill(cx - 2, 1, cz + 2, cx - 2, 1, cz + 2, "minecraft:brewing_stand"));
        f.add(new Fill(cx + 2, 1, cz - 2, cx + 2, 2, cz - 2, "minecraft:bookshelf"));
        f.add(new Fill(cx, 1, cz, cx, 1, cz, "minecraft:lantern"));
        chests.add(new Chest(cx + 2, 1, cz + 2, "minecraft:chests/village/village_taiga_house"));
    }

    // ---------------------------------------------------------------- the Hidden Sea Temple
    /** The temple on the seabed: a platform, a wall with four gates, pillars, a dais, and the lair of the Spawn of Charybdis to the north. All of it is under water. */
    public static Plan seaTemple() {
        List<Fill> f = new ArrayList<>();
        List<Chest> chests = new ArrayList<>();
        f.add(new Fill(-21, -3, -21, 21, 0, 21, "minecraft:prismarine_bricks"));
        // the outer wall, two thick, with a gate in the middle of each side
        f.add(new Fill(-21, 1, -21, -4, 9, -20, "minecraft:prismarine_bricks"));
        f.add(new Fill(4, 1, -21, 21, 9, -20, "minecraft:prismarine_bricks"));
        f.add(new Fill(-21, 1, 20, -4, 9, 21, "minecraft:prismarine_bricks"));
        f.add(new Fill(4, 1, 20, 21, 9, 21, "minecraft:prismarine_bricks"));
        f.add(new Fill(-21, 1, -19, -20, 9, -4, "minecraft:prismarine_bricks"));
        f.add(new Fill(-21, 1, 4, -20, 9, 19, "minecraft:prismarine_bricks"));
        f.add(new Fill(20, 1, -19, 21, 9, -4, "minecraft:prismarine_bricks"));
        f.add(new Fill(20, 1, 4, 21, 9, 19, "minecraft:prismarine_bricks"));
        f.add(new Fill(-21, 10, -21, 21, 10, -17, "minecraft:dark_prismarine"));           // a roof rim, open above the hall
        f.add(new Fill(-21, 10, 17, 21, 10, 21, "minecraft:dark_prismarine"));
        f.add(new Fill(-21, 10, -16, -17, 10, 16, "minecraft:dark_prismarine"));
        f.add(new Fill(17, 10, -16, 21, 10, 16, "minecraft:dark_prismarine"));
        for (int i = -18; i <= 18; i += 6) {                                               // lights along the walls
            f.add(new Fill(i, 5, -21, i, 5, -21, "minecraft:sea_lantern"));
            f.add(new Fill(i, 5, 21, i, 5, 21, "minecraft:sea_lantern"));
            f.add(new Fill(-21, 5, i, -21, 5, i, "minecraft:sea_lantern"));
            f.add(new Fill(21, 5, i, 21, 5, i, "minecraft:sea_lantern"));
        }
        for (int sx = -1; sx <= 1; sx += 2) for (int sz = -1; sz <= 1; sz += 2) {          // four pillars, with a light in each head
            f.add(new Fill(10 * sx - 1, 1, 10 * sz - 1, 10 * sx + 1, 9, 10 * sz + 1, "minecraft:dark_prismarine"));
            f.add(new Fill(10 * sx, 10, 10 * sz, 10 * sx, 10, 10 * sz, "minecraft:sea_lantern"));
        }
        f.add(new Fill(-4, 1, -4, 4, 1, 4, "minecraft:prismarine_bricks"));               // the dais and its lights
        f.add(new Fill(-4, 2, -4, -4, 2, -4, "minecraft:sea_lantern"));
        f.add(new Fill(4, 2, -4, 4, 2, -4, "minecraft:sea_lantern"));
        f.add(new Fill(-4, 2, 4, -4, 2, 4, "minecraft:sea_lantern"));
        f.add(new Fill(4, 2, 4, 4, 2, 4, "minecraft:sea_lantern"));
        f.add(new Fill(0, 2, 0, 0, 5, 0, "minecraft:sea_lantern"));
        // the lair
        f.add(new Fill(-8, 1, -19, 8, 2, -9, "minecraft:dark_prismarine"));
        for (int x = -8; x <= 8; x += 4) f.add(new Fill(x, 3, -9, x, 3, -9, "minecraft:sea_lantern"));
        chests.add(new Chest(-6, 3, -18, "minecraft:chests/underwater_ruin_big"));
        chests.add(new Chest(0, 3, -18, "minecraft:chests/underwater_ruin_big"));
        chests.add(new Chest(6, 3, -18, "minecraft:chests/underwater_ruin_big"));
        // the way home: a pad of sea lanterns by the south gate
        f.add(new Fill(-1, 0, 13, 1, 0, 15, "minecraft:sea_lantern"));
        return new Plan(List.copyOf(f), List.copyOf(chests), new Spot(0, 2, 10), new Spot(0, 1, 14), new Spot(0, 4, -14), 24);
    }
}
