package com.newuniverse.nusmp.realm;

import com.newuniverse.nusmp.realm.RealmPlan.Chest;
import com.newuniverse.nusmp.realm.RealmPlan.Fill;
import com.newuniverse.nusmp.realm.RealmPlan.Plan;

import java.util.ArrayList;
import java.util.List;

/**
 * Why (5.35.0): the realms were small stages; this is the rest of the place, built AFTER the first build (so already-built worlds get it too) and only from vanilla blocks.
 * Pure geometry, no Minecraft types. Nothing here touches the base plans' boxes (the village square, the hall, the temple wall and the way-home pads), so the base stays as it was.
 * <ul>
 * <li>Witches' Forest: a ring of 24 giant dark oak trees with glowing crowns, four treehouses with stair ramps and chests, three roads out of the village lit by glowstone posts, a witch pond,
 * eight giant mushrooms, and the Witch Queen's ritual circle behind her hall.</li>
 * <li>Hidden Sea Temple: a courtyard out to 50 blocks, four corner towers, a lit causeway with a great arch, coral gardens, and the Sacred Hall north of the lair with an altar and chests.</li>
 * </ul>
 * Cost: written by {@link RealmBuildQueue} in slices (at most 3000 blocks and 6 ms a tick), once per realm per world; {@link #MAX_BLOCKS} caps it (a test pins it).
 */
public final class RealmGrand {
    private RealmGrand() {}

    public static final int MAX_BLOCKS = 200_000;   // 5.43.0: raised for the design-pack layers (RealmPack); the build queue's per-tick slice is unchanged
    private static final String AIR = "minecraft:air";
    private static final String[] CORAL = {"tube_coral_block", "brain_coral_block", "bubble_coral_block", "fire_coral_block", "horn_coral_block"};

    public static Plan of(RealmRules.Realm r) {
        Plan base = r == RealmRules.Realm.WITCHES ? RealmPlan.witches() : RealmPlan.seaTemple();
        List<Fill> f = new ArrayList<>();
        List<Chest> c = new ArrayList<>();
        if (r == RealmRules.Realm.WITCHES) { witches(f, c); RealmPack.witches(f, c); } else { sea(f, c); RealmPack.sea(f, c); }   // 5.43.0: the design packs, appended last
        return new Plan(List.copyOf(f), List.copyOf(c), base.arrival(), base.home(), base.boss(), r == RealmRules.Realm.WITCHES ? 90 : 56);
    }

    private static void box(List<Fill> f, int x1, int y1, int z1, int x2, int y2, int z2, String b) { f.add(new Fill(x1, y1, z1, x2, y2, z2, b.contains(":") ? b : "minecraft:" + b)); }

