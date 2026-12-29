package com.newuniverse.nusmp.exam;

import com.newuniverse.nusmp.arc.arena.ArcArena;
import com.newuniverse.nusmp.avatar.TensuraBridge;
import com.newuniverse.nusmp.exam.ExamRules.Test;
import com.newuniverse.nusmp.quests.NusmpEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** One exam in one copy of the coliseum: who takes it, which test runs, the clock. In memory only: a restart ends it without a penalty. */
final class ExamSession {
    enum Phase { GATHER, BUILD, CARD, RUN, LAST, RESULT, OVER }

    /** One player's place in it. */
    static final class Seat {
        final UUID id;
        final int ring;
        final double[] percent = new double[Test.values().length];
        boolean ready, done, last, graded, dry;
        int away, hands;
        ExamDuel duel;
        ExamTask task;
        /** Magicules before the small test: the seed drinks, the exam gives back. */
        double mana;
        String told = "";

        Seat(UUID id, int ring) { this.id = id; this.ring = ring; }
    }

    final int copy;
    final ServerLevel level;
    final List<Test> tests;
    /** Started by an admin: no conditions, and with a single test nothing is written down. */
    final boolean trial;
    final Map<UUID, Seat> seats = new LinkedHashMap<>();
    private final List<ExamRivalEntity> captains = new ArrayList<>();
    Phase phase;
    int clock, step = -1;

    ExamSession(int copy, ServerLevel level, List<Test> tests, boolean trial, boolean gather) {
        this.copy = copy;
        this.level = level;
        this.tests = tests;
        this.trial = trial;
        go(gather ? Phase.GATHER : Phase.BUILD, gather ? ExamRules.JOIN_TICKS : 0);
    }

    private void go(Phase next, int ticks) { phase = next; clock = ticks; }

    Test test() { return step < 0 || step >= tests.size() ? null : tests.get(step); }

    ServerPlayer player(Seat s) { return level.getServer().getPlayerList().getPlayer(s.id); }

    Seat add(ServerPlayer p) {
        int ring = 0;
        while (taken(ring)) ring++;
        Seat s = new Seat(p.getUUID(), ring);
        seats.put(s.id, s);
        return s;
    }

    private boolean taken(int ring) { for (Seat s : seats.values()) if (s.ring == ring) return true; return false; }

    Vec3 middle(Seat s) { double[] r = ExamRules.ring(s.ring); return ExamPlace.at(copy, r[0], 0, r[1]); }

    // ---------------------------------------------------------------- the clock
    void tick() {
        boolean anybody = false;
        for (Seat s : List.copyOf(seats.values())) {
            ServerPlayer p = player(s);
            if (p != null) { s.away = 0; anybody = true; }
            else if (++s.away > ExamRules.AWAY_TICKS) ExamDirector.drop(this, s, null);
        }
        if (seats.isEmpty()) { go(Phase.OVER, 0); return; }
        if (phase == Phase.GATHER || phase == Phase.BUILD) ExamPlace.step(level, copy, ExamConfig.get(ExamConfig.BLOCKS_PER_TICK));
        if (!anybody) return;                                                         // everybody is away: the clock stands
        clock--;
        switch (phase) {
            case GATHER -> { if (clock <= 0 || seats.size() >= ExamRules.MAX_PLAYERS) go(Phase.BUILD, 0); }
            case BUILD -> {
                if (ExamPlace.stands(copy)) enter();
                else if (clock % 40 == 0) all(p -> p.displayClientMessage(Component.literal("The coliseum opens its gates: " + ExamPlace.percent(copy) + " %").withStyle(ChatFormatting.GOLD), true));
            }
            case CARD -> { if ((clock <= 0 || everybody(s -> s.ready)) && everybody(s -> player(s) != null)) begin(); }                // who is away keeps the seat for two minutes
            case RUN, LAST -> run();
            case RESULT -> { grade(); if (clock <= 0) go(Phase.OVER, 0); }
            default -> { }
        }
        if (phase.ordinal() >= Phase.CARD.ordinal() && level.getGameTime() % 10 == 0) all(this::hold);
        if (level.getGameTime() % 5 == 0) for (Seat s : seats.values()) { ServerPlayer p = player(s); if (p != null) tell(s, p); }
    }

    /** Nobody leaves the coliseum by falling or flying over the wall. */
    private void hold(ServerPlayer p) {
        Vec3 mid = ExamPlace.at(copy, 0, 0, 0);
        double dx = p.getX() - mid.x, dz = p.getZ() - mid.z;
        if (p.level() == level && (p.getY() < mid.y - 4 || dx * dx + dz * dz > ExamPlace.REACH * ExamPlace.REACH)) ExamDirector.put(p, level, middle(seats.get(p.getUUID())), p.getYRot());
    }

    private void all(java.util.function.Consumer<ServerPlayer> what) {
        for (Seat s : List.copyOf(seats.values())) { ServerPlayer p = player(s); if (p != null) what.accept(p); }
    }

