package com.newuniverse.nusmp.migrate;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

/** A server that updates keeps its settings and its game rules, and no old name comes back into anything a player sees. */
class OldNamesTest {
    private static void put(Path p, String text) throws Exception { Files.createDirectories(p.getParent()); Files.writeString(p, text); }

    @Test
    void aServerKeepsItsSettings(@TempDir Path game) throws Exception {
        Path config = game.resolve("config");
        put(config.resolve("nusmp/nusmp-damage-server.toml"), "cap = 7\nmodelPath = \"config/nusmp/vosk-model\" # nusmp/nusmp-x-server.toml");
        put(config.resolve("nusmp/black_cat_race.toml"), "a = 1");
        put(config.resolve("nusmp/vosk-model/README"), "model");
        put(config.resolve("nusmp-old-client.toml"), "b = 2");
        put(config.resolve("other-client.toml"), "c = 3");
        put(game.resolve("world/level.dat"), "");
        put(game.resolve("world/serverconfig/nusmp/nusmp-mode-ladder-server.toml"), "d = 4");
        put(game.resolve("world/nusmp/balance_log.csv"), "log");
        put(game.resolve("saves/Mine/level.dat"), "");
        put(game.resolve("saves/Mine/serverconfig/nusmp/nusmp-damage-server.toml"), "e = 5");
        assertEquals(List.of(), OldNames.run(game, config));
        assertEquals("cap = 7\nmodelPath = \"config/anime_multiverse/vosk-model\" # anime_multiverse/x-server.toml", Files.readString(config.resolve("anime_multiverse/damage-server.toml")));
        for (String f : List.of("config/anime_multiverse/black_cat_race.toml", "config/anime_multiverse/vosk-model/README", "config/anime_multiverse/old-client.toml", "config/other-client.toml",
                "world/serverconfig/anime_multiverse/mode-ladder-server.toml", "world/anime_multiverse/balance_log.csv", "saves/Mine/serverconfig/anime_multiverse/damage-server.toml")) assertTrue(Files.exists(game.resolve(f)), f);
        for (String f : List.of("config/nusmp", "world/nusmp", "world/serverconfig/nusmp", "saves/Mine/serverconfig/nusmp")) assertFalse(Files.exists(game.resolve(f)), f);
    }

    @Test
    void aNewFileIsNeverOverwritten(@TempDir Path game) throws Exception {
        put(game.resolve("config/nusmp/nusmp-damage-server.toml"), "old");
        put(game.resolve("config/anime_multiverse/damage-server.toml"), "new");
        OldNames.run(game, game.resolve("config"));
        assertEquals("new", Files.readString(game.resolve("config/anime_multiverse/damage-server.toml")));
        assertEquals("old", Files.readString(game.resolve("config/nusmp/nusmp-damage-server.toml")), "what could not be moved stays");
    }

    @Test
    void theOldNameOfARule() {
        assertEquals("nusmpNewOrder", OldNames.oldRule("animeMultiverseNewOrder"));
        assertEquals("nusmpUseSwordSaint", OldNames.oldRule("animeMultiverseUseSwordSaint"));
        assertEquals("devilSeverOnKill", OldNames.oldRule("animeMultiverseDevilSeverOnKill"));
        assertNull(OldNames.oldRule("keepInventory"));
    }

    @Test
    void noOldNameIsShownAnywhere() throws Exception {
        Pattern shown = Pattern.compile("registerConfig\\([^;]*\"nusmp|GameRules\\.register\\(\"(?!animeMultiverse)|literal\\(\"/?nusmp|nusmp/nusmp-|\\bnusmp-[\\w-]+\\.toml");
        try (Stream<Path> w = Stream.concat(Files.walk(Path.of("src/main/java")), Files.walk(Path.of("src/main/resources/assets/anime_multiverse/lang")))) {
            for (Path p : (Iterable<Path>) w.filter(x -> x.toString().matches(".*\\.(java|json)") && !x.endsWith("OldNames.java"))::iterator)
                assertFalse(shown.matcher(Files.readString(p)).find(), "the old name \"nusmp\" is shown to players in " + p);
        }
        assertFalse(Files.readString(Path.of("src/main/resources/assets/anime_multiverse/lang/en_us.json")).contains("gamerule.nusmp"));
    }
}
