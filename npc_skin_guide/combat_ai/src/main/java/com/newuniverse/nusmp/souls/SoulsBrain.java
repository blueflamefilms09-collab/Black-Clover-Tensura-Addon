package com.newuniverse.nusmp.souls;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.function.Predicate;

import com.newuniverse.nusmp.souls.SoulsMove.Tag;

/**
 * The fighting mind of a humanoid NPC or boss. Pure Java (no Minecraft), so it is unit tested; the server asks it every tick and carries out the answer.
 * <p>What makes it feel like a Souls fight, and not like a mob with a spell list:
 * it sees with a human delay, it reads what the player does and answers THAT, it learns how this player dodges and holds its blow to catch the roll,
 * it spaces itself for the move it wants next, it strings attacks together and then leaves a real opening, and it never hits without a readable tell.
 */
public final class SoulsBrain {
    /** What somebody can see the target doing. */
    public enum Act { NONE, WIND_UP, STRIKE, CAST, GUARD, DODGE, HEAL, RECOVER }
    public enum Kind { WAIT, DRAW, STOW, APPROACH, STRAFE, BACK_OFF, DODGE, GUARD, MOVE }

    /**
     * One tick of the world. {@code act} is the truth now; the brain itself delays it by the reaction time.
     * @param room  free blocks behind the fighter (0 = its back is to a wall)
     * @param foes  enemies near it
     * @param token whether the group lets this fighter start an attack now
     */
    public record View(long now, boolean target, double dist, double closing, boolean sight, boolean targetFacesMe, Act act, double targetHp,
                       double hp, double mana, boolean staggered, boolean armed, int phase, double room, int foes, boolean token) {}

    /** The order for this tick. {@code lo}/{@code hi}: the wanted distance. {@code side}: -1 left, 1 right. {@code windUp}: the tell of a MOVE, learnt delay included. {@code why} is for the debug screen. */
    public record Order(Kind kind, SoulsMove move, double lo, double hi, int side, int windUp, String why) {}

    private static final int CALM = 100;
    private static final double PATIENCE = .8;
    private final List<SoulsMove> moves;
    private final Random rng;
    private SoulsProfile profile;
    private TargetHabits habits;
    private final Map<String, Long> ready = new HashMap<>();
    private final ArrayDeque<View> seen = new ArrayDeque<>();
    private final ArrayDeque<String> recent = new ArrayDeque<>();

    private long busyUntil, restUntil, calmSince = -1, sideUntil, nextHabit, strikeAt = -1, judgedStart = -1, greedStart = -1, actStart = -1, defendReady, followUntil, weaponBusyUntil;
    private int side = 1, chain, dodgeEarly = -1;
    private double stamina = 1;
    private boolean guarded, traded, greedy, earned, cut;
    private SoulsMove current, wanted;
    private List<String> follow = List.of();
    private Act lastAct = Act.NONE;

    public SoulsBrain(List<SoulsMove> moves, SoulsProfile profile, long seed) {
        this.moves = List.copyOf(moves); this.profile = profile; this.rng = new Random(seed); this.habits = new TargetHabits(profile.learn());
    }

    public void profile(SoulsProfile p) { profile = p; }
    public SoulsProfile profile() { return profile; }
    public TargetHabits habits() { return habits; }
    /** A new target: what was learnt about the old one does not apply. */
    public void newTarget() { habits = new TargetHabits(profile.learn()); seen.clear(); strikeAt = -1; actStart = judgedStart = -1; lastAct = Act.NONE; follow = List.of(); }
    /** The blow connected: a follow-up is wanted at once. */
    public void landed(long now) { if (current != null) { follow = current.followUps(); followUntil = now + current.active() + current.recovery() + 12; } }
    /** The server could not do the move (no mana, skill refused): do not ask again for {@code wait} ticks. */
    public void failed(SoulsMove m, long now, int wait) { busyUntil = now; strikeAt = -1; ready.put(m.id(), now + wait); chain = Math.max(0, chain - 1); }
    /** Staggered, frozen, killed: whatever was going on is over. */
    public void interrupted(long now) { busyUntil = now; strikeAt = -1; follow = List.of(); }
    public boolean busy(long now) { return now < busyUntil; }
    public long readyIn(String id, long now) { return Math.max(0, ready.getOrDefault(id, 0L) - now); }

