package com.newuniverse.nusmp.skill.avatarpath;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AvatarRecordsTest {
    @Test
    void ordersCycleAndReadBack() {
        var o = AvatarRecords.Order.FOLLOW;
        for (int i = 0; i < AvatarRecords.Order.values().length - 1; i++) {                 // a base is asked for from the menu, the key does not pass by it
            o = o.next();
            org.junit.jupiter.api.Assertions.assertNotEquals(AvatarRecords.Order.BASE, o);
        }
        org.junit.jupiter.api.Assertions.assertEquals(AvatarRecords.Order.FOLLOW, o);
        org.junit.jupiter.api.Assertions.assertEquals(AvatarRecords.Order.GUARD, AvatarRecords.Order.of("guard"));
        org.junit.jupiter.api.Assertions.assertEquals(AvatarRecords.Order.FOLLOW, AvatarRecords.Order.of(""));
    }

    @Test
    void namesPlacesAndGenerations() {
        assertNull(AvatarRecords.cleanName("  \u00a7c \n "));
        assertEquals("Ash", AvatarRecords.cleanName("\u00a7cAsh"));
        assertEquals(AvatarRecords.NAME_MAX, AvatarRecords.cleanName("x".repeat(80)).length());
        assertEquals(1, AvatarRecords.places(0, 0, false));
        assertEquals(3, AvatarRecords.places(1, 0, false));
        assertEquals(2, AvatarRecords.places(0, 0, true));
        assertEquals(1, AvatarRecords.places(1, 1, false));
        assertEquals(1000 + 7L * 86_400_000L, AvatarRecords.lostUntil(1000, false));
        assertEquals(61_000, AvatarRecords.lostUntil(1000, true));
        assertTrue(AvatarRecords.bodyIsCurrent(true, 3, 3));
        assertFalse(AvatarRecords.bodyIsCurrent(true, 4, 3));   // an old body left in an unloaded chunk
        assertFalse(AvatarRecords.bodyIsCurrent(false, 3, 3));  // dismissed
    }

    @Test
    void ladderPlacesPersonaAndEvolution() {
        var bought = java.util.EnumSet.allOf(AvatarRules.Unlock.class);
        assertEquals(7, AvatarRecords.places(bought, 0, 0, false));
        assertEquals(9, AvatarRecords.places(bought, 1, 0, false));
        assertTrue(AvatarRecords.Persona.of("calm").retreats(0.2));
        assertFalse(AvatarRecords.Persona.of("proud").retreats(0.01));
        assertTrue(AvatarRecords.evolutionMet(new double[]{1.5, 1}, new boolean[]{true, false}, 1.5));
        assertFalse(AvatarRecords.evolutionMet(new double[]{1.4, 1}, new boolean[]{true, false}, 1.5));
        assertFalse(AvatarRecords.evolutionMet(new double[]{2, 0}, new boolean[]{true, false}, 1.5));
    }
}
