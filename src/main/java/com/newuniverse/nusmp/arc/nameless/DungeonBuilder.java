package com.newuniverse.nusmp.arc.nameless;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Why: places one floor of the Floating Island dungeon in the world, slowly, from {@link DungeonPlan}: an admin builds a floor at a point ({@code /multiverse nameless_boss dungeon build}) and the
 * walls, slab, ceiling and door openings appear over a few seconds, themed per floor, with the safe lantern in the safe rooms and the furnace and memory cell on floor 10. Bounds: at most
 * {@link #PER_TICK} blocks a tick, one job per level at a time, at most {@link #MAX_QUEUE} jobs waiting server wide, the floor must be within loaded chunks, nothing is placed outside the floor's own
 * box, and a job is dropped when its level unloads. Server only (no client class); no entity is spawned here.
 */
public final class DungeonBuilder {
    private DungeonBuilder() {}

    public static final int PER_TICK = 3000, MAX_QUEUE = 4;

    private static final class Job {
        final ServerLevel level;
        final int floor;
        final BlockPos origin;
        final int[] bb;
        int x, z, dy;
        long placed;
        boolean shaft;
        final int h;
        Job(ServerLevel level, int floor, BlockPos origin) {
            this.level = level; this.floor = floor; this.origin = origin;
            this.bb = DungeonPlan.bounds(floor); this.h = DungeonPlan.height(floor);
            this.x = bb[0]; this.z = bb[1]; this.dy = -1;
        }
    }

    private static final Deque<Job> QUEUE = new ArrayDeque<>();

    /** Queues a floor build; returns a refusal text or null when queued. */
    public static String start(ServerLevel level, int floor, BlockPos origin) { return start(level, floor, origin, true); }

    private static String start(ServerLevel level, int floor, BlockPos origin, boolean strict) {
        if (floor < 1 || floor > DungeonPlan.floors()) return "There is no floor " + floor + " (1 to " + DungeonPlan.floors() + ").";
        if (strict && QUEUE.size() >= MAX_QUEUE) return "Too many floors are waiting to be built.";
        if (strict) for (Job j : QUEUE) if (j.level == level) return "A floor is already being built in this world; wait for it to finish.";
        int[] bb = DungeonPlan.bounds(floor);
        int y1 = origin.getY() + DungeonPlan.height(floor) + 1;
        if (origin.getY() < level.getMinBuildHeight() + 2 || y1 >= level.getMaxBuildHeight()) return "That height does not fit the floor.";
        for (int x = bb[0]; x <= bb[2] + 15; x += 16) for (int z = bb[1]; z <= bb[3] + 15; z += 16) {
            int ax = origin.getX() + Math.min(x, bb[2]), az = origin.getZ() + Math.min(z, bb[3]);
            if (!level.hasChunk(ax >> 4, az >> 4)) return "Part of the floor is in an unloaded area; stand nearer the middle of loaded ground.";
        }
        QUEUE.add(new Job(level, floor, origin));
        return null;
    }

    /** Queues all ten floors one under the other (floor 1 at {@code top}), joined by ladder shafts. */
    public static String startAll(ServerLevel level, BlockPos top) {
        if (!QUEUE.isEmpty()) return "Wait for the floors that are already queued.";
        int n = DungeonPlan.floors();
        for (int f = 1; f <= n; f++) {
            BlockPos o = top.below(DungeonPlan.floorY(1) - DungeonPlan.floorY(f));
            String no = start(level, f, o, false);
            if (no != null) { QUEUE.clear(); return "Floor " + f + ": " + no; }
            QUEUE.peekLast().shaft = true;
        }
        return null;
    }

    public static int pending() { return QUEUE.size(); }

    static void onTick(ServerTickEvent.Post e) {
        Job j = QUEUE.peek();
        if (j == null) return;
        if (j.level.getServer() == null || !j.level.getServer().isRunning()) { QUEUE.clear(); return; }
        int budget = PER_TICK;
        DungeonLayoutData.Floor f = DungeonPlan.floor(j.floor);
        while (budget > 0 && j.x <= j.bb[2]) {
            DungeonPlan.Part p = DungeonPlan.partAt(j.floor, j.x, j.dy, j.z);
            if (p != DungeonPlan.Part.NONE) {
                j.level.setBlock(j.origin.offset(j.x, j.dy, j.z), stateFor(f.theme(), p, j.x, j.z, j.dy), 2);
                j.placed++;
                budget--;
            }
            if (++j.dy > j.h) { j.dy = -1; if (++j.z > j.bb[3]) { j.z = j.bb[1]; j.x++; } }
        }
        if (j.x > j.bb[2]) { QUEUE.poll(); finish(j); }
    }

    private static void finish(Job j) {
        int depth = DungeonPlan.shaftDepth(j.floor);
        int[] sc = DungeonPlan.centre(j.floor, "stairs_out");
        if (j.shaft && depth > 0 && sc != null) {                                                      // a ladder from this floor's air level down to the next floor's
            for (int dy = -depth; dy <= 0; dy++) {
                BlockPos at = j.origin.offset(sc[0], dy, sc[1]);
                j.level.setBlock(at.east(), block(DungeonPlan.theme(j.floor), "wall").defaultBlockState(), 2);
                j.level.setBlock(at, Blocks.LADDER.defaultBlockState().setValue(net.minecraft.world.level.block.LadderBlock.FACING, net.minecraft.core.Direction.WEST), 2);
            }
        }
        String safe = DungeonPlan.safeRoom(j.floor);
        if (safe != null) {
            int[] c = DungeonPlan.centre(j.floor, safe);
            if (c != null) {
                BlockPos at = j.origin.offset(c[0], DungeonPlan.height(j.floor) - 1, c[1]);
                j.level.setBlock(at, Blocks.CHAIN.defaultBlockState(), 2);
                j.level.setBlock(at.below(), Blocks.SOUL_LANTERN.defaultBlockState().setValue(net.minecraft.world.level.block.LanternBlock.HANGING, true), 2);
            }
        }
        layTraps(j);
        if (j.floor == 10) {
            int[] f = DungeonPlan.centre(10, "furnace"), m = DungeonPlan.centre(10, "memory_cell");
            if (f != null) j.level.setBlock(j.origin.offset(f[0], 0, f[1]), Blocks.BLAST_FURNACE.defaultBlockState(), 2);       // the Grudge Furnace (its cores come later)
            if (m != null) j.level.setBlock(j.origin.offset(m[0], 0, m[1]), Blocks.RESPAWN_ANCHOR.defaultBlockState(), 2);       // the Memory Cell's anchor
        }
    }

    /** The pack's traps, laid at the floor's slab level: falling floor (3, gallery), poison mist (5, gallery), chain bridge over water (7, gallery), teleport trap (10, corridor). */
    private static void layTraps(Job j) {
        String safe = DungeonPlan.safeRoom(j.floor);
        int[] sr = safe == null ? null : DungeonPlan.centre(j.floor, safe);
        if (sr != null) DungeonTraps.lay(j.level, j.origin.offset(sr[0], -1, sr[1]), DungeonTraps.Kind.SAFE);
        String room = j.floor == 10 ? "trap_corridor" : j.floor == 1 ? "monster_hall" : "gallery";
        int[] c = DungeonPlan.centre(j.floor, room);
        if (c == null) return;
        BlockPos at = j.origin.offset(c[0], -1, c[1]);
        switch (j.floor) {
            case 1 -> DungeonTraps.lay(j.level, at, DungeonTraps.Kind.WAVES);
            case 3 -> DungeonTraps.lay(j.level, at, DungeonTraps.Kind.FALLING);
            case 5 -> DungeonTraps.lay(j.level, at, DungeonTraps.Kind.POISON);
            case 10 -> DungeonTraps.lay(j.level, at, DungeonTraps.Kind.TELEPORT);
            case 7 -> {                                                                                   // a water pit across the gallery with a three-wide mud-brick bridge and chain posts
                int hw = 8;
                for (int x = -hw; x <= hw; x++) for (int z = -3; z <= 3; z++) {
                    BlockPos p = at.offset(x, 0, z);
                    for (int d = 0; d <= 3; d++) j.level.setBlock(p.below(d), d == 3 ? Blocks.MUD_BRICKS.defaultBlockState() : Blocks.WATER.defaultBlockState(), 2);
                    if (Math.abs(z) <= 1) j.level.setBlock(p, Blocks.MUD_BRICK_SLAB.defaultBlockState(), 2);
                }
                for (int x = -hw; x <= hw; x += 4) for (int s = -1; s <= 1; s += 2) {
                    BlockPos post = at.offset(x, 1, 2 * s);
                    j.level.setBlock(post, Blocks.CHAIN.defaultBlockState(), 2);
                    j.level.setBlock(post.above(), Blocks.CHAIN.defaultBlockState(), 2);
                }
            }
            default -> { }
        }
    }

    static BlockState stateFor(String theme, DungeonPlan.Part p, int x, int z, int dy) {
        return switch (p) {
            case AIR, DOOR -> Blocks.AIR.defaultBlockState();
            case FLOOR -> block(theme, "floor").defaultBlockState();
            case CEILING -> block(theme, "ceiling").defaultBlockState();
            default -> block(theme, ((x + z + dy) & 7) == 0 ? "accent" : "wall").defaultBlockState();
        };
    }

    /** The vanilla block ids per theme and role (all exist in 1.21.1; an unknown id falls back to stone bricks). */
    static String blockId(String theme, String role) {
        return switch (theme) {
            case "blue_ashlar" -> switch (role) { case "floor" -> "minecraft:polished_deepslate"; case "ceiling" -> "minecraft:deepslate_tiles"; case "accent" -> "minecraft:lapis_block"; default -> "minecraft:deepslate_bricks"; };
            case "blue_ashlar_gold" -> switch (role) { case "floor" -> "minecraft:polished_deepslate"; case "ceiling" -> "minecraft:deepslate_tiles"; case "accent" -> "minecraft:gold_block"; default -> "minecraft:cracked_deepslate_bricks"; };
            case "rooted_chains" -> switch (role) { case "floor" -> "minecraft:mud_bricks"; case "ceiling" -> "minecraft:packed_mud"; case "accent" -> "minecraft:chain"; default -> "minecraft:mud_bricks"; };
            case "grudge_cavern" -> switch (role) { case "floor" -> "minecraft:blackstone"; case "ceiling" -> "minecraft:blackstone"; case "accent" -> "minecraft:crying_obsidian"; default -> "minecraft:polished_blackstone_bricks"; };
            case "circuit_hall" -> switch (role) { case "floor" -> "minecraft:cobblestone"; case "ceiling" -> "minecraft:polished_blackstone"; case "accent" -> "minecraft:red_nether_bricks"; default -> "minecraft:polished_blackstone_bricks"; };
            default -> "minecraft:stone_bricks";
        };
    }

    private static Block block(String theme, String role) {
        Block b = BuiltInRegistries.BLOCK.get(ResourceLocation.parse(blockId(theme, role)));
        return b == Blocks.AIR ? Blocks.STONE_BRICKS : b;
    }
}
