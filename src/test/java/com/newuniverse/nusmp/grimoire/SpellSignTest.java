package com.newuniverse.nusmp.grimoire;

import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

/** {@code visual.spellPages}: every spell without a drawing of its own gets a shape dressed in its magic. */
class SpellSignTest {
    private static final Path DIR = Path.of("src/main/resources/assets/anime_multiverse/textures/grimoire_pages");
    private static final Path NAMES = Path.of("tools/grimoire_revamp/spell_pages/spell_names.txt");

    private static SpellSign.Index index() throws Exception { return new SpellSign.Index(Files.readAllLines(DIR.resolve("pages.txt"))); }

    private static byte[] levels(String shape) throws Exception {
        BufferedImage in = ImageIO.read(DIR.resolve(shape + ".png").toFile());
        byte[] out = new byte[in.getWidth() * in.getHeight()];
        for (int i = 0; i < out.length; i++) out[i] = SpellPage.level(in.getRGB(i % in.getWidth(), i / in.getWidth()) & 255);
        return out;
    }

    private static boolean there(String f) { return Files.exists(DIR.resolve(f + ".png")); }
    private static BookLook look(String magic, String fusion) { return BookLook.resolve("THREE_LEAF", magic, null, 0, fusion); }

    @Test
    void everySpellOfEveryMagicHasAPictureAndNoTwoInABookAreTheSame() throws Exception {
        SpellSign.Index index = index();
        var seen = new HashMap<String, Set<String>>();
        int spells = 0;
        for (String line : Files.readAllLines(NAMES)) {
            String[] t = line.split(" ", 3);
            SpellSign.Plan plan = SpellSign.plan(index, look(t[0], ""), t[1], SpellSignTest::there);
            assertNotNull(plan, line);
            assertTrue(there(plan.file()), line + ": " + plan.file());
            assertTrue(there("blank/" + t[0].toLowerCase(java.util.Locale.ROOT)), t[0] + " has no empty pages");
            assertTrue(seen.computeIfAbsent(t[0], k -> new HashSet<>()).add(plan.file()), line + " shares the picture " + plan.file());
            spells++;
        }
        assertTrue(spells > 4000 && seen.size() > 100, spells + " spells of " + seen.size() + " magics");
    }

    @Test
    void theFilesAreTheOnesTheListNamesAndStaySmall() throws Exception {
        SpellSign.Index index = index();
        Set<String> files = new TreeSet<>();
        long bytes = 0;
        try (var all = Files.list(DIR.resolve("sign"))) { for (Path p : all.toList()) { files.add(p.getFileName().toString().replace(".png", "")); bytes += Files.size(p); } }
        assertEquals(new TreeSet<>(index.shapes().values()), files, "run export.py signs after assign.py");
        assertTrue(bytes < 6_000_000, "bytes: " + bytes);
        for (String f : files) {
            byte[] a = levels("sign/" + f);
            int n = (int) Math.round(Math.sqrt(a.length)), ink = 0;
            assertEquals(a.length, n * n, f);
            assertTrue(n + 2 * SpellSign.PAD <= SpellPage.W / 2 - 60, f + " fits its page when it is dressed");
            for (byte v : a) if (v != 0 && v != SpellPage.WIPE) ink++;
            assertTrue(ink > a.length / 40, f + " is nearly empty: " + ink);
        }
        assertEquals(105, index.stuffs().size());
        index.stuffs().forEach((magic, s) -> assertTrue(SpellSign.MARKS.contains(s.mark()) && SpellSign.GRAINS.contains(s.grain()), magic + " is made of " + s));
    }

    @Test
    void everyMarkAndGrainDoesSomethingAndTheSameSpellAlwaysLooksTheSame() throws Exception {
        byte[] sword = levels("sign/sword"), plain = SpellSign.dress(sword, new SpellSign.Stuff("none", "none"), 1, false);
        for (String mark : SpellSign.MARKS) if (!mark.equals("none")) assertFalse(Arrays.equals(plain, SpellSign.dress(sword, new SpellSign.Stuff(mark, "none"), 1, false)), mark);
        for (String grain : SpellSign.GRAINS) if (!grain.equals("none")) assertFalse(Arrays.equals(plain, SpellSign.dress(sword, new SpellSign.Stuff("none", grain), 1, false)), grain);
        SpellSign.Stuff fire = new SpellSign.Stuff("flame", "veins");
        assertArrayEquals(SpellSign.dress(sword, fire, 7, false), SpellSign.dress(sword, fire, 7, false));
        assertThrows(IllegalArgumentException.class, () -> SpellSign.dress(sword, new SpellSign.Stuff("nonsense", "none"), 1, false));
    }

    @Test
    void inAMixedBookTheOtherMagicGrowsOutOfTheSpellInItsOwnColour() throws Exception {
        SpellSign.Index index = index();
        SpellSign.Plan ice = SpellSign.plan(index, look("ICE", "ICE:LIGHTNING"), "frost_lance", SpellSignTest::there), bolt = null;
        for (String line : Files.readAllLines(NAMES)) if (line.startsWith("LIGHTNING ") && bolt == null) bolt = SpellSign.plan(index, look("LIGHTNING", "ICE:LIGHTNING"), line.split(" ")[1], SpellSignTest::there);
        for (String line : Files.readAllLines(NAMES)) if (line.startsWith("ICE ") && ice == null) ice = SpellSign.plan(index, look("ICE", "ICE:LIGHTNING"), line.split(" ")[1], SpellSignTest::there);
        assertEquals(index.stuff("LIGHTNING").mark(), ice.stuff().mark());
        assertEquals(index.stuff("ICE").grain(), ice.stuff().grain());
        assertEquals(index.stuff("ICE").mark(), bolt.stuff().mark());
        SpellSign.Plan own = SpellSign.plan(index, look("FLAME", "FLAME:WATER"), "leo_rugiens", SpellSignTest::there);
        assertEquals("flame/leo_rugiens", own.file(), "a drawing of its own stays, and the water comes out of it");
        assertEquals(index.stuff("WATER").mark(), own.stuff().mark());
        assertNull(SpellSign.plan(index, look("FLAME", ""), "leo_rugiens", SpellSignTest::there).stuff(), "in a plain book it is left alone");
        Set<Integer> colours = new HashSet<>();
        for (byte v : SpellSign.picture(own, levels(own.file()), "leo_rugiens")) colours.add((int) v);
        assertTrue(colours.contains(4) || colours.contains(8) || colours.contains(9), "the second colour: " + colours);
    }

    @Test
    void theHandKnowsEveryName() throws Exception {
        Set<Integer> known = Files.readAllLines(DIR.resolve("letters.txt")).stream().skip(1).map(l -> Integer.parseInt(l.split(" ")[0])).collect(Collectors.toSet());
        Set<String> strange = new TreeSet<>();
        for (String line : Files.readAllLines(NAMES)) line.split(" ", 3)[2].codePoints().filter(c -> !known.contains(c)).forEach(c -> strange.add(Character.toString(c)));
        assertEquals(Set.of(), strange);
    }
}
