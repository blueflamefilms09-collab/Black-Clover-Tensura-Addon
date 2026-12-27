package com.newuniverse.nusmp.gacha;

import com.newuniverse.nusmp.NUGameRules;
import com.newuniverse.nusmp.book.SpellRuntime;
import com.newuniverse.nusmp.book.TreeRestore;
import com.newuniverse.nusmp.dungeon.DungeonGuard;
import com.newuniverse.nusmp.skill.kit.FollowerFx;
import com.newuniverse.nusmp.vfx.VfxSpawn;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.features.TreeFeatures;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.BlockSnapshot;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

/**
 * The real tree behind the World-Tree Guardian ("The Tree Still Stands"): a vanilla oak of real blocks that comes up from the ground layer by layer and is taken back from the top down, as {@code book.WorldTreeBook} does with its
 * trees. Only air, wild leaves and small plants give way; what the tree did not place is never touched. The whole tree is in {@link TreeRestore} (saved) before its first block stands, so a restart or a crash cannot leave it behind.
 * <p>Worst case per tree: the generator runs once and is undone in the same tick without a packet or a neighbour update (at most {@link #MAX_BLOCKS} blocks kept), then at most that many blocks are set over {@link #RISE} ticks and taken
 * back over {@link #FALL}; between them an empty check per tick. One small entity search per layer. Never more than {@link #PER_SERVER} trees; no chunk is loaded.
 */
public final class FollowerTree {
    private FollowerTree() {}

    public static final int MAX_BLOCKS = 700, PER_SERVER = 6;
    /** Ticks from the cast until the trunk breaks through, then until the last leaf; and how long it takes to go. {@code vfx.client.follower.magic.TreeStillStands} is drawn to the same numbers. */
    public static final int BREAK = 12, RISE = 30, FALL = 30;
    private static final double BEHIND = 4.2;
    private static final int REACH = 12, ROOM = 9;
    /** The effect that goes with the end of the tree; nothing is sent while the effect table does not know it. */
    private static final String FADE = "wtree_the_tree_goes_home";

    /** The trees that stand: caster and the game time from which another may grow. Weak, so a closed world does not count against the next one. */
    private static final Map<MinecraftServer, Map<UUID, Long>> STANDING = new WeakHashMap<>();

    private record Piece(BlockPos pos, BlockState state, BlockState before, int up, int down) {}

    /** Grows the tree 4-5 blocks behind the caster; it is gone again {@code ticks} after the cast. False = no room, switched off, or too many trees: then nothing at all was changed. */
    public static boolean grow(ServerLevel level, LivingEntity caster, int ticks) { return grow(level, caster, ticks, false); }

    /** {@code great} = a dark oak with its thick trunk instead of the large oak. */
    public static boolean grow(ServerLevel level, LivingEntity caster, int ticks, boolean great) {
        if (!NUGameRules.followerTrees(level)) return false;
        long now = level.getGameTime();
        Map<UUID, Long> standing = STANDING.computeIfAbsent(level.getServer(), s -> new HashMap<>());
        standing.values().removeIf(until -> until <= now);
        if (standing.size() >= PER_SERVER || standing.containsKey(caster.getUUID())) return false;

        int stay = Math.max(ticks, BREAK + RISE + FALL + 10);
        Vec3 look = caster.getLookAngle(), dir = new Vec3(look.x, 0, look.z);
        dir = dir.lengthSqr() < 1e-6 ? Vec3.directionFromRotation(0, caster.getYRot()) : dir.normalize();
        BlockPos foot = foot(level, caster.position().subtract(dir.scale(BEHIND)));
        if (foot == null) foot = foot(level, caster.position().subtract(dir.scale(BEHIND + 0.8)));
        if (foot == null) return false;
        List<Piece> tree = plan(level, foot, great, stay);
        if (tree.isEmpty()) return false;

        Map<BlockPos, BlockState> placed = new LinkedHashMap<>(), before = new HashMap<>();
        for (Piece p : tree) { placed.put(p.pos, p.state); before.put(p.pos, p.before); }
        Runnable forget = TreeRestore.get(level.getServer()).add(level, now + stay + 20, placed, before);
        standing.put(caster.getUUID(), now + stay + 20);

        BlockPos at = foot;
        Vec3 ahead = dir;
        boolean[] ours = new boolean[tree.size()];
        boolean[] unseen = {false};                                              // a block we could not reach to take back: the saved list must do it
        SpellRuntime.zone(level, stay + 1, 1, age -> {
            if (age == BREAK) level.playSound(null, at, SoundEvents.ROOTED_DIRT_PLACE, SoundSource.BLOCKS, 1.6f, 0.7f);
            if (age >= BREAK && age <= BREAK + RISE) place(level, tree, ours, age);
            if (age == stay - FALL) {
                if (!FollowerSounds.play(level, Vec3.atBottomCenterOf(at), "tree_vanish", 1.4f)) level.playSound(null, at, SoundEvents.AZALEA_LEAVES_BREAK, SoundSource.BLOCKS, 1.6f, 0.7f);
                FollowerFx.Move m = FollowerFx.of(FADE);
                Vec3 base = Vec3.atBottomCenterOf(at);
                if (m != null) VfxSpawn.send(level, FollowerFx.pack(m.index(), base, base.add(ahead), m.ticks() + 1, 1f, -1, new int[FollowerFx.MARKS]));
            }
            if (age >= stay - FALL && age <= stay) unseen[0] |= takeBack(level, tree, ours, age);
            if (age == stay && !unseen[0]) forget.run();                         // all of it is dealt with: the saved copy must not look at these places again
        });
        return true;
    }

