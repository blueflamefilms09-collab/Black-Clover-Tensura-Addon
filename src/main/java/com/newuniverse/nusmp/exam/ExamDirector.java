package com.newuniverse.nusmp.exam;

import com.mojang.logging.LogUtils;
import com.newuniverse.nusmp.arc.arena.ArcArena;
import com.newuniverse.nusmp.arc.arena.ArcArenaSave;
import com.newuniverse.nusmp.arc.arena.ArcArenaTravel;
import com.newuniverse.nusmp.arena.ReturnBook;
import com.newuniverse.nusmp.avatar.TensuraBridge;
import com.newuniverse.nusmp.blackclover.GrimoirePages;
import com.newuniverse.nusmp.exam.ExamRules.Test;
import com.newuniverse.nusmp.exam.ExamSession.Seat;
import com.newuniverse.nusmp.multiverse.MultiverseProfile;
import com.newuniverse.nusmp.quests.NusmpEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayer;
import org.slf4j.Logger;

import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** Everything that starts, feeds and ends exams: at most {@code exam.maxAtOnce} at once, one in each copy of the coliseum. Server thread only. */
public final class ExamDirector {
    private ExamDirector() {}

    private static final Logger LOG = LogUtils.getLogger();
    static final List<Test> ALL = List.of(Test.values());
    private static final int NEAR = 32, MAX_WAITING = 64;

    private static final ExamSession[] RUNNING = new ExamSession[ExamPlace.COPIES];
    private static final Map<UUID, ExamSession> BY_PLAYER = new HashMap<>();
    private static final Set<UUID> WAITING = new LinkedHashSet<>();

    static ExamSession sessionOf(UUID id) { return BY_PLAYER.get(id); }

    /** In the coliseum itself: before that the rules of the world hold. */
    static boolean inside(UUID id) { ExamSession s = sessionOf(id); return s != null && s.phase.ordinal() >= ExamSession.Phase.CARD.ordinal(); }

    static ExamSession at(int copy) { return RUNNING[copy]; }

    // ---------------------------------------------------------------- asking for it
    /** Why this player cannot take the exam now, or null. */
    static String refusal(ServerPlayer p) {
        if (!ExamConfig.enabled()) return "There is no entrance exam on this server.";
        if (sessionOf(p.getUUID()) != null) return "You are in the exam already.";
        if (GrimoirePages.grimoireOf(p).isEmpty()) return "Only somebody with a grimoire can take the exam.";
        int need = ExamConfig.get(ExamConfig.MIN_EP);
        if (need > 0 && TensuraBridge.ep(p) < need) return String.format(java.util.Locale.ROOT, "The exam opens at %,d EP. You have %,d. Learn your book first.", need, (long) TensuraBridge.ep(p));
        var t = ExamBook.read(p);
        int casts = ExamConfig.get(ExamConfig.MIN_CASTS) - t.getInt("casts");
        if (casts > 0 && !t.getBoolean("passed")) return "Cast " + casts + " more spells of your grimoire first.";
        long wait = Math.min(t.getLong("next") - now(p), ExamConfig.get(ExamConfig.RETRY_MINUTES) * 1200L);
        if (wait > 0) return "You can try again in " + (wait + 1199) / 1200 + " minutes.";
        if (ArcArena.in(p) || p.isPassenger()) return "Not from here.";
        return null;
    }

    static long now(ServerPlayer p) { return p.server.overworld().getGameTime(); }

    static boolean say(ServerPlayer p, String line) {
        p.sendSystemMessage(Component.literal(line).withStyle(ChatFormatting.GOLD));
        return false;
    }

