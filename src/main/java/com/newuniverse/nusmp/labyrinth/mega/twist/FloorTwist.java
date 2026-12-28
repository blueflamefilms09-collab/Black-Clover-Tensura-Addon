package com.newuniverse.nusmp.labyrinth.mega.twist;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Why: every ten floors of the dungeon play by one extra rule, told by a sign on the first floor of the ten. The rules change what rooms and monsters do, never their numbers: the numbers belong to
 * the weekly twists ({@code mega.weekly}). The order is fixed and starts again after fifty floors, so players can learn it. Pure.
 */
public enum FloorTwist {
    SEALED("Sealed Halls", "Every locked room", "has its own goal.", "Every locked room here has its own goal. Read it before you fight."),
    RESTLESS("Restless Key", "The key moves", "twice as often.", "The key to the stairs moves twice as often here."),
    CROWNED("Crowned Packs", "Elites lead all", "packs. More loot.", "Every pack here is led by an elite. Every chest gives one more roll for gear."),
    VENGEFUL("Vengeance", "Their dead make", "them angry.", "When a monster falls here, the ones beside it grow stronger and faster for four seconds."),
    BLOODTHIRST("Bloodthirst", "Their blows", "heal them.", "Monsters here heal by three tenths of the damage they deal. Do not let them hit you.");

    static final String K = "message.anime_multiverse.mega.twist.";
    /** The rules' own numbers: ticks and reach of the anger, most monsters one death angers, and the share of a blow that heals. */
    static final int ANGER_TICKS = 80, ANGER_REACH = 8, ANGER_MOST = 6;
    static final float DRAIN = 0.3f;

    final String title, line1, line2, text;

    FloorTwist(String title, String line1, String line2, String text) {
        this.title = title;
        this.line1 = line1;
        this.line2 = line2;
        this.text = text;
    }

    public String id() { return name().toLowerCase(Locale.ROOT); }

    /** Which ten a floor belongs to: 0 for floors 1 to 10, 1 for 11 to 20, ... */
    static int ten(int floor) { return (Math.max(1, Math.abs(floor)) - 1) / 10; }

    static FloorTwist of(int floor) { return values()[ten(floor) % values().length]; }

    static FloorTwist byName(String s) {
        for (FloorTwist t : values()) if (t.id().equals(s)) return t;
        return null;
    }

    /** Every line with its English words, the same as tools/lang/floor_twist.json. */
    static Map<String, String> words() {
        Map<String, String> m = new LinkedHashMap<>();
        m.put(K + "floors", "Floors %1$s-%2$s");
        m.put(K + "arrive", "Floors %1$s to %2$s, %3$s: ");
        m.put(K + "toast", "FLOORS %1$s-%2$s HAVE THEIR OWN RULE");
        for (FloorTwist t : values()) {
            m.put(K + t.id(), t.title);
            m.put(K + t.id() + ".1", t.line1);
            m.put(K + t.id() + ".2", t.line2);
            m.put(K + t.id() + ".text", t.text);
        }
        return m;
    }
}
