package com.newuniverse.nusmp.compat;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertTrue;

/** 5.30.0 (owner): the Ice and Fire siren was taken out of the dungeon rosters on purpose and must never be put back: no data file of the mod may name it. */
class BannedMobsTest {
    private static final String[] BANNED = {"iceandfire:siren"};

    @Test
    void noDungeonRosterNamesAnIceAndFireMob() throws IOException {
        List<String> hits = new ArrayList<>();
        for (String dir : new String[]{"dungeon", "mega"})
            try (Stream<Path> files = Files.walk(Path.of("src/main/resources/data/anime_multiverse/tags/entity_type/" + dir))) {
                for (Path f : (Iterable<Path>) files.filter(Files::isRegularFile)::iterator) {
                    if (f.getFileName().toString().equals("banned.json") || f.getFileName().toString().equals("excluded.json")) continue;
                    if (Files.readString(f, StandardCharsets.UTF_8).contains("iceandfire:")) hits.add(f.toString());
                }
            }
        assertTrue(hits.isEmpty(), "Ice and Fire mobs are back in the dungeon rosters: " + hits);
    }

    @Test
    void noDataFileNamesABannedMob() throws IOException {
        List<String> hits = new ArrayList<>();
        try (Stream<Path> files = Files.walk(Path.of("src/main/resources/data"))) {
            for (Path f : (Iterable<Path>) files.filter(Files::isRegularFile)::iterator) {
                String name = f.toString();
                if (!(name.endsWith(".json") || name.endsWith(".toml") || name.endsWith(".txt"))) continue;
                String text = Files.readString(f, StandardCharsets.UTF_8);
                for (String b : BANNED) if (text.contains(b)) hits.add(f + " names " + b);
            }
        }
        assertTrue(hits.isEmpty(), "banned mobs are back in the data: " + hits);
    }
}
