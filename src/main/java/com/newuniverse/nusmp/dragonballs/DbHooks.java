package com.newuniverse.nusmp.dragonballs;

import net.minecraft.server.level.ServerPlayer;

import java.util.function.Predicate;

/**
 * Why: the 'turn me into a Saiyan' wish must not depend on how the Saiyan race is built (another worker owns it). The wish only calls this one hook: it returns true when the player became a Saiyan and
 * false when that was not possible (already one, race missing, switch off). {@link DbSaiyanBridge} fills it at start-up; a test or a build without the Saiyan code can leave the default, which refuses.
 */
public final class DbHooks {
    private DbHooks() {}

    public static volatile Predicate<ServerPlayer> makeSaiyan = p -> false;

    /** A Saiyan's other path: given the wish's words (or a race id), returns the new step's name, or null if this is not a branch change. */
    public static volatile java.util.function.BiFunction<ServerPlayer, String, String> switchBranch = (p, text) -> null;

    /** The paths a Saiyan can wish for ("" = none yet), null for anybody else; and whether a sentence without the word "saiyan" names one. */
    public static volatile java.util.function.Function<ServerPlayer, String> paths = p -> null;
    public static volatile Predicate<String> namesPath = text -> false;

    /** True for a race id the race wish must refuse (a Saiyan step that is earned by deeds). */
    public static volatile Predicate<String> earnedRace = id -> false;
}
