package com.newuniverse.nusmp.blackclover;

import java.util.stream.Stream;

/** Who is teaching a grimoire skill, read from the call stack (pure, unit tested). See {@link GrimoireGuard#onUnlock}. */
public final class GrimoireGuardRules {
    private GrimoireGuardRules() {}

    private static final ThreadLocal<String> TEACHING = new ThreadLocal<>();

    /** 7.93.1: this mod's own gift is marked while it is made. The call stack alone failed in large packs where another mod's code sits between us and the skill API. */
    static boolean teach(String id, java.util.function.BooleanSupplier learn) {
        String before = TEACHING.get();
        TEACHING.set(id);
        try { return learn.getAsBoolean(); } finally { if (before == null) TEACHING.remove(); else TEACHING.set(before); }
    }

    static boolean teaching(String id) { return id.equals(TEACHING.get()); }

    static boolean ours(String namespace, String path) { return namespace.equals("anime_multiverse") && (path.startsWith("grimoire") || path.startsWith("book_") || path.startsWith("page_") || path.equals("forbidden_magic")); }

    /** 7.59.0: the My Hero Academia quirks that cannot be stolen or copied (the owner's design: One For All has one holder, Half-Cold Half-Hot is not for stealing). */
    static boolean quirk(String namespace, String path) { return namespace.equals("anime_multiverse") && (path.startsWith("one_for_all") || path.equals("last_embers") || path.equals("half_cold_half_hot")); }

    /** The plumbing between the teacher and the event: the skill API, the guard itself, and the event bus with what it is built on (its listeners are called through Guava's AbstractInvocationHandler). */
    private static boolean plumbing(String c) {
        return c.startsWith("java.") || c.startsWith("com.google.") || c.contains("$Proxy") || c.startsWith("jdk.") || c.startsWith("dev.architectury.") || c.startsWith("com.newuniverse.nusmp.blackclover.GrimoireGuard")
                || c.startsWith("io.github.manasmods.manascore.") && !c.toLowerCase(java.util.Locale.ROOT).contains("command");
    }

    /** 7.57.0: a race brings its own skills when a player becomes it (ManasCore / Tensura race code). {@code stack}: class names. */
    static boolean byRace(Stream<String> stack) { return stack.limit(48).anyMatch(c -> c.startsWith("io.github.manasmods.") && c.contains(".race.")); }

    /** True when this mod's own code teaches the skill, or a Tensura / ManasCore command (those need an operator). {@code stack}: class names, the innermost first. */
    static boolean given(Stream<String> stack) {
        String[] outside = outside(stack);
        if (outside.length > 0 && outside[0].startsWith("com.newuniverse.nusmp.")) return true;
        for (String c : outside) if (c.startsWith("io.github.manasmods.") && c.contains(".command.")) return true;
        return false;
    }

    /** True when this mod's own code teaches the skill. */
    static boolean taughtHere(Stream<String> stack) { String[] outside = outside(stack); return outside.length > 0 && outside[0].startsWith("com.newuniverse.nusmp."); }

    /** The first classes that are not plumbing, the innermost first. */
    private static String[] outside(Stream<String> stack) {
        String[] all = stack.limit(48).toArray(String[]::new);
        int api = 0;                                                                        // whatever stands above the skill API only carries the event
        for (int i = 0; i < all.length && api == 0; i++) if (all[i].startsWith("io.github.manasmods.manascore.")) api = i;
        return java.util.Arrays.stream(all, api, all.length).filter(c -> !plumbing(c)).limit(6).toArray(String[]::new);
    }
}
