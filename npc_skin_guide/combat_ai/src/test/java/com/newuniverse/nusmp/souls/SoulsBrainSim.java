package com.newuniverse.nusmp.souls;

import com.newuniverse.nusmp.souls.SoulsBrain.*;
import com.newuniverse.nusmp.souls.SoulsMove.Tag;
import java.util.*;

/** Runs without Minecraft and without JUnit:  java -cp out com.newuniverse.nusmp.souls.SoulsBrainSim
 *  Rule checks first, then thousands of simulated duels against six kinds of player. Exit code 1 when something is wrong. */
public final class SoulsBrainSim {
    static int bad;
    static void check(boolean ok, String what) { System.out.println((ok ? "ok    " : "FAIL  ") + what); if (!ok) bad++; }

    static final List<SoulsMove> KNIGHT = List.of(
            SoulsMove.melee("slash", 3.6, 10, 10, 14, 6, Tag.PUNISH).then("cross_slash"), SoulsMove.melee("cross_slash", 3.8, 12, 12, 30, 4),
            SoulsMove.melee("sweep", 4.5, 16, 14, 60, 4, Tag.ROLL_CATCH, Tag.AOE), SoulsMove.melee("overhead", 3.8, 20, 18, 80, 4, Tag.GUARD_BREAK),
            new SoulsMove("lunge", 4, 10, 14, 3, 16, 90, 0, 5, 0, true, true, Set.of(Tag.GAP_CLOSE, Tag.PUNISH), List.of("slash")),
            SoulsMove.spell("bolt", 6, 24, 16, 10, 50, 10, 4), SoulsMove.spell("field", 4, 18, 24, 12, 200, 25, 3, Tag.ZONE, Tag.AOE),
            SoulsMove.spell("judgement", 4, 22, 40, 40, 900, 60, 4, Tag.ULTIMATE, Tag.AOE).fromPhase(1), SoulsMove.spell("ward", 0, 48, 10, 8, 300, 15, 3, Tag.DEFENSIVE));

    static View view(long now, double dist, Act act, boolean armed) { return new View(now, true, dist, 0, true, true, act, 1, 1, 100, false, armed, 0, 10, 1, true); }
    static View with(View v, Boolean target, Boolean sight, Boolean stagger, Boolean token, Double mana) {
        return new View(v.now(), target == null ? v.target() : target, v.dist(), v.closing(), sight == null ? v.sight() : sight, v.targetFacesMe(), v.act(), v.targetHp(), v.hp(), mana == null ? v.mana() : mana,
                stagger == null ? v.staggered() : stagger, v.armed(), v.phase(), v.room(), v.foes(), token == null ? v.token() : token);
    }

    enum Bot { EARLY_ROLLER, PATIENT_ROLLER, TURTLE, HEALER, KITER, BRAWLER }
    static final class Result { double dealt, taken; int blows, hits, rolledLate, hitsLate, longest; long gap; int openings; }

