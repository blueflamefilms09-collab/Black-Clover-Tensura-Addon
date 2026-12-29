package com.newuniverse.nusmp.shishou.system;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/** Why: the System Lady's 14 lines are registered exactly when their files, sounds.json entries and subtitles exist, and every story beat has a line. */
class SystemLadyVoiceTest {
    private static final Path ASSETS = Path.of("src/main/resources/assets/anime_multiverse");

    @Test void everyRegisteredLineHasFileEntryAndSubtitle() throws Exception {
        JsonObject sounds = JsonParser.parseString(Files.readString(ASSETS.resolve("sounds.json"))).getAsJsonObject();
        JsonObject lang = JsonParser.parseString(Files.readString(ASSETS.resolve("lang/en_us.json"))).getAsJsonObject();
        assertEquals(14, SystemLadyVoice.ids().size());
        for (String id : SystemLadyVoice.ids()) {
            assertTrue(id.startsWith("lady_"), id);
            assertTrue(Files.size(ASSETS.resolve("sounds/voice/lady/" + id + ".ogg")) > 3000, id);
            assertTrue(sounds.has("voice." + id), id);
            assertEquals("anime_multiverse:voice/lady/" + id, sounds.getAsJsonObject("voice." + id).getAsJsonArray("sounds").get(0).getAsJsonObject().get("name").getAsString());
            assertTrue(lang.has("subtitles.anime_multiverse.voice." + id), id);
        }
    }

    @Test void storyBeatsAndHooksUseRegisteredKeys() throws Exception {
        String src = Files.readString(Path.of("src/main/java/com/newuniverse/nusmp/shishou/system/SystemService.java"));
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("SystemLadyVoice\\.say\\([a-z]+, \"([a-z_]+)\"").matcher(src);
        int n = 0;
        while (m.find()) { n++; assertTrue(SystemLadyVoice.has(m.group(1)), m.group(1)); }
        assertTrue(n >= 7);
        java.util.regex.Matcher b = java.util.regex.Pattern.compile("BEAT_VOICE = \\{([^}]*)\\}").matcher(src);
        assertTrue(b.find());
        for (String k : b.group(1).split(",")) assertTrue(SystemLadyVoice.has(k.trim().replace("\"", "")), k);
    }
}