    private boolean everybody(java.util.function.Predicate<Seat> what) {
        for (Seat s : seats.values()) if (!what.test(s)) return false;
        return true;
    }

    // ---------------------------------------------------------------- the way through it
    private void enter() {
        for (Seat s : List.copyOf(seats.values())) {
            ServerPlayer p = player(s);
            if (p == null || !p.isAlive() || ArcArena.in(p) && ExamPlace.copyAt(p.getX(), p.getZ()) < 0) { ExamDirector.drop(this, s, null); continue; }             // gone, dead or in another arena before it began
            ExamDirector.carryIn(p, level, middle(s));
            NusmpEvents.fire(p, "exam.started");
        }
        if (captains.isEmpty()) for (int i = 0; i < ExamRules.CAPTAINS.size(); i++) {
            double[] spot = ExamRules.captain(i);
            ExamRivalEntity c = ExamRivalEntity.captain(level, ExamRules.CAPTAINS.get(i));
            Vec3 at = ExamPlace.at(copy, spot[0], ExamRules.BALCONY - ExamRules.FLOOR, spot[1]);
            float yaw = (float) Math.toDegrees(Math.atan2(spot[0], -spot[1]));
            c.moveTo(at.x, at.y, at.z, yaw, 20f);
            c.setYHeadRot(yaw);
            c.setYBodyRot(yaw);
            level.addFreshEntity(c);
            captains.add(c);
        }
        next();
    }

    /** The card of the next test, or the end. */
    private void next() {
        if (++step >= tests.size()) { judge(); return; }
        for (Seat s : seats.values()) s.ready = s.done = false;
        go(Phase.CARD, ExamRules.CARD_TICKS);
        Test t = test();
        all(p -> p.sendSystemMessage(Component.literal((step + 1) + ". " + t.title + ". ").withStyle(ChatFormatting.GOLD).append(Component.literal(ExamTexts.card(t)).withStyle(ChatFormatting.WHITE))
                .append(button(" [I am ready]", "/multiverse exam ready"))));
    }

