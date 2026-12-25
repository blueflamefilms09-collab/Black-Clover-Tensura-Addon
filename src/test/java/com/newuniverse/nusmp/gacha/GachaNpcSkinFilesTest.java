package com.newuniverse.nusmp.gacha;

import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.io.File;
import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Lane ART-2: every UR / SUR follower with an approved base skin has a 64 x 64 skin file in the entity texture folder (client.gacha.GachaNpcLook ids). */
class GachaNpcSkinFilesTest {
    private static final String[] IDS = {"ember_archmage", "winterfang", "hollow_star", "last_bulwark", "crimson_sovereign", "veil_empress", "fenrir"};

    @Test
    void everySkinExistsAndIs64Square() throws IOException {
        for (String id : IDS) {
            File f = new File("src/main/resources/assets/anime_multiverse/textures/entity/gacha/" + id + ".png");
            assertTrue(f.isFile(), "missing skin " + f);
            var img = ImageIO.read(f);
            assertEquals(64, img.getWidth(), id + " width");
            assertEquals(64, img.getHeight(), id + " height");
        }
    }
}
