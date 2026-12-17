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

    @org.junit.jupiter.api.Test
    void draggingTheThumbMovesTheViewAndClamps() {
        UiScroll u = new UiScroll();
        // content 400, view 100: thumb 25 high, span 75
        assertEquals(0, UiScroll.offsetFor(0, 400, 100));
        assertEquals(300, UiScroll.offsetFor(75, 400, 100));
        assertEquals(300, UiScroll.offsetFor(500, 400, 100));
        assertEquals(0, UiScroll.offsetFor(-40, 400, 100));
        assertEquals(0, UiScroll.offsetFor(10, 90, 100));
        assertTrue(u.press(100, 10, 100, 0, 100, 400));            // on the thumb
        assertTrue(u.drag(60, 0, 100, 400));
        assertTrue(u.offset() > 100 && u.offset() < 300);
        assertTrue(u.release());
        assertFalse(u.drag(90, 0, 100, 400));                      // released: no more dragging
        assertFalse(u.press(10, 10, 100, 0, 100, 400));            // far from the bar
        assertFalse(u.press(100, 10, 100, 0, 100, 50));            // content fits: no bar
    }
}
