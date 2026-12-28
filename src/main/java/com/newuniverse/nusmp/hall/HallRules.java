package com.newuniverse.nusmp.hall;

import java.util.List;

/** The pure rules of the hall with grimoires and relics: who waits there and which stand an answer means. No game class. The numbers are the ones of client.nameless.hall.HallModel. */
public final class HallRules {
    private HallRules() {}

    public static final int SKILLS = 0, GRIMOIRES = 1, RELICS = 2, PATHS = 3, MODES = 4, MAX = 5;
    public static final int DRAGON = 0, MIREN = 1, ASTA = 2, NOELLE = 3, HOSTS = 4;
    /** Answers of the server besides the number of the stand that was given: look, no, and closed (somebody else was faster). */
    public static final int LOOK = -1, NO = -2, CLOSED = -3;
    /** What a player sends instead of a stand when they close the hall without a choice. */
    public static final int LEFT = -1;

    /** Always the same host for the same vault, all four about equally often. */
    public static int host(long seed) { long h = seed * 0x9E3779B97F4A7C15L; return (int) ((h ^ h >>> 29) >>> 32 & 3); }
    /** The place of stand {@code index} in the vault as it is now, or -1: the offer may have changed since the hall was opened. */
    public static int slot(List<String> shown, int index, List<String> now) { return index < 0 || index >= shown.size() || shown.get(index).isEmpty() ? -1 : now.indexOf(shown.get(index)); }
}
