package com.newuniverse.nusmp.skill;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Why (6.58.0): the skills that are big enough for the whole server to hear about. When a player acquires one for the first time, every player gets a chat line ({@link SkillAcquire}).
 * Pure data and text, no Minecraft classes. To make a future OP skill announce, add one line to {@link #TABLE} (registry path of the skill, then the title shown in the line).
 */
public final class OpSkills {
    private OpSkills() {}

    /** Registry path -> title shown in the announcement. Append only. */
    public static final Map<String, String> TABLE = new LinkedHashMap<>();
    static {
        TABLE.put("shishou", "Shishou, the Teacher");
        TABLE.put("shinso_system", "the Shinso System");
        TABLE.put("system_lady", "the System Lady");
        TABLE.put("unlimited_gacha", "the Unlimited Gacha");
        TABLE.put("unlimited_gacha_ultimate", "the Ultimate Unlimited Gacha");
        TABLE.put("mangekyo_sharingan", "the Mangekyo Sharingan");
    }

    public static boolean isOp(String path) { return path != null && TABLE.containsKey(path); }

    /** The chat line sent to every player; the name is cut to 32 characters so a long name cannot flood the chat. */
    public static String line(String playerName, String path) {
        String n = playerName == null ? "Someone" : playerName.length() > 32 ? playerName.substring(0, 32) : playerName;
        return n + " has awakened " + TABLE.getOrDefault(path, path) + "!";
    }
}
