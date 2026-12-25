package com.newuniverse.nusmp.arc.arena;

import java.util.List;

import static com.newuniverse.nusmp.arc.arena.ArenaPart.*;

/**
 * Why: the top of the floating island where Nameless, King of the Dead, waits (the quest of Jean du Vix carries the party here): a round floor of dark blue-grey deepslate bricks, a cracked patch
 * here and there, two inlaid rings, a dais with an amethyst rune in the middle where the boss stands, six gold-banded pillars with soul lanterns, six tall watch-towers and a bone-toothed ruined rim, eight rune spokes, a glowing crying-obsidian ring, soul-soil and sculk patches, twelve bone spikes and scattered graves with skulls (all static blocks: no entities, no per-tick cost), a low ruined rim (two to four blocks high, never lower
 * than two, so nobody can walk off it) and a way home on each of the four sides. It is NOT in {@link ArenaShapes#all()} (that list is pinned at six): {@link ArenaShapes#forCharacter} asks
 * {@link #byId} for a character that names {@code nameless_island}. Pure arithmetic: see {@link ArenaShape}. Build size is about 12,000 blocks, done once per site by the arena builder.
 */
public final class NamelessIslandShape extends AbstractArenaShape {
    public static final String ID = "nameless_island";
    public static final ArenaShape INSTANCE = new NamelessIslandShape();

    private static final double WALL_FROM = 27.5, WALL_TO = 30.0, DAIS = 4.5;
    private static final int[][] PILLARS = {ArenaKit.at(19.0, 0.0), ArenaKit.at(19.0, 60.0), ArenaKit.at(19.0, 120.0), ArenaKit.at(19.0, 180.0), ArenaKit.at(19.0, 240.0), ArenaKit.at(19.0, 300.0)};

    private static final int[][] TOWERS = {ArenaKit.at(28.5, 30.0), ArenaKit.at(28.5, 90.0), ArenaKit.at(28.5, 150.0), ArenaKit.at(28.5, 210.0), ArenaKit.at(28.5, 270.0), ArenaKit.at(28.5, 330.0)};
    private static final int[][] BONES = {ArenaKit.at(15.5, 15.0), ArenaKit.at(15.5, 45.0), ArenaKit.at(15.5, 75.0), ArenaKit.at(15.5, 105.0), ArenaKit.at(15.5, 135.0), ArenaKit.at(15.5, 165.0),
            ArenaKit.at(15.5, 195.0), ArenaKit.at(15.5, 225.0), ArenaKit.at(15.5, 255.0), ArenaKit.at(15.5, 285.0), ArenaKit.at(15.5, 315.0), ArenaKit.at(15.5, 345.0)};

    /** Pillars, ways home and arrival spots keep clear of graves. */
    private static boolean nearFixtures(int dx, int dz) {
        for (int[] p : PILLARS) if (ArenaKit.near(dx, dz, p[0], p[1], 2.5)) return true;
        for (int[] q : new int[][] {{23, 0}, {0, 23}, {-23, 0}, {0, -23}}) if (ArenaKit.near(dx, dz, q[0], q[1], 3.0)) return true;
        return false;
    }

    private NamelessIslandShape() {
        super(ID, "The Floating Island of the Dead", 31, ArenaKit.palette(
                FOUNDATION, "deepslate", FLOOR_A, "deepslate_bricks", FLOOR_B, "polished_deepslate", FLOOR_CRACKED, "cracked_deepslate_bricks", INLAY, "polished_blackstone_bricks",
                DAIS_BASE, "deepslate_bricks", DAIS_TOP, "polished_blackstone", DAIS_EDGE, "chiseled_deepslate", DAIS_RUNE, "amethyst_block", WALL, "cracked_deepslate_bricks",
                WALL_CAP, "deepslate_brick_slab", PILLAR, "polished_blackstone", PILLAR_BAND, "gold_block", PILLAR_CAP, "chiseled_polished_blackstone", LANTERN, "soul_lantern[hanging=false]",
                SIGIL_PAD, "polished_blackstone", SIGIL, "lodestone",
                GRAVE, "cobbled_deepslate_wall[up=true]", SKULL, "skeleton_skull[rotation=8]", CRYING, "crying_obsidian", BONE, "bone_block[axis=y]", SOUL_PATCH, "soul_soil",
                SCULK_PATCH, "sculk", TOWER_RUNE, "chiseled_polished_blackstone"),
                new int[] {0, 0}, new int[][] {{23, 0}, {0, 23}, {-23, 0}, {0, -23}});
    }

    /** The island's arena for a named id, or null. */
    public static ArenaShape byId(String id) { return id != null && ID.equalsIgnoreCase(id.trim()) ? INSTANCE : null; }