    /** Call every server tick. */
    public Order think(View v) {
        stamina = Math.min(1, stamina + .008);
        if (!v.target) {
            seen.clear();
            if (calmSince < 0) calmSince = v.now;
            if (v.armed && v.now - calmSince > CALM && v.now >= busyUntil && v.now >= weaponBusyUntil) { weaponBusyUntil = v.now + 24; return order(Kind.STOW, 0, 0, "calm"); }
            return order(Kind.WAIT, 0, 0, "no target");
        }
        calmSince = -1;
        View late = perceive(v);
        watch(v, late);
        if (v.staggered) { interrupted(v.now); return order(Kind.WAIT, 0, 0, "staggered"); }
        if (v.now < weaponBusyUntil) return order(Kind.BACK_OFF, 6, 12, "weapon in motion");
        if (v.now < busyUntil) return order(Kind.WAIT, 0, 0, "move in progress");

        Order d = defend(v, late);
        if (d != null) return d;
        if (!v.armed && moves.stream().anyMatch(SoulsMove::needsWeapon)) {
            if (v.dist < 24) { weaponBusyUntil = v.now + 24; return order(Kind.DRAW, 6, 12, "draw the weapon"); }
        }
        boolean open = late.act == Act.HEAL || late.act == Act.RECOVER;
        if (open && greedStart != actStart) { greedStart = actStart; greedy = rng.nextDouble() < profile.punish() * .5; }   // one decision per drink, not one per tick
        boolean resting = v.now < restUntil;
        if (resting && (!open || !greedy || earned)) return space(v, 4.5, 7.5, "leaves an opening");

        SoulsMove m = choose(v, late, open, x -> usable(x, v));
        if (m == null) return position(v);
        if (resting && m.attack()) { earned = cut = true; chain = Math.max(chain, profile.chain() - 1); }   // one blow for the greedy drink, then the opening continues
        return commit(v, m, open, true);
    }

    /**
     * For a boss that already has its own clock, cooldowns, phases and tells (ZogratisBoss and everything built on it): only choose the move, or null for "not now".
     * @param allowed the boss's own rules (cooldown, power, mana, charges); range is judged here as well
     */
    public SoulsMove pick(View v, Predicate<SoulsMove> allowed) {
        View late = perceive(v);
        watch(v, late);
        boolean open = late.act == Act.HEAL || late.act == Act.RECOVER;
        if (open && greedStart != actStart) { greedStart = actStart; greedy = rng.nextDouble() < profile.punish() * .5; }
        boolean resting = v.now < restUntil;
        if (v.staggered || v.now < busyUntil || resting && (!open || !greedy || earned)) return null;
        SoulsMove m = choose(v, late, open, allowed);
        if (m == null) return null;
        if (resting && m.attack()) { earned = cut = true; chain = Math.max(chain, profile.chain() - 1); }
        commit(v, m, open, false);
        return m;
    }

    /** Every tick for such a boss, also while it casts: otherwise it never sees how the target answers a blow. */
    public void observe(View v) { watch(v, perceive(v)); }

    /** The world as the fighter knows it: what the target does is known only after the reaction time. */
    private View perceive(View v) {
        seen.addLast(v);
        long then = v.now - profile.reaction();
        while (seen.size() > 1) {                                                             // keep the newest view that is old enough
            View first = seen.removeFirst();
            if (seen.getFirst().now > then) { seen.addFirst(first); break; }
        }
        View f = seen.getFirst();
        return f.now <= then ? f : new View(f.now, true, f.dist, 0, f.sight, f.targetFacesMe, Act.NONE, f.targetHp, f.hp, f.mana, f.staggered, f.armed, f.phase, f.room, f.foes, f.token);
    }

    // ---- reading the target ------------------------------------------------------------------------------------------------------------------------------

    private void watch(View v, View late) {
        if (late.act != lastAct) { lastAct = late.act; actStart = v.now; }
        if (v.now >= nextHabit) { nextHabit = v.now + 20; habits.distance(v.dist); }
        if (strikeAt < 0 || current == null) return;
        if (v.act == Act.DODGE && dodgeEarly < 0 && v.now <= strikeAt + 2) dodgeEarly = (int) Math.max(0, strikeAt - v.now);
        if (Math.abs(v.now - strikeAt) <= 2) { guarded |= v.act == Act.GUARD; traded |= v.act == Act.STRIKE; }
        if (v.now > strikeAt + 3) {                                                            // the blow is over: learn from it
            habits.answered(dodgeEarly >= 0 ? TargetHabits.Answer.DODGED : guarded ? TargetHabits.Answer.GUARDED : traded ? TargetHabits.Answer.TRADED : TargetHabits.Answer.NOTHING, Math.max(0, dodgeEarly));
            strikeAt = -1;
        }
    }