    /** A duel on a line. smart = the brain; otherwise "any ready move in range at random", which is what a plain mob does. */
    static Result duel(Bot bot, boolean smart, long seed, int ticks) {
        Random r = new Random(seed * 31 + bot.ordinal()); SoulsBrain b = new SoulsBrain(KNIGHT, SoulsProfile.BOSS, seed); Result out = new Result();
        double dist = 14, hp = 1, mana = 100, old = dist; Act act = Act.NONE; long actEnd = 0, strikeAt = -1, tellAt = -1, dodgeUntil = -1, guardUntil = -1, busy = 0, invuln = -1, botReady = 0, rest = 0; boolean armed = false; long armAt = -1;
        SoulsMove m = null; Map<String, Long> cd = new HashMap<>(); int string = 0;
        for (long t = 0; t < ticks; t++) {
            mana = Math.min(100, mana + .15); hp = Math.min(1, hp + .0004);
            // the player
            if (t >= actEnd) act = Act.NONE;
            if (act == Act.WIND_UP && t == actEnd - 1) { act = Act.STRIKE; actEnd = t + 3; if (dist < 3.6 && t > dodgeUntil && t > guardUntil) out.taken++; }
            boolean danger = strikeAt > t && dist < 9 && m != null;
            if (act == Act.NONE && t >= botReady) switch (bot) {
                case EARLY_ROLLER -> { if (danger && t - tellAt == 6) { act = Act.DODGE; actEnd = t + 10; invuln = t + 8; botReady = t + 16; } else if (dist < 3.4 && t > strikeAt && t < rest + 20 && r.nextInt(12) == 0) { act = Act.WIND_UP; actEnd = t + 6; botReady = t + 20; } }
                case PATIENT_ROLLER -> { if (danger && tellAt + m.windUp() - t == 4) { act = Act.DODGE; actEnd = t + 10; invuln = t + 8; botReady = t + 16; } else if (dist < 3.4 && t > strikeAt && t < rest + 20 && r.nextInt(12) == 0) { act = Act.WIND_UP; actEnd = t + 6; botReady = t + 20; } }
                case TURTLE -> { if (dist < 3.4 && r.nextInt(40) == 0) { act = Act.WIND_UP; actEnd = t + 6; botReady = t + 20; } else { act = Act.GUARD; actEnd = t + 20; } }
                case HEALER -> { if (hp < .7 && r.nextInt(15) == 0) { act = Act.HEAL; actEnd = t + 28; botReady = t + 60; } }
                case KITER -> { if (r.nextInt(50) == 0) { act = Act.CAST; actEnd = t + 12; } }
                case BRAWLER -> { if (dist < 3.4 && r.nextInt(8) == 0) { act = Act.WIND_UP; actEnd = t + 6; botReady = t + 16; } }
            }
            double want = bot == Bot.KITER ? 14 : bot == Bot.HEALER && hp < .7 ? 10 : 2.8; dist += Math.max(-.16, Math.min(.16, want - dist)) * (act == Act.NONE ? 1 : .2);
            // the fighter
            Kind k = Kind.WAIT; double lo = 0, hi = 3; int wind = 0; SoulsMove pick = null;
            if (smart) {
                Order o = b.think(new View(t, true, dist, old - dist, true, true, act, hp, 1, mana, false, armed, 0, 10, 1, true)); k = o.kind(); lo = o.lo(); hi = o.hi(); wind = o.windUp(); pick = o.move();
                if (k == Kind.DRAW) armAt = t + 12; if (armAt == t) armed = true;
                if (k == Kind.DODGE) { dodgeUntil = t + 8; dist += 1.2; } if (k == Kind.GUARD) guardUntil = t + 12;
            } else if (t >= busy) {
                armed = true; List<SoulsMove> l = new ArrayList<>(); for (SoulsMove x : KNIGHT) if (x.minPhase() == 0 && x.attack() && x.mana() <= mana && cd.getOrDefault(x.id(), 0L) <= t && dist >= x.minRange() && dist <= x.maxRange()) l.add(x);
                if (!l.isEmpty()) { pick = l.get(r.nextInt(l.size())); wind = pick.windUp(); k = Kind.MOVE; busy = t + pick.busy(); cd.put(pick.id(), busy + pick.cooldown()); } else k = dist > 3 ? Kind.APPROACH : Kind.STRAFE;
            }
            old = dist;
            if (k == Kind.APPROACH || k == Kind.WAIT && m != null && m.has(Tag.GAP_CLOSE) && strikeAt > t) dist -= m != null && strikeAt > t ? .45 : .24; else if (k == Kind.BACK_OFF) dist += .18; dist = Math.max(1.5, dist);
            if (k == Kind.MOVE) { m = pick; mana -= m.mana(); tellAt = t; strikeAt = m.attack() ? t + wind : -1; if (m.attack()) { out.blows++; string++; out.longest = Math.max(out.longest, string); if (t - rest > 24) { out.openings++; string = 1; } rest = t + wind + m.active() + m.recovery(); } }
            if (strikeAt == t) {
                boolean hit = dist <= m.maxRange() + .6 && t > invuln && !(act == Act.GUARD && !m.has(Tag.GUARD_BREAK)); double dmg = .04 + m.windUp() * .002;
                if (hit) { out.hits++; out.dealt += dmg; hp -= dmg; if (hp <= 0) hp = 1; if (smart) b.landed(t); }
                if (t > ticks / 2) { out.rolledLate++; if (hit) out.hitsLate++; }
            }
        }
        return out;
    }

