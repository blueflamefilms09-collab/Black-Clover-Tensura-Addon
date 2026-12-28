package com.newuniverse.nusmp.labyrinth.mega.goal;

import com.newuniverse.nusmp.NUGameRules;
import com.newuniverse.nusmp.labyrinth.mega.FloorListener;
import com.newuniverse.nusmp.labyrinth.mega.Marker;
import com.newuniverse.nusmp.labyrinth.mega.MarkerKind;
import com.newuniverse.nusmp.labyrinth.mega.MegaData;
import com.newuniverse.nusmp.labyrinth.mega.MegaDungeon;
import com.newuniverse.nusmp.labyrinth.mega.Room;
import com.newuniverse.nusmp.labyrinth.mega.RoomKind;
import com.newuniverse.nusmp.labyrinth.mega.Sector;
import com.newuniverse.nusmp.labyrinth.mega.enc.DepthConfig;
import com.newuniverse.nusmp.labyrinth.mega.enc.FloorElite;
import com.newuniverse.nusmp.labyrinth.mega.gen.SectorGenerator;
import com.newuniverse.nusmp.labyrinth.mega.lockdown.GuaranteedSquads;
import com.newuniverse.nusmp.labyrinth.mega.system.SystemSync;
import com.newuniverse.nusmp.quests.NusmpEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Why: the stairs to the next floor are earned (7.34.0). Each floor of the floor model that is not a boss floor (its Gatekeeper guards that one) asks its party for one to three goals
 * ({@link StairsGoal}); until they are done {@link com.newuniverse.nusmp.labyrinth.mega.travel.StairTravel} does not take anybody on, and says what is missing and where it is. The way back is always
 * free, {@code /dungeon unstuck} is untouched, and after {@code stairsOpenAfterMinutes} on the floor the seal wears out. A floor belongs to one party, so the state is kept per sector
 * ({@link GoalData}). Cost: once a second per floor with players on it, a few distance checks; the floor key is one item entity, made only while a player is near its place; no packets but chat lines.
 */
public final class DungeonGoals {
    private DungeonGoals() {}

    private static final String KEY_TAG = "nusmp_floor_key";
    private static final double KEY_REACH = 3.0, KEY_SHOW = 40.0, KEY_STAYS = 16.0;
    private static final int KEY_PLACES = 6;
    private static final Map<Integer, List<BlockPos>> KEY_AT = new HashMap<>();
    private static boolean pruned;

    static final FloorListener LISTENER = new FloorListener() {
        @Override
        public void onFloorEntered(ServerPlayer p, int floor, int previous) {
            if (floor == previous || !SystemSync.hasConnection(p)) return;
            Sector s = MegaDungeon.sectorAt(p.level(), p.blockPosition());
            if (s == null || !sealed(p.serverLevel(), s)) return;
            GoalData.Floor f = GoalData.get(p.server).of(s.id);
            Component all = null;
            for (StairsGoal.Kind k : plan(p.serverLevel(), s)) {
                if ((f.done & k.bit()) != 0) continue;
                Component one = words(p.serverLevel(), s, f, k);
                all = all == null ? one : text(GoalText.AND, all, one);
            }
            if (all != null) p.sendSystemMessage(text(GoalText.INTRO, all).withStyle(ChatFormatting.GOLD));
        }
    };

    public static MutableComponent text(String key, Object... args) { return Component.translatableWithFallback(key, GoalText.english(key), args); }

    static boolean on(Level level) { return DepthConfig.get(DepthConfig.EARNED_STAIRS) && NUGameRules.earnedStairs(level); }

    private static boolean asks(ServerLevel level, Sector s) { return on(level) && s.isFloor() && !s.isBossFloor() && s.stairForward != null && SectorGenerator.playable(s); }

    // ---------------------------------------------------------------- what the floor asks for
    static List<StairsGoal.Kind> plan(ServerLevel level, Sector s) {
        Set<StairsGoal.Kind> can = EnumSet.noneOf(StairsGoal.Kind.class);
        if (!GuaranteedSquads.rooms(s).isEmpty()) {
            can.add(StairsGoal.Kind.HOLD);
            if (GuaranteedSquads.on() && level.getDifficulty() != Difficulty.PEACEFUL) {
                can.add(StairsGoal.Kind.SQUADS);
                if (DepthConfig.get(DepthConfig.ELITES)) can.add(StairsGoal.Kind.HUNT);
            }
        }
        if (!keyPlaces(s).isEmpty()) can.add(StairsGoal.Kind.KEY);
        return StairsGoal.plan(s.seed, s.firstFloor(), can, DepthConfig.get(DepthConfig.KEY_EVERY_FLOOR));
    }

