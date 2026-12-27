package com.newuniverse.nusmp.labyrinth.mega.goal;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/** Why: every line of the no-skipping rules (7.34.0) with its English fallback in one place; {@code tools/lang/stairs_goal.json} holds the same words and a test keeps the two equal. Pure. */
public final class GoalText {
    private GoalText() {}

    private static final String K = "message.anime_multiverse.mega.goal.";
    private static final Map<String, String> EN = new LinkedHashMap<>();

    private static String put(String key, String english) {
        EN.put(K + key, english);
        return K + key;
    }

    public static final String INTRO = put("intro", "The stairs of this floor are sealed. To open them: %s.");
    public static final String AND = put("and", "%1$s, then %2$s");
    public static final String SEALED = put("sealed", "Sealed: %1$s (%2$s, %3$s blocks). Opens by itself in %4$s min.");
    public static final String HUNT = put("hunt", "defeat the Marked elite");
    public static final String KEY = put("key", "find the Floor Key");
    public static final String KEY_MOVED = put("key.moved", "The Floor Key slips away to another room.");
    public static final String HOLD = put("hold", "hold the marked room for %s more seconds");
    public static final String SQUADS = put("squads", "beat monster squads (%1$s of %2$s)");
    public static final String HOLDING = put("holding", "Holding the room: %s seconds left");
    public static final String DONE = put("done", "Goal done. Next: %s.");
    public static final String EARNED = put("earned", "The floor's goal is done. The stairs are open.");
    public static final String TIME = put("time", "The seal has worn out. The stairs are open, but this floor was not earned.");
    public static final String KEY_NAME = put("key.name", "Floor Key");
    public static final String ELITE_NAME = put("elite.name", "Elite %s");
    public static final String MARKED_NAME = put("marked.name", "Marked %s");
    public static final String FLIGHT = put("flight", "The dungeon's weight pulls you down.");

    static {
        put("dir.n", "north");
        put("dir.ne", "north-east");
        put("dir.e", "east");
        put("dir.se", "south-east");
        put("dir.s", "south");
        put("dir.sw", "south-west");
        put("dir.w", "west");
        put("dir.nw", "north-west");
    }

    static String dir(String d) { return K + "dir." + d; }

    public static String english(String key) { return EN.getOrDefault(key, key); }

    static Map<String, String> all() { return Collections.unmodifiableMap(EN); }
}
