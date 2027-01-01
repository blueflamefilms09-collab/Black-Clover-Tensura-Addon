package com.newuniverse.nusmp.hall;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Who waits in the hall of a vault, and which pedestal a stand means. */
class HallRulesTest {
    @Test void everyHostComesAboutEquallyOften() {
        int[] n = new int[HallRules.HOSTS]; for (long s = 0; s < 4000; s++) { assertEquals(HallRules.host(s * 7919), HallRules.host(s * 7919)); n[HallRules.host(s * 7919)]++; }
        for (int i : n) assertTrue(i > 850 && i < 1150, java.util.Arrays.toString(n));
    }

    @Test void aStandMeansTheRelicNotThePlace() {
        List<String> shown = List.of("a", "b"), now = List.of("", "a", "b");
        assertEquals(1, HallRules.slot(shown, 0, now)); assertEquals(2, HallRules.slot(shown, 1, now));
        assertEquals(-1, HallRules.slot(shown, 2, now)); assertEquals(-1, HallRules.slot(shown, -1, now)); assertEquals(-1, HallRules.slot(shown, 1, List.of("", "a", "")), "somebody took it"); assertEquals(-1, HallRules.slot(List.of(""), 0, now));
    }
}
