package com.newuniverse.nusmp.blackcat;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Why: a sound of the Black Cat needs a name, an entry in sounds.json, its files and a subtitle; with one of them missing the game is silent and says so only in its log. */
class BlackCatSoundsTest {
    private static final Path ASSETS = Path.of("src/main/resources/assets/anime_multiverse");

    @Test
    void everySoundHasItsEntryItsFilesAndItsSubtitleAndNoFileIsLeftOver() throws Exception {
        JsonObject doc = JsonParser.parseString(Files.readString(ASSETS.resolve("sounds.json"))).getAsJsonObject(), en = JsonParser.parseString(Files.readString(ASSETS.resolve("lang/en_us.json"))).getAsJsonObject();
        Set<String> used = new TreeSet<>(List.of("awaken.ogg", "fang.ogg", "step.ogg"));
        for (String name : BlackCatRules.SOUNDS) {
            JsonObject e = doc.getAsJsonObject("black_cat." + name);
            assertNotNull(e, name);
            assertTrue(en.has(e.get("subtitle").getAsString()), name + " has no subtitle");
            e.getAsJsonArray("sounds").forEach(s -> used.add(s.getAsJsonObject().get("name").getAsString().substring("anime_multiverse:black_cat/".length()) + ".ogg"));
        }
        Set<String> there = new TreeSet<>();
        try (var files = Files.list(ASSETS.resolve("sounds/black_cat"))) { files.forEach(f -> there.add(f.getFileName().toString())); }
        assertEquals(used, there);
    }

    /** What the code asks for by name exists: a wrong name would only show itself in a fight. */
    @Test
    void everyNameTheCodePlaysIsRegistered() throws Exception {
        String arts = Files.readString(Path.of("src/main/java/com/newuniverse/nusmp/blackcat/BlackCatArts.java")), flow = Files.readString(Path.of("src/main/java/com/newuniverse/nusmp/vfx/client/flow/ThunderFlow.java"));
        Set<String> asked = new HashSet<>(List.of("pounce", "mark", "mark_full"));
        for (String n : asked) assertTrue(flow.contains('"' + n + '"'), n);
        var m = java.util.regex.Pattern.compile("sound\\([pt], \"(\\w+)\"( \\+ Math\\.min\\(3)?").matcher(arts);
        while (m.find()) if (m.group(2) == null) asked.add(m.group(1)); else for (int i = 1; i <= 3; i++) asked.add(m.group(1) + i);
        var b = java.util.regex.Pattern.compile("sound\\(inst, \"(\\w+)\"").matcher(Files.readString(Path.of("src/main/java/com/newuniverse/nusmp/vfx/client/flow/BondFlow.java")));
        while (b.find()) asked.add(b.group(1));
        assertEquals(new HashSet<>(BlackCatRules.SOUNDS), asked);
    }
}
