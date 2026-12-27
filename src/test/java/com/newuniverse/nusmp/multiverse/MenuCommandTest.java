package com.newuniverse.nusmp.multiverse;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.TreeSet;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;

/** /multiverse menu: every name the server offers for the client is one the client can open, and none twice. Reads the source, so it runs without the game. */
class MenuCommandTest {
    private static final Path B = Path.of("src/main/java/com/newuniverse/nusmp");
    private static TreeSet<String> all(String regex, String text) { var out = new TreeSet<String>(); var m = Pattern.compile(regex).matcher(text); while (m.find()) assertTrue(out.add(m.group(1)), m.group(1) + " twice"); return out; }

    @Test void bothListsAreTheSame() throws Exception {
        String s = Files.readString(B.resolve("multiverse/MenuCommand.java")), line = s.lines().filter(l -> l.contains("CLIENT = List.of(")).findFirst().orElseThrow();
        var client = all("\"([a-z_]+)\"", line); var server = all("Map\\.entry\\(\"([a-z_]+)\"", s);
        assertEquals(client, all("case \"([a-z_]+)\"", Files.readString(B.resolve("client/ui/MenuDoors.java"))));
        assertTrue(server.size() >= 15); server.retainAll(client); assertTrue(server.isEmpty(), "in both lists: " + server);
    }
}
