package com.newuniverse.nusmp.core;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertTrue;

/** 5.21.0: every config file of the mod is registered inside the one folder {@code nusmp/} (config/anime_multiverse/ and serverconfig/anime_multiverse/). */
class ConfigFolderTest {
    private static final Pattern NAME = Pattern.compile("\"((?:nusmp[^\"/]*|[^\"/]*)\\.toml)\"|\"(nusmp/[^\"]+\\.toml)\"");

    @Test
    void everyTomlNameInTheSourceIsInsideTheModFolder() throws IOException {
        List<String> bad = new ArrayList<>();
        try (Stream<Path> w = Files.walk(Paths.get("src/main/java"))) {
            for (Path p : (Iterable<Path>) w.filter(x -> x.toString().endsWith(".java"))::iterator) {
                for (String line : Files.readAllLines(p, StandardCharsets.UTF_8)) {
                    String t = line.strip();
                    if (t.startsWith("*") || t.startsWith("//") || t.startsWith("/*")) continue;
                    Matcher m = Pattern.compile("\"(nusmp-[a-z0-9-]+\\.toml)\"").matcher(line);
                    if (m.find()) bad.add(p.getFileName() + ": " + m.group(1));
                }
            }
        }
        assertTrue(bad.isEmpty(), "config names outside the nusmp/ folder: " + bad);
    }
}
