package com.newuniverse.nusmp.client;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** The recorder closes screens through ClientShot.closeScreen only: setScreen(null) alone leaves the menu behind the screen open on both sides, and the pictures then show old armour and items. */
class ClientShotCloseScanTest {
    @Test
    void onlyCloseScreenHidesAScreen() throws IOException {
        List<String> found = new ArrayList<>();
        try (Stream<Path> s = Files.walk(Path.of("src/main/java/com/newuniverse/nusmp/client/debug"))) {
            for (Path p : s.filter(f -> f.toString().endsWith(".java")).toList())
                for (String line : Files.readAllLines(p)) if (line.contains("setScreen(null)")) found.add(p.getFileName() + ": " + line.strip());
        }
        assertEquals(List.of("ClientShot.java: else mc.setScreen(null);"), found);
    }
}
