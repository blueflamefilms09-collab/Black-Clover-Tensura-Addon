package com.newuniverse.nusmp.blackclover;

import java.util.stream.Stream;

/** Who is teaching a grimoire skill, read from the call stack (pure, unit tested). See {@link GrimoireGuard#onUnlock}. */
public final class GrimoireGuardRules {
    private GrimoireGuardRules() {}

    static boolean ours(String namespace, String path) { return namespace.equals("anime_multiverse") && (path.startsWith("grimoire") || path.startsWith("book_") || path.startsWith("page_") || path.equals("forbidden_magic")); }

    /** The plumbing between the teacher and the event: the skill API, the event bus, the guard itself. */
    private static boolean plumbing(String c) {
        return c.startsWith("java.") || c.startsWith("jdk.") || c.startsWith("dev.architectury.") || c.startsWith("com.newuniverse.nusmp.blackclover.GrimoireGuard")
                || c.startsWith("io.github.manasmods.manascore.") && !c.toLowerCase(java.util.Locale.ROOT).contains("command");
    }

    /** True when this mod's own code teaches the skill, or a Tensura / ManasCore command (those need an operator). {@code stack}: class names, the innermost first. */
    static boolean given(Stream<String> stack) {
        String[] outside = stack.filter(c -> !plumbing(c)).limit(6).toArray(String[]::new);
        if (outside.length > 0 && outside[0].startsWith("com.newuniverse.nusmp.")) return true;
        for (String c : outside) if (c.startsWith("io.github.manasmods.") && c.contains(".command.")) return true;
        return false;
    }
}
