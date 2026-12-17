package com.newuniverse.nusmp.client.ui;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UiScrollTest {
    @Test void clampKeepsOffsetInsideContent() {
        assertEquals(0, UiScroll.clamp(-5, 300, 100));
        assertEquals(200, UiScroll.clamp(999, 300, 100));
        assertEquals(0, UiScroll.clamp(50, 80, 100));
    }

    @Test void wheelMovesOneStepAndStopsAtEnds() {
        UiScroll s = new UiScroll();
        assertFalse(s.wheel(1, 300, 100));                       // already at the top
        assertTrue(s.wheel(-1, 300, 100));
        assertEquals(UiScroll.STEP, s.offset());
        assertFalse(new UiScroll().wheel(-1, 80, 100));          // content fits: nothing to scroll
    }

    @Test void thumbSpansTheTrack() {
        assertArrayEquals(new int[]{0, 100}, UiScroll.thumb(0, 90, 100));
        int[] end = UiScroll.thumb(200, 300, 100);
        assertEquals(100, end[0] + end[1]);
    }
}
