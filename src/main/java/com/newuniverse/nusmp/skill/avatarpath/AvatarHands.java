package com.newuniverse.nusmp.skill.avatarpath;

import io.github.manasmods.tensura.entity.human.CloneEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.BlockSnapshot;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.event.level.BlockEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import java.util.function.ToDoubleFunction;

/**
 * What an avatar's hands do to the world. Every block is broken and placed the way its maker's own would be: the protection of the land, claim mods (break and place events) and the
 * mob griefing rule are asked first, tools wear, drops go into the bag. All avatars together share one budget per server tick, so any number of them costs the same at most:
 * {@link #EDITS} block changes and {@link #SECTIONS} chunk sections searched (4096 reads each, and only sections that hold what is sought). Never loads a chunk.
 */
final class AvatarHands {
    private AvatarHands() {}

    static final int EDITS = 8, SECTIONS = 4;
    private static int tick = -1, edits, sections;

    private static void budget(ServerLevel level) {
        int now = level.getServer().getTickCount();
        if (now == tick) return;
        tick = now;
        edits = EDITS;
        sections = SECTIONS;
    }

    /** For the self-tests, which live many seconds inside one tick. */
    static void fresh() { tick = -1; }

    /** The server has no time to spare: living waits. */
    static boolean strained(ServerLevel level) { return level.getServer().getCurrentSmoothedTickTime() > 45; }

