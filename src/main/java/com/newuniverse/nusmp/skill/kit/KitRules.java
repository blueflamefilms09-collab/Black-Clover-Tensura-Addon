package com.newuniverse.nusmp.skill.kit;

import com.newuniverse.nusmp.skill.kit.KitSpec.Active;
import com.newuniverse.nusmp.skill.kit.KitSpec.Arch;
import com.newuniverse.nusmp.skill.kit.KitSpec.Eff;
import com.newuniverse.nusmp.skill.kit.KitSpec.Kind;
import com.newuniverse.nusmp.skill.kit.KitSpec.Kit;
import com.newuniverse.nusmp.skill.kit.KitSpec.Passive;
import com.newuniverse.nusmp.skill.kit.KitSpec.Row;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Why: the numbers, the validation and the follower's choice of move for the follower kits, Minecraft-free and unit-tested (docs/gacha/follower_kits.md). Worst case per cast (rule 11): at most
 * {@link #MAX_HITS} damage calls, {@link #MAX_PACKETS} effect packets, {@link #MAX_ALLIES} allies touched, one cast per player at a time; a toggled-on passive set does ONE pass a second
 * ({@link #PASSIVE_PERIOD}) touching at most {@link #SCAN_FOES} foes. A follower casts at most once per {@link #GAP} ticks, each move on its own cooldown x{@link #SLOW}.
 */
public final class KitRules {
    private KitRules() {}

    public static final int MAX_HITS = 8, MAX_PACKETS = 5, MAX_ALLIES = 4, SCAN_FOES = 8, MAX_ACTIVES = 40;
    public static final int PASSIVE_PERIOD = 20, PASSIVE_TICKS = 60, GAP = 40;
    public static final double SLOW = 1.5, SEARCH = 18.0, MAX_RANGE = 24.0, MAX_RADIUS = 12.0;
    /** Magicules a second one passive costs while its toggle is on (x passives x the server's drain setting x cost scale; a mastered caster pays a quarter less). */
    public static final double DRAIN_PER_PASSIVE = 3.0;
    /** An Ultimate's numbers are this much stronger than a Unique's of the same rank. */
    public static final double ULTIMATE_BONUS = 1.35;

    public static double drain(int passives, double drainScale, double costScale, boolean mastered) {
        return DRAIN_PER_PASSIVE * Math.max(0, passives) * Math.max(0, drainScale) * Math.max(0, costScale) * (mastered ? 0.75 : 1.0);
    }

    public static double cost(Active a, double costScale) { return a.cost() * Math.max(0, costScale); }

    public static int cooldownTicks(Active a, boolean mastered) { return mastered ? (int) Math.round(a.cooldown() * 0.8) : a.cooldown(); }

    public static int followerCooldown(Active a) { return (int) Math.round(a.cooldown() * SLOW); }

    public static double range(Active a, boolean mastered) { return Math.min(MAX_RANGE, a.range() * (mastered ? 1.25 : 1.0)); }

    public static double radius(Active a, boolean mastered) { return Math.min(MAX_RADIUS, a.radius() * (mastered ? 1.15 : 1.0)); }

    public static int hits(Active a) { return Math.max(1, Math.min(MAX_HITS, a.hits())); }

    /** The rank multiplier of a row's numbers: the card's rank, x{@link #ULTIMATE_BONUS} for an Ultimate. */
    public static double rankMult(Kit kit, Row row) { return kit.rank().mult * (row.kind() == Kind.ULTIMATE ? ULTIMATE_BONUS : 1.0); }

    /** Damage of a move: the base damage x its factor x the rank multiplier x the server scale x1.5 once mastered; 0 for a move with no damage. */
    public static double damage(Active a, double base, double scale, double rankMult, boolean mastered) {
        if (!(a.dmg() > 0)) return 0.0;
        return Math.max(0, base) * a.dmg() * Math.max(0, scale) * rankMult * (mastered ? 1.5 : 1.0);
    }

    /** Level of a passive's effect: its own, +1 once mastered, at most 3 (level IV). */
    public static int amp(Passive p, boolean mastered) { return Math.min(3, p.amp() + (mastered ? 1 : 0)); }

    /** Share of maximum health a Heal move restores: its own per cent, a little more for a higher rank (x0.75 + a quarter of the rank multiplier, at most x1.5), 5 to 60 per cent. */
    public static double healShare(Active a, double rankMult) { return Math.min(0.6, Math.max(0.05, a.heal() / 100.0 * Math.min(1.5, 0.75 + rankMult * 0.25))); }

    /**
     * How long the caster and its friends keep the effect of a move, in ticks: 30 seconds for an SR follower up to about 130 for the ultimate of a SUR one. Level III and up lasts half as long (it nearly
     * makes invulnerable), what comes along with an attack a third. Never shorter than the row says.
     */
    public static int buffTicks(Active a, double rankMult) {
        if (a.self() == Eff.NONE || a.selfTicks() <= 0) return 0;
        boolean support = a.arch() == Arch.BUFF || a.arch() == Arch.GUARD || a.arch() == Arch.HEAL || a.arch() == Arch.CONTROL;
        double s = 30 + 22.5 * (Math.max(1.0, rankMult) - 1.0);
        if (a.selfAmp() >= 2) s /= 2;
        if (!support) s /= 3;
        return Math.max(a.selfTicks(), (int) Math.round(s / 5) * 100);
    }

    /** Absorption points of a Guard move: one point per 20 magicules of its price, x the rank multiplier, at most 40. */
    public static float absorb(Active a, double rankMult) { return (float) Math.min(40.0, a.cost() / 20.0 * rankMult); }

    // ---------------------------------------------------------------- the follower's choice of move
    /**
     * The index of the active a follower casts now, or -1. {@code cd} holds the ticks left per active, {@code dist} the distance to the target, {@code foesNear} how many foes stand within 5 blocks of it,
     * {@code ownerHp} the owner's health share. Scores by shape: heal or ward a hurt owner, sweep a pack, close a gap, volley at range, strike by default; a ready move that does not suit the moment scores 0.
     */
    public static int pick(List<Active> acts, int[] cd, double dist, int foesNear, float ownerHp, int gapLeft) {
        if (gapLeft > 0) return -1;
        int best = -1;
        double bestScore = 0;
        for (int i = 0; i < acts.size() && i < cd.length; i++) {
            if (cd[i] > 0) continue;
            double s = score(acts.get(i), dist, foesNear, ownerHp);
            if (s > bestScore) { bestScore = s; best = i; }
        }
        return best;
    }

    static double score(Active a, double dist, int foesNear, float ownerHp) {
        double reach = a.range() + a.radius();
        double power = a.dmg() * 5.0 + a.hits();
        return switch (a.arch()) {
            case HEAL -> ownerHp < 0.6f ? 100 + (0.6 - ownerHp) * 100 : 0;
            case GUARD -> ownerHp < 0.5f ? 80 : (foesNear >= 3 && dist < 6 ? 40 : 0);
            case BUFF -> dist <= 14 ? 25 : 0;
            case NOVA -> dist <= a.radius() + 1.5 ? 50 + 10 * foesNear + power : 0;
            case BURST, PULL -> dist <= reach ? 45 + 12 * foesNear + power : 0;
            case CONTROL -> dist <= reach ? (foesNear >= 2 ? 55 : 35) : 0;
            case DASH -> dist > Math.min(8, a.range() - 2) && dist <= a.range() + 2 ? 60 : 0;      // a short dash (under 10 blocks) also closes a short gap
            case VOLLEY -> dist > 4 && dist <= a.range() ? 40 + power : 0;
            case LINE -> dist <= a.range() ? 38 + power : 0;
            case CONE -> dist <= a.range() ? 36 + power : 0;
        };
    }

    // ---------------------------------------------------------------- gifts (trust)
    /** One skill copy a follower gifts at a trust level (1 Acquaintance .. 5 Sworn). */
    public record Gift(int level, String skillId) { }

    /**
     * Close (3): the first extra; Bonded (4): the unique and, for SSR and up, the second extra; Sworn (5): the ultimate. UR and SUR (lane KIT-B, decision G-1 in docs/gacha/kits/README.md): at Sworn also every
     * further extra, the second unique and every ultimate, so each skill is gifted exactly once.
     */
    public static List<Gift> gifts(Kit kit) {
        List<Gift> g = new ArrayList<>();
        List<Row> ex = kit.of(Kind.EXTRA), un = kit.of(Kind.UNIQUE), ul = kit.of(Kind.ULTIMATE);
        if (!ex.isEmpty()) g.add(new Gift(3, ex.get(0).id()));
        if (!un.isEmpty()) g.add(new Gift(4, un.get(0).id()));
        if (ex.size() > 1) g.add(new Gift(4, ex.get(1).id()));
        for (int i = 1; i < un.size(); i++) g.add(new Gift(5, un.get(i).id()));
        for (Row r : ul) g.add(new Gift(5, r.id()));
        for (int i = 2; i < ex.size(); i++) g.add(new Gift(5, ex.get(i).id()));
        return g;
    }

    // ---------------------------------------------------------------- validation (used by the unit tests and the CI self-test)
    /** Every problem of a kit, empty when it is whole. */
    public static List<String> problems(Kit k) {
        List<String> p = new ArrayList<>();
        String c = k.card() + ": ";
        List<Row> uniques = k.of(Kind.UNIQUE), extras = k.of(Kind.EXTRA), ults = k.of(Kind.ULTIMATE);
        if (uniques.size() != k.rank().uniques) p.add(c + "rank " + k.rank() + " needs " + k.rank().uniques + " unique(s), has " + uniques.size());
        if (extras.size() != k.rank().extras) p.add(c + "rank " + k.rank() + " needs " + k.rank().extras + " extras, has " + extras.size());
        if (ults.size() != k.rank().ultimates) p.add(c + "rank " + k.rank() + " needs " + k.rank().ultimates + " ultimate(s), has " + ults.size());
        if (k.allActives().size() > MAX_ACTIVES) p.add(c + "more than " + MAX_ACTIVES + " actives");
        if (k.weapon().isBlank() || k.element().isBlank()) p.add(c + "weapon and element must be named");
        if (k.loved().size() < 3) p.add(c + "needs at least 3 loved items");
        Set<String> ids = new HashSet<>(), names = new HashSet<>();
        for (Row r : k.rows()) {
            if (!ok(r.id())) p.add(c + "bad row id " + r.id());
            if (!ids.add(r.id())) p.add(c + "repeated id " + r.id());
            if (!names.add(r.name())) p.add(c + "repeated name " + r.name());
            if (r.name().isBlank() || r.text().length() < 20) p.add(c + r.id() + " needs a name and a real text");
            switch (r.kind()) {
                case UNIQUE -> { if (r.passives().size() < 4 || r.actives().size() < 4) p.add(c + r.id() + " unique needs >= 4 passives and >= 4 actives"); }
                case ULTIMATE -> { if (r.passives().size() < 2 || r.actives().size() < 3) p.add(c + r.id() + " ultimate needs >= 2 passives and >= 3 actives"); }
                case EXTRA -> { if (r.passives().size() + r.actives().size() != 1) p.add(c + r.id() + " extra must be exactly one active or one passive"); }
            }
            boolean ex = r.kind() == Kind.EXTRA;                                       // an Extra's one move is the skill itself: same id and name as its row
            for (Passive x : r.passives()) {
                if (ex ? !x.id().equals(r.id()) || !x.name().equals(r.name()) : (!ok(x.id()) || !ids.add(x.id()))) p.add(c + "bad or repeated passive id " + x.id());
                if (!ex && !names.add(x.name())) p.add(c + "repeated name " + x.name());
                if (x.amp() < 0 || x.amp() > 3) p.add(c + x.id() + " amp out of range");
                if (x.aura() && (x.radius() < 2 || x.radius() > 16)) p.add(c + x.id() + " aura radius must be 2..16");
                if (x.text().length() < 15) p.add(c + x.id() + " needs a text");
            }
            for (Active a : r.actives()) {
                if (ex ? !a.id().equals(r.id()) || !a.name().equals(r.name()) : (!ok(a.id()) || !ids.add(a.id()))) p.add(c + "bad or repeated active id " + a.id());
                if (!ex && !names.add(a.name())) p.add(c + "repeated name " + a.name());
                if (!(a.cost() > 0)) p.add(c + a.id() + " needs a cost");
                if (a.cooldown() < 20 || a.cooldown() > 6000) p.add(c + a.id() + " cooldown must be 20..6000 ticks");
                boolean reach = a.arch() == Arch.LINE || a.arch() == Arch.CONE || a.arch() == Arch.BURST || a.arch() == Arch.PULL || a.arch() == Arch.DASH || a.arch() == Arch.VOLLEY;
                if ((reach ? a.range() <= 0 : a.range() < 0) || a.range() > MAX_RANGE || a.radius() < 0 || a.radius() > MAX_RADIUS) p.add(c + a.id() + " range/radius out of bounds");
                if (a.hits() < 1 || a.hits() > MAX_HITS) p.add(c + a.id() + " hits must be 1.." + MAX_HITS);
                if (a.dmg() < 0 || a.dmg() > 6) p.add(c + a.id() + " damage factor must be 0..6");
                if (a.effTicks() < 0 || a.effTicks() > 400 || a.selfTicks() < 0 || a.selfTicks() > 600) p.add(c + a.id() + " effect length out of bounds");
                if (a.text().length() < 15) p.add(c + a.id() + " needs a text");
                boolean foeSide = a.arch() != Arch.HEAL && a.arch() != Arch.GUARD && a.arch() != Arch.BUFF;
                if (foeSide && !a.damaging() && a.eff() == Eff.NONE) p.add(c + a.id() + " does nothing to foes");
                if (!foeSide && a.damaging()) p.add(c + a.id() + " a heal/ward/buff must not carry damage");
                if (a.arch() == Arch.BUFF && a.self() == Eff.NONE) p.add(c + a.id() + " a buff needs a self effect");
                if (a.arch() == Arch.HEAL && (a.heal() < 5 || a.heal() > 60)) p.add(c + a.id() + " heal share must be 5..60 per cent");
            }
        }
        return p;
    }

    /**
     * The slope (rise per level block) of a player's line, cone or dash effect: along the look, but never into the floor. {@code rise} and {@code level} lead from the feet to the point looked at.
     */
    public static double aimSlope(double lookY, double lookLevel, double rise, double level, boolean dash) {
        double y = dash ? Math.max(-0.2, Math.min(0.3, lookY)) : lookY;
        double s = Math.max(y / Math.max(1e-3, lookLevel), Math.min(0.0, rise / Math.max(1e-3, level)));
        return Math.max(-1.0, Math.min(1.0, s));
    }

    private static boolean ok(String id) { return id != null && id.matches("[a-z][a-z0-9_]{2,40}"); }
}
