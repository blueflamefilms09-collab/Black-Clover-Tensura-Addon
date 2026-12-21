package com.newuniverse.nusmp.arc.nameless;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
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
 * generates in vanilla terrain (waxed copper tiles), so nothing here needs a saved list: a player standing on a marker triggers it. Rules from the pack: every trap shows itself, nothing kills a full-health
 * player in one hit (the pit is {@link #PIT_DEPTH} deep: a few hearts of fall damage, never lethal at full health). Cost: one block lookup per player every {@link #CHECK_TICKS} ticks, at most
 * {@link #MAX_PENDING} collapses waiting, a teleport at most once per {@link #TELEPORT_COOLDOWN} ticks per player; nothing runs in a world without a player on a marker. Server only.
 */
public final class DungeonTraps {
    private DungeonTraps() {}

    public enum Kind {
        FALLING("minecraft:waxed_weathered_cut_copper"), POISON("minecraft:waxed_oxidized_cut_copper"), TELEPORT("minecraft:waxed_exposed_cut_copper");

        final String block;
        Kind(String block) { this.block = block; }
        public String block() { return block; }
    }

    public static final int CHECK_TICKS = 10, COLLAPSE_DELAY = 14, MAX_PENDING = 32, PIT_DEPTH = 5, TELEPORT_COOLDOWN = 80, POISON_TICKS = 100;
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
        var id = BuiltInRegistries.BLOCK.getKey(level.getBlockState(under).getBlock());
        if (!"minecraft".equals(id.getNamespace()) || !id.getPath().startsWith("waxed_")) return;                    // the cheap exit: only waxed copper can be a marker
        Kind k = kindOf(id.toString());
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

    static void onServerTick(ServerTickEvent.Post e) {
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
