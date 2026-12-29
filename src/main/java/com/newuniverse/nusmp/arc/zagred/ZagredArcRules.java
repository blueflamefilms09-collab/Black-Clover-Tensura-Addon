package com.newuniverse.nusmp.arc.zagred;

/**
 * Why: the anime's Zagred fight has five rules the existing raid boss does not have yet. They are written here as pure arithmetic (no Minecraft types)
 * so each canon claim is a unit test, and ZagredBoss only gathers facts and asks.
 *  1. Kotodama counters scale with magic power: he SENDS BACK a weak spell, CANCELS a mid one, and must DODGE a strong one ("Return").
 *  2. Kotodama cannot touch Dark Magic or Anti-Magic (canon: "cannot block Dark Magic"; Asta's sword cuts the trident).
 *  3. He moves his heart away from a fatal blow, so only a PINCER (two heavy hits from opposite sides within a short window) lands on it.
 *  4. Conquering Eon: Licht's blow is as strong as the mana the party lends him; enough of it destroys the body but never the heart.
 *  5. The underworld flood rises a fixed number of blocks per interval and never past the top room, so the escape is always possible.
 */
public final class ZagredArcRules {
    private ZagredArcRules() {}

    // ---------------------------------------------------------------- 1 + 2: Kotodama vs a spell
    public enum Answer { RETURN, CANCEL, DODGE, CANNOT_TOUCH }

    /** {@code power} = the spell's magicule cost; {@code devil} = Zagred's current magicule pool. Dark / Anti-Magic are never answered with words. */
    public static Answer answer(double power, double devil, boolean darkOrAntiMagic) {
        if (darkOrAntiMagic) return Answer.CANNOT_TOUCH;
        if (devil <= 0) return Answer.DODGE;
        double r = power / devil;
        if (r < 0.02) return Answer.RETURN;   // a light spell comes straight back at its caster
        if (r < 0.08) return Answer.CANCEL;   // a strong spell is spoken out of existence
        return Answer.DODGE;                  // a huge spell must be dodged (canon: he dodges Licht + Lemiel and Yami)
    }

    // ---------------------------------------------------------------- 3: the heart and the pincer
    /** Two heavy hits (each at least {@code heavy} damage) from directions at least 120 degrees apart within {@code windowTicks} reach the heart. */
    public static boolean pincer(double yawA, double yawB, long tickA, long tickB, double dmgA, double dmgB, double heavy, int windowTicks) {
        if (dmgA < heavy || dmgB < heavy || Math.abs(tickA - tickB) > windowTicks) return false;
        double d = Math.abs(((yawA - yawB) % 360 + 540) % 360 - 180);   // 0..180 between the two attack directions
        return d >= 120;
    }

    // ---------------------------------------------------------------- 4: Conquering Eon
    /** Body damage of Licht's blow as a fraction of Zagred's body health: 12% per lending player plus their lent share, capped at 100%. */
    public static double eonFraction(int lenders, double lentManaShareSum) {
        if (lenders <= 0) return 0;
        return Math.min(1.0, 0.12 * lenders + 0.5 * lentManaShareSum);
    }

    /** The body is destroyed (the heart survives and starts rebuilding) once the fraction reaches the body's remaining share. */
    public static boolean eonDestroysBody(double fraction, double bodyHealthShare) { return fraction >= bodyHealthShare; }

    // ---------------------------------------------------------------- 5: the flood
    /** Flood surface height above the palace floor after {@code ticks}: rises {@code step} blocks every {@code interval} ticks, never above {@code cap}. */
    public static int floodHeight(long ticks, int step, int interval, int cap) {
        if (ticks <= 0 || interval <= 0) return 0;
        return (int) Math.min(cap, (ticks / interval) * (long) step);
    }

    // ---------------------------------------------------------------- the act order (canon beats)
    public enum Act { POSSESSION, DAAT, DARK_ELF, KETER, LEMIEL, EON, HEART, COLLAPSE }

    /** Next act; LEMIEL is skipped when the Lemiel side quest was not done (Licht alone casts Eon then). */
    public static Act next(Act a, boolean lemielFreed) {
        return switch (a) {
            case POSSESSION -> Act.DAAT;
            case DAAT -> Act.DARK_ELF;
            case DARK_ELF -> Act.KETER;
            case KETER -> lemielFreed ? Act.LEMIEL : Act.EON;
            case LEMIEL -> Act.EON;
            case EON -> Act.HEART;
            case HEART, COLLAPSE -> Act.COLLAPSE;
        };
    }
}
