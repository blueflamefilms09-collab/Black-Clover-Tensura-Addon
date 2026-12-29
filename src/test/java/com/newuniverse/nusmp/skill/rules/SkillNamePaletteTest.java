package com.newuniverse.nusmp.skill.rules;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class SkillNamePaletteTest {
    @Test void themedAndHashedIdsDiffer() {
        assertArrayEquals(new int[]{0x4A8CFF, 0xB05CFF}, SkillNamePalette.base("unlimited_gacha"));   // 6.94.0 (owner): blue and purple
        Set<String> seen = new HashSet<>();
        for (String id : new String[]{"alpha_arc", "beta_sword", "gamma_veil", "delta_crown", "omega_loop", "zeta_mirror"}) seen.add(Arrays.toString(SkillNamePalette.base(id)));
        assertEquals(6, seen.size());
    }

    @Test void shapeByKind() {
        assertEquals(2, SkillNamePalette.forSkill("x_y", "EXTRA", false).length);
        assertEquals(3, SkillNamePalette.forSkill("x_y", "UNIQUE", false).length);
        assertEquals(5, SkillNamePalette.forSkill("x_y", "COMMON", true).length);
        assertNull(SkillNamePalette.forSkill("x_y", "COMMON", false));
    }
}
