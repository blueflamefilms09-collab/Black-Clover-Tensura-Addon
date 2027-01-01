package com.newuniverse.nusmp.arc.nameless;

/**
 * Why: the pure rules of Jean du Vix's quest (no Minecraft type, unit tested): the favour is "put down N undead"; progress only counts while the favour is OFFERED, never goes past the goal, and
 * finishing it moves the shared NPC quest stage to DONE (the dialogue system then thanks the player once and moves it to TOLD); only a player whose stage is TOLD may be taken up to the island.
 * The stage numbers are TalkPlan's: 0 none, 1 offered, 2 done, 3 told.
 */
public final class JeanQuestMath {
    private JeanQuestMath() {}

    public static final int NONE = 0, OFFERED = 1, DONE = 2, TOLD = 3, MAX_PARTY = 8;

    /** The progress after one more undead: counted only while OFFERED, capped at the goal. */
    public static int addKill(int stage, int have, int goal) {
        if (stage != OFFERED) return have;
        return Math.min(Math.max(0, goal), Math.max(0, have) + 1);
    }

    /** Is the favour finished (goal reached)? A goal of 0 or less means no favour: always finished. */
    public static boolean complete(int have, int goal) { return goal <= 0 || have >= goal; }

    /** The stage after a kill: OFFERED becomes DONE when the goal is reached, every other stage is unchanged. */
    public static int stageAfter(int stage, int have, int goal) { return stage == OFFERED && complete(have, goal) ? DONE : stage; }

    /** May this stage be carried up: the favour was done and thanked (TOLD), or the favour is switched off (goal 0) and the player has been offered or told anything. */
    public static boolean mayAscend(int stage, int goal) { return stage >= TOLD || (goal <= 0 && stage >= OFFERED); }

    /** How many players travel: the asker and up to {@link #MAX_PARTY} - 1 others. */
    public static int partySize(int near) { return Math.max(1, Math.min(MAX_PARTY, near + 1)); }
}
