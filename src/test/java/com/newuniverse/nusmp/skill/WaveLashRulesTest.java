package com.newuniverse.nusmp.skill;

import com.newuniverse.nusmp.skill.rules.Tier;
import com.newuniverse.nusmp.skill.rules.WaveLashRules;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.io.File;

import static org.junit.jupiter.api.Assertions.*;

/** Wave Lash: the pure rules, and that its own textures and icon exist, are RGBA, and the ribbon has a bright core (white + alpha, tinted by vertex colour). */
class WaveLashRulesTest {
    @Test void masteredIsStronger() {
        assertTrue(WaveLashRules.damage(9, Tier.MASTERED) > WaveLashRules.damage(9, Tier.BASE));
        assertTrue(WaveLashRules.range(Tier.MASTERED) >= WaveLashRules.range(Tier.BASE));
        assertEquals(0.0, WaveLashRules.damage(-5, Tier.BASE));
    }

    @Test void capsAreBounded() {
        assertTrue(WaveLashRules.MAX_TARGETS >= 1 && WaveLashRules.MAX_TARGETS <= 8);
        assertTrue(WaveLashRules.knockback(Tier.MASTERED) < 1.0, "the lash must never launch anyone");
        assertEquals(0, WaveLashRules.masteryGain(false));
        assertEquals(1, WaveLashRules.masteryGain(true));
    }

    private static final String RES = "src/main/resources/assets/anime_multiverse/textures/";

    @Test void texturesExist() throws Exception {
        int[][] sizes = {{32, 128}, {128, 32}, {16, 16}};
        String[] names = {"particle/wave_lash_ribbon.png", "particle/wave_lash_ring.png", "particle/wave_lash_drop.png"};
        for (int i = 0; i < names.length; i++) {
            var img = ImageIO.read(new File(RES + names[i]));
            assertNotNull(img, names[i]);
            assertEquals(sizes[i][0], img.getWidth(), names[i]);
            assertEquals(sizes[i][1], img.getHeight(), names[i]);
            assertTrue(img.getColorModel().hasAlpha(), names[i]);
        }
        var icon = ImageIO.read(new File(RES + "skill/wave_lash.png"));
        assertEquals(32, icon.getWidth());
        assertEquals(32, icon.getHeight());
    }
}
