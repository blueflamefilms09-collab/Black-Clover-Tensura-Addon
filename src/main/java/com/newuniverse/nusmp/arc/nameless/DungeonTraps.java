package com.newuniverse.nusmp.arc.nameless;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import com.newuniverse.nusmp.arc.ArcBoss;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Why: the traps of the Floating Island dungeon (floor 3 falling floor, floor 5 poison mist, floor 7 chain bridge (blocks only), floor 10 teleport trap). Each trap is shown by a MARKER block that never
 * the position of every tile laid is saved with the world ({@link Spots}): only a saved tile still showing its marker block triggers, so vanilla copper (trial chambers) never does. Rules from the pack: every trap shows itself, nothing kills a full-health
 * player in one hit (the pit is {@link #PIT_DEPTH} deep: a few hearts of fall damage, never lethal at full health). Cost: one block lookup per player every {@link #CHECK_TICKS} ticks, at most
 * {@link #MAX_PENDING} collapses waiting, a teleport at most once per {@link #TELEPORT_COOLDOWN} ticks per player; nothing runs in a world without a player on a marker. Server only.
 */
public final class DungeonTraps {
    private DungeonTraps() {}

    public enum Kind {
        FALLING("minecraft:waxed_weathered_cut_copper"), POISON("minecraft:waxed_oxidized_cut_copper"), TELEPORT("minecraft:waxed_exposed_cut_copper"), SAFE("minecraft:waxed_copper_block"), WAVES("minecraft:chiseled_deepslate");

        final String block;
        Kind(String block) { this.block = block; }
        public String block() { return block; }
    }

    public static final int CHECK_TICKS = 10, COLLAPSE_DELAY = 14, MAX_PENDING = 32, PIT_DEPTH = 5, TELEPORT_COOLDOWN = 80, POISON_TICKS = 100;
    public static final int WAVE_COUNT = 3, WAVE_GAP = 200, WAVE_REST = 6000, MAX_ROOMS = 4;
    public static final double SAFE_RADIUS = 12.0;

    /** Monsters in wave 0, 1, 2: 4, 5, 6. */
    public static int waveSize(int wave) { return 4 + Math.max(0, Math.min(WAVE_COUNT - 1, wave)); }
    /** The corridor trap of floor 10 sends you to the hall: its centre is this far from the corridor's centre. */
    public static final int[] TELEPORT_OFFSET = {-26, 0, -38};

    public static Kind kindOf(String blockId) {
        for (Kind k : Kind.values()) if (k.block.equals(blockId)) return k;
        return null;
    }

    /** True when a new collapse may be queued: a free slot and not already waiting for this spot. */
    public static boolean mayQueue(int pending, boolean alreadyQueued) { return pending < MAX_PENDING && !alreadyQueued; }

    /** The tiles of a 3x3 patch around a centre: {dx, dz} pairs. */
    public static int[][] patch() {
        int[][] o = new int[9][];
        int i = 0;
        for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) o[i++] = new int[]{x, z};
        return o;
    }

    private record Collapse(ServerLevel level, BlockPos centre, long due) {}

    /** The saved tiles of one level: position -> kind. */
    static final class Spots extends SavedData {
        final Map<Long, Kind> tiles = new HashMap<>();

        static Spots of(ServerLevel level) { return level.getDataStorage().computeIfAbsent(new SavedData.Factory<>(Spots::new, Spots::load), "nusmp_dungeon_traps"); }

        static Spots load(CompoundTag tag, HolderLookup.Provider r) {
            Spots s = new Spots();
            for (Kind k : Kind.values()) for (long p : tag.getLongArray(k.name())) s.tiles.put(p, k);
            return s;
        }

        @Override public CompoundTag save(CompoundTag tag, HolderLookup.Provider r) {
            for (Kind k : Kind.values()) tag.putLongArray(k.name(), tiles.entrySet().stream().filter(e -> e.getValue() == k).mapToLong(Map.Entry::getKey).toArray());
            return tag;
        }
    }

    /** The trap a player or mob stands on at {@code under}, or null. */
    static Kind at(ServerLevel level, BlockPos under) {
        Kind k = Spots.of(level).tiles.get(under.asLong());
        return k != null && level.getBlockState(under).is(block(k)) ? k : null;
    }

    private record Wave(ServerLevel level, BlockPos centre, int index, long due) {}

    private static final Deque<Wave> WAVES = new ArrayDeque<>();
    private static final Map<BlockPos, Long> RESTED = new HashMap<>();

    private static final Deque<Collapse> PENDING = new ArrayDeque<>();
    private static final Map<UUID, Long> TELEPORTED = new HashMap<>();

    static Block block(Kind k) { return BuiltInRegistries.BLOCK.get(ResourceLocation.parse(k.block)); }

    public static void forget(UUID id) { TELEPORTED.remove(id); }

    /** Lays a 3x3 patch of a trap's marker block with its surroundings: the falling floor gets its pit. */
    public static void lay(ServerLevel level, BlockPos centre, Kind kind) {
        Block marker = block(kind);
        for (int[] o : patch()) {
            BlockPos p = centre.offset(o[0], 0, o[1]);
            level.setBlock(p, marker.defaultBlockState(), 2);
            Spots spots = Spots.of(level);
            spots.tiles.put(p.asLong(), kind);
            spots.setDirty();
            if (kind == Kind.FALLING) {
                for (int d = 1; d <= PIT_DEPTH; d++) level.setBlock(p.below(d), Blocks.AIR.defaultBlockState(), 2);
                level.setBlock(p.below(PIT_DEPTH + 1), Blocks.DEEPSLATE_BRICKS.defaultBlockState(), 2);
            }
        }
    }

    static void onPlayerTick(PlayerTickEvent.Post e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || p.tickCount % CHECK_TICKS != 0 || p.isCreative() || p.isSpectator() || !p.onGround()) return;
        ServerLevel level = p.serverLevel();
        BlockPos under = p.blockPosition().below();
        Kind k = at(level, under);
        if (k == null) return;
        switch (k) {
            case FALLING -> {
                boolean dup = false;
                for (Collapse c : PENDING) dup |= c.level == level && c.centre.distSqr(under) <= 4.0;
                if (mayQueue(PENDING.size(), dup)) {
                    PENDING.add(new Collapse(level, under, level.getGameTime() + COLLAPSE_DELAY));
                    level.playSound(null, under, SoundEvents.GRAVEL_BREAK, SoundSource.BLOCKS, 1.4f, 0.5f);          // the scrape: a warning before it goes
                }
            }
            case POISON -> {
                p.addEffect(new MobEffectInstance(MobEffects.POISON, POISON_TICKS, 0, true, true));
                p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 0, true, false));
            }
            case SAFE -> {                                                                                 // the skull lantern's circle: undead lose you
                for (Mob m : level.getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(SAFE_RADIUS), m -> m.getTarget() == p && repelled(m))) m.setTarget(null);
            }
            case WAVES -> {
                long now = level.getGameTime();
                Long rested = RESTED.get(under);
                boolean busy = WAVES.size() >= MAX_ROOMS;
                for (Wave w : WAVES) busy |= w.level == level && w.centre.distSqr(under) <= 256.0;
                if (busy || rested != null && now < rested) return;
                RESTED.put(under.immutable(), now + WAVE_REST);
                WAVES.add(new Wave(level, under.immutable(), 0, now + 20));
                level.playSound(null, under, SoundEvents.EVOKER_PREPARE_SUMMON, SoundSource.HOSTILE, 1.6f, 0.6f);
            }
            case TELEPORT -> {
                long now = level.getGameTime();
                Long last = TELEPORTED.get(p.getUUID());
                if (last != null && now - last < TELEPORT_COOLDOWN) return;
                TELEPORTED.put(p.getUUID(), now);
                BlockPos to = p.blockPosition().offset(TELEPORT_OFFSET[0], TELEPORT_OFFSET[1], TELEPORT_OFFSET[2]);
                if (!level.hasChunkAt(to)) return;
                level.playSound(null, p.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0f, 0.6f);
                p.teleportTo(to.getX() + 0.5, to.getY(), to.getZ() + 0.5);
                level.playSound(null, to, SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0f, 0.6f);
            }
        }
    }

    /** Undead that the safe circle turns away; bosses are not turned. */
    private static boolean repelled(Mob m) { return m.getType().is(EntityTypeTags.UNDEAD) && !(m instanceof ArcBoss); }

    static void onChangeTarget(LivingChangeTargetEvent e) {
        if (e.getEntity() instanceof Mob m && e.getNewAboutToBeSetTarget() instanceof ServerPlayer p && repelled(m) && at(p.serverLevel(), p.blockPosition().below()) == Kind.SAFE) e.setCanceled(true);
    }

    private static void spawnWaves() {
        for (int n = WAVES.size(); n > 0; n--) {
            Wave w = WAVES.poll();
            if (w.level.getGameTime() < w.due) { WAVES.add(w); continue; }
            if (!w.level.hasChunkAt(w.centre)) continue;
            for (int i = 0; i < waveSize(w.index); i++) {
                BlockPos at = w.centre.offset(w.level.random.nextInt(9) - 4, 1, w.level.random.nextInt(9) - 4);
                if (!w.level.getBlockState(at).isAir() || !w.level.getBlockState(at.above()).isAir()) at = w.centre.above();
                (i % 2 == 0 ? EntityType.ZOMBIE : EntityType.SKELETON).spawn(w.level, at, MobSpawnType.EVENT);
            }
            w.level.playSound(null, w.centre, SoundEvents.EVOKER_CAST_SPELL, SoundSource.HOSTILE, 1.4f, 0.7f);
            if (w.index + 1 < WAVE_COUNT) WAVES.add(new Wave(w.level, w.centre, w.index + 1, w.level.getGameTime() + WAVE_GAP));
        }
    }

    /** Server stop: waiting waves and collapses belong to a world that is closing. */
    static void clear() { PENDING.clear(); WAVES.clear(); RESTED.clear(); TELEPORTED.clear(); }

    static void onServerTick(ServerTickEvent.Post e) {
        spawnWaves();
        if (PENDING.isEmpty()) return;
        Block marker = block(Kind.FALLING);
        for (int n = PENDING.size(); n > 0; n--) {
            Collapse c = PENDING.poll();
            if (c.level.getGameTime() < c.due) { PENDING.add(c); continue; }
            for (int[] o : patch()) {
                BlockPos p = c.centre.offset(o[0], 0, o[1]);
                if (c.level.getBlockState(p).is(marker)) c.level.setBlock(p, Blocks.AIR.defaultBlockState(), 3);
            }
            c.level.playSound(null, c.centre, SoundEvents.GRAVEL_BREAK, SoundSource.BLOCKS, 1.6f, 0.4f);
        }
    }
}