    /** The spot in this column, near the height given, with solid ground under it and room for a trunk; null when there is none. */
    private static BlockPos foot(ServerLevel level, Vec3 near) {
        BlockPos top = BlockPos.containing(near.x, near.y + 2.01, near.z);
        if (!level.hasChunksAt(top.offset(-REACH - 4, 0, -REACH - 4), top.offset(REACH + 4, 0, REACH + 4))) return null;
        for (int d = 0; d <= 4; d++) {
            BlockPos p = top.below(d);
            if (!givesWay(level.getBlockState(p))) continue;
            if (!level.getBlockState(p.below()).isFaceSturdy(level, p.below(), Direction.UP)) continue;
            for (int h = 1; h < ROOM; h++) if (!givesWay(level.getBlockState(p.above(h)))) return null;
            return p;
        }
        return null;
    }

    /** What the tree may stand in: air, leaves nobody placed, grass and flowers, a layer of snow. No water, no fire, nothing with contents. */
    private static boolean givesWay(BlockState s) {
        if (s.isAir()) return true;
        if (!s.getFluidState().isEmpty() || s.hasBlockEntity()) return false;
        if (s.is(BlockTags.LEAVES)) return s.hasProperty(LeavesBlock.PERSISTENT) && !s.getValue(LeavesBlock.PERSISTENT);
        return s.is(BlockTags.REPLACEABLE_BY_TREES) || s.is(Blocks.SNOW) && s.canBeReplaced();
    }