    @Override
    protected int[][] arrival(int n) { return ArenaKit.arc(n, 12.0, 90.0, 3.0); }

    @Override
    protected void fill(int dx, int dz, List<ArenaCell> out) {
        double r = ArenaKit.r(dx, dz);
        if (r > WALL_TO) return;
        out.add(new ArenaCell(-2, FOUNDATION));
        out.add(new ArenaCell(-1, FOUNDATION));
        if (r >= WALL_FROM) {
            for (int[] t : TOWERS) {                                                         // six broken watch-towers on the rim: tall, banded in gold, a soul lantern on each
                if (ArenaKit.near(dx, dz, t[0], t[1], 1.7)) {
                    out.add(new ArenaCell(0, WALL));
                    for (int dy = 1; dy <= 11; dy++) out.add(new ArenaCell(dy, dy == 4 || dy == 8 ? PILLAR_BAND : dy == 6 ? TOWER_RUNE : WALL));
                    out.add(new ArenaCell(12, PILLAR_CAP));
                    if (dx == t[0] && dz == t[1]) out.add(new ArenaCell(13, LANTERN));
                    return;
                }
            }
            int h = 2 + (int) (ArenaKit.n(dx, dz, 7) * 3.0);            // a ruined rim: 2 to 4 blocks above the floor
            out.add(new ArenaCell(0, WALL));
            for (int dy = 1; dy <= h; dy++) out.add(new ArenaCell(dy, WALL));
            if (((dx + dz) & 1) == 0) out.add(new ArenaCell(h + 1, BONE));                   // a jagged crown of bone blocks, like teeth
            return;
        }
        if (r <= DAIS) {
            out.add(new ArenaCell(0, DAIS_BASE));
            out.add(new ArenaCell(1, r <= 1.3 ? DAIS_RUNE : r > 3.4 ? DAIS_EDGE : DAIS_TOP));
            return;
        }
        boolean ring = Math.abs(r - 10.0) <= 0.55 || Math.abs(r - 24.0) <= 0.55;
        double a = ArenaKit.deg(dx, dz), spoke = Math.abs(((a % 45.0) + 45.0) % 45.0 - 0.0);
        boolean onSpoke = r >= 9.0 && r <= 24.5 && Math.min(spoke, 45.0 - spoke) * Math.PI / 180.0 * r <= 0.7;                    // eight rune spokes run out from the dais
        boolean glow = Math.abs(r - 8.0) <= 0.5 && ((dx + dz) & 1) == 0;                                                         // a ring of glowing crying obsidian round the dais
        int patch = ArenaKit.hash(Math.floorDiv(dx, 4), Math.floorDiv(dz, 4), 11) & 7;                                           // 4x4 patches of soul soil and sculk: the ground of the dead
        ArenaPart floor = onSigilPad(dx, dz) ? SIGIL_PAD : glow ? CRYING : (ring || onSpoke) ? INLAY : r > 12.0 && patch == 0 ? SOUL_PATCH : r > 12.0 && patch == 1 ? SCULK_PATCH
                : ArenaKit.n(dx, dz, 3) < 0.12 ? FLOOR_CRACKED : ((dx + dz) & 1) == 0 ? FLOOR_A : FLOOR_B;
        out.add(new ArenaCell(0, floor));
        for (int[] b : BONES) {                                                                  // twelve bone spikes in a ring, each a column of bone blocks of its own height
            if (b[0] == dx && b[1] == dz) {
                int top = 3 + (int) (ArenaKit.n(dx, dz, 5) * 3.0);
                for (int dy = 1; dy <= top; dy++) out.add(new ArenaCell(dy, BONE));
                return;
            }
        }
        if (r >= 15.0 && r <= 26.0 && !ring && !onSpoke && !nearFixtures(dx, dz) && ArenaKit.n(dx, dz, 21) < 0.012) {            // graves: a low wall with, half the time, a skull on top
            out.add(new ArenaCell(1, GRAVE));
            if (ArenaKit.n(dx, dz, 22) < 0.5) out.add(new ArenaCell(2, SKULL));
            return;
        }
        if (onSigil(dx, dz)) {
            out.add(new ArenaCell(1, SIGIL));
            return;
        }
        for (int[] p : PILLARS) {
            if (p[0] != dx || p[1] != dz) continue;
            for (int dy = 1; dy <= 6; dy++) out.add(new ArenaCell(dy, dy == 3 ? PILLAR_BAND : PILLAR));
            out.add(new ArenaCell(7, PILLAR_CAP));
            out.add(new ArenaCell(8, LANTERN));
            return;
        }
    }
}
