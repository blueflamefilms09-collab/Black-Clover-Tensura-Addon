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
            for (int[] set : new int[][]{e.getValue().hair(), e.getValue().eyes(), e.getValue().skin(), e.getValue().main(), e.getValue().trim()}) {
                int found = 0;
                for (int c : set) if (colours.contains(c)) found++;
                assertTrue(found >= 2, family + " colours are not in the skin");
            }
        }
    }

    /** Every hairstyle and outfit has its files, and each key pixel in them stands for a colour the palette has. */
    @Test
    void stylesHaveFilesAndKnownKeys() throws Exception {
        String root = "src/main/resources/assets/anime_multiverse/";
        var files = new java.util.ArrayList<String>();
        for (int k = 1; k < AvatarLooks.CUTS.length; k++) files.add("cut_" + AvatarLooks.file(AvatarLooks.CUTS[k]));
        for (int k = 1; k < AvatarLooks.OUTFITS.length; k++) for (String arms : new String[]{"", "_slim"}) files.add("wear_" + AvatarLooks.file(AvatarLooks.OUTFITS[k]) + arms);
        for (String from : AvatarLooks.HAT_FROM) files.add("hat_" + AvatarLooks.file(from));
        for (String f : files) {
            var pictures = new java.util.ArrayList<File>();
            if (!f.startsWith("hat_")) pictures.add(new File(root + "textures/entity/avatar/" + f + ".png"));
            File model = new File(root + "geo/entity/pmx_avatar_" + f + ".geo.json"), pieces = new File(root + "textures/entity/pmx_avatar_" + f + ".png");
            assertTrue(model.isFile() == pieces.isFile() && (model.isFile() || !f.startsWith("hat_")), f);
            if (pieces.isFile()) pictures.add(pieces);
            int keys = 0;
            for (File picture : pictures) {
                var image = ImageIO.read(picture);
                for (int x = 0; x < image.getWidth(); x++)
                    for (int y = 0; y < image.getHeight(); y++) {
                        int c = image.getRGB(x, y);
                        if (c >>> 24 != 0 && AvatarLooks.material(c & 0xFFFFFF) >= 0) keys++;
                    }
            }
            assertTrue(keys > 0, f + " takes no chosen colour");
        }
    }

    /** Any hat goes on any outfit, an outfit brings its own, "None" takes it off, and hair with 3D locks has the versions cut to fit. */
    @Test
    void hatsMixAndHairFitsUnderThem() throws Exception {
        assertTrue(AvatarLooks.HAT_NAMES.length == AvatarLooks.HAT_FROM.length + 2);
        for (int o = 0; o < AvatarLooks.OUTFITS.length; o++) {
            boolean own = java.util.List.of(AvatarLooks.HAT_FROM).contains(AvatarLooks.OUTFITS[o]);
            assertTrue(own ? AvatarLooks.OUTFITS[o].equals(AvatarLooks.Style.of(0, o).hatFrom()) : AvatarLooks.Style.of(0, o).hatFrom() == null, AvatarLooks.OUTFITS[o]);
            assertTrue(AvatarLooks.Style.of(0, o, 0, 0, 1).fit() == AvatarLooks.Fit.BARE);
            for (int h = 2; h < AvatarLooks.HAT_NAMES.length; h++) assertTrue(AvatarLooks.HAT_FROM[h - 2].equals(AvatarLooks.Style.of(0, o, 0, 0, h).hatFrom()));
        }
        for (String cut : new String[]{"high_ponytail", "curly", "long", "twin_tails"}) {
            String geo = java.nio.file.Files.readString(java.nio.file.Path.of("src/main/resources/assets/anime_multiverse/geo/entity/pmx_avatar_cut_" + cut + ".geo.json"));
            assertTrue(geo.contains("\"head_hat\"") && geo.contains("\"head_band\""), cut + " has no version for hats");
        }
    }

    @Test
    void stylesStayInRange() {
        for (int[] bad : new int[][]{{}, {-1, -1, -1, -1, -1}, {999, 999, 999, 999, 999}, {Integer.MIN_VALUE, Integer.MAX_VALUE, 1, 2, 3, 4, 5, 6}}) {
            AvatarLooks.Style s = AvatarLooks.Style.of(bad);
            assertTrue(s.cut() >= 0 && s.cut() < AvatarLooks.CUTS.length && s.outfit() >= 0 && s.outfit() < AvatarLooks.OUTFITS.length && s.main() >= 0 && s.main() < AvatarLooks.CLOTH_NAMES.length && s.hat() >= 0 && s.hat() < AvatarLooks.HAT_NAMES.length);
            for (var body : AvatarLooks.BODIES.values()) assertTrue(AvatarLooks.palette(body, 7, 5, s).length == 7);
        }
        assertTrue(AvatarLooks.Style.of().equals(AvatarLooks.Style.NONE), "an old save has no style and keeps its race's own look");
    }

    /** Each sorcerer type has its own things floating round it, on the bone the game turns. */
    @Test
    void sorcerersHaveSomethingFloating() throws Exception {
        for (String outfit : AvatarLooks.OUTFITS)
            if (outfit.endsWith(" sorcerer")) assertTrue(java.nio.file.Files.readString(java.nio.file.Path.of("src/main/resources/assets/anime_multiverse/geo/entity/pmx_avatar_wear_" + AvatarLooks.file(outfit) + ".geo.json")).contains("\"float_body\""), outfit);
    }
}