    /**
     * The places of the floor key: a monster's standing place in each of the ordinary rooms farthest from both stairs, the farthest first, so it is never on the straight way. It starts in the
     * first and moves among them ({@link #moveKey}). Empty when the floor has none.
     */
    static List<BlockPos> keyPlaces(Sector s) {
        return KEY_AT.computeIfAbsent(s.id, id -> {
            BlockPos from = SectorGenerator.padOf(s);
            if (from == null || s.stairForward == null) return List.of();
            Map<Integer, BlockPos> byRoom = new LinkedHashMap<>();
            for (Marker m : s.markers) {
                if (m.kind() != MarkerKind.SPAWN) continue;
                Room r = s.roomAt(m.pos());
                if (r == null || r.kind != RoomKind.HALL && r.kind != RoomKind.SET_PIECE && r.kind != RoomKind.TREASURE && r.kind != RoomKind.CAVERN) continue;
                byRoom.putIfAbsent(r.id, m.pos());
            }
            List<BlockPos> all = new ArrayList<>(byRoom.values());
            all.sort(java.util.Comparator.comparingDouble(b -> -Math.sqrt(b.distSqr(from)) - Math.sqrt(b.distSqr(s.stairForward))));
            return List.copyOf(all.subList(0, Math.min(KEY_PLACES, (all.size() + 1) / 2)));
        });
    }

    /** Where the floor key is now, or null when the floor has none. */
    static BlockPos keyAt(ServerLevel level, Sector s) {
        List<BlockPos> at = keyPlaces(s);
        return at.isEmpty() ? null : at.get(StairsGoal.keyPlace(s.seed, GoalData.get(level.getServer()).of(s.id).hop, at.size()));
    }

    /** The key goes to another place of the floor. */
    static void moveKey(ServerLevel level, Sector s) {
        GoalData data = GoalData.get(level.getServer());
        GoalData.Floor f = data.of(s.id);
        f.hop++;
        f.hopAt = f.seconds;
        data.setDirty();
    }

    private static Room holdRoom(Sector s) {
        List<Room> rooms = GuaranteedSquads.rooms(s);
        return rooms.get(rooms.size() - 1);
    }

    private static int beaten(ServerLevel level, Sector s) {
        int n = 0;
        for (Room r : GuaranteedSquads.rooms(s)) if (GuaranteedSquads.cleared(level.getServer(), s, r)) n++;
        return n;
    }

    private static int squadsAsked(Sector s) { return Math.min(StairsGoal.SQUADS_TO_BEAT, GuaranteedSquads.rooms(s).size()); }

    private static Component words(ServerLevel level, Sector s, GoalData.Floor f, StairsGoal.Kind k) {
        return switch (k) {
            case HUNT -> text(GoalText.HUNT);
            case KEY -> text(GoalText.KEY);
            case HOLD -> text(GoalText.HOLD, StairsGoal.HOLD_SECONDS - f.hold);
            case SQUADS -> text(GoalText.SQUADS, beaten(level, s), squadsAsked(s));
        };
    }

    private static BlockPos where(ServerLevel level, Sector s, StairsGoal.Kind k, BlockPos from) {
        switch (k) {
            case HUNT: return GuaranteedSquads.rooms(s).get(0).center();
            case KEY: return keyAt(level, s);
            case HOLD: return holdRoom(s).center();
            default:
                BlockPos best = null;
                for (Room r : GuaranteedSquads.rooms(s)) if (!GuaranteedSquads.cleared(level.getServer(), s, r) && (best == null || r.center().distSqr(from) < best.distSqr(from))) best = r.center();
                return best == null ? from : best;
        }
    }

    /** Is the marked elite of this floor still wanted? */
    public static boolean huntOpen(ServerLevel level, Sector s) {
        return sealed(level, s) && plan(level, s).contains(StairsGoal.Kind.HUNT) && (GoalData.get(level.getServer()).of(s.id).done & StairsGoal.Kind.HUNT.bit()) == 0;
    }

    // ---------------------------------------------------------------- the stairs
    static boolean sealed(ServerLevel level, Sector s) {
        if (!asks(level, s) || GoalData.get(level.getServer()).of(s.id).seal != StairsGoal.Seal.CLOSED || plan(level, s).isEmpty()) return false;
        if (com.newuniverse.nusmp.labyrinth.mega.party.PartyService.oneDungeon()) return true;           // the floors behind were climbed by others; whoever comes now earns the stairs on a fresh floor
        return MegaData.get(level.getServer()).chainSector(s.party, s.polarity, s.chainIndex + 2) == null;   // the floor after the next exists only once a party has been on the next: an old world's climbed floors stay open
    }