    // ================================================================ Witches' Forest
    private static void witches(List<Fill> f, List<Chest> c) {
        // three roads out of the village, lit by glowstone posts
        box(f, 19, -3, -1, 50, -1, 1, "dirt");  box(f, 19, 0, -1, 50, 0, 1, "coarse_dirt");  box(f, 19, 1, -1, 50, 5, 1, AIR);
        box(f, -50, -3, -1, -19, -1, 1, "dirt"); box(f, -50, 0, -1, -19, 0, 1, "coarse_dirt"); box(f, -50, 1, -1, -19, 5, 1, AIR);
        box(f, -1, -3, 19, 1, -1, 52, "dirt");  box(f, -1, 0, 19, 1, 0, 52, "coarse_dirt");  box(f, -1, 1, 19, 1, 5, 52, AIR);
        for (int i = 24; i <= 48; i += 8) {
            post(f, i, -3); post(f, -i, 3); post(f, 3, i + 2);
        }
        // the ritual circle behind the Queen's hall
        box(f, -15, -8, -66, 15, -1, -39, "dirt"); box(f, -15, 0, -66, 15, 0, -39, "podzol"); box(f, -15, 1, -66, 15, 14, -39, AIR);
        for (int x = -12; x <= 12; x++) for (int z = -12; z <= 12; z++) {
            double r = Math.hypot(x, z);
            String b = Math.abs(r - 10) < 0.75 ? "amethyst_block" : Math.abs(r - 6) < 0.75 ? "crying_obsidian" : r < 1.5 ? "glowstone" : null;
            if (b != null) box(f, x, 0, -52 + z, x, 0, -52 + z, b);
        }
        for (int k = 0; k < 8; k++) {
            double a = k * Math.PI / 4;
            int px = (int) Math.round(13 * Math.cos(a)), pz = (int) Math.round(13 * Math.sin(a));
            box(f, px, 1, -52 + pz, px, 4, -52 + pz, "deepslate_bricks");
            box(f, px, 5, -52 + pz, px, 5, -52 + pz, "glowstone");
        }
        // the witch pond
        box(f, -39, -5, 10, -25, 1, 22, "mud_bricks"); box(f, -38, -4, 11, -26, 0, 21, "water");
        box(f, -36, 1, 14, -36, 1, 14, "lily_pad"); box(f, -33, 1, 17, -33, 1, 17, "lily_pad"); box(f, -30, 1, 13, -30, 1, 13, "lily_pad");
        // giant mushrooms
        int[][] ms = {{28, 14}, {-28, -14}, {30, -22}, {-30, 28}, {26, 30}, {-26, -28}, {34, 4}, {-34, -6}};
        for (int[] m : ms) {
            box(f, m[0] - 3, -6, m[1] - 3, m[0] + 3, -1, m[1] + 3, "dirt"); box(f, m[0] - 3, 0, m[1] - 3, m[0] + 3, 0, m[1] + 3, "podzol");
            box(f, m[0], 1, m[1], m[0], 5, m[1], "mushroom_stem");
            box(f, m[0] - 3, 6, m[1] - 3, m[0] + 3, 7, m[1] + 3, "red_mushroom_block"); box(f, m[0] - 2, 8, m[1] - 2, m[0] + 2, 8, m[1] + 2, "red_mushroom_block");
            box(f, m[0] + 1, 5, m[1] + 1, m[0] + 1, 5, m[1] + 1, "shroomlight");
        }
        // the ring of giant trees (inner 16 at 56, outer 8 at 78), the first four of the inner ring carry treehouses
        for (int k = 0; k < 16; k++) {
            double a = k * Math.PI / 8 + 0.2;
            tree(f, c, (int) Math.round(56 * Math.cos(a)), (int) Math.round(56 * Math.sin(a)), 24, k % 4 == 0);
        }
        for (int k = 0; k < 8; k++) {
            double a = k * Math.PI / 4 + 0.6;
            tree(f, c, (int) Math.round(78 * Math.cos(a)), (int) Math.round(78 * Math.sin(a)), 30, false);
        }
    }

    private static void post(List<Fill> f, int x, int z) {
        box(f, x, 1, z, x, 3, z, "dark_oak_fence");
        box(f, x, 4, z, x, 4, z, "glowstone");
    }

