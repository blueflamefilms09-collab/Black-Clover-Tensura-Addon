package com.newuniverse.nusmp.skill.admin;

import java.util.List;

/**
 * Why (6.28.0, owner standing rule): admins can test ANY skill, past, present and future, and reproduce bugs. Pure rules for {@link SkillAdmin}; no Minecraft types.
 * The tool works on the skill REGISTRY, so a new skill is covered the moment it is registered: nothing to add per skill.
 */
public final class SkillAdminRules {
    private SkillAdminRules() {}

    public static final String NAMESPACE = "anime_multiverse";
    /** The game rule "animeMultiverseAdminSkillTest": while true, every online operator (permission 2) gets cooldowns cleared and magicule refilled once a second. */
    public static final int TICK_EVERY = 20, MAX_SKILLS_PER_TICK = 400, MAX_LIST = 60, MAX_GRANT_ALL = 300;

    /** A skill id the admin typed: bare ids get the mod's namespace. */
    public static String full(String typed) {
        String t = typed == null ? "" : typed.trim().toLowerCase(java.util.Locale.ROOT);
        return t.isEmpty() ? "" : t.contains(":") ? t : NAMESPACE + ":" + t;
    }

    public static boolean matches(String id, String filter) {
        return filter == null || filter.isBlank() || id.contains(filter.trim().toLowerCase(java.util.Locale.ROOT));
    }

    /** At most {@code max} ids (sorted) that match; the last entry is "+N more" when cut. */
    public static List<String> page(List<String> ids, String filter, int max) {
        List<String> hit = ids.stream().filter(i -> matches(i, filter)).sorted().toList();
        if (hit.size() <= max) return hit;
        java.util.ArrayList<String> out = new java.util.ArrayList<>(hit.subList(0, max));
        out.add("+" + (hit.size() - max) + " more (add a filter)");
        return out;
    }

    /** True once per second per operator. */
    public static boolean due(int tickCount) { return tickCount % TICK_EVERY == 0; }

    public static int mastery(String arg, int max) {
        if (arg == null) return 0;
        if (arg.equalsIgnoreCase("max")) return Math.max(0, max);
        try { return Math.max(0, Math.min(Math.max(0, max), Integer.parseInt(arg.trim()))); } catch (NumberFormatException e) { return 0; }
    }
}
