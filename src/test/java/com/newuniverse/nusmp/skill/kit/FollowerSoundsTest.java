package com.newuniverse.nusmp.skill.kit;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Every sound the code registers for the followers has its entry, its file and its subtitle, and nothing lies about unused. */
class FollowerSoundsTest {
    private static final Path ASSETS = Path.of("src/main/resources/assets/anime_multiverse");

    @Test
    void everySoundIsThere() throws IOException {
        String fx = Files.readString(Path.of("src/main/java/com/newuniverse/nusmp/skill/kit/FollowerFx.java")), src = Files.readString(Path.of("src/main/java/com/newuniverse/nusmp/gacha/FollowerSounds.java"));
        Set<String> want = new HashSet<>();
        for (Matcher m = Pattern.compile("([a-z_]+):\\d+").matcher(fx.substring(fx.indexOf("String TABLE ="), fx.indexOf("int MARKS"))); m.find(); ) want.add(m.group(1));
        want.remove("wtree_the_tree_goes_home");
        src = src.substring(src.indexOf("SMALL ="), src.indexOf("EVENTS ="));
        for (Matcher m = Pattern.compile("\"([a-z_]+)\"").matcher(src); m.find(); ) want.add(m.group(1));
        JsonObject sounds = JsonParser.parseString(Files.readString(ASSETS.resolve("sounds.json"))).getAsJsonObject(), lang = JsonParser.parseString(Files.readString(ASSETS.resolve("lang/en_us.json"))).getAsJsonObject();
        Set<String> have = new HashSet<>(), named = new HashSet<>(), files = new HashSet<>();
        for (String k : sounds.keySet()) if (k.startsWith("follower.")) {
            have.add(k.substring(9));
            assertTrue(lang.has(sounds.getAsJsonObject(k).get("subtitle").getAsString()), k);
            for (var s : sounds.getAsJsonObject(k).getAsJsonArray("sounds")) named.add(s.getAsJsonObject().get("name").getAsString().replace("anime_multiverse:follower/", ""));
        }
        assertEquals(want, have);
        long size = 0;
        try (var s = Files.list(ASSETS.resolve("sounds/follower"))) { for (Path p : s.toList()) { files.add(p.getFileName().toString().replace(".ogg", "")); size += Files.size(p); } }
        assertEquals(named, files);
        assertTrue(size < 10_000_000, "the followers' sounds take " + size);
    }
}
