package com.newuniverse.nusmp.labyrinth.mega.party;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** When a floor of the one shared dungeon is fresh again (7.50.0). */
class FloorRenewalTest {
    @Test
    void aFloorIsDueAfterItsMinutes() {
        assertTrue(FloorRenewal.due(0, 5_000, 30), "never recorded: an old world's floor");
        assertFalse(FloorRenewal.due(1_000, 1_020, 30));
        assertFalse(FloorRenewal.due(1_000, 1_000 + 30 * 1200 - 1, 30));
        assertTrue(FloorRenewal.due(1_000, 1_000 + 30 * 1200, 30));
        assertTrue(FloorRenewal.due(9_000, 100, 30), "the clock was set back");
        assertFalse(FloorRenewal.due(0, 5_000, 0), "0 minutes = never");
    }

    @Test
    void prizesAreFoundInTheList() {
        assertFalse(FloorRenewal.has(new int[0], 3));
        assertTrue(FloorRenewal.has(new int[] {1, 3}, 3));
    }
}