    public static void main(String[] a) {
        SoulsBrain b = new SoulsBrain(KNIGHT, SoulsProfile.BOSS, 1); Kind first = null; boolean armedBlow = true; int drawn = -1;
        for (int t = 0; t < 400; t++) { Order o = b.think(view(t, 3, Act.NONE, drawn >= 0 && t >= drawn + 12)); if (first == null && (o.kind() == Kind.DRAW || o.kind() == Kind.MOVE)) first = o.kind(); if (o.kind() == Kind.DRAW) drawn = t; if (o.kind() == Kind.MOVE && o.move().needsWeapon() && (drawn < 0 || t < drawn + 24)) armedBlow = false; }
        check(first == Kind.DRAW && armedBlow, "it draws its weapon first and never swings before the draw animation is over");
        int stow = -1; for (int t = 400; t < 700 && stow < 0; t++) if (b.think(with(view(t, 3, Act.NONE, true), false, null, null, null, null)).kind() == Kind.STOW) stow = t - 400;
        check(stow > 90 && stow < 130, "it puts the weapon away about five seconds after the fight (" + stow + " ticks)");

        boolean sight = true, token = true, mana = true, stag = true, tell = true, cool = true; Map<String, Long> ready = new HashMap<>(); int moves = 0;
        for (int s = 0; s < 60; s++) { SoulsBrain x = new SoulsBrain(KNIGHT, SoulsProfile.LEGEND, s); Random r = new Random(s); ready.clear();
            for (int t = 0; t < 2000; t++) {
                boolean se = r.nextInt(4) > 0, to = r.nextInt(4) > 0, st = r.nextInt(50) == 0; double ma = r.nextInt(80);
                Order o = x.think(with(view(t, 1 + r.nextInt(16), Act.values()[r.nextInt(Act.values().length)], true), null, se, st, to, ma)); if (o.kind() != Kind.MOVE) continue;
                SoulsMove m = o.move(); moves++; sight &= se || !m.needsSight() || !m.attack(); token &= to || !m.attack(); mana &= m.mana() <= ma; stag &= !st; tell &= o.windUp() >= m.windUp() && o.windUp() <= m.windUp() + 12; cool &= ready.getOrDefault(m.id(), 0L) <= t; ready.put(m.id(), t + (long) m.cooldown());
            } }
        check(moves > 1500, moves + " moves in the rule test"); check(sight, "never attacks what it cannot see"); check(token, "never attacks without a group token"); check(mana, "never casts without the mana"); check(stag, "never acts while staggered"); check(tell, "a tell is never shorter than the move's own, at most 12 ticks longer"); check(cool, "cooldowns hold");

        int early = 0, n = 0; for (int s = 0; s < 400; s++) { SoulsBrain x = new SoulsBrain(KNIGHT, SoulsProfile.LEGEND, s); for (int t = 0; t < 60; t++) x.think(with(view(t, 3, Act.NONE, true), null, null, null, false, null)); for (int t = 60; t < 75; t++) { Kind k = x.think(with(view(t, 3, Act.WIND_UP, true), null, null, null, false, null)).kind(); if (k == Kind.DODGE || k == Kind.GUARD) { n++; if (t - 60 < SoulsProfile.LEGEND.reaction()) early++; break; } } }
        check(early == 0 && n > 120 && n < 320, "it answers an attack only after its reaction time, and not always (" + n + " of 400)");

        int punish = 0, normal = 0; for (int s = 0; s < 500; s++) for (int h = 0; h < 2; h++) { SoulsBrain x = new SoulsBrain(KNIGHT, SoulsProfile.BOSS, s); for (int t = 0; t < 9; t++) x.think(with(view(t, 3, h == 0 ? Act.HEAL : Act.NONE, true), null, null, null, false, null)); Order o = x.think(view(9, 3, h == 0 ? Act.HEAL : Act.NONE, true)); if (o.kind() == Kind.MOVE && o.move().id().equals("slash")) { if (h == 0) punish++; else normal++; } }
        check(punish > normal * 1.4, "it answers a drink with its fastest blow (slash " + punish + " against " + normal + " of 500)");

        AttackTokens tk = new AttackTokens(); int got = 0; for (int i = 0; i < 6; i++) if (tk.take(99, i, false, 0, 40)) got++; check(got == 2 && tk.take(99, 7, true, 0, 40) && !tk.take(99, 8, true, 1, 40) && tk.take(99, 5, false, 41, 40), "in a group only two strike and one shoots at a time");
        List<Foe> foes = List.of(new Foe(1, 6, 1, 0, false, true), new Foe(2, 5.5, 1, 0, false, false), new Foe(3, 8, .5, .3, true, false)); check(SoulsBrain.pickTarget(foes, 24) == 3 && SoulsBrain.pickTarget(foes.subList(0, 2), 24) == 1, "it stays on its target, and switches for a healer who hurts it");
        var s1 = duel(Bot.BRAWLER, true, 5, 3000); var s2 = duel(Bot.BRAWLER, true, 5, 3000); check(s1.dealt == s2.dealt && s1.blows == s2.blows, "the same seed gives the same fight");

        System.out.printf("%n%-15s %28s %28s%n", "player", "brain: dealt/taken, hit rate", "random: dealt/taken, hit rate"); double better = 0; Map<Bot, double[]> rows = new EnumMap<>(Bot.class);
        for (Bot bot : Bot.values()) { double[] d = new double[10]; for (int s = 0; s < 80; s++) for (int q = 0; q < 2; q++) { Result r = duel(bot, q == 0, s, 2400); d[q * 4] += r.dealt / 80; d[q * 4 + 1] += r.taken / 80; d[q * 4 + 2] += r.hits; d[q * 4 + 3] += r.blows; if (q == 0) { d[8] = Math.max(d[8], r.longest); d[9] += r.openings / 80.0; } }
            rows.put(bot, d); System.out.printf("%-15s %12.2f /%6.1f %6.0f%% %12.2f /%6.1f %6.0f%%   longest string %.0f, openings in 2 min %.0f%n", bot, d[0], d[1], 100 * d[2] / d[3], d[4], d[5], 100 * d[6] / d[7], d[8], d[9]); }
        double[] e = rows.get(Bot.EARLY_ROLLER), p = rows.get(Bot.PATIENT_ROLLER);
        check(1 - e[2] / e[3] < .65 * (1 - e[6] / e[7]), "it learns to catch players who roll too early (misses far less than a random mob)"); check(p[2] / p[3] < .6 * e[2] / e[3] , "a player who waits for the blow is rewarded: the fight stays fair");
        double[] g = rows.get(Bot.TURTLE); check(g[2] / g[3] > 1.4 * g[6] / g[7], "it opens a turtle's guard instead of feeding it"); check(rows.values().stream().allMatch(d -> d[9] >= 12), "every kind of player gets a full opening at least every ten seconds");
        long t0 = System.nanoTime(); SoulsBrain x = new SoulsBrain(KNIGHT, SoulsProfile.BOSS, 3); for (int t = 0; t < 1_000_000; t++) x.think(view(t, 3 + (t / 40) % 8, Act.NONE, true)); double us = (System.nanoTime() - t0) / 1e9; System.out.printf("cost: %.2f microseconds per tick and fighter%n", us); check(us < 10, "cheap enough for a full server");
        System.out.println(bad == 0 ? "ALL OK" : bad + " FAILED"); System.exit(bad == 0 ? 0 : 1);
    }
}
