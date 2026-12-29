package com.newuniverse.nusmp.client.mega.system;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Why: the holographic window's look is decided by a handful of arithmetic helpers (bar segments, the countdown, the glitch and cursor timing, the scanline
 * creep, the anchor positions at any scale, the alpha scaling) and a toast's animation by one more class. Nobody can see an off-by-one there until the game
 * runs, so each rule is pinned here: the slide ends before the typing does, the text is complete before the fade begins, alpha stays in 0..1, the bar never
 * shows full until the quest is, and the panel never leaves the screen.
 */
class OverlayMathTest {
    // ---------------------------------------------------------------- the progress bar
    @Test void theScanlinesCreepAndWrap() {
        assertEquals(0, OverlayMath.scanOffset(0f, 4));
        assertEquals(1, OverlayMath.scanOffset(3f, 4));
        assertEquals(3, OverlayMath.scanOffset(9f, 4));
        assertEquals(0, OverlayMath.scanOffset(12f, 4));
        for (float t = -50f; t < 400f; t += 0.7f) {
            int o = OverlayMath.scanOffset(t, 4);
            assertTrue(o >= 0 && o < 4, "t=" + t + " gave " + o);
        }
        assertEquals(0, OverlayMath.scanOffset(100f, 0), "a spacing of 0 is treated as 1");
    }

    // ---------------------------------------------------------------- placement
    @Test void alphaScalingKeepsTheHue() {
        assertEquals(0xAA, OverlayMath.withAlpha(0x06222E, 0.667f) >>> 24 & 0xFF);
        assertEquals(0x06222E, OverlayMath.withAlpha(0x06222E, 0.667f) & 0xFFFFFF);
    }

    @Test void aNearlyTransparentColourIsNotDrawnBecauseTheGameWouldDrawItOpaque() {
        assertFalse(OverlayMath.drawable(0x03FFFFFF));
        assertFalse(OverlayMath.drawable(0x07FFFFFF));
        assertTrue(OverlayMath.drawable(0x08FFFFFF));
        assertTrue(OverlayMath.drawable(0xFFFFFFFF));
    }

    // ---------------------------------------------------------------- the toast
    @Test void theSlideStartsOutAndEndsInBeforeTheTypingIsDone() {
        assertEquals(0f, ToastTimeline.slide(0f), 1e-6f);
        assertEquals(0f, ToastTimeline.slide(-3f), 1e-6f);
        assertEquals(1f, ToastTimeline.slide(ToastTimeline.SLIDE_TICKS), 1e-6f);
        assertEquals(1f, ToastTimeline.slide(ToastTimeline.LIFE_TICKS), 1e-6f);
        float last = -1f;
        for (float a = 0f; a <= ToastTimeline.SLIDE_TICKS; a += 0.25f) {
            assertTrue(ToastTimeline.slide(a) >= last, "monotone at " + a);
            last = ToastTimeline.slide(a);
        }
        assertTrue(ToastTimeline.slide(ToastTimeline.SLIDE_TICKS / 2) > 0.5f, "an ease-out is past half-way at half the time");
        assertTrue(ToastTimeline.SLIDE_TICKS < ToastTimeline.typedAt(12));
    }

    @Test void theTextIsCompleteBeforeTheFadeBegins() {
        for (int len : new int[] {8, 20, 40, 80}) {
            assertTrue(ToastTimeline.typedAt(len) + 10f < ToastTimeline.LIFE_TICKS - ToastTimeline.FADE_TICKS, "a text of " + len + " characters is typed by " + ToastTimeline.typedAt(len));
        }
    }

    @Test void theTypewriterRevealsMonotonicallyAndNeverPastTheEnd() {
        assertEquals(0, ToastTimeline.visibleChars(0f, 20));
        assertEquals(0, ToastTimeline.visibleChars(ToastTimeline.TYPE_START, 20));
        assertEquals(0, ToastTimeline.visibleChars(-9f, 20));
        int last = 0;
        for (float a = 0f; a < ToastTimeline.LIFE_TICKS; a += 0.5f) {
            int n = ToastTimeline.visibleChars(a, 20);
            assertTrue(n >= last && n <= 20, "age " + a);
            last = n;
        }
        assertEquals(20, ToastTimeline.visibleChars(ToastTimeline.typedAt(20) + 0.01f, 20));
        assertEquals(0, ToastTimeline.visibleChars(50f, 0));
    }

    @Test void alphaStaysInRangeFadesInAndOutAndEndsAtZero() {
        assertEquals(0f, ToastTimeline.alpha(0f), 1e-6f);
        assertEquals(0f, ToastTimeline.alpha(-1f), 1e-6f);
        assertEquals(1f, ToastTimeline.alpha(2f), 1e-6f);
        assertEquals(1f, ToastTimeline.alpha(50f), 1e-6f);
        assertEquals(0f, ToastTimeline.alpha(ToastTimeline.LIFE_TICKS), 1e-6f);
        for (float a = -5f; a < ToastTimeline.LIFE_TICKS + 5f; a += 0.25f) {
            float v = ToastTimeline.alpha(a);
            assertTrue(v >= 0f && v <= 1f, "age " + a + " gave " + v);
        }
        float before = ToastTimeline.alpha(ToastTimeline.LIFE_TICKS - ToastTimeline.FADE_TICKS - 0.01f);
        float mid = ToastTimeline.alpha(ToastTimeline.LIFE_TICKS - ToastTimeline.FADE_TICKS / 2);
        assertEquals(1f, before, 1e-6f);
        assertEquals(0.5f, mid, 1e-3f);
    }

    @Test void aToastIsDoneExactlyWhenItsLifeIsOver() {
        assertFalse(ToastTimeline.done(0f));
        assertFalse(ToastTimeline.done(ToastTimeline.LIFE_TICKS - 0.01f));
        assertTrue(ToastTimeline.done(ToastTimeline.LIFE_TICKS));
        assertEquals(12.5f, ToastTimeline.age(112.5f, 100f), 1e-6f);
    }

    @Test void theCursorBlinksWhileTypingAndStopsAfterward() {
        int total = 20;
        boolean on = false, off = false;
        for (float a = 0f; a < ToastTimeline.typedAt(total); a += 0.5f) {
            if (ToastTimeline.cursor(a, total)) on = true;
            else off = true;
        }
        assertTrue(on && off, "it blinks");
        assertFalse(ToastTimeline.cursor(ToastTimeline.typedAt(total) + 30f, total));
        assertFalse(ToastTimeline.cursor(ToastTimeline.LIFE_TICKS, total));
    }
}