    /** At most one decision per attack of the target: a fighter that re-rolls every tick would dodge everything. */
    private Order defend(View v, View late) {
        boolean threat = (late.act == Act.WIND_UP || late.act == Act.STRIKE || late.act == Act.CAST) && late.targetFacesMe && v.dist < (late.act == Act.CAST ? 24 : 5.5);
        if (!threat || judgedStart == actStart || v.now < defendReady) return null;
        judgedStart = actStart;
        if (rng.nextDouble() >= profile.defend() * (.35 + .65 * stamina)) return null;
        defendReady = v.now + 14;
        SoulsMove guard = moves.stream().filter(m -> m.has(Tag.DEFENSIVE) && usable(m, v)).findFirst().orElse(null);
        if (guard != null && (late.act == Act.CAST || v.hp < .4) && rng.nextBoolean()) return commit(v, guard, false, false);
        boolean step = late.act == Act.CAST || !v.armed || rng.nextDouble() < .55;
        stamina = Math.max(0, stamina - (step ? .3 : .22));
        busyUntil = v.now + (step ? 9 : 12);
        if (!earned && v.now < restUntil) { earned = cut = true; restUntil = busyUntil + 6; chain = Math.max(chain, profile.chain() - 2); }   // a good defence earns the turn back, but never twice in a row: the next opening is a full one
        return step ? new Order(Kind.DODGE, null, 0, 0, v.room < 2 ? pickSide() : rng.nextInt(4) == 0 ? 0 : pickSide(), 0, "dodges what it saw") : order(Kind.GUARD, 0, 0, "guards what it saw");
    }

    // ---- choosing a move ---------------------------------------------------------------------------------------------------------------------------------

    private boolean usable(SoulsMove m, View v) {
        if (v.phase < m.minPhase() || m.mana() > v.mana || readyIn(m.id(), v.now) > 0 || m.needsWeapon() && !v.armed) return false;
        if (m.has(Tag.HEAL) && (v.hp > .45 || v.dist < 6)) return false;
        return !(m.attack() && (!v.token || m.needsSight() && !v.sight));
    }

    /** Where the target will stand when the blow lands. */
    private static double predicted(SoulsMove m, View v) { return Math.max(0, v.dist - Math.max(-.35, Math.min(.35, v.closing)) * m.windUp() * .6); }

    double score(SoulsMove m, View v, View late, boolean open) {
        double s = m.weight(), d = predicted(m, v);
        if (m.attack()) {
            if (v.dist > m.maxRange() + .5 || v.dist < m.minRange() - .5) return 0;
            double mid = (m.minRange() + m.maxRange()) / 2, half = Math.max(1, (m.maxRange() - m.minRange()) / 2);
            s *= d > m.maxRange() + 1.5 ? .25 : 1.25 - .5 * Math.min(1, Math.abs(d - mid) / half);
        }
        if (open) s *= m.has(Tag.PUNISH) || m.windUp() <= 14 && m.attack() ? 1 + 3 * profile.punish() : m.has(Tag.GAP_CLOSE) ? 1 + 2 * profile.punish() : .5;
        if (late.act == Act.GUARD) s *= m.has(Tag.GUARD_BREAK) ? 3.5 : m.has(Tag.ZONE) ? 1.2 : .6 - .5 * habits.guardRate();   // somebody who lives behind a shield is waited out, not fed
        s *= 1 + habits.dodgeRate() * (m.has(Tag.ROLL_CATCH) || m.has(Tag.AOE) ? 1.6 : 0) * profile.learn();
        s *= 1 + habits.guardRate() * (m.has(Tag.GUARD_BREAK) ? 2 : 0) * profile.learn();
        if (habits.farRate() > .5) s *= m.has(Tag.GAP_CLOSE) || m.has(Tag.ZONE) ? 1.8 : 1;
        if (v.foes > 1) s *= m.has(Tag.AOE) || m.has(Tag.SUMMON) ? 1 + .5 * Math.min(3, v.foes - 1) : 1;
        if (m.has(Tag.BUFF) || m.has(Tag.SUMMON)) s *= v.dist > 7 && !open ? 1.5 : .35;         // never in the player's face
        if (m.has(Tag.HEAL)) s *= late.act == Act.NONE ? 3 : .3;
        if (m.has(Tag.DEFENSIVE)) s *= v.hp < .35 ? 1.6 : .2;
        if (m.has(Tag.ESCAPE)) s *= v.room < 2.5 || v.hp < .3 ? 2.5 : .7;
        if (m.has(Tag.ULTIMATE)) s *= (v.dist > 5 && !open ? 1.6 : .5) * (v.hp < .6 ? 1.3 : 1);
        if (m.has(Tag.GAP_CLOSE) && v.dist < 4) s *= .3;
        if (v.now < followUntil && follow.contains(m.id())) s *= 5;
        int again = 0;
        for (String r : recent) if (r.equals(m.id())) again++;
        return s * Math.pow(.45, again);
    }

