package com.newuniverse.nusmp.vfx;

import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/** 5.18.0: the nine element-family flipbook sheets and the overlay rules. */
class LayeredFamiliesTest {
    private static final Path ROOT = Path.of("").toAbsolutePath();
    private static final Path PARTICLE = ROOT.resolve("src/main/resources/assets/anime_multiverse/textures/particle");
    private static final String[] NEW = {"water", "wind", "earth", "ice", "dark", "light", "nature", "space", "seal"};

    @Test
    void sheetsAreGridsWithAnEmptyMargin() throws IOException {
        for (String fam : NEW) for (String layer : new String[]{"glow", "rim", "mid", "core"}) {
            BufferedImage img = ImageIO.read(PARTICLE.resolve("lfb_" + fam + "_" + layer + ".png").toFile());
            assertEquals(1024, img.getWidth());
            assertEquals(1024, img.getHeight());
            int lit = 0;
            for (int y = 0; y < 1024; y++) for (int x = 0; x < 1024; x++) {
                if ((img.getRGB(x, y) >>> 24) == 0) continue;
                lit++;
                int cx = x % 256, cy = y % 256;
                assertTrue(cx >= 4 && cx < 252 && cy >= 4 && cy < 252, fam + "_" + layer + " draws near a cell edge at " + x + "," + y);
            }
            assertTrue(lit > 500, fam + "_" + layer + " is nearly empty");
        }
    }

    @Test
    void classifierKnowsOnlyRealFamiliesAndNeverTimeOrKi() {
        assertEquals("water", LayeredFamilies.family("WATERFX_BURST"));
        assertEquals("earth", LayeredFamilies.family("EARTHFAM_BURST"));
        assertNull(LayeredFamilies.family("TIME_STOP"));
        assertNull(LayeredFamilies.family("KI_BLAST"));
        assertNull(LayeredFamilies.family("FIRE_BURST"));            // wired by hand in FireSpellLayer
        assertNull(LayeredFamilies.family(null));
        for (VfxShape s : VfxShape.values()) {
            String f = LayeredFamilies.family(s.name());
            if (f != null) assertTrue(LayeredFamilies.known(f), s + " -> " + f);
        }
        for (String n : new String[]{"WATERFX_BURST", "EARTHFAM_BURST", "DARKFX_BURST", "GRAVITY_IMPACT", "MANA_ZONE_BURST", "FLAME_EXPLOSION", "LIGHTNINGFX_BURST", "TREE_FX3", "FIRE_PILLAR", "FX_FIRE_ERUPTION", "FX_LIGHTNING_ARC", "LIGHT_FLARE", "WIND_RING", "FX_WIND_GUST", "ICE_WEDGE_FX1", "SNOW_FX1"})
            assertDoesNotThrow(() -> VfxShape.valueOf(n), n + " must exist");
    }

    @Test
    void overlayIsHookedBehindTheSetting() throws IOException {
        String mgr = Files.readString(ROOT.resolve("src/main/java/com/newuniverse/nusmp/vfx/client/VfxManager.java"), StandardCharsets.UTF_8);
        assertTrue(mgr.contains("LayeredOverlay.draw(inst, ctx, buffer)"));
        String ov = Files.readString(ROOT.resolve("src/main/java/com/newuniverse/nusmp/vfx/client/LayeredOverlay.java"), StandardCharsets.UTF_8);
        assertTrue(ov.contains("if (!RobloxMath.layered()) return;"));
    }
}
