package com.newuniverse.nusmp.quests;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertTrue;

/** 7.11.0: every landmark / grimoire-sync advancement waits for a skill that is really registered and has its title and text in the lang file. */
class LandmarkAdvancementsTest {
    private static final Path MAIN = Path.of("src/main/java");
    private static final Path ADV = Path.of("src/main/resources/data/anime_multiverse/advancement");

    @Test
    void everyCriterionNamesARealSkillAndEveryTextExists() throws Exception {
        String java;
        try (Stream<Path> s = Files.walk(MAIN)) {
            java = s.filter(p -> p.toString().endsWith(".java")).map(p -> { try { return Files.readString(p, StandardCharsets.UTF_8); } catch (Exception e) { return ""; } }).collect(Collectors.joining("\n"));
        }
        String magicType = Files.readString(MAIN.resolve("com/newuniverse/nusmp/blackclover/MagicType.java"), StandardCharsets.UTF_8);
        JsonObject lang = JsonParser.parseString(Files.readString(Path.of("src/main/resources/assets/anime_multiverse/lang/en_us.json"), StandardCharsets.UTF_8)).getAsJsonObject();
        int checked = 0;
        for (String dir : new String[] {"bcsync", "landmarks"}) {
            try (Stream<Path> s = Files.list(ADV.resolve(dir))) {
                for (Path p : (Iterable<Path>) s.filter(f -> f.toString().endsWith(".json"))::iterator) {
                    JsonObject a = JsonParser.parseString(Files.readString(p, StandardCharsets.UTF_8)).getAsJsonObject();
                    for (var c : a.getAsJsonObject("criteria").entrySet()) {
                        String arg = c.getValue().getAsJsonObject().getAsJsonObject("conditions").get("arg").getAsString();
                        if (dir.equals("bcsync")) assertTrue(magicType.contains("\n    " + arg.substring("grimoire_".length()).toUpperCase() + "("), p + ": no magic " + arg);
                        else assertTrue(java.contains("register(\"" + arg + "\""), p + ": no registered skill " + arg);
                        checked++;
                    }
                    for (String k : new String[] {"title", "description"})
                        assertTrue(lang.has(a.getAsJsonObject("display").getAsJsonObject(k).get("translate").getAsString()), p + " lang " + k);
                }
            }
        }
        assertTrue(checked > 60, "expected the 11 + 4 + about 60 criteria, got " + checked);
    }
}
