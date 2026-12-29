package com.newuniverse.nusmp.item;

/** Why: who answers a right click with a magic weapon in the main hand ({@link WeaponClicks}), without the game. */
public final class WeaponClickRules {
    private WeaponClickRules() {}

    /** How many client ticks a click that Better Combat dropped during a swing is offered again. */
    public static final int KEEP_TICKS = 20;

    /**
     * Must the click stop at the main hand? Sneaking with a second technique always; plain only when the off hand holds another weapon with a technique of its own (two swords, one click).
     * A shield, food or a torch in the off hand keeps its turn, as before.
     */
    public static boolean mainKeeps(boolean setting, boolean mainHand, boolean sneaking, boolean hasSecond, boolean offIsMagicWeapon) {
        return setting && mainHand && (sneaking && hasSecond || offIsMagicWeapon);
    }

    /** May the main hand hand its click to a utility in the off hand? Only to one that does something with it (an owned grimoire does nothing). */
    public static boolean yieldsTo(boolean setting, boolean offAnswers) { return !setting || offAnswers; }

    /** Seconds left, rounded up; 0 = ready. */
    public static long secondsLeft(long now, long readyAt) { return Math.max(0, (readyAt - now + 19) / 20); }

    /** The off-hand part of the same key press comes in the same tick, or the next one when the server was between two packets. */
    public static boolean sameClick(long now, long answeredAt) { return answeredAt > 0 && now >= answeredAt && now - answeredAt <= 1; }
}
