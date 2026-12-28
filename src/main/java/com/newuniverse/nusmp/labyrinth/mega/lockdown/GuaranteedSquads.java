package com.newuniverse.nusmp.labyrinth.mega.lockdown;

import com.newuniverse.nusmp.labyrinth.mega.MegaDungeon;
import com.newuniverse.nusmp.labyrinth.mega.MegaData;
import com.newuniverse.nusmp.labyrinth.mega.Room;
import com.newuniverse.nusmp.labyrinth.mega.RoomKind;
import com.newuniverse.nusmp.labyrinth.mega.Sector;
import com.newuniverse.nusmp.labyrinth.mega.enc.DepthConfig;
import com.newuniverse.nusmp.labyrinth.mega.enc.FloorElite;
import com.newuniverse.nusmp.labyrinth.mega.enc.Sanctuary;
import com.newuniverse.nusmp.labyrinth.mega.goal.DungeonGoals;
import com.newuniverse.nusmp.labyrinth.mega.path.DungeonPaths;
import com.newuniverse.nusmp.labyrinth.mega.twist.FloorTwist;
import com.newuniverse.nusmp.labyrinth.mega.twist.FloorTwists;
import com.newuniverse.nusmp.labyrinth.mega.puzzle.PuzzleDirector;
import net.minecraft.ChatFormatting;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

/**
 * Why: every floor of the floor model has a fixed number of rooms that ALWAYS hold a monster squad (7.34.0); before, a party could walk a whole floor without one. The rooms are chosen from the
 * floor's seed ({@link SquadRooms}). A room that can seal is fought the way locked rooms already are ({@link LockdownDirector}, which asks {@link #is} and then skips the chance and the first floor of
 * the room's rule); a room that cannot (open plan, lockdown off, a cavern) gets the same wave with open doors from here. A beaten room stays beaten ({@link LockdownData}).
 * Cost: a look at each occupied room once a second; a wave (5 to 8 monsters) once per room, when a player walks in; the live open squads are checked only while a player is near them. State is dropped
 * at server stop; a squad left standing is found again by its tag.
 */
public final class GuaranteedSquads {
    private GuaranteedSquads() {}

    /** Persistent long on a monster of an open squad: the key of its room. */
    private static final String KEY = "nusmp_squad_room";
    private static final int EVERY = 20, MIN_AREA = 81;
    private static final double NEAR = 48.0;
    private static final long RETRY = 400L;
    private static final Random RND = new Random();

    private static final class Open {
        final List<UUID> mobs;
        final int size;
        final long since;
        int killed;

        Open(List<UUID> mobs, long since) {
            this.mobs = mobs;
            this.size = mobs.size();
            this.since = since;
        }
    }

    private static final Map<Long, Open> OPEN = new LinkedHashMap<>();
    private static final Map<Long, Long> WAIT = new HashMap<>();

    public static boolean on() { return DepthConfig.get(DepthConfig.GUARANTEED_SQUADS); }

    /** The rooms of this floor that always hold a squad, in the floor's fixed order (empty for a sector of the old model). */
    public static List<Room> rooms(Sector s) {
        if (!s.isFloor()) return List.of();
        List<Integer> ids = new ArrayList<>();
        for (Room r : s.rooms) {
            boolean kind = r.kind == RoomKind.HALL || r.kind == RoomKind.SET_PIECE || r.kind == RoomKind.TREASURE || r.kind == RoomKind.CAVERN;
            if (kind && !Sanctuary.is(r.kind) && area(r) >= MIN_AREA && !PuzzleDirector.claims(s, r.id)) ids.add(r.id);
        }
        List<Room> out = new ArrayList<>();
        for (int id : SquadRooms.pick(s.seed, ids, SquadRooms.squads(s.firstFloor()))) out.add(s.room(id));
        return out;
    }

    static boolean is(Sector s, Room r) {
        if (!on()) return false;
        for (Room x : rooms(s)) if (x.id == r.id) return true;
        return false;
    }

    public static boolean cleared(MinecraftServer server, Sector s, Room r) { return LockdownData.get(server).isCleared(s.id, r.id); }

    private static int area(Room r) { return LockdownMath.area(r.box.minX(), r.box.minZ(), r.box.maxX(), r.box.maxZ()); }

    /** The first wave of a room has just appeared: the first rooms of the floor's order get an elite, the very first the marked one. */
    static void onWave(ServerLevel level, Sector s, Room r, List<Mob> mobs) {
        if (!DepthConfig.get(DepthConfig.ELITES)) return;
        boolean all = DungeonPaths.hardSquad(level, s, r) || FloorTwists.is(FloorTwist.CROWNED, s.firstFloor());                                     // 7.67.0: a hard or cursed path
        int i = 0;
        for (Room x : rooms(s)) {
            if (i >= SquadRooms.elites(s.firstFloor()) && !all) return;
            if (x.id == r.id) {
                FloorElite.promote(mobs, i == 0 && DungeonGoals.huntOpen(level, s) ? s.id : -1);
                return;
            }
            i++;
        }
    }

