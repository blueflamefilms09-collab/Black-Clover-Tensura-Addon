package com.newuniverse.nusmp.skill.rules;

import java.util.EnumMap;
import java.util.Map;

/**
 * Why: the 43 followers that came with the new models (pack files 2, 4 and 9) each have a special and an awakened move. Instead of 86 one-off classes, each move is a short list of steps taken from a small
 * set of effects (a hit on a target, a cone, a burst, a line, a dash; heal, shield, resistance, strength, speed, regeneration or cleansing for the team; pin, slow, blind, poison, freeze, burn or armour melt
 * on foes; young, grow, swap, revive, tether, reflect, dome and so on). The table is pure data so it is unit-tested for bounds; the server runs it ({@code SummonerMoveRunner}). The twelve first creatures keep
 * their own dedicated moves ({@link SummonerSpecials}). Numbers are the pack's ("Mod: special" and "Mod: awakened" of file 2); where the mod has no system for a detail (critical chance, element, map
 * structures) the closest working effect is used and said so in docs/owner/handoff/summoner.md. Append-only.
 * Cost (rule 11): every step touches at most {@link #MAX_FOES} foes or {@link #MAX_ALLIES} allies, a move waits at least 100 ticks, durations stop at {@link #MAX_TICKS}.
 */
public final class SummonerMoves {
    private SummonerMoves() {}

    public static final int MAX_FOES = 8, MAX_ALLIES = 24, MAX_TICKS = 12000, MAX_HITS = 12;
    public static final double MAX_RANGE = 96.0;

    /** Where a step acts. */
    public enum Area { TARGET, SELF_RADIUS, TARGET_RADIUS, CONE, LINE, TEAM, OWNER, SELF }

    /** What a step does besides damage. HEAL..REGEN, CLEANSE, INVULN, SKYLIGHT act on allies; the rest on foes. */
    public enum Eff { NONE, SLOW, BLIND, WEAKEN, POISON, WITHER, FREEZE, BURN, PIN, GLOW, MELT, PUSH, SUN, SHIELD_BREAK, HEAL, SHIELD, RESIST, SPEED, STRENGTH, REGEN, CLEANSE, INVULN, INVIS, HEALTH, MAGICULE, PIERCE }

    /** Special things that are not an area effect. */
    public enum Op { NONE, DASH, YOUNG, BIG, SWAP, REVIVE, REFLECT, DOME, RING, HOLE, TETHER, FOOD, FEAST, REPAIR, FEATHERS, APPRAISE, TRACK, GUARD_REVIVE, SKY, FUSION, ANCHOR, STING, STORE_BEAM, EXECUTE, REPEAT, PAWNS, DIG }

    /**
     * One step. {@code mult}: multiple of the follower's hit (0 = no damage; for HEAL and SHIELD the share of max health), {@code range}: blocks, {@code ticks}: how long an effect lasts,
     * {@code amp}: effect level, {@code foes}: how many are touched at most, {@code hits}: blows on each.
     */
    public record Step(Op op, Area area, double mult, double range, Eff eff, int amp, int ticks, int foes, int hits) { }

    public record Pair(Step[] special, int cooldown, Step[] awakened) { }