    /** May this player take the stairs on from floor {@code s}? Tells them what is missing when not. Creative players and a self-test's stand-in always may. */
    public static boolean mayPass(ServerLevel level, ServerPlayer p, Sector s) {
        if (!SystemSync.hasConnection(p) || p.isCreative() || !sealed(level, s)) return true;
        p.displayClientMessage(hint(level, s, p.blockPosition()).copy().withStyle(ChatFormatting.GOLD), true);
        return false;
    }

    static Component hint(ServerLevel level, Sector s, BlockPos from) {
        GoalData.Floor f = GoalData.get(level.getServer()).of(s.id);
        StairsGoal.Kind k = StairsGoal.next(plan(level, s), f.done);
        if (k == null) return text(GoalText.EARNED);
        BlockPos to = where(level, s, k, from);
        int left = Math.max(1, (limit() - f.seconds + 59) / 60);
        return text(GoalText.SEALED, words(level, s, f, k), text(GoalText.dir(StairsGoal.direction(to.getX() - from.getX(), to.getZ() - from.getZ()))),
                (int) Math.sqrt(to.distSqr(from)), left);
    }

    private static int limit() { return DepthConfig.get(DepthConfig.STAIRS_MINUTES) * 60; }

    // ---------------------------------------------------------------- once a second
    static void onServerTick(ServerTickEvent.Post e) {
        MinecraftServer server = e.getServer();
        if (server.getTickCount() % 20 != 9) return;
        ServerLevel level = MegaDungeon.level(server);
        if (level == null || level.players().isEmpty() || !on(level)) return;
        MegaData data = MegaData.get(server);
        if (!pruned) {
            pruned = true;
            GoalData.get(server).prune(id -> data.sector(id) != null);
        }
        Map<Sector, List<ServerPlayer>> floors = new LinkedHashMap<>();
        for (ServerPlayer p : level.players()) {
            if (!p.isAlive() || p.isSpectator()) continue;
            Sector s = data.sectorAt(p.blockPosition());
            if (s != null) floors.computeIfAbsent(s, k -> new ArrayList<>()).add(p);
        }
        floors.forEach((s, party) -> second(level, s, party));
    }

    /** One second of a party on a floor. */
    static void second(ServerLevel level, Sector s, List<ServerPlayer> party) {
        if (!sealed(level, s)) return;
        GoalData data = GoalData.get(level.getServer());
        GoalData.Floor f = data.of(s.id);
        f.seconds++;
        data.setDirty();
        List<StairsGoal.Kind> plan = plan(level, s);
        int before = f.done;
        for (StairsGoal.Kind k : plan) if ((f.done & k.bit()) == 0 && reached(level, s, f, k, party)) f.done |= k.bit();
        f.seal = StairsGoal.seal(plan, f.done, f.seconds, limit());
        if (f.seal == StairsGoal.Seal.CLOSED) {
            if (f.done != before) tell(party, text(GoalText.DONE, words(level, s, f, StairsGoal.next(plan, f.done))), ChatFormatting.GREEN);
            return;
        }
        boolean earned = f.seal == StairsGoal.Seal.EARNED;
        tell(party, text(earned ? GoalText.EARNED : GoalText.TIME), earned ? ChatFormatting.GREEN : ChatFormatting.GRAY);
        for (ServerPlayer p : party) {
            level.playSound(null, p.blockPosition(), SoundEvents.BEACON_DEACTIVATE, SoundSource.PLAYERS, 0.8f, 1.2f);
            if (earned) NusmpEvents.fire(p, "mega.stairs_earned");
        }
    }

