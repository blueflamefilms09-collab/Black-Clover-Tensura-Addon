package com.newuniverse.nusmp.arc.arena;

import java.util.List;

import static com.newuniverse.nusmp.arc.arena.ArenaPart.*;

/**
 * Why: the top of the floating island where Nameless, King of the Dead, waits (the quest of Jean du Vix carries the party here): a round floor of dark blue-grey deepslate bricks, a cracked patch
 * here and there, two inlaid rings, a dais with an amethyst rune in the middle where the boss stands, six gold-banded pillars with soul lanterns, a low ruined rim (two to four blocks high, never lower
 * than two, so nobody can walk off it) and a way home on each of the four sides. It is NOT in {@link ArenaShapes#all()} (that list is pinned at six): {@link ArenaShapes#forCharacter} asks
 * {@link #byId} for a character that names {@code nameless_island}. Pure arithmetic: see {@link ArenaShape}. Build size is about 12,000 blocks, done once per site by the arena builder.
 */
public final class NamelessIslandShape extends AbstractArenaShape {
    public static final String ID = "nameless_island";
    public static final ArenaShape INSTANCE = new NamelessIslandShape();

    private static final double WALL_FROM = 27.5, WALL_TO = 30.0, DAIS = 4.5;
    private static final int[][] PILLARS = {ArenaKit.at(19.0, 0.0), ArenaKit.at(19.0, 60.0), ArenaKit.at(19.0, 120.0), ArenaKit.at(19.0, 180.0), ArenaKit.at(19.0, 240.0), ArenaKit.at(19.0, 300.0)};

    private NamelessIslandShape() {
        super(ID, "The Floating Island of the Dead", 31, ArenaKit.palette(
                FOUNDATION, "deepslate", FLOOR_A, "deepslate_bricks", FLOOR_B, "polished_deepslate", FLOOR_CRACKED, "cracked_deepslate_bricks", INLAY, "polished_blackstone_bricks",
                DAIS_BASE, "deepslate_bricks", DAIS_TOP, "polished_blackstone", DAIS_EDGE, "chiseled_deepslate", DAIS_RUNE, "amethyst_block", WALL, "cracked_deepslate_bricks",
                WALL_CAP, "deepslate_brick_slab", PILLAR, "polished_blackstone", PILLAR_BAND, "gold_block", PILLAR_CAP, "chiseled_polished_blackstone", LANTERN, "soul_lantern[hanging=false]",
                SIGIL_PAD, "polished_blackstone", SIGIL, "lodestone"),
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
            int h = 2 + (int) (ArenaKit.n(dx, dz, 7) * 3.0);            // a ruined rim: 2 to 4 blocks above the floor
            out.add(new ArenaCell(0, WALL));
            for (int dy = 1; dy <= h; dy++) out.add(new ArenaCell(dy, WALL));
            return;
        }
        if (r <= DAIS) {
            out.add(new ArenaCell(0, DAIS_BASE));
            out.add(new ArenaCell(1, r <= 1.3 ? DAIS_RUNE : r > 3.4 ? DAIS_EDGE : DAIS_TOP));
            return;
        }
        boolean ring = Math.abs(r - 10.0) <= 0.55 || Math.abs(r - 24.0) <= 0.55;
        out.add(new ArenaCell(0, onSigilPad(dx, dz) ? SIGIL_PAD : ring ? INLAY : ArenaKit.n(dx, dz, 3) < 0.12 ? FLOOR_CRACKED : ((dx + dz) & 1) == 0 ? FLOOR_A : FLOOR_B));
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
