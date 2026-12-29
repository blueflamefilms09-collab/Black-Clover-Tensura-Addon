package com.newuniverse.nusmp.vfx;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class SolidSpellsTest {
    /** Every solid shape a spell sends has its old look for visual.solidSpells = false, and an old look is never a solid shape itself (that would loop). */
    @Test
    void everySentShapeHasItsOldLook() throws Exception {
        String src = "";
        for (String f : new String[]{"BriarArts", "CharacterArtsRest"}) src += Files.readString(Path.of("src/main/java/com/newuniverse/nusmp/book/" + f + ".java"));
        int sent = 0;
        for (VfxShape s : VfxShape.values()) {
            if (!SolidSpells.has(s)) { assertTrue(SolidSpells.old(s).isEmpty(), s.name()); continue; }
            for (SolidSpells.Old o : SolidSpells.old(s)) { assertFalse(SolidSpells.has(o.shape()), s.name()); assertTrue(o.power() != 0, s.name()); }
            if (!src.contains("VfxShape." + s.name() + ",") && !src.contains("VfxShape." + s.name() + ".")) continue;
            sent++;
            assertFalse(SolidSpells.old(s).isEmpty(), s + " has no old look");
        }
        assertEquals(20, sent);
    }

    /** The strike lands (tick 11 of 26) when the bolt that carries the damage does, at any distance. */
    @Test
    void theStrikeLandsWithItsBolt() {
        for (double blocks = 6; blocks <= 22; blocks += 0.5) {
            double flight = blocks / 1.6, hit = SolidSpells.strikeTicks(flight) * 11 / 26.0;
            assertEquals(flight, hit, 1.4, blocks + " blocks");
        }
    }

    @Test
    void theTexturesOfTheLayerExist() {
        for (String t : new String[]{"briar_solid", "briar_floor_true", "briar_floor_blue", "briar_lights_px", "briar_runes_px"})
            assertTrue(Files.isRegularFile(Path.of("src/main/resources/assets/anime_multiverse/textures/particle/" + t + ".png")), t);
    }
}
