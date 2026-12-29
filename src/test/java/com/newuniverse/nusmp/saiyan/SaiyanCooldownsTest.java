package com.newuniverse.nusmp.saiyan;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SaiyanCooldownsTest {
    @Test
    void everyMoveButKiBlastHasARealWait() {
        assertEquals(10, SaiyanCooldowns.longer("blast", 10));
        assertEquals(200, SaiyanCooldowns.longer("barrage", 60));
        assertEquals(900, SaiyanCooldowns.longer("barrier", 400));
        assertEquals(5000, SaiyanCooldowns.longer("barrier", 5000), "a server that asks for longer keeps it");
    }
}
