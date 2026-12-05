package com.newuniverse.nusmp.saiyan;

import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Why (5.9.0): the strand hair is tinted per form by multiplying, so its skin must be the 64x80 neutral grey the painter's UV bands expect, opaque, darker at the root band than at the tip band. */
class StrandHairTextureTest {
    @Test
    void theSkinIsNeutralOpaqueAndLightensTowardsTheTip() throws IOException {
        BufferedImage img;
        try (InputStream in = StrandHairTextureTest.class.getResourceAsStream("/assets/anime_multiverse/textures/entity/saiyan_strand_hair.png")) {
            assertNotNull(in, "saiyan_strand_hair.png is missing (python tools/gen_saiyan_strand_hair.py)");
            img = ImageIO.read(in);
        }
        assertEquals(64, img.getWidth());
        assertEquals(80, img.getHeight());
        long[] sum = new long[5];
        for (int y = 0; y < 80; y++) for (int x = 0; x < 64; x++) {
            int v = img.getRGB(x, y), r = (v >> 16) & 255, g = (v >> 8) & 255, b = v & 255;
            assertEquals(255, v >>> 24, "opaque");
            assertTrue(r == g && g == b, "neutral grey, the form colour is multiplied in");
            sum[y / 16] += r;
        }
        for (int k = 1; k < 5; k++) assertTrue(sum[k] > sum[k - 1], "band " + k + " is lighter than band " + (k - 1));
    }
}
