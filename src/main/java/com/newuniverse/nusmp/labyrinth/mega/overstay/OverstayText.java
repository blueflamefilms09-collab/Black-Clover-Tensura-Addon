package com.newuniverse.nusmp.labyrinth.mega.overstay;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/** Why: every line of the Overstay Boss with its English fallback in one place; {@code tools/lang/overstay.json} holds the same words and a test keeps the two equal. */
public final class OverstayText {
    private OverstayText() {}

    private static final Map<String, String> EN = new LinkedHashMap<>();

    private static String put(String key, String english) {
        String k = "message.anime_multiverse.mega.overstay." + key;
        EN.put(k, english);
        return k;
    }

    public static final String LISTEN = put("listen", "The walls are listening. You have stayed on this floor for a long time.");
    public static final String COMING = put("coming", "Something is coming. Take the stairs.");
    public static final String BAR = put("bar", "Something is coming");
    public static final String NOTICED = put("noticed", "The Dungeon has noticed you.");
    public static final String RUN = put("run", "The Juggernaut hunts you. Take the stairs, last %s minutes, or kill it.");
    public static final String LEFT = put("left", "The Juggernaut sinks back into the wall. The Dungeon's patience starts over.");
    public static final String ESCAPED = put("escaped", "You got away. The Juggernaut cannot follow you through the stairs.");
    public static final String SLAIN = put("slain", "The Juggernaut is dead. The Dungeon leaves you alone on this floor.");

    static MutableComponent of(String key, Object... args) { return Component.translatableWithFallback(key, EN.getOrDefault(key, key), args); }

    static Map<String, String> all() { return Collections.unmodifiableMap(EN); }
}