    private static void tree(List<Fill> f, List<Chest> c, int cx, int cz, int h, boolean house) {
        box(f, cx - 3, -10, cz - 3, cx + 3, -1, cz + 3, "dirt"); box(f, cx - 3, 0, cz - 3, cx + 3, 0, cz + 3, "podzol"); box(f, cx - 3, 1, cz - 3, cx + 3, 3, cz + 3, AIR);
        box(f, cx - 6, h - 3, cz - 6, cx + 6, h - 1, cz + 6, "dark_oak_leaves");
        box(f, cx - 5, h, cz - 5, cx + 5, h + 2, cz + 5, "dark_oak_leaves");
        box(f, cx - 3, h + 3, cz - 3, cx + 3, h + 4, cz + 3, "dark_oak_leaves");
        box(f, cx - 1, 1, cz - 1, cx + 1, h + 2, cz + 1, "dark_oak_log");
        box(f, cx - 2, 1, cz, cx - 2, 2, cz, "dark_oak_log"); box(f, cx + 2, 1, cz, cx + 2, 2, cz, "dark_oak_log");
        box(f, cx, 1, cz - 2, cx, 2, cz - 2, "dark_oak_log"); box(f, cx, 1, cz + 2, cx, 2, cz + 2, "dark_oak_log");
        for (int s = -1; s <= 1; s += 2) {                                                  // lights hanging under the crown
            box(f, cx + 4 * s, h - 4, cz + 4 * s, cx + 4 * s, h - 4, cz + 4 * s, "shroomlight");
            box(f, cx + 3 * s, h - 4, cz - 3 * s, cx + 3 * s, h - 4, cz - 3 * s, "glowstone");
        }
        if (house) {
            box(f, cx - 5, 14, cz - 5, cx + 5, 14, cz + 5, "spruce_planks");
            box(f, cx - 5, 15, cz - 5, cx + 5, 15, cz - 5, "spruce_fence"); box(f, cx - 5, 15, cz + 5, cx + 5, 15, cz + 5, "spruce_fence");
            box(f, cx - 5, 15, cz - 5, cx - 5, 15, cz + 5, "spruce_fence"); box(f, cx + 5, 15, cz - 5, cx + 5, 15, cz + 5, "spruce_fence");
            box(f, cx + 5, 15, cz, cx + 5, 16, cz, AIR);                                    // the way in from the ramp
            box(f, cx - 4, 15, cz - 4, cx - 4, 15, cz - 4, "glowstone");
            box(f, cx + 4, 15, cz + 4, cx + 4, 15, cz + 4, "glowstone");
            for (int i = 1; i <= 13; i++) box(f, cx + 5 + (14 - i), i, cz - 1, cx + 5 + (14 - i), i, cz + 1, "spruce_planks");   // a ramp of full steps, three wide
            c.add(new Chest(cx - 3, 15, cz + 2, "minecraft:chests/village/village_taiga_house"));
        }
    }

