package com.newuniverse.nusmp.arc.nameless;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DungeonPlanTest {
    @Test void tenFloorsWithOccupants() {
        assertEquals(10, DungeonPlan.floors());
        for (int f = 1; f <= 10; f++) assertNotNull(DungeonPlan.occupant(f), "floor " + f);
        assertEquals("legendary_skeleton", DungeonPlan.occupant(9));
        assertEquals(26, DungeonPlan.height(10));
    }

    @Test void slabCeilingAndAirInsideARoom() {
        int[] c = DungeonPlan.centre(2, "boss_room");
        assertNotNull(c);
        assertEquals(DungeonPlan.Part.FLOOR, DungeonPlan.partAt(2, c[0], -1, c[1]));
        assertEquals(DungeonPlan.Part.AIR, DungeonPlan.partAt(2, c[0], 0, c[1]));
        assertEquals(DungeonPlan.Part.AIR, DungeonPlan.partAt(2, c[0], DungeonPlan.height(2) - 1, c[1]));
        assertEquals(DungeonPlan.Part.CEILING, DungeonPlan.partAt(2, c[0], DungeonPlan.height(2), c[1]));
        assertEquals(DungeonPlan.Part.NONE, DungeonPlan.partAt(2, c[0], DungeonPlan.height(2) + 1, c[1]));
        assertEquals(DungeonPlan.Part.NONE, DungeonPlan.partAt(2, 500, 0, 500));
    }

    @Test void rimIsWallAndDoorsOpenOnlyLow() {
        // floor 1: gallery -20..20 x -32..-22; its first column x=-20 is a wall, the door at (-20,-27) opens three high
        assertEquals(DungeonPlan.Part.WALL, DungeonPlan.partAt(1, -20, 0, -31));
        assertEquals(DungeonPlan.Part.DOOR, DungeonPlan.partAt(1, -20, 0, -27));
        assertEquals(DungeonPlan.Part.DOOR, DungeonPlan.partAt(1, -21, 2, -26));
        assertEquals(DungeonPlan.Part.WALL, DungeonPlan.partAt(1, -20, 3, -27));
    }

    @Test void hallIsRoundOnFloorTen() {
        assertEquals(DungeonPlan.Part.AIR, DungeonPlan.partAt(10, 0, 5, 0));
        assertEquals(DungeonPlan.Part.NONE, DungeonPlan.partAt(10, -25, 5, 25), "a rectangle corner outside the circle is not part of the hall");
        assertEquals(DungeonPlan.Part.WALL, DungeonPlan.partAt(10, 0, 5, 25));
    }

    @Test void costIsBoundedAndFloorsFitTheBox() {
        for (int f = 1; f <= 10; f++) {
            long n = DungeonPlan.cellCount(f);
            assertTrue(n > 1000 && n < 200_000, "floor " + f + ": " + n);
            int[] bb = DungeonPlan.bounds(f);
            assertTrue(bb[2] - bb[0] <= 100 && bb[3] - bb[1] <= 100, "floor " + f);
        }
    }

    @Test void safeRoomsAndThemes() {
        assertEquals("store", DungeonPlan.safeRoom(4));
        assertEquals("camp", DungeonPlan.safeRoom(9));
        assertNull(DungeonPlan.safeRoom(3));
        for (int f = 1; f <= 10; f++) for (String role : new String[]{"floor", "wall", "ceiling", "accent"}) assertTrue(DungeonBuilder.blockId(DungeonPlan.theme(f), role).startsWith("minecraft:"));
    }

    @Test void ladderShaftsJoinTheFloors() {
        int[] out = DungeonPlan.centre(1, "stairs_out"), in = DungeonPlan.centre(2, "stairs_in");
        assertArrayEquals(out, in, "the stairs room of floor 2 is under the stairs room of floor 1");
        assertEquals(DungeonPlan.Part.AIR, DungeonPlan.partAt(1, out[0], -1, out[1]), "the slab is open at the shaft");
        assertEquals(DungeonPlan.Part.FLOOR, DungeonPlan.partAt(1, out[0] + 2, -1, out[1]));
        assertEquals(DungeonPlan.Part.AIR, DungeonPlan.partAt(2, in[0], DungeonPlan.height(2), in[1]), "the ceiling is open at the shaft");
        assertEquals(DungeonPlan.Part.CEILING, DungeonPlan.partAt(2, in[0] + 2, DungeonPlan.height(2), in[1]));
        assertEquals(12, DungeonPlan.shaftDepth(1));
        assertEquals(36, DungeonPlan.shaftDepth(9));
        assertEquals(0, DungeonPlan.shaftDepth(10));
        for (int f = 1; f < 10; f++) assertArrayEquals(DungeonPlan.centre(f, "stairs_out"), DungeonPlan.centre(f + 1, "stairs_in"), "floor " + f);
    }
}
