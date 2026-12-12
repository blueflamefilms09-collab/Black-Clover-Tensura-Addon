package com.newuniverse.nusmp.quests;

import java.util.Map;

/**
 * Why: until 5.42.0 the questline's "Awaiting the boss" advancements were only granted for the two realm bosses; every other boss that is built now
 * grants its placeholder through this table (entity type path to arc + boss, see {@link FutureBossIds}). Bosses not built yet are simply not listed.
 */
public final class FutureBossMap {
    private FutureBossMap() {}

    public record Slot(String arc, String boss) {}

    private static final Slot TRIAD = new Slot("dark_triad", "boss"), EYE = new Slot("eye", "midnight_boss");

    private static final Map<String, Slot> SLOTS = Map.ofEntries(
            Map.entry("vetto", new Slot("dungeon_arc", "vetto")),
            Map.entry("heath_grice", TRIAD), Map.entry("lotus_whomalt", TRIAD), Map.entry("revchi_salik", TRIAD),
            Map.entry("rades_spirito", EYE), Map.entry("fana", EYE), Map.entry("patolli", EYE), Map.entry("rhya", EYE),
            Map.entry("mars", new Slot("diamond_kingdom", "boss")),
            Map.entry("lucifero", new Slot("devil_arc", "lucifero")),
            Map.entry("lucius_zogratis", new Slot("devil_arc", "astaroth")),
            Map.entry("royal_examiner", new Slot("royal_knights", "boss")),
            Map.entry("megicula", new Slot("devil_arc", "megicula")));

    /** The placeholder this boss pays, or null. */
    public static Slot of(String entityPath) { return entityPath == null ? null : SLOTS.get(entityPath); }
}
