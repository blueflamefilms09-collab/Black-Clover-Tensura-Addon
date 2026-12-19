package com.newuniverse.nusmp.client;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/** 6.72.4 (owner, mandatory): client item extensions are registered only through ClientExt.register, so two classes claiming one item can never crash the client at start again (the 6.69.0 crash). */
class ClientExtGuardTest {
    @Test
    void noRawRegisterItemInClientCode() throws Exception {
        List<String> bad = new ArrayList<>();
        try (Stream<Path> files = Files.walk(Path.of("src/main/java/com/newuniverse/nusmp/client"))) {
            for (Path f : (Iterable<Path>) files.filter(p -> p.toString().endsWith(".java") && !p.endsWith("ClientExt.java"))::iterator)
                for (String line : Files.readAllLines(f)) if (line.contains(".registerItem(") && !line.contains("ClientExt.register(")) bad.add(f + ": " + line.trim());
        }
        assertTrue(bad.isEmpty(), "register client item extensions through ClientExt.register: " + bad);
    }
}
