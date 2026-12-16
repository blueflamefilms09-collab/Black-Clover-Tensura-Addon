package com.newuniverse.nusmp.shishou;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ShishouEventTest {
    private static final long D = ShishouEvent.DAY;

    @Test void notBeforeTheSeventhDay() {
        assertFalse(ShishouEvent.due(true, false, 6 * D + 10, 0, 7));
        assertTrue(ShishouEvent.due(true, false, 7 * D + 10, 0, 7));
    }
    @Test void onlyAtDawnAndOnlyOnce() {
        assertFalse(ShishouEvent.due(true, false, 8 * D + 5000, 0, 7), "not at midday");
        assertFalse(ShishouEvent.due(true, true, 8 * D + 10, 0, 7), "already done");
        assertFalse(ShishouEvent.due(false, false, 8 * D + 10, 0, 7), "setting off");
    }
    @Test void aRecentWielderBlocksIt() {
        assertFalse(ShishouEvent.due(true, false, 20 * D + 10, 20 * D - 3 * D, 7), "wielder here 3 days ago");
        assertTrue(ShishouEvent.due(true, false, 40 * D + 10, 20 * D, 7), "wielder gone for 20 days");
        assertTrue(ShishouEvent.due(true, false, 40 * D + 10, 0, 7), "never had a wielder");
    }
    @Test void dayIsWorldAge() { assertEquals(7, ShishouEvent.day(7 * D + 23_999)); assertEquals(0, ShishouEvent.day(-5)); }
}
