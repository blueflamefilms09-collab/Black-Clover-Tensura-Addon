package com.newuniverse.nusmp.grimoireone;

import java.util.ArrayList;
import java.util.List;

/** The sums behind the spell book and the spell wheel; no Minecraft here, so they are tested. */
public final class SpellPickRules {
    private SpellPickRules() {}

    public static final int ROWS = 8, PER_SPREAD = 2 * ROWS, WHEEL = 8;

    public static int spreads(int spells) { return Math.max(1, (spells + PER_SPREAD - 1) / PER_SPREAD); }

    /** Stars or unstars a spell; a ninth star is refused (the list comes back unchanged). */
    public static List<String> toggle(List<String> starred, String key) {
        List<String> out = new ArrayList<>(starred);
        if (out.remove(key)) return out;
        String book = key.substring(0, key.indexOf('/') + 1);
        if (out.stream().filter(s -> s.startsWith(book)).count() < WHEEL) out.add(key);
        return out;
    }

    /** The wheel place under the mouse: 0 is straight up, then clockwise; -1 inside the middle. */
    public static int sector(double dx, double dy, double dead, int places) {
        if (places <= 0 || dx * dx + dy * dy < dead * dead) return -1;
        double turn = Math.atan2(dx, -dy) / (2 * Math.PI);
        return Math.floorMod((int) Math.round(turn * places), places);
    }
}
