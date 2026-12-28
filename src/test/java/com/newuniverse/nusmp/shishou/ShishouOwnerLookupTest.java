package com.newuniverse.nusmp.shishou;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The thrown sword must find its wielder on its first tick: "never looked" used to overflow and he hung in the air for good. */
class ShishouOwnerLookupTest {
    @Test
    void theFirstLookIsAlwaysDue() {
        for (long now : new long[]{0L, 1L, 19L, 24_000L, 5_000_000_000L}) assertTrue(ShishouRules.ownerLookupDue(now, ShishouRules.NEVER), "at " + now);
    }

    @Test
    void afterThatOnceASecond() {
        assertFalse(ShishouRules.ownerLookupDue(119L, 100L));
        assertTrue(ShishouRules.ownerLookupDue(120L, 100L));
        assertFalse(ShishouRules.ownerLookupDue(100L, 12_100L), "a pinned stand-in is not looked up");
    }
}