    /** Lets the vanilla generator grow the tree, notes what it did and takes it all back at once. While snapshots are captured the level tells nobody about its changes. */
    private static List<Piece> plan(ServerLevel level, BlockPos foot, boolean great, int stay) {
        var holder = level.registryAccess().registryOrThrow(Registries.CONFIGURED_FEATURE).getHolder(great ? TreeFeatures.DARK_OAK : TreeFeatures.FANCY_OAK);
        if (holder.isEmpty() || level.captureBlockSnapshots) return List.of();
        long seed = level.getRandom().nextLong();
        if (!great) for (int i = 0; i < 64; i++, seed++) { int h = RandomSource.create(seed).nextInt(12); if (h >= 7 && h <= 9) break; }      // the generator's first draw is the height (3 + 0..11): a grown tree, not a bush
        Map<BlockPos, BlockState> now = new LinkedHashMap<>(), before = new HashMap<>();
        level.captureBlockSnapshots = true;
        try {
            if (level.getBlockState(foot).is(Blocks.SNOW)) level.setBlock(foot, Blocks.AIR.defaultBlockState(), 2 | 16);
            holder.get().value().place(level, level.getChunkSource().getGenerator(), RandomSource.create(seed), foot);
        } finally {
            List<BlockSnapshot> did = new ArrayList<>(level.capturedBlockSnapshots);
            for (BlockSnapshot s : did) { before.putIfAbsent(s.getPos().immutable(), s.getState()); now.put(s.getPos().immutable(), level.getBlockState(s.getPos())); }
            DungeonGuard.internal(() -> before.forEach((p, s) -> level.setBlock(p, s, 2 | 16)));
            level.captureBlockSnapshots = false;
            level.capturedBlockSnapshots.clear();
        }
        int top = foot.getY(), low = Integer.MAX_VALUE;
        List<BlockPos> keep = new ArrayList<>();
        for (var e : now.entrySet()) {
            BlockState s = e.getValue(), b = before.get(e.getKey());
            boolean leaf = s.is(BlockTags.LEAVES);
            if (!leaf && !s.is(BlockTags.LOGS) || s.hasBlockEntity() || s.is(b.getBlock()) || !givesWay(b) || !level.getWorldBorder().isWithinBounds(e.getKey())) continue;       // the dirt under the trunk, a wild tree's own leaves
            keep.add(e.getKey());
            top = Math.max(top, e.getKey().getY());
            if (leaf) low = Math.min(low, e.getKey().getY());
        }
        if (keep.size() > MAX_BLOCKS || !keep.contains(foot) || top - foot.getY() < 5) return List.of();
        List<Piece> out = new ArrayList<>();
        for (BlockPos p : keep) {
            BlockState s = now.get(p);
            boolean leaf = s.is(BlockTags.LEAVES);
            if (s.hasProperty(LeavesBlock.PERSISTENT)) s = s.setValue(LeavesBlock.PERSISTENT, true);
            out.add(new Piece(p, s, before.get(p), BREAK + (leaf ? leafTick(p.getY() - low, top - low) : logTick(p.getY() - foot.getY(), top - foot.getY())), stay - FALL + fallTick(p.getY() - foot.getY(), top - foot.getY())));
        }
        out.sort(Comparator.comparingInt(Piece::up));
        return out;
    }

    /** Ticks after the ground broke: the wood takes the first 16, the crown follows it up from 14 to 28. */
    static int logTick(int h, int top) { return 16 * h / Math.max(1, top); }
    static int leafTick(int h, int top) { return 14 + 14 * h / Math.max(1, top); }
    /** Ticks after the end began: the top goes first, the foot last. */
    static int fallTick(int h, int top) { return 1 + (FALL - 3) * (top - h) / Math.max(1, top); }

    private static void place(ServerLevel level, List<Piece> tree, boolean[] ours, int age) {
        AABB box = null;
        for (Piece p : tree) if (p.up == age) box = box == null ? new AABB(p.pos) : box.minmax(new AABB(p.pos));
        if (box == null) return;
        List<Entity> there = level.getEntities((Entity) null, box.inflate(0.3), e -> !e.isSpectator() && !(e instanceof ItemEntity));
        for (int i = 0; i < ours.length; i++) {
            Piece p = tree.get(i);
            if (p.up != age || !level.isLoaded(p.pos) || level.getBlockState(p.pos) != p.before) continue;                  // someone built here since the cast
            AABB b = new AABB(p.pos).inflate(0.2);
            boolean free = true;
            for (Entity e : there) if (e.getBoundingBox().intersects(b)) { free = false; break; }                          // nobody is walled in: the tree leaves a gap
            if (free) ours[i] = level.setBlock(p.pos, p.state, 2 | 16);
        }
    }

    /** Takes back the blocks whose turn it is, if they are still ours. True when one could not be reached. */
    private static boolean takeBack(ServerLevel level, List<Piece> tree, boolean[] ours, int age) {
        boolean missed = false;
        for (int i = 0; i < ours.length; i++) {
            Piece p = tree.get(i);
            if (!ours[i] || p.down != age) continue;
            if (!level.isLoaded(p.pos)) { missed = true; continue; }
            if (level.getBlockState(p.pos).is(p.state.getBlock())) DungeonGuard.internal(() -> level.setBlock(p.pos, p.before, 2 | 16));
        }
        return missed;
    }
}
