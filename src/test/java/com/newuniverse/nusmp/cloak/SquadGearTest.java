package com.newuniverse.nusmp.cloak;

import com.newuniverse.nusmp.multiverse.SquadStyle;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SquadGearTest {
    @Test
    void everySquadHasFourPiecesWithARecipe() {
        assertEquals(SquadStyle.values().length, SquadGear.squads());
        for (int q = 0; q < SquadGear.squads(); q++) for (int i = 0; i < 4; i++)
            assertTrue(Files.exists(Path.of("src/main/resources/data/anime_multiverse/recipe/" + SquadGear.item(q, i) + ".json")), SquadGear.item(q, i));
        assertEquals("black_bull_robe", SquadGear.item(SquadStyle.BLACK_BULL.ordinal(), 1));
        assertFalse(SquadGear.exists(9, 0) || SquadGear.exists(0, 4) || SquadGear.exists(-1, 0));
    }
}
