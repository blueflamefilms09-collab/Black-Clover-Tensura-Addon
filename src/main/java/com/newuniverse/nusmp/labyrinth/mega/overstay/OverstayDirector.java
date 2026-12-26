package com.newuniverse.nusmp.labyrinth.mega.overstay;

import com.newuniverse.nusmp.NUGameRules;
import com.newuniverse.nusmp.labyrinth.mega.FloorListener;
import com.newuniverse.nusmp.labyrinth.mega.FloorMap;
import com.newuniverse.nusmp.labyrinth.mega.MegaData;
import com.newuniverse.nusmp.labyrinth.mega.MegaDungeon;
import com.newuniverse.nusmp.labyrinth.mega.Room;
import com.newuniverse.nusmp.labyrinth.mega.Sector;
import com.newuniverse.nusmp.labyrinth.mega.enc.DepthConfig;
import com.newuniverse.nusmp.labyrinth.mega.enc.HuntSpots;
import com.newuniverse.nusmp.labyrinth.mega.enc.Sanctuary;
import com.newuniverse.nusmp.labyrinth.mega.gen.SectorGenerator;
import com.newuniverse.nusmp.labyrinth.mega.guard.GuardConfig;
import com.newuniverse.nusmp.labyrinth.mega.guard.GuardianScaling;
import com.newuniverse.nusmp.labyrinth.mega.system.SystemSync;
import com.newuniverse.nusmp.particle.fx.Fx;
import com.newuniverse.nusmp.particle.fx.FxOld;
import com.newuniverse.nusmp.particle.fx.FxThemes;
import com.newuniverse.nusmp.quests.NusmpEvents;
import com.newuniverse.nusmp.quests.QuestHooks;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Why: a floor is not a camp (7.36.0, docs/labyrinth/overstay.md). Counts the time each party spends on a floor of 1 to 100, warns twice, then sends the Juggernaut and leads its hunt: whom it follows,
 * how it catches up through the walls, and when it goes (killed, everybody gone, or six minutes over). A floor belongs to one party, so all of it is kept per sector ({@link OverstayData}).
 * Cost: once a second per floor with players on it, a few distance checks; at most one Juggernaut per floor and {@code overstayMaxAlive} on the server; no block is changed.
 */
public final class OverstayDirector {
    private OverstayDirector() {}

    /** Sector id: the Juggernaut that hunts there, the "something is coming" bar, and the seconds nobody has been there. */
    private static final Map<Integer, JuggernautBoss> LIVE = new HashMap<>();
    private static final Map<Integer, ServerBossEvent> BARS = new HashMap<>();
    private static final Map<Integer, Integer> EMPTY = new HashMap<>();
    /** Player: the sector they are in and how long they have been there, in seconds. */
    private static final Map<UUID, int[]> STAY = new HashMap<>();
    private static final double SEND_FROM = 40.0, LOST_AT = 36.0;
    private static final int LOST_SECONDS = 5;
    private static boolean pruned;

    static final FloorListener LISTENER = new FloorListener() {
        @Override
        public void onFloorEntered(ServerPlayer p, int floor, int previous) {
            Sector s = MegaDungeon.sectorAt(p.level(), p.blockPosition());
            if (previous != 0 && floor != previous && s != null && SystemSync.hasConnection(p)) changedFloor(p, s);
        }
    };

    // ---------------------------------------------------------------- is it on
    /** The minutes of the rule, 0 when the Overstay Boss is off. */
    static int minutes(ServerLevel level) {
        return DepthConfig.get(DepthConfig.OVERSTAY) && level.getDifficulty() != Difficulty.PEACEFUL ? Math.max(0, NUGameRules.overstayMinutes(level)) : 0;
    }

    private static boolean watched(Sector s) { return s.isFloor() && OverstayRules.applies(s.firstFloor()) && SectorGenerator.playable(s); }

    static JuggernautBoss live(int sector) {
        JuggernautBoss b = LIVE.get(sector);
        if (b != null && b.isRemoved()) LIVE.remove(sector);
        return b == null || b.isRemoved() ? null : b;
    }

    private static boolean hunted(ServerPlayer p) { return p.isAlive() && !p.isSpectator() && !p.isCreative(); }

