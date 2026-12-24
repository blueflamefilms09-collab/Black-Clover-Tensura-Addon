package com.newuniverse.nusmp.skill.avatarpath;

import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.io.File;
import java.util.HashSet;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertTrue;

class AvatarLooksTest {
    /** Every painted race has its files, and its colours are really in the picture, so the choices change something. */
    @Test
    void paintedBodiesHaveFilesAndTheirColours() throws Exception {
        String root = "src/main/resources/assets/anime_multiverse/";
        for (var f : AvatarRules.Family.values()) assertTrue(AvatarLooks.BODIES.containsKey(f.name()), f + " has no painted body");
        var bodies = new java.util.HashMap<>(AvatarLooks.BODIES);
        bodies.put("WIGHT_UNDEAD", AvatarLooks.UNDEAD);
        for (var e : bodies.entrySet()) {
            String family = e.getKey().toLowerCase(Locale.ROOT);
            // head pieces are optional (humans have none), but a model never comes without its texture
            assertTrue(new File(root + "geo/entity/pmx_avatar_" + family + ".geo.json").isFile() == new File(root + "textures/entity/pmx_avatar_" + family + ".png").isFile(), family);
            var image = ImageIO.read(new File(root + "textures/entity/avatar/" + family + ".png"));
            var colours = new HashSet<Integer>();
            for (int x = 0; x < image.getWidth(); x++) for (int y = 0; y < image.getHeight(); y++) colours.add(image.getRGB(x, y) & 0xFFFFFF);
            for (int[] set : new int[][]{e.getValue().hair(), e.getValue().eyes()}) {
                int found = 0;
                for (int c : set) if (colours.contains(c)) found++;
                assertTrue(found >= 2, family + " colours are not in the skin");
            }
        }
    }
}
