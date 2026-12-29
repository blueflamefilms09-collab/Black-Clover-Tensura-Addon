package com.newuniverse.nusmp.shishou.system;

import java.util.List;

/** Why (owner, 7.x): when a player is given the Shinso System or The System Lady, a short how-it-works message appears in chat. Pure text, one place; the server sends it right after the skill is learned. */
public final class SystemGuide {
    private SystemGuide() {}

    public static List<String> lines(boolean lady) {
        if (lady) return List.of(
                "《The System Lady: how she works》",
                "Authority (white-gold bar in the System screen) is her fuel: it fills with time, kills, bosses and meals.",
                "Her casts are the last modes of the skill wheel: Inferno Burst, Convergence, Dimension Jump, Dimension Sword, Core Pierce, Guardian Armour, Quick Zone, Finishing Flash. Each needs its skill bought with Evolution points.",
                "Potential Release now costs 20,000 Authority; Authority Transfer (she fights for you for 30 s, once a day) costs 10,000.",
                "Consolidation scraps skills you do not use for points. Open everything with the mode System.");
        return List.of(
                "《Shinso System: how it works》",
                "Mode System opens the screen: Status, Skills, Evolve, Library, Log, Stats and Sword.",
                "Magic stones feed the sword and raise its rank; every rank gives Evolution points. Spend them on the Evolve and Sword pages.",
                "On the sword: right click uses the picked ability, sneak + right click picks the next one. Only Telekinesis is open at first; unlock the others with points.",
                "Potential Release needs this skill fully mastered (rank-ups, meals, kills and using the System raise it). Its first use evolves this skill into The System Lady.");
    }
}
