package com.newuniverse.nusmp.skill.avatarpath;

import io.github.manasmods.tensura.entity.human.CloneEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;

/**
 * A new avatar begins its life far away: one chunk about {@code avatarSpawnDistance} blocks off is asked for (it loads or generates in the background), and the avatar is put on its ground.
 * Avatars that are out far from their maker keep a small piece of world awake around them so they go on living.
 * Cost: at most one chunk request per landing at a time, 4 tries of at most 30 s (a slow server needs more than 10 s for new land); far avatars: a 5 x 5 awake area each at most (3 x 3 when busy or not living on their own), never more than {@code avatarFarAwake} on the whole server, renewed every 5 s while the maker is online.
 */
final class AvatarLanding {
    private AvatarLanding() {}

    private static final TicketType<UUID> TICKET = TicketType.create("nusmp_avatar", Comparator.comparing(UUID::toString), 200);
    private static final int TRIES = 4, PATIENCE = 600;

    private static final class Trip {
        UUID owner, avatar;
        ServerLevel level;
        ChunkPos chunk;
        int tries, age;
    }

    private static final List<Trip> TRIPS = new ArrayList<>();

    static boolean far(ServerPlayer p) {
        var type = p.serverLevel().dimensionType();
        return AvatarPathConfig.spawnDistance() > 0 && type.natural() && !type.hasCeiling();
    }

    /** Takes a body that was just born out of the world again and sends it on its way. */
    static void send(ServerPlayer p, AvatarRoster.Individual i) {
        CloneEntity c = AvatarPathService.body(p.server, p.getUUID(), i);
        if (c == null) return;
        i.order = AvatarRecords.Order.GUARD;
        AvatarPathService.snapshot(c, i);
        i.out = false;
        i.generation++;
        i.landing = true;
        c.discard();
        Trip t = new Trip();
        t.owner = p.getUUID();
        t.avatar = i.id;
        t.level = p.serverLevel();
        TRIPS.add(t);
        aim(t, p);
        AvatarRoster.get(p.server).setDirty();
    }

    private static void aim(Trip t, ServerPlayer p) {
        double angle = t.level.getRandom().nextDouble() * Math.PI * 2, far = AvatarPathConfig.spawnDistance();
        BlockPos at = t.level.getWorldBorder().clampToBounds(p.getX() + Math.cos(angle) * far, 0, p.getZ() + Math.sin(angle) * far);
        t.chunk = new ChunkPos(at);
        t.age = 0;
        t.level.getChunkSource().addRegionTicket(TICKET, t.chunk, 1, t.avatar);
    }

    /** Dry, open ground in a loaded chunk, or null. */
    private static Vec3 ground(ServerLevel level, ChunkPos chunk) {
        for (int k = 0; k < 16; k++) {
            int x = chunk.getMinBlockX() + (k * 5 + 8) % 16, z = chunk.getMinBlockZ() + (k * 11 + 8) % 16;
            BlockPos at = new BlockPos(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z);
            if (at.getY() <= level.getMinBuildHeight() + 1 || !level.getFluidState(at.below()).isEmpty() || !level.getFluidState(at).isEmpty()) continue;
            if (level.getBlockState(at).getCollisionShape(level, at).isEmpty() && level.getBlockState(at.above()).getCollisionShape(level, at.above()).isEmpty()) return Vec3.atBottomCenterOf(at);
        }
        return null;
    }

    /** For the self-test: how often a chunk was turned down although its middle is no water. */
    static int dryMisses;