    // ================================================================ Hidden Sea Temple (never writes air: it is under water)
    private static void sea(List<Fill> f, List<Chest> c) {
        // the courtyard, in four pieces so the way-home pad inside the old wall is never touched
        box(f, -50, -3, -50, 50, 0, -22, "prismarine_bricks"); box(f, -50, -3, 22, 50, 0, 50, "prismarine_bricks");
        box(f, -50, -3, -21, -22, 0, 21, "prismarine_bricks"); box(f, 22, -3, -21, 50, 0, 21, "prismarine_bricks");
        for (int x = -48; x <= 48; x += 8) for (int z = -48; z <= 48; z += 8) {
            if (Math.abs(x) < 24 && Math.abs(z) < 24) continue;
            if (Math.abs(x) <= 8 && z > 0) continue;
            box(f, x, 0, z, x, 0, z, "sea_lantern");
        }
        // four corner towers (walls only; the south wall keeps a doorway)
        for (int sx = -1; sx <= 1; sx += 2) for (int sz = -1; sz <= 1; sz += 2) {
            int cx = 36 * sx, cz = 36 * sz;
            box(f, cx - 5, 1, cz - 5, cx + 5, 18, cz - 5, "dark_prismarine");
            box(f, cx - 5, 1, cz - 5, cx - 5, 18, cz + 5, "dark_prismarine"); box(f, cx + 5, 1, cz - 5, cx + 5, 18, cz + 5, "dark_prismarine");
            box(f, cx - 5, 1, cz + 5, cx - 2, 18, cz + 5, "dark_prismarine"); box(f, cx + 2, 1, cz + 5, cx + 5, 18, cz + 5, "dark_prismarine");
            box(f, cx - 1, 5, cz + 5, cx + 1, 18, cz + 5, "dark_prismarine");
            box(f, cx - 6, 19, cz - 6, cx + 6, 19, cz + 6, "prismarine_bricks");
            for (int a = -1; a <= 1; a += 2) for (int b = -1; b <= 1; b += 2) box(f, cx + 6 * a, 20, cz + 6 * b, cx + 6 * a, 20, cz + 6 * b, "sea_lantern");
            box(f, cx, 20, cz, cx, 23, cz, "sea_lantern");
            box(f, cx, 1, cz, cx, 1, cz, "glowstone");
            for (int y = 4; y <= 16; y += 6) { box(f, cx - 5, y, cz, cx - 5, y, cz, "glass"); box(f, cx + 5, y, cz, cx + 5, y, cz, "glass"); }
        }
        // the lit causeway and the great arch
        for (int z = 26; z <= 48; z += 8) for (int s = -1; s <= 1; s += 2) {
            box(f, 5 * s, 1, z, 5 * s, 6, z, "dark_prismarine"); box(f, 5 * s, 7, z, 5 * s, 7, z, "sea_lantern");
        }
        box(f, -8, 1, 39, -6, 12, 41, "dark_prismarine"); box(f, 6, 1, 39, 8, 12, 41, "dark_prismarine");
        box(f, -8, 13, 39, 8, 15, 41, "prismarine_bricks"); box(f, -1, 16, 40, 1, 16, 40, "glowstone");
        // coral gardens
        int[][] gs = {{-30, 14}, {30, 14}, {-44, 0}, {44, 0}, {-30, -14}, {30, -14}, {-14, 44}, {20, -46}, {-44, 24}, {44, 24}, {-22, -36}, {22, -36}};
        for (int i = 0; i < gs.length; i++) {
            int x = gs[i][0], z = gs[i][1];
            box(f, x - 2, 1, z - 2, x + 2, 2, z + 2, CORAL[i % 5]);
            box(f, x - 1, 3, z - 1, x + 1, 3, z + 1, CORAL[(i + 1) % 5]);
            box(f, x, 4, z, x, 4, z, CORAL[(i + 2) % 5]);
        }
        // the Sacred Hall north of the lair, through the old north gate
        box(f, -14, -3, -50, 14, 0, -22, "prismarine_bricks");
        for (int x = -12; x <= 12; x += 2) for (int z = -48; z <= -24; z += 2) box(f, x, 0, z, x, 0, z, "sea_lantern");
        box(f, -14, 1, -50, 14, 12, -50, "dark_prismarine");
        box(f, -14, 1, -49, -14, 12, -22, "dark_prismarine"); box(f, 14, 1, -49, 14, 12, -22, "dark_prismarine");
        box(f, -14, 13, -50, 14, 13, -22, "dark_prismarine");
        for (int x = -8; x <= 8; x += 16) for (int z = -28; z >= -44; z -= 8) {
            box(f, x, 1, z, x, 12, z, "prismarine_bricks"); box(f, x, 13, z, x, 13, z, "sea_lantern");
        }
        box(f, -4, 1, -47, 4, 2, -43, "dark_prismarine"); box(f, -1, 3, -46, 1, 3, -44, "glowstone"); box(f, 0, 4, -45, 0, 6, -45, "sea_lantern");
        c.add(new Chest(-10, 1, -47, "minecraft:chests/underwater_ruin_big")); c.add(new Chest(10, 1, -47, "minecraft:chests/underwater_ruin_big"));
        c.add(new Chest(-10, 1, -25, "minecraft:chests/buried_treasure")); c.add(new Chest(10, 1, -25, "minecraft:chests/buried_treasure"));
        RealmSeabed.add(f, c);      // 5.39.0: the Seabed Temple of Black Clover (tiered city, temple maze, Gifso's arena, Leviathan's shrine), appended last
    }

    /** The bounding box of every fill (for the chunk bounds and the picture): {minX, maxX, minZ, maxZ}. */
    public static int[] bounds(Plan p) {
        int a = Integer.MAX_VALUE, b = Integer.MIN_VALUE, c = Integer.MAX_VALUE, d = Integer.MIN_VALUE;
        for (Fill f : p.fills()) { a = Math.min(a, f.x1()); b = Math.max(b, f.x2()); c = Math.min(c, f.z1()); d = Math.max(d, f.z2()); }
        return new int[]{a, b, c, d};
    }

}
