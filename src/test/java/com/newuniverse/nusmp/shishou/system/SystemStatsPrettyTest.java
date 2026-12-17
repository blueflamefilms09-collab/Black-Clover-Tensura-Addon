package com.newuniverse.nusmp.shishou.system;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class SystemStatsPrettyTest {
    @Test
    void namesReadWell() {
        Assertions.assertEquals("Wither Skeleton", SystemStats.pretty("wither_skeleton"));
        Assertions.assertEquals("Zombie", SystemStats.pretty("zombie"));
        Assertions.assertEquals("", SystemStats.pretty(""));
    }
}
