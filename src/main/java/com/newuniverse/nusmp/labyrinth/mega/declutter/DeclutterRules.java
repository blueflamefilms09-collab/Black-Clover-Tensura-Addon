package com.newuniverse.nusmp.labyrinth.mega.declutter;

import java.util.List;
import java.util.Set;

/**
 * Why: 5.14.0, the owner asked to declutter and simplify the Mega-Dungeon because its world takes a lot of storage on the server, with "so many doors and light sources and entity blocks that
 * are not used: so many chests and barrels with nothing in them". The 706 room templates hold 5,110 chiseled bookshelves, 1,979 barrels and 77 chests with no contents, 182 blast furnaces, smokers,
 * furnaces and lecterns, about 115,000 chains, 25,000 sea lanterns, 14,000 lanterns, 3,500 trapdoors and thousands of cobwebs, carpets, banners and skulls (audit in docs/labyrinth/mega_declutter.md).
 * Every block entity is saved in the region file, and every extra block kind widens the chunk section palette, so this is the pure rule set a placement-time processor ({@link DeclutterProcessor})
 * applies to the blocks of a room while it is built: the templates and the old worlds stay as they are, only NEW floors are simpler, and {@link Settings#enabled} off gives the old rooms back.
 *
 * <p>Pure (block ids as strings): a decision is a function of the block id, whether it holds anything, whether a rest / furniture marker stands on it, its position and the settings, so the same block
 * is always decided the same way (a piece placed twice, or once per chunk, never disagrees) and the thinning is by position hash, never by a random draw. Two invariants the tests pin: the two halves of
 * a door share one decision (they are decided on the lower half's position), and a hanging lantern is kept only where its chain column is kept (the chain keeps at least the lights' share), so nothing
 * floats and nothing is left as half a door.
 *
 * <p>Worst case (rule 11): one string switch per block of a piece at generation time, only for the ids in {@link #candidates()} (the processor skips everything else with one set lookup); no tick work,
 * no packet, nothing kept in memory. It only removes or merges blocks: a room never gets MORE block entities or blocks than before.
 */
public final class DeclutterRules {
    private DeclutterRules() {}

    /** The answer for blocks the rules leave alone. */
    public static final String KEEP = null;
    public static final String AIR = "minecraft:air";
    /** What a removed full light block (sea lantern, shroomlight, glowstone, froglight) or an unused furnace becomes, so no wall gets a hole. */
    public static final String SOLID = "minecraft:deepslate_tiles";
    public static final String BOOKSHELF = "minecraft:bookshelf";

    /** What stays: the share of each kind that is kept (0 = none, 1 = all). Everything off ({@link #OFF}) is the old rooms. */
    public record Settings(boolean enabled, boolean emptyContainers, boolean unusedEntities, boolean simplifyStone,
                           double lights, double doors, double trapdoors, double chains, double decor) {
        public Settings {
            lights = clamp(lights);
            doors = clamp(doors);
            trapdoors = clamp(trapdoors);
            chains = clamp(chains);
            decor = clamp(decor);
        }
    }

    public static final Settings DEFAULT = new Settings(true, true, true, true, 0.40, 0.34, 0.25, 0.50, 0.30);
    public static final Settings OFF = new Settings(false, false, false, false, 1, 1, 1, 1, 1);

    private static final int SALT_COLUMN = 0x1f3d5b79, SALT_DOOR = 0x2c6e4a11, SALT_TRAP = 0x3b9a7c35, SALT_DECOR = 0x4d17e8a3, SALT_VINE = 0x5e8f2b6d, SALT_PATCH = 0x6a41c9f7;

    private static final Set<String> FULL_LIGHTS = Set.of("sea_lantern", "shroomlight", "glowstone", "verdant_froglight", "ochre_froglight", "pearlescent_froglight", "redstone_lamp");
    private static final Set<String> SMALL_LIGHTS = Set.of("lantern", "soul_lantern", "torch", "wall_torch", "soul_torch", "soul_wall_torch", "end_rod", "light", "campfire", "soul_campfire");
    private static final Set<String> UNUSED_SOLID = Set.of("furnace", "blast_furnace", "smoker", "dispenser", "dropper");
    private static final Set<String> UNUSED_AIR = Set.of("lectern", "decorated_pot", "flower_pot");
    private static final Set<String> CLIMBING = Set.of("vine", "glow_lichen", "cave_vines", "cave_vines_plant", "hanging_roots");
    private static final Set<String> SIMPLE_DECOR = Set.of("cobweb", "moss_carpet");

    /** The id of the plain block a cracked stone brick or tile turns into; null for any other block. */
    public static String plain(String n) {
        return switch (n) {
            case "cracked_deepslate_bricks" -> "minecraft:deepslate_bricks";
            case "cracked_deepslate_tiles" -> "minecraft:deepslate_tiles";
            case "cracked_stone_bricks" -> "minecraft:stone_bricks";
            case "cracked_nether_bricks" -> "minecraft:nether_bricks";
            case "cracked_polished_blackstone_bricks" -> "minecraft:polished_blackstone_bricks";
            default -> null;
        };
    }

