package com.newuniverse.nusmp.realm;

import com.newuniverse.nusmp.realm.RealmPlan.Chest;
import com.newuniverse.nusmp.realm.RealmPlan.Fill;

import java.util.List;
import java.util.Random;

/**
 * Why (5.39.0): the owner wants the Hidden Sea Temple built after the Seabed Temple of Black Clover (the Grand Magic Zone under the sea east of the Clover Kingdom). The English and Japanese fandom wikis answered
 * 402, so this follows the owner's own summary of the page plus the Japanese Wikipedia character list (see docs/seabed_temple.md): a TIERED UNDERSEA CITY (east and west terraces of scale-patterned houses), the
 * TEMPLE MAZE to the south with its different environments (a sand garden, a solution cave of calcite and dripstone, a mangrove forest, a coral tide pool), High Priest Gifso's GAME ARENA at its heart
 * (his Seabed Temple Great Transformation turns the temple into a game board) and the shrine of the sea god LEVIATHAN. Vanilla blocks only, never writes air, appended to {@link RealmGrand}'s sea plan
 * and entirely outside the old +-50 courtyard. Cost: about 45,000 blocks written in the build queue's slices.
 */
final class RealmSeabed {
    private RealmSeabed() {}

    private static void box(List<Fill> f, int x1, int y1, int z1, int x2, int y2, int z2, String b) {
        f.add(new Fill(Math.min(x1, x2), Math.min(y1, y2), Math.min(z1, z2), Math.max(x1, x2), Math.max(y1, y2), Math.max(z1, z2), "minecraft:" + b));
    }

    static void add(List<Fill> f, List<Chest> c) {
        city(f, c, 1);
        city(f, c, -1);
        maze(f, c);
    }

    // ---------------------------------------------------------------- the tiered city: three terraces rising away from the temple, houses with scale-patterned roofs
    private static void city(List<Fill> f, List<Chest> c, int s) {
        for (int t = 0; t < 3; t++) {
            int x0 = 54 + t * 14, x1 = x0 + 13, h = 3 + t * 4;
            int a = Math.min(s * x0, s * x1), b = Math.max(s * x0, s * x1);
            box(f, a, h - 1, -30, b, h, 30, "prismarine_bricks");                                   // the terrace
            int fx = s > 0 ? x0 : -x0;                                                              // its retaining wall, the face towards the temple
            box(f, fx, -3, -30, fx, h - 2, 30, "dark_prismarine");
            for (int z = -28; z <= 28; z += 8) box(f, fx, h + 1, z, fx, h + 1, z, "sea_lantern");   // a lantern on the parapet every eight
            for (int z = -24; z <= 24; z += 12) {                                                  // houses: walls, a doorway, a scale roof of two prismarines
                int hx = s * (x0 + 6);
                box(f, hx - 3, h + 1, z - 3, hx + 3, h + 4, z - 3, "prismarine_bricks"); box(f, hx - 3, h + 1, z + 3, hx + 3, h + 4, z + 3, "prismarine_bricks");
                box(f, hx - 3, h + 1, z - 2, hx - 3, h + 4, z + 2, "prismarine_bricks"); box(f, hx + 3, h + 1, z - 2, hx + 3, h + 4, z + 2, "prismarine_bricks");
                box(f, hx - 3, h + 1, z - 1, hx - 3, h + 3, z + 1, "dark_prismarine");              // (a dark door frame filled over the wall, the room stays open to the water)
                for (int i = -3; i <= 3; i++) for (int j = -3; j <= 3; j++) box(f, hx + i, h + 5, z + j, hx + i, h + 5, z + j, (i + j) % 2 == 0 ? "prismarine" : "dark_prismarine");
                box(f, hx, h + 1, z, hx, h + 1, z, "sea_lantern");
            }
        }
        // the grand stair up the tiers: a wide ramp of steps down the middle so the whole city can be climbed
        for (int t = 0; t < 3; t++) {
            int x0 = 54 + t * 14;
            for (int k = 0; k < 4; k++) box(f, s * (x0 - 4 + k), 0, -2, s * (x0 - 4 + k), 3 + t * 4 - 3 + k, 2, "prismarine_bricks");
        }
        c.add(new Chest(s * 66, 4, 20, "minecraft:chests/underwater_ruin_small"));
        c.add(new Chest(s * 80, 8, -20, "minecraft:chests/underwater_ruin_big"));
    }

    // ---------------------------------------------------------------- the temple maze: 3 x 2 cells of 31 x 23 inside one wall, doors in every inner wall
    private static final int MX0 = -48, MX1 = 48, MZ0 = 54, MZ1 = 100, WALL = 8;