    static MutableComponent button(String text, String command) {
        return Component.literal(text).withStyle(st -> st.withColor(ChatFormatting.AQUA).withBold(true).withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, command)));
    }

    private void begin() {
        go(Phase.RUN, 20 * test().seconds);
        for (Seat s : seats.values()) {
            ServerPlayer p = player(s);
            if (p == null) continue;
            ExamDirector.put(p, level, middle(s).add(0, 0, 7), 180f);
            if (test() == Test.DUEL) { duel(s, p); continue; }
            s.mana = TensuraBridge.magicule(p);
            s.task = ExamTask.of(test(), level, copy, middle(s), s.ring, p);
            if (s.task instanceof ExamTask.Growing g) g.dry = s.dry = EmptyRoad.dry(p, !trial);
            s.task.start(p);
        }
    }

    private void duel(Seat s, ServerPlayer p) {
        String forced = ExamDirector.forced(s.id);
        ExamRules.Rival r = forced != null ? ExamRules.rival(forced) : ExamRules.draw(ExamBook.read(p).getString("last"), p.getRandom()::nextInt);
        ExamBook.write(p, t -> t.putString("last", r.id()));
        s.duel = new ExamDuel(level, p, r, ExamConfig.get(ExamConfig.RIVAL_POWER), false, middle(s));
        p.sendSystemMessage(ExamTexts.says(r.name(), r.line()));
    }

    private void run() {
        for (Seat s : seats.values()) {
            if (s.done) continue;
            ServerPlayer p = player(s);
            if (s.duel != null) duelTick(s, p);
            else if (s.task != null) taskTick(s, p);
            else s.done = true;
        }
        if (!everybody(s -> s.done)) return;
        if (phase == Phase.LAST) result(); else next();
    }

    private void taskTick(Seat s, ServerPlayer p) {
        ExamTask t = s.task;
        if (p != null && p.level() == level) {
            t.age++;
            t.tick(p);
        }
        if (t.done || clock <= 0) endTask(s, p);
    }

    /** The points of the test, and out of it with the magicules of before. */
    private void endTask(Seat s, ServerPlayer p) {
        s.percent[test().ordinal()] = s.task.percent();
        s.done = true;
        if (p != null && s.task instanceof ExamTask.Growing g && g.dry) p.sendSystemMessage(Component.literal("Nothing. Not even a sprout. The captains whisper.").withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
        closeTask(s, p);
        if (p != null) p.sendSystemMessage(Component.literal(test().title + ": " + Math.round(test().max * s.percent[test().ordinal()] / 100) + " of " + test().max + " points.").withStyle(ChatFormatting.GREEN));
    }

    static void closeTask(Seat s, ServerPlayer p) {
        if (s.task == null) return;
        s.task.close(p);
        s.task = null;
        if (p == null) return;
        double lost = s.mana - TensuraBridge.magicule(p);
        if (lost > 0) TensuraBridge.refundMagicule(p, lost);
    }

    /** What the player's screen shows: sent only when it changes (the seconds do), at most four times a second. */
    private void tell(Seat s, ServerPlayer p) {
        Test t = test();
        int left = phase == Phase.CARD || phase == Phase.RUN ? Math.max(0, (clock + 19) / 20) : 0, a = 0, b = 0, c = 0;
        if (s.duel != null) {
            left = s.duel.secondsLeft();
            a = Math.round(100 * s.duel.rival.getHealth() / s.duel.rival.getMaxHealth());
            b = s.duel.countdown();
            c = s.duel.last ? ExamRules.RIVALS.size() : ExamRules.RIVALS.indexOf(s.duel.who);
        } else if (s.task != null) { a = s.task.a; b = s.task.b; c = s.task.c; }
        else if (phase == Phase.CARD) a = s.ready ? 1 : 0;
        int shown = t == null || phase == Phase.RUN && s.done ? 9 : t.ordinal();
        String now = phase + "|" + shown + "|" + left + "|" + a + "|" + (s.task instanceof ExamTask.Marks ? 0 : b) + "|" + c;
        if (now.equals(s.told)) return;
        s.told = now;
        ExamNet.send(p, new ExamNet.State(List.of(phase.ordinal(), shown, left, copy, s.ring, a, b, c)));
    }

    private void duelTick(Seat s, ServerPlayer p) {
        ExamDuel d = s.duel;
        d.tick(p);
        if (d.won == null) return;
        s.done = true;
        s.duel = null;
        if (d.last) {
            if (d.won) { s.last = true; s.hands |= 1 << ExamRules.BLACK_BULL; }
            if (p != null) p.sendSystemMessage(d.won ? ExamTexts.says("Yami Sukehiro", "Ha! Still standing. Good. You are one of mine.") : ExamTexts.says("Yami Sukehiro", "Not today. Come back when you can stand."));
            return;
        }
        s.percent[Test.DUEL.ordinal()] = ExamRules.duelPercent(d.won, d.rivalLeft);
        if (p != null) p.sendSystemMessage(Component.literal(d.won ? "You won against " + d.who.name() + "." : d.who.name() + " won. You took " + Math.round(100 * (1 - d.rivalLeft)) + " % of their health.")
                .withStyle(d.won ? ChatFormatting.GREEN : ChatFormatting.GRAY));
    }

    // ---------------------------------------------------------------- the captains
    private void judge() {
        if (trial && tests.size() == 1) {                                             // an admin looks at one test: the points, and home
            for (Seat s : seats.values()) { ServerPlayer p = player(s); if (p != null) p.sendSystemMessage(Component.literal(tests.get(0).title + ": " + Math.round(s.percent[tests.get(0).ordinal()]) + " percent.").withStyle(ChatFormatting.GOLD)); }
            go(Phase.RESULT, 60);
            return;
        }
        boolean question = false;
        for (Seat s : seats.values()) {
            s.hands = ExamRules.hands(s.percent, s.dry);
            s.done = true;
            ServerPlayer p = player(s);
            if (s.hands != 0 || p == null) continue;
            question = true;
            s.done = false;
            ExamDirector.put(p, level, middle(s).add(0, 0, 7), 180f);
            s.duel = new ExamDuel(level, p, ExamRules.YAMI, ExamRules.LAST_POWER * ExamConfig.get(ExamConfig.RIVAL_POWER), true, middle(s));
            p.sendSystemMessage(Component.literal("Nobody raises a hand. The last question: stay on your feet for a minute.").withStyle(ChatFormatting.GOLD));
            p.sendSystemMessage(ExamTexts.says(ExamRules.YAMI.name(), ExamRules.YAMI.line()));
        }
        if (question) go(Phase.LAST, 0); else result();
    }

    private void result() {
        go(Phase.RESULT, ExamRules.RESULT_TICKS);
        grade();
    }

    /** Everybody hears the captains once, also who comes back late. */
    private void grade() {
        if (trial && tests.size() == 1) return;
        for (Seat s : List.copyOf(seats.values())) { ServerPlayer p = player(s); if (p != null && !s.graded) { s.graded = true; ExamDirector.graded(p, s); } }
    }

    /** An admin does not want to wait: the join time, a card, or the running test (with the points so far) ends now. */
    void skip() {
        if (phase == Phase.RUN || phase == Phase.LAST) for (Seat s : seats.values()) if (s.duel != null) s.duel.end(player(s), s.duel.last || s.duel.rival.getHealth() <= 1.01f);
        clock = 0;
    }

    /** Takes everything of this exam out of the place. */
    void clear() {
        for (Seat s : seats.values()) {
            if (s.duel != null) { s.duel.close(player(s)); s.duel = null; }
            closeTask(s, player(s));
        }
        captains.forEach(ExamRivalEntity::discard);
        captains.clear();
    }

    int entities() { return captains.size() + (int) seats.values().stream().filter(s -> s.duel != null || s.task != null).count(); }
}
