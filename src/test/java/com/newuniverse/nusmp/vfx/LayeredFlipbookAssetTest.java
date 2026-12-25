package com.newuniverse.nusmp.vfx;

import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/** The layered lightning flipbook (5.15.0): four 1024 px sheets of 4x4 cells, nothing within 4 px of a cell edge, something drawn, and the toolkit loads all four. */
class LayeredFlipbookAssetTest {
    private static final Path ROOT = Path.of("").toAbsolutePath();
    private static final Path PARTICLE = ROOT.resolve("src/main/resources/assets/anime_multiverse/textures/particle");
    private static final String[] LAYERS = {"glow", "rim", "mid", "core"};
    private static final int GRID = 4, EDGE = 4;

    @Test
    void everyLayerIsASquareGridWithAnEmptyCellMargin() throws IOException {
        for (String layer : LAYERS) {
            File f = PARTICLE.resolve("lfb_lightning_" + layer + ".png").toFile();
            assertTrue(f.isFile(), "missing " + f);
            BufferedImage img = ImageIO.read(f);
            assertEquals(1024, img.getWidth());
            assertEquals(1024, img.getHeight());
            int cell = img.getWidth() / GRID, lit = 0;
            for (int y = 0; y < img.getHeight(); y++) {
                for (int x = 0; x < img.getWidth(); x++) {
                    int a = img.getRGB(x, y) >>> 24;
                    if (a == 0) continue;
                    lit++;
                    int cx = x % cell, cy = y % cell;
                    assertTrue(cx >= EDGE && cx < cell - EDGE && cy >= EDGE && cy < cell - EDGE, layer + " draws within " + EDGE + " px of a cell edge at " + x + "," + y);
                }
            }
            assertTrue(lit > 1000, layer + " is nearly empty");
        }
    }

    @Test
    void theToolkitLoadsAllFourAndTheSettingKeepsTheOldDrawing() throws IOException {
        String style = Files.readString(ROOT.resolve("src/main/java/com/newuniverse/nusmp/vfx/client/RobloxStyle.java"), StandardCharsets.UTF_8);
        for (String layer : LAYERS) assertTrue(style.contains("\"lfb_lightning_" + layer + "\""), "RobloxStyle never loads " + layer);
        String fx = Files.readString(ROOT.resolve("src/main/java/com/newuniverse/nusmp/vfx/client/RobloxFx.java"), StandardCharsets.UTF_8);
        assertTrue(fx.contains("RobloxMath.layered()") && fx.contains("RobloxStyle.FLIP_BURST"), "the old drawing must stay behind the setting");
        assertTrue(RobloxMath.layered(), "default is on");
    }

    @Test
    void theLightningPillarUsesTheStrikeBehindTheSetting() throws IOException {
        String src = Files.readString(ROOT.resolve("src/main/java/com/newuniverse/nusmp/vfx/client/layer/ArcaneSpellLayer.java"), StandardCharsets.UTF_8);
        int i = src.indexOf("RobloxMath.layered()");
        assertTrue(i > 0 && src.indexOf("RobloxStyle.layeredStrike", i) > i, "LIGHTNING_GOD must draw the layered strike only while the setting is on");
        assertTrue(src.contains("VfxShake.add(inst.payload.from(), 1.3f, 14)"), "the pillar keeps its camera shake");
    }

    @Test
    void theFireBurstSheetsAreTheHeroTierWithTheirMargin() throws IOException {
        for (String layer : LAYERS) {
            File f = PARTICLE.resolve("lfb_fire_" + layer + ".png").toFile();
            assertTrue(f.isFile(), "missing " + f);
            BufferedImage img = ImageIO.read(f);
            assertEquals(2048, img.getWidth());
            assertEquals(2048, img.getHeight());
            int cell = img.getWidth() / GRID, edge = 8, lit = 0;
            for (int y = 0; y < img.getHeight(); y += 1) {
                for (int x = 0; x < img.getWidth(); x += 1) {
                    if ((img.getRGB(x, y) >>> 24) == 0) continue;
                    lit++;
                    int cx = x % cell, cy = y % cell;
                    assertTrue(cx >= edge && cx < cell - edge && cy >= edge && cy < cell - edge, "fire " + layer + " draws within " + edge + " px of a cell edge at " + x + "," + y);
                }
            }
            assertTrue(lit > 5000, "fire " + layer + " is nearly empty");
        }
        String src = Files.readString(ROOT.resolve("src/main/java/com/newuniverse/nusmp/vfx/client/layer/FireSpellLayer.java"), StandardCharsets.UTF_8);
        int i = src.indexOf("RobloxMath.layered()");
        assertTrue(i > 0 && src.indexOf("RobloxStyle.layeredFire", i) > i, "FIRE_BURST must draw the layered fireball only while the setting is on");
        String style = Files.readString(ROOT.resolve("src/main/java/com/newuniverse/nusmp/vfx/client/RobloxStyle.java"), StandardCharsets.UTF_8);
        for (String layer : LAYERS) assertTrue(style.contains("\"lfb_fire_" + layer + "\""), "RobloxStyle never loads fire " + layer);
    }
}