    // ---------------------------------------------------------------- once a second
    static void onServerTick(ServerTickEvent.Post e) {
        MinecraftServer server = e.getServer();
        if (server.getTickCount() % 20 != 13) return;
        ServerLevel level = MegaDungeon.level(server);
        if (level == null || level.players().isEmpty() && LIVE.isEmpty()) return;
        if (minutes(level) == 0) {
            clear();
            return;
        }
        MegaData mega = MegaData.get(server);
        if (!pruned) {
            pruned = true;
            OverstayData.get(server).prune(id -> mega.sector(id) != null);
        }
        Map<Sector, List<ServerPlayer>> floors = new HashMap<>();
        for (ServerPlayer p : level.players()) {
            if (!hunted(p)) continue;
            Sector s = mega.sectorAt(p.blockPosition());
            if (s == null || !watched(s)) continue;
            floors.computeIfAbsent(s, k -> new ArrayList<>()).add(p);
            int[] stay = STAY.computeIfAbsent(p.getUUID(), k -> new int[] {s.id, 0});
            if (stay[0] != s.id) {
                stay[0] = s.id;
                stay[1] = 0;
            }
            stay[1]++;
        }
        OverstayData data = OverstayData.get(server);
        List<Sector> order = new ArrayList<>(floors.keySet());
        order.sort(Comparator.comparingInt(s -> -data.of(s.id).clock.seconds));                       // with every place taken, the party that has waited longest is next
        for (Sector s : order) second(level, s, floors.get(s));
        Set<Integer> here = order.stream().map(s -> s.id).collect(Collectors.toSet());
        EMPTY.keySet().removeAll(here);
        for (Integer id : List.copyOf(LIVE.keySet())) if (!here.contains(id) && EMPTY.merge(id, 1, Integer::sum) >= OverstayRules.EMPTY_SECONDS) withdraw(id);   // everybody dead or logged out: it waits in the wall, the hunt is not over
        for (Integer id : List.copyOf(BARS.keySet())) if (!here.contains(id)) dropBar(id);
    }

    /** One second of a party on a floor. */
    static void second(ServerLevel level, Sector s, List<ServerPlayer> party) {
        OverstayData data = OverstayData.get(level.getServer());
        OverstayData.Floor f = data.of(s.id);
        int minutes = minutes(level), floor = s.firstFloor();
        if (f.beaten || minutes == 0) return;
        data.setDirty();
        if (f.hunt >= 0) {
            hunt(level, s, f, party);
            return;
        }
        boolean resting = true;
        for (ServerPlayer p : party) {
            Room r = s.roomAt(p.blockPosition());
            if (r == null || !r.kind.isSafe()) resting = false;
        }
        if (com.newuniverse.nusmp.labyrinth.mega.party.PartyService.oneDungeon()) {                // a floor many parties pass through: only the time of those who are here now counts
            int longest = 0;
            for (ServerPlayer p : party) {
                int[] stay = STAY.get(p.getUUID());
                longest = Math.max(longest, stay == null ? Integer.MAX_VALUE : stay[1]);
            }
            if (f.clock.seconds > longest) {
                f.clock.seconds = longest;
                f.stage = 0;
            }
        }
        f.clock.second(resting);
        int stage = OverstayRules.stage(f.clock.seconds, minutes, floor);
        if (f.stage < 1 && stage >= 1) {
            f.stage = 1;
            tell(party, OverstayText.of(OverstayText.LISTEN), ChatFormatting.GRAY, SoundEvents.WARDEN_NEARBY_CLOSE, 0.7f);
            for (ServerPlayer p : party) JuggernautBoss.ash(level, p.position(), 4f);
        }
        if (f.stage < 2 && stage >= 2) {
            f.stage = 2;
            tell(party, OverstayText.of(OverstayText.COMING), ChatFormatting.RED, SoundEvents.WARDEN_NEARBY_CLOSER, 0.6f);
        }
        if (stage < 2) return;
        if (stage == 3 && LIVE.size() < DepthConfig.get(DepthConfig.OVERSTAY_MAX) && send(level, s, f, party) != null) return;
        int from = OverstayRules.at(2, minutes, floor), to = OverstayRules.at(3, minutes, floor);
        bar(s.id, party, Math.min(1f, (f.clock.seconds - from) / (float) Math.max(1, to - from)));
        if (f.clock.seconds % 2 == 0) {
            for (ServerPlayer p : party) {
                p.playNotifySound(SoundEvents.WARDEN_HEARTBEAT, SoundSource.HOSTILE, 1.2f, 0.7f);
                Fx.spray(level, FxThemes.DUNGEON_GUARDIAN, FxOld.ASH, p.getX(), p.getY() + 3, p.getZ(), 30, 4, 1.5, 4, 0);
            }
        }
    }

