package com.newuniverse.nusmp.charter;

import com.newuniverse.nusmp.grimoire.CanonBook;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BossBookTest {
    /** Every boss of the mod, id -> name: the seven of the table and every {@code ArcCharacter.boss("id", "Name")} in the sources. */
    private static Map<String, String> bosses() throws IOException {
        Map<String, String> out = new TreeMap<>();
        for (CharterTable.Boss b : CharterTable.all()) out.put(b.id(), b.name());
        Pattern row = Pattern.compile("ArcCharacter\\.boss\\(\\s*\"([a-z0-9_]+)\"\\s*,\\s*\"([^\"]+)\"");
        List<Path> files;
        try (var walk = Files.walk(Path.of("src/main/java"))) { files = walk.filter(f -> f.toString().endsWith(".java")).toList(); }
        for (Path f : files) for (Matcher m = row.matcher(Files.readString(f)); m.find(); ) out.putIfAbsent(m.group(1), m.group(2));
        return out;
    }

    /** A boss is a character with a grimoire when a book's id is a word of the boss's id or name: then he must drop exactly that book (rades_spirito gave a basic one). */
    @Test
    void everyBossWithACharacterGrimoireGivesHisOwnBook() throws IOException {
        Map<String, String> withBook = new TreeMap<>();
        for (Map.Entry<String, String> b : bosses().entrySet()) {
            List<String> words = Arrays.asList((b.getKey() + "_" + b.getValue()).toLowerCase().split("[^a-z]+"));
            CanonBook wanted = Arrays.stream(CanonBook.values()).filter(k -> words.contains(k.id())).findFirst().orElse(null);
            assertEquals(wanted, CanonBook.ofCharacter(b.getKey(), b.getKey(), b.getValue()), b.getKey());
            if (wanted != null) withBook.put(b.getKey(), wanted.id());
        }
        assertEquals(Map.of("dante", "dante", "vanica", "vanica", "zenon", "zenon", "lucius", "lucius", "mars", "mars", "zagred", "zagred", "rades_spirito", "rades"), withBook);
    }
}
