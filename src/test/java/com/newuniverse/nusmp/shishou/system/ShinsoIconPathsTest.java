package com.newuniverse.nusmp.shishou.system;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

/** Owner report: plaid (missing-texture) Shinso icons. Every texture a Shinso screen, scene or renderer names exists, the item models name real textures, and the skill and item icons are real pictures, not the magenta and black missing-texture checker. */
class ShinsoIconPathsTest {
    private static final Path ASSETS = Path.of("src/main/resources/assets/anime_multiverse");
    private static final Pattern PNG = Pattern.compile("\"(textures/[a-z0-9_/]+\\.png)\"");

    @Test void everyTextureTheSystemClientNamesExists() throws IOException {
        int seen = 0;
        try (Stream<Path> files = Files.walk(Path.of("src/main/java/com/newuniverse/nusmp/client/shishou"))) {
            for (Path f : (Iterable<Path>) files.filter(p -> p.toString().endsWith(".java"))::iterator) {
                Matcher m = PNG.matcher(Files.readString(f));
                while (m.find()) { seen++; assertTrue(Files.isRegularFile(ASSETS.resolve(m.group(1))), f.getFileName() + " names a missing texture: " + m.group(1)); }
            }
        }
        assertTrue(seen >= 6, "the scan found the textures it should: " + seen);
    }

    @Test void theItemModelsNameRealTextures() throws IOException {
        for (String model : new String[]{"shishou", "shishou_icon"}) {
            JsonObject tex = JsonParser.parseString(Files.readString(ASSETS.resolve("models/item/" + model + ".json"))).getAsJsonObject().getAsJsonObject("textures");
            for (String key : tex.keySet()) {
                String ref = tex.get(key).getAsString().replace("anime_multiverse:", "");
                assertTrue(Files.isRegularFile(ASSETS.resolve("textures/" + ref + ".png")), model + " texture " + key + " -> " + ref + " is missing");
            }
        }
    }

    @Test void iconsAreRealPicturesNotTheMissingTextureChecker() throws IOException {
        for (String f : new String[]{"textures/item/shishou.png", "textures/skill/shinso_system.png", "textures/skill/system_lady.png", "textures/skill/shishou.png"}) {
            BufferedImage im = ImageIO.read(ASSETS.resolve(f).toFile());
            assertNotNull(im, f);
            assertEquals(im.getWidth(), im.getHeight(), f + " is square");
            int opaque = 0, checker = 0, total = im.getWidth() * im.getHeight();
            for (int y = 0; y < im.getHeight(); y++) for (int x = 0; x < im.getWidth(); x++) {
                int argb = im.getRGB(x, y);
                if ((argb >>> 24) < 200) continue;
                opaque++;
                int rgb = argb & 0xFFFFFF;
                if (rgb == 0xF800F8 || rgb == 0xFF00FF || rgb == 0x000000) checker++;
            }
            assertTrue(opaque > total / 10, f + " draws something: " + opaque + " of " + total);
            assertTrue(checker < opaque * 0.6, f + " looks like the missing-texture checker: " + checker + " of " + opaque);
        }
    }
}
