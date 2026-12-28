package com.newuniverse.nusmp.staffs;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/** Why: the numbers of the owner-approved staff table, and that every move has its staff, sound and tooltip text. */
class StaffRulesTest {
    @Test
    void numbersAreTheApprovedTable() {
        String table = "wisp_light 8 240 2, ash_hymn 14 300 3, ember_wake 16 280 3, spectre_call 6 1200 5, grave_chill 10 600 3, soul_harvest 20 20 2";
        StringBuilder now = new StringBuilder();
        for (StaffRules.Move m : StaffRules.Move.values()) now.append(now.length() == 0 ? "" : ", ").append(m.id).append(' ').append((int) m.damage).append(' ').append(m.cooldown).append(' ').append(m.mana);
        assertEquals(table, now.toString());
        assertEquals(240, StaffRules.SPECTRE_TICKS);
        assertEquals(40, StaffRules.SPECTRE_EVERY);
    }

    @Test
    void movesBelongToStaffsAndSneakPicksTheSecond() {
        assertEquals(StaffRules.Move.SPECTRE_CALL, StaffRules.moveOf("dark_master_staff", false));
        assertEquals(StaffRules.Move.GRAVE_CHILL, StaffRules.moveOf("dark_master_staff", true));
        assertEquals(StaffRules.Move.WISP_LIGHT, StaffRules.moveOf("wisp_staff", true));
        assertNull(StaffRules.moveOf("rimefang_dagger", false));
    }

    @Test
    void soulsAndTimers() {
        assertEquals(1, StaffRules.addSoul(0));
        assertEquals(5, StaffRules.addSoul(5));
        assertEquals(2, StaffRules.flight(0.1));
        assertEquals(14, StaffRules.flight(16));
        assertFalse(StaffRules.ready(100, 99));
        assertEquals(1, StaffRules.secondsLeft(100, 99));
    }

    @Test
    void everyMoveHasTextAndEverySoundAFile() throws Exception {
        String lang = Files.readString(Path.of("src/main/resources/assets/anime_multiverse/lang/en_us.json"));
        String sounds = Files.readString(Path.of("src/main/resources/assets/anime_multiverse/sounds.json"));
        for (StaffRules.Move m : StaffRules.Move.values()) assertTrue(lang.contains("\"anime_multiverse.staffs." + m.id + "\""), m.id);
        for (String s : new String[]{"petal", "crack", "wisp", "ash", "orb", "burst", "spectre", "chill", "soul", "throw", "heat", "borg", "palm", "school", "time", "dread"}) {
            assertTrue(sounds.contains("\"staff." + s + "\""), s);
            assertTrue(Files.exists(Path.of("src/main/resources/assets/anime_multiverse/sounds/staff/" + s + ".ogg")), s);
        }
    }
}
