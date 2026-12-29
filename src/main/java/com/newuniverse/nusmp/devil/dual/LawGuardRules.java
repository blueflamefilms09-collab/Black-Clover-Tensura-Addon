package com.newuniverse.nusmp.devil.dual;

/**
 * Why: owner (6.93.0): none of this mod's effects may be removed or barred by Tensura's Law Manipulation ("law domination"). Pure rule, no Minecraft imports:
 * an effect removal is stopped when the setting is on, the effect is this mod's (or a marked devil effect) and the removal comes from Law Manipulation's code.
 */
public final class LawGuardRules {
    private LawGuardRules() {}

    public static final String MOD_NAMESPACE = "anime_multiverse";

    public static boolean ownEffect(String effectId) { return effectId != null && effectId.startsWith(MOD_NAMESPACE + ":"); }

    /** True when the stack frame class belongs to Tensura's Law Manipulation skill. */
    public static boolean fromLawManipulation(String className) { return className != null && className.contains("LawManipulation"); }

    public static boolean blocks(boolean enabled, boolean protectedEffect, boolean fromLaw) { return enabled && protectedEffect && fromLaw; }
}
