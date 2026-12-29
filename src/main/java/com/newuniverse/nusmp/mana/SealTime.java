package com.newuniverse.nusmp.mana;

/** When a sealed grimoire opens again (plain numbers, so a test can run it). */
public final class SealTime {
    private SealTime() {}

    /** The later of the end that is running and the new one: a short seal never shortens a long one. */
    public static long end(long running, long next) { return Math.max(running, next); }
}
