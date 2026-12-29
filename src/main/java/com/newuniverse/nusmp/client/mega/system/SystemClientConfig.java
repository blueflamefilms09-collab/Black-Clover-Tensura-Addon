package com.newuniverse.nusmp.client.mega.system;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Why: whether the dungeon's pop-up lines and floor report show is a taste, so it is a CLIENT config ({@code anime_multiverse/labyrinth-mega-system-client.toml}, section {@code [system]}).
 * Every reader answers its default while the config is not loaded yet. The keys of the removed window (7.90.0) drop out of old files by themselves.
 */
public final class SystemClientConfig {
    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.BooleanValue TOASTS, FLOOR_CARD;
    public static final ModConfigSpec.DoubleValue ALPHA;
    public static final ModConfigSpec.IntValue FLOOR_CARD_SECONDS;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        b.push("system");
        ALPHA = b.comment("How opaque the floor report is (0.1 to 1.0).")
                .defineInRange("alpha", 0.67, 0.1, 1.0);
        TOASTS = b.comment("Show the pop-up lines that slide in from the left in the dungeon (a wave, a lock, a rift, a shadow).")
                .define("toasts", true);
        FLOOR_CARD = b.comment("Show the floor report on every arrival: which floor this is, its theme and the mechanics in effect (what each does and how to beat it). "
                        + "false = it is not shown by itself; the floor report key (Controls > Multiverse: Dungeon) and /dungeon floor still show it.")
                .define("floorCard", true);
        FLOOR_CARD_SECONDS = b.comment("How many seconds the floor report stays on screen after an arrival (a report you asked for stays longer, a mid-floor update shorter).")
                .defineInRange("floorCardSeconds", 14, 3, 60);
        b.pop();
        SPEC = b.build();
    }

    private SystemClientConfig() {}

    public static boolean toasts() { return bool(TOASTS, true); }

    /** Is the floor report shown by itself on an arrival? */
    public static boolean floorCard() { return bool(FLOOR_CARD, true); }

    /** Seconds the floor report stays up after an arrival (3..60). */
    public static int floorCardSeconds() {
        try { return Math.max(3, Math.min(60, FLOOR_CARD_SECONDS.get())); } catch (IllegalStateException notLoaded) { return 14; }
    }

    /** The report's opacity, 0.1..1.0. */
    public static float alpha() {
        try { return (float) Math.max(0.1, Math.min(1.0, ALPHA.get())); } catch (IllegalStateException notLoaded) { return 0.67f; }
    }

    private static boolean bool(ModConfigSpec.BooleanValue v, boolean fallback) {
        try { return v.get(); } catch (IllegalStateException notLoaded) { return fallback; }
    }
}