    /** true for the vanilla block names the rules may touch (the processor tests a block against this set first, so the other 99 percent cost one lookup). */
    public static boolean candidate(String n) {
        return n.equals("chest") || n.equals("trapped_chest") || n.equals("barrel") || n.endsWith("shulker_box") || n.equals("chiseled_bookshelf")
                || UNUSED_SOLID.contains(n) || UNUSED_AIR.contains(n) || n.startsWith("potted_") || n.endsWith("_door") || n.endsWith("trapdoor") || n.equals("chain")
                || FULL_LIGHTS.contains(n) || SMALL_LIGHTS.contains(n) || n.endsWith("candle") || CLIMBING.contains(n) || SIMPLE_DECOR.contains(n) || n.endsWith("_carpet")
                || n.endsWith("_banner") || n.endsWith("_skull") || (n.endsWith("_head") && !n.equals("piston_head")) || plain(n) != null;
    }

    /** Every name the rules know, for tests and the processor's lookup set. */
    public static List<String> candidates() {
        java.util.ArrayList<String> out = new java.util.ArrayList<>();
        for (String n : new String[]{"chest", "trapped_chest", "barrel", "shulker_box", "chiseled_bookshelf", "lectern", "decorated_pot", "flower_pot", "chain", "cobweb", "moss_carpet", "light"}) out.add(n);
        out.addAll(UNUSED_SOLID); out.addAll(FULL_LIGHTS); out.addAll(SMALL_LIGHTS); out.addAll(CLIMBING);
        for (String n : new String[]{"cracked_deepslate_bricks", "cracked_deepslate_tiles", "cracked_stone_bricks", "cracked_nether_bricks", "cracked_polished_blackstone_bricks"}) out.add(n);
        return out;
    }

    /**
     * What replaces this block: {@link #KEEP} (null) to leave it, or the id of the block to place instead ({@link #AIR}, {@link #SOLID}, {@link #BOOKSHELF}, a plain stone).
     *
     * @param id          the full block id, {@code minecraft:chest}; any other namespace is never touched (the Gatekeeper door, the mod's own blocks)
     * @param hasContents the block entity holds items or a loot table (a container with either is never removed)
     * @param marked      a rest, hearth, seat, bed or furniture marker stands on it (the generator saved the marker, the block is the thing the player uses)
     * @param prop        the door's {@code half} ({@code lower} / {@code upper}) or the chain's {@code axis}; null otherwise
     */
    public static String decide(String id, boolean hasContents, boolean marked, int x, int y, int z, String prop, Settings s) {
        if (!s.enabled() || id == null || !id.startsWith("minecraft:")) return KEEP;
        String n = id.substring(10);
        if (n.equals("chest") || n.equals("trapped_chest") || n.equals("barrel") || n.endsWith("shulker_box")) return s.emptyContainers() && !hasContents && !marked ? AIR : KEEP;
        if (n.equals("chiseled_bookshelf")) return s.unusedEntities() && !marked ? BOOKSHELF : KEEP;
        if (UNUSED_SOLID.contains(n)) return s.unusedEntities() && !marked ? SOLID : KEEP;
        if (UNUSED_AIR.contains(n) || n.startsWith("potted_")) return s.unusedEntities() && !marked ? AIR : KEEP;
        if (n.endsWith("_door")) {
            int lowerY = "upper".equals(prop) ? y - 1 : y;
            return marked || unit(x, lowerY, z, SALT_DOOR) < s.doors() ? KEEP : AIR;
        }
        if (n.endsWith("trapdoor")) return unit(x, y, z, SALT_TRAP) < s.trapdoors() ? KEEP : AIR;
        if (n.equals("chain")) {
            if (prop != null && !prop.equals("y")) return KEEP;                                  // a horizontal chain is a rail or a brace: left whole
            return column(x, z) < Math.max(s.chains(), s.lights()) ? KEEP : AIR;
        }
        if (FULL_LIGHTS.contains(n)) return column(x, z) < s.lights() ? KEEP : SOLID;
        if (SMALL_LIGHTS.contains(n) || n.endsWith("candle")) return marked || column(x, z) < s.lights() ? KEEP : AIR;
        if (CLIMBING.contains(n)) return unit(x, 0, z, SALT_VINE) < s.decor() ? KEEP : AIR;
        if (n.endsWith("_carpet") || n.equals("moss_carpet")) return unit(x >> 2, y, z >> 2, SALT_PATCH) < s.decor() ? KEEP : AIR;
        if (n.equals("cobweb") || n.endsWith("_banner") || n.endsWith("_skull") || (n.endsWith("_head") && !n.equals("piston_head"))) return unit(x, y, z, SALT_DECOR) < s.decor() ? KEEP : AIR;
        if (s.simplifyStone()) return plain(n);
        return KEEP;
    }

    /** The one value a whole vertical column shares, so a chain and the lantern on it are kept or lost together. */
    static double column(int x, int z) { return unit(x, 0, z, SALT_COLUMN); }

    /** A fixed pseudo-random value in [0, 1) of a position and a salt (SplitMix64): the same position always gives the same value. */
    public static double unit(int x, int y, int z, int salt) {
        long h = ((long) x * 0x9E3779B97F4A7C15L) ^ ((long) y * 0xC2B2AE3D27D4EB4FL) ^ ((long) z * 0x165667B19E3779F9L) ^ ((long) salt * 0xD6E8FEB86659FD93L);
        h += 0x9E3779B97F4A7C15L;
        h = (h ^ (h >>> 30)) * 0xBF58476D1CE4E5B9L;
        h = (h ^ (h >>> 27)) * 0x94D049BB133111EBL;
        h ^= h >>> 31;
        return (h >>> 11) * 0x1.0p-53;
    }

    private static double clamp(double v) { return Double.isNaN(v) ? 1.0 : Math.max(0.0, Math.min(1.0, v)); }
}