    // ---- small builders, so the table reads like the pack
    private static Step hit(double mult, int hits) { return new Step(Op.NONE, Area.TARGET, mult, 6.0, Eff.NONE, 0, 0, 1, hits); }
    private static Step hitFx(double mult, Eff e, int amp, int ticks) { return new Step(Op.NONE, Area.TARGET, mult, 6.0, e, amp, ticks, 1, 1); }
    private static Step cone(double range, double mult, Eff e, int amp, int ticks) { return new Step(Op.NONE, Area.CONE, mult, range, e, amp, ticks, MAX_FOES, 1); }
    private static Step burst(double range, double mult, int hits, Eff e, int amp, int ticks) { return new Step(Op.NONE, Area.SELF_RADIUS, mult, range, e, amp, ticks, MAX_FOES, hits); }
    private static Step around(double range, double mult, int hits, Eff e, int amp, int ticks, int foes) { return new Step(Op.NONE, Area.TARGET_RADIUS, mult, range, e, amp, ticks, foes, hits); }
    private static Step line(double range, double mult, int hits, Eff e, int amp, int ticks) { return new Step(Op.NONE, Area.LINE, mult, range, e, amp, ticks, 5, hits); }
    private static Step team(double range, Eff e, double share, int amp, int ticks) { return new Step(Op.NONE, Area.TEAM, share, range, e, amp, ticks, MAX_ALLIES, 1); }
    private static Step self(Eff e, double share, int amp, int ticks) { return new Step(Op.NONE, Area.SELF, share, 0, e, amp, ticks, 1, 1); }
    private static Step owner(Eff e, double share, int amp, int ticks) { return new Step(Op.NONE, Area.OWNER, share, 0, e, amp, ticks, 1, 1); }
    private static Step op(Op o, double mult, double range, int amp, int ticks, int n) { return new Step(o, Area.SELF, mult, range, Eff.NONE, amp, ticks, n, 1); }
    private static Step[] s(Step... x) { return x; }
    private static Pair p(Step[] sp, int wait, Step[] aw) { return new Pair(sp, wait, aw); }

    private static final Map<SummonSpecies, Pair> TABLE = new EnumMap<>(SummonSpecies.class);

