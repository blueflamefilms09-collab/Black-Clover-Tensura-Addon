package com.newuniverse.nusmp.elf.palace;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PalacePlanTest {
    @Test void elevenRoomsTwentyTwoPaths() {
        assertEquals(11, PalacePlan.ROOMS.size());
        assertEquals(22, PalacePlan.PATHS.length);
        assertEquals(PalacePlan.base().tubes().size(), PalacePlan.PATHS.length);
        assertEquals(PalacePlan.DAAT_PATHS.length, PalacePlan.daat().tubes().size());
    }

    @Test void budgetsAndBounds() {
        for (var b : new PalacePlan.Built[]{PalacePlan.base(), PalacePlan.daat()}) {
            assertTrue(b.cells() <= PalacePlan.MAX_CELLS, "cells " + b.cells());
            for (var l : b.layers()) for (long c : l.cells()) {
                int y = PalacePlan.y(c);
                assertTrue(y >= 0 && y < 384, "y " + y);
            }
        }
    }

    @Test void roomsInsideHeightAndTubesJoinRooms() {
        for (var r : PalacePlan.ROOMS) assertTrue(r.floorY() > 5 && r.y() + PalacePlan.OUTER < 384, r.name());
        for (var t : PalacePlan.base().tubes()) { assertNotEquals(t.a(), t.b()); assertTrue(t.a() >= 0 && t.b() < PalacePlan.ROOMS.size()); }
    }

    @Test void packRoundTrips() {
        long c = PalacePlan.pack(-37, 200, 19);
        assertEquals(-37, PalacePlan.x(c)); assertEquals(200, PalacePlan.y(c)); assertEquals(19, PalacePlan.z(c));
    }
}
