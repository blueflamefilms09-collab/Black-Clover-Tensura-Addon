package com.newuniverse.nusmp.quests;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

class FutureBossMapTest {
    @Test
    void everyMappedPlaceholderHasAnAdvancementFile() {
        for (String boss : new String[] {"vetto", "heath_grice", "rades_spirito", "mars", "lucifero", "lucius_zogratis", "fana"}) {
            FutureBossMap.Slot s = FutureBossMap.of(boss);
            assertNotNull(s, boss);
            Path f = Path.of("src/main/resources/data/anime_multiverse/advancement/" + FutureBossIds.path(s.arc(), s.boss()) + ".json");
            assertTrue(Files.exists(f), f.toString());
        }
        assertNull(FutureBossMap.of("zombie"));
    }
}