    private SoulsMove choose(View v, View late, boolean open, Predicate<SoulsMove> allowed) {
        record Scored(SoulsMove m, double s) {}
        List<Scored> l = new ArrayList<>();
        for (SoulsMove m : moves) if (allowed.test(m)) { double s = score(m, v, late, open); if (s > 0) l.add(new Scored(m, s)); }
        if (l.isEmpty()) return null;
        l.sort(Comparator.comparingDouble((Scored x) -> -x.s).thenComparing(x -> x.m.id()));
        double best = l.getFirst().s;
        if (best < PATIENCE) return null;                                                      // nothing good: better footwork than a wasted move
        if (rng.nextDouble() < profile.sharp()) l.removeIf(x -> x.s < best * .6);              // a good fighter picks between the good answers only, so it is clever AND not predictable
        double sum = l.stream().mapToDouble(Scored::s).sum(), roll = rng.nextDouble() * sum;
        for (Scored x : l) if ((roll -= x.s) <= 0) return x.m;
        return l.getFirst().m;
    }

    private Order commit(View v, SoulsMove m, boolean open, boolean mayHold) {
        int hold = mayHold && m.attack() && !open && rng.nextDouble() < profile.learn() ? habits.delay() : 0;   // only ever LONGER than the normal tell
        int wind = m.windUp() + hold;
        current = m; wanted = null; dodgeEarly = -1; guarded = traded = false;
        strikeAt = m.attack() ? v.now + wind : -1;
        busyUntil = v.now + wind + m.active() + m.recovery();
        ready.put(m.id(), busyUntil + m.cooldown());
        recent.addLast(m.id());
        while (recent.size() > 3) recent.removeFirst();
        follow = List.of();
        if (m.attack()) chain++;
        if (chain >= profile.chain() || m.has(Tag.ULTIMATE)) { chain = 0; earned = cut; cut = false; restUntil = busyUntil + profile.rest() + rng.nextInt(10); }
        return new Order(Kind.MOVE, m, m.minRange(), m.maxRange(), pickSide(), wind, open ? "punishes an opening" : hold > 0 ? "holds the blow to catch the roll" : "best answer");
    }

    // ---- footwork ----------------------------------------------------------------------------------------------------------------------------------------

    /** Nothing can be done from here: stand where the next good move works. */
    private Order position(View v) {
        if (wanted == null || readyIn(wanted.id(), v.now) > 40 || rng.nextInt(60) == 0) {
            wanted = moves.stream().filter(m -> m.attack() && v.phase >= m.minPhase() && m.mana() <= v.mana && (v.armed || !m.needsWeapon()))
                    .min(Comparator.comparingDouble((SoulsMove m) -> readyIn(m.id(), v.now) - 6.0 * m.weight()).thenComparing(SoulsMove::id)).orElse(null);
        }
        if (!v.token) return space(v, 5.5, 8.5, "waits for its turn");
        if (wanted == null) return space(v, 6, 10, "nothing to use");
        double lo = wanted.minRange(), hi = wanted.maxRange();
        if (readyIn(wanted.id(), v.now) > 12) { lo = Math.max(lo, 4); hi = Math.max(hi, 6.5); }
        return space(v, lo, hi, "spacing for " + wanted.id());
    }

    private Order space(View v, double lo, double hi, String why) {
        if (v.dist > hi || !v.sight) return order(Kind.APPROACH, lo, hi, why);
        if (v.dist < lo && v.room > 1) return order(Kind.BACK_OFF, lo, hi, why);
        return order(Kind.STRAFE, lo, hi, why);
    }

    private int pickSide() { return rng.nextBoolean() ? 1 : -1; }
    private Order order(Kind k, double lo, double hi, String why) {
        if (!seen.isEmpty() && seen.getLast().now >= sideUntil) { sideUntil = seen.getLast().now + 25 + rng.nextInt(40); side = pickSide(); }
        return new Order(k, null, lo, hi, side, 0, why);
    }

    // ---- whom to fight -----------------------------------------------------------------------------------------------------------------------------------

    /** @param healer somebody seen healing others; {@code recentDamage} share of the fighter's health this foe took lately */
    public record Foe(int id, double dist, double hp, double recentDamage, boolean healer, boolean current) {}
    /** The foe worth fighting. Sticky on purpose: changing the target all the time looks stupid and makes every fight easy. */
    public static int pickTarget(List<Foe> foes, double range) {
        return foes.stream().filter(f -> f.dist <= range && f.hp > 0)
                .max(Comparator.comparingDouble((Foe f) -> (1 - f.dist / range) * 2 + (1 - f.hp) + f.recentDamage * 4 + (f.healer ? .8 : 0) + (f.current ? 1.2 : 0)).thenComparing(f -> -f.id)).map(Foe::id).orElse(-1);
    }
}
