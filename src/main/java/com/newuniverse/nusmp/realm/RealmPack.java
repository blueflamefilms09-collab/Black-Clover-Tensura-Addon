package com.newuniverse.nusmp.realm;

import com.newuniverse.nusmp.realm.RealmPlan.Chest;
import com.newuniverse.nusmp.realm.RealmPlan.Fill;

import java.util.List;

/**
 * Why (5.43.0): the owner's design packs (docs/design/*) rebuilt inside the existing realm system. Pure geometry, vanilla blocks, appended LAST to {@link RealmGrand} so nothing older is touched.
 * Witches' Forest: the Great Stone Wall (a ring at radius 100 with a main gate on the south road, eight watch towers, battlement lanterns), Domina's secret passage through the west wall, the Witch Market,
 * the golem yard, and the two invasion camps (Eye of the Midnight Sun east, Diamond Kingdom west) outside the wall.
 * Hidden Sea Temple: the Barrier Gate arch with its Mana Whirlpool (magma under water) on the west road, and the Priests' Quarters (three houses, a song stage and a dance floor) north of the city.
 * Cost: about 60,000 blocks written once in the build queue's slices (3000 blocks / 6 ms a tick at most); no entities, no packets.
 */
final class RealmPack {
    private RealmPack() {}

    private static final String AIR = "minecraft:air";

    private static void box(List<Fill> f, int x1, int y1, int z1, int x2, int y2, int z2, String b) {
        f.add(new Fill(Math.min(x1, x2), Math.min(y1, y2), Math.min(z1, z2), Math.max(x1, x2), Math.max(y1, y2), Math.max(z1, z2), b.contains(":") ? b : "minecraft:" + b));
    }

    /** A flat standing place: dirt below, podzol on top, air above, so a person placed here never stands in terrain. */
    static void pad(List<Fill> f, int cx, int cz, int r) {
        box(f, cx - r, -6, cz - r, cx + r, -1, cz + r, "dirt"); box(f, cx - r, 0, cz - r, cx + r, 0, cz + r, "podzol"); box(f, cx - r, 1, cz - r, cx + r, 6, cz + r, AIR);
    }

    static final int WALL_R = 100;

