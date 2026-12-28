package com.newuniverse.nusmp.labyrinth.mega.twist;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/** Why: ten floors share one rule and the next ten have another, and the words of the sign are the ones in the language file and fit on a sign. */
class FloorTwistTest {
    @Test
    void tenFloorsShareARule() {
        for (int f = 1; f <= 200; f++) {
            assertEquals(FloorTwist.of((f - 1) / 10 * 10 + 1), FloorTwist.of(f));
            assertEquals(FloorTwist.of(f), FloorTwist.of(-f));
            assertNotEquals(FloorTwist.of(f), FloorTwist.of(f + 10));
        }
        assertEquals(FloorTwist.SEALED, FloorTwist.of(1));
        assertEquals(FloorTwist.BLOODTHIRST, FloorTwist.of(50));
        assertEquals(FloorTwist.SEALED, FloorTwist.of(51));
    }

    @Test
    void theWordsAreInTheLanguageFile() throws Exception {
        JsonObject frag = JsonParser.parseString(Files.readString(Path.of("tools/lang/floor_twist.json"))).getAsJsonObject();
        JsonObject lang = JsonParser.parseString(Files.readString(Path.of("src/main/resources/assets/anime_multiverse/lang/en_us.json"))).getAsJsonObject();
        FloorTwist.words().forEach((k, v) -> {
            assertEquals(v, frag.has(k) ? frag.get(k).getAsString() : null, k);
            assertEquals(v, lang.has(k) ? lang.get(k).getAsString() : null, k);
        });
        for (FloorTwist t : FloorTwist.values()) {
            assertEquals(t, FloorTwist.byName(t.id()));
            for (String line : new String[] {t.title, t.line1, t.line2}) assertTrue(line.length() <= 14, line);
        }
    }
}
