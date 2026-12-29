package com.newuniverse.nusmp.elf;

import java.util.List;

/**
 * Why (5.47.0): the pure numbers and rules of the Elf Reincarnation event (docs/design/all_packs Elf pack, arc 8 of Black Clover), kept apart from the game so a test can check
 * them: the phases and their lengths, the waves of possessed knights, which existing arc bosses stand in each phase, and the Elf Soul that some players carry (a hidden roll,
 * a pressure meter, a takeover that lasts a few seconds, and the final choice to bond or release it).
 */
public final class ElfRules {
    private ElfRules() {}

    public enum Phase { IDLE, INVITE, GLOW, DESCEND, CASTLE, PALACE, FINALE, TREE }

    public static final int INVITE_SECONDS = 300, GLOW_SECONDS = 10, DESCEND_SECONDS = 360, CASTLE_SECONDS = 480, PALACE_SECONDS = 420, FINALE_SECONDS = 600, TREE_SECONDS = 60;
    /** The whole event is over, lost, after this many seconds (45 minutes). */
    public static final int TOTAL_SECONDS = 2700;
    /** Possessed knights: waves, seconds between them, most alive at once, most players. */
    public static final int WAVES = 5, WAVE_GAP = 60, HOST_CAP = 24, MAX_PLAYERS = 16;
    /** The soul: states are saved as these numbers; -1 means "not rolled yet". */
    public static final int UNROLLED = -1, NONE = 0, DORMANT = 1, AWAKE = 2, BONDED = 3, RELEASED = 4;
    /** Pressure: the meter fills as damage is taken; at {@link #METER_FULL} the elf takes over for {@link #TAKEOVER_SECONDS}; it drains by {@link #DECAY} a second. */
    public static final double METER_FULL = 100, DECAY = 2;
    public static final int TAKEOVER_SECONDS = 15;

    public static int seconds(Phase p) {
        return switch (p) {
            case INVITE -> INVITE_SECONDS;
            case GLOW -> GLOW_SECONDS;
            case DESCEND -> DESCEND_SECONDS;
            case CASTLE -> CASTLE_SECONDS;
            case PALACE -> PALACE_SECONDS;
            case FINALE -> FINALE_SECONDS;
            case TREE -> TREE_SECONDS;
            case IDLE -> 0;
        };
    }

    /** The phase after this one; the last one is followed by IDLE. */
    public static Phase next(Phase p) {
        return switch (p) {
            case IDLE -> Phase.INVITE;
            case INVITE -> Phase.GLOW;
            case GLOW -> Phase.DESCEND;
            case DESCEND -> Phase.CASTLE;
            case CASTLE -> Phase.PALACE;
            case PALACE -> Phase.FINALE;
            case FINALE -> Phase.TREE;
            case TREE -> Phase.IDLE;
        };
    }

    /** Can a player still join in this phase? */
    public static boolean canJoin(Phase p) { return p == Phase.INVITE || p == Phase.GLOW || p == Phase.DESCEND; }

    /** The arc bosses (roster ids of bosses that already exist) that stand in a phase: one for each of the three estates, then the Third Eye's leader, then the devil. */
    public static List<String> bosses(Phase p) {
        return switch (p) {
            case CASTLE -> List.of("fana", "vetto", "rhya");
            case PALACE -> List.of("patolli");
            case FINALE -> List.of("zagred");
            default -> List.of();
        };
    }

    /** Knights in wave {@code wave} (1 to {@link #WAVES}) for this many players, never above the cap. */
    public static int waveSize(int wave, int players) {
        int w = Math.max(1, Math.min(WAVES, wave)), p = Math.max(1, Math.min(MAX_PLAYERS, players));
        return Math.min(HOST_CAP, 3 + w + p);
    }

    /** One hidden roll for a player the first time they are seen: a dormant soul or nothing. */
    public static int roll(double chance, double r) { return r < chance ? DORMANT : NONE; }

    /** Pressure gained from a blow: its share of the victim's health, in percent. */
    public static double pressure(double damage, double maxHealth) { return maxHealth <= 0 ? 0 : Math.max(0, damage) / maxHealth * 100.0; }

    public static int awaken(int state) { return state == DORMANT ? AWAKE : state; }
    public static int bond(int state) { return state == AWAKE ? BONDED : state; }
    public static int release(int state) { return state == AWAKE ? RELEASED : state; }
}
