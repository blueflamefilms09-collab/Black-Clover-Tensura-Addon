package com.newuniverse.nusmp.labyrinth.entrance;

import com.newuniverse.nusmp.labyrinth.mega.entrance.EntrancePlan;
import org.junit.jupiter.api.Test;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Map;

import static com.newuniverse.nusmp.labyrinth.mega.entrance.EntrancePlan.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** 7.73.0: the landmark entrance: everyone can walk down and up again without jumping, nothing leaks in, and the gate lies whole at the bottom. */
class EntrancePlanTest {
    private static boolean open(int x, int y, int z) { byte b = at(x, y, z); return b == AIR || b == LIGHT || b == GATE || b == HEART || y >= 0 && b == NONE; }

    /** How high feet stand in this cell, in half blocks, or -1: a free cell on something solid, or on a slab; two free blocks over it. */
    private static int feet(int x, int y, int z) {
        byte b = at(x, y, z), under = at(x, y - 1, z);
        if (b == SLAB || b == BLACK_SLAB) return open(x, y + 1, z) && open(x, y + 2, z) ? 1 : -1;
        return open(x, y, z) && open(x, y + 1, z) && !open(x, y - 1, z) && under != SLAB && under != BLACK_SLAB && under != NONE ? 0 : -1;
    }

    @Test
    void thePlazaAndTheGateAreJoinedByAStairNobodyHasToJumpOn() {
        record Cell(int x, int y, int z) {}
        Map<Cell, Integer> seen = new HashMap<>();
        ArrayDeque<Cell> next = new ArrayDeque<>();
        Cell from = new Cell(BACK[0], BACK[1], BACK[2]);
        assertEquals(0, feet(from.x, from.y, from.z), "who comes home stands beside the gate");
        for (int y = 0; y < 2; y++) assertEquals(AIR, at(from.x, from.y + y, from.z), "plain air where players come home, not even a light");
        assertTrue(Math.hypot(from.x, from.z) > 8.2);
        seen.put(from, 0);
        next.add(from);
        while (!next.isEmpty()) {                                                    // only steps of half a block, from the bottom up
            Cell c = next.poll();
            for (int[] d : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) for (int dy = -1; dy <= 1; dy++) {
                Cell n = new Cell(c.x + d[0], c.y + dy, c.z + d[1]);
                int f = feet(n.x, n.y, n.z);
                if (f < 0 || !inBox(n.x, n.y, n.z) || Math.abs(2 * n.y + f - 2 * c.y - feet(c.x, c.y, c.z)) > 1 || seen.putIfAbsent(n, seen.get(c) + 1) != null) continue;
                next.add(n);
            }
        }
        Cell door = new Cell(DOOR[0], DOOR[1], DOOR[2]);
        assertTrue(seen.containsKey(door), "the plaza is reached from the gate; highest " + seen.keySet().stream().mapToInt(Cell::y).max());
        assertTrue(seen.get(door) < 240, seen.get(door) + " blocks to walk");
    }

    @Test
    void theShaftIsClosedAndTheGateIsWhole() {
        int gate = 0, hearts = 0;
        for (int x = -REACH; x <= REACH; x++) for (int z = -REACH; z <= REACH; z++) for (int y = BOTTOM; y <= TOP; y++) {
            byte b = at(x, y, z);
            if (b == GATE) gate++;
            if (b == HEART) hearts++;
            if (y >= -1 || !open(x, y, z)) continue;
            for (int[] d : new int[][]{{1, 0, 0}, {-1, 0, 0}, {0, 0, 1}, {0, 0, -1}, {0, -1, 0}}) assertTrue(at(x + d[0], y + d[1], z + d[2]) != NONE, "a hole at " + x + " " + y + " " + z);
        }
        assertEquals(1, hearts);
        assertEquals(144, gate);
        assertEquals(HEART, at(0, FLOOR, 0));
        for (int y = FLOOR + 1; y < 40; y++) assertEquals(AIR, at(0, y, 0), "a free fall down the middle");
    }

    @Test
    void whatIsHeldIsTheEntranceAndNotTheLandAroundIt() {
        assertTrue(holds(0, FLOOR, 0) && holds(0, 10, 0) && holds(30, 5, 0) && holds(0, 54, 16));
        assertFalse(holds(30, -5, 0));
        assertFalse(holds(40, 10, 40));
        assertFalse(holds(0, TOP + 1, 0));
    }
}
