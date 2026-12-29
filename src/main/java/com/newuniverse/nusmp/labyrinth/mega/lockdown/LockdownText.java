package com.newuniverse.nusmp.labyrinth.mega.lockdown;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Why: every word of the room lockdown and the ambush director is a lang key with its English fallback kept in ONE pure map, so each line reads properly before the
 * lang fragment ({@code tools/lang/lockdown.json}) is merged and in every language afterwards, and a unit test pins that the fragment and this map cannot drift. The
 * chat lines are under {@code message.anime_multiverse.mega.lockdown.*}; the pop-ups the System shows are under {@code message.anime_multiverse.mega.system.lockdown.*} so they resolve on the
 * client with the System's own lookup, like the escape rules' toasts. Pure.
 */
public final class LockdownText {
    private LockdownText() {}

    private static final String CHAT = "message.anime_multiverse.mega.lockdown.", TOAST = "message.anime_multiverse.mega.system.lockdown.";
    private static final Map<String, String> EN = new LinkedHashMap<>();

    private static String put(String key, String english) {
        EN.put(key, english);
        return key;
    }

    // ---- the block
    public static final String BLOCK = put("block.anime_multiverse.lockdown_barrier", "Lockdown Barrier");

    // ---- the room closes and opens
    public static final String SEALED = put(CHAT + "sealed", "The doors seal behind you. Defeat every enemy in the room to open them (wave %1$s of %2$s).");
    public static final String WAVE = put(CHAT + "wave", "Wave %1$s of %2$s: more are coming.");
    public static final String CLEARED = put(CHAT + "cleared", "The room is cleared. The seals fade.");
    public static final String ESCAPED = put(CHAT + "escaped", "The room was left uncleared. Something will be waiting for you.");
    public static final String SQUAD_CLEARED = put(CHAT + "squad_cleared", "The squad of this room is beaten.");   // 7.34.0
    // ---- what else may open the doors (7.69.0)
    private static final String[] GOALS = new String[RoomGoal.values().length], GOAL_TOASTS = new String[GOALS.length];

    private static void goal(RoomGoal g, String chat, String toast) {
        GOALS[g.ordinal()] = put(CHAT + "goal." + g.id(), chat);
        GOAL_TOASTS[g.ordinal()] = put(TOAST + "goal." + g.id(), toast);
    }

    static {
        goal(RoomGoal.WAVES, "The doors seal behind you. Defeat every enemy in the room to open them.", "ROOM SEALED: DEFEAT THEM ALL");
        goal(RoomGoal.HOLD, "The doors seal behind you. Stand in the golden circle until it gives in.", "ROOM SEALED: HOLD THE CIRCLE");
        goal(RoomGoal.CRYSTALS, "The doors seal behind you. Crystals feed the seal: strike each one until it breaks.", "ROOM SEALED: BREAK THE CRYSTALS");
        goal(RoomGoal.SURVIVE, "The doors seal behind you. Stay alive until the seal runs out.", "ROOM SEALED: SURVIVE");
        goal(RoomGoal.HUNT, "The doors seal behind you. One of them carries the seal: kill the one that glows.", "ROOM SEALED: KILL THE MARKED ONE");
    }

    public static String goal(RoomGoal g) { return GOALS[g.ordinal()]; }

    public static String goalToast(RoomGoal g) { return GOAL_TOASTS[g.ordinal()]; }

    public static final String BAR_HOLD = put(CHAT + "bar.hold", "Circle held: %1$s of %2$s s");
    public static final String BAR_SURVIVE = put(CHAT + "bar.survive", "The seal lasts %1$s s more");
    public static final String BAR_CRYSTALS = put(CHAT + "bar.crystals", "Crystals left: %1$s");
    public static final String BAR_HUNT = put(CHAT + "bar.hunt", "Kill the marked one");
    public static final String MORE = put(CHAT + "more", "More of them push into the room.");
    public static final String GOAL_REFUSED = put(CHAT + "goal_refused", "This room cannot be locked now: %1$s.");
    public static final String GOAL_SET = put(CHAT + "goal_set", "The room is locked with the goal: %1$s.");
    public static final String TOAST_SEALED = put(TOAST + "sealed", "ROOM SEALED: WAVE %1$s OF %2$s");
    public static final String TOAST_WAVE = put(TOAST + "wave", "WAVE %1$s OF %2$s");
    public static final String TOAST_CLEARED = put(TOAST + "cleared", "ROOM CLEARED");

    // ---- the ambush
    public static final String AMBUSH = put(CHAT + "ambush", "You ran past the fight. Something was waiting in the way ahead.");
    public static final String TOAST_AMBUSH = put(TOAST + "ambush", "AMBUSH AHEAD");

    // ---- the operator's readout
    public static final String STATUS_HEAD = put(CHAT + "status.head", "Lockdown: %1$s rooms locked now, %2$s cleared rooms remembered, %3$s ambushes fired this session.");
    public static final String STATUS_ROOM = put(CHAT + "status.room", "Your room (%1$s, %2$s): %3$s.");
    public static final String STATUS_NONE = put(CHAT + "status.none", "You are not in a room of the Mega-Dungeon.");
    public static final String STATUS_AMBUSH = put(CHAT + "status.ambush", "Ambush ledger: heat %1$s of %2$s, cooldown %3$s s, %4$s fired in the window; verdict: %5$s.");
    public static final String RELEASED = put(CHAT + "released", "Released %1$s locked room(s).");
    public static final String FORGOT = put(CHAT + "forgot", "Forgot the cleared mark of %1$s room(s); they can lock again.");

    public static String english(String key) { return EN.getOrDefault(key, key); }

    public static Map<String, String> all() { return Collections.unmodifiableMap(EN); }
}
