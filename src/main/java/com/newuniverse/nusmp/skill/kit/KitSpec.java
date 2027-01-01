package com.newuniverse.nusmp.skill.kit;

import java.util.ArrayList;
import java.util.List;

/**
 * Why: the data model of the follower kits (docs/gacha/follower_kits.md). Every Gacha follower holds its OWN skills, and every skill of every character is one {@link Row} of data: a name, a text,
 * the passives that sit under the Unique's single Tensura toggle and the actives of its mode wheel. The same pure rows drive the player's copy of the skill (one generic skill class) and the follower's
 * own use of it (passives auto-toggled on, actives cast by itself in fights), so a new character is a new table row, never new engine code. Minecraft-free: only enums, records and strings, so the whole
 * catalog is unit-tested without the game. What a row DOES is {@link Arch} (the shared move shape) plus its numbers; names, effects, passives, move sets and numbers differ per character.
 */
public final class KitSpec {
    private KitSpec() {}

    /**
     * Card rank: the damage multiplier of the character's skills, how many extras, uniques and ultimates it holds (SR 1 extra; SSR 2; SSSR 2 + an ultimate; UR 3 extras + 1 unique + 1 ultimate; SUR 4 extras + 2 uniques +
     * 2 ultimates, spec decision table). Append only: the ordinal is never reused. UR and SUR were added by lane KIT-B.
     */
    public enum Rank {
        SR(1.0, 1, 1, 0), SSR(1.5, 2, 1, 0), SSSR(2.2, 2, 1, 1), UR(3.0, 3, 1, 1), SUR(4.0, 4, 2, 2);
        public final double mult;
        public final int extras, uniques, ultimates;
        /** True when the rank holds at least one ultimate. */
        public final boolean ultimate;
        Rank(double mult, int extras, int uniques, int ultimates) { this.mult = mult; this.extras = extras; this.uniques = uniques; this.ultimates = ultimates; this.ultimate = ultimates > 0; }
    }

    /** The shape of a move; the numbers of the row shape it (range, radius, damage, hits). */
    public enum Arch {
        /** A beam or thrust: foes along a line of {@code range} and width {@code radius}. */
        LINE,
        /** A cone in front of the caster: foes within {@code range}, half angle from {@code radius} (as a width). */
        CONE,
        /** A blast where you look (or at the target): foes within {@code radius} of the point {@code range} away. */
        BURST,
        /** A ring round the caster: foes within {@code radius}. */
        NOVA,
        /** A dash along the look: foes along the path are hit. */
        DASH,
        /** A ward on the caster: absorption and a buff, foes right next to it are pushed off. */
        GUARD,
        /** Heals the caster and allies near it by a share of their maximum health. */
        HEAL,
        /** A blast that drags foes in to its centre. */
        PULL,
        /** One hit on each of up to {@code hits} foes in sight, anywhere in range. */
        VOLLEY,
        /** An effect on the caster (and allies near it, if radius > 0), no damage. */
        BUFF,
        /** An effect on foes round the caster or the aim point, little or no damage. */
        CONTROL
    }

    /** What an effect is: a status (foes get the first half, the caster and allies the second). */
    public enum Eff {
        NONE, SLOW, WEAK, BURN, BLIND, GLOW, LEVITATE, WITHER, FATIGUE, NAUSEA,
        SPEED, STRENGTH, HASTE, RESIST, REGEN, JUMP, FIRE_RES, NIGHT, WATER, SLOW_FALL, ABSORB
    }

    /** The passive kinds: all are cheap periodic effects (one pass a second), refreshed a little longer than the period so they never flicker. */
    public enum PKind {
        REGENERATE, RESISTANCE, SWIFTNESS, MIGHT, QUICKHANDS, LEAPING, NIGHT_SIGHT, GILLS, FIREPROOF, FEATHER, PLATING,
        /** foes within {@code radius} get: */
        AURA_SLOW, AURA_WEAK, AURA_BURN, AURA_GLOW, AURA_BLIND, AURA_WITHER,
        /** allies (the caster and players near it) within {@code radius} regenerate. */
        AURA_ALLY_REGEN
    }

    public enum Kind { UNIQUE, EXTRA, ULTIMATE }

    /** One passive. {@code amp} is the effect level (0 = I); mastery adds one (capped at 3). {@code radius} only matters for auras. */
    public record Passive(String id, String name, String text, PKind kind, int amp, double radius) {
        public boolean aura() { return kind.ordinal() >= PKind.AURA_SLOW.ordinal(); }
    }

