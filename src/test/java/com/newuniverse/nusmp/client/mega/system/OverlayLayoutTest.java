package com.newuniverse.nusmp.client.mega.system;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.function.ToIntFunction;

import static org.junit.jupiter.api.Assertions.*;

/** Why: the pop-up lines are checked as arithmetic over the marks they are drawn from: they slide in, type, stack, stay in their space and are gone when their life is over. */
class OverlayLayoutTest {
    private static final ToIntFunction<String> SIX = s -> s.length() * 6;

    // ---------------------------------------------------------------- toasts
    private static List<OverlayLayout.ToastView> toasts(float... ages) {
        List<OverlayLayout.ToastView> l = new ArrayList<>();
        for (float a : ages) l.add(new OverlayLayout.ToastView("[DUNGEON]", "WAVE CLEARED", 1, a));
        return l;
    }

    @Test void aToastSlidesInFromTheLeftTypesAndIsGoneWhenItsLifeIsOver() {
        OverlayLayout lay = new OverlayLayout(SIX);
        assertTrue(lay.toasts(toasts(0f), 6, 20).isEmpty(), "at age 0 nothing is visible yet");
        List<Op> early = lay.toasts(toasts(1f), 6, 20);
        Op.Fill box = (Op.Fill) early.get(0);
        assertTrue(box.x1() < 6, "a new toast is still left of its place");
        List<Op> settled = lay.toasts(toasts(40f), 6, 20);
        assertEquals(6, ((Op.Fill) settled.get(0)).x1(), "a settled toast rests at its place");
        int typedEarly = typedLength(lay.toasts(toasts(8f), 6, 20)), typedLate = typedLength(settled);
        assertTrue(typedEarly < typedLate, "the text is typed out over time");
        assertEquals("[DUNGEON] WAVE CLEARED".length(), typedLate);
        assertTrue(lay.toasts(toasts(OverlayStyle.TOAST_H + ToastTimeline.LIFE_TICKS), 6, 20).isEmpty(), "a toast is gone when its life is over");
        float near = ToastTimeline.LIFE_TICKS - 4f;
        int a1 = ((Op.Fill) lay.toasts(toasts(40f), 6, 20).get(0)).argb() >>> 24, a2 = ((Op.Fill) lay.toasts(toasts(near), 6, 20).get(0)).argb() >>> 24;
        assertTrue(a2 < a1, "a toast fades before it goes");
    }

    private static int typedLength(List<Op> ops) {
        int n = 0;
        for (Op op : ops) if (op instanceof Op.Text t) n += t.text().length() + (n > 0 ? 1 : 0);
        return n;
    }

    @Test void toastsStackBelowEachOtherAndOnlyThreeAreShown() {
        OverlayLayout lay = new OverlayLayout(SIX);
        List<Op> ops = lay.toasts(toasts(40f, 40f, 40f, 40f, 40f), 6, 20);
        List<Integer> tops = new ArrayList<>();
        for (Op op : ops) if (op instanceof Op.Fill f && f.x2() - f.x1() > 50 && f.y2() - f.y1() == OverlayStyle.TOAST_H) tops.add(f.y1());
        assertEquals(List.of(20, 20 + OverlayStyle.TOAST_H + OverlayStyle.TOAST_GAP, 20 + 2 * (OverlayStyle.TOAST_H + OverlayStyle.TOAST_GAP)), tops);
    }

    @Test void noToastReachesIntoTheWindowBesideIt() {
        OverlayLayout lay = new OverlayLayout(SIX);
        for (String said : List.of("Hi", "Squad: 5: tank, melee, ranged, flanker, support", "x".repeat(90))) for (int end : new int[]{241, 330})
            for (Op op : lay.toasts(List.of(new OverlayLayout.ToastView("[DUNGEON]", said, 1, 60f)), 6, 20, end)) {
                if (op instanceof Op.Fill f) assertTrue(f.x2() <= end, said + " " + f);
                if (op instanceof Op.Text t) assertTrue(t.x() + 6 * t.text().length() <= end, said + " " + t);
            }
    }

    @Test void eachKindOfToastHasItsOwnAccent() {
        java.util.Set<Integer> accents = new java.util.HashSet<>();
        for (int k = 0; k <= 4; k++) accents.add(OverlayStyle.toastAccent(k));
        assertEquals(5, accents.size());
        assertEquals(OverlayStyle.CYAN, OverlayStyle.toastAccent(99), "an unknown kind is plain information");
        assertEquals(OverlayStyle.TEXT, OverlayStyle.toastText(-3));
    }

    @Test void theColourTablesAreMonotoneAndTotal() {
        assertEquals(0x7CFFB0, OverlayStyle.threatColour(1));
        assertEquals(0xFF5A5A, OverlayStyle.threatColour(500));
        assertNotEquals(OverlayStyle.threatColour(5), OverlayStyle.threatColour(6));
        assertEquals(OverlayStyle.RED, OverlayStyle.clockColour(100));
        assertEquals(OverlayStyle.AMBER, OverlayStyle.clockColour(40 * 20));
        assertEquals(OverlayStyle.CYAN_BRIGHT, OverlayStyle.clockColour(200 * 20));
        assertEquals(OverlayStyle.GOLD, OverlayStyle.roadColour(1));
        assertEquals(OverlayStyle.VIOLET, OverlayStyle.roadColour(2));
    }
}