    static boolean mayTouch(ServerLevel level, ServerPlayer maker, BlockPos at) {
        return AvatarPathConfig.worldWork() && level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING) && level.isLoaded(at) && level.mayInteract(maker, at);
    }

    // ------------------------------------------------------------------ digging
    /** How many looks (10 ticks each) this block takes with what is in hand; -1 = never. */
    static int looks(CloneEntity c, ServerLevel level, BlockPos at, BlockState s) {
        float hard = s.getDestroySpeed(level, at);
        if (hard < 0 || s.hasBlockEntity()) return -1;
        ItemStack tool = c.getMainHandItem();
        boolean fits = !s.requiresCorrectToolForDrops() || tool.isCorrectToolForDrops(s);
        return Math.clamp(Math.round(hard * (fits ? 30 : 100) / Math.max(1, tool.getDestroySpeed(s)) / 10), 1, 12);
    }

    /** Breaks one block and keeps what falls out. False = not allowed, or no budget left ({@link #spent}). */
    static boolean dig(CloneEntity c, ServerLevel level, ServerPlayer maker, BlockPos at) {
        BlockState s = level.getBlockState(at);
        if (s.isAir()) return true;
        budget(level);
        if (edits <= 0 || s.hasBlockEntity() || !mayTouch(level, maker, at) || NeoForge.EVENT_BUS.post(new BlockEvent.BreakEvent(level, at, s, maker)).isCanceled()) return false;
        edits--;
        ItemStack tool = c.getMainHandItem();
        if (!s.requiresCorrectToolForDrops() || tool.isCorrectToolForDrops(s))
            for (ItemStack drop : Block.getDrops(s, level, at, null, c, tool)) if (!AvatarKit.store(c, drop)) c.spawnAtLocation(drop);
        level.levelEvent(2001, at, Block.getId(s));
        level.setBlockAndUpdate(at, s.getFluidState().createLegacyBlock());
        if (tool.isDamageableItem()) {
            tool.hurtAndBreak(1, c, EquipmentSlot.MAINHAND);
            AvatarPathService.syncGear(c);
        }
        return true;
    }

    static boolean spent(ServerLevel level) { budget(level); return edits <= 0; }

    /** Puts one block down. The caller takes the item. */
    static boolean place(CloneEntity c, ServerLevel level, ServerPlayer maker, BlockPos at, BlockState s) {
        budget(level);
        BlockState was = level.getBlockState(at);
        if (edits <= 0 || !was.canBeReplaced() || was.hasBlockEntity() || !mayTouch(level, maker, at) || !s.canSurvive(level, at) || !level.isUnobstructed(s, at, CollisionContext.empty())) return false;
        BlockSnapshot before = BlockSnapshot.create(level.dimension(), level, at);
        level.setBlockAndUpdate(at, s);
        if (EventHooks.onBlockPlace(maker, before, Direction.UP)) {
            before.restore(net.minecraft.world.level.block.Block.UPDATE_CLIENTS | net.minecraft.world.level.block.Block.UPDATE_SUPPRESS_DROPS);
            return false;
        }
        edits--;
        var sound = s.getSoundType(level, at, c);
        level.playSound(null, at, sound.getPlaceSound(), net.minecraft.sounds.SoundSource.BLOCKS, 0.7f, sound.getPitch() * 0.8f);
        c.swing(InteractionHand.MAIN_HAND);
        return true;
    }

    /** Changes the ground without taking anything: hoes a field, treads a path. */
    static boolean turn(CloneEntity c, ServerLevel level, ServerPlayer maker, BlockPos at, BlockState into, net.minecraft.sounds.SoundEvent sound) {
        budget(level);
        if (edits <= 0 || !mayTouch(level, maker, at) || EventHooks.onBlockPlace(maker, BlockSnapshot.create(level.dimension(), level, at), Direction.UP)) return false;
        edits--;
        level.setBlockAndUpdate(at, into);
        level.playSound(null, at, sound, net.minecraft.sounds.SoundSource.BLOCKS, 1, 1);
        c.swing(InteractionHand.MAIN_HAND);
        return true;
    }

    // ------------------------------------------------------------------ looking for things
    /** A search of the 3 x 3 chunks round a spot, a few sections at a time, nearest sections first. */
    static final class Search {
        private final List<long[]> todo = new ArrayList<>();
        private final Predicate<BlockState> what;
        private final java.util.function.BiPredicate<ServerLevel, BlockPos> also;
        private final BlockPos from;
        final List<BlockPos> found = new ArrayList<>();
        private int next;

        Search(BlockPos from, int up, int down, Predicate<BlockState> what) { this(from, up, down, what, (level, at) -> true); }

        /** @param also asked only of blocks that fit already: what does not count must not fill the list (the posts of its own house hid the trees behind it) */
        Search(BlockPos from, int up, int down, Predicate<BlockState> what, java.util.function.BiPredicate<ServerLevel, BlockPos> also) {
            this.what = what;
            this.also = also;
            this.from = from;
            int cx = SectionPos.blockToSectionCoord(from.getX()), cz = SectionPos.blockToSectionCoord(from.getZ()), cy = SectionPos.blockToSectionCoord(from.getY());
            for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) for (int y = -down; y <= up; y++) todo.add(new long[]{cx + x, cy + y, cz + z, x * x + z * z + y * y});
            todo.sort(java.util.Comparator.comparingLong(a -> a[3]));
        }

        /** True when it is over (all looked at, or 32 found, nearest first). */
        boolean step(ServerLevel level) {
            budget(level);
            while (next < todo.size() && found.size() < 32) {
                long[] at = todo.get(next);
                LevelChunk chunk = level.getChunkSource().getChunkNow((int) at[0], (int) at[2]);
                int index = chunk == null ? -1 : chunk.getSectionIndexFromSectionY((int) at[1]);
                if (index < 0 || index >= chunk.getSectionsCount()) { next++; continue; }
                LevelChunkSection section = chunk.getSection(index);
                if (section.hasOnlyAir() || !section.maybeHas(what)) { next++; continue; }
                if (sections <= 0) return false;
                sections--;
                next++;
                for (int y = 0; y < 16; y++) for (int z = 0; z < 16; z++) for (int x = 0; x < 16; x++)
                    if (found.size() < 256 && what.test(section.getBlockState(x, y, z))) {
                        BlockPos p = new BlockPos((int) (at[0] << 4) + x, (int) (at[1] << 4) + y, (int) (at[2] << 4) + z);
                        if (also.test(level, p)) found.add(p);
                    }
            }
            found.sort(java.util.Comparator.comparingDouble(from::distSqr));
            return true;
        }
    }

    // ------------------------------------------------------------------ what it holds
    /** Takes the best thing in the bag into the main hand; what was there goes into the bag. False when nothing scores above 0. */
    static boolean hold(CloneEntity c, ToDoubleFunction<ItemStack> score) {
        AvatarPathService.syncGear(c);
        int hand = c.getSlotId(EquipmentSlot.MAINHAND), best = -1;
        double top = 0;
        for (int n = 0; n < c.inventory.getContainerSize(); n++) {
            if (n != hand && c.getSlotFromId(n) != null) continue;
            double v = score.applyAsDouble(c.inventory.getItem(n));
            if (v > top || (v == top && v > 0 && n == hand)) { top = v; best = n; }
        }
        if (best < 0) return false;
        if (best == hand) return true;
        ItemStack old = c.inventory.getItem(hand), now = c.inventory.getItem(best);
        c.inventory.setItem(best, ItemStack.EMPTY);
        c.inventory.setItem(hand, now);
        c.inventory.setItem(best, old);
        return true;
    }

    static double damage(ItemStack s) {
        double[] sum = {0};
        s.forEachModifier(EquipmentSlotGroup.MAINHAND, (a, m) -> { if (a.is(Attributes.ATTACK_DAMAGE) && m.operation() == AttributeModifier.Operation.ADD_VALUE) sum[0] += m.amount(); });
        return sum[0];
    }

    static double armour(ItemStack s, EquipmentSlot slot) {
        double[] sum = {0};
        s.forEachModifier(slot, (a, m) -> {
            if (m.operation() != AttributeModifier.Operation.ADD_VALUE) return;
            if (a.is(Attributes.ARMOR)) sum[0] += m.amount();
            else if (a.is(Attributes.ARMOR_TOUGHNESS)) sum[0] += m.amount() * 0.8;
        });
        return sum[0] == 0 ? 0 : sum[0] + s.getEnchantments().size() * 0.5;
    }

    /** The weapon it was given comes first; another only when it is clearly better. */
    static void draw(CloneEntity c) {
        hold(c, s -> {
            if (s.isEmpty()) return 0;
            boolean given = AvatarKit.own(s), bow = s.getItem() instanceof ProjectileWeaponItem;
            double d = damage(s);
            if (d <= 0 && !bow && !given) return 0;
            if (bow) d = given ? 9 : AvatarKit.count(c, net.minecraft.world.item.Items.ARROW) > 0 ? 6 : 0;
            return given && !s.has(net.minecraft.core.component.DataComponents.FOOD) && (d > 0 || bow) ? Math.max(d, 4) * 1.4 : d;
        });
    }

    /** Puts on what protects better than what it wears. */
    static boolean wear(CloneEntity c) {
        AvatarPathService.syncGear(c);
        for (int n = 0; n < c.inventory.getContainerSize(); n++) {
            ItemStack s = c.inventory.getItem(n);
            if (s.isEmpty() || c.getSlotFromId(n) != null) continue;
            EquipmentSlot slot = c.getEquipmentSlotForItem(s);
            if (!slot.isArmor() || armour(s, slot) <= armour(c.getItemBySlot(slot), slot)) continue;
            int id = c.getSlotId(slot);
            if (id < 0) continue;
            ItemStack old = c.inventory.getItem(id);
            c.inventory.setItem(n, ItemStack.EMPTY);
            c.inventory.setItem(id, s.copyWithCount(1));
            c.inventory.setItem(n, s.getCount() > 1 ? s.copyWithCount(s.getCount() - 1) : old);
            if (s.getCount() > 1 && !old.isEmpty() && !AvatarKit.store(c, old)) c.spawnAtLocation(old);
            return true;
        }
        return false;
    }

    /** Picks up what lies within 3 blocks; never what another player threw down. Returns the player whose gift it took, or null. */
    static ServerPlayer gather(CloneEntity c, ServerPlayer maker) {
        ServerPlayer giver = null;
        int n = 0;
        for (ItemEntity e : c.level().getEntitiesOfClass(ItemEntity.class, c.getBoundingBox().inflate(3, 1.5, 3))) {
            if (++n > 12 || e.hasPickUpDelay() || e.getItem().isEmpty()) continue;
            if (e.getOwner() instanceof Player p && p != maker) continue;
            ItemStack s = e.getItem().copy();
            int had = s.getCount();
            boolean all = AvatarKit.store(c, s);
            if (!all && s.getCount() == had) continue;
            c.take(e, had - (all ? 0 : s.getCount()));
            if (e.getOwner() == maker) giver = maker;
            if (all) e.discard(); else e.setItem(s);
        }
        return giver;
    }

    // ------------------------------------------------------------------ ground
    static boolean air(ServerLevel level, BlockPos at) { return level.getBlockState(at).getCollisionShape(level, at).isEmpty() && level.getFluidState(at).isEmpty(); }

    static boolean stand(ServerLevel level, BlockPos at) {
        return level.isLoaded(at) && air(level, at) && air(level, at.above()) && !level.getBlockState(at.below()).getCollisionShape(level, at.below()).isEmpty() && !level.getBlockState(at.below()).is(Blocks.MAGMA_BLOCK);
    }

    /** The surface block to stand in over a column, or null when it is not loaded. */
    static BlockPos surface(ServerLevel level, int x, int z) {
        if (level.getChunkSource().getChunkNow(x >> 4, z >> 4) == null) return null;
        return new BlockPos(x, level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z);
    }

    static boolean watched(ServerLevel level, LivingEntity c, double range) {
        for (ServerPlayer p : level.players()) if (!p.isSpectator() && p.distanceToSqr(c) < range * range) return true;
        return false;
    }

    static void face(CloneEntity c, BlockPos at) {
        Vec3 v = Vec3.atCenterOf(at);
        c.getLookControl().setLookAt(v.x, v.y, v.z, 60, 60);
    }

    static ChunkPos chunk(BlockPos at) { return new ChunkPos(at); }
}