    /**
     * One active (a mode of the wheel, or the press of an Extra). {@code dmg} is a factor of the skill's base damage (0 = no damage), {@code hits} the most foes it may touch (capped by
     * {@link KitRules#MAX_HITS}), {@code eff} the status given to foes and {@code self} the status given to the caster (and allies). {@code vfx} is a stock VfxShape name (recoloured to the card).
     */
    public record Active(String id, String name, String text, Arch arch, double cost, int cooldown, double range, double radius, double dmg, int hits,
                         Eff eff, int effTicks, int effAmp, double knock, Eff self, int selfTicks, int selfAmp, String vfx, int heal) {
        public static Active of(String id, String name, String text, Arch arch, double cost, int cooldown) {
            return new Active(id, name, text, arch, cost, cooldown, 10, 4, 0, 6, Eff.NONE, 0, 0, 0, Eff.NONE, 0, 0, "", 0);
        }
        public Active reach(double range, double radius) { return new Active(id, name, text, arch, cost, cooldown, range, radius, dmg, hits, eff, effTicks, effAmp, knock, self, selfTicks, selfAmp, vfx, heal); }
        public Active hurt(double dmg, int hits) { return new Active(id, name, text, arch, cost, cooldown, range, radius, dmg, hits, eff, effTicks, effAmp, knock, self, selfTicks, selfAmp, vfx, heal); }
        public Active foe(Eff eff, int ticks, int amp) { return new Active(id, name, text, arch, cost, cooldown, range, radius, dmg, hits, eff, ticks, amp, knock, self, selfTicks, selfAmp, vfx, heal); }
        public Active shove(double knock) { return new Active(id, name, text, arch, cost, cooldown, range, radius, dmg, hits, eff, effTicks, effAmp, knock, self, selfTicks, selfAmp, vfx, heal); }
        public Active own(Eff self, int ticks, int amp) { return new Active(id, name, text, arch, cost, cooldown, range, radius, dmg, hits, eff, effTicks, effAmp, knock, self, ticks, amp, vfx, heal); }
        public Active shape(String vfx) { return new Active(id, name, text, arch, cost, cooldown, range, radius, dmg, hits, eff, effTicks, effAmp, knock, self, selfTicks, selfAmp, vfx, heal); }
        /** A Heal move's share of maximum health, in per cent (5..60). */
        public Active heal(int percent) { return new Active(id, name, text, arch, cost, cooldown, range, radius, dmg, hits, eff, effTicks, effAmp, knock, self, selfTicks, selfAmp, vfx, percent); }
        /** True when the move hurts. */
        public boolean damaging() { return dmg > 0; }
    }

    /** One skill of a character: a Unique or Ultimate (passives behind one toggle + a wheel of actives) or an Extra (exactly one active or one passive). */
    public record Row(String id, String name, String text, Kind kind, List<Passive> passives, List<Active> actives) {
        public Row { passives = List.copyOf(passives); actives = List.copyOf(actives); }
    }

    /** A character's whole kit. {@code loved} are the item ids it loves as gifts (the trust system). {@code weapon} and {@code element} say what the rows are based on (documentation and tests). */
    public record Kit(String card, Rank rank, int rgb, String weapon, String element, List<Row> rows, List<String> loved) {
        public Kit { rows = List.copyOf(rows); loved = List.copyOf(loved); }

        public List<Row> of(Kind k) { List<Row> l = new ArrayList<>(); for (Row r : rows) if (r.kind() == k) l.add(r); return l; }
        /** The first unique (a SUR card holds a second one, see {@link #of(Kind)}). */
        public Row unique() { List<Row> l = of(Kind.UNIQUE); return l.isEmpty() ? null : l.get(0); }
        /** The first ultimate (a SUR card holds two, see {@link #of(Kind)}). */
        public Row ultimate() { List<Row> l = of(Kind.ULTIMATE); return l.isEmpty() ? null : l.get(0); }

        /** Every active of the kit in a fixed order (unique, extras, ultimate): what the follower casts from. */
        public List<Active> allActives() {
            List<Active> l = new ArrayList<>();
            for (Kind k : new Kind[]{Kind.UNIQUE, Kind.EXTRA, Kind.ULTIMATE}) for (Row r : of(k)) l.addAll(r.actives());
            return l;
        }

        /** Rows with passives (unique, ultimate and passive-only extras): what the follower keeps toggled on. */
        public List<Row> passiveRows() { List<Row> l = new ArrayList<>(); for (Row r : rows) if (!r.passives().isEmpty()) l.add(r); return l; }
    }
}
