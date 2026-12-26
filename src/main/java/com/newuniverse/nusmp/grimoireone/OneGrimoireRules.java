package com.newuniverse.nusmp.grimoireone;

import java.util.function.IntUnaryOperator;

/** The mode wheel of the one Grimoire skill (no Minecraft class, unit tested): the open book's pages, then "Next book" when there is more than one book. */
public final class OneGrimoireRules {
    private OneGrimoireRules() {}

    /** @param bookNext the open book's own next/previous usable page (same direction), which wraps around inside the book */
    public static int next(int mode, int pages, boolean moreBooks, boolean reverse, IntUnaryOperator bookNext) {
        if (!moreBooks) return bookNext.applyAsInt(mode >= 0 && mode < pages ? mode : 0);
        if (mode < 0 || mode >= pages) return reverse ? bookNext.applyAsInt(0) : 0;
        int k = bookNext.applyAsInt(mode);
        return (reverse ? k >= mode : k <= mode) ? pages : k;      // the book wrapped around: stop on "Next book" first
    }
}
