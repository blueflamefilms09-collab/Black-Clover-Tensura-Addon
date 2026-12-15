package com.newuniverse.nusmp.skill;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

class NarutoArtsTest {
    @Test void threeArtsWithBoundedNumbers() {
        assertEquals(3, NarutoArts.COUNT);
        assertEquals(NarutoArts.COUNT, NarutoArts.NAMES.length);
        assertTrue(NarutoArts.MAX_CLONES >= 1 && NarutoArts.MAX_CLONES <= 4);
        assertTrue(NarutoArts.MARK_CAP <= 24);
        assertTrue(NarutoArts.CHIDORI_REST >= 200 && NarutoArts.CLONE_TICKS <= 1200);
    }
}
