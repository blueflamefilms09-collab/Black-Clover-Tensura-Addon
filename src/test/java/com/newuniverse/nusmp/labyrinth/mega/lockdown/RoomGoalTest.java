package com.newuniverse.nusmp.labyrinth.mega.lockdown;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Why: which goal a room has must never change between two looks, every goal must turn up, and the setting and the floor's marked elite must win over the draw. */
class RoomGoalTest {
    @Test
    void everyGoalTurnsUpInItsShare() {
        int[] n = new int[RoomGoal.values().length];
        for (int room = 0; room < 20_000; room++) {
            RoomGoal g = RoomGoal.pick(42L, room, RoomGoal.SHARE, false);
            assertEquals(g, RoomGoal.pick(42L, room, RoomGoal.SHARE, false));
            n[g.ordinal()]++;
        }
        assertEquals(0.40, n[0] / 20_000.0, 0.02);
        for (int i = 1; i < n.length; i++) assertEquals(0.15, n[i] / 20_000.0, 0.02, RoomGoal.values()[i].id());
    }

    @Test
    void theSettingAndTheMarkedEliteKeepTheWaves() {
        for (int room = 0; room < 200; room++) {
            assertEquals(RoomGoal.WAVES, RoomGoal.pick(7L, room, 0.0, false));
            assertEquals(RoomGoal.WAVES, RoomGoal.pick(7L, room, RoomGoal.ALWAYS, true));
            assertNotEquals(RoomGoal.WAVES, RoomGoal.pick(7L, room, RoomGoal.ALWAYS, false));
        }
    }

    @Test
    void namesAndTheCircle() {
        for (RoomGoal g : RoomGoal.values()) {
            assertEquals(g, RoomGoal.byName(g.id()));
            assertNotNull(LockdownText.all().get(LockdownText.goal(g)));
            assertNotNull(LockdownText.all().get(LockdownText.goalToast(g)));
        }
        assertEquals(RoomGoal.WAVES, RoomGoal.byName("nonsense"));
        assertTrue(RoomGoal.inCircle(0, 0, 4, 0));
        assertFalse(RoomGoal.inCircle(0, 0, 3, 3));
    }
}