    private static boolean dry(ServerLevel level, ChunkPos chunk) {
        int x = chunk.getMiddleBlockX(), z = chunk.getMiddleBlockZ();
        return level.getFluidState(new BlockPos(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z) - 1, z)).isEmpty();
    }

    /** Every 10 ticks. */
    static void tick(MinecraftServer server) {
        tick(server, server.getPlayerList()::getPlayer);
    }

    /** {@code online} finds a player by id (a test's stand-in is on no player list). */
    static void tick(MinecraftServer server, java.util.function.Function<UUID, ServerPlayer> online) {
        for (Iterator<Trip> it = TRIPS.iterator(); it.hasNext(); ) {
            Trip t = it.next();
            ServerPlayer p = online.apply(t.owner);
            AvatarRoster.Individual i = AvatarRoster.get(server).find(t.owner, t.avatar);
            if (p == null || i == null || !i.landing) {                    // gone, or called to its maker's side meanwhile: it stays as it is, stored or out
                if (i != null) i.landing = false;
                it.remove();
                continue;
            }
            t.age += 10;
            boolean here = t.level.getChunkSource().getChunkNow(t.chunk.x, t.chunk.z) != null;
            if (!here && t.age < PATIENCE) {
                if (t.age % 100 == 0) t.level.getChunkSource().addRegionTicket(TICKET, t.chunk, 1, t.avatar);      // a ticket lasts 200 ticks
                continue;
            }
            Vec3 at = here ? ground(t.level, t.chunk) : null;
            if (here && at == null && dry(t.level, t.chunk)) dryMisses++;
            if (at == null && ++t.tries < TRIES) { aim(t, p); continue; }
            it.remove();
            arrive(p, i, at == null ? p.serverLevel() : t.level, at);
        }
    }

    private static void arrive(ServerPlayer p, AvatarRoster.Individual i, ServerLevel level, Vec3 at) {
        var held = AvatarPathService.held(p);
        i.landing = false;
        if (held.isEmpty()) return;
        boolean far = at != null;
        if (!far) at = AvatarPathService.spot(p);
        if (at == null) at = p.position();
        if (!AvatarPathService.deploy(p, held.get(), i, level, at)) return;
        if (far) AvatarPathService.say(p, "landed", "%s opened its eyes at %s %s %s. Look at the Map in the Avatar Menu.", i.name, (int) at.x, (int) at.y, (int) at.z);
        else AvatarPathService.say(p, "deployed", "%s stands beside you.", i.name);
        keep(level, new ChunkPos(BlockPos.containing(at)), i.id);
    }

    private static void keep(ServerLevel level, ChunkPos at, UUID id) {
        level.getChunkSource().addRegionTicket(TICKET, at, 3, id);
    }

    /** The land on the other side of a portal, asked for before somebody steps through: 5 x 5 chunks for 10 s. */
    static void open(ServerLevel level, BlockPos at, UUID id) {
        level.getChunkSource().addRegionTicket(TICKET, new ChunkPos(at), 3, id);
    }

    /** One chunk stays loaded for 10 s. */
    static void hold(ServerLevel level, BlockPos at, UUID id) {
        level.getChunkSource().addRegionTicket(TICKET, new ChunkPos(at), 1, id);
    }

    /** Every 5 s: far bodies of online makers stay awake. */
    static void awake(MinecraftServer server) {
        int left = AvatarPathConfig.farAwake();
        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            if (left <= 0) return;
            if (!AvatarRoster.get(server).knows(p.getUUID())) continue;
            for (AvatarRoster.Individual i : AvatarRoster.list(AvatarPathService.owner(p))) {
                if (!i.out || i.dimension.isEmpty() || left <= 0) continue;
                ServerLevel level = server.getLevel(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.DIMENSION, net.minecraft.resources.ResourceLocation.parse(i.dimension)));
                CloneEntity c = AvatarPathService.body(server, p.getUUID(), i);
                BlockPos at = c != null ? c.blockPosition() : BlockPos.of(i.pos);
                if (level == null || (level == p.level() && at.closerThan(p.blockPosition(), 64))) continue;
                level.getChunkSource().addRegionTicket(TICKET, new ChunkPos(at), i.order == AvatarRecords.Order.FREE && !AvatarHands.strained(level) ? 4 : 3, i.id);
                left--;
            }
        }
    }

    static void stop() { TRIPS.clear(); }

    /** What the journeys wait for, for a test that failed. */
    static String waiting() {
        return TRIPS.stream().map(t -> "try " + (t.tries + 1) + ", chunk " + t.chunk + (t.level.getChunkSource().getChunkNow(t.chunk.x, t.chunk.z) == null ? " not loaded" : " loaded") + ", age " + t.age).toList().toString();
    }
}
