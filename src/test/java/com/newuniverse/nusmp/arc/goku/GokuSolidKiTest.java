package com.newuniverse.nusmp.arc.goku;

import com.newuniverse.nusmp.vfx.VfxShape;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The 3D ki of Goku and the Saiyans: the re-send rhythm, the textures, and the switches that bring the older look back. */
class GokuSolidKiTest {
    private static final Path JAVA = Path.of("src/main/java/com/newuniverse/nusmp"), TEX = Path.of("src/main/resources/assets/anime_multiverse/textures/particle");

    private static String read(String f) throws Exception { return Files.readString(JAVA.resolve(f)).replace("\r\n", "\n"); }

    @Test
    void aWarningKeepsItsChargeAliveFromItsFirstTickToItsLast() {
        for (int total : new int[] {14, 24, 30, 36, 40, 50, 100, 120, 240}) for (int[] e : new int[][] {{12, 16}, {18, 24}}) {      // {every, how long one packet lasts}
            int alive = -1, sent = 0;
            for (int left = total - 1; left > 0; left--) {
                if (left % 3 == 0 && GokuFx.due(total, left, e[0])) { alive = total - left + e[1]; sent++; }
                if (total - left >= 3) assertTrue(alive >= total - left, "a gap at " + (total - left) + " of " + total);
            }
            assertTrue(sent <= total / e[0] + 1, sent + " packets in " + total + " ticks");
        }
    }

    @Test
    void theNewShapeIsTheLastOneAndItsLayerComesAfterTheOldOne() throws Exception {
        VfxShape[] all = VfxShape.values();
        assertEquals(VfxShape.STAFF_MOVE, all[all.length - 1]);
        assertEquals(VfxShape.KI3_AURA, all[all.length - 2]);                  // staff moves were appended after it
        String m = read("vfx/client/VfxManager.java");
        assertTrue(m.indexOf("layer.KiSolidLayer()") > m.indexOf("layer.KiLayer()"), "the later registration wins");
    }

    @Test
    void theTexturesAreThere() throws Exception {
        for (String n : new String[] {"flow", "core", "flame", "scale", "hot", "rock", "glow"}) {
            BufferedImage i = ImageIO.read(TEX.resolve("ki3d_" + n + ".png").toFile());
            assertEquals(n.equals("glow") ? 64 : 128, i.getWidth(), n);
        }
    }

    @Test
    void bothSwitchesBringTheOldLookBackAndTheLayerStaysBounded() throws Exception {
        String layer = read("vfx/client/layer/KiSolidLayer.java"), fx = read("arc/goku/GokuFx.java");
        for (String call : new String[] {"OLD.render(", "OLD.onSpawn(", "OLD.onTick(", "OLD.planCost("}) assertTrue(layer.contains(call), call);
        assertTrue(read("client/aura/SaiyanLookClientConfig.java").contains(".define(\"solidKi\", true)"));
        assertTrue(read("arc/goku/GokuBossConfig.java").contains(".define(\"solidKi\", true)"));
        assertTrue(fx.contains("if (!solid()) { beam(sl, from, to, rgb); kiBeam(sl, from, to, rgb, halfWidth); return; }"));
        assertTrue(layer.contains("hardVertexCap") && layer.contains("MAX_QUADS = 1200"));
        assertEquals(2, layer.split("new Vector3f\\(", -1).length - 1, "points come out of the pool: only UP and the pool itself make one");
    }
}
