package com.newuniverse.nusmp.vfx;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;

/** Mixed magics in 3D: every magic has its parts, and both parents survive the trip through the effect's seed. */
class MixPartsTest {
    private static Set<String> magics() throws Exception {
        String s = Files.readString(Path.of("src/main/java/com/newuniverse/nusmp/blackclover/MagicType.java"));
        Matcher m = Pattern.compile("(?m)^\\s{4}([A-Z][A-Z0-9_]+)\\(").matcher(s.substring(s.indexOf("enum MagicType")));
        Set<String> r = new HashSet<>();
        while (m.find()) r.add(m.group(1));
        return r;
    }

    @Test
    void everyMagicOfTheModHasItsParts() throws Exception {
        Set<String> seen = new HashSet<>();
        for (int i = 1; i <= MixParts.count(); i++) assertTrue(seen.add(MixParts.of((long) i << 8, 0).id()));
        assertEquals(magics(), seen);
        assertTrue(MixParts.count() < 256, "the magics share one byte each");
    }

    @Test
    void bothParentsAreReadBackWhateverElseIsInTheSeed() {
        long rest = 0xAB3366FFL << 32 | 0x18;
        for (int i = 1; i <= MixParts.count(); i++) for (int j = 1; j <= MixParts.count(); j++) {
            String a = MixParts.of((long) i << 8, 0).id(), b = MixParts.of((long) j << 8, 0).id(); long bits = MixParts.bits(a, b);
            assertEquals(0, bits & ~MixParts.MASK);
            assertEquals(a, MixParts.of(rest | bits, 0).id());
            assertEquals(b, MixParts.of(rest | bits, 1).id());
            if (i != j) assertNotEquals(MixParts.firstLeads(MixParts.of(bits, 0), MixParts.of(bits, 1)), MixParts.firstLeads(MixParts.of(bits, 1), MixParts.of(bits, 0)), a + "+" + b);
        }
    }

    @Test
    void oneMagicAloneAndOldSeeds() {
        assertNull(MixParts.of(MixParts.bits("FLAME", null), 1));
        assertNull(MixParts.of(0, 0));
        assertNull(MixParts.of(0xFFFF00L, 0), "a number from a newer version is not a crash");
    }

    /** Bosses still send the BORN_* shapes with a random seed: only the MIX_* shapes may be read as two magics. */
    @Test
    void onlyThePlayersOwnSpellsUseTheNewShapes() throws Exception {
        String java = "src/main/java/com/newuniverse/nusmp/";
        assertFalse(Files.readString(Path.of(java + "book/SignatureSpell.java")).contains("VfxShape.BORN_"));
        for (String f : new String[]{"entity/zogratis/TowerSpells", "entity/zogratis/LuciusFx", "ultimate/UltimateDefs1"}) assertFalse(Files.readString(Path.of(java + f + ".java")).contains("MIX_"), f);
        assertTrue(Files.readString(Path.of(java + "vfx/client/layer/BornMagicSolid.java")).contains("inst.shape.ordinal() >= VfxShape.MIX_BEAM.ordinal()"));
        assertTrue(Files.isRegularFile(Path.of("src/main/resources/assets/anime_multiverse/textures/particle/mix_solid.png")));
    }
}
