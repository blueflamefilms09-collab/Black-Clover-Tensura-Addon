package com.newuniverse.nusmp.config;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.*;
import java.util.stream.*;
import org.junit.jupiter.api.Test;

/** defineInList throws a NullPointerException while the server config loads (world will not open). */
class NoDefineInListTest {
    @Test
    void noListValidatedConfigValue() throws Exception {
        try (Stream<Path> s = Files.walk(Paths.get("src/main/java"))) {
            var bad = s.filter(p -> p.toString().endsWith(".java")).filter(p -> {
                try { return Files.readString(p).contains(".defineInList("); } catch (Exception e) { return false; }
            }).map(Path::toString).collect(Collectors.toList());
            assertTrue(bad.isEmpty(), "use define(..., validator) instead of defineInList in: " + bad);
        }
    }
}
