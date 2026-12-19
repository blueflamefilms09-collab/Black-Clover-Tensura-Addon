package com.newuniverse.nusmp.skill;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

class NarutoArtsTest {
    @Test void threeArtsWithBoundedNumbers() {
        assertEquals(5, NarutoArts.COUNT);
        assertEquals(NarutoArts.COUNT, NarutoArts.NAMES.length);
        assertTrue(NarutoArts.MAX_CLONES >= 1 && NarutoArts.MAX_CLONES <= 4);
        assertTrue(NarutoArts.MARK_CAP <= 24);
        assertTrue(NarutoArts.CHIDORI_REST >= 200 && NarutoArts.CLONE_TICKS <= 1200);
        assertTrue(NarutoArts.COPY_EFFECTS <= 6 && NarutoArts.COPY_CAP <= 8 && NarutoArts.COPY_TICKS <= 2400);
        assertTrue(NarutoArts.TSUKUYOMI_REST >= 1200 && NarutoArts.TSUKUYOMI_TICKS <= 200);
    }
}
