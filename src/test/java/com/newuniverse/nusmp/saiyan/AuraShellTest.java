package com.newuniverse.nusmp.saiyan;

import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AuraShellTest {
    @Test
    void framesStayInRangeAndTheLayersDiffer() {
        for (float a = -50f; a < 5000f; a += 0.7f) {
            for (int l = 0; l < 2; l++) { int f = AuraShell.frame(a, l); assertTrue(f >= 0 && f < AuraShell.FRAMES, "frame " + f); }
            assertTrue(AuraShell.frame(a, 0) != AuraShell.frame(a, 1));
        }
        assertEquals(0, AuraShell.frame(Float.NaN, 0));
        assertEquals(0, AuraShell.frame(Float.POSITIVE_INFINITY, 1));
        assertTrue(AuraShell.v0(7) < AuraShell.v1(7) && AuraShell.v1(7) == 1f && AuraShell.v0(0) == 0f);
    }

    @Test
    void sizeIsBoundedAndGrowsWithThePowerUp() {
        assertEquals(0f, AuraShell.height(2.4f, 0f));
        assertTrue(AuraShell.height(2.4f, 1f) > AuraShell.height(2.4f, 0.5f));
        assertEquals(AuraShell.height(2.4f, 1f), AuraShell.height(2.4f, 7f), "grow is clamped");
        assertTrue(AuraShell.height(-3f, 1f) >= 0f && AuraShell.halfWidth(3f) < 3f);
    }

    @Test
    void theSheetIsEightFramesWithBlackUnderTransparentTexels() throws IOException {
        BufferedImage img;
        try (InputStream in = AuraShellTest.class.getResourceAsStream("/assets/anime_multiverse/textures/particle/saiyan_aura_shell.png")) {
            assertNotNull(in, "saiyan_aura_shell.png is missing (python tools/gen_saiyan_aura_shell.py)");
            img = ImageIO.read(in);
        }
        assertEquals(AuraShell.FRAME_W, img.getWidth());
        assertEquals(AuraShell.FRAME_H * AuraShell.FRAMES, img.getHeight());
        int lit = 0, hidden = 0;
        for (int y = 0; y < img.getHeight(); y++) for (int x = 0; x < img.getWidth(); x++) {
            int v = img.getRGB(x, y);
            if ((v >>> 24) == 0 && (v & 0xFFFFFF) != 0) hidden++;
            if ((v >>> 24) > 40) lit++;
        }
        assertEquals(0, hidden, "no colour under alpha 0 (no square in the additive pass)");
        assertTrue(lit > AuraShell.FRAMES * 2500, "every frame holds a flame");
        for (int f = 0; f < AuraShell.FRAMES; f++) {            // the frame's borders stay clear, so frames never bleed into each other
            for (int x = 0; x < AuraShell.FRAME_W; x++) assertEquals(0, img.getRGB(x, f * AuraShell.FRAME_H) >>> 24, "top row of frame " + f);
        }
    }
}
