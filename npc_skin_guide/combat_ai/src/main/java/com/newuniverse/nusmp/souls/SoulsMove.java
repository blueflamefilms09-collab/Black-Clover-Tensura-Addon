package com.newuniverse.nusmp.souls;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/** One thing a fighter can do: a swing, a spell, a skill. Pure data, no Minecraft classes. All times are ticks. */
public record SoulsMove(String id, double minRange, double maxRange, int windUp, int active, int recovery, int cooldown, double mana, int weight, int minPhase,
                        boolean needsWeapon, boolean needsSight, Set<Tag> tags, List<String> followUps) {
    public enum Tag {
        /** closes distance */ GAP_CLOSE, /** tracks or lingers long enough to hit a dodge */ ROLL_CATCH, /** beats a raised shield */ GUARD_BREAK,
        /** fast enough to hit someone who drinks, eats or recovers */ PUNISH, /** hits round the body or several foes */ AOE, /** denies ground for a while */ ZONE,
        /** strong, long tell */ ULTIMATE, /** calls helpers */ SUMMON, /** strengthens the user */ BUFF, /** shields or hides the user */ DEFENSIVE, /** moves the user away or behind */ ESCAPE, /** restores health, never on a boss */ HEAL
    }
    /** The shortest tell any move may have. Below this a player cannot react, and the fight is unfair. */
    public static final int MIN_WINDUP = 8;

    public SoulsMove {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("a move needs an id");
        if (maxRange < minRange || minRange < 0) throw new IllegalArgumentException(id + ": bad range");
        windUp = Math.max(MIN_WINDUP, windUp);
        active = Math.max(1, active);
        recovery = Math.max(4, recovery);
        cooldown = Math.max(0, cooldown);
        weight = Math.max(1, weight);
        tags = tags == null || tags.isEmpty() ? Set.of() : Set.copyOf(tags);
        followUps = followUps == null ? List.of() : List.copyOf(followUps);
    }

    public boolean has(Tag t) { return tags.contains(t); }
    public int busy() { return windUp + active + recovery; }
    /** True when the move is aimed at somebody, so it needs a target inside its range. */
    public boolean attack() { return !(has(Tag.BUFF) || has(Tag.SUMMON) || has(Tag.DEFENSIVE) || has(Tag.HEAL)); }

    public static SoulsMove melee(String id, double reach, int windUp, int recovery, int cooldown, int weight, Tag... tags) {
        return new SoulsMove(id, 0, reach, windUp, 2, recovery, cooldown, 0, weight, 0, true, true, set(tags), List.of());
    }
    public static SoulsMove spell(String id, double min, double max, int windUp, int recovery, int cooldown, double mana, int weight, Tag... tags) {
        return new SoulsMove(id, min, max, windUp, 2, recovery, cooldown, mana, weight, 0, false, true, set(tags), List.of());
    }
    public SoulsMove then(String... ids) { return new SoulsMove(id, minRange, maxRange, windUp, active, recovery, cooldown, mana, weight, minPhase, needsWeapon, needsSight, tags, List.of(ids)); }
    public SoulsMove fromPhase(int phase) { return new SoulsMove(id, minRange, maxRange, windUp, active, recovery, cooldown, mana, weight, phase, needsWeapon, needsSight, tags, followUps); }
    static Set<Tag> set(Tag... t) { Set<Tag> s = EnumSet.noneOf(Tag.class); s.addAll(List.of(t)); return s; }
}
