package com.newuniverse.nusmp.book;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ArmourTimeRulesTest {
    @Test
    void threeMinutesFifteenWhenMasteredAndTheStorysOwnLimitWins() {
        assertEquals(3600, ArmourTimeRules.ticks(null, false, 180, 900));
        assertEquals(18000, ArmourTimeRules.ticks(null, true, 180, 900));
        assertEquals(6000, ArmourTimeRules.ticks(300, true, 180, 900));
        assertFalse(ArmourTimeRules.over(100, 3699, 3600));
        assertTrue(ArmourTimeRules.over(100, 3700, 3600));
        assertFalse(ArmourTimeRules.over(100, 9_999_999, 0), "0 = put on while the times were off");
    }

    @Test
    void everyLimitOfTheTableHasASourceAndYunosFormsAreWorn() throws Exception {
        Map<String, Integer> t = ArmourTimeRules.parse(Files.readString(Path.of("src/main/resources/data/anime_multiverse/armour_limits.json")));
        assertEquals(300, t.get("ANTI_MAGIC:black_form"));
        assertThrows(IllegalArgumentException.class, () -> ArmourTimeRules.parse("{\"limits\":[{\"magic\":\"A\",\"page\":\"b\",\"seconds\":5,\"source\":\"\"}]}"));
        ArmourPolicy p = ArmourPolicy.parse(Files.readString(Path.of("src/main/resources/data/anime_multiverse/armour_policy.json")));
        assertTrue(p.problems().isEmpty(), p.problems().toString());
        for (String id : new String[]{"spirit_of_zephyr", "spirit_of_boreas", "spirit_of_euros", "spirit_of_notos", "saint_spirit_of_zephyr"})
            assertEquals(ArmourPolicy.Instruction.ARMOUR, p.forCast("WIND", id), id);
        assertEquals(0, p.styleFor("WIND", "spirit_of_zephyr", false, true), "only style 0 keeps Zephyr's wind up");
    }
}
