package com.newuniverse.nusmp.skill;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

class AmaterasuTest {
    @Test void capIsEnforced() {
        assertTrue(Amaterasu.room(0));
        assertTrue(Amaterasu.room(Amaterasu.MAX_BURNING - 1));
        assertFalse(Amaterasu.room(Amaterasu.MAX_BURNING));
    }
    @Test void numbersAreBounded() {
        assertTrue(Amaterasu.SECONDS * Amaterasu.RAW_PER_SECOND <= 100);
        assertTrue(Amaterasu.REST_TICKS >= 400);
    }
}