    // ---------------------------------------------------------------- it comes
    /** Sends it (or brings it back into a hunt that was interrupted). Null when no place on the floor fits right now. */
    static JuggernautBoss send(ServerLevel level, Sector s, OverstayData.Floor f, List<? extends ServerPlayer> party) {
        JuggernautBoss b = JuggernautBoss.create(level);
        if (b == null || party.isEmpty()) return null;
        int threat = FloorMap.threat(s.firstFloor());
        b.bind(s.id, OverstayRules.health(GuardConfig.get(GuardConfig.GUARDIAN_BASE_HEALTH), GuardConfig.get(GuardConfig.THREAT_HEALTH_SCALE), threat),
                OverstayRules.hit(GuardConfig.get(GuardConfig.THREAT_DAMAGE_SCALE), threat), GuardianScaling.armor(threat), f.share);
        Random rnd = new Random(level.getRandom().nextLong());
        if (!HuntSpots.far(level, b, s, party, SEND_FROM, rnd) && !HuntSpots.near(level, b, s, party.get(0), rnd)) return null;
        b.setArena(b.blockPosition());
        if (!level.addFreshEntity(b)) return null;
        LIVE.put(s.id, b);
        f.hunt = Math.max(0, f.hunt);
        f.stage = 3;
        dropBar(s.id);
        JuggernautBoss.ash(level, b.position(), 8f);
        tell(party, OverstayText.of(OverstayText.NOTICED), ChatFormatting.DARK_RED, SoundEvents.WARDEN_ROAR, 0.7f);
        tell(party, OverstayText.of(OverstayText.RUN, Math.max(1, (OverstayRules.HUNT_SECONDS - f.hunt + 59) / 60)), ChatFormatting.RED, null, 1f);
        return b;
    }

    private static void hunt(ServerLevel level, Sector s, OverstayData.Floor f, List<ServerPlayer> party) {
        JuggernautBoss b = live(s.id);
        if (b == null) {
            if (LIVE.size() < DepthConfig.get(DepthConfig.OVERSTAY_MAX)) send(level, s, f, party);
            return;
        }
        if (b.isDeadOrDying()) return;
        f.share = b.getHealth() / b.getMaxHealth();
        if (++f.hunt >= OverstayRules.HUNT_SECONDS) {
            JuggernautBoss.ash(level, b.position(), 6f);
            withdraw(s.id);
            f.restart();
            tell(party, OverstayText.of(OverstayText.LEFT), ChatFormatting.GRAY, SoundEvents.WARDEN_DIG, 0.8f);
            return;
        }
        List<OverstayRules.Candidate> open = new ArrayList<>();
        for (ServerPlayer p : party) {
            Room r = s.roomAt(p.blockPosition());
            if (r == null || !Sanctuary.is(r.kind)) open.add(new OverstayRules.Candidate(p.getUUID(), STAY.getOrDefault(p.getUUID(), new int[2])[1], p.getHealth()));
        }
        UUID id = OverstayRules.prey(open);
        ServerPlayer prey = null;
        for (ServerPlayer p : party) if (p.getUUID().equals(id)) prey = p;
        b.hunt(prey);                                                                                  // nobody it may reach (all in safe rooms): it waits, the six minutes go on
        Room den = s.roomAt(b.blockPosition());
        boolean trespass = den != null && Sanctuary.is(den.kind);
        Random rnd = new Random(level.getRandom().nextLong());
        if (prey == null) {
            if (trespass) HuntSpots.far(level, b, s, party, SEND_FROM, rnd);
            return;
        }
        boolean stuck = b.position().distanceToSqr(b.stood) < 1.0 && b.distanceTo(prey) > 8 && !b.hasLineOfSight(prey);
        b.stood = b.position();
        b.lost = trespass || stuck || b.distanceTo(prey) > LOST_AT ? b.lost + 1 : 0;
        if (b.lost < LOST_SECONDS && !trespass || b.shell() > 0) return;
        b.lost = 0;
        BlockPos from = b.blockPosition();
        if (!HuntSpots.near(level, b, s, prey, rnd)) return;                                           // through the walls
        b.getNavigation().stop();
        JuggernautBoss.ash(level, from.getCenter(), 3f);
        JuggernautBoss.ash(level, b.position(), 4f);
        level.playSound(null, b.blockPosition(), SoundEvents.WARDEN_EMERGE, SoundSource.HOSTILE, 1.4f, 1.4f);
    }

