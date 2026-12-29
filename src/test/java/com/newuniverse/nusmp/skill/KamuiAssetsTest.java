package com.newuniverse.nusmp.skill;

import static org.junit.jupiter.api.Assertions.*;
import java.nio.file.*;
import org.junit.jupiter.api.Test;

class KamuiAssetsTest {
    @Test void dimensionAndIconShip() {
        assertTrue(Files.exists(Path.of("src/main/resources/data/anime_multiverse/dimension/kamui.json")));
        assertTrue(Files.exists(Path.of("src/main/resources/assets/anime_multiverse/textures/skill/kamui.png")));
    }
}
