package com.newuniverse.nusmp.staffs;

/**
 * Why: every number of the new staff moves in one place with no game class, so a unit test can read them. The values are the table the owner approved
 * (docs/owner/handoff/staff_abilities_table.md). Damage is the raw number before the balance law.
 */
public final class StaffRules {
    private StaffRules() {}

    public enum Move {
        WISP_LIGHT("wisp_light", "Wisp Light", 8f, 240, 2),
        ASH_HYMN("ash_hymn", "Ash Hymn", 14f, 300, 3),
        EMBER_WAKE("ember_wake", "Ember Wake", 16f, 280, 3),
        SPECTRE_CALL("spectre_call", "Spectre Call", 6f, 1200, 5),
        GRAVE_CHILL("grave_chill", "Grave Chill", 10f, 600, 3),
        SOUL_HARVEST("soul_harvest", "Soul Harvest", 20f, 20, 2);

        public final String id, label;
        public final float damage;
        public final int cooldown, mana;

        Move(String id, String label, float damage, int cooldown, int mana) {
            this.id = id;
            this.label = label;
            this.damage = damage;
            this.cooldown = cooldown;
            this.mana = mana;
        }

        public static Move byId(String id) {
            for (Move m : values()) if (m.id.equals(id)) return m;
            return null;
        }
    }

    /** The move a staff item does on use (sneak = the second move), or null. */
    public static Move moveOf(String itemId, boolean sneak) {
        return switch (itemId) {
            case "wisp_staff" -> Move.WISP_LIGHT;
            case "cantors_cinderstaff" -> Move.ASH_HYMN;
            case "emberwake_staff" -> Move.EMBER_WAKE;
            case "dark_master_staff" -> sneak ? Move.GRAVE_CHILL : Move.SPECTRE_CALL;
            case "nameless_sceptre" -> Move.SOUL_HARVEST;
            default -> null;
        };
    }

    public static final double WISP_RANGE = 16, ASH_RANGE = 6, ASH_CONE = 0.70, EMBER_RANGE = 16, EMBER_RADIUS = 4, SPECTRE_RANGE = 8, CHILL_RADIUS = 6, SOUL_RANGE = 16, RASAS_RADIUS = 10;
    public static final int WISP_GLOW = 120, ASH_FIRE = 80, EMBER_FIRE = 60, CHILL_TICKS = 100, RASAS_FIRE = 80;
    public static final int SPECTRE_TICKS = 240, SPECTRE_EVERY = 40, SPECTRES = 3, MAX_SOULS = 5;
    /** Server-wide caps: running spectre calls and embers in the air. */
    public static final int MAX_HAUNTS = 16, MAX_BURSTS = 32;

    public static int addSoul(int have) { return Math.min(MAX_SOULS, Math.max(0, have) + 1); }

    /** Ticks a thrown ember flies before it bursts (1.2 blocks a tick, at least 2). */
    public static int flight(double blocks) { return Math.max(2, (int) Math.ceil(blocks / 1.2)); }

    public static boolean ready(long readyAt, long now) { return now >= readyAt; }

    public static int secondsLeft(long readyAt, long now) { return (int) ((Math.max(0, readyAt - now) + 19) / 20); }
}
