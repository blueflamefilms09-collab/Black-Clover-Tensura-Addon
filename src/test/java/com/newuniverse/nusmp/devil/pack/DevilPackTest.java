package com.newuniverse.nusmp.devil.pack;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DevilPackTest {
    @Test
    void thePackLoadsCleanly() {
        List<String> problems = new ArrayList<>();
        DevilPack p = DevilPack.load(n -> DevilPack.class.getResourceAsStream(DevilPack.DIR + n), problems);
        assertTrue(problems.isEmpty(), problems.toString());
        assertEquals(65, p.size());
        for (DevilPack.Entry e : p.all()) {
            assertFalse(e.arts().isEmpty(), e.id() + " has arts");
            assertTrue(e.capacityPoints() >= 1 && e.capacityPoints() <= 7, e.id());
            for (DevilPack.Art a : e.arts()) assertFalse(a.id().isEmpty(), e.id());
        }
        assertEquals("supreme", p.get("lucifero").rank());
        assertNull(p.get("nope"));
    }

    @Test
    void badInputIsReportedNotThrown() {
        List<String> problems = new ArrayList<>();
        assertEquals(0, DevilPack.load(n -> null, problems).size());
        assertFalse(problems.isEmpty());
    }
}