    // ---------------------------------------------------------------- squads with open doors
    static void onServerTick(MinecraftServer server) {
        if (server.getTickCount() % EVERY != 13) return;
        ServerLevel level = MegaDungeon.level(server);
        if (level == null || level.players().isEmpty()) return;
        long now = level.getGameTime();
        if (!OPEN.isEmpty()) check(level, now);
        if (!on() || level.getDifficulty() == Difficulty.PEACEFUL) return;
        for (ServerPlayer p : new ArrayList<>(level.players())) {
            if (!LockdownDirector.eligible(p)) continue;
            Sector s = MegaDungeon.sectorAt(level, p.blockPosition());
            Room r = s == null ? null : s.roomAt(p.blockPosition());
            if (r == null || !LockdownMath.deepInside(r.box.minX(), r.box.minZ(), r.box.maxX(), r.box.maxZ(), p.getX(), p.getZ(), LockdownConfig.get(LockdownConfig.ENTRY_INSET))) continue;
            long key = LockdownMath.key(s.id, r.id);
            if (OPEN.containsKey(key) || WAIT.getOrDefault(key, 0L) > now || !is(s, r) || cleared(server, s, r) || !LockdownDirector.wontLock(s, r)) continue;
            wake(level, s, r, inside(level, r), now);
        }
    }

    private static List<ServerPlayer> inside(ServerLevel level, Room r) {
        List<ServerPlayer> out = new ArrayList<>();
        for (ServerPlayer p : level.players()) if (LockdownDirector.eligible(p) && r.contains(p.blockPosition())) out.add(p);
        return out;
    }

    /** Puts the squad of a room into it now, doors open (or finds the one that was left there). Returns how many monsters stand. */
    public static int wake(ServerLevel level, Sector s, Room r, List<ServerPlayer> party, long now) {
        long key = LockdownMath.key(s.id, r.id);
        List<Mob> mobs = level.getEntitiesOfClass(Mob.class, AABB.of(r.box).inflate(24.0), m -> m.isAlive() && m.getPersistentData().contains(KEY) && m.getPersistentData().getLong(KEY) == key);
        if (mobs.isEmpty()) {
            LockdownRule rule = LockdownRooms.ruleFor(r.template, r.kind);
            mobs = LockdownWaves.spawn(level, s.id, r.id, party, LockdownMath.band(rule.band(), LockdownDirector.depthOf(level, r), party.size()), RND).mobs();
            if (mobs.isEmpty()) {
                WAIT.put(key, now + RETRY);
                return 0;
            }
            for (Mob m : mobs) m.getPersistentData().putLong(KEY, key);
            onWave(level, s, r, mobs);
        }
        List<UUID> ids = new ArrayList<>();
        for (Mob m : mobs) ids.add(m.getUUID());
        OPEN.put(key, new Open(ids, now));
        return ids.size();
    }

    private static void check(ServerLevel level, long now) {
        MegaData data = MegaData.get(level.getServer());
        for (Iterator<Map.Entry<Long, Open>> it = OPEN.entrySet().iterator(); it.hasNext(); ) {
            Map.Entry<Long, Open> e = it.next();
            int sid = LockdownMath.sectorOf(e.getKey()), rid = LockdownMath.roomOf(e.getKey());
            Sector s = data.sector(sid);
            Room r = s == null ? null : s.room(rid);
            if (r == null) {
                it.remove();
                continue;
            }
            AABB near = AABB.of(r.box).inflate(NEAR);
            List<ServerPlayer> party = new ArrayList<>();
            for (ServerPlayer p : level.players()) if (!p.isSpectator() && near.contains(p.position())) party.add(p);
            if (party.isEmpty()) continue;                                                    // far away its chunks may be unloaded, which would look like "all dead"
            Open o = e.getValue();
            o.mobs.removeIf(id -> !(level.getEntity(id) instanceof Mob m) || !m.isAlive());
            if (!o.mobs.isEmpty()) continue;
            it.remove();
            if (o.killed * 2 < o.size) continue;                                               // most of them were swept away after the party ran off: not beaten, the room fills again
            LockdownData.get(level.getServer()).markCleared(sid, rid);
            LockdownMsg.tellAll(party, LockdownMsg.text(LockdownText.SQUAD_CLEARED).withStyle(ChatFormatting.GREEN));
            NeoForge.EVENT_BUS.post(new RoomLockdownClearedEvent(level, sid, rid, 1, now - o.since, party));
        }
    }

    /** A monster of an open squad was killed (a squad that only vanished does not count as beaten). */
    static void onDeath(LivingDeathEvent e) {
        if (OPEN.isEmpty() || !(e.getEntity() instanceof Mob m) || m.level().isClientSide || !m.getPersistentData().contains(KEY)) return;
        Open o = OPEN.get(m.getPersistentData().getLong(KEY));
        if (o != null && o.mobs.remove(m.getUUID())) o.killed++;
    }

    static void reset() {
        OPEN.clear();
        WAIT.clear();
    }
}
