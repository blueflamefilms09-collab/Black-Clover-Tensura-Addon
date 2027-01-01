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

    public static final String PATH_ASK = put("path.ask", "Would you like to add a modification from floor %s to the next boss? Click one, or wait on the stairs for the safe path.");
    public static final String PATH_WAIT = put("path.wait", "Safe path in %s s");
    public static final String PATH_NOT_NOW = put("path.not_now", "You can only choose a path while you stand on the stairs.");
    public static final String PATH_STAY = put("path.stay", "You stay on this floor. Step off the stairs and on again to choose.");
    public static final String PATH_PENALTY = put("path.penalty", "Until floor %1$s is behind you: %2$s");
    public static final String PATH_GAIN = put("path.gain", "Until floor %1$s is behind you: +%2$s luck, +%3$s%% melee damage, +%4$s armour.");
    public static final String PATH_WEAK = put("path.weak", "all healing is weaker.");

    static {
        put("dir.n", "north");
        put("dir.ne", "north-east");
        put("dir.e", "east");
        put("dir.se", "south-east");
        put("dir.s", "south");
        put("dir.sw", "south-west");
        put("dir.w", "west");
        put("dir.nw", "north-west");
        put("path.name.safe", "Safe path");
        put("path.name.hard", "Hard path");
        put("path.name.cursed", "Cursed path");
        put("path.sub.safe", "Normal monsters, normal loot, nothing gained or lost.");
        put("path.sub.hard", "An elite in every squad, better chests.");
        put("path.sub.cursed", "An elite in every squad, the best chests.");
        put("path.curse.wounds", "your wounds do not close by themselves.");
        put("path.curse.drained", "your magicules come back half as fast.");
        put("path.curse.watched", "monsters notice you from further away.");
    }

    static String dir(String d) { return K + "dir." + d; }

    public static String path(String id) { return K + "path.name." + id; }

    public static String pathSub(String id) { return K + "path.sub." + id; }

    public static String curse(String id) { return K + "path.curse." + id; }

    public static String english(String key) { return EN.getOrDefault(key, key); }

    static Map<String, String> all() { return Collections.unmodifiableMap(EN); }
}