    /** {@code /multiverse exam}, the gate of the coliseum: join the friends who are waiting, or open an exam. */
    public static boolean ask(ServerPlayer p) {
        String no = refusal(p);
        if (no != null) return say(p, no);
        for (ExamSession s : RUNNING) if (s != null && s.phase == ExamSession.Phase.GATHER && s.seats.size() < ExamRules.MAX_PLAYERS && nearSomebody(s, p)) {
            WAITING.remove(p.getUUID());
            seat(s, p);
            for (Seat other : s.seats.values()) { ServerPlayer o = s.player(other); if (o != null) say(o, p.getName().getString() + " takes the exam with you. (" + s.seats.size() + " of " + ExamRules.MAX_PLAYERS + ")"); }
            return true;
        }
        List<ServerPlayer> friends = p.serverLevel().getPlayers(o -> o != p && !o.isSpectator() && o.distanceToSqr(p) <= NEAR * NEAR && refusal(o) == null);
        ExamSession s = open(p, ALL, false, !friends.isEmpty());
        if (s == null) {
            if (WAITING.size() < MAX_WAITING) WAITING.add(p.getUUID());
            return say(p, "All places are taken. You are number " + place(p.getUUID()) + " in the line; the exam calls you by itself.");
        }
        for (ServerPlayer f : friends) f.sendSystemMessage(Component.literal(p.getName().getString() + " takes the Magic Knights Entrance Exam. You have 60 seconds to come along.").withStyle(ChatFormatting.GOLD)
                .append(ExamSession.button(" [Take it too]", "/multiverse exam")));
        say(p, friends.isEmpty() ? "The coliseum opens its gates." : "Your friends have 60 seconds to join. To start at once: /multiverse exam ready");
        return true;
    }

    private static int place(UUID id) { int n = 0; for (UUID w : WAITING) { n++; if (w.equals(id)) return n; } return n + 1; }

    private static boolean nearSomebody(ExamSession s, ServerPlayer p) {
        for (Seat other : s.seats.values()) { ServerPlayer o = s.player(other); if (o != null && o.level() == p.level() && o.distanceToSqr(p) <= NEAR * NEAR) return true; }
        return false;
    }

    /** A new exam for this player in a free copy, or null when there is none. */
    static ExamSession open(ServerPlayer p, List<Test> tests, boolean trial, boolean gather) {
        ServerLevel arena = p.server.getLevel(ArcArena.DIMENSION);
        if (arena == null) return null;
        for (int c = 0; c < Math.min(RUNNING.length, ExamConfig.get(ExamConfig.MAX_AT_ONCE)); c++) if (RUNNING[c] == null) {
            RUNNING[c] = new ExamSession(c, arena, tests, trial, gather);
            seat(RUNNING[c], p);
            return RUNNING[c];
        }
        return null;
    }

    private static void seat(ExamSession s, ServerPlayer p) {
        s.add(p);
        BY_PLAYER.put(p.getUUID(), s);
    }

    static void ready(ServerPlayer p) {
        ExamSession s = sessionOf(p.getUUID());
        if (s == null) return;
        if (s.phase == ExamSession.Phase.GATHER) { if (s.seats.keySet().iterator().next().equals(p.getUUID())) s.clock = 0; }
        else if (s.phase == ExamSession.Phase.CARD) s.seats.get(p.getUUID()).ready = true;
    }

    // ---------------------------------------------------------------- moving people
    static void put(ServerPlayer p, ServerLevel level, Vec3 at, float yaw) {
        if (p instanceof FakePlayer) { p.setPos(at); return; }                          // a self-test's stand-in has no connection to be moved by
        p.stopRiding();
        p.teleportTo(level, at.x, at.y, at.z, yaw, 0f);
        p.fallDistance = 0;
    }

    static void carryIn(ServerPlayer p, ServerLevel arena, Vec3 at) {
        if (!ArcArena.in(p)) {
            ArcArenaSave save = ArcArenaSave.get(p.server);
            save.returns().put(p.getUUID(), new ReturnBook.Entry(p.level().dimension().location().toString(), p.getX(), p.getY(), p.getZ(), p.getYRot(), p.getXRot()));
            save.setDirty();
        }
        put(p, arena, at, 180f);
    }