    private static void maze(List<Fill> f, List<Chest> c) {
        box(f, MX0, -1, MZ0, MX1, 0, MZ1, "prismarine_bricks");                                      // floor (2 thick)
        // outer wall with a gate to the north (towards the old temple) and the inner walls with a wide door each
        box(f, MX0, 1, MZ0, -4, WALL, MZ0, "dark_prismarine"); box(f, 4, 1, MZ0, MX1, WALL, MZ0, "dark_prismarine");
        box(f, MX0, 1, MZ1, MX1, WALL, MZ1, "dark_prismarine");
        box(f, MX0, 1, MZ0, MX0, WALL, MZ1, "dark_prismarine"); box(f, MX1, 1, MZ0, MX1, WALL, MZ1, "dark_prismarine");
        int[] colWall = {-16, 16};
        for (int x : colWall) {                                                                         // two long walls, each with a door in each of the two rows
            box(f, x, 1, MZ0, x, WALL, 62, "prismarine_bricks"); box(f, x, 1, 66, x, WALL, 84, "prismarine_bricks"); box(f, x, 1, 88, x, WALL, MZ1, "prismarine_bricks");
            for (int y = 3; y <= 5; y += 2) { box(f, x, y, 63, x, y, 63, "sea_lantern"); box(f, x, y, 87, x, y, 87, "sea_lantern"); }
        }
        box(f, MX0, 1, 77, -34, WALL, 77, "prismarine_bricks"); box(f, -30, 1, 77, -2, WALL, 77, "prismarine_bricks"); box(f, 2, 1, 77, 30, WALL, 77, "prismarine_bricks"); box(f, 34, 1, 77, MX1, WALL, 77, "prismarine_bricks");   // the row wall, one door in each column (x -33..-31, -1..1, 31..33)
        for (int x = -44; x <= 44; x += 8) box(f, x, WALL + 1, MZ0, x, WALL + 1, MZ0, "sea_lantern");   // lamps along the top of the front wall

        sandGarden(f, -47, 55, -17, 76);                                                               // north-west cell
        arena(f, c);                                                                                   // north-middle: Gifso's game arena
        mangrove(f, 17, 55, 47, 76);                                                                   // north-east
        cave(f, -47, 78, -17, 99);                                                                     // south-west
        leviathan(f, c);                                                                               // south-middle: the sea god's shrine
        tidePool(f, 17, 78, 47, 99);                                                                   // south-east
    }

    private static void sandGarden(List<Fill> f, int x0, int z0, int x1, int z1) {
        box(f, x0, 1, z0, x1, 1, z1, "sand");
        Random r = new Random(11);
        for (int i = 0; i < 26; i++) {                                                                   // raked ripples of smooth sandstone and a few coral stones
            int x = x0 + 1 + r.nextInt(x1 - x0 - 1), z = z0 + 1 + r.nextInt(z1 - z0 - 1);
            box(f, x, 2, z, x + 2, 2, z, "smooth_sandstone");
        }
        for (int i = 0; i < 6; i++) { int x = x0 + 4 + i * 5, z = z0 + 3 + (i % 2) * 14; box(f, x, 2, z, x + 1, 4, z + 1, i % 2 == 0 ? "brain_coral_block" : "horn_coral_block"); }
        box(f, x0 + 14, 2, z0 + 9, x0 + 16, 3, z0 + 11, "stone_bricks"); box(f, x0 + 15, 4, z0 + 10, x0 + 15, 4, z0 + 10, "sea_lantern");   // a stone lantern in the middle of the garden
    }

    private static void mangrove(List<Fill> f, int x0, int z0, int x1, int z1) {
        box(f, x0, 1, z0, x1, 1, z1, "mud");
        Random r = new Random(23);
        for (int i = 0; i < 14; i++) {
            int x = x0 + 3 + r.nextInt(x1 - x0 - 5), z = z0 + 3 + r.nextInt(z1 - z0 - 5), h = 4 + r.nextInt(3);
            box(f, x, 2, z, x, 1 + h, z, "mangrove_log");
            box(f, x - 1, 2, z - 1, x - 1, 3, z - 1, "mangrove_roots"); box(f, x + 1, 2, z + 1, x + 1, 3, z + 1, "mangrove_roots");
            box(f, x - 2, 2 + h, z - 2, x + 2, 3 + h, z + 2, "mangrove_leaves"); box(f, x - 1, 4 + h, z - 1, x + 1, 4 + h, z + 1, "mangrove_leaves");
        }
    }