    // ================================================================ Witches' Forest
    static void witches(List<Fill> f, List<Chest> c) {
        // the Great Stone Wall: a ring two thick, foundation to -4, top at 9, a lantern on the battlement every 12th post; the south side is left open for the gate
        int n = 420;
        for (int i = 0; i < n; i++) {
            double a = i * 2 * Math.PI / n;
            int x = (int) Math.round(WALL_R * Math.cos(a)), z = (int) Math.round(WALL_R * Math.sin(a));
            if (Math.abs(x) <= 5 && z > 0) continue;
            box(f, x, -4, z, x + 1, 9, z + 1, "stone_bricks");
            if (i % 2 == 0) box(f, x, 10, z, x, 10, z, "stone_brick_wall");
            if (i % 12 == 0) box(f, x, 11, z, x, 11, z, "lantern");
        }
        // the main gate on the south road: a tall opening, an arch, two guard posts, and the road itself out to the wall
        pad(f, 0, WALL_R - 4, 0);
        box(f, -3, -3, 53, 3, -1, WALL_R + 8, "dirt"); box(f, -3, 0, 53, 3, 0, WALL_R + 8, "coarse_dirt"); box(f, -3, 1, 53, 3, 8, WALL_R + 8, AIR);
        box(f, -6, -4, WALL_R, -5, 14, WALL_R + 1, "stone_bricks"); box(f, 5, -4, WALL_R, 6, 14, WALL_R + 1, "stone_bricks");
        box(f, -6, 10, WALL_R, 6, 14, WALL_R + 1, "stone_bricks"); box(f, -4, 1, WALL_R, 4, 9, WALL_R + 1, AIR);
        box(f, -1, 15, WALL_R, 1, 15, WALL_R, "glowstone");
        for (int s = -1; s <= 1; s += 2) { box(f, 4 * s, 1, WALL_R - 3, 4 * s, 3, WALL_R - 3, "dark_oak_fence"); box(f, 4 * s, 4, WALL_R - 3, 4 * s, 4, WALL_R - 3, "lantern"); }
        // eight watch towers on the ring
        for (int k = 0; k < 8; k++) {
            double a = k * Math.PI / 4 + Math.PI / 8;
            int x = (int) Math.round(WALL_R * Math.cos(a)), z = (int) Math.round(WALL_R * Math.sin(a));
            box(f, x - 3, -4, z - 3, x + 3, 16, z + 3, "stone_bricks"); box(f, x - 4, 17, z - 4, x + 4, 17, z + 4, "dark_oak_planks");
            box(f, x - 4, 18, z - 4, x + 4, 18, z - 4, "dark_oak_fence"); box(f, x - 4, 18, z + 4, x + 4, 18, z + 4, "dark_oak_fence");
            box(f, x - 4, 18, z - 4, x - 4, 18, z + 4, "dark_oak_fence"); box(f, x + 4, 18, z - 4, x + 4, 18, z + 4, "dark_oak_fence");
            box(f, x, 18, z, x, 18, z, "lantern");
        }
        // Domina's secret passage through the west wall (a cracked-brick frame, three high, with a pad outside for her to stand on)
        box(f, -WALL_R - 1, -4, 18, -WALL_R + 2, 5, 25, "cracked_stone_bricks"); box(f, -WALL_R - 1, 1, 20, -WALL_R + 2, 3, 22, AIR);
        pad(f, -WALL_R - 8, 21, 4); box(f, -WALL_R - 8, 1, 21, -WALL_R - 8, 3, 21, "dark_oak_fence"); box(f, -WALL_R - 8, 4, 21, -WALL_R - 8, 4, 21, "lantern");
        box(f, -WALL_R + 4, -3, 20, -WALL_R + 14, -1, 22, "dirt"); box(f, -WALL_R + 4, 0, 20, -WALL_R + 14, 0, 22, "gravel"); box(f, -WALL_R + 4, 1, 20, -WALL_R + 14, 4, 22, AIR);
        // the Witch Market: three stalls round a pad (wool roofs on fence posts, a lantern each)
        pad(f, 42, -12, 7);
        String[] roof = {"pink_wool", "purple_wool", "magenta_wool"};
        for (int s = 0; s < 3; s++) {
            int sx = 38 + 4 * s;
            box(f, sx - 1, 1, -9, sx - 1, 3, -9, "dark_oak_fence"); box(f, sx + 1, 1, -9, sx + 1, 3, -9, "dark_oak_fence");
            box(f, sx - 1, 4, -10, sx + 1, 4, -8, roof[s]); box(f, sx, 1, -9, sx, 1, -9, "barrel"); box(f, sx, 3, -9, sx, 3, -9, "lantern");
        }
        c.add(new Chest(42, 1, -15, "minecraft:chests/village/village_taiga_house"));
        // the golem yard: moss, a stone circle and two glowing eyes of lanterns
        pad(f, -46, -22, 6);
        for (int k = 0; k < 8; k++) { double a = k * Math.PI / 4; box(f, -46 + (int) Math.round(5 * Math.cos(a)), 1, -22 + (int) Math.round(5 * Math.sin(a)), -46 + (int) Math.round(5 * Math.cos(a)), 2, -22 + (int) Math.round(5 * Math.sin(a)), "mossy_stone_bricks"); }
        box(f, -46, 1, -22, -46, 1, -22, "moss_block"); box(f, -46, 2, -22, -46, 2, -22, "lantern");
        // the two invasion camps outside the wall: east (Eye of the Midnight Sun, white and orange), west (Diamond Kingdom, light blue)
        camp(f, c, WALL_R + 22, 0, "white_wool", "orange_wool");
        camp(f, c, -(WALL_R + 22), -30, "light_blue_wool", "blue_wool");
    }

