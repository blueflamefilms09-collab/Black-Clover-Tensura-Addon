package com.newuniverse.nusmp.relics.wave;

import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/** 6.48.0: the Ring is a necklace; nobody who wore it in a hands slot loses it; the data matches. */
class RingMigrationTest {
    @Test
    void aRingIsNeverLost() {
        assertEquals(RingMigration.Target.NECKLACE, RingMigration.plan(true, true));
        assertEquals(RingMigration.Target.NECKLACE, RingMigration.plan(true, false));
        assertEquals(RingMigration.Target.INVENTORY, RingMigration.plan(false, true));
        assertEquals(RingMigration.Target.DROP, RingMigration.plan(false, false));
    }

    @Test
    void theCheckIsSpreadOutAndBounded() {
        int hits = 0;
        for (int t = 1; t <= 1200; t++) if (RingMigration.due(t, 3)) hits++;
        assertTrue(hits <= 3 && hits >= 2, "hits " + hits);
    }

    @Test
    void theNecklaceTagHasTheRingTheHandsTagDoesNotAndTwoNecklaceSlotsExist() throws IOException {
        Path d = Path.of("src/main/resources/data");
        String id = "anime_multiverse:millennium_ring";
        assertTrue(Files.readString(d.resolve("curios/tags/item/necklace.json")).contains(id));
        assertFalse(Files.readString(d.resolve("curios/tags/item/hands.json")).contains(id));
        assertEquals(2, JsonParser.parseString(Files.readString(d.resolve("anime_multiverse/curios/slots/necklace.json"))).getAsJsonObject().get("size").getAsInt());
    }
}