    // ---------------------------------------------------------------- it goes
    static void onKilled(JuggernautBoss b, DamageSource source) {
        if (!(b.level() instanceof ServerLevel level)) return;
        LIVE.remove(b.sector());
        OverstayData data = OverstayData.get(level.getServer());
        OverstayData.Floor f = data.of(b.sector());
        f.restart();
        f.beaten = true;
        data.setDirty();
        List<ServerPlayer> who = QuestHooks.participants(b, source);
        tell(who, OverstayText.of(OverstayText.SLAIN), ChatFormatting.GOLD, SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, 1f);
        for (ServerPlayer p : who) NusmpEvents.fire(p, "mega.overstay_slain");
    }

    /** A player took the stairs: a way out of the hunt, and a floor nobody is on any more forgets its time. */
    private static void changedFloor(ServerPlayer p, Sector now) {
        ServerLevel level = p.serverLevel();
        OverstayData data = OverstayData.get(p.server);
        int[] stay = STAY.remove(p.getUUID());
        if (stay != null && stay[0] != now.id) {
            if (live(stay[0]) != null && hunted(p)) {
                tell(List.of(p), OverstayText.of(OverstayText.ESCAPED), ChatFormatting.GREEN, SoundEvents.IRON_DOOR_CLOSE, 0.6f);
                NusmpEvents.fire(p, "mega.overstay_escape");
            }
            if (alone(level, p, stay[0])) {
                withdraw(stay[0]);
                data.of(stay[0]).restart();
            }
        }
        if (alone(level, p, now.id)) data.of(now.id).restart();
        data.setDirty();
    }

    /** Is no other living player on this floor? */
    private static boolean alone(ServerLevel level, ServerPlayer p, int sector) {
        MegaData mega = MegaData.get(level.getServer());
        for (ServerPlayer q : level.players()) {
            if (q == p || !hunted(q)) continue;
            Sector s = mega.sectorAt(q.blockPosition());
            if (s != null && s.id == sector) return false;
        }
        return true;
    }

    /** Takes the Juggernaut and the bar of a floor away; what the floor remembers stays. */
    static void withdraw(int sector) {
        JuggernautBoss b = LIVE.remove(sector);
        if (b != null) b.discard();
        EMPTY.remove(sector);
        dropBar(sector);
    }

    private static void clear() {
        for (Integer id : List.copyOf(LIVE.keySet())) withdraw(id);
        for (Integer id : List.copyOf(BARS.keySet())) dropBar(id);
    }

    // ---------------------------------------------------------------- what the party sees
    private static void bar(int sector, List<ServerPlayer> party, float progress) {
        ServerBossEvent bar = BARS.computeIfAbsent(sector, k -> new ServerBossEvent(OverstayText.of(OverstayText.BAR), BossEvent.BossBarColor.WHITE, BossEvent.BossBarOverlay.PROGRESS));
        bar.setProgress(progress);
        for (ServerPlayer p : List.copyOf(bar.getPlayers())) if (!party.contains(p)) bar.removePlayer(p);
        for (ServerPlayer p : party) if (SystemSync.hasConnection(p)) bar.addPlayer(p);
    }

    private static void dropBar(int sector) {
        ServerBossEvent bar = BARS.remove(sector);
        if (bar != null) bar.removeAllPlayers();
    }

    private static void tell(List<? extends ServerPlayer> party, Component c, ChatFormatting colour, SoundEvent sound, float pitch) {
        for (ServerPlayer p : party) {
            if (!SystemSync.hasConnection(p)) continue;
            p.sendSystemMessage(c.copy().withStyle(colour));
            if (sound != null) p.playNotifySound(sound, SoundSource.HOSTILE, 1.2f, pitch);
        }
    }

    // ---------------------------------------------------------------- housekeeping
    static void onLogout(PlayerEvent.PlayerLoggedOutEvent e) {
        STAY.remove(e.getEntity().getUUID());
        if (e.getEntity() instanceof ServerPlayer p) for (ServerBossEvent bar : BARS.values()) bar.removePlayer(p);
    }

    static void onServerStopped(ServerStoppedEvent e) {
        LIVE.clear();
        BARS.clear();
        EMPTY.clear();
        STAY.clear();
        pruned = false;
    }
}
