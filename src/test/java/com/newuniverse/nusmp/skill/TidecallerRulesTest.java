package com.newuniverse.nusmp.skill;

import com.newuniverse.nusmp.skill.rules.TidecallerRules;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.io.File;

import static org.junit.jupiter.api.Assertions.*;

/** The Wavecaller Adept's set: the mode table is whole, every number is bounded, mastered is stronger, the wheel wraps, the icons exist. */
class TidecallerRulesTest {
    @Test void tablesAreWhole() {
        assertEquals(TidecallerRules.MODES, TidecallerRules.IDS.length);
        assertEquals(TidecallerRules.MODES, TidecallerRules.NAMES.length);
        assertEquals(java.util.Set.of(TidecallerRules.IDS).size(), TidecallerRules.MODES, "mode ids are unique");
        for (int m = 0; m < TidecallerRules.MODES; m++) {
            assertTrue(TidecallerRules.cost(m, 1.0) > 0, "cost of " + m);
            assertTrue(TidecallerRules.cooldownTicks(m, false) >= 20, "cooldown of " + m);
            assertTrue(TidecallerRules.cooldownTicks(m, true) <= TidecallerRules.cooldownTicks(m, false));
            assertTrue(TidecallerRules.range(m, true) >= TidecallerRules.range(m, false));
        }
    }

    @Test void masteredHitsHarderAndScaleIsHonoured() {
        assertTrue(TidecallerRules.damage(TidecallerRules.TSUNAMI, 9, 1, true) > TidecallerRules.damage(TidecallerRules.TSUNAMI, 9, 1, false));
        assertEquals(0.0, TidecallerRules.damage(TidecallerRules.BARRIER, 9, 1, true), "the barrier is not a damage move");
        assertEquals(0.0, TidecallerRules.cost(TidecallerRules.LASH, 0.0));
        assertEquals(0.0, TidecallerRules.damage(TidecallerRules.LASH, -4, 1, false));
        assertTrue(TidecallerRules.damage(TidecallerRules.TSUNAMI, 9, 1, false) > TidecallerRules.damage(TidecallerRules.MAELSTROM, 9, 1, false), "the tsunami is the big one");
    }

    @Test void capsAndWheel() {
        assertTrue(TidecallerRules.MAX_HITS <= 8 && TidecallerRules.MAX_PACKETS <= 5 && TidecallerRules.SCAN_FOES <= 8);
        assertTrue(TidecallerRules.PASSIVE_TICKS > TidecallerRules.PASSIVE_PERIOD, "the passive effects outlast the refresh so they never flicker");
        assertEquals(0, TidecallerRules.nextMode(TidecallerRules.MODES - 1, false));
        assertEquals(TidecallerRules.MODES - 1, TidecallerRules.nextMode(0, true));
        assertEquals(1, TidecallerRules.passiveAmp(true));
        assertTrue(TidecallerRules.barrierAbsorb(true) > TidecallerRules.barrierAbsorb(false));
    }

    @Test void iconsExist() throws Exception {
        for (String n : new String[]{"wave_lash", "pearl_ward", "tidecallers_dominion"}) {
            var img = ImageIO.read(new File("src/main/resources/assets/anime_multiverse/textures/skill/" + n + ".png"));
            assertNotNull(img, n);
            assertEquals(32, img.getWidth(), n);
            assertEquals(32, img.getHeight(), n);
        }
    }
}