    // ---------------------------------------------------------------- the end of it
    /** Takes one player out of an exam; {@code p} is null when they are gone for good. */
    static void drop(ExamSession s, Seat seat, ServerPlayer p) {
        if (seat.duel != null) { seat.duel.close(p); seat.duel = null; }
        ExamSession.closeTask(seat, p);
        if (p != null) ExamNet.send(p, ExamNet.State.OVER);
        s.seats.remove(seat.id);
        BY_PLAYER.remove(seat.id, s);
        if (p != null && !(p instanceof FakePlayer) && ArcArena.in(p) && ExamPlace.copyAt(p.getX(), p.getZ()) >= 0) ArcArenaTravel.leave(p);
    }

    /** {@code /multiverse exam leave}. */
    static boolean leave(ServerPlayer p) {
        ExamSession s = sessionOf(p.getUUID());
        if (s == null) return WAITING.remove(p.getUUID()) ? say(p, "You step out of the line.") : say(p, "You are in no exam.");
        drop(s, s.seats.get(p.getUUID()), p);
        return true;
    }

    /** Really dead ({@code /kill}, the void): out of the exam, and they wake up where they always do. */
    static void dead(ServerPlayer p) {
        ExamSession s = sessionOf(p.getUUID());
        if (s == null) return;
        drop(s, s.seats.get(p.getUUID()), null);
        ArcArenaSave.get(p.server).returns().take(p.getUUID());
    }

    static void end(int copy) {
        ExamSession s = RUNNING[copy];
        if (s == null) return;
        RUNNING[copy] = null;
        s.clear();
        for (Seat seat : List.copyOf(s.seats.values())) drop(s, seat, s.player(seat));
    }

    static void stopAll() { for (int c = 0; c < RUNNING.length; c++) end(c); WAITING.clear(); }

    /** The captains have seen everything: the points are written down, the hands go up. */
    static void graded(ServerPlayer p, Seat s) {
        int points = ExamRules.points(s.percent), stars = ExamRules.stars(s.hands);
        boolean first = !ExamBook.read(p).getBoolean("paid");
        ExamBook.write(p, t -> {
            t.putInt("best", Math.max(points, t.getInt("best")));
            t.putLong("next", now(p) + ExamConfig.get(ExamConfig.RETRY_MINUTES) * 1200L);
            t.putInt("hands", s.hands);
            if (s.hands == 0) return;
            t.putBoolean("passed", true);
            t.putString("reason", s.last ? "last" : "exam");
            t.putBoolean("paid", true);
        });
        say(p, "You have " + points + " of 100 points. " + (s.hands == 0 ? "No captain raises a hand. Try again in " + ExamConfig.get(ExamConfig.RETRY_MINUTES) + " minutes." : "Hands: " + Integer.bitCount(s.hands) + " of 9."));
        ExamNet.send(p, new ExamNet.Result(java.util.stream.Stream.concat(java.util.Arrays.stream(s.percent).mapToObj(v -> (int) Math.round(v)), java.util.stream.Stream.of(points)).toList(), s.hands, first ? stars : 0));
        EmptyRoad.ask(p);
        if (s.hands == 0) return;
        if (first) MultiverseProfile.addStars(p, stars);
        NusmpEvents.fire(p, "exam.passed");
        NusmpEvents.fire(p, "exam.hands", String.valueOf(Integer.bitCount(s.hands)));
        if (s.last) NusmpEvents.fire(p, "exam.last");
        for (int c = 0; c < ExamRules.CAPTAINS.size(); c++) if ((s.hands >> c & 1) != 0) {
            ExamRules.Captain cap = ExamRules.CAPTAINS.get(c);
            p.sendSystemMessage(ExamTexts.says(cap.name(), cap.line()).copy().append(ExamSession.button(" [Join " + squadName(c) + "]", "/multiverse exam choose " + cap.squad())));
            p.sendSystemMessage(Component.literal("   " + ExamTexts.gift(c)).withStyle(ChatFormatting.GRAY));
        }
    }

    static String squadName(int c) { return com.newuniverse.nusmp.multiverse.SquadStyle.values()[c].display; }

