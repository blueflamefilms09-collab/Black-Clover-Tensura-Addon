package com.newuniverse.nusmp.mana;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** A short seal does not shorten a longer one, and every seal is written through {@code ManaLaw.seal}. */
class SealTimeTest {
    @Test void theLaterEndStays() {
        assertEquals(1200, SealTime.end(1200, 130));
        assertEquals(1200, SealTime.end(130, 1200));
        assertEquals(130, SealTime.end(0, 130));       // no seal, or one that was undone
        assertEquals(130, SealTime.end(90, 130));      // an old seal that ran out
    }

    @Test void onlyManaLawWritesASeal() throws IOException {
        Pattern write = Pattern.compile("putLong\\(\\s*(?:\"nusmp_sealed_until\"|(?:\\w+\\.)*(?:SEALED_FLAG|SEALED))\\s*,(?!\\s*0L?\\s*\\))");
        List<String> found = new ArrayList<>();
        try (var files = Files.walk(Path.of("src/main/java"))) {
            for (Path f : files.filter(x -> x.toString().endsWith(".java")).toList()) {
                Matcher m = write.matcher(Files.readString(f));
                while (m.find()) found.add(f.getFileName().toString());
            }
        }
        assertEquals(List.of("ManaLaw.java"), found);
    }
}
