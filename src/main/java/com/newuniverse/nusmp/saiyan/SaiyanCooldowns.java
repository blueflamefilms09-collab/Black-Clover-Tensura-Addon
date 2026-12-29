package com.newuniverse.nusmp.saiyan;

/**
 * Why: the owner found every Saiyan move but Ki Blast had next to no wait. These are the shortest waits (seconds) by move; a server setting that asks for longer is kept.
 * {@code longCooldowns=false} in the Saiyan tree settings gives the old waits back. No game type, so a unit test reads the table.
 */
public final class SaiyanCooldowns {
    private SaiyanCooldowns() {}

    static int seconds(String kind) {
        return switch (kind) {
            case "strike" -> 8;
            case "barrage", "burst" -> 10;
            case "vanish" -> 12;
            case "kame", "sense", "transmit", "counter" -> 20;
            case "wave", "rush" -> 25;
            case "meteor", "sphere" -> 30;
            case "deflect", "breaker" -> 40;
            case "barrier" -> 45;
            case "dragon", "bind", "instinct" -> 60;
            case "energy" -> 90;
            case "spirit", "avatar" -> 120;
            default -> 0;
        };
    }

    /** The wait in ticks: the longer of the configured one and the table's. A move that is not listed (Ki Blast) keeps its own. */
    public static int longer(String kind, int ticks) { return Math.max(ticks, seconds(kind) * 20); }

    static int at(String kind, int ticks) { return SaiyanTreeConfig.get().longCooldowns ? longer(kind, ticks) : ticks; }
}
