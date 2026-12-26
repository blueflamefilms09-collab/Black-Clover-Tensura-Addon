package com.newuniverse.nusmp.wizard;

import com.newuniverse.nusmp.blackclover.MagicType;
import net.minecraft.util.RandomSource;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** The owner's rule: water-based and fire-based magics never mix. */
class NeverMixTest {
    @Test
    void fireAndWaterAreOppositesAndNothingElseIs() {
        for (MagicType f : List.of(MagicType.FLAME, MagicType.EXPLOSION, MagicType.MAGMA, MagicType.ASH))
            for (MagicType w : List.of(MagicType.WATER, MagicType.ICE, MagicType.ICE_WEDGE, MagicType.SNOW, MagicType.MIST, MagicType.BUBBLE)) {
                assertTrue(MagicFlavors.neverMix(f, w), f + " + " + w);
                assertTrue(MagicFlavors.neverMix(w, f), w + " + " + f);
            }
        assertFalse(MagicFlavors.neverMix(MagicType.FLAME, MagicType.STORM));
        assertFalse(MagicFlavors.neverMix(MagicType.FLAME, MagicType.BEAST));
        assertFalse(MagicFlavors.neverMix(MagicType.WATER, MagicType.STAR));
        assertFalse(MagicFlavors.neverMix(MagicType.LIGHT, MagicType.DARK));
    }

    /** A sheet that asks for fire and water only: with the rule there is no pair, without it (the old way) there is one. */
    @Test
    void theWizardNeverGivesAFireAndWaterPair() {
        var s = new Questionnaire.Sheet(List.of("q", "q"), List.of(List.of("a"), List.of("a")), List.of(List.of("F:HOT:5"), List.of("F:FLOW:5")), List.of(), false);
        int old = 0;
        for (int i = 0; i < 200; i++) {
            var pool = List.of(MagicType.FLAME, MagicType.WATER);
            assertNull(Questionnaire.result(s, new int[2], pool, true, 1.0, true, RandomSource.create(i)).parentA());
            if (Questionnaire.result(s, new int[2], pool, true, 1.0, false, RandomSource.create(i)).parentA() != null) old++;
        }
        assertEquals(200, old, "with the setting off the pair is still there");
        for (int i = 0; i < 400; i++) {
            RandomSource rng = RandomSource.create(i);
            var sheet = Questionnaire.draw(rng, true);
            int[] a = new int[sheet.texts().size()];
            for (int q = 0; q < a.length; q++) a[q] = rng.nextInt(4);
            var r = Questionnaire.result(sheet, a, MagicFlavors.pool(), true, 1.0, rng);
            if (r.parentA() != null) assertFalse(MagicFlavors.neverMix(r.parentA(), r.parentB()), r.parentA() + " + " + r.parentB());
        }
    }
}
