package com.newuniverse.nusmp.shishou.system;

/**
 * Why (owner request 5): the System Lady's comment box on the System screen. The SERVER picks the line (pure rule, no game classes, no random state): the situation (asleep in the sword, mastery high, Potential Release running,
 * low health, the Lady herself) chooses a small bank and a seed (the minute and the player) chooses the line, so it changes now and then but is the same on every client. Original wording, not the anime's lines.
 */
public final class SystemComments {
    private SystemComments() {}

    private static final String[] ASLEEP = {"Announce-san is listening, Master.", "Magic stones feed my growth. Please eat well.", "I record everything. Ask me anything.", "Evolution is only a matter of time."};
    private static final String[] NEAR = {"Mastery is close. I can feel the door.", "Nearly there. Potential Release will open soon.", "A little more practice with the System, Master."};
    private static final String[] READY = {"Mastery complete. Potential Release is yours to use.", "Everything is prepared. Shall we release it?", "I am ready whenever you are."};
    private static final String[] RELEASED = {"Limits removed. The countdown has begun.", "Potential Release is running. Do not waste it.", "Use every second."};
    private static final String[] LOW = {"Vitals critical. I dislike this number.", "Master, please retreat. Or release.", "Health low. I am watching closely."};
    private static final String[] LADY = {"Good morning, Master.", "Authority is stored for you.", "I no longer need a name. You gave me one.", "Consolidation is available. I will not scrap anything alone."};

    /** The comment for this situation. {@code seed} may be any number (negative too). */
    public static String pick(int stage, int masteryPct, boolean released, double healthFraction, int rank, long seed) {
        String[] bank;
        if (stage >= SystemState.STAGE_LADY) bank = released ? RELEASED : healthFraction < 0.25 ? LOW : LADY;
        else if (released) bank = RELEASED;
        else if (healthFraction < 0.25) bank = LOW;
        else if (masteryPct >= 100) bank = READY;
        else if (masteryPct >= 70) bank = NEAR;
        else bank = ASLEEP;
        return "《" + bank[(int) Math.floorMod(seed + rank, (long) bank.length)] + "》";
    }
}