    private static boolean reached(ServerLevel level, Sector s, GoalData.Floor f, StairsGoal.Kind k, List<ServerPlayer> party) {
        switch (k) {
            case HUNT: return GuaranteedSquads.cleared(level.getServer(), s, GuaranteedSquads.rooms(s).get(0));   // its death is seen by onDeath; this covers a marked elite that vanished
            case SQUADS: return beaten(level, s) >= squadsAsked(s);
            case HOLD:
                Room room = holdRoom(s);
                for (ServerPlayer p : party) {
                    if (!room.contains(p.blockPosition())) continue;
                    f.hold++;
                    if (f.hold % 5 == 0) for (ServerPlayer q : party) if (SystemSync.hasConnection(q)) q.displayClientMessage(text(GoalText.HOLDING, StairsGoal.HOLD_SECONDS - f.hold), true);
                    break;
                }
                return f.hold >= StairsGoal.HOLD_SECONDS;
            default:
                BlockPos at = keyAt(level, s);
                for (BlockPos old : keyPlaces(s)) if (!old.equals(at) && nearest(party, old) <= KEY_SHOW * KEY_SHOW) keys(level, old).forEach(ItemEntity::discard);    // a key left behind in a room that was not loaded
                double near = nearest(party, at);
                if (near <= KEY_REACH * KEY_REACH) {
                    keys(level, at).forEach(ItemEntity::discard);
                    level.playSound(null, at, SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.7f, 1.5f);
                    return true;
                }
                int moves = DepthConfig.get(DepthConfig.KEY_MOVES) * 60;
                if (com.newuniverse.nusmp.labyrinth.mega.twist.FloorTwists.is(com.newuniverse.nusmp.labyrinth.mega.twist.FloorTwist.RESTLESS, s.firstFloor())) moves /= 2;
                if (moves > 0 && keyPlaces(s).size() > 1 && f.seconds - f.hopAt >= moves && near > KEY_STAYS * KEY_STAYS) {
                    if (near <= KEY_SHOW * KEY_SHOW) keys(level, at).forEach(ItemEntity::discard);
                    moveKey(level, s);
                    tell(party, text(GoalText.KEY_MOVED), ChatFormatting.GOLD);
                    return false;
                }
                if (near <= KEY_SHOW * KEY_SHOW && keys(level, at).isEmpty()) showKey(level, at);
                return false;
        }
    }

    private static double nearest(List<ServerPlayer> party, BlockPos at) {
        double near = Double.MAX_VALUE;
        for (ServerPlayer p : party) near = Math.min(near, p.distanceToSqr(at.getX() + 0.5, at.getY(), at.getZ() + 0.5));
        return near;
    }

    static List<ItemEntity> keys(ServerLevel level, BlockPos at) { return level.getEntitiesOfClass(ItemEntity.class, new AABB(at).inflate(2.0), i -> i.getTags().contains(KEY_TAG)); }

    /** The key everybody sees: a glowing item nobody can pick up. Walking up to its place is what counts, so losing the entity loses nothing. */
    static void showKey(ServerLevel level, BlockPos at) {
        ItemEntity i = new ItemEntity(level, at.getX() + 0.5, at.getY() + 0.6, at.getZ() + 0.5, new ItemStack(Items.TRIAL_KEY), 0.0, 0.0, 0.0);
        i.setNeverPickUp();
        i.setUnlimitedLifetime();
        i.setNoGravity(true);
        i.setInvulnerable(true);
        i.setGlowingTag(true);
        i.addTag(KEY_TAG);
        i.setCustomName(text(GoalText.KEY_NAME).withStyle(ChatFormatting.GOLD));
        i.setCustomNameVisible(true);
        level.addFreshEntity(i);
    }

    private static void tell(List<ServerPlayer> party, Component c, ChatFormatting colour) {
        for (ServerPlayer p : party) if (SystemSync.hasConnection(p)) p.sendSystemMessage(c.copy().withStyle(colour));
    }

    // ---------------------------------------------------------------- the marked elite, admin, housekeeping
    static void onDeath(LivingDeathEvent e) {
        if (!(e.getEntity().level() instanceof ServerLevel level) || !e.getEntity().getTags().contains(FloorElite.TAG) || !e.getEntity().getPersistentData().contains(FloorElite.MARK)) return;
        GoalData data = GoalData.get(level.getServer());
        data.of(e.getEntity().getPersistentData().getInt(FloorElite.MARK)).done |= StairsGoal.Kind.HUNT.bit();
        data.setDirty();
    }

    /** The admin's "done": every goal of the floor counts as reached; the next second opens the stairs. */
    static void finish(ServerLevel level, Sector s) {
        GoalData data = GoalData.get(level.getServer());
        for (StairsGoal.Kind k : StairsGoal.Kind.values()) data.of(s.id).done |= k.bit();
        data.setDirty();
    }

    /** The admin's "reset": the floor's goal starts again. */
    static void restart(ServerLevel level, Sector s) {
        KEY_AT.remove(s.id);
        GoalData.get(level.getServer()).forget(s.id);
    }

    static void onServerStopped(ServerStoppedEvent e) {
        KEY_AT.clear();
        pruned = false;
    }
}