    static {
        TABLE.put(SummonSpecies.AGEHA, p(s(burst(6, 0, 1, Eff.SLOW, 2, 80), burst(6, 0, 1, Eff.BLIND, 0, 80)), 160, s(burst(16, 0, 1, Eff.PIN, 0, 160))));
        TABLE.put(SummonSpecies.ALIPON, p(s(hitFx(0, Eff.MELT, 0, 160)), 160, s(op(Op.YOUNG, 0.5, 0, 4, 1200, 4))));
        TABLE.put(SummonSpecies.ASHKAR, p(s(hitFx(5.0, Eff.SHIELD_BREAK, 0, 0)), 200, s(op(Op.RING, 0, 12, 0, 300, 0))));
        TABLE.put(SummonSpecies.ASTREL, p(s(around(8, 2.0, 6, Eff.NONE, 0, 0, MAX_FOES)), 240, s(op(Op.SKY, 0, 0, 0, 400, 0))));
        TABLE.put(SummonSpecies.CINDER_SERAPH, p(s(burst(10, 5.0, 1, Eff.NONE, 0, 0)), 240, s(op(Op.BIG, 1.6, 0, 1, 600, 0))));
        TABLE.put(SummonSpecies.CINDERJAW, p(s(cone(12, 3.0, Eff.MELT, 0, 160)), 200, s(op(Op.REPAIR, 0.20, 0, 0, 1200, 0), team(24, Eff.STRENGTH, 0, 0, 1200))));
        TABLE.put(SummonSpecies.FENRATH, p(s(op(Op.DASH, 0, 16, 0, 0, 0), line(16, 2.0, 3, Eff.NONE, 0, 0)), 160, s(op(Op.EXECUTE, 5.0, 8, 0, 0, 3))));
        TABLE.put(SummonSpecies.FINNY, p(s(team(24, Eff.STRENGTH, 0, 0, 1200)), 600, s(op(Op.REFLECT, 1.0, 0, 0, 600, 0))));
        TABLE.put(SummonSpecies.FOLIO, p(s(op(Op.REVIVE, 0, 0, 0, 0, 1)), 1200, s(op(Op.REVIVE, 0, 0, 0, 0, 5))));
        TABLE.put(SummonSpecies.GENROCHI, p(s(op(Op.DOME, 0, 8, 0, 160, 0), burst(8, 1.0, 8, Eff.NONE, 0, 0)), 300, s(op(Op.DOME, 0, 12, 0, 200, 0), line(24, 4.0, 1, Eff.NONE, 0, 0))));
        TABLE.put(SummonSpecies.GILDMANTLE, p(s(team(24, Eff.SHIELD, 0.20, 0, 0)), 300, s(op(Op.BIG, 1.8, 0, 0, 1200, 0))));
        TABLE.put(SummonSpecies.GRIFF, p(s(), 100000, s(team(0, Eff.SPEED, 0, 1, 600), burst(5, 3.0, 1, Eff.NONE, 0, 0))));   // its special is being ridden (SummonBeast)
        TABLE.put(SummonSpecies.GURAHAN, p(s(hit(2.5, 1), burst(6, 3.0, 1, Eff.BURN, 0, 120), owner(Eff.STRENGTH, 0, 0, 400)), 200, s(op(Op.FUSION, 0.5, 0, 0, 1200, 0))));
        TABLE.put(SummonSpecies.HAWK, p(s(burst(48, 0, 1, Eff.GLOW, 0, 200)), 400, s(burst(96, 0, 1, Eff.GLOW, 0, 600))));
        TABLE.put(SummonSpecies.IGNIVAEL, p(s(cone(12, 3.0, Eff.BURN, 0, 120), cone(12, 3.0, Eff.FREEZE, 0, 40)), 200, s(around(10, 10.0, 1, Eff.BURN, 0, 120, MAX_FOES), around(10, 0, 1, Eff.FREEZE, 0, 60, MAX_FOES))));
        TABLE.put(SummonSpecies.KABUKO, p(s(op(Op.FOOD, 0, 0, 0, 0, 0)), 1200, s(op(Op.FEAST, 0, 0, 0, 0, 16))));
        TABLE.put(SummonSpecies.KIRIHA, p(s(burst(8, 0, 1, Eff.SLOW, 3, 160), team(8, Eff.SPEED, 0, 0, 160)), 240, s(op(Op.TETHER, 0.5, 16, 0, 160, 6))));
        TABLE.put(SummonSpecies.LILIEN, p(s(hitFx(4.0, Eff.PIN, 0, 60)), 200, s(op(Op.HOLE, 0, 14, 0, 80, 0))));
        TABLE.put(SummonSpecies.LUVANKA, p(s(hit(0.6, 8), hit(4.0, 1), self(Eff.RESIST, 0, 4, 40), cone(12, 3.0, Eff.PUSH, 0, 0)), 240, s(op(Op.BIG, 1.6, 0, 2, 1200, 0))));
        TABLE.put(SummonSpecies.MACRIS, p(s(team(24, Eff.SHIELD, 0.25, 0, 0), burst(16, 0, 1, Eff.WEAKEN, 1, 200), cone(14, 5.0, Eff.FREEZE, 0, 40)), 300, s(team(24, Eff.STRENGTH, 0, 1, 1200), team(24, Eff.REGEN, 0, 0, 1200), op(Op.SKY, 0, 0, 0, 1200, 0))));
        TABLE.put(SummonSpecies.MAGRA, p(s(hit(3.0, 1), cone(12, 4.0, Eff.BURN, 0, 120), cone(12, 3.0, Eff.FREEZE, 0, 40), hitFx(5.0, Eff.MELT, 0, 160), team(24, Eff.RESIST, 0, 0, 200)), 240, s(op(Op.BIG, 1.5, 0, 0, 1200, 0), op(Op.REPEAT, 0, 0, 0, 0, 0))));
        TABLE.put(SummonSpecies.MAPO, p(s(owner(Eff.CLEANSE, 0, 0, 0)), 300, s(team(24, Eff.CLEANSE, 0, 0, 200))));
        TABLE.put(SummonSpecies.MERUS_S, p(s(around(3, 5.0, 1, Eff.NONE, 0, 0, MAX_FOES), team(24, Eff.REGEN, 0, 1, 200)), 240, s(op(Op.REVIVE, 0, 0, 0, 0, 99), team(24, Eff.HEAL, 1.0, 0, 0))));
        TABLE.put(SummonSpecies.MIRACANEL, p(s(op(Op.REFLECT, 0.5, 0, 8, 600, 0)), 300, s(op(Op.STORE_BEAM, 0, 24, 0, 0, 0))));
        TABLE.put(SummonSpecies.NETTLE, p(s(op(Op.FOOD, 0, 0, 1, 0, 0)), 600, s(team(24, Eff.STRENGTH, 0, 0, 6000), team(24, Eff.HEALTH, 0, 1, 6000))));
        TABLE.put(SummonSpecies.ONUBA, p(s(op(Op.DASH, 0, 20, 0, 0, 0), owner(Eff.STRENGTH, 0, 0, 600)), 600, s(owner(Eff.STRENGTH, 0, 1, 600), owner(Eff.RESIST, 0, 1, 600))));
        TABLE.put(SummonSpecies.OROCHI, p(s(hitFx(3.0, Eff.POISON, 2, 120), self(Eff.REGEN, 0, 0, 200)), 160, s(burst(24, 4.0, 1, Eff.NONE, 0, 0))));
        TABLE.put(SummonSpecies.PECTAN, p(s(team(24, Eff.RESIST, 0, 1, 400), team(24, Eff.REGEN, 0, 2, 120), op(Op.REVIVE, 0, 0, 0, 0, 1), op(Op.BIG, 1.5, 0, 3, 600, 0)), 300, s(team(24, Eff.INVULN, 0, 0, 100))));
        TABLE.put(SummonSpecies.QUATRO, p(s(op(Op.APPRAISE, 0, 48, 0, 0, 0), op(Op.TRACK, 0, 48, 0, 6000, 0), op(Op.FEATHERS, 0, 0, 0, 1200, 0)), 600, s(op(Op.GUARD_REVIVE, 0.5, 0, 1, 12000, 0))));
        TABLE.put(SummonSpecies.RION, p(s(op(Op.BIG, 1.5, 0, 0, 600, 0), hit(8.0, 1), team(24, Eff.RESIST, 0, 4, 200)), 240, s(op(Op.REVIVE, 0, 0, 0, 0, 99), op(Op.REFLECT, 1.0, 0, 0, 200, 0))));
        TABLE.put(SummonSpecies.ROOK, p(s(op(Op.SWAP, 0, 0, 0, 0, 0)), 100, s(op(Op.PAWNS, 0.4, 0, 8, 600, 8))));
        TABLE.put(SummonSpecies.SKARN, p(s(op(Op.DOME, 0, 5, 0, 200, 0)), 300, s(op(Op.ANCHOR, 0.5, 0, 0, 160, 0))));
        TABLE.put(SummonSpecies.SOLENNE, p(s(op(Op.DASH, 0, 12, 0, 0, 0), line(12, 4.0, 1, Eff.NONE, 0, 0), team(4, Eff.HEAL, 0.10, 0, 0)), 200, s(team(24, Eff.STRENGTH, 0, 0, 400), burst(24, 0, 1, Eff.SUN, 0, 0))));
        TABLE.put(SummonSpecies.SOLWING, p(s(op(Op.DASH, 0, 16, 0, 0, 0), line(16, 3.0, 1, Eff.BURN, 0, 120)), 200, s(op(Op.GUARD_REVIVE, 0.6, 0, 2, 12000, 0))));
        TABLE.put(SummonSpecies.SPIDEY, p(s(hitFx(0, Eff.PIN, 0, 60)), 160, s(burst(16, 0.5, 5, Eff.PIN, 0, 100))));
        TABLE.put(SummonSpecies.TACOS, p(s(burst(10, 0, 1, Eff.BLIND, 0, 160)), 240, s(team(24, Eff.INVIS, 0, 0, 300))));
        TABLE.put(SummonSpecies.TIDEBELL, p(s(team(12, Eff.HEAL, 0.08, 0, 0)), 200, s(team(24, Eff.CLEANSE, 0, 0, 0), team(24, Eff.RESIST, 0, 4, 100))));
        TABLE.put(SummonSpecies.TWINFANG, p(s(around(6, 2.5, 1, Eff.NONE, 0, 0, 2)), 160, s(op(Op.YOUNG, 0.8, 0, 1, 900, 1))));
        TABLE.put(SummonSpecies.UWABAMI, p(s(hitFx(0.8, Eff.PIN, 0, 60), hit(0.8, 3)), 200, s(hitFx(1.0, Eff.PIN, 0, 160), hit(1.0, 8))));
        TABLE.put(SummonSpecies.VAELITH, p(s(cone(12, 4.0, Eff.FREEZE, 0, 40)), 200, s(burst(16, 0, 1, Eff.SLOW, 4, 240))));
        TABLE.put(SummonSpecies.VESPERGRIFF, p(s(hit(4.0, 1), op(Op.STING, 0, 0, 0, 400, 0)), 240, s(op(Op.YOUNG, 0.5, 0, 6, 900, 6))));
        TABLE.put(SummonSpecies.VEYRA, p(s(new Step(Op.NONE, Area.TARGET, 4.0, 40.0, Eff.NONE, 0, 0, 1, 1)), 140, s(burst(48, 3.0, 1, Eff.NONE, 0, 0))));
        TABLE.put(SummonSpecies.ZEPHYRINE, p(s(burst(10, 0.5, 10, Eff.PUSH, 0, 0)), 200, s(op(Op.DOME, 0, 16, 0, 200, 0))));

        // the 48 creatures of the turnaround sheets: the pack's "Mod: special / awakened" of file 2 as steps (where the pack has no row, the design choice of docs/owner/creature_reference.md)
        TABLE.put(SummonSpecies.DENKA, p(s(op(Op.DASH, 0, 8, 0, 0, 0), hitFx(0.5, Eff.PIN, 0, 60)), 160, s(op(Op.YOUNG, 0.5, 0, 4, 200, 5))));
        TABLE.put(SummonSpecies.HOPPER, p(s(burst(10, 0.3, 1, Eff.SLOW, 1, 80)), 200, s(burst(20, 0.3, 1, Eff.SLOW, 2, 160))));
        TABLE.put(SummonSpecies.SUCKER, p(s(hit(1.0, 1), self(Eff.HEAL, 0.08, 0, 0)), 160, s(hit(1.0, 1), self(Eff.HEAL, 0.08, 0, 0), owner(Eff.HEAL, 0.05, 0, 0))));
        TABLE.put(SummonSpecies.PION, p(s(hitFx(1.5, Eff.PIN, 0, 40)), 200, s(op(Op.EXECUTE, 6.0, 8, 0, 0, 1))));
        TABLE.put(SummonSpecies.MOUSEY, p(s(self(Eff.SPEED, 0, 1, 100)), 160, s(op(Op.YOUNG, 0.5, 0, 1, 600, 1))));
        TABLE.put(SummonSpecies.MOLEY, p(s(op(Op.DIG, 0, 6, 0, 0, 1)), 100, s(around(3, 0.5, 1, Eff.PIN, 0, 60, MAX_FOES))));
        TABLE.put(SummonSpecies.POCHI, p(s(hit(2.0, 1)), 160, s(op(Op.TRACK, 0, 24, 0, 1200, 0))));
        TABLE.put(SummonSpecies.TAMA, p(s(hit(0.8, 3)), 160, s(self(Eff.INVIS, 0, 0, 120), hit(4.0, 1))));
        TABLE.put(SummonSpecies.TEDDY, p(s(hitFx(2.5, Eff.PIERCE, 0, 0)), 200, s(hitFx(1.0, Eff.PIN, 0, 60), hit(1.0, 3))));
        TABLE.put(SummonSpecies.BACON, p(s(op(Op.DASH, 0, 12, 0, 0, 0), line(12, 2.0, 1, Eff.PUSH, 0, 0)), 200, s(op(Op.DASH, 0, 12, 0, 0, 0), line(12, 2.0, 1, Eff.PUSH, 0, 0), line(12, 2.0, 1, Eff.PUSH, 0, 0))));
        TABLE.put(SummonSpecies.KOKKO, p(s(team(64, Eff.CLEANSE, 0, 0, 0)), 300, s(team(24, Eff.HEALTH, 0.10, 0, 1200), team(24, Eff.STRENGTH, 0, 0, 1200))));
        TABLE.put(SummonSpecies.CHAPPY, p(s(burst(10, 0, 1, Eff.PUSH, 0, 0)), 200, s(op(Op.YOUNG, 0, 0, 3, 300, 3))));
        TABLE.put(SummonSpecies.POPPO, p(s(owner(Eff.CLEANSE, 0, 0, 0)), 300, s(team(48, Eff.SPEED, 0, 0, 600))));
        TABLE.put(SummonSpecies.HORO, p(s(op(Op.TRACK, 0, 64, 0, 600, 0)), 300, s(op(Op.TRACK, 0, 96, 0, 600, 0))));
        TABLE.put(SummonSpecies.FRAN, p(s(self(Eff.SPEED, 0, 1, 200)), 200, s(op(Op.DASH, 0, 10, 0, 0, 0), line(10, 2.0, 1, Eff.PUSH, 0, 0))));
        TABLE.put(SummonSpecies.KINTON, p(s(team(24, Eff.MAGICULE, 0.05, 0, 0)), 1200, s(team(24, Eff.MAGICULE, 0.30, 0, 0))));
        TABLE.put(SummonSpecies.APPO, p(s(team(24, Eff.MAGICULE, 0.10, 0, 0)), 1200, s(team(24, Eff.MAGICULE, 0.25, 0, 0))));
        TABLE.put(SummonSpecies.MAMETARO, p(s(team(24, Eff.HEAL, 0.15, 0, 0)), 200, s(team(24, Eff.HEAL, 0.25, 0, 0))));
        TABLE.put(SummonSpecies.TATER, p(s(team(24, Eff.MAGICULE, 0.10, 0, 0)), 1200, s(team(24, Eff.MAGICULE, 0.20, 0, 0))));
        TABLE.put(SummonSpecies.PEACHY, p(s(team(24, Eff.HEAL, 0.20, 0, 0)), 1200, s(team(24, Eff.MAGICULE, 0.50, 0, 0))));
        TABLE.put(SummonSpecies.MARUSU, p(s(self(Eff.RESIST, 0, 1, 160)), 200, s(burst(6, 2.0, 1, Eff.PUSH, 0, 0))));
        TABLE.put(SummonSpecies.SANDO, p(s(hitFx(0, Eff.PIN, 0, 40)), 200, s(hitFx(0, Eff.PIN, 0, 200))));
        TABLE.put(SummonSpecies.NEBA, p(s(self(Eff.RESIST, 0, 0, 100)), 300, s(op(Op.YOUNG, 0.5, 0, 1, 1200, 1))));
        TABLE.put(SummonSpecies.WALLY, p(s(self(Eff.RESIST, 0, 1, 120)), 200, s(burst(5, 6.0, 1, Eff.NONE, 0, 0))));
        TABLE.put(SummonSpecies.BRON, p(s(self(Eff.RESIST, 0, 1, 160)), 300, s(self(Eff.INVULN, 0, 0, 300))));
        TABLE.put(SummonSpecies.STEELY, p(s(team(24, Eff.RESIST, 0, 0, 200)), 300, s(team(24, Eff.RESIST, 0, 1, 400))));
        TABLE.put(SummonSpecies.AMAEBI, p(s(op(Op.YOUNG, 0.4, 0, 2, 600, 3)), 200, s(team(24, Eff.REGEN, 0.05, 1, 100))));
        TABLE.put(SummonSpecies.KANIKAMA, p(s(team(24, Eff.RESIST, 0, 0, 200)), 240, s(op(Op.YOUNG, 1.5, 0, 5, 200, 5))));
        TABLE.put(SummonSpecies.KABAYAKI, p(s(burst(8, 0, 1, Eff.SLOW, 1, 160)), 240, s(team(24, Eff.RESIST, 0, 1, 2400))));
        TABLE.put(SummonSpecies.SHRIMP_E, p(s(hit(3.0, 2)), 200, s(hit(4.0, 3))));
        TABLE.put(SummonSpecies.BELLY, p(s(team(24, Eff.SPEED, 0, 0, 600)), 300, s(team(24, Eff.SPEED, 0, 1, 1200))));
        TABLE.put(SummonSpecies.OBAHIKO, p(s(hitFx(1.0, Eff.BURN, 0, 60)), 200, s(op(Op.REVIVE, 0, 0, 0, 0, 1))));
        TABLE.put(SummonSpecies.DEKU_DOLL, p(s(hitFx(1.0, Eff.PIN, 0, 60)), 240, s(self(Eff.RESIST, 0, 1, 200), hit(3.0, 1))));
        TABLE.put(SummonSpecies.JACK, p(s(op(Op.TRACK, 0, 16, 0, 600, 0)), 300, s(team(24, Eff.REGEN, 0, 2, 600))));
        TABLE.put(SummonSpecies.DOGU, p(s(hitFx(0, Eff.PIN, 0, 40)), 240, s(op(Op.GUARD_REVIVE, 1.0, 0, 1, 6000, 0))));
        TABLE.put(SummonSpecies.MATSUHIME, p(s(hit(0.2, 12)), 200, s(around(8, 0.5, 6, Eff.NONE, 0, 0, MAX_FOES))));
        TABLE.put(SummonSpecies.MARIA, p(s(hit(2.0, 1)), 200, s(hit(1.0, 5))));
        TABLE.put(SummonSpecies.DRAGON_H, p(s(hit(1.0, 1)), 160, s(burst(6, 0, 1, Eff.PIN, 0, 20))));
        TABLE.put(SummonSpecies.KANAHEBI, p(s(op(Op.ANCHOR, 0.5, 0, 0, 160, 0)), 240, s(self(Eff.HEAL, 1.0, 0, 0))));
        TABLE.put(SummonSpecies.MELON, p(s(hitFx(0.5, Eff.PIN, 0, 40)), 240, s(team(24, Eff.INVIS, 0, 0, 200))));
        TABLE.put(SummonSpecies.UPA, p(s(burst(5, 0, 1, Eff.POISON, 1, 100)), 200, s(burst(2, 0, 1, Eff.PIN, 0, 40))));
        TABLE.put(SummonSpecies.KODON, p(s(cone(8, 2.0, Eff.SLOW, 2, 120)), 240, s(cone(8, 0, Eff.PIN, 0, 120))));
        TABLE.put(SummonSpecies.RING_D, p(s(hit(1.0, 1), self(Eff.RESIST, 0, 0, 100)), 240, s(team(24, Eff.SPEED, 0, 0, 600))));
        TABLE.put(SummonSpecies.ARMOR_C, p(s(self(Eff.RESIST, 0, 2, 160)), 300, s(team(24, Eff.SHIELD, 0.2, 0, 0))));
        TABLE.put(SummonSpecies.WEAPON_B, p(s(op(Op.DASH, 0, 12, 0, 0, 0), hit(3.0, 1)), 200, s(hit(5.0, 2))));
        TABLE.put(SummonSpecies.GAISEI, p(s(team(24, Eff.SHIELD, 0.15, 0, 0)), 240, s(op(Op.BIG, 1.5, 0, 1, 600, 0))));
        TABLE.put(SummonSpecies.HAORI, p(s(burst(8, 0, 1, Eff.BLIND, 0, 100)), 240, s(team(24, Eff.INVIS, 0, 0, 300))));
        TABLE.put(SummonSpecies.HAGUN, p(s(team(24, Eff.RESIST, 0, 1, 200)), 240, s(op(Op.BIG, 1.5, 0, 1, 600, 0))));
    }

    public static Pair of(SummonSpecies s) { return s == null ? null : TABLE.get(s); }

    /** True when every step is inside the bounds that keep a move cheap. */
    public static boolean bounded(Step st) {
        return st != null && st.mult() >= 0 && st.mult() <= 12.0 && st.range() >= 0 && st.range() <= MAX_RANGE && st.ticks() >= 0 && st.ticks() <= MAX_TICKS
                && st.foes() >= 0 && st.foes() <= Math.max(MAX_ALLIES, 99) && st.hits() >= 1 && st.hits() <= MAX_HITS && st.amp() >= 0 && st.amp() <= 99;
    }

    /** The share of a pin that bosses get: a tenth or at most one second. */
    public static int bossTicks(int ticks) { return Math.min(Math.max(1, ticks / 8), 20); }
}