    private static void cave(List<Fill> f, int x0, int z0, int x1, int z1) {
        box(f, x0, 1, z0, x1, 1, z1, "calcite");
        box(f, x0, WALL - 1, z0, x1, WALL - 1, z1, "dripstone_block");                                    // a stone ceiling, so it reads as a cave
        Random r = new Random(37);
        for (int i = 0; i < 18; i++) {                                                                   // stalagmites and stalactites as blocky cones, meeting here and there as columns
            int x = x0 + 2 + r.nextInt(x1 - x0 - 3), z = z0 + 2 + r.nextInt(z1 - z0 - 3), h = 2 + r.nextInt(4);
            box(f, x, 2, z, x, 1 + h, z, "dripstone_block"); box(f, x, 2 + h + 1, z, x, WALL - 2, z, i % 3 == 0 ? "dripstone_block" : "calcite");
        }
        for (int i = 0; i < 5; i++) box(f, x0 + 4 + i * 6, 2, z0 + 10 + (i % 2) * 4, x0 + 4 + i * 6, 2, z0 + 10 + (i % 2) * 4, "glowstone");   // glowing pools of light
    }

    private static void tidePool(List<Fill> f, int x0, int z0, int x1, int z1) {
        box(f, x0, 1, z0, x1, 1, z1, "prismarine");
        String[] cs = {"tube_coral_block", "brain_coral_block", "bubble_coral_block", "fire_coral_block", "horn_coral_block"};
        Random r = new Random(41);
        for (int i = 0; i < 16; i++) {
            int x = x0 + 2 + r.nextInt(x1 - x0 - 4), z = z0 + 2 + r.nextInt(z1 - z0 - 4);
            box(f, x - 1, 2, z - 1, x + 1, 3, z + 1, cs[i % 5]); box(f, x, 4, z, x, 4, z, cs[(i + 2) % 5]);
        }
        box(f, x0 + 13, 2, z0 + 9, x0 + 17, 2, z0 + 13, "sea_lantern");
    }

    // ---------------------------------------------------------------- Gifso's game arena: a ring of lanterns round a board of two colours, a dais for the high priest
    private static void arena(List<Fill> f, List<Chest> c) {
        for (int x = -12; x <= 12; x++) for (int z = 58; z <= 72; z++) {
            if (x * x / 144.0 + (z - 65) * (z - 65) / 56.0 > 1.0) continue;
            f.add(new Fill(x, 1, z, x, 1, z, (x + z) % 2 == 0 ? "minecraft:dark_prismarine" : "minecraft:prismarine_bricks"));   // the game board
        }
        for (int a = 0; a < 16; a++) {                                                                   // a ring of pillars with lanterns on top
            double ang = a * Math.PI / 8;
            int x = (int) Math.round(Math.cos(ang) * 13), z = 65 + (int) Math.round(Math.sin(ang) * 8);
            box(f, x, 2, z, x, 7, z, "prismarine_bricks"); box(f, x, 8, z, x, 8, z, "sea_lantern");
        }
        box(f, -3, 2, 63, 3, 3, 67, "dark_prismarine"); box(f, -1, 4, 64, 1, 4, 66, "glowstone");         // the dais of the high priest
        c.add(new Chest(-9, 2, 65, "minecraft:chests/underwater_ruin_big")); c.add(new Chest(9, 2, 65, "minecraft:chests/underwater_ruin_big"));
    }

    // ---------------------------------------------------------------- the shrine of Leviathan, the sea god: coils of dark prismarine and a head with lantern eyes
    private static void leviathan(List<Fill> f, List<Chest> c) {
        box(f, -14, 1, 79, 14, 2, 97, "prismarine_bricks");                                              // the shrine floor
        for (int i = 0; i < 5; i++) {                                                                    // five coils, rising and shrinking
            int r = 11 - i * 2, y = 3 + i * 3;
            box(f, -r, y, 85 - r / 2, r, y + 1, 85 + r / 2, i % 2 == 0 ? "dark_prismarine" : "prismarine");
            box(f, -r + 1, y, 85 - r / 2 + 1, r - 1, y + 1, 85 + r / 2 - 1, "sea_lantern");
            box(f, -r + 2, y, 85 - r / 2 + 2, r - 2, y + 1, 85 + r / 2 - 2, i % 2 == 0 ? "dark_prismarine" : "prismarine");
        }
        box(f, -3, 18, 83, 3, 22, 89, "dark_prismarine");                                                // the head
        box(f, -3, 21, 82, -2, 21, 82, "sea_lantern"); box(f, 2, 21, 82, 3, 21, 82, "sea_lantern");     // the eyes
        box(f, -1, 18, 82, 1, 19, 82, "prismarine_bricks");                                              // the snout
        c.add(new Chest(-8, 3, 94, "minecraft:chests/buried_treasure")); c.add(new Chest(8, 3, 94, "minecraft:chests/buried_treasure"));
    }
}
