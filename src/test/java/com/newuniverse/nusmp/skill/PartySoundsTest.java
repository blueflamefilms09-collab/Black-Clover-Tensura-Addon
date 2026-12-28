package com.newuniverse.nusmp.skill;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertTrue;

/** Every party move has its own sound: the file, the sounds.json entry and the subtitle. */
class PartySoundsTest {
    @Test
    void everyMoveHasItsSound() throws Exception {
        Path assets = Path.of("src/main/resources/assets/anime_multiverse");
        String sounds = Files.readString(assets.resolve("sounds.json")), lang = Files.readString(assets.resolve("lang/en_us.json"));
        for (var m : PartyFx.moves()) {
            String id = m.id().substring("party_".length());
            assertTrue(Files.exists(assets.resolve("sounds/party/" + id + ".ogg")), id);
            assertTrue(sounds.contains("\"party." + id + "\""), id);
            assertTrue(lang.contains("\"subtitles.anime_multiverse.party." + id + "\""), id);
        }
    }
}
