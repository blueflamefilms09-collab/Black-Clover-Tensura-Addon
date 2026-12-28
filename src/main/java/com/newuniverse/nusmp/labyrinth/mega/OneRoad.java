package com.newuniverse.nusmp.labyrinth.mega;

import java.util.concurrent.Callable;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

/**
 * Why: the owner wants one giant dungeon instead of a Holy and an Abyssal road. The road that was the Holy one (floors +1 and up) is now THE road, and what used to be a road's flavour
 * (its monsters, bosses, hazards, music) is the FAMILY of a floor, which follows the floor's theme, so a floor's look and its monsters can never disagree. {@link Polarity} stays the word for both:
 * {@code Sector.polarity} is the road a floor stands on, {@code Sector.family()} is its flavour. The server config {@code floors.oneRoad} switches back to two roads. No Minecraft import.
 */
public final class OneRoad {
    private OneRoad() {}

    /** Off until the config hands itself in ({@code FloorsConfig}), so pure code and tests see two roads unless they ask for one. */
    private static volatile BooleanSupplier source = () -> false;

    public static void source(BooleanSupplier config) { source = config; }

    public static boolean on() { return source.getAsBoolean(); }

    /** The road a door leads to: the one road whatever the door says, or the door's own road while there are two. */
    public static Polarity road(Polarity door) { return door != null && on() ? Polarity.HOLY : door; }

    /** The family of a floor: its theme's own side; a theme of neither side changes with every ten floors. */
    public static Polarity family(RegionTheme theme, int decade) {
        return switch (theme.route()) {
            case HOLY -> Polarity.HOLY;
            case ABYSSAL -> Polarity.ABYSSAL;
            case ANY -> Math.floorMod(decade, 2) == 0 ? Polarity.HOLY : Polarity.ABYSSAL;
        };
    }

    /** Does the client show this floor as a holy one? Two roads: by the sign of the floor. One road: by its theme. */
    public static boolean looksHoly(String themeId, int floor) {
        return on() ? family(RegionTheme.fromId(themeId), (Math.abs(floor) - 1) / FloorMap.DEFAULT_PER_REGION) == Polarity.HOLY : floor > 0;
    }

    /** The floor number with the sign of a family: how bosses, loot and quests ask "a holy or an abyssal floor?" (floor 20 of the abyssal family is -20). */
    public static int signed(int floor, Polarity family) { return family == null ? floor : Math.abs(floor) * family.sign(); }

    /** Runs {@code body} with one road or two, whatever the config says. Self-tests only, on the server thread. */
    public static <T> T as(boolean one, Supplier<T> body) {
        try { return asChecked(one, body::get); } catch (RuntimeException e) { throw e; } catch (Exception e) { throw new IllegalStateException(e); }
    }

    /** {@link #as} for a body that may throw. */
    public static <T> T asChecked(boolean one, Callable<T> body) throws Exception {
        BooleanSupplier before = source;
        source = () -> one;
        try { return body.call(); } finally { source = before; }
    }
}