    private static void camp(List<Fill> f, List<Chest> c, int cx, int cz, String wool, String trim) {
        pad(f, cx, cz, 12);
        for (int k = 0; k < 4; k++) {
            int tx = cx - 7 + (k % 2) * 10, tz = cz - 7 + (k / 2) * 10;
            box(f, tx - 2, 1, tz - 2, tx + 2, 1, tz + 2, wool); box(f, tx - 1, 2, tz - 1, tx + 1, 2, tz + 1, wool); box(f, tx, 3, tz, tx, 3, tz, trim);
            box(f, tx, 4, tz, tx, 4, tz, "lantern");
        }
        box(f, cx, 1, cz, cx, 1, cz, "campfire"); box(f, cx, 1, cz - 3, cx, 4, cz - 3, "dark_oak_fence"); box(f, cx, 5, cz - 3, cx + 2, 5, cz - 3, trim);
        c.add(new Chest(cx + 4, 1, cz + 4, "minecraft:chests/simple_dungeon"));
    }

    // ================================================================ Hidden Sea Temple (never writes air: under water)
    static void sea(List<Fill> f, List<Chest> c) {
        // the Barrier Gate on the west road: a 9 wide, 13 tall arch of prismarine with sea lanterns for the glowing scales, the road to it, and the Mana Whirlpool (magma under water pulls down)
        int gx = -112;
        box(f, gx - 6, -3, -8, gx + 18, 0, 8, "prismarine_bricks");
        box(f, gx, 1, -5, gx + 1, 13, -4, "prismarine_bricks"); box(f, gx, 1, 4, gx + 1, 13, 5, "prismarine_bricks");
        box(f, gx, 14, -5, gx + 1, 15, 5, "dark_prismarine");
        for (int z = -4; z <= 4; z += 2) box(f, gx, 14, z, gx, 14, z, "sea_lantern");
        for (int y = 3; y <= 11; y += 4) { box(f, gx, y, -5, gx, y, -5, "sea_lantern"); box(f, gx, y, 5, gx, y, 5, "sea_lantern"); }
        box(f, gx - 4, 0, -2, gx - 2, 0, 2, "magma_block");
        box(f, gx - 3, 1, 0, gx - 3, 1, 0, "soul_sand");
        for (int x = gx + 4; x <= gx + 16; x += 6) { box(f, x, 1, -3, x, 4, -3, "dark_prismarine"); box(f, x, 5, -3, x, 5, -3, "sea_lantern"); box(f, x, 1, 3, x, 4, 3, "dark_prismarine"); box(f, x, 5, 3, x, 5, 3, "sea_lantern"); }
        c.add(new Chest(gx + 6, 1, 6, "minecraft:chests/underwater_ruin_small"));
        // the Priests' Quarters north of the city: three houses (Gifso's, Kahono's, Kianto's) round a dance floor and a song stage
        int pz = -72;
        box(f, -28, -3, pz - 16, 28, 0, pz + 16, "prismarine_bricks");
        for (int x = -6; x <= 6; x++) for (int z = pz - 6; z <= pz + 6; z++) box(f, x, 0, z, x, 0, z, (x + z) % 2 == 0 ? "prismarine" : "dark_prismarine");   // the dance floor
        box(f, -6, 1, pz + 9, 6, 2, pz + 14, "prismarine_bricks"); box(f, -6, 3, pz + 9, 6, 3, pz + 14, "dark_prismarine");     // the song stage
        for (int x = -6; x <= 6; x += 4) box(f, x, 4, pz + 14, x, 4, pz + 14, "sea_lantern");
        int[] hx = {-20, 0, 20};
        for (int i = 0; i < 3; i++) {
            int x = hx[i], z = pz - 10;
            box(f, x - 4, 1, z - 4, x + 4, 6, z - 4, "prismarine_bricks"); box(f, x - 4, 1, z + 4, x + 4, 6, z + 4, "prismarine_bricks");
            box(f, x - 4, 1, z - 3, x - 4, 6, z + 3, "prismarine_bricks"); box(f, x + 4, 1, z - 3, x + 4, 6, z + 3, "prismarine_bricks");
            box(f, x - 5, 7, z - 5, x + 5, 7, z + 5, "dark_prismarine"); box(f, x, 1, z, x, 1, z, "sea_lantern"); box(f, x, 8, z, x, 8, z, "sea_lantern");
            box(f, x - 1, 1, z + 4, x + 1, 3, z + 4, "dark_prismarine");
        }
        c.add(new Chest(-20, 1, pz - 12, "minecraft:chests/underwater_ruin_big")); c.add(new Chest(20, 1, pz - 12, "minecraft:chests/underwater_ruin_small"));
    }
}