    /** Takes one of the hands that went up in the last exam: once. */
    static boolean choose(ServerPlayer p, int squad) {
        int hands = ExamBook.read(p).getInt("hands");
        if (squad < 0 || squad >= ExamRules.CAPTAINS.size() || (hands >> squad & 1) == 0) return say(p, "That captain did not raise a hand.");
        ExamBook.write(p, t -> { t.putInt("hands", 0); t.putString("squad", ExamRules.CAPTAINS.get(squad).squad()); });
        say(p, "Welcome to the " + squadName(squad) + ". " + ExamTexts.gift(squad));
        ExamSession s = sessionOf(p.getUUID());
        if (s != null && s.phase == ExamSession.Phase.RESULT) drop(s, s.seats.get(p.getUUID()), p);
        return true;
    }

    /** An admin's wish for the next duel; forgotten when the server stops. */
    private static final Map<UUID, String> FORCED = new HashMap<>();

    static void force(ServerPlayer p, String rival) { FORCED.put(p.getUUID(), rival); }

    static String forced(UUID id) { return FORCED.remove(id); }

    static void onCast(ServerPlayer p) {
        ExamBook.countCast(p);
        if (task(p.getUUID()) instanceof ExamTask.Growing g) g.spell(p);
    }

    /** The small test this player is in now, or null. */
    static ExamTask task(UUID id) {
        ExamSession s = sessionOf(id);
        ExamSession.Seat seat = s == null ? null : s.seats.get(id);
        return seat == null ? null : seat.task;
    }

    static void act(ServerPlayer p, int what) {
        if (what == ExamNet.READY) ready(p);
        else if (what == ExamNet.SHOOT && task(p.getUUID()) instanceof ExamTask.Marks m) m.shoot(p);
    }

    static void wallHit(ExamRivalEntity wall, float damage) { if (task(wall.foe()) instanceof ExamTask.Wall w && w.wall == wall) w.hit(damage); }

    // ---------------------------------------------------------------- the tick
    static void tick(MinecraftServer server) {
        for (int c = 0; c < RUNNING.length; c++) {
            ExamSession s = RUNNING[c];
            if (s == null) continue;
            try { s.tick(); }
            catch (RuntimeException ex) {
                LOG.error("[anime_multiverse] the exam in copy {} failed and is ended without a penalty", c, ex);
                s.phase = ExamSession.Phase.OVER;
            }
            if (s.phase == ExamSession.Phase.OVER) end(c);
        }
        if (!WAITING.isEmpty() && server.getTickCount() % 20 == 0) call(server);
    }

    /** A place is free: the first one of the line who can come. */
    private static void call(MinecraftServer server) {
        boolean free = false;
        for (int c = 0; c < Math.min(RUNNING.length, ExamConfig.get(ExamConfig.MAX_AT_ONCE)); c++) free |= RUNNING[c] == null;
        if (!free) return;
        UUID id = WAITING.iterator().next();
        WAITING.remove(id);
        ServerPlayer p = server.getPlayerList().getPlayer(id);
        if (p != null) ask(p);
    }

    /** Back on the server: in the exam that still runs, or home from a copy where none runs any more. */
    static void onJoin(ServerPlayer p) {
        ExamBook.meet(p);
        if (sessionOf(p.getUUID()) == null && ArcArena.in(p) && ExamPlace.copyAt(p.getX(), p.getZ()) >= 0) ArcArenaTravel.leave(p);
    }

    /** Out of the arenas by any other way: out of the exam. */
    static void onDimension(ServerPlayer p) {
        ExamSession s = sessionOf(p.getUUID());
        if (s != null && s.phase.ordinal() >= ExamSession.Phase.CARD.ordinal() && !ArcArena.in(p)) drop(s, s.seats.get(p.getUUID()), p);
    }

    static void onStopped() {
        java.util.Arrays.fill(RUNNING, null);
        BY_PLAYER.clear();
        WAITING.clear();
        FORCED.clear();
        ExamDuel.OF.clear();
        ExamPlace.forget();
    }
}
