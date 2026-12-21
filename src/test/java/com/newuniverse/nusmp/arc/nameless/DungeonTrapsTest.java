package com.newuniverse.nusmp.arc.nameless;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class DungeonTrapsTest {
    @Test void markersAreDistinctAndRoundTrip() {
        Set<String> seen = new HashSet<>();
        for (DungeonTraps.Kind k : DungeonTraps.Kind.values()) {
            assertTrue(seen.add(k.block()), "two traps share a marker");
            assertEquals(k, DungeonTraps.kindOf(k.block()));
        }
        assertNull(DungeonTraps.kindOf("minecraft:stone"));
    }

    @Test void theTeleportTrapLandsInTheHall() {
        int[] corridor = DungeonPlan.centre(10, "trap_corridor"), hall = DungeonPlan.centre(10, "hall");
        assertEquals(hall[0], corridor[0] + DungeonTraps.TELEPORT_OFFSET[0]);
        assertEquals(hall[1], corridor[1] + DungeonTraps.TELEPORT_OFFSET[2]);
        assertEquals(DungeonPlan.Part.AIR, DungeonPlan.partAt(10, hall[0], 0, hall[1]));
    }

    @Test void trapRoomsExistAndCostIsBounded() {
        for (int f : new int[]{3, 5, 7}) assertNotNull(DungeonPlan.centre(f, "gallery"), "floor " + f);
        assertNotNull(DungeonPlan.centre(10, "trap_corridor"));
        assertEquals(9, DungeonTraps.patch().length);
        assertTrue(DungeonTraps.PIT_DEPTH >= 3 && DungeonTraps.PIT_DEPTH <= 6, "a few hearts of fall damage, never lethal at full health");
        assertTrue(DungeonTraps.mayQueue(0, false));
        assertFalse(DungeonTraps.mayQueue(0, true));
        assertFalse(DungeonTraps.mayQueue(DungeonTraps.MAX_PENDING, false));
    }

    @Test void wavesAreBoundedAndTheirRoomsExist() {
        int total = 0;
        for (int w = 0; w < DungeonTraps.WAVE_COUNT; w++) total += DungeonTraps.waveSize(w);
        assertEquals(15, total);
        assertTrue(DungeonTraps.WAVE_REST > DungeonTraps.WAVE_COUNT * DungeonTraps.WAVE_GAP, "a room rests longer than its waves last");
        assertNotNull(DungeonPlan.centre(1, "monster_hall"));
        for (int f = 1; f <= 10; f++) if (DungeonPlan.safeRoom(f) != null) assertNotNull(DungeonPlan.centre(f, DungeonPlan.safeRoom(f)), "floor " + f);
    }
}
